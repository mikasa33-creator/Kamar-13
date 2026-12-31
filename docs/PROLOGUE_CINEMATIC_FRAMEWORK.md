# Kamar 13 — Prologue Cinematic Framework

**Status:** Pre-production framework / implementation blueprint.  
**Target:** Godot 4.4 project in `godot_kamar13/`.  
**Purpose:** Replace the current static prologue-card feel with a short, authored cinematic that establishes the 2023 fire, Raka and Sari's relationship, and the choice that separates them. This document does not itself add assets or change the running scene.

## 1. Creative intent

The prologue should feel like a memory breaking apart, not a loud action trailer. Keep the camera close to the siblings and to ordinary details that become painful later. The fire is a source of urgency, but the emotional focus is Raka and Sari.

- Approximate target length: **60–90 seconds**, adjustable after a playable timing review.
- Visual language: restrained camera movement, practical light, smoke layers, silhouettes, close-ups, and brief visual obstruction.
- Sound leads the image: room tone, a distant alarm, a door rattling, muffled voices, then a sudden drop in sound.
- No graphic injury imagery. The sacrifice is communicated through framing, gesture, sound, and the cut to black.
- Do not add a monster reveal to the fire scene. The prologue is about the siblings; the mimic belongs to the later mystery.
- Keep the player oriented. Every visual transition should communicate where Raka and Sari are in relation to the window and the blocked exit.

## 2. Story beats and proposed timeline

| Time | Shot / action | Sound and light | Narrative purpose |
|---|---|---|---|
| 00:00–00:07 | Black screen. A small digital clock resolves to 02:14. | Low room tone, faint crackle, distant alarm beginning far away. | Anchor the time before showing danger. |
| 00:07–00:16 | Close-up: birthday keepsake / family photo on the bedside table. Camera drifts toward Raka and Sari in the room. | Warm practical lamp flickers; alarm grows but remains muffled. | Establish this was an ordinary night and these two know each other. |
| 00:16–00:27 | Sari notices smoke under the door, wakes Raka, and takes his hand. | Alarm becomes clearer; fabric movement and urgent breathing. | Sari acts first; she is trying to get them both out. |
| 00:27–00:39 | Handheld-style follow shot as they move toward the exit. The route is blocked by a fallen iron door / debris. Keep the obstruction readable, not chaotic. | A heavy impact, then a brief high-frequency ring; visibility falls. | Give their failed escape a clear physical cause. |
| 00:39–00:52 | Sari guides Raka toward the upper-floor window. Insert close-ups of their hands and Sari checking that he is holding on. | Wind through the opening; alarm and fire become distant under the character focus. | Preserve the canon that Sari tries to save Raka. |
| 00:52–01:05 | Raka realises the opening can take only one person safely. He pushes Sari through to the safe side. Do not show a fall or injury; frame the action through hands, silhouette, and Sari's reaction. | Sound narrows to breath and Sari calling his name. | Make Raka's choice legible and emotionally motivated, not confusing. |
| 01:05–01:14 | Sari reaches back. Raka is left inside the room as smoke and light obscure the frame. | Her call echoes; fire sound swells, then cuts almost completely. | Separate them without graphic imagery. |
| 01:14–01:22 | Cut to black. A single clock tick. The digits 02:14 remain, then distort or disappear. | Silence, then a faint ticking sound that bridges to the later loop. | Transition from memory to the repeating night. |
| 01:22–01:30 | Match cut to the same clock in Room 13 three years later. Raka wakes in the present loop. | Old room tone returns; one lamp buzzes. | Hand off into the existing playable opening. |

**Continuity note:** The story must clearly show that Sari tried to get Raka out first. Raka's final action is a deliberate choice that gets Sari to safety. Do not stage it as Sari abandoning him or as an accidental separation.

## 3. Camera and animation language

Use animation to guide attention, not to keep the screen moving constantly.

- **Camera:** slow pan or short follow movement; use a brief shake only for a major impact. Avoid continuous handheld wobble.
- **Character blocking:** Sari leads at first, checks Raka's position, and reaches back after getting outside. Raka hesitates before making the final choice.
- **Hands and props:** prioritise hand contact, the birthday keepsake, the door obstruction, and the window. These are more emotionally legible than elaborate facial animation.
- **Smoke:** layered translucent sprites or particles with low counts and slow drift. Keep a clear path silhouette so the player can read the room.
- **Firelight:** animated warm light with restrained intensity variation; do not flash rapidly or cover the whole screen in red.
- **Transitions:** fade, occlusion by smoke, and match cuts. Avoid random glitch effects in the 2023 memory.
- **Performance:** provide a low-effects path for Android. Prefer a few reusable nodes and authored keyframes over large particle counts or expensive shaders.

## 4. Godot scene architecture proposal

Create a separate cinematic scene so the existing room controller and gameplay state do not become responsible for cutscene timing.

Suggested structure:

```text
scenes/
  prologue_cinematic.tscn
scripts/
  prologue_cinematic.gd
  (optional) prologue_cinematic_audio.gd

PrologueCinematic (Node2D or Control)
├── World (Node2D)
│   ├── Background
│   ├── RoomProps
│   ├── RakaRig
│   ├── SariRig
│   ├── SmokeLayers
│   └── FireLight
├── Camera2D
├── Audio (Node)
│   ├── RoomTone
│   ├── Alarm
│   ├── Fire
│   └── CharacterVoices
├── CinematicOverlay (CanvasLayer)
│   ├── Fade
│   ├── ClockText
│   └── SubtitlePanel
└── AnimationPlayer
```

Responsibilities:

- `prologue_cinematic.tscn`: owns cinematic visuals and animation tracks.
- `prologue_cinematic.gd`: starts the sequence, coordinates timeline events, handles skip, and hands off to the existing main scene.
- `AnimationPlayer`: authored camera, character, light, overlay, and prop keyframes.
- Audio nodes: independent tracks with explicit start/stop points; do not trigger sound by polling every frame.
- Subtitle panel: optional captions with speaker labels; dialogue text must follow `docs/DIALOGUE_VOICE_GUIDE.md`.

This is a proposed structure, not a demand to create every node before assets exist. Start with a greybox using simple shapes and placeholder audio, then replace only what earns its screen time.

## 5. Sequence state and handoff

Suggested states:

1. `IDLE` — scene loaded, waiting for start.
2. `PLAYING` — timeline runs and player input is locked.
3. `ENDING` — final black frame and audio bridge.
4. `HANDOFF` — open the existing `scenes/main.tscn` and allow its established intro/gameplay flow to continue.
5. `SKIPPED` — stop cinematic audio and animation, fade out, then use the same handoff path.

Rules:

- Skip must be available and must never leave audio playing behind the next scene.
- Prevent double-start and double-handoff.
- Do not set or rename existing story flags until the current flow has been audited. If a completion flag is needed, agree on its name and persistence first.
- If the game is resumed or the prologue is replayed, behaviour must be deliberate and tested.
- Do not let the cinematic accidentally trigger twice because both the title controller and main world controller try to own it.

## 6. Integration plan

1. Audit the current `title_controller.gd`, `GameState.get_prologue_slides()`, and the intro block in `world_controller.gd`.
2. Decide which current slide content is retained as subtitles, moved into environmental storytelling, or removed as duplicate exposition.
3. Build a greybox cinematic scene with placeholder shapes and timed camera movement.
4. Add audio timing and subtitles after the visual beats read clearly without dialogue.
5. Connect the title screen to the cinematic, then hand off to `main.tscn` exactly once.
6. Test normal completion, skip at several timestamps, replay/new game, device rotation, Android performance, and the existing first-room interaction.
7. Only then add final character animation and visual effects.

Do not delete the current slide flow until the replacement has been reviewed and works on Android.

## 7. Asset checklist

Required before final art integration:

- Room 13 / upper-floor layout that makes the blocked route and window position understandable.
- Raka and Sari character rigs or sprite poses: waking, reaching, running, turning, holding hands, pushing, reaching back.
- Birthday keepsake / family photograph.
- Door obstruction prop.
- Window frame and exterior silhouette.
- Small smoke layers and one reusable firelight source.
- Alarm, room tone, fire ambience, footsteps, fabric movement, and sibling voice recordings.
- Subtitle/caption styling consistent with the game UI.

Avoid generating multiple near-identical assets. Each asset should support a specific shot or reusable gameplay scene.

## 8. Cinematic acceptance checklist

- The viewer understands Sari is trying to save Raka.
- The blocked exit is visually clear.
- Raka's final choice is readable without explanatory narration.
- No new lore contradicts the Story Bible.
- 02:14 is memorable and connects cleanly to the later loop.
- The scene remains emotionally clear with subtitles muted / audio muted.
- Skip works at any point and does not break scene state.
- No existing room, item, puzzle, ending, or save IDs change.
- The scene hands off to gameplay once, with no duplicate opening dialogue.
- The cinematic is restrained: every camera move, sound cue, and effect has a reason.

## 9. Current implementation note

The current Godot title flow uses a slide overlay in `scripts/title_controller.gd`, while `scripts/world_controller.gd` also shows a first-room intro when `INTRO_DONE` is absent. These two entry points must be reconciled during implementation to avoid repeating the same setup dialogue. The current Godot main scene begins in `ROOM_13`; preserve that start location unless the owner approves a change.

This document is a blueprint only. Do not claim the cinematic is implemented until the scene, timeline, skip path, and Android handoff have actually been built and tested.
