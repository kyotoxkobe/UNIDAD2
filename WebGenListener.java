// Generated from WebGen.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link WebGenParser}.
 */
public interface WebGenListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link WebGenParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(WebGenParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link WebGenParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(WebGenParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link WebGenParser#element}.
	 * @param ctx the parse tree
	 */
	void enterElement(WebGenParser.ElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link WebGenParser#element}.
	 * @param ctx the parse tree
	 */
	void exitElement(WebGenParser.ElementContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Titulo}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 */
	void enterTitulo(WebGenParser.TituloContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Titulo}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 */
	void exitTitulo(WebGenParser.TituloContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Parrafo}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 */
	void enterParrafo(WebGenParser.ParrafoContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Parrafo}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 */
	void exitParrafo(WebGenParser.ParrafoContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Linea}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 */
	void enterLinea(WebGenParser.LineaContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Linea}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 */
	void exitLinea(WebGenParser.LineaContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Imagen}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 */
	void enterImagen(WebGenParser.ImagenContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Imagen}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 */
	void exitImagen(WebGenParser.ImagenContext ctx);
	/**
	 * Enter a parse tree produced by the {@code BloqueCrud}
	 * labeled alternative in {@link WebGenParser#crudBlock}.
	 * @param ctx the parse tree
	 */
	void enterBloqueCrud(WebGenParser.BloqueCrudContext ctx);
	/**
	 * Exit a parse tree produced by the {@code BloqueCrud}
	 * labeled alternative in {@link WebGenParser#crudBlock}.
	 * @param ctx the parse tree
	 */
	void exitBloqueCrud(WebGenParser.BloqueCrudContext ctx);
	/**
	 * Enter a parse tree produced by {@link WebGenParser#dbDecl}.
	 * @param ctx the parse tree
	 */
	void enterDbDecl(WebGenParser.DbDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link WebGenParser#dbDecl}.
	 * @param ctx the parse tree
	 */
	void exitDbDecl(WebGenParser.DbDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link WebGenParser#tableDecl}.
	 * @param ctx the parse tree
	 */
	void enterTableDecl(WebGenParser.TableDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link WebGenParser#tableDecl}.
	 * @param ctx the parse tree
	 */
	void exitTableDecl(WebGenParser.TableDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link WebGenParser#fieldDecl}.
	 * @param ctx the parse tree
	 */
	void enterFieldDecl(WebGenParser.FieldDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link WebGenParser#fieldDecl}.
	 * @param ctx the parse tree
	 */
	void exitFieldDecl(WebGenParser.FieldDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link WebGenParser#relationDecl}.
	 * @param ctx the parse tree
	 */
	void enterRelationDecl(WebGenParser.RelationDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link WebGenParser#relationDecl}.
	 * @param ctx the parse tree
	 */
	void exitRelationDecl(WebGenParser.RelationDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link WebGenParser#type}.
	 * @param ctx the parse tree
	 */
	void enterType(WebGenParser.TypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link WebGenParser#type}.
	 * @param ctx the parse tree
	 */
	void exitType(WebGenParser.TypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link WebGenParser#constraint}.
	 * @param ctx the parse tree
	 */
	void enterConstraint(WebGenParser.ConstraintContext ctx);
	/**
	 * Exit a parse tree produced by {@link WebGenParser#constraint}.
	 * @param ctx the parse tree
	 */
	void exitConstraint(WebGenParser.ConstraintContext ctx);
}