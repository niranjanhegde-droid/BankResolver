<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/img/favicon.svg">
<script>(function(){try{var t=localStorage.getItem("br-theme")||(matchMedia("(prefers-color-scheme:dark)").matches?"dark":"light");document.documentElement.setAttribute("data-bs-theme",t)}catch(e){}})()</script><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"><title>BankResolve - Complaint &amp; Dispute Management</title></head>
<body style="background:var(--bg)">
<header class="br-hero">
  <div class="land-nav"><div class="container d-flex justify-content-between align-items-center">
    <div class="brand-logo"><img src="${pageContext.request.contextPath}/assets/img/logo.svg" alt="">BankResolve</div>
    <div><button type="button" class="btn btn-glass btn-sm theme-toggle" aria-label="Toggle dark mode"><i class="bi bi-moon-stars"></i></button> <a class="btn btn-glass btn-sm me-1" href="${pageContext.request.contextPath}/login"><i class="bi bi-box-arrow-in-right"></i>Sign in</a>
    <a class="btn btn-light btn-sm" href="${pageContext.request.contextPath}/register"><i class="bi bi-person-plus"></i>Register</a></div>
  </div></div>
  <div class="container"><div class="row align-items-center g-5">
    <div class="col-lg-7">
      <span class="hero-badge mb-4"><i class="bi bi-shield-check"></i>Secure &middot; SLA-tracked &middot; Fully audited</span>
      <h1 class="hero-title mb-3">Resolve banking issues <span>faster, fairer, smarter.</span></h1>
      <p class="hero-sub">Raise complaints, verify transactions and track every dispute from first report to final resolution, with automatic priority and SLA monitoring.</p>
      <div class="mt-4 d-flex flex-wrap gap-2">
        <a class="btn btn-light btn-lg" href="${pageContext.request.contextPath}/login"><i class="bi bi-box-arrow-in-right"></i>Sign in</a>
        <a class="btn btn-glass btn-lg" href="${pageContext.request.contextPath}/register"><i class="bi bi-person-plus"></i>Create account</a>
      </div>
      <div class="hero-stats"><div><b>3</b><span>User roles</span></div><div><b>4</b><span>SLA priority tiers</span></div><div><b>100%</b><span>Audit trail</span></div></div>
    </div>
    <div class="col-lg-5 d-none d-lg-block"><div class="hero-mock">
      <div class="row-item"><div class="dot" style="background:rgba(96,165,250,.25);color:#93c5fd"><i class="bi bi-chat-square-text"></i></div><div class="flex-grow-1"><b>Card payment failed</b><br><small>Ref BR-2026-0142</small></div><span class="badge b-teal">IN_PROGRESS</span></div>
      <div class="row-item"><div class="dot" style="background:rgba(248,113,113,.25);color:#fca5a5"><i class="bi bi-exclamation-triangle"></i></div><div class="flex-grow-1"><b>UPI double debit</b><br><small>SLA: 42 min left</small></div><span class="badge b-red">CRITICAL</span></div>
      <div class="row-item"><div class="dot" style="background:rgba(94,234,212,.25);color:#5eead4"><i class="bi bi-check2-circle"></i></div><div class="flex-grow-1"><b>Refund processed</b><br><small>Resolved in 3.2 hrs</small></div><span class="badge b-green">RESOLVED</span></div>
    </div></div>
  </div></div>
  <svg class="wave" viewBox="0 0 1440 70" preserveAspectRatio="none"><path d="M0 40C240 80 480 0 720 25s480 55 720 5V70H0z" style="fill:var(--bg)"/></svg>
</header>

<section class="section"><div class="container">
  <div class="text-center mb-5"><h2 class="section-title">Everything a resolution desk needs</h2><p class="section-sub">One platform for customers, support officers and administrators.</p></div>
  <div class="row g-4">
    <div class="col-md-6 col-lg-4"><div class="card br-card feature"><div class="f-icon si-blue"><i class="bi bi-chat-square-text"></i></div><h5>Raise &amp; track complaints</h5><p class="text-muted mb-0">Submit with documents, get a reference number and follow every status change.</p></div></div>
    <div class="col-md-6 col-lg-4"><div class="card br-card feature"><div class="f-icon si-teal"><i class="bi bi-patch-check"></i></div><h5>Transaction verification</h5><p class="text-muted mb-0">Look up a transaction by reference before you file, or let officers cross-check it.</p></div></div>
    <div class="col-md-6 col-lg-4"><div class="card br-card feature"><div class="f-icon si-amber"><i class="bi bi-stopwatch"></i></div><h5>SLA &amp; priority engine</h5><p class="text-muted mb-0">Rule-based priority with live deadlines and automatic breach flagging.</p></div></div>
    <div class="col-md-6 col-lg-4"><div class="card br-card feature"><div class="f-icon si-red"><i class="bi bi-exclamation-triangle"></i></div><h5>Major incident handling</h5><p class="text-muted mb-0">Link many complaints to one outage and notify all affected customers at once.</p></div></div>
    <div class="col-md-6 col-lg-4"><div class="card br-card feature"><div class="f-icon si-violet"><i class="bi bi-bar-chart-line"></i></div><h5>Reports &amp; analytics</h5><p class="text-muted mb-0">Charts for categories, workload, resolution time and customer satisfaction.</p></div></div>
    <div class="col-md-6 col-lg-4"><div class="card br-card feature"><div class="f-icon si-navy"><i class="bi bi-shield-lock"></i></div><h5>Secure by design</h5><p class="text-muted mb-0">Hashed passwords, CSRF protection, role-based access and a complete audit log.</p></div></div>
  </div>
</div></section>

<section class="section pt-0"><div class="container">
  <div class="text-center mb-5"><h2 class="section-title">How it works</h2></div>
  <div class="row g-4 text-center">
    <div class="col-md-3"><div class="step-num">1</div><h6 class="justify-content-center">Report</h6><small class="text-muted">Customer raises a complaint</small></div>
    <div class="col-md-3"><div class="step-num">2</div><h6 class="justify-content-center">Assign</h6><small class="text-muted">Admin routes it to an officer</small></div>
    <div class="col-md-3"><div class="step-num">3</div><h6 class="justify-content-center">Investigate</h6><small class="text-muted">Officer verifies and updates status</small></div>
    <div class="col-md-3"><div class="step-num">4</div><h6 class="justify-content-center">Resolve</h6><small class="text-muted">Customer confirms and rates</small></div>
  </div>
</div></section>

<section class="pb-5"><div class="container"><div class="cta-band text-center">
  <h2 class="fw-bold mb-2 text-white">Ready to get an issue sorted?</h2><p class="mb-4" style="color:rgba(255,255,255,.8)">Sign in or create a free account in under a minute.</p>
  <a class="btn btn-light btn-lg me-2" href="${pageContext.request.contextPath}/login"><i class="bi bi-box-arrow-in-right"></i>Sign in</a><a class="btn btn-glass btn-lg" href="${pageContext.request.contextPath}/register"><i class="bi bi-person-plus"></i>Register</a>
</div></div></section>
<footer class="site-footer"><div class="container d-flex flex-wrap justify-content-between gap-2"><span><i class="bi bi-shield-check me-1"></i>BankResolve &middot; Educational simulation, fictional data</span><span>Java &middot; Servlets/JSP &middot; MySQL</span></div></footer>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script></body></html>
