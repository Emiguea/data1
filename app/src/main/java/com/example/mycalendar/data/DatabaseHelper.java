package com.example.mycalendar.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.mycalendar.utils.Constants;

public class DatabaseHelper extends SQLiteOpenHelper {
    
    private static DatabaseHelper instance;
    
    private static final String CREATE_TABLE_EVENTS = "CREATE TABLE " + Constants.TABLE_EVENTS + "("
            + Constants.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + Constants.COLUMN_TITLE + " TEXT NOT NULL, "
            + Constants.COLUMN_DESCRIPTION + " TEXT, "
            + Constants.COLUMN_LOCATION + " TEXT, "
            + Constants.COLUMN_START_TIME + " INTEGER NOT NULL, "
            + Constants.COLUMN_END_TIME + " INTEGER NOT NULL, "
            + Constants.COLUMN_REMINDER_TYPE + " INTEGER DEFAULT -1, "
            + Constants.COLUMN_REMINDER_TIME + " INTEGER DEFAULT 0, "
            + Constants.COLUMN_REPEAT_TYPE + " INTEGER DEFAULT 0, "
            + Constants.COLUMN_EVENT_COLOR + " INTEGER DEFAULT 0, "
            + Constants.COLUMN_CREATED_AT + " INTEGER NOT NULL, "
            + Constants.COLUMN_UPDATED_AT + " INTEGER NOT NULL, "
            + Constants.COLUMN_IS_ENABLED + " INTEGER DEFAULT 1"
            + ")";
    
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }
    
    private DatabaseHelper(Context context) {
        super(context, Constants.DATABASE_NAME, null, Constants.DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_EVENTS);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_EVENTS);
        onCreate(db);
    }
    
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }
}
