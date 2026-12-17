#!/usr/bin/env python3
"""LCH-37: local browser preview of the Android Origin HTML, never an APK."""
from __future__ import annotations

import argparse
import hashlib
import html
import re
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import parse_qs, urlsplit

UI = Path(__file__).resolve().parents[1] / "apps/launcher/ui"
MARKER = re.compile(r"\{\{([a-z_]+)\}\}")
FIXTURE = {
    "app_rows": "3", "system_time": "12:00", "date_label": "Date fictive",
    "vehicle_summary": "Véhicule inconnu · aucune source connectée",
    "gear_advice_status": "Indisponible", "gear_advice_detail": "Aucune source connectée",
    "android_settings_url": "#home", "launcher_settings_url": "#home",
    "diagnostic_url": "#home",
}
FRAME_CSP = "default-src 'none'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; form-action 'none'; base-uri 'none'; frame-ancestors 'self'; sandbox"
SHELL_CSP = "default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; connect-src 'self'; frame-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'none'"

SHELL = """<!doctype html>
<html lang="fr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Blobora Origin — aperçu Android</title>
<style>
*{box-sizing:border-box}body{margin:0;padding:16px;background:#1a222e;color:#eef6ff;font:15px system-ui}
header{display:flex;flex-wrap:wrap;gap:14px;align-items:center;margin-bottom:12px}
h1{font-size:18px;margin:0}label{display:flex;align-items:center;gap:6px}select,button{font:inherit;padding:5px 8px}
p{margin:0 0 12px;color:#c5d0dc}iframe{display:block;border:0;background:#142437;max-width:none}
</style></head>
<body><header><h1>Origin · aperçu Android</h1>
<label>Format <select id="size"><option value="800x480">800 × 480</option><option value="1280x720">1280 × 720</option></select></label>
<label>Apparence <select id="appearance"><option value="dark">Sombre</option><option value="light">Claire</option></select></label>
<button id="reload" type="button">Actualiser</button>
<output id="status" aria-live="polite">Connexion…</output></header>
<p>HTML/CSS de l’APK, données fictives ou inconnues. Actions natives non disponibles. Le rendu WebView réel et le fallback API 28 restent à qualifier sur émulateur.</p>
<iframe id="preview" title="Aperçu Origin" sandbox width="800" height="480" src="/frame?appearance=dark"></iframe>
<script>
const frame=document.getElementById("preview"), size=document.getElementById("size"),
appearance=document.getElementById("appearance"), status=document.getElementById("status");
let revision=null, pending=false;
function refresh(){
  const [width,height]=size.value.split("x");
  frame.width=width; frame.height=height;
  frame.src="/frame?appearance="+appearance.value;
}
size.addEventListener("change",()=>{const [w,h]=size.value.split("x");frame.width=w;frame.height=h;});
appearance.addEventListener("change",refresh);
document.getElementById("reload").addEventListener("click",refresh);
async function poll(){
  if(pending)return;
  pending=true;
  try{
    const response=await fetch("/revision",{cache:"no-store"});
    if(!response.ok)throw Error();
    const next=await response.text();
    if(revision!==next){refresh();revision=next;status.textContent="Aperçu à jour"; }
  }catch{status.textContent="Serveur indisponible";}
  finally{pending=false;}
}
poll();setInterval(poll,750);
</script></body></html>"""


def render(template: str, appearance: str) -> str:
    if appearance not in {"dark", "light"}:
        raise ValueError("Apparence inconnue")
    values = {**FIXTURE, "theme": "theme-light" if appearance == "light" else ""}
    unknown = set(MARKER.findall(template)) - values.keys()
    if unknown:
        raise ValueError("Marqueurs non couverts : " + ", ".join(sorted(unknown)))
    page = MARKER.sub(lambda m: html.escape(values[m[1]], quote=True), template)
    # Only the preview may neutralize native actions. Never change the packaged source.
    page = page.replace('href="blobora://open/home"', 'href="#home"')
    return re.sub(r'href="blobora://[^"]+"', 'href="#home"', page)


def revision(ui: Path) -> str:
    digest = hashlib.sha256()
    for name in ("index.html", "ui.css"):
        file = ui / name
        if name == "index.html" or file.is_file():
            digest.update(name.encode())
            digest.update(file.read_bytes())
    return digest.hexdigest()


class PreviewHandler(BaseHTTPRequestHandler):
    def do_GET(self) -> None:
        # Bind to loopback and reject hostile Host headers (including DNS rebinding).
        if self.headers.get("Host") != f"127.0.0.1:{self.server.server_port}":
            self.send_error(403)
            return
        url = urlsplit(self.path)
        try:
            if url.path == "/" and not url.query:
                self.send_body(SHELL, "text/html", SHELL_CSP)
            elif url.path == "/revision" and not url.query:
                self.send_body(revision(self.server.ui), "text/plain", "default-src 'none'")
            elif url.path == "/frame":
                query = parse_qs(url.query, strict_parsing=True)
                if set(query) != {"appearance"} or len(query["appearance"]) != 1:
                    raise ValueError("Paramètre appearance requis")
                self.send_body(render((self.server.ui / "index.html").read_text(encoding="utf-8"),
                                      query["appearance"][0]), "text/html", FRAME_CSP)
            elif url.path == "/ui.css" and not url.query:
                self.send_body((self.server.ui / "ui.css").read_text(encoding="utf-8"),
                               "text/css", "default-src 'none'")
            else:
                self.send_error(404)
        except ValueError as exc:
            self.send_error(400, str(exc))
        except OSError:
            self.send_error(404, "Ressource indisponible")

    def send_body(self, body: str, media_type: str, csp: str) -> None:
        data = body.encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", media_type + "; charset=utf-8")
        self.send_header("Content-Length", str(len(data)))
        self.send_header("Cache-Control", "no-store")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.send_header("Content-Security-Policy", csp)
        self.end_headers()
        self.wfile.write(data)

    def log_message(self, fmt: str, *args: object) -> None:
        # Polling is intentionally quiet; don't fill MCO logs every 750 ms.
        if self.path != "/revision":
            super().log_message(fmt, *args)


def create_server(ui: Path = UI, port: int = 8766) -> ThreadingHTTPServer:
    server = ThreadingHTTPServer(("127.0.0.1", port), PreviewHandler)
    server.ui = ui
    return server


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--port", type=int, default=8766)
    args = parser.parse_args()
    # Fail before listening if the template contract has changed.
    for appearance in ("dark", "light"):
        render((UI / "index.html").read_text(encoding="utf-8"), appearance)
    with create_server(port=args.port) as server:
        print(f"Origin — http://127.0.0.1:{server.server_port}/ (Ctrl+C pour arrêter)", flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass


if __name__ == "__main__":
    main()
