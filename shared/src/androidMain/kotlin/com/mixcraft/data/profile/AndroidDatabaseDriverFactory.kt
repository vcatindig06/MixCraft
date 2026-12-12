package com.mixcraft.data.profile

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.cash.sqldelight.db.SqlDriver
import com.mixcraft.data.db.MixCraftDatabase

class AndroidDatabaseDriverFactory(private val context: Context) {
    fun createDriver(): SqlDriver =
        AndroidSqliteDriver(
            schema = MixCraftDatabase.Schema,
            context = context,
            name = "mixcraft.db"
        )
}
