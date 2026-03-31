package com.campus.logistics.security;

import com.campus.logistics.common.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    public static UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return (UserPrincipal) authentication.getPrincipal();
        }
        throw new BusinessException(401, "用户未登录");
    }

    public static Long getCurrentUserId() {
        return getCurrentUser().getUserId();
    }

    public static String getCurrentUsername() {
        return getCurrentUser().getUsername();
    }

    public static String getCurrentRoleCode() {
        return getCurrentUser().getRoleCode();
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(getCurrentRoleCode());
    }

    public static boolean hasRole(String... roles) {
        String currentRole = getCurrentRoleCode();
        for (String role : roles) {
            if (role.equals(currentRole)) {
                return true;
            }
        }
        return false;
    }
}
