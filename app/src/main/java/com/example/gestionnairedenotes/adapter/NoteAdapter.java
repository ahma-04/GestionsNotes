package com.example.gestionnairedenotes.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestionnairedenotes.R;
import com.example.gestionnairedenotes.model.Note;

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private List<Note> listeNotes;
    private final OnNoteClickListener listener;

    public interface OnNoteClickListener {
        void onNoteClick(Note note);
        void onNoteDoubleClick(Note note);
        void onNoteLongClick(Note note);
    }

    public NoteAdapter(List<Note> listeNotes, OnNoteClickListener listener) {
        this.listeNotes = listeNotes;
        this.listener = listener;
    }

    public void mettreAJourListe(List<Note> nouvelleListe) {
        this.listeNotes = nouvelleListe;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = listeNotes.get(position);

        holder.tvTitre.setText(note.getTitre());
        holder.tvDate.setText(note.getDate());
        holder.itemView.setBackgroundColor(Color.parseColor(note.getCouleur()));
        holder.imgFavori.setVisibility(note.isFavori() ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            private static final long DOUBLE_CLICK_DELAI = 900;
            private long dernierClic = 0;

            @Override
            public void onClick(View v) {
                long maintenant = System.currentTimeMillis();
                if (maintenant - dernierClic < DOUBLE_CLICK_DELAI) {
                    listener.onNoteDoubleClick(note);
                } else {
                    listener.onNoteClick(note);
                }
                dernierClic = maintenant;
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            listener.onNoteLongClick(note);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listeNotes.size();
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitre, tvDate;
        ImageView imgFavori;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitre = itemView.findViewById(R.id.tvTitre);
            tvDate = itemView.findViewById(R.id.tvDate);
            imgFavori = itemView.findViewById(R.id.imgFavori);
        }
    }
}