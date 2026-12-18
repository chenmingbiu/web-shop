package com.chenmingbiu.shop.service;

import com.chenmingbiu.shop.dao.EmailLogDao;
import com.chenmingbiu.shop.dao.OrderDao;
import com.chenmingbiu.shop.dao.OrderItemDao;
import com.chenmingbiu.shop.dao.UserDao;
import com.chenmingbiu.shop.model.EmailLog;
import com.chenmingbiu.shop.model.Order;
import com.chenmingbiu.shop.model.OrderItem;
import com.chenmingbiu.shop.model.User;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Properties;

/**
 * 邮件通知服务：订单确认、发货通知。
 * <p>
 * SMTP 参数来自环境变量（MAIL_HOST / MAIL_PORT / MAIL_USERNAME / MAIL_PASSWORD / MAIL_FROM / MAIL_SSL），
 * 授权码不入库不入仓。每封邮件先写 email_logs（pending）再发，结果回写 sent / failed，
 * 发送失败不抛出异常 —— 不影响主流程（支付、发货）成功。
 */
@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final EmailLogDao emailLogDao;
    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final UserDao userDao;

    public MailService(EmailLogDao emailLogDao, OrderDao orderDao, OrderItemDao orderItemDao, UserDao userDao) {
        this.emailLogDao = emailLogDao;
        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
        this.userDao = userDao;
    }

    /** 支付成功 → 订单确认邮件，返回本次台账记录 */
    public EmailLog sendOrderConfirm(long orderId) {
        Order order = orderDao.findById(orderId).orElse(null);
        if (order == null) {
            return null;
        }
        User user = userDao.findById(order.getUserId()).orElse(null);
        if (user == null) {
            return null;
        }
        List<OrderItem> items = orderItemDao.findByOrderId(orderId);
        String subject = "【web-shop】订单确认 — " + order.getOrderNo();
        String html = buildOrderConfirmHtml(order, items, user);
        return sendAndLog(orderId, EmailLog.TYPE_ORDER_CONFIRM, user.getEmail(), subject, html);
    }

    /** 发货 → 发货通知邮件，返回本次台账记录 */
    public EmailLog sendShipNotify(long orderId) {
        Order order = orderDao.findById(orderId).orElse(null);
        if (order == null) {
            return null;
        }
        User user = userDao.findById(order.getUserId()).orElse(null);
        if (user == null) {
            return null;
        }
        List<OrderItem> items = orderItemDao.findByOrderId(orderId);
        String subject = "【web-shop】已发货通知 — " + order.getOrderNo();
        String html = buildShipNotifyHtml(order, items, user);
        return sendAndLog(orderId, EmailLog.TYPE_SHIP_NOTIFY, user.getEmail(), subject, html);
    }

    /** 某订单的通知邮件记录（新记录在前） */
    public List<EmailLog> listByOrder(long orderId) {
        return emailLogDao.findByOrderId(orderId);
    }

    /** 写台账 → 发送 → 回写结果（失败只记录，不抛异常） */
    private EmailLog sendAndLog(long orderId, String type, String recipient, String subject, String html) {
        EmailLog entry = new EmailLog();
        entry.setOrderId(orderId);
        entry.setType(type);
        entry.setRecipient(recipient);
        entry.setSubject(subject);
        entry.setStatus("pending");
        long id = emailLogDao.insert(entry);
        entry.setId(id);
        try {
            send(recipient, subject, html);
            emailLogDao.updateSent(id);
            entry.setStatus("sent");
            log.info("邮件已发送：{} -> {}", subject, recipient);
        } catch (Exception e) {
            String msg = e.getClass().getSimpleName() + ": "
                    + (e.getMessage() == null ? "" : e.getMessage());
            if (msg.length() > 480) {
                msg = msg.substring(0, 480);
            }
            emailLogDao.updateFailed(id, msg);
            entry.setStatus("failed");
            entry.setErrorMsg(msg);
            log.warn("邮件发送失败：{} -> {}：{}", subject, recipient, msg);
        }
        return entry;
    }

    /** 按环境变量配置的 SMTP 参数发送一封 HTML 邮件 */
    private void send(String recipient, String subject, String html) throws MessagingException {
        String host = env("MAIL_HOST", "");
        if (host.isBlank()) {
            throw new MessagingException("未配置邮件服务（环境变量 MAIL_HOST 为空）");
        }
        String port = env("MAIL_PORT", "465");
        String username = env("MAIL_USERNAME", "");
        String password = env("MAIL_PASSWORD", "");
        String from = env("MAIL_FROM", username.isEmpty() ? "no-reply@webshop.local" : username);
        boolean ssl = !"false".equalsIgnoreCase(env("MAIL_SSL", "true"));

        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);
        // 让自动生成的 Message-ID 使用发件域名（如 @126.com），而不是容器主机名（容器 ID），提高收件方评分
        props.put("mail.from", from);
        props.put("mail.smtp.connectiontimeout", "8000");
        props.put("mail.smtp.timeout", "8000");
        props.put("mail.smtp.writetimeout", "8000");
        if (ssl) {
            props.put("mail.smtp.ssl.enable", "true");
        }
        if (!username.isEmpty()) {
            props.put("mail.smtp.auth", "true");
        }

        Session session;
        if (!username.isEmpty()) {
            final String authUser = username;
            final String authPass = password;
            session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(authUser, authPass);
                }
            });
        } else {
            session = Session.getInstance(props);
        }

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipient));
        message.setSubject(subject, "UTF-8");
        message.setContent(html, "text/html; charset=UTF-8");
        Transport.send(message);
    }

    /** 拼订单确认邮件正文（HTML） */
    private String buildOrderConfirmHtml(Order order, List<OrderItem> items, User user) {
        StringBuilder sb = new StringBuilder();
        sb.append(wrapStart("订单确认"));
        sb.append("<p>亲爱的 ").append(esc(user.getUsername())).append("，您好！</p>");
        sb.append("<p>您的订单已支付成功，我们会尽快为您安排发货。订单信息如下：</p>");
        sb.append(metaBlock(order, true));
        sb.append(itemsTable(items));
        sb.append("<p style=\"font-size:16px\"><b>订单总额：¥").append(order.getTotalAmount()).append("</b></p>");
        sb.append(receiverBlock(order));
        sb.append(wrapEnd());
        return sb.toString();
    }

    /** 拼发货通知邮件正文（HTML） */
    private String buildShipNotifyHtml(Order order, List<OrderItem> items, User user) {
        StringBuilder sb = new StringBuilder();
        sb.append(wrapStart("发货通知"));
        sb.append("<p>亲爱的 ").append(esc(user.getUsername())).append("，您好！</p>");
        sb.append("<p>您订单中的商品已发货，请注意查收。</p>");
        sb.append(metaBlock(order, false));
        sb.append(itemsTable(items));
        sb.append(receiverBlock(order));
        sb.append(wrapEnd());
        return sb.toString();
    }

    /** 邮件正文外层容器开始标签 + 标题 */
    private static String wrapStart(String title) {
        return "<div style=\"font-family:'Microsoft YaHei',Arial,sans-serif;max-width:640px;margin:0 auto;color:#222;line-height:1.6\">"
                + "<h2 style=\"color:#0f6b5c\">" + title + "</h2>";
    }

    /** 邮件正文收尾（免责说明 + 容器闭合） */
    private static String wrapEnd() {
        return "<p style=\"color:#888;font-size:12px\">本邮件由 web-shop 在线购物网站自动发送，请勿直接回复。</p></div>";
    }

    /** 订单号 / 时间 / 状态等元信息段落 */
    private static String metaBlock(Order order, boolean withPaid) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("<p><b>订单号：</b>").append(order.getOrderNo()).append("<br>");
        sb.append("<b>下单时间：</b>").append(fmt.format(order.getCreatedAt())).append("<br>");
        sb.append("<b>订单状态：</b>").append(order.getStatusText()).append("<br>");
        if (withPaid && order.getPaidAt() != null) {
            sb.append("<b>支付时间：</b>").append(fmt.format(order.getPaidAt())).append("<br>");
        }
        if (order.getShippedAt() != null) {
            sb.append("<b>发货时间：</b>").append(fmt.format(order.getShippedAt())).append("<br>");
        }
        sb.append("</p>");
        return sb.toString();
    }

    /** 商品明细表格 */
    private static String itemsTable(List<OrderItem> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("<table border=\"1\" cellspacing=\"0\" cellpadding=\"6\" "
                + "style=\"border-collapse:collapse;width:100%;font-size:14px\">");
        sb.append("<tr style=\"background:#f2f7f6\"><th align=\"left\">商品</th><th>单价</th><th>数量</th><th>小计</th></tr>");
        for (OrderItem it : items) {
            sb.append("<tr><td>").append(esc(it.getProductName())).append("</td>")
                    .append("<td align=\"right\">¥").append(it.getUnitPrice()).append("</td>")
                    .append("<td align=\"center\">").append(it.getQuantity()).append("</td>")
                    .append("<td align=\"right\">¥").append(it.getSubtotal()).append("</td></tr>");
        }
        sb.append("</table>");
        return sb.toString();
    }

    /** 收货信息段落 */
    private static String receiverBlock(Order order) {
        return "<p><b>收货信息：</b>" + esc(order.getReceiver()) + "　" + esc(order.getPhone())
                + "<br>" + esc(order.getAddress()) + "</p>";
    }

    /** HTML 转义，防注入 */
    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    /** 读环境变量，未设置或空白时取默认值 */
    private static String env(String key, String defaultValue) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? defaultValue : v.trim();
    }
}
