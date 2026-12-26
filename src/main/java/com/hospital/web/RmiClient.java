package com.hospital.web;

import com.hospital.rmi.HospitalService;
import com.hospital.util.ConfigLoader;

import java.rmi.Naming;

public final class RmiClient {
    private static volatile HospitalService service;

    private RmiClient() {}

    public static HospitalService getService() {
        if (service == null) {
            synchronized (RmiClient.class) {
                if (service == null) {
                    service = lookupService();
                }
            }
        }
        return service;
    }

    public static synchronized void resetService() {
        service = null;
    }

    private static HospitalService lookupService() {
        try {
            String host = ConfigLoader.get("rmi.host", "localhost");
            int port = Integer.parseInt(ConfigLoader.get("rmi.port", "1099"));
            String name = ConfigLoader.get("rmi.service.name", "HospitalService");
            String url = String.format("rmi://%s:%d/%s", host, port, name);
            return (HospitalService) Naming.lookup(url);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot connect to RMI server. Start RMIServer first.", e);
        }
    }
}

