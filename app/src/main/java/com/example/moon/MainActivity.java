package com.example.moon;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RatingBar;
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
import java.io.FileOutputStream;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Button btnLoadMoon, btnSaveRecord;

    TextView tvSelectedMainDate;
    Button btnSelectDate;

    ImageView imgMoon;

    TextView tvMoonPhase, tvMoonInfo, tvWeatherInfo, tvScoreResult;

    ProgressBar progressScore;
    RatingBar ratingMoon;
    EditText edtMemo;

    RequestQueue requestQueue;

    final int REQ_CAMERA = 100;
    String currentPhotoFileName = "";

    int selectedYear;
    int selectedMonth;
    int selectedDay;

    String phaseName = "조회 전";
    int moonAge = 0;
    int moonScore = 0;

    int currentBrightness = 0;
    int currentCloudCover = 0;
    double currentPrecipitation = 0.0;
    double currentTemperature = 0.0;

    String moonRiseTime = "-";
    String moonSetTime = "-";

    String latitude = "37.5665";
    String longitude = "126.9780";

    boolean moonInfoLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MoonDrawer.setup(MainActivity.this, MainActivity.class);

        requestQueue = Volley.newRequestQueue(this);

        btnLoadMoon = (Button) findViewById(R.id.btnLoadMoon);
        btnSaveRecord = (Button) findViewById(R.id.btnSaveRecord);

        progressScore = (ProgressBar) findViewById(R.id.progressScore);
        ratingMoon = (RatingBar) findViewById(R.id.ratingMoon);
        edtMemo = (EditText) findViewById(R.id.edtMemo);

        Calendar cal = Calendar.getInstance();
        selectedYear = cal.get(Calendar.YEAR);
        selectedMonth = cal.get(Calendar.MONTH) + 1;
        selectedDay = cal.get(Calendar.DAY_OF_MONTH);

        tvSelectedMainDate = (TextView) findViewById(R.id.tvSelectedMainDate);
        btnSelectDate = (Button) findViewById(R.id.btnSelectDate);

        imgMoon = (ImageView) findViewById(R.id.imgMoon);

        tvMoonPhase = (TextView) findViewById(R.id.tvMoonPhase);
        tvMoonInfo = (TextView) findViewById(R.id.tvMoonInfo);
        tvWeatherInfo = (TextView) findViewById(R.id.tvWeatherInfo);
        tvScoreResult = (TextView) findViewById(R.id.tvScoreResult);

        showSelectedMainDate();

        btnSelectDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePickerDialog();
            }
        });

        btnSaveRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkBeforeSaveRecord();
            }
        });

        btnLoadMoon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                requestMoonApi();
            }
        });
    }

    public void showSelectedMainDate() {
        String weekText = getMainWeekText(selectedYear, selectedMonth, selectedDay);

        tvSelectedMainDate.setText(
                "선택 날짜: " + selectedYear + "년 " + selectedMonth + "월 " + selectedDay + "일 " + weekText
        );
    }

    public String getMainWeekText(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, day);

        int week = cal.get(Calendar.DAY_OF_WEEK);

        String result;

        if (week == Calendar.SUNDAY) {
            result = "일요일";
        } else if (week == Calendar.MONDAY) {
            result = "월요일";
        } else if (week == Calendar.TUESDAY) {
            result = "화요일";
        } else if (week == Calendar.WEDNESDAY) {
            result = "수요일";
        } else if (week == Calendar.THURSDAY) {
            result = "목요일";
        } else if (week == Calendar.FRIDAY) {
            result = "금요일";
        } else {
            result = "토요일";
        }

        return result;
    }

    public void requestMoonApi() {
        readLocationSetting();

        moonInfoLoaded = false;

        int year = selectedYear;
        int month = selectedMonth;
        int day = selectedDay;

        String date = String.format(Locale.US, "%04d-%02d-%02d", year, month, day);

        String url = "https://aa.usno.navy.mil/api/rstt/oneday?date="
                + date
                + "&coords=" + latitude + "," + longitude
                + "&tz=9";

        tvMoonInfo.setText("달 정보를 불러오는 중입니다...");
        tvWeatherInfo.setText("날씨 정보 대기 중...");
        tvScoreResult.setText("관측 추천도: 계산 중...");
        progressScore.setProgress(0);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        parseMoonResponse(response);
                        requestWeatherApi(date);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        moonInfoLoaded = false;

                        tvMoonInfo.setText("달 정보 요청 실패");
                        tvWeatherInfo.setText("날씨 정보: 달 정보 요청 실패로 중단");
                        tvScoreResult.setText("관측 추천도: 계산 실패");

                        Toast.makeText(getApplicationContext(), "달 정보 요청 실패", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(request);
    }

    public void showDatePickerDialog() {
        DatePickerDialog dialog = new DatePickerDialog(
                MainActivity.this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        selectedYear = year;
                        selectedMonth = month + 1;
                        selectedDay = dayOfMonth;

                        showSelectedMainDate();

                        phaseName = "조회 전";
                        moonAge = 0;
                        moonScore = 0;

                        currentBrightness = 0;
                        currentCloudCover = 0;
                        currentPrecipitation = 0.0;
                        currentTemperature = 0.0;

                        moonRiseTime = "-";
                        moonSetTime = "-";
                        currentPhotoFileName = "";
                        moonInfoLoaded = false;

                        tvMoonPhase.setText("달 위상: 조회 전");
                        tvMoonInfo.setText("달 밝기: -\n월출 시간: -\n월몰 시간: -");
                        tvWeatherInfo.setText("구름량: -\n강수량: -\n기온: -");
                        tvScoreResult.setText("관측 추천도: 조회 전");
                        progressScore.setProgress(0);
                    }
                },
                selectedYear,
                selectedMonth - 1,
                selectedDay
        );

        dialog.show();
    }

    public void parseMoonResponse(String response) {
        try {
            Gson gson = new Gson();

            MoonApiResult result = gson.fromJson(response, MoonApiResult.class);

            if (result == null || result.properties == null || result.properties.data == null) {
                moonInfoLoaded = false;
                tvMoonInfo.setText("달 정보 파싱 실패\n응답 데이터가 비어 있습니다.");
                return;
            }

            MoonData data = result.properties.data;

            String englishPhase = data.curphase;
            String fracillum = data.fracillum;

            currentBrightness = parsePercent(fracillum);

            moonRiseTime = "-";
            moonSetTime = "-";

            if (data.moondata != null) {
                for (int i = 0; i < data.moondata.size(); i++) {
                    MoonEvent event = data.moondata.get(i);

                    if (event != null && event.phen != null) {
                        if (event.phen.equals("Rise") || event.phen.equals("R")) {
                            moonRiseTime = event.time;
                        }

                        if (event.phen.equals("Set") || event.phen.equals("S")) {
                            moonSetTime = event.time;
                        }
                    }
                }
            }

            setMoonImageByPhase(englishPhase);

            tvMoonPhase.setText("달 위상: " + phaseName);

            tvMoonInfo.setText(
                    "달 밝기: " + currentBrightness + "%\n" +
                            "월출 시간: " + moonRiseTime + "\n" +
                            "월몰 시간: " + moonSetTime
            );

            moonInfoLoaded = true;

            Toast.makeText(getApplicationContext(), "달 정보 조회 완료", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            moonInfoLoaded = false;

            tvMoonInfo.setText("달 정보 파싱 실패");
            Toast.makeText(getApplicationContext(), "달 정보 파싱 실패", Toast.LENGTH_SHORT).show();
        }
    }

    public void requestWeatherApi(final String selectedDate) {
        String url = "https://api.open-meteo.com/v1/forecast?"
                + "latitude=" + latitude
                + "&longitude=" + longitude
                + "&hourly=temperature_2m,precipitation,cloud_cover"
                + "&start_date=" + selectedDate
                + "&end_date=" + selectedDate
                + "&timezone=Asia%2FSeoul";

        tvWeatherInfo.setText("선택 날짜의 날씨 정보를 불러오는 중입니다...\n기준 날짜: " + selectedDate);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        parseWeatherResponse(response, selectedDate);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        currentCloudCover = 100;
                        currentPrecipitation = 1.0;
                        currentTemperature = 0.0;

                        tvWeatherInfo.setText("날씨 정보 요청 실패\n선택 날짜: " + selectedDate);
                        calculateFinalScore();

                        Toast.makeText(getApplicationContext(), "날씨 정보 요청 실패", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(request);
    }

    public int parsePercent(String str) {
        int result = 0;

        try {
            str = str.replace("%", "");
            str = str.trim();

            double value = Double.parseDouble(str);

            if (value <= 1.0) {
                value = value * 100.0;
            }

            result = (int) value;

            if (result < 0) {
                result = 0;
            }

            if (result > 100) {
                result = 100;
            }

        } catch (Exception e) {
            result = 0;
        }

        return result;
    }

    public void parseWeatherResponse(String response, String selectedDate) {
        try {
            Gson gson = new Gson();

            WeatherApiResult result = gson.fromJson(response, WeatherApiResult.class);

            if (result == null || result.hourly == null || result.hourly.time == null) {
                tvWeatherInfo.setText("날씨 정보 파싱 실패\n응답 데이터가 비어 있습니다.");
                calculateFinalScore();
                return;
            }

            String targetTime = selectedDate + "T20:00";
            int targetIndex = -1;

            for (int i = 0; i < result.hourly.time.size(); i++) {
                String time = result.hourly.time.get(i);

                if (time.equals(targetTime)) {
                    targetIndex = i;
                }
            }

            if (targetIndex == -1) {
                tvWeatherInfo.setText(
                        "선택 날짜의 20시 날씨를 찾을 수 없습니다.\n" +
                                "날씨 예보는 오늘부터 약 16일 이내 날짜만 조회할 수 있습니다.\n" +
                                "선택 날짜: " + selectedDate
                );

                currentCloudCover = 100;
                currentPrecipitation = 1.0;
                currentTemperature = 0.0;

                calculateFinalScore();
                return;
            }

            currentTemperature = result.hourly.temperature_2m.get(targetIndex);
            currentPrecipitation = result.hourly.precipitation.get(targetIndex);
            currentCloudCover = result.hourly.cloud_cover.get(targetIndex);

            tvWeatherInfo.setText(
                    "기준 시간: " + selectedDate + " 20:00\n" +
                            "구름량: " + currentCloudCover + "%\n" +
                            "강수량: " + currentPrecipitation + "mm\n" +
                            "기온: " + currentTemperature + "℃"
            );

            calculateFinalScore();

            Toast.makeText(getApplicationContext(), "선택 날짜 날씨 조회 완료", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            currentCloudCover = 100;
            currentPrecipitation = 1.0;
            currentTemperature = 0.0;

            tvWeatherInfo.setText("날씨 정보 파싱 실패");
            calculateFinalScore();

            Toast.makeText(getApplicationContext(), "날씨 정보 파싱 실패", Toast.LENGTH_SHORT).show();
        }
    }

    public void setMoonImageByPhase(String englishPhase) {
        if (englishPhase == null) {
            moonAge = selectedDay % 30;
            setMoonImage(moonAge);
            return;
        }

        if (englishPhase.contains("New")) {
            imgMoon.setImageResource(R.drawable.moon_new);
            phaseName = "삭";
        } else if (englishPhase.contains("Waxing Crescent")) {
            imgMoon.setImageResource(R.drawable.moon_waxing_crescent);
            phaseName = "초승달";
        } else if (englishPhase.contains("First Quarter")) {
            imgMoon.setImageResource(R.drawable.moon_first_quarter);
            phaseName = "상현달";
        } else if (englishPhase.contains("Waxing Gibbous")) {
            imgMoon.setImageResource(R.drawable.moon_waxing_gibbous);
            phaseName = "차오르는 둥근달";
        } else if (englishPhase.contains("Full")) {
            imgMoon.setImageResource(R.drawable.moon_full);
            phaseName = "보름달";
        } else if (englishPhase.contains("Waning Gibbous")) {
            imgMoon.setImageResource(R.drawable.moon_waning_gibbous);
            phaseName = "기우는 둥근달";
        } else if (englishPhase.contains("Last Quarter")) {
            imgMoon.setImageResource(R.drawable.moon_last_quarter);
            phaseName = "하현달";
        } else if (englishPhase.contains("Third Quarter")) {
            imgMoon.setImageResource(R.drawable.moon_last_quarter);
            phaseName = "하현달";
        } else if (englishPhase.contains("Waning Crescent")) {
            imgMoon.setImageResource(R.drawable.moon_waning_crescent);
            phaseName = "그믐달";
        } else {
            moonAge = selectedDay % 30;
            setMoonImage(moonAge);
        }
    }

    public void calculateFinalScore() {
        int score = 0;

        if (currentBrightness >= 80) {
            score = score + 40;
        } else if (currentBrightness >= 50) {
            score = score + 25;
        } else if (currentBrightness >= 20) {
            score = score + 10;
        }

        if (currentCloudCover <= 20) {
            score = score + 30;
        } else if (currentCloudCover <= 50) {
            score = score + 20;
        } else if (currentCloudCover <= 80) {
            score = score + 10;
        }

        if (currentPrecipitation == 0) {
            score = score + 30;
        } else if (currentPrecipitation < 1.0) {
            score = score + 15;
        }

        if (score > 100) {
            score = 100;
        }

        moonScore = score;

        progressScore.setProgress(moonScore);
        tvScoreResult.setText("관측 추천도: " + getScoreText(moonScore) + " (" + moonScore + "점)");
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

    public void setMoonImage(int age) {
        if (age <= 2) {
            imgMoon.setImageResource(R.drawable.moon_new);
            phaseName = "삭";
        } else if (age <= 6) {
            imgMoon.setImageResource(R.drawable.moon_waxing_crescent);
            phaseName = "초승달";
        } else if (age <= 9) {
            imgMoon.setImageResource(R.drawable.moon_first_quarter);
            phaseName = "상현달";
        } else if (age <= 13) {
            imgMoon.setImageResource(R.drawable.moon_waxing_gibbous);
            phaseName = "차오르는 둥근달";
        } else if (age <= 16) {
            imgMoon.setImageResource(R.drawable.moon_full);
            phaseName = "보름달";
        } else if (age <= 20) {
            imgMoon.setImageResource(R.drawable.moon_waning_gibbous);
            phaseName = "기우는 둥근달";
        } else if (age <= 23) {
            imgMoon.setImageResource(R.drawable.moon_last_quarter);
            phaseName = "하현달";
        } else {
            imgMoon.setImageResource(R.drawable.moon_waning_crescent);
            phaseName = "그믐달";
        }
    }

    public String getScoreText(int score) {
        String result;

        if (score >= 80) {
            result = "관측 매우 좋음";
        } else if (score >= 60) {
            result = "관측 좋음";
        } else if (score >= 40) {
            result = "보통";
        } else {
            result = "관측 어려움";
        }

        return result;
    }

    public void checkBeforeSaveRecord() {
        if (moonInfoLoaded == false) {
            Toast.makeText(getApplicationContext(), "먼저 달 정보 조회를 해주세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        openCameraForRecord();
    }

    public void openCameraForRecord() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, REQ_CAMERA);
        } else {
            Toast.makeText(getApplicationContext(), "카메라 앱을 실행할 수 없습니다.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_CAMERA) {
            if (resultCode == RESULT_OK && data != null) {
                try {
                    Bitmap bitmap = (Bitmap) data.getExtras().get("data");

                    if (bitmap != null) {
                        savePhotoBitmap(bitmap);
                        saveMoonRecord();
                    } else {
                        Toast.makeText(getApplicationContext(), "사진을 불러오지 못했습니다.", Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "사진 저장 실패", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getApplicationContext(), "사진 촬영이 취소되었습니다.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void savePhotoBitmap(Bitmap bitmap) {
        int year = selectedYear;
        int month = selectedMonth;
        int day = selectedDay;

        Calendar now = Calendar.getInstance();

        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);
        int second = now.get(Calendar.SECOND);

        currentPhotoFileName = String.format(
                Locale.US,
                "moon_photo_%04d_%02d_%02d_%02d%02d%02d.jpg",
                year,
                month,
                day,
                hour,
                minute,
                second
        );

        try {
            FileOutputStream outFs = openFileOutput(currentPhotoFileName, Context.MODE_PRIVATE);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outFs);
            outFs.close();

        } catch (Exception e) {
            currentPhotoFileName = "";
            Toast.makeText(getApplicationContext(), "사진 파일 저장 실패", Toast.LENGTH_SHORT).show();
        }
    }

    public void saveMoonRecord() {
        int year = selectedYear;
        int month = selectedMonth;
        int day = selectedDay;

        Calendar now = Calendar.getInstance();

        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);
        int second = now.get(Calendar.SECOND);

        String saveTime = String.format(Locale.US, "%02d:%02d:%02d", hour, minute, second);

        String fileName = "moon_" + year + "_" + month + "_" + day + ".txt";

        String memo = edtMemo.getText().toString();
        float rating = ratingMoon.getRating();

        String str =
                "날짜: " + year + "년 " + month + "월 " + day + "일\n" +
                        "저장 시간: " + saveTime + "\n" +
                        "달 위상: " + phaseName + "\n" +
                        "달 밝기: " + currentBrightness + "%\n" +
                        "월출 시간: " + moonRiseTime + "\n" +
                        "월몰 시간: " + moonSetTime + "\n" +
                        "구름량: " + currentCloudCover + "%\n" +
                        "강수량: " + currentPrecipitation + "mm\n" +
                        "기온: " + currentTemperature + "℃\n" +
                        "관측 점수: " + moonScore + "점\n" +
                        "만족도: " + rating + "\n" +
                        "사진 파일: " + currentPhotoFileName + "\n" +
                        "메모: " + memo + "\n";

        try {
            FileOutputStream outFs = openFileOutput(fileName, Context.MODE_PRIVATE);
            outFs.write(str.getBytes());
            outFs.close();

            Toast.makeText(getApplicationContext(), fileName + " 저장 완료", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "저장 실패", Toast.LENGTH_SHORT).show();
        }
    }
}