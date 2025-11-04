# P5 Data Save (230104040118)

Ini adalah proyek aplikasi Android sederhana yang dibuat untuk tujuan edukasi, menunjukkan berbagai cara menyimpan data di Android menggunakan Jetpack Compose.

## Fitur

- **UI Modern:** Dibangun sepenuhnya dengan Jetpack Compose.
- **Tema Dinamis:** Mendukung tema terang dan gelap, dengan kemampuan untuk menyimpan preferensi pengguna.
- **Penyimpanan Data:**
    - **SharedPreferences:** Contoh penggunaan SharedPreferences untuk menyimpan data sederhana seperti nama, NIM, dan preferensi tema.
    - **Penyimpanan Internal:** Contoh membaca dan menulis ke file di penyimpanan internal perangkat.
- **Navigasi:** Menggunakan `NavHost` dari Jetpack Compose untuk navigasi antar layar.
- **Arsitektur:** Menggunakan ViewModel untuk memisahkan logika bisnis dari UI, memastikan aplikasi yang lebih stabil dan dapat diuji.

## Struktur Proyek

- **`data/prefs`**: Berisi `PreferencesRepository` untuk mengelola data yang disimpan di SharedPreferences.
- **`navigation`**: Mengatur `NavGraph` dan semua rute navigasi aplikasi.
- **`ui/screens`**: Berisi semua layar Composable untuk setiap fitur.
- **`ui/theme`**: Tema aplikasi, termasuk warna dan tipografi.
- **`ui/viewmodel`**: Berisi `MainViewModel` untuk mengelola status UI dan interaksi data.

## Cara Menjalankan

1.  **Clone repositori ini:**
    ```bash
    git clone <URL_REPOSITORI_ANDA>
    ```
2.  **Buka di Android Studio:**
    - Buka Android Studio.
    - Pilih "Open an existing project".
    - Arahkan ke direktori tempat Anda meng-clone repositori ini.
3.  **Jalankan aplikasi:**
    - Pilih emulator atau perangkat fisik.
    - Klik tombol "Run".
