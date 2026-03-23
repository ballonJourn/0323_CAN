package com.hcn.autocan.raise.Nissan;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.raise.VM.Decoder_Raise_VM;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import android.content.Context;
import android.os.Message;
import android.provider.Settings;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

/**
 *
 睿志诚  英菲尼迪
 * @author lhr
 */
public class Decoder_Raise_INFINITI extends CanDataBaseDecorder{
	private static String TAG=MyContants.TAG+"riase nissan-->";
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;

	private IAir air_obj;
	private IAir air_obj_rear;
	private FrontRadarWindow mFrontRadarView = null;

	ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();
	private RadarOnClick mRadarOnClick = null;

	private  CanbusData_Nissan mCanbusData;
	int [] AIR_INVISIBLE_ID= {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_wind_up,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down
	};
	int [] VISIBLE_ID= {
			R.id.air_set_wind_mode,
			R.id.air_set_auto_upper_vent,
			R.id.air_set_rear,

	};

	int [] AIR_INVISIBLE_ID_H = {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_fornt_heat,
	};

	int [] VISIBLE_ID_H = {
			R.id.air_set_wind_up,
			R.id.air_set_wind_mode,
			R.id.air_set_rear,
			R.id.air_set_rear_switch,
			R.id.air_set_mode_add,
			R.id.air_set_mode_sub,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_forest,
			R.id.air_set_auto_upper_vent
	};

	int [] VISIBLE_ID_H_REAR = {
			R.id.air_set_wind_mode_rear,
			R.id.air_set_auto_rear,
	};

	int [] INVISIBLE_ID_H_REAR = {
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_back_heat_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_ac_rear,
			R.id.air_set_dual_rear,
	};

	int[][] Menu_Tpms_EQ = {
			{ R.drawable.can_setting, R.string. main_canset},
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_info, R.string. main_carinfo},
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_eq, R.string.main_caneq },
	};

	public int[][] getMainMenuItemData() {
		return Menu_Tpms_EQ;
	}

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;

	public Decoder_Raise_INFINITI(Context mContext) {
		super(mContext);
		air_obj=new AIR();
		air_obj_rear = new AIR();
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_INFINITI_Q70_IMPORT_H){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_H);
			air_obj.setVisibleID(VISIBLE_ID_H);
			air_obj.setInvisibleID_REAR(INVISIBLE_ID_H_REAR);
			air_obj.setVisibleID_REAR(VISIBLE_ID_H_REAR);
		}else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
			air_obj.setVisibleID(VISIBLE_ID);
		}

		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);

		mRadarOnClick = new InfinitRadarOnClick();

		mRadarVedioView.setRadarOnClick(mRadarOnClick);
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				switch (event.getAction()) {
					case MotionEvent.ACTION_DOWN:
						layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						layout_360_ctrl.setVisibility(View.VISIBLE);
						layout_360_ctrl = null;
						ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						camera_close.setVisibility(View.VISIBLE);
						camera_close = null;
						imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
						imgv.setVisibility(View.GONE);

						Button btn_temp;
						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
						btn_temp.setVisibility(View.VISIBLE);
						btn_temp.setText(R.string.hw_gm_no);

						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
						btn_temp.setVisibility(View.VISIBLE);
						btn_temp.setText(R.string.panoram);
						btn_temp.setTextSize(20.0f);

						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
						btn_temp.setVisibility(View.GONE);

						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
						btn_temp.setVisibility(View.GONE);

						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
						btn_temp.setVisibility(View.GONE);

						btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
						btn_temp.setVisibility(View.GONE);

						btn_temp = null;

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

		mDoorView = new CanDoorWindow(R.layout.door_layout);

		if (mCanbusData == null) {
			mCanbusData = new CanbusData_Nissan();
		}
		initSetting();
		initTpms();
		initEQ();
	}

	class InfinitRadarOnClick implements RadarOnClick {
		@Override

		public void OnClick(View v, int value, boolean fromUser) {

			switch (v.getId()) {
				case R.id.crtl_360_front:    // 标准模式
					sendStringCmd("C70101");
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
	private static final int UPDATE_UI=3;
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
			case UPDATE_UI:
				Button btn_temp;
				btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
				btn_temp.setVisibility(View.VISIBLE);
				if(viewFlag == 0) {
					btn_temp.setText(R.string.hw_gm_no);
				}else if(viewFlag == 1){
					btn_temp.setText(R.string.normal_front_vedio);
				}else {
					btn_temp.setText(R.string.normal_rear_vedio);
				}
				break;
		}
	}

	private UIEQDataInfo mEqDataInfo = null;
	private void initEQ(){
		if (mEqDataInfo == null) {
			mEqDataInfo = new UIEQDataInfo();
			mEqDataInfo.m_bMaxCurrVol = 40;
			mEqDataInfo.m_bMedCurrVol = 0;
			mEqDataInfo.m_bMaxBalance = 11;
			mEqDataInfo.m_bMaxTre = 10;
			mEqDataInfo.m_bMaxBass = 10;
			mEqDataInfo.m_bMaxMid = 10;
			mEqDataInfo.m_bHaveMid = false;
			mEqDataInfo.m_bHaveALC = true;
			mEqDataInfo.m_bMaxALC = 40;
			mEqDataInfo.m_bMinALC = 0;
			mEqDataInfo.m_bHaveOnOffTemp = true;

			mEqDataInfo.m_bMinTre = -5;
			mEqDataInfo.m_bMinBass = -5;
			mEqDataInfo.m_bMinMid = -5;
			mEqDataInfo.m_bMinBalance = -5;
			mEqDataInfo.m_bHaveMute = true;
			mEqDataInfo.m_bHaveReset = false;
			mEqDataInfo.m_bHaveBoom = false;
			mEqDataInfo.m_bHaveSpeedOfLinkage = true;
			mEqDataInfo.m_bHaveSurroundSound = true;
			mEqDataInfo.title_Mute="Bose Centerpoint";
			mEqDataInfo.title_sourround = "BOSE AudioPilot";
			mEqDataInfo.title_ALC = "TA Volume";
			mEqDataInfo.title_onOffTemp = getStr(R.string.bnr_nissan_sound_driver);
			mEqDataInfo.m_bHaveBoom = true;
			mEqDataInfo.title_boom = getStr(R.string.bnr_nissan_hr_volume);
			mEqDataInfo.m_bMaxBoom = 10;
			mEqDataInfo.m_bMinBoom = -5;

			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		}
	}

	@Override
	public Object getPageDataInfo() {
		return mEqDataInfo;
	}

	class EqPageOnClick implements UIEQDataInfo.OnClickInterface {

		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[0x04];
			data[0] = (byte) 0x83;
			data[1] = (byte) 0x02;
			switch (v.getId()) {
				case R.id.btn_treb_add:
					data[2] = (byte) 0x23;
					data[3] = (byte) 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_treb_sub:
					data[2] = (byte) 0x23;
					data[3] = (byte) 0x31;
					sendCmdToCan(data, data.length);
					break;

				case R.id.btn_bass_add:
					data[2] = (byte) 0x22;
					data[3] = (byte) 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_bass_sub:
					data[2] = (byte) 0x22;
					data[3] = (byte) 0x31;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_down:
					data[2] = (byte) 0x25;
					data[3] = (byte) 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_up:
					data[2] = (byte) 0x25;
					data[3] = (byte) 0x31;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_right:
					data[2] = (byte) 0x24;
					data[3] = (byte) 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_left:
					data[2] = (byte) 0x24;
					data[3] = (byte) 0x31;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_vol_add:
					data[2] = (byte) 0x21;
					data[3] = (byte) 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_vol_sub:
					data[2] = (byte) 0x21;
					data[3] = (byte) 0x31;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_speed_add:
					data[2] = (byte) 0x26;
					data[3] = (byte) 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_speed_sub:
					data[2] = (byte) 0x26;
					data[3] = (byte) 0x31;
					sendCmdToCan(data, data.length);
					break;
				case R.id.tv_mute:
					data[2] = (byte) 0x27;
					data[3] = (byte) ((mEqDataInfo.m_bMute + 1) % 2);
					sendCmdToCan(data, data.length);
					break;
				case R.id.tv_SurroundSound:
					data[2] = (byte) 0x2A;
					data[3] = (byte) ((mEqDataInfo.m_bSurroundSound + 1) % 2);
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_alc_add:
					data[2] = (byte) 0x2B;
					data[3] = (byte) 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_alc_sub:
					data[2] = (byte) 0x2B;
					data[3] = (byte) 0x31;
					sendCmdToCan(data, data.length);
					break;
				case R.id.tv_on_off_temp:
					data[2] = (byte) 0x29;
					data[3] = (byte) ((mEqDataInfo.m_bOnOffTemp + 1) % 2);
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_boom_add:
					data[2] = (byte) 0x28;
					data[3] = (byte) 0x21;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_boom_sub:
					data[2] = (byte) 0x28;
					data[3] = (byte) 0x31;
					sendCmdToCan(data, data.length);
					break;
				default:
					break;
			}
		}
	}

	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();

	private void initTpms(){
		front_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		front_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		bk_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
	}

	@Override
	public void RequestData() {
		sendStringCmd("90023000");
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
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0])
		{
			case 0x20:
				if(!Util.checkDiff(pData,carinfoArr,pData[1],2)) {
					return false;
				}
				ReadCarInfo(pData,size);
				carinfoArr=pData;
				break;
			case 0x21:
				if(!Util.checkDiff(pData,airArr,pData[1],2)) {
					return false;
				}
				ReadAirInfo(pData, size);
				airArr=pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case 0x22:
			case 0x23:
				ReadRadarInfo(pData, size);
				break;
			case 0x24:
				if(!Util.checkDiff(pData,pannelArr,pData[1],2)) {
					return false;
				}
				pannelArr=pData;
				release_type=2;
				if( (pData[2] & 0xff) == 0x74){
					goToOffset( (pData[3] & 0xff) ,  OpandoraKeyIndex.KEY_SMART_CCW);
				}else if( (pData[2] & 0xff) == 0x75){
					goToOffset( (pData[3] & 0xff) ,  OpandoraKeyIndex.KEY_SMART_CW);
				}else {
					if((pData[3] & 0xff) == 1){
						panelClick(pData[2] & 0xFF);
						press_type=2;
					}else if((pData[3] & 0xff) == 0){
						handleSWCRelease(mCurrentSWCKeyCode);
					}
				}
				break;
			case 0x27:
			case 0x29:
				ReadCarMsg(pData,size);
				break;
			case 0x28:
				ReadDoorInfo(pData,size);
				break;
			case 0x30:
				readAngleInfo( pData,size);
				break;
			case 0x40:
				readTpmsInfo(pData, size);
				break;
			case (byte) 0x7f:
				ReadVersionInfo(pData, size);
				break;
			case 0x71:
			case 0x72:
			case 0x73:
			case 0x74:
				ReadSettingInfo(pData,size);
				break;
			case (byte)0x93:
				readEQInfo(pData,size);
				break;
			case (byte)0x96:
					readBackSeatEntertainmentSystemInfo(pData);
				break;
		}
		return false;
	}

	private void readBackSeatEntertainmentSystemInfo(byte[] pData) {
		switch (pData[2]){
			case 0x32:
				item_rear_entertainment_sys_view.setItemIndex(pData[3]);
				break;
			case 0x33:
				item_left_power.setItemIndex(pData[3]);
				break;
			case 0x34:
				item_left_speaker_output.setItemIndex(pData[3]);
				break;
			case 0x35:
				item_right_power.setItemIndex(pData[3]);
				break;
			case 0x36:
				item_right_speaker_output.setItemIndex(pData[3]);
				break;
			case 0x37:
				item_auto_turn_on_power.setItemIndex(pData[3]);
				break;
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	private void readEQInfo(byte[] pData,int size){
		mEqDataInfo.m_bCurrVol = pData[2];
		mEqDataInfo.m_bTre = (byte) (pData[4] + 5);
		mEqDataInfo.m_bBass = (byte) (pData[3] + 5);
		mEqDataInfo.m_bBal = (byte) (pData[5] + 5);
		mEqDataInfo.m_bFad = (byte) (pData[6] + 5);
		mEqDataInfo.m_bSpeedOfLinkage = (byte) pData[7];
		if(mEqDataInfo.m_bSpeedOfLinkage == 0){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.HDF1_0;
		}else if(mEqDataInfo.m_bSpeedOfLinkage == 1){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.HDF1_1;
		}else if(mEqDataInfo.m_bSpeedOfLinkage == 2){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.HDF1_2;
		}else if(mEqDataInfo.m_bSpeedOfLinkage == 3){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.HDF1_3;
		}else if(mEqDataInfo.m_bSpeedOfLinkage == 4){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.HDF1_4;
		}else if(mEqDataInfo.m_bSpeedOfLinkage == 5){
			mEqDataInfo.m_bSpeedOfLinkageRid = R.string.HDF1_5;
		}
		mEqDataInfo.m_bMute = (byte)(pData[8]);
		mEqDataInfo.m_bBoom = (byte)(pData[9] + 5);
		mEqDataInfo.m_bOnOffTemp = (byte)pData[10];
		mEqDataInfo.m_bSurroundSound = (byte)pData[11];
		mEqDataInfo.m_bALC = (byte)pData[12];

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, 1);
	}

	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	private void readTpmsInfo(byte[] pData, int size){
		tpmsList.clear();

		if ( pData[4] == 0x00) {
			front_right_tpms.setPressureStr("--");
		} else {
			front_right_tpms.setPressureStr(String.format("%.1f", (pData[4] & 0xff) * 0.0168f)+ " bar");
		}
		if(Util.getData(pData[3],7) == 1 || Util.getData(pData[3],3) == 1){
			String strError = Util.getData(pData[3],7) == 1 ? getStr(R.string.ras_hanten_bad_state):"";
			strError += Util.getData(pData[3],3) == 1 ? getStr(R.string.ras_hanten_low_state):"";
			front_right_tpms.setTempStr(strError);
		}else {
			front_right_tpms.setTempStr(getStr(R.string.Normal));
		}
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		tpmsList.add(front_right_tpms);

		if ( pData[5] == 0x00) {
			front_left_tpms.setPressureStr("--");
		} else {
			front_left_tpms.setPressureStr(String.format("%.1f", (pData[5] & 0xff) * 0.0168f)+ " bar");
		}
		if(Util.getData(pData[3],6) == 1 || Util.getData(pData[3],2) == 1){
			String strError = Util.getData(pData[3],6) == 1 ? getStr(R.string.ras_hanten_bad_state):"";
			strError += Util.getData(pData[3],2) == 1 ? getStr(R.string.ras_hanten_low_state):"";
			front_left_tpms.setTempStr(strError);
		}else {
			front_left_tpms.setTempStr(getStr(R.string.Normal));
		}
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		tpmsList.add(front_left_tpms);

		if ( pData[6] == 0x00) {
			rear_right_tpms.setPressureStr("--");
		} else {
			rear_right_tpms.setPressureStr(String.format("%.1f", (pData[6] & 0xff) * 0.0168f)+ " bar");
		}
		if(Util.getData(pData[3],5) == 1 || Util.getData(pData[3],1) == 1){
			String strError = Util.getData(pData[3],5) == 1 ? getStr(R.string.ras_hanten_bad_state):"";
			strError += Util.getData(pData[3],1) == 1 ? getStr(R.string.ras_hanten_low_state):"";
			rear_right_tpms.setTempStr(strError);
		}else {
			rear_right_tpms.setTempStr(getStr(R.string.Normal));
		}
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		tpmsList.add(rear_right_tpms);

		if ( pData[7] == 0x00) {
			rear_left_tpms.setPressureStr("--");
		} else {
			rear_left_tpms.setPressureStr(String.format("%.1f", (pData[7] & 0xff) * 0.0168f) + " bar");
		}
		if(Util.getData(pData[3],4) == 1 || Util.getData(pData[3],0) == 1){
			String strError = Util.getData(pData[3],4) == 1 ? getStr(R.string.ras_hanten_bad_state):"";
			strError += Util.getData(pData[3],0) == 1 ? getStr(R.string.ras_hanten_low_state):"";
			rear_left_tpms.setTempStr(strError);
		}else {
			rear_left_tpms.setTempStr(getStr(R.string.Normal));
		}
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		tpmsList.add(rear_left_tpms);

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private int viewFlag = 0;
	private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(pData[0]==(byte)0x71) {
			int unlock_auto_light=Util.get1byteToShort(pData[2]);
			if(unlock_auto_light>=0&&unlock_auto_light<=1) {
				item_door_unlock_auto_light.setItemIndex(unlock_auto_light);
			}

			int auto_light_sensor=Util.get1byteToShort(pData[3]);
			if(auto_light_sensor>=1&&auto_light_sensor<=4) {
				item_auto_light_sensor.setItemIndex(auto_light_sensor-1);
			}
			int auto_light_time=Util.get1byteToShort(pData[4]);
			if(auto_light_time>=0&&auto_light_time<=7) {
				item_auto_light_time.setItemIndex(auto_light_time);
			}
		}

		if(pData[0]==(byte)0x72) {
			int chose_unlock=Util.get1byteToShort(pData[2]);
			if(chose_unlock>=0&&chose_unlock<=7) {
				item_chose_unlock.setItemIndex(chose_unlock);
			}

			int zn_unlock=Util.get1byteToShort(pData[3]);
			if(zn_unlock>=0&&zn_unlock<=7) {
				item_zn_unlock.setItemIndex(zn_unlock);
			}
		}

		if(pData[0] == (byte) 0x73){
			itemParking.setItemIndex(pData[2] & 0xff);
			itemAutoUp.setItemIndex(Util.getData(pData[5],2));
			itemAutoBack.setItemIndex(Util.getData(pData[5],1));
			itemWiper.setItemIndex(Util.getData(pData[5],0));
		}

		if(pData[0] == (byte) 0x74){
			item0x91.setItemIndex(Util.getData(pData[2],4,5));
			item0x92.setItemIndex(Util.getData(pData[2],2,3));
			item0x93.setItemIndex(Util.getData(pData[2],0,1));
			item0x94.setItemIndex(Util.getData(pData[3],6,7));
			item0x95.setItemIndex(3 - Util.getData(pData[4],4,5));
			item0x96.setItemIndex(Util.getData(pData[5],0,1));
			viewFlag = (pData[6] & 0xff);
			mHandler.sendEmptyMessage(UPDATE_UI);

			if((pData[6] & 0xff) == 0x00){
				handle360Video(false);
			}else {
				handle360Video(true);
			}
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	public void goToOffset(int counter,int keyCode)
	{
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
			if(old_door_data!=Util.getData(pData[2], 2, 7)) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data=Util.getData(pData[2], 2, 7);
	}

	private void ReadCarInfo(byte[] pData, int size) {

		//方控
		release_type=1;
		if((pData[3] & 0xff) == 1){
			press_type=1;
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

		//air_obj.airPower(Util.getData(pData[2],0,0));
		air_obj.autoUpperVent(Util.getData(pData[2],7));
		air_obj.AC(Util.getData(pData[2],6,6));

		if(Util.getData(pData[2], 4, 5)==0) {
			air_obj.cycleMode(2);
		}else if(Util.getData(pData[2], 4, 5) == 1) {
			air_obj.cycleMode(1);
		}else if(Util.getData(pData[2], 4, 5) == 2) {
			air_obj.cycleMode(3);
		}
		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.rearDisFog(Util.getData(pData[2],1,1));
		air_obj.setAutoPostDefrost(Util.getData(pData[2],0));

		air_obj.setWindModeRight(dealWindMode(Util.getData(pData[3],4,7)));
		air_obj.windMode(dealWindMode(Util.getData(pData[3],0,3)));

		air_obj.windLevelMax(7);
		air_obj.windLevel( Util.get1byteToShort(pData[4]) );

		if(air_obj.getWind_level() > 0){
			air_obj.airPower(1);
		}else {
			air_obj.airPower(0);
		}

		float left_temp=0;
		float right_temp=0;
		left_temp=Util.get1byteToShort(pData[5]);
		right_temp=Util.get1byteToShort(pData[6]);

		if(left_temp >= 32 && left_temp <= 64){
			air_obj.setLeftTemp( String.format("%.1f",left_temp * 0.5f));
		} else{
			air_obj.setLeftTemp("--");
		}

		if(right_temp >= 32 && right_temp <= 64){
			air_obj.setRightTemp( String.format("%.1f",right_temp * 0.5f));
		} else{
			air_obj.setRightTemp("--");
		}

		if( (pData[1] & 0xff) >= 0x0A) {
			air_obj.setForest(Util.getData(pData[7], 2));
			air_obj_rear.autoMode(Util.getData(pData[7], 1));
			air_obj.rear(Util.getData(pData[7], 0));
			air_obj_rear.windLevelMax(5);
			air_obj_rear.windMode(dealWindMode(Util.getData(pData[8], 4, 7)));
			air_obj_rear.windLevel(Util.getData(pData[8], 0, 3));
			if (air_obj_rear.getWind_level() > 0) {
				air_obj_rear.airPower(1);
			} else {
				air_obj_rear.airPower(0);
			}

			float rear_temp = Util.get1byteToShort(pData[9]);
			if (rear_temp >= 32 && rear_temp <= 64) {
				air_obj_rear.setLeftTemp(String.format("%.1f", rear_temp * 0.5f));
				air_obj_rear.setRightTemp(String.format("%.1f", rear_temp * 0.5f));
			} else {
				air_obj_rear.setLeftTemp("--");
				air_obj_rear.setRightTemp("--");
			}

			air_obj.leftChairHeat(Util.getData(pData[10], 4, 7));
			air_obj.rightChairHeat(Util.getData(pData[10], 0, 3));
		}

		if ((air_obj.getPowerFlag()== 1
				||air_obj.getWind_level()>0)
				&&CanApp.air_show ) {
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x09:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x12:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = K_ASSISTANT;
				}else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x15:
				mCurrentSWCKeyCode = K_BACK;
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x60://上
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x61://右上
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x62://右
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x63://右下
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x64://下
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x65://左下
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x66://左
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x67://左上
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x70://ok
				mCurrentSWCKeyCode = K_ENTER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x71://back
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x72:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x73:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x74://右旋
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
				break;
			case 0x75://左旋
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
				break;
			case 0x91:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x92:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_SEEK_DOWN;
				break;
			case 0x93:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_SEEK_UP;
				break;
			case 0x94:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_PAUSE;
				break;
			case 0x95:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_SEEK_STEP_UP;
				break;
			case 0x96:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}

	}
	private void panelClick(int keyCode ) {
		// TODO Auto-generated method stu
		if(mCurrentSWCKeyCode != 0
				||mbSWCLongPress==true){
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch(keyCode){
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x02:
				goToOffset(1, OpandoraKeyIndex.KEY_VOL_ADD);
				pannelArr = null;//处理的是旋钮，没有释放，避免再次旋钮数据相同进不来
				break;
			case 0x03:
				goToOffset(1, OpandoraKeyIndex.KEY_VOL_DEC);
				pannelArr = null;
				break;
			case 0x04:  //auto p
			case 0x41:
			case 0x4B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x05:
				mCurrentSWCKeyCode = K_SCAN;
				break;
			case 0x06:
			case 0x48:
			case 0x60:
			case 0x61:
			case 0x66:
			case 0x67:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x07:
			case 0x46:
			case 0x62:
			case 0x63:
			case 0x64:
			case 0x65:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x08:
			case 0x50:
			case 0x58:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x09:
				if(mCurMode==AppMode.TUNER) {
					goToOffset(1, K_SCROLL_R);
				}
				pannelArr = null;
				break;
			case 0x0A:
				if(mCurMode==AppMode.TUNER) {
					goToOffset(1, K_SCROLL_L);
				}
				pannelArr = null;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
				break;
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
				break;
			case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
				break;
			case 0x10:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
				break;
			case 0x40:
			case 0x54:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x42:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
				break;
			case 0x44:
			case 0x4C:
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x45:
			case 0x47:
			case 0x52:
			case 0x5C:
			case 0x5E:
			case 0x72:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x49:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x4A:
				Util.addBrightness();
				break;
			case 0x4D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
				break;
			case 0x4E:
				Util.subBrightness();
				break;
			case 0x4F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x51:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x55:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
				break;
			case 0x56:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x57:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x59:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x5A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x5D:
				Util.startFileManager(mServiceContext);
				break;
			case 0x5F:
				Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
				break;
			case 0x70:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x71:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
				break;
			case 0x73:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			default:
				break;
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
		}
		return 0;
	}
	public String getStr(int str_id)
	{
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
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
			eps=eps/10;
		}else
		{
			direction = 1;
//    	    eps=(65535-eps);
			eps=eps/10;

		}

		//eps=(int) ((eps/46f)*54);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	public IAir getAirBean()
	{
		if(air_obj==null)
		{
			air_obj=new AIR();
		}
		return air_obj;
	}
	public CanAirWindowDisp getAirWindow()
	{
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

	}

	public void  sendSrcCmd(byte [] srcCmd,String cmd,int offset)
	{
		try {
			if(cmd.length()==0||cmd==null||srcCmd==null) {
				return;
			}
			byte[] tem=null;
			int temp=0;
			int i=0;

			try {
				tem=new byte[cmd.getBytes("ISO-8859-1").length];
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem=cmd.getBytes("ISO-8859-1");
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if(tem.length>srcCmd.length-offset)
				temp=srcCmd.length -offset;
			else
				temp=tem.length;

			for(i=0;i<temp;i++)
			{
				srcCmd[i+offset]= tem[i];

			}
			sendCmdToCan(srcCmd, srcCmd.length);
		} catch (Exception e) {
			// TODO: handle exception
			Log.i(TAG, "send err "+e.getMessage());
		}
	}

	/**
	 *
	 * @param srcCmd 所有数据
	 * @param cmd 真实数据字符串
	 * @param offset
	 */
	public synchronized void  sendSrcCmdByCharSet(byte [] srcCmd,String cmd,int offset,String charSet)
	{
		try {
			if(cmd.length()==0||cmd==null||srcCmd==null) {
				return;
			}
			byte[] tem=null;
			int temp=0;
			int i=0;
			//Log.i(TAG, "cmd str "+cmd);
			try {
				tem=new byte[cmd.getBytes(charSet).length];
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				tem=cmd.getBytes(charSet);
			} catch (UnsupportedEncodingException e) {
				//// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if(tem.length>srcCmd.length -offset)
				temp=srcCmd.length -offset;
			else
				temp=tem.length;

			for(i=0;i<temp;i++)
			{
				srcCmd[i+offset]= tem[i];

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

		switch(curMode)
		{
			case AppMode.TUNER:
//		 sendStringCmd("C0020101");
				break;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
//		 sendStringCmd("C0020813");
				break;
			case AppMode.AUX:
//		sendStringCmd("C0080730000000000000");
				break;
			case AppMode.BTA2DP:
				break;
		}
		if(curMode!=AppMode.TUNER
				&&curMode!=AppMode.MUSIC
				&&curMode!=AppMode.VIDEO
				&&curMode!=AppMode.AUX
				&&curMode!=AppMode.BTA2DP ) {
//		sendStringCmd("C0080000000000000000");
		}
	}


	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte[] cmdByte = new byte[7];
		cmdByte[0]=(byte) 0xE1;
		cmdByte[1]=(byte) 0x05;
		cmdByte[2]=0x00;
		cmdByte[3]=0x00;
		cmdByte[4]=0x00;
		cmdByte[5]=0x00;
		cmdByte[6]=0x00;
		switch(v.getId())
		{
			case R.id.air_set_air_off_on:
				if(event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[2]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x80;
				}
				break;
			case R.id.air_set_wind_mode:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x40;
				}
				break;
			case R.id.air_set_auto:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x20;
				}
				break;
			case R.id.air_set_wind_up:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x10;
				}
				break;
			case R.id.air_set_ac:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x02;
				}
				break;
			case R.id.air_set_wind_mode_right:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[2]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[2]=(byte) 0x01;
				}
				break;
			case R.id.air_set_dual:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=(byte) 0x08;
				}
				break;
			case R.id.air_set_back_heat:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=(byte) 0x04;
				}
				break;
			case R.id.air_set_fan_add:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=(byte) 0x02;
				}
				break;
			case R.id.air_set_fan_dec:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=(byte) 0x01;
				}
				break;
			case R.id.air_set_rear_switch:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[4]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[4]=(byte) 0x80;
				}
				break;
			case R.id.air_set_air_off_on_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[4]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[4]=(byte) 0x40;
				}
				break;
			case R.id.air_set_wind_mode_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[4]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[4]=(byte) 0x20;
				}
				break;
			case R.id.air_set_auto_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[4]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[4]=(byte) 0x10;
				}
				break;
			case R.id.air_set_forest:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[4]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[4]=(byte) 0x04;
				}
				break;
			case R.id.air_set_auto_upper_vent:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[4]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[4]=(byte) 0x02;
				}
				break;
			case R.id.air_set_cycle_btn:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[4]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[4]=(byte) 0x01;
				}
				break;
			case R.id.air_set_mode_add:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[5]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[5]=(byte) 0x08;
				}
				break;
			case R.id.air_set_mode_sub:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[5]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[5]=(byte) 0x04;
				}
				break;
			case R.id.air_set_left_t_add:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[5]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[5]=(byte) 0x02;
				}
				break;
			case R.id.air_set_left_t_dec:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[5]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[5]=(byte) 0x01;
				}
				break;
			case R.id.air_set_left_heat:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[6]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[6]=(byte) 0x80;
				}
				break;
			case R.id.air_set_right_heat:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[6]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[6]=(byte) 0x40;
				}
				break;
			case R.id.air_set_fan_add_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[6]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[6]=(byte) 0x20;
				}
				break;
			case R.id.air_set_fan_dec_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[6]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[6]=(byte) 0x10;
				}
				break;
			case R.id.air_set_left_t_add_rear:
			case R.id.air_set_right_t_add_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[6]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[6]=(byte) 0x08;
				}
				break;
			case R.id.air_set_left_t_dec_rear:
			case R.id.air_set_right_t_dec_rear:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[6]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[6]=(byte) 0x04;
				}
				break;
			case R.id.air_set_right_t_add:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[6]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[6]=(byte) 0x02;
				}
				break;
			case R.id.air_set_right_t_dec:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[6]=(byte) 0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[6]=(byte) 0x01;
				}
				break;
		}
		if(event.getAction()!=MotionEvent.ACTION_MOVE) {
			sendCmdToCan(cmdByte,cmdByte.length);
			cmdByte=null;
		}

		return super.callBackOnTouch(v, event);
	}

	ISettingItem item_door_unlock_auto_light=null;
	ISettingItem item_auto_light_sensor=null;
	ISettingItem item_auto_light_time=null;
	ISettingItem item_chose_unlock=null;
	ISettingItem item_zn_unlock=null;
	ISettingItem item_setting_reset=null;
	ISettingItem itemCornerSensitivity = null;
	ISettingItem itemCentreSensor = null;
	ISettingItem itemWiper = null;
	ISettingItem itemAutoBack = null;
	ISettingItem itemAutoUp = null;
	ISettingItem itemParking = null;
	ISettingItem itemEQSetting = null;

	ISettingItem item0x91 = null;
	ISettingItem item0x92 = null;
	ISettingItem item0x93 = null;
	ISettingItem item0x94 = null;
	ISettingItem item0x95 = null;
	ISettingItem item0x96 = null;

	//后座娱乐
	ISettingItem item_rear_entertainment_sys_view=new SettingItem();
	Object[][] obj_0x32={
			{R.string.str_rear_seat_entertainment_sys_interface_enter,R.string.str_rear_seat_entertainment_sys_interface_exit},
			{"83023200","83023201"}
	};
	ISettingItem item_left_power=new SettingItem();
	Object[][] obj_0x33={
			{R.string.close,R.string.open},
			{"83023300","83023301"}
	};
	ISettingItem item_left_speaker_output=new SettingItem();
	Object[][] obj_0x34={
			{R.string.close,R.string.open},
			{"83023400","83023401"}
	};
	ISettingItem item_right_power=new SettingItem();
	Object[][] obj_0x35={
			{R.string.close,R.string.open},
			{"83023500","83023501"}
	};
	ISettingItem item_right_speaker_output=new SettingItem();
	Object[][] obj_0x36={
			{R.string.close,R.string.open},
			{"83023600","83023601"}
	};
	ISettingItem item_auto_turn_on_power=new SettingItem();
	Object[][] obj_0x37={
			{R.string.close,R.string.open},
			{"83023700","83023701"}
	};
	ArrayList<ISettingItem> settingList=null;
	IMenuItem menuSetting =null;
	ArrayList<ISettingItem> rearSeatEntertainment_List=new ArrayList<>();
	IMenuItem menu_rear_seat =new MenuItem();

	String[][] door_unlock_auto_light =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"83020100","83020101" }};

	String[][] auto_light_sensor =
			{{getStr(R.string.raise_nis_level_1),getStr(R.string.raise_nis_level_2)
					,getStr(R.string.raise_nis_level_3),getStr(R.string.raise_nis_level_4)}
					,{"83020201","83020202","83020203" ,"83020204"  }};

	String[][] auto_light_time =
			{{"0 "+getStr(R.string.hw_time_unit_sec),"30 "+getStr(R.string.hw_time_unit_sec)
					,"45 "+getStr(R.string.hw_time_unit_sec),"60 "+getStr(R.string.hw_time_unit_sec)
					,"90 "+getStr(R.string.hw_time_unit_sec),"120 "+getStr(R.string.hw_time_unit_sec)
					,"150 "+getStr(R.string.hw_time_unit_sec),"180 "+getStr(R.string.hw_time_unit_sec)}
					,{"83020300","83020301","83020302" ,"83020303"
					,"83020304","83020305","83020306","83020307"}};

	String[][] chose_unlock =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"83020400","83020401" }};

	String[][] zn_unlock =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"83020500","83020501" }};

	String[][] strParking =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"83020600","83020601" }};

	String[][] setting_reset =
			{{getStr(R.string.hw_gm_no),getStr(R.string.hw_bk_yes)  }
					,{"8302ff00","8302ff01" }};


	private void initSetting() {
		if(item_door_unlock_auto_light==null) {
			item_door_unlock_auto_light=new SettingItem();
			item_auto_light_sensor=new SettingItem();
			item_auto_light_time=new SettingItem();
			item_chose_unlock=new SettingItem();
			item_zn_unlock=new SettingItem();
			itemParking = new SettingItem();
			item_setting_reset=new SettingItem();
			itemCornerSensitivity=new SettingItem();
			itemCentreSensor = new SettingItem();
			itemAutoBack = new SettingItem();
			itemAutoUp = new SettingItem();
			itemWiper = new SettingItem();
			itemEQSetting = new SettingItem();

			item0x91 = new SettingItem();
			item0x92 = new SettingItem();
			item0x93 = new SettingItem();
			item0x94 = new SettingItem();
			item0x95 = new SettingItem();
			item0x96 = new SettingItem();

			settingList=new ArrayList<ISettingItem>();
			menuSetting =new MenuItem();
		}
		item_door_unlock_auto_light.setItemTitle(getStr(R.string.raise_nis_door_unlock_auto_light));
		item_door_unlock_auto_light.setItemDialogStr(door_unlock_auto_light);
		item_door_unlock_auto_light.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		item_auto_light_sensor.setItemTitle(getStr(R.string.raise_nis_auto_light_sensor));
		item_auto_light_sensor.setItemDialogStr(auto_light_sensor);
		item_auto_light_sensor.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		item_auto_light_time.setItemTitle(getStr(R.string.raise_nis_auto_light_time));
		item_auto_light_time.setItemDialogStr(auto_light_time);
		item_auto_light_time.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		item_chose_unlock.setItemTitle(getStr(R.string.raise_nis_chose_unlock));
		item_chose_unlock.setItemDialogStr(chose_unlock);
		item_chose_unlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		item_zn_unlock.setItemTitle(getStr(R.string.raise_nis_zn_unlock));
		item_zn_unlock.setItemDialogStr(zn_unlock);
		item_zn_unlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		itemParking.setItemTitle(getStr(R.string.str_nissan_parking_sensor));
		itemParking.setItemDialogStr(strParking);

		item_setting_reset.setItemTitle(getStr(R.string.raise_nis_setting_reset));
		item_setting_reset.setItemDialogStr(setting_reset);
		item_setting_reset.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

		itemCornerSensitivity.setItemTitle(getStr(R.string.str_nissan_corner_sensor));
		itemCornerSensitivity.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemCornerSensitivity.setShowValue("1");

		itemCentreSensor.setItemTitle(getStr(R.string.str_nissan_centre_sensor));
		itemCentreSensor.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		itemCentreSensor.setShowValue("1");

		itemWiper.setItemTitle(getStr(R.string.SpeedSensingWiperInterval));
		String[][]  strWiper=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
						,{"83020900","83020901" }};
		itemWiper.setItemDialogStr(strWiper);

		itemAutoBack.setItemTitle(getStr(R.string.driver_seat_auto_back_when_exit_car));
		String[][]  strAutoBack =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
						,{"83020A00","83020A01" }};
		itemAutoBack.setItemDialogStr(strAutoBack);

		itemAutoUp.setItemTitle(getStr(R.string.str_inf_up_steer_when_leave));
		String[][]  strAutoUp =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
						,{"83020B00","83020B01" }};
		itemAutoUp.setItemDialogStr(strAutoUp);

		itemEQSetting.setItemTitle(getStr(R.string.str_eq_type));
		String[][] strEQ =
				{{getStr(R.string.bnr_jp_low_type),getStr(R.string.bnr_jp_high_type)  }
						,{"83022F00","83022F01" }};
		itemEQSetting.setItemDialogStr(strEQ);

		item0x91.setItemTitle(getStr(R.string.str_predictive_course));
		String[][] str0x91 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
						,{"83029100","83029101" }};
		item0x91.setItemDialogStr(str0x91);

		item0x92.setItemTitle(getStr(R.string.str_default_front_side));
		String[][] str0x92 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
						,{"83029200","83029201" }};
		item0x92.setItemDialogStr(str0x92);

		item0x93.setItemTitle(getStr(R.string.str_blind_area_reminder));
		String[][] str0x93 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
						,{"83029300","83029301" }};
		item0x93.setItemDialogStr(str0x93);

		item0x94.setItemTitle(getStr(R.string.str_parking_sensor));
		String[][] str0x94 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
						,{"83029400","83029401" }};
		item0x94.setItemDialogStr(str0x94);

		item0x95.setItemTitle(getStr(R.string.str_corner_sensitivity));
		String[][] str0x95 =
				{{getStr(R.string.hw_one_level),getStr(R.string.hw_two_level),
				getStr(R.string.hw_three_level), getStr(R.string.hw_four_level)}
						,{"83029503","83029502","83029501","83029500"  }};
		item0x95.setItemDialogStr(str0x95);

		item0x96.setItemTitle(getStr(R.string.str_corner_sensitivity));
		String[][] str0x96 =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
						,{"83029600","83029601" }};
		item0x96.setItemDialogStr(str0x96);

		item_rear_entertainment_sys_view.setItemTitle(getStr(R.string.str_rear_seat_entertainment_sys_interface));
		item_rear_entertainment_sys_view.setItemDialogObject(obj_0x32);

		item_left_power.setItemTitle(getStr(R.string.str_rear_seat_entertainment_left_dis_power));
		item_left_power.setItemDialogObject(obj_0x33);

		item_left_speaker_output.setItemTitle(getStr(R.string.str_rear_seat_entertainment_left_speaker));
		item_left_speaker_output.setItemDialogObject(obj_0x34);

		item_right_power.setItemTitle(getStr(R.string.str_rear_seat_entertainment_right_dis_power));
		item_right_power.setItemDialogObject(obj_0x35);

		item_right_speaker_output.setItemTitle(getStr(R.string.str_rear_seat_entertainment_right_speaker));
		item_right_speaker_output.setItemDialogObject(obj_0x36);

		item_auto_turn_on_power.setItemTitle(getStr(R.string.str_rear_seat_entertainment_auto_open_power));
		item_auto_turn_on_power.setItemDialogObject(obj_0x37);

		settingList.clear();
		settingList=addToSettingItem(settingList, item_door_unlock_auto_light);
		settingList=addToSettingItem(settingList, item_auto_light_sensor);
		settingList=addToSettingItem(settingList, item_auto_light_time);
		settingList=addToSettingItem(settingList, item_chose_unlock);
		settingList=addToSettingItem(settingList, item_zn_unlock);
		settingList=addToSettingItem(settingList, item_zn_unlock);
		settingList=addToSettingItem(settingList, itemParking);
		settingList=addToSettingItem(settingList, itemCornerSensitivity);
		settingList=addToSettingItem(settingList, itemCentreSensor);
		settingList=addToSettingItem(settingList, itemWiper);
		settingList=addToSettingItem(settingList, itemAutoBack);
		settingList=addToSettingItem(settingList, itemAutoUp);
		settingList=addToSettingItem(settingList, itemEQSetting);
		settingList=addToSettingItem(settingList, item0x91);
		settingList=addToSettingItem(settingList, item0x92);
		settingList=addToSettingItem(settingList, item0x93);
		settingList=addToSettingItem(settingList, item0x94);
		settingList=addToSettingItem(settingList, item0x95);
		settingList=addToSettingItem(settingList, item0x96);
		settingList=addToSettingItem(settingList, item_setting_reset);
		rearSeatEntertainment_List=addToSettingItem(rearSeatEntertainment_List,item_rear_entertainment_sys_view);
		rearSeatEntertainment_List=addToSettingItem(rearSeatEntertainment_List,item_left_power);
		rearSeatEntertainment_List=addToSettingItem(rearSeatEntertainment_List,item_left_speaker_output);
		rearSeatEntertainment_List=addToSettingItem(rearSeatEntertainment_List,item_right_power);
		rearSeatEntertainment_List=addToSettingItem(rearSeatEntertainment_List,item_right_speaker_output);
		rearSeatEntertainment_List=addToSettingItem(rearSeatEntertainment_List,item_auto_turn_on_power);
		menu_rear_seat.setSettingItem(rearSeatEntertainment_List);
		menu_rear_seat.setMenuTitle(getStr(R.string.str_rear_entertainment_sys));
		allMenu=addToMenu(allMenu, menu_rear_seat);
		menuSetting.setMenuTitle(getStr(R.string.raise_hd_set_one));
		menuSetting.setSettingItem(settingList);
		allMenu=addToMenu(allMenu, menuSetting);
	}


	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.raise_nis_setting_reset))) {
			item_setting_reset.setItemIndex(which);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_eq_type))){
			itemEQSetting.setItemIndex(which);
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
		cmdArr[0] = (byte) 0x83;
		cmdArr[1] = 0x02;
		cmdArr[2] = 0x00;
		cmdArr[3] = 0x00;
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_corner_sensor))) {
			showValue = Integer.parseInt(itemCornerSensitivity.getShowValue());
			if (showValue > 1) {
				showValue -=1;
			}
			cmdArr[2] = 0x07;
			cmdArr[3] = 0x02;
			itemCornerSensitivity.setShowValue("" + showValue);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_centre_sensor))) {
			showValue = Integer.parseInt(itemCentreSensor.getShowValue());
			showValue = showValue - 1;
			if (showValue <= -5) {
				showValue = -5;
			}
			cmdArr[2] = 0x08;
			cmdArr[3] = 0x02;
			itemCentreSensor.setShowValue("" + showValue);
		}

		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickRight(iSettingItem);
		int showValue = 0;
		byte cmdArr[] = new byte[4];
		cmdArr[0] = (byte) 0x83;
		cmdArr[1] = 0x02;
		cmdArr[2] = 0x00;
		cmdArr[3] = 0x00;
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_corner_sensor))) {
			showValue = Integer.parseInt(itemCornerSensitivity.getShowValue());
			if (showValue < 4) {
				showValue ++;
			}
			cmdArr[2] = 0x07;
			cmdArr[3] = 0x01;
			itemCornerSensitivity.setShowValue("" + showValue);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_nissan_centre_sensor))) {
			showValue = Integer.parseInt(itemCentreSensor.getShowValue());
			showValue = showValue + 1;
			if (showValue >= 4) {
				showValue = 4;
			}
			cmdArr[2] = 0x08;
			cmdArr[3] = 0x01;
			itemCentreSensor.setShowValue("" + showValue);
		}
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	public ArrayList<IMenuItem> getMenuItemList()
	{
		return allMenu;
	}

	public void sendStringCmd(String str) {
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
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

	ArrayList<ICarInfoItem> myCarInfoList =null;
	public ArrayList<ICarInfoItem> getCarInfoList()
	{
		return myCarInfoList;
	}

	ICarInfoItem item_cont_trip=null;
	ICarInfoItem item_sum_trip=null;
	ICarInfoItem item_instant_oil=null;
	private void ReadCarMsg(byte[] pData, int size) {
		if(myCarInfoList==null)
		{
			myCarInfoList=new ArrayList<ICarInfoItem>();
			item_cont_trip=new CarInfoItem();
			item_sum_trip=new CarInfoItem();
			item_instant_oil=new CarInfoItem();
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

			float cont_trip=Util.get2byteToInt(pData[8], pData[7])*0.1f;
			item_cont_trip.setTitle(getStr(R.string.lefttrip));
			item_cont_trip.setValue(Util.floatCutOne(cont_trip)+unit_cont_trip);
			if((int)cont_trip==0xFFFF)
			{
				item_cont_trip.setValue("_._");
			}else
			{
				if(!myCarInfoList.contains(item_cont_trip)) {
					myCarInfoList.add(item_cont_trip);
				}
			}

			float sum_trip=Util.get4byteToInt(pData[6], pData[5], pData[4], pData[3]) ;
			item_sum_trip.setTitle(getStr(R.string.hw_jac_sum_mile));
			item_sum_trip.setValue(Util.floatCutOne(sum_trip)+unit_sum_trip);
			if((int)sum_trip==0xFFFFFFFF)
			{
				item_sum_trip.setValue("_._");
			}else {
				if(!myCarInfoList.contains(item_sum_trip)) {
					myCarInfoList.add(item_sum_trip);
				}
			}

		}

		if(pData[0]==(byte)0x29) {
			String unit_oil=" L/100km";
			if(Util.getData(pData[2], 0, 1)==1) {
				unit_oil=" km/L";
			}else if(Util.getData(pData[2], 0, 1)==2) {
				unit_oil=" L/100km";
			}else {
				unit_oil=" mpg";
			}

			float sum_trip=Util.get2byteToInt(pData[6], pData[5])*0.1f;
			item_instant_oil.setTitle(getStr(R.string.instantoil));
			item_instant_oil.setValue(Util.floatCutOne(sum_trip)+unit_oil);
			if((int)sum_trip==0xFFFF)
			{
				item_instant_oil.setValue("_._");
			}else {
				if(!myCarInfoList.contains(item_instant_oil)) {
					myCarInfoList.add(item_instant_oil);
				}
			}
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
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

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);

		if(canActivity == null){
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		if (imageID == R.drawable.can_eq) {
			canActivity.switchFragment(UIEQFragment.class.getName());
		}
		if(imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
	}

	Time time = null;
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		time=new Time();
		time.setToNow();
		if( time.second%5==0){
			sendCarType();

			if(itemEQSetting != null){
				if(itemEQSetting.getItemIndex() == 0){
					sendStringCmd("83022F00");
				}else {
					sendStringCmd("83022F01");
				}
			}

		}
	}

	private void sendCarType(){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_INFINITI_Q70_IMPORT
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_INFINITI_Q70_IMPORT_H){
			sendStringCmd("EE025801");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_INFINITI_11FX37){
			sendStringCmd("EE025802");
		} else {
			sendStringCmd("EE025800");
		}
	}

	public CanAirWindowDisp getAirWindow_rear() {
		if (mAirView_rear == null) {
			mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
					air_obj_rear);
		}
		return mAirView_rear;
	}

	public IAir getAirBean_rear(){
		if (air_obj_rear == null) {
			air_obj_rear = new AIR();
		}
		return air_obj_rear;
	}

	@Override
	public void deal360() {
		sendStringCmd("C70101");
		handle360Video(true);
	}
}
