<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<!-- /templates/header.jsp import -->
<jsp:include page="/WEB-INF/views/templates/header.jsp">
  <jsp:param value="게시글 목록" name="title" />
</jsp:include>

<div class="grid list">
  <h1>게시글 목록</h1>
  <div>총 ${searchCount}개의 게시글이 검색되었습니다.
    <sec:authorize access="hasRole('RL-20260414-000001')" var="isAdmin" />
    <c:if test="${isAdmin}">
      <br>
      <form method="post" action="/delete/all" style="display:inline;">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        <a href="#" onclick="this.closest('form').submit(); return false;"><--전체 게시글 삭제--></a>
      </form>
    </c:if>
  </div>
  <ul class="grid articles">
    <li class="header">
      <ul class="header-item">
        <li>제목</li>
        <li>이름</li>
        <li>조회수</li>
        <li>등록일</li>
        <li>수정일</li>
      </ul>
    </li>
    <c:choose>
      <c:when test="${not empty searchResult}">
        <%-- searchResult가 존재하면, 반복하여 데이터를 보여주고 --%>
        <li class="body">
          <c:forEach items="${searchResult}" var="board">
            <ul class="body-item">
              <li>
                <a href="/view/${board.id}">${board.subject}</a>
              </li>
              <li>${board.membersVO.name}</li>
              <li class="center">${board.viewCnt}</li>
              <li class="center">${board.crtDt}</li>
              <li class="center">${board.mdfyDt}</li>
            </ul>
          </c:forEach>
        </li>
      </c:when>
      <c:otherwise>
        <%-- searchResult가 존재하지 않으면, "검색된 데이터가 없습니다"를 보여주고 --%>
        <li class="footer">
          <ul class="footer-item">
            <li class="center">검색된 데이터가 없습니다.</li>
          </ul>
        </li>
      </c:otherwise>
    </c:choose>
  </ul>

  <div class="btn-group">
    <div class="right-align">
      <sec:authorize access="isAuthenticated()">
        <a href="/write">새로운 게시글 작성</a>
      </sec:authorize>
    </div>
  </div>
</div>

<jsp:include page="/WEB-INF/views/templates/footer.jsp"></jsp:include>
