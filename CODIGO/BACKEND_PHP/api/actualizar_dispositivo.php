<?php

// usamos la conexion con la base de datos
include "conexion.php";

// la respuesta sera en json
header("Content-Type: application/json");

// revisamos que lleguen datos por post
if ($_SERVER["REQUEST_METHOD"] == "POST") {

    // recibimos los nuevos datos
    $id = $_POST["id"];
    $nombre = $_POST["nombre"];
    $ubicacion = $_POST["ubicacion"];

    // actualizamos el dispositivo
    $sql = "UPDATE dispositivos
            SET nombre = ?, ubicacion = ?
            WHERE id = ?";

    $consulta = $conexion->prepare($sql);

    $consulta->bind_param(
        "ssi",
        $nombre,
        $ubicacion,
        $id
    );

    if ($consulta->execute()) {

        echo json_encode([
            "success" => true,
            "mensaje" => "Dispositivo actualizado"
        ]);

    } else {

        echo json_encode([
            "success" => false,
            "mensaje" => "No se pudo actualizar"
        ]);
    }

} else {

    echo json_encode([
        "success" => false,
        "mensaje" => "Metodo no permitido"
    ]);
}

?>