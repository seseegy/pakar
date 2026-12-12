-- PAKAR: revisi struktur modul 2 dan 3 (keputusan pemilik 2026-12-12).
--
-- Modul 2 menjadi 6 bagian; modul 3 menjadi 3 bagian (bagian pengantar dihapus).
-- Id bagian lama dipertahankan supaya progres pasien tidak berubah:
--   m2_p1 faktor risiko, m2_p2 tanda/gejala, m2_p3 SADARI, m2_p4 konsultasi,
--   m2_p5 riwayat medis/hormon (baru), m2_p6 gaya hidup (baru).
-- Modul 3: m3_p2/m3_p3/m3_p4 lama digeser ke m3_p1/m3_p2/m3_p3.

begin;

-- Modul 2: urutan lama digeser dulu supaya slot 2–3 bebas.
update public.module_sections set urutan = 6 where module_id = 2 and section_id = 'm2_p4';
update public.module_sections set urutan = 5 where module_id = 2 and section_id = 'm2_p3';
update public.module_sections set urutan = 4 where module_id = 2 and section_id = 'm2_p2';

insert into public.module_sections (module_id, section_id, urutan, judul) values
  (2, 'm2_p5', 2, 'Riwayat medis dan hormon'),
  (2, 'm2_p6', 3, 'Gaya hidup')
on conflict (module_id, section_id) do nothing;

update public.module_sections set judul = 'Faktor risiko kanker payudara'
  where module_id = 2 and section_id = 'm2_p1';
update public.module_sections set judul = 'Tanda dan gejala'
  where module_id = 2 and section_id = 'm2_p2';
update public.module_sections set judul = 'Pemeriksaan Payudara Sendiri (SADARI)'
  where module_id = 2 and section_id = 'm2_p3';
update public.module_sections set judul = 'Kapan perlu konsultasi'
  where module_id = 2 and section_id = 'm2_p4';
update public.module_sections set judul = 'Pola makan sehat'
  where module_id = 4 and section_id = 'm4_p1';

-- Pasien yang sudah menyelesaikan keempat bagian modul 2 lama dianggap menyelesaikan
-- dua bagian baru juga.
insert into public.learning_progress (user_id, module_id, section_id, completed_at, last_read_at, created_at)
select x.user_id, 2, ms.section_id, x.completed_at, x.last_read_at, x.created_at
from (
  select user_id,
         max(completed_at) as completed_at,
         max(last_read_at) as last_read_at,
         max(created_at) as created_at
  from public.learning_progress
  where module_id = 2
    and section_id in ('m2_p1', 'm2_p2', 'm2_p3', 'm2_p4')
    and completed_at is not null
  group by user_id
  having count(distinct section_id) = 4
) x
join public.module_sections ms
  on ms.module_id = 2 and ms.section_id in ('m2_p5', 'm2_p6')
on conflict (user_id, module_id, section_id) do nothing;

-- Modul 3: bagian pengantar (m3_p1 lama) dihapus, lalu tiga bagian digeser.
delete from public.learning_progress
  where module_id = 3 and section_id = 'm3_p1';

update public.learning_progress set section_id = 'm3_p1'
  where module_id = 3 and section_id = 'm3_p2';
update public.learning_progress set section_id = 'm3_p2'
  where module_id = 3 and section_id = 'm3_p3';
update public.learning_progress set section_id = 'm3_p3'
  where module_id = 3 and section_id = 'm3_p4';

update public.module_sections set judul = 'Jenis pengobatan', urutan = 1
  where module_id = 3 and section_id = 'm3_p1';
update public.module_sections set judul = 'Jadwal pengobatan dan kontrol rutin', urutan = 2
  where module_id = 3 and section_id = 'm3_p2';
update public.module_sections set judul = 'Komunikasi dengan tenaga kesehatan', urutan = 3
  where module_id = 3 and section_id = 'm3_p3';

delete from public.module_sections
  where module_id = 3 and section_id = 'm3_p4';

commit;
