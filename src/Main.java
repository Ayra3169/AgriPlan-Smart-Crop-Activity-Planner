
import server.Server;

public class Main {

    public static void main(String[] args) {

        try {
            Server server = new Server();
            server.start();
        } catch (Exception e) {
            System.out.println("Error starting project: "
                    + e.getMessage());
        }
    }
}

