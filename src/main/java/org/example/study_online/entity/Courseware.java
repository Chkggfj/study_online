package org.example.study_online.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程课件实体，关联数据库表 courseware
 */
@Entity
@Table(name = "courseware")
@Data
public class Courseware {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long courseId;

    private String filename;

    private String url;

    private Long size;

    private LocalDateTime uploadTime;

}
