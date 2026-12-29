package org.example.study_online.service;

import org.example.study_online.entity.Course;
import org.example.study_online.entity.User;

import java.util.List;
import java.util.Map;

public interface CourseService {
    void createCourse(Course course, User teacher);

    /**
     * 查询教师的所有课程
     */
    List<Course> listTeacherCourses(User teacher);

    /**
     * 查询学生加入的课程
     */
    List<Map<String, Object>> listStudentCourses(User student);

    /**
     * 展示课程信息
     */
    Course getCourseById(Long id);

    /**
     * 删除课程
     */
    void deleteCourse(Long courseId, User teacher);

    /**
     * 更新课程
     */
    void updateCourse(Course course, User teacher);

}
