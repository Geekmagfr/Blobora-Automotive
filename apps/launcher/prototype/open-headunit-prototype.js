(() => {
  const enabledKey = 'blobora.launcher.openHeadunitEnabled';
  const setting = document.getElementById('settings-headunit-toggle');
  const mirror = document.querySelector('[data-headunit-mirror]');
  const back = mirror?.querySelector('[data-headunit-back]');
  const mirrorToolsToggle = mirror?.querySelector('[data-mirror-tools-toggle]');
  const mirrorToolsMenu = mirror?.querySelector('[data-mirror-tools-menu]');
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
  mirrorToolsToggle?.addEventListener('click', () => {
    const opening = mirrorToolsMenu.hidden;
    mirrorToolsMenu.hidden = !opening;
    mirrorToolsToggle.setAttribute('aria-expanded', String(opening));
  });
  mirrorToolsMenu?.querySelectorAll('[data-open]').forEach(item => item.addEventListener('click', () => {
    mirrorToolsMenu.hidden = true;
    mirrorToolsToggle?.setAttribute('aria-expanded', 'false');
  }));
  mirror.addEventListener('click', event => {
    if (event.target === mirror) closeMirror();
    if (!event.target.closest('.blobora-mirror-tools')) {
      mirrorToolsMenu.hidden = true;
      mirrorToolsToggle?.setAttribute('aria-expanded', 'false');
    }
  });
  document.addEventListener('keydown', event => {
    if (event.key === 'Escape' && !mirror.hidden) {
      if (document.querySelector('.drawer:not([hidden])')) return;
      if (!mirrorToolsMenu.hidden) {
        mirrorToolsMenu.hidden = true;
        mirrorToolsToggle?.setAttribute('aria-expanded', 'false');
        return;
      }
      event.preventDefault();
      closeMirror();
    }
  });
})();
