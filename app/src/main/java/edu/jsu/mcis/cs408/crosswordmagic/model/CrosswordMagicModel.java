package edu.jsu.mcis.cs408.crosswordmagic.model;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

import edu.jsu.mcis.cs408.crosswordmagic.R;
import edu.jsu.mcis.cs408.crosswordmagic.controller.CrosswordMagicController;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.DAOFactory;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.GuessDAO;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.PuzzleDAO;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.WebServiceDAO;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.WordDAO;

public class CrosswordMagicModel extends AbstractModel {

    private final int DEFAULT_PUZZLE_ID = 1;

    private Puzzle puzzle;

    private final DAOFactory daoFactory;

    public CrosswordMagicModel(Context context) {

        this(context, 1);

    }

    public CrosswordMagicModel(Context context, Integer puzzleid) {

        daoFactory = new DAOFactory(context);
        PuzzleDAO puzzleDAO = daoFactory.getPuzzleDAO();

        Integer requested = (puzzleid == null || puzzleid <= 0) ? DEFAULT_PUZZLE_ID : puzzleid;
        this.puzzle = puzzleDAO.find(requested);

        if (this.puzzle == null) {
            this.puzzle = puzzleDAO.find(DEFAULT_PUZZLE_ID);
        }

    }

    public void getTestProperty() {

        String wordCount = (this.puzzle != null ? String.valueOf(puzzle.getSize()) : "none");
        firePropertyChange(CrosswordMagicController.TEST_PROPERTY, null, wordCount);

    }

    public void getCluesAcross() {
        firePropertyChange(CrosswordMagicController.CLUES_ACROSS_PROPERTY, null, puzzle.getCluesAcross());
    }

    public void getPuzzleList() {

        PuzzleDAO puzzleDAO = daoFactory.getPuzzleDAO();
        PuzzleListItem[] puzzleList = puzzleDAO.list();
        firePropertyChange(CrosswordMagicController.PUZZLE_LIST_PROPERTY, null, puzzleList);

    }

    public void getWebPuzzleList() {

        new Thread(() -> {

            PuzzleListItem[] puzzleList = new PuzzleListItem[]{};

            try {

                WebServiceDAO webServiceDAO = daoFactory.getWebServiceDAO();
                JSONArray data = webServiceDAO.list();

                if (data != null) {

                    ArrayList<PuzzleListItem> list = new ArrayList<>();

                    for (int i = 0; i < data.length(); ++i) {

                        JSONObject item = data.optJSONObject(i);

                        if (item != null) {

                            Integer id = item.optInt("id", 0);
                            String name = item.optString("name", "").trim();

                            if (id > 0 && !name.isEmpty()) {
                                list.add(new PuzzleListItem(id, name));
                            }

                        }

                    }

                    puzzleList = list.toArray(new PuzzleListItem[]{});

                }

            }
            catch (Exception e) {
                e.printStackTrace();
            }

            firePropertyChange(CrosswordMagicController.WEB_PUZZLE_LIST_PROPERTY, null, puzzleList);

        }).start();

    }

    public void getCluesDown() {
        firePropertyChange(CrosswordMagicController.CLUES_DOWN_PROPERTY, null, puzzle.getCluesDown());
    }

    public void getGridLetters() {
        firePropertyChange(CrosswordMagicController.GRID_LETTERS_PROPERTY, null, puzzle.getLetters());
    }

    public void getGridNumbers() {
        firePropertyChange(CrosswordMagicController.GRID_NUMBERS_PROPERTY, null, puzzle.getNumbers());
    }

    public void getGridDimensions() {

        Integer[] dimension = new Integer[2];
        dimension[0] = puzzle.getHeight();
        dimension[1] = puzzle.getWidth();
        firePropertyChange(CrosswordMagicController.GRID_DIMENSION_PROPERTY, null, dimension);

    }

    public void setGuess(HashMap<String, String> params) {

        if (params != null) {

            Integer num = Integer.parseInt(Objects.requireNonNull(params.get("num")));
            String guess = Objects.requireNonNull(params.get("guess")).toUpperCase().trim();

            WordDirection result = puzzle.checkGuess(num, guess);

            int messageid = R.string.message_guess_incorrect;

            if (result != null) {

                messageid = R.string.message_guess_correct;

                Word word = puzzle.getWord(String.valueOf(num) + result);

                if (word != null) {
                    GuessDAO guessDao = daoFactory.getGuessDAO();
                    guessDao.create(word.getPuzzleid(), word.getId());
                }

                getGridLetters();

            }

            if (puzzle.isSolved()) {
                firePropertyChange(CrosswordMagicController.SOLVED_PROPERTY, null, true);
            }
            else {
                firePropertyChange(CrosswordMagicController.GUESS_PROPERTY, null, messageid);
            }

        }

    }

    public void setDownloadPuzzle(Integer webPuzzleId) {

        new Thread(() -> {

            Integer localPuzzleId = downloadPuzzleFromWeb(webPuzzleId);
            firePropertyChange(CrosswordMagicController.DOWNLOADED_PUZZLE_ID_PROPERTY, null, localPuzzleId);

        }).start();

    }

    private Integer downloadPuzzleFromWeb(Integer webPuzzleId) {

        if (webPuzzleId == null || webPuzzleId <= 0) {
            return 0;
        }

        Integer localPuzzleId = 0;

        try {

            WebServiceDAO webServiceDAO = daoFactory.getWebServiceDAO();
            JSONObject payload = webServiceDAO.find(webPuzzleId);

            if (payload == null || !payload.optBoolean("success", false)) {
                return 0;
            }

            JSONArray words = payload.optJSONArray("puzzle");

            if (words == null || words.length() == 0) {
                return 0;
            }

            HashMap<String, String> puzzleParams = new HashMap<>();
            puzzleParams.put("name", payload.optString("name", "Downloaded Puzzle"));
            puzzleParams.put("description", payload.optString("description", "Web puzzle"));
            puzzleParams.put("height", String.valueOf(payload.optInt("height", 15)));
            puzzleParams.put("width", String.valueOf(payload.optInt("width", 15)));

            Puzzle puzzle = new Puzzle(puzzleParams);

            PuzzleDAO puzzleDAO = daoFactory.getPuzzleDAO();
            WordDAO wordDAO = daoFactory.getWordDAO();

            SQLiteDatabase db = daoFactory.getWritableDatabase();

            try {

                db.beginTransaction();

                localPuzzleId = puzzleDAO.create(db, puzzle);

                if (localPuzzleId <= 0) {
                    return 0;
                }

                for (int i = 0; i < words.length(); ++i) {

                    JSONObject item = words.optJSONObject(i);

                    if (item != null) {

                        HashMap<String, String> wordParams = new HashMap<>();
                        wordParams.put("puzzleid", String.valueOf(localPuzzleId));
                        wordParams.put("row", String.valueOf(item.optInt("row", 0)));
                        wordParams.put("column", String.valueOf(item.optInt("column", 0)));
                        wordParams.put("box", String.valueOf(item.optInt("box", 0)));
                        wordParams.put("direction", String.valueOf(item.optInt("direction", 0)));
                        wordParams.put("word", item.optString("word", "").trim());
                        wordParams.put("clue", item.optString("clue", "").trim());

                        if (!Objects.requireNonNull(wordParams.get("word")).isEmpty()) {
                            Word word = new Word(wordParams);
                            wordDAO.create(db, word);
                        }

                    }

                }

                db.setTransactionSuccessful();

            }
            finally {
                db.endTransaction();
                db.close();
            }

        }
        catch (Exception e) {
            e.printStackTrace();
            return 0;
        }

        return localPuzzleId;

    }

}