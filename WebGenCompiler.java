import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;
import java.io.*;
import java.util.*;

public class WebGenCompiler {

    // Estructura para almacenar el CRUD
    static class Field {
        String name;
        String type; // Texto, Entero, Decimal, Fecha, Booleano
        List<String> constraints = new ArrayList<>();

        public Field(String name, String type) {
            this.name = name;
            this.type = type;
        }
    }

    static class Relation {
        String fieldName;
        String refTable;
        String refField;

        public Relation(String fieldName, String refTable, String refField) {
            this.fieldName = fieldName;
            this.refTable = refTable;
            this.refField = refField;
        }
    }

    static class CrudMetadata {
        String dbName;
        String tableName;
        List<Field> fields = new ArrayList<>();
        List<Relation> relations = new ArrayList<>();
    }

    public static void main(String[] args) {
        try {
            String inputFile = args[0];
            String outputDir = args[1];

            CharStream input = CharStreams.fromFileName(inputFile);
            WebGenLexer lexer = new WebGenLexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            WebGenParser parser = new WebGenParser(tokens);
            ParseTree tree = parser.program();

            WebGenCustomVisitor visitor = new WebGenCustomVisitor();
            visitor.visit(tree);

            // Generar archivos finales
            generateFiles(visitor, outputDir);
            System.out.println("Compilacion exitosa. Archivos generados en: " + outputDir);

        } catch (Exception e) {
            System.err.println("Error de compilacion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Visitor para recorrer el arbol y extraer datos
    static class WebGenCustomVisitor extends WebGenBaseVisitor<Void> {
        StringBuilder htmlContent = new StringBuilder();
        List<CrudMetadata> tables = new ArrayList<>();

        @Override
        public Void visitTitulo(WebGenParser.TituloContext ctx) {
            String text = ctx.CONTENT().getText().replace("\"", "");
            htmlContent.append("<h1 class='my-4 display-4 text-primary'>").append(text).append("</h1>\n");
            return null;
        }

        @Override
        public Void visitParrafo(WebGenParser.ParrafoContext ctx) {
            String text = ctx.CONTENT().getText().replace("\"", "");
            htmlContent.append("<p class='lead'>").append(text).append("</p>\n");
            return null;
        }

        @Override
        public Void visitLinea(WebGenParser.LineaContext ctx) {
            htmlContent.append("<hr class='my-4'>\n");
            return null;
        }

        @Override
        public Void visitImagen(WebGenParser.ImagenContext ctx) {
            String url = ctx.url.getText().replace("\"", "");
            htmlContent.append("<img src='").append(url)
                    .append("' class='img-fluid rounded shadow mb-3' alt='imagen generada'>\n");
            return null;
        }

        @Override
        public Void visitBloqueCrud(WebGenParser.BloqueCrudContext ctx) {
            CrudMetadata crudData = new CrudMetadata();
            crudData.dbName = ctx.dbDecl().ID().getText();
            crudData.tableName = ctx.tableDecl().ID().getText();

            for (WebGenParser.FieldDeclContext fieldCtx : ctx.fieldDecl()) {
                String name = fieldCtx.ID().getText();
                String type = fieldCtx.type().getText();
                Field field = new Field(name, type);

                for (WebGenParser.ConstraintContext constraintCtx : fieldCtx.constraint()) {
                    field.constraints.add(constraintCtx.getText());
                }
                crudData.fields.add(field);
            }

            for (WebGenParser.RelationDeclContext relCtx : ctx.relationDecl()) {
                String fieldName = relCtx.ID(0).getText();
                String refTable = relCtx.ID(1).getText();
                String refField = relCtx.ID(2).getText();
                crudData.relations.add(new Relation(fieldName, refTable, refField));
            }

            tables.add(crudData);

            // Insertar el componente visual de la tabla en el index
            htmlContent.append(
                    "<div class='card mb-5'><div class='card-header'>Gestión de " + crudData.tableName + "</div>");
            htmlContent.append("<div class='card-body'>");
            htmlContent.append(
                    "<a href='crear_" + crudData.tableName + ".php' class='btn btn-success mb-3'>Nuevo Registro</a>");
            htmlContent.append("<?php include 'tabla_dinamica_" + crudData.tableName + ".php'; ?>");
            htmlContent.append("</div></div>");

            return null;
        }
    }

    // GENERADOR DE CODIGO PHP
    private static void generateFiles(WebGenCustomVisitor v, String path) throws IOException {
        File dir = new File(path);
        if (!dir.exists())
            dir.mkdirs();

        if (v.tables.isEmpty())
            return;

        // 1. database.sql 
        StringBuilder sql = new StringBuilder();
        String dbName = v.tables.get(0).dbName;
        sql.append("CREATE DATABASE IF NOT EXISTS ").append(dbName).append(";\n");
        sql.append("USE ").append(dbName).append(";\n");

        for (CrudMetadata table : v.tables) {
            sql.append("CREATE TABLE IF NOT EXISTS ").append(table.tableName).append(" (\n");
            sql.append("  id INT AUTO_INCREMENT PRIMARY KEY,\n");

            for (Field field : table.fields) {
                sql.append("  ").append(field.name).append(" ");
                switch (field.type) {
                    case "Texto":
                        sql.append("VARCHAR(255)");
                        break;
                    case "Entero":
                        sql.append("INT");
                        break;
                    case "Decimal":
                        sql.append("DECIMAL(10,2)");
                        break;
                    case "Fecha":
                        sql.append("DATE");
                        break;
                    case "Booleano":
                        sql.append("BOOLEAN");
                        break;
                    default:
                        sql.append("VARCHAR(255)");
                }

                if (field.constraints.contains("Requerido")) {
                    sql.append(" NOT NULL");
                }
                if (field.constraints.contains("Unico")) {
                    sql.append(" UNIQUE");
                }
                sql.append(",\n");
            }

            for (Relation rel : table.relations) {
                sql.append("  ").append(rel.fieldName).append(" INT,\n");
                sql.append("  FOREIGN KEY (").append(rel.fieldName).append(") REFERENCES ")
                        .append(rel.refTable).append("(").append(rel.refField).append("),\n");
            }

            sql.setLength(sql.length() - 2); 
            sql.append("\n);\n");
        }
        writeFile(path + "/database.sql", sql.toString());
        String phpConn = "<?php\n" +
                "$host = 'localhost';\n" +
                "$dbname = '" + dbName + "';\n" +
                "$username = 'root';\n" +
                "$password = '';\n" +
                "\n" +
                "try {\n" +
                "    $pdo = new PDO(\"mysql:host=$host;dbname=$dbname;charset=utf8\", $username, $password);\n" +
                "    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);\n" +
                "} catch (PDOException $e) {\n" +
                "    die(\"Error de conexión: \" . $e->getMessage());\n" +
                "}\n" +
                "?>";
        writeFile(path + "/conexion.php", phpConn);

        // 3. index.php 
        String header = "<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'><title>WebGen App</title>" +
                "<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css' rel='stylesheet'></head><body class='bg-light'><div class='container py-5'>";
        String footer = "</div><script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script></body></html>";

        writeFile(path + "/index.php", header + v.htmlContent.toString() + footer);

        // Genera tablas
        for (CrudMetadata table : v.tables) {
            String tName = table.tableName;

            // 4. tabla_dinamica_{table}.php
            StringBuilder tablePhp = new StringBuilder();
            tablePhp.append("<?php include 'conexion.php';\n");
            tablePhp.append("$stmt = $pdo->query('SELECT * FROM ").append(tName).append("');\n");
            tablePhp.append("?>\n");
            tablePhp.append("<table class='table table-striped table-hover'><thead><tr>");
            for (Field f : table.fields)
                tablePhp.append("<th>").append(f.name).append("</th>");
            tablePhp.append("<th>Acciones</th></tr></thead><tbody>\n");
            tablePhp.append("<?php while($row = $stmt->fetch(PDO::FETCH_ASSOC)): ?>\n");
            tablePhp.append("<tr>\n");
            for (Field f : table.fields) {
                tablePhp.append("<td>");
                if (f.type.equals("Booleano")) {
                    tablePhp.append("<?= $row['").append(f.name).append("'] ? 'Si' : 'No' ?>");
                } else {
                    tablePhp.append("<?= htmlspecialchars($row['").append(f.name).append("']) ?>");
                }
                tablePhp.append("</td>\n");
            }
            tablePhp.append("<td><a href='eliminar_" + tName
                    + ".php?id=<?= $row['id'] ?>' class='btn btn-danger btn-sm'>Eliminar</a></td>");
            tablePhp.append("</tr>\n<?php endwhile; ?></tbody></table>");
            writeFile(path + "/tabla_dinamica_" + tName + ".php", tablePhp.toString());

            // 5. crear_{table}.php
            StringBuilder form = new StringBuilder(header);
            form.append("<h2>Nuevo Registro en " + tName + "</h2><form action='guardar_" + tName
                    + ".php' method='POST' class='card p-4 shadow-sm'>");

            // Pre-fetch data for FKs
            for (Relation rel : table.relations) {
                form.append("<?php\n");
                form.append("$stmt_" + rel.refTable + " = $pdo->query('SELECT * FROM " + rel.refTable + "');\n");
                form.append("$" + rel.refTable + "_data = $stmt_" + rel.refTable + "->fetchAll(PDO::FETCH_ASSOC);\n");
                form.append("?>\n");
            }

            for (Field f : table.fields) {
                form.append("<div class='mb-3'><label class='form-label'>").append(f.name).append("</label>");

                // Standard Input
                String inputType = "text";
                if (f.type.equals("Entero") || f.type.equals("Decimal"))
                    inputType = "number";
                else if (f.type.equals("Fecha"))
                    inputType = "date";

                String required = f.constraints.contains("Requerido") ? " required" : "";

                form.append("<input type='").append(inputType).append("' name='").append(f.name)
                        .append("' class='form-control'").append(required);
                if (f.type.equals("Decimal"))
                    form.append(" step='0.01'");

                form.append("></div>"); // Close the div for the field
            }

            // Generate fields for Relations (Foreign Keys)
            for (Relation rel : table.relations) {
                form.append("<div class='mb-3'><label class='form-label'>").append(rel.fieldName).append("</label>");
                form.append("<select name='").append(rel.fieldName).append("' class='form-select' required>\n");
                form.append("<option value=''>Seleccione...</option>\n");
                form.append("<?php foreach($").append(rel.refTable).append("_data as $item): ?>\n");
                // Heuristic: Try to find a 'Nombre' field, otherwise use ID
                form.append(
                        "<option value='<?= $item['id'] ?>'><?= isset($item['Nombre']) ? $item['Nombre'] : $item['id'] ?></option>\n");
                form.append("<?php endforeach; ?>\n");
                form.append("</select></div>");
            }

            form.append(
                    "<button type='submit' class='btn btn-primary'>Guardar</button> <a href='index.php' class='btn btn-secondary'>Cancelar</a>");
            form.append("</form>").append(footer);

            // Need to include connection for the queries above to work
            String fullForm = "<?php include 'conexion.php'; ?>\n" + form.toString();
            writeFile(path + "/crear_" + tName + ".php", fullForm);

            // 6. guardar_{table}.php
            StringBuilder save = new StringBuilder("<?php\ninclude 'conexion.php';\n try {\n");
            save.append("  $sql = \"INSERT INTO ").append(tName).append(" (");
            // Columnas
            for (int i = 0; i < table.fields.size(); i++) {
                save.append(table.fields.get(i).name);
                if (i < table.fields.size() - 1)
                    save.append(", ");
            }
            // Add FK columns
            for (Relation rel : table.relations) {
                save.append(", ").append(rel.fieldName);
            }

            save.append(") VALUES (");
            // Placeholders ?
            for (int i = 0; i < table.fields.size(); i++) {
                save.append("?");
                if (i < table.fields.size() - 1)
                    save.append(", ");
            }
            // Add FK placeholders
            for (Relation rel : table.relations) {
                save.append(", ?");
            }
            save.append(")\";\n");

            save.append("  $stmt = $pdo->prepare($sql);\n");
            save.append("  $stmt->execute([");
            for (int i = 0; i < table.fields.size(); i++) {
                save.append("$_POST['").append(table.fields.get(i).name).append("']");
                if (i < table.fields.size() - 1)
                    save.append(", ");
            }
            // Add FK values
            for (Relation rel : table.relations) {
                save.append(", $_POST['").append(rel.fieldName).append("']");
            }
            save.append("]);\n");
            save.append("  header('Location: index.php');\n");
            save.append("} catch (Exception $e) { echo 'Error: ' . $e->getMessage(); }\n?>");
            writeFile(path + "/guardar_" + tName + ".php", save.toString());

            // 7. eliminar_{table}.php
            String del = "<?php include 'conexion.php';\n" +
                    "if(isset($_GET['id'])) {\n" +
                    "  $stmt = $pdo->prepare(\"DELETE FROM " + tName + " WHERE id = ?\");\n" +
                    "  $stmt->execute([$_GET['id']]);\n" +
                    "}\n" +
                    "header('Location: index.php');\n?>";
            writeFile(path + "/eliminar_" + tName + ".php", del);
        }
    }

    private static void writeFile(String filepath, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath))) {
            writer.write(content);
        }
    }
}