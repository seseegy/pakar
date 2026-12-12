-- Koreksi data: migrasi modul 1 sempat memicu trigger keep_completed_at sehingga
-- last_read_at baris modul 1 berubah menjadi waktu migrasi. Kembalikan ke waktu
-- selesai asli agar riwayat "terakhir dibaca" pasien lama tidak menyesatkan.
begin;

alter table public.learning_progress disable trigger learning_progress_keep_completed;

update public.learning_progress
  set last_read_at = completed_at
  where module_id = 1
    and section_id in ('m1_p2', 'm1_p3', 'm1_p4')
    and completed_at is not null;

alter table public.learning_progress enable trigger learning_progress_keep_completed;

commit;
