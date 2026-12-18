package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ConversationEntity::class, MessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AskoraDatabase : RoomDatabase() {
    abstract fun askoraDao(): AskoraDao

    companion object {
        @Volatile
        private var instance: AskoraDatabase? = null

        fun getInstance(context: Context): AskoraDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AskoraDatabase::class.java,
                    "askora_ai.db"
                ).build().also { instance = it }
            }
        }
    }
}
