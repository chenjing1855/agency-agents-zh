from pathlib import Path
import re
import shutil


ROOT = Path(__file__).resolve().parents[1]
ASSET_ROOT = ROOT / "scripts" / "generated_android_assets" / "agents"
CATEGORIES = (
    "academic", "company", "design", "engineering", "finance",
    "game-development", "gis", "healthcare", "hr", "legal",
    "marketing", "paid-media", "product", "project-management", "research",
    "sales", "security", "spatial-computing", "specialized", "strategy",
    "supply-chain", "support", "testing",
)


def main() -> None:
    if ASSET_ROOT.exists():
        shutil.rmtree(ASSET_ROOT)

    total = 0
    for category in CATEGORIES:
        source_root = ROOT / category
        target_root = ASSET_ROOT / category
        target_root.mkdir(parents=True, exist_ok=True)
        for source in sorted(source_root.rglob("*.md")):
            content = source.read_text(encoding="utf-8")
            frontmatter = re.match(r"^---\n([\s\S]*?)\n---", content)
            if not frontmatter or not re.search(r"^\s*name\s*:", frontmatter.group(1), re.MULTILINE):
                continue
            relative = source.relative_to(source_root)
            asset_name = "-".join(relative.parts)
            shutil.copy2(source, target_root / asset_name)
            total += 1

    print(f"Prepared {total} role markdown files across {len(CATEGORIES)} categories")


if __name__ == "__main__":
    main()
