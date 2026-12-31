package com.example.game

object StoryScript {

    const val PADLOCK_CODE = "294"

    fun prologue(): List<PrologueSlide> = listOf(
        PrologueSlide(
            timestamp = "MALAM KEBAKARAN • 14 OKT 2023",
            title = "Dua Bersaudara",
            speaker = Speaker.NARRATOR,
            text = "Raka (19) dan kakaknya, Sari (23), menginap di Penginapan Melati untuk merayakan ulang tahun Raka. Tepat pukul 02:14, kebakaran melanda lantai atas—waktu yang sama ketika cermin Kamar 13 pertama kali memantulkan sesuatu yang tidak berada di ruangan.",
            portrait = PortraitId.NONE,
            backdrop = PrologueBackdrop.RAIN_HALL,
            sfx = "thunder",
        ),
        PrologueSlide(
            timestamp = "DETIK TERAKHIR • 02:14",
            title = "Satu Keputusan",
            speaker = Speaker.SARI,
            text = "\"Raka! Pegang tanganku—jendelanya sudah terbuka!\" Pintu besi roboh memutus jalan mereka. Raka mendorong Sari melewati jendela agar kakaknya selamat, lalu tertinggal di dalam kamar.",
            portrait = PortraitId.SARI,
            backdrop = PrologueBackdrop.FLASHBACK_MIRROR,
            sfx = "heartbeat",
        ),
        PrologueSlide(
            timestamp = "TIGA TAHUN KEMUDIAN • 02:14",
            title = "Terbangun Lagi",
            speaker = Speaker.RAKA,
            text = "Aku tersentak bangun di koridor Penginapan Melati tanpa tahu bagaimana aku sampai di sini. Kepalaku kosong... yang kuingat cuma satu pesan suara dari nomor lama Kak Sari.",
            portrait = PortraitId.RAKA,
            backdrop = PrologueBackdrop.RAIN_HALL,
            sfx = "phone",
        ),
        PrologueSlide(
            timestamp = "PESAN SUARA • 00:08",
            title = "Peringatan",
            speaker = Speaker.WHISPER,
            text = "\"Raka, carilah kebenarannya sebelum membuka Kamar 13. Jangan langsung percaya suara yang memanggil namamu di balik cermin.\"",
            portrait = PortraitId.SHADOW,
            backdrop = PrologueBackdrop.FLASHBACK_MIRROR,
            glitch = true,
            sfx = "twist",
        ),
        PrologueSlide(
            timestamp = "TUJUANMU",
            title = "Enam Pintu, Satu Malam",
            speaker = Speaker.NARRATOR,
            text = "Di sekeliling koridor ini ada lima kamar terbuka dan beberapa orang yang terjebak dalam kenangan malam itu. Bicaralah pada mereka, kumpulkan petunjuk, dan temukan kunci menuju Kamar 13.",
            portrait = PortraitId.NONE,
            backdrop = PrologueBackdrop.RAIN_HALL,
            sfx = "door",
        ),
    )

    fun intro(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            text = "Hujan mengguyur atap Penginapan Melati. Lampu dinding berkelip redup, sementara jam raksasa di sudut koridor membeku di angka 02:14.",
            chapterTitle = "BABAK I — Penginapan yang Berhenti",
            sfx = "thunder",
            triggerLightning = true,
        ),
        DialogueLine(
            speaker = Speaker.RAKA,
            text = "Tempat ini begitu sunyi... Tapi dari balik pintu Kamar 01 di sebelah kiri, terdengar suara orang batuk pelan.",
        ),
        DialogueLine(
            speaker = Speaker.RAKA,
            text = "Aku harus mulai dengan memeriksa Kamar 01 dan bicara dengan penjaga di sana. Kalau tersesat, aku selalu bisa membuka Peta atau Jurnal.",
            onShowFlag = StoryFlag.INTRO_DONE,
        ),
    )

    fun computeObjective(flags: Set<StoryFlag>, items: Set<ItemId>): String = when {
        StoryFlag.ROOM13_UNLOCKED in flags -> "Masuki Kamar 13 (atas tengah) dan hadapi akhirnya."
        StoryFlag.MEDICAL_READ in flags && StoryFlag.MET_RATNA !in flags -> "Temui Ibu Ratna di Kamar 05 (atas kanan) untuk tahu asal kutukan."
        StoryFlag.MEDICAL_READ in flags && ItemId.JASMINE_CHARM !in items -> "Ambil Jimat Melati di Taman Melati (belakang Kamar 03)."
        StoryFlag.MEDICAL_READ in flags -> "Buka gembok Kamar 13 dengan kode 2-9-4."
        StoryFlag.FUSE_FIXED in flags -> "Buka Arsip Kebakaran (Kamar 03) & cek Cermin (Kamar 02)."
        ItemId.OLD_FUSE in items -> "Pasang Sekring Tua di Kotak Sekring Kamar 03 (kanan)."
        ItemId.BRASS_KEY in items -> "Buka laci terkunci di meja Resepsionis (Kamar 01)."
        StoryFlag.GUESTBOOK_READ in flags && StoryFlag.MET_NAYA !in flags -> "Cari Kunci Kuningan di Kamar 02 (atas kiri) & temui Naya di Kamar 04."
        StoryFlag.GUESTBOOK_READ in flags -> "Cari Kunci Kuningan di lantai retak Kamar 02 (atas kiri)."
        StoryFlag.MET_DARMO in flags -> "Periksa Buku Tamu di meja Resepsionis (Kamar 01)."
        else -> "Masuk ke Kamar 01 (kiri) dan temui Pak Darmo."
    }

    fun computeObjectiveRoom(flags: Set<StoryFlag>, items: Set<ItemId>): RoomId = when {
        StoryFlag.ROOM13_UNLOCKED in flags -> RoomId.ROOM_13
        StoryFlag.MEDICAL_READ in flags && StoryFlag.MET_RATNA !in flags -> RoomId.CHAPEL
        StoryFlag.MEDICAL_READ in flags && ItemId.JASMINE_CHARM !in items -> RoomId.GARDEN
        StoryFlag.MEDICAL_READ in flags -> RoomId.HALL
        StoryFlag.FUSE_FIXED in flags -> if (ItemId.MEDICAL_FILE !in items) RoomId.STORAGE else RoomId.SARI_ROOM
        ItemId.OLD_FUSE in items -> RoomId.STORAGE
        ItemId.BRASS_KEY in items -> RoomId.RECEPTION
        StoryFlag.GUESTBOOK_READ in flags -> RoomId.SARI_ROOM
        else -> RoomId.RECEPTION
    }

    fun computeJournalEntries(flags: Set<StoryFlag>, items: Set<ItemId>): List<JournalEntry> {
        val entries = mutableListOf<JournalEntry>()
        entries.add(
            JournalEntry(
                title = "01. Malam yang Terhenti (02:14)",
                body = "Aku terbangun di Penginapan Melati tanpa ingatan utuh. Tujuanku mencari tahu apa yang menimpa aku dan Kak Sari setelah kebakaran 14 Oktober 2023.",
            )
        )
        if (StoryFlag.MET_DARMO in flags) {
            entries.add(
                JournalEntry(
                    title = "02. Kesaksian Pak Darmo",
                    body = "Pak Darmo mengaku tetap berjaga karena pernah berjanji kepada Sari untuk menjaga penginapan tetap terkunci pada malam peringatan. Ia tahu Raka meninggal, tetapi takut menyebutkannya sebelum Raka menemukan bukti sendiri.",
                )
            )
        }
        if (StoryFlag.GUESTBOOK_READ in flags) {
            entries.add(
                JournalEntry(
                    title = "03. Buku Tamu & Angka [ 2 ]",
                    body = "Tertulis namaku sendiri: 'Raka & Sari — Kamar 13 (14 Okt 2023)'. Di sudut halaman tergores angka merah pertama: 2.",
                )
            )
        }
        if (StoryFlag.MET_NAYA in flags) {
            entries.add(
                JournalEntry(
                    title = "04. Kronologi Menurut Naya",
                    body = "Naya adalah jurnalis lepas yang menyelidiki kejanggalan laporan kebakaran 2023 setelah menemukan arsip 2016 yang dihapus dari katalog. Ia mengunci diri di penginapan saat mencari bukti, lalu menyadari bahwa tempat itu tidak membiarkannya pergi.",
                )
            )
        }
        if (ItemId.BRASS_KEY in items) {
            entries.add(
                JournalEntry(
                    title = "05. Kunci '01' & Sosok di Lorong",
                    body = "Kunci Kuningan ditemukan di bawah lantai retak Kamar 02. Begitu diambil, sosok gelap bertopeng mulai berpatroli di Koridor Utama.",
                )
            )
        }
        if (ItemId.FAMILY_PHOTO in items) {
            entries.add(
                JournalEntry(
                    title = "06. Foto Ulang Tahun yang Aneh",
                    body = "Di belakang bahu Kak Sari dalam foto ulang tahunku, tampak bayangan jangkung tanpa wajah. Wajahku sendiri nyaris terhapus oleh abu.",
                )
            )
        }
        if (StoryFlag.FUSE_FIXED in flags) {
            entries.add(
                JournalEntry(
                    title = "07. Listrik Kembali Menyala",
                    body = "Sekring Tua dari laci Resepsionis dipasang di Kamar 03. Kunci magnetik Lemari Arsip terbuka, dan Cermin retak di Kamar 02 kini dapat diperiksa lebih jelas.",
                )
            )
        }
        if (StoryFlag.MIRROR_CHECKED in flags || ItemId.RED_RIBBON in items) {
            entries.add(
                JournalEntry(
                    title = "08. Cermin Retak & Angka [ 9 ]",
                    body = "Di debu cermin Kamar 02 terukir angka kedua: 9." +
                        if (ItemId.RED_RIBBON in items) " Di belakang bingkainya kuselamatkan Pita Merah milik Kak Sari." else "",
                )
            )
        }
        if (StoryFlag.MEDICAL_READ in flags) {
            entries.add(
                JournalEntry(
                    title = "09. Kebenaran di Arsip Kebakaran [ 4 ]",
                    body = "Laporan 15 Okt 2023 menyatakan Kak Sari SELAMAT, sedangkan aku (Raka) meninggal di Kamar 13. Kode gembok lengkap: 2 - 9 - 4.",
                )
            )
        }
        if (StoryFlag.MET_RATNA in flags) {
            entries.add(
                JournalEntry(
                    title = "10. Kisah Ibu Ratna tentang Kamar 13",
                    body = "Arman meninggal pada 2016 sambil menggenggam cermin retak. Ia bukan sosok peniru; ia meninggalkan peringatan tentang entitas yang memakai cermin untuk meniru orang yang dirindukan.",
                )
            )
        }
        if (StoryFlag.ARMAN_ARCHIVE_FOUND in flags) {
            entries.add(
                JournalEntry(
                    title = "12. Arsip Arman (2016)",
                    body = "Kliping lama mencatat kematian Arman di Kamar 13. Catatan petugas menyebut pantulan yang bergerak sendiri. Arman mungkin telah mengetahui keberadaan peniru sebelum kebakaran 2023.",
                )
            )
        }
        if (StoryFlag.ARMAN_WARNING_FOUND in flags) {
            entries.add(
                JournalEntry(
                    title = "13. Peringatan dari Sumur",
                    body = "Pantulan Arman menunjuk ke cermin dan meninggalkan pesan: jangan menjawab panggilan yang memakai suara orang yang dicintai. Ini membuktikan ia mencoba memperingatkan orang lain.",
                )
            )
        }
        if (ItemId.JASMINE_CHARM in items) {
            entries.add(
                JournalEntry(
                    title = "11. Jimat Melati dari Taman",
                    body = "Kak Sari meninggalkan untaian melati segar di Taman belakang setiap tahun. Jimat ini melindungi ingatanku dari suara palsu di Kamar 13.",
                )
            )
        }
        return entries
    }

    fun inspect(
        targetId: String,
        flags: Set<StoryFlag>,
        items: Set<ItemId>,
    ): List<DialogueLine> = when (targetId) {
        // ---- NPC: PAK DARMO (RECEPTION) ----
        "npc_darmo" -> when {
            StoryFlag.MEDICAL_READ in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Kamu sudah tahu siapa yang sebenarnya tak pulang malam itu, ya, Nak? Aku ikut sedih... sejak 2023, aku cuma menjaga gerbang supaya Kak Sari bisa berkunjung dengan tenang.\"",
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Sebelum membuka Kamar 13 dengan kode 2-9-4, mampirlah dulu ke Paviliun Doa (Kamar 05). Ibu Ratna tahu cara mematahkan peniru itu.\"",
                ),
            )
            StoryFlag.FUSE_FIXED in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Bagus! Lampu sudah menyala lagi. Sekarang cepat periksa Lemari Arsip di Kamar 03, lalu lihat lagi cermin di Kamar 02.\"",
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Hati-hati di koridor—redupkan Lenteramu kalau bayangan bertopeng itu mendekat.\"",
                ),
            )
            StoryFlag.MET_DARMO !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Akhirnya ada yang masuk juga... Aku Pak Darmo, penjaga malam Penginapan Melati. Maaf lampunya redup sejak kebakaran besar tahun 2023.\"",
                    onShowFlag = StoryFlag.MET_DARMO,
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Pak, kenapa jam di lobi dan di lorong sama-sama berhenti di 02:14?",
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Karena malam itu memang belum selesai, Nak. Lihat saja Buku Tamu di meja sebelahku. Setelah itu, temui juga Naya di Kamar 04—dia jurnalis yang mencatat semuanya dengan rapi.\"",
                ),
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Satu pesan dariku: kalau nanti muncul bayangan bertopeng di Koridor Utama, matikan terangnya Lentera atau masuklah ke lemari kayu.\"",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.DARMO,
                    text = "\"Cek Buku Tamu di sebelahku untuk angka pertama gembok. Untuk ringkasan lengkap kejadian 2023, Naya menunggu di Kamar 04 (bawah kanan lorong).\"",
                ),
            )
        }

        // ---- NPC: NAYA (LIBRARY / KAMAR 04) ----
        "npc_naya" -> when {
            StoryFlag.MEDICAL_READ in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Jadi catatanku benar. Laporan resmi 15 Okt 2023 mencatat satu korban di Kamar 13: Raka. Kak Sari selamat karena kamu mendorongnya keluar jendela.\"",
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Tapi dengar ini baik-baik—kamu BUKAN satu-satunya arwah di sini. Ada sosok peniru di balik cermin Kamar 13. Temui Ibu Ratna di Kamar 05 dan bawa Pita Merah + Jimat Melati!\"",
                ),
            )
            StoryFlag.MET_NAYA !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Eh, kamu Raka, kan? Tenang, aku Naya—jurnalis lepas yang meliput kebakaran Penginapan Melati. Malam aku datang kemari untuk foto terakhir, pintunya mengunci sendiri.\"",
                    onShowFlag = StoryFlag.MET_NAYA,
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Naya, kepalaku benar-benar bingung. Bisa jelaskan singkat apa yang sebenarnya terjadi di sini?",
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Tentu. Ringkasnya ada tiga fakta penting: Pertama, tanggal 14 Okt 2023 terjadi kebakaran hebat tepat pukul 02:14 di Kamar 13.\"",
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Kedua, laporan kepolisian aslinya tersimpan di Lemari Arsip Kamar 03, tapi terkunci listrik. Kamu butuh Kunci Kuningan (Kamar 02) → Laci Resepsionis (Kamar 01) → Sekring Tua (Kamar 03).\"",
                ),
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Ketiga, kalau kamu ingin tahu mengapa penginapan ini terasa 'hidup', bicaralah dengan pemilik lamanya, Ibu Ratna, di Kamar 05.\"",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NAYA,
                    text = "\"Urutan singkat supaya tidak bingung: (1) Buku Tamu di Kamar 01 → (2) Kunci Kuningan di Kamar 02 → (3) Sekring di laci Kamar 01 → (4) Listrik & Arsip di Kamar 03 → (5) Ibu Ratna di Kamar 05 & Taman Melati.\"",
                ),
            )
        }

        // ---- NPC: IBU RATNA (CHAPEL / KAMAR 05) ----
        "npc_ratna" -> when {
            StoryFlag.MET_RATNA !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Wangi melati ini selalu membawamu pulang kemari, Nak... Aku Ibu Ratna, pemilik lama Penginapan Melati sebelum kejadian pahit itu.\"",
                    onShowFlag = StoryFlag.MET_RATNA,
                    sfx = "chime",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Bu Ratna... siapa sebenarnya sosok bertopeng yang berkeliaran di lorong? Kenapa ia meniru suara Kak Sari?",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Pada 2016, seorang tamu bernama Arman ditemukan meninggal di Kamar 13 sambil menggenggam cermin retak. Aku dulu mengira arwahnya mengganggu penginapan. Aku salah: ada sesuatu yang lebih tua memakai cermin itu sebagai jalan untuk meniru orang yang dirindukan.\"",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Entitas itu bukan arwah Arman. Ia mempelajari suara, kebiasaan, dan kenangan orang yang dirindukan korbannya. Arman justru meninggalkan tanda peringatan di balik cermin. Jangan percaya suara hanya karena terdengar akrab.\"",
                ),
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Ingatlah dua hal: Kak Sari yang asli tak pernah menyuruhmu melupakan kebenaran. Dan bila kau membawa Pita Merah (Kamar 02), Arsip (Kamar 03), Foto (Kamar 02), serta Jimat Melati (Taman), kutukan itu bisa kau akhiri selamanya.\"",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RATNA,
                    text = "\"Doaku selalu menyertaimu, Raka. Saat kau masuk Kamar 13 nanti, jangan takut membedakan antara cinta kakakmu yang nyata... dan bisikan peniru di balik cermin.\"",
                ),
            )
        }

        // ---- LIBRARY / KAMAR 04 PROPS ----
        "lib_books" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Kliping koran lama tahun 2016: Arman, tamu Kamar 13, ditemukan meninggal sambil menggenggam cermin retak. Catatan petugas menyebut pantulan yang bergerak sendiri.",
                onShowFlag = StoryFlag.ARMAN_ARCHIVE_FOUND,
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jadi bahkan sebelum kebakaran 2023... Kamar 13 memang sudah punya sejarah kelam.",
            ),
        )

        "lib_piano" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Tuts piano kayu itu berdebu, namun nada lembut seperti kotak musik masih terdengar samar saat kau menyentuhnya.",
                sfx = "chime",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Kak Sari dulu suka menyenandungkan lagu tidur ini waktu listrik rumah padam...",
            ),
        )

        "lib_note" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Catatan riset Naya:\n• Angka 1 = Buku Tamu (Kamar 01)\n• Angka 2 = Cermin Retak (Kamar 02)\n• Angka 3 = Laporan Kebakaran (Kamar 03)",
                onShowFlag = StoryFlag.LIBRARY_NOTE_READ,
            ),
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "\"Tiga angka itu membentuk gembok Kamar 13. Jangan lupa cek Peta kalau bingung mencari pintu!\"",
            ),
        )

        // ---- CHAPEL / KAMAR 05 PROPS ----
        "cha_altar" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Meja doa kayu jati dipenuhi rangkaian bunga melati segar dan tiga batang lilin putih yang menyala tenang tanpa tertiup angin.",
                onShowFlag = StoryFlag.CHAPEL_ALTAR_CHECKED,
                sfx = "chime",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Di sini terasa damai sekali... seperti tidak ada lagi rasa sakit dari malam itu.",
            ),
        )

        "cha_candles" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Cahaya lilin hangat menari di dinding batu. Di dekatnya tertulis doa kecil: 'Semoga yang tersesat menemukan jalan pulang.'",
            ),
        )

        "cha_plaque" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Prasasti Peringatan:\n\"Untuk Raka (19), yang memilih mendorong kakaknya keluar dari kobaran api, 14 Oktober 2023.\"",
                sfx = "twist",
            ),
        )

        // ---- HALL ----
        "hall_front_door" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Rantai besi tebal melilit gagang pintu keluar. Dari luar tidak terdengar suara kendaraan—hanya rintik hujan yang berulang.",
                sfx = "locked",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jalan keluar tidak akan terbuka sebelum misteri Kamar 13 selesai.",
            ),
        )

        "hall_note" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Panduan singkat terselip di karpet batik:\n• Kiri: Kamar 01 (Pak Darmo & Resepsionis)\n• Atas kiri: Kamar 02 (Kamar Sari)\n• Kanan: Kamar 03 (Dapur, Arsip & Taman)",
                onShowFlag = StoryFlag.HALL_NOTE_READ,
            ),
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "• Bawah kanan: Kamar 04 (Naya — Ruang Baca)\n• Atas kanan: Kamar 05 (Ibu Ratna — Paviliun Doa)\n• Atas tengah: Kamar 13 (Terkunci gembok 3 angka)",
            ),
        )

        "hall_door_13" -> if (StoryFlag.ROOM13_UNLOCKED !in flags) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Pintu besi tua dengan plakat tembaga '13'. Cat merah di bingkainya mengelupas oleh bekas jelaga api.",
                    sfx = "locked",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Gemboknya butuh tiga digit angka dari petunjuk di Kamar 01, 02, dan 03.",
                    openPadlockAfter = true,
                ),
            )
        } else {
            emptyList()
        }

        // ---- RECEPTION (KAMAR 01) ----
        "rec_guestbook" -> if (StoryFlag.GUESTBOOK_READ !in flags) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Debu kelabu menyelimuti meja resepsionis. Buku Tamu terbuka tepat di halaman paling belakang.",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "14 Oktober 2023 • 02:14\nNama Tamu: Raka & Sari\nNomor Kamar: 13",
                    sfx = "twist",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Ini tulisan tanganku sendiri... kenapa tercatat kami menginap di Kamar 13 tiga tahun lalu?",
                    glitch = true,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Di sudut halaman tergores tinta merah: angka pertama [ 2 ].",
                    onShowFlag = StoryFlag.GUESTBOOK_READ,
                    sfx = "chime",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "14 Okt 2023 • 02:14 — Raka & Sari — Kamar 13. Angka merah pertama: [ 2 ].",
                ),
            )
        }

        "rec_phone" -> when {
            StoryFlag.MEDICAL_READ in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Gagang telepon bergetar pelan padahal kabelnya sudah putus.",
                    sfx = "phone",
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "\"Buang kertas arsip palsu itu, Raka. Aku menunggumu di Kamar 13. Jangan dengarkan Bu Ratna... cukup sebut namaku.\"",
                    glitch = true,
                    sfx = "twist",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Suaranya meniru Kak Sari, tapi terasa dingin dan datar. Ini pasti suara peniru yang diceritakan Ibu Ratna!",
                ),
            )
            StoryFlag.PHONE_ANSWERED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kring... kring! Telepon tua itu berdering walau kabelnya terputus!",
                    sfx = "phone",
                    triggerLightning = true,
                ),
                DialogueLine(
                    speaker = Speaker.SARI,
                    text = "\"Raka... dengar suara Kakak baik-baik. Cari kebenarannya dulu di Arsip Kamar 03, jangan langsung percaya apa yang ada di balik cermin!\"",
                    glitch = true,
                    onShowFlag = StoryFlag.PHONE_ANSWERED,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kak Sari... syukurlah itu suaramu! Aku akan memeriksa semuanya satu per satu.",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Hanya desis statis pelan yang terdengar dari gagang telepon.",
                ),
            )
        }

        "rec_clock" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jarum jam membeku tepat di pukul 02:14. Kaca jamnya retak seperti menahan panas yang hebat.",
            ),
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Ukiran kecil di kayu: \"Waktu akan berjalan lagi begitu kebenaran diterima.\"",
            ),
        )

        "rec_drawer" -> when {
            StoryFlag.OLD_FUSE_TAKEN in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Laci resepsionis sudah kosong, hanya tersisa aroma abu kayu cendana.",
                ),
            )
            ItemId.BRASS_KEY in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kunci Kuningan berputar mulus! Di dalam laci ada Sekring Tua dan sobekan diary Kak Sari.",
                    sfx = "pickup",
                    grantItem = ItemId.OLD_FUSE,
                    onShowFlag = StoryFlag.OLD_FUSE_TAKEN,
                ),
                DialogueLine(
                    speaker = Speaker.SARI,
                    text = "\"Aku memohon agar Raka ikut melompat dari jendela, tapi pintu besi roboh menutup jalan keluarnya...\"",
                    onShowFlag = StoryFlag.DIARY_READ,
                    grantItem = ItemId.TORN_DIARY,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Pintu besi roboh? Sekarang aku harus memasang Sekring Tua ini di Kamar 03 (Dapur & Arsip) agar bisa membaca laporan lengkapnya.",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Laci ini terkunci dengan pelat kuningan bertuliskan '01'. Pak Darmo bilang kuncinya tertinggal di Kamar 02 (Kamar Sari).",
                    sfx = "locked",
                ),
            )
        }

        "rec_cabinet" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Deretan kait kunci berdebu. Hanya kait 01, 02, 04, 05, dan 13 yang kosong—ruangan tempat kenangan masih tersisa.",
            ),
        )

        // ---- SARI'S ROOM (KAMAR 02) ----
        "sari_bed" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Di atas bantal yang mulai menguning, kelopak melati segar tertata rapi.",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Kebiasaan Kak Sari menaruh melati di bantal agar tidak mimpi buruk... Aku merindukan aroma rumah.",
            ),
        )

        "sari_floorboard" -> if (ItemId.BRASS_KEY !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Papan lantai retak berderit saat diinjak. Ada kilau keemasan di bawahnya!",
                    chapterTitle = "BABAK II — Jejak di Kamar 02",
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kunci Kuningan '01'! Aku bisa membuka laci resepsionis di Kamar 01 sekarang.",
                    grantItem = ItemId.BRASS_KEY,
                    onShowFlag = StoryFlag.BRASS_KEY_TAKEN,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Braak!! Suara langkah berat dan gesekan logam bergema di sepanjang Koridor Utama!",
                    glitch = true,
                    sfx = "heartbeat",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Sosok bertopeng itu mulai berkeliaran di luar! Ia meniru suara, tetapi tidak selalu mengingat detail kecil. Aku bisa meredupkan Lentera atau sembunyi di lemari saat ia mendekat.",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Celah papan lantai tempat Kunci Kuningan disembunyikan kini kosong.",
                ),
            )
        }

        "sari_photo" -> if (ItemId.FAMILY_PHOTO !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Foto ulang tahunku ke-19 bersama Kak Sari. Namun saat diperhatikan lebih dekat, di belakang bahu Kak Sari tampak bayangan tinggi bertopeng retak.",
                    glitch = true,
                    sfx = "twist",
                    grantItem = ItemId.FAMILY_PHOTO,
                    onShowFlag = StoryFlag.PHOTO_TAKEN,
                    triggerLightning = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Wajahku di tepi foto ikut hangus... kusimpan foto ini sebagai bukti penting untuk nanti.",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Foto ulang tahunku bersama Kak Sari. Sosok di belakangnya mirip sekali dengan penunggu koridor luar.",
                ),
            )
        }

        "sari_mirror" -> when {
            StoryFlag.FUSE_FIXED in flags && ItemId.RED_RIBBON !in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Karena listrik sudah menyala, cahaya mengungkap kain merah terselip di belakang bingkai cermin retak.",
                    showMirrorArt = true,
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Pita Merah milik Kak Sari! Ini bukti nyata kasih sayangnya—pita yang selalu ia pakai setiap hari.",
                    showMirrorArt = true,
                    grantItem = ItemId.RED_RIBBON,
                    onShowFlag = StoryFlag.RED_RIBBON_TAKEN,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Angka kedua tergores jelas di sudut kaca: [ 9 ].",
                    showMirrorArt = true,
                ),
            )
            StoryFlag.MIRROR_CHECKED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Cermin rias retak ini tertutup debu. Di tengahnya tertulis angka kedua: [ 9 ].",
                    showMirrorArt = true,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Bayanganmu sendiri di dalam kaca tersenyum tipis setengah detik setelah kau berhenti bergerak.",
                    glitch = true,
                    sfx = "twist",
                    triggerShake = true,
                    onShowFlag = StoryFlag.MIRROR_CHECKED,
                    showMirrorArt = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Ada sesuatu berwarna merah di belakang bingkai, tapi terlalu gelap. Aku harus menyalakan listrik di Kamar 03 dulu!",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Angka kedua: [ 9 ]. Nyalakan listrik di Kamar 03 untuk melihat benda di balik bingkai.",
                    showMirrorArt = true,
                ),
            )
        }

        // ---- STORAGE / ARCHIVE (KAMAR 03) ----
        "sto_doll" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Boneka kayu kusam duduk kaku di sudut ubin. Cat wajahnya retak menyerupai topeng peniru.",
                sfx = "twist",
                onShowFlag = StoryFlag.DOLL_SEEN,
            ),
            DialogueLine(
                speaker = Speaker.WHISPER,
                text = "\"Jangan biarkan Raka ingat... penginapan ini akan kembali sunyi kalau ia pergi.\"",
                glitch = true,
            ),
        )

        "sto_crates" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Coretan kapur di sisi peti tua:\n\"Di pintu belakang terdapat Taman Melati. Kak Sari meninggalkan Jimat Melati di sana setiap ulang tahun adiknya.\"",
            ),
        )

        "sto_fusebox" -> when {
            StoryFlag.FUSE_FIXED in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kotak sekring berdengung stabil. Lampu indikator hijau menyala.",
                ),
            )
            ItemId.OLD_FUSE in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Sekring Tua terpasang rapat! Percikan biru menyambar—lampu seluruh Penginapan Melati kembali menyala hangat!",
                    chapterTitle = "BABAK III — Cahaya di Dapur & Arsip",
                    sfx = "switch",
                    triggerLightning = true,
                    triggerShake = true,
                    onShowFlag = StoryFlag.FUSE_FIXED,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kunci magnetik Lemari Arsip di sebelah kanan sudah terbuka! Aku juga bisa kembali ke cermin Kamar 02 untuk mengambil pita merah.",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Sekring utama hangus. Aku perlu mengambil Sekring Tua dari laci meja Resepsionis di Kamar 01.",
                    sfx = "locked",
                ),
            )
        }

        "sto_archive" -> when {
            StoryFlag.FUSE_FIXED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Lemari Arsip dikunci sistem magnetik. Aku harus memasang Sekring Tua di Kotak Sekring dulu.",
                    sfx = "locked",
                ),
            )
            ItemId.MEDICAL_FILE !in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "LAPORAN KEBAKARAN & MEDIS • 15 OKT 2023\nLokasi: Penginapan Melati — Kamar 13.",
                    chapterTitle = "BABAK IV — Rahasia Malam Itu",
                    sfx = "twist",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Korban SELAMAT: SARI (23) — berhasil keluar lewat jendela lantai atas berkat dorongan adiknya.",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Korban MENINGGAL: RAKA (19) — terjebak di dalam Kamar 13 setelah pintu besi roboh.",
                    glitch = true,
                    sfx = "heartbeat",
                    triggerLightning = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Akhirnya... semua potongan ingatanku menyatu. Bukan Kak Sari yang hilang. Akulah yang tidak pernah keluar dari kebakaran itu...",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Di margin laporan tercetak angka ketiga: [ 4 ].\nKode gembok Kamar 13 lengkap: [ 2 - 9 - 4 ].",
                    grantItem = ItemId.MEDICAL_FILE,
                    onShowFlag = StoryFlag.MEDICAL_READ,
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Laporan 15 Okt 2023: Kak Sari selamat, Raka meninggal di Kamar 13. Kode gembok: [ 2 - 9 - 4 ].",
                ),
            )
        }

        // ---- GARDEN (TAMAN MELATI) ----
        "gar_well" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Byur... tetesan hujan menggema dalam sumur tua. Permukaan airnya gelap bagai cermin malam.",
                sfx = "splash",
                triggerLightning = true,
                onShowFlag = StoryFlag.WELL_CHECKED,
            ),
            DialogueLine(
                speaker = Speaker.WHISPER,
                text = "Pantulan air memperlihatkan seorang pria dengan name tag ARMAN. Ia mengangkat satu jari ke bibir, lalu menunjuk ke arah cermin di bangunan utama. Di bibir sumur terselip secarik kertas: 'Jangan jawab ketika ia memanggil dengan suara orang yang kau cintai.'",
                glitch = true,
                onShowFlag = StoryFlag.ARMAN_WARNING_FOUND,
                sfx = "twist",
            ),
        )

        "gar_memorial" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Batu peringatan kecil di antara semak melati: \"Raka — 14 Oktober 2023\".",
                onShowFlag = StoryFlag.MEMORIAL_READ,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Maaf Kakak selalu datang malam hari, Dek. Kakak cuma ingin kau tahu... Kakak sekarang sudah baik-baik saja. Kau boleh beristirahat.\"",
            ),
        )

        "gar_bush" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Melati putih tetap mekar segar meski diguyur hujan dingin.",
            ),
        )

        "gar_note" -> if (ItemId.JASMINE_CHARM !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Di atas batu datar tergeletak untaian melati basah berikat kain putih—Jimat Melati peninggalan Kak Sari!",
                    sfx = "pickup",
                    grantItem = ItemId.JASMINE_CHARM,
                    onShowFlag = StoryFlag.JASMINE_CHARM_TAKEN,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "\"Bawalah Jimat Melati bersama Pita Merah, Foto Keluarga, dan Laporan Kebakaran saat masuk Kamar 13 untuk mematahkan suara palsu!\"",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Hanya kelopak melati putih yang tersisa di atas batu basah.",
                ),
            )
        }

        // ---- ROOM 13 (FINALE) ----
        "r13_mirror" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Cermin oval retak dikelilingi melati layu. Di dalamnya terpantul Kamar 13 pada malam 14 Oktober 2023. Jam di pantulan menunjukkan 02:14, tetapi jarumnya bergerak mundur setiap kali kau berkedip.",
                showMirrorArt = true,
            ),
        )

        "r13_tape" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Rekaman kaset berputar perlahan dengan bunyi kresek halus...",
                sfx = "phone",
                onShowFlag = StoryFlag.TAPE_PLAYED,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Raka, kalau kau mendengar kaset ini... terima kasih sudah menyelamatkan hidup Kakak malam itu. Jangan salahkan dirimu lagi, ya.\"",
            ),
        )

        "r13_sari" -> buildFinaleDialogue(flags, items)

        else -> emptyList()
    }

    private fun buildFinaleDialogue(flags: Set<StoryFlag>, items: Set<ItemId>): List<DialogueLine> {
        val hasTrueEvidence = ItemId.RED_RIBBON in items &&
            ItemId.MEDICAL_FILE in items &&
            ItemId.FAMILY_PHOTO in items

        val hasCharm = ItemId.JASMINE_CHARM in items

        val base = mutableListOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Di tengah Kamar 13, Kak Sari menoleh sambil memeluk foto ulang tahun kalian. Udara beraroma melati hangat menyelimuti ruangan.",
                chapterTitle = "BABAK V — Pintu Terakhir",
                showMirrorArt = true,
                sfx = "chime",
                onShowFlag = StoryFlag.CHAPTER_5_SHOWN,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Raka... akhirnya kau mengingat semuanya. Tiga tahun aku datang setiap 14 Oktober. Aku tahu kamu belum bisa mengingat malam itu, dan aku takut sesuatu di cermin memakai suaraku untuk menahanmu.\"",
                showMirrorArt = true,
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Maaf membuatmu menunggu lama, Kak. Sekarang aku mengerti—aku memang mendorongmu keluar jendela malam itu agar kamu tetap hidup.",
                showMirrorArt = true,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Iya. Karena itu, aku datang setiap 14 Oktober untuk berpamitan dengan layak. Kamu sudah bebas sekarang, Raka.\"",
                showMirrorArt = true,
            ),
        )

        if (hasTrueEvidence) {
            base.add(
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Krek!! Lampu padam sesaat! Dari cermin retak merayap sosok bertopeng yang meniru suara Kak Sari: \"Jangan pergi, Raka! Tetaplah di sini bersamaku—sebut namaku!\"",
                    glitch = true,
                    sfx = "twist",
                    triggerShake = true,
                    triggerLightning = true,
                    showMirrorArt = true,
                )
            )
            if (hasCharm) {
                base.add(
                    DialogueLine(
                        speaker = Speaker.RAKA,
                        text = "Pita Merah dan Jimat Melati bersinar hangat di tanganku! Aku tidak akan tertipu olehmu lagi!",
                        showMirrorArt = true,
                    )
                )
            }
        }

        val finalChoices = mutableListOf(
            DialogueChoice(
                label = "Aku tetap tinggal di kamar ini selamanya.",
                nextAction = DialogueAction.TriggerEnding(EndingType.LOOP),
            ),
            DialogueChoice(
                label = "Terima kasih, Kak. Pulanglah dengan tenang.",
                nextAction = DialogueAction.TriggerEnding(EndingType.LET_GO),
            ),
            DialogueChoice(
                label = "Lawan peniru! Hancurkan kutukan (Pita Merah)",
                requiresItems = setOf(ItemId.RED_RIBBON, ItemId.MEDICAL_FILE, ItemId.FAMILY_PHOTO),
                lockedHint = "Butuh Pita Merah, Foto Keluarga & Laporan",
                nextAction = DialogueAction.TriggerEnding(EndingType.TRUE_TRUTH),
            ),
        )
        val hasArmanTruth = StoryFlag.ARMAN_ARCHIVE_FOUND in flags &&
            StoryFlag.ARMAN_WARNING_FOUND in flags &&
            ItemId.RED_RIBBON in items &&
            ItemId.FAMILY_PHOTO in items &&
            ItemId.MEDICAL_FILE in items &&
            ItemId.JASMINE_CHARM in items
        if (hasArmanTruth) {
            base.add(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Di balik retakan terdengar tiga ketukan. Nama ARMAN muncul pada kaca, lalu sebuah tulisan terbentuk: 'Terima kasih karena akhirnya ada yang membaca peringatanku.'",
                    showMirrorArt = true,
                    sfx = "chime",
                    triggerLightning = true,
                )
            )
            finalChoices.add(
                DialogueChoice(
                    label = "Sebut nama Arman dan bebaskan tamu terakhir.",
                    nextAction = DialogueAction.TriggerEnding(EndingType.SECRET),
                )
            )
        }

        base.add(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jarum jam hampir bergeser meninggalkan 02:14. Pilihan mana yang kuambil?",
                showMirrorArt = true,
                choices = finalChoices,
            )
        )
        return base
    }
}
