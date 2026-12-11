package id.ac.umpku.pakar.core

/**
 * Konfigurasi Supabase publik. Publishable/anon key aman di aplikasi karena
 * seluruh akses dibatasi Row Level Security. Service role key tidak pernah
 * masuk aplikasi atau repo.
 */
object SupabaseConfig {
    const val URL = "https://cbdoosmlodljpthqdnvt.supabase.co"
    const val PUBLISHABLE_KEY = "sb_publishable_OYPQt_qxhVp-MPuuK9MXxw_-YpoN4qG"
}
