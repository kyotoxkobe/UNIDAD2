// Generated from WebGen.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link WebGenParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface WebGenVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link WebGenParser#program}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(WebGenParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by {@link WebGenParser#element}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitElement(WebGenParser.ElementContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Titulo}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTitulo(WebGenParser.TituloContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Parrafo}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParrafo(WebGenParser.ParrafoContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Linea}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLinea(WebGenParser.LineaContext ctx);
	/**
	 * Visit a parse tree produced by the {@code Imagen}
	 * labeled alternative in {@link WebGenParser#uiElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitImagen(WebGenParser.ImagenContext ctx);
	/**
	 * Visit a parse tree produced by the {@code BloqueCrud}
	 * labeled alternative in {@link WebGenParser#crudBlock}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBloqueCrud(WebGenParser.BloqueCrudContext ctx);
	/**
	 * Visit a parse tree produced by {@link WebGenParser#dbDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDbDecl(WebGenParser.DbDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link WebGenParser#tableDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTableDecl(WebGenParser.TableDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link WebGenParser#fieldDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFieldDecl(WebGenParser.FieldDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link WebGenParser#relationDecl}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRelationDecl(WebGenParser.RelationDeclContext ctx);
	/**
	 * Visit a parse tree produced by {@link WebGenParser#type}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitType(WebGenParser.TypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link WebGenParser#constraint}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConstraint(WebGenParser.ConstraintContext ctx);
}