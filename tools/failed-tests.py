#!/usr/bin/env python3
"""Lists the tests that failed in the last run, with the reason, as Markdown. Gradle itself only names the line."""
import glob
import sys
import xml.etree.ElementTree as ElementTree

count = failed = 0
for path in sorted(glob.glob("**/build/test-results/*/*.xml", recursive=True)):
    for case in ElementTree.parse(path).getroot().iter("testcase"):
        count += 1
        for reason in case.findall("failure") + case.findall("error"):
            failed += 1
            words = (reason.get("message") or reason.text or "").strip().replace("```", "'''")
            print(f"- **{case.get('classname').split('.')[-1]}**: {case.get('name')}\n\n  ```\n  " + "\n  ".join(words[:1500].splitlines()) + "\n  ```\n")
print(f"{failed} of {count} tests failed.")
sys.exit(0)
