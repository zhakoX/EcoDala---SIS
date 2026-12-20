"""One-time EcoDala seed. Default: read only. Use --apply after publishing rules."""
import argparse
import json
import os
import re
import subprocess
from http.client import HTTPSConnection
from pathlib import Path
from urllib.parse import urlencode

PROJECT = "ecodala-70d79"
ROOT = Path(__file__).resolve().parents[1]
BASE = "/v1/projects/" + PROJECT + "/databases/(default)/documents"
FACULTIES = {"SITE", "BS", "KMA", "ISE"}


def request(host, path, data=None, token=None):
    connection = HTTPSConnection(host, timeout=25)
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    try:
        connection.request("POST" if data is not None else "GET", path,
                           json.dumps(data) if data is not None else None, headers)
        response = connection.getresponse()
        body = response.read()
        if response.status != 200:
            raise RuntimeError(f"{host}: HTTP {response.status}")
        return json.loads(body)
    finally:
        connection.close()


def submissions(uid, token):
    page = ""
    while True:
        params = [("mask.fieldPaths", key) for key in ("type", "unit", "quantity", "createdAt")]
        if page:
            params.append(("pageToken", page))
        docs = request("firestore.googleapis.com", BASE + "/users/" + uid + "/submissions?" +
                       urlencode(params), token=token)
        for doc in docs.get("documents", []):
            fields = doc["fields"]
            yield (fields["type"]["stringValue"], fields["quantity"]["integerValue"],
                   fields["unit"]["stringValue"], fields["createdAt"]["timestampValue"])
        page = docs.get("nextPageToken")
        if not page:
            break


def totals(count, rows):
    java_home = Path(os.environ.get("JAVA_HOME", "C:/Program Files/Android/Android Studio/jbr"))
    classes = ROOT / "app/build/tmp/kotlin-classes/debug"
    cache = Path(os.getenv("GRADLE_USER_HOME", Path.home() / ".gradle"))
    libs = cache / "caches/modules-2/files-2.1/org.jetbrains.kotlin/kotlin-stdlib"
    stdlib = sorted(libs.glob("*/*/kotlin-stdlib-[0-9]*.jar"))
    stdlib = [p for p in stdlib if re.fullmatch(r"kotlin-stdlib-[0-9.]+[.]jar", p.name)]
    if not stdlib or not (classes / "com/ecodala/core/domain/model/RecyclingProgress.class").exists():
        raise RuntimeError("Run gradlew.bat :app:compileDebugKotlin first")
    result = subprocess.run([str(java_home / "bin/java.exe"), "-cp", os.pathsep.join(map(str, [classes, stdlib[-1]])),
                             str(ROOT / "tools/RankScore.java"), str(count)], text=True, capture_output=True,
                            input="".join(" ".join(row) + "\n" for row in rows), timeout=60)
    if result.returncode:
        raise RuntimeError("Domain calculation failed")
    scores = list(map(int, result.stdout.splitlines()))
    if len(scores) != count or any(value < 0 for value in scores):
        raise RuntimeError("Invalid results")
    return scores


def main(apply):
    config = json.loads((ROOT / "app/google-services.json").read_text(encoding="utf-8-sig"))
    if config["project_info"]["project_id"] != PROJECT:
        raise RuntimeError("Wrong project")
    client = next(c for c in config["client"] if c["client_info"]["android_client_info"]["package_name"] == "com.ecodala")
    key = client["api_key"][0]["current_key"]
    private = Path(os.environ["LOCALAPPDATA"]) / "EcoDalaDemo" / PROJECT / "accounts-private.json"
    accounts = json.loads(private.read_text(encoding="utf-8-sig"))
    if len(accounts) != 10 or len({a["uid"] for a in accounts}) != 10:
        raise RuntimeError("Expected ten distinct existing accounts")
    sessions, rows = [], []
    for i, account in enumerate(accounts):
        if account["faculty"] not in FACULTIES or not re.fullmatch("[a-zA-Z0-9_-]{1,128}", account["uid"]):
            raise RuntimeError("Unknown account metadata")
        session = request("identitytoolkit.googleapis.com", "/v1/accounts:signInWithPassword?" +
                          urlencode({"key": key}), {"email": account["email"], "password": account["password"],
                                                    "returnSecureToken": True})
        uid, token = session["localId"], session["idToken"]
        if uid != account["uid"]:
            raise RuntimeError("UID mismatch")
        sessions.append((uid, token, account["faculty"]))
        rows.extend((str(i), *entry) for entry in submissions(uid, token))
    scores = totals(len(accounts), rows)
    print(f"Verified {len(scores)} accounts, {len(rows)} submissions. Domain calculation OK.")
    if not apply:
        print("Read only. Nothing published.")
        return
    if len(rows) != 29:
        raise RuntimeError("History changed since initial inventory. Check before seeding.")
    for (uid, token, faculty), score in zip(sessions, scores):
        # The only public data are the total and faculty. Keep later in-app choices.
        path = BASE + "/leaderboard/" + uid
        name = path.removeprefix("/v1/")
        read = request("firestore.googleapis.com", BASE + ":batchGet", {"documents": [name]}, token)[0]
        old = read.get("found")
        if old:
            faculty = old["fields"]["faculty"]["stringValue"] or faculty
        fields = {"points": {"integerValue": str(score)}, "faculty": {"stringValue": faculty}}
        if old and old["fields"] == fields:
            continue
        condition = {"updateTime": old["updateTime"]} if old else {"exists": False}
        request("firestore.googleapis.com", BASE + ":commit", {"writes": [
            {"update": {"name": name, "fields": fields}, "currentDocument": condition}]}, token)
    print("Verified or updated all ten public documents.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--apply", action="store_true")
    try:
        main(parser.parse_args().apply)
    except RuntimeError as error:
        raise SystemExit(str(error)) from None
    except Exception as error:
        raise SystemExit("Sync stopped: " + type(error).__name__) from None

