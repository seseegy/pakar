-- PAKAR — Fase A2 plan-perbaikan-audit.md: keutuhan data penelitian.
-- P2 idempoten kuis, P5 consent_version, P3 riwayat perubahan nama,
-- K4 label fase pengerjaan kuis (materi tuntas atau belum saat submit).
-- Aplikasi toleran bila migration ini belum diterapkan live: kiriman
-- tanpa kolom baru diulang dengan skema lama (lihat QuizRepository).

-- ------------------------------------------------------------- P5 consent
alter table public.profiles
    add column if not exists consent_version text
        check (consent_version is null
               or char_length(btrim(consent_version)) between 1 and 40);

-- Profil baru menyimpan versi teks persetujuan dari metadata pendaftaran.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    insert into public.profiles (id, full_name, consent_at, consent_version)
    values (
        new.id,
        coalesce(nullif(btrim(new.raw_user_meta_data ->> 'full_name'), ''),
                 'Pasien PAKAR'),
        case when new.raw_user_meta_data ->> 'consent' = 'true'
             then now() else null end,
        nullif(btrim(new.raw_user_meta_data ->> 'consent_version'), '')
    )
    on conflict (id) do nothing;
    return new;
end;
$$;

-- consent_version sama tidak dapat diubah pasien seperti consent_at.
create or replace function public.guard_profile_update()
returns trigger
language plpgsql
set search_path = public
as $$
begin
    if new.id <> old.id then
        raise exception 'id profil tidak dapat diubah';
    end if;
    if new.role <> old.role
       and auth.uid() is not null
       and not public.is_admin(auth.uid()) then
        raise exception 'role hanya dapat diubah admin/pemilik';
    end if;
    if new.consent_at is distinct from old.consent_at
       and old.consent_at is not null
       and auth.uid() is not null
       and not public.is_admin(auth.uid()) then
        raise exception 'waktu persetujuan tidak dapat diubah';
    end if;
    if new.consent_version is distinct from old.consent_version
       and old.consent_version is not null
       and auth.uid() is not null
       and not public.is_admin(auth.uid()) then
        raise exception 'versi persetujuan tidak dapat diubah';
    end if;
    new.updated_at := now();
    return new;
end;
$$;

-- ------------------------------------------- P3 riwayat perubahan nama
-- Nama tetap boleh diperbaiki pasien (salah ketik), tetapi setiap
-- perubahan tercatat supaya rekap penelitian bisa diaudit.
create table if not exists public.profile_name_history (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.profiles (id) on delete cascade,
    old_name text not null,
    new_name text not null,
    changed_at timestamptz not null default now()
);

create index if not exists profile_name_history_user_idx
    on public.profile_name_history (user_id, changed_at);

create or replace function public.record_name_change()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    if new.full_name is distinct from old.full_name then
        insert into public.profile_name_history (user_id, old_name, new_name)
        values (new.id, old.full_name, new.full_name);
    end if;
    return new;
end;
$$;

drop trigger if exists profiles_record_name_change on public.profiles;
create trigger profiles_record_name_change
    after update of full_name on public.profiles
    for each row execute function public.record_name_change();

alter table public.profile_name_history enable row level security;
revoke all on public.profile_name_history from anon, authenticated;
grant select on public.profile_name_history to authenticated;

drop policy if exists name_history_select_own_or_admin
    on public.profile_name_history;
create policy name_history_select_own_or_admin
    on public.profile_name_history
    for select to authenticated
    using (user_id = auth.uid() or public.is_admin(auth.uid()));

-- --------------------------------- P2 idempoten + K4 label fase kuis
alter table public.quiz_attempts
    add column if not exists client_attempt_id uuid,
    add column if not exists sections_completed_before integer
        check (sections_completed_before is null
               or sections_completed_before between 0 and 17),
    add column if not exists materials_completed_before boolean;

-- Satu pengerjaan dari aplikasi hanya tercatat sekali per pasien,
-- walau kiriman diulang karena koneksi putus di tengah jalan.
create unique index if not exists quiz_attempts_client_attempt_uidx
    on public.quiz_attempts (user_id, client_attempt_id)
    where client_attempt_id is not null;

-- Skor tetap dihitung server; label fase juga dihitung server dari
-- progress saat submit (17 bagian = seluruh materi tuntas), bukan
-- kiriman klien. Skor analisis pengerjaan pertama tidak berubah.
create or replace function public.score_quiz_attempt()
returns trigger
language plpgsql
set search_path = public
as $$
declare
    answer_key constant boolean[] := array[
        true, false, true, true, true, true, true,
        true, false, true, true, false, true, true
    ];
    i integer;
    item jsonb;
begin
    if jsonb_typeof(new.answers) <> 'array'
       or jsonb_array_length(new.answers) <> 14 then
        raise exception 'answers harus array 14 boolean';
    end if;
    new.correct_count := 0;
    for i in 0 .. 13 loop
        item := new.answers -> i;
        if jsonb_typeof(item) <> 'boolean' then
            raise exception 'answers[%] harus boolean', i + 1;
        end if;
        if (item)::boolean = answer_key[i + 1] then
            new.correct_count := new.correct_count + 1;
        end if;
    end loop;
    new.wrong_count := 14 - new.correct_count;
    new.score_percent := round(new.correct_count * 100.0 / 14, 2);
    new.category := case
        when new.score_percent >= 76 then 'Baik'
        when new.score_percent >= 56 then 'Cukup'
        else 'Kurang'
    end;
    if auth.uid() is not null then
        new.user_id := auth.uid();
        new.completed_at := now();
        new.created_at := now();
    end if;
    select count(*) into new.sections_completed_before
    from public.learning_progress
    where user_id = new.user_id and completed;
    new.materials_completed_before :=
        new.sections_completed_before >= 17;
    return new;
end;
$$;

-- View pengerjaan pertama memuat kolom baru untuk rekap K4.
create or replace view public.quiz_first_attempts
with (security_invoker = true) as
select distinct on (user_id)
    id, user_id, correct_count, wrong_count, score_percent, category,
    answers, completed_at, created_at, client_attempt_id,
    sections_completed_before, materials_completed_before
from public.quiz_attempts
order by user_id, created_at, id;

revoke all on public.quiz_first_attempts from anon, authenticated;
grant select on public.quiz_first_attempts to authenticated;
