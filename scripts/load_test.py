#!/usr/bin/env python3
"""
Lab 7 Advanced – load test for the optimization pipeline (no extra packages needed).

Submits N optimization jobs for one scenario through the VROS REST API, waits until every job is
COMPLETED or FAILED, then prints the total time, the throughput and how many jobs each worker
instance solved. Run it once with 1 worker and once with 2-3 workers and compare.

Usage:
    python3 scripts/load_test.py <scenarioId> [jobs]
Environment:
    VROS_URL  default http://localhost:8080
    TOKEN     bearer token (only needed with the prod profile; dev needs none)
"""
import json
import os
import sys
import time
import urllib.request
from collections import Counter

BASE = os.environ.get("VROS_URL", "http://localhost:8080")
TOKEN = os.environ.get("TOKEN")


def call(method, path, body=None):
    request = urllib.request.Request(BASE + path, method=method,
                                     data=json.dumps(body).encode() if body is not None else None)
    request.add_header("Content-Type", "application/json")
    if TOKEN:
        request.add_header("Authorization", "Bearer " + TOKEN)
    with urllib.request.urlopen(request, timeout=10) as response:
        return json.loads(response.read() or b"null")


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(1)
    scenario_id = sys.argv[1]
    count = int(sys.argv[2]) if len(sys.argv) > 2 else 30

    print(f"Submitting {count} jobs for scenario {scenario_id} to {BASE} ...")
    start = time.time()
    job_ids = [call("POST", "/api/optimization/jobs", {"scenarioId": scenario_id, "simulateFailure": False})["id"]
               for _ in range(count)]
    submitted = time.time()
    print(f"  submitted in {submitted - start:.2f} s, waiting for results ...")

    final = {}
    deadline = time.time() + 600
    while len(final) < count and time.time() < deadline:
        for job_id in job_ids:
            if job_id in final:
                continue
            job = call("GET", f"/api/optimization/jobs/{job_id}")
            if job["status"] in ("COMPLETED", "FAILED"):
                final[job_id] = job
        print(f"\r  finished {len(final)}/{count}", end="", flush=True)
        if len(final) < count:
            time.sleep(0.5)
    elapsed = time.time() - start
    print()

    statuses = Counter(job["status"] for job in final.values())
    workers = Counter(job["workerId"] for job in final.values() if job["status"] == "COMPLETED")
    print(f"Total time      : {elapsed:.2f} s for {count} jobs")
    print(f"Throughput      : {count / elapsed:.2f} jobs/s")
    print(f"Statuses        : {dict(statuses)}" + ("" if len(final) == count else f"  ({count - len(final)} still running)"))
    print("Jobs per worker :")
    for worker, solved in workers.most_common():
        print(f"    {worker}: {solved}")


if __name__ == "__main__":
    main()
