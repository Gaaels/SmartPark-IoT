#include <WiFi.h>
#include <HTTPClient.h>

// datos del wifi
const char* nombreWifi = "TU_WIFI";
const char* passwordWifi = "TU_PASSWORD_WIFI";

// ip de la computadora donde esta xampp
String servidorMedicion =
"http://192.168.1./smartpark/api/medicion.php";

String servidorComando =
"http://192.168.1./smartpark/api/comando_pendiente.php?dispositivo_id=1";

String servidorEjecutado =
"http://192.168.1./smartpark/api/comando_ejecutado.php";


// sirve para cambiar el estado del lugar 1
bool lugar1Ocupado = true;


// guardamos el tiempo para no mandar datos todo el tiempo
unsigned long tiempoAnterior = 0;


// cada cuantos milisegundos mandamos mediciones
unsigned long intervalo = 10000;


void setup() {

  Serial.begin(115200);

  delay(2000);

  // conectamos la esp32 al wifi
  WiFi.begin(nombreWifi, passwordWifi);

  Serial.println("Conectando al WiFi...");

  while (WiFi.status() != WL_CONNECTED) {

    delay(500);

    Serial.print(".");
  }

  Serial.println();
  Serial.println("WiFi conectado");

  Serial.print("IP ESP32: ");
  Serial.println(WiFi.localIP());

  Serial.println("----------------------");
}


void loop() {

  // revisamos si hay comandos para la barrera
  revisarComando();


  // revisamos si ya pasaron 10 segundos
  if (millis() - tiempoAnterior >= intervalo) {

    tiempoAnterior = millis();

    // mandamos las mediciones simuladas
    enviarMediciones();
  }


  delay(1000);
}


// aqui simulamos los 3 lugares
void enviarMediciones() {

  Serial.println();
  Serial.println("Enviando mediciones...");


  // lugar 1 cambia entre libre y ocupado
  if (lugar1Ocupado) {

    enviarMedicion(
      1,
      8.0,
      1
    );

  } else {

    enviarMedicion(
      1,
      35.0,
      0
    );
  }


  // lugar 2 libre
  enviarMedicion(
    2,
    40.0,
    0
  );


  // lugar 3 libre
  enviarMedicion(
    3,
    45.0,
    0
  );


  // cambiamos el estado para la siguiente prueba
  lugar1Ocupado = !lugar1Ocupado;

  Serial.println("----------------------");
}


// esta funcion manda una medicion al servidor
void enviarMedicion(
  int espacio,
  float distancia,
  int ocupado
) {

  if (WiFi.status() == WL_CONNECTED) {

    HTTPClient http;

    http.begin(
      servidorMedicion
    );

    http.addHeader(
      "Content-Type",
      "application/x-www-form-urlencoded"
    );


    // armamos los datos
    String datos =
      "dispositivo_id=1"
      "&espacio=" + String(espacio) +
      "&distancia=" + String(distancia) +
      "&ocupado=" + String(ocupado);


    // mandamos los datos
    int codigo =
      http.POST(datos);


    Serial.print("Lugar ");
    Serial.print(espacio);

    Serial.print(" | Distancia: ");
    Serial.print(distancia);

    if (ocupado == 1) {

      Serial.print(" | OCUPADO");

    } else {

      Serial.print(" | LIBRE");
    }

    Serial.print(" | HTTP: ");
    Serial.println(codigo);


    http.end();
  }
}


// revisamos si existe algun comando pendiente
void revisarComando() {

  if (WiFi.status() == WL_CONNECTED) {

    HTTPClient http;

    http.begin(
      servidorComando
    );

    int codigo =
      http.GET();


    if (codigo == 200) {

      String respuesta =
        http.getString();


      // revisamos si hay comando para abrir
      if (
        respuesta.indexOf(
          "ABRIR_BARRERA"
        ) >= 0
      ) {

        Serial.println();
        Serial.println(
          "Comando recibido: ABRIR_BARRERA"
        );

        Serial.println(
          "SIMULACION: Barrera abierta"
        );

        int id =
          obtenerId(respuesta);

        marcarEjecutado(id);
      }


      // revisamos si hay comando para cerrar
      else if (
        respuesta.indexOf(
          "CERRAR_BARRERA"
        ) >= 0
      ) {

        Serial.println();
        Serial.println(
          "Comando recibido: CERRAR_BARRERA"
        );

        Serial.println(
          "SIMULACION: Barrera cerrada"
        );

        int id =
          obtenerId(respuesta);

        marcarEjecutado(id);
      }
    }


    http.end();
  }
}


// sacamos el id que mando php
int obtenerId(
  String respuesta
) {

  int posicion =
    respuesta.indexOf("\"id\":");

  if (posicion == -1) {

    return 0;
  }


  posicion =
    posicion + 5;


  int final =
    respuesta.indexOf(
      ",",
      posicion
    );


  String numero =
    respuesta.substring(
      posicion,
      final
    );


  return numero.toInt();
}


// avisamos que el comando ya se realizo
void marcarEjecutado(
  int id
) {

  if (id == 0) {

    return;
  }


  HTTPClient http;

  http.begin(
    servidorEjecutado
  );

  http.addHeader(
    "Content-Type",
    "application/x-www-form-urlencoded"
  );


  String datos =
    "id=" + String(id);


  int codigo =
    http.POST(datos);


  Serial.print(
    "Marcando comando como ejecutado | HTTP: "
  );

  Serial.println(codigo);


  http.end();
}
