package com.example.game

object StoryScript {

    const val PADLOCK_CODE = "294"

    fun prologue(): List<PrologueSlide> = listOf(
        PrologueSlide(
            timestamp = "PROLOG • 14 OKT 2023 • 02:14",
            title = "Malam Kebakaran",
            speaker = Speaker.NARRATOR,
            text = "Penginapan Melati, Kamar 13. Api mulai menyebar di dalam bangunan dan asap memenuhi lorong. Alarm kebakaran meraung di malam ulang tahun Raka.",
            portrait = PortraitId.NONE,
            backdrop = PrologueBackdrop.RAIN_HALL,
            sfx = "thunder",
        ),
        PrologueSlide(
            timestamp = "DETIK TERAKHIR • 02:14",
            title = "Jendela yang Terbuka",
            speaker = Speaker.SARI,
            text = "\"Raka! Ayo, pegang tangan Kakak! Jangan pikirin tas itu—tinggalin semuanya!\"",
            portrait = PortraitId.SARI,
            backdrop = PrologueBackdrop.FLASHBACK_MIRROR,
            sfx = "heartbeat",
        ),
        PrologueSlide(
            timestamp = "KEPUTUSAN TERAKHIR",
            title = "Pengorbanan",
            speaker = Speaker.NARRATOR,
            text = "Benda berat jatuh dari lantai atas menghalangi jalan. Raka mendorong Sari keluar jendela agar kakaknya selamat, sementara dirinya tertinggal di dalam kamar.",
            portrait = PortraitId.RAKA,
            backdrop = PrologueBackdrop.FLASHBACK_MIRROR,
            sfx = "twist",
        ),
        PrologueSlide(
            timestamp = "TERIAKAN TERAKHIR",
            title = "RAKA!",
            speaker = Speaker.SARI,
            text = "\"RAKA!!\" — Cahaya api memenuhi layar. Segalanya berubah menjadi hitam.",
            portrait = PortraitId.SARI,
            backdrop = PrologueBackdrop.FLASHBACK_MIRROR,
            glitch = true,
            sfx = "thunder",
        ),
        PrologueSlide(
            timestamp = "TIGA TAHUN KEMUDIAN • 02:14",
            title = "Terbangun Lagi",
            speaker = Speaker.NARRATOR,
            text = "Tik... tik... tik... Di atas ranjang Kamar 13, Raka membuka mata kembali tanpa mengingat bagaimana ia bisa pulang ke sini.",
            portrait = PortraitId.SHADOW,
            backdrop = PrologueBackdrop.RAIN_HALL,
            sfx = "phone",
        ),
    )

    fun intro(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            text = "Tik... tik... tik... Terdengar napas pelan dan berat. Lampu di atas ranjang Kamar 13 berkedip tidak beraturan.",
            chapterTitle = "BAB 1 — Penginapan yang Tidak Pernah Tutup",
            sfx = "heartbeat",
        ),
        DialogueLine(
            speaker = Speaker.RAKA,
            text = "\"Di mana... ini?\"",
        ),
        DialogueLine(
            speaker = Speaker.RAKA,
            text = "Di atas meja ada sebuah ponsel tua yang menyala. Sebaiknya kuperiksa ponsel itu sekarang.",
            onShowFlag = StoryFlag.INTRO_DONE,
        ),
    )

    fun hallSlamEvent(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            text = "BRAAK! Pintu Kamar 13 membanting mengunci di belakang Raka! Jam dinding lorong berhenti tepat di pukul 02:14.",
            sfx = "locked",
            triggerShake = true,
            onShowFlag = StoryFlag.LEFT_R13_ONCE,
        ),
        DialogueLine(
            speaker = Speaker.NARRATOR,
            text = "Dari kejauhan terdengar suara televisi menyala penuh semut... Periksa TV Tua di lorong, lalu temui Pak Darmo di Resepsionis (kiri).",
            sfx = "twist",
        ),
    )

    fun hasAllFourEvidence(items: Set<ItemId>): Boolean =
        ItemId.RED_RIBBON in items &&
            ItemId.FAMILY_PHOTO in items &&
            ItemId.MEDICAL_FILE in items &&
            ItemId.JASMINE_CHARM in items

    fun computeObjective(flags: Set<StoryFlag>, items: Set<ItemId>): String = when {
        StoryFlag.ROOM13_UNLOCKED in flags -> "Temui suara di dalam Kamar 13 dan hadapi kebenaran."
        StoryFlag.RATNA_CONFESSED in flags && hasAllFourEvidence(items) -> "Buka gembok Kamar 13 dengan kode 2-9-4."
        StoryFlag.RATNA_CONFESSED in flags -> when {
            ItemId.RED_RIBBON !in items -> "Ambil Pita Merah di balik cermin Kamar 02."
            ItemId.FAMILY_PHOTO !in items -> "Ambil Foto Ulang Tahun di dinding Kamar 02."
            ItemId.JASMINE_CHARM !in items -> "Ambil Jimat Melati di Taman Melati (belakang Kamar 03)."
            else -> "Buka gembok Kamar 13 dengan kode 2-9-4."
        }
        StoryFlag.MET_RATNA_GARDEN in flags -> when {
            ItemId.RED_RIBBON !in items -> "Cari Pita Merah milik Sari di cermin Kamar 02."
            ItemId.FAMILY_PHOTO !in items -> "Ambil Foto Ulang Tahun di dinding Kamar 02."
            ItemId.JASMINE_CHARM !in items -> "Ambil Jimat Melati di Taman Melati."
            else -> "Temui Ibu Ratna di Paviliun Doa (Kamar 05)."
        }
        StoryFlag.MEDICAL_READ in flags -> "Cari Ibu Ratna di Taman Melati (pintu belakang Kamar 03)."
        StoryFlag.FUSE_FIXED in flags -> "Buka Lemari Arsip di Kamar 03 bersama Naya."
        ItemId.OLD_FUSE in items -> "Pasang Sekring Tua di Kotak Sekring Kamar 03."
        ItemId.BRASS_KEY in items -> "Buka laci '01' di meja Resepsionis (Kamar 01)."
        StoryFlag.ARCHIVE_VISITED in flags -> "Cari Kunci Kuningan di lantai retak Kamar 02."
        StoryFlag.MET_NAYA in flags -> "Susul Naya dan periksa Ruang Arsip (Kamar 03)."
        StoryFlag.GUESTBOOK_READ in flags -> "Temui Naya di Perpustakaan (Kamar 04, bawah kanan)."
        StoryFlag.MET_DARMO in flags -> "Periksa Buku Tamu di meja Resepsionis (Kamar 01)."
        StoryFlag.LEFT_R13_ONCE in flags -> "Temui Pak Darmo di Resepsionis (Kamar 01, kiri)."
        StoryFlag.R13_PHONE_DONE in flags -> "Keluar dari Kamar 13 menuju lorong penginapan."
        else -> "Periksa ponsel tua yang menyala di meja Kamar 13."
    }

    fun computeObjectiveRoom(flags: Set<StoryFlag>, items: Set<ItemId>): RoomId = when {
        StoryFlag.ROOM13_UNLOCKED in flags -> RoomId.ROOM_13
        StoryFlag.RATNA_CONFESSED in flags && hasAllFourEvidence(items) -> RoomId.HALL
        StoryFlag.MET_RATNA_GARDEN in flags -> when {
            ItemId.RED_RIBBON !in items || ItemId.FAMILY_PHOTO !in items -> RoomId.SARI_ROOM
            ItemId.JASMINE_CHARM !in items -> RoomId.GARDEN
            StoryFlag.RATNA_CONFESSED !in flags -> RoomId.CHAPEL
            else -> RoomId.HALL
        }
        StoryFlag.MEDICAL_READ in flags -> RoomId.GARDEN
        StoryFlag.FUSE_FIXED in flags || ItemId.OLD_FUSE in items -> RoomId.STORAGE
        ItemId.BRASS_KEY in items -> RoomId.RECEPTION
        StoryFlag.ARCHIVE_VISITED in flags -> RoomId.SARI_ROOM
        StoryFlag.MET_NAYA in flags -> RoomId.STORAGE
        StoryFlag.GUESTBOOK_READ in flags -> RoomId.LIBRARY
        StoryFlag.LEFT_R13_ONCE in flags -> RoomId.RECEPTION
        else -> RoomId.ROOM_13
    }

    fun computeJournalEntries(flags: Set<StoryFlag>, items: Set<ItemId>): List<JournalEntry> {
        val entries = mutableListOf(
            JournalEntry(
                title = "01. Malam yang Terhenti (02:14)",
                body = "Tiga tahun setelah kebakaran 14 Oktober 2023, aku terbangun di Kamar 13 tanpa ingatan utuh. Pesan suara Kak Sari memperingatkanku agar tak mempercayai suara dari balik cermin.",
            )
        )
        if (StoryFlag.R13_PHONE_DONE in flags) {
            entries.add(JournalEntry("02. Ketukan di Pintu Kamar 13", "Suara mirip Kak Sari memintaku membuka pintu. Ponsel yang mati menyala lagi: 'Jangan buka.' Setelah kuku menggores pintu, jejak basah mengarah ke lorong."))
        }
        if (StoryFlag.HALL_TV_SEEN in flags) {
            entries.add(JournalEntry("03. Siaran Semut di Koridor", "TV lorong menyebut korban Kamar 13 dan menampakkan sosok perempuan berwajah seperti kaca retak."))
        }
        if (StoryFlag.MET_DARMO in flags) {
            entries.add(JournalEntry("04. Peringatan Pak Darmo", "Pak Darmo terkejut melihatku bangun. Pesannya jelas: 'Kalau bertemu seseorang mirip orang yang kamu kenal, pastikan dia punya bayangan.'"))
        }
        if (StoryFlag.GUESTBOOK_READ in flags) {
            entries.add(JournalEntry("05. Buku Tamu & Angka [ 2 ]", "Tercatat: Raka & Sari — Kamar 13 — 14 Okt 2023. Angka merah pertama: 2."))
        }
        if (StoryFlag.MET_NAYA in flags) {
            entries.add(JournalEntry("06. Naya & Suara Tiruan", "Naya memperlihatkan salinan awal bahwa Raka meninggal. Suara palsu Naya memanggil dari balik rak. Tertulis: DIA TIDAK PERNAH PERGI."))
        }
        if (StoryFlag.ARCHIVE_VISITED in flags) {
            entries.add(JournalEntry("07. Kliping 2016 di Ruang Arsip", "Pada 2016, seorang tamu meninggal di Kamar 13 sambil memegang cermin retak. Arsip terkunci listrik—butuh Kunci Kuningan (02) → Sekring (01) → Kotak Sekring (03)."))
        }
        if (StoryFlag.MEDICAL_READ in flags) {
            entries.add(JournalEntry("08. Laporan Kebakaran & Angka [ 4 ]", "Sari SELAMAT, Raka MENINGGAL di Kamar 13. Saksi: Ibu Ratna. Angka merah ketiga: 4. Sosok bertopeng menampakkan diri di Arsip!"))
        }
        if (StoryFlag.MET_RATNA_GARDEN in flags) {
            entries.add(JournalEntry("09. Ibu Ratna & Suara Anak Kecil", "Entitas Kamar 13 bukan arwah korban 2016, melainkan sesuatu yang meniru orang tersayang. Suara anak kecil memanggil Ibu Ratna dari balik melati!"))
        }
        if (ItemId.RED_RIBBON in items) {
            entries.add(JournalEntry("10. Pita Merah & Angka [ 9 ]", "Di cermin retak Kamar 02 terukir angka kedua: 9. Kode gembok lengkap: 2 - 9 - 4. Pita Merah Sari terselip di balik bingkai."))
        }
        if (ItemId.FAMILY_PHOTO in items) {
            entries.add(JournalEntry("11. Foto Tanpa Bayangan", "Di belakang bahu Kak Sari pada foto ulang tahunku, sosok bertopeng berdiri tanpa memiliki bayangan di karpet."))
        }
        if (ItemId.JASMINE_CHARM in items) {
            entries.add(JournalEntry("12. Jimat Melati & Kirana", "Untaian melati dari Taman. Suara Kirana berbisik lembut: 'Bukan aku yang menyakitimu...'"))
        }
        if (StoryFlag.RATNA_CONFESSED in flags) {
            entries.add(JournalEntry("13. Rahasia 2016: Kirana", "Korban 2016 adalah Kirana, putri Ibu Ratna. Cermin itu dibiarkan utuh karena duka, hingga menyatu dengan kebakaran 2023 tepat pukul 02:14."))
        }
        return entries
    }

    fun inspect(
        targetId: String,
        flags: Set<StoryFlag>,
        items: Set<ItemId>,
        currentRoom: RoomId = RoomId.HALL,
    ): List<DialogueLine> = when (targetId) {
        // ---- BAB 1: KAMAR 13 AWAL ----
        "r13_exit_locked" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Ponsel tua di meja itu terus menyala. Sebaiknya kudengarkan pesan suara Kak Sari dulu.",
            ),
        )
        "r13_bed" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Ranjang tua berbau lembap dan abu tipis... Lampu di atas kepalaku berkedip tak beraturan.",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Ponsel tua di meja itu menyala. Sebaiknya kuperiksa sekarang.",
            ),
        )
        "r13_phone" -> if (StoryFlag.R13_PHONE_DONE !in flags) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Layar ponsel tua menampilkan satu rekaman: PESAN SUARA — SARI.",
                    sfx = "phone",
                ),
                DialogueLine(
                    speaker = Speaker.SARI,
                    text = "\"Raka... kalau kamu mendengar pesan ini, berarti kamu sudah kembali. Dengarkan aku baik-baik.\"",
                ),
                DialogueLine(
                    speaker = Speaker.SARI,
                    text = "\"Jangan percaya siapa pun yang memanggil namamu dari balik cermin.\"",
                    sfx = "twist",
                ),
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Rekaman terputus. Tiba-tiba... Tok... tok... tok! Ketukan terdengar dari balik pintu Kamar 13.",
                    sfx = "locked",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "\"Raka? Buka pintunya. Kakak kedinginan.\"",
                    glitch = true,
                ),
                DialogueLine(
                    speaker = Speaker.SARI,
                    text = "Ponsel yang mati menyala lagi sesaat: \"Jangan buka.\"",
                    sfx = "phone",
                ),
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Krrrreeeek... Suara kuku menggores pintu. \"Kamu selalu meninggalkan Kakak, Raka.\"",
                    glitch = true,
                    sfx = "heartbeat",
                    triggerLightning = true,
                ),
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Lampu padam lalu menyala kembali. Pintu Kamar 13 sedikit terbuka—jejak kaki basah mengarah ke lorong.",
                    onShowFlag = StoryFlag.R13_PHONE_DONE,
                    sfx = "door",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Layar ponselnya gelap total. Aku harus keluar ke lorong dan mencari tahu siapa yang mengirim pesan itu.",
                ),
            )
        }

        // ---- BAB 1 & 2: LORONG ----
        "hall_tv" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Layar televisi penuh semut... terdengar potongan berita: \"...korban... Kamar Tiga Belas...\"",
                sfx = "phone",
            ),
            DialogueLine(
                speaker = Speaker.WHISPER,
                text = "Sesaat muncul perempuan membelakangi kamera. Saat menoleh, wajahnya gelap seperti kaca retak. Klik—TV mati!",
                glitch = true,
                sfx = "twist",
                triggerLightning = true,
                onShowFlag = StoryFlag.HALL_TV_SEEN,
            ),
            DialogueLine(
                speaker = Speaker.DARMO,
                text = "\"Hei! Kamu yang di sana!\" — Terdengar suara batuk dari arah Resepsionis (Kamar 01, kiri).",
            ),
        )
        "hall_clock" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jarum jam dinding lorong berhenti tepat di pukul 02:14. Kaca jamnya retak seperti bekas panas.",
            ),
        )
        "hall_photos" -> if (StoryFlag.HALL_PHOTO_SEEN !in flags) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Di sepanjang dinding tergantung foto keluarga tamu lama. Di belakang setiap foto berdiri sosok berpakaian hitam.",
                    chapterTitle = "BAB 2 — Catatan yang Disembunyikan",
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Raka mendekatkan wajahnya. Sosok dalam foto itu perlahan mengangkat kepala! Klik—foto kembali normal.",
                    glitch = true,
                    sfx = "twist",
                    triggerShake = true,
                    onShowFlag = StoryFlag.HALL_PHOTO_SEEN,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Aku mulai kehilangan akal... Aku harus segera bicara dengan Naya di Perpustakaan (Kamar 04).",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Sosok hitam itu masih ada di latar setiap foto lama... tapi kini hanya diam.",
                ),
            )
        }
        "hall_note" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Kiri: Resepsionis (01) • Atas Kiri: Kamar Sari (02) • Kanan: Ruang Arsip (03) & Taman Melati • Bawah Kanan: Perpustakaan (04) • Atas Kanan: Paviliun Doa (05).",
                onShowFlag = StoryFlag.HALL_NOTE_READ,
            ),
        )
        "hall_door_13" -> if (StoryFlag.ROOM13_UNLOCKED !in flags) {
            listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Pintu Kamar 13 membanting terkunci dari luar! Gemboknya butuh 3 angka dari Buku Tamu (01), Cermin (02), dan Arsip (03).",
                    openPadlockAfter = true,
                    sfx = "locked",
                ),
            )
        } else emptyList()
        "hall_front_door" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Pintu keluar dirantai erat dari luar. Aku tak bisa pulang sebelum rahasia Kamar 13 dan 02:14 tuntas.",
                sfx = "locked",
            ),
        )

        // ---- NPC: PAK DARMO (RECEPTION) ----
        "npc_darmo" -> when {
            StoryFlag.RATNA_CONFESSED in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Jadi Ibu Ratna akhirnya mengaku tentang Kirana... Sejak 2016 aku juga bersalah karena tak berani mengunci Kamar 13.\"",
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Kalau sudah siap membawa keempat benda itu, buka Kamar 13 (2-9-4). Dan ingat: periksa bayangannya!\"",
                ),
            )
            StoryFlag.MEDICAL_READ in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Kamu sudah membaca laporannya... Temui Ibu Ratna di Taman Melati (belakang Kamar 03). Hanya dia yang tahu kejadian 2016.\"",
                ),
            )
            StoryFlag.MET_DARMO !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Astaga... kamu? Harusnya kamu nggak ada di sini.\"",
                    onShowFlag = StoryFlag.MET_DARMO,
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Bapak kenal saya? Penginapan ini sudah lama tutup?",
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Sudah lama nggak menerima tamu... Jangan buka Buku Tamu di meja itu.\"",
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Kalau nanti kamu bertemu seseorang yang wajahnya mirip orang yang kamu kenal... pastikan dia punya bayangan.\"",
                    sfx = "twist",
                ),
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Tok... tok... tok! Suara ketukan terdengar dari dalam meja resepsionis.",
                    sfx = "locked",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "(Berbisik) \"Dia sudah tahu kamu bangun. Periksa Buku Tamu, lalu temui jurnalis bernama Naya di Perpustakaan (Kamar 04).\"",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Cek Buku Tamu di meja, lalu cepat temui Naya di Perpustakaan (Kamar 04, bawah kanan).\"",
                ),
            )
        }
        "rec_guestbook" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "14 Oktober 2023 • 02:14 — Raka — Kamar 13 / Sari — Kamar 13. Di sudut halaman tergores angka merah pertama: [ 2 ].",
                onShowFlag = StoryFlag.GUESTBOOK_READ,
                sfx = "chime",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Sari...? Kenapa nama kami berdua ada di halaman yang sudah menguning ini?",
            ),
            DialogueLine(
                speaker = Speaker.DARMO,
                text = "\"Jangan buka terlalu lama! Cepat cari Naya di Kamar 04—dia punya catatan kebakaran itu.\"",
            ),
        )
        "rec_phone" -> if (StoryFlag.PHONE_ANSWERED !in flags) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "KRIIIIING...! Telepon meja resepsionis berdering. Tak ada jawaban selain suara napas berat.",
                    sfx = "phone",
                ),
                DialogueLine(
                    speaker = Speaker.SARI,
                    text = "\"Pak Darmo... tolong kembalikan adik saya.\"",
                    onShowFlag = StoryFlag.PHONE_ANSWERED,
                    glitch = true,
                    sfx = "twist",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Itu suara Kak Sari! Kenapa ia terdengar begitu jauh?",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Gagang telepon hanya mengeluarkan desis statis pelan.",
                ),
            )
        }
        "rec_clock" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jam resepsionis juga membeku di angka 02:14.",
            ),
        )
        "rec_cabinet" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Deretan kait kunci berdebu. Kait 01, 02, 03, 04, 05, dan 13 kosong.",
            ),
        )
        "rec_drawer" -> when {
            ItemId.BRASS_KEY in items && ItemId.OLD_FUSE !in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kunci Kuningan membuka laci '01'! Kamu menemukan Sekring Tua dan Sobekan Catatan Sari.",
                    grantItem = ItemId.OLD_FUSE,
                    onShowFlag = StoryFlag.OLD_FUSE_TAKEN,
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.SARI,
                    text = "\"Aku menarik tangannya ke jendela, tapi pintu besi roboh... Raka mendorongku keluar agar aku hidup.\"",
                    grantItem = ItemId.TORN_DIARY,
                    onShowFlag = StoryFlag.DIARY_READ,
                ),
            )
            ItemId.OLD_FUSE in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Laci sudah kosong.",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Laci bertanda '01'. Kuncinya tersembunyi di lantai retak Kamar 02.",
                    sfx = "locked",
                ),
            )
        }

        // ---- BAB 2: NAYA (PERPUSTAKAAN -> ARSIP) ----
        "npc_naya" -> when {
            currentRoom == RoomId.LIBRARY && StoryFlag.MET_NAYA !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Kamu akhirnya datang. Aneh... kamu sangat mirip dengan seseorang yang pernah kulihat di foto kebakaran.\"",
                    chapterTitle = "BAB 2 — Catatan yang Disembunyikan",
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Pada 14 Oktober 2023 terjadi kebakaran besar. Laporan resmi bilang hanya satu orang selamat. Yang meninggal... Raka.\"",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Ini salah! Aku masih hidup!",
                    glitch = true,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Dari balik rak terdengar suara mirip Naya: \"Raka, kemari. Aku menemukan sesuatu.\"",
                    glitch = true,
                    sfx = "twist",
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Jangan jawab! Aku tidak mengatakan apa-apa.\"",
                ),
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Rak buku bergerak sendiri dan sebuah buku jatuh terbuka: DIA TIDAK PERNAH PERGI.",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Aku duluan mengecek lemari di Ruang Arsip (Kamar 03)! Susul aku ke sana sekarang.\"",
                    onShowFlag = StoryFlag.MET_NAYA,
                ),
            )
            StoryFlag.RATNA_CONFESSED in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Sekarang semuanya nyambung: duka 2016 Kirana dan kebakaran 2023 bertemu di pukul 02:14. Aku ikut berjaga di balik pintumu saat kamu masuk Kamar 13!\"",
                ),
            )
            StoryFlag.MEDICAL_READ in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Kamu dengar suara tadi? Dia meniru Sari... Cepat temui Ibu Ratna di Taman Melati lewat pintu kanan ini!\"",
                ),
            )
            StoryFlag.ARCHIVE_VISITED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Kamu mengikuti suara itu? Tempat ini memang suka memakai suara orang yang kita kenal.\"",
                    onShowFlag = StoryFlag.ARCHIVE_VISITED,
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Aku sudah menemukan kliping 2016 di dekat peti situ—tapi Laporan 2023 terkunci di Lemari Arsip. Kita butuh Kunci Kuningan (Kamar 02) → Laci (01) → Sekring Tua (di sini)!\"",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Urutannya: Kunci Kuningan (Kamar 02) → Laci '01' (Kamar 01) → Pasang Sekring di sini → Buka Arsip 2023.\"",
                ),
            )
        }
        "sto_clipping" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Koran 2016: TAMU DITEMUKAN MENINGGAL DI KAMAR 13 — Korban meninggal sambil memegang cermin retak.",
            ),
            DialogueLine(
                speaker = Speaker.NAYA,
                text = "\"Ini yang membuatku datang menyelidiki. Ada sesuatu yang jauh lebih tua sebelum kebakaran 2023.\"",
            ),
        )
        "sto_fusebox" -> when {
            StoryFlag.FUSE_FIXED in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Sekring stabil. Lampu indikator hijau menyala hangat.",
                ),
            )
            ItemId.OLD_FUSE in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Sekring Tua terpasang! Listrik Penginapan Melati kembali menyala!",
                    onShowFlag = StoryFlag.FUSE_FIXED,
                    sfx = "switch",
                    triggerLightning = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kunci magnetik Lemari Arsip terbuka! Saatnya membaca kebenaran 2023.",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Sekring utama hangus. Ambil Sekring Tua di laci Resepsionis Kamar 01.",
                    sfx = "locked",
                ),
            )
        }
        "sto_archive" -> when {
            StoryFlag.FUSE_FIXED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Lemari Arsip terkunci listrik. Pasang Sekring Tua di kotak sekring dulu.",
                    sfx = "locked",
                ),
            )
            ItemId.MEDICAL_FILE !in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "15 OKT 2023 — Sari: SELAMAT. Raka: MENINGGAL di Kamar 13. Saksi: Ibu Ratna. Angka tinta merah: [ 4 ].",
                    grantItem = ItemId.MEDICAL_FILE,
                    onShowFlag = StoryFlag.MEDICAL_READ,
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kalau aku sudah meninggal... kenapa aku masih di sini?",
                ),
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "BRAK! Pintu lemari membanting dan lampu padam sesaat. Langkah kaki lambat berjalan di antara lemari.",
                    sfx = "locked",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Tepat di belakang Raka: \"Adik... kamu sudah menemukan jawabannya?\"",
                    glitch = true,
                    sfx = "heartbeat",
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "(Memegang lengan Raka) \"Jangan menoleh! Itu bukan kakakmu.\"",
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Lampu menyala! Sosok bertopeng putih retak berdiri di ujung ruangan, menunjuk Raka, lalu lenyap.",
                    glitch = true,
                    sfx = "twist",
                    triggerLightning = true,
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Dia tahu kita mencari tahu... Cepat temui Ibu Ratna di Taman Melati lewat pintu belakang ruangan ini!\"",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Angka ketiga: [ 4 ]. Saksi: Ibu Ratna (Taman Melati).",
                ),
            )
        }
        "sto_crates" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Pintu kanan menuju Taman Melati tempat Ibu Ratna terakhir terlihat.",
            ),
        )
        "lib_books" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Kumpulan berita kebakaran lama dan peta Kamar 01–05. Satu halaman ditandai: 'Pukul 02:14'.",
            ),
        )
        "lib_piano" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Nada lembut piano tua ini mengingatkan lagu tidur yang dulu sering dinyanyikan Kak Sari.",
                sfx = "chime",
            ),
        )
        "lib_note" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "3 angka gembok Kamar 13: Buku Tamu (01) • Cermin Retak (02) • Laporan Arsip (03).",
                onShowFlag = StoryFlag.LIBRARY_NOTE_READ,
            ),
        )

        // ---- BAB 3 & 4: IBU RATNA (TAMAN -> PAVILIUN DOA) ----
        "npc_ratna" -> when {
            currentRoom == RoomId.GARDEN && StoryFlag.MET_RATNA_GARDEN !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Kamu akhirnya datang juga. Sulit melupakan seseorang yang pernah meninggal di depan mata.\"",
                    chapterTitle = "BAB 3 — Orang yang Masih Mengingat",
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Sejak 2016 ada sesuatu yang lebih buruk daripada arwah orang mati: sesuatu yang belajar menjadi seperti mereka.\"",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Kumpulkan 4 benda untuk membuka Kamar 13: Pita Merah Sari, Foto Keluarga, Laporan Kebakaran, dan Jimat Melati.\"",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Jangan anggap semua suara adalah musuh. Mungkin ada seseorang yang benar-benar mencoba menyelamatkanmu.\"",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Bunga melati bergerak tanpa angin! Suara anak kecil: \"Ibu... kenapa Ibu membiarkan dia pulang? Ibu juga tahu apa yang terjadi tahun 2016...\"",
                    sfx = "twist",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "(Wajah memucat) \"Jangan dengarkan. Pergi cari Pita Merah di Kamar Sari (02). Aku akan menunggumu di Paviliun Doa (Kamar 05).\"",
                    onShowFlag = StoryFlag.MET_RATNA_GARDEN,
                ),
            )
            StoryFlag.RATNA_CONFESSED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Sudah waktunya aku jujur, Nak... Anak kecil yang memanggilku di taman tadi adalah Kirana, putriku sendiri.\"",
                    chapterTitle = "BAB 4 — Benda-Benda yang Tertinggal",
                    onShowFlag = StoryFlag.MET_RATNA,
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Pada 2016 ia meninggal di Kamar 13 sambil memeluk cermin retak itu. Karena aku tak sanggup melepasnya, cermin itu kubiarkan tetap utuh.\"",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Dukaku memberi makan entitas di balik kaca—hingga akhirnya menyatu dengan kebakaran 2023 tepat pukul 02:14.\"",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Pita Merah, Foto Keluarga, Laporan, dan Jimat Melati siap melindungimu. Di Kamar 13 nanti... pastikan ia punya bayangan!\"",
                    onShowFlag = StoryFlag.RATNA_CONFESSED,
                ),
            )
            hasAllFourEvidence(items) -> listOf(
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Keempat benda itu sudah lengkap di tanganmu. Buka gembok Kamar 13 dengan kode 2-9-4... dan sampaikan maafku pada Kirana.\"",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Pastikan Pita Merah (02), Foto (02), Laporan (03), dan Jimat Melati (Taman) lengkap sebelum masuk Kamar 13.\"",
                ),
            )
        }
        "gar_bench" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = if (StoryFlag.MET_RATNA_GARDEN in flags) {
                    "Di bangku kayu kosong tempat Ibu Ratna duduk tadi, hanya tertinggal sekuntum bunga melati yang menghitam."
                } else {
                    "Bangku kayu tua dikelilingi melati liar yang basah oleh hujan."
                },
            ),
        )
        "gar_well" -> listOf(
            DialogueLine(
                speaker = Speaker.WHISPER,
                text = "Pantulan air sumur memperlihatkan cermin retak yang menenggelamkan cahaya bulan.",
                sfx = "splash",
                onShowFlag = StoryFlag.WELL_CHECKED,
            ),
        )
        "gar_bush" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Bunga melati putih bergerak pelan meski tak ada angin.",
            ),
        )
        "gar_memorial" -> listOf(
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Maaf Kakak selalu datang malam hari, Dek. Kakak sudah baik-baik saja. Kamu boleh beristirahat.\"",
                onShowFlag = StoryFlag.MEMORIAL_READ,
            ),
        )
        "gar_note" -> if (ItemId.JASMINE_CHARM !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kamu menemukan Jimat Melati yang hangat di bawah hujan!",
                    grantItem = ItemId.JASMINE_CHARM,
                    onShowFlag = StoryFlag.JASMINE_CHARM_TAKEN,
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Suara lembut Kirana: \"Bukan aku yang menyakitimu... Entitas di balik cermin hanya memakai suaraku agar Ibu terus bersedih.\"",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kelopak melati putih basah oleh hujan dingin.",
                ),
            )
        }
        "cha_altar" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Rangkaian melati segar dan lilin doa menyala tenang—harumnya menenangkan pikiran Raka.",
                onShowFlag = StoryFlag.CHAPEL_ALTAR_CHECKED,
                sfx = "chime",
            ),
        )
        "cha_candles" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Tiga lilin putih menyala tenang di sudut Paviliun Doa.",
            ),
        )
        "cha_plaque" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "\"Untuk Raka (19), yang memilih mendorong kakaknya keluar dari api, 14 Oktober 2023. Dan untuk Kirana (2016), semoga pulang dalam damai.\"",
            ),
        )

        // ---- BAB 4: KAMAR SARI (02) ----
        "sari_floorboard" -> if (ItemId.BRASS_KEY !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Di balik papan retak ada Kunci Kuningan '01'! Aku bisa membuka laci Kamar 01 sekarang.",
                    grantItem = ItemId.BRASS_KEY,
                    onShowFlag = StoryFlag.BRASS_KEY_TAKEN,
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Langkah berat menggema di Koridor Utama... Sosok bertopeng mulai berpatroli!",
                    glitch = true,
                    sfx = "heartbeat",
                    triggerShake = true,
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Celah papan lantai sudah kosong.",
                ),
            )
        }
        "sari_photo" -> if (ItemId.FAMILY_PHOTO !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Foto ulang tahun Raka & Sari. Di belakang bahu Sari tampak sosok bertopeng—anehnya ia tidak memiliki bayangan di karpet!",
                    grantItem = ItemId.FAMILY_PHOTO,
                    onShowFlag = StoryFlag.PHOTO_TAKEN,
                    glitch = true,
                    sfx = "twist",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Foto bukti ini kusimpan erat. Pesan Pak Darmo benar soal bayangan.",
                ),
            )
        }
        "sari_mirror" -> if (StoryFlag.FUSE_FIXED in flags && ItemId.RED_RIBBON !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Bisikan lembut Kirana dari kaca: \"Lihat di belakang bingkainya... ini milik kakakmu.\"",
                    showMirrorArt = true,
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Pita Merah milik Kak Sari! Di sudut kaca terukir angka kedua: [ 9 ]. Kode lengkap gembok: 2 - 9 - 4!",
                    grantItem = ItemId.RED_RIBBON,
                    onShowFlag = StoryFlag.RED_RIBBON_TAKEN,
                    showMirrorArt = true,
                    sfx = "pickup",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Di debu cermin terukir angka kedua: [ 9 ]. Nyalakan listrik di Kamar 03 dulu untuk melihat benda di balik bingkai.",
                    onShowFlag = StoryFlag.MIRROR_CHECKED,
                    showMirrorArt = true,
                ),
            )
        }
        "sari_bed" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Kelopak melati segar tertata rapi di atas bantal. Aku ingat tawa Kak Sari saat kami menyiapkan kue ulang tahunku ke-19 malam itu.",
            ),
        )

        // ---- BAB 5: FINALE DI KAMAR 13 ----
        "r13_mirror" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Cermin oval retak 2016 memantulkan api 2023 tepat di pukul 02:14. Di sudutnya ada bayangan Kirana yang tersenyum samar.",
                showMirrorArt = true,
            ),
        )
        "r13_tape" -> listOf(
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Raka, terima kasih sudah menyelamatkan hidup Kakak malam itu. Jangan salahkan dirimu lagi—Kakak rela kamu beristirahat.\"",
                onShowFlag = StoryFlag.TAPE_PLAYED,
                sfx = "phone",
            ),
        )
        "r13_sari" -> buildFinaleDialogue(items)
        else -> emptyList()
    }

    private fun buildFinaleDialogue(items: Set<ItemId>): List<DialogueLine> {
        val hasAllFour = hasAllFourEvidence(items)
        val lines = mutableListOf(
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Raka... akhirnya kau mengingat segalanya. Tiga tahun aku berdoa agar kamu lepas dari suara palsu di kamar ini.\"",
                chapterTitle = "BAB 5 — Cermin Retak & Pengorbanan",
                showMirrorArt = true,
                onShowFlag = StoryFlag.CHAPTER_5_SHOWN,
                sfx = "chime",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Kakak... lihat ke lantai. Kamu punya bayangan di bawah cahaya lentera.",
                showMirrorArt = true,
            ),
            DialogueLine(
                speaker = Speaker.WHISPER,
                text = "Krek!! Dari cermin retak merayap sosok bertopeng tanpa bayangan: \"Jangan pergi, Raka! Tinggallah di sini bersamaku!\"",
                glitch = true,
                showMirrorArt = true,
                sfx = "twist",
                triggerShake = true,
                triggerLightning = true,
            ),
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Suara Kirana dari balik kaca: \"Sekarang giliranku membantu Ibu dan kamu, Kakak! Lawan dia dengan kenangan yang nyata!\"",
                showMirrorArt = true,
            ),
        )
        if (hasAllFour) {
            lines.add(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Pita Merah, Foto Ulang Tahun, Laporan 2023, dan Jimat Melati bersinar hangat di tanganku! Aku tidak tertipu lagi!",
                    showMirrorArt = true,
                    sfx = "pickup",
                )
            )
        }
        lines.add(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jarum jam mulai bergetar meninggalkan 02:14. Pilihan mana yang kuambil?",
                showMirrorArt = true,
                choices = listOf(
                    DialogueChoice(
                        label = "Ikuti suara dari cermin (Loop Ending)",
                        nextAction = DialogueAction.TriggerEnding(EndingType.LOOP),
                    ),
                    DialogueChoice(
                        label = "Berpamitan pada Kak Sari (Good Ending)",
                        nextAction = DialogueAction.TriggerEnding(EndingType.LET_GO),
                    ),
                    DialogueChoice(
                        label = "Hancurkan kutukan 2016–2023! (True Ending)",
                        requiresItems = setOf(
                            ItemId.RED_RIBBON,
                            ItemId.FAMILY_PHOTO,
                            ItemId.MEDICAL_FILE,
                            ItemId.JASMINE_CHARM,
                        ),
                        lockedHint = "Butuh 4 benda bukti: Pita Merah, Foto, Laporan & Jimat Melati",
                        nextAction = DialogueAction.TriggerEnding(EndingType.TRUE_TRUTH),
                    ),
                ),
            )
        )
        return lines
    }
}
