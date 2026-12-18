package com.example.moon;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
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

public class CalendarActivity extends AppCompatActivity {

    CalendarView calendarView;

    TextView tvSelectedDate;

    String lunarText = "음력 날짜: 조회 전";
    String phaseName = "-";

    int moonAge = 0;
    int brightness = 0;

    TextView tvLunarDate;
    TextView tvCalendarMoonInfo;

    Button btnLoadSelectedMoon;

    RequestQueue requestQueue;

    int selectedYear;
    int selectedMonth;
    int selectedDay;

    String moonRiseTime = "-";
    String moonSetTime = "-";

    String latitude = "37.5665";
    String longitude = "126.9780";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        super.setContentView(R.layout.activity_calendar);

        MoonDrawer.setup(CalendarActivity.this, CalendarActivity.class);

        requestQueue = Volley.newRequestQueue(this);

        calendarView = (CalendarView) findViewById(R.id.calendarView);

        tvSelectedDate = (TextView) findViewById(R.id.tvSelectedDate);
        tvLunarDate = (TextView) findViewById(R.id.tvLunarDate);
        tvCalendarMoonInfo = (TextView) findViewById(R.id.tvCalendarMoonInfo);

        btnLoadSelectedMoon = (Button) findViewById(R.id.btnLoadSelectedMoon);

        Calendar cal = Calendar.getInstance();
        selectedYear = cal.get(Calendar.YEAR);
        selectedMonth = cal.get(Calendar.MONTH) + 1;
        selectedDay = cal.get(Calendar.DAY_OF_MONTH);

        calendarView.setDate(cal.getTimeInMillis(), false, true);

        tvSelectedDate.setText("선택 날짜: " + selectedYear + "년 " + selectedMonth + "월 " + selectedDay + "일");

        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView view, int year, int month, int dayOfMonth) {
                selectedYear = year;
                selectedMonth = month + 1;
                selectedDay = dayOfMonth;

                tvSelectedDate.setText("선택 날짜: " + selectedYear + "년 " + selectedMonth + "월 " + selectedDay + "일");
                tvLunarDate.setText("음력 날짜: 조회 전");
                tvCalendarMoonInfo.setText("달 위상: -\n월령: -\n달 밝기: -\n월출: -\n월몰: -");
            }
        });

        btnLoadSelectedMoon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                requestLunarApi();
            }
        });
    }

    public void requestLunarApi() {
        // The public repository does not contain a service key.
        if (BuildConfig.LUNAR_API_KEY.trim().isEmpty()) {
            tvLunarDate.setText("음력 API 인증키가 설정되지 않았습니다.");
            Toast.makeText(getApplicationContext(), "로컬 LUNAR_API_KEY를 설정하세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        String solYear = String.format(Locale.US, "%04d", selectedYear);
        String solMonth = String.format(Locale.US, "%02d", selectedMonth);
        String solDay = String.format(Locale.US, "%02d", selectedDay);

        String url = "https://apis.data.go.kr/B090041/openapi/service/LrsrCldInfoService/getLunCalInfo?"
                + "solYear=" + solYear
                + "&solMonth=" + solMonth
                + "&solDay=" + solDay
                + "&ServiceKey=" + android.net.Uri.encode(BuildConfig.LUNAR_API_KEY)
                + "&_type=json";

        tvLunarDate.setText("음력 날짜를 불러오는 중입니다...");
        tvCalendarMoonInfo.setText("달 정보를 불러오는 중입니다...");

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        parseLunarResponse(response);
                        requestMoonRiseSetApi();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        tvLunarDate.setText("음력 날짜 요청 실패\n인터넷 권한 또는 인증키를 확인하세요.");
                        tvCalendarMoonInfo.setText("달 위상: -\n월령: -\n달 밝기: -\n월출: -\n월몰: -");
                        Toast.makeText(getApplicationContext(), "음력 API 요청 실패", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(request);
    }

    public void parseLunarResponse(String response) {
        try {
            Gson gson = new Gson();

            LunarApiResult result = gson.fromJson(response, LunarApiResult.class);

            if (result == null || result.response == null || result.response.body == null ||
                    result.response.body.items == null || result.response.body.items.item == null) {

                tvLunarDate.setText("음력 날짜 파싱 실패\n인증키 승인 상태 또는 API 응답을 확인하세요.");
                return;
            }

            LunarItem item = result.response.body.items.item;

            String leapText = getLeapText(item.lunLeapmonth);
            String weekText = getWeekText();

            lunarText =
                    "음력 날짜: " + item.lunYear + "년 " + item.lunMonth + "월 " + item.lunDay + "일\n" +
                            "윤달 구분: " + leapText + "\n" +
                            "요일: " + weekText;

            tvLunarDate.setText(lunarText);

            try {
                moonAge = Integer.parseInt(item.lunDay);
            } catch (Exception e) {
                moonAge = selectedDay % 30;
            }

            phaseName = getPhaseName(moonAge);
            brightness = getBrightness(moonAge);

            tvCalendarMoonInfo.setText(
                    "달 위상: " + phaseName + "\n" +
                            "음력일 기준 월령: " + moonAge + "일\n" +
                            "달 밝기: " + brightness + "%\n" +
                            "월출: 불러오는 중\n" +
                            "월몰: 불러오는 중"
            );

            Toast.makeText(getApplicationContext(), "음력 날짜 조회 완료", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            tvLunarDate.setText("음력 날짜 파싱 실패\nAPI 응답 형식 또는 인증키를 확인하세요.");
            Toast.makeText(getApplicationContext(), "음력 날짜 파싱 실패", Toast.LENGTH_SHORT).show();
        }
    }

    public void requestMoonRiseSetApi() {
        readLocationSetting();

        String date = String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth, selectedDay);

        String url = "https://aa.usno.navy.mil/api/rstt/oneday?date="
                + date
                + "&coords=" + latitude + "," + longitude
                + "&tz=9";

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        parseMoonRiseSetResponse(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        tvCalendarMoonInfo.setText(
                                "달 위상: " + phaseName + "\n" +
                                        "음력일 기준 월령: " + moonAge + "일\n" +
                                        "달 밝기: " + brightness + "%\n" +
                                        "월출: 조회 실패\n" +
                                        "월몰: 조회 실패"
                        );

                        Toast.makeText(getApplicationContext(), "월출/월몰 조회 실패", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(request);
    }

    public void parseMoonRiseSetResponse(String response) {
        try {
            Gson gson = new Gson();

            MoonApiResult result = gson.fromJson(response, MoonApiResult.class);

            if (result == null || result.properties == null || result.properties.data == null) {
                tvCalendarMoonInfo.setText(
                        "달 위상: " + phaseName + "\n" +
                                "음력일 기준 월령: " + moonAge + "일\n" +
                                "달 밝기: " + brightness + "%\n" +
                                "월출: 파싱 실패\n" +
                                "월몰: 파싱 실패"
                );
                return;
            }

            MoonData data = result.properties.data;

            moonRiseTime = "-";
            moonSetTime = "-";

            if (data.curphase != null) {
                phaseName = getKoreanPhaseName(data.curphase);
            }

            if (data.fracillum != null) {
                brightness = parsePercent(data.fracillum);
            }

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

            tvCalendarMoonInfo.setText(
                    "달 위상: " + phaseName + "\n" +
                            "음력일 기준 월령: " + moonAge + "일\n" +
                            "달 밝기: " + brightness + "%\n" +
                            "월출: " + moonRiseTime + "\n" +
                            "월몰: " + moonSetTime
            );

        } catch (Exception e) {
            tvCalendarMoonInfo.setText(
                    "달 위상: " + phaseName + "\n" +
                            "음력일 기준 월령: " + moonAge + "일\n" +
                            "달 밝기: " + brightness + "%\n" +
                            "월출: 파싱 실패\n" +
                            "월몰: 파싱 실패"
            );
        }
    }

    public String getLeapText(String leap) {
        String result;

        if (leap == null) {
            result = "평달";
        } else if (leap.equals("Y") || leap.equals("1") || leap.contains("윤")) {
            result = "윤달";
        } else {
            result = "평달";
        }

        return result;
    }

    public String getWeekText() {
        Calendar cal = Calendar.getInstance();
        cal.set(selectedYear, selectedMonth - 1, selectedDay);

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

    public String getPhaseName(int age) {
        String result;

        if (age <= 2 || age >= 29) {
            result = "삭";
        } else if (age <= 6) {
            result = "초승달";
        } else if (age <= 9) {
            result = "상현달";
        } else if (age <= 13) {
            result = "차오르는 둥근달";
        } else if (age <= 16) {
            result = "보름달";
        } else if (age <= 20) {
            result = "기우는 둥근달";
        } else if (age <= 23) {
            result = "하현달";
        } else {
            result = "그믐달";
        }

        return result;
    }

    public String getKoreanPhaseName(String englishPhase) {
        String result;

        if (englishPhase == null) {
            result = phaseName;
        } else if (englishPhase.contains("New")) {
            result = "삭";
        } else if (englishPhase.contains("Waxing Crescent")) {
            result = "초승달";
        } else if (englishPhase.contains("First Quarter")) {
            result = "상현달";
        } else if (englishPhase.contains("Waxing Gibbous")) {
            result = "차오르는 둥근달";
        } else if (englishPhase.contains("Full")) {
            result = "보름달";
        } else if (englishPhase.contains("Waning Gibbous")) {
            result = "기우는 둥근달";
        } else if (englishPhase.contains("Last Quarter")) {
            result = "하현달";
        } else if (englishPhase.contains("Third Quarter")) {
            result = "하현달";
        } else if (englishPhase.contains("Waning Crescent")) {
            result = "그믐달";
        } else {
            result = phaseName;
        }

        return result;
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

    public int getBrightness(int age) {
        int result;

        if (age <= 15) {
            result = age * 6;
        } else {
            result = (30 - age) * 6;
        }

        if (result > 100) {
            result = 100;
        }

        if (result < 0) {
            result = 0;
        }

        return result;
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
}