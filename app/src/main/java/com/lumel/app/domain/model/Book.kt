package com.lumel.app.domain.model

data class Book(
    val id: Long = 0L,
    val title: String,
    val author: String? = null,
    val currentPage: Int = 0,
    val chapters: List<Chapter> = emptyList(),
    val createdAtEpochMillis: Long
) {

    init {
        require(title.isNotBlank()) {
            "Book title cannot be empty"
        }

        require(currentPage >= 0) {
            "Current page cannot be negative"
        }

        require(createdAtEpochMillis >= 0) {
            "Creation date cannot be negative"
        }

        if (chapters.isEmpty()) {
            require(currentPage == 0) {
                "A book without chapters cannot have progress"
            }
        } else {
            val orderedChapters = chapters.sortedBy {
                it.position
            }

            require(orderedChapters.first().startPage == 1) {
                "The first chapter must start at page 1"
            }

            require(
                orderedChapters.map { it.position } ==
                        (1..orderedChapters.size).toList()
            ) {
                "Chapter positions must be consecutive"
            }

            require(
                orderedChapters.zipWithNext().all { (previous, next) ->
                    next.startPage == previous.endPage + 1
                }
            ) {
                "Chapter pages cannot have gaps or overlaps"
            }

            require(currentPage <= orderedChapters.last().endPage) {
                "Current page exceeds the book's total pages"
            }
        }
    }

    val totalPages: Int
        get() = chapters.maxOfOrNull { it.endPage } ?: 0

    val remainingPages: Int
        get() = (totalPages - currentPage).coerceAtLeast(0)

    val progressPercentage: Double
        get() {
            if (totalPages == 0) return 0.0

            return (
                    currentPage.toDouble() / totalPages * 100.0
                    ).coerceIn(0.0, 100.0)
        }

    val status: BookStatus
        get() = when {
            totalPages == 0 -> BookStatus.NOT_STARTED
            currentPage == 0 -> BookStatus.NOT_STARTED
            currentPage >= totalPages -> BookStatus.COMPLETED
            else -> BookStatus.IN_PROGRESS
        }
}