package com.kuleshov.task4.controller;

import java.io.IOException;
import com.kuleshov.task4.command.Command;
import com.kuleshov.task4.command.CommandType;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;
import org.thymeleaf.web.servlet.IServletWebExchange;

@WebServlet(name = "mainController", urlPatterns = "/controller")
public class Controller extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(Controller.class);
    private static final String REDIRECT_PREFIX = "redirect:";
    private TemplateEngine templateEngine;


    @Override
    public void init() throws ServletException {
        try {
            this.templateEngine = (TemplateEngine) getServletContext().getAttribute("org.thymeleaf.TemplateEngine");
            if (this.templateEngine == null) {
                logger.fatal("Thymeleaf Template Engine is missing in ServletContext");
                throw new ServletException("Thymeleaf Template Engine not initialized");
            }
            logger.info("Main Controller successfully linked with Thymeleaf Engine from context.");
        } catch (Exception e) {
            logger.fatal("Failed to link Thymeleaf template engine to Controller", e);
            throw new ServletException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        processRequest(request, response);
    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String commandStr = request.getParameter("command");
            Command command = CommandType.define(commandStr);
            String routerPath = command.execute(request);

            if (routerPath != null && !routerPath.isBlank()) {
                if (routerPath.startsWith(REDIRECT_PREFIX)) {
                    String redirectUrl = routerPath.substring(REDIRECT_PREFIX.length());
                    response.sendRedirect(request.getContextPath() + "/" + redirectUrl);
                } else {
                    JakartaServletWebApplication application = JakartaServletWebApplication.buildApplication(getServletContext());
                    IServletWebExchange exchange = application.buildExchange(request, response);
                    WebContext context = new WebContext(exchange, exchange.getLocale());

                    java.util.Collections.list(request.getAttributeNames())
                            .forEach(name -> context.setVariable(name, request.getAttribute(name)));

                    HttpSession session = request.getSession(false);
                    if (session != null) {
                        java.util.Collections.list(session.getAttributeNames())
                                .forEach(name -> context.setVariable(name, session.getAttribute(name)));
                    }

                    response.setContentType("text/html;charset=UTF-8");
                    templateEngine.process(routerPath, context, response.getWriter());
                }
            } else {
                logger.warn("Empty page route received.");
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("Critical error inside main Controller component", e);
            try {
                JakartaServletWebApplication application = JakartaServletWebApplication.buildApplication(getServletContext());
                IServletWebExchange exchange = application.buildExchange(request, response);
                WebContext context = new WebContext(exchange, exchange.getLocale());
                context.setVariable("errorMessage", "Internal server error: " + e.getMessage());
                response.setContentType("text/html;charset=UTF-8");
                templateEngine.process("error", context, response.getWriter());
            } catch (Exception ex) {
                logger.fatal("Failed to render error page", ex);
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            }
        }
    }

    @Override
    public void destroy() {
        logger.info("Main Controller destroyed.");
    }
}
