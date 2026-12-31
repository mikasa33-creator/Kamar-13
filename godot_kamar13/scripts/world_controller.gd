extends Node2D
## Controller dunia utama Kamar 13 (8 ruangan, NPC sprite anime, pencahayaan PointLight2D, UI dialog & gembok).

const TS: int = 64

var world_root: Node2D
var canvas_mod: CanvasModulate
var player: CharacterBody2D
var shadow_entity: Node2D
var shadow_dir: float = 1.0
var shadow_cooldown: float = 0.0
var shadow_state: String = "PATROL"
var shadow_home: Vector2 = Vector2.ZERO
var shadow_last_known: Vector2 = Vector2.ZERO
var shadow_search_timer: float = 0.0
var shadow_slices: Array = []
var npc_rigs: Array = []
var world_time: float = 0.0
var interactables: Array = []

# Textures
var tex_wood: Texture2D
var tex_carpet: Texture2D
var tex_wall: Texture2D
var tex_stone: Texture2D

# UI
var hud_layer: CanvasLayer
var room_label: Label
var objective_label: Label
var action_btn: Button
var lantern_btn: Button
var dialogue_box: PanelContainer
var dlg_speaker: Label
var dlg_text: Label
var dlg_portrait: TextureRect
var dlg_choices: VBoxContainer
var dlg_next_btn: Button
var modal_panel: PanelContainer
var modal_title: Label
var modal_body: Label
var padlock_panel: PanelContainer
var padlock_input: Label
var padlock_code_buf: String = ""

var dialogue_queue: Array = []
var dialogue_idx: int = 0
var nearby_target: Dictionary = {}
var door_cooldown: float = 0.0
var rain_nodes: Array = []
var chapter_banner: Label
var chapter_timer: float = 0.0
var pending_room_refresh: bool = false


func _ready() -> void:
	tex_wood = load("res://assets/textures/img_tex_wood.jpg")
	tex_carpet = load("res://assets/textures/img_tex_carpet.jpg")
	tex_wall = load("res://assets/textures/img_tex_wall.jpg")
	tex_stone = load("res://assets/textures/img_tex_stone.jpg")

	canvas_mod = CanvasModulate.new()
	add_child(canvas_mod)

	world_root = Node2D.new()
	add_child(world_root)

	var p_script: Script = load("res://scripts/player.gd")
	player = CharacterBody2D.new()
	player.set_script(p_script)
	add_child(player)

	_build_hud()
	get_viewport().size_changed.connect(_apply_responsive_layout)
	_apply_responsive_layout()
	_load_room(GameState.current_room, GameState.spawn_tile)
	GameState.state_changed.connect(_refresh_hud)

	if not GameState.has_flag("INTRO_DONE"):
		GameState.set_flag("INTRO_DONE")
		_start_dialogue([
			{"speaker": "Narator", "portrait": "", "chapter": "BAB 1 — Penginapan yang Tidak Pernah Tutup", "text": "Tik... tik... tik... Terdengar napas pelan dan berat. Raka terbangun di ranjang tua Kamar 13 saat lampu berkedip."},
			{"speaker": "Raka", "portrait": "RAKA", "text": "\"Di mana... ini?\" Di meja ada ponsel tua yang menyala. Sebaiknya kuperiksa ponsel itu dulu."},
		])


func _process(delta: float) -> void:
	if door_cooldown > 0.0:
		door_cooldown -= delta
	if shadow_cooldown > 0.0:
		shadow_cooldown -= delta
	if chapter_timer > 0.0:
		chapter_timer -= delta
		if chapter_timer <= 0.0 and chapter_banner != null:
			chapter_banner.visible = false

	world_time += delta
	player.movement_locked = dialogue_box.visible or padlock_panel.visible or modal_panel.visible
	_update_npc_rigs()
	_update_shadow_entity(delta)
	_update_nearby_interactable()
	_update_rain(delta)

	if Input.is_action_just_pressed("interact") and not dialogue_box.visible and not padlock_panel.visible and not modal_panel.visible:
		_on_action_pressed()
	if Input.is_action_just_pressed("toggle_lantern"):
		_on_toggle_lantern()


func _load_room(room_id: String, spawn: Vector2) -> void:
	GameState.current_room = room_id
	GameState.spawn_tile = spawn
	GameState.is_hiding = false
	door_cooldown = 0.45
	interactables.clear()
	rain_nodes.clear()
	shadow_slices.clear()
	npc_rigs.clear()
	shadow_entity = null
	shadow_state = "PATROL"
	shadow_search_timer = 0.0

	for c in world_root.get_children():
		c.queue_free()

	var room: Dictionary = GameState.ROOMS[room_id]
	var rows: Array = room["rows"]
	var h: int = rows.size()
	var w: int = str(rows[0]).length()

	var amb: Color = room["ambient"]
	if GameState.has_flag("FUSE_FIXED") and not bool(room["rain"]):
		amb = amb.lightened(0.24)
	canvas_mod.color = amb

	for y in range(h):
		var row_str := str(rows[y])
		for x in range(w):
			var ch := row_str[x]
			if ch == "_":
				continue
			var pos := Vector2((x + 0.5) * TS, (y + 0.5) * TS)
			if ch == "#" or ch == "W":
				_spawn_wall(pos, ch == "W")
			elif ch == "D" or ch == "L":
				_spawn_floor(pos, tex_wood)
				_spawn_door_marker(pos, x, y, room["doors"], ch == "L")
			elif ch == "c":
				_spawn_floor(pos, tex_carpet)
			elif ch == "s":
				_spawn_floor(pos, tex_stone)
			else:
				_spawn_floor(pos, tex_wood)

	for c_pos in room["candles"]:
		var vp: Vector2i = c_pos
		_spawn_candle(Vector2((vp.x + 0.5) * TS, (vp.y + 0.5) * TS))

	for prop in room["props"]:
		var pd: Dictionary = prop
		var p_tile: Vector2i = pd["pos"]
		var wp := Vector2((p_tile.x + 0.5) * TS, (p_tile.y + 0.5) * TS)
		_spawn_prop(wp, pd)
		interactables.append({"id": pd["id"], "pos": wp, "label": pd["label"], "hide": bool(pd.get("hide", false))})

	for npc in GameState.get_active_npcs(room_id):
		var nd: Dictionary = npc
		var npos: Vector2 = nd["pos"]
		var wp := Vector2(npos.x * TS, npos.y * TS)
		_spawn_npc(wp, nd)
		interactables.append({"id": nd["id"], "pos": wp, "label": nd["label"], "hide": false})

	if room.has("patrol_y") and GameState.has_item("BRASS_KEY") and not GameState.has_flag("ROOM13_UNLOCKED"):
		var safe_x := 14.5 if spawn.x < 9.0 else 3.0
		_spawn_shadow_entity(Vector2(safe_x * TS, float(room["patrol_y"]) * TS))

	if bool(room["rain"]):
		_spawn_rain(w * TS, h * TS)

	player.global_position = Vector2(spawn.x * TS, spawn.y * TS)
	_refresh_hud()

	if room_id == "HALL" and GameState.has_flag("R13_PHONE_DONE") and not GameState.has_flag("LEFT_R13_ONCE"):
		GameState.set_flag("LEFT_R13_ONCE")
		_start_dialogue([
			{"speaker": "Narator", "portrait": "", "text": "BRAAK! Pintu Kamar 13 membanting mengunci di belakang Raka! Jam dinding lorong berhenti di 02:14."},
			{"speaker": "Narator", "portrait": "", "text": "Dari kejauhan terdengar suara televisi menyala penuh semut... Cek TV Tua di lorong dan temui Pak Darmo di kiri."},
		])


func _spawn_floor(pos: Vector2, tex: Texture2D) -> void:
	var spr := Sprite2D.new()
	spr.texture = tex
	spr.position = pos
	if tex != null:
		var sx := float(TS) / maxf(1.0, float(tex.get_width()))
		var sy := float(TS) / maxf(1.0, float(tex.get_height()))
		spr.scale = Vector2(sx, sy)
	world_root.add_child(spr)


func _spawn_wall(pos: Vector2, is_window: bool) -> void:
	var spr := Sprite2D.new()
	spr.texture = tex_wall
	spr.position = pos
	if tex_wall != null:
		spr.scale = Vector2(float(TS) / maxf(1.0, float(tex_wall.get_width())), float(TS) / maxf(1.0, float(tex_wall.get_height())))
	spr.modulate = Color(0.75, 0.84, 1.0) if is_window else Color(0.88, 0.82, 0.86)
	world_root.add_child(spr)

	# Bevel atas tipis agar dinding terlihat berdimensi
	var cap := ColorRect.new()
	cap.size = Vector2(TS, 7)
	cap.position = pos + Vector2(-TS * 0.5, -TS * 0.5)
	cap.color = Color(0.62, 0.72, 0.86, 0.36) if is_window else Color(0.32, 0.25, 0.28, 0.55)
	world_root.add_child(cap)

	var body := StaticBody2D.new()
	body.collision_layer = 1
	body.position = pos
	var col := CollisionShape2D.new()
	var rect := RectangleShape2D.new()
	rect.size = Vector2(TS, TS)
	col.shape = rect
	body.add_child(col)
	world_root.add_child(body)

	var occ := LightOccluder2D.new()
	var poly := OccluderPolygon2D.new()
	var h := TS * 0.5
	poly.polygon = PackedVector2Array([Vector2(-h, -h), Vector2(h, -h), Vector2(h, h), Vector2(-h, h)])
	occ.occluder = poly
	occ.position = pos
	world_root.add_child(occ)


func _spawn_door_marker(pos: Vector2, x: int, y: int, doors: Dictionary, _is_locked_tile: bool) -> void:
	var rect := ColorRect.new()
	rect.size = Vector2(TS - 12, TS - 12)
	rect.position = pos - rect.size * 0.5
	var key := Vector2i(x, y)
	if not doors.has(key):
		rect.color = Color(0.32, 0.20, 0.16, 0.9)
		world_root.add_child(rect)
		return

	var d: Dictionary = doors[key]
	var unlocked: bool = not d.has("locked_flag") or GameState.has_flag(str(d["locked_flag"]))
	rect.color = Color(0.82, 0.62, 0.30, 0.72) if unlocked else Color(0.58, 0.16, 0.16, 0.85)
	world_root.add_child(rect)

	var area := Area2D.new()
	area.position = pos
	area.collision_layer = 8
	area.collision_mask = 2
	var col := CollisionShape2D.new()
	var shape := RectangleShape2D.new()
	shape.size = Vector2(TS * 0.72, TS * 0.72)
	col.shape = shape
	area.add_child(col)
	area.body_entered.connect(func(body: Node) -> void:
		if body != player or door_cooldown > 0.0:
			return
		if d.has("locked_flag") and not GameState.has_flag(str(d["locked_flag"])):
			var lock_id := str(d["locked_flag"])
			if lock_id == "R13_PHONE_DONE":
				_start_dialogue([{"speaker": "Raka", "portrait": "RAKA", "text": "Ponsel tua di meja itu terus menyala. Sebaiknya kudengarkan pesan suara Kak Sari dulu."}])
			else:
				_start_dialogue(GameState.get_dialogue("hall_door_13"))
			return
		_load_room(str(d["to"]), d["spawn"])
	)
	world_root.add_child(area)


func _spawn_candle(pos: Vector2) -> void:
	var flame := Polygon2D.new()
	flame.polygon = PackedVector2Array([Vector2(-6, 6), Vector2(0, -10), Vector2(6, 6)])
	flame.color = Color(1.0, 0.76, 0.32)
	flame.position = pos
	world_root.add_child(flame)

	var light := PointLight2D.new()
	light.texture = _make_radial_texture(160)
	light.color = Color(1.0, 0.70, 0.32)
	light.energy = 1.15
	light.texture_scale = 1.75
	light.position = pos
	world_root.add_child(light)


func _spawn_prop(pos: Vector2, data: Dictionary) -> void:
	var pid := str(data.get("id", ""))
	if pid == "gar_well":
		# Sumur batu bulat
		var well := Polygon2D.new()
		var wpts := PackedVector2Array()
		for i in range(16):
			var a := float(i) / 16.0 * TAU
			wpts.append(Vector2(cos(a) * 24.0, sin(a) * 20.0))
		well.polygon = wpts
		well.color = Color(0.36, 0.40, 0.46)
		well.position = pos
		world_root.add_child(well)
		var water := Polygon2D.new()
		var in_pts := PackedVector2Array()
		for i in range(14):
			var a := float(i) / 14.0 * TAU
			in_pts.append(Vector2(cos(a) * 16.0, sin(a) * 13.0))
		water.polygon = in_pts
		water.color = Color(0.14, 0.24, 0.36)
		water.position = pos
		world_root.add_child(water)
	else:
		var box_sz := Vector2(46, 38)
		if pid.ends_with("mirror"):
			box_sz = Vector2(30, 52)
		elif pid.ends_with("bed") or pid.ends_with("altar") or pid.ends_with("piano"):
			box_sz = Vector2(56, 38)
		elif pid.ends_with("phone") or pid.ends_with("note") or pid.ends_with("clipping") or pid.ends_with("tape"):
			box_sz = Vector2(32, 26)
		elif pid.ends_with("clock"):
			box_sz = Vector2(28, 44)
		var box := ColorRect.new()
		box.size = box_sz
		box.position = pos - box_sz * 0.5
		box.color = data["color"]
		world_root.add_child(box)

		var border := ReferenceRect.new()
		border.size = box_sz
		border.position = pos - box_sz * 0.5
		border.editor_only = false
		border.border_color = Color(0.95, 0.88, 0.70, 0.65)
		border.border_width = 2.0
		world_root.add_child(border)

	var lbl := Label.new()
	lbl.text = str(data["label"])
	lbl.position = pos + Vector2(-46, -44)
	lbl.custom_minimum_size = Vector2(92, 0)
	lbl.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	lbl.add_theme_font_size_override("font_size", 11)
	lbl.add_theme_color_override("font_color", Color(0.96, 0.90, 0.78))
	world_root.add_child(lbl)


func _spawn_npc(pos: Vector2, data: Dictionary) -> void:
	var sh := Polygon2D.new()
	var pts := PackedVector2Array()
	for i in range(14):
		var a := float(i) / 14.0 * TAU
		pts.append(Vector2(cos(a) * 19.0, sin(a) * 7.0))
	sh.polygon = pts
	sh.color = Color(0, 0, 0, 0.44)
	sh.position = pos + Vector2(0, 12)
	world_root.add_child(sh)

	var rig := Node2D.new()
	rig.position = pos + Vector2(0, 10)
	world_root.add_child(rig)
	var tex: Texture2D = load(str(data["sprite"]))
	var scale_val := 0.32
	if tex != null:
		var th := float(tex.get_height())
		var spr := Sprite2D.new()
		spr.texture = tex
		spr.scale = Vector2(scale_val, scale_val)
		spr.position = Vector2(0.0, -(th * 0.5) * scale_val)
		rig.add_child(spr)

		npc_rigs.append({
			"rig": rig,
			"spr": spr,
			"base_y": rig.position.y,
			"phase": float(npc_rigs.size()) * 1.4,
			"floating": str(data.get("id", "")) == "r13_sari",
		})

	var lbl := Label.new()
	lbl.text = str(data["label"])
	lbl.position = pos + Vector2(-50, -76)
	lbl.custom_minimum_size = Vector2(100, 0)
	lbl.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	lbl.add_theme_font_size_override("font_size", 12)
	lbl.add_theme_color_override("font_color", Color(1.0, 0.90, 0.65))
	world_root.add_child(lbl)


func _update_npc_rigs() -> void:
	for nr in npc_rigs:
		var rig: Node2D = nr["rig"]
		var ph: float = float(nr["phase"])
		var t := world_time + ph
		var breath := sin(t * 2.1)
		rig.scale = Vector2(1.0 - breath * 0.012, 1.0 + breath * 0.022)
		if bool(nr["floating"]):
			rig.position.y = float(nr["base_y"]) + sin(t * 2.3) * 4.0
			rig.rotation = sin(t * 1.7) * 0.035
		else:
			rig.rotation = sin(t * 1.15) * 0.018


func _spawn_shadow_entity(pos: Vector2) -> void:
	shadow_entity = Node2D.new()
	shadow_entity.position = pos
	shadow_home = pos
	shadow_last_known = pos
	shadow_dir = 1.0
	shadow_state = "PATROL"
	shadow_search_timer = 0.0
	shadow_slices.clear()

	var aura := PointLight2D.new()
	aura.texture = _make_radial_texture(140)
	aura.color = Color(0.95, 0.16, 0.22)
	aura.energy = 1.0
	aura.texture_scale = 1.25
	shadow_entity.add_child(aura)

	# 5 irisan kain/selubung bergerak bergelombang agar hantu hidup (tanpa bayangan lantai!)
	var tex: Texture2D = load("res://assets/sprites/sprite_shadow.png")
	if tex != null:
		var tw := float(tex.get_width())
		var th := float(tex.get_height())
		var bands := 5
		var bh := th / float(bands)
		var sc := 0.36
		for i in range(bands):
			var sl := Sprite2D.new()
			sl.texture = tex
			sl.region_enabled = true
			var y0 := floorf(float(i) * bh)
			var y1 := minf(th, floorf(float(i + 1) * bh) + 2.0)
			sl.region_rect = Rect2(0.0, y0, tw, maxf(1.0, y1 - y0))
			sl.scale = Vector2(sc, sc)
			var base_y := -(th - (y0 + (y1 - y0) * 0.5)) * sc + 12.0
			sl.position = Vector2(0.0, base_y)
			shadow_entity.add_child(sl)
			shadow_slices.append({"spr": sl, "base_y": base_y, "idx": i})

	# Cahaya pucat samar di bahu kiri sebagai petunjuk adanya kehadiran kedua (twist 2 entitas)
	var twin_wisp := PointLight2D.new()
	twin_wisp.texture = _make_radial_texture(64)
	twin_wisp.color = Color(0.62, 0.90, 1.0)
	twin_wisp.energy = 0.42
	twin_wisp.texture_scale = 0.55
	twin_wisp.position = Vector2(-24, -52)
	shadow_entity.add_child(twin_wisp)

	world_root.add_child(shadow_entity)


func _spawn_rain(world_w: int, world_h: int) -> void:
	var count := 14 if GameState.graphics_quality == "LOW" else (28 if GameState.graphics_quality == "MEDIUM" else 42)
	for i in range(count):
		var drop := ColorRect.new()
		drop.size = Vector2(2, 16)
		drop.color = Color(0.72, 0.85, 1.0, 0.45)
		drop.position = Vector2(randf_range(0, world_w), randf_range(0, world_h))
		world_root.add_child(drop)
		rain_nodes.append({"node": drop, "w": world_w, "h": world_h, "speed": randf_range(340, 520)})


func _update_rain(delta: float) -> void:
	for r in rain_nodes:
		var node: ColorRect = r["node"]
		node.position.y += float(r["speed"]) * delta
		node.position.x -= 48.0 * delta
		if node.position.y > float(r["h"]):
			node.position.y = 0.0
			node.position.x = randf_range(0.0, float(r["w"]))


func _update_shadow_entity(delta: float) -> void:
	if shadow_entity == null or dialogue_box.visible or padlock_panel.visible or modal_panel.visible:
		return

	var distance_to_player := shadow_entity.global_position.distance_to(player.global_position)
	var can_see_player := _shadow_can_see_player()
	var can_hear_player := not GameState.is_hiding and player.velocity.length() > 20.0 and distance_to_player < 145.0

	# Entitas beralih dari patroli ke pengejaran saat melihat atau mendengar Raka.
	if not GameState.is_hiding and (can_see_player or can_hear_player):
		shadow_state = "CHASE"
		shadow_last_known = player.global_position
		shadow_search_timer = 4.0
	elif shadow_state == "CHASE":
		# Jika Raka menghilang, entitas memeriksa lokasi terakhir yang diketahui.
		shadow_state = "INVESTIGATE"
		shadow_search_timer = 5.0

	match shadow_state:
		"CHASE":
			if not GameState.is_hiding:
				shadow_last_known = player.global_position
			_shadow_move_towards(player.global_position, 165.0, delta)
			if distance_to_player < 42.0 and shadow_cooldown <= 0.0:
				_shadow_catch_player()
				return
		"INVESTIGATE":
			_shadow_move_towards(shadow_last_known, 112.0, delta)
			if shadow_entity.global_position.distance_to(shadow_last_known) < 22.0:
				shadow_state = "SEARCH"
				shadow_search_timer = 3.0
			elif shadow_search_timer <= 0.0:
				shadow_state = "PATROL"
			shadow_search_timer -= delta
		"SEARCH":
			shadow_search_timer -= delta
			# Tempat persembunyian tetap berisiko jika Raka bersembunyi terlalu dekat.
			if GameState.is_hiding and shadow_entity.global_position.distance_to(player.global_position) < 54.0 and shadow_cooldown <= 0.0:
				_shadow_catch_player()
				return
			if shadow_search_timer <= 0.0:
				shadow_state = "PATROL"
		"PATROL":
			var patrol_speed := 95.0
			var target_x := 15.5 * TS if shadow_dir > 0.0 else 2.0 * TS
			var target := Vector2(target_x, shadow_home.y)
			_shadow_move_towards(target, patrol_speed, delta)
			if absf(shadow_entity.global_position.x - target_x) < 8.0:
				shadow_dir *= -1.0

	# Animasi gelombang kain/selubung hantu (lebih cepat & glitch saat mengejar)
	var chasing := shadow_state == "CHASE"
	for sl_info in shadow_slices:
		var spr: Sprite2D = sl_info["spr"]
		var idx: int = int(sl_info["idx"])
		var t_norm := float(idx) / 4.0
		var amp := (2.0 + t_norm * 7.5) * (1.5 if chasing else 1.0)
		var wave_x := sin(world_time * (2.6 + t_norm * 0.9) - float(idx) * 0.85) * amp
		if chasing and idx % 2 == 1:
			wave_x += sin(world_time * 19.0 + float(idx) * 3.1) * 4.0
		spr.position.x = wave_x
		spr.position.y = float(sl_info["base_y"]) + sin(world_time * 1.6) * 4.5

	# Kontak langsung tetap berbahaya, termasuk bila Raka bersembunyi di tempat yang terlalu dekat.
	if GameState.is_hiding and shadow_entity.global_position.distance_to(player.global_position) < 48.0 and shadow_cooldown <= 0.0:
		_shadow_catch_player()


func _shadow_can_see_player() -> bool:
	if GameState.is_hiding:
		return false
	var distance := shadow_entity.global_position.distance_to(player.global_position)
	var sight_range := 310.0 if GameState.lantern_on else 190.0
	if distance > sight_range:
		return false

	var space_state := get_world_2d().direct_space_state
	var query := PhysicsRayQueryParameters2D.create(shadow_entity.global_position, player.global_position, 1)
	var hit := space_state.intersect_ray(query)
	return hit.is_empty()


func _shadow_move_towards(target: Vector2, speed: float, delta: float) -> void:
	var offset := target - shadow_entity.global_position
	if offset.length() > 1.0:
		shadow_entity.global_position += offset.normalized() * speed * delta


func _shadow_catch_player() -> void:
	shadow_cooldown = 2.5
	_load_room("HALL", Vector2(2.0, 8.2))
	_start_dialogue([
		{"speaker": "Bisikan", "portrait": "SHADOW", "text": "\"Suaramu tidak akan terdengar di sini...\" Raka tersentak kembali ke koridor. Entitas itu masih berkeliaran. Matikan lentera, jaga jarak, atau cari tempat bersembunyi."},
	])


func _update_nearby_interactable() -> void:
	var best: Dictionary = {}
	var best_d := 78.0
	for item in interactables:
		var d: float = player.global_position.distance_to(item["pos"])
		if d < best_d:
			best_d = d
			best = item
	nearby_target = best
	if nearby_target.is_empty():
		action_btn.text = "PERIKSA"
		action_btn.disabled = true
	else:
		action_btn.disabled = false
		action_btn.text = "KELUAR" if GameState.is_hiding else str(nearby_target["label"]).to_upper()


func _on_action_pressed() -> void:
	if GameState.is_hiding:
		GameState.is_hiding = false
		return
	if nearby_target.is_empty():
		return
	if bool(nearby_target.get("hide", false)):
		GameState.is_hiding = true
		return
	var lines := GameState.get_dialogue(str(nearby_target["id"]))
	if not lines.is_empty():
		_start_dialogue(lines)


func _on_toggle_lantern() -> void:
	GameState.lantern_on = not GameState.lantern_on
	_refresh_hud()


func _start_dialogue(lines: Array) -> void:
	dialogue_queue = lines
	dialogue_idx = 0
	GameState.virtual_move = Vector2.ZERO
	_render_dialogue()
	dialogue_box.visible = true


func _render_dialogue() -> void:
	for c in dlg_choices.get_children():
		c.queue_free()

	var line: Dictionary = dialogue_queue[dialogue_idx]
	if line.has("chapter") and chapter_banner != null:
		chapter_banner.text = str(line["chapter"])
		chapter_banner.visible = true
		chapter_timer = 3.6
	if line.has("flag"):
		var f_name := str(line["flag"])
		GameState.set_flag(f_name)
		if f_name == "MET_NAYA" or f_name == "MET_RATNA_GARDEN":
			pending_room_refresh = true
	if line.has("item"):
		GameState.add_item(str(line["item"]))

	dlg_speaker.text = str(line.get("speaker", "Narator"))
	dlg_text.text = str(line.get("text", ""))

	var pk := str(line.get("portrait", ""))
	if pk != "" and GameState.PORTRAITS.has(pk):
		dlg_portrait.texture = load(GameState.PORTRAITS[pk])
		dlg_portrait.visible = true
	else:
		dlg_portrait.visible = false

	if line.has("choices"):
		dlg_next_btn.visible = false
		for ch in line["choices"]:
			var cd: Dictionary = ch
			var btn := Button.new()
			btn.text = str(cd["label"])
			btn.disabled = not bool(cd.get("enabled", true))
			btn.custom_minimum_size = Vector2(0, 48)
			btn.pressed.connect(func() -> void: _show_ending(str(cd["ending"])))
			dlg_choices.add_child(btn)
	else:
		dlg_next_btn.visible = true


func _on_dialogue_next() -> void:
	var line: Dictionary = dialogue_queue[dialogue_idx]
	if bool(line.get("open_padlock", false)):
		dialogue_box.visible = false
		_open_padlock()
		return
	dialogue_idx += 1
	if dialogue_idx >= dialogue_queue.size():
		dialogue_box.visible = false
		if pending_room_refresh:
			pending_room_refresh = false
			var cur_tile := player.global_position / float(TS)
			_load_room(GameState.current_room, cur_tile)
	else:
		_render_dialogue()


func _open_padlock() -> void:
	padlock_code_buf = ""
	padlock_input.text = "_ _ _"
	padlock_panel.visible = true


func _padlock_press(digit: String) -> void:
	if padlock_code_buf.length() < 3:
		padlock_code_buf += digit
	var shown := ""
	for i in range(3):
		shown += (padlock_code_buf[i] if i < padlock_code_buf.length() else "_") + " "
	padlock_input.text = shown.strip_edges()
	if padlock_code_buf.length() == 3:
		if padlock_code_buf == GameState.PADLOCK_CODE:
			padlock_panel.visible = false
			GameState.set_flag("ROOM13_UNLOCKED")
			var cur_tile := player.global_position / float(TS)
			_load_room("HALL", cur_tile)
			_start_dialogue([{"speaker": "Narator", "portrait": "", "text": "KLIK! Gembok besi 2-9-4 terbuka! Pintu Kamar 13 kini dapat dimasuki."}])
		else:
			padlock_code_buf = ""
			padlock_input.text = "SALAH!"


func _show_ending(ending_id: String) -> void:
	dialogue_box.visible = false
	GameState.unlock_ending(ending_id)
	var title := "ENDING: LINGKARAN"
	var body := "Raka memilih mengikuti suara tanpa bayangan dari balik cermin. Senyum tiruan itu retak, dan jam dinding kembali mundur ke pukul 02:14."
	if ending_id == "LET_GO":
		title = "ENDING: MELEPAS (GOOD)"
		body = "Raka menggenggam tangan Kak Sari untuk terakhir kalinya dan berpamitan dengan tulus. Fajar pucat akhirnya menyingsing di Penginapan Melati."
	elif ending_id == "TRUE_TRUTH":
		title = "ENDING: KEBENARAN SEJATI (TRUE)"
		body = "Dengan Pita Merah, Foto Ulang Tahun, Laporan 2023, dan Jimat Melati, cermin retak 2016–2023 akhirnya kehilangan suaranya.\n\nPeringatan Arman sejak 2016 tidak lagi terkubur, sementara Pak Darmo, Naya, dan Ibu Ratna terbebas dari malam yang sama. Di dunia nyata, Kak Sari terbangun dengan tenang.\n\nJam dinding pun kembali bergerak: 02:15."
	elif ending_id == "SECRET":
		title = "ENDING: TAMU TERAKHIR (SECRET)"
		body = "Di antara pecahan cermin, kau memanggil nama tamu yang selama ini disembunyikan arsip: Arman.\n\nSejak 2016 ia meninggalkan jejak di sumur dan kliping tua agar tak ada lagi yang tertipu oleh kaca itu. Kini bagian terakhir ingatannya terlepas bersama harum melati pagi.\n\nJam dinding bergeser tenang ke 02:15. Tidak ada lagi ketukan dari balik cermin."
	_open_modal(title, body, true)


func _open_modal(title_txt: String, body_txt: String, return_title: bool = false) -> void:
	modal_title.text = title_txt
	modal_body.text = body_txt
	modal_panel.set_meta("return_title", return_title)
	modal_panel.visible = true


func _open_map() -> void:
	var obj_room := GameState.get_objective_room()
	var lines := "Posisi sekarang: %s\nTujuan: %s\n\n" % [
		str(GameState.ROOM_NAMES[GameState.current_room]),
		str(GameState.ROOM_NAMES[obj_room]),
	]
	for rid in ["HALL", "RECEPTION", "SARI_ROOM", "STORAGE", "LIBRARY", "CHAPEL", "GARDEN", "ROOM_13"]:
		var mark := "[★] " if rid == obj_room else ("[●] " if rid == GameState.current_room else "[ ] ")
		lines += mark + str(GameState.ROOM_NAMES[rid]) + "\n"
	_open_modal("PETA PENGINAPAN", lines)


func _open_journal() -> void:
	var entries := GameState.get_journal_entries()
	var text := ""
	for e in entries:
		text += "• %s\n  %s\n\n" % [str(e["title"]), str(e["body"])]
	text += "Tas (%d): " % GameState.items.size()
	var item_labels: Array = []
	for k in GameState.items.keys():
		item_labels.append(str(GameState.ITEM_NAMES.get(k, k)))
	text += (", ".join(item_labels) if not item_labels.is_empty() else "Kosong")
	_open_modal("JURNAL & TAS", text)


func _refresh_hud() -> void:
	room_label.text = str(GameState.ROOM_NAMES[GameState.current_room])
	objective_label.text = "Tujuan: " + GameState.get_objective()
	lantern_btn.text = "LENTERA: ON" if GameState.lantern_on else "LENTERA: OFF"


func _build_hud() -> void:
	hud_layer = CanvasLayer.new()
	add_child(hud_layer)

	# Top bar
	var top := VBoxContainer.new()
	top.set_anchors_preset(Control.PRESET_TOP_WIDE)
	top.offset_left = 16
	top.offset_right = -16
	top.offset_top = 16
	hud_layer.add_child(top)

	var header := HBoxContainer.new()
	header.add_theme_constant_override("separation", 8)
	top.add_child(header)

	room_label = Label.new()
	room_label.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	room_label.add_theme_font_size_override("font_size", 22)
	header.add_child(room_label)

	var map_btn := Button.new()
	map_btn.text = "PETA"
	map_btn.custom_minimum_size = Vector2(76, 48)
	map_btn.pressed.connect(_open_map)
	header.add_child(map_btn)

	var jrnl_btn := Button.new()
	jrnl_btn.text = "JURNAL"
	jrnl_btn.custom_minimum_size = Vector2(88, 48)
	jrnl_btn.pressed.connect(_open_journal)
	header.add_child(jrnl_btn)

	var gfx_btn := Button.new()
	gfx_btn.text = "GRAFIK"
	gfx_btn.custom_minimum_size = Vector2(86, 48)
	gfx_btn.pressed.connect(func() -> void:
		var next_q := "MEDIUM" if GameState.graphics_quality == "HIGH" else ("LOW" if GameState.graphics_quality == "MEDIUM" else "HIGH")
		GameState.set_graphics_quality(next_q)
		_open_modal("KUALITAS GRAFIK", "Diubah ke: %s" % next_q)
	)
	header.add_child(gfx_btn)

	var ori_btn := Button.new()
	ori_btn.text = "LAYAR"
	ori_btn.custom_minimum_size = Vector2(80, 48)
	ori_btn.pressed.connect(func() -> void:
		var next_m := "LANDSCAPE" if GameState.orientation_mode == "PORTRAIT" else ("AUTO" if GameState.orientation_mode == "LANDSCAPE" else "PORTRAIT")
		GameState.set_orientation_mode(next_m)
		_open_modal("ORIENTASI LAYAR", "Diubah ke: %s" % next_m)
	)
	header.add_child(ori_btn)

	objective_label = Label.new()
	objective_label.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	objective_label.add_theme_font_size_override("font_size", 15)
	objective_label.add_theme_color_override("font_color", Color(0.98, 0.84, 0.56))
	top.add_child(objective_label)

	chapter_banner = Label.new()
	chapter_banner.visible = false
	chapter_banner.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	chapter_banner.add_theme_font_size_override("font_size", 20)
	chapter_banner.add_theme_color_override("font_color", Color(1.0, 0.86, 0.52))
	top.add_child(chapter_banner)

	# Bottom touch controls
	var dpad := GridContainer.new()
	dpad.columns = 3
	dpad.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	dpad.offset_left = 20
	dpad.offset_bottom = -20
	dpad.offset_top = -200
	dpad.offset_right = 200
	hud_layer.add_child(dpad)

	_add_dpad_cell(dpad, "", Vector2.ZERO)
	_add_dpad_cell(dpad, "▲", Vector2.UP)
	_add_dpad_cell(dpad, "", Vector2.ZERO)
	_add_dpad_cell(dpad, "◄", Vector2.LEFT)
	_add_dpad_cell(dpad, "", Vector2.ZERO)
	_add_dpad_cell(dpad, "►", Vector2.RIGHT)
	_add_dpad_cell(dpad, "", Vector2.ZERO)
	_add_dpad_cell(dpad, "▼", Vector2.DOWN)
	_add_dpad_cell(dpad, "", Vector2.ZERO)

	var right_btns := VBoxContainer.new()
	right_btns.set_anchors_preset(Control.PRESET_BOTTOM_RIGHT)
	right_btns.offset_right = -20
	right_btns.offset_bottom = -28
	right_btns.offset_left = -210
	right_btns.offset_top = -170
	right_btns.add_theme_constant_override("separation", 10)
	hud_layer.add_child(right_btns)

	lantern_btn = Button.new()
	lantern_btn.custom_minimum_size = Vector2(180, 52)
	lantern_btn.pressed.connect(_on_toggle_lantern)
	right_btns.add_child(lantern_btn)

	action_btn = Button.new()
	action_btn.text = "PERIKSA"
	action_btn.custom_minimum_size = Vector2(180, 64)
	action_btn.add_theme_font_size_override("font_size", 18)
	action_btn.pressed.connect(_on_action_pressed)
	right_btns.add_child(action_btn)

	# Dialogue box
	dialogue_box = PanelContainer.new()
	dialogue_box.visible = false
	dialogue_box.set_anchors_preset(Control.PRESET_BOTTOM_WIDE)
	dialogue_box.offset_left = 18
	dialogue_box.offset_right = -18
	dialogue_box.offset_bottom = -220
	dialogue_box.offset_top = -480
	hud_layer.add_child(dialogue_box)

	var dm := MarginContainer.new()
	dm.add_theme_constant_override("margin_left", 16)
	dm.add_theme_constant_override("margin_right", 16)
	dm.add_theme_constant_override("margin_top", 16)
	dm.add_theme_constant_override("margin_bottom", 16)
	dialogue_box.add_child(dm)

	var dh := HBoxContainer.new()
	dh.add_theme_constant_override("separation", 14)
	dm.add_child(dh)

	dlg_portrait = TextureRect.new()
	dlg_portrait.custom_minimum_size = Vector2(116, 116)
	dlg_portrait.expand_mode = TextureRect.EXPAND_IGNORE_SIZE
	dlg_portrait.stretch_mode = TextureRect.STRETCH_KEEP_ASPECT_COVERED
	dh.add_child(dlg_portrait)

	var dv := VBoxContainer.new()
	dv.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	dv.add_theme_constant_override("separation", 8)
	dh.add_child(dv)

	dlg_speaker = Label.new()
	dlg_speaker.add_theme_font_size_override("font_size", 20)
	dlg_speaker.add_theme_color_override("font_color", Color(1.0, 0.80, 0.45))
	dv.add_child(dlg_speaker)

	var dialogue_scroll := ScrollContainer.new()
	dialogue_scroll.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	dialogue_scroll.size_flags_vertical = Control.SIZE_EXPAND_FILL
	dialogue_scroll.horizontal_scroll_mode = ScrollContainer.SCROLL_MODE_DISABLED
	dv.add_child(dialogue_scroll)

	dlg_text = Label.new()
	dlg_text.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	dlg_text.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	dlg_text.add_theme_font_size_override("font_size", 18)
	dialogue_scroll.add_child(dlg_text)

	dlg_choices = VBoxContainer.new()
	dv.add_child(dlg_choices)

	dlg_next_btn = Button.new()
	dlg_next_btn.text = "Lanjut ▸"
	dlg_next_btn.custom_minimum_size = Vector2(120, 44)
	dlg_next_btn.pressed.connect(_on_dialogue_next)
	dv.add_child(dlg_next_btn)

	# Modal panel (Map / Journal / Ending)
	modal_panel = PanelContainer.new()
	modal_panel.visible = false
	modal_panel.set_anchors_preset(Control.PRESET_CENTER)
	modal_panel.offset_left = -300
	modal_panel.offset_right = 300
	modal_panel.offset_top = -320
	modal_panel.offset_bottom = 320
	hud_layer.add_child(modal_panel)

	var mm := MarginContainer.new()
	mm.add_theme_constant_override("margin_left", 22)
	mm.add_theme_constant_override("margin_right", 22)
	mm.add_theme_constant_override("margin_top", 22)
	mm.add_theme_constant_override("margin_bottom", 22)
	modal_panel.add_child(mm)

	var mv := VBoxContainer.new()
	mv.add_theme_constant_override("separation", 12)
	mm.add_child(mv)

	modal_title = Label.new()
	modal_title.add_theme_font_size_override("font_size", 26)
	mv.add_child(modal_title)

	var scroll := ScrollContainer.new()
	scroll.size_flags_vertical = Control.SIZE_EXPAND_FILL
	mv.add_child(scroll)

	modal_body = Label.new()
	modal_body.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	modal_body.custom_minimum_size = Vector2(0, 0)
	modal_body.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	modal_body.add_theme_font_size_override("font_size", 18)
	scroll.add_child(modal_body)

	var close_btn := Button.new()
	close_btn.text = "Tutup"
	close_btn.custom_minimum_size = Vector2(0, 52)
	close_btn.pressed.connect(func() -> void:
		modal_panel.visible = false
		if bool(modal_panel.get_meta("return_title", false)):
			get_tree().change_scene_to_file("res://scenes/title.tscn")
	)
	mv.add_child(close_btn)

	# Padlock panel
	padlock_panel = PanelContainer.new()
	padlock_panel.visible = false
	padlock_panel.set_anchors_preset(Control.PRESET_CENTER)
	padlock_panel.offset_left = -200
	padlock_panel.offset_right = 200
	padlock_panel.offset_top = -240
	padlock_panel.offset_bottom = 240
	hud_layer.add_child(padlock_panel)

	var pm := MarginContainer.new()
	pm.add_theme_constant_override("margin_left", 20)
	pm.add_theme_constant_override("margin_right", 20)
	pm.add_theme_constant_override("margin_top", 20)
	pm.add_theme_constant_override("margin_bottom", 20)
	padlock_panel.add_child(pm)

	var pv := VBoxContainer.new()
	pv.add_theme_constant_override("separation", 12)
	pm.add_child(pv)

	var pt := Label.new()
	pt.text = "GEMBOK KAMAR 13"
	pt.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	pt.add_theme_font_size_override("font_size", 22)
	pv.add_child(pt)

	padlock_input = Label.new()
	padlock_input.text = "_ _ _"
	padlock_input.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	padlock_input.add_theme_font_size_override("font_size", 36)
	pv.add_child(padlock_input)

	var grid := GridContainer.new()
	grid.columns = 3
	pv.add_child(grid)
	for d in ["1", "2", "3", "4", "5", "6", "7", "8", "9", "C", "0", "X"]:
		var b := Button.new()
		b.text = d
		b.custom_minimum_size = Vector2(105, 58)
		b.add_theme_font_size_override("font_size", 22)
		var dv_code: String = str(d)
		b.pressed.connect(func() -> void:
			if dv_code == "X":
				padlock_panel.visible = false
			elif dv_code == "C":
				padlock_code_buf = ""
				padlock_input.text = "_ _ _"
			else:
				_padlock_press(dv_code)
		)
		grid.add_child(b)


func _add_dpad_cell(grid: GridContainer, label_txt: String, dir: Vector2) -> void:
	if label_txt == "":
		var spacer := Control.new()
		spacer.custom_minimum_size = Vector2(56, 56)
		grid.add_child(spacer)
		return
	var btn := Button.new()
	btn.text = label_txt
	btn.custom_minimum_size = Vector2(56, 56)
	btn.add_theme_font_size_override("font_size", 22)
	btn.button_down.connect(func() -> void: GameState.virtual_move = dir)
	btn.button_up.connect(func() -> void:
		if GameState.virtual_move == dir:
			GameState.virtual_move = Vector2.ZERO
	)
	grid.add_child(btn)


func _make_radial_texture(size: int) -> ImageTexture:
	var img := Image.create(size, size, false, Image.FORMAT_RGBA8)
	var center := Vector2(size * 0.5, size * 0.5)
	var max_r := size * 0.5
	for y in range(size):
		for x in range(size):
			var d := Vector2(x, y).distance_to(center) / max_r
			var a := clampf(pow(1.0 - clampf(d, 0.0, 1.0), 1.9), 0.0, 1.0)
			img.set_pixel(x, y, Color(1.0, 1.0, 1.0, a))
	return ImageTexture.create_from_image(img)


# Adapt UI panels to the actual viewport instead of assuming portrait dimensions.
func _apply_responsive_layout() -> void:
	if hud_layer == null:
		return
	var viewport_size := get_viewport_rect().size
	if viewport_size.x <= 0.0 or viewport_size.y <= 0.0:
		return
	var landscape := viewport_size.x > viewport_size.y
	var margin_x := clampf(viewport_size.x * 0.035, 12.0, 28.0)

	if dialogue_box != null:
		dialogue_box.anchor_left = 0.0
		dialogue_box.anchor_right = 1.0
		dialogue_box.anchor_top = 1.0
		dialogue_box.anchor_bottom = 1.0
		dialogue_box.offset_left = margin_x
		dialogue_box.offset_right = -margin_x
		if landscape:
			dialogue_box.offset_top = -minf(230.0, viewport_size.y * 0.65)
			dialogue_box.offset_bottom = -10.0
			dlg_portrait.custom_minimum_size = Vector2(82.0, 82.0)
			dlg_speaker.add_theme_font_size_override("font_size", 17)
			dlg_text.add_theme_font_size_override("font_size", 16)
			dlg_next_btn.custom_minimum_size = Vector2(112.0, 40.0)
		else:
			dialogue_box.offset_top = -480.0
			dialogue_box.offset_bottom = -220.0
			dlg_portrait.custom_minimum_size = Vector2(116.0, 116.0)
			dlg_speaker.add_theme_font_size_override("font_size", 20)
			dlg_text.add_theme_font_size_override("font_size", 18)
			dlg_next_btn.custom_minimum_size = Vector2(120.0, 44.0)

	if modal_panel != null:
		var panel_w := minf(viewport_size.x - 2.0 * margin_x, 620.0)
		var panel_h := minf(viewport_size.y - 2.0 * margin_x, 640.0)
		modal_panel.anchor_left = 0.5
		modal_panel.anchor_right = 0.5
		modal_panel.anchor_top = 0.5
		modal_panel.anchor_bottom = 0.5
		modal_panel.offset_left = -panel_w * 0.5
		modal_panel.offset_right = panel_w * 0.5
		modal_panel.offset_top = -panel_h * 0.5
		modal_panel.offset_bottom = panel_h * 0.5
		modal_body.custom_minimum_size = Vector2(0.0, 0.0)

	if padlock_panel != null:
		var lock_w := minf(400.0, viewport_size.x - 2.0 * margin_x)
		var lock_h := minf(480.0, viewport_size.y - 2.0 * margin_x)
		padlock_panel.anchor_left = 0.5
		padlock_panel.anchor_right = 0.5
		padlock_panel.anchor_top = 0.5
		padlock_panel.anchor_bottom = 0.5
		padlock_panel.offset_left = -lock_w * 0.5
		padlock_panel.offset_right = lock_w * 0.5
		padlock_panel.offset_top = -lock_h * 0.5
		padlock_panel.offset_bottom = lock_h * 0.5
		for child in padlock_panel.find_children("*", "Button", true, false):
			child.custom_minimum_size = Vector2(minf(105.0, (lock_w - 48.0) / 3.0), 48.0)
