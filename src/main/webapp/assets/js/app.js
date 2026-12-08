(function(){
  /* Colour status / priority badges from their text so JSP logic stays untouched */
  var MAP={
    OPEN:'b-blue',ASSIGNED:'b-indigo',IN_PROGRESS:'b-teal',WAITING_FOR_CUSTOMER:'b-amber',ESCALATED:'b-orange',
    RESOLVED:'b-green',CLOSED:'b-gray',REOPENED:'b-violet',INVESTIGATING:'b-teal',
    CRITICAL:'b-red',HIGH:'b-orange',MEDIUM:'b-amber',LOW:'b-green',
    ACTIVE:'b-green',SUSPENDED:'b-gray',SUCCESS:'b-green',COMPLETED:'b-green',PENDING:'b-amber',FAILED:'b-red'
  };
  document.querySelectorAll('.badge').forEach(function(b){
    var t=b.textContent.trim().toUpperCase().replace(/\s+/g,'_');
    if(MAP[t]){ b.classList.add(MAP[t]); return; }
    if(/^OVERDUE/.test(t)) b.classList.add('b-red');
    else if(/^DUE_IN/.test(t)) b.classList.add('b-amber');
    else if(/MIN_LEFT$/.test(t)) b.classList.add('b-green');
    else if(t) b.classList.add('b-gray');
  });
  /* Highlight current nav link */
  var p=location.pathname;
  document.querySelectorAll('.navbar .nav-link').forEach(function(a){
    var h=a.getAttribute('href'); if(h && p.indexOf(h)===0) a.classList.add('active');
  });
  /* Password show/hide */
  document.querySelectorAll('.pw-toggle').forEach(function(btn){
    btn.addEventListener('click',function(){
      var i=btn.parentElement.querySelector('input'), ic=btn.querySelector('i'), show=i.type==='password';
      i.type=show?'text':'password'; ic.className=show?'bi bi-eye-slash':'bi bi-eye';
    });
  });
  /* Theme toggle (light / dark), preference saved in localStorage */
  var root=document.documentElement;
  function sync(){ var d=root.getAttribute('data-bs-theme')==='dark';
    document.querySelectorAll('.theme-toggle i').forEach(function(i){ i.className='bi '+(d?'bi-sun':'bi-moon-stars'); }); }
  sync();
  document.querySelectorAll('.theme-toggle').forEach(function(b){
    b.addEventListener('click',function(){
      var next=root.getAttribute('data-bs-theme')==='dark'?'light':'dark';
      root.setAttribute('data-bs-theme',next);
      try{ localStorage.setItem('br-theme',next); }catch(e){}
      sync();
      if(window.Chart){ Chart.defaults.color=next==='dark'?'#93a1ba':'#64748b';
        Object.values(Chart.instances||{}).forEach(function(c){ c.update(); }); }
    });
  });
})();
