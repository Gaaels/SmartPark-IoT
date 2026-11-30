<?php

// usamos la conexion con la base de datos
include "conexion.php";

// indicamos que vamos a descargar un archivo csv
header("Content-Type: text/csv");
header("Content-Disposition: attachment; filename=historial_smartpark.csv");

// abrimos la salida del archivo
$archivo = fopen("php://output", "w");

// ponemos los titulos de las columnas
fputcsv($archivo, [
    "ID",
    "Espacio",
    "Distancia",
    "Ocupado",
    "Fecha"
]);

// buscamos las mediciones
$sql = "SELECT id, espacio, distancia, ocupado, fecha
        FROM mediciones
        ORDER BY id DESC";

$resultado = $conexion->query($sql);

// recorremos las mediciones
while ($fila = $resultado->fetch_assoc()) {

    fputcsv($archivo, [
        $fila["id"],
        $fila["espacio"],
        $fila["distancia"],
        $fila["ocupado"],
        $fila["fecha"]
    ]);
}

// cerramos el archivo
fclose($archivo);

?>