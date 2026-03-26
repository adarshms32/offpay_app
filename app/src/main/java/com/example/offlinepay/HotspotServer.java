package com.example.offlinepay;

import android.os.Handler;
import android.os.Looper;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import org.json.JSONObject;

public class HotspotServer {

    private static ServerSocket serverSocket;
    private static boolean isRunning = false;

    public interface Callback {
        void onReceive(int amount, String senderAcc, String senderUpi);
    }

    public static void start(Callback cb) {
        if (isRunning) return;
        isRunning = true;
        
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(8888);
                while (isRunning) {
                    try (Socket socket = serverSocket.accept();
                         InputStream in = socket.getInputStream()) {
                        
                        byte[] buffer = new byte[1024];
                        int len = in.read(buffer);
                        if (len > 0) {
                            String data = new String(buffer, 0, len);
                            JSONObject json = new JSONObject(data);
                            
                            int amount = json.getInt("amount");
                            String accNo = json.optString("accNo", "Unknown");
                            String upiId = json.optString("upiId", "Unknown");
                            
                            new Handler(Looper.getMainLooper()).post(() -> 
                                cb.onReceive(amount, accNo, upiId)
                            );
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                stop();
            }
        }).start();
    }

    public static void stop() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
