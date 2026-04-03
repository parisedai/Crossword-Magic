package edu.jsu.mcis.cs408.crosswordmagic.view;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;

import java.beans.PropertyChangeEvent;
import java.util.HashMap;
import java.util.Locale;

import edu.jsu.mcis.cs408.crosswordmagic.R;
import edu.jsu.mcis.cs408.crosswordmagic.controller.CrosswordMagicController;
import edu.jsu.mcis.cs408.crosswordmagic.model.Puzzle;

public class CrosswordGridView extends View implements AbstractView {

    private CrosswordMagicController controller;

    private static final char BLOCK = '*';

    private static final float TEXT_NUMBER_SCALE = 4.75f;
    private static final float TEXT_LETTER_SCALE = 1.5f;

    private final Paint gridPaint;
    private final TextPaint gridTextPaint;

    private int viewWidth;
    private int viewHeight;
    private int gridWidth;
    private int gridHeight;
    private int squareWidth;
    private int squareHeight;
    private int xBegin;
    private int yBegin;
    private int xEnd;
    private int yEnd;

    private Character[][] letters;
    private Integer[][] numbers;

    public CrosswordGridView(Context context, android.util.AttributeSet attrs) {

        super(context, attrs);

        gridTextPaint = new TextPaint();
        gridTextPaint.setAntiAlias(true);
        gridTextPaint.setColor(Color.BLACK);

        gridPaint = new Paint();
        gridPaint.setColor(Color.BLACK);
        gridPaint.setAntiAlias(true);
        gridPaint.setStyle(Paint.Style.STROKE);

        setOnTouchListener(new OnTouchHandler(context));

        this.controller = ((MainActivity) context).getController();

        controller.addView(this);

        controller.getGridDimensions();
        controller.getGridLetters();
        controller.getGridNumbers();

    }

    @Override
    protected void onSizeChanged(int xNew, int yNew, int xOld, int yOld) {

        super.onSizeChanged(xNew, yNew, xOld, yOld);

        this.viewWidth = xNew;
        this.viewHeight = yNew;

    }

    @Override
    public void onDraw(@NonNull Canvas canvas) {

        super.onDraw(canvas);

        if (gridWidth > 0 && gridHeight > 0) {

            int gridSize = Math.min(viewWidth, viewHeight);

            this.squareWidth = (gridSize / gridWidth);
            this.squareHeight = (gridSize / gridHeight);

            this.yBegin = (viewHeight - (squareHeight * gridHeight)) / 2;
            this.xBegin = (viewWidth - (squareWidth * gridWidth)) / 2;

            this.yEnd = yBegin + (squareHeight * gridHeight);
            this.xEnd = xBegin + (squareWidth * gridWidth);

            drawGrid(canvas);
            drawBlocks(canvas);
            drawNumbers(canvas);
            drawLetters(canvas);

        }

    }

    private void drawLetters(Canvas canvas) {

        if (letters != null) {

            float letterTextSize = (squareWidth / TEXT_LETTER_SCALE);
            gridTextPaint.setTextSize(letterTextSize);
            Paint.FontMetrics fontMetrics = gridTextPaint.getFontMetrics();
            float letterBaselineOffset = ((fontMetrics.descent - fontMetrics.ascent) / 2) - fontMetrics.descent;

            for (int y = 0; y < letters.length; ++y) {

                for (int x = 0; x < letters[y].length; ++x) {

                    char letter = letters[y][x];

                    if (letter != BLOCK && letter != Puzzle.BLANK_CHAR) {

                        String text = String.valueOf(letter);
                        float textWidth = gridTextPaint.measureText(text);

                        float xCenter = (x * squareWidth) + xBegin + (squareWidth / 2.0f);
                        float yCenter = (y * squareHeight) + yBegin + (squareHeight / 2.0f);

                        canvas.drawText(text, xCenter - (textWidth / 2.0f), yCenter + letterBaselineOffset, gridTextPaint);

                    }

                }

            }

        }

    }

    private void drawNumbers(Canvas canvas) {

        if (numbers != null) {

            float numberTextSize = (squareWidth / TEXT_NUMBER_SCALE);
            gridTextPaint.setTextSize(numberTextSize);
            Paint.FontMetrics fontMetrics = gridTextPaint.getFontMetrics();
            float numberBaselineOffset = ((fontMetrics.descent - fontMetrics.ascent) / 2) - fontMetrics.descent;

            for (int y = 0; y < numbers.length; ++y) {

                for (int x = 0; x < numbers[y].length; ++x) {

                    if (numbers[y][x] != 0) {

                        String text = String.valueOf(numbers[y][x]);
                        float xBeginNumber = (x * squareWidth) + xBegin;
                        float yBeginNumber = (y * squareHeight) + yBegin;

                        canvas.drawText(text, xBeginNumber + 2.0f, yBeginNumber + numberBaselineOffset, gridTextPaint);

                    }

                }

            }

        }

    }

    private void drawGrid(Canvas canvas) {

        if (gridWidth > 0 && gridHeight > 0) {

            canvas.drawRect(xBegin, yBegin, xEnd, yEnd, gridPaint);

            for (int i = 1; i < gridWidth; ++i) {
                canvas.drawLine(((i * squareWidth) + xBegin), yBegin, ((i * squareWidth) + xBegin), yEnd, gridPaint);
            }

            for (int i = 1; i < gridHeight; ++i) {
                canvas.drawLine(xBegin, ((i * squareHeight) + yBegin), xEnd, ((i * squareHeight) + yBegin), gridPaint);
            }

        }

    }

    private void drawBlocks(Canvas canvas) {

        if (letters != null) {

            gridPaint.setStyle(Paint.Style.FILL);

            for (int y = 0; y < letters.length; ++y) {

                for (int x = 0; x < letters[y].length; ++x) {

                    if (letters[y][x] == BLOCK) {

                        int xBeginBlock = (x * squareWidth) + xBegin;
                        int yBeginBlock = (y * squareHeight) + yBegin;

                        int xEndBlock = (xBeginBlock + squareWidth);
                        int yEndBlock = (yBeginBlock + squareHeight);

                        canvas.drawRect(xBeginBlock, yBeginBlock, xEndBlock, yEndBlock, gridPaint);

                    }

                }

            }

            gridPaint.setStyle(Paint.Style.STROKE);

        }

    }

    @Override
    public void modelPropertyChange(final PropertyChangeEvent evt) {

        String name = evt.getPropertyName();
        Object value = evt.getNewValue();

        if (name.equals(CrosswordMagicController.GRID_LETTERS_PROPERTY) && value instanceof Character[][]) {
            this.letters = (Character[][]) value;
            invalidate();
        }

        if (name.equals(CrosswordMagicController.GRID_NUMBERS_PROPERTY) && value instanceof Integer[][]) {
            this.numbers = (Integer[][]) value;
            invalidate();
        }

        if (name.equals(CrosswordMagicController.GRID_DIMENSION_PROPERTY) && value instanceof Integer[]) {
            Integer[] dimension = (Integer[]) value;
            this.gridHeight = dimension[0];
            this.gridWidth = dimension[1];
            invalidate();
        }

        if (name.equals(CrosswordMagicController.GUESS_PROPERTY) && value instanceof Integer) {
            Toast.makeText(getContext(), getResources().getString((Integer) value), Toast.LENGTH_SHORT).show();
        }

        if (name.equals(CrosswordMagicController.SOLVED_PROPERTY)) {
            Toast.makeText(getContext(), getResources().getString(R.string.message_puzzle_solved), Toast.LENGTH_LONG).show();
        }

    }

    private class OnTouchHandler implements OnTouchListener {

        private final Context context;

        OnTouchHandler(Context context) {
            this.context = context;
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouch(View view, MotionEvent event) {

            if (event.getAction() != MotionEvent.ACTION_UP || numbers == null) {
                return true;
            }

            int eventX = (int) event.getX();
            int eventY = (int) event.getY();

            if (eventX >= xBegin && eventX <= xEnd && eventY >= yBegin && eventY <= yEnd) {

                int x = ((eventX - xBegin) / squareWidth);
                int y = ((eventY - yBegin) / squareHeight);
                int n = numbers[y][x];

                if (n != 0) {
                    showGuessDialog(n, x, y);
                }

            }

            return true;

        }

        private void showGuessDialog(int boxNumber, int x, int y) {

            EditText input = new EditText(context);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
            input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(32)});
            input.setHint(getResources().getString(R.string.dialog_guess_hint));

            String title = String.format(Locale.getDefault(), getResources().getString(R.string.dialog_guess_title), boxNumber);
            String message = String.format(Locale.getDefault(), getResources().getString(R.string.dialog_guess_message), x, y, boxNumber);

            new AlertDialog.Builder(context)
                    .setTitle(title)
                    .setMessage(message)
                    .setView(input)
                    .setPositiveButton(getResources().getString(R.string.dialog_submit), (dialog, which) -> {
                        String guess = input.getText().toString();
                        if (!guess.trim().isEmpty()) {
                            HashMap<String, String> params = new HashMap<>();
                            params.put("num", String.valueOf(boxNumber));
                            params.put("guess", guess);
                            controller.setGuess(params);
                        }
                    })
                    .setNegativeButton(getResources().getString(R.string.dialog_cancel), (dialog, which) -> dialog.dismiss())
                    .show();

        }

    }

}
