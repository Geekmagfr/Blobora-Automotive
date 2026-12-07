import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from inventory import safe_output_path, scan


class InventoryTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        (self.root / "docs").mkdir()
        (self.root / "docs" / "guide.md").write_text("# Guide", encoding="utf-8")
        (self.root / "README.md").write_text("# Test", encoding="utf-8")
        (self.root / ".local").mkdir()
        (self.root / ".local" / "ignored.json").write_text("{}", encoding="utf-8")
        (self.root / ".git").mkdir()
        (self.root / ".git" / "config").write_text("ignored", encoding="utf-8")

    def tearDown(self):
        self.temp.cleanup()

    def test_inventory_is_sorted_and_excludes_local_and_git(self):
        report = scan(self.root)
        paths = [item["path"] for item in report["files"]]
        self.assertEqual(paths, ["README.md", "docs/guide.md"])
        self.assertEqual(report["summary"]["file_count"], 2)
        self.assertEqual(report["important_files"], ["README.md"])

    def test_inventory_reports_categories_and_sizes(self):
        report = scan(self.root)
        self.assertEqual(report["summary"]["by_category"], {"documentation": 2})
        self.assertGreater(report["summary"]["total_size_bytes"], 0)

    def test_output_must_be_inside_local(self):
        target = safe_output_path(self.root, Path(".local/reports/report.json"))
        self.assertTrue(target.is_relative_to((self.root / ".local").resolve()))
        with self.assertRaises(ValueError):
            safe_output_path(self.root, Path("README.md"))
        with self.assertRaises(ValueError):
            safe_output_path(self.root, Path("../outside.json"))


if __name__ == "__main__":
    unittest.main()
