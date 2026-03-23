package com.hcn.autocan.hiworld.gm.air;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager.LayoutParams;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.CanApp;
import com.hcn.util.Util;

/**
 * @author user
 */
public abstract class CanWindowBaseALL {
    private static final String TAG = MyContants.TAG + "CanWindowBase";

    protected View mLayout = null;
    private boolean mbIsShow = false;

    public final int MessageShow = 1;
    public final int MessageHide = 2;
    public final int MessageShowWithoutTimeout = 3;
    public final int MessageHideButShowNew = 4;
    public final int MessageRadarPageRefrush = 5;
    public final int MessageUpdata = 6;
    public final int MessageOthers = 7;
    boolean isCanReUpdata = false;
    private CanFloatWindowAll gFloatWindow;
    private int showTime = 3000;

    /**
     * @param showTime delayMillis
     */
    public void setShowTime(int showTime) {
        this.showTime = showTime;
    }

    protected void SetLayout(int resource) {
        SetLayout(resource, Gravity.LEFT | Gravity.BOTTOM);// Gravity.LEFT |Gravity.BOTTOM
        gFloatWindow = new CanFloatWindowAll();
    }

    protected void SetLayout(int resource, int pos) {
        SetLayout(resource, pos, 0, LayoutParams.TYPE_PHONE);
    }

    protected void SetLayout(int resource, int nPos, int nPriority, int windowType) {
        LayoutInflater inflater = (LayoutInflater) CanApp.GetInstance().getApplicationContext().getSystemService(CanApp.GetInstance().getApplicationContext().LAYOUT_INFLATER_SERVICE);
        mLayout = inflater.inflate(resource, null);

        int width = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int height = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        mLayout.measure(width, height);
        width = mLayout.getMeasuredWidth();
        height = mLayout.getMeasuredHeight();
        mLayout.setTag(new CanFloatWindowAll.ViewInfo(nPos, nPriority, windowType));
    }

    protected View GetLayout() {
        return mLayout;
    }

    protected void SetViewImageByID(int id, int nResID) {
        if (mLayout != null) {
            ImageView view = (ImageView) mLayout.findViewById(id);
            if (view != null) {
                view.setImageResource(nResID);
            }
        }
    }

    protected void SetViewTextByID(int id, String nStr) {
        if (mLayout != null) {
            TextView view = (TextView) mLayout.findViewById(id);
            if (view != null) {
                view.setText(nStr);
            }
        }
    }

    protected void SetViewVisible(int id, boolean bVisible) {
        if (mLayout != null) {
            View view = (View) mLayout.findViewById(id);
            if (view != null) {
                if (bVisible) {
                    view.setVisibility(View.VISIBLE);
                } else {
                    view.setVisibility(View.INVISIBLE);
                }
            }
        }
    }

    protected void SetViewVisible2(int id, boolean bVisible) {
        if (mLayout != null) {
            View view = (View) mLayout.findViewById(id);
            if (view != null) {
                if (bVisible) {
                    view.setVisibility(View.VISIBLE);
                } else {
                    view.setVisibility(View.GONE);
                }
            }
        }
    }

    protected abstract void Update() throws RemoteException;

    protected void Show() throws RemoteException {
        Update();
        if (Util.isPort()) {
            return;
        }
        if (mbIsShow) {
            Log.i(TAG, "CanView already show!");
            if (mLayout != null) {
                gFloatWindow.UpdateView(mLayout);
            }
        } else {
            mbIsShow = true;
            if (mLayout != null) {
                gFloatWindow.ShowView(mLayout);
            }
        }

        handler.removeMessages(MessageHide);
        handler.sendEmptyMessageDelayed(MessageHide, showTime);
    }

    protected void Hide(boolean bAfterShow) {
        if (!mbIsShow) {
            Log.i(TAG, "CanAirView already hide!");
            return;
        }
        mbIsShow = false;
        if (mLayout != null) {
            gFloatWindow.HideView(mLayout, bAfterShow);
        }
    }

    protected void ShowWithoutTimeout() throws RemoteException {
        Update();
        if (mbIsShow) {
            Log.i(TAG, "CanAirView already show!");
            if (mLayout != null) {
                gFloatWindow.UpdateView(mLayout);
            }
        } else {
            mbIsShow = true;
            if (mLayout != null) {
                gFloatWindow.ShowView(mLayout);
            }
        }
    }

    public void Refresh() {
        synchronized (this) {
            handler.sendEmptyMessage(MessageShow);
        }
    }

    public void Hide() {
        synchronized (this) {
            handler.sendEmptyMessage(MessageHide);
        }
    }

    public void RadarPageRefresh() {
        synchronized (this) {
            handler.sendEmptyMessage(MessageRadarPageRefrush);
        }
    }

    public void RefreshWithoutTimeout() {
        synchronized (this) {
            isCanReUpdata = true;
            handler.removeMessages(MessageShow);
            handler.removeMessages(MessageHide);
            handler.sendEmptyMessage(MessageShowWithoutTimeout);
        }
    }

    public void RefreshWithoutTimeoutEx() {
        synchronized (this) {
            isCanReUpdata = true;
            handler.removeMessages(MessageShow);
            handler.removeMessages(MessageHide);
            handler.sendEmptyMessageDelayed(MessageShowWithoutTimeout, 800);
        }
    }

    public void RefreshUpdata() {
        synchronized (this) {
            if (isCanReUpdata) {
                handler.sendEmptyMessage(MessageUpdata);
            }
        }
    }

    public void RefreshUpdataEx() {
        synchronized (this) {
            handler.sendEmptyMessage(MessageUpdata);
        }
    }

    public void RefreshDelayUpdata(int times) {
        synchronized (this) {
            if (isCanReUpdata) {
                handler.sendEmptyMessageDelayed(MessageUpdata, times);
            }
        }
    }

    public void HideMsg() {
        synchronized (this) {
            isCanReUpdata = false;
            handler.removeMessages(MessageUpdata);
            handler.removeMessages(MessageShowWithoutTimeout);
            handler.removeMessages(MessageRadarPageRefrush);
            handler.removeMessages(MessageShow);
            handler.sendEmptyMessage(MessageHide);
        }
    }

    public void HideMsgButShowNew() {
        synchronized (this) {
            handler.sendEmptyMessage(MessageHideButShowNew);
        }
    }

    public boolean getShow() {
        return mbIsShow;
    }

    public void hcnSendEmptyMessage(int msgid) {
        synchronized (this) {
            handler.removeMessages(msgid);
            handler.sendEmptyMessage(msgid);
        }
    }

    public void hcnSendEmptyMessageDelayed(int msgid, int times) {
        synchronized (this) {
            handler.removeMessages(msgid);
            handler.sendEmptyMessageDelayed(msgid, times);
        }
    }

    public void beforeHandleMessage(Message msg) {
    }

    Handler handler = new Handler() {
        public void handleMessage(Message msg) {
            beforeHandleMessage(msg);
            if (msg.what == MessageShow) {
                try {
                    Show();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            } else if (msg.what == MessageHide) {
                Hide(true);
            } else if (msg.what == MessageShowWithoutTimeout) {
                try {
                    ShowWithoutTimeout();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            } else if (msg.what == MessageHideButShowNew) {
                Hide(false);
            } else if (msg.what == MessageRadarPageRefrush) {
                mLayout.invalidate();
            } else if (msg.what == MessageUpdata) {
                try {
                    Update();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
                if (mbIsShow) {
                    if (mLayout != null) {
                        gFloatWindow.UpdateView(mLayout);
                    }
                }
            }
            super.handleMessage(msg);
        }
    };
}
