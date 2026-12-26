package com.hospital.web;
import com.hospital.util.ConfigLoader;
import com.hospital.web.servlet.*;
import jakarta.servlet.DispatcherType;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.ContextHandler;
import org.eclipse.jetty.server.handler.HandlerList;
import org.eclipse.jetty.server.handler.ResourceHandler;
import org.eclipse.jetty.servlet.DefaultServlet;
import org.eclipse.jetty.servlet.FilterHolder;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.util.resource.Resource;
import java.util.EnumSet;
/**
 * Embedded web server — classic modern UI that talks to the RMI backend.
 * Start RMIServer first, then run this on port 8080.
 */
public class WebServer {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(ConfigLoader.get("web.port", "8080"));
        Server server = new Server(new java.net.InetSocketAddress("127.0.0.1", port));
        ContextHandler staticContext = new ContextHandler("/static");
        ResourceHandler resourceHandler = new ResourceHandler();
        resourceHandler.setBaseResource(Resource.newClassPathResource("/static"));
        resourceHandler.setDirectoriesListed(false);
        staticContext.setHandler(resourceHandler);
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        context.setBaseResource(Resource.newClassPathResource("/"));
        ServletHolder staticServlet = new ServletHolder("static", DefaultServlet.class);
        staticServlet.setInitParameter("dirAllowed", "false");
        context.addServlet(staticServlet, "/static/*");
        context.addServlet(new ServletHolder(LoginServlet.class), "/login");
        context.addServlet(new ServletHolder(RegisterServlet.class), "/register");
        context.addServlet(new ServletHolder(LogoutServlet.class), "/logout");
        context.addServlet(new ServletHolder(DashboardServlet.class), "/dashboard");
        context.addServlet(new ServletHolder(PatientServlet.class), "/patients");
        context.addServlet(new ServletHolder(DoctorServlet.class), "/doctors");
        context.addServlet(new ServletHolder(AppointmentServlet.class), "/appointments");
        context.addServlet(new ServletHolder(MedicalRecordServlet.class), "/records");
        context.addServlet(new ServletHolder(BillingServlet.class), "/billing");
        context.addServlet(new ServletHolder(RoomServlet.class), "/rooms");
        context.addServlet(new ServletHolder(UserServlet.class), "/users");
        context.addServlet(new ServletHolder(DoctorPortalServlet.class), "/doctor/portal");
        context.addServlet(new ServletHolder(PatientPortalServlet.class), "/patient/portal");
        context.addServlet(new ServletHolder(new jakarta.servlet.http.HttpServlet() {
            @Override
            protected void doGet(jakarta.servlet.http.HttpServletRequest req,
                                 jakarta.servlet.http.HttpServletResponse resp) throws java.io.IOException {
                jakarta.servlet.http.HttpSession session = req.getSession(false);
                com.hospital.model.User u = (session != null) ? (com.hospital.model.User) session.getAttribute("user") : null;
                if (u != null) {
                    if (u.getRole() == com.hospital.model.User.Role.DOCTOR) {
                        resp.sendRedirect(req.getContextPath() + "/doctor/portal");
                        return;
                    } else if (u.getRole() == com.hospital.model.User.Role.PATIENT) {
                        resp.sendRedirect(req.getContextPath() + "/patient/portal");
                        return;
                    }
                }
                resp.sendRedirect(req.getContextPath() + "/dashboard");
            }
        }), "/");
        FilterHolder authFilter = new FilterHolder(AuthFilter.class);
        context.addFilter(authFilter, "/*", EnumSet.of(DispatcherType.REQUEST));
        HandlerList handlers = new HandlerList();
        handlers.setHandlers(new Handler[] { staticContext, context });
        server.setHandler(handlers);
        server.setHandler(context);
        server.start();
        System.out.println("Hospital Web UI running at http://localhost:" + port);
        server.join();
    }
}