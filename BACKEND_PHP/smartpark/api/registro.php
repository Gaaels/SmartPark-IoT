<?php

// usamos la conexion con la base de datos
include "conexion.php";

// revisamos que los datos lleguen por POST
if ($_SERVER["REQUEST_METHOD"] == "POST") {

    // recibimos los datos del usuario
    $nombre = $_POST["nombre"];
    $correo = $_POST["correo"];
    $password = $_POST["password"];

    // protegemos la contraseña antes de guardarlas
    $password_segura = password_hash($password, PASSWORD_DEFAULT);

    // preparamos el registro del usuario
    $sql = "INSERT INTO usuarios (nombre, correo, password)
            VALUES (?, ?, ?)";

    $consulta = $conexion->prepare($sql);

    // colocamos los datos en la consulta
    $consulta->bind_param(
        "sss",
        $nombre,
        $correo,
        $password_segura
    );

    // intentamos guardar al usuario
    if ($consulta->execute()) {

        echo json_encode([
            "success" => true,
            "mensaje" => "Usuario registrado"
        ]);

    } else {

        echo json_encode([
            "success" => false,
            "mensaje" => "No se pudo registrar el usuario"
        ]);
    }

} else {

    echo json_encode([
        "success" => false,
        "mensaje" => "Metodo no permitido"
    ]);
}

?>