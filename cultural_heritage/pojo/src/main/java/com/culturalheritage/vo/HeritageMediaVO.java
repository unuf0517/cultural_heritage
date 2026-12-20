package com.culturalheritage.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 作品媒体。
 */
@Getter
@Setter
public class HeritageMediaVO {

    /** 媒体 ID。 */
    private String id;

    /** 非遗作品 ID。 */
    private String workId;

    /** 媒体类型，1 图片，2 视频，3 音频，4 文档。 */
    private Integer mediaType;

    /** 文件访问地址，最多 512 个字符。 */
    private String fileUrl;

    /** 展示顺序，数值小的在前，≥ 0。 */
    private Integer sortOrder;
}
