package com.example.a1786_coursework.view.activity;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.view.fragment.BookingFragment;
import com.example.a1786_coursework.view.fragment.ClassFragment;
import com.example.a1786_coursework.view.fragment.CourseFragment;
import com.example.a1786_coursework.view.fragment.CustomerFragment;
import com.example.a1786_coursework.view.fragment.HomeFragment;
import com.example.a1786_coursework.view.fragment.SettingsFragment;
import com.example.a1786_coursework.view.fragment.TeacherFragment;
import com.example.a1786_coursework.view.fragment.TypeFragment;
import com.google.android.material.navigation.NavigationView;
import java.util.Locale;
public class MainActivity extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SQLiteDatabase db = openOrCreateDatabase("ManageYogaClass.db", MODE_PRIVATE, null);
        String alterTableQuery = "ALTER TABLE Teacher ADD COLUMN yearsOfExperience REAL;";
        try {
            db.execSQL(alterTableQuery);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        SharedPreferences sharedPreferencesLanguage = PreferenceManager.getDefaultSharedPreferences(this);
        String savedLanguage = sharedPreferencesLanguage.getString("app_language", "en");
        setLocale(savedLanguage);
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        boolean isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false);
        isLoggedIn = false;
        if (!isLoggedIn) {
            showLoginDialog();
        } else {
            showHomeFragment();
        }
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            if (item.getItemId() == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (item.getItemId() == R.id.nav_class_list) {
                selectedFragment = new ClassFragment();
            } else if (item.getItemId() == R.id.nav_schedule) {
                selectedFragment = new CourseFragment();
            }  else if (item.getItemId() == R.id.nav_settings) {
                selectedFragment = new SettingsFragment();
            } else if (item.getItemId() == R.id.nav_teacher) {
                selectedFragment = new TeacherFragment();
            } else if (item.getItemId() == R.id.nav_type) {
                selectedFragment = new TypeFragment();
            } else if (item.getItemId() == R.id.nav_customer) {
                selectedFragment = new CustomerFragment();
            } else if (item.getItemId() == R.id.nav_booking) {
                selectedFragment = new BookingFragment();
            }
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
            navigationView.setCheckedItem(R.id.nav_home);
        }
    }
    private void showHomeFragment() {
        if (navigationView != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
            navigationView.setCheckedItem(R.id.nav_home);
        }
    }
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setTitle("Question");
            builder.setMessage("Are you sure you want to exit?");
            builder.setIcon(R.drawable.logo1);
            builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    finish();  // Đóng ứng dụng
                }
            });
            builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.cancel();
                }
            });
            builder.create().show();
        }
    }

    private void showLoginDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Login");
        View loginView = getLayoutInflater().inflate(R.layout.dialog_login, null);
        builder.setView(loginView);
        EditText usernameEditText = loginView.findViewById(R.id.username);
        EditText passwordEditText = loginView.findViewById(R.id.password);
        builder.setPositiveButton("Login", (dialog, which) -> {
            String username = usernameEditText.getText().toString();
            String password = passwordEditText.getText().toString();
            if (username.equals("admin") && password.equals("admin123")) {
                SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(MainActivity.this);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean("is_logged_in", true);
                editor.apply();
                Toast.makeText(MainActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                showHomeFragment();
            } else {
                Toast.makeText(MainActivity.this, "Invalid username or password. Please try again.", Toast.LENGTH_SHORT).show();
                showLoginDialog();
            }
        });
        builder.setCancelable(false);
        builder.create().show();
    }

    private void setLocale(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }

}