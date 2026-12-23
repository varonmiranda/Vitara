package com.example

import android.app.Application
import com.example.core.config.AppConfig
import com.example.core.location.DeviceLocationHelper
import com.example.core.network.NetworkMonitor
import com.example.data.local.PreferencesStore
import com.example.data.local.VitaraDatabase
import com.example.data.remote.ApiClientFactory
import com.example.data.repository.VitaraRepositoryImpl
import com.example.domain.repository.VitaraRepository
import com.example.domain.usecase.ValidateProfileUseCase
import com.example.domain.usecase.ValidateRamadanUseCase

class AppContainer(application: Application) {
    val appConfig: AppConfig = AppConfig.fromBuildConfig()

    @Volatile
    private var currentAccessToken: String? = null

    private val database: VitaraDatabase = VitaraDatabase.getInstance(application)
    private val preferencesStore: PreferencesStore = PreferencesStore(application)
    private val networkMonitor: NetworkMonitor = NetworkMonitor(application)
    private val supabaseApi = ApiClientFactory.createSupabaseApiService(
        config = appConfig,
        accessTokenProvider = { currentAccessToken },
    )
    private val geocodingApi = ApiClientFactory.createOpenMeteoGeocodingService()
    private val forecastApi = ApiClientFactory.createOpenMeteoForecastService()

    val deviceLocationHelper: DeviceLocationHelper = DeviceLocationHelper(application)
    val validateRamadanUseCase: ValidateRamadanUseCase = ValidateRamadanUseCase()
    val validateProfileUseCase: ValidateProfileUseCase = ValidateProfileUseCase(validateRamadanUseCase)

    val vitaraRepository: VitaraRepository = VitaraRepositoryImpl(
        context = application,
        dao = database.vitaraDao(),
        preferencesStore = preferencesStore,
        networkMonitor = networkMonitor,
        appConfig = appConfig,
        supabaseApi = supabaseApi,
        geocodingApi = geocodingApi,
        forecastApi = forecastApi,
        onAccessTokenUpdated = { token -> currentAccessToken = token },
        validateRamadan = validateRamadanUseCase,
    )
}

class VitaraApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
