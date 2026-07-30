<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%--
  Thanh dieu huong dung chung cho ca 3 vai tro (User, Staff, Admin).
  File nay duoc nhung vao dau <body> cua tung trang bang:
      <%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
  Danh sach menu duoc dung theo tung vai tro duoc dung o js/sidebar.js (JS doc vai tro
  tu API /api/auth/me roi tu ve menu tuong ung - JSP chi in ra khung san, khong hardcode
  vai tro o day de tranh trung logic phan quyen voi backend).
--%>
<script>window.CTX = '${pageContext.request.contextPath}';</script>
<div class="sidebar">
  <div class="sidebar-brand">GameDesk Helpdesk</div>
  <div class="sidebar-user">
    <div class="sidebar-user-name" id="sbName">&nbsp;</div>
    <div class="sidebar-user-role" id="sbRole">&nbsp;</div>
  </div>
  <nav class="sidebar-nav" id="sbNav"></nav>
  <div class="sidebar-footer">
    <button type="button" class="sidebar-logout-btn" id="sbLogout">Dang xuat</button>
  </div>
</div>
<script src="${pageContext.request.contextPath}/js/sidebar.js?v=2"></script>
