package app;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

public class AuthenticationFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                         FilterChain chain) throws IOException, ServletException {
        
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        
        HttpSession session = req.getSession(false);
        String path = req.getRequestURI().substring(req.getContextPath().length());
        String method = req.getMethod();
        
        // Recursos públicos que no requieren autenticación
        String[] publicResources = {
            "/index.jsp", 
            "/LoginServlet",        // Servlet de login
            "/LogoutServlet",       // Servlet de logout
            "/css/", 
            "/js/", 
            "/img/",
            "/images/",
            "/assets/",
            "/resources/",  
            "/Inicio_Sesion.css"  
        };
        
        // Verificar si es un recurso público
        boolean isPublicResource = false;
        for (String resource : publicResources) {
            if (path.startsWith(resource) || path.equals(resource)) {
                isPublicResource = true;
                break;
            }
        }
        
        // EXCEPCIÓN IMPORTANTE: Permitir POST a LoginServlet sin verificación
        boolean isLoginPost = path.equals("/LoginServlet") && "POST".equalsIgnoreCase(method);
        
        // Verificar si el usuario está logueado
        boolean loggedIn = (session != null && session.getAttribute("user_id") != null);
        
        // DEBUG
        System.out.println("=== FILTER DEBUG ===");
        System.out.println("Path: " + path);
        System.out.println("Method: " + method);
        System.out.println("Logged in: " + loggedIn);
        System.out.println("Public resource: " + isPublicResource);
        System.out.println("Is Login POST: " + isLoginPost);
        
        // Permitir acceso si está logueado, es recurso público o es POST del login
        if (loggedIn || isPublicResource || isLoginPost) {
            System.out.println("Allowing access to: " + path);
            chain.doFilter(request, response);
        } else {
            System.out.println("Blocking access to: " + path);
            
            // Guardar la URL original para redirigir después del login
            String originalUrl = req.getRequestURI();
            if (req.getQueryString() != null) {
                originalUrl += "?" + req.getQueryString();
            }
            
            // Solo guardar la URL si no es ya una página de login
            if (!originalUrl.contains("index.jsp") && !originalUrl.contains("LoginServlet")) {
                if (session == null) {
                    session = req.getSession(true);
                }
                session.setAttribute("redirectAfterLogin", originalUrl);
                System.out.println("Saving redirect URL: " + originalUrl);
            }
            
            res.sendRedirect(req.getContextPath() + "/index.jsp");
        }
    }
    
    @Override
    public void init(FilterConfig fConfig) throws ServletException {
        System.out.println("AuthenticationFilter initialized");
    }
    
    @Override
    public void destroy() {}
}