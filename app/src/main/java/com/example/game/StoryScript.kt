package com.example.game

object StoryScript {

    const val PADLOCK_CODE = "294"

    fun intro(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            text = "Hujan deras menghantam atap kayu Penginapan Melati. Jam di dinding berhenti tepat di angka 02:14.",
            sfx = "thunder",
            triggerLightning = true,
        ),
        DialogueLine(
            speaker = Speaker.RAKA,
            text = "Aku harus menemukan Kak Sari... Pesan terakhirnya cuma satu kalimat:",
        ),
        DialogueLine(
            speaker = Speaker.WHISPER,
            text = "\"Jangan percaya pintu bernomor tiga belas. Dan jangan sebut namaku.\"",
            glitch = true,
            sfx = "twist",
            onShowFlag = StoryFlag.INTRO_DONE,
        ),
    )

    fun computeObjective(flags: Set<StoryFlag>, items: Set<ItemId>): String = when {
        StoryFlag.ROOM13_UNLOCKED in flags -> "Masuki Kamar 13 dan hadapi kebenarannya."
        StoryFlag.MEDICAL_READ in flags -> "Gunakan kode tiga angka (2-9-4) pada gembok Kamar 13."
        StoryFlag.FUSE_FIXED in flags -> "Listrik kembali hidup. Periksa Arsip Medis di Kamar 03 dan cermin Kamar 02."
        ItemId.OLD_FUSE in items -> "Pasang Sekring Tua di Kotak Sekring Kamar 03."
        ItemId.BRASS_KEY in items -> "Gunakan Kunci Kuningan pada laci resepsionis di Kamar 01."
        StoryFlag.GUESTBOOK_READ in flags -> "Cari kunci laci di Kamar 02 (Kamar Sari)."
        else -> "Periksa Buku Tamu di Kamar 01 dan cari petunjuk tentang Kak Sari."
    }

    fun inspect(
        targetId: String,
        flags: Set<StoryFlag>,
        items: Set<ItemId>,
    ): List<DialogueLine> = when (targetId) {
        // ---- HALL ----
        "hall_front_door" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Pintu keluar dirantai rapat dari luar. Rantainya hangat... seperti baru saja digenggam.",
                sfx = "locked",
            ),
        )

        "hall_note" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Sobekan kertas basah tergeletak di atas karpet batik:\n\"Tiga angka untuk membuka penyesalan. Yang pertama ada di balik meja resepsionis: [ 2 ].\"",
                onShowFlag = StoryFlag.HALL_NOTE_READ,
            ),
        )

        "hall_door_13" -> if (StoryFlag.ROOM13_UNLOCKED !in flags) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Pintu besi berkarat dengan angka '13'. Gembok tua tiga digit tergantung berat di gagangnya.",
                    sfx = "locked",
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
                    text = "Debu tebal menyelimuti Buku Tamu. Hanya satu baris terakhir yang tampak belum mengering...",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "14 Okt 2023 • 02:14 — \"Raka & Sari — Kamar 13\".",
                    sfx = "twist",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Tunggu... ini tulisan tanganku sendiri. Kenapa tanggalnya tiga tahun lalu?!",
                    glitch = true,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Di sudut halaman tercakar angka merah: [ 2 ].",
                    onShowFlag = StoryFlag.GUESTBOOK_READ,
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "14 Okt 2023 • 02:14 — Raka & Sari — Kamar 13. Sudut halaman tertulis angka [ 2 ].",
                ),
            )
        }

        "rec_phone" -> if (StoryFlag.MEDICAL_READ in flags) {
            listOf(
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Kring... suara napas berat terdengar dari gagang telepon yang sudah putus kabelnya.",
                    sfx = "phone",
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "\"Jangan percaya arsip itu, Raka. Aku menunggumu di dalam. Sebut namaku sekali lagi...\"",
                    glitch = true,
                    sfx = "twist",
                ),
            )
        } else if (StoryFlag.PHONE_ANSWERED !in flags) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Telepon tua berdering nyaring lalu mati sendiri. Kabelnya bahkan tidak terhubung ke dinding.",
                    sfx = "phone",
                ),
                DialogueLine(
                    speaker = Speaker.SARI,
                    text = "\"Raka... kamu yang mengunci pintunya waktu itu. Jangan masuk ke Kamar 13 tanpa mengingat.\"",
                    glitch = true,
                    onShowFlag = StoryFlag.PHONE_ANSWERED,
                    triggerLightning = true,
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Hanya desis statis pelan yang terdengar dari gagang telepon.",
                ),
            )
        }

        "rec_clock" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jarum jam dinding berhenti di 02:14. Kaca jamnya retak dari arah dalam.",
            ),
        )

        "rec_drawer" -> when {
            StoryFlag.OLD_FUSE_TAKEN in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Laci kayu sudah kosong, menyisakan bau abu terbakar.",
                ),
            )
            ItemId.BRASS_KEY in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kunci Kuningan berputar dengan bunyi berderak pelan. Di dalamnya terdapat Sekring Tua dan sobekan buku harian.",
                    sfx = "pickup",
                    grantItem = ItemId.OLD_FUSE,
                    onShowFlag = StoryFlag.OLD_FUSE_TAKEN,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "\"Aku mengunci pintu dari luar agar api tidak mengejarnya. Tapi saat aku menoleh... dia masih mengetuk dari dalam.\"",
                    onShowFlag = StoryFlag.DIARY_READ,
                    grantItem = ItemId.TORN_DIARY,
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Lacinya terkunci. Ada ukiran kecil 'Kunci Kuningan'. Mungkin tertinggal di Kamar 02.",
                    sfx = "locked",
                ),
            )
        }

        "rec_cabinet" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Puluhan kunci kamar tergantung rapi. Hanya kait nomor 13 yang kosong dan berjelaga hitam.",
            ),
        )

        // ---- SARI'S ROOM (KAMAR 02) ----
        "sari_bed" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Kelopak melati kering tersebar rapi di atas bantal. Aromanya masih terasa hangat... seperti baru ditinggalkan.",
            ),
        )

        "sari_floorboard" -> if (ItemId.BRASS_KEY !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Papan lantai berderit saat diinjak. Di celah gelapnya, sesuatu memantulkan cahaya lenteramu.",
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Ini Kunci Kuningan berukir angka '01'! Tunggu... ada suara langkah berat di koridor luar!",
                    grantItem = ItemId.BRASS_KEY,
                    onShowFlag = StoryFlag.BRASS_KEY_TAKEN,
                    triggerShake = true,
                    sfx = "heartbeat",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Lubang lantai gelap itu sekarang kosong.",
                ),
            )
        }

        "sari_photo" -> if (ItemId.FAMILY_PHOTO !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Foto ulang tahun lama tergantung miring. Kau dan Kak Sari tersenyum di depan kue bertulis '02:14'.",
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Ketika kau mendekatkan lentera... di belakang bahu Kak Sari berdiri bayangan tinggi tanpa wajah yang memegang pita merah.",
                    glitch = true,
                    sfx = "twist",
                    grantItem = ItemId.FAMILY_PHOTO,
                    onShowFlag = StoryFlag.PHOTO_TAKEN,
                    triggerLightning = true,
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Foto itu kini kusimpan. Wajahku sendiri tampak memudar di bagian pinggir...",
                ),
            )
        }

        "sari_mirror" -> when {
            StoryFlag.FUSE_FIXED in flags && ItemId.RED_RIBBON !in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Di balik pantulan lampu yang menyala, terlihat sudut kain terselip di belakang bingkai cermin retak.",
                    showMirrorArt = true,
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Pita merah milik Kak Sari... Dan di debu kaca tertulis angka kedua: [ 9 ].",
                    showMirrorArt = true,
                    grantItem = ItemId.RED_RIBBON,
                    onShowFlag = StoryFlag.RED_RIBBON_TAKEN,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "\"Jangan beri tahu siapa pun kau menemukan pita itu...\"",
                    glitch = true,
                ),
            )
            StoryFlag.MIRROR_CHECKED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kau menatap cermin rias yang retak. Di bawah debu samar tergores angka: [ 9 ].",
                    showMirrorArt = true,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Bayanganmu di cermin... berkedip setengah detik lebih lambat darimu.",
                    glitch = true,
                    sfx = "twist",
                    triggerShake = true,
                    onShowFlag = StoryFlag.MIRROR_CHECKED,
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Angka [ 9 ] tergores di kaca retak. Bayanganmu menatap diam tanpa bergerak.",
                    showMirrorArt = true,
                ),
            )
        }

        // ---- STORAGE / KITCHEN (KAMAR 03) ----
        "sto_doll" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Boneka kayu tua menatap tepat ke matamu. Padahal seingatmu tadi kepalanya menghadap dinding.",
                sfx = "twist",
                onShowFlag = StoryFlag.DOLL_SEEN,
            ),
            DialogueLine(
                speaker = Speaker.WHISPER,
                text = "\"Anak baik tidak meninggalkan kakaknya sendirian...\"",
                glitch = true,
            ),
        )

        "sto_crates" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Tumpukan peti berbau asap. Di salah satu sisinya ada coretan kapur: 'JANGAN SEBUT NAMANYA'.",
            ),
        )

        "sto_fusebox" -> when {
            StoryFlag.FUSE_FIXED in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Listrik berdesing pelan di dalam kotak sekring. Lampu koridor masih berkedip samar.",
                ),
            )
            ItemId.OLD_FUSE in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kau memasang Sekring Tua. Terdengar dengungan keras—lampu di seluruh penginapan menyala sebentar lalu meredup!",
                    sfx = "switch",
                    triggerLightning = true,
                    triggerShake = true,
                    onShowFlag = StoryFlag.FUSE_FIXED,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Lemari Arsip di sebelah kanan baru saja terbuka! Ada berkas medis tersembunyi di dalamnya.",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Satu sekring kaca hilang dari tempatnya. Cari Sekring Tua di laci resepsionis Kamar 01.",
                    sfx = "locked",
                ),
            )
        }

        "sto_archive" -> when {
            StoryFlag.FUSE_FIXED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kunci magnetik lemari arsip masih mati. Aku harus menyalakan Kotak Sekring dulu.",
                    sfx = "locked",
                ),
            )
            ItemId.MEDICAL_FILE !in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "BERKAS KEBAKARAN • 15 OKT 2023\nPenginapan Melati, Kamar 13.",
                    sfx = "twist",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Korban selamat: SARI (trauma berat, sering kembali setiap 02:14).\nKorban meninggal: RAKA — ditemukan memeluk foto ulang tahun.",
                    glitch = true,
                    sfx = "heartbeat",
                    triggerLightning = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Tidak... tidak mungkin. Kalau aku sudah meninggal malam itu... lalu SIAPA aku yang berdiri di sini sekarang?",
                    glitch = true,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Di bagian bawah kertas terstempel angka merah: [ 4 ].\nKode gembok Kamar 13 lengkap: 2 - 9 - 4.",
                    grantItem = ItemId.MEDICAL_FILE,
                    onShowFlag = StoryFlag.MEDICAL_READ,
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Kode gembok Kamar 13: [ 2 - 9 - 4 ]. Nama 'Raka' tercoret tinta hitam.",
                ),
            )
        }

        // ---- ROOM 13 (FINALE & MULTI-TWIST!) ----
        "r13_mirror" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Cermin oval retak dikelilingi melati layu. Di permukaannya tidak ada pantulan siapa pun—hanya cahaya hangat yang pudar.",
                showMirrorArt = true,
            ),
        )

        "r13_tape" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Pita kaset berputar perlahan mengeluarkan suara tangis yang tertahan...",
                sfx = "phone",
                onShowFlag = StoryFlag.TAPE_PLAYED,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Ini tahun ketiga aku datang ke sini jam 02:14, Raka... Aku hanya ingin kamu berhenti mengulang malam itu.\"",
            ),
        )

        "r13_sari" -> buildFinaleDialogue(items)

        else -> emptyList()
    }

    private fun buildFinaleDialogue(items: Set<ItemId>): List<DialogueLine> {
        val hasTrueEvidence = ItemId.RED_RIBBON in items &&
            ItemId.MEDICAL_FILE in items &&
            ItemId.FAMILY_PHOTO in items

        val base = mutableListOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Sosok di kursi kayu menoleh perlahan. Tidak ada monster—hanya Kak Sari yang menangis sambil memeluk foto ulang tahun kalian.",
                showMirrorArt = true,
                sfx = "thunder",
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Raka... kamu akhirnya masuk ke sini. Malam kebakaran itu, kamu mendorongku keluar lalu terkunci di Kamar 13.\"",
                showMirrorArt = true,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Kamu bukan datang untuk menyelamatkanku. Kau adalah kenangan yang tertinggal... dan aku datang setiap tahun supaya kamu bisa pulang dengan tenang.\"",
                showMirrorArt = true,
                sfx = "twist",
            ),
        )

        if (hasTrueEvidence) {
            base.add(
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Tiba-tiba suara kaset melambat. Bau melati berubah menjadi abu dingin. Pita merah di sakumu terasa panas!",
                    glitch = true,
                    sfx = "heartbeat",
                    triggerShake = true,
                    showMirrorArt = true,
                )
            )
            base.add(
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Di balik cermin, bayangan tanpa wajah tersenyum meniru suara Kak Sari: \"Ayo tetap di sini, Raka. Sebut namaku...\"",
                    glitch = true,
                    sfx = "twist",
                    triggerLightning = true,
                    showMirrorArt = true,
                )
            )
        }

        val finalChoices = listOf(
            DialogueChoice(
                label = "Aku tetap di sini bersamanya.",
                nextAction = DialogueAction.TriggerEnding(EndingType.LOOP),
            ),
            DialogueChoice(
                label = "Maafkan aku, Kak. Pulanglah dengan tenang.",
                nextAction = DialogueAction.TriggerEnding(EndingType.LET_GO),
            ),
            DialogueChoice(
                label = "Kau bukan Kak Sari! (Pita Merah)",
                requiresItems = setOf(ItemId.RED_RIBBON, ItemId.MEDICAL_FILE, ItemId.FAMILY_PHOTO),
                lockedHint = "Butuh Pita Merah, Foto Keluarga & Arsip Medis",
                nextAction = DialogueAction.TriggerEnding(EndingType.TRUE_TRUTH),
            ),
        )

        base.add(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jarum jam hampir bergeser. Pilihan apa yang akan kuambil sekarang?",
                showMirrorArt = true,
                choices = finalChoices,
            )
        )
        return base
    }
}
