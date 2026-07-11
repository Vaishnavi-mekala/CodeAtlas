package com.example.dsasolver.model

/**
 * Linked List implementation for a Music Playlist.
 * Demonstrates pointer manipulation and dynamic structure.
 */
data class Song(val id: Int, val title: String, var next: Song? = null)

class PlaylistManager {
    private var head: Song? = null
    private var songCounter = 1

    fun addSong(title: String) {
        val newSong = Song(songCounter++, title)
        if (head == null) {
            head = newSong
        } else {
            var current = head
            while (current?.next != null) {
                current = current.next
            }
            current?.next = newSong
        }
    }

    fun removeHead() {
        head = head?.next
    }

    fun getAllSongs(): List<Song> {
        val list = mutableListOf<Song>()
        var current = head
        while (current != null) {
            list.add(current)
            current = current.next
        }
        return list
    }
}
