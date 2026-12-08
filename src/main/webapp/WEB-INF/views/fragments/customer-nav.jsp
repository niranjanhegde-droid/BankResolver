<%@ taglib prefix="c" uri="jakarta.tags.core" %><nav class="navbar navbar-expand-md navbar-dark sticky-top"><div class="container">
<a class="navbar-brand" href="${pageContext.request.contextPath}/customer/dashboard"><img src="${pageContext.request.contextPath}/assets/img/logo.svg" alt="">BankResolve</a>
<button class="navbar-toggler border-0" data-bs-toggle="collapse" data-bs-target="#n"><span class="navbar-toggler-icon"></span></button>
<div class="collapse navbar-collapse" id="n"><ul class="navbar-nav ms-md-3 me-auto">
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/customer/dashboard"><i class="bi bi-grid-1x2"></i>Home</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/customer/raise-complaint"><i class="bi bi-plus-circle"></i>Raise complaint</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/customer/my-complaints"><i class="bi bi-folder2-open"></i>My complaints</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/customer/verify-transaction"><i class="bi bi-patch-check"></i>Verify transaction</a></li>
<li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/customer/notifications"><i class="bi bi-bell"></i>Notifications<c:if test="${unread > 0}"><span class="badge text-bg-danger rounded-pill ms-1">${unread}</span></c:if></a></li><li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/customer/profile"><i class="bi bi-person-circle"></i>Profile</a></li></ul>
<button type="button" class="btn btn-outline-light btn-sm theme-toggle me-md-2 mb-2 mb-md-0" aria-label="Toggle dark mode"><i class="bi bi-moon-stars"></i></button>
<form method="post" action="${pageContext.request.contextPath}/logout" class="d-flex"><button class="btn btn-outline-light btn-sm"><i class="bi bi-box-arrow-right"></i>Log out</button></form></div></div></nav>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js" defer></script>
