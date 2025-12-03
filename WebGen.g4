grammar WebGen;

program: 'Inicio' 'pagina' element* 'fin' 'pagina' EOF;

element
    : uiElement
    | crudBlock
    ;

uiElement
    : 'titulo' CONTENT          #Titulo
    | 'parrafo' CONTENT         #Parrafo
    | 'linea'                   #Linea
    | 'imagen' url=CONTENT      #Imagen
    ;

crudBlock
    : 'crud' 'inicio'
      dbDecl 
      tableDecl 
      fieldDecl+ 
      relationDecl*
      'crud' 'fin'              #BloqueCrud
    ;

dbDecl: 'bdd' ID;
tableDecl: 'tabla' ID;

fieldDecl: 'campo' ID type constraint*;

relationDecl: 'relacion' ID 'referencia' ID '.' ID; // fk_field ref table.field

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