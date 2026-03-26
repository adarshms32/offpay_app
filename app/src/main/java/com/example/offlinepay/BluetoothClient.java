package com.example.offlinepay;

import android.bluetooth.*;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;

public class BluetoothClient {

    private static final UUID APP_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    public static boolean send(int amount) {
        try {
            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            Set<BluetoothDevice> devices = adapter.getBondedDevices();
            if (devices.isEmpty()) return false;

            BluetoothDevice device = devices.iterator().next();
            BluetoothSocket socket =
                    device.createRfcommSocketToServiceRecord(APP_UUID);

            socket.connect();
            OutputStream out = socket.getOutputStream();
            out.write(String.valueOf(amount).getBytes());
            socket.close();
            return true;

        } catch (Exception e) {
            return false;
        }
    }
}
