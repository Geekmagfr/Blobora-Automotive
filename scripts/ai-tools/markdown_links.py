"""Vérifie les liens Markdown locaux sans accès réseau ni écriture."""
from __future__ import annotations
import os, re, unicodedata
from collections import Counter
from pathlib import Path
from urllib.parse import unquote, urlsplit

SKIP={".git",".local",".venv","venv","__pycache__","node_modules","build","dist","coverage"}
FENCE=re.compile(r"^\s{0,3}(\`{3,}|~{3,})")
HEAD=re.compile(r"^\s{0,3}#{1,6}\s+(.+?)\s*#*\s*$")
LINK=re.compile(r"!?\[[^\]]*\]\((<[^>]+>|(?:\\.|[^)])*)\)")
DEF=re.compile(r"^\s{0,3}\[([^\]]+)\]:\s*(\S+)")
USE=re.compile(r"!?\[[^\]]*\]\[([^\]]*)\]")
CODE=re.compile(r"\`+[^ \`][^\`]*\`+")
HTML=re.compile(r"""<(?:[A-Za-z][\w:-]*)\b[^>]*\bid\s*=\s*["']([^"']+)["']""",re.I)

def clean(text):
    out=[]; active=False; char=""; size=0
    for line in text.splitlines():
        m=FENCE.match(line)
        if active:
            if m and m.group(1)[0]==char and len(m.group(1))>=size: active=False
            out.append("")
        elif m:
            active=True; char=m.group(1)[0]; size=len(m.group(1)); out.append("")
        else: out.append(CODE.sub("",line))
    return out

def slug(text):
    text=re.sub(r"<[^>]+>","",text).replace("*","").replace("_","").replace("\`","")
    text=re.sub(r"\s+\{#[^}]+\}\s*$","",text)
    out=[]
    for c in text.casefold().strip():
        cat=unicodedata.category(c)
        if c.isspace(): out.append("-")
        elif c=="-" or cat[0] not in {"P","S","C"}: out.append(c)
    return re.sub(r"-+","-","".join(out)).strip("-")

def get_anchors(path):
    result=set(); counts=Counter()
    for line in clean(path.read_text(encoding="utf-8-sig")):
        result.update(HTML.findall(line)); m=HEAD.match(line)
        if m:
            explicit=re.search(r"\s+\{#([^}]+)\}\s*$",m.group(1))
            if explicit: result.add(explicit.group(1))
            key=slug(m.group(1))
            if key:
                counts[key]+=1; result.add(key if counts[key]==1 else f"{key}-{counts[key]}")
    return result

def walk(folder):
    result=[]
    for current,dirs,names in os.walk(folder,followlinks=False):
        base=Path(current); dirs[:]=sorted(d for d in dirs if d not in SKIP and not (base/d).is_symlink())
        for name in sorted(names):
            p=base/name
            if p.is_file() and not p.is_symlink() and p.suffix.lower() in {".md",".markdown"}: result.append(p)
    return result

def parse_target(raw):
    raw=raw.strip()
    if raw.startswith("<"):
        end=raw.find(">")
        if end>=0: return raw[1:end]
    return raw.split(None,1)[0]

def check_links(root,paths=None):
    root=root.resolve(); docs=[]
    for item in paths or ["."]:
        p=(root/item).resolve()
        if p!=root and root not in p.parents: raise ValueError(f"Chemin hors dépôt : {item}")
        if not p.exists(): raise ValueError(f"Chemin introuvable : {item}")
        docs.extend([p] if p.is_file() else walk(p))
    docs=sorted({p for p in docs if p.suffix.lower() in {".md",".markdown"}},key=lambda p:p.as_posix().casefold())
    issues=[]; cache={}; checked=0
    for source in docs:
        try: lines=clean(source.read_text(encoding="utf-8-sig"))
        except (OSError,UnicodeError) as exc:
            issues.append({"file":source.relative_to(root).as_posix(),"line":1,"target":"","kind":"read-error","message":str(exc)}); continue
        refs={}
        for line in lines:
            m=DEF.match(line)
            if m: refs[" ".join(m.group(1).casefold().split())]=m.group(2)
        links=[]
        for n,line in enumerate(lines,1):
            if DEF.match(line): continue
            links.extend((n,parse_target(m.group(1))) for m in LINK.finditer(line))
            for m in USE.finditer(line):
                label=m.group(1) or line[:m.start()].rsplit("[",1)[-1]
                target=refs.get(" ".join(label.casefold().split()))
                if target: links.append((n,target))
        for n,target in links:
            u=urlsplit(target)
            if u.scheme or u.netloc or target.startswith("//"): continue
            checked+=1; rel=unquote(u.path); dest=source if not rel else (source.parent/rel).resolve()
            if dest!=root and root not in dest.parents: kind,msg="outside-repository","La cible sort du dépôt."
            else:
                if dest.is_dir(): dest=next((x for x in (dest/"README.md",dest/"index.md") if x.is_file()),dest)
                if not dest.is_file(): kind,msg="missing-file","La cible locale n'existe pas."
                elif u.fragment and dest.suffix.lower() in {".md",".markdown"}:
                    try:
                        if dest not in cache: cache[dest]=get_anchors(dest)
                        if unquote(u.fragment) in cache[dest]: continue
                        kind,msg="missing-anchor",f"Ancre #{unquote(u.fragment)} absente."
                    except (OSError,UnicodeError) as exc: kind,msg="read-error",str(exc)
                else: continue
            issues.append({"file":source.relative_to(root).as_posix(),"line":n,"target":target,"kind":kind,"message":msg})
    issues.sort(key=lambda x:(x["file"].casefold(),x["line"],x["target"]))
    counts=Counter(x["kind"] for x in issues)
    return {"tool":"blobora-automotive-docs-check","tool_version":"0.2.0","summary":{"files_checked":len(docs),"local_links_checked":checked,"issue_count":len(issues),"by_kind":dict(sorted(counts.items()))},"issues":issues,"limitations":["URL externes non vérifiées.","Syntaxe Markdown imbriquée complexe et références sans définition non interprétées.","Fragments des fichiers non Markdown ignorés.","Ancres calculées selon une approximation des règles GitHub."]}
