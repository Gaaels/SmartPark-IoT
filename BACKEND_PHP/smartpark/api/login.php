<?php

// usamos la conexion con la base de datos
include "conexion.php";

// revisamos que los datos lleguen por POST
if ($_SERVER["REQUEST_METHOD"] == "POST") {

    // recibimos correo y contraseña
    $correo = $_POST["correo"];
    $password = $_POST["password"];

    // buscamos al usuario por su correo
    $sql = "SELECT * FROM usuarios WHERE correo = ?";

    $consulta = $conexion->prepare($sql);

    // colocamos el correo en la consulta
    $consulta->bind_param("s", $correo);

    // ejecutamos la consulta
    $consulta->execute();

    // obtenemos el resultado
    $resultado = $consulta->get_result();

    // revisamos si encontramos al usuario
    if ($resultado->num_rows > 0) {

        $usuario = $resultado->fetch_assoc();

        // revisamos si la contraseña es correcta
        if (password_verify($password, $usuario["password"])) {

            echo json_encode([
                "success" => true,
                "mensaje" => "Inicio de sesion correcto",
                "nombre" => $usuario["nombre"]
            ]);

        } else {

            echo json_encode([
                "success" => false,
                "mensaje" => "Contraseña incorrecta"
            ]);
        }

    } else {

        echo json_encode([
            "success" => false,
            "mensaje" => "Usuario no encontrado"
        ]);
    }

} else {

    echo json_encode([
        "success" => false,
        "mensaje" => "Metodo no permitido"
    ]);
}

?>