package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 新增或修改传承人。
 */
@Getter
@Setter
public class InheritorSaveDTO {

    /** 传承人姓名，最多 50 个字符。必填。 */
    private String name;

    /** 传承人称号，最多 100 个字符。可选。 */
    private String title;

    /** 所属地区，最多 100 个字符。可选。 */
    private String region;

    /** 头像地址，最多 512 个字符。可选。 */
    private String avatarUrl;

    /** 传承经历和技艺介绍。可选。 */
    private String introduction;
}
