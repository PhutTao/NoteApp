package com.example.noteapp.GUI;

import androidx.appcompat.app.AppCompatActivity;

import androidx.annotation.NonNull;
import org.json.JSONObject;
import java.io.IOException;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import android.widget.LinearLayout;
import android.content.DialogInterface;
import androidx.appcompat.app.AlertDialog;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageSwitcher;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.example.noteapp.GUI.CustomView.DrawingNoteActivity;
import com.example.noteapp.GUI.Voice.VoiceToTextActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import android.widget.LinearLayout;
import android.provider.MediaStore;
import android.graphics.Bitmap;
import androidx.core.content.FileProvider;
import java.io.IOException;
import com.example.noteapp.BUS.NoteBUS;
import com.example.noteapp.DTO.Note;
import com.example.noteapp.NotificationReceiver;
import com.example.noteapp.R;
import com.example.noteapp.Util.ConvertTime;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import com.example.noteapp.Util.ApiClient;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;
import androidx.annotation.NonNull;
import java.io.IOException;


public class NewNote extends AppCompatActivity {

    private ImageButton btnSave, btnImage, btnNoti, btnAddMenu, btnMenu, btnLuuTru;

    private EditText txtTitle, txtContent;
    private TextView txtTimeNoti;
    private ImageView imgNote, imgBack;

    private static final int REQUEST_CODE_SELECT_IMAGE = 101;
    private static final int REQUEST_CODE_TAKE_PHOTO  = 102;

    private Note note;
    private String action;
    private String imgPath = "";
    private Calendar calendar;

    private NoteBUS noteBUS;
    private boolean hasSaved = false;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.new_note);

        noteBUS = new NoteBUS(getContentResolver());

        initView();
        createNotificationChannel();
        blindSaveButton();

        Intent intent = getIntent();
        action = intent.getStringExtra("action");
        if (action == null) action = "create";
        String img = intent.getStringExtra("image_uri");
        if (img != null) {
            Uri uri = Uri.parse(img);
            imgNote.setImageURI(uri);
            imgNote.setVisibility(View.VISIBLE);
            imgPath = uri.toString();     // lưu URI thay vì đường dẫn file
        }
        String audioText = intent.getStringExtra("audio_text");
        if (audioText != null) {
            txtContent.setText(audioText);
        }

        if (!"create".equalsIgnoreCase(action)) {
            addControls();
        }

        addEvents();

        /*btnImage.setOnClickListener(v -> selectImage());
        btnNoti.setOnClickListener(v -> showDateTimePicker());
        imgBack.setOnClickListener(v -> onBackPressed());
        btnAddMenu.setOnClickListener(v -> showMoreBottomSheet());
        btnMenu.setOnClickListener(v -> showToolsBottomSheet());*/
    }

    private void initView() {
        txtTitle = findViewById(R.id.txtTitle);
        txtContent = findViewById(R.id.txtContent);
        btnSave = findViewById(R.id.btnSave);
        btnImage = findViewById(R.id.btnImage);
        btnNoti = findViewById(R.id.btnNoti);
        imgNote = findViewById(R.id.imgNote);
        txtTimeNoti = findViewById(R.id.txtTimeNoti);
        imgBack = findViewById(R.id.back);
        btnAddMenu = findViewById(R.id.btnAddMenu);
        btnMenu    = findViewById(R.id.btnMenu);
        btnLuuTru  = findViewById(R.id.btnLuuTru);
    }

    private void addControls() {
        Intent intent = getIntent();

        int id = intent.getIntExtra("id", -1);
        String title        = intent.getStringExtra("title");
        String content      = intent.getStringExtra("content");
        String path         = intent.getStringExtra("img_path");
        String reminderTime = intent.getStringExtra("reminder_time");

        // lưu lại noteId để khi update / delete vẫn dùng được
        if (id != -1) {
            note = new Note();
            note.setId(id);
        }

        if (title != null)   txtTitle.setText(title);
        if (content != null) txtContent.setText(content);

        // hiển thị ảnh
        if (path != null && !path.isEmpty()) {
            imgPath = path;

            if (path.startsWith("content:") || path.startsWith("file:")) {
                Uri uri = Uri.parse(path);
                imgNote.setImageURI(uri);
            } else {
                imgNote.setImageBitmap(BitmapFactory.decodeFile(path));
            }

            imgNote.setVisibility(View.VISIBLE);
        }

        // nhắc nhở
        if (reminderTime != null && !reminderTime.isEmpty()) {
            txtTimeNoti.setText("Nhắc tôi vào " + reminderTime);
            calendar = ConvertTime.parseCalendar(reminderTime);
            txtTimeNoti.setVisibility(View.VISIBLE);
        }
    }


    private void addEvents() {
        btnSave.setOnClickListener(v -> {
            // 0. Kiểm tra đã đăng nhập chưa
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            int userId = prefs.getInt("user_id", -1);
            if (userId == -1) {
                Toast.makeText(NewNote.this,
                        "Bạn cần đăng nhập để lưu ghi chú", Toast.LENGTH_SHORT).show();
                // Mở màn hình đăng nhập (nếu muốn)
                startActivity(new Intent(NewNote.this, LoginActivity.class));
                return;
            }

            blindSaveButton();
            hideKeyboard(v);

            String title   = txtTitle.getText().toString().trim();
            String content = txtContent.getText().toString().trim();
            if (title.isEmpty() && content.isEmpty()) return;

            String currentDateTime = getCurrentDateTime();
            String reminderTime = (calendar != null) ? ConvertTime.parseString(calendar) : "";

            Note localNote;

            if ("create".equalsIgnoreCase(action)) {
                // TẠO MỚI
                localNote = new Note(
                        title,
                        content,
                        currentDateTime,
                        currentDateTime,
                        imgPath,
                        reminderTime
                );
                localNote = noteBUS.insert(localNote);   // nếu chỉ muốn server, bạn có thể bỏ dòng này
            } else {
                // CẬP NHẬT
                if (note == null) return;

                localNote = new Note(
                        note.getId(),
                        title,
                        content,
                        note.getCreatedAt(),
                        currentDateTime,
                        imgPath,
                        reminderTime
                );
                noteBUS.update(localNote);               // tương tự, có thể bỏ nếu không muốn lưu local
            }

            // Nhắc nhở local
            if (calendar != null && localNote != null) {
                scheduleNotification(localNote.getId(), calendar.getTimeInMillis(), content);
            }

            // GỬI LÊN SERVER – đây mới là “lưu theo tài khoản”
            int noteIdForServer =
                    "create".equalsIgnoreCase(action) ? 0 : localNote.getId();

            ApiClient.saveNote(
                    userId,
                    noteIdForServer,
                    title,
                    content,
                    false,                                // isBold – chưa dùng
                    null,                                 // color  – chưa dùng
                    reminderTime.isEmpty() ? null : reminderTime,
                    new okhttp3.Callback() {
                        @Override
                        public void onFailure(@NonNull okhttp3.Call call,
                                              @NonNull IOException e) {
                            // nếu cần thì log
                        }

                        @Override
                        public void onResponse(@NonNull okhttp3.Call call,
                                               @NonNull okhttp3.Response response)
                                throws IOException {
                            response.close();
                        }
                    }
            );

            Toast.makeText(NewNote.this, "Đã lưu ghi chú!", Toast.LENGTH_SHORT).show();
            finish();
        });

        txtTitle.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) showSaveButton(); else blindSaveButton();
        });

        txtContent.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) showSaveButton(); else blindSaveButton();
        });

        btnAddMenu.setOnClickListener(v -> showMoreBottomSheet());
        btnMenu.setOnClickListener(v -> showToolsBottomSheet());
        btnNoti.setOnClickListener(v -> showDateTimePicker());
        imgBack.setOnClickListener(v -> onBackPressed());
    }

    private void handleArchive() {
        // Chỉ cho lưu trữ khi đang sửa ghi chú có sẵn
        if (!"edit".equalsIgnoreCase(action) || note == null) {
            Toast.makeText(this, "Chỉ lưu trữ được ghi chú đã lưu.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok = noteBUS.setArchived(note.getId(), true);
        if (ok) {
            Toast.makeText(this, "Đã chuyển vào mục Lưu trữ", Toast.LENGTH_SHORT).show();
            finish();   // quay lại màn chính, note sẽ không còn trong danh sách thường
        } else {
            Toast.makeText(this, "Không thể lưu trữ", Toast.LENGTH_SHORT).show();
        }
    }


    private void showToolsBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_note_tools, null);
        dialog.setContentView(view);

        LinearLayout btnTakePhoto = view.findViewById(R.id.btnTakePhoto);
        LinearLayout btnPickImage = view.findViewById(R.id.btnPickImage);
        LinearLayout btnDraw      = view.findViewById(R.id.btnDraw);
        LinearLayout btnRecord    = view.findViewById(R.id.btnRecord);
        LinearLayout btnChecklist = view.findViewById(R.id.btnChecklist);

        // Chụp ảnh
        btnTakePhoto.setOnClickListener(v -> {
            dialog.dismiss();
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (cameraIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(cameraIntent, REQUEST_CODE_TAKE_PHOTO);
            }
        });

        // Chọn ảnh từ thư viện
        btnPickImage.setOnClickListener(v -> {
            dialog.dismiss();
            selectImage();   // dùng lại hàm bạn đã có
        });

        // Bản vẽ
        btnDraw.setOnClickListener(v -> {
            dialog.dismiss();
            Intent i = new Intent(NewNote.this, DrawingNoteActivity.class);
            startActivity(i);
        });

        // Ghi âm → chuyển text
        btnRecord.setOnClickListener(v -> {
            dialog.dismiss();
            Intent i = new Intent(NewNote.this, VoiceToTextActivity.class);
            startActivity(i);
        });

        // Hộp kiểm – tạm thời chỉ báo, sau này bạn làm màn checklist riêng
        btnChecklist.setOnClickListener(v -> {
            dialog.dismiss();
            Toast.makeText(this, "Chức năng Hộp kiểm chưa triển khai", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
        btnLuuTru.setOnClickListener(v -> {
            // nếu note đang EDIT
            if (!"create".equalsIgnoreCase(action) && note != null) {
                noteBUS.moveToArchive(note.getId());
            } else {
                // đang tạo mới: lưu local rồi lưu trữ
                String title   = txtTitle.getText().toString().trim();
                String content = txtContent.getText().toString().trim();
                if (title.isEmpty() && content.isEmpty()) return;

                String now = getCurrentDateTime();
                String reminderTime = (calendar != null) ? ConvertTime.parseString(calendar) : "";

                Note tmp = new Note(
                        title,
                        content,
                        now,
                        now,
                        imgPath,
                        reminderTime
                );
                Note created = noteBUS.insert(tmp);
                if (created != null) {
                    noteBUS.moveToArchive(created.getId());
                }
            }

            // mở màn hình Lưu trữ
            startActivity(new Intent(NewNote.this,
                    com.example.noteapp.Util.more.ArchiveActivity.class));
            finish();
        });

        dialog.show();
    }

    private void showMoreBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_note_more, null);
        dialog.setContentView(view);

        LinearLayout btnDelete   = view.findViewById(R.id.btnDelete);
        LinearLayout btnMakeCopy = view.findViewById(R.id.btnMakeCopy);
        LinearLayout btnShare    = view.findViewById(R.id.btnShare);

        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            handleDeleteNote();
        });

        btnMakeCopy.setOnClickListener(v -> {
            dialog.dismiss();
            handleMakeCopy();
        });

        btnShare.setOnClickListener(v -> {
            dialog.dismiss();
            handleShare();
        });

        dialog.show();
    }

    private void handleDeleteNote() {
        if (!"edit".equalsIgnoreCase(action) || note == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Xóa ghi chú")
                .setMessage("Ghi chú sẽ chuyển vào Thùng rác.")
                .setNegativeButton("HỦY", null)
                .setPositiveButton("XÓA", (d, which) -> {
                    noteBUS.moveToTrash(note.getId());
                    finish();
                })
                .show();
    }


    private void handleMakeCopy() {
        // tạo bản sao từ note hiện tại / nội dung hiện tại trên màn hình
        String title   = txtTitle.getText().toString().trim();
        String content = txtContent.getText().toString().trim();
        String currentDateTime = getCurrentDateTime();
        String reminderTime = (calendar != null) ? ConvertTime.parseString(calendar) : "";

        Note newNote = new Note(
                title,
                content,
                currentDateTime,
                currentDateTime,
                imgPath,
                reminderTime
        );
        noteBUS.insert(newNote);
        Toast.makeText(this, "Đã tạo bản sao", Toast.LENGTH_SHORT).show();
    }

    private void handleShare() {
        String title   = txtTitle.getText().toString().trim();
        String content = txtContent.getText().toString().trim();

        String textToShare = title.isEmpty() ? content : (title + "\n\n" + content);

        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, textToShare);
        startActivity(Intent.createChooser(share, "Chia sẻ ghi chú"));
    }


    private void blindSaveButton() {
        btnSave.setVisibility(View.INVISIBLE);
    }

    private void showSaveButton() {
        btnSave.setVisibility(View.VISIBLE);
    }

    private void processUpdateNote(View v) {
        blindSaveButton();
        hideKeyboard(v);

        if (note == null) return;

        String title   = txtTitle.getText().toString().trim();
        String content = txtContent.getText().toString().trim();
        String currentDateTime = getCurrentDateTime();
        String reminderTime = (calendar != null) ? ConvertTime.parseString(calendar) : "";

        Note noteUpdate = new Note(
                note.getId(),
                title,
                content,
                note.getCreatedAt(),
                currentDateTime,
                imgPath,
                reminderTime
        );

        boolean updated = noteBUS.update(noteUpdate);

        if (updated) {
            String oldReminder = note.getReminderTime() == null ? "" : note.getReminderTime();
            if (!reminderTime.equals(oldReminder)) {
                cancelNotification(note.getId());
                if (calendar != null) {
                    scheduleNotification(note.getId(), calendar.getTimeInMillis(), content);
                }
            }

            // Gửi bản cập nhật lên server (nếu đã đăng nhập)
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            int userId = prefs.getInt("user_id", -1);

            if (userId != -1) {
                ApiClient.saveNote(
                        userId,
                        note.getId(),      // update ghi chú đã có id
                        title,
                        content,
                        false,             // isBold
                        null,              // color
                        reminderTime.isEmpty() ? null : reminderTime,
                        new Callback() {
                            @Override
                            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                            }

                            @Override
                            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                                response.close();
                            }
                        }
                );
            }

            Toast.makeText(getBaseContext(), "Đã cập nhật ghi chú!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }


    private void processSaveNote(View v) {
        blindSaveButton();
        hideKeyboard(v);

        String title   = txtTitle.getText().toString().trim();
        String content = txtContent.getText().toString().trim();
        if (title.isEmpty() && content.isEmpty()) return;

        String currentDateTime = getCurrentDateTime();
        String reminderTime = (calendar != null) ? ConvertTime.parseString(calendar) : "";

        // 1. Lưu local như cũ
        Note newNote = new Note(
                title,
                content,
                currentDateTime,
                currentDateTime,
                imgPath,
                reminderTime
        );
        noteBUS.insert(newNote);
        Note noteCreate = noteBUS.insert(newNote);

        if (calendar != null && noteCreate != null) {
            scheduleNotification(noteCreate.getId(), calendar.getTimeInMillis(), content);
        }

        // 2. Gửi lên server nếu đã đăng nhập
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);
        if (userId != -1) {
            ApiClient.saveNote(
                    userId,
                    0,              // tạo mới
                    title,
                    content,
                    false,
                    null,
                    reminderTime.isEmpty() ? null : reminderTime,
                    new okhttp3.Callback() {
                        @Override public void onFailure(@NonNull Call call, @NonNull IOException e) { }
                        @Override public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                            response.close();
                        }
                    }
            );
        }

        Toast.makeText(this, "Đã lưu ghi chú!", Toast.LENGTH_SHORT).show();
        finish();
    }



    @Override
    protected void onPause() {
        super.onPause();

        String title = txtTitle.getText().toString().trim();
        String content = txtContent.getText().toString().trim();
        if (title.isEmpty() && content.isEmpty()) return;

        String currentDateTime = getCurrentDateTime();
        String reminderTime = (calendar != null) ? ConvertTime.parseString(calendar) : "";

        if ("create".equalsIgnoreCase(action)) {
            Note newNote = new Note(
                    title,
                    content,
                    currentDateTime,
                    currentDateTime,
                    imgPath,
                    reminderTime
            );
            noteBUS.insert(newNote);
        } else if (note != null) {
            Note noteUpdate = new Note(
                    note.getId(),
                    title,
                    content,
                    note.getCreatedAt(),
                    currentDateTime,
                    imgPath,
                    reminderTime
            );
            noteBUS.update(noteUpdate);
        }
    }

    private void hideKeyboard(View view) {
        InputMethodManager imm =
                (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
        if (imm != null && view != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private String getCurrentDateTime() {
        SimpleDateFormat dateFormat =
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return dateFormat.format(new Date());
    }

    private void selectImage() {
        Intent intent =
                new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, REQUEST_CODE_SELECT_IMAGE);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_SELECT_IMAGE
                && resultCode == Activity.RESULT_OK
                && data != null) {
            Uri selectImageUri = data.getData();
            if (selectImageUri != null) {
                try {
                    InputStream inputStream =
                            getContentResolver().openInputStream(selectImageUri);
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    imgNote.setImageBitmap(bitmap);
                    imgNote.setVisibility(View.VISIBLE);
                    imgPath = getPath(selectImageUri);
                } catch (Exception exception) {
                    Toast.makeText(this,
                            exception.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        }
        // Ảnh chụp từ camera (thumbnail)
        if (requestCode == REQUEST_CODE_TAKE_PHOTO
                && resultCode == Activity.RESULT_OK
                && data != null) {

            Bitmap bitmap = (Bitmap) data.getExtras().get("data");
            if (bitmap != null) {
                imgNote.setImageBitmap(bitmap);
                imgNote.setVisibility(View.VISIBLE);

                // lưu bitmap vào MediaStore để có path lưu kèm note
                String inserted = MediaStore.Images.Media.insertImage(
                        getContentResolver(), bitmap, "note_photo", null);
                if (inserted != null) {
                    imgPath = inserted;   // lưu lại để NoteBUS ghi vào DB
                }
            }
        }
    }

    private String getPath(Uri contentUri) {
        String filepath;
        Cursor cursor = getContentResolver()
                .query(contentUri, null, null, null, null);
        if (cursor == null) {
            filepath = contentUri.getPath();
        } else {
            cursor.moveToFirst();
            int index = cursor.getColumnIndex("_data");
            if (index != -1) {
                filepath = cursor.getString(index);
            } else {
                filepath = contentUri.getPath();
            }
            cursor.close();
        }
        return filepath;
    }

    private void showDateTimePicker() {
        if ("create".equalsIgnoreCase(action) || calendar == null) {
            calendar = Calendar.getInstance();
        }
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    showTimePicker();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute);
                    txtTimeNoti.setText("Nhắc tôi vào lúc " + ConvertTime.parseString(calendar));
                    txtTimeNoti.setVisibility(View.VISIBLE);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void scheduleNotification(int noteId,
                                      long timeInMillis,
                                      String notificationContent) {
        Intent notificationIntent =
                new Intent(this, NotificationReceiver.class);
        notificationIntent.putExtra("content", notificationContent);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                noteId,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager =
                (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        if (alarmManager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent);
        } else {
            alarmManager.set(
                    AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent);
        }
    }

    private void cancelNotification(int noteId) {
        Intent notificationIntent =
                new Intent(this, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                noteId,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        AlarmManager alarmManager =
                (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }

    public void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "NOTE_APP";
            String description = "NOTE_APP";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel =
                    new NotificationChannel("NOTE_APP", name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager =
                    getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}
