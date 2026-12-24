package com.dachamate.app.data

/** Applies the active garden boundary consistently before export formatting. */
object GardenExportScope {
    fun <T> forGarden(
        records: List<T>,
        selectedGardenId: String,
        recordGardenId: (T) -> String,
    ): List<T> = records.filter { recordGardenId(it) == selectedGardenId }
}
