package org.example.study_online.service.imp;

import org.example.study_online.entity.CourseClass;
import org.example.study_online.repository.CourseClassRepository;
import org.example.study_online.repository.ExamClassRepository;
import org.example.study_online.repository.HomeworkClassRepository;
import org.example.study_online.repository.NotificationClassRepository;
import org.example.study_online.service.ClassStudentService;
import org.example.study_online.service.CourseClassService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseClassServiceImp implements CourseClassService {

   @Autowired
   CourseClassRepository courseClassRepository;

   @Autowired
   ClassStudentService classStudentService;

   @Autowired
   HomeworkClassRepository homeworkClassRepository;

   @Autowired
   ExamClassRepository examClassRepository;

   @Autowired
   NotificationClassRepository notificationClassRepository;

    @Override
    public boolean createClass (Long courseId, String className, String teacherAccount) {

        if (courseClassRepository.findByCourseIdAndClassName(courseId, className).isPresent()) {
            return false;
        }

        CourseClass cc = new CourseClass();
        cc.setCourseId(courseId);
        cc.setClassName(className);
        cc.setTeacherAccount(teacherAccount);

        courseClassRepository.save(cc);
        return true;
    }

    @Override
    public List<CourseClass> listByCourseId(Long courseId) {
        return courseClassRepository.findByCourseId(courseId);
    }

    @Override
    public CourseClass getClassById(Long classId) {
        return courseClassRepository.findById(classId).orElse(null);
    }

    @Override
    @Transactional
    public void deleteClass(Long classId) {
        homeworkClassRepository.deleteByCourseClassId(classId);
        examClassRepository.deleteByCourseClassId(classId);
        notificationClassRepository.deleteByCourseClassId(classId);
        classStudentService.removeAllStudentsFromClass(classId);
        courseClassRepository.deleteById(classId);
    }

}
