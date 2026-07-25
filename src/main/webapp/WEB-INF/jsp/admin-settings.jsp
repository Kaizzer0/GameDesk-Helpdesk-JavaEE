<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Cau hinh SLA - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Cau hinh SLA</h1>
      <p class="page-subtitle">Thoi gian phan hoi toi da theo tung muc uu tien.</p>
    </div>
  </div>
  <div id="msgBox" class="alert d-none mb-3"></div>
  <table class="table" style="max-width:560px">
    <thead><tr><th>Muc uu tien</th><th>Thoi gian phan hoi (gio)</th><th></th></tr></thead>
    <tbody id="cfgBody"></tbody>
  </table>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';

function showMsg(text, ok){
  var box = document.getElementById('msgBox');
  box.className = 'alert ' + (ok ? 'alert-success' : 'alert-danger');
  box.textContent = text;
  setTimeout(function(){ box.className = 'alert d-none'; }, 3000);
}

function load(){
  fetch(ctx + '/api/sla-config').then(r=>r.json()).then(res=>{
    var rows = '';
    (res.data || []).forEach(function(c){
      rows += '<tr><td>' + GameDesk.priorityBadge(c.priority) + '</td>'
            + '<td><input type="number" class="form-control" style="width:100px" id="h_' + c.priority + '" value="' + c.responseHours + '"></td>'
            + '<td><button class="btn btn-sm btn-primary" onclick="save(\'' + c.priority + '\')">Luu</button></td></tr>';
    });
    document.getElementById('cfgBody').innerHTML = rows || '<tr><td colspan="3" class="text-empty">Chua co cau hinh nao.</td></tr>';
  });
}
function save(priority){
  var hours = document.getElementById('h_' + priority).value;
  fetch(ctx + '/api/sla-config', {
    method:'POST', headers:{'Content-Type':'application/json'},
    body: JSON.stringify({priority: priority, responseHours: parseInt(hours)})
  }).then(function(r){ return r.json(); }).then(function(res){
    if (res.success === false){ showMsg(res.message || 'Luu that bai', false); return; }
    showMsg('Da luu cau hinh SLA cho muc ' + priority, true);
  });
}
load();
</script>
</body></html>
