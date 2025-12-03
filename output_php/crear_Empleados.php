<?php include 'conexion.php'; ?>
<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'><title>WebGen App</title><link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css' rel='stylesheet'></head><body class='bg-light'><div class='container py-5'><h2>Nuevo Registro en Empleados</h2><form action='guardar_Empleados.php' method='POST' class='card p-4 shadow-sm'><?php
$stmt_Departamentos = $pdo->query('SELECT * FROM Departamentos');
$Departamentos_data = $stmt_Departamentos->fetchAll(PDO::FETCH_ASSOC);
?>
<div class='mb-3'><label class='form-label'>Nombre</label><input type='text' name='Nombre' class='form-control' required></div><div class='mb-3'><label class='form-label'>FechaIngreso</label><input type='date' name='FechaIngreso' class='form-control'></div><div class='mb-3'><label class='form-label'>Direccion</label><input type='text' name='Direccion' class='form-control' required></div><div class='mb-3'><label class='form-label'>CP</label><input type='text' name='CP' class='form-control' required></div><div class='mb-3'><label class='form-label'>Salario</label><input type='number' name='Salario' class='form-control' step='0.01'></div><div class='mb-3'><label class='form-label'>EsActivo</label><input type='text' name='EsActivo' class='form-control'></div><div class='mb-3'><label class='form-label'>DepartamentoID</label><select name='DepartamentoID' class='form-select' required>
<option value=''>Seleccione...</option>
<?php foreach($Departamentos_data as $item): ?>
<option value='<?= $item['id'] ?>'><?= isset($item['Nombre']) ? $item['Nombre'] : $item['id'] ?></option>
<?php endforeach; ?>
</select></div><button type='submit' class='btn btn-primary'>Guardar</button> <a href='index.php' class='btn btn-secondary'>Cancelar</a></form></div><script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script></body></html>