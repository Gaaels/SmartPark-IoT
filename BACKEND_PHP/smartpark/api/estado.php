<?php

// usamos la conexion con la base de datos
include "conexion.php";

// indicamos que vamos a responder con json
header("Content-Type: application/json");

// aqui guardaremos los espacios
$espacios = [];

// revisamos los 3 lugares del estacionamiento
for ($numero = 1; $numero <= 3; $numero++) {

    // buscamos la ultima medicion de cada espacio
    $sql = "SELECT espacio, distancia, ocupado, fecha
            FROM mediciones
            WHERE espacio = ?
            ORDER BY id DESC
            LIMIT 1";

    $consulta = $conexion->prepare($sql);

    $consulta->bind_param(
        "i",
        $numero
    );

    $consulta->execute();

    $resultado = $consulta->get_result();

    // si encontramos una medicion la guardamos
    if ($resultado->num_rows > 0) {

        $dato = $resultado->fetch_assoc();

        $espacios[] = $dato;

    } else {

        // si todavia no hay medicion dejamos el espacio sin datos
        $espacios[] = [
            "espacio" => $numero,
            "distancia" => null,
            "ocupado" => null,
            "fecha" => null
        ];
    }
}

// mandamos los datos de los 3 espacios
echo json_encode([
    "success" => true,
    "espacios" => $espacios
]);

?>