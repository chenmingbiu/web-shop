package com.chenmingbiu.shop.service;

import com.chenmingbiu.shop.dao.CartDao;
import com.chenmingbiu.shop.dao.ProductDao;
import com.chenmingbiu.shop.exception.BusinessException;
import com.chenmingbiu.shop.model.CartItem;
import com.chenmingbiu.shop.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 购物车业务：加购（同商品累加数量）、改数量（受库存约束）、删除、合计。
 */
@Service
public class CartService {

    private final CartDao cartDao;
    private final ProductDao productDao;

    public CartService(CartDao cartDao, ProductDao productDao) {
        this.cartDao = cartDao;
        this.productDao = productDao;
    }

    /** 查询用户购物车（含商品展示信息） */
    public List<CartItem> listCart(long userId) {
        return cartDao.findByUser(userId);
    }

    /** 加入购物车：已存在则数量累加；总数不得超过当前库存 */
    public void addToCart(long userId, long productId, int quantity) {
        if (quantity < 1) {
            throw new BusinessException("数量至少为 1");
        }
        Product product = productDao.findById(productId).orElseThrow(() -> new BusinessException("商品不存在"));
        if (!product.isOnSale()) {
            throw new BusinessException("商品已下架");
        }
        Optional<CartItem> existing = cartDao.findByUserAndProduct(userId, productId);
        int target = existing.map(CartItem::getQuantity).orElse(0) + quantity;
        if (target > product.getStock()) {
            throw new BusinessException("库存不足，当前库存 " + product.getStock() + " 件");
        }
        if (existing.isPresent()) {
            cartDao.updateQuantity(existing.get().getId(), userId, target);
        } else {
            cartDao.insert(userId, productId, quantity);
        }
    }

    /** 修改购物车条目数量：校验归属与库存 */
    public void updateQuantity(long userId, long itemId, int quantity) {
        if (quantity < 1) {
            throw new BusinessException("数量至少为 1");
        }
        CartItem item = cartDao.findByIdAndUser(itemId, userId)
                .orElseThrow(() -> new BusinessException("购物车条目不存在"));
        Product product = productDao.findById(item.getProductId())
                .orElseThrow(() -> new BusinessException("商品不存在"));
        if (quantity > product.getStock()) {
            throw new BusinessException("库存不足，当前库存 " + product.getStock() + " 件");
        }
        cartDao.updateQuantity(itemId, userId, quantity);
    }

    /** 删除购物车条目（校验归属） */
    public void removeItem(long userId, long itemId) {
        if (!cartDao.deleteByIdAndUser(itemId, userId)) {
            throw new BusinessException("购物车条目不存在");
        }
    }

    /** 购物车商品总价 */
    public BigDecimal totalOf(List<CartItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }
}
