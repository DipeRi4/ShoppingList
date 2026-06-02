package com.example.shoppinglist.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.shoppinglist.R;
import com.example.shoppinglist.adapters.ShoppingAdapter;
import com.example.shoppinglist.data.DatabaseHelper;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ShoppingAdapter adapter;
    private DatabaseHelper dbHelper;
    private Cursor cursor;
    private TextView emptyHint;
    private String currentUsername;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Получаем имя пользователя и его ID из SharedPreferences
        SharedPreferences prefs = getSharedPreferences("shopping_prefs", MODE_PRIVATE);
        currentUsername = prefs.getString("current_user", "Гость");
        currentUserId = prefs.getInt("current_user_id", -1);

        // Если пользователь не найден (первый запуск), переходим на экран выбора
        if (currentUserId == -1) {
            startActivity(new Intent(this, UserListActivity.class));
            finish();
            return;
        }

        // Настройка Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Привет, " + currentUsername + "!");
        }

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        emptyHint = findViewById(R.id.emptyHint);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadData();

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddItemActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });
    }

    private void loadData() {
        try {
            cursor = dbHelper.getAllItemsWithCategory(currentUserId);
            adapter = new ShoppingAdapter(this, cursor, new ShoppingAdapter.OnItemActionListener() {
                @Override
                public void onToggleBought(int itemId, boolean isBought) {
                    try {
                        dbHelper.toggleBought(itemId, isBought);
                        refreshData();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(MainActivity.this, "Ошибка при обновлении", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onDelete(int itemId) {
                    try {
                        dbHelper.deleteItem(itemId);
                        refreshData();
                        Toast.makeText(MainActivity.this, "Товар удалён", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(MainActivity.this, "Ошибка при удалении", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            recyclerView.setAdapter(adapter);

            checkIfEmpty();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkIfEmpty() {
        if (cursor != null && cursor.getCount() == 0) {
            emptyHint.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyHint.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void refreshData() {
        runOnUiThread(() -> {
            try {
                Cursor newCursor = dbHelper.getAllItemsWithCategory(currentUserId);
                adapter.changeCursor(newCursor);
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
                cursor = newCursor;
                checkIfEmpty();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cursor != null && !cursor.isClosed()) {
            cursor.close();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            // Открываем список пользователей
            startActivity(new Intent(this, UserListActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}