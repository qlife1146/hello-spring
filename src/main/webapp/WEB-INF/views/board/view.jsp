<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<jsp:include page="/WEB-INF/views/templates/header.jsp">
  <jsp:param value="게시글 내용 조회 : ${article.id}" name="title" /></jsp:include>
    <h1>게시글 내용 조회</h1>
    <div class="grid view">
      <span>아이디</span>
      <div>${article.id}</div>

      <span>제목</span>
      <div>${article.subject}</div>

      <span>이름</span>
      <div>${article.membersVO.name} (가입일: ${article.membersVO.registDate})</div>

      <span>조회수</span>
      <div>${article.viewCnt}</div>

      <span>작성일</span>
      <div>${article.crtDt}</div>

      <span>마지막 수정일</span>
      <div>${article.mdfyDt}</div>

      <span>첨부파일</span>
      <div>
        <ul class="vertical-list">
          <c:forEach items="${article.files}" var="file">
            <li><a href="/file/${file.fileGroupId}/${file.fileNum}">${file.displayName}</a>
            </li>
          </c:forEach>
        </ul>
      </div>

      <span>내용</span>
      <%-- <pre > ==> Presentation --%>
      <pre>${article.content}</pre>

      <div class="btn-group">
        <div class="right-align">
          <a href="/">뒤로 가기</a>
          <sec:authorize access="hasAnyRole('RL-20260414-000001', 'RL-20260414-000002')" var="isAdmin" />
          <sec:authorize access="isAuthenticated()">
            <sec:authentication property="principal.email" var="loginUserEmail"/>
            <c:if test="${isAdmin or loginUserEmail eq article.email}">
              <a href="/update/${article.id}">수정</a>
              <form method="post" action="/delete" style="display:inline;">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                <input type="hidden" name="id" value="${article.id}" />
                <a href="#" onclick="this.closest('form').submit(); return false;">삭제</a>
              </form>
            </c:if>
          </sec:authorize>
        </div>
      </div>
    </div>
    <jsp:include page="/WEB-INF/views/templates/footer.jsp"></jsp:include>
