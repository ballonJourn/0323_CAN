package com.hcn.autocan.oudi.baic;

import java.io.UnsupportedEncodingException;
import java.util.Arrays;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ToggleButton;
import static android.carsource.McuConstant.*;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.common.*;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

public class BAIC_DataDecorder extends CanDataBaseDecorder{
	private String TAG = "BAIC";
	private int mCurMinute = -1;
	CanbusData_BAIC mCanbusData = null;
	private int[] doorValue = new int[6];
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;

	int[] VISIBLE_ID = {
			R.id.air_set_air_off_on,
			R.id.air_set_ac,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
	};

	int[] INVISIBLE_ID = {
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
			R.id.air_set_auto,
			R.id.air_set_dual,
			R.id.air_set_wind_mode,
			R.id.air_set_ac_max,
			R.id.air_set_wind_up,
	};

	public BAIC_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new CanbusData_BAIC();
		air_obj = new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		if (AutoCanBusType.OD_BAIC_M50F == CanApp.getCanBusType()) {
			air_obj.setVisibleID(VISIBLE_ID);
			air_obj.setInvisibleID(INVISIBLE_ID);
		}

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_BJ20
				|| CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_HS_S3L
				|| CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_BJ40 ){
				init360();
		}else{
			mRadarVedioView.SetRadarDisplay(2, true);
		}
	}

	public void init360(){
		mRadarVedioView.SetRadarDisplay(0, true);
		mRadarOnClick = new  MyRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						layout_360_ctrl.setVisibility(View.VISIBLE);
						ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.GONE );
						imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
						imgv.setVisibility(View.GONE);

						Button btn_temp;
						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
						btn_temp.setVisibility(View.VISIBLE);
						btn_temp.setText(R.string.baic_nomal_view);
						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
						btn_temp.setVisibility(View.VISIBLE);
						btn_temp.setText(R.string.baic_overlook_view);
						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
						btn_temp.setVisibility(View.VISIBLE);
						btn_temp.setText(R.string.baic_bird_eye_view);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
						btn_temp.setVisibility(View.GONE);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
						btn_temp.setVisibility(View.GONE);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
						btn_temp.setVisibility(View.GONE);
						btn_temp=null;
						mHandler.removeMessages(DISMISS_ICON);
						mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
						break;
					case MotionEvent.ACTION_UP:
						break;
					case MotionEvent.ACTION_MOVE:
						break;
				}
			}
		});
	}
	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if (CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_M50F) {
			int[][] menuItem = { { R.drawable.can_air, R.string.main_carAir } };
			return menuItem;
		} else {
			return null;
		}

	}

	private byte[] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub 
		switch (pData[0]) {

		case 0x21:
			if(Util.getData(pData[8],2,2) == 1) {		//模拟器bit6,协议bit2
				PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
			}
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, 0);
			break;
		case 0x20:
			if ((pData[2] & 0xFF) == 0x08 || (pData[2] & 0xFF) == 0x09) {
				handleKnob(pData);
			} else {
				if ((pData[3] & 0xff) == 1) {
					handleSWCPress(pData[2] & 0xFF);
				} else if ((pData[3] & 0xff) == 2) {
					handleSWCContinuePress();
				} else {
					handleSWCRelease(mCurrentSWCKeyCode);
				}
			}
			break;
		case 0x24:
			ReadDoorInfo(pData, size);
			break;
		case 0x30:// version
			updateVersionInfo(mCanbusData,pData,size);
			break;
		case 0x22:
			ReadRearRadarInfo(pData, size);
			break;
		case 0x23:
			ReadFrontRadarInfo(pData, size);
			break;
		case 0x33:
			ReadCameraStatus(pData);
			break;
		case 0x29:
			ReadAngleInfo(pData, size);
			break;
		
		}
		NotifyUI(mCanbusData, 0);

		return false;
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		if (AccOn == 1) {
			byte[] pData = new byte[3];
			pData[0] = (byte) 0x90;
			pData[1] = 0x01;
			pData[2] = 0x22;
			sendCmdToCan(pData, pData.length);
		} else {
			for (int i = 0; i < doorValue.length; i++) {
				doorValue[i] = 0;
			}
		}
	}
	
	private void ReadCameraStatus(byte[] pData){
		mCanbusData.cameraStatus = (pData[2] & 0xFF);

	}
	private void handleKnob(byte[] pData){
		if((pData[2] & 0xFF) == 0x08){
			for(int i=0; i<(pData[3] & 0xFF); i++){
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			}
		}else if((pData[2] & 0xFF) == 0x09){
			for(int i=0; i<(pData[3] & 0xFF); i++){
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			}
		}
	}
	
	private void ReadFrontRadarInfo(byte[] pData, int size) {
		if (pData[2] == 0x00) {
			mRadarVedioView.mFrontLeft = 8;
			mRadarView.mFrontLeft = 8;
		} else {
			mRadarVedioView.mFrontLeft = GetRadarLevel(
					Util.byteToInt(pData[2]), 4);
			mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}

		if (pData[3] == 0x00) {
			mRadarVedioView.mFrontMidLeft = 8;
			mRadarView.mFrontMidLeft = 8;
		} else {
			mRadarVedioView.mFrontMidLeft = GetRadarLevel(
					Util.byteToInt(pData[3]), 4);
			mRadarView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[3]),
					4);
		}

		if (pData[4] == 0x00) {
			mRadarVedioView.mFrontMidRight = 8;
			mRadarView.mFrontMidRight = 8;
		} else {
			mRadarVedioView.mFrontMidRight = GetRadarLevel(
					Util.byteToInt(pData[4]), 4);
			mRadarView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[4]),
					4);
		}

		if (pData[5] == 0x00) {
			mRadarVedioView.mFrontRight = 8;
			mRadarView.mFrontRight = 8;
		} else {
			mRadarVedioView.mFrontRight = GetRadarLevel(
					Util.byteToInt(pData[5]), 4);
			mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
		}

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	private void ReadRearRadarInfo(byte[] pData, int size) {

		if (pData[2] == 0x00) {
			mRadarVedioView.mRearLeft = 8;
			mRadarView.mRearLeft = 8;
		} else {
			mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]),4);
			mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}
		if (pData[3] == 0x00) {
			mRadarVedioView.mRearMidLeft = 8;
			mRadarView.mRearMidLeft = 8;
		} else {
			mRadarVedioView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
			mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
		}
		if (pData[4] == 0x00) {
			mRadarVedioView.mRearMidRight = 8;
			mRadarView.mRearMidRight = 8;
		} else {
			mRadarVedioView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
			mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]),4);
		}
		if (pData[5] == 0x00) {
			mRadarVedioView.mRearRight = 8;
			mRadarView.mRearRight = 8;
		} else {
			mRadarVedioView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
			mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
		}

		/*
		 * Message msg = new Message(); msg.arg1 = Util.getData(pData[6], 7);
		 * mRadarSwitchHandler.sendMessage(msg);
		 */

		if (mbackCarStatus == START) {

			mRadarVedioView.RefreshUpdata();
		} else {
			// mRadarView.Refresh();
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}

	}

	private Handler mRadarSwitchHandler = new Handler() {
		public void handleMessage(Message msg) {
			RelativeLayout relLayout = (RelativeLayout) mRadarVedioView
					.getLayout().findViewById(R.id.radar_right_show_layout);
			if (msg.arg1 == 1) {
				relLayout.setVisibility(View.VISIBLE);
			} else {
				relLayout.setVisibility(View.GONE);
			}
			relLayout = null;
		};
	};

	private int GetRadarLevel(int data, int max) {

		int level = 0;

		if (max == 3) {
			if (data == 1) {
				level = 1;
			} else if (data == 2) {
				level = 4;
			} else if (data == 3) {
				level = 7;
			} else {
				level = 8;
			}
		} else if (max == 4) {
			if (data == 1) {
				level = 1;
			} else if (data == 2) {
				level = 3;
			} else if (data == 3) {
				level = 5;
			} else if (data == 4) {
				level = 7;
			} else {
				level = 8;
			}
		}

		return level;
	}

	/**
	 * @param pData
	 *            -1 表示右 1表示左
	 * */
	private void ReadAngleInfo(byte[] pData, int size) {

		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((pData[3] & 0xFF) << 8) + (pData[2] & 0xFF));
		Log.e(TAG, "tmpdata:" + tmpdata);
		
		if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_D60 ||
				CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_BJ20){
			if(0x1f00 - tmpdata > 0){
				direction = -1;
				eps = (int) (((0x1f00 - tmpdata) * 54.0) / (0x1f00 - 0x0B00));
			}else{
				direction = 1;
				eps = (int) ((-(0x1f00 - tmpdata) * 54.0) / (0x1f00 - 0x0B00));
			}
		}else if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_X55 ||
                CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_HS_S3L ||  //协议无，咨询协议厂的
				CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_M50F){
			if(0x1e80 - tmpdata > 0){
				direction = -1;
				eps = (int) (((0x1e80 - tmpdata) * 54.0) / (0x1e80 - 0x0774));
			}else{
				direction = 1;
				eps = (int) ((-(0x1e80 - tmpdata) * 54.0) / (0x1e80 - 0x0774));
			}
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	private void ReadDoorInfo(byte[] pData, int size) {
		int[] doorInfos = new int[6];

		mDoorView.mFrontLeft = doorInfos[0] = Util.getData(pData[2], 6, 6);
		mDoorView.mFrontRight = doorInfos[1] = Util.getData(pData[2], 7, 7);
		mDoorView.mRearLeft = doorInfos[2] = Util.getData(pData[2], 4, 4);
		mDoorView.mRearRight = doorInfos[3] = Util.getData(pData[2], 5, 5);
		mDoorView.mRear = doorInfos[4] = Util.getData(pData[2], 3, 3);
		mDoorView.mFront = doorInfos[5] = Util.getData(pData[2], 2);

		Log.e(TAG, "mFrontLeft:" + mDoorView.mFrontLeft);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		Log.e(TAG, "nIsHasOneOpen:" + nIsHasOneOpen);
		if (!Arrays.equals(doorInfos, doorValue)) {
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		doorValue = doorInfos;
	}

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.airPower( Util.getData(pData[2], 7,7));
		air_obj.AC(Util.getData(pData[2], 6, 6));
		if (Util.getData(pData[6], 3, 3) == 1) {
			air_obj.ACMax(2);
		} else {
			air_obj.ACMax(0);
		}
		if (Util.getData(pData[2], 5, 5) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[2], 5, 5) == 1) {
			air_obj.cycleMode(1);
		}
		if (Util.getData(pData[6], 5,5) == 1) {
			air_obj.cycleMode(3);
		}
		air_obj.SmallAuto(Util.getData(pData[2],4,4));	//AUTO 2 级指示
		air_obj.autoMode(Util.getData(pData[2],3,3)); 	//AUTO 1 级指示
		air_obj.dual(Util.getData(pData[2], 2,2));
		air_obj.maxFront(Util.getData(pData[2], 1,1));
		air_obj.rear(Util.getData(pData[2], 0,0));
		air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
		if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_M50F) {
			air_obj.windLevelMax(6);
		}else {
			air_obj.windLevelMax(8);
		}
		air_obj.windLevel(Util.getData(pData[3], 0, 3));
		air_obj.setLeftTemp((pData[4]&0xff) + getStr(R.string.hw_haval_air_level));

		if((pData[5] & 0xFF) == 0x00) {
			air_obj.setRightTemp("LO");
		}else if((pData[5] & 0xFF) == 0x1F) {
			air_obj.setRightTemp("HI");
		}else {
			if (Util.getData(pData[6], 0, 0) == 0) {
				air_obj.setRightTemp((pData[5] & 0xFF) * 0.5 + 15.5 + "℃");
			} else {
				air_obj.setRightTemp((pData[5] & 0xff) + 59 + "℉");
			}
		}

		air_obj.frontDisFog(Util.getData(pData[6], 7, 7));
		air_obj.rearDisFog(Util.getData(pData[6], 6, 6));
		air_obj.setEcon(Util.getData(pData[6], 4, 4));
		air_obj.leftChairHeat(Util.getData(pData[7], 4, 6));
		air_obj.rightChairHeat(Util.getData(pData[7], 0, 2));
		air_obj.setWindIntensity(Util.getData(pData[8], 0, 1));

		if (CanApp.air_show &&
				((air_obj.getWind_level()>0) || (air_obj.getPowerFlag()>0))) {
			mAirView.Refresh();	//空调弹框
		} else  {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}



	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	public void handleSWCPress(int keycode) {
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
		case 0x01:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x02:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x03:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x05:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x06:
			if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
			    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x17:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x18:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x19:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x20:
			mCurrentSWCKeyCode=K_BACKLIGHT;
			break;
		case 0x21:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x22:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x23:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x24:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
			break;
		case 0x25:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x26:
		case 0x28:
		case 0x30:
		case 0x32:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x27:
		case 0x29:
		case 0x31:
		case 0x33:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;

			default:
				break;
		}

	}

	public void handleSWCRelease(int keycode) {

		Log.e(TAG, "handleSWCRelease");
		if (mCurrentSWCKeyCode == 0) {
			return;
		}
		if (!mbSWCLongPress) {
			if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			} else {
				PerformSWCKey(mCurrentSWCKeyCode);
			}
		}
		mbSWCLongPress = false;
		mHandler.removeMessages(SWC_LONG_PRESS);

		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	private void ReadVersionInfo(byte[] pData, int size) {

		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		Log.e(TAG, "length:" + pData.length);
		isoString = isoString.substring(2, size);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_BAIC();
		}
		return mCanbusData;
	}

	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow();

		if(t.second % 3 == 0){
			byte[] data = new byte[3];
			data[0] = (byte) 0xC2;
			data[1] = 0x01;
			if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_X35_16){
				data[2] = 1;
			}else if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_X35_17){
				data[2] = 2;
			}else if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_X35_15){
				data[2] = 0;
			}else if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_X35_18){
				data[2] = 3;
			}
			sendCmdToCan(data, data.length);
		}

		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
		}
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		switch (wParam) {
		 }
		return super.SendData(wParam, lParamH, lParamL);

	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		// SendData(canBusMediaInfo, 0, 0);
//		sendMediaInfo();
	}

	private int mCurSource = -1;

	private void sendMediaInfo() {

		byte[] sendData = new byte[17];

		sendData[0] = (byte) 0xC6;
		sendData[1] = 0x0e;
		sendData[2] = 0x02;
		sendData[3] = (byte) (MediaInfo.mCurrentIndex >> 8);
		sendData[4] = (byte) MediaInfo.mCurrentIndex;

		if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
			sendCmdToCan(sendData, sendData.length);
		}
	}
	
	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		super.ModeChangCallBack(curMode, arg1);
		mCurSource = curMode;
		byte[] data = new byte[17];
		data[0] = (byte) 0xC0;
		data[1] = 0x08;
		switch (curMode) {
		case AppMode.TUNER:
			RadioInfo();
			return;
		case AppMode.MUSIC:
		case AppMode.VIDEO:
//			sendMediaInfo();
			data[2] = 0x08;
			break;
		case AppMode.NAVI:
			break;
		case AppMode.IPOD:
			break;
		case AppMode.AUX:
			break;
		
		case AppMode.BTA2DP: 
			data[2] = 0x0B;
			break;
		}
		data[3] = 0x00;
		sendCmdToCan(data, data.length);
	}
	
	@Override
	public void RequestData() {
		byte[] data = new byte[3];
		data[0] = (byte) 0xC2;
		data[1] = 0x01;
		if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_X35_16){
			data[2] = 1;
		}else if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_X35_17){
			data[2] = 2;
		}else if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_X35_15){
			data[2] = 0;
		}else if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_X35_18){
			data[2] = 3;
		}
		sendCmdToCan(data, data.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch(msg.what) {
			case DISMISS_ICON:
				layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl=null;
				imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				break;

		}
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		byte[] data = new byte[3];
		data[0] = (byte) 0xC4;
		data[1] = 0x01;
		data[2] = (byte) vol;
		sendCmdToCan(data, data.length);
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte[] data = new byte[17];
		data[0] = (byte) 0xC0;
		data[1] = 0x08;
		data[2] = 0x01;
		data[3] = 0x01;
		Log.e(TAG, ""+RadioInfoData.RadioInfo_Freq);
		switch (RadioInfoData.RadioInfo_band) {
		case 0:
		case 1:
		case 2:
			data[4] = 0x00;
			data[5] = (byte) RadioInfoData.RadioInfo_Freq;
			data[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8);
			break;
		
		case 3:
		case 4:
			data[4] = 0x01;
			data[5] = (byte) RadioInfoData.RadioInfo_Freq;
			data[6] = (byte) (RadioInfoData.RadioInfo_Freq << 8);
			break;
		}
		data[7] = (byte) (RadioInfoData.RadioInfo_FreqNum % 6);
		sendCmdToCan(data, data.length);
		return false;
	}

	private ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.crtl_360_front: //normal
					sendStringCmd("C1020101");
					break;
				case R.id.crtl_360_rear: //overlook
					sendStringCmd("C1020102");
					break;
				case R.id.crtl_360_left://bird view?
					sendStringCmd("C1020103");
					break;
				case R.id.crtl_360_right://right / front right

					break;
				case R.id.crtl_360_left_right://rear left

					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.camera_close:

					break;
				case R.id.crtl_360_vision_set: //rear right

					break;
				case R.id.ctrl_360_serven: //2D 3D切换开关

					break;
				case R.id.ctrl_360_eight: //全景

					break;
				case R.id.camera_change:
					break;
				default:
					break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final int DISMISS_ICON=2;
	private static final int CHANG=3;
	private int dealWindMode(int data) {
		switch (data) {
			case 0x00:
				return 0;
			case 0x01:
				return MyContants.WM_DOWN;
			case 0x02:
				return MyContants.WM_PARALLEL;
			case 0x03:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x04:
				return MyContants.WM_UP;
			case 0x05:
				return MyContants.WM_UP_DOWN;
			case 0x06:
				return MyContants.WM_UP_PARALLEL;
			case 0x07:
				return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return 0;
	}

	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020001");
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020101");
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020401");
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020601");
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020701");
				}
				break;
			case R.id.air_set_wind_pall_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020801");
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020901");
				}
				break;
			case R.id.air_set_wind_up_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020A01");
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020B01");
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020C01");
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020D01");
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8020E01");
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("A8021201");
				}
				break;

			default:
				break;
		}
		return super.callBackOnTouch(v, event);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
	}

	@Override
	public void dealAirSet() {
		if(CanApp.getCanBusType() != AutoCanBusType.OD_BAIC_M50F) {
			super.dealAirSet();
			return;
		}

		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
		}
	}


}
