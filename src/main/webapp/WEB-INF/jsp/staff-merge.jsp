<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Gop ticket trung lap - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Gop ticket trung lap</h1>
      <p class="page-subtitle">Chon 1 ticket lam ticket goc (master), tick chon cac ticket con trung lap can gop vao.</p>
    </div>
  </div>
  <table class="table">
    <thead><tr><th></th><th>Ma</th><th>Tieu de</th><th>Trang thai</th></tr></thead>
    <tbody id="listBody"></tbody>
  </table>
  <div class="mb-2">
    <label class="form-label">Ticket goc (master) - nhap ID</label>
    <input id="masterId" type="number" class="form-control" style="max-width:200px">
  </div>
  <textarea id="resolution" class="form-control mb-2" placeholder="Ket luan chung cho toan bo su co"></textarea>
  <button class="btn btn-danger" onclick="doMerge()">Gop ticket da chon</button>
  <div id="msgBox" class="alert d-none mt-2"></div>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';
fetch(ctx + '/api/tickets?queue=1').then(function(r){ return r.json(); }).then(function(res){
  var rows = '';
  (res.data || []).forEach(function(t){
    rows += '<tr><td><input type="checkbox" class="childCheck" value="' + t.id + '"></td>'
          + '<td>' + t.ticketCode + ' (id=' + t.id + ')</td><td>' + t.title + '</td><td>' + GameDesk.statusBadge(t.status) + '</td></tr>';
  });
  document.getElementById('listBody').innerHTML = rows || '<tr><td colspan="4" class="text-empty">Khong co ticket nao trong hang doi cua ban.</td></tr>';
});

function doMerge(){
  var childIds = [];
  document.querySelectorAll('.childCheck:checked').forEach(function(cb){ childIds.push(parseInt(cb.value)); });
  var body = {
    masterTicketId: parseInt(document.getElementById('masterId').value),
    childTicketIds: childIds,
    resolution: document.getElementById('resolution').value
  };
  fetch(ctx + '/api/merge', {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body)
  }).then(function(r){ return r.json(); }).then(function(res){
    var box = document.getElementById('msgBox');
    box.classList.remove('d-none','alert-danger','alert-success');
    box.classList.add(res.success ? 'alert-success' : 'alert-danger');
    box.textContent = res.message || (res.success ? 'Da gop thanh cong' : 'Co loi xay ra');
  });
}
</script>
</body></html>
