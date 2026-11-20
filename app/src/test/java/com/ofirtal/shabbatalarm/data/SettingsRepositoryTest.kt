package com.ofirtal.shabbatalarm.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ofirtal.shabbatalarm.location.Cities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryTest {

    // A temporary folder, deleted after each test, so tests never touch real settings.
    @get:Rule
    val tempFolder = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repository: SettingsRepository

    @Before
    fun setUp() {
        dataStore = PreferenceDataStoreFactory.create(scope = scope) {
            tempFolder.newFile("test.preferences_pb")
        }
        repository = SettingsRepository(dataStore)
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun cityIsDefaultWhenNothingSaved() = runBlocking {
        assertEquals(Cities.DEFAULT, repository.city.first())
    }

    @Test
    fun savedCityIsReadBack() = runBlocking {
        repository.setCity(Cities.LONDON)
        assertEquals(Cities.LONDON, repository.city.first())
    }

    @Test
    fun showAllZmanimIsOffByDefault() = runBlocking {
        assertEquals(false, repository.showAllZmanim.first())
    }

    @Test
    fun showAllZmanimIsSaved() = runBlocking {
        repository.setShowAllZmanim(true)
        assertEquals(true, repository.showAllZmanim.first())
    }

    @Test
    fun unknownSavedIdFallsBackToDefault() = runBlocking {
        // e.g. a city that was removed from the list in a newer app version
        dataStore.edit { it[stringPreferencesKey("city_id")] = "atlantis" }
        assertEquals(Cities.DEFAULT, repository.city.first())
    }
}
