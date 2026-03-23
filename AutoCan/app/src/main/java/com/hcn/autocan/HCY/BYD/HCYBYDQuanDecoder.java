package com.hcn.autocan.HCY.BYD;

import java.util.ArrayList;
import java.util.List;

import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.location.Location;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;


import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanWindowBase;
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
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.common.OpandoraKeyIndex;

public class HCYBYDQuanDecoder extends CanDataBaseDecorder{
	private String TAG="HCYBYDQuanDecoder_";
	private CanDataBYD mCanbusData;
	private static String action="";
	Context mContext = null;

	//全部车型的右视和全景当前状态标志
	private boolean isRightVideo = false;
	private boolean is360 = false;
	
		//空调
		private byte[] airArr = null;
		protected CanAirWindowDisp mAirView = null;
		protected CanAirWindowDisp mAirView_rear = null;
		
		private RadarOnClick mRadarOnClick = null;
		
		//
		BYD_PM25_Window mPM25Window = null;
		
		private IAir air_obj;
		private IAir air_obj_rear;
		int[] AIR_INVISIBLE_ID = { R.id.air_set_ion, R.id.air_set_wind_up_down,
				R.id.air_set_wind_pall_down,
				R.id.air_set_ac_max,
				R.id.air_set_left_heat, R.id.air_set_right_heat};

		int[] VISIBLE_ID = {
//				R.id.air_set_ac_max,
				R.id.air_set_wind_up,
//				R.id.air_set_steer, 
				R.id.air_set_max_front,
				R.id.air_set_fornt_heat, 
				R.id.air_set_back_heat,
//				R.id.air_set_left_heat, R.id.air_set_right_heat,
//				R.id.air_set_rear, 
//				R.id.air_set_air_lock_rear,
//				R.id.air_set_left_chair_wind, R.id.air_set_right_chair_wind 
				};
		
		int[] INVISIBLE_ID_REAR = {
		        R.id.air_set_back_heat_rear,
		        R.id.air_set_fornt_heat_rear,
		        R.id.air_set_wind_up_down_rear,
		        R.id.air_set_wind_pall_down_rear,
		        R.id.air_set_wind_down_rear,
		        R.id.air_set_wind_up_rear,
		        R.id.air_set_wind_palle_rear,
		        R.id.air_set_cycle_btn_rear, 
		        R.id.air_set_left_heat_rear,
		        R.id.air_set_right_heat_rear, 
		        R.id.air_set_ac_rear,
		        R.id.air_set_auto_rear,
		        R.id.air_set_dual_rear
			};
	
	int[][] Menu = { 
			{ R.drawable.can_setting, R.string.main_canset },
//			{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_info, R.string.main_pm25 },
			{ R.drawable.can_air, R.string.main_carAir }, 
			};
	
	int[][] Menu_E6 = { 
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_pm25 }, 
			};

	int[][] Menu_Song = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_info, R.string.main_pm25 },
			{ R.drawable.can_air, R.string.main_carAir },
	};
	
	public HCYBYDQuanDecoder(Context mContext) {
		super(mContext);
		// TODO Auto-generated constructor stub
		this.mContext = mContext;
		air_obj = new AIR();
		air_obj_rear = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);
		air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
		//
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HCY_BYD_360){
			//原车带全景，不需要主机雷达界面
			mRadarVedioView = null;
		}else {
			mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
			mRadarVedioView.SetRadarDisplay(0, true);
		}

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mPM25Window = new BYD_PM25_Window(R.layout.byd_pm25_window);
		/*
		mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
		mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
		mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
		mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
		mRadarOnClick = new MyOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent  event) {
            	switch(event.getAction())
            	{
            	case MotionEvent.ACTION_DOWN:
            		if(isRightVideo)
            			return;
            		layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
            		layout_360_ctrl.setVisibility(View.VISIBLE);
            		layout_360_ctrl=null;
            		ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
            		camera_close.setVisibility(View.VISIBLE);
            		camera_close=null;
            		mRadarVedioView.getLayout().findViewById(R.id.camera_change).setVisibility(View.GONE);
            		mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right).setVisibility(View.GONE);
            		mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set).setVisibility(View.GONE);
            		myHandler.removeMessages(DISMISS_ICON);
            		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
            		break;
            	case MotionEvent.ACTION_MOVE:
            		break;
            	case MotionEvent.ACTION_UP:
            		break;
            	}
            
            }
        });
		*/
		//TPMS
		front_left_tpms=new TPMS(mContext);
		front_right_tpms=new TPMS(mContext);
		rear_left_tpms=new TPMS(mContext);
		rear_right_tpms=new TPMS(mContext);
		bk_tpms=new TPMS(mContext);
		//
		if (mCanbusData == null) {
			mCanbusData = new CanDataBYD();
		}
		//
		initSetting();
		//没有版本号,隐藏文字
		mCanbusData.CanVersion = "";
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, 0);
        //
		initGPS();
	}

	@Override
	public int[][] getMainMenuItemData() {
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HCY_BYD_E6) {
			return Menu_E6;
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HCY_BYD_Song){
			return Menu_Song;
		}
		return Menu;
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
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if(canActivity == null) {
			return;
		}
		if(imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}else if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}else if (imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(TpmsFragment.class.getName());
		}else if(imageID == R.drawable.can_info){
			canActivity.switchFragment(BYD_PM25_Fragment.class.getName());
		}
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanDataBYD();
		}
		return mCanbusData;
	}

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		//Util.printfByteBuff("XYG", pData, size);
		switch(pData[0]&0xFF){
		case 0x06://voice
			break;
		case 0x24:
			readBasicInfo(pData, size);
			break;
		case 0x28:
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			readAirInfo(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, 0);
			break;
		case 0x02:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HCY_BYD_E6){
				readE6AirInfo(pData, size);
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, 0);
			}
			break;
		case 0x1E:
		case 0x1d:
			readRadarInfo(pData, size);
			break;
		case 0x07:
			readSettingInfo(pData, size);
			break;
		case 0x15:
//			clearAngle();
			read360State(pData, size);
			break;
		case 0x14:
			readPm25Info(pData, size);
			break;
		case 0x20:
			readSWCInfo(pData, size);
			break;
		case 0x29:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HCY_BYD_360){
				return false;
			}
			readAngleInfo(pData, size);
			break;
		case 0x17:
//			clearAngle();
			if (SystemInfo.getInstance().hasAVM()) {
				return false;
			}
			readCameraState(pData, size);
			break;
		case 0x19://不做原车按键
//			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HCY_BYD_Song){
				//行驶设置
				readDriveSetInfo(pData);
//			}else {
//				readCarClick(pData, size);
//			}
			break;
		case 0x32:
		case 0x33:
			readTPMSInfo(pData);
			break;
		case 0x34:
			readDriveSetInfo(pData);
			break;

		}
		return false;
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte[] data = new byte[3];
		data[0] = (byte) 0x81;
		data[1] = (byte) 0x01;
		data[2] = (byte) 0x01;
		sendCmdToCan(data, data.length);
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
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x08:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x0A:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x0B:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
               mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x0C:// 电话键短按
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x0D://电话键长按
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
            	break;
            case 0x0F://音响长按
            	break;
            case 0x10:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
            	break;
            case 0x11:
            	break;
			case 0x12://S6实车：挂电话键
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
            case 0x13:
    			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
            	break;
            case 0x14:
            	break;
			case 0x20:
			case 0x35:
			case 0x0E://音响短按
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x30:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				break;
			case 0x31:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x36:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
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
        super.handleSWCLongPress();
    }
	
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		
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

	private int sendStartNum = 0;
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		if(sendStartNum < 20){
			sendStartNum ++;
			sendStringCmd("810101");
		}
		sendTimeInfo();
	}

	Time time = null;
	int old_minute = -1;
	private void sendTimeInfo() {
		time = new Time();
		time.setToNow();
		 if(old_minute==time.minute) {
			 time=null;
			 return;
		 }

		byte[] srcCmd = new byte[9];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x00;
		}
		srcCmd[0] = (byte) 0x76;
		srcCmd[1] = (byte) 0x07;
		srcCmd[2] = (byte) (time.year - 2000);
		srcCmd[3] = (byte) (time.month + 1);
		srcCmd[4] = (byte) time.monthDay;
		srcCmd[5] = (byte) time.hour;
		srcCmd[6] = (byte) time.minute;
		srcCmd[7] = (byte) time.second;
		srcCmd[8] = (byte) time.weekDay;
		old_minute=time.minute;
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd = null;
		time = null;
	}
	
	/**=========================air refresh Interface================================*/
	@Override
	public IAir getAirBean() {
		if (air_obj == null) {
			air_obj = new AIR();
		}
		return air_obj;
	}

	@Override
	public IAir getAirBean_rear(){
	    if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if (mAirView == null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		return mAirView;
	}

	@Override
	public CanAirWindowDisp getAirWindow_rear() {
		if (mAirView_rear == null) {
			mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
					air_obj_rear);
		}
		return mAirView_rear;
	}
	
	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte cmdByte[] = new byte[4];
		cmdByte[0] = (byte) 0xe0;
		cmdByte[1] = (byte) 0x02;
		cmdByte[2] = 0x00;
		cmdByte[3] = 0x00;
		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x01;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x01;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x17;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x17;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_max_front:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x16;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x16;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x15;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x15;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_dual:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x10;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x10;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fornt_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x13;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x13;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_back_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x14;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x14;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_cycle_btn:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x19;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x19;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_wind_down:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x08;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x08;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_wind_palle:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x07;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x07;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fan_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x0A;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x0A;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_fan_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x09;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x09;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_t_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x03;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x03;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_left_t_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x02;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x02;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_t_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x05;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x05;
				cmdByte[3] = 0x01;
			}
			break;
		case R.id.air_set_right_t_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				cmdByte[2] = 0x04;
				cmdByte[3] = 0x00;
			} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
				cmdByte[2] = 0x04;
				cmdByte[3] = 0x01;
			}
			break;
		}
		if (event.getAction() != MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte, cmdByte.length);
			cmdByte = null;
		}
		return super.callBackOnTouch(v, event);
	}

	/**===========================parse data =====================================*/
	
	// 车门数据有变化才刷新
	int old_door_data;
	private void readBasicInfo(byte[] pData, int size){
		mDoorView.mRear = Util.getData(pData[2], 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7);
		int nIsHasOneOpen = 
				mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[2], 3, 7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data = Util.getData(pData[2], 3, 7);
	}
	
	//
	private int old_outdoor_temp = 0;
	private int old_rear_air = 0;
	private void readAirInfo(byte[] pData, int size){
		
		air_obj.airPower(Util.getData(pData[2], 7));
		air_obj.AC(Util.getData(pData[2], 6));
		if (Util.getData(pData[2], 5) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[2], 5) == 1) {
			air_obj.cycleMode(1);
		}
		air_obj.autoMode(Util.getData(pData[2], 3));
		air_obj.dual(Util.getData(pData[2], 2));
//		air_obj.maxFront(Util.getData(pData[2], 1));
		air_obj.frontDisFog(Util.getData(pData[2], 1));
		air_obj.rearDisFog(Util.getData(pData[2], 0));
		air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3], 0, 3));
		
		if ((pData[4] & 0xFF) == 0x00) {
			air_obj.setLeftTemp("LO");
		} else if ((pData[4] & 0xFF) == 0x1F) {
			air_obj.setLeftTemp("HI");
		} else if( pData[4]>= 0x01 && pData[4]<=0x1D){
			float temp = pData[4]*0.5f + 17.5f;
			air_obj.setLeftTemp(temp + "℃");
		} else{
			air_obj.setLeftTemp("--");
		}
		
		if ((pData[5] & 0xFF) == 0x00) {
			air_obj.setRightTemp("LO");
		} else if ((pData[5] & 0xFF) == 0x1F) {
			air_obj.setRightTemp("HI");
		} else if( pData[5]>= 0x01 && pData[5]<=0x1D){
			float temp = pData[5]*0.5f + 17.5f;
			air_obj.setRightTemp(temp + "℃");
		} else{
			air_obj.setRightTemp("--");
		}
		
		if(Util.getData(pData[6], 7) == 1) {
			air_obj.setAutoLevel(3);
		} else {
			air_obj.setAutoLevel(0);
		}
		
		if(Util.getData(pData[6], 1) == 1){
			if ((pData[8] & 0xFF) == 0x00) {
				air_obj_rear.setLeftTemp("LO");
			} else if ((pData[8] & 0xFF) == 0x1F) {
				air_obj_rear.setLeftTemp("HI");
			} else if( (pData[8] & 0xFF)>= 0x01 && (pData[8] & 0xFF)<=0x1D){
				float temp = (pData[8]&0xFF)*0.5f + 17.5f;
				air_obj_rear.setLeftTemp(temp + "℃");
			} else{
				air_obj_rear.setLeftTemp("--");
			}
			air_obj_rear.setRightTemp("Rear");
			air_obj_rear.airPower(Util.getData(pData[9], 7));
			air_obj_rear.windMode(dealWindMode(Util.getData(pData[9], 5, 6)));
			air_obj_rear.autoMode(Util.getData(pData[9], 4));
			air_obj_rear.windLevelMax(7);
			air_obj_rear.windLevel(Util.getData(pData[9], 0,3));
		}
		
		if(old_outdoor_temp != (pData[7]&0xFF)){
			mCanbusData.outdoortemp = ((pData[7]&0xFF)*0.5 - 40.0f) + mServiceContext.getString(R.string.Centigrade);
			old_outdoor_temp = pData[7]&0xFF;
		}
		
		//rear info
		int rear_info = (pData[8]&0xFF) + (pData[9]&0xFF);
		if(old_rear_air != rear_info && Util.getData(pData[6], 1) == 1){
			//刷后空调
			if ((air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() >0)
					&& CanApp.air_show) {
			    if (mAirView.getShow()) {
	                mAirView.HideMsg();
	            }
	            mAirView_rear.Refresh();
			} else {
			    if (mAirView_rear.getShow()) {
	                mAirView_rear.HideMsg();
	            }
			}
			old_rear_air = rear_info;
		}else{
			//刷前空调
			if(Util.isPort()){
				if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
						&& CanApp.air_show) {
				    if (mAirView_rear.getShow()) {
		                mAirView_rear.HideMsg();
		            }
		            mAirView.Refresh();
				} else {
				    if (mAirView.getShow()) {
		                mAirView.HideMsg();
		            }
				}
			}else{//横屏
				if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
						&& CanApp.air_show) {
				    if (mAirView_rear.getShow()) {
		                mAirView_rear.HideMsg();
		            }
		            mAirView.Refresh();
				} else {
				    if (mAirView.getShow()) {
		                mAirView.HideMsg();
		            }
				}
			}
		}

	}
	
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
	
	
	private void readRadarInfo(byte[] pData, int size){
		if(mRadarVedioView == null){
			return;
		}
		if (pData[0] == 0x1e) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
		}
		if (pData[0] == 0x1d) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
		}
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
	}
	
	private int getRadarLevel(int data){
		int result = 8;
		if(data == 1) {
			result = 7;
		} else if(data == 2) {
			result = 5;
		} else if(data == 3) {
			result = 3;
		} else if(data == 4) {
			result = 1;
		}
		return result;
	}

	//0x15全景
	private void read360State(byte[] pData, int size){
		/*
		int state = Util.getData(pData[2], 0, 3);
		if(state == 2){
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_p);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
		}else if(state == 3){
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_p);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
		}else if(state == 4){
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_p);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
		}else if(state == 5){
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_p);
		}else{
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
		}
		if(Util.getData(pData[2], 7) == 1){
			//仅在全景状态时刷新按键
			mRadarVedioView.RefreshWithoutTimeout();
		}
		*/
		if(!isRightVideo) {//右视关闭时才处理全景
			if (Util.getData(pData[2], 7) == 1) {
				handle360Video(true);
				is360 = true;
			} else if (is360) {
				handle360Video(false);
				is360 = false;
			}
		}
	}
	
	private void readSWCInfo(byte[] pData, int size){
		if(pData[3] == 0x01){
			handleSWCPress(pData[2]&0xFF);
		} else if(pData[3] == 0x00){
			handleSWCRelease(mCurrentSWCKeyCode);
			prekeycode = 0x00;
		}
	}
	
	private void readAngleInfo(byte[] pData, int size){
		int eps = 0;
		int direction = 0;
		eps = Util.get2byteToInt(pData[3], pData[2]);
		if(Util.getData(pData[3], 7) == 1){
			direction = -1;//right
			eps = (65536 - eps)/107;
			
		}else{
			direction = 1;//left
			eps = eps/107;
		}
		if(eps > 54) {
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}
	
	private void clearAngle(){
		CanRadarVedioWindow.getInst().UpdateBackCarView(-1, (char) 0);//
	}

	//0x17全景和右视 S6高配
	private void readCameraState(byte[] pData, int size){
		//售后 20210601 8257平台 360 不走原车。
		if(SystemInfo.getInstance().isAC8257()
		&&Util.isCloseRightVideo()){
			return;
		}
		if(!isRightVideo){//当前右视关，才允许处理全景
			Log.i(TAG,"handle360Video--");
			if(Util.getData(pData[2], 6) == 1){
				handle360Video(true);
				is360 = true;
			} else if(is360){
				handle360Video(false);
				is360 = false;
			}
		}
		if(!is360) {//当前全景关，才允许处理右视
			if (Util.getData(pData[2], 7) == 1) {
				handleRightVideo(true);
				isRightVideo = true;
			}
			else if(isRightVideo){
				handleRightVideo(false);
				isRightVideo = false;
			}
		}
	}
	
	public final static int SWITCH_TO_AIR_FRAG = 20190601;
	public final static int SWITCH_TO_PM25_FRAG = 20190602;
	private void readCarClick(byte[] pData, int size){
		if(pData[2] == 0x01){//pm2.5
			Util.goToFragment(mServiceContext,BYD_PM25_Fragment.class.getName());
//			if(!isForeground(mContext, "CanActivity")){
//                Intent i = new Intent(mContext.getApplicationContext(), CanActivity.class);
//                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                mContext.startActivity(i);
//            }
//            mHandler.postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    NotifyUI(mCanbusData, SWITCH_TO_PM25_FRAG);
//                }
//            }, 500);
		}else if(pData[2] == 0x05){//air
			Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
//			if(!isForeground(mContext, "CanActivity")){
//                Intent i = new Intent(mContext.getApplicationContext(), CanActivity.class);
//                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                mContext.startActivity(i);
//            }
//            mHandler.postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    NotifyUI(mCanbusData, SWITCH_TO_AIR_FRAG);
//                }
//            }, 500);
		}
	}
	
	/**
     * 判断某个界面是否在前台
     *
     * @param context   Context
     * @param className 界面的类名
     * @return 是否在前台显示
     */
    @SuppressWarnings("deprecation")
    public static boolean isForeground(Context context, String className) {
        if (context == null || TextUtils.isEmpty(className)) {
	        return false;
        }
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> list = am.getRunningTasks(1);
        for (ActivityManager.RunningTaskInfo taskInfo : list) {
            if (taskInfo.topActivity.getShortClassName().contains(className)) { // 说明它已经启动了
                return true;
            }
        }
        return false;
    }
	
	/**=======================360 UI======================================*/
	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	class MyOnClick implements RadarOnClick{

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub

			switch (v.getId()) {
			case R.id.camera_change:
			case R.id.crtl_360_front:
			case R.id.crtl_360_rear:
			case R.id.crtl_360_left:
			case R.id.crtl_360_right:
			case R.id.crtl_360_left_right:
			case R.id.crtl_360_vision_set:
				break;
			case R.id.camera_close:
				handle360Video(false);
				is360 = false;
//	            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
//	   			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
//	   			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
//	   			mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
				break;
			case R.id.btn_hide_right_radar:
				if(mRadarVedioView != null) {
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
				}
                break;
            case R.id.btn_show_right_radar:
				if(mRadarVedioView != null) {
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
				}
                break;   
			default:
				break;
			}
			myHandler.removeMessages(DISMISS_ICON);
       		myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}
	
	private void dialog(int textId)
	{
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
	
	private static final  int DIALOG_SHOW=1;
	private static final int DISMISS_ICON=2;
	Handler myHandler =new Handler()
	{
		@Override
		public void handleMessage(Message msg) {
			switch(msg.what)
			{
			case DIALOG_SHOW:
				dialog(msg.arg1);
				break;
			case DISMISS_ICON:
				if(mRadarVedioView == null){
					return;
				}
				layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl=null;
				imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				camera_close=null;
				break;
			}
		};
	};

	/**======================setting UI =====================================*/
	
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();
	
	ISettingItem item_window_up = new SettingItem();
	ISettingItem item_window_down = new SettingItem();
	ISettingItem item_window_lock = new SettingItem();
	ISettingItem item_window_unlock = new SettingItem();
	//
	ISettingItem item_drive_turn = new SettingItem();
	ISettingItem item_drive_energy = new SettingItem();
	ISettingItem item_drive_charge = new SettingItem();
	ISettingItem item_drive_SOC = new SettingItem();
	ISettingItem item_drive_road = new SettingItem();
	
	private void initSetting() {

		item_window_up.setItemTitleRid(R.string.byd_remote_window_up);
		item_window_up.setItemTitle(getStr(R.string.byd_remote_window_up));
		item_window_up.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_window_up.setShowValue(getStr(R.string.HDF1_OFF));
		//
		item_window_down.setItemTitleRid(R.string.byd_remote_window_down);
		item_window_down.setItemTitle(getStr(R.string.byd_remote_window_down));
		item_window_down.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_window_down.setShowValue(getStr(R.string.HDF1_OFF));
		//
		item_window_lock.setItemTitleRid(R.string.byd_longclick_lock_window);
		item_window_lock.setItemTitle(getStr(R.string.byd_longclick_lock_window));
		item_window_lock.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_window_lock.setShowValue(getStr(R.string.HDF1_OFF));
		//
		item_window_unlock.setItemTitleRid(R.string.byd_longclick_unlock_window);
		item_window_unlock.setItemTitle(getStr(R.string.byd_longclick_unlock_window));
		item_window_unlock.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_window_unlock.setShowValue(getStr(R.string.HDF1_OFF));
		//
		item_drive_turn.setItemTitleRid(R.string.TurnDirectionHelpingMode);
		item_drive_turn.setItemTitle(getStr(R.string.TurnDirectionHelpingMode));
		item_drive_turn.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_drive_turn.setShowValue(getStr(R.string.Sports));
		//
		item_drive_energy.setItemTitleRid(R.string.energy_feedback_strength);
		item_drive_energy.setItemTitle(getStr(R.string.energy_feedback_strength));
		item_drive_energy.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_drive_energy.setShowValue(getStr(R.string.standard_feedback));
		//
		item_drive_charge.setItemTitleRid(R.string.charging_lock_working_mode);
		item_drive_charge.setItemTitle(getStr(R.string.charging_lock_working_mode));
		item_drive_charge.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_drive_charge.setShowValue(getStr(R.string.start_guard));
		//
		item_drive_SOC.setItemTitleRid(R.string.SOC_balance_point);
		item_drive_SOC.setItemTitle(getStr(R.string.SOC_balance_point));
		item_drive_SOC.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_drive_SOC.setShowValue("15");//15~70
		//
		item_drive_road.setItemTitle(getStr(R.string.road_mode_options));
		String[][] str1 = {
				{getStr(R.string.normal_mode),getStr(R.string.grass_sand_snow_land),getStr(R.string.mud_land),getStr(R.string.sand_land)},
				{"850101","850102","850103","850104"}
		};
		item_drive_road.setItemDialogStr(str1);

		settingList.clear();
		//
		settingList = addToSettingItem(settingList, item_window_up);
		settingList = addToSettingItem(settingList, item_window_down);
		settingList = addToSettingItem(settingList, item_window_lock);
		settingList = addToSettingItem(settingList, item_window_unlock);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HCY_BYD_Song) {
			settingList = addToSettingItem(settingList, item_drive_turn);
			settingList = addToSettingItem(settingList, item_drive_energy);
			settingList = addToSettingItem(settingList, item_drive_charge);
			settingList = addToSettingItem(settingList, item_drive_SOC);
			settingList = addToSettingItem(settingList, item_drive_road);
		}
		//
		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}
	
	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickLeft(iSettingItem);
		//行驶设置
		if(iSettingItem.getItemTitle().equals(getStr(R.string.TurnDirectionHelpingMode))
		|| iSettingItem.getItemTitle().equals(getStr(R.string.energy_feedback_strength))
		|| iSettingItem.getItemTitle().equals(getStr(R.string.charging_lock_working_mode))
		|| iSettingItem.getItemTitle().equals(getStr(R.string.SOC_balance_point))) {
			byte[] data = new byte[4];
			data[0] = (byte) 0x82;
			data[1] = 0x02;
			if (iSettingItem.getItemTitle().equals(getStr(R.string.TurnDirectionHelpingMode))) {

				if (driveTurn == 0) {
					driveTurn = 1;
					item_drive_turn.setShowValue(getStr(R.string.Comfort));
				} else {
					driveTurn = 0;
					item_drive_turn.setShowValue(getStr(R.string.Sports));
				}
			}
			if (iSettingItem.getItemTitle().equals(getStr(R.string.energy_feedback_strength))) {

				if (driveEnergy == 0) {
					driveEnergy = 1;
					item_drive_energy.setShowValue(getStr(R.string.bigger_feedback));
				} else {
					driveEnergy = 0;
					item_drive_energy.setShowValue(getStr(R.string.standard_feedback));
				}
			}
			if (iSettingItem.getItemTitle().equals(getStr(R.string.charging_lock_working_mode))) {

				if (driveCharge == 0) {
					driveCharge = 1;
					item_drive_charge.setShowValue(getStr(R.string.stop_guard));
				} else {
					driveCharge = 0;
					item_drive_charge.setShowValue(getStr(R.string.start_guard));
				}
			}
			if (iSettingItem.getItemTitle().equals(getStr(R.string.SOC_balance_point))) {

				if (driveSoc > 15) {
					driveSoc -= 1;
					item_drive_SOC.setShowValue(""+driveSoc);
				}
			}
			data[2] = (byte)(2*driveTurn + 4*driveEnergy + 8*driveCharge);
			data[3] = (byte)driveSoc;
			sendCmdToCan(data, data.length);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			return;
		}
		//车窗设定
		byte cmdArr[]=new byte[3];
		cmdArr[0]=(byte) 0x79;
		cmdArr[1]=0x01;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_remote_window_up))) {
			if(item_window_up.getShowValue().equals(getStr(R.string.HDF1_OFF))){
				windowup = 1;
				item_window_up.setShowValue(getStr(R.string.HDF1_ON));
			}else{
				windowup = 0;
				item_window_up.setShowValue(getStr(R.string.HDF1_OFF));
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_remote_window_down))) {
			if(item_window_down.getShowValue().equals(getStr(R.string.HDF1_OFF))){
				windowdown = 1;
				item_window_down.setShowValue(getStr(R.string.HDF1_ON));
			}else{
				windowdown = 0;
				item_window_down.setShowValue(getStr(R.string.HDF1_OFF));
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_longclick_lock_window))) {
			if(item_window_lock.getShowValue().equals(getStr(R.string.HDF1_OFF))){
				windowlock = 1;
				item_window_lock.setShowValue(getStr(R.string.HDF1_ON));
			}else{
				windowlock = 0;
				item_window_lock.setShowValue(getStr(R.string.HDF1_OFF));
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_longclick_unlock_window))) {
			if(item_window_unlock.getShowValue().equals(getStr(R.string.HDF1_OFF))){
				windowunlock = 1;
				item_window_unlock.setShowValue(getStr(R.string.HDF1_ON));
			}else{
				windowunlock = 0;
				item_window_unlock.setShowValue(getStr(R.string.HDF1_OFF));
			}
		}
		cmdArr[2] = (byte)(128*windowup + 64*windowdown + 8*windowlock + 4*windowunlock);
		sendCmdToCan(cmdArr, cmdArr.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}
	
	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickRight(iSettingItem);
		//行驶设置
		if(iSettingItem.getItemTitle().equals(getStr(R.string.TurnDirectionHelpingMode))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.energy_feedback_strength))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.charging_lock_working_mode))
				|| iSettingItem.getItemTitle().equals(getStr(R.string.SOC_balance_point))) {
			byte[] data = new byte[4];
			data[0] = (byte) 0x82;
			data[1] = 0x02;
			if (iSettingItem.getItemTitle().equals(getStr(R.string.TurnDirectionHelpingMode))) {

				if (driveTurn == 0) {
					driveTurn = 1;
					item_drive_turn.setShowValue(getStr(R.string.Comfort));
				} else {
					driveTurn = 0;
					item_drive_turn.setShowValue(getStr(R.string.Sports));
				}
			}
			if (iSettingItem.getItemTitle().equals(getStr(R.string.energy_feedback_strength))) {

				if (driveEnergy == 0) {
					driveEnergy = 1;
					item_drive_energy.setShowValue(getStr(R.string.bigger_feedback));
				} else {
					driveEnergy = 0;
					item_drive_energy.setShowValue(getStr(R.string.standard_feedback));
				}
			}
			if (iSettingItem.getItemTitle().equals(getStr(R.string.charging_lock_working_mode))) {

				if (driveCharge == 0) {
					driveCharge = 1;
					item_drive_charge.setShowValue(getStr(R.string.stop_guard));
				} else {
					driveCharge = 0;
					item_drive_charge.setShowValue(getStr(R.string.start_guard));
				}
			}
			if (iSettingItem.getItemTitle().equals(getStr(R.string.SOC_balance_point))) {

				if (driveSoc < 0x46) {
					driveSoc += 1;
					item_drive_SOC.setShowValue(""+driveSoc);
				}
			}
			data[2] = (byte)(2*driveTurn + 4*driveEnergy + 8*driveCharge);
			data[3] = (byte)driveSoc;
			sendCmdToCan(data, data.length);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			return;
		}
		//车窗设定
		byte cmdArr[]=new byte[3];
		cmdArr[0]=(byte) 0x79;
		cmdArr[1]=0x01;
		if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_remote_window_up))) {
			if(item_window_up.getShowValue().equals(getStr(R.string.HDF1_OFF))){
				windowup = 1;
				item_window_up.setShowValue(getStr(R.string.HDF1_ON));
			}else{
				windowup = 0;
				item_window_up.setShowValue(getStr(R.string.HDF1_OFF));
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_remote_window_down))) {
			if(item_window_down.getShowValue().equals(getStr(R.string.HDF1_OFF))){
				windowdown = 1;
				item_window_down.setShowValue(getStr(R.string.HDF1_ON));
			}else{
				windowdown = 0;
				item_window_down.setShowValue(getStr(R.string.HDF1_OFF));
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_longclick_lock_window))) {
			if(item_window_lock.getShowValue().equals(getStr(R.string.HDF1_OFF))){
				windowlock = 1;
				item_window_lock.setShowValue(getStr(R.string.HDF1_ON));
			}else{
				windowlock = 0;
				item_window_lock.setShowValue(getStr(R.string.HDF1_OFF));
			}
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_longclick_unlock_window))) {
			if(item_window_unlock.getShowValue().equals(getStr(R.string.HDF1_OFF))){
				windowunlock = 1;
				item_window_unlock.setShowValue(getStr(R.string.HDF1_ON));
			}else{
				windowunlock = 0;
				item_window_unlock.setShowValue(getStr(R.string.HDF1_OFF));
			}
		}
		
		cmdArr[2] = (byte)(128*windowup + 64*windowdown + 8*windowlock + 4*windowunlock);
		sendCmdToCan(cmdArr, cmdArr.length);
		
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
		cmdArr=null;
	}
	
	int windowup = 0;
	int windowdown = 0;
	int windowlock = 0;
	int windowunlock = 0;
	//0x07 全景&右视
	private void readSettingInfo(byte[] pData, int size){
		windowup = Util.getData(pData[2], 7);
		windowdown = Util.getData(pData[2], 6);
		windowlock = Util.getData(pData[2], 3);
		windowunlock = Util.getData(pData[2], 2);
		if(windowup == 1){
			item_window_up.setShowValue(getStr(R.string.HDF1_ON));
		}else{
			item_window_up.setShowValue(getStr(R.string.HDF1_OFF));
		}
		if(windowdown == 1){
			item_window_down.setShowValue(getStr(R.string.HDF1_ON));
		}else{
			item_window_down.setShowValue(getStr(R.string.HDF1_OFF));
		}
		if(windowlock == 1){
			item_window_lock.setShowValue(getStr(R.string.HDF1_ON));
		}else{
			item_window_lock.setShowValue(getStr(R.string.HDF1_OFF));
		}
		if(windowunlock == 1){
			item_window_unlock.setShowValue(getStr(R.string.HDF1_ON));
		}else{
			item_window_unlock.setShowValue(getStr(R.string.HDF1_OFF));
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);

		if(!isRightVideo){//右视关闭，才能处理全景
			if (Util.getData(pData[3], 6) == 1) {//全景打开
				handle360Video(true);
				is360 = true;
			}else if(is360){//全景已经开了才去关闭
				handle360Video(false);
				is360 = false;
			}
		}
		if(!is360){//全景关闭，才能处理右视
			if (Util.getData(pData[3], 7) == 1) {//右视打开
				handleRightVideo(true);
				isRightVideo = true;
			}else if(isRightVideo){//右视已经开了才去关闭
				handleRightVideo(false);
				isRightVideo = false;
			}
		}
	}
	
	
	/**==============================PM2.5===============================================*/
	//部分为设置项
	//部分为显示内容
	//有个弹窗报警
	private int prePM25Warn = 0;
	private void readPm25Info(byte[] pData, int size){
		mCanbusData.setACCCheck = Util.getData(pData[2], 7);//上电检测
		//开窗检测
		mCanbusData.setDoorCheck = Util.getData(pData[2], 5);//开门检测
		mCanbusData.set30minCheck = Util.getData(pData[2], 4);//定时检测

		//高低位
		mCanbusData.valueCarInner = Util.get2byteToInt((byte)(pData[4]&0x0F), pData[3]);
		mCanbusData.valueCarOuter = Util.getData(pData[5], 4, 7)*256 +Util.getData(pData[5], 0, 3)*16 + Util.getData(pData[4], 4,7);

		mCanbusData.rankCarInner = Util.getData(pData[6], 0, 2);
		mCanbusData.rankCarOuter = Util.getData(pData[6], 3, 5);
		
		mCanbusData.setCarInnerCheck = Util.getData(pData[6], 6);
		mCanbusData.setCarOuterCheck = Util.getData(pData[6], 7);

		mCanbusData.showOnlyValue = Util.getData(pData[2],0,1);
		mCanbusData.highAlarmValue = Util.getData(pData[2],2,3);
		//
		if(Util.getData(pData[7], 0, 2) == 1 && prePM25Warn != 1){
			mPM25Window.hcnSendEmptyMessage(CanWindowBase.MessageShow);
		}
		prePM25Warn = Util.getData(pData[7], 0, 2);
		//
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	//
	private void readE6AirInfo(byte[] pData, int size){
		
		air_obj.airPower(Util.getData(pData[2], 7));
		air_obj.AC(Util.getData(pData[2], 6));
		air_obj.autoMode(Util.getData(pData[2], 4));
		if (Util.getData(pData[2], 2, 3) == 0) {
			air_obj.cycleMode(2);//out
		} else if (Util.getData(pData[2], 5) == 1) {
			air_obj.cycleMode(1);//in
		}
		air_obj.rearDisFog(Util.getData(pData[2], 1));
		air_obj.frontDisFog(Util.getData(pData[3], 5));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3], 0, 4));
		
		air_obj.windMode(dealE6WindMode(Util.getData(pData[4], 4, 6)));
		
		if ((pData[5] & 0xFF) == 0x00) {
			air_obj.setLeftTemp("LO");
		} else if ((pData[5] & 0xFF) == 0xFF) {
			air_obj.setLeftTemp("HI");
		} else if( (pData[5] & 0xFF)>= 0x12 && (pData[5] & 0xFF)<=0x20){
			float temp = (pData[5]&0xFF);
			air_obj.setLeftTemp(temp + "℃");
		} else{
			air_obj.setLeftTemp("--");
		}

		air_obj.setRightTemp("IN. "+((pData[6]&0xFF) - 128)+"℃");
		
		mCanbusData.outdoortemp = ((pData[7]&0xFF) - 128)+"℃";
		
		if(Util.isPort()){
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
					&& CanApp.air_show) {
			    if (mAirView_rear.getShow()) {
	                mAirView_rear.HideMsg();
	            }
	            mAirView.Refresh();
			} else {
			    if (mAirView.getShow()) {
	                mAirView.HideMsg();
	            }
			}
		}else{
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
					&& CanApp.air_show) {
			    if (mAirView_rear.getShow()) {
	                mAirView_rear.HideMsg();
	            }
	            mAirView.Refresh();
			} else {
			    if (mAirView.getShow()) {
	                mAirView.HideMsg();
	            }
			}
		}
	}
	
	private int dealE6WindMode(int data) {
		switch (data) {
		case 0x00:
			return 0;
		case 0x01:
			return MyContants.WM_PARALLEL;
		case 0x02:
			return MyContants.WM_DOWN;
		case 0x03:
			return MyContants.WM_PARALLEL_DOWN;
		case 0x04:
			return MyContants.WM_UP;
		case 0x05:
			return MyContants.WM_UP_PARALLEL;
		case 0x06:
			return MyContants.WM_UP_DOWN;
		case 0x07:
			return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return 0;
	}

	private int driveTurn, driveEnergy, driveCharge = 0;
	private int driveSoc = 15;
	private void readDriveSetInfo(byte[] pData){
		if(pData[0] == 0x19){
			driveTurn = Util.getData(pData[2], 1);
			driveEnergy = Util.getData(pData[2], 2);
			driveCharge = Util.getData(pData[2], 3);
			driveSoc = pData[3]&0xFF;
			if (driveTurn == 0) {
				item_drive_turn.setShowValue(getStr(R.string.Sports));
			} else {
				item_drive_turn.setShowValue(getStr(R.string.Comfort));
			}
			if (driveEnergy == 0) {
				item_drive_energy.setShowValue(getStr(R.string.standard_feedback));
			} else {
				item_drive_energy.setShowValue(getStr(R.string.bigger_feedback));
			}
			if (driveCharge == 0) {
				item_drive_charge.setShowValue(getStr(R.string.start_guard));
			} else {
				item_drive_charge.setShowValue(getStr(R.string.stop_guard));
			}
			item_drive_SOC.setShowValue(""+driveSoc);
		}
		if(pData[0] == 0x34){
			item_drive_road.setItemIndex(Util.getData(pData[2],0,3));
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	//胎压相关
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();

	@Override
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	String flPress = "";
	String frPress = "";
	String rlPress = "";
	String rrPress = "";
	String flTemp = "";
	String frTemp = "";
	String rlTemp = "";
	String rrTemp = "";
	private void readTPMSInfo(byte[] pData){
		//读取胎压
		if(pData[0] == 0x32){
			int pa = Util.get2byteToInt((byte)(pData[3]&0x0F),pData[2]);
			if(pa > 4094){
				flPress = "error";
			}else {
				flPress = pa + " kPa";
			}
			pa = Util.get2byteToInt((byte)(pData[5]&0x0F),pData[4]);
			if(pa > 4094){
				frPress = "error";
			}else {
				frPress = pa + " kPa";
			}
			pa = Util.get2byteToInt((byte)(pData[7]&0x0F),pData[6]);
			if(pa > 4094){
				rlPress = "error";
			}else {
				rlPress = pa + " kPa";
			}
			pa = Util.get2byteToInt((byte)(pData[9]&0x0F),pData[8]);
			if(pa > 4094){
				rrPress = "error";
			}else {
				rrPress = pa + " kPa";
			}
		}
		//读取胎温
		if(pData[0] == 0x33){
			int temp = Util.get2byteToInt((byte)(pData[3]&0x0F),pData[2]);
			if(temp > 0xFFE){
				flTemp = "error";
			}else{
				flTemp = String.format("%.1f", temp * 0.1f - 40) + "℃";
			}
			temp = Util.get2byteToInt((byte)(pData[5]&0x0F),pData[4]);
			if(temp > 0xFFE){
				frTemp = "error";
			}else{
				frTemp = String.format("%.1f", temp * 0.1f - 40) + "℃";
			}
			temp = Util.get2byteToInt((byte)(pData[7]&0x0F),pData[6]);
			if(temp > 0xFFE){
				rlTemp = "error";
			}else{
				rlTemp = String.format("%.1f", temp * 0.1f - 40) + "℃";
			}
			temp = Util.get2byteToInt((byte)(pData[9]&0x0F),pData[8]);
			if(temp > 0xFFE){
				rrTemp = "error";
			}else{
				rrTemp = String.format("%.1f", temp * 0.1f - 40) + "℃";
			}
		}

		tpmsList.clear();
		//前左
		front_left_tpms.setTempStr(flTemp);
		front_left_tpms.setPressureStr(flPress);
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		front_left_tpms.setTyrePressMsg("");
		tpmsList.add(front_left_tpms);
		//前右
		front_right_tpms.setTempStr(frTemp);
		front_right_tpms.setPressureStr(frPress);
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		front_right_tpms.setTyrePressMsg("");
		tpmsList.add(front_right_tpms);
		//后左
		rear_left_tpms.setTempStr(rlTemp);
		rear_left_tpms.setPressureStr(rlPress);
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		rear_left_tpms.setTyrePressMsg("");
		tpmsList.add(rear_left_tpms);
		//后右
		rear_right_tpms.setTempStr(rrTemp);
		rear_right_tpms.setPressureStr(rrPress);
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		rear_right_tpms.setTyrePressMsg("");
		tpmsList.add(rear_right_tpms);
		//备胎
		bk_tpms.setPressureStr("");
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
		bk_tpms.setTyrePressMsg("");
		tpmsList.add(bk_tpms);
		//刷新
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}

	//GPS,获取海拔高度发送
	@Override
	public void handleGPS(Location location) {
		super.handleGPS(location);
		if (location == null) {
			Log.v("GPS", "gps location null");
			return;
		}
		if(location.hasAltitude()) {
			double altitude = location.getAltitude();
			Log.v("GPS", "altitude = "+altitude);
			byte[] data = new byte[6];
			data[0] = (byte) 0xCA;
			data[1] = (byte) 0x04;
			data[2] = 0x00;//方位信息数据
			//小数部分，保留1位
			int decimal = (int) ((altitude - (int)altitude)*10);
			if(decimal < 0){
				decimal = -decimal;
			}
			data[3] = (byte) (16*decimal);
			//整数部分
			int integer = (int) altitude;
			if(altitude >= 0){
				data[4] = (byte) integer;
				data[5] = (byte) (0xC0 + (integer>>8)&0x3F);
			}else{
				integer = -integer;
				data[4] = (byte) integer;
				data[5] = (byte) (0x80 + (integer>>8)&0x3F);
			}
			sendCmdToCan(data, data.length);
		}else{
			Log.v("GPS", "gps location.hasAltitude() = false");
		}
	}

}
