package org.example.study_online.service.imp;

import org.example.study_online.entity.Course;
import org.example.study_online.entity.CourseClass;
import org.example.study_online.entity.User;
import org.example.study_online.repository.CourseClassRepository;
import org.example.study_online.repository.CourseJpaRepository;
import org.example.study_online.repository.CourseRepository;
import org.example.study_online.service.CourseClassService;
import org.example.study_online.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class CourseServiceImp implements CourseService {

    private CourseJpaRepository courseRepository;
    private CourseClassRepository courseClassRepository;
    private CourseRepository courseJdbcRepository;

    @Autowired
    private CourseClassService courseClassService;

    public CourseServiceImp(CourseJpaRepository courseRepository, CourseClassRepository courseClassRepository, CourseClassService courseClassService, CourseRepository courseJdbcRepository) {
        this.courseRepository = courseRepository;
        this.courseClassRepository = courseClassRepository;
        this.courseClassService = courseClassService;
        this.courseJdbcRepository = courseJdbcRepository;
    }

    @Override
    public void createCourse(Course course, User teacher) {

        course.setTeacherAccount(teacher.getAccount());

        if(course.getCoverImage() == null || course.getCoverImage().isEmpty()){
            course.setCoverImage("/images/default-course.png");
        }
        courseRepository.save(course);
    }

    @Override
    public List<Course> listTeacherCourses(User teacher) {
        if (teacher == null) {
            throw new RuntimeException("用户未登录");
        }
        return courseRepository.findByTeacherAccount(teacher.getAccount());
    }

    @Override
    public List<Map<String, Object>> listStudentCourses(User student) {
        if (student == null) {
            throw new RuntimeException("用户未登录");
        }
        return courseJdbcRepository.findCoursesByStudentAccount(student.getAccount());
    }
    @Override
    public Course getCourseById(Long courseId) {
        return courseRepository.findById(courseId).orElse(null);
    }

    @Override
    @Transactional
    public void deleteCourse(Long courseId, User teacher) {
        // 验证课程是否属于该教师
        System.out.println("Deleting course: " + courseId);
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null || !course.getTeacherAccount().equals(teacher.getAccount())) {
            throw new RuntimeException("无权删除该课程");
        }

        // 级联删除相关数据
        // 1. 获取课程下的所有班级
        List<CourseClass> classes = courseClassRepository.findByCourseId(courseId);
        System.out.println("Found " + classes.size() + " classes for course " + courseId);
        // 2. 对每个班级调用deleteClass方法，确保级联删除所有相关数据
        for (CourseClass courseClass : classes) {
            System.out.println("Deleting class: " + courseClass.getId());
            courseClassService.deleteClass(courseClass.getId());
        }

        // 3. 先删除course_class表中与该课程相关的所有记录
        System.out.println("Deleting course_class entries for course: " + courseId);
        courseClassRepository.deleteByCourseId(courseId);

        // 4. 删除课程本身
        System.out.println("Deleting course itself: " + courseId);
        try {
            courseRepository.deleteById(courseId);
            System.out.println("Course deleted successfully: " + courseId);
        } catch (Exception e) {
            System.out.println("Error deleting course: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    @Transactional
    public void updateCourse(Course course, User teacher) {
        if (teacher == null) {
            throw new RuntimeException("用户未登录");
        }
        
        // 验证课程是否属于该教师
        Course existingCourse = courseRepository.findById(course.getId()).orElse(null);
        if (existingCourse == null || !existingCourse.getTeacherAccount().equals(teacher.getAccount())) {
            throw new RuntimeException("无权修改该课程");
        }

        // 保持教师账号不变
        course.setTeacherAccount(existingCourse.getTeacherAccount());

        if(course.getCoverImage() == null || course.getCoverImage().isEmpty()){
            course.setCoverImage(existingCourse.getCoverImage());
        }

        courseRepository.save(course);
    }

    // Test method to delete course directly for testing purposes
    @Transactional
    public void deleteCourseForTest(Long courseId) {
        System.out.println("Deleting course for test: " + courseId);
        // 验证课程是否存在
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null) {
            System.out.println("Course not found: " + courseId);
            return;
        }

        // 级联删除相关数据
        // 1. 获取课程下的所有班级
        List<CourseClass> classes = courseClassRepository.findByCourseId(courseId);
        System.out.println("Found " + classes.size() + " classes for course " + courseId);
        // 2. 对每个班级调用deleteClass方法，确保级联删除所有相关数据
        for (CourseClass courseClass : classes) {
            System.out.println("Deleting class: " + courseClass.getId());
            courseClassService.deleteClass(courseClass.getId());
        }

        // 3. 先删除course_class表中与该课程相关的所有记录
        System.out.println("Deleting course_class entries for course: " + courseId);
        courseClassRepository.deleteByCourseId(courseId);

        // 4. 删除课程本身
        System.out.println("Deleting course itself: " + courseId);
        try {
            courseRepository.deleteById(courseId);
            System.out.println("Course deleted successfully: " + courseId);
        } catch (Exception e) {
            System.out.println("Error deleting course: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }





}
