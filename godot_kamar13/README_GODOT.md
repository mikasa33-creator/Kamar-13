# Kamar 13 — Proyek Godot 4.4+

Folder ini berisi versi **Godot Engine 4.4+** dari **Kamar 13 (Penginapan Melati)** yang sudah siap dibuka dan diekspor ke Android APK.

## Kenapa Versi Android Compose Masih Dipertahankan?
Lingkungan preview AI Studio Build hanya dapat menjalankan dan mem-build aplikasi **Android Kotlin + Jetpack Compose** secara langsung (tidak ada editor/runtime Godot di dalam container ini). Karena itu:
- **Versi Android Compose** tetap aktif dan langsung memakai **6 sprite anime chibi baru** (`app/src/main/res/drawable/img_sprite_*.png`).
- **Versi Godot 4.4** disediakan lengkap di folder `godot_kamar13/` ini beserta workflow GitHub Actions khusus (`/.github/workflows/build-godot-android.yml`).

## Hasil Riset Godot 4 (Ringkas)
- **Versi**: Godot `4.4-stable` (renderer `GL Compatibility` agar kompatibel luas di HP Android).
- **Gerakan & Fisika**: `CharacterBody2D` + `Input.get_vector()` + `move_and_slide()` dengan physics layer terpisah (`World`, `Player`, `Enemies`, `Interactions`).
- **Pencahayaan Horor**: `CanvasModulate` + `PointLight2D` (lentera Raka & lilin ruangan) + `LightOccluder2D` pada dinding.
- **CI/CD Android Export**: Memerlukan JDK 17, Android SDK, binary headless Godot 4.4, dan file export templates (`.tpz`), lalu menjalankan `godot --headless --import` sebelum `--export-debug "Android Debug"`.

## Isi Proyek
- `assets/sprites/` — 5 sprite anime chibi transparan (`sprite_raka`, `sprite_sari`, `sprite_darmo`, `sprite_naya`, `sprite_ratna`) + sosok hantu baru (`sprite_shadow`) dengan detail tersembunyi 2 entitas.
- `assets/portraits/` — 6 potret anime dialog (termasuk potret hantu terbaru dengan pantulan korban 2016).
- `assets/textures/` — Tekstur kayu, karpet, dinding, dan batu.
- `scripts/game_state.gd` — Autoload singleton berisi 8 ruangan (mulai dari Kamar 13), cerita Prolog + Bab 1–5, perpindahan NPC dinamis, jurnal, dan dialog.
- `scripts/player.gd` — Kontrol Raka, animasi jalan, kunci gerak saat dialog/modal, lentera dinamis, dan kamera.
- `scripts/world_controller.gd` — Pembangun 8 ruangan, AI Sosok Kamar 13 (patroli/kejar/selidiki/cari dengan raycast dinding), hujan Taman Melati, D-Pad sentuh, Peta, Jurnal, Grafik, Orientasi Layar, Gembok `2-9-4`, dan 3 Ending.
- `scenes/title.tscn` & `scenes/main.tscn` — Scene utama siap buka.

## Cara Membuka di PC / Laptop
1. Unduh **Godot Engine 4.4+** (Standard, bukan .NET).
2. Pilih **Import** → arahkan ke `godot_kamar13/project.godot`.
3. Tekan **F5** untuk langsung mencoba game!
4. Untuk ekspor APK di GitHub: jalankan workflow **Build Godot 4 Android APK** di tab **Actions**.
