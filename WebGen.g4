grammar WebGen;

@header {
import org.antlr.v4.runtime.*;
import java.io.*;
import java.util.*;
}

@members {
    static class Field {
        String name;
        String type;
        List<String> constraints = new ArrayList<>();

        Field(String name, String type) {
            this.name = name;
            this.type = type;
        }
    }

    static class Relation {
        String fieldName;
        String refTable;
        String refField;

        Relation(String fieldName, String refTable, String refField) {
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

    static final String PV = "$"; // helper para escribir sigilo PHP sin que ANTLR lo interprete
    String outputDir = "./output_php";
    StringBuilder htmlContent = new StringBuilder();
    List<CrudMetadata> tables = new ArrayList<>();
    CrudMetadata currentCrud = null;

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Uso: java WebGenParser <archivo.wg> <directorio_salida>");
            return;
        }

        CharStream input = CharStreams.fromFileName(args[0]);
        WebGenLexer lexer = new WebGenLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        WebGenParser parser = new WebGenParser(tokens);
        parser.outputDir = args[1];
        parser.program();
        System.out.println("Compilacion exitosa. Archivos generados en: " + args[1]);
    }

    private String textWithoutQuotes(String raw) {
        return raw == null ? "" : raw.replace("\"", "");
    }

    private void writeFile(String filepath, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath))) {
            writer.write(content);
        }
    }

    private void generateFiles() throws IOException {
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        if (tables.isEmpty()) {
            return;
        }

        StringBuilder sql = new StringBuilder();
        String dbName = tables.get(0).dbName;
        sql.append("CREATE DATABASE IF NOT EXISTS ").append(dbName).append(";\n");
        sql.append("USE ").append(dbName).append(";\n");

        for (CrudMetadata table : tables) {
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
        writeFile(outputDir + "/database.sql", sql.toString());

        String phpConn = "<?php\n" +
            PV + "host = 'localhost';\n" +
            PV + "dbname = '" + dbName + "';\n" +
            PV + "username = 'root';\n" +
            PV + "password = '';\n" +
            "\n" +
            "try {\n" +
            "    " + PV + "pdo = new PDO(\"mysql:host=" + PV + "host;dbname=" + PV + "dbname;charset=utf8\", " + PV + "username, " + PV + "password);\n" +
            "    " + PV + "pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);\n" +
            "} catch (PDOException " + PV + "e) {\n" +
            "    die(\"Error de conexion: \" . " + PV + "e->getMessage());\n" +
            "}\n" +
            "?>";
        writeFile(outputDir + "/conexion.php", phpConn);

        String header = "<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'><title>WebGen App</title>" +
                "<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css' rel='stylesheet'></head><body class='bg-light'><div class='container py-5'>";
        String footer = "</div><script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script></body></html>";

        writeFile(outputDir + "/index.php", header + htmlContent.toString() + footer);

        for (CrudMetadata table : tables) {
            String tName = table.tableName;

            StringBuilder tablePhp = new StringBuilder();
            tablePhp.append("<?php include 'conexion.php';\n");
            tablePhp.append(PV).append("stmt = ").append(PV).append("pdo->query('SELECT * FROM ").append(tName).append("');\n");
            tablePhp.append("?>\n");
            tablePhp.append("<table class='table table-striped table-hover'><thead><tr>");
            for (Field f : table.fields) {
                tablePhp.append("<th>").append(f.name).append("</th>");
            }
            tablePhp.append("<th>Acciones</th></tr></thead><tbody>\n");
                tablePhp.append("<?php while(" + PV + "row = " + PV + "stmt->fetch(PDO::FETCH_ASSOC)): ?>\n");
            tablePhp.append("<tr>\n");
            for (Field f : table.fields) {
                tablePhp.append("<td>");
                if (f.type.equals("Booleano")) {
                    tablePhp.append("<?= " + PV + "row['").append(f.name).append("'] ? 'Si' : 'No' ?>");
                } else {
                    tablePhp.append("<?= htmlspecialchars(" + PV + "row['").append(f.name).append("']) ?>");
                }
                tablePhp.append("</td>\n");
            }
            tablePhp.append("<td>");
                tablePhp.append("<a href='editar_" + tName
                    + ".php?id=<?= " + PV + "row['id'] ?>' class='btn btn-warning btn-sm me-2'>Editar</a>");
                tablePhp.append("<a href='eliminar_" + tName
                    + ".php?id=<?= " + PV + "row['id'] ?>' class='btn btn-danger btn-sm'>Eliminar</a>");
            tablePhp.append("</td>");
            tablePhp.append("</tr>\n<?php endwhile; ?></tbody></table>");
            writeFile(outputDir + "/tabla_dinamica_" + tName + ".php", tablePhp.toString());

            StringBuilder form = new StringBuilder(header);
            form.append("<h2>Nuevo Registro en " + tName + "</h2><form action='guardar_" + tName
                    + ".php' method='POST' class='card p-4 shadow-sm'>");

            for (Relation rel : table.relations) {
                form.append("<?php\n");
                form.append(PV + "stmt_" + rel.refTable + " = " + PV + "pdo->query('SELECT * FROM " + rel.refTable + "');\n");
                form.append(PV + rel.refTable + "_data = " + PV + "stmt_" + rel.refTable + "->fetchAll(PDO::FETCH_ASSOC);\n");
                form.append("?>\n");
            }

            for (Field f : table.fields) {
                form.append("<div class='mb-3'><label class='form-label'>").append(f.name).append("</label>");

                String inputType = "text";
                if (f.type.equals("Entero") || f.type.equals("Decimal")) {
                    inputType = "number";
                } else if (f.type.equals("Fecha")) {
                    inputType = "date";
                }

                String required = f.constraints.contains("Requerido") ? " required" : "";

                form.append("<input type='").append(inputType).append("' name='").append(f.name)
                        .append("' class='form-control'").append(required);
                if (f.type.equals("Decimal")) {
                    form.append(" step='0.01'");
                }

                form.append("></div>");
            }

            for (Relation rel : table.relations) {
                form.append("<div class='mb-3'><label class='form-label'>").append(rel.fieldName).append("</label>");
                form.append("<select name='").append(rel.fieldName).append("' class='form-select' required>\n");
                form.append("<option value=''>Seleccione...</option>\n");
                form.append("<?php foreach(").append(PV).append(rel.refTable).append("_data as ").append(PV).append("item): ?>\n");
                form.append(
                    "<option value='<?= " + PV + "item['id'] ?>'><?= isset(" + PV + "item['Nombre']) ? " + PV + "item['Nombre'] : " + PV + "item['id'] ?></option>\n");
                form.append("<?php endforeach; ?>\n");
                form.append("</select></div>");
            }

            form.append(
                    "<button type='submit' class='btn btn-primary'>Guardar</button> <a href='index.php' class='btn btn-secondary'>Cancelar</a>");
            form.append("</form>").append(footer);

            String fullForm = "<?php include 'conexion.php'; ?>\n" + form.toString();
            writeFile(outputDir + "/crear_" + tName + ".php", fullForm);

            StringBuilder editForm = new StringBuilder(header);
            editForm.append("<?php include 'conexion.php';\n");
            editForm.append(PV + "id = " + PV + "_GET['id'];\n");
            editForm.append(PV + "stmt = " + PV + "pdo->prepare('SELECT * FROM " + tName + " WHERE id = ?');\n");
            editForm.append(PV + "stmt->execute([" + PV + "id]);\n");
            editForm.append(PV + "registro = " + PV + "stmt->fetch(PDO::FETCH_ASSOC);\n");
            editForm.append("?>\n");

                    editForm.append("<h2>Editar Registro en " + tName + "</h2><form action='actualizar_" + tName
                        + ".php' method='POST' class='card p-4 shadow-sm'>");
                    editForm.append("<input type='hidden' name='id' value='<?= " + PV + "registro['id'] ?>'>");

            for (Relation rel : table.relations) {
                editForm.append("<?php\n");
                editForm.append(PV + "stmt_" + rel.refTable + " = " + PV + "pdo->query('SELECT * FROM " + rel.refTable + "');\n");
                editForm.append(PV + rel.refTable + "_data = " + PV + "stmt_" + rel.refTable + "->fetchAll(PDO::FETCH_ASSOC);\n");
                editForm.append("?>\n");
            }

            for (Field f : table.fields) {
                editForm.append("<div class='mb-3'><label class='form-label'>").append(f.name).append("</label>");

                String inputType = "text";
                if (f.type.equals("Entero") || f.type.equals("Decimal")) {
                    inputType = "number";
                } else if (f.type.equals("Fecha")) {
                    inputType = "date";
                }

                String required = f.constraints.contains("Requerido") ? " required" : "";

                editForm.append("<input type='").append(inputType).append("' name='").append(f.name)
                        .append("' class='form-control'").append(required);
                if (f.type.equals("Decimal")) {
                    editForm.append(" step='0.01'");
                }
                editForm.append(" value='<?= " + PV + "registro['").append(f.name).append("'] ?>'");

                editForm.append("></div>");
            }

            for (Relation rel : table.relations) {
                editForm.append("<div class='mb-3'><label class='form-label'>").append(rel.fieldName)
                        .append("</label>");
                editForm.append("<select name='").append(rel.fieldName).append("' class='form-select' required>\n");
                editForm.append("<option value=''>Seleccione...</option>\n");
                editForm.append("<?php foreach(").append(PV).append(rel.refTable).append("_data as ").append(PV).append("item): ?>\n");
                editForm.append("<option value='<?= " + PV + "item['id'] ?>' <?= (" + PV + "item['id'] == " + PV + "registro['")
                    .append(rel.fieldName).append("']) ? 'selected' : '' ?>");
                editForm.append("<?= isset(" + PV + "item['Nombre']) ? " + PV + "item['Nombre'] : " + PV + "item['id'] ?></option>\n");

                editForm.append("<?php endforeach; ?>\n");
                editForm.append("</select></div>");
            }

            editForm.append(
                    "<button type='submit' class='btn btn-warning'>Actualizar</button> <a href='index.php' class='btn btn-secondary'>Cancelar</a>");
            editForm.append("</form>").append(footer);
            writeFile(outputDir + "/editar_" + tName + ".php", editForm.toString());

            StringBuilder save = new StringBuilder("<?php\ninclude 'conexion.php';\n try {\n");
            save.append("  " + PV + "sql = \"INSERT INTO ").append(tName).append(" (");
            for (int i = 0; i < table.fields.size(); i++) {
                save.append(table.fields.get(i).name);
                if (i < table.fields.size() - 1) {
                    save.append(", ");
                }
            }
            for (Relation rel : table.relations) {
                save.append(", ").append(rel.fieldName);
            }

            save.append(") VALUES (");
            for (int i = 0; i < table.fields.size(); i++) {
                save.append("?");
                if (i < table.fields.size() - 1) {
                    save.append(", ");
                }
            }
            for (Relation rel : table.relations) {
                save.append(", ?");
            }
            save.append(")\";\n");

            save.append("  " + PV + "stmt = " + PV + "pdo->prepare(" + PV + "sql);\n");
            save.append("  " + PV + "stmt->execute([");
            for (int i = 0; i < table.fields.size(); i++) {
                save.append(PV).append("_POST['").append(table.fields.get(i).name).append("']");
                if (i < table.fields.size() - 1) {
                    save.append(", ");
                }
            }
            for (Relation rel : table.relations) {
                save.append(", ").append(PV).append("_POST['").append(rel.fieldName).append("']");
            }
            save.append("]);\n");
            save.append("  header('Location: index.php');\n");
            save.append("} catch (Exception " + PV + "e) { echo 'Error: ' . " + PV + "e->getMessage(); }\n?>");
            writeFile(outputDir + "/guardar_" + tName + ".php", save.toString());

            StringBuilder update = new StringBuilder("<?php\ninclude 'conexion.php';\n try {\n");
            update.append("  " + PV + "sql = \"UPDATE ").append(tName).append(" SET ");

            for (int i = 0; i < table.fields.size(); i++) {
                update.append(table.fields.get(i).name).append(" = ?");
                if (i < table.fields.size() - 1 || !table.relations.isEmpty()) {
                    update.append(", ");
                }
            }
            for (int i = 0; i < table.relations.size(); i++) {
                update.append(table.relations.get(i).fieldName).append(" = ?");
                if (i < table.relations.size() - 1) {
                    update.append(", ");
                }
            }

            update.append(" WHERE id = ?\";\n");

            update.append("  " + PV + "stmt = " + PV + "pdo->prepare(" + PV + "sql);\n");
            update.append("  " + PV + "stmt->execute([");

            for (Field f : table.fields) {
                update.append(PV).append("_POST['").append(f.name).append("'], ");
            }
            for (Relation rel : table.relations) {
                update.append(PV).append("_POST['").append(rel.fieldName).append("'], ");
            }
            update.append(PV).append("_POST['id']");

            update.append("]);\n");
                    update.append("  header('Location: index.php');\n");
                    update.append("} catch (Exception " + PV + "e) { echo 'Error: ' . " + PV + "e->getMessage(); }\n?>");
            writeFile(outputDir + "/actualizar_" + tName + ".php", update.toString());

            String del = "<?php include 'conexion.php';\n" +
                        "if(isset(" + PV + "_GET['id'])) {\n" +
                        "  " + PV + "stmt = " + PV + "pdo->prepare(\"DELETE FROM " + tName + " WHERE id = ?\");\n" +
                        "  " + PV + "stmt->execute([" + PV + "_GET['id']]);\n" +
                    "}\n" +
                    "header('Location: index.php');\n?>";
            writeFile(outputDir + "/eliminar_" + tName + ".php", del);
        }
    }
}

program
    : 'Inicio' 'pagina' { htmlContent.setLength(0); } element* 'fin' 'pagina' { try { generateFiles(); } catch (IOException e) { System.err.println("Error generando archivos: " + e.getMessage()); } }
    ;

element
    : uiElement
    | crudBlock
    ;

uiElement
    : 'titulo' t=CONTENT
        { htmlContent.append("<h1 class='my-4 display-4 text-primary'>").append(textWithoutQuotes($t.text)).append("</h1>\n"); }
    | 'parrafo' p=CONTENT
        { htmlContent.append("<p class='lead'>").append(textWithoutQuotes($p.text)).append("</p>\n"); }
    | 'linea'
        { htmlContent.append("<hr class='my-4'>\n"); }
    | 'imagen' url=CONTENT
        { htmlContent.append("<img src='").append(textWithoutQuotes($url.text)).append("' class='img-fluid rounded shadow mb-3' alt='imagen generada'>\n"); }
    ;

crudBlock
    : 'crud' 'inicio' { currentCrud = new CrudMetadata(); }
      dbDecl 
      tableDecl 
      fieldDecl+ 
      relationDecl*
      'crud' 'fin'
        {
            tables.add(currentCrud);
            htmlContent.append("<div class='card mb-5'><div class='card-header'>Gestion de " + currentCrud.tableName + "</div>");
            htmlContent.append("<div class='card-body'>");
            htmlContent.append("<a href='crear_" + currentCrud.tableName + ".php' class='btn btn-success mb-3'>Nuevo Registro</a>");
            htmlContent.append("<?php include 'tabla_dinamica_" + currentCrud.tableName + ".php'; ?>");
            htmlContent.append("</div></div>");
            currentCrud = null;
        }
    ;

dbDecl
    : 'bdd' ID { currentCrud.dbName = $ID.text; }
    ;

tableDecl
    : 'tabla' ID { currentCrud.tableName = $ID.text; }
    ;

fieldDecl
    : 'campo' ID t=type cns+=constraint* {
          Field f = new Field($ID.text, $t.text);
          if ($cns != null) {
              for (ConstraintContext c : $cns) {
                  f.constraints.add(c.getText());
              }
          }
          currentCrud.fields.add(f);
      }
    ;

relationDecl
    : 'relacion' ID 'referencia' ID '.' ID { currentCrud.relations.add(new Relation($ID(0).getText(), $ID(1).getText(), $ID(2).getText())); }
    ;

type
    : 'Texto'
    | 'Entero'
    | 'Decimal'
    | 'Fecha'
    | 'Booleano'
    ;

constraint
    : 'Requerido'
    | 'Unico'
    ;

// Lexer
ID: [a-zA-Z_][a-zA-Z0-9_]*;
CONTENT: '"' .*? '"'; 
WS: [ \t\r\n]+ -> skip;