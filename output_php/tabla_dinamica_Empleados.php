<?php include 'conexion.php';
$stmt = $pdo->query('SELECT * FROM Empleados');
?>
<table class='table table-striped table-hover'><thead><tr><th>Nombre</th><th>FechaIngreso</th><th>Direccion</th><th>CP</th><th>Salario</th><th>EsActivo</th><th>Acciones</th></tr></thead><tbody>
<?php while($row = $stmt->fetch(PDO::FETCH_ASSOC)): ?>
<tr>
<td><?= htmlspecialchars($row['Nombre']) ?></td>
<td><?= htmlspecialchars($row['FechaIngreso']) ?></td>
<td><?= htmlspecialchars($row['Direccion']) ?></td>
<td><?= htmlspecialchars($row['CP']) ?></td>
<td><?= htmlspecialchars($row['Salario']) ?></td>
<td><?= $row['EsActivo'] ? 'Si' : 'No' ?></td>
<td><a href='eliminar_Empleados.php?id=<?= $row['id'] ?>' class='btn btn-danger btn-sm'>Eliminar</a></td></tr>
<?php endwhile; ?></tbody></table>