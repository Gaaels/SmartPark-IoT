# SmartPark IoT

SmartPark IoT es un proyecto de estacionamiento inteligente que permite monitorear espacios disponibles y ocupados mediante una ESP32.

El sistema cuenta con una aplicación Android que permite iniciar sesión, consultar los lugares del estacionamiento, ver el historial de mediciones, configurar alertas y controlar una barrera.

## Tecnologías utilizadas

- ESP32
- Arduino IDE
- Android Studio
- Kotlin
- Jetpack Compose
- PHP
- MySQL
- XAMPP
- API REST
- HTTP
- Git y GitHub

## Funcionamiento

El sistema funciona de la siguiente manera:

1. La ESP32 obtiene el estado de los espacios del estacionamiento.
2. Los datos se envían mediante HTTP al servidor.
3. PHP recibe las mediciones.
4. Las mediciones se guardan en MySQL.
5. La aplicación Android consulta los datos mediante la API.
6. El usuario puede ver los espacios libres y ocupados.
7. La aplicación puede generar una alerta dependiendo del límite configurado.
8. Desde Android se puede enviar un comando para abrir o cerrar la barrera.
9. La ESP32 recibe el comando y ejecuta la acción.

## Funciones principales

- Registro de usuarios.
- Inicio de sesión.
- Consulta y administración del dispositivo IoT.
- Registro de mediciones.
- Consulta del estado actual de los espacios.
- Historial de mediciones.
- Indicadores de ocupación.
- Configuración de límite de ocupación.
- Alertas.
- Control de barrera.
- Estado de conexión de la ESP32.
- Recomendaciones dependiendo de la ocupación.
- Exportación del historial en formato CSV.

## Estructura del proyecto

```text
SMARTPARK_PROYECTO_FINAL
│
├── 01_PLANEACION
├── 02_BASE_DATOS
├── 03_API_REST
├── 04_ESP32
├── 05_ANDROID
├── 06_MAQUETA
├── 07_INTEGRACION
├── 08_PRUEBAS
├── 09_GITHUB
├── 10_DEMO_FINAL
│
└── CODIGO
    ├── ANDROID
    ├── BACKEND_PHP
    ├── BASE_DATOS
    └── ESP32
```

## Base de datos

La base de datos utilizada se llama:

`smartpark`

Incluye las tablas:

- usuarios
- dispositivos
- mediciones
- configuracion
- comandos

El archivo para crear o importar la base de datos se encuentra en:

`CODIGO/BASE_DATOS/smartpark.sql`

## Backend

El backend está desarrollado con PHP y se ejecuta utilizando XAMPP.

Para utilizarlo:

1. Iniciar Apache y MySQL desde XAMPP.
2. Copiar la carpeta del backend dentro de `htdocs`.
3. Importar `smartpark.sql` desde phpMyAdmin.
4. Probar la API desde el navegador.

Ejemplo:

`http://localhost/smartpark/api/prueba.php`

## Android

La aplicación fue desarrollada en Android Studio utilizando Kotlin y Jetpack Compose.

Para ejecutarla:

1. Abrir el proyecto en Android Studio.
2. Iniciar un emulador Android.
3. Ejecutar la aplicación.
4. Tener XAMPP y MySQL funcionando.

## ESP32

La ESP32 se conecta por Wi-Fi al servidor.

El código se encuentra en:

`CODIGO/ESP32`

La ESP32 envía mediciones al backend y consulta comandos para controlar la barrera.

## Seguridad

Las contraseñas de los usuarios se almacenan utilizando `password_hash` en PHP.

Las contraseñas del Wi-Fi y otros datos privados no deben subirse al repositorio.

## Estado del proyecto

Actualmente se encuentra funcionando:

- Base de datos.
- API REST.
- Aplicación Android.
- Comunicación Wi-Fi con ESP32.
- Envío de mediciones simuladas.
- Control simulado de la barrera.

La integración final utilizará sensores HC-SR04 y un servomotor SG90.

## Autor

Gael Serrano Barojas