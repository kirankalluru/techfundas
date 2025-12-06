import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SimpleHTTPServer {

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(8080);
        System.out.println("Server started on port 8080...");

        while (true) {
            Socket client = server.accept();
            handle(client);
        }
    }

    private static void handle(Socket client) {
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(client.getInputStream())
            );
            OutputStream out = client.getOutputStream();


            String line = in.readLine();
            System.out.println("Raw Request: " + line);

            if (line == null || line.isEmpty()) {
                client.close();
                return;
            }

            String[] parts = line.split(" ");
            String method = parts[0];
            String url    = parts[1];

            String responseBody;


            if (url.equals("/users") && method.equals("GET")) {
                responseBody = getUsersFromDB();   // talk to MySQL
            } else {
                responseBody = "Unknown route: " + method + " " + url;
            }


            String httpResponse =
                    "HTTP/1.1 200 OK\r\n" +
                            "Content-Type: text/plain\r\n" +
                            "Content-Length: " + responseBody.getBytes().length + "\r\n" +
                            "\r\n" +
                            responseBody;


            out.write(httpResponse.getBytes());
            out.flush();
            client.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static String getUsersFromDB() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DB.getConnection()) {
            String sql = "SELECT id, name FROM users";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                sb.append("id=")
                        .append(rs.getInt("id"))
                        .append(", name=")
                        .append(rs.getString("name"))
                        .append("\n");
            }

        } catch (Exception e) {
            return "DB Error: " + e.getMessage();
        }
        if (sb.length() == 0) {
            return "No users found";
        }
        return sb.toString();
    }
}


//good to go