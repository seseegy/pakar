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
    p.consent_version as versi_persetujuan,
    p.created_at as waktu_daftar,
    f.correct_count as benar_pertama,
    f.score_percent as skor_pertama,
    f.category as kategori_pertama,
    f.completed_at as waktu_kuis_pertama,
    f.sections_completed_before as bagian_selesai_saat_kuis_pertama,
    case when f.materials_completed_before
         then 'setelah materi tuntas'
         when f.id is not null then 'sebelum materi tuntas'
    end as fase_kuis_pertama,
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
-- Jumlah bagian per modul mengikuti PakarContent Fase 3 (3/5/5/4 = 17).
-- waktu_selesai_modul hanya terisi bila modul tuntas.
select
    p.full_name as nama,
    lp.module_id as modul,
    count(*) filter (where lp.completed) as bagian_selesai,
    case lp.module_id when 1 then 3 when 2 then 5 when 3 then 5 else 4 end
        as total_bagian,
    count(*) filter (where lp.completed)
        = case lp.module_id when 1 then 3 when 2 then 5 when 3 then 5 else 4 end
        as modul_tuntas,
    case when count(*) filter (where lp.completed)
        = case lp.module_id when 1 then 3 when 2 then 5 when 3 then 5 else 4 end
        then max(lp.completed_at) end as waktu_selesai_modul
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
    q.sections_completed_before as bagian_selesai_saat_submit,
    case when q.materials_completed_before
         then 'setelah materi tuntas'
         else 'sebelum materi tuntas'
    end as fase_pengerjaan,
    q.completed_at as waktu_selesai
from public.quiz_attempts q
join public.profiles p on p.id = q.user_id
join auth.users u on u.id = q.user_id
order by q.completed_at;

-- 7. Jawaban per item pengerjaan PERTAMA (untuk tabel analisis per item).
-- Kunci Salah hanya item 2, 9, 12; tepat_N = jawaban sama dengan kunci.
select
    p.full_name as nama,
    u.email,
    f.score_percent as skor_pertama,
    f.category as kategori_pertama,
    case when (f.answers->>0)::boolean then 'Benar' else 'Salah' end as jawaban_1,
    ((f.answers->>0)::boolean = true) as tepat_1,
    case when (f.answers->>1)::boolean then 'Benar' else 'Salah' end as jawaban_2,
    ((f.answers->>1)::boolean = false) as tepat_2,
    case when (f.answers->>2)::boolean then 'Benar' else 'Salah' end as jawaban_3,
    ((f.answers->>2)::boolean = true) as tepat_3,
    case when (f.answers->>3)::boolean then 'Benar' else 'Salah' end as jawaban_4,
    ((f.answers->>3)::boolean = true) as tepat_4,
    case when (f.answers->>4)::boolean then 'Benar' else 'Salah' end as jawaban_5,
    ((f.answers->>4)::boolean = true) as tepat_5,
    case when (f.answers->>5)::boolean then 'Benar' else 'Salah' end as jawaban_6,
    ((f.answers->>5)::boolean = true) as tepat_6,
    case when (f.answers->>6)::boolean then 'Benar' else 'Salah' end as jawaban_7,
    ((f.answers->>6)::boolean = true) as tepat_7,
    case when (f.answers->>7)::boolean then 'Benar' else 'Salah' end as jawaban_8,
    ((f.answers->>7)::boolean = true) as tepat_8,
    case when (f.answers->>8)::boolean then 'Benar' else 'Salah' end as jawaban_9,
    ((f.answers->>8)::boolean = false) as tepat_9,
    case when (f.answers->>9)::boolean then 'Benar' else 'Salah' end as jawaban_10,
    ((f.answers->>9)::boolean = true) as tepat_10,
    case when (f.answers->>10)::boolean then 'Benar' else 'Salah' end as jawaban_11,
    ((f.answers->>10)::boolean = true) as tepat_11,
    case when (f.answers->>11)::boolean then 'Benar' else 'Salah' end as jawaban_12,
    ((f.answers->>11)::boolean = false) as tepat_12,
    case when (f.answers->>12)::boolean then 'Benar' else 'Salah' end as jawaban_13,
    ((f.answers->>12)::boolean = true) as tepat_13,
    case when (f.answers->>13)::boolean then 'Benar' else 'Salah' end as jawaban_14,
    ((f.answers->>13)::boolean = true) as tepat_14
from public.quiz_first_attempts f
join public.profiles p on p.id = f.user_id
join auth.users u on u.id = f.user_id
where p.role = 'patient'
order by p.created_at;

-- 8. Ringkasan per item dari pengerjaan pertama: berapa pasien menjawab
-- tepat pada tiap pernyataan (bahan pembahasan item tersulit/termudah).
select
    item.nomor as pernyataan,
    item.kunci,
    count(*) as jumlah_pasien,
    count(*) filter (where item.jawaban = item.kunci) as menjawab_tepat,
    round(100.0 * count(*) filter (where item.jawaban = item.kunci)
          / nullif(count(*), 0), 2) as persen_tepat
from public.quiz_first_attempts f
join public.profiles p on p.id = f.user_id and p.role = 'patient'
cross join lateral (
    select a.ord as nomor,
           (a.value)::boolean as jawaban,
           (array[true,false,true,true,true,true,true,true,
                  false,true,true,false,true,true])[a.ord] as kunci
    from jsonb_array_elements_text(f.answers) with ordinality as a(value, ord)
) item
group by item.nomor, item.kunci
order by item.nomor;

-- 9. Riwayat perubahan nama pasien (audit identitas rekap, Fase A2 P3).
select
    u.email,
    h.old_name as nama_lama,
    h.new_name as nama_baru,
    h.changed_at as waktu_berubah
from public.profile_name_history h
join auth.users u on u.id = h.user_id
order by h.changed_at;
