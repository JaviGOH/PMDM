package com.example.listajaviergallegos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import android.content.Intent;
public class AdaptadorPlatos extends RecyclerView.Adapter<AdaptadorPlatos.ViewHolder> {
    // La lista de datos que va a pintar
    private final ArrayList<Plato> platos;
    public AdaptadorPlatos(ArrayList<Plato> platos) {
        this.platos = platos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View fila = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.fila_plato, parent, false);
        return new ViewHolder(fila);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Plato plato = platos.get(position);
        holder.tvReceta.setText(plato.getReceta());
        holder.tvTipo.setText(plato.getTipo());
        //Cambio setImageResource por Glide
        Glide.with(holder.itemView)
                .load(plato.getImagen())
                .into(holder.ivImagen);

        // Sustituimos el toast por DetalleActivity. Al tocar la fila, abrimos el detalle enviando su ID
        holder.itemView.setOnClickListener(v -> {
            //Intent: permite abrir otra pantalla. DetalleActivity.class: indica qué pantalla queremos abrir
            Intent intent = new Intent(v.getContext(), DetalleActivity.class);
            //putExtra(): envía el id de la receta seleccionada
            intent.putExtra(DetalleActivity.EXTRA_ID, plato.getId());
            //startActivity(): inicia la nueva pantalla
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return platos.size();
    }

    // El ViewHolder guarda las vistas de UNA fila
    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImagen;
        TextView tvReceta;
        TextView tvTipo;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.ivImagen);
            tvReceta = itemView.findViewById(R.id.tvReceta);
            tvTipo = itemView.findViewById(R.id.tvTipo);
        }
    }
}
