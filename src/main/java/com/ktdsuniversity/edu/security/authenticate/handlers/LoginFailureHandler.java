package com.ktdsuniversity.edu.security.authenticate.handlers;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import com.ktdsuniversity.edu.members.dao.MembersDao;
import com.ktdsuniversity.edu.members.vo.LoginVO;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoginFailureHandler implements AuthenticationFailureHandler {

  private static final Logger logger = LoggerFactory.getLogger(LoginFailureHandler.class);

  private final MembersDao membersDao;

  public LoginFailureHandler(MembersDao membersDao) {
    this.membersDao = membersDao;
  }

  @Override
  public void onAuthenticationFailure(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException exception) throws IOException, ServletException {
    logger.debug("error find: {}", exception.getMessage(), exception);

    String email = request.getParameter("email");

    if (exception instanceof BadCredentialsException) {
      this.membersDao.updateIncreaseLoginFailCount(email);
      this.membersDao.updateBlock(email);
    }

    String loginPagePath = "/WEB-INF/views/members/login.jsp";
    RequestDispatcher dispatcher = request.getRequestDispatcher(loginPagePath);

    LoginVO loginVO = new LoginVO();
    loginVO.setEmail(email);

    request.setAttribute("inputData", loginVO);
    request.setAttribute("errorMessage", exception.getMessage());

    dispatcher.forward(request, response);
  }
}
