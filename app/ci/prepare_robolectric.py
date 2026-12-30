"""Stage the SDK 34 runtime and SDK 35 resources for Robolectric 4.14.1."""
import hashlib
import http.client
import os
from pathlib import Path
import re
import sys
import tempfile
import time
import urllib.request
import zipfile

VERSIONS = ("14-robolectric-10818077-i7", "15-robolectric-12650502-i7")
CENTRAL = (
    "https://repo.maven.apache.org/maven2",
    "https://maven-central.storage-download.googleapis.com/maven2",
    "https://repo1.maven.org/maven2",
)
CHUNK = 1024 * 1024
MAX_BYTES = 400 * CHUNK


def request(url):
    req = urllib.request.Request(url, headers={"User-Agent": "SketchBookOSS-Robolectric/1.0"})
    response = urllib.request.urlopen(req, timeout=40)
    if response.status != 200 or not response.geturl().startswith("https://"):
        response.close()
        raise ValueError("Expected a complete HTTPS response")
    return response


def parse_digest(data):
    match = re.fullmatch(rb"([0-9A-Fa-f]{128})(?:[ \t]+[^\r\n]+)?", data.strip())
    if not match:
        raise ValueError("Invalid SHA-512 response")
    return match.group(1).decode("ascii").lower()


def digest(stream, dest=None):
    result = hashlib.sha512()
    size = 0
    for chunk in iter(lambda: stream.read(CHUNK), b""):
        size += len(chunk)
        if size > MAX_BYTES:
            raise ValueError("Oversized SDK")
        result.update(chunk)
        if dest is not None:
            dest.write(chunk)
    return result.hexdigest()


def check_jar(path):
    with zipfile.ZipFile(path) as jar:
        if "android/os/Build.class" not in jar.namelist():
            raise ValueError("Android framework classes missing")


def prepare(folder, version):
    name = "android-all-instrumented-" + version + ".jar"
    jar = folder / name
    checksum = folder / (name + ".sha512")
    if jar.is_file() and checksum.is_file():
        try:
            expected = parse_digest(checksum.read_bytes())
            with jar.open("rb") as stream:
                if digest(stream) != expected:
                    raise ValueError("Checksum mismatch")
            check_jar(jar)
            print("Verified cached", name, flush=True)
            return
        except (ValueError, OSError, zipfile.BadZipFile) as err:
            print("Refreshing", name, err, flush=True)

    suffix = "/org/robolectric/android-all-instrumented/" + version + "/" + name
    expected = None
    for attempt, endpoint in enumerate(CENTRAL * 2):
        if attempt:
            time.sleep(min(2 ** (attempt - 1), 12))
        url = endpoint + suffix
        try:
            print("Fetching", name, "from", endpoint, flush=True)
            if expected is None:
                with request(url + ".sha512") as response:
                    expected = parse_digest(response.read(1024))
            with tempfile.TemporaryDirectory(dir=folder) as temp:
                part = Path(temp) / name
                with request(url) as response, part.open("wb") as out:
                    if digest(response, out) != expected:
                        raise ValueError("SHA-512 mismatch or partial download")
                check_jar(part)
                stamp = Path(temp) / "digest"
                stamp.write_text(expected + "\n", encoding="ascii")
                os.replace(part, jar)
                os.replace(stamp, checksum)
            print("Verified", name, flush=True)
            return
        except (OSError, ValueError, http.client.HTTPException, zipfile.BadZipFile) as err:
            print("SDK fetch failed at", endpoint, str(err), flush=True)
    raise SystemExit("Could not verify " + name + " after six attempts. Tests cannot start.")


def main(folder):
    folder.mkdir(parents=True, exist_ok=True)
    for version in VERSIONS:
        prepare(folder, version)


if __name__ == "__main__":
    main(Path(sys.argv[1]))
