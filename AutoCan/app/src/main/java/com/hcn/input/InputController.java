package com.hcn.input;

import android.hardware.input.InputManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.util.Log;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.support.annotation.NonNull;

/**
 * @author lhr
 * @time 2020/11/5
 * @description
 */

public class InputController {
    private String TAG = "InputController_";
    MyHande myHande;
    HandlerThread handlerThread;

    public InputController() {
         handlerThread = new HandlerThread("Decoder_R");
        handlerThread.start();
        myHande=new MyHande(handlerThread.getLooper());
    }


    public void sendTouchEventDown() {
        myHande.sendEmptyMessage(MyHande.myHande_down);
    }

    public void sendTouchEventUp() {
        myHande.sendEmptyMessage(MyHande.myHande_up);
    }

    public void sendTouchEventMove(int x,int y) {
        myHande.obtainMessage(MyHande.myHande_move,x,y).sendToTarget();
    }

    class MyHande extends Handler {
        public static final int myHande_down = 0;
        public static final int myHande_up = 1;
        public static final int myHande_move = 2;

        public MyHande(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case myHande_down:
                    injectTouchPadUpDownEvent(MotionEvent.ACTION_DOWN);
                    break;
                case myHande_up:
                    injectTouchPadUpDownEvent(MotionEvent.ACTION_UP);
                    break;
                case myHande_move:
                    injectTouchPadMoveEvent(MotionEvent.ACTION_MOVE, msg.arg1, msg.arg2, 0);
                    break;

            }
        }
    }

    private void injectTouchPadMoveEvent(int motionAction, float xOffset, float yOffset, int duration) {
        Log.i(TAG, "injectTouchPadMoveEvent:" + motionAction);
        if (motionAction != MotionEvent.ACTION_MOVE) {
            return;
        }
        if (duration < 0) {
            duration = 300;
        }
        Log.i(TAG, "injectTouchPadMoveEvent getHcnMousePositionX");

        float x1 = 0.0f;
        float y1 = 0.0f;

        try {
            x1 = InputManager.getInstance().getHcnMousePositionX();
            Log.i(TAG, "injectTouchPadMoveEvent x1:" + x1);
            y1 = InputManager.getInstance().getHcnMousePositionY();
            Log.i(TAG, "injectTouchPadMoveEvent y1:" + y1);
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return;
        }

        float x2 = x1 + xOffset;
        float y2 = y1 + yOffset;
        long now = SystemClock.uptimeMillis();
        if (duration == 0) {
            Log.i(TAG, "injectTouchPadMoveEvent injectMotionEvent begin");
            injectMotionEvent(InputDevice.SOURCE_TOUCHSCREEN, MotionEvent.ACTION_MOVE, now,
                    x2, y2, 1.0f);
            Log.i(TAG, "injectTouchPadMoveEvent injectMotionEvent end");
        } else {
            long startTime = now;
            long endTime = startTime + duration;
            while (now < endTime) {
                long elapsedTime = now - startTime;
                float alpha = (float) elapsedTime / duration;
                Log.i(TAG, "injectTouchPadMoveEvent injectMotionEvent begin 1");
                injectMotionEvent(InputDevice.SOURCE_TOUCHSCREEN, MotionEvent.ACTION_MOVE, now, lerp(x1, x2, alpha),
                        lerp(y1, y2, alpha), 1.0f);
                Log.i(TAG, "injectTouchPadMoveEvent injectMotionEvent end 1");
                now = SystemClock.uptimeMillis();
            }
        }

    }

    private void injectTouchPadUpDownEvent(int motionAction) {
        Log.i(TAG, "injectTouchPadUpDownEvent:" + motionAction);

        float x1 = 0.0f;
        float y1 = 0.0f;
        try {
            x1 = InputManager.getInstance().getHcnMousePositionX();
            Log.i(TAG, "injectTouchPadMoveEvent x1:" + x1);
            y1 = InputManager.getInstance().getHcnMousePositionY();
            Log.i(TAG, "injectTouchPadMoveEvent y1:" + y1);
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return;
        }

        if (motionAction == MotionEvent.ACTION_UP) {
            long now = SystemClock.uptimeMillis();
            injectMotionEvent(InputDevice.SOURCE_TOUCHSCREEN, MotionEvent.ACTION_UP, now, x1, y1, 0.0f);
        } else if (motionAction == MotionEvent.ACTION_DOWN) {
            long now = SystemClock.uptimeMillis();
            injectMotionEvent(InputDevice.SOURCE_TOUCHSCREEN, MotionEvent.ACTION_DOWN, now, x1, y1, 1.0f);
        }

    }

    public void setHaveTouchPad(boolean have) {
        Log.i(TAG, "setHaveTouchPad:" + have);
        InputManager.getInstance().setHcnShowMouseIcon(have);
    }

    private static final float lerp(float a, float b, float alpha) {
        return (b - a) * alpha + a;
    }


    /**
     * Builds a MotionEvent and injects it into the event stream.
     *
     * @param inputSource the InputDevice.SOURCE_* sending the input event
     * @param action      the MotionEvent.ACTION_* for the event
     * @param when        the value of SystemClock.uptimeMillis() at which the event happened
     * @param x           x coordinate of event
     * @param y           y coordinate of event
     * @param pressure    pressure of event
     */
    private void injectMotionEvent(int inputSource, int action, long when, float x, float y, float pressure) {
        Log.i(TAG, "injectMotionEvent in  ");
        final float DEFAULT_SIZE = 1.0f;
        final int DEFAULT_META_STATE = 0;
        final float DEFAULT_PRECISION_X = 1.0f;
        final float DEFAULT_PRECISION_Y = 1.0f;
        final int DEFAULT_EDGE_FLAGS = 0;
        MotionEvent event = MotionEvent.obtain(when, when, action, x, y, pressure, DEFAULT_SIZE,
                DEFAULT_META_STATE, DEFAULT_PRECISION_X, DEFAULT_PRECISION_Y,
                getInputDeviceId(inputSource), DEFAULT_EDGE_FLAGS);
        event.setSource(inputSource);
        Log.i(TAG, "injectMotionEvent: " + event);
        InputManager.getInstance().hcnInjectInputEvent(event,
                InputManager.INJECT_INPUT_EVENT_MODE_WAIT_FOR_FINISH);
        Log.i(TAG, "injectMotionEvent end");
    }

    private int getInputDeviceId(int inputSource) {
        final int DEFAULT_DEVICE_ID = 0;
        /*
        int[] devIds = InputDevice.getDeviceIds();
        for (int devId : devIds) {
            InputDevice inputDev = InputDevice.getDevice(devId);
            if (inputDev.supportsSource(inputSource)) {
                return devId;
            }
        }
        */
        return DEFAULT_DEVICE_ID;
    }
}
