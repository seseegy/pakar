-- PAKAR revisi: progres per bagian, skor kuis dihitung server,
-- idempoten kuis, consent_version, auth_provider, view admin baru.

alter table public.profiles
  add column consent_version int not null default 1,
  add column auth_provider text not null default 'email'
    check (auth_provider in ('email', 'google'));

grant insert (consent_version, auth_provider) on public.profiles to authenticated;
grant update (consent_version) on public.profiles to authenticated;

alter table public.learning_progress
  add column section_id text;

alter table public.learning_progress
  drop constraint learning_progress_user_id_module_id_key;

alter table public.learning_progress
  alter column section_id set not null,
  add constraint learning_progress_section_valid check (
    (module_id = 1 and section_id in
      ('m1-apa-itu', 'm1-gen-penyebab', 'm1-kualitas-hidup'))
    or (module_id = 2 and section_id in
      ('m2-faktor-risiko', 'm2-faktor-lain', 'm2-tanda-gejala',
       'm2-sadari', 'm2-kapan-konsultasi'))
    or (module_id = 3 and section_id in
      ('m3-pengobatan-utama', 'm3-terapi-hormon-target',
       'm3-jadwal-kontrol', 'm3-komunikasi', 'm3-dukungan-keluarga'))
    or (module_id = 4 and section_id in
      ('m4-pola-makan', 'm4-aktivitas-fisik', 'm4-mengelola-stres',
       'm4-istirahat'))
  ),
  add constraint learning_progress_user_section_key
    unique (user_id, section_id);

comment on table public.learning_progress is
  'Bagian materi yang sudah diselesaikan pasien (satu baris per bagian).';

alter table public.quiz_attempts
  add column client_attempt_id uuid,
  add constraint quiz_attempts_user_client_attempt_key
    unique (user_id, client_attempt_id);

-- Skor dan kategori selalu dihitung ulang dari answers.
-- Kunci: Benar kecuali butir 2, 9, 12 Salah.
create or replace function public.rescore_quiz_attempt()
returns trigger
language plpgsql
set search_path = ''
as $$
declare
  key_answers constant boolean[] := array[
    true, false, true, true, true, true, true,
    true, false, true, true, false, true, true
  ];
  i int;
  correct int := 0;
  item jsonb;
  ans boolean;
begin
  if jsonb_typeof(new.answers) <> 'array'
     or jsonb_array_length(new.answers) <> 14 then
    raise exception 'answers harus array 14';
  end if;
  for i in 1..14 loop
    item := new.answers -> (i - 1);
    if jsonb_typeof(item) = 'boolean' then
      ans := item::text::boolean;
    else
      ans := (item ->> 'answer') = 'Benar';
    end if;
    if ans = key_answers[i] then
      correct := correct + 1;
    end if;
  end loop;
  new.correct_count := correct;
  new.wrong_count := 14 - correct;
  new.score_percent := round(correct * 100.0 / 14)::int;
  new.category := case
    when new.score_percent >= 76 then 'Baik'
    when new.score_percent >= 56 then 'Cukup'
    else 'Kurang'
  end;
  return new;
end;
$$;

create trigger quiz_attempts_rescore
  before insert on public.quiz_attempts
  for each row execute function public.rescore_quiz_attempt();

-- View admin mengikuti progres per bagian.
drop view public.admin_overview;
drop view public.admin_module_progress;
drop view public.admin_patients;

create view public.admin_patients
with (security_invoker = on) as
select
  p.id,
  p.full_name,
  p.created_at as registered_at,
  p.onboarding_completed,
  p.consent_given_at,
  p.consent_version,
  p.auth_provider,
  (
    select count(*) from public.learning_progress lp where lp.user_id = p.id
  ) as sections_completed,
  (
    select count(*) from (values
      ('m1-kualitas-hidup'), ('m2-kapan-konsultasi'),
      ('m3-dukungan-keluarga'), ('m4-istirahat')
    ) as last_section(section_id)
    where exists (
      select 1 from public.learning_progress lp
      where lp.user_id = p.id and lp.section_id = last_section.section_id
    )
  ) as modules_completed,
  (
    select count(*) from public.quiz_attempts qa where qa.user_id = p.id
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
  count(*) filter (where a.first_category = 'Kurang') as first_kurang
from public.admin_patients a;

create view public.admin_module_progress
with (security_invoker = on) as
select
  m.module_id,
  (
    select count(distinct lp.user_id)
    from public.learning_progress lp
    join public.profiles p on p.id = lp.user_id
    where p.role = 'patient'
      and lp.section_id = m.last_section_id
  ) as patients_completed,
  (select count(*) from public.profiles where role = 'patient') as total_patients
from (values
  (1, 'm1-kualitas-hidup'), (2, 'm2-kapan-konsultasi'),
  (3, 'm3-dukungan-keluarga'), (4, 'm4-istirahat')
) as m(module_id, last_section_id)
where public.is_admin();

create view public.admin_section_progress
with (security_invoker = on) as
select
  s.module_id,
  s.section_id,
  (
    select count(distinct lp.user_id)
    from public.learning_progress lp
    join public.profiles p on p.id = lp.user_id
    where p.role = 'patient' and lp.section_id = s.section_id
  ) as patients_completed,
  (select count(*) from public.profiles where role = 'patient') as total_patients
from (values
  (1, 'm1-apa-itu'), (1, 'm1-gen-penyebab'), (1, 'm1-kualitas-hidup'),
  (2, 'm2-faktor-risiko'), (2, 'm2-faktor-lain'), (2, 'm2-tanda-gejala'),
  (2, 'm2-sadari'), (2, 'm2-kapan-konsultasi'),
  (3, 'm3-pengobatan-utama'), (3, 'm3-terapi-hormon-target'),
  (3, 'm3-jadwal-kontrol'), (3, 'm3-komunikasi'),
  (3, 'm3-dukungan-keluarga'),
  (4, 'm4-pola-makan'), (4, 'm4-aktivitas-fisik'),
  (4, 'm4-mengelola-stres'), (4, 'm4-istirahat')
) as s(module_id, section_id)
where public.is_admin();

revoke all on public.admin_patients, public.admin_overview,
  public.admin_module_progress, public.admin_section_progress
  from anon, authenticated;
grant select on public.admin_patients, public.admin_overview,
  public.admin_module_progress, public.admin_section_progress
  to authenticated, service_role;
