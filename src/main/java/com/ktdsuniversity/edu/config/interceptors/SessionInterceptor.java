package com.ktdsuniversity.edu.config.interceptors;

import org.jspecify.annotations.Nullable;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 로그인(세션 데이터)이 필요한 곳:
 * -> 세션 없이 접근할 경우(컨트롤러가 실행되기 전) 로그인 페이지로 이동
 * 1. 글 작성 페이지
 * 2. 글 작성 처리 URL
 * 3. 글 수정 페이지
 * 4. 글 수정 처리 URL
 * 5. 글 삭제 처리 URL
 * 6. 회원 정보 수정 페이지
 * 7. 회원 정보 수정 처리 URL
 * 8. 회원 삭제 처리 URL
 * 9. 회원 탈퇴 처리 URL
 * 10. 회원 로그아웃 URL
 * 
 * 로그인(세션 데이터)이 필요 없는 곳
 * 1. 회원가입 페이지
 * 2. 회원가입 처리 URL
 * 3. 로그인 페이지
 * 4. 로그인 처리 URL
 * 5. static resource (JS, CSS, Image)
 * 6. 게시글 목록 페이지
 * 7. 게시글 내용 조회 페이지
 * 8. 이메일 중복 검사 URL
 * 1-4는 세션이 있는 상태에서 접근 제한 필요
 */

// 인터셉터 기능을 정의해 둔 인터페이스
public class SessionInterceptor implements HandlerInterceptor {

  /**
   * 컨트롤러가 실행되기 전에 수행될 공통 코드 영역
   * 
   * @param request  브라우저(클라이언트)가 요청한 내용
   *                 header, parameter, file, session, etc...
   * @param response 컨트롤러가 실행되기 이전에 브라우저(컨트롤러)로 응답을 보내는 역할
   * @param handler  실행할 컨트롤러
   * @return 컨트롤러의 실행 여부 반환(true: 실행함, false: 실행 안 함)
   */
  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
    // 1. 세션 가져오기
    HttpSession session = request.getSession();
    // 2. 세션이 있는지 검사(__LOGIN_DATA__)
    if (session.getAttribute("__LOGIN_DATA__") == null) {
      // 3. 세션이 없으면 컨트롤러 실행 안 함
      // 대신 로그인 페이지를 보여주되 URL은 고정된 채로 페이지만 보여주기
      // (예: URL은 게시글 수정 처리지만 보이는 페이지는 로그인 페이지)
      String loginPagePath = "/WEB-INF/views/members/login.jsp";
      RequestDispatcher dispatcher = request.getRequestDispatcher(loginPagePath);
      dispatcher.forward(request, response);
      return false;
    }
    // 4. 세션이 있으면 컨트롤러 실행
    return true;
  }

  /**
   * 컨트롤러가 실행된 후에 수행될 공통 코드 영역
   * 예: 모델 데이터 추가, 모델 데이터 삭제, 수정 등
   * 
   * @param request      브라우저(클라이언트)가 요청한 내용:
   *                     header, parameter, file, session, etc...
   * @param response     컨트롤러가 실행된 후 브라우저(클라이언트)로
   *                     응답을 보내는 역할(필요 시 사용).
   * @param handler      실행된 컨트롤러
   * @param modelAndView 컨트롤러가 반환한 View와 Model
   */
  @Override
  public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
      @Nullable ModelAndView modelAndView) throws Exception {

    HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
  }

  /**
   * JSP를 HTML로 변환시켜 브라우저(클라이언트)로 반환하기 직전에 수행되
   * 예: reponse에 내용 첨부/제거, (파일, 텍스트, 암호화 등) 처리되지 않고 던져진 예외 핸들링
   * 
   * @param request  브라우저(클라이언트)가 요청한 내용:
   *                 header, parameter, file, session, etc...
   * @param response 컨트롤러가 실행된 후 브라우저(클라이언트)로
   *                 응답을 보내는 역할(필요 시 사용).
   * @param handler  실행된 컨트롤러
   * @param ex       catch되지 않는 예외 객체:
   *                 예외의 종류를 통해 알맞은 예외 처리 등을 수행
   */
  @Override
  public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
      @Nullable Exception ex) throws Exception {

    HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
  }
}
