package com.example.noteapp.Util;

public class ApiConfig {

    // Emulator Android: 10.0.2.2 trỏ về localhost máy tính
    public static final String BASE_URL = "http://10.0.2.2:8000/";

    public static final String LOGIN_URL    = BASE_URL + "login.php";
    public static final String REGISTER_URL = BASE_URL + "register.php";

    // nếu sau này có thêm:
    public static final String GET_NOTE_URL    = BASE_URL + "get_note.php";
    public static final String GET_NOTES_URL = BASE_URL + "get_notes.php";
    public static final String SAVE_NOTE_URL = BASE_URL + "save_note.php";
}
