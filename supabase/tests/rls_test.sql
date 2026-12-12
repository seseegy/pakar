-- Tes RLS + skor server PAKAR. Dijalankan CI setelah ci_stub.sql dan
-- migration, dengan ON_ERROR_STOP=1. Setiap kegagalan menghentikan tes.
\set ON_ERROR_STOP on

-- Pengguna uji: A, B (pasien), C (admin). Profil dibuat trigger auth.
insert into auth.users (id, email, raw_user_meta_data) values
    ('11111111-1111-1111-1111-111111111111', 'a@example.invalid',
     '{"full_name":"Pasien A","consent":"true"}'),
    ('22222222-2222-2222-2222-222222222222', 'b@example.invalid',
     '{"full_name":"Pasien B","consent":"true"}'),
    ('33333333-3333-3333-3333-333333333333', 'admin@example.invalid',
     '{"full_name":"Admin Contoh","consent":"true"}');

update public.profiles set role = 'admin'
where id = '33333333-3333-3333-3333-333333333333';

do $$
begin
    if (select count(*) from public.profiles) <> 3 then
        raise exception 'trigger profil gagal: % baris',
            (select count(*) from public.profiles);
    end if;
    if exists (select 1 from public.profiles where consent_at is null) then
        raise exception 'consent_at harus terisi waktu server';
    end if;
end;
$$;

-- ------------------------------------------------------------- sebagai A
set role authenticated;
set test.uid = '11111111-1111-1111-1111-111111111111';

do $$
begin
    if (select count(*) from public.profiles) <> 1 then
        raise exception 'A harus hanya melihat profilnya sendiri';
    end if;
    begin
        update public.profiles set role = 'admin'
        where id = '11111111-1111-1111-1111-111111111111';
        raise exception 'A berhasil menaikkan role sendiri';
    exception when others then
        if sqlerrm like 'A berhasil%' then raise; end if;
    end;
end;
$$;

insert into public.learning_progress (user_id, module_id, option_id, completed)
values ('11111111-1111-1111-1111-111111111111', 1, 'm1-apa-itu', true);

do $$
declare
    first_completed timestamptz;
begin
    select completed_at into first_completed from public.learning_progress
    where option_id = 'm1-apa-itu';
    if first_completed is null then
        raise exception 'completed_at tidak terisi server';
    end if;
    -- Tandai selesai lagi: waktu pertama dipertahankan.
    update public.learning_progress set completed = true
    where option_id = 'm1-apa-itu';
    if (select completed_at from public.learning_progress
        where option_id = 'm1-apa-itu') <> first_completed then
        raise exception 'completed_at pertama tidak dipertahankan';
    end if;
    -- Progress untuk pasien lain ditolak RLS.
    begin
        insert into public.learning_progress
            (user_id, module_id, option_id, completed)
        values ('22222222-2222-2222-2222-222222222222', 1, 'm1-apa-itu', true);
        raise exception 'A berhasil menulis progress B';
    exception when others then
        if sqlerrm like 'A berhasil%' then raise; end if;
    end;
end;
$$;

-- Skor palsu dari klien dikoreksi server: semua Benar = 11 benar (item
-- 2, 9, 12 kuncinya Salah) = 78,57% Baik, bukan 14/100 kiriman klien.
insert into public.quiz_attempts
    (user_id, correct_count, wrong_count, score_percent, category, answers)
values ('11111111-1111-1111-1111-111111111111', 14, 0, 100, 'Baik',
        '[true,true,true,true,true,true,true,true,true,true,true,true,true,true]');

-- Pengerjaan kedua semua Salah = 3 benar = 21,43% Kurang.
insert into public.quiz_attempts
    (user_id, correct_count, wrong_count, score_percent, category, answers)
values ('11111111-1111-1111-1111-111111111111', 14, 0, 100, 'Baik',
        '[false,false,false,false,false,false,false,false,false,false,false,false,false,false]');

do $$
declare
    first_row public.quiz_attempts%rowtype;
begin
    select * into first_row from public.quiz_first_attempts
    where user_id = '11111111-1111-1111-1111-111111111111';
    if first_row.correct_count <> 11 or first_row.wrong_count <> 3
       or first_row.score_percent <> 78.57 or first_row.category <> 'Baik' then
        raise exception 'skor pengerjaan pertama salah: % % % %',
            first_row.correct_count, first_row.wrong_count,
            first_row.score_percent, first_row.category;
    end if;
    if (select count(*) from public.quiz_attempts) <> 2 then
        raise exception 'A harus melihat 2 pengerjaannya';
    end if;
    -- Kuis tidak bisa diubah/dihapus dari sesi aplikasi.
    begin
        update public.quiz_attempts set correct_count = 14;
        raise exception 'A berhasil mengubah pengerjaan kuis';
    exception when others then
        if sqlerrm like 'A berhasil%' then raise; end if;
    end;
    begin
        delete from public.quiz_attempts;
        raise exception 'A berhasil menghapus pengerjaan kuis';
    exception when others then
        if sqlerrm like 'A berhasil%' then raise; end if;
    end;
    -- Answers tidak sah ditolak.
    begin
        insert into public.quiz_attempts
            (user_id, correct_count, wrong_count, score_percent, category, answers)
        values ('11111111-1111-1111-1111-111111111111', 0, 14, 0, 'Kurang',
                '[true,true]');
        raise exception 'answers 2 item diterima';
    exception when others then
        if sqlerrm like 'answers 2%' then raise; end if;
    end;
    begin
        insert into public.quiz_attempts
            (user_id, correct_count, wrong_count, score_percent, category, answers)
        values ('11111111-1111-1111-1111-111111111111', 0, 14, 0, 'Kurang',
                '[1,1,1,1,1,1,1,1,1,1,1,1,1,1]');
        raise exception 'answers non-boolean diterima';
    exception when others then
        if sqlerrm like 'answers non%' then raise; end if;
    end;
end;
$$;

-- ------------------------------------------------------------- sebagai B
set test.uid = '22222222-2222-2222-2222-222222222222';

do $$
begin
    if (select count(*) from public.profiles) <> 1
       or (select count(*) from public.learning_progress) <> 0
       or (select count(*) from public.quiz_attempts) <> 0 then
        raise exception 'B dapat melihat data A';
    end if;
end;
$$;

-- Batas kategori: 8 benar = 57,14 Cukup; 7 benar = 50,00 Kurang;
-- 10 benar = 71,43 Cukup. Jawaban dibangun dari kunci: n item pertama
-- dijawab sesuai kunci, sisanya dibalik.
insert into public.quiz_attempts
    (user_id, correct_count, wrong_count, score_percent, category, answers)
values ('22222222-2222-2222-2222-222222222222', 0, 14, 0, 'Kurang',
        '[true,false,true,true,true,true,true,true,true,false,false,true,false,false]');

do $$
begin
    if (select correct_count from public.quiz_first_attempts) <> 8
       or (select category from public.quiz_first_attempts) <> 'Cukup' then
        raise exception 'batas Cukup (8 benar) salah';
    end if;
end;
$$;

-- ---------------------------------------------------------- sebagai admin
set test.uid = '33333333-3333-3333-3333-333333333333';

do $$
begin
    if (select count(*) from public.profiles) <> 3
       or (select count(*) from public.learning_progress) <> 1
       or (select count(*) from public.quiz_attempts) <> 3 then
        raise exception 'admin harus membaca semua data';
    end if;
    -- Admin tidak menulis progress/kuis atas nama pasien.
    begin
        insert into public.learning_progress
            (user_id, module_id, option_id, completed)
        values ('11111111-1111-1111-1111-111111111111', 2, 'm2-faktor-risiko', true);
        raise exception 'admin berhasil menulis progress pasien';
    exception when others then
        if sqlerrm like 'admin berhasil%' then raise; end if;
    end;
end;
$$;

-- option_id karangan / pasangan modul salah ditolak constraint Fase 3.
reset role;
set role authenticated;
set test.uid = '11111111-1111-1111-1111-111111111111';
do $$
begin
    begin
        insert into public.learning_progress
            (user_id, module_id, option_id, completed)
        values ('11111111-1111-1111-1111-111111111111', 1, 'bagian-karangan', true);
        raise exception 'option karangan diterima';
    exception when others then
        if sqlerrm like 'option karangan%' then raise; end if;
    end;
    begin
        insert into public.learning_progress
            (user_id, module_id, option_id, completed)
        values ('11111111-1111-1111-1111-111111111111', 4, 'm1-apa-itu', true);
        raise exception 'pasangan modul-option salah diterima';
    exception when others then
        if sqlerrm like 'pasangan modul%' then raise; end if;
    end;
end;
$$;

-- ------------------------------------------- Fase A2: P2, P3, P5, K4
reset role;
insert into auth.users (id, email, raw_user_meta_data) values
    ('44444444-4444-4444-4444-444444444444', 'd@example.invalid',
     '{"full_name":"Pasien D","consent":"true",'
     '"consent_version":"v1-2026-12-12"}');

do $$
begin
    if (select consent_version from public.profiles
        where id = '44444444-4444-4444-4444-444444444444')
       <> 'v1-2026-12-12' then
        raise exception 'consent_version tidak tersimpan saat daftar';
    end if;
end;
$$;

set role authenticated;
set test.uid = '11111111-1111-1111-1111-111111111111';

-- P2: client_attempt_id sama tidak bisa tercatat dua kali.
insert into public.quiz_attempts
    (user_id, correct_count, wrong_count, score_percent, category, answers,
     client_attempt_id)
values ('11111111-1111-1111-1111-111111111111', 0, 14, 0, 'Kurang',
        '[true,true,true,true,true,true,true,true,true,true,true,true,true,true]',
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa');

do $$
begin
    begin
        insert into public.quiz_attempts
            (user_id, correct_count, wrong_count, score_percent, category,
             answers, client_attempt_id)
        values ('11111111-1111-1111-1111-111111111111', 0, 14, 0, 'Kurang',
                '[true,true,true,true,true,true,true,true,true,true,true,true,true,true]',
                'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa');
        raise exception 'client_attempt_id duplikat diterima';
    exception when others then
        if sqlerrm like 'client_attempt_id duplikat%' then raise; end if;
    end;
    -- K4: A baru menyelesaikan 1 dari 17 bagian saat submit.
    if (select sections_completed_before from public.quiz_attempts
        where client_attempt_id = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa') <> 1
       or (select materials_completed_before from public.quiz_attempts
        where client_attempt_id = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa') then
        raise exception 'label fase kuis salah';
    end if;
end;
$$;

-- P3: ganti nama tercatat di riwayat, hanya pemilik/admin yang melihat.
update public.profiles set full_name = 'Pasien A Baru'
where id = '11111111-1111-1111-1111-111111111111';

do $$
begin
    if (select count(*) from public.profile_name_history
        where old_name = 'Pasien A' and new_name = 'Pasien A Baru') <> 1 then
        raise exception 'riwayat perubahan nama tidak tercatat';
    end if;
end;
$$;

set test.uid = '22222222-2222-2222-2222-222222222222';
do $$
begin
    if (select count(*) from public.profile_name_history) <> 0 then
        raise exception 'B dapat melihat riwayat nama A';
    end if;
end;
$$;

-- P5: consent_version yang sudah terisi tidak bisa diubah pasien.
set test.uid = '44444444-4444-4444-4444-444444444444';
do $$
begin
    begin
        update public.profiles set consent_version = 'v-lain'
        where id = '44444444-4444-4444-4444-444444444444';
        raise exception 'consent_version berhasil diubah pasien';
    exception when others then
        if sqlerrm like 'consent_version berhasil%' then raise; end if;
    end;
end;
$$;

-- Fase A4 P8: app_config terbaca pasien, tidak bisa diubah dari aplikasi.
set role authenticated;
set test.uid = '11111111-1111-1111-1111-111111111111';
do $$
begin
    if (select min_version_code from public.app_config where id = 1) <> 1 then
        raise exception 'app_config versi minimum tidak terbaca';
    end if;
    begin
        update public.app_config set min_version_code = 99 where id = 1;
        raise exception 'pasien berhasil mengubah app_config';
    exception when others then
        if sqlerrm like 'pasien berhasil%' then raise; end if;
    end;
end;
$$;

-- --------------------------------------------------------------- sebagai anon
reset role;
set role anon;
set test.uid = '';

do $$
begin
    begin
        perform count(*) from public.profiles;
        raise exception 'anon berhasil membaca profiles';
    exception when others then
        if sqlerrm like 'anon berhasil%' then raise; end if;
    end;
    begin
        perform count(*) from public.quiz_attempts;
        raise exception 'anon berhasil membaca quiz_attempts';
    exception when others then
        if sqlerrm like 'anon berhasil%' then raise; end if;
    end;
    begin
        perform count(*) from public.profile_name_history;
        raise exception 'anon berhasil membaca riwayat nama';
    exception when others then
        if sqlerrm like 'anon berhasil%' then raise; end if;
    end;
end;
$$;

reset role;
select 'RLS_TEST_OK' as hasil;
