package org.example.study_online.service;

import org.example.study_online.entity.CourseClass;

import java.util.List;

public interface CourseClassService {
    /**
     * 新建班级
     * @param courseId
     * @param className
     * @param teacherAccount
     * @return true 创建成功，false 班级名称已存在
     */
    boolean createClass(Long courseId, String className, String teacherAccount);

    List<CourseClass> listByCourseId(Long courseId);

    CourseClass getClassById(Long classId);

    void deleteClass(Long classId);

}
