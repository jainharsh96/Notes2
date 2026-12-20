package com.notes.shared.utils

/**
 * Marks temporary testing code (hardcoded calls, values, classes) that must not ship.
 *
 * Debug builds are unaffected. Any release build fails while this annotation is used in
 * non-test, non-debug source code (see `checkRemoveBeforeRelease` in the root build.gradle.kts).
 *
 * @RemoveBeforeRelease class FakeRepo
 * @RemoveBeforeRelease("hardcoded") val isPremium = true
 * @RemoveBeforeRelease fakeLogin()   // a single call works too
 */
@Retention(AnnotationRetention.SOURCE)
@Target(
    AnnotationTarget.CLASS,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.FIELD,
    AnnotationTarget.LOCAL_VARIABLE,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.CONSTRUCTOR,
    AnnotationTarget.EXPRESSION,
)
annotation class RemoveBeforeRelease(val reason: String = "")