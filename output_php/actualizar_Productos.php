<?php
include 'conexion.php';
 try {
  $sql = "UPDATE Productos SET Nombre = ?, Precio = ?, Ubicacion = ?, Categoria = ? WHERE id = ?";
  $stmt = $pdo->prepare($sql);
  $stmt->execute([$_POST['Nombre'], $_POST['Precio'], $_POST['Ubicacion'], $_POST['Categoria'], $_POST['id']]);
  header('Location: index.php');
} catch (Exception $e) { echo 'Error: ' . $e->getMessage(); }
?>