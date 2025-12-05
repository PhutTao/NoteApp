package com.example.noteapp.GUI.CustomView;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.noteapp.BUS.NoteBUS;
import com.example.noteapp.DTO.Note;
import com.example.noteapp.GUI.MainActivity;
import com.example.noteapp.Provider.MyContentProvider;
import com.example.noteapp.R;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DrawingNoteActivity extends AppCompatActivity {

    private DrawingView drawView;

    private ImageButton btnSmall;
    private ImageButton btnBig;
    private ImageButton btnColor;
    private ImageButton btnUndo;
    private ImageButton btnSave;

    private final int[] colors = {
            Color.BLACK,
            Color.BLUE,
            Color.RED,
            Color.GREEN,
            Color.YELLOW
    };
    private int colorIndex = 0;

    private NoteBUS noteBUS;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.drawing_note);

        noteBUS = new NoteBUS(getContentResolver());
        drawView = findViewById(R.id.drawView);

        btnSmall = findViewById(R.id.btnSmall);
        btnBig   = findViewById(R.id.btnBig);
        btnColor = findViewById(R.id.btnColor);
        btnUndo  = findViewById(R.id.btnUndo);
        btnSave  = findViewById(R.id.btnSave);

        // kích thước mặc định
        drawView.setBrushSize(8f);
        highlightSizeButton(true);

        btnSmall.setOnClickListener(v -> {
            drawView.setBrushSize(5f);
            highlightSizeButton(true);
        });

        btnBig.setOnClickListener(v -> {
            drawView.setBrushSize(18f);
            highlightSizeButton(false);
        });

        btnColor.setOnClickListener(v -> {
            colorIndex = (colorIndex + 1) % colors.length;
            drawView.setBrushColor(colors[colorIndex]);
        });

        btnUndo.setOnClickListener(v -> drawView.undo());

        btnSave.setOnClickListener(v -> saveNoteDirect());
    }

    /**
     * Chỉ đổi UI cho hai nút nét nhỏ / nét to, không đổi logic cũ.
     */
    private void highlightSizeButton(boolean smallSelected) {
        float selectedAlpha = 1.0f;
        float normalAlpha   = 0.4f;

        btnSmall.setAlpha(smallSelected ? selectedAlpha : normalAlpha);
        btnBig.setAlpha(smallSelected ? normalAlpha : selectedAlpha);
    }

    /**
     * Giữ nguyên ý tưởng code cũ:
     * 1. export bitmap từ DrawingView
     * 2. lưu vào MediaStore để lấy Uri
     * 3. lưu 1 note mới (chỉ có hình) qua ContentProvider / NoteBUS
     * 4. quay về MainActivity
     */
    private void saveNoteDirect() {
        Bitmap bmp = drawView.exportBitmap();
        if (bmp == null) {
            Toast.makeText(this, "Không có gì để lưu", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lưu ảnh vào MediaStore để có Uri
        Uri imageUri = null;
        try {
            String name = "note_draw_" + System.currentTimeMillis() + ".png";
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");

            imageUri = getContentResolver().insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

            if (imageUri != null) {
                try (OutputStream out =
                             getContentResolver().openOutputStream(imageUri)) {
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi lưu ảnh: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Lưu note mới (giữ cách lưu như trước)
        String now = getCurrentDateTime();
        String pathImage = (imageUri != null) ? imageUri.toString() : null;

        Note note = new Note(
                "",                // title trống, có thể sửa lại sau
                "",                // content trống
                now,
                now,
                pathImage,
                ""                 // reminderTime
        );

        Note inserted = noteBUS.insert(note);
        if (inserted != null) {
            Toast.makeText(this, "Đã lưu bản vẽ vào ghi chú",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Không lưu được ghi chú",
                    Toast.LENGTH_SHORT).show();
        }

        // trở về danh sách note
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        finish();
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf =
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
}
