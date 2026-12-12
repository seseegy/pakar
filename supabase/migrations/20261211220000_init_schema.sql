-- PAKAR: skema awal database Supabase.
-- Isi: tabel, pembatas akses (RLS), dan view rekap untuk dashboard admin.
--
-- Keputusan rancangan (lihat PROJECT.md bagian 4 dan 11):
-- - Tanpa username: pendaftaran hanya nama lengkap, email, kata sandi.
-- - Kuis dikerjakan setelah membaca materi; setiap pengerjaan tercatat sebagai riwayat.
-- - Percobaan kuis tidak dapat diubah atau dihapus dari aplikasi.
-- - Pasien tidak dapat menghapus akunnya dari aplikasi (data penelitian).

-- ==========================================================================
-- Tabel
-- ==========================================================================

create table public.profiles (
  id uuid primary key references auth.users (id) on delete cascade,
  full_name text not null check (char_length(full_name) between 1 and 80),
  role text not null default 'patient' check (role in ('patient', 'admin')),
  onboarding_completed boolean not null default false,
  consent_given_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.profiles is
  'Akun pengguna PAKAR. Peran admin diatur manual oleh pemilik project.';
comment on column public.profiles.consent_given_at is
  'Waktu pasien menyetujui penggunaan data untuk penelitian saat pendaftaran.';

create table public.learning_progress (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles (id) on delete cascade,
  module_id int not null check (module_id between 1 and 4),
  completed_at timestamptz not null default now(),
  created_at timestamptz not null default now(),
  unique (user_id, module_id)
);

comment on table public.learning_progress is
  'Materi yang sudah diselesaikan pasien (satu baris per modul). Unggah saat online.';

create table public.quiz_attempts (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles (id) on delete cascade,
  correct_count int not null check (correct_count between 0 and 14),
  wrong_count int not null check (wrong_count between 0 and 14),
  score_percent int not null check (score_percent between 0 and 100),
  category text not null check (category in ('Baik', 'Cukup', 'Kurang')),
  answers jsonb not null,
  completed_at timestamptz not null,
  created_at timestamptz not null default now(),
  -- Satu pasien hanya punya satu hasil untuk setiap tahap.
  check (correct_count + wrong_count = 14),
  -- Skor dan kategori harus sesuai jumlah jawaban benar.
  check (score_percent = round(correct_count * 100.0 / 14) ::int),
  check (
    (score_percent >= 76 and category = 'Baik')
    or (score_percent between 56 and 75 and category = 'Cukup')
    or (score_percent < 56 and category = 'Kurang')
  )
);

comment on table public.quiz_attempts is
  'Hasil satu kali pengerjaan kuis 14 pernyataan. Tidak dapat diubah atau dihapus dari aplikasi.';

create index learning_progress_user_idx on public.learning_progress (user_id);
create index quiz_attempts_user_idx on public.quiz_attempts (user_id, completed_at desc);

-- ==========================================================================
-- Fungsi bantu
-- ==========================================================================

-- True jika pengguna yang sedang masuk berperan admin.
-- security definer: menghindari RLS berulang pada tabel profiles.
create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select exists (
    select 1 from public.profiles
    where id = auth.uid() and role = 'admin'
  );
$$;

revoke all on function public.is_admin() from public, anon;
grant execute on function public.is_admin() to authenticated, service_role;

-- Mengisi kolom updated_at setiap kali baris diubah.
create or replace function public.set_updated_at()
returns trigger
language plpgsql
set search_path = ''
as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

create trigger profiles_set_updated_at
  before update on public.profiles
  for each row execute function public.set_updated_at();

-- ==========================================================================
-- Hak akses
-- ==========================================================================

-- Hapus hak bawaan, lalu berikan hanya yang diperlukan.
-- Anon (yang belum masuk) tidak punya akses ke tabel data.
revoke all on public.profiles, public.learning_progress, public.quiz_attempts
  from anon, authenticated;

-- profiles: pasien membaca baris sendiri; admin membaca semua.
grant select on public.profiles to authenticated;
-- Hanya kolom ini yang boleh ditulis pasien; role tidak bisa diubah dari aplikasi.
grant insert (id, full_name, onboarding_completed, consent_given_at)
  on public.profiles to authenticated;
grant update (full_name, onboarding_completed, consent_given_at, updated_at)
  on public.profiles to authenticated;

-- progress dan kuis: pasien menambah dan membaca baris sendiri; admin membaca semua.
grant select, insert on public.learning_progress to authenticated;
grant select, insert on public.quiz_attempts to authenticated;

-- ==========================================================================
-- Row Level Security
-- ==========================================================================

alter table public.profiles enable row level security;
alter table public.learning_progress enable row level security;
alter table public.quiz_attempts enable row level security;

-- profiles
create policy profiles_select on public.profiles
  for select to authenticated
  using (id = (select auth.uid()) or public.is_admin());

create policy profiles_insert on public.profiles
  for insert to authenticated
  with check (id = (select auth.uid()));

create policy profiles_update on public.profiles
  for update to authenticated
  using (id = (select auth.uid()))
  with check (id = (select auth.uid()));

-- learning_progress
create policy learning_progress_select on public.learning_progress
  for select to authenticated
  using (user_id = (select auth.uid()) or public.is_admin());

create policy learning_progress_insert on public.learning_progress
  for insert to authenticated
  with check (user_id = (select auth.uid()));

-- quiz_attempts
create policy quiz_attempts_select on public.quiz_attempts
  for select to authenticated
  using (user_id = (select auth.uid()) or public.is_admin());

create policy quiz_attempts_insert on public.quiz_attempts
  for insert to authenticated
  with check (user_id = (select auth.uid()));

-- ==========================================================================
-- View untuk dashboard admin (hanya admin)
-- ==========================================================================

-- View tidak mendukung RLS. Saringan admin ada di dalam view (public.is_admin()),
-- dan hak baca hanya diberikan ke pengguna yang sudah masuk.
-- security_invoker: pembatas akses tabel di bawahnya tetap berlaku.

-- Satu baris per pasien: cocok untuk daftar pasien dan ekspor CSV.
-- Analisis penelitian memakai hasil pengerjaan pertama (kolom first_*).
create view public.admin_patients
with (security_invoker = on) as
select
  p.id,
  p.full_name,
  p.created_at as registered_at,
  p.onboarding_completed,
  p.consent_given_at,
  (
    select count(*)
    from public.learning_progress lp
    where lp.user_id = p.id
  ) as modules_completed,
  (
    select count(*)
    from public.quiz_attempts qa
    where qa.user_id = p.id
  ) as quiz_attempt_count,
  first_attempt.score_percent as first_score,
  first_attempt.category as first_category,
  first_attempt.completed_at as first_quiz_at,
  latest.score_percent as latest_score,
  latest.category as latest_category,
  latest.completed_at as latest_quiz_at
from public.profiles p
left join lateral (
  select qa.score_percent, qa.category, qa.completed_at
  from public.quiz_attempts qa
  where qa.user_id = p.id
  order by qa.completed_at asc, qa.created_at asc
  limit 1
) first_attempt on true
left join lateral (
  select qa.score_percent, qa.category, qa.completed_at
  from public.quiz_attempts qa
  where qa.user_id = p.id
  order by qa.completed_at desc, qa.created_at desc
  limit 1
) latest on true
where p.role = 'patient' and public.is_admin();

-- Ringkasan keseluruhan (satu baris).
create view public.admin_overview
with (security_invoker = on) as
select
  count(*) as total_patients,
  count(a.first_score) as patients_with_quiz,
  count(*) filter (where a.quiz_attempt_count > 1) as patients_repeated,
  round(avg(a.first_score), 1) as average_first_score,
  count(*) filter (where a.first_category = 'Baik') as first_baik,
  count(*) filter (where a.first_category = 'Cukup') as first_cukup,
  count(*) filter (where a.first_category = 'Kurang') as first_kurang
from public.admin_patients a;

-- Jumlah pasien yang menyelesaikan tiap modul.
create view public.admin_module_progress
with (security_invoker = on) as
select
  m.module_id,
  (
    select count(distinct lp.user_id)
    from public.learning_progress lp
    join public.profiles p on p.id = lp.user_id
    where p.role = 'patient' and lp.module_id = m.module_id
  ) as patients_completed,
  (select count(*) from public.profiles where role = 'patient') as total_patients
from generate_series(1, 4) as m(module_id)
where public.is_admin();

revoke all on public.admin_patients, public.admin_overview, public.admin_module_progress
  from anon, authenticated;
grant select on public.admin_patients, public.admin_overview, public.admin_module_progress
  to authenticated, service_role;

-- ==========================================================================
-- Data awal: tidak ada. Akun admin dibuat dengan mendaftar lewat aplikasi,
-- lalu mengubah kolom role menjadi 'admin' di dashboard Supabase.
-- ==========================================================================
