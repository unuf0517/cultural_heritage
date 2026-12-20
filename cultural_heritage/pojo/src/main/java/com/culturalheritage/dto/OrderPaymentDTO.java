package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 模拟支付。
 */
@Getter
@Setter
public class OrderPaymentDTO {

    /** 支付方式，仅支持 mock。必填。 */
    private String paymentMethod;
}
