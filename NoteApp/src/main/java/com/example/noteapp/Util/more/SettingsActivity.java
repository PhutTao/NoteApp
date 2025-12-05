package com.example.noteapp.Util.more;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.noteapp.R;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREF_NAME           = "app_settings";
    private static final String KEY_ADD_AT_END      = "add_at_end";
    private static final String KEY_MOVE_CHECKED    = "move_checked_down";
    private static final String KEY_PREVIEW_LINK    = "preview_link";
    private static final String KEY_SHARE_ENABLED   = "share_enabled";

    private Switch swAddAtEnd, swMoveCheckedDown, swPreviewLink, swShare;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // top bar
        ImageView btnClose = findViewById(R.id.btnClose);
        TextView tvTitle   = findViewById(R.id.tvTitle);
        tvTitle.setText("Cài đặt");
        btnClose.setOnClickListener(v -> onBackPressed());

        // switches
        swAddAtEnd        = findViewById(R.id.switchAddAtEnd);
        swMoveCheckedDown = findViewById(R.id.switchMoveCheckedDown);
        swPreviewLink     = findViewById(R.id.switchPreviewLink);
        swShare           = findViewById(R.id.switchShare);

        loadSettings();
        bindEvents();

        // phiên bản chỉ hiển thị text, nếu muốn bạn có thể lấy từ BuildConfig.VERSION_NAME
        TextView tvVersion = findViewById(R.id.tvAppVersion);
        // tvVersion.setText(BuildConfig.VERSION_NAME);
    }

    private void loadSettings() {
        swAddAtEnd.setChecked(prefs.getBoolean(KEY_ADD_AT_END, true));
        swMoveCheckedDown.setChecked(prefs.getBoolean(KEY_MOVE_CHECKED, true));
        swPreviewLink.setChecked(prefs.getBoolean(KEY_PREVIEW_LINK, true));
        swShare.setChecked(prefs.getBoolean(KEY_SHARE_ENABLED, true));
    }

    private void bindEvents() {
        swAddAtEnd.setOnCheckedChangeListener(
                (buttonView, isChecked) ->
                        prefs.edit().putBoolean(KEY_ADD_AT_END, isChecked).apply());

        swMoveCheckedDown.setOnCheckedChangeListener(
                (buttonView, isChecked) ->
                        prefs.edit().putBoolean(KEY_MOVE_CHECKED, isChecked).apply());

        swPreviewLink.setOnCheckedChangeListener(
                (buttonView, isChecked) ->
                        prefs.edit().putBoolean(KEY_PREVIEW_LINK, isChecked).apply());

        swShare.setOnCheckedChangeListener(
                (buttonView, isChecked) ->
                        prefs.edit().putBoolean(KEY_SHARE_ENABLED, isChecked).apply());
    }
}
