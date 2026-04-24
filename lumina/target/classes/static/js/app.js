/* ================================================================
   LUMINA — Complete SPA v3
   Auth, dashboard, progress, streak, leaderboard, essay, quiz,
   scores, toasts, PDF upload + AI summary + chat with PDF
   ================================================================ */

var state = {
  username: null, currentSubject: null, currentLevel: null,
  currentQuiz: null, progress: {}, streak: 0,
  activePdfId: null,  // which PDF is currently open for chat
};

var SUBJECT_META = {
  Math:      { icon:'🔢', desc:'Numbers & Logic',  color:'#7c6aff', glow:'rgba(124,106,255,0.3)' },
  History:   { icon:'📜', desc:'Past & Empires',   color:'#f0c060', glow:'rgba(240,192,96,0.3)'  },
  Biology:   { icon:'🧬', desc:'Life Sciences',    color:'#40e0a0', glow:'rgba(64,224,160,0.3)'  },
  Geography: { icon:'🌍', desc:'World & Maps',     color:'#40c0e0', glow:'rgba(64,192,224,0.3)'  },
  English:   { icon:'📚', desc:'Language & Prose', color:'#e060a0', glow:'rgba(224,96,160,0.3)'  },
};
var LEVELS = ['Easy','Medium','Hard'];
var PASS   = 7;

// Subject icons for PDF detection
var SUBJECT_ICONS = {
  Math:'🔢', History:'📜', Biology:'🧬', Geography:'🌍', English:'📚',
  Physics:'⚛️', Chemistry:'🧪', 'Computer Science':'💻',
  'Software Engineering':'⚙️', Economics:'📈', Literature:'📖',
  Philosophy:'🤔', Other:'📄',
};
var DIFFICULTY_COLORS = { Easy:'easy', Medium:'medium', Hard:'hard' };

// ── Starfield ─────────────────────────────────────────────────────
(function(){
  var canvas=document.getElementById('bg-canvas'); var ctx=canvas.getContext('2d');
  var W,H,stars=[],nebulas=[];
  function resize(){W=canvas.width=window.innerWidth;H=canvas.height=window.innerHeight;}
  function initStars(){
    stars=Array.from({length:160},function(){return{x:Math.random()*W,y:Math.random()*H,r:Math.random()*1.2+.2,o:Math.random()*.6+.1,sp:Math.random()*.4+.1,phase:Math.random()*Math.PI*2};});
    nebulas=Array.from({length:4},function(){return{x:Math.random()*W,y:Math.random()*H,r:Math.random()*300+200,hue:[240,270,200,300][Math.floor(Math.random()*4)],o:Math.random()*.04+.01};});
  }
  var t=0;
  function draw(){
    t+=.005; ctx.clearRect(0,0,W,H);
    var g=ctx.createRadialGradient(W/2,H/2,0,W/2,H/2,Math.max(W,H));
    g.addColorStop(0,'#080d1a'); g.addColorStop(1,'#050810');
    ctx.fillStyle=g; ctx.fillRect(0,0,W,H);
    nebulas.forEach(function(n){var g2=ctx.createRadialGradient(n.x,n.y,0,n.x,n.y,n.r);g2.addColorStop(0,'hsla('+n.hue+',60%,50%,'+n.o+')');g2.addColorStop(1,'transparent');ctx.fillStyle=g2;ctx.beginPath();ctx.arc(n.x,n.y,n.r,0,Math.PI*2);ctx.fill();});
    stars.forEach(function(s){var tw=Math.sin(t*s.sp+s.phase)*.3+.7;ctx.beginPath();ctx.arc(s.x,s.y,s.r,0,Math.PI*2);ctx.fillStyle='rgba(200,210,255,'+(s.o*tw)+')';ctx.fill();});
    ctx.save();ctx.globalAlpha=.03;
    var bx=W/2+Math.sin(t*.3)*W*.3;
    var b=ctx.createLinearGradient(bx-200,0,bx+200,H);
    b.addColorStop(0,'transparent');b.addColorStop(.5,'#7c6aff');b.addColorStop(1,'transparent');
    ctx.fillStyle=b;ctx.fillRect(0,0,W,H);ctx.restore();
    requestAnimationFrame(draw);
  }
  window.addEventListener('resize',function(){resize();initStars();});
  resize();initStars();draw();
}());

// ── Toast ─────────────────────────────────────────────────────────
function toast(msg,type,duration){
  type=type||'info'; duration=duration||3500;
  var icons={success:'✓',error:'✕',info:'✦'};
  var c=document.getElementById('toast-container'); if(!c)return;
  var t2=document.createElement('div'); t2.className='toast toast-'+type;
  t2.innerHTML='<span class="toast-icon">'+icons[type]+'</span><span class="toast-msg">'+msg+'</span>';
  c.appendChild(t2);
  function rm(){t2.classList.add('hiding');setTimeout(function(){t2.remove();},320);}
  var timer=setTimeout(rm,duration);
  t2.addEventListener('click',function(){clearTimeout(timer);rm();});
}

// ── API ───────────────────────────────────────────────────────────
async function api(method,path,body){
  var opts={method:method,headers:{'Content-Type':'application/json'},credentials:'same-origin'};
  if(body)opts.body=JSON.stringify(body);
  var res=await fetch(path,opts);
  var data=await res.json().catch(function(){return{};});
  return{ok:res.ok,status:res.status,data:data};
}

// ── View router ───────────────────────────────────────────────────
function showView(id){
  var cur=document.querySelector('.view:not(.hidden)');
  var next=document.getElementById(id); if(!next)return;
  if(cur&&cur!==next){
    cur.style.transition='opacity .2s,transform .2s'; cur.style.opacity='0'; cur.style.transform='translateY(-12px)';
    setTimeout(function(){cur.classList.add('hidden');cur.style.cssText='';next.classList.remove('hidden');next.style.animation='viewIn .5s cubic-bezier(.16,1,.3,1) both';},180);
  } else {
    document.querySelectorAll('.view').forEach(function(v){v.classList.add('hidden');});
    next.classList.remove('hidden'); next.style.animation='viewIn .5s cubic-bezier(.16,1,.3,1) both';
  }
}

// ── Ripple ────────────────────────────────────────────────────────
(function(){var s=document.createElement('style');s.textContent='@keyframes ripple{to{transform:scale(1);opacity:0}}';document.head.appendChild(s);}());
document.addEventListener('click',function(e){
  var btn=e.target.closest('.btn'); if(!btn)return;
  var r=document.createElement('span'); var rect=btn.getBoundingClientRect(); var sz=Math.max(rect.width,rect.height)*2;
  r.style.cssText='position:absolute;border-radius:50%;background:rgba(255,255,255,.15);width:'+sz+'px;height:'+sz+'px;pointer-events:none;left:'+(e.clientX-rect.left-sz/2)+'px;top:'+(e.clientY-rect.top-sz/2)+'px;transform:scale(0);animation:ripple .5s ease-out forwards;';
  btn.appendChild(r); setTimeout(function(){r.remove();},600);
});

// ── Helpers ───────────────────────────────────────────────────────
function el(id){return document.getElementById(id);}
function showError(id,msg){var e=el(id);if(!e)return;e.textContent=msg;e.classList.remove('hidden');e.style.animation='none';void e.offsetWidth;e.style.animation='shake .3s ease-in-out';}
function clearError(id){var e=el(id);if(!e)return;e.textContent='';e.classList.add('hidden');}
function escapeHtml(s){return String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');}

// ════════════════════════════════════════════ AUTH ════════════════
el('go-signup').addEventListener('click',function(e){e.preventDefault();clearError('login-error');showView('view-signup');});
el('go-login').addEventListener('click',function(e){e.preventDefault();clearError('signup-error');showView('view-login');});

async function doLogin(){
  clearError('login-error');
  var u=el('login-username').value.trim(); var p=el('login-password').value;
  if(!u||!p){showError('login-error','Please fill in all fields.');return;}
  var btn=el('login-btn'); btn.querySelector('.btn-text').textContent='Signing in…'; btn.disabled=true;
  var r=await api('POST','/api/auth/login',{username:u,password:p});
  btn.querySelector('.btn-text').textContent='Log In'; btn.disabled=false;
  if(r.ok){state.username=r.data.username;el('login-password').value='';toast('Welcome back, '+r.data.username+'! ✦','success');await loadProgressThenDashboard();}
  else showError('login-error',r.data.error||'Login failed.');
}
el('login-btn').addEventListener('click',doLogin);
el('login-password').addEventListener('keydown',function(e){if(e.key==='Enter')doLogin();});

async function doRegister(){
  clearError('signup-error');
  var u=el('signup-username').value.trim(); var p=el('signup-password').value; var cp=el('signup-confirm').value;
  if(!u||!p||!cp){showError('signup-error','Please fill in all fields.');return;}
  var btn=el('signup-btn'); btn.querySelector('.btn-text').textContent='Creating…'; btn.disabled=true;
  var r=await api('POST','/api/auth/register',{username:u,password:p,confirmPassword:cp});
  btn.querySelector('.btn-text').textContent='Create Account'; btn.disabled=false;
  if(r.ok){
    ['signup-username','signup-password','signup-confirm'].forEach(function(id){el(id).value='';});
    showView('view-login');
    setTimeout(function(){var msg=el('login-error');msg.style.cssText='color:var(--success);background:rgba(64,224,160,.08);border-color:rgba(64,224,160,.2)';msg.textContent='✓ Account created! Sign in below.';msg.classList.remove('hidden');setTimeout(function(){msg.classList.add('hidden');msg.style.cssText='';},4000);},400);
  } else showError('signup-error',r.data.error||'Registration failed.');
}
el('signup-btn').addEventListener('click',doRegister);
el('logout-btn').addEventListener('click',async function(){await api('POST','/api/auth/logout');state.username=null;state.progress={};state.streak=0;showView('view-login');});

// ════════════════════════════════════════ DASHBOARD ═══════════════
async function loadProgressThenDashboard(){
  var r=await api('GET','/api/scores/progress');
  if(r.ok){state.progress=r.data.progress;state.streak=r.data.streak;}
  showDashboard();
}
function showDashboard(){
  el('dash-greeting').textContent='Hello, '+state.username;
  var badge=el('streak-badge');
  if(state.streak>0){badge.textContent='🔥 '+state.streak+' day streak';badge.classList.remove('hidden');}
  else badge.classList.add('hidden');
  renderSubjectGrid(); renderProgressChart(); showView('view-dashboard');
}
function renderSubjectGrid(){
  var grid=el('subject-grid'); grid.innerHTML='';
  Object.keys(SUBJECT_META).forEach(function(subject,i){
    var meta=SUBJECT_META[subject]; var prog=state.progress[subject]||{};
    var allDone=(prog.easy&&prog.medium&&prog.hard)||false;
    var completed=prog.completedLevels||0; var nextLevel=!prog.easy?'Easy':!prog.medium?'Medium':'Hard';
    var pillsHTML=LEVELS.map(function(l){var done=prog[l.toLowerCase()];var isNext=l===nextLevel&&!allDone;var cls='s-level-pill '+l.toLowerCase()+(done?' beaten':isNext?' next':'');return'<span class="'+cls+'">'+(done?'✓ '+l:isNext?'▶ '+l:l)+'</span>';}).join('');
    var resumeLabel=allDone?'All Complete ✦':(completed>0?'Resume '+nextLevel+' →':'Start →');
    var card=document.createElement('div'); card.className='subject-card'; card.style.animationDelay=(i*.08)+'s';
    card.innerHTML='<div class="s-glow" style="background:radial-gradient(circle,'+meta.glow+',transparent)"></div><span class="s-icon">'+(allDone?'⭐':meta.icon)+'</span><div class="s-name">'+subject+'</div><div class="s-desc">'+meta.desc+'</div><div class="s-levels">'+pillsHTML+'</div><span class="s-arrow">'+resumeLabel+'</span>';
    card.addEventListener('mouseenter',function(){card.style.borderColor=meta.color+'60';card.style.boxShadow='0 12px 48px '+meta.glow+', 0 0 0 1px '+meta.color+'30';});
    card.addEventListener('mouseleave',function(){card.style.borderColor='';card.style.boxShadow='';});
    card.addEventListener('click',function(){startSubject(subject,nextLevel);});
    grid.appendChild(card);
  });
}
function renderProgressChart(){
  var chart=el('progress-chart'); chart.innerHTML='';
  var colors={Easy:'#10b981',Medium:'#f59e0b',Hard:'#ef4444'};
  Object.keys(SUBJECT_META).forEach(function(subject,i){
    var meta=SUBJECT_META[subject]; var prog=state.progress[subject]||{};
    var pct=Math.round((prog.completedLevels||0)/3*100);
    var dots=LEVELS.map(function(l){var done=prog[l.toLowerCase()];return'<div class="prog-level-dot'+(done?' done':'')+'"'+(done?' style="background:'+colors[l]+';box-shadow:0 0 6px '+colors[l]+'80"':'')+'>'+  '</div>';}).join('');
    var card=document.createElement('div'); card.className='prog-bar-card'; card.style.animationDelay=(i*.08)+'s';
    card.innerHTML='<div class="prog-bar-header"><span class="prog-bar-subject">'+meta.icon+' '+subject+'</span><span class="prog-bar-pct">'+pct+'%</span></div><div class="prog-track"><div class="prog-fill" data-pct="'+pct+'" style="background:'+meta.color+'"></div></div><div class="prog-levels">'+dots+'</div>';
    chart.appendChild(card);
  });
  setTimeout(function(){chart.querySelectorAll('.prog-fill').forEach(function(f){f.style.width=f.dataset.pct+'%';});},100);
}
el('scores-btn').addEventListener('click',showScores);
el('leaderboard-btn').addEventListener('click',showLeaderboard);

// ═══════════════════════════════════════════ ESSAY ════════════════
async function startSubject(subject,level){state.currentSubject=subject;state.currentLevel=level||'Easy';await loadEssay();}
async function loadEssay(){
  var r=await api('GET','/api/learning/essay/'+state.currentSubject+'/'+state.currentLevel);
  if(!r.ok){toast('Could not load essay: '+(r.data.error||'Server error'),'error');return;}
  el('essay-title').textContent=r.data.title;
  var badge=el('essay-level-badge'); badge.textContent=state.currentLevel; badge.className='level-badge badge-'+state.currentLevel.toLowerCase();
  el('essay-subject-icon').textContent=(SUBJECT_META[state.currentSubject]||{}).icon||'📖';
  el('essay-content').textContent=r.data.content; showView('view-essay');
}
el('essay-next-btn').addEventListener('click',loadQuiz);
el('essay-back-btn').addEventListener('click',function(){loadProgressThenDashboard();});

// ════════════════════════════════════════════ QUIZ ════════════════
async function loadQuiz(){
  var r=await api('GET','/api/learning/quiz/'+state.currentSubject+'/'+state.currentLevel);
  if(!r.ok){toast('Could not load quiz. Please try again.','error');return;}
  state.currentQuiz=r.data;
  el('quiz-title').textContent=state.currentSubject+' — '+state.currentLevel;
  el('quiz-subtitle').textContent=r.data.questions.length+' questions • need '+PASS+' to pass';
  el('quiz-progress-fill').style.width='0%';
  var container=el('questions-container'); container.innerHTML='';
  r.data.questions.forEach(function(q,i){
    var block=document.createElement('div'); block.className='question-block'; block.style.animationDelay=(i*.04)+'s';
    block.innerHTML='<div class="question-num">Question '+(i+1)+' of '+r.data.questions.length+'</div><div class="question-text">'+q.prompt+'</div><input type="text" data-qid="'+q.id+'" placeholder="Type your answer..." autocomplete="off"/>';
    container.appendChild(block);
  });
  container.addEventListener('input',function(){
    var inputs=container.querySelectorAll('input');
    var filled=Array.from(inputs).filter(function(i){return i.value.trim().length>0;}).length;
    el('quiz-progress-fill').style.width=(filled/inputs.length*100)+'%';
  });
  showView('view-quiz');
}
el('quiz-back-btn').addEventListener('click',function(){loadEssay();});
el('submit-btn').addEventListener('click',async function(){
  var answers=[]; document.querySelectorAll('#questions-container input').forEach(function(inp){answers.push({questionId:parseInt(inp.dataset.qid),answer:inp.value});});
  var btn=el('submit-btn'); btn.querySelector('.btn-text').textContent='Submitting…'; btn.disabled=true;
  var r=await api('POST','/api/learning/quiz/submit',{subject:state.currentSubject,level:state.currentLevel,answers:answers});
  btn.querySelector('.btn-text').textContent='Submit Quiz ✦'; btn.disabled=false;
  if(!r.ok){toast('Submission failed. Please try again.','error');return;}
  var correctIds=new Set(r.data.correctIds||[]);
  document.querySelectorAll('#questions-container input').forEach(function(inp){
    var correct=correctIds.has(parseInt(inp.dataset.qid));
    inp.classList.add(correct?'ans-correct':'ans-wrong'); inp.disabled=true;
    var hint=document.createElement('div'); hint.className='answer-hint '+(correct?'correct':'wrong');
    hint.textContent=correct?'✓ Correct!':'✕ Incorrect'; inp.parentNode.appendChild(hint);
  });
  await new Promise(function(resolve){setTimeout(resolve,900);});
  var pr=await api('GET','/api/scores/progress');
  if(pr.ok){state.progress=pr.data.progress;state.streak=pr.data.streak;}
  showResultModal(r.data);
});

// ════════════════════════════════════════ RESULT MODAL ════════════
function showResultModal(result){
  var passed=result.passed;
  el('modal-icon').textContent=passed?'✦':'◈';
  el('modal-title').textContent=passed?'Outstanding!':'Keep going!';
  el('modal-body').textContent=result.subject+' · '+result.level+' level'+(passed?'':' · Need '+result.passScore+' to pass');
  var counterEl=el('modal-score-counter');
  counterEl.innerHTML='<span id="sc-num">0</span><span class="sc-slash">/</span><span class="sc-total">'+result.total+'</span>';
  var cur=0; var target=result.score;
  function step(){if(cur<target){cur++;el('sc-num').textContent=cur;setTimeout(step,80);}}
  setTimeout(step,400);
  var dotsEl=el('modal-score-visual'); dotsEl.innerHTML='';
  for(var i=0;i<result.total;i++){var dot=document.createElement('div');dot.className='score-dot '+(i<result.score?'correct':'wrong');dot.style.animationDelay=(i*.05)+'s';dotsEl.appendChild(dot);}
  var pEl=el('modal-particles'); pEl.innerHTML='';
  if(passed){
    if(!document.getElementById('conf-st')){var cs=document.createElement('style');cs.id='conf-st';cs.textContent='@keyframes cfall{from{transform:translateY(0) rotate(0);opacity:1}to{transform:translateY(500px) rotate(720deg);opacity:0}}';document.head.appendChild(cs);}
    var cc=['#7c6aff','#f0c060','#40e0a0','#e060a0','#40c0e0'];
    for(var j=0;j<35;j++){var p=document.createElement('div');var sz=4+Math.random()*6;p.style.cssText='position:absolute;border-radius:50%;width:'+sz+'px;height:'+sz+'px;background:'+cc[j%cc.length]+';left:'+(Math.random()*100)+'%;top:-10px;animation:cfall '+(1.5+Math.random())+'s ease-in '+(Math.random()*.8)+'s both;';pEl.appendChild(p);}
  }
  var nextBtn=el('modal-next-btn'); var retryBtn=el('modal-retry-btn');
  if(passed&&result.hasNextLevel){nextBtn.classList.remove('hidden');nextBtn.querySelector('.btn-text').textContent='Next: '+result.nextLevel+' →';nextBtn.onclick=function(){state.currentLevel=result.nextLevel;closeModal();loadEssay();};}
  else nextBtn.classList.add('hidden');
  retryBtn.onclick=function(){closeModal();loadProgressThenDashboard();};
  el('result-modal').classList.remove('hidden');
}
function closeModal(){var m=el('result-modal');m.style.animation='fadeIn .2s ease reverse both';setTimeout(function(){m.classList.add('hidden');m.style.animation='';},200);}

// ════════════════════════════════════════════ SCORES ══════════════
async function showScores(){
  var r=await api('GET','/api/scores'); if(!r.ok){toast('Could not load scores.','error');return;}
  el('scores-title').textContent=state.username+"'s Progress";
  var streakVal=r.data.streak>0?r.data.streak+'🔥':'0';
  var colors=['#7c6aff','#40e0a0','#f0c060','#ff9040'];
  var labels=['Attempts','Total Score','Avg Score','Day Streak'];
  var values=[r.data.attempts,r.data.total,r.data.average,streakVal];
  var statsEl=el('scores-stats');
  statsEl.innerHTML=values.map(function(v,i){return'<div class="stat-card" style="animation-delay:'+(i*.1)+'s"><div class="stat-value" id="stat-val-'+i+'" style="color:'+colors[i]+';filter:drop-shadow(0 0 12px '+colors[i]+'60)">0</div><div class="stat-label">'+labels[i]+'</div></div>';}).join('');
  values.forEach(function(v,i){
    var statEl=el('stat-val-'+i); if(!statEl)return;
    var numeric=parseFloat(String(v).replace(/[^0-9.]/g,''));
    if(isNaN(numeric)||numeric===0){statEl.textContent=v;return;}
    var suffix=String(v).replace(/[0-9.]/g,''); var steps=40; var duration=900; var step=0;
    var interval=setInterval(function(){step++;var progress=step/steps;var eased=1-Math.pow(1-progress,3);var current=Math.round(numeric*eased*10)/10;statEl.textContent=(Number.isInteger(numeric)?Math.round(current):current.toFixed(1))+suffix;if(step>=steps){statEl.textContent=v;clearInterval(interval);}},duration/steps);
  });
  var wrap=el('scores-table-wrap');
  if(!r.data.scores||r.data.scores.length===0){wrap.innerHTML='<div class="empty-state"><div class="empty-icon">✦</div><p>No scores yet — start learning!</p></div>';}
  else{
    var rows=r.data.scores.map(function(s){var date=new Date(s.attemptedAt).toLocaleDateString();var bc='badge-'+s.level.toLowerCase();var pct=Math.round(s.score/s.total*100);var bar='<div style="width:80px;height:4px;background:rgba(255,255,255,.06);border-radius:2px;overflow:hidden;display:inline-block;vertical-align:middle;margin-left:8px"><div style="width:'+pct+'%;height:100%;background:linear-gradient(90deg,var(--primary),var(--gold));border-radius:2px"></div></div>';return'<tr><td>'+s.subject+'</td><td><span class="level-badge '+bc+'">'+s.level+'</span></td><td class="td-center">'+s.score+' / '+s.total+bar+'</td><td class="td-center">'+pct+'%</td><td class="td-center">'+date+'</td></tr>';}).join('');
    wrap.innerHTML='<table class="scores-table"><thead><tr><th>Subject</th><th>Level</th><th style="text-align:center">Score</th><th style="text-align:center">%</th><th style="text-align:center">Date</th></tr></thead><tbody>'+rows+'</tbody></table>';
  }
  showView('view-scores');
}
el('scores-back-btn').addEventListener('click',function(){loadProgressThenDashboard();});

// ══════════════════════════════════════════ LEADERBOARD ════════════
async function showLeaderboard(){
  var r=await api('GET','/api/scores/leaderboard'); if(!r.ok){toast('Could not load leaderboard.','error');return;}
  var lb=r.data.leaderboard||[]; var maxScore=lb.length>0?lb[0].total:1;
  var rankLabels=['🥇','🥈','🥉']; var rankClasses=['gold','silver','bronze'];
  var list=el('lb-list'); list.innerHTML='';
  if(lb.length===0){list.innerHTML='<div class="empty-state"><div class="empty-icon">🏆</div><p>No scores yet — be the first!</p></div>';}
  else{
    lb.forEach(function(entry,i){
      var isYou=entry.username.toLowerCase()===state.username.toLowerCase();
      var item=document.createElement('div'); item.className='lb-item'+(isYou?' lb-you':''); item.style.animationDelay=(i*.07)+'s';
      var rankLabel=i<3?rankLabels[i]:'#'+(i+1); var rankCls=i<3?rankClasses[i]:'';
      var barPct=Math.round(entry.total/maxScore*100);
      item.innerHTML='<div class="lb-rank '+rankCls+'">'+rankLabel+'</div><div class="lb-info"><div class="lb-username">'+entry.username+(isYou?' <span style="color:var(--primary);font-size:12px">(you)</span>':'')+  '</div><div class="lb-sub">Total points earned</div></div><div class="lb-bar-wrap"><div class="lb-bar" data-pct="'+barPct+'"></div></div><div class="lb-score">'+entry.total+'</div>';
      list.appendChild(item);
    });
    setTimeout(function(){list.querySelectorAll('.lb-bar').forEach(function(b){b.style.width=b.dataset.pct+'%';});},100);
  }
  showView('view-leaderboard');
}
el('lb-back-btn').addEventListener('click',function(){loadProgressThenDashboard();});

// ════════════════════════════════════════════ PDF TOOL ════════════
(function wirePdf(){
  var pdfBtn=el('pdf-btn'); var pdfBack=el('pdf-back-btn');
  if(pdfBtn)  pdfBtn.addEventListener('click',showPdfView);
  if(pdfBack) pdfBack.addEventListener('click',function(){loadProgressThenDashboard();});
  var dropZone=el('pdf-drop-zone');
  if(dropZone){
    dropZone.addEventListener('dragover',function(e){e.preventDefault();dropZone.classList.add('drag-over');});
    dropZone.addEventListener('dragleave',function(e){if(!dropZone.contains(e.relatedTarget))dropZone.classList.remove('drag-over');});
    dropZone.addEventListener('drop',function(e){e.preventDefault();dropZone.classList.remove('drag-over');var file=e.dataTransfer.files[0];if(!file)return;if(file.type!=='application/pdf'&&!file.name.toLowerCase().endsWith('.pdf')){toast('Please drop a PDF file.','error');return;}processPdfFile(file);});
  }
  var browseBtn=el('pdf-browse-btn'); var fileInput=el('pdf-file-input');
  if(browseBtn) browseBtn.addEventListener('click',function(e){e.stopPropagation();if(fileInput)fileInput.click();});
  if(fileInput) fileInput.addEventListener('change',function(e){if(e.target.files[0])processPdfFile(e.target.files[0]);});
  var submitQuizBtn=el('pdf-submit-quiz-btn');
  if(submitQuizBtn) submitQuizBtn.addEventListener('click',submitPdfQuiz);
  // Chat
  var sendBtn=el('pdf-chat-send-btn'); var chatInput=el('pdf-chat-input');
  if(sendBtn)    sendBtn.addEventListener('click',sendChatMessage);
  if(chatInput)  chatInput.addEventListener('keydown',function(e){if(e.key==='Enter'&&!e.shiftKey)sendChatMessage();});
  var clearChatBtn=el('pdf-clear-chat-btn');
  if(clearChatBtn) clearChatBtn.addEventListener('click',clearPdfChat);
}());

async function showPdfView(){
  var resultEl=el('pdf-result'); var fileInput=el('pdf-file-input');
  if(resultEl)  resultEl.classList.add('hidden');
  if(fileInput) fileInput.value='';
  state.activePdfId=null;
  resetUploadZone(); checkOllamaStatus();
  await loadPdfHistory(); showView('view-pdf');
}

async function checkOllamaStatus(){
  var badge=el('ollama-status-badge'); if(!badge)return;
  badge.classList.remove('hidden'); badge.className='ollama-badge';
  badge.innerHTML='<span class="ollama-dot"></span> Checking…';
  var r=await api('GET','/api/pdf/status');
  if(r.ok&&r.data.ollamaAvailable){
    badge.classList.add('online');
    badge.innerHTML='<span class="ollama-dot"></span> '+escapeHtml(r.data.model||'Ollama')+' Online';
  } else {
    badge.classList.add('offline'); badge.innerHTML='<span class="ollama-dot"></span> Ollama Offline';
    toast('Ollama is not running. In terminal: ollama serve','error',6000);
  }
}

async function processPdfFile(file){
  var progressEl=el('pdf-progress'); var progressFill=el('pdf-progress-fill');
  var progressLabel=el('pdf-progress-label'); var resultEl=el('pdf-result'); var uploadInner=el('pdf-upload-inner');
  if(resultEl)    resultEl.classList.add('hidden');
  if(uploadInner) uploadInner.style.opacity='0.3';
  if(progressEl)  progressEl.classList.remove('hidden');
  state.activePdfId=null;
  var stages=[
    {pct:8, label:'Reading PDF…',                    delay:0    },
    {pct:20,label:'Compressing document…',           delay:500  },
    {pct:35,label:'Detecting subject & level…',      delay:1000 },
    {pct:55,label:'Generating summary…',             delay:6000 },
    {pct:75,label:'Generating quiz questions…',      delay:20000},
    {pct:90,label:'Almost done…',                    delay:34000},
  ];
  var stageTimers=stages.map(function(s){return setTimeout(function(){if(progressLabel)progressLabel.textContent=s.label;if(progressFill)progressFill.style.width=s.pct+'%';},s.delay);});
  var formData=new FormData(); formData.append('file',file);
  try{
    var res=await fetch('/api/pdf/upload',{method:'POST',body:formData,credentials:'same-origin'});
    var data=await res.json().catch(function(){return{};});
    stageTimers.forEach(clearTimeout);
    if(progressFill)  progressFill.style.width='100%';
    if(progressLabel) progressLabel.textContent='Done!';
    await new Promise(function(resolve){setTimeout(resolve,500);});
    if(progressEl)   progressEl.classList.add('hidden');
    if(progressFill) progressFill.style.width='0%';
    if(uploadInner)  uploadInner.style.opacity='1';
    if(!res.ok){toast(data.error||'Upload failed.','error',6000);return;}
    state.activePdfId=data.id;
    renderPdfResult(data,true);
    toast('✦ Ready! Summary, chat & 15 quiz questions below.','success',4000);
    await loadPdfHistory();
  } catch(err){
    stageTimers.forEach(clearTimeout);
    if(progressEl)   progressEl.classList.add('hidden');
    if(uploadInner)  uploadInner.style.opacity='1';
    toast('Something went wrong. Is Ollama running? (ollama serve)','error',6000);
  }
}

function renderPdfResult(data, clearChat){
  var fnEl=el('pdf-filename'); var sumEl=el('pdf-summary'); var metaEl=el('pdf-summary-meta');
  if(fnEl)  fnEl.textContent='📄 '+data.fileName;
  if(sumEl) sumEl.textContent=data.summary;
  if(metaEl){
    var subjectIcon=SUBJECT_ICONS[data.detectedSubject]||'📄';
    var diffCls=DIFFICULTY_COLORS[data.detectedDifficulty]||'medium';
    metaEl.innerHTML=
      '<span class="pdf-meta-pill subject">'+subjectIcon+' '+(data.detectedSubject||'Other')+'</span>'+
      '<span class="pdf-meta-pill '+diffCls+'">'+(data.detectedDifficulty||'Medium')+'</span>'+
      (data.pageCount?'<span class="pdf-meta-pill">📄 '+data.pageCount+' pages</span>':'')+
      (data.wordCount?'<span class="pdf-meta-pill">📝 '+data.wordCount.toLocaleString()+' words</span>':'')+
      '<span class="pdf-meta-pill">🤖 Mistral AI</span>';
  }
  if(clearChat) resetChatUI();
  renderPdfQuestions(data.questions);
  var resultEl=el('pdf-result');
  if(resultEl){resultEl.classList.remove('hidden');resultEl.style.animation='viewIn 0.5s cubic-bezier(.16,1,.3,1) both';}
}

// ── Chat ──────────────────────────────────────────────────────────
var chatSuggestions=[
  'What are the main topics?','Explain the key concepts','Give me a quick summary',
  'What should I remember?','What is the most important point?',
];

function resetChatUI(){
  var msgs=el('pdf-chat-messages'); if(!msgs)return;
  msgs.innerHTML='';
  var empty=document.createElement('div'); empty.className='pdf-chat-empty'; empty.id='pdf-chat-empty';
  empty.innerHTML='<span style="font-size:32px">💬</span><p>Ask a question about this document…</p><div class="pdf-chat-suggestions" id="pdf-chat-suggestions"></div>';
  msgs.appendChild(empty);
  var sugEl=el('pdf-chat-suggestions');
  if(sugEl){
    chatSuggestions.forEach(function(s){
      var chip=document.createElement('div'); chip.className='pdf-chat-chip'; chip.textContent=s;
      chip.addEventListener('click',function(){var inp=el('pdf-chat-input');if(inp){inp.value=s;sendChatMessage();}});
      sugEl.appendChild(chip);
    });
  }
  var inp=el('pdf-chat-input'); if(inp)inp.value='';
}

async function sendChatMessage(){
  var inp=el('pdf-chat-input'); if(!inp)return;
  var message=inp.value.trim(); if(!message)return;
  if(!state.activePdfId){toast('Please upload a PDF first.','error');return;}
  inp.value='';
  // Hide empty state
  var empty=el('pdf-chat-empty'); if(empty)empty.remove();
  // Add user bubble
  appendChatBubble('user',message);
  // Add typing indicator
  var typingEl=appendTypingIndicator();
  var sendBtn=el('pdf-chat-send-btn');
  if(sendBtn){sendBtn.querySelector('.btn-text').textContent='…';sendBtn.disabled=true;}
  var r=await api('POST','/api/pdf/'+state.activePdfId+'/chat',{message:message});
  typingEl.remove();
  if(sendBtn){sendBtn.querySelector('.btn-text').textContent='Send';sendBtn.disabled=false;}
  if(r.ok) appendChatBubble('assistant',r.data.response);
  else appendChatBubble('assistant','Sorry, something went wrong. Is Ollama still running?');
}

function appendChatBubble(role,content){
  var msgs=el('pdf-chat-messages'); if(!msgs)return;
  var msg=document.createElement('div'); msg.className='pdf-chat-msg '+role;
  var time=new Date().toLocaleTimeString(undefined,{hour:'2-digit',minute:'2-digit'});
  msg.innerHTML='<div class="pdf-chat-bubble">'+escapeHtml(content)+'</div><div class="pdf-chat-time">'+time+'</div>';
  msgs.appendChild(msg);
  msgs.scrollTop=msgs.scrollHeight;
  return msg;
}

function appendTypingIndicator(){
  var msgs=el('pdf-chat-messages'); if(!msgs)return;
  var typing=document.createElement('div'); typing.className='pdf-chat-msg assistant';
  var bubble=document.createElement('div'); bubble.className='pdf-chat-bubble';
  bubble.innerHTML='<div class="pdf-chat-typing"><span></span><span></span><span></span></div>';
  typing.appendChild(bubble); msgs.appendChild(typing); msgs.scrollTop=msgs.scrollHeight;
  return typing;
}

async function clearPdfChat(){
  if(!state.activePdfId)return;
  await api('DELETE','/api/pdf/'+state.activePdfId+'/chat');
  resetChatUI();
  toast('Chat cleared.','info');
}

// ── Quiz ──────────────────────────────────────────────────────────
function renderPdfQuestions(questionsJsonOrArray){
  var container=el('pdf-questions'); if(!container)return; container.innerHTML='';
  var questions=[];
  try{questions=typeof questionsJsonOrArray==='string'?JSON.parse(questionsJsonOrArray):questionsJsonOrArray;}
  catch(e){container.innerHTML='<div class="empty-state"><div class="empty-icon">⚠</div><p>Could not parse questions from AI response.</p></div>';return;}
  if(!questions||questions.length===0){container.innerHTML='<div class="empty-state"><div class="empty-icon">◈</div><p>No questions generated. Try a longer PDF.</p></div>';return;}
  questions.forEach(function(q,i){
    var block=document.createElement('div'); block.className='question-block'; block.style.animationDelay=(i*.04)+'s';
    var safeAnswer=encodeURIComponent((q.answer||'').toString().toLowerCase().trim());
    var diffBadge=q.difficulty?'<span class="level-badge badge-'+q.difficulty.toLowerCase()+'" style="margin-left:8px;font-size:9px">'+q.difficulty+'</span>':'';
    block.innerHTML='<div class="question-num">Question '+(i+1)+' of '+questions.length+diffBadge+'</div><div class="question-text">'+escapeHtml(q.prompt)+'</div><input type="text" data-answer="'+safeAnswer+'" placeholder="Type your answer…" autocomplete="off"/>';
    container.appendChild(block);
  });
}

function submitPdfQuiz(){
  var inputs=document.querySelectorAll('#pdf-questions input[data-answer]'); if(inputs.length===0)return;
  var correct=0;
  inputs.forEach(function(inp){
    if(inp.disabled)return;
    var expected=decodeURIComponent(inp.dataset.answer).toLowerCase().trim();
    var given=inp.value.toLowerCase().trim();
    var isCorrect=given.length>0&&(given===expected||expected.includes(given)||given.includes(expected));
    var old=inp.parentNode.querySelector('.answer-hint'); if(old)old.remove();
    inp.classList.remove('ans-correct','ans-wrong'); inp.classList.add(isCorrect?'ans-correct':'ans-wrong'); inp.disabled=true;
    var hint=document.createElement('div'); hint.className='answer-hint '+(isCorrect?'correct':'wrong');
    hint.textContent=isCorrect?'✓ Correct!':'✕ Expected: '+decodeURIComponent(inp.dataset.answer);
    inp.parentNode.appendChild(hint); if(isCorrect)correct++;
  });
  var total=inputs.length; var pct=Math.round(correct/total*100); var passed=correct>=Math.ceil(total*.6);
  toast((passed?'✦':'◈')+' '+correct+' / '+total+' correct ('+pct+'%)',passed?'success':'info',5000);
}

// ── History ───────────────────────────────────────────────────────
async function loadPdfHistory(){
  var histEl=el('pdf-history'); if(!histEl)return;
  histEl.innerHTML='<div class="empty-state" style="padding:32px"><div class="empty-icon" style="font-size:24px">⟳</div><p>Loading…</p></div>';
  var r=await api('GET','/api/pdf/history');
  if(!r.ok||!r.data.summaries||r.data.summaries.length===0){
    histEl.innerHTML='<div class="empty-state" style="padding:32px"><div class="empty-icon">📄</div><p>No uploads yet — try uploading a PDF!</p></div>'; return;
  }
  histEl.innerHTML='';
  r.data.summaries.forEach(function(s,i){
    var item=document.createElement('div'); item.className='pdf-history-item'; item.style.animationDelay=(i*.05)+'s';
    var date=new Date(s.createdAt).toLocaleDateString(undefined,{year:'numeric',month:'short',day:'numeric'});
    var subjectIcon=SUBJECT_ICONS[s.detectedSubject]||'📄';
    var diffCls=DIFFICULTY_COLORS[s.detectedDifficulty]||'medium';
    var tags=
      '<span class="pdf-meta-pill subject" style="font-size:10px">'+subjectIcon+' '+(s.detectedSubject||'Other')+'</span>'+
      '<span class="pdf-meta-pill '+diffCls+'" style="font-size:10px">'+(s.detectedDifficulty||'')+'</span>'+
      (s.pageCount?'<span class="pdf-meta-pill" style="font-size:10px">'+s.pageCount+'p</span>':'');
    item.innerHTML=
      '<div class="pdf-history-left">'+
        '<div class="pdf-history-name">📄 '+escapeHtml(s.fileName)+'</div>'+
        '<div class="pdf-history-tags">'+tags+'</div>'+
        '<div class="pdf-history-date">'+date+'</div>'+
      '</div>'+
      '<span class="pdf-history-arrow">→</span>';
    item.addEventListener('click',function(){
      state.activePdfId=s.id;
      renderPdfResult(s,true);
      window.scrollTo({top:0,behavior:'smooth'});
      toast('Loaded: '+s.fileName,'info',2000);
    });
    histEl.appendChild(item);
  });
}

function resetUploadZone(){
  var inner=el('pdf-upload-inner'); var prog=el('pdf-progress');
  var fill=el('pdf-progress-fill'); var label=el('pdf-progress-label');
  if(inner) inner.style.opacity='1';
  if(prog)  prog.classList.add('hidden');
  if(fill)  fill.style.width='0%';
  if(label) label.textContent='Extracting text…';
}

// ══════════════════════════════════════════════ INIT ══════════════
(async function(){
  var r=await api('GET','/api/auth/me');
  if(r.ok&&r.data.username){state.username=r.data.username;await loadProgressThenDashboard();}
  else showView('view-login');
}());
