package com.dachamate.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LegalStatementsContentTest {

    @Test
    fun privacyStatementsRemovePublicIssueLinksAndPreserveExactContacts() {
        listOf(PRIVACY_SECTIONS_EN, PRIVACY_SECTIONS_RU).forEach { sections ->
            val combined = sections.joinToString("\n") { "${it.heading}\n${it.body}" }
            assertFalse(combined.contains("public issue", ignoreCase = true))
            assertFalse(combined.contains("открытом обращении", ignoreCase = true))
            assertFalse(combined.contains("github.com/ErTapanJatakia/DachaMate/issues", ignoreCase = true))
            assertTrue(sections.all { it.heading.isNotBlank() && it.body.isNotBlank() })
            assertTrue(sections.size >= 10)
        }

        // Exact English contact entries
        assertEquals(2, PRIVACY_CONTACTS_EN.size)
        val devEn = PRIVACY_CONTACTS_EN[0]
        assertEquals("Developer and Support Contact", devEn.title)
        assertEquals("Er. Tapan Jatakia (C.Eng.)", devEn.name)
        assertEquals("ertapanjatakia@yandex.com", devEn.email)
        assertEquals("+91 9664332984", devEn.phone)
        assertEquals("https://linktr.ee/ertapanjatakia", devEn.website)

        val dpoEn = PRIVACY_CONTACTS_EN[1]
        assertEquals("Data Protection Officer (DPO)", dpoEn.title)
        assertEquals("Er. Tapan Jatakia (C.Eng.)", dpoEn.name)
        assertEquals("cyber.litigation.advisor@gmail.com", dpoEn.email)
        assertEquals("+91 9664332984", dpoEn.phone)
        assertEquals("https://linktr.ee/ertapanjatakia", dpoEn.website)

        // Exact Russian contact details match English
        assertEquals(2, PRIVACY_CONTACTS_RU.size)
        assertEquals(devEn.email, PRIVACY_CONTACTS_RU[0].email)
        assertEquals(dpoEn.email, PRIVACY_CONTACTS_RU[1].email)
        assertEquals(devEn.phone, PRIVACY_CONTACTS_RU[0].phone)
        assertEquals(devEn.website, PRIVACY_CONTACTS_RU[0].website)
    }

    @Test
    fun accessibilityStatementsRemovePublicIssueLinksKeepNonCertificationClaimAndExactContact() {
        listOf(ACCESSIBILITY_SECTIONS_EN, ACCESSIBILITY_SECTIONS_RU).forEach { sections ->
            val combined = sections.joinToString("\n") { "${it.heading}\n${it.body}" }
            assertFalse(combined.contains("public issue", ignoreCase = true))
            assertFalse(combined.contains("Feedback and assistance", ignoreCase = true))
            assertFalse(combined.contains("Обратная связь и помощь", ignoreCase = true))
            assertFalse(combined.contains("github.com/ErTapanJatakia/DachaMate/issues", ignoreCase = true))
            assertTrue(sections.all { it.heading.isNotBlank() && it.body.isNotBlank() })
        }

        // Preserve non-certification disclosure explicitly
        val enBody = ACCESSIBILITY_SECTIONS_EN.joinToString("\n") { it.body }
        assertTrue(enBody.contains("not a certification", ignoreCase = true))
        val ruBody = ACCESSIBILITY_SECTIONS_RU.joinToString("\n") { it.body }
        assertTrue(ruBody.contains("не сертификацией", ignoreCase = true))

        // Exact contact details
        assertEquals(1, ACCESSIBILITY_CONTACTS_EN.size)
        val contactEn = ACCESSIBILITY_CONTACTS_EN[0]
        assertEquals("Accessibility Support and WCAG Auditor", contactEn.title)
        assertEquals("Er. Tapan Jatakia (C.Eng.)", contactEn.name)
        assertEquals("cyber.litigation.advisor@gmail.com", contactEn.email)
        assertEquals("+91 9664332984", contactEn.phone)
        assertEquals("https://linktr.ee/ertapanjatakia", contactEn.website)

        assertEquals(1, ACCESSIBILITY_CONTACTS_RU.size)
        assertEquals(contactEn.email, ACCESSIBILITY_CONTACTS_RU[0].email)
        assertEquals(contactEn.phone, ACCESSIBILITY_CONTACTS_RU[0].phone)
        assertEquals(contactEn.website, ACCESSIBILITY_CONTACTS_RU[0].website)
    }
}
