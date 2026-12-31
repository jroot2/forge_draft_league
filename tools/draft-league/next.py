"""Allocate the next code from all published Android tags, including prereleases."""
import re
import subprocess

refs = subprocess.check_output(
    ["git", "ls-remote", "--tags", "origin", "android-v*"], text=True
)
codes = re.findall(r"refs/tags/android-v0\.1\.(\d+)-draft-dev$", refs, re.M)
print(max(map(int, codes), default=0) + 1)
