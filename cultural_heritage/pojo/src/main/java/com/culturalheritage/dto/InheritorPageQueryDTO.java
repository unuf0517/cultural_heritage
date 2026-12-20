package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 传承人查询条件。
 */
@Getter
@Setter
public class InheritorPageQueryDTO extends PageQueryDTO {

    /** 传承人姓名，最多 50 个字符。可选。 */
    private String name;

    /** 传承人称号，最多 100 个字符。可选。 */
    private String title;

    /** 所属地区，最多 100 个字符。可选。 */
    private String region;
}
