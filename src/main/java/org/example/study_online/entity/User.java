package org.example.study_online.entity;

import java.time.LocalDateTime;

public class User {
    private Integer id;
    private String account;
    private String password;
    private String name;
    private String role;
    private LocalDateTime createTime;
    // 新增头像字段
    private String avatar;

    public User(){

    }
    public User(Integer id, String account, String password, String name, String role, LocalDateTime createTime) {
        this.id = id;
        this.account = account;
        this.password = password;
        this.name = name;
        this.role = role;
        this.createTime = createTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }

    public String getAccount() {
        return account;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
