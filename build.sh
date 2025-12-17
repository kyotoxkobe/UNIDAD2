#!/bin/bash

ANTLR_JAR="/usr/local/lib/antlr-4.13.2-complete.jar"
CLASSPATH=".:$ANTLR_JAR"
OUTPUT_DIR="./output_php"
XAMPP_DIR="/opt/lampp/htdocs/webgen"

echo "[1/5] Limpiando..."
find . -maxdepth 1 -type f \( -name 'WebGenLexer.*' -o -name 'WebGenParser.*' -o -name 'WebGenBase*.*' -o -name 'WebGenListener.*' -o -name 'WebGenVisitor.*' \) -exec rm -f {} +
rm -f *.class
rm -rf $OUTPUT_DIR
mkdir -p $OUTPUT_DIR

echo "[2/5] Generando Parser/Lexer con ANTLR..."
java -jar $ANTLR_JAR -Dlanguage=Java -visitor WebGen.g4

echo "[3/5] Compilando código Java..."
javac -cp $CLASSPATH WebGenLexer.java WebGenParser.java WebGenBaseVisitor.java WebGenBaseListener.java WebGenVisitor.java WebGenListener.java

if [ $? -ne 0 ]; then
    echo "Error de compilación Java."
    exit 1
fi

echo "[4/5] Ejecutando Generador ..."
java -cp $CLASSPATH:. WebGenParser "$1" "$OUTPUT_DIR"

if [ $? -ne 0 ]; then
    echo "Error en la generación."
    exit 1
fi

echo "[5/5] Desplegando a XAMPP..."
sudo mkdir -p $XAMPP_DIR
sudo cp -r $OUTPUT_DIR/* $XAMPP_DIR/
sudo chmod -R 777 $XAMPP_DIR

echo "========================================"
echo " DESPLIEGUE COMPLETADO"
echo " Accede a: http://localhost/webgen"
echo " Recuerda importar 'database.sql' en PHPMyAdmin si la BDD no existe."
echo "========================================"