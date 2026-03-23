package com.hcn.autocan.raise.brilliance;

import java.io.UnsupportedEncodingException;

import java.util.ArrayList;
import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.raise.Peugeot.Decoder_Raise_Peugeot;
import com.hcn.common.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.LogUtil;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;


public class Brilliance_Raise_DataDecorder extends CanDataBaseDecorder {
	private String TAG = "AutoCan_Brilliance";
	SharedPreferencesUtil mSharedPreferencesUtil = null;
	int[][] MenuItemData = {	
			{ R.drawable.can_setting, R.string.main_canset }  };

    boolean mfirstPowerChang = true;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>(); 

	CanbusData_brilliance mCanbusData = null;
	private FrontRadarWindow mFrontRadarView = null;
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    int[][] MenuItemData_AIR = {
            { R.drawable.can_setting, R.string.main_canset } ,
            { R.drawable.can_air, R.string. main_carAir },
    };
	int[][] MenuItemData_360 = {
			{ R.drawable.can_setting, R.string.main_canset } ,
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
	};

	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_wind_up_down,
			R.id.air_set_dual,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_auto,
            R.id.air_set_wind_mode,
	};
	int[] VISIBLE_ID = {
			R.id.air_set_air_off_on,
            R.id.air_set_ac_max,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
	};
	int[] AIR_INVISIBLE_ID_06 = {
			R.id.air_set_wind_up_down,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_mode,
	};

	public Brilliance_Raise_DataDecorder(Context context) {
		// // TODO Auto-generated constructor stub
		super(context);
		mCanbusData = new CanbusData_brilliance();

		air_obj = new AIR();
		air_obj.setVisibleID(VISIBLE_ID);
		if(AutoCanBusType.eCBT_RAISE_BRILLIANCE_06 == CanApp.getCanBusType()) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_06);
		}else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		}
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		if(AutoCanBusType.eCBT_RAISE_BRILLIANCE_05 == CanApp.getCanBusType()
		|| AutoCanBusType.eCBT_RAISE_BRILLIANCE_06 == CanApp.getCanBusType()){
			mRadarVedioView.SetRadarDisplay(0, true);
		}else {
			mRadarVedioView.SetRadarDisplay(2, true);
		}
		if (AutoCanBusType.eCBT_RAISE_BRILLIANCE_01 == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_BRILLIANCE_05 == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_BRILLIANCE_06 == CanApp.getCanBusType()) {
			initSet();
		}

		if(AutoCanBusType.eCBT_RAISE_BRILLIANCE_06 == CanApp.getCanBusType()) {
			mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
			mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent  event) {
					switch(event.getAction()) {
						case MotionEvent.ACTION_DOWN:
							layout_360_ctrl = (LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
							layout_360_ctrl.setVisibility(View.VISIBLE);
							layout_360_ctrl = null;
							imgv = (ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
							imgv.setVisibility(View.GONE);
							bt_frontView_normal = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
							bt_frontView_normal.setVisibility(View.VISIBLE);
							bt_rearView_normal = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
							bt_rearView_normal.setVisibility(View.VISIBLE);
							bt_leftView_normal = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
							bt_leftView_normal.setVisibility(View.VISIBLE);
							bt_rightView_normal = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
							bt_rightView_normal.setVisibility(View.VISIBLE);
							bt_frontView_enlarge = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
							bt_frontView_enlarge.setVisibility(View.VISIBLE);
							bt_rearView_enlarge = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
							bt_rearView_enlarge.setVisibility(View.VISIBLE);
							bt_frontView_normal.setText(getStr(R.string.str_baic_front) + getStr(R.string.ODB_Normal));
							bt_rearView_normal.setText(getStr(R.string.str_baic_rear) + getStr(R.string.ODB_Normal));
							bt_leftView_normal.setText(getStr(R.string.str_baic_left) + getStr(R.string.ODB_Normal));
							bt_rightView_normal.setText(getStr(R.string.str_baic_right) + getStr(R.string.ODB_Normal));
							bt_frontView_enlarge.setText(getStr(R.string.str_baic_front) + getStr(R.string.str_baic_amplification));
							bt_rearView_enlarge.setText(getStr(R.string.str_baic_rear) + getStr(R.string.str_baic_amplification));
							ImageButton camera_close = (ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
							camera_close.setVisibility(View.VISIBLE);
							camera_close = null;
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
	}
	
	@Override
	public int[][] getMainMenuItemData() {
	
		// TODO Auto-generated method stub
		LogUtil.i(TAG, "getMainMenuItemData cartype" + CanApp.getCanBusType());
		if (AutoCanBusType.eCBT_RAISE_BRILLIANCE_01 == CanApp.getCanBusType()) {
			return MenuItemData;
		}else if (AutoCanBusType.eCBT_RAISE_BRILLIANCE_05 == CanApp.getCanBusType()) {
            return MenuItemData_AIR;
		}else if (AutoCanBusType.eCBT_RAISE_BRILLIANCE_06 == CanApp.getCanBusType()) {
			return MenuItemData_360;
		}
		return null;

	}

	private byte[] airArr = null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch (pData[0]) {
		case 0x02:
			if ((pData[2] & 0xFF) != 0x15 && (pData[2] & 0xFF) != 0x16) {
				if ((pData[3] & 0xff) == 1) {
					handleSWCPress(pData[2] & 0xFF);
				} else if ((pData[3] & 0xff) == 2) {
		
					//handleSWCContinuePress();

				} else {
					handleSWCRelease(mCurrentSWCKeyCode);
				}
			} else {
				handleKnob(pData);
			}
			break;
		case 0x03:
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr = pData;
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, 0);
			break;
		case 0x04:
			ReadSetinfo(pData, size);
			break;
		case 0x06:
			ReadDoorInfo(pData, size);
			break;
		case 0x07:
		case 0x08:
			ReadRadarInfo(pData, size);
			break;
		case 0x0A:
			ReadAngleInfo(pData, size);
			break;
		case 0x0F:
			sendBtHistoryToCanbox();
			break;
		case 0x20:
			read360State(pData, size);
			break;
		case 0x7f:// version
			updateVersionInfo(mCanbusData,pData, size);
			break;
		}
		return false;
	}
	
	 private void ReadAngleInfo(byte[] pData, int size)
	 {
		 int eps=0;
		 int direction = 0;
		 if (pData[2] == 0) {
			 direction = -1;
		 }else {
			 direction = 1;
		 }
		 eps =Util.get2byteToInt(pData[4], pData[3]);
		 eps = eps*58/0x1520;
		 if (direction != 0) {
			 CanRadarVedioWindow.getInst().UpdateBackCarView(direction,(char) eps);//
		 } 
	 }
	
	 private void ReadDoorInfo(byte[] pData, int size){	
		  boolean isDoorChang = false;
			if (mDoorView.mFront != Util.getData(pData[2], 2, 2) ||
			    mDoorView.mRear != Util.getData(pData[2], 3, 3)||
			    mDoorView.mFrontLeft != Util.getData(pData[2], 6, 6)||
			    mDoorView.mFrontRight != Util.getData(pData[2], 7, 7)||
			    mDoorView.mRearLeft != Util.getData(pData[2], 4, 4)||
			    mDoorView.mRearRight != Util.getData(pData[2], 5, 5)) {
				isDoorChang = true;
				
			}
			if (mfirstPowerChang) {
				isDoorChang = true;
				mfirstPowerChang = false;
			}
	    	mDoorView.mFront = Util.getData(pData[2], 2, 2);
	  		mDoorView.mRear = Util.getData(pData[2], 3, 3);
	  		mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
	  		mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);
	  		mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
	  		mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
	  		
	  		int nIsHasOneOpen = mDoorView.mFront+mDoorView.mRear+mDoorView.mFrontLeft+mDoorView.mFrontRight+mDoorView.mRearLeft+mDoorView.mRearRight;
	  		
	  		if (nIsHasOneOpen == 0 ) {
	  			if (mDoorView.getShow()) {
	  				 mDoorView.Refresh();
				}
	  		} else {
	  			if (isDoorChang == true) {
	  				mDoorView.RefreshWithoutTimeout();
				}
	  			
	  		}
  	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		if (AccOn == 1) {
			mfirstPowerChang = true;
			SendData(canBusConnect, 0x01, 0);
			SendData(canBusSendTimeSetData, 0, 0);
			RequestData();
		} else {
			SendData(canBusConnect, 0x00, 0);
		}
	}

	private void handleKnob(byte[] pData) {
		if ((pData[2] & 0xFF) == 0x15) {
			for (int i = 0; i < (pData[3] & 0xFF); i++) {
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
			}
		}else if ((pData[2] & 0xFF) == 0x16) {
			for (int i = 0; i < (pData[3] & 0xFF); i++) {
				PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
			}
		}
	}

    String strUnit = "";
	private void ReadAirInfo(byte[] pData, int size){	
		air_obj.airPower(Util.getData(pData[2],7,7));
		air_obj.AC(Util.getData(pData[2],6,6));
		if (Util.getData(pData[2], 5,5) == 1) {
			air_obj.cycleMode(2);//out
		} else if (Util.getData(pData[2], 5,5) == 0) {
			air_obj.cycleMode(1);//in
		}
		air_obj.autoMode(Util.getData(pData[2], 4,4));
		air_obj.dual(Util.getData(pData[2], 3,3));
		air_obj.frontDisFog(Util.getData(pData[2], 1,1));
		air_obj.rearDisFog(Util.getData(pData[2], 0,0));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3], 0, 3));
		air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
		if(Util.getData(pData[6], 0,0) == 1) {
            strUnit =  mServiceContext.getString(R.string.Fahrenheit);
        }else {
            strUnit =  mServiceContext.getString(R.string.Centigrade);
        }
		if(CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_BRILLIANCE_04) {
			strUnit =  mServiceContext.getString(R.string.Centigrade);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BRILLIANCE_04) {
            if((pData[4]&0xff) == 0x7f) {
                air_obj.setLeftTemp("_._");
            }else if((pData[4]&0xff) == 0x00) {
                air_obj.setLeftTemp("LO");
            }else if((pData[4]&0xff) == 0x0E) {
                air_obj.setLeftTemp("HI");
            }else{
                air_obj.setLeftTemp(pData[4]+16 + strUnit);
            }
            if((pData[5]&0xff) == 0x7f) {
                air_obj.setRightTemp("_._");
            }else if((pData[5]&0xff) == 0x00) {
                air_obj.setRightTemp("LO");
            }else if((pData[5]&0xff) == 0x0E) {
                air_obj.setRightTemp("HI");
            }else{
                air_obj.setRightTemp(pData[5]+16 + strUnit);
            }

		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BRILLIANCE_01) {
            air_obj.setLeftTemp(Util.byteToInt(pData[4])+"");
            air_obj.setRightTemp(Util.byteToInt(pData[5])+"");

		}else {
            if((pData[4]&0xff) == 0x00) {
                air_obj.setLeftTemp("LO");
            }else if((pData[4]&0xff) == 0x0E) {
                air_obj.setLeftTemp("HI");
            }else{
                air_obj.setLeftTemp(String.format("%.1f", pData[4]*0.5f) +strUnit);
            }
            if((pData[5]&0xff) == 0x00) {
                air_obj.setRightTemp("LO");
            }else if((pData[5]&0xff) == 0x0E) {
                air_obj.setRightTemp("HI");
            }else{
                air_obj.setRightTemp(String.format("%.1f", pData[5]*0.5f) +strUnit);
            }
		}

        if(Util.getData(pData[7],7,7)==1) {
            air_obj.ACMax(2);
        }else {
            air_obj.ACMax(0);
        }

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                && CanApp.air_show) {
            mAirView.Refresh();
        }else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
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
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		case 0x09:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x0A:
			if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
			|| BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE){
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			}else{
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x10:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x11:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break; 
		case 0x12:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
			break;
		case 0x13:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x14:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			break;
		}

	}

	public void handleSWCRelease(int keycode) {
		mHandler.removeMessages(SWC_LONG_PRESS);
		LogUtil.i(TAG, "handleSWCRelease");
		if (mCurrentSWCKeyCode == 0) {
			return;
		}
		
		if (!mbSWCLongPress) {
			if (keycode == OpandoraKeyIndex.KEY_POWER) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			}
			PerformSWCKey(mCurrentSWCKeyCode);
		}
		mbSWCLongPress = false;
		

		mCurrentSWCKeyCode = 0;
		mSWCKeyIntervalTime = 0;
	}

	private byte[] mSendRadioInfo = null;
	  @Override
    public boolean RadioInfo() {
	        // TODO Auto-generated method stub
	        if (mCurMode != AppMode.TUNER) {
	            return false;
	        }
	        if (mSendRadioInfo == null) {
	            mSendRadioInfo = new byte[0x0A];
	        }
	        mSendRadioInfo[0] = (byte) 0x82;
	        mSendRadioInfo[1] = (byte) 0x08;
	        mSendRadioInfo[2] = (byte) 0x01;
	        mSendRadioInfo[3] = (byte) 0x01;
	        if (RadioInfoData.RadioInfo_band < 3) {
	            mSendRadioInfo[4] = (byte) (RadioInfoData.RadioInfo_band + 1);
	            
	        } else {
	            mSendRadioInfo[4] = (byte) 0x10;
	        }
	        mSendRadioInfo[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
	        mSendRadioInfo[6] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8) & 0xff);
	        if (RadioInfoData.RadioInfo_FreqNum == 0) {
	        	mSendRadioInfo[7] = (byte) 0;
			}
	        else if (RadioInfoData.RadioInfo_FreqNum % 6 == 0) {
	        	mSendRadioInfo[7] = (byte) 6;
			}else {
				mSendRadioInfo[7] = (byte) (RadioInfoData.RadioInfo_FreqNum % 6) ;
			}
	        mSendRadioInfo[8] = (byte) 0;
	        mSendRadioInfo[9] = (byte) 0;
            sendCmdToCan(mSendRadioInfo, mSendRadioInfo.length);
	        return false;
	    }


	@Override
	public CanBaseData getCanbusData() {
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_brilliance();
		}
		return mCanbusData;
	}


	@Override
	public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
		byte[] pData = new byte[100];
		int len = 0;
		switch (wParam) {
		case canBusSource:
			if (lParamH != AppMode.MUSIC && lParamH != AppMode.VIDEO) {
				MediaInfo.Clear();
			}
			if (lParamH == AppMode.BACKCAR) {
				len = 0;
				break;
			} else if (lParamH == AppMode.TUNER) {
				RadioInfo();
				break;
			}

			len = SendSource(pData, 30);
			if (len > 0) {
				sendCmdToCan(pData, len);
			}
			break;

		case canBusConnect:
			pData[0] = (byte) 0x81;
			pData[1] = (byte) 0x01;
			pData[2] = (byte)lParamH; // 
			sendCmdToCan(pData, 3);
			break;
		case canBusSendTimeSetData:
			pData[0] = (byte)0x85;
			pData[1] = 0x07;
		
			Time t=new Time(); 
			t.setToNow(); ////
			pData[2] = (byte) (t.year-2000);
			pData[3] = (byte) ((byte) t.month+1);
			pData[4] = (byte) t.monthDay;
		    pData[5] = (byte)t.hour;
			pData[6] = (byte) t.minute; //// 0-23  
			pData[7] = 0;
			pData[8] = 0;
		    sendCmdToCan(pData, 9);
			break;
		}
		return super.SendData(wParam, lParamH, lParamL);

	}


	@Override
	public void RequestData() {
		byte[] pData = new byte[3];
		pData[0] = (byte) 0xFF;
		pData[1] = 0x01;
		pData[2] = 0x03;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x06;
		sendCmdToCan(pData, pData.length);
		pData[2] = 0x7F;
		sendCmdToCan(pData, pData.length);
		
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	private static final int DISMISS_ICON = 2;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case DISMISS_ICON:
				Log.i(TAG, "dismiss ctrl icon");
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

	//设置仪表语言
	ISettingItem  item_launge_set = null;
	// 自动落锁
	ISettingItem  item_auto_lock = null;
	// 自动解锁
	ISettingItem  item_auto_unlock = null;
	// 自动重锁
	ISettingItem  item_auto_relock = null;
	// 单门解锁
	ISettingItem  item_auto_single_unlock = null;
	// 落锁闪烁
	ISettingItem  item_lock_lightup = null;
	// 解锁闪烁
	ISettingItem  item_unlock_lightup = null;
	// 后视镜自动折叠
	ISettingItem  item_driving_mirror_autoclose = null;
	// 倒车摄像头
	ISettingItem  item_backcar_camera = null;
	//倒车时静音抑制
	ISettingItem  item_backcar_vol_ctrl = null;
	//座椅安全带警报
	ISettingItem  item_seat_saveline_warn = null;

	//车速上锁
	ISettingItem item0x0A = new SettingItem();
	//日间行车灯
	ISettingItem item0x0B = new SettingItem();
	//上锁/解锁反馈
	ISettingItem item0x0C = new SettingItem();
	//车门解锁模式
	ISettingItem item0x0D = new SettingItem();
	//整车背景灯
	ISettingItem item0x0E = new SettingItem();
	//组合仪表亮度
	ISettingItem item0x0F = new SettingItem();
    //伴我回家
	ISettingItem itemFollowme = new SettingItem();
	//迎宾灯
	ISettingItem itemWellcomeLight = new SettingItem();

	ArrayList<ISettingItem> oDriveList = null;
	IMenuItem oDrivemenu = null;
	private void initSet(){
		if (oDriveList == null) {
			oDriveList = new ArrayList<ISettingItem>();
		}
		if (item_launge_set == null) {
			item_launge_set = new SettingItem();
			Object nobject[][] = { { R.string.HDF1_CN, R.string.HDF1_EN},
					{ "C6020000", "C6020001" } };
			item_launge_set.setItemDialogObject(nobject);
			item_launge_set.setItemTitleRid(R.string.E_LAUNGE_SET);
			item_launge_set.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		if (item_auto_lock == null) {
			item_auto_lock = new SettingItem();
			Object nobject[][] = { { R.string.Close, R.string.Open },
					{ "C6020100", "C6020101" } };
			item_auto_lock.setItemDialogObject(nobject);
			item_auto_lock.setItemTitleRid(R.string.E_AUTO_LOCK);
			item_auto_lock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		if (item_auto_unlock == null) {
			item_auto_unlock = new SettingItem();
			Object nobject[][] = { { R.string.Close, R.string.Open },
					{ "C6020200", "C6020201" } };
			item_auto_unlock.setItemDialogObject(nobject);
			item_auto_unlock.setItemTitleRid(R.string.E_AUTO_UNLOCK);
			item_auto_unlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		if (item_auto_relock == null) {
			item_auto_relock = new SettingItem();
			Object nobject[][] = { { R.string.Close, R.string.Open },
					{ "C6020300", "C6020301" } };
			item_auto_relock.setItemDialogObject(nobject);
			item_auto_relock.setItemTitleRid(R.string.E_AUTO_RELOCK);
			item_auto_relock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		if (item_auto_single_unlock == null) {
			item_auto_single_unlock = new SettingItem();
			Object nobject[][] = { { R.string.Close, R.string.Open },
					{ "C6020400", "C6020401" } };
			item_auto_single_unlock.setItemDialogObject(nobject);
			item_auto_single_unlock.setItemTitleRid(R.string.E_AUTO_SINGLE_UNLOCK);
			item_auto_single_unlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		if (item_lock_lightup == null) {
			item_lock_lightup = new SettingItem();
			Object nobject[][] = { { R.string.Close, R.string.Open },
					{ "C6020500", "C6020501" } };
			item_lock_lightup.setItemDialogObject(nobject);
			item_lock_lightup.setItemTitleRid(R.string.E_LOCK_LIGHTUP);
			item_lock_lightup.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		if (item_unlock_lightup == null) {
			item_unlock_lightup = new SettingItem();
			Object nobject[][] = { { R.string.Close, R.string.Open },
					{ "C6020600", "C6020601" } };
			item_unlock_lightup.setItemDialogObject(nobject);
			item_unlock_lightup.setItemTitleRid(R.string.E_UNLOCK_LIGHTUP);
			item_unlock_lightup.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		if (item_driving_mirror_autoclose == null) {
			item_driving_mirror_autoclose = new SettingItem();
			Object nobject[][] = { { R.string.Close, R.string.Open },
					{ "C6020700", "C6020701" } };
			item_driving_mirror_autoclose.setItemDialogObject(nobject);
			item_driving_mirror_autoclose.setItemTitleRid(R.string.E_DRIVING_MIRROR_AUTOCLOSE);
			item_driving_mirror_autoclose.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}
		if (item_backcar_camera == null) {
			item_backcar_camera = new SettingItem();
			Object nobject[][] = { { R.string.Close, R.string.Open },
					{ "C603010400", "C603010401" } };
			item_backcar_camera.setItemDialogObject(nobject);
			item_backcar_camera.setItemTitleRid(R.string.E_BACKCAR_CAMERA);
			item_backcar_camera.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		if (item_backcar_vol_ctrl == null) {
			item_backcar_vol_ctrl = new SettingItem();
			Object nobject[][] = { { R.string.Close, R.string.Open },
					{ "C603010400", "C603010401" } };
			item_backcar_vol_ctrl.setItemDialogObject(nobject);
			item_backcar_vol_ctrl.setItemTitleRid(R.string.E_BACKCAR_VOL_CTRL);
			item_backcar_vol_ctrl.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
		}

		item0x0A.setItemTitle(getStr(R.string.hw_cq_speed_lock));
		String[][] str0A = {
				{ getStr(R.string.Close), getStr(R.string.Open) },
				{ "C6020A00", "C6020A01" }};
		item0x0A.setItemDialogStr(str0A);
		//
		item0x0B.setItemTitle(getStr(R.string.Doblo_DaytimeDrivingLights));
		String[][] str0B = {
				{ getStr(R.string.Close), getStr(R.string.Open) },
				{ "C6020B00", "C6020B01" }};
		item0x0B.setItemDialogStr(str0B);
		//
		item0x0C.setItemTitle(getStr(R.string.lock_feedback));
		String[][] str0C = {
				{ getStr(R.string.Close),getStr(R.string.Chery_Light),
						getStr(R.string.Chery_Trumpet),getStr(R.string.light_and_horn) },
				{ "C6020C00", "C6020C01", "C6020C02", "C6020C03" }};
		item0x0C.setItemDialogStr(str0C);
		//
		item0x0D.setItemTitle(getStr(R.string.raise_hd_door_unlock_mode));
		String[][] str0D = {
				{ getStr(R.string.only_driving_door), getStr(R.string.all_door) },
				{ "C6020D00", "C6020D01" }};
		item0x0D.setItemDialogStr(str0D);
		//
		item0x0E.setItemTitle(getStr(R.string.car_background_lamp));
		String[][] str0E = {
				{ "0","1","2","3","4","5","6","7","8","9","10","11","12","13","14","15", },
				{ "C6020E00", "C6020E01", "C6020E02", "C6020E03", "C6020E04"
				, "C6020E05", "C6020E06", "C6020E07", "C6020E08", "C6020E09", "C6020E0A"
				, "C6020E0B", "C6020E0C", "C6020E0D", "C6020E0E", "C6020E0F"}};
		item0x0E.setItemDialogStr(str0E);
		//
		item0x0F.setItemTitle(getStr(R.string.combined_panel_beightness));
		String[][] str0F = {
				{ "-4","-3","-2","-1","0","+1","+2","+3","+4", },
				{ "C6020F00", "C6020F01", "C6020F02", "C6020F03", "C6020F04"
						, "C6020F05", "C6020F06", "C6020F07", "C6020F08"}};
		item0x0F.setItemDialogStr(str0F);
        //
        itemFollowme.setItemTitle(getStr(R.string.rs_cherry_FollowHome));
        String[][] strFme = {
                { "ON","30s","60s","90s","120s" },
                { "C6021000", "C6021001", "C6021002", "C6021003", "C6021004"}};
        itemFollowme.setItemDialogStr(strFme);
		itemWellcomeLight.setItemTitle(getStr(R.string.rs_cherry_WelcomeLight));
		String[][] strWellcomeLight = {
				{ "OFF","30s","60s","90s"},
				{ "C6021100", "C6021101", "C6021102", "C6021103"}};
		itemWellcomeLight.setItemDialogStr(strWellcomeLight);
		//添加设置项
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BRILLIANCE_01){
			oDriveList = addToSettingItem(oDriveList, item_launge_set);
			oDriveList = addToSettingItem(oDriveList, item_auto_lock);
			oDriveList = addToSettingItem(oDriveList, item_auto_unlock);
			oDriveList = addToSettingItem(oDriveList, item_auto_relock);
			oDriveList = addToSettingItem(oDriveList, item_auto_single_unlock);
			oDriveList = addToSettingItem(oDriveList, item_lock_lightup);
			oDriveList = addToSettingItem(oDriveList, item_unlock_lightup);
			oDriveList = addToSettingItem(oDriveList, item_driving_mirror_autoclose);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BRILLIANCE_05){
            oDriveList.clear();
			oDriveList = addToSettingItem(oDriveList, item_launge_set);
			oDriveList = addToSettingItem(oDriveList, item_auto_unlock);
			oDriveList = addToSettingItem(oDriveList, item_auto_relock);
			oDriveList = addToSettingItem(oDriveList, item0x0A);
			oDriveList = addToSettingItem(oDriveList, item0x0B);
			oDriveList = addToSettingItem(oDriveList, item0x0C);
			oDriveList = addToSettingItem(oDriveList, item0x0D);
			oDriveList = addToSettingItem(oDriveList, item0x0E);
			oDriveList = addToSettingItem(oDriveList, item0x0F);
			oDriveList = addToSettingItem(oDriveList, itemFollowme);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BRILLIANCE_06) {
			oDriveList.clear();
			oDriveList = addToSettingItem(oDriveList, item_launge_set);
			oDriveList = addToSettingItem(oDriveList, item_auto_unlock);
			oDriveList = addToSettingItem(oDriveList, item_auto_relock);
			oDriveList = addToSettingItem(oDriveList, item_driving_mirror_autoclose);
			oDriveList = addToSettingItem(oDriveList, item0x0A);
			oDriveList = addToSettingItem(oDriveList, item0x0B);
			oDriveList = addToSettingItem(oDriveList, item0x0C);
			oDriveList = addToSettingItem(oDriveList, item0x0D);
			oDriveList = addToSettingItem(oDriveList, item0x0E);
			oDriveList = addToSettingItem(oDriveList, item0x0F);
			oDriveList = addToSettingItem(oDriveList, itemFollowme);
			oDriveList = addToSettingItem(oDriveList, itemWellcomeLight);
		}


		if (oDrivemenu == null) {
			oDrivemenu = new MenuItem();
		}
		oDrivemenu.setMenuTitle(getStr(R.string.AtmosphereLamp));
		oDrivemenu.setSettingItem(oDriveList);
		allMenu = addToMenu(allMenu, oDrivemenu);
	}
	
	
	
	private void ReadSetinfo(byte[] data, int size) {
		//设置仪表语言
		item_launge_set.setItemIndex(data[2] & 0xff);
		// 自动落锁
		item_auto_lock.setItemIndex(Util.getData(data[3], 0));
		// 自动解锁
		item_auto_unlock.setItemIndex(Util.getData(data[3], 1));
		// 自动重锁
		item_auto_relock.setItemIndex(Util.getData(data[3], 2));
		// 单门解锁
		item_auto_single_unlock.setItemIndex(Util.getData(data[3], 3));
		// 落锁闪烁
		item_lock_lightup.setItemIndex(Util.getData(data[3], 4));
		// 解锁闪烁
		item_unlock_lightup.setItemIndex(Util.getData(data[3], 5));
		// 后视镜自动折叠
		item_driving_mirror_autoclose.setItemIndex(Util.getData(data[3], 6));

		//车速上锁
		item0x0A.setItemIndex(Util.getData(data[5],7));
		//日间行车灯
		item0x0B.setItemIndex(Util.getData(data[6],7));
		//上锁/解锁反馈
		item0x0C.setItemIndex(Util.getData(data[5],4,5));
		//车门解锁模式
		item0x0D.setItemIndex(Util.getData(data[5],6));
		//整车背景灯
		item0x0E.setItemIndex(data[7]);
		//组合仪表亮度
		item0x0F.setItemIndex(data[8]);
		//伴我回家
		itemFollowme.setItemIndex(Util.getData(data[6],4,6));
		//迎宾灯
		itemWellcomeLight.setItemIndex(Util.getData(data[6],2,3));

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}
	
	
	 public ArrayList<ISettingItem> addToSettingItem(ArrayList<ISettingItem> itemList,ISettingItem settingItem )
	   {
		 
		 for (int i = 0; i < itemList.size(); i++) {
			 if (settingItem.getItemTitleRid() == 0) {
				
				 if(itemList.get(i).getItemTitle().equals(settingItem.getItemTitle())){
					 //LogUtil.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
					 if (!settingItem.getVisible()) {
						 itemList.remove(i);
						 return itemList;
					 }
					 else {
						 return itemList;
					}
					
				 }
			}
			else {
				 if(itemList.get(i).getItemTitleRid() == settingItem.getItemTitleRid()) {
					 //LogUtil.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
					 if (!settingItem.getVisible()) {
						 itemList.remove(i);
						 return itemList;
					 }
					 else {
						 return itemList;
					}
					
				 }
			}
		  }
		   if(settingItem.getVisible()==false)
		   {
			   return itemList;
		   }
		   else {
			   itemList.add(settingItem);
			   return itemList;
		   }

	   }
	 
	 public void ConnectCanBox(boolean connect) {
			if (connect) {
				// 请求数据
				SendData(canBusConnect, 0x01, 0);
				RequestData();
			} else {
				
			}
		}

	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if (canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		} else if(imageID == R.drawable.can_air){
				canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}else if(imageID == R.drawable.can_panorama){
			handle360Video(true);
		}
	}

	@Override
	public void dealAirSet() {
		if(CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_BRILLIANCE_05
		&& CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_BRILLIANCE_06
		) {
			super.dealAirSet();
			return;
		}
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}

	public ArrayList<IMenuItem> getMenuItemList()
	{
		return allMenu;
	}
	
	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		
	}
	
	private int mCurMinute = 0;
	public void TimeChangCallBack() {
		Time t = new Time();
		t.setToNow();
		if (mCurMinute != t.minute) {
			mCurMinute = t.minute;
			SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
		}
	}
	
	private int SendSource(byte[] pData, int len) {

		int len2 = 0;
		pData[0] = (byte) 0x82;
		pData[1] = (byte) 0x08;
		if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
			pData[2] = 0x08;
		} else {
			switch (mCurMode) {
			case AppMode.NAVI:
				pData[2] = 0x04;
				break;
			case AppMode.AUX:
				pData[2] = 0x07;
				break;
			case AppMode.FRONT_AUX:
				pData[2] = 0x07;
				break;
			case AppMode.BTA2DP: // //
				pData[2] = 0x0B;
				break;
			case POWER_OFF:
				pData[2] = 0x00;
				break;
			default:
				pData[2] = 0x0C;
				break;
			}
			pData[3] = 0;
			pData[4] = 0;
			pData[5] = 0;
			pData[6] = 0;
			pData[7] = 0;
			pData[8] = 0;
			pData[9] = 0;

		}
		len2 = 10;
		return len2;
	}
	
	public void ModeChangCallBack(int arg0, String arg1) {
		SendData(canBusSource, arg0, 0);
	}
	
	private int mBtstatus = 0;

	private String userNamePre = "";
	private String phoneNumPre = "";
	private String userName = "";
	private String phoneNum = "";
	public void BtInfo(int id) {
		if (AutoCanBusType.eCBT_RAISE_BRILLIANCE_04 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_BRILLIANCE_01 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_BRILLIANCE_05 != CanApp.getCanBusType()
				&& AutoCanBusType.eCBT_RAISE_BRILLIANCE_06 != CanApp.getCanBusType()) {
			return;
		}
		Log.i(TAG, "BtInfo id =" + id + "  BTinfo2.bt_status:" + BTinfo2.bt_status );
		switch (id) {
		case BTinfo2.BT_INFO:// Call status
            //补充来电时的电话信息,没走case6
            if (BTinfo.mBTCALLUser != null) {
                userName = BTinfo.mBTCALLUser;
            }
            if(BTinfo.mBTCALLNumber != null){
                phoneNum = BTinfo.mBTCALLNumber;
            }
            if(!BTinfo.mBTCALLUser.equals("")) {
				userNamePre = BTinfo.mBTCALLUser;
			}
			if(!BTinfo.mBTCALLNumber.equals("")) {
				phoneNumPre = BTinfo.mBTCALLNumber;
			}
            //
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE && mBtstatus != 0 ) {
				if(mInCallThread == null){
					sendBtPhoneStatus2Can(5);
				}
				isInCall = false;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING ) {
				sendBtPhoneStatus2Can(2);
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL ) {
				if(mInCallThread == null){
					isInCall = true;
					mInCallThread = new InCallTimeThread();
					mInCallThread.start();
				}
			}else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING ) {
				sendBtPhoneStatus2Can(1);
			}
			mBtstatus = BTinfo2.CALL_STATE_FREE;
			break;
		case 0x06:
			if (BTinfo.mBTCALLUser != null) {
				userName = BTinfo.mBTCALLUser;
			}
			if(BTinfo.mBTCALLNumber != null){
				phoneNum = BTinfo.mBTCALLNumber;
			}
			if(!BTinfo.mBTCALLUser.equals("")) {
				userNamePre = BTinfo.mBTCALLUser;
			}
			if(!BTinfo.mBTCALLNumber.equals("")) {
				phoneNumPre = BTinfo.mBTCALLNumber;
			}
			break;
		case BTinfo2.BT_PHONE_NAME:// 连接蓝牙时
			sendBtPhoneStatus2Can(0);
			mBtstatus = 0;
			break;
		case BTinfo2.BT_CONNECT:// 断开蓝牙时、连接蓝牙时均回调
			sendBtPhoneStatus2Can(15);
			mBtstatus = 0;
			break;
		default:
			break;
		}

	}

	Thread mInCallThread = null;
	long mInCallTime = 0;
	boolean isInCall = false;
	private class InCallTimeThread extends Thread{
		@Override
		public void run() {
			// TODO Auto-generated method stub
			super.run();
			while(isInCall){
				sendBtPhoneStatus2Can(4);
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				mInCallTime ++;
			}
			mInCallTime = 0;
			mInCallThread = null;
			sendBtPhoneStatus2Can(5);

		}
	}

	private void sendBtHistoryToCanbox(){
		byte[] data = new byte[60];
		data[0] = (byte) 0x89;
		data[1] = (byte) 48;
		data[2] = 0x02;//GB2312
		data[3] = 1;
		data[4] = 1;
		Log.d(TAG,"sendBtHistoryToCanbox userName="+userName);
		Log.d(TAG,"sendBtHistoryToCanbox phoneNum="+phoneNum);
		try{
			byte[] name = userNamePre.getBytes("GB2312");
			if(name.length >= 16) {
				for (int i = 0; i < 16; i++) {
					data[7+i] = name[i];
				}
			}else if(name.length > 0){
				for (int i = 0; i < name.length; i++) {
					data[7+i] = name[i];
				}
			}
			byte[] number = phoneNumPre.getBytes("GB2312");
			if(number.length <= 22 && number.length >0) {
				for (int i = 0; i < number.length; i++) {
					data[25+i] = number[i];
				}
			}
		}catch (Exception e){
			e.printStackTrace();
		}
		sendCmdToCan(data, data.length);
	}

	private void sendBtPhoneStatus2Can(int btstatus){
		byte[] data = new byte[60];
		data[0] = (byte) 0x88;
		data[1] = (byte) 58;
		data[3] = (byte) btstatus;
		data[4] = (byte) (mInCallTime / 60);
		data[5] = (byte) (mInCallTime % 60);
		data[6] = 0x02;//GB2312
		try{
			byte[] name = userName.getBytes("GB2312");
			if(name.length >= 26) {
				for (int i = 0; i < 26; i++) {
					data[7+i] = name[i];
				}
			}else if(name.length > 0){
				for (int i = 0; i < name.length; i++) {
					data[7+i] = name[i];
				}
			}
			byte[] number = phoneNum.getBytes("GB2312");
			if(number.length <= 22 && number.length >0) {
				for (int i = 0; i < number.length; i++) {
					data[35+i] = number[i];
				}
			}
		}catch (Exception e){
			e.printStackTrace();
		}
		sendCmdToCan(data, data.length);
	}

	private void ReadRadarInfo(byte[] pData, int size) {
		if(pData[0] == 0x07){
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2],4);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],4);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4],4);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5],4);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2],4);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3],4);
			mFrontRadarView.mRearMidRight = getRadarLevel(pData[4],4);
			mFrontRadarView.mRearRight = getRadarLevel(pData[5],4);
		}
		if(pData[0] == 0x08) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2],3);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],3);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4],3);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5],3);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[2],3);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3],3);
			mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4],3);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[5],3);
		}
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
		else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}
	}

	private int getRadarLevel(int data,int max){
		if(max == 3) {
			if(data == 1){
				return 6;
			}else if(data == 2){
				return 3;
			}else if(data == 3){
				return 1;
			}else{
				return 8;
			}
		}else {
			if(data == 1){
				return 6;
			}else if(data == 2){
				return 5;
			}else if(data == 3){
				return 3;
			}else if(data == 4){
				return 1;
			}else{
				return 8;
			}
		}
	}

	//三行文本
	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// // TODO Auto-generated method stub
		if(AutoCanBusType.eCBT_RAISE_BRILLIANCE_05 == CanApp.getCanBusType()
		|| AutoCanBusType.eCBT_RAISE_BRILLIANCE_06 == CanApp.getCanBusType()){
			String textCode = "GB2312";
			if(mTitle!=null) {
				if(mTitle.length()>10) {
					mTitle=mTitle.substring(0, 9);
				}
			}
			int length_title=0;
			try {
				length_title= mTitle.getBytes(textCode).length;

			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			byte []  title_arr=new byte[length_title+3];
			for(int index=0;index<title_arr.length;index++)
			{
				title_arr[index]=(byte) 0x00;
			}
			title_arr[0] = (byte) 0x70;
			title_arr[1] =(byte) (length_title+1);
			title_arr[2]=0x02;
			sendSrcCmdByCharSet(title_arr,mTitle,3,textCode);
			//
			int len_alblum=0;
			if(mAlbum!=null) {
				if(mAlbum.length()>10) {
					mAlbum=mAlbum.substring(0, 9);
				}
			}
			try {
				len_alblum= mAlbum.getBytes(textCode).length;

			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			byte []  mAlbumArr=new byte[len_alblum+3];
			for(int index=0;index<mAlbumArr.length;index++)
			{
				mAlbumArr[index]=(byte) 0x00;
			}
			mAlbumArr[0] = (byte) 0x71;
			mAlbumArr[1] = (byte) (len_alblum+1);
			mAlbumArr[2]=0x02;
			sendSrcCmdByCharSet(mAlbumArr,mAlbum,3,textCode);
			//
			int len_atist=0;
			if(mArtist!=null) {
				if(mArtist.length()>10) {
					mArtist=mArtist.substring(0, 9);
				}
			}
			try {
				len_atist= mArtist.getBytes(textCode).length;

			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			byte []  mArtistArr=new byte[len_atist+3];
			for(int index=0;index<mArtistArr.length;index++)
			{
				mArtistArr[index]=(byte) 0x00;
			}
			mArtistArr[0] = (byte) 0x72;
			mArtistArr[1] = (byte) ( len_atist+1);
			mArtistArr[2]=0x02;
			sendSrcCmdByCharSet(mArtistArr,mArtist,3,textCode);
		}
	}

	public synchronized void  sendSrcCmdByCharSet(byte [] srcCmd,String cmd,int offset,String charSet) {
		try {
			if (cmd.length() == 0 || cmd == null || srcCmd == null) {
				return;
			}
			byte[] tem = null;
			int temp = 0;
			int i = 0;
			try {
				tem = new byte[cmd.getBytes(charSet).length];
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem = cmd.getBytes(charSet);
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if (tem.length > srcCmd.length - offset)
				temp = srcCmd.length - offset;
			else
				temp = tem.length;

			for (i = 0; i < temp; i++) {
				srcCmd[i + offset] = tem[i];

			}
			sendCmdToCan(srcCmd, srcCmd.length);
		} catch (Exception e) {
			// TODO: handle exception
		}
	}


	//导航信息
	//https://lbs.amap.com/api/amapauto/guide/auto_naviinfo_protocal
	@Override
	public void NaviInfoChange(Intent intent) {
		super.NaviInfoChange(intent);
		if(AutoCanBusType.eCBT_RAISE_BRILLIANCE_05 != CanApp.getCanBusType()
		&& AutoCanBusType.eCBT_RAISE_BRILLIANCE_06 != CanApp.getCanBusType()){
			return;
		}
		if (intent.getIntExtra("KEY_TYPE", 0) != 10001) {
			return;
		}
		int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
		int remainDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);
		byte[] data = new byte[6];
		data[0] = (byte) 0x94;
		data[1] = 0x05;
		data[2] = (byte) getNaviDirection(naviDirection);
		data[3] = (byte) (remainDistance >> 16);
		data[4] = (byte) (remainDistance >> 8);
		data[5] = (byte) (remainDistance&0xFF);
		data[5] = 0x01;
		sendCmdToCan(data, data.length);
	}

	private int getNaviDirection(int direction){
		int ndirection = 0;
		if (direction == 9) {//直行图标
			ndirection = 1;
		}
		else if (direction == 2) {//左转图标
			ndirection = 2;
		}
		else if (direction == 3) {//右转图标
			ndirection = 3;
		}
		else if (direction == 4) {//左前方图标
			ndirection = 4;
		}
		else if (direction == 5) {//右前方图标
			ndirection = 5;
		}
		else if (direction == 8) {//左转掉头图标
			ndirection = 6;
		}
		else if (direction == 19) {//右转掉头图标
            ndirection = 7;
        }else if (direction == 6) {//左后方图标
            ndirection = 8;
        }else if (direction == 7) {//右后方图标
            ndirection = 9;
		}
		return ndirection;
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

    public void sendStringCmd(String str){
        byte [] cmdArr=null;
        cmdArr=ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr,cmdArr.length);
        cmdArr=null;
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        switch(v.getId()) {
            case R.id.air_set_air_off_on:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706800000000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_auto:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706200000000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_fornt_heat:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706100000000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_ac:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706020000000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_ac_max:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706010000000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_dual:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706000800000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_back_heat:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706000400000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_fan_add:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706000200000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_fan_dec:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706000100000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_wind_palle:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706000020000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_wind_down:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706000060000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_wind_up:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C7060000A0000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_cycle_btn:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706000001000000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_left_t_add:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706000000020000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
            case R.id.air_set_left_t_dec:
                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    sendStringCmd("C706000000010000");
                }else if(event.getAction()==MotionEvent.ACTION_UP) {
                    sendStringCmd("C706000000000000");
                }
                break;
			case R.id.air_set_right_t_add:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("C706000000000200");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("C706000000000000");
				}
				break;
			case R.id.air_set_right_t_dec:
				if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("C706000000000100");
				}else if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("C706000000000000");
				}
				break;
        }
        return super.callBackOnTouch(v, event);
    }

	private void read360State(byte[] pData, int size){
		if(pData[2] == 1){
			handle360Video(true);
		}
		if(pData[2] == 0){
			handle360Video(false);
		}
		readPanoMode(pData[3]&0xff);
	}

	private void readPanoMode(int mode){
		if(bt_frontView_normal==null || bt_rearView_normal==null || bt_leftView_normal==null
		|| bt_rightView_normal==null || bt_frontView_enlarge==null || bt_rearView_enlarge==null) return;
		switch (mode) {
			case 0x00:
				bt_frontView_normal.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
				bt_rearView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_leftView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rightView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_frontView_enlarge.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rearView_enlarge.setTextColor(mServiceContext.getColor(R.color.black));
				break;
			case 0x01:
				bt_frontView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rearView_normal.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
				bt_leftView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rightView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_frontView_enlarge.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rearView_enlarge.setTextColor(mServiceContext.getColor(R.color.black));
				break;
			case 0x02:
				bt_frontView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rearView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_leftView_normal.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
				bt_rightView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_frontView_enlarge.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rearView_enlarge.setTextColor(mServiceContext.getColor(R.color.black));
				break;
			case 0x03:
				bt_frontView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rearView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_leftView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rightView_normal.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
				bt_frontView_enlarge.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rearView_enlarge.setTextColor(mServiceContext.getColor(R.color.black));
				break;
			case 0x04:
				bt_frontView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rearView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_leftView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rightView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_frontView_enlarge.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
				bt_rearView_enlarge.setTextColor(mServiceContext.getColor(R.color.black));
				break;
			case 0x05:
				bt_frontView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rearView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_leftView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rightView_normal.setTextColor(mServiceContext.getColor(R.color.black));
				bt_frontView_enlarge.setTextColor(mServiceContext.getColor(R.color.black));
				bt_rearView_enlarge.setTextColor(mServiceContext.getColor(R.color.eq_mode_text_color_p));
				break;
		}
	}

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;
	private Button bt_frontView_normal = null;
	private Button bt_rearView_normal = null;
	private Button bt_leftView_normal = null;
	private Button bt_rightView_normal = null;
	private Button bt_frontView_enlarge = null;
	private Button bt_rearView_enlarge = null;
	class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
				case R.id.crtl_360_left_right:
					sendStringCmd("C80100");
					break;
				case R.id.crtl_360_vision_set:
					sendStringCmd("C80101");
					break;
				case R.id.crtl_360_front:
					sendStringCmd("C80102");
					break;
				case R.id.crtl_360_left:
					sendStringCmd("C80103");
					break;
				case R.id.crtl_360_right:
					sendStringCmd("C80104");
					break;
				case R.id.crtl_360_rear:
					sendStringCmd("C80105");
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
				default:
					break;
			}

			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}
}
