package nl.bartoostveen.aoc.util

import java.util.Queue

fun <T> queueOf() = ArrayDeque<T>()
fun <T> queueOf(list: Iterable<T>) = ArrayDeque<T>().also { it.addAll(list) }
fun <T> Iterable<T>.toQueue() = ArrayDeque<T>().also { it.addAll(this) }
fun <T> queueOf(initial: T) = ArrayDeque<T>().also { it.add(initial) }
fun <T> queueOf(vararg elements: T) = ArrayDeque<T>().also { it.addAll(elements) }

inline fun <T> ArrayDeque<T>.drain(block: (T) -> Unit) {
    while (isNotEmpty()) block(removeLast())
}

inline fun <T> Queue<T>.drain(block: (T) -> Unit) {
    while (isNotEmpty()) block(remove()!!)
}
