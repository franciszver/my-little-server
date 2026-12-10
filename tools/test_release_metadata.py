import unittest
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
import check_release_metadata as crm


class ReleaseMetadataTest(unittest.TestCase):
    def test_validate_metadata_passes_on_valid_fastlane_dir(self) -> None:
        errors = crm.validate_metadata(Path("fastlane/metadata/android/en-US"))
        self.assertEqual([], errors)


if __name__ == "__main__":
    unittest.main()
