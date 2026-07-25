<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Dat lai mat khau - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-shell">
    <div class="auth-brand-panel">
        <div class="accent-bar"></div>
        <div class="wordmark">GameDesk Helpdesk</div>
        <p>Dat mat khau moi cho tai khoan cua ban. Nen chon mat khau it nhat 8 ky tu, khac voi mat khau cu.</p>
    </div>
    <div class="auth-form-panel">
        <div class="auth-form-card">
            <h1>Dat lai mat khau</h1>
            <p class="auth-subtitle">Buoc cuoi cung, gan xong roi</p>
            <div id="msgBox" class="alert d-none"></div>
            <div class="mb-3"><input id="newPassword" type="password" class="form-control" placeholder="Mat khau moi (toi thieu 8 ky tu)"></div>
            <button class="btn btn-primary w-100" onclick="reset()">Xac nhan</button>
        </div>
    </div>
</div>
<script>
function reset(){
  const resetToken = sessionStorage.getItem('resetToken');
  const newPassword = document.getElementById('newPassword').value;
  fetch('${pageContext.request.contextPath}/api/auth/reset-password', {
    method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({resetToken, newPassword})
  }).then(r=>r.json()).then(res=>{
    if (res.success){ window.location.href='${pageContext.request.contextPath}/login'; }
    else { const box=document.getElementById('msgBox'); box.classList.remove('d-none'); box.classList.add('alert-danger'); box.textContent=res.message; }
  });
}
</script>
</body></html>
