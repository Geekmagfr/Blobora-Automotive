"""Contract and HTTP tests for the development-only Origin preview."""
from pathlib import Path
import tempfile
import threading
import unittest
from urllib.error import HTTPError
from urllib.request import Request, urlopen
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "tools"))
import launcher_preview as preview


class OriginPreviewTests(unittest.TestCase):
    def test_real_template_both_appearances(self):
        template = (preview.UI / "index.html").read_text(encoding="utf-8")
        for appearance in ("dark", "light"):
            page = preview.render(template, appearance)
            self.assertNotRegex(page, preview.MARKER)
            self.assertNotIn("blobora://", page)
            self.assertNotIn("<script", page.lower())
            self.assertIn("Véhicule inconnu", page)
            self.assertIn('href="#apps"', page)
            self.assertIn('class="theme-light"' if appearance == "light" else '<body class="">', page)
        self.assertIn("{{theme}}", template)

    def test_unknown_marker_rejected(self):
        with self.assertRaises(ValueError):
            preview.render("{{unknown_placeholder}}", "dark")
        with self.assertRaises(ValueError):
            preview.render("{{theme}}", "pulse")

    def test_http_and_live_revision(self):
        with tempfile.TemporaryDirectory() as d:
            ui = Path(d)
            (ui / "index.html").write_text("<body class=\"{{theme}}\">first</body>")
            with preview.create_server(ui, 0) as server:
                thread = threading.Thread(target=server.serve_forever)
                thread.start()
                try:
                    base = f"http://127.0.0.1:{server.server_port}"
                    with urlopen(base + "/", timeout=3) as response:
                        self.assertIn(b'sandbox', response.read())
                    with urlopen(base + "/frame?appearance=light", timeout=3) as response:
                        self.assertIn("sandbox", response.headers["Content-Security-Policy"])
                        self.assertEqual(response.headers["Cache-Control"], "no-store")
                        self.assertIn(b'theme-light', response.read())
                    with urlopen(base + "/revision", timeout=3) as response:
                        previous = response.read()
                    (ui / "index.html").write_text("<body>second</body>")
                    with urlopen(base + "/revision", timeout=3) as response:
                        self.assertNotEqual(previous, response.read())
                    with urlopen(base + "/frame?appearance=dark", timeout=3) as response:
                        self.assertIn(b"second", response.read())
                    for route, status in (("/../README.md", 404), ("/frame?appearance=pulse", 400),
                                          ("/frame?appearance=dark&appearance=light", 400)):
                        with self.assertRaises(HTTPError) as err:
                            urlopen(base + route, timeout=3)
                        self.assertEqual(err.exception.code, status)
                    with self.assertRaises(HTTPError) as err:
                        urlopen(Request(base + "/", headers={"Host": "example.com"}), timeout=3)
                    self.assertEqual(err.exception.code, 403)
                finally:
                    server.shutdown()
                    thread.join()


if __name__ == "__main__":
    unittest.main()
