package edu.jsu.mcis.cs408.crosswordmagic.model.dao;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

public class GuessDAO {

    private final DAOFactory daoFactory;

    GuessDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public long create(int puzzleid, int wordid) {

        SQLiteDatabase db = daoFactory.getWritableDatabase();
        long result = create(db, puzzleid, wordid);
        db.close();
        return result;

    }

    public long create(SQLiteDatabase db, int puzzleid, int wordid) {

        String puzzleField = daoFactory.getProperty("sql_field_puzzleid");
        String wordField = daoFactory.getProperty("sql_field_wordid");

        ContentValues values = new ContentValues();
        values.put(puzzleField, puzzleid);
        values.put(wordField, wordid);

        return db.insertWithOnConflict(
                daoFactory.getProperty("sql_table_guesses"),
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );

    }

}
