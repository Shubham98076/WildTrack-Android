package com.wildtrack.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.wildtrack.app.data.AppContainer
import org.osmdroid.config.Configuration

/**
 * The app object: it creates the shared objects (API, repository) once, and gives Coil an image
 * loader that sends a proper User-Agent (Wikimedia refuses images to anonymous clients).
 */
class WildTrackApp : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // OpenStreetMap asks every app to identify itself when it downloads map tiles
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = "${BuildConfig.APPLICATION_ID}/${BuildConfig.VERSION_NAME}"
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient(container.imageClient)
            .crossfade(true)
            .build()
}
