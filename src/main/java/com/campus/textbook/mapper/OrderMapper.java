package com.campus.textbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.textbook.entity.Order;
import com.campus.textbook.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单 Mapper。
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /** 买家或卖家视角的订单分页 */
    IPage<OrderVO> pageByUser(IPage<OrderVO> page,
                             @Param("userId") Long userId,
                             @Param("role") String role,
                             @Param("status") String status);

    /** 后台全量订单分页 */
    IPage<OrderVO> pageAll(IPage<OrderVO> page,
                           @Param("status") String status,
                           @Param("keyword") String keyword);

    /** 按订单号查询视图 */
    OrderVO selectVOByOrderNo(@Param("orderNo") String orderNo);

    /** 最近订单（后台看板） */
    List<OrderVO> listRecent(@Param("limit") int limit);

    /** 原子扣减库存：库存足够才扣，返回受影响行数 */
    int deductStock(@Param("textbookId") Long textbookId, @Param("quantity") int quantity);

    /** 回滚库存 */
    int restoreStock(@Param("textbookId") Long textbookId, @Param("quantity") int quantity);

    /** 成交后累加销量 */
    int addSales(@Param("textbookId") Long textbookId, @Param("quantity") int quantity);

    /** 已支付订单总金额 */
    BigDecimal sumCompletedAmount();

    /** 按状态统计订单数 */
    long countByStatus(@Param("status") String status);
}
