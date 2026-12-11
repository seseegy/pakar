-- PAKAR — skema awal (Fase 1 plan.md)
--
-- Data yang dikumpulkan hanya: nama, email (di auth.users), waktu selesai
-- bagian/modul, jawaban dan skor kuis. Tidak ada kolom data pribadi lain.
-- Skor dan kategori kuis selalu dihitung ulang server dari answers;
-- nilai kiriman klien diabaikan (menutup lubang pemalsuan skor versi lama).
-- Kunci kuis dari dokumen revisi: Benar untuk semua item kecuali
-- item 2, 9, 12 yang kuncinya Salah. Kategori: Baik >= 76, Cukup >= 56,
-- Kurang < 56. answers adalah array JSON 14 boolean (true = dijawab Benar).

create extension if not exists pgcrypto;

-- ---------------------------------------------------------------- profiles
create table public.profiles (
    id uuid primary key references auth.users (id) on delete cascade,
    full_name text not null
        check (char_length(btrim(full_name)) between 1 and 100),
    role text not null default 'patient'
        check (role in ('patient', 'admin')),
    onboarding_completed boolean not null default false,
    consent_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index profiles_role_idx on public.profiles (role);

-- -------------------------------------------------------- learning_progress
-- Satu baris per bagian materi yang pernah disentuh pasien.
-- Modul selesai saat seluruh bagiannya completed; waktu selesai modul adalah
-- max(completed_at) bagian-bagiannya (lihat queries/rekap.sql). Daftar
-- option_id yang sah dikunci constraint lanjutan di Fase 3 saat PakarContent
-- final, supaya id bagian dan isi aplikasi tidak bisa berbeda.
create table public.learning_progress (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.profiles (id) on delete cascade,
    module_id integer not null check (module_id between 1 and 4),
    option_id text not null
        check (char_length(btrim(option_id)) between 1 and 80),
    completed boolean not null default false,
    completed_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (user_id, option_id),
    check ((completed and completed_at is not null)
        or (not completed and completed_at is null))
);

create index learning_progress_user_module_idx
    on public.learning_progress (user_id, module_id);

-- ------------------------------------------------------------ quiz_attempts
-- Tambah-saja dari aplikasi: tidak ada policy/grant update dan delete.
-- Pengerjaan pertama tiap pasien adalah skor analisis penelitian;
-- pengerjaan berikutnya riwayat belajar (lihat view quiz_first_attempts).
create table public.quiz_attempts (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.profiles (id) on delete cascade,
    correct_count integer not null check (correct_count between 0 and 14),
    wrong_count integer not null check (wrong_count between 0 and 14),
    score_percent numeric(5, 2) not null
        check (score_percent between 0 and 100),
    category text not null check (category in ('Baik', 'Cukup', 'Kurang')),
    answers jsonb not null,
    completed_at timestamptz not null default now(),
    created_at timestamptz not null default now(),
    check (correct_count + wrong_count = 14),
    check (jsonb_typeof(answers) = 'array'
        and jsonb_array_length(answers) = 14)
);

create index quiz_attempts_user_created_idx
    on public.quiz_attempts (user_id, created_at, id);

-- ------------------------------------------------------------------ helper
-- security definer supaya policy profiles tidak rekursif.
create or replace function public.is_admin(uid uuid)
returns boolean
language sql
stable
security definer
set search_path = public
as $$
    select exists (
        select 1 from public.profiles
        where id = uid and role = 'admin'
    );
$$;

revoke all on function public.is_admin(uuid) from public, anon;
grant execute on function public.is_admin(uuid) to authenticated;

create or replace function public.touch_updated_at()
returns trigger
language plpgsql
set search_path = public
as $$
begin
    new.updated_at := now();
    return new;
end;
$$;

-- Pasien tidak boleh mengubah role atau id-nya sendiri. Admin dan jalur
-- dashboard pemilik (auth.uid() null, mis. SQL Editor/service role) boleh,
-- karena penetapan admin memang manual oleh pemilik project.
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
    new.updated_at := now();
    return new;
end;
$$;

create trigger profiles_guard_update
    before update on public.profiles
    for each row execute function public.guard_profile_update();

-- Profil dibuat server saat akun auth dibuat, dari metadata pendaftaran
-- (full_name, consent). consent_at memakai waktu server, bukan kiriman klien.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    insert into public.profiles (id, full_name, consent_at)
    values (
        new.id,
        coalesce(nullif(btrim(new.raw_user_meta_data ->> 'full_name'), ''),
                 'Pasien PAKAR'),
        case when new.raw_user_meta_data ->> 'consent' = 'true'
             then now() else null end
    )
    on conflict (id) do nothing;
    return new;
end;
$$;

create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function public.handle_new_user();

-- completed_at pertama dipertahankan saat bagian ditandai selesai lagi,
-- supaya waktu selesai modul adalah waktu penyelesaian yang sebenarnya.
create or replace function public.guard_learning_progress()
returns trigger
language plpgsql
set search_path = public
as $$
begin
    if tg_op = 'UPDATE' then
        if new.user_id <> old.user_id or new.option_id <> old.option_id then
            raise exception 'pemilik dan bagian progress tidak dapat diubah';
        end if;
        if new.completed and old.completed then
            new.completed_at := old.completed_at;
        elsif new.completed then
            new.completed_at := now();
        else
            new.completed_at := null;
        end if;
    elsif new.completed then
        new.completed_at := now();
    else
        new.completed_at := null;
    end if;
    new.updated_at := now();
    return new;
end;
$$;

create trigger learning_progress_guard
    before insert or update on public.learning_progress
    for each row execute function public.guard_learning_progress();

-- Skor dihitung server. Kunci: item 2, 9, 12 = Salah (false), sisanya Benar.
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
    return new;
end;
$$;

create trigger quiz_attempts_score
    before insert on public.quiz_attempts
    for each row execute function public.score_quiz_attempt();

-- Pertahanan berlapis di luar RLS: sesi aplikasi tidak bisa mengubah atau
-- menghapus pengerjaan kuis. Jalur pemilik (auth.uid() null) tetap bisa,
-- misalnya untuk permintaan hapus data pasien.
create or replace function public.guard_quiz_attempt_mutation()
returns trigger
language plpgsql
set search_path = public
as $$
begin
    if auth.uid() is not null then
        raise exception 'pengerjaan kuis tidak dapat diubah atau dihapus';
    end if;
    if tg_op = 'DELETE' then
        return old;
    end if;
    return new;
end;
$$;

create trigger quiz_attempts_no_mutation
    before update or delete on public.quiz_attempts
    for each row execute function public.guard_quiz_attempt_mutation();

-- ------------------------------------------------- pengerjaan pertama (analisis)
create view public.quiz_first_attempts
with (security_invoker = true) as
select distinct on (user_id)
    id, user_id, correct_count, wrong_count, score_percent, category,
    answers, completed_at, created_at
from public.quiz_attempts
order by user_id, created_at, id;

-- ---------------------------------------------------------------------- RLS
alter table public.profiles enable row level security;
alter table public.learning_progress enable row level security;
alter table public.quiz_attempts enable row level security;

revoke all on public.profiles, public.learning_progress,
    public.quiz_attempts, public.quiz_first_attempts from anon, authenticated;

grant select, insert, update on public.profiles to authenticated;
grant select, insert, update on public.learning_progress to authenticated;
grant select, insert on public.quiz_attempts to authenticated;
grant select on public.quiz_first_attempts to authenticated;

-- profiles: pasien hanya barisnya; admin membaca semua; daftar hanya
-- sebagai pasien (role admin tidak bisa diambil sendiri).
create policy profiles_select_own_or_admin on public.profiles
    for select to authenticated
    using (id = auth.uid() or public.is_admin(auth.uid()));

create policy profiles_insert_own_patient on public.profiles
    for insert to authenticated
    with check (id = auth.uid() and role = 'patient');

create policy profiles_update_own_or_admin on public.profiles
    for update to authenticated
    using (id = auth.uid() or public.is_admin(auth.uid()))
    with check (id = auth.uid() or public.is_admin(auth.uid()));

-- learning_progress: pasien membaca/menulis miliknya; admin hanya membaca.
create policy progress_select_own_or_admin on public.learning_progress
    for select to authenticated
    using (user_id = auth.uid() or public.is_admin(auth.uid()));

create policy progress_insert_own on public.learning_progress
    for insert to authenticated
    with check (user_id = auth.uid());

create policy progress_update_own on public.learning_progress
    for update to authenticated
    using (user_id = auth.uid())
    with check (user_id = auth.uid());

-- quiz_attempts: pasien membaca/menambah miliknya; admin hanya membaca.
create policy quiz_select_own_or_admin on public.quiz_attempts
    for select to authenticated
    using (user_id = auth.uid() or public.is_admin(auth.uid()));

create policy quiz_insert_own on public.quiz_attempts
    for insert to authenticated
    with check (user_id = auth.uid());
