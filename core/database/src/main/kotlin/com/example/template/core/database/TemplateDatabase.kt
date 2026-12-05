package com.example.template.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.template.core.database.dao.PostDao
import com.example.template.core.database.model.PostEntity

/**
 * When changing the schema: bump [version], add an `AutoMigration` (or a manual
 * `Migration`) and commit the newly exported JSON under `core/database/schemas`.
 */
@Database(
    entities = [PostEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class TemplateDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao

    companion object {
        const val NAME = "template.db"
    }
}
