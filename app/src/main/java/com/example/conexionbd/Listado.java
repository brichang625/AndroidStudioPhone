package com.example.conexionbd;

import android.app.Activity;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;
import android.os.Bundle;
import android.view.View;
import android.widget.TableLayout;
import android.widget.TextView;
import java.util.ArrayList;

public class Listado extends Activity {
    // La foto usa AppCompatActivity; esta versión conserva Activity del SDK.
    private final String[] cabecera = {"Id", "Nombre", "Apellido"};
    private final ArrayList<String[]> datos = new ArrayList<>();
    private FeedReaderDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listado);
        dbHelper = new FeedReaderDbHelper(this);
        TableLayout tblistado = findViewById(R.id.tbllistado);
        TextView txtvacio = findViewById(R.id.txtvacio);

        TraerDatos();

        if (datos.isEmpty()) {
            txtvacio.setVisibility(View.VISIBLE);
        } else {
            DynamicTable creaTabla = new DynamicTable(tblistado, this);
            creaTabla.setCabecera(cabecera);
            creaTabla.setDatos(datos);
            creaTabla.crearCabecera();
            creaTabla.crearFilas();
        }
        // Conservado de nuestra implementación.
        findViewById(R.id.btnregresar).setOnClickListener(v -> finish());
    }

    /** Lee todas las filas de la tabla, ordenadas por apellido, y las guarda en "datos". */
    private void TraerDatos() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {
                BaseColumns._ID,
                FeedReaderContract.FeedEntry.column1,
                FeedReaderContract.FeedEntry.column2
        };
        String sortOrder = FeedReaderContract.FeedEntry.column2 + " ASC";
        try (Cursor cursor = db.query(
                FeedReaderContract.FeedEntry.nameTable, // tabla
                projection, // columnas a devolver
                null, // sin WHERE: todas las filas
                null, // sin argumentos de selección
                null, // GROUP BY
                null, // HAVING
                sortOrder // ORDER BY apellido ASC
        )) {
            while (cursor.moveToNext()) {
                String[] fila = new String[3];
                fila[0] = String.valueOf(cursor.getLong(
                        cursor.getColumnIndexOrThrow(FeedReaderContract.FeedEntry._ID)));
                fila[1] = cursor.getString(
                        cursor.getColumnIndexOrThrow(FeedReaderContract.FeedEntry.column1));
                fila[2] = cursor.getString(
                        cursor.getColumnIndexOrThrow(FeedReaderContract.FeedEntry.column2));
                datos.add(fila);
            }
        }
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
