package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * 售后记录。
 */
@Getter
@Setter
public class AfterSaleVO {

    /** 售后申请 ID。 */
    private String id;

    /** 订单 ID。 */
    private String orderId;

    /** 售后类型，1 退款，2 换货。 */
    private Integer serviceType;

    /** 售后申请说明，最多 1000 个字符。 */
    private String reason;

    /** 申请凭证的私有图片地址，1 至 3 项，每项最多 512 个字符。 */
    private List<String> evidenceUrls;

    /** 审核状态，0 待审，1 通过，2 拒绝。 */
    private Integer reviewStatus;

    /** 审核人账号 ID。可为空。 */
    private String reviewerId;

    /** 审核时间，ISO 8601，含时区偏移。可为空。 */
    private OffsetDateTime reviewedAt;

    /** 审核拒绝时返回，最多 500 个字符。可为空。 */
    private String rejectReason;

    /** 拒绝申请时附带的私有凭证地址，最多 3 项，每项最多 512 个字符。可为空。 */
    private List<String> rejectEvidenceUrls;

    /** 换货补发后返回物流单号，最多 100 个字符。可为空。 */
    private String exchangeLogisticsNo;

    /** 退款或换货办结时间，ISO 8601，含时区偏移。可为空。 */
    private OffsetDateTime resolvedAt;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;
}
