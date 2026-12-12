(() => {
  const views = new Set(["accueil", "vehicule", "reglages", "erreur"]);
  const sections = [...document.querySelectorAll("[data-view]")];
  const links = [...document.querySelectorAll("[data-view-link]")];
  const main = document.querySelector("main");
  const globalError = document.querySelector(".global-error");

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

  window.addEventListener("hashchange", renderRoute);
  window.addEventListener("error", showApplicationError);
  window.addEventListener("unhandledrejection", showApplicationError);
  renderRoute();

  if (!main) showApplicationError();
})();
