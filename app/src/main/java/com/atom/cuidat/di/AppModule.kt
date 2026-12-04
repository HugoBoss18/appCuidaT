package com.atom.cuidat.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.atom.cuidat.repository.HealthRecordRepository
import com.atom.cuidat.repository.SettingsRepository
import com.atom.cuidat.room.HealthDatabase
import com.atom.cuidat.room.HealthRecordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val SETTINGS_PREFERENCES_NAME = "cuidat_settings"
    private const val DATABASE_NAME = "cuidat_db"

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        produceFile = { context.preferencesDataStoreFile(SETTINGS_PREFERENCES_NAME) }
    )

    @Provides
    @Singleton
    fun provideSettingsRepository(
        dataStore: DataStore<Preferences>
    ): SettingsRepository = SettingsRepository(dataStore)

    @Provides
    @Singleton
    fun provideHealthDatabase(
        @ApplicationContext context: Context
    ): HealthDatabase = Room.databaseBuilder(
        context,
        HealthDatabase::class.java,
        DATABASE_NAME
    ).build()

    @Provides
    @Singleton
    fun provideHealthRecordDao(
        db: HealthDatabase
    ): HealthRecordDao = db.healthRecordDao()

    @Provides
    @Singleton
    fun provideHealthRecordRepository(
        dao: HealthRecordDao
    ): HealthRecordRepository = HealthRecordRepository(dao)
}
