package com.tobiasfu.whiteneyexplorer.data.remote

enum class ArtworkSort(val value: String, val label: String) {
    DEFAULT("", "Default"),
    TITLE_ASC("title asc", "Title A–Z"),
    TITLE_DESC("title desc", "Title Z–A"),
    DATE_ASC("sort_date asc", "Date Ascending"),
    DATE_DESC("sort_date desc", "Date Descending"),
    RANDOM("random", "Random")
}
