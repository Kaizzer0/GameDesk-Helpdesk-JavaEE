<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Xac minh email - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="error-shell">
    <div id="result">
        <div class="error-message">Dang xac minh email cua ban...</div>
    </div>
</div>
<script>
const params = new URLSearchParams(window.location.search);
fetch('${pageContext.request.contextPath}/api/auth/verify-email?token=' + params.get('token'), {method:'POST'})
  .then(r=>r.json()).then(res=>{
    document.getElementById('result').innerHTML = res.success
      ? '<div class="error-message" style="color:var(--success)">Xac minh thanh cong.</div><a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Dang nhap ngay</a>'
      : '<div class="error-message" style="color:var(--danger)">' + res.message + '</div><a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/login">Ve trang dang nhap</a>';
  });
</script>
</body></html>
