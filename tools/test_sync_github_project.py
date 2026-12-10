import unittest
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
import sync_github_project as sgp


SAMPLE_WORKPLAN = """
### P10.1 — Daily Tasks
- **Status**: `DONE`
- **Context**: Daily quests.
- **Done when**: Verified.

### P12.1 — Save Export
- **Status**: `TODO`
- **Context**: Export rack.json.
- **Done when**: Round-trips cleanly.
"""


class SyncGitHubProjectTest(unittest.TestCase):
    def test_parse_workplan_extracts_cards_and_statuses(self) -> None:
        cards = sgp.parse_workplan(SAMPLE_WORKPLAN)
        self.assertEqual(2, len(cards))
        self.assertEqual("P10.1", cards[0].card_id)
        self.assertEqual("Daily Tasks", cards[0].title)
        self.assertEqual("DONE", cards[0].status)
        self.assertEqual("P12.1", cards[1].card_id)
        self.assertEqual("TODO", cards[1].status)

    def test_build_issue_payload_sets_state_and_labels(self) -> None:
        cards = sgp.parse_workplan(SAMPLE_WORKPLAN)
        done_payload = sgp.build_issue_payload(cards[0])
        todo_payload = sgp.build_issue_payload(cards[1])

        self.assertEqual("[P10.1] Daily Tasks", done_payload["title"])
        self.assertEqual("closed", done_payload["state"])
        self.assertIn("historical", done_payload["labels"])

        self.assertEqual("[P12.1] Save Export", todo_payload["title"])
        self.assertEqual("open", todo_payload["state"])
        self.assertIn("roadmap", todo_payload["labels"])

    def test_build_project_add_mutation_formats_graphql(self) -> None:
        gql = sgp.build_project_add_mutation("PVT_proj123", "I_issue456")
        self.assertIn("addProjectV2ItemById", gql["query"])
        self.assertEqual("PVT_proj123", gql["variables"]["projectId"])
        self.assertEqual("I_issue456", gql["variables"]["contentId"])


if __name__ == "__main__":
    unittest.main()
