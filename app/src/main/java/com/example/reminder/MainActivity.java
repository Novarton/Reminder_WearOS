package com.example.reminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.ImageButton;
import android.content.pm.PackageManager;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {
    private EditText edtTitulo;
    private TimePicker timePicker;
    private ImageButton btnGuardar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtTitulo = findViewById(R.id.edtTitulo);
        timePicker = findViewById(R.id.timePicker);
        btnGuardar = findViewById(R.id.btnGuardar);
        timePicker.setIs24HourView(true);

        findViewById(R.id.btnRecordatorios).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RecordatoriosActivity.class);
            startActivity(intent);
        });


        // Verificar permiso de alarmas exactas (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (!alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }

        // Verificar permiso de notificaciones (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        createNotificationChannel();

        btnGuardar.setOnClickListener(v -> {
            String titulo = edtTitulo.getText().toString().trim();

            if (titulo.isEmpty()) {
                Toast.makeText(this, "Escribe un título antes de guardar", Toast.LENGTH_SHORT).show();
                return;
            }

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, timePicker.getHour());
            calendar.set(Calendar.MINUTE, timePicker.getMinute());
            calendar.set(Calendar.SECOND, 0);

            Intent intent = new Intent(this, ReminderReceiver.class);
            intent.putExtra("titulo", titulo);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);

            // Confirmación al usuario
            Toast.makeText(this, "Recordatorio guardado", Toast.LENGTH_SHORT).show();

            // Guardar en SharedPreferences
            SharedPreferences prefs = getSharedPreferences("recordatorios", MODE_PRIVATE);
            String json = prefs.getString("lista", "[]");

            try {
                JSONArray array = new JSONArray(json);
                array.put(titulo + " - " + timePicker.getHour() + ":" + timePicker.getMinute());
                prefs.edit().putString("lista", array.toString()).apply();
            } catch (JSONException e) {
                e.printStackTrace();
            }

            // Limpiar input
            edtTitulo.setText("");
        });

    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "RecordatoriosChannel";
            String description = "Canal de recordatorios";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("recordatorioChannel", name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permiso concedido
            } else {
                Toast.makeText(this, "Se necesitan permisos para que la aplicación funcione", Toast.LENGTH_LONG).show();
                finish(); // cerrar la app
            }
        }
    }
}
