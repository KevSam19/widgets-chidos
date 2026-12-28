# Widgets Chidos

App de Android (Kotlin + Jetpack Compose) para crear **widgets personalizados** con tus propias fotos, colores, texto, reloj y estilos. Cada widget se guarda de forma independiente y se puede redimensionar y editar cuando quieras.

## Qué puedes hacer

- **Foto de fondo** desde tu galería, con recorte automático, oscurecido y degradado para que el texto se lea bien.
- **7 estilos listos**: Neón, Cyber, Minimal, Atardecer, Foto, Retro y Bosque.
- **Texto**: título, subtítulo e insignia/emoji, con alineación y tamaño ajustables.
- **Colores**: paleta rápida o color hexadecimal para fondo, texto, acento y borde.
- **Forma**: esquinas redondeadas, grosor de borde y 3 formatos de vista previa (cuadrado, ancho, alto).
- **Reloj y fecha** opcionales.
- **Acción al tocar**: abrir una app instalada, abrir una URL o abrir la propia app.
- **Vista previa en vivo** mientras editas.
- Varios widgets a la vez, cada uno con su configuración.

## Cómo instalar

1. En la pestaña **Actions** de este repositorio, abre el flujo **Build APK** más reciente.
2. Descarga el artefacto `widgets-chidos-apk` y extrae `app-debug.apk`.
3. Instala el APK en tu Android (habilita «Instalar apps desconocidas» si te lo pide).

También puedes generarlo en local con Android Studio o con:

```bash
gradle assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Cómo usar

1. Abre la app y toca **Añadir widget** (o mantén pulsado en la pantalla de inicio → *Widgets* → *Widgets Chidos*).
2. Elige la foto, el estilo, los colores y el texto; toca **Aplicar widget**.
3. Arrastra los bordes del widget en el inicio para cambiar su tamaño.
4. Para editarlo de nuevo, ábrelo desde la app o añade otro widget y ajusta sus ajustes.

## Compilación automática

`.github/workflows/build-apk.yml` compila el APK con JDK 17 + Gradle 8.7 en cada push y lo publica como artefacto (y como adjunto de release si haces un tag `v*`).

## Licencia

MIT — libre para usar, modificar y compartir.
