extends Control
## Layar Judul & Prolog untuk Kamar 13 (Godot 4.4).

var prologue_panel: PanelContainer
var prologue_title: Label
var prologue_time: Label
var prologue_text: Label
var prologue_portrait: TextureRect
var slide_idx: int = 0
var slides: Array = []


func _ready() -> void:
	set_anchors_preset(Control.PRESET_FULL_RECT)
	slides = GameState.get_prologue_slides()

	var bg := TextureRect.new()
	bg.set_anchors_preset(Control.PRESET_FULL_RECT)
	bg.expand_mode = TextureRect.EXPAND_IGNORE_SIZE
	bg.stretch_mode = TextureRect.STRETCH_KEEP_ASPECT_COVERED
	bg.texture = load("res://assets/title_bg.jpg")
	add_child(bg)

	var shade := ColorRect.new()
	shade.set_anchors_preset(Control.PRESET_FULL_RECT)
	shade.color = Color(0.05, 0.03, 0.06, 0.56)
	add_child(shade)

	var center := VBoxContainer.new()
	center.set_anchors_preset(Control.PRESET_CENTER)
	center.offset_left = -280
	center.offset_right = 280
	center.offset_top = -180
	center.offset_bottom = 260
	center.add_theme_constant_override("separation", 18)
	center.alignment = BoxContainer.ALIGNMENT_CENTER
	add_child(center)

	var sub := Label.new()
	sub.text = "PENGINAPAN MELATI • 02:14"
	sub.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	sub.add_theme_font_size_override("font_size", 18)
	sub.add_theme_color_override("font_color", Color(0.95, 0.78, 0.48))
	center.add_child(sub)

	var title := Label.new()
	title.text = "KAMAR 13"
	title.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	title.add_theme_font_size_override("font_size", 68)
	title.add_theme_color_override("font_color", Color(0.98, 0.94, 0.90))
	center.add_child(title)

	var desc := Label.new()
	desc.text = "Prolog + Bab 1–5 • 8 Ruangan • 3 Ending\nEdisi Godot 4.4 dengan Sprite Anime Baru"
	desc.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	desc.add_theme_font_size_override("font_size", 20)
	desc.add_theme_color_override("font_color", Color(0.85, 0.80, 0.86))
	center.add_child(desc)

	var spacer := Control.new()
	spacer.custom_minimum_size = Vector2(0, 28)
	center.add_child(spacer)

	var play_btn := Button.new()
	play_btn.text = "MULAI CERITA"
	play_btn.custom_minimum_size = Vector2(320, 66)
	play_btn.add_theme_font_size_override("font_size", 26)
	play_btn.pressed.connect(_on_start_pressed)
	center.add_child(play_btn)

	var end_count := Label.new()
	end_count.text = "Ending Terbuka: %d / 3" % GameState.endings_unlocked.size()
	end_count.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	end_count.add_theme_font_size_override("font_size", 18)
	end_count.add_theme_color_override("font_color", Color(0.75, 0.70, 0.78))
	center.add_child(end_count)

	_build_prologue_overlay()
	get_viewport().size_changed.connect(_apply_responsive_layout)
	_apply_responsive_layout()


func _on_start_pressed() -> void:
	GameState.reset_run()
	slide_idx = 0
	_render_slide()
	prologue_panel.visible = true


func _build_prologue_overlay() -> void:
	prologue_panel = PanelContainer.new()
	prologue_panel.visible = false
	prologue_panel.set_anchors_preset(Control.PRESET_CENTER)
	prologue_panel.offset_left = -310
	prologue_panel.offset_right = 310
	prologue_panel.offset_top = -340
	prologue_panel.offset_bottom = 340

	var margin := MarginContainer.new()
	margin.add_theme_constant_override("margin_left", 24)
	margin.add_theme_constant_override("margin_right", 24)
	margin.add_theme_constant_override("margin_top", 24)
	margin.add_theme_constant_override("margin_bottom", 24)
	prologue_panel.add_child(margin)

	var box := VBoxContainer.new()
	box.add_theme_constant_override("separation", 14)
	margin.add_child(box)

	prologue_time = Label.new()
	prologue_time.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	prologue_time.add_theme_font_size_override("font_size", 16)
	prologue_time.add_theme_color_override("font_color", Color(0.96, 0.76, 0.45))
	box.add_child(prologue_time)

	prologue_title = Label.new()
	prologue_title.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	prologue_title.add_theme_font_size_override("font_size", 32)
	box.add_child(prologue_title)

	prologue_portrait = TextureRect.new()
	prologue_portrait.custom_minimum_size = Vector2(220, 220)
	prologue_portrait.expand_mode = TextureRect.EXPAND_IGNORE_SIZE
	prologue_portrait.stretch_mode = TextureRect.STRETCH_KEEP_ASPECT_CENTERED
	box.add_child(prologue_portrait)

	var prologue_scroll := ScrollContainer.new()
	prologue_scroll.size_flags_vertical = Control.SIZE_EXPAND_FILL
	prologue_scroll.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	prologue_scroll.horizontal_scroll_mode = ScrollContainer.SCROLL_MODE_DISABLED
	box.add_child(prologue_scroll)

	prologue_text = Label.new()
	prologue_text.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	prologue_text.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	prologue_text.add_theme_font_size_override("font_size", 22)
	prologue_scroll.add_child(prologue_text)

	var row := HBoxContainer.new()
	row.add_theme_constant_override("separation", 12)
	row.alignment = BoxContainer.ALIGNMENT_END
	box.add_child(row)

	var skip_btn := Button.new()
	skip_btn.text = "Lewati"
	skip_btn.custom_minimum_size = Vector2(130, 54)
	skip_btn.pressed.connect(func() -> void: get_tree().change_scene_to_file("res://scenes/main.tscn"))
	row.add_child(skip_btn)

	var next_btn := Button.new()
	next_btn.text = "Lanjut"
	next_btn.custom_minimum_size = Vector2(170, 54)
	next_btn.pressed.connect(_on_next_slide)
	row.add_child(next_btn)

	add_child(prologue_panel)


func _render_slide() -> void:
	var s: Dictionary = slides[slide_idx]
	prologue_time.text = str(s["time"])
	prologue_title.text = str(s["title"])
	prologue_text.text = "%s:\n%s" % [str(s["speaker"]), str(s["text"])]
	var pk := str(s["portrait"])
	if pk != "" and GameState.PORTRAITS.has(pk):
		prologue_portrait.texture = load(GameState.PORTRAITS[pk])
		prologue_portrait.visible = true
	else:
		prologue_portrait.visible = false


func _on_next_slide() -> void:
	slide_idx += 1
	if slide_idx >= slides.size():
		get_tree().change_scene_to_file("res://scenes/main.tscn")
	else:
		_render_slide()


func _apply_responsive_layout() -> void:
	var viewport_size := get_viewport_rect().size
	if viewport_size.x <= 0.0 or viewport_size.y <= 0.0:
		return
	var landscape := viewport_size.x > viewport_size.y
	var margin_x := clampf(viewport_size.x * 0.04, 14.0, 32.0)

	# Keep the title group inside the safe viewport in either orientation.
	var title_w := minf(560.0, viewport_size.x - margin_x * 2.0)
	var title_h := minf(460.0, viewport_size.y - 28.0)
	var center := get_child(2) as VBoxContainer
	if center != null:
		center.anchor_left = 0.5
		center.anchor_right = 0.5
		center.anchor_top = 0.5
		center.anchor_bottom = 0.5
		center.offset_left = -title_w * 0.5
		center.offset_right = title_w * 0.5
		center.offset_top = -title_h * 0.5
		center.offset_bottom = title_h * 0.5

	if prologue_panel != null:
		var panel_w := minf(680.0, viewport_size.x - margin_x * 2.0)
		var panel_h := minf(viewport_size.y - 2.0 * margin_x, 700.0)
		prologue_panel.anchor_left = 0.5
		prologue_panel.anchor_right = 0.5
		prologue_panel.anchor_top = 0.5
		prologue_panel.anchor_bottom = 0.5
		prologue_panel.offset_left = -panel_w * 0.5
		prologue_panel.offset_right = panel_w * 0.5
		prologue_panel.offset_top = -panel_h * 0.5
		prologue_panel.offset_bottom = panel_h * 0.5
		prologue_portrait.custom_minimum_size = Vector2(120.0, 120.0) if landscape else Vector2(180.0, 180.0)
		prologue_text.add_theme_font_size_override("font_size", 18 if landscape else 22)
