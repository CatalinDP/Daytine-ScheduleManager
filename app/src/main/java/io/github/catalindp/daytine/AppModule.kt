package io.github.catalindp.daytine

import io.github.catalindp.daytine.database.AppDatabase
import io.github.catalindp.daytine.notifications.ReminderNotifier
import io.github.catalindp.daytine.notifications.ReminderRescheduler
import io.github.catalindp.daytine.notifications.ReminderScheduler
import io.github.catalindp.daytine.notifications.StandUpReminderScheduler
import io.github.catalindp.daytine.notifications.TaskAlarmScheduler
import io.github.catalindp.daytine.notifications.TaskNotifier
import io.github.catalindp.daytine.notifications.standUp.StandUpScheduler
import io.github.catalindp.daytine.repository.LocationRepository
import io.github.catalindp.daytine.repository.LocationRepositoryImpl
import io.github.catalindp.daytine.repository.SettingsRepository
import io.github.catalindp.daytine.repository.SettingsRepositoryImpl
import io.github.catalindp.daytine.repository.TaskReminderUseCase
import io.github.catalindp.daytine.repository.TaskRepository
import io.github.catalindp.daytine.repository.TaskRepositoryImpl
import io.github.catalindp.daytine.repository.TaskStatsUseCase
import io.github.catalindp.daytine.repository.UserRepository
import io.github.catalindp.daytine.repository.UserRepositoryImpl
import io.github.catalindp.daytine.repository.WeatherRepository
import io.github.catalindp.daytine.repository.settingsDataStore
import io.github.catalindp.daytine.utils.SystemTimeProvider
import io.github.catalindp.daytine.utils.TimeProvider
import io.github.catalindp.daytine.viewmodel.CreateTaskViewModel
import io.github.catalindp.daytine.viewmodel.HomeViewModel
import io.github.catalindp.daytine.viewmodel.MainViewModel
import io.github.catalindp.daytine.viewmodel.SettingsViewModel
import io.github.catalindp.daytine.viewmodel.TaskViewModel
import io.github.catalindp.daytine.viewmodel.UserViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { AppDatabase.getDatabase(androidContext()) }
    single {
        HttpClient(OkHttp) {
            expectSuccess = true
            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                requestTimeoutMillis = 15_000
            }
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }
    }
    singleOf(::WeatherRepository)

    single { get<AppDatabase>().taskDao() }
    single { get<AppDatabase>().userDao() }

    single<TimeProvider> { SystemTimeProvider(androidContext()) }
    single<ReminderScheduler> { TaskAlarmScheduler(androidContext()) }
    single<ReminderNotifier> { TaskNotifier(androidContext()) }
    single<StandUpReminderScheduler> { StandUpScheduler(androidContext()) }

    single<TaskRepository> { TaskRepositoryImpl(get()) }
    single<UserRepository> { UserRepositoryImpl(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(androidContext().settingsDataStore) }
    single { TaskReminderUseCase(get(), get(), get(), get()) }
    single { TaskStatsUseCase(get()) }
    single<LocationRepository> { LocationRepositoryImpl(androidContext()) }
    single { ReminderRescheduler(get(), get(), get(), get()) }

    viewModel { SettingsViewModel(get(), get(), get()) }
    viewModel { TaskViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { UserViewModel(get()) }
    viewModel { CreateTaskViewModel(get(), get(), get()) }
    viewModel { HomeViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { MainViewModel(get(), get(), get()) }
}