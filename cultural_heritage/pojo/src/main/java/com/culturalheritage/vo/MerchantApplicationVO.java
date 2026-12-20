package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * 商家入驻申请及审批结果。
 */
@Getter
@Setter
public class MerchantApplicationVO {

    /** 入驻申请 ID。 */
    private String id;

    /** 申请人账号 ID。 */
    private String userId;

    /** 商家认证名称，最多 100 个字符。 */
    private String certificationName;

    /** 联系人姓名，最多 50 个字符。 */
    private String contactName;

    /** 联系电话，最多 20 个字符。 */
    private String contactPhone;

    /** 入驻申请说明，最多 1000 个字符。可为空。 */
    private String description;

    /** 认证材料的私有访问地址列表，每项最多 512 个字符。可为空。 */
    private List<String> credentialUrls;

    /** 创建时间，ISO 8601，含时区偏移。 */
    private OffsetDateTime createdAt;

    /** 入驻状态，0 待审，1 通过，2 拒绝。 */
    private Integer status;

    /** 审批管理员账号 ID。可为空。 */
    private String reviewerId;

    /** 审核时间，ISO 8601，含时区偏移。可为空。 */
    private OffsetDateTime reviewedAt;

    /** 申请被拒时返回，最多 500 个字符。可为空。 */
    private String rejectReason;
}
