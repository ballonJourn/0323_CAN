package com.hcn.autocan.hiworld.Baojun;

import static android.carsource.McuConstant.K_BACKLIGHT;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.text.TextUtils;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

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
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.eq.UIEQFragment;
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
import com.hcn.util.Util;

public class Baojun_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "Roewe";

	int[][] KiaMenuItemData = { { R.drawable.can_setting, R.string.main_canset} };
	int[][] KiaMenuItemData_AIR = {
			{R.drawable.can_setting, R.string.main_canset} ,
			{R.drawable.can_air_set, R.string.main_carAir},
	};
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ac_max,
			R.id.air_set_wind_up,
			R.id.air_set_dual,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat
	};
	int[] VISIBLE_ID = {
			R.id.air_set_air_off_on,
			R.id.air_set_ac,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_cycle_btn,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_down,
			R.id.air_set_warm_mode,
			R.id.air_set_cool_mode,
			R.id.air_set_smoke_mode,
			R.id.air_set_rain_mode
	};
	private int mCurMinute = -1;

	CanbusData_Baojun mCanbusData = null;
	private int mCurSource = CanDataBaseDecorder.POWER_OFF;

	private byte[] curAirData = new byte[14];
	private float lastOuterTemp = 0.0f;

	private Context mContext;

	private boolean isHandleSwcPress = true;

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;

	public Baojun_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		this.mContext = context;
		mCanbusData = new CanbusData_Baojun();
		air_obj = new AIR();
		air_obj.setVisibleID(VISIBLE_ID);
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		air_obj.windLevelMax(6);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		initSetting();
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
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_18_530){
			return KiaMenuItemData;
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_20_530_AUTOMATIC || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_20_530_MANUAL
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_19_20RS5|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_19_20RS5_H){
			return KiaMenuItemData_AIR;
		}else {
			return null;
		}

	}
	private byte[] cacheAir = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub
		switch (pData[1]) {
			case 0x11:
				if ((pData[5] & 0xff) == 1) {
					handleSWCPress(pData[4] & 0xFF);
				} else {
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				ReadAngleInfo(pData, size);
				break;
			case 0x12:
				ReadDoorInfo(pData, size);
				break;
			case 0x21:
				readPanelInfo(pData);
				break;
			case 0x22:
				readKnobInfo(pData);
				break;
			case 0x31:
				if(!Util.checkDiff(pData, cacheAir,pData[0],2)) {
					return false;
				}
				cacheAir = pData;
				readAirInfo(pData);
				break;
			case 0x41:
				ReadRadarInfo(pData, size);
				break;
			case 0x61:
				readSettingInfo(pData);
				break;
			case (byte) 0xF0:
				updateVersionInfo(mCanbusData,pData, size);
				break;
			case (byte) 0x87:
				ReadSettingInfo(pData);
				break;

		}
		NotifyUI(mCanbusData, 0);
		return false;
	}

	private void readSettingInfo(byte[] pData){
		item_0x6F06.setItemIndex(Util.getData(pData[2],6,7));
		item_0x6F05.setItemIndex(Util.getData(pData[2],4,5));
		item_0x6F04.setItemIndex(Util.getData(pData[2],3));
		item_0x6F03.setItemIndex(Util.getData(pData[2],2));
		item_0x6F02.setItemIndex(Util.getData(pData[2],1));
		item_0x6F01.setItemIndex(Util.getData(pData[2],0));
		item_0x6F08.setItemIndex(Util.getData(pData[3],1));
		item_0x6F07.setItemIndex(Util.getData(pData[3],0));
		item_0x6F09.setItemIndex(Util.getData(pData[4],2,3));
		item_0x6F0A.setItemIndex(Util.getData(pData[4],4,7));
		item_0x6F0B.setItemIndex(Util.getData(pData[3],2,3));
		item_0x6F0C.setItemIndex(Util.getData(pData[3],4));
		item_0x6F0D.setItemIndex(Util.getData(pData[3],5));
		item_0x6F0E.setItemIndex(Util.getData(pData[3],6,7));
		item_0x6F17.setItemIndex(Util.getData(pData[4],1));
		item_0x6F0F.setItemIndex(Util.getData(pData[5],7));
		warnValue=Util.getData(pData[5],2,6);
		item_0x6F10.setShowValue((warnValue-10)+getStr(R.string.KmH));
		item_0x6F11.setItemIndex(Util.getData(pData[6],6,7));
		item_0x6F12.setItemIndex(Util.getData(pData[6],4,5));
		item_0x6F13.setItemIndex(Util.getData(pData[6],3));
		item_0x6F14.setItemIndex(Util.getData(pData[7],7));
		levelValue=Util.getData(pData[7],0,6);
		item_0x6F15.setShowValue(levelValue+"");
		item_0x6F16.setItemIndex(Util.getData(pData[6],2));
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}


	private void readAirInfo(byte[] pData) {
		air_obj.airPower(Util.getData(pData[2],6));
		air_obj.AC(Util.getData(pData[2],0,1));
		air_obj.cycleMode(Util.getData(pData[3],4)+1);
		air_obj.BigAuto(Util.getData(pData[3],3));
		air_obj.rearDisFog(Util.getData(pData[4],5));
		air_obj.frontDisFog(Util.getData(pData[4],4));
		if (Util.get1byteToShort(pData[6])==0x00) {
			air_obj.windMode(0);
		}else if (Util.get1byteToShort(pData[6])==0x01){
			air_obj.windMode(MyContants.WM_PARALLEL);
		} else if (Util.get1byteToShort(pData[6])==0x02) {
			air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
		} else if (Util.get1byteToShort(pData[6])==0x03) {
			air_obj.windMode(MyContants.WM_DOWN);
		} else if (Util.get1byteToShort(pData[6])==0x04) {
			air_obj.windMode(MyContants.WM_UP_DOWN);
		}
		air_obj.windLevel(Util.get1byteToShort(pData[7]));
		air_obj.setLeftTemp(Util.get1byteToShort(pData[8])+"");
		air_obj.setWarmMode(Util.getData(pData[10],3));
		air_obj.setCoolMode(Util.getData(pData[10],2));
		air_obj.setSmokeMode(Util.getData(pData[10],1));
		air_obj.setRainMode(Util.getData(pData[10],0));
		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}

	private int prekeycode = 0x00;
	private void readPanelInfo(byte[] pData) {
		if (pData[3] == 0x00) {
			handleSWCRelease(mCurrentSWCKeyCode);
			prekeycode = 0x00;
		} else {
			handlePanelPress(pData[2] & 0xFF);
		}
	}

	public void handlePanelPress(int keycode) {
		if(keycode == prekeycode) {
			return;
		}
		prekeycode = keycode;

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
			case 0x01:
			case 0x39:
				mCurrentSWCKeyCode =  K_BACKLIGHT;
				break;
			case 0x02:
			case 0x19:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x03:
			case 0x1A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x17:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x18:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x20:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x24:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x2B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x28:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x2A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x2F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x33:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x34:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x35:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x37:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x61:
				mCurrentSWCKeyCode =  OpandoraKeyIndex.KEY_UICC_SETTINGS;
				break;
			case 0x45:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				break;
			case 0x46:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				break;
		}
	}

	// 0x22 面板旋钮
	private byte preKnobValue = 0x00;
	private void readKnobInfo(byte[] pData) {
		int currKnobValue = pData[3] - preKnobValue;
		if (pData[2] == 0x01) {
			if (currKnobValue > 0) {
				goToOffset(currKnobValue, OpandoraKeyIndex.KEY_VOL_ADD);
			} else {
				goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_VOL_DEC);
			}
		} else if (pData[2] == 0x02) {
			if (currKnobValue > 0) {
				goToOffset(currKnobValue, OpandoraKeyIndex.KEY_SEEK_DOWN);
			} else {
				goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_SEEK_UP);
			}
		}
		preKnobValue = pData[3];
	}

	private void ReadSettingInfo(byte[] pData) {

		mCanbusData.itemData[0][2] = Util.getData(pData[2], 7);//(pData[2] & 0xFF);
		mCanbusData.itemData[0][6] = Util.getData(pData[4], 7);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
	}

	private int[] doorInfos = null;
	private void ReadDoorInfo(byte[] pData, int size) {

		int[] doorValues = new int[5];
		mDoorView.mFrontLeft = doorValues[0] = Util.getData(pData[4], 7, 7);
		mDoorView.mFrontRight = doorValues[1] = Util.getData(pData[4], 6, 6);
		mDoorView.mRearLeft = doorValues[2] =  Util.getData(pData[4], 5, 5);
		mDoorView.mRearRight = doorValues[3] = Util.getData(pData[4], 4, 4);
		mDoorView.mRear = doorValues[4] =Util.getData(pData[4], 3, 3);

		Log.e(TAG, "mFrontLeft:" + mDoorView.mFrontLeft);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		Log.e(TAG, "nIsHasOneOpen:" + nIsHasOneOpen);
		if (!Arrays.equals(doorValues, doorInfos)) {
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		doorInfos = doorValues;

	}

	private void ReadRadarInfo(byte[] pData, int size) {

		if (pData[2] == 0x00) {
			mRadarVedioView.mRearLeft = 8;
			mRadarView.mRearLeft = 8;
		} else {
			mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 2);
			mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 2);
		}

		if (pData[3] == 0x00) {
			mRadarVedioView.mRearMidLeft = 8;
			mRadarView.mRearMidLeft = 8;
		} else {
			mRadarVedioView.mRearMidLeft =GetRadarLevel(Util.byteToInt(pData[3]), 4);
			mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
		}

		if (pData[4] == 0x00) {
			mRadarVedioView.mRearMidRight = 8;
			mRadarView.mRearMidRight = 8;
		} else {
			mRadarVedioView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
			mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
		}

		if (pData[5] == 0x00) {
			mRadarVedioView.mRearRight = 8;
			mRadarView.mRearRight = 8;
		} else {
			mRadarVedioView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 2);
			mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 2);
		}
		if (pData[6] == 0x00) {
			mRadarVedioView.mFrontLeft = 8;
			mRadarView.mFrontLeft = 8;
		} else {
			mRadarVedioView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[6]), 2);
			mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[6]), 2);
		}

		if (pData[9] == 0x00) {
			mRadarVedioView.mFrontRight = 8;
			mRadarView.mFrontRight = 8;
		} else {
			mRadarVedioView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[9]), 2);
			mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[9]), 2);
		}

		if (mbackCarStatus == START) {
			mRadarVedioView.RefreshUpdata();
		} else {
			// mRadarView.Refresh();
			if (mRadarView.getShow()) {
				mRadarView.RefreshUpdata();
			}
		}
	}

	private int GetRadarLevel(int data, int length) {

		int level = 0;

		if (length == 2) {
			if (data == 1) {
				level = 7;
			} else if (data == 2) {
				level = 1;
			}
		}else if(length == 4){
			if(data == 1){
				level = 7;
			} else if (data == 2){
				level = 5;
			} else if (data == 3){
				level = 3;
			} else if (data == 4){
				level = 1;
			}
		}

		return level;
	}

	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		switch (mCurrentSWCKeyCode) {
			case OpandoraKeyIndex.KEY_MUTE:
				PerformSWCKey(OpandoraKeyIndex.KEY_MODE);
				break;

			default:
				break;
		}
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0100");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0101");
				}
				break;
			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0200");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0201");
				}
				break;
			case R.id.air_set_Auto:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0400");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0401");
				}
				break;
			case R.id.air_set_fornt_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0500");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0501");
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0600");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0601");
				}
				break;
			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0700");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0701");
				}
				break;
			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0B00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0B01");
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0C00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0C01");
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0D00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0D01");
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D0E00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D0E01");
				}
				break;
			case R.id.air_set_wind_palle:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1A00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1A01");
				}
				break;
			case R.id.air_set_wind_pall_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1B00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1B01");
				}
				break;
			case R.id.air_set_wind_up_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1C00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1C01");
				}
				break;
			case R.id.air_set_wind_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D1D00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D1D01");
				}
				break;
			case R.id.air_set_warm_mode:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D4B00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D4B01");
				}
				break;
			case R.id.air_set_cool_mode:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D4A00");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D4A01");
				}
				break;
			case R.id.air_set_smoke_mode:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D4900");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D4901");
				}
				break;
			case R.id.air_set_rain_mode:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					sendStringCmd("023D4800");
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					sendStringCmd("023D4801");
				}
				break;
			default:
				break;
		}
		return super.callBackOnTouch(v, event);
	}

	@Override
	public void handleSWCPress(int keycode) {
		if (mCurrentSWCKeyCode != 0) {
			return;
		}
		isHandleSwcPress = true;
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;

				break;

			case 0x05:// wc接电话
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x06:// wc
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}

				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;

		}

	}

	public void handlePanelRelease(int keycode) {


		if (mCurrentSWCKeyCode == 0) {
			return;
		}

		if (isHandleSwcPress) {
			return;
		}

		Intent it = null;
		ComponentName cn = null;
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

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_air_set) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}  else if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {


		if (mCurrentSWCKeyCode == 0) {
			return;
		}

		if (!isHandleSwcPress) {
			return;
		}

		Intent it = null;
		ComponentName cn = null;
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


	private void ReadAngleInfo(byte[] pData, int size) {
		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((pData[8] & 0xFF) << 8) + (pData[9] & 0xFF));
		// short tmpdata = 100;
		Log.e(TAG, "tmpdata:" + tmpdata);
		if (tmpdata > 0) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 0x021C);
		} else {
			direction = 1;
			eps = (int) ((-tmpdata * 54.0) / 0x021C);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Baojun();
		}
		return mCanbusData;
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

		byte[] pData = new byte[100];
		int len = 0;

		switch (wParam) {

			case canBusMediaInfo:
				if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
					sendMediaInfo();
				}

				return false;
			case canBusSendTimeSetData:
				pData[0] = 0x0A;
				pData[1] = (byte) 0xCB;
				Time t = new Time();
				t.setToNow();
				pData[3] = (byte) t.hour; // // 0-23
				pData[4] = (byte) t.minute;
				ContentResolver cv = mServiceContext.getContentResolver();
				String strTimeFormat = android.provider.Settings.System.getString(
						cv, android.provider.Settings.System.TIME_12_24);
				if (strTimeFormat != null && strTimeFormat.equals("24")) {
					pData[7] = 0x01;
				} else {
					pData[7] = 0x00;
				}
				len = 11;
				break;
		}
		if (len == 0) {
			return false;
		}
		sendCmdToCan(pData, len);

		return false;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
	                         int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
	                         String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		SendData(canBusMediaInfo, 0, 0);
	}

	@Override
	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow();
		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
		}
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {}

	@Override
	public void ModeChangCallBack(int arg0, String arg1) {

		byte[] pData = new byte[15];
		mCurSource = arg0;
		switch (arg0) {
			case AppMode.TUNER:
				RadioInfo();
				return;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				pData[2] = 0x0d;
				break;
			case AppMode.DVD:
				pData[2] = 0x07;
				break;
			case AppMode.TV:
				pData[2] = 0x08;
				break;
			case AppMode.NAVI:
				pData[2] = 0x09;
				break;
			case AppMode.IPOD:
				pData[2] = 0x0b;
				break;
			case AppMode.AUX:
				pData[2] = 0x0c;
				break;

			case AppMode.BTA2DP:
				pData[2] = 0x17;
				break;

		}

		pData[0] = 0x0d;

		pData[1] = (byte) 0x91;


		sendCmdToCan(pData, pData.length);
	}

	@Override
	public void BtInfo(int type) {
		super.BtInfo(type);

		byte[] pData = new byte[0x1B+2];
		pData[0] = (byte) 0x1B;
		pData[1] = (byte) 0xCD;
		Log.e(TAG, "btStatus :" + BTinfo2.bt_status + "  type:" + type);
		if (type == 3) {
			if (BTinfo.state == 0) {
				pData[2] = (byte) 0x06;
			} else {
				pData[2] = (byte) 0x07;
			}
		}
		if (type == 4 || type == 6) {
			switch (BTinfo2.bt_status) {
				case BTinfo2.CALL_STATE_INCALL:
					pData[2] = 0x04;
					break;
				case BTinfo2.CALL_STATE_RINGING:
					pData[2] = 0x01;
					break;
				case BTinfo2.CALL_STATE_DIALING:
					pData[2] = 0x02;
					break;
				case BTinfo2.CALL_STATE_FREE:
					pData[2] = 0x00;
					break;
			}
		}

		byte[] tempByteArray = null;
		Log.e(TAG, "mBTCALLUser :" + BTinfo.mBTCALLUser + "  mBTCALLNumber:"
				+ BTinfo.mBTCALLNumber);
		try {
			if (!TextUtils.isEmpty(BTinfo.mBTCALLUser)
					&& !"".equals(BTinfo.mBTCALLUser)) {
				Log.e(TAG, "aaa");
				byte[] data = new byte[0x20+2];
				data[0] = 0x20;
				data[1] = (byte) 0xC4;
				tempByteArray = new byte[BTinfo.mBTCALLUser.getBytes("utf-8").length];
				tempByteArray = BTinfo.mBTCALLUser.getBytes("utf-8");
				for (int i = 0; i < tempByteArray.length; i++) {
					data[i + 2] = tempByteArray[i];
				}
				sendCmdToCan(data, data.length);
			}
			if (!TextUtils.isEmpty(BTinfo.mBTCALLNumber)
					&& !"".equals(BTinfo.mBTCALLNumber)) {
				Log.e(TAG, "bbb");
				tempByteArray = new byte[BTinfo.mBTCALLNumber.getBytes("utf-8").length];
				Log.e(TAG, "length:" + tempByteArray.length);

				tempByteArray = BTinfo.mBTCALLNumber.getBytes("utf-8");

				for (int i = 0; i < tempByteArray.length; i++) {
					pData[i + 5] = tempByteArray[i];
				}
				sendCmdToCan(pData, pData.length);
			}
			if ((TextUtils.isEmpty(BTinfo.mBTCALLNumber) || ""
					.equals(BTinfo.mBTCALLNumber))
					&& (TextUtils.isEmpty(BTinfo.mBTCALLUser) || ""
					.equals(BTinfo.mBTCALLUser))) {
				Log.e(TAG, "ccc");
				sendCmdToCan(pData, pData.length);
			}
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		Log.e(TAG, "pData[6]:" + pData[6]);
	}

	@Override
	public boolean RadioInfo() {
		// // TODO Auto-generated method stub
		byte[] pData = new byte[15];
		String sendData = null;
		if(RadioInfoData.RadioInfo_band == 0){
			pData[2] = 0x01;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 1){
			pData[2] = 0x02;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 2){
			pData[2] = 0x03;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 3){
			pData[2] = 0x04;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
		}else if(RadioInfoData.RadioInfo_band == 4){
			pData[2] = 0x05;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
		}
		pData[0] = 0x0d;
		pData[1] = (byte) 0x91;

		for(int i=0; i<sendData.length(); i++){
			pData[i+3] = (byte) sendData.charAt(i);
		}

		if (mCurSource == AppMode.TUNER) {
			Log.e(TAG, "send data success");
			sendCmdToCan(pData, pData.length);
		}

		return false;
	}

	private void sendMediaInfo(){

		byte[] sendData = new byte[15];

		sendData[0] = 0x0d;
		sendData[1] = (byte) 0x91;
		sendData[2] = 0x0d;

		String index = String.format("%03d", MediaInfo.mCurrentIndex);
		String minute = String.format("%02d", MediaInfo.MediaInfo_CurPos / 60);
		String second = String.format("%02d", MediaInfo.MediaInfo_CurPos % 60);

		String sendStr = index + " " + minute + second;

		for(int k = 0; k < sendStr.length(); k++){
			sendData[k+3] = (byte) sendStr.charAt(k);
		}

		if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
			sendCmdToCan(sendData, sendData.length);
		}

		byte[] pData =new byte[100];
		byte[] pData1 = new byte[100];
		byte[] temArray = null;
		int temp = 16;
		int temp1 = 32;
		int i = 0;
		if (MediaInfo.mUpdateType == 0) {
			try {
				Log.e(TAG, "iso:"+MediaInfo.MediaInfo_mTitle.getBytes("UTF-8").length);
				if (MediaInfo.MediaInfo_mTitle.getBytes("UTF-8").length != 0) {
					temArray = new byte[MediaInfo.MediaInfo_mTitle
							.getBytes("UTF-8").length];
					if (temArray != null) {
						temArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8");
					}

				} else {
					temArray = new byte[1];
				}

				for (i = 0; i < temArray.length; i++){
					pData[i + 2] = temArray[i];
				}
				pData[0] = (byte)temp;
				pData[1] = (byte) 0xD3;

				if(temArray.length > temp1){
					Log.e(TAG, "temp1:"+temp1);
					int length = 0;
					int len = 0;
					for(int y=0; y<MediaInfo.MediaInfo_mTitle.length(); y++){
						String c = MediaInfo.MediaInfo_mTitle.substring(y, y+1);
						byte[] aa = c.getBytes("utf-8");
						length += aa.length;
						if(length <= temp1){
							for(int s = 0; s<aa.length; s++){
								pData1[s +2 + len] = aa[s];
							}
						}
						len += aa.length;
					}
				}else{
					Log.e(TAG, "temArray:"+temArray.length);
					for(int j = 0; j<temArray.length; j++){
						pData1[j+2] = temArray[j];
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				temArray = new byte[1];
				temArray[0] = ' ';
				e.printStackTrace();
			}

			pData1[0] = (byte) temp1;
			pData1[1] = (byte) 0x92;
			if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
				sendCmdToCan(pData, temp + 2);
				sendCmdToCan(pData1, temp1+2);
			}

		}
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte[] pData = new byte[4];
		pData[0] = 0x02;
		pData[1] = 0x24;
		switch (CanApp.getCanBusType()) {
			case AutoCanBusType.eCBT_HW_BAOJUN_14_730:
				pData[2] = 0x01;
				break;
			case AutoCanBusType.eCBT_HW_BAOJUN_16_730:
				pData[2] = 0x02;
				break;
			case AutoCanBusType.eCBT_HW_BAOJUN_15_560:
				pData[2] = 0x03;
				break;
			case AutoCanBusType.eCBT_HW_BAOJUN_17_510:
				pData[2] = 0x04;
				break;
			case AutoCanBusType.eCBT_HW_BAOJUN_17_730:
				pData[2] = 0x05;
				break;
			case AutoCanBusType.eCBT_HW_BAOJUN_18_530:
				pData[2] = 0x06;
				break;
			case AutoCanBusType.eCBT_HW_BAOJUN_20_530_AUTOMATIC:
				pData[2] = 0x07;
				break;
			case AutoCanBusType.eCBT_HW_BAOJUN_20_530_MANUAL:
				pData[2] = 0x08;
				break;
			case AutoCanBusType.eCBT_HW_BAOJUN_19_20RS5:
				pData[2] = 0x09;
				break;
			case AutoCanBusType.eCBT_HW_BAOJUN_19_20RS5_H:
				pData[2] = 0x0A;
				break;
		}
		sendCmdToCan(pData, pData.length);

		//请求数据
		byte[] requestCmd = new byte[5];
		requestCmd[0] = 0x03;
		requestCmd[1] = 0x6A;
		requestCmd[2] = 0x05;
		requestCmd[3] = 0x01;
		requestCmd[4] = 0x41;
		sendCmdToCan(requestCmd, requestCmd.length);
		requestCmd[4] = (byte) 0xF0;
		sendCmdToCan(requestCmd, requestCmd.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub

	}

	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
	ArrayList<ISettingItem> settingList_0x6F = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_0x6F = new MenuItem();

	ISettingItem item_0x6F01 = new SettingItem(); //车窗-遥控降窗
	ISettingItem item_0x6F02 = new SettingItem(); //锁车提示
	ISettingItem item_0x6F03 = new SettingItem(); //行车自动落锁
	ISettingItem item_0x6F04 = new SettingItem(); //变道闪光
	ISettingItem item_0x6F05 = new SettingItem(); //室内灯延时
	ISettingItem item_0x6F06 = new SettingItem(); //伴我回家
	ISettingItem item_0x6F07 = new SettingItem(); //寻车
	ISettingItem item_0x6F08 = new SettingItem(); //雨刮维修功能
	ISettingItem item_0x6F09 = new SettingItem();
	ISettingItem item_0x6F0A = new SettingItem();
	ISettingItem item_0x6F0B = new SettingItem();
	ISettingItem item_0x6F0C = new SettingItem();
	ISettingItem item_0x6F0D = new SettingItem();
	ISettingItem item_0x6F0E = new SettingItem();
	ISettingItem item_0x6F0F = new SettingItem();
	ISettingItem item_0x6F10 = new SettingItem();
	ISettingItem item_0x6F11 = new SettingItem();
	ISettingItem item_0x6F12 = new SettingItem();
	ISettingItem item_0x6F13 = new SettingItem();
	ISettingItem item_0x6F14 = new SettingItem();
	ISettingItem item_0x6F15 = new SettingItem();
	ISettingItem item_0x6F16 = new SettingItem();
	ISettingItem item_0x6F17 = new SettingItem();
	private void initSetting(){
		String[][] str0x6F01 = {
				{getStr(R.string.OFF), getStr(R.string.ON)},
				{"046F0100FFFF","046F0101FFFF"}
		};
		item_0x6F01.setItemTitle(getStr(R.string.window_remote_control));
		item_0x6F01.setItemDialogStr(str0x6F01);

		String[][] str0x6F02 = {
				{getStr(R.string.flash_light), getStr(R.string.double_flashing_whistle)},
				{"046F0200FFFF","046F0201FFFF"}
		};
		item_0x6F02.setItemTitle(getStr(R.string.lock_reminder));
		item_0x6F02.setItemDialogStr(str0x6F02);

		String[][] str0x6F03 = {
				{getStr(R.string.OFF), getStr(R.string.ON)},
				{"046F0300FFFF","046F0301FFFF"}
		};
		item_0x6F03.setItemTitle(getStr(R.string.auto_trip_lock));
		item_0x6F03.setItemDialogStr(str0x6F03);

		String[][] str0x6F04 = {
				{getStr(R.string.OFF), getStr(R.string.ON)},
				{"046F0400FFFF","046F0401FFFF"}
		};
		item_0x6F04.setItemTitle(getStr(R.string.rs_cherry_TurnLight));
		item_0x6F04.setItemDialogStr(str0x6F04);

		String[][] str0x6F05 = {
				{10+getStr(R.string.str_M_time), 20+getStr(R.string.str_M_time),30+getStr(R.string.str_M_time)},
				{"046F0500FFFF","046F0501FFFF","046F0502FFFF"}
		};
		item_0x6F05.setItemTitle(getStr(R.string.str_interior_lights_delay));
		item_0x6F05.setItemDialogStr(str0x6F05);

		String[][] str0x6F06 = {
				{getStr(R.string.OFF), 30+getStr(R.string.bnr_jp_sec),50+getStr(R.string.bnr_jp_sec),75+getStr(R.string.bnr_jp_sec)},
				{"046F0600FFFF","046F0601FFFF","046F0602FFFF","046F0603FFFF"}
		};
		item_0x6F06.setItemTitle(getStr(R.string.rs_hm_follow_home));
		item_0x6F06.setItemDialogStr(str0x6F06);

		String[][] str0x6F07 = {
				{getStr(R.string.HWN_DoubleFlash), getStr(R.string.double_flashing_whistle)},
				{"046F0700FFFF","046F0701FFFF"}
		};
		item_0x6F07.setItemTitle(getStr(R.string.hw_chAn_find_car));
		item_0x6F07.setItemDialogStr(str0x6F07);

		String[][] str0x6F08 = {
				{getStr(R.string.OFF), getStr(R.string.ON)},
				{"046F0800FFFF","046F0801FFFF"}
		};
		item_0x6F08.setItemTitle(getStr(R.string.wiper_repair_function));
		item_0x6F08.setItemDialogStr(str0x6F08);

		String[][] str0x6F09 = {
				{getStr(R.string.hw_cq_standard), getStr(R.string.hw_cq_comfort), getStr(R.string.hw_cq_sport)},
				{"046F0900FFFF","046F0901FFFF","046F0902FFFF"}
		};
		item_0x6F09.setItemTitle(getStr(R.string.bnr_jp_assist_turn));
		item_0x6F09.setItemDialogStr(str0x6F09);

		String[][] str0x6F0A = {
				{"30", "35", "40","45","50","55","60","65","70","75","80"},
				{"046F0A00FFFF","046F0A01FFFF","046F0A02FFFF","046F0A03FFFF","046F0A04FFFF","046F0A05FFFF","046F0A06FFFF","046F0A07FFFF"
						,"046F0A08FFFF","046F0A09FFFF","046F0A10FFFF"}
		};
		item_0x6F0A.setItemTitle(getStr(R.string.adaptive_cruise_speed));
		item_0x6F0A.setItemDialogStr(str0x6F0A);
		String[][] str0x6F0B = {
				{getStr(R.string.OFF), getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
				{"046F0B00FFFF","046F0B01FFFF","046F0B02FFFF","046F0B03FFFF"}
		};
		item_0x6F0B.setItemTitle(getStr(R.string.anti_collision_warning_sensitivity));
		item_0x6F0B.setItemDialogStr(str0x6F0B);
		String[][] str0x6F0C = {
				{getStr(R.string.OFF), getStr(R.string.ON)},
				{"046F0C00FFFF","046F0C01FFFF"}
		};
		item_0x6F0C.setItemTitle(getStr(R.string.auto_emergency_brake));
		item_0x6F0C.setItemDialogStr(str0x6F0C);
		String[][] str0x6F0D = {
				{getStr(R.string.hw_gm_all_door), getStr(R.string.hw_gm_driver_door)},
				{"046F0D00FFFF","046F0D01FFFF"}
		};
		item_0x6F0D.setItemTitle(getStr(R.string.djgm_RemoteDoorUnlock));
		item_0x6F0D.setItemDialogStr(str0x6F0D);

		String[][] str0x6F0E = {
				{getStr(R.string.OFF),getStr(R.string.hw_gm_all_door), getStr(R.string.hw_gm_driver_door)},
				{"046F0E00FFFF","046F0E01FFFF","046F0E02FFFF"}
		};
		item_0x6F0E.setItemTitle(getStr(R.string.auto_fire_extinguishing));
		item_0x6F0E.setItemDialogStr(str0x6F0E);

		item_0x6F0F.setItemTitle(getStr(R.string.str_speed_limit_sigh_warn));
		String[][] str0x6F0F = {
				{getStr(R.string.OFF), getStr(R.string.ON)},
				{"046F0F00FFFF","046F0F01FFFF"}
		};
		item_0x6F0F.setItemDialogStr(str0x6F0F);

		item_0x6F10.setItemTitle(getStr(R.string.str_deviation_speed_limit_sigh_warn));
		item_0x6F10.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_0x6F10.setShowValue((warnValue-10)+getStr(R.string.KmH));

		item_0x6F11.setItemTitle(getStr(R.string.lane_depatrue_warning));
		String[][] str0x6F11 = {
				{getStr(R.string.OFF), getStr(R.string.High),getStr(R.string.Low)},
				{"046F1100FFFF","046F1101FFFF","046F1102FFFF"}
		};
		item_0x6F11.setItemDialogStr(str0x6F11);

		item_0x6F12.setItemTitle(getStr(R.string.str_lane_departure_warn_method));
		String[][] str0x6F12 = {
				{getStr(R.string.str_meter_display), getStr(R.string.hw_gm_warn_sound),getStr(R.string.steer_wheel_shaking),getStr(R.string.hw_gm_warn_sound)+"+"+getStr(R.string.steer_wheel_shaking)},
				{"046F1200FFFF","046F1201FFFF","046F1202FFFF","046F1203FFFF"}
		};
		item_0x6F12.setItemDialogStr(str0x6F12);

		item_0x6F13.setItemTitle(getStr(R.string.str_intelligent_optical));
		String[][] str0x6F13 = {
				{getStr(R.string.OFF), getStr(R.string.ON)},
				{"046F1300FFFF","046F1301FFFF"}
		};
		item_0x6F13.setItemDialogStr(str0x6F13);

		item_0x6F14.setItemTitle(getStr(R.string.remote_close_window));
		String[][] str0x6F14 = {
				{getStr(R.string.OFF), getStr(R.string.ON)},
				{"046F1400FFFF","046F1401FFFF"}
		};
		item_0x6F14.setItemDialogStr(str0x6F14);

		item_0x6F15.setItemTitle(getStr(R.string.RCheryTrunkOpenLevel));
		item_0x6F15.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_0x6F15.setShowValue(levelValue+"");

		item_0x6F16.setItemTitle(getStr(R.string.rearview_mirror_auto_refold));
		String[][] str0x6F16 = {
				{getStr(R.string.OFF), getStr(R.string.ON)},
				{"046F1600FFFF","046F1601FFFF"}
		};
		item_0x6F16.setItemDialogStr(str0x6F16);

		item_0x6F17.setItemTitle(getStr(R.string.bnr_jp_beep_ctrl));
		String[][] str0x6F17 = {
				{getStr(R.string.OFF), getStr(R.string.ON)},
				{"046F1700FFFF","046F1701FFFF"}
		};
		item_0x6F17.setItemDialogStr(str0x6F17);


		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_20_530_AUTOMATIC || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_20_530_MANUAL
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_19_20RS5|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_19_20RS5_H){
			settingList_0x6F.clear();
			settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F01);
			settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F02);
			settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F03);
			settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F04);
			settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F05);
			settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F06);
			settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F07);
			settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F08);
			if ( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_19_20RS5|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BAOJUN_19_20RS5_H){
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F09);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F0A);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F0B);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F0C);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F0D);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F0E);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F0F);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F10);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F11);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F12);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F13);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F14);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F15);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F16);
				settingList_0x6F = addToSettingItem(settingList_0x6F, item_0x6F17);
			}
		}

		menuSetting_0x6F.setMenuTitle(getStr(R.string.hw_car_infor));
		menuSetting_0x6F.setSettingItem(settingList_0x6F);
		allMenu = addToMenu(allMenu, menuSetting_0x6F);
	}


	@Override
	public void callBackOnClick(View v) {
		// TODO Auto-generated method stub
		super.callBackOnClick(v);
	}
	int warnValue=0;
	int levelValue=50;
	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		super.callBackSetClickLeft(iSettingItem);
		byte[] cmdArr=new byte[6];
		cmdArr[0]=0x04;
		cmdArr[1]=0x6F;
		cmdArr[2]=0x00;
		cmdArr[3]=0x00;
		cmdArr[4]= (byte) 0xff;
		cmdArr[5]= (byte) 0xff;
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_deviation_speed_limit_sigh_warn))){
			if (warnValue>0){
				warnValue--;
			}
			cmdArr[2]=0x10;
			cmdArr[3]= (byte) warnValue;
			iSettingItem.setShowValue((warnValue-10)+getStr(R.string.KmH));

		}
		if (iSettingItem.getItemTitle().equals(getStr(R.string.RCheryTrunkOpenLevel))){
			if (levelValue>50){
				levelValue--;
			}
			cmdArr[2]=0x15;
			cmdArr[3]= (byte) levelValue;
			iSettingItem.setShowValue(levelValue+"");
		}

		sendCmdToCan(cmdArr,cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);

	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		super.callBackSetClickRight(iSettingItem);
		byte[] cmdArr=new byte[6];
		cmdArr[0]=0x04;
		cmdArr[1]=0x6F;
		cmdArr[2]=0x00;
		cmdArr[3]=0x00;
		cmdArr[4]= (byte) 0xff;
		cmdArr[5]= (byte) 0xff;
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_deviation_speed_limit_sigh_warn))){
			if (warnValue<20){
				warnValue++;
			}
			cmdArr[2]=0x10;
			cmdArr[3]= (byte) warnValue;
			iSettingItem.setShowValue((warnValue-10)+getStr(R.string.KmH));

		}
		if (iSettingItem.getItemTitle().equals(getStr(R.string.RCheryTrunkOpenLevel))){
			if (levelValue<100){
				levelValue++;
			}
			cmdArr[2]=0x15;
			cmdArr[3]= (byte) levelValue;
			iSettingItem.setShowValue(levelValue+"");
		}

		sendCmdToCan(cmdArr,cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
	}
}
