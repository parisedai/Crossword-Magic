package edu.jsu.mcis.cs408.crosswordmagic.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.beans.PropertyChangeEvent;

import edu.jsu.mcis.cs408.crosswordmagic.controller.CrosswordMagicController;
import edu.jsu.mcis.cs408.crosswordmagic.databinding.ActivityWelcomeBinding;
import edu.jsu.mcis.cs408.crosswordmagic.model.CrosswordMagicModel;
import edu.jsu.mcis.cs408.crosswordmagic.model.PuzzleListItem;

public class WelcomeActivity extends AppCompatActivity implements AbstractView, View.OnClickListener, AdapterView.OnItemSelectedListener {

    private ActivityWelcomeBinding binding;

    private CrosswordMagicController controller;

    private Integer puzzleid = 1;

    private int puzzleCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

        binding.buttonPlayPuzzle.setOnClickListener(this);
        binding.buttonGetNewPuzzles.setOnClickListener(this);
        binding.spinnerPuzzleList.setOnItemSelectedListener(this);
        binding.spinnerPuzzleList.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                binding.spinnerPuzzleList.performClick();
            }
            return false;
        });

        controller = new CrosswordMagicController();

        CrosswordMagicModel model = new CrosswordMagicModel(this);

        controller.addModel(model);
        controller.addView(this);

        controller.getPuzzleList();

    }

    @Override
    protected void onResume() {

        super.onResume();

        if (controller != null) {
            controller.getPuzzleList();
        }

    }

    @Override
    public void onClick(View view) {

        if (view.getId() == binding.buttonPlayPuzzle.getId()) {

            Intent i = new Intent(this, MainActivity.class);
            i.putExtra("puzzleid", puzzleid);
            startActivity(i);

        }
        else if (view.getId() == binding.buttonGetNewPuzzles.getId()) {

            Intent i = new Intent(this, MenuActivity.class);
            startActivity(i);

        }

    }

    @Override
    public void modelPropertyChange(PropertyChangeEvent evt) {

        String name = evt.getPropertyName();
        Object value = evt.getNewValue();

        if (name.equals(CrosswordMagicController.PUZZLE_LIST_PROPERTY) && value instanceof PuzzleListItem[]) {

            PuzzleListItem[] puzzles = (PuzzleListItem[]) value;

            puzzleCount = puzzles.length;

            ArrayAdapter<PuzzleListItem> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, puzzles);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            binding.spinnerPuzzleList.setAdapter(adapter);

            if (puzzles.length > 0) {
                puzzleid = puzzles[0].getId();
            }

        }

    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

        Object selected = adapterView.getItemAtPosition(i);
        if (selected instanceof PuzzleListItem) {
            puzzleid = ((PuzzleListItem) selected).getId();

            if (puzzleCount <= 1) {
                Toast.makeText(this, "Only one local puzzle is available. Download more with Get New Puzzles.", Toast.LENGTH_SHORT).show();
            }
        }

    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {}

}
