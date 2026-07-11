package com.example.dsasolver.model

import java.util.Stack

/**
 * A real-world implementation of Browser History using two stacks.
 * This is a classic DSA problem used in actual browser engineering.
 */
class BrowserHistory(homepage: String) {
    private val backStack = Stack<String>()
    private val forwardStack = Stack<String>()
    private var current: String = homepage

    fun visit(url: String) {
        backStack.push(current)
        current = url
        forwardStack.clear() // Clearing forward history on new visit
    }

    fun back(): String? {
        if (backStack.isEmpty()) return null
        forwardStack.push(current)
        current = backStack.pop()
        return current
    }

    fun forward(): String? {
        if (forwardStack.isEmpty()) return null
        backStack.push(current)
        current = forwardStack.pop()
        return current
    }

    fun getCurrentPage(): String = current
    
    fun getFullHistory(): List<String> {
        return backStack.toList() + listOf(current) + forwardStack.toList().reversed()
    }
    
    fun getCurrentIndex(): Int = backStack.size
}
