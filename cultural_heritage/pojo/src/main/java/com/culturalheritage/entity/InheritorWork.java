package com.culturalheritage.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 传承人与作品多对多关系（{@code inheritor_work}）。
 */
@Getter
@Setter
public class InheritorWork {

    /** 传承人 ID。 */
    private Long inheritorId;

    /** 作品 ID。 */
    private Long workId;
}
