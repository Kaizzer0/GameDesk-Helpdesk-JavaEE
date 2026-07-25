<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Blacklist - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Blacklist</h1>
      <p class="page-subtitle">Chan IP, HWID hoac Email vi pham.</p>
    </div>
  </div>
  <div id="msgBox" class="alert d-none"></div>

  <div class="card mb-4">
    <div class="card-body">
      <h6 class="card-title">Them vao blacklist</h6>
      <div class="row g-2 align-items-end">
        <div class="col-md-3">
          <label class="form-label small mb-0">Gia tri can chan</label>
          <input id="addIdentifier" class="form-control form-control-sm" placeholder="VD: 192.168.1.1 hoac abc@mail.com">
        </div>
        <div class="col-md-2">
          <label class="form-label small mb-0">Loai</label>
          <select id="addType" class="form-select form-select-sm">
            <option value="IP">IP</option>
            <option value="HWID">HWID</option>
            <option value="EMAIL">EMAIL</option>
          </select>
        </div>
        <div class="col-md-3">
          <label class="form-label small mb-0">Ly do</label>
          <input id="addReason" class="form-control form-control-sm" placeholder="Ly do chan">
        </div>
        <div class="col-md-2">
          <label class="form-label small mb-0">Het han (tuy chon)</label>
          <input id="addExpires" type="datetime-local" class="form-control form-control-sm">
        </div>
        <div class="col-md-2">
          <button class="btn btn-sm btn-primary w-100" onclick="addEntry()">Them</button>
        </div>
      </div>
      <div class="form-text">Bo trong "Het han" neu muon chan vinh vien.</div>
    </div>
  </div>

  <table class="table">
    <thead><tr><th>Gia tri</th><th>Loai</th><th>Ly do</th><th>Het han</th><th>Nguoi tao</th><th>Ngay tao</th><th></th></tr></thead>
    <tbody id="body"><tr><td colspan="7" class="text-empty">Dang tai...</td></tr></tbody>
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
  fetch(ctx + '/api/blacklist').then(function(r){ return r.json(); }).then(function(res){
    if (!res.success){ showMsg(res.message || 'Khong tai duoc danh sach', false); return; }
    var rows = '';
    (res.data || []).forEach(function(b){
      var expires = b.expiresAt ? new Date(b.expiresAt).toLocaleString('vi-VN') : 'Vinh vien';
      rows += '<tr><td>' + b.identifier + '</td><td><span class="badge badge-status-closed">' + b.type + '</span></td>'
            + '<td>' + (b.reason || '-') + '</td><td>' + expires + '</td>'
            + '<td>' + (b.createdByName || '-') + '</td>'
            + '<td>' + new Date(b.createdAt).toLocaleString('vi-VN') + '</td>'
            + '<td><button class="btn btn-sm btn-outline-danger" onclick="removeEntry(' + b.id + ')">Xoa</button></td></tr>';
    });
    document.getElementById('body').innerHTML = rows || '<tr><td colspan="7" class="text-empty">Chua co muc nao trong blacklist.</td></tr>';
  });
}

function addEntry(){
  var identifier = document.getElementById('addIdentifier').value.trim();
  var type = document.getElementById('addType').value;
  var reason = document.getElementById('addReason').value.trim();
  var expiresRaw = document.getElementById('addExpires').value;
  if (!identifier){ showMsg('Vui long nhap gia tri can chan', false); return; }

  fetch(ctx + '/api/blacklist', {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify({ identifier: identifier, type: type, reason: reason, expiresAt: expiresRaw || null })
  }).then(function(r){ return r.json(); }).then(function(res){
    if (!res.success){ showMsg(res.message || 'Them that bai', false); return; }
    document.getElementById('addIdentifier').value = '';
    document.getElementById('addReason').value = '';
    document.getElementById('addExpires').value = '';
    showMsg('Da them vao blacklist', true);
    load();
  });
}

function removeEntry(id){
  if (!confirm('Xoa muc nay khoi blacklist?')) return;
  fetch(ctx + '/api/blacklist/' + id, { method: 'DELETE' }).then(function(r){ return r.json(); }).then(function(res){
    if (!res.success){ showMsg(res.message || 'Xoa that bai', false); return; }
    load();
  });
}

load();
</script>
</body></html>
