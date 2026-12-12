const CACHE_NAME = "blobora-companion-shell-v2";
const SHELL_FILES = [
  "./",
  "./index.html",
  "./companion.css",
  "./companion.js",
  "./manifest.webmanifest",
  "./assets/companion-icon.svg",
  "./assets/companion-icon-192.png",
  "./assets/companion-icon-512.png",
  "./assets/apple-touch-icon.png",
];
const SHELL_URLS = new Set(SHELL_FILES.map((path) => new URL(path, self.registration.scope).href));

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME)
      .then((cache) => cache.addAll([...SHELL_URLS]))
      .then(() => self.skipWaiting()),
  );
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches.keys().then((keys) => Promise.all(
      keys.filter((key) => key.startsWith("blobora-companion-shell-") && key !== CACHE_NAME)
        .map((key) => caches.delete(key)),
    )).then(() => self.clients.claim()),
  );
});

self.addEventListener("fetch", (event) => {
  const request = event.request;
  if (request.method !== "GET" || !SHELL_URLS.has(request.url)) return;

  event.respondWith(
    caches.match(request).then((cached) => cached || fetch(request)),
  );
});
