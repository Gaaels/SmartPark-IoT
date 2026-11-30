<?php

// usamos la conexion con la base de datos
include "conexion.php";

// la respuesta sera en json
header("Content-Type: application/json");

// recibimos el id del dispositivo
$dispositivo_id = $_GET["dispositivo_id"];

// buscamos el primer comando que siga pendiente
$sql = "SELECT id, comando
        FROM comandos
        WHERE dispositivo_id = ?
        AND estado = 'pendiente'
        ORDER BY id ASC
        LIMIT 1";

$consulta = $conexion->prepare($sql);

// colocamos el id del dispositivo
$consulta->bind_param(
    "i",
    $dispositivo_id
);

// hacemos la consulta
$consulta->execute();

$resultado = $consulta->get_result();


// revisamos si hay algun comando pendiente
if ($resultado->num_rows > 0) {

    $dato = $resultado->fetch_assoc();

    echo json_encode([
        "success" => true,
        "hay_comando" => true,
        "id" => $dato["id"],
        "comando" => $dato["comando"]
    ]);

} else {

    echo json_encode([
        "success" => true,
        "hay_comando" => false,
        "mensaje" => "No hay comandos pendientes"
    ]);
}

?>