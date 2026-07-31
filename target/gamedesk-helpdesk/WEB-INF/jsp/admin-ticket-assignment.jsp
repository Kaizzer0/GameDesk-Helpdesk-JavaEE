<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Phân công ticket - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Phân công ticket</h1>
      <p class="page-subtitle">Danh sách ticket đang chờ được phân công cho Staff.</p>
    </div>
  </div>
  <table class="table">
    <thead><tr><th>Mã ticket</th><th>Tiêu đề</th><th>Độ ưu tiên</th><th>Trạng thái</th><th>Chọn Staff</th><th>Hành động</th></tr></thead>
    <tbody id="body"><tr><td colspan="6" class="text-empty">Đang tải...</td></tr></tbody>
  </table>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';
var staffList = [];

function loadStaff() {
  return fetch(ctx + '/api/users?role=STAFF').then(function(r){ return r.json(); }).then(function(res){
    if (res.success) {
      staffList = res.data || [];
    }
  });
}

function loadTickets() {
  fetch(ctx + '/api/tickets?status=PENDING_ASSIGNMENT').then(function(r){ return r.json(); }).then(function(res){
    var rows = '';
    (res.data || []).forEach(function(t){
      var staffOptions = '<option value="">-- Chọn Staff --</option>';
      staffList.forEach(function(staff){
        staffOptions += '<option value="' + staff.id + '">' + staff.fullName + ' (Workload: ' + staff.currentWorkload + ')</option>';
      });

      rows += '<tr><td>' + t.ticketCode + '</td><td>' + t.title + '</td>'
            + '<td>' + (window.GameDesk ? window.GameDesk.priorityBadge(t.priority) : t.priority) + '</td>'
            + '<td>' + (window.GameDesk ? window.GameDesk.statusBadge(t.status) : t.status) + '</td>'
            + '<td><select class="form-select form-select-sm" id="staff-select-' + t.id + '" style="min-width:200px">' + staffOptions + '</select></td>'
            + '<td><button class="btn btn-sm btn-primary" onclick="assignTicket(' + t.id + ')">Phân công</button></td></tr>';
    });
    document.getElementById('body').innerHTML = rows || '<tr><td colspan="6" class="text-empty">Không có ticket nào chờ phân công.</td></tr>';
  });
}

function assignTicket(ticketId) {
  var staffId = document.getElementById('staff-select-' + ticketId).value;
  if (!staffId) {
    alert('Vui lòng chọn Staff để phân công!');
    return;
  }
  fetch(ctx + '/api/tickets/' + ticketId + '/assign', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ staffId: parseInt(staffId) })
  }).then(function(r){ return r.json(); }).then(function(res){
    if (res.success) {
      alert('Phân công thành công!');
      loadTickets();
    } else {
      alert('Lỗi: ' + (res.message || 'Không thể phân công.'));
    }
  }).catch(function(e) {
    alert('Lỗi kết nối: ' + e);
  });
}

loadStaff().then(loadTickets);
</script>
</body></html>
