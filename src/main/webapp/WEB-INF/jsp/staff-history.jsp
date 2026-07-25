<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Tra cuu lich su User - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Tra cuu lich su User</h1>
      <p class="page-subtitle">Xem toan bo ticket cua mot nguoi choi theo email.</p>
    </div>
  </div>
  <div class="input-group mb-3" style="max-width:480px">
    <input id="email" class="form-control" placeholder="Nhap email nguoi choi">
    <button class="btn btn-primary" onclick="search()">Tim</button>
  </div>
  <table class="table">
    <thead><tr><th>Ma ticket</th><th>Tieu de</th><th>Trang thai</th><th>Uu tien</th><th>Ngay tao</th></tr></thead>
    <tbody id="body"><tr><td colspan="5" class="text-empty">Nhap email de tim kiem.</td></tr></tbody>
  </table>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';
function search(){
  var email = document.getElementById('email').value;
  fetch(ctx + '/api/users/history?email=' + encodeURIComponent(email)).then(function(r){ return r.json(); }).then(function(res){
    var rows = '';
    (res.data || []).forEach(function(t){
      rows += '<tr><td>' + t.ticketCode + '</td><td>' + t.title + '</td><td>' + GameDesk.statusBadge(t.status) + '</td><td>' + GameDesk.priorityBadge(t.priority) + '</td>'
            + '<td>' + new Date(t.createdAt).toLocaleDateString('vi-VN') + '</td></tr>';
    });
    document.getElementById('body').innerHTML = rows || '<tr><td colspan="5" class="text-empty">Khong tim thay ticket nao.</td></tr>';
  });
}
</script>
</body></html>
