package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 订单售后，可保留多次申请历史（{@code after_sale}）。
 */
@Getter
@Setter
public class AfterSale {

    /** 售后申请 ID。 */
    private Long id;

    /** 订单 ID，申请人从订单获取。 */
    private Long orderId;

    /** 售后类型，1 退款，2 换货。 */
    private Integer serviceType;

    /** 申请说明。 */
    private String reason;

    /** 买家凭证 URL 的 JSON 数组，1 至 3 张。 */
    private String evidenceUrls;

    /** 审核状态，0 待审，1 通过，2 拒绝。 */
    private Integer reviewStatus;

    /** 审核人 ID，可为空。 */
    private Long reviewerId;

    /** 审核时间，可为空。 */
    private LocalDateTime reviewedAt;

    /** 拒绝原因，可为空。 */
    private String rejectReason;

    /** 拒绝凭证 URL 的 JSON 数组，最多 3 张，可为空。 */
    private String rejectEvidenceUrls;

    /** 换货补发物流号，可为空。 */
    private String exchangeLogisticsNo;

    /** 退款完成或换货办结时间，可为空。 */
    private LocalDateTime resolvedAt;

    /** 申请时间。 */
    private LocalDateTime createdAt;
}
