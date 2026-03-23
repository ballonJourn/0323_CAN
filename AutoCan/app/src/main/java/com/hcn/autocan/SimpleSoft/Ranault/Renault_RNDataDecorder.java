package com.hcn.autocan.SimpleSoft.Ranault;

import static android.carsource.McuConstant.K_BT;
import static android.carsource.McuConstant.K_HANGDOWN;
import static android.carsource.McuConstant.K_MUTE;
import static android.carsource.McuConstant.K_NEXT;
import static android.carsource.McuConstant.K_PLAY_PAUSE;
import static android.carsource.McuConstant.K_POWER;
import static android.carsource.McuConstant.K_PREV;
import static android.carsource.McuConstant.K_SOURCE;
import static android.carsource.McuConstant.K_VOLUME_DEC;
import static android.carsource.McuConstant.K_VOLUME_INC;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.SimpleSoft.RenaultDacia.CanbusData_Dacia;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.activity.CanActivity;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

public class Renault_RNDataDecorder extends CanDataBaseDecorder {
	private String TAG = "Renault";
	CanbusData_Dacia mCanbusData = null;
	private RadarOnClick mRadarOnClick = null;
	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;

	int[][] Menu_air = {{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_info, R.string.main_carinfo},
	};

	int[][] Menu_Duster = {{R.drawable.can_setting, R.string.main_canset},
	};

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	int[] AIR_INVISIBLE_ID_AUTO = {R.id.air_set_air_off_on,
			R.id.air_set_ion, R.id.air_set_max_front, R.id.air_set_steer,
			R.id.air_set_left_heat, R.id.air_set_right_heat,
			R.id.air_set_ac_max, R.id.air_set_wind_auto,
			R.id.air_set_wind_up_down,R.id.air_set_wind_pall_down,
			R.id.air_set_left_heat,R.id.air_set_right_heat,
	};

	int[] AIR_VISIBLE_ID_AUTO = {R.id.air_set_wind_up,
			R.id.air_set_back_heat,R.id.air_set_dual,
			R.id.air_set_wind_mode,R.id.air_set_wind_palle,
			R.id.air_set_wind_down,R.id.air_set_wind_mode,
			R.id.air_set_nomal,R.id.air_set_fornt_heat,
			R.id.air_set_fast,R.id.air_set_soft,R.id.air_set_auto,
	};

	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_air_off_on,
			R.id.air_set_ion,
			R.id.air_set_max_front,
			R.id.air_set_steer,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_ac_max,
			R.id.air_set_wind_auto,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_auto,
			R.id.air_set_dual,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_nomal,
			R.id.air_set_fast,
			R.id.air_set_soft,
	};

	int[] AIR_VISIBLE_ID = {
			R.id.air_set_ac,
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_wind_mode,
	};

	public Renault_RNDataDecorder(Context mContext) {
		// // TODO Auto-generated constructor stub
		super(mContext);
		// //layout
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		mCanbusData = new CanbusData_Dacia();

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_RENAULT_DUSTER ){
			mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
			mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent  event) {
					switch(event.getAction())
					{
						case MotionEvent.ACTION_DOWN:
							layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
							layout_360_ctrl.setVisibility(View.VISIBLE);
							layout_360_ctrl=null;
							ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
							camera_close.setVisibility(View.VISIBLE);
							imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
							imgv.setVisibility(View.GONE);

							Button btn_temp;
							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
							btn_temp.setVisibility(View.VISIBLE);
							btn_temp.setText(R.string.str_baic_front);
							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
							btn_temp.setVisibility(View.VISIBLE);
							btn_temp.setText(R.string.str_baic_rear);
							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
							btn_temp.setVisibility(View.VISIBLE);
							btn_temp.setText(R.string.str_baic_left);
							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
							btn_temp.setVisibility(View.VISIBLE );
							btn_temp.setText(R.string.str_baic_right);
							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
							btn_temp.setVisibility(View.GONE);
							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
							btn_temp.setVisibility(View.GONE);
							btn_temp = null;
							myHandler.removeMessages(DISMISS_ICON);
							myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
							break;
						case MotionEvent.ACTION_MOVE:
							break;
						case MotionEvent.ACTION_UP:
							break;
						default:
							break;
					}
				}
			});
		}

		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
		initSetting();
		initAir();
	}

	private void initAir(){
		if (air_obj == null){
			air_obj = new AIR();
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}

		if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_RENAULT_MEGANE4_MANUAL ){
			air_obj.setVisibleID(AIR_VISIBLE_ID);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		}else {
			air_obj.setVisibleID(AIR_VISIBLE_ID_AUTO);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_AUTO);
		}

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

	private byte[] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub
		switch (pData[0]) {
			case 0x14:
				if (pData[2] != 0) {
					handleCanIlluminPWM((pData[2] & 0xFF) * 80 / 255);
				}
				break;
			case 0x20:
				if (pData[2]==0x03){//滚轮单独处理
					if (pData[3]>0){//此处不需处理步进
						PerformSWCKey(K_NEXT);
					}
					return true;
				}else if (pData[2]==0x04){
					if (pData[3]>0){
						PerformSWCKey(K_PREV);
					}
					return true;
				}
				if ( (pData[3] & 0xff) == 0x01) {
					handleSWCPress(pData[2] & 0xFF);
				}else {// 释放按键
					handleSWCRelease(mCurrentSWCKeyCode);
					prekeycode = 0x00;
				}
				break;
			case 0x21:
				if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
					return false;
				}
				ReadAirInfo(pData, size);
				airArr = pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, 0);
				break;
			case 0x22:
				ReadRearRadarInfo(pData, size);
				break;
			case 0x23:
				ReadFrontRadarInfo(pData, size);
				break;
			case 0x24:
				ReadDoorInfo(pData, size);
				break;
			case 0x27:
				ReadTempInfo(pData, size);
				break;
			case 0x29:
				ReadAngleInfo(pData, size);
				break;
			case 0x30:
				ReadVersionInfo(pData, size);
				break;
			case 0x33:
				readCarInfo(pData,size);
				break;
			case 0x40:
			case 0x60:
			case 0x61:
				ReadSettingInfo(pData, size);
				break;
			case (byte) 0x94:
				Read360Info(pData, size);
				break;
			default:
				break;
		}
		NotifyUI(mCanbusData, 0);

		return false;
	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
	}

	@Override
	public int[][] getMainMenuItemData() {

		if ( isMEGANE4() ) {
			return Menu_air;
		}
		return Menu_Duster;
	}

	private int prekeycode = 0x00;
	@Override
	public void handleSWCPress(int keycode) {
		if (keycode == prekeycode) {
			return;
		}
		prekeycode = keycode;

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
			case 0x01:// 音量长按500MS
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x06:// mute
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x07:
				mCurrentSWCKeyCode = K_SOURCE;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09:
			case 0x0A:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = K_BT;
				} else {
					mCurrentSWCKeyCode = K_HANGDOWN;
				}
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x16:
				mCurrentSWCKeyCode = K_PLAY_PAUSE;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
		super.handleSWCLongPress();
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
		if (keycode == OpandoraKeyIndex.KEY_POWER) {
			keycode = OpandoraKeyIndex.KEY_MUTE;
		}
		if (keycode != 0x00) {
			PerformSWCKey(keycode);
		}
		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	private void ReadAirInfo(byte[] pData, int size) {

		air_obj.airPower(Util.getData(pData[2], 7));
		air_obj.AC(Util.getData(pData[2], 6));
		air_obj.autoMode(Util.getData(pData[2], 3));
		air_obj.dual(Util.getData(pData[2], 2));
		air_obj.maxFront(Util.getData(pData[2], 1));

		if (Util.getData(pData[6], 1) == 1) {
			air_obj.cycleMode(3);
		} else if (Util.getData(pData[2], 5) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[2], 5) == 1) {
			air_obj.cycleMode(1);
		}
		air_obj.windLevelMax(8);
		air_obj.windMode(Util.getData(pData[3],5,7));
		air_obj.rearDisFog(Util.getData(pData[6], 6));
		air_obj.setEcon(Util.getData(pData[6], 4));
		int mDisplayReq = Util.getData(pData[3], 4);
		//air_obj.airDisplay(Util.getData(pData[3], 4));
		air_obj.windLevel(Util.getData(pData[3], 0, 3));

		if (Util.getData(pData[6],2,3) == 0x01){
			air_obj.setSoft(0);
			air_obj.setNomal(1);
			air_obj.setFast(0);
		}else if (Util.getData(pData[6],2,3) == 0x02){
			air_obj.setSoft(0);
			air_obj.setNomal(0);
			air_obj.setFast(1);
		}else {
			air_obj.setSoft(1);
			air_obj.setNomal(0);
			air_obj.setFast(0);
		}

		if (Util.getData(pData[6],0) == 0) {
			if ((pData[4] & 0xFF) == 0x00) {
				air_obj.setLeftTemp("LO");// LO
			} else if ((pData[4] & 0xFF)== 0xFF) {
				air_obj.setLeftTemp(" HI");// HI
			} else {
				air_obj.setLeftTemp((pData[4] & 0xFF)* 0.5f+getStr(R.string.Centigrade));
			}

			if ((pData[5] & 0xFF) == 0x00) {
				air_obj.setRightTemp("LO");
			} else if ((pData[5] & 0xFF) == 0xFF) {
				air_obj.setRightTemp("HI");
			} else {
				air_obj.setRightTemp((pData[5] & 0xFF)* 0.5f+getStr(R.string.Centigrade));
			}
		} else if (Util.getData(pData[6],0) == 1) {
			if ((pData[4] & 0xFF) == 0x00) {
				air_obj.setLeftTemp(getStr(R.string.refrigeration_level_4));// LO
			} else if ((pData[4] & 0xFF)== 0xFF) {
				air_obj.setLeftTemp(getStr(R.string.heating_level_4));
			} else if ((pData[4] & 0xFF)== 0x26) {
				air_obj.setLeftTemp(getStr(R.string.refrigeration_level_3));
			} else if ((pData[4] & 0xFF)== 0x28) {
				air_obj.setLeftTemp(getStr(R.string.refrigeration_level_2));
			} else if ((pData[4] & 0xFF)== 0x2A) {
				air_obj.setLeftTemp(getStr(R.string.refrigeration_level_1));
			} else if ((pData[4] & 0xFF)== 0x2C) {
				air_obj.setLeftTemp(getStr(R.string.heating_level_1));
			} else if ((pData[4] & 0xFF)== 0x2E) {
				air_obj.setLeftTemp(getStr(R.string.heating_level_2));
			} else if ((pData[4] & 0xFF)== 0x30) {
				air_obj.setLeftTemp(getStr(R.string.heating_level_3));
			} else {
				air_obj.setLeftTemp((pData[4] & 0xFF)* 0.5f+getStr(R.string.Centigrade));
			}

			if ((pData[5] & 0xFF) == 0x00) {
				air_obj.setRightTemp(getStr(R.string.refrigeration_level_4));// LO
			} else if ((pData[5] & 0xFF) == 0xFF) {
				air_obj.setRightTemp(getStr(R.string.heating_level_4));
			} else if ((pData[5] & 0xFF)== 0x26) {
				air_obj.setRightTemp(getStr(R.string.refrigeration_level_3));
			} else if ((pData[5] & 0xFF)== 0x28) {
				air_obj.setRightTemp(getStr(R.string.refrigeration_level_2));
			} else if ((pData[5] & 0xFF)== 0x2A) {
				air_obj.setRightTemp(getStr(R.string.refrigeration_level_1));
			} else if ((pData[5] & 0xFF)== 0x2C) {
				air_obj.setRightTemp(getStr(R.string.heating_level_1));
			} else if ((pData[5] & 0xFF)== 0x2E) {
				air_obj.setRightTemp(getStr(R.string.heating_level_2));
			} else if ((pData[5] & 0xFF)== 0x30) {
				air_obj.setRightTemp(getStr(R.string.heating_level_3));
			} else {
				air_obj.setRightTemp((pData[5] & 0xFF)* 0.5f+getStr(R.string.Centigrade));
			}
		}

		if (mDisplayReq == 1 &&( air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
				&& CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}

	}

	private int dealWindMode(int dataUp,int dataPall,int dataDown) {
		if(dataUp==0 && dataPall==0 && dataDown==0) {
			return 0;
		}else if(dataUp==1 && dataPall==0 && dataDown==0) {
			return MyContants.WM_UP;
		}else if(dataUp==1 && dataPall==1 && dataDown==0) {
			return MyContants.WM_UP_PARALLEL;
		}else if(dataUp==1 && dataPall==0 && dataDown==1) {
			return MyContants.WM_UP_DOWN;
		}else if(dataUp==0 && dataPall==1 && dataDown==0) {
			return MyContants.WM_PARALLEL;
		}else if(dataUp==0 && dataPall==1 && dataDown==1) {
			return MyContants.WM_PARALLEL_DOWN;
		}else if(dataUp==1 && dataPall==1 && dataDown==1) {
			return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return 0;
	}

	private void ReadAngleInfo(byte[] pData, int size) {
		int eps = 0;
		int direction;
		short tmpdata = (short) ((pData[2] & 0xFF) + ((pData[3] & 0xFF) << 8));
		if (tmpdata > 0) {
			direction = -1;
			eps = (int) tmpdata / 100;
		} else {
			direction = 1;
			eps= (65536 - eps)/100;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	private void ReadTempInfo(byte[] pData, int size) {

		if ((pData[2] &0xFF) == 0){
			mCanbusData.outdoortemp = "--";

		}else {
			float temp = (float) (Util.getData(pData[2], 0, 7) * 0.5);
			temp =temp - 39.5F;
			mCanbusData.outdoortemp = String.valueOf(temp)
					+ mServiceContext.getString(R.string.Centigrade);
		}

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}

	private void ReadRearRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mRearLeft = GetRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight = GetRadarLevel(pData[4]);
		mRadarVedioView.mRearRight = GetRadarLevel(pData[5]);

		if (mRadarVedioView.getShow()) {// //更新
			mRadarVedioView.RefreshUpdata();
		}
	}

	private void ReadFrontRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mFrontLeft = GetRadarLevel(pData[2]);
		mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[3]);
		mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[4]);
		mRadarVedioView.mFrontRight = GetRadarLevel(pData[5]);

		if (mRadarVedioView.getShow()) {// //更新
			mRadarVedioView.RefreshUpdata();
		}
	}

	private int GetRadarLevel(int data) {
		if (data == 0xf || data == 0x00) {
			data = 0x00;
		} else if (data == 0x01) {
			data = 0x07;
		} else if (data == 0x02) {
			data = 0x06;
		} else if (data == 0x03) {
			data = 0x04;
		} else if (data == 0x04) {
			data = 0x02;
		}
		int temp = 0x08 - data;
		if (temp < 0) {
			return 0x08;
		}
		return temp;
	}

	private void ReadVersionInfo(byte[] pData, int size) {

		String isoString = "";
		try {
			isoString = new String(pData, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		isoString = isoString.substring(2, 17);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
	}


	@Override
	public void ModeChangCallBack(int curMode, String packageName) {
		super.ModeChangCallBack(curMode, packageName);
		switch (curMode) {
			case AppMode.TUNER:
				RadioInfo();
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				sendMediaInfo();
				break;
			case AppMode.AUX:
				sendStringCmd("C0080700");
				break;
			case AppMode.DVD:
				sendStringCmd("C0081000");
				break;
			case AppMode.BTA2DP:
				sendStringCmd("C0080B00");
				break;
			case CanDataBaseDecorder.POWER_OFF://OFF
				sendStringCmd("C0080000");
				break;
			default:
				sendStringCmd("C0080C00");
				break;
		}
	}

	@Override
	public boolean RadioInfo() {
		byte[] radioArr = new byte[10];
		radioArr[0] = (byte) 0xC0;
		radioArr[1] = 0x08;
		radioArr[2] = 0x01;
		radioArr[3] = 0x01;
		if (RadioInfoData.RadioInfo_band < 3) {
			radioArr[4] = (byte) (RadioInfoData.RadioInfo_band + 1);
			radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
			radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
		} else {
			radioArr[4] = (byte) (RadioInfoData.RadioInfo_band + 13);
			radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
			radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
		}

		int nfreqNum = 0;
		if (((RadioInfoData.RadioInfo_FreqNum) % 6) != 0) {
			nfreqNum = (byte) ((RadioInfoData.RadioInfo_FreqNum) % 6);
		} else {
			if (RadioInfoData.RadioInfo_FreqNum > 0) {
				nfreqNum = (byte) 6;
			} else {
				nfreqNum = (byte) 0;
			}

		}
		radioArr[7] = (byte) nfreqNum;
		sendCmdToCan(radioArr, radioArr.length);
		radioArr = null;
		return false;
	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Dacia();
		}
		return mCanbusData;
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

		byte[] pData = new byte[100];
		int len = 0;

		switch (wParam) {
			case canBusSomeDataRequest:
				pData[0] = (byte) lParamH;
				pData[1] = 0x01;
				pData[2] = (byte) lParamL;
				len = 3;
				break;
		}
		if (len == 0) {
			return false;
		}
		sendCmdToCan(pData, len);

		return false;
	}

	private void ReadDoorInfo(byte[] pData, int size) {
		if (Util.getData(pData[2],0) == 0){
			return;
		}

		boolean isDoorChang = false;
		if (mDoorView.mFront != Util.getData(pData[2], 2)
				|| mDoorView.mRear != Util.getData(pData[2], 3)
				|| mDoorView.mFrontLeft != Util.getData(pData[2], 6)
				|| mDoorView.mFrontRight != Util.getData(pData[2], 7)
				|| mDoorView.mRearLeft != Util.getData(pData[2], 4)
				|| mDoorView.mRearRight != Util.getData(pData[2], 5)) {
			isDoorChang = true;
		}
		mDoorView.mFront = Util.getData(pData[2], 2);
		mDoorView.mRear = Util.getData(pData[2], 3);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7);
		mDoorView.mRearLeft = Util.getData(pData[2], 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5);
		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0 && isDoorChang) {
			if (mDoorView.getShow()) {
				mDoorView.Refresh();
			}

		} else {
			mDoorView.RefreshWithoutTimeout();
		}
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
	                         int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
	                         String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		sendMediaInfo();
		return;

	}

	private void sendMediaInfo() {
		byte[] mediaArr = new byte[10];
		mediaArr[0] = (byte) 0xC0;
		mediaArr[1] = 0x08;
		mediaArr[2] = 0x08;
		mediaArr[3] = 0x13;
		mediaArr[5] = (byte) (MediaInfo.mCurrentIndex >> 8 & 0xff);
		mediaArr[4] = (byte) (MediaInfo.mCurrentIndex & 0xff);
		sendCmdToCan(mediaArr, mediaArr.length);
		mediaArr = null;

		byte[] titleArr = new byte[23];
		titleArr[0] = (byte) 0xCB;
		titleArr[1] = 0x21;
		titleArr[2] = 0x02;
		String tempString = null;
		if (MediaInfo.MediaInfo_mTitle != null && MediaInfo.MediaInfo_mTitle.length() > 0) {
			tempString = MediaInfo.MediaInfo_mTitle;
		}
		try {
			byte[] temArray;
			int len = tempString.getBytes("UnicodeBigUnmarked").length;
			if (len > 0 && len < 21) {
				temArray = new byte[len];
				try {
					temArray = tempString.getBytes("UnicodeBigUnmarked");
				} catch (UnsupportedEncodingException e) {
					// // TODO Auto-generated catch block
					e.printStackTrace();
				}
				System.arraycopy(temArray, 0, titleArr, 3, len);
			}else {
				temArray = new byte[len];
				try {
					temArray = tempString.getBytes("UnicodeBigUnmarked");
				} catch (UnsupportedEncodingException e) {
					// // TODO Auto-generated catch block
					e.printStackTrace();
				}
				System.arraycopy(temArray, 0, titleArr, 3, 20);
			}
		} catch (Exception e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		sendCmdToCan(titleArr, titleArr.length);

	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub

		sendStringCmd("810101");
		byte[] data = { (byte) 0x90, 0x02, 0x25, 0x01 };
		sendCmdToCan(data, 4);

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_RENAULT_MEGANE4_MANUAL){
			sendStringCmd("830101");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_RENAULT_MEGANE4_H){
			sendStringCmd("830102");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_RENAULT_MEGANE4_L){
			sendStringCmd("830100");
		}

	}

	@Override
	public void sendStringCmd(String str){
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub

	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if (canActivity == null) {
			return;
		}

		if(imageID == R.drawable.can_setting){
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}else if(imageID == R.drawable.can_info){
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
	}

	ISettingItem item_C601 = new SettingItem();
	String[][] str_C601 = {
			{getStr(R.string.English), getStr(R.string.French),getStr(R.string.Spanish),
					getStr(R.string.Russian),getStr(R.string.Turkish),getStr(R.string.Portuguese),
					getStr(R.string.Italian),getStr(R.string.German),getStr(R.string.hw_gm_private_lang_arb),
					getStr(R.string.bulgarian),getStr(R.string.Czech),getStr(R.string.finnish),
					getStr(R.string.greek),getStr(R.string.japanese),getStr(R.string.korean),
					getStr(R.string.Norwegian),getStr(R.string.romanian),getStr(R.string.slovak),
					getStr(R.string.Slovenscina),getStr(R.string.ykpaihcbka),getStr(R.string.str_lan_hebrew)},
			{"C603010000", "C603010100", "C603010200", "C603010300", "C603010400", "C603010500",
					"C603010600", "C603010700", "C603010800", "C603010900", "C603010A00", "C603010B00",
					"C603010C00","C603010D00","C603010E00","C603010F00","C603011000","C603011100",
					"C603011200","C603011300","C603011400",}
	};

	ISettingItem item_C610 = new SettingItem();
	private String[][] str_C610 = {
			{getStr(R.string.OFF), getStr(R.string.ON)},
			{"C603100000", "C603100100"}};

	ISettingItem item_C611 = new SettingItem();
	private String[][] str_C611 = {
			{getStr(R.string.OFF), getStr(R.string.ON)},
			{"C603110000", "C603110100"}};

	ISettingItem item_C612 = new SettingItem();
	private String[][] str_C612 = {
			{getStr(R.string.OFF), getStr(R.string.ON)},
			{"C603120000", "C603120100"}};

	ISettingItem item_C613 = new SettingItem();
	private String[][] str_C613 = {
			{getStr(R.string.OFF), getStr(R.string.ON)},
			{"C603130000", "C603130100"}};

	ISettingItem item_C614 = new SettingItem();
	private String[][] str_C614 = {
			{getStr(R.string.OFF), getStr(R.string.ON)},
			{"C603140000", "C603140100"}};

	ISettingItem item_C615 = new SettingItem();
	private String[][] str_C615 = {
			{getStr(R.string.OFF), getStr(R.string.ON)},
			{"C603150000", "C603150100"}};

	ISettingItem item_C616 = new SettingItem();
	private String[][] str_C616 = {
			{getStr(R.string.Low), getStr(R.string.Middle),getStr(R.string.High)},
			{"C603160000", "C603160100", "C603160200"}};

	ISettingItem item_C617 = new SettingItem();
	private String[][] str_C617 = {
			{getStr(R.string.JeepEarly), getStr(R.string.JeepNormal),getStr(R.string.JeepLate)},
			{"C603170000", "C603170100", "C603170200"}};

	ISettingItem item_C618 = new SettingItem();
	private String[][] str_C618 = {
			{getStr(R.string.OFF), getStr(R.string.ON)},
			{"C603180000", "C603180100"}};

	ISettingItem item_C619 = new SettingItem();
	private String[][] str_C619 = {
			{getStr(R.string.OFF), getStr(R.string.ON)},
			{"C603190000", "C603190100"}};

	ISettingItem item_C620 = new SettingItem();
	private String[][] str_C620 = {
			{getStr(R.string.Low), getStr(R.string.Middle),getStr(R.string.High)},
			{"C603200000", "C603200100", "C603200200"}};

	ISettingItem item_C650 = new SettingItem();
	private String[][] str_C650 = {
			{ "1x", "2x", "3x"},
			{"C603500000", "C603500100", "C603500200"}};

	ISettingItem item_C621 = new SettingItem();
	private String[][] str_C621 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603210000", "C603210100"}};

	ISettingItem item_C622 = new SettingItem();
	private String[][] str_C622 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603220000", "C603220100"}};

	ISettingItem item_C623 = new SettingItem();
	private String[][] str_C623 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603230000", "C603230100"}};

	ISettingItem item_C624 = new SettingItem();
	private String[][] str_C624 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603240000", "C603240100"}};

	ISettingItem item_C625 = new SettingItem();
	private String[][] str_C625 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603250000", "C603250100"}};

	ISettingItem item_C651 = new SettingItem();
	private String[][] str_C651 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603510000", "C603510100"}};

	ISettingItem item_C652 = new SettingItem();
	private String[][] str_C652 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603520000", "C603520100"}};

	ISettingItem item_C626 = new SettingItem();
	private String[][] str_C626 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603260000", "C603260100"}};

	ISettingItem item_C627 = new SettingItem();
	private String[][] str_C627 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603270000", "C603270100"}};

	ISettingItem item_C628 = new SettingItem();
	private String[][] str_C628 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603280000", "C603280100"}};

	ISettingItem item_C653 = new SettingItem();
	private String[][] str_C653 = {
			{ getStr(R.string.str_left),getStr(R.string.str_right)},
			{"C603530000", "C603530100"}};

	ISettingItem item_C654 = new SettingItem();
	private String[][] str_C654 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603540000", "C603540100"}};

	ISettingItem item_C655 = new SettingItem();
	private String[][] str_C655 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603550000", "C603550100"}};

	ISettingItem item_C629 = new SettingItem();
	private String[][] str_C629 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603290000", "C603290100"}};

	ISettingItem item_C62A = new SettingItem();
	private String[][] str_C62A = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C6032A0000", "C6032A0100"}};

	ISettingItem item_C62B = new SettingItem();
	private String[][] str_C62B = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C6032B0000", "C6032B0100"}};

	ISettingItem item_C62C = new SettingItem();
	private String[][] str_C62C = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C6032C0000", "C6032C0100"}};

	ISettingItem item_C630 = new SettingItem();
	private String[][] str_C630 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603300000", "C603300100"}};

	ISettingItem item_C631 = new SettingItem();
	private String[][] str_C631 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603310000", "C603310100"}};

	ISettingItem item_C632 = new SettingItem();
	private String[][] str_C632 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603320000", "C603320100"}};

	ISettingItem item_C633 = new SettingItem();
	private String[][] str_C633 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603330000", "C603330100"}};

	ISettingItem item_C640 = new SettingItem();
	private String[][] str_C640 = {
			{ getStr(R.string.hw_bk_tpms)},
			{"C603400100"}};

	ISettingItem item_C660 = new SettingItem();
	private String[][] str_C660 = {
			{ getStr(R.string.Eco),getStr(R.string.str_regular),getStr(R.string.Sport),"My Sense"},
			{"C603600000","C603600100","C603600200","C603600300"}};

	ISettingItem item_C661 = new SettingItem();
	private String[][] str_C661 = {
			{ getStr(R.string.Eco),getStr(R.string.str_regular),getStr(R.string.Sport)},
			{"C603610000","C603610100","C603610200"}};

	ISettingItem item_C662 = new SettingItem();
	private String[][] str_C662 = {
			{ getStr(R.string.Comfort),getStr(R.string.str_regular),getStr(R.string.Sport)},
			{"C603620000","C603620100","C603620200"}};

	ISettingItem item_C663 = new SettingItem();
	private String[][] str_C663 = {
			{ getStr(R.string.Eco),getStr(R.string.Comfort),getStr(R.string.str_regular),getStr(R.string.Sport)},
			{"C603630000","C603630100","C603630200","C603630300"}};

	ISettingItem item_C664 = new SettingItem();
	private String[][] str_C664 = {
			{ getStr(R.string.golf_white),getStr(R.string.golf_blue),getStr(R.string.green),getStr(R.string.red),
					getStr(R.string.purple),getStr(R.string.bnr_atmos_lamp_blue2),getStr(R.string.yellow),getStr(R.string.golf_orange)},
			{"C603640000","C603640100","C603640200","C603640300",
					"C603640400","C603640500","C603640600","C603640700"}};

	ISettingItem item_C665 = new SettingItem();

	ISettingItem item_C666 = new SettingItem();
	private String[][] str_C666 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603660000", "C603660100"}};

	ISettingItem item_C667 = new SettingItem();
	private String[][] str_C667 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603670000", "C603670100"}};

	ISettingItem item_C668 = new SettingItem();
	private String[][] str_C668 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603680000", "C603680100"}};

	ISettingItem item_C669 = new SettingItem();
	private String[][] str_C669 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603690000", "C603690100"}};

	ISettingItem item_C66A = new SettingItem();
	private String[][] str_C66A = {
			{ getStr(R.string.Sport),getStr(R.string.str_race)},
			{"C6036A0000", "C6036A0100", "C6036A0200"}};

	ISettingItem item_C670 = new SettingItem();
	private String[][] str_C670 = {
			{ getStr(R.string.blue),getStr(R.string.green),getStr(R.string.red),
			getStr(R.string.purple), getStr(R.string.yellow)},
			{"C603700100", "C603700200", "C603700300", "C603700400","C603700600"}};

	ISettingItem item_C671 = new SettingItem();
	private String[][] str_C671 = {
			{ "Style1", "Style2","Style3", "Style4" },
			{"C603710100", "C603710200", "C603710300", "C603710400"}};

	ISettingItem item_C672 = new SettingItem();

	ISettingItem item_C673 = new SettingItem();
	private String[][] str_C673 = {
			{ getStr(R.string.OFF),getStr(R.string.ON)},
			{"C603730000", "C603730100"}};

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	SharedPreferencesUtil mSharedPreferencesUtil = null;

	private void initSetting() {
		item_C601.setItemTitle(getStr(R.string.str_language_settings));
		item_C601.setItemDialogStr(str_C601);
		item_C610.setItemTitle(getStr(R.string.Active_braking));
		item_C610.setItemDialogStr(str_C610);
		item_C611.setItemTitle(getStr(R.string.str_following_distance_warning));
		item_C611.setItemDialogStr(str_C611);
		item_C612.setItemTitle(getStr(R.string.HDF1_TransportTagRegonizeSystem));
		item_C612.setItemDialogStr(str_C612);
		item_C613.setItemTitle(getStr(R.string.CherySpeedAlarm));
		item_C613.setItemDialogStr(str_C613);
		item_C614.setItemTitle(getStr(R.string.str_risk_area_display));
		item_C614.setItemDialogStr(str_C614);
		item_C615.setItemTitle(getStr(R.string.str_risk_area_sound));
		item_C615.setItemDialogStr(str_C615);
		item_C616.setItemTitle(getStr(R.string.hw_bk_road_keep_assist));
		item_C616.setItemDialogStr(str_C616);
		item_C617.setItemTitle(getStr(R.string.lane_keep_warning));
		item_C617.setItemDialogStr(str_C617);
		item_C618.setItemTitle(getStr(R.string.hw_bk_tired_check));
		item_C618.setItemDialogStr(str_C618);
		item_C619.setItemTitle(getStr(R.string.raise_kia_blind));
		item_C619.setItemDialogStr(str_C619);
		item_C620.setItemTitle(getStr(R.string.str_turn_indicator_sound));
		item_C620.setItemDialogStr(str_C620);
		item_C650.setItemTitle(getStr(R.string.str_turn_indicator_motorway));
		item_C650.setItemDialogStr(str_C650);
		item_C621.setItemTitle(getStr(R.string.GMAutoLock));
		item_C621.setItemDialogStr(str_C621);
		item_C622.setItemTitle(getStr(R.string.hands_free_key_function));
		item_C622.setItemDialogStr(str_C622);
		item_C623.setItemTitle(getStr(R.string.enter_unlock_exit_lock));
		item_C623.setItemDialogStr(str_C623);
		item_C624.setItemTitle(getStr(R.string.silent_mode));
		item_C624.setItemDialogStr(str_C624);
		item_C625.setItemTitle(getStr(R.string.rs_df_auto_relock));
		item_C625.setItemDialogStr(str_C625);
		item_C651.setItemTitle(getStr(R.string.only_driver_door_unlock));
		item_C651.setItemDialogStr(str_C651);
		item_C652.setItemTitle(getStr(R.string.AutoLock) + getStr(R.string.JeepSoundOnly));
		item_C652.setItemDialogStr(str_C652);
		item_C626.setItemTitle(getStr(R.string.hw_cq_rear_wiper));
		item_C626.setItemDialogStr(str_C626);
		item_C627.setItemTitle(getStr(R.string.automatic_front_wiper));
		item_C627.setItemDialogStr(str_C627);
		item_C628.setItemTitle(getStr(R.string.str_front_rear_wiper_drop));
		item_C628.setItemDialogStr(str_C628);
		item_C653.setItemTitle(getStr(R.string.str_afs_side_selection));
		item_C653.setItemDialogStr(str_C653);
		item_C654.setItemTitle(getStr(R.string.str_adaptive_high_beam));
		item_C654.setItemDialogStr(str_C654);
		item_C655.setItemTitle(getStr(R.string.raise_HomeLight));
		item_C655.setItemDialogStr(str_C655);
		item_C629.setItemTitle(getStr(R.string.ExternalWelcomeLamp));
		item_C629.setItemDialogStr(str_C629);
		item_C62A.setItemTitle(getStr(R.string.bnr_gz_rear_mirror));
		item_C62A.setItemDialogStr(str_C62A);
		item_C62B.setItemTitle(getStr(R.string.str_internal_welcome));
		item_C62B.setItemDialogStr(str_C62B);
		item_C62C.setItemTitle(getStr(R.string.AutomaticCockpitLights));
		item_C62C.setItemDialogStr(str_C62C);
		item_C630.setItemTitle(getStr(R.string.str_rear_parking_sensors));
		item_C630.setItemDialogStr(str_C630);
		item_C631.setItemTitle(getStr(R.string.str_front_parking_sensors));
		item_C631.setItemDialogStr(str_C631);
		item_C632.setItemTitle(getStr(R.string.CarReadarVol));
		item_C632.setItemDialogStr(str_C632);
		item_C633.setItemTitle(getStr(R.string.Lateral_parking_assistance));
		item_C633.setItemDialogStr(str_C633);
		item_C640.setItemTitle(getStr(R.string.TPMSSET));
		item_C640.setItemDialogStr(str_C640);
		item_C660.setItemTitle(getStr(R.string.str_multi_sense_style));
		item_C660.setItemDialogStr(str_C660);
		item_C661.setItemTitle(getStr(R.string.str_powertrain));
		item_C661.setItemDialogStr(str_C661);
		item_C662.setItemTitle(getStr(R.string.SteeringWheel));
		item_C662.setItemDialogStr(str_C662);
		item_C663.setItemTitle(getStr(R.string.str_ambiance_cluster));
		item_C663.setItemDialogStr(str_C663);
		item_C664.setItemTitle(getStr(R.string.AmbientLightColor));
		item_C664.setItemDialogStr(str_C664);
		item_C665.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
		item_C665.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_C665.setShowValue("0");
		item_C666.setItemTitle(getStr(R.string.str_central_ambient_lamp));
		item_C666.setItemDialogStr(str_C666);
		item_C667.setItemTitle(getStr(R.string.str_door_ambient_light));
		item_C667.setItemDialogStr(str_C667);
		item_C668.setItemTitle(getStr(R.string.str_window_ambient));
		item_C668.setItemDialogStr(str_C668);
		item_C669.setItemTitle(getStr(R.string.str_ambiance_climate));
		item_C669.setItemDialogStr(str_C669);
		item_C66A.setItemTitle(getStr(R.string.str_ambiance_sound));
		item_C66A.setItemDialogStr(str_C66A);
		item_C670.setItemTitle(getStr(R.string.SystemInstrumentDisplayColor));
		item_C670.setItemDialogStr(str_C670);
		item_C671.setItemTitle(getStr(R.string.panel_theme));
		item_C671.setItemDialogStr(str_C671);

		item_C672.setItemTitle(getStr(R.string.MGGS_Instrument_brightness));
		item_C672.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_C672.setShowValue("0");

		item_C673.setItemTitle(getStr(R.string.str_driving_indicator));
		item_C673.setItemDialogStr(str_C673);

		//item

		settingList.clear();
		if( CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_RENAULT_DUSTER){
			settingList = addToSettingItem(settingList, item_C601);
			settingList = addToSettingItem(settingList, item_C621);
			settingList = addToSettingItem(settingList, item_C622);
			settingList = addToSettingItem(settingList, item_C623);
			settingList = addToSettingItem(settingList, item_C652);
			settingList = addToSettingItem(settingList, item_C632);
		}else if( isMEGANE4() ){
			settingList = addToSettingItem(settingList, item_C601);
			settingList = addToSettingItem(settingList, item_C620);
			settingList = addToSettingItem(settingList, item_C621);
			settingList = addToSettingItem(settingList, item_C626);
			settingList = addToSettingItem(settingList, item_C629);
			settingList = addToSettingItem(settingList, item_C62C);
			settingList = addToSettingItem(settingList, item_C630);
			settingList = addToSettingItem(settingList, item_C632);
			settingList = addToSettingItem(settingList, item_C670);
			settingList = addToSettingItem(settingList, item_C671);
			settingList = addToSettingItem(settingList, item_C672);
			settingList = addToSettingItem(settingList, item_C673);
		}else {
			settingList = addToSettingItem(settingList, item_C601);
			settingList = addToSettingItem(settingList, item_C610);
			settingList = addToSettingItem(settingList, item_C611);
			settingList = addToSettingItem(settingList, item_C612);
			settingList = addToSettingItem(settingList, item_C613);
			settingList = addToSettingItem(settingList, item_C614);
			settingList = addToSettingItem(settingList, item_C615);
			settingList = addToSettingItem(settingList, item_C616);
			settingList = addToSettingItem(settingList, item_C617);
			settingList = addToSettingItem(settingList, item_C618);
			settingList = addToSettingItem(settingList, item_C619);
			settingList = addToSettingItem(settingList, item_C620);
			settingList = addToSettingItem(settingList, item_C650);
			settingList = addToSettingItem(settingList, item_C621);
			settingList = addToSettingItem(settingList, item_C622);
			settingList = addToSettingItem(settingList, item_C623);
			settingList = addToSettingItem(settingList, item_C624);
			settingList = addToSettingItem(settingList, item_C625);
			settingList = addToSettingItem(settingList, item_C651);
			settingList = addToSettingItem(settingList, item_C652);
			settingList = addToSettingItem(settingList, item_C626);
			settingList = addToSettingItem(settingList, item_C627);
			settingList = addToSettingItem(settingList, item_C628);
			settingList = addToSettingItem(settingList, item_C653);
			settingList = addToSettingItem(settingList, item_C654);
			settingList = addToSettingItem(settingList, item_C655);
			settingList = addToSettingItem(settingList, item_C629);
			settingList = addToSettingItem(settingList, item_C62A);
			settingList = addToSettingItem(settingList, item_C62B);
			settingList = addToSettingItem(settingList, item_C62C);
			settingList = addToSettingItem(settingList, item_C630);
			settingList = addToSettingItem(settingList, item_C631);
			settingList = addToSettingItem(settingList, item_C632);
			settingList = addToSettingItem(settingList, item_C633);
			settingList = addToSettingItem(settingList, item_C640);
			settingList = addToSettingItem(settingList, item_C660);
			settingList = addToSettingItem(settingList, item_C661);
			settingList = addToSettingItem(settingList, item_C662);
			settingList = addToSettingItem(settingList, item_C663);
			settingList = addToSettingItem(settingList, item_C664);
			settingList = addToSettingItem(settingList, item_C665);
			settingList = addToSettingItem(settingList, item_C666);
			settingList = addToSettingItem(settingList, item_C667);
			settingList = addToSettingItem(settingList, item_C668);
			settingList = addToSettingItem(settingList, item_C669);
			settingList = addToSettingItem(settingList, item_C66A);
		}

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);

		allMenu = addToMenu(allMenu, menuSetting);
	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		super.callBackSetClickRight(iSettingItem);

		byte[] cmdArr = new byte[4];
		cmdArr[0] = (byte) 0xC6;
		cmdArr[1] = 0x02;
		cmdArr[2] = 0x00;
		cmdArr[3] = 0x00;
		if (iSettingItem.getItemTitle().equals(
				getStr(R.string.hw_chAn_atmos_light))) {
			int showValue = Integer.parseInt(item_C665.getShowValue());
			if (showValue + 5 <= 100) {
				showValue +=5;
			}
			cmdArr[2] = (byte) 0x65;
			cmdArr[3] = (byte) (showValue);
			item_C665.setShowValue("" + (showValue));
		}else if(iSettingItem.getItemTitle().equals(
				getStr(R.string.MGGS_Instrument_brightness))){
			int showValue = Integer.parseInt(item_C672.getShowValue());
			if (showValue + 5 <= 100) {
				showValue +=5;
			}
			cmdArr[2] = (byte) 0x72;
			cmdArr[3] = (byte) (showValue);
			item_C672.setShowValue("" + (showValue));
		}
		sendCmdToCan(cmdArr,cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		super.callBackSetClickLeft(iSettingItem);
		byte[] cmdArr = new byte[4];
		cmdArr[0] = (byte) 0xC6;
		cmdArr[1] = 0x02;
		cmdArr[2] = 0x00;
		cmdArr[3] = 0x00;
		if (iSettingItem.getItemTitle().equals(
				getStr(R.string.hw_chAn_atmos_light))) {
			int showValue = Integer.parseInt(item_C665.getShowValue());
			if (showValue - 5 > 0) {
				showValue -=5;
			}
			cmdArr[2] = (byte) 0x65;
			cmdArr[3] = (byte) (showValue);
			item_C665.setShowValue("" + (showValue));
		}else if(iSettingItem.getItemTitle().equals(
				getStr(R.string.MGGS_Instrument_brightness))){
			int showValue = Integer.parseInt(item_C672.getShowValue());
			if (showValue - 5 > 0) {
				showValue -=5;
			}
			cmdArr[2] = (byte) 0x72;
			cmdArr[3] = (byte) (showValue);
			item_C672.setShowValue("" + (showValue));
		}

		sendCmdToCan(cmdArr,cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] cmdByte = new byte[4];
		cmdByte[0] = (byte) 0x82;
		cmdByte[1] = (byte) 0x02;
		switch (v.getId()) {
			case R.id.air_set_ac:
				cmdByte[2] = 0x11;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_cycle_btn:
				cmdByte[2] = 0x13;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_auto:
				cmdByte[2] = 0x14;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_max_front:
				cmdByte[2] = 0x15;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_dual:
				cmdByte[2] = 0x17;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_up:
				cmdByte[2] = 0x1b;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_palle:
				cmdByte[2] = 0x18;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_down:
				cmdByte[2] = 0x1A;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_mode:
				cmdByte[2] = 0x19;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_fan_add:
				cmdByte[2] = 0x1D;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_fan_dec:
				cmdByte[2] = 0x1C;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_t_add:
				cmdByte[2] = 0x1F;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_t_dec:
				cmdByte[2] = 0x1E;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_t_add:
				cmdByte[2] = 0x21;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_t_dec:
				cmdByte[2] = 0x20;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_auto:
				cmdByte[2] = 0x22;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_soft:
				cmdByte[2] = 0x40;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_nomal:
				cmdByte[2] = 0x41;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_fast:
				cmdByte[2] = 0x42;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_back_heat:
				cmdByte[2] = 0x16;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_fornt_heat:
				cmdByte[2] = 0x15;
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;

			default:
				break;
		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}

		return super.callBackOnTouch(v, event);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);

		if(iSettingItem.getItemTitle().equals(getStr(R.string.panorama_mode))){
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}


		try {
			mSharedPreferencesUtil.put("xp_koleos_type_air", which);
		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	@Override
	public void BtInfo(int type) {
		switch (type) {
			case 0x01:// mic status
			case 0x02:// audio status

			case 0x04:// Call status
				sendCallStatus();
				break;
			case 0x03:// connect status
				break;
			case 0x06: // number and name
				sendCallStatus();
				break;
			default:
				break;
		}
	}

	public void sendCallStatus() {
		byte[] pData = new byte[10];
		pData[0] = (byte) 0xC0;
		pData[1] = (byte) 0x08;
		pData[2] = (byte) 0x05;
		pData[3] = (byte) 0x40;
		if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
			pData[4] = 0x03;
		} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
			pData[4] = 0x01;
		} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
			pData[4] = 0x02;
		} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
			pData[4] = 0x04;
		} else {
			pData[4] = 0x00;
		}
		sendCmdToCan(pData, pData.length);

		byte[] pNum = new byte[23];
		pNum[0] = (byte) 0xCB;
		pNum[1] = (byte) 0x21;
		pNum[2] = (byte) 0x01;
		String tempString = null;
		if (BTinfo.mBTCALLNumber != null && BTinfo.mBTCALLNumber.length() > 0) {
			tempString = BTinfo.mBTCALLNumber;
		}
		try {
			byte[] temArray;
			int len = tempString.getBytes("US-ASCII").length;
			if (len > 0 && len < 22) {
				temArray = new byte[len];
				try {
					temArray = tempString.getBytes("US-ASCII");
				} catch (UnsupportedEncodingException e) {
					// // TODO Auto-generated catch block
					e.printStackTrace();
				}
				System.arraycopy(temArray, 0, pNum, 3, len);
			}
		} catch (Exception e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}

		sendCmdToCan(pNum, pNum.length);
	}

	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,Fragment_AirSetMondeo.class.getName());
		}
	}


	private void ReadSettingInfo(byte[] pData, int size) {

		if(pData[0] == 0x40 ){
			item_C601.setItemIndex(pData[2] & 0xff);
			item_C620.setItemIndex(Util.getData(pData[3],6,7));
			item_C621.setItemIndex(Util.getData(pData[3],5));
			item_C622.setItemIndex(Util.getData(pData[3],4));
			item_C623.setItemIndex(Util.getData(pData[3],3));
			item_C624.setItemIndex(Util.getData(pData[3],2));
			item_C625.setItemIndex(Util.getData(pData[3],1));
			item_C651.setItemIndex(Util.getData(pData[3],0));
			item_C616.setItemIndex(Util.getData(pData[4],6,7));
			item_C617.setItemIndex(Util.getData(pData[4],4,5));
			item_C610.setItemIndex(Util.getData(pData[4],3));
			item_C611.setItemIndex(Util.getData(pData[4],2));
			item_C612.setItemIndex(Util.getData(pData[4],1));
			item_C613.setItemIndex(Util.getData(pData[4],0));
			item_C614.setItemIndex(Util.getData(pData[5],7));
			item_C615.setItemIndex(Util.getData(pData[5],6));
			item_C618.setItemIndex(Util.getData(pData[5],5));
			item_C619.setItemIndex(Util.getData(pData[5],4));
			item_C654.setItemIndex(Util.getData(pData[5],3));
			item_C626.setItemIndex(Util.getData(pData[5],2));
			item_C627.setItemIndex(Util.getData(pData[5],1));
			item_C628.setItemIndex(Util.getData(pData[5],0));
			item_C629.setItemIndex(Util.getData(pData[6],7));
			item_C62A.setItemIndex(Util.getData(pData[6],6));
			item_C62B.setItemIndex(Util.getData(pData[6],5));
			item_C62C.setItemIndex(Util.getData(pData[6],4));
			item_C655.setItemIndex(Util.getData(pData[6],2,3));
			item_C653.setItemIndex(Util.getData(pData[6],1));
			item_C652.setItemIndex(Util.getData(pData[6],0));
			item_C630.setItemIndex(Util.getData(pData[7],7));
			item_C631.setItemIndex(Util.getData(pData[7],6));
			item_C632.setItemIndex(Util.getData(pData[7],5));
			item_C633.setItemIndex(Util.getData(pData[7],4));
			item_C650.setItemIndex(Util.getData(pData[7],1,2));
			item_C640.setItemIndex(Util.getData(pData[7],0));
		}else if( (pData[0] & 0xff) == 0x61 ){
			int colorValue = Util.getData(pData[2],4,7);
			if( colorValue > 0 && colorValue <= 4 ){
				item_C670.setItemIndex(colorValue - 1);
			}else {
				item_C670.setItemIndex(4);
			}
			item_C671.setItemIndex(Util.getData(pData[2],0,3));
			item_C673.setItemIndex(Util.getData(pData[4],7));
		} else {
			item_C660.setItemIndex(pData[2] & 0xff);
			item_C661.setItemIndex(Util.getData(pData[3],6,7));
			item_C662.setItemIndex(Util.getData(pData[3],4,5));
			item_C669.setItemIndex(Util.getData(pData[3],2,3));
			item_C663.setItemIndex(Util.getData(pData[3],0,1));
			item_C664.setItemIndex(Util.getData(pData[4],4,7));
			item_C666.setItemIndex(Util.getData(pData[4],3));
			item_C667.setItemIndex(Util.getData(pData[4],2));
			item_C668.setItemIndex(Util.getData(pData[4],1));
			item_C66A.setItemIndex(Util.getData(pData[6],6,7));
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	ArrayList<ICarInfoItem> myCarInfoList =null;
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}
	ICarInfoItem infoAverageoil = new CarInfoItem();

	ICarInfoItem infoAverageSpeed =  new CarInfoItem();

	ICarInfoItem infoMileage = new CarInfoItem();

	private void readCarInfo(byte[] pData, int size){
		if(myCarInfoList==null){
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}

		infoAverageoil.setTitle(getStr(R.string.avrageoil));
		int averageOilValue = (pData[2] & 0xff) * 256 + (pData[3] & 0xff);
		if( averageOilValue == 0xffff){
			infoAverageoil.setValue("--");
		}else {
			infoAverageoil.setValue( averageOilValue * 0.1f + " L/100KM");
		}
		if(!myCarInfoList.contains(infoAverageoil)){
			myCarInfoList.add(infoAverageoil);
		}

		infoAverageSpeed.setTitle(getStr(R.string.driving_oil));
		int averageSpeedValue = (pData[4] & 0xff) * 256 + (pData[5] & 0xff);
		if (averageSpeedValue == 0xFFFF){
			infoAverageSpeed.setValue("--");
		}else {
			infoAverageSpeed.setValue(averageSpeedValue * 0.1f + " " + getStr(R.string.bnr_jp_unit_kmh));
		}
		if(!myCarInfoList.contains(infoAverageSpeed)){
			myCarInfoList.add(infoAverageSpeed);
		}

		infoMileage.setTitle(getStr(R.string.mileage));
		int totalMileageValue = (pData[6] & 0xff) * 256 * 256 + (pData[7] & 0xff) * 256 + (pData[8] & 0xff);
		if (totalMileageValue == 0xFFFFFF){
			infoMileage.setValue("--");
		}else {
			infoMileage.setValue(totalMileageValue * 0.1f + " " + getStr(R.string.km));
		}
		if(!myCarInfoList.contains(infoMileage)){
			myCarInfoList.add(infoMileage);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);

	}

	private void Read360Info(byte[] pData, int size) {
		mCanbusData.setCam_360(pData[2]&0xFF);
		Log.i(TAG, "Read360Info cam 360 "+mCanbusData.getCam_360());
		Log.i(TAG, "Read360Info mbackCarStatus"+mbackCarStatus);	//别过滤，否则关不了倒车

		if(mCanbusData.getCam_360()==1) {
			handle360Video(true);
		}else {
			handle360Video(false);
		}
	}

	class ChangAnRadarOnClick implements RadarOnClick {
		@Override

		public void OnClick(View v, int value, boolean fromUser) {

			switch (v.getId()) {
				case R.id.camera_change:
					break;
				case R.id.crtl_360_front:
					sendStringCmd("C6030402");//前视
					break;
				case R.id.crtl_360_rear:
					sendStringCmd("C6030401"); //后视
					break;
				case R.id.crtl_360_left:
					sendStringCmd("C6030404"); //左视
					break;
				case R.id.crtl_360_right:
					sendStringCmd("C6030403"); //右视
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.camera_close:
					handle360Video(false);
					break;
				default:
					break;
			}

			myHandler.removeMessages(DISMISS_ICON);
			myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final int DISMISS_ICON=2;
	private static final int SHOW_DIALOG=3;
	private static final int CHANG_BG=1;
	private static final int MUTE_STATE=4;
	@SuppressLint("HandlerLeak")
	private Handler myHandler =new Handler(){
		@Override
		public void handleMessage(Message msg) {
			switch(msg.what){
				case MUTE_STATE:
					break;
				case CHANG_BG:
					break;
				case DISMISS_ICON:
					layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
					layout_360_ctrl.setVisibility(View.GONE);
					layout_360_ctrl=null;

					imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
					imgv.setVisibility(View.GONE);
					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
					camera_close.setVisibility(View.GONE);
					camera_close=null;
					break;
				case SHOW_DIALOG:

					break;
			}
		};
	};

	private boolean isMEGANE4(){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_RENAULT_MEGANE4_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_RENAULT_MEGANE4_MANUAL
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_RENAULT_MEGANE4_H){
			return true;
		}
		return false;
	}
}
