package com.example.game

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure simulation engine for Kamar 13 top-down RPG Maker horror exploration.
 * Tracks player position, collision, room doors, stalking entity AI, lightning,
 * dust motes, footsteps, and camera framing.
 */
class HorrorEngine(
    val rooms: Map<RoomId, RoomDefinition> = WorldMaps.buildAllRooms(),
) {
    var currentRoomId: RoomId = RoomId.ROOM_13
        private set

    val currentRoom: RoomDefinition
        get() = rooms.getValue(currentRoomId)

    var playerX: Float = 5.5f
        private set
    var playerY: Float = 6.2f
        private set
    var playerDir: Direction = Direction.UP
        private set
    var walkAnimPhase: Float = 0f
        private set
    var isMoving: Boolean = false
        private set
    var isHiding: Boolean = false
        private set
    var lanternBright: Boolean = true

    // Input direction controlled by D-Pad
    @Volatile var inputX: Float = 0f
    @Volatile var inputY: Float = 0f

    // Stalking ghost entity inside the corridor
    val entity = ShadowEntity()

    // Atmosphere & juice
    var globalTime: Float = 0f
        private set
    var lightningAlpha: Float = 0f
        private set
    var shakeStrength: Float = 0f
        private set
    var dangerLevel: Float = 0f
        private set
    var transitionAlpha: Float = 0f
        private set

    val dustMotes = ArrayList<DustMote>(28)
    val rainDrops = ArrayList<RainDrop>(38)

    private var footstepTimer: Float = 0f
    private var heartbeatTimer: Float = 0f
    private var nextLightningTimer: Float = 6.5f
    private var doorCooldown: Float = 0f
    private var pendingDoor: DoorLink? = null
    private var transitionDir: Int = 0 // 1 = fade out, -1 = fade in
    private var caughtFired: Boolean = false
    private var lastSeenPlayerX: Float = 8.5f
    private var lastSeenPlayerY: Float = 5.0f
    private var searchTimer: Float = 0f
    private var searchScareFired: Boolean = false

    private val moveSpeed = 3.25f
    private val playerRadius = 0.24f

    var onFootstep: (() -> Unit)? = null
    var onDoorEnter: ((RoomId) -> Unit)? = null
    var onDoorLocked: (() -> Unit)? = null
    var onThunder: (() -> Unit)? = null
    var onHeartbeat: ((Float) -> Unit)? = null
    var onCaught: (() -> Unit)? = null
    var onSearchReached: (() -> Unit)? = null

    init {
        initDust()
        initRain()
    }

    private fun initDust() {
        val rng = Random(13)
        dustMotes.clear()
        repeat(24) {
            dustMotes.add(
                DustMote(
                    x = rng.nextFloat() * 18f,
                    y = rng.nextFloat() * 11f,
                    vx = (rng.nextFloat() - 0.5f) * 0.22f,
                    vy = -0.06f - rng.nextFloat() * 0.14f,
                    size = 1.4f + rng.nextFloat() * 2.2f,
                    alpha = 0.16f + rng.nextFloat() * 0.28f,
                )
            )
        }
    }

    private fun initRain() {
        val rng = Random(294)
        rainDrops.clear()
        repeat(38) {
            rainDrops.add(
                RainDrop(
                    x = rng.nextFloat(),
                    y = rng.nextFloat(),
                    speed = 0.95f + rng.nextFloat() * 0.75f,
                    length = 0.045f + rng.nextFloat() * 0.055f,
                    alpha = 0.18f + rng.nextFloat() * 0.30f,
                )
            )
        }
    }

    fun resetNewGame() {
        currentRoomId = RoomId.ROOM_13
        playerX = 5.5f
        playerY = 6.2f
        playerDir = Direction.UP
        isHiding = false
        lanternBright = true
        inputX = 0f
        inputY = 0f
        walkAnimPhase = 0f
        doorCooldown = 0.4f
        pendingDoor = null
        transitionDir = -1
        transitionAlpha = 0.9f
        shakeStrength = 0f
        dangerLevel = 0f
        entity.active = false
        entity.chasing = false
        entity.searching = false
        searchTimer = 0f
        searchScareFired = false
        lastSeenPlayerX = playerX
        lastSeenPlayerY = playerY
        entity.visibleAlpha = 0f
        entity.x = 2.6f
        entity.y = 5.0f
        entity.dir = 1f
        caughtFired = false
        nextLightningTimer = 5.5f
    }

    fun respawnAtHallSafe() {
        currentRoomId = RoomId.HALL
        playerX = 8.5f
        playerY = 8.2f
        playerDir = Direction.UP
        isHiding = false
        lanternBright = true
        entity.x = 2.4f
        entity.y = 5.0f
        entity.dir = 1f
        entity.chasing = false
        entity.searching = false
        searchTimer = 0f
        lastSeenPlayerX = playerX
        lastSeenPlayerY = playerY
        dangerLevel = 0f
        caughtFired = false
        doorCooldown = 0.5f
        transitionDir = -1
        transitionAlpha = 1f
    }

    fun restoreCheckpoint(
        roomId: RoomId,
        x: Float,
        y: Float,
        lanternOn: Boolean,
        flags: Set<StoryFlag>,
    ) {
        val room = rooms[roomId] ?: rooms.getValue(RoomId.HALL)
        currentRoomId = room.id
        val safe = findNearestWalkableSpot(
            room = room,
            prefX = x.coerceIn(1.2f, (room.width - 1.2f).coerceAtLeast(1.2f)),
            prefY = y.coerceIn(1.2f, (room.height - 1.2f).coerceAtLeast(1.2f)),
        )
        playerX = safe.first
        playerY = safe.second
        playerDir = Direction.UP
        isHiding = false
        lanternBright = lanternOn
        inputX = 0f
        inputY = 0f
        walkAnimPhase = 0f
        doorCooldown = 0.45f
        pendingDoor = null
        transitionDir = -1
        transitionAlpha = 0.85f
        shakeStrength = 0f
        dangerLevel = 0f
        caughtFired = false
        searchTimer = 0f
        lastSeenPlayerX = playerX
        lastSeenPlayerY = playerY
        entity.searching = false
        if (StoryFlag.BRASS_KEY_TAKEN in flags || StoryFlag.MEDICAL_READ in flags) {
            entity.active = true
            entity.x = if (playerX < 9f) 14.5f else 2.6f
            entity.y = 5.0f
            entity.chasing = false
            entity.searching = false
        } else {
            entity.active = false
            entity.chasing = false
            entity.searching = false
            entity.visibleAlpha = 0f
        }
    }

    fun activateEntity() {
        if (!entity.active) {
            entity.active = true
            entity.x = 2.4f
            entity.y = 5.0f
            entity.dir = 1f
        }
    }

    fun triggerLightning() {
        lightningAlpha = 0.85f
    }

    fun triggerShake(amount: Float = 0.85f) {
        shakeStrength = maxOf(shakeStrength, amount)
    }

    fun setHiding(hide: Boolean) {
        isHiding = hide
        if (hide) {
            inputX = 0f
            inputY = 0f
        }
    }

    fun findNearbyInteractable(flags: Set<StoryFlag> = emptySet()): InteractTarget? {
        if (isHiding) {
            return currentRoom.interactables
                .filter { it.isHideSpot }
                .minByOrNull { hypot(it.tx + 0.5f - playerX, it.ty + 0.5f - playerY) }
        }
        val lookX = playerX + when (playerDir) {
            Direction.LEFT -> -0.65f
            Direction.RIGHT -> 0.65f
            else -> 0f
        }
        val lookY = playerY + when (playerDir) {
            Direction.UP -> -0.65f
            Direction.DOWN -> 0.65f
            else -> 0f
        }

        var best: InteractTarget? = null
        var bestDist = 1.18f
        for (item in currentRoom.interactables) {
            if (!isTargetActive(item, flags)) continue
            val ix = item.tx + 0.5f
            val iy = item.ty + 0.5f
            val distFromPlayer = hypot(ix - playerX, iy - playerY)
            val distFromLook = hypot(ix - lookX, iy - lookY)
            val score = distFromPlayer * 0.65f + distFromLook * 0.35f
            if (distFromPlayer < 1.38f && score < bestDist) {
                bestDist = score
                best = item
            }
        }
        return best
    }

    private fun isTargetActive(item: InteractTarget, flags: Set<StoryFlag>): Boolean = when (item.id) {
        "r13_sari" -> StoryFlag.ROOM13_UNLOCKED in flags
        "npc_naya" -> (currentRoomId == RoomId.LIBRARY && StoryFlag.MET_NAYA !in flags) ||
            (currentRoomId == RoomId.STORAGE && StoryFlag.MET_NAYA in flags)
        "npc_ratna" -> (currentRoomId == RoomId.GARDEN && StoryFlag.MET_RATNA_GARDEN !in flags) ||
            (currentRoomId == RoomId.CHAPEL && StoryFlag.MET_RATNA_GARDEN in flags)
        else -> true
    }

    fun step(
        rawDt: Float,
        canMove: Boolean,
        flags: Set<StoryFlag>,
    ) {
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        globalTime += dt

        // Handle smooth fade transitions between rooms
        if (transitionDir == 1) {
            transitionAlpha = (transitionAlpha + dt * 3.8f).coerceAtMost(1f)
            if (transitionAlpha >= 1f) {
                pendingDoor?.let { door ->
                    currentRoomId = door.targetRoom
                    val safe = findNearestWalkableSpot(currentRoom, door.spawnX, door.spawnY)
                    playerX = safe.first
                    playerY = safe.second
                    playerDir = door.spawnDir
                    doorCooldown = 0.45f
                    onDoorEnter?.invoke(door.targetRoom)
                    // Relocate entity away from doorway when re-entering hall
                    if (door.targetRoom == RoomId.HALL && entity.active) {
                        entity.x = if (playerX < 9f) 14.5f else 2.6f
                        entity.y = 5.0f
                    }
                }
                pendingDoor = null
                transitionDir = -1
            }
        } else if (transitionDir == -1) {
            transitionAlpha = (transitionAlpha - dt * 2.8f).coerceAtLeast(0f)
            if (transitionAlpha <= 0f) {
                transitionDir = 0
            }
        }

        // Decay flashes and shake
        if (lightningAlpha > 0f) lightningAlpha = (lightningAlpha - dt * 1.9f).coerceAtLeast(0f)
        if (shakeStrength > 0f) shakeStrength = (shakeStrength - dt * 2.5f).coerceAtLeast(0f)
        if (doorCooldown > 0f) doorCooldown = (doorCooldown - dt).coerceAtLeast(0f)

        // Periodic ambient rainstorm lightning
        nextLightningTimer -= dt
        if (nextLightningTimer <= 0f) {
            nextLightningTimer = 11f + Random.nextFloat() * 14f
            if (currentRoomId != RoomId.ROOM_13) {
                lightningAlpha = 0.55f
                onThunder?.invoke()
            }
        }

        // Drift atmospheric dust motes
        for (m in dustMotes) {
            m.x += m.vx * dt
            m.y += m.vy * dt
            if (m.y < 0f) m.y = currentRoom.height.toFloat()
            if (m.x < 0f) m.x = currentRoom.width.toFloat()
            if (m.x > currentRoom.width) m.x = 0f
        }

        // Update diagonal normalized rain streaks for outdoor Garden scenes
        if (currentRoom.isOutdoorRain) {
            for (r in rainDrops) {
                r.x -= r.speed * 0.24f * dt
                r.y += r.speed * dt
                if (r.y > 1.08f) {
                    r.y = -0.08f
                    r.x = (r.x + 1.25f) % 1.15f
                }
                if (r.x < -0.1f) {
                    r.x = 1.1f
                }
            }
        }

        // Player movement & collision
        val activeMove = canMove && !isHiding && transitionDir == 0 && (abs(inputX) > 0.1f || abs(inputY) > 0.1f)
        isMoving = activeMove
        if (activeMove) {
            var dx = inputX
            var dy = inputY
            val len = hypot(dx, dy)
            if (len > 1f) {
                dx /= len
                dy /= len
            }

            playerDir = when {
                abs(dx) > abs(dy) -> if (dx > 0f) Direction.RIGHT else Direction.LEFT
                else -> if (dy > 0f) Direction.DOWN else Direction.UP
            }

            val nextX = playerX + dx * moveSpeed * dt
            val nextY = playerY + dy * moveSpeed * dt

            val movedX = canStandAt(nextX, playerY)
            if (movedX) playerX = nextX
            val movedY = canStandAt(playerX, nextY)
            if (movedY) playerY = nextY

            // Smooth corner-slide nudge so Raka glides past doorways & pillars instead of snagging
            val slideStep = moveSpeed * dt * 0.72f
            if (!movedX && abs(dx) > 0.35f && abs(dy) < 0.35f) {
                if (canStandAt(nextX, playerY - 0.32f)) playerY -= slideStep
                else if (canStandAt(nextX, playerY + 0.32f)) playerY += slideStep
            } else if (!movedY && abs(dy) > 0.35f && abs(dx) < 0.35f) {
                if (canStandAt(playerX - 0.32f, nextY)) playerX -= slideStep
                else if (canStandAt(playerX + 0.32f, nextY)) playerX += slideStep
            }

            walkAnimPhase += dt * 9.5f
            footstepTimer -= dt
            if (footstepTimer <= 0f) {
                footstepTimer = 0.34f
                onFootstep?.invoke()
            }

            // Check automatic doorway step transitions
            if (doorCooldown <= 0f) {
                checkDoorTrigger(flags)
            }
        } else {
            walkAnimPhase = 0f
            footstepTimer = 0.08f
        }

        // Update stalking Shadow Entity inside HALL
        updateEntity(dt, canMove, flags)
    }

    private fun findNearestWalkableSpot(
        room: RoomDefinition,
        prefX: Float,
        prefY: Float,
    ): Pair<Float, Float> {
        if (canStandAtInRoom(room, prefX, prefY)) return prefX to prefY
        val baseTx = floor(prefX).toInt()
        val baseTy = floor(prefY).toInt()
        for (radius in 1..4) {
            for (dy in -radius..radius) {
                for (dx in -radius..radius) {
                    if (kotlin.math.abs(dx) != radius && kotlin.math.abs(dy) != radius) continue
                    val cx = baseTx + dx + 0.5f
                    val cy = baseTy + dy + 0.5f
                    if (canStandAtInRoom(room, cx, cy)) return cx to cy
                }
            }
        }
        return prefX to prefY
    }

    private fun canStandAt(wx: Float, wy: Float): Boolean = canStandAtInRoom(currentRoom, wx, wy)

    private fun canStandAtInRoom(room: RoomDefinition, wx: Float, wy: Float): Boolean {
        val r = playerRadius
        val checks = arrayOf(
            (wx - r) to (wy - r * 0.6f),
            (wx + r) to (wy - r * 0.6f),
            (wx - r) to (wy + r * 0.8f),
            (wx + r) to (wy + r * 0.8f),
        )
        for ((cx, cy) in checks) {
            if (!room.isWalkable(floor(cx).toInt(), floor(cy).toInt())) return false
        }
        return true
    }

    private fun checkDoorTrigger(flags: Set<StoryFlag>) {
        val ptx = floor(playerX).toInt()
        val pty = floor(playerY).toInt()
        val door = currentRoom.doors[ptx to pty] ?: return
        val lockFlag = door.lockedByFlag
        if (lockFlag != null && lockFlag !in flags) {
            doorCooldown = 0.7f
            onDoorLocked?.invoke()
            return
        }
        pendingDoor = door
        transitionDir = 1
    }

    fun triggerRoomDoor(targetId: String, flags: Set<StoryFlag>): Boolean {
        val doorEntry = when (targetId) {
            "hall_door_rec" -> currentRoom.doors[0 to 5]
            "hall_door_sari" -> currentRoom.doors[4 to 0]
            "hall_door_cha" -> currentRoom.doors[12 to 0]
            "hall_door_sto" -> currentRoom.doors[17 to 5]
            "hall_door_lib" -> currentRoom.doors[12 to 10]
            "hall_door_13" -> currentRoom.doors[8 to 0]
            "sto_door_garden" -> currentRoom.doors[13 to 5]
            else -> null
        } ?: return false

        val lockFlag = doorEntry.lockedByFlag
        if (lockFlag != null && lockFlag !in flags) {
            return false
        }
        pendingDoor = doorEntry
        transitionDir = 1
        return true
    }

    private fun updateEntity(dt: Float, canMove: Boolean, flags: Set<StoryFlag>) {
        if (StoryFlag.BRASS_KEY_TAKEN in flags || StoryFlag.MEDICAL_READ in flags) {
            activateEntity()
        }

        val inHall = currentRoomId == RoomId.HALL
        if (!entity.active || !inHall) {
            entity.chasing = false
            entity.searching = false
            entity.visibleAlpha = (entity.visibleAlpha - dt * 2f).coerceAtLeast(0f)
            dangerLevel = (dangerLevel - dt * 1.8f).coerceAtLeast(0f)
            return
        }
        if (!canMove) {
            entity.visibleAlpha = (entity.visibleAlpha - dt * 0.35f).coerceAtLeast(0f)
            dangerLevel = (dangerLevel - dt * 1.0f).coerceAtLeast(0f)
            return
        }

        entity.glitchPhase += dt * 7.2f
        val dist = hypot(playerX - entity.x, playerY - entity.y)

        // A bright lantern gives the mimic a much larger detection radius.
        val detectRange = if (lanternBright) 5.0f else 2.2f
        val canDetectPlayer = !isHiding && dist < detectRange &&
            StoryFlag.ROOM13_UNLOCKED !in flags

        if (canDetectPlayer) {
            lastSeenPlayerX = playerX
            lastSeenPlayerY = playerY
            entity.chasing = true
            entity.searching = false
            searchTimer = 0f
        } else if (isHiding && entity.chasing) {
            // The entity does not magically forget where the player disappeared.
            entity.chasing = false
            entity.searching = true
            searchTimer = 2.8f
            searchScareFired = false
        }

        when {
            entity.chasing -> {
                val chaseSpeed = if (StoryFlag.MEDICAL_READ in flags) 1.95f else 1.55f
                val dx = (playerX - entity.x) / dist.coerceAtLeast(0.01f)
                val dy = (playerY - entity.y) / dist.coerceAtLeast(0.01f)
                entity.x += dx * chaseSpeed * dt
                entity.y += dy * chaseSpeed * dt
                entity.visibleAlpha = (entity.visibleAlpha + dt * 3f).coerceAtMost(0.95f)
            }
            entity.searching -> {
                val dx = lastSeenPlayerX - entity.x
                val dy = lastSeenPlayerY - entity.y
                val searchDist = hypot(dx, dy)
                if (searchDist > 0.48f) {
                    val step = (1.12f * dt).coerceAtMost(searchDist)
                    entity.x += dx / searchDist * step
                    entity.y += dy / searchDist * step
                    entity.visibleAlpha = (entity.visibleAlpha + dt * 1.5f).coerceAtMost(0.92f)
                } else {
                    if (!searchScareFired) {
                        searchScareFired = true
                        onSearchReached?.invoke()
                    }
                    searchTimer -= dt
                    // It waits at the last place it saw Raka, then slowly resumes its patrol.
                    entity.dir = if (sin(entity.glitchPhase * 0.7f) >= 0f) 1f else -1f
                    if (searchTimer <= 0f) {
                        entity.searching = false
                    }
                }
            }
            else -> {
                // Eerie slow patrol along the wide batik corridor
                entity.x += entity.dir * 1.45f * dt
                entity.y += (5.0f - entity.y) * dt * 1.6f
                if (entity.x > 15.2f) entity.dir = -1f
                if (entity.x < 2.2f) entity.dir = 1f
                val targetAlpha = if (dist < 7.2f) 0.78f else 0.4f
                entity.visibleAlpha += (targetAlpha - entity.visibleAlpha) * dt * 2f
            }
        }

        // The heartbeat becomes faint, not silent, while the player is hiding nearby.
        val prox = (1f - (dist / 6.2f)).coerceIn(0f, 1f)
        dangerLevel = if (isHiding) prox * 0.45f else prox
        if (dangerLevel > 0.2f && (!isHiding || entity.searching)) {
            heartbeatTimer -= dt
            if (heartbeatTimer <= 0f) {
                heartbeatTimer = (1.15f - dangerLevel * 0.72f).coerceAtLeast(0.36f)
                onHeartbeat?.invoke(dangerLevel)
            }
        }

        // Caught check (fire only once until respawn/reset)
        if (!caughtFired && !isHiding && dist < 0.56f && transitionDir == 0 && StoryFlag.ROOM13_UNLOCKED !in flags) {
            caughtFired = true
            shakeStrength = 1.0f
            onCaught?.invoke()
        }
    }

    fun getPlayerTile(): Pair<Int, Int> = playerX.roundToInt() to playerY.roundToInt()

    fun getWalkBob(): Float = if (isMoving) sin(walkAnimPhase * 2f) * 0.04f else 0f
}
