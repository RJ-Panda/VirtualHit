package com.virtualhit.app;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.Surface;
import android.view.WindowManager;

/**
 * Lightweight Game Rotation Vector sensor reader for landscape tablet/phone tilt.
 * Outputs normalized X (steering / roll) and Y (pitch) in [-1.0, 1.0] relative to a recalibratable 0-point.
 */
public class GyroController implements SensorEventListener {

    public interface OnGyroUpdateListener {
        void onGyroUpdated(float normX, float normY);
    }

    private final SensorManager sensorManager;
    private final Sensor rotationSensor;
    private final WindowManager windowManager;
    private OnGyroUpdateListener listener;

    private final float[] rotMatrix = new float[9];
    private final float[] remappedMatrix = new float[9];
    private final float[] orientation = new float[3];

    private boolean hasZero = false;
    private float zeroAzimuth = 0f;
    private float zeroPitch = 0f;
    private float zeroRoll = 0f;

    private float lastRawAzimuth = 0f;
    private float lastRawPitch = 0f;
    private float lastRawRoll = 0f;

    private float normX = 0f;
    private float normY = 0f;
    private float maxTiltDegrees = 35.0f;
    private boolean registered = false;

    public GyroController(Context context) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Sensor gameRot = sensorManager != null ? sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR) : null;
        if (gameRot == null && sensorManager != null) {
            gameRot = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        }
        rotationSensor = gameRot;
    }

    public boolean isAvailable() {
        return rotationSensor != null;
    }

    public void setListener(OnGyroUpdateListener listener) {
        this.listener = listener;
    }

    public void setMaxTiltDegrees(float deg) {
        this.maxTiltDegrees = Math.max(15f, Math.min(60f, deg));
    }

    public float getMaxTiltDegrees() {
        return maxTiltDegrees;
    }

    public float getNormX() {
        return normX;
    }

    public float getNormY() {
        return normY;
    }

    public void recalibrate() {
        zeroAzimuth = lastRawAzimuth;
        zeroPitch = lastRawPitch;
        zeroRoll = lastRawRoll;
        hasZero = true;
        normX = 0f;
        normY = 0f;
        if (listener != null) {
            listener.onGyroUpdated(0f, 0f);
        }
    }

    public void start() {
        if (sensorManager != null && rotationSensor != null && !registered) {
            sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_GAME);
            registered = true;
        }
    }

    public void stop() {
        if (sensorManager != null && registered) {
            sensorManager.unregisterListener(this);
            registered = false;
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_GAME_ROTATION_VECTOR
                && event.sensor.getType() != Sensor.TYPE_ROTATION_VECTOR) {
            return;
        }

        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values);

        int rotation = Surface.ROTATION_90;
        if (windowManager != null && windowManager.getDefaultDisplay() != null) {
            rotation = windowManager.getDefaultDisplay().getRotation();
        }

        // Remap to match current screen orientation so tilting left/right = X, forward/back = Y
        switch (rotation) {
            case Surface.ROTATION_90:
                SensorManager.remapCoordinateSystem(rotMatrix, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remappedMatrix);
                break;
            case Surface.ROTATION_270:
                SensorManager.remapCoordinateSystem(rotMatrix, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remappedMatrix);
                break;
            case Surface.ROTATION_180:
                SensorManager.remapCoordinateSystem(rotMatrix, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remappedMatrix);
                break;
            default:
                System.arraycopy(rotMatrix, 0, remappedMatrix, 0, 9);
                break;
        }

        SensorManager.getOrientation(remappedMatrix, orientation);
        lastRawAzimuth = orientation[0];
        lastRawPitch = orientation[1];
        lastRawRoll = orientation[2];

        if (!hasZero) {
            zeroAzimuth = lastRawAzimuth;
            zeroPitch = lastRawPitch;
            zeroRoll = lastRawRoll;
            hasZero = true;
        }

        // Steering left/right in landscape: azimuth/roll delta; forward/back tilt: pitch delta
        float dRollDeg = (float) Math.toDegrees(wrapAngle(lastRawRoll - zeroRoll));
        float dPitchDeg = (float) Math.toDegrees(wrapAngle(lastRawPitch - zeroPitch));

        // Combine small roll/azimuth smoothly? Roll in remapped landscape is screen-plane wheel turn (or Z-tilt)
        // Actually in remapped landscape:
        // orientation[1] (pitch) = tilting top edge away/toward user (Y axis)
        // orientation[2] (roll)  = tilting left/right edge up/down (X axis)
        float rawX = clamp(dRollDeg / maxTiltDegrees, -1f, 1f);
        float rawY = clamp(dPitchDeg / maxTiltDegrees, -1f, 1f);

        // Smooth low-pass filter to remove micro-jitter
        normX = normX * 0.65f + rawX * 0.35f;
        normY = normY * 0.65f + rawY * 0.35f;

        if (listener != null) {
            listener.onGyroUpdated(normX, normY);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private static float wrapAngle(float rad) {
        while (rad > Math.PI) rad -= (float) (2.0 * Math.PI);
        while (rad < -Math.PI) rad += (float) (2.0 * Math.PI);
        return rad;
    }

    private static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }
}
