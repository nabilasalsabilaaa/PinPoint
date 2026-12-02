import time
import pytest
from conftest import bearer, cleanup_report_if_enableddef test_full_report_lifecycle_user_admin_government(
    api_session, base_url, user_token, admin_token, gov_token
):
    """
    Pengujian API Siklus Laporan Lengkap (FR-05 s.d. FR-24) dengan Auto-Cleanup:
    Laporan otomatis dihapus kembali di blok finally jika CLEANUP_TEST_REPORTS=true
    sehingga dijalankan berkali-kali pun database tetap bersih.
    """
    unique_title = f"[PYTEST] Jalan Berlubang Uji {int(time.time())}"
    report_id = None

    try:
        create_resp = api_session.post(
            f"{base_url}/api/user/reports",
            headers=bearer(user_token),
            json={
                "idKategori": 1,
                "judul": unique_title,
                "deskripsi": "Pengujian otomatis alur lengkap laporan menggunakan pytest.",
                "alamat": "Jl. Perintis Kemerdekaan, Makassar",
                "latitude": -5.1342,
                "longitude": 119.4889,
                "tingkatKeparahan": "Tinggi",
                "photoUrls": [],
            },
            timeout=15,
        )
        assert create_resp.status_code == 200, f"Gagal membuat laporan: {create_resp.text}"
        report_id = create_resp.json().get("id")
        assert report_id is not None

        my_reports_resp = api_session.get(
            f"{base_url}/api/user/reports", headers=bearer(user_token), timeout=10
        )
        assert my_reports_resp.status_code == 200
        assert any(r.get("id") == report_id for r in my_reports_resp.json())

        support_resp = api_session.post(
            f"{base_url}/api/user/reports/{report_id}/support",
            headers=bearer(user_token),
            timeout=10,
        )
        assert support_resp.status_code == 200

        stats_resp = api_session.get(
            f"{base_url}/api/admin/dashboard/stats", headers=bearer(admin_token), timeout=10
        )
        assert stats_resp.status_code == 200

        verify_resp = api_session.post(
            f"{base_url}/api/admin/reports/{report_id}/verify",
            headers=bearer(admin_token),
            timeout=10,
        )
        assert verify_resp.status_code == 200

        process_resp = api_session.post(
            f"{base_url}/api/government/reports/{report_id}/process",
            headers=bearer(gov_token),
            json={"keterangan": "Tim teknis menuju lokasi (pytest)", "photoUrls": []},
            timeout=10,
        )
        assert process_resp.status_code == 200

        complete_resp = api_session.post(
            f"{base_url}/api/government/reports/{report_id}/complete",
            headers=bearer(gov_token),
            json={
                "keterangan": "Perbaikan selesai dilakukan (pytest).",
                "photoUrls": [],
                "sendNotification": True,
            },
            timeout=15,
        )
        assert complete_resp.status_code == 200

        retry_resp = api_session.post(
            f"{base_url}/api/government/reports/{report_id}/complete",
            headers=bearer(gov_token),
            json={"keterangan": "Coba edit ulang", "photoUrls": []},
            timeout=10,
        )
        assert retry_resp.status_code == 400

        notif_resp = api_session.get(
            f"{base_url}/api/user/notifications", headers=bearer(user_token), timeout=10
        )
        assert notif_resp.status_code == 200
        assert any(n.get("idLaporan") == report_id for n in notif_resp.json())

    finally:
        cleanup_report_if_enabled(api_session, base_url, admin_token, report_id)def test_admin_reject_report_with_reason(api_session, base_url, user_token, admin_token):
    """FR-20 & FR-22: Admin menolak laporan disertai alasan (dengan Auto-Cleanup)."""
    report_id = None
    try:
        create_resp = api_session.post(
            f"{base_url}/api/user/reports",
            headers=bearer(user_token),
            json={
                "idKategori": 1,
                "judul": f"[PYTEST] Laporan Ditolak {int(time.time())}",
                "deskripsi": "Pengujian skenario penolakan laporan oleh Admin.",
                "alamat": "Jl. AP Pettarani, Makassar",
                "latitude": -5.155,
                "longitude": 119.436,
                "tingkatKeparahan": "Rendah",
                "photoUrls": [],
            },
            timeout=15,
        )
        assert create_resp.status_code == 200
        report_id = create_resp.json().get("id")

        reject_resp = api_session.post(
            f"{base_url}/api/admin/reports/{report_id}/reject",
            headers=bearer(admin_token),
            json={
                "reasonCategory": ["Foto Tidak Jelas / Buram"],
                "rejectionNote": "Pengujian catatan penolakan otomatis dari pytest.",
            },
            timeout=10,
        )
        assert reject_resp.status_code == 200
    finally:
        cleanup_report_if_enabled(api_session, base_url, admin_token, report_id)
