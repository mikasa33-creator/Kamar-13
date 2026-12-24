extends Node
## Autoload singleton untuk status cerita, peta 8 ruangan, dan dialog Kamar 13.

const TILE_SIZE: int = 64
const PADLOCK_CODE: String = "294"

signal state_changed

var current_room: String = "HALL"
var spawn_tile: Vector2 = Vector2(8.5, 5.0)
var flags: Dictionary = {}
var items: Dictionary = {}
var endings_unlocked: Dictionary = {}
var lantern_on: bool = true
var is_hiding: bool = false
var sound_enabled: bool = true
var graphics_quality: String = "HIGH" # LOW, MEDIUM, HIGH
var orientation_mode: String = "PORTRAIT" # PORTRAIT, LANDSCAPE, AUTO
var virtual_move: Vector2 = Vector2.ZERO
var last_ending: String = ""

const ROOM_NAMES: Dictionary = {
	"HALL": "Koridor Utama",
	"RECEPTION": "Kamar 01 — Resepsionis",
	"SARI_ROOM": "Kamar 02 — Kamar Sari",
	"STORAGE": "Kamar 03 — Dapur & Arsip",
	"LIBRARY": "Kamar 04 — Ruang Baca",
	"CHAPEL": "Kamar 05 — Paviliun Doa",
	"GARDEN": "Taman Melati",
	"ROOM_13": "Kamar 13",
}

const PORTRAITS: Dictionary = {
	"RAKA": "res://assets/portraits/img_portrait_raka.jpg",
	"SARI": "res://assets/portraits/img_portrait_sari.jpg",
	"SHADOW": "res://assets/portraits/img_portrait_shadow.jpg",
	"DARMO": "res://assets/portraits/img_portrait_darmo.jpg",
	"NAYA": "res://assets/portraits/img_portrait_naya.jpg",
	"RATNA": "res://assets/portraits/img_portrait_ratna.jpg",
}

const ITEM_NAMES: Dictionary = {
	"BRASS_KEY": "Kunci Kuningan '01'",
	"OLD_FUSE": "Sekring Tua",
	"TORN_DIARY": "Sobekan Diary Sari",
	"FAMILY_PHOTO": "Foto Ulang Tahun",
	"RED_RIBBON": "Pita Merah Sari",
	"MEDICAL_FILE": "Laporan Kebakaran 2023",
	"JASMINE_CHARM": "Jimat Melati",
}

var ROOMS: Dictionary = {}


func _ready() -> void:
	_init_rooms()


func reset_run() -> void:
	current_room = "HALL"
	spawn_tile = Vector2(8.5, 5.0)
	flags.clear()
	items.clear()
	lantern_on = true
	is_hiding = false
	virtual_move = Vector2.ZERO
	state_changed.emit()


func has_flag(flag_name: String) -> bool:
	return bool(flags.get(flag_name, false))


func set_flag(flag_name: String) -> void:
	flags[flag_name] = true
	state_changed.emit()


func has_item(item_id: String) -> bool:
	return bool(items.get(item_id, false))


func add_item(item_id: String) -> void:
	items[item_id] = true
	state_changed.emit()


func unlock_ending(ending_id: String) -> void:
	endings_unlocked[ending_id] = true
	last_ending = ending_id
	state_changed.emit()


func set_graphics_quality(quality: String) -> void:
	graphics_quality = quality
	state_changed.emit()


func set_orientation_mode(mode: String) -> void:
	orientation_mode = mode
	if mode == "LANDSCAPE":
		DisplayServer.screen_set_orientation(DisplayServer.SCREEN_SENSOR_LANDSCAPE)
	elif mode == "AUTO":
		DisplayServer.screen_set_orientation(DisplayServer.SCREEN_SENSOR)
	else:
		DisplayServer.screen_set_orientation(DisplayServer.SCREEN_PORTRAIT)
	state_changed.emit()


func get_objective() -> String:
	if has_flag("ROOM13_UNLOCKED"):
		return "Masuki Kamar 13 (atas tengah) dan hadapi akhirnya."
	if has_flag("MEDICAL_READ") and not has_flag("MET_RATNA"):
		return "Temui Ibu Ratna di Kamar 05 (atas kanan)."
	if has_flag("MEDICAL_READ") and not has_item("JASMINE_CHARM"):
		return "Ambil Jimat Melati di Taman Melati (belakang Kamar 03)."
	if has_flag("MEDICAL_READ"):
		return "Buka gembok Kamar 13 dengan kode 2-9-4."
	if has_flag("FUSE_FIXED"):
		return "Buka Arsip (Kamar 03) & cek Cermin (Kamar 02)."
	if has_item("OLD_FUSE"):
		return "Pasang Sekring Tua di Kotak Sekring Kamar 03."
	if has_item("BRASS_KEY"):
		return "Buka laci Resepsionis di Kamar 01."
	if has_flag("GUESTBOOK_READ") and not has_flag("MET_NAYA"):
		return "Ambil Kunci Kuningan (Kamar 02) & temui Naya (Kamar 04)."
	if has_flag("GUESTBOOK_READ"):
		return "Cari Kunci Kuningan di lantai retak Kamar 02."
	if has_flag("MET_DARMO"):
		return "Periksa Buku Tamu di meja Resepsionis (Kamar 01)."
	return "Masuk ke Kamar 01 (kiri) dan temui Pak Darmo."


func get_objective_room() -> String:
	if has_flag("ROOM13_UNLOCKED"):
		return "ROOM_13"
	if has_flag("MEDICAL_READ") and not has_flag("MET_RATNA"):
		return "CHAPEL"
	if has_flag("MEDICAL_READ") and not has_item("JASMINE_CHARM"):
		return "GARDEN"
	if has_flag("MEDICAL_READ"):
		return "HALL"
	if has_flag("FUSE_FIXED"):
		return "STORAGE" if not has_item("MEDICAL_FILE") else "SARI_ROOM"
	if has_item("OLD_FUSE"):
		return "STORAGE"
	if has_item("BRASS_KEY"):
		return "RECEPTION"
	if has_flag("GUESTBOOK_READ"):
		return "SARI_ROOM"
	return "RECEPTION"


func get_journal_entries() -> Array:
	var out: Array = [
		{
			"title": "01. Malam yang Terhenti (02:14)",
			"body": "Aku terbangun di Penginapan Melati tanpa ingatan utuh. Tujuanku mencari tahu apa yang menimpa aku dan Kak Sari setelah kebakaran 14 Oktober 2023.",
		}
	]
	if has_flag("MET_DARMO"):
		out.append({"title": "02. Kesaksian Pak Darmo", "body": "Waktu di penginapan membeku pukul 02:14. Pak Darmo memintaku mengecek Buku Tamu dan menemui Naya di Kamar 04."})
	if has_flag("GUESTBOOK_READ"):
		out.append({"title": "03. Buku Tamu & Angka [ 2 ]", "body": "Tercatat: 'Raka & Sari — Kamar 13 (14 Okt 2023)'. Angka merah pertama: 2."})
	if has_flag("MET_NAYA"):
		out.append({"title": "04. Kronologi Menurut Naya", "body": "Kebakaran 2023 memadamkan listrik dan mengunci Arsip Kamar 03. Urutan: Kunci (02) → Laci (01) → Sekring (03)."})
	if has_item("BRASS_KEY"):
		out.append({"title": "05. Kunci '01' & Sosok di Lorong", "body": "Begitu Kunci Kuningan diambil, sosok bertopeng mulai berpatroli di Koridor Utama."})
	if has_flag("FUSE_FIXED"):
		out.append({"title": "07. Listrik Kembali Menyala", "body": "Sekring Tua terpasang di Kamar 03. Arsip terbuka dan Cermin retak Kamar 02 kini bisa diperiksa."})
	if has_flag("MIRROR_CHECKED") or has_item("RED_RIBBON"):
		out.append({"title": "08. Cermin Retak & Angka [ 9 ]", "body": "Angka kedua terukir di kaca: 9. Pita Merah milik Kak Sari terselip di balik bingkai."})
	if has_flag("MEDICAL_READ"):
		out.append({"title": "09. Kebenaran di Arsip [ 4 ]", "body": "Kak Sari SELAMAT, sedangkan Raka meninggal di Kamar 13 (14 Okt 2023). Kode gembok: 2 - 9 - 4."})
	if has_flag("MET_RATNA"):
		out.append({"title": "10. Kisah Ibu Ratna", "body": "Roh peniru di Kamar 13 memakan rasa rindu. Bawa Pita Merah, Foto, Laporan, dan Jimat Melati untuk mematahkannya."})
	if has_item("JASMINE_CHARM"):
		out.append({"title": "11. Jimat Melati dari Taman", "body": "Untaian melati dari Kak Sari melindungi ingatanku dari suara palsu."})
	return out


func _init_rooms() -> void:
	ROOMS = {
		"HALL": {
			"rows": [
				"###WD###L###DW####",
				"#................#",
				"#.......c........#",
				"#.......c........#",
				"#.......c........#",
				"D.cccccccccccccc.D",
				"#.......c........#",
				"#.......c........#",
				"#.......c........#",
				"#................#",
				"####W###L###DW####",
			],
			"doors": {
				Vector2i(0, 5): {"to": "RECEPTION", "spawn": Vector2(11.6, 5.0)},
				Vector2i(4, 0): {"to": "SARI_ROOM", "spawn": Vector2(6.5, 7.6)},
				Vector2i(12, 0): {"to": "CHAPEL", "spawn": Vector2(5.5, 7.6)},
				Vector2i(17, 5): {"to": "STORAGE", "spawn": Vector2(1.8, 5.0)},
				Vector2i(12, 10): {"to": "LIBRARY", "spawn": Vector2(6.5, 1.8)},
				Vector2i(8, 0): {"to": "ROOM_13", "spawn": Vector2(5.5, 7.6), "locked_flag": "ROOM13_UNLOCKED"},
			},
			"npcs": [],
			"props": [
				{"id": "hall_door_13", "pos": Vector2i(8, 0), "label": "Pintu 13", "color": Color(0.55, 0.16, 0.16)},
				{"id": "hall_front_door", "pos": Vector2i(8, 10), "label": "Pintu Keluar", "color": Color(0.35, 0.25, 0.2)},
				{"id": "hall_wardrobe", "pos": Vector2i(1, 1), "label": "Sembunyi", "hide": true, "color": Color(0.34, 0.22, 0.15)},
				{"id": "hall_wardrobe_e", "pos": Vector2i(16, 1), "label": "Sembunyi", "hide": true, "color": Color(0.34, 0.22, 0.15)},
				{"id": "hall_note", "pos": Vector2i(8, 7), "label": "Catatan", "color": Color(0.95, 0.85, 0.55)},
			],
			"candles": [Vector2i(6, 1), Vector2i(10, 1)],
			"ambient": Color(0.34, 0.29, 0.42),
			"patrol_y": 5.0,
			"rain": false,
		},
		"RECEPTION": {
			"rows": [
				"###W######W###",
				"#............#",
				"#............#",
				"#............#",
				"#..ccc.......#",
				"#..ccc.......D",
				"#..ccc.......#",
				"#............#",
				"#............#",
				"##############",
			],
			"doors": {
				Vector2i(13, 5): {"to": "HALL", "spawn": Vector2(1.8, 5.0)},
			},
			"npcs": [
				{"id": "npc_darmo", "pos": Vector2(9.5, 2.6), "label": "Pak Darmo", "sprite": "res://assets/sprites/sprite_darmo.png"},
			],
			"props": [
				{"id": "rec_guestbook", "pos": Vector2i(6, 2), "label": "Buku Tamu", "color": Color(0.82, 0.72, 0.52)},
				{"id": "rec_phone", "pos": Vector2i(4, 2), "label": "Telepon", "color": Color(0.28, 0.24, 0.24)},
				{"id": "rec_drawer", "pos": Vector2i(8, 2), "label": "Laci '01'", "color": Color(0.52, 0.36, 0.22)},
				{"id": "rec_clock", "pos": Vector2i(6, 1), "label": "Jam 02:14", "color": Color(0.66, 0.54, 0.36)},
			],
			"candles": [Vector2i(11, 1)],
			"ambient": Color(0.38, 0.32, 0.38),
			"rain": false,
		},
		"SARI_ROOM": {
			"rows": [
				"###W##W###W###",
				"#............#",
				"#...cccccc...#",
				"#...cccccc...#",
				"#...cccccc...#",
				"#...cccccc...#",
				"#...cccccc...#",
				"#............#",
				"#............#",
				"######D#######",
			],
			"doors": {
				Vector2i(6, 9): {"to": "HALL", "spawn": Vector2(4.5, 1.7)},
			},
			"npcs": [],
			"props": [
				{"id": "sari_bed", "pos": Vector2i(2, 1), "label": "Ranjang", "color": Color(0.62, 0.30, 0.34)},
				{"id": "sari_photo", "pos": Vector2i(4, 1), "label": "Foto", "color": Color(0.82, 0.78, 0.66)},
				{"id": "sari_mirror", "pos": Vector2i(7, 1), "label": "Cermin", "color": Color(0.65, 0.78, 0.88)},
				{"id": "sari_wardrobe", "pos": Vector2i(12, 1), "label": "Sembunyi", "hide": true, "color": Color(0.34, 0.22, 0.15)},
				{"id": "sari_floorboard", "pos": Vector2i(10, 5), "label": "Lantai Retak", "color": Color(0.88, 0.72, 0.32)},
			],
			"candles": [Vector2i(9, 1)],
			"ambient": Color(0.39, 0.31, 0.44),
			"rain": false,
		},
		"STORAGE": {
			"rows": [
				"###W######W###",
				"#ssssssssssss#",
				"#ssssssssssss#",
				"#ssssssssssss#",
				"#ssssssssssss#",
				"DssssssssssssD",
				"#ssssssssssss#",
				"#ssssssssssss#",
				"#ssssssssssss#",
				"##############",
			],
			"doors": {
				Vector2i(0, 5): {"to": "HALL", "spawn": Vector2(15.6, 5.0)},
				Vector2i(13, 5): {"to": "GARDEN", "spawn": Vector2(1.8, 5.0)},
			},
			"npcs": [],
			"props": [
				{"id": "sto_fusebox", "pos": Vector2i(3, 1), "label": "Kotak Sekring", "color": Color(0.36, 0.48, 0.42)},
				{"id": "sto_archive", "pos": Vector2i(8, 1), "label": "Arsip 2023", "color": Color(0.45, 0.42, 0.46)},
				{"id": "sto_doll", "pos": Vector2i(10, 2), "label": "Boneka Kayu", "color": Color(0.72, 0.56, 0.46)},
				{"id": "sto_crates", "pos": Vector2i(4, 7), "label": "Peti Tua", "color": Color(0.48, 0.32, 0.18)},
			],
			"candles": [Vector2i(1, 1)],
			"ambient": Color(0.30, 0.34, 0.42),
			"rain": false,
		},
		"LIBRARY": {
			"rows": [
				"######D#######",
				"#............#",
				"#..cccccccc..#",
				"#..cccccccc..#",
				"#..cccccccc..#",
				"#..cccccccc..#",
				"#..cccccccc..#",
				"#............#",
				"#............#",
				"###W######W###",
			],
			"doors": {
				Vector2i(6, 0): {"to": "HALL", "spawn": Vector2(12.5, 9.0)},
			},
			"npcs": [
				{"id": "npc_naya", "pos": Vector2(6.5, 4.5), "label": "Naya", "sprite": "res://assets/sprites/sprite_naya.png"},
			],
			"props": [
				{"id": "lib_books", "pos": Vector2i(2, 1), "label": "Rak Arsip", "color": Color(0.42, 0.25, 0.18)},
				{"id": "lib_piano", "pos": Vector2i(2, 4), "label": "Piano Tua", "color": Color(0.18, 0.16, 0.20)},
				{"id": "lib_note", "pos": Vector2i(9, 4), "label": "Catatan Riset", "color": Color(0.95, 0.85, 0.55)},
			],
			"candles": [Vector2i(11, 7)],
			"ambient": Color(0.33, 0.34, 0.48),
			"rain": false,
		},
		"CHAPEL": {
			"rows": [
				"###W####W###",
				"#..cccccc..#",
				"#..cccccc..#",
				"#..cccccc..#",
				"#..cccccc..#",
				"#..cccccc..#",
				"#..cccccc..#",
				"#..cccccc..#",
				"#..........#",
				"#####D######",
			],
			"doors": {
				Vector2i(5, 9): {"to": "HALL", "spawn": Vector2(12.5, 1.7)},
			},
			"npcs": [
				{"id": "npc_ratna", "pos": Vector2(5.5, 3.6), "label": "Ibu Ratna", "sprite": "res://assets/sprites/sprite_ratna.png"},
			],
			"props": [
				{"id": "cha_altar", "pos": Vector2i(5, 1), "label": "Altar Melati", "color": Color(0.86, 0.82, 0.72)},
				{"id": "cha_plaque", "pos": Vector2i(9, 7), "label": "Prasasti", "color": Color(0.58, 0.56, 0.62)},
			],
			"candles": [Vector2i(3, 2), Vector2i(8, 2), Vector2i(2, 5), Vector2i(9, 5)],
			"ambient": Color(0.42, 0.33, 0.46),
			"rain": false,
		},
		"GARDEN": {
			"rows": [
				"################",
				"#ssssssssssssss#",
				"#ssssssssssssss#",
				"#ssssssssssssss#",
				"#ssssssssssssss#",
				"Dssssssssssssss#",
				"#ssssssssssssss#",
				"#ssssssssssssss#",
				"#ssssssssssssss#",
				"################",
			],
			"doors": {
				Vector2i(0, 5): {"to": "STORAGE", "spawn": Vector2(11.6, 5.0)},
			},
			"npcs": [],
			"props": [
				{"id": "gar_well", "pos": Vector2i(6, 3), "label": "Sumur Tua", "color": Color(0.32, 0.38, 0.46)},
				{"id": "gar_memorial", "pos": Vector2i(11, 2), "label": "Batu Peringatan", "color": Color(0.58, 0.60, 0.66)},
				{"id": "gar_note", "pos": Vector2i(8, 6), "label": "Jimat Melati", "color": Color(0.95, 0.96, 0.90)},
			],
			"candles": [Vector2i(10, 5)],
			"ambient": Color(0.24, 0.32, 0.48),
			"rain": true,
		},
		"ROOM_13": {
			"rows": [
				"###W####W###",
				"#...cccc...#",
				"#...cccc...#",
				"#...cccc...#",
				"#...cccc...#",
				"#...cccc...#",
				"#...cccc...#",
				"#...cccc...#",
				"#..........#",
				"#####D######",
			],
			"doors": {
				Vector2i(5, 9): {"to": "HALL", "spawn": Vector2(8.5, 1.7)},
			},
			"npcs": [
				{"id": "r13_sari", "pos": Vector2(5.5, 2.6), "label": "Kak Sari", "sprite": "res://assets/sprites/sprite_sari.png"},
			],
			"props": [
				{"id": "r13_mirror", "pos": Vector2i(2, 3), "label": "Cermin Retak", "color": Color(0.65, 0.78, 0.88)},
				{"id": "r13_tape", "pos": Vector2i(9, 3), "label": "Pita Kaset", "color": Color(0.36, 0.32, 0.36)},
			],
			"candles": [Vector2i(3, 1), Vector2i(8, 1)],
			"ambient": Color(0.45, 0.28, 0.32),
			"rain": false,
		},
	}


func get_prologue_slides() -> Array:
	return [
		{
			"time": "MALAM KEBAKARAN • 14 OKT 2023",
			"title": "Dua Bersaudara",
			"speaker": "Narator",
			"text": "Raka (19) dan kakaknya, Sari (23), menginap di Penginapan Melati untuk merayakan ulang tahun Raka. Pukul 02:14 dini hari, kebakaran hebat melanda lorong atas.",
			"portrait": "",
		},
		{
			"time": "DETIK TERAKHIR • 02:14",
			"title": "Pintu yang Terkunci",
			"speaker": "Sari",
			"text": "\"Raka! Pegang tanganku—jendelanya sudah terbuka! Jangan pedulikan tas itu, cepat keluar bersamaku!\"",
			"portrait": "SARI",
		},
		{
			"time": "TIGA TAHUN KEMUDIAN • 02:14",
			"title": "Terbangun Lagi",
			"speaker": "Raka",
			"text": "Aku tersentak bangun di koridor Penginapan Melati tanpa tahu bagaimana aku sampai di sini. Yang kuingat cuma pesan suara dari nomor lama Kak Sari.",
			"portrait": "RAKA",
		},
		{
			"time": "PESAN SUARA • 00:08",
			"title": "Peringatan",
			"speaker": "Bisikan",
			"text": "\"Raka, carilah kebenarannya sebelum membuka Kamar 13. Jangan langsung percaya suara yang memanggil namamu di balik cermin.\"",
			"portrait": "SHADOW",
		},
	]


func get_dialogue(target_id: String) -> Array:
	match target_id:
		"npc_darmo":
			if has_flag("MEDICAL_READ"):
				return [
					{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Kamu sudah tahu siapa yang tak pulang malam itu... Sebelum membuka Kamar 13 (kode 2-9-4), temui Ibu Ratna di Kamar 05.\""},
				]
			if not has_flag("MET_DARMO"):
				return [
					{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Aku Pak Darmo, penjaga malam Penginapan Melati. Maaf lampu redup sejak kebakaran besar tahun 2023.\"", "flag": "MET_DARMO"},
					{"speaker": "Raka", "portrait": "RAKA", "text": "Pak, kenapa semua jam di sini berhenti di 02:14?"},
					{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Cek Buku Tamu di sebelahku. Setelah itu, temui Naya di Kamar 04 (bawah kanan lorong)—ia mencatat kronologinya dengan rapi.\""},
				]
			return [
				{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Cek Buku Tamu di meja untuk angka pertama, lalu bicara dengan Naya di Kamar 04.\""},
			]
		"npc_naya":
			if has_flag("MEDICAL_READ"):
				return [
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Laporan 15 Okt 2023 mencatat satu korban di Kamar 13: Raka. Temui Ibu Ratna di Kamar 05 dan bawa Pita Merah + Jimat Melati!\""},
				]
			if not has_flag("MET_NAYA"):
				return [
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Aku Naya, jurnalis yang meliput kebakaran 14 Okt 2023 di Kamar 13. Listrik padam membuat Lemari Arsip Kamar 03 terkunci.\"", "flag": "MET_NAYA"},
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Urutannya: (1) Buku Tamu Kamar 01 → (2) Kunci Kuningan Kamar 02 → (3) Sekring di laci Kamar 01 → (4) Listrik & Arsip Kamar 03 → (5) Ibu Ratna Kamar 05.\""},
				]
			return [
				{"speaker": "Naya", "portrait": "NAYA", "text": "\"Ingat kodenya berasal dari Buku Tamu (01), Cermin Retak (02), dan Arsip Kebakaran (03).\""},
			]
		"npc_ratna":
			if not has_flag("MET_RATNA"):
				return [
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "\"Aku Ibu Ratna, pemilik lama Penginapan Melati. Sepuluh tahun lalu, seorang tamu meninggal sendirian di Kamar 13.\"", "flag": "MET_RATNA"},
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "\"Roh peniru itu menyamar menjadi suara orang tersayangmu. Bawa Pita Merah, Foto Keluarga, Laporan, dan Jimat Melati untuk mengakhirinya.\""},
				]
			return [
				{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "\"Jangan takut membedakan cinta Kak Sari yang nyata... dan bisikan peniru di balik cermin.\""},
			]
		"hall_note":
			return [
				{"speaker": "Catatan", "portrait": "", "text": "Kiri: Kamar 01 (Pak Darmo) • Atas Kiri: Kamar 02 (Sari) • Kanan: Kamar 03 (Arsip & Taman) • Bawah Kanan: Kamar 04 (Naya) • Atas Kanan: Kamar 05 (Bu Ratna)."},
			]
		"hall_door_13":
			if not has_flag("ROOM13_UNLOCKED"):
				return [
					{"speaker": "Raka", "portrait": "RAKA", "text": "Gembok Kamar 13 butuh tiga digit angka dari Kamar 01, 02, dan 03.", "open_padlock": true},
				]
			return []
		"hall_front_door":
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Pintu keluar dirantai erat. Misteri Kamar 13 harus kuselesaikan lebih dulu."}]
		"rec_guestbook":
			return [
				{"speaker": "Buku Tamu", "portrait": "", "text": "14 Oktober 2023 • 02:14 — Raka & Sari — Kamar 13. Di sudut halaman tergores angka merah pertama: [ 2 ].", "flag": "GUESTBOOK_READ"},
				{"speaker": "Raka", "portrait": "RAKA", "text": "Ini tulisan tanganku sendiri... kenapa tercatat tiga tahun yang lalu?"},
			]
		"rec_phone":
			return [
				{"speaker": "Sari", "portrait": "SARI", "text": "\"Raka... cari kebenarannya di Arsip Kamar 03, jangan langsung percaya suara di balik cermin!\"", "flag": "PHONE_ANSWERED"},
			]
		"rec_clock":
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Jam dinding membeku di angka 02:14."}]
		"rec_drawer":
			if has_item("BRASS_KEY") and not has_item("OLD_FUSE"):
				return [
					{"speaker": "Narator", "portrait": "", "text": "Kunci Kuningan membuka laci! Kamu mendapat Sekring Tua dan Sobekan Diary Sari.", "item": "OLD_FUSE"},
					{"speaker": "Sari", "portrait": "SARI", "text": "\"Pintu besi roboh menutup jalan keluar Raka...\"", "item": "TORN_DIARY"},
				]
			if has_item("OLD_FUSE"):
				return [{"speaker": "Narator", "portrait": "", "text": "Laci sudah kosong."}]
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Laci bertanda '01'. Kuncinya ada di lantai retak Kamar 02."}]
		"sari_floorboard":
			if not has_item("BRASS_KEY"):
				return [
					{"speaker": "Raka", "portrait": "RAKA", "text": "Di balik papan retak ada Kunci Kuningan '01'! Aku bisa membuka laci Kamar 01 sekarang.", "item": "BRASS_KEY"},
					{"speaker": "Bisikan", "portrait": "SHADOW", "text": "Langkah berat menggema di Koridor Utama... Sosok bertopeng mulai berpatroli!"},
				]
			return [{"speaker": "Narator", "portrait": "", "text": "Celah papan lantai sudah kosong."}]
		"sari_photo":
			if not has_item("FAMILY_PHOTO"):
				return [
					{"speaker": "Narator", "portrait": "", "text": "Foto ulang tahun Raka & Sari. Di belakang bahu Sari tampak bayangan tinggi bertopeng retak.", "item": "FAMILY_PHOTO"},
				]
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Kusimpan foto ini sebagai bukti."}]
		"sari_mirror":
			if has_flag("FUSE_FIXED") and not has_item("RED_RIBBON"):
				return [
					{"speaker": "Raka", "portrait": "RAKA", "text": "Di balik bingkai cermin terselip Pita Merah Kak Sari! Di sudut kaca terukir angka kedua: [ 9 ].", "item": "RED_RIBBON", "flag": "MIRROR_CHECKED"},
				]
			return [{"speaker": "Catatan", "portrait": "", "text": "Di debu cermin terukir angka kedua: [ 9 ]. Nyalakan listrik di Kamar 03 untuk melihat benda di balik bingkai.", "flag": "MIRROR_CHECKED"}]
		"sari_bed":
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Kelopak melati segar tertata rapi di atas bantal Kak Sari."}]
		"sto_fusebox":
			if has_flag("FUSE_FIXED"):
				return [{"speaker": "Narator", "portrait": "", "text": "Sekring stabil. Lampu indikator hijau menyala."}]
			if has_item("OLD_FUSE"):
				return [
					{"speaker": "Narator", "portrait": "", "text": "Sekring Tua terpasang! Listrik Penginapan Melati kembali menyala hangat!", "flag": "FUSE_FIXED"},
					{"speaker": "Raka", "portrait": "RAKA", "text": "Sekarang Lemari Arsip di kanan sudah terbuka, dan aku bisa mengecek lagi cermin Kamar 02!"},
				]
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Sekring utama hangus. Ambil Sekring Tua di laci Resepsionis Kamar 01."}]
		"sto_archive":
			if not has_flag("FUSE_FIXED"):
				return [{"speaker": "Raka", "portrait": "RAKA", "text": "Lemari Arsip dikunci magnetik. Pasang Sekring Tua dulu."}]
			if not has_item("MEDICAL_FILE"):
				return [
					{"speaker": "Arsip 2023", "portrait": "", "text": "15 OKT 2023 — Korban SELAMAT: Sari (23). Korban MENINGGAL: Raka (19) di Kamar 13.", "item": "MEDICAL_FILE", "flag": "MEDICAL_READ"},
					{"speaker": "Catatan", "portrait": "", "text": "Angka ketiga: [ 4 ]. Kode gembok Kamar 13 lengkap: [ 2 - 9 - 4 ]."},
				]
			return [{"speaker": "Arsip 2023", "portrait": "", "text": "Kode gembok Kamar 13: [ 2 - 9 - 4 ]."}]
		"sto_doll":
			return [{"speaker": "Bisikan", "portrait": "SHADOW", "text": "\"Jangan biarkan Raka ingat... penginapan ini akan kembali sunyi.\""}]
		"sto_crates":
			return [{"speaker": "Catatan", "portrait": "", "text": "Di pintu belakang Kamar 03 terdapat Taman Melati tempat Kak Sari meninggalkan Jimat Melati."}]
		"lib_books":
			return [{"speaker": "Catatan", "portrait": "", "text": "Kliping 2016: Tamu Kamar 13 wafat sambil memegang cermin retak."}]
		"lib_piano":
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Nada lembut piano ini mengingatkan lagu tidur Kak Sari."}]
		"lib_note":
			return [{"speaker": "Catatan Riset", "portrait": "", "text": "Angka 1 = Buku Tamu (01) • Angka 2 = Cermin (02) • Angka 3 = Arsip (03)."}]
		"cha_altar":
			return [{"speaker": "Narator", "portrait": "", "text": "Rangkaian melati segar dan tiga lilin doa menyala tenang."}]
		"cha_plaque":
			return [{"speaker": "Prasasti", "portrait": "", "text": "\"Untuk Raka (19), yang memilih mendorong kakaknya keluar dari api, 14 Oktober 2023.\""}]
		"gar_well":
			return [{"speaker": "Bisikan", "portrait": "SHADOW", "text": "Pantulan air sumur memperlihatkan pria kesepian yang dulu tinggal di Kamar 13."}]
		"gar_memorial":
			return [{"speaker": "Sari", "portrait": "SARI", "text": "\"Maaf Kakak selalu datang malam hari, Dek. Kakak sudah baik-baik saja. Kamu boleh beristirahat.\""}]
		"gar_note":
			if not has_item("JASMINE_CHARM"):
				return [{"speaker": "Narator", "portrait": "", "text": "Kamu menemukan Jimat Melati peninggalan Kak Sari!", "item": "JASMINE_CHARM"}]
			return [{"speaker": "Narator", "portrait": "", "text": "Kelopak melati putih basah oleh hujan."}]
		"r13_mirror":
			return [{"speaker": "Narator", "portrait": "", "text": "Cermin oval retak memantulkan Kamar 13 yang hangat sebelum kebakaran 2023."}]
		"r13_tape":
			return [{"speaker": "Sari", "portrait": "SARI", "text": "\"Raka, terima kasih sudah menyelamatkan hidup Kakak malam itu. Jangan salahkan dirimu lagi.\""}]
		"r13_sari":
			var has_true := has_item("RED_RIBBON") and has_item("MEDICAL_FILE") and has_item("FAMILY_PHOTO")
			var lines: Array = [
				{"speaker": "Sari", "portrait": "SARI", "text": "\"Raka... akhirnya kau mengingat semuanya. Tiga tahun aku berdoa agar jiwamu bebas dari suara palsu di kamar ini.\""},
				{"speaker": "Raka", "portrait": "RAKA", "text": "Maaf membuatmu menunggu lama, Kak. Sekarang aku mengerti."},
			]
			if has_true:
				lines.append({"speaker": "Bisikan", "portrait": "SHADOW", "text": "\"Jangan pergi, Raka! Tetaplah di sini bersamaku—sebut namaku!\""})
			lines.append({
				"speaker": "Raka",
				"portrait": "RAKA",
				"text": "Jarum jam hampir bergeser dari 02:14. Pilihan mana yang kuambil?",
				"choices": [
					{"label": "Tetap tinggal selamanya (Loop Ending)", "ending": "LOOP"},
					{"label": "Berpamitan dengan tenang (Good Ending)", "ending": "LET_GO"},
					{"label": "Lawan peniru! Hancurkan kutukan (True Ending)", "ending": "TRUE_TRUTH", "enabled": has_true},
				],
			})
			return lines
	return []
