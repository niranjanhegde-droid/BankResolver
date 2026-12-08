<%@ taglib prefix="c" uri="jakarta.tags.core" %><nav class="navbar navbar-expand-md navbar-dark sticky-top"><div class="container">
<a class="navbar-brand" href="${pageContext.request.contextPath}/officer/dashboard"><img src="${pageContext.request.contextPath}/assets/img/logo.svg" alt="">BankResolve<span class="role-tag">Officer</span></a>
<button class="navbar-toggler border-0" data-bs-toggle="collapse" data-bs-target="#n"><span class="navbar-toggler-icon"></span></button>
<div class="collapse navbar-collapse" id="n"><ul class="navbar-nav ms-md-3 me-auto">
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/officer/dashboard"><i class="bi bi-speedometer2"></i>Dashboard</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/officer/assigned-complaints"><i class="bi bi-inboxes"></i>Assigned complaints</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/officer/notifications"><i class="bi bi-bell"></i>Notifications<c:if test="${unread > 0}"><span class="badge text-bg-danger rounded-pill ms-1">${unread}</span></c:if></a></li><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/officer/profile"><i class="bi bi-person-circle"></i>Profile</a></li></ul>
<button type="button" class="btn btn-outline-light btn-sm theme-toggle me-md-2 mb-2 mb-md-0" aria-label="Toggle dark mode"><i class="bi bi-moon-stars"></i></button>
<form method="post" action="${pageContext.request.contextPath}/logout" class="d-flex"><button class="btn btn-outline-light btn-sm"><i class="bi bi-box-arrow-right"></i>Log out</button></form></div></div></nav>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js" defer></script>
