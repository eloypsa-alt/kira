# Firma del APK

KIRA se firma siempre con la misma clave para que cada versión nueva se instale encima de la
anterior sin desinstalar ni perder datos.

## Dónde vive la clave

- **Nunca en el repositorio.** `.gitignore` excluye `*.jks` y `*.keystore`.
- En **GitHub Actions Secrets** del repositorio:

| Secreto | Contenido |
| --- | --- |
| `KIRA_SIGNING_KEYSTORE_BASE64` | El archivo `kira-release.jks` codificado en base64 |
| `KIRA_SIGNING_STORE_PASSWORD` | Contraseña del almacén |
| `KIRA_SIGNING_KEY_PASSWORD` | Contraseña de la clave (igual a la anterior en PKCS12) |
| `KIRA_SIGNING_KEY_ALIAS` | `kira` |

- Una copia de seguridad del `.jks` y su contraseña en el gestor de contraseñas del autor y otra sin conexión.
  Si se pierde, no hay forma de publicar actualizaciones que se instalen encima.

## Cómo la usa CI

1. El paso *Build release* decodifica el secreto en `$RUNNER_TEMP` y lo borra al terminar (`trap`).
2. Gradle lee ruta, contraseñas y alias desde variables de entorno (`app/build.gradle.kts`).
3. GitHub enmascara los secretos en los logs; el workflow no imprime ninguno.
4. Se publica `KIRA.apk` (release firmado) como artefacto y la huella SHA-256 del certificado en el
   resumen del run. La huella es pública y debe ser idéntica en todas las compilaciones.

Antes de firmar, CI comprueba los 4 secretos por nombre (sin imprimir su valor). Si falta alguno, el run muestra un aviso con los nombres que faltan, el release se compila sin firmar solo para verificar R8 y no se publica `KIRA.apk`.

## Generar la clave (una sola vez)

```
keytool -genkeypair -v -keystore kira-release.jks -alias kira -keyalg RSA -keysize 4096 -validity 10000 -storetype PKCS12
base64 -w0 kira-release.jks   # Linux; en macOS: base64 -i kira-release.jks
```
