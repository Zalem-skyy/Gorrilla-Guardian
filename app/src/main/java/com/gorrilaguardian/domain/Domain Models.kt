package com.gorillaguardian.domain

/**
 * 1. THE STATUS
 * An Enum restricts the states to exactly these three options.
 * We include a helper function to easily "cycle" to the next state,
 * which is perfect for your "1-tap update" rule.
 */
enum class Status {
    TODO,
    WORKING,
    DONE;

    // This handles the cyclic state transition.
    // If it's DONE, tapping it resets it back to TODO.
    fun next(): Status {
        return when (this) {
            TODO -> WORKING
            WORKING -> DONE
            DONE -> TODO
        }
    }
}

/**
 * 2. THE SUBJECT
 * The simplest entity. Just a unique ID and a name.
 */
data class Subject(
    val id: String, // We will use a random UUID (like "123e4567-e89b...") for this later
    val name: String
)

/**
 * 3. THE WORK ITEM
 * This is where the magic happens. It belongs to a Subject, has a state,
 * and tracks time so the app can quietly judge if you are procrastinating.
 */
data class WorkItem(
    val id: String,
    val subjectId: String, // Links this item to its parent Subject
    val name: String,
    val status: Status = Status.TODO,
    val lastUpdated: Long = System.currentTimeMillis(), // Stored as Unix timestamp (milliseconds)
    val nextAction: String = "" // The tiny 30-min task string
) {
    /**
     * THE GUARDIAN LOGIC (Business Rule)
     * This function checks if an item is "stale".
     * Rule: It is ONLY stale if it's currently WORKING, and older than X days.
     * * Passing in `currentTimeMillis` makes this pure and easily testable
     * (you can fake the current time in tests).
     */
    fun isStale(currentTimeMillis: Long, thresholdDays: Int = 5): Boolean {
        // If you aren't actively claiming to work on it, it can't be stale.
        if (status != Status.WORKING) return false

        // Calculate how many milliseconds are in our threshold (e.g., 5 days)
        val thresholdMillis = thresholdDays * 24 * 60 * 60 * 1000L

        // Is the time difference greater than the threshold?
        return (currentTimeMillis - lastUpdated) > thresholdMillis
    }
}