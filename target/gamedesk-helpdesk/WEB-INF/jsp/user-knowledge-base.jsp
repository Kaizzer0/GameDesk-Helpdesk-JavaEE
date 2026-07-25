<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi"><head><meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Thu vien FAQ - GameDesk Helpdesk</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<div class="app-shell">
<%@ include file="/WEB-INF/jsp/common/sidebar.jsp" %>
<div class="main-content">
  <div class="page-header">
    <div>
      <h1>Thu vien cau hoi</h1>
      <p class="page-subtitle">Tim cau tra loi nhanh truoc khi tao ticket moi.</p>
    </div>
  </div>
  <input id="kw" class="form-control mb-3" placeholder="Tim cau hoi..." onkeyup="search()">
  <div id="list" class="list-group"></div>
</div>
</div>
<script>
var ctx = '${pageContext.request.contextPath}';
function search(){
  var kw = document.getElementById('kw').value;
  fetch(ctx + '/api/faq?keyword=' + encodeURIComponent(kw)).then(r=>r.json()).then(res=>{
    var html = '';
    (res.data || []).forEach(function(f){
      html += '<div class="list-group-item"><b>' + f.question + '</b><p class="mb-0 text-muted small">' + f.answer + '</p></div>';
    });
    document.getElementById('list').innerHTML = html || '<div class="text-empty">Khong tim thay ket qua.</div>';
  });
}
search();
</script>
</body></html>
