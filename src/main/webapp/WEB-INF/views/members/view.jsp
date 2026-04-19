<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/templates/header.jsp">
  <jsp:param value="회원 정보 조회" name="title" />
</jsp:include>
<h1>회원 정보 조회</h1>
<div class="grid member-view">
  <span>이메일</span>
  <div>${member.email}</div>

  <span>이름</span>
  <div>${member.name}</div>

  <span>비밀번호</span>
  <div>${member.password}</div>

  <div class="btn-group">
    <div class="right-align">
      <a href="/member/update/${member.email}">수정</a>
      <form method="post" action="/member/delete" style="display:inline;">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        <input type="hidden" name="id" value="${member.email}" />
        <a href="#" onclick="this.closest('form').submit(); return false;">삭제</a>
      </form>
      <form method="post" action="/delete-me" style="display:inline;">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        <a href="#" onclick="this.closest('form').submit(); return false;">탈퇴하기</a>
      </form>
    </div>
  </div>
</div>
<jsp:include page="/WEB-INF/views/templates/footer.jsp"></jsp:include>
