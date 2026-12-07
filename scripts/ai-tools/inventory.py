#!/usr/bin/env python3
"""Inventorie le dépôt sans lire le contenu des fichiers ni accéder au réseau."""

from __future__ import annotations

import argparse
import json
import os
import sys
from collections import Counter
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

TOOL_VERSION = "0.1.0"
EXCLUDED_DIRS = {
    ".git", ".local", ".venv", "venv", "__pycache__", "node_modules",
    ".gradle", "build", "dist", "coverage", ".idea", ".pytest_cache",
}
IMPORTANT_FILES = [
    "README.md", "AI_WORKFLOW.md", "CLAUDE.md", "AGENTS.md",
    "CAHIER_DES_CHARGES.md", "CURRENT_SPRINT.md", "ROADMAP.md",
    "ACCEPTANCE_TESTS.md", "CHANGELOG.md",
]


def repository_root() -> Path:
    return Path(__file__).resolve().parents[2]


def classify(path: Path) -> str:
    suffix = path.suffix.lower()
    parts = path.parts
    if suffix in {".md", ".rst", ".txt"}:
        return "documentation"
    if suffix in {".json", ".yaml", ".yml", ".toml", ".xml"}:
        return "configuration-data"
    if suffix in {".png", ".jpg", ".jpeg", ".webp", ".svg", ".gif", ".stl", ".step", ".stp"}:
        return "assets"
    if suffix in {".py", ".js", ".ts", ".tsx", ".jsx", ".java", ".kt", ".kts", ".html", ".css", ".sh"}:
        return "source"
    if "contracts" in parts:
        return "contracts"
    return "other"


def scan(root: Path) -> dict[str, Any]:
    root = root.resolve()
    files: list[dict[str, Any]] = []
    directories: set[str] = set()

    for current, dirnames, filenames in os.walk(root, followlinks=False):
        current_path = Path(current)
        dirnames[:] = sorted(
            name for name in dirnames
            if name not in EXCLUDED_DIRS
            and not (current_path / name).is_symlink()
        )
        for name in dirnames:
            rel_dir = (current_path / name).relative_to(root).as_posix()
            directories.add(rel_dir)
        for name in sorted(filenames):
            path = current_path / name
            if path.is_symlink() or not path.is_file():
                continue
            relative = path.relative_to(root).as_posix()
            try:
                size = path.stat().st_size
            except OSError:
                continue
            files.append({
                "path": relative,
                "size_bytes": size,
                "extension": path.suffix.lower() or "[sans extension]",
                "category": classify(Path(relative)),
            })

    files.sort(key=lambda item: item["path"].casefold())
    counts = Counter(item["category"] for item in files)
    suffixes = Counter(item["extension"] for item in files)
    return {
        "tool": "blobora-automotive-inventory",
        "tool_version": TOOL_VERSION,
        "generated_at": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "root": str(root),
        "summary": {
            "file_count": len(files),
            "directory_count": len(directories),
            "total_size_bytes": sum(item["size_bytes"] for item in files),
            "by_category": dict(sorted(counts.items())),
            "by_extension": dict(sorted(suffixes.items())),
        },
        "important_files": [
            name for name in IMPORTANT_FILES if (root / name).is_file()
        ],
        "directories": sorted(directories, key=str.casefold),
        "files": files,
        "exclusions": sorted(EXCLUDED_DIRS),
    }


def render_markdown(report: dict[str, Any]) -> str:
    summary = report["summary"]
    lines = [
        "# Inventaire local — Blobora Automotive",
        "",
        f"- Généré : {report['generated_at']}",
        f"- Fichiers : {summary['file_count']}",
        f"- Répertoires : {summary['directory_count']}",
        f"- Taille totale : {summary['total_size_bytes']} octets",
        "",
        "## Répartition par catégorie",
        "",
        "| Catégorie | Fichiers |",
        "|---|---:|",
    ]
    lines.extend(
        f"| {category} | {count} |"
        for category, count in summary["by_category"].items()
    )
    lines.extend(["", "## Documents d'entrée présents", ""])
    lines.extend(f"- `{name}`" for name in report["important_files"])
    lines.extend(["", "## Répertoires", ""])
    lines.extend(f"- `{name}/`" for name in report["directories"])
    lines.extend([
        "",
        "> Inventaire des chemins et tailles uniquement ; le contenu, la qualité",
        "> et le statut fonctionnel des fichiers ne sont pas évalués.",
        "",
    ])
    return "\n".join(lines)


def safe_output_path(root: Path, output: Path) -> Path:
    local_root = (root / ".local").resolve()
    target = output if output.is_absolute() else root / output
    target = target.resolve()
    if target != local_root and local_root not in target.parents:
        raise ValueError("Le rapport doit être écrit sous .local/")
    return target


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=repository_root())
    parser.add_argument("--format", choices=("markdown", "json"), default="markdown")
    parser.add_argument("--output", type=Path, help="Fichier de rapport sous .local/")
    return parser


def main(argv: list[str] | None = None) -> int:
    args = build_parser().parse_args(argv)
    root = args.root.resolve()
    if not root.is_dir():
        print(f"Erreur : racine introuvable : {root}", file=sys.stderr)
        return 2

    try:
        report = scan(root)
        content = (
            json.dumps(report, ensure_ascii=False, indent=2) + "\n"
            if args.format == "json"
            else render_markdown(report)
        )
        if args.output:
            target = safe_output_path(root, args.output)
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(content, encoding="utf-8")
            print(f"Rapport écrit : {target.relative_to(root)}")
        else:
            sys.stdout.write(content)
        return 0
    except (OSError, ValueError) as exc:
        print(f"Erreur inventaire : {exc}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())
