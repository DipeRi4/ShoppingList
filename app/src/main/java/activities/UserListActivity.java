package com.example.shoppinglist.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.shoppinglist.R;
import com.example.shoppinglist.data.DatabaseHelper;
import java.util.ArrayList;
import java.util.List;

public class UserListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private EditText etNewUser;
    private Button btnAddUser;
    private DatabaseHelper dbHelper;
    private SharedPreferences prefs;
    private UserAdapter adapter;
    private List<UserItem> userList;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Выбор пользователя");
        }

        dbHelper = new DatabaseHelper(this);
        prefs = getSharedPreferences("shopping_prefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("current_user_id", -1);
        userList = new ArrayList<>();

        recyclerView = findViewById(R.id.recyclerView);
        etNewUser = findViewById(R.id.etNewUser);
        btnAddUser = findViewById(R.id.btnAddUser);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadUsers();

        btnAddUser.setOnClickListener(v -> addNewUser());
    }

    private void loadUsers() {
        userList.clear();
        Cursor cursor = dbHelper.getAllUsers();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME));
                boolean isCurrent = (id == currentUserId);
                userList.add(new UserItem(id, name, isCurrent));
            } while (cursor.moveToNext());
            cursor.close();
        }

        adapter = new UserAdapter(userList, new UserAdapter.OnUserActionListener() {
            @Override
            public void onSelectUser(int userId, String userName) {
                selectUser(userId, userName);
            }

            @Override
            public void onDeleteUser(int userId) {
                deleteUser(userId);
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void addNewUser() {
        String userName = etNewUser.getText().toString().trim();

        if (userName.isEmpty()) {
            etNewUser.setError("Введите имя");
            return;
        }

        if (dbHelper.checkUserExists(userName)) {
            Toast.makeText(this, "Пользователь уже существует", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.addUser(userName)) {
            Toast.makeText(this, "Пользователь добавлен", Toast.LENGTH_SHORT).show();
            etNewUser.setText("");
            loadUsers();
        } else {
            Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show();
        }
    }

    private void selectUser(int userId, String userName) {
        prefs.edit()
                .putString("current_user", userName)
                .putInt("current_user_id", userId)
                .apply();

        Toast.makeText(this, "Вы вошли как: " + userName, Toast.LENGTH_SHORT).show();

        // Переход в главное меню (список товаров)
        Intent intent = new Intent(UserListActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void deleteUser(int userId) {
        if (userId == currentUserId) {
            Toast.makeText(this, "Нельзя удалить текущего пользователя", Toast.LENGTH_SHORT).show();
            return;
        }

        dbHelper.deleteUser(userId);
        Toast.makeText(this, "Пользователь удалён", Toast.LENGTH_SHORT).show();
        loadUsers();
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Стрелка назад - возвращаемся в список товаров
        if (currentUserId != -1) {
            Intent intent = new Intent(UserListActivity.this, MainActivity.class);
            startActivity(intent);
        }
        finish();
        return true;
    }

    // Внутренний класс для данных пользователя
    static class UserItem {
        int id;
        String name;
        boolean isCurrent;

        UserItem(int id, String name, boolean isCurrent) {
            this.id = id;
            this.name = name;
            this.isCurrent = isCurrent;
        }
    }
}