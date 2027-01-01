"""Select short, bundled guidance using only the current prepare request."""

import re
from functools import lru_cache

import skill_guide

MAX_TOPICS = 3
MAX_CHARS = 540

# More specific user intent wins over suggested product mechanics. Jobs describe
# what the product user does. In particular "review" is not a request for an audit.
INTENT = (
    (
        "visual-critic",
        r"audit\w*|critique|read only audit|review (?:the |an? )?(?:ui|layout|design|screenshot)|аудит\w*|проверь\w*|провери\w* (?:экран\w*|интерфейс\w*)|проверка интерфейса|ничего не меня\w*",
    ),
    (
        "reference-intelligence",
        r"screenshots?|mockups?|figma|reference|pixel perfect|replicat\w*|faithful|скрин\w*|референс\w*|по макету|по образцу|как на фото",
    ),
    (
        "device-audit",
        r"device test\w*|physical device|real (?:device|phone)|on (?:a |the )?(?:phone|device)|talkback|на (?:реальном )?(?:телефон\w*|устройств\w*)",
    ),
    (
        "adaptive-accessibility",
        r"accessib\w*|talkback|a11y|rtl|adaptive|font scale|large (?:font\w*|text)|clip\w*|overflow|доступност\w*|адаптив\w*|обрез\w*|не помеща\w*|масштаб\w*|крупн\w* шрифт\w*",
    ),
    (
        "dependency-guard",
        r"dependenc\w*|imports?|no material|remove material|зависимост\w*|импорт\w*|убрать material",
    ),
    (
        "engineering-performance",
        r"perf|performance|jank|recompos\w*|optimi[sz]\w*|производительност\w*|тормоз\w*|рекомпоз\w*|оптимиз\w*",
    ),
    (
        "design-system-engine",
        r"design systems?|tokens?|themes?|токен\w*|дизайн систем\w*|темизаци\w*|тем[ауые]",
    ),
    (
        "living-design-system",
        r"design dna|screen registry|design registry|design identity|реестр экран\w*|днк дизайн\w*",
    ),
    ("motion-engine", r"animat\w*|motion|transitions?|анимаци\w*|переход\w*"),
    (
        "interaction-scenarios",
        r"journey\w*|scenario\w*|cancel\w*|restore|restoration|navigate back|сценари\w*|отмен\w*|возврат\w*|восстанов\w*",
    ),
    (
        "interaction-feedback",
        r"gesture\w*|haptics?|swipe\w*|toggles?|switch\w*|press(?:ed|es|ing)?|drag\w*|жест\w*|нажати\w*|переключател\w*|вибрац\w*|отклик\w*",
    ),
    (
        "data-repair",
        r"totals?|balances?|currency|amounts?|reconcil\w*|fixtures?|data verification|сумм\w*|итог\w*|цен(?:а|у|ы|ой|е|ам|ами|ах)|стоимост\w*|валют\w*|остат\w*|свер(?:к|и|ь|я)\w*",
    ),
    (
        "ux-intelligence",
        r"forms?|validation|checkouts?|bookings?|registration|onboarding|navigation|user flows?|форм[аеуы]|навигаци\w*|бронир\w*|бронь|запись на|регистраци\w*",
    ),
    (
        "color-typography",
        r"colou?rs?|typography|fonts?|contrast|цвет\w*|типограф\w*|шрифт\w*|контраст\w*",
    ),
    (
        "compose-engineering",
        r"fix\w*|padding|spacing|refactor\w*|отступ\w*|исправ\w*|поправ\w*|рефактор\w*",
    ),
    (
        "component-library",
        r"components?|widgets?|buttons?|компонент\w*|кноп\w*|виджет\w*",
    ),
    (
        "layout-intelligence",
        r"layouts?|grids?|tablets?|breakpoints?|columns?|сетк\w*|планшет\w*|компонов\w*",
    ),
    ("fast-previews", r"previews?|render\w*|превью|рендер\w*"),
    (
        "art-direction",
        r"art direction|brand\w*|premium|арт дирек\w*|премиальн\w*|бренд\w*",
    ),
    (
        "multi-agent-architecture",
        r"multi agent|independent review|redesign|редизайн\w*|независим\w* ревью",
    ),
)

MECHANICS = (
    ("data-repair", {"price", "quantity", "paired-values", "series"}, set()),
    (
        "interaction-scenarios",
        {"editable", "binary", "inspect-in-place"},
        {"choose", "control", "configure", "edit", "schedule"},
    ),
    (
        "ux-intelligence",
        {"filter", "dates", "intervals", "range"},
        {"schedule", "edit"},
    ),
    (
        "layout-intelligence",
        {"dense", "independent-scroll", "multiple-objects", "compare", "canvas"},
        {"monitor", "triage"},
    ),
    ("interaction-feedback", {"inspect", "binary"}, {"choose", "configure", "control"}),
    ("product-ui", {"goal", "photo"}, {"monitor", "read", "review", "triage"}),
)


@lru_cache(maxsize=32)
def summary(topic):
    # Only names from the closed rule set reach the resource allowlist.
    doc = skill_guide.read(f"{skill_guide.BASE}references/{topic}.md")["text"]
    _, marker, rest = doc.partition("\n## Quick guidance\n\n")
    tip = rest.partition("\n\n")[0].strip()
    if not marker or not tip or len(tip) > MAX_CHARS // MAX_TOPICS:
        raise ValueError(f"Invalid bundled guidance for {topic}")
    return tip


def topics(args):
    query = " ".join(re.findall(r"\w+", args["query"].casefold().replace("ё", "е")))
    for topic, pattern in INTENT:
        if re.search(r"\b(?:" + pattern + r")\b", query):
            yield topic
    width = args.get("width_dp")
    if args.get("font_scale", 1) > 1 or (width is not None and width <= 360):
        yield "adaptive-accessibility"
    if width is not None and width >= 600:
        yield "layout-intelligence"
    jobs, facts = set(args.get("jobs", [])), set(args.get("facts", []))
    for topic, cues, actions in MECHANICS:
        if facts & cues or jobs & actions:
            yield topic


def project_topics(project):
    if project["components"]:
        yield "component-library"
    if project["evidence"]:
        yield "design-system-engine"


def select(args, project):
    """Return a bounded set, stable across permutations and independent of prior calls."""
    result = {}
    for name in topics(args):
        if name not in result:
            result[name] = summary(name)
        if len(result) == MAX_TOPICS:
            break
    # Avoid filling a focused answer with unrelated project advice.
    if not result:
        result = {name: summary(name) for name in project_topics(project)}
    return result or {"product-ui": summary("product-ui")}
