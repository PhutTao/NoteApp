package com.example.noteapp.GUI;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.noteapp.BUS.NoteBUS;
import com.example.noteapp.DTO.Note;
import com.example.noteapp.DatabaseHelper;
import com.example.noteapp.GUI.CustomView.DrawingNoteActivity;
import com.example.noteapp.GUI.Voice.VoiceToTextActivity;
import com.example.noteapp.R;
import com.example.noteapp.Util.ApiClient;
import com.example.noteapp.Util.AuthManager;
/*import com.example.noteapp.Util.DatabaseHelper;*/
import com.example.noteapp.Util.UserSession;
import com.example.noteapp.Util.more.TrashActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import okhttp3.Callback;
import okhttp3.Response;
import okhttp3.Call;

import com.example.noteapp.Util.label.CreateLabelActivity;
import com.example.noteapp.Util.label.ManageLabelsActivity;
import com.example.noteapp.Util.more.ArchiveActivity;
import com.example.noteapp.Util.more.SettingsActivity;
import com.example.noteapp.Util.more.FeedbackActivity;
import com.example.noteapp.Util.more.HelpActivity;



public class MainActivity extends AppCompatActivity {

    private FloatingActionButton btnAdd;
    private SearchView searchView;
    private RecyclerView listNoteUI;
    private NoteAdapter adapter;
    private NoteBUS noteBUS;
    private boolean isLoggedIn = false;
    private String currentFullName = "";
    private String currentEmail = "";
    private ImageButton btnMenu, btnLogin;
    private NavigationView navigationView;
    private DrawerLayout drawerLayout;
    private UserSession userSession;
    private AuthManager authManager;
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;
    private LinearLayout btnChecklist, btnDraw, btnAudio, btnImage;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        btnChecklist = findViewById(R.id.btnBottomChecklist);
        btnDraw      = findViewById(R.id.btnBottomDraw);
        btnAudio     = findViewById(R.id.btnBottomAudio);
        btnImage     = findViewById(R.id.btnBottomImage);


        // Khởi tạo SQLite (hỗ trợ ContentProvider)
        dbHelper = new DatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        initView();
        noteBUS = new NoteBUS(getContentResolver());
        loadUserInfo();
        checkPermission();
        addEvent();
        setupSearch();

        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        btnLogin.setOnClickListener(v -> {
            if (isLoggedIn) {
                showAccountDialog();
            } else {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            if (adapter != null) adapter.setList(new ArrayList<>());
        } else {
            loadNotesFromServer(userId);
        }

        try {
            ApiClient.getNotes(userId, new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    // xử lý lỗi mạng
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    String resp = response.body() != null ? response.body().string() : "";
                    try {
                        JSONObject obj = new JSONObject(resp);
                        boolean success = obj.optBoolean("success", false);
                        if (!success) return;

                        JSONArray arr = obj.optJSONArray("notes");
                        List<Note> list = new ArrayList<>();
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject n = arr.getJSONObject(i);
                                // map JSON -> DTO Note
                            }
                        }

                        runOnUiThread(() -> {
                            // gán list vào adapter RecyclerView
                        });

                    } catch (Exception e) { /* ... */ }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();   // hoặc để trống nếu không cần
        }

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(navigationView));

        navigationView.setNavigationItemSelectedListener(item -> {
            handleNavigationClick(item);
            drawerLayout.closeDrawers();
            return true;
        });
    }

    private void loadUserInfo() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId != -1) {
            isLoggedIn = true;
            currentFullName = prefs.getString("full_name", "");
            currentEmail = prefs.getString("email", "");
        } else {
            isLoggedIn = false;
            currentFullName = "";
            currentEmail = "";
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserInfo();
        updateHeaderUserInfo();

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);
        if (userId != -1) {
            loadNotesFromServer(userId);    // tải từ server
        } else {
            if (adapter != null) adapter.setList(new ArrayList<>());
        }
    }

    private void loadNotesFromServer(int userId) {
        if (userId == -1) {
            if (adapter != null) adapter.setList(Collections.emptyList());
            return;
        }

        ApiClient.getNotes(userId, new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                // có thể giữ nguyên local, hoặc set rỗng
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String resp = response.body() != null ? response.body().string() : "";
                try {
                    JSONObject obj = new JSONObject(resp);
                    boolean success = obj.optBoolean("success", false);
                    if (!success) return;

                    JSONArray arr = obj.optJSONArray("notes");
                    List<Note> list = new ArrayList<>();
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject n = arr.getJSONObject(i);
                            Note note = new Note();
                            note.setId(n.getInt("note_id"));
                            note.setTitle(n.optString("title", ""));
                            note.setContent(n.optString("content", ""));
                            list.add(note);
                        }
                    }

                    runOnUiThread(() -> {
                        if (adapter == null) {
                            if (noteBUS == null) {
                                noteBUS = new NoteBUS(getContentResolver());
                            }
                            adapter = new NoteAdapter(MainActivity.this, list, noteBUS);
                            listNoteUI.setLayoutManager(new LinearLayoutManager(MainActivity.this));
                            listNoteUI.setAdapter(adapter);
                        } else {
                            adapter.setList(list);
                        }
                    });

                } catch (Exception ignored) { }
            }
        });
    }

    private void setupRecyclerView() {
        // luôn tạo BUS mới => đọc dữ liệu mới nhất từ ContentProvider
        noteBUS = new NoteBUS(getContentResolver());
        List<Note> allNotes = noteBUS.getAll();

        if (adapter == null) {
            adapter = new NoteAdapter(this, allNotes, noteBUS);
            listNoteUI.setLayoutManager(new LinearLayoutManager(this));
            listNoteUI.setAdapter(adapter);
        } else {
            adapter.setList(allNotes);
        }
    }

    private void initView() {
        btnAdd = findViewById(R.id.btnAdd);
        btnLogin = findViewById(R.id.btnLogin);
        btnMenu = findViewById(R.id.btnMenu);
        searchView = findViewById(R.id.searchView);
        listNoteUI = findViewById(R.id.rcvNotes);
        navigationView = findViewById(R.id.navigationView);
        drawerLayout = findViewById(R.id.drawerLayout);
    }

    private void checkPermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 100);
        }
    }

    private void addEvent() {
        // Nút dấu +: tạo ghi chú mới bình thường (không ảnh)
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NewNote.class);
            intent.putExtra("action", "create");
            startActivity(intent);
        });

        // Nút Bản vẽ
        btnDraw.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, DrawingNoteActivity.class);
            startActivity(i);
        });

        // Nút Ghi âm
        btnAudio.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, VoiceToTextActivity.class);
            startActivity(i);
        });

        // Nút Hình ảnh: CHỈ nút này mới mở chọn ảnh rồi chuyển vào NewNote
        btnImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, "Chọn ảnh"), 2001);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 2001 && resultCode == RESULT_OK && data != null) {
            Uri img = data.getData();
            if (img != null) {
                Intent i = new Intent(MainActivity.this, NewNote.class);
                i.putExtra("action", "create");
                i.putExtra("image_uri", img.toString());
                startActivity(i);
            }
        }
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return false;
            }
        });
    }

    public void onDelete(Note note) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Xóa ghi chú")
                .setMessage("Bạn có chắc muốn xóa ghi chú này?")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("OK", (dialog, which) -> {
                    // 1. Xóa trong DB local
                    noteBUS.delete(note.getId());

                    // 2. Xóa trên giao diện
                    adapter.removeNote(note);

                    // 3. (nếu có API) gọi ApiClient.deleteNote(note.getServerId()...) ở đây
                })
                .show();
    }

    private void filter(String newText) {
        if (noteBUS == null) {
            noteBUS = new NoteBUS(getContentResolver());
        }

        if (newText == null || newText.trim().isEmpty()) {
            if (adapter != null) adapter.setList(noteBUS.getAll());
            return;
        }

        List<Note> filterList = noteBUS.search(newText);
        if (adapter != null) {
            adapter.setList(filterList);
        }
    }

    private void handleNavigationClick(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_notes) {
            // Lưu ý: tất cả ghi chú
            showAllNotes();

        } else if (id == R.id.nav_reminders) {
            // Lời nhắc: chỉ ghi chú có reminderTime
            showReminderNotes();

        } else if (id == R.id.nav_create_label) {
            // Tạo nhãn mới
            startActivity(new Intent(this, CreateLabelActivity.class));

        } else if (id == R.id.nav_manage_labels) {
            // Quản lý nhãn
            startActivity(new Intent(this, ManageLabelsActivity.class));

        } else if (id == R.id.nav_archive) {
            // Lưu trữ
            startActivity(new Intent(this, ArchiveActivity.class));

        } else if (id == R.id.nav_trash) {
            // Thùng rác
            startActivity(new Intent(this, TrashActivity.class));

        } else if (id == R.id.nav_settings) {
            // Cài đặt
            startActivity(new Intent(this, SettingsActivity.class));

        } else if (id == R.id.nav_feedback) {
            // Phản hồi
            startActivity(new Intent(this, FeedbackActivity.class));

        } else if (id == R.id.nav_help) {
            // Trợ giúp
            startActivity(new Intent(this, HelpActivity.class));
        }
        else if (id == R.id.nav_admin) {
            startActivity(new Intent(this, com.example.noteapp.Util.Admin.AdminActivity.class));
        }
    }

    private void showAllNotes() {
        if (noteBUS == null) {
            noteBUS = new NoteBUS(getContentResolver());
        }
        List<Note> allNotes = noteBUS.getAll();

        if (adapter == null) {
            adapter = new NoteAdapter(this, allNotes, noteBUS);
            listNoteUI.setLayoutManager(new LinearLayoutManager(this));
            listNoteUI.setAdapter(adapter);
        } else {
            adapter.setList(allNotes);
        }
    }

    private void showReminderNotes() {
        if (noteBUS == null) {
            noteBUS = new NoteBUS(getContentResolver());
        }
        List<Note> allNotes = noteBUS.getAll();
        List<Note> reminderNotes = new ArrayList<>();

        for (Note n : allNotes) {
            String rt = n.getReminderTime();
            if (rt != null && !rt.trim().isEmpty()) {
                reminderNotes.add(n);
            }
        }

        if (adapter == null) {
            adapter = new NoteAdapter(this, reminderNotes, noteBUS);
            listNoteUI.setLayoutManager(new LinearLayoutManager(this));
            listNoteUI.setAdapter(adapter);
        } else {
            adapter.setList(reminderNotes);
        }
    }


    private void updateHeaderUserInfo() {
        if (navigationView == null) return;

        // Lấy view header từ NavigationView
        View headerView = navigationView.getHeaderView(0);
        TextView tvName = headerView.findViewById(R.id.tvUserName);
        TextView tvEmail = headerView.findViewById(R.id.tvUserEmail);
        findViewById(R.id.btnBottomDraw);

        if (!isLoggedIn || currentEmail.isEmpty()) {
            tvName.setText("Khách");
            tvEmail.setText("Chưa đăng nhập");
        } else {
            tvName.setText(currentFullName.isEmpty() ? "Người dùng" : currentFullName);
            tvEmail.setText(currentEmail);
        }
    }

    private void showAccountDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_account_info);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setBackgroundDrawableResource(android.R.color.transparent);
        }

        ImageView imgAvatar = dialog.findViewById(R.id.imgAvatar);
        TextView tvName = dialog.findViewById(R.id.tvName);
        TextView tvEmail = dialog.findViewById(R.id.tvEmail);
        Button btnManageAccount = dialog.findViewById(R.id.btnManageAccount);
        Button btnLogout = dialog.findViewById(R.id.btnLogout);

        // dùng dữ liệu từ SharedPreferences
        tvName.setText(currentFullName.isEmpty() ? "Người dùng" : currentFullName);
        tvEmail.setText(currentEmail.isEmpty() ? "Chưa có email" : currentEmail);

        btnManageAccount.setOnClickListener(v -> {
            Toast.makeText(this, "Mở trang quản lý tài khoản...", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        btnLogout.setOnClickListener(v -> {
            // 1. Xóa thông tin đăng nhập
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            prefs.edit().clear().apply();

            // 2. Xóa toàn bộ note trong DB cục bộ (SQLite / ContentProvider)
            NoteBUS noteBUS = new NoteBUS(getContentResolver());
            noteBUS.deleteAll();   // tự thêm hàm này ở NoteBUS

            // 3. Clear list trên màn hình
            if (adapter != null) {
                adapter.setList(new ArrayList<>());   // hoặc Collections.emptyList()
            }

            isLoggedIn = false;
            currentFullName = "";
            currentEmail = "";

            Toast.makeText(this, "Đã đăng xuất", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }
}