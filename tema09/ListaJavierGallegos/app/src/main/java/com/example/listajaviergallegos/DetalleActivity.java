package com.example.listajaviergallegos;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.appcompat.app.ActionBar;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import android.net.Uri;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;

public class DetalleActivity extends AppCompatActivity {

    // Clave utilizada para recibir el ID de la receta desde la lista.
    public static final String EXTRA_ID = "extra_id";

    //Nuestros elementos visuales de la pantalla de detalle.
    private TextView tvRecetaDetalle;
    private TextView tvTipoDetalle;
    private ImageView ivImagenDetalle;

    // Elemento donde mostraré los mensajes de error.
    private TextView tvErrorDetalle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle);
        // Relaciono las variables java con los elementos del XML
        tvRecetaDetalle = findViewById(R.id.tvRecetaDetalle);
        tvTipoDetalle = findViewById(R.id.tvTipoDetalle);
        ivImagenDetalle = findViewById(R.id.ivImagenDetalle);
        tvErrorDetalle = findViewById(R.id.tvErrorDetalle);
        // Recupero el id de la receta que se ha seleccionado en la lista
        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        // Construyo la url incluyendo el id de la receta seleccionada
        String url = Uri.parse("http://10.0.2.2/api/ver.php").buildUpon()
                .appendQueryParameter("id", String.valueOf(id))
                .build().toString();
        // Creo una petición para obtener los datos de una receta.
        JsonObjectRequest peticion = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                respuesta -> {
                    try {
                        // Recupero los datos de la receta recibidos en formato JSON.
                        String receta = respuesta.getString("receta");
                        String tipo = respuesta.getString("tipo");
                        String imagen = respuesta.getString("imagen");

                        // Muestro el nombre y el tipo de receta en pantalla.
                        tvRecetaDetalle.setText(receta);
                        tvTipoDetalle.setText(tipo);

                        // Cargo la imagen de la receta utilizando Glide.
                        Glide.with(this)
                                .load(imagen)
                                .into(ivImagenDetalle);

                        // Actualizo el título de la barra superior con el nombre de la receta.
                        if (getSupportActionBar() != null) {
                            getSupportActionBar().setTitle(receta);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },

                error -> {

                    // Oculto los datos de la receta porque no se han podido cargar.
                    tvRecetaDetalle.setVisibility(View.GONE);
                    tvTipoDetalle.setVisibility(View.GONE);
                    ivImagenDetalle.setVisibility(View.GONE);

                    // Compruebo si el servidor ha devuelto un error 404.
                    if (error.networkResponse != null &&
                            error.networkResponse.statusCode == 404) {

                        tvErrorDetalle.setText(R.string.error_receta_no_existe);
                        tvErrorDetalle.setVisibility(View.VISIBLE);

                    } else {
                        // Si es otro error, informo de que no hay conexión.
                        tvErrorDetalle.setText(R.string.error_conexion_servidor);
                        tvErrorDetalle.setVisibility(View.VISIBLE);
                    }
                }

        );

        // Configuro la barra superior de la pantalla y activo la flecha para volver atrás.
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = getSupportActionBar();

        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        // Creo la cola de peticiones y añado la petición para ejecutarla.
        RequestQueue cola = Volley.newRequestQueue(this);
        cola.add(peticion);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    // Al pulsar la flecha de la barra cierro el detalle y vuelvo a la lista.
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}