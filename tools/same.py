#!/usr/bin/env python3
"""Do two packages hold exactly the same app? Everything counts except the signature.

Usage: same.py one.apk other.apk
"""
import hashlib
import re
import sys
import zipfile


def contents(path):
    with zipfile.ZipFile(path) as z:
        return {n: hashlib.sha256(z.read(n)).hexdigest() for n in z.namelist()
                if not re.match(r"META-INF/(MANIFEST\.MF|.*\.(SF|RSA|DSA|EC))$", n)}


one, other = (contents(p) for p in sys.argv[1:3])
different = sorted(n for n in one.keys() | other.keys() if one.get(n) != other.get(n))
for name in different:
    print("different:", name)
print("%s: %d files, %s" % (sys.argv[2], len(other), "not the same app" if different else "the same app"))
sys.exit(1 if different else 0)
