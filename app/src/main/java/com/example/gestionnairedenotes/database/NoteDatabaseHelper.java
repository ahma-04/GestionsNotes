package com.example.gestionnairedenotes.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.gestionnairedenotes.model.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteDatabaseHelper extends SQLiteOpenHelper {

    private static final String NOM_BASE = "notes.db";
    private static final int VERSION = 1;
    private static final String TABLE_NOTES = "notes";
    private static final String COL_ID = "id";
    private static final String COL_TITRE = "titre";
    private static final String COL_CONTENU = "contenu";
    private static final String COL_COULEUR = "couleur";
    private static final String COL_FAVORI = "favori";
    private static final String COL_DATE = "date";

    public NoteDatabaseHelper(Context context) {
        super(context, NOM_BASE, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NOTES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITRE + " TEXT, "
                + COL_CONTENU + " TEXT, "
                + COL_COULEUR + " TEXT, "
                + COL_FAVORI + " INTEGER, "
                + COL_DATE + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }

    public long ajouterNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITRE, note.getTitre());
        values.put(COL_CONTENU, note.getContenu());
        values.put(COL_COULEUR, note.getCouleur());
        values.put(COL_FAVORI, note.isFavori() ? 1 : 0);
        values.put(COL_DATE, note.getDate());
        long id = db.insert(TABLE_NOTES, null, values);
        db.close();
        return id;
    }

    public void modifierNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITRE, note.getTitre());
        values.put(COL_CONTENU, note.getContenu());
        values.put(COL_COULEUR, note.getCouleur());
        values.put(COL_FAVORI, note.isFavori() ? 1 : 0);
        values.put(COL_DATE, note.getDate());
        db.update(TABLE_NOTES, values, COL_ID + "=?",
                new String[]{String.valueOf(note.getId())});
        db.close();
    }

    public void supprimerNote(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_NOTES, COL_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Note> obtenirToutesLesNotes() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null, null, null,
                null, null, COL_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                notes.add(cursorVersNote(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notes;
    }

    public List<Note> obtenirNotesFavoris() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null, COL_FAVORI + "=1",
                null, null, null, COL_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                notes.add(cursorVersNote(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notes;
    }

    public List<Note> rechercherNotes(String motCle) {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null,
                COL_TITRE + " LIKE ?",
                new String[]{"%" + motCle + "%"},
                null, null, COL_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                notes.add(cursorVersNote(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notes;
    }

    private Note cursorVersNote(Cursor cursor) {
        Note note = new Note();
        note.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
        note.setTitre(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITRE)));
        note.setContenu(cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENU)));
        note.setCouleur(cursor.getString(cursor.getColumnIndexOrThrow(COL_COULEUR)));
        note.setFavori(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAVORI)) == 1);
        note.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)));
        return note;
    }
}