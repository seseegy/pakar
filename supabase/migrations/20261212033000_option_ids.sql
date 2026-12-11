-- PAKAR Fase 3 — kunci daftar bagian materi yang sah.
-- option_id harus sama persis dengan PakarContent.kt (4 modul, 17 bagian),
-- supaya progress pasien tidak bisa berisi bagian karangan dan rekap
-- waktu selesai modul bisa dipercaya. Pasangan (module_id, option_id)
-- dikunci, bukan option_id saja.

alter table public.learning_progress
    add constraint learning_progress_option_sah check (
        (module_id, option_id) in (
            (1, 'm1-apa-itu'),
            (1, 'm1-gen-penyebab'),
            (1, 'm1-kualitas-hidup'),
            (2, 'm2-faktor-risiko'),
            (2, 'm2-faktor-lain'),
            (2, 'm2-tanda-gejala'),
            (2, 'm2-sadari'),
            (2, 'm2-kapan-konsultasi'),
            (3, 'm3-pengobatan-utama'),
            (3, 'm3-terapi-hormon-target'),
            (3, 'm3-jadwal-kontrol'),
            (3, 'm3-komunikasi'),
            (3, 'm3-dukungan-keluarga'),
            (4, 'm4-pola-makan'),
            (4, 'm4-aktivitas-fisik'),
            (4, 'm4-mengelola-stres'),
            (4, 'm4-istirahat')
        )
    );
