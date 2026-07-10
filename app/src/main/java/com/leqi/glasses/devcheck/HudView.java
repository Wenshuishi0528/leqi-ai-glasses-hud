package com.leqi.glasses.devcheck;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import java.util.Locale;

/** Draws the artificial horizon, pitch ladder, roll scale and fixed aircraft symbol. */
final class HudView extends View {
    private static final int HUD_GREEN = Color.rgb(0, 255, 96);
    private static final String PREFS = "hud_calibration";
    private static final String PREF_ZERO_YAW = "zero_yaw";
    private static final String PREF_ZERO_PITCH = "zero_pitch";
    private static final String PREF_ZERO_ROLL = "zero_roll";
    private static final float LEVEL_TOLERANCE_DEGREES = 1f;
    private static final float PITCH_WARNING_DEGREES = 25f;
    private static final float ROLL_WARNING_DEGREES = 30f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final SharedPreferences preferences;

    private float rawYaw;
    private float rawPitch;
    private float rawRoll;
    private float zeroYaw;
    private float zeroPitch;
    private float zeroRoll;
    private boolean hasReading;
    private boolean sensorAvailable = true;
    private long calibratedMessageUntil;

    HudView(Context context) {
        super(context);
        setBackgroundColor(Color.BLACK);
        setFocusable(true);
        setClickable(true);

        paint.setColor(HUD_GREEN);
        paint.setStrokeWidth(dp(2));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.SQUARE);
        paint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));

        preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        zeroYaw = preferences.getFloat(PREF_ZERO_YAW, 0f);
        zeroPitch = preferences.getFloat(PREF_ZERO_PITCH, 0f);
        zeroRoll = preferences.getFloat(PREF_ZERO_ROLL, 0f);
    }

    void setAttitude(float yawDegrees, float pitchDegrees, float rollDegrees) {
        rawYaw = yawDegrees;
        rawPitch = pitchDegrees;
        rawRoll = rollDegrees;
        hasReading = true;
        postInvalidateOnAnimation();
    }

    void setSensorAvailable(boolean available) {
        sensorAvailable = available;
        invalidate();
    }

    void calibrate() {
        if (!hasReading) {
            return;
        }
        zeroYaw = rawYaw;
        zeroPitch = rawPitch;
        zeroRoll = rawRoll;
        preferences.edit()
                .putFloat(PREF_ZERO_YAW, zeroYaw)
                .putFloat(PREF_ZERO_PITCH, zeroPitch)
                .putFloat(PREF_ZERO_ROLL, zeroRoll)
                .apply();
        calibratedMessageUntil = SystemClock.uptimeMillis() + 1800;
        performHapticFeedback(HapticFeedbackConstants.CONFIRM);
        invalidate();
    }

    @Override
    public boolean performClick() {
        super.performClick();
        calibrate();
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            return performClick();
        }
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        float centerX = width / 2f;
        float centerY = height * 0.49f;

        if (!sensorAvailable) {
            drawCenteredMessage(canvas, centerX, centerY, "未检测到姿态传感器");
            return;
        }
        if (!hasReading) {
            drawCenteredMessage(canvas, centerX, centerY, "正在读取姿态…");
            return;
        }

        // User-facing convention: lowering the head moves the pitch ladder downward.
        float yaw = normalize(rawYaw - zeroYaw);
        float pitch = normalize(zeroPitch - rawPitch);
        float roll = normalize(rawRoll - zeroRoll);
        float pixelsPerDegree = Math.min(width, height) / 50f;

        drawHeader(canvas, width);
        drawYawTape(canvas, centerX, width, yaw);
        drawPitchLadder(canvas, centerX, centerY, width, pitch, roll, pixelsPerDegree);
        drawRollScale(canvas, centerX, centerY, roll);
        drawAircraftSymbol(canvas, centerX, centerY);
        drawReadout(canvas, centerX, height, pitch, roll);
        drawStatusMessage(canvas, centerX, height, pitch, roll);
    }

    private void drawHeader(Canvas canvas, float width) {
        configureText(dp(12), Paint.Align.LEFT);
        canvas.drawText("LEQI  HUD LEVEL", dp(12), dp(25), paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("轻触归零", width - dp(12), dp(25), paint);
    }

    private void drawYawTape(Canvas canvas, float centerX, float width, float yaw) {
        configureText(dp(11), Paint.Align.CENTER);
        canvas.drawText(
                String.format(Locale.US, "YAW  %+.1f°", yaw),
                centerX,
                dp(47),
                paint);

        float baseline = dp(70);
        float pixelsPerDegree = width / 100f;
        int nearestMark = Math.round(yaw / 5f) * 5;

        canvas.save();
        canvas.clipRect(dp(10), dp(52), width - dp(10), dp(86));
        configureLine(dp(1));
        canvas.drawLine(dp(12), baseline, width - dp(12), baseline, paint);

        for (int offset = -12; offset <= 12; offset++) {
            int mark = nearestMark + offset * 5;
            float delta = normalize(mark - yaw);
            float x = centerX + delta * pixelsPerDegree;
            if (x < dp(12) || x > width - dp(12)) {
                continue;
            }

            boolean major = mark % 10 == 0;
            float tickLength = dp(major ? 9 : 5);
            configureLine(dp(major ? 2 : 1));
            canvas.drawLine(x, baseline, x, baseline + tickLength, paint);

            if (major) {
                int label = Math.round(normalize(mark));
                String text = label == 0
                        ? "0"
                        : String.format(Locale.US, "%+d", label);
                configureText(dp(9), Paint.Align.CENTER);
                canvas.drawText(text, x, baseline - dp(4), paint);
            }
        }
        canvas.restore();

        path.reset();
        path.moveTo(centerX, baseline);
        path.lineTo(centerX - dp(5), baseline + dp(8));
        path.lineTo(centerX + dp(5), baseline + dp(8));
        path.close();
        paint.setStyle(Paint.Style.FILL);
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.STROKE);
    }

    private void drawPitchLadder(
            Canvas canvas,
            float centerX,
            float centerY,
            float width,
            float pitch,
            float roll,
            float pixelsPerDegree) {
        canvas.save();
        canvas.clipRect(0f, dp(90), width, getHeight() - dp(65));
        canvas.rotate(-roll, centerX, centerY);
        canvas.translate(0f, pitch * pixelsPerDegree);

        for (int mark = -90; mark <= 90; mark += 5) {
            float y = centerY - mark * pixelsPerDegree;
            if (mark == 0) {
                configureLine(dp(3));
                canvas.drawLine(dp(28), y, centerX - dp(30), y, paint);
                canvas.drawLine(centerX + dp(30), y, width - dp(28), y, paint);
                continue;
            }

            float halfLength = dp(mark % 10 == 0 ? 45 : 28);
            configureLine(dp(mark % 10 == 0 ? 2 : 1));
            canvas.drawLine(centerX - halfLength, y, centerX + halfLength, y, paint);

            if (mark % 10 == 0) {
                configureText(dp(11), Paint.Align.RIGHT);
                canvas.drawText(Integer.toString(mark), centerX - halfLength - dp(7), y + dp(4), paint);
                paint.setTextAlign(Paint.Align.LEFT);
                canvas.drawText(Integer.toString(mark), centerX + halfLength + dp(7), y + dp(4), paint);
            }
        }
        canvas.restore();
    }

    private void drawRollScale(Canvas canvas, float centerX, float centerY, float roll) {
        configureLine(dp(1));
        float radius = Math.min(getWidth(), getHeight()) * 0.37f;
        int[] marks = {-45, -30, -20, -10, 0, 10, 20, 30, 45};
        for (int mark : marks) {
            double radians = Math.toRadians(mark);
            float outerX = centerX + (float) Math.sin(radians) * radius;
            float outerY = centerY - (float) Math.cos(radians) * radius;
            float tick = dp(mark == 0 || Math.abs(mark) == 30 ? 10 : 6);
            float innerX = centerX + (float) Math.sin(radians) * (radius - tick);
            float innerY = centerY - (float) Math.cos(radians) * (radius - tick);
            canvas.drawLine(innerX, innerY, outerX, outerY, paint);
        }

        double pointerRadians = Math.toRadians(-roll);
        float pointerX = centerX + (float) Math.sin(pointerRadians) * (radius - dp(15));
        float pointerY = centerY - (float) Math.cos(pointerRadians) * (radius - dp(15));
        path.reset();
        path.moveTo(pointerX, pointerY);
        path.lineTo(pointerX - dp(5), pointerY + dp(9));
        path.lineTo(pointerX + dp(5), pointerY + dp(9));
        path.close();
        paint.setStyle(Paint.Style.FILL);
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.STROKE);
    }

    private void drawAircraftSymbol(Canvas canvas, float centerX, float centerY) {
        configureLine(dp(3));
        canvas.drawLine(centerX - dp(62), centerY, centerX - dp(16), centerY, paint);
        canvas.drawLine(centerX + dp(16), centerY, centerX + dp(62), centerY, paint);
        canvas.drawLine(centerX - dp(16), centerY, centerX - dp(8), centerY + dp(8), paint);
        canvas.drawLine(centerX + dp(16), centerY, centerX + dp(8), centerY + dp(8), paint);
        canvas.drawCircle(centerX, centerY, dp(5), paint);
    }

    private void drawReadout(Canvas canvas, float centerX, float height, float pitch, float roll) {
        configureText(dp(15), Paint.Align.CENTER);
        String readout = String.format(
                Locale.US,
                "PITCH  %+.1f°     ROLL  %+.1f°",
                pitch,
                roll);
        canvas.drawText(readout, centerX, height - dp(32), paint);
    }

    private void drawStatusMessage(
            Canvas canvas,
            float centerX,
            float height,
            float pitch,
            float roll) {
        String message = null;
        if (SystemClock.uptimeMillis() < calibratedMessageUntil) {
            message = "姿态零点已校准";
            postInvalidateOnAnimation();
        } else if (Math.abs(pitch) <= LEVEL_TOLERANCE_DEGREES
                && Math.abs(roll) <= LEVEL_TOLERANCE_DEGREES) {
            message = "●  LEVEL";
        } else if (Math.abs(pitch) >= PITCH_WARNING_DEGREES
                && Math.abs(roll) >= ROLL_WARNING_DEGREES) {
            message = "PITCH / BANK LIMIT";
        } else if (Math.abs(pitch) >= PITCH_WARNING_DEGREES) {
            message = "PITCH LIMIT";
        } else if (Math.abs(roll) >= ROLL_WARNING_DEGREES) {
            message = "BANK LIMIT";
        }

        if (message != null) {
            configureText(dp(12), Paint.Align.CENTER);
            canvas.drawText(message, centerX, height - dp(10), paint);
        }
    }

    private void drawCenteredMessage(Canvas canvas, float centerX, float centerY, String message) {
        configureText(dp(17), Paint.Align.CENTER);
        canvas.drawText(message, centerX, centerY, paint);
    }

    private void configureLine(float strokeWidth) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(strokeWidth);
        paint.setTextAlign(Paint.Align.LEFT);
    }

    private void configureText(float textSize, Paint.Align align) {
        paint.setStyle(Paint.Style.FILL);
        paint.setTextSize(textSize);
        paint.setTextAlign(align);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private static float normalize(float degrees) {
        while (degrees > 180f) {
            degrees -= 360f;
        }
        while (degrees < -180f) {
            degrees += 360f;
        }
        return degrees;
    }
}
