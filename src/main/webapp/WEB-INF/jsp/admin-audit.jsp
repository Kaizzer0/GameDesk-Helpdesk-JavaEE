<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Nhat ky he thong - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Nhat ky he thong</h1>
      <p class="page-subtitle">Toan bo hanh dong quan trong duoc ghi lai o day.</p>
    </div>
  </div>
  <input id="kw" class="form-control mb-3" style="max-width:320px" placeholder="Tim theo nguoi thuc hien / hanh dong..." onkeyup="load()">
  <table class="table table-sm">
    <thead><tr><th>Thoi gian</th><th>Nguoi thuc hien</th><th>Hanh dong</th><th>Truoc</th><th>Sau</th><th>Ly do</th></tr></thead>
    <tbody id="body"><tr><td colspan="6" class="text-empty">Dang tai...</td></tr></tbody>
  </table>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';
function load(){
  fetch(ctx + '/api/audit?keyword=' + encodeURIComponent(document.getElementById('kw').value)).then(function(r){ return r.json(); }).then(function(res){
    var rows = '';
    (res.data || []).forEach(function(h){
      rows += '<tr><td>' + new Date(h.createdAt).toLocaleString('vi-VN') + '</td><td>' + h.actorName + '</td>'
            + '<td>' + h.action + '</td><td>' + (h.oldValue || '-') + '</td><td>' + (h.newValue || '-') + '</td>'
            + '<td>' + (h.reason || '-') + '</td></tr>';
    });
    document.getElementById('body').innerHTML = rows || '<tr><td colspan="6" class="text-empty">Khong co du lieu.</td></tr>';
  });
}
load();
</script>
</body></html>
