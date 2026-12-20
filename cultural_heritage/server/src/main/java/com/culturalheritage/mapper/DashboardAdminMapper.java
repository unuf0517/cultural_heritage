package com.culturalheritage.mapper;

import com.culturalheritage.mapper.projection.DailyAggregate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/** 全站经营数据看板的只读聚合查询。 */
@Mapper
public interface DashboardAdminMapper {
    long countUsers();

    long countProducts();

    List<DailyAggregate> aggregatePaid(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<DailyAggregate> aggregateRefunded(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
