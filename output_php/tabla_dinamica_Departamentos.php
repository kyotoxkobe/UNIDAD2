<?php include 'conexion.php';
$stmt = $pdo->query('SELECT * FROM Departamentos');
?>
<table class='table table-striped table-hover'><thead><tr><th>Nombre</th><th>DireccionDepa</th><th>Presupuesto</th><th>Acciones</th></tr></thead><tbody>
<?php while($row = $stmt->fetch(PDO::FETCH_ASSOC)): ?>
<tr>
<td><?= htmlspecialchars($row['Nombre']) ?></td>
<td><?= htmlspecialchars($row['DireccionDepa']) ?></td>
<td><?= htmlspecialchars($row['Presupuesto']) ?></td>
<td><a href='eliminar_Departamentos.php?id=<?= $row['id'] ?>' class='btn btn-danger btn-sm'>Eliminar</a></td></tr>
<?php endwhile; ?></tbody></table>