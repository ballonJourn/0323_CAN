package com.hcn.autocan.XBS.Nissan;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List; 
 

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp; 
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.base.CanDataBaseDecorder.BTinfo;
import com.hcn.base.CanDataBaseDecorder.BTinfo2;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.pm.ResolveInfo;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import com.hcn.common.*;
import static android.carsource.McuConstant.*;
/**
 * 
 鑫巴斯 日产协议
 * 
 * @author OYJ 2019-08-14
 */
public class XBS_NISSAN_TULE_Decoder extends CanDataBaseDecorder {
	private static String TAG = MyContants.TAG + "XBS nissan-->";
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	private FrontRadarWindow mFrontRadarView = null;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	private RadarOnClick mRadarOnClick = null;

	private XBSNissanCanData mCanbusData;
	int[] AIR_INVISIBLE_ID_PORT = {  R.id.air_set_ion,
			R.id.air_set_wind_up, R.id.air_set_left_heat,
			R.id.air_set_right_heat,R.id.air_set_wind_down, 
			R.id.air_set_info, R.id.air_set_filter};
	
	int[] VISIBLE_ID_PORT = { R.id.air_set_back_heat, R.id.air_set_wind_mode,R.id.air_set_ac_max,
			R.id.air_set_max_front,R.id.air_set_cycle_btn,R.id.air_set_fornt_heat , R.id.air_set_wind_palle};

	int[][] Menu_Port = { { R.drawable.can_setting, R.string.main_canset },
			//{ R.drawable.can_eq, R.string.main_caneq },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_panorama, R.string.panoram },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_info, R.string.main_mileage_info }, };

	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();

	public int[][] getMainMenuItemData() {
		return Menu_Port;
	}

	public XBS_NISSAN_TULE_Decoder(Context mContext) {
		super(mContext);

		air_obj = new AIR();
		air_obj.setInvisibleID(AIR_INVISIBLE_ID_PORT);
		air_obj.setVisibleID(VISIBLE_ID_PORT);
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		front_right_tpms = new TPMS(CanApp.GetInstance()
				.getApplicationContext());
		rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
		bk_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());

		if (mCanbusData == null) {
			mCanbusData = new XBSNissanCanData();
		}
		initSetting();

		mRadarOnClick = new ChangAnRadarOnClick();

		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
				case MotionEvent.ACTION_DOWN:
	            		layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
	            		layout_360_ctrl.setVisibility(View.VISIBLE);
	 					layout_360_ctrl=null;
	 					imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
	 					imgv.setVisibility(View.GONE);
	 					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
	 					camera_close.setVisibility(View.VISIBLE);
	 					camera_close=null;
	 					
	 					Button btn_temp;
	 					btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
	    	      		btn_temp.setVisibility(View.VISIBLE );
	    	      		btn_temp.setText(R.string.str_nissan_360_switch);
	    	      		
	 					btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
	 	    	 		btn_temp.setVisibility(View.VISIBLE );
	 		      		btn_temp.setText(R.string.str_nissan_360_side);
	 	    	 	    	   
	 	    	 	     btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
	 	    	 	    btn_temp.setVisibility(View.VISIBLE );
	 		      		btn_temp.setText(R.string.str_nissan_360_overlook);
	 	    	 		      	 
	 	    	        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
	 	    	        btn_temp.setVisibility(View.VISIBLE );
	 		      		btn_temp.setText(R.string.str_nissan_360_wide_area);
	 					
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
	}

	@Override
	public void RequestData() {
		sendStringCmd("90025500");
		sendStringCmd("90022400");
		sendStringCmd("90022400");
		sendStringCmd("90023000");
		sendStringCmd("90026F00");
		sendStringCmd("90026B00");
		sendStringCmd("90026C00");
		sendStringCmd("90026D00");
		sendStringCmd("90026E00");
		sendStringCmd("90027000");
		sendStringCmd("90027100");
		sendStringCmd("90027200");
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new XBSNissanCanData();
		}
		return mCanbusData;
	}

	private byte[] carinfoArr = null;
	private byte[] pannelArr = null;
	private byte[] airArr = null;
	private byte[] air_rear_arr = null;
	private byte[] rightVArr = null;
	private int flag_rear = 0;

	private byte[] eqArr = null;
	private byte[] sosArr = null;

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch (pData[0]) {
		case 0x20:
			if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
				return false;
			}

			ReadCarInfo(pData, size);
			carinfoArr = pData;
			break;
		case 0x55:
			if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
				return false;
			}
			ReadAirInfoPort(pData, size);
			airArr = pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x1E:
		case 0x1D:
			ReadRadarInfo(pData, size);
			break;
		case 0x06:
			ReadDoorInfo(pData, size);
			break;
		case 0x29:
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XBS_NISSAN_17TULE){
				return false;
			}
			readAngleInfo(pData, size);
			break;
		case (byte) 0x30:
			ReadVersionInfo(pData, size);
			break;
		case 0x6E: // 胎壓
			ReadTpmsInfo(pData, size);
			ReadTpmsWarnInfo(pData, size);
			break;
		case 0x6B: // 油耗里程
			ReadCarMsgPort(pData, size);
			break;
		case 0x6C: //
		case 0x6D:
		case 0x70:
		case 0x71:
		case 0x72:
			ReadSettingInfo(pData, size);
			break;
		}

		return false;
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		if(pData[0] == 0x6C){
			itemParkingSensor.setItemIndex(pData[2]);
			itemCornerSensor.setShowValue(String.valueOf(Util.byteToInt(pData[3])));
			itemCentreSensor.setShowValue(String.valueOf(Util.byteToInt(pData[4])));
		}else if(pData[0] == 0x6D){
			itemInteriorIllumination.setItemIndex(Util.getData(pData[2], 0, 0));
			itemSpeedSensing.setItemIndex(Util.getData(pData[2], 1, 1));
			itemSelectiveDoor.setItemIndex(Util.getData(pData[2], 2, 2));
			itemIntelligentKey.setItemIndex(Util.getData(pData[2], 3, 3));
			itemLightSensitivity.setShowValue(String.valueOf(Util.byteToInt(pData[3])));
			if(pData[4] <= 0x04){
				itemLightOffDelay.setShowValue(String.valueOf(Util.byteToInt(pData[4])*15)+"S");
			}else if(pData[4] <= 0x08 && pData[4] > 0x04){
				itemLightOffDelay.setShowValue(String.valueOf((pData[4]-5)*30+90)+"S");
			}
		}else if(pData[0] == 0x70){
			itemSonarSwitch.setItemIndex(pData[2]);
			itemFrSensorOnly.setItemIndex(pData[3]);
			itemInterruptDisplay.setItemIndex(pData[4]);
			itemSonarSensitivity.setShowValue(String.valueOf(Util.byteToInt(pData[5])));
			itemSonarVolume.setShowValue(String.valueOf(Util.byteToInt(pData[6])));
		}else if(pData[0] == 0x71){
			itemDistanceControl.setItemIndex(Util.getData(pData[2], 0, 0));
			itemLaneDeparturePrevention.setItemIndex(Util.getData(pData[2], 1, 1));
			itemFrBlindSpot.setItemIndex(Util.getData(pData[2], 2, 2));
			itemForwardCollision.setItemIndex(Util.getData(pData[2], 3, 3));
			itemLaneDepartureWarn.setItemIndex(Util.getData(pData[2], 4, 4));
			itemBlindSpot.setItemIndex(Util.getData(pData[2], 5, 5));
		}else if(pData[0] == 0x72){
			itemLeftHeadrestShows.setItemIndex(Util.getData(pData[2], 0, 0));
			itemRightHeadrestShows.setItemIndex(Util.getData(pData[2], 1, 1));
		}
		

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	public void goToOffset(int counter, int keyCode) {
		for (int i = 0; i < counter; i++) {
			PerformSWCKey(keyCode);
		}
	}

	// 车门数据有变化才刷新
	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size) {
		mDoorView.mRear = Util.getData(pData[2], 3, 3);
		mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
		mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
		mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
		mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);

		int nIsHasOneOpen = mDoorView.mRear + mDoorView.mFrontLeft
				+ mDoorView.mFrontRight + mDoorView.mRearLeft
				+ mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[2], 3, 7))
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = Util.getData(pData[2], 3, 7);
	}

	private void ReadCarInfo(byte[] pData, int size) {
		// 方控
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if (pData[0] == 0x1E) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 7);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 7);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 7);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5], 7);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 7);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 7);
			mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 7);
			mFrontRadarView.mRearRight = getRadarLevel(pData[5], 7);
		}
		if (pData[0] == 0x1D) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 7);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 7);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 7);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 7);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 7);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 7);
			mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 7);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 7);
		}
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}
	}

	// 1: 紅2 黃3 。藍2。
	// 2: 紅2 黃3 。藍1。
	// 3 :紅2 黃3 。
	// 4: 紅2 黃2 。
	// 5: 紅2 黃1 。
	// 6: 紅2
	// 7: 紅1
	// 8: 無

	private int getRadarLevel(int data, int level) {
		int radarData = 0;
		radarData = data & 0xff;
		int level_temp = 0;

		if (radarData == 0) {
			level_temp = 8;
		}
		switch (level) {
		case 4:
			if (radarData == 1) {
				level_temp = 1;
			} else if (radarData == 2) {
				level_temp = 3;
			} else if (radarData == 3) {
				level_temp = 5;
			} else if (radarData == 4) {
				level_temp = 7;
			}

			break;
		case 5:
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2) {
				level_temp = 5;
			} else if (radarData == 3) {
				level_temp = 3;
			} else if (radarData == 4) {
				level_temp = 2;
			} else if (radarData == 5) {
				level_temp = 1;
			}
			break;
		case 6:
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2) {
				level_temp = 5;
			} else if (radarData == 3) {
				level_temp = 4;
			} else if (radarData == 4) {
				level_temp = 3;
			} else if (radarData == 5) {
				level_temp = 2;
			} else if (radarData == 6) {
				level_temp = 1;
			}
			break;
		case 3:
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2) {
				level_temp = 4;
			} else if (radarData == 3) {
				level_temp = 1;
			}
			break;
		case 7:
			Log.i(TAG, "radar data" + radarData);
			if (radarData < 8) {
				level_temp = 8 - radarData;
			}
			Log.i(TAG, "level temp " + level_temp);
			break;
		}

		return level_temp;
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadVersionInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		byte[] data = new byte[size];
		for (int i = 0; i < size - 2; i++) {
			data[i] = pData[i + 2];
		}
		String isoString = "";
		try {
			isoString = new String(data, "ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			// // TODO Auto-generated catch block
			e.printStackTrace();
		}
		Log.i(TAG, "version " + isoString);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	int old_outdoor_data = 0;
	int temp_unit = 0;
	float step = 0.5f;
	int old_windMode = 0;

	private void ReadAirInfoPort(byte[] pData, int size) {
		Log.d(TAG, "ReadAirInfoPort!!!!!!!!!!!");
		air_obj.autoMode(Util.getData(pData[6], 0, 0));
		air_obj.AC(Util.getData(pData[6], 1, 1));
		air_obj.dual(Util.getData(pData[6], 2, 2));
		if (Util.getData(pData[6], 3, 3) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[6], 3, 3) == 1) {
			air_obj.cycleMode(1);
		}
		if(Util.getData(pData[6], 4, 4) == 1){
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}
		air_obj.rearDisFog(Util.getData(pData[6], 6, 6));
		air_obj.maxFront(Util.getData(pData[6], 7, 7));

		// air_obj.airPower(Util.getData(pData[8], 0, 0));

		air_obj.windMode(dealWindModePort(Util.getData(pData[4], 4, 7)));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[4], 0, 3));

		step = 0.5f;
		if ((pData[2] & 0xFF) <= 0x10) {
			air_obj.setLeftTemp("LO");
		} else if ((pData[2] & 0xFF) == 0x50) {
			air_obj.setLeftTemp("HI");
		} else {
			float temp = Util.get1byteToShort(pData[2] - 0x20) * step + 16;
			air_obj.setLeftTemp("" + temp + "℃");
		}
		if ((pData[3] & 0xFF) <= 0x10) {
			air_obj.setRightTemp("LO");
		} else if ((pData[3] & 0xFF) == 0x50) {
			air_obj.setRightTemp("HI");
		} else {
			float temp = Util.get1byteToShort(pData[3] - 0x20) * step + 16;
			air_obj.setRightTemp("" + temp + "℃");

		}

		air_obj.frontDisFog(Util.getData(pData[8], 0, 0));//rear 设为前除霜

		if (old_windMode != Util.getData(pData[8], 1, 1)) {
			air_obj.windMode(dealWindModePort(Util.getData(pData[8], 1, 1)));
			old_windMode = Util.getData(pData[8], 1, 1);
		}

		int outdoorTemp = (int) (Util.get1byteToShort(pData[7]))+ 40;
		int outdoorData = Util.get1byteToShort(pData[7]) ;
		if (outdoorData != old_outdoor_data) {
			mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
					+ mServiceContext.getString(R.string.Centigrade);
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			old_outdoor_data = outdoorData;
			return;
		}

		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
				&& CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
			return;
		}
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
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x09:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}

			break;
		case 0x0A:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {

				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			}
			break;
		case 0x15:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x87:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}

	}

	/**
	 * 按下的方控和释放的方控类型 不一致 则return。 1:为 方控。 2:为 面板。
	 */
	private int press_type = -1;
	private int release_type = -1;

	@Override
	public void handleSWCRelease(int keycode) {

		if (mCurrentSWCKeyCode == 0 || this.press_type != release_type) {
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
		press_type = -1;
		release_type = -1;
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}
	
	private int dealWindModePort(int data) {
		Log.d(TAG, "dealWindModePort data==" + data);
		switch (data) {
		case 0x01:
			return MyContants.WM_PARALLEL;
		case 0x02:
			return MyContants.WM_PARALLEL_DOWN;
		case 0x03:
			return MyContants.WM_DOWN;
		case 0x04:
			return MyContants.WM_UP_DOWN;
		case 0x05:
			return MyContants.WM_UP_PARALLEL;
		case 0x06:
			return MyContants.WM_UP;
		case 0x07:
			return MyContants.WM_UP_PARALLEL_DOWN;
		}
		return 0;
	}

	/**
	 * 0到54 范围 -1 右 1 左 右视不显示轨迹
	 * 
	 * @param pData
	 */
	private void readAngleInfo(byte[] pData, int size) {
		byte dataL = pData[2];
		byte dataH = pData[3];

		int eps = 0;
		int direction = 0;
		eps = Util.get2byteToInt(dataH, dataL);

		if (eps <= 0x1640) {
			direction = -1;
			eps = (int) ((eps * 54.0) / 0x1640);
		} else {
			direction = 1;
			eps = (int) (((65536 - eps) * 54.0) / 0x1640);
		}
		Log.i(TAG, "esp " + eps);
		Log.i(TAG, "direction " + direction);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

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
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
	}

	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type);
	}

	public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {
		try {
			if (cmd.length() == 0 || cmd == null || srcCmd == null) {
				return;
			}
			byte[] tem = null;
			int temp = 0;
			int i = 0;
			Log.i(TAG, "cmd str " + cmd);

			try {
				tem = new byte[cmd.getBytes("ISO-8859-1").length];
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem = cmd.getBytes("ISO-8859-1");
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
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
			Log.i(TAG, "send err " + e.getMessage());
		}

	}

	/**
	 * 
	 * @param srcCmd
	 *            所有数据
	 * @param cmd
	 *            真实数据字符串
	 * @param offset
	 */
	public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd,
			int offset, String charSet) {
		try {
			if (cmd.length() == 0 || cmd == null || srcCmd == null) {
				return;
			}
			byte[] tem = null;
			int temp = 0;
			int i = 0;
			// Log.i(TAG, "cmd str "+cmd);
			try {
				tem = new byte[cmd.getBytes(charSet).length];
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem = cmd.getBytes(charSet);
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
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
			Log.i(TAG, e.getMessage());
		}

	}

	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);
	}

	@Override
	public boolean RadioInfo() {
		return false;
	}

	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}

	/**
	 * @param pData
	 * @param size
	 */
	float barTemp;
	int tempTemp;

	private void ReadTpmsInfo(byte[] pData, int size) {
		tpmsList.clear();
		// String pressMsg = "";

		if (0xFF == Util.get2byteToInt(pData[3], pData[2])) {
			front_left_tpms.setPressureStr("** kPa");
		} else {
			front_left_tpms.setPressureStr(Util.byteToInt(pData[3]) * 256
					+ Util.byteToInt(pData[2]) + " KPa");
		}
		front_left_tpms.setTempStr("_._");
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		// front_left_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(front_left_tpms);

		// pressMsg = "";
		if (0xFF == Util.get2byteToInt(pData[5], pData[4])) {
			front_right_tpms.setPressureStr("** kPa");
		} else {
			front_right_tpms.setPressureStr(Util.byteToInt(pData[5]) * 256
					+ Util.byteToInt(pData[4]) + " KPa");
		}

		front_right_tpms.setTempStr("_._");
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		// front_right_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(front_right_tpms);

		// pressMsg = "";
		if (0xFF == Util.get2byteToInt(pData[7], pData[6])) {
			rear_left_tpms.setPressureStr("** kPa");
		} else {
			rear_left_tpms.setPressureStr(Util.byteToInt(pData[7]) * 256
					+ Util.byteToInt(pData[6]) + " KPa");
		}

		rear_left_tpms.setTempStr("_._");
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		// rear_left_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(rear_left_tpms);

		// pressMsg = "";
		if (0xFF == Util.get2byteToInt(pData[9], pData[8])) {
			rear_right_tpms.setPressureStr("** kPa");
		} else {
			rear_right_tpms.setPressureStr(Util.byteToInt(pData[9]) * 256
					+ Util.byteToInt(pData[8]) + " KPa");
		}
		rear_right_tpms.setTempStr("_._");
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		// rear_right_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(rear_right_tpms);

		// pressMsg = "";
		bk_tpms.setPressureStr("_._");
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
		// bk_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(bk_tpms);

		Log.d(TAG,
				"right_front=="
						+ (Util.byteToInt(pData[5]) * 256 + Util
								.byteToInt(pData[4])));
		Log.d(TAG,
				"left_front=="
						+ (Util.byteToInt(pData[3]) * 256 + Util
								.byteToInt(pData[2])));
		Log.d(TAG,
				"right_rear=="
						+ (Util.byteToInt(pData[9]) * 256 + Util
								.byteToInt(pData[8])));
		Log.d(TAG,
				"left_rear=="
						+ (Util.byteToInt(pData[7]) * 256 + Util
								.byteToInt(pData[6])));

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}

	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadTpmsWarnInfo(byte[] pData, int size) {
		if (tpmsList.size() < 4)
			return;
		try {
			dealTpmsWarn(Util.getData(pData[10], 0, 3),
					MyContants.TYRE_FRONT_LEFT);
			dealTpmsWarn(Util.getData(pData[10], 4, 7),
					MyContants.TYRE_FRONT_RIGHT);
			dealTpmsWarn(Util.getData(pData[11], 0, 3),
					MyContants.TYRE_REAR_LEFT);
			dealTpmsWarn(Util.getData(pData[11], 4, 7),
					MyContants.TYRE_REAR_RIGHT);
		} catch (Exception e) {
			Log.i(TAG, "ReadTpmsWarnInfo tpms err " + e.getMessage());
		}
	}

	private void dealTpmsWarn(int warnId, int index) {
		String msg = "";
		if (warnId == 0x01) {
			msg = getStr(R.string.str_nissan_pressure_low);
		}
		if (warnId == 0x02) {
			msg = getStr(R.string.str_nissan_flat_tire);
		}
		if (warnId == 0x03) {
			msg = getStr(R.string.str_nissan_excessive_tire_pressure);
		} else if (warnId == 0) {
			msg = getStr(R.string.str_nissan_normal_tire_pressure);
		}
		tpmsList.get(index).setTyrePressMsg(msg);
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}


	
	
	int old_air_touch = 0xCC;
	public boolean callBackOnTouchPort(View v, MotionEvent event) {
		Log.d(TAG, "callBackOnTouchPort v=" + v);
		switch (v.getId()) {
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330401CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33040122");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330402CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33040222");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_back_heat:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330404CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33040422");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_dual:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330408CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33040822");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_left_t_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330409CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33040922");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_wind_mode:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330411CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33041122");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_left_t_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("33040ACC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33040A22");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_right_t_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("33040CCC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33040C22");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_right_t_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("33040BCC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33040B22");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330410CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33041022");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_fan_dec:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330415CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33041522");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_fan_add:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330414CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33041422");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_cycle_btn:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330423CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33042322");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_max_front:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330426CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33042622");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_ac_max:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330427CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33042722");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_fornt_heat://rear 效果设为前除霜
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330430CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33043022");
					old_air_touch = 0x22;
				}
			}
			break;
		case R.id.air_set_wind_palle:
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (old_air_touch == 0x22) {
					sendStringCmd("330431CC");
					old_air_touch = 0xCC;
				} else if (old_air_touch == 0xCC) {
					sendStringCmd("33043122");
					old_air_touch = 0x22;
				}
			}
			break;
			
		}
		return super.callBackOnTouch(v, event);
	}

	public boolean callBackOnTouch(View v, MotionEvent event) {
		if (Util.isPort()) {
			callBackOnTouchPort(v, event);
		}
		return super.callBackOnTouch(v, event);
	}

	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
	}


	ISettingItem itemParkingSensor = null;
	ISettingItem itemCornerSensor = null;
	ISettingItem itemCentreSensor = null;
	ISettingItem itemInteriorIllumination = null;
	ISettingItem itemSpeedSensing = null;
	ISettingItem itemSelectiveDoor = null;
	ISettingItem itemIntelligentKey = null;
	ISettingItem itemLightSensitivity = null;
	ISettingItem itemLightOffDelay = null;
	ISettingItem itemSonarSwitch = null;
	ISettingItem itemFrSensorOnly = null;
	ISettingItem itemInterruptDisplay = null;
	ISettingItem itemSonarSensitivity = null;
	ISettingItem itemSonarVolume = null;

	ISettingItem itemDistanceControl = null;
	ISettingItem itemLaneDeparturePrevention = null;
	ISettingItem itemFrBlindSpot = null;
	ISettingItem itemForwardCollision = null;
	ISettingItem itemLaneDepartureWarn = null;
	ISettingItem itemBlindSpot = null;

	ISettingItem itemLeftHeadrestShows = null;
	ISettingItem itemRightHeadrestShows = null;
	
	ISettingItem itemSettingDefault = null;
	ISettingItem itemSourceState = null;

	ArrayList<ISettingItem> settingList = null;

	IMenuItem menuSetting = null;

	String ParkingSensor[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String CornerSensor[][] = {
			{ getStr(R.string.str_nissan_num_0),
					getStr(R.string.str_nissan_num_1),
					getStr(R.string.str_nissan_num_2),
					getStr(R.string.str_nissan_num_3),
					getStr(R.string.str_nissan_num_4) },
			{ "83023100", "83023101", "83023101", "83023101", "83023101" } };

	String CentreSensor[][] = {
			{ getStr(R.string.str_nissan_num_0),
					getStr(R.string.str_nissan_num_1),
					getStr(R.string.str_nissan_num_2),
					getStr(R.string.str_nissan_num_3),
					getStr(R.string.str_nissan_num_4) },
			{ "83023100", "83023101", "83023101", "83023101", "83023101" } };
	String InteriorIllumination[][] = {
			{ getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String SpeedSensing[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String SelectiveDoor[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String IntelligentKey[][] = {
			{ getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String LightSensitivity[][] = {
			{ getStr(R.string.str_nissan_num_0),
					getStr(R.string.str_nissan_num_1),
					getStr(R.string.str_nissan_num_2),
					getStr(R.string.str_nissan_num_3),
					getStr(R.string.str_nissan_num_4) },
			{ "83023100", "83023101", "83023101", "83023101", "83023101" } };
	String LightOffDelay[][] = {
			{ getStr(R.string.HDF1_0s), getStr(R.string.HDF1_15s),
					getStr(R.string.HDF1_30s), getStr(R.string.Jeep_45s),
					getStr(R.string.Jeep_60s), getStr(R.string.Jeep_90s),
					getStr(R.string.zotye6), getStr(R.string.str_nissan_150S),
					getStr(R.string.zotye9) },
			{ "83023100", "83023101", "83023101", "83023101", "83023101" } };
	String SonarSwitch[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String FrSensorOnly[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String InterruptDisplay[][] = {
			{ getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String SonarSensitivity[][] = {
			{ getStr(R.string.bnr_nissan_level_1),
					getStr(R.string.bnr_nissan_level_2),
					getStr(R.string.bnr_nissan_level_3) },
			{ "83023100", "83023101", "83023101" } };
	String SonarVolume[][] = {
			{ getStr(R.string.bnr_nissan_level_1),
					getStr(R.string.bnr_nissan_level_2),
					getStr(R.string.bnr_nissan_level_3) },
			{ "83023100", "83023101", "83023101" } };

	String DistanceControl[][] = {
			{ getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String LaneDeparturePrevention[][] = {
			{ getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };

	String FrBlindSpot[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String ForwardCollision[][] = {
			{ getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String LaneDepartureWarn[][] = {
			{ getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String BlindSpot[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };

	String LeftHeadrestShows[][] = {
			{ getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	String RightHeadrestShows[][] = {
			{ getStr(R.string.OFF), getStr(R.string.ON) },
			{ "", "" } };
	
	String SourceState[][] = {
			{ getStr(R.string.str_nissan_original_options), getStr(R.string.str_nissan_installation_source) },
			{ "390100", "390101" } };

	private void initSetting() {
		if (settingList == null) {
			settingList = new ArrayList<ISettingItem>();
		}
		if (menuSetting == null) {
			menuSetting = new MenuItem();
		}

		if (itemParkingSensor == null) {
			itemParkingSensor = new SettingItem();
		}
		itemParkingSensor
				.setItemTitle(getStr(R.string.str_nissan_parking_sensor));
		itemParkingSensor.setItemDialogStr(ParkingSensor);
		itemParkingSensor.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemCornerSensor == null) {
			itemCornerSensor = new SettingItem();
		}
		itemCornerSensor
				.setItemTitle(getStr(R.string.str_nissan_corner_sensor));
		// itemCornerSensor.setItemDialogStr(CornerSensor);
		itemCornerSensor.setShowValue("0");
		itemCornerSensor.setItemTitleRid(R.string.str_nissan_corner_sensor);
		itemCornerSensor
				.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);

		if (itemCentreSensor == null) {
			itemCentreSensor = new SettingItem();
		}
		itemCentreSensor
				.setItemTitle(getStr(R.string.str_nissan_centre_sensor));
		// itemCentreSensor.setItemDialogStr(CentreSensor);
		itemCentreSensor.setShowValue("0");
		itemCentreSensor.setItemTitleRid(R.string.str_nissan_centre_sensor);
		itemCentreSensor
				.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);

		if (itemInteriorIllumination == null) {
			itemInteriorIllumination = new SettingItem();
		}
		itemInteriorIllumination
				.setItemTitle(getStr(R.string.str_nissan_interior_illumination));
		itemInteriorIllumination.setItemDialogStr(InteriorIllumination);
		itemInteriorIllumination.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemSpeedSensing == null) {
			itemSpeedSensing = new SettingItem();
		}
		itemSpeedSensing
				.setItemTitle(getStr(R.string.str_nissan_speed_sensing));
		itemSpeedSensing.setItemDialogStr(SpeedSensing);
		itemSpeedSensing.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemSelectiveDoor == null) {
			itemSelectiveDoor = new SettingItem();
		}
		itemSelectiveDoor
				.setItemTitle(getStr(R.string.str_nissan_selective_door));
		itemSelectiveDoor.setItemDialogStr(SelectiveDoor);
		itemSelectiveDoor.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemIntelligentKey == null) {
			itemIntelligentKey = new SettingItem();
		}
		itemIntelligentKey
				.setItemTitle(getStr(R.string.str_nissan_intelligent_key));
		itemIntelligentKey.setItemDialogStr(IntelligentKey);
		itemIntelligentKey.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemLightSensitivity == null) {
			itemLightSensitivity = new SettingItem();
		}
		itemLightSensitivity
				.setItemTitle(getStr(R.string.str_nissan_light_sensitivity));
		// itemLightSensitivity.setItemDialogStr(LightSensitivity);
		itemLightSensitivity.setShowValue("0");
		itemLightSensitivity
				.setItemTitleRid(R.string.str_nissan_light_sensitivity);
		itemLightSensitivity
				.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);

		if (itemLightOffDelay == null) {
			itemLightOffDelay = new SettingItem();
		}
		itemLightOffDelay
				.setItemTitle(getStr(R.string.str_nissan_light_off_delay));
		// itemLightOffDelay.setItemDialogStr(LightOffDelay);
		itemLightOffDelay.setShowValue("0S");
		itemLightOffDelay.setItemTitleRid(R.string.str_nissan_light_off_delay);
		itemLightOffDelay
				.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);

		if (itemSonarSwitch == null) {
			itemSonarSwitch = new SettingItem();
		}
		itemSonarSwitch.setItemTitle(getStr(R.string.str_nissan_sonar));
		itemSonarSwitch.setItemDialogStr(SonarSwitch);
		itemSonarSwitch.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemFrSensorOnly == null) {
			itemFrSensorOnly = new SettingItem();
		}
		itemFrSensorOnly
				.setItemTitle(getStr(R.string.str_nissan_fr_sensor_only));
		itemFrSensorOnly.setItemDialogStr(FrSensorOnly);
		itemFrSensorOnly.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemInterruptDisplay == null) {
			itemInterruptDisplay = new SettingItem();
		}
		itemInterruptDisplay
				.setItemTitle(getStr(R.string.str_nissan_interrupt_display));
		itemInterruptDisplay.setItemDialogStr(InterruptDisplay);
		itemInterruptDisplay.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemSonarSensitivity == null) {
			itemSonarSensitivity = new SettingItem();
		}
		itemSonarSensitivity
				.setItemTitle(getStr(R.string.str_nissan_sonar_sensitivity));
		// itemSonarSensitivity.setItemDialogStr(SonarSensitivity);
		itemSonarSensitivity.setShowValue("1");
		itemSonarSensitivity
				.setItemTitleRid(R.string.str_nissan_sonar_sensitivity);
		itemSonarSensitivity
				.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);

		if (itemSonarVolume == null) {
			itemSonarVolume = new SettingItem();
		}
		itemSonarVolume.setItemTitle(getStr(R.string.str_nissan_sonar_volume));
		// itemSonarVolume.setItemDialogStr(SonarVolume);
		itemSonarVolume.setShowValue("1");
		itemSonarVolume.setItemTitleRid(R.string.str_nissan_sonar_volume);
		itemSonarVolume
				.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);

		if (itemDistanceControl == null) {
			itemDistanceControl = new SettingItem();
		}
		itemDistanceControl
				.setItemTitle(getStr(R.string.str_nissan_distance_control));
		itemDistanceControl.setItemDialogStr(DistanceControl);
		itemDistanceControl.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemLaneDeparturePrevention == null) {
			itemLaneDeparturePrevention = new SettingItem();
		}
		itemLaneDeparturePrevention
				.setItemTitle(getStr(R.string.str_nissan_lane_departure_prevention));
		itemLaneDeparturePrevention.setItemDialogStr(LaneDeparturePrevention);
		itemLaneDeparturePrevention.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemFrBlindSpot == null) {
			itemFrBlindSpot = new SettingItem();
		}
		itemFrBlindSpot.setItemTitle(getStr(R.string.str_nissan_fr_blind_spot));
		itemFrBlindSpot.setItemDialogStr(FrBlindSpot);
		itemFrBlindSpot.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemForwardCollision == null) {
			itemForwardCollision = new SettingItem();
		}
		itemForwardCollision
				.setItemTitle(getStr(R.string.str_nissan_forward_collision));
		itemForwardCollision.setItemDialogStr(ForwardCollision);
		itemForwardCollision.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemLaneDepartureWarn == null) {
			itemLaneDepartureWarn = new SettingItem();
		}
		itemLaneDepartureWarn
				.setItemTitle(getStr(R.string.str_nissan_lane_departure_warn));
		itemLaneDepartureWarn.setItemDialogStr(LaneDepartureWarn);
		itemLaneDepartureWarn.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemBlindSpot == null) {
			itemBlindSpot = new SettingItem();
		}
		itemBlindSpot.setItemTitle(getStr(R.string.str_nissan_blind_spot));
		itemBlindSpot.setItemDialogStr(BlindSpot);
		itemBlindSpot.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemLeftHeadrestShows == null) {
			itemLeftHeadrestShows = new SettingItem();
		}
		itemLeftHeadrestShows
				.setItemTitle(getStr(R.string.str_nissan_left_headrest_shows));
		itemLeftHeadrestShows.setItemDialogStr(LeftHeadrestShows);
		itemLeftHeadrestShows.setItemType(MyContants.SETTING_NO_DIALOG);

		if (itemRightHeadrestShows == null) {
			itemRightHeadrestShows = new SettingItem();
		}
		itemRightHeadrestShows
				.setItemTitle(getStr(R.string.str_nissan_right_headrest_shows));
		itemRightHeadrestShows.setItemDialogStr(RightHeadrestShows);
		itemRightHeadrestShows.setItemType(MyContants.SETTING_NO_DIALOG);
		
		if (itemSettingDefault == null) {
			itemSettingDefault = new SettingItem();
		}
		itemSettingDefault
				.setItemTitle(getStr(R.string.str_nissan_return_default));
		//itemSettingDefault.setItemDialogStr(RightHeadrestShows);
		itemSettingDefault.setShowValue("");
		itemSettingDefault.setItemType(MyContants.SETTING_NO_DIALOG);
		
		if (itemSourceState == null) {
			itemSourceState = new SettingItem();
		}
		itemSourceState
				.setItemTitle(getStr(R.string.str_nissan_source_state));
		itemSourceState.setItemDialogStr(SourceState);
		itemSettingDefault
		.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		settingList.clear();
		settingList = addToSettingItem(settingList, itemParkingSensor);
		settingList = addToSettingItem(settingList, itemCornerSensor);
		settingList = addToSettingItem(settingList, itemCentreSensor);
		settingList = addToSettingItem(settingList, itemInteriorIllumination);
		settingList = addToSettingItem(settingList, itemSpeedSensing);
		settingList = addToSettingItem(settingList, itemSelectiveDoor);
		settingList = addToSettingItem(settingList, itemIntelligentKey);
		settingList = addToSettingItem(settingList, itemLightSensitivity);
		settingList = addToSettingItem(settingList, itemLightOffDelay);
		settingList = addToSettingItem(settingList, itemSonarSwitch);
		settingList = addToSettingItem(settingList, itemFrSensorOnly);
		settingList = addToSettingItem(settingList, itemInterruptDisplay);
		settingList = addToSettingItem(settingList, itemSonarSensitivity);
		settingList = addToSettingItem(settingList, itemSonarVolume);
		settingList = addToSettingItem(settingList, itemDistanceControl);
		settingList = addToSettingItem(settingList, itemLaneDeparturePrevention);
		settingList = addToSettingItem(settingList, itemFrBlindSpot);
		settingList = addToSettingItem(settingList, itemForwardCollision);
		settingList = addToSettingItem(settingList, itemLaneDepartureWarn);
		settingList = addToSettingItem(settingList, itemBlindSpot);
		settingList = addToSettingItem(settingList, itemLeftHeadrestShows);
		settingList = addToSettingItem(settingList, itemRightHeadrestShows);
		settingList = addToSettingItem(settingList, itemSettingDefault);
		settingList = addToSettingItem(settingList, itemSourceState);
		menuSetting.setMenuTitle(getStr(R.string.raise_hd_set_one));
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_parking_sensor))) {
            sendStringCmd("340101");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_interior_illumination))){
        	sendStringCmd("350101");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_speed_sensing))){
        	sendStringCmd("350106");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_selective_door))){
        	sendStringCmd("350107");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_intelligent_key))){
        	sendStringCmd("350108");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_sonar))){
        	sendStringCmd("360101");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_fr_sensor_only))){
        	sendStringCmd("360102");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_interrupt_display))){
        	sendStringCmd("360103");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_distance_control))){
        	sendStringCmd("370101");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_lane_departure_prevention))){
        	sendStringCmd("370102");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_fr_blind_spot))){
        	sendStringCmd("370103");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_forward_collision))){
        	sendStringCmd("370104");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_lane_departure_warn))){
        	sendStringCmd("370105");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_blind_spot))){
        	sendStringCmd("370106");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_left_headrest_shows))){
        	sendStringCmd("380101");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_right_headrest_shows))){
        	sendStringCmd("380102");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_return_default))){
        	sendStringCmd("350109");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_source_state))){
        	itemSourceState.setItemIndex(which);
        }
		
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickLeft(iSettingItem);
		int showValue = 0;
		byte cmdArr[] = new byte[4];
		if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_corner_sensor))) {
			cmdArr[0] = (byte) 0x34;
			cmdArr[1] = 0x01;
			showValue = Integer.parseInt(itemCornerSensor.getShowValue());
			showValue -= 1;
			if (showValue <= 0) {
				showValue = 0;
			}
			itemCornerSensor.setShowValue("" + showValue);
			cmdArr[2] = 0x02;
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_centre_sensor))) {
			cmdArr[0] = (byte) 0x34;
			cmdArr[1] = 0x01;
			showValue = Integer.parseInt(itemCentreSensor.getShowValue());
			showValue -= 1;
			if (showValue <= 0) {
				showValue = 0;
			}
			itemCentreSensor.setShowValue("" + showValue);
			cmdArr[2] = 0x04;
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_light_sensitivity))) {
			cmdArr[0] = (byte) 0x35;
			cmdArr[1] = 0x01;
			showValue = Integer.parseInt(itemLightSensitivity.getShowValue());
			showValue -= 1;
			if (showValue <= 0) {
				showValue = 0;
			}
			itemCentreSensor.setShowValue("" + showValue);
			cmdArr[2] = 0x02;
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_light_off_delay))) {
			cmdArr[0] = (byte) 0x35;
			cmdArr[1] = 0x01;
			String[] mShow = itemLightOffDelay.getShowValue().split("S");
			showValue = Integer.parseInt(mShow[0]);
			if (showValue <= 60) {
				showValue -= 15;
			} else {
				showValue -= 30;
			}

			// if(mShow.equals("180S")){
			// mShow = "150S";
			// }else if(mShow.equals("150S")){
			// mShow = "120S";
			// }else if(mShow.equals("120S")){
			// mShow = "90S";
			// }else if(mShow.equals("90S")){
			// mShow = "60S";
			// }
			//
			if (showValue <= 0) {
				showValue = 0;
			}
			itemLightOffDelay.setShowValue(showValue+"S");
			cmdArr[2] = 0x04;
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_sonar_sensitivity))) {
			cmdArr[0] = (byte) 0x36;
			cmdArr[1] = 0x01;
			showValue = Integer.parseInt(itemSonarSensitivity.getShowValue());
			showValue -= 1;
			if (showValue <= 1) {
				showValue = 1;
			}
			itemSonarSensitivity.setShowValue("" + showValue);
			cmdArr[2] = 0x04;
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_sonar_volume))) {
			cmdArr[0] = (byte) 0x36;
			cmdArr[1] = 0x01;
			showValue = Integer.parseInt(itemSonarVolume.getShowValue());
			showValue -= 1;
			if (showValue <= 1) {
				showValue = 1;
			}
			itemSonarVolume.setShowValue("" + showValue);
			cmdArr[2] = 0x06;
		}
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		super.callBackSetClickRight(iSettingItem);
		int showValue = 0;
		byte cmdArr[] = new byte[4];
		cmdArr[0] = (byte) 0x34;
		cmdArr[1] = 0x01;
		if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_corner_sensor))) {
			showValue = Integer.parseInt(itemCornerSensor.getShowValue());
			showValue += 1;
			if (showValue >= 4) {
				showValue = 4;
			}
			itemCornerSensor.setShowValue("" + showValue);
			cmdArr[2] = 0x03;
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_centre_sensor))) {
			cmdArr[0] = (byte) 0x34;
			cmdArr[1] = 0x01;
			showValue = Integer.parseInt(itemCentreSensor.getShowValue());
			showValue += 1;
			if (showValue >= 4) {
				showValue = 4;
			}
			itemCentreSensor.setShowValue("" + showValue);
			cmdArr[2] = 0x05;
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_light_sensitivity))) {
			cmdArr[0] = (byte) 0x35;
			cmdArr[1] = 0x01;
			showValue = Integer.parseInt(itemLightSensitivity.getShowValue());
			showValue += 1;
			if (showValue >= 4) {
				showValue = 4;
			}
			itemLightSensitivity.setShowValue("" + showValue);
			cmdArr[2] = 0x03;
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_light_off_delay))) {
			cmdArr[0] = (byte) 0x35;
			cmdArr[1] = 0x01;
			String[] mShow = itemLightOffDelay.getShowValue().split("S");
			showValue = Integer.parseInt(mShow[0]);
			if (showValue >= 60) {
				showValue += 30;
			} else {
				showValue += 15;
			}

			if (showValue >= 180) {
				showValue = 180;
			}
			itemLightOffDelay.setShowValue(showValue+"S");
			cmdArr[2] = 0x05;
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_sonar_sensitivity))) {
			cmdArr[0] = (byte) 0x36;
			cmdArr[1] = 0x01;
			showValue = Integer.parseInt(itemSonarSensitivity.getShowValue());
			showValue += 1;
			if (showValue >= 3) {
				showValue = 3;
			}
			itemSonarSensitivity.setShowValue("" + showValue);
			cmdArr[2] = 0x05;
		} else if (iSettingItem.getItemTitle().equals(
				getStr(R.string.str_nissan_sonar_volume))) {
			cmdArr[0] = (byte) 0x36;
			cmdArr[1] = 0x01;
			showValue = Integer.parseInt(itemSonarVolume.getShowValue());
			showValue += 1;
			if (showValue >= 3) {
				showValue = 3;
			}
			itemSonarVolume.setShowValue("" + showValue);
			cmdArr[2] = 0x07;
		}
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	public void sendStringCmd(String str) {
		byte[] cmdArr = null;
		cmdArr = ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
	}

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;

	class ChangAnRadarOnClick implements RadarOnClick {
		@Override
		public void OnClick(View v, int value, boolean fromUser) {

			switch (v.getId()) {
			case R.id.camera_change:
				break;
			case R.id.crtl_360_front:
			{
				 byte [] cmdChange =new byte[3];
				 cmdChange[0]=(byte) 0xC7;
				 cmdChange[1]=0x01;
				 cmdChange[2]=0x01; 
				 sendCmdToCan(cmdChange, cmdChange.length);
				 cmdChange=null;
			}
				break;
			case R.id.crtl_360_rear:
			{
				 byte [] cmdChange =new byte[3];
				 cmdChange[0]=(byte) 0xC7;
				 cmdChange[1]=0x01;
				 cmdChange[2]=0x02; 
				 sendCmdToCan(cmdChange, cmdChange.length);
				 cmdChange=null;
			}
				break;
			case R.id.crtl_360_left:
			{
				 byte [] cmdChange =new byte[3];
				 cmdChange[0]=(byte) 0xC7;
				 cmdChange[1]=0x01;
				 cmdChange[2]=0x03; 
				 sendCmdToCan(cmdChange, cmdChange.length);
				 cmdChange=null;
			}
				break;
			case R.id.crtl_360_right:
			{
				 byte [] cmdChange =new byte[3];
				 cmdChange[0]=(byte) 0xC7;
				 cmdChange[1]=0x01;
				 cmdChange[2]=0x04; 
				 sendCmdToCan(cmdChange, cmdChange.length);
				 cmdChange=null;
			}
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

	private static final int DISMISS_ICON = 2;
	private static final int SHOW_DIALOG = 3;
	private static final int CHANG_BG = 1;
	Handler myHandler = new Handler() {
		public void handleMessage(Message msg) {

			switch (msg.what) {
			case CHANG_BG:

				break;
			case DISMISS_ICON:
				Log.i(TAG, "dismiss ctrl icon");
				layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout()
						.findViewById(R.id.layout_360_ctrl);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl = null;

				imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
						R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close = (ImageButton) mRadarVedioView
						.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				camera_close = null;
				break;
			case SHOW_DIALOG:

				break;
			}
		};
	};

	ArrayList<ICarInfoItem> myCarInfoList = null;

	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}

	ICarInfoItem item_cont_trip = null;
	ICarInfoItem item_sum_trip = null;
	ICarInfoItem item_everage_oil = null;

	private void ReadCarMsgPort(byte[] pData, int size) {
		if (myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
			item_cont_trip = new CarInfoItem();
			item_sum_trip = new CarInfoItem();
			item_everage_oil = new CarInfoItem();
		}

		int cont_trip = Util.get2byteToInt(pData[7], pData[6]);
		float everage_oil = Util.get2byteToInt(pData[9], pData[8]);
		int sum_trip = Util.get4byteToInt(pData[5], pData[4], pData[3],
				pData[2]);

		Log.d(TAG, "ReadCarMsgPort item_cont_trip=" + cont_trip);
		Log.d(TAG, "ReadCarMsgPort item_everage_oil=" + everage_oil);
		Log.d(TAG, "ReadCarMsgPort item_sum_trip=" + sum_trip);

		item_cont_trip.setTitle(getStr(R.string.lefttrip)); // 续航里程
		item_cont_trip.setValue(cont_trip + "KM");
		item_sum_trip.setTitle(getStr(R.string.hw_jac_sum_mile)); // 总里程
		item_sum_trip.setValue(sum_trip + "KM");
		item_everage_oil.setTitle(getStr(R.string.avrageoil)); // 平均油耗
		item_everage_oil.setValue(String.format("%.0f", everage_oil) + "L/km");

		if (!myCarInfoList.contains(item_cont_trip)) {
			myCarInfoList.add(item_cont_trip);
		}
		if (!myCarInfoList.contains(item_sum_trip)) {
			myCarInfoList.add(item_sum_trip);
		}
		if ((int) everage_oil == 0xFFFF) {
			item_everage_oil.setValue("----");
		} else {
			if (!myCarInfoList.contains(item_everage_oil)) {
				myCarInfoList.add(item_everage_oil);
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		Log.d(TAG, "OnItemClickCanMenuFragment canActivity==" + canActivity);
		if (imageID == R.drawable.can_setting) {
			((CanActivity) canActivity).switchFragment(HW_SettingFragmet.class
					.getName());
		} else if (imageID == R.drawable.can_air) {
			((CanActivity) canActivity)
					.switchFragment(Fragment_AirSetMondeo.class.getName());
		} else if (imageID == R.drawable.can_tpms) {
			((CanActivity) canActivity).switchFragment(TpmsFragment.class
					.getName());
		}else if (imageID == R.drawable.can_panorama){
			handle360Video(true);
		} else if (imageID == R.drawable.can_info) {
			((CanActivity) canActivity).switchFragment(CarInfoUIFragment.class
					.getName());
		}
	}

	@Override
	public void dealAirSet() {
		if (Util.isPort()) {
			if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
				CanApp.GetInstance().getActivity().finish();
			} else {
				Util.goToFragment(mServiceContext,
						Fragment_AirSetMondeo.class.getName());
			}
		}
	}

}
