package com.example.iso8583simulator;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    SwitchServer server;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        server = new SwitchServer(this);
        server.start();

        new Thread(() -> {
            try {
                Thread.sleep(2000);
                PosTerminal pos = new PosTerminal(this);
                pos.sendSaleRequest();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
