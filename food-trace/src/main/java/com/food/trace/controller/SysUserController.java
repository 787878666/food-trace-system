package com.food.trace.controller;

import com.food.trace.common.R;
import com.food.trace.common.UserContext;
import com.food.trace.domain.dto.LoginDTO;
import com.food.trace.domain.dto.RegisterDTO;
import com.food.trace.domain.entity.SysUser;
import com.food.trace.service.SysUserService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @PostMapping("/login")
    public R login(@RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        SysUser user = sysUserService.login(loginDTO.getUsername(), loginDTO.getPassword());
        if (user != null) {
            user.setPassword(null);
            return R.ok("登录成功").put("data", user);
        }
        return R.error("用户名或密码错误");
    }

    @PostMapping("/register")
    public R register(@RequestBody RegisterDTO registerDTO) {
        if (registerDTO.getUsername() == null || registerDTO.getUsername().isEmpty()
            || registerDTO.getPassword() == null || registerDTO.getPassword().isEmpty()) {
            return R.error("用户名和密码不能为空");
        }
        try {
            SysUser user = sysUserService.register(
                registerDTO.getUsername(),
                registerDTO.getPassword(),
                registerDTO.getRealName(),
                registerDTO.getPhone()
            );
            return R.ok("注册成功").put("data", user);
        } catch (RuntimeException e) {
            return R.error(e.getMessage());
        }
    }

    @GetMapping("/info")
    public R info(@RequestParam Integer id) {
        SysUser current = UserContext.getCurrentUser();
        if (!UserContext.isSuperAuditor() && (current == null || !current.getId().equals(id))) {
            return R.error("无权限查看其他用户信息");
        }
        SysUser user = sysUserService.getById(id);
        if (user != null) {
            user.setPassword(null);
            return R.ok().put("data", user);
        }
        return R.error("用户不存在");
    }

    @PostMapping("/add")
    public R add(@RequestBody SysUser user) {
        if (!UserContext.isSuperAuditor()) {
            return R.error("无权限");
        }
        sysUserService.save(user);
        return R.ok("添加成功");
    }

    @PostMapping("/update")
    public R update(@RequestBody SysUser user) {
        if (!UserContext.isSuperAuditor()) {
            return R.error("无权限");
        }
        sysUserService.updateById(user);
        return R.ok("更新成功");
    }

    @PostMapping("/delete")
    public R delete(@RequestParam Integer id) {
        if (!UserContext.isSuperAuditor()) {
            return R.error("无权限");
        }
        sysUserService.removeById(id);
        return R.ok("删除成功");
    }

    @GetMapping("/list")
    public R list() {
        if (!UserContext.isSuperAuditor() && !UserContext.isAuditor()) {
            return R.error("无权限");
        }
        return R.ok().put("data", sysUserService.list());
    }

    @GetMapping("/names")
    public R names() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser u : sysUserService.list()) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("realName", u.getRealName());
            result.add(m);
        }
        return R.ok().put("data", result);
    }
}