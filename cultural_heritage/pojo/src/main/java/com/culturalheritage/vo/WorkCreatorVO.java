package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 作品创作者公开资料。
 */
@Getter
@Setter
public class WorkCreatorVO {

    /** 创作者账号 ID。 */
    private String id;

    /** 公开展示昵称，最多 50 个字符。可为空。 */
    private String nickname;
}
