package com.mixcraft.data.profile

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.mixcraft.data.db.MixCraftDatabase

class IosDatabaseDriverFactory {
    fun createDriver(): SqlDriver =
        NativeSqliteDriver(
            schema = MixCraftDatabase.Schema,
            name = "mixcraft.db"
        )
}
