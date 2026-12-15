package com.example.wifiphisher;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ListView wifiList;
    private TextView statusText;
    private Button stopBtn;
    private List<String> networkNames = new ArrayList<>();
    private String currentTargetBSSID = "";
    private WifiMonitorService monitorService;

    private BroadcastReceiver passwordReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String password = intent.getStringExtra("PASSWORD");
            if (password != null) {
                statusText.setText("Password Captured: " + password);
                // Add to list view or toast
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        wifiList = findViewById(R.id.wifi_list);
        statusText = findViewById(R.id.status_text);
        stopBtn = findViewById(R.id.stop_btn);

        // Request Permissions
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);

        // Register Receiver
        registerReceiver(passwordReceiver, new IntentFilter("com.example.wifiphisher.NEW_PASSWORD"));

        // Start Service
        startService(new Intent(this, WifiMonitorService.class));

        // Populate List (Mocked for brevity, actual parsing goes in Service)
        populateList();

        // Stop Attack Listener
        stopBtn.setOnClickListener(v -> {
            stopService(new Intent(this, WifiMonitorService.class));
            statusText.setText("Attack Stopped.");
        });
    }

    private void populateList() {
        // Mock data for demonstration
        String[] networks = {"Home_WiFi_5G", "Starbucks_Guest", "Office_Network"};
        for(String n : networks) networkNames.add(n);
        
        android.widget.ArrayAdapter adapter = new android.widget.ArrayAdapter<>(this, R.layout.item_wifi, networkNames);
        wifiList.setAdapter(adapter);

        wifiList.setOnItemClickListener((parent, view, position, id) -> {
            String selectedSSID = networkNames.get(position);
            currentTargetBSSID = "AA:BB:CC:DD:EE:FF"; // Mock BSSID
            statusText.setText("Attacking: " + selectedSSID + "...");
            
            // Trigger attack
            if (monitorService != null) {
                 monitorService.startAttack(selectedSSID, currentTargetBSSID);
            } else {
                // Fallback if service isn't bound yet
                statusText.setText("Starting attack on " + selectedSSID);
            }
        });
    }
}
