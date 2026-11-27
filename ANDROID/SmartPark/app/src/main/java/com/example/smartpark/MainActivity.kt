package com.example.smartpark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import org.json.JSONObject
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            setContent {

                var pantalla by remember {
                    mutableStateOf("login")
                }

                var nombreUsuario by remember {
                    mutableStateOf("")
                }

                when (pantalla) {

                    "login" -> {

                        PantallaLogin(
                            alEntrar = { nombre ->

                                nombreUsuario = nombre
                                pantalla = "dashboard"
                            },

                            irARegistro = {

                                pantalla = "registro"
                            }
                        )
                    }



                    "dashboard" -> {

                        PantallaDashboard(
                            nombreUsuario = nombreUsuario,

                            verHistorial = {
                                pantalla = "historial"
                            },

                            verDispositivo = {
                                pantalla = "dispositivo"
                            },

                            cerrarSesion = {
                                pantalla = "login"
                                nombreUsuario = ""
                            }


                        )

                    }

                    "historial" -> {

                        PantallaHistorial(
                            volver = {
                                pantalla = "dashboard"
                            }
                        )
                    }

                    "registro" -> {

                        PantallaRegistro(
                            volver = {
                                pantalla = "login"
                            }
                        )
                    }

                    "dispositivo" -> {

                        PantallaDispositivo(
                            volver = {
                                pantalla = "dashboard"
                            }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun PantallaLogin(
    alEntrar: (String) -> Unit,
    irARegistro: () -> Unit
) {

    // aqui guardamos lo que escribe el usuario
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // aqui mostramos mensajes
    var mensaje by remember { mutableStateOf("") }

    // sirve para hacer la peticion sin trabar la app
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "SmartPark",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(30.dp))

        // campo para correo
        OutlinedTextField(
            value = correo,
            onValueChange = {
                correo = it
            },
            label = {
                Text("Correo")
            }
        )

        Spacer(modifier = Modifier.height(15.dp))

        // campo para contraseña
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
            },
            label = {
                Text("Contraseña")
            },
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {

                mensaje = "Iniciando sesion..."

                scope.launch {

                    // mandamos correo y contraseña a php
                    val respuesta = iniciarSesion(
                        correo,
                        password
                    )

                    // revisamos si php dijo que el login fue correcto
                    if (respuesta.contains("\"success\":true")) {

                        // por ahora usamos el nombre Gael
                        alEntrar("Gael")

                    } else {

                        mensaje = "Correo o contraseña incorrectos"
                    }
                }
            }
        ) {

            Text("Iniciar sesion")
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        TextButton(
            onClick = {

                irARegistro()
            }
        ) {

            Text("Crear cuenta")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(mensaje)
    }
}
@Composable
fun PantallaDispositivo(
    volver: () -> Unit
) {

    var nombre by remember {
        mutableStateOf("SmartPark-01")
    }

    var ubicacion by remember {
        mutableStateOf("Estacionamiento principal")
    }

    var mensaje by remember {
        mutableStateOf("")
    }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp)
    ) {

        Text(
            text = "Administrar dispositivo",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(25.dp)
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
            },
            label = {
                Text("Nombre")
            }
        )

        Spacer(
            modifier = Modifier.height(15.dp)
        )

        OutlinedTextField(
            value = ubicacion,
            onValueChange = {
                ubicacion = it
            },
            label = {
                Text("Ubicacion")
            }
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Button(
            onClick = {

                scope.launch {

                    val respuesta =
                        actualizarDispositivo(
                            nombre,
                            ubicacion
                        )

                    if (respuesta.contains("\"success\":true")) {

                        mensaje = "Dispositivo actualizado"

                    } else {

                        mensaje = "No se pudo actualizar"
                    }
                }
            }
        ) {

            Text("Guardar cambios")
        }

        Spacer(
            modifier = Modifier.height(15.dp)
        )

        Text(mensaje)

        Spacer(
            modifier = Modifier.height(25.dp)
        )

        Button(
            onClick = {

                volver()
            }
        ) {

            Text("Volver")
        }
    }
}
@Composable
fun PantallaRegistro(
    volver: () -> Unit
) {

    var nombre by remember {
        mutableStateOf("")
    }

    var correo by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var mensaje by remember {
        mutableStateOf("")
    }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),

        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(25.dp)
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
            },
            label = {
                Text("Nombre")
            }
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        OutlinedTextField(
            value = correo,
            onValueChange = {
                correo = it
            },
            label = {
                Text("Correo")
            }
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
            },
            label = {
                Text("Contraseña")
            },
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Button(
            onClick = {

                scope.launch {

                    val respuesta = registrarUsuario(
                        nombre,
                        correo,
                        password
                    )

                    if (respuesta.contains("\"success\":true")) {

                        mensaje = "Usuario registrado correctamente"

                    } else {

                        mensaje = "No se pudo registrar"
                    }
                }
            }
        ) {

            Text("Registrarme")
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(mensaje)

        Spacer(
            modifier = Modifier.height(15.dp)
        )

        TextButton(
            onClick = {

                volver()
            }
        ) {

            Text("Volver al inicio de sesion")
        }
    }
}

@Composable
fun PantallaDashboard(
    nombreUsuario: String,
    verHistorial: () -> Unit,
    verDispositivo: () -> Unit,
    cerrarSesion: () -> Unit
){

    // aqui guardamos el estado de los lugares
    var lugar1 by remember { mutableStateOf("Cargando...") }
    var lugar2 by remember { mutableStateOf("Cargando...") }
    var lugar3 by remember { mutableStateOf("Cargando...") }

    var ocupados by remember { mutableStateOf(0) }

    // aqui mostramos lo que pasa con la barrera
    var mensajeBarrera by remember {
        mutableStateOf("")
    }

    // datos del dispositivo
    var nombreDispositivo by remember {
        mutableStateOf("SmartPark-01")
    }

    var estadoDispositivo by remember {
        mutableStateOf("Cargando...")
    }

    var ultimaConexion by remember {
        mutableStateOf("")
    }

    var limite by remember {
        mutableStateOf("2")
    }

    var mensajeAlerta by remember {
        mutableStateOf("")
    }

    var ubicacionDispositivo by remember {
        mutableStateOf("")
    }


    val scope = rememberCoroutineScope()

    // cuando abre el dashboard consultamos el servidor
    LaunchedEffect(Unit) {

        while (true) {

            // obtenemos el estado de los lugares
            val respuesta = obtenerEstado()

            // obtenemos los datos de la esp32
            val dispositivo = obtenerDispositivo()

            // obtenemos la alerta
            val alerta = obtenerAlerta()

            if (dispositivo != null) {

                nombreDispositivo = dispositivo[0]
                ubicacionDispositivo = dispositivo[1]
                estadoDispositivo = dispositivo[2]
                ultimaConexion = dispositivo[3]
            }

            if (respuesta != null) {

                lugar1 = respuesta[0]
                lugar2 = respuesta[1]
                lugar3 = respuesta[2]

                ocupados = respuesta[3].toInt()
            }

            if (alerta != null) {

                mensajeAlerta = alerta
            }

            // actualizamos cada 3 segundos
            delay(3000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "SmartPark",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(
            text = "Bienvenido, $nombreUsuario"
        )
        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(15.dp)
            ) {

                Text(
                    text = nombreDispositivo,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = "Estado: ${estadoDispositivo.uppercase()}"
                )

                Text(
                    text = "Última conexión: $ultimaConexion"
                )

                Text(
                    text = "Ubicacion: $ubicacionDispositivo"
                )
            }
        }

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        Text(
            text = "Estado del estacionamiento",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text("Lugar 1: $lugar1")

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text("Lugar 2: $lugar2")

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text("Lugar 3: $lugar3")
            }
        }

        Spacer(
            modifier = Modifier.height(25.dp)
        )

        // calculamos los lugares libres
        val libres = 3 - ocupados

// calculamos el porcentaje de ocupacion
        val porcentaje = (ocupados * 100) / 3

        // hacemos una recomendacion dependiendo de los lugares ocupados
        val recomendacion = when (ocupados) {

            0 -> "Alta disponibilidad, puedes ingresar"

            1 -> "Buena disponibilidad"

            2 -> "Pocos lugares disponibles"

            else -> "Estacionamiento lleno"
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(15.dp)
            ) {

                Text("Ocupados: $ocupados")

                Text("Libres: $libres")

                Text("Ocupación: $porcentaje%")
            }
        }
        Spacer(
            modifier = Modifier.height(15.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(15.dp)
            ) {

                Text(
                    text = "Recomendacion",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(recomendacion)
            }
        }

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        Button(
            onClick = {

                verHistorial()
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Ver historial")
        }

        Spacer(
            modifier = Modifier.height(15.dp)
        )

        Button(
            onClick = {

                verDispositivo()
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Administrar dispositivo")
        }

        Button(
            onClick = {

                scope.launch {

                    mensajeBarrera = "Enviando comando..."

                    val respuesta =
                        mandarComando("ABRIR_BARRERA")

                    if (respuesta.contains("\"success\":true")) {

                        mensajeBarrera =
                            "Comando para abrir enviado"

                    } else {

                        mensajeBarrera =
                            "No se pudo enviar el comando"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Abrir barrera")
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Button(
            onClick = {

                scope.launch {

                    mensajeBarrera = "Enviando comando..."

                    val respuesta =
                        mandarComando("CERRAR_BARRERA")

                    if (respuesta.contains("\"success\":true")) {

                        mensajeBarrera =
                            "Comando para cerrar enviado"

                    } else {

                        mensajeBarrera =
                            "No se pudo enviar el comando"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Cerrar barrera")
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Button(
            onClick = {
                cerrarSesion()
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Cerrar sesion")
        }


        Spacer(
            modifier = Modifier.height(40.dp)
        )

        Text(mensajeBarrera)

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Text(
            text = "Limite de ocupacion"
        )

        OutlinedTextField(
            value = limite,
            onValueChange = {
                limite = it
            },
            label = {
                Text("Limite")
            }
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Button(
            onClick = {

                scope.launch {

                    val respuesta =
                        guardarLimite(limite)

                    if (respuesta.contains("\"success\":true")) {

                        mensajeAlerta =
                            "Limite actualizado"

                    } else {

                        mensajeAlerta =
                            "No se pudo actualizar"
                    }
                }
            }
        ) {

            Text("Guardar limite")
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        Text(mensajeAlerta)


    }
}

// esta funcion cambia el limite de ocupacion
suspend fun guardarLimite(
    limite: String
): String {

    return withContext(Dispatchers.IO) {

        try {

            val url = URL(
                "http://192.168.1.46/smartpark/api/configuracion.php"
            )

            val conexion =
                url.openConnection() as HttpURLConnection

            conexion.requestMethod = "POST"
            conexion.doOutput = true

            conexion.connectTimeout = 5000
            conexion.readTimeout = 5000

            conexion.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )

            val datos =
                "limite=" +
                        URLEncoder.encode(
                            limite,
                            "UTF-8"
                        )

            conexion.outputStream.use { salida ->

                salida.write(
                    datos.toByteArray()
                )

                salida.flush()
            }

            val respuesta =
                conexion.inputStream
                    .bufferedReader()
                    .readText()

            conexion.disconnect()

            respuesta

        } catch (e: Exception) {

            "Error"
        }
    }
}
// esta funcion registra un usuario nuevo
suspend fun registrarUsuario(
    nombre: String,
    correo: String,
    password: String
): String {

    return withContext(Dispatchers.IO) {

        try {

            val url = URL(
                "http://192.168.1.46/smartpark/api/registro.php"
            )

            val conexion =
                url.openConnection() as HttpURLConnection

            conexion.requestMethod = "POST"
            conexion.doOutput = true

            conexion.connectTimeout = 5000
            conexion.readTimeout = 5000

            conexion.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )

            // armamos los datos del registro
            val datos =
                "nombre=" + URLEncoder.encode(nombre, "UTF-8") +
                        "&correo=" + URLEncoder.encode(correo, "UTF-8") +
                        "&password=" + URLEncoder.encode(password, "UTF-8")

            // mandamos los datos
            conexion.outputStream.use { salida ->

                salida.write(
                    datos.toByteArray()
                )

                salida.flush()
            }

            val respuesta =
                conexion.inputStream
                    .bufferedReader()
                    .readText()

            conexion.disconnect()

            respuesta

        } catch (e: Exception) {

            "Error: ${e.message}"
        }
    }
}
// esta funcion actualiza los datos del dispositivo
suspend fun actualizarDispositivo(
    nombre: String,
    ubicacion: String
): String {

    return withContext(Dispatchers.IO) {

        try {

            val url = URL(
                "http://192.168.1.46/smartpark/api/actualizar_dispositivo.php"
            )

            val conexion =
                url.openConnection() as HttpURLConnection

            conexion.requestMethod = "POST"
            conexion.doOutput = true

            conexion.connectTimeout = 5000
            conexion.readTimeout = 5000

            conexion.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )

            // armamos los datos
            val datos =
                "id=1" +
                        "&nombre=" + URLEncoder.encode(nombre, "UTF-8") +
                        "&ubicacion=" + URLEncoder.encode(ubicacion, "UTF-8")

            // mandamos los datos
            conexion.outputStream.use { salida ->

                salida.write(
                    datos.toByteArray()
                )

                salida.flush()
            }

            val respuesta =
                conexion.inputStream
                    .bufferedReader()
                    .readText()

            conexion.disconnect()

            respuesta

        } catch (e: Exception) {

            "Error: ${e.message}"
        }
    }
}
@Composable
fun PantallaHistorial(
    volver: () -> Unit
) {

    var historial by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var mensaje by remember {
        mutableStateOf("Cargando historial...")
    }

    // pedimos el historial cuando abre la pantalla
    LaunchedEffect(Unit) {



        val datos = obtenerHistorial()

        if (datos != null) {

            historial = datos
            mensaje = ""

        } else {

            mensaje = "No se pudo cargar el historial"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(25.dp)
    ) {

        Text(
            text = "Historial",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Button(
            onClick = {

                volver()
            }
        ) {

            Text("Volver")
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        if (mensaje.isNotEmpty()) {

            Text(mensaje)
        }

        // mostramos las mediciones
        historial.forEach { medicion ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            ) {

                Text(
                    text = medicion,
                    modifier = Modifier.padding(15.dp)
                )
            }
        }
    }
}

// esta funcion trae las mediciones guardadas
suspend fun obtenerHistorial(): List<String>? {

    return withContext(Dispatchers.IO) {

        try {

            val url = URL(
                "http://192.168.1.46/smartpark/api/historial.php"
            )

            val conexion =
                url.openConnection() as HttpURLConnection

            conexion.requestMethod = "GET"

            conexion.connectTimeout = 5000
            conexion.readTimeout = 5000

            val respuesta =
                conexion.inputStream
                    .bufferedReader()
                    .readText()

            conexion.disconnect()

            val json = JSONObject(respuesta)

            val datos =
                json.getJSONArray("historial")

            val lista =
                mutableListOf<String>()

            // recorremos las mediciones
            for (i in 0 until datos.length()) {

                val medicion =
                    datos.getJSONObject(i)

                val espacio =
                    medicion.getString("espacio")

                val distancia =
                    medicion.getString("distancia")

                val ocupado =
                    medicion.getString("ocupado")

                val fecha =
                    medicion.getString("fecha")

                var estado = "LIBRE"

                if (ocupado == "1") {
                    estado = "OCUPADO"
                }

                lista.add(
                    "Lugar $espacio\n" +
                            "Estado: $estado\n" +
                            "Distancia: $distancia cm\n" +
                            "Fecha: $fecha"
                )
            }

            lista

        } catch (e: Exception) {

            null
        }
    }
}

// esta funcion consulta el estado de los 3 lugares
suspend fun obtenerEstado(): List<String>? {

    return withContext(Dispatchers.IO) {

        try {

            val url = URL(
                "http://192.168.1.46/smartpark/api/estado.php"
            )

            val conexion =
                url.openConnection() as HttpURLConnection

            conexion.requestMethod = "GET"

            conexion.connectTimeout = 5000
            conexion.readTimeout = 5000

            val respuesta =
                conexion.inputStream
                    .bufferedReader()
                    .readText()

            conexion.disconnect()

            // convertimos la respuesta json
            val json = JSONObject(respuesta)

            val espacios =
                json.getJSONArray("espacios")

            val estados =
                mutableListOf<String>()

            var ocupados = 0

            // revisamos los 3 espacios
            for (i in 0 until espacios.length()) {

                val espacio =
                    espacios.getJSONObject(i)

                val ocupado =
                    espacio.getInt("ocupado")

                if (ocupado == 1) {

                    estados.add("OCUPADO")
                    ocupados++

                } else {

                    estados.add("LIBRE")
                }
            }

            // agregamos el numero total de ocupados
            estados.add(
                ocupados.toString()
            )

            estados

        } catch (e: Exception) {

            null
        }
    }
}

// esta funcion manda un comando para la barrera
suspend fun mandarComando(comando: String): String {

    return withContext(Dispatchers.IO) {

        try {

            val url = URL(
                "http://192.168.1.46/smartpark/api/comando.php"
            )

            val conexion =
                url.openConnection() as HttpURLConnection

            conexion.requestMethod = "POST"
            conexion.doOutput = true

            conexion.connectTimeout = 5000
            conexion.readTimeout = 5000

            conexion.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )

            // armamos los datos que vamos a mandar
            val datos =
                "dispositivo_id=1" +
                        "&comando=" +
                        URLEncoder.encode(
                            comando,
                            "UTF-8"
                        )

            // mandamos los datos
            conexion.outputStream.use { salida ->

                salida.write(
                    datos.toByteArray()
                )

                salida.flush()
            }

            val respuesta =
                conexion.inputStream
                    .bufferedReader()
                    .readText()

            conexion.disconnect()

            respuesta

        } catch (e: Exception) {

            "Error: ${e.message}"
        }
    }
}


// esta funcion manda los datos al servidor
suspend fun iniciarSesion(
    correo: String,
    password: String
): String {

    return withContext(Dispatchers.IO) {

        try {

            // direccion de nuestro login
            val url = URL(
                "http://192.168.1.46/smartpark/api/login.php"
            )

            val conexion =
                url.openConnection() as HttpURLConnection

            // vamos a mandar datos por POST
            conexion.requestMethod = "POST"
            conexion.doOutput = true

            // tiempo maximo para conectarse
            conexion.connectTimeout = 5000

            // tiempo maximo para esperar la respuesta
            conexion.readTimeout = 5000


            // le decimos a php como van los datos
            conexion.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded"
            )

            // armamos los datos del login
            val datos =
                "correo=" + URLEncoder.encode(correo, "UTF-8") +
                        "&password=" + URLEncoder.encode(password, "UTF-8")

            // mandamos los datos
            conexion.outputStream.use { salida ->

                salida.write(
                    datos.toByteArray()
                )

                salida.flush()
            }

            // vemos que codigo regreso el servidor
            val codigo = conexion.responseCode

            // si php respondio correctamente
            if (codigo == 200) {

                val respuesta =
                    conexion.inputStream
                        .bufferedReader()
                        .readText()

                conexion.disconnect()

                respuesta

            } else {

                "Error HTTP: $codigo"
            }

        } catch (e: Exception) {

            // mostramos el error para saber que esta pasando
            "Error: ${e.message}"
        }
    }
}

// esta funcion consulta el estado del dispositivo
suspend fun obtenerDispositivo(): List<String>? {

    return withContext(Dispatchers.IO) {

        try {

            val url = URL(
                "http://192.168.1.46/smartpark/api/dispositivo.php"
            )

            val conexion =
                url.openConnection() as HttpURLConnection

            conexion.requestMethod = "GET"

            conexion.connectTimeout = 5000
            conexion.readTimeout = 5000

            val respuesta =
                conexion.inputStream
                    .bufferedReader()
                    .readText()

            conexion.disconnect()

            val json = JSONObject(respuesta)

            val dispositivo =
                json.getJSONObject("dispositivo")

            val nombre =
                dispositivo.getString("nombre")
            val ubicacion =
                dispositivo.getString("ubicacion")

            val estado =
                dispositivo.getString("estado")

            val ultimaConexion =
                dispositivo.optString(
                    "ultima_conexion",
                    "Sin datos"
                )

            listOf(
                nombre,
                ubicacion,
                estado,
                ultimaConexion
            )

        } catch (e: Exception) {

            null
        }
    }
}

// esta funcion revisa si hay una alerta
suspend fun obtenerAlerta(): String? {

    return withContext(Dispatchers.IO) {

        try {

            val url = URL(
                "http://192.168.1.46/smartpark/api/alerta.php"
            )

            val conexion =
                url.openConnection() as HttpURLConnection

            conexion.requestMethod = "GET"

            conexion.connectTimeout = 5000
            conexion.readTimeout = 5000

            val respuesta =
                conexion.inputStream
                    .bufferedReader()
                    .readText()

            conexion.disconnect()

            // convertimos la respuesta a json
            val json = JSONObject(respuesta)

            val hayAlerta =
                json.getBoolean("alerta")

            val mensaje =
                json.getString("mensaje")

            // si hay alerta mandamos el mensaje
            if (hayAlerta) {

                mensaje

            } else {

                ""
            }

        } catch (e: Exception) {

            null
        }
    }
}
