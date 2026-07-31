<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Dashboard - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Dashboard tong hop</h1>
      <p class="page-subtitle">So lieu cap nhat theo thoi gian thuc, cache 5 phut.</p>
    </div>
  </div>

  <div class="row g-3" id="statCards"></div>

  <div class="chart-grid mt-4">
    <div class="chart-card">
      <h2>Ticket theo trang thai</h2>
      <div class="chart-card-body"><canvas id="statusChart"></canvas></div>
    </div>
    <div class="chart-card">
      <h2>Ticket theo do uu tien</h2>
      <div class="chart-card-body"><canvas id="priorityChart"></canvas></div>
    </div>
  </div>

  <div class="section-heading">Workload tung Staff</div>
  <table class="table"><thead><tr><th>Nhan vien</th><th>Ticket dang mo</th><th>Diem TB</th></tr></thead>
  <tbody id="staffBody"></tbody></table>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';

var STATUS_LABELS = { PENDING_ASSIGNMENT:'Cho phan cong', NEW:'Moi', OPEN:'Dang mo', PENDING:'Cho xu ly', RESOLVED:'Da giai quyet', CLOSED:'Da dong', MERGED:'Da gop' };
var STATUS_COLORS = { PENDING_ASSIGNMENT:'#b91c1c', NEW:'#3730a3', OPEN:'#1d4ed8', PENDING:'#92400e', RESOLVED:'#15803d', CLOSED:'#374151', MERGED:'#7e22ce' };
var PRIORITY_LABELS = { LOW:'Thap', MEDIUM:'Trung binh', HIGH:'Cao' };
var PRIORITY_COLORS = { LOW:'#374151', MEDIUM:'#92400e', HIGH:'#b91c1c' };

fetch(ctx + '/api/dashboard/stats').then(r=>r.json()).then(res=>{
  if (!res.success) return;
  var d = res.data;

  document.getElementById('statCards').innerHTML =
      card('Ticket moi hom nay', d.newTicketsToday, '') +
      card('Vi pham SLA', d.slaBreachedCount, 'tone-danger') +
      card('TG xu ly TB (gio)', (d.avgResolutionHours || 0).toFixed(1), 'tone-warning') +
      card('Ty le hai long (%)', (d.satisfactionRatePercent || 0).toFixed(1), 'tone-success');

  var rows = '';
  (d.staffWorkload || []).forEach(function(s){
    rows += '<tr><td>' + s.staffName + '</td><td>' + s.openTicketCount + '</td><td>' + (s.avgRating||0).toFixed(1) + '</td></tr>';
  });
  document.getElementById('staffBody').innerHTML = rows || '<tr><td colspan="3" class="text-empty">Chua co nhan vien nao.</td></tr>';

  renderStatusChart(d.ticketCountByStatus || {});
  renderPriorityChart(d.ticketCountByPriority || {});
});

function card(label, value, tone){
  return '<div class="col-md-3"><div class="stat-card ' + tone + '">'
       + '<div class="stat-label">' + label + '</div>'
       + '<div class="stat-value">' + value + '</div></div></div>';
}

function renderStatusChart(map){
  var keys = Object.keys(map).filter(function(k){ return map[k] > 0; });
  var labels = keys.map(function(k){ return STATUS_LABELS[k] || k; });
  var values = keys.map(function(k){ return map[k]; });
  var colors = keys.map(function(k){ return STATUS_COLORS[k] || '#9aa0a6'; });
  new Chart(document.getElementById('statusChart'), {
    type: 'doughnut',
    data: { labels: labels, datasets: [{ data: values, backgroundColor: colors, borderWidth: 0 }] },
    options: { plugins: { legend: { position: 'bottom', labels: { boxWidth: 10, font: { size: 12 } } } }, cutout: '65%' }
  });
}

function renderPriorityChart(map){
  var order = ['LOW','MEDIUM','HIGH'];
  var keys = order.filter(function(k){ return map[k] !== undefined; });
  var labels = keys.map(function(k){ return PRIORITY_LABELS[k] || k; });
  var values = keys.map(function(k){ return map[k]; });
  var colors = keys.map(function(k){ return PRIORITY_COLORS[k] || '#9aa0a6'; });
  new Chart(document.getElementById('priorityChart'), {
    type: 'bar',
    data: { labels: labels, datasets: [{ data: values, backgroundColor: colors, borderRadius: 6, maxBarThickness: 56 }] },
    options: { plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true, ticks: { precision: 0 } } } }
  });
}
</script>
</body></html>
