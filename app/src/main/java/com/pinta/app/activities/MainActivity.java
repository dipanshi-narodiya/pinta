package com.pinta.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.pinta.app.R;
import com.pinta.app.fragments.HomeFragment;
import com.pinta.app.fragments.NotificationsFragment;
import com.pinta.app.fragments.ProfileFragment;
import com.pinta.app.fragments.SearchFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private FloatingActionButton fabCreate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);
        fabCreate = findViewById(R.id.fab_create);

        // Default fragment
        loadFragment(new HomeFragment());

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) { loadFragment(new HomeFragment()); return true; }
            if (id == R.id.nav_search) { loadFragment(new SearchFragment()); return true; }
            if (id == R.id.nav_notifications) { loadFragment(new NotificationsFragment()); return true; }
            if (id == R.id.nav_profile) { loadFragment(new ProfileFragment()); return true; }
            return false;
        });

        fabCreate.setOnClickListener(v ->
            startActivity(new Intent(this, CreatePinActivity.class)));
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
            .beginTransaction()
            .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
            .replace(R.id.fragment_container, fragment)
            .commit();
    }
}
