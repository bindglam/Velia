package io.github.bindglam.velia.dsl

import io.github.bindglam.velia.reactive.Derived
import io.github.bindglam.velia.reactive.MutableState
import io.github.bindglam.velia.reactive.State
import io.github.bindglam.velia.ui.BuildContext
import java.util.function.Supplier
import kotlin.reflect.KProperty

/** Creates a reactive [MutableState]. */
fun <T> mutableState(initialValue: T): MutableState<T> = State.mutable(initialValue)

/** Creates a reactive [Derived] state computed from [dependencies]. */
fun <T> derivedState(vararg dependencies: State<*>, computation: () -> T): Derived<T> =
    State.derived(Supplier { computation() }, *dependencies)

/** Property delegate read support for [State]. */
operator fun <T> State<T>.getValue(thisRef: Any?, property: KProperty<*>): T = get()

/** Property delegate write support for [MutableState]. */
operator fun <T> MutableState<T>.setValue(thisRef: Any?, property: KProperty<*>, value: T) = set(value)

/** Remembers or initializes node-scoped [MutableState] on [BuildContext]. */
fun <T> BuildContext.remember(id: String, initialValue: () -> T): MutableState<T> =
    rememberState(id, Supplier { initialValue() })
