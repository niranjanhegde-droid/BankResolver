<%@ page contentType="text/html;charset=UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/img/favicon.svg">
<script>(function(){try{var t=localStorage.getItem("br-theme")||(matchMedia("(prefers-color-scheme:dark)").matches?"dark":"light");document.documentElement.setAttribute("data-bs-theme",t)}catch(e){}})()</script><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"><title>Sign in</title></head>
<body><button type="button" class="theme-fab theme-toggle" aria-label="Toggle dark mode"><i class="bi bi-moon-stars"></i></button><div class="auth-wrap">
<div class="auth-side">
<a href="${pageContext.request.contextPath}/" class="brand-logo text-decoration-none"><img src="${pageContext.request.contextPath}/assets/img/logo.svg" alt="">BankResolve</a>
<div><h1>Welcome back.<br>Your disputes, <span style="color:#5eead4">resolved.</span></h1><p class="lead">Sign in to track complaints, verify transactions and manage cases.</p>
<ul class="auth-points"><li><i class="bi bi-shield-lock"></i>Encrypted passwords &amp; CSRF protection</li><li><i class="bi bi-stopwatch"></i>SLA-tracked resolution times</li><li><i class="bi bi-clock-history"></i>Complete status history &amp; audit trail</li></ul></div>
<small style="color:rgba(255,255,255,.55)">Educational simulation &middot; fictional data</small></div>
<div class="auth-main"><div class="auth-card">
<div class="mb-4"><h3 class="mb-1">Sign in</h3><p class="text-muted mb-0">Enter your credentials to continue</p></div>
<c:if test="${not empty error}"><div class="alert alert-danger d-flex gap-2"><i class="bi bi-exclamation-octagon"></i><div><c:out value="${error}"/></div></div></c:if>
<c:if test="${param.reset == '1'}"><div class="alert alert-success d-flex gap-2"><i class="bi bi-check-circle"></i><div>Password updated. Please sign in.</div></div></c:if><c:if test="${param.registered == '1'}"><div class="alert alert-success d-flex gap-2"><i class="bi bi-check-circle"></i><div>Registered. Please sign in.</div></div></c:if>
<form method="post" action="${pageContext.request.contextPath}/login"><input type="hidden" name="csrf" value="${csrf}">
<label class="form-label">Email</label>
<div class="input-group mb-3"><span class="input-group-text"><i class="bi bi-envelope"></i></span><input class="form-control" type="email" name="email" placeholder="you@example.com" required></div>
<label class="form-label">Password</label>
<div class="input-group mb-3"><span class="input-group-text"><i class="bi bi-lock"></i></span><input class="form-control" type="password" name="password" placeholder="Your password" required><button type="button" class="btn pw-toggle" tabindex="-1"><i class="bi bi-eye"></i></button></div>
<div class="text-end mb-2"><a class="small" href="${pageContext.request.contextPath}/forgot-password">Forgot password?</a></div><button class="btn btn-br w-100 mt-2 py-2"><i class="bi bi-box-arrow-in-right"></i>Sign in</button></form>
<div class="demo-box mt-4"><i class="bi bi-info-circle me-1"></i><b>Demo accounts</b> (password <code>Demo@123</code>)<br>customer@bankresolve.demo<br>officer@bankresolve.demo<br>admin@bankresolve.demo</div>
<div class="mt-3 text-center">New here? <a class="fw-semibold" href="${pageContext.request.contextPath}/register">Create an account</a></div>
</div></div></div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script></body></html>
