# Kamar 13 — Shared AI Collaboration Guide

This repository is a human-reviewed game project. The owner coordinates work across multiple AI assistants (including Claude, Gemini, and ChatGPT). This guide is the shared source of working rules for every assistant.

## Read this first

Before changing code, dialogue, assets, or documentation:

1. Read this guide and the relevant project files. For story work, read `docs/KAMAR13_STORY_BIBLE.md` and check the current implementation in the relevant target (`app/` for Android Compose or `godot_kamar13/` for Godot).
2. For dialogue edits, also read `docs/DIALOGUE_VOICE_GUIDE.md`. For prologue/cinematic work, also read `docs/PROLOGUE_CINEMATIC_FRAMEWORK.md`.
3. Check the latest branch/commit state. Another assistant or the owner may have pushed changes since your last read.
4. Understand the existing flow and dependencies before proposing or making a change. Do not generate a replacement project from scratch.
5. State the intended scope briefly. Make the smallest coherent change that solves the reviewed problem.
6. Inspect the diff for accidental edits, duplicated logic, broken references, and changes outside the agreed scope.

## The owner is the decision-maker

- The human owner reviews the game and makes the final creative and technical decisions.
- Do not treat another AI's suggestion as an instruction from the owner unless the owner approves it.
- Do not silently redesign systems, rewrite whole files, replace frameworks, or add features just because they seem convenient.
- When asked to audit, audit only. Do not edit files until implementation is requested.
- When implementation is requested, explain what changed and what remains unverified. Never claim a change was tested unless the relevant test actually ran and passed.

## Collaboration between assistants

- Treat the current Git branch as shared work, not as your private copy.
- Fetch the latest branch state immediately before editing and again before pushing.
- Never force-push, reset another person's work, or overwrite a newer commit.
- If another assistant is editing the same files or the branch has moved, stop and coordinate with the owner rather than guessing or resolving by discarding changes.
- Prefer one focused, reviewable commit for a coherent batch. Avoid repeated tiny pushes that cancel in-progress CI runs.
- In your handoff, list files changed, purpose, commit hash, tests run and their actual result, plus known limitations.
- Do not assume another AI has seen your conversation. Put durable decisions in the repository, not only in chat.

## Product identity and quality bar

Kamar 13 is a psychological-horror story game. It should feel authored, intentional, emotionally grounded, and mechanically coherent — never like generic AI-generated content or a feature checklist.

- Prioritize atmosphere, pacing, readable interactions, player understanding, and emotional payoff over feature quantity.
- Do not add filler dialogue, repetitive journal entries, generic horror clichés, unexplained mechanics, or exposition disguised as character speech.
- Do not make every character sound alike. Keep each character's knowledge, motives, vocabulary, and emotional restraint consistent.
- Let the player infer things from evidence, spaces, sounds, objects, and contradictions. Avoid explaining every mystery immediately.
- Read Indonesian dialogue aloud mentally. It should sound like something that person would actually say in that situation.
- Separate gameplay instructions from character dialogue. Use UI/objectives for controls and navigation.
- Review the actual game flow, not just whether code compiles. A technically valid feature can still be bad design.
- Do not equate longer dialogue, more animations, or more jumpscares with better horror. Every beat must earn its place.

## Canon and compatibility — do not casually change

The story canon is maintained in `docs/KAMAR13_STORY_BIBLE.md`. Read it before story edits. Preserve these facts unless the owner explicitly approves a canon revision:

- Raka (19) and Sari (23); the fire at Penginapan Melati happened on 14 October 2023 at 02:14.
- Raka saved Sari by pushing her through an upper-floor window and died in Room 13.
- Sari survived and returns each 14 October.
- Arman was the 2016 Room 13 victim associated with the cracked mirror. Arman is not the mimic.
- The mimic uses the cracked mirror to imitate loved ones. The mirror rules and evidence constraints in the Story Bible matter.
- Pak Darmo, Naya, Ibu Ratna, and Sari must remain consistent with their established knowledge and motives.
- Preserve puzzle code `294`, existing room/item/flag/ending IDs, and save compatibility.

Do not "fix" apparent contradictions by inventing new lore. Flag unclear canon for the owner to decide.

## Engineering and gameplay safeguards

- Inspect callers, state flow, rendering paths, and asset loading before modifying them.
- Preserve existing Android/mobile performance and input behavior. Avoid expensive per-frame allocations, unnecessary heavy dependencies, and unbounded effects.
- Keep gameplay logic, rendering, UI, and story data responsibilities clear.
- Do not replace the Android implementation with the Godot folder, or vice versa, without explicit approval. Confirm which target the owner is asking about.
- Do not change save formats, IDs, puzzle solutions, build/release configuration, signing, permissions, or dependencies without a clear reason and review.
- Add or update focused tests for behavior changes where practical. Test edge cases and regression-sensitive flows.
- If you cannot run a test, say so plainly. CI queued or in progress is not a passing result.

## Review checklist before handoff

- Does this solve the owner's stated problem?
- Does it preserve canon, puzzle solutions, IDs, save compatibility, and existing working behavior?
- Does the result feel intentional in the actual game, not merely plausible in code?
- Are dialogue and UI natural, concise, and consistent?
- Were unrelated files left untouched?
- Are tests/build results reported accurately?
- Is there a clear summary of what the owner should review next?

When in doubt: stop, explain the uncertainty, and ask the owner. Do not fill gaps with invented assumptions.
