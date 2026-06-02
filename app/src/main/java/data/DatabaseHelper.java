package com.example.shoppinglist.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "shopping.db";
    private static final int DATABASE_VERSION = 3;

    // Таблица категорий
    public static final String TABLE_CATEGORIES = "categories";
    public static final String COL_CAT_ID = "_id";
    public static final String COL_CAT_NAME = "name";

    // Таблица товаров
    public static final String TABLE_ITEMS = "items";
    public static final String COL_ITEM_ID = "_id";
    public static final String COL_ITEM_NAME = "name";
    public static final String COL_ITEM_CATEGORY_ID = "category_id";
    public static final String COL_ITEM_IS_BOUGHT = "is_bought";
    public static final String COL_ITEM_USER_ID = "user_id";

    // Таблица пользователей
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "_id";
    public static final String COL_USER_NAME = "username";
    public static final String COL_USER_CREATED = "created_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Создание таблицы категорий
        String createCategories = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                COL_CAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CAT_NAME + " TEXT NOT NULL UNIQUE)";
        db.execSQL(createCategories);

        // Создание таблицы пользователей
        String createUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT NOT NULL UNIQUE, " +
                COL_USER_CREATED + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createUsers);

        // Создание таблицы товаров (с привязкой к пользователю)
        String createItems = "CREATE TABLE " + TABLE_ITEMS + " (" +
                COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ITEM_NAME + " TEXT NOT NULL, " +
                COL_ITEM_CATEGORY_ID + " INTEGER NOT NULL, " +
                COL_ITEM_IS_BOUGHT + " INTEGER DEFAULT 0, " +
                COL_ITEM_USER_ID + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_ITEM_CATEGORY_ID + ") REFERENCES " +
                TABLE_CATEGORIES + "(" + COL_CAT_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COL_ITEM_USER_ID + ") REFERENCES " +
                TABLE_USERS + "(" + COL_USER_ID + ") ON DELETE CASCADE)";
        db.execSQL(createItems);

        // Добавляем стандартные категории
        insertDefaultCategories(db);

        // Добавляем тестового пользователя
        db.execSQL("INSERT OR IGNORE INTO " + TABLE_USERS + "(" + COL_USER_NAME + ") VALUES('Анна')");
        db.execSQL("INSERT OR IGNORE INTO " + TABLE_USERS + "(" + COL_USER_NAME + ") VALUES('Максим')");
        db.execSQL("INSERT OR IGNORE INTO " + TABLE_USERS + "(" + COL_USER_NAME + ") VALUES('Елена')");
    }

    private void insertDefaultCategories(SQLiteDatabase db) {
        String[] categories = {"🥑 Продукты", "🧹 Дом", "💊 Аптека", "🎁 Разное"};
        for (String cat : categories) {
            db.execSQL("INSERT OR IGNORE INTO " + TABLE_CATEGORIES + "(" + COL_CAT_NAME + ") VALUES('" + cat + "')");
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ============ РАБОТА С ПОЛЬЗОВАТЕЛЯМИ ============

    public Cursor getAllUsers() {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_USERS, new String[]{COL_USER_ID, COL_USER_NAME},
                null, null, null, null, COL_USER_ID + " DESC");
    }

    public boolean checkUserExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USER_NAME + " = ?", new String[]{username}, null, null, null);
        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        return exists;
    }

    public boolean addUser(String username) {
        SQLiteDatabase db = getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(COL_USER_NAME, username);
            long result = db.insert(TABLE_USERS, null, values);
            return result != -1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getUserId(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USER_NAME + " = ?", new String[]{username}, null, null, null);
        int id = -1;
        if (cursor != null && cursor.moveToFirst()) {
            id = cursor.getInt(0);
            cursor.close();
        }
        return id;
    }

    public void deleteUser(int userId) {
        SQLiteDatabase db = getWritableDatabase();
        // Сначала удаляем все товары пользователя
        db.delete(TABLE_ITEMS, COL_ITEM_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        // Затем удаляем самого пользователя
        db.delete(TABLE_USERS, COL_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
    }

    // ============ РАБОТА С ТОВАРАМИ (с привязкой к пользователю) ============

    public Cursor getAllItemsWithCategory(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT i." + COL_ITEM_ID + ", i." + COL_ITEM_NAME + ", " +
                "i." + COL_ITEM_IS_BOUGHT + ", c." + COL_CAT_NAME + " as category_name " +
                "FROM " + TABLE_ITEMS + " i " +
                "JOIN " + TABLE_CATEGORIES + " c ON i." + COL_ITEM_CATEGORY_ID + " = c." + COL_CAT_ID +
                " WHERE i." + COL_ITEM_USER_ID + " = ?" +
                " ORDER BY i." + COL_ITEM_IS_BOUGHT + " ASC, i." + COL_ITEM_ID + " ASC";
        return db.rawQuery(query, new String[]{String.valueOf(userId)});
    }

    public boolean addItem(String name, int categoryId, int userId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_NAME, name);
        values.put(COL_ITEM_CATEGORY_ID, categoryId);
        values.put(COL_ITEM_USER_ID, userId);
        long result = db.insert(TABLE_ITEMS, null, values);
        db.close();
        return result != -1;
    }

    public void toggleBought(int itemId, boolean isBought) {
        SQLiteDatabase db = getWritableDatabase();
        int value = isBought ? 1 : 0;
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_IS_BOUGHT, value);
        db.update(TABLE_ITEMS, values, COL_ITEM_ID + " = ?", new String[]{String.valueOf(itemId)});
        db.close();
    }

    public void deleteItem(int itemId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_ITEMS, COL_ITEM_ID + " = ?", new String[]{String.valueOf(itemId)});
        db.close();
    }

    public Cursor getAllCategories() {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_CATEGORIES, new String[]{COL_CAT_ID, COL_CAT_NAME},
                null, null, null, null, null);
    }
}