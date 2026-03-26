package com.example.offlinepay;

import android.bluetooth.*;
import android.content.Context;
import java.io.InputStream;
import java.util.UUID;

public class BluetoothServer {

    private static final UUID APP_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    public static void receive(Context ctx) {
        new Thread(() -> {
            try {
                BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
                BluetoothServerSocket server =
                        adapter.listenUsingRfcommWithServiceRecord("OfflinePay", APP_UUID);

                BluetoothSocket socket = server.accept();
                InputStream in = socket.getInputStream();

                byte[] buffer = new byte[1024];
                int bytes = in.read(buffer);
                int amount = Integer.parseInt(new String(buffer, 0, bytes));

                int balance = ctx.getSharedPreferences("wallet",
                        Context.MODE_PRIVATE).getInt("balance", 1000);
                balance += amount;

                ctx.getSharedPreferences("wallet", Context.MODE_PRIVATE)
                        .edit().putInt("balance", balance).apply();

                socket.close();
                server.close();
            } catch (Exception ignored) {}
        }).start();
    }
}
