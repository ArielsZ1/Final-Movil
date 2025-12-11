package com.example.formulario;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class ManageRecordsActivity extends AppCompatActivity {

    private ListView listViewRecords;
    private Spinner spinnerFilter;
    private Button btnFilter; // elimino los botones no usados
    private DatabaseHelper dbHelper;
    private ArrayList<Integer> recordIds;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> recordsList;
    private int selectedRecordId = -1;
    private String currentUser; // Variable para guardar el usuario actual

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_records);

        initViews();
        dbHelper = new DatabaseHelper(this);
        recordIds = new ArrayList<>();
        recordsList = new ArrayList<>();

        // Obtener el usuario actual del Intent
        currentUser = getIntent().getStringExtra("CURRENT_USER");

        setupSpinner(); // Configurar spinner primero
        loadAllRecords(); // Cargar registros con el filtro inicial

        listViewRecords.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectedRecordId = recordIds.get(position);
                String selectedRecord = recordsList.get(position);
                showRecordOptions(selectedRecord);
            }
        });

        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyFilter();
            }
        });
    }

    private void initViews() {
        listViewRecords = findViewById(R.id.listViewRecords);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        btnFilter = findViewById(R.id.btnFilter);
    }

    private void loadAllRecords() {
        // Inicializar con el filtro por defecto del spinner
        applyFilter();
    }

    private void setupSpinner() {
        // Me aseguro de que los valores en R.array.filter_options coincidan con el código
        ArrayAdapter<CharSequence> filterAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.filter_options,
                android.R.layout.simple_spinner_item
        );
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);
    }

    private void applyFilter() {
        String filter = spinnerFilter.getSelectedItem().toString();
        recordsList.clear();
        recordIds.clear();

        Cursor cursor = dbHelper.getAllRecords();

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("record_id"));
                String text = cursor.getString(cursor.getColumnIndexOrThrow("record_text"));
                String user = cursor.getString(cursor.getColumnIndexOrThrow("user"));
                int completed = cursor.getInt(cursor.getColumnIndexOrThrow("completed"));
                boolean isCompleted = (completed == 1);

                String status = isCompleted ? "[✓ COMPLETADA] " : "";

                if (filter.equals("Todas las tareas")) {
                    // Mostrar TODAS las tareas
                    recordIds.add(id);
                    recordsList.add(status + "ID: " + id + " - " + text + "\nUsuario: " + user);
                } else if (filter.equals("Tareas completadas") && isCompleted) {
                    // Mostrar solo tareas COMPLETADAS
                    recordIds.add(id);
                    recordsList.add(status + "ID: " + id + " - " + text + "\nUsuario: " + user);
                } else if (filter.equals("Tareas pendientes") && !isCompleted) {
                    // Mostrar solo tareas PENDIENTES
                    recordIds.add(id);
                    recordsList.add(status + "ID: " + id + " - " + text + "\nUsuario: " + user);
                }
            }
            cursor.close();
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        } else {
            adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_list_item_1, recordsList);
            listViewRecords.setAdapter(adapter);
        }

        // Si no hay tareas con ese filtro, mostrar mensaje
        if (recordsList.isEmpty()) {
            Toast.makeText(this, "No hay tareas con ese filtro", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRecordOptions(final String recordText) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Opciones para la tarea");
        builder.setMessage(recordText);

        // Verificar si la tarea ya está completada
        boolean isCompleted = dbHelper.isRecordCompleted(selectedRecordId);

        if (isCompleted) {
            builder.setPositiveButton("Marcar como pendiente", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    markAsPending();
                }
            });
        } else {
            builder.setPositiveButton("Marcar como completada", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    markAsCompleted();
                }
            });
        }

        builder.setNeutralButton("Eliminar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteRecord();
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void deleteRecord() {
        if (selectedRecordId != -1) {
            boolean isDeleted = dbHelper.deleteRecord(selectedRecordId);
            if (isDeleted) {
                Toast.makeText(this, "Tarea eliminada", Toast.LENGTH_SHORT).show();
                applyFilter();
            } else {
                Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void markAsCompleted() {
        if (selectedRecordId != -1) {
            boolean isUpdated = dbHelper.markRecordAsCompleted(selectedRecordId);
            if (isUpdated) {
                Toast.makeText(this, "✓ Tarea marcada como completada", Toast.LENGTH_SHORT).show();
                // Recargar los registros para mostrar el cambio
                applyFilter();
            } else {
                Toast.makeText(this, "Error al marcar como completada", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void markAsPending() {
        if (selectedRecordId != -1) {
            boolean isUpdated = dbHelper.markRecordAsPending(selectedRecordId);
            if (isUpdated) {
                Toast.makeText(this, "Tarea marcada como pendiente", Toast.LENGTH_SHORT).show();
                applyFilter(); // Recargar con el filtro actual
            } else {
                Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

