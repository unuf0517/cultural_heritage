package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 新增或修改收货地址。
 */
@Getter
@Setter
public class AddressSaveDTO {

    /** 收货人，最多 50 个字符。必填。 */
    private String recipient;

    /** 收货联系电话，最多 20 个字符。必填。 */
    private String phone;

    /** 省、自治区或直辖市，最多 50 个字符。必填。 */
    private String province;

    /** 城市，最多 50 个字符。必填。 */
    private String city;

    /** 区或县，最多 50 个字符。必填。 */
    private String district;

    /** 街道、门牌等详细地址，最多 255 个字符。必填。 */
    private String detail;

    /** 是否为默认地址。可选。 */
    private Boolean isDefault;
}
