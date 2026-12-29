package org.example.study_online.service;

import java.util.List;

public class PageResult<T> {

    /** 当前页码 */
    private int page;

    /** 每页条数（固定 10） */
    private int pageSize = 10;

    /** 总记录数 */
    private int totalCount;

    /** 总页数 */
    private int totalPages;

    /** 当前页数据 */
    private List<T> list;

    public PageResult() {
    }

    /**
     * 构造分页对象
     */
    public PageResult(int page, int totalCount, List<T> list) {
        this.page = page;
        this.totalCount = totalCount;
        this.list = list;

        // 计算总页数（向上取整）
        this.totalPages = (int) Math.ceil(totalCount * 1.0 / pageSize);
    }

    /* -------- getter / setter -------- */

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    // pageSize 固定为 10，不建议对外暴露 set 方法
    // public void setPageSize(int pageSize) { this.pageSize = pageSize; }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
        this.totalPages = (int) Math.ceil(totalCount * 1.0 / pageSize);
    }

    public int getTotalPages() {
        return totalPages;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }
}
