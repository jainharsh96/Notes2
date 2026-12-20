package com.notes.shared.utils

/**
 * Marks a function or class that may only be used from debug builds (e.g. testing helpers).
 *
 * The definition itself is allowed in any build. Every *call* (or, for a class, every use: constructor, type, member) is a compile error in release builds;
 * debug builds opt in automatically (see the `DebugOnly` block in the root build.gradle.kts).
 * Annotating the calling function with `@DebugOnly` too moves the restriction to its own callers.
 */
@RequiresOptIn(
    message = "@DebugOnly code cannot be used in release builds. Remove this usage.",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
annotation class DebugOnly
