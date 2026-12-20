package com.culturalheritage.mapper;

import com.culturalheritage.entity.Course;
import com.culturalheritage.entity.CourseChapter;
import com.culturalheritage.mapper.projection.CourseRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 管理端在线课程和章节的持久化访问。 */
@Mapper
public interface CourseAdminMapper {
    List<CourseRecord> findCourses(@Param("keyword") String keyword, @Param("difficulty") Integer difficulty,
                                   @Param("status") Integer status, @Param("offset") int offset,
                                   @Param("pageSize") int pageSize);

    long countCourses(@Param("keyword") String keyword, @Param("difficulty") Integer difficulty,
                      @Param("status") Integer status);

    CourseRecord findCourseById(@Param("id") long id);

    int insertCourse(Course course);

    int updateCourse(Course course);

    int updateCourseStatus(@Param("id") long id, @Param("status") int status);

    int softDeleteCourse(@Param("id") long id);

    List<CourseChapter> findChapters(@Param("courseId") long courseId, @Param("offset") int offset,
                                     @Param("pageSize") int pageSize);

    List<CourseChapter> findAllChapters(@Param("courseId") long courseId);

    long countChapters(@Param("courseId") long courseId);

    CourseChapter findChapter(@Param("courseId") long courseId, @Param("chapterId") long chapterId);

    int insertChapter(CourseChapter chapter);

    int updateChapter(CourseChapter chapter);

    int softDeleteChapter(@Param("courseId") long courseId, @Param("chapterId") long chapterId);
}
