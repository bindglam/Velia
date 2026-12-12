package io.github.bindglam.velia.demo

import io.github.bindglam.velia.animation.AnimationSpec
import io.github.bindglam.velia.animation.Easing
import io.github.bindglam.velia.animation.Transition
import io.github.bindglam.velia.geometry.Insets
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Transform3D
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.reactive.State
import io.github.bindglam.velia.runtime.BackdropConfig
import io.github.bindglam.velia.runtime.InputConfig
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.style.AlignItems
import io.github.bindglam.velia.style.Border
import io.github.bindglam.velia.style.InteractionState
import io.github.bindglam.velia.style.JustifyContent
import io.github.bindglam.velia.style.Length
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.OutlineStyle
import io.github.bindglam.velia.style.ScrollbarStyle
import io.github.bindglam.velia.style.Style
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.Callout
import io.github.bindglam.velia.ui.Element
import io.github.bindglam.velia.ui.Flex
import io.github.bindglam.velia.ui.ItemIcon
import io.github.bindglam.velia.ui.Model3D
import io.github.bindglam.velia.ui.ModelPart
import io.github.bindglam.velia.ui.OverlayPortal
import io.github.bindglam.velia.ui.ProjectedAnchor
import io.github.bindglam.velia.ui.ScrollArea
import io.github.bindglam.velia.ui.Text
import io.github.bindglam.velia.ui.View
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

object WeaponsDemoApp {

    private data class WeaponEntry(
        val id: String,
        val title: String,
        val subtitle: String,
        val materialTag: String,
        val description: String,
        val material: Material,
        val coreMaterial: Material,
        val coreDesc: String,
        val bladeDesc: String,
    )

    fun create(): UiApp {
        val weapons = buildWeapons()
        val selectedWeapon = State.mutable<WeaponEntry?>(null)
        val hoveredPart = State.mutable<String?>(null)
        val scrollOffset = State.mutable(0f)

        val panelBg = Rgba.hex(0x16213E, 0.86f)
        val rowBg = Rgba.hex(0x1E2C4F, 0.72f)
        val rowHover = Rgba.hex(0x2B3F70, 0.90f)
        val accent = Rgba.hex(0xFFB84D)

        return UiApp.builder("velia-weapons-demo", View { ctx ->
            val selected = ctx.watch(selectedWeapon)
            val activePart = ctx.watch(hoveredPart)

            Flex.rowBuilder()
                .justify(JustifyContent.CENTER)
                .align(AlignItems.CENTER)
                .gap(18f)
                .modifier(Modifier.fill())
                .child(
                    Box.builder()
                        .key("list-panel")
                        .modifier(
                            Modifier.empty().size(520f, 660f)
                                .padding(20f)
                                .rounded(16f)
                                .background(panelBg)
                                .border(Border.of(1.5f, Rgba.hex(0x324B80, 0.75f)))
                                .transition(Transition.all(AnimationSpec.tween(5, Easing.EASE_OUT_CUBIC))),
                        )
                        .child(
                            Flex.columnBuilder()
                                .gap(12f)
                                .modifier(Modifier.fill())
                                .child(
                                    Text.of(
                                        Component.text("무기 도감", NamedTextColor.WHITE, TextDecoration.BOLD),
                                    ).key("menu-title")
                                        .fontSize(24f),
                                )
                                .child(
                                    ScrollArea.builder(
                                        Flex.columnBuilder()
                                            .gap(8f)
                                            .modifier(Modifier.empty().fillWidth())
                                            .children(weapons.map { w ->
                                                val isSel = selected?.id == w.id
                                                Box.builder()
                                                    .key("row-${w.id}")
                                                    .modifier(
                                                        Modifier.empty().fillWidth()
                                                            .height(Length.px(64f))
                                                            .padding(Insets.symmetric(8f, 12f))
                                                            .rounded(10f)
                                                            .background(rowBg)
                                                            .`when`(InteractionState.HOVERED, Style.background(rowHover))
                                                            .`when`(InteractionState.SELECTED, Style.border(Border.of(2f, accent)))
                                                            .selected(isSel)
                                                            .transition(Transition.all(AnimationSpec.tween(3, Easing.EASE_OUT_QUAD)))
                                                            .onClick {
                                                                selectedWeapon.set(w)
                                                                hoveredPart.set(null)
                                                            },
                                                    )
                                                    .child(
                                                        Flex.rowBuilder()
                                                            .align(AlignItems.CENTER)
                                                            .gap(12f)
                                                            .modifier(Modifier.fill())
                                                            .child(ItemIcon.of(ItemStack.of(w.material)).modifier(Modifier.empty().size(36f, 36f)))
                                                            .child(
                                                                Flex.columnBuilder()
                                                                    .gap(2f)
                                                                    .modifier(Modifier.empty().flexGrow(1f))
                                                                    .child(Text.of(Component.text(w.title, NamedTextColor.WHITE, TextDecoration.BOLD)).fontSize(15f))
                                                                    .child(Text.of(Component.text(w.subtitle, NamedTextColor.GRAY)).fontSize(12f))
                                                                    .build(),
                                                            )
                                                            .build(),
                                                    )
                                                    .build()
                                            })
                                            .build(),
                                    )
                                        .key("weapon-scroll")
                                        .scrollOffset(scrollOffset)
                                        .scrollbar(
                                            ScrollbarStyle.builder()
                                                .width(6f)
                                                .thumbDragColor(accent)
                                                .build(),
                                        )
                                        .modifier(Modifier.empty().fillWidth().height(Length.fraction(1f)))
                                        .build(),
                                )
                                .child(
                                    Text.of(Component.text("Shift — 메뉴 닫기", NamedTextColor.GRAY))
                                        .key("close-hint")
                                        .fontSize(12f),
                                )
                                .build(),
                        )
                        .build(),
                )
                .child(
                    if (selected != null) {
                        Box.builder()
                            .key("inspect-panel")
                            .modifier(
                                Modifier.empty().size(520f, 660f)
                                    .padding(22f)
                                    .rounded(16f)
                                    .background(panelBg)
                                    .border(Border.of(1.5f, Rgba.hex(0x324B80, 0.75f)))
                                    .transition(Transition.all(AnimationSpec.tween(5, Easing.EASE_OUT_CUBIC))),
                            )
                            .child(
                                Flex.columnBuilder()
                                    .gap(10f)
                                    .modifier(Modifier.fill())
                                    .child(Text.of(Component.text(selected.title, NamedTextColor.WHITE, TextDecoration.BOLD)).fontSize(22f))
                                    .child(Text.of(Component.text(selected.subtitle, NamedTextColor.GRAY)).fontSize(13f))
                                    .child(
                                        Box.of(Text.of(Component.text(selected.materialTag, NamedTextColor.GOLD, TextDecoration.BOLD)).fontSize(11f))
                                            .modifier(Modifier.empty().padding(Insets.symmetric(4f, 8f)).rounded(6f).background(Rgba.hex(0x2A3656, 0.9f))),
                                    )
                                    .child(Text.of(Component.text(selected.description, NamedTextColor.LIGHT_PURPLE)).fontSize(13f))
                                    .child(
                                        Model3D.builder()
                                            .key("inspect-model")
                                            .modifier(Modifier.empty().fillWidth().height(Length.fraction(1f)))
                                            .spinVelocity(Vec3.of(0f, 2.5f, 0f))
                                            .ambientGlow(Rgba.hex(0x3A66B8, 0.40f), 24f)
                                            .part(
                                                ModelPart.builder("blade")
                                                    .item(ItemStack.of(selected.material))
                                                    .localTransform(
                                                        Transform3D.IDENTITY
                                                            .withTranslation(Vec3.of(0f, 0.08f, 0f))
                                                            .withScale(Vec3.of(1.25f, 1.25f, 1.25f)),
                                                    )
                                                    .hitbox(Vec3.of(1.45f, 1.45f, 1.10f), Vec3.ZERO)
                                                    .hoverOutline(OutlineStyle.of(Rgba.hex(0xFFD166), 2f))
                                                    .onHoverEnter { hoveredPart.set("blade") }
                                                    .onHoverExit { if (hoveredPart.get() == "blade") hoveredPart.set(null) }
                                                    .build(),
                                            )
                                            .part(
                                                ModelPart.builder("core")
                                                    .item(ItemStack.of(selected.coreMaterial))
                                                    .localTransform(
                                                        Transform3D.IDENTITY
                                                            .withTranslation(Vec3.of(-0.72f, -0.52f, 0.15f))
                                                            .withScale(Vec3.of(0.55f, 0.55f, 0.55f)),
                                                    )
                                                    .hitbox(Vec3.of(1.30f, 1.30f, 1.30f), Vec3.ZERO)
                                                    .hoverOutline(OutlineStyle.of(Rgba.hex(0x4AA8FF), 2f))
                                                    .onHoverEnter { hoveredPart.set("core") }
                                                    .onHoverExit { if (hoveredPart.get() == "core") hoveredPart.set(null) }
                                                    .build(),
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .build()
                    } else {
                        Element.empty()
                    },
                )
                .child(
                    if (selected != null && activePart != null) {
                        val isCore = activePart == "core"
                        val title = if (isCore) "핵심 재료" else "무기 본체"
                        val desc = if (isCore) selected.coreDesc else selected.bladeDesc
                        OverlayPortal.of(
                            Callout.builder(
                                ProjectedAnchor.modelPart("inspect-model", activePart),
                                Box.builder()
                                    .modifier(
                                        Modifier.empty().width(Length.px(210f))
                                            .padding(10f)
                                            .rounded(8f)
                                            .background(Rgba.hex(0x0D1528, 0.94f))
                                            .border(Border.of(1f, accent)),
                                    )
                                    .child(
                                        Flex.columnBuilder()
                                            .gap(4f)
                                            .child(Text.of(Component.text(title, NamedTextColor.WHITE, TextDecoration.BOLD)).fontSize(14f))
                                            .child(Text.of(Component.text(desc, NamedTextColor.GRAY)).fontSize(12f))
                                            .build(),
                                    )
                                    .build(),
                            )
                                .offset(Vec2.of(90f, -14f))
                                .dot(accent, 4f)
                                .line(accent, 1.5f)
                                .build(),
                        )
                    } else {
                        Element.empty()
                    },
                )
                .build()
        })
            .viewport(Viewport(1920f, 1080f, 0f))
            .backdrop(BackdropConfig.builder().blurRadius(6f).vignetteStrength(0.65f).fadeTicks(4).build())
            .input(InputConfig.builder().closeOnSneak(true).lockMovement(true).hideFirstPersonHand(true).dragUsesItemUsePacket(true).build())
            .build()
    }

    private fun buildWeapons(): List<WeaponEntry> {
        val copperSword = Material.matchMaterial("COPPER_SWORD")
        val copperAxe = Material.matchMaterial("COPPER_AXE")
        val copperIngot = Material.matchMaterial("COPPER_INGOT") ?: Material.GOLD_INGOT
        val list = mutableListOf(
            WeaponEntry("wooden_sword", "나무 검", "검 · 기본 등급", "참나무", "나무로 제작한 가벼운 입문용 검입니다.", Material.WOODEN_SWORD, Material.OAK_PLANKS, "가벼운 균형을 잡아주는 참나무 판자 코어입니다.", "적당한 타격감을 지닌 나무 칼날입니다."),
            WeaponEntry("stone_sword", "돌 검", "검 · 조약돌", "조약돌", "단단한 조약돌을 깎아 만든 초반 전투용 검입니다.", Material.STONE_SWORD, Material.COBBLESTONE, "묵직한 무게 중심을 만드는 조약돌 코어입니다.", "초반 전투에 적합한 단단한 돌 칼날입니다."),
        )
        if (copperSword != null) {
            list.add(WeaponEntry("copper_sword", "구리 검", "검 · 구리 주괴", "구리", "구리 주괴로 단조한 금속 검입니다.", copperSword, copperIngot, "정련된 구리 주괴 코어입니다.", "은은한 광택을 띠는 구리 칼날입니다."))
        }
        list.addAll(
            listOf(
                WeaponEntry("iron_sword", "철 검", "검 · 균형 잡힌 표준", "철", "지속적인 전투에 적합한 단련된 철제 검입니다.", Material.IRON_SWORD, Material.IRON_INGOT, "단조된 철 주괴 코어입니다.", "날카롭게 제련된 철 칼날입니다."),
                WeaponEntry("golden_sword", "금 검", "검 · 빠른 공속 · 낮은 내구도", "금", "마법 부여 효율이 높은 화려한 의전용 검입니다.", Material.GOLDEN_SWORD, Material.GOLD_INGOT, "고순도 금 주괴 코어입니다.", "가볍고 빠르게 베어내는 금 칼날입니다."),
                WeaponEntry("diamond_sword", "다이아몬드 검", "검 · 높은 내구도", "다이아몬드", "오래가는 예리함으로 인정받는 결정질 검입니다.", Material.DIAMOND_SWORD, Material.DIAMOND, "정교하게 가공된 다이아몬드 코어입니다.", "높은 내구도와 절삭력을 지닌 다이아몬드 칼날입니다."),
                WeaponEntry("netherite_sword", "네더라이트 검", "검 · 최상위 합금", "네더라이트", "용암에도 타지 않는 최상급 합금 검입니다.", Material.NETHERITE_SWORD, Material.NETHERITE_INGOT, "고대 잔해로 제련한 네더라이트 주괴 코어입니다.", "최대 화력을 발휘하는 네더라이트 칼날입니다."),
                WeaponEntry("wooden_axe", "나무 도끼", "도끼 · 기본 등급", "참나무", "벌목과 가벼운 교전에 쓰이는 기본 손도끼입니다.", Material.WOODEN_AXE, Material.OAK_PLANKS, "가볍게 다루기 좋은 참나무 판자 코어입니다.", "나무를 베기 좋은 넓은 목재 도끼날입니다."),
                WeaponEntry("stone_axe", "돌 도끼", "도끼 · 조약돌", "조약돌", "조약돌을 다듬어 만든 묵직한 도끼입니다.", Material.STONE_AXE, Material.COBBLESTONE, "견고한 채석 조약돌 코어입니다.", "벌목과 방패 파쇄에 유용한 넓은 돌 도끼날입니다."),
            ),
        )
        if (copperAxe != null) {
            list.add(WeaponEntry("copper_axe", "구리 도끼", "도끼 · 구리 주괴", "구리", "균형 잡힌 무게의 구리 합금 도끼입니다.", copperAxe, copperIngot, "주조된 구리 주괴 코어입니다.", "강한 내려찍기에 적합한 구리 도끼날입니다."))
        }
        list.addAll(
            listOf(
                WeaponEntry("iron_axe", "철 도끼", "도끼 · 균형 잡힌 표준", "철", "전투와 벌목 모두 믿음직한 철제 도끼입니다.", Material.IRON_AXE, Material.IRON_INGOT, "제련된 철 주괴 코어입니다.", "방어구와 방패를 가르는 단단한 철 도끼날입니다."),
                WeaponEntry("golden_axe", "금 도끼", "도끼 · 빠른 속도 · 낮은 내구도", "금", "작업 속도가 매우 빠른 화려한 금 도끼입니다.", Material.GOLDEN_AXE, Material.GOLD_INGOT, "도금된 고순도 금 주괴 코어입니다.", "빠르게 휘두를 수 있는 금 도끼날입니다."),
                WeaponEntry("diamond_axe", "다이아몬드 도끼", "도끼 · 높은 내구도", "다이아몬드", "강력한 타격을 견디는 경화 다이아몬드 도끼입니다.", Material.DIAMOND_AXE, Material.DIAMOND, "순수 다이아몬드 결정 코어입니다.", "방패를 손쉽게 무력화하는 다이아몬드 도끼날입니다."),
                WeaponEntry("netherite_axe", "네더라이트 도끼", "도끼 · 최상위 합금", "네더라이트", "화염에 견디며 압도적인 내구도를 갖춘 최상급 도끼입니다.", Material.NETHERITE_AXE, Material.NETHERITE_INGOT, "강화된 네더라이트 합금 코어입니다.", "강력한 일격을 가하는 묵직한 네더라이트 도끼날입니다."),
            ),
        )
        return list
    }
}
