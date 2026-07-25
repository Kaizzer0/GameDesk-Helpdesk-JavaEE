<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Thong bao - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Thong bao</h1>
      <p class="page-subtitle">Cac cap nhat lien quan den ticket va tai khoan cua ban.</p>
    </div>
    <div class="page-header-actions">
      <button class="btn btn-sm btn-outline-secondary" onclick="markAllRead()">Danh dau tat ca da doc</button>
    </div>
  </div>
  <div id="list" class="list-group"></div>
  <div class="d-flex justify-content-between align-items-center mt-3">
    <button class="btn btn-sm btn-outline-secondary" id="prevBtn" onclick="changePage(-1)">Trang truoc</button>
    <span id="pageLabel" class="text-muted small"></span>
    <button class="btn btn-sm btn-outline-secondary" id="nextBtn" onclick="changePage(1)">Trang sau</button>
  </div>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';
var page = 1;
var myRole = null;

function detailUrl(ticketId){
  if (myRole === 'STAFF') return ctx + '/staff-workspace?id=' + ticketId;
  if (myRole === 'USER') return ctx + '/user-ticket-detail?id=' + ticketId;
  return null;
}

function load(){
  fetch(ctx + '/api/notifications?page=' + page).then(function(r){ return r.json(); }).then(function(res){
    if (!res.success) return;
    var items = res.data.items || [];
    var list = document.getElementById('list');
    if (items.length === 0){
      list.innerHTML = '<div class="list-group-item text-empty">Khong co thong bao nao.</div>';
    } else {
      var html = '';
      items.forEach(function(n){
        var time = new Date(n.createdAt).toLocaleString('vi-VN');
        html += '<div class="list-group-item notif-row ' + (n.isRead ? '' : 'unread') + '" style="cursor:pointer" onclick="openNotif(' + n.id + ',' + (n.ticketId || 'null') + ')">'
              + '<div class="d-flex justify-content-between"><b>' + n.title + '</b><span class="text-muted small">' + time + '</span></div>'
              + '<div class="text-muted small">' + (n.body || '') + '</div></div>';
      });
      list.innerHTML = html;
    }
    document.getElementById('pageLabel').textContent = 'Trang ' + page;
    document.getElementById('prevBtn').disabled = page <= 1;
    document.getElementById('nextBtn').disabled = items.length < 20;
  });
}

function openNotif(id, ticketId){
  fetch(ctx + '/api/notifications/' + id + '/read', {method:'POST'}).then(function(){
    var url = ticketId ? detailUrl(ticketId) : null;
    if (url) { window.location.href = url; } else { load(); }
  });
}

function markAllRead(){
  fetch(ctx + '/api/notifications/read-all', {method:'POST'}).then(load);
}

function changePage(delta){
  var next = page + delta;
  if (next < 1) return;
  page = next;
  load();
}

fetch(ctx + '/api/auth/me').then(function(r){ return r.json(); }).then(function(res){
  if (res.success) myRole = res.data.role;
});
load();

// Realtime (BF5): sidebar.js da mo san 1 ket noi WebSocket toi /ws/notify va phat su kien nay
// moi khi co thong bao moi. Chi tu dong lam moi danh sach khi dang o trang 1, tranh lam gian
// doan nguoi dung dang xem cac trang cu hon.
window.addEventListener('gamedesk:notification', function () {
  if (page === 1) load();
});

</script>
</body></html>
