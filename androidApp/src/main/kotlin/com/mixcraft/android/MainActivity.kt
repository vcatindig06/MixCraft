package com.mixcraft.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.cash.sqldelight.db.SqlDriver
import com.mixcraft.app.MixCraftApp
import com.mixcraft.app.theme.MixCraftTheme
import com.mixcraft.data.db.MixCraftDatabase
import com.mixcraft.data.profile.AndroidDatabaseDriverFactory

class MainActivity : ComponentActivity() {
    private var database: MixCraftDatabase? = null
    private var databaseDriver: SqlDriver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // M4 validates local SQLite creation only. No network or mixer writes are enabled.
        val driver = AndroidDatabaseDriverFactory(applicationContext).createDriver()
        databaseDriver = driver
        database = MixCraftDatabase(driver)

        setContent {
            MixCraftTheme {
                MixCraftApp()
            }
        }
    }

    override fun onDestroy() {
        database = null
        databaseDriver?.close()
        databaseDriver = null
        super.onDestroy()
    }
}
