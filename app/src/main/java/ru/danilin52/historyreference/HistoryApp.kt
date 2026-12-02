package ru.danilin52.historyreference

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import okhttp3.OkHttpClient
import ru.danilin52.historyreference.data.AppDatabase
import ru.danilin52.historyreference.data.HistoryRepository
import ru.danilin52.historyreference.notifications.OnThisDayScheduler
import ru.danilin52.historyreference.preferences.UserPreferences

class HistoryApp : Application(), ImageLoaderFactory {

    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val preferences: UserPreferences by lazy { UserPreferences(this) }
    val repository: HistoryRepository by lazy {
        HistoryRepository(database.historyDao(), preferences)
    }

    override fun onCreate() {
        super.onCreate()
        OnThisDayScheduler.ensureChannel(this)
        if (preferences.notificationsEnabled.value) {
            OnThisDayScheduler.schedule(this)
        }
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient {
                OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        chain.proceed(
                            chain.request()
                                .newBuilder()
                                .header("User-Agent", IMAGE_USER_AGENT)
                                .build()
                        )
                    }
                    .build()
            }
            .build()

    private companion object {
        const val IMAGE_USER_AGENT =
            "HistoryReference/1.0 (Android; ru.danilin52.historyreference)"
    }
}
