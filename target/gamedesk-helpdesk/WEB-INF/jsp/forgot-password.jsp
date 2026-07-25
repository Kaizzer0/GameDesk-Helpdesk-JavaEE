<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Quen mat khau - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-shell">
    <div class="auth-brand-panel">
        <div class="accent-bar"></div>
        <div class="wordmark">GameDesk Helpdesk</div>
        <p>Nhap email da dang ky. He thong se gui ma OTP gom 6 so de ban xac minh va dat lai mat khau.</p>
    </div>
    <div class="auth-form-panel">
        <div class="auth-form-card">
            <h1>Khoi phuc mat khau</h1>
            <p class="auth-subtitle">Chung toi se gui ma OTP ve email cua ban</p>
            <div id="msgBox" class="alert d-none"></div>
            <div class="mb-3"><input id="email" type="email" class="form-control" placeholder="Email"></div>
            <button class="btn btn-primary w-100" onclick="sendOtp()">Gui ma OTP</button>
            <div class="auth-links"><a href="${pageContext.request.contextPath}/login">Quay lai dang nhap</a></div>
        </div>
    </div>
</div>
<script>
function sendOtp(){
  const email = document.getElementById('email').value;
  fetch('${pageContext.request.contextPath}/api/auth/forgot-password?email=' + encodeURIComponent(email), {method:'POST'})
    .then(r=>r.json()).then(res=>{
      sessionStorage.setItem('resetEmail', email);
      window.location.href = '${pageContext.request.contextPath}/verify-otp';
    });
}
</script>
</body></html>
