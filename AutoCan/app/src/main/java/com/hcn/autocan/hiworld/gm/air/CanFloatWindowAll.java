package com.hcn.autocan.hiworld.gm.air;

import android.graphics.PixelFormat;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;

import com.hcn.autocan.CanApp;

import java.util.ArrayList;
import java.util.List;

public class CanFloatWindowAll {
    private static final String TAG = "CanFloatWindow";

    public static final int Position = 0;
    public static final int Priority = 1;

    private WindowManager.LayoutParams wmParams;
    private WindowManager mWindowManager;

    public static class ViewInfo {
        private int position = 0;
        private int priority = 0;
        private int windowType = LayoutParams.TYPE_PHONE;

        public ViewInfo(int position, int priority, int nType) {
            super();
            this.windowType = nType;
            this.position = position;
            this.priority = priority;
        }
    }

    private List<View> mViewList = null;
    private List<View> mCurrentShowList = null;

    public CanFloatWindowAll() {
        super();
        InitWindow();
    }

    private void InitWindow() {
        mWindowManager = (WindowManager) CanApp.GetInstance().getApplicationContext().getSystemService(
                CanApp.GetInstance().getApplicationContext().WINDOW_SERVICE);

        wmParams = new WindowManager.LayoutParams();
        wmParams.type = LayoutParams.TYPE_PHONE;
        wmParams.format = PixelFormat.RGBA_8888;
        wmParams.flags = LayoutParams.FLAG_NOT_FOCUSABLE;
        wmParams.gravity = Gravity.LEFT | Gravity.BOTTOM;
        wmParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
        wmParams.height = WindowManager.LayoutParams.WRAP_CONTENT;

        mViewList = new ArrayList<View>();
        mCurrentShowList = new ArrayList<View>();
    }

    public void ShowView(View view) {
        if (view == null) {
            return;
        }

        if (!IsCanShow(view)) {
            Log.i(TAG, "ShowView return");
            return;
        }

        if (view.getTag() != null) {
            wmParams.gravity = ((ViewInfo) view.getTag()).position;
            wmParams.type = ((ViewInfo) view.getTag()).windowType;
        }

        wmParams.width = view.getMeasuredWidth();
        wmParams.height = view.getMeasuredHeight();
        if (wmParams.type == LayoutParams.TYPE_SYSTEM_ERROR) {
            wmParams.flags = LayoutParams.FLAG_ALT_FOCUSABLE_IM;
        }

        mWindowManager.addView(view, wmParams);

        mCurrentShowList.add(view);
        Log.i(TAG, "ShowView Ok");
    }

    public void HideView(View view, boolean bAfterHide) {
        if (view == null) {
            return;
        }

        if (!IsCanHide(view)) {
            Log.i(TAG, "HideView return");
            return;
        }

        mWindowManager.removeView(view);

        mCurrentShowList.remove(view);
        if (bAfterHide) {
            AfterHide();
        }
    }

    public void UpdateView(View view) {
        if (view == null) {
            return;
        }

        if (!IsCanShow(view)) {
            return;
        }

        if (view.getTag() != null) {
            wmParams.gravity = ((ViewInfo) view.getTag()).position;
            wmParams.type = ((ViewInfo) view.getTag()).windowType;
        }

        wmParams.width = view.getMeasuredWidth();
        wmParams.height = view.getMeasuredHeight();
        if (view != null) {
            view.postInvalidate();
        }

        mWindowManager.updateViewLayout(view, wmParams);
    }

    private boolean IsCanShow(View view) {
        if (!mViewList.contains(view)) {
            mViewList.add(view);
        }

        if (mViewList.size() > 0) {
            int nNeedShowViewPriority = ((ViewInfo) view.getTag()).priority;
            for (int i = 0; i < mViewList.size(); i++) {
                if (mViewList.get(i) != view) {
                    int nPriority = ((ViewInfo) mViewList.get(i).getTag()).priority;
                    if (nPriority > nNeedShowViewPriority) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private boolean IsCanHide(View view) {
        if (mViewList.contains(view)) {
            mViewList.remove(view);
        }

        for (int i = 0; i < mCurrentShowList.size(); i++) {
            if (mCurrentShowList.get(i) == view) {
                return true;
            }
        }

        return false;
    }

    private void AfterHide() {
        if (mViewList.size() != mCurrentShowList.size()) {
            Log.i(TAG, "AfterHide mViewList:" + mViewList.size()
                    + "--mCurrentShowList:" + mCurrentShowList.size());
            for (int i = 0; i < mViewList.size(); i++) {
                boolean bCanShowView = true;
                for (int j = 0; j < mCurrentShowList.size(); j++) {
                    if (mViewList.get(i) == mCurrentShowList.get(j)) {
                        bCanShowView = false;
                        break;
                    }
                }

                if (bCanShowView) {
                    if (IsCanShow(mViewList.get(i))) {
                        if (mViewList.get(i).getTag() != null) {
                            wmParams.gravity = ((ViewInfo) mViewList.get(i).getTag()).position;
                            wmParams.type = ((ViewInfo) mViewList.get(i).getTag()).windowType;
                        }

                        wmParams.width = mViewList.get(i).getMeasuredWidth();
                        wmParams.height = mViewList.get(i).getMeasuredHeight();

                        mWindowManager.addView(mViewList.get(i), wmParams);

                        mCurrentShowList.add(mViewList.get(i));
                        Log.i(TAG, "AfterHide Show List");
                    }
                    Log.i(TAG, "AfterHide Show List end");
                }
            }
        }
    }
}
