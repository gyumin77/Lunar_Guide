package com.example.moon;

import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

public class MoonDrawer {

    public static void setup(final AppCompatActivity activity, final Class currentClass) {
        final DrawerLayout drawerLayout = (DrawerLayout) activity.findViewById(R.id.drawerLayout);
        final LinearLayout drawerMenu = (LinearLayout) activity.findViewById(R.id.drawerMenu);

        Button btnOpenMenu = (Button) activity.findViewById(R.id.btnOpenMenu);
        Button btnCloseMenu = (Button) activity.findViewById(R.id.btnCloseMenu);
        Button btnMenuToday = (Button) activity.findViewById(R.id.btnMenuToday);
        Button btnCalendar = (Button) activity.findViewById(R.id.btnCalendar);
        Button btnMemo = (Button) activity.findViewById(R.id.btnMemo);
        Button btnCompass = (Button) activity.findViewById(R.id.btnCompass);
        Button btnSettings = (Button) activity.findViewById(R.id.btnSettings);

        if (drawerLayout == null || drawerMenu == null) {
            return;
        }

        if (btnOpenMenu != null) {
            btnOpenMenu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    drawerLayout.openDrawer(drawerMenu);
                }
            });
        }

        if (btnCloseMenu != null) {
            btnCloseMenu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    drawerLayout.closeDrawer(drawerMenu);
                }
            });
        }

        if (btnMenuToday != null) {
            btnMenuToday.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    moveActivity(activity, currentClass, MainActivity.class, drawerLayout, drawerMenu);
                }
            });
        }

        if (btnCalendar != null) {
            btnCalendar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    moveActivity(activity, currentClass, CalendarActivity.class, drawerLayout, drawerMenu);
                }
            });
        }

        if (btnMemo != null) {
            btnMemo.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    moveActivity(activity, currentClass, MemoActivity.class, drawerLayout, drawerMenu);
                }
            });
        }

        if (btnCompass != null) {
            btnCompass.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    moveActivity(activity, currentClass, CompassActivity.class, drawerLayout, drawerMenu);
                }
            });
        }

        if (btnSettings != null) {
            btnSettings.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    moveActivity(activity, currentClass, SettingsActivity.class, drawerLayout, drawerMenu);
                }
            });
        }
    }

    public static void moveActivity(AppCompatActivity activity, Class currentClass, Class targetClass,
                                    DrawerLayout drawerLayout, LinearLayout drawerMenu) {
        if (currentClass == targetClass) {
            drawerLayout.closeDrawer(drawerMenu);
        } else {
            Intent intent = new Intent(activity.getApplicationContext(), targetClass);
            activity.startActivity(intent);
            activity.finish();
        }
    }
}