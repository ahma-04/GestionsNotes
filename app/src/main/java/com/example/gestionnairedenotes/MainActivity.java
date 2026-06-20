package com.example.gestionnairedenotes;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestionnairedenotes.adapter.NoteAdapter;
import com.example.gestionnairedenotes.database.NoteDatabaseHelper;
import com.example.gestionnairedenotes.model.Note;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private RecyclerView recyclerView;
    private NoteAdapter adapter;
    private NoteDatabaseHelper dbHelper;
    private TextView tvAucuneNote, btnFavoris, tvCompteur, btnTri;
    private EditText etRecherche;
    private LinearLayout paletteCouleurs;
    private FloatingActionButton fabAjouter;
    private ImageView btnModeSombre;
    private View layoutPrincipal;

    private boolean filtreActif = false;
    private boolean paletteVisible = false;
    private boolean modeSombreActif = false;
    private boolean triAscendant = true;

    private static final String COULEUR_VERT = "#219653";
    private static final String COULEUR_ROUGE = "#EB5757";
    private static final String COULEUR_BLEU = "#2F80ED";
    private static final String COULEUR_JAUNE = "#F2C94C";
    private static final String COULEUR_ORANGE = "#F2994A";
    private static final String COULEUR_GRIS = "#828282";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new NoteDatabaseHelper(this);
        initialiserVues();
        configurerRecyclerView();
        configurerRecherche();
        configurerBoutons();
        chargerNotes();
    }

    private void initialiserVues() {
        layoutPrincipal = findViewById(R.id.layoutPrincipal);
        recyclerView = findViewById(R.id.recyclerView);
        tvAucuneNote = findViewById(R.id.tvAucuneNote);
        etRecherche = findViewById(R.id.etRecherche);
        btnFavoris = findViewById(R.id.btnFavoris);
        paletteCouleurs = findViewById(R.id.paletteCouleurs);
        fabAjouter = findViewById(R.id.fabAjouter);
        tvCompteur = findViewById(R.id.tvCompteur);
        btnTri = findViewById(R.id.btnTri);
        btnModeSombre = findViewById(R.id.btnModeSombre);
    }

    private void configurerRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(dbHelper.obtenirToutesLesNotes(), this);
        recyclerView.setAdapter(adapter);
    }

    private void configurerRecherche() {
        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrerNotes(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void configurerBoutons() {
        btnFavoris.setOnClickListener(v -> {
            filtreActif = !filtreActif;
            btnFavoris.setAlpha(filtreActif ? 1.0f : 0.5f);
            chargerNotes();
        });

        btnTri.setOnClickListener(v -> {
            triAscendant = !triAscendant;
            btnTri.setText(triAscendant ? "↕ Trier A→Z" : "↕ Trier Z→A");
            chargerNotes();
        });

        btnModeSombre.setOnClickListener(v -> {
            modeSombreActif = !modeSombreActif;
            appliquerModeSombre();
        });

        fabAjouter.setOnClickListener(v -> {
            paletteVisible = !paletteVisible;
            paletteCouleurs.setVisibility(paletteVisible ? View.VISIBLE : View.GONE);
        });

        findViewById(R.id.couleurVert).setOnClickListener(v -> ouvrirCreation(COULEUR_VERT));
        findViewById(R.id.couleurRouge).setOnClickListener(v -> ouvrirCreation(COULEUR_ROUGE));
        findViewById(R.id.couleurBleu).setOnClickListener(v -> ouvrirCreation(COULEUR_BLEU));
        findViewById(R.id.couleurJaune).setOnClickListener(v -> ouvrirCreation(COULEUR_JAUNE));
        findViewById(R.id.couleurOrange).setOnClickListener(v -> ouvrirCreation(COULEUR_ORANGE));
        findViewById(R.id.couleurGris).setOnClickListener(v -> ouvrirCreation(COULEUR_GRIS));
    }

    private void ouvrirCreation(String couleur) {
        paletteCouleurs.setVisibility(View.GONE);
        paletteVisible = false;
        Intent intent = new Intent(this, NoteActivity.class);
        intent.putExtra("couleur", couleur);
        startActivity(intent);
    }

    private void appliquerModeSombre() {
        if (modeSombreActif) {
            layoutPrincipal.setBackgroundColor(0xFF121212);
            tvAucuneNote.setTextColor(0xFFFFFFFF);
            tvCompteur.setTextColor(0xFFAAAAAA);
            btnTri.setTextColor(0xFFAAAAAA);
            btnFavoris.setTextColor(0xFFAAAAAA);
            etRecherche.setTextColor(0xFFFFFFFF);
            etRecherche.setHintTextColor(0xFFAAAAAA);
        } else {
            layoutPrincipal.setBackgroundColor(0xFFFFFFFF);
            tvAucuneNote.setTextColor(0xFF828282);
            tvCompteur.setTextColor(0xFF828282);
            btnTri.setTextColor(0xFF828282);
            btnFavoris.setTextColor(0xFF000000);
            etRecherche.setTextColor(0xFF000000);
            etRecherche.setHintTextColor(0xFF828282);
        }
    }

    private void chargerNotes() {
        List<Note> notes = filtreActif
                ? dbHelper.obtenirNotesFavoris()
                : dbHelper.obtenirToutesLesNotes();

        if (triAscendant) {
            Collections.sort(notes, (a, b) ->
                    a.getTitre().compareToIgnoreCase(b.getTitre()));
        } else {
            Collections.sort(notes, (a, b) ->
                    b.getTitre().compareToIgnoreCase(a.getTitre()));
        }

        afficherNotes(notes);
    }

    private void filtrerNotes(String motCle) {
        List<Note> notes = motCle.isEmpty()
                ? dbHelper.obtenirToutesLesNotes()
                : dbHelper.rechercherNotes(motCle);
        afficherNotes(notes);
    }

    private void afficherNotes(List<Note> notes) {
        adapter.mettreAJourListe(notes);
        tvAucuneNote.setVisibility(notes.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(notes.isEmpty() ? View.GONE : View.VISIBLE);
        tvCompteur.setText(notes.size() + " note(s)");
    }

    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(this, NoteActivity.class);
        intent.putExtra("note_id", note.getId());
        intent.putExtra("titre", note.getTitre());
        intent.putExtra("contenu", note.getContenu());
        intent.putExtra("couleur", note.getCouleur());
        intent.putExtra("favori", note.isFavori());
        startActivity(intent);
    }

    @Override
    public void onNoteDoubleClick(Note note) {
        note.setFavori(!note.isFavori());
        dbHelper.modifierNote(note);
        chargerNotes();
        Toast.makeText(this,
                note.isFavori() ? "Ajouté aux favoris ⭐" : "Retiré des favoris",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onNoteLongClick(Note note) {
        String[] options = {"🗑️ Supprimer", "📤 Partager"};
        new AlertDialog.Builder(this)
                .setTitle(note.getTitre())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) confirmerSuppression(note);
                    else partagerNote(note);
                })
                .show();
    }

    private void confirmerSuppression(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la note")
                .setMessage("Voulez-vous supprimer \"" + note.getTitre() + "\" ?")
                .setPositiveButton("Supprimer", (d, w) -> {
                    dbHelper.supprimerNote(note.getId());
                    chargerNotes();
                    Toast.makeText(this, "Note supprimée", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void partagerNote(Note note) {
        Intent partage = new Intent(Intent.ACTION_SEND);
        partage.setType("text/plain");
        partage.putExtra(Intent.EXTRA_SUBJECT, note.getTitre());
        partage.putExtra(Intent.EXTRA_TEXT,
                note.getTitre() + "\n\n" + note.getContenu() + "\n\n" + note.getDate());
        startActivity(Intent.createChooser(partage, "Partager via"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerNotes();
    }
}