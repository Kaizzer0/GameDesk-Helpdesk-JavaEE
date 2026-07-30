<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Vi cua toi - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
<style>
.wallet-card {
    background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
    color: white;
    border-radius: 12px;
    padding: 24px;
    margin-bottom: 24px;
    box-shadow: 0 4px 15px rgba(0,0,0,0.1);
}
.wallet-balance {
    font-size: 2.5rem;
    font-weight: 700;
    margin: 10px 0 0 0;
}
</style>
</head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Vi cua toi</h1>
      <p class="page-subtitle">Quan ly so du va lich su giao dich hoan tien.</p>
    </div>
  </div>
  
  <div class="wallet-card">
      <div>So du hien tai</div>
      <div class="wallet-balance" id="walletBalance">0 VND</div>
  </div>

  <h4>Lich su giao dich</h4>
  <table class="table table-hover mt-3">
    <thead>
      <tr>
        <th>Thoi gian</th>
        <th>Ma Ticket</th>
        <th>Loai giao dich</th>
        <th>So tien</th>
      </tr>
    </thead>
    <tbody id="txnBody">
      <tr><td colspan="4" class="text-empty">Dang tai...</td></tr>
    </tbody>
  </table>
</div>
</div>

<script>
var ctx = '${pageContext.request.contextPath}';

fetch(ctx + '/api/wallet')
  .then(function(r) { return r.json(); })
  .then(function(res) {
    const balanceEl = document.getElementById('walletBalance');
    const bodyEl = document.getElementById('txnBody');

    if (!res.success) {
      bodyEl.innerHTML = '<tr><td colspan="4" class="text-empty text-danger">Loi: ' + (res.message || 'Khong the tai vi') + '</td></tr>';
      return;
    }

    const wallet = res.data;
    
    // Format balance
    const formatter = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' });
    balanceEl.textContent = formatter.format(wallet.balance);

    if (!wallet.transactions || wallet.transactions.length === 0) {
      bodyEl.innerHTML = '<tr><td colspan="4" class="text-empty">Ban chua co giao dich nao.</td></tr>';
      return;
    }

    var rows = '';
    wallet.transactions.forEach(function(t) {
      var dateStr = new Date(t.createdAt).toLocaleString('vi-VN');
      var ticketStr = t.ticketCode ? t.ticketCode : '-';
      var amountStr = formatter.format(t.amount);
      
      // Determine sign and color based on type. For now, REFUND is positive (credit)
      var amountClass = 'text-success';
      var typeLabel = 'Hoan tien';
      if (t.type !== 'REFUND') {
          typeLabel = t.type;
      }
      
      rows += '<tr>'
            + '<td>' + dateStr + '</td>'
            + '<td>' + ticketStr + '</td>'
            + '<td>' + typeLabel + '</td>'
            + '<td class="fw-bold ' + amountClass + '">+' + amountStr + '</td>'
            + '</tr>';
    });
    bodyEl.innerHTML = rows;
  })
  .catch(function(err) {
      document.getElementById('txnBody').innerHTML = '<tr><td colspan="4" class="text-empty text-danger">Loi ket noi.</td></tr>';
  });
</script>
</body>
</html>
