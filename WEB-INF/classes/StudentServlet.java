import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;
import java.sql.*;

@WebServlet("/StudentServlet")
public class StudentServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        resp.setContentType("application/json");
        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);
        if(session == null || session.getAttribute("teacherId") == null) {
            out.print("[]");
            return;
        }
        int teacherId = (int) session.getAttribute("teacherId");

        try (Connection conn = DBConnection.getConnection()) {
            if ("list".equals(action)) {
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM student WHERE teacher_id=?"
                );
                ps.setInt(1, teacherId);
                ResultSet rs = ps.executeQuery();

                StringBuilder json = new StringBuilder("[");
                while (rs.next()) {
                    long rollNo = rs.getLong("rollno");
                    String name = rs.getString("name");
                    json.append("{\"rollNo\":\"").append(rollNo)
                        .append("\",\"name\":\"").append(name).append("\"},");
                }
                if (json.length() > 1) json.setLength(json.length() - 1);
                json.append("]");
                out.print(json.toString());

            } else if ("delete".equals(action)) {
                long roll = Long.parseLong(req.getParameter("rollNo"));
                PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM student WHERE rollno=? AND teacher_id=?"
                );
                ps.setLong(1, roll);
                ps.setInt(2, teacherId);
                ps.executeUpdate();
                out.print("{\"status\":\"deleted\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        resp.setContentType("application/json");
        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);
        if(session == null || session.getAttribute("teacherId") == null) {
            out.print("{\"error\":\"Teacher not logged in\"}");
            return;
        }
        int teacherId = (int) session.getAttribute("teacherId");

        try (Connection conn = DBConnection.getConnection()) {
            long roll = Long.parseLong(req.getParameter("rollNo"));
            String name = req.getParameter("name");

            if ("add".equals(action)) {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO student(rollno, name, teacher_id) VALUES(?, ?, ?)"
                );
                ps.setLong(1, roll);
                ps.setString(2, name);
                ps.setInt(3, teacherId);
                ps.executeUpdate();
                out.print("{\"status\":\"added\"}");

            } else if ("update".equals(action)) {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE student SET name=? WHERE rollno=? AND teacher_id=?"
                );
                ps.setString(1, name);
                ps.setLong(2, roll);
                ps.setInt(3, teacherId);
                ps.executeUpdate();
                out.print("{\"status\":\"updated\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
