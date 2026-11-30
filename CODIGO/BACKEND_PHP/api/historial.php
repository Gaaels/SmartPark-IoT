<?php

// usamos la conexion con la base de datos
include "conexion.php";

// indicamos que la respuesta sera en json
header("Content-Type: application/json");

// buscamos las mediciones guardadas
$sql = "SELECT id, espacio, distancia, ocupado, fecha
        FROM mediciones
        ORDER BY id DESC";

$resultado = $conexion->query($sql);

// aqui vamos a guardar todas las mediciones
$historial = [];

// recorremos los resultados
while ($fila = $resultado->fetch_assoc()) {

    $historial[] = $fila;
}

// mandamos el historial
echo json_encode([
    "success" => true,
    "historial" => $historial
]);

?>