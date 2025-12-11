package com.example.formulario;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "AppDatabase.db";
    private static final int DATABASE_VERSION = 2; // Cambia de 1 a 2

    // Tabla de usuarios
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";

    // Tabla de registros
    private static final String TABLE_RECORDS = "records";
    private static final String COLUMN_RECORD_ID = "record_id";
    private static final String COLUMN_RECORD_TEXT = "record_text";
    private static final String COLUMN_RECORD_USER = "user";
    private static final String COLUMN_CREATED_AT = "created_at";

    // SQL para crear tablas
    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + "("
                    + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_USERNAME + " TEXT UNIQUE,"
                    + COLUMN_PASSWORD + " TEXT"
                    + ")";

    private static final String CREATE_TABLE_RECORDS =
            "CREATE TABLE " + TABLE_RECORDS + "("
                    + COLUMN_RECORD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_RECORD_TEXT + " TEXT,"
                    + COLUMN_RECORD_USER + " TEXT,"
                    + COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                    + "completed INTEGER DEFAULT 0"  // 0 = no completada, 1 = completada
                    + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_RECORDS);
        insertDefaultUser(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Agregar la columna 'completed' si no existe
            db.execSQL("ALTER TABLE " + TABLE_RECORDS + " ADD COLUMN completed INTEGER DEFAULT 0");
        }
    }

    private void insertDefaultUser(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, "usuario");
        values.put(COLUMN_PASSWORD, "123456");
        db.insert(TABLE_USERS, null, values);
    }

    public boolean checkUserCredentials(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();

        return count > 0;
    }

    public boolean insertRecord(String recordText, String user) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_RECORD_TEXT, recordText);
        values.put(COLUMN_RECORD_USER, user);

        long result = db.insert(TABLE_RECORDS, null, values);
        return result != -1;
    }

    public boolean deleteRecord(int recordId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_RECORDS,
                COLUMN_RECORD_ID + " = ?",
                new String[]{String.valueOf(recordId)});
        return rowsAffected > 0;
    }

    public Cursor getAllRecords() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_RECORDS,
                null, null, null, null, null,
                COLUMN_CREATED_AT + " DESC");
    }

    public boolean markRecordAsCompleted(int recordId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("completed", 1); // 1 = completada

        int rowsAffected = db.update(TABLE_RECORDS, values,
                COLUMN_RECORD_ID + " = ?", new String[]{String.valueOf(recordId)});
        return rowsAffected > 0;
    }

    public boolean markRecordAsPending(int recordId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("completed", 0); // 0 = pendiente

        int rowsAffected = db.update(TABLE_RECORDS, values,
                COLUMN_RECORD_ID + " = ?", new String[]{String.valueOf(recordId)});
        return rowsAffected > 0;
    }


    public boolean isRecordCompleted(int recordId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECORDS,
                new String[]{"completed"},
                COLUMN_RECORD_ID + " = ?",
                new String[]{String.valueOf(recordId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int completed = cursor.getInt(cursor.getColumnIndexOrThrow("completed"));
            cursor.close();
            return completed == 1;
        }

        if (cursor != null) {
            cursor.close();
        }
        return false;
    }

    // Método para verificar si la BD existe y mostrar información
    public void checkDatabaseExists(Context context) {
        File dbFile = context.getDatabasePath(DATABASE_NAME);
        Log.d("DATABASE_PATH", "Ruta de la BD: " + dbFile.getAbsolutePath());
        Log.d("DATABASE_EXISTS", "¿Existe la BD? " + dbFile.exists());

        if (dbFile.exists()) {
            Log.d("DATABASE_SIZE", "Tamaño: " + dbFile.length() + " bytes");
        } else {
            Log.d("DATABASE", "La BD aún no se ha creado");
        }

        // Listar todas las bases de datos de la app
        String[] databaseList = context.databaseList();
        Log.d("DATABASE_LIST", "Bases de datos encontradas:");
        for (String dbName : databaseList) {
            Log.d("DATABASE_LIST", "- " + dbName);
        }
    }
}
