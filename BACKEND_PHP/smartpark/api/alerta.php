<?php

// usamos la conexion con la base de datos
include "conexion.php";

// la respuesta sera en json
header("Content-Type: application/json");

// primero obtenemos el limite configurado
$sql_limite = "SELECT limite_ocupacion
               FROM configuracion
               WHERE id = 1";

$resultado_limite = $conexion->query($sql_limite);

$dato_limite = $resultado_limite->fetch_assoc();

$limite = $dato_limite["limite_ocupacion"];


// aqui vamos a contar cuantos espacios estan ocupados
$ocupados = 0;


// revisamos los 3 espacios
for ($espacio = 1; $espacio <= 3; $espacio++) {

    // buscamos la ultima medicion de cada espacio
    $sql = "SELECT ocupado
            FROM mediciones
            WHERE espacio = ?
            ORDER BY id DESC
            LIMIT 1";

    $consulta = $conexion->prepare($sql);

    $consulta->bind_param(
        "i",
        $espacio
    );

    $consulta->execute();

    $resultado = $consulta->get_result();


    // si encontramos una medicion revisamos si esta ocupado
    if ($resultado->num_rows > 0) {

        $dato = $resultado->fetch_assoc();

        if ($dato["ocupado"] == 1) {

            $ocupados++;
        }
    }
}


// revisamos si se llego al limite
if ($ocupados >= $limite) {

    $alerta = true;
    $mensaje = "Alerta: estacionamiento casi lleno";

} else {

    $alerta = false;
    $mensaje = "Ocupacion normal";
}


// mandamos el resultado
echo json_encode([
    "success" => true,
    "ocupados" => $ocupados,
    "limite" => $limite,
    "alerta" => $alerta,
    "mensaje" => $mensaje
]);

?>