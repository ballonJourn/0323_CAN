package com.hcn.autocan.raise.Mazda;

import android.content.Context;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * 睿志诚_新马自达
 * @author xieyuguang
 * 睿志诚_新马自达_串口通信协议V1.03.007.pdf
 */
public class RaiseMazdaCX5Decoder extends CanDataBaseDecorder{

    Mazda_CanbusData mCanbusData = null;
	
	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_cd, R.string.main_carcd },
            { R.drawable.can_oil, R.string.main_canoil },
	};

	int[][] Menu20Mazda3 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
//			{ R.drawable.can_cd, R.string.main_carcd },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_car_pc, R.string.hw_bk_carpc },
	};

	int[][] Menu_CX4 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_cd, R.string.main_carcd },
			{ R.drawable.can_oil, R.string.main_canoil },
	};

	int[][] Menu20Atenza = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_cd, R.string.main_carcd },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_car_pc, R.string.hw_bk_carpc },
	};
	int[][] Menu20Atenza360 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_cd, R.string.main_carcd },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_car_pc, R.string.hw_bk_carpc },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
	};

	int[][] Menu20CX30 = {
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_oil, R.string.main_canoil },
			{ R.drawable.can_car_pc, R.string.hw_bk_carpc },
	};

	public RaiseMazdaCX5Decoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
		mRadarVedioView.SetRadarDisplay(0, true);

		mDoorView = new CanDoorWindow(R.layout.door_layout);

		if(mCanbusData == null)
			mCanbusData = new Mazda_CanbusData();
		initSetting();
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_20Atenza
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_20Atenza_HI){
			initMaintenance();
		}
		initEQ();

		front_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		front_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		bk_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		//360全景 一键切换视频
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_20Atenza_HI
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_XC
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20Mazda3
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX30
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX9){
			mRadarVedioView.setRadarOnClick(new MyRadarOnClick());
			mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent event) {
					switch (event.getAction()) {
						case MotionEvent.ACTION_DOWN:
							if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_20Atenza_HI ){
								layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
								ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
								camera_close.setVisibility(View.VISIBLE);
								imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
								imgv.setVisibility(View.VISIBLE);
//							layout_360_ctrl.setVisibility(View.VISIBLE);
								mHandler.removeMessages(DISMISS_ICON);
								mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
							}
							break;
						case MotionEvent.ACTION_MOVE:
							break;
						case MotionEvent.ACTION_UP:
							//发送坐标，原车分辨率1280x720
							if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_XC
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20Mazda3
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX30
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX9){
								int mX = (int) (event.getX() / 1024.0 * 1280.0);
								int mY = (int) (event.getY() / 600.0 * 720.0);
								byte[] data = new byte[6];
								data[0] = (byte) 0x25;
								data[1] = 0x04;
								data[2] = (byte) (mX >> 8);
								data[3] = (byte) (mX & 0x0F);
								data[4] = (byte) (mY >> 8);
								data[5] = (byte) (mY & 0x0F);
								sendCmdToCan(data, data.length);
							}
							break;
					}
				}
			});
		}
	}

	@Override
	public void RequestData() {
		byte[] car_data = new byte[3];
		car_data[0] = (byte) 0x90;
		car_data[1] = 0x02;
		car_data[2] = 0x7F;
		sendCmdToCan(car_data,car_data.length);
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if(mCanbusData == null)
			mCanbusData = new Mazda_CanbusData();
		return mCanbusData;
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if (Utility.getSystemProperty("persist.sys.radiotype", "0").equals(
				"1")) {
			//512屏蔽 CD
			Menu[3][0] = 0;
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20Mazda3) {
			return Menu20Mazda3;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX4){
			return  Menu_CX4;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_20Atenza){
			return  Menu20Atenza;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_20Atenza_HI){
			return  Menu20Atenza360;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX30|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX9){
			return  Menu20CX30;
		}else{
			return Menu;
		}
	}
	
	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		// TODO Auto-generated method stub
		if (canActivity == null) {
            return;
        }
		if (imageID == R.drawable.can_setting){
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if( imageID == R.drawable.can_info){
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		if( imageID == R.drawable.can_eq){
			canActivity.switchFragment(UIEQFragment.class.getName());
		}
		if( imageID == R.drawable.can_cd){
			canActivity.switchFragment(RaiseMazdaCDFragment.class.getName());
		}
        if( imageID == R.drawable.can_oil){
            byte[] oilRequest = new byte[3];
            oilRequest[0] = (byte) 0x90;
            oilRequest[1] = 0x02;
            oilRequest[2] = 0x50;
            sendCmdToCan(oilRequest,oilRequest.length);
			canActivity.switchFragment(RaiseMazdaOilFragment.class.getName());
        }
		if (imageID == R.drawable.can_tpms) {
			TpmsFragment.hasBK = false;
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
		if (imageID == R.drawable.can_car_pc) {
			canActivity.switchFragment(RZC_Mazda_CarPCFragment.class.getName());
		}
		if(imageID == R.drawable.can_panorama) {
			handle360Video(true);
		}
	}
	
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0]&0xFF){
		case 0x21:
			readSWCInfo(pData, size);
			break;
		case 0x22:
			readPanelInfo(pData, size);
			break;
		case 0x23:
			readRadarInfo(pData,size);
			break;
		case 0x24:
			readFrontRadar(pData);
			break;
		case 0x26:
		case 0x27:
			readTPMSInfo(pData);
			break;
		case 0x30:
			readCarPCInfo(pData);
			break;
		case 0x31:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_20Atenza_HI
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_20Atenza) {
				readMaintenance(pData);
			}
			break;
		case 0x28:
			readDoorInfo(pData, size);
			readCarInfo(pData);
			break;
		case 0x29:
			readAngleInfo(pData, size);
			break;
		case 0x40:
		case 0x41:
		case 0x74:
			//HUD设置,中控设置，安全设置
            readSettingInfo(pData);
			break;
		case 0x50:
		case 0x51:
            //油耗
		    readOilInfo(pData);
		    break;
		case 0x52:
			//i-stop
            readCarInfo(pData);
			break;
		case 0x60:
		case 0x61:
		case 0x62:
		case 0x63:
			//CD
			readCDInfo(pData, size);
			break;
		case 0x7F:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case 0x70:
		case 0x71:
			//原车EQ
			readEQInfo(pData);
			break;
		case 0x72:
		case 0x73:
			//原车收音
			break;
		}
		return false;
	}
	
	private int prekeycode = 0x00;
	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
		if (keycode == prekeycode)
			return;// SWC 没有release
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
		case 0x03://seek right
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x04://seek left
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x05:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x09:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		case 0x10:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20Mazda3
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX30|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX9){
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}
			}else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			}
			break;
		case 0x11:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x12:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x13:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x14:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x15:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
					BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x17://tune +
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			break;
		case 0x18://tune -
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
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
		if (keycode == OpandoraKeyIndex.KEY_POWER)
			keycode = OpandoraKeyIndex.KEY_MUTE;
		if (keycode != 0x00) {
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
			case OpandoraKeyIndex.KEY_MUTE:	//长按power
				PerformSWCKey(OpandoraKeyIndex.KEY_POWER,
						CallbackConstant.KeyStatus.KeyLongPress);
				break;
			default:
				break;
		}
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

	
	//methods
	private void readSWCInfo(byte[] pData, int size){
		if(pData[3] == 0x01){
            handleSWCPress(pData[2] & 0xFF);
        }else if(pData[3] == 0x00){
            handleSWCRelease(mCurrentSWCKeyCode);
            prekeycode = 0x00;
        }
	}
	
	private void readPanelInfo(byte[] pData, int size){
		//处理旋钮
		if(pData[2] == 0x02){
			goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
		}else if(pData[2] == 0x03){
			goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
		}else if(pData[2] == 0x09){
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_UP);
		}else if(pData[2] == 0x0A){
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_DOWN);
		}else if(pData[2] == 0x0B){
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_UP);
		}else if(pData[2] == 0x0C){
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_DOWN);
		}else if(pData[2] == 0x0D){
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_UP);
		}else if(pData[2] == 0x0E){
			goToOffset(pData[3], OpandoraKeyIndex.KEY_SEEK_DOWN);
		}
		//
		if(pData[3] != 0x00){
			handlePanelPress(pData[2] & 0xFF);
		}else if(pData[3] == 0x00){
			handleSWCRelease(mCurrentSWCKeyCode);
			prekeycode = 0x00;
		}
	}
	
	private void handlePanelPress(int keycode) {
		// TODO Auto-generated method stub
		if (keycode == prekeycode)
			return;// SWC 没有release
		prekeycode = keycode;

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
		case 0x01:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x05:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x06://seek left
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x07:
			Util.startFileManager(mServiceContext);
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x0F:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x10:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x11:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		}
	}

	private void readRadarInfo(byte[] pData, int size){
		mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
		mRadarVedioView.mRearRight = getRadarLevel(pData[5]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	private void readFrontRadar(byte[] pData){
		mRadarVedioView.mFrontLeft = getRadarLevel((pData[2]));
		mRadarVedioView.mFrontMidLeft = getRadarLevel((pData[3]));
		mRadarVedioView.mFrontMidRight = getRadarLevel((pData[4]));
		mRadarVedioView.mFrontRight = getRadarLevel((pData[5]));

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}

	private int getRadarLevel(int data) {
		int result = 8;
		if (data == 1) {
			result = 7;
		} else if (data == 2) {
			result = 5;
		} else if (data == 3) {
			result = 3;
		} else if (data == 4) {
			result = 1;
		}
		return result;
	}

	// 车门数据有变化才刷新
	int old_door_data;
	private void readDoorInfo(byte[] pData, int size) {
		mDoorView.mFront = Util.getData(pData[2], 2);
		mDoorView.mRear = Util.getData(pData[2], 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[2], 2, 7))
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = Util.getData(pData[2], 2, 7);
	}

	private void readAngleInfo(byte[] pData, int size){
		int eps = 0;
		int direction = 0;
		eps = Util.get2byteToInt(pData[2], pData[3]);
		if (Util.getData(pData[2], 7) == 0) {//正数 右
			direction = -1;
			eps = eps/10;
		} else {
			direction = 1;
			eps = (65536 - eps)/10;
		}
		if(eps > 54)
			eps = 54;
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	//设置项
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	ArrayList<ISettingItem> settingList_0x40 = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_0x40 = new MenuItem();
	ArrayList<ISettingItem> settingList_0x41 = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_0x41 = new MenuItem();
	ArrayList<ISettingItem> settingList_0x74 = new ArrayList<ISettingItem>();
	IMenuItem menuSetting_0x74 = new MenuItem();

	//复位信息
	ISettingItem itemResetLock = null;
	ISettingItem itemResetTurn = null;
	ISettingItem itemResetLight = null;
	ISettingItem itemResetOil = null;

	ISettingItem itemHudHigh = new SettingItem();
	ISettingItem itemHudAccurate = new SettingItem();
	ISettingItem itemHudBright = new SettingItem();
	ISettingItem itemHudRotation = new SettingItem();
	ISettingItem itemHudControlBright = new SettingItem();
	ISettingItem itemHudActiveDD = new SettingItem();
	ISettingItem itemHuReset = new SettingItem();
	ISettingItem itemHudLift = new SettingItem();
	//
    ISettingItem safeSCBS = new SettingItem();//低速刹车辅助系统
    ISettingItem safeRVMV = new SettingItem();//后方车辆监视音量
	ISettingItem safeSCBS_distance = new SettingItem();//低速刹车辅助系统_警告距离
    ISettingItem safeSCBS_volume = new SettingItem();//低速刹车辅助系统_音量
    ISettingItem safeDRSS_display = new SettingItem();//车距识别支持系统 显示模式
    ISettingItem safeDRSS_distance = new SettingItem();//车距识别支持系统 警告距离
	ISettingItem safeDRSS_reset = new SettingItem();//车距识别支持系统 重设
    ISettingItem safeSBS_SCBS_display = new SettingItem();
    ISettingItem safeSBS_SCBS_distance = new SettingItem();
    ISettingItem safeSBS_SCBS_volume = new SettingItem();
	ISettingItem safeSBS_SCBS_reset = new SettingItem();
    ISettingItem safeBSMS_setting = new SettingItem();//盲点检测系统设定
    ISettingItem safeBSMS_volume = new SettingItem();//盲点检测系统警告音量
    ISettingItem safeLDWS_time = new SettingItem();//车道偏离预警系统计时
    ISettingItem safeLDWS_warn = new SettingItem();//车道偏离预警系统警告
    ISettingItem safeLDWS_voice = new SettingItem();//车道偏离预警系统音效
    ISettingItem safeLDWS_volume = new SettingItem();//车道偏离预警系统音量
	ISettingItem safeLDWS_reset= new SettingItem();
	ISettingItem safeLimitSpeed_display = new SettingItem();//速限显示
    ISettingItem safeLimitSpeed_warn = new SettingItem();//速限警示
    ISettingItem safeLimitSpeed_threshold = new SettingItem();//速限阈值
	ISettingItem safeLimitSpeed_reset = new SettingItem();
    ISettingItem safeLDWS_intervene = new SettingItem();//车道偏离预警系统干预
    ISettingItem safeLDWS_switch= new SettingItem();//车道偏离预警系统
    ISettingItem safeLDWS_shake = new SettingItem();//车道偏离预警系统音效设定
	//
	ISettingItem safeDSS_voice = new SettingItem();//驾驶员辅助系统 提示音
	ISettingItem safeDSS_radar_cruise = new SettingItem();//雷达巡航控制
	ISettingItem safeDSS_reset = new SettingItem();//驾驶员辅助系统 重设
	ISettingItem safePS_display_leading = new SettingItem();//驻车传感器
	ISettingItem safePS_warn_volume = new SettingItem();
	ISettingItem safePS_front_warn_volume = new SettingItem();
	ISettingItem safePS_reset = new SettingItem();
	ISettingItem safeFootStepWarn = new SettingItem();
	ISettingItem safe0B01 = new SettingItem();
	ISettingItem safe0B02 = new SettingItem();
	ISettingItem safe0B03 = new SettingItem();
	ISettingItem safe0B04 = new SettingItem();
	ISettingItem safe0B05 = new SettingItem();
	ISettingItem safe0B06 = new SettingItem();
	ISettingItem safe0B07 = new SettingItem();
	ISettingItem safe0C01 = new SettingItem();//自动显示350ViewMonitor
	ISettingItem safe0C02 = new SettingItem();//动态路线
	ISettingItem safe0C03 = new SettingItem();//前摄像头视图
	ISettingItem safe0D01 = new SettingItem();
	ISettingItem safe0D04 = new SettingItem();
	ISettingItem safe0E01 = new SettingItem();
	ISettingItem safe0E04 = new SettingItem();

	ISettingItem itemAutoLock = new SettingItem();
	ISettingItem itemAutoLockTime = new SettingItem();
	ISettingItem itemUnlockMode = new SettingItem();
	ISettingItem itemNoKeyWarnVolume = new SettingItem();
	ISettingItem itemLeaveLock = new SettingItem();
	ISettingItem item3timesTurnLight = new SettingItem();
	ISettingItem itemTurningVolume = new SettingItem();
	ISettingItem itemDoorOpenCarlightOff = new SettingItem();
	ISettingItem itemDoorCloceCarlightOff = new SettingItem();
	ISettingItem itemCarlightReminder = new SettingItem();
	ISettingItem itemFrontLightSystem = new SettingItem();
	ISettingItem itemBeamOffTimer = new SettingItem();
	ISettingItem itemAutoBeamOn = new SettingItem();
	ISettingItem itemSensorRainBrush = new SettingItem();
	ISettingItem itemLanguage = new SettingItem();
	ISettingItem itemBlindAreaWarnVolume = new SettingItem();
	ISettingItem itemSyncAverageTripA = new SettingItem();
	ISettingItem itemLeaveHomeLight = new SettingItem();
	ISettingItem itemComeHomeLight = new SettingItem();
	ISettingItem itemDistanceUnit = new SettingItem();
	ISettingItem itemTempretureUnit = new SettingItem();
	ISettingItem itemHighBeamControl = new SettingItem();
	ISettingItem itemDaylight = new SettingItem();
	ISettingItem itemEnvironmentLight = new SettingItem();

	//20款马三 0x16-0x1B
	ISettingItem itemRearWindowDisfog = new SettingItem();
	ISettingItem itemFuelTankCapAutoLockTime = new SettingItem();
	ISettingItem itemRearviewMirrorAutoFold = new SettingItem();
	ISettingItem itemCarWarningVolume = new SettingItem();
	ISettingItem itemCustomizedDisplay = new SettingItem();
	ISettingItem itemRestoreFactorySettings = new SettingItem();

	//仅CX-30
	ISettingItem itemEletricRearDoor = new SettingItem();

	ISettingItem itemEQVoiceInfo = new SettingItem();
	String[][] strEQVoice =
			{{getStr(R.string.hw_gm_close), getStr(R.string.str_original_car_am),
			getStr(R.string.str_original_car_fm),getStr(R.string.od_car_DVD),
			getStr(R.string.main_carcd),getStr(R.string.od_car_AUX)}
					, {"A1020400", "A1020401", "A1020402"
					, "A1020403", "A1020404", "A1020405"}};

	String controlBright[][] =
			{{getStr(R.string.bnr_ford_brightness_1), getStr(R.string.bnr_ford_brightness_0)}
					, {"84020200", "84020201"}};
	String activeDD[][] =
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"84020600", "84020601"}};
	String hud_reset[][] =
			{{""}, {"84020700"}};

	String SCBS[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"A403010100", "A403010200"}};
    String RVMV[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_high)}
                    , {"A403020100", "A403020200", "A403020300"}};
    String SCBS_distance[][]=
            {{getStr(R.string.further), getStr(R.string.medium_rank), getStr(R.string.nearer)}
                    , {"A403011100", "A403011200", "A403011300"}};
    String SCBS_volume[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_high)}
                    , {"A403012100", "A403012200", "A403012300"}};
    String DRSS_display[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"A403030101", "A403030102"}};
    String DRSS_distance[][]=
            {{getStr(R.string.further), getStr(R.string.medium_rank), getStr(R.string.nearer)}
                    , {"A403030201", "A403030202", "A403030203"}};
	String DRSS_reset[][]=
			{{getStr(R.string.raise_re_set)}
					, {"A403030301"}};
    String SBS_SCBS_display[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"A403040101", "A403040102"}};
    String SBS_SCBS_distance[][]=
            {{getStr(R.string.further), getStr(R.string.medium_rank), getStr(R.string.nearer)}
                    , {"A403040201", "A403040202", "A403040203"}};
    String SBS_SCBS_volume[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_high)}
                    , {"A403040301", "A403040302", "A403040303"}};
	String SBS_SCBS_reset[][]=
			{{getStr(R.string.raise_re_set)}
					, {"A403040401"}};
    String BSMS_setting[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"A403050101", "A403050102"}};
    String BSMS_volume[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_high)}
                    , {"A403050201", "A403050202", "A403050203"}};
    String LDWS_time[][]=
            {{getStr(R.string.auto_ajust), getStr(R.string.ahead), getStr(R.string.medium), getStr(R.string.delay)}
                    , {"A403060101", "A403060102", "A403060103", "A403060104"}};
    String LDWS_warn[][]=
            {{getStr(R.string.often), getStr(R.string.medium), getStr(R.string.seldom)}
                    , {"A403060201", "A403060202", "A403060203"}};
    String LDWS_voice[][]=
            {{getStr(R.string.bibi), getStr(R.string.longlong)}
                    , {"A403060301", "A403060302"}};
    String LDWS_volume[][]=
			{{getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_mid), getStr(R.string.hw_gm_high)}
					, {"A403060401", "A403060402", "A403060403"}};
	String LDWS_reset[][]=
			{{getStr(R.string.raise_re_set)}
					, {"A403060501"}};
    String speed_limit_display[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"A403070101", "A403070102"}};
    String speed_limit_warn[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.vision), getStr(R.string.voice_vison)}
                    , {"A403070201", "A403070202", "A403070203"}};
    String speed_limit_threshold[][]=
            {{"+0Km/h", "+5Km/h", "+10Km/h"}
                    , {"A403070301", "A403070302", "A403070303"}};
	String speed_limit_reset[][]=
			{{getStr(R.string.raise_re_set)}
					, {"A403070401"}};
    String LDWS_intervene[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"A403060601", "A403060602"}};
    String LDWS_switch[][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"A403060701", "A403060702"}};
    String LDWS_shake[][]=
            {{getStr(R.string.no_shaking), getStr(R.string.shaking)}
                    , {"A403060301", "A403060303"}};

    String AutoLock [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.lock_driving)
					,getStr(R.string.lock_driving_unlock_stall),getStr(R.string.lock_exit_park)
					,getStr(R.string.lock_exit_park_unlock_enter)
					,getStr(R.string.lock_driving_unlock_enter)}
					, {"83020100", "83020101", "83020102", "83020103", "83020104","83020105"}};
	String AutoLockTime [][]=
			{{getStr(R.string.Peugeot_30seconds), getStr(R.string.Peugeot_60seconds),
					getStr(R.string.honda_90seconds)}
					, {"83020200", "83020201", "83020202"}};
	String UnlockMode [][]=
			{{getStr(R.string.once_all_door), getStr(R.string.once_driver_door_twice_all)}
					, {"83020300", "83020301"}};
	String NoKeyWarnVolume [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.Low)
					, getStr(R.string.Middle), getStr(R.string.High)}
					, {"83020400", "83020401", "83020402", "83020403"}};
	String LeaveLock [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"83020500", "83020501"}};
	//
	String _3timesTurnLight [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"83020700", "83020701"}};
	String TurningVolume [][]=
			{{getStr(R.string.Low), getStr(R.string.High),getStr(R.string.Middle)}
					, {"83020800",  "83020801","83020802"}};
	//
	String DoorOpenCarlightOff [][]=
			{{getStr(R.string.JeepPowerDelay10min), getStr(R.string.hw_mzd_conset_0x02_sub01)
				,getStr(R.string.hw_mzd_conset_0x02_sub02)}
					, {"83020A00", "83020A01", "83020A02"}};
	String DoorCloceCarlightOff [][]=
			{{getStr(R.string.Peugeot_7seconds), getStr(R.string.Peugeot_15seconds)
					, getStr(R.string.Peugeot_30seconds), getStr(R.string.Peugeot_60seconds)}
					, {"83020B00", "83020B01", "83020B02", "83020B03"}};
	String CarlightReminder [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.Low), getStr(R.string.High)}
					, {"83020C00", "83020C01", "83020C02"}};
	String FrontLightSystem [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"83020E00", "83020E01"}};
	String BeamOffTimer [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.Peugeot_30seconds)
					, getStr(R.string.Peugeot_60seconds), getStr(R.string.time90s)
					, getStr(R.string.time120s)}
					, {"83020D00", "83020D01", "83020D02"
						, "83020D03", "83020D04"}};
	String AutoBeamOn [][]=
			{{getStr(R.string.dark), getStr(R.string.medium_dark)
					, getStr(R.string.medium), getStr(R.string.medium_bright)
					, getStr(R.string.bright)}
					, {"83020F00", "83020F01", "83020F02"
					, "83020F03", "83020F04"}};
	//
	String SensorRainBrush [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"83021100", "83021101"}};
	String Language [][]=
			{{getStr(R.string.bnr_lang_english_us), getStr(R.string.HDF1_CN),getStr(R.string.French),getStr(R.string.Portuguese),getStr(R.string.raise_language_arabic)
					,getStr(R.string.raise_language_spanish),getStr(R.string.Malaysian),getStr(R.string.tailand),getStr(R.string.Indonesian)
					,getStr(R.string.ChineseTW),getStr(R.string.australia_english),getStr(R.string.bnr_lang_english_uk),getStr(R.string.Spanish)}
					, {"83021200", "83021201", "83021202", "83021203", "83021204", "83021205", "83021206", "83021207", "83021208"
					, "83021209", "8302120A", "8302120B", "8302120C"}};
	String BlindAreaWarnVolume [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.Low), getStr(R.string.High)}
					, {"83021300", "83021301", "83021302"}};
	String SyncAverageTripA [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"83021400", "83021401"}};
	String LeaveHomeLight [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"83028000", "83028001"}};
	String ComeHomeLight [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.Peugeot_30seconds)
					, getStr(R.string.Peugeot_60seconds), getStr(R.string.time90s)
					, getStr(R.string.time120s)}
					, {"83028100", "83028101"
						, "83028102", "83028103"
						, "83028104"}};
	String DistanceUnit [][]=
			{{getStr(R.string.hw_ford_kmile), getStr(R.string.hw_ford_mile)}
					, {"83028200", "83028201"}};
	String TempretureUnit [][]=
			{{getStr(R.string.ras_hanten_temp_c), getStr(R.string.ras_hanten_temp_f)}
					, {"83028300", "83028301"}};
	String HighBeamControl [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"83028400", "83028401"}};
	String Daylight [][]=
			{{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
					, {"83028500", "83028501"}};
	String EnvironmentLight[][] = {
			{getStr(R.string.hw_gm_close),getStr(R.string.dark),
					getStr(R.string.medium),getStr(R.string.bright),},
			{"83028600","83028601","83028602","83028603"}
	};

	//20款马三 设置选项
	String str0x16 [][]={
		{getStr(R.string.auto_close), getStr(R.string.continuation)},
		{"83021600", "83021601"}
	};
	String str0x17 [][]={
			{"0", "30s", "60s", "90s", "120s"},
			{"83021700", "83021701", "83021702", "83021703", "83021704"}
	};
	String str0x18 [][]={
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"83021800", "83021801"}
	};
	String str0x19 [][]={
			{getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
			{"83021900", "83021901", "83021902"}
	};
	String str0x1A [][]={
			{getStr(R.string.type_one), getStr(R.string.type_two), getStr(R.string.hw_gm_close)},
			{"83021A00", "83021A01", "83021A02"}
	};

	String str0x1B [][]={
			{getStr(R.string.raise_re_set)},
			{"83021B00"}
	};

	String str0x1C [][]={
			{getStr(R.string.lock_unlock),getStr(R.string.only_unlock)},
			{"83021C01", "83021C02"},
	};

	String strSafe0x08_1 [][]={
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"A403080101", "A403080102"}
	};
	String strSafe0x08_2 [][]={
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"A403080201", "A403080202"}
	};
	String strSafe0x08_4 [][]={
			{getStr(R.string.raise_re_set)},
			{"A403080401"}
	};
	String strSafe0x09_1 [][]={
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"A403090101", "A403090102"}
	};
	String strSafe0x09_2 [][]={
			{getStr(R.string.High), getStr(R.string.Middle), getStr(R.string.Low), getStr(R.string.hw_gm_close)},
			{"A403090201", "A403090202", "A403090203", "A403090204"}
	};
	String strSafe0x09_3 [][]={
			{getStr(R.string.High), getStr(R.string.Middle), getStr(R.string.Low), getStr(R.string.hw_gm_close)},
			{"A403090301", "A403090302", "A403090303", "A403090304"}
	};
	String strSafe0x09_4 [][]={
			{getStr(R.string.raise_re_set)},
			{"A403090401"}
	};
	String strSafe0x0A [][]={
			{"OFF", "ON"},
			{"A4030A0200", "A4030A0100"}
	};
	String strSafe0x0B01 [][]={
			{"OFF", "ON"},
			{"A4030B0101", "A4030B0102"}
	};
	String strSafe0x0B02 [][]={
			{getStr(R.string.HDF1_OFF), getStr(R.string.vision), getStr(R.string.voice_vison)},
			{"A4030B0201", "A4030B0202","A4030B0203"}
	};
	String strSafe0x0B03 [][]={
			{getStr(R.string.raise_hd_advance), getStr(R.string.kmrRevesinglin2), getStr(R.string.golf_delay)},
			{"A4030B0301", "A4030B0302","A4030B0303"}
	};
	String strSafe0x0B04 [][]={
			{getStr(R.string.raise_re_set)},
			{"A4030B0400"}
	};
	String strSafe0x0B05 [][]={
			{"OFF", "ON"},
			{"A4030B0501", "A4030B0502"}
	};
	String strSafe0x0B06 [][]={
			{getStr(R.string.listening), getStr(R.string.steer_wheel_shaking),getStr(R.string.steer_shaking_listening),},
			{"A4030B0602", "A4030B0601", "A4030B0603"}
	};
	String strSafe0x0B07 [][]={
			{"OFF", "ON"},
			{"A4030B0701", "A4030B0702"}
	};
	String strSafe0x0C01[][]={
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"A4030C0101","A4030C0102"}
	};
	String strSafe0x0C02[][]={
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"A4030C0201","A4030C0202"}
	};
	String strSafe0x0C03[][]={
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"A4030C0301","A4030C0302"}
	};
	String strSafe0x0D01 [][]={
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"A4030D0101","A4030D0102"}
	};
	String strSafe0x0D04 [][]={
			{getStr(R.string.raise_re_set)},
			{"A4030D0400"}
	};
	String strSafe0x0E04 [][]={
			{getStr(R.string.raise_re_set)},
			{"A4030E0400"}
	};
	String strSafe0x0E01 [][]={
			{getStr(R.string.Jeep_early), getStr(R.string.Middle), getStr(R.string.late)},
			{"A4030E0101","A4030E0102","A4030E0103"},
	};

	private void initSetting() {
		if (itemResetLock == null) {
			itemResetLock = new SettingItem();
		}
			Object strResetLock[][] = {{R.string.space},
					{"83020600"}};
			itemResetLock.setItemDialogObject(strResetLock);
			itemResetLock.setItemTitleRid(R.string.str_rzc_lock_reset);
			itemResetLock.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		if (itemResetTurn == null) {
			itemResetTurn = new SettingItem();
		}
		Object strResetTurn[][] = {{R.string.space},
				{"83020900"}};
		itemResetTurn.setItemDialogObject(strResetTurn);
		itemResetTurn.setItemTitleRid(R.string.str_rzc_trun_reset);
		itemResetTurn.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		if (itemResetLight == null) {
			itemResetLight = new SettingItem();
		}
		Object strmResetLight[][] = {{R.string.space},
				{"83021000"}};
		itemResetLight.setItemDialogObject(strmResetLight);
		itemResetLight.setItemTitleRid(R.string.str_rzc_light_reset);
		itemResetLight.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		if (itemResetOil == null) {
			itemResetOil = new SettingItem();
		}
		Object strResetOil[][] = {{R.string.space},
				{"83021500"}};
		itemResetOil.setItemDialogObject(strResetOil);
		itemResetOil.setItemTitleRid(R.string.str_rzc_oil_reset);
		itemResetOil.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		//HUD
		itemHudHigh.setItemTitleRid(R.string.hub_high);
		itemHudHigh.setItemTitle(getStr(R.string.hub_high));
		itemHudHigh.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemHudHigh.setShowValue("0");
		itemHudAccurate.setItemTitleRid(R.string.hub_accurate);
		itemHudAccurate.setItemTitle(getStr(R.string.hub_accurate));
		itemHudAccurate.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemHudAccurate.setShowValue("0");
		itemHudBright.setItemTitleRid(R.string.hub_manual_bright);
		itemHudBright.setItemTitle(getStr(R.string.hub_manual_bright));
		itemHudBright.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemHudBright.setShowValue("0");
		itemHudRotation.setItemTitleRid(R.string.hub_rotation);
		itemHudRotation.setItemTitle(getStr(R.string.hub_rotation));
		itemHudRotation.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemHudRotation.setShowValue("0");
		itemHudControlBright.setItemTitle(getStr(R.string.hub_bright));
		itemHudControlBright.setItemDialogStr(controlBright);
		itemHudActiveDD.setItemTitle(getStr(R.string.hub_active_driving_display));
		itemHudActiveDD.setItemDialogStr(activeDD);
		itemHuReset.setItemTitle(getStr(R.string.hub_reset));
		itemHuReset.setItemDialogStr(hud_reset);
		itemHuReset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		itemHudLift.setItemTitleRid(R.string.hub_lift);
		itemHudLift.setItemTitle(getStr(R.string.hub_lift));
		itemHudLift.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemHudLift.setShowValue("0");
		//Setting
		itemAutoLock.setItemTitle(getStr(R.string.auto_lock_mode_auto_car_lock));
		itemAutoLock.setItemDialogStr(AutoLock);
		itemAutoLockTime.setItemTitle(getStr(R.string.hw_mzd_conset_0x05));
		itemAutoLockTime.setItemDialogStr(AutoLockTime);
		itemUnlockMode.setItemTitle(getStr(R.string.hw_mzd_conset_0x06));
		itemUnlockMode.setItemDialogStr(UnlockMode);
		itemNoKeyWarnVolume.setItemTitle(getStr(R.string.hw_mzd_conset_0x04));
		itemNoKeyWarnVolume.setItemDialogStr(NoKeyWarnVolume);
		itemLeaveLock .setItemTitle(getStr(R.string.hw_mzd_conset_0x03));
		itemLeaveLock .setItemDialogStr(LeaveLock );
		item3timesTurnLight .setItemTitle(getStr(R.string.hw_mzd_conset_0x07));
		item3timesTurnLight .setItemDialogStr(_3timesTurnLight );
		itemTurningVolume .setItemTitle(getStr(R.string.hw_mzd_conset_0x08));
		itemTurningVolume .setItemDialogStr(TurningVolume );
		itemDoorOpenCarlightOff .setItemTitle(getStr(R.string.door_open_light_off));
		itemDoorOpenCarlightOff .setItemDialogStr(DoorOpenCarlightOff );
		itemDoorCloceCarlightOff .setItemTitle(getStr(R.string.door_close_light_off));
		itemDoorCloceCarlightOff .setItemDialogStr(DoorCloceCarlightOff );
		itemCarlightReminder .setItemTitle(getStr(R.string.hw_mzd_conset_0x0C));
		itemCarlightReminder .setItemDialogStr(CarlightReminder );
		itemFrontLightSystem .setItemTitle(getStr(R.string.hw_mzd_conset_0x0D));
		itemFrontLightSystem .setItemDialogStr(FrontLightSystem );
		itemBeamOffTimer .setItemTitle(getStr(R.string.hw_mzd_conset_0x0F));
		itemBeamOffTimer .setItemDialogStr(BeamOffTimer );
		itemAutoBeamOn .setItemTitle(getStr(R.string.hw_mzd_conset_0x0B));
		itemAutoBeamOn .setItemDialogStr(AutoBeamOn );
		itemSensorRainBrush .setItemTitle(getStr(R.string.hw_mzd_conset_0x09));
		itemSensorRainBrush .setItemDialogStr(SensorRainBrush );
		itemLanguage .setItemTitle(getStr(R.string.honda_language));
		itemLanguage .setItemDialogStr(Language );
		itemBlindAreaWarnVolume .setItemTitle(getStr(R.string.blind_area_warn_volume));
		itemBlindAreaWarnVolume .setItemDialogStr(BlindAreaWarnVolume );
		itemSyncAverageTripA .setItemTitle(getStr(R.string.sync_average_tripA));
		itemSyncAverageTripA .setItemDialogStr(SyncAverageTripA );
		itemLeaveHomeLight .setItemTitle(getStr(R.string.leave_home_lighting));
		itemLeaveHomeLight .setItemDialogStr(LeaveHomeLight );
		itemComeHomeLight .setItemTitle(getStr(R.string.return_home_lighting));
		itemComeHomeLight .setItemDialogStr(ComeHomeLight );
		itemDistanceUnit .setItemTitle(getStr(R.string.bnr_gz_distance_unit));
		itemDistanceUnit .setItemDialogStr(DistanceUnit );
		itemTempretureUnit .setItemTitle(getStr(R.string.Peugeot_TempUnit));
		itemTempretureUnit .setItemDialogStr(TempretureUnit );
		itemHighBeamControl .setItemTitle(getStr(R.string.high_beam_control));
		itemHighBeamControl .setItemDialogStr(HighBeamControl );
		itemDaylight .setItemTitle(getStr(R.string.Doblo_DaytimeDrivingLights));
		itemDaylight .setItemDialogStr(Daylight );
		itemEnvironmentLight .setItemTitle(getStr(R.string.Environment_lighting));
		itemEnvironmentLight .setItemDialogStr(EnvironmentLight);
		itemEletricRearDoor.setItemTitle(getStr(R.string.raise_toyota_electric_rear_door));
		itemEletricRearDoor.setItemDialogStr(str0x1C);

        //SafeSet
        safeSCBS.setItemTitle(getStr(R.string.smart_city_brake_support));
        safeSCBS.setItemDialogStr(SCBS);
        safeRVMV.setItemTitle(getStr(R.string.rear_vehicle_monitoring)+getStr(R.string.volume));
        safeRVMV.setItemDialogStr(RVMV);
        safeSCBS_distance.setItemTitle(getStr(R.string.smart_city_brake_support)+getStr(R.string.warning_distance));
        safeSCBS_distance.setItemDialogStr(SCBS_distance);
        safeSCBS_volume.setItemTitle(getStr(R.string.smart_city_brake_support)+getStr(R.string.warning_volume));
        safeSCBS_volume.setItemDialogStr(SCBS_volume);
        safeDRSS_display.setItemTitle(getStr(R.string.distance_recognition_support)+getStr(R.string.display_mode));
        safeDRSS_display.setItemDialogStr(DRSS_display);
        safeDRSS_distance.setItemTitle(getStr(R.string.distance_recognition_support)+getStr(R.string.warning_distance));
        safeDRSS_distance.setItemDialogStr(DRSS_distance);
		safeDRSS_reset.setItemTitle(getStr(R.string.distance_recognition_support)+getStr(R.string.Reset));
		safeDRSS_reset.setItemDialogStr(DRSS_reset);
		safeDRSS_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
        safeSBS_SCBS_display.setItemTitle("SBS/SCBS"+getStr(R.string.display_mode));
        safeSBS_SCBS_display.setItemDialogStr(SBS_SCBS_display);
        safeSBS_SCBS_distance.setItemTitle("SBS/SCBS"+getStr(R.string.warning_distance));
        safeSBS_SCBS_distance.setItemDialogStr(SBS_SCBS_distance);
        safeSBS_SCBS_volume.setItemTitle("SBS/SCBS"+getStr(R.string.warning_volume));
        safeSBS_SCBS_volume.setItemDialogStr(SBS_SCBS_volume);
		safeSBS_SCBS_reset.setItemTitle("SBS/SCBS"+getStr(R.string.Reset));
		safeSBS_SCBS_reset.setItemDialogStr(SBS_SCBS_reset);
		safeSBS_SCBS_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		safeBSMS_setting.setItemTitle(getStr(R.string.blind_spot_monitoring)+getStr(R.string.system_setting));
        safeBSMS_setting.setItemDialogStr(BSMS_setting);
        safeBSMS_volume.setItemTitle(getStr(R.string.blind_spot_monitoring)+getStr(R.string.warning_volume));
        safeBSMS_volume.setItemDialogStr(BSMS_volume);
        safeLDWS_time.setItemTitle(getStr(R.string.lane_departure_warning)+getStr(R.string.count_time));
        safeLDWS_time.setItemDialogStr(LDWS_time);
        safeLDWS_warn.setItemTitle(getStr(R.string.lane_departure_warning)+getStr(R.string.warn));
        safeLDWS_warn.setItemDialogStr(LDWS_warn);
        safeLDWS_voice.setItemTitle(getStr(R.string.lane_departure_warning)+getStr(R.string.voice_setting));
        safeLDWS_voice.setItemDialogStr(LDWS_voice);
        safeLDWS_volume.setItemTitle(getStr(R.string.lane_departure_warning)+getStr(R.string.volume));
        safeLDWS_volume.setItemDialogStr(LDWS_volume);
		safeLDWS_reset.setItemTitle(getStr(R.string.lane_departure_warning)+getStr(R.string.Reset));
		safeLDWS_reset.setItemDialogStr(LDWS_reset);
		safeLDWS_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
        safeLimitSpeed_display.setItemTitle(getStr(R.string.speed_limit_display));
        safeLimitSpeed_display.setItemDialogStr(speed_limit_display);
        safeLimitSpeed_warn.setItemTitle(getStr(R.string.speed_limit_warn));
        safeLimitSpeed_warn.setItemDialogStr(speed_limit_warn);
        safeLimitSpeed_threshold.setItemTitle(getStr(R.string.speed_limit_threshold));
        safeLimitSpeed_threshold.setItemDialogStr(speed_limit_threshold);
		safeLimitSpeed_reset.setItemTitle(getStr(R.string.speed_limit_warn)+getStr(R.string.Reset));
		safeLimitSpeed_reset.setItemDialogStr(speed_limit_reset);
		safeLimitSpeed_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
        safeLDWS_intervene.setItemTitle(getStr(R.string.lane_departure_warning)+getStr(R.string.intervene));
        safeLDWS_intervene.setItemDialogStr(LDWS_intervene);
        safeLDWS_switch.setItemTitle(getStr(R.string.lane_departure_warning));
        safeLDWS_switch.setItemDialogStr(LDWS_switch);
        safeLDWS_shake.setItemTitle(getStr(R.string.lane_departure_warning)+getStr(R.string.shaking));
        safeLDWS_shake.setItemDialogStr(LDWS_shake);
        safeDSS_voice.setItemTitle(getStr(R.string.cruise_tone));
        safeDSS_voice.setItemDialogStr(strSafe0x08_1);
		safeDSS_radar_cruise.setItemTitle(getStr(R.string.radar_cruise_control));
		safeDSS_radar_cruise.setItemDialogStr(strSafe0x08_2);
		safeDSS_reset.setItemTitle(getStr(R.string.driving_assist_system_reset));
		safeDSS_reset.setItemDialogStr(strSafe0x08_4);
		safeDSS_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		safePS_display_leading.setItemTitle(getStr(R.string.parking_sensor_display_lead));
		safePS_display_leading.setItemDialogStr(strSafe0x09_1);
		safePS_warn_volume.setItemTitle(getStr(R.string.rear_parking_sensor_alarm_volume));
		safePS_warn_volume.setItemDialogStr(strSafe0x09_2);
		safePS_front_warn_volume.setItemTitle(getStr(R.string.front_parking_sensor_alarm_volume));
		safePS_front_warn_volume.setItemDialogStr(strSafe0x09_3);
		safePS_reset.setItemTitle(getStr(R.string.parking_sensor_reset));
		safePS_reset.setItemDialogStr(strSafe0x09_4);
		safePS_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		safeFootStepWarn.setItemTitle(getStr(R.string.foot_step_warning));
		safeFootStepWarn.setItemDialogStr(strSafe0x0A);
		safe0B01.setItemTitle(getStr(R.string.str_rear_traffic_warn));
		safe0B01.setItemDialogStr(strSafe0x0B01);
		safe0B02.setItemTitle(getStr(R.string.raise_kia_blind));
		safe0B02.setItemDialogStr(strSafe0x0B02);
		safe0B03.setItemTitle(getStr(R.string.str_warn_timing));
		safe0B03.setItemDialogStr(strSafe0x0B03);
		safe0B04.setItemTitle(getStr(R.string.safe_reset));
		safe0B04.setItemDialogStr(strSafe0x0B04);
		safe0B04.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		safe0B05.setItemTitle(getStr(R.string.front_cross_traffic_alarm));
		safe0B05.setItemDialogStr(strSafe0x0B05);
		safe0B06.setItemTitle(getStr(R.string.alarm_type));
		safe0B06.setItemDialogStr(strSafe0x0B06);
		safe0B07.setItemTitle(getStr(R.string.lane_departure_warning_system));
		safe0B07.setItemDialogStr(strSafe0x0B07);
		safe0C01.setItemTitle(getStr(R.string.auto_show_360view_monitor));
		safe0C01.setItemDialogStr(strSafe0x0C01);
		safe0C02.setItemTitle(getStr(R.string.dynamic_roadmap_360));
		safe0C02.setItemDialogStr(strSafe0x0C02);
		safe0C03.setItemTitle(getStr(R.string.front_camera_view_360));
		safe0C03.setItemDialogStr(strSafe0x0C03);
		safe0D01.setItemTitle(getStr(R.string.lane_departure_avoid_assitance));
		safe0D01.setItemDialogStr(strSafe0x0D01);
		safe0D04.setItemTitle(getStr(R.string.active_security_reset));
		safe0D04.setItemDialogStr(strSafe0x0D04);
		safe0D04.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		safe0E01.setItemTitle(getStr(R.string.warning_set_time));
		safe0E01.setItemDialogStr(strSafe0x0E01);
		safe0E04.setItemTitle(getStr(R.string.accident_avoid_reset));
		safe0E04.setItemDialogStr(strSafe0x0E04);
		safe0E04.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        //20款马三
		itemRearWindowDisfog.setItemTitle(getStr(R.string.rear_window_disfog));
		itemRearWindowDisfog.setItemDialogStr(str0x16);
		itemFuelTankCapAutoLockTime.setItemTitle(getStr(R.string.fuel_tank_cap_auto_lock_time));
		itemFuelTankCapAutoLockTime.setItemDialogStr(str0x17);
		itemRearviewMirrorAutoFold.setItemTitle(getStr(R.string.side_rearview_mirror_auto_fold));
		itemRearviewMirrorAutoFold.setItemDialogStr(str0x18);
		itemCarWarningVolume.setItemTitle(getStr(R.string.car_notification_warning_volume));
		itemCarWarningVolume.setItemDialogStr(str0x19);
		itemCustomizedDisplay.setItemTitle(getStr(R.string.customized_display));
		itemCustomizedDisplay.setItemDialogStr(str0x1A);
		itemRestoreFactorySettings.setItemTitle(getStr(R.string.Restorefactorysettings));
		itemRestoreFactorySettings.setItemDialogStr(str0x1B);
		itemRestoreFactorySettings.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		itemEQVoiceInfo.setItemTitle(getStr(R.string.voice_channel_set));
		itemEQVoiceInfo.setItemDialogStr(strEQVoice);

		settingList_0x40.clear();
		settingList_0x40 = addToSettingItem(settingList_0x40, itemHudHigh);
		settingList_0x40 = addToSettingItem(settingList_0x40, itemHudControlBright);
		settingList_0x40 = addToSettingItem(settingList_0x40, itemHudAccurate);
		settingList_0x40 = addToSettingItem(settingList_0x40, itemHudBright);
		settingList_0x40 = addToSettingItem(settingList_0x40, itemHudRotation);
		settingList_0x40 = addToSettingItem(settingList_0x40, itemHudActiveDD);
		settingList_0x40 = addToSettingItem(settingList_0x40, itemHuReset);
		settingList_0x40 = addToSettingItem(settingList_0x40, itemHudLift);

		settingList_0x41.clear();
		settingList_0x41 = addToSettingItem(settingList_0x41, itemAutoLock);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemAutoLockTime);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemUnlockMode);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemNoKeyWarnVolume);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemLeaveLock);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemResetLock);
		settingList_0x41 = addToSettingItem(settingList_0x41, item3timesTurnLight);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemTurningVolume);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemResetTurn);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemDoorOpenCarlightOff);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemDoorCloceCarlightOff);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemCarlightReminder);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemFrontLightSystem);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemBeamOffTimer);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemAutoBeamOn);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemResetLight);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemSensorRainBrush);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemLanguage);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemBlindAreaWarnVolume);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemRearWindowDisfog);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemFuelTankCapAutoLockTime);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemSyncAverageTripA);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemResetOil);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemRearviewMirrorAutoFold);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemCarWarningVolume);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemCustomizedDisplay);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemRestoreFactorySettings);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemLeaveHomeLight);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemComeHomeLight);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemDistanceUnit);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemTempretureUnit);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemHighBeamControl);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemDaylight);
		settingList_0x41 = addToSettingItem(settingList_0x41, itemEnvironmentLight);

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20Mazda3) {
			settingList_0x41.clear();
			settingList_0x41 = addToSettingItem(settingList_0x41, itemAutoLock);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemAutoLockTime);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemUnlockMode);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemNoKeyWarnVolume);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemLeaveLock);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemResetLock);
//			settingList_0x41 = addToSettingItem(settingList_0x41, item3timesTurnLight);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemTurningVolume);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemResetTurn);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemDoorOpenCarlightOff);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemDoorCloceCarlightOff);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemCarlightReminder);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemFrontLightSystem);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemBeamOffTimer);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemAutoBeamOn);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemResetLight);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemSensorRainBrush);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemLanguage);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemBlindAreaWarnVolume);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemRearWindowDisfog);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemFuelTankCapAutoLockTime);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemSyncAverageTripA);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemResetOil);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemRearviewMirrorAutoFold);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemCarWarningVolume);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemCustomizedDisplay);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemRestoreFactorySettings);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX30|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX9){
			settingList_0x41.clear();
			settingList_0x41 = addToSettingItem(settingList_0x41, itemAutoLock);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemAutoLockTime);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemUnlockMode);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemNoKeyWarnVolume);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemLeaveLock);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemResetLock);
			settingList_0x41 = addToSettingItem(settingList_0x41, item3timesTurnLight);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemTurningVolume);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemResetTurn);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemDoorOpenCarlightOff);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemDoorCloceCarlightOff);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemCarlightReminder);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemFrontLightSystem);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemBeamOffTimer);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemAutoBeamOn);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemResetLight);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemLeaveHomeLight);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemComeHomeLight);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemHighBeamControl);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemDaylight);
//			settingList_0x41 = addToSettingItem(settingList_0x41, itemEnvironmentLight);20阿特兹
			settingList_0x41 = addToSettingItem(settingList_0x41, itemSensorRainBrush);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemLanguage);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemBlindAreaWarnVolume);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemSyncAverageTripA);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemResetOil);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemRearWindowDisfog);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemFuelTankCapAutoLockTime);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemRearviewMirrorAutoFold);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemCarWarningVolume);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemCustomizedDisplay);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemRestoreFactorySettings);
			settingList_0x41 = addToSettingItem(settingList_0x41, itemEletricRearDoor);
		}

		settingList_0x74.clear();
		settingList_0x74 = addToSettingItem(settingList_0x74, safeSCBS);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeRVMV);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeSCBS_distance);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeSCBS_volume);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeDRSS_display);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeDRSS_distance);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeDRSS_reset);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeSBS_SCBS_display);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeSBS_SCBS_distance);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeSBS_SCBS_volume);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeSBS_SCBS_reset);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeBSMS_setting);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeBSMS_volume);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_time);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_warn);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_voice);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_volume);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_reset);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLimitSpeed_display);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLimitSpeed_warn);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLimitSpeed_threshold);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLimitSpeed_reset);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_intervene);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_switch);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_shake);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeDSS_voice);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeDSS_radar_cruise);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeDSS_reset);
		settingList_0x74 = addToSettingItem(settingList_0x74, safePS_display_leading);
		settingList_0x74 = addToSettingItem(settingList_0x74, safePS_warn_volume);
		settingList_0x74 = addToSettingItem(settingList_0x74, safePS_front_warn_volume);
		settingList_0x74 = addToSettingItem(settingList_0x74, safePS_reset);
		settingList_0x74 = addToSettingItem(settingList_0x74, safeFootStepWarn);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0B01);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0B02);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0B03);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0B04);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0B05);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0B06);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0B07);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0C01);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0C02);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0C03);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0D01);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0D04);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0E01);
		settingList_0x74 = addToSettingItem(settingList_0x74, safe0E04);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20Mazda3
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX30|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX9) {
			settingList_0x74.clear();
			settingList_0x74 = addToSettingItem(settingList_0x74, safeDRSS_display);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeDRSS_distance);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeDRSS_reset);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeSBS_SCBS_display);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeSBS_SCBS_distance);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeSBS_SCBS_volume);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeSBS_SCBS_reset);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeBSMS_setting);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeBSMS_volume);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_time);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_warn);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_voice);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_volume);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeLDWS_reset);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeLimitSpeed_display);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeLimitSpeed_warn);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeLimitSpeed_threshold);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeLimitSpeed_reset);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeDSS_voice);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeDSS_radar_cruise);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeDSS_reset);
			settingList_0x74 = addToSettingItem(settingList_0x74, safePS_display_leading);
			settingList_0x74 = addToSettingItem(settingList_0x74, safePS_warn_volume);
			settingList_0x74 = addToSettingItem(settingList_0x74, safePS_front_warn_volume);
			settingList_0x74 = addToSettingItem(settingList_0x74, safePS_reset);
			settingList_0x74 = addToSettingItem(settingList_0x74, safeFootStepWarn);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0B01);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0B02);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0B03);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0B04);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0B05);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0B06);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0B07);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0D01);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0D04);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0E01);
			settingList_0x74 = addToSettingItem(settingList_0x74, safe0E04);
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_CX5||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Mazda_20CX9){
			settingList_0x41 = addToSettingItem(settingList_0x41, itemEQVoiceInfo);
		}

		menuSetting_0x40.setMenuTitle(getStr(R.string.driver_relate));
		menuSetting_0x40.setSettingItem(settingList_0x40);
		menuSetting_0x41.setMenuTitle(getStr(R.string.kia_po_setting));
		menuSetting_0x41.setSettingItem(settingList_0x41);
		menuSetting_0x74.setMenuTitle(getStr(R.string.setting_safe));
		menuSetting_0x74.setSettingItem(settingList_0x74);
		allMenu = addToMenu(allMenu, menuSetting_0x40);
		allMenu = addToMenu(allMenu, menuSetting_0x41);
		allMenu = addToMenu(allMenu, menuSetting_0x74);
	}

	/**保养设置
	 * 20款阿特兹
	 */
	private ArrayList<ISettingItem> settingList_0x86 = new ArrayList<ISettingItem>();
	private IMenuItem menuSetting_0x86 = new MenuItem();
	private ISettingItem itemReservationSwitch = new SettingItem();
	private ISettingItem itemReservationTime = new SettingItem();
	private ISettingItem itemReservationDistance = new SettingItem();
	private ISettingItem itemReservationReset = new SettingItem();
	private ISettingItem itemTyreSwitch = new SettingItem();
	private ISettingItem itemTyreDistance = new SettingItem();
	private ISettingItem itemTyreReset = new SettingItem();
	private ISettingItem itemOilSwitch = new SettingItem();
	private ISettingItem itemOilDistance = new SettingItem();
	private ISettingItem itemOilReset = new SettingItem();
	private int valueReservationTime,valueReservationDistance,valueTyreDistance,valueOilDistance;
	private void initMaintenance(){
		//预约保养-开关
		itemReservationSwitch.setItemTitle(getStr(R.string.reservation_maintenmance_switch));
		String[][] str1 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"8606010100000000","8606010101000000"}
		};
		itemReservationSwitch.setItemDialogStr(str1);
		//预约保养-时间
		Object main_back[][] = { { R.string.space }, { "" } };
		itemReservationTime.setItemDialogObject(main_back);
		itemReservationTime.setItemTitleRid(R.string.reservation_maintenmance_time);
		itemReservationTime.setItemTitle(getStr(R.string.reservation_maintenmance_time));
		itemReservationTime.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemReservationTime.setShowValue("30"+getStr(R.string._day));
		valueReservationTime = 1;//1个月，即30天
		//预约保养-距离
		itemReservationDistance.setItemDialogObject(main_back);
		itemReservationDistance.setItemTitleRid(R.string.reservation_maintenmance_distance);
		itemReservationDistance.setItemTitle(getStr(R.string.reservation_maintenmance_distance));
		itemReservationDistance.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemReservationDistance.setShowValue("1000km");
		valueReservationDistance = 1000;
		//预约保养-复位
		itemReservationReset.setItemTitle(getStr(R.string.reservation_maintenmance_reset));
		String[][] str2 = {
				{""},{"8606010401000000"}
		};
		itemReservationReset.setItemDialogStr(str2);
		itemReservationReset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		//轮胎换位-开关
		itemTyreSwitch.setItemTitle(getStr(R.string.tyre_maintenmance_switch));
		String[][] str3 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"8606020100000000","8606020101000000"},
		};
		itemTyreSwitch.setItemDialogStr(str3);
		//轮胎换位-距离
		itemTyreDistance.setItemDialogObject(main_back);
		itemTyreDistance.setItemTitle(getStr(R.string.tyre_maintenmance_distance));
		itemTyreDistance.setItemTitleRid(R.string.tyre_maintenmance_distance);
		itemTyreDistance.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemTyreDistance.setShowValue("1000km");
		valueTyreDistance = 1000;
		//轮胎换位-复位
		itemTyreReset.setItemTitle(getStr(R.string.tyre_maintenmance_reset));
		String[][] str4 = {
				{""},{"8606020401000000"}
		};
		itemTyreReset.setItemDialogStr(str4);
		itemTyreReset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		//换机油-开关
		itemOilSwitch.setItemTitle(getStr(R.string.oil_maintenmance_switch));
		String[][] str5 = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"8606030100000000","8606030101000000"},
		};
		itemOilSwitch.setItemDialogStr(str5);
		//换机油-距离
		itemOilDistance.setItemDialogObject(main_back);
		itemOilDistance.setItemTitle(getStr(R.string.oil_maintenmance_distance));
		itemOilDistance.setItemTitleRid(R.string.oil_maintenmance_distance);
		itemOilDistance.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemOilDistance.setShowValue("1000km");
		valueOilDistance = 1000;
		//换机油-复位
		itemOilReset.setItemTitle(getStr(R.string.oil_maintenmance_reset));
		String[][] str6 = {
				{""},{"8606030401000000"}
		};
		itemOilReset.setItemDialogStr(str6);
		itemOilReset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		settingList_0x86 = addToSettingItem(settingList_0x86, itemReservationSwitch);
		settingList_0x86 = addToSettingItem(settingList_0x86, itemReservationTime);
		settingList_0x86 = addToSettingItem(settingList_0x86, itemReservationDistance);
		settingList_0x86 = addToSettingItem(settingList_0x86, itemReservationReset);
		settingList_0x86 = addToSettingItem(settingList_0x86, itemTyreSwitch);
		settingList_0x86 = addToSettingItem(settingList_0x86, itemTyreDistance);
		settingList_0x86 = addToSettingItem(settingList_0x86, itemTyreReset);
		settingList_0x86 = addToSettingItem(settingList_0x86, itemOilSwitch);
		settingList_0x86 = addToSettingItem(settingList_0x86, itemOilDistance);
		settingList_0x86 = addToSettingItem(settingList_0x86, itemOilReset);

		menuSetting_0x86.setMenuTitle(getStr(R.string.VehicleMaintenance));
		menuSetting_0x86.setSettingItem(settingList_0x86);
		allMenu = addToMenu(allMenu, menuSetting_0x86);
	}
	//
	private void readMaintenance(byte[] pData){
		itemReservationSwitch.setItemIndex(Util.getData(pData[2],7));
		valueReservationTime = Util.getData(pData[2],0,6);
		if(valueReservationTime == 1){
			itemReservationSwitch.setShowValue("30"+getStr(R.string._day));
		}else {
			itemReservationSwitch.setShowValue(valueReservationTime+getStr(R.string.month));
		}
		valueReservationDistance = Util.get2byteToInt(pData[3],pData[4]);
		itemReservationDistance.setShowValue(valueReservationDistance+"km");
		//
		itemTyreSwitch.setItemIndex(Util.getData(pData[5],7));
		valueTyreDistance = Util.get2byteToInt(pData[6],pData[7]);
		itemTyreDistance.setShowValue(valueTyreDistance+"km");
		//
		itemOilSwitch.setItemIndex(Util.getData(pData[8],7));
		valueOilDistance = Util.get2byteToInt(pData[9], pData[10]);
		itemOilDistance.setShowValue(valueOilDistance+"km");

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}


	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
//		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_active_driving_display))) {
//			itemHudActiveDD.setItemIndex(which);
//			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//			NotifyUI(mCanbusData, 0);
//		}
	}

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		super.callBackSetClickLeft(iSettingItem);
		int showValue=0;
		byte cmdArr[]=new byte[4];
		cmdArr[0]=(byte) 0x84;
		cmdArr[1]=0x02;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_high))) {
			showValue=Integer.parseInt(itemHudHigh.getShowValue());
			showValue=showValue-1;
			if(showValue < -15 ) {
				showValue=-15;
			}
			cmdArr[2]=0x01;
			cmdArr[3]=(byte) (showValue+15);
			itemHudHigh.setShowValue(""+showValue);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_accurate))) {
			showValue=Integer.parseInt(itemHudAccurate.getShowValue());
			showValue=showValue-1;
			if(showValue < -2 ) {
				showValue=-2;
			}
			cmdArr[2]=0x03;
			cmdArr[3]=(byte) (showValue+2);
			itemHudAccurate.setShowValue(""+showValue);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_manual_bright))) {
			showValue=Integer.parseInt(itemHudBright.getShowValue());
			showValue=showValue-1;
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20Mazda3) {
				if(showValue < -5 ) {
					showValue=-5;
				}
				cmdArr[2]=0x04;
				cmdArr[3]=(byte) (showValue+5);
			}else {
				if(showValue < -20 ) {
					showValue=-20;
				}
				cmdArr[2]=0x04;
				cmdArr[3]=(byte) (showValue+20);
			}
			itemHudBright.setShowValue(""+showValue);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_rotation))) {
			showValue=Integer.parseInt(itemHudRotation.getShowValue());
			showValue=showValue-1;
			if(showValue < -3 ) {
				showValue=-3;
			}
			cmdArr[2]=0x05;
			cmdArr[3]=(byte) (showValue+3);
			itemHudRotation.setShowValue(""+showValue);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_lift))) {
			showValue=Integer.parseInt(itemHudLift.getShowValue());
			showValue=showValue-1;
			if(showValue < -5 ) {
				showValue=-5;
			}
			cmdArr[2]=0x08;
			cmdArr[3]=(byte) (showValue+5);
			itemHudLift.setShowValue(""+showValue);
		}
		//
		if(iSettingItem.getItemTitle().equals(getStr(R.string.reservation_maintenmance_time))) {
			if(valueReservationTime > 1){
				valueReservationTime--;
			}
			cmdArr = new byte[8];
			cmdArr[0] = (byte) 0x86;
			cmdArr[1] = 0x06;
			cmdArr[2] = 0x01;
			cmdArr[3] = 0x02;
			cmdArr[4] = (byte) valueReservationTime;
			if(valueReservationTime == 1){
				itemReservationTime.setShowValue("30"+getStr(R.string._day));
			}else {
				itemReservationTime.setShowValue(valueReservationTime+getStr(R.string.month));
			}
		}
		//
		if(iSettingItem.getItemTitle().equals(getStr(R.string.reservation_maintenmance_distance))) {
			if(valueReservationDistance>= 1500){
				valueReservationDistance -= 500;
			}
			cmdArr = new byte[8];
			cmdArr[0] = (byte) 0x86;
			cmdArr[1] = 0x06;
			cmdArr[2] = 0x01;
			cmdArr[3] = 0x03;
			cmdArr[4] = (byte) (valueReservationDistance>>8);
			cmdArr[5] = (byte) valueReservationDistance;
			itemReservationDistance.setShowValue(valueReservationDistance+"km");
		}
		//
		if(iSettingItem.getItemTitle().equals(getStr(R.string.tyre_maintenmance_distance))) {
			if(valueTyreDistance>= 1500){
				valueTyreDistance-= 500;
			}
			cmdArr = new byte[8];
			cmdArr[0] = (byte) 0x86;
			cmdArr[1] = 0x06;
			cmdArr[2] = 0x02;
			cmdArr[3] = 0x03;
			cmdArr[4] = (byte) (valueTyreDistance>>8);
			cmdArr[5] = (byte) valueTyreDistance;
			itemTyreDistance.setShowValue(valueTyreDistance+"km");
		}
		//
		if(iSettingItem.getItemTitle().equals(getStr(R.string.oil_maintenmance_distance))) {
			if(valueOilDistance>= 1500){
				valueOilDistance -= 500;
			}
			cmdArr = new byte[8];
			cmdArr[0] = (byte) 0x86;
			cmdArr[1] = 0x06;
			cmdArr[2] = 0x03;
			cmdArr[3] = 0x03;
			cmdArr[4] = (byte) (valueOilDistance>>8);
			cmdArr[5] = (byte) valueOilDistance;
			itemOilDistance.setShowValue(valueOilDistance+"km");
		}

		sendCmdToCan(cmdArr, cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		super.callBackSetClickRight(iSettingItem);
		int showValue=0;
		byte cmdArr[]=new byte[4];
		cmdArr[0]=(byte) 0x84;
		cmdArr[1]=0x02;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_high))) {
			showValue=Integer.parseInt(itemHudHigh.getShowValue());
			showValue=showValue+1;
			if(showValue > 15) {
				showValue=15;
			}
			cmdArr[2]=0x01;
			cmdArr[3]=(byte) (showValue+15);
			itemHudHigh.setShowValue(""+showValue);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_accurate))) {
			showValue=Integer.parseInt(itemHudAccurate.getShowValue());
			showValue=showValue+1;
			if(showValue > 2 ) {
				showValue=2;
			}
			cmdArr[2]=0x03;
			cmdArr[3]=(byte) (showValue+2);
			itemHudAccurate.setShowValue(""+showValue);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_manual_bright))) {
			showValue=Integer.parseInt(itemHudBright.getShowValue());
			showValue=showValue+1;
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20Mazda3) {
				if(showValue > 5 ) {
					showValue= 5;
				}
				cmdArr[2]=0x04;
				cmdArr[3]=(byte) (showValue+5);
			}else{
				if(showValue > 20 ) {
					showValue= 20;
				}
				cmdArr[2]=0x04;
				cmdArr[3]=(byte) (showValue+20);
			}
			itemHudBright.setShowValue(""+showValue);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_rotation))) {
			showValue=Integer.parseInt(itemHudRotation.getShowValue());
			showValue=showValue+1;
			if(showValue > 3 ) {
				showValue=3;
			}
			cmdArr[2]=0x05;
			cmdArr[3]=(byte) (showValue+3);
			itemHudRotation.setShowValue(""+showValue);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.hub_lift))) {
			showValue=Integer.parseInt(itemHudLift.getShowValue());
			showValue=showValue+1;
			if(showValue > 5 ) {
				showValue=5;
			}
			cmdArr[2]=0x08;
			cmdArr[3]=(byte) (showValue+5);
			itemHudLift.setShowValue(""+showValue);
		}
		//
		if(iSettingItem.getItemTitle().equals(getStr(R.string.reservation_maintenmance_time))) {
			if(valueReservationTime < 36){
				valueReservationTime++;
			}
			cmdArr = new byte[8];
			cmdArr[0] = (byte) 0x86;
			cmdArr[1] = 0x06;
			cmdArr[2] = 0x01;
			cmdArr[3] = 0x02;
			cmdArr[4] = (byte) valueReservationTime;
			if(valueReservationTime == 1){
				itemReservationTime.setShowValue("30"+getStr(R.string._day));
			}else {
				itemReservationTime.setShowValue(valueReservationTime+getStr(R.string.month));
			}
		}
		//
		if(iSettingItem.getItemTitle().equals(getStr(R.string.reservation_maintenmance_distance))) {
			if(valueReservationDistance < 10000){
				valueReservationDistance += 500;
			}
			cmdArr = new byte[8];
			cmdArr[0] = (byte) 0x86;
			cmdArr[1] = 0x06;
			cmdArr[2] = 0x01;
			cmdArr[3] = 0x03;
			cmdArr[4] = (byte) (valueReservationDistance>>8);
			cmdArr[5] = (byte) valueReservationDistance;
			itemReservationDistance.setShowValue(valueReservationDistance+"km");
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.tyre_maintenmance_distance))) {
			if(valueTyreDistance < 60000){
				valueTyreDistance += 500;
			}
			cmdArr = new byte[8];
			cmdArr[0] = (byte) 0x86;
			cmdArr[1] = 0x06;
			cmdArr[2] = 0x02;
			cmdArr[3] = 0x03;
			cmdArr[4] = (byte) (valueTyreDistance>>8);
			cmdArr[5] = (byte) valueTyreDistance;
			itemTyreDistance.setShowValue(valueTyreDistance+"km");
		}
		//
		if(iSettingItem.getItemTitle().equals(getStr(R.string.oil_maintenmance_distance))) {
			if(valueOilDistance < 10000){
				valueOilDistance += 500;
			}
			cmdArr = new byte[8];
			cmdArr[0] = (byte) 0x86;
			cmdArr[1] = 0x06;
			cmdArr[2] = 0x03;
			cmdArr[3] = 0x03;
			cmdArr[4] = (byte) (valueOilDistance>>8);
			cmdArr[5] = (byte) valueOilDistance;
			itemOilDistance.setShowValue(valueOilDistance+"km");
		}

		sendCmdToCan(cmdArr, cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void readSettingInfo(byte[] pData){

	    if(pData[0] == 0x40){//hud set
	        itemHudHigh.setShowValue(""+(pData[2]-15));
	        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20Mazda3) {
				itemHudBright.setShowValue(""+(pData[3]-5));
			}else {
				itemHudBright.setShowValue(""+(pData[3]-20));
			}
            itemHudAccurate.setShowValue(""+(pData[4]-2));
            itemHudControlBright.setItemIndex(Util.getData(pData[5],7));
            itemHudActiveDD.setItemIndex(Util.getData(pData[6],7));
            itemHudLift.setShowValue(""+(Util.getData(pData[6],3,6)-5));
        }

	    if(pData[0] == 0x74){//safe set
	        safeSCBS.setItemIndex(Util.getData(pData[2], 7));
            safeRVMV.setItemIndex(Util.getData(pData[2], 5, 6)-1);
            safeSCBS_distance.setItemIndex(Util.getData(pData[2], 3, 4)-1);
            safeSCBS_volume.setItemIndex(Util.getData(pData[2], 1, 2)-1);
            safeDRSS_display.setItemIndex(Util.getData(pData[3], 7));
            safeDRSS_distance.setItemIndex(Util.getData(pData[3], 5, 6)-1);
            safeSBS_SCBS_display.setItemIndex(Util.getData(pData[4], 7));
            safeSBS_SCBS_distance.setItemIndex(Util.getData(pData[4], 5, 6)-1);
            safeSBS_SCBS_volume.setItemIndex(Util.getData(pData[4], 3, 4)-1);
            safeBSMS_setting.setItemIndex(Util.getData(pData[5], 7));
            safeBSMS_volume.setItemIndex(Util.getData(pData[5], 5, 6)-1);
            safeLDWS_time.setItemIndex(Util.getData(pData[6], 5, 7)-1);
            safeLDWS_warn.setItemIndex(Util.getData(pData[6], 3, 4)-1);
            safeLDWS_voice.setItemIndex(Util.getData(pData[6], 2));
            safeLDWS_volume.setItemIndex(Util.getData(pData[6], 0, 1)-1);
            safeLimitSpeed_display.setItemIndex(Util.getData(pData[7], 7));
            safeLimitSpeed_warn.setItemIndex(Util.getData(pData[7], 5, 6)-1);
            safeLimitSpeed_threshold.setItemIndex(Util.getData(pData[7], 3, 4)-1);
            safeLDWS_intervene.setItemIndex(Util.getData(pData[8], 7));
            safeLDWS_switch.setItemIndex(Util.getData(pData[8], 6));
            safeLDWS_shake.setItemIndex(Util.getData(pData[8], 5));
            safeDSS_voice.setItemIndex(Util.getData(pData[9],7));
            safeDSS_radar_cruise.setItemIndex(Util.getData(pData[9],0,1)-1);
			safePS_display_leading.setItemIndex(Util.getData(pData[9],6));
			safePS_warn_volume.setItemIndex(Util.getData(pData[9],3,5)-1);
			safePS_front_warn_volume.setItemIndex(Util.getData(pData[13],5,7)-1);
			safeFootStepWarn.setItemIndex(Util.getData(pData[9],2));
			safe0B01.setItemIndex(Util.getData(pData[10],7));
			safe0B02.setItemIndex(Util.getData(pData[10],5,6)-1);
			safe0B03.setItemIndex(Util.getData(pData[10],3,4)-1);
			safe0B05.setItemIndex(Util.getData(pData[12],4,5)-1);//前方交汇
			safe0B06.setItemIndex(Util.getData(pData[10],1,2)-1);//报警类型
			safe0B07.setItemIndex(Util.getData(pData[12],6,7)-1);//道路偏移
			safe0C01.setItemIndex(Util.getData(pData[11],7));
			safe0C02.setItemIndex(Util.getData(pData[11],6));
			safe0C03.setItemIndex(Util.getData(pData[11],5));
			safe0D01.setItemIndex(Util.getData(pData[15],6,7)-1);//车道偏离抑制
//			safe0D04.setItemIndex(Util.getData();
			safe0E01.setItemIndex(Util.getData(pData[14],6,7)-1);//报警定时
//			safe0E04.setItemIndex(Util.getData();
        }

        if(pData[0] == 0x41){//setting
			itemAutoLock.setItemIndex(Util.getData(pData[2],5,7));
			itemAutoLockTime.setItemIndex(Util.getData(pData[2],3,4));
			itemUnlockMode.setItemIndex(Util.getData(pData[2],2));
			itemNoKeyWarnVolume.setItemIndex(Util.getData(pData[2],0,1));
			itemLeaveLock.setItemIndex(Util.getData(pData[3],7));
			itemEletricRearDoor.setItemIndex(Util.getData(pData[3],5,6)-1);
			item3timesTurnLight.setItemIndex(Util.getData(pData[4],7));
			itemTurningVolume.setItemIndex(Util.getData(pData[4],6));
			itemDoorOpenCarlightOff.setItemIndex(Util.getData(pData[5],6,7));
			itemDoorCloceCarlightOff.setItemIndex(Util.getData(pData[5],4,5));
			itemCarlightReminder.setItemIndex(Util.getData(pData[5],2,3));
			itemFrontLightSystem.setItemIndex(Util.getData(pData[5],1));
			itemBeamOffTimer.setItemIndex(Util.getData(pData[6],5,7));
			itemAutoBeamOn.setItemIndex(Util.getData(pData[6],2,4));
			itemSensorRainBrush.setItemIndex(Util.getData(pData[7],7));
			itemLanguage.setItemIndex(Util.getData(pData[7],6));
			itemBlindAreaWarnVolume.setItemIndex(Util.getData(pData[7],4,5));
			itemRearWindowDisfog.setItemIndex(Util.getData(pData[7],3));
			itemFuelTankCapAutoLockTime.setItemIndex(Util.getData(pData[7],0,2));
			itemSyncAverageTripA.setItemIndex(Util.getData(pData[8],7));
			itemRearviewMirrorAutoFold.setItemIndex(Util.getData(pData[8],6));
			itemCarWarningVolume.setItemIndex(Util.getData(pData[8],4,5));
			itemCustomizedDisplay.setItemIndex(Util.getData(pData[8],2,3));
			itemLeaveHomeLight.setItemIndex(Util.getData(pData[9],7));
			itemComeHomeLight.setItemIndex(Util.getData(pData[9],4, 6));
			itemDistanceUnit.setItemIndex(Util.getData(pData[9],3));
			itemTempretureUnit.setItemIndex(Util.getData(pData[9],2));
			itemHighBeamControl.setItemIndex(1-Util.getData(pData[9],1));
			itemDaylight.setItemIndex(1-Util.getData(pData[9],0));
			itemEnvironmentLight.setItemIndex(Util.getData(pData[10],6,7));
			itemLanguage.setItemIndex(pData[11]);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    //carInfo
    ArrayList<ICarInfoItem> myCarInfoList =null;
    public ArrayList<ICarInfoItem> getCarInfoList()
    {
        return myCarInfoList;
    }
    ICarInfoItem istop_run = new CarInfoItem();
    ICarInfoItem istop_ready = new CarInfoItem();
    ICarInfoItem istop_battery = new CarInfoItem();
    ICarInfoItem istop_engine = new CarInfoItem();
    ICarInfoItem istop_aircon = new CarInfoItem();
    ICarInfoItem istop_tips = new CarInfoItem();
    ICarInfoItem istop_on_time = new CarInfoItem();
    ICarInfoItem istop_on_percent = new CarInfoItem();
    ICarInfoItem istop_stop_time = new CarInfoItem();
    ICarInfoItem istop_add_trip = new CarInfoItem();
    ICarInfoItem istop_total_time = new CarInfoItem();
    ICarInfoItem istop_average = new CarInfoItem();

    ICarInfoItem car_door_onoff = new CarInfoItem();
    ICarInfoItem seat_belt = new CarInfoItem();
    ICarInfoItem oil_fuel = new CarInfoItem();
    //
    private int total_time = 0;
    private int total_trip = 0;

    private void readCarInfo(byte[] pData){
        if(myCarInfoList == null){
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        if(pData[0] == 0x52){
            istop_run.setTitle(getStr(R.string.istop_run));
            istop_run.setValue(Util.getData(pData[2], 7)==0 ?
                    getStr(R.string.istop_runing) : getStr(R.string.istop_not_run));
            if(!myCarInfoList.contains(istop_run)) {
                myCarInfoList.add(istop_run);
            }
            //
            istop_ready.setTitle(getStr(R.string.istop_ready));
            istop_ready.setValue(Util.getData(pData[2], 6)==0 ?
                    getStr(R.string.istop_not_prepared) : getStr(R.string.istop_prepared));
            if(!myCarInfoList.contains(istop_ready)) {
                myCarInfoList.add(istop_ready);
            }
            //
            istop_battery.setTitle(getStr(R.string.istop_battery));
            istop_battery.setValue(Util.getData(pData[2], 5)==0 ?
                    getStr(R.string.istop_not_ready) : getStr(R.string.istop_ready_1));
            if(!myCarInfoList.contains(istop_battery)) {
                myCarInfoList.add(istop_battery);
            }
            //
            istop_engine.setTitle(getStr(R.string.istop_engine));
            istop_engine.setValue(Util.getData(pData[2], 4)==0 ?
                    getStr(R.string.istop_not_ready) : getStr(R.string.istop_ready_1));
            if(!myCarInfoList.contains(istop_engine)) {
                myCarInfoList.add(istop_engine);
            }
            //
            istop_aircon.setTitle(getStr(R.string.istop_aircon));
            istop_aircon.setValue(Util.getData(pData[2], 3)==0 ?
                    getStr(R.string.istop_not_ready) : getStr(R.string.istop_ready_1));
            if(!myCarInfoList.contains(istop_aircon)) {
                myCarInfoList.add(istop_aircon);
            }
            //
            istop_tips.setTitle(getStr(R.string.istop_tips));
            switch(pData[3]){
                case 0x00:
                    istop_tips.setValue(getStr(R.string.hw_bk_nothing));
                    break;
                case 0x01:
                    istop_tips.setValue(getStr(R.string.istop_tips_1));
                    break;
                case 0x02:
                    istop_tips.setValue(getStr(R.string.istop_tips_2));
                    break;
                case 0x03:
                    istop_tips.setValue(getStr(R.string.istop_tips_3));
                    break;
                case 0x04:
                    istop_tips.setValue(getStr(R.string.istop_tips_4));
                    break;
            }
            if(!myCarInfoList.contains(istop_tips)) {
                myCarInfoList.add(istop_tips);
            }
            //
            istop_on_time.setTitle(getStr(R.string.istop_on_time));
            istop_on_time.setValue(Util.get2byteToInt(pData[4], pData[5])/60+"m"
                +Util.get2byteToInt(pData[4], pData[5])%60+"s");
            if(!myCarInfoList.contains(istop_on_time)) {
                myCarInfoList.add(istop_on_time);
            }
            //
            istop_stop_time.setTitle(getStr(R.string.istop_stop_time));
            istop_stop_time.setValue(Util.get2byteToInt(pData[6], pData[7])/60+"m"
                    +Util.get2byteToInt(pData[6], pData[7])%60+"s");
            if(!myCarInfoList.contains(istop_stop_time)) {
                myCarInfoList.add(istop_stop_time);
            }
            //
            istop_on_percent.setTitle(getStr(R.string.istop_on_percent));
            istop_on_percent.setValue(pData[8]+"%");
            if(!myCarInfoList.contains(istop_on_percent)) {
                myCarInfoList.add(istop_on_percent);
            }
            //
            total_trip += Util.get2byteToInt(pData[9], pData[10]);
            istop_add_trip.setTitle(getStr(R.string.istop_add_trip));
            istop_add_trip.setValue(total_trip*0.1+"km");
            if(!myCarInfoList.contains(istop_add_trip)) {
                myCarInfoList.add(istop_add_trip);
            }
            //
            total_time += Util.get2byteToInt(pData[11], pData[12]);
            istop_total_time.setTitle(getStr(R.string.istop_total_time));
            istop_total_time.setValue(total_time/60+"h"
                    +total_time%60+"m");
            if(!myCarInfoList.contains(istop_total_time)) {
                myCarInfoList.add(istop_total_time);
            }

            //
            istop_average.setTitle(getStr(R.string.istop_average));
            istop_average.setValue(Util.get2byteToInt(pData[13], pData[14])==0 ? "--":
                    (Util.get2byteToInt(pData[13], pData[14])+"L/100km"));
            if(!myCarInfoList.contains(istop_average)) {
                myCarInfoList.add(istop_average);
            }

        }else if(pData[0] == 0x28){
			car_door_onoff.setTitle(getStr(R.string.car_door_onoff));
			car_door_onoff.setValue(Util.getData(pData[3], 7)==0 ?
					getStr(R.string.OFF) : getStr(R.string.ON));
			if(!myCarInfoList.contains(car_door_onoff)) {
				myCarInfoList.add(car_door_onoff);
			}
			seat_belt.setTitle(getStr(R.string.seat_belt));
			seat_belt.setValue(Util.getData(pData[3], 6)==0 ?
					getStr(R.string.OFF) : getStr(R.string.ON));
			if(!myCarInfoList.contains(seat_belt)) {
				myCarInfoList.add(seat_belt);
			}
			oil_fuel.setTitle(getStr(R.string.oil_fuel));
			oil_fuel.setValue(Util.getData(pData[3], 5)==0 ?
					getStr(R.string.OFF) : getStr(R.string.ON));
			if(!myCarInfoList.contains(oil_fuel)) {
				myCarInfoList.add(oil_fuel);
			}
		}

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    //oil Info
    private void readOilInfo(byte[] pData){
        if(pData[0] == 0x50){
            mCanbusData.currentHistoryOil = Util.get2byteToInt(pData[2], pData[3])*0.1f;
            if(Util.get2byteToInt(pData[4], pData[5]) != 0xFF){
                mCanbusData._2HistoryOil = Util.get2byteToInt(pData[4], pData[5])*0.1f;
            }
            if(Util.get2byteToInt(pData[6], pData[7]) != 0xFF){
                mCanbusData._3HistoryOil = Util.get2byteToInt(pData[6], pData[7])*0.1f;
            }
            if(Util.get2byteToInt(pData[8], pData[9]) != 0xFF){
                mCanbusData._4HistoryOil = Util.get2byteToInt(pData[8], pData[9])*0.1f;
            }
            if(Util.get2byteToInt(pData[10], pData[11]) != 0xFF){
                mCanbusData._5HistoryOil = Util.get2byteToInt(pData[10], pData[11])*0.1f;
            }
            if(Util.get2byteToInt(pData[12], pData[13]) != 0xFF){
                mCanbusData._6HistoryOil = Util.get2byteToInt(pData[12], pData[13])*0.1f;
            }
            mCanbusData.thisTimeAvgOil = Util.get2byteToInt(pData[16], pData[17])*0.1f;
        }
        //
        if(pData[0] == 0x51){
            mCanbusData.min51_Oil = Util.get2byteToInt(pData[2], pData[3]);
            mCanbusData.min41_Oil = Util.get2byteToInt(pData[4], pData[5]);
            mCanbusData.min31_Oil = Util.get2byteToInt(pData[6], pData[7]);
            mCanbusData.min21_Oil = Util.get2byteToInt(pData[8], pData[9]);
            mCanbusData.min11_Oil = Util.get2byteToInt(pData[10], pData[11]);
            mCanbusData.min10_Oil = Util.get2byteToInt(pData[12], pData[13]);
            mCanbusData.min9_Oil = Util.get2byteToInt(pData[14], pData[15]);
            mCanbusData.min8_Oil = Util.get2byteToInt(pData[16], pData[17]);
            mCanbusData.min7_Oil = Util.get2byteToInt(pData[18], pData[19]);
            mCanbusData.min6_Oil = Util.get2byteToInt(pData[20], pData[21]);
            mCanbusData.min5_Oil = Util.get2byteToInt(pData[22], pData[23]);
            mCanbusData.min4_Oil = Util.get2byteToInt(pData[24], pData[25]);
            mCanbusData.min3_Oil = Util.get2byteToInt(pData[26], pData[27]);
            mCanbusData.min2_Oil = Util.get2byteToInt(pData[28], pData[29]);
            mCanbusData.min1_Oil = Util.get2byteToInt(pData[30], pData[31]);
        }
        //
        mCanbusData.setRefreshType(CanBaseData.CanOilType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void readCDInfo(byte[] pData, int size){

    	if(pData[0] == 0x60){
    		mCanbusData.cdState = pData[2];
		}

		if(pData[0] == 0x61){
			mCanbusData.workState = pData[2];
			mCanbusData.repeatMode = Util.getData(pData[3], 7);
			mCanbusData.randomMode = Util.getData(pData[3], 6);
			mCanbusData.scanMode = Util.getData(pData[3], 5);
			mCanbusData.discType = Util.getData(pData[3], 4);
			mCanbusData.totalTrack = Util.get2byteToInt(pData[4], pData[5]);
			mCanbusData.currTrack = Util.get2byteToInt(pData[6], pData[7]);
			mCanbusData.totalTimeHour = pData[8];
			mCanbusData.totalTimeMin = pData[9];
			mCanbusData.totalTimeSec = pData[10];
			mCanbusData.currTimeHour = pData[11];
			mCanbusData.currTimeMin = pData[12];
			mCanbusData.currTimeSec = pData[13];
		}
		if(pData[0] == 0x62){
			mCanbusData.textType = pData[2];
			byte[] data = new byte[size];
			for (int i = 0; i < size - 4; i++) {
				data[i] = pData[i + 4];
			}
			String code="GB2312";
			if (Util.getData(pData[3],4,7)==0x01){
				code= String.valueOf(StandardCharsets.UTF_16BE);
			}else if (Util.getData(pData[3],4,7)==2){
				code= String.valueOf(StandardCharsets.UTF_16LE);
			}
			try {
				mCanbusData.textContent = new String(data, code);
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}

		}else{
			//非0x62不刷
			mCanbusData.textType = 0;
		}

		if(pData[0] == 0x63){
			mCanbusData.trackNum = Util.get2byteToInt(pData[3],pData[4]);
			byte[] info = new byte[size];
			for (int i = 0; i < size - 5; i++) {
				info[i] = pData[i + 5];
			}
			String code="GB2312";
			if (Util.getData(pData[2],4,7)==0x01){
				code= String.valueOf(StandardCharsets.UTF_16BE);
			}else if (Util.getData(pData[2],4,7)==2){
				code= String.valueOf(StandardCharsets.UTF_16LE);
			}
			try {
				mCanbusData.trackContent = new String(info, code);
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		mCanbusData.setRefreshType(CanBaseData.CanCDType);
		NotifyUI(mCanbusData, pData[1]);
	}
	//EQ info
	private UIEQDataInfo mEqDataInfo = null;
	public Object getPageDataInfo() {
		return mEqDataInfo;
	}

	private void initEQ(){
		if (mEqDataInfo == null) {
			mEqDataInfo = new UIEQDataInfo();
			//
			mEqDataInfo.m_bMaxBass = 12;
			mEqDataInfo.m_bMaxTre = 12;
			mEqDataInfo.m_bMaxBalance = 17;

			mEqDataInfo.m_bMaxCurrVol = 63;
			mEqDataInfo.m_bMedCurrVol = 32;

			mEqDataInfo.title_sourround="Bose Centerpoint";
			mEqDataInfo.title_onOffTemp = "Bose AudioPilot";
			mEqDataInfo.m_bHaveMute = true;
			mEqDataInfo.m_bHaveOnOffTemp = true;
			mEqDataInfo.m_bHaveSurroundSound = true;
			mEqDataInfo.m_bHaveReset=false;
			mEqDataInfo.m_bHaveBoom=false;//是否有重低音
			mEqDataInfo.m_bHaveMid = false;//没有中音
			mEqDataInfo.m_bHaveSpeedOfLinkage = false;
			mEqDataInfo.m_bHaveALC = true;
			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		}
	}



	private void readEQInfo(byte[] pData){
		if(pData[0] == 0x70){
			mEqDataInfo.m_bBass = pData[2];
			mEqDataInfo.m_bTre = pData[3];
			mEqDataInfo.m_bFad = pData[4];
			mEqDataInfo.m_bBal = pData[5];
			mEqDataInfo.m_bALC = pData[6];
			mEqDataInfo.m_bCurrVol = pData[7];
			mEqDataInfo.m_bSurroundSound = (byte) Util.getData(pData[8], 7);
			mEqDataInfo.m_bOnOffTemp = (byte) Util.getData(pData[8], 6);
		}
		if(pData[0] == 0x71){
			itemEQVoiceInfo.setItemIndex(pData[3] & 0xff);
			mEqDataInfo.m_bMute = (byte) Util.getData(pData[2], 7);

			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, 0);
	}

	class EqPageOnClick implements UIEQDataInfo.OnClickInterface {

		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[0x04];
			data[0] = (byte) 0xA0;
			data[1] = (byte) 0x02;
			data[2] = 0x00;
			data[3] = 0x00;
			switch (v.getId()) {
				case R.id.btn_treb_add:
					data[2] = 0x02;
					if (mEqDataInfo.m_bTre <12){
						data[3] = 0x01;
					}
					break;
				case R.id.btn_treb_sub:
					data[2] = 0x02;
					if (mEqDataInfo.m_bTre >0) {
						data[3] = (byte) 0x81;
					}
					break;
				case R.id.btn_mid_add:
					break;
				case R.id.btn_mid_sub:
					break;
				case R.id.btn_bass_add:
					data[2] = 0x01;
					if (mEqDataInfo.m_bBass < 12) {
						data[3] = (byte) 0x01;
					}
					break;
				case R.id.btn_bass_sub:
					data[2] = 0x01;
					if (mEqDataInfo.m_bBass >0) {
						data[3] = (byte) 0x81;
					}
					break;
				case R.id.btn_boom_add:
					break;
				case R.id.btn_boom_sub:
					break;
				case R.id.btn_balance_left:
					data[2] = 0x04;
					if (mEqDataInfo.m_bBal >0) {
						data[3] = (byte) 0x81;
					}
					break;
				case R.id.btn_balance_up:
					data[2] = 0x03;
					if (mEqDataInfo.m_bFad >0) {
						data[3] = (byte) 0x81;
					}
					break;
				case R.id.btn_balance_right:
					data[2] = 0x04;
					if (mEqDataInfo.m_bBal < 16) {
						data[3] = (byte) 0x01;
					}
					break;
				case R.id.btn_balance_down:
					data[2] = 0x03;
					if (mEqDataInfo.m_bFad < 16) {
						data[3] = (byte) 0x01;
					}
					break;
				case R.id.btn_vol_add:
					data[2] = 0x06;
					if (mEqDataInfo.m_bCurrVol < 63) {
						data[3] = (byte) 0x01;
					}
					break;
				case R.id.btn_vol_sub:
					data[2] = 0x06;
					if (mEqDataInfo.m_bCurrVol >0) {
						data[3] = (byte) 0x81;
					}
					break;
				case R.id.btn_alc_add:
					data[2] = 0x05;
					if (mEqDataInfo.m_bALC < 7) {
						data[3] = (byte) 0x01;
					}
					break;
				case R.id.btn_alc_sub:
					data[2] = 0x05;
					if (mEqDataInfo.m_bALC > 0) {
						data[3] = (byte) 0x81;
					}
					break;

				case R.id.tv_SurroundSound:
					data[2] = 0x07;
					if(mEqDataInfo.m_bSurroundSound == 0){
						data[3] = 0x01;
					}else{
						data[3] =0x00;
					}
					break;
				case R.id.tv_on_off_temp:
					data[2] = 0x08;
					if(mEqDataInfo.m_bOnOffTemp == 0){
						data[3] = 0x01;
					}else{
						data[3] =0x00;
					}
					break;
				case R.id.btn_speed_add:
					break;
				case R.id.btn_speed_sub:
					break;
				case R.id.tv_mute:
					data[0] = (byte) 0xA1;
					data[2] = 0x02;
					if(mEqDataInfo.m_bMute == 0){
						data[3] = 0x01;
					}else{
						data[3] =0x00;
					}
					break;
				default:
					break;
			}
			sendCmdToCan(data, data.length);
		}
	}

	//胎压相关
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}
	private void readTPMSInfo(byte[] pData){
		if(pData[0] == 0x26) {
			front_left_tpms.setPressureStr(Util.get1byteToShort(pData[2])*2+"kPa");
			front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
			front_right_tpms.setPressureStr(Util.get1byteToShort(pData[3])*2+"kPa");
			front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
			rear_left_tpms.setPressureStr(Util.get1byteToShort(pData[4])*2+"kPa");
			rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
			rear_right_tpms.setPressureStr(Util.get1byteToShort(pData[5])*2+"kPa");
			rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		}else if(pData[0] == 0x27) {
			String time = 2018+(pData[2]&0xff)+"/"+(pData[3]&0xff)
					+"/"+(pData[4]&0xff)+"/"+(pData[5]&0xff)+"/"+(pData[6]&0xff);
			TPMS.setCommontMsg(getStr(R.string.tpms_update_time)+":"+time);
		}
		if(!tpmsList.contains(front_left_tpms)) {
			tpmsList.add(front_left_tpms);
		}
		if(!tpmsList.contains(front_right_tpms)) {
			tpmsList.add(front_right_tpms);
		}
		if(!tpmsList.contains(rear_left_tpms)) {
			tpmsList.add(rear_left_tpms);
		}
		if(!tpmsList.contains(rear_right_tpms)) {
			tpmsList.add(rear_right_tpms);
		}
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}

	private void readCarPCInfo(byte[] pData){
		mCanbusData.service_menu = pData[2]&0xff;
		mCanbusData.service_year = pData[3]&0xff;
		mCanbusData.service_month = pData[4]&0xff;
		mCanbusData.service_date = pData[5]&0xff;
		if(mCanbusData.service_year == 0xFF) {
			mCanbusData.service_year = 0;
		}
		if(mCanbusData.service_month == 0xFF) {
			mCanbusData.service_month = 1;
		}
		if(mCanbusData.service_date == 0xFF) {
			mCanbusData.service_date = 1;
		}
		mCanbusData.service_distance = Util.get2byteToInt(pData[6],pData[7]);

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
		NotifyUI(mCanbusData, pData[1]);
	}

	//
	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;

	class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.camera_change:
					sendStringCmd("87020101");
					break;
				case R.id.camera_close:
					handle360Video(false);
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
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
				break;
			case DISMISS_ICON:
				layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;
				imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				break;
		}
	}


}
