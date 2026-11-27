<?php

// usamos la conexion con la base de datos
include "conexion.php";

// la respuesta sera en json
header("Content-Type: application/json");

// revisamos que los datos lleguen por POST
if ($_SERVER["REQUEST_METHOD"] == "POST") {

    // recibimos el id del comando
    $id = $_POST["id"];

    // cambiamos el estado a ejecutado
    $sql = "UPDATE comandos
            SET estado = 'ejecutado'
            WHERE id = ?";

    $consulta = $conexion->prepare($sql);

    // colocamos el id en la consulta
    $consulta->bind_param(
        "i",
        $id
    );

    // ejecutamos la actualizacion
    if ($consulta->execute()) {

        echo json_encode([
            "success" => true,
            "mensaje" => "Comando ejecutado"
        ]);

    } else {

        echo json_encode([
            "success" => false,
            "mensaje" => "No se pudo actualizar el comando"
        ]);
    }

} else {

    echo json_encode([
        "success" => false,
        "mensaje" => "Metodo no permitido"
    ]);
}

?>