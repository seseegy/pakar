-- PAKAR — Fase A4 plan-perbaikan-audit.md: operasional pemilik.
-- P8 cek versi minimum sederhana: satu baris konfigurasi yang dibaca
-- aplikasi setelah masuk. Pemilik menaikkan min_version_code lewat
-- SQL Editor bila APK lama harus berhenti dipakai; aplikasi hanya
-- menampilkan pemberitahuan, tidak mengunci pasien di tengah belajar.
-- Aplikasi toleran bila migration ini belum diterapkan live.

create table if not exists public.app_config (
    id integer primary key check (id = 1),
    min_version_code integer not null default 1
        check (min_version_code >= 1),
    latest_version_name text,
    update_message text,
    updated_at timestamptz not null default now()
);

insert into public.app_config (id, min_version_code, latest_version_name)
values (1, 1, '1.0.0')
on conflict (id) do nothing;

alter table public.app_config enable row level security;
revoke all on public.app_config from anon, authenticated;
grant select on public.app_config to authenticated;

drop policy if exists app_config_select_authenticated on public.app_config;
create policy app_config_select_authenticated on public.app_config
    for select to authenticated
    using (true);
