package com.newsfuse.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.livedata.observeAsState
import androidx.core.net.toUri
import com.newsfuse.app.core.Injector
import com.newsfuse.app.core.utility.NetworkStatusLiveData
import com.newsfuse.shared.app.NewsFuseApp
import com.newsfuse.shared.app.NewsFuseAppState
import com.newsfuse.shared.app.NewsFuseNavigator
import com.newsfuse.shared.ui.theme.NewsFuseThemeContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val networkStatus = NetworkStatusLiveData.getInstance(applicationContext)
        enableEdgeToEdge()

        setContent {
            NewsFuseThemeContent {
                val component = remember { Injector.getAppComponent(applicationContext) }
                val appState = remember(component) { NewsFuseAppState(component) }
                val navigator = remember { NewsFuseNavigator() }
                val connected by networkStatus.observeAsState(initial = true)

                DisposableEffect(appState) { onDispose(appState::close) }
                BackHandler(enabled = navigator.canGoBack) { navigator.back() }

                NewsFuseApp(
                    state = appState,
                    navigator = navigator,
                    isConnected = connected,
                    onOpenUrl = { url ->
                        runCatching {
                            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                        }
                    },
                )
            }
        }
    }
}
