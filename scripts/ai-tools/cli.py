"""CLI commune des outils locaux Blobora Automotive."""
from __future__ import annotations
import argparse,json,sys
from pathlib import Path
from inventory import render_markdown,safe_output_path,scan
from markdown_links import check_links

def add_options(p):
    p.add_argument("--root",type=Path,default=Path(__file__).resolve().parents[2])
    p.add_argument("--format",choices=("markdown","json"),default="markdown")
    p.add_argument("--output",type=Path,help="Rapport à écrire sous .local/")

def render_docs(r):
    s=r["summary"]; lines=["# Vérification documentaire — Blobora Automotive","",f"- Fichiers vérifiés : {s['files_checked']}",f"- Liens locaux contrôlés : {s['local_links_checked']}",f"- Anomalies : {s['issue_count']}",""]
    for i in r["issues"]: lines.append(f"- {i['file']}:{i['line']} [{i['kind']}] {i['target']} — {i['message']}")
    if not r["issues"]: lines.append("Aucune anomalie détectée.")
    lines += ["","## Limites"]+[f"- {x}" for x in r["limitations"]]+[""]
    return "\n".join(lines)

def emit(root,report,fmt,path,renderer):
    data=json.dumps(report,ensure_ascii=False,indent=2)+"\n" if fmt=="json" else renderer(report)
    if path:
        target=safe_output_path(root,path); target.parent.mkdir(parents=True,exist_ok=True)
        target.write_text(data,encoding="utf-8"); print(f"Rapport écrit : {target.relative_to(root)}")
    else: sys.stdout.write(data)

def main(argv=None):
    p=argparse.ArgumentParser(description=__doc__); sub=p.add_subparsers(dest="command",required=True)
    inv=sub.add_parser("inventory",help="Inventaire du dépôt"); add_options(inv)
    docs=sub.add_parser("docs-check",help="Contrôle des liens Markdown locaux"); add_options(docs)
    docs.add_argument("paths",nargs="*",help="Fichiers ou répertoires à vérifier")
    a=p.parse_args(argv); root=a.root.resolve()
    if not root.is_dir(): print(f"Racine introuvable : {root}",file=sys.stderr); return 2
    try:
        if a.command=="inventory": emit(root,scan(root),a.format,a.output,render_markdown); return 0
        report=check_links(root,a.paths or None); emit(root,report,a.format,a.output,render_docs)
        return 1 if report["summary"]["issue_count"] else 0
    except (OSError,UnicodeError,ValueError) as exc:
        print(f"Erreur outil : {exc}",file=sys.stderr); return 2

if __name__=="__main__": raise SystemExit(main())
