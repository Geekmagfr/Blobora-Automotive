#!/usr/bin/env python3
"""Project Hub: local preview, public build and audience-boundary validation."""
from __future__ import annotations
import argparse
import importlib.util
import re
import socket
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import webbrowser
from pathlib import Path

LINK_RE = re.compile(r"!?(?:\[[^\]]*\])\(([^)]+)\)")
EXTERNAL = ("http://", "https://", "mailto:", "tel:", "data:")

def validate_hub(root: Path) -> list[str]:
    errors = []
    for audience in ("public", "internal"):
        base = (root / "hub" / audience).resolve()
        if not base.is_dir():
            errors.append(f"Dossier absent : hub/{audience}/")
            continue
        for source in sorted(base.rglob("*.md")):
            try:
                content = source.read_text(encoding="utf-8")
            except (OSError, UnicodeDecodeError) as exc:
                errors.append(f"{source.relative_to(root)} : lecture impossible ({exc})")
                continue
            for match in LINK_RE.finditer(content):
                raw = match.group(1).strip().split()[0].strip("<>")
                target = urllib.parse.unquote(raw.split("#", 1)[0].split("?", 1)[0])
                if not target or target.startswith(EXTERNAL) or target.startswith("#"):
                    continue
                candidate = (source.parent / target).resolve()
                try:
                    candidate.relative_to(base)
                except ValueError:
                    errors.append(f"{source.relative_to(root)} : lien sortant de l'espace {audience} ({raw})")
                    continue
                if not candidate.exists():
                    errors.append(f"{source.relative_to(root)} : cible introuvable ({raw})")
    return errors

def _available() -> bool:
    return importlib.util.find_spec("mkdocs") is not None

def build_public(root: Path) -> int:
    if not _available():
        print("MkDocs absent : python3 -m pip install -r requirements-hub.txt", file=sys.stderr)
        return 2
    return subprocess.run([sys.executable, "-m", "mkdocs", "build", "--strict", "--clean",
        "--config-file", str(root / "mkdocs.public.yml")], cwd=root, check=False).returncode

def _port() -> int:
    with socket.socket() as sock:
        sock.bind(("127.0.0.1", 0))
        return sock.getsockname()[1]

def run_hub(root: Path) -> int:
    if not _available():
        print("MkDocs absent : python3 -m pip install -r requirements-hub.txt", file=sys.stderr)
        return 2
    errors = validate_hub(root)
    if errors:
        print("\n".join(f"ERREUR: {e}" for e in errors), file=sys.stderr)
        return 1
    port = _port()
    address = f"http://127.0.0.1:{port}/"
    local = root / ".local"
    local.mkdir(exist_ok=True)
    with (local / "hub-server.log").open("w", encoding="utf-8") as log:
        proc = subprocess.Popen([sys.executable, "-m", "mkdocs", "serve", "--strict",
            "--config-file", str(root / "mkdocs.yml"), "--dev-addr", f"127.0.0.1:{port}"],
            cwd=root, stdout=log, stderr=subprocess.STDOUT)
        try:
            ready = False
            for _ in range(100):
                if proc.poll() is not None:
                    break
                try:
                    with urllib.request.urlopen(address, timeout=0.4) as response:
                        ready = response.status == 200
                    if ready:
                        break
                except (urllib.error.URLError, TimeoutError, OSError):
                    time.sleep(0.1)
            if not ready:
                print("Démarrage impossible. Consulter .local/hub-server.log.", file=sys.stderr)
                return 1
            print("\nBLOBORA PROJECT HUB")
            print(f"Documentation disponible : {address}")
            while proc.poll() is None:
                print("\n1. Ouvrir dans le navigateur\n2. Quitter")
                try:
                    choice = input("Votre choix : ").strip()
                except (EOFError, KeyboardInterrupt):
                    print()
                    break
                if choice == "1":
                    if not webbrowser.open(address):
                        print(f"Ouverture impossible. Copier : {address}")
                elif choice == "2":
                    break
                else:
                    print("Choix non reconnu.")
            return 0
        finally:
            if proc.poll() is None:
                proc.terminate()
                try:
                    proc.wait(timeout=5)
                except subprocess.TimeoutExpired:
                    proc.kill()
                    proc.wait(timeout=5)

def main(argv=None) -> int:
    parser = argparse.ArgumentParser(description="Outils du Project Hub.")
    parser.add_argument("action", choices=("serve", "validate", "build-public"), nargs="?", default="serve")
    action = parser.parse_args(argv).action
    root = Path(__file__).resolve().parents[1]
    if action == "validate":
        errors = validate_hub(root)
        print("\n".join(f"ERREUR: {e}" for e in errors) if errors else "Project Hub : validation OK")
        return 1 if errors else 0
    return build_public(root) if action == "build-public" else run_hub(root)

if __name__ == "__main__":
    raise SystemExit(main())
