package com.example.androidcleanstarter.core.datastore

import javax.inject.Qualifier

const val SETTINGS_DATA_STORE_FILE = "settings.preferences_pb"

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SettingsDataStore
