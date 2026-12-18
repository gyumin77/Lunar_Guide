package com.example.moon;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.FileInputStream;
import java.io.FileOutputStream;

public class SettingsActivity extends AppCompatActivity {

    EditText edtLatitude;
    EditText edtLongitude;

    Button btnSaveSettings;

    String defaultLatitude = "37.5665";
    String defaultLongitude = "126.9780";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        super.setContentView(R.layout.activity_settings);

        MoonDrawer.setup(SettingsActivity.this, SettingsActivity.class);

        edtLatitude = (EditText) findViewById(R.id.edtLatitude);
        edtLongitude = (EditText) findViewById(R.id.edtLongitude);

        btnSaveSettings = (Button) findViewById(R.id.btnSaveSettings);

        loadSettings();

        btnSaveSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveSettings();
            }
        });
    }

    public void loadSettings() {
        edtLatitude.setText(defaultLatitude);
        edtLongitude.setText(defaultLongitude);

        try {
            FileInputStream inFs = openFileInput("moon_settings.txt");

            byte[] txt = new byte[1000];
            int size = inFs.read(txt);
            inFs.close();

            String str = new String(txt, 0, size);

            String[] lines = str.split("\n");

            for (int i = 0; i < lines.length; i++) {
                if (lines[i].startsWith("위도:")) {
                    edtLatitude.setText(lines[i].replace("위도:", "").trim());
                }

                if (lines[i].startsWith("경도:")) {
                    edtLongitude.setText(lines[i].replace("경도:", "").trim());
                }
            }

        } catch (Exception e) {
            edtLatitude.setText(defaultLatitude);
            edtLongitude.setText(defaultLongitude);
        }
    }

    public void saveSettings() {
        String latitude = edtLatitude.getText().toString().trim();
        String longitude = edtLongitude.getText().toString().trim();

        if (latitude.length() == 0 || longitude.length() == 0) {
            Toast.makeText(getApplicationContext(), "위도와 경도를 모두 입력하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (checkLocationValue(latitude, longitude) == false) {
            Toast.makeText(getApplicationContext(), "위도/경도 값이 올바르지 않습니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        String settingText =
                "위도: " + latitude + "\n" +
                        "경도: " + longitude + "\n";

        try {
            FileOutputStream outFs = openFileOutput("moon_settings.txt", Context.MODE_PRIVATE);
            outFs.write(settingText.getBytes());
            outFs.close();

            Toast.makeText(getApplicationContext(), "위치값이 저장되었습니다.", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "설정 저장 실패", Toast.LENGTH_SHORT).show();
        }
    }

    public boolean checkLocationValue(String latitude, String longitude) {
        try {
            double lat = Double.parseDouble(latitude);
            double lon = Double.parseDouble(longitude);

            if (lat < -90 || lat > 90) {
                return false;
            }

            if (lon < -180 || lon > 180) {
                return false;
            }

            return true;

        } catch (Exception e) {
            return false;
        }
    }

}