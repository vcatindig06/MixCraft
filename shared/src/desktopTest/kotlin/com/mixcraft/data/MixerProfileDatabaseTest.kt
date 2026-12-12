package com.mixcraft.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.mixcraft.data.db.MixCraftDatabase
import kotlin.test.Test
import kotlin.test.assertEquals

class MixerProfileDatabaseTest {
    @Test
    fun profileCanBePersistedAndReadBack() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            MixCraftDatabase.Schema.create(driver)
            val database = MixCraftDatabase(driver)

            database.mixerProfileQueries.insertProfile(
                id = "local-1",
                display_name = "Main Church Ui12",
                host = "192.168.1.1",
                preferred_model = "UI12",
                last_seen_model = null,
                last_seen_firmware = null,
                created_at_epoch_ms = 100L,
                updated_at_epoch_ms = 100L
            )

            val profiles = database.mixerProfileQueries.selectAll().executeAsList()
            assertEquals(1, profiles.size)
            assertEquals("Main Church Ui12", profiles.single().display_name)
            assertEquals("192.168.1.1", profiles.single().host)
        } finally {
            driver.close()
        }
    }
}
