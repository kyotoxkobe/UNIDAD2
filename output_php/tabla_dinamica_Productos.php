<?php include 'conexion.php';
$stmt = $pdo->query('SELECT * FROM Productos');
?>
<table class='table table-striped table-hover'><thead><tr><th>Nombre</th><th>Precio</th><th>Ubicacion</th><th>Categoria</th><th>Acciones</th></tr></thead><tbody>
<?php while($row = $stmt->fetch(PDO::FETCH_ASSOC)): ?>
<tr>
<td><?= htmlspecialchars($row['Nombre']) ?></td>
<td><?= htmlspecialchars($row['Precio']) ?></td>
<td><?= htmlspecialchars($row['Ubicacion']) ?></td>
<td><?= htmlspecialchars($row['Categoria']) ?></td>
<td><a href='editar_Productos.php?id=<?= $row['id'] ?>' class='btn btn-warning btn-sm me-2'>Editar</a><a href='eliminar_Productos.php?id=<?= $row['id'] ?>' class='btn btn-danger btn-sm'>Eliminar</a></td></tr>
<?php endwhile; ?></tbody></table>