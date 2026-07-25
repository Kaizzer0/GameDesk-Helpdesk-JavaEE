<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Quan ly tai khoan - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Quan ly tai khoan</h1>
      <p class="page-subtitle">Khoa hoac mo khoa tai khoan theo vai tro.</p>
    </div>
  </div>
  <select id="roleFilter" class="form-select mb-3" style="max-width:200px" onchange="load()">
    <option value="">Tat ca vai tro</option>
    <option value="USER">USER</option><option value="STAFF">STAFF</option><option value="ADMIN">ADMIN</option>
  </select>
  <table class="table">
    <thead><tr><th>Email</th><th>Ho ten</th><th>Vai tro</th><th>Trang thai</th><th>Hanh dong</th></tr></thead>
    <tbody id="body"><tr><td colspan="5" class="text-empty">Dang tai...</td></tr></tbody>
  </table>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';
function load(){
  var role = document.getElementById('roleFilter').value;
  fetch(ctx + '/api/users?role=' + role).then(function(r){ return r.json(); }).then(function(res){
    var rows = '';
    (res.data || []).forEach(function(u){
      var nextStatus = u.status === 'ACTIVE' ? 'LOCKED' : 'ACTIVE';
      var badge = u.status === 'ACTIVE' ? 'badge-status-resolved' : 'badge-status-closed';
      rows += '<tr><td>' + u.email + '</td><td>' + u.fullName + '</td><td>' + u.role + '</td>'
            + '<td><span class="badge ' + badge + '">' + u.status + '</span></td>'
            + '<td><button class="btn btn-sm btn-outline-secondary" onclick="setStatus(' + u.id + ',\'' + nextStatus + '\')">'
            + (u.status === 'ACTIVE' ? 'Khoa' : 'Mo khoa') + '</button></td></tr>';
    });
    document.getElementById('body').innerHTML = rows || '<tr><td colspan="5" class="text-empty">Khong co tai khoan nao.</td></tr>';
  });
}
function setStatus(id, status){
  fetch(ctx + '/api/users/' + id + '/status', {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({status: status})
  }).then(function(){ load(); });
}
load();
</script>
</body></html>
