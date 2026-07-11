package com.example.dsasolver.model

import java.util.LinkedList
import java.util.Queue

/**
 * Real-world implementation of a Task Scheduler using a Queue (FIFO).
 * Used in Operating Systems, Printer Spoolers, and Message Brokers.
 */
data class Task(val id: Int, val name: String, val priority: String)

class TaskScheduler {
    private val queue: Queue<Task> = LinkedList()
    private var taskCounter = 1

    fun addTask(name: String, priority: String = "Normal") {
        queue.add(Task(taskCounter++, name, priority))
    }

    fun processTask(): Task? {
        return queue.poll()
    }

    fun getPendingTasks(): List<Task> {
        return queue.toList()
    }

    fun isEmpty(): Boolean = queue.isEmpty()
}
