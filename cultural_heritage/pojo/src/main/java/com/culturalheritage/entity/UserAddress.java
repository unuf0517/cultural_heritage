package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 用户常用收货地址（{@code user_address}）。
 */
@Getter
@Setter
public class UserAddress {

    /** 地址 ID。 */
    private Long id;

    /** 用户 ID。 */
    private Long userId;

    /** 收货人。 */
    private String recipient;

    /** 收货联系电话。 */
    private String phone;

    /** 省份。 */
    private String province;

    /** 城市。 */
    private String city;

    /** 区县。 */
    private String district;

    /** 详细地址。 */
    private String detail;

    /** 地址类型，0 普通地址，1 默认地址。 */
    private Integer isDefault;
}
