package io.github.bindglam.velia.demo

import io.github.bindglam.velia.animation.AnimationSpec
import io.github.bindglam.velia.animation.Easing
import io.github.bindglam.velia.animation.Transition
import io.github.bindglam.velia.animation.TransitionProperty
import io.github.bindglam.velia.event.CloseReason
import io.github.bindglam.velia.geometry.Insets
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Size2D
import io.github.bindglam.velia.geometry.Transform2D
import io.github.bindglam.velia.geometry.Transform3D
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.layout.BoxConstraints
import io.github.bindglam.velia.layout.LayoutNode
import io.github.bindglam.velia.layout.LayoutPolicy
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.reactive.Derived
import io.github.bindglam.velia.reactive.State
import io.github.bindglam.velia.runtime.BackdropConfig
import io.github.bindglam.velia.runtime.InputConfig
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.runtime.UiSession
import io.github.bindglam.velia.style.AlignItems
import io.github.bindglam.velia.style.Border
import io.github.bindglam.velia.style.CornerRadius
import io.github.bindglam.velia.style.InteractionState
import io.github.bindglam.velia.style.JustifyContent
import io.github.bindglam.velia.style.Length
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.OutlineStyle
import io.github.bindglam.velia.style.PointerEvents
import io.github.bindglam.velia.style.ScrollbarStyle
import io.github.bindglam.velia.style.Style
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.BuildContext
import io.github.bindglam.velia.ui.Callout
import io.github.bindglam.velia.ui.Element
import io.github.bindglam.velia.ui.EmptyElement
import io.github.bindglam.velia.ui.Flex
import io.github.bindglam.velia.ui.ItemIcon
import io.github.bindglam.velia.ui.Model3D
import io.github.bindglam.velia.ui.ModelPart
import io.github.bindglam.velia.ui.OverlayHandle
import io.github.bindglam.velia.ui.OverlayPortal
import io.github.bindglam.velia.ui.ProjectedAnchor
import io.github.bindglam.velia.ui.ScrollArea
import io.github.bindglam.velia.ui.Stack
import io.github.bindglam.velia.ui.Text
import io.github.bindglam.velia.ui.View
import io.github.bindglam.velia.ui.ViewElement
import io.papermc.paper.datacomponent.DataComponentTypes
import net.kyori.adventure.key.Key
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * High-polish RPG guild shop demo ("발할라 길드 상점") featuring dual currencies, rarity tiers,
 * timed discounts, a 2-column ShopGridLayoutPolicy catalog, interactive 3D hologram preview with
 * spec Callouts, spring-animated stat bars, slide-in cart drawer, checkout confirmation modal,
 * and real Paper 26.4 item delivery + Adventure UI sounds when running in-game.
 */
object ShopDemoApp {

    private const val SHELL_WIDTH = 1600f
    private const val SHELL_HEIGHT = 860f
    private const val HEADER_HEIGHT = 66f
    private const val BODY_HEIGHT = 780f
    private const val CATALOG_WIDTH = 960f
    private const val DETAIL_WIDTH = 624f
    private const val CARD_HEIGHT = 132f

    private enum class ShopCategory(val id: String, val label: String) {
        WEAPON("weapon", "무기"),
        ARMOR("armor", "방어구"),
        CONSUMABLE("consumable", "소모품"),
        RELIC("relic", "특수 유물"),
    }

    private enum class Rarity(
        val label: String,
        val rank: Int,
        val color: Rgba,
        val glowColor: Rgba,
        val textColor: NamedTextColor,
    ) {
        COMMON("일반", 1, Rgba.hex(0x94A3B8), Rgba.hex(0x64748B, 0.30f), NamedTextColor.GRAY),
        RARE("희귀", 2, Rgba.hex(0x38BDF8), Rgba.hex(0x0EA5E9, 0.42f), NamedTextColor.AQUA),
        EPIC("영웅", 3, Rgba.hex(0xC084FC), Rgba.hex(0xA855F7, 0.48f), NamedTextColor.LIGHT_PURPLE),
        LEGENDARY("전설", 4, Rgba.hex(0xF5B942), Rgba.hex(0xF59E0B, 0.56f), NamedTextColor.GOLD),
    }

    private enum class Currency(
        val symbol: String,
        val textColor: NamedTextColor,
    ) {
        GOLD("G", NamedTextColor.GOLD),
        CRYSTAL("◆", NamedTextColor.AQUA),
    }

    private enum class SortMode(val id: String, val label: String) {
        FEATURED("featured", "추천순"),
        PRICE_ASC("price-asc", "낮은 가격"),
        PRICE_DESC("price-desc", "높은 가격"),
        RARITY("rarity", "희귀도순"),
    }

    private data class ShopItem(
        val id: String,
        val name: String,
        val category: ShopCategory,
        val rarity: Rarity,
        val currency: Currency,
        val basePrice: Int,
        val discountPct: Int,
        val initialStock: Int,
        val material: Material,
        val companionMaterial: Material,
        val description: String,
        val itemSpecNote: String,
        val companionNote: String,
        val stat1Label: String,
        val stat1: Int,
        val stat2Label: String,
        val stat2: Int,
        val stat3Label: String,
        val stat3: Int,
    ) {
        val finalPrice: Int
            get() = (basePrice * (100 - discountPct) / 100.0).roundToInt()

        val savingsPerUnit: Int
            get() = basePrice - finalPrice
    }

    private data class CartSummary(
        val totalUnits: Int,
        val totalGold: Int,
        val totalCrystal: Int,
        val totalGoldSavings: Int,
        val totalCrystalSavings: Int,
    )

    private sealed interface CheckoutRequest {
        data class Single(val itemId: String, val qty: Int) : CheckoutRequest
        data object Cart : CheckoutRequest
    }

    private class ShopGridLayoutPolicy(
        private val columns: Int = 2,
        private val gap: Float = 12f,
        private val cardHeight: Float = CARD_HEIGHT,
    ) : LayoutPolicy {
        override fun layout(container: LayoutNode, constraints: BoxConstraints): Size2D {
            val availW = if (constraints.hasBoundedWidth()) constraints.maxWidth() else 912f
            val children = container.children()
            val cardW = max(120f, (availW - gap * (columns - 1)) / columns)
            val cardConstraint = BoxConstraints.tight(cardW, cardHeight)

            for (i in children.indices) {
                val child = children[i]
                child.measure(cardConstraint)
                val col = i % columns
                val row = i / columns
                child.place(col * (cardW + gap), row * (cardHeight + gap))
            }

            val rows = if (children.isEmpty()) 0 else ceil(children.size / columns.toDouble()).toInt()
            val totalH = if (rows == 0) 0f else rows * cardHeight + (rows - 1) * gap
            return constraints.constrain(Size2D.of(availW, totalH))
        }
    }

    fun create(headless: Boolean = false): UiApp {
        val items = buildCatalog()
        val itemsById = items.associateBy { it.id }

        val goldBalance = State.mutable(6500)
        val crystalBalance = State.mutable(180)
        val stockMap = State.mutable(items.associate { it.id to it.initialStock })
        val cartMap = State.mutable<Map<String, Int>>(emptyMap())

        val selectedCategory = State.mutable<ShopCategory?>(null)
        val saleOnly = State.mutable(false)
        val sortMode = State.mutable(SortMode.FEATURED)
        val scrollOffset = State.mutable(0f)
        val cartScrollOffset = State.mutable(0f)

        val selectedItemId = State.mutable(items.first().id)
        val selectedQty = State.mutable(1)
        val cartDrawerOpen = State.mutable(false)
        val checkoutRequest = State.mutable<CheckoutRequest?>(null)

        val tickCount = State.mutable(0L)
        val orbitAngleRad = State.mutable(0f)
        val hoveredPart = State.mutable<String?>(null)
        val celebrationTicks = State.mutable(0)
        val resetEpoch = State.mutable(0)

        var overlayContext: BuildContext? = null
        var toastHandle: OverlayHandle? = null
        var toastTicksRemaining = 0

        val cartSummary: State<CartSummary> = State.derived(
            {
                val cart = cartMap.get()
                var units = 0
                var gold = 0
                var crystal = 0
                var goldSave = 0
                var crystalSave = 0
                for ((id, qty) in cart) {
                    val item = itemsById[id] ?: continue
                    if (qty <= 0) continue
                    units += qty
                    if (item.currency == Currency.GOLD) {
                        gold += item.finalPrice * qty
                        goldSave += item.savingsPerUnit * qty
                    } else {
                        crystal += item.finalPrice * qty
                        crystalSave += item.savingsPerUnit * qty
                    }
                }
                CartSummary(units, gold, crystal, goldSave, crystalSave)
            },
            cartMap,
        )

        val panelBg = Rgba.hex(0x111829, 0.90f)
        val cardBg = Rgba.hex(0x18223A, 0.80f)
        val cardHover = Rgba.hex(0x233256, 0.94f)
        val panelBorderColor = Rgba.hex(0x2D3E66, 0.82f)
        val goldAccent = Rgba.hex(0xF5B942)
        val crystalAccent = Rgba.hex(0x38BDF8)
        val roseAccent = Rgba.hex(0xFB7185)
        val emeraldAccent = Rgba.hex(0x4ADE80)
        val scrollbarStyle = ScrollbarStyle.builder()
            .width(6f)
            .thumbColor(goldAccent.withAlpha(0.55f))
            .thumbHoverColor(goldAccent.withAlpha(0.85f))
            .thumbDragColor(Rgba.hex(0xFDE68A))
            .build()

        fun playUiSound(session: UiSession?, soundKey: String, pitch: Float = 1f, volume: Float = 0.7f) {
            if (headless || session == null) return
            session.runSync {
                session.player().playSound(Sound.sound(Key.key("minecraft", soundKey), Sound.Source.UI, volume, pitch))
            }
        }

        fun pushToast(message: String, accentColor: Rgba) {
            toastHandle?.dispose()
            toastHandle = null
            val hostCtx = overlayContext ?: return
            val toastElem = Stack.builder()
                .justify(JustifyContent.CENTER)
                .align(AlignItems.END)
                .modifier(
                    Modifier.fill()
                        .padding(Insets.of(0f, 0f, 24f, 0f))
                        .pointerEvents(PointerEvents.NONE),
                )
                .child(
                    Box.builder()
                        .key("shop-toast")
                        .modifier(
                            Modifier.empty()
                                .padding(Insets.symmetric(10f, 18f))
                                .rounded(10f)
                                .background(Rgba.hex(0x090F1D, 0.95f))
                                .border(Border.of(1.5f, accentColor))
                                .pointerEvents(PointerEvents.NONE),
                        )
                        .child(
                            Text.of(Component.text(message, NamedTextColor.WHITE, TextDecoration.BOLD))
                                .key("shop-toast-text")
                                .fontSize(13f)
                                .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                        )
                        .build(),
                )
                .build()
            toastHandle = hostCtx.showOverlay(toastElem)
            toastTicksRemaining = 45
        }

        fun createProductItemStack(item: ShopItem, amount: Int): ItemStack {
            val stack = ItemStack.of(item.material, amount)
            stack.setData(
                DataComponentTypes.CUSTOM_NAME,
                Component.text(item.name, item.rarity.textColor, TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false),
            )
            if (item.rarity == Rarity.LEGENDARY) {
                stack.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true)
            }
            return stack
        }

        fun deliverPurchasedItems(session: UiSession, lines: List<Pair<ShopItem, Int>>) {
            if (headless) return
            val snapshot = lines.toList()
            session.runSync {
                val player = session.player()
                for ((item, qty) in snapshot) {
                    var remaining = qty
                    val maxStack = item.material.maxStackSize.coerceAtLeast(1)
                    while (remaining > 0) {
                        val chunk = remaining.coerceAtMost(maxStack)
                        val stack = createProductItemStack(item, chunk)
                        val overflow = player.inventory.addItem(stack)
                        for (leftover in overflow.values) {
                            player.world.dropItemNaturally(player.location, leftover)
                        }
                        remaining -= chunk
                    }
                }
            }
        }

        fun addToCart(session: UiSession?, item: ShopItem, addQty: Int) {
            val stock = stockMap.get()[item.id] ?: 0
            if (stock <= 0) {
                playUiSound(session, "entity.villager.no", 1f)
                pushToast("${item.name} 상품이 품절되었습니다.", roseAccent)
                return
            }
            val currentCart = cartMap.get()
            val curQty = currentCart[item.id] ?: 0
            val nextQty = (curQty + addQty).coerceAtMost(stock)
            if (nextQty == curQty) {
                playUiSound(session, "entity.villager.no", 1f)
                pushToast("${item.name} 최대 재고(${stock}개)가 이미 담겨 있습니다.", goldAccent)
                return
            }
            val nextMap = currentCart.toMutableMap()
            nextMap[item.id] = nextQty
            cartMap.set(nextMap.toMap())
            playUiSound(session, "entity.item.pickup", 1.2f)
            pushToast("${item.name} ${nextQty - curQty}개를 장바구니에 담았습니다.", goldAccent)
        }

        fun canAfford(goldCost: Int, crystalCost: Int): Boolean =
            goldBalance.get() >= goldCost && crystalBalance.get() >= crystalCost

        fun resolveCheckoutLines(req: CheckoutRequest): List<Pair<ShopItem, Int>> {
            val stocks = stockMap.get()
            return when (req) {
                is CheckoutRequest.Single -> {
                    val item = itemsById[req.itemId] ?: return emptyList()
                    val avail = stocks[item.id] ?: 0
                    val qty = req.qty.coerceIn(0, avail)
                    if (qty <= 0) emptyList() else listOf(item to qty)
                }
                is CheckoutRequest.Cart -> {
                    cartMap.get().entries.mapNotNull { (id, qty) ->
                        val item = itemsById[id] ?: return@mapNotNull null
                        val avail = stocks[id] ?: 0
                        val validQty = qty.coerceIn(0, avail)
                        if (validQty <= 0) null else item to validQty
                    }
                }
            }
        }

        fun openCheckout(session: UiSession?, req: CheckoutRequest) {
            val lines = resolveCheckoutLines(req)
            if (lines.isEmpty()) {
                playUiSound(session, "entity.villager.no", 1f)
                pushToast("구매 가능한 재고가 없습니다.", roseAccent)
                return
            }
            var goldCost = 0
            var crystalCost = 0
            for ((item, qty) in lines) {
                if (item.currency == Currency.GOLD) goldCost += item.finalPrice * qty
                else crystalCost += item.finalPrice * qty
            }
            if (!canAfford(goldCost, crystalCost)) {
                playUiSound(session, "entity.villager.no", 0.9f)
                val shortageMsg = if (goldBalance.get() < goldCost) {
                    "골드가 ${formatNum(goldCost - goldBalance.get())} G 부족합니다."
                } else {
                    "크리스탈이 ${formatNum(crystalCost - crystalBalance.get())} ◆ 부족합니다."
                }
                pushToast(shortageMsg, roseAccent)
                return
            }
            playUiSound(session, "ui.button.click", 1.1f)
            checkoutRequest.set(req)
        }

        fun confirmCheckout(session: UiSession) {
            val req = checkoutRequest.get() ?: return
            val lines = resolveCheckoutLines(req)
            if (lines.isEmpty()) {
                checkoutRequest.set(null)
                pushToast("재고가 소진되어 결제를 취소했습니다.", roseAccent)
                return
            }
            var goldCost = 0
            var crystalCost = 0
            for ((item, qty) in lines) {
                if (item.currency == Currency.GOLD) goldCost += item.finalPrice * qty
                else crystalCost += item.finalPrice * qty
            }
            if (!canAfford(goldCost, crystalCost)) {
                checkoutRequest.set(null)
                playUiSound(session, "entity.villager.no", 0.9f)
                pushToast("잔액이 부족합니다.", roseAccent)
                return
            }

            goldBalance.set(goldBalance.get() - goldCost)
            crystalBalance.set(crystalBalance.get() - crystalCost)

            val nextStocks = stockMap.get().toMutableMap()
            for ((item, qty) in lines) {
                nextStocks[item.id] = ((nextStocks[item.id] ?: 0) - qty).coerceAtLeast(0)
            }
            stockMap.set(nextStocks.toMap())

            if (req is CheckoutRequest.Cart) {
                cartMap.set(emptyMap())
                cartDrawerOpen.set(false)
            } else {
                // Clamp cart quantities to remaining stock after single purchase
                val nextCart = cartMap.get().toMutableMap()
                val iterator = nextCart.entries.iterator()
                while (iterator.hasNext()) {
                    val entry = iterator.next()
                    val rem = nextStocks[entry.key] ?: 0
                    if (rem <= 0) {
                        iterator.remove()
                    } else if (entry.value > rem) {
                        entry.setValue(rem)
                    }
                }
                cartMap.set(nextCart.toMap())
            }

            val currentItem = itemsById[selectedItemId.get()]
            if (currentItem != null) {
                val rem = nextStocks[currentItem.id] ?: 0
                selectedQty.set(if (rem <= 0) 0 else selectedQty.get().coerceIn(1, rem))
            }

            checkoutRequest.set(null)
            celebrationTicks.set(35)
            deliverPurchasedItems(session, lines)
            playUiSound(session, "entity.player.levelup", 1.15f, 0.85f)

            val summaryMsg = if (lines.size == 1) {
                val (item, qty) = lines.first()
                "구매 완료! ${item.name} ×${qty} 지급됨"
            } else {
                val totalCount = lines.sumOf { it.second }
                "일괄 구매 완료! 상품 ${lines.size}종 (총 ${totalCount}개) 지급됨"
            }
            pushToast(summaryMsg, goldAccent)
        }

        // Isolated 20 TPS 3D item preview
        val previewView = View { ctx ->
            val t = ctx.watch(tickCount)
            val angle = ctx.watch(orbitAngleRad)
            val itemId = ctx.watch(selectedItemId)
            val celeb = ctx.watch(celebrationTicks)
            val epoch = ctx.watch(resetEpoch)

            val item = itemsById[itemId] ?: items.first()
            val celebrating = celeb > 0
            val pulse = 1f + 0.05f * sin(t * 0.2).toFloat() + (if (celebrating) 0.10f else 0f)
            val glowColor = if (celebrating) goldAccent.withAlpha(0.65f) else item.rarity.glowColor

            fun buildPreviewPart(
                partId: String,
                mat: Material,
                translation: Vec3,
                rotation: Vec3,
                scale: Vec3,
                hitbox: Vec3,
                hoverColor: Rgba,
            ): ModelPart {
                val builder = ModelPart.builder(partId)
                if (headless) {
                    builder.model(Key.key("minecraft", mat.key.key))
                } else {
                    builder.item(ItemStack.of(mat))
                }
                return builder
                    .localTransform(Transform3D(translation, rotation, scale))
                    .hitbox(hitbox, Vec3.ZERO)
                    .normalOutline(if (celebrating) OutlineStyle.of(goldAccent, 2.5f) else OutlineStyle.NONE)
                    .hoverOutline(OutlineStyle.of(hoverColor, 2.5f))
                    .onHoverEnter { hoveredPart.set(partId) }
                    .onHoverExit { if (hoveredPart.get() == partId) hoveredPart.set(null) }
                    .build()
            }

            val model = Model3D.builder()
                .key("shop-model-${item.id}-$epoch")
                .modifier(Modifier.fill())
                .dragToRotate(true)
                .spinVelocity(Vec3.of(0f, if (celebrating) 5.5f else 1.5f, 0f))
                .ambientGlow(glowColor, if (celebrating) 44f else 36f)
                .part(
                    buildPreviewPart(
                        partId = "item",
                        mat = item.material,
                        translation = Vec3.of(0f, 0.05f * sin(t * 0.2).toFloat(), 0f),
                        rotation = Vec3.ZERO,
                        scale = Vec3.of(1.15f * pulse, 1.15f * pulse, 1.15f * pulse),
                        hitbox = Vec3.of(1.2f, 1.2f, 1.2f),
                        hoverColor = item.rarity.color,
                    ),
                )
                .part(
                    buildPreviewPart(
                        partId = "pedestal",
                        mat = item.companionMaterial,
                        translation = Vec3.of(
                            cos(angle.toDouble()).toFloat() * 0.78f,
                            -0.35f + sin(angle * 2.0).toFloat() * 0.08f,
                            sin(angle.toDouble()).toFloat() * 0.35f,
                        ),
                        rotation = Vec3.of(0f, (t * 4f) % 360f, 0f),
                        scale = Vec3.of(0.42f, 0.42f, 0.42f),
                        hitbox = Vec3.of(0.95f, 0.95f, 0.95f),
                        hoverColor = crystalAccent,
                    ),
                )
                .build()

            Stack.builder()
                .modifier(Modifier.fill())
                .child(model)
                .child(
                    Text.of(Component.text("우클릭 드래그: 360° 회전 · 파츠 호버: 상세 정보", NamedTextColor.GRAY))
                        .key("stage-legend")
                        .fontSize(11f)
                        .modifier(
                            Modifier.empty()
                                .absolute(Length.px(12f), Length.px(270f))
                                .pointerEvents(PointerEvents.NONE),
                        ),
                )
                .build()
        }

        // Isolated Layer-10 Callout overlay
        val calloutView = View { ctx ->
            val hovered = ctx.watch(hoveredPart)
            val itemId = ctx.watch(selectedItemId)
            val epoch = ctx.watch(resetEpoch)

            val item = itemsById[itemId] ?: items.first()
            val callouts = mutableListOf<Element>()

            if (hovered == "item" || hovered == "pedestal") {
                val isMain = hovered == "item"
                val accent = if (isMain) item.rarity.color else crystalAccent
                val title = if (isMain) item.name else "보조 공명 촉매"
                val note = if (isMain) item.itemSpecNote else item.companionNote

                callouts.add(
                    Callout.builder(
                        ProjectedAnchor.modelPart("shop-model-${item.id}-$epoch", hovered),
                        Box.builder()
                            .modifier(
                                Modifier.empty()
                                    .width(Length.px(220f))
                                    .padding(10f)
                                    .rounded(9f)
                                    .background(Rgba.hex(0x090F1D, 0.95f))
                                    .border(Border.of(1.5f, accent))
                                    .pointerEvents(PointerEvents.NONE),
                            )
                            .child(
                                Flex.columnBuilder()
                                    .gap(3f)
                                    .modifier(Modifier.empty().fillWidth().pointerEvents(PointerEvents.NONE))
                                    .child(
                                        Text.of(Component.text(title, NamedTextColor.WHITE, TextDecoration.BOLD))
                                            .fontSize(13f)
                                            .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                    )
                                    .child(
                                        Text.of(Component.text(note, NamedTextColor.GRAY))
                                            .fontSize(11f)
                                            .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                    )
                                    .build(),
                            )
                            .build(),
                    )
                        .key("shop-active-callout")
                        .offset(if (isMain) Vec2.of(-260f, -24f) else Vec2.of(-250f, 16f))
                        .dot(accent, 4f)
                        .line(accent, 1.5f)
                        .build(),
                )
            }

            OverlayPortal.of(
                10,
                Stack.builder()
                    .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                    .children(callouts)
                    .build(),
            ).key("shop-callout-portal")
        }

        val rootView = object : View {
            override fun onMount(context: BuildContext) {
                overlayContext = context
            }

            override fun onUnmount(context: BuildContext) {
                toastHandle?.dispose()
                toastHandle = null
                overlayContext = null
            }

            override fun build(ctx: BuildContext): Element {
                val gold = ctx.watch(goldBalance)
                val crystal = ctx.watch(crystalBalance)
                val stocks = ctx.watch(stockMap)
                val cart = ctx.watch(cartMap)
                val summary = ctx.watch(cartSummary)
                val category = ctx.watch(selectedCategory)
                val onlySale = ctx.watch(saleOnly)
                val sort = ctx.watch(sortMode) ?: SortMode.FEATURED
                val selId = ctx.watch(selectedItemId)
                val qty = ctx.watch(selectedQty)
                val drawerOpen = ctx.watch(cartDrawerOpen)
                val checkout = ctx.watch(checkoutRequest)

                val selectedItem = itemsById[selId] ?: items.first()
                val selectedStock = stocks[selectedItem.id] ?: 0
                val clampedQty = if (selectedStock <= 0) 0 else qty.coerceIn(1, selectedStock)
                val tween3 = Transition.of(
                    AnimationSpec.tween(3, Easing.EASE_OUT_QUAD),
                    TransitionProperty.BACKGROUND,
                    TransitionProperty.BORDER,
                    TransitionProperty.TRANSFORM,
                )
                val statSpring = Transition.of(
                    AnimationSpec.spring(220f, 20f),
                    TransitionProperty.LAYOUT,
                    TransitionProperty.BACKGROUND,
                )

                val filteredItems = items
                    .filter { (category == null || it.category == category) && (!onlySale || it.discountPct > 0) }
                    .let { list ->
                        when (sort) {
                            SortMode.FEATURED -> list
                            SortMode.PRICE_ASC -> list.sortedBy { it.finalPrice }
                            SortMode.PRICE_DESC -> list.sortedByDescending { it.finalPrice }
                            SortMode.RARITY -> list.sortedWith(
                                compareByDescending<ShopItem> { it.rarity.rank }
                                    .thenByDescending { it.finalPrice },
                            )
                        }
                    }

                fun pillButton(
                    key: String,
                    label: String,
                    selected: Boolean,
                    accentColor: Rgba = goldAccent,
                    onClick: (UiSession) -> Unit,
                ): Element {
                    return Box.builder()
                        .key(key)
                        .modifier(
                            Modifier.empty()
                                .padding(Insets.symmetric(6f, 12f))
                                .rounded(8f)
                                .background(Rgba.hex(0x18223A, 0.80f))
                                .border(Border.of(1f, panelBorderColor))
                                .`when`(InteractionState.HOVERED, Style.background(cardHover))
                                .`when`(InteractionState.PRESSED, Style.transform(Transform2D.IDENTITY.withScale(Vec2.of(0.96f, 0.96f))))
                                .`when`(
                                    InteractionState.SELECTED,
                                    Style.builder()
                                        .background(accentColor.withAlpha(0.22f))
                                        .border(Border.of(1.5f, accentColor))
                                        .build(),
                                )
                                .selected(selected)
                                .transition(tween3)
                                .onClick { e -> onClick(e.session()) },
                        )
                        .child(
                            Text.of(Component.text(label, if (selected) NamedTextColor.GOLD else NamedTextColor.WHITE, TextDecoration.BOLD))
                                .fontSize(12f)
                                .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                        )
                        .build()
                }

                fun iconOrBadge(item: ShopItem, sizePx: Float): Element {
                    return if (headless) {
                        Box.empty().modifier(
                            Modifier.empty()
                                .size(sizePx, sizePx)
                                .rounded(8f)
                                .background(item.rarity.color.withAlpha(0.85f))
                                .border(Border.of(1.5f, Rgba.WHITE.withAlpha(0.4f)))
                                .pointerEvents(PointerEvents.NONE),
                        )
                    } else {
                        ItemIcon.of(createProductItemStack(item, 1))
                            .modifier(Modifier.empty().size(sizePx, sizePx).pointerEvents(PointerEvents.NONE))
                    }
                }

                fun formatPriceComponent(item: ShopItem, unitCount: Int = 1): Component {
                    val unitOrig = item.basePrice * unitCount
                    val unitFinal = item.finalPrice * unitCount
                    return if (item.discountPct > 0) {
                        Component.empty()
                            .append(
                                Component.text("${formatNum(unitOrig)} ${item.currency.symbol} ", NamedTextColor.DARK_GRAY)
                                    .decorate(TextDecoration.STRIKETHROUGH),
                            )
                            .append(
                                Component.text("${formatNum(unitFinal)} ${item.currency.symbol}", item.currency.textColor, TextDecoration.BOLD),
                            )
                    } else {
                        Component.text("${formatNum(unitFinal)} ${item.currency.symbol}", item.currency.textColor, TextDecoration.BOLD)
                    }
                }

                fun buildStatBar(key: String, label: String, value: Int, barColor: Rgba): Element {
                    val innerBarW = DETAIL_WIDTH - 40f
                    val pct = value.coerceIn(0, 100)
                    val fillW = max(8f, (pct / 100f) * innerBarW)
                    return Flex.columnBuilder()
                        .gap(4f)
                        .modifier(Modifier.empty().fillWidth())
                        .child(
                            Flex.rowBuilder()
                                .justify(JustifyContent.SPACE_BETWEEN)
                                .modifier(Modifier.empty().fillWidth())
                                .child(Text.of(Component.text(label, NamedTextColor.GRAY)).fontSize(12f))
                                .child(Text.of(Component.text("$pct / 100", NamedTextColor.WHITE, TextDecoration.BOLD)).fontSize(12f))
                                .build(),
                        )
                        .child(
                            Stack.builder()
                                .modifier(Modifier.empty().size(innerBarW, 9f))
                                .child(
                                    Box.empty()
                                        .key("$key-track")
                                        .modifier(
                                            Modifier.empty()
                                                .size(innerBarW, 9f)
                                                .rounded(4.5f)
                                                .background(Rgba.hex(0x0A101E, 0.88f)),
                                        ),
                                )
                                .child(
                                    Box.empty()
                                        .key("$key-fill")
                                        .modifier(
                                            Modifier.empty()
                                                .size(fillW, 9f)
                                                .rounded(4.5f)
                                                .background(barColor)
                                                .transition(statSpring),
                                        ),
                                )
                                .build(),
                        )
                        .build()
                }

                val header = Box.builder()
                    .key("shop-header")
                    .modifier(
                        Modifier.empty()
                            .size(SHELL_WIDTH, HEADER_HEIGHT)
                            .padding(Insets.symmetric(10f, 18f))
                            .rounded(14f)
                            .background(panelBg)
                            .border(Border.of(1.5f, panelBorderColor)),
                    )
                    .child(
                        Flex.rowBuilder()
                            .justify(JustifyContent.SPACE_BETWEEN)
                            .align(AlignItems.CENTER)
                            .modifier(Modifier.fill())
                            .child(
                                Flex.rowBuilder()
                                    .align(AlignItems.CENTER)
                                    .gap(10f)
                                    .child(
                                        Box.builder()
                                            .modifier(
                                                Modifier.empty()
                                                    .size(32f, 32f)
                                                    .rounded(8f)
                                                    .background(goldAccent.withAlpha(0.22f))
                                                    .border(Border.of(1.5f, goldAccent)),
                                            )
                                            .child(
                                                Flex.rowBuilder()
                                                    .justify(JustifyContent.CENTER)
                                                    .align(AlignItems.CENTER)
                                                    .modifier(Modifier.fill())
                                                    .child(
                                                        Text.of(Component.text("V", NamedTextColor.GOLD, TextDecoration.BOLD))
                                                            .fontSize(16f),
                                                    )
                                                    .build(),
                                            )
                                            .build(),
                                    )
                                    .child(
                                        Flex.columnBuilder()
                                            .gap(1f)
                                            .child(
                                                Text.of(Component.text("발할라 길드 상점", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                    .key("shop-title")
                                                    .fontSize(19f),
                                            )
                                            .child(
                                                Text.of(Component.text("시즌 4 · 한정 특가 보급소", NamedTextColor.GOLD))
                                                    .fontSize(11f),
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .child(
                                Flex.rowBuilder()
                                    .align(AlignItems.CENTER)
                                    .gap(6f)
                                    .child(
                                        pillButton("cat-all", "전체", category == null) { s ->
                                            selectedCategory.set(null)
                                            scrollOffset.set(0f)
                                            playUiSound(s, "ui.button.click", 1f)
                                        },
                                    )
                                    .children(ShopCategory.entries.map { cat ->
                                        pillButton("cat-${cat.id}", cat.label, category == cat) { s ->
                                            selectedCategory.set(cat)
                                            scrollOffset.set(0f)
                                            playUiSound(s, "ui.button.click", 1f)
                                        }
                                    })
                                    .build(),
                            )
                            .child(
                                Flex.rowBuilder()
                                    .align(AlignItems.CENTER)
                                    .gap(8f)
                                    .child(
                                        Box.of(
                                            Text.of(Component.text("${formatNum(gold)} G", NamedTextColor.GOLD, TextDecoration.BOLD))
                                                .key("wallet-gold-text")
                                                .fontSize(13f),
                                        ).key("wallet-gold")
                                            .modifier(
                                                Modifier.empty()
                                                    .padding(Insets.symmetric(6f, 10f))
                                                    .rounded(8f)
                                                    .background(Rgba.hex(0x1D1910, 0.9f))
                                                    .border(Border.of(1f, goldAccent.withAlpha(0.7f))),
                                            ),
                                    )
                                    .child(
                                        Box.of(
                                            Text.of(Component.text("${formatNum(crystal)} ◆", NamedTextColor.AQUA, TextDecoration.BOLD))
                                                .key("wallet-crystal-text")
                                                .fontSize(13f),
                                        ).key("wallet-crystal")
                                            .modifier(
                                                Modifier.empty()
                                                    .padding(Insets.symmetric(6f, 10f))
                                                    .rounded(8f)
                                                    .background(Rgba.hex(0x0D1E2E, 0.9f))
                                                    .border(Border.of(1f, crystalAccent.withAlpha(0.7f))),
                                            ),
                                    )
                                    .child(
                                        pillButton("btn-refill", "+5,000 G", false, emeraldAccent) { s ->
                                            goldBalance.set(gold + 5000)
                                            crystalBalance.set(crystal + 50)
                                            playUiSound(s, "entity.experience_orb.pickup", 1.2f)
                                            pushToast("테스트 지갑 충전 완료! (+5,000 G · +50 ◆)", emeraldAccent)
                                        },
                                    )
                                    .child(
                                        pillButton("btn-cart", "장바구니 (${summary.totalUnits})", drawerOpen, goldAccent) { s ->
                                            cartDrawerOpen.set(!drawerOpen)
                                            playUiSound(s, "ui.button.click", 1.05f)
                                        },
                                    )
                                    .child(
                                        Box.builder()
                                            .key("btn-close")
                                            .modifier(
                                                Modifier.empty()
                                                    .padding(Insets.symmetric(6f, 12f))
                                                    .rounded(8f)
                                                    .background(Rgba.hex(0x3B1826, 0.85f))
                                                    .border(Border.of(1f, roseAccent.withAlpha(0.7f)))
                                                    .`when`(InteractionState.HOVERED, Style.background(Rgba.hex(0x5B2138, 0.95f)))
                                                    .transition(tween3)
                                                    .onClick { e -> e.session().close(CloseReason.PLUGIN) },
                                            )
                                            .child(
                                                Text.of(Component.text("닫기", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                    .fontSize(12f)
                                                    .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .build(),
                    )
                    .build()

                val catalogCards = filteredItems.map { item ->
                    val stock = stocks[item.id] ?: 0
                    val isSelected = selectedItem.id == item.id
                    val soldOut = stock <= 0

                    val metaLine = Component.empty()
                        .append(Component.text("[${item.rarity.label}]", item.rarity.textColor, TextDecoration.BOLD))
                        .append(
                            if (item.discountPct > 0) {
                                Component.text(" · -${item.discountPct}%", NamedTextColor.RED, TextDecoration.BOLD)
                            } else {
                                Component.empty()
                            },
                        )
                        .append(
                            Component.text(
                                if (soldOut) " · 품절" else " · 재고 ${stock}",
                                if (soldOut) NamedTextColor.RED else NamedTextColor.GRAY,
                            ),
                        )

                    Box.builder()
                        .key("card-${item.id}")
                        .modifier(
                            Modifier.empty()
                                .padding(12f)
                                .rounded(11f)
                                .background(cardBg)
                                .border(Border.of(1f, panelBorderColor))
                                .`when`(InteractionState.HOVERED, Style.background(cardHover))
                                .`when`(
                                    InteractionState.SELECTED,
                                    Style.builder()
                                        .background(item.rarity.color.withAlpha(0.16f))
                                        .border(Border.of(2f, item.rarity.color))
                                        .build(),
                                )
                                .`when`(InteractionState.PRESSED, Style.transform(Transform2D.IDENTITY.withScale(Vec2.of(0.985f, 0.985f))))
                                .selected(isSelected)
                                .transition(tween3)
                                .onClick { e ->
                                    selectedItemId.set(item.id)
                                    selectedQty.set(if (stock <= 0) 0 else 1)
                                    hoveredPart.set(null)
                                    playUiSound(e.session(), "ui.button.click", 1.15f)
                                },
                        )
                        .child(
                            Flex.rowBuilder()
                                .align(AlignItems.CENTER)
                                .gap(12f)
                                .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                                .child(iconOrBadge(item, 44f))
                                .child(
                                    Flex.columnBuilder()
                                        .gap(4f)
                                        .modifier(Modifier.empty().flexGrow(1f).pointerEvents(PointerEvents.NONE))
                                        .child(
                                            Text.of(metaLine)
                                                .fontSize(11f)
                                                .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                        )
                                        .child(
                                            Text.of(Component.text(item.name, NamedTextColor.WHITE, TextDecoration.BOLD))
                                                .fontSize(15f)
                                                .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                        )
                                        .child(
                                            Text.of(formatPriceComponent(item))
                                                .fontSize(13f)
                                                .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                        )
                                        .build(),
                                )
                                .child(
                                    Box.builder()
                                        .key("quick-add-${item.id}")
                                        .modifier(
                                            Modifier.empty()
                                                .padding(Insets.symmetric(8f, 12f))
                                                .rounded(8f)
                                                .background(if (soldOut) Rgba.hex(0x281B24, 0.85f) else goldAccent.withAlpha(0.20f))
                                                .border(Border.of(1f, if (soldOut) roseAccent.withAlpha(0.5f) else goldAccent))
                                                .`when`(InteractionState.HOVERED, Style.background(goldAccent.withAlpha(0.36f)))
                                                .transition(tween3)
                                                .onClick { e ->
                                                    e.stopPropagation()
                                                    addToCart(e.session(), item, 1)
                                                },
                                        )
                                        .child(
                                            Text.of(Component.text(if (soldOut) "품절" else "담기 +", if (soldOut) NamedTextColor.RED else NamedTextColor.GOLD, TextDecoration.BOLD))
                                                .fontSize(12f)
                                                .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                        )
                                        .build(),
                                )
                                .build(),
                        )
                        .build()
                }

                val catalogPanel = Box.builder()
                    .key("catalog-panel")
                    .modifier(
                        Modifier.empty()
                            .size(CATALOG_WIDTH, BODY_HEIGHT)
                            .padding(18f)
                            .rounded(14f)
                            .background(panelBg)
                            .border(Border.of(1.5f, panelBorderColor)),
                    )
                    .child(
                        Flex.columnBuilder()
                            .gap(12f)
                            .modifier(Modifier.fill())
                            .child(
                                Flex.rowBuilder()
                                    .justify(JustifyContent.SPACE_BETWEEN)
                                    .align(AlignItems.CENTER)
                                    .modifier(Modifier.empty().fillWidth().height(Length.px(38f)))
                                    .child(
                                        Flex.rowBuilder()
                                            .align(AlignItems.CENTER)
                                            .gap(8f)
                                            .child(
                                                Text.of(Component.text("상품 ${filteredItems.size}종", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                    .key("catalog-count")
                                                    .fontSize(15f),
                                            )
                                            .child(
                                                pillButton("toggle-sale", "특가 할인만", onlySale, roseAccent) { s ->
                                                    saleOnly.set(!onlySale)
                                                    scrollOffset.set(0f)
                                                    playUiSound(s, "ui.button.click", 1f)
                                                },
                                            )
                                            .build(),
                                    )
                                    .child(
                                        Flex.rowBuilder()
                                            .align(AlignItems.CENTER)
                                            .gap(6f)
                                            .children(SortMode.entries.map { m ->
                                                pillButton("sort-${m.id}", m.label, sort == m, crystalAccent) { s ->
                                                    sortMode.set(m)
                                                    scrollOffset.set(0f)
                                                    playUiSound(s, "ui.button.click", 1f)
                                                }
                                            })
                                            .build(),
                                    )
                                    .build(),
                            )
                            .child(
                                ScrollArea.builder(
                                    Box.builder()
                                        .key("shop-grid")
                                        .layoutPolicy(ShopGridLayoutPolicy())
                                        .modifier(Modifier.empty().fillWidth())
                                        .children(catalogCards)
                                        .build(),
                                )
                                    .key("shop-scroll")
                                    .scrollOffset(scrollOffset)
                                    .scrollbar(scrollbarStyle)
                                    .modifier(Modifier.empty().fillWidth().height(Length.px(640f)))
                                    .build(),
                            )
                            .child(
                                Text.of(Component.text("좌클릭: 선택/담기 · 우클릭 드래그: 3D 회전 · 휠: 스크롤/수량 조절 · Shift: 닫기", NamedTextColor.GRAY))
                                    .fontSize(12f),
                            )
                            .build(),
                    )
                    .build()

                val subtotal = selectedItem.finalPrice * clampedQty
                val affordable = clampedQty > 0 && (
                    (selectedItem.currency == Currency.GOLD && gold >= subtotal) ||
                        (selectedItem.currency == Currency.CRYSTAL && crystal >= subtotal)
                    )

                fun adjustQty(delta: Int, session: UiSession? = null) {
                    if (selectedStock <= 0) {
                        selectedQty.set(0)
                        return
                    }
                    val next = (clampedQty + delta).coerceIn(1, selectedStock)
                    if (next != clampedQty) {
                        selectedQty.set(next)
                        playUiSound(session, "ui.button.click", if (delta > 0) 1.25f else 0.9f, 0.5f)
                    }
                }

                val detailPanel = Box.builder()
                    .key("detail-panel")
                    .modifier(
                        Modifier.empty()
                            .size(DETAIL_WIDTH, BODY_HEIGHT)
                            .padding(20f)
                            .rounded(14f)
                            .background(panelBg)
                            .border(Border.of(1.5f, selectedItem.rarity.color.withAlpha(0.65f))),
                    )
                    .child(
                        Flex.columnBuilder()
                            .gap(10f)
                            .modifier(Modifier.fill())
                            .child(
                                Flex.rowBuilder()
                                    .justify(JustifyContent.SPACE_BETWEEN)
                                    .align(AlignItems.CENTER)
                                    .modifier(Modifier.empty().fillWidth())
                                    .child(
                                        Flex.rowBuilder()
                                            .align(AlignItems.CENTER)
                                            .gap(6f)
                                            .child(
                                                Box.of(
                                                    Text.of(Component.text(selectedItem.rarity.label, selectedItem.rarity.textColor, TextDecoration.BOLD))
                                                        .fontSize(11f),
                                                ).modifier(
                                                    Modifier.empty()
                                                        .padding(Insets.symmetric(4f, 9f))
                                                        .rounded(6f)
                                                        .background(selectedItem.rarity.color.withAlpha(0.18f))
                                                        .border(Border.of(1f, selectedItem.rarity.color)),
                                                ),
                                            )
                                            .child(
                                                if (selectedItem.discountPct > 0) {
                                                    Box.of(
                                                        Text.of(Component.text("-${selectedItem.discountPct}% 특가", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                            .fontSize(11f),
                                                    ).modifier(
                                                        Modifier.empty()
                                                            .padding(Insets.symmetric(4f, 8f))
                                                            .rounded(6f)
                                                            .background(Rgba.hex(0xBE123C, 0.9f)),
                                                    )
                                                } else {
                                                    Element.empty()
                                                },
                                            )
                                            .build(),
                                    )
                                    .child(
                                        Box.of(
                                            Text.of(
                                                Component.text(
                                                    if (selectedStock <= 0) "품절" else "남은 재고 ${selectedStock}개",
                                                    if (selectedStock <= 0) NamedTextColor.RED else NamedTextColor.GREEN,
                                                    TextDecoration.BOLD,
                                                ),
                                            ).key("detail-stock-badge")
                                                .fontSize(11f),
                                        ).modifier(
                                            Modifier.empty()
                                                .padding(Insets.symmetric(4f, 8f))
                                                .rounded(6f)
                                                .background(Rgba.hex(0x0B1324, 0.9f)),
                                        ),
                                    )
                                    .build(),
                            )
                            .child(
                                Text.of(Component.text(selectedItem.name, NamedTextColor.WHITE, TextDecoration.BOLD))
                                    .key("detail-title")
                                    .fontSize(22f),
                            )
                            .child(
                                Text.of(Component.text(selectedItem.description, NamedTextColor.GRAY))
                                    .fontSize(13f),
                            )
                            .child(
                                Box.builder()
                                    .key("detail-stage")
                                    .modifier(
                                        Modifier.empty()
                                            .fillWidth()
                                            .height(Length.px(296f))
                                            .rounded(12f)
                                            .background(Rgba.hex(0x080F1D, 0.72f))
                                            .border(Border.of(1f, panelBorderColor)),
                                    )
                                    .child(ViewElement("shop-preview-view", Modifier.fill(), previewView))
                                    .build(),
                            )
                            .child(
                                Flex.columnBuilder()
                                    .gap(8f)
                                    .modifier(Modifier.empty().fillWidth())
                                    .child(buildStatBar("detail-stat-1", selectedItem.stat1Label, selectedItem.stat1, selectedItem.rarity.color))
                                    .child(buildStatBar("detail-stat-2", selectedItem.stat2Label, selectedItem.stat2, crystalAccent))
                                    .child(buildStatBar("detail-stat-3", selectedItem.stat3Label, selectedItem.stat3, emeraldAccent))
                                    .build(),
                            )
                            .child(
                                Flex.rowBuilder()
                                    .justify(JustifyContent.SPACE_BETWEEN)
                                    .align(AlignItems.CENTER)
                                    .modifier(Modifier.empty().fillWidth().height(Length.px(52f)))
                                    .child(
                                        Flex.rowBuilder()
                                            .align(AlignItems.CENTER)
                                            .gap(6f)
                                            .child(
                                                pillButton("qty-minus", "−", false) { s -> adjustQty(-1, s) },
                                            )
                                            .child(
                                                Box.builder()
                                                    .key("qty-display")
                                                    .modifier(
                                                        Modifier.empty()
                                                            .size(64f, 34f)
                                                            .rounded(8f)
                                                            .background(Rgba.hex(0x0B1324, 0.9f))
                                                            .border(Border.of(1f, panelBorderColor))
                                                            .onWheel { e ->
                                                                adjustQty(if (e.deltaY() > 0f) 1 else -1, e.session())
                                                                e.preventDefault()
                                                            },
                                                    )
                                                    .child(
                                                        Flex.rowBuilder()
                                                            .justify(JustifyContent.CENTER)
                                                            .align(AlignItems.CENTER)
                                                            .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                                                            .child(
                                                                Text.of(Component.text("${clampedQty}개", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                                    .fontSize(13f)
                                                                    .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                            )
                                                            .build(),
                                                    )
                                                    .build(),
                                            )
                                            .child(
                                                pillButton("qty-plus", "+", false) { s -> adjustQty(1, s) },
                                            )
                                            .child(
                                                pillButton("qty-max", "MAX", false, crystalAccent) { s ->
                                                    if (selectedStock > 0) {
                                                        selectedQty.set(selectedStock)
                                                        playUiSound(s, "ui.button.click", 1.25f)
                                                    }
                                                },
                                            )
                                            .build(),
                                    )
                                    .child(
                                        Flex.columnBuilder()
                                            .align(AlignItems.END)
                                            .gap(2f)
                                            .child(
                                                Text.of(
                                                    Component.empty()
                                                        .append(Component.text("합계 ", NamedTextColor.GRAY))
                                                        .append(
                                                            Component.text(
                                                                "${formatNum(subtotal)} ${selectedItem.currency.symbol}",
                                                                selectedItem.currency.textColor,
                                                                TextDecoration.BOLD,
                                                            ),
                                                        ),
                                                ).key("detail-total")
                                                    .fontSize(16f),
                                            )
                                            .child(
                                                if (clampedQty > 0 && !affordable) {
                                                    Text.of(Component.text("잔액 부족", NamedTextColor.RED, TextDecoration.BOLD))
                                                        .fontSize(11f)
                                                } else if (selectedItem.savingsPerUnit > 0 && clampedQty > 0) {
                                                    Text.of(
                                                        Component.text(
                                                            "${formatNum(selectedItem.savingsPerUnit * clampedQty)} ${selectedItem.currency.symbol} 절약",
                                                            NamedTextColor.GREEN,
                                                        ),
                                                    ).fontSize(11f)
                                                } else {
                                                    Element.empty()
                                                },
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .child(
                                Flex.rowBuilder()
                                    .gap(10f)
                                    .modifier(Modifier.empty().fillWidth().height(Length.px(48f)))
                                    .child(
                                        Box.builder()
                                            .key("btn-add-cart")
                                            .modifier(
                                                Modifier.empty()
                                                    .flexGrow(1f)
                                                    .height(Length.px(46f))
                                                    .rounded(10f)
                                                    .background(Rgba.hex(0x182744, 0.9f))
                                                    .border(Border.of(1.5f, crystalAccent))
                                                    .`when`(InteractionState.HOVERED, Style.background(Rgba.hex(0x223861, 0.95f)))
                                                    .`when`(InteractionState.PRESSED, Style.transform(Transform2D.IDENTITY.withScale(Vec2.of(0.98f, 0.98f))))
                                                    .transition(tween3)
                                                    .onClick { e ->
                                                        if (clampedQty > 0) {
                                                            addToCart(e.session(), selectedItem, clampedQty)
                                                        } else {
                                                            playUiSound(e.session(), "entity.villager.no", 1f)
                                                            pushToast("${selectedItem.name} 상품이 품절되었습니다.", roseAccent)
                                                        }
                                                    },
                                            )
                                            .child(
                                                Flex.rowBuilder()
                                                    .justify(JustifyContent.CENTER)
                                                    .align(AlignItems.CENTER)
                                                    .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                                                    .child(
                                                        Text.of(Component.text("장바구니 담기", NamedTextColor.AQUA, TextDecoration.BOLD))
                                                            .fontSize(14f)
                                                            .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                    )
                                                    .build(),
                                            )
                                            .build(),
                                    )
                                    .child(
                                        Box.builder()
                                            .key("btn-buy-now")
                                            .modifier(
                                                Modifier.empty()
                                                    .flexGrow(1f)
                                                    .height(Length.px(46f))
                                                    .rounded(10f)
                                                    .background(
                                                        if (selectedStock <= 0) Rgba.hex(0x2B1B24, 0.85f)
                                                        else goldAccent.withAlpha(0.92f),
                                                    )
                                                    .border(Border.of(1.5f, if (selectedStock <= 0) roseAccent else Rgba.WHITE.withAlpha(0.55f)))
                                                    .`when`(InteractionState.HOVERED, Style.background(goldAccent))
                                                    .`when`(InteractionState.PRESSED, Style.transform(Transform2D.IDENTITY.withScale(Vec2.of(0.98f, 0.98f))))
                                                    .transition(tween3)
                                                    .onClick { e ->
                                                        openCheckout(e.session(), CheckoutRequest.Single(selectedItem.id, clampedQty))
                                                    },
                                            )
                                            .child(
                                                Flex.rowBuilder()
                                                    .justify(JustifyContent.CENTER)
                                                    .align(AlignItems.CENTER)
                                                    .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                                                    .child(
                                                        Text.of(
                                                            Component.text(
                                                                if (selectedStock <= 0) "품절" else "즉시 구매",
                                                                if (selectedStock <= 0) NamedTextColor.RED else NamedTextColor.BLACK,
                                                                TextDecoration.BOLD,
                                                            ),
                                                        ).fontSize(14f).modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                    )
                                                    .build(),
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .build(),
                    )
                    .build()

                // Layer 20: Slide-in Shopping Cart Drawer (clicks outside pass through via PointerEvents.NONE wrapper)
                val cartOverlay: Element = if (drawerOpen) {
                    val cartEntries = cart.entries.mapNotNull { (id, cQty) ->
                        val item = itemsById[id] ?: return@mapNotNull null
                        if (cQty <= 0) null else item to cQty
                    }
                    val cartBody: Element = if (cartEntries.isEmpty()) {
                        Flex.columnBuilder()
                            .justify(JustifyContent.CENTER)
                            .align(AlignItems.CENTER)
                            .gap(6f)
                            .modifier(Modifier.fill())
                            .child(Text.of(Component.text("장바구니가 비어 있습니다.", NamedTextColor.GRAY)).fontSize(14f))
                            .child(Text.of(Component.text("왼쪽 목록에서 '담기 +'를 눌러 추가하세요.", NamedTextColor.DARK_GRAY)).fontSize(12f))
                            .build()
                    } else {
                        ScrollArea.builder(
                            Flex.columnBuilder()
                                .gap(8f)
                                .modifier(Modifier.empty().fillWidth())
                                .children(cartEntries.map { (cItem, cQty) ->
                                    val cStock = stocks[cItem.id] ?: 0
                                    Box.builder()
                                        .key("cart-row-${cItem.id}")
                                        .modifier(
                                            Modifier.empty()
                                                .fillWidth()
                                                .height(Length.px(68f))
                                                .padding(10f)
                                                .rounded(9f)
                                                .background(cardBg)
                                                .border(Border.of(1f, cItem.rarity.color.withAlpha(0.5f))),
                                        )
                                        .child(
                                            Flex.rowBuilder()
                                                .align(AlignItems.CENTER)
                                                .gap(8f)
                                                .modifier(Modifier.fill())
                                                .child(iconOrBadge(cItem, 34f))
                                                .child(
                                                    Flex.columnBuilder()
                                                        .gap(2f)
                                                        .modifier(Modifier.empty().flexGrow(1f))
                                                        .child(
                                                            Text.of(Component.text(cItem.name, cItem.rarity.textColor, TextDecoration.BOLD))
                                                                .fontSize(13f),
                                                        )
                                                        .child(
                                                            Text.of(formatPriceComponent(cItem, cQty))
                                                                .fontSize(12f),
                                                        )
                                                        .build(),
                                                )
                                                .child(
                                                    Flex.rowBuilder()
                                                        .align(AlignItems.CENTER)
                                                        .gap(4f)
                                                        .child(
                                                            pillButton("cart-dec-${cItem.id}", "−", false) { s ->
                                                                val next = cart.toMutableMap()
                                                                if (cQty <= 1) next.remove(cItem.id) else next[cItem.id] = cQty - 1
                                                                cartMap.set(next.toMap())
                                                                playUiSound(s, "ui.button.click", 0.9f)
                                                            },
                                                        )
                                                        .child(
                                                            Text.of(Component.text("${cQty}", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                                .key("cart-qty-${cItem.id}")
                                                                .fontSize(12f),
                                                        )
                                                        .child(
                                                            pillButton("cart-inc-${cItem.id}", "+", false) { s ->
                                                                if (cQty < cStock) {
                                                                    val next = cart.toMutableMap()
                                                                    next[cItem.id] = cQty + 1
                                                                    cartMap.set(next.toMap())
                                                                    playUiSound(s, "ui.button.click", 1.2f)
                                                                } else {
                                                                    playUiSound(s, "entity.villager.no", 1f)
                                                                    pushToast("최대 재고(${cStock}개)에 도달했습니다.", goldAccent)
                                                                }
                                                            },
                                                        )
                                                        .child(
                                                            pillButton("cart-rem-${cItem.id}", "×", false, roseAccent) { s ->
                                                                val next = cart.toMutableMap()
                                                                next.remove(cItem.id)
                                                                cartMap.set(next.toMap())
                                                                playUiSound(s, "ui.button.click", 0.85f)
                                                            },
                                                        )
                                                        .build(),
                                                )
                                                .build(),
                                        )
                                        .build()
                                })
                                .build(),
                        )
                            .key("cart-scroll")
                            .scrollOffset(cartScrollOffset)
                            .scrollbar(scrollbarStyle)
                            .modifier(Modifier.empty().fillWidth().height(Length.px(500f)))
                            .build()
                    }

                    OverlayPortal.of(
                        20,
                        Stack.builder()
                            .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                            .child(
                                Box.builder()
                                    .key("cart-drawer")
                                    .modifier(
                                        Modifier.empty()
                                            .size(440f, BODY_HEIGHT)
                                            .absolute(Length.px(1320f), Length.px(190f))
                                            .padding(18f)
                                            .rounded(14f)
                                            .background(Rgba.hex(0x0B1222, 0.96f))
                                            .border(Border.of(2f, goldAccent)),
                                    )
                                    .child(
                                        Flex.columnBuilder()
                                            .gap(12f)
                                            .modifier(Modifier.fill())
                                            .child(
                                                Flex.rowBuilder()
                                                    .justify(JustifyContent.SPACE_BETWEEN)
                                                    .align(AlignItems.CENTER)
                                                    .modifier(Modifier.empty().fillWidth())
                                                    .child(
                                                        Text.of(Component.text("장바구니 (${summary.totalUnits}개)", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                            .key("cart-title")
                                                            .fontSize(18f),
                                                    )
                                                    .child(
                                                        pillButton("cart-close", "닫기", false, roseAccent) { s ->
                                                            cartDrawerOpen.set(false)
                                                            playUiSound(s, "ui.button.click", 0.95f)
                                                        },
                                                    )
                                                    .build(),
                                            )
                                            .child(cartBody)
                                            .child(
                                                Flex.columnBuilder()
                                                    .gap(8f)
                                                    .modifier(Modifier.empty().fillWidth())
                                                    .child(
                                                        Flex.rowBuilder()
                                                            .justify(JustifyContent.SPACE_BETWEEN)
                                                            .modifier(Modifier.empty().fillWidth())
                                                            .child(Text.of(Component.text("골드 합계", NamedTextColor.GRAY)).fontSize(13f))
                                                            .child(Text.of(Component.text("${formatNum(summary.totalGold)} G", NamedTextColor.GOLD, TextDecoration.BOLD)).fontSize(14f))
                                                            .build(),
                                                    )
                                                    .child(
                                                        Flex.rowBuilder()
                                                            .justify(JustifyContent.SPACE_BETWEEN)
                                                            .modifier(Modifier.empty().fillWidth())
                                                            .child(Text.of(Component.text("크리스탈 합계", NamedTextColor.GRAY)).fontSize(13f))
                                                            .child(Text.of(Component.text("${formatNum(summary.totalCrystal)} ◆", NamedTextColor.AQUA, TextDecoration.BOLD)).fontSize(14f))
                                                            .build(),
                                                    )
                                                    .child(
                                                        if (summary.totalGoldSavings > 0 || summary.totalCrystalSavings > 0) {
                                                            Text.of(
                                                                Component.text(
                                                                    "특가 절약: ${formatNum(summary.totalGoldSavings)} G · ${formatNum(summary.totalCrystalSavings)} ◆",
                                                                    NamedTextColor.GREEN,
                                                                ),
                                                            ).fontSize(12f)
                                                        } else {
                                                            Element.empty()
                                                        },
                                                    )
                                                    .child(
                                                        Flex.rowBuilder()
                                                            .gap(8f)
                                                            .modifier(Modifier.empty().fillWidth())
                                                            .child(
                                                                pillButton("cart-clear", "비우기", false, roseAccent) { s ->
                                                                    cartMap.set(emptyMap())
                                                                    playUiSound(s, "ui.button.click", 0.85f)
                                                                },
                                                            )
                                                            .child(
                                                                Box.builder()
                                                                    .key("cart-checkout")
                                                                    .modifier(
                                                                        Modifier.empty()
                                                                            .flexGrow(1f)
                                                                            .height(Length.px(42f))
                                                                            .rounded(9f)
                                                                            .background(goldAccent)
                                                                            .border(Border.of(1f, Rgba.WHITE.withAlpha(0.55f)))
                                                                            .`when`(InteractionState.HOVERED, Style.background(Rgba.hex(0xFCD34D)))
                                                                            .transition(tween3)
                                                                            .onClick { e ->
                                                                                openCheckout(e.session(), CheckoutRequest.Cart)
                                                                            },
                                                                    )
                                                                    .child(
                                                                        Flex.rowBuilder()
                                                                            .justify(JustifyContent.CENTER)
                                                                            .align(AlignItems.CENTER)
                                                                            .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                                                                            .child(
                                                                                Text.of(Component.text("일괄 결제하기", NamedTextColor.BLACK, TextDecoration.BOLD))
                                                                                    .fontSize(14f)
                                                                                    .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                                            )
                                                                            .build(),
                                                                    )
                                                                    .build(),
                                                            )
                                                            .build(),
                                                    )
                                                    .build(),
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .build(),
                    ).key("cart-portal")
                } else {
                    EmptyElement.INSTANCE
                }

                // Layer 30: Checkout Confirmation Modal
                val checkoutModal: Element = if (checkout != null) {
                    val lines = resolveCheckoutLines(checkout)
                    var gCost = 0
                    var cCost = 0
                    for ((lItem, lQty) in lines) {
                        if (lItem.currency == Currency.GOLD) gCost += lItem.finalPrice * lQty
                        else cCost += lItem.finalPrice * lQty
                    }
                    val headline = if (lines.size == 1) {
                        val (singleItem, singleQty) = lines.first()
                        "${singleItem.name} ×${singleQty}"
                    } else {
                        "장바구니 상품 ${lines.size}종 (총 ${lines.sumOf { it.second }}개)"
                    }

                    OverlayPortal.of(
                        30,
                        Box.builder()
                            .key("checkout-backdrop")
                            .justify(JustifyContent.CENTER)
                            .align(AlignItems.CENTER)
                            .modifier(
                                Modifier.fill()
                                    .background(Rgba.hex(0x040712, 0.74f))
                                    .onClick { checkoutRequest.set(null) },
                            )
                            .child(
                                Box.builder()
                                    .key("checkout-dialog")
                                    .modifier(
                                        Modifier.empty()
                                            .size(480f, 270f)
                                            .padding(24f)
                                            .rounded(16f)
                                            .background(Rgba.hex(0x10182C, 0.97f))
                                            .border(Border.of(2f, goldAccent))
                                            .onClick { e -> e.stopPropagation() },
                                    )
                                    .child(
                                        Flex.columnBuilder()
                                            .justify(JustifyContent.SPACE_BETWEEN)
                                            .modifier(Modifier.fill())
                                            .child(
                                                Flex.columnBuilder()
                                                    .gap(8f)
                                                    .modifier(Modifier.empty().fillWidth())
                                                    .child(
                                                        Text.of(Component.text("구매 결제 확인", NamedTextColor.GOLD, TextDecoration.BOLD))
                                                            .fontSize(19f),
                                                    )
                                                    .child(
                                                        Text.of(Component.text(headline, NamedTextColor.WHITE, TextDecoration.BOLD))
                                                            .fontSize(15f),
                                                    )
                                                    .child(
                                                        Text.of(
                                                            Component.text(
                                                                "결제 금액: ${formatNum(gCost)} G · ${formatNum(cCost)} ◆",
                                                                NamedTextColor.AQUA,
                                                            ),
                                                        ).fontSize(13f),
                                                    )
                                                    .child(
                                                        Text.of(
                                                            Component.text(
                                                                "결제 후 잔액: ${formatNum(gold - gCost)} G · ${formatNum(crystal - cCost)} ◆",
                                                                NamedTextColor.GRAY,
                                                            ),
                                                        ).fontSize(12f),
                                                    )
                                                    .build(),
                                            )
                                            .child(
                                                Flex.rowBuilder()
                                                    .justify(JustifyContent.END)
                                                    .gap(10f)
                                                    .modifier(Modifier.empty().fillWidth())
                                                    .child(
                                                        pillButton("checkout-cancel", "취소", false, roseAccent) { s ->
                                                            checkoutRequest.set(null)
                                                            playUiSound(s, "ui.button.click", 0.9f)
                                                        },
                                                    )
                                                    .child(
                                                        Box.builder()
                                                            .key("checkout-confirm")
                                                            .modifier(
                                                                Modifier.empty()
                                                                    .padding(Insets.symmetric(8f, 18f))
                                                                    .rounded(8f)
                                                                    .background(goldAccent)
                                                                    .border(Border.of(1f, Rgba.WHITE.withAlpha(0.6f)))
                                                                    .`when`(InteractionState.HOVERED, Style.background(Rgba.hex(0xFCD34D)))
                                                                    .transition(tween3)
                                                                    .onClick { e ->
                                                                        e.stopPropagation()
                                                                        confirmCheckout(e.session())
                                                                    },
                                                            )
                                                            .child(
                                                                Text.of(Component.text("결제 확정", NamedTextColor.BLACK, TextDecoration.BOLD))
                                                                    .fontSize(13f)
                                                                    .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                            )
                                                            .build(),
                                                    )
                                                    .build(),
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .build(),
                    ).key("checkout-portal")
                } else {
                    EmptyElement.INSTANCE
                }

                val shell = Box.builder()
                    .justify(JustifyContent.CENTER)
                    .align(AlignItems.CENTER)
                    .modifier(Modifier.fill())
                    .child(
                        Flex.columnBuilder()
                            .key("shop-shell")
                            .gap(14f)
                            .modifier(Modifier.empty().size(SHELL_WIDTH, SHELL_HEIGHT))
                            .child(header)
                            .child(
                                Flex.rowBuilder()
                                    .gap(16f)
                                    .modifier(Modifier.empty().size(SHELL_WIDTH, BODY_HEIGHT))
                                    .child(catalogPanel)
                                    .child(detailPanel)
                                    .build(),
                            )
                            .build(),
                    )
                    .build()

                return Stack.builder()
                    .modifier(Modifier.fill())
                    .child(shell)
                    .child(ViewElement("shop-callout-view", Modifier.fill().pointerEvents(PointerEvents.NONE), calloutView))
                    .child(cartOverlay)
                    .child(checkoutModal)
                    .build()
            }
        }

        return UiApp.builder("velia-guild-shop", rootView)
            .viewport(Viewport(1920f, 1080f, 0f))
            .backdrop(BackdropConfig.builder().blurRadius(6f).vignetteStrength(0.66f).fadeTicks(4).build())
            .input(
                InputConfig.builder()
                    .closeOnSneak(true)
                    .lockMovement(true)
                    .hideFirstPersonHand(true)
                    .dragUsesItemUsePacket(true)
                    .build(),
            )
            .onTick {
                tickCount.set(tickCount.get() + 1L)
                orbitAngleRad.set((orbitAngleRad.get() + 0.08f) % (2.0 * kotlin.math.PI).toFloat())

                val celeb = celebrationTicks.get()
                if (celeb > 0) {
                    celebrationTicks.set(celeb - 1)
                }

                if (toastTicksRemaining > 0) {
                    toastTicksRemaining--
                    if (toastTicksRemaining == 0) {
                        toastHandle?.dispose()
                        toastHandle = null
                    }
                }
            }
            .onClose { _, _ ->
                toastHandle?.dispose()
                toastHandle = null
                overlayContext = null
                (cartSummary as? Derived<*>)?.dispose()
            }
            .build()
    }

    private fun formatNum(value: Int): String = String.format(Locale.US, "%,d", value)

    private fun buildCatalog(): List<ShopItem> = listOf(
        ShopItem(
            id = "netherite_sword",
            name = "발할라 룬 대검",
            category = ShopCategory.WEAPON,
            rarity = Rarity.LEGENDARY,
            currency = Currency.GOLD,
            basePrice = 2400,
            discountPct = 25,
            initialStock = 3,
            material = Material.NETHERITE_SWORD,
            companionMaterial = Material.NETHER_STAR,
            description = "고대 발할라 룬이 새겨진 최상급 네더라이트 대검입니다.",
            itemSpecNote = "공격력 +12 · 치명타 확률 보정",
            companionNote = "네더 별 공명 핵이 검신 에너지를 증폭합니다.",
            stat1Label = "공격력",
            stat1 = 94,
            stat2Label = "치명타",
            stat2 = 82,
            stat3Label = "내구도",
            stat3 = 96,
        ),
        ShopItem(
            id = "mace",
            name = "천둥 파쇄 철퇴",
            category = ShopCategory.WEAPON,
            rarity = Rarity.LEGENDARY,
            currency = Currency.CRYSTAL,
            basePrice = 65,
            discountPct = 0,
            initialStock = 2,
            material = Material.MACE,
            companionMaterial = Material.HEAVY_CORE,
            description = "낙하 충격파를 실어 대상을 강타하는 중량 철퇴입니다.",
            itemSpecNote = "고도 비례 강타 피해 · 방패 무력화",
            companionNote = "중력 코어 촉매가 충격파 반경을 확장합니다.",
            stat1Label = "충격력",
            stat1 = 98,
            stat2Label = "파쇄력",
            stat2 = 90,
            stat3Label = "무게감",
            stat3 = 88,
        ),
        ShopItem(
            id = "trident",
            name = "심연의 삼지창",
            category = ShopCategory.WEAPON,
            rarity = Rarity.EPIC,
            currency = Currency.GOLD,
            basePrice = 1450,
            discountPct = 0,
            initialStock = 5,
            material = Material.TRIDENT,
            companionMaterial = Material.HEART_OF_THE_SEA,
            description = "수중 기동성과 투척 회수 마력이 깃든 삼지창입니다.",
            itemSpecNote = "근접/원거리 겸용 · 우천 시 급류 발동",
            companionNote = "바다의 심장이 창날의 수압을 안정화합니다.",
            stat1Label = "관통력",
            stat1 = 78,
            stat2Label = "기동성",
            stat2 = 86,
            stat3Label = "마력 친화",
            stat3 = 80,
        ),
        ShopItem(
            id = "elytra",
            name = "에테르 활공 날개",
            category = ShopCategory.ARMOR,
            rarity = Rarity.LEGENDARY,
            currency = Currency.CRYSTAL,
            basePrice = 80,
            discountPct = 20,
            initialStock = 2,
            material = Material.ELYTRA,
            companionMaterial = Material.PHANTOM_MEMBRANE,
            description = "하늘을 자유롭게 가르는 경량화 에테르 비행 날개입니다.",
            itemSpecNote = "초고속 활공 · 내구도 보강 코팅",
            companionNote = "팬텀 막 보수 소재가 비행 항력을 줄입니다.",
            stat1Label = "비행 속도",
            stat1 = 96,
            stat2Label = "선회력",
            stat2 = 89,
            stat3Label = "경량화",
            stat3 = 92,
        ),
        ShopItem(
            id = "netherite_chestplate",
            name = "불멸의 흑요석 흉갑",
            category = ShopCategory.ARMOR,
            rarity = Rarity.EPIC,
            currency = Currency.GOLD,
            basePrice = 1900,
            discountPct = 15,
            initialStock = 4,
            material = Material.NETHERITE_CHESTPLATE,
            companionMaterial = Material.NETHERITE_INGOT,
            description = "화염과 폭발 충격을 흡수하는 중장갑 네더라이트 흉갑입니다.",
            itemSpecNote = "방어 강도 +3 · 밀치기 저항 +1",
            companionNote = "순수 네더라이트 주괴로 접합부를 단조했습니다.",
            stat1Label = "방어력",
            stat1 = 92,
            stat2Label = "저항력",
            stat2 = 88,
            stat3Label = "화염 내성",
            stat3 = 95,
        ),
        ShopItem(
            id = "turtle_helmet",
            name = "해신 가호 투구",
            category = ShopCategory.ARMOR,
            rarity = Rarity.RARE,
            currency = Currency.GOLD,
            basePrice = 680,
            discountPct = 0,
            initialStock = 8,
            material = Material.TURTLE_HELMET,
            companionMaterial = Material.NAUTILUS_SHELL,
            description = "수중 호흡 가호를 부여하는 가볍고 견고한 투구입니다.",
            itemSpecNote = "수중 호흡 10초 · 심해 탐색 최적화",
            companionNote = "앵무조개 껍데기가 수압 적응력을 높입니다.",
            stat1Label = "방어력",
            stat1 = 54,
            stat2Label = "수중 적응",
            stat2 = 90,
            stat3Label = "가성비",
            stat3 = 84,
        ),
        ShopItem(
            id = "enchanted_golden_apple",
            name = "황금 신수의 사과",
            category = ShopCategory.CONSUMABLE,
            rarity = Rarity.EPIC,
            currency = Currency.GOLD,
            basePrice = 950,
            discountPct = 20,
            initialStock = 10,
            material = Material.ENCHANTED_GOLDEN_APPLE,
            companionMaterial = Material.GOLD_BLOCK,
            description = "즉각적인 흡수 보호막과 강력한 재생력을 부여하는 비약입니다.",
            itemSpecNote = "재생 IV · 흡수 IV · 화염 저항",
            companionNote = "압축 금 블록의 마력이 생명력을 증폭합니다.",
            stat1Label = "회복력",
            stat1 = 95,
            stat2Label = "보호막",
            stat2 = 86,
            stat3Label = "지속성",
            stat3 = 78,
        ),
        ShopItem(
            id = "totem_of_undying",
            name = "불사의 수호 토템",
            category = ShopCategory.CONSUMABLE,
            rarity = Rarity.LEGENDARY,
            currency = Currency.GOLD,
            basePrice = 1600,
            discountPct = 0,
            initialStock = 4,
            material = Material.TOTEM_OF_UNDYING,
            companionMaterial = Material.EMERALD,
            description = "치명상을 입는 순간 생명을 되돌려주는 고대 수호 유물입니다.",
            itemSpecNote = "사망 1회 방어 · 즉시 재생 및 화염 저항",
            companionNote = "순수 에메랄드 안구에서 수호의 빛이 발산됩니다.",
            stat1Label = "생존 보정",
            stat1 = 100,
            stat2Label = "발동 속도",
            stat2 = 98,
            stat3Label = "희귀성",
            stat3 = 91,
        ),
        ShopItem(
            id = "experience_bottle",
            name = "농축 지혜의 비약",
            category = ShopCategory.CONSUMABLE,
            rarity = Rarity.COMMON,
            currency = Currency.GOLD,
            basePrice = 180,
            discountPct = 0,
            initialStock = 32,
            material = Material.EXPERIENCE_BOTTLE,
            companionMaterial = Material.LAPIS_LAZULI,
            description = "마법 부여와 수선을 위해 정제된 고순도 경험치 병입니다.",
            itemSpecNote = "투척 시 경험치 구슬 방출 · 수선 충전",
            companionNote = "청금석 가루가 경험치 응축도를 유지합니다.",
            stat1Label = "충전 효율",
            stat1 = 62,
            stat2Label = "보급량",
            stat2 = 94,
            stat3Label = "실용성",
            stat3 = 85,
        ),
        ShopItem(
            id = "beacon",
            name = "길드 수호 신호기",
            category = ShopCategory.RELIC,
            rarity = Rarity.LEGENDARY,
            currency = Currency.GOLD,
            basePrice = 3200,
            discountPct = 0,
            initialStock = 2,
            material = Material.BEACON,
            companionMaterial = Material.NETHER_STAR,
            description = "거점 반경 전체에 길드 버프 오라를 투사하는 상징적 유물입니다.",
            itemSpecNote = "신속 · 성급함 · 저항 · 힘 오라 선택 가능",
            companionNote = "네더 별의 빛이 하늘로 수직 기둥을 세웁니다.",
            stat1Label = "버프 범위",
            stat1 = 96,
            stat2Label = "오라 강도",
            stat2 = 94,
            stat3Label = "상징성",
            stat3 = 100,
        ),
        ShopItem(
            id = "conduit",
            name = "심해 공명 전달체",
            category = ShopCategory.RELIC,
            rarity = Rarity.EPIC,
            currency = Currency.GOLD,
            basePrice = 1350,
            discountPct = 10,
            initialStock = 4,
            material = Material.CONDUIT,
            companionMaterial = Material.HEART_OF_THE_SEA,
            description = "수중 거점에 시야·채굴 속도·적 요격 결계를 펼치는 핵심 유물입니다.",
            itemSpecNote = "수중 결계 + 적대 몹 자동 공격",
            companionNote = "바다의 심장이 전달체 결계를 동기화합니다.",
            stat1Label = "결계 범위",
            stat1 = 84,
            stat2Label = "방어 요격",
            stat2 = 76,
            stat3Label = "수중 지원",
            stat3 = 97,
        ),
        ShopItem(
            id = "shulker_box",
            name = "차원 보관 셜커 상자",
            category = ShopCategory.RELIC,
            rarity = Rarity.RARE,
            currency = Currency.GOLD,
            basePrice = 750,
            discountPct = 0,
            initialStock = 12,
            material = Material.SHULKER_BOX,
            companionMaterial = Material.SHULKER_SHELL,
            description = "파괴해도 내용물이 보존되는 휴대용 차원 보관함입니다.",
            itemSpecNote = "27칸 휴대 인벤토리 · 원정 필수품",
            companionNote = "견고한 셜커 껍질이 내부 공간을 압축 보호합니다.",
            stat1Label = "수납 용량",
            stat1 = 78,
            stat2Label = "휴대성",
            stat2 = 95,
            stat3Label = "안정성",
            stat3 = 82,
        ),
    )
}
