package org.example.study_online.service;

import org.example.study_online.entity.User;

import java.util.List;

public interface ClassStudentService {

    void addStudentToClass(Long classId, String studentAccount);

    void removeStudentFromClass(Long classId, String studentAccount);

    void removeAllStudentsFromClass(Long classId);

    List<User> getStudentsByClassId(Long classId);

    boolean isStudentInClass(Long classId, String studentAccount);

    long countStudentsByClassId(Long classId);

    List<String> getStudentAccountsByClassIds(List<Long> classIds);

    List<Long> getClassIdsByStudentAccount(String studentAccount);
}
