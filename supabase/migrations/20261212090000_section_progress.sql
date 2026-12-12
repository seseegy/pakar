-- PAKAR: progres materi per bagian + waktu terakhir dibaca.
--
-- Keputusan pemilik 2026-12-12: progres tidak lagi per modul, tetapi per bagian,
-- supaya waktu selesai tiap bagian tercatat dan dashboard admin bisa menampilkannya.
--
-- Data lama (per modul) dianggap menyelesaikan SELURUH bagian modul itu. Setiap baris
-- lama disalin menjadi satu baris per bagian dengan completed_at yang sama.

begin;

-- ==========================================================================
-- Katalog bagian (statis, mengikuti Materi.kt di aplikasi)
-- ==========================================================================

create table public.module_sections (
  module_id int not null check (module_id between 1 and 4),
  section_id text not null,
  urutan int not null check (urutan >= 1),
  judul text not null,
  primary key (module_id, section_id),
  unique (module_id, urutan)
);

comment on table public.module_sections is
  'Daftar bagian tiap modul materi. Menjadi acuan progres per bagian dan dashboard admin.';

insert into public.module_sections (module_id, section_id, urutan, judul) values
  (1, 'm1_p1', 1, 'Apa itu kanker payudara?'),
  (1, 'm1_p2', 2, 'Bagaimana Dampak Kanker Payudara terhadap Kualitas Hidup Pasien?'),
  (2, 'm2_p1', 1, 'Apa Saja Faktor Risiko Kanker Payudara?'),
  (2, 'm2_p2', 2, 'Tanda dan gejala'),
  (2, 'm2_p3', 3, 'Pemeriksaan Payudara Sendiri (SADARI)'),
  (2, 'm2_p4', 4, 'Kapan perlu konsultasi'),
  (3, 'm3_p1', 1, 'Pengantar Perawatan dan Dukungan'),
  (3, 'm3_p2', 2, 'Jenis pengobatan'),
  (3, 'm3_p3', 3, 'Jadwal pengobatan dan kontrol rutin'),
  (3, 'm3_p4', 4, 'Komunikasi dengan tenaga kesehatan'),
  (4, 'm4_p1', 1, 'Pola makan yang sehat'),
  (4, 'm4_p2', 2, 'Aktivitas fisik'),
  (4, 'm4_p3', 3, 'Mengelola stress'),
  (4, 'm4_p4', 4, 'Istirahat yang cukup');

alter table public.module_sections enable row level security;

create policy module_sections_select on public.module_sections
  for select to authenticated
  using (true);

revoke all on public.module_sections from anon, authenticated;
grant select on public.module_sections to authenticated;

-- ==========================================================================
-- learning_progress: tambah section_id dan last_read_at
-- ==========================================================================

alter table public.learning_progress
  add column section_id text,
  add column last_read_at timestamptz;

-- Kunci lama (satu baris per modul) harus dilepas sebelum menyalin satu baris per bagian.
alter table public.learning_progress
  drop constraint learning_progress_user_id_module_id_key;

-- Baris lama = modul selesai. Salin ke seluruh bagian modul itu.
insert into public.learning_progress (user_id, module_id, section_id, completed_at, last_read_at, created_at)
select lp.user_id, lp.module_id, ms.section_id, lp.completed_at, lp.completed_at, lp.created_at
from public.learning_progress lp
join public.module_sections ms on ms.module_id = lp.module_id
where lp.section_id is null;

delete from public.learning_progress where section_id is null;

-- Bagian boleh tercatat dibaca tanpa langsung selesai (completed_at null).
-- Default now() juga dilepas supaya baris "dibaca" tidak otomatis dianggap selesai.
alter table public.learning_progress alter column completed_at drop not null;
alter table public.learning_progress alter column completed_at drop default;
update public.learning_progress
  set last_read_at = coalesce(completed_at, created_at)
  where last_read_at is null;
alter table public.learning_progress alter column last_read_at set default now();
alter table public.learning_progress alter column last_read_at set not null;
alter table public.learning_progress alter column section_id set not null;

alter table public.learning_progress
  add constraint learning_progress_user_module_section_key unique (user_id, module_id, section_id);
alter table public.learning_progress
  add constraint learning_progress_section_fk foreign key (module_id, section_id)
  references public.module_sections (module_id, section_id);

comment on column public.learning_progress.section_id is
  'Id bagian stabil, mis. m2_p3. Satu baris per pasien per bagian.';
comment on column public.learning_progress.completed_at is
  'Waktu bagian ditandai selesai; null bila baru dibaca.';
comment on column public.learning_progress.last_read_at is
  'Waktu terakhir bagian dibuka/dibaca.';

-- Waktu selesai pertama tidak boleh ditimpa (menjaga data penelitian).
create or replace function public.keep_completed_at()
returns trigger
language plpgsql
set search_path = ''
as $$
begin
  if old.completed_at is not null then
    new.completed_at = old.completed_at;
  end if;
  new.last_read_at = now();
  return new;
end;
$$;

create trigger learning_progress_keep_completed
  before update on public.learning_progress
  for each row execute function public.keep_completed_at();

-- Pasien boleh memperbarui barisnya sendiri (untuk menandai selesai/dibaca).
create policy learning_progress_update on public.learning_progress
  for update to authenticated
  using (user_id = (select auth.uid()))
  with check (user_id = (select auth.uid()));

grant update (completed_at, last_read_at) on public.learning_progress to authenticated;

-- ==========================================================================
-- View dashboard admin: hitung per bagian, tetap tampilkan ringkasan modul
-- ==========================================================================

drop view if exists public.admin_overview;
drop view if exists public.admin_module_progress;
drop view if exists public.admin_patients;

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
    from (
      select ms.module_id
      from public.module_sections ms
      group by ms.module_id
      having count(*) = (
        select count(*)
        from public.learning_progress lp
        where lp.user_id = p.id
          and lp.module_id = ms.module_id
          and lp.completed_at is not null
      )
    ) selesai
  ) as modules_completed,
  (
    select count(*)
    from public.learning_progress lp
    where lp.user_id = p.id and lp.completed_at is not null
  ) as sections_completed,
  (
    select max(lp.last_read_at)
    from public.learning_progress lp
    where lp.user_id = p.id
  ) as last_read_at,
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

create view public.admin_overview
with (security_invoker = on) as
select
  count(*) as total_patients,
  count(a.first_score) as patients_with_quiz,
  count(*) filter (where a.quiz_attempt_count > 1) as patients_repeated,
  round(avg(a.first_score), 1) as average_first_score,
  count(*) filter (where a.first_category = 'Baik') as first_baik,
  count(*) filter (where a.first_category = 'Cukup') as first_cukup,
  count(*) filter (where a.first_category = 'Kurang') as first_kurang,
  coalesce(sum(a.sections_completed), 0)::int as sections_completed
from public.admin_patients a;

create view public.admin_module_progress
with (security_invoker = on) as
select
  m.module_id,
  (
    select count(*)
    from public.module_sections ms
    where ms.module_id = m.module_id
  ) as sections_total,
  (
    select count(*)
    from public.learning_progress lp
    join public.profiles p on p.id = lp.user_id
    where p.role = 'patient'
      and lp.module_id = m.module_id
      and lp.completed_at is not null
  ) as sections_completed,
  (
    select count(distinct lp.user_id)
    from public.learning_progress lp
    join public.profiles p on p.id = lp.user_id
    where p.role = 'patient'
      and lp.module_id = m.module_id
      and lp.completed_at is not null
      and (
        select count(*)
        from public.learning_progress x
        where x.user_id = lp.user_id
          and x.module_id = m.module_id
          and x.completed_at is not null
      ) = (
        select count(*)
        from public.module_sections ms
        where ms.module_id = m.module_id
      )
  ) as patients_completed,
  (select count(*) from public.profiles where role = 'patient') as total_patients
from generate_series(1, 4) as m(module_id)
where public.is_admin();

revoke all on public.admin_patients, public.admin_overview, public.admin_module_progress
  from anon, authenticated;
grant select on public.admin_patients, public.admin_overview, public.admin_module_progress
  to authenticated, service_role;

commit;
