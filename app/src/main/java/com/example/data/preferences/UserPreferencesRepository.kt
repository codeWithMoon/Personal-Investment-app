package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesRepository(
  context: Context,
  private val dataStore: DataStore<Preferences> = getOrCreateDataStore(context),
) {

  private object Keys {
    val LANGUAGE = stringPreferencesKey("app_language")
  }

  val languageFlow: Flow<AppLanguage> =
    dataStore.data.map { prefs -> AppLanguage.fromCode(prefs[Keys.LANGUAGE]) }

  suspend fun setLanguage(language: AppLanguage) {
    dataStore.edit { prefs -> prefs[Keys.LANGUAGE] = language.code }
  }

  companion object {
    @Volatile private var INSTANCE: DataStore<Preferences>? = null

    private fun getOrCreateDataStore(context: Context): DataStore<Preferences> {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: PreferenceDataStoreFactory.create(
                produceFile = { context.applicationContext.preferencesDataStoreFile("amanah_prefs") }
              )
              .also { INSTANCE = it }
        }
    }
  }
}
