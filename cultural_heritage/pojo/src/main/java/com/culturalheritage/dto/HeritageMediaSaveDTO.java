package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 添加或修改作品媒体。
 */
@Getter
@Setter
public class HeritageMediaSaveDTO {

    /** 媒体类型，1 图片，2 视频，3 音频，4 文档。必填。 */
    private Integer mediaType;

    /** 文件访问地址，最多 512 个字符。必填。 */
    private String fileUrl;

    /** 展示顺序，数值小的在前，≥ 0。可选。 */
    private Integer sortOrder;
}
