package com.wildtrack.app.data

import android.content.Context
import com.wildtrack.app.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Creates the shared network objects once (simple manual dependency injection). */
class AppContainer(context: Context) {

    private val userAgent = "WildTrack-Android/${BuildConfig.VERSION_NAME} (github.com/Shubham98076/WildTrack-Android)"

    private fun client(): OkHttpClient.Builder = OkHttpClient.Builder()
        // The free Render server sleeps when nobody uses it: waking it up can take up to a minute
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(70, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header("User-Agent", userAgent).build())
        }

    private val apiClient: OkHttpClient = client()
        .apply {
            if (BuildConfig.DEBUG) addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        }
        .build()

    /** Used by Coil for photos */
    val imageClient: OkHttpClient = client().build()

    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    private val api: WildTrackApi = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(apiClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(WildTrackApi::class.java)

    private val store = LocalStore(context.applicationContext)

    val repository = WildTrackRepository(api, store)

    /** The animals saved with ♥ */
    val favorites = Favorites(store)

    /** The built-in list of 2,000 animals, for search */
    val animalIndex = AnimalIndex(context.applicationContext)
}
