<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Ticket cua toi - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Ticket cua toi</h1>
      <p class="page-subtitle">Danh sach cac yeu cau ho tro ban da gui.</p>
    </div>
    <div class="page-header-actions">
      <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/user-create-ticket">Tao ticket moi</a>
    </div>
  </div>
  <table class="table table-hover">
    <thead><tr><th>Ma ticket</th><th>Tieu de</th><th>Trang thai</th><th>Uu tien</th><th>Cap nhat</th></tr></thead>
    <tbody id="ticketBody"><tr><td colspan="5" class="text-empty">Dang tai...</td></tr></tbody>
  </table>
</div>
</div>

<script>
var ctx = '${pageContext.request.contextPath}';

fetch('${pageContext.request.contextPath}/api/tickets?mine=1')
  .then(r=>r.json()).then(res=>{
    const body = document.getElementById('ticketBody');
    if (!res.success || res.data.length === 0){ body.innerHTML = '<tr><td colspan="5" class="text-empty">Ban chua co ticket nao.</td></tr>'; return; }
    var rows = '';
    res.data.forEach(function(t){
      var updated = new Date(t.updatedAt || t.createdAt).toLocaleString('vi-VN');
      rows += '<tr style="cursor:pointer" onclick="location.href=\'' + ctx + '/user-ticket-detail?id=' + t.id + '\'">'
            + '<td>' + t.ticketCode + '</td><td>' + t.title + '</td>'
            + '<td>' + GameDesk.statusBadge(t.status) + '</td>'
            + '<td>' + GameDesk.priorityBadge(t.priority) + '</td><td>' + updated + '</td></tr>';
    });
    body.innerHTML = rows;
  });
</script>
</body></html>
