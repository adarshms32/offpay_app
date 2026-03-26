package com.example.offlinepay;

import android.content.Context;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class WifiServer {

    public interface Callback {
        void onReceive(int amount);
    }

    public static void start(Context ctx, Callback cb) {
        new Thread(() -> {
            try {
                ServerSocket serverSocket = new ServerSocket(8888);
                Socket socket = serverSocket.accept();

                InputStream in = socket.getInputStream();
                byte[] buffer = new byte[128];
                int len = in.read(buffer);

                int amount = Integer.parseInt(new String(buffer, 0, len));
                cb.onReceive(amount);

                socket.close();
                serverSocket.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}