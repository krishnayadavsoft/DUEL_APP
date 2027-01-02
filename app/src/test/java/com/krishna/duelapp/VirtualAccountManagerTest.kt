package com.krishna.duelapp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class VirtualAccountManagerTest {
    private lateinit var context: Context
    private lateinit var manager: VirtualAccountManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("virtual_account_profiles", Context.MODE_PRIVATE)
            .edit().clear().commit()
        File(context.filesDir, "virtual_accounts").deleteRecursively()
        manager = VirtualAccountManager(context)
    }

    @After
    fun tearDown() {
        context.getSharedPreferences("virtual_account_profiles", Context.MODE_PRIVATE)
            .edit().clear().commit()
        File(context.filesDir, "virtual_accounts").deleteRecursively()
    }

    @Test
    fun createsProfilesWithDistinctPrivateDirectories() {
        val first = manager.ensureDefault()
        val second = manager.create("Work")
        assertNotEquals(first.id, second.id)
        assertNotEquals(first.dataDirectory.canonicalPath, second.dataDirectory.canonicalPath)
        assertTrue(first.dataDirectory.isDirectory)
        assertTrue(second.dataDirectory.isDirectory)
        assertEquals(2, manager.list().size)
    }

    @Test
    fun selectionAndRenamePersist() {
        val first = manager.ensureDefault()
        val second = manager.create("Games")
        assertTrue(manager.select(second.id))
        assertEquals(second.id, manager.selectedId())
        assertTrue(manager.rename(second.id, "Games 2"))
        assertEquals("Games 2", manager.list().first { it.id == second.id }.name)
        assertEquals(first.id, manager.list().first().id)
    }

    @Test
    fun deletingProfileRemovesItsPrivateDirectoryAndSelectsAnother() {
        val first = manager.ensureDefault()
        val second = manager.create("Temporary")
        assertTrue(manager.select(second.id))
        assertTrue(manager.delete(second.id))
        assertFalse(second.dataDirectory.exists())
        assertEquals(first.id, manager.selectedId())
        assertEquals(1, manager.list().size)
    }

    @Test
    fun refusesMoreThanFiveProfiles() {
        manager.ensureDefault()
        repeat(4) { manager.create("Profile ${it + 2}") }
        try {
            manager.create("Sixth")
            fail("Expected the sixth profile to be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("Maximum 5"))
        }
    }

    @Test
    fun refusesBlankAndOverlongNames() {
        manager.ensureDefault()
        listOf("   ", "x".repeat(25)).forEach { invalid ->
            try {
                manager.create(invalid)
                fail("Expected invalid profile name to be rejected")
            } catch (expected: IllegalArgumentException) {
                assertNotNull(expected.message)
            }
        }
    }
}
