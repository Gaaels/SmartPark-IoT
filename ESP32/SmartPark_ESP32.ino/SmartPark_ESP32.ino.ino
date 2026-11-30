#include <WiFi.h>
#include <HTTPClient.h>
#include <ESP32Servo.h>

Servo barrera;

int pinServo = 13;

// pines del sensor 1
int trig1 = 5;
int echo1 = 18;
// pines del sensor 2
int trig2 = 19;
int echo2 = 21;
//pines del sensor3
int trig3 = 22;
int echo3 = 23;
// datos del wifi
const char* nombreWifi = "Mega_2.4G_B76C";
const char* passwordWifi = "DDTYN79k";

// ip de la computadora donde esta xampp
String servidorMedicion =
"http://192.168.1.46/smartpark/api/medicion.php";

String servidorComando =
"http://192.168.1.46/smartpark/api/comando_pendiente.php?dispositivo_id=1";

String servidorEjecutado =
"http://192.168.1.46/smartpark/api/comando_ejecutado.php";


// sirve para cambiar el estado del lugar 1
bool lugar1Ocupado = true;


// guardamos el tiempo para no mandar datos todo el tiempo
unsigned long tiempoAnterior = 0;


// cada cuantos milisegundos mandamos mediciones
unsigned long intervalo = 10000;

// variables para el cierre automatico no bloqueante de la barrera
bool barreraAbierta = false;
unsigned long tiempoAperturaBarrera = 0;
unsigned long tiempoEsperaBarrera = 5000;


void setup() {
  // configuramos el sensor 1
pinMode(trig1, OUTPUT);
pinMode(echo1, INPUT);
// configuramos el sensor 2
pinMode(trig2, OUTPUT);
pinMode(echo2, INPUT);
//configuramos el sensor 3
pinMode(trig3, OUTPUT);
pinMode(echo3, INPUT);
// conectamos el servo al pin 13
barrera.attach(pinServo);

// dejamos la barrera cerrada al iniciar
barrera.write(0);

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

  // revisamos si la barrera esta abierta y ya pasaron 5 segundos para cerrarla
  if (barreraAbierta && (millis() - tiempoAperturaBarrera >= tiempoEsperaBarrera)) {

    barrera.write(0);
    barreraAbierta = false;

    Serial.println("Barrera cerrada automaticamente");
  }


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


  // leemos la distancia real del sensor 1
float distancia1 = medirDistancia1();

int ocupado1 = 0;

// si detecta algo cerca lo marcamos ocupado
if (distancia1 < 15) {

  ocupado1 = 1;
}

// mandamos la medicion real
enviarMedicion(
  1,
  distancia1,
  ocupado1
);


// leemos el sensor real del lugar 2
float distancia2 = medirDistancia2();

int ocupado2 = 0;

// si hay algo a menos de 15 cm esta ocupado
if (distancia2 < 15) {

  ocupado2 = 1;
}

// mandamos la medicion real
enviarMedicion(
  2,
  distancia2,
  ocupado2
);

// leemos el sensor real del lugar 3
float distancia3 = medirDistancia3();

int ocupado3 = 0;

if (distancia3 < 15) {
  ocupado3 = 1;
}

enviarMedicion(
  3,
  distancia3,
  ocupado3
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

        // abrimos la barrera y guardamos el instante de apertura
        barrera.write(90);
        barreraAbierta = true;
        tiempoAperturaBarrera = millis();

        Serial.println("Barrera abierta");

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

        // movemos el servo para cerrar la barrera
        barrera.write(0);
        barreraAbierta = false;

        Serial.println(
          "Barrera cerrada"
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
// esta funcion mide la distancia del sensor 1
float medirDistancia1() {

  digitalWrite(trig1, LOW);
  delayMicroseconds(2);

  digitalWrite(trig1, HIGH);
  delayMicroseconds(10);

  digitalWrite(trig1, LOW);

  long tiempo = pulseIn(
    echo1,
    HIGH,
    30000
  );

  // si no recibimos respuesta dejamos una distancia grande
  if (tiempo == 0) {
    return 400;
  }

  float distancia =
    tiempo * 0.0343 / 2;

  return distancia;
}
// esta funcion mide la distancia del sensor 2
float medirDistancia2() {

  digitalWrite(trig2, LOW);
  delayMicroseconds(2);

  digitalWrite(trig2, HIGH);
  delayMicroseconds(10);

  digitalWrite(trig2, LOW);

  long tiempo = pulseIn(
    echo2,
    HIGH,
    30000
  );

  // si no recibe respuesta dejamos una distancia grande
  if (tiempo == 0) {
    return 400;
  }

  float distancia =
    tiempo * 0.0343 / 2;

  return distancia;
}
// esta funcion mide la distancia del sensor 3
float medirDistancia3() {

  digitalWrite(trig3, LOW);
  delayMicroseconds(2);

  digitalWrite(trig3, HIGH);
  delayMicroseconds(10);

  digitalWrite(trig3, LOW);

  long tiempo = pulseIn(
    echo3,
    HIGH,
    30000
  );

  if (tiempo == 0) {
    return 400;
  }

  float distancia =
    tiempo * 0.0343 / 2;

  return distancia;
}
