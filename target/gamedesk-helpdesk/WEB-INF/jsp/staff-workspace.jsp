<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Xu ly ticket - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Xu ly ticket</h1>
      <p class="page-subtitle">Trao doi voi nguoi choi, cap nhat trang thai va escalate khi can.</p>
    </div>
    <div class="page-header-actions">
      <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/staff-queue">Quay lai hang doi</a>
    </div>
  </div>
  <div id="lockBanner" class="mb-3"></div>
  <div class="row">
    <!-- Trai: thong tin ticket -->
    <div class="col-md-5">
      <div id="ticketInfo" class="info-panel mb-3"></div>
      <div class="info-panel">
        <h2>Doi trang thai</h2>
        <select id="statusSelect" class="form-select mb-2">
          <option value="OPEN">Dang mo</option><option value="PENDING">Cho xu ly</option>
          <option value="RESOLVED">Da giai quyet</option><option value="CLOSED">Da dong</option>
        </select>
        <input id="statusReason" class="form-control mb-2" placeholder="Ly do thay doi">
        <button class="btn btn-primary btn-sm" onclick="updateStatus()">Cap nhat</button>

        <hr class="auth-divider">
        <h2>Escalate</h2>
        <select id="escLevel" class="form-select mb-2">
          <option value="1">L1</option><option value="2">L2</option><option value="3">L3</option>
        </select>
        <input id="escReason" class="form-control mb-2" placeholder="Ly do escalate">
        <button class="btn btn-outline-danger btn-sm" onclick="escalate()">Escalate</button>
      </div>
    </div>

    <!-- Phai: chat + canned response -->
    <div class="col-md-7">
      <div id="thread" class="chat-thread info-panel mb-2" style="height:280px;overflow-y:auto"></div>
      <div class="mb-2">
        <select id="cannedSelect" class="form-select" onchange="applyCanned()">
          <option value="">-- Chon mau tra loi--</option>
        </select>
      </div>
      <div class="input-group">
        <textarea id="msgInput" class="form-control" rows="2"></textarea>
        <button class="btn btn-primary" onclick="sendMessage()">Gui</button>
      </div>
    </div>
  </div>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';
var ticketId = new URLSearchParams(window.location.search).get('id');
var cannedList = [];

// QA fix: giong user-ticket-detail.jsp - escape truoc khi chen vao innerHTML de tranh XSS
// luu tru tu noi dung do User/Staff nhap (tieu de, mo ta, tin nhan, mau tra loi...).
function escapeHtml(s){
  if (s === null || s === undefined) return '';
  return String(s).replace(/[&<>"']/g, function (c) {
    return ({ '&':'&amp;', '<':'&lt;', '>':'&gt;', '"':'&quot;', "'":'&#39;' })[c];
  });
}

function loadCanned(){
  fetch(ctx + '/api/canned-responses').then(function(r){ return r.json(); }).then(function(res){
    cannedList = res.data || [];
    var html = '<option value="">-- Chon mau tra loi --</option>';
    cannedList.forEach(function(c, idx){ html += '<option value="' + idx + '">' + escapeHtml(c.shortcut || '') + ' ' + escapeHtml(c.title) + '</option>'; });
    document.getElementById('cannedSelect').innerHTML = html;
  });
}

function applyCanned(){
  var idx = document.getElementById('cannedSelect').value;
  if (idx === '') return;
  // Dien Dynamic Macro ngay tren trinh duyet bang du lieu ticket dang xem (macro that su duoc
  // ap dung lai 1 lan nua o Server khi can dam bao du lieu moi nhat - nhung hien preview truoc giup
  // Staff kiem tra noi dung truoc khi gui).
  fetch(ctx + '/api/tickets/' + ticketId).then(function(r){ return r.json(); }).then(function(res){
    var t = res.data;
    var text = cannedList[idx].bodyTemplate;
    text = text.replace('{tenNguoiDung}', t.userFullName || '')
               .replace('{maTicket}', t.ticketCode || '')
               .replace('{game}', t.gameName || '')
               .replace('{loaiLoi}', t.categoryName || '')
               .replace('{tenNhanVien}', t.staffName || '')
               .replace('{trangThai}', t.status || '');
    document.getElementById('msgInput').value = text;
  });
}

function load(){
  fetch(ctx + '/api/tickets/' + ticketId).then(function(r){ return r.json(); }).then(function(res){
    var t = res.data;
    document.getElementById('ticketInfo').innerHTML =
      '<h2>' + escapeHtml(t.ticketCode) + '</h2><p class="mb-2">' + escapeHtml(t.title) + '</p><p class="small text-muted">' + escapeHtml(t.description) + '</p>'
      + GameDesk.statusBadge(t.status) + ' ' + GameDesk.priorityBadge(t.priority)
      + ' <span class="badge badge-status-merged">L' + t.escalationLevel + '</span>';

    document.getElementById('lockBanner').innerHTML = t.locked
      ? ('<div class="alert alert-warning">Ticket dang duoc khoa boi <b>' + escapeHtml(t.lockedByName) + '</b> den ' + new Date(t.lockedUntil).toLocaleTimeString('vi-VN') + '</div>')
      : '<div class="alert alert-success">Ban da nhan ticket nay (khoa 15 phut).</div>';

    var thread = '';
    (t.messages || []).forEach(function(m){
      var mine = m.senderRole === 'STAFF';
      thread += '<div class="chat-row ' + (mine ? 'mine' : 'theirs') + '">'
              + '<div class="chat-meta">' + escapeHtml(m.senderName) + '</div>'
              + '<div class="chat-bubble">' + escapeHtml(m.message) + '</div></div>';
    });
    document.getElementById('thread').innerHTML = thread || '<p class="text-empty">Chua co tin nhan.</p>';
    var threadEl = document.getElementById('thread');
    threadEl.scrollTop = threadEl.scrollHeight;
  });
}

function receiveTicket(){
  fetch(ctx + '/api/tickets/' + ticketId + '/receive', {method:'POST'}).then(function(){ load(); });
}

function sendMessage(){
  var msg = document.getElementById('msgInput').value;
  if (!msg) return;
  fetch(ctx + '/api/tickets/' + ticketId + '/messages', {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({message: msg})
  }).then(function(){ document.getElementById('msgInput').value=''; load(); });
}

function updateStatus(){
  var body = { status: document.getElementById('statusSelect').value, reason: document.getElementById('statusReason').value };
  fetch(ctx + '/api/tickets/' + ticketId + '/status', {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body)
  }).then(function(){ load(); });
}

function escalate(){
  var body = { level: parseInt(document.getElementById('escLevel').value), reason: document.getElementById('escReason').value };
  fetch(ctx + '/api/tickets/' + ticketId + '/escalate', {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body)
  }).then(function(){ load(); });
}

receiveTicket(); // Tu dong nhan + khoa ngay khi Staff mo trang xu ly ticket nay
loadCanned();

/*
 * Realtime chat (BF9/BF10, UC10/UC11): tuong tu user-ticket-detail.jsp - mo WebSocket rieng cho
 * ticket dang xu ly. Neu User tra loi tren may khac trong khi Staff dang mo trang nay, tin nhan
 * hien ra ngay khong can F5. Cung kenh nay con giup phat hien khi 2 Staff cung mo 1 ticket: ca
 * hai deu thay tin nhan/trang thai moi nhat ngay lap tuc, giam rui ro thao tac chong lan nhau.
 */
(function connectChatSocket(){
  var socket;
  try {
    socket = new WebSocket(GameDesk.wsUrl('/ws/chat/' + ticketId));
  } catch (e) { return; }

  socket.onmessage = function (evt) {
    var payload;
    try { payload = JSON.parse(evt.data); } catch (e) { return; }
    if (payload.type === 'message') load();
  };
  socket.onclose = function () { setTimeout(connectChatSocket, 3000); };
  socket.onerror = function () { try { socket.close(); } catch (e) {} };
  window.addEventListener('beforeunload', function () { socket.onclose = null; socket.close(); });
})();

// Realtime status/notification (BF5, BF8 escalate): sidebar.js da mo san ket noi /ws/notify.
// Neu thong bao lien quan DUNG ticket nay (vi du: ticket bi escalate, hoac Staff khac vua nhan
// mat lock), lam moi khung thong tin ben trai ngay lap tuc.
window.addEventListener('gamedesk:notification', function (evt) {
  var n = evt.detail;
  if (n && String(n.ticketId) === String(ticketId)) load();
});
</script>
</body></html>
