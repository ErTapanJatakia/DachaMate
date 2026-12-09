package com.dachamate.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlantKnowledgeBaseTest {
    @Test
    fun offlineLibraryContainsCoreGardenCrops() {
        val guides = PlantKnowledgeBase.all("ru-RU")
        assertTrue(guides.size >= 10)
        assertTrue(guides.any { it.id == "tomato" })
        assertTrue(guides.any { it.id == "cucumber" })
        assertTrue(guides.any { it.id == "carrot" })
    }

    @Test
    fun searchFindsRussianAndEnglishPlantNames() {
        assertTrue(PlantKnowledgeBase.search("томат", "ru-RU").any { it.id == "tomato" })
        assertTrue(PlantKnowledgeBase.search("tomato", "en-IN").any { it.id == "tomato" })
    }

    @Test
    fun blankSearchReturnsEntireLibrary() {
        assertTrue(PlantKnowledgeBase.search(" ", "en-IN").size == PlantKnowledgeBase.all("en-IN").size)
    }

    @Test
    fun unknownPlantIdReturnsNoGuide() {
        assertTrue(PlantKnowledgeBase.find("not-a-plant") == null)
    }
}
