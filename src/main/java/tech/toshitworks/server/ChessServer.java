package tech.toshitworks.server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ChessServer {

    public static final int    PORT         = 1099;
    public static final String SERVICE_NAME = "ChessService";

    public static void main(String[] args) {
        try {
            // Create RMI registry on port 1099
            Registry registry = LocateRegistry.createRegistry(PORT);

            // Create and bind service implementation
            ChessServiceImpl service = new ChessServiceImpl();
            registry.rebind(SERVICE_NAME, service);

            System.out.println("╔══════════════════════════════════╗");
            System.out.println("║     Chess RMI Server Started     ║");
            System.out.println("║     Port : " + PORT + "                  ║");
            System.out.println("║     Waiting for players...       ║");
            System.out.println("╚══════════════════════════════════╝");

        } catch (Exception e) {
            System.err.println("[Server] Failed to start: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

