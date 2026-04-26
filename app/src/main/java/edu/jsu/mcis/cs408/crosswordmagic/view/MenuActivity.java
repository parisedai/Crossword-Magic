package edu.jsu.mcis.cs408.crosswordmagic.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.beans.PropertyChangeEvent;

import edu.jsu.mcis.cs408.crosswordmagic.R;
import edu.jsu.mcis.cs408.crosswordmagic.controller.CrosswordMagicController;
import edu.jsu.mcis.cs408.crosswordmagic.databinding.ActivityMenuBinding;
import edu.jsu.mcis.cs408.crosswordmagic.model.CrosswordMagicModel;
import edu.jsu.mcis.cs408.crosswordmagic.model.PuzzleListItem;

public class MenuActivity extends AppCompatActivity implements AbstractView, View.OnClickListener {

    private ActivityMenuBinding binding;

    private CrosswordMagicController controller;

    private PuzzleListItem[] puzzles = new PuzzleListItem[]{};

    private Integer selectedWebPuzzleId = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        binding = ActivityMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.recyclerWebPuzzleList.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerWebPuzzleList.setAdapter(new WebPuzzleAdapter());

        binding.buttonDownloadAndPlay.setOnClickListener(this);

        controller = new CrosswordMagicController();
        CrosswordMagicModel model = new CrosswordMagicModel(this);

        controller.addModel(model);
        controller.addView(this);

        controller.getWebPuzzleList();

    }

    @Override
    protected void onResume() {

        super.onResume();

        if (controller != null) {
            controller.getWebPuzzleList();
        }

    }

    @Override
    public void onClick(View v) {

        if (selectedWebPuzzleId == null || selectedWebPuzzleId <= 0) {
            Toast.makeText(this, getString(R.string.message_select_puzzle), Toast.LENGTH_SHORT).show();
            return;
        }

        controller.setDownloadPuzzle(selectedWebPuzzleId);

    }

    @Override
    public void modelPropertyChange(PropertyChangeEvent evt) {

        String property = evt.getPropertyName();

        if (property.equals(CrosswordMagicController.WEB_PUZZLE_LIST_PROPERTY)) {

            Object value = evt.getNewValue();

            if (value instanceof PuzzleListItem[]) {

                this.puzzles = (PuzzleListItem[]) value;

                runOnUiThread(() -> {

                    if (puzzles.length > 0) {
                        selectedWebPuzzleId = puzzles[0].getId();
                    }
                    else {
                        Toast.makeText(this, getString(R.string.message_web_list_failed), Toast.LENGTH_SHORT).show();
                    }

                    RecyclerView.Adapter<?> adapter = binding.recyclerWebPuzzleList.getAdapter();
                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }

                });

            }

        }
        else if (property.equals(CrosswordMagicController.DOWNLOADED_PUZZLE_ID_PROPERTY)) {

            Object value = evt.getNewValue();

            if (value instanceof Integer) {

                Integer localPuzzleId = (Integer) value;

                if (localPuzzleId > 0) {
                    runOnUiThread(() -> {
                        Intent i = new Intent(this, MainActivity.class);
                        i.putExtra("puzzleid", localPuzzleId);
                        startActivity(i);
                        finish();
                    });
                }
                else {
                    runOnUiThread(() -> Toast.makeText(this, getString(R.string.message_download_failed), Toast.LENGTH_SHORT).show());
                }

            }
            else {

                runOnUiThread(() -> Toast.makeText(this, getString(R.string.message_download_failed), Toast.LENGTH_SHORT).show());

            }

        }

    }

    private class WebPuzzleAdapter extends RecyclerView.Adapter<WebPuzzleAdapter.WebPuzzleViewHolder> {

        @NonNull
        @Override
        public WebPuzzleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

            LayoutInflater inflater = LayoutInflater.from(parent.getContext());
            View view = inflater.inflate(R.layout.item_web_puzzle, parent, false);
            return new WebPuzzleViewHolder(view);

        }

        @Override
        public void onBindViewHolder(@NonNull WebPuzzleViewHolder holder, int position) {

            PuzzleListItem item = puzzles[position];
            boolean isSelected = item.getId().equals(selectedWebPuzzleId);
            holder.textPuzzleItem.setText((isSelected ? "✓ " : "") + item.getId() + ": " + item.getName());

            holder.itemView.setSelected(isSelected);

            holder.itemView.setOnClickListener(v -> {
                selectedWebPuzzleId = item.getId();
                Toast.makeText(MenuActivity.this, "Selected: " + item.getName(), Toast.LENGTH_SHORT).show();
                notifyDataSetChanged();
            });

        }

        @Override
        public int getItemCount() {
            return puzzles.length;
        }

        class WebPuzzleViewHolder extends RecyclerView.ViewHolder {

            private final TextView textPuzzleItem;

            WebPuzzleViewHolder(@NonNull View itemView) {
                super(itemView);
                textPuzzleItem = itemView.findViewById(R.id.textPuzzleItem);
            }

        }

    }

}
