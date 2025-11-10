package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Optional;

@WebServlet({"/login", "/login.html"})

public class LoginServlet extends HttpServlet {
    //inicializamos las variables estaticas para el login
    final static String USERNAME = "admin";
    final static String PASSWORD = "12345";
    //Generamos el metodo doGet
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //Creamos la cookie
        Cookie[] cookies = req.getCookies() != null ? req.getCookies() : new Cookie[0];
        //busco dentro de la cookie si existe algo de informacion
        Optional<String> cookieOptional = Arrays.stream(cookies)
                        .filter(c -> "username".equals(c.getName()))
                //Convertimos la cookie a tipo String
                        .map(Cookie::getValue)
                                .findAny();
        if (cookieOptional.isPresent()) {
            resp.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = resp.getWriter()) {
                //Creamos la plantilla html
                out.println("<!DOCTYPE html>");

                out.println("<html>");

                out.println("<head>");
                out.println("<title> Login" + cookieOptional.get() + " </title>");
                out.println("</head>");

                out.println("<body>");
                out.println("<h1> login </h1>");
                //el cookieOptional.Get() significa que se escribe el valor de la cookie
                //Si tiene datos se muestra
                out.println("Bienvenido a mi sistema" + cookieOptional.get() + "Has iniciado sesion");
                out.println("</body>");

                out.println("</html>");
            }
        } else {
            //si nada de eso se cumple se nos re dirige al login
            getServletContext().getRequestDispatcher("/login.jsp").forward(req,resp);
        }
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("user");
        String password = req.getParameter("password");
        if(username.equals(USERNAME) && password.equals(PASSWORD)){
            resp.setContentType("text/html;charset=UTF-8");
            Cookie cookie = new Cookie("username", username);
            resp.addCookie(cookie);
            try (PrintWriter out = resp.getWriter()) {
                out.println("<!DOCTYPE html>");

                out.println("<html>");

                out.println("<head>");
                out.println("<title> Login Correcto </title>");
                out.println("</head>");

                out.println("<body>");
                out.println("<h1>Bienvenido a mi aplicacion " + username + " Sesion con Exito!</h1>");
                out.println("<a href='" + req.getContextPath() + "/index.html'>Volver al Inicio</a>");
                out.println("</body>");

                out.println("</html>");
            }
            resp.sendRedirect(req.getContextPath() + "/index.html");
        }else {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Lo sentimos no tiene acceso o revise las credenciales");
        }
    }
}
