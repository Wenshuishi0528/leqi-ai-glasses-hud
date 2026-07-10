package com.leqi.glasses.devcheck;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/** Converts the glasses' fused rotation vector into smoothed yaw, pitch and roll angles. */
final class AttitudeSensor implements SensorEventListener {
    interface Listener {
        void onAttitude(float yawDegrees, float pitchDegrees, float rollDegrees);
    }

    private static final float SMOOTHING = 0.18f;

    private final SensorManager sensorManager;
    private final Sensor rotationSensor;
    private final Listener listener;
    private final float[] rotationMatrix = new float[9];
    private final float[] displayMatrix = new float[9];
    private final float[] orientation = new float[3];

    private boolean initialized;
    private float smoothYaw;
    private float smoothPitch;
    private float smoothRoll;

    AttitudeSensor(Context context, Listener listener) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR);
        this.listener = listener;
    }

    boolean start() {
        if (rotationSensor == null) {
            return false;
        }
        initialized = false;
        return sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_GAME);
    }

    void stop() {
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_GAME_ROTATION_VECTOR) {
            return;
        }

        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values);
        if (!SensorManager.remapCoordinateSystem(
                rotationMatrix,
                SensorManager.AXIS_X,
                SensorManager.AXIS_Z,
                displayMatrix)) {
            return;
        }
        SensorManager.getOrientation(displayMatrix, orientation);

        float yaw = (float) Math.toDegrees(orientation[0]);
        float pitch = (float) Math.toDegrees(orientation[1]);
        float roll = (float) Math.toDegrees(orientation[2]);
        if (!initialized) {
            smoothYaw = yaw;
            smoothPitch = pitch;
            smoothRoll = roll;
            initialized = true;
        } else {
            smoothYaw += shortestAngleDelta(yaw, smoothYaw) * SMOOTHING;
            smoothPitch += shortestAngleDelta(pitch, smoothPitch) * SMOOTHING;
            smoothRoll += shortestAngleDelta(roll, smoothRoll) * SMOOTHING;
        }
        listener.onAttitude(
                normalize(smoothYaw),
                normalize(smoothPitch),
                normalize(smoothRoll));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // The fused sensor continuously updates its own accuracy.
    }

    private static float shortestAngleDelta(float target, float current) {
        return normalize(target - current);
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
