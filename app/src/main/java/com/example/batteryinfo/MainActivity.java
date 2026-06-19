package com.example.batteryinfo;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.progressindicator.CircularProgressIndicator;

public class MainActivity extends AppCompatActivity {

    TextView batteryLevelTv, batteryVoltageTv, temperature_tv, cycle_count_tv;
    Button notification;
    CircularProgressIndicator progress_bar;



    String channel_Id = "battery_info_channel";

    private ActivityResultLauncher<String> notification_launcher;

    BroadcastReceiver batterybroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
            batteryLevelTv.setText(level + "%");
            progress_bar.setProgress(level, true);

        }
    };

    BroadcastReceiver cyclebroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int cycle_count = intent.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT,0);

            cycle_count_tv.setText(String.valueOf(cycle_count));

        }
    };



    BroadcastReceiver voltagebroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0);
            double voltage_convert = voltage / 1000.0;
            batteryVoltageTv.setText(String.valueOf(voltage_convert));
        }
    };

    BroadcastReceiver temperaturebroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,0);
            double celsius = temp/10.0;
            temperature_tv.setText(celsius+ "°C" );
        }
    };

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        batteryLevelTv = findViewById(R.id.batteryLevelTv);
        progress_bar = findViewById(R.id.progress_bar);
        batteryVoltageTv = findViewById(R.id.batteryVoltageTv);
        notification = findViewById(R.id.notification);
        temperature_tv = findViewById(R.id.temperatureTv);
        cycle_count_tv = findViewById(R.id.Cycle_CountTv);


        notification_launcher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                new ActivityResultCallback<Boolean>() {
                    @Override
                    public void onActivityResult(Boolean isGranted) {
                        if (isGranted) {
                            showNotification();
                        } else {
                            Toast.makeText(MainActivity.this, "Permission Denied", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        notification.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                        showNotification();
                    } else {
                        notification_launcher.launch(Manifest.permission.POST_NOTIFICATIONS);
                    }
                } else {
                    showNotification();
                }
            }
        });

        registerReceiver(batterybroadcastReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        registerReceiver(voltagebroadcastReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        registerReceiver(temperaturebroadcastReceiver,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        registerReceiver(cyclebroadcastReceiver,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    private void showNotification() {
        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel notificationChannel = new NotificationChannel(channel_Id, "Battery Status", NotificationManager.IMPORTANCE_HIGH);
            notificationChannel.setDescription("Channel for battery information");
            notificationManager.createNotificationChannel(notificationChannel);
        }

        int current_progress = progress_bar.getProgress();

        Bitmap large_icon = BitmapFactory.decodeResource(getResources(),R.drawable.icon_battery);


        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channel_Id)
                .setSmallIcon(R.drawable.battery_transparent)
                .setLargeIcon(large_icon)
                .setContentTitle("Battery Info")
                .setContentText("Battery Charged:  "+current_progress+"%")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setProgress(100,progress_bar.getProgress(),false);

        notificationManager.notify(1, builder.build());
    }

    @Override
    protected void onDestroy() {
        unregisterReceiver(cyclebroadcastReceiver);
        unregisterReceiver(temperaturebroadcastReceiver);
        unregisterReceiver(batterybroadcastReceiver);
        unregisterReceiver(voltagebroadcastReceiver);
    }
}
