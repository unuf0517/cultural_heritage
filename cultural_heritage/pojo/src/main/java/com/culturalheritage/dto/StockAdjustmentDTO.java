package com.culturalheritage.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 库存调整。
 */
@Getter
@Setter
public class StockAdjustmentDTO {

    /** 库存变化量，正数入库，负数出库，不能为 0。必填。 */
    private Integer delta;
}
