package com.example.offlinepay;

import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;

public class WifiClient {

    // Wi-Fi Direct default group owner IP
    private static final String HOST = "192.168.49.1";

    public static boolean send(int amount) {
        try {
            Socket socket = new Socket(
                    InetAddress.getByName(HOST), 8888);

            OutputStream out = socket.getOutputStream();
            out.write(String.valueOf(amount).getBytes());
            out.flush();

            socket.close();
            return true;

        } catch (Exception e) {
            return false;
        }
    }
}