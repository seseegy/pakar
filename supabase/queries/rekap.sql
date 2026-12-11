-- Rekap skripsi PAKAR. Jalankan di Supabase SQL Editor sebagai pemilik
-- project (bukan dari aplikasi). Skor analisis = pengerjaan kuis PERTAMA
-- tiap pasien; pengerjaan berikutnya hanya riwayat belajar.

-- 1. Ringkasan jumlah
select
    (select count(*) from public.profiles where role = 'patient')
        as jumlah_pasien,
    (select count(*) from public.quiz_first_attempts)
        as pasien_sudah_kuis,
    (select count(*) from public.profiles p
     where p.role = 'patient'
       and not exists (select 1 from public.quiz_attempts q
                       where q.user_id = p.id))
        as pasien_belum_kuis,
    (select count(*) from public.quiz_attempts)
        as total_pengerjaan_kuis;

-- 2. Distribusi kategori dan rata-rata skor pengerjaan pertama
select
    category as kategori,
    count(*) as jumlah_pasien,
    round(avg(score_percent), 2) as rata_rata_skor
from public.quiz_first_attempts
group by category
order by case category when 'Baik' then 1 when 'Cukup' then 2 else 3 end;

select round(avg(score_percent), 2) as rata_rata_skor_pertama,
       min(score_percent) as skor_terendah,
       max(score_percent) as skor_tertinggi
from public.quiz_first_attempts;

-- 3. Daftar pasien: identitas, skor pertama, jumlah pengerjaan, progress
select
    p.full_name as nama,
    u.email,
    p.consent_at as waktu_persetujuan,
    p.created_at as waktu_daftar,
    f.correct_count as benar_pertama,
    f.score_percent as skor_pertama,
    f.category as kategori_pertama,
    f.completed_at as waktu_kuis_pertama,
    (select count(*) from public.quiz_attempts q where q.user_id = p.id)
        as jumlah_pengerjaan_kuis,
    (select count(*) from public.learning_progress lp
     where lp.user_id = p.id and lp.completed)
        as bagian_selesai
from public.profiles p
join auth.users u on u.id = p.id
left join public.quiz_first_attempts f on f.user_id = p.id
where p.role = 'patient'
order by p.created_at;

-- 4. Progress per modul: bagian selesai dan waktu bagian terakhir selesai.
-- Modul dinyatakan tuntas bila bagian_selesai sama dengan jumlah bagian
-- modul itu di aplikasi (daftar final dikunci Fase 3); waktu selesai modul
-- adalah waktu_bagian_terakhir pada baris yang tuntas.
select
    p.full_name as nama,
    lp.module_id as modul,
    count(*) filter (where lp.completed) as bagian_selesai,
    max(lp.completed_at) as waktu_bagian_terakhir
from public.learning_progress lp
join public.profiles p on p.id = lp.user_id
where p.role = 'patient'
group by p.full_name, lp.module_id
order by p.full_name, lp.module_id;

-- 5. Pasien yang belum mengerjakan kuis sama sekali
select p.full_name as nama, u.email, p.created_at as waktu_daftar
from public.profiles p
join auth.users u on u.id = p.id
where p.role = 'patient'
  and not exists (select 1 from public.quiz_attempts q
                  where q.user_id = p.id)
order by p.created_at;

-- 6. Seluruh riwayat pengerjaan kuis (untuk ekspor CSV)
select
    p.full_name as nama,
    u.email,
    q.correct_count as benar,
    q.wrong_count as salah,
    q.score_percent as skor,
    q.category as kategori,
    q.answers as jawaban,
    q.completed_at as waktu_selesai
from public.quiz_attempts q
join public.profiles p on p.id = q.user_id
join auth.users u on u.id = q.user_id
order by q.completed_at;
