import sys,tempfile,unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from markdown_links import check_links

class MarkdownLinksTests(unittest.TestCase):
 def setUp(self):
  self.temp=tempfile.TemporaryDirectory(); self.root=Path(self.temp.name); (self.root/"docs").mkdir()
  (self.root/"docs"/"guide.md").write_text("# Guide utile\n\n## Deuxième section\n\n[retour](../README.md#accueil)\n",encoding="utf-8")
  (self.root/"README.md").write_text("# Accueil\n\n[guide](docs/guide.md#guide-utile "guide")\n[section](docs/guide.md#deuxième-section)\n",encoding="utf-8")
 def tearDown(self): self.temp.cleanup()
 def test_valid_links(self):
  r=check_links(self.root); self.assertEqual(r["summary"]["issue_count"],0); self.assertEqual(r["summary"]["local_links_checked"],3)
 def test_missing_file_and_anchor(self):
  (self.root/"README.md").write_text("[x](absent.md)\n[y](docs/guide.md#absent)\n",encoding="utf-8")
  self.assertEqual([x["kind"] for x in check_links(self.root)["issues"]],["missing-file","missing-anchor"])
 def test_external_and_fenced_code_ignored(self):
  (self.root/"README.md").write_text("[web](https://example.org)\n\n~~~md\n[bad](missing.md)\n~~~\n",encoding="utf-8")
  r=check_links(self.root); self.assertEqual(r["summary"]["local_links_checked"],0); self.assertEqual(r["summary"]["issue_count"],0)
 def test_reference_links(self):
  (self.root/"README.md").write_text("[guide][manual]\n\n[manual]: docs/guide.md#guide-utile\n",encoding="utf-8")
  r=check_links(self.root); self.assertEqual(r["summary"]["local_links_checked"],1); self.assertEqual(r["summary"]["issue_count"],0)
 def test_duplicate_anchors(self):
  (self.root/"docs"/"guide.md").write_text("# Répétition\n\n# Répétition\n",encoding="utf-8")
  (self.root/"README.md").write_text("[second](docs/guide.md#repetition-2)\n",encoding="utf-8")
  self.assertEqual(check_links(self.root)["summary"]["issue_count"],0)
 def test_path_escape_rejected(self):
  with self.assertRaises(ValueError): check_links(self.root,["../outside"])

if __name__=="__main__": unittest.main()
