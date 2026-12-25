package com.example.games.wordladder

import java.util.LinkedList
import java.util.Queue

object WordGraphEngine {

  /**
   * Check if two words of identical length differ by exactly one character
   */
  fun differsByOneLetter(a: String, b: String): Boolean {
    if (a.length != b.length) return false
    var diff = 0
    for (i in a.indices) {
      if (a[i] != b[i]) {
        diff++
        if (diff > 1) return false
      }
    }
    return diff == 1
  }

  /**
   * Return which index differs between two words
   */
  fun getDifferentIndex(a: String, b: String): Int {
    if (a.length != b.length) return -1
    for (i in a.indices) {
      if (a[i] != b[i]) return i
    }
    return -1
  }

  /**
   * Return all valid dictionary words that differ by one letter from the given word
   */
  fun getNeighbors(word: String): List<String> {
    val upper = word.uppercase()
    val dict = WordDictionary.getAllWordsForLength(upper.length)
    return dict.filter { candidate -> differsByOneLetter(upper, candidate) }
  }

  /**
   * Breadth-First Search (BFS) to find the shortest path between start and target word
   */
  fun findShortestPath(start: String, target: String): List<String>? {
    val s = start.uppercase()
    val t = target.uppercase()
    if (s.length != t.length) return null
    if (s == t) return listOf(s)

    val dict = WordDictionary.getAllWordsForLength(s.length)
    if (!dict.contains(s) || !dict.contains(t)) return null

    val queue: Queue<String> = LinkedList()
    val visited: MutableSet<String> = mutableSetOf(s)
    val parentMap: MutableMap<String, String> = mutableMapOf()

    queue.add(s)

    while (queue.isNotEmpty()) {
      val current = queue.poll() ?: break
      if (current == t) {
        // Reconstruct path
        val path = mutableListOf<String>()
        var curr: String? = t
        while (curr != null) {
          path.add(0, curr)
          curr = parentMap[curr]
        }
        return path
      }

      val neighbors = getNeighbors(current)
      for (neighbor in neighbors) {
        if (!visited.contains(neighbor)) {
          visited.add(neighbor)
          parentMap[neighbor] = current
          queue.add(neighbor)
        }
      }
    }

    return null
  }

  /**
   * Calculate bot's next move based on difficulty
   */
  fun computeBotMove(
    currentWord: String,
    targetWord: String,
    difficulty: String,
    historyWords: Set<String>
  ): String? {
    val current = currentWord.uppercase()
    val target = targetWord.uppercase()

    // If already one step away, take the winning step immediately
    if (differsByOneLetter(current, target)) {
      return target
    }

    val neighbors = getNeighbors(current).filter { !historyWords.contains(it) }
    if (neighbors.isEmpty()) {
      // If no unvisited neighbors, allow revisiting to avoid being stuck
      val allNeighbors = getNeighbors(current)
      if (allNeighbors.isEmpty()) return null
      return allNeighbors.random()
    }

    val path = findShortestPath(current, target)

    return when (difficulty.uppercase()) {
      "HARD" -> {
        // Always take the optimal BFS step if path exists
        if (path != null && path.size >= 2) {
          path[1]
        } else {
          // Fallback: pick neighbor closest (fewest letter differences) to target
          neighbors.minByOrNull { neighbor -> letterDistance(neighbor, target) } ?: neighbors.random()
        }
      }
      "MEDIUM" -> {
        // 70% chance of optimal step, 30% chance of plausible alternative
        val roll = (1..100).random()
        if (roll <= 70 && path != null && path.size >= 2) {
          path[1]
        } else {
          val goodNeighbors = neighbors.sortedBy { letterDistance(it, target) }
          goodNeighbors.take(2).random()
        }
      }
      else -> { // "EASY"
        // 40% optimal, otherwise random valid neighbor
        val roll = (1..100).random()
        if (roll <= 40 && path != null && path.size >= 2) {
          path[1]
        } else {
          neighbors.random()
        }
      }
    }
  }

  private fun letterDistance(a: String, b: String): Int {
    if (a.length != b.length) return 999
    var count = 0
    for (i in a.indices) {
      if (a[i] != b[i]) count++
    }
    return count
  }
}
