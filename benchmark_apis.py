import json
import statistics
import time
import urllib.request
import urllib.error
from concurrent.futures import ThreadPoolExecutor

REST = "http://localhost:8281/api/reservations"
SOAP = "http://localhost:8281/soap"
GRAPHQL = "http://localhost:8281/graphql"

SOAP_BODY = """<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:h="http://emsi.ma/hotel/soap">
  <soapenv:Body>
    <h:listReservationsRequest/>
  </soapenv:Body>
</soapenv:Envelope>"""

GQL_BODY = json.dumps({"query": "{ reservations { id clientNom chambre personnes } }"}).encode()


def call(url, data=None, headers=None, method=None):
    req = urllib.request.Request(url, data=data, headers=headers or {}, method=method)
    start = time.perf_counter()
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            body = r.read()
            status = r.status
    except urllib.error.HTTPError as e:
        body = e.read()
        status = e.code
    except Exception as ex:
        body = str(ex).encode()
        status = -1
    return status, len(body), (time.perf_counter() - start) * 1000


def bench(name, fn, requests=50, concurrency=10):
    with ThreadPoolExecutor(max_workers=concurrency) as pool:
        results = list(pool.map(lambda _: fn(), range(requests)))
    lat = [r[2] for r in results]
    ok = [r for r in results if r[0] == 200]
    row = {
        "target": name,
        "requests": requests,
        "concurrency": concurrency,
        "success": len(ok),
        "errors": len(results) - len(ok),
        "payloadBytes": ok[0][1] if ok else 0,
        "avgMs": round(statistics.mean(lat), 2),
        "p50Ms": round(statistics.median(lat), 2),
        "p95Ms": round(sorted(lat)[int(len(lat) * 0.95) - 1], 2),
        "rps": round(1000 * len(results) / sum(lat), 1),
    }
    print(json.dumps(row, ensure_ascii=False))
    return row


def rest_get():
    return call(REST)


def soap_post():
    return call(SOAP, data=SOAP_BODY.encode(),
                headers={"Content-Type": "text/xml; charset=utf-8", "SOAPAction": ""},
                method="POST")


def graphql_post():
    return call(GRAPHQL, data=GQL_BODY, headers={"Content-Type": "application/json"}, method="POST")


if __name__ == "__main__":
    bench("REST (GET /api/reservations)", rest_get)
    bench("SOAP (listReservations)", soap_post)
    bench("GraphQL (query reservations)", graphql_post)
