package com.hcn.autocan.oudi.gm;

import android.content.Context;
import android.graphics.PixelFormat;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;

import com.hcn.autocan.R;

/**
 * 欧迪
 *Aux界面需要显示视频画面，同时浮窗提供按键发送指令控制功能
 */
public class PanelButtonOnAuxManager {

	private Context mContext = null;
	private View.OnTouchListener mListener = null;
	private boolean isFloatViewAttach = false;
	private View mFloatView;
	private WindowManager.LayoutParams params_screen = null;
	private int touchX = 0, touchY = 0;
	private int px = 0, py = 0;

	private WindowManager mWindowManager;
	private WindowManager getWindowManager() {
		if (mWindowManager == null) {
			mWindowManager = ((WindowManager) mContext.getSystemService("window"));
		}
		return mWindowManager;
	}

	public PanelButtonOnAuxManager(Context mContext, View.OnTouchListener mListener){
		this.mContext = mContext;
		this.mListener = mListener;
		params_screen = new WindowManager.LayoutParams();
	}

	public void showPanel(){
		if(isFloatViewAttach){
			return;
		}
		//配置屏幕参数
		params_screen.type = WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;//ERROR
		params_screen.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
		params_screen.format = PixelFormat.RGBA_8888;
		params_screen.width = WindowManager.LayoutParams.WRAP_CONTENT;
		params_screen.height = WindowManager.LayoutParams.WRAP_CONTENT;
		params_screen.gravity = Gravity.BOTTOM | Gravity.START;
		//
		if (mFloatView == null) {
			mFloatView = new PanelView(mContext, mListener);
		}
		getWindowManager().addView(mFloatView, params_screen);
		isFloatViewAttach = true;
	}

	public void removePanel(){
		if (isFloatViewAttach) {
			if (mFloatView != null) {
				getWindowManager().removeView(mFloatView);
				mFloatView = null;
				isFloatViewAttach = false;
			}
		}
	}

	public boolean getIsFloatViewAttach(){
		return isFloatViewAttach;
	}

	private class PanelView extends LinearLayout {

		public PanelView(Context context, OnTouchListener listener) {
			super(context);
			LayoutInflater inflater = LayoutInflater.from(context);
			View view = inflater.inflate(R.layout.oudi_panel_button, this);
			view.findViewById(R.id.btn_close).setOnTouchListener(listener);
			view.findViewById(R.id.button1).setOnTouchListener(listener);
			view.findViewById(R.id.button2).setOnTouchListener(listener);
			view.findViewById(R.id.button3).setOnTouchListener(listener);
			view.findViewById(R.id.button4).setOnTouchListener(listener);
			view.findViewById(R.id.button5).setOnTouchListener(listener);
			view.findViewById(R.id.button6).setOnTouchListener(listener);
			view.findViewById(R.id.button7).setOnTouchListener(listener);
			view.findViewById(R.id.button8).setOnTouchListener(listener);
			view.findViewById(R.id.button9).setOnTouchListener(listener);
			view.findViewById(R.id.buttonA).setOnTouchListener(listener);
			view.findViewById(R.id.buttonB).setOnTouchListener(listener);
			view.findViewById(R.id.buttonC).setOnTouchListener(listener);
			view.findViewById(R.id.buttonD).setOnTouchListener(listener);
			view.findViewById(R.id.buttonE).setOnTouchListener(listener);
		}

		@Override
		public boolean onTouchEvent(MotionEvent e) {
			switch (e.getAction()) {
				case MotionEvent.ACTION_DOWN:
					touchX = (int) e.getRawX();
					touchY = (int) e.getRawY();
					px = params_screen.x;
					py = params_screen.y;
					break;
				case MotionEvent.ACTION_MOVE:
					int dx = (int) e.getRawX() - touchX;
					int dy = (int) e.getRawY() - touchY;
					params_screen.x = px + dx;
					params_screen.y = py - dy;
					getWindowManager().updateViewLayout(this, params_screen);
					break;
				case MotionEvent.ACTION_UP:
				default:
					break;
			}
			return super.onTouchEvent(e);
		}

	}

}
