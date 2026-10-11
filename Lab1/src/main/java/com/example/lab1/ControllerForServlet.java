package com.example.lab1;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.logging.Logger;

import java.io.IOException;

@WebServlet(name ="controller", value = "/controller")
public class ControllerForServlet extends HttpServlet {

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        // Getting the wanted page from the reqest data
        String pageOption = request.getParameter("pageOption");

        // Now I have to log according to the homework, so I get the parameters from the request
        String HTTPmethod = request.getMethod();
        String IPadress = request.getRemoteAddr(); // The text under is the method description in IntelliJ.
        /*Returns the Internet Protocol (IP) of the remote end of the connection on which the request was received.
        By default this is either the address of the client or last proxy that sent the request.*/

        String UserAgent = request.getHeader("User-Agent"); // Educated guess that "user-agent" refers to user agent header

        String Languages = request.getHeader("Accept-Language");

        System.out.println("Info about the request: ");
        System.out.println("HTTP Method: " + HTTPmethod);
        System.out.println("IP Address: " + IPadress);
        System.out.println("User Agent Header: " + UserAgent);
        System.out.println("User Languages Header: " + Languages);
        System.out.println("Request parameter: " + pageOption +"\n");

        String pageToGoTo;

        // For the check of Desktop app I have used artificial intelligence to find out what the syntax is
        if (UserAgent != null && UserAgent.contains("DesktopApp")){
                response.setContentType("text/plain");
                response.getWriter().print("The page you want to access is : " + pageOption);
        } else {
            if (pageOption.equals("1")) {
                pageToGoTo = "/page1.html";
            } else {
                pageToGoTo = "/page2.html";
            }

            request.getRequestDispatcher(pageToGoTo).forward(request, response);
        }
    }

    public void destroy() {
    }
}
