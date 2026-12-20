"""Run against the local Firestore Emulator only. No production identity or API key."""
import base64
import json
import time
from http.client import HTTPConnection

PROJECT = "demo-ecodala"
ROOT = "/v1/projects/" + PROJECT + "/databases/(default)/documents/"
run = str(time.time_ns())
alice, bob = "a" + run, "b" + run


def emulator_user(uid):
    # Firebase Emulator Suite accepts unsigned test identities for local rules tests.
    def encode(data):
        return base64.urlsafe_b64encode(json.dumps(data).encode()).decode().rstrip("=")
    now = int(time.time())
    return encode({"alg": "none", "typ": "JWT"}) + "." + encode({
        "sub": uid, "user_id": uid, "aud": PROJECT, "iss": "https://securetoken.google.com/" + PROJECT,
        "iat": now, "exp": now + 600, "auth_time": now, "firebase": {"sign_in_provider": "password"}
    }) + "."


def check(uid, method, path, expected, data=None):
    conn = HTTPConnection("127.0.0.1", 8187, timeout=10)
    headers = {"Content-Type": "application/json"}
    if uid:
        headers["Authorization"] = "Bearer " + emulator_user(uid)
    conn.request(method, ROOT + path, json.dumps(data) if data else None, headers)
    response = conn.getresponse()
    response.read()
    conn.close()
    assert response.status == expected, (method, path, expected, response.status)


def row(points, faculty="SITE", **extra):
    return {"fields": {"points": {"integerValue": str(points)}, "faculty": {"stringValue": faculty}, **extra}}


if __name__ == "__main__":
    path = "leaderboard/" + alice
    check(None, "GET", "leaderboard", 403)
    check(bob, "PATCH", path, 403, row(5))
    check(alice, "PATCH", path, 200, row(0, ""))
    check(alice, "PATCH", path, 200, row(10))
    check(bob, "GET", "leaderboard", 200)
    check(bob, "PATCH", path, 403, row(0))
    check(bob, "DELETE", path, 403)
    check(alice, "PATCH", path, 403, row(-1))
    check(alice, "PATCH", path, 403, row(1, "unknown"))
    check(alice, "PATCH", path, 403, row(1, email={"stringValue": "private"}))
    check(alice, "PATCH", path, 403, {"fields": {"points": {"integerValue": "10"}}})
    check(bob, "GET", "users/" + alice, 403)
    check(bob, "GET", "users/" + alice + "/submissions", 403)
    check(alice, "GET", "users/" + alice + "/submissions", 200)
    check(alice, "PATCH", path, 200, row(0, "KMA"))
    print("15 Firestore Emulator checks passed")

