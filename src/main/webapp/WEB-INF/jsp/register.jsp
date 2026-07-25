<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Dang ky - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-shell">
    <div class="auth-brand-panel">
        <div class="accent-bar"></div>
        <div class="wordmark">GameDesk Helpdesk</div>
        <p>Tao tai khoan de gui yeu cau ho tro, theo doi ticket va nhan thong bao ngay khi co cap nhat.</p>
    </div>
    <div class="auth-form-panel">
        <div class="auth-form-card">
            <h1>Tao tai khoan</h1>
            <p class="auth-subtitle">Chi mat vai giay de bat dau</p>
            <div id="msgBox" class="alert d-none"></div>
            <div class="mb-3"><label class="form-label">Ho ten</label><input id="fullName" class="form-control"></div>
            <div class="mb-3"><label class="form-label">Email</label><input id="email" type="email" class="form-control"></div>
            <div class="mb-3"><label class="form-label">Mat khau</label><input id="password" type="password" class="form-control"></div>
            <button class="btn btn-primary w-100" onclick="doRegister()">Dang ky</button>
            <div class="auth-links"><a href="${pageContext.request.contextPath}/login">Da co tai khoan? Dang nhap</a></div>
        </div>
    </div>
</div>
<script>
function doRegister(){
  const body = { fullName: document.getElementById('fullName').value,
                 email: document.getElementById('email').value,
                 password: document.getElementById('password').value };
  fetch('${pageContext.request.contextPath}/api/auth/register', {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body)
  }).then(r=>r.json()).then(res=>{
    const box=document.getElementById('msgBox');
    box.classList.remove('d-none','alert-danger','alert-success');
    box.classList.add(res.success ? 'alert-success' : 'alert-danger');
    box.textContent = res.message || (res.success ? 'Thanh cong' : 'Co loi xay ra');
  });
}
</script>
</body></html>
