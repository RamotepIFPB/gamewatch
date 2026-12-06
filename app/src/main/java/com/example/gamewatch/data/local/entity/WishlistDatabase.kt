
package com.example.gamewatch.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.gamewatch.data.local.dao.WishlistDao
import com.example.gamewatch.data.local.entity.WishlistItem

@Database(
    entities = [WishlistItem::class],
    version = 2,
    exportSchema = false
)
abstract class WishlistDatabase : RoomDatabase() {

    abstract fun wishlistDao(): WishlistDao
}
