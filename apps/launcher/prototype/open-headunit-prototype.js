(() => {
  const enabledKey = 'blobora.launcher.openHeadunitEnabled';
  const setting = document.getElementById('settings-headunit-toggle');
  const mirror = document.querySelector('[data-headunit-mirror]');
  const back = mirror?.querySelector('[data-headunit-back]');
  const enabled = () => {
    try { return localStorage.getItem(enabledKey) === 'true'; }
    catch { return false; }
  };

  window.BloboraHeadunit = { enabled };
  setting.checked = enabled();
  if (setting.checked) window.dispatchEvent(new Event('blobora:headunit-enabled'));
  setting.addEventListener('change', () => {
    try { localStorage.setItem(enabledKey, String(setting.checked)); }
    catch { /* La fonction reste disponible pendant la session si le stockage est bloqué. */ }
    window.dispatchEvent(new Event('blobora:headunit-enabled'));
  });

  let previousFocus = null;
  const closeMirror = () => {
    if (mirror.hidden) return;
    mirror.hidden = true;
    document.body.classList.remove('headunit-mirror-open');
    previousFocus?.focus?.();
    previousFocus = null;
  };
  window.addEventListener('blobora:open-headunit-mirror', () => {
    if (!enabled()) return;
    previousFocus = document.activeElement;
    mirror.hidden = false;
    document.body.classList.add('headunit-mirror-open');
    back.focus();
  });
  back.addEventListener('click', closeMirror);
  mirror.addEventListener('click', event => {
    if (event.target === mirror) closeMirror();
  });
  document.addEventListener('keydown', event => {
    if (event.key === 'Escape' && !mirror.hidden) {
      event.preventDefault();
      closeMirror();
    }
  });
})();
