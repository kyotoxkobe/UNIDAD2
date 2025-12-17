import sys
import os
from antlr4 import *
from WebGenLexer import WebGenLexer
from WebGenParser import WebGenParser
from WebGenVisitor import WebGenVisitor

# Estructuras de datos
class Field:
    def __init__(self, name, type_):
        self.name = name
        self.type = type_
        self.constraints = []

class Relation:
    def __init__(self, field_name, ref_table, ref_field):
        self.field_name = field_name
        self.ref_table = ref_table
        self.ref_field = ref_field

class CrudMetadata:
    def __init__(self):
        self.db_name = ""
        self.table_name = ""
        self.fields = []
        self.relations = []

class WebGenCustomVisitor(WebGenVisitor):
    def __init__(self):
        self.html_content = []
        self.tables = []

    def visitTitulo(self, ctx):
        text = ctx.CONTENT().getText().replace('"', '')
        self.html_content.append(f"<h1 class='my-4 display-4 text-primary'>{text}</h1>\n")
        return self.visitChildren(ctx)

    def visitParrafo(self, ctx):
        text = ctx.CONTENT().getText().replace('"', '')
        self.html_content.append(f"<p class='lead'>{text}</p>\n")
        return self.visitChildren(ctx)

    def visitLinea(self, ctx):
        self.html_content.append("<hr class='my-4'>\n")
        return self.visitChildren(ctx)

    def visitImagen(self, ctx):
        url = ctx.url.getText().replace('"', '')
        self.html_content.append(f"<img src='{url}' class='img-fluid rounded shadow mb-3' alt='imagen generada'>\n")
        return self.visitChildren(ctx)

    def visitBloqueCrud(self, ctx):
        crud_data = CrudMetadata()
        crud_data.db_name = ctx.dbDecl().ID().getText()
        crud_data.table_name = ctx.tableDecl().ID().getText()

        for field_ctx in ctx.fieldDecl():
            name = field_ctx.ID().getText()
            type_ = field_ctx.type_().getText()
            field = Field(name, type_)
            for constraint_ctx in field_ctx.constraint():
                field.constraints.append(constraint_ctx.getText())
            crud_data.fields.append(field)

        for rel_ctx in ctx.relationDecl():
            field_name = rel_ctx.ID(0).getText()
            ref_table = rel_ctx.ID(1).getText()
            ref_field = rel_ctx.ID(2).getText()
            crud_data.relations.append(Relation(field_name, ref_table, ref_field))

        self.tables.append(crud_data)

        # Insertar componente visual en el index
        self.html_content.append(f"<div class='card mb-5'><div class='card-header'>Gestión de {crud_data.table_name}</div>")
        self.html_content.append("<div class='card-body'>")
        self.html_content.append(f"<a href='crear_{crud_data.table_name}.php' class='btn btn-success mb-3'>Nuevo Registro</a>")
        self.html_content.append(f"<?php include 'tabla_dinamica_{crud_data.table_name}.php'; ?>")
        self.html_content.append("</div></div>")

        return self.visitChildren(ctx)

def write_file(path, content):
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

def generate_files(visitor, path):
    if not os.path.exists(path):
        os.makedirs(path)

    if not visitor.tables:
        return

    # 1. database.sql
    db_name = visitor.tables[0].db_name
    sql = [f"CREATE DATABASE IF NOT EXISTS {db_name};\nUSE {db_name};\n"]

    for table in visitor.tables:
        sql.append(f"CREATE TABLE IF NOT EXISTS {table.table_name} (\n")
        sql.append("  id INT AUTO_INCREMENT PRIMARY KEY,\n")
        
        for field in table.fields:
            sql.append(f"  {field.name} ")
            if field.type == "Texto": sql.append("VARCHAR(255)")
            elif field.type == "Entero": sql.append("INT")
            elif field.type == "Decimal": sql.append("DECIMAL(10,2)")
            elif field.type == "Fecha": sql.append("DATE")
            elif field.type == "Booleano": sql.append("BOOLEAN")
            else: sql.append("VARCHAR(255)")

            if "Requerido" in field.constraints: sql.append(" NOT NULL")
            if "Unico" in field.constraints: sql.append(" UNIQUE")
            sql.append(",\n")

        for rel in table.relations:
            sql.append(f"  {rel.field_name} INT,\n")
            sql.append(f"  FOREIGN KEY ({rel.field_name}) REFERENCES {rel.ref_table}({rel.ref_field}),\n")

        # Quitar ultima coma
        if sql[-1].endswith(",\n"):
            sql[-1] = sql[-1][:-2] + "\n"
        
        sql.append(");\n")

    write_file(os.path.join(path, "database.sql"), "".join(sql))

    # 2. conexion.php
    php_conn = f"""<?php
$host = 'localhost';
$dbname = '{db_name}';
$username = 'root';
$password = '';

try {{
    $pdo = new PDO("mysql:host=$host;dbname=$dbname;charset=utf8", $username, $password);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
}} catch (PDOException $e) {{
    die("Error de conexión: " . $e->getMessage());
}}
?>"""
    write_file(os.path.join(path, "conexion.php"), php_conn)

    # 3. index.php
    header = "<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'><title>WebGen App</title><link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css' rel='stylesheet'></head><body class='bg-light'><div class='container py-5'>"
    footer = "</div><script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script></body></html>"
    
    write_file(os.path.join(path, "index.php"), header + "".join(visitor.html_content) + footer)

    # Generar archivos por tabla
    for table in visitor.tables:
        t_name = table.table_name

        # 4. tabla_dinamica_{table}.php
        table_php = []
        table_php.append("<?php include 'conexion.php';\n")
        table_php.append(f"$stmt = $pdo->query('SELECT * FROM {t_name}');\n")
        table_php.append("?>\n")
        table_php.append("<table class='table table-striped table-hover'><thead><tr>")
        for f in table.fields:
            table_php.append(f"<th>{f.name}</th>")
        table_php.append("<th>Acciones</th></tr></thead><tbody>\n")
        table_php.append("<?php while($row = $stmt->fetch(PDO::FETCH_ASSOC)): ?>\n")
        table_php.append("<tr>\n")
        for f in table.fields:
            table_php.append("<td>")
            if f.type == "Booleano":
                table_php.append(f"<?= $row['{f.name}'] ? 'Si' : 'No' ?>")
            else:
                table_php.append(f"<?= htmlspecialchars($row['{f.name}']) ?>")
            table_php.append("</td>\n")
        
        # Botones Editar y Eliminar
        table_php.append("<td>")
        table_php.append(f"<a href='editar_{t_name}.php?id=<?= $row['id'] ?>' class='btn btn-warning btn-sm me-2'>Editar</a>")
        table_php.append(f"<a href='eliminar_{t_name}.php?id=<?= $row['id'] ?>' class='btn btn-danger btn-sm'>Eliminar</a>")
        table_php.append("</td>")
        
        table_php.append("</tr>\n<?php endwhile; ?></tbody></table>")
        write_file(os.path.join(path, f"tabla_dinamica_{t_name}.php"), "".join(table_php))

        # 5. crear_{table}.php
        form = [header]
        form.append(f"<h2>Nuevo Registro en {t_name}</h2><form action='guardar_{t_name}.php' method='POST' class='card p-4 shadow-sm'>")
        
        for rel in table.relations:
            form.append("<?php\n")
            form.append(f"$stmt_{rel.ref_table} = $pdo->query('SELECT * FROM {rel.ref_table}');\n")
            form.append(f"${rel.ref_table}_data = $stmt_{rel.ref_table}->fetchAll(PDO::FETCH_ASSOC);\n")
            form.append("?>\n")

        for f in table.fields:
            form.append(f"<div class='mb-3'><label class='form-label'>{f.name}</label>")
            input_type = "text"
            if f.type in ["Entero", "Decimal"]: input_type = "number"
            elif f.type == "Fecha": input_type = "date"
            
            required = " required" if "Requerido" in f.constraints else ""
            step = " step='0.01'" if f.type == "Decimal" else ""
            
            form.append(f"<input type='{input_type}' name='{f.name}' class='form-control'{required}{step}></div>")

        for rel in table.relations:
            form.append(f"<div class='mb-3'><label class='form-label'>{rel.field_name}</label>")
            form.append(f"<select name='{rel.field_name}' class='form-select' required>\n")
            form.append("<option value=''>Seleccione...</option>\n")
            form.append(f"<?php foreach(${rel.ref_table}_data as $item): ?>\n")
            form.append(f"<option value='<?= $item['id'] ?>'><?= isset($item['Nombre']) ? $item['Nombre'] : $item['id'] ?></option>\n")
            form.append("<?php endforeach; ?>\n")
            form.append("</select></div>")

        form.append("<button type='submit' class='btn btn-primary'>Guardar</button> <a href='index.php' class='btn btn-secondary'>Cancelar</a>")
        form.append(f"</form>{footer}")
        
        full_form = "<?php include 'conexion.php'; ?>\n" + "".join(form)
        write_file(os.path.join(path, f"crear_{t_name}.php"), full_form)

        # 5.5 editar_{table}.php
        edit_form = [header]
        edit_form.append("<?php include 'conexion.php';\n")
        edit_form.append("$id = $_GET['id'];\n")
        edit_form.append(f"$stmt = $pdo->prepare('SELECT * FROM {t_name} WHERE id = ?');\n")
        edit_form.append("$stmt->execute([$id]);\n")
        edit_form.append("$registro = $stmt->fetch(PDO::FETCH_ASSOC);\n")
        edit_form.append("?>\n")

        edit_form.append(f"<h2>Editar Registro en {t_name}</h2><form action='actualizar_{t_name}.php' method='POST' class='card p-4 shadow-sm'>")
        edit_form.append("<input type='hidden' name='id' value='<?= $registro['id'] ?>'>")

        # Cargar datos para FKs
        for rel in table.relations:
            edit_form.append("<?php\n")
            edit_form.append(f"$stmt_{rel.ref_table} = $pdo->query('SELECT * FROM {rel.ref_table}');\n")
            edit_form.append(f"${rel.ref_table}_data = $stmt_{rel.ref_table}->fetchAll(PDO::FETCH_ASSOC);\n")
            edit_form.append("?>\n")

        for f in table.fields:
            edit_form.append(f"<div class='mb-3'><label class='form-label'>{f.name}</label>")
            input_type = "text"
            if f.type in ["Entero", "Decimal"]: input_type = "number"
            elif f.type == "Fecha": input_type = "date"
            
            required = " required" if "Requerido" in f.constraints else ""
            step = " step='0.01'" if f.type == "Decimal" else ""
            
            edit_form.append(f"<input type='{input_type}' name='{f.name}' class='form-control'{required}{step} value='<?= $registro['{f.name}'] ?>'></div>")

        for rel in table.relations:
            edit_form.append(f"<div class='mb-3'><label class='form-label'>{rel.field_name}</label>")
            edit_form.append(f"<select name='{rel.field_name}' class='form-select' required>\n")
            edit_form.append("<option value=''>Seleccione...</option>\n")
            edit_form.append(f"<?php foreach(${rel.ref_table}_data as $item): ?>\n")
            # Logica para 'selected'
            edit_form.append(f"<option value='<?= $item['id'] ?>' <?= ($item['id'] == $registro['{rel.field_name}']) ? 'selected' : '' ?>>")
            edit_form.append(f"<?= isset($item['Nombre']) ? $item['Nombre'] : $item['id'] ?></option>\n")
            edit_form.append("<?php endforeach; ?>\n")
            edit_form.append("</select></div>")

        edit_form.append("<button type='submit' class='btn btn-warning'>Actualizar</button> <a href='index.php' class='btn btn-secondary'>Cancelar</a>")
        edit_form.append(f"</form>{footer}")
        write_file(os.path.join(path, f"editar_{t_name}.php"), "".join(edit_form))

        # 6. guardar_{table}.php
        save = ["<?php\ninclude 'conexion.php';\n try {\n"]
        save.append(f"  $sql = \"INSERT INTO {t_name} (")
        
        field_names = [f.name for f in table.fields] + [r.field_name for r in table.relations]
        save.append(", ".join(field_names))
        save.append(") VALUES (")
        save.append(", ".join(["?"] * len(field_names)))
        save.append(")\";\n")

        save.append("  $stmt = $pdo->prepare($sql);\n")
        save.append("  $stmt->execute([")
        
        post_values = [f"$_POST['{f.name}']" for f in table.fields] + [f"$_POST['{r.field_name}']" for r in table.relations]
        save.append(", ".join(post_values))
        
        save.append("]);\n")
        save.append("  header('Location: index.php');\n")
        save.append("} catch (Exception $e) { echo 'Error: ' . $e->getMessage(); }\n?>")
        write_file(os.path.join(path, f"guardar_{t_name}.php"), "".join(save))

        # 6.5 actualizar_{table}.php
        update = ["<?php\ninclude 'conexion.php';\n try {\n"]
        update.append(f"  $sql = \"UPDATE {t_name} SET ")
        
        set_clauses = [f"{f.name} = ?" for f in table.fields] + [f"{r.field_name} = ?" for r in table.relations]
        update.append(", ".join(set_clauses))
        update.append(" WHERE id = ?\";\n")

        update.append("  $stmt = $pdo->prepare($sql);\n")
        update.append("  $stmt->execute([")
        
        # Valores para el SET + el ID del WHERE
        update.append(", ".join(post_values))
        update.append(", $_POST['id']")
        
        update.append("]);\n")
        update.append("  header('Location: index.php');\n")
        update.append("} catch (Exception $e) { echo 'Error: ' . $e->getMessage(); }\n?>")
        write_file(os.path.join(path, f"actualizar_{t_name}.php"), "".join(update))

        # 7. eliminar_{table}.php
        del_php = f"""<?php include 'conexion.php';
if(isset($_GET['id'])) {{
  $stmt = $pdo->prepare("DELETE FROM {t_name} WHERE id = ?");
  $stmt->execute([$_GET['id']]);
}}
header('Location: index.php');
?>"""
        write_file(os.path.join(path, f"eliminar_{t_name}.php"), del_php)

def main(argv):
    if len(argv) < 3:
        print("Uso: python3 WebGenCompiler.py <archivo_entrada> <directorio_salida>")
        return

    input_file = argv[1]
    output_dir = argv[2]

    input_stream = FileStream(input_file, encoding='utf-8')
    lexer = WebGenLexer(input_stream)
    stream = CommonTokenStream(lexer)
    parser = WebGenParser(stream)
    tree = parser.program()

    visitor = WebGenCustomVisitor()
    visitor.visit(tree)

    generate_files(visitor, output_dir)
    print(f"Compilacion exitosa. Archivos generados en: {output_dir}")

if __name__ == '__main__':
    main(sys.argv)
