package com.example.moon;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.FileInputStream;
import java.util.Calendar;

public class MemoActivity extends AppCompatActivity {


    TextView tvMemoResult;
    ImageView imgMemoPhoto;

    Button btnLoadMemo;
    CalendarView calendarViewMemo;

    TextView tvMemoSelectedDate;

    int selectedYear;
    int selectedMonth;
    int selectedDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        super.setContentView(R.layout.activity_memo);

        MoonDrawer.setup(MemoActivity.this, MemoActivity.class);

        calendarViewMemo = (CalendarView) findViewById(R.id.calendarViewMemo);

        tvMemoSelectedDate = (TextView) findViewById(R.id.tvMemoSelectedDate);
        tvMemoResult = (TextView) findViewById(R.id.tvMemoResult);
        imgMemoPhoto = (ImageView) findViewById(R.id.imgMemoPhoto);

        btnLoadMemo = (Button) findViewById(R.id.btnLoadMemo);

        Calendar cal = Calendar.getInstance();
        selectedYear = cal.get(Calendar.YEAR);
        selectedMonth = cal.get(Calendar.MONTH) + 1;
        selectedDay = cal.get(Calendar.DAY_OF_MONTH);

        calendarViewMemo.setDate(cal.getTimeInMillis(), false, true);

        showSelectedMemoDate();

        calendarViewMemo.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView view, int year, int month, int dayOfMonth) {
                selectedYear = year;
                selectedMonth = month + 1;
                selectedDay = dayOfMonth;

                showSelectedMemoDate();

                tvMemoResult.setText("저장된 기록이 여기에 표시됩니다.");
                imgMemoPhoto.setVisibility(View.GONE);
            }
        });

        btnLoadMemo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadMemo();
            }
        });
    }

    public String getMemoWeekText(int year, int month, int day) {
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

    public void loadMemo() {
        int year = selectedYear;
        int month = selectedMonth;
        int day = selectedDay;

        String fileName = "moon_" + year + "_" + month + "_" + day + ".txt";

        try {
            FileInputStream inFs = openFileInput(fileName);

            byte[] txt = new byte[5000];
            int size = inFs.read(txt);
            inFs.close();

            String originalMemoText = new String(txt, 0, size).trim();

            // 화면에 보여줄 때는 "사진 파일:" 줄 제거
            String displayMemoText = removePhotoFileLine(originalMemoText);

            tvMemoResult.setText(displayMemoText);

            // 사진을 불러오기 위해서는 원본 텍스트 사용
            loadMemoPhoto(originalMemoText);

            Toast.makeText(getApplicationContext(), "저장 기록을 불러왔습니다.", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            tvMemoResult.setText(
                    year + "년 " + month + "월 " + day + "일\n\n" +
                            "저장된 관측 기록이 없습니다."
            );

            imgMemoPhoto.setVisibility(View.GONE);

            Toast.makeText(getApplicationContext(), "저장된 기록이 없습니다.", Toast.LENGTH_SHORT).show();
        }
    }

    public void showSelectedMemoDate() {
        String weekText = getMemoWeekText(selectedYear, selectedMonth, selectedDay);

        tvMemoSelectedDate.setText(
                "선택 날짜: " + selectedYear + "년 " + selectedMonth + "월 " + selectedDay + "일 " + weekText
        );
    }

    public String removePhotoFileLine(String memoText) {
        String result = "";

        String[] lines = memoText.split("\n");

        for (int i = 0; i < lines.length; i++) {
            if (lines[i].startsWith("사진 파일:") == false) {
                result = result + lines[i] + "\n";
            }
        }

        return result.trim();
    }

    public void loadMemoPhoto(String memoText) {
        String photoFileName = getPhotoFileName(memoText);

        if (photoFileName.length() == 0) {
            imgMemoPhoto.setVisibility(View.GONE);
            return;
        }

        try {
            FileInputStream inFs = openFileInput(photoFileName);
            Bitmap bitmap = BitmapFactory.decodeStream(inFs);
            inFs.close();

            imgMemoPhoto.setImageBitmap(bitmap);
            imgMemoPhoto.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            imgMemoPhoto.setVisibility(View.GONE);
        }
    }

    public String getPhotoFileName(String memoText) {
        String result = "";

        String[] lines = memoText.split("\n");

        for (int i = 0; i < lines.length; i++) {
            if (lines[i].startsWith("사진 파일:")) {
                result = lines[i].replace("사진 파일:", "").trim();
            }
        }

        return result;
    }
}