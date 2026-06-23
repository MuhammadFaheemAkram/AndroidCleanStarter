package co.bitfuse.androidcleanstarter.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import co.bitfuse.androidcleanstarter.core.datastore.SETTINGS_DATA_STORE_FILE
import co.bitfuse.androidcleanstarter.core.datastore.SettingsDataStore
import co.bitfuse.androidcleanstarter.data.settings.local.DataStoreSettingsPreferencesDataSource
import co.bitfuse.androidcleanstarter.data.settings.local.SettingsPreferencesDataSource
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataStoreModule {
    @Binds
    @Singleton
    abstract fun bindSettingsPreferencesDataSource(
        implementation: DataStoreSettingsPreferencesDataSource,
    ): SettingsPreferencesDataSource

    companion object {
        @Provides
        @Singleton
        @SettingsDataStore
        fun provideSettingsDataStore(
            @ApplicationContext context: Context,
        ): DataStore<Preferences> = PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile(SETTINGS_DATA_STORE_FILE) },
        )
    }
}
