package com.culturalheritage.controller.admin;

import com.culturalheritage.dto.AdminCoursePageQueryDTO;
import com.culturalheritage.dto.CourseChapterSaveDTO;
import com.culturalheritage.dto.CourseSaveDTO;
import com.culturalheritage.dto.CourseStatusDTO;
import com.culturalheritage.result.PageResult;
import com.culturalheritage.result.Result;
import com.culturalheritage.service.AdminCourseService;
import com.culturalheritage.vo.CourseChapterVO;
import com.culturalheritage.vo.CourseDetailVO;
import com.culturalheritage.vo.CourseVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端课程及章节接口。
 */
@RestController
public class AdminCourseController {
    private final AdminCourseService service;

    public AdminCourseController(AdminCourseService service) {
        this.service = service;
    }

    /**
     * 分页查询课程及有效章节数。
     *
     * @param token 管理端 Bearer 请求头
     * @param query 标题、难度、状态和分页条件
     * @return 课程分页
     */
    @GetMapping("/admin/courses")
    public Result<PageResult> list(@RequestHeader(name = "Authorization", required = false) String token,
                                   AdminCoursePageQueryDTO query) {
        return Result.success(service.list(token, query));
    }

    /**
     * 新增未发布课程。
     *
     * @param token 管理端 Bearer 请求头
     * @param request 课程信息
     * @return 新课程
     */
    @PostMapping("/admin/courses")
    public Result<CourseVO> create(@RequestHeader(name = "Authorization", required = false) String token,
                                   @RequestBody CourseSaveDTO request) {
        return Result.success(service.create(token, request));
    }

    /**
     * 查看课程及章节目录。
     *
     * @param token 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @return 课程详情
     */
    @GetMapping("/admin/courses/{courseId}")
    public Result<CourseDetailVO> detail(@RequestHeader(name = "Authorization", required = false) String token,
                                         @PathVariable long courseId) {
        return Result.success(service.detail(token, courseId));
    }

    /**
     * 修改课程资料。
     *
     * @param token 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param request 课程信息
     * @return 更新后的课程
     */
    @PutMapping("/admin/courses/{courseId}")
    public Result<CourseVO> update(@RequestHeader(name = "Authorization", required = false) String token,
                                   @PathVariable long courseId, @RequestBody CourseSaveDTO request) {
        return Result.success(service.update(token, courseId, request));
    }

    /**
     * 软删除课程。
     *
     * @param token 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/courses/{courseId}")
    public Result<Void> delete(@RequestHeader(name = "Authorization", required = false) String token,
                               @PathVariable long courseId) {
        service.delete(token, courseId);
        return Result.success();
    }

    /**
     * 发布或撤回发布课程。
     *
     * @param token 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param request 目标发布状态
     * @return 更新后的课程
     */
    @PutMapping("/admin/courses/{courseId}/status")
    public Result<CourseVO> status(@RequestHeader(name = "Authorization", required = false) String token,
                                   @PathVariable long courseId, @RequestBody CourseStatusDTO request) {
        return Result.success(service.status(token, courseId, request));
    }

    /**
     * 分页查询课程的有效章节。
     *
     * @param token 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param page 页码
     * @param pageSize 每页条数
     * @return 章节分页
     */
    @GetMapping("/admin/courses/{courseId}/chapters")
    public Result<PageResult> chapters(@RequestHeader(name = "Authorization", required = false) String token,
                                       @PathVariable long courseId,
                                       @RequestParam(required = false) Integer page,
                                       @RequestParam(required = false) Integer pageSize) {
        return Result.success(service.chapters(token, courseId, page, pageSize));
    }

    /**
     * 在课程下新增章节。
     *
     * @param token 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param request 章节信息
     * @return 新章节
     */
    @PostMapping("/admin/courses/{courseId}/chapters")
    public Result<CourseChapterVO> createChapter(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long courseId, @RequestBody CourseChapterSaveDTO request) {
        return Result.success(service.createChapter(token, courseId, request));
    }

    /**
     * 查看指定课程下的章节。
     *
     * @param token 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param chapterId 章节 ID
     * @return 章节详情
     */
    @GetMapping("/admin/courses/{courseId}/chapters/{chapterId}")
    public Result<CourseChapterVO> chapter(@RequestHeader(name = "Authorization", required = false) String token,
                                           @PathVariable long courseId, @PathVariable long chapterId) {
        return Result.success(service.detailChapter(token, courseId, chapterId));
    }

    /**
     * 修改指定课程下的章节。
     *
     * @param token 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param chapterId 章节 ID
     * @param request 章节信息
     * @return 更新后的章节
     */
    @PutMapping("/admin/courses/{courseId}/chapters/{chapterId}")
    public Result<CourseChapterVO> updateChapter(
            @RequestHeader(name = "Authorization", required = false) String token,
            @PathVariable long courseId, @PathVariable long chapterId,
            @RequestBody CourseChapterSaveDTO request) {
        return Result.success(service.updateChapter(token, courseId, chapterId, request));
    }

    /**
     * 软删除指定课程下的章节。
     *
     * @param token 管理端 Bearer 请求头
     * @param courseId 课程 ID
     * @param chapterId 章节 ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/courses/{courseId}/chapters/{chapterId}")
    public Result<Void> deleteChapter(@RequestHeader(name = "Authorization", required = false) String token,
                                      @PathVariable long courseId, @PathVariable long chapterId) {
        service.deleteChapter(token, courseId, chapterId);
        return Result.success();
    }
}
