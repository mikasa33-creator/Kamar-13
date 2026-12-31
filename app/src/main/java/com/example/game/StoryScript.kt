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
            entries.add(JournalEntry("12. Jimat Melati", "Untaian melati dari Taman Melati. Wanginya membuat suara palsu dari balik kaca terdengar lebih jauh."))
        }
        if (StoryFlag.RATNA_CONFESSED in flags) {
            entries.add(JournalEntry("13. Rahasia 2016: Arman", "Korban 2016 bernama Arman, tamu Kamar 13 yang meninggal sambil memegang cermin retak. Ibu Ratna sempat menutupi catatan itu karena takut nama penginapan hancur—lalu sadar sosok peniru itu bukan Arman."))
        }
        if (StoryFlag.ARMAN_ARCHIVE_FOUND in flags) {
            entries.add(JournalEntry("14. Kliping & Label Nama Arman", "Di dekat peti arsip terselip catatan yang hilang dari buku tamu 2016: nama Arman, Kamar 13, dan laporan pertama bahwa cermin itu berubah pukul 02:14."))
        }
        if (StoryFlag.ARMAN_WARNING_FOUND in flags) {
            entries.add(JournalEntry("15. Peringatan dari Sumur", "Pantulan air sumur tidak mengikuti langit malam. Ada goresan samar di bibir batu: jangan percaya wajah yang memanggil dari dalam kaca."))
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
                    text = "\"Akhirnya Ibu Ratna berani menyebut nama Arman lagi... sejak 2016 aku juga cuma diam, padahal aku tahu kamar itu nggak seharusnya dibuka lagi.\"",
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Kalau kamu sudah bawa semuanya dan tetap mau masuk Kamar 13... lihat dulu lantainya. Pastikan siapa pun di dalam sana punya bayangan.\"",
                ),
            )
            StoryFlag.MEDICAL_READ in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Sudah baca, ya... Aku nggak sanggup jelasin sisanya. Cari Ibu Ratna di belakang sana, cuma dia yang pegang cerita 2016.\"",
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
                    text = "Bapak kenal saya? Penginapan ini memang sudah lama tutup?",
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Sudah lama nggak menerima tamu. Jangan buka buku tamu itu lama-lama.\"",
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Kalau nanti ada orang yang wajahnya mirip seseorang yang kamu kenal... lihat ke lantai. Pastikan dia punya bayangan.\"",
                    sfx = "twist",
                ),
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Tok... tok... tok! Ketukan pelan terdengar dari dalam meja resepsionis.",
                    sfx = "locked",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "(Berbisik) \"Dia sudah dengar kita bicara. Kalau mau tahu soal malam itu, temui Naya. Dia masih ngubek catatan lama di perpustakaan.\"",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Jangan kelamaan di meja ini. Cari Naya di perpustakaan, biar kamu nggak nebak-nebak sendirian.\"",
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
                text = "\"Tutup bukunya... Jangan terlalu lama menatap nama sendiri di situ. Naya pegang berkas kebakaran itu.\"",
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
                    text = "\"Berarti semuanya nyambung. Nama Arman hilang dari arsip 2016, lalu tujuh tahun kemudian kebakaran itu berhenti di angka yang sama: 02:14. Aku tunggu di luar kalau kamu masuk ke sana.\"",
                ),
            )
            StoryFlag.MEDICAL_READ in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Kamu dengar suara tadi? Dia pakai suara Sari. Jangan percaya—temui Ibu Ratna di taman belakang sebelum malam makin aneh.\"",
                ),
            )
            StoryFlag.ARCHIVE_VISITED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Untung kamu nggak ikut suara tadi. Tempat ini hobi memakai suara orang yang paling kita percaya.\"",
                    onShowFlag = StoryFlag.ARCHIVE_VISITED,
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Kliping 2016-nya ketemu di dekat peti sana, tapi laporan 2023 masih terkunci listrik. Kayaknya kita harus cari cara nyalain kotak sekringnya dulu.\"",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Kalau listrik ruang ini hidup lagi, kunci magnetik lemari arsip pasti lepas. Cek catatanmu kalau butuh petunjuk lokasi.\"",
                ),
            )
        }
        "sto_clipping" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Kliping 2016 & halaman buku tamu yang robek — Nama: Arman, Kamar 13. Ditemukan meninggal sambil memegang cermin retak. Catatan pinggir: \"pukul 02:14, bayangan di kaca terlambat bergerak.\"",
                onShowFlag = StoryFlag.ARMAN_ARCHIVE_FOUND,
                sfx = "pickup",
            ),
            DialogueLine(
                speaker = Speaker.NAYA,
                text = "\"Ini alasan aku datang. Nama Arman sengaja dipotong dari arsip publik. Ada sesuatu yang lebih tua di balik cermin itu daripada kebakaran 2023.\"",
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
                    text = "\"Kamu masih berdiri di sini juga... Sulit memang menerima sesuatu yang terjadi terlalu cepat.\"",
                    chapterTitle = "BAB 3 — Orang yang Masih Mengingat",
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Sejak 2016 aku mengira ini cuma amarah orang mati. Ternyata ada sesuatu yang lebih buruk—sesuatu yang belajar meniru suara orang yang kita rindukan.\"",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Kalau kamu mau membuka pintu itu tanpa ikut tertipu, jangan datang dengan tangan kosong. Bawa benda yang memang nyata.\"",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Ranting melati bergetar meski tak ada angin. Terdengar suara serak yang jauh: \"Jangan percaya... kaca itu bukan aku... 2016...\"",
                    sfx = "twist",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "(Wajah menegang) \"...Bukan suaranya. Aku tunggu di Paviliun Doa. Hati-hati kalau ada yang memanggil namamu dari dekat cermin.\"",
                    onShowFlag = StoryFlag.MET_RATNA_GARDEN,
                ),
            )
            StoryFlag.RATNA_CONFESSED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Dulu aku menutupi kematian tamu tahun 2016 itu... namanya Arman. Aku takut nama baik Penginapan Melati hancur.\"",
                    chapterTitle = "BAB 4 — Benda-Benda yang Tertinggal",
                    onShowFlag = StoryFlag.MET_RATNA,
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Dia ditemukan di Kamar 13 sambil memeluk cermin retak. Awalnya aku pikir arwahnya yang mengganggu tempat ini... sampai aku sadar dia justru menulis peringatan.\"",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Yang memakai suaramu dan kakakmu bukan Arman. Cermin itu cuma celahnya—sejak 2016 sampai api berhenti pukul 02:14.\"",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Genggam bukti yang nggak bisa diubahnya. Dan kalau nanti kamu melihat sosok yang dikenal... periksa bayangannya di lantai.\"",
                    onShowFlag = StoryFlag.RATNA_CONFESSED,
                ),
            )
            hasAllFourEvidence(items) -> listOf(
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Keempat benda itu sudah bersamamu. Jangan dengarkan janji manis dari balik kaca... dan kalau kamu menemukan peringatan Arman, jangan lupakan namanya.\"",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Masih ada benda yang tertinggal. Sosok di balik cermin itu paling kuat saat kita cuma mengandalkan rindu.\"",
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
                text = "Pantulan air sumur tidak memantulkan langit. Sesaat terlihat wajah asing menempel di balik air—lalu muncul goresan samar di bibir batu: \"A. 2016 — JANGAN JAWAB CERMIN.\"",
                sfx = "splash",
                onShowFlag = StoryFlag.WELL_CHECKED,
            ),
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Terselip label kunci berkarat di sela lumut sumur: ARMAN — 13. Dia bukan memburu tamu baru... dia berusaha memperingatkan.",
                onShowFlag = StoryFlag.ARMAN_WARNING_FOUND,
                sfx = "pickup",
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
                    text = "Kamu menemukan Jimat Melati yang masih hangat di tengah hujan dingin.",
                    grantItem = ItemId.JASMINE_CHARM,
                    onShowFlag = StoryFlag.JASMINE_CHARM_TAKEN,
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Aroma melati itu terasa seperti rumah. Suara samar di angin berhenti meniru Kak Sari: \"Bukan kami yang memanggilmu pulang ke kaca itu.\"",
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
                text = "\"Untuk Raka (19), yang memilih mendorong kakaknya keluar dari api, 14 Oktober 2023. Dan untuk Arman (2016), tamu yang namanya sempat dihapus.\"",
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
                    text = "Catatan perawatan tua terselip di balik bingkai kaca: \"Retak sejak 2016, jangan hadapkan ke lorong — A.\" Di belakangnya tergantung pita milik Sari.",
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
                text = "Cermin oval retak itu memantulkan kamar yang terasa selangkah terlambat. Di sudut kaca tampak bayangan seorang pria asing menunjuk ke lantai—ke arah yang tak punya bayangan.",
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
        "r13_sari" -> buildFinaleDialogue(flags, items)
        else -> emptyList()
    }

    private fun buildFinaleDialogue(flags: Set<StoryFlag>, items: Set<ItemId>): List<DialogueLine> {
        val hasAllFour = hasAllFourEvidence(items)
        val hasArmanTruth = StoryFlag.ARMAN_ARCHIVE_FOUND in flags && StoryFlag.ARMAN_WARNING_FOUND in flags
        val lines = mutableListOf(
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Raka... akhirnya kamu mengingat malam itu. Tiga tahun aku datang cuma supaya kamu tahu aku selamat.\"",
                chapterTitle = "BAB 5 — Cermin Retak & Pengorbanan",
                showMirrorArt = true,
                onShowFlag = StoryFlag.CHAPTER_5_SHOWN,
                sfx = "chime",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Kak... lihat ke lantai. Bayangan Kakak masih ada di situ.",
                showMirrorArt = true,
            ),
            DialogueLine(
                speaker = Speaker.WHISPER,
                text = "Krek. Dari celah cermin merayap sosok bertopeng tanpa bayangan. \"Jangan pergi, Raka. Tinggal di sini saja bersamaku.\"",
                glitch = true,
                showMirrorArt = true,
                sfx = "twist",
                triggerShake = true,
                triggerLightning = true,
            ),
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Di kaca yang bergetar muncul pantulan asing yang tidak ikut berteriak—sosok pria 2016 itu menunjuk pada benda nyata di genggaman Raka.",
                showMirrorArt = true,
            ),
        )
        if (hasAllFour) {
            lines.add(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Pita Merah, Foto Ulang Tahun, Laporan 2023, dan Jimat Melati semuanya nyata. Suara itu tidak bisa memalsukan satu pun dari mereka.",
                    showMirrorArt = true,
                    sfx = "pickup",
                )
            )
        }
        val choices = mutableListOf(
            DialogueChoice(
                label = "Ikuti suara dari cermin (Loop Ending)",
                nextAction = DialogueAction.TriggerEnding(EndingType.LOOP),
            ),
            DialogueChoice(
                label = "Berpamitan pada Kak Sari (Good Ending)",
                nextAction = DialogueAction.TriggerEnding(EndingType.LET_GO),
            ),
            DialogueChoice(
                label = "Hancurkan tipuan cermin 2016–2023 (True Ending)",
                requiresItems = setOf(
                    ItemId.RED_RIBBON,
                    ItemId.FAMILY_PHOTO,
                    ItemId.MEDICAL_FILE,
                    ItemId.JASMINE_CHARM,
                ),
                lockedHint = "Butuh 4 benda bukti: Pita Merah, Foto, Laporan & Jimat Melati",
                nextAction = DialogueAction.TriggerEnding(EndingType.TRUE_TRUTH),
            ),
        )
        if (hasAllFour && hasArmanTruth) {
            choices.add(
                DialogueChoice(
                    label = "Panggil nama Arman & lepaskan Tamu Terakhir (Secret Ending)",
                    requiresItems = setOf(
                        ItemId.RED_RIBBON,
                        ItemId.FAMILY_PHOTO,
                        ItemId.MEDICAL_FILE,
                        ItemId.JASMINE_CHARM,
                    ),
                    nextAction = DialogueAction.TriggerEnding(EndingType.SECRET),
                )
            )
        }
        lines.add(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jarum jam mulai bergetar meninggalkan 02:14. Apa yang harus kulakukan?",
                showMirrorArt = true,
                choices = choices,
            )
        )
        return lines
    }
}
