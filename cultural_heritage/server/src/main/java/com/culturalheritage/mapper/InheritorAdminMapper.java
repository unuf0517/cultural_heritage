package com.culturalheritage.mapper;

import com.culturalheritage.entity.Inheritor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/** 管理端传承人及传承人与作品关联的持久化访问。 */
@Mapper
public interface InheritorAdminMapper {
    List<Inheritor> findInheritors(@Param("name") String name, @Param("title") String title,
                                   @Param("region") String region, @Param("offset") int offset,
                                   @Param("pageSize") int pageSize);

    long countInheritors(@Param("name") String name, @Param("title") String title,
                         @Param("region") String region);

    Inheritor findInheritorById(@Param("id") long id);

    List<Inheritor> findInheritorsByWorkId(@Param("workId") long workId);

    int insertInheritor(Inheritor inheritor);

    int updateInheritor(Inheritor inheritor);

    int softDeleteInheritor(@Param("id") long id);

    List<Long> findWorkIdsByInheritorIds(@Param("ids") Collection<Long> inheritorIds);

    int deleteLinksByInheritorIds(@Param("ids") Collection<Long> inheritorIds);

    int insertLinks(@Param("inheritorId") long inheritorId, @Param("workIds") Collection<Long> workIds);
}
