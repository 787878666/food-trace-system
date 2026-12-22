package com.food.trace.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.food.trace.common.R;
import com.food.trace.domain.entity.SysUser;
import com.food.trace.mapper.SysUserMapper;
import com.food.trace.service.SysUserService;
import org.springframework.stereotype.Service;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
    @Override
    public SysUser login(String username, String password) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username)
               .eq(SysUser::getPassword, password)
               .eq(SysUser::getStatus, 1);
        return getOne(wrapper);
    }

    @Override
    public SysUser register(String username, String password, String realName, String phone) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<SysUser> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(SysUser::getUsername, username);
        if (getOne(checkWrapper) != null) {
            throw new RuntimeException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealName(realName);
        user.setPhone(phone);
        user.setRole("user");
        user.setStatus(1);
        save(user);
        user.setPassword(null);
        return user;
    }
}
