package com.example.moon;

import android.hardware.GeomagneticField;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;

import java.io.FileInputStream;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class CompassActivity extends AppCompatActivity implements SensorEventListener {

    SensorManager sensorManager;
    Sensor accelerometerSensor;
    Sensor magneticSensor;
    TextView tvCompassGuide;
    TextView tvMoonAltitude;

    ProgressBar progressAltitude;

    Button btnLoadCompassMoon;

    RequestQueue requestQueue;
    ImageView imgCompass;

    TextView tvCurrentDirection;
    TextView tvMoonDirection;

    float[] gravityData = new float[3];
    float[] magneticData = new float[3];
    float currentAzimuth = 0;
    float smoothAzimuth = 0;
    float compassRotation = 0;

    boolean firstAzimuth = true;
    boolean calibrationToastShown = false;
    boolean hasGravity = false;
    boolean hasMagnetic = false;

    // 센서값 보정 정도
    // 값이 낮을수록 부드럽지만 느리고, 높을수록 빠르지만 흔들림이 커짐
    float sensorFilterAlpha = 0.18f;
    float angleFilterAlpha = 0.16f;

    // 1도 이하의 작은 흔들림은 무시
    float ignoreSmallChangeDegree = 1.0f;

    // 화면 갱신 간격(ms)
    long lastUpdateTime = 0;
    int updateInterval = 70;

    int moonAzimuth = 0;
    int moonAltitude = 0;

    boolean moonDirectionLoaded = false;

    String latitude = "37.5665";
    String longitude = "126.9780";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compass);

        MoonDrawer.setup(CompassActivity.this, CompassActivity.class);

        requestQueue = Volley.newRequestQueue(this);

        readLocationSetting();

        imgCompass = (ImageView) findViewById(R.id.imgCompass);

        tvCurrentDirection = (TextView) findViewById(R.id.tvCurrentDirection);
        tvMoonDirection = (TextView) findViewById(R.id.tvMoonDirection);
        tvCompassGuide = (TextView) findViewById(R.id.tvCompassGuide);
        tvMoonAltitude = (TextView) findViewById(R.id.tvMoonAltitude);

        progressAltitude = (ProgressBar) findViewById(R.id.progressAltitude);

        btnLoadCompassMoon = (Button) findViewById(R.id.btnLoadCompassMoon);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        if (sensorManager != null) {
            accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            magneticSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        }

        if (accelerometerSensor == null || magneticSensor == null) {
            tvCurrentDirection.setText("현재 스마트폰 방향: 센서를 사용할 수 없습니다.");
            Toast.makeText(getApplicationContext(), "가속도 센서 또는 자기장 센서가 없습니다.", Toast.LENGTH_SHORT).show();
        }

        btnLoadCompassMoon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                requestMoonDirectionApi();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        firstAzimuth = true;
        hasGravity = false;
        hasMagnetic = false;
        calibrationToastShown = false;
        lastUpdateTime = 0;

        if (sensorManager != null) {
            if (accelerometerSensor != null) {
                sensorManager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_GAME);
            }

            if (magneticSensor != null) {
                sensorManager.registerListener(this, magneticSensor, SensorManager.SENSOR_DELAY_GAME);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }

        if (imgCompass != null) {
            imgCompass.animate().cancel();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            if (hasGravity == false) {
                gravityData[0] = event.values[0];
                gravityData[1] = event.values[1];
                gravityData[2] = event.values[2];
                hasGravity = true;
            } else {
                gravityData[0] = lowPass(event.values[0], gravityData[0]);
                gravityData[1] = lowPass(event.values[1], gravityData[1]);
                gravityData[2] = lowPass(event.values[2], gravityData[2]);
            }
        }

        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            if (hasMagnetic == false) {
                magneticData[0] = event.values[0];
                magneticData[1] = event.values[1];
                magneticData[2] = event.values[2];
                hasMagnetic = true;
            } else {
                magneticData[0] = lowPass(event.values[0], magneticData[0]);
                magneticData[1] = lowPass(event.values[1], magneticData[1]);
                magneticData[2] = lowPass(event.values[2], magneticData[2]);
            }
        }

        if (hasGravity == true && hasMagnetic == true) {
            float[] rotationMatrix = new float[9];
            float[] orientation = new float[3];

            boolean success = SensorManager.getRotationMatrix(
                    rotationMatrix,
                    null,
                    gravityData,
                    magneticData
            );

            if (success == true) {
                SensorManager.getOrientation(rotationMatrix, orientation);

                float azimuthDegree = (float) Math.toDegrees(orientation[0]);

                if (azimuthDegree < 0) {
                    azimuthDegree = azimuthDegree + 360;
                }

                // 자기북 기준 방위각을 진북 기준에 가깝게 보정
                azimuthDegree = applyDeclinationCorrection(azimuthDegree);

                applyStableAzimuth(azimuthDegree);
            }
        }
    }

    public float lowPass(float input, float output) {
        return output + sensorFilterAlpha * (input - output);
    }

    public float applyDeclinationCorrection(float magneticAzimuth) {
        try {
            float lat = Float.parseFloat(latitude);
            float lon = Float.parseFloat(longitude);

            GeomagneticField geoField = new GeomagneticField(
                    lat,
                    lon,
                    0,
                    System.currentTimeMillis()
            );

            float trueAzimuth = magneticAzimuth + geoField.getDeclination();

            return normalizeAzimuth(trueAzimuth);

        } catch (Exception e) {
            return normalizeAzimuth(magneticAzimuth);
        }
    }

    public void applyStableAzimuth(float newAzimuth) {
        long now = System.currentTimeMillis();

        if (firstAzimuth == true) {
            currentAzimuth = newAzimuth;
            smoothAzimuth = newAzimuth;
            compassRotation = -newAzimuth;

            imgCompass.setRotation(compassRotation);

            firstAzimuth = false;
            lastUpdateTime = now;

            updateCurrentDirectionText();

            if (moonDirectionLoaded == true) {
                updateGuideText();
            }

            return;
        }

        smoothAzimuth = smoothAngle(smoothAzimuth, newAzimuth, angleFilterAlpha);

        float diff = getAbsAngleDiff(currentAzimuth, smoothAzimuth);

        if (diff < ignoreSmallChangeDegree) {
            return;
        }

        if (now - lastUpdateTime < updateInterval) {
            return;
        }

        float beforeAzimuth = currentAzimuth;
        currentAzimuth = smoothAzimuth;

        updateCompassImage(beforeAzimuth, currentAzimuth);
        updateCurrentDirectionText();

        if (moonDirectionLoaded == true) {
            updateGuideText();
        }

        lastUpdateTime = now;
    }

    public float smoothAngle(float oldAngle, float newAngle, float alpha) {
        float diff = newAngle - oldAngle;

        if (diff > 180) {
            diff = diff - 360;
        }

        if (diff < -180) {
            diff = diff + 360;
        }

        float result = oldAngle + alpha * diff;

        return normalizeAzimuth(result);
    }

    public float normalizeAzimuth(float angle) {
        while (angle < 0) {
            angle = angle + 360;
        }

        while (angle >= 360) {
            angle = angle - 360;
        }

        return angle;
    }

    public float getAbsAngleDiff(float a, float b) {
        float diff = Math.abs(a - b);

        if (diff > 180) {
            diff = 360 - diff;
        }

        return diff;
    }

    public void updateCompassImage(float beforeAzimuth, float afterAzimuth) {
        float signedDiff = getSignedAngleDiff(beforeAzimuth, afterAzimuth);

        compassRotation = compassRotation - signedDiff;

        imgCompass.animate().cancel();
        imgCompass.animate()
                .rotation(compassRotation)
                .setDuration(140)
                .start();
    }

    public void updateCurrentDirectionText() {
        int degree = (int) currentAzimuth;

        tvCurrentDirection.setText(
                "현재 스마트폰 방향: " + getDirectionName(degree) +
                        " / 약 " + degree + "도"
        );
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        if (sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            if (accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE) {
                tvCurrentDirection.setText("현재 스마트폰 방향: 보정 필요");

                if (calibrationToastShown == false) {
                    Toast.makeText(
                            getApplicationContext(),
                            "휴대폰을 8자 모양으로 움직여 나침반을 보정하세요.",
                            Toast.LENGTH_SHORT
                    ).show();

                    calibrationToastShown = true;
                }
            }
        }
    }
    public float getSignedAngleDiff(float fromAngle, float toAngle) {
        float diff = toAngle - fromAngle;

        if (diff > 180) {
            diff = diff - 360;
        }

        if (diff < -180) {
            diff = diff + 360;
        }

        return diff;
    }

    public void requestMoonDirectionApi() {
        readLocationSetting();

        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));

        int year = utcCal.get(Calendar.YEAR);
        int month = utcCal.get(Calendar.MONTH) + 1;
        int day = utcCal.get(Calendar.DAY_OF_MONTH);
        int hour = utcCal.get(Calendar.HOUR_OF_DAY);
        int minute = utcCal.get(Calendar.MINUTE);
        int second = utcCal.get(Calendar.SECOND);

        String date = String.format(Locale.US, "%04d-%02d-%02d", year, month, day);
        String time = String.format(Locale.US, "%02d:%02d:%02d", hour, minute, second);

        String url = "https://aa.usno.navy.mil/api/celnav?date="
                + date
                + "&time=" + time
                + "&coords=" + latitude + "," + longitude;

        tvMoonDirection.setText("달 방향 정보를 불러오는 중입니다...");
        tvMoonAltitude.setText("달 고도각: 조회 중");
        tvCompassGuide.setText("안내: 달 방향 계산 중입니다.");
        progressAltitude.setProgress(0);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        parseMoonDirectionResponse(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        moonDirectionLoaded = false;

                        tvMoonDirection.setText("달 방향 정보 요청 실패");
                        tvMoonAltitude.setText("달 고도각: -");
                        tvCompassGuide.setText("안내: 인터넷 연결 또는 위치 설정을 확인하세요.");

                        Toast.makeText(getApplicationContext(), "달 방향 API 요청 실패", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(request);
    }

    public void readLocationSetting() {
        latitude = "37.5665";
        longitude = "126.9780";

        try {
            FileInputStream inFs = openFileInput("moon_settings.txt");

            byte[] txt = new byte[1000];
            int size = inFs.read(txt);
            inFs.close();

            String str = new String(txt, 0, size);

            String[] lines = str.split("\n");

            for (int i = 0; i < lines.length; i++) {
                if (lines[i].startsWith("위도:")) {
                    latitude = lines[i].replace("위도:", "").trim();
                }

                if (lines[i].startsWith("경도:")) {
                    longitude = lines[i].replace("경도:", "").trim();
                }
            }

        } catch (Exception e) {
            latitude = "37.5665";
            longitude = "126.9780";
        }
    }

    public void parseMoonDirectionResponse(String response) {
        try {
            Gson gson = new Gson();

            CelnavApiResult result = gson.fromJson(response, CelnavApiResult.class);

            if (result == null) {
                moonDirectionLoaded = false;
                tvMoonDirection.setText("달 방향 파싱 실패");
                tvMoonAltitude.setText("달 고도각: -");
                tvCompassGuide.setText("안내: API 응답이 비어 있습니다.");
                return;
            }

            if (result.error != null) {
                moonDirectionLoaded = false;
                tvMoonDirection.setText("달 방향 API 오류");
                tvMoonAltitude.setText("달 고도각: -");
                tvCompassGuide.setText("안내: " + result.error);
                return;
            }

            if (result.properties == null || result.properties.data == null) {
                moonDirectionLoaded = false;
                tvMoonDirection.setText("달 방향 파싱 실패");
                tvMoonAltitude.setText("달 고도각: -");
                tvCompassGuide.setText("안내: 달 방향 데이터가 없습니다.");
                return;
            }

            CelnavBody moonBody = null;

            for (int i = 0; i < result.properties.data.size(); i++) {
                CelnavBody body = result.properties.data.get(i);

                if (body != null && body.object != null) {
                    if (body.object.equals("Moon")) {
                        moonBody = body;
                    }
                }
            }

            if (moonBody == null || moonBody.almanac_data == null) {
                moonDirectionLoaded = false;

                tvMoonDirection.setText("달 방향: 현재 달이 지평선 아래에 있거나 조회 불가");
                tvMoonAltitude.setText("달 고도각: -");
                progressAltitude.setProgress(0);
                tvCompassGuide.setText("안내: 지금은 달 관측이 어려울 수 있습니다.");

                return;
            }

            double altitudeValue = moonBody.almanac_data.hc;
            double azimuthValue = moonBody.almanac_data.zn;

            moonAltitude = (int) altitudeValue;
            moonAzimuth = (int) normalizeAzimuth((float) azimuthValue);

            if (moonAltitude < 0) {
                moonDirectionLoaded = false;

                tvMoonDirection.setText(
                        "달 방향: " + getDirectionName(moonAzimuth) +
                                " / 방위각 " + moonAzimuth + "도"
                );
                tvMoonAltitude.setText("달 고도각: " + moonAltitude + "도 / 지평선 아래");
                progressAltitude.setProgress(0);
                tvCompassGuide.setText("안내: 달이 지평선 아래에 있어 관측이 어렵습니다.");

                return;
            }

            moonDirectionLoaded = true;

            tvMoonDirection.setText(
                    "달 방향: " + getDirectionName(moonAzimuth) +
                            " / 방위각 " + moonAzimuth + "도"
            );

            tvMoonAltitude.setText("달 고도각: " + moonAltitude + "도");

            if (moonAltitude > 90) {
                progressAltitude.setProgress(90);
            } else {
                progressAltitude.setProgress(moonAltitude);
            }

            updateGuideText();

            Toast.makeText(getApplicationContext(), "실제 달 방향 조회 완료", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            moonDirectionLoaded = false;

            tvMoonDirection.setText("달 방향 파싱 실패");
            tvMoonAltitude.setText("달 고도각: -");
            tvCompassGuide.setText("안내: API 응답 형식을 확인하세요.");

            Toast.makeText(getApplicationContext(), "달 방향 파싱 실패", Toast.LENGTH_SHORT).show();
        }
    }


    public void updateGuideText() {
        int diff = (int) getSignedAngleDiff(currentAzimuth, moonAzimuth);

        if (diff > -15 && diff < 15) {
            tvCompassGuide.setText("안내: 현재 방향 근처에 달이 있습니다.");
        } else if (diff > -35 && diff < 35) {
            if (diff > 0) {
                tvCompassGuide.setText("안내: 오른쪽으로 조금만 돌리세요.");
            } else {
                tvCompassGuide.setText("안내: 왼쪽으로 조금만 돌리세요.");
            }
        } else if (diff > 0) {
            tvCompassGuide.setText("안내: 오른쪽으로 약 " + diff + "도 돌리세요.");
        } else {
            tvCompassGuide.setText("안내: 왼쪽으로 약 " + (-diff) + "도 돌리세요.");
        }
    }

    public String getDirectionName(int azimuth) {
        String direction;

        if (azimuth >= 337 || azimuth < 23) {
            direction = "북쪽";
        } else if (azimuth < 68) {
            direction = "북동쪽";
        } else if (azimuth < 113) {
            direction = "동쪽";
        } else if (azimuth < 158) {
            direction = "남동쪽";
        } else if (azimuth < 203) {
            direction = "남쪽";
        } else if (azimuth < 248) {
            direction = "남서쪽";
        } else if (azimuth < 293) {
            direction = "서쪽";
        } else {
            direction = "북서쪽";
        }

        return direction;
    }
}