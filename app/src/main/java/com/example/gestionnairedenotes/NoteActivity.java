package com.example.gestionnairedenotes;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestionnairedenotes.database.NoteDatabaseHelper;
import com.example.gestionnairedenotes.model.Note;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NoteActivity extends AppCompatActivity {

    private EditText etTitre, etContenu;
    private Button btnAction;
    private NoteDatabaseHelper dbHelper;

    private int noteId = -1;
    private String couleur;
    private boolean favori = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note);

        dbHelper = new NoteDatabaseHelper(this);
        etTitre = findViewById(R.id.etTitre);
        etContenu = findViewById(R.id.etContenu);
        btnAction = findViewById(R.id.btnAction);

        recupererDonnees();
        configurerBouton();
    }

    private void recupererDonnees() {
        Bundle extras = getIntent().getExtras();
        if (extras == null) return;

        couleur = extras.getString("couleur", "#219653");
        noteId = extras.getInt("note_id", -1);

        findViewById(R.id.layoutNote).setBackgroundColor(Color.parseColor(couleur));

        if (noteId != -1) {
            etTitre.setText(extras.getString("titre", ""));
            etContenu.setText(extras.getString("contenu", ""));
            favori = extras.getBoolean("favori", false);
            btnAction.setText("Modifier");
        } else {
            btnAction.setText("Créer");
        }
    }

    private void configurerBouton() {
        btnAction.setOnClickListener(v -> {
            String titre = etTitre.getText().toString().trim();
            String contenu = etContenu.getText().toString().trim();

            if (titre.isEmpty()) {
                etTitre.setError("Le titre est obligatoire");
                etTitre.requestFocus();
                return;
            }
            if (contenu.isEmpty()) {
                etContenu.setError("Le contenu est obligatoire");
                etContenu.requestFocus();
                return;
            }

            String date = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH)
                    .format(new Date());

            Note note = new Note(titre, contenu, couleur, favori, date);

            if (noteId != -1) {
                note.setId(noteId);
                dbHelper.modifierNote(note);
                Toast.makeText(this, "Note modifiée", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.ajouterNote(note);
                Toast.makeText(this, "Note créée", Toast.LENGTH_SHORT).show();
            }

            finish();
        });
    }
}