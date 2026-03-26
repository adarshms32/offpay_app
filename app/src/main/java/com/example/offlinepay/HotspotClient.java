package com.example.offlinepay;

import android.content.Context;
import android.net.wifi.WifiManager;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import org.json.JSONObject;

public class HotspotClient {

    public static boolean send(int amount, Context ctx) {
        try {
            WifiManager wifiManager =
                    (WifiManager) ctx.getSystemService(Context.WIFI_SERVICE);

            int ipInt = wifiManager.getDhcpInfo().gateway;
            String gatewayIp =
                    (ipInt & 0xFF) + "." +
                            ((ipInt >> 8) & 0xFF) + "." +
                            ((ipInt >> 16) & 0xFF) + "." +
                            ((ipInt >> 24) & 0xFF);

            Socket socket = new Socket(
                    InetAddress.getByName(gatewayIp), 8888);

            String accNo = ctx.getSharedPreferences("wallet", Context.MODE_PRIVATE).getString("accNo", "0000");
            String upiId = ctx.getSharedPreferences("wallet", Context.MODE_PRIVATE).getString("upiId", "user@bank");

            JSONObject json = new JSONObject();
            json.put("amount", amount);
            json.put("accNo", accNo);
            json.put("upiId", upiId);

            OutputStream out = socket.getOutputStream();
            out.write(json.toString().getBytes());
            out.flush();

            socket.close();
            return true;

        } catch (Exception e) {
            return false;
        }
    }
}
