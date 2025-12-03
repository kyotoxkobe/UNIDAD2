<?php
include 'conexion.php';
 try {
  $sql = "INSERT INTO Empleados (Nombre, FechaIngreso, Direccion, CP, Salario, EsActivo, DepartamentoID) VALUES (?, ?, ?, ?, ?, ?, ?)";
  $stmt = $pdo->prepare($sql);
  $stmt->execute([$_POST['Nombre'], $_POST['FechaIngreso'], $_POST['Direccion'], $_POST['CP'], $_POST['Salario'], $_POST['EsActivo'], $_POST['DepartamentoID']]);
  header('Location: index.php');
} catch (Exception $e) { echo 'Error: ' . $e->getMessage(); }
?>