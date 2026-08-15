import BackgroundTasks
import NewsFuseShared
import SwiftUI
import UIKit

private let newsRefreshTaskIdentifier = "com.newsfuse.app.ios.refresh"

final class AppDelegate: NSObject, UIApplicationDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        BGTaskScheduler.shared.register(
            forTaskWithIdentifier: newsRefreshTaskIdentifier,
            using: nil
        ) { task in
            guard let refreshTask = task as? BGAppRefreshTask else {
                task.setTaskCompleted(success: false)
                return
            }
            self.handle(refreshTask)
        }
        return true
    }

    func applicationDidEnterBackground(_ application: UIApplication) {
        scheduleRefresh()
    }

    private func scheduleRefresh() {
        let request = BGAppRefreshTaskRequest(identifier: newsRefreshTaskIdentifier)
        request.earliestBeginDate = Date(timeIntervalSinceNow: 15 * 60)
        do {
            try BGTaskScheduler.shared.submit(request)
        } catch {
            // The system can reject requests based on user settings or pending-task limits.
        }
    }

    private func handle(_ task: BGAppRefreshTask) {
        scheduleRefresh()

        let refresher = IosBackgroundRefresher()
        var completed = false
        let complete: (Bool) -> Void = { success in
            DispatchQueue.main.async {
                guard !completed else { return }
                completed = true
                task.setTaskCompleted(success: success)
            }
        }

        task.expirationHandler = {
            refresher.cancel()
            complete(false)
        }
        refresher.refresh { success in
            complete(success.boolValue)
        }
    }
}

@main
struct NewsFuseApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
