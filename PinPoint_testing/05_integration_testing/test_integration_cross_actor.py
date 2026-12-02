import os
import time
import pytest
import requests
from dotenv import load_dotenv

ROOT_TESTING_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
load_dotenv(os.path.join(ROOT_TESTING_DIR, ".env"))

BASE_URL = os.getenv("BASE_URL", "http://localhost:8081").rstrip("/")
CLEANUP_TEST_REPORTS = os.getenv("CLEANUP_TEST_REPORTS", "true").strip().lower() != "false"

ADMIN_EMAIL = os.getenv("ADMIN_EMAIL", "admin123@gmail.com")
ADMIN_PASSWORD = os.getenv("ADMIN_PASSWORD", "")
USER_EMAIL = os.getenv("USER_EMAIL", "salsa@gmail.com")
USER_PASSWORD = os.getenv("USER_PASSWORD", "")
GOV_EMAIL = os.getenv("GOV_EMAIL", "zahra@gmail.com")
GOV_PASSWORD = os.getenv("GOV_PASSWORD", "")def _login(identifier: str, password: str) -> str:
    resp = requests.post(
        f"{BASE_URL}/api/auth/login",
        json={"identifier": identifier, "password": password},
        timeout=10,
    )
    assert resp.status_code == 200, f"Login gagal untuk {identifier}: {resp.text}"
    return resp.json()["token"]def test_cross_module_integration_user_admin_gov_notification():
    """
    Integration Testing Lintas-Modul (Modul User <-> Modul Admin <-> Modul Pemerintah <-> Modul Notifikasi):
    Memastikan perubahan data di satu modul langsung terintegrasi ke modul aktor berikutnya.
    """
    user_jwt = _login(USER_EMAIL, USER_PASSWORD)
    admin_jwt = _login(ADMIN_EMAIL, ADMIN_PASSWORD)
    gov_jwt = _login(GOV_EMAIL, GOV_PASSWORD)

    report_id = None
    try:
        r_create = requests.post(
            f"{BASE_URL}/api/user/reports",
            headers={"Authorization": f"Bearer {user_jwt}"},
            json={
                "idKategori": 1,
                "judul": f"[INTEGRATION] Sinkronisasi Lintas Modul {int(time.time())}",
                "deskripsi": "Uji integrasi data antar-modul User, Admin, dan Pemerintah.",
                "alamat": "Jl. Urip Sumoharjo, Makassar",
                "latitude": -5.1401,
                "longitude": 119.4422,
                "tingkatKeparahan": "Sedang",
                "photoUrls": [],
            },
            timeout=15,
        )
        assert r_create.status_code == 200
        report_id = r_create.json()["id"]

        r_verify = requests.post(
            f"{BASE_URL}/api/admin/reports/{report_id}/verify",
            headers={"Authorization": f"Bearer {admin_jwt}"},
            timeout=10,
        )
        assert r_verify.status_code == 200

        gov_reports = requests.get(
            f"{BASE_URL}/api/government/reports",
            headers={"Authorization": f"Bearer {gov_jwt}"},
            timeout=10,
        ).json()
        assert any(item.get("id") == report_id for item in gov_reports)

        r_complete = requests.post(
            f"{BASE_URL}/api/government/reports/{report_id}/complete",
            headers={"Authorization": f"Bearer {gov_jwt}"},
            json={"keterangan": "Integrasi selesai", "photoUrls": [], "sendNotification": True},
            timeout=15,
        )
        assert r_complete.status_code == 200

        notifs = requests.get(
            f"{BASE_URL}/api/user/notifications",
            headers={"Authorization": f"Bearer {user_jwt}"},
            timeout=10,
        ).json()
        assert any(n.get("idLaporan") == report_id for n in notifs)
    finally:
        if CLEANUP_TEST_REPORTS and report_id is not None:
            requests.delete(
                f"{BASE_URL}/api/admin/reports/{report_id}",
                headers={"Authorization": f"Bearer {admin_jwt}"},
                timeout=10,
            )
