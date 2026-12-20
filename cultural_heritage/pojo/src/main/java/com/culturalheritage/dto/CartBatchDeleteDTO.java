package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 批量删除购物车条目。
 */
@Getter
@Setter
public class CartBatchDeleteDTO {

    /** 所选购物车条目 ID 列表，去重且全部归本人，1 至 100 项。必填。 */
    private List<String> cartItemIds;
}
