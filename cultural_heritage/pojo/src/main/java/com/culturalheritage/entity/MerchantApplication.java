package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 商家入驻及审批历史（{@code merchant_application}）。
 */
@Getter
@Setter
public class MerchantApplication {

    /** 申请 ID。 */
    private Long id;

    /** 申请人账号 ID。 */
    private Long userId;

    /** 认证名称或商家名称。 */
    private String certificationName;

    /** 联系人真实姓名。 */
    private String contactName;

    /** 认证联系电话。 */
    private String contactPhone;

    /** 入驻申请说明，可为空。 */
    private String description;

    /** 认证材料 URL 的 JSON 数组，可为空。 */
    private String credentialUrls;

    /** 状态，0 待审，1 通过，2 拒绝。 */
    private Integer status;

    /** 审核管理员 ID，可为空。 */
    private Long reviewerId;

    /** 审核时间，可为空。 */
    private LocalDateTime reviewedAt;

    /** 拒绝原因，可为空。 */
    private String rejectReason;

    /** 申请时间。 */
    private LocalDateTime createdAt;
}
