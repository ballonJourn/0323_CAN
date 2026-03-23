package com.hcn.autocan.SimpleSoft.RenaultDacia;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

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
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.raise.baic.BAIC_Decoder_R;
import com.hcn.autocan.raise.gm.Decoder_Raise_GM;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.util.Utility;

public class Renault_DaciaDataDecorder extends CanDataBaseDecorder {
	private String TAG = "Renault";
	CanbusData_Dacia mCanbusData = null;
	private RadarOnClick mRadarOnClick = null;
	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;

	int[][] Menu_air = {{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air, R.string.main_carAir},};

	int[][] Menu_Duster = {{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air, R.string.main_carAir},
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_eq, R.string.main_caneq },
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

	int[] AIR_INVISIBLE_ID = {R.id.air_set_air_off_on,
			R.id.air_set_ion, R.id.air_set_max_front, R.id.air_set_steer,
			R.id.air_set_left_heat, R.id.air_set_right_heat,
			R.id.air_set_ac_max, R.id.air_set_wind_auto,
			R.id.air_set_wind_up_down,R.id.air_set_wind_pall_down,

			R.id.air_set_auto,R.id.air_set_dual,R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,R.id.air_set_nomal,
			R.id.air_set_fast,R.id.air_set_soft,
	};

	int[] AIR_VISIBLE_ID = {
			R.id.air_set_back_heat,R.id.air_set_fornt_heat,
			R.id.air_set_wind_mode,R.id.air_set_wind_mode,
	};

	int[] AIR_INVISIBLE_ID_DUSTER= {
			R.id.air_set_ion, R.id.air_set_max_front, R.id.air_set_steer,
			R.id.air_set_left_heat, R.id.air_set_right_heat,
			R.id.air_set_ac_max,R.id.air_set_wind_auto,
			R.id.air_set_wind_up_down,R.id.air_set_wind_pall_down,
			R.id.air_set_left_heat,R.id.air_set_right_heat,R.id.air_set_wind_mode,
	};

	int[] AIR_VISIBLE_ID_DUSTER = {R.id.air_set_wind_up,
			R.id.air_set_back_heat,R.id.air_set_dual,
			R.id.air_set_wind_mode,R.id.air_set_wind_palle,
			R.id.air_set_wind_down,R.id.air_set_fornt_heat,
			R.id.air_set_auto,R.id.air_set_air_off_on,
	};

	public Renault_DaciaDataDecorder(Context mContext) {
		// // TODO Auto-generated constructor stub
		super(mContext);
		// //layout
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
				this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		mCanbusData = new CanbusData_Dacia();

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_DUSTER||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Clio_M||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Clio_H ){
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
					}
				}
			});
		}

		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
		initSetting();
		initAir();
		initEQ();
	}

	//EQ info
	private UIEQDataInfo mEqDataInfo = null;
	@Override
	public Object getPageDataInfo() {
		return mEqDataInfo;
	}

	private void initEQ(){
		if (mEqDataInfo == null) {
			mEqDataInfo = new UIEQDataInfo();

			mEqDataInfo.m_bMaxTre = 14;
			mEqDataInfo.m_bMaxBass = 14;
			mEqDataInfo.m_bMaxMid = 14;
			mEqDataInfo.m_bMaxBalance = 14;

			mEqDataInfo.m_bMinBalance = -7;
			mEqDataInfo.m_bMinTre = -7;
			mEqDataInfo.m_bMinBass = -7;
			mEqDataInfo.m_bMinMid = -7;

			mEqDataInfo.m_bMaxCurrVol = 32;

			mEqDataInfo.m_bHaveOnOffTemp = false;
			mEqDataInfo.m_bHaveSurroundSound = false;
			mEqDataInfo.m_bHaveReset=false;
			mEqDataInfo.m_bHaveBoom=false;//是否有重低音
			mEqDataInfo.m_bHaveMid = false;//没有中音

			mEqDataInfo.m_bHaveALC = false;
			mEqDataInfo.m_bHaveMute = false;
			mEqDataInfo.m_bHaveSpeedOfLinkage = true;
			mEqDataInfo.title_SpeedOfLinkgae = R.string.mode;
			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		}
	}

	class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[4];
			data[0] = (byte) 0x84;
			data[1] = (byte) 0x02;
			switch (v.getId()) {
				case R.id.btn_vol_add:
					data[2] = 0x02;
					data[3] = 0x01;
					break;
				case R.id.btn_vol_sub:
					data[2] = 0x02;
					data[3] = 0x02;
					break;
				case R.id.btn_balance_left:
					data[2] = 0x04;
					data[3] = 0x02;
					break;
				case R.id.btn_balance_right:
					data[2] = 0x04;
					data[3] = 0x01;
					break;
				case R.id.btn_balance_down:
					data[2] = 0x03;
					data[3] = 0x01;
					break;
				case R.id.btn_balance_up:
					data[2] = 0x03;
					data[3] = 0x02;
					break;
				case R.id.btn_bass_add:
					data[2] = 0x05;
					data[3] = 0x01;
					break;
				case R.id.btn_bass_sub:
					data[2] = 0x05;
					data[3] = 0x02;
					break;
				case R.id.btn_treb_add:
					data[2] = 0x06;
					data[3] = 0x01;
					break;
				case R.id.btn_treb_sub:
					data[2] = 0x06;
					data[3] = 0x02;
					break;
				case R.id.btn_speed_add:
					data[2] = (byte) 0x0B;
					if(mEqDataInfo.m_bSpeedOfLinkage==0x00) {
						data[3] = 0x01;
						mEqDataInfo.m_bSpeedOfLinkage=1;//自己刷新UI
					}else if(mEqDataInfo.m_bSpeedOfLinkage==1) {
						data[3] = 0x02;
						mEqDataInfo.m_bSpeedOfLinkage=2;//自己刷新UI
					}else if(mEqDataInfo.m_bSpeedOfLinkage==2) {
						data[3] = 0x03;
						mEqDataInfo.m_bSpeedOfLinkage=3;//自己刷新UI
					}else {
						data[3] = 0x00;
						mEqDataInfo.m_bSpeedOfLinkage=0;//自己刷新UI
					}
					break;
				case R.id.btn_speed_sub:
					data[2] = (byte) 0x0B;
					if(mEqDataInfo.m_bSpeedOfLinkage==0) {
						data[3] = 0x03;
						mEqDataInfo.m_bSpeedOfLinkage=3;//自己刷新UI
					}else if(mEqDataInfo.m_bSpeedOfLinkage==3) {
						data[3] = 0x02;
						mEqDataInfo.m_bSpeedOfLinkage=2;//自己刷新UI
					}else if(mEqDataInfo.m_bSpeedOfLinkage==2) {
						data[3] = 0x01;
						mEqDataInfo.m_bSpeedOfLinkage=1;//自己刷新UI
					}else {
						data[3] = 0x00;
						mEqDataInfo.m_bSpeedOfLinkage=0;//自己刷新UI
					}
					break;
				default:
					return;
			}
			sendCmdToCan(data, data.length);

			int speedOfLinkage = mEqDataInfo.m_bSpeedOfLinkage;
			if(speedOfLinkage == 0x00){
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.custom;
			}else if(speedOfLinkage == 0x01){
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_bk_audio_driver;
			}else if(speedOfLinkage == 2){
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.ALL;
			}else if(speedOfLinkage == 3){
				mEqDataInfo.m_bSpeedOfLinkageRid = R.string.front_row;
			}
			mCanbusData.setRefreshType(CanBaseData.CanEQType);
			NotifyUI(mCanbusData, 1);
		}
	}

	private void readEQInfo(byte[] pData,int size){
		mEqDataInfo.m_bCurrVol = pData[3];
		mEqDataInfo.m_bFad = (byte)(pData[4] - 9);
		mEqDataInfo.m_bBal = (byte)(pData[5] - 9);
		mEqDataInfo.m_bBass = (byte)(pData[6] - 9);
		mEqDataInfo.m_bTre = (byte)(pData[7] - 9);

		int speedOfLinkage = (byte) Util.getData(pData[8], 4,5);
		if(speedOfLinkage == 0x00){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.custom;
		}else if(speedOfLinkage == 0x01){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_bk_audio_driver;
		}else if(speedOfLinkage == 0x02){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.ALL;
		}else if(speedOfLinkage == 0x03){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.front_row;
		}

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, 0);
	}

	private void initAir(){
		if (air_obj == null){
			air_obj = new AIR();
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		}
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Koleos){
			if (item_Air_type.getItemIndex() == 1){
				air_obj.setInvisibleID(AIR_INVISIBLE_ID);
				air_obj.setVisibleID(AIR_VISIBLE_ID);
			}else {
				air_obj.setInvisibleID(AIR_INVISIBLE_ID_AUTO);
				air_obj.setVisibleID(AIR_VISIBLE_ID_AUTO);
			}
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_DUSTER ||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Clio_M||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Clio_H){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_DUSTER);
			air_obj.setVisibleID(AIR_VISIBLE_ID_DUSTER);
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
			case 0x17:
				readEQInfo(pData,size);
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
				}else if((pData[3] & 0xff) == 0x4E){
					goToOffset(pData[3]&0xff , OpandoraKeyIndex.KEY_SMART_CCW);
					return true;
				}else if((pData[3] & 0xff) == 0x4F){
					goToOffset(pData[3]&0xff , OpandoraKeyIndex.KEY_SMART_CW);
					return true;
				}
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
			case 0x25:
				ReadSettingInfo(pData, size);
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
				ReadSettingInfo(pData, size);
				break;
			case 0x38:
				readCarInfo(pData, size);
				break;
			case (byte) 0x94:
				Read360Info(pData, size);
				break;
			case (byte) 0x95:
				readCarInfo(pData, size);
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

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Koleos) {
			return Menu_air;
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_DUSTER ||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Clio_M||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Clio_H){
			return Menu_Duster;
		}
		return null;
	}

	@Override
	public void handleSWCPress(int keycode) {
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
		case 0x06:// mute
			mCurrentSWCKeyCode = K_MUTE;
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
		case 0x08:// Speech
		case 0x0B:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x13:
			mCurrentSWCKeyCode = K_NEXT;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x14:
			mCurrentSWCKeyCode = K_PREV;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x15:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
			break;
		case 0x16:
		case 0x40:
			mCurrentSWCKeyCode = K_PLAY_PAUSE;
            mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x41:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x42:
		case 0x43:
		case 0x44:
		case 0x46:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
			break;
		case 0x45:
		case 0x49:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
			break;
		case 0x47:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x48:
			Util.addBrightness();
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
        switch (mCurrentSWCKeyCode) {
            case K_PLAY_PAUSE:
                PerformSWCKey(OpandoraKeyIndex.KEY_MODE);
                break;
            case K_SOURCE:
                PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
                break;
        }
    }

	@Override
    public void handleSWCRelease(int keycode) {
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
			air_obj.windMode(dealWindMode(Util.getData(pData[3], 7, 7)
					,Util.getData(pData[3], 6, 6),Util.getData(pData[3], 5, 5)));
			air_obj.rearDisFog(Util.getData(pData[6], 6));
			air_obj.setEcon(Util.getData(pData[6], 4));
			int mDisplayReq = Util.getData(pData[3], 4);
			//air_obj.airDisplay(Util.getData(pData[3], 4));
			air_obj.windLevel(Util.getData(pData[3], 0, 3));

			if (CanApp.getCanBusType()==AutoCanBusType.eCBT_XP_Koleos){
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

				if (Util.getData(pData[6],0) != item_Air_type.getItemIndex()){
					item_Air_type.setItemIndex(Util.getData(pData[6],0));
					mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
					NotifyUI(mCanbusData, pData[1]);
					initAir();
				}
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
			eps = (int) ((tmpdata * 54.0) / 0x1700);
		} else {
			direction = 1;
			eps = (int) ((-tmpdata * 54.0) / 0x1700);
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	private void ReadTempInfo(byte[] pData, int size) {

			if (CanApp.getCanBusType()==AutoCanBusType.eCBT_XP_Koleos){
				if ((pData[2] &0xFF) == 0){
					mCanbusData.outdoortemp = "--";

				}else {
					float temp = (float) (Util.getData(pData[2], 0, 7) * 0.5);
					temp =temp - 39.5F;
					mCanbusData.outdoortemp = String.valueOf(temp)
							+ mServiceContext.getString(R.string.Centigrade);
				}
			}else{
				float temp = (float) (Util.getData(pData[2], 0, 6) * 0.5);
				if (pData[3] == 0) {
					if (Util.getData(pData[2], 7) == 0) {
						mCanbusData.outdoortemp = String.valueOf(temp)
								+ mServiceContext.getString(R.string.Centigrade);
					} else {
						mCanbusData.outdoortemp = String.valueOf(-temp)
								+ mServiceContext.getString(R.string.Centigrade);
					}
				} else {
					if (Util.getData(pData[2], 7) == 0) {
						mCanbusData.outdoortemp = String.valueOf(temp)
								+ mServiceContext.getString(R.string.Fahrenheit);
					} else {
						mCanbusData.outdoortemp = String.valueOf(-temp)
								+ mServiceContext.getString(R.string.Fahrenheit);
					}
				}
			}

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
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

	private void ReadRearRadarInfo(byte[] pData, int size) {
		mRadarVedioView.mRearLeft = GetRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight = GetRadarLevel(pData[4]);
		mRadarVedioView.mRearRight = GetRadarLevel(pData[5]);

		if (mRadarVedioView.getShow()) {// //更新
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
		if (AutoCanBusType.eCBT_DACIA == CanApp.getCanBusType()) {
			// if (Util.getData(pData[2], 0)==0) {//RESI 达西亚无车门信息
			return;
			// }
		}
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

			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Koleos){
				mCanbusData.setRefreshType(CanBaseData.CanAirBtn);
				NotifyUI(mCanbusData, 0);
			}
		}else if(imageID == R.drawable.can_info){
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
			sendStringCmd("90023800");
		}else if( imageID == R.drawable.can_eq){
			canActivity.switchFragment(UIEQFragment.class.getName());
		}
	}

	ISettingItem item_Air_type = null;
	ISettingItem item_parking_system_status = null;
	ISettingItem item_Language = null;
	ISettingItem item_mileage_reset = null;

	ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
	IMenuItem menuSetting = new MenuItem();
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	SharedPreferencesUtil mSharedPreferencesUtil = null;

	private void initSetting() {
		settingList.clear();
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Koleos){
			if (item_Air_type == null){
				item_Air_type = new SettingItem();
			}
			item_Air_type.setItemTitle(getStr(R.string.raise_besturn_air_type));
			String[][] str_air = {
					{getStr(R.string.raise_besturn_air_auto),
							getStr(R.string.raise_besturn_air_manual)},
					{"830100", "830101"}};
			item_Air_type.setItemDialogStr(str_air);
			int type = (Integer) mSharedPreferencesUtil.get("xp_koleos_type_air", 0);
			if (type == 0) {
				item_Air_type.setItemIndex(0);
				sendStringCmd("830100");
			} else if (type == 1) {
				item_Air_type.setItemIndex(1);
				sendStringCmd("830101");
			}
			settingList = addToSettingItem(settingList, item_Air_type);
		}else {
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Clio_M){
				if (item_parking_system_status == null){
					item_parking_system_status = new SettingItem();
				}
				item_parking_system_status.setItemTitle(getStr(R.string.raise_parking_support));
				String[][] str = {
						{getStr(R.string.kia_close),
								getStr(R.string.kia_open)},
						{"C6030100", "C6030101"}};
				item_parking_system_status.setItemDialogStr(str);
				settingList = addToSettingItem(settingList, item_parking_system_status);
			}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_Clio_H){
				if (item_mileage_reset == null){
					item_mileage_reset = new SettingItem();
				}
				item_mileage_reset.setItemTitle(getStr(R.string.mileage_reset));
				String[][] reset = {{""},{"C6030201" }};
				item_mileage_reset.setItemDialogStr(reset);
				item_mileage_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
				settingList = addToSettingItem(settingList, item_mileage_reset);
			}

			if (item_Language == null){
				item_Language = new SettingItem();
			}
			item_Language.setItemTitle(getStr(R.string.CarLanguage));
			String[][] language = {
					{getStr(R.string.English),getStr(R.string.French),getStr(R.string.Spanish),getStr(R.string.Russian)
							,getStr(R.string.Turkish),getStr(R.string.Portuguese),getStr(R.string.Italian),getStr(R.string.German)},
					{"C6030300", "C6030301","C6030302", "C6030303","C6030304", "C6030305","C6030306", "C6030307"}};
			item_Language.setItemDialogStr(language);
			settingList = addToSettingItem(settingList, item_Language);
		}

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);

		allMenu = addToMenu(allMenu, menuSetting);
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
		if (pData[0] == 0x25){
			if (item_parking_system_status!= null){
				item_parking_system_status.setItemIndex(Util.getData(pData[2],1));
				if (Util.getData(pData[2],1) == 1){
					mRadarVedioView.SetRadarDisplay(0, true);
				}else{
					mRadarVedioView.SetRadarDisplay(2, true);
				}
			}

		}else if (pData[0] == 0x33){
			if (item_Language!= null){
				item_Language.setItemIndex(pData[2]&0xFF);
			}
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
	ICarInfoItem infoMileage = new CarInfoItem();
	ICarInfoItem infoDrivingOil = new CarInfoItem();
	ICarInfoItem infoAverageSpeed =  new CarInfoItem();
	ICarInfoItem item_ERA_GLONASS = new CarInfoItem();

	private void readCarInfo(byte[] pData, int size){
		if(myCarInfoList==null){
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}
		if (pData[0] == 0x38){
			String unitMile = "";
			if (Util.getData(pData[2],3) == 1){
				unitMile = "MILE";
			}else {
				unitMile = "KM";
			}

			String unitOil ="";
			String unitOil1= "";
			if (Util.getData(pData[2],0,1) == 1){
				unitOil = "KM/L";
				unitOil1 = "L";
			}else if (Util.getData(pData[2],0,1) == 2){
				unitOil = "MPG（US）";
                unitOil1 = "Gal";
			}else if (Util.getData(pData[2],0,1) == 3){
				unitOil = "MGP（UK）";
				unitOil1 = "Gal";
			}else {
				unitOil = "L/100KM";
                unitOil1 = "L";
			}

			float value =0;
			infoAverageoil.setTitle(getStr(R.string.averageoil));
			if ((pData[3]&0xFF)*256 +(pData[4]&0xFF) == 0xFFFF){
				infoAverageoil.setValue("--");
			}else {
				value = ((pData[3]&0xFF)*256 +(pData[4]&0xFF))*0.1f;
				infoAverageoil.setValue(String.format("%.1f",value)+unitOil);
			}
			if(!myCarInfoList.contains(infoAverageoil)){
				myCarInfoList.add(infoAverageoil);
			}

			infoMileage.setTitle(getStr(R.string.Distance));
			if ((pData[5]&0xFF)*65536 +(pData[6]&0xFF)*256+(pData[7]&0xFF) == 0xFFFFFF){
				infoMileage.setValue("--");
			}else {
				value = ((pData[5]&0xFF)*65536 +(pData[6]&0xFF)*256+(pData[7]&0xFF))*0.1f;
				infoMileage.setValue(String.format("%.1f",value)+unitMile);
			}
			if(!myCarInfoList.contains(infoMileage)){
				myCarInfoList.add(infoMileage);
			}

			infoDrivingOil.setTitle(getStr(R.string.driving_oil));
			if ((pData[8]&0xFF)*256 +(pData[9]&0xFF) == 0xFFFF){
				infoDrivingOil.setValue("--");
			}else {
				value = ((pData[8]&0xFF)*256 +(pData[9]&0xFF))*0.1f;
				infoDrivingOil.setValue(String.format("%.1f",value)+unitOil1);
			}
			if(!myCarInfoList.contains(infoDrivingOil)){
				myCarInfoList.add(infoDrivingOil);
			}

			infoAverageSpeed.setTitle(getStr(R.string.raise_average_speed));
			if ((pData[10]&0xFF)*256 +(pData[11]&0xFF) == 0xFFFF){
				infoAverageSpeed.setValue("--");
			}else {
				value =((pData[10]&0xFF)*256 +(pData[11]&0xFF))*0.1f;
				infoAverageSpeed.setValue(String.format("%.1f",value)+"KM/H");
			}
			if(!myCarInfoList.contains(infoAverageSpeed)){
				myCarInfoList.add(infoAverageSpeed);
			}
		}else if (pData[0] == (byte)0x95){
			item_ERA_GLONASS.setTitle("ERA_GLONASS state：");
			item_ERA_GLONASS.setValue((pData[2] & 0xFF) == 1 ?
					"ON" :
					"OFF");
			if (!myCarInfoList.contains(item_ERA_GLONASS)) {
				myCarInfoList.add(item_ERA_GLONASS);
			}
			if ((pData[2] & 0xFF) == 1){
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			}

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

	class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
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
}
