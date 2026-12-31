extends Node
## Autoload singleton untuk status cerita lengkap (Prolog + Bab 1–5), peta 8 ruangan, dan dialog Kamar 13.

const TILE_SIZE: int = 64
const PADLOCK_CODE: String = "294"

signal state_changed

var current_room: String = "ROOM_13"
var spawn_tile: Vector2 = Vector2(5.5, 6.2)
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
	"STORAGE": "Kamar 03 — Ruang Arsip",
	"LIBRARY": "Kamar 04 — Perpustakaan",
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
	"TORN_DIARY": "Sobekan Catatan Sari",
	"FAMILY_PHOTO": "Foto Ulang Tahun",
	"RED_RIBBON": "Pita Merah Sari",
	"MEDICAL_FILE": "Laporan Kebakaran & Medis",
	"JASMINE_CHARM": "Jimat Melati",
}

var ROOMS: Dictionary = {}


func _ready() -> void:
	_init_rooms()


func reset_run() -> void:
	current_room = "ROOM_13"
	spawn_tile = Vector2(5.5, 6.2)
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


func has_all_four_evidence() -> bool:
	return has_item("RED_RIBBON") and has_item("FAMILY_PHOTO") and has_item("MEDICAL_FILE") and has_item("JASMINE_CHARM")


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


func get_active_npcs(room_id: String) -> Array:
	var list: Array = []
	match room_id:
		"RECEPTION":
			list.append({"id": "npc_darmo", "pos": Vector2(9.5, 2.6), "label": "Pak Darmo", "sprite": "res://assets/sprites/sprite_darmo.png"})
		"LIBRARY":
			if not has_flag("MET_NAYA"):
				list.append({"id": "npc_naya", "pos": Vector2(6.5, 4.5), "label": "Naya", "sprite": "res://assets/sprites/sprite_naya.png"})
		"STORAGE":
			if has_flag("MET_NAYA"):
				list.append({"id": "npc_naya", "pos": Vector2(7.0, 2.8), "label": "Naya", "sprite": "res://assets/sprites/sprite_naya.png"})
		"GARDEN":
			if not has_flag("MET_RATNA_GARDEN"):
				list.append({"id": "npc_ratna", "pos": Vector2(9.0, 4.4), "label": "Ibu Ratna", "sprite": "res://assets/sprites/sprite_ratna.png"})
		"CHAPEL":
			if has_flag("MET_RATNA_GARDEN"):
				list.append({"id": "npc_ratna", "pos": Vector2(5.5, 3.6), "label": "Ibu Ratna", "sprite": "res://assets/sprites/sprite_ratna.png"})
		"ROOM_13":
			if has_flag("ROOM13_UNLOCKED"):
				list.append({"id": "r13_sari", "pos": Vector2(5.5, 2.8), "label": "Kak Sari", "sprite": "res://assets/sprites/sprite_sari.png"})
	return list


func get_objective() -> String:
	if has_flag("ROOM13_UNLOCKED"):
		return "Temui suara di dalam Kamar 13 dan hadapi kebenaran."
	if has_flag("RATNA_CONFESSED") and has_all_four_evidence():
		return "Buka gembok Kamar 13 dengan kode 2-9-4."
	if has_flag("RATNA_CONFESSED"):
		if not has_item("RED_RIBBON"):
			return "Ambil Pita Merah di balik cermin Kamar 02."
		if not has_item("FAMILY_PHOTO"):
			return "Ambil Foto Ulang Tahun di dinding Kamar 02."
		if not has_item("JASMINE_CHARM"):
			return "Ambil Jimat Melati di Taman Melati (belakang Kamar 03)."
		return "Buka gembok Kamar 13 dengan kode 2-9-4."
	if has_flag("MET_RATNA_GARDEN"):
		if not has_item("RED_RIBBON"):
			return "Cari Pita Merah milik Sari di cermin Kamar 02."
		if not has_item("FAMILY_PHOTO"):
			return "Ambil Foto Ulang Tahun di dinding Kamar 02."
		if not has_item("JASMINE_CHARM"):
			return "Ambil Jimat Melati di Taman Melati."
		return "Temui Ibu Ratna di Paviliun Doa (Kamar 05)."
	if has_flag("MEDICAL_READ"):
		return "Cari Ibu Ratna di Taman Melati (pintu belakang Kamar 03)."
	if has_flag("FUSE_FIXED"):
		return "Buka Lemari Arsip di Kamar 03 bersama Naya."
	if has_item("OLD_FUSE"):
		return "Pasang Sekring Tua di Kotak Sekring Kamar 03."
	if has_item("BRASS_KEY"):
		return "Buka laci '01' di meja Resepsionis (Kamar 01)."
	if has_flag("ARCHIVE_VISITED"):
		return "Cari Kunci Kuningan di lantai retak Kamar 02."
	if has_flag("MET_NAYA"):
		return "Susul Naya dan periksa Ruang Arsip (Kamar 03)."
	if has_flag("GUESTBOOK_READ"):
		return "Temui Naya di Perpustakaan (Kamar 04, bawah kanan)."
	if has_flag("MET_DARMO"):
		return "Periksa Buku Tamu di meja Resepsionis (Kamar 01)."
	if has_flag("LEFT_R13_ONCE"):
		return "Temui Pak Darmo di Resepsionis (Kamar 01, kiri)."
	if has_flag("R13_PHONE_DONE"):
		return "Keluar dari Kamar 13 menuju lorong penginapan."
	return "Periksa ponsel tua yang menyala di meja Kamar 13."


func get_objective_room() -> String:
	if has_flag("ROOM13_UNLOCKED"):
		return "ROOM_13"
	if has_flag("RATNA_CONFESSED") and has_all_four_evidence():
		return "HALL"
	if has_flag("MET_RATNA_GARDEN"):
		if not has_item("RED_RIBBON") or not has_item("FAMILY_PHOTO"):
			return "SARI_ROOM"
		if not has_item("JASMINE_CHARM"):
			return "GARDEN"
		if not has_flag("RATNA_CONFESSED"):
			return "CHAPEL"
		return "HALL"
	if has_flag("MEDICAL_READ"):
		return "GARDEN"
	if has_flag("FUSE_FIXED") or has_item("OLD_FUSE"):
		return "STORAGE"
	if has_item("BRASS_KEY"):
		return "RECEPTION"
	if has_flag("ARCHIVE_VISITED"):
		return "SARI_ROOM"
	if has_flag("MET_NAYA"):
		return "STORAGE"
	if has_flag("GUESTBOOK_READ"):
		return "LIBRARY"
	if has_flag("LEFT_R13_ONCE"):
		return "RECEPTION"
	return "ROOM_13"


func get_journal_entries() -> Array:
	var out: Array = [
		{
			"title": "01. Malam yang Terhenti (02:14)",
			"body": "Tiga tahun setelah kebakaran 14 Oktober 2023, aku terbangun di Kamar 13 tanpa ingatan utuh. Pesan suara Kak Sari memperingatkanku agar tak mempercayai suara dari balik cermin.",
		}
	]
	if has_flag("R13_PHONE_DONE"):
		out.append({"title": "02. Ketukan di Pintu Kamar 13", "body": "Suara mirip Kak Sari memintaku membuka pintu. Ponsel yang mati menyala lagi: 'Jangan buka.' Setelah kuku menggores pintu, jejak basah mengarah ke lorong."})
	if has_flag("HALL_TV_SEEN"):
		out.append({"title": "03. Siaran Semut di Koridor", "body": "TV lorong menyebut korban Kamar 13 dan menampakkan sosok perempuan berwajah seperti kaca retak."})
	if has_flag("MET_DARMO"):
		out.append({"title": "04. Peringatan Pak Darmo", "body": "Pak Darmo terkejut melihatku bangun. Pesannya jelas: 'Kalau bertemu seseorang mirip orang yang kamu kenal, pastikan dia punya bayangan.'"})
	if has_flag("GUESTBOOK_READ"):
		out.append({"title": "05. Buku Tamu & Angka [ 2 ]", "body": "Tercatat: Raka & Sari — Kamar 13 — 14 Okt 2023. Angka merah pertama: 2."})
	if has_flag("MET_NAYA"):
		out.append({"title": "06. Naya & Suara Tiruan", "body": "Naya memperlihatkan salinan awal bahwa Raka meninggal. Suara palsu Naya memanggil dari balik rak. Tertulis: DIA TIDAK PERNAH PERGI."})
	if has_flag("ARCHIVE_VISITED"):
		out.append({"title": "07. Kliping 2016 di Ruang Arsip", "body": "Pada 2016, seorang tamu meninggal di Kamar 13 sambil memegang cermin retak. Lemari Arsip terkunci listrik—butuh Kunci Kuningan (02) → Sekring (01) → Kotak Sekring (03)."})
	if has_flag("MEDICAL_READ"):
		out.append({"title": "08. Laporan Kebakaran & Angka [ 4 ]", "body": "Sari SELAMAT, Raka MENINGGAL di Kamar 13. Saksi: Ibu Ratna. Angka merah ketiga: 4. Sosok bertopeng menampakkan diri di Arsip!"})
	if has_flag("MET_RATNA_GARDEN"):
		out.append({"title": "09. Ibu Ratna & Suara Anak Kecil", "body": "Entitas Kamar 13 bukan arwah korban 2016, melainkan sesuatu yang meniru orang tersayang. Suara anak kecil memanggil Ibu Ratna dari balik melati!"})
	if has_item("RED_RIBBON"):
		out.append({"title": "10. Pita Merah & Angka [ 9 ]", "body": "Di cermin retak Kamar 02 terukir angka kedua: 9. Kode gembok lengkap: 2 - 9 - 4. Pita Merah Sari terselip di balik bingkai."})
	if has_item("FAMILY_PHOTO"):
		out.append({"title": "11. Foto Tanpa Bayangan", "body": "Di belakang bahu Kak Sari pada foto ulang tahunku, sosok bertopeng berdiri tanpa memiliki bayangan di karpet."})
	if has_item("JASMINE_CHARM"):
		out.append({"title": "12. Jimat Melati", "body": "Untaian melati dari Taman Melati. Wanginya membuat suara palsu dari balik kaca terdengar lebih jauh."})
	if has_flag("RATNA_CONFESSED"):
		out.append({"title": "13. Rahasia 2016: Arman", "body": "Korban 2016 bernama Arman, tamu Kamar 13 yang meninggal sambil memegang cermin retak. Ibu Ratna sempat menutupi catatan itu—lalu sadar sosok peniru itu bukan Arman."})
	if has_flag("ARMAN_ARCHIVE_FOUND"):
		out.append({"title": "14. Kliping & Label Nama Arman", "body": "Di dekat peti arsip terselip catatan yang hilang dari buku tamu 2016: nama Arman, Kamar 13, dan laporan pertama bahwa cermin itu berubah pukul 02:14."})
	if has_flag("ARMAN_WARNING_FOUND"):
		out.append({"title": "15. Peringatan dari Sumur", "body": "Pantulan air sumur tidak mengikuti langit malam. Ada goresan samar di bibir batu: jangan percaya wajah yang memanggil dari dalam kaca."})
	return out


func _init_rooms() -> void:
	ROOMS = {
		"HALL": {
			"rows": [
				"_##WD###L###DW###_",
				"#.......c........#",
				"#..#....c....#...#",
				"#..#....c....#...#",
				"##......c.......##",
				"D.cccccccccccccc.D",
				"##......c.......##",
				"#..#....c....#...#",
				"#.......c........#",
				"_###....c....####_",
				"___#####L###DW#___"
			],
			"doors": {
				Vector2i(0, 5): {"to": "RECEPTION", "spawn": Vector2(11.5, 5.5)},
				Vector2i(4, 0): {"to": "SARI_ROOM", "spawn": Vector2(6.5, 7.6)},
				Vector2i(12, 0): {"to": "CHAPEL", "spawn": Vector2(5.5, 7.6)},
				Vector2i(17, 5): {"to": "STORAGE", "spawn": Vector2(2.0, 5.5)},
				Vector2i(12, 10): {"to": "LIBRARY", "spawn": Vector2(6.5, 1.8)},
				Vector2i(8, 0): {"to": "ROOM_13", "spawn": Vector2(5.5, 7.6), "locked_flag": "ROOM13_UNLOCKED"},
			},
			"props": [
				{"id": "hall_door_13", "pos": Vector2i(8, 0), "label": "Pintu 13", "color": Color(0.55, 0.16, 0.16)},
				{"id": "hall_tv", "pos": Vector2i(6, 2), "label": "TV Tua", "color": Color(0.24, 0.28, 0.34)},
				{"id": "hall_clock", "pos": Vector2i(10, 2), "label": "Jam 02:14", "color": Color(0.66, 0.54, 0.36)},
				{"id": "hall_photos", "pos": Vector2i(12, 7), "label": "Foto Lama", "color": Color(0.76, 0.70, 0.58)},
				{"id": "hall_front_door", "pos": Vector2i(8, 10), "label": "Pintu Keluar", "color": Color(0.35, 0.25, 0.2)},
				{"id": "hall_wardrobe", "pos": Vector2i(1, 1), "label": "Sembunyi", "hide": true, "color": Color(0.34, 0.22, 0.15)},
				{"id": "hall_wardrobe_e", "pos": Vector2i(16, 1), "label": "Sembunyi", "hide": true, "color": Color(0.34, 0.22, 0.15)},
				{"id": "hall_note", "pos": Vector2i(8, 7), "label": "Denah", "color": Color(0.95, 0.85, 0.55)},
			],
			"candles": [Vector2i(6, 1), Vector2i(10, 1)],
			"ambient": Color(0.33, 0.28, 0.42),
			"patrol_y": 5.0,
			"rain": false,
		},
		"RECEPTION": {
			"rows": [
				"__##W#####W###",
				"__#..........#",
				"###..........#",
				"#..ccc.......#",
				"#..ccc.......#",
				"#..ccc..cccc.D",
				"#..ccc.......#",
				"#.....##...###",
				"#..........#__",
				"############__"
			],
			"doors": {
				Vector2i(13, 5): {"to": "HALL", "spawn": Vector2(2.0, 5.5)},
			},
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
				"_##W##W###W##_",
				"#............#",
				"#...cccccc...#",
				"##..cccccc...#",
				"##..cccccc..##",
				"#...cccccc..##",
				"#...cccccc...#",
				"#............#",
				"_###..c...###_",
				"___###D####___"
			],
			"doors": {
				Vector2i(6, 9): {"to": "HALL", "spawn": Vector2(4.5, 1.7)},
			},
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
				"###W######W#__",
				"#s.........##_",
				"#s..........#_",
				"#...##......##",
				"#............#",
				"D............D",
				"#............#",
				"#......##....#",
				"###.......####",
				"__#########___"
			],
			"doors": {
				Vector2i(0, 5): {"to": "HALL", "spawn": Vector2(15.5, 5.5)},
				Vector2i(13, 5): {"to": "GARDEN", "spawn": Vector2(2.0, 5.5)},
			},
			"props": [
				{"id": "sto_fusebox", "pos": Vector2i(3, 1), "label": "Kotak Sekring", "color": Color(0.36, 0.48, 0.42)},
				{"id": "sto_archive", "pos": Vector2i(8, 1), "label": "Arsip 2023", "color": Color(0.45, 0.42, 0.46)},
				{"id": "sto_clipping", "pos": Vector2i(10, 2), "label": "Koran 2016", "color": Color(0.86, 0.80, 0.62)},
				{"id": "sto_crates", "pos": Vector2i(4, 7), "label": "Peti Tua", "color": Color(0.48, 0.32, 0.18)},
			],
			"candles": [Vector2i(1, 1)],
			"ambient": Color(0.30, 0.34, 0.42),
			"rain": false,
		},
		"LIBRARY": {
			"rows": [
				"_#####D#####__",
				"#............#",
				"#..cccccccc..#",
				"#..cccccccc..#",
				"#..cccccccc..#",
				"##.cccccccc.##",
				"#..cccccccc..#",
				"#............#",
				"_###......###_",
				"___##W##W##___"
			],
			"doors": {
				Vector2i(6, 0): {"to": "HALL", "spawn": Vector2(12.5, 9.0)},
			},
			"props": [
				{"id": "lib_books", "pos": Vector2i(2, 1), "label": "Rak Buku", "color": Color(0.42, 0.25, 0.18)},
				{"id": "lib_piano", "pos": Vector2i(2, 4), "label": "Piano Tua", "color": Color(0.18, 0.16, 0.20)},
				{"id": "lib_note", "pos": Vector2i(9, 4), "label": "Catatan Riset", "color": Color(0.95, 0.85, 0.55)},
			],
			"candles": [Vector2i(11, 7)],
			"ambient": Color(0.33, 0.34, 0.48),
			"rain": false,
		},
		"CHAPEL": {
			"rows": [
				"__##W##W##__",
				"_##..cc..##_",
				"#...cccc...#",
				"#..cccccc..#",
				"#..cccccc..#",
				"#..cccccc..#",
				"_##cccccc##_",
				"_#..cccc..#_",
				"__#..cc..#__",
				"___##D###___"
			],
			"doors": {
				Vector2i(5, 9): {"to": "HALL", "spawn": Vector2(12.5, 1.7)},
			},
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
				"__#############_",
				"_#ssss....sssss#",
				"#sssss....sssss#",
				"#sssss........##",
				"#....####......#",
				"D....####......#",
				"#sssss........##",
				"#..###...sssss#_",
				"_#ssss....ssss#_",
				"__############__"
			],
			"doors": {
				Vector2i(0, 5): {"to": "STORAGE", "spawn": Vector2(11.5, 5.5)},
			},
			"props": [
				{"id": "gar_well", "pos": Vector2i(6, 3), "label": "Sumur Tua", "color": Color(0.32, 0.38, 0.46)},
				{"id": "gar_memorial", "pos": Vector2i(11, 2), "label": "Batu Peringatan", "color": Color(0.58, 0.60, 0.66)},
				{"id": "gar_bench", "pos": Vector2i(9, 5), "label": "Bangku Kayu", "color": Color(0.46, 0.32, 0.22)},
				{"id": "gar_note", "pos": Vector2i(8, 6), "label": "Jimat Melati", "color": Color(0.95, 0.96, 0.90)},
			],
			"candles": [Vector2i(10, 5)],
			"ambient": Color(0.24, 0.32, 0.48),
			"rain": true,
		},
		"ROOM_13": {
			"rows": [
				"__###WW###__",
				"_##.cccc.##_",
				"#...cccc...#",
				"#...cccc...#",
				"_#..cccc..#_",
				"_#..cccc..#_",
				"#...cccc...#",
				"_#..cccc..#_",
				"__#..cc..#__",
				"___##D###___"
			],
			"doors": {
				Vector2i(5, 9): {"to": "HALL", "spawn": Vector2(8.5, 1.7), "locked_flag": "R13_PHONE_DONE"},
			},
			"props": [
				{"id": "r13_phone", "pos": Vector2i(7, 5), "label": "Ponsel Tua", "color": Color(0.26, 0.46, 0.56)},
				{"id": "r13_bed", "pos": Vector2i(2, 6), "label": "Ranjang Tua", "color": Color(0.56, 0.28, 0.32)},
				{"id": "r13_mirror", "pos": Vector2i(2, 3), "label": "Cermin Retak", "color": Color(0.65, 0.78, 0.88)},
				{"id": "r13_tape", "pos": Vector2i(9, 3), "label": "Pita Kaset", "color": Color(0.36, 0.32, 0.36)},
			],
			"candles": [Vector2i(3, 1), Vector2i(8, 1)],
			"ambient": Color(0.38, 0.26, 0.32),
			"rain": false,
		},
	}


func get_prologue_slides() -> Array:
	return [
		{
			"time": "PROLOG • 14 OKTOBER 2023 • 02:14",
			"title": "Malam Kebakaran",
			"speaker": "Narator",
			"text": "Penginapan Melati, Kamar 13. Api menyebar di lorong dan asap hitam memenuhi ruangan. Alarm kebakaran meraung di tengah malam ulang tahun Raka.",
			"portrait": "",
		},
		{
			"time": "DETIK TERAKHIR • 02:14",
			"title": "Jendela yang Terbuka",
			"speaker": "Sari",
			"text": "\"Raka! Ayo, pegang tangan Kakak! Jangan pikirin tas itu—tinggalin semuanya!\"",
			"portrait": "SARI",
		},
		{
			"time": "KEPUTUSAN TERAKHIR",
			"title": "Pengorbanan",
			"speaker": "Narator",
			"text": "Benda berat jatuh menghalangi pintu. Dalam detik terakhir, Raka mendorong Sari keluar jendela agar kakaknya selamat... sementara dirinya tertinggal di dalam kamar.",
			"portrait": "RAKA",
		},
		{
			"time": "TERIAKAN TERAKHIR",
			"title": "RAKA!",
			"speaker": "Sari",
			"text": "\"RAKA!!\" — Cahaya api menelan seluruh layar. Segalanya berubah menjadi gelap.",
			"portrait": "SARI",
		},
		{
			"time": "TIGA TAHUN KEMUDIAN • 02:14",
			"title": "Terbangun Lagi",
			"speaker": "Narator",
			"text": "Tik... tik... tik... Di atas ranjang Kamar 13, Raka membuka mata kembali tanpa mengingat bagaimana ia pulang.",
			"portrait": "SHADOW",
		},
	]


func get_dialogue(target_id: String) -> Array:
	match target_id:
		# ================= BAB 1: KAMAR 13 =================
		"r13_bed":
			return [
				{"speaker": "Raka", "portrait": "RAKA", "text": "Ranjang tua berbau lembap dan abu tipis... Lampu di atas kepalaku berkedip tak beraturan."},
				{"speaker": "Raka", "portrait": "RAKA", "text": "Ponsel tua di meja itu menyala. Sebaiknya kuperiksa sekarang."},
			]
		"r13_phone":
			if not has_flag("R13_PHONE_DONE"):
				return [
					{"speaker": "Narator", "portrait": "", "chapter": "BAB 1 — Penginapan yang Tidak Pernah Tutup", "text": "Layar ponsel tua menampilkan satu rekaman: PESAN SUARA — SARI."},
					{"speaker": "Sari (rekaman)", "portrait": "SARI", "text": "\"Raka... kalau kamu mendengar pesan ini, berarti kamu sudah kembali. Dengarkan aku baik-baik.\""},
					{"speaker": "Sari (rekaman)", "portrait": "SARI", "text": "\"Jangan percaya siapa pun yang memanggil namamu dari balik cermin.\""},
					{"speaker": "Narator", "portrait": "", "text": "Rekaman terputus. Tiba-tiba... Tok... tok... tok! Ketukan terdengar dari balik pintu Kamar 13."},
					{"speaker": "Suara Perempuan", "portrait": "SHADOW", "text": "\"Raka? Buka pintunya. Kakak kedinginan.\""},
					{"speaker": "Sari (ponsel)", "portrait": "SARI", "text": "Ponsel yang mati menyala lagi sesaat: \"Jangan buka.\""},
					{"speaker": "Narator", "portrait": "", "text": "Krrrreeeek... Suara kuku menggores pintu. \"Kamu selalu meninggalkan Kakak, Raka.\""},
					{"speaker": "Narator", "portrait": "", "text": "Lampu padam lalu menyala kembali. Pintu Kamar 13 sedikit terbuka—jejak kaki basah mengarah ke lorong.", "flag": "R13_PHONE_DONE"},
				]
			return [
				{"speaker": "Raka", "portrait": "RAKA", "text": "Layar ponselnya gelap total. Aku harus keluar ke lorong dan mencari tahu siapa yang mengirim pesan itu."},
			]

		# ================= BAB 1: LORONG & RESEPSIONIS =================
		"hall_tv":
			return [
				{"speaker": "Suara Televisi", "portrait": "", "text": "Layar penuh semut... \"...korban... Kamar Tiga Belas...\""},
				{"speaker": "Narator", "portrait": "SHADOW", "text": "Sesaat muncul perempuan membelakangi kamera. Saat menoleh, wajahnya gelap seperti kaca retak. Klik—TV mati!", "flag": "HALL_TV_SEEN"},
				{"speaker": "Suara Laki-laki", "portrait": "DARMO", "text": "\"Hei! Kamu yang di sana!\" — Terdengar suara batuk dari arah Resepsionis (Kamar 01, kiri)."},
			]
		"hall_clock":
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Jarum jam dinding lorong berhenti tepat di pukul 02:14. Kaca jamnya retak seperti bekas panas."}]
		"hall_photos":
			if not has_flag("HALL_PHOTO_SEEN"):
				return [
					{"speaker": "Narator", "portrait": "", "chapter": "BAB 2 — Catatan yang Disembunyikan", "text": "Di sepanjang dinding tergantung foto keluarga tamu lama. Di belakang setiap foto berdiri sosok berpakaian hitam."},
					{"speaker": "Narator", "portrait": "SHADOW", "text": "Raka mendekatkan wajahnya. Sosok dalam foto itu perlahan mengangkat kepala! Klik—foto kembali normal.", "flag": "HALL_PHOTO_SEEN"},
					{"speaker": "Raka", "portrait": "RAKA", "text": "Aku mulai kehilangan akal... Aku harus segera bicara dengan Naya di Perpustakaan (Kamar 04)."},
				]
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Sosok hitam itu masih ada di latar setiap foto lama... tapi kini hanya diam."}]
		"hall_note":
			return [
				{"speaker": "Denah", "portrait": "", "text": "Kiri: Resepsionis (01) • Atas Kiri: Kamar Sari (02) • Kanan: Ruang Arsip (03) & Taman Melati • Bawah Kanan: Perpustakaan (04) • Atas Kanan: Paviliun Doa (05)."},
			]
		"hall_door_13":
			if not has_flag("ROOM13_UNLOCKED"):
				return [
					{"speaker": "Raka", "portrait": "RAKA", "text": "Pintu Kamar 13 membanting terkunci dari luar! Gemboknya butuh 3 angka dari Buku Tamu (01), Cermin (02), dan Arsip (03).", "open_padlock": true},
				]
			return []
		"hall_front_door":
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Pintu keluar dirantai erat dari luar. Aku tak bisa pulang sebelum rahasia Kamar 13 dan 02:14 tuntas."}]

		# ================= NPC: PAK DARMO (RECEPTION) =================
		"npc_darmo":
			if has_flag("RATNA_CONFESSED"):
				return [
					{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Akhirnya Ibu Ratna berani menyebut nama Arman lagi... sejak 2016 aku juga cuma diam, padahal aku tahu kamar itu nggak seharusnya dibuka lagi.\""},
					{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Kalau kamu sudah bawa semuanya dan tetap mau masuk Kamar 13... lihat dulu lantainya. Pastikan siapa pun di dalam sana punya bayangan.\""},
				]
			if has_flag("MEDICAL_READ"):
				return [
					{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Sudah baca, ya... Aku nggak sanggup jelasin sisanya. Cari Ibu Ratna di belakang sana, cuma dia yang pegang cerita 2016.\""},
				]
			if not has_flag("MET_DARMO"):
				return [
					{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Astaga... kamu? Harusnya kamu nggak ada di sini.\"", "flag": "MET_DARMO"},
					{"speaker": "Raka", "portrait": "RAKA", "text": "Bapak kenal saya? Penginapan ini memang sudah lama tutup?"},
					{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Sudah lama nggak menerima tamu. Jangan buka buku tamu itu lama-lama.\""},
					{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Kalau nanti ada orang yang wajahnya mirip seseorang yang kamu kenal... lihat ke lantai. Pastikan dia punya bayangan.\""},
					{"speaker": "Narator", "portrait": "", "text": "Tok... tok... tok! Ketukan pelan terdengar dari dalam meja resepsionis."},
					{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "(Berbisik) \"Dia sudah dengar kita bicara. Kalau mau tahu soal malam itu, temui Naya. Dia masih ngubek catatan lama di perpustakaan.\""},
				]
			return [
				{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Jangan kelamaan di meja ini. Cari Naya di perpustakaan, biar kamu nggak nebak-nebak sendirian.\""},
			]
		"rec_guestbook":
			return [
				{"speaker": "Buku Tamu", "portrait": "", "text": "14 Oktober 2023 • 02:14 — Raka — Kamar 13 / Sari — Kamar 13. Di sudut halaman tergores angka merah pertama: [ 2 ].", "flag": "GUESTBOOK_READ"},
				{"speaker": "Raka", "portrait": "RAKA", "text": "Sari...? Kenapa nama kami berdua ada di halaman yang sudah menguning ini?"},
				{"speaker": "Pak Darmo", "portrait": "DARMO", "text": "\"Tutup bukunya... Jangan terlalu lama menatap nama sendiri di situ. Naya pegang berkas kebakaran itu.\""},
			]
		"rec_phone":
			if not has_flag("PHONE_ANSWERED"):
				return [
					{"speaker": "Narator", "portrait": "", "text": "KRIIIIING...! Telepon meja resepsionis berdering. Tak ada jawaban selain suara napas berat."},
					{"speaker": "Suara Perempuan", "portrait": "SARI", "text": "\"Pak Darmo... tolong kembalikan adik saya.\"", "flag": "PHONE_ANSWERED"},
					{"speaker": "Raka", "portrait": "RAKA", "text": "Itu suara Kak Sari! Kenapa ia terdengar begitu jauh?"},
				]
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Gagang telepon hanya mengeluarkan desis statis pelan."}]
		"rec_clock":
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Jam resepsionis juga membeku di angka 02:14."}]
		"rec_drawer":
			if has_item("BRASS_KEY") and not has_item("OLD_FUSE"):
				return [
					{"speaker": "Narator", "portrait": "", "text": "Kunci Kuningan membuka laci '01'! Kamu menemukan Sekring Tua dan Sobekan Catatan Sari.", "item": "OLD_FUSE"},
					{"speaker": "Sari (catatan)", "portrait": "SARI", "text": "\"Aku menarik tangannya ke jendela, tapi pintu besi roboh... Raka mendorongku keluar agar aku hidup.\"", "item": "TORN_DIARY"},
				]
			if has_item("OLD_FUSE"):
				return [{"speaker": "Narator", "portrait": "", "text": "Laci sudah kosong."}]
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Laci bertanda '01'. Kuncinya tersembunyi di lantai retak Kamar 02."}]

		# ================= BAB 2: PERPUSTAKAAN (NAYA) & ARSIP =================
		"npc_naya":
			if GameState.current_room == "LIBRARY" and not has_flag("MET_NAYA"):
				return [
					{"speaker": "Naya", "portrait": "NAYA", "chapter": "BAB 2 — Catatan yang Disembunyikan", "text": "\"Kamu akhirnya datang. Aneh... kamu sangat mirip dengan seseorang yang pernah kulihat di foto kebakaran.\""},
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Pada 14 Oktober 2023 terjadi kebakaran besar. Laporan resmi bilang hanya satu orang selamat. Yang meninggal... Raka.\""},
					{"speaker": "Raka", "portrait": "RAKA", "text": "Ini salah! Aku masih hidup!"},
					{"speaker": "Suara Naya (?)", "portrait": "SHADOW", "text": "Dari balik rak terdengar tawa kecil: \"Raka, kemari. Aku menemukan sesuatu.\""},
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Jangan jawab! Aku tidak mengatakan apa-apa.\""},
					{"speaker": "Narator", "portrait": "", "text": "Rak buku bergerak sendiri dan sebuah buku jatuh terbuka: DIA TIDAK PERNAH PERGI."},
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Aku duluan mengecek lemari di Ruang Arsip (Kamar 03)! Susul aku ke sana sekarang.\"", "flag": "MET_NAYA"},
				]
			# Di Ruang Arsip (STORAGE)
			if has_flag("RATNA_CONFESSED"):
				return [
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Berarti semuanya nyambung. Nama Arman hilang dari arsip 2016, lalu tujuh tahun kemudian kebakaran itu berhenti di angka yang sama: 02:14. Aku tunggu di luar kalau kamu masuk ke sana.\""},
				]
			if has_flag("MEDICAL_READ"):
				return [
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Kamu dengar suara tadi? Dia pakai suara Sari. Jangan percaya—temui Ibu Ratna di taman belakang sebelum malam makin aneh.\""},
				]
			if not has_flag("ARCHIVE_VISITED"):
				return [
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Untung kamu nggak ikut suara tadi. Tempat ini hobi memakai suara orang yang paling kita percaya.\"", "flag": "ARCHIVE_VISITED"},
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Kliping 2016-nya ketemu di dekat peti sana, tapi laporan 2023 masih terkunci listrik. Kayaknya kita harus cari cara nyalain kotak sekringnya dulu.\""},
				]
			return [
				{"speaker": "Naya", "portrait": "NAYA", "text": "\"Kalau listrik ruang ini hidup lagi, kunci magnetik lemari arsip pasti lepas. Cek catatanmu kalau butuh petunjuk lokasi.\""},
			]
		"sto_clipping":
			return [
				{"speaker": "Kliping 2016", "portrait": "", "text": "Halaman buku tamu yang robek — Nama: Arman, Kamar 13. Ditemukan meninggal sambil memegang cermin retak. Catatan pinggir: \"pukul 02:14, bayangan di kaca terlambat bergerak.\"", "flag": "ARMAN_ARCHIVE_FOUND"},
				{"speaker": "Naya", "portrait": "NAYA", "text": "\"Ini alasan aku datang. Nama Arman sengaja dipotong dari arsip publik. Ada sesuatu yang lebih tua di balik cermin itu daripada kebakaran 2023.\""},
			]
		"sto_fusebox":
			if has_flag("FUSE_FIXED"):
				return [{"speaker": "Narator", "portrait": "", "text": "Sekring stabil. Lampu indikator hijau menyala hangat."}]
			if has_item("OLD_FUSE"):
				return [
					{"speaker": "Narator", "portrait": "", "text": "Sekring Tua terpasang! Listrik Penginapan Melati kembali menyala!", "flag": "FUSE_FIXED"},
					{"speaker": "Raka", "portrait": "RAKA", "text": "Kunci magnetik Lemari Arsip terbuka! Saatnya membaca kebenaran 2023."},
				]
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Sekring utama hangus. Ambil Sekring Tua di laci Resepsionis Kamar 01."}]
		"sto_archive":
			if not has_flag("FUSE_FIXED"):
				return [{"speaker": "Raka", "portrait": "RAKA", "text": "Lemari Arsip terkunci listrik. Pasang Sekring Tua di kotak sekring dulu."}]
			if not has_item("MEDICAL_FILE"):
				return [
					{"speaker": "Laporan 2023", "portrait": "", "text": "15 OKT 2023 — Sari: SELAMAT. Raka: MENINGGAL di Kamar 13. Saksi: Ibu Ratna. Angka tinta merah: [ 4 ].", "item": "MEDICAL_FILE", "flag": "MEDICAL_READ"},
					{"speaker": "Raka", "portrait": "RAKA", "text": "Kalau aku sudah meninggal... kenapa aku masih di sini?"},
					{"speaker": "Narator", "portrait": "", "text": "BRAK! Pintu lemari membanting dan lampu padam sesaat. Langkah kaki lambat berjalan di antara lemari."},
					{"speaker": "Suara Sari (?)", "portrait": "SHADOW", "text": "Tepat di belakang Raka: \"Adik... kamu sudah menemukan jawabannya?\""},
					{"speaker": "Naya", "portrait": "NAYA", "text": "(Memegang lengan Raka) \"Jangan menoleh! Itu bukan kakakmu.\""},
					{"speaker": "Narator", "portrait": "SHADOW", "text": "Lampu menyala! Sosok bertopeng putih retak berdiri di ujung ruangan, menunjuk Raka, lalu lenyap."},
					{"speaker": "Naya", "portrait": "NAYA", "text": "\"Dia tahu kita mencari tahu... Cepat temui Ibu Ratna di Taman Melati lewat pintu belakang ruangan ini!\""},
				]
			return [{"speaker": "Laporan 2023", "portrait": "", "text": "Angka ketiga: [ 4 ]. Saksi: Ibu Ratna (Taman Melati)."}]
		"sto_crates":
			return [{"speaker": "Catatan", "portrait": "", "text": "Pintu kanan menuju Taman Melati tempat Ibu Ratna terakhir terlihat."}]
		"lib_books":
			return [{"speaker": "Catatan", "portrait": "", "text": "Kumpulan berita kebakaran lama dan peta Kamar 01–05. Satu halaman ditandai: 'Pukul 02:14'."}]
		"lib_piano":
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Nada lembut piano tua ini mengingatkan lagu tidur yang dulu sering dinyanyikan Kak Sari."}]
		"lib_note":
			return [{"speaker": "Catatan Riset", "portrait": "", "text": "3 angka gembok Kamar 13: Buku Tamu (01) • Cermin Retak (02) • Laporan Arsip (03)."}]

		# ================= BAB 3 & 4: TAMAN MELATI & PAVILIUN DOA (IBU RATNA) =================
		"npc_ratna":
			if GameState.current_room == "GARDEN" and not has_flag("MET_RATNA_GARDEN"):
				return [
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "chapter": "BAB 3 — Orang yang Masih Mengingat", "text": "\"Kamu masih berdiri di sini juga... Sulit memang menerima sesuatu yang terjadi terlalu cepat.\""},
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "\"Sejak 2016 aku mengira ini cuma amarah orang mati. Ternyata ada sesuatu yang lebih buruk—sesuatu yang belajar meniru suara orang yang kita rindukan.\""},
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "\"Kalau kamu mau membuka pintu itu tanpa ikut tertipu, jangan datang dengan tangan kosong. Bawa benda yang memang nyata.\""},
					{"speaker": "Catatan", "portrait": "", "text": "Ranting melati bergetar meski tak ada angin. Terdengar suara serak yang jauh: \"Jangan percaya... kaca itu bukan aku... 2016...\""},
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "(Wajah menegang) \"...Bukan suaranya. Aku tunggu di Paviliun Doa. Hati-hati kalau ada yang memanggil namamu dari dekat cermin.\"", "flag": "MET_RATNA_GARDEN"},
				]
			# Di Paviliun Doa (CHAPEL) — Bab 4 Pengakuan!
			if not has_flag("RATNA_CONFESSED"):
				return [
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "chapter": "BAB 4 — Benda-Benda yang Tertinggal", "text": "\"Dulu aku menutupi kematian tamu tahun 2016 itu... namanya Arman. Aku takut nama baik Penginapan Melati hancur.\""},
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "\"Dia ditemukan di Kamar 13 sambil memeluk cermin retak. Awalnya aku pikir arwahnya yang mengganggu tempat ini... sampai aku sadar dia justru menulis peringatan.\""},
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "\"Yang memakai suaramu dan kakakmu bukan Arman. Cermin itu cuma celahnya—sejak 2016 sampai api berhenti pukul 02:14.\""},
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "\"Genggam bukti yang nggak bisa diubahnya. Dan kalau nanti kamu melihat sosok yang dikenal... periksa bayangannya di lantai.\"", "flag": "RATNA_CONFESSED"},
				]
			if has_all_four_evidence():
				return [
					{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "\"Keempat benda itu sudah bersamamu. Jangan dengarkan janji manis dari balik kaca... dan kalau kamu menemukan peringatan Arman, jangan lupakan namanya.\""},
				]
			return [
				{"speaker": "Ibu Ratna", "portrait": "RATNA", "text": "\"Masih ada benda yang tertinggal. Sosok di balik cermin itu paling kuat saat kita cuma mengandalkan rindu.\""},
			]
		"gar_bench":
			if has_flag("MET_RATNA_GARDEN"):
				return [{"speaker": "Narator", "portrait": "", "text": "Di bangku kayu kosong tempat Ibu Ratna duduk tadi, hanya tertinggal sekuntum bunga melati yang menghitam."}]
			return [{"speaker": "Narator", "portrait": "", "text": "Bangku kayu tua dikelilingi melati liar yang basah oleh hujan."}]
		"gar_well":
			return [
				{"speaker": "Bisikan", "portrait": "SHADOW", "text": "Pantulan air sumur tidak memantulkan langit. Sesaat terlihat wajah asing menempel di balik air—lalu muncul goresan samar di bibir batu: \"A. 2016 — JANGAN JAWAB CERMIN.\"", "flag": "WELL_CHECKED"},
				{"speaker": "Catatan", "portrait": "", "text": "Terselip label kunci berkarat di sela lumut sumur: ARMAN — 13. Dia bukan memburu tamu baru... dia berusaha memperingatkan.", "flag": "ARMAN_WARNING_FOUND"},
			]
		"gar_memorial":
			return [
				{"speaker": "Sari", "portrait": "SARI", "text": "\"Maaf Kakak selalu datang malam hari, Dek. Kakak sudah baik-baik saja. Kamu boleh beristirahat.\""},
			]
		"gar_note":
			if not has_item("JASMINE_CHARM"):
				return [
					{"speaker": "Narator", "portrait": "", "text": "Kamu menemukan Jimat Melati yang masih hangat di tengah hujan dingin.", "item": "JASMINE_CHARM"},
					{"speaker": "Catatan", "portrait": "", "text": "Aroma melati itu terasa seperti rumah. Suara samar di angin berhenti meniru Kak Sari: \"Bukan kami yang memanggilmu pulang ke kaca itu.\""},
				]
			return [{"speaker": "Narator", "portrait": "", "text": "Kelopak melati putih basah oleh hujan dingin."}]
		"cha_altar":
			return [{"speaker": "Narator", "portrait": "", "text": "Rangkaian melati segar dan lilin doa menyala tenang—harumnya menenangkan pikiran Raka."}]
		"cha_plaque":
			return [{"speaker": "Prasasti", "portrait": "", "text": "\"Untuk Raka (19), yang memilih mendorong kakaknya keluar dari api, 14 Oktober 2023. Dan untuk Arman (2016), tamu yang namanya sempat dihapus.\""}]

		# ================= BAB 4: KAMAR SARI (02) =================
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
					{"speaker": "Narator", "portrait": "", "text": "Foto ulang tahun Raka & Sari. Di belakang bahu Sari tampak sosok bertopeng—anehnya ia tidak memiliki bayangan di karpet!", "item": "FAMILY_PHOTO"},
				]
			return [{"speaker": "Raka", "portrait": "RAKA", "text": "Foto bukti ini kusimpan erat. Pesan Pak Darmo benar soal bayangan."}]
		"sari_mirror":
			if has_flag("FUSE_FIXED") and not has_item("RED_RIBBON"):
				return [
					{"speaker": "Catatan", "portrait": "", "text": "Catatan perawatan tua terselip di balik bingkai kaca: \"Retak sejak 2016, jangan hadapkan ke lorong — A.\" Di belakangnya tergantung pita milik Sari."},
					{"speaker": "Raka", "portrait": "RAKA", "text": "Pita Merah milik Kak Sari! Di sudut kaca terukir angka kedua: [ 9 ]. Kode lengkap gembok: 2 - 9 - 4!", "item": "RED_RIBBON", "flag": "MIRROR_CHECKED"},
				]
			return [{"speaker": "Catatan", "portrait": "", "text": "Di debu cermin terukir angka kedua: [ 9 ]. Nyalakan listrik di Kamar 03 dulu untuk melihat benda di balik bingkai.", "flag": "MIRROR_CHECKED"}]
		"sari_bed":
			return [
				{"speaker": "Raka", "portrait": "RAKA", "text": "Kelopak melati segar tertata rapi di atas bantal. Aku ingat tawa Kak Sari saat kami menyiapkan kue ulang tahunku ke-19 malam itu."},
			]

		# ================= BAB 5: FINALE DI KAMAR 13 =================
		"r13_mirror":
			return [{"speaker": "Narator", "portrait": "", "text": "Cermin oval retak itu memantulkan kamar yang terasa selangkah terlambat. Di sudut kaca tampak bayangan seorang pria asing menunjuk ke lantai—ke arah yang tak punya bayangan."}]
		"r13_tape":
			return [
				{"speaker": "Sari", "portrait": "SARI", "text": "\"Raka, terima kasih sudah menyelamatkan hidup Kakak malam itu. Jangan salahkan dirimu lagi—Kakak rela kamu beristirahat.\""},
			]
		"r13_sari":
			var has_all := has_all_four_evidence()
			var has_arman := has_flag("ARMAN_ARCHIVE_FOUND") and has_flag("ARMAN_WARNING_FOUND")
			var lines: Array = [
				{"speaker": "Sari", "portrait": "SARI", "chapter": "BAB 5 — Cermin Retak & Pengorbanan", "text": "\"Raka... akhirnya kamu mengingat malam itu. Tiga tahun aku datang cuma supaya kamu tahu aku selamat.\""},
				{"speaker": "Raka", "portrait": "RAKA", "text": "Kak... lihat ke lantai. Bayangan Kakak masih ada di situ."},
				{"speaker": "Suara Sari (?)", "portrait": "SHADOW", "text": "Krek. Dari celah cermin merayap sosok bertopeng tanpa bayangan. \"Jangan pergi, Raka. Tinggal di sini saja bersamaku.\""},
				{"speaker": "Catatan", "portrait": "", "text": "Di kaca yang bergetar muncul pantulan asing yang tidak ikut berteriak—sosok pria 2016 itu menunjuk pada benda nyata di genggaman Raka."},
			]
			if has_all:
				lines.append({"speaker": "Raka", "portrait": "RAKA", "text": "Pita Merah, Foto Ulang Tahun, Laporan 2023, dan Jimat Melati semuanya nyata. Suara itu tidak bisa memalsukan satu pun dari mereka."})
			var choices: Array = [
				{"label": "Ikuti suara dari cermin (Loop Ending)", "ending": "LOOP"},
				{"label": "Berpamitan pada Kak Sari (Good Ending)", "ending": "LET_GO"},
				{"label": "Hancurkan tipuan cermin 2016–2023 (True Ending)", "ending": "TRUE_TRUTH", "enabled": has_all},
			]
			if has_all and has_arman:
				choices.append({"label": "Panggil nama Arman & lepaskan Tamu Terakhir (Secret Ending)", "ending": "SECRET", "enabled": true})
			lines.append({
				"speaker": "Raka",
				"portrait": "RAKA",
				"text": "Jarum jam mulai bergetar meninggalkan 02:14. Apa yang harus kulakukan?",
				"choices": choices,
			})
			return lines
	return []
