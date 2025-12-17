// Generated from WebGen.g4 by ANTLR 4.13.2

import org.antlr.v4.runtime.*;
import java.io.*;
import java.util.*;

import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.misc.*;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class WebGenLexer extends Lexer {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		T__0=1, T__1=2, T__2=3, T__3=4, T__4=5, T__5=6, T__6=7, T__7=8, T__8=9, 
		T__9=10, T__10=11, T__11=12, T__12=13, T__13=14, T__14=15, T__15=16, T__16=17, 
		T__17=18, T__18=19, T__19=20, T__20=21, T__21=22, ID=23, CONTENT=24, WS=25;
	public static String[] channelNames = {
		"DEFAULT_TOKEN_CHANNEL", "HIDDEN"
	};

	public static String[] modeNames = {
		"DEFAULT_MODE"
	};

	private static String[] makeRuleNames() {
		return new String[] {
			"T__0", "T__1", "T__2", "T__3", "T__4", "T__5", "T__6", "T__7", "T__8", 
			"T__9", "T__10", "T__11", "T__12", "T__13", "T__14", "T__15", "T__16", 
			"T__17", "T__18", "T__19", "T__20", "T__21", "ID", "CONTENT", "WS"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "'Inicio'", "'pagina'", "'fin'", "'titulo'", "'parrafo'", "'linea'", 
			"'imagen'", "'crud'", "'inicio'", "'bdd'", "'tabla'", "'campo'", "'relacion'", 
			"'referencia'", "'.'", "'Texto'", "'Entero'", "'Decimal'", "'Fecha'", 
			"'Booleano'", "'Requerido'", "'Unico'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, null, null, null, null, null, null, null, null, null, null, null, 
			null, null, null, null, null, null, null, null, null, null, null, "ID", 
			"CONTENT", "WS"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}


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


	public WebGenLexer(CharStream input) {
		super(input);
		_interp = new LexerATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@Override
	public String getGrammarFileName() { return "WebGen.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public String[] getChannelNames() { return channelNames; }

	@Override
	public String[] getModeNames() { return modeNames; }

	@Override
	public ATN getATN() { return _ATN; }

	public static final String _serializedATN =
		"\u0004\u0000\u0019\u00de\u0006\uffff\uffff\u0002\u0000\u0007\u0000\u0002"+
		"\u0001\u0007\u0001\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002"+
		"\u0004\u0007\u0004\u0002\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002"+
		"\u0007\u0007\u0007\u0002\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002"+
		"\u000b\u0007\u000b\u0002\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e"+
		"\u0002\u000f\u0007\u000f\u0002\u0010\u0007\u0010\u0002\u0011\u0007\u0011"+
		"\u0002\u0012\u0007\u0012\u0002\u0013\u0007\u0013\u0002\u0014\u0007\u0014"+
		"\u0002\u0015\u0007\u0015\u0002\u0016\u0007\u0016\u0002\u0017\u0007\u0017"+
		"\u0002\u0018\u0007\u0018\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000"+
		"\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0001\u0001\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002"+
		"\u0001\u0002\u0001\u0002\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0003"+
		"\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0004\u0001\u0004\u0001\u0004"+
		"\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0005"+
		"\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0006"+
		"\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006"+
		"\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\b\u0001"+
		"\b\u0001\b\u0001\b\u0001\b\u0001\b\u0001\b\u0001\t\u0001\t\u0001\t\u0001"+
		"\t\u0001\n\u0001\n\u0001\n\u0001\n\u0001\n\u0001\n\u0001\u000b\u0001\u000b"+
		"\u0001\u000b\u0001\u000b\u0001\u000b\u0001\u000b\u0001\f\u0001\f\u0001"+
		"\f\u0001\f\u0001\f\u0001\f\u0001\f\u0001\f\u0001\f\u0001\r\u0001\r\u0001"+
		"\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001"+
		"\u000e\u0001\u000e\u0001\u000f\u0001\u000f\u0001\u000f\u0001\u000f\u0001"+
		"\u000f\u0001\u000f\u0001\u0010\u0001\u0010\u0001\u0010\u0001\u0010\u0001"+
		"\u0010\u0001\u0010\u0001\u0010\u0001\u0011\u0001\u0011\u0001\u0011\u0001"+
		"\u0011\u0001\u0011\u0001\u0011\u0001\u0011\u0001\u0011\u0001\u0012\u0001"+
		"\u0012\u0001\u0012\u0001\u0012\u0001\u0012\u0001\u0012\u0001\u0013\u0001"+
		"\u0013\u0001\u0013\u0001\u0013\u0001\u0013\u0001\u0013\u0001\u0013\u0001"+
		"\u0013\u0001\u0013\u0001\u0014\u0001\u0014\u0001\u0014\u0001\u0014\u0001"+
		"\u0014\u0001\u0014\u0001\u0014\u0001\u0014\u0001\u0014\u0001\u0014\u0001"+
		"\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0001"+
		"\u0016\u0001\u0016\u0005\u0016\u00ca\b\u0016\n\u0016\f\u0016\u00cd\t\u0016"+
		"\u0001\u0017\u0001\u0017\u0005\u0017\u00d1\b\u0017\n\u0017\f\u0017\u00d4"+
		"\t\u0017\u0001\u0017\u0001\u0017\u0001\u0018\u0004\u0018\u00d9\b\u0018"+
		"\u000b\u0018\f\u0018\u00da\u0001\u0018\u0001\u0018\u0001\u00d2\u0000\u0019"+
		"\u0001\u0001\u0003\u0002\u0005\u0003\u0007\u0004\t\u0005\u000b\u0006\r"+
		"\u0007\u000f\b\u0011\t\u0013\n\u0015\u000b\u0017\f\u0019\r\u001b\u000e"+
		"\u001d\u000f\u001f\u0010!\u0011#\u0012%\u0013\'\u0014)\u0015+\u0016-\u0017"+
		"/\u00181\u0019\u0001\u0000\u0003\u0003\u0000AZ__az\u0004\u000009AZ__a"+
		"z\u0003\u0000\t\n\r\r  \u00e0\u0000\u0001\u0001\u0000\u0000\u0000\u0000"+
		"\u0003\u0001\u0000\u0000\u0000\u0000\u0005\u0001\u0000\u0000\u0000\u0000"+
		"\u0007\u0001\u0000\u0000\u0000\u0000\t\u0001\u0000\u0000\u0000\u0000\u000b"+
		"\u0001\u0000\u0000\u0000\u0000\r\u0001\u0000\u0000\u0000\u0000\u000f\u0001"+
		"\u0000\u0000\u0000\u0000\u0011\u0001\u0000\u0000\u0000\u0000\u0013\u0001"+
		"\u0000\u0000\u0000\u0000\u0015\u0001\u0000\u0000\u0000\u0000\u0017\u0001"+
		"\u0000\u0000\u0000\u0000\u0019\u0001\u0000\u0000\u0000\u0000\u001b\u0001"+
		"\u0000\u0000\u0000\u0000\u001d\u0001\u0000\u0000\u0000\u0000\u001f\u0001"+
		"\u0000\u0000\u0000\u0000!\u0001\u0000\u0000\u0000\u0000#\u0001\u0000\u0000"+
		"\u0000\u0000%\u0001\u0000\u0000\u0000\u0000\'\u0001\u0000\u0000\u0000"+
		"\u0000)\u0001\u0000\u0000\u0000\u0000+\u0001\u0000\u0000\u0000\u0000-"+
		"\u0001\u0000\u0000\u0000\u0000/\u0001\u0000\u0000\u0000\u00001\u0001\u0000"+
		"\u0000\u0000\u00013\u0001\u0000\u0000\u0000\u0003:\u0001\u0000\u0000\u0000"+
		"\u0005A\u0001\u0000\u0000\u0000\u0007E\u0001\u0000\u0000\u0000\tL\u0001"+
		"\u0000\u0000\u0000\u000bT\u0001\u0000\u0000\u0000\rZ\u0001\u0000\u0000"+
		"\u0000\u000fa\u0001\u0000\u0000\u0000\u0011f\u0001\u0000\u0000\u0000\u0013"+
		"m\u0001\u0000\u0000\u0000\u0015q\u0001\u0000\u0000\u0000\u0017w\u0001"+
		"\u0000\u0000\u0000\u0019}\u0001\u0000\u0000\u0000\u001b\u0086\u0001\u0000"+
		"\u0000\u0000\u001d\u0091\u0001\u0000\u0000\u0000\u001f\u0093\u0001\u0000"+
		"\u0000\u0000!\u0099\u0001\u0000\u0000\u0000#\u00a0\u0001\u0000\u0000\u0000"+
		"%\u00a8\u0001\u0000\u0000\u0000\'\u00ae\u0001\u0000\u0000\u0000)\u00b7"+
		"\u0001\u0000\u0000\u0000+\u00c1\u0001\u0000\u0000\u0000-\u00c7\u0001\u0000"+
		"\u0000\u0000/\u00ce\u0001\u0000\u0000\u00001\u00d8\u0001\u0000\u0000\u0000"+
		"34\u0005I\u0000\u000045\u0005n\u0000\u000056\u0005i\u0000\u000067\u0005"+
		"c\u0000\u000078\u0005i\u0000\u000089\u0005o\u0000\u00009\u0002\u0001\u0000"+
		"\u0000\u0000:;\u0005p\u0000\u0000;<\u0005a\u0000\u0000<=\u0005g\u0000"+
		"\u0000=>\u0005i\u0000\u0000>?\u0005n\u0000\u0000?@\u0005a\u0000\u0000"+
		"@\u0004\u0001\u0000\u0000\u0000AB\u0005f\u0000\u0000BC\u0005i\u0000\u0000"+
		"CD\u0005n\u0000\u0000D\u0006\u0001\u0000\u0000\u0000EF\u0005t\u0000\u0000"+
		"FG\u0005i\u0000\u0000GH\u0005t\u0000\u0000HI\u0005u\u0000\u0000IJ\u0005"+
		"l\u0000\u0000JK\u0005o\u0000\u0000K\b\u0001\u0000\u0000\u0000LM\u0005"+
		"p\u0000\u0000MN\u0005a\u0000\u0000NO\u0005r\u0000\u0000OP\u0005r\u0000"+
		"\u0000PQ\u0005a\u0000\u0000QR\u0005f\u0000\u0000RS\u0005o\u0000\u0000"+
		"S\n\u0001\u0000\u0000\u0000TU\u0005l\u0000\u0000UV\u0005i\u0000\u0000"+
		"VW\u0005n\u0000\u0000WX\u0005e\u0000\u0000XY\u0005a\u0000\u0000Y\f\u0001"+
		"\u0000\u0000\u0000Z[\u0005i\u0000\u0000[\\\u0005m\u0000\u0000\\]\u0005"+
		"a\u0000\u0000]^\u0005g\u0000\u0000^_\u0005e\u0000\u0000_`\u0005n\u0000"+
		"\u0000`\u000e\u0001\u0000\u0000\u0000ab\u0005c\u0000\u0000bc\u0005r\u0000"+
		"\u0000cd\u0005u\u0000\u0000de\u0005d\u0000\u0000e\u0010\u0001\u0000\u0000"+
		"\u0000fg\u0005i\u0000\u0000gh\u0005n\u0000\u0000hi\u0005i\u0000\u0000"+
		"ij\u0005c\u0000\u0000jk\u0005i\u0000\u0000kl\u0005o\u0000\u0000l\u0012"+
		"\u0001\u0000\u0000\u0000mn\u0005b\u0000\u0000no\u0005d\u0000\u0000op\u0005"+
		"d\u0000\u0000p\u0014\u0001\u0000\u0000\u0000qr\u0005t\u0000\u0000rs\u0005"+
		"a\u0000\u0000st\u0005b\u0000\u0000tu\u0005l\u0000\u0000uv\u0005a\u0000"+
		"\u0000v\u0016\u0001\u0000\u0000\u0000wx\u0005c\u0000\u0000xy\u0005a\u0000"+
		"\u0000yz\u0005m\u0000\u0000z{\u0005p\u0000\u0000{|\u0005o\u0000\u0000"+
		"|\u0018\u0001\u0000\u0000\u0000}~\u0005r\u0000\u0000~\u007f\u0005e\u0000"+
		"\u0000\u007f\u0080\u0005l\u0000\u0000\u0080\u0081\u0005a\u0000\u0000\u0081"+
		"\u0082\u0005c\u0000\u0000\u0082\u0083\u0005i\u0000\u0000\u0083\u0084\u0005"+
		"o\u0000\u0000\u0084\u0085\u0005n\u0000\u0000\u0085\u001a\u0001\u0000\u0000"+
		"\u0000\u0086\u0087\u0005r\u0000\u0000\u0087\u0088\u0005e\u0000\u0000\u0088"+
		"\u0089\u0005f\u0000\u0000\u0089\u008a\u0005e\u0000\u0000\u008a\u008b\u0005"+
		"r\u0000\u0000\u008b\u008c\u0005e\u0000\u0000\u008c\u008d\u0005n\u0000"+
		"\u0000\u008d\u008e\u0005c\u0000\u0000\u008e\u008f\u0005i\u0000\u0000\u008f"+
		"\u0090\u0005a\u0000\u0000\u0090\u001c\u0001\u0000\u0000\u0000\u0091\u0092"+
		"\u0005.\u0000\u0000\u0092\u001e\u0001\u0000\u0000\u0000\u0093\u0094\u0005"+
		"T\u0000\u0000\u0094\u0095\u0005e\u0000\u0000\u0095\u0096\u0005x\u0000"+
		"\u0000\u0096\u0097\u0005t\u0000\u0000\u0097\u0098\u0005o\u0000\u0000\u0098"+
		" \u0001\u0000\u0000\u0000\u0099\u009a\u0005E\u0000\u0000\u009a\u009b\u0005"+
		"n\u0000\u0000\u009b\u009c\u0005t\u0000\u0000\u009c\u009d\u0005e\u0000"+
		"\u0000\u009d\u009e\u0005r\u0000\u0000\u009e\u009f\u0005o\u0000\u0000\u009f"+
		"\"\u0001\u0000\u0000\u0000\u00a0\u00a1\u0005D\u0000\u0000\u00a1\u00a2"+
		"\u0005e\u0000\u0000\u00a2\u00a3\u0005c\u0000\u0000\u00a3\u00a4\u0005i"+
		"\u0000\u0000\u00a4\u00a5\u0005m\u0000\u0000\u00a5\u00a6\u0005a\u0000\u0000"+
		"\u00a6\u00a7\u0005l\u0000\u0000\u00a7$\u0001\u0000\u0000\u0000\u00a8\u00a9"+
		"\u0005F\u0000\u0000\u00a9\u00aa\u0005e\u0000\u0000\u00aa\u00ab\u0005c"+
		"\u0000\u0000\u00ab\u00ac\u0005h\u0000\u0000\u00ac\u00ad\u0005a\u0000\u0000"+
		"\u00ad&\u0001\u0000\u0000\u0000\u00ae\u00af\u0005B\u0000\u0000\u00af\u00b0"+
		"\u0005o\u0000\u0000\u00b0\u00b1\u0005o\u0000\u0000\u00b1\u00b2\u0005l"+
		"\u0000\u0000\u00b2\u00b3\u0005e\u0000\u0000\u00b3\u00b4\u0005a\u0000\u0000"+
		"\u00b4\u00b5\u0005n\u0000\u0000\u00b5\u00b6\u0005o\u0000\u0000\u00b6("+
		"\u0001\u0000\u0000\u0000\u00b7\u00b8\u0005R\u0000\u0000\u00b8\u00b9\u0005"+
		"e\u0000\u0000\u00b9\u00ba\u0005q\u0000\u0000\u00ba\u00bb\u0005u\u0000"+
		"\u0000\u00bb\u00bc\u0005e\u0000\u0000\u00bc\u00bd\u0005r\u0000\u0000\u00bd"+
		"\u00be\u0005i\u0000\u0000\u00be\u00bf\u0005d\u0000\u0000\u00bf\u00c0\u0005"+
		"o\u0000\u0000\u00c0*\u0001\u0000\u0000\u0000\u00c1\u00c2\u0005U\u0000"+
		"\u0000\u00c2\u00c3\u0005n\u0000\u0000\u00c3\u00c4\u0005i\u0000\u0000\u00c4"+
		"\u00c5\u0005c\u0000\u0000\u00c5\u00c6\u0005o\u0000\u0000\u00c6,\u0001"+
		"\u0000\u0000\u0000\u00c7\u00cb\u0007\u0000\u0000\u0000\u00c8\u00ca\u0007"+
		"\u0001\u0000\u0000\u00c9\u00c8\u0001\u0000\u0000\u0000\u00ca\u00cd\u0001"+
		"\u0000\u0000\u0000\u00cb\u00c9\u0001\u0000\u0000\u0000\u00cb\u00cc\u0001"+
		"\u0000\u0000\u0000\u00cc.\u0001\u0000\u0000\u0000\u00cd\u00cb\u0001\u0000"+
		"\u0000\u0000\u00ce\u00d2\u0005\"\u0000\u0000\u00cf\u00d1\t\u0000\u0000"+
		"\u0000\u00d0\u00cf\u0001\u0000\u0000\u0000\u00d1\u00d4\u0001\u0000\u0000"+
		"\u0000\u00d2\u00d3\u0001\u0000\u0000\u0000\u00d2\u00d0\u0001\u0000\u0000"+
		"\u0000\u00d3\u00d5\u0001\u0000\u0000\u0000\u00d4\u00d2\u0001\u0000\u0000"+
		"\u0000\u00d5\u00d6\u0005\"\u0000\u0000\u00d60\u0001\u0000\u0000\u0000"+
		"\u00d7\u00d9\u0007\u0002\u0000\u0000\u00d8\u00d7\u0001\u0000\u0000\u0000"+
		"\u00d9\u00da\u0001\u0000\u0000\u0000\u00da\u00d8\u0001\u0000\u0000\u0000"+
		"\u00da\u00db\u0001\u0000\u0000\u0000\u00db\u00dc\u0001\u0000\u0000\u0000"+
		"\u00dc\u00dd\u0006\u0018\u0000\u0000\u00dd2\u0001\u0000\u0000\u0000\u0004"+
		"\u0000\u00cb\u00d2\u00da\u0001\u0006\u0000\u0000";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}