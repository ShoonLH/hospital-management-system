package com.hospital.util;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.rmi.server.RMIServerSocketFactory;

public final class LoopbackServerSocketFactory implements RMIServerSocketFactory, Serializable {
    private static final long serialVersionUID = 1L;
    public static final LoopbackServerSocketFactory INSTANCE = new LoopbackServerSocketFactory();
    private LoopbackServerSocketFactory() {}
    public ServerSocket createServerSocket(int port) throws IOException {
        return new ServerSocket(port, 50, InetAddress.getByName("127.0.0.1"));
    }
    public boolean equals(Object other) { return other instanceof LoopbackServerSocketFactory; }
    public int hashCode() { return LoopbackServerSocketFactory.class.hashCode(); }
}
