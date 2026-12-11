# AyniNet — Aplicativo de análisis de cerámica

**Fecha de elaboración:** 11 de diciembre de 2026

**Versión del aplicativo:** 1.0

**Repositorio:** [AlexFernandoOsorio/CeramicAnalizeApp](https://github.com/AlexFernandoOsorio/CeramicAnalizeApp)

## Descripción

AyniNet es un aplicativo de investigación desarrollado en la Universidad Nacional de San Antonio Abad del Cusco. Su objetivo es explorar la clasificación automática de cerámica inca según su morfología. Desde la aplicación se puede analizar una pieza con la cámara y consultar categorías e información relacionada con la investigación.

La recopilación de imágenes e información contó con el apoyo de la Dirección Desconcentrada de Cultura de Cusco (Gabinete de Elementos Muestrales y Colecciones, Proyecto Qhapaq Ñan) y del Museo Larco de Lima, Perú.

## Funcionalidades principales

- Reconocimiento de cerámica mediante la cámara del dispositivo.
- Presentación de hasta cinco categorías candidatas con sus puntuaciones.
- Consulta de la lista de categorías, información y contenido de investigación.
- Clasificación ejecutada localmente en Android con TensorFlow Lite.

La aplicación considera un resultado reconocido cuando la puntuación de la categoría principal es igual o superior a 0,59. Este umbral es una configuración del aplicativo y no representa por sí mismo una medición de precisión del modelo.

## Tecnologías

- **Lenguaje:** Kotlin 2.1.21.
- **Multiplataforma e interfaz:** Kotlin Multiplatform y Compose Multiplatform 1.8.0.
- **Plataformas configuradas:** Android, iOS y escritorio JVM. La integración de cámara y clasificación descrita aquí está implementada para Android.
- **Cámara en Android:** CameraX 1.3.0-rc01.
- **Inferencia de aprendizaje automático:** TensorFlow Lite; la implementación usa TensorFlow Lite 2.13.0 y sus bibliotecas de soporte y visión.
- **Android Gradle Plugin:** 8.7.3.
- **SDK de Android:** mínimo 24; compilación y objetivo 35.

## Modelo de clasificación

El clasificador Android carga el archivo `modelo_fp16.tflite`, ubicado en `composeApp/src/androidMain/assets/`, junto con las etiquetas definidas en `labels.txt`.

- **Entrada esperada:** tensor `[1, 224, 224, 3]`, tipo `float32`, con canales RGB.
- **Preprocesamiento:** ajuste de la imagen a 224 × 224 conservando su proporción y rellenando el espacio restante.
- **Categorías de salida:** 17 clases, identificadas de A a P, incluyendo la categoría Ñ.
- **Salidas que espera la implementación:** probabilidades para las 17 clases y un vector de características de 960 valores.
- **Resultado en pantalla:** hasta cinco candidatas ordenadas por puntuación.

El nombre del archivo indica `fp16`, pero la aplicación valida que la entrada del modelo sea `float32`. En el código y los archivos disponibles no se especifican la arquitectura original, el conjunto de entrenamiento ni métricas de evaluación; por ello no se atribuyen aquí características o niveles de precisión no documentados.

## Requisitos y ejecución

Para compilar el proyecto se requiere Android Studio con soporte para Kotlin Multiplatform y Compose Multiplatform, además del SDK de Android 35. En Android, se requiere permiso para usar la cámara cuando se accede a la función de reconocimiento.

Abre el repositorio en Android Studio y ejecuta la configuración de la aplicación `composeApp` en un dispositivo o emulador Android compatible.
