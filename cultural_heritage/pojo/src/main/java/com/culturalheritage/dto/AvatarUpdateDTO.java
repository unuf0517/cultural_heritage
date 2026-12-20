package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 修改头像。
 */
@Getter
@Setter
public class AvatarUpdateDTO {

    /** 头像地址，最多 512 个字符。必填。 */
    private String avatarUrl;
}
