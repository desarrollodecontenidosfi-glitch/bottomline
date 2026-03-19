# 📱 BottomBorderApp — Borde Inferior Permanente

App para Samsung Galaxy S24 Ultra que muestra una línea de **5 píxeles** en el borde inferior
de la pantalla, siempre visible sobre todas las aplicaciones.

---

## 🗂️ Estructura del proyecto

```
BottomBorderApp/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/bottomborder/app/
│   │   │   ├── MainActivity.kt        ← Pantalla principal + solicitud de permisos
│   │   │   ├── OverlayService.kt      ← Servicio que dibuja el borde
│   │   │   └── BootReceiver.kt        ← Arranque automático al encender
│   │   └── res/
│   │       ├── layout/activity_main.xml
│   │       ├── values/strings.xml
│   │       ├── values/themes.xml
│   │       └── values/colors.xml
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

---

## 🛠️ Cómo compilar (paso a paso)

### OPCIÓN A — Android Studio (recomendado)

1. **Instala Android Studio** desde https://developer.android.com/studio
2. Abre Android Studio → "Open an Existing Project"
3. Selecciona la carpeta `BottomBorderApp`
4. Espera que Gradle sincronice (puede tardar 2-5 min la primera vez)
5. Menú: **Build → Build Bundle(s) / APK(s) → Build APK(s)**
6. El APK aparece en: `app/build/outputs/apk/debug/app-debug.apk`

### OPCIÓN B — Línea de comandos (si tienes JDK + Android SDK)

```bash
cd BottomBorderApp
./gradlew assembleDebug
# APK generado en: app/build/outputs/apk/debug/app-debug.apk
```

---

## 📲 Instalar en el Samsung Galaxy S24 Ultra

### Desde el PC:
1. Activa **Opciones de desarrollador** en el teléfono:
   Ajustes → Información del teléfono → Número de compilación (toca 7 veces)
2. Activa **Depuración USB** en Opciones de desarrollador
3. Conecta el teléfono al PC por USB
4. Ejecuta: `adb install app/build/outputs/apk/debug/app-debug.apk`

### Desde el propio teléfono:
1. Activa **Instalar apps desconocidas** para tu gestor de archivos en Ajustes
2. Copia el APK al teléfono (por USB, Google Drive, etc.)
3. Abre el APK desde el gestor de archivos

---

## ⚙️ Primer uso

1. Abre la app "Borde Inferior"
2. Pulsa **"Conceder permiso de superposición"**
3. En la pantalla de ajustes que se abre, activa el permiso para esta app
4. Vuelve a la app — el borde se activa automáticamente
5. ✅ El borde blanco de 5px aparece en el borde inferior de la pantalla

---

## 🎨 Personalización (en OverlayService.kt)

```kotlin
// Cambiar color del borde:
val BORDER_COLOR = Color.WHITE   // ← Blanco
val BORDER_COLOR = Color.RED     // ← Rojo
val BORDER_COLOR = Color.parseColor("#00FF00")  // ← Verde personalizado

// Cambiar grosor:
const val BORDER_HEIGHT_PX = 5  // ← Cambiar este número
```

---

## 🔒 Permisos utilizados

| Permiso | Para qué |
|---|---|
| `SYSTEM_ALERT_WINDOW` | Mostrar overlay sobre otras apps |
| `FOREGROUND_SERVICE` | Mantener el servicio activo |
| `RECEIVE_BOOT_COMPLETED` | Arrancar al encender el teléfono |

---

## ⚠️ Nota sobre Samsung One UI

Samsung One UI a veces detiene servicios en segundo plano para ahorrar batería.
Para evitar que el borde desaparezca:

1. Ajustes → Batería → Optimización de batería
2. Busca "Borde Inferior" → Selecciona **"No optimizar"**
