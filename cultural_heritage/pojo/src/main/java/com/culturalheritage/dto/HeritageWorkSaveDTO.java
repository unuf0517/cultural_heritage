package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 新增或修改非遗作品。
 */
@Getter
@Setter
public class HeritageWorkSaveDTO {

    /** 作品标题，最多 200 个字符。必填。 */
    private String title;

    /** 非遗类别，最多 50 个字符。必填。 */
    private String category;

    /** 所属地区，最多 100 个字符。可选。 */
    private String region;

    /** 作品摘要，最多 500 个字符。可选。 */
    private String summary;

    /** 作品详细介绍。可选。 */
    private String content;

    /** 封面地址，最多 512 个字符。可选。 */
    private String coverUrl;
}
