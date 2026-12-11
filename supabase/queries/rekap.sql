-- Rekap penelitian PAKAR. Skor analisis = pengerjaan kuis pertama tiap pasien.

-- 1. Daftar pasien, waktu selesai modul, skor pertama.
with first_quiz as (
    select distinct on (user_id)
        user_id, correct_count, wrong_count, score_percent, category,
        answers, created_at as quiz_first_at
    from public.quiz_attempts
    order by user_id, created_at asc
),
module_done as (
    select user_id, module_id, max(completed_at) as module_completed_at,
           count(*) filter (where completed) as parts_done
    from public.learning_progress
    group by user_id, module_id
)
select
    p.full_name,
    u.email,
    p.created_at as registered_at,
    max(md.module_completed_at) filter (where md.module_id = 1) as modul_1_selesai,
    max(md.module_completed_at) filter (where md.module_id = 2) as modul_2_selesai,
    max(md.module_completed_at) filter (where md.module_id = 3) as modul_3_selesai,
    max(md.module_completed_at) filter (where md.module_id = 4) as modul_4_selesai,
    fq.correct_count, fq.wrong_count, fq.score_percent, fq.category,
    fq.answers, fq.quiz_first_at
from public.profiles p
join auth.users u on u.id = p.id
left join module_done md on md.user_id = p.id
left join first_quiz fq on fq.user_id = p.id
where p.role = 'patient'
group by p.id, p.full_name, u.email, p.created_at,
         fq.correct_count, fq.wrong_count, fq.score_percent, fq.category,
         fq.answers, fq.quiz_first_at
order by p.created_at;

-- 2. Distribusi kategori skor pengerjaan pertama.
with first_quiz as (
    select distinct on (user_id) user_id, category, score_percent
    from public.quiz_attempts
    order by user_id, created_at asc
)
select category, count(*) as pasien, round(avg(score_percent), 2) as rata_rata_skor
from first_quiz
group by category
order by case category when 'Baik' then 1 when 'Cukup' then 2 else 3 end;

-- 3. Pasien yang belum mengerjakan kuis.
select p.full_name, u.email, p.created_at
from public.profiles p
join auth.users u on u.id = p.id
where p.role = 'patient'
  and not exists (select 1 from public.quiz_attempts q where q.user_id = p.id)
order by p.created_at;
