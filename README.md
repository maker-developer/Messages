# Mis Mensajes

App de SMS/MMS para Android, basada en [Fossify Messages](https://github.com/FossifyOrg/Messages) (licencia GPL-3.0, ver `LICENSE`).

## Instalar en el teléfono

1. Antes, en Google Mensajes: Ajustes → Chats RCS → desactivar.
2. En el teléfono, con sesión iniciada en GitHub: **Releases → "Última versión" → `mis-mensajes.apk`**.
3. Ábrelo y permite "Instalar apps desconocidas" si te lo pide.
4. Abre la app y acepta ponerla como **app de SMS predeterminada**.

Cada cambio subido a `main` compila una nueva versión (pestaña **Actions**) y reemplaza la release "ultima".

## Firma

La clave de firma está en `signing/` (decisión del dueño, para no depender de secrets).
Por eso **el repositorio debe seguir siendo privado**. Cada versión se instala encima de la anterior.

Identificador de la app: `com.makerdeveloper.messages` (puede convivir con Fossify Messages original).
