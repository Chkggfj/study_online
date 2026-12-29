package org.example.study_online.repository;

import org.example.study_online.entity.ClassStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassStudentRepository extends JpaRepository<ClassStudent, Long> {

    List<ClassStudent> findByClassId(Long classId);

    List<ClassStudent> findByStudentAccount(String studentAccount);

    boolean existsByClassIdAndStudentAccount(Long classId, String studentAccount);

    void deleteByClassIdAndStudentAccount(Long classId, String studentAccount);

    @Modifying
    @Query("DELETE FROM ClassStudent cs WHERE cs.classId = :classId")
    void deleteByClassId(@Param("classId") Long classId);

    @Query("SELECT cs.studentAccount FROM ClassStudent cs WHERE cs.classId IN :classIds")
    List<String> findStudentAccountsByClassIds(List<Long> classIds);

    @Query(value = "SELECT class_id FROM class_student WHERE student_account = :studentAccount", nativeQuery = true)
    List<Long> findClassIdsByStudentAccount(@Param("studentAccount") String studentAccount);

    long countByClassId(Long classId);
}
