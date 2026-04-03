package com.promptboost.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.promptboost.data.local.dao.PromptDao
import com.promptboost.data.local.entity.PromptEntity

@Database(entities = [PromptEntity::class], version = 1, exportSchema = true)
abstract class PromptBoostDatabase : RoomDatabase() {
    abstract fun promptDao(): PromptDao
}
