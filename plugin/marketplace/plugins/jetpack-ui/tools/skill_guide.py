"""Expose the installed Jetpack UI skill without requiring a second installation."""

import os
from pathlib import Path

SKILL_ROOT = Path(__file__).resolve().parents[1] / "skills" / "jetpack-ui"
BASE = "jetpack-ui://skill/"
GUIDE = BASE + "SKILL.md"
MARKDOWN = "text/markdown"
RESOURCES = [
    {
        "uri": GUIDE,
        "name": "Jetpack UI guide",
        "description": "Complete instructions and links to task-specific references.",
        "mimeType": MARKDOWN,
    },
    {
        "uri": BASE + "agents/roles.json",
        "name": "Review roles",
        "mimeType": "application/json",
    },
    {
        "uri": BASE + "adapters/INSTALL.md",
        "name": "Standalone skill installation",
        "mimeType": MARKDOWN,
    },
]
TEMPLATES = [
    {
        "uriTemplate": BASE + "references/{topic}.md",
        "name": "Jetpack UI reference",
        "description": "Read the linked topic from the guide, e.g. interaction-scenarios.",
        "mimeType": MARKDOWN,
    }
]

# Keys come from the package, never from a path supplied by the MCP client.
_DOCUMENTS = {r["uri"]: r["mimeType"] for r in RESOURCES}
_DOCUMENTS.update(
    {
        BASE + "references/" + f.name: MARKDOWN
        for f in (SKILL_ROOT / "references").glob("*.md")
        if f.is_file()
    }
)


def read(uri):
    if not isinstance(uri, str) or uri not in _DOCUMENTS:
        raise ValueError("Unknown Jetpack UI resource")
    path = (SKILL_ROOT / uri.removeprefix(BASE)).resolve()
    if not path.is_relative_to(SKILL_ROOT) or not path.is_file():
        raise ValueError("Unavailable Jetpack UI resource")
    return {
        "uri": uri,
        "mimeType": _DOCUMENTS[uri],
        "text": path.read_text(encoding="utf-8-sig"),
    }


def _guide():
    source = read(GUIDE)["text"]
    if source.startswith("---\n"):
        _, end, source = source[4:].partition("\n---\n")
        if not end:
            raise ValueError("Invalid front matter in the bundled Jetpack UI skill")
    body = source.strip()
    if not body.startswith("# ") or not body.partition("\n\n")[2].strip():
        raise ValueError("Missing instructions in the bundled Jetpack UI skill")
    return body


# Read the single packaged source once per server. Never load the user's global skill.
BODY = _guide()


def instructions():
    """Ship the skill's operating rules once. Keep the full text opt-in."""
    core, marker, _ = BODY.partition("\n## Three MCP scenarios")
    if not marker:
        raise ValueError("Missing routing section in the bundled Jetpack UI skill")
    body = BODY if os.environ.get("JETPACK_UI_GUIDE") == "full" else core.rstrip()
    return (
        f"For Jetpack UI tasks only. Full built-in skill via MCP resources/read at {GUIDE}. "
        f"Resolve relevant links against {BASE}.\n\n" + body
    )


def brief():
    """The opening paragraph also reaches clients that skip initialize.instructions."""
    introduction = BODY.split("\n\n", 2)[1].strip()
    return {"instructions": introduction, "guide": GUIDE}
