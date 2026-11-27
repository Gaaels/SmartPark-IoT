<?php

// usamos la conexion con la base de datos
include "conexion.php";

// la respuesta sera en json
header("Content-Type: application/json");

// buscamos el dispositivo principal
$sql = "SELECT id, nombre, ubicacion, estado, ultima_conexion
        FROM dispositivos
        WHERE id = 1";

$resultado = $conexion->query($sql);

// revisamos si encontramos el dispositivo
if ($resultado->num_rows > 0) {

    $dispositivo = $resultado->fetch_assoc();

    echo json_encode([
        "success" => true,
        "dispositivo" => $dispositivo
    ]);

} else {

    echo json_encode([
        "success" => false,
        "mensaje" => "Dispositivo no encontrado"
    ]);
}

?>