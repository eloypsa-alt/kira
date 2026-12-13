# iosApp

Aplicación iOS mínima de KIRA (SwiftUI, iOS 18.0 o superior). Solo aloja la interfaz compartida de
Compose Multiplatform (`MainViewController()` del módulo `:shared`). Antes de compilar, Xcode ejecuta
`./gradlew :shared:embedAndSignAppleFrameworkForXcode`, que genera el marco estático `Shared` y copia los
recursos (fuente Manrope y textos).

Sin firma ni aprovisionamiento: la CI la compila para el simulador con `CODE_SIGNING_ALLOWED=NO`
(`.github/workflows/multiplatform.yml`). El identificador `app.kira.ios.dev` es provisional, solo para el
simulador; el definitivo se decidirá con la firma de iOS, que queda fuera de la Fase 2A-ter.
