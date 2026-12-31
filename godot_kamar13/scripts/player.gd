extends CharacterBody2D
## Pemain (Raka) dengan 7 sprite frame gerak 4 arah (depan, samping, belakang), transisi langkah halus, partikel debu, dan lentera PointLight2D.

@export var move_speed: float = 210.0

var rig_root: Node2D
var char_spr: Sprite2D
var shadow_disc: Polygon2D
var lantern: PointLight2D
var lantern_orb: Polygon2D
var walk_phase: float = 0.0
var idle_time: float = 0.0
var step_puff_timer: float = 0.0
var facing: Vector2 = Vector2.UP
var dir_name: String = "UP"
var movement_locked: bool = false

var tex_idle: Texture2D
var tex_front_1: Texture2D
var tex_front_2: Texture2D
var tex_side_1: Texture2D
var tex_side_2: Texture2D
var tex_back_1: Texture2D
var tex_back_2: Texture2D

const SPR_SCALE: float = 0.32
var _spr_base_y: float = -39.0


func _ready() -> void:
	collision_layer = 2
	collision_mask = 1

	var col := CollisionShape2D.new()
	var circle := CircleShape2D.new()
	circle.radius = 16.0
	col.shape = circle
	col.position = Vector2(0, -6)
	add_child(col)

	shadow_disc = Polygon2D.new()
	var pts := PackedVector2Array()
	for i in range(16):
		var a := float(i) / 16.0 * TAU
		pts.append(Vector2(cos(a) * 19.0, sin(a) * 7.5))
	shadow_disc.polygon = pts
	shadow_disc.color = Color(0, 0, 0, 0.45)
	shadow_disc.position = Vector2(0, 2)
	add_child(shadow_disc)

	rig_root = Node2D.new()
	add_child(rig_root)

	tex_idle = load("res://assets/sprites/sprite_raka.png")
	tex_front_1 = load("res://assets/sprites/sprite_raka_front_1.png")
	tex_front_2 = load("res://assets/sprites/sprite_raka_front_2.png")
	tex_side_1 = load("res://assets/sprites/sprite_raka_side_1.png")
	tex_side_2 = load("res://assets/sprites/sprite_raka_side_2.png")
	tex_back_1 = load("res://assets/sprites/sprite_raka_back_1.png")
	tex_back_2 = load("res://assets/sprites/sprite_raka_back_2.png")

	char_spr = Sprite2D.new()
	char_spr.texture = tex_back_1 if tex_back_1 != null else tex_idle
	char_spr.scale = Vector2(SPR_SCALE, SPR_SCALE)
	if char_spr.texture != null:
		_spr_base_y = -(float(char_spr.texture.get_height()) * 0.5) * SPR_SCALE + 2.0
	char_spr.position = Vector2(0.0, _spr_base_y)
	rig_root.add_child(char_spr)

	lantern = PointLight2D.new()
	lantern.texture = _make_radial_texture(256)
	lantern.color = Color(1.0, 0.80, 0.48)
	lantern.energy = 1.45
	lantern.texture_scale = 1.9
	lantern.position = Vector2(19, -24)
	lantern.shadow_enabled = true
	add_child(lantern)

	lantern_orb = Polygon2D.new()
	var lpts := PackedVector2Array()
	for i in range(10):
		var a := float(i) / 10.0 * TAU
		lpts.append(Vector2(cos(a) * 4.2, sin(a) * 4.2))
	lantern_orb.polygon = lpts
	lantern_orb.color = Color(1.0, 0.92, 0.68, 0.92)
	lantern_orb.position = lantern.position
	add_child(lantern_orb)

	var cam := Camera2D.new()
	cam.position_smoothing_enabled = true
	cam.position_smoothing_speed = 7.0
	cam.zoom = Vector2(1.05, 1.05)
	add_child(cam)


func _physics_process(delta: float) -> void:
	idle_time += delta
	if GameState.is_hiding:
		visible = false
		velocity = Vector2.ZERO
		return
	visible = true

	var key_vec := Vector2.ZERO
	var dir := Vector2.ZERO
	if not movement_locked:
		key_vec = Input.get_vector("move_left", "move_right", "move_up", "move_down")
		dir = key_vec
		if GameState.virtual_move.length_squared() > 0.04:
			dir = GameState.virtual_move.normalized()

	velocity = dir * move_speed
	move_and_slide()

	var moving := dir.length_squared() > 0.04 and not movement_locked
	if moving:
		facing = dir
		if absf(dir.x) > absf(dir.y):
			dir_name = "RIGHT" if dir.x > 0.0 else "LEFT"
		else:
			dir_name = "DOWN" if dir.y > 0.0 else "UP"
		walk_phase += delta * 10.5
		step_puff_timer -= delta
		if step_puff_timer <= 0.0 and GameState.graphics_quality != "LOW":
			step_puff_timer = 0.24
			_spawn_step_puff(-facing.normalized() * 10.0)
	else:
		walk_phase = 0.0

	_apply_sprite_frame(moving, dir, delta)

	lantern.enabled = GameState.lantern_on
	lantern_orb.visible = GameState.lantern_on
	lantern.shadow_enabled = GameState.graphics_quality == "HIGH"
	lantern.energy = 1.15 if GameState.graphics_quality == "LOW" else 1.45

	var l_swing := sin(walk_phase) * 2.5 if moving else sin(idle_time * 2.2) * 1.1
	var target_lx := 20.0
	var target_ly := -24.0
	match dir_name:
		"LEFT":
			target_lx = -26.0
			target_ly = -27.0 if moving else -24.0
		"RIGHT":
			target_lx = 26.0
			target_ly = -27.0 if moving else -24.0
		"DOWN":
			target_lx = -19.0
			target_ly = -23.0
		"UP":
			target_lx = 19.0
			target_ly = -23.0
	target_lx += l_swing
	target_ly += sin(idle_time * 3.8) * 1.2
	lantern.position = lantern.position.lerp(Vector2(target_lx, target_ly), delta * 14.0)
	lantern_orb.position = lantern.position


func _apply_sprite_frame(moving: bool, dir: Vector2, delta: float) -> void:
	if char_spr == null:
		return
	var cycle_idx := posmod(int(walk_phase / 1.5707964), 4)
	var chosen: Texture2D = tex_idle
	var flip := false

	match dir_name:
		"DOWN":
			if not moving:
				chosen = tex_idle
			elif cycle_idx == 0:
				chosen = tex_front_1
			elif cycle_idx == 2:
				chosen = tex_front_2
			else:
				chosen = tex_idle
		"UP":
			if not moving:
				chosen = tex_back_1
			elif cycle_idx == 0 or cycle_idx == 1:
				chosen = tex_back_1
			else:
				chosen = tex_back_2
		"RIGHT":
			flip = false
			if not moving:
				chosen = tex_side_2
			elif cycle_idx == 0 or cycle_idx == 2:
				chosen = tex_side_1
			else:
				chosen = tex_side_2
		"LEFT":
			flip = true
			if not moving:
				chosen = tex_side_2
			elif cycle_idx == 0 or cycle_idx == 2:
				chosen = tex_side_1
			else:
				chosen = tex_side_2

	if chosen != null:
		char_spr.texture = chosen
	char_spr.flip_h = flip

	if moving:
		var step := absf(sin(walk_phase))
		var squash_y := 1.0 + (step - 0.45) * 0.055
		var squash_x := 1.0 - (step - 0.45) * 0.04
		rig_root.scale = rig_root.scale.lerp(Vector2(squash_x, squash_y), delta * 18.0)
		rig_root.rotation = lerpf(rig_root.rotation, clampf(dir.x * 0.04, -0.05, 0.05) + sin(walk_phase) * 0.025, delta * 14.0)
		char_spr.position.y = _spr_base_y - step * 3.5
		shadow_disc.scale = Vector2(1.0 - step * 0.14, 1.0 - step * 0.10)
	else:
		var breath := sin(idle_time * 2.15)
		rig_root.scale = rig_root.scale.lerp(Vector2(1.0 - breath * 0.01, 1.0 + breath * 0.02), delta * 10.0)
		rig_root.rotation = lerpf(rig_root.rotation, sin(idle_time * 1.15) * 0.015, delta * 10.0)
		char_spr.position.y = lerpf(char_spr.position.y, _spr_base_y, delta * 12.0)
		shadow_disc.scale = shadow_disc.scale.lerp(Vector2.ONE, delta * 10.0)


func _spawn_step_puff(offset: Vector2) -> void:
	var p := get_parent()
	if p == null:
		return
	var puff := Polygon2D.new()
	var pts := PackedVector2Array()
	for i in range(8):
		var a := float(i) / 8.0 * TAU
		pts.append(Vector2(cos(a) * 5.0, sin(a) * 3.5))
	puff.polygon = pts
	puff.color = Color(0.72, 0.88, 1.0, 0.42) if bool(GameState.ROOMS.get(GameState.current_room, {}).get("rain", false)) else Color(0.84, 0.78, 0.68, 0.34)
	puff.global_position = global_position + offset
	p.add_child(puff)
	var tw := puff.create_tween()
	tw.set_parallel(true)
	tw.tween_property(puff, "scale", Vector2(2.1, 1.8), 0.32)
	tw.tween_property(puff, "modulate:a", 0.0, 0.32)
	tw.chain().tween_callback(puff.queue_free)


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
