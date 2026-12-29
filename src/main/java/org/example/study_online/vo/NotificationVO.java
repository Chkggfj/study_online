package org.example.study_online.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationVO {

    private Long id;
    private String title;
    private LocalDateTime createTime;

    private String classNames;

    private Integer readCount;
    private Integer totalCount;
}

