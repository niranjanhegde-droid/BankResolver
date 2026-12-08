<%@ page contentType="text/html;charset=UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"><link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet"><link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/img/favicon.svg"><script>(function(){try{var t=localStorage.getItem("br-theme")||(matchMedia("(prefers-color-scheme:dark)").matches?"dark":"light");document.documentElement.setAttribute("data-bs-theme",t)}catch(e){}})()</script><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"><title>Profile</title></head><body><jsp:include page="/WEB-INF/views/fragments/${nav}-nav.jsp"/>
<div class="container py-4" style="max-width:900px"><h4 class="br-brand mb-3"><i class="bi bi-person-circle me-2"></i>My profile</h4>
<c:if test="${not empty flash}"><div class="alert ${flashOk ? 'alert-success' : 'alert-danger'}"><c:out value="${flash}"/></div></c:if><c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>
<div class="row g-3"><div class="col-md-6"><div class="card br-card p-4"><h6 class="mb-3">Personal details</h6>
<form method="post" action="${pageContext.request.contextPath}${prefix}"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="action" value="profile">
<label class="form-label">Email</label><input class="form-control mb-3" value="<c:out value='${p.email}'/>" disabled>
<c:if test="${p.role == 'CUSTOMER'}"><label class="form-label">Account number</label><input class="form-control mb-3" value="<c:out value='${p.account_no}'/>" disabled></c:if>
<label class="form-label">Full name</label><input class="form-control mb-3" name="fullName" value="<c:out value='${p.full_name}'/>" required minlength="2" maxlength="100">
<c:if test="${p.role == 'CUSTOMER'}"><label class="form-label">Phone (10 digits)</label><input class="form-control mb-3" name="phone" value="<c:out value='${p.phone}'/>" pattern="\\d{10}"><label class="form-label">Address</label><textarea class="form-control mb-3" name="address" rows="2" maxlength="255"><c:out value="${p.address}"/></textarea></c:if>
<button class="btn btn-br"><i class="bi bi-check2-circle"></i>Save changes</button></form></div></div>
<div class="col-md-6"><div class="card br-card p-4"><h6 class="mb-3">Change password</h6>
<form method="post" action="${pageContext.request.contextPath}${prefix}"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="action" value="password">
<label class="form-label">Current password</label><input class="form-control mb-3" type="password" name="current" required>
<label class="form-label">New password (min 8)</label><input class="form-control mb-3" type="password" name="newPassword" minlength="8" required>
<label class="form-label">Confirm new password</label><input class="form-control mb-3" type="password" name="confirm" minlength="8" required>
<button class="btn btn-br"><i class="bi bi-key"></i>Update password</button></form></div></div></div></div>
</body></html>
