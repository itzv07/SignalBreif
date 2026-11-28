package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.local.dao.ArticleDao
import com.example.data.local.dao.NotificationDao
import com.example.data.local.dao.UserBriefingDao
import com.example.data.local.entity.ArticleEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.UserBriefingEntity

@Database(
    entities = [
        ArticleEntity::class,
        NotificationEntity::class,
        UserBriefingEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun notificationDao(): NotificationDao
    abstract fun userBriefingDao(): UserBriefingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "signalbrief.db"
                ).fallbackToDestructiveMigration(true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
