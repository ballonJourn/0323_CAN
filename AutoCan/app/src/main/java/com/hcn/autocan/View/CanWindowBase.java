package com.hcn.autocan.View;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.CanApp;

public abstract class CanWindowBase {
    private static final String TAG = "Can_CanWindowBase";
    private WindowManager.LayoutParams wmParams;
    protected View mLayout = null;
    private boolean mbIsShow = false;
    protected Context mContext = null;
    public final static int MessageShow = 1;
    public final static int MessageHide = 2;
    public final static int MessageShowWithoutTimeout = 3;
    public final static int MessageUpdata = 4;
    public final static int MessageOthers = 5;
    boolean isCanReUpdata = false;

    public CanWindowBase() {
        wmParams = new WindowManager.LayoutParams();
        wmParams.type = LayoutParams.TYPE_PHONE;
        wmParams.format = PixelFormat.RGBA_8888;
        wmParams.flags = LayoutParams.FLAG_NOT_FOCUSABLE;
        wmParams.gravity = Gravity.LEFT | Gravity.BOTTOM;

        wmParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
        wmParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
    }

    protected void SetLayout(int resource) {
        SetLayout(resource, Gravity.LEFT | Gravity.BOTTOM);// Gravity.LEFT |Gravity.BOTTOM
    }

    protected void SetLayout(int resource, int pos) {
        SetLayout(resource, pos, 0, LayoutParams.TYPE_PHONE);
    }

    protected void SetLayout(int resource, int nPos, int nPriority, int windowType) {
        SetLayout(resource, nPos, 0, windowType, true);
    }

    protected void SetLayout(int resource, int nPos, int nPriority, int windowType, boolean enableClick) {
        LayoutInflater inflater = (LayoutInflater) CanApp.GetInstance().getApplicationContext().getSystemService(CanApp.GetInstance().getApplicationContext().LAYOUT_INFLATER_SERVICE);
        mLayout = inflater.inflate(resource, null);

        wmParams.gravity = nPos;
        wmParams.type = windowType;

        int width = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int height = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        mLayout.measure(width, height);

        wmParams.width = mLayout.getMeasuredWidth();
        wmParams.height = mLayout.getMeasuredHeight();

        if (enableClick == false) {
            wmParams.flags |= LayoutParams.FLAG_NOT_TOUCHABLE;//不接受点击事件
            wmParams.flags |= LayoutParams.FLAG_NOT_TOUCH_MODAL;//不阻塞事件传递到后面的窗口
        }

        if (wmParams.type == LayoutParams.TYPE_SYSTEM_ERROR
                || wmParams.type == LayoutParams.TYPE_STATUS_BAR_PANEL+10) {
            wmParams.flags = LayoutParams.FLAG_ALT_FOCUSABLE_IM | LayoutParams.FLAG_LAYOUT_IN_SCREEN;
            wmParams.flags |= LayoutParams.FLAG_NOT_FOCUSABLE ;//不阻塞事件传递到后面的窗口
//			wmParams.systemUiVisibility =  View.SYSTEM_UI_FLAG_LAYOUT_STABLE
//					| View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
//					| View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
//					| View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
//					| View.SYSTEM_UI_FLAG_FULLSCREEN
//					| View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        }

        mLayout.setTag(nPriority);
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

    public void SetViewVisible(int id, boolean bVisible) {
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


    protected abstract void Update();

    protected void Show(int Millis) {
        ShowWithoutTimeout();
        if (Millis == 0x00) {
            handler.sendEmptyMessageDelayed(MessageHide, 3000);
        } else {
            handler.sendEmptyMessageDelayed(MessageHide, Millis);
        }

    }

    protected void HideView() {
        if (!mbIsShow) {
            Log.i(TAG, "CanAirView already hide!");
            return;
        }
        mbIsShow = false;
        if (mLayout != null) {
            CanApp.GetInstance().GetCanFloatWindow().HideView(mLayout);
        }
    }

    protected void ShowWithoutTimeout() {

        Update();

        if (mbIsShow) {
            Log.i(TAG, "CanAirView already show!");
            if (mLayout != null) {
                CanApp.GetInstance().GetCanFloatWindow().UpdateView(mLayout, wmParams);
            }
        } else {
            mbIsShow = true;
            if (mLayout != null) {
                CanApp.GetInstance().GetCanFloatWindow().ShowView(mLayout, wmParams);
            }
        }
        //// reset time for display
        //handler.removeMessages(MessageHide);

    }

    public void Refresh() {
        synchronized (this) {
            if (handler.hasMessages(MessageHide)) {
                handler.removeMessages(MessageHide);
            }
            handler.sendEmptyMessage(MessageShow);
        }
    }

    /**
     * 设置隐藏时间的刷新方法
     * @param Millis 弹窗隐藏时间
     */
    public void Refresh(int Millis) {
        synchronized (this) {
            handler.removeMessages(MessageHide);
            Message msg = Message.obtain();
            msg.what = MessageShow;
            msg.arg1 = Millis;
            handler.sendMessage(msg);
        }
    }

    public void Hide() {
        synchronized (this) {
            handler.sendEmptyMessage(MessageHide);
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
            handler.removeMessages(MessageShow);
            handler.sendEmptyMessage(MessageHide);
        }
    }

    /**
     * 当前是否显示窗口
     * @return
     */
    public boolean getShow() {
        return mbIsShow;
    }

	public void hcnSendEmptyMessage(Message message) {
		synchronized (this) {

			handler.removeMessages(message.what);
			handler.sendMessage(message);
		}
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
                Show(msg.arg1);
            } else if (msg.what == MessageHide) {
                HideView();
            } else if (msg.what == MessageShowWithoutTimeout) {
                ShowWithoutTimeout();
            } else if (msg.what == MessageUpdata) {
                Update();
                if (mbIsShow) {
                    if (mLayout != null) {
                        CanApp.GetInstance().GetCanFloatWindow().UpdateView(mLayout, wmParams);
                    }
                }
            }
            super.handleMessage(msg);
        }

        ;
    };

}
