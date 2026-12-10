#!/usr/bin/env python3
"""Check upstream patch applicability without applying patches or running their code."""
import pathlib
import subprocess
import sys

def main():
    if len(sys.argv) not in (2, 3) or (len(sys.argv) == 3 and sys.argv[2] != "--adapted"):
        print("Usage: python3 check_patches.py /path/to/disposable-telegram-checkout [--adapted]")
        return 2
    checkout = pathlib.Path(sys.argv[1]).resolve()
    root = pathlib.Path(__file__).resolve().parent
    if not checkout.is_dir():
        print("Checkout not found")
        return 2
    result = subprocess.run(["git", "-C", str(checkout), "rev-parse", "--show-toplevel"], capture_output=True, text=True)
    if result.returncode or pathlib.Path(result.stdout.strip()).resolve() != checkout:
        print("Expected a Git checkout root")
        return 2
    status = subprocess.run(["git", "-C", str(checkout), "status", "--porcelain"], capture_output=True, text=True)
    if status.returncode or status.stdout.strip():
        print("Use a clean checkout")
        return 2
    failures = 0
    patch_dir = "adapted" if len(sys.argv) == 3 else "patches"
    patches = sorted((root / patch_dir).rglob("*.patch"))
    if not patches:
        print("No patches found")
        return 2
    for patch in patches:
        result = subprocess.run(["git", "-C", str(checkout), "apply", "--check", str(patch)], capture_output=True, text=True)
        print(("APPLIES ALONE: " if not result.returncode else "NEEDS PORTING/DEPENDENCIES: ") + str(patch.relative_to(root)))
        if result.returncode:
            failures += 1
            print(result.stderr.strip())
    print("Native vendor patches are intentionally excluded: they target separate source trees.")
    print("No files modified; no runtime or Android compilation tested.")
    return 1 if failures else 0

if __name__ == "__main__":
    sys.exit(main())
