package com.example.lab1;

import java.io.*;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet(name = "welcome", value = "/welcome")
public class HelloServlet extends HttpServlet {
    private String message;

    public void init() {
        message = "Welcome to the page!";
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html");

        // Hello
        PrintWriter out = response.getWriter();
        out.println("<html><body>");
        out.println("<h1>" + message + "</h1>");

        out.println("<form action='controller' method='GET'>");
        out.println("<label for='pageOption'>Select one of the pages below:</label>");
        out.println("<select name='pageOption' id='pageOption'>");
        out.println("<option value='1'>Page1</option>");
        out.println("<option value='2'>Page2</option>");
        out.println("</select>");
        out.println("<input type='submit' value='To the page!'>");
        out.println("</form>");

        out.println("</body></html>");
    }

    public void destroy() {
    }
}