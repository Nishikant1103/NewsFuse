package com.newsfuse.shared.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import com.newsfuse.app.datasource.local.db.NewsDatabaseProvider
import com.newsfuse.shared.app.NewsFuseApp
import com.newsfuse.shared.app.NewsFuseAppComponent
import com.newsfuse.shared.app.NewsFuseAppState
import com.newsfuse.shared.network.IosNetworkMonitor
import com.newsfuse.shared.ui.theme.NewsFuseThemeContent
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURLComponents
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification

fun MainViewController() = ComposeUIViewController {
    NewsFuseThemeContent { IosNewsFuseApp() }
}

@Composable
private fun IosNewsFuseApp() {
    val isConnected by rememberIosConnectivity()
    val componentResult by produceState<Result<NewsFuseAppComponent>?>(null) {
        value = runCatching {
            NewsFuseAppComponent(NewsDatabaseProvider.getDatabase())
        }
    }

    when (val result = componentResult) {
        null -> Centered { CircularProgressIndicator() }
        else -> result.fold(
            onSuccess = { component ->
                val state = remember(component) { NewsFuseAppState(component) }
                DisposableEffect(state) {
                    val notificationCenter = NSNotificationCenter.defaultCenter
                    val activeObserver = notificationCenter.addObserverForName(
                        name = UIApplicationDidBecomeActiveNotification,
                        `object` = null,
                        queue = NSOperationQueue.mainQueue,
                    ) {
                        state.refresh()
                    }
                    onDispose {
                        notificationCenter.removeObserver(activeObserver)
                        state.close()
                    }
                }
                NewsFuseApp(
                    state = state,
                    isConnected = isConnected,
                    onOpenUrl = { value ->
                        NSURLComponents(string = value).URL?.let { url ->
                            UIApplication.sharedApplication.openURL(
                                url = url,
                                options = emptyMap<Any?, Any>(),
                                completionHandler = null,
                            )
                        }
                    },
                )
            },
            onFailure = { Centered { Text("Unable to open the NewsFuse database") } },
        )
    }
}

@Composable
private fun rememberIosConnectivity(): State<Boolean?> {
    val connectivity = remember { mutableStateOf<Boolean?>(null) }
    DisposableEffect(Unit) {
        val monitor = IosNetworkMonitor { connectivity.value = it }
        onDispose(monitor::close)
    }
    return connectivity
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}
