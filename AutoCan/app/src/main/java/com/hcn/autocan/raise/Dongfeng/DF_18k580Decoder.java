package com.hcn.autocan.raise.Dongfeng;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.os.Handler;
import android.os.Message;
import android.radio.RadioInfo;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.HCNConstants;
import com.hcn.util.Util;
import com.hcn.common.*;
/*
 *协议：睿志诚_东风风光和江西五十铃_串口通信协议V1.01.019
 * 1、0xEF语音控制暂时不做
 */
public class DF_18k580Decoder extends CanDataBaseDecorder {
	String TAG= HCNConstants.TAG+"DF_18k580Decoder_";

	Candata18k580 mCanbusData = null;
	private RadarOnClick mRadarOnClick = null;

	private final int TUBplus = 0x192001;
	private final int TUBsub = 0x192002;

	public static final int E400_UP = 2019062601;
	public static final int E400_DOWN = 2019062602;

	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_right_heat,
			R.id.air_set_left_heat,
			R.id.air_set_dual,
			R.id.air_set_wind_up,
	};

	int[] AIR_VISIBLE_ID={
			R.id.air_set_ptc,
			R.id.air_set_ac_max,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_palle,
			R.id.air_set_rear_switch,
			R.id.air_set_wind_mode,
	};

	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;

	int[][] Menu  = {
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
	};

	int[][] Menu_EV3 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_warn, R.string.main_carfault },
	};

	int[][] Menu_E400 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_warn, R.string.main_carfault },
	};

	int[][] Menu_Mux = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
	};

	int[][] Menu_Air_360  = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
	};

	int[][] Menu_set  = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo }
	};

	int[][] Menu_Air = {
			{ R.drawable.can_air, R.string.main_carAir },
	};

	public DF_18k580Decoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		air_obj=new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(AIR_VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		mRadarOnClick = new ChangAnRadarOnClick();
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18k580
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_580) {
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
		}

		mRadarVedioView.SetRadarDisplay(0, true);
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18k580
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_580) {
			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {

				@Override
				public void OnTouch(View v, MotionEvent  event) {
					switch(event.getAction())
					{
						case MotionEvent.ACTION_DOWN:
							layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
							layout_360_ctrl.setVisibility(View.VISIBLE);
							layout_360_ctrl=null;
							imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
							imgv.setVisibility(View.GONE);
							Button btn=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
							btn.setVisibility(View.GONE);
							Button btn1=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
							btn1.setVisibility(View.GONE);
							ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
							camera_close.setVisibility(View.VISIBLE);
							camera_close=null;
							mHandler.removeMessages(DISMISS_ICON);
							mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
							break;
						case MotionEvent.ACTION_MOVE:

							break;
						case MotionEvent.ACTION_UP:

							break;
					}

				}
			});
		}

		mCanbusData = new Candata18k580();

		initSetting();
		readWarningInfo(new byte[]{}, 0);
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18k580
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_580) {
			return Menu;
		}

		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_19EV3){
			return Menu_EV3;
		}
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18E400){
			return Menu_E400;
		}
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Isuzu_Mux
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_E3){
			return Menu_Mux;
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_22_S560) {
			return Menu_Air;
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_20_580Pro){
			return Menu_Air_360;
		}
		if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_24MUX){
			return Menu_set;
		}

		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_500
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_22YI
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_22YUHU){
			return null;
		}
		return null;
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null){
			return;
		}
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if (imageID == R.drawable.can_setting){
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if( imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		if( imageID == R.drawable.can_warn) {
			canActivity.switchFragment(DFCarFaultFragment.class.getName());
		}
		if (imageID == R.drawable.can_panorama) {
			byte[] cmdChange = new byte[3];
			cmdChange[0] = (byte) 0x87;
			cmdChange[1] = 0x01;
			cmdChange[2] = 0x01;
			sendCmdToCan(cmdChange, cmdChange.length);
			handle360Video(true);
		}

	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		sendStringCmd("90017F");
	}

	@Override
	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if(mCanbusData == null) {
			mCanbusData = new Candata18k580();
		}
		return mCanbusData;
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0]&0xFF){
			case 0x21:
				if(pData[3] == 0x00){
					handleSWCRelease(mCurrentSWCKeyCode);
					prekeycode = 0x00;
				}else{
					if((pData[2]&0xFF) == 0xF1){
//                            mCurrentSWCKeyCode = TUBsub;
						for(int i=0; i<(pData[3]&0xFF); i++) {
							PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
						}
					}else if((pData[2]&0xFF) == 0xF2){
//                            mCurrentSWCKeyCode = TUBplus;
						for(int i=0; i<(pData[3]&0xFF); i++) {
							PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
						}
					}else if((pData[2]&0xFF) == 0xF3){
						//
						for(int i=0; i<(pData[3]&0xFF); i++) {
							PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CW);
						}
					}else if((pData[2]&0xFF) == 0xF4){
						//
						for(int i=0; i<(pData[3]&0xFF); i++) {
							PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CCW);
						}
					}else {
						//非旋钮
						handleSWCPress(pData[2] & 0xFF);
					}
				}
				break;
			case 0x24:
				//360,330s,370
				ReadRearRadarFor3(pData, size);
				break;
			case 0x25://580radar
				ReadRearRadar(pData, size);
				break;
			case 0x28:
				readDoorInfo(pData, size);
				break;
			case 0x23:
				readAirInfo(pData, size);
				break;
			case 0x36:
				if(Util.getData(pData[2], 7) == 0x01) {
					mCanbusData.outdoortemp = "-" + Util.getData(pData[2], 0, 6) + "℃";
				} else {
					mCanbusData.outdoortemp = Util.getData(pData[2], 0, 6) + "℃";
				}
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case 0x37:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18k580
						||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_580
						||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_20_580Pro ) {
					read360State(pData, size);
				}
				break;
			case 0x7F:
				ReadVersionInfo(pData, size);
				break;
			case 0x27://原车信息
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_19EV3
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18E400){
					readCarInfo(pData, size);
				}
				break;
			case 0x29:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_19EV3
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18E400
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Isuzu_Mux
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_E3
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_24MUX
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_20_580Pro){
					readSettingInfo(pData, size);
				}
				break;
			case 0x30:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_19EV3
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18E400
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Isuzu_Mux
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_24MUX
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Isuzu_QL){
					readAngleInfo(pData, size);
				}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_580
						||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_22YI
						||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18_S560_ChangeModel
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_500 ){
					readAngleInfo_1E8A(pData, size);
				}
				break;
			case 0x31:
				if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_E3) {
					readCarModeInfo(pData, size);
				}
				break;
			case 0x41://原车故障信息
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_19EV3
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18E400){
					readWarningInfo(pData, size);
				}
				break;
			case 0x7D:
				//睿志诚_车辆信息_串口通讯协议V3.6
				handleSpeed(pData);
				break;
		}
		return false;
	}

	private void ReadRearRadarFor3(byte[] pData, int size) {
		// TODO Auto-generated method stub
		mRadarVedioView.mRearLeft = getRadarLevelForDis(pData[2]);
		mRadarVedioView.mRearMidLeft = getRadarLevelForDis(pData[2]);
		mRadarVedioView.mRearMidRight =getRadarLevelForDis(pData[3]);
		mRadarVedioView.mRearRight =getRadarLevelForDis(pData[3]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	//1:  紅2 黃3 。藍2。
	//2:  紅2 黃3 。藍1。
	//3  :紅2 黃3 。
	//4:  紅2 黃2 。
	//5:  紅2  黃1 。
	//6:  紅2
	//7:  紅1
	//8:  無

	private int getRadarLevelForDis(byte data ) {
		// TODO Auto-generated method stub
		int radarData = 0;
		radarData=data&0xff;
		int level_temp=8;

		if(radarData>=0&&radarData<=17) {
			level_temp=7;
		}else if(radarData>17&&radarData<=47) {
			level_temp=6;
		}else if(radarData>47&&radarData<=65) {
			level_temp=5;
		}else if(radarData>65&&radarData<=80) {
			level_temp=4;
		}else if(radarData>80&&radarData<=95) {
			level_temp=3;
		}else if(radarData>95&&radarData<=110) {
			level_temp=2;
		}else if(radarData>110&&radarData<=120) {
			level_temp=1;
		}else {
			level_temp=8;
		}

		return level_temp;
	}

	private int prekeycode = 0x00;
	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		if(keycode == prekeycode) {
			return;
		}
		prekeycode = keycode;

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
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x05:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18k580
						||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_580) {
					if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING
							||BTinfo2.bt_status==BTinfo2.CALL_STATE_INCALL) {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}else {
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
					}

				}else {
					if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
							BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
					{
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					}else
					{
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}
				}
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x0B:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18E400){
					mCurrentSWCKeyCode = E400_UP;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}else{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x0C:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18E400){
					mCurrentSWCKeyCode = E400_DOWN;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}else{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x32:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x80:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x81:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x82:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x83:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x84://disp
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x85:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x86:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x87:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x88:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x89:
				mCurrentSWCKeyCode = K_BAND;
				break;
			case 0x8A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x8B://BT
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x8C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x8D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x8E:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18k580
						||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_580) {
					start360();
				}
				break;
			case 0x8F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
				break;
			case 0x90://media
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x91:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x92:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x93:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x94:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x95:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x96:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x97:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x98:
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x99:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			default:
				break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
		// TODO Auto-generated method stub
		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			mHandler.removeMessages(SWC_LONG_PRESS);
			mCurrentSWCKeyCode = 0;
			mSWCKeyIntervalTime = 0;
			return;
		}
		mHandler.removeMessages(SWC_LONG_PRESS);
		if(keycode == OpandoraKeyIndex.KEY_POWER) {
			keycode = OpandoraKeyIndex.KEY_MUTE;
		}
		if(keycode == E400_UP) {
			keycode = OpandoraKeyIndex.KEY_SEEK_UP;
		}
		if(keycode == E400_DOWN) {
			keycode = OpandoraKeyIndex.KEY_SEEK_DOWN;
		}
		if (keycode != 0x00 ) {
			PerformSWCKey(keycode);
		}
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	@Override
	public void handleSWCLongPress() {
		// TODO Auto-generated method stub
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mbSWCLongPress = true;
		switch (mCurrentSWCKeyCode) {
			case OpandoraKeyIndex.KEY_VOL_ADD:
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
				break;
			case OpandoraKeyIndex.KEY_VOL_DEC:
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
				break;
			case OpandoraKeyIndex.KEY_SEEK_UP:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_SEEK_DOWN:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_SEEK_STEP_UP:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_SEEK_STEP_DOWN:
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_POWER:// Power键
				PerformSWCKey(OpandoraKeyIndex.KEY_POWER,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			case OpandoraKeyIndex.KEY_CALL_ON:// 长按为挂电话
				PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
				break;
			case OpandoraKeyIndex.KEY_MODE:// 长按切源为进设置
				PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
				break;
			case Besturn16B50Decoder.SHORT_PRESS_RPT:// 长按RPT进导航
				PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
				break;
			case E400_UP:
				PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF,0);
				break;
			case E400_DOWN:
				PerformSWCKey(OpandoraKeyIndex.KEY_CALL_ON,0);
				break;
			default:
				break;
		}
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
	                         int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
	                         String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
		byte[] musicArr=new byte[36];
		musicArr[0]= (byte) 0x9A;
		musicArr[1]=0x22;
		musicArr[2]=0x04;
		musicArr[3]=0x01;
		musicArr[4]= (byte) (MediaInfo.mCurrentIndex&0xff);
		musicArr[5]=(byte) (MediaInfo.mCurrentIndex>>8);
		musicArr[6]= (byte) (MediaInfo.MediaInfo_TotalNum&0xff);
		musicArr[7]= (byte) (MediaInfo.MediaInfo_TotalNum>>8);
		sendCmdToCan(musicArr,musicArr.length);
		musicArr[3]=0x02;
		if (MediaInfo.MediaInfo_mTitle.length()>0){
			try {
				int len = MediaInfo.MediaInfo_mTitle.getBytes("UTF_16LE").length;
				byte[] TitleArray = new byte[len];
				if (TitleArray != null) {
					TitleArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF_16LE");
					if (TitleArray.length > 19) {
						System.arraycopy(TitleArray, 0, musicArr, 4, 19);
					} else {
						System.arraycopy(TitleArray, 0, musicArr, 4, TitleArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
		}else {
			for (int j = 4; j < musicArr.length; j++) {
				musicArr[j] = 0x00;
			}
		}

		sendCmdToCan(musicArr,musicArr.length);

		musicArr[3]=0x03;
		if (MediaInfo.MediaInfo_mArts.length()>0){
			try {
				int len = MediaInfo.MediaInfo_mArts.getBytes("UTF_16LE").length;
				byte[] TitleArray = new byte[len];
				if (TitleArray != null) {
					TitleArray = MediaInfo.MediaInfo_mArts.getBytes("UTF_16LE");
					if (TitleArray.length > 19) {
						System.arraycopy(TitleArray, 0, musicArr, 4, 19);
					} else {
						System.arraycopy(TitleArray, 0, musicArr, 4, TitleArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
		}else {
			for (int j = 4; j < musicArr.length; j++) {
				musicArr[j] = 0x00;
			}
		}

		sendCmdToCan(musicArr,musicArr.length);

		musicArr[3]=0x04;
		if (MediaInfo.MediaInfo_mAlbum.length()>0){
			try {
				int len = MediaInfo.MediaInfo_mAlbum.getBytes("UTF_16LE").length;
				byte[] TitleArray = new byte[len];
				if (TitleArray != null) {
					TitleArray = MediaInfo.MediaInfo_mAlbum.getBytes("UTF_16LE");
					if (TitleArray.length > 19) {
						System.arraycopy(TitleArray, 0, musicArr, 4, 19);
					} else {
						System.arraycopy(TitleArray, 0, musicArr, 4, TitleArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
		}else {
			for (int j = 4; j < musicArr.length; j++) {
				musicArr[j] = 0x00;
			}
		}

		sendCmdToCan(musicArr,musicArr.length);

	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte[] radioArr=new byte[36];
		radioArr[0]= (byte) 0x9A;
		radioArr[1]=0x22;
		if (RadioInfoData.RadioInfo_band<3){
			radioArr[2]=0x01;
		}else {
			radioArr[2]=0x02;
		}
		radioArr[3]=0x01;
		radioArr[4]= (byte) RadioInfoData.RadioInfo_FreqNum;
		radioArr[5]= (byte) ((byte) RadioInfoData.RadioInfo_Freq&0xff);
		radioArr[6]= (byte) ((byte) RadioInfoData.RadioInfo_Freq>>8);
		sendCmdToCan(radioArr,radioArr.length);
		return false;
	}

	private int volStateBefore = -1;
	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType()!=AutoCanBusType.eCBT_RAISE_DF_19EV3){
			return;
		}

		byte[] data = new byte[3];
		if(isMute){
			volStateBefore = 1;
			data[0] = (byte) 0x99;
			data[1] = 0x01;
			data[2] = 0x01;
			sendCmdToCan(data, data.length);
		}
		else if(!isMute && (volStateBefore == 1)){
			volStateBefore = 0;
			data[0] = (byte) 0x99;
			data[1] = 0x01;
			data[2] = 0x00;
			sendCmdToCan(data, data.length);
		}
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[8];
		cmdByte[0]=(byte) 0xC7;
		cmdByte[1]=0x06;
		cmdByte[2]=0x00;
		cmdByte[3]=0x00;
		cmdByte[4]=0x00;
		cmdByte[5]=0x00;
		cmdByte[6]=0x00;
		cmdByte[7]=0x00;
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) (0x01 << 7);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_wind_mode:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01 << 6;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01 << 5;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01 << 4;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[4] = 0x01;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[4] = 0x00;
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01 << 1;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_ac_max:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = 0x01;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = 0x00;
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01 << 2;
//                 cmdByte[7]=0x01 << 2;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01 << 1;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				}
				break;
			case R.id.air_set_wind_up_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[4] = 0x01 << 4;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[4] = 0x00;
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[4] = 0x01 << 3;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[4] = 0x00;
				}
				break;
			case R.id.air_set_wind_pall_down:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[4] = 0x01 << 2;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[4] = 0x00;
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[4] = 0x01 << 1;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[4] = 0x00;
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[5] = 0x01 << 1;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[5] = 0x00;
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[5] = 0x01;
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[5] = 0x00;
				}
				break;
			case R.id.air_set_ptc:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[7]=(byte)0x80;
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[7]=0x00;
				}
				break;
			case R.id.air_set_rear_switch:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[7] = 0x01 << 6;
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[7]=0x00;
				}
				break;
		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}

		return super.callBackOnTouch(v, event);
	}

	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		//发送车型
		if(Calendar.getInstance().get(Calendar.SECOND)%3 == 0){
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Isuzu_Mux){
				//18款牧游侠/20款牧游侠中低配
				sendStringCmd("EE02A000");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_18k580){
				//包含19瑞迈
				sendStringCmd("EE02A001");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Isuzu_QL){
				//18款庆铃
				sendStringCmd("EE02A002");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Isuzu_QL_TAGA){
				//21款庆铃-达咖
				sendStringCmd("EE02A003");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_24MUX){
				//24款 MU-X牧游侠
				sendStringCmd("EE02A004");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_S560_L){
				//20-21款风光S560低配
				sendStringCmd("EE02A101");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_580){
				//21 580
				sendStringCmd("EE02A102");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_21_500){
				//21 500
				sendStringCmd("EE02A103");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_E3){
				sendStringCmd("EE02A104");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_20_580Pro){
				sendStringCmd("EE02A105");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_22_S560){
				sendStringCmd("EE02A106");
			}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_18_S560_ChangeModel){
				sendStringCmd("EE02A107");
			}
		}
		//EV3 E400 才发送时间
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19EV3
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_18E400) {
			sendTimeInfo();
		}
	}

	Time time = null;
	private void sendTimeInfo() {
		time = new Time();
		time.setToNow();
		byte[] srcCmd = new byte[8];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x00;
		}
		srcCmd[0] = (byte) 0xB2;
		srcCmd[1] = (byte) 0x06;
		srcCmd[2] = (byte) (time.second*4);
		srcCmd[3] = (byte) (time.minute*4);
		srcCmd[4] = (byte) (time.hour*8);
		srcCmd[5] = (byte) (time.monthDay*8);
		srcCmd[6] = (byte) ((time.month+1)*16);
		srcCmd[7] = (byte) ((time.year - 2000)*4);
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd = null;
		time = null;
	}

	/**==================================*/

	private void ReadVersionInfo(byte[] pData, int size) {
		byte[] data = new byte[size];
		for (int i = 0; i < size - 2; i++) {
			data[i] = pData[i + 2];
		}
		String isoString = "";
		try {
			isoString = new String(data, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void start360() {
		byte[] cmdChange = new byte[3];
		cmdChange[0] = (byte) 0x87;
		cmdChange[1] = 0x01;
		cmdChange[2] = 0x01;
		sendCmdToCan(cmdChange, cmdChange.length);
		handle360Video(true);
	}

	private void read360State(byte[] pData, int size) {
		if (pData[2] == 0x00) {
			byte[] cmdChange = new byte[3];
			cmdChange[0] = (byte) 0x87;
			cmdChange[1] = 0x01;
			cmdChange[2] = 0x00;
			sendCmdToCan(cmdChange, cmdChange.length);
			handle360Video(false);
		}
	}

	private void ReadRearRadar(byte[] pData, int size) {

		mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight =getRadarLevel(pData[4]);
		mRadarVedioView.mRearRight =getRadarLevel(pData[5]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	private int getRadarLevel(int data){

		int level=8;
		switch (data) {
			case 0:
			case 1:
				level = 7;
				break;
			case 2:
			case 3:
				level = 6;
				break;
			case 4:
				level = 5;
				break;
			case 5:
				level = 4;
				break;
			case 6:
				level = 3;
				break;
			case 7:
				level = 2;
				break;
			case 8:
			case 9:
				level = 1;
				break;
			case 10:
				level = 0;
				break;
			default:
				break;
		}
		return level;
	}

	int old_door_data;
	private void readDoorInfo(byte[] pData, int size){
		mDoorView.mFront=Util.getData(pData[2],2);
		mDoorView.mRear=Util.getData(pData[2],3);
		mDoorView.mRearLeft=Util.getData(pData[2],4);
		mDoorView.mRearRight=Util.getData(pData[2],5);
		mDoorView.mFrontLeft=Util.getData(pData[2],6);
		mDoorView.mFrontRight=Util.getData(pData[2],7);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0 ) {
			mDoorView.HideMsg();
		} else {
			if(old_door_data!=Util.getData(pData[2], 2,7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data=Util.getData(pData[2], 2,7);
	}

	private void readAirInfo(byte[] pData, int size){

		air_obj.airPower(Util.getData(pData[2], 7));
		air_obj.AC(Util.getData(pData[2],6));
		if(Util.getData(pData[2], 5) == 0) {
			air_obj.cycleMode(2);
		}else if(Util.getData(pData[2], 5) == 1) {
			air_obj.cycleMode(1);
		}
		air_obj.setPTC(Util.getData(pData[2], 4));
		air_obj.autoMode(Util.getData(pData[2], 3));
		air_obj.rear(Util.getData(pData[2], 2));
		air_obj.rearDisFog(Util.getData(pData[2], 1));
		air_obj.frontDisFog(Util.getData(pData[2], 0));

		air_obj.windMode(dealWindMode(pData[3]&0xFF));
		air_obj.windLevelMax(8);
		if( (pData[3] & 0xff) != 0xff) {
			air_obj.windLevel(pData[4]&0xFF);
			air_obj.SmallAuto(0);
		}else {
			air_obj.SmallAuto(1);		//0x0F 风速Auto
		}

		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_19EV3
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Isuzu_Mux
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Isuzu_QL_TAGA
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_580
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_21_500){
			if((pData[5]&0xFF) < 0x7C){
				air_obj.setLeftTemp( "LO");
			} else if((pData[5]&0xFF) > 0x9C){
				air_obj.setLeftTemp( "HI");
			}else{
				air_obj.setLeftTemp( ((Util.get1byteToShort(pData[5])-124) * 0.5f + 16) + "℃");
			}
			air_obj.setRightTemp("ONE");
		}else{
			if(pData[5] <= 0x11){
				air_obj.setLeftTemp( "LO");
			}
			else if(pData[5] >= 0x20){
				air_obj.setLeftTemp( "HI");
			} else if((pData[5]>0x11) && (pData[5]<0x20)) {
				air_obj.setLeftTemp( Util.get1byteToShort(pData[5]) + "℃");
			}
			air_obj.setRightTemp("ONE");
		}

		//旧协议盒 数据长度只有6个。防止越界。需加长度判断
		if(size>6) {
			if(Util.getData(pData[6],3) == 1) {
				air_obj.ACMax(2);
			}else {
				air_obj.ACMax(0);
			}
		}
		if ( CanApp.air_show && air_obj.getWind_level()>0) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[1]);
	}

	private int dealWindMode(int data)
	{
		switch(data)
		{
			case 0x01:
				return MyContants.WM_PARALLEL;
			case 0x02:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x3:
				return MyContants.WM_DOWN;
			case 0x05:
				return MyContants.WM_UP;
			case 0x04:
				return MyContants.WM_UP_DOWN;
		}
		return 0;
	}


	/**
	 * ======================================================
	 */

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;

	class ChangAnRadarOnClick implements RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.camera_change:
					break;
				case R.id.crtl_360_front: {
					byte[] cmdChange = new byte[3];
					cmdChange[0] = (byte) 0x87;
					cmdChange[1] = 0x01;
					cmdChange[2] = 0x05;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange = null;
				}
				break;
				case R.id.crtl_360_rear: {
					byte[] cmdChange = new byte[3];
					cmdChange[0] = (byte) 0x87;
					cmdChange[1] = 0x01;
					cmdChange[2] = 0x06;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange = null;
				}
				break;
				case R.id.crtl_360_left: {
					byte[] cmdChange = new byte[3];
					cmdChange[0] = (byte) 0x87;
					cmdChange[1] = 0x01;
					cmdChange[2] = 0x07;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange = null;
				}
				break;
				case R.id.crtl_360_right: {
					byte[] cmdChange = new byte[3];
					cmdChange[0] = (byte) 0x87;
					cmdChange[1] = 0x01;
					cmdChange[2] = 0x08;
					sendCmdToCan(cmdChange, cmdChange.length);
					cmdChange = null;
				}
				break;
				case R.id.crtl_360_left_right:
					break;
				case R.id.crtl_360_vision_set:
					break;
				case R.id.camera_close:
					byte[] cmdChange = new byte[3];
					cmdChange[0] = (byte) 0x87;
					cmdChange[1] = 0x01;
					cmdChange[2] = 0x00;
					sendCmdToCan(cmdChange, cmdChange.length);
					handle360Video(false);
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				default:
					break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final int DIALOG_SHOW = 1;
	private static final int DISMISS_ICON = 2;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case DIALOG_SHOW:
				dialog(msg.arg1);
				break;
			case DISMISS_ICON:
				layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;

				imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				camera_close = null;
				break;
		}
	}

	private void dialog(int textId) {
		AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());

		builder.setPositiveButton(R.string.hw_gm_sure, new OnClickListener() {

			@Override
			public void onClick(DialogInterface dialog, int which) {
				// TODO Auto-generated method stub


				dialog.dismiss();

			}
		});
		builder.setTitle(textId);
		builder.show();
	}

	@Override
	public void sendStringCmd(String str) {
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
	}

	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();

	ISettingItem item_energy_recycle = new SettingItem();
	ISettingItem item_headup_system = new SettingItem();
	ISettingItem item_vsp = new SettingItem();
	ISettingItem item_charging_power_rank = new SettingItem();
	ISettingItem item_charging_power_lock = new SettingItem();
	//
	ISettingItem item_high_beam_delay = new SettingItem();
	ISettingItem item_atmosphere_lamp = new SettingItem();
	ISettingItem item_greeting_lamp = new SettingItem();
	//
	ISettingItem item_speed_for_video = new SettingItem();

	ISettingItem item_eps = new SettingItem();
	ISettingItem item_esc = new SettingItem();
	ISettingItem item_RampAssist = new SettingItem();
	ISettingItem item_sunshade = new SettingItem();
	ISettingItem item_panorama_window = new SettingItem();
	ISettingItem item_control_sunroof = new SettingItem();
	ISettingItem item_ventilation_mode = new SettingItem();
	ISettingItem item_air_clean = new SettingItem();
	ISettingItem item_comfort_mode = new SettingItem();
	ISettingItem item_tunnel_mode = new SettingItem();
	ISettingItem item_Lane_Departure_Warning=new SettingItem();
	ISettingItem item_Forward_Collision_Warning=new SettingItem();
	ISettingItem item_Emergency_lane_keeping=new SettingItem();
	ISettingItem item_Rear_Cross_Traffic_Alert=new SettingItem();
	ISettingItem item_Blind_spot_monitor=new SettingItem();
	ISettingItem item_Automatic_High_Bean=new SettingItem();
	ISettingItem item_Forward_Collision_Warning_sensitivity=new SettingItem();
	ISettingItem item_Lane_departure_prevention=new SettingItem();
	ISettingItem item_Attention_Assist=new SettingItem();
	ISettingItem item_Reverse_emergency_brake=new SettingItem();
	ISettingItem item_Auto_unlock_type=new SettingItem();
	ISettingItem item_Auto_lock_enable_door=new SettingItem();
	ISettingItem item_Auto_lock_speed=new SettingItem();
	ISettingItem item_Auto_lock_type=new SettingItem();
	ISettingItem item_Communication_mode=new SettingItem();
	ISettingItem item_Walk_away_lock=new SettingItem();
	ISettingItem item_Answerback_chime=new SettingItem();
	ISettingItem item_Welcome_light=new SettingItem();
	ISettingItem item_Walk_away_lock_chime=new SettingItem();
	ISettingItem item_Auto_light_sensitivity=new SettingItem();
	ISettingItem item_Headlight_battery_saver=new SettingItem();
	ISettingItem item_Comming_Home_light=new SettingItem();
	ISettingItem item_Interior_light_linked_RKE=new SettingItem();
	ISettingItem item_Ambient_light_setting=new SettingItem();
	ISettingItem item_Automatic_wiper=new SettingItem();
	ISettingItem item_Rear_wiper_reverse_interlock=new SettingItem();
	ISettingItem item_Remote_Start_Idle_Time=new SettingItem();
	ISettingItem item_Power_liftgate=new SettingItem();
	ISettingItem item_Enable_condition=new SettingItem();

	private int overSpeedPauseVideo = 0;

	private void initSetting() {
		item_energy_recycle.setItemTitle(getStr(R.string.energy_recycle));
		String[][] str1 = {
				{ "0", "1", "2","3" },
				{ "97020100", "97020101", "97020102", "97020103" } };

		String[][] str1_E3 = {
				{ "1", "2","3" },
				{ "97020101", "97020102", "97020103" } };
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_E3 ){
			item_energy_recycle.setItemDialogStr(str1_E3);
		}else {
			item_energy_recycle.setItemDialogStr(str1);
		}

		item_headup_system.setItemTitle(getStr(R.string.headup_system));
		String[][] str2 = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "97020200", "97020201" } };
		item_headup_system.setItemDialogStr(str2);

		item_vsp.setItemTitle("VSP");
		String[][] str3 = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "97020300", "97020301" } };
		item_vsp.setItemDialogStr(str3);

		item_charging_power_rank.setItemTitle(getStr(R.string.charging_power_rank));
		String[][] str4 = {
				{ "0", "1", "2","3" },
				{ "97020400", "97020401", "97020402", "97020403" } };
		item_charging_power_rank.setItemDialogStr(str4);

		item_charging_power_lock.setItemTitle(getStr(R.string.charging_power_lock));
		String[][] str5 = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "97020500", "97020501" } };
		item_charging_power_lock.setItemDialogStr(str5);
		//
		item_high_beam_delay.setItemTitle(getStr(R.string.delay_light));
		String[][] str6 = {
				{ "0S", "30S", "60S","90S" },
				{ "97020700", "97020701", "97020702", "97020703" } };
		item_high_beam_delay.setItemDialogStr(str6);
		//
		item_atmosphere_lamp.setItemTitle(getStr(R.string.atmosphere_lamp));
		String[][] str7 = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open),getStr(R.string.turn_off_by_little_bulb) },
				{ "97020800", "97020801", "97020802" } };
		item_atmosphere_lamp.setItemDialogStr(str7);
		//
		item_greeting_lamp.setItemTitle(getStr(R.string.greeting_light));
		String[][] str8 = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "97020900", "97020901" } };
		item_greeting_lamp.setItemDialogStr(str8);
		//
		item_speed_for_video.setItemTitle(getStr(R.string.pause_video_as_speed_over_7kmh));
		String[][]  str9 = {
				{ getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
				{ "", "" } };
		item_speed_for_video.setItemDialogStr(str9);

		item_eps.setItemTitle(getStr(R.string.str_eps_boosting_mode));
		String[][] str0A = {
				{ getStr(R.string.Standard), getStr(R.string.comfort),getStr(R.string.sports) },
				{ "97020A01", "97020A02", "97020A03"} };
		item_eps.setItemDialogStr(str0A);

		item_esc.setItemTitle(getStr(R.string.GolfstartStopHiwold31));
		String[][] str0B = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "97020B00", "97020B01" } };
		item_esc.setItemDialogStr(str0B);

		item_RampAssist.setItemTitle(getStr(R.string.hw_gm_ramp_sys));
		String[][] str0C = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "97020C00", "97020C01" } };
		item_RampAssist.setItemDialogStr(str0C);

		item_sunshade.setItemTitle(getStr(R.string.sunshade));
		String[][] str0D = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "97020D00", "97020D01" } };
		item_sunshade.setItemDialogStr(str0D);

		item_panorama_window.setItemTitle(getStr(R.string.panorama) + " " +getStr(R.string.skylight));
		String[][] str0E = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "97020E00", "97020E01" } };
		item_panorama_window.setItemDialogStr(str0E);

		item_control_sunroof.setItemTitle(getStr(R.string.str_remote_key_skylight));
		String[][] str0F = {
				{ getStr(R.string.str_asynchronous), getStr(R.string.str_synchronous_on),
						getStr(R.string.str_synchronization_off), getStr(R.string.str_synchronous_switch)},
				{ "97020F00", "97020F01", "97020F02", "97020F03" } };
		item_control_sunroof.setItemDialogStr(str0F);

		item_ventilation_mode.setItemTitle(getStr(R.string.str_ventilation_mode));
		String[][] str10 = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "97021000", "97021001" } };
		item_ventilation_mode.setItemDialogStr(str10);

		item_air_clean.setItemTitle(getStr(R.string.str_air_clean));
		String[][] str11 = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "97021100", "97021101" } };
		item_air_clean.setItemDialogStr(str11);

		item_comfort_mode.setItemTitle(getStr(R.string.ComfortMode));
		String[][] str13 = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "97021300", "97021301" } };
		item_comfort_mode.setItemDialogStr(str13);

		item_tunnel_mode.setItemTitle(getStr(R.string.ComfortMode));
		String[][] str14 = {
				{ getStr(R.string.Close), getStr(R.string.Open)},
				{ "97021400", "97021401" } };
		item_tunnel_mode.setItemDialogStr(str14);

		item_Lane_Departure_Warning.setItemTitle(getStr(R.string.ldw));
		String[][] str0x20={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97022000", "97022001"}
		};
		item_Lane_Departure_Warning.setItemDialogStr(str0x20);

		item_Forward_Collision_Warning.setItemTitle(getStr(R.string.str_nissan_forward_collision));
		String[][] str0x21={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97022100", "97022101"}
		};
		item_Forward_Collision_Warning.setItemDialogStr(str0x21);

		item_Emergency_lane_keeping.setItemTitle(getStr(R.string.str_emergency_lane_keeping));
		String[][] str0x22={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97022200", "97022201"}
		};
		item_Emergency_lane_keeping.setItemDialogStr(str0x22);

		item_Rear_Cross_Traffic_Alert.setItemTitle(getStr(R.string.rear_cross_traffic_alert));
		String[][] str0x23={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97022300", "97022301"}
		};
		item_Rear_Cross_Traffic_Alert.setItemDialogStr(str0x23);

		item_Blind_spot_monitor.setItemTitle(getStr(R.string.blind_spot_monitor));
		String[][] str0x24={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97022400", "97022401"}
		};
		item_Blind_spot_monitor.setItemDialogStr(str0x24);

		item_Automatic_High_Bean.setItemTitle(getStr(R.string.str_automatic_high_beam));
		String[][] str0x25={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97022500", "97022501"}
		};
		item_Automatic_High_Bean.setItemDialogStr(str0x25);

		item_Forward_Collision_Warning_sensitivity.setItemTitle(getStr(R.string.str_forward_collision_warning_sensitivity));
		String[][] str0x26={
				{getStr(R.string.raise_hd_near),getStr(R.string.Normal),getStr(R.string.raise_hd_far)},
				{"97022601", "97022602", "97022603"}
		};
		item_Forward_Collision_Warning_sensitivity.setItemDialogStr(str0x26);

		item_Lane_departure_prevention.setItemTitle(getStr(R.string.str_nissan_lane_departure_prevention));
		String[][] str0x27={
				{getStr(R.string.OFF),getStr(R.string.warning_only),getStr(R.string.str_assist_and_warning)},
				{"97022700","97022701","97022702"}
		};
		item_Lane_departure_prevention.setItemDialogStr(str0x27);

		item_Attention_Assist.setItemTitle(getStr(R.string.attention_assistant_system));
		String[][] str0x28={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97022800", "97022801"}
		};
		item_Attention_Assist.setItemDialogStr(str0x28);

		item_Reverse_emergency_brake.setItemTitle(getStr(R.string.str_reverse_emergency_brake));
		String[][] str0x29={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97022900", "97022901"}
		};
		item_Reverse_emergency_brake.setItemDialogStr(str0x29);

		item_Auto_unlock_type.setItemTitle(getStr(R.string.str_auto_unlock_type));
		String[][] str0x2A={
				{getStr(R.string.disabled),"IGN","Shift-P"},
				{"97022A00","97022A01","97022A02"}
		};
		item_Auto_unlock_type.setItemDialogStr(str0x2A);

		item_Auto_lock_enable_door.setItemTitle(getStr(R.string.str_auto_lock_enable_by_door));
		String[][] str0x2B={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97022B00", "97022B01"}
		};
		item_Auto_lock_enable_door.setItemDialogStr(str0x2B);

		item_Auto_lock_speed.setItemTitle(getStr(R.string.str_auto_lock_speed));
		String[][] str0x2C={
				{"20km/h(13 mph)","12km/h(8 mph)"},
				{"97022C01", "97022C02"}
		};
		item_Auto_lock_speed.setItemDialogStr(str0x2C);

		item_Auto_lock_type.setItemTitle(getStr(R.string.str_auto_lock_type));
		String[][] str0x2D={
				{getStr(R.string.disabled),"IGN","Shift-P"},
				{"97022D00","97022D01","97022D02"}
		};
		item_Auto_lock_type.setItemDialogStr(str0x2D);

		item_Communication_mode.setItemTitle(getStr(R.string.str_communication_mode));
		String[][] str0x2E={
				{"Radio OFF","Radio ON"},
				{"97022E00","97022E01"}
		};
		item_Communication_mode.setItemDialogStr(str0x2E);

		item_Walk_away_lock.setItemTitle(getStr(R.string.walk_away_lock));
		String[][] str0x2F={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97022F00", "97022F01"}
		};
		item_Walk_away_lock.setItemDialogStr(str0x2F);

		item_Answerback_chime.setItemTitle(getStr(R.string.str_answerback_chime));
		String[][] str0x30={
				{getStr(R.string.disabled),"Min","Mid","Max"},
				{"97023000","97023001","97023002","97023003"}
		};
		item_Answerback_chime.setItemDialogStr(str0x30);

		item_Welcome_light.setItemTitle(getStr(R.string.bnr_jp_welcome_light));
		String[][] str0x31={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97023100", "97023101"}
		};
		item_Welcome_light.setItemDialogStr(str0x31);

		item_Walk_away_lock_chime.setItemTitle(getStr(R.string.str_walk_away_lock_chime));
		String[][] str0x32={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97023200", "97023201"}
		};
		item_Walk_away_lock_chime.setItemDialogStr(str0x32);

		item_Auto_light_sensitivity.setItemTitle(getStr(R.string.item_auto_beam_sensitivity));
		String[][] str0x33={
				{"0","1","2","3"},
				{"97023300","97023301","97023302","97023303"}
		};
		item_Auto_light_sensitivity.setItemDialogStr(str0x33);

		item_Headlight_battery_saver.setItemTitle(getStr(R.string.str_headlight_battery_saver));
		String[][] str0x34={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97023400", "97023401"}
		};
		item_Headlight_battery_saver.setItemDialogStr(str0x34);

		item_Comming_Home_light.setItemTitle(getStr(R.string.str_coming_home_light));
		String[][] str0x35={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97023500", "97023501"}
		};
		item_Comming_Home_light.setItemDialogStr(str0x35);

		item_Interior_light_linked_RKE.setItemTitle(getStr(R.string.str_interior_light_linked_rke));
		String[][] str0x36={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97023600", "97023601"}
		};
		item_Interior_light_linked_RKE.setItemDialogStr(str0x36);

		item_Ambient_light_setting.setItemTitle(getStr(R.string.dj_ford_enlight));
		String[][] str0x37={
				{getStr(R.string.OFF),getStr(R.string.raise_peugeot_dark),getStr(R.string.carmidconfig),getStr(R.string.bright)},
				{"97023700", "97023701","97023702","97023703"}
		};
		item_Ambient_light_setting.setItemDialogStr(str0x37);

		item_Automatic_wiper.setItemTitle(getStr(R.string.Peugeot_AutomaticWiper));
		String[][] str0x38={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97023800", "97023801"}
		};
		item_Automatic_wiper.setItemDialogStr(str0x38);

		item_Rear_wiper_reverse_interlock.setItemTitle(getStr(R.string.str_rear_wiper_reverse_interlock));
		String[][] str0x39={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97023900", "97023901"}
		};
		item_Rear_wiper_reverse_interlock.setItemDialogStr(str0x39);

		item_Remote_Start_Idle_Time.setItemTitle(getStr(R.string.str_remote_start_idle_time));
		String[][] str0x3A={
				{getStr(R.string.disabled),"Min","Mid","Max"},
				{"97023A00","97023A01","97023A02","97023A03"}
		};
		item_Remote_Start_Idle_Time.setItemDialogStr(str0x3A);

		item_Power_liftgate.setItemTitle(getStr(R.string.str_power_liftgate));
		String[][] str0x3B={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"97023B00", "97023B01"}
		};
		item_Power_liftgate.setItemDialogStr(str0x3B);

		item_Enable_condition.setItemTitle(getStr(R.string.str_enable_condition));
		String[][] str0x3C={
				{"Parking","Parking and Neutral"},
				{"97023C01","97023C02"}
		};
		item_Enable_condition.setItemDialogStr(str0x3C);

		settingList.clear();

		settingList = addToSettingItem(settingList, item_energy_recycle);
		settingList = addToSettingItem(settingList, item_headup_system);
		settingList = addToSettingItem(settingList, item_vsp);
		settingList = addToSettingItem(settingList, item_charging_power_rank);
		settingList = addToSettingItem(settingList, item_charging_power_lock);
		//
		settingList = addToSettingItem(settingList, item_high_beam_delay);
		settingList = addToSettingItem(settingList, item_atmosphere_lamp);
		settingList = addToSettingItem(settingList, item_greeting_lamp);
		settingList = addToSettingItem(settingList, item_speed_for_video);

		settingList = addToSettingItem(settingList, item_Lane_Departure_Warning);
		settingList = addToSettingItem(settingList, item_Forward_Collision_Warning);
		settingList = addToSettingItem(settingList, item_Emergency_lane_keeping);
		settingList = addToSettingItem(settingList, item_Rear_Cross_Traffic_Alert);
		settingList = addToSettingItem(settingList, item_Blind_spot_monitor);
		settingList = addToSettingItem(settingList, item_Automatic_High_Bean);
		settingList = addToSettingItem(settingList, item_Forward_Collision_Warning_sensitivity);
		settingList = addToSettingItem(settingList, item_Lane_departure_prevention);
		settingList = addToSettingItem(settingList, item_Reverse_emergency_brake);
		settingList = addToSettingItem(settingList, item_Auto_unlock_type);
		settingList = addToSettingItem(settingList, item_Auto_lock_enable_door);
		settingList = addToSettingItem(settingList, item_Auto_lock_type);
		settingList = addToSettingItem(settingList, item_Communication_mode);
		settingList = addToSettingItem(settingList, item_Walk_away_lock);
		settingList = addToSettingItem(settingList, item_Answerback_chime);
		settingList = addToSettingItem(settingList, item_Welcome_light);
		settingList = addToSettingItem(settingList, item_Walk_away_lock_chime);
		settingList = addToSettingItem(settingList, item_Auto_light_sensitivity);
		settingList = addToSettingItem(settingList, item_Headlight_battery_saver);
		settingList = addToSettingItem(settingList, item_Comming_Home_light);
		settingList = addToSettingItem(settingList, item_Interior_light_linked_RKE);
		settingList = addToSettingItem(settingList, item_Ambient_light_setting);
		settingList = addToSettingItem(settingList, item_Automatic_wiper);
		settingList = addToSettingItem(settingList, item_Rear_wiper_reverse_interlock);
		settingList = addToSettingItem(settingList, item_Remote_Start_Idle_Time);
		settingList = addToSettingItem(settingList, item_Power_liftgate);
		settingList = addToSettingItem(settingList, item_Enable_condition);

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_E3){
			settingList = addToSettingItem(settingList, item_eps);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_20_580Pro){
			settingList = addToSettingItem(settingList, item_eps);
			settingList = addToSettingItem(settingList, item_esc);
			settingList = addToSettingItem(settingList, item_RampAssist);
			settingList = addToSettingItem(settingList, item_sunshade);
			settingList = addToSettingItem(settingList, item_panorama_window);
			settingList = addToSettingItem(settingList, item_control_sunroof);
			settingList = addToSettingItem(settingList, item_ventilation_mode);
			settingList = addToSettingItem(settingList, item_air_clean);
			settingList = addToSettingItem(settingList, item_comfort_mode);
			settingList = addToSettingItem(settingList, item_tunnel_mode);
		}

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.pause_video_as_speed_over_7kmh))){
			item_speed_for_video.setItemIndex(which);
			overSpeedPauseVideo = which;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData,0);
		}
	}

	private void readSettingInfo(byte[] pData, int size){
		if(pData[2] == 0x01) {
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_DF_19_E3 ){
				item_energy_recycle.setItemIndex(pData[3] - 1);
			}else {
				item_energy_recycle.setItemIndex(pData[3]);
			}
		}else if(pData[2] == 0x02) {
			item_headup_system.setItemIndex(pData[3]);
		}else if(pData[2] == 0x03) {
			item_vsp.setItemIndex(pData[3]);
		}else if(pData[2] == 0x04) {
			item_charging_power_rank.setItemIndex(pData[3]);
		}else if(pData[2] == 0x05) {
			item_charging_power_lock.setItemIndex(pData[3]);
		}else if(pData[2] == 0x07) {
			item_high_beam_delay.setItemIndex(pData[3]);
		}else if(pData[2] == 0x08) {
			item_atmosphere_lamp.setItemIndex(pData[3]);
		}else if(pData[2] == 0x09) {
			item_greeting_lamp.setItemIndex(pData[3]);
		}else if(pData[2] == 0x0A) {
			item_eps.setItemIndex(pData[3]);
		}else if(pData[2] == 0x0B) {
			item_esc.setItemIndex(pData[3]);
		}else if(pData[2] == 0x0C) {
			item_RampAssist.setItemIndex(pData[3]);
		}else if(pData[2] == 0x0D) {
			item_sunshade.setItemIndex(pData[3]);
		}else if(pData[2] == 0x0E) {
			item_panorama_window.setItemIndex(pData[3]);
		}else if(pData[2] == 0x0F) {
			item_control_sunroof.setItemIndex(pData[3]);
		}else if(pData[2] == 0x10) {
			item_ventilation_mode.setItemIndex(pData[3]);
		}else if(pData[2] == 0x11) {
			item_air_clean.setItemIndex(pData[3]);
		}else if(pData[2] == 0x13) {
			item_comfort_mode.setItemIndex(pData[3]);
		}else if(pData[2] == 0x14) {
			item_tunnel_mode.setItemIndex(pData[3]);
		}else if(pData[2] == 0x20) {
			item_Lane_Departure_Warning.setItemIndex(pData[3]);
		}else if(pData[2] == 0x21) {
			item_Forward_Collision_Warning.setItemIndex(pData[3]);
		}else if(pData[2] == 0x22) {
			item_Emergency_lane_keeping.setItemIndex(pData[3]);
		}else if(pData[2] == 0x23) {
			item_Rear_Cross_Traffic_Alert.setItemIndex(pData[3]);
		}else if(pData[2] == 0x24) {
			item_Blind_spot_monitor.setItemIndex(pData[3]);
		}else if(pData[2] == 0x25) {
			item_Automatic_High_Bean.setItemIndex(pData[3]);
		}else if(pData[2] == 0x26) {
			item_Forward_Collision_Warning_sensitivity.setItemIndex(pData[3]-1);
		}else if(pData[2] == 0x27) {
			item_Lane_departure_prevention.setItemIndex(pData[3]);
		}else if(pData[2] == 0x28) {
			item_Attention_Assist.setItemIndex(pData[3]);
		}else if(pData[2] == 0x29) {
			item_Reverse_emergency_brake.setItemIndex(pData[3]);
		}else if(pData[2] == 0x2B) {
			item_Auto_lock_enable_door.setItemIndex(pData[3]);
		}else if(pData[2] == 0x2A) {
			item_Auto_unlock_type.setItemIndex(pData[3]);
		}else if(pData[2] == 0x2C) {
			item_Auto_lock_speed.setItemIndex(pData[3]);
		}else if(pData[2] == 0x2D) {
			item_Auto_lock_type.setItemIndex(pData[3]);
		}else if(pData[2] == 0x2E) {
			item_Communication_mode.setItemIndex(pData[3]);
		}else if(pData[2] == 0x2F) {
			item_Walk_away_lock.setItemIndex(pData[3]);
		}else if(pData[2] == 0x30) {
			item_Answerback_chime.setItemIndex(pData[3]);
		}else if(pData[2] == 0x31) {
			item_Welcome_light.setItemIndex(pData[3]);
		}else if(pData[2] == 0x32) {
			item_Walk_away_lock_chime.setItemIndex(pData[3]);
		}else if(pData[2] == 0x33) {
			item_Auto_light_sensitivity.setItemIndex(pData[3]);
		}else if(pData[2] == 0x34) {
			item_Headlight_battery_saver.setItemIndex(pData[3]);
		}else if(pData[2] == 0x35) {
			item_Comming_Home_light.setItemIndex(pData[3]);
		}else if(pData[2] == 0x36) {
			item_Interior_light_linked_RKE.setItemIndex(pData[3]);
		}else if(pData[2] == 0x37) {
			item_Ambient_light_setting.setItemIndex(pData[3]);
		}else if(pData[2] == 0x38) {
			item_Automatic_wiper.setItemIndex(pData[3]);
		}else if(pData[2] == 0x39) {
			item_Rear_wiper_reverse_interlock.setItemIndex(pData[3]);
		}else if(pData[2] == 0x3A) {
			item_Remote_Start_Idle_Time.setItemIndex(pData[3]);
		}else if(pData[2] == 0x3B) {
			item_Power_liftgate.setItemIndex(pData[3]);
		}else if(pData[2] == 0x3C) {
			item_Enable_condition.setItemIndex(pData[3]-1);
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}


	//
	//info
	ArrayList<ICarInfoItem> myCarInfoList =null;
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}

	ICarInfoItem item1_ctl_temp = new CarInfoItem();
	ICarInfoItem item1_temp = new CarInfoItem();

	ICarInfoItem item2_single_low_volt = new CarInfoItem();
	ICarInfoItem item2_single_high_volt = new CarInfoItem();
	ICarInfoItem item2_single_low_volt_num = new CarInfoItem();
	ICarInfoItem item2_single_high_volt_num = new CarInfoItem();
	ICarInfoItem item2_battery_low_temp = new CarInfoItem();
	ICarInfoItem item2_battery_high_temp = new CarInfoItem();
	ICarInfoItem item2_battery_low_temps = new CarInfoItem();
	ICarInfoItem item2_battery_high_temps = new CarInfoItem();
	ICarInfoItem item2_available_battery = new CarInfoItem();

	ICarInfoItem item3_battery_state = new CarInfoItem();
	ICarInfoItem item3_bms_state = new CarInfoItem();

	ICarInfoItem item_car_mode = new CarInfoItem();

	private void readCarInfo(byte[] pData, int size){

		if(myCarInfoList==null)
		{
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}

		if(pData[2] == 0x01){//电机信息
			item1_ctl_temp.setTitle(getStr(R.string.controller_temp));
			item1_ctl_temp.setValue(((pData[3]&0xFF)-40) + "℃");
			if(!myCarInfoList.contains(item1_ctl_temp)){
				myCarInfoList.add(item1_ctl_temp);
			}

			item1_temp.setTitle(getStr(R.string.driver_temp));
			item1_temp.setValue(((pData[4]&0xFF)-40) + "℃");
			if(!myCarInfoList.contains(item1_temp)){
				myCarInfoList.add(item1_temp);
			}
		}

		if(pData[2] == 0x02){//电池信息
			item2_single_low_volt.setTitle(getStr(R.string.item2_single_low_volt));
			item2_single_low_volt.setValue( Util.get2byteToInt(pData[3], pData[4])/1000.000f + "V" );
			if(!myCarInfoList.contains(item2_single_low_volt)){
				myCarInfoList.add(item2_single_low_volt);
			}
			item2_single_high_volt.setTitle(getStr(R.string.item2_single_high_volt));
			item2_single_high_volt.setValue( Util.get2byteToInt(pData[5], pData[6])/1000.000f + "V" );
			if(!myCarInfoList.contains(item2_single_high_volt)){
				myCarInfoList.add(item2_single_high_volt);
			}
			item2_single_low_volt_num.setTitle(getStr(R.string.item2_single_low_volt_num));
			item2_single_low_volt_num.setValue( ""+(pData[7]&0xFF) );
			if(!myCarInfoList.contains(item2_single_low_volt_num)){
				myCarInfoList.add(item2_single_low_volt_num);
			}
			item2_single_high_volt_num.setTitle(getStr(R.string.item2_single_high_volt_num));
			item2_single_high_volt_num.setValue( ""+(pData[8]&0xFF) );
			if(!myCarInfoList.contains(item2_single_high_volt_num)){
				myCarInfoList.add(item2_single_high_volt_num);
			}

			item2_battery_low_temp.setTitle(getStr(R.string.item2_battery_low_temp));
			item2_battery_low_temp.setValue(((pData[9]&0xFF)-50) + "℃");
			if(!myCarInfoList.contains(item2_battery_low_temp)){
				myCarInfoList.add(item2_battery_low_temp);
			}
			item2_battery_high_temp.setTitle(getStr(R.string.item2_battery_high_temp));
			item2_battery_high_temp.setValue(((pData[10]&0xFF)-50) + "℃");
			if(!myCarInfoList.contains(item2_battery_high_temp)){
				myCarInfoList.add(item2_battery_high_temp);
			}
			item2_battery_low_temps.setTitle(getStr(R.string.item2_battery_low_temps));
			item2_battery_low_temps.setValue((pData[11]&0xFF) + "℃");
			if(!myCarInfoList.contains(item2_battery_low_temps)){
				myCarInfoList.add(item2_battery_low_temps);
			}
			item2_battery_high_temps.setTitle(getStr(R.string.item2_battery_high_temps));
			item2_battery_high_temps.setValue((pData[12]&0xFF) + "℃");
			if(!myCarInfoList.contains(item2_battery_high_temps)){
				myCarInfoList.add(item2_battery_high_temps);
			}
			item2_available_battery.setTitle(getStr(R.string.item2_available_battery));
			item2_available_battery.setValue((pData[13]&0xFF)+ "%");
			if(!myCarInfoList.contains(item2_available_battery)){
				myCarInfoList.add(item2_available_battery);
			}
		}

		if(pData[2] == 0x03){//车身信息
			item3_battery_state.setTitle(getStr(R.string.item3_battery_state));
			if(pData[3] == 0x01) {
				item3_battery_state.setValue(getStr(R.string.discharging));
			} else if(pData[3] == 0x02) {
				item3_battery_state.setValue(getStr(R.string.fast_charging));
			} else if(pData[3] == 0x03) {
				item3_battery_state.setValue(getStr(R.string.slow_charging));
			}
			if(!myCarInfoList.contains(item3_battery_state)){
				myCarInfoList.add(item3_battery_state);
			}

			item3_bms_state.setTitle(getStr(R.string.item3_bms_state));
			if(pData[4] == 0x01) {
				item3_bms_state.setValue(getStr(R.string.charging_park));
			} else if(pData[4] == 0x02) {
				item3_bms_state.setValue(getStr(R.string.charging_drive));
			} else if(pData[4] == 0x03) {
				item3_bms_state.setValue(getStr(R.string.uncharge));
			} else if(pData[4] == 0x04) {
				item3_bms_state.setValue(getStr(R.string.finished_charge));
			}
			if(!myCarInfoList.contains(item3_bms_state)){
				myCarInfoList.add(item3_bms_state);
			}

		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void readCarModeInfo(byte[] pData, int size){

		if(myCarInfoList==null) {
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}
		item_car_mode.setTitle(getStr(R.string.GolfDriveMode));
		if( (pData[3] & 0xff) == 0x01 ){
			item_car_mode.setValue(getStr(R.string.NormalMode));
		}else if( (pData[3] & 0xff) == 0x02 ){
			item_car_mode.setValue(getStr(R.string.EcoMode));
		}else {
			item_car_mode.setValue(getStr(R.string.SportMode));
		}

		if(!myCarInfoList.contains(item_car_mode)){
			myCarInfoList.add(item_car_mode);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	//
	//angle
	private void readAngleInfo(byte[] pData, int size){
		int eps = 0;
		int direction = 0;
		eps = Util.get2byteToInt(pData[2], pData[3]);
		if (eps <= 0x1568 ) {//负数 -右
			direction = -1;
			eps = (0x1568 - eps);
			eps = eps / 101;
		} else {
			direction = 1;
			eps = (eps - 0x1568) / 101;
		}
		if(eps > 54) {
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	private void readAngleInfo_1E8A(byte[] pData, int size){
		int eps = 0;
		int direction = 0;
		eps = Util.get2byteToInt(pData[2], pData[3]);
		if (eps <= 0x1E8A ) {//负数 -右
			direction = -1;
			eps = (0x1E8A - eps);
			eps = eps / 101;
		} else {
			direction = 1;
			eps = (eps - 0x1E8A) / 101;
		}
		if(eps > 54) {
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	//
	//原车故障信息
	ArrayList<ICarInfoItem> myCarFaultList = null;
	//电机故障
	ICarInfoItem itemMotorFaultInfo = new CarInfoItem("*"+getStr(R.string.df_motor_fault_info)+":","");
	ICarInfoItem itemMotorFault1 = new CarInfoItem(getStr(R.string.df_motor_fault1),"No_Failure");
	ICarInfoItem itemMotorFault2 = new CarInfoItem(getStr(R.string.df_motor_fault2),getStr(R.string.df_no_fault));
	ICarInfoItem itemMotorFault3 = new CarInfoItem(getStr(R.string.df_motor_fault3),getStr(R.string.df_no_fault));
	ICarInfoItem itemMotorFault4 = new CarInfoItem(getStr(R.string.df_motor_fault4),getStr(R.string.df_no_fault));
	ICarInfoItem itemMotorFault5 = new CarInfoItem(getStr(R.string.df_motor_fault5),getStr(R.string.df_no_fault));
	ICarInfoItem itemMotorFault6 = new CarInfoItem(getStr(R.string.df_motor_fault6),getStr(R.string.df_no_fault));
	ICarInfoItem itemMotorFault7 = new CarInfoItem(getStr(R.string.df_motor_fault7),getStr(R.string.df_no_fault));
	//电池故障
	ICarInfoItem itemBatteryFaultInfo = new CarInfoItem("*"+getStr(R.string.df_battery_fault_info)+":","");
	ICarInfoItem itemBatteryFault1 = new CarInfoItem(getStr(R.string.df_battery_fault01),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault2 = new CarInfoItem(getStr(R.string.df_battery_fault02),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault3 = new CarInfoItem(getStr(R.string.df_battery_fault03),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault4 = new CarInfoItem(getStr(R.string.df_battery_fault04),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault5 = new CarInfoItem(getStr(R.string.df_battery_fault05),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault6 = new CarInfoItem(getStr(R.string.df_battery_fault06),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault7 = new CarInfoItem(getStr(R.string.df_battery_fault07),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault8 = new CarInfoItem(getStr(R.string.df_battery_fault08),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault9 = new CarInfoItem(getStr(R.string.df_battery_fault09),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault10 = new CarInfoItem(getStr(R.string.df_battery_fault10),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault11 = new CarInfoItem(getStr(R.string.df_battery_fault11),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault12 = new CarInfoItem(getStr(R.string.df_battery_fault12),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault13 = new CarInfoItem(getStr(R.string.df_battery_fault13),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault14 = new CarInfoItem(getStr(R.string.df_battery_fault14),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault15 = new CarInfoItem(getStr(R.string.df_battery_fault15),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault16 = new CarInfoItem(getStr(R.string.df_battery_fault16),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault17 = new CarInfoItem(getStr(R.string.df_battery_fault17),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault18 = new CarInfoItem(getStr(R.string.df_battery_fault18),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault19 = new CarInfoItem(getStr(R.string.df_battery_fault19),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault20 = new CarInfoItem(getStr(R.string.df_battery_fault20),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault21 = new CarInfoItem(getStr(R.string.df_battery_fault21),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault22 = new CarInfoItem(getStr(R.string.df_battery_fault22),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault23 = new CarInfoItem(getStr(R.string.df_battery_fault23),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault24 = new CarInfoItem(getStr(R.string.df_battery_fault24),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault25 = new CarInfoItem(getStr(R.string.df_battery_fault25),getStr(R.string.df_no_fault));
	ICarInfoItem itemBatteryFault26 = new CarInfoItem(getStr(R.string.df_battery_fault26),getStr(R.string.hw_cq_comfort_nomal));
	//车身故障
	ICarInfoItem itemVehicleFaultInfo = new CarInfoItem("*"+getStr(R.string.df_vehicle_fault_info)+":","");
	ICarInfoItem itemVehicleFault1 = new CarInfoItem(getStr(R.string.df_vehicle_fault1),getStr(R.string.df_no_fault));

	@Override
	public ArrayList<ICarInfoItem> getCarFaultList() {
		// TODO Auto-generated method stub
		return myCarFaultList;
	}

	private void readWarningInfo(byte[] pData, int size){
		if(myCarFaultList==null)
		{
			myCarFaultList=new ArrayList<ICarInfoItem>();
			myCarFaultList.add(itemMotorFaultInfo);
			myCarFaultList.add(itemMotorFault1);
			myCarFaultList.add(itemMotorFault2);
			myCarFaultList.add(itemMotorFault3);
			myCarFaultList.add(itemMotorFault4);
			myCarFaultList.add(itemMotorFault5);
			myCarFaultList.add(itemMotorFault6);
			myCarFaultList.add(itemMotorFault7);
			myCarFaultList.add(itemBatteryFaultInfo);
			myCarFaultList.add(itemBatteryFault1);
			myCarFaultList.add(itemBatteryFault2);
			myCarFaultList.add(itemBatteryFault3);
			myCarFaultList.add(itemBatteryFault4);
			myCarFaultList.add(itemBatteryFault5);
			myCarFaultList.add(itemBatteryFault6);
			myCarFaultList.add(itemBatteryFault7);
			myCarFaultList.add(itemBatteryFault8);
			myCarFaultList.add(itemBatteryFault9);
			myCarFaultList.add(itemBatteryFault10);
			myCarFaultList.add(itemBatteryFault11);
			myCarFaultList.add(itemBatteryFault12);
			myCarFaultList.add(itemBatteryFault13);
			myCarFaultList.add(itemBatteryFault14);
			myCarFaultList.add(itemBatteryFault15);
			myCarFaultList.add(itemBatteryFault16);
			myCarFaultList.add(itemBatteryFault17);
			myCarFaultList.add(itemBatteryFault18);
			myCarFaultList.add(itemBatteryFault19);
			myCarFaultList.add(itemBatteryFault20);
			myCarFaultList.add(itemBatteryFault21);
			myCarFaultList.add(itemBatteryFault22);
			myCarFaultList.add(itemBatteryFault23);
			myCarFaultList.add(itemBatteryFault24);
			myCarFaultList.add(itemBatteryFault25);
			myCarFaultList.add(itemBatteryFault26);
			myCarFaultList.add(itemVehicleFaultInfo);
			myCarFaultList.add(itemVehicleFault1);
		}

		if(size == 0){
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
			NotifyUI(mCanbusData, 0);
			return;
		}

		if(pData[2] == 0x01){
			itemMotorFault1.setValue(Util.getData(pData[3], 4)==0?"No_Failure":"Failure");
			itemMotorFault2.setValue(getFaultValue(Util.getData(pData[3], 2, 3)));
			itemMotorFault3.setValue(getFaultValue(Util.getData(pData[3], 0, 1)));
			itemMotorFault4.setValue(getFaultValue(Util.getData(pData[4], 4, 5)));
			itemMotorFault5.setValue(getFaultValue(Util.getData(pData[4], 6, 7)));
			itemMotorFault6.setValue(getFaultValue(Util.getData(pData[5], 2, 3)));
			itemMotorFault7.setValue(getFaultValue(Util.getData(pData[5], 4, 5)));
		}

		if(pData[2] == 0x02){
			itemBatteryFault1.setValue(getFaultValue(Util.getData(pData[3], 6, 7)));
			itemBatteryFault2.setValue(getFaultValue(Util.getData(pData[3], 4, 5)));
			itemBatteryFault3.setValue(getFaultValue(Util.getData(pData[3], 2, 3)));
			itemBatteryFault4.setValue(getFaultValue(Util.getData(pData[3], 0, 1)));
			itemBatteryFault5.setValue(getFaultValue(Util.getData(pData[4], 6, 7)));
			itemBatteryFault6.setValue(getFaultValue(Util.getData(pData[4], 4, 5)));
			itemBatteryFault7.setValue(getFaultValue(Util.getData(pData[4], 2, 3)));
			itemBatteryFault8.setValue(getFaultValue(Util.getData(pData[4], 0, 1)));
			itemBatteryFault9.setValue(getFaultValue(Util.getData(pData[5], 6, 7)));
			itemBatteryFault10.setValue(getFaultValue(Util.getData(pData[5], 4, 5)));
			itemBatteryFault11.setValue(getFaultValue(Util.getData(pData[5], 2, 3)));
			itemBatteryFault12.setValue(getFaultValue(Util.getData(pData[5], 0, 1)));
			itemBatteryFault13.setValue(getFaultValue(Util.getData(pData[6], 6, 7)));
			itemBatteryFault14.setValue(getFaultValue(Util.getData(pData[6], 4, 5)));
			itemBatteryFault15.setValue(getFaultValue(Util.getData(pData[6], 2, 3)));
			itemBatteryFault16.setValue(getFaultValue(Util.getData(pData[6], 0, 1)));
			itemBatteryFault17.setValue(getFaultValue(Util.getData(pData[7], 6, 7)));
			itemBatteryFault18.setValue(getFaultValue(Util.getData(pData[7], 4, 5)));
			itemBatteryFault19.setValue(getFaultValue(Util.getData(pData[7], 2, 3)));
			itemBatteryFault20.setValue(getFaultValue(Util.getData(pData[7], 0, 1)));
			itemBatteryFault21.setValue(getFaultValue(Util.getData(pData[8], 6, 7)));
			itemBatteryFault22.setValue(getFaultValue(Util.getData(pData[8], 4, 5)));
			itemBatteryFault23.setValue(getFaultValue(Util.getData(pData[8], 2, 3)));
			itemBatteryFault24.setValue(getFaultValue(Util.getData(pData[8], 0, 1)));
			itemBatteryFault25.setValue(getFaultValue(Util.getData(pData[9], 6, 7)));
			itemBatteryFault26.setValue(Util.getData(pData[9], 5)==0?getStr(R.string.hw_cq_comfort_nomal):getStr(R.string.short_out));
		}

		if(pData[2] == 0x03){
			itemVehicleFault1.setValue(getFaultValue(Util.getData(pData[3], 5, 6)));
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
		NotifyUI(mCanbusData, 0);
	}

	private String getFaultValue(int data){
		String result = "--";
		switch(data){
			case 0:
				result = getStr(R.string.df_no_fault);
				break;
			case 1:
				result = getStr(R.string.df_1_fault);
				break;
			case 2:
				result = getStr(R.string.df_2_fault);
				break;
			case 3:
				result = getStr(R.string.df_3_fault);
				break;
		}
		return result;
	}

	//车速大于7时暂停视频
	private void handleSpeed(byte[] pData){
		if(pData[2] == 0x03){//车速信息
			if(((Util.get2byteToInt(pData[4],pData[3])/100) > 7) && overSpeedPauseVideo==1){
				if(Util.isForeground(mServiceContext,"VideoPlayerUiActivity")){
					PerformSWCKey(OpandoraKeyIndex.KEY_PAUSE);
				}
			}
		}
	}
}
