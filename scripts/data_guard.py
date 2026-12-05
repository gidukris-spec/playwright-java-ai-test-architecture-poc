#!/usr/bin/env python3
"""Local, best-effort scanner for common PII and secret patterns.

This script makes no network calls and never prints matched values. It is a
preflight aid, not a complete DLP system or a guarantee that content is safe.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path


PROJECT_ROOT = Path(__file__).resolve().parents[1]
SKIP_DIRS = {".git", ".venv", "venv", "target", "node_modules", "__pycache__"}
BINARY_SUFFIXES = {
    ".7z", ".class", ".doc", ".docx", ".gif", ".gz", ".jpeg", ".jpg",
    ".jar", ".pdf", ".png", ".ppt", ".pptx", ".webp", ".xls", ".xlsx", ".zip",
}
SAFE_EMAIL_DOMAINS = {"example.com", "example.net", "example.org", "example.test", "localhost"}
PLACEHOLDER_VALUES = {"placeholder", "redacted", "dummy", "changeme", "change_me", "replace_me"}
SYNTHETIC_OTP_ALLOWLIST = {
    Path("src/test/java/com/example/poc/OtpMockService.java"): {"246810"},
}

EMAIL = re.compile(r"\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}\b", re.IGNORECASE)
BEARER = re.compile(r"\bBearer\s+[A-Za-z0-9._~+/=-]{12,}", re.IGNORECASE)
PRIVATE_KEY = re.compile(r"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----")
AWS_KEY = re.compile(r"\bAKIA[0-9A-Z]{16}\b")
CREDENTIAL = re.compile(
    r"\b(?:api[_ -]?key|access[_ -]?token|client[_ -]?secret|password|passwd|secret)"
    r"\b\s*[:=]\s*[\"']?([A-Za-z0-9/+_.=-]{8,})",
    re.IGNORECASE,
)
OTP = re.compile(
    r"(?:\botp\b|_otp\b|\bone[-_ ]time(?:[-_ ](?:password|code))?\b|"
    r"\bverification[_ -]?code\b)\s*[:=]\s*[\"']?(\d{4,8})\b",
    re.IGNORECASE,
)
ACCOUNT = re.compile(
    r"\b(?:account(?:[_ -]?(?:number|no))?|acct(?:[_ -]?(?:number|no))?|iban)"
    r"\b\s*[:=]\s*[\"']?([A-Z0-9 -]{8,34})",
    re.IGNORECASE,
)
PHONE = re.compile(
    r"\b(?:phone|mobile|msisdn|telephone)\b\s*[:=]\s*[\"']?(\+?\d[\d ()-]{6,}\d)",
    re.IGNORECASE,
)
PERSONAL_ID = re.compile(
    r"\b(?:ssn|national[_ -]?id|passport(?:[_ -]?number)?)\b"
    r"\s*[:=]\s*[\"']?([A-Z0-9-]{6,})",
    re.IGNORECASE,
)
DOB = re.compile(
    r"\b(?:dob|date[_ -]?of[_ -]?birth)\b\s*[:=]\s*[\"']?"
    r"\d{4}[-/]\d{1,2}[-/]\d{1,2}",
    re.IGNORECASE,
)
CARD_CANDIDATE = re.compile(r"(?<!\d)(?:\d[ -]?){13,19}(?!\d)")


def is_placeholder(value: str) -> bool:
    normalized = value.strip().lower().strip("\"'")
    return (
        normalized in PLACEHOLDER_VALUES
        or normalized.startswith(("your_", "replace_", "dummy_", "example_"))
        or normalized.startswith("<")
    )


def luhn_valid(number: str) -> bool:
    digits = [int(char) for char in number if char.isdigit()]
    if not 13 <= len(digits) <= 19:
        return False
    checksum = 0
    parity = len(digits) % 2
    for index, digit in enumerate(digits):
        if index % 2 == parity:
            digit *= 2
            if digit > 9:
                digit -= 9
        checksum += digit
    return checksum % 10 == 0


def relative_path(path: Path) -> str:
    try:
        return path.resolve().relative_to(PROJECT_ROOT).as_posix()
    except ValueError:
        return path.resolve().as_posix()


def scan_line(path: Path, line: str) -> set[str]:
    findings: set[str] = set()
    rel = Path(relative_path(path))
    otp_allowlist = SYNTHETIC_OTP_ALLOWLIST.get(rel, set())

    for match in EMAIL.finditer(line):
        domain = match.group(0).rsplit("@", 1)[-1].lower()
        if domain not in SAFE_EMAIL_DOMAINS:
            findings.add("EMAIL_ADDRESS")

    if BEARER.search(line):
        findings.add("BEARER_TOKEN")
    if PRIVATE_KEY.search(line):
        findings.add("PRIVATE_KEY")
    if AWS_KEY.search(line):
        findings.add("CLOUD_ACCESS_KEY")

    for match in CREDENTIAL.finditer(line):
        if not is_placeholder(match.group(1)):
            findings.add("CREDENTIAL_OR_SECRET")

    for match in OTP.finditer(line):
        if match.group(1) not in otp_allowlist:
            findings.add("OTP_OR_VERIFICATION_CODE")

    for category, pattern in (
        ("ACCOUNT_OR_IBAN", ACCOUNT),
        ("PHONE_NUMBER", PHONE),
        ("GOVERNMENT_OR_PASSPORT_ID", PERSONAL_ID),
    ):
        for match in pattern.finditer(line):
            if not is_placeholder(match.group(1)):
                findings.add(category)

    if DOB.search(line):
        findings.add("DATE_OF_BIRTH")

    for match in CARD_CANDIDATE.finditer(line):
        if luhn_valid(match.group(0)):
            findings.add("POSSIBLE_PAYMENT_CARD")

    return findings


def collect_files(paths: list[Path]) -> tuple[list[Path], list[str]]:
    files: list[Path] = []
    errors: list[str] = []
    for supplied in paths:
        path = supplied.expanduser()
        if not path.exists():
            errors.append(f"{path}: path does not exist")
            continue
        if path.is_file():
            if path.suffix.lower() not in BINARY_SUFFIXES:
                files.append(path)
            continue
        for candidate in path.rglob("*"):
            if any(part in SKIP_DIRS for part in candidate.parts) or candidate.is_symlink():
                continue
            if candidate.is_file() and candidate.suffix.lower() not in BINARY_SUFFIXES:
                files.append(candidate)
    return sorted(set(files)), errors


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Scan files locally for common sensitive-data patterns; values are never printed."
    )
    parser.add_argument("paths", nargs="+", type=Path, help="Files or directories to scan")
    parser.add_argument("--json", action="store_true", help="Print a redacted JSON report")
    args = parser.parse_args()

    files, errors = collect_files(args.paths)
    findings: list[dict[str, object]] = []
    scanned = 0
    for path in files:
        try:
            content = path.read_text(encoding="utf-8")
        except UnicodeDecodeError:
            if path.suffix.lower() not in BINARY_SUFFIXES:
                errors.append(f"{relative_path(path)}: could not decode as UTF-8; scan manually")
            continue
        except OSError:
            errors.append(f"{relative_path(path)}: could not read file; scan manually")
            continue

        scanned += 1
        for line_number, line in enumerate(content.splitlines(), start=1):
            for category in sorted(scan_line(path, line)):
                findings.append({"file": relative_path(path), "line": line_number, "category": category})

    if args.json:
        print(json.dumps({"scannedFiles": scanned, "findings": findings, "scanErrors": errors}, indent=2))
    elif findings or errors:
        print("BLOCKED: possible sensitive content or unscanned input found. Do not submit these files to an AI tool.")
        for item in findings:
            print(f"- {item['file']}:{item['line']} — {item['category']} (value hidden)")
        for error in errors:
            print(f"- SCAN_ERROR — {error}")
        print("Follow your organization’s security/privacy incident process if client data may already have been shared.")
    else:
        print(f"PASS: no configured patterns found in {scanned} text file(s). This heuristic scan cannot guarantee that data is safe.")

    if errors:
        return 1
    return 2 if findings else 0


if __name__ == "__main__":
    sys.exit(main())
