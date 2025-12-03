<?php
include 'conexion.php';
 try {
  $sql = "INSERT INTO Departamentos (Nombre, DireccionDepa, Presupuesto) VALUES (?, ?, ?)";
  $stmt = $pdo->prepare($sql);
  $stmt->execute([$_POST['Nombre'], $_POST['DireccionDepa'], $_POST['Presupuesto']]);
  header('Location: index.php');
} catch (Exception $e) { echo 'Error: ' . $e->getMessage(); }
?>