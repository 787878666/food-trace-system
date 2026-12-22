package com.food.trace.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;

public class PageResult<T> {
    private long code = 0;
    private String msg = "";
    private long count;
    private List<T> data;

    public PageResult() {}

    public PageResult(Page<T> page) {
        this.count = page.getTotal();
        this.data = page.getRecords();
    }

    public PageResult(long count, List<T> data) {
        this.count = count;
        this.data = data;
    }

    public long getCode() { return code; }
    public void setCode(long code) { this.code = code; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
    public List<T> getData() { return data; }
    public void setData(List<T> data) { this.data = data; }
}
