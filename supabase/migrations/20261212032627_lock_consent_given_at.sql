-- Waktu persetujuan (consent_given_at) hanya diisi sekali saat profil dibuat.
-- Pasien tidak boleh mengubahnya setelah itu, agar catatan persetujuan penelitian utuh.
-- Kolom lain yang boleh diubah pasien tetap: full_name, onboarding_completed, updated_at.
revoke update (consent_given_at) on public.profiles from authenticated;
