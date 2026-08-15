package com.newsfuse.shared.network

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Network.nw_path_get_status
import platform.Network.nw_path_monitor_cancel
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfied
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_queue_create

@OptIn(ExperimentalForeignApi::class)
class IosNetworkMonitor(
    private val onConnectivityChanged: (Boolean) -> Unit,
) {
    private val monitor = nw_path_monitor_create()
    private val queue = dispatch_queue_create("com.newsfuse.network-monitor", null)

    init {
        nw_path_monitor_set_queue(monitor, queue)
        nw_path_monitor_set_update_handler(monitor) { path ->
            val connected = nw_path_get_status(path) == nw_path_status_satisfied
            dispatch_async(dispatch_get_main_queue()) {
                onConnectivityChanged(connected)
            }
        }
        nw_path_monitor_start(monitor)
    }

    fun close() {
        nw_path_monitor_cancel(monitor)
    }
}
