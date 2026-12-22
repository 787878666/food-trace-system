package com.food.trace.common;

import java.util.HashMap;

public class R extends HashMap<String, Object> {
    private static final long serialVersionUID = 1L;

    public static R ok() {
        R r = new R();
        r.put("code", 200);
        r.put("msg", "success");
        return r;
    }

    public static R ok(String msg) {
        R r = ok();
        r.put("msg", msg);
        return r;
    }

    public static R error() {
        R r = new R();
        r.put("code", 500);
        r.put("msg", "服务器内部错误");
        return r;
    }

    public static R error(String msg) {
        R r = error();
        r.put("msg", msg);
        return r;
    }

    public static R error(int code, String msg) {
        R r = new R();
        r.put("code", code);
        r.put("msg", msg);
        return r;
    }

    @Override
    public R put(String key, Object value) {
        super.put(key, value);
        return this;
    }
}
