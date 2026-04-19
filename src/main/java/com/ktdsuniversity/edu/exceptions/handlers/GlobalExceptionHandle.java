package com.ktdsuniversity.edu.exceptions.handlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.ktdsuniversity.edu.common.utils.AuthUtils;
import com.ktdsuniversity.edu.exceptions.HelloSpringException;

/**
 * Spring Application에서 던져지고 catch 되지 않은 예외들을 처리
 * 
 * @Controller와 유사한 형태
 *              => URL이 endpoint
 * 
 * @ControllerAdvice
 *                   => Exception이 endpoint
 */

@ControllerAdvice
public class GlobalExceptionHandle {
  private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandle.class);

  @ExceptionHandler(AuthorizationDeniedException.class)
  public String viewLoginPage(AuthorizationDeniedException ade, Model model) {
    boolean isAuthenticated = AuthUtils.isAuthenticated();

    if (isAuthenticated) {
      model.addAttribute("errorMessage", "잘못된 접근입니다. 권한이 충분하지 않습니다.");
      return "errors/403";
    }

    return "forward:/login";
  }

  /**
   * HelloSpringException이 던져지면
   * viewErrorPager가 실행됨
   * 결과는 MoedlAndView가 됨
   * 
   * @return 사용자에게 보여줄 템플릿 이름
   */
  @ExceptionHandler(HelloSpringException.class)
  public String viewErrorPage(HelloSpringException hse, Model model) {
    logger.error(hse.getMessage(), hse);

    String message = hse.getMessage();
    model.addAttribute("errorMessage", message);

    String errorPage = hse.getErrorPage();
    Object modelData = hse.getObject();

    if (modelData != null) {
      model.addAttribute("errorData", modelData);
    }

    return errorPage;
  }

  @ExceptionHandler(RuntimeException.class)
  public String viewSystemErrorPage(RuntimeException re) {
    logger.error(re.getMessage(), re);
    return "errors/500";
  }
}
