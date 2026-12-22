package com.food.trace.common;

import com.food.trace.domain.entity.SysUser;
import com.food.trace.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

@Component
public class UserContext {

   private static SysUserService userService;

   @Autowired
    public void setUserService(SysUserService userService) {
        UserContext.userService = userService;
    }

    public static SysUser getCurrentUser() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            try {
                Integer userId = Integer.parseInt(auth.substring(7));
                SysUser user = userService.getById(userId);
                if (user != null) {
                    user.setPassword(null);
                    return user;
                }
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    public static boolean isAdmin() {
        SysUser user = getCurrentUser();
        return user != null && "super_auditor".equals(user.getRole());
    }

    public static boolean isSuperAuditor() {
        SysUser user = getCurrentUser();
        return user != null && "super_auditor".equals(user.getRole());
    }

    public static boolean isAuditor() {
        SysUser user = getCurrentUser();
        return user != null && "auditor".equals(user.getRole());
    }

    public static boolean isEnterprise() {
        SysUser user = getCurrentUser();
       return user != null && "enterprise".equals(user.getRole());
   }

    public static boolean isUser() {
        SysUser user = getCurrentUser();
        return user != null && "user".equals(user.getRole());
    }
}
