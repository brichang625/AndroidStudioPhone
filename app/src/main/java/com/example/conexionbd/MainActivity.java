package com.example.conexionbd;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.provider.BaseColumns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends Activity {
    // La foto usa AppCompatActivity; conservamos Activity del SDK.
    private EditText txtid;
    private EditText txtnombre;
    private EditText txtapellido;
    private FeedReaderDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        txtid = findViewById(R.id.txtid);
        txtnombre = findViewById(R.id.txtnombre);
        txtapellido = findViewById(R.id.txtapellido);
        // El helper se crea cuando la Activity ya tiene un contexto valido
        dbHelper = new FeedReaderDbHelper(this);
        // Conexiones propias de los botones hasta recibir el XML original.
        findViewById(R.id.btnguardar).setOnClickListener(this::Guardar);
        findViewById(R.id.btnconsultar).setOnClickListener(this::Buscar);
        findViewById(R.id.btnmodificar).setOnClickListener(v -> modificar());
        findViewById(R.id.btneliminar).setOnClickListener(this::Eliminar);
        findViewById(R.id.btnlistado).setOnClickListener(this::Listar);
        findViewById(R.id.btnlimpiar).setOnClickListener(v -> limpiar());
    }

    private Long obtenerId() {
        try {
            long id = Long.parseLong(txtid.getText().toString().trim());
            if (id > 0) return id;
        } catch (NumberFormatException ignored) { }
        txtid.setError("Ingresa un ID válido mayor que cero");
        return null;
    }

    private ContentValues valores() {
        String nombre = txtnombre.getText().toString().trim();
        String apellido = txtapellido.getText().toString().trim();
        if (nombre.isEmpty()) { txtnombre.setError("Ingresa el nombre"); return null; }
        if (apellido.isEmpty()) { txtapellido.setError("Ingresa el apellido"); return null; }
        ContentValues valores = new ContentValues();
        valores.put(FeedReaderContract.FeedEntry.column1, nombre);
        valores.put(FeedReaderContract.FeedEntry.column2, apellido);
        return valores;
    }

    public void Listar(View vista) {
        startActivity(new Intent(this, Listado.class));
    }

    // ---------- CREATE ----------
    public void Guardar(View vista) {
        String nombre = txtnombre.getText().toString().trim();
        String apellido = txtapellido.getText().toString().trim();
        if (nombre.isEmpty() || apellido.isEmpty()) {
            mostrarMensaje("Ingrese nombre y apellido");
            return;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FeedReaderContract.FeedEntry.column1, nombre);
        values.put(FeedReaderContract.FeedEntry.column2, apellido);
        long newRowId = db.insert(FeedReaderContract.FeedEntry.nameTable, null, values);
        if (newRowId == -1) {
            mostrarMensaje("No se pudo guardar el registro");
        } else {
            txtid.setText(String.valueOf(newRowId));
            mostrarMensaje("Se guardó el registro con clave: " + newRowId);
        }
    }

    // ---------- READ ----------
    public void Buscar(View vista) {
        String id = leerId();
        if (id == null) return;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {
                BaseColumns._ID,
                FeedReaderContract.FeedEntry.column1,
                FeedReaderContract.FeedEntry.column2};
        String selection = FeedReaderContract.FeedEntry._ID + " = ?";
        String[] selectionArgs = {id};
        // try-with-resources cierra el Cursor automaticamente al terminar
        try (Cursor cursor = db.query(
                FeedReaderContract.FeedEntry.nameTable, // tabla
                projection, // columnas a devolver
                selection, // WHERE _id = ?
                selectionArgs, // valor del ?
                null, // GROUP BY
                null, // HAVING
                null // ORDER BY
        )) {
            if (cursor.moveToFirst()) {
                txtnombre.setText(cursor.getString(
                        cursor.getColumnIndexOrThrow(FeedReaderContract.FeedEntry.column1)));
                txtapellido.setText(cursor.getString(
                        cursor.getColumnIndexOrThrow(FeedReaderContract.FeedEntry.column2)));
            } else {
                txtnombre.setText("");
                txtapellido.setText("");
                mostrarMensaje("No existe un registro con Id " + id);
            }
        }
    }

    /** Devuelve el Id escrito, o null (y avisa) si el campo esta vacio. */
    private String leerId() {
        String id = txtid.getText().toString().trim();
        if (id.isEmpty()) {
            mostrarMensaje("Ingrese el Id del registro");
            return null;
        }
        return id;
    }

    // ---------- UPDATE (implementación propia) ----------
    private void modificar() {
        Long id = obtenerId();
        if (id == null) return;
        ContentValues valores = valores();
        if (valores == null) return;
        try {
            int filas = dbHelper.getWritableDatabase().update(FeedReaderContract.FeedEntry.nameTable,
                    valores, FeedReaderContract.FeedEntry._ID + " = ?", new String[]{String.valueOf(id)});
            mostrarMensaje(filas > 0 ? "Registro modificado" : "No existe un registro con ese ID");
        } catch (SQLiteException e) { mostrarMensaje("No se pudo modificar el registro"); }
    }

    // ---------- DELETE ----------
    public void Eliminar(View vista) {
        String id = leerId();
        if (id == null) return;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String selection = FeedReaderContract.FeedEntry._ID + " = ?";
        String[] selectionArgs = {id};
        int deletedRows = db.delete(FeedReaderContract.FeedEntry.nameTable, selection, selectionArgs);
        if (deletedRows > 0) {
            limpiarCampos();
        }
        mostrarMensaje("Se eliminó " + deletedRows + " registro(s)");
    }

    private void limpiarCampos() {
        txtid.setText("");
        txtnombre.setText("");
        txtapellido.setText("");
    }

    private void limpiar() {
        txtid.setText(""); txtnombre.setText(""); txtapellido.setText("");
        txtid.setError(null); txtnombre.setError(null); txtapellido.setError(null);
        txtnombre.requestFocus();
    }

    private void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) dbHelper.close();
        super.onDestroy();
    }
}
