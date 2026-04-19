package com.ktdsuniversity.edu.common.utils;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.ktdsuniversity.edu.members.vo.MembersVO;

/**
 * Spring Security의 인증 및 권한을 편하게 체크할 수 있도록 도와주는 유틸리티 클래스
 */
public abstract class AuthUtils {

  private AuthUtils() {
  }

  public static boolean isAuthenticated() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    return authentication != null && authentication.getPrincipal() instanceof MembersVO;
  }

  public static MembersVO getPrincipal() {
    if (isAuthenticated()) {
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

      return (MembersVO) authentication.getPrincipal();
    }

    return null;
  }

  public static String getUsername() {
    if (isAuthenticated()) {
      return getPrincipal().getEmail();
    }

    return null;
  }

  public static boolean hasAnyRole(String... roles) {
    if (isAuthenticated()) {
      List<String> grantedRoles = getPrincipal().getRoles();

      if (grantedRoles == null) {
        return false;
      }

      for (String role : roles) {
        if (grantedRoles.contains(role)) {
          return true;
        }
      }
    }

    return false;
  }
}
