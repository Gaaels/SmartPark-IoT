<?php

// usamos la conexion con la base de datos
include "conexion.php";

// la respuesta sera en json
header("Content-Type: application/json");

// revisamos que los datos lleguen por POST
if ($_SERVER["REQUEST_METHOD"] == "POST") {

    // recibimos el dispositivo y el comando
    $dispositivo_id = $_POST["dispositivo_id"];
    $comando = $_POST["comando"];

    // guardamos el comando como pendiente
    $sql = "INSERT INTO comandos
            (dispositivo_id, comando, estado)
            VALUES (?, ?, 'pendiente')";

    $consulta = $conexion->prepare($sql);

    $consulta->bind_param(
        "is",
        $dispositivo_id,
        $comando
    );

    // intentamos guardar el comando
    if ($consulta->execute()) {

        echo json_encode([
            "success" => true,
            "mensaje" => "Comando guardado",
            "comando" => $comando
        ]);

    } else {

        echo json_encode([
            "success" => false,
            "mensaje" => "No se pudo guardar el comando"
        ]);
    }

} else {

    echo json_encode([
        "success" => false,
        "mensaje" => "Metodo no permitido"
    ]);
}

?>