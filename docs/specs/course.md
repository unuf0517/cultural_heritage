# 在线课程

R06；course、course_chapter、study_record；OpenAPI Courses。

- 前台标题及难度查询，仅已发布未删除课程/章节；章节按 sort_order、id 排序，课程展示章节数。
- 后台课程创建人使用 created_by_admin_id 关联 sys_admin；标题、难度、状态筛选，课程增改删、发布，章节增改删，支持图文及视频。
- 每个用户每门课一条续播记录，更新 last_chapter_id、position_seconds、progress、updated_at。校验章节归属及可见性，进度 0-100、播放秒数非负。D08 决定精度；最后章节被删除时返回可用章节恢复。

验收：隐藏课程/章节不可公开访问，章节数准确，续读、非法章节与越权更新得到正确处理。
