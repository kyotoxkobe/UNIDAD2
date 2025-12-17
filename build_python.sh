#!/bin/bash

ANTLR_JAR="/usr/local/lib/antlr-4.13.2-complete.jar"
OUTPUT_DIR="./output_php"
XAMPP_DIR="/opt/lampp/htdocs/webgen"

echo "[1/4] Limpiando..."
find . -maxdepth 1 -type f \( -name 'WebGenLexer.py' -o -name 'WebGenParser.py' -o -name 'WebGenVisitor.py' -o -name 'WebGenListener.py' -o -name '*.interp' -o -name '*.tokens' \) -exec rm -f {} +
rm -rf __pycache__
rm -rf $OUTPUT_DIR
mkdir -p $OUTPUT_DIR

echo "[2/4] Generando Parser/Lexer con ANTLR (Python)..."
java -jar $ANTLR_JAR -Dlanguage=Python3 -visitor WebGen.g4

if [ $? -ne 0 ]; then
    echo "Error generando gramática."
    exit 1
fi

echo "[3/4] Ejecutando Compilador Python..."
python3 WebGenCompiler.py "$1" "$OUTPUT_DIR"

if [ $? -ne 0 ]; then
    echo "Error en la generación."
    exit 1
fi

echo "[4/4] Desplegando a XAMPP..."
sudo mkdir -p $XAMPP_DIR
sudo cp -r $OUTPUT_DIR/* $XAMPP_DIR/
sudo chmod -R 777 $XAMPP_DIR

echo "========================================"
echo " DESPLIEGUE PYTHON COMPLETADO"
echo " Accede a: http://localhost/webgen"
echo "========================================"
