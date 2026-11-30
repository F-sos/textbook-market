package com.campus.textbook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.common.enums.OrderStatus;
import com.campus.textbook.dto.CreateOrderDTO;
import com.campus.textbook.entity.Order;
import com.campus.textbook.entity.Review;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.mapper.OrderMapper;
import com.campus.textbook.mapper.ReviewMapper;
import com.campus.textbook.mapper.TextbookMapper;
import com.campus.textbook.mapper.UserMapper;
import com.campus.textbook.util.OrderNoGenerator;
import com.campus.textbook.vo.OrderVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单服务：下单、查询与状态流转。
 */
@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final TextbookMapper textbookMapper;
    private final UserMapper userMapper;
    private final ReviewMapper reviewMapper;
    private final MessageService messageService;

    public OrderService(OrderMapper orderMapper, TextbookMapper textbookMapper,
                        UserMapper userMapper, ReviewMapper reviewMapper,
                        MessageService messageService) {
        this.orderMapper = orderMapper;
        this.textbookMapper = textbookMapper;
        this.userMapper = userMapper;
        this.reviewMapper = reviewMapper;
        this.messageService = messageService;
    }

    /**
     * 创建订单：校验教材、原子扣减库存、生成订单并通知卖家。
     *
     * @return 订单号
     */
    @Transactional(rollbackFor = Exception.class)
    public String create(Long buyerId, CreateOrderDTO dto) {
        Textbook textbook = textbookMapper.selectById(dto.getTextbookId());
        if (textbook == null || Integer.valueOf(1).equals(textbook.getIsDeleted())) {
            throw new BusinessException("教材不存在或已下架");
        }
        if (buyerId.equals(textbook.getSellerId())) {
            throw new BusinessException("不能购买自己发布的教材");
        }
        if (!textbook.isApproved()) {
            throw new BusinessException("该教材尚未通过审核或已下架");
        }
        int quantity = dto.getQuantity() == null ? 1 : dto.getQuantity();
        if (quantity < 1 || quantity > 5) {
            throw new BusinessException("购买数量需在 1~5 之间");
        }
        if (textbook.getStock() == null || textbook.getStock() < quantity) {
            throw new BusinessException("库存不足，仅剩 " + (textbook.getStock() == null ? 0 : textbook.getStock()) + " 本");
        }
        String tradeMethod = dto.getTradeMethod() == null ? "" : dto.getTradeMethod().trim();
        if (!"PICKUP".equals(tradeMethod) && !"EXPRESS".equals(tradeMethod)) {
            throw new BusinessException("交易方式不正确");
        }
        if ("EXPRESS".equals(tradeMethod) && (dto.getAddress() == null || dto.getAddress().isBlank())) {
            throw new BusinessException("邮寄交易请填写收货地址");
        }
        // 原子扣减，避免并发超卖
        if (orderMapper.deductStock(textbook.getId(), quantity) == 0) {
            throw new BusinessException("手慢了，库存不足或商品已下架");
        }

        User buyer = userMapper.selectById(buyerId);
        BigDecimal unitPrice = textbook.getPrice() == null ? BigDecimal.ZERO : textbook.getPrice();

        Order order = new Order();
        order.setOrderNo(OrderNoGenerator.generate());
        order.setTextbookId(textbook.getId());
        order.setBuyerId(buyerId);
        order.setSellerId(textbook.getSellerId());
        order.setQuantity(quantity);
        order.setUnitPrice(unitPrice);
        order.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(quantity)));
        order.setTradeMethod(tradeMethod);
        order.setReceiverName(trim(dto.getReceiverName()));
        order.setReceiverPhone(trim(dto.getReceiverPhone()));
        order.setAddress(trim(dto.getAddress()));
        order.setRemark(trim(dto.getRemark()));
        order.setStatus(OrderStatus.PENDING_CONFIRM.name());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        String buyerName = buyer == null ? "买家" : buyer.getRealName();
        messageService.send(textbook.getSellerId(), buyerId, "ORDER", "您有新的订单",
                buyerName + " 下单购买了《" + textbook.getTitle() + "》" + quantity + " 本，请及时确认。",
                "ORDER", order.getId());
        return order.getOrderNo();
    }

    /** 我参与（买/卖/全部）的订单分页 */
    public PageResult<OrderVO> listMine(Long userId, String role, String status, int page, int size) {
        Page<OrderVO> p = new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 50));
        IPage<OrderVO> result = orderMapper.pageByUser(p, userId, blankToNull(role), blankToNull(status));
        fillStatus(result.getRecords(), userId);
        return PageResult.of(result);
    }

    /** 后台订单分页 */
    public PageResult<OrderVO> listAll(String status, String keyword, int page, int size) {
        Page<OrderVO> p = new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 50));
        IPage<OrderVO> result = orderMapper.pageAll(p, blankToNull(status), blankToNull(keyword));
        fillStatus(result.getRecords(), null);
        return PageResult.of(result);
    }

    /** 最近订单 */
    public List<OrderVO> listRecent(int limit) {
        List<OrderVO> list = orderMapper.listRecent(Math.min(Math.max(limit, 1), 20));
        fillStatus(list, null);
        return list;
    }

    /** 订单详情 */
    public OrderVO detail(String orderNo, Long viewerId, boolean admin) {
        OrderVO vo = orderMapper.selectVOByOrderNo(orderNo);
        if (vo == null) {
            throw new BusinessException("订单不存在");
        }
        if (!admin && !viewerId.equals(vo.getBuyerId()) && !viewerId.equals(vo.getSellerId())) {
            throw BusinessException.forbidden("无权查看该订单");
        }
        fillStatus(List.of(vo), admin ? null : viewerId);
        return vo;
    }

    /** 买家 / 卖家订单操作 */
    @Transactional(rollbackFor = Exception.class)
    public void act(Long userId, String orderNo, String action, String reason) {
        Order order = getByOrderNo(orderNo);
        OrderStatus current = OrderStatus.of(order.getStatus());
        if (current == null) {
            throw new BusinessException("订单状态异常");
        }
        String act = action == null ? "" : action.trim();
        String nowReason = trim(reason);
        switch (act) {
            case "accept" -> {
                requireSeller(order, userId, "只有卖家可以确认订单");
                transit(order, current, OrderStatus.PENDING_PAYMENT, "当前状态不能确认接单");
                send(order, order.getBuyerId(), userId, "订单已确认",
                        "卖家已确认订单 " + order.getOrderNo() + "，请尽快付款。");
            }
            case "reject" -> {
                requireSeller(order, userId, "只有卖家可以拒绝订单");
                requireReason(nowReason, "请填写拒绝理由");
                transit(order, current, OrderStatus.REJECTED, "当前状态不能拒绝订单");
                order.setCancelReason(nowReason);
                restoreStock(order);
                send(order, order.getBuyerId(), userId, "订单已被拒绝",
                        "卖家拒绝了订单 " + order.getOrderNo() + "，理由：" + nowReason);
            }
            case "pay" -> {
                requireBuyer(order, userId, "只有买家可以付款");
                transit(order, current, OrderStatus.PENDING_DELIVER, "当前状态不能付款");
                order.setPaidAt(LocalDateTime.now());
                send(order, order.getSellerId(), userId, "买家已付款",
                        "订单 " + order.getOrderNo() + " 买家已付款，请尽快交付。");
            }
            case "deliver" -> {
                requireSeller(order, userId, "只有卖家可以交付");
                transit(order, current, OrderStatus.PENDING_REVIEW, "当前状态不能交付");
                send(order, order.getBuyerId(), userId, "卖家已交付",
                        "订单 " + order.getOrderNo() + " 卖家已标记交付，请确认收货。");
            }
            case "receive" -> {
                requireBuyer(order, userId, "只有买家可以确认收货");
                transit(order, current, OrderStatus.COMPLETED, "当前状态不能确认收货");
                order.setCompletedAt(LocalDateTime.now());
                orderMapper.addSales(order.getTextbookId(), order.getQuantity());
                send(order, order.getSellerId(), userId, "交易已完成",
                        "订单 " + order.getOrderNo() + " 买家已确认收货，交易完成。");
            }
            case "cancel" -> {
                requireBuyer(order, userId, "只有买家可以取消订单");
                requireReason(nowReason, "请填写取消理由");
                transit(order, current, OrderStatus.CANCELLED, "当前状态不能取消订单");
                order.setCancelReason(nowReason);
                restoreStock(order);
                send(order, order.getSellerId(), userId, "订单已取消",
                        "买家取消了订单 " + order.getOrderNo() + "，理由：" + nowReason);
            }
            case "refund" -> {
                requireBuyer(order, userId, "只有买家可以申请退款");
                requireReason(nowReason, "请填写退款理由");
                transit(order, current, OrderStatus.REFUNDING, "当前状态不能申请退款");
                order.setRefundReason(nowReason);
                send(order, order.getSellerId(), userId, "买家申请退款",
                        "订单 " + order.getOrderNo() + " 买家申请退款，理由：" + nowReason);
            }
            default -> throw new BusinessException("不支持的订单操作");
        }
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    /** 管理员订单仲裁 */
    @Transactional(rollbackFor = Exception.class)
    public void adminAct(Long adminId, String orderNo, String action, String reason) {
        Order order = getByOrderNo(orderNo);
        OrderStatus current = OrderStatus.of(order.getStatus());
        if (current == null) {
            throw new BusinessException("订单状态异常");
        }
        String act = action == null ? "" : action.trim();
        String nowReason = trim(reason);
        switch (act) {
            case "refundApprove" -> {
                transit(order, current, OrderStatus.REFUNDED, "当前状态不能同意退款");
                order.setRefundReason(appendReason(order.getRefundReason(), "平台同意退款：" + defaultValue(nowReason, "无")));
                restoreStock(order);
                send(order, order.getBuyerId(), adminId, "退款已通过",
                        "订单 " + order.getOrderNo() + " 的退款申请已通过，款项将原路退回。");
                send(order, order.getSellerId(), adminId, "退款已通过",
                        "订单 " + order.getOrderNo() + " 的退款申请已通过，库存已恢复。");
            }
            case "refundReject" -> {
                transit(order, current, OrderStatus.PENDING_PAYMENT, "当前状态不能驳回退款");
                order.setRefundReason(appendReason(order.getRefundReason(), "平台驳回：" + defaultValue(nowReason, "无")));
                send(order, order.getBuyerId(), adminId, "退款申请被驳回",
                        "订单 " + order.getOrderNo() + " 的退款申请被驳回，理由：" + defaultValue(nowReason, "无"));
            }
            case "close" -> {
                List<OrderStatus> closable = List.of(OrderStatus.PENDING_CONFIRM,
                        OrderStatus.PENDING_PAYMENT, OrderStatus.PENDING_DELIVER);
                if (!closable.contains(current)) {
                    throw new BusinessException("当前状态不能关闭订单");
                }
                transit(order, current, OrderStatus.CANCELLED, "当前状态不能关闭订单");
                order.setCancelReason(appendReason(order.getCancelReason(), "平台关闭：" + defaultValue(nowReason, "无")));
                restoreStock(order);
                send(order, order.getBuyerId(), adminId, "订单已关闭",
                        "订单 " + order.getOrderNo() + " 已被平台关闭，理由：" + defaultValue(nowReason, "无"));
                send(order, order.getSellerId(), adminId, "订单已关闭",
                        "订单 " + order.getOrderNo() + " 已被平台关闭，库存已恢复。");
            }
            default -> throw new BusinessException("不支持的仲裁操作");
        }
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    /** 按 ID 查询订单（订单参与者或管理员） */
    public Order getForParticipant(Long orderId, Long userId, boolean admin) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!admin && !order.isParticipant(userId)) {
            throw BusinessException.forbidden("无权查看该订单");
        }
        return order;
    }

    /** 根据订单号查实体 */
    public Order getByOrderNo(String orderNo) {
        Order order = orderMapper.selectOne(Wrappers.<Order>lambdaQuery()
                .eq(Order::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    private void transit(Order order, OrderStatus current, OrderStatus target, String message) {
        if (!current.canTransitTo(target)) {
            throw new BusinessException(message);
        }
        order.setStatus(target.name());
    }

    private void restoreStock(Order order) {
        orderMapper.restoreStock(order.getTextbookId(), order.getQuantity());
    }

    private void requireBuyer(Order order, Long userId, String message) {
        if (!order.isBuyer(userId)) {
            throw BusinessException.forbidden(message);
        }
    }

    private void requireSeller(Order order, Long userId, String message) {
        if (!order.isSeller(userId)) {
            throw BusinessException.forbidden(message);
        }
    }

    private void requireReason(String reason, String message) {
        if (reason == null || reason.length() < 2) {
            throw new BusinessException(message);
        }
    }

    private void send(Order order, Long receiverId, Long senderId, String title, String content) {
        messageService.send(receiverId, senderId, "ORDER", title, content, "ORDER", order.getId());
    }

    private void fillStatus(List<OrderVO> records, Long viewerId) {
        for (OrderVO vo : records) {
            OrderStatus status = OrderStatus.of(vo.getStatus());
            vo.setStatusDesc(status == null ? vo.getStatus() : status.getDesc());
            vo.setReviewed(false);
            if (viewerId != null) {
                Review review = reviewMapper.selectByOrderAndReviewer(vo.getId(), viewerId);
                vo.setReviewed(review != null);
                vo.setMyReviewId(review == null ? null : review.getId());
            }
        }
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private String defaultValue(String s, String fallback) {
        return s == null || s.isBlank() ? fallback : s;
    }

    private String appendReason(String old, String add) {
        return old == null || old.isBlank() ? add : old + "；" + add;
    }
}
