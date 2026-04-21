package com.example.mycalendar.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.mycalendar.utils.Constants;

import java.util.concurrent.atomic.AtomicInteger;

public class DatabaseHelper extends SQLiteOpenHelper {
    
    private static final String TAG = "DatabaseHelper";
    
    private static volatile DatabaseHelper instance;
    private static final Object LOCK = new Object();
    
    private final AtomicInteger openCounter = new AtomicInteger(0);
    private SQLiteDatabase database;
    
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
            + Constants.COLUMN_REPEAT_END_TYPE + " INTEGER DEFAULT 0, "
            + Constants.COLUMN_REPEAT_END_COUNT + " INTEGER DEFAULT 0, "
            + Constants.COLUMN_REPEAT_END_DATE + " INTEGER DEFAULT 0, "
            + Constants.COLUMN_REPEAT_WEEKDAYS + " INTEGER DEFAULT " + Constants.WEEKDAY_MASK_ALL + ", "
            + Constants.COLUMN_REPEAT_MONTH_DAY + " INTEGER DEFAULT -1, "
            + Constants.COLUMN_REPEAT_OCCURRENCES + " INTEGER DEFAULT 0, "
            + Constants.COLUMN_EVENT_COLOR + " INTEGER DEFAULT 0, "
            + Constants.COLUMN_CREATED_AT + " INTEGER NOT NULL, "
            + Constants.COLUMN_UPDATED_AT + " INTEGER NOT NULL, "
            + Constants.COLUMN_IS_ENABLED + " INTEGER DEFAULT 1"
            + ")";
    
    private DatabaseHelper(Context context) {
        super(context.getApplicationContext(), Constants.DATABASE_NAME, null, Constants.DATABASE_VERSION);
    }
    
    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (LOCK) {
                if (instance == null) {
                    instance = new DatabaseHelper(context);
                }
            }
        }
        return instance;
    }
    
    public static boolean isInstanceInitialized() {
        return instance != null;
    }
    
    public synchronized SQLiteDatabase getWritableDatabaseWithCounter() {
        int count = openCounter.incrementAndGet();
        Log.d(TAG, "getWritableDatabase - 打开计数: " + count);
        
        if (count == 1 || database == null || !database.isOpen()) {
            database = getWritableDatabase();
        }
        return database;
    }
    
    public synchronized SQLiteDatabase getReadableDatabaseWithCounter() {
        int count = openCounter.incrementAndGet();
        Log.d(TAG, "getReadableDatabase - 打开计数: " + count);
        
        if (count == 1 || database == null || !database.isOpen()) {
            database = getReadableDatabase();
        }
        return database;
    }
    
    public synchronized void closeDatabase() {
        int count = openCounter.decrementAndGet();
        Log.d(TAG, "closeDatabase - 剩余计数: " + count);
        
        if (count <= 0 && database != null && database.isOpen()) {
            try {
                database.close();
                database = null;
                openCounter.set(0);
                Log.d(TAG, "数据库已关闭");
            } catch (Exception e) {
                Log.e(TAG, "关闭数据库时出错", e);
            }
        }
    }
    
    public synchronized void forceCloseAll() {
        Log.w(TAG, "强制关闭所有数据库连接");
        if (database != null && database.isOpen()) {
            try {
                database.close();
            } catch (Exception e) {
                Log.e(TAG, "强制关闭数据库时出错", e);
            }
        }
        database = null;
        openCounter.set(0);
    }
    
    public static void resetInstance() {
        synchronized (LOCK) {
            if (instance != null) {
                instance.forceCloseAll();
                instance = null;
                Log.w(TAG, "DatabaseHelper 单例已重置");
            }
        }
    }
    
    public boolean isDatabaseOpen() {
        return database != null && database.isOpen();
    }
    
    public int getOpenCount() {
        return openCounter.get();
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_EVENTS);
        Log.d(TAG, "数据库表创建完成");
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "升级数据库从版本 " + oldVersion + " 到 " + newVersion);
        
        if (oldVersion < 2) {
            Log.d(TAG, "升级到版本 2，添加重复相关字段");
            
            try {
                db.execSQL("ALTER TABLE " + Constants.TABLE_EVENTS + " ADD COLUMN " 
                        + Constants.COLUMN_REPEAT_END_TYPE + " INTEGER DEFAULT 0");
            } catch (Exception e) {
                Log.w(TAG, "列 " + Constants.COLUMN_REPEAT_END_TYPE + " 可能已存在", e);
            }
            
            try {
                db.execSQL("ALTER TABLE " + Constants.TABLE_EVENTS + " ADD COLUMN " 
                        + Constants.COLUMN_REPEAT_END_COUNT + " INTEGER DEFAULT 0");
            } catch (Exception e) {
                Log.w(TAG, "列 " + Constants.COLUMN_REPEAT_END_COUNT + " 可能已存在", e);
            }
            
            try {
                db.execSQL("ALTER TABLE " + Constants.TABLE_EVENTS + " ADD COLUMN " 
                        + Constants.COLUMN_REPEAT_END_DATE + " INTEGER DEFAULT 0");
            } catch (Exception e) {
                Log.w(TAG, "列 " + Constants.COLUMN_REPEAT_END_DATE + " 可能已存在", e);
            }
            
            try {
                db.execSQL("ALTER TABLE " + Constants.TABLE_EVENTS + " ADD COLUMN " 
                        + Constants.COLUMN_REPEAT_WEEKDAYS + " INTEGER DEFAULT " + Constants.WEEKDAY_MASK_ALL);
            } catch (Exception e) {
                Log.w(TAG, "列 " + Constants.COLUMN_REPEAT_WEEKDAYS + " 可能已存在", e);
            }
            
            try {
                db.execSQL("ALTER TABLE " + Constants.TABLE_EVENTS + " ADD COLUMN " 
                        + Constants.COLUMN_REPEAT_MONTH_DAY + " INTEGER DEFAULT -1");
            } catch (Exception e) {
                Log.w(TAG, "列 " + Constants.COLUMN_REPEAT_MONTH_DAY + " 可能已存在", e);
            }
            
            try {
                db.execSQL("ALTER TABLE " + Constants.TABLE_EVENTS + " ADD COLUMN " 
                        + Constants.COLUMN_REPEAT_OCCURRENCES + " INTEGER DEFAULT 0");
            } catch (Exception e) {
                Log.w(TAG, "列 " + Constants.COLUMN_REPEAT_OCCURRENCES + " 可能已存在", e);
            }
            
            Log.d(TAG, "版本 2 升级完成，添加了 6 个新字段");
        }
        
        if (oldVersion < 3) {
            // 未来版本 3 的升级逻辑
        }
    }
    
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "降级数据库从版本 " + oldVersion + " 到 " + newVersion);
        
        if (oldVersion > 2 && newVersion <= 2) {
            Log.w(TAG, "降级到版本 2 或更低，需要处理新增列");
            
            try {
                String tempTable = Constants.TABLE_EVENTS + "_temp";
                
                db.execSQL("DROP TABLE IF EXISTS " + tempTable);
                
                db.execSQL("CREATE TABLE " + tempTable + " AS SELECT "
                        + Constants.COLUMN_ID + ", "
                        + Constants.COLUMN_TITLE + ", "
                        + Constants.COLUMN_DESCRIPTION + ", "
                        + Constants.COLUMN_LOCATION + ", "
                        + Constants.COLUMN_START_TIME + ", "
                        + Constants.COLUMN_END_TIME + ", "
                        + Constants.COLUMN_REMINDER_TYPE + ", "
                        + Constants.COLUMN_REMINDER_TIME + ", "
                        + Constants.COLUMN_REPEAT_TYPE + ", "
                        + Constants.COLUMN_EVENT_COLOR + ", "
                        + Constants.COLUMN_CREATED_AT + ", "
                        + Constants.COLUMN_UPDATED_AT + ", "
                        + Constants.COLUMN_IS_ENABLED
                        + " FROM " + Constants.TABLE_EVENTS);
                
                db.execSQL("DROP TABLE " + Constants.TABLE_EVENTS);
                
                db.execSQL("ALTER TABLE " + tempTable + " RENAME TO " + Constants.TABLE_EVENTS);
                
                Log.d(TAG, "降级完成，已删除版本 2 新增的列，保留了核心数据");
                
            } catch (Exception e) {
                Log.e(TAG, "优雅降级失败，尝试删除重建", e);
                
                db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_EVENTS);
                onCreate(db);
            }
        } else {
            Log.w(TAG, "其他降级场景，删除重建");
            db.execSQL("DROP TABLE IF EXISTS " + Constants.TABLE_EVENTS);
            onCreate(db);
        }
    }
    
    @Override
    public synchronized void close() {
        closeDatabase();
    }
}
