<%@ taglib prefix="c" uri="jakarta.tags.core" %><nav class="navbar navbar-expand-xl navbar-dark sticky-top"><div class="container">
<a class="navbar-brand" href="${pageContext.request.contextPath}/admin/dashboard"><img src="${pageContext.request.contextPath}/assets/img/logo.svg" alt="">BankResolve<span class="role-tag">Admin</span></a>
<button class="navbar-toggler border-0" data-bs-toggle="collapse" data-bs-target="#n"><span class="navbar-toggler-icon"></span></button>
<div class="collapse navbar-collapse" id="n"><ul class="navbar-nav ms-xl-3 me-auto">
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard"><i class="bi bi-speedometer2"></i>Overview</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/complaints"><i class="bi bi-chat-square-text"></i>Complaints</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/sla"><i class="bi bi-stopwatch"></i>SLA</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/users"><i class="bi bi-people"></i>Users</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/incidents"><i class="bi bi-exclamation-triangle"></i>Incidents</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/departments"><i class="bi bi-diagram-3"></i>Departments</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/reports"><i class="bi bi-bar-chart-line"></i>Reports</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/audit-logs"><i class="bi bi-journal-text"></i>Audit</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/notifications"><i class="bi bi-bell"></i>Alerts<c:if test="${unread > 0}"><span class="badge text-bg-danger rounded-pill ms-1">${unread}</span></c:if></a></li><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/profile"><i class="bi bi-person-circle"></i>Profile</a></li></ul>
<button type="button" class="btn btn-outline-light btn-sm theme-toggle me-md-2 mb-2 mb-md-0" aria-label="Toggle dark mode"><i class="bi bi-moon-stars"></i></button>
<form method="post" action="${pageContext.request.contextPath}/logout" class="d-flex"><button class="btn btn-outline-light btn-sm"><i class="bi bi-box-arrow-right"></i>Log out</button></form></div></div></nav>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js" defer></script>
