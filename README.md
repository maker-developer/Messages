# Mis Mensajes

App de SMS/MMS para Android, basada en [Fossify Messages](https://github.com/FossifyOrg/Messages) (licencia GPL-3.0, ver `LICENSE`).

## Instalar en el teléfono

1. Antes, en Google Mensajes: Ajustes → Chats RCS → desactivar.
2. En el teléfono, con sesión iniciada en GitHub: **Releases → "Última versión" → `mis-mensajes.apk`**.
3. Ábrelo y permite "Instalar apps desconocidas" si te lo pide.
4. Abre la app y acepta ponerla como **app de SMS predeterminada**.

Cada cambio subido a `main` compila una nueva versión (pestaña **Actions**) y reemplaza la release "ultima".

## Firma

La clave de firma va en los secrets del repositorio (Settings → Secrets and variables → Actions):
`SIGNING_KEYSTORE_BASE64` y `SIGNING_PASSWORD`. Con ellos, cada versión se instala encima de la anterior.
Sin ellos se compila una versión de prueba (debug) que hay que desinstalar para actualizar.

Identificador de la app: `com.makerdeveloper.messages` (puede convivir con Fossify Messages original).
