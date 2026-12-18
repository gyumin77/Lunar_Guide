package com.example.moon;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.View;

import java.util.Random;

public class StarBilliardView extends View {

    Paint starPaint = new Paint();
    Paint tailPaint = new Paint();

    Handler handler = new Handler();
    Random random = new Random();

    int meteorCount = 7;

    float[] x = new float[meteorCount];
    float[] y = new float[meteorCount];
    float[] dx = new float[meteorCount];
    float[] dy = new float[meteorCount];
    float[] size = new float[meteorCount];
    int[] alpha = new int[meteorCount];

    int smallStarCount = 45;

    float[] smallX = new float[smallStarCount];
    float[] smallY = new float[smallStarCount];
    float[] smallSize = new float[smallStarCount];
    int[] smallAlpha = new int[smallStarCount];

    boolean initialized = false;
    boolean isRunning = false;

    Runnable animationRunnable = new Runnable() {
        @Override
        public void run() {
            if (isRunning == true) {
                invalidate();
                handler.postDelayed(this, 30);
            }
        }
    };

    public StarBilliardView(Context context) {
        super(context);
        initPaint();
    }

    public StarBilliardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initPaint();
    }

    public void initPaint() {
        starPaint.setAntiAlias(true);

        tailPaint.setAntiAlias(true);
        tailPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (initialized == false) {
            initStars();
            initialized = true;
        }

        drawSmallStars(canvas);
        drawMeteors(canvas);
        moveMeteors();
    }

    public void initStars() {
        int width = getWidth();
        int height = getHeight();

        if (width <= 0 || height <= 0) {
            return;
        }

        for (int i = 0; i < smallStarCount; i++) {
            smallX[i] = random.nextInt(width);
            smallY[i] = random.nextInt(height);
            smallSize[i] = 1 + random.nextInt(3);
            smallAlpha[i] = 80 + random.nextInt(140);
        }

        for (int i = 0; i < meteorCount; i++) {
            resetMeteor(i);
            y[i] = -random.nextInt(height);
        }
    }

    public void drawSmallStars(Canvas canvas) {
        for (int i = 0; i < smallStarCount; i++) {
            starPaint.setColor(Color.argb(smallAlpha[i], 245, 217, 126));
            canvas.drawCircle(smallX[i], smallY[i], smallSize[i], starPaint);
        }
    }

    public void drawMeteors(Canvas canvas) {
        for (int i = 0; i < meteorCount; i++) {
            tailPaint.setStrokeWidth(size[i]);
            tailPaint.setColor(Color.argb(alpha[i] / 2, 245, 217, 126));

            canvas.drawLine(
                    x[i] - dx[i] * 8,
                    y[i] - dy[i] * 8,
                    x[i],
                    y[i],
                    tailPaint
            );

            tailPaint.setStrokeWidth(size[i] / 2);
            tailPaint.setColor(Color.argb(alpha[i] / 3, 255, 255, 255));

            canvas.drawLine(
                    x[i] - dx[i] * 5,
                    y[i] - dy[i] * 5,
                    x[i],
                    y[i],
                    tailPaint
            );

            starPaint.setColor(Color.argb(alpha[i], 255, 255, 255));
            canvas.drawCircle(x[i], y[i], size[i] + 1, starPaint);

            starPaint.setColor(Color.argb(alpha[i], 245, 217, 126));
            canvas.drawCircle(x[i], y[i], size[i], starPaint);
        }
    }

    public void moveMeteors() {
        int width = getWidth();
        int height = getHeight();

        if (width <= 0 || height <= 0) {
            return;
        }

        for (int i = 0; i < meteorCount; i++) {
            x[i] = x[i] + dx[i];
            y[i] = y[i] + dy[i];

            if (y[i] > height + 80 || x[i] < -100 || x[i] > width + 100) {
                resetMeteor(i);
            }
        }
    }

    public void resetMeteor(int index) {
        int width = getWidth();

        if (width <= 0) {
            width = 400;
        }

        x[index] = random.nextInt(width);
        y[index] = -50 - random.nextInt(280);

        if (index % 2 == 0) {
            dx[index] = -4 - random.nextInt(4);
        } else {
            dx[index] = 3 + random.nextInt(4);
        }

        dy[index] = 6 + random.nextInt(5);
        size[index] = 2 + random.nextInt(3);
        alpha[index] = 160 + random.nextInt(90);
    }

    public void startMove() {
        if (isRunning == false) {
            isRunning = true;
            handler.post(animationRunnable);
        }
    }

    public void stopMove() {
        isRunning = false;
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startMove();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopMove();
        super.onDetachedFromWindow();
    }
}