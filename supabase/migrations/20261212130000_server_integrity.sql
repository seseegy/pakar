-- PAKAR: integritas data di server + pencegahan akun Google ganda.
--
-- 1) Waktu persetujuan, waktu selesai bagian, dan waktu selesai kuis diisi server.
-- 2) Skor kuis dihitung server dari answers (kunci 2, 9, 12 = Salah).
-- 3) RPC email_sudah_dipakai: true bila ada user lain dengan email sama,
--    dipakai aplikasi untuk menolak akun Google yang akan membuat pasien ganda.

begin;

-- ---------------------------------------------------------------------------
-- profiles.consent_given_at: waktu server, bukan jam HP
-- ---------------------------------------------------------------------------
create or replace function public.set_consent_server_time()
returns trigger
language plpgsql
set search_path = ''
as $$
begin
  if new.consent_given_at is not null then
    new.consent_given_at = now();
  end if;
  return new;
end;
$$;

drop trigger if exists profiles_consent_server_time on public.profiles;
create trigger profiles_consent_server_time
  before insert on public.profiles
  for each row execute function public.set_consent_server_time();

-- ---------------------------------------------------------------------------
-- learning_progress: completed_at diisi server saat pertama kali selesai;
-- update tidak boleh menimpa waktu selesai pertama.
-- ---------------------------------------------------------------------------
create or replace function public.keep_completed_at()
returns trigger
language plpgsql
set search_path = ''
as $$
begin
  if tg_op = 'INSERT' then
    if new.completed_at is not null then
      new.completed_at = now();
    end if;
    new.last_read_at = now();
  else
    if old.completed_at is not null then
      new.completed_at = old.completed_at;
    elsif new.completed_at is not null then
      new.completed_at = now();
    end if;
    new.last_read_at = now();
  end if;
  return new;
end;
$$;

drop trigger if exists learning_progress_keep_completed on public.learning_progress;
create trigger learning_progress_keep_completed
  before insert or update on public.learning_progress
  for each row execute function public.keep_completed_at();

-- ---------------------------------------------------------------------------
-- quiz_attempts: hitung ulang benar/salah/skor/kategori dari answers.
-- answers: [{item: 1..14, answer: "Benar"|"Salah", correct: bool}, ...]
-- Kunci: item 2, 9, 12 = Salah; sisanya Benar.
-- ---------------------------------------------------------------------------
create or replace function public.hitung_kuis_server()
returns trigger
language plpgsql
set search_path = ''
as $$
declare
  benar int;
  jumlah_item int;
  item_unik int;
begin
  if jsonb_typeof(new.answers) <> 'array' then
    raise exception 'answers harus berupa array';
  end if;

  jumlah_item := jsonb_array_length(new.answers);
  if jumlah_item <> 14 then
    raise exception 'answers harus berisi 14 item';
  end if;

  select count(distinct (a->>'item')::int) into item_unik
  from jsonb_array_elements(new.answers) a;
  if item_unik <> 14 then
    raise exception 'nomor soal harus 1-14 dan unik';
  end if;

  select count(*) into benar
  from jsonb_array_elements(new.answers) a
  where (
      (a->>'item')::int not in (2, 9, 12) and a->>'answer' = 'Benar'
    ) or (
      (a->>'item')::int in (2, 9, 12) and a->>'answer' = 'Salah'
    );

  new.correct_count := benar;
  new.wrong_count := 14 - benar;
  new.score_percent := round(benar * 100.0 / 14)::int;
  new.category := case
    when new.score_percent >= 76 then 'Baik'
    when new.score_percent >= 56 then 'Cukup'
    else 'Kurang'
  end;
  new.completed_at := now();
  return new;
end;
$$;

drop trigger if exists quiz_attempts_hitung_server on public.quiz_attempts;
create trigger quiz_attempts_hitung_server
  before insert on public.quiz_attempts
  for each row execute function public.hitung_kuis_server();

-- ---------------------------------------------------------------------------
-- RPC: apakah email sudah dipakai user lain (untuk mencegah pasien ganda).
-- Hanya boleh dipanggil user yang sudah masuk; membandingkan dengan auth.uid().
-- ---------------------------------------------------------------------------
create or replace function public.email_sudah_dipakai(email text)
returns boolean
language sql
security definer
set search_path = ''
as $$
  select exists (
    select 1 from auth.users u
    where lower(u.email) = lower(coalesce($1, ''))
      and u.id <> coalesce((select auth.uid()), '00000000-0000-0000-0000-000000000000'::uuid)
  );
$$;

revoke all on function public.email_sudah_dipakai(text) from public, anon;
grant execute on function public.email_sudah_dipakai(text) to authenticated;

commit;
