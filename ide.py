import flet as ft
import subprocess
import os

def main(page: ft.Page):
    page.title = "Generador"
    page.theme_mode = ft.ThemeMode.DARK
    page.padding = 20


    default_code = """Inicio pagina
  titulo "Biblioteca Central Municipal"
  imagen "https://inmofotos.es/wp-content/uploads/2021/10/foto-retrato-de-como-hacer-buenas-fotos-a-personas-1200x900.jpg"
  linea
  parrafo "Administracion de catalogo de libros y autores."

  crud inicio
    bdd BibliotecaDB
    tabla Autores
    campo Nombre Texto Requerido
    campo Nacionalidad Texto
    campo FechaNacimiento Fecha
  crud fin

  crud inicio
    bdd BibliotecaDB
    tabla Libros
    campo ISBN Texto Requerido Unico
    campo Titulo Texto Requerido
    campo Paginas Entero
    campo Precio Decimal
    campo EnPrestamo Booleano
    relacion AutorID referencia Autores.id
  crud fin
fin pagina"""

    code_editor = ft.TextField(
        value=default_code,
        multiline=True,
        min_lines=20,
        max_lines=20,
        text_size=14,
        border_color="#42a5f5",
        expand=True
    )

    output_log = ft.Text(
        value="Listo para compilar...", 
        color="#66bb6a",
        selectable=True
    )
    
    log_container = ft.Container(
        content=ft.Column([output_log], scroll=ft.ScrollMode.ALWAYS),
        bgcolor="#212121",
        padding=10,
        border_radius=5,
        height=150
    )

    def run_compiler(e):
        output_log.value = "Iniciando proceso de compilación...\n"
        page.update()

        source_file = "source.wg"
        with open(source_file, "w") as f:
            f.write(code_editor.value)
        try:
            process = subprocess.Popen(
                ["bash", "build.sh", source_file],
                stdout=subprocess.PIPE,
                stderr=subprocess.PIPE,
                text=True,
                cwd="."
            )

            stdout, stderr = process.communicate()

            result_text = stdout
            if stderr:
                result_text += "\nERRORES:\n" + stderr

            output_log.value = result_text
            if process.returncode == 0:
                output_log.color = "white"
            else:
                output_log.color = "#ef5350"

        except Exception as ex:
            output_log.value = f"Error ejecutando script: {str(ex)}"
            output_log.color = "#ef5350"

        page.update()

    header = ft.Row([
        ft.Icon(name="code", size=30, color="blue"),
        ft.Text("Web generador", size=25, weight=ft.FontWeight.BOLD)
    ])

    btn_compile = ft.ElevatedButton(
        "Compilar y Desplegar",
        icon="play_arrow",
        style=ft.ButtonStyle(bgcolor="#43a047", color="white"),
        on_click=run_compiler
    )

    page.add(
        header,
        ft.Divider(),
        ft.Row([ft.Text("Código:", weight=ft.FontWeight.BOLD)]),
        code_editor,
        ft.Container(height=10),
        ft.Row([btn_compile], alignment=ft.MainAxisAlignment.END),
        ft.Divider(),
        ft.Text("Terminal y salida:", weight=ft.FontWeight.BOLD),
        log_container
    )

ft.app(target=main)