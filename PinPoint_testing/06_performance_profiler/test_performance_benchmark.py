import os
import statistics
import time
from concurrent.futures import ThreadPoolExecutor
import requests
from dotenv import load_dotenv

ROOT_TESTING_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
load_dotenv(os.path.join(ROOT_TESTING_DIR, ".env"))

BASE_URL = os.getenv("BASE_URL", "http://localhost:8081").rstrip("/")def test_map_endpoint_average_latency_under_3s_NFR01():
    """NFR-01: Rata-rata waktu muat titik peta dari 5 request beruntun harus < 3 detik."""
    latencies = []
    for _ in range(5):
        t0 = time.perf_counter()
        resp = requests.get(f"{BASE_URL}/api/user/reports/map", timeout=10)
        latencies.append(time.perf_counter() - t0)
        assert resp.status_code == 200

    avg_sec = statistics.mean(latencies)
    assert avg_sec < 3.0, f"Rata-rata respons peta {avg_sec:.3f}s melebihi batas 3.0s"def test_concurrent_api_requests_stability_NFR03():
    """NFR-03: Backend mampu melayani 30 request paralel tanpa kegagalan (status 200)."""
    def hit_categories(_):
        t0 = time.perf_counter()
        r = requests.get(f"{BASE_URL}/api/categories", timeout=10)
        return r.status_code, (time.perf_counter() - t0)

    with ThreadPoolExecutor(max_workers=15) as pool:
        results = list(pool.map(hit_categories, range(30)))

    statuses = [code for code, _ in results]
    times = [sec for _, sec in results]
    assert all(code == 200 for code in statuses), f"Ada request paralel gagal: {statuses}"
    assert max(times) < 5.0, f"Waktu maksimum request paralel terlalu tinggi: {max(times):.2f}s"
