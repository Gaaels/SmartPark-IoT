<?php

// usamos la conexion con la base de datos
include "conexion.php";

// la respuesta sera en json
header("Content-Type: application/json");

// si mandamos un nuevo limite lo guardamos
if ($_SERVER["REQUEST_METHOD"] == "POST") {

    // recibimos el nuevo limite
    $limite = $_POST["limite"];

    // actualizamos la configuracion
    $sql = "UPDATE configuracion
            SET limite_ocupacion = ?
            WHERE id = 1";

    $consulta = $conexion->prepare($sql);

    $consulta->bind_param(
        "i",
        $limite
    );

    if ($consulta->execute()) {

        echo json_encode([
            "success" => true,
            "mensaje" => "Limite actualizado",
            "limite" => $limite
        ]);

    } else {

        echo json_encode([
            "success" => false,
            "mensaje" => "No se pudo actualizar"
        ]);
    }

} else {

    // si solo abrimos la pagina mostramos el limite actual
    $sql = "SELECT limite_ocupacion
            FROM configuracion
            WHERE id = 1";

    $resultado = $conexion->query($sql);

    $dato = $resultado->fetch_assoc();

    echo json_encode([
        "success" => true,
        "limite" => $dato["limite_ocupacion"]
    ]);
}

?>