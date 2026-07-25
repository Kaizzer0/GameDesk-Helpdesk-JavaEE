<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Hang doi - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Hang doi cua toi</h1>
      <p class="page-subtitle">Cac ticket dang cho ban xu ly, sap xep theo do uu tien.</p>
    </div>
  </div>
  <table class="table table-hover">
    <thead><tr><th>Ma</th><th>Tieu de</th><th>Uu tien</th><th>Trang thai</th><th>Khoa</th></tr></thead>
    <tbody id="queueBody"><tr><td colspan="5" class="text-empty">Dang tai...</td></tr></tbody>
  </table>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';
fetch(ctx + '/api/tickets?queue=1').then(r=>r.json()).then(res=>{
  var body = document.getElementById('queueBody');
  if (!res.success || res.data.length === 0){ body.innerHTML = '<tr><td colspan="5" class="text-empty">Chua co ticket nao trong hang doi.</td></tr>'; return; }
  var rows = '';
  res.data.forEach(function(t){
    rows += '<tr style="cursor:pointer" onclick="location.href=\'' + ctx + '/staff-workspace?id=' + t.id + '\'">'
          + '<td>' + t.ticketCode + '</td><td>' + t.title + '</td>'
          + '<td>' + GameDesk.priorityBadge(t.priority) + '</td>'
          + '<td>' + GameDesk.statusBadge(t.status) + '</td><td>' + (t.locked ? 'Dang khoa' : '-') + '</td></tr>';
  });
  body.innerHTML = rows;
});
</script>
</body></html>
