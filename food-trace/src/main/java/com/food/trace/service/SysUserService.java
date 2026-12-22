package com.food.trace.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.food.trace.domain.entity.SysUser;
import com.food.trace.domain.vo.TraceChainVO;

public interface SysUserService extends IService<SysUser> {
    SysUser login(String username, String password);
    SysUser register(String username, String password, String realName, String phone);
}
