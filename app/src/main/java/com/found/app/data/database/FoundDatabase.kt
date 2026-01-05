package com.found.app.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.found.app.data.dao.ItemDao
import com.found.app.data.dao.LocationDao
import com.found.app.data.dao.TagDao
import com.found.app.data.entity.Item
import com.found.app.data.entity.Location
import com.found.app.data.entity.Tag
import com.found.app.data.entity.ItemTagCrossRef

@Database(
    entities = [Item::class, Location::class, Tag::class, ItemTagCrossRef::class],
    version = 1,
    exportSchema = false
)
abstract class FoundDatabase : RoomDatabase() {
    
    abstract fun itemDao(): ItemDao
    abstract fun locationDao(): LocationDao
    abstract fun tagDao(): TagDao
    
    companion object {
        @Volatile
        private var INSTANCE: FoundDatabase? = null
        
        fun getDatabase(context: Context): FoundDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FoundDatabase::class.java,
                    "found_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}