package com.github.jactor.rises.shared

fun <T> Boolean.whenTrue(callback: () -> T?): T? = takeIf { this }?.let { callback() }
fun <T> Boolean.whenFalse(callback: () -> T?): T? = takeIf { !this }?.let { callback() }
inline fun <T, R> T?.whenNotNull(callback: (T) -> R): R? = this?.let { callback(it) }
suspend inline fun <T, R> T?.doWhenNotNull(callback: suspend (T) -> R?): R? = this?.let { callback(it) }
