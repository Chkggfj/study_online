# 在线学习系统 (study_online)

基于 Spring Boot 的在线学习平台，支持管理员、教师、学生三种角色。

## 技术栈

- Java 21
- Spring Boot 3.2.1
- Spring Data JPA
- MySQL 8
- Thymeleaf
- Apache POI（Excel 批量导入）

## 功能

- **管理员**：账号管理（单个 / Excel 批量导入、删除、查询）
- **教师**：班级管理、课程管理、课件上传、作业发布与批改、考试组卷、通知发布
- **学生**：选课、课件下载、作业提交、在线考试（倒计时 + 自动交卷）、查看通知

## 环境要求

- JDK 21
- MySQL 8

## 运行

1. 创建数据库：

```sql
CREATE DATABASE studyOnlineSystem DEFAULT CHARACTER SET utf8mb4;
```

2. 设置环境变量并启动：

```bash
DB_PASSWORD=你的MySQL密码 UPLOAD_PATH=/项目绝对路径/upload/ mvnw spring-boot:run
```

> `UPLOAD_PATH` 末尾必须带 `/`，建议使用绝对路径。

3. 浏览器访问 <http://localhost:8080>
