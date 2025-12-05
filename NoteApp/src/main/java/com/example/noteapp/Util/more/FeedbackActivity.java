package com.example.noteapp.Util.more;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.noteapp.R;

public class FeedbackActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_feedback);

        Button btnSend = findViewById(R.id.btnSendFeedback);
        btnSend.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:")); // để trống, user tự chọn mail
            intent.putExtra(Intent.EXTRA_SUBJECT, "Phản hồi NoteApp");
            startActivity(Intent.createChooser(intent, "Gửi phản hồi"));
        });
    }
}
