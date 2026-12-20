package com.culturalheritage.mapper;

import com.culturalheritage.entity.AfterSale;
import com.culturalheritage.mapper.projection.OrderItemRecord;
import com.culturalheritage.mapper.projection.OrderRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/** 管理端订单、发货、售后审核和办结的持久化访问。 */
@Mapper
public interface OrderAdminMapper {
    List<OrderRecord> findOrders(@Param("orderNo") String orderNo, @Param("status") Integer status,
                                 @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countOrders(@Param("orderNo") String orderNo, @Param("status") Integer status);

    OrderRecord findOrderById(@Param("id") long id);

    OrderRecord lockOrderById(@Param("id") long id);

    List<OrderItemRecord> findOrderItemsByOrderIds(@Param("orderIds") Collection<Long> orderIds);

    int updateOrderShip(@Param("id") long id, @Param("logisticsNo") String logisticsNo,
                        @Param("shippedAt") LocalDateTime shippedAt);

    int markOrderRefunded(@Param("id") long id, @Param("refundedAt") LocalDateTime refundedAt);

    List<AfterSale> findAfterSalesByOrderIds(@Param("orderIds") Collection<Long> orderIds);

    AfterSale findAfterSaleById(@Param("id") long id);

    AfterSale lockAfterSaleById(@Param("id") long id);

    int reviewAfterSale(@Param("id") long id, @Param("reviewStatus") int reviewStatus,
                        @Param("reviewerId") long reviewerId, @Param("reviewedAt") LocalDateTime reviewedAt,
                        @Param("rejectReason") String rejectReason,
                        @Param("rejectEvidenceUrls") String rejectEvidenceUrls);

    int resolveAfterSaleExchange(@Param("id") long id, @Param("exchangeLogisticsNo") String exchangeLogisticsNo,
                                 @Param("resolvedAt") LocalDateTime resolvedAt);

    int resolveAfterSaleRefund(@Param("id") long id, @Param("resolvedAt") LocalDateTime resolvedAt);
}
