extends CharacterBody2D
## Pemain (Raka) dengan sprite anime chibi transparan, animasi jalan, dan lentera PointLight2D.

@export var move_speed: float = 210.0

var sprite: Sprite2D
var shadow_disc: Polygon2D
var lantern: PointLight2D
var walk_phase: float = 0.0
var facing: Vector2 = Vector2.DOWN
var movement_locked: bool = false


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

	sprite = Sprite2D.new()
	sprite.texture = load("res://assets/sprites/sprite_raka.png")
	sprite.scale = Vector2(0.32, 0.32)
	sprite.position = Vector2(0, -34)
	add_child(sprite)

	lantern = PointLight2D.new()
	lantern.texture = _make_radial_texture(256)
	lantern.color = Color(1.0, 0.80, 0.48)
	lantern.energy = 1.45
	lantern.texture_scale = 1.9
	lantern.position = Vector2(0, -24)
	lantern.shadow_enabled = true
	add_child(lantern)

	var cam := Camera2D.new()
	cam.position_smoothing_enabled = true
	cam.position_smoothing_speed = 7.0
	cam.zoom = Vector2(1.05, 1.05)
	add_child(cam)


func _physics_process(delta: float) -> void:
	if GameState.is_hiding:
		visible = false
		velocity = Vector2.ZERO
		return
	visible = true

	if movement_locked:
		velocity = Vector2.ZERO
		sprite.position.y = lerpf(sprite.position.y, -34.0, delta * 12.0)
		sprite.rotation = lerpf(sprite.rotation, 0.0, delta * 12.0)
		lantern.enabled = GameState.lantern_on
		lantern.shadow_enabled = GameState.graphics_quality == "HIGH"
		lantern.energy = 1.15 if GameState.graphics_quality == "LOW" else 1.45
		return

	var key_vec := Input.get_vector("move_left", "move_right", "move_up", "move_down")
	var dir := key_vec
	if GameState.virtual_move.length_squared() > 0.04:
		dir = GameState.virtual_move.normalized()

	velocity = dir * move_speed
	move_and_slide()

	if dir.length_squared() > 0.04:
		facing = dir
		walk_phase += delta * 11.0
		if absf(dir.x) > 0.15:
			sprite.flip_h = dir.x > 0.0
		sprite.position.y = -34.0 - absf(sin(walk_phase)) * 5.0
		sprite.rotation = sin(walk_phase) * 0.07
	else:
		sprite.position.y = lerpf(sprite.position.y, -34.0, delta * 12.0)
		sprite.rotation = lerpf(sprite.rotation, 0.0, delta * 12.0)

	lantern.enabled = GameState.lantern_on
	lantern.shadow_enabled = GameState.graphics_quality == "HIGH"
	lantern.energy = 1.15 if GameState.graphics_quality == "LOW" else 1.45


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
