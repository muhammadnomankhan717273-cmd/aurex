package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aurexDataStore: DataStore<Preferences> by preferencesDataStore(name = "aurex_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val isDemoMode: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val isLoggedIn: Boolean = false,
    val userName: String = "Alex Mercer",
    val userEmail: String = "alex.mercer@aurextrade.io",
    val userPhone: String = "+1 (415) 890-4421",
    val accountId: String = "AX-88492014",
    val kycLevel: String = "Verified · Tier 2",
    val pinCode: String = "1234",
    val biometricEnabled: Boolean = true,
    val twoFactorEnabled: Boolean = true,
    val language: String = "English (US)",
    val currency: String = "USD",
    val hideBalances: Boolean = false,
    val notifPriceAlerts: Boolean = true,
    val notifOrders: Boolean = true,
    val notifSecurity: Boolean = true,
    val notifPromos: Boolean = true
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val IS_DEMO = booleanPreferencesKey("is_demo_mode")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val KYC_LEVEL = stringPreferencesKey("kyc_level")
        val PIN_CODE = stringPreferencesKey("pin_code")
        val BIOMETRIC = booleanPreferencesKey("biometric_enabled")
        val TWO_FA = booleanPreferencesKey("two_fa_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val CURRENCY = stringPreferencesKey("currency")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
        val NOTIF_PRICE = booleanPreferencesKey("notif_price")
        val NOTIF_ORDER = booleanPreferencesKey("notif_order")
        val NOTIF_SEC = booleanPreferencesKey("notif_sec")
        val NOTIF_PROMO = booleanPreferencesKey("notif_promo")
    }

    val preferencesFlow: Flow<UserPreferences> = context.aurexDataStore.data.map { p ->
        val theme = runCatching {
            ThemeMode.valueOf(p[Keys.THEME_MODE] ?: ThemeMode.DARK.name)
        }.getOrDefault(ThemeMode.DARK)

        UserPreferences(
            themeMode = theme,
            isDemoMode = p[Keys.IS_DEMO] ?: true,
            onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
            isLoggedIn = p[Keys.IS_LOGGED_IN] ?: false,
            userName = p[Keys.USER_NAME] ?: "Alex Mercer",
            userEmail = p[Keys.USER_EMAIL] ?: "alex.mercer@aurextrade.io",
            userPhone = p[Keys.USER_PHONE] ?: "+1 (415) 890-4421",
            kycLevel = p[Keys.KYC_LEVEL] ?: "Verified · Tier 2",
            pinCode = p[Keys.PIN_CODE] ?: "1234",
            biometricEnabled = p[Keys.BIOMETRIC] ?: true,
            twoFactorEnabled = p[Keys.TWO_FA] ?: true,
            language = p[Keys.LANGUAGE] ?: "English (US)",
            currency = p[Keys.CURRENCY] ?: "USD",
            hideBalances = p[Keys.HIDE_BALANCES] ?: false,
            notifPriceAlerts = p[Keys.NOTIF_PRICE] ?: true,
            notifOrders = p[Keys.NOTIF_ORDER] ?: true,
            notifSecurity = p[Keys.NOTIF_SEC] ?: true,
            notifPromos = p[Keys.NOTIF_PROMO] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.aurexDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDemoMode(isDemo: Boolean) {
        context.aurexDataStore.edit { it[Keys.IS_DEMO] = isDemo }
    }

    suspend fun completeAuth(name: String? = null, email: String? = null) {
        context.aurexDataStore.edit {
            it[Keys.ONBOARDING_DONE] = true
            it[Keys.IS_LOGGED_IN] = true
            if (!name.isNullOrBlank()) it[Keys.USER_NAME] = name
            if (!email.isNullOrBlank()) it[Keys.USER_EMAIL] = email
        }
    }

    suspend fun logout() {
        context.aurexDataStore.edit { it[Keys.IS_LOGGED_IN] = false }
    }

    suspend fun updateProfile(name: String, email: String, phone: String) {
        context.aurexDataStore.edit {
            it[Keys.USER_NAME] = name
            it[Keys.USER_EMAIL] = email
            it[Keys.USER_PHONE] = phone
        }
    }

    suspend fun setPinCode(pin: String) {
        context.aurexDataStore.edit { it[Keys.PIN_CODE] = pin }
    }

    suspend fun setBiometric(enabled: Boolean) {
        context.aurexDataStore.edit { it[Keys.BIOMETRIC] = enabled }
    }

    suspend fun setTwoFactor(enabled: Boolean) {
        context.aurexDataStore.edit { it[Keys.TWO_FA] = enabled }
    }

    suspend fun setLanguage(language: String) {
        context.aurexDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setCurrency(currency: String) {
        context.aurexDataStore.edit { it[Keys.CURRENCY] = currency }
    }

    suspend fun toggleHideBalances() {
        context.aurexDataStore.edit {
            it[Keys.HIDE_BALANCES] = !(it[Keys.HIDE_BALANCES] ?: false)
        }
    }

    suspend fun updateNotificationSettings(price: Boolean, orders: Boolean, security: Boolean, promos: Boolean) {
        context.aurexDataStore.edit {
            it[Keys.NOTIF_PRICE] = price
            it[Keys.NOTIF_ORDER] = orders
            it[Keys.NOTIF_SEC] = security
            it[Keys.NOTIF_PROMO] = promos
        }
    }
}
