package com.example.mislugares.presentacion;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.mislugares.Aplicacion;
import com.example.mislugares.R;
import com.example.mislugares.casos_uso.CasosUsoLugar;
import com.example.mislugares.datos.LugaresBD;
import com.example.mislugares.modelo.Lugar;
import com.example.mislugares.modelo.TipoLugar;

import androidx.appcompat.app.AppCompatActivity;

public class EdicionLugarActivity extends AppCompatActivity {
    private LugaresBD lugares;
    private AdaptadorLugaresBD adaptador;
    private CasosUsoLugar usoLugar;
    private int pos;
    private int _id;
    private Lugar lugar;

    private EditText nombre;
    private Spinner tipo;
    private EditText direccion;
    private EditText telefono;
    private EditText url;
    private EditText comentario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edicion_lugar);

        lugares = ((Aplicacion) getApplication()).lugares;
        adaptador = ((Aplicacion) getApplication()).adaptador;
        usoLugar = new CasosUsoLugar(this, null, lugares, adaptador);

        Bundle extras = getIntent().getExtras();
        if (extras == null) {
            Toast.makeText(this, "Error: no se recibieron datos", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        pos = extras.getInt("pos", -1);
        _id = extras.getInt("_id", -1);

        // Obtener el lugar de forma segura
        try {
            if (_id != -1) {
                lugar = lugares.elemento(_id);
            } else if (pos != -1) {
                lugar = adaptador.lugarPosicion(pos);
            } else {
                Toast.makeText(this, "Error: lugar no válido", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            if (lugar == null) {
                Toast.makeText(this, "Error: no se pudo cargar el lugar", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            actualizaVistas();
        } catch (Exception e) {
            Toast.makeText(this, "Error al cargar el lugar", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
            finish();
        }
    }

    public void actualizaVistas() {
        nombre = findViewById(R.id.nombre);
        nombre.setText(lugar.getNombre() != null ? lugar.getNombre() : "");

        direccion = findViewById(R.id.direccion);
        direccion.setText(lugar.getDireccion() != null ? lugar.getDireccion() : "");

        telefono = findViewById(R.id.telefono);
        // Manejar teléfono 0 como vacío
        telefono.setText(lugar.getTelefono() != 0 ? String.valueOf(lugar.getTelefono()) : "");

        url = findViewById(R.id.url);
        url.setText(lugar.getUrl() != null ? lugar.getUrl() : "");

        comentario = findViewById(R.id.comentario);
        comentario.setText(lugar.getComentario() != null ? lugar.getComentario() : "");

        tipo = findViewById(R.id.tipo);
        ArrayAdapter<String> adaptador = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, TipoLugar.getNombres());
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tipo.setAdapter(adaptador);

        if (lugar.getTipo() != null) {
            tipo.setSelection(lugar.getTipo().ordinal());
        } else {
            tipo.setSelection(0);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.edicion_lugar, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.accion_guardar) {
            return guardarLugar();
        } else if (itemId == R.id.accion_cancelar) {
            return cancelarEdicion();
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    private boolean guardarLugar() {
        try {
            // Validar nombre (campo obligatorio)
            String nombreTexto = nombre.getText().toString().trim();
            if (nombreTexto.isEmpty()) {
                Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
                nombre.requestFocus();
                return false;
            }

            lugar.setNombre(nombreTexto);
            lugar.setTipo(TipoLugar.values()[tipo.getSelectedItemPosition()]);
            lugar.setDireccion(direccion.getText().toString().trim());

            // Parsear teléfono de forma segura
            String telefonoTexto = telefono.getText().toString().trim();
            if (!telefonoTexto.isEmpty()) {
                try {
                    lugar.setTelefono(Integer.parseInt(telefonoTexto));
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Teléfono inválido", Toast.LENGTH_SHORT).show();
                    telefono.requestFocus();
                    return false;
                }
            } else {
                lugar.setTelefono(0);  // ← IMPORTANTE: guardar como 0 si está vacío
            }

            lugar.setUrl(url.getText().toString().trim());
            lugar.setComentario(comentario.getText().toString().trim());

            // Guardar el lugar
            if (_id == -1) {
                _id = adaptador.idPosicion(pos);
            }

            usoLugar.guardar(_id, lugar);
            Toast.makeText(this, "Lugar guardado", Toast.LENGTH_SHORT).show();
            finish();
            return true;

        } catch (Exception e) {
            Toast.makeText(this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
            return false;
        }
    }

    private boolean cancelarEdicion() {
        try {
            // Solo borrar si es un lugar nuevo que no se guardó
            if (_id != -1) {
                lugares.borrar(_id);
            }
            finish();
            return true;
        } catch (Exception e) {
            Toast.makeText(this, "Error al cancelar", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
            finish();
            return true;
        }
    }
}