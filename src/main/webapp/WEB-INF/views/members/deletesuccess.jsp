<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/templates/header.jsp">
  <jsp:param value="회원 탈퇴 완료" name="title" />
  <jsp:param
  value="<script type='text/javascript' src='/js/board.js'></script>"
  name="scripts" />
</jsp:include>
<div>회원 탈퇴가 완료되었습니다.</div>
<div>다음에 다시 만나요!</div>
<img src="/files/bye.webp">
<jsp:include page="/WEB-INF/views/templates/footer.jsp"></jsp:include>
