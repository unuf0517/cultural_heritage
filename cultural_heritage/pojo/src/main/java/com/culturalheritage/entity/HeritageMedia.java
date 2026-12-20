package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 非遗作品多媒体（{@code heritage_media}）。
 */
@Getter
@Setter
public class HeritageMedia {

    /** 媒体 ID。 */
    private Long id;

    /** 作品 ID。 */
    private Long workId;

    /** 媒体类型，1 图片，2 视频，3 音频，4 文档。 */
    private Integer mediaType;

    /** 媒体地址。 */
    private String fileUrl;

    /** 展示顺序。 */
    private Integer sortOrder;
}
