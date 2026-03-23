package com.hcn.autocan.raise.Nissan;

import static android.carsource.McuConstant.K_AUX_IN;
import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_BAND;
import static com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder.SHORT_PRESS_RPT;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Message;
import android.provider.Settings;
import android.sourceservice.ExtAudioMuxer;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.FrontRadarWindow;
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
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.GregorianCalendar;

/**
 * 睿志诚 日产协议
 *
 * @author lhr
 * 2018-09-30
 * 文档：睿志诚_日产全系_串口通信协议V3.1
 * 客户定制小屏显示时间
 */
public class Decoder_Raise_NISSAN_Customization extends CanDataBaseDecorder {
	private static String TAG = MyContants.TAG + "riase nissan-->";
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private IAir air_obj;
	private IAir air_obj_rear;
	private FrontRadarWindow mFrontRadarView = null;
	ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
	private RadarOnClick mRadarOnClick = null;
	private boolean isOpen360 = false;

	SharedPreferencesUtil mSharedPreferencesUtil = null;

	private CanbusData_Nissan mCanbusData;
	int[] AIR_INVISIBLE_ID = {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
	};
	int[] VISIBLE_ID = {
			R.id.air_set_wind_mode,
	};

	int[] AIR_INVISIBLE_ID_PATHFINDER = {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up_down,
	};

	int[] VISIBLE_ID_PATHFINDER = {
			R.id.air_set_wind_mode,
			R.id.air_set_auto_upper_vent,
			R.id.air_set_rear_switch,
	};

	int[] AIR_INVISIBLE_ID_ALTIMA = {
			R.id.air_set_ion,
			R.id.air_set_auto,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
	};

	int[] VISIBLE_ID_ALTIMA = {
			R.id.air_set_wind_mode,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_ac_max,
	};

	int[][] Menu = {
			{R.drawable.can_setting, R.string.main_canset},
			//	{ R.drawable.can_eq, R.string. main_caneq},
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_info, R.string.main_mileage_info},
	};


	protected int[][] menu_set_air = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air, R.string.main_carAir},
			{ R.drawable.can_info, R.string.main_mileage_info},
	};

	int [] AIR_INVISIBLE_ID_PORT= {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_wind_up,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_info,
			R.id.air_set_filter
	};
	int [] VISIBLE_ID_PORT= {
			R.id.air_set_back_heat,
			R.id.air_set_wind_mode,
			R.id.air_set_max_front,
	};

	int [] AIR_INVISIBLE_ID_JUKE = {
			R.id.air_set_dual,
			R.id.air_set_fornt_heat,
			R.id.air_set_wind_up,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_info,
			R.id.air_set_filter,
			R.id.air_set_ac_max,
	};
	int [] VISIBLE_ID_JUKE = {
			R.id.air_set_back_heat,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_down,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_up,
	};


	@Override
	public int[][] getMainMenuItemData() {
		return Menu;
	}

	private UIEQDataInfo mEqDataInfo = null;

	private int lastMode = 0;   //默认FM

	public Decoder_Raise_NISSAN_Customization(Context mContext) {
		super(mContext);

		air_obj = new AIR();
		air_obj_rear = new AIR();

		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);


		air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		air_obj.setVisibleID(VISIBLE_ID);


		initTpmsView(mContext);

		//中东版奇骏协议，21款奇骏
		// 横竖屏空调控制都是0xE1
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Nissan();
		}
		initSetting();

		if (mEqDataInfo == null) {
			mEqDataInfo = new UIEQDataInfo();
			mEqDataInfo.m_bMaxCurrVol = 40;
			mEqDataInfo.m_bMaxBalance = 11;
			mEqDataInfo.m_bMaxTre = 10;
			mEqDataInfo.m_bMaxBass = 10;
			mEqDataInfo.m_bMaxMid = 10;

			mEqDataInfo.m_bMaxBoom = 10;
			mEqDataInfo.m_bHaveMute = false;
			mEqDataInfo.m_bHaveReset=false;
			mEqDataInfo.m_bHaveBoom=false;
			mEqDataInfo.m_bHaveSpeedOfLinkage = true;
			mEqDataInfo.m_bHaveSurroundSound = true;
			mEqDataInfo.m_bHaveOnOffTemp= true;

			mEqDataInfo.title_sourround=getStr(R.string.bnr_nissan_hr);
			mEqDataInfo.title_mid=getStr(R.string.bnr_nissan_hr_volume);
			mEqDataInfo.title_onOffTemp=getStr(R.string.bnr_nissan_sound_driver);

			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		}

		mRadarOnClick = new ChangAnRadarOnClick();

		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent  event) {
				switch(event.getAction())
				{
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						layout_360_ctrl.setVisibility(View.GONE);
						layout_360_ctrl=null;
						ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.VISIBLE );
						//camera_close=null;
						ImageButton camera_change=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
						if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_XTRAIL_360
								||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_16_EURP_H_P) {
							camera_change.setVisibility(View.VISIBLE );
						}
						camera_change=null;
					/*
			    	imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
			    	imgv.setVisibility(View.GONE); 
			    	*/  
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

	@Override
	public void RequestData() {
		sendStringCmd("810101"); //connect cmd
		sendStringCmd("90023000");
		int rearRadarValue = (Integer) mSharedPreferencesUtil.get("raise_nissan_rear_radar", 0);
		if(rearRadarValue == 0){
			sendStringCmd("90022200");
		}else if(rearRadarValue == 1){
			sendStringCmd("90022201");
		}else if(rearRadarValue == 2){
			sendStringCmd("90022202");
		}else if(rearRadarValue == 3){
			sendStringCmd("90022203");
		}

		int frontRadarValue = (Integer) mSharedPreferencesUtil.get("raise_nissan_front_radar", 0);
		if(frontRadarValue == 0){
			sendStringCmd("90022300");
		}else if(frontRadarValue == 1){
			sendStringCmd("90022301");
		}else if(frontRadarValue == 2){
			sendStringCmd("90022302");
		}else if(frontRadarValue == 3){
			sendStringCmd("90022303");
		}

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_21_Qashqai){
			int airType = (Integer) mSharedPreferencesUtil.get("raise_air_type", 0);
			//空调类型指令
			if(airType == 0){
				sendStringCmd("E2020000");
			} else if(airType == 1){
				sendStringCmd("E2020001");
			} else if (airType == 2) {
				sendStringCmd("E2020002");
			}
		}
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Nissan();
		}
		return mCanbusData;
	}

	private byte [] carinfoArr=null;
	private byte [] pannelArr=null;
	private byte [] airArr=null;
	private byte [] air_rear_arr=null;
	private byte [] rightVArr=null;
	private int flag_rear=0;


	private byte [] eqArr=null;
	private byte [] sosArr=null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub

		switch(pData[0])
		{
			case 0x11:
				readRearAirInfo(pData,size);
				break;
			case 0x20:
				if((pData[2] & 0xff) == 0x2E) {
					goToOffset(1,  OpandoraKeyIndex.KEY_VOL_ADD);
					return false;
				}
				if((pData[2] & 0xff) == 0x2D){
					goToOffset(1,  OpandoraKeyIndex.KEY_VOL_DEC);
					return false;
				}

				if(!Util.checkDiff(pData,carinfoArr,pData[1],2)) {
					return false;
				}
				ReadCarInfo(pData,size);
				carinfoArr=pData;
				break;
			case 0x21:
				if(!Util.checkDiff(pData,airArr,pData[1],2))
				{
					return false;
				}
				//中东奇骏特殊处理，是横屏协议 但是支持竖屏中东版奇骏。
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_16_EURP_H_P
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_21_XTrail
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_21_Qashqai
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_P_12_JUKE
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_12_ALTIMA
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_1617_X_Trail
				){
					ReadAirInfo(pData, size);
					airArr=pData;
					mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
					NotifyUI(mCanbusData, pData[1]);
					return false;
				}

				if(Util.isPort()) {//日产旧版竖屏协议
					ReadAirInfoPort(pData, size);
				} else {//横屏协议
					ReadAirInfo(pData, size);
				}
				airArr=pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case 0x22:
			case 0x23:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_TL08_BOSE
						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_TL08_BOSE_HI){
					return false;
				}
				ReadRadarInfo(pData, size);
				break;
			case 0x27:
			case 0x68:
			case 0x6A:
				ReadCarMsg(pData, size);
			break;
			case 0x24://0x24协议没有
			case 0x28://主协议车门
				ReadDoorInfo(pData, size);
				break;
			case 0x29:
				readAngleInfo(pData,size);
				break;
			case 0x2F://协议没有
				switch(pData[2]) {
					case 0x01:
					case 0x02:
					case 0x03:
					case 0x09:
						Util.goToBand(mServiceContext);
						break;
					case 0x08:
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
						break;
					case 0x05:
					case 0x06:
					case 0x0A:
					case 0x0F:
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
						break;
					case 0x07:
//
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
						break;
					case 0x04:
					case 0x0B:
					case 0x0C:
					case 0x0D:
					case 0x0E:
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
						break;
					case 0x10:
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
						break;
					case 0x11:
						if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
								BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
						{
							mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
						}else
						{
							mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
						}
						break;
					case 0x12:
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
						break;
				}
				PerformSWCKey(mCurrentSWCKeyCode);
				mCurrentSWCKeyCode=0;
				break;
			case (byte) 0x30:
				ReadVersionInfo(pData, size);
				break;
			case 0x40:
				ReadSrcInfo(pData, size);
				break;
			case 0x50:
				ReadPhoneInfo(pData, size);
				break;
			case 0x60:
				readSettingInfo(pData);
				break;
			case 0x32:
				ReadSettingInfo(pData,size);
				break;
			case (byte) 0xD1: // 低配不带右视
				ReadRightVideo(pData,size);
				break;
			case (byte) 0x91:
				ReadSOSInfo(pData,size);
				sosArr=pData;
				break;
			case (byte) 0x93:
				ReadEqInfo(pData,size);
				eqArr=pData;
				break;
			case (byte)0x95:
				readSetting0x95(pData);
				break;
			case 0x70: // 胎壓
				ReadTpmsInfo(pData, size);
				ReadTpmsWarnInfo(pData, size);
				break;
			case 0x71: // 油耗里程
				ReadCarMsgPort(pData, size);
				break;
			case 0x7D://车门和转角用附件协议
				//售后20211222 兼容7D协议。不加车型判断。
				readVehicleInfo(pData);
				break;
			case (byte) 0x92://胎压
				readTPMS(pData);
				break;
		}

		return false;
	}

	private int rearStatus = -1;
	private void readRearAirInfo(byte[] pData,int size){
		air_obj_rear.windMode(dealRearMode(Util.getData(pData[2],6,7)));
		air_obj.rear(Util.getData(pData[2],5));
		air_obj_rear.autoMode(Util.getData(pData[2],4));
		air_obj_rear.windLevelMax(5);
		air_obj_rear.windLevel(Util.getData(pData[2],0,3));

		if( (pData[3] & 0xff) >= 0x01 && (pData[3] & 0xff) <= 0x0F ){
			air_obj_rear.setLeftTemp("LO");
			air_obj_rear.setRightTemp("LO");
		}else if( (pData[3] & 0xff) >= 0x31 && (pData[3] & 0xff) <= 0x3F ){
			air_obj_rear.setLeftTemp("HI");
			air_obj_rear.setRightTemp("HI");
		}else if( (pData[3] & 0xff) >= 0x10 && (pData[3] & 0xff) <= 0x30 ){
			float value = ((pData[3] & 0xff) - 16) * 0.5f + 16;
			air_obj_rear.setLeftTemp(String.format("%.1f",value) + getStr(R.string.Centigrade));
			air_obj_rear.setRightTemp(String.format("%.1f",value) + getStr(R.string.Centigrade));
		}else {
			air_obj_rear.setLeftTemp("--");
			air_obj_rear.setRightTemp("--");
		}

		if(rearStatus != air_obj.getRear()) {
			rearStatus = air_obj.getRear();
			if ((air_obj.getWind_level()>0)
					&&CanApp.air_show ) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else {
			if (CanApp.air_show && air_obj_rear.getWind_level() > 0) {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
				mAirView_rear.Refresh();
			} else {
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
			}
		}

		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, 0);
	}

	private int dealRearMode(int data){
		switch (data){
			case 0x01:
				return MyContants.WM_PARALLEL;
			case 0x02:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x03:
				return MyContants.WM_DOWN;
		}
		return MyContants.WM_NULL;
	}

	//胎压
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

	private void initTpmsView(Context mContext){
		front_left_tpms=new TPMS(mContext);
		front_right_tpms=new TPMS(mContext);
		rear_left_tpms=new TPMS(mContext);
		rear_right_tpms=new TPMS(mContext);
		bk_tpms=new TPMS(mContext);

		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);

		tpmsList.add(front_left_tpms);
		tpmsList.add(front_right_tpms);
		tpmsList.add(rear_left_tpms);
		tpmsList.add(rear_right_tpms);
		tpmsList.add(bk_tpms);
	}

	private void readTPMS(byte[] pData){
		//胎压值
		if(pData[6] == (byte)0xFF) {
			front_left_tpms.setPressureStr("--");
		}else {
			front_left_tpms.setPressureStr( ((pData[6] & 0xFF) * 2) + "Bar" );
		}
		if(pData[7] == (byte)0xFF) {
			front_right_tpms.setPressureStr("--");
		}else {
			front_right_tpms.setPressureStr( ((pData[7] & 0xFF) * 2) + "Bar" );
		}
		if(pData[8] == (byte)0xFF) {
			rear_left_tpms.setPressureStr("--");
		}else {
			rear_left_tpms.setPressureStr(((pData[8] & 0xFF) * 2) + "Bar" );
		}
		if(pData[9] == (byte)0xFF) {
			rear_right_tpms.setPressureStr("--");
		}else {
			rear_right_tpms.setPressureStr( ((pData[9] & 0xFF) * 2) + "Bar" );
		}
		//轮胎内温度
		if(pData[2] == (byte)0xFF ){
			front_left_tpms.setTempStr("--");
		}else {
			front_left_tpms.setTempStr(((pData[2] & 0xFF) - 40) + "℃");
		}
		if(pData[3] == (byte)0xFF ){
			front_right_tpms.setTempStr("--");
		}else {
			front_right_tpms.setTempStr(((pData[3] & 0xFF) - 40) + "℃");
		}
		if(pData[4] == (byte)0xFF ){
			rear_left_tpms.setTempStr("--");
		}else {
			rear_left_tpms.setTempStr(((pData[4] & 0xFF) - 40) + "℃");
		}
		if(pData[5] == (byte)0xFF ){
			rear_right_tpms.setTempStr("--");
		}else {
			rear_right_tpms.setTempStr(((pData[5] & 0xFF) - 40) + "℃");
		}

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}


	/**
	 * @param pData
	 * @param size
	 */
	private void ReadPhoneInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		int keyCode = -1;
		switch (pData[2]) {
			case 0x01:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					keyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else
				{
					keyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				PerformSWCKey(keyCode);
				break;
			case 0x02:
				keyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				PerformSWCKey(keyCode);
				break;
		}
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSrcInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[2]) {
			case 0x01:
			case 0x02:
			case 0x03:
			case 0x09:
				PerformSWCKey(K_BAND);
				break;
			case 0x07:
				//PerformSWCKey(K_UICC_A2DP);
				break;
			case 0x08:
				PerformSWCKey(K_AUX_IN);
				break;
			case 0x04:
			case 0x05:
			case 0x06:
			case 0x0A:
				PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
				break;
		}
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSOSInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		// 非1G机器不支持
		if (!ExtAudioMuxer.ExtAudioAvailable) {
			return;
		}

		int Mode = mCurMode;

		if (pData[2] == 1) {  //request channel to aux

			if (Mode != AppMode.FRONT_AUX) {
				setLastMode(Mode);
			}
			SaveFrontAvinType();
		} else {   //release aux to old mode
			changeMode();
		}
	}

	public void changeMode() {
//		if (mICBMManager != null) {
//				Log.i(TAG, "request ----");
//				int modeNow=mCurMode;
//				Log.i(TAG, " current mode="+modeNow);
//				Log.i(TAG, "request last mode="+getLastMode());
//			  mICBMManager.request(getLastMode());
//
//		}
	}

	public int getLastMode() {
		return lastMode;
	}

	public void setLastMode(int lastMode) {
		this.lastMode = lastMode;
	}

	private void SaveFrontAvinType() {
		//当前模式 不为FRONT_AUX 的时候才请求。如果已经是FRONT_AUX 则不请求 FRONT_AUX。避免多次请求
		int modeNow = mCurMode;
//		if (mICBMManager != null&&modeNow!=AppMode.FRONT_AUX) {  //LBW
//				mICBMManager.request(AppMode.FRONT_AUX);
//		}
	}

	private void ReadEqInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		Log.i(TAG, "eq data comming");
		mEqDataInfo.m_bCurrVol = (byte) (pData[2]);
		mEqDataInfo.m_bFad = (byte) (pData[6] +5);
		mEqDataInfo.m_bBal = (byte) (pData[5] +5);

		mEqDataInfo.m_bTre = (byte) (pData[4]+5 );
		mEqDataInfo.m_bMid = (byte) (pData[9] +5);

		mEqDataInfo.m_bBass = (byte) (pData[3]+5 );

		//	mEqDataInfo.m_bBoom = (byte) (pData[8] );
		mEqDataInfo.m_bSpeedOfLinkage = (byte)  pData[7 ];
		mEqDataInfo.m_bSurroundSound = (byte) pData[8];
		mEqDataInfo.m_bOnOffTemp = (byte) pData[10];
		item_rear_seat_entertainment_sys_eq.setItemIndex(mEqDataInfo.m_bOnOffTemp);
		mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);

//		if(mEqDataInfo.m_bSurroundSound==0)
//		{
//			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_hr);
//		}else
//		{
//			mEqDataInfo.title_sourround=getStr(R.string.hw_haval_lt);
//		}
		Log.i(TAG, "m_bBal "+mEqDataInfo.m_bBal);
		Log.i(TAG, "m_bFad "+mEqDataInfo.m_bFad);
		Log.i(TAG, "bass "+mEqDataInfo.m_bBass);
		Log.i(TAG, "m_bMid "+mEqDataInfo.m_bMid);
		Log.i(TAG, "m_bTre "+mEqDataInfo.m_bTre);
		Log.i(TAG, "m_bCurrVol "+mEqDataInfo.m_bCurrVol);
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[1]);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);

	}
	private int getEQSting(byte index){
		int Rid = R.string.space;
		switch (index) {
			case 0:
				Rid = R.string.close;
				break;
			case 1:
				Rid = R.string.bnr_nissan_level_1;
				break;
			case 2:
				Rid = R.string.bnr_nissan_level_2;
				break;
			case 3:
				Rid = R.string.bnr_nissan_level_3;
				break;
			case 4:
				Rid = R.string.bnr_nissan_level_4;
				break;
			case 5:
				Rid = R.string.bnr_nissan_level_5;
				break;
			default:
				break;
		}
		return Rid;
	}



	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		initSetting() ;
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void goToOffset(int counter,int keyCode) {
		for(int i=0;i<counter;i++)
		{
			PerformSWCKey(keyCode);
		}
	}
	//车门数据有变化才刷新
	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size)
	{
		mDoorView.mFront=Util.getData(pData[2],2,2);
		mDoorView.mRear=Util.getData(pData[2],3,3);
		mDoorView.mRearLeft=Util.getData(pData[2],4,4);
		mDoorView.mRearRight=Util.getData(pData[2],5,5);
		mDoorView.mFrontLeft=Util.getData(pData[2],6,6);
		mDoorView.mFrontRight=Util.getData(pData[2],7,7);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0 ) {
			mDoorView.HideMsg();
		} else {
			if(old_door_data!=Util.getData(pData[2], 2, 7)){
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data=Util.getData(pData[2], 2, 7);
	}

	private void ReadCarInfo(byte[] pData, int size) {

		//方控
		release_type=1;
		if((pData[3] & 0xff) == 1){
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);
		}else if((pData[3] & 0xff) == 0){
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(pData[0]==0x22)
		{
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2],4);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],4);
			mRadarVedioView.mRearMidRight =getRadarLevel(pData[4],4);
			mRadarVedioView.mRearRight =getRadarLevel(pData[5],4);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2],4);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3],4);
			mFrontRadarView.mRearMidRight =getRadarLevel(pData[4],4);
			mFrontRadarView.mRearRight =getRadarLevel(pData[5],4);
		}
		if(pData[0]==0x23) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2],4);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],4);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4],4);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5],4);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[2],4);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3],4);
			mFrontRadarView.mFrontMidRight =getRadarLevel(pData[4],4);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[5],4);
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

	//1:  紅2 黃3 。藍2。
	//2:  紅2 黃3 。藍1。
	//3  :紅2 黃3 。
	//4:  紅2 黃2 。
	//5:  紅2  黃1 。
	//6:  紅2
	//7:  紅1
	//8:  無

	private int getRadarLevel(int data,int level){
		int radarData = 0;
		radarData=data&0xff;
		int level_temp=0;

		if(radarData==0)
		{
			level_temp=8;
		}
		switch(level)
		{
			case 4:
				if(radarData==1)
				{
					level_temp=1;
				}else if(radarData==2)
				{
					level_temp=3;
				}else if(radarData==3)
				{
					level_temp=5;
				}else if(radarData==4)
				{
					level_temp=7;
				}

				break;
			case 5:
				if(radarData==1)
				{
					level_temp=7;
				}else if(radarData==2)
				{
					level_temp=5;
				}else if(radarData==3)
				{
					level_temp=3;
				}else if(radarData==4)
				{
					level_temp=2;
				} else if(radarData==5)
				{
					level_temp=1;
				}
				break;
			case 6:
				if(radarData==1)
				{
					level_temp=7;
				}else if(radarData==2)
				{
					level_temp=5;
				}else if(radarData==3)
				{
					level_temp=4;
				}else if(radarData==4)
				{
					level_temp=3;
				} else if(radarData==5)
				{
					level_temp=2;
				}else if(radarData==6)
				{
					level_temp=1;
				}
				break;
			case 3:
				if(radarData==1)
				{
					level_temp=7;
				}else if(radarData==2)
				{
					level_temp=4;
				}else if(radarData==3)
				{
					level_temp=1;
				}
				break;
			case 7:
				Log.i(TAG, "radar data"+radarData);
				if(radarData<8)
				{
					level_temp=8-radarData;
				}
				Log.i(TAG, "level temp "+level_temp);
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
		byte[] data  = new byte[size];
		for(int i = 0;i < size - 2;i++)
		{
			data[i] = pData[i+2];
		}
		String isoString = "";
		try {
			isoString = new String(data,"ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Log.i(TAG, "version "+isoString);
		mCanbusData.CanVersion = isoString;
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	int  old_outdoor_data=0;
	int temp_unit=0;
	float step =0.5f;
	private void ReadAirInfo(byte[] pData, int size) {

		air_obj.airPower(Util.getData(pData[2],0,0));
		air_obj.AC(Util.getData(pData[2],1,1));

		//售后20200824 内外循环需要强制判断 实车数据内外循环切换数据是 0x07  0x0B
		if(Util.getData(pData[2], 2, 2)==1) {
			air_obj.cycleMode(1);
		}
		if(Util.getData(pData[2], 3, 3)==1) {
			air_obj.cycleMode(2);
		}
		//售后20200824 end
		air_obj.autoMode(Util.getData(pData[2], 4, 4));
		air_obj.windMode(dealWindMode(Util.getData(pData[2],5,7)));

		air_obj.ACMax(Util.getData(pData[3],3)==1?2:0);

		air_obj.windLevelMax(7);
		air_obj.windLevel( Util.getData(pData[3],4,7) );

		air_obj.dual(Util.getData(pData[3], 0, 0));
		air_obj.rearDisFog(Util.getData(pData[3],1,1));
		air_obj.frontDisFog(Util.getData(pData[3],2,2));

		int left_temp=Util.getData(pData[4], 2, 7);
		int right_temp=Util.getData(pData[5], 2, 7);
		int unit = Util.getData(pData[5],1);

		air_obj.autoUpperVent(Util.getData(pData[4],1));
		if (unit == 0){
			if(left_temp>=0x01 && left_temp<=0x0F){
				air_obj.setLeftTemp( "LO");
			}else if(left_temp>=0x10 && left_temp<=0x30){
				air_obj.setLeftTemp(((left_temp-0x10)*0.5f + 16.0f) +"℃");
			}else if(left_temp>=0x31 && left_temp<=0x3F){
				air_obj.setLeftTemp( "HI");
			}else{
				air_obj.setLeftTemp("_._");
			}

			if(right_temp>=0x01 && right_temp<=0x0F){
				air_obj.setRightTemp( "LO");
			}else if(right_temp>=0x10 && right_temp<=0x30){
				air_obj.setRightTemp(((right_temp-0x10)*0.5f + 16.0f) +"℃");
			}else if(right_temp>=0x31 && right_temp<=0x3F){
				air_obj.setRightTemp( "HI");
			}else{
				air_obj.setRightTemp("_._");
			}
		}else if (unit == 1){
			if(left_temp>=0x01 && left_temp<=0x0F){
				air_obj.setLeftTemp( "LO");
			}else if(left_temp>=0x10 && left_temp<=0x30){
				air_obj.setLeftTemp(left_temp + 44 +"℉");
			}else if(left_temp>=0x31 && left_temp<=0x3F){
				air_obj.setLeftTemp( "HI");
			}else{
				air_obj.setLeftTemp("_._");
			}

			if(right_temp>=0x01 && right_temp<=0x0F){
				air_obj.setRightTemp( "LO");
			}else if(right_temp>=0x10 && right_temp<=0x30){
				air_obj.setRightTemp(right_temp + 44 +"℉");
			}else if(right_temp>=0x31 && right_temp<=0x3F){
				air_obj.setRightTemp( "HI");
			}else{
				air_obj.setRightTemp("_._");
			}
		}


		if(old_outdoor_data!=Util.get1byteToShort(pData[6])) {
			if ((pData[6] & 0xFF) == 0x00 || (pData[6] & 0xFF) == 0xFF) {
				mCanbusData.outdoortemp = "";
			} else {
				float outerTemp = (float) (((pData[6] & 0xFF) - 0x00) * 0.5 - 40);
				mCanbusData.outdoortemp = outerTemp + " ℃";
			}
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[0]);
			old_outdoor_data=pData[6];
			return;
		}

		air_obj.setFilter(Util.getData(pData[4], 0));
		air_obj.autoUpperVent(Util.getData(pData[4],1));
		if ((air_obj.getWind_level()>0)
				&&CanApp.air_show ) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private void ReadAirInfoPort(byte[] pData, int size) {
		Log.d(TAG, "ReadAirInfoPort!!!!!!!!!!!");
		air_obj.airPower(Util.getData(pData[2],7,7));
		air_obj.AC(Util.getData(pData[2],6,6));
		if(Util.getData(pData[2], 5, 5) == 0) {
			air_obj.cycleMode(2);
		}else if(Util.getData(pData[2], 5, 5) == 1){
			air_obj.cycleMode(1);
		}
		air_obj.rearDisFog(Util.getData(pData[2],4,4));
		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.maxFront(Util.getData(pData[2], 1, 1));

		air_obj.windMode(dealWindModePort(Util.getData(pData[3],5,7)));
		air_obj.windLevelMax(7);
		air_obj.windLevel(Util.getData(pData[3],0,3));

//		air_obj.setLeftTemp(dealTemp(pData[4]));
//		air_obj.setRightTemp(dealTemp(pData[5]));
		temp_unit = Util.getData(pData[6], 6, 6); //0 摄氏度 1 华氏度
		if(Util.getData(pData[5], 7, 7)==1) {
			step=1.0f;
		}else {
			step=0.5f;
		}
		if((pData[4]&0xFF) == 0x00){
			air_obj.setLeftTemp( "LOW");
		}else if((pData[4]&0xFF) == 0x7F){
			air_obj.setLeftTemp( "HI");
		}else{
			float   temp= Util.get1byteToShort(pData[4])*step ;
			if(temp_unit==1) {
				air_obj.setLeftTemp( ""+temp+"℉");
			}else {
				air_obj.setLeftTemp( ""+temp+"℃");
			}
		}
		if((pData[5]&0xFF) == 0x00) {
			air_obj.setRightTemp( "LOW");
		}else if((pData[5]&0xFF) == 0x7F){
			air_obj.setRightTemp( "HI");
		}else{
			float temp= Util.get1byteToShort(pData[5])*step  ;
			if(temp_unit==1) {
				air_obj.setRightTemp( ""+temp+"℉");
			}else {
				air_obj.setRightTemp( ""+temp+"℃");
			}
		}
		air_obj.ACMax(Util.getData(pData[6],2,2));
		air_obj.frontWinHeatSp(Util.getData(pData[6],4,4));
		air_obj.frontDisFog(Util.getData(pData[6],4,4));
		Log.d(TAG, "frontDisFog =="+Util.getData(pData[6],4,4));
//		air_obj.setUnit(Util.getData(pData[6],6,6));

//		if((pData[7] & 0xFF) == 0x00 || (pData[7] & 0xFF) == 0xFF){
//			mCanbusData.outdoortemp = "";
//		}else{
//			float outerTemp = (float) (((pData[6] & 0xFF) - 0x00) * 0.5 - 40);
//			mCanbusData.outdoortemp = outerTemp + " ℃";
//		}
//			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);

		int outdoorTemp=(int) (Util.get1byteToShort(pData[7]));
		int outdoorData=Util.get1byteToShort(pData[7]);
		if(outdoorData!=old_outdoor_data) {
			mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
					+ mServiceContext.getString(R.string.Centigrade);
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			old_outdoor_data=outdoorData;
			return;
		}

		if ((air_obj.getPowerFlag()== 1||air_obj.getWind_level()>=0)
				&&CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}


	@Override
	public void handleSWCPress(int keycode) {
		if(mCurrentSWCKeyCode != 0
				||mbSWCLongPress==true){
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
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
			case 0x09://PICKUP与语音键复合
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}
				break;
			case 0x0A:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_XIMA
						||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_LL_TD_NWL) {
					if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
							BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
					{
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					}else
					{
						mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					}
				}else {

					if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_XTRAIL_360
							||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_16_EURP_H_P)
					{
						if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE ) {
							sendStringCmd("C70101");
							mCurrentSWCKeyCode=0;
							return ;
						}
					}
					if(Util.isPort() && (BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE)) {
						sendStringCmd("C6020201");
						mCurrentSWCKeyCode=0;
						return ;
					}
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;

				}
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x70:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
            	break;
            case 0x87:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
           	break;
            case 0x60:  //up
            case 0x61: //right up
            case 0x67: //left up 
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x62: //right
           	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;  
             mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x63: //right down
            case 0x64: //down
            case 0x65://left down
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x66:
           	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;  
             mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break; 
            case 0x71:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
            	break;
            case 0x72:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
            	break;
            case 0x73:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
            	break;
            case 0x74: //right
            case 0x30:
			 		 goToOffset(1,  OpandoraKeyIndex.KEY_SMART_CCW); 
            	break; 
            case 0x75: //left 
            case 0x2F:
			 		 goToOffset(1,  OpandoraKeyIndex.KEY_SMART_CW);
            	break;
            case 0x19:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
            	break;  
            case 0x24:
            case 0x26:
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x25:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
            	break;
            case 0x27:
            case 0x28:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x29:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RANDOM;
            	break;
            case 0x2A:
            case 0x2B:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x2C:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
            	break;
			case 0x31:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x32:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x33:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x40://AUX
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x41://AUTO.P
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
				break;
			case 0x42://SCAN
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
				break;
			case 0x43://LODA?
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
				break;
			case 0x44: //DISP
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x45: //DEST 映射为 播放暂停
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x46:  //ZOOM OUT 映射为 下一曲
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x47://NAV
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x48: //ZOOM IN 映射为  上一曲
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x49: //STATUS 映射为 源状态
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x4A://亮度+
				lightAdd();
				break;
			case 0x4B://MENU
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x4C: //白天/晚上 映射为 disp
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x4D: //SETTING
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
				break;
			case 0x4E://亮度-
				lightDec();
				break;
			case 0x4F: //VOICE
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x50://AUDIO
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x51://EIECT
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x52://ROUTE
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x54:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x55:
				mCurrentSWCKeyCode = SHORT_PRESS_RPT;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x56:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x91://粘贴播放
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x92:// 下一曲
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				break;
			case 0x93://上一曲
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				break;
			case 0x94://停止
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_PAUSE;
				break;
			case 0x95://快退
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				break;
			case 0x96://快进
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				break;
			case 0x20://HR
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x21://MIN
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
				break;
			case 0x22://TRIP
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x23://TRIP_RESET
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}

	}

	private void lightAdd() {
		if (getScreenBrightness() < 255) {
			saveScreenBrightness(getScreenBrightness() + 1);
		}
	}

	private void lightDec() {
		if (getScreenBrightness() > 0) {
			saveScreenBrightness(getScreenBrightness() - 1);
		}
	}

	private int getScreenBrightness() {
		int screenBrightness = 30;
		try {
			screenBrightness = Settings.System.getInt(CanApp.GetInstance()
							.getApplicationContext().getContentResolver(),
					Settings.System.SCREEN_BRIGHTNESS);
		} catch (Exception localException) {

		}
		return screenBrightness;
	}

	private void saveScreenBrightness(int paramInt) {
		try {
			Settings.System.putInt(CanApp.GetInstance().getApplicationContext()
							.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS,
					paramInt);
		} catch (Exception localException) {
			localException.printStackTrace();
		}
	}

	/**
	 * 按下的方控和释放的方控类型 不一致 则return。
	 * 1:为 方控。
	 * 2:为 面板。
	 */
	private int press_type=-1;
	private int release_type=-1;

	@Override
	public void handleSWCRelease(int keycode) {

		if(mCurrentSWCKeyCode == 0
				||this.press_type!=release_type){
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
		press_type=-1;
		release_type=-1;
	}

	@Override
	public void handleSWCLongPress() {
		//super.handleSWCLongPress();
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
		case OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE: 
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_XTRAIL_360
						||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_16_EURP_H_P)
					{ 
					    sendStringCmd("C70101");    
					} 
				if(Util.isPort()) {
					sendStringCmd("C6020201");	//0x01：视频切换
				}
				break;
			default:
				break;
		}

		mSWCKeyIntervalTime = System.currentTimeMillis();
	}
	private int dealWindMode(int data)
	{
		switch(data)
		{
			case 0x00:
				return 0;
			case 0x01:
				return MyContants.WM_PARALLEL;
			case 0x02:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x03:
				return MyContants.WM_DOWN;
			case 0x04:
				return MyContants.WM_UP_DOWN;
			case 0x05:
				return MyContants.WM_UP;
			case 0x06:
				return MyContants.WM_UP_PARALLEL;
			case 0x07:
				return MyContants.WM_UP_PARALLEL_DOWN;

		}
		return 0;
	}
	private int dealWindModePort(int data) {
		Log.d(TAG, "dealWindModePort data=="+data);
		switch(data) {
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
	public String dealTemp(byte temp) {
		Log.d(TAG, "dealTemp temp=="+temp);
		float tempf = 0.0f;
		if((temp & 0xFF) == 0x00){	//0x00：LO
			return "LO";
		}else if((temp & 0xFF) == 0x7F){	//0x7F: HI
			return "HI";
		}else if((temp & 0xFF)>=0x1F && (temp & 0xFF)<=0x40){
			Log.d(TAG, "dealTemp 0x1F tempC=="+temp);
			tempf = (float) (temp*0.5);
			return tempf+"℃";
		}
		return "_._";
	}

	@Override
	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
	}

	/**
	 * 0到54 范围 -1 右 1 左 右视不显示轨迹
	 *
	 * @param
	 */
	private void readAngleInfoPort(byte dataL, byte dataH) {
		int eps=0;
		int direction = 1;
		int epstemp = Util.get2byteToInt((byte)Util.getData(dataH,0,6),dataL);
		Log.d(TAG, "readAngleInfoPort dataH="+Util.getData(dataH,7,7));
		Log.d(TAG, "readAngleInfoPort epstemp="+epstemp);
		if(Util.getData(dataH,7,7) == 1) {	//向左转
			direction = 1;
			eps =(int) (((dataL&0x7f)*256+Util.get1byteToShort(dataH)));
			Log.d(TAG, "readAngleInfoPort eps2="+eps);
			eps = (int) Math.rint((255 - eps)*2.6);
			Log.d(TAG, "readAngleInfoPort eps end="+eps);
			if(dataH==0xEA) {
				eps = 54;
			}else if(eps ==0){
				eps = 2;
			}
		}else {
			direction = -1;
			eps = epstemp;
			eps=eps/100;
		}
		if(eps >= 54) {
			eps = 54;
		}
		Log.i(TAG, "readAngleInfoPort esp "+eps);
		Log.i(TAG, "readAngleInfoPort direction "+direction);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * 右视不显示轨迹
	 * @param pData
	 */
	private void readAngleInfo( byte[] pData, int size) {

		if(mCanbusData.getRightVideo()==1) {
			CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
			return ;
		}
		byte dataH=pData[2];
		byte dataL=pData[3];

		int eps = 0;
		int direction = 0;
		eps =(int) (( (dataH&0x7f)*256+Util.get1byteToShort(dataL)) );

		if(Util.getData(dataH, 7, 7)==1)
		{
			direction = -1;
			eps=eps/100;
		}else
		{
			direction = 1;
			eps=eps/100;

		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

	}

	@Override
	public IAir getAirBean() {
		if(air_obj==null)
		{
			air_obj=new AIR();
		}
		return air_obj;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if(mAirView==null)
		{
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
	                         int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub
	}

	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type);
		Log.d(TAG, "BtInfo !!!");
		if(Util.isPort()) {
			byte[] btArr=new byte[10];
			btArr[0]=(byte) 0xC0;
			btArr[1]=(byte)0x08;
			btArr[2]=(byte)0x05;
			btArr[3]=(byte)0x40;
			int btStatus=0;
			Log.i(TAG, "bt status "+BTinfo2.bt_status);
			if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_INCALL) {
				btArr[4]=(byte)0x02;
				sendCmdToCan(btArr, btArr.length);
			}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_RINGING) {
				btArr[4]=(byte)0x01;
				sendCmdToCan(btArr, btArr.length);
			}
			if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_FREE) {
				btArr[4]=(byte)0x00;
				sendCmdToCan(btArr, btArr.length);
			}
//			// 0 disconnect //1 connecting //2 disconnecting //3 connected
			int btConn=0;
		} else {

			int btStatus=0;
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
				btStatus = 2;

			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
				btStatus = 4;
			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				btStatus = 1;
				sendStringCmd("C50101");
			}
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
				if(BTinfo.state == 0){
					sendStringCmd("C50100");//disconnected
				}else {
					sendStringCmd("C50102");//connected
				}
			}
//
//		// 0 disconnect //1 connecting //2 disconnecting //3 connected
			int btConn = 0;

			if (BTinfo.state == 0) {
				btConn = 0;
			} else if (BTinfo.state == 1) {
			} else if (BTinfo.state == 3) {
				btConn = 1;
			}

			String btNum = "" + BTinfo.mBTCALLNumber;
			if (btNum.length() == 0) {
				return;
			}

			btNum = btNum.replace(" ", "");

			int len_atist = 0;
			if (BTinfo.mBTCALLNumber != null) {
				if (BTinfo.mBTCALLNumber.length() > 20) {
					BTinfo.mBTCALLNumber = BTinfo.mBTCALLNumber.substring(0, 19) + "...";
				}
			}
			try {
				len_atist = BTinfo.mBTCALLNumber.getBytes("ISO-8859-1").length;

			} catch (UnsupportedEncodingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			byte[] mPhoneNumArr = new byte[len_atist + 4];
			for (int index = 0; index < mPhoneNumArr.length; index++) {
				mPhoneNumArr[index] = (byte) 0x00;
			}
			mPhoneNumArr[0] = (byte) 0xC5;
			mPhoneNumArr[1] = (byte) (len_atist + 2);
			mPhoneNumArr[2] = 0x01;  //bt Status
			mPhoneNumArr[3] = 0x01;
			sendSrcCmdByCharSet(mPhoneNumArr, BTinfo.mBTCALLNumber, 4, "ISO-8859-1");
			mPhoneNumArr = null;
		}
	}

	public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {
		try {
			if (cmd.length() == 0 || cmd == null || srcCmd == null) {
				return;
			}
			byte[] tem = null;
			int temp = 0;
			int i = 0;

			try {
				tem = new byte[cmd.getBytes("ISO-8859-1").length];
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem = cmd.getBytes("ISO-8859-1");
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if (tem.length > srcCmd.length - offset) {
				temp = srcCmd.length - offset;
			} else {
				temp = tem.length;
			}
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
	 * @param srcCmd 所有数据
	 * @param cmd    真实数据字符串
	 * @param offset
	 */
	@Override
	public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd, int offset, String charSet) {
		try {
			if (cmd.length() == 0 || cmd == null || srcCmd == null) {
				return;
			}
			byte[] tem = null;
			int temp = 0;
			int i = 0;
			//Log.i(TAG, "cmd str "+cmd);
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
			if (tem.length > srcCmd.length - offset) {
				temp = srcCmd.length - offset;
			} else {
				temp = tem.length;
			}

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
		// TODO Auto-generated method stub
		int int_mute = 0;
		if (isMute) {
			int_mute = 1;
		} else {
			int_mute = 0;
		}
		byte[] volumeArr = new byte[3];
		volumeArr[0] = (byte) 0xC4;
		volumeArr[1] = 0x01;
		volumeArr[2] = (byte) (int_mute << 7 | vol);
		sendCmdToCan(volumeArr, volumeArr.length);
		volumeArr = null;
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
	private void ReadTpmsInfo(byte[] pData, int size) {	//需要调试
		tpmsList.clear();
		//String pressMsg = "";
		Log.d(TAG,"right_front=="+Util.get2byteToInt(pData[4],pData[3]));
		Log.d(TAG,"left_front=="+Util.get2byteToInt(pData[6],pData[5]));
		Log.d(TAG,"right_rear=="+Util.get2byteToInt(pData[8],pData[7]));
		Log.d(TAG,"left_rear=="+Util.get2byteToInt(pData[10],pData[9]));

		front_left_tpms.setPressureStr(Util.get2byteToInt(pData[6],pData[5])+" KPa");
		front_left_tpms.setTempStr("_._");
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		//front_left_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(front_left_tpms);

		//pressMsg = "";
		front_right_tpms.setPressureStr(Util.get2byteToInt(pData[4],pData[3])+" KPa");
		front_right_tpms.setTempStr("_._");
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		//front_right_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(front_right_tpms);

		//pressMsg = "";
		rear_left_tpms.setPressureStr(Util.get2byteToInt(pData[10],pData[9])+" KPa");
		rear_left_tpms.setTempStr("_._");
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		//rear_left_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(rear_left_tpms);

		//pressMsg = "";
		rear_right_tpms.setPressureStr(Util.get2byteToInt(pData[8],pData[7])+" KPa");
		rear_right_tpms.setTempStr("_._");
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		//rear_right_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(rear_right_tpms);

		//pressMsg = "";
		bk_tpms.setPressureStr("_._");
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
		//bk_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(bk_tpms);

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}


	/**
	 * @param pData
	 * @param size
	 */
	private void ReadTpmsWarnInfo(byte[] pData, int size) {
		if(tpmsList.size()<5) {
			return;
		}
		try {
			dealTpmsWarn(Util.getData(pData[2],6,6),Util.getData(pData[2],2,2),
					Util.getData(pData[11],6,6),MyContants.TYRE_FRONT_LEFT);
			dealTpmsWarn(Util.getData(pData[2],7,7),Util.getData(pData[2],3,3),
					Util.getData(pData[11],7,7), MyContants.TYRE_FRONT_RIGHT);
			dealTpmsWarn(Util.getData(pData[2],4,4),Util.getData(pData[2],0,0),
					Util.getData(pData[11],4,4),MyContants.TYRE_REAR_LEFT);
			dealTpmsWarn(Util.getData(pData[2],5,5),Util.getData(pData[2],1,1),
					Util.getData(pData[11],5,5),MyContants.TYRE_REAR_RIGHT);
		} catch (Exception e) {
			Log.i(TAG, "ReadTpmsWarnInfo tpms err "+e.getMessage());
		}
	}

	private void dealTpmsWarn(int warnH,int warnL,int isVail,int index) {
		String msg="";
		if(warnH == 1)  {
			msg=msg+getStr(R.string.raise_tire_warn_high)+'\n';
		}
		if(warnL == 1)  {
			msg=msg+getStr(R.string.raise_tire_warn_low)+'\n';
		}
		if(isVail == 1)  {
			msg=msg+getStr(R.string.raise_tire_vail)+'\n';
		}else if(isVail == 0) {
			msg=msg+getStr(R.string.raise_tire_invail)+'\n';
		}
		tpmsList.get(index).setTyrePressMsg(msg);
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}


	public boolean callBackOnTouchPort(View v, MotionEvent event) {
		Log.d(TAG, "callBackOnTouchPort v="+v);
		switch(v.getId()) {
			case R.id.air_set_air_off_on:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020100");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020101");
				}
				break;
			case R.id.air_set_left_t_dec:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020200");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020201");
				}
				break;
			case R.id.air_set_left_t_add:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020300");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020301");
				}
				break;
			case R.id.air_set_right_t_dec:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020400");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020401");
				}
				break;
			case R.id.air_set_right_t_add:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020500");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020501");
				}
				break;
			case R.id.air_set_wind_up:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020600");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020601");
				}
				break;
			case R.id.air_set_wind_palle:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020700");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020701");
				}
				break;
			case R.id.air_set_wind_down:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020800");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020801");
				}
				break;
			case R.id.air_set_wind_up_down:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0022000");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0022001");
				}
				break;
			case R.id.air_set_wind_pall_down:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0022100");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0022101");
				}
				break;
			case R.id.air_set_fan_dec:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020900");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020901");
				}
				break;
			case R.id.air_set_fan_add:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0020A00");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0020A01");
				}
				break;
//		case R.id.air_set_left_heat:
//			  if(event.getAction()==MotionEvent.ACTION_UP) {
//				  sendStringCmd("e0020B00");
//				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0020B01");
//				}
//			 break;
//		case R.id.air_set_left_chair_wind:
//			  if(event.getAction()==MotionEvent.ACTION_UP) {
//				  sendStringCmd("e0020C00");
//				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0020C01");
//				}
//			 break;
//		case R.id.air_set_right_heat:
//			  if(event.getAction()==MotionEvent.ACTION_UP) {
//				  sendStringCmd("e0020D00");
//				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0020D01");
//				}
//			 break;
//		case R.id.air_set_right_chair_wind:
//			  if(event.getAction()==MotionEvent.ACTION_UP) {
//				  sendStringCmd("e0020E00");
//				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0020E01");
//				}
//			 break;
			case R.id.air_set_dual:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0021000");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021001");
				}
				break;
//		case R.id.air_set_ion:
//			  if(event.getAction()==MotionEvent.ACTION_UP) {
//				  sendStringCmd("e0021100");
//				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0021101");
//				}
//			 break;
			case R.id.air_set_max_front:	//前擋風除霜
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0021300");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021301");
				}
				break;
			case R.id.air_set_back_heat:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0021400");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021401");
				}
				break;
			case R.id.air_set_auto:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0021500");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021501");
				}
				break;
			case R.id.air_set_ac:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0021700");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021701");
				}
				break;
			case R.id.air_set_cycle_btn:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0021900");
					if(air_obj.getCycleMode() == 1) {
						sendStringCmd("e0022300");
					}else if(air_obj.getCycleMode() == 2){
						sendStringCmd("e0022200");
					}
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0021901");
					if(air_obj.getCycleMode() == 1) {
						sendStringCmd("e0022301");
					}else if(air_obj.getCycleMode() == 2){
						sendStringCmd("e0022201");
					}
				}
				break;
//		case R.id.air_set_inner_cycle:
//			  if(event.getAction()==MotionEvent.ACTION_UP) {
//				  sendStringCmd("e0022200");
//				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0022201");
//				}
//			 break;
//		case R.id.air_set_out_cycle:
//			  if(event.getAction()==MotionEvent.ACTION_UP) {
//				  sendStringCmd("e0022300");
//				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
//					sendStringCmd("e0022301");
//				}
//			 break;
			case R.id.air_set_wind_mode:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0022400");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0022401");
				}
				break;
			case R.id.air_set_fornt_heat:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					sendStringCmd("e0022700");
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					sendStringCmd("e0022701");
				}
				break;
		}
		return super.callBackOnTouch(v, event);
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		//横竖屏都用新的协议0xE1空调控制
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_16_EURP_H_P
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_NISSAN_21_XTrail
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_21_Qashqai
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_P_12_JUKE
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_12_ALTIMA

		){
			callBackOnTouchLand(v,event);
			return false;
		}

		if(Util.isPort()) {//旧版竖屏协议0xE0空调控制
			callBackOnTouchPort(v,event);
		}else {
			callBackOnTouchLand(v,event);
		}
		return super.callBackOnTouch(v, event);
	}

	private void callBackOnTouchLand(View v, MotionEvent event){
		{
			byte[] cmdByte = new byte[8];
			cmdByte[0] = (byte) 0xE1;
			cmdByte[1] = (byte) 0x06;
			switch (v.getId()) {
				case R.id.air_set_air_off_on:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2] = 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2] = (byte) 0x80;
					}
					break;
				case R.id.air_set_ac:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2] = (byte) 0x02;
					}
					break;
				case R.id.air_set_ac_max:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2] = (byte) 0x01;
					}
					break;
				case R.id.air_set_auto:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2] = (byte) 0x20;
					}
					break;
				case R.id.air_set_dual:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[3] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[3] = (byte) 0x08;
					}
					break;
				case R.id.air_set_fornt_heat_sp:

					if (event.getAction() == MotionEvent.ACTION_UP) {
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					}
					break;
				case R.id.air_set_fornt_heat:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2] = (byte) 0x10;
					}
					break;
				case R.id.air_set_back_heat:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[3] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[3] = (byte) 0x04;
					}
					break;
				case R.id.air_set_cycle_btn:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2] = (byte) 0x08;
					}
					break;
				case R.id.air_set_wind_up_down:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[4] = 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[4] = (byte) 0x10;
					}
					break;
				case R.id.air_set_wind_down:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[4] = 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[4] = (byte) 0x08;
					}
					break;
				case R.id.air_set_wind_pall_down:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[4] = 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[4] = (byte) 0x04;
					}
					break;
				case R.id.air_set_wind_palle:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[4] = 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[4] = (byte) 0x02;
					}
					break;
				case R.id.air_set_wind_up:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[4] = 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[4] = (byte) 0x01;
					}
					break;
				case R.id.air_set_fan_add:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[3] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[3] = (byte) 0x02;
					}
					break;
				case R.id.air_set_fan_dec:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[3] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[3] = (byte) 0x01;
					}
					break;
				case R.id.air_set_left_t_add:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[5] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[5] = (byte) 0x02;
					}
					break;
				case R.id.air_set_left_t_dec:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[5] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[5] = (byte) 0x01;
					}
					break;
				case R.id.air_set_right_t_add:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[6] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[6] = (byte) 0x02;
					}
					break;
				case R.id.air_set_right_t_dec:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[6] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[6] = (byte) 0x01;
					}
					break;
				case R.id.air_set_rear_switch:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[7] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[7] = (byte) 0x04;
					}
					break;
				case R.id.air_set_auto_upper_vent:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[7] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[7] = (byte) 0x02;
					}
					break;
				case R.id.air_set_wind_mode:
					if (event.getAction() == MotionEvent.ACTION_UP) {
						cmdByte[2] = (byte) 0x00;
					} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
						cmdByte[2] = (byte) 0x40;
					}
					break;
			}
			if (event.getAction() != MotionEvent.ACTION_MOVE) {
				sendCmdToCan(cmdByte, cmdByte.length);
				cmdByte = null;
			}
		}
	}


	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		//acc 上电时，发送时间信息。
		if (AccOn == 1) {
			if(Util.isPort()) {
				//2023/04/20 YHF 睿志诚说最新的车系用0xC8设置时间
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_21_Qashqai){
					sendTimeInfo();
				}else {
					sendTimeInfoPort();
				}
			}else {
				sendTimeInfo();
			}

		}
	}

	byte[] cmdByte = new byte[3];
	public void sendCarType(){
	}

	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		Time t = new Time();
		t.setToNow();

		if(Util.isPort()) {
			//2023/04/20 YHF 睿志诚说最新的车系用0xC8设置时间
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_21_Qashqai){
				sendTimeInfo();
			}else {
				sendTimeInfoPort();
			}
		}else {
			sendTimeInfo();
		}

	}


	Time time = null;
	int old_minute = -1;
	GregorianCalendar ca = null;

	private void sendTimeInfo() {
		ContentResolver cv = null;
		String strTimeFormat = null;
		cv = CanApp.GetInstance().getContentResolver();
		strTimeFormat = Settings.System.getString(cv,
				Settings.System.TIME_12_24);
		int timeFormat = 0;
		if (strTimeFormat != null && strTimeFormat.equals("24")) {
			timeFormat = 0x00;
		} else {
			timeFormat = 1;
		}

		time = new Time();
		time.setToNow();
		ca = new GregorianCalendar();
		if (old_minute == time.minute) {
			time = null;
			ca = null;
			return;
		}

		byte[] srcCmd = new byte[5];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x00;
		}
		srcCmd[0] = (byte) 0xC8;
		srcCmd[1] = (byte) 0x03;
		srcCmd[2] = (byte) time.minute;
		srcCmd[3] = (byte) (time.hour);

		if (timeFormat == 0) { //24
			srcCmd[4] = 0x01;
		} else {
			srcCmd[4] = 0x00;
		}
		old_minute = time.minute;
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd = null;
		time = null;
	}

	private void sendTimeInfoPort() {
		ContentResolver cv = null;
		String strTimeFormat =  null;
		cv = CanApp.GetInstance().getContentResolver();
		strTimeFormat =  Settings.System.getString(cv,
				Settings.System.TIME_12_24);
		int timeFormat=0;
		if(strTimeFormat.equals("24")) {
			timeFormat = 0x00;
		}else {
			timeFormat = 1;
		}
		time = new Time();
		time.setToNow();
		ca = new GregorianCalendar();
		if(old_minute==time.minute) {
			time=null;
			ca = null;
			return;
		}
		byte []srcCmd=new byte[6];
		for(int index=0;index<srcCmd.length;index++) {
			srcCmd[index]=0x00;
		}
		srcCmd[0] = (byte) 0xC6;
		srcCmd[1] = (byte) 0x04;
		srcCmd[2] = (byte) 0x01;
		srcCmd[3]=(byte) ( time.hour&0x7F);//去除最高位，符号位
		srcCmd[4]=(byte) time.minute;
		if(timeFormat == 0) { 	//24H
			srcCmd[5]=0x00;
		}else { //12 am /pm d
			if(ca.get(GregorianCalendar.AM_PM)==0  ) { //am
				srcCmd[5]=1<<6 ;
			}else {
				srcCmd[5]=(byte) (1<<6|1<<7)  ;   //pm
			}
		}
		old_minute=time.minute;
		sendCmdToCan(srcCmd, srcCmd.length);
		srcCmd=null;
		time=null;
	}
	ISettingItem item_Language = null;

	ArrayList<ISettingItem> settingList = null;

	IMenuItem menuSetting = null;

	String[][] str_language =
			{{getStr(R.string.raise_hd_ch), getStr(R.string.raise_hd_eng)}
					, {"83023100", "83023101"}};

	String[][] str_language_more =
			{{getStr(R.string.raise_hd_ch), getStr(R.string.raise_hd_eng),getStr(R.string.Spanish),getStr(R.string.French),
					getStr(R.string.Dutch),getStr(R.string.German),getStr(R.string.Italian),getStr(R.string.Portuguese),
					getStr(R.string.Russian),getStr(R.string.ChineseTW),getStr(R.string.Chinese),getStr(R.string.English),getStr(R.string.Turkish),getStr(R.string.greek),
					getStr(R.string.str_lan_persia),getStr(R.string.Czech),getStr(R.string.Slovenscina),getStr(R.string.magyar),
					getStr(R.string.danish),getStr(R.string.Swedish),getStr(R.string.finnish),getStr(R.string.Norwegian)}
					, {"83023100", "83023101","83023181", "83023182",
					"83023183", "83023184","83023185", "83023186",
					"83023187","83023189", "8302318A","8302318D","83023191", "83023193",
					"83023194", "83023195","83023196", "83023197",
					"83023198", "83023199","8302319A", "8302319B",}};

	//设置项0x54到0x5A 仅11款天籁公爵 3.5L XV支持
	private ISettingItem item0x54;
	private ISettingItem  item0x55;
	private ISettingItem  item0x56;
	private ISettingItem item0x57;
	private ISettingItem item0x58;
	private ISettingItem item0x59;
	private ISettingItem item0x5A;
	private ISettingItem item0x5B;
	private ISettingItem itemUnit;

	private ISettingItem item_rear_seat_entertainment_sys_eq;
	private ISettingItem item_rear_seat_entertainment_sys_interface;
	private ISettingItem item_rear_seat_entertainment_left_dis_power;
	private ISettingItem item_rear_seat_entertainment_left_speaker;
	private ISettingItem item_rear_seat_entertainment_right_dis_power;
	private ISettingItem item_rear_seat_entertainment_right_speaker;
	private ISettingItem item_rear_seat_entertainment_auto_open_power;

	private ISettingItem item_speed_lock;
	private ISettingItem item_flame_unlock;
	private ISettingItem item_go_home;

	private ISettingItem item_front_radar;
	private ISettingItem item_rear_radar;


	private ISettingItem item_choose_unlock;
	private ISettingItem item_strg;
	private ISettingItem item_auto_interior;
	private ISettingItem item_climate;
	private ISettingItem item_air_type;

	private void initSetting() {
		if (item_Language == null) {
			item_Language = new SettingItem();

			settingList = new ArrayList<ISettingItem>();
			menuSetting = new MenuItem();
		}
		item_Language.setItemTitle(getStr(R.string.hw_gm_private_language));
		item_Language.setItemDialogStr(str_language_more);
		item_Language.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		settingList.clear();
		itemUnit = new SettingItem();
		item0x54 = new SettingItem();
		item0x55 = new SettingItem();
		item0x56 = new SettingItem();
		item0x57 = new SettingItem();
		item0x58 = new SettingItem();
		item0x59 = new SettingItem();
		item0x5A = new SettingItem();
		item0x5B= new SettingItem();
		item_rear_seat_entertainment_sys_eq = new SettingItem();
		item_rear_seat_entertainment_sys_interface = new SettingItem();
		item_rear_seat_entertainment_left_dis_power = new SettingItem();
		item_rear_seat_entertainment_left_speaker = new SettingItem();
		item_rear_seat_entertainment_right_dis_power = new SettingItem();
		item_rear_seat_entertainment_right_speaker = new SettingItem();
		item_rear_seat_entertainment_auto_open_power = new SettingItem();

		item_front_radar = new SettingItem();
		item_rear_radar = new SettingItem();

		item_front_radar.setItemTitle(getStr(R.string.str_front_radar_setup));
		String[][] strUnit = {
				{getStr(R.string.bnr_jp_unit_gz),"US"},{"83023000","83023001"}
		};
		String[][] strFrontRadar = {
				{getStr(R.string.str_off_radar_display),getStr(R.string.str_radar_display_only),
						getStr(R.string.str_radar_sound_only), getStr(R.string.str_radar_display_warning)},
				{"90022300", "90022301", "90022302", "90022303"},
		};
		item_front_radar.setItemDialogStr(strFrontRadar);
		int frontRadarValue = (Integer) mSharedPreferencesUtil.get("raise_nissan_front_radar", 0);
		item_front_radar.setItemIndex(frontRadarValue);


		item_rear_radar.setItemTitle(getStr(R.string.str_rear_radar_settings));
		String[][] strRearRadar = {
				{getStr(R.string.str_off_radar_display),getStr(R.string.str_radar_display_only),
						getStr(R.string.str_radar_sound_only), getStr(R.string.str_radar_display_warning)},
				{"90022200", "90022201", "90022202", "90022203"},
		};
		item_rear_radar.setItemDialogStr(strRearRadar);
		int rearRadarValue = (Integer) mSharedPreferencesUtil.get("raise_nissan_rear_radar", 0);
		item_rear_radar.setItemIndex(rearRadarValue);

		item_rear_seat_entertainment_sys_eq.setItemTitle(getStr(R.string.str_rear_seat_entertainment_sys_eq));
		String[][] str_item_rear_seat_entertainment_sys_eq = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83022900", "83022901"},
		};
		item_rear_seat_entertainment_sys_eq.setItemDialogStr(str_item_rear_seat_entertainment_sys_eq);

		item_rear_seat_entertainment_sys_interface.setItemTitle(getStr(R.string.str_rear_seat_entertainment_sys_interface));
		String[][] str_item_rear_seat_entertainment_sys_interface = {
				{getStr(R.string.str_rear_seat_entertainment_sys_interface_exit),getStr(R.string.str_rear_seat_entertainment_sys_interface_enter)},
				{"83023200", "83023201"},
		};
		item_rear_seat_entertainment_sys_interface.setItemDialogStr(str_item_rear_seat_entertainment_sys_interface);

		item_rear_seat_entertainment_left_dis_power.setItemTitle(getStr(R.string.str_rear_seat_entertainment_left_dis_power));
		String[][] str_item_rear_seat_entertainment_left_dis_power = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83023300", "83023301"},
		};
		item_rear_seat_entertainment_left_dis_power.setItemDialogStr(str_item_rear_seat_entertainment_left_dis_power);

		item_rear_seat_entertainment_left_speaker.setItemTitle(getStr(R.string.str_rear_seat_entertainment_left_speaker));
		String[][] str_item_rear_seat_entertainment_left_speaker = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83023400", "83023401"},
		};
		item_rear_seat_entertainment_left_speaker.setItemDialogStr(str_item_rear_seat_entertainment_left_speaker);

		item_rear_seat_entertainment_right_dis_power.setItemTitle(getStr(R.string.str_rear_seat_entertainment_right_dis_power));
		String[][] str_item_rear_seat_entertainment_right_dis_power = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83023500", "83023501"},
		};
		item_rear_seat_entertainment_right_dis_power.setItemDialogStr(str_item_rear_seat_entertainment_right_dis_power);

		item_rear_seat_entertainment_right_speaker.setItemTitle(getStr(R.string.str_rear_seat_entertainment_right_speaker));
		String[][] str_item_rear_seat_entertainment_right_speaker = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83023600", "83023601"},
		};
		item_rear_seat_entertainment_right_speaker.setItemDialogStr(str_item_rear_seat_entertainment_right_speaker);

		item_rear_seat_entertainment_auto_open_power.setItemTitle(getStr(R.string.str_rear_seat_entertainment_auto_open_power));
		String[][] str_item_rear_seat_entertainment_auto_open_power = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83023700", "83023701"},
		};
		item_rear_seat_entertainment_auto_open_power.setItemDialogStr(str_item_rear_seat_entertainment_auto_open_power);

		//
		item0x54.setItemTitle(getStr(R.string.AutoInteriorIllumination));
		String[][] str0x54 = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83025400", "83025401"},
		};
		item0x54.setItemDialogStr(str0x54);
		//
		item0x55.setItemTitle(getStr(R.string.AutoHeadLightsSensitivity));
		String[][] str0x55 = {
				{"1", "2", "3", "4"},
				{"83025500", "83025501", "83025502", "83025503"},
		};
		item0x55.setItemDialogStr(str0x55);
		//
		item0x56.setItemTitle(getStr(R.string.SpeedSensingWiperInterval));
		String[][] str0x56 = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83025600", "83025601"},
		};
		item0x56.setItemDialogStr(str0x56);
		//
		item0x57.setItemTitle(getStr(R.string.AutoHeadLightsOffDelay));
		String[][] str0x57 = {
				{"0s","30s","45s","60s","90s","120s","150s","180s"},
				{"83025700", "83025701", "83025702", "83025703"
						, "83025704", "83025705", "83025706", "83025707"},
		};
		item0x57.setItemDialogStr(str0x57);
		//
		item0x58.setItemTitle(getStr(R.string.IntelligentKeyLockUnlock));
		String[][] str0x58 = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83025800", "83025801"},
		};
		item0x58.setItemDialogStr(str0x58);
		//
		item0x59.setItemTitle(getStr(R.string.driver_seat_auto_back_when_exit_car));
		String[][] str0x59 = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83025900", "83025901"},
		};
		item0x59.setItemDialogStr(str0x59);
		//
		item0x5A.setItemTitle(getStr(R.string.ReturnAllSettingstoDefault));
		String[][] str0x5A = {
				{""},{"83025A01"},
		};
		item0x5A.setItemDialogStr(str0x5A);
		item0x5A.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		item0x5B.setItemTitle(getStr(R.string.hw_choose_unlock));
		String[][] str0x5B = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83025B00", "83025B01"},
		};
		item0x5B.setItemDialogStr(str0x5B);

		item_speed_lock = new SettingItem();
		item_flame_unlock = new SettingItem();
		item_go_home = new SettingItem();

		item_speed_lock.setItemTitle(getStr(R.string.HWN_CarSpeedAutoLock));
		String[][] str_speed_lock = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83027100", "83027101"},
		};
		item_speed_lock.setItemDialogStr(str_speed_lock);

		item_flame_unlock.setItemTitle(getStr(R.string.str_turn_off_auto_unlock));
		String[][] str_flame_unlock = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83027200", "83027201"},
		};
		item_flame_unlock.setItemDialogStr(str_flame_unlock);

		item_go_home.setItemTitle(getStr(R.string.company_home));
		String[][] str_go_home = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83027300", "83027301"},
		};
		item_go_home.setItemDialogStr(str_go_home);

		settingList = addToSettingItem(settingList, item_front_radar);
		settingList = addToSettingItem(settingList, item_rear_radar);

		item_choose_unlock = new SettingItem();
		String[][] str_choose_unlock = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83025B00", "83025B01"},
		};
		item_choose_unlock.setItemTitle(getStr(R.string.hw_choose_unlock));
		item_choose_unlock.setItemDialogStr(str_choose_unlock);

		item_strg = new SettingItem();
		String[][] str_strg = {
				{getStr(R.string.Eco),getStr(R.string.ODB_Normal),getStr(R.string.SportMode)},
				{"83028100", "83028101", "83028102"},
		};
		item_strg.setItemTitle("STGR");
		item_strg.setItemDialogStr(str_strg);

		item_climate = new SettingItem();
		String[][] str_climate = {
				{getStr(R.string.ODB_Normal),getStr(R.string.Eco),},
				{"83028200", "83028201"},
		};
		item_climate.setItemTitle(getStr(R.string.str_btn_climate));
		item_climate.setItemDialogStr(str_climate);

		item_auto_interior = new SettingItem();
		String[][] str_auto_interior = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
				{"83028300", "83028301"},
		};
		item_auto_interior.setItemTitle(getStr(R.string.str_auto_interior_illumination));
		item_auto_interior.setItemDialogStr(str_auto_interior);
		itemUnit.setItemTitle(getStr(R.string.unit_of_measurement));
		itemUnit.setItemDialogStr(strUnit);
		String[][] str_air_type = {
				{getStr(R.string.air_type)+"1",getStr(R.string.air_type)+"2",getStr(R.string.air_type)+"3"},
				{"E2020000","E2020001","E2020002"}
		};
		item_air_type = new SettingItem();
		item_air_type.setItemTitle(getStr(R.string.air_type));
		item_air_type.setItemDialogStr(str_air_type);
		int airType = (Integer) mSharedPreferencesUtil.get("raise_air_type", 0);
		item_air_type.setItemIndex(airType);
		settingList = addToSettingItem(settingList, item_Language);
		menuSetting.setMenuTitle(getStr(R.string.raise_hd_set_one));
		menuSetting.setSettingItem(settingList);
		allMenu = addToMenu(allMenu, menuSetting);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_private_language))) {
			item_Language.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_front_radar_setup))){
			iSettingItem.setItemIndex(which);
			mSharedPreferencesUtil.put("raise_nissan_front_radar", iSettingItem.getItemIndex());
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_rear_radar_settings))){
			iSettingItem.setItemIndex(which);
			mSharedPreferencesUtil.put("raise_nissan_rear_radar", iSettingItem.getItemIndex());
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.air_type))) {
			iSettingItem.setItemIndex(which);
			mSharedPreferencesUtil.put("raise_air_type", iSettingItem.getItemIndex());
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
	}

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickLeft(iSettingItem);
	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickRight(iSettingItem);
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	/**
	 * 打开右视：不显示雷达，不显示轨迹。
	 * 倒车状态下 则把信号切到AUX。
	 * 非倒车状态下，先打开倒车APP，然后切AUX。
	 * <p>
	 * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。
	 * 倒车状态下，将信号切到 倒车信号。
	 * 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
	 *
	 * @param pData
	 * @param size
	 */
	boolean key_press = false;
	boolean key_release = false;
	int right_v = 0;

	private void ReadRightVideo(byte[] pData, int size) {
		Log.i(TAG, "right video " + mCanbusData.getRightVideo());
		if (mCanbusData.getRightVideo() == 1) //打开右视
		{
			handleRightVideo(true);
		}

		if (mCanbusData.getRightVideo() == 0) {
			handleRightVideo(false);
		}
	}

	@Override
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
					byte[] data = new byte[3];
					data[0] = (byte) 0xC7;
					data[1] = 0x01;
					data[2] = 0x01;
					sendCmdToCan(data, data.length);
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
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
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

	@Override
	public Object getPageDataInfo() {

		return mEqDataInfo;
	}

	class EqPageOnClick implements OnClickInterface {

		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[0x04];
			data[0] = (byte) 0x83;
			data[1] = (byte) 0x02;

			switch (v.getId()) {
				case R.id.btn_reset_eq:
//								data[2] = 0x0A;
//								data[3] = 0x00;
//								sendCmdToCan(data, data.length);
					break;
				case R.id.btn_treb_add:
					//	if (mEqDataInfo.m_bTre <=0x0A&&mEqDataInfo.m_bTre >= 0) {
					data[2] = 0x23;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					//		}
					break;
				case R.id.btn_treb_sub:
					//  	if (mEqDataInfo.m_bTre <=0x0A&&mEqDataInfo.m_bTre >= 0) {
					data[2] = 0x23;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					//	}
					break;
				case R.id.btn_mid_add:
					//	if (mEqDataInfo.m_bMid <=0x0A&&mEqDataInfo.m_bMid >= 0) {
					data[2] = 0x28;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					//	}
					break;
				case R.id.btn_mid_sub:
					//	if (mEqDataInfo.m_bMid <=0x0A&&mEqDataInfo.m_bMid >= 0) {
					data[2] = 0x28;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					//	}
					break;
				case R.id.btn_bass_add:
					//if (mEqDataInfo.m_bBass <=0x0A&&mEqDataInfo.m_bBass >= 0) {
					data[2] = 0x22;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					//}
					break;
				case R.id.btn_bass_sub:
					//	if (mEqDataInfo.m_bBass <=0x0A&&mEqDataInfo.m_bBass >= 0) {
					data[2] = 0x22;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					//}
					break;
				case R.id.btn_balance_left:
					//	if (mEqDataInfo.m_bBal <=0x0A&&mEqDataInfo.m_bBal >= 0) {
					data[2] = 0x24;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					//}
					break;
				case R.id.btn_balance_right:
					//if (mEqDataInfo.m_bBal <=0x0A&&mEqDataInfo.m_bBal >= 0) {
					data[2] = 0x24;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					//	}
					break;
				case R.id.btn_balance_up:
					//	if (mEqDataInfo.m_bFad <=0x0A&&mEqDataInfo.m_bFad >= 0) {
					data[2] = 0x25;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					//	}
					break;
				case R.id.btn_balance_down:
					//	if (mEqDataInfo.m_bFad <=0x0A&&mEqDataInfo.m_bFad >= 0) {
					data[2] = 0x25;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					//	}
					break;

				case R.id.btn_vol_add:
					//	if (mEqDataInfo.m_bCurrVol <=40&&mEqDataInfo.m_bFad >= 0) {
					data[2] = 0x21;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					//	}
					break;
				case R.id.btn_vol_sub:
					//	if (mEqDataInfo.m_bCurrVol <=40&&mEqDataInfo.m_bFad >= 0) {
					data[2] = 0x21;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					//}
					break;
				case R.id.tv_SurroundSound:

					data[2] = 0x27;
					if (mEqDataInfo.m_bSurroundSound == 0) {
						data[3] = 0x01;
					} else {
						data[3] = 0x00;
					}
					sendCmdToCan(data, data.length);
					break;
				case R.id.tv_on_off_temp:
					data[2] = 0x29;
					if (mEqDataInfo.m_bOnOffTemp == 0) {
						data[3] = 0x01;
					} else {
						data[3] = 0x00;
					}
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_speed_add:
					//if (mEqDataInfo.m_bSpeedOfLinkage <=5&&mEqDataInfo.m_bFad >= 0) {
					data[2] = 0x26;
					data[3] = 0x21;
					sendCmdToCan(data, data.length);
					//}
					break;
				case R.id.btn_speed_sub:
					//	if (mEqDataInfo.m_bSpeedOfLinkage <=5&&mEqDataInfo.m_bFad >= 0) {
					data[2] = 0x26;
					data[3] = 0x31;
					sendCmdToCan(data, data.length);
					//}
					break;

				default:
					break;
			}
		}
	}



	ArrayList<ICarInfoItem> myCarInfoList =null;
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList()
	{
		return myCarInfoList;
	}

	ICarInfoItem item_cont_trip=null;
	ICarInfoItem item_sum_trip=null;
	ICarInfoItem item_speed = new CarInfoItem();
	ICarInfoItem item_rpm = new CarInfoItem();
	private void ReadCarMsg(byte[] pData, int size) {
		if(myCarInfoList==null)
		{
			myCarInfoList=new ArrayList<ICarInfoItem>();
			item_cont_trip=new CarInfoItem();
			item_sum_trip=new CarInfoItem();
		}

		if(pData[0]==(byte)0x27) {
			String unit_cont_trip=" km";
			String unit_sum_trip=" km";
			if(Util.getData(pData[2], 1, 1)==1) {
				unit_cont_trip=" mile";
			}else {
				unit_cont_trip=" km";
			}

			if(Util.getData(pData[2], 0, 0)==1) {
				unit_sum_trip=" mile";
			}else {
				unit_sum_trip=" km";
			}

			int cont_trip= (int) (Util.get2byteToInt(pData[6],pData[7])*0.1);
			item_cont_trip.setTitle(getStr(R.string.lefttrip));
			item_cont_trip.setValue(cont_trip+unit_cont_trip);
			if((int)cont_trip==0xFFFF)
			{
				item_cont_trip.setValue("_._");
			}else
			{
				if(!myCarInfoList.contains(item_cont_trip)) {
					myCarInfoList.add(item_cont_trip);
				}
			}

			int sum_trip=Util.get3byteToInt(pData[3],pData[4],pData[5]);
			item_sum_trip.setTitle(getStr(R.string.hw_jac_sum_mile));
			item_sum_trip.setValue(sum_trip+unit_sum_trip);
			if((int)sum_trip==0xFFFFFF)
			{
				item_sum_trip.setValue("_._");
			}else {
				if(!myCarInfoList.contains(item_sum_trip)) {
					myCarInfoList.add(item_sum_trip);
				}
			}

		}

		if (pData[0] == (byte) 0x68){
			item_rpm.setTitle(getStr(R.string.speed_information));
			item_rpm.setValue(Util.get2byteToInt(pData[3],pData[2])+getStr(R.string.str_rpm));
			if(!myCarInfoList.contains(item_rpm)) {
				myCarInfoList.add(item_rpm);
			}
		}
		if (pData[0] == (byte) 0x6A){
			item_speed.setTitle(getStr(R.string.raise_northeast_speed_info));
			item_speed.setValue(Util.get2byteToInt(pData[3],pData[2])+getStr(R.string.bnr_jp_unit_kmh));
			if(!myCarInfoList.contains(item_speed)) {
				myCarInfoList.add(item_speed);
			}
		}


		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	ICarInfoItem item_everage_oil = null;
	private void ReadCarMsgPort(byte[] pData, int size) {
		if(myCarInfoList == null) {
			myCarInfoList = new ArrayList<ICarInfoItem>();
			item_cont_trip = new CarInfoItem();
			item_sum_trip = new CarInfoItem();
			item_everage_oil = new CarInfoItem();
		}
		Log.d(TAG, "ReadCarMsgPort item_cont_trip="+Util.get2byteToInt(pData[3],pData[2]));
		Log.d(TAG, "ReadCarMsgPort item_everage_oil="+Util.get2byteToInt(pData[5],pData[4]));
		Log.d(TAG, "ReadCarMsgPort item_sum_trip="+Util.get3byteToInt(pData[8], pData[7],pData[6]));

		int cont_trip = Util.get2byteToInt(pData[3], pData[2]);
		float everage_oil = Util.get2byteToInt(pData[5], pData[4]);
		int sum_trip = Util.get3byteToInt(pData[8], pData[7],pData[6]);
		item_cont_trip.setTitle(getStr(R.string.lefttrip));	//续航里程
		item_cont_trip.setValue(cont_trip+"KM");
		item_sum_trip.setTitle(getStr(R.string.hw_jac_sum_mile));	//总里程
		item_sum_trip.setValue(sum_trip+"KM");
		item_everage_oil.setTitle(getStr(R.string.avrageoil));	//平均油耗
		item_everage_oil.setValue(String.format("%.1f",everage_oil/10)+"L/100km");

		if(!myCarInfoList.contains(item_cont_trip)) {
			myCarInfoList.add(item_cont_trip);
		}
		if(!myCarInfoList.contains(item_sum_trip)) {
			myCarInfoList.add(item_sum_trip);
		}
		if((int)everage_oil==0xFFFF || (int)everage_oil==0x0000) {
			item_everage_oil.setValue("__");
		}else {
			if(!myCarInfoList.contains(item_everage_oil)) {
				myCarInfoList.add(item_everage_oil);
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		Log.d(TAG, "OnItemClickCanMenuFragment canActivity=="+canActivity);

		if (imageID == R.drawable.can_setting){
			((CanActivity) canActivity).switchFragment(HW_SettingFragmet.class.getName());
        }else if (imageID == R.drawable.can_air){
			((CanActivity) canActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if(imageID == R.drawable.can_tpms) {
			((CanActivity) canActivity).switchFragment(TpmsFragment.class.getName());
        } else if(imageID == R.drawable.can_eq) {
			((CanActivity) canActivity).switchFragment(UIEQFragment.class.getName());
        }else if(imageID == R.drawable.can_info){
        	((CanActivity) canActivity).switchFragment(CarInfoUIFragment.class.getName());
        }else if (imageID == R.drawable.can_panorama) {
			((CanActivity) canActivity).getCanService().getBaseDecorder().handle360Video(true);
		}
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

	//0x60
	private void readSettingInfo(byte[] pData){
		//收到时钟设置更新时间
		if(pData[2] <= 0x15){
			sendTimeInfo();
		}

		if ((pData[2]&0xff) == 0x30){
			itemUnit.setItemIndex(Util.getData(pData[3],0,7));
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}


	}

	//附件协议的车门与转角
	private void readVehicleInfo(byte[] pData){
		if(pData[2] == 0x05){
			//车门
			readDoorInfo0x7D(pData);
		}
		if(pData[2] == 0x08){
			//转角
			readAngleInfo0x7D(pData);
		}
	}

	private void readAngleInfo0x7D(byte[] pData){
		int direction;
		int eps = Util.get2byteToInt(pData[4], pData[3]);
		if(Util.getData(pData[4],7) == 0){
			direction = -1;
			eps = eps/10;
		}else{
			direction = 1;
			eps = (65536 - eps)/10;
		}
		if(eps > 54){
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	private int old_door_data_0x7d;
	private void readDoorInfo0x7D(byte[] pData){
		mDoorView.mFront = Util.getData(pData[3], 2);
		mDoorView.mRear = Util.getData(pData[3], 3);
		mDoorView.mRearLeft = Util.getData(pData[3], 4);
		mDoorView.mRearRight = Util.getData(pData[3], 5);
		mDoorView.mFrontLeft = Util.getData(pData[3], 6);
		mDoorView.mFrontRight = Util.getData(pData[3], 7);

		int nIsHasOneOpen =
				mDoorView.mFront + mDoorView.mRear
						+ mDoorView.mFrontLeft + mDoorView.mFrontRight
						+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data_0x7d != Util.getData(pData[3], 2,7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data_0x7d = Util.getData(pData[3], 2, 7);
	}

	private void readSetting0x95(byte[] pData){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_11TEANA_XV){
			item0x54.setItemIndex(Util.getData(pData[3],7));
			item0x55.setItemIndex(Util.getData(pData[3],5,6));
			item0x56.setItemIndex(Util.getData(pData[3],4));
			item0x57.setItemIndex(Util.getData(pData[3],0,3));
			item0x58.setItemIndex(Util.getData(pData[4],7));
			item0x59.setItemIndex(Util.getData(pData[4],6));
			item0x5B.setItemIndex(Util.getData(pData[4],5));
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_21_REACH6){
			item_speed_lock.setItemIndex(Util.getData(pData[5],7));
			item_flame_unlock.setItemIndex(Util.getData(pData[5],6));
			item_go_home.setItemIndex(Util.getData(pData[5],5));
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_P_12_JUKE){
			item_choose_unlock.setItemIndex(Util.getData(pData[6],7));
			item_strg.setItemIndex(Util.getData(pData[6],5,6));
			item_climate.setItemIndex(Util.getData(pData[6],4));
			item_auto_interior.setItemIndex(Util.getData(pData[6],3));
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void deal360() {
		handle360Video(true);
		sendStringCmd("C70101");
	}

}
