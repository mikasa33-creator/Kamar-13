package com.example.game

object StoryScript {

    const val PADLOCK_CODE = "294"

    fun prologue(): List<PrologueSlide> = listOf(
        PrologueSlide(
            timestamp = "14 OKTOBER 2023 • 02:10",
            title = "Malam Terakhir",
            speaker = Speaker.NARRATOR,
            text = "Hujan deras memukul kaca jendela tua. Di lantai atas Penginapan Melati, bau asap dan kelopak melati terbakar mulai menyelinap lewat celah pintu kayu.",
            portrait = PortraitId.NONE,
            backdrop = PrologueBackdrop.RAIN_HALL,
            sfx = "thunder",
        ),
        PrologueSlide(
            timestamp = "14 OKTOBER 2023 • 02:13",
            title = "Gema di Balik Api",
            speaker = Speaker.SARI,
            text = "\"Raka! Pegang tanganku—jendelanya sudah terbuka! Jangan menoleh ke pintu itu, cepat ikut melompat!\"",
            portrait = PortraitId.SARI,
            backdrop = PrologueBackdrop.FLASHBACK_MIRROR,
            sfx = "heartbeat",
        ),
        PrologueSlide(
            timestamp = "TIGA TAHUN KEMUDIAN • 02:14",
            title = "Pesan Suara",
            speaker = Speaker.RAKA,
            text = "Aku tersentak bangun di bawah guyuran hujan tepat di depan penginapan kosong ini. Di saku jaketku, layar ponsel menyala menampilkan satu rekaman suara dari nomor lama Kak Sari...",
            portrait = PortraitId.RAKA,
            backdrop = PrologueBackdrop.RAIN_HALL,
            sfx = "phone",
        ),
        PrologueSlide(
            timestamp = "REKAMAN • 00:07",
            title = "Peringatan",
            speaker = Speaker.WHISPER,
            text = "\"Jangan percaya pintu bernomor tiga belas, Raka. Dan apa pun yang terjadi... jangan pernah sebut namaku.\"",
            portrait = PortraitId.SHADOW,
            backdrop = PrologueBackdrop.FLASHBACK_MIRROR,
            glitch = true,
            sfx = "twist",
        ),
        PrologueSlide(
            timestamp = "02:14 • PENGINAPAN MELATI",
            title = "Pintu Terbuka",
            speaker = Speaker.NARRATOR,
            text = "Engsel kayu tua di hadapanmu berderit membuka sendiri, menyambut dengan udara hangat beraroma melati basah. Tidak ada suara kendaraan di luar. Tidak ada jalan pulang.",
            portrait = PortraitId.NONE,
            backdrop = PrologueBackdrop.RAIN_HALL,
            sfx = "door",
        ),
    )

    fun intro(): List<DialogueLine> = listOf(
        DialogueLine(
            speaker = Speaker.NARRATOR,
            text = "Hujan malam mengguyur atap kayu Penginapan Melati. Aroma kayu lapuk dan melati basah memenuhi udara.",
            chapterTitle = "BABAK I — Penginapan yang Berhenti",
            sfx = "thunder",
            triggerLightning = true,
        ),
        DialogueLine(
            speaker = Speaker.RAKA,
            text = "Jam di dinding berhenti tepat di angka 02:14... Kak Sari bilang tempat ini sudah tutup sejak lama.",
        ),
        DialogueLine(
            speaker = Speaker.RAKA,
            text = "Tiga tahun sejak ia menghilang tanpa jejak. Tapi tadi malam, pesan suara masuk dari nomor lamanya—isinya cuma satu kalimat:",
        ),
        DialogueLine(
            speaker = Speaker.WHISPER,
            text = "\"Jangan percaya pintu bernomor tiga belas, Raka. Dan apa pun yang terjadi... jangan sebut namaku.\"",
            glitch = true,
            sfx = "twist",
            triggerShake = true,
        ),
        DialogueLine(
            speaker = Speaker.RAKA,
            text = "Kalau ini cuma lelucon, rasanya tidak lucu sama sekali. Aku harus memeriksa kamar-kamar di sekitar koridor ini.",
            onShowFlag = StoryFlag.INTRO_DONE,
        ),
    )

    fun computeObjective(flags: Set<StoryFlag>, items: Set<ItemId>): String = when {
        StoryFlag.ROOM13_UNLOCKED in flags -> "Masuki Kamar 13 dan hadapi kebenarannya."
        StoryFlag.MEDICAL_READ in flags && ItemId.JASMINE_CHARM !in items -> "Periksa Taman Melati di balik Kamar 03 sebelum ke Kamar 13."
        StoryFlag.MEDICAL_READ in flags -> "Masukkan kode tiga angka (2-9-4) pada gembok Kamar 13."
        StoryFlag.FUSE_FIXED in flags -> "Listrik menyala! Cek Arsip Medis (Kamar 03) & Cermin (Kamar 02)."
        ItemId.OLD_FUSE in items -> "Pasang Sekring Tua di Kotak Sekring Kamar 03."
        ItemId.BRASS_KEY in items -> "Gunakan Kunci Kuningan di laci resepsionis Kamar 01."
        StoryFlag.GUESTBOOK_READ in flags -> "Cari kunci laci resepsionis di Kamar 02 (Kamar Sari)."
        else -> "Periksa Buku Tamu di Kamar 01 (kiri) dan catatan di karpet."
    }

    fun inspect(
        targetId: String,
        flags: Set<StoryFlag>,
        items: Set<ItemId>,
    ): List<DialogueLine> = when (targetId) {
        // ---- HALL ----
        "hall_front_door" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Rantai besi tebal melilit gagang pintu keluar. Dari luar tidak terdengar suara kendaraan—hanya rintik hujan yang terulang-ulang.",
                sfx = "locked",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Aneh... logam rantainya hangat. Seperti baru saja ada yang memegangnya dari sisi luar.",
            ),
        )

        "hall_note" -> listOf(
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Sobekan kertas lembap tersangkut di benang karpet batik:\n\"Tiga angka mengunci penyesalan di ujung lorong.\"",
                onShowFlag = StoryFlag.HALL_NOTE_READ,
            ),
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "\"Angka pertama tergores merah di Buku Tamu resepsionis. Angka kedua bersembunyi di balik cermin yang berbohong. Angka ketiga terkubur di antara abu.\"",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Tulisan ini... terasa begitu akrab di mataku. Siapa yang menjatuhkannya?",
            ),
        )

        "hall_door_13" -> if (StoryFlag.ROOM13_UNLOCKED !in flags) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Pintu besi tua dengan plakat tembaga '13'. Cat merah di bingkainya sudah mengelupas oleh jelaga.",
                    sfx = "locked",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Bau melati dari balik celah pintu ini menyengat sekali... Gemboknya butuh tiga digit angka.",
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
                    text = "Tunggu sebentar... ini tulisan tanganku sendiri! Lekukan huruf 'R'-nya persis sama!",
                    glitch = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kenapa tanggalnya tiga tahun lalu? Aku bahkan tidak ingat pernah datang ke penginapan ini sebelumnya...",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Di sudut kanan halaman tercakar tinta merah basah: [ 2 ].",
                    onShowFlag = StoryFlag.GUESTBOOK_READ,
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "14 Okt 2023 • 02:14 — Raka & Sari — Kamar 13. Sudut halaman tertulis angka merah: [ 2 ].",
                ),
            )
        }

        "rec_phone" -> when {
            StoryFlag.MEDICAL_READ in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Gagang telepon bergetar pelan tanpa suara dering.",
                    sfx = "phone",
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "\"Kau sudah baca kertas kebohongan itu, Raka? Jangan dengarkan apa pun. Aku ada di Kamar 13. Cepat datang... dan panggil namaku.\"",
                    glitch = true,
                    sfx = "twist",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Suaranya memang mirip Kak Sari... tapi nadanya tidak bernapas sama sekali.",
                ),
            )
            StoryFlag.PHONE_ANSWERED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kring... kring! Telepon tua itu berdering nyaring padahal kabelnya sudah putus dan menggantung di lantai.",
                    sfx = "phone",
                    triggerLightning = true,
                ),
                DialogueLine(
                    speaker = Speaker.SARI,
                    text = "\"Raka... tolong dengarkan. Jangan percaya foto ulang tahun itu. Malam itu kamu yang mengunci pintunya dari dalam.\"",
                    glitch = true,
                    onShowFlag = StoryFlag.PHONE_ANSWERED,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kak Sari?! Halo—Kak!! ...Tiba-tiba hanya terdengar suara kresek dan detak jam dinding.",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Hanya desis statis pelan yang menyelinap dari corong telepon.",
                ),
            )
        }

        "rec_clock" -> listOf(
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jarum panjang dan pendek membeku di pukul 02:14. Kaca jamnya retak seperti ditinju dari arah dalam.",
            ),
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "Di bingkai kayu terukir samar: \"Bila jarum bergerak satu menit saja, malam ini berakhir.\"",
            ),
        )

        "rec_drawer" -> when {
            StoryFlag.OLD_FUSE_TAKEN in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Laci kayu sudah kosong, menyisakan serbuk abu hitam yang harum seperti kayu cendana.",
                ),
            )
            ItemId.BRASS_KEY in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kunci Kuningan berputar mulus. Di dalam laci tergeletak sebuah Sekring Tua dan sobekan kertas diary bertepi gosong.",
                    sfx = "pickup",
                    grantItem = ItemId.OLD_FUSE,
                    onShowFlag = StoryFlag.OLD_FUSE_TAKEN,
                ),
                DialogueLine(
                    speaker = Speaker.SARI,
                    text = "\"Aku memohon padanya untuk lari lewat jendela, tapi kakinya terjepit pintu besi... Api itu terlalu cepat, Raka.\"",
                    onShowFlag = StoryFlag.DIARY_READ,
                    grantItem = ItemId.TORN_DIARY,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Tulisanku tidak ada di sini—semua halaman ini milik Kak Sari. Kenapa ia menulis tentang 'aku' seolah aku berada di sana?",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Laci ini terkunci rapat. Ada pelat kuningan kecil bertuliskan '01'. Mungkin kuncinya tertinggal di Kamar 02.",
                    sfx = "locked",
                ),
            )
        }

        "rec_cabinet" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Deretan gantungan kunci kamar berdebu tebal. Hampir semua kunci masih tergantung—hanya kait nomor 01, 02, dan 13 yang kosong.",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Di bawah kait nomor 13 ada bekas jelaga berbentuk telapak tangan kecil.",
            ),
        )

        // ---- SARI'S ROOM (KAMAR 02) ----
        "sari_bed" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Seprai putih telah menguning, namun kelopak melati segar entah bagaimana tersebar rapi di atas bantal.",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Kak Sari selalu menaruh melati di sebelah bantal supaya tidak mimpi buruk waktu kecil... Aromanya masih hangat.",
            ),
        )

        "sari_floorboard" -> if (ItemId.BRASS_KEY !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Papan lantai berderit saat diinjak. Di celah gelapnya, sesuatu yang keemasan memantulkan cahaya lenteramu.",
                    chapterTitle = "BABAK II — Gema di Balik Cermin",
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kunci Kuningan bertuliskan '01'! Akhirnya bisa kubuka laci resepsionis itu.",
                    grantItem = ItemId.BRASS_KEY,
                    onShowFlag = StoryFlag.BRASS_KEY_TAKEN,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Braak! Suara langkah kaki berat dan seretan kuku terdengar tiba-tiba dari Koridor Utama!",
                    glitch = true,
                    sfx = "heartbeat",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Ada sesuatu di luar sana! Kalau terlalu dekat, aku bisa meredupkan Lentera atau bersembunyi di dalam lemari kayu.",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Celah lantai kayu tempat Kunci Kuningan tadi tersembunyi kini kosong dan dingin.",
                ),
            )
        }

        "sari_photo" -> if (ItemId.FAMILY_PHOTO !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Foto ulang tahun lama tergantung miring di dinding. Kau dan Kak Sari tersenyum di depan kue sederhana bertulis lilin '19'.",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Ini foto ulang tahunku sebelum kami pergi liburan ke desa... tapi kenapa lilinnya seperti membentuk angka 02:14?",
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Saat cahaya lentera menyinari bagian belakang foto... berdiri sosok tinggi berjubah gelap dengan mata retak tepat di belakang bahu Kak Sari.",
                    glitch = true,
                    sfx = "twist",
                    grantItem = ItemId.FAMILY_PHOTO,
                    onShowFlag = StoryFlag.PHOTO_TAKEN,
                    triggerLightning = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Wajahku di sudut foto itu hampir terhapus oleh noda abu... aku harus menyimpan foto ini sebagai bukti.",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Foto ini kusimpan erat. Semakin lama kulihat, semakin jelas pita merah di tangan sosok di belakang itu...",
                ),
            )
        }

        "sari_mirror" -> when {
            StoryFlag.FUSE_FIXED in flags && ItemId.RED_RIBBON !in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Setelah listrik kembali berdengung, pantulan lampu mengungkap sudut kain merah terselip di belakang bingkai cermin retak.",
                    showMirrorArt = true,
                    sfx = "pickup",
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Pita Merah milik Kak Sari! Dulu ia tidak pernah melepasnya ke mana pun... kecuali malam itu.",
                    showMirrorArt = true,
                    grantItem = ItemId.RED_RIBBON,
                    onShowFlag = StoryFlag.RED_RIBBON_TAKEN,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Di debu kaca retak terukir rapi angka kedua: [ 9 ].",
                    showMirrorArt = true,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "\"Jangan bawa pita itu ke Kamar 13... kau akan merusak permainan kami.\"",
                    glitch = true,
                    sfx = "twist",
                    showMirrorArt = true,
                ),
            )
            StoryFlag.MIRROR_CHECKED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kau mendekati cermin rias yang retak melintang. Di lapisan debu kaca tertulis angka: [ 9 ].",
                    showMirrorArt = true,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Ketika kau hendak berbalik... bayangan dirimu di dalam cermin masih tersenyum menatapmu setengah detik lebih lama.",
                    glitch = true,
                    sfx = "twist",
                    triggerShake = true,
                    onShowFlag = StoryFlag.MIRROR_CHECKED,
                    showMirrorArt = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Astaga... kalau listrik di sini menyala, mungkin aku bisa melihat apa yang terselip di balik bingkainya.",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Angka [ 9 ] tergores di kaca retak. Bayanganmu menatap diam tanpa berkedip.",
                    showMirrorArt = true,
                ),
            )
        }

        // ---- STORAGE / ARCHIVE (KAMAR 03) ----
        "sto_doll" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Boneka kayu lusuh tergeletak di atas ubin dingin. Bola matanya yang hitam mengikuti setiap langkahmu.",
                sfx = "twist",
                onShowFlag = StoryFlag.DOLL_SEEN,
            ),
            DialogueLine(
                speaker = Speaker.WHISPER,
                text = "\"Tuan rumah tidak suka tamu yang mencoba bangun dari mimpi buruk. Tetaplah jadi anak baik...\"",
                glitch = true,
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Aku tidak mau berlama-lama menatap boneka ini.",
            ),
        )

        "sto_crates" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Tumpukan peti tua berbau hangus. Salah satu sisinya penuh coretan kapur putih:",
            ),
            DialogueLine(
                speaker = Speaker.NOTE,
                text = "\"Taman Melati di pintu belakang menyimpan kebenaran tentang siapa pemilik penginapan ini sebenarnya.\"",
            ),
        )

        "sto_fusebox" -> when {
            StoryFlag.FUSE_FIXED in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kotak sekring berdengung hangat. Indikator hijau menyala stabil di tengah gelap.",
                ),
            )
            ItemId.OLD_FUSE in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Kau menekan Sekring Tua ke dalam soket kaca. Bunyi percikan listrik menggema—lampu seluruh lorong menyala berkedip!",
                    chapterTitle = "BABAK III — Abu dan Hujan",
                    sfx = "switch",
                    triggerLightning = true,
                    triggerShake = true,
                    onShowFlag = StoryFlag.FUSE_FIXED,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kunci magnetik Lemari Arsip di kanan terbuka! Dan sekarang aku juga bisa memeriksa ulang cermin di Kamar 02...",
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Satu sekring kaca pecah dan menghitam. Aku butuh Sekring Tua untuk menghidupkan lemari arsip itu.",
                    sfx = "locked",
                ),
            )
        }

        "sto_archive" -> when {
            StoryFlag.FUSE_FIXED !in flags -> listOf(
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Kunci magnetik lemari arsip masih terkunci mati. Aku harus menyalakan Kotak Sekring dulu.",
                    sfx = "locked",
                ),
            )
            ItemId.MEDICAL_FILE !in items -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "BERKAS INVESTIGASI & MEDIS • 15 OKT 2023\nLokasi: Penginapan Melati — Kamar 13.",
                    sfx = "twist",
                    triggerShake = true,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Korban selamat: SARI (23) — trauma kehilangan berat; dilaporkan kembali ke bekas lokasi setiap tanggal 14 Oktober pukul 02:14.",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Korban tidak selamat: RAKA (19) — ditemukan di dalam Kamar 13 memeluk foto ulang tahun yang terbakar sebagian.",
                    glitch = true,
                    sfx = "heartbeat",
                    triggerLightning = true,
                ),
                DialogueLine(
                    speaker = Speaker.RAKA,
                    text = "Apa... apa maksudnya ini?! Aku masih bisa merasakan dingin hujan... aku masih bisa mendengar jantungku berdetak!",
                    glitch = true,
                ),
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "\"Jantung yang mana, Raka? Yang berhenti tiga tahun lalu... atau yang kuciptakan agar kau menemaniku?\"",
                    glitch = true,
                    sfx = "twist",
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Di bagian bawah kertas terstempel angka merah: [ 4 ].\nKode gembok Kamar 13 lengkap: [ 2 - 9 - 4 ].",
                    grantItem = ItemId.MEDICAL_FILE,
                    onShowFlag = StoryFlag.MEDICAL_READ,
                ),
            )
            else -> listOf(
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "Kode gembok Kamar 13: [ 2 - 9 - 4 ]. Nama 'Raka' tercoret tebal dengan tinta hitam.",
                ),
            )
        }

        // ---- GARDEN (TAMAN MELATI) ----
        "gar_well" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Air hujan memenuhi sumur batu tua itu. Permukaannya tenang seperti cermin hitam di tengah badai.",
                sfx = "thunder",
                triggerLightning = true,
                onShowFlag = StoryFlag.WELL_CHECKED,
            ),
            DialogueLine(
                speaker = Speaker.WHISPER,
                text = "Dalam pantulan air, kau tidak melihat wajahmu sendiri—melainkan sosok berjubah kelam yang dulu meninggal sendirian di Kamar 13 jauh sebelum kalian datang.",
                glitch = true,
                sfx = "twist",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jadi... kebakaran itu bukan kecelakaan biasa. Penginapan ini memang lapar akan orang yang tidak rela melepaskan.",
            ),
        )

        "gar_memorial" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Di balik semak melati basah berdiri batu peringatan kecil bertanggal 14 Oktober 2023.",
                onShowFlag = StoryFlag.MEMORIAL_READ,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Untuk adikku tersayang. Maaf aku selalu datang terlambat. Bila suatu malam kau membaca ini... tolong jangan dengarkan suara palsu itu.\"",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Kak Sari... setiap tahun ia benar-benar datang kemari di bawah hujan hanya untuk berdoa supaya aku bisa pulang.",
            ),
        )

        "gar_bush" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Bunga melati putih tetap mekar segar walau diterpa badai tengah malam. Kelopaknya tampak berpendar lembut.",
            ),
        )

        "gar_note" -> if (ItemId.JASMINE_CHARM !in items) {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Di atas batu basah tergeletak untaian melati diikat kain putih—wangi dan tidak sedikit pun layu.",
                    sfx = "pickup",
                    grantItem = ItemId.JASMINE_CHARM,
                    onShowFlag = StoryFlag.JASMINE_CHARM_TAKEN,
                ),
                DialogueLine(
                    speaker = Speaker.NOTE,
                    text = "\"Ini Jimat Melati milik Kak Sari. Bawalah bersama Pita Merah, Foto Keluarga, dan Arsip Medis untuk mematahkan suara palsu di Kamar 13!\"",
                ),
            )
        } else {
            listOf(
                DialogueLine(
                    speaker = Speaker.NARRATOR,
                    text = "Batu taman itu kini kosong, hanya menyisakan kelopak putih yang menari tertiup angin.",
                ),
            )
        }

        // ---- ROOM 13 (FINALE & MULTI-TWIST!) ----
        "r13_mirror" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Cermin oval retak dikelilingi melati layu. Di dalam kacanya tampak kamar hangat sebelum kebakaran—seolah waktu tidak pernah pergi.",
                showMirrorArt = true,
            ),
        )

        "r13_tape" -> listOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Pita kaset berputar perlahan dengan bunyi kresek yang menyayat hati...",
                sfx = "phone",
                onShowFlag = StoryFlag.TAPE_PLAYED,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Halo, Raka... ini rekaman ketiga kalinya aku datang ke sini tepat pukul 02:14.\"",
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Aku tidak marah kamu mendorongku keluar malam itu. Aku cuma sedih... karena jiwamu masih mengira akulah yang hilang.\"",
            ),
        )

        "r13_sari" -> buildFinaleDialogue(items)

        else -> emptyList()
    }

    private fun buildFinaleDialogue(items: Set<ItemId>): List<DialogueLine> {
        val hasTrueEvidence = ItemId.RED_RIBBON in items &&
            ItemId.MEDICAL_FILE in items &&
            ItemId.FAMILY_PHOTO in items

        val hasCharm = ItemId.JASMINE_CHARM in items

        val base = mutableListOf(
            DialogueLine(
                speaker = Speaker.NARRATOR,
                text = "Sosok di kursi kayu menoleh perlahan. Tidak ada darah atau monster—hanya Kak Sari yang menangis sambil memeluk erat foto ulang tahun kalian.",
                chapterTitle = "BABAK IV — Kamar 13",
                showMirrorArt = true,
                sfx = "thunder",
                onShowFlag = StoryFlag.CHAPTER_4_SHOWN,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Raka... akhirnya kamu masuk. Tiga tahun aku menunggu supaya kamu ingat apa yang sebenarnya terjadi malam itu.\"",
                showMirrorArt = true,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Malam kebakaran itu, kamu mendorongku keluar jendela lalu pintu besinya roboh menguncimu di dalam. Aku selamat... tapi kamu tidak pernah ikut keluar.\"",
                showMirrorArt = true,
                sfx = "twist",
            ),
            DialogueLine(
                speaker = Speaker.RAKA,
                text = "Jadi... selama ini aku bukan sedang mencarimu. Akulah yang tertinggal di malam 02:14 ini...",
                showMirrorArt = true,
            ),
            DialogueLine(
                speaker = Speaker.SARI,
                text = "\"Iya. Dan setiap tahun, ketika aku pulang dari rumah sakit, aku selalu membawa bunga melati supaya kamu tahu... aku baik-baik saja.\"",
                showMirrorArt = true,
            ),
        )

        if (hasTrueEvidence) {
            base.add(
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Tiba-tiba suara kaset berhenti mendadak! Udara hangat berubah membeku. Pita Merah di sakumu berpendar panas!",
                    glitch = true,
                    sfx = "heartbeat",
                    triggerShake = true,
                    showMirrorArt = true,
                )
            )
            base.add(
                DialogueLine(
                    speaker = Speaker.WHISPER,
                    text = "Sosok retak di balik cermin tersenyum meniru persis suara Kak Sari: \"Jangan dengarkan wanita itu, Raka. Tetaplah di sini bersamaku... cukup sebut namaku.\"",
                    glitch = true,
                    sfx = "twist",
                    triggerLightning = true,
                    showMirrorArt = true,
                )
            )
            if (hasCharm) {
                base.add(
                    DialogueLine(
                        speaker = Speaker.RAKA,
                        text = "Jimat Melati ini hangat sekali di genggamanku... Sekarang aku tahu pasti siapa yang harus kulepaskan dan siapa yang harus kulawan!",
                        showMirrorArt = true,
                    )
                )
            }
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
                text = "Jarum jam hampir bergeser dari 02:14. Pilihan mana yang akan kuambil sekarang?",
                showMirrorArt = true,
                choices = finalChoices,
            )
        )
        return base
    }
}
