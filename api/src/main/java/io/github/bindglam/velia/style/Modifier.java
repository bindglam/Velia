package io.github.bindglam.velia.style;

import io.github.bindglam.velia.animation.Transition;
import io.github.bindglam.velia.event.EventListenerBinding;
import io.github.bindglam.velia.event.EventPhase;
import io.github.bindglam.velia.event.UiEvent;
import io.github.bindglam.velia.event.UiEventHandler;
import io.github.bindglam.velia.geometry.Insets;
import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Transform2D;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Modifier {
    private static final Modifier EMPTY = new Modifier(
            Style.EMPTY,
            Map.of(),
            List.of(),
            List.of(),
            null,
            null,
            null
    );

    private final Style style;
    private final Map<InteractionState, Style> stateStyles;
    private final List<Transition> transitions;
    private final List<EventListenerBinding<?>> eventListeners;
    private final @Nullable Boolean selected;
    private final @Nullable Boolean disabled;
    private final @Nullable Boolean focusable;

    private Modifier(
            @NotNull Style style,
            @NotNull Map<InteractionState, Style> stateStyles,
            @NotNull List<Transition> transitions,
            @NotNull List<EventListenerBinding<?>> eventListeners,
            @Nullable Boolean selected,
            @Nullable Boolean disabled,
            @Nullable Boolean focusable
    ) {
        this.style = style;
        this.stateStyles = stateStyles;
        this.transitions = transitions;
        this.eventListeners = eventListeners;
        this.selected = selected;
        this.disabled = disabled;
        this.focusable = focusable;
    }

    public static @NotNull Modifier empty() {
        return EMPTY;
    }

    public static @NotNull Modifier fill() {
        return EMPTY.fillSize();
    }

    public @NotNull Modifier then(@NotNull Modifier other) {
        Objects.requireNonNull(other, "other");
        if (other == EMPTY) return this;
        if (this == EMPTY) return other;

        Style mergedStyle = this.style.merge(other.style);

        EnumMap<InteractionState, Style> mergedStates = new EnumMap<>(InteractionState.class);
        mergedStates.putAll(this.stateStyles);
        for (Map.Entry<InteractionState, Style> entry : other.stateStyles.entrySet()) {
            mergedStates.merge(entry.getKey(), entry.getValue(), Style::merge);
        }

        List<Transition> mergedTransitions = new ArrayList<>(this.transitions.size() + other.transitions.size());
        mergedTransitions.addAll(this.transitions);
        mergedTransitions.addAll(other.transitions);

        List<EventListenerBinding<?>> mergedListeners = new ArrayList<>(this.eventListeners.size() + other.eventListeners.size());
        mergedListeners.addAll(this.eventListeners);
        mergedListeners.addAll(other.eventListeners);

        return new Modifier(
                mergedStyle,
                Map.copyOf(mergedStates),
                List.copyOf(mergedTransitions),
                List.copyOf(mergedListeners),
                other.selected != null ? other.selected : this.selected,
                other.disabled != null ? other.disabled : this.disabled,
                other.focusable != null ? other.focusable : this.focusable
        );
    }

    public @NotNull Modifier style(@NotNull Style style) {
        return new Modifier(this.style.merge(style), stateStyles, transitions, eventListeners, selected, disabled, focusable);
    }

    public @NotNull Modifier size(@NotNull Length width, @NotNull Length height) {
        return style(Style.builder().width(width).height(height).build());
    }

    public @NotNull Modifier size(float widthPx, float heightPx) {
        return size(Length.px(widthPx), Length.px(heightPx));
    }

    public @NotNull Modifier width(@NotNull Length width) {
        return style(Style.builder().width(width).build());
    }

    public @NotNull Modifier height(@NotNull Length height) {
        return style(Style.builder().height(height).build());
    }

    public @NotNull Modifier fillWidth() {
        return width(Length.fill());
    }

    public @NotNull Modifier fillHeight() {
        return height(Length.fill());
    }

    public @NotNull Modifier fillSize() {
        return size(Length.fill(), Length.fill());
    }

    public @NotNull Modifier margin(@NotNull Insets margin) {
        return style(Style.builder().margin(margin).build());
    }

    public @NotNull Modifier padding(@NotNull Insets padding) {
        return style(Style.builder().padding(padding).build());
    }

    public @NotNull Modifier padding(float all) {
        return padding(Insets.all(all));
    }

    public @NotNull Modifier position(@NotNull PositionType type) {
        return style(Style.builder().positionType(type).build());
    }

    public @NotNull Modifier absolute(@Nullable Length left, @Nullable Length top) {
        return style(Style.builder().positionType(PositionType.ABSOLUTE).left(left).top(top).build());
    }

    public @NotNull Modifier justify(@NotNull JustifyContent justify) {
        return style(Style.builder().justifyContent(justify).build());
    }

    public @NotNull Modifier align(@NotNull AlignItems align) {
        return style(Style.builder().alignItems(align).build());
    }

    public @NotNull Modifier flexGrow(float flexGrow) {
        return style(Style.builder().flexGrow(flexGrow).build());
    }

    public @NotNull Modifier flexShrink(float flexShrink) {
        return style(Style.builder().flexShrink(flexShrink).build());
    }

    public @NotNull Modifier gap(float gap) {
        return style(Style.builder().gap(gap).build());
    }

    public @NotNull Modifier overflow(@NotNull Overflow overflow) {
        return style(Style.builder().overflow(overflow).build());
    }

    public @NotNull Modifier zIndex(int zIndex) {
        return style(Style.builder().zIndex(zIndex).build());
    }

    public @NotNull Modifier pointerEvents(@NotNull PointerEvents pointerEvents) {
        return style(Style.builder().pointerEvents(pointerEvents).build());
    }

    public @NotNull Modifier background(@NotNull Rgba background) {
        return style(Style.builder().background(background).build());
    }

    public @NotNull Modifier border(@NotNull Border border) {
        return style(Style.builder().border(border).build());
    }

    public @NotNull Modifier rounded(@NotNull CornerRadius radius) {
        return style(Style.builder().cornerRadius(radius).build());
    }

    public @NotNull Modifier rounded(float radius) {
        return rounded(CornerRadius.all(radius));
    }

    public @NotNull Modifier shadow(@NotNull Shadow shadow) {
        return style(Style.builder().shadow(shadow).build());
    }

    public @NotNull Modifier opacity(float opacity) {
        return style(Style.builder().opacity(opacity).build());
    }

    public @NotNull Modifier transform(@NotNull Transform2D transform) {
        return style(Style.builder().transform(transform).build());
    }

    public @NotNull Modifier font(@NotNull Key font) {
        return style(Style.builder().font(font).build());
    }

    public @NotNull Modifier fontSize(float fontSize) {
        return style(Style.builder().fontSize(fontSize).build());
    }

    public @NotNull Modifier textColor(@NotNull Rgba textColor) {
        return style(Style.builder().textColor(textColor).build());
    }

    public @NotNull Modifier textAlign(@NotNull TextAlign textAlign) {
        return style(Style.builder().textAlign(textAlign).build());
    }

    public @NotNull Modifier when(@NotNull InteractionState state, @NotNull Style override) {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(override, "override");
        EnumMap<InteractionState, Style> next = new EnumMap<>(InteractionState.class);
        next.putAll(this.stateStyles);
        next.merge(state, override, Style::merge);
        return new Modifier(style, Map.copyOf(next), transitions, eventListeners, selected, disabled, focusable);
    }

    public @NotNull Modifier transition(@NotNull Transition transition) {
        Objects.requireNonNull(transition, "transition");
        List<Transition> next = new ArrayList<>(this.transitions.size() + 1);
        next.addAll(this.transitions);
        next.add(transition);
        return new Modifier(style, stateStyles, List.copyOf(next), eventListeners, selected, disabled, focusable);
    }

    public @NotNull Modifier selected(boolean selected) {
        return new Modifier(style, stateStyles, transitions, eventListeners, selected, disabled, focusable);
    }

    public @NotNull Modifier disabled(boolean disabled) {
        return new Modifier(style, stateStyles, transitions, eventListeners, selected, disabled, focusable);
    }

    public @NotNull Modifier focusable(boolean focusable) {
        return new Modifier(style, stateStyles, transitions, eventListeners, selected, disabled, focusable);
    }

    public <E extends UiEvent> @NotNull Modifier on(
            @NotNull Class<E> eventType,
            @NotNull EventPhase phase,
            @NotNull UiEventHandler<E> handler
    ) {
        List<EventListenerBinding<?>> next = new ArrayList<>(this.eventListeners.size() + 1);
        next.addAll(this.eventListeners);
        next.add(EventListenerBinding.of(eventType, phase, handler));
        return new Modifier(style, stateStyles, transitions, List.copyOf(next), selected, disabled, focusable);
    }

    public @NotNull Modifier onClick(@NotNull UiEventHandler<UiEvent.Click> handler) {
        return on(UiEvent.Click.class, EventPhase.BUBBLE, handler);
    }

    public @NotNull Modifier onPointerDown(@NotNull UiEventHandler<UiEvent.PointerDown> handler) {
        return on(UiEvent.PointerDown.class, EventPhase.BUBBLE, handler);
    }

    public @NotNull Modifier onPointerUp(@NotNull UiEventHandler<UiEvent.PointerUp> handler) {
        return on(UiEvent.PointerUp.class, EventPhase.BUBBLE, handler);
    }

    public @NotNull Modifier onPointerMove(@NotNull UiEventHandler<UiEvent.PointerMove> handler) {
        return on(UiEvent.PointerMove.class, EventPhase.BUBBLE, handler);
    }

    public @NotNull Modifier onPointerEnter(@NotNull UiEventHandler<UiEvent.PointerEnter> handler) {
        return on(UiEvent.PointerEnter.class, EventPhase.TARGET, handler);
    }

    public @NotNull Modifier onPointerLeave(@NotNull UiEventHandler<UiEvent.PointerLeave> handler) {
        return on(UiEvent.PointerLeave.class, EventPhase.TARGET, handler);
    }

    public @NotNull Modifier onDragStart(@NotNull UiEventHandler<UiEvent.DragStart> handler) {
        return on(UiEvent.DragStart.class, EventPhase.BUBBLE, handler);
    }

    public @NotNull Modifier onDragMove(@NotNull UiEventHandler<UiEvent.DragMove> handler) {
        return on(UiEvent.DragMove.class, EventPhase.BUBBLE, handler);
    }

    public @NotNull Modifier onDragEnd(@NotNull UiEventHandler<UiEvent.DragEnd> handler) {
        return on(UiEvent.DragEnd.class, EventPhase.BUBBLE, handler);
    }

    public @NotNull Modifier onWheel(@NotNull UiEventHandler<UiEvent.Wheel> handler) {
        return on(UiEvent.Wheel.class, EventPhase.BUBBLE, handler);
    }

    public @NotNull Style style() { return style; }
    public @NotNull Map<InteractionState, Style> stateStyles() { return stateStyles; }
    public @NotNull List<Transition> transitions() { return transitions; }
    public @NotNull List<EventListenerBinding<?>> eventListeners() { return eventListeners; }
    public @Nullable Boolean isSelected() { return selected; }
    public @Nullable Boolean isDisabled() { return disabled; }
    public @Nullable Boolean isFocusable() { return focusable; }
}
