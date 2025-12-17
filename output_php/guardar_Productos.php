<?php
include 'conexion.php';
 try {
  $sql = "INSERT INTO Productos (Nombre, Precio, Ubicacion, Categoria) VALUES (?, ?, ?, ?)";
  $stmt = $pdo->prepare($sql);
  $stmt->execute([$_POST['Nombre'], $_POST['Precio'], $_POST['Ubicacion'], $_POST['Categoria']]);
  header('Location: index.php');
} catch (Exception $e) { echo 'Error: ' . $e->getMessage(); }
?>