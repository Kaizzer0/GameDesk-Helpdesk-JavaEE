<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Xuat bao cao - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Xuat bao cao ticket</h1>
      <p class="page-subtitle">Chon khoang thoi gian can xuat, he thong se tao file CSV danh sach ticket trong khoang do.</p>
    </div>
  </div>
  <div class="card" style="max-width:520px">
    <div class="card-body d-flex align-items-end flex-wrap gap-2">
      <div>
        <label class="form-label small mb-0">Tu ngay</label>
        <input type="date" id="exportFrom" class="form-control form-control-sm">
      </div>
      <div>
        <label class="form-label small mb-0">Den ngay</label>
        <input type="date" id="exportTo" class="form-control form-control-sm">
      </div>
      <button class="btn btn-sm btn-primary" onclick="exportReport()">Tai xuong CSV</button>
    </div>
  </div>
  <div id="msgBox" class="alert d-none mt-3"></div>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';

function pad2(n){ return n < 10 ? '0' + n : '' + n; }
function toDateInput(d){ return d.getFullYear() + '-' + pad2(d.getMonth() + 1) + '-' + pad2(d.getDate()); }
(function initDefaults(){
  var today = new Date();
  var firstDay = new Date(today.getFullYear(), today.getMonth(), 1);
  document.getElementById('exportFrom').value = toDateInput(firstDay);
  document.getElementById('exportTo').value = toDateInput(today);
})();

function showMsg(text, ok){
  var box = document.getElementById('msgBox');
  box.className = 'alert mt-3 ' + (ok ? 'alert-success' : 'alert-danger');
  box.textContent = text;
}

function exportReport(){
  var from = document.getElementById('exportFrom').value;
  var to = document.getElementById('exportTo').value;
  if (!from || !to){ showMsg('Vui long chon du Tu ngay va Den ngay', false); return; }
  fetch(ctx + '/api/export/tickets?from=' + from + '&to=' + to).then(function(r){
    if (!r.ok){ showMsg('Xuat bao cao that bai, vui long thu lai', false); return null; }
    return r.blob();
  }).then(function(blob){
    if (!blob) return;
    var url = window.URL.createObjectURL(blob);
    var a = document.createElement('a');
    a.href = url;
    a.download = 'tickets_' + from + '_' + to + '.csv';
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);
    showMsg('Da tai file bao cao thanh cong', true);
  });
}
</script>
</body></html>
