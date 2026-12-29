package org.example.study_online.service;

import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.User;
import org.example.study_online.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User login(String account, String password) {
        User user = userRepository.findByAccount(account);
        if (user == null) {
            return null;
        }
        if (!user.getPassword().equals(password)) {
            return null;
        }
        return user;
    }

    /**
     * 获取当前登录用户
     * 未登录则返回 null
     */
    public User getCurrentUser(HttpSession session) {

        if (session == null) {
            return null;
        }

        Object obj = session.getAttribute("loginUser");

        if (obj instanceof User) {
            return (User) obj;
        }

        return null;
    }

    /**
     * 新增用户（由管理员创建）
     * @throws RuntimeException 账号已存在时抛出
     */
    public void add(User user) {
        if (userRepository.findByAccount(user.getAccount()) != null) {
            throw new RuntimeException("账号 " + user.getAccount() + " 已存在");
        }
        String account = user.getAccount();
        String password = "zjut" + account.substring(account.length() - 4);
        user.setPassword(password);
        userRepository.add(user);
    }


    /**
     * 根据 id 删除用户
     */
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            userRepository.deleteById(id);
        }
    }


    /**
     * 查询所有用户（管理员用）
     */
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * 根据账号查询用户
     */
    public User findByAccount(String account) {
        return userRepository.findByAccount(account);
    }


    /**
     * 分页查询用户（管理员用）
     */
    public PageResult<User> findPage(String account, int page) {

        int pageSize = 10;

        // 防止 page < 1
        if (page < 1) {
            page = 1;
        }

        int offset = (page - 1) * pageSize;

        // 1. 查询总记录数
        int totalCount = userRepository.count(account);

        // 2. 查询当前页数据
        List<User> list = userRepository.findPage(account, offset, pageSize);

        // 3. 封装分页对象
        return new PageResult<>(page, totalCount, list);
    }

    public PageResult<User> findPageByKeyword(String keyword, int page) {
        int pageSize = 10;
        int offset = (page - 1) * pageSize;

        // 关键字为空时，查全部
        if (keyword == null) {
            keyword = "";
        }

        List<User> list = userRepository.findPageByKeyword(keyword, offset, pageSize);
        int total = userRepository.countByKeyword(keyword);

        return new PageResult<>(page,total,list);
    }

    public void update(User user) {
        // 直接调用 Repository 层的 update 方法
        userRepository.update(user);
    }



}
