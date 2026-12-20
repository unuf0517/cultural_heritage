package com.culturalheritage.mapper.projection;

import com.culturalheritage.auth.AccountIdentity;
import lombok.Getter;
import lombok.Setter;

/** 商家账号及最近一次入驻认证名称。 */
@Getter
@Setter
public class MerchantRecord extends AccountIdentity {
    private String certificationName;
}
