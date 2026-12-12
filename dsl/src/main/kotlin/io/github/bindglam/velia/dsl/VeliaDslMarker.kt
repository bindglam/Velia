package io.github.bindglam.velia.dsl

/** Marks Velia Kotlin DSL scopes to prevent unintended outer-receiver access. */
@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.TYPE)
annotation class VeliaDsl
