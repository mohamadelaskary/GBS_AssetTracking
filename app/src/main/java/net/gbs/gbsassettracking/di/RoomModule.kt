package net.gbs.gbsassettracking.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import net.gbs.gbsassettracking.data.local.dao.InventoryDao
import net.gbs.gbsassettracking.data.local.db.AppDatabase

@Module
@InstallIn(SingletonComponent::class)
object RoomModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "inventory_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideInventoryDao(
        db: AppDatabase
    ): InventoryDao {
        return db.inventoryDao()
    }
}