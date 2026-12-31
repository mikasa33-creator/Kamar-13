# Kamar 13 — Dialogue Voice & Naturalism Guide

**Status:** Shared writing framework for all AI collaborators.  
**Purpose:** Make dialogue sound like specific Indonesian people under pressure, not like a synopsis, tutorial, or generated horror script.  
**Applies to:** Android Compose story content, Godot dialogue data, cutscenes, optional conversations, journals when written in a character's voice, and voice-message transcripts.

This guide is a quality bar, not permission to change canon. The Story Bible remains authoritative.

## 1. The central test

A line belongs in the game only if it does at least one useful thing:

- reveals a character through their choice of words or what they avoid saying;
- changes the emotional temperature of a scene;
- reacts to something the player has just seen, heard, or discovered;
- creates a meaningful question or contradiction;
- gives the player a reason to act without turning the speaker into a quest marker.

If a line only repeats information already visible in a document, journal, objective, or previous conversation, cut it or change its purpose.

**Read every exchange aloud in Indonesian.** If it sounds like a translated novel, a formal report, a lore wiki, or an AI explaining the plot, rewrite it.

## 2. Character voice map

| Character | Natural speaking pattern | What they avoid | Emotional tell |
|---|---|---|---|
| Raka | Short, immediate sentences. Concrete observations. Questions when confused. He may correct himself. | Knowing the truth too early; polished metaphors; summarising the player's discoveries. | Repeats a name or a small remembered detail when unsettled. |
| Sari (genuine) | Familiar sibling warmth. Specific shared references. Direct when worried, but not theatrical. | Explaining the entire mystery; asking Raka to stay trapped; speaking like a narrator. | Uses a familiar form of address or remembers an ordinary detail. |
| Mimic using Sari's voice | Starts convincingly familiar. One small detail is wrong; pressure increases only after Raka hesitates. | Announcing that it is evil; using obvious villain monologues; revealing the trick immediately. | Repeats a phrase too precisely or misunderstands a shared memory. |
| Pak Darmo | Practical, restrained, older working-person cadence. Answers only what he is ready to admit. | Giving a full route walkthrough; speaking in riddles every time; dumping the whole backstory. | Changes subject, checks a door, or fusses with an ordinary object when afraid. |
| Naya | Clear, curious, evidence-led. Asks focused questions and distinguishes what she knows from what she suspects. | Reading her research aloud; explaining every clue to Raka; sounding like a police report in casual moments. | Becomes precise when a date, name, or record does not match. |
| Ibu Ratna | Careful, indirect, polite without being cryptic for its own sake. Her sentences may stop before a confession. | Confessing everything in one conversation; theatrical villain language; convenient answers. | Corrects a word, avoids a name, or speaks about the inn instead of herself. |
| Arman | Rare, fragmented warnings. Plain words tied to what he saw. | Long conversations, exposition, or acting as a guide NPC. | Repeats a warning with one important word changed. |

Voice is not a catchphrase. Do not make every Raka line begin with "Apa..." or every Darmo line trail off. Vary syntax according to the moment.

## 3. Natural Indonesian rules

- Use everyday Indonesian that fits the speaker and relationship. Contractions such as "nggak", "udah", or "sebentar" are acceptable when they fit; do not force slang into every line.
- Keep formal language for records, official statements, or a character deliberately putting distance between themselves and another person.
- Prefer a concrete noun or action over an abstract explanation. "Jamnya berhenti lagi" is more human than "Waktu di tempat ini seolah mengalami anomali."
- Let people interrupt, misunderstand, ask again, or answer a different question when stressed. Do not overuse ellipses as a substitute for natural rhythm.
- Use names and forms of address consistently with the relationship. Raka calls Sari "Kak" when it feels natural; the mimic may exploit that intimacy but must not become a caricature.
- Do not add spelling errors or awkward grammar just to simulate realism.
- Avoid repetitive exclamations ("Astaga", "Ya Tuhan", "Apa-apaan ini") unless the specific speaker genuinely uses them.

## 4. Exposition and information control

Before writing a line, note what the speaker knows **at this exact point**. A character cannot mention evidence they have not seen or infer a conclusion the player has not earned.

Use three layers:

1. **Evidence:** the report, photograph, guestbook, reflection, sound, object, or environmental change.
2. **Reaction:** a short human response to that evidence.
3. **Interpretation:** only when the character has a credible reason and enough evidence to make it.

Do not collapse all three into one speech.

- Objectives and interaction prompts carry navigation and controls.
- Journals record what Raka personally noticed, not a second version of every conversation.
- Dialogue should not list item combinations, puzzle solutions, room routes, or the full plot.
- If an object already states a date or name, characters should react to its consequence rather than repeat the label.
- Preserve uncertainty. A suspicion should sound like a suspicion, not a confirmed fact.

## 5. Beat and pacing rules

A short exchange often works better than a long one:

1. One character says something specific.
2. The other reacts to that exact thing.
3. A pause or action changes the meaning.
4. The scene ends before it explains everything.

Not every silence needs a line. A character can look at the guestbook, close a drawer, stop mid-task, or refuse to answer. Let animation and environment carry the beat.

Avoid the "three-sentence pattern" where every speaker states an observation, explains its meaning, then gives the player an instruction. Break that pattern.

## 6. Before / after example

**Too explanatory:**

> Raka: "Jadi penginapan ini menyimpan kejadian kebakaran pada 14 Oktober 2023. Aku harus mencari dokumen untuk mengetahui kenapa aku kembali."

This sounds like a quest summary, not a frightened person.

**More grounded:**

> Raka: "Tanggalnya sama..."
>
> (Ia membalik halaman. Ada bekas air di bagian bawah.)
>
> Raka: "Kenapa nama Sari dicoret?"

The second version does not explain the whole mystery. It gives the player a concrete detail to investigate. The actual clue must exist in the scene before this line is used.

## 7. Dialogue review checklist

For every conversation, review:

- **Knowledge:** Could this speaker know this now?
- **Voice:** Could the line be reassigned to another character without changing anything? If yes, make it more specific.
- **Purpose:** Does it reveal, react, complicate, or create tension?
- **Redundancy:** Did the player already read or hear this information?
- **Subtext:** Is there something the speaker avoids saying, and is that avoidance believable?
- **Rhythm:** Does the exchange vary in length and allow silence?
- **Gameplay:** Are navigation and control instructions kept in UI/objectives?
- **Canon:** Does it preserve the Story Bible and existing puzzle/ending logic?
- **Read-aloud:** Would someone plausibly say this aloud in that room, at that moment?

## 8. Safe revision workflow for AI collaborators

1. Read the Story Bible, this guide, and the exact scene implementation.
2. Make a beat sheet: who is present, what each person knows, what changes by the end.
3. Mark repeated information and remove it before adding new lines.
4. Rewrite in the speaker's voice, keeping the scene's purpose and canon intact.
5. Read the exchange aloud and compare it with nearby scenes to prevent voice drift.
6. Check all dialogue IDs, flags, branching conditions, and save compatibility.
7. Show the owner a focused diff and identify any line whose meaning or canon changed.

Do not rewrite every chapter in one pass. Work scene by scene so the owner can judge whether the voice is actually improving.
