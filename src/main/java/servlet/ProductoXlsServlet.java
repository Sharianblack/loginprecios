package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import services.LoginService;
import services.LoginServicesImplement;
import services.ProductoServices;
import services.ProductosServicesImplement;

import modelos.Producto;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Optional;

@WebServlet("/producto.xls")

public class ProductoXlsServlet extends HttpServlet {
    // Servicio para manejar la autenticación (verificar sesión)
    private final LoginService authService = new LoginServicesImplement();


    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Verifica si hay un usuario logueado y obtiene su nombre
        Optional<String> username = authService.getUserName(req);
        // Bandera que indica si hay sesión activa
        boolean isLoggedIn = username.isPresent();
        ProductosServicesImplement service = new ProductosServicesImplement();

        List<Producto> productos = service.listar();
        resp.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = resp.getWriter()) {
            // Comienza a generar el documento HTML
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");  // Encoding del documento
            out.println("<title>Productos</title>");  // Título de la pestaña

            // Enlace al archivo CSS externo (ubicado en webapp/estilos.css)
            out.println("<link rel='stylesheet' href='estilo.css'>");
            out.println("</head>");

            // Cuerpo del documento HTML
            out.println("<body>");

            // Mensaje condicional según si está logueado o no
            if (isLoggedIn) {
                // Saludo personalizado al usuario logueado
                out.println("<h2 class='mensaje bienvenida'>Hola " + username.get() + "</h2>");
            } else {
                // Mensaje invitando a iniciar sesión (con enlace)
                out.println("<div class='login-message'>"
                        + "<a href='login.html'>Inicie sesión</a> logueate para ver precios"
                        + "</div>");
            }

            // Comienza la tabla de productos
            out.println("<table class='product-table'>");

            // Encabezados de la tabla
            out.println("<tr><th>ID</th><th>Nombre</th><th>Categoría</th>");
            // Encabezado de precio solo visible para usuarios logueados
            if (isLoggedIn) out.println("<th>Precio</th>");
            out.println("</tr>");

            // Recorre todos los productos y genera una fila por cada uno
            productos.forEach(p -> {
                out.println("<tr>");
                out.println("<td>" + p.getIdProducto() + "</td>");  // Columna ID
                out.println("<td>" + p.getNombre() + "</td>");  // Columna Nombre
                out.println("<td>" + p.getTipo() + "</td>");  // Columna Categoría
                // Columna Precio solo visible para usuarios logueados
                if (isLoggedIn) out.println("<td class='price'>$" + p.getPrecio() + "</td>");
                out.println("</tr>");
            });
            out.println("</thead>");
            out.println("<tbody>");
            // Enlace para volver a la página de inicio
            out.println("<a href='index.html'>Volver a pagina inicio</a></p>");

            out.println("</body>");

            out.println("</html>");
        }
    }
}
