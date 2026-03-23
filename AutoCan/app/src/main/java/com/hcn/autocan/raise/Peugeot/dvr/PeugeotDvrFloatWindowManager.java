package com.hcn.autocan.raise.Peugeot.dvr;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.view.WindowManager.LayoutParams;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.raise.Peugeot.Decoder_Raise_Peugeot;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;


/**
 * Created by xieyuguang
 * Date: 2020/5/27
 * Description:
 */
public class PeugeotDvrFloatWindowManager{

	private Context mContext;
	private LayoutParams params_screen = null;
	private View mFloatView;
	private TextView showInfo = null;
	private View selectList = null;
	private MsgHandler mMsgHandler;
	private Button listItem1, listItem2, listItem3, listItem4;

	private static PeugeotDvrFloatWindowManager mPeugeotDvrFloatWindowManager = null;

	private boolean isFloatViewAttach = false;
	private int touchX = 0, touchY = 0;
	private int px = 0, py = 0;

	public static PeugeotDvrFloatWindowManager getInstance(){
		if(mPeugeotDvrFloatWindowManager == null){
			mPeugeotDvrFloatWindowManager = new PeugeotDvrFloatWindowManager();
		}
		return mPeugeotDvrFloatWindowManager;
	}

	WindowManager mWindowManager;
	private WindowManager getWindowManager() {
		if (mWindowManager == null) {
			mWindowManager = ((WindowManager) mContext.getSystemService("window"));
		}
		return mWindowManager;
	}

	public void init(Context context){
		if (isFloatViewAttach) {
			return;
		}
		if(mMsgHandler == null){
			mMsgHandler = new MsgHandler();
		}
		this.mContext = context;
		params_screen = new LayoutParams();
	}

	public void showDvrView(){
		if (isFloatViewAttach) {
			return;
		}
		removeDvrView();
		params_screen.type = WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;
		params_screen.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
		params_screen.format = PixelFormat.RGBA_8888;
		params_screen.width = WindowManager.LayoutParams.WRAP_CONTENT;
		params_screen.height = WindowManager.LayoutParams.WRAP_CONTENT;
		params_screen.gravity = Gravity.END | Gravity.BOTTOM;
		if (!isFloatViewAttach) {
			if (mFloatView == null) {
				mFloatView = new DvrFloatView(mContext);
			}
			getWindowManager().addView(mFloatView, params_screen);
			((Decoder_Raise_Peugeot)CanApp.GetInstance().getCanService().getBaseDecorder()).setMsgHandler(mMsgHandler);
			isFloatViewAttach = true;
		}
	}

	public void removeDvrView(){
		if (isFloatViewAttach) {
			if (mFloatView != null) {
				getWindowManager().removeView(mFloatView);
				mFloatView = null;
			}
			((Decoder_Raise_Peugeot)CanApp.GetInstance().getCanService().getBaseDecorder()).setMsgHandler(null);
			isFloatViewAttach = false;
		}
	}

	private void parseDvrInfo(byte[] pData){
		if(showInfo == null) return;
		String strDvrState = getStr(R.string.dvr_state) + " : ";
		if(Util.getData(pData[3],7)==1) {
			strDvrState =  strDvrState + getStr(R.string.dvr_activated);
		}else{
			strDvrState = strDvrState + getStr(R.string.dvr_unactivated);
		}
		String strDrivingDvr = getStr(R.string.dvr_when_driving) + " : ";
		if(Util.getData(pData[3],6)==1) {
			strDrivingDvr =  strDrivingDvr + "ON";
		}else{
			strDrivingDvr = strDrivingDvr + "OFF";
		}
		String strAutoDvr = getStr(R.string.dvr_auto_emergency) + " : ";
		if(Util.getData(pData[3],5)==1) {
			strAutoDvr =  strAutoDvr + "ON";
		}else{
			strAutoDvr = strAutoDvr + "OFF";
		}
		String strSaveState = getStr(R.string.dvr_save_state) + " : ";
		switch(Util.getData(pData[3],0,1)){
			case 0:
				strSaveState= strSaveState + getStr(R.string.Normal);
				break;
			case 1:
				strSaveState= strSaveState + getStr(R.string.dvr_saving);
				break;
			case 2:
				strSaveState= strSaveState + getStr(R.string.dvr_save_success);
				break;
			case 3:
				strSaveState= strSaveState + getStr(R.string.dvr_save_fail);
				break;
		}
		String strPlayState = getStr(R.string.play_state) + " : ";
		switch(pData[4]){
			case 0:
				strPlayState= strPlayState + getStr(R.string.not_play);
				break;
			case 1:
				strPlayState= strPlayState + getStr(R.string.bnr_jp_play);
				break;
			case 2:
				strPlayState= strPlayState + getStr(R.string.bnr_jp_pause);
				break;
			case 3:
				strPlayState= strPlayState + getStr(R.string.bnr_jp_cd_stop);
				break;
			case 4:
				strPlayState= strPlayState + getStr(R.string.bnr_jp_quick_pre);
				break;
			case 5:
				strPlayState= strPlayState + getStr(R.string.bnr_jp_quick_next);
				break;
			case 6:
				strPlayState= strPlayState + getStr(R.string.dvr_prev_video);
				break;
			case 7:
				strPlayState= strPlayState + getStr(R.string.dvr_next_video);
				break;
		}
		String strDvrState2 = getStr(R.string.dvr_state) + "2 : ";
		switch(pData[5]){
			case 0:
				strDvrState2= strDvrState2 + getStr(R.string.Normal);
				break;
			case 1:
				strDvrState2= strDvrState2 + getStr(R.string.sdcard_abnormal_broken);
				break;
			case 2:
				strDvrState2= strDvrState2 + getStr(R.string.driving_dvr_unavailable);
				break;
			case 3:
				strDvrState2= strDvrState2 + getStr(R.string.plz_insert_sdcard);
				break;
		}
		String strSDcard = getStr(R.string.sdcard_memory_percent) + " : "+pData[6]+"%";

		showInfo.setText(strDvrState+"\n"
				+strDrivingDvr+"\n"
				+strAutoDvr+"\n"
				+strSaveState+"\n"
				+strPlayState+"\n"
				+strDvrState2+"\n"
				+strSDcard);
	}

	private void parseDataList(byte[] pData){
		if(listItem1 == null || pData.length <= 9) return;
		byte[] data  = new byte[pData.length-9];
		String isoString = "";
		for(int i = 0;i < pData.length - 10;i++) {//校验位不解析
			data[i] = pData[i+9];
		}
		try {
			isoString = new String(data,"ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			Log.i("RAISE_PSA_DVR","version err "+e.getMessage());
			e.printStackTrace();
		}
		if(isoString.equals("")) return;
		switch(pData[3]) {
			case 0:
			listItem1.setText(isoString);
			break;
			case 1:
			listItem2.setText(isoString);
			break;
			case 2:
			listItem3.setText(isoString);
			break;
			case 3:
			listItem4.setText(isoString);
			break;
		}
	}

	private void resetListText(){
		listItem1.setText(getStr(R.string.dvr_list_select_1));
		listItem2.setText(getStr(R.string.dvr_list_select_2));
		listItem3.setText(getStr(R.string.dvr_list_select_3));
		listItem4.setText(getStr(R.string.dvr_list_select_4));
	}

	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources()
				.getString(str_id);
	}

	private class MsgHandler extends Handler{
		@Override
		public void handleMessage(Message msg) {
			super.handleMessage(msg);
			if(msg.what == 1){
				byte[] pData = (byte[]) msg.obj;
//				Log.i("XYG","pData.length = "+pData.length);
				parseDvrInfo(pData);
			}
			if(msg.what == 2){
				byte[] pData = (byte[]) msg.obj;
				parseDataList(pData);
			}
		}
	}


	private class DvrFloatView extends LinearLayout implements View.OnClickListener{

		public DvrFloatView(Context context){
			super(context);
			LayoutInflater inflater = LayoutInflater.from(context);
			View view = inflater.inflate(R.layout.layout_dvr_psa, this);
			view.findViewById(R.id.btn_close).setOnClickListener(this);
			view.findViewById(R.id.btn_driving_dvr).setOnClickListener(this);
			view.findViewById(R.id.btn_auto_dvr).setOnClickListener(this);
			view.findViewById(R.id.btn_save).setOnClickListener(this);
			view.findViewById(R.id.btn_enter_daily).setOnClickListener(this);
			view.findViewById(R.id.btn_enter_emergency).setOnClickListener(this);
			view.findViewById(R.id.btn_play).setOnClickListener(this);
			view.findViewById(R.id.btn_pause).setOnClickListener(this);
			view.findViewById(R.id.btn_stop).setOnClickListener(this);
			view.findViewById(R.id.btn_forward).setOnClickListener(this);
			view.findViewById(R.id.btn_backward).setOnClickListener(this);
			view.findViewById(R.id.btn_next).setOnClickListener(this);
			view.findViewById(R.id.btn_prev).setOnClickListener(this);
			//
			listItem1 = (Button) view.findViewById(R.id.btn_select1);
			listItem1.setOnClickListener(this);
			listItem2 = (Button) view.findViewById(R.id.btn_select2);
			listItem2.setOnClickListener(this);
			listItem3 = (Button) view.findViewById(R.id.btn_select3);
			listItem3 .setOnClickListener(this);
			listItem4 = (Button) view.findViewById(R.id.btn_select4);
			listItem4.setOnClickListener(this);
			view.findViewById(R.id.btn_prev_page).setOnClickListener(this);
			view.findViewById(R.id.btn_next_page).setOnClickListener(this);
			view.findViewById(R.id.btn_return).setOnClickListener(this);
			//
			showInfo = view.findViewById(R.id.show_info);
			selectList = view.findViewById(R.id.list_select);
		}

		@Override
		public void onClick(View v) {
			switch(v.getId()){
				case R.id.btn_close:
					removeDvrView();
					break;
				case R.id.btn_driving_dvr:
					semdDvrCmd(0);
					break;
				case R.id.btn_auto_dvr:
					semdDvrCmd(1);
					break;
				case R.id.btn_enter_daily:
					semdDvrCmd(2);
					showInfo.setVisibility(View.GONE);
					selectList.setVisibility(View.VISIBLE);
					break;
				case R.id.btn_enter_emergency:
					semdDvrCmd(3);
					showInfo.setVisibility(View.GONE);
					selectList.setVisibility(View.VISIBLE);
					break;
				case R.id.btn_pause:
					semdDvrCmd(4);
					break;
				case R.id.btn_play:
					semdDvrCmd(5);
					break;
				case R.id.btn_stop:
					semdDvrCmd(6);
					break;
				case R.id.btn_next:
					semdDvrCmd(7);
					break;
				case R.id.btn_prev:
					semdDvrCmd(8);
					break;
				case R.id.btn_forward:
					semdDvrCmd(9);
					break;
				case R.id.btn_backward:
					semdDvrCmd(0x0A);
					break;
				case R.id.btn_select1:
					semdDvrCmd(0x0B);
					showInfo.setVisibility(View.VISIBLE);
					selectList.setVisibility(View.GONE);
					break;
				case R.id.btn_select2:
					semdDvrCmd(0x0C);
					showInfo.setVisibility(View.VISIBLE);
					selectList.setVisibility(View.GONE);
					break;
				case R.id.btn_select3:
					semdDvrCmd(0x0D);
					showInfo.setVisibility(View.VISIBLE);
					selectList.setVisibility(View.GONE);
					break;
				case R.id.btn_select4:
					semdDvrCmd(0x0E);
					showInfo.setVisibility(View.VISIBLE);
					selectList.setVisibility(View.GONE);
					break;
				case R.id.btn_return:
					showInfo.setVisibility(View.VISIBLE);
					selectList.setVisibility(View.GONE);
					break;
				case R.id.btn_save:
					semdDvrCmd(0x0F);
					break;
				case R.id.btn_prev_page:
					resetListText();
					semdDvrCmd(0x11);
					break;
				case R.id.btn_next_page:
					resetListText();
					semdDvrCmd(0x10);
					break;
			}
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
					int dx = touchX - (int) e.getRawX();
					int dy = touchY - (int) e.getRawY();
					params_screen.x = px + dx;
					params_screen.y = py + dy;
					getWindowManager().updateViewLayout(this, params_screen);
					break;
				case MotionEvent.ACTION_UP:
				default:
					break;
			}
			return true;
		}
	}

	private void semdDvrCmd(int para){
		byte[] data = new byte[4];
		data[0] = 0x05;
		data[1] = (byte) 0xAA;
		data[2] = (byte) para;
		data[3] = 0x01;
		CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		data[3] = 0x00;
		CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
	}

}
