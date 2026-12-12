(() => {
  const views = new Set(["accueil", "vehicule", "reglages", "erreur"]);
  const sections = [...document.querySelectorAll("[data-view]")];
  const links = [...document.querySelectorAll("[data-view-link]")];
  const main = document.querySelector("main");
  const globalError = document.querySelector(".global-error");
  const installDialog = document.querySelector("#install-dialog");
  const installDialogTitle = document.querySelector("#install-dialog-title");
  const installStatus = document.querySelector("#install-status");
  const installHelp = document.querySelector("#install-instructions");
  const installHelpPrimary = document.querySelector("#install-help-primary");
  const promptStateKey = "blobora.companion.install-prompt.v1";
  const remindAfterMs = 7 * 24 * 60 * 60 * 1000;
  let deferredInstallPrompt = null;
  let sessionPromptState = null;
  let installOptionsOpened = false;

  function renderRoute() {
    const requested = window.location.hash.slice(1) || "accueil";
    if (requested === "contenu") return;
    const active = views.has(requested) ? requested : "erreur";
    for (const section of sections) section.hidden = section.dataset.view !== active;
    for (const link of links) {
      if (link.dataset.viewLink === active) link.setAttribute("aria-current", "page");
      else link.removeAttribute("aria-current");
    }
    if (active === "erreur") document.querySelector("#error-title")?.focus();
  }

  function showApplicationError() {
    if (!globalError) return;
    globalError.textContent = "Une erreur est survenue dans l’application. Rechargez la page pour réessayer.";
    globalError.hidden = false;
  }

  function isInstalled() {
    return window.matchMedia("(display-mode: standalone)").matches || navigator.standalone === true;
  }

  function readPromptState() {
    try {
      const saved = window.localStorage.getItem(promptStateKey);
      return saved ? JSON.parse(saved) : sessionPromptState;
    } catch {
      return sessionPromptState;
    }
  }

  function writePromptState(state) {
    sessionPromptState = state;
    try {
      window.localStorage.setItem(promptStateKey, JSON.stringify(state));
    } catch {
      // The install flow remains usable for this visit when storage is disabled.
    }
  }

  function shouldInvite() {
    if (isInstalled()) return false;
    const state = readPromptState();
    if (!state || state.status === "later") return !state || Date.now() >= state.remindAt;
    return false;
  }

  function updateInstallStatus() {
    if (!installStatus) return;
    installStatus.textContent = isInstalled()
      ? "Blobora Companion est installé sur cet appareil."
      : "L’installation est facultative. Le Companion reste disponible dans le navigateur.";
  }

  function showInstallPanel(panelName) {
    if (installDialogTitle) {
      installDialogTitle.textContent = panelName === "help"
        ? "Ajouter à l’écran d’accueil"
        : "Installer le Companion ?";
    }
    for (const panel of document.querySelectorAll("[data-install-panel]")) {
      panel.hidden = panel.dataset.installPanel !== panelName;
    }
    if (panelName === "help") {
      const helpButton = installHelpPrimary;
      if (helpButton) {
        helpButton.hidden = !deferredInstallPrompt;
        helpButton.textContent = "Afficher l’invite d’installation";
      }
      if (installHelp) installHelp.textContent = platformInstructions();
    }
    if (!installDialog?.open) installDialog?.showModal();
    const focusTarget = panelName === "help"
      ? document.querySelector("#install-help-primary:not([hidden]), #install-help-close")
      : document.querySelector("#install-primary");
    focusTarget?.focus();
  }

  function platformInstructions() {
    const agent = navigator.userAgent;
    const isAppleMobile = /iPhone|iPad|iPod/.test(agent)
      || (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);
    if (isAppleMobile) {
      return "Dans Safari sur iPhone ou iPad, touchez Partager, choisissez « Sur l’écran d’accueil », puis Ajouter. Le Companion reste accessible dans Safari si vous ne l’installez pas.";
    }
    if (/Android/i.test(agent)) {
      return "Sur Android, dans le menu du navigateur (⋮), choisissez « Installer l’application » ou « Ajouter à l’écran d’accueil ». Le libellé dépend du navigateur et de l’appareil.";
    }
    return "Dans le menu de votre navigateur, cherchez « Installer Blobora Companion » ou « Ajouter à l’écran d’accueil ». Les options varient selon le navigateur. Vous pouvez aussi continuer à utiliser cette page.";
  }

  function openInstallDialog(panelName) {
    if (!installDialog || typeof installDialog.showModal !== "function") {
      if (installStatus) installStatus.textContent = platformInstructions();
      return;
    }
    showInstallPanel(panelName);
  }

  function remindLater() {
    writePromptState({status: "later", remindAt: Date.now() + remindAfterMs});
    installDialog?.close();
  }

  async function requestInstallation() {
    if (!deferredInstallPrompt) {
      showInstallPanel("help");
      return;
    }
    const prompt = deferredInstallPrompt;
    deferredInstallPrompt = null;
    try {
      await prompt.prompt();
      const choice = await prompt.userChoice;
      if (choice?.outcome === "accepted") {
        writePromptState({status: "accepted"});
        if (installStatus) installStatus.textContent = "Installation acceptée. Vous pourrez ouvrir Blobora Companion depuis l’écran d’accueil.";
        installDialog?.close();
      } else {
        writePromptState({status: "dismissed"});
        installDialog?.close();
      }
    } catch {
      showInstallPanel("help");
    }
  }

  document.querySelector("#open-install")?.addEventListener("click", () => {
    installOptionsOpened = true;
    openInstallDialog("help");
  });
  document.querySelector("#install-primary")?.addEventListener("click", requestInstallation);
  installHelpPrimary?.addEventListener("click", requestInstallation);
  document.querySelector("#install-later")?.addEventListener("click", remindLater);
  document.querySelector("#close-install-dialog")?.addEventListener("click", remindLater);
  document.querySelector("#install-help-close")?.addEventListener("click", () => installDialog?.close());
  document.querySelector("#install-dialog")?.addEventListener("cancel", remindLater);

  window.addEventListener("beforeinstallprompt", (event) => {
    event.preventDefault();
    deferredInstallPrompt = event;
  });
  window.addEventListener("appinstalled", () => {
    writePromptState({status: "installed"});
    updateInstallStatus();
    installDialog?.close();
  });
  window.matchMedia("(display-mode: standalone)").addEventListener?.("change", updateInstallStatus);

  window.addEventListener("hashchange", renderRoute);
  window.addEventListener("error", showApplicationError);
  window.addEventListener("unhandledrejection", showApplicationError);
  renderRoute();
  updateInstallStatus();
  if (!isInstalled() && "serviceWorker" in navigator && window.isSecureContext) {
    navigator.serviceWorker.register("./service-worker.js", {scope: "./"})
      .catch(() => {
        if (installStatus) installStatus.textContent = "L’installation n’est pas disponible dans ce contexte. Vous pouvez continuer dans le navigateur.";
      });
  }
  window.setTimeout(() => {
    if (!installOptionsOpened && shouldInvite()) openInstallDialog("invite");
  }, 800);

  if (!main) showApplicationError();
})();
