package com.ktdsuniversity.edu.security.authenticate.handlers;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import com.ktdsuniversity.edu.members.dao.MembersDao;
import com.ktdsuniversity.edu.members.vo.LoginVO;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoginSuccessHandler implements AuthenticationSuccessHandler {

  private final MembersDao membersDao;

  public LoginSuccessHandler(MembersDao membersDao) {
    this.membersDao = membersDao;
  }

  @Override
  public void onAuthenticationSuccess(
      HttpServletRequest request,
      HttpServletResponse response,
      Authentication authentication) throws IOException, ServletException {
    LoginVO loginVO = new LoginVO();
    loginVO.setIp(request.getRemoteAddr());
    loginVO.setEmail(authentication.getName());

    this.membersDao.updateSuccessLogin(loginVO);

    String go = request.getParameter("go");

    if (go == null || go.trim().length() == 0) {
      go = "/";
    }

    response.sendRedirect(go);
  }
}
