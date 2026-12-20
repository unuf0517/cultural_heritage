package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 图形验证码。
 */
@Getter
@Setter
public class CaptchaVO {

    /** 本次图形验证码标识。 */
    private String captchaId;

    /** 验证码图片的 Base64 数据 URI。 */
    private String image;
}
