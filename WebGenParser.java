// Generated from WebGen.g4 by ANTLR 4.13.2

import org.antlr.v4.runtime.*;
import java.io.*;
import java.util.*;

import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.*;
import org.antlr.v4.runtime.tree.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class WebGenParser extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		T__0=1, T__1=2, T__2=3, T__3=4, T__4=5, T__5=6, T__6=7, T__7=8, T__8=9, 
		T__9=10, T__10=11, T__11=12, T__12=13, T__13=14, T__14=15, T__15=16, T__16=17, 
		T__17=18, T__18=19, T__19=20, T__20=21, T__21=22, ID=23, CONTENT=24, WS=25;
	public static final int
		RULE_program = 0, RULE_element = 1, RULE_uiElement = 2, RULE_crudBlock = 3, 
		RULE_dbDecl = 4, RULE_tableDecl = 5, RULE_fieldDecl = 6, RULE_relationDecl = 7, 
		RULE_type = 8, RULE_constraint = 9;
	private static String[] makeRuleNames() {
		return new String[] {
			"program", "element", "uiElement", "crudBlock", "dbDecl", "tableDecl", 
			"fieldDecl", "relationDecl", "type", "constraint"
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

	@Override
	public String getGrammarFileName() { return "WebGen.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }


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

	public WebGenParser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ProgramContext extends ParserRuleContext {
		public List<ElementContext> element() {
			return getRuleContexts(ElementContext.class);
		}
		public ElementContext element(int i) {
			return getRuleContext(ElementContext.class,i);
		}
		public ProgramContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_program; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).enterProgram(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).exitProgram(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof WebGenVisitor ) return ((WebGenVisitor<? extends T>)visitor).visitProgram(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ProgramContext program() throws RecognitionException {
		ProgramContext _localctx = new ProgramContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_program);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(20);
			match(T__0);
			setState(21);
			match(T__1);
			 htmlContent.setLength(0); 
			setState(26);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 496L) != 0)) {
				{
				{
				setState(23);
				element();
				}
				}
				setState(28);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(29);
			match(T__2);
			setState(30);
			match(T__1);
			 try { generateFiles(); } catch (IOException e) { System.err.println("Error generando archivos: " + e.getMessage()); } 
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ElementContext extends ParserRuleContext {
		public UiElementContext uiElement() {
			return getRuleContext(UiElementContext.class,0);
		}
		public CrudBlockContext crudBlock() {
			return getRuleContext(CrudBlockContext.class,0);
		}
		public ElementContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_element; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).enterElement(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).exitElement(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof WebGenVisitor ) return ((WebGenVisitor<? extends T>)visitor).visitElement(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ElementContext element() throws RecognitionException {
		ElementContext _localctx = new ElementContext(_ctx, getState());
		enterRule(_localctx, 2, RULE_element);
		try {
			setState(35);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case T__3:
			case T__4:
			case T__5:
			case T__6:
				enterOuterAlt(_localctx, 1);
				{
				setState(33);
				uiElement();
				}
				break;
			case T__7:
				enterOuterAlt(_localctx, 2);
				{
				setState(34);
				crudBlock();
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class UiElementContext extends ParserRuleContext {
		public Token t;
		public Token p;
		public Token url;
		public TerminalNode CONTENT() { return getToken(WebGenParser.CONTENT, 0); }
		public UiElementContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_uiElement; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).enterUiElement(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).exitUiElement(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof WebGenVisitor ) return ((WebGenVisitor<? extends T>)visitor).visitUiElement(this);
			else return visitor.visitChildren(this);
		}
	}

	public final UiElementContext uiElement() throws RecognitionException {
		UiElementContext _localctx = new UiElementContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_uiElement);
		try {
			setState(48);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case T__3:
				enterOuterAlt(_localctx, 1);
				{
				setState(37);
				match(T__3);
				setState(38);
				((UiElementContext)_localctx).t = match(CONTENT);
				 htmlContent.append("<h1 class='my-4 display-4 text-primary'>").append(textWithoutQuotes((((UiElementContext)_localctx).t!=null?((UiElementContext)_localctx).t.getText():null))).append("</h1>\n"); 
				}
				break;
			case T__4:
				enterOuterAlt(_localctx, 2);
				{
				setState(40);
				match(T__4);
				setState(41);
				((UiElementContext)_localctx).p = match(CONTENT);
				 htmlContent.append("<p class='lead'>").append(textWithoutQuotes((((UiElementContext)_localctx).p!=null?((UiElementContext)_localctx).p.getText():null))).append("</p>\n"); 
				}
				break;
			case T__5:
				enterOuterAlt(_localctx, 3);
				{
				setState(43);
				match(T__5);
				 htmlContent.append("<hr class='my-4'>\n"); 
				}
				break;
			case T__6:
				enterOuterAlt(_localctx, 4);
				{
				setState(45);
				match(T__6);
				setState(46);
				((UiElementContext)_localctx).url = match(CONTENT);
				 htmlContent.append("<img src='").append(textWithoutQuotes((((UiElementContext)_localctx).url!=null?((UiElementContext)_localctx).url.getText():null))).append("' class='img-fluid rounded shadow mb-3' alt='imagen generada'>\n"); 
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class CrudBlockContext extends ParserRuleContext {
		public DbDeclContext dbDecl() {
			return getRuleContext(DbDeclContext.class,0);
		}
		public TableDeclContext tableDecl() {
			return getRuleContext(TableDeclContext.class,0);
		}
		public List<FieldDeclContext> fieldDecl() {
			return getRuleContexts(FieldDeclContext.class);
		}
		public FieldDeclContext fieldDecl(int i) {
			return getRuleContext(FieldDeclContext.class,i);
		}
		public List<RelationDeclContext> relationDecl() {
			return getRuleContexts(RelationDeclContext.class);
		}
		public RelationDeclContext relationDecl(int i) {
			return getRuleContext(RelationDeclContext.class,i);
		}
		public CrudBlockContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_crudBlock; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).enterCrudBlock(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).exitCrudBlock(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof WebGenVisitor ) return ((WebGenVisitor<? extends T>)visitor).visitCrudBlock(this);
			else return visitor.visitChildren(this);
		}
	}

	public final CrudBlockContext crudBlock() throws RecognitionException {
		CrudBlockContext _localctx = new CrudBlockContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_crudBlock);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(50);
			match(T__7);
			setState(51);
			match(T__8);
			 currentCrud = new CrudMetadata(); 
			setState(53);
			dbDecl();
			setState(54);
			tableDecl();
			setState(56); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(55);
				fieldDecl();
				}
				}
				setState(58); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==T__11 );
			setState(63);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==T__12) {
				{
				{
				setState(60);
				relationDecl();
				}
				}
				setState(65);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(66);
			match(T__7);
			setState(67);
			match(T__2);

			            tables.add(currentCrud);
			            htmlContent.append("<div class='card mb-5'><div class='card-header'>Gestion de " + currentCrud.tableName + "</div>");
			            htmlContent.append("<div class='card-body'>");
			            htmlContent.append("<a href='crear_" + currentCrud.tableName + ".php' class='btn btn-success mb-3'>Nuevo Registro</a>");
			            htmlContent.append("<?php include 'tabla_dinamica_" + currentCrud.tableName + ".php'; ?>");
			            htmlContent.append("</div></div>");
			            currentCrud = null;
			        
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DbDeclContext extends ParserRuleContext {
		public Token ID;
		public TerminalNode ID() { return getToken(WebGenParser.ID, 0); }
		public DbDeclContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_dbDecl; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).enterDbDecl(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).exitDbDecl(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof WebGenVisitor ) return ((WebGenVisitor<? extends T>)visitor).visitDbDecl(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DbDeclContext dbDecl() throws RecognitionException {
		DbDeclContext _localctx = new DbDeclContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_dbDecl);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(70);
			match(T__9);
			setState(71);
			((DbDeclContext)_localctx).ID = match(ID);
			 currentCrud.dbName = (((DbDeclContext)_localctx).ID!=null?((DbDeclContext)_localctx).ID.getText():null); 
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TableDeclContext extends ParserRuleContext {
		public Token ID;
		public TerminalNode ID() { return getToken(WebGenParser.ID, 0); }
		public TableDeclContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_tableDecl; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).enterTableDecl(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).exitTableDecl(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof WebGenVisitor ) return ((WebGenVisitor<? extends T>)visitor).visitTableDecl(this);
			else return visitor.visitChildren(this);
		}
	}

	public final TableDeclContext tableDecl() throws RecognitionException {
		TableDeclContext _localctx = new TableDeclContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_tableDecl);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(74);
			match(T__10);
			setState(75);
			((TableDeclContext)_localctx).ID = match(ID);
			 currentCrud.tableName = (((TableDeclContext)_localctx).ID!=null?((TableDeclContext)_localctx).ID.getText():null); 
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class FieldDeclContext extends ParserRuleContext {
		public Token ID;
		public TypeContext t;
		public ConstraintContext constraint;
		public List<ConstraintContext> cns = new ArrayList<ConstraintContext>();
		public TerminalNode ID() { return getToken(WebGenParser.ID, 0); }
		public TypeContext type() {
			return getRuleContext(TypeContext.class,0);
		}
		public List<ConstraintContext> constraint() {
			return getRuleContexts(ConstraintContext.class);
		}
		public ConstraintContext constraint(int i) {
			return getRuleContext(ConstraintContext.class,i);
		}
		public FieldDeclContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_fieldDecl; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).enterFieldDecl(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).exitFieldDecl(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof WebGenVisitor ) return ((WebGenVisitor<? extends T>)visitor).visitFieldDecl(this);
			else return visitor.visitChildren(this);
		}
	}

	public final FieldDeclContext fieldDecl() throws RecognitionException {
		FieldDeclContext _localctx = new FieldDeclContext(_ctx, getState());
		enterRule(_localctx, 12, RULE_fieldDecl);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(78);
			match(T__11);
			setState(79);
			((FieldDeclContext)_localctx).ID = match(ID);
			setState(80);
			((FieldDeclContext)_localctx).t = type();
			setState(84);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==T__20 || _la==T__21) {
				{
				{
				setState(81);
				((FieldDeclContext)_localctx).constraint = constraint();
				((FieldDeclContext)_localctx).cns.add(((FieldDeclContext)_localctx).constraint);
				}
				}
				setState(86);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}

			          Field f = new Field((((FieldDeclContext)_localctx).ID!=null?((FieldDeclContext)_localctx).ID.getText():null), (((FieldDeclContext)_localctx).t!=null?_input.getText(((FieldDeclContext)_localctx).t.start,((FieldDeclContext)_localctx).t.stop):null));
			          if (((FieldDeclContext)_localctx).cns != null) {
			              for (ConstraintContext c : ((FieldDeclContext)_localctx).cns) {
			                  f.constraints.add(c.getText());
			              }
			          }
			          currentCrud.fields.add(f);
			      
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class RelationDeclContext extends ParserRuleContext {
		public Token ID;
		public List<TerminalNode> ID() { return getTokens(WebGenParser.ID); }
		public TerminalNode ID(int i) {
			return getToken(WebGenParser.ID, i);
		}
		public RelationDeclContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_relationDecl; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).enterRelationDecl(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).exitRelationDecl(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof WebGenVisitor ) return ((WebGenVisitor<? extends T>)visitor).visitRelationDecl(this);
			else return visitor.visitChildren(this);
		}
	}

	public final RelationDeclContext relationDecl() throws RecognitionException {
		RelationDeclContext _localctx = new RelationDeclContext(_ctx, getState());
		enterRule(_localctx, 14, RULE_relationDecl);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(89);
			match(T__12);
			setState(90);
			((RelationDeclContext)_localctx).ID = match(ID);
			setState(91);
			match(T__13);
			setState(92);
			((RelationDeclContext)_localctx).ID = match(ID);
			setState(93);
			match(T__14);
			setState(94);
			((RelationDeclContext)_localctx).ID = match(ID);
			 currentCrud.relations.add(new Relation(((RelationDeclContext)_localctx).ID(0).getText(), ((RelationDeclContext)_localctx).ID(1).getText(), ((RelationDeclContext)_localctx).ID(2).getText())); 
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TypeContext extends ParserRuleContext {
		public TypeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_type; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).enterType(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).exitType(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof WebGenVisitor ) return ((WebGenVisitor<? extends T>)visitor).visitType(this);
			else return visitor.visitChildren(this);
		}
	}

	public final TypeContext type() throws RecognitionException {
		TypeContext _localctx = new TypeContext(_ctx, getState());
		enterRule(_localctx, 16, RULE_type);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(97);
			_la = _input.LA(1);
			if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 2031616L) != 0)) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ConstraintContext extends ParserRuleContext {
		public ConstraintContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_constraint; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).enterConstraint(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof WebGenListener ) ((WebGenListener)listener).exitConstraint(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof WebGenVisitor ) return ((WebGenVisitor<? extends T>)visitor).visitConstraint(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ConstraintContext constraint() throws RecognitionException {
		ConstraintContext _localctx = new ConstraintContext(_ctx, getState());
		enterRule(_localctx, 18, RULE_constraint);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(99);
			_la = _input.LA(1);
			if ( !(_la==T__20 || _la==T__21) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	public static final String _serializedATN =
		"\u0004\u0001\u0019f\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002"+
		"\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0002"+
		"\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007\u0002"+
		"\b\u0007\b\u0002\t\u0007\t\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000"+
		"\u0005\u0000\u0019\b\u0000\n\u0000\f\u0000\u001c\t\u0000\u0001\u0000\u0001"+
		"\u0000\u0001\u0000\u0001\u0000\u0001\u0001\u0001\u0001\u0003\u0001$\b"+
		"\u0001\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001"+
		"\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0003"+
		"\u00021\b\u0002\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0003\u0001"+
		"\u0003\u0001\u0003\u0004\u00039\b\u0003\u000b\u0003\f\u0003:\u0001\u0003"+
		"\u0005\u0003>\b\u0003\n\u0003\f\u0003A\t\u0003\u0001\u0003\u0001\u0003"+
		"\u0001\u0003\u0001\u0003\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004"+
		"\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0006\u0001\u0006"+
		"\u0001\u0006\u0001\u0006\u0005\u0006S\b\u0006\n\u0006\f\u0006V\t\u0006"+
		"\u0001\u0006\u0001\u0006\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007"+
		"\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\b\u0001\b\u0001"+
		"\t\u0001\t\u0001\t\u0000\u0000\n\u0000\u0002\u0004\u0006\b\n\f\u000e\u0010"+
		"\u0012\u0000\u0002\u0001\u0000\u0010\u0014\u0001\u0000\u0015\u0016c\u0000"+
		"\u0014\u0001\u0000\u0000\u0000\u0002#\u0001\u0000\u0000\u0000\u00040\u0001"+
		"\u0000\u0000\u0000\u00062\u0001\u0000\u0000\u0000\bF\u0001\u0000\u0000"+
		"\u0000\nJ\u0001\u0000\u0000\u0000\fN\u0001\u0000\u0000\u0000\u000eY\u0001"+
		"\u0000\u0000\u0000\u0010a\u0001\u0000\u0000\u0000\u0012c\u0001\u0000\u0000"+
		"\u0000\u0014\u0015\u0005\u0001\u0000\u0000\u0015\u0016\u0005\u0002\u0000"+
		"\u0000\u0016\u001a\u0006\u0000\uffff\uffff\u0000\u0017\u0019\u0003\u0002"+
		"\u0001\u0000\u0018\u0017\u0001\u0000\u0000\u0000\u0019\u001c\u0001\u0000"+
		"\u0000\u0000\u001a\u0018\u0001\u0000\u0000\u0000\u001a\u001b\u0001\u0000"+
		"\u0000\u0000\u001b\u001d\u0001\u0000\u0000\u0000\u001c\u001a\u0001\u0000"+
		"\u0000\u0000\u001d\u001e\u0005\u0003\u0000\u0000\u001e\u001f\u0005\u0002"+
		"\u0000\u0000\u001f \u0006\u0000\uffff\uffff\u0000 \u0001\u0001\u0000\u0000"+
		"\u0000!$\u0003\u0004\u0002\u0000\"$\u0003\u0006\u0003\u0000#!\u0001\u0000"+
		"\u0000\u0000#\"\u0001\u0000\u0000\u0000$\u0003\u0001\u0000\u0000\u0000"+
		"%&\u0005\u0004\u0000\u0000&\'\u0005\u0018\u0000\u0000\'1\u0006\u0002\uffff"+
		"\uffff\u0000()\u0005\u0005\u0000\u0000)*\u0005\u0018\u0000\u0000*1\u0006"+
		"\u0002\uffff\uffff\u0000+,\u0005\u0006\u0000\u0000,1\u0006\u0002\uffff"+
		"\uffff\u0000-.\u0005\u0007\u0000\u0000./\u0005\u0018\u0000\u0000/1\u0006"+
		"\u0002\uffff\uffff\u00000%\u0001\u0000\u0000\u00000(\u0001\u0000\u0000"+
		"\u00000+\u0001\u0000\u0000\u00000-\u0001\u0000\u0000\u00001\u0005\u0001"+
		"\u0000\u0000\u000023\u0005\b\u0000\u000034\u0005\t\u0000\u000045\u0006"+
		"\u0003\uffff\uffff\u000056\u0003\b\u0004\u000068\u0003\n\u0005\u00007"+
		"9\u0003\f\u0006\u000087\u0001\u0000\u0000\u00009:\u0001\u0000\u0000\u0000"+
		":8\u0001\u0000\u0000\u0000:;\u0001\u0000\u0000\u0000;?\u0001\u0000\u0000"+
		"\u0000<>\u0003\u000e\u0007\u0000=<\u0001\u0000\u0000\u0000>A\u0001\u0000"+
		"\u0000\u0000?=\u0001\u0000\u0000\u0000?@\u0001\u0000\u0000\u0000@B\u0001"+
		"\u0000\u0000\u0000A?\u0001\u0000\u0000\u0000BC\u0005\b\u0000\u0000CD\u0005"+
		"\u0003\u0000\u0000DE\u0006\u0003\uffff\uffff\u0000E\u0007\u0001\u0000"+
		"\u0000\u0000FG\u0005\n\u0000\u0000GH\u0005\u0017\u0000\u0000HI\u0006\u0004"+
		"\uffff\uffff\u0000I\t\u0001\u0000\u0000\u0000JK\u0005\u000b\u0000\u0000"+
		"KL\u0005\u0017\u0000\u0000LM\u0006\u0005\uffff\uffff\u0000M\u000b\u0001"+
		"\u0000\u0000\u0000NO\u0005\f\u0000\u0000OP\u0005\u0017\u0000\u0000PT\u0003"+
		"\u0010\b\u0000QS\u0003\u0012\t\u0000RQ\u0001\u0000\u0000\u0000SV\u0001"+
		"\u0000\u0000\u0000TR\u0001\u0000\u0000\u0000TU\u0001\u0000\u0000\u0000"+
		"UW\u0001\u0000\u0000\u0000VT\u0001\u0000\u0000\u0000WX\u0006\u0006\uffff"+
		"\uffff\u0000X\r\u0001\u0000\u0000\u0000YZ\u0005\r\u0000\u0000Z[\u0005"+
		"\u0017\u0000\u0000[\\\u0005\u000e\u0000\u0000\\]\u0005\u0017\u0000\u0000"+
		"]^\u0005\u000f\u0000\u0000^_\u0005\u0017\u0000\u0000_`\u0006\u0007\uffff"+
		"\uffff\u0000`\u000f\u0001\u0000\u0000\u0000ab\u0007\u0000\u0000\u0000"+
		"b\u0011\u0001\u0000\u0000\u0000cd\u0007\u0001\u0000\u0000d\u0013\u0001"+
		"\u0000\u0000\u0000\u0006\u001a#0:?T";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}