package org.example.study_online.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "notification")
@Data
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String content;

    private Long courseId;

    private String teacherAccount;

    private LocalDateTime createTime;

    @ManyToMany
    @JoinTable(
            name = "notification_class",
            joinColumns = @JoinColumn(name = "notification_id"),
            inverseJoinColumns = @JoinColumn(name = "class_id")
    )
    private List<CourseClass> classList;

    @Transient
    private String classNames;

    @Transient
    private Long readCount;

    @Transient
    private Long totalCount;

    // 手动添加setter方法以解决编译问题
    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public void setTeacherAccount(String teacherAccount) {
        this.teacherAccount = teacherAccount;
    }

}
