package com.promptboost.di

import android.content.Context
import androidx.room.Room
import com.promptboost.data.local.PromptBoostDatabase
import com.promptboost.data.local.dao.PromptDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PromptBoostDatabase {
        return Room.databaseBuilder(
            context,
            PromptBoostDatabase::class.java,
            "promptboost.db"
        ).build()
    }

    @Provides
    fun providePromptDao(database: PromptBoostDatabase): PromptDao {
        return database.promptDao()
    }
}
