<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Tao ticket moi - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content" style="max-width:640px">
  <div class="page-header">
    <div>
      <h1>Tao ticket ho tro</h1>
      <p class="page-subtitle">Mo ta cang chi tiet, doi ngu ho tro cang xu ly nhanh.</p>
    </div>
  </div>
  <div id="msgBox" class="alert d-none"></div>
  <div class="mb-3">
    <label class="form-label">Game</label>
    <select id="gameId" class="form-select"></select>
  </div>
  <div class="mb-3">
    <label class="form-label">Danh muc</label>
    <select id="categoryId" class="form-select"></select>
  </div>
  <div class="mb-3">
    <label class="form-label">Tieu de</label>
    <input id="title" class="form-control" placeholder="Vi du: Khong dang nhap duoc sau khi cap nhat">
  </div>
  <div class="mb-3">
    <label class="form-label">Mo ta chi tiet</label>
    <textarea id="description" class="form-control" rows="4"></textarea>
  </div>
  <div class="form-check mb-3">
    <input class="form-check-input" type="checkbox" id="refundCheck" onchange="toggleRefund()">
    <label class="form-check-label" for="refundCheck">Day la yeu cau hoan tien</label>
  </div>
  <div id="refundFields" class="d-none info-panel mb-3">
    <div class="mb-2"><label class="form-label">So tien can hoan (VND)</label>
      <input id="refundAmount" type="number" class="form-control"></div>
    <div class="mb-2"><label class="form-label">Phuong thuc</label>
      <input id="refundMethod" class="form-control" placeholder="MOMO / ZaloPay / The..."></div>
    <div class="form-text">He thong tu dong duyet neu so tien &lt;= 500.000d, ngoai ra se chuyen Staff xet duyet thu cong.</div>
  </div>
  <button class="btn btn-primary" onclick="submitTicket()">Gui ticket</button>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';

function toggleRefund(){
  document.getElementById('refundFields').classList.toggle('d-none', !document.getElementById('refundCheck').checked);
}

// Danh muc dong bo voi database/schema.sql (games, ticket_categories) qua servlet danh muc.

function loadOptions(url, selectId, labelField){
  fetch(url).then(function(r){ return r.json(); }).then(function(res){
    var select = document.getElementById(selectId);
    var html = '';
    (res.data || []).forEach(function(item){
      html += '<option value="' + item.id + '">' + item[labelField] + '</option>';
    });
    select.innerHTML = html;
  });
}
loadOptions(ctx + '/api/games', 'gameId', 'name');
loadOptions(ctx + '/api/ticket-categories', 'categoryId', 'name');

function submitTicket(){
  var body = {
    gameId: parseInt(document.getElementById('gameId').value),
    categoryId: parseInt(document.getElementById('categoryId').value),
    title: document.getElementById('title').value,
    description: document.getElementById('description').value,
    refundRequested: document.getElementById('refundCheck').checked,
    refundAmount: document.getElementById('refundCheck').checked ? parseFloat(document.getElementById('refundAmount').value || '0') : null,
    refundPaymentMethod: document.getElementById('refundMethod').value
  };
  fetch(ctx + '/api/tickets', {
    method: 'POST', headers: {'Content-Type':'application/json'}, body: JSON.stringify(body)
  }).then(function(r){ return r.json(); }).then(function(res){
    var box = document.getElementById('msgBox');
    box.classList.remove('d-none','alert-danger','alert-success');
    if (res.success){
      box.classList.add('alert-success');
      box.textContent = 'Da gui ticket ' + res.data.ticketCode + '. Dang chuyen ve trang chinh...';
      setTimeout(function(){ window.location.href = ctx + '/user-dashboard'; }, 1200);
    } else {
      box.classList.add('alert-danger');
      box.textContent = res.message;
    }
  });
}
</script>
</body></html>
