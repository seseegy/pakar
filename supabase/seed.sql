-- Seed data CONTOH untuk uji lokal/CI. Bukan data pasien.
-- JANGAN dijalankan di project Supabase penelitian: baris contoh akan
-- mengotori data analisis. Email memakai example.invalid dan tanpa password,
-- jadi akun contoh tidak bisa dipakai masuk aplikasi.
-- Aman dijalankan berulang (id tetap, on conflict do nothing/update).

insert into auth.users (id, email, raw_user_meta_data) values
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'contoh-pasien@example.invalid',
     '{"full_name":"Pasien Contoh","consent":"true"}'),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'contoh-admin@example.invalid',
     '{"full_name":"Admin Contoh","consent":"true"}')
on conflict (id) do nothing;

update public.profiles
set onboarding_completed = true
where id = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa';

update public.profiles
set role = 'admin'
where id = 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb';

insert into public.learning_progress
    (user_id, module_id, option_id, completed)
values
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 1, 'm1-apa-itu', true),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 1, 'm1-gen-penyebab', true)
on conflict (user_id, option_id) do update set completed = excluded.completed;

-- Skor tetap dihitung trigger server dari answers, bukan dari nilai di sini.
insert into public.quiz_attempts
    (id, user_id, correct_count, wrong_count, score_percent, category, answers)
values
    ('cccccccc-cccc-cccc-cccc-cccccccccccc',
     'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 0, 14, 0, 'Kurang',
     '[true,false,true,true,true,true,true,true,false,true,true,false,true,true]')
on conflict (id) do nothing;
