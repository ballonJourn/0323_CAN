package com.hcn.autocan.oudi.soueast;

import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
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
import com.hcn.autocan.raise.soueast.CanbusData_SouEast;
import com.hcn.autocan.raise.soueast.SouEastSettingFragment;
import com.hcn.autocan.raise.soueast.SouEastTPMSFragment;
import com.hcn.autocan.raise.soueast.SouEast_OIL_Fragment;
import com.hcn.autocan.raise.soueast.SouEast_Speed_Fragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Created by xieyuguang
 * Date: 2020/11/17
 * Description:
 *  Copy自睿志诚东南
 *  文档：欧迪15-20款东南DX7_CANBOX串口通信协议20201020V3.pdf
 */
public class OD_SoueastDX_Decoder extends CanDataBaseDecorder {
	private String TAG = "NorthEast";

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ion,
			R.id.air_set_wind_up,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_air_lock_rear,
			R.id.air_set_follower,
			R.id.air_set_nanoe,
			R.id.air_set_auto_swing,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_steer,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_fornt_heat,
	};
	int[] VISIBLE_ID = {
			R.id.air_set_max_front,
			R.id.air_set_back_heat,
			R.id.air_set_wind_mode,
	};

	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_speed, R.string.raise_northeast_speed_info } };

	int[][] Menu20DX7 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
	};

	int[][] MenuDX5 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
	};

	private int mCurMinute = -1;
	private String languageCountry = null;

	public static class SendType {
		public final static int Panorama_Indo = 0x82;
	}

	CanbusData_SouEast mCanbusData;

	public OD_SoueastDX_Decoder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new CanbusData_SouEast();
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarView = new CanRadarWindow(R.layout.radar_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);
		//欧迪 空调控制
		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		//欧迪 汽车设置
		initSetting();
		//欧迪 360控制
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST_DX7||CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST_15_20DX7
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST){
			mRadarOnClick = new MyRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
			if(CanApp.getCanBusType() != AutoCanBusType.eCBT_OD_SOUTHEAST) {
				//初始化全景按键显示，退出按键5s后隐藏
				mHandler.removeMessages(SHOW_ICON);
				mHandler.sendEmptyMessage(SHOW_ICON);
				mHandler.removeMessages(DISMISS_ICON);
				mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
			}
			//触摸处理
			mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent event) {
					switch (event.getAction()) {
						case MotionEvent.ACTION_DOWN://按下时显示
							mHandler.removeMessages(SHOW_ICON);
							mHandler.sendEmptyMessage(SHOW_ICON);
							break;
						case MotionEvent.ACTION_MOVE:
							break;
						case MotionEvent.ACTION_UP://抬起时才延时隐藏
							mHandler.removeMessages(DISMISS_ICON);
							mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
							break;
					}
				}
			});
		}

	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST){//15-17DX7,DX5
			return MenuDX5;
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST_DX7||CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST_15_20DX7){//18-20DX7
			return Menu20DX7;
		}
		return Menu;
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null){
			return;
		}
		if(imageID == R.drawable.can_setting){
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST_DX7||CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST_15_20DX7){
				//欧迪18-20DX7 0x83-0x34
				canActivity.switchFragment(HW_SettingFragmet.class.getName());
			}else{
				canActivity.switchFragment(SouEastSettingFragment.class.getName());
			}
		}
		if(imageID == R.drawable.can_oil){
			canActivity.switchFragment(SouEast_OIL_Fragment.class.getName());
		}
		if(imageID == R.drawable.can_tpms){
			canActivity.switchFragment(SouEastTPMSFragment.class.getName());
		}
		if(imageID == R.drawable.can_speed) {
			canActivity.switchFragment(SouEast_Speed_Fragment.class.getName());
		}
		if(imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if(imageID == R.drawable.can_panorama) {
			handle360Video(true);
			sendStringCmd("8B0105");//进全景就是默认的2D全景
		}
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// // TODO Auto-generated method stub
		switch (pData[0]) {
			case 0x20:
				if((pData[3] & 0xff) == 1){
					handleSWCPress(pData[2] & 0xFF);
				}else if((pData[3] & 0xff) == 2){
					handleSWCContinuePress();
				}else{
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x21:
				if ((pData[2] & 0xFF) != 0x08 && (pData[2] & 0xFF) != 0x09
						&& (pData[2] & 0xFF) != 0x16 && (pData[2] & 0xFF) != 0x17) {
					if ((pData[3] & 0xff) == 1) {
						handlePanelPress(pData[2] & 0xFF);
					} else if ((pData[3] & 0xff) == 2) {
						handleSWCContinuePress();
					} else {
						handleSWCRelease(mCurrentSWCKeyCode);
					}
				}else{//处理旋钮值
					handleKnob(pData);
				}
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
			case 0x25:
				ReadTpmsInfo(pData, size);
				break;
			case 0x28:
				readAirInfo(pData);
				break;
			case 0x29:
				ReadAngleInfo(pData, size);
				break;
			case 0x30:
				ReadVersionInfo(pData, size);
				break;
			case 0x32://时间和语言
				ReadLanguageInfo(pData);
				break;
			case 0x33://油耗及里程
				ReadOilInfo(pData);
				break;
			case 0x34://汽车设置状态
				readSettingInfo(pData);
				break;
			case 0x035://360全景状态
				read360Info(pData);
				break;
			case 0x40://设置项状态
				ReadSettingInfo(pData);
				break;
			case 0x41:// 车速
				ReadSpeedInfo(pData);
				break;
		}
		NotifyUI(mCanbusData, 0);

		return false;
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		if(AccOn == 1){
			byte[] requestData = new byte[3];
			requestData[0] = (byte) 0x90;
			requestData[1] = 0x02;
			requestData[2] = 0x24;
			sendCmdToCan(requestData, requestData.length);
		}
	}

	private void ReadOilInfo(byte[] pData){
		mCanbusData.m_bAvgOil = ((pData[2] & 0xff) * 256 + (pData[3] & 0xff))*0.1f;
		mCanbusData.m_bMileAge = (pData[4] & 0xff) * 256 + (pData[5] & 0xff);
		mCanbusData.m_bCandriveDistance = (pData[6] & 0xff) * 256 + (pData[7] & 0xff);
//		mCanbusData.m_bInnAge = (pData[8] & 0xff) * 256 * 256 + (pData[9] & 0xff) * 256 + (pData[10] & 0xff);
		mCanbusData.m_bInnAge = (pData[8] & 0xff);
		Log.e(TAG, "avgOil:"+mCanbusData.m_bAvgOil + "  InnAge:"+mCanbusData.m_bInnAge+"  Candrive:"+mCanbusData.m_bCandriveDistance+"  mileAge:"+mCanbusData.m_bMileAge);

		mCanbusData.m_bNextMaintenance = Util.get2byteToInt(pData[11],pData[12]);
		mCanbusData.m_bBatteryVolt = pData[13]&0xFF;
		if(pData[14] == 0x00) {
			mCanbusData.m_bTyreRid = R.string.hw_tire_bar_normal;
		}else{
			mCanbusData.m_bTyreRid = R.string.hw_tire_bar_err;
		}

		mCanbusData.setRefreshType(CanBaseData.CanOilType);
	}

	private void ReadSettingInfo(byte[] pData){
		mCanbusData.LeftAndRightVideo = pData[3] & 0xff;

		mCanbusData.itemData[mCanbusData.AssistTurnToCapture][6]  = Util.getData(pData[2], 7);
		mCanbusData.itemData[mCanbusData.AssistTurnToLight][6]    = Util.getData(pData[2], 6);
		mCanbusData.itemData[mCanbusData.BlindSpotWarning][6]     = Util.getData(pData[2], 5);
		mCanbusData.itemData[mCanbusData.DisplayWhenReversing][6] = Util.getData(pData[2], 4);
		mCanbusData.itemData[mCanbusData.CloseWindowWhenRaining][6] = Util.getData(pData[2], 3);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
	}

	private void ReadSpeedInfo(byte[] pData) {
		mCanbusData.speed = pData[2] & 0xff;
		mCanbusData.setRefreshType(CanBaseData.CanSpeedType);
		NotifyUI(mCanbusData, pData[0]);
	}

	private void ReadLanguageInfo(byte[] pData) {
		mCanbusData.m_bLanguage = pData[4];
		mCanbusData.itemData[0][6] = pData[4];
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
	}

	private void ReadTpmsInfo(byte[] pData, int size) {
		mCanbusData.m_bFrontLeftPress  = (pData[2] & 0xFF)*256 + (pData[3] & 0xFF);
		mCanbusData.m_bFrontRightPress = (pData[4] & 0xFF)*256 + (pData[5] & 0xFF);
		mCanbusData.m_bRearLeftPress   = (pData[6] & 0xFF)*256 + (pData[7] & 0xFF);
		mCanbusData.m_bRearRightPress  = (pData[8] & 0xFF)*256 + (pData[9] & 0xFF);

		Log.e(TAG, "mCanbusData.m_bFLpres::"+mCanbusData.m_bFrontLeftPress);

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, pData[0]);
	}

	private void handleKnob(byte[] pData) {
		if ((pData[2] & 0xFF) == 0x09) {
			for (int i = 0; i < (pData[3] & 0xFF); i++) {
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN);
			}
		} else if ((pData[2] & 0xFF) == 0x08) {
			for (int i = 0; i < (pData[3] & 0xFF); i++) {
				PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP);
			}
		}
		else if ((pData[2] & 0xFF) == 0x16) {
			for (int i = 0; i < (pData[3] & 0xFF); i++) {
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			}
		}else if ((pData[2] & 0xFF) == 0x17) {
			for (int i = 0; i < (pData[3] & 0xFF); i++) {
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			}
		}

	}

	private void ReadFrontRadarInfo(byte[] pData, int size) {

		if(pData[2] == 0xff){
			mRadarVedioView.mFrontLeft = 8;
			mRadarView.mFrontLeft = 8;
		}else{
			mRadarVedioView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
			mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}

		if(pData[3] == 0xff){
			mRadarVedioView.mFrontMidLeft = 8;
			mRadarView.mFrontMidLeft = 8;
		}else{
			mRadarVedioView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
			mRadarView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
		}
		if(pData[4] == 0xff){
			mRadarVedioView.mFrontMidRight = 8;
			mRadarView.mFrontMidRight = 8;
		}else{
			mRadarVedioView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
			mRadarView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
		}
		if(pData[5] == 0xff){
			mRadarVedioView.mFrontRight = 8;
			mRadarView.mFrontRight = 8;
		}else{
			mRadarVedioView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
			mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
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

	private void ReadRearRadarInfo(byte[] pData, int size) {

		if(pData[2] == 0xff){
			mRadarVedioView.mRearLeft = 8;
			mRadarView.mRearLeft = 8;
		}else{
			mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
			mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
		}

		if(pData[3] == 0xff){
			mRadarVedioView.mRearMidLeft = 8;
			mRadarView.mRearMidLeft = 8;
		}else{
			mRadarVedioView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
			mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
		}
		if(pData[4] == 0xff){
			mRadarVedioView.mRearMidRight = 8;
			mRadarView.mRearMidRight = 8;
		}else{
			mRadarVedioView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
			mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
		}
		if(pData[5] == 0xff){
			mRadarVedioView.mRearRight = 8;
			mRadarView.mRearRight = 8;
		}else{
			mRadarVedioView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
			mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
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

	private int GetRadarLevel(int data, int max) {

		int level = 0;

		if(max == 3){
			if(data == 0){
				level = 8;
			}else if(data == 1){
				level = 7;
			}else if(data == 2){
				level = 4;
			}
		}else{
			if(data == 1){
				level = 7;
			}else if(data == 2){
				level = 5;
			}else if(data == 3){
				level = 3;
			}else if(data == 4){
				level = 1;
			}else{
				level = 8;
			}
		}

		return level;
	}

	private void ReadAngleInfo(byte[] pData, int size) {

		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((pData[2] & 0xFF)<<8) + (pData[3] & 0xFF));
//		short tmpdata = 100;
		if (tmpdata > 0) {
			direction = 1;
			eps = (int) ((tmpdata * 54.0) / 0x226);
		} else {
			direction = -1;
			eps = (int) ((-tmpdata * 54.0) / 0x226);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	private int preCarDoor = 0;

	private void ReadDoorInfo(byte[] pData, int size) {
		if (Util.getData(pData[2], 2, 7) != preCarDoor) {
			mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
			mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);
			mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
			mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
			mDoorView.mRear = Util.getData(pData[2], 3, 3);
			mDoorView.mFront = Util.getData(pData[2], 2, 2);
			preCarDoor = Util.getData(pData[2], 2, 7);

			int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
					+ mDoorView.mFrontLeft + mDoorView.mFrontRight
					+ mDoorView.mRearLeft + mDoorView.mRearRight;
			Log.e(TAG, "nIsHasOneOpen:" + nIsHasOneOpen);
			if (nIsHasOneOpen == 0) {
				mDoorView.HideMsg();
			} else {
				mDoorView.RefreshWithoutTimeout();
			}
		}

		mCanbusData.driver_belt = Util.getData(pData[3], 4, 4);
		mCanbusData.passenger_belt = Util.getData(pData[3], 3, 3);
		mCanbusData.setRefreshType(CanBaseData.CanSpeedType);
		NotifyUI(mCanbusData, pData[0]);
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	public void handlePanelPress(int keycode) {
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
			case 0x01:
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x02:
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			//欧迪协议增多的：
			case 0x0A://F1
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0B://F2
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0C://F3
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0D://F4
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0E://S1
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0F://S2
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x10://S3
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x11://S4
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x12://S5
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x13:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x14:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x18:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
		}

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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x0B:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x21:// F1
				break;
			case 0x22:// F2
				break;
			case 0x23:// F3
				break;
			case 0x24:// F4
				break;
			case 0x25:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x26:// help
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;

		}

	}

	public void handleSWCRelease(int keycode) {

		Log.e(TAG, "handleSWCRelease");
		if(mCurrentSWCKeyCode == 0){
			return;
		}
		if(!mbSWCLongPress){
			if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER){
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			}else{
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

		isoString = isoString.substring(2, size);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);

	}

	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_SouEast();
		}
		return mCanbusData;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		SendData(canBusMediaInfo, 0, 0);
	}

	public void TimeChangCallBack() {
		//begin add by xyg
		if(languageCountry == null){
			languageCountry = Locale.getDefault().getCountry();
		}else if(!Locale.getDefault().getCountry().equals(languageCountry)){
			//语言切换了
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
			languageCountry = Locale.getDefault().getCountry();
		}
		//end add by xyg
		Time t = new Time();
		t.setToNow();
		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
		}
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		switch (wParam) {
			case canBusSendTimeSetData:
				byte[] pData = new byte[5];
				pData[0] = (byte) 0x82;
				pData[1] = (byte) 0x03;
				Time t = new Time();
				t.setToNow();

				pData[2] = (byte) t.hour; // // 0-23
				pData[3] = (byte) t.minute;
				if(Locale.getDefault().getLanguage().equals("zh")){
					if(Locale.getDefault().getCountry().equals("CN")){//简体
						pData[4] = 0x00;
					}else{//其他TW，HK都是繁体
						pData[4] = 0x01;
					}
				}else{//其他非中文都视为英文，协议仅支持中英文
					pData[4] = 0x02;
				}
				sendCmdToCan(pData, pData.length);

				break;
		}
		return super.SendData(wParam, lParamH, lParamL);

	}


	@Override
	public void RequestData() {
		byte[] pData = new byte[3];
		pData[0] = (byte) 0x90;
		pData[1] = 0x02;
		pData[2] = 0x22;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x23;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x24;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x25;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x29;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x30;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x32;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x33;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x40;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x41;
		sendCmdToCan(pData, pData.length);
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub

	}

	//
	@Override
	public void NaviInfoChange(Intent intent) {
		super.NaviInfoChange(intent);
		//仅15-17DX7带导航信息
		if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_NORTHEAST) return;
		//
		int type = intent.getIntExtra("KEY_TYPE", 0);
		if(type != 10001){//非引导信息不解析
			return;
		}
		//导航类型
		int naviType = intent.getIntExtra(GuideInfoExtraKey.TYPE,0);
		//当前导航路段剩余距离（到一个点的距离）
		int nextPotDistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS,0);
		//转向图标编号
		int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
		//车辆指南针方向，正北顺时针转角度数，自己算方向
		int direction = intent.getIntExtra(GuideInfoExtraKey.CAR_DIRECTION, 0);
		byte[] data = new byte[8];
		data[0] = (byte) 0xC9;
		data[1] = 0x06;
		data[2]= (byte) naviType;
		data[3] = getDirection(direction);
		data[4] = (byte) (nextPotDistance&0xff);
		data[5] = (byte) ((byte) (nextPotDistance>>16)&0xffff);
		data[6]= (byte) ((byte) (nextPotDistance>>8)&0x00ffffff);
		data[7]= getIcon(naviIcon);
		sendCmdToCan(data, data.length);
	}
	private byte getDirection(int direction){
		byte result = 0x00;
		//根据正北顺时针角度划分方位
		if((direction>=0 && direction <30) || direction>=300 ){
			result = 0x01;//北
		}else if(direction>=30 && direction <60){
			result = 0x02;//东北
		}else if(direction>=60 && direction <120){
			result = 0x03;//东
		}else if(direction>=120 && direction <150){
			result = 0x04;// 东南
		}else if(direction>=150 && direction <210){
			result = 0x05;// 南
		}else if(direction>=210 && direction <240){
			result = 0x06;// 西南
		}else if(direction>=240 && direction <300){
			result = 0x07;// 西
		}else if(direction>=300 && direction <330){
			result = 0x08;// 西北
		}
		return result;
	}
	private byte getIcon(int icon){
		byte rIcon = 0;
		switch(icon){
			case GuideInfoExtraKey.ICON_GO_STRAIGHT_LINE:
				rIcon = 1;
				break;
			case GuideInfoExtraKey.ICON_LEFT_FRONT:
				rIcon = 4;
				break;
			case GuideInfoExtraKey.ICON_RIGHT_FRONT:
				rIcon = 5;
				break;
			case GuideInfoExtraKey.ICON_TURN_LEFT:
				rIcon = 2;
				break;
			case GuideInfoExtraKey.ICON_TURN_RIGHT:
				rIcon = 3;
				break;
			case GuideInfoExtraKey.ICON_LEFT_REAR:
				rIcon = 8;
				break;
			case GuideInfoExtraKey.ICON_RIGHT_REAR:
				rIcon =9;
				break;
			case GuideInfoExtraKey.ICON_LEFT_TURN_AROUNT://左转掉头
				rIcon=6;
				break;
			case GuideInfoExtraKey.ICON_TURN_AROUND_RIGHT://右转掉头
				rIcon = 7;
				break;
		}
		return rIcon;
	}

	//空调相关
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

	private void readAirInfo(byte[] pData){
		air_obj.dual(Util.getData(pData[2],6));
		if(Util.getData(pData[2],5) == 1) {
			air_obj.ACMax(2);
		}else{
			air_obj.ACMax(0);
		}
		air_obj.autoMode(Util.getData(pData[2],4));
		air_obj.AC(Util.getData(pData[2],3));
		if(Util.getData(pData[2],2) == 1) {
			air_obj.cycleMode(1);
		}else{
			air_obj.cycleMode(2);
		}
		air_obj.maxFront(Util.getData(pData[2],1));
		air_obj.rearDisFog(Util.getData(pData[2],0));
		air_obj.windLevel(pData[3]);
		switch(pData[4]){
			case 0x01:
				air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
				break;
			case 0x02:
				air_obj.windMode(MyContants.WM_DOWN);
				break;
			case 0x03:
				air_obj.windMode(MyContants.WM_UP_DOWN);
				break;
			default:
				air_obj.windMode(MyContants.WM_NULL);
				break;
		}
		if(pData[5] == 0x00){
			air_obj.setLeftTemp("LO");
		}else if(pData[5] == 0x1F){
			air_obj.setLeftTemp("HI");
		}else if(pData[5]>=0x01 && pData[5]<=0x1D){
			air_obj.setLeftTemp((pData[5]*0.5f + 17.5f) + "℃");
		}else{
			air_obj.setLeftTemp("--");
		}
		if(pData[6] == 0x00){
			air_obj.setRightTemp("LO");
		}else if(pData[6] == 0x1F){
			air_obj.setRightTemp("HI");
		}else if(pData[6]>=0x01 && pData[6]<=0x1D){
			air_obj.setRightTemp((pData[6]*0.5f + 17.5f) + "℃");
		}else{
			air_obj.setRightTemp("--");
		}
		if (CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		byte[] data = new  byte[4];
		data[0] = (byte) 0x8A;
		data[1] = 0x02;
		switch(v.getId()){
			case R.id.air_set_air_off_on:
				data[2] = 0x01;
				break;
			case R.id.air_set_left_t_dec:
				data[2] = 0x02;
				break;
			case R.id.air_set_left_t_add:
				data[2] = 0x03;
				break;
			case R.id.air_set_right_t_dec:
				data[2] = 0x04;
				break;
			case R.id.air_set_right_t_add:
				data[2] = 0x05;
				break;
			case R.id.air_set_fan_dec:
				data[2] = 0x06;
				break;
			case R.id.air_set_fan_add:
				data[2] = 0x07;
				break;
			case R.id.air_set_max_front:
				data[2] = 0x08;
				break;
			case R.id.air_set_back_heat:
				data[2] = 0x09;
				break;
			case R.id.air_set_auto:
				data[2] = 0x0A;
				break;
			case R.id.air_set_ac:
				data[2] = 0x0B;
				break;
			case R.id.air_set_ac_max:
				data[2] = 0x0C;
				break;
			case R.id.air_set_cycle_btn:
				data[2] = 0x0D;
				break;
			case R.id.air_set_wind_mode:
				data[2] = 0x0E;
				break;
		}
		if (event.getAction() == MotionEvent.ACTION_DOWN) {
			data[3] = 0x01;
			sendCmdToCan(data, data.length);
		}
		if (event.getAction() == MotionEvent.ACTION_UP) {
			data[3] = 0x00;
			sendCmdToCan(data, data.length);
		}
		return super.callBackOnTouch(v, event);
	}

	//中控设置
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}
	ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
	IMenuItem menuSetting_one =new MenuItem();

	ISettingItem itemStaticLine = new SettingItem();
	ISettingItem itemDynamicLine = new SettingItem();
	ISettingItem itemRainCloseWindow = new SettingItem();
	ISettingItem itemSideViewTurningSupport = new SettingItem();
	ISettingItem itemTurningSupportLamp = new SettingItem();
	ISettingItem itemHBA_AutoHighLowBeam = new SettingItem();
	ISettingItem itemAEB_AutoBrake = new SettingItem();
	ISettingItem itemTSP_RoadTrafficIcon = new SettingItem();

	private void initSetting(){
		itemStaticLine.setItemTitle(getStr(R.string.static_support_line));
		String[][] str1 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020100", "83020101"}
		};
		itemStaticLine.setItemDialogStr(str1);

		itemDynamicLine.setItemTitle(getStr(R.string.dynamic_locus_line));
		String[][] str2 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020200", "83020201"}
		};
		itemDynamicLine.setItemDialogStr(str2);

		itemRainCloseWindow.setItemTitle(getStr(R.string.rain_close_window));
		String[][] str3 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020300", "83020301"}
		};
		itemRainCloseWindow.setItemDialogStr(str3);

		itemSideViewTurningSupport.setItemTitle(getStr(R.string.sideciew_turn_support));
		String[][] str4 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020400", "83020401"}
		};
		itemSideViewTurningSupport.setItemDialogStr(str4);

		itemTurningSupportLamp.setItemTitle(getStr(R.string.turn_support_lamp));
		String[][] str5 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020500", "83020501"}
		};
		itemTurningSupportLamp.setItemDialogStr(str5);

		itemHBA_AutoHighLowBeam.setItemTitle(getStr(R.string.hba_auto_high_low_beam));
		String[][] str6 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020600", "83020601"}
		};
		itemHBA_AutoHighLowBeam.setItemDialogStr(str6);

		itemAEB_AutoBrake.setItemTitle(getStr(R.string.aeb_auto_brake));
		String[][] str7 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020700", "83020701"}
		};
		itemAEB_AutoBrake.setItemDialogStr(str7);

		itemTSP_RoadTrafficIcon.setItemTitle(getStr(R.string.tsp_traffic_icon_recognization));
		String[][] str8 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"83020800", "83020801"}
		};
		itemTSP_RoadTrafficIcon.setItemDialogStr(str8);
		//列表清空
		settingList_one.clear();
		//列表一
		settingList_one = addToSettingItem(settingList_one, itemStaticLine);
		settingList_one = addToSettingItem(settingList_one, itemDynamicLine);
		settingList_one = addToSettingItem(settingList_one, itemRainCloseWindow);
		settingList_one = addToSettingItem(settingList_one, itemSideViewTurningSupport);
		settingList_one = addToSettingItem(settingList_one, itemTurningSupportLamp);
		settingList_one = addToSettingItem(settingList_one, itemHBA_AutoHighLowBeam);
		settingList_one = addToSettingItem(settingList_one, itemAEB_AutoBrake);
		settingList_one = addToSettingItem(settingList_one, itemTSP_RoadTrafficIcon);
		//
		menuSetting_one.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
		menuSetting_one.setSettingItem(settingList_one);
		allMenu = addToMenu(allMenu, menuSetting_one);
	}

	private void readSettingInfo(byte[] pData){
		itemStaticLine.setItemIndex(Util.getData(pData[2],7));
		itemDynamicLine.setItemIndex(Util.getData(pData[2],6));
		itemRainCloseWindow.setItemIndex(Util.getData(pData[2],5));
		itemSideViewTurningSupport.setItemIndex(Util.getData(pData[2],4));
		itemTurningSupportLamp.setItemIndex(Util.getData(pData[2],3));
		itemHBA_AutoHighLowBeam.setItemIndex(Util.getData(pData[2],2));
		itemAEB_AutoBrake.setItemIndex(Util.getData(pData[2],1));
		itemTSP_RoadTrafficIcon.setItemIndex(Util.getData(pData[2],0));
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	//360相关
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;
	private boolean isFront,isRear,isLeft,isRight,is2D,is3D;//初始默认false

	private void init360Buttons(){
		if(layout_360_ctrl == null) {
			layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
		}
		FrameLayout.LayoutParams container =
				(FrameLayout.LayoutParams) layout_360_ctrl.getLayoutParams();
		container.leftMargin = 3;
		layout_360_ctrl.setLayoutParams(container);
		LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(80,60);
		lp.topMargin = 25;
		if(CanApp.getCanBusType() != AutoCanBusType.eCBT_OD_SOUTHEAST) {
			//DX7主机自加退出全景，DX5有退出全景
			ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(
					R.id.camera_close);
			camera_close.setVisibility(View.VISIBLE);
		}
		//前景
		Button btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_front);
		btnTemp.setBackgroundResource(isFront?R.drawable.p360_front_p:R.drawable.p360_front_n);
		btnTemp.setText("");
		btnTemp.setLayoutParams(lp);
		//后景
		btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_rear);
		btnTemp.setBackgroundResource(isRear?R.drawable.p360_rear_p:R.drawable.p360_rear_n);
		btnTemp.setText("");
		btnTemp.setLayoutParams(lp);
		//左景
		btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left);
		btnTemp.setBackgroundResource(isLeft?R.drawable.p360_left_p:R.drawable.p360_left_n);
		btnTemp.setText("");
		btnTemp.setLayoutParams(lp);
		//右景
		btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_right);
		btnTemp.setBackgroundResource(isRight?R.drawable.p360_right_p:R.drawable.p360_right_n);
		btnTemp.setText("");
		btnTemp.setLayoutParams(lp);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST) {
			//DX5 退出全景
			btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left_right);
			btnTemp.setBackgroundResource(R.drawable.p360_return);
			btnTemp.setText("");
			btnTemp.setLayoutParams(lp);
			layout_360_ctrl.findViewById(R.id.crtl_360_vision_set).setVisibility(View.GONE);
		}else{
			//DX7 2D全景
			btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left_right);
			btnTemp.setBackgroundResource(is2D ? R.drawable.p360_2d_p : R.drawable.p360_2d_n);
			btnTemp.setText("");
			btnTemp.setLayoutParams(lp);
			//DX7 3D全景
			btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_vision_set);
			btnTemp.setBackgroundResource(is3D ? R.drawable.p360_3d_p : R.drawable.p360_3d_n);
			btnTemp.setText("");
			btnTemp.setLayoutParams(lp);
		}
		layout_360_ctrl.setVisibility(View.VISIBLE);
	}

	//全景界面点击事件响应
	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.crtl_360_front:
					sendStringCmd("8B0101");
					break;
				case R.id.crtl_360_rear:
					sendStringCmd("8B0102");
					break;
				case R.id.crtl_360_left:
					sendStringCmd("8B0103");
					break;
				case R.id.crtl_360_right:
					sendStringCmd("8B0104");
					break;
				case R.id.crtl_360_left_right:
					if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST) {
						//DX5 退出
						sendStringCmd("8B0100");
						handle360Video(false);
					}else {
						//DX7 2D
						sendStringCmd("8B0105");
					}
					break;
				case R.id.camera_change:
					break;
				case R.id.crtl_360_vision_set://3D
					sendStringCmd("8B0106");
					break;
				case R.id.ctrl_360_serven:
					break;
				case R.id.quanjing_autoview:
					break;
				case R.id.camera_close://退出全景
					sendStringCmd("8B0100");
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
	//全景界面触摸显示延时
	private static final int VIEW_UPDATE = 1;
	private static final int DISMISS_ICON = 2;
	private static final int SHOW_ICON = 3;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case VIEW_UPDATE:
				if(layout_360_ctrl != null) {
					Button btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_front);
					btnTemp.setBackgroundResource(isFront?R.drawable.p360_front_p:R.drawable.p360_front_n);
					btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_rear);
					btnTemp.setBackgroundResource(isRear?R.drawable.p360_rear_p:R.drawable.p360_rear_n);
					btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left);
					btnTemp.setBackgroundResource(isLeft?R.drawable.p360_left_p:R.drawable.p360_left_n);
					btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_right);
					btnTemp.setBackgroundResource(isRight?R.drawable.p360_right_p:R.drawable.p360_right_n);
					if(CanApp.getCanBusType() != AutoCanBusType.eCBT_OD_SOUTHEAST) {
						//非DX5
						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_left_right);
						btnTemp.setBackgroundResource(
								is2D ? R.drawable.p360_2d_p : R.drawable.p360_2d_n);
						btnTemp = (Button) layout_360_ctrl.findViewById(R.id.crtl_360_vision_set);
						btnTemp.setBackgroundResource(
								is3D ? R.drawable.p360_3d_p : R.drawable.p360_3d_n);
					}
				}
				break;
			case DISMISS_ICON:
				if(layout_360_ctrl == null) {
					layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				}
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SOUTHEAST) {
					//DX5
					layout_360_ctrl.setVisibility(View.GONE);
				}
				ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				break;
			case SHOW_ICON:
				init360Buttons();
				break;
		}
	}

	//读360全景状态
	private void read360Info(byte[] pData){
		//状态重新赋值
		isFront = (pData[2] == 0x01);
		isRear = (pData[2] == 0x02);
		isLeft = (pData[2] == 0x03);
		isRight = (pData[2] == 0x04);
		is2D = (pData[2] == 0x05);
		is3D = (pData[2] == 0x06);
		if(pData[2] == 0x00){//退出全景
			handle360Video(false);
		}else {
			//需要刷新UI
			mHandler.sendEmptyMessage(VIEW_UPDATE);
		}
	}

	@Override
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key) {
			case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
				sendStringCmd("CA021001");
				break;
			case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
				sendStringCmd("CA021000");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
				sendStringCmd("CA020D01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
				sendStringCmd("CA020D00");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
				sendStringCmd("CA020C01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
				sendStringCmd("CA020C00");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
				sendStringCmd("CA020F01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
				sendStringCmd("CA020F00");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
				sendStringCmd("CA020E01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
				sendStringCmd("CA020E00");
				break;
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("CA020B01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("CA020B00");
				break;
			case VoiceCtrlContants.AIR_OPEN_AIR:
				sendStringCmd("CA022000");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR:
				sendStringCmd("CA022000");
				break;
			case VoiceCtrlContants.AIR_OPEN_AC:
				sendStringCmd("CA022201");
				break;
			case VoiceCtrlContants.AIR_CLOSE_AC:
				sendStringCmd("CA022200");
				break;
			case VoiceCtrlContants.AIR_FAN_ADD:
				sendStringCmd("CA022301");
				break;
			case VoiceCtrlContants.AIR_FAN_DEC:
				sendStringCmd("CA022300");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
				sendStringCmd("CA022901");
				break;
			case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
				sendStringCmd("CA022900");
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
				break;
			case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
				break;
			case VoiceCtrlContants.AIR_OPEN_AUTO:
				break;
			case VoiceCtrlContants.AIR_CLOSE_AUTO:
				break;
			case VoiceCtrlContants.AIR_INNER_CYCLE:
				sendStringCmd("CA022801");
				break;
			case VoiceCtrlContants.AIR_OUT_CYCLE:
				sendStringCmd("CA022800");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
				sendStringCmd("CA022101");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
				sendStringCmd("CA022100");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
				break;
			case VoiceCtrlContants.AIR_OPEN_DUAL:
				break;
			case VoiceCtrlContants.AIR_CLOSE_DUAL:
				break;
			case VoiceCtrlContants.AIR_PALL_WIND_MODE:
				sendStringCmd("CA022401");
				break;
			case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
				sendStringCmd("CA022501");
				break;
			case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
				sendStringCmd("CA022501");
				break;
			case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
				break;
			case VoiceCtrlContants.AIR_CLOSE_AIR_REAR:
				break;
			case VoiceCtrlContants.AIR_OPEN_AIR_REAR:
				break;
			case VoiceCtrlContants.AIR_FAN_DEC_REAR:
				break;
			case VoiceCtrlContants.AIR_FAN_ADD_REAR:
				break;
			case VoiceCtrlContants.AIR_TEMP_DEC_REAR:
				break;
			case VoiceCtrlContants.AIR_TEMP_ADD_REAR:
				break;


		}
	}


}
