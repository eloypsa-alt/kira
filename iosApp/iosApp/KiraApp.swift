import SwiftUI
import Shared

/// KIRA for iOS: a thin SwiftUI host. The whole interface is the shared Compose UI from
/// the :shared module (MainViewController), the same code Android runs (ADR-019).
@main
struct KiraIOSApp: App {
    var body: some Scene {
        WindowGroup {
            ComposeView()
                .ignoresSafeArea()
                // KIRA is dark-only for now, as on Android.
                .preferredColorScheme(.dark)
        }
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
