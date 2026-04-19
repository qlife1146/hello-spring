<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8" />
    <sec:csrfMetaTags />
    <title>${param.title}</title>
    <link rel="stylesheet" type="text/css" href="/css/hello-spring.css" />
    <script type="text/javascript" src="/js/jquery-4.0.0.slim.min.js"></script>
    ${param.scripts}
  </head>
  <body>
    <div class="wrapper">
      <div class="header">
        <sec:authorize access="!isAuthenticated()">
          <a href="/regist">회원가입</a>
          <a href="/login">로그인</a>
        </sec:authorize>
        <sec:authorize access="isAuthenticated()">
          <div>
            <sec:authentication property="principal.name"/>
            (<sec:authentication property="principal.email"/>)
          </div>
          <a href="/member/view/<sec:authentication property='principal.email' />"
          >마이페이지</a
          >
          <form method="post" action="/logout" style="display:inline;">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
            <a href="#" onclick="this.closest('form').submit(); return false;">로그아웃</a>
          </form>
        </sec:authorize>
      </div>
