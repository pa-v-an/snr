// Layout (menu, footer), 3D effects and small interactive features shared by every page.
(() => {
  const $ = s => document.querySelector(s);
  const WA = 'https://wa.me/917286822125?text=';
  const MAP = 'https://www.google.com/maps/search/?api=1&amp;query=SNR+Dental+Arihant+Complex+Kachiguda+Hyderabad';
  const NAV = [['index', 'Home'], ['services', 'Services'], ['about', 'About'], ['gallery', 'Gallery'], ['faq', 'FAQ'], ['contact', 'Contact']];
  const cur = (location.pathname.split('/').pop() || 'index.html').replace('.html', '') || 'index';
  window.GAL = [['clinic', 'exterior', 'Clinic entrance'], ['clinic', 'clinic1', 'Treatment area'], ['clinic', 'clinic2', 'Waiting lounge'], ['clinic', 'clinic3', 'Treatment chairs'], ['clinic', 'team', 'Doctor receiving a training certificate'],
    ['camp', 'camp1', 'Free dental camp'], ['camp', 'camp2', 'Certificate of appreciation'], ['camp', 'camp3', 'Child dental check-up'], ['camp', 'camp4', 'Doctor at a free camp'], ['camp', 'camp5', 'Children at a dental camp'], ['camp', 'camp6', 'Camp volunteers']];

  document.body.insertAdjacentHTML('afterbegin', `<div id="bar"></div><nav><a class="brand" href="index.html"><img src="img/logo.webp" alt="SNR Dental Laser &amp; Implant Centre"></a>
<div class="links" id="links">${NAV.map(([p, l]) => `<a href="${p}.html" class="${p === cur ? 'act' : ''}">${l}</a>`).join('')}<a class="btn sm" href="book.html">Book now</a></div>
<div class="navr"><button class="icon-btn" data-act="theme" aria-label="Switch between light and dark mode"><span class="sun">☀️</span><span class="moon">🌙</span></button><div id="auth"></div><button class="icon-btn burger" id="burger" aria-label="Menu">☰</button></div></nav>`);
  document.body.insertAdjacentHTML('beforeend', `<footer><div class="fgrid"><div><img class="flogo" src="img/logo.webp" alt="SNR Dental Laser &amp; Implant Centre"><p>Ground Floor, Arihant Complex, 3-2-836<br>Near Kachiguda Station Road, near SVS Institute of Neurosurgery<br>Rahamath Bagh, Chappal Bazar, Kachiguda<br>Hyderabad, Telangana 500027</p><p class="soon">New branch coming soon at Lakdikapul, Hyderabad</p></div>
<div><h4>Contact</h4><a href="tel:+917286822125">072868 22125</a><a target="_blank" rel="noopener" href="${WA}">WhatsApp</a><a target="_blank" rel="noopener" href="https://www.instagram.com/snrdental/">Instagram @snrdental</a></div>
<div><h4>Patients</h4><a href="book.html">Book appointment</a><a href="services.html">Treatments</a><a target="_blank" rel="noopener" href="${MAP}">Directions</a><button class="linkbtn" data-act="login">Staff sign-in</button></div></div>
<p class="fine">© 2026 SNR Dental. The information on this website is general. Your dentist will advise you after an examination.</p><p class="fine">Tech support: Yash Raj</p></footer>
<a class="wa" target="_blank" rel="noopener" href="${WA}Hello%20Dr.%20Nikhil%2C%20I%20would%20like%20to%20ask%20about%20a%20dental%20treatment." aria-label="Chat with the doctor on WhatsApp">💬 <span>Chat with the doctor</span></a>
<dialog id="fd"><h3 id="fdt"></h3><form id="ff"></form><button class="btn ghost sm" data-act="close">Cancel</button></dialog><dialog id="lb" data-act="zoomclose"><img id="lbi" alt=""></dialog><div id="toast" role="status"></div>`);

  $('#burger').addEventListener('click', () => $('#links').classList.toggle('open'));
  addEventListener('scroll', () => { $('#bar').style.width = (scrollY / Math.max(1, document.body.scrollHeight - innerHeight) * 100) + '%'; }, { passive: true });
  document.querySelectorAll('.feat>div,.stats>div').forEach(e => e.dataset.tilt = '');

  // 3D hero: a stack of logo layers makes a thick rotating tooth, and layers move with the mouse
  const tooth = $('#tooth');
  if (tooth) for (let i = 0; i < 14; i++) { const im = new Image(); im.src = 'img/emblem.png'; im.alt = ''; im.style.transform = `translateZ(${(i - 7) * 3}px)`; if (i < 13) im.style.filter = `brightness(${.45 + i * .02})`; tooth.appendChild(im); }
  const sc = $('.scene');
  if (sc) sc.addEventListener('pointermove', e => { const r = sc.getBoundingClientRect(); sc.style.setProperty('--mx', ((e.clientX - r.left) / r.width - .5).toFixed(3)); sc.style.setProperty('--my', ((e.clientY - r.top) / r.height - .5).toFixed(3)); });

  // 3D tilt on cards that have data-tilt
  document.addEventListener('pointermove', e => {
    const el = e.target.closest && e.target.closest('[data-tilt]'); if (!el || e.pointerType === 'touch') return;
    const r = el.getBoundingClientRect(), x = (e.clientX - r.left) / r.width - .5, y = (e.clientY - r.top) / r.height - .5;
    el.style.transform = `perspective(800px) rotateX(${-y * 10}deg) rotateY(${x * 12}deg) translateZ(6px)`;
  });
  document.addEventListener('pointerleave', e => { if (e.target.matches && e.target.matches('[data-tilt]')) e.target.style.transform = ''; }, true);
  document.addEventListener('click', e => { const f = e.target.closest('.flip'); if (f && !e.target.closest('a')) f.classList.toggle('on'); });

  // Animated counters
  const co = new IntersectionObserver(l => l.forEach(x => {
    if (!x.isIntersecting) return; co.unobserve(x.target); const el = x.target, to = +el.dataset.count, t0 = performance.now();
    (function step(t) { const p = Math.min(1, (t - t0) / 1400); el.textContent = Math.round(to * (1 - Math.pow(1 - p, 3))) + (el.dataset.suffix || ''); if (p < 1) requestAnimationFrame(step); })(t0);
  }));
  document.querySelectorAll('[data-count]').forEach(e => co.observe(e));

  // 3D photo carousel (drag to spin, tap to enlarge)
  const ring = $('#ring3d');
  if (ring) {
    const pics = ['exterior', 'clinic1', 'camp3', 'clinic2', 'camp1', 'clinic3', 'camp5', 'team'];
    ring.innerHTML = pics.map((f, i) => { const a = GAL.find(g => g[1] === f)[2]; return `<button style="--i:${i}" data-act="zoom" data-src="img/${f}.webp" data-alt="${a}"><img src="img/${f}.webp" alt="${a}" loading="lazy"></button>`; }).join('');
    let a = 0, drag = false, lx = 0, moved = 0; const v = matchMedia('(prefers-reduced-motion:reduce)').matches ? 0 : .15, box = ring.parentElement;
    box.addEventListener('pointerdown', e => { drag = true; lx = e.clientX; moved = 0; });
    addEventListener('pointermove', e => { if (!drag) return; const d = e.clientX - lx; a += d * .4; moved += Math.abs(d); lx = e.clientX; });
    addEventListener('pointerup', () => drag = false);
    box.addEventListener('click', e => { if (moved > 6) e.stopPropagation(); }, true);
    (function loop() { if (!drag) a += v; ring.style.setProperty('--a', a + 'deg'); requestAnimationFrame(loop); })();
  }

  // Before / after slider
  document.addEventListener('input', e => { if (e.target.matches('.cmp input')) e.target.parentElement.style.setProperty('--p', e.target.value + '%'); });

  // Treatment finder (a guide only)
  const FIND = { pain: ['Root Canal', 'Tooth pain or sensitivity should be examined soon. Depending on the cause, a root canal may be advised.'], gap: ['Implants', 'A missing or broken tooth can often be replaced with a dental implant. The doctor will check if it suits you.'],
    crooked: ['Braces & Aligners', 'Braces or clear aligners can straighten crooked teeth and close gaps.'], stain: ['Whitening', 'Professional whitening can brighten stained or dull teeth.'],
    kid: ['Kids Dentistry', 'Gentle check-ups for children. We also run free dental camps for school children.'], clean: ['Teeth Cleaning', 'Regular scaling and polishing keeps your gums and teeth healthy.'] };
  const fs = $('#fsel');
  if (fs) fs.addEventListener('change', () => { const f = FIND[fs.value]; if (!f) { $('#fres').innerHTML = ''; return; }
    $('#fres').innerHTML = `<p><b>Suggested: ${f[0]}</b></p><p>${f[1]}</p><p class="note">This is only a guide. Your dentist will advise you after an examination.</p><div class="cta"><a class="btn" href="book.html?service=${encodeURIComponent(f[0])}">Book ${f[0]}</a><a class="btn ghost" target="_blank" rel="noopener" href="${WA}${encodeURIComponent('Hello, I need help with: ' + fs.options[fs.selectedIndex].text)}">Ask on WhatsApp</a></div>`; });
})();
