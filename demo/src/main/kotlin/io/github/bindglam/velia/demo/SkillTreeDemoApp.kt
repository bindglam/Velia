package io.github.bindglam.velia.demo

import io.github.bindglam.velia.animation.AnimationSpec
import io.github.bindglam.velia.animation.Easing
import io.github.bindglam.velia.animation.TransitionProperty
import io.github.bindglam.velia.dsl.box
import io.github.bindglam.velia.dsl.column
import io.github.bindglam.velia.dsl.fillModifier
import io.github.bindglam.velia.dsl.itemIcon
import io.github.bindglam.velia.dsl.modifier
import io.github.bindglam.velia.dsl.mutableState
import io.github.bindglam.velia.dsl.overlayPortal
import io.github.bindglam.velia.dsl.px
import io.github.bindglam.velia.dsl.row
import io.github.bindglam.velia.dsl.text
import io.github.bindglam.velia.dsl.uiApp
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.style.AlignItems
import io.github.bindglam.velia.style.JustifyContent
import io.github.bindglam.velia.style.Overflow
import io.github.bindglam.velia.style.PointerEvents
import io.github.bindglam.velia.style.TextAlign
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Interactive RPG skill tree demo with click-and-drag panning, cursor-centered scroll zoom,
 * adjacency-checked node allocation/refund, floating HUD controls, and node hover tooltips.
 */
object SkillTreeDemoApp {

    private const val VIEWPORT_W = 1920f
    private const val VIEWPORT_H = 1080f
    private const val GRID_X = 160f
    private const val GRID_Y = 150f
    private const val MIN_ZOOM = 0.45f
    private const val MAX_ZOOM = 1.85f
    private const val MAX_POINTS = 25
    private const val ROOT_ID = "core"

    private enum class Branch(val label: String, val color: Rgba) {
        CORE("핵심", Rgba.hex(0xE8D59B)),
        ARCANE("비전", Rgba.hex(0x7FA8FF)),
        VANGUARD("수호", Rgba.hex(0x8FC0A9)),
        NATURE("생명", Rgba.hex(0x7AD689)),
        PYRO("화염", Rgba.hex(0xF08A5D)),
    }

    private enum class NodeTier(val label: String, val baseSize: Float) {
        KEYSTONE("핵심 노트", 86f),
        NOTABLE("주요 노트", 68f),
        MINOR("기본 노트", 56f),
    }

    private data class SkillNode(
        val id: String,
        val gridX: Int,
        val gridY: Int,
        val title: String,
        val branch: Branch,
        val tier: NodeTier,
        val material: Material,
        val description: String,
        val stats: List<String>,
    ) {
        val worldX: Float get() = gridX * GRID_X
        val worldY: Float get() = gridY * GRID_Y
    }

    private val nodes: List<SkillNode> = listOf(
        // Center keystone
        SkillNode("core", 0, 0, "각성의 별", Branch.CORE, NodeTier.KEYSTONE, Material.NETHER_STAR, "모든 스킬 분기의 기점이 되는 각성의 핵심입니다.", listOf("모든 능력치 +5%")),

        // North — 비전 (ARCANE)
        SkillNode("arc_codex", 0, -1, "고대 서적", Branch.ARCANE, NodeTier.NOTABLE, Material.BOOK, "마력의 흐름을 기록한 고대 마도서입니다.", listOf("주문력 +8%", "쿨타임 -4%")),
        SkillNode("arc_crystal", -1, -1, "수정 공명", Branch.ARCANE, NodeTier.MINOR, Material.AMETHYST_SHARD, "수정 파편이 주위 마력을 끌어모읍니다.", listOf("최대 마나 +20")),
        SkillNode("arc_lapis", 1, -1, "청금석 집중", Branch.ARCANE, NodeTier.MINOR, Material.LAPIS_LAZULI, "마법 부여의 정수가 정신을 맑게 합니다.", listOf("마나 재생 +15%")),
        SkillNode("arc_radiance", 0, -2, "광휘의 가루", Branch.ARCANE, NodeTier.MINOR, Material.GLOWSTONE_DUST, "빛나는 입자가 주문의 치명타 위력을 증폭합니다.", listOf("주문 치명타 피해 +12%")),
        SkillNode("arc_prism", -1, -2, "공허의 파편", Branch.ARCANE, NodeTier.MINOR, Material.ECHO_SHARD, "적의 마법 저항을 꿰뚫는 공명 파편입니다.", listOf("마법 관통 +10%")),
        SkillNode("arc_starfall", 0, -3, "성운 폭발", Branch.ARCANE, NodeTier.KEYSTONE, Material.END_CRYSTAL, "스킬 시전 시 대상 주변에 별빛 충격파를 일으킵니다.", listOf("광역 마법 피해 +24%", "스킬 적중 시 충격파 발동")),

        // South — 수호 (VANGUARD)
        SkillNode("van_shield", 0, 1, "철벽 방패", Branch.VANGUARD, NodeTier.NOTABLE, Material.SHIELD, "전면의 충격을 흡수하는 견고한 방패술입니다.", listOf("방어력 +12%", "넉백 저항 +15%")),
        SkillNode("van_gilded", -1, 1, "황금 판금", Branch.VANGUARD, NodeTier.MINOR, Material.GOLD_INGOT, "강화된 합금이 보호막 효율을 높입니다.", listOf("보호막 흡수량 +10%")),
        SkillNode("van_blade", 1, 1, "반격의 검", Branch.VANGUARD, NodeTier.MINOR, Material.IRON_SWORD, "방어 직후 빈틈을 노려 반격합니다.", listOf("막기 성공 시 반격 피해 +25%")),
        SkillNode("van_plate", 0, 2, "강철 흉갑", Branch.VANGUARD, NodeTier.NOTABLE, Material.IRON_CHESTPLATE, "두꺼운 흉갑으로 치명적인 일격을 버텨냅니다.", listOf("최대 체력 +6", "받는 피해 -6%")),
        SkillNode("van_aegis", -1, 2, "불굴의 투구", Branch.VANGUARD, NodeTier.MINOR, Material.NETHERITE_HELMET, "전장의 충격에도 흔들리지 않는 의지입니다.", listOf("군중 제어 지속시간 -20%")),
        SkillNode("van_bastion", 0, 3, "성채의 심장", Branch.VANGUARD, NodeTier.KEYSTONE, Material.TOTEM_OF_UNDYING, "치명적인 피해를 받으면 불사의 보호막이 발동합니다.", listOf("치명상 1회 방어", "발동 시 체력 30% 회복")),

        // West — 생명 (NATURE)
        SkillNode("nat_sprout", -1, 0, "대지의 싹", Branch.NATURE, NodeTier.MINOR, Material.OAK_SAPLING, "끊임없이 스며드는 자연의 회복력입니다.", listOf("초당 체력 재생 +0.5")),
        SkillNode("nat_bloom", -2, 0, "성장의 가루", Branch.NATURE, NodeTier.MINOR, Material.BONE_MEAL, "모든 치유와 회복 효과를 강화합니다.", listOf("치유 효과 +10%")),
        SkillNode("nat_nectar", -3, 0, "황금 벌집", Branch.NATURE, NodeTier.NOTABLE, Material.HONEYCOMB, "활력이 넘쳐 발걸음과 채집이 빨라집니다.", listOf("이동 속도 +8%", "자원 획득 +12%")),
        SkillNode("nat_amber", -3, -1, "숙성 꿀병", Branch.NATURE, NodeTier.MINOR, Material.HONEY_BOTTLE, "물약과 이로운 효과의 지속시간을 늘립니다.", listOf("물약 지속시간 +20%")),
        SkillNode("nat_feather", -3, 1, "바람의 깃털", Branch.NATURE, NodeTier.MINOR, Material.FEATHER, "가벼운 몸놀림으로 공격과 충격을 피합니다.", listOf("회피율 +8%", "낙하 피해 -30%")),
        SkillNode("nat_shell", -4, 0, "숲의 등껍질", Branch.NATURE, NodeTier.NOTABLE, Material.TURTLE_SCUTE, "고대 거북의 가호로 환경 피해를 줄입니다.", listOf("원소 저항 +15%", "수중 호흡 유지")),
        SkillNode("nat_apple", -4, -1, "황금 사과", Branch.NATURE, NodeTier.MINOR, Material.GOLDEN_APPLE, "전투에서 벗어나면 빠르게 체력을 복구합니다.", listOf("비전투 체력 회복 +40%")),
        SkillNode("nat_nautilus", -4, 1, "심해의 고동", Branch.NATURE, NodeTier.MINOR, Material.NAUTILUS_SHELL, "흐르는 조류처럼 스킬 순환이 빨라집니다.", listOf("재사용 대기시간 -8%")),

        // East — 화염 (PYRO)
        SkillNode("pyr_ember", 1, 0, "화염의 불씨", Branch.PYRO, NodeTier.NOTABLE, Material.BLAZE_POWDER, "무기에 뜨거운 화염의 기운을 두릅니다.", listOf("공격력 +10%", "타격 시 화상 부여")),
        SkillNode("pyr_ash", 2, 0, "검은 부싯돌", Branch.PYRO, NodeTier.MINOR, Material.FLINT, "날카로운 일격으로 급소를 노립니다.", listOf("치명타 확률 +6%")),
        SkillNode("pyr_eye", 3, 0, "엔더의 눈", Branch.PYRO, NodeTier.NOTABLE, Material.ENDER_EYE, "대상의 약점을 꿰뚫어 보고 사거리를 확장합니다.", listOf("치명타 피해 +20%", "공격 사거리 +10%")),
        SkillNode("pyr_redstone", 3, -1, "폭주 회로", Branch.PYRO, NodeTier.MINOR, Material.REDSTONE, "전투 감각이 가속되어 연타 속도가 오릅니다.", listOf("공격 속도 +12%")),
        SkillNode("pyr_elixir", 3, 1, "전투 영약", Branch.PYRO, NodeTier.MINOR, Material.EXPERIENCE_BOTTLE, "적 처치 시 전투 에너지와 경험치를 흡수합니다.", listOf("처치 시 경험치 +15%")),
        SkillNode("pyr_inferno", 4, 0, "화염구 핵심", Branch.PYRO, NodeTier.KEYSTONE, Material.FIRE_CHARGE, "세 번째 공격마다 광역 화염 폭발을 일으킵니다.", listOf("3타마다 화염 폭발", "화염 피해 +25%")),
        SkillNode("pyr_fang", 4, -1, "네더의 칼날", Branch.PYRO, NodeTier.MINOR, Material.NETHERITE_SWORD, "중갑을 가르는 날카로운 네더라이트 검기입니다.", listOf("방어구 관통 +14%")),
        SkillNode("pyr_surge", 4, 1, "용의 숨결", Branch.PYRO, NodeTier.MINOR, Material.DRAGON_BREATH, "꺼지지 않는 불길이 적을 지속적으로 태웁니다.", listOf("화상 지속 피해 +30%")),
    )

    private val nodesById: Map<String, SkillNode> = nodes.associateBy { it.id }

    private val edges: List<Pair<String, String>> = listOf(
        // North
        "core" to "arc_codex",
        "arc_codex" to "arc_crystal",
        "arc_codex" to "arc_lapis",
        "arc_codex" to "arc_radiance",
        "arc_crystal" to "arc_prism",
        "arc_radiance" to "arc_starfall",
        // South
        "core" to "van_shield",
        "van_shield" to "van_gilded",
        "van_shield" to "van_blade",
        "van_shield" to "van_plate",
        "van_gilded" to "van_aegis",
        "van_plate" to "van_bastion",
        // West
        "core" to "nat_sprout",
        "nat_sprout" to "nat_bloom",
        "nat_bloom" to "nat_nectar",
        "nat_nectar" to "nat_amber",
        "nat_nectar" to "nat_feather",
        "nat_nectar" to "nat_shell",
        "nat_shell" to "nat_apple",
        "nat_shell" to "nat_nautilus",
        // East
        "core" to "pyr_ember",
        "pyr_ember" to "pyr_ash",
        "pyr_ash" to "pyr_eye",
        "pyr_eye" to "pyr_redstone",
        "pyr_eye" to "pyr_elixir",
        "pyr_eye" to "pyr_inferno",
        "pyr_inferno" to "pyr_fang",
        "pyr_inferno" to "pyr_surge",
    )

    private val adjacency: Map<String, Set<String>> = buildMap<String, MutableSet<String>> {
        for (node in nodes) {
            put(node.id, linkedSetOf())
        }
        for ((a, b) in edges) {
            getValue(a).add(b)
            getValue(b).add(a)
        }
    }

    private val initialAllocated: Set<String> = setOf(
        "core",
        "arc_codex",
        "arc_crystal",
        "arc_lapis",
        "arc_radiance",
    )

    private fun clampPan(pan: Vec2, zoom: Float): Vec2 {
        val maxOffsetX = 4.5f * GRID_X * zoom + 220f
        val maxOffsetY = 3.5f * GRID_Y * zoom + 180f
        val cx = VIEWPORT_W * 0.5f
        val cy = VIEWPORT_H * 0.5f
        return Vec2.of(
            pan.x().coerceIn(cx - maxOffsetX, cx + maxOffsetX),
            pan.y().coerceIn(cy - maxOffsetY, cy + maxOffsetY),
        )
    }

    private fun canAllocate(nodeId: String, allocated: Set<String>): Boolean {
        if (nodeId in allocated || allocated.size >= MAX_POINTS) return false
        return adjacency[nodeId].orEmpty().any { it in allocated }
    }

    private fun canRefund(nodeId: String, allocated: Set<String>): Boolean {
        if (nodeId !in allocated || nodeId == ROOT_ID) return false
        return isConnectedToRoot(allocated - nodeId)
    }

    private fun isConnectedToRoot(remaining: Set<String>): Boolean {
        if (ROOT_ID !in remaining) return false
        val visited = HashSet<String>(remaining.size)
        val queue = ArrayDeque<String>()
        visited.add(ROOT_ID)
        queue.addLast(ROOT_ID)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            for (next in adjacency[cur].orEmpty()) {
                if (next in remaining && visited.add(next)) {
                    queue.addLast(next)
                }
            }
        }
        return visited.size == remaining.size
    }

    @JvmOverloads
    fun create(headless: Boolean = false): UiApp {
        val defaultPan = Vec2.of(VIEWPORT_W * 0.5f, VIEWPORT_H * 0.5f)
        val panState = mutableState(defaultPan)
        val zoomState = mutableState(1.0f)
        val allocatedState = mutableState(initialAllocated)
        val hoveredNodeState = mutableState<String?>(null)
        val isPanningState = mutableState(false)

        var panStartOffset: Vec2? = null
        var panStartPointer: Vec2? = null

        val canvasBg = Rgba.hex(0x0C0E13, 0.90f)
        val headerBg = Rgba.hex(0x13161E, 0.94f)
        val headerBorder = Rgba.hex(0x3B3E4A, 0.90f)
        val btnBg = Rgba.hex(0x151923, 0.94f)
        val btnHoverBg = Rgba.hex(0x23293A, 0.96f)
        val activeGold = Rgba.hex(0xE8D59B)
        val activeEdgeColor = Rgba.hex(0xD8C58E, 0.95f)
        val inactiveEdgeColor = Rgba.hex(0x2B303C, 0.90f)

        return uiApp("velia-skill-tree-demo") {
            viewport = Viewport(VIEWPORT_W, VIEWPORT_H, 0f)
            backdrop {
                blurRadius = 8f
                vignetteStrength = 0.80f
                fadeTicks = 4
            }
            input {
                closeOnSneak = true
                lockMovement = true
                hideFirstPersonHand = true
                dragUsesItemUsePacket = true
                dragThresholdPx = 4f
            }
            root {
                val pan = watch(panState)
                val zoom = watch(zoomState)
                val allocated = watch(allocatedState)
                val hoveredId = watch(hoveredNodeState)
                val isPanning = watch(isPanningState)

                box(
                    key = "skill-root",
                    modifier = fillModifier(),
                ) {
                    // Full-screen interactive pan & zoom canvas
                    box(
                        key = "skill-canvas",
                        modifier = modifier {
                            fillSize()
                            background(canvasBg)
                            overflow(Overflow.HIDDEN)
                            onDragStart { e ->
                                panStartOffset = panState.get()
                                panStartPointer = e.startScreenPosition()
                                isPanningState.set(true)
                                hoveredNodeState.set(null)
                                e.session().setPointerCapture(e.currentTarget())
                            }
                            onDragMove { e ->
                                val basePan = panStartOffset ?: return@onDragMove
                                val startPtr = panStartPointer ?: return@onDragMove
                                val nextPan = clampPan(basePan.add(e.screenPosition().sub(startPtr)), zoomState.get())
                                panState.set(nextPan)
                            }
                            onDragEnd { e ->
                                panStartOffset = null
                                panStartPointer = null
                                isPanningState.set(false)
                                e.session().releasePointerCapture()
                            }
                            onPointerUp { e ->
                                if (panStartPointer != null || isPanningState.get()) {
                                    panStartOffset = null
                                    panStartPointer = null
                                    isPanningState.set(false)
                                    e.session().releasePointerCapture()
                                }
                            }
                            onWheel { e ->
                                e.preventDefault()
                                val oldZoom = zoomState.get()
                                val steps = e.deltaY().coerceIn(-4f, 4f)
                                val newZoom = (oldZoom * 1.14.pow(steps.toDouble()).toFloat()).coerceIn(MIN_ZOOM, MAX_ZOOM)
                                if (abs(newZoom - oldZoom) > 0.0001f) {
                                    val cursor = e.screenPosition()
                                    val oldPan = panState.get()
                                    val worldX = (cursor.x() - oldPan.x()) / oldZoom
                                    val worldY = (cursor.y() - oldPan.y()) / oldZoom
                                    val nextPan = clampPan(
                                        Vec2.of(cursor.x() - worldX * newZoom, cursor.y() - worldY * newZoom),
                                        newZoom,
                                    )
                                    zoomState.set(newZoom)
                                    panState.set(nextPan)
                                }
                            }
                        },
                    ) {
                        // 1. Orthogonal edges rendered beneath nodes and clamped to viewport
                        for ((fromId, toId) in edges) {
                            val from = nodesById.getValue(fromId)
                            val to = nodesById.getValue(toId)
                            val x1 = pan.x() + from.worldX * zoom
                            val y1 = pan.y() + from.worldY * zoom
                            val x2 = pan.x() + to.worldX * zoom
                            val y2 = pan.y() + to.worldY * zoom

                            val bothAllocated = fromId in allocated && toId in allocated
                            val eitherAllocated = fromId in allocated || toId in allocated
                            val thick = (if (bothAllocated) 3.0f else 2.0f) * zoom.coerceIn(0.6f, 1.4f)
                            val edgeColor = when {
                                bothAllocated -> activeEdgeColor
                                eitherAllocated -> Rgba.hex(0x4D5364, 0.90f)
                                else -> inactiveEdgeColor
                            }

                            if (abs(y1 - y2) < 0.01f) {
                                if (y1 < -thick || y1 > VIEWPORT_H + thick || max(x1, x2) < 0f || min(x1, x2) > VIEWPORT_W) {
                                    continue
                                }
                                val left = min(x1, x2).coerceIn(0f, VIEWPORT_W)
                                val right = max(x1, x2).coerceIn(0f, VIEWPORT_W)
                                val width = right - left
                                if (width <= 0.5f) continue
                                box(
                                    key = "edge-$fromId-$toId",
                                    modifier = modifier {
                                        absolute(left, y1 - thick * 0.5f)
                                        size(width, thick)
                                        background(edgeColor)
                                        pointerEvents(PointerEvents.NONE)
                                    },
                                )
                            } else {
                                if (x1 < -thick || x1 > VIEWPORT_W + thick || max(y1, y2) < 0f || min(y1, y2) > VIEWPORT_H) {
                                    continue
                                }
                                val top = min(y1, y2).coerceIn(0f, VIEWPORT_H)
                                val bottom = max(y1, y2).coerceIn(0f, VIEWPORT_H)
                                val height = bottom - top
                                if (height <= 0.5f) continue
                                box(
                                    key = "edge-$fromId-$toId",
                                    modifier = modifier {
                                        absolute(x1 - thick * 0.5f, top)
                                        size(thick, height)
                                        background(edgeColor)
                                        pointerEvents(PointerEvents.NONE)
                                    },
                                )
                            }
                        }

                        // 2. Skill nodes culled outside viewport
                        for (node in nodes) {
                            val cx = pan.x() + node.worldX * zoom
                            val cy = pan.y() + node.worldY * zoom
                            val size = node.tier.baseSize * zoom
                            val half = size * 0.5f
                            if (cx + half < -16f || cx - half > VIEWPORT_W + 16f || cy + half < -16f || cy - half > VIEWPORT_H + 16f) {
                                continue
                            }

                            val isAllocated = node.id in allocated
                            val isAvailable = canAllocate(node.id, allocated)
                            val nodeBg = when {
                                isAllocated -> Rgba.hex(0x1B1A16, 0.96f)
                                isAvailable -> Rgba.hex(0x171B24, 0.94f)
                                else -> Rgba.hex(0x101319, 0.90f)
                            }
                            val nodeHoverBg = when {
                                isAllocated -> Rgba.hex(0x28251C, 0.98f)
                                isAvailable -> Rgba.hex(0x222938, 0.98f)
                                else -> Rgba.hex(0x171C26, 0.94f)
                            }
                            val borderWidth = (when {
                                isAllocated -> 2.4f
                                isAvailable -> 1.6f
                                else -> 1.2f
                            } * zoom).coerceIn(1f, 3.6f)
                            val borderColor = when {
                                isAllocated -> activeGold
                                isAvailable -> node.branch.color.withAlpha(0.75f)
                                else -> Rgba.hex(0x323744, 0.85f)
                            }
                            val cornerRadius = (8f * zoom).coerceIn(4f, 14f)
                            val iconSize = size * 0.58f

                            box(
                                key = "node-${node.id}",
                                justify = JustifyContent.CENTER,
                                align = AlignItems.CENTER,
                                modifier = modifier {
                                    absolute(cx - half, cy - half)
                                    size(size, size)
                                    rounded(cornerRadius)
                                    background(nodeBg)
                                    border(borderWidth, borderColor)
                                    hovered {
                                        background(nodeHoverBg)
                                        border(borderWidth + 0.6f, if (isAllocated) Rgba.hex(0xFFF0BE) else node.branch.color)
                                    }
                                    transition(
                                        AnimationSpec.tween(3, Easing.EASE_OUT_QUAD),
                                        TransitionProperty.BACKGROUND,
                                        TransitionProperty.BORDER,
                                    )
                                    onPointerEnter {
                                        if (!isPanningState.get()) {
                                            hoveredNodeState.set(node.id)
                                        }
                                    }
                                    onPointerLeave {
                                        if (hoveredNodeState.get() == node.id) {
                                            hoveredNodeState.set(null)
                                        }
                                    }
                                    onClick {
                                        val cur = allocatedState.get()
                                        if (canAllocate(node.id, cur)) {
                                            allocatedState.set(cur + node.id)
                                        } else if (canRefund(node.id, cur)) {
                                            allocatedState.set(cur - node.id)
                                        }
                                    }
                                },
                            ) {
                                if (headless) {
                                    box(
                                        modifier = modifier {
                                            size(iconSize, iconSize)
                                            rounded(4f)
                                            background(node.branch.color.withAlpha(if (isAllocated) 0.85f else 0.35f))
                                            pointerEvents(PointerEvents.NONE)
                                        },
                                    )
                                } else {
                                    itemIcon(
                                        node.material,
                                        modifier = modifier {
                                            size(iconSize, iconSize)
                                            pointerEvents(PointerEvents.NONE)
                                        },
                                    )
                                }
                            }
                        }
                    }

                    // 3. Floating HUD overlay
                    overlayPortal(layer = 10, key = "skill-hud-portal") {
                        box(
                            modifier = modifier {
                                size(VIEWPORT_W, VIEWPORT_H)
                                pointerEvents(PointerEvents.NONE)
                            },
                        ) {
                            // Top-center title card
                            box(
                                key = "skill-header",
                                justify = JustifyContent.CENTER,
                                align = AlignItems.CENTER,
                                modifier = modifier {
                                    absolute((VIEWPORT_W - 440f) * 0.5f, 20f)
                                    size(440f, 84f)
                                    rounded(10f)
                                    background(headerBg)
                                    border(1.5f, headerBorder)
                                    pointerEvents(PointerEvents.NONE)
                                },
                            ) {
                                column(
                                    modifier = modifier { pointerEvents(PointerEvents.NONE) },
                                    justify = JustifyContent.CENTER,
                                    align = AlignItems.CENTER,
                                    gap = 4f,
                                ) {
                                    text(
                                        Component.text("스킬 트리", NamedTextColor.WHITE, TextDecoration.BOLD),
                                        key = "skill-title",
                                        fontSize = 24f,
                                        align = TextAlign.CENTER,
                                        modifier = modifier { pointerEvents(PointerEvents.NONE) },
                                    )
                                    text(
                                        Component.text("${allocated.size} / $MAX_POINTS 포인트 투자됨", NamedTextColor.GOLD),
                                        key = "skill-points",
                                        fontSize = 13f,
                                        color = Rgba.hex(0xD8B86A),
                                        align = TextAlign.CENTER,
                                        modifier = modifier { pointerEvents(PointerEvents.NONE) },
                                    )
                                }
                            }

                            // Top-right controls
                            row(
                                modifier = modifier {
                                    absolute(VIEWPORT_W - 356f, 26f)
                                    pointerEvents(PointerEvents.NONE)
                                },
                                gap = 10f,
                            ) {
                                hudButton(
                                    key = "btn-recenter",
                                    label = "중앙",
                                    width = 96f,
                                    bg = btnBg,
                                    hoverBg = btnHoverBg,
                                    border = headerBorder,
                                ) {
                                    panState.set(defaultPan)
                                    zoomState.set(1.0f)
                                }
                                hudButton(
                                    key = "btn-reset",
                                    label = "초기화",
                                    width = 106f,
                                    bg = btnBg,
                                    hoverBg = btnHoverBg,
                                    border = headerBorder,
                                ) {
                                    allocatedState.set(setOf(ROOT_ID))
                                }
                                hudButton(
                                    key = "btn-close",
                                    label = "닫기",
                                    width = 106f,
                                    bg = btnBg,
                                    hoverBg = Rgba.hex(0x3B1D24, 0.96f),
                                    border = headerBorder,
                                ) { session ->
                                    session.close()
                                }
                            }

                            // Bottom-center controls & zoom indicator
                            box(
                                key = "skill-hint",
                                justify = JustifyContent.CENTER,
                                align = AlignItems.CENTER,
                                modifier = modifier {
                                    absolute((VIEWPORT_W - 680f) * 0.5f, VIEWPORT_H - 64f)
                                    size(680f, 42f)
                                    rounded(8f)
                                    background(headerBg)
                                    border(1.2f, headerBorder)
                                    pointerEvents(PointerEvents.NONE)
                                },
                            ) {
                                text(
                                    Component.text(
                                        "드래그로 트리 이동  ·  스크롤로 확대/축소  ·  클릭으로 스킬 투자   |   ${(zoom * 100f).roundToInt()}%",
                                        NamedTextColor.GRAY,
                                    ),
                                    key = "skill-hint-text",
                                    fontSize = 12f,
                                    align = TextAlign.CENTER,
                                    modifier = modifier { pointerEvents(PointerEvents.NONE) },
                                )
                            }
                        }
                    }

                    // 4. Hovered skill tooltip overlay
                    val hoveredNode = if (!isPanning) hoveredId?.let { nodesById[it] } else null
                    if (hoveredNode != null) {
                        val cx = pan.x() + hoveredNode.worldX * zoom
                        val cy = pan.y() + hoveredNode.worldY * zoom
                        val half = hoveredNode.tier.baseSize * zoom * 0.5f
                        var tx = cx + half + 16f
                        if (tx + 320f > VIEWPORT_W - 20f) {
                            tx = (cx - half - 336f).coerceAtLeast(20f)
                        }
                        val ty = (cy - 20f).coerceIn(116f, VIEWPORT_H - 220f)

                        val isAllocated = hoveredNode.id in allocated
                        val isAllocatable = canAllocate(hoveredNode.id, allocated)
                        val isRefundable = canRefund(hoveredNode.id, allocated)
                        val statusText = when {
                            isAllocated -> "투자됨"
                            isAllocatable -> "투자 가능"
                            else -> "잠김"
                        }
                        val statusColor = when {
                            isAllocated -> activeGold
                            isAllocatable -> hoveredNode.branch.color
                            else -> Rgba.hex(0x7E8799)
                        }
                        val actionHint = when {
                            isAllocated && hoveredNode.id == ROOT_ID -> "기점 노드 (회수 불가)"
                            isRefundable -> "클릭하여 포인트 회수"
                            isAllocated -> "연결된 하위 노드를 먼저 회수하세요"
                            isAllocatable -> "클릭하여 포인트 투자"
                            allocated.size >= MAX_POINTS -> "최대 포인트($MAX_POINTS)에 도달했습니다"
                            else -> "인접한 노드를 먼저 투자하세요"
                        }

                        overlayPortal(layer = 20, key = "skill-tooltip-portal") {
                            box(
                                modifier = modifier {
                                    size(VIEWPORT_W, VIEWPORT_H)
                                    pointerEvents(PointerEvents.NONE)
                                },
                            ) {
                                box(
                                    key = "skill-tooltip",
                                    modifier = modifier {
                                        absolute(tx, ty)
                                        width(320.px)
                                        padding(14f)
                                        rounded(10f)
                                        background(Rgba.hex(0x0D1017, 0.96f))
                                        border(1.5f, statusColor)
                                        pointerEvents(PointerEvents.NONE)
                                    },
                                ) {
                                    column(
                                        modifier = modifier {
                                            fillWidth()
                                            pointerEvents(PointerEvents.NONE)
                                        },
                                        gap = 6f,
                                    ) {
                                        row(
                                            modifier = modifier {
                                                fillWidth()
                                                pointerEvents(PointerEvents.NONE)
                                            },
                                            justify = JustifyContent.SPACE_BETWEEN,
                                            align = AlignItems.CENTER,
                                        ) {
                                            text(
                                                Component.text(hoveredNode.title, NamedTextColor.WHITE, TextDecoration.BOLD),
                                                fontSize = 16f,
                                                modifier = modifier { pointerEvents(PointerEvents.NONE) },
                                            )
                                            text(
                                                statusText,
                                                fontSize = 12f,
                                                color = statusColor,
                                                modifier = modifier { pointerEvents(PointerEvents.NONE) },
                                            )
                                        }
                                        text(
                                            "${hoveredNode.branch.label} · ${hoveredNode.tier.label}",
                                            fontSize = 11f,
                                            color = hoveredNode.branch.color,
                                            modifier = modifier { pointerEvents(PointerEvents.NONE) },
                                        )
                                        text(
                                            hoveredNode.description,
                                            fontSize = 12f,
                                            color = Rgba.hex(0xB8C0D0),
                                            modifier = modifier { pointerEvents(PointerEvents.NONE) },
                                        )
                                        box(
                                            modifier = modifier {
                                                fillWidth()
                                                height(1.px)
                                                background(Rgba.hex(0x2A303E, 0.85f))
                                                pointerEvents(PointerEvents.NONE)
                                            },
                                        )
                                        for (stat in hoveredNode.stats) {
                                            text(
                                                "+ $stat",
                                                fontSize = 12f,
                                                color = Rgba.hex(0x9BE09E),
                                                modifier = modifier { pointerEvents(PointerEvents.NONE) },
                                            )
                                        }
                                        text(
                                            actionHint,
                                            fontSize = 11f,
                                            color = Rgba.hex(0x8892A6),
                                            modifier = modifier { pointerEvents(PointerEvents.NONE) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun io.github.bindglam.velia.dsl.ElementScope.hudButton(
        key: String,
        label: String,
        width: Float,
        bg: Rgba,
        hoverBg: Rgba,
        border: Rgba,
        onAction: (io.github.bindglam.velia.runtime.UiSession) -> Unit,
    ) {
        box(
            key = key,
            justify = JustifyContent.CENTER,
            align = AlignItems.CENTER,
            modifier = modifier {
                size(width, 42f)
                rounded(8f)
                background(bg)
                border(1.2f, border)
                hovered {
                    background(hoverBg)
                    border(1.5f, Rgba.hex(0xE8D59B, 0.85f))
                }
                transition(
                    AnimationSpec.tween(3, Easing.EASE_OUT_QUAD),
                    TransitionProperty.BACKGROUND,
                    TransitionProperty.BORDER,
                )
                onClick { e -> onAction(e.session()) }
            },
        ) {
            text(
                Component.text(label, NamedTextColor.WHITE, TextDecoration.BOLD),
                fontSize = 13f,
                align = TextAlign.CENTER,
                modifier = modifier { pointerEvents(PointerEvents.NONE) },
            )
        }
    }
}
