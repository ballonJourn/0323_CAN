package com.hcn.autocan.hiworld.cadillac;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanOnstarWindow;
import com.hcn.autocan.View.CanOnstarWindow.IcloseOnStart;
import com.hcn.autocan.View.CanOnstarWindow_Port;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.onstar.OnStar;
import com.hcn.autocan.hiworld.gm.onstar.OnStarPortFragment;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import android.content.Context;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import java.math.BigDecimal;
import java.util.ArrayList;

import static android.carsource.McuConstant.K_BACK;

/**
 * 协议文档：GMP003_凯迪拉克全兼容_V2.1_2018.07.25.pdf
 * 说明：
 * 1、原车保留主机，原车主机视频由后装导航AUX输入显示。通过触摸坐标和面板按键指令可以控制原车主机。
 * 可以理解为 右视功能。
 * 2、面板按键只实现 音量加减、上下曲 power 返回。其他功能由触摸坐标控制
 * 3、协议厂回复 只考虑凯迪拉克 不用考虑协议中的 新新君越
 */
public class HiWorld_Decorder_Cadillac extends CanDataBaseDecorder {

	private String TAG = MyContants.TAG + "HW_Cadillac_";
	private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();
	private FrontRadarWindow mFrontRadarView = null;
	protected CanAirWindowDisp mAirView = null;
	private IAir air_obj;
	private CanBusData_HW_Cadillac mCanbusData = null;

	int[][] GM_Menu = {
			{ R.drawable.can_air, R.string.main_carAir },
			{R.drawable.can_kmrodb_n, R.string.od_car_DVD },};

	int[] AIR_VISIBLE_ID = {
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up,

			R.id.air_set_wind_palle,
			R.id.air_set_wind_down
			,R.id.air_set_mode_sub,
			R.id.air_set_mode_add
	};
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ac_max,
			R.id.air_set_cycle_auto
			,R.id.air_set_wind_mode};

	int[] AIR_VISIBLE_ID_NO_CHAIR_HEAT = {
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down
			,R.id.air_set_mode_sub,
			R.id.air_set_mode_add
	};
	int[] AIR_INVISIBLE_ID_NO_CHAIR_HEAT = {
			R.id.air_set_ac_max,
			R.id.air_set_cycle_auto
			,R.id.air_set_wind_mode,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,};

	private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

	public HiWorld_Decorder_Cadillac(Context mContext) {
		super(mContext);
		mCanbusData = (CanBusData_HW_Cadillac) getCanbusData();
		air_obj = new AIR();

		//SRX 才有座椅加热
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_Cadillac_SRX){
			air_obj.setVisibleID(AIR_VISIBLE_ID);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		}else{
			air_obj.setVisibleID(AIR_VISIBLE_ID_NO_CHAIR_HEAT);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_NO_CHAIR_HEAT);
		}

		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mRadarOnClick=new CadillacRadarOnClick();
		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			//
			@Override
			public void OnTouch(View v, MotionEvent event) {
				if( mbackCarStatus==1){
					return;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					byte[] data = new byte[8];
					data[0] = 0x06;
					data[1] = 0x2C;
					data[2] = 0x01;
					int x_temp=(int)(0.977*event.getX()); //1024 映射为1000
					data[3] =(byte)((x_temp>>8)&0xff); //截取高8位
					data[4] = (byte)(x_temp&0xff); //截取低八位
					int y_temp=(int)(1.7*event.getY()); //600 映射为 1024
					data[5] = (byte)((y_temp>>8)&0xff);
					data[6] = (byte)(y_temp&0xff);
					data[7] = 0x00;// 保留
					sendCmdToCan(data, data.length);


				} else if( event.getAction() == MotionEvent.ACTION_DOWN){
					ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
					camera_close.setVisibility(View.VISIBLE);
					camera_close=null;
					imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
					imgv.setVisibility(View.INVISIBLE);

					layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
					layout_360_ctrl.setVisibility(View.VISIBLE);
					Button btn_temp;
					btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
					btn_temp.setVisibility(View.VISIBLE);
					btn_temp.setText(R.string.str_key_vol_add);
					btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
					btn_temp.setVisibility(View.VISIBLE);
					btn_temp.setText(R.string.str_key_vol_sub);
					btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
					btn_temp.setVisibility(View.VISIBLE);
					btn_temp.setText(R.string.str_key_pre);
					btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
					btn_temp.setVisibility(View.VISIBLE );
					btn_temp.setText(R.string.str_key_next);
					btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
					btn_temp.setVisibility(View.VISIBLE);
					btn_temp.setText(R.string.str_key_home);
					btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
					btn_temp.setVisibility(View.VISIBLE);
					btn_temp.setText(R.string.str_key_power);

					btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
					btn_temp.setVisibility(View.VISIBLE);
					btn_temp.setText(R.string.str_key_return);

					btn_temp = null;

					mHandler.removeMessages(DISMISS_ICON);
					mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);

					byte[] data = new byte[8];
					data[0] = 0x06;
					data[1] = 0x2C;
					data[2] = 0x01;
					int x_temp=(int)(0.977*event.getX()); //1024 映射为1000
					data[3] =(byte)((x_temp>>8)&0xff); //截取高8位
					data[4] = (byte)(x_temp&0xff); //截取低八位
					int y_temp=(int)(1.7*event.getY()); //600 映射为 1024
					data[5] = (byte)((y_temp>>8)&0xff);
					data[6] = (byte)(y_temp&0xff);
					data[7] = 0x00;// 保留
					sendCmdToCan(data, data.length);

				}
			}
		});
	}


	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_Cadillac_SRX){
			sendStringCmd("02241507");
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_Cadillac_ATX){
			sendStringCmd("02242B07");
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_Cadillac_XTS){
			sendStringCmd("02242C07");
		}
	}

	@Override
	public void beforeBack() {
		super.beforeBack();
		mHandler.removeMessages(DISMISS_ICON);
		mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 50);
	}

	@Override
	public void afterBack() {
		super.afterBack();
		if(is_touch_flag==true){
			PerformSWCKey(K_BACK);
			is_touch_flag=false;
		}
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		return GM_Menu;
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanBusData_HW_Cadillac();
		}
		return mCanbusData;
	}


	/**
	 * 
	 * @param real
	 * @param temp
	 * @return 不一致返回true。 一致 返回false。
	 */
	public boolean checkDiff(byte[] real, byte[] temp) {
		if (real == null || temp == null)
			return true;
		try {
			// 第三个数据开始才是真实数据内容。
			for (int i = 2; i < real[0] + 2; i++) {
				if (real[i] != temp[i]) {
					Log.i(TAG, "diff");
					return true;
				}
			}
		} catch (Exception e) {
			Log.i(TAG, "check diff err");
			return true;
		}
		return false;
	}

	private byte[] airArr = null;
	private byte[] carinfoArr = null;
	private byte[] pannelArr = null;
	private byte[] knobArr = null;
	private byte[] radar_arr = null;
	private byte[] version_arr = null;

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub

		switch (pData[1]) {
		case 0x11:
			if (!checkDiff(pData, carinfoArr)) {
				return false;
			}
			carinfoArr = pData;
			ReadCarInfo(pData, size);
			break;
//		case 0x2A:// 面板按键
//			if (!checkDiff(pData, pannelArr)) {
//				return false;
//			}
//			pannelArr = pData;
//			release_type = 2;
//			if ((pData[3] & 0xff) == 1) {
//				panelClick(pData[2] & 0xFF);
//				press_type = 2;
//			} else {
//				handleSWCRelease(mCurrentSWCKeyCode);
//			}
//			break;
//		case 0x22:
//			if (!checkDiff(pData, knobArr)) {
//				return false;
//			}
//			knobArr = pData;
//			ReadKnob(pData, size);
//			break;
		case 0x31:
			if (!checkDiff(pData, airArr)) {
				return false;
			}
			airArr = pData;
			ReadAirInfo(pData, size);

			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x12:
			ReadDoorInfo(pData, size);
			break;
		case 0x41:
			if (!checkDiff(pData, radar_arr)) {
				return false;
			}
			radar_arr = pData;
			ReadRadarInfo(pData, size);
			break;
		case (byte) 0xF0:
			if (!checkDiff(pData, version_arr)) {
				return false;
			}
			version_arr = pData;
			updateVersionInfo(mCanbusData,pData, size);
			break;
		}

		return false;
	}


	private void panelClick(int keyCode) {
		// TODO Auto-generated method stu
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch (keyCode) {
		case 0x01:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x02:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x03:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x05:
			Util.startFileManager(mServiceContext);
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
			break;
		case 0x0B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
			break;
		case 0x0C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
			break;
		case 0x0D:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
			break;
		case 0x0E:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
			break;
		case 0x0F:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
			break;
		case 0x10:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x11:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
			break;
		case 0x19:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x24:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
			break;
		case 0x2B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
			break;
		case 0x2F: //协议厂回复 只考虑凯迪拉克 不用考虑协议中的 新新君越
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
					|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x32:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
			break;
		case 0x40:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x41:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;

		default:
			break;
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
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
		case 0x05:
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x08:// 上一曲，菜单左
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x09:// 下一曲，菜单右
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x18:// 短按为mode，长按为菜单
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
		}
	}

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

	public void handleSWCLongPress() {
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
		case OpandoraKeyIndex.KEY_MODE://
			PerformSWCKey(OpandoraKeyIndex.KEY_MENU,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		default:
			break;
		}
	}

	/**
	 * 按下的方控和释放的方控类型 不一致 则return。 1:为 方控。 2:为 面板。
	 */
	private int press_type = -1;
	private int release_type = -1;

	private void ReadCarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		// 方控
		release_type = 1;
		if ((pData[5] & 0xff) == 1) {
			press_type = 1;
			handleSWCPress(pData[4] & 0xFF);
		} else {
			handleSWCRelease(mCurrentSWCKeyCode);
		}

	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		// Log.i(TAG, "radar mRadarView ");
		mRadarVedioView.mRearLeft = getRadarLevelFormDis(pData[2]);
		mRadarVedioView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
		mRadarVedioView.mRearMidRight = getRadarLevelFormDis(pData[4]);
		mRadarVedioView.mRearRight = getRadarLevelFormDis(pData[5]);
		mFrontRadarView.mRearLeft = getRadarLevelFormDis(pData[2]);
		mFrontRadarView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
		mFrontRadarView.mRearMidRight = getRadarLevelFormDis(pData[4]);
		mFrontRadarView.mRearRight = getRadarLevelFormDis(pData[5]);

		mRadarVedioView.mFrontLeft = getRadarLevelFormDis(pData[6]);
		mRadarVedioView.mFrontMidLeft = getRadarLevelFormDis(pData[7]);
		mRadarVedioView.mFrontMidRight = getRadarLevelFormDis(pData[8]);
		mRadarVedioView.mFrontRight = getRadarLevelFormDis(pData[9]);
		mFrontRadarView.mFrontLeft = getRadarLevelFormDis(pData[6]);
		mFrontRadarView.mFrontMidLeft = getRadarLevelFormDis(pData[7]);
		mFrontRadarView.mFrontMidRight = getRadarLevelFormDis(pData[8]);
		mFrontRadarView.mFrontRight = getRadarLevelFormDis(pData[9]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}
	}

	// 车门数据有变化才刷新
	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size) {
		mDoorView.mFrontLeft = Util.getData(pData[4], 7, 7);
		mDoorView.mFrontRight = Util.getData(pData[4], 6, 6);
		mDoorView.mRearLeft = Util.getData(pData[4], 5, 5);
		mDoorView.mRearRight = Util.getData(pData[4], 4, 4);
		mDoorView.mRear = Util.getData(pData[4], 3, 3);
		mDoorView.mFront = Util.getData(pData[4], 2, 2);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != pData[4])
				mDoorView.RefreshWithoutTimeout();
		}
		old_door_data = pData[4];
	}

	int old_outdoor_data = 0;

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.airDisplay(Util.getData(pData[2], 7, 7));
		air_obj.airPower(Util.getData(pData[2], 6, 6));
		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		//ac  auto ac 为1 时统一显示为ac 开。
		if(Util.getData(pData[2],0,1)!=0){
			air_obj.AC(1);
		}else{
			air_obj.AC(0);
		}

		if (Util.getData(pData[3], 7, 7) == 0) // 副驾驶右边 加热 0/通风 1 加热与通风互斥。
		{
			air_obj.rightChairHeat(Util.getData(pData[4], 2, 3));
			air_obj.rightChairWind(0);
		} else {
			air_obj.rightChairWind(Util.getData(pData[4], 2, 3));
			air_obj.rightChairHeat(0);
		}

		if (Util.getData(pData[3], 6, 6) == 0) // 主驾驶 车左边 加热 0/ 通风 1
		{
			air_obj.leftChairHeat(Util.getData(pData[4], 0, 1));
			air_obj.leftChairWind(0);
		} else {
			air_obj.leftChairWind(Util.getData(pData[4], 0, 1));
			air_obj.leftChairHeat(0);
		}



		if (Util.getData(pData[3], 4, 4) == 0) {
			air_obj.cycleMode(2);// 外
		} else {
			air_obj.cycleMode(1); // 内
		}
		if (Util.getData(pData[3], 3, 3) == 1) {
			air_obj.cycleMode(3);
		}

		air_obj.rearDisFog(Util.getData(pData[4], 5, 5));
		air_obj.autoDisFog(Util.getData(pData[4], 6, 6));
		if(pData[6]==2){
			air_obj.frontDisFog(1);
		}else{
			air_obj.frontDisFog(0);
		}
		air_obj.windMode(dealWindMode(pData[6]));
		air_obj.windLevelMax(8);

		air_obj.windLevel(pData[7]);

		if ((pData[8] & 0xFF) == 0xFE) {
			air_obj.setLeftTemp("LOW");
		} else if ((pData[8] & 0xFF) == 0xFF) {
			air_obj.setLeftTemp("HI");
		} else {
			air_obj.setLeftTemp("" + (pData[8] & 0xFF) * 0.5f + "℃");
			if (pData[8] == 0) {
				air_obj.setLeftTemp("_._");
			}
		}

		if ((pData[9] & 0xFF) == 0xFE) {
			air_obj.setRightTemp("LOW");
		} else if ((pData[9] & 0xFF) == 0xFF) {
			air_obj.setRightTemp("HI");
		} else {
			air_obj.setRightTemp("" + (pData[9] & 0xFF) * 0.5f + "℃");
			if (pData[9] == 0) {
				air_obj.setRightTemp("_._");
			}
		}

//		int outdoorTemp = (int) (Util.get1byteToShort(pData[13]) * 0.5 - 40);
//		int outdoorData = Util.get1byteToShort(pData[13]);
//		if (outdoorData != old_outdoor_data) {
//			mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
//					+ mServiceContext.getString(R.string.Centigrade);
//			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
//			NotifyUI(mCanbusData, pData[1]);
//			old_outdoor_data = outdoorData;
//			return;
//		}
		if ((air_obj.getPowerFlag() == 1||air_obj.getWind_level()>0)
				&& CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}


	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
			int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
			String mTitle, String mAlbum, String mArtist, String mDisplayname,
			int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub

		if(power_flag==1){
			sendStringCmd("03A1800600");
		}else {
			sendStringCmd("03A1000600");
		}
		current_mode=0x06;
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		if(RadioInfoData.RadioInfo_band>=0&&RadioInfoData.RadioInfo_band<=2){
			if(power_flag==1){
				sendStringCmd("03A1800A00");
			}else {
				sendStringCmd("03A1000A00");
			}
			current_mode=0x0A;
		}else {
			if(power_flag==1){
				sendStringCmd("03A1800B00");
			}else {
				sendStringCmd("03A1000B00");
			}
			current_mode=0x0B;
		}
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
	public void NotifyUI(CanBaseData canbusdata, int otherSingnal) {

		CanActivity mActivity = (CanActivity) CanApp.GetInstance()
				.getActivity();
		if (mActivity != null
				&& CanApp.mCurActivityStat != CanApp.stat_onDestroy) {
			mActivity.onProcessCanData(canbusdata, otherSingnal);
		}
	}

	private int dealWindMode(int data) {
		switch (data) {
		case 0x03:
			return MyContants.WM_DOWN;
		case 0x5:
			return MyContants.WM_PARALLEL_DOWN;
		case 0x06:
			return MyContants.WM_PARALLEL;
		case 0x0B:
			return MyContants.WM_UP;
		case 0x0C:
			return MyContants.WM_UP_DOWN;
		case 0x0D:
			return MyContants.WM_UP_PARALLEL;
		case 0x0E:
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

	// 1: 紅2 黃3 。藍2。
	// 2: 紅2 黃3 。藍1。
	// 3 :紅2 黃3 。
	// 4: 紅2 黃2 。
	// 5: 紅2 黃1 。
	// 6: 紅2
	// 7: 紅1
	// 8: 無
	private int getRadarLevelFormDis(int data) {

		int radarData = 0;
		radarData = data & 0xff;

		int level = 0;
		if (radarData > 0 && radarData <= 30) {
			level = 7;
		} else if (radarData > 30 && radarData <= 60) {
			level = 6;
		} else if (radarData > 60 && radarData <= 90) {
			level = 5;
		} else if (radarData > 90 && radarData <= 120) {
			level = 4;
		} else if (radarData > 120 && radarData <= 140) {
			level = 3;
		} else if (radarData > 140 && radarData <= 160) {
			level = 2;
		} else if (radarData >= 160 && radarData <= 180) {
			level = 1;
		} else {
			level = 8;
		}
		return level;
	}

	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	int mCurSource;

	public void ModeChangCallBack(int arg0, String arg1) {

		mCurSource = arg0;
		switch (arg0) {
		case AppMode.TUNER:
			// RadioInfo();
			return;
		case AppMode.MUSIC:
		case AppMode.VIDEO:
			// pData[2] = 0x0d;
			break;
		case AppMode.DVD:
			// pData[2] = 0x07;
			break;
		case AppMode.TV:
			// pData[2] = 0x08;
			break;
		case AppMode.NAVI:
			// pData[2] = 0x09;
			break;
		case AppMode.IPOD:
			// pData[2] = 0x0b;
			break;
		case AppMode.AUX:
			if(power_flag==1){
				sendStringCmd("03A1800300");
			}else {
				sendStringCmd("03A1000300");
			}
			current_mode=0x03;
			break;
		case AppMode.FRONT_AUX:

			break;
		case AppMode.BTA2DP:
			if(power_flag==1){
				sendStringCmd("03A1800C00");
			}else {
				sendStringCmd("03A1000C00");
			}
			current_mode=0x0C;
			break;
		case AppMode.BTHFP:

			break;
		case CanDataBaseDecorder.POWER_OFF:
			break;
		default:
			break;
		}

	}



	public void callBackOnClick(View v) {
	}
	//默认电源为开 然后由 acc 判断 开关。
	private int power_flag=1;
	//默认收音源
	private int current_mode=0x0a;
	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		byte cmdArr[]=new byte[5];
		cmdArr[0]=0x03;
		cmdArr[1]=(byte)0xA1;
		cmdArr[3]=(byte)current_mode;

		if (AccOn == 0) {
			old_door_data = 0;
			cmdArr[2]=0x00;
		}else if(AccOn==1){
			cmdArr[2]=(byte)0x80;
		}
		power_flag=AccOn;
		sendCmdToCan(cmdArr,cmdArr.length);
	}

	public boolean callBackOnTouch(View v, MotionEvent event) {
		int key = v.getId();
		switch (key) {
		case R.id.air_set_left_t_add:
			Log.i(TAG, "left temp add");
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x0D, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x0D, 0x00);
			}
			break;
		case R.id.air_set_left_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x0E, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x0E, 0x00);
			}
			break;
		case R.id.air_set_fan_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x0B, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x0B, 0x00);
			}
			break;
		case R.id.air_set_fan_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x0C, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x0C, 0x00);
			}
			break;
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x01, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x01, 0x00);
			}
			break;
		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x04, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x04, 0x00);
			}
			break;
		case R.id.air_set_cycle_btn:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x07, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x07, 0x00);
			}
			break;
		case R.id.air_set_right_t_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x0F, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x0F, 0x00);
			}
			break;
		case R.id.air_set_right_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x10, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x10, 0x00);
			} 
			break;
		case R.id.air_set_wind_mode:
			Log.i(TAG, "wind mode " + air_obj.getWindMode());
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x15, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x15, 0x00);
			}
			break;
			case R.id.air_set_mode_add:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x11, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x11, 0x00);
				}
				break;
			case R.id.air_set_mode_sub:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x12, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x12, 0x00);
				}
				break;
		case R.id.air_set_dual:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x03, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x03, 0x00);
			}
			break;
		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x02, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x02, 0x00);
			}
			break;
		case R.id.air_set_fornt_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x05, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x05, 0x00);
			}
			break;
		case R.id.air_set_back_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x06, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x06, 0x00);
			}
			break;
		case R.id.air_set_wind_up:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x08, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x08, 0x00);
			}
			break;
		case R.id.air_set_wind_palle:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x09, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x09, 0x00);
			}
			break;
		case R.id.air_set_wind_down:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x0A, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x0A, 0x00);
			}
			break;
		case R.id.air_set_wind_pall_down:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x1B, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x1B, 0x00);
			}
			break;
		case R.id.air_set_wind_up_down:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x1C, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x1C, 0x00);
			}
			break;
		case R.id.air_set_left_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x13, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x13, 0x00);
			}
			break;
		case R.id.air_set_right_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x14, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x14, 0x00);
			}
			break;
		case R.id.air_set_left_chair_wind:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x17, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x17, 0x00);
			}
			break;
		case R.id.air_set_right_chair_wind:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				SendAirCMD(0x18, 0x01);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				SendAirCMD(0x18, 0x00);
			}
			break;
		}
		return super.callBackOnTouch(v, event);
	}

	void SendAirCMD(int cmd, int param) {
		byte[] data = new byte[4];
		data[0] = (byte) 0x02; // 长度
		data[1] = 0x3D; // 类型
		data[2] = (byte) cmd; // 命令
		data[3] = (byte) param; // 参数
		sendCmdToCan(data, data.length);
	}
	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
	}
	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;

	class  CadillacRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.crtl_360_front: //vol+
					sendStringCmd("022A4101");
					sendStringCmd("022A0000");
				break;
				case R.id.crtl_360_rear: //vol -
					sendStringCmd("022A4001");
					sendStringCmd("022A0000");
				break;
				case R.id.crtl_360_left:  //上一曲
					sendStringCmd("022A0201");
					sendStringCmd("022A0000");
				break;
				case R.id.crtl_360_right: //下一曲
					sendStringCmd("022A0301");
					sendStringCmd("022A0000");
				break;
				case R.id.crtl_360_left_right: //home
					sendStringCmd("022A2B01");
					sendStringCmd("022A0000");
				break;
				case R.id.crtl_360_vision_set: //power
					sendStringCmd("022A0101");
					sendStringCmd("022A0000");
				break;
				case R.id.ctrl_360_serven: //return
					sendStringCmd("022A0601");
					sendStringCmd("022A0000");
					break;
				case R.id.camera_close:
					handleRightVideo(false);
					mRadarVedioView.SetRadarDisplay(0, true);
					showRadarPage(0);
					is_touch_flag=false;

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
	private boolean is_touch_flag;
	public void OnItemClickCanMenuFragment(CanActivity canActivity,int imageID) {
		if (imageID == R.drawable.can_air) {
			((CanActivity) canActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
		}else if(imageID == R.drawable.can_kmrodb_n){
			mRadarVedioView.SetRadarDisplay(2, true);
			handleRightVideo(true);
			showRadarPage(1);
			is_touch_flag=true;
		}
	}
}
