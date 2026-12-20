package com.culturalheritage.service;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.dto.AfterSaleResolveDTO;
import com.culturalheritage.dto.AfterSaleReviewDTO;
import com.culturalheritage.dto.OrderPageQueryDTO;
import com.culturalheritage.dto.OrderShipDTO;
import com.culturalheritage.entity.AfterSale;
import com.culturalheritage.mapper.OrderAdminMapper;
import com.culturalheritage.mapper.projection.OrderItemRecord;
import com.culturalheritage.mapper.projection.OrderRecord;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.service.support.JsonValues;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.AfterSaleVO;
import com.culturalheritage.vo.OrderDetailVO;
import com.culturalheritage.vo.OrderItemVO;
import com.culturalheritage.vo.OrderVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端订单查询、发货和售后审核办结。
 */
@Service
public class AdminOrderService {
    private final LoginService login;
    private final OrderAdminMapper orders;

    public AdminOrderService(LoginService login, OrderAdminMapper orders) {
        this.login = login;
        this.orders = orders;
    }

    /**
     * 按订单号及派生展示状态分页查询平台全部订单。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 订单号、状态和分页条件
     * @return 订单分页
     */
    public PageResult list(String header, OrderPageQueryDTO query) {
        login.requireAdmin(header, "order:manage");
        OrderPageQueryDTO request = query == null ? new OrderPageQueryDTO() : query;
        String orderNo = AdminValues.text(request.getOrderNo(), 40);
        Integer status = AdminValues.optionalEnum(request.getStatus(), 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<OrderRecord> rows = orders.findOrders(orderNo, status, AdminValues.offset(page, size), size);
        List<Long> ids = new ArrayList<>();
        for (OrderRecord row : rows) {
            ids.add(row.getId());
        }
        Map<Long, List<OrderItemVO>> items = itemsByOrder(ids);
        List<OrderVO> records = new ArrayList<>();
        for (OrderRecord row : rows) {
            records.add(order(row, items.getOrDefault(row.getId(), new ArrayList<>())));
        }
        return ViewMapper.page(orders.countOrders(orderNo, status), records);
    }

    /**
     * 查看订单明细、收货快照、物流与售后记录。
     *
     * @param header 管理端 Bearer 请求头
     * @param orderId 订单 ID
     * @return 订单详情
     */
    public OrderDetailVO detail(String header, long orderId) {
        login.requireAdmin(header, "order:manage");
        return detailOf(order(orderId));
    }

    /**
     * 为已支付且未发货的订单登记物流并发货。
     *
     * @param header 管理端 Bearer 请求头
     * @param orderId 订单 ID
     * @param request 物流单号
     * @return 更新后的订单详情
     */
    @Transactional
    public OrderDetailVO ship(String header, long orderId, OrderShipDTO request) {
        login.requireAdmin(header, "order:ship");
        if (request == null) {
            throw AdminValues.bad("请填写物流单号");
        }
        String logisticsNo = AdminValues.required(request.getLogisticsNo(), 100);
        OrderRecord order = orders.lockOrderById(orderId);
        if (order == null) {
            throw AdminValues.notFound("订单");
        }
        if (!Integer.valueOf(1).equals(order.getStatus())) {
            throw AdminValues.conflict("只有已支付未发货订单可以发货");
        }
        if (orders.updateOrderShip(orderId, logisticsNo, LocalDateTime.now(AdminValues.ZONE)) != 1) {
            throw AdminValues.conflict("订单状态已变化");
        }
        return detailOf(order(orderId));
    }

    /**
     * 按申请时间倒序查看订单的售后历史。
     *
     * @param header 管理端 Bearer 请求头
     * @param orderId 订单 ID
     * @return 售后历史
     */
    public List<AfterSaleVO> afterSales(String header, long orderId) {
        login.requireAdmin(header, "order:manage");
        order(orderId);
        return afterSaleViews(orders.findAfterSalesByOrderIds(List.of(orderId)));
    }

    /**
     * 审核待处理的整单售后；拒绝时必须填写原因，可附不超过三张凭证。
     *
     * @param header 管理端 Bearer 请求头
     * @param afterSaleId 售后 ID
     * @param request 审核结论、拒绝原因和凭证
     * @return 更新后的售后
     */
    @Transactional
    public AfterSaleVO reviewAfterSale(String header, long afterSaleId, AfterSaleReviewDTO request) {
        AccountIdentity reviewer = login.requireAdmin(header, "after-sale:review");
        if (request == null) {
            throw AdminValues.bad("请填写审核结果");
        }
        int result = AdminValues.requiredEnum(request.getReviewStatus(), 1, 2);
        AfterSale afterSale = orders.lockAfterSaleById(afterSaleId);
        if (afterSale == null) {
            throw AdminValues.notFound("售后申请");
        }
        if (!Integer.valueOf(0).equals(afterSale.getReviewStatus())) {
            throw AdminValues.conflict("售后申请已审核");
        }
        String reason = null;
        String evidence = null;
        if (result == 2) {
            reason = AdminValues.required(request.getRejectReason(), 500);
            evidence = evidenceJson(request.getRejectEvidenceUrls());
        }
        if (orders.reviewAfterSale(afterSaleId, result, reviewer.getId(),
                LocalDateTime.now(AdminValues.ZONE), reason, evidence) != 1) {
            throw AdminValues.conflict("售后状态已变化");
        }
        return ViewMapper.afterSale(orders.findAfterSaleById(afterSaleId));
    }

    /**
     * 办结已通过的售后；退款时记录整单退款，换货时必填补发物流。
     *
     * @param header 管理端 Bearer 请求头
     * @param afterSaleId 售后 ID
     * @param request 换货补发单号或空对象
     * @return 更新后的售后
     */
    @Transactional
    public AfterSaleVO resolveAfterSale(String header, long afterSaleId, AfterSaleResolveDTO request) {
        login.requireAdmin(header, "after-sale:review");
        AfterSale afterSale = orders.lockAfterSaleById(afterSaleId);
        if (afterSale == null) {
            throw AdminValues.notFound("售后申请");
        }
        if (afterSale.getResolvedAt() != null) {
            return ViewMapper.afterSale(afterSale);
        }
        if (!Integer.valueOf(1).equals(afterSale.getReviewStatus())) {
            throw AdminValues.conflict("只有已通过的售后可以办结");
        }
        LocalDateTime now = LocalDateTime.now(AdminValues.ZONE);
        if (Integer.valueOf(1).equals(afterSale.getServiceType())) {
            OrderRecord order = orders.lockOrderById(afterSale.getOrderId());
            if (order == null) {
                throw AdminValues.notFound("订单");
            }
            if (order.getPaidAt() == null || order.getPaidAmount() == null
                    || order.getPaidAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw AdminValues.conflict("订单没有可退款金额");
            }
            if (order.getRefundedAt() != null || order.getRefundedAmount() != null
                    && order.getRefundedAmount().compareTo(BigDecimal.ZERO) > 0) {
                throw AdminValues.conflict("订单已退款");
            }
            if (orders.resolveAfterSaleRefund(afterSaleId, now) != 1
                    || orders.markOrderRefunded(order.getId(), now) != 1) {
                throw AdminValues.conflict("订单退款状态已变化");
            }
        } else if (Integer.valueOf(2).equals(afterSale.getServiceType())) {
            if (request == null) {
                throw AdminValues.bad("请填写换货补发物流单号");
            }
            String logistics = AdminValues.required(request.getExchangeLogisticsNo(), 100);
            if (orders.resolveAfterSaleExchange(afterSaleId, logistics, now) != 1) {
                throw AdminValues.conflict("售后状态已变化");
            }
        } else {
            throw AdminValues.bad("售后类型不合法");
        }
        return ViewMapper.afterSale(orders.findAfterSaleById(afterSaleId));
    }

    private OrderRecord order(long id) {
        OrderRecord order = orders.findOrderById(id);
        if (order == null) {
            throw AdminValues.notFound("订单");
        }
        return order;
    }

    private OrderDetailVO detailOf(OrderRecord order) {
        Map<Long, List<OrderItemVO>> items = itemsByOrder(List.of(order.getId()));
        OrderDetailVO detail = new OrderDetailVO();
        copyOrder(order, detail);
        detail.setItems(items.getOrDefault(order.getId(), new ArrayList<>()));
        detail.setRecipient(order.getRecipient());
        detail.setRecipientPhone(order.getRecipientPhone());
        detail.setRecipientAddress(order.getRecipientAddress());
        detail.setRemark(order.getRemark());
        detail.setLogisticsNo(order.getLogisticsNo());
        detail.setPaymentMethod(order.getPaymentMethod());
        detail.setAfterSales(afterSaleViews(orders.findAfterSalesByOrderIds(List.of(order.getId()))));
        return detail;
    }

    private static OrderVO order(OrderRecord order, List<OrderItemVO> items) {
        OrderVO vo = new OrderVO();
        copyOrder(order, vo);
        vo.setItems(items);
        return vo;
    }

    private static void copyOrder(OrderRecord order, OrderVO vo) {
        vo.setId(String.valueOf(order.getId()));
        vo.setOrderNo(order.getOrderNo());
        vo.setBuyerId(String.valueOf(order.getBuyerId()));
        vo.setMerchantId(String.valueOf(order.getMerchantId()));
        vo.setStatus(order.getStatus());
        vo.setDisplayStatus(order.getDisplayStatus());
        vo.setTotalAmount(AdminValues.money(order.getTotalAmount()));
        vo.setPaidAmount(AdminValues.money(order.getPaidAmount()));
        vo.setRefundedAmount(AdminValues.money(order.getRefundedAmount()));
        vo.setPaidAt(AdminValues.apiTime(order.getPaidAt()));
        vo.setShippedAt(AdminValues.apiTime(order.getShippedAt()));
        vo.setCompletedAt(AdminValues.apiTime(order.getCompletedAt()));
        vo.setClosedAt(AdminValues.apiTime(order.getClosedAt()));
        vo.setRefundedAt(AdminValues.apiTime(order.getRefundedAt()));
        vo.setCreatedAt(AdminValues.apiTime(order.getCreatedAt()));
    }

    private Map<Long, List<OrderItemVO>> itemsByOrder(List<Long> orderIds) {
        Map<Long, List<OrderItemVO>> result = new LinkedHashMap<>();
        if (orderIds.isEmpty()) {
            return result;
        }
        for (OrderItemRecord row : orders.findOrderItemsByOrderIds(orderIds)) {
            OrderItemVO item = new OrderItemVO();
            item.setId(String.valueOf(row.getId()));
            item.setProductId(String.valueOf(row.getProductId()));
            item.setProductTitle(row.getProductTitle());
            item.setProductCover(row.getProductCover());
            item.setUnitPrice(AdminValues.money(row.getUnitPrice()));
            item.setQuantity(row.getQuantity());
            item.setSubtotal(AdminValues.money(row.getUnitPrice()
                    .multiply(BigDecimal.valueOf(row.getQuantity()))));
            item.setReviewed(Boolean.TRUE.equals(row.getReviewed()));
            result.computeIfAbsent(row.getOrderId(), key -> new ArrayList<>()).add(item);
        }
        return result;
    }

    private static List<AfterSaleVO> afterSaleViews(List<AfterSale> rows) {
        List<AfterSaleVO> result = new ArrayList<>();
        for (AfterSale row : rows) {
            result.add(ViewMapper.afterSale(row));
        }
        return result;
    }

    private static String evidenceJson(List<String> urls) {
        if (urls == null) {
            return null;
        }
        if (urls.size() > 3) {
            throw AdminValues.bad("拒绝凭证最多三张");
        }
        List<String> values = new ArrayList<>();
        for (String url : urls) {
            values.add(AdminValues.required(url, 512));
        }
        return values.isEmpty() ? null : JsonValues.stringList(values);
    }
}
