package com.example.shoppinglist.activities;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.shoppinglist.R;
import com.example.shoppinglist.data.DatabaseHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddItemActivity extends AppCompatActivity {
    private EditText etItemName;
    private Spinner spinnerCategory;
    private Button btnSave;
    private DatabaseHelper dbHelper;
    private Map<String, Integer> categoryMap;
    private List<String> categoryNames;
    private int userId;

    private Map<String, String> categoryHints;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        // Получаем ID пользователя
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Настройка Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Добавление товара");
        }

        etItemName = findViewById(R.id.etItemName);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);
        dbHelper = new DatabaseHelper(this);
        categoryMap = new HashMap<>();
        categoryNames = new ArrayList<>();

        initCategoryHints();
        loadCategoriesToSpinner();

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                String selectedCategory = categoryNames.get(position);
                updateHintForCategory(selectedCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnSave.setOnClickListener(v -> saveItem());
    }

    private void initCategoryHints() {
        categoryHints = new HashMap<>();
        categoryHints.put("🥑 Продукты", "Например: Хлеб, Яйца");
        categoryHints.put("🧹 Дом", "Например: Мыло, Губки");
        categoryHints.put("💊 Аптека", "Например: Бинт, Витамины");
        categoryHints.put("🎁 Разное", "Например: Батарейки, Подарок");
    }

    private void updateHintForCategory(String category) {
        String hint = categoryHints.get(category);
        if (hint != null) {
            etItemName.setHint(hint);
        } else {
            etItemName.setHint("Введите название товара");
        }
    }

    private void loadCategoriesToSpinner() {
        Cursor cursor = dbHelper.getAllCategories();
        categoryNames.clear();
        categoryMap.clear();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CAT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CAT_NAME));
                categoryNames.add(name);
                categoryMap.put(name, id);
            } while (cursor.moveToNext());
            cursor.close();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        if (!categoryNames.isEmpty()) {
            updateHintForCategory(categoryNames.get(0));
        }
    }

    private void saveItem() {
        String itemName = etItemName.getText().toString().trim();

        if (itemName.isEmpty()) {
            etItemName.setError("Введите название товара");
            return;
        }

        if (categoryNames.isEmpty()) {
            Toast.makeText(this, "Нет доступных категорий", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedCategory = (String) spinnerCategory.getSelectedItem();
        Integer categoryId = categoryMap.get(selectedCategory);

        if (categoryId == null) {
            Toast.makeText(this, "Выберите категорию", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.addItem(itemName, categoryId, userId);
        if (success) {
            Toast.makeText(this, "Товар \"" + itemName + "\" добавлен в \"" + selectedCategory + "\"", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Ошибка при добавлении товара", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}