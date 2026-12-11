package com.example.listajaviergallegos;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import android.util.Log;
import android.widget.Toast;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import android.widget.ProgressBar;
import android.view.View;
import com.google.android.material.progressindicator.CircularProgressIndicator;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1 Configurar la lista de recetas
        ArrayList<Plato> platos = new ArrayList<>();

        RecyclerView rvLista = findViewById(R.id.rvLista);
        rvLista.setLayoutManager(new LinearLayoutManager(this));
        rvLista.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        AdaptadorPlatos adaptador = new AdaptadorPlatos(platos);
        rvLista.setAdapter(adaptador);

// 2 Configurar el indicador de carga
        CircularProgressIndicator progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE);

// 3 Crear la petición a la API
        String url = "http://10.0.2.2/api/listar.php";

        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                respuesta -> {
                    progressBar.setVisibility(View.GONE);

                    try {
                        for (int i = 0; i < respuesta.length(); i++) {
                            JSONObject objeto = respuesta.getJSONObject(i);

                            platos.add(new Plato(
                                    //Añado el getter del id
                                    objeto.getInt("id"),
                                    objeto.getString("receta"),
                                    objeto.getString("tipo"),
                                    objeto.getString("imagen")
                            ));
                        }

                        adaptador.notifyDataSetChanged();

                    } catch (JSONException e) {
                        Log.e("MainActivity", "Error al procesar recetas", e);
                        Toast.makeText(this, "Error al leer las recetas",
                                Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(this, "Error de conexión con el servidor",
                            Toast.LENGTH_LONG).show();

                    Log.e("MainActivity", "Error Volley", error);
                }
        );

// 4 Enviar la petición
        RequestQueue cola = Volley.newRequestQueue(this);
        cola.add(peticion);

    }
    //Nuestro metodo leerRaw
    private String leerRaw(int idRecurso) throws IOException {
        try (InputStream entrada = getResources().openRawResource(idRecurso);
             BufferedReader lector = new BufferedReader(
                     new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            StringBuilder texto = new StringBuilder();
            String linea;
            while ((linea = lector.readLine()) != null) {
                texto.append(linea).append('\n');
            }
            return texto.toString();
        }
    }
}