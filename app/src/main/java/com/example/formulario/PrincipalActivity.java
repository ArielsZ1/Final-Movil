package com.example.formulario;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PrincipalActivity extends AppCompatActivity {

    private TextView tvWelcome, tvUserInfo, tvRecords;
    private EditText etNewRecord;
    private Button btnSave;
    private DatabaseHelper dbHelper;
    private String currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_principal);

        initViews();
        dbHelper = new DatabaseHelper(this);
        Button btnManageTasks = findViewById(R.id.btnManageTasks);

        // FORZAR CREACIÓN DE BD
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Log.d("DATABASE", "Base de datos forzada a crearse");

        Intent intent = getIntent();
        currentUser = intent.getStringExtra("USERNAME");
        if (currentUser != null) {
            tvUserInfo.setText("Usuario: " + currentUser);
        }

        dbHelper.checkDatabaseExists(this);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveRecord();
            }
        });

        btnManageTasks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PrincipalActivity.this, ManageRecordsActivity.class);
                intent.putExtra("USERNAME", currentUser);  // Modificación realizada
                startActivity(intent);
            }
        });

        loadRecords();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvUserInfo = findViewById(R.id.tvUserInfo);
        tvRecords = findViewById(R.id.tvRecords);
        etNewRecord = findViewById(R.id.etNewRecord);
        btnSave = findViewById(R.id.btnSave);
    }

    private void saveRecord() {
        String recordText = etNewRecord.getText().toString().trim();

        if (recordText.isEmpty()) {
            Toast.makeText(this, "Por favor escribe algo para guardar", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isInserted = dbHelper.insertRecord(recordText, currentUser);

        if (isInserted) {
            Toast.makeText(this, "Tarea guardada exitosamente", Toast.LENGTH_SHORT).show();
            etNewRecord.setText("");
            loadRecords();
        } else {
            Toast.makeText(this, "Error al guardar el registro", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadRecords() {
        Cursor cursor = dbHelper.getAllRecords();
        StringBuilder recordsBuilder = new StringBuilder();

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                String record = cursor.getString(cursor.getColumnIndexOrThrow("record_text"));
                String user = cursor.getString(cursor.getColumnIndexOrThrow("user"));
                recordsBuilder.append("• ").append(record)
                        .append(" (").append(user).append(")\n\n");
            }
            tvRecords.setText(recordsBuilder.toString());
        } else {
            tvRecords.setText("No hay registros guardados");
        }

        if (cursor != null) {
            cursor.close();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
