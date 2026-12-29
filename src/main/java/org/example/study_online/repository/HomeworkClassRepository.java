package org.example.study_online.repository;

import org.example.study_online.entity.HomeworkClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HomeworkClassRepository extends JpaRepository<HomeworkClass, Long> {

    // 根据作业ID查询绑定的班级
    List<HomeworkClass> findByHomeworkId(Long homeworkId);

    // 根据班级ID查询绑定的作业
    List<HomeworkClass> findByCourseClassId(Long courseClassId);
    // 根据作业ID删除绑定关系
    void deleteByHomeworkId(Long homeworkId);

    // 根据班级ID删除绑定关系
    @Modifying
    @Query("DELETE FROM HomeworkClass hc WHERE hc.courseClass.id = :classId")
    void deleteByCourseClassId(@Param("classId") Long classId);

} 
