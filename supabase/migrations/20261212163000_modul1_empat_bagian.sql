-- PAKAR revisi teks Udin 2026-12-12: modul 1 menjadi 4 bagian
-- (1 Apa itu, 2 Mengapa penting, 3 Proses terjadinya, 4 Dampak kualitas
-- hidup), total 18 bagian (4/5/5/4). m1-gen-penyebab diganti
-- m1-mengapa-penting + m1-proses-terjadinya; gen tetap lembar info di
-- dalam bagian 1. Keputusan pemilik 2026-12-12 16:14 WIB: samakan dengan
-- yang Udin kirim. Idempoten sebisa mungkin agar aman dijalankan ulang.

-- 1. Lepas batasan lama dulu supaya baris contoh bisa dipindahkan.
alter table public.learning_progress
  drop constraint if exists learning_progress_section_valid;

-- 2. Data progres contoh: pasien yang sudah menyelesaikan bagian gen lama
--    dianggap menyelesaikan dua bagian penggantinya (waktu selesai sama),
--    lalu baris lama dihapus. Pasien sungguhan belum ada saat migration ini
--    dibuat; bila nanti ada, pemetaan yang sama tetap masuk akal karena isi
--    gen pindah ke lembar info bagian 1 dan dua bagian baru adalah pecahan
--    materi modul 1 yang sama.
insert into public.learning_progress (user_id, module_id, section_id, completed_at)
select lp.user_id, 1, pengganti.section_id, lp.completed_at
from public.learning_progress lp
cross join (values ('m1-mengapa-penting'), ('m1-proses-terjadinya'))
  as pengganti(section_id)
where lp.section_id = 'm1-gen-penyebab'
on conflict (user_id, section_id) do nothing;

delete from public.learning_progress where section_id = 'm1-gen-penyebab';

-- 3. Batasan daftar section_id yang sah: 18 bagian (4/5/5/4).
alter table public.learning_progress
  add constraint learning_progress_section_valid check (
    (module_id = 1 and section_id in
      ('m1-apa-itu', 'm1-mengapa-penting', 'm1-proses-terjadinya',
       'm1-kualitas-hidup'))
    or (module_id = 2 and section_id in
      ('m2-faktor-risiko', 'm2-faktor-lain', 'm2-tanda-gejala',
       'm2-sadari', 'm2-kapan-konsultasi'))
    or (module_id = 3 and section_id in
      ('m3-pengobatan-utama', 'm3-terapi-hormon-target',
       'm3-jadwal-kontrol', 'm3-komunikasi', 'm3-dukungan-keluarga'))
    or (module_id = 4 and section_id in
      ('m4-pola-makan', 'm4-aktivitas-fisik', 'm4-mengelola-stres',
       'm4-istirahat'))
  );

-- 4. View admin per bagian mengikuti daftar 18 bagian. View lain tidak
--    berubah: bagian terakhir modul 1 tetap m1-kualitas-hidup.
create or replace view public.admin_section_progress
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
  (1, 'm1-apa-itu'), (1, 'm1-mengapa-penting'),
  (1, 'm1-proses-terjadinya'), (1, 'm1-kualitas-hidup'),
  (2, 'm2-faktor-risiko'), (2, 'm2-faktor-lain'), (2, 'm2-tanda-gejala'),
  (2, 'm2-sadari'), (2, 'm2-kapan-konsultasi'),
  (3, 'm3-pengobatan-utama'), (3, 'm3-terapi-hormon-target'),
  (3, 'm3-jadwal-kontrol'), (3, 'm3-komunikasi'),
  (3, 'm3-dukungan-keluarga'),
  (4, 'm4-pola-makan'), (4, 'm4-aktivitas-fisik'),
  (4, 'm4-mengelola-stres'), (4, 'm4-istirahat')
) as s(module_id, section_id)
where public.is_admin();

revoke all on public.admin_section_progress from anon, authenticated;
grant select on public.admin_section_progress to authenticated, service_role;
