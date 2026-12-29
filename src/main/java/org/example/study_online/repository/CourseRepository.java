package org.example.study_online.repository;

import org.example.study_online.entity.Course;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class CourseRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public CourseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 新建课程
     */
    public void save(Course course) {
        String sql = """
                INSERT INTO course
                (name,start_time,end_time,teacher_account,cover_image)
                VALUES (?,?,?,?,?)
                """;
        jdbcTemplate.update(
                sql,
                course.getName(),
                course.getStartTime(),
                course.getEndTime(),
                course.getTeacherAccount(),
                course.getCoverImage()
        );
    }

    /**
     * 根据教师账号查询其所有课程
     */
    public List<Course> findByTeacherAccount(String teacherAccount) {
        String sql = """
            SELECT id, name, start_time, end_time,
                   teacher_account, cover_image
            FROM course
            WHERE teacher_account = ?
            ORDER BY created_at DESC
        """;

        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Course.class),
                teacherAccount
        );
    }

    // public List<Course> findByStudentAccount(String studentAccount) {
    //     String sql = """
    //         SELECT DISTINCT c.id, c.name, c.start_time, c.end_time,
    //                c.teacher_account, c.cover_image, c.created_at, c.updated_at
    //         FROM course c
    //         JOIN course_class cc ON cc.course_id = c.id
    //         JOIN class_student cs ON cs.class_id = cc.id
    //         WHERE cs.student_account = ?
    //         ORDER BY c.created_at DESC
    //     """;

    //     return jdbcTemplate.query(
    //             sql,
    //             new BeanPropertyRowMapper<>(Course.class),
    //             studentAccount
    //     );
    // }

    public List<Map<String, Object>> findCoursesByStudentAccount(String studentAccount) {
        String sql = """
            SELECT DISTINCT 
                c.id, 
                c.name, 
                c.start_time, 
                c.end_time,
                c.cover_image AS coverImage,
                u.name AS teacher_name,
                c.created_at
            FROM course c
            JOIN course_class cc ON cc.course_id = c.id
            JOIN class_student cs ON cs.class_id = cc.id
            JOIN sys_user u ON u.account = c.teacher_account
            WHERE cs.student_account = ?
            ORDER BY c.created_at DESC
        """;
        
        return jdbcTemplate.queryForList(sql, studentAccount);
    }
    /**
     * 根据课程id查找详细信息
     */
    public Course findById(Long id) {
        String sql = """
        SELECT id, name, start_time, end_time,
               teacher_account, cover_image,
               created_at, updated_at
        FROM course
        WHERE id = ?
    """;

        return jdbcTemplate.queryForObject(
                sql,
                new BeanPropertyRowMapper<>(Course.class),
                id
        );
    }

    /**
     * 删除课程
     */
    public void deleteById(Long id) {
        String sql = "DELETE FROM course WHERE id = ?";
        try {
            int rowsAffected = jdbcTemplate.update(sql, id);
            System.out.println("Delete course rows affected: " + rowsAffected);
        } catch (Exception e) {
            System.out.println("Error deleting course: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * 更新课程
     */
    public void update(Course course) {
        String sql = "UPDATE course SET name = ?, start_time = ?, end_time = ?, cover_image = ? WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(
                sql,
                course.getName(),
                course.getStartTime(),
                course.getEndTime(),
                course.getCoverImage(),
                course.getId()
        );
        System.out.println("Updated course: " + course.getId() + ", rows affected: " + rowsAffected);
    }

}
