"""Local AVD bridge. No result cache, request logs, upstream redirects or retries."""
import getpass
import http.client
import json
import math
import os
from pathlib import Path
import re
import secrets
import shutil
import sqlite3
import subprocess
import sys
import time
from http.server import BaseHTTPRequestHandler, HTTPServer
from urllib.parse import urlencode

PORT = 18765
SIZE = 10  # Maximum for Places API demo keys, also limited to 5 pages.
MAX_PAGE = 5
# Search phrases, never category identifiers. Require matching returned rubric names.
TOPICS = {
    "recycling": ("Приём вторсырья", r"вторсырь[ея]|вторичн\w* сырь[ея]|макулатур\w*|стеклотар\w*"),
    "battery": ("Приём батареек", r"батаре(?:ек|йки|йка)"),
    "electronics": ("Утилизация электроники", r"электроник\w*|электронн\w* (?:техник|отход)\w*|оргтехник\w*|бытов\w* техник\w*"),
    "plastic": ("Приём пластика", r"пластик\w*|пэт(?: бутыл\w*)?|пластмасс\w*"),
    "paper": ("Приём макулатуры", r"макулатур\w*|бумаг\w*|картон\w*"),
    "glass": ("Приём стеклотары", r"стеклотар\w*|стекл[оа]|стеклобо[йя]"),
    "clothes": ("Приём одежды", r"одежд[аы]|вещ[ией]+"),
    "toilet": ("Общественные туалеты", r"общественн\w* (?:туалет\w*|уборн\w*)"),
    "water": ("Питьевые фонтанчики", r"питьев\w* фонтан\w*|фонтан\w* питьев\w*"),
}


def normalized(value):
    return " ".join(re.sub(r"[^а-я0-9 ]", " ", value.lower().replace("ё", "е")).split())


def matches(topic, name):
    label = normalized(name)
    target = TOPICS[topic][1]
    if topic in ("toilet", "water"):
        return bool(re.fullmatch(target, label))
    action = r"(?:пункт\w* |контейнер\w* (?:для )?)?(?:прием[а]?|сбор[а]?|сдач[аи])"
    if topic == "electronics":
        action += r"|утилизаци[яи]"
    if topic == "clothes":
        action += r"|благотворительн\w* сбор"
    return bool(re.fullmatch(f"(?:{action}) (?:{target})", label))


def parent_candidate(topic, name):
    label = normalized(name)
    if topic == "toilet":
        return label == "туалеты"
    if topic == "water":
        return label == "фонтаны"
    if topic == "clothes":
        return label in ("благотворительные фонды", "благотворительные организации",
                         "пункты приема вещей", "центры социальной помощи населению")
    return label in ("утилизация отходов и переработка вторсырья", "прием вторсырья",
                     "пункты приема вторсырья", "переработка вторсырья")


def named_service(topic, name):
    label = normalized(name)
    if re.search(r"\b(ремонт|продаж\w*|аренд\w*|производств\w*|доставк\w*|магазин\w*|закрыт\w*|не)\b", label):
        return False
    if topic in ("water", "toilet"):
        return bool(re.search(r"\b(?:" + TOPICS[topic][1] + r")\b", label))
    if topic == "recycling":
        return bool(re.search(r"\b(?:прием\w*|сбор\w*|сдач\w*) (?:вторсырья|вторичного сырья|макулатуры|"
                              r"пластика|стеклотары|батареек|стекла|электроники|бумаги|картона)\b", label))
    action = r"прием\w*|сбор\w*|сдач\w*"
    if topic == "electronics":
        action += r"|утилизаци\w*"
    return bool(re.search(r"\b(?:" + action + r") (?:старой |ненужной |использованных |отработанных |б у )?(?:"
                          + TOPICS[topic][1] + r")\b", label))


def ident(item):
    value = str(item.get("id", ""))
    return value if re.fullmatch(r"[1-9][0-9]{0,24}", value) else None


class Failure(Exception):
    pass


def result(data):
    code = data["meta"]["code"]
    if code == 404:
        return {"items": [], "total": 0}
    if code != 200:
        raise Failure(code if code in (400, 401, 403, 429) else 502)
    payload = data["result"]
    if not isinstance(payload["items"], list):
        raise Failure(502)
    return payload


def search(fetch, topic, page, inspect=False):
    regions = fetch("2.0/region/search", q="Алматы")
    ids = {ident(x) for x in regions["items"] if x.get("name") == "Алматы" and ident(x)}
    if len(ids) != 1:
        raise Failure(422)
    region = ids.pop()
    categories = fetch("2.0/catalog/rubric/list", region_id=region, fields="items.rubrics")
    children = [r for group in categories["items"] for r in group.get("rubrics") or []]
    rubrics = {ident(x): x["name"] for x in children
               if ident(x) and (matches(topic, x.get("name", "")) or parent_candidate(topic, x.get("name", "")))}
    info = dict(region=region, categories=rubrics)
    if inspect:
        # Diagnostics for the current request only. No logs or stored snapshots.
        info["related"] = {ident(x): x["name"] for x in children if ident(x) and
            re.search("вторсыр|макулатур|при[её]м.*(вещ|одежд|батар|техник|пласти|стекл)|туалет|фонтан|утилизац.*техник|сбор.*отход",
                      x.get("name", "").lower())}
    if not rubrics:
        return dict(items=[], more=False, unmatched=True, **info)
    # Use one search selector. A broad category is checked against the
    # returned branch rubrics after a geographically constrained text query.
    exact = [uid for uid, name in rubrics.items() if matches(topic, name)]
    options = {"rubric_id": ",".join(sorted(exact))} if exact else {"q": TOPICS[topic][0]}
    places = fetch("3.0/items", region_id=region, **options,
                   fields="items.point,items.rubrics", page=page, page_size=SIZE)
    if inspect:
        info["raw"] = len(places["items"])
    selected = {}
    for item in places["items"]:
        uid = ident(item)
        if not uid or item.get("type") != "branch" or not (item.get("name") or "").strip():
            continue
        point = item.get("point") or {}
        lat, lon = point.get("lat"), point.get("lon")
        if not all(type(v) in (float, int) and math.isfinite(v) for v in (lat, lon)):
            continue
        if not (43.12 <= lat <= 43.38 and 76.75 <= lon <= 77.10):
            continue
        category = next((rubrics[ident(r)] for r in item.get("rubrics") or [] if ident(r) in rubrics), None)
        if category and (matches(topic, category) or named_service(topic, item["name"])):
            selected[uid] = dict(id=uid, name=item["name"], category=category,
                                 address=item.get("address_name"), lat=lat, lon=lon)
    more = page < MAX_PAGE and page * SIZE < places.get("total", 0)
    return dict(items=list(selected.values()), more=more, unmatched=False, **info)


def reserve(db, service, now):
    # Count attempts even on timeout. 31-day rolling window includes month boundaries.
    with db:
        db.execute("BEGIN IMMEDIATE")
        db.execute("CREATE TABLE IF NOT EXISTS attempts(service TEXT, at INTEGER)")
        db.execute("DELETE FROM attempts WHERE at < ?", (now - 31 * 86400,))
        if db.execute("SELECT count(*) FROM attempts WHERE service=?", (service,)).fetchone()[0] >= 900:
            raise Failure(429)
        db.execute("INSERT INTO attempts VALUES (?,?)", (service, now))


def client(key, db):
    def fetch(path, **params):
        if not key:
            raise Failure(503)
        reserve(db, path.replace("/rubric/list", "/rubric/search"), int(time.time()))
        conn = http.client.HTTPSConnection("catalog.api.2gis.com", timeout=8)
        try:
            conn.request("GET", "/" + path + "?" + urlencode(dict(params, key=key)))
            response = conn.getresponse()
            if response.status in (400, 401, 403, 429):
                raise Failure(response.status)
            if response.status not in (200, 404):
                raise Failure(502)
            return result(json.loads(response.read(8_000_000)))
        finally:
            conn.close()
    return fetch


class Handler(BaseHTTPRequestHandler):
    def log_message(self, *_):
        pass

    def do_GET(self):
        self.connection.settimeout(5)
        match = re.fullmatch(r"/places/([a-z]+)/([1-5])", self.path)
        code, body = 400, {}
        token = self.headers.get("Authorization", "")
        if not secrets.compare_digest(token.encode(), self.server.auth):
            code = 401
        elif match and match[1] in TOPICS:
            if time.monotonic() < self.server.ready:
                code = 429
            else:
                self.server.ready = time.monotonic() + 3
                try:
                    body = search(self.server.fetch, match[1], int(match[2]), self.headers.get("X-Inspect") == "1")
                    code = 200
                except Failure as error:
                    code = error.args[0]
                except Exception as exc:
                    if self.headers.get("X-Inspect") == "1":
                        body = {"failure": type(exc).__name__}
                    code = 502
        data = json.dumps(body, allow_nan=False).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json")
        self.send_header("Cache-Control", "no-store")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


class Bridge(HTTPServer):
    def get_request(self):
        sock, addr = super().get_request()
        sock.settimeout(5)
        return sock, addr

    def handle_error(self, *_):
        pass  # Never log request content or tracebacks.


def main():
    adb = shutil.which("adb") or str(Path(os.environ["LOCALAPPDATA"]) / "Android/Sdk/platform-tools/adb.exe")
    def run(*args, **kwargs):
        return subprocess.run([adb, "-e", *args], check=True, **kwargs)
    check = sys.argv[1:] == ["--check"]
    if not check and (sys.argv[1:] or not sys.stdin.isatty()):
        sys.exit("Use an interactive terminal without arguments.")
    key = None if check else getpass.getpass("2GIS demo key (hidden): ").strip()
    if not check and not key:
        sys.exit("Empty key.")
    with Bridge(("127.0.0.1", PORT), Handler) as server:
        token = secrets.token_hex(32)
        server.auth = ("Bearer " + token).encode()
        server.ready = 0
        server.fetch = client(key, sqlite3.connect(Path.home() / ".ecodala-places-counts.db"))
        port = f"tcp:{PORT}"
        run("reverse", "--no-rebind", port, port)
        try:
            run("shell", "-T", "run-as com.ecodala sh -c 'umask 077; cat > cache/places.session'",
                input=token.encode())
            print("EcoDala bridge ready", flush=True)
            if check:
                server.timeout = 90
                server.handle_request()
            else:
                server.serve_forever()
        finally:
            run("reverse", "--remove", port)
            run("shell", "run-as", "com.ecodala", "rm", "-f", "cache/places.session")


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        pass
