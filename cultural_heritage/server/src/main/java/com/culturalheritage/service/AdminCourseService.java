package com.culturalheritage.service;

import com.culturalheritage.auth.AccountIdentity;
import com.culturalheritage.dto.AdminCoursePageQueryDTO;
import com.culturalheritage.dto.CourseChapterSaveDTO;
import com.culturalheritage.dto.CourseSaveDTO;
import com.culturalheritage.dto.CourseStatusDTO;
import com.culturalheritage.entity.Course;
import com.culturalheritage.entity.CourseChapter;
import com.culturalheritage.mapper.CourseAdminMapper;
import com.culturalheritage.mapper.projection.CourseRecord;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.service.support.AdminValues;
import com.culturalheritage.service.support.ViewMapper;
import com.culturalheritage.vo.CourseChapterSummaryVO;
import com.culturalheritage.vo.CourseChapterVO;
import com.culturalheritage.vo.CourseDetailVO;
import com.culturalheritage.vo.CourseVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端在线课程、章节及发布状态维护。
 */
@Service
public class AdminCourseService {
    private final LoginService login;
    private final CourseAdminMapper courses;

    public AdminCourseService(LoginService login, CourseAdminMapper courses) {
        this.login = login;
        this.courses = courses;
    }

    /**
     * 按标题、难度和发布状态分页查询课程。
     *
     * @param header 管理端 Bearer 请求头
     * @param query 查询条件
     * @return 课程分页
     */
    public PageResult list(String header, AdminCoursePageQueryDTO query) {
        login.requireAdmin(header, "course:manage");
        AdminCoursePageQueryDTO request = query == null ? new AdminCoursePageQueryDTO() : query;
        String keyword = AdminValues.text(request.getKeyword(), 200);
        Integer difficulty = AdminValues.optionalEnum(request.getDifficulty(), 1, 2, 3);
        Integer status = AdminValues.optionalEnum(request.getStatus(), 0, 1);
        int page = AdminValues.page(request.getPage());
        int size = AdminValues.pageSize(request.getPageSize());
        List<CourseRecord> rows = courses.findCourses(keyword, difficulty, status,
                AdminValues.offset(page, size), size);
        List<CourseVO> records = new ArrayList<>();
        for (CourseRecord row : rows) {
            records.add(ViewMapper.course(row, row.getChapterCount()));
        }
        return ViewMapper.page(courses.countCourses(keyword, difficulty, status), records);
    }

    /**
     * 查看课程及按顺序排列的全部有效章节。
     *
     * @param header 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @return 课程详情
     */
    public CourseDetailVO detail(String header, long courseId) {
        login.requireAdmin(header, "course:manage");
        CourseRecord course = course(courseId);
        CourseDetailVO detail = ViewMapper.courseDetail(course, course.getChapterCount());
        List<CourseChapterSummaryVO> chapters = new ArrayList<>();
        for (CourseChapter chapter : courses.findAllChapters(courseId)) {
            chapters.add(ViewMapper.chapterSummary(chapter));
        }
        detail.setChapters(chapters);
        return detail;
    }

    /**
     * 创建一份属于当前管理员的未发布课程。
     *
     * @param header 管理端 Bearer 请求头
     * @param request 课程信息
     * @return 新课程
     */
    @Transactional
    public CourseVO create(String header, CourseSaveDTO request) {
        AccountIdentity admin = login.requireAdmin(header, "course:manage");
        Course course = new Course();
        fill(course, request);
        course.setStatus(0);
        course.setCreatedBy(admin.getId());
        course.setIsDeleted(0);
        courses.insertCourse(course);
        CourseRecord saved = course(course.getId());
        return ViewMapper.course(saved, saved.getChapterCount());
    }

    /**
     * 修改未删除课程的基础信息。
     *
     * @param header 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param request 课程信息
     * @return 更新后的课程
     */
    @Transactional
    public CourseVO update(String header, long courseId, CourseSaveDTO request) {
        login.requireAdmin(header, "course:manage");
        course(courseId);
        Course course = new Course();
        course.setId(courseId);
        fill(course, request);
        courses.updateCourse(course);
        CourseRecord saved = course(courseId);
        return ViewMapper.course(saved, saved.getChapterCount());
    }

    /**
     * 软删除课程并保留历史学习记录。
     *
     * @param header 管理端 Bearer 请求头
     * @param courseId 课程 ID
     */
    @Transactional
    public void delete(String header, long courseId) {
        login.requireAdmin(header, "course:manage");
        course(courseId);
        courses.softDeleteCourse(courseId);
    }

    /**
     * 发布或撤回发布课程。
     *
     * @param header 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param request 目标发布状态
     * @return 更新后的课程
     */
    @Transactional
    public CourseVO status(String header, long courseId, CourseStatusDTO request) {
        login.requireAdmin(header, "course:manage");
        if (request == null) {
            throw AdminValues.bad("请填写课程状态");
        }
        int status = AdminValues.requiredEnum(request.getStatus(), 0, 1);
        course(courseId);
        courses.updateCourseStatus(courseId, status);
        CourseRecord saved = course(courseId);
        return ViewMapper.course(saved, saved.getChapterCount());
    }

    /**
     * 分页查询指定课程的有效章节。
     *
     * @param header 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param page 页码
     * @param pageSize 每页条数
     * @return 章节分页
     */
    public PageResult chapters(String header, long courseId, Integer page, Integer pageSize) {
        login.requireAdmin(header, "chapter:manage");
        course(courseId);
        int currentPage = AdminValues.page(page);
        int size = AdminValues.pageSize(pageSize);
        List<CourseChapter> rows = courses.findChapters(courseId, AdminValues.offset(currentPage, size), size);
        List<CourseChapterVO> records = new ArrayList<>();
        for (CourseChapter row : rows) {
            records.add(ViewMapper.chapter(row));
        }
        return ViewMapper.page(courses.countChapters(courseId), records);
    }

    /**
     * 查看指定课程下的单个章节。
     *
     * @param header 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param chapterId 章节 ID
     * @return 章节详情
     */
    public CourseChapterVO detailChapter(String header, long courseId, long chapterId) {
        login.requireAdmin(header, "chapter:manage");
        course(courseId);
        return ViewMapper.chapter(chapter(courseId, chapterId));
    }

    /**
     * 在指定课程下新增图文或视频章节。
     *
     * @param header 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param request 章节信息
     * @return 新章节
     */
    @Transactional
    public CourseChapterVO createChapter(String header, long courseId, CourseChapterSaveDTO request) {
        login.requireAdmin(header, "chapter:manage");
        course(courseId);
        if (request == null) {
            throw AdminValues.bad("请填写章节信息");
        }
        CourseChapter chapter = new CourseChapter();
        chapter.setCourseId(courseId);
        fillChapter(chapter, request, 0);
        chapter.setIsDeleted(0);
        courses.insertChapter(chapter);
        return ViewMapper.chapter(chapter(courseId, chapter.getId()));
    }

    /**
     * 修改指定课程下的章节，先校验章节归属课程。
     *
     * @param header 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param chapterId 章节 ID
     * @param request 章节信息
     * @return 更新后的章节
     */
    @Transactional
    public CourseChapterVO updateChapter(String header, long courseId, long chapterId,
                                         CourseChapterSaveDTO request) {
        login.requireAdmin(header, "chapter:manage");
        course(courseId);
        CourseChapter chapter = chapter(courseId, chapterId);
        fillChapter(chapter, request, chapter.getSortOrder());
        courses.updateChapter(chapter);
        return ViewMapper.chapter(chapter(courseId, chapterId));
    }

    /**
     * 软删除指定课程下的章节。
     *
     * @param header 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param chapterId 章节 ID
     */
    @Transactional
    public void deleteChapter(String header, long courseId, long chapterId) {
        login.requireAdmin(header, "chapter:manage");
        course(courseId);
        chapter(courseId, chapterId);
        courses.softDeleteChapter(courseId, chapterId);
    }

    private CourseRecord course(long id) {
        CourseRecord course = courses.findCourseById(id);
        if (course == null) {
            throw AdminValues.notFound("课程");
        }
        return course;
    }

    private CourseChapter chapter(long courseId, long chapterId) {
        CourseChapter chapter = courses.findChapter(courseId, chapterId);
        if (chapter == null) {
            throw AdminValues.notFound("课程章节");
        }
        return chapter;
    }

    private static void fill(Course course, CourseSaveDTO request) {
        if (request == null) {
            throw AdminValues.bad("请填写课程信息");
        }
        course.setTitle(AdminValues.required(request.getTitle(), 200));
        course.setDifficulty(AdminValues.requiredEnum(request.getDifficulty(), 1, 2, 3));
        course.setCoverUrl(AdminValues.text(request.getCoverUrl(), 512));
        course.setIntroduction(request.getIntroduction());
    }

    private static void fillChapter(CourseChapter chapter, CourseChapterSaveDTO request, int defaultSort) {
        if (request == null) {
            throw AdminValues.bad("请填写章节信息");
        }
        chapter.setTitle(AdminValues.required(request.getTitle(), 200));
        int order = request.getSortOrder() == null ? defaultSort : request.getSortOrder();
        if (order < 0) {
            throw AdminValues.bad("章节排序不能为负数");
        }
        String content = AdminValues.text(request.getContent(), Integer.MAX_VALUE);
        String video = AdminValues.text(request.getVideoUrl(), 512);
        if (content == null && video == null) {
            throw AdminValues.bad("章节至少需要提供图文或视频内容");
        }
        chapter.setSortOrder(order);
        chapter.setContent(request.getContent());
        chapter.setVideoUrl(video);
    }
}
