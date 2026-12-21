package com.lumel.app.domain.model

data class Chapter(
    val id: Long = 0L,
    val title: String,
    val startPage: Int,
    val endPage: Int,
    val position: Int
)  {
    init {
        require(title.isNotBlank()) {
            "Chapter title cannot be empty"
        }

        require(startPage >= 1) {
            "Start page must be greater than zero"
        }

        require(endPage >= startPage) {
            "End page cannot be before start page"
        }

        require(position >= 1) {
            "Chapter position must be greater than zero"
        }
    }
    val totalPages: Int
        get() = endPage - startPage + 1

    fun pagesRead(currentPage: Int): Int {
        return when {
            currentPage < startPage -> 0
            currentPage >= endPage -> totalPages
            else -> currentPage - startPage + 1
        }
    }

    fun progressPercentage(currentPage: Int): Double {
        return pagesRead(currentPage).toDouble() /
                totalPages * 100.0
    }

    fun status(currentPage: Int): ChapterStatus {
        return when {
            currentPage < startPage ->
                ChapterStatus.NOT_STARTED

            currentPage >= endPage ->
                ChapterStatus.COMPLETED

            else ->
                ChapterStatus.IN_PROGRESS
        }
    }
}