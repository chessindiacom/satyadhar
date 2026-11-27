#!/usr/bin/env python3
"""
Exports the complete Satyadhar Android codebase into a single plain-text file
(satyadhar_full_code_review.txt) with clear === FILE: path === headers for easy
line-by-line review. Automatically skips binaries, images, build outputs, and secrets.
"""

from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUTPUT_FILE = ROOT / "satyadhar_full_code_review.txt"

ALLOWED_EXTENSIONS = {".kt", ".xml", ".kts", ".toml", ".pro", ".json", ".yml", ".yaml", ".py"}
EXCLUDED_DIRS = {
    ".git",
    ".gradle",
    ".idea",
    ".build-outputs",
    ".kotlin",
    "build",
    "captures",
    "node_modules",
    "__pycache__",
}
EXCLUDED_FILES = {
    ".env",
    "local.properties",
    "debug.keystore",
    "debug.keystore.base64",
    "google-services.json",
    "satyadhar_full_code_review.txt",
}


def should_include(path: Path) -> bool:
    if path.name in EXCLUDED_FILES or path.name.startswith(".env"):
        return False
    if any(part in EXCLUDED_DIRS for part in path.parts):
        return False
    return path.suffix.lower() in ALLOWED_EXTENSIONS


def main() -> None:
    files = sorted(
        (p for p in ROOT.rglob("*") if p.is_file() and should_include(p)),
        key=lambda p: p.relative_to(ROOT).as_posix(),
    )

    lines_written = 0
    with OUTPUT_FILE.open("w", encoding="utf-8") as out:
        out.write("# Satyadhar Full Codebase Review Snapshot\n")
        out.write(f"# Total Files: {len(files)}\n\n")
        for file_path in files:
            rel = file_path.relative_to(ROOT).as_posix()
            try:
                content = file_path.read_text(encoding="utf-8")
            except UnicodeDecodeError:
                continue
            out.write(f"=== FILE: {rel} ===\n")
            out.write(content)
            if not content.endswith("\n"):
                out.write("\n")
            out.write("\n")
            lines_written += content.count("\n") + 3

    print(f"Wrote {len(files)} files ({lines_written} lines) to {OUTPUT_FILE.name}")


if __name__ == "__main__":
    main()
