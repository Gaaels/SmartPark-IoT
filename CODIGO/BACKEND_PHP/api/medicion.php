<?php

// usamos la conexion con la base de datos
include "conexion.php";

// indicamos que la respuesta sera en formato json
header("Content-Type: application/json");

// revisamos que los datos lleguen por POST
if ($_SERVER["REQUEST_METHOD"] == "POST") {

    // recibimos los datos que mandara la esp32
    $dispositivo_id = $_POST["dispositivo_id"];
    $espacio = $_POST["espacio"];
    $distancia = $_POST["distancia"];
    $ocupado = $_POST["ocupado"];

    // guardamos la medicion
    $sql = "INSERT INTO mediciones
            (dispositivo_id, espacio, distancia, ocupado)
            VALUES (?, ?, ?, ?)";

    $consulta = $conexion->prepare($sql);

    $consulta->bind_param(
        "iidi",
        $dispositivo_id,
        $espacio,
        $distancia,
        $ocupado
    );

    if ($consulta->execute()) {

        // actualizamos que la esp32 esta conectada
        $sql_estado = "UPDATE dispositivos
                       SET estado = 'conectado',
                           ultima_conexion = NOW()
                       WHERE id = ?";

        $estado = $conexion->prepare($sql_estado);

        $estado->bind_param(
            "i",
            $dispositivo_id
        );

        $estado->execute();

        echo json_encode([
            "success" => true,
            "mensaje" => "Medicion guardada"
        ]);

    } else {

        echo json_encode([
            "success" => false,
            "mensaje" => "No se pudo guardar la medicion"
        ]);
    }

} else {

    echo json_encode([
        "success" => false,
        "mensaje" => "Metodo no permitido"
    ]);
}

?>