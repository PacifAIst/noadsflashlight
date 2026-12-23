#!/usr/bin/env python3
"""Packs an Android App Bundle out of an APK that aapt2 linked with --proto-format.

Usage: bundle.py proto.apk classes.dex out.aab

A bundle is a zip with one folder per module and a small settings file. This app has one module, so
there is not much to it. The format: https://github.com/google/bundletool, config.proto
"""
import sys
import zipfile

BUNDLETOOL = "1.18.3"  # the version whose rules we follow
SCREEN_DENSITY, LANGUAGE = 2, 3


def number(n):
    out = b""
    while n > 127:
        out += bytes([n & 127 | 128])
        n >>= 7
    return out + bytes([n])


def field(tag, value):
    """One protobuf field: an integer, or bytes with their length in front."""
    if isinstance(value, int):
        return number(tag << 3) + number(value)
    return number(tag << 3 | 2) + number(len(value)) + value


def keep_together(dimension):
    """Do not split by this: everybody gets all of it. There is so little that splitting saves nothing."""
    return field(1, field(1, dimension) + field(2, 1))


settings = (
    field(1, field(2, BUNDLETOOL.encode()))
    + field(2, field(1, keep_together(LANGUAGE) + keep_together(SCREEN_DENSITY)))
)


def add(bundle, name, data):
    entry = zipfile.ZipInfo(name, (1980, 1, 1, 0, 0, 0))
    entry.compress_type = zipfile.ZIP_DEFLATED
    entry.external_attr = 0o644 << 16
    bundle.writestr(entry, data, compresslevel=9)


proto, dex, out = sys.argv[1:]
with zipfile.ZipFile(proto) as apk, zipfile.ZipFile(out, "w") as bundle:
    add(bundle, "BundleConfig.pb", settings)
    with open(dex, "rb") as code:
        add(bundle, "base/dex/classes.dex", code.read())
    for name in sorted(apk.namelist()):
        place = "manifest/" + name if name == "AndroidManifest.xml" else name
        add(bundle, "base/" + place, apk.read(name))
