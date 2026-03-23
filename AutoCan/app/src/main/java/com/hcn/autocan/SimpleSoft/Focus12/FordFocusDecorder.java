package com.hcn.autocan.SimpleSoft.Focus12;

import java.io.UnsupportedEncodingException;

import android.content.Context;
import android.content.Intent;
import android.os.Message;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.R;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

public class FordFocusDecorder extends CanDataBaseDecorder {
	int[][] mFocusMenuItemData = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_park_n, R.string.FordActivePark },
			{ R.drawable.can_info, R.string.main_carinfo } };
	CanbusData_Focus mData_Focus = null;

	private FocusWaringView mWarningView = null;
	private FrontRadarWindow mFrontRadarView = null;

	public final int UPDATE_ACTIVE_PARK = 0x01;
	public final int HIDE_ACTIVE_PARK_MSGBOX = 0x02;
	public final int HIDE_ACTIVE_PARK = 0x03;

	private IAir air_obj;
	protected CanAirWindowDisp mAirView = null;

	public FordFocusDecorder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		mData_Focus = new CanbusData_Focus();
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mWarningView = new FocusWaringView(mContext, R.layout.ford_warn,
				mData_Focus);

		air_obj = new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte[] data = new byte[4];
		data[0] = (byte) 0x90;
		data[1] = (byte) 0x02;
		data[2] = (byte) 0x24;
		data[3] = (byte) 0x00;
		sendCmdToCan(data, data.length);
		data[2] = (byte) 0x27;
		sendCmdToCan(data, data.length);
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mData_Focus != null) {
			return mData_Focus;
		} else {
			mData_Focus = new CanbusData_Focus();
			return mData_Focus;
		}
	}

	private byte[] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch (pData[0]) {
		case 0x14:
			if (pData[2] != 0) {//Focus3  min:0xB2  max:0xFF
				handleCanIlluminPWM(((pData[2] & 0xFF)-0xB2) * 100 /(0xFF-0xB2));
			}
			break;
		case 0x20:
			if (pData[3] == 0x01) {
				handleSWCPress(pData[2] & 0xFF);
			} else if (pData[3] == 0x02) {// 连续按键有效
				handleSWCContinuePress();
			} else {// 释放按键
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x21:
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr = pData;
			break;
		case 0x22:
			ReadRearRadarInfo(pData, size);
			break;
		case 0x23:
			ReadFrontRadarInfo(pData, size);
			break;
		case 0x24:
			ReadGeneralInfo(pData, size);
			break;
		case 0x27:
			ReadLanguageInfo(pData, size);
			break;
		case 0x28:
			ReadActiveParkInfo(pData, size);
			break;
		case 0x2A:
			ReadWarningInfo(pData, size);
			break;
		case 0x30:
			ReadVersionInfo(pData, size);
			break;
		case 0x35://轨迹数据需要特殊的协议盒，从OBD取数据
			ReadAngleInfo(pData, size);
			break;
		}
		return false;
	}

	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = 0;
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch (keycode) {
			case 0x01:// 音量长按500MS
				mCurrentSWCKeyCode = K_VOLUME_INC;
				PerformSWCKey(K_VOLUME_INC);
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
				break;
			case 0x02:
				mCurrentSWCKeyCode = K_VOLUME_DEC;
				PerformSWCKey(K_VOLUME_DEC);
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
				break;
			case 0x03:// >> HangUp
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = K_NEXT;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				} else {
					mCurrentSWCKeyCode = K_HANGDOWN;
				}
				break;
			case 0x04:// << Answer
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = K_BT;
				} else {
					mCurrentSWCKeyCode = K_PREV;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}
				break;
			case 0x05:
				mCurrentSWCKeyCode = K_BT;
				break;
			case 0x06:
				mCurrentSWCKeyCode = K_MUTE;
				break;
			case 0x07:
				mCurrentSWCKeyCode = K_SOURCE;
				break;
			case 0x0E:
				mCurrentSWCKeyCode = K_UP;
				break;
			case 0x0F:
				mCurrentSWCKeyCode = K_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x10:
				mCurrentSWCKeyCode = K_LEFT;
				break;
			case 0x11:
				mCurrentSWCKeyCode = K_RIGHT;
				break;
			case 0x12:
				mCurrentSWCKeyCode = K_ENTER;
				break;
			case 0x20:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_0;
				break;
			case 0x21:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
				break;
			case 0x22:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
				break;
			case 0x23:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
				break;
			case 0x24:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
				break;
			case 0x25:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
				break;
			case 0x26:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
				break;
			case 0x27:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_7;
				break;
			case 0x28:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_8;
				break;
			case 0x29:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_9;
				break;
			case 0x2A://*
				break;
			case 0x2B://#
				break;
			case 0x33:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x34:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x35:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x36:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x37:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x38://SOUND
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x39:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x3D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
				break;
			case 0x3F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x48:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x49:
				mCurrentSWCKeyCode = K_LEFT;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x4A:
				mCurrentSWCKeyCode = K_RIGHT;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x4B:
				mCurrentSWCKeyCode = K_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x4C:
				mCurrentSWCKeyCode = K_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x52:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x53:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x54:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x56://TA
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x57:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x59:
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x5A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x5B://DISPLAY
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x5C://左
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x5D://左中
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x5E://右中
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x5F://右
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x6F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x86:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {
		// TODO Auto-generated method stub
		if (mbSWCLongPress) {
			mbSWCLongPress = false;
			mHandler.removeMessages(SWC_LONG_PRESS);
			return;
		}
		mHandler.removeMessages(SWC_LONG_PRESS);

		if (keycode != 0x00 && keycode != K_POWER// Power只处理长按
				&& keycode != K_VOLUME_INC// Vol只处理按下和长按
				&& keycode != K_VOLUME_DEC) {
			PerformSWCKey(keycode);
		}

		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		if (msg.what == UPDATE_ACTIVE_PARK) {
			if (mbackCarStatus == START) {
				mHandler.removeMessages(HIDE_ACTIVE_PARK_MSGBOX);
				switch (mData_Focus.mActiveParkStatus) {
				case 0x01:
					mRadarVedioView.UpdateFordActivePark(true, 0x00, 0x00,
							R.string.FordActiveParkStatus1, 0x00);
					mHandler.sendEmptyMessage(HIDE_ACTIVE_PARK);
					break;
				case 0x02:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus2);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				case 0x03:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus3);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				case 0x04:
					mRadarVedioView.UpdateFordActivePark(true, 0x00,
							R.drawable.ford_right,
							R.string.FordActiveParkStatus4, 0x00);
					break;
				case 0x05:
					mRadarVedioView.UpdateFordActivePark(true,
							R.drawable.ford_left, 0x00,
							R.string.FordActiveParkStatus4, 0x00);
					break;
				case 0x06:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus6);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				case 0x07:
				case 0x09:
				case 0x08:
				case 0x0A:
					mRadarVedioView.UpdateFordActivePark(true,
							R.drawable.ford_up, 0x00,
							R.string.FordActiveParkStatus7, 0x00);
					
					break;
				case 0x0B:
				case 0x0C:
					mRadarVedioView.UpdateFordActivePark(true,
							R.drawable.ford_stop, 0x00,
							R.string.FordActiveParkStatusB, 0x00);
					break;
				case 0x0D:
				case 0x0E:
					mRadarVedioView.UpdateFordActivePark(true,
							R.drawable.ford_r, 0x00,
							R.string.FordActiveParkStatusD, 0x00);
					break;
				case 0x0F:
				case 0x11:
				case 0x10:
				case 0x12:
					mRadarVedioView.UpdateFordActivePark(true,
							R.drawable.ford_down, 0x00,
							R.string.FordActiveParkStatusF, 0x00);
					break;
				case 0x13:
				case 0x14:
					mRadarVedioView.UpdateFordActivePark(true,
							R.drawable.ford_stop, 0x00,
							R.string.FordActiveParkStatus13, 0x00);
					break;
				case 0x15:
				case 0x16:
				case 0x23:
				case 0x24:
					mRadarVedioView.UpdateFordActivePark(true,
							R.drawable.ford_up, 0x00,
							R.string.FordActiveParkStatus13, 0x00);
					break;
				case 0x17:
				case 0x18:
					mRadarVedioView.UpdateFordActivePark(true,
							R.drawable.ford_stop, 0x00,
							R.string.FordActiveParkStatusF, 0x00);
					break;
				case 0x19:
				case 0x25:
				case 0x1A:
				case 0x26:
					mRadarVedioView.UpdateFordActivePark(true,
							R.drawable.ford_down, 0x00,
							R.string.FordActiveParkStatusF, 0x00);
					break;
				case 0x1B:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus1B);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				case 0x1C:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus1C);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				case 0x1D:
				case 0x27:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus1D);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				case 0x1E:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus1E);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				case 0x1F:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus1F);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				case 0x20:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus20);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				case 0x21:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus21);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				case 0x22:
					mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1,
							R.string.FordActiveParkStatus22);
					mHandler.sendEmptyMessageDelayed(HIDE_ACTIVE_PARK_MSGBOX,
							5000);
					break;
				default:
					break;
				}
			}
		} else if (msg.what == HIDE_ACTIVE_PARK_MSGBOX) {
			mRadarVedioView.UpdateFordActivePark(true, -1, -1, -1, -1);
		} else if (msg.what == HIDE_ACTIVE_PARK) {
			mRadarVedioView.UpdateFordActivePark(false, -1, -1, -1, -1);
		}
	}

	private void ReadAirInfo(byte[] pData, int size) {

		air_obj.airPower(Util.getData(pData[2], 7));
		air_obj.AC(Util.getData(pData[2], 6));
		if( Util.getData(pData[2], 5) == 1){
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}
		air_obj.SmallAuto(Util.getData(pData[2], 3));
		air_obj.dual(Util.getData(pData[2], 2));
		air_obj.frontDisFog(Util.getData(pData[2], 1));

		air_obj.windMode(dealWindMode(Util.getData(pData[3],5,7)));
		int mDisplayReq = Util.getData(pData[3], 4);
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3], 0, 3));

		int mUnit = Util.getData(pData[6], 6);
		mData_Focus.itemData[mData_Focus.TempUnit][6]= mUnit;

		int mLeftTemperature = (pData[4] & 0xFF);
		if ( mLeftTemperature == 0x00) {
			air_obj.setLeftTemp("LO");
		} else if (mLeftTemperature == 0x7F) {
			air_obj.setLeftTemp("HI");
		} else if( mLeftTemperature >= 0x1F &&  mLeftTemperature <= 0x3B){
			if(mUnit == 1){
				air_obj.setLeftTemp( (mLeftTemperature * 0.5f ) + getStr(R.string.Centigrade));
			}else {
				air_obj.setLeftTemp( mLeftTemperature + getStr(R.string.Fahrenheit));
			}
		}else{
			air_obj.setLeftTemp("--");
		}

		int mRightTemperature = (pData[5] & 0xFF);
		if (mRightTemperature == 0x00) {
			mRightTemperature = 0x00;// LO
		} else if (mRightTemperature == 0x7F) {
			mRightTemperature = 0xFF;// HI
		} else if( mRightTemperature >= 0x1F && mRightTemperature <= 0x3B){
			if(mUnit == 1){
				air_obj.setRightTemp( (mRightTemperature * 0.5f ) + getStr(R.string.Centigrade));
			}else {
				air_obj.setRightTemp( mRightTemperature + getStr(R.string.Fahrenheit));
			}
		}else{
			air_obj.setRightTemp("--");
		}
		air_obj.ACMax(Util.getData(pData[6], 2));
		
		int temp = 0;
		if (pData[7] < 0) {
			temp = -(0xFF - (pData[7] & 0xFF) + 1);
		} else {
			temp = pData[7];
		}

		if (temp>=-40 && temp<=86) {
			if (mUnit == 0) {
				mData_Focus.outdoortemp = String.format("%d", temp)
						+ mServiceContext.getString(R.string.Centigrade);
			} else {
				mData_Focus.outdoortemp = Util.UnitCtoF(temp)
						+ mServiceContext.getString(R.string.Fahrenheit);
			}
		}

		if ( mDisplayReq != 0) {
			if ((air_obj.getPowerFlag() == 1
					|| air_obj.getWind_level() > 0)
					&& CanApp.air_show) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}
		mData_Focus.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mData_Focus, pData[0]);
	}

	private int dealWindMode(int data) 	{
		switch(data) {
			case 0:
			default:
				return MyContants.WM_NULL;
			case 1:
				return MyContants.WM_DOWN;
			case 2:
				return MyContants.WM_PARALLEL;
			case 3:
				return MyContants.WM_PARALLEL_DOWN;
			case 4:
				return MyContants.WM_UP;
			case 5:
				return MyContants.WM_UP_DOWN;
			case 6:
				return MyContants.WM_UP_PARALLEL;
			case 7:
				return MyContants.WM_UP_PARALLEL_DOWN;
		}
	}

	private void ReadFrontRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mFrontLeft = GetRadarLevel(pData[2]);
		mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[3]);
		mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[4]);
		mRadarVedioView.mFrontRight = GetRadarLevel(pData[5]);
		mRadarVedioView.mFrontRightWide = GetRadarLevel(pData[6]);
		mRadarVedioView.mFrontLeftWide = GetRadarLevel(pData[7]);

		mFrontRadarView.mFrontLeft = GetRadarLevel(pData[2]);
		mFrontRadarView.mFrontMidLeft = GetRadarLevel(pData[3]);
		mFrontRadarView.mFrontMidRight = GetRadarLevel(pData[4]);
		mFrontRadarView.mFrontRight = GetRadarLevel(pData[5]);
		mFrontRadarView.mFrontRightWide = GetRadarLevel(pData[6]);
		mFrontRadarView.mFrontLeftWide= GetRadarLevel(pData[7]);
		if (mbackCarStatus == START) {
			if (mRadarVedioView.getShow()) {
				mRadarVedioView.RefreshUpdata();
			}
		} else {
			if ((pData[2] + pData[3] + pData[4] + pData[5] + pData[6]
					+ pData[7] > 0)
					|| mFrontRadarView.mRearLeft != 8
					|| mFrontRadarView.mRearMidLeft != 8
					|| mFrontRadarView.mRearMidRight != 8
					|| mFrontRadarView.mRearRight != 8) {
				mFrontRadarView.Refresh();
			} else {
				mFrontRadarView.HideMsg();
			}
		}
	}

	private void ReadRearRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mRearLeft = GetRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight = GetRadarLevel(pData[4]);
		mRadarVedioView.mRearRight = GetRadarLevel(pData[5]);

		mFrontRadarView.mRearLeft = GetRadarLevel(pData[2]);
		mFrontRadarView.mRearMidLeft = GetRadarLevel(pData[3]);
		mFrontRadarView.mRearMidRight = GetRadarLevel(pData[4]);
		mFrontRadarView.mRearRight = GetRadarLevel(pData[5]);

		if (mbackCarStatus == START) {
			if (mRadarVedioView.getShow()) {
				mRadarVedioView.RefreshUpdata();
			}
		} else {
			if ((pData[2] + pData[3] + pData[4] + pData[5] > 0)
					|| mFrontRadarView.mFrontLeft != 8
					|| mFrontRadarView.mFrontMidLeft != 8
					|| mFrontRadarView.mFrontMidRight != 8
					|| mFrontRadarView.mFrontRight != 8
					|| mFrontRadarView.mFrontLeftWide != 8
					|| mFrontRadarView.mFrontRightWide != 8) {
				mFrontRadarView.Refresh();
			} else {
				mFrontRadarView.HideMsg();
			}

		}
	}

	/**
	 * 
	 * @param data
	 * @return 8不显示 7最近 1最远
	 */
	private int GetRadarLevel(int data) {
		int radarLevel = 8;
		if (data == 0x01) {
			radarLevel = 0x07;
		} else if (data >= 0x02 && data <= 0x07) {
			radarLevel = 0x06;
		} else if (data >= 0x08 && data <= 0x0D) {
			radarLevel = 0x05;
		} else if (data >= 0x0E && data <= 0x13) {
			radarLevel = 0x04;
		} else if (data >= 0x14 && data <= 0x19) {
			radarLevel = 0x03;
		} else if (data >= 0x1A && data <= 0x1F) {
			radarLevel = 0x02;
		}

		return radarLevel;
	}

	@Override
	public void beforeBack() {
		// TODO Auto-generated method stub
		super.beforeBack();
		if (mFrontRadarView.getShow()) {
			mFrontRadarView.HideMsg();
		}
		mHandler.sendEmptyMessage(HIDE_ACTIVE_PARK);
	}

	private void ReadGeneralInfo(byte[] pData, int size) {
		if(mDoorView.mFrontRight!=Util.getData(pData[2], 7)
				||mDoorView.mFrontLeft!=Util.getData(pData[2], 6)
				||mDoorView.mRearRight!=Util.getData(pData[2], 5)
				||mDoorView.mRearLeft!=Util.getData(pData[2], 4)
				||mDoorView.mRear!=Util.getData(pData[2], 3)){
			mDoorView.mFrontRight = Util.getData(pData[2], 7);
			mDoorView.mFrontLeft = Util.getData(pData[2], 6);
			mDoorView.mRearRight = Util.getData(pData[2], 5);
			mDoorView.mRearLeft = Util.getData(pData[2], 4);
			mDoorView.mRear = Util.getData(pData[2], 3);
			int nIsHasOneOpen = mDoorView.mRear + mDoorView.mFrontLeft
					+ mDoorView.mFrontRight + mDoorView.mRearLeft
					+ mDoorView.mRearRight;
			if (nIsHasOneOpen > 0) {
				mDoorView.Refresh();
			} else {
				mDoorView.HideMsg();
			}
		}
		mData_Focus.mAnticipation = (short) Util.getData(pData[5], 0, 2);
		mData_Focus.mSpeed = (short) Util.getData(pData[5], 3, 5);
		mData_Focus.mEngineNotHot = (short) Util.getData(pData[6], 0, 6);
		if (mData_Focus.mEngineNotHot > 100) {
			mData_Focus.mEngineNotHot = 100;
		}
		if (Util.getData(pData[6], 7) == 0x01) {
			mData_Focus.isShowEngineNotHot = true;
		} else {
			mData_Focus.isShowEngineNotHot = false;
		}
		mData_Focus.itemData[mData_Focus.TractionControlSystem][6] = Util
				.getData(pData[4], 0);
		mData_Focus.itemData[mData_Focus.Corneringlight][6] = Util.getData(
				pData[4], 1);
		mData_Focus.itemData[mData_Focus.Informationtone][6] = Util.getData(
				pData[4], 2);
		mData_Focus.itemData[mData_Focus.WarningTone][6] = Util.getData(
				pData[4], 3);
		mData_Focus.itemData[mData_Focus.WarningToneMode][6] = Util.getData(
				pData[4], 4, 6);
		mData_Focus.itemData[mData_Focus.DistanceUnit][6] = Util.getData(
				pData[4], 7);

		if (Util.getData(pData[5], 6) == 0x01) {// 胎压标定成功

		}

		mData_Focus.itemData[mData_Focus.Brightness][6] = Util.getData(
				pData[5], 7);
		mData_Focus.itemData[mData_Focus.RainSensor][6] = Util.getData(
				pData[7], 0);
		mData_Focus.itemData[mData_Focus.InteriorLight][6] = Util.getData(
				pData[7], 1);
		mData_Focus.itemData[mData_Focus.ParkLockCtrl][6] = Util.getData(
				pData[7], 2);
		mData_Focus.itemData[mData_Focus.HillStartAssist][6] = Util.getData(
				pData[7], 3);
		mData_Focus.itemData[mData_Focus.EnhancedParkingAid][6] = Util.getData(
				pData[7], 5);
		mData_Focus.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mData_Focus, pData[0]);
	}

	private void ReadLanguageInfo(byte[] pData, int size) {
		if (pData[2] >= 0x02) {
			mData_Focus.itemData[mData_Focus.Language][6] = (pData[2] & 0xFF) - 2;
			mData_Focus.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mData_Focus, pData[0]);
		}
	}

	private void ReadActiveParkInfo(byte[] pData, int size) {
		if (mData_Focus.mActiveParkOpen != Util.getData(pData[2], 0)) {
			mData_Focus.mActiveParkOpen = (short) Util.getData(pData[2], 0);
			if (mData_Focus.mActiveParkOpen == 0x01 && mbackCarStatus == STOP) {
				if (mServiceContext != null) {
					Intent intent = new Intent(mServiceContext,
							CanActivity.class);
					intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					intent.putExtra("ToFragment",
							FocusActiveParkFragment.class.getName());
					mServiceContext.startActivity(intent);
				}
			}
		}

		mData_Focus.mActiveParkStatus = (short) (pData[3] & 0xFF);
		mData_Focus.setRefreshType(CanBaseData.CanSetUIType2);
		NotifyUI(mData_Focus, pData[0]);
		if (mbackCarStatus == START) {
			if (mData_Focus.mActiveParkOpen == 0x01) {
				mHandler.sendEmptyMessage(UPDATE_ACTIVE_PARK);
			}else {
				mHandler.sendEmptyMessage(HIDE_ACTIVE_PARK);
			}
		}
		
	}

	private void ReadWarningInfo(byte[] pData, int size) {
		boolean isDataChange = false;
		boolean isNoWarning = true;// 没有警告信息
		for (int i = 0; i < mData_Focus.mWarnArray.length; i++) {
			if (mData_Focus.mWarnArray[i] != pData[i + 2]) {
				isDataChange = true;
				mData_Focus.mWarnArray[i] = pData[i + 2];
			}
			if (pData[i + 2] != 0) {
				isNoWarning = false;
			}
		}
		if (isDataChange && !isNoWarning) {
			mWarningView.Refresh();
		}
		if (isNoWarning) {
			System.arraycopy(mData_Focus.mWarnArray, 0,
					mData_Focus.mWarnArrayBackUp, 0,
					mData_Focus.mWarnArray.length);
			if (mWarningView.getShow()) {
				mWarningView.HideMsg();
			}
		}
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
		mData_Focus.CanVersion = isoString;
		mData_Focus.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mData_Focus, pData[0]);
	}

	private void ReadAngleInfo(byte[] pData, int size) {
		int eps = 0;
		int direction = 1;
		short tmpdata = (short) ((pData[2] & 0xFF) + ((pData[3] & 0xFF) << 8));
		if (tmpdata > 0) {
			direction = -1;
			eps = tmpdata / 200;
		} else {
			direction = 1;
			eps = -(tmpdata / 200);
		}
		if (eps > 54) {
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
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

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		return mFocusMenuItemData;
	}

	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		// TODO Auto-generated method stub
		byte[] candata = null;
		switch (wParam) {
		case canBusSendSetData: {
			byte[] req_data = new byte[4];
			req_data[0] = (byte) 0xC6;
			req_data[1] = (byte) 0x02;
			req_data[2] = (byte) lParamH;
			req_data[3] = (byte) lParamL;
			candata = req_data;
		}
			break;
		}
		if (candata != null) {
			sendCmdToCan(candata, candata.length);
		}
		return false;
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null) return;
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(FocusSettingFragment.class.getName());
		} else if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(FocusInfoFragment.class.getName());
		} else if (imageID == R.drawable.can_park_n) {
			canActivity.switchFragment(FocusActiveParkFragment.class.getName());
		}
	}
}
