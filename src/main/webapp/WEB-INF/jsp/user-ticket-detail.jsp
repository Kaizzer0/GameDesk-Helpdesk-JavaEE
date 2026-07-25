<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Chi tiet ticket - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div id="header" class="page-header"></div>
  <div class="row">
    <div class="col-md-7">
      <div class="section-heading" style="margin-top:0">Trao doi</div>
      <div id="thread" class="chat-thread info-panel mb-2" style="height:320px;overflow-y:auto"></div>
      <div class="input-group">
        <input id="msgInput" class="form-control" placeholder="Nhap tin nhan...">
        <button class="btn btn-primary" onclick="sendMessage()">Gui</button>
      </div>
    </div>
    <div class="col-md-5">
      <div id="actionBox" class="info-panel"></div>
      <div class="section-heading">Lich su</div>
      <ul id="historyList" class="list-group small"></ul>
    </div>
  </div>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';
var ticketId = new URLSearchParams(window.location.search).get('id');

// QA fix: du lieu do nguoi dung nhap (tieu de, mo ta, tin nhan...) truoc day duoc noi thang
// vao innerHTML khong qua xu ly -> rui ro XSS luu tru (vi du: 1 User go the script vao mo ta
// ticket se chay ngay trong trinh duyet cua Staff/Admin khi ho mo xem). escapeHtml() chuyen cac
// ky tu dac biet thanh entity HTML truoc khi chen vao trang.
function escapeHtml(s){
  if (s === null || s === undefined) return '';
  return String(s).replace(/[&<>"']/g, function (c) {
    return ({ '&':'&amp;', '<':'&lt;', '>':'&gt;', '"':'&quot;', "'":'&#39;' })[c];
  });
}

function load(){
  fetch(ctx + '/api/tickets/' + ticketId).then(function(r){ return r.json(); }).then(function(res){
    if (!res.success){ document.getElementById('header').innerHTML = '<div class="alert alert-danger">' + escapeHtml(res.message) + '</div>'; return; }
    var t = res.data;
    document.getElementById('header').innerHTML =
      '<div><h1>' + escapeHtml(t.ticketCode) + ' - ' + escapeHtml(t.title) + '</h1>'
      + '<p class="page-subtitle">' + escapeHtml(t.description) + '</p></div>'
      + '<div class="page-header-actions">' + GameDesk.statusBadge(t.status) + ' ' + GameDesk.priorityBadge(t.priority)
      + (t.staffName ? ' <span class="text-muted small">Nhan vien: ' + escapeHtml(t.staffName) + '</span>' : ' <span class="text-muted small">Chua co nhan vien nhan</span>')
      + '</div>';

    var thread = '';
    (t.messages || []).forEach(function(m){
      var mine = m.senderRole === 'USER';
      thread += '<div class="chat-row ' + (mine ? 'mine' : 'theirs') + '">'
              + '<div class="chat-meta">' + escapeHtml(m.senderName) + ' - ' + new Date(m.createdAt).toLocaleString('vi-VN') + '</div>'
              + '<div class="chat-bubble">' + escapeHtml(m.message) + '</div></div>';
    });
    document.getElementById('thread').innerHTML = thread || '<p class="text-empty">Chua co tin nhan nao.</p>';
    var threadEl = document.getElementById('thread');
    threadEl.scrollTop = threadEl.scrollHeight;

    var actions = '';
    if (t.status === 'RESOLVED' && !t.ratingScore) {
      actions += '<h2>Xac nhan &amp; danh gia</h2>'
        + '<div class="mb-2"><select id="score" class="form-select"><option value="5">5 sao - Rat hai long</option>'
        + '<option value="4">4 sao</option><option value="3">3 sao</option><option value="2">2 sao</option><option value="1">1 sao</option></select></div>'
        + '<textarea id="comment" class="form-control mb-2" placeholder="Nhan xet (khong bat buoc)"></textarea>'
        + '<button class="btn btn-success btn-sm" onclick="submitRating()">Xac nhan da giai quyet</button>';
    } else if (t.status === 'CLOSED' || t.status === 'RESOLVED') {
      actions += '<h2>Chua hai long?</h2>'
        + '<textarea id="reopenReason" class="form-control mb-2" placeholder="Ly do mo lai ticket"></textarea>'
        + '<button class="btn btn-outline-warning btn-sm" onclick="reopenTicket()">Mo lai ticket</button>';
    } else {
      actions += '<p class="text-muted small mb-0">Ticket dang duoc xu ly. Ban se nhan thong bao khi co cap nhat.</p>';
    }
    document.getElementById('actionBox').innerHTML = actions;

    var hist = '';
    (t.history || []).forEach(function(h){
      hist += '<li class="list-group-item"><b>' + escapeHtml(h.actorName) + '</b> - ' + escapeHtml(h.action)
            + (h.reason ? (' (' + escapeHtml(h.reason) + ')') : '')
            + '<div class="text-muted">' + new Date(h.createdAt).toLocaleString('vi-VN') + '</div></li>';
    });
    document.getElementById('historyList').innerHTML = hist || '<li class="list-group-item text-empty">Chua co lich su.</li>';
  });
}

function sendMessage(){
  var msg = document.getElementById('msgInput').value;
  if (!msg) return;
  fetch(ctx + '/api/tickets/' + ticketId + '/messages', {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({message: msg})
  }).then(function(){ document.getElementById('msgInput').value=''; load(); });
}

function submitRating(){
  var body = { score: parseInt(document.getElementById('score').value), comment: document.getElementById('comment').value };
  fetch(ctx + '/api/ratings/' + ticketId, {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body)
  }).then(function(){ load(); });
}

function reopenTicket(){
  var reason = document.getElementById('reopenReason').value;
  fetch(ctx + '/api/tickets/' + ticketId + '/reopen', {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({reason: reason})
  }).then(function(){ load(); });
}

load();

/*
 * Realtime chat (BF9/BF10, UC10/UC11): mo 1 ket noi WebSocket rieng cho DUNG ticket dang xem.
 * Khi Staff gui tin nhan tren may khac, server (ChatEndpoint/ChatSocketRegistry) se push ngay
 * lap tuc toi day - ta goi lai load() de lay du lieu moi nhat tu server (don gian, an toan, tranh
 * loi trung lap tin nhan so voi cach tu chen truc tiep payload vao DOM).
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

// Realtime status/notification (BF5): sidebar.js da mo san 1 ket noi WebSocket toi /ws/notify.
// Neu thong bao vua den thuoc VE DUNG ticket dang xem (vi du: Staff vua doi trang thai sang
// "Da giai quyet"), lam moi trang ngay de nguoi dung khong phai F5.
window.addEventListener('gamedesk:notification', function (evt) {
  var n = evt.detail;
  if (n && String(n.ticketId) === String(ticketId)) load();
});
</script>
</body></html>
