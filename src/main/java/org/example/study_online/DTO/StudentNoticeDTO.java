package org.example.study_online.DTO;


import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudentNoticeDTO {
    private Long id;
    private String title;
    private String content;      // 预览内容，可截取前100字
    private LocalDateTime createTime;
    private LocalDateTime publishTime;
    private String teacherName;
    private Boolean isRead;      // 当前学生是否已读
}