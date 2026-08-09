package com.newsfuse.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.newsfuse.app.core.Injector
import com.newsfuse.app.core.ui.theme.NewsFuseTheme
import com.newsfuse.app.core.utility.NetworkStatusLiveData
import com.newsfuse.shared.app.NewsFuseApp
import com.newsfuse.shared.app.NewsFuseAppState
import com.newsfuse.shared.app.NewsFuseNavigator

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val networkStatus = NetworkStatusLiveData.getInstance(applicationContext)
        enableEdgeToEdge()

        setContent {
            NewsFuseTheme {
                val component = remember { Injector.getAppComponent(applicationContext) }
                val appState = remember(component) { NewsFuseAppState(component) }
                val navigator = remember { NewsFuseNavigator() }
                val connected by networkStatus.observeAsState(initial = true)
                var previousConnection by remember { mutableStateOf(true) }
                var connectionMessage by remember { mutableStateOf<String?>(null) }
                val restored = stringResource(R.string.internet_connection_restored)
                val disconnected = stringResource(R.string.no_internet_connection)

                DisposableEffect(appState) { onDispose(appState::close) }
                BackHandler(enabled = navigator.canGoBack) { navigator.back() }
                LaunchedEffect(connected) {
                    if (connected != previousConnection) {
                        connectionMessage = if (connected) restored else disconnected
                        previousConnection = connected
                    }
                }

                NewsFuseApp(
                    state = appState,
                    navigator = navigator,
                    externalMessage = connectionMessage,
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
