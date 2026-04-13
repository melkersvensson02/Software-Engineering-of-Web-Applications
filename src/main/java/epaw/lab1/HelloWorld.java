package epaw.lab1;

import epaw.lab1.util.DBManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/hello")
public class HelloWorld extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String errorMessages = (String) request.getAttribute("errorMessages");
        String successMessage = (String) request.getSession().getAttribute("successMessage");

        if(successMessage != null) {
            request.getSession().removeAttribute("successMessage");
        }

        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head><title>Users List</title>");
        out.println("<style>");
        out.println("body {");
        out.println("font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;");
        out.println("padding: 40px;");
        out.println("color: #333;");
        out.println("}");
        out.println("table {");
        out.println("width: 100%;");
        out.println("overflow-x: auto;");
        out.println("box-shadow: 0 4px 6px rgba(0,0,0,0.1);");
        out.println("border-radius: 8px;");
        out.println("border-collapse: collapse;");
        out.println("background: white;");
        out.println("}");
        out.println("th {");
        out.println("background-color: #f8f9fa;");
        out.println("font-weight: 600;");
        out.println("text-transform: uppercase;");
        out.println("font-size: 0.85rem;");
        out.println("letter-spacing: 0.5px;");
        out.println("}");
        out.println("th, td {");
        out.println("padding: 12px 15px;");
        out.println("text-align: left;");
        out.println("border: 1px solid #e0e0e0;");
        out.println("}");
        out.println("th{");
        out.println("background-color: #f8f9fa;");
        out.println("font-weight: 600;");
        out.println("text-transform: uppercase;");
        out.println("font-size: 0.85rem;");
        out.println("letter-spacing: 0.5px;");
        out.println("}");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Users from Database</h1>");
        out.println("<table border='1' >");
        out.println("<tr><th>ID</th><th>Name</th><th>Description</th></tr>");

        try (DBManager db = new DBManager()) {
            PreparedStatement stmt = db.prepareStatement("SELECT id, name, description FROM users");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String description = rs.getString("description");
                
                out.println("<tr>");
                out.println("<td>" + id + "</td>");
                out.println("<td>" + name + "</td>");
                out.println("<td>" + description + "</td>");
                out.println("</tr>");
            }
        } catch (Exception e) {
            out.println("<tr><td colspan='3'>Error: " + e.getMessage() + "</td></tr>");
            e.printStackTrace();
        }

        out.println("</table>");
        out.println("<h1>Add new user</h1>");
        out.println("<form action=" + request.getRequestURI() +" method='POST' >");
        out.println("<label for='name'>Nom:</label>");
        out.println("<input id='name' type='text' name='name' placeholder='username'/>");
        out.println("<label for='description'>Description:</label>");
        out.println("<input id='description' type='text' name='description' placeholder='user description' />");
        out.println("<input type='submit' value='Save' />");

        if (errorMessages != null && !errorMessages.equals("")) {
            out.println("<p style='color:red;'>" + errorMessages + "</p>");
        }

        if (successMessage != null && !successMessage.equals("")) {
            out.println("<p style='color:green;'>" + successMessage + "</p>");
        }
        out.println("</form>");
        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
            
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        
        StringBuilder errorMessages = new StringBuilder();

        if (name == null || name.trim().equals("")) {
            errorMessages.append("Name is required and it should not be blank. \n");
        }

        if (description == null || description.trim().equals("")) {
            errorMessages.append("Description is required and it should not be blank. \n");
        }

        if (errorMessages.length() > 0) {
            request.setAttribute("errorMessages", errorMessages.toString());
            doGet(request, response);
            return;
        }

        name = name.trim();
        description = description.trim();

        try (DBManager db = new DBManager()) {
            PreparedStatement stmt = db.prepareStatement(
                "INSERT INTO users(name, description) VALUES(?, ?)"
            );
            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.executeUpdate();
            
            request.getSession().setAttribute("successMessage", "User added successfully.");
            response.sendRedirect(request.getRequestURI());
            return;
        } catch (Exception e) {
            request.setAttribute("errorMessages", "Database statement error " + e.getMessage());
            e.printStackTrace();
            doGet(request, response);
        }
    }
}