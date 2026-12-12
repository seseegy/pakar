-- PAKAR: revisi teks modul 1 menjadi 4 bagian (keputusan pemilik 2026-12-12).
--
-- Sebelumnya modul 1 hanya punya 2 bagian: m1_p1 (Apa itu) dan m1_p2 (Dampak).
-- Sekarang: m1_p1 (Apa itu), m1_p2 (Kenali Kondisimu), m1_p3 (Proses terjadinya),
-- m1_p4 (Dampak). Baris m1_p2 lama dipindahkan ke m1_p4; pasien yang dulu sudah
-- menyelesaikan modul 1 dianggap menyelesaikan keempat bagian.

begin;

update public.module_sections
  set judul = 'Kenali Kondisimu'
  where module_id = 1 and section_id = 'm1_p2';

insert into public.module_sections (module_id, section_id, urutan, judul) values
  (1, 'm1_p3', 3, 'Proses terjadinya'),
  (1, 'm1_p4', 4, 'Bagaimana Dampak Kanker Payudara terhadap Kualitas Hidup Pasien?')
on conflict (module_id, section_id) do nothing;

-- m1_p2 lama adalah bagian Dampak; pindahkan ke m1_p4.
update public.learning_progress
  set section_id = 'm1_p4'
  where module_id = 1 and section_id = 'm1_p2';

-- Modul 1 yang sudah selesai (ditandai m1_p4) juga menyelesaikan dua bagian baru.
insert into public.learning_progress (user_id, module_id, section_id, completed_at, last_read_at, created_at)
select lp.user_id, 1, ms.section_id, lp.completed_at, lp.last_read_at, lp.created_at
from public.learning_progress lp
join public.module_sections ms
  on ms.module_id = 1 and ms.section_id in ('m1_p2', 'm1_p3')
where lp.module_id = 1
  and lp.section_id = 'm1_p4'
  and lp.completed_at is not null
on conflict (user_id, module_id, section_id) do nothing;

commit;
