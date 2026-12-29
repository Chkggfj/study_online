package org.example.study_online.service.imp;

import jakarta.transaction.Transactional;
import org.example.study_online.entity.ClassStudent;
import org.example.study_online.entity.User;
import org.example.study_online.repository.ClassStudentRepository;
import org.example.study_online.repository.UserRepository;
import org.example.study_online.service.ClassStudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ClassStudentServiceImpl implements ClassStudentService {

    @Autowired
    private ClassStudentRepository classStudentRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public void addStudentToClass(Long classId, String studentAccount) {
        if (!classStudentRepository.existsByClassIdAndStudentAccount(classId, studentAccount)) {
            ClassStudent cs = new ClassStudent();
            cs.setClassId(classId);
            cs.setStudentAccount(studentAccount);
            classStudentRepository.save(cs);
        }
    }

    @Override
    @Transactional
    public void removeStudentFromClass(Long classId, String studentAccount) {
        classStudentRepository.deleteByClassIdAndStudentAccount(classId, studentAccount);
    }

    @Override
    @Transactional
    public void removeAllStudentsFromClass(Long classId) {
        classStudentRepository.deleteByClassId(classId);
    }

    @Override
    public List<User> getStudentsByClassId(Long classId) {
        List<ClassStudent> classStudents = classStudentRepository.findByClassId(classId);
        List<User> students = new ArrayList<>();
        
        for (ClassStudent cs : classStudents) {
            User user = userRepository.findByAccount(cs.getStudentAccount());
            if (user != null) {
                students.add(user);
            }
        }
        
        return students;
    }

    @Override
    public boolean isStudentInClass(Long classId, String studentAccount) {
        return classStudentRepository.existsByClassIdAndStudentAccount(classId, studentAccount);
    }

    @Override
    public long countStudentsByClassId(Long classId) {
        return classStudentRepository.countByClassId(classId);
    }

    @Override
    public List<Long> getClassIdsByStudentAccount(String studentAccount) {
        if (studentAccount == null || studentAccount.isEmpty()) {
            return new ArrayList<>();
        }

        List<ClassStudent> classStudents = classStudentRepository.findByStudentAccount(studentAccount);
        List<Long> classIds = new ArrayList<>();
        for (ClassStudent cs : classStudents) {
            if (cs.getClassId() != null) {
                classIds.add(cs.getClassId());
            }
        }
        return classIds;
    }

    @Override
    public List<String> getStudentAccountsByClassIds(List<Long> classIds) {
        if (classIds == null || classIds.isEmpty()) {
            return new ArrayList<>();
        }
        return classStudentRepository.findStudentAccountsByClassIds(classIds);
    }
}
