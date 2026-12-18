package com.chenmingbiu.shop.service;

import com.chenmingbiu.shop.dao.CartDao;
import com.chenmingbiu.shop.dao.OrderDao;
import com.chenmingbiu.shop.dao.OrderItemDao;
import com.chenmingbiu.shop.dao.PaymentDao;
import com.chenmingbiu.shop.dao.ProductDao;
import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.exception.DataAccessException;
import com.chenmingbiu.shop.gateway.PaymentGateway;
import com.chenmingbiu.shop.model.Address;
import com.chenmingbiu.shop.model.CartItem;
import com.chenmingbiu.shop.model.Order;
import com.chenmingbiu.shop.model.OrderItem;
import com.chenmingbiu.shop.model.OrderQuery;
import com.chenmingbiu.shop.model.PageResult;
import com.chenmingbiu.shop.model.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 订单业务：下单（手写 JDBC 事务）、模拟支付。
 * <p>
 * 下单事务边界全部在本类显式控制：
 * setAutoCommit(false) → 逐项条件扣库存 → 写订单 → 写明细 → 清空购物车 → commit；
 * 任何一步失败 rollback。
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final DataSource dataSource;
    private final CartDao cartDao;
    private final ProductDao productDao;
    private final AddressService addressService;
    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final PaymentDao paymentDao;
    private final PaymentGateway paymentGateway;

    public OrderService(DataSource dataSource, CartDao cartDao, ProductDao productDao,
                        AddressService addressService, OrderDao orderDao, OrderItemDao orderItemDao,
                        PaymentDao paymentDao, PaymentGateway paymentGateway) {
        this.dataSource = dataSource;
        this.cartDao = cartDao;
        this.productDao = productDao;
        this.addressService = addressService;
        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
        this.paymentDao = paymentDao;
        this.paymentGateway = paymentGateway;
    }

    /**
     * 由购物车生成订单。
     *
     * @param addressId  已有地址 ID（与 newAddress 二选一）
     * @param newAddress 结算页新填的地址（为空则用已有地址）
     */
    public Order createOrder(long userId, Long addressId, Address newAddress) {
        // 1. 确定收货地址（可能先落库）
        Address address;
        if (addressId != null) {
            address = addressService.getOwned(userId, addressId);
        } else if (newAddress != null) {
            address = addressService.create(userId, newAddress);
        } else {
            throw new BusinessException("请选择收货地址");
        }

        // 2. 读取并校验购物车
        List<CartItem> items = cartDao.findByUser(userId);
        if (items.isEmpty()) {
            throw new BusinessException("购物车是空的，无法提交订单");
        }
        for (CartItem item : items) {
            if (!item.isOnSale()) {
                throw new BusinessException("商品「" + item.getProductName() + "」已下架，请从购物车移除后再结算");
            }
            if (item.getQuantity() > item.getStock()) {
                throw new BusinessException("商品「" + item.getProductName() + "」库存不足（剩余 " + item.getStock() + " 件）");
            }
        }
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getSubtotal());
        }

        // 3. 事务：扣库存 → 写订单 → 写明细 → 清空购物车
        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);
            try {
                for (CartItem item : items) {
                    // 条件扣减：库存不足或已下架时影响行数为 0 → 抛异常回滚
                    if (!productDao.decreaseStock(conn, item.getProductId(), item.getQuantity())) {
                        throw new BusinessException("商品「" + item.getProductName() + "」库存不足或已下架，请调整后重试");
                    }
                }

                Order order = new Order();
                order.setOrderNo(generateOrderNo());
                order.setUserId(userId);
                order.setStatus(Order.PENDING_PAYMENT);
                order.setTotalAmount(total);
                order.setReceiver(address.getReceiver());
                order.setPhone(address.getPhone());
                order.setAddress(address.getFullAddress());
                long orderId = orderDao.insert(conn, order);
                order.setId(orderId);

                for (CartItem item : items) {
                    OrderItem oi = new OrderItem();
                    oi.setOrderId(orderId);
                    oi.setProductId(item.getProductId());
                    oi.setProductName(item.getProductName());
                    oi.setUnitPrice(item.getPrice());
                    oi.setQuantity(item.getQuantity());
                    oi.setSubtotal(item.getSubtotal());
                    orderItemDao.insert(conn, oi);
                }

                cartDao.deleteByUser(conn, userId);

                conn.commit();
                log.info("下单成功：orderNo={}，共 {} 件商品，合计 {} 元",
                        order.getOrderNo(), items.size(), total);
                return order;
            } catch (RuntimeException | SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException re) {
                    log.warn("下单事务回滚失败", re);
                }
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new DataAccessException("下单失败", e);
            }
        } catch (SQLException e) {
            throw new DataAccessException("创建订单失败（获取连接）", e);
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * 模拟支付：调用支付网关 → 事务内写支付流水 + 把订单从“待付款”置为“已付款”。
     */
    public Order pay(long userId, long orderId, String method) {
        Order order = getOrderOfUser(userId, orderId);
        if (!order.isPendingPayment()) {
            throw new BusinessException("当前订单状态为「" + order.getStatusText() + "」，无需支付");
        }

        Payment payment = paymentGateway.pay(order, method);
        if (!"success".equals(payment.getStatus())) {
            throw new BusinessException("支付失败，请重试");
        }

        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);
            try {
                paymentDao.insert(conn, payment);
                if (!orderDao.markPaid(conn, orderId)) {
                    throw new BusinessException("订单状态已变化，请刷新页面后重试");
                }
                conn.commit();
            } catch (RuntimeException | SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException re) {
                    log.warn("支付事务回滚失败", re);
                }
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new DataAccessException("支付失败", e);
            }
        } catch (SQLException e) {
            throw new DataAccessException("支付失败（获取连接）", e);
        } finally {
            closeQuietly(conn);
        }
        log.info("支付成功：orderNo={}，流水号={}", order.getOrderNo(), payment.getPaymentNo());
        return orderDao.findById(orderId).orElse(order);
    }

    /** 用户取消订单：仅待付款可取消，事务内改状态并回补库存 */
    public void cancelByUser(long userId, long orderId) {
        Order order = getOrderOfUser(userId, orderId);
        if (!order.isPendingPayment()) {
            throw new BusinessException("当前订单状态为「" + order.getStatusText() + "」，不可取消");
        }
        cancelAndRestock(orderId, false);
    }

    /** 管理员取消订单：待付款或已付款可取消（已付款按模拟退款处理），事务内回补库存 */
    public void cancelByAdmin(long orderId) {
        Order order = orderDao.findById(orderId).orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.isPendingPayment() && !order.isPaid()) {
            throw new BusinessException("当前订单状态为「" + order.getStatusText() + "」，不可取消");
        }
        cancelAndRestock(orderId, true);
    }

    /** 取消订单事务：条件改状态 → 逐项回补库存 → commit */
    private void cancelAndRestock(long orderId, boolean allowPaid) {
        List<OrderItem> items = orderItemDao.findByOrderId(orderId);
        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);
            try {
                if (!orderDao.markCancelled(conn, orderId, allowPaid)) {
                    throw new BusinessException("订单状态已变化，请刷新页面后重试");
                }
                for (OrderItem item : items) {
                    productDao.increaseStock(conn, item.getProductId(), item.getQuantity());
                }
                conn.commit();
                log.info("订单已取消并回补库存：orderId={}", orderId);
            } catch (RuntimeException | SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException re) {
                    log.warn("取消订单事务回滚失败", re);
                }
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new DataAccessException("取消订单失败", e);
            }
        } catch (SQLException e) {
            throw new DataAccessException("取消订单失败（获取连接）", e);
        } finally {
            closeQuietly(conn);
        }
    }

    /** 管理员发货：仅已付款订单可发货 */
    public Order ship(long orderId) {
        Order order = orderDao.findById(orderId).orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.isPaid()) {
            throw new BusinessException("当前订单状态为「" + order.getStatusText() + "」，仅已付款订单可发货");
        }
        if (!orderDao.markShipped(orderId)) {
            throw new BusinessException("订单状态已变化，请刷新页面后重试");
        }
        log.info("订单已发货：orderId={}", orderId);
        return orderDao.findById(orderId).orElse(order);
    }

    /** 用户确认收货：已发货 → 已完成 */
    public Order confirmReceipt(long userId, long orderId) {
        Order order = getOrderOfUser(userId, orderId);
        if (!order.isShipped()) {
            throw new BusinessException("当前订单状态为「" + order.getStatusText() + "」，不可确认收货");
        }
        if (!orderDao.markCompleted(orderId, userId)) {
            throw new BusinessException("订单状态已变化，请刷新页面后重试");
        }
        return orderDao.findById(orderId).orElse(order);
    }

    /** 按 ID 取订单（管理端用，不存在抛业务异常） */
    public Order getOrder(long orderId) {
        return orderDao.findById(orderId).orElseThrow(() -> new BusinessException("订单不存在"));
    }

    /** 管理端订单分页查询（关键词 + 状态） */
    public PageResult<Order> searchForAdmin(OrderQuery query) {
        int pageSize = 10;
        query.setPageSize(pageSize);
        if (query.getStatus() != null && query.getStatus().isBlank()) {
            query.setStatus(null);
        }
        long total = orderDao.count(query);
        int totalPages = total == 0 ? 1 : (int) ((total + pageSize - 1) / pageSize);
        query.setPage(Math.min(Math.max(1, query.getPage()), totalPages));
        return new PageResult<>(orderDao.search(query), total, query.getPage(), pageSize);
    }

    /** 取订单并校验归属当前用户（防越权） */
    public Order getOrderOfUser(long userId, long orderId) {
        Order order = orderDao.findById(orderId).orElseThrow(() -> new BusinessException("订单不存在"));
        if (order.getUserId() != userId) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    /** 某用户的订单列表 */
    public List<Order> listOrders(long userId) {
        return orderDao.findByUser(userId);
    }

    /** 某订单的明细列表 */
    public List<OrderItem> listItems(long orderId) {
        return orderItemDao.findByOrderId(orderId);
    }

    /** 某订单最近一笔支付流水 */
    public Optional<Payment> latestPayment(long orderId) {
        return paymentDao.findLatestByOrderId(orderId);
    }

    /** 订单号：WS + 14 位时间 + 4 位随机数（20 位，库中有唯一索引） */
    private static String generateOrderNo() {
        String ts = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        return "WS" + ts + String.format("%04d", RANDOM.nextInt(10000));
    }

    /** 归还连接（恢复自动提交后关闭），异常仅记日志 */
    private static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException e) {
                log.warn("关闭数据库连接异常", e);
            }
        }
    }
}
