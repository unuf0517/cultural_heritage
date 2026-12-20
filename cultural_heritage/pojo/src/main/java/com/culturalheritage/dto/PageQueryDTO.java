package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 通用分页条件。
 */
@Getter
@Setter
public class PageQueryDTO {

    /** 页码，从 1 开始，≥ 1，默认 1。可选。 */
    private Integer page = 1;

    /** 每页条数，1 至 100，默认 10。可选。 */
    private Integer pageSize = 10;
}
