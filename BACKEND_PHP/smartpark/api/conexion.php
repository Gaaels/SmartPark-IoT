<?php

// datos para conectarnos a mysql
$servidor = "localhost";
$usuario = "root";
$password = "";
$base_datos = "smartpark";

// hacemos la conexion con la base de datos
$conexion = new mysqli(
    $servidor,
    $usuario,
    $password,
    $base_datos
);

// revisamos si hubo algun error
if ($conexion->connect_error) {
    die("Error de conexion: " . $conexion->connect_error);
}

?>