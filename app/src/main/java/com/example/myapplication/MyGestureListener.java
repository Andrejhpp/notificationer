package com.example.myapplication;

import android.view.GestureDetector;
import android.view.MotionEvent;
import com.example.myapplication.SwipeCallBack;

public class MyGestureListener extends GestureDetector.SimpleOnGestureListener {
    static final int SWIPE_THRESHOLD = 100;
    static final int SWIPE_VELOCITY_THRESHOLD = 100;

    private final SwipeCallBack callBack;

    public MyGestureListener(SwipeCallBack callBack) {
        this.callBack = callBack;
    }

    @Override
    public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
        float dx = e2.getX() - e1.getX();
        float dy = e2.getY() - e1.getY();

        if (Math.abs(dx) > Math.abs(dy)) {
            if (Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD && Math.abs(dx) > SWIPE_THRESHOLD) {
                if (dx > 0) {
                    callBack.onSwipeRight();
                }
                else {
                    callBack.onSwipeLeft();
                }
                return true;
            }
        }
        else {
            if (Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD && Math.abs(dy) > SWIPE_VELOCITY_THRESHOLD) {
                if (dy > 0) {
                    callBack.onSwipeDown();
                }
                else {
                    callBack.onSwipeUp();
                }
                return true;
            }
        }

        return false;
    }
}
