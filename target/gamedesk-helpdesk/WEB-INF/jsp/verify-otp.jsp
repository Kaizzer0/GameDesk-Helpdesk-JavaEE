<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Nhap OTP - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-shell">
    <div class="auth-brand-panel">
        <div class="accent-bar"></div>
        <div class="wordmark">GameDesk Helpdesk</div>
        <p>Ma OTP gom 6 so vua duoc gui ve email cua ban, co hieu luc trong thoi gian ngan. Nhap chinh xac de tiep tuc.</p>
    </div>
    <div class="auth-form-panel">
        <div class="auth-form-card">
            <h1>Nhap ma OTP</h1>
            <p class="auth-subtitle">Kiem tra hop thu den cua ban</p>
            <div id="msgBox" class="alert d-none"></div>
            <div class="mb-3"><input id="otp" class="form-control" maxlength="6" placeholder="6 chu so"></div>
            <button class="btn btn-primary w-100" onclick="verify()">Xac nhan</button>
        </div>
    </div>
</div>
<script>
function verify(){
  const email = sessionStorage.getItem('resetEmail');
  const otp = document.getElementById('otp').value;
  fetch('${pageContext.request.contextPath}/api/auth/verify-otp', {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({email, otp})
  }).then(r=>r.json()).then(res=>{
    if (res.success){
      sessionStorage.setItem('resetToken', res.data);
      window.location.href='${pageContext.request.contextPath}/reset-password';
    } else {
      const box=document.getElementById('msgBox');
      box.classList.remove('d-none'); box.classList.add('alert-danger'); box.textContent=res.message;
    }
  });
}
</script>
</body></html>
