#!/usr/bin/env python3
"""Serve the Launcher browser prototype, local Pioneer clips, and host clock."""

from __future__ import annotations

import argparse
import json
import mimetypes
from datetime import datetime
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parents[3]
PROTOTYPE = ROOT / "apps/launcher/prototype"
CLIPS = ROOT / "apps/launcher/oel-clips"
JOURS = ("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
TYPES_AUTORISES = {".html", ".css", ".js", ".json", ".lkd"}


class Handler(BaseHTTPRequestHandler):
    def do_GET(self) -> None:
        path = unquote(urlsplit(self.path).path)
        if path == "/api/clock":
            maintenant = datetime.now().astimezone()
            heure = maintenant.hour
            moment = "nuit" if heure >= 20 or heure < 6 else "jour"
            ecoule_dans_la_minute = maintenant.second * 1000 + maintenant.microsecond // 1000
            attente_ms = max(1000, 60_000 - ecoule_dans_la_minute)
            payload = json.dumps(
                {
                    "time": maintenant.strftime("%H:%M"),
                    "date": f"{JOURS[maintenant.weekday()]} · mode {moment}",
                    "nextRefreshMs": attente_ms,
                },
                ensure_ascii=False,
            ).encode("utf-8")
            self._send(payload, "application/json; charset=utf-8")
            return

        if path in ("/", "/apps/launcher/prototype", "/apps/launcher/prototype/"):
            cible = PROTOTYPE / "index.html"
        else:
            cible = (ROOT / path.lstrip("/")).resolve()
        if not cible.is_relative_to(ROOT) or not cible.is_file() or cible.suffix.lower() not in TYPES_AUTORISES:
            self.send_error(404)
            return
        prototype_fichier = cible.is_relative_to(PROTOTYPE)
        clip_fichier = cible.is_relative_to(CLIPS)
        if not prototype_fichier and not (clip_fichier and cible.suffix.lower() == ".lkd"):
            self.send_error(404)
            return

        content_type = mimetypes.guess_type(cible.name)[0] or "application/octet-stream"
        if cible.suffix.lower() == ".lkd":
            content_type = "application/octet-stream"
        self._send(cible.read_bytes(), f"{content_type}; charset=utf-8" if content_type.startswith(("text/", "application/javascript")) else content_type)

    def _send(self, payload: bytes, content_type: str) -> None:
        self.send_response(200)
        self.send_header("Content-Type", content_type)
        self.send_header("Cache-Control", "no-store, max-age=0")
        self.send_header("Content-Length", str(len(payload)))
        self.end_headers()
        self.wfile.write(payload)

    def log_message(self, format: str, *args: object) -> None:
        print(f"{self.address_string()} - {format % args}")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--host", default="127.0.0.1", help="interface réseau (défaut : localhost)")
    parser.add_argument("--port", type=int, default=8765, help="port HTTP (défaut : 8765)")
    arguments = parser.parse_args()

    serveur = ThreadingHTTPServer((arguments.host, arguments.port), Handler)
    print(f"Maquette Launcher : http://{arguments.host}:{arguments.port}/apps/launcher/prototype/ (Ctrl+C pour arrêter)")
    try:
        serveur.serve_forever()
    except KeyboardInterrupt:
        print("\nArrêt du serveur.")
    finally:
        serveur.server_close()


if __name__ == "__main__":
    main()
