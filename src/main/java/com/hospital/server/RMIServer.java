package com.hospital.server;

import com.hospital.rmi.HospitalService;
import com.hospital.rmi.HospitalServiceImpl;
import com.hospital.util.ConfigLoader;
import com.hospital.util.DatabaseConnection;
import com.hospital.util.LoopbackServerSocketFactory;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * RMI Server - binds the hospital service to the registry.
 * Run this on the machine that hosts the database connection.
 */
public class RMIServer {

    public static void main(String[] args) {
        try {
            DatabaseConnection.testConnection();
            System.out.println("Database connection successful.");

            String host = "127.0.0.1";
            int port = Integer.parseInt(ConfigLoader.get("rmi.port", "1099"));
            String serviceName = ConfigLoader.get("rmi.service.name", "HospitalService");

            System.setProperty("java.rmi.server.hostname", host);

            Registry registry = LocateRegistry.createRegistry(port, null, LoopbackServerSocketFactory.INSTANCE);
            HospitalService service = new HospitalServiceImpl();
            String bindName = String.format("rmi://%s:%d/%s", host, port, serviceName);
            Naming.rebind(bindName, service);

            System.out.println("Hospital Management RMI Server started.");
            System.out.println("Service bound at: " + bindName);
            System.out.println("Press Ctrl+C to stop the server.");
        } catch (Exception e) {
            System.err.println("Server failed to start: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
