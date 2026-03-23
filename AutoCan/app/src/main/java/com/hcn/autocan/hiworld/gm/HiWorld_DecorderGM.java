package com.hcn.autocan.hiworld.gm;

import static android.carsource.McuConstant.K_BACKLIGHT;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;

import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.onstar.OnStarFragment;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.honda.RAISE_Honda_CompassFragment;
import com.hcn.common.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanOnstarWindow;
import com.hcn.autocan.View.CanOnstarWindow.IcloseOnStart;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.onstar.OnStar;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

import android.content.Context;
import android.os.Message;
import android.os.PowerManager;
import android.sourceservice.ExtAudioMuxer;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

/**
 * @author lhr
 *2018-07-16
 */
public class HiWorld_DecorderGM  extends CanDataBaseDecorder{

	private String TAG=MyContants.TAG+"HW_GM->";
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
	private FrontRadarWindow mFrontRadarView = null;
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private IAir air_obj;
	private IAir air_obj_rear;
	private CanBusData_HW_GM mCanbusData=null;
	private Context context;
	private OnStar onStar;
	private int lastMode=0;   //默认FM

	ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();
	int[][] GM_Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_air, R.string. main_carAir },
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_gps_n, R.string.bnr_jp_cmp_status},
	};

	int[][] GM_Menu_Copac = {
			{R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_setting, R.string.main_canset },
			{R.drawable.can_gps_n, R.string.bnr_jp_cmp_status},
	};

	int[][] GM_Menu_no_onstar = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_air, R.string. main_carAir },
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_gps_n, R.string.bnr_jp_cmp_status},
	};

	int [][] GM_Menu_onstar = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_air, R.string. main_carAir },
			{R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_gps_n, R.string.bnr_jp_cmp_status},
			{R.drawable.can_onstar,R.string.main_onstar}
	};
	int [] AIR_INVISIBLE_ID= {
//			R.id.air_set_air_off_on,
//			R.id.air_set_fornt_heat,
//			R.id.air_set_back_heat,
//			R.id.air_set_left_heat,
//			R.id.air_set_right_heat
			R.id.air_set_wind_down,
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_ac_rear,
			R.id.air_set_dual_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_back_heat_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_back_heat,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_ac_max
	};
	int [] AIR_VISIBLE_ID= {
			R.id.air_set_front,
			R.id.air_set_rear,
			R.id.air_set_wind_mode,
			R.id.air_set_sync_rear,
			R.id.air_set_wind_palle_rear,
			R.id.air_set_wind_down_rear,
			R.id.air_set_wind_pall_down_rear,
			R.id.air_set_air_lock_rear,
			R.id.air_set_wind_mode_rear,
			R.id.air_set_max_front,
	};
	int [] AIR_VISIBLE_ID_Port= {
			R.id.air_set_front,
			R.id.air_set_rear,
			R.id.air_set_wind_mode,
			R.id.air_set_air_lock_rear,
			R.id.air_set_fornt_heat,
	};

	int [] INVISIBLE_ID_REAR= {
			R.id.air_set_ac_rear,
			R.id.air_set_dual_rear,
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_back_heat_rear,
			R.id.air_set_auto_rear,
	};
	int[] AIR_VISIBLE_ID_REGAL = { R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind, R.id.air_set_wind_up, R.id.air_set_wind_mode,
			R.id.air_set_wind_palle, R.id.air_set_wind_down ,R.id.air_set_mode_sub,R.id.air_set_mode_add};
	int[] AIR_INVISIBLE_ID_REGAL = {
			R.id.air_set_ac_max, R.id.air_set_cycle_auto };

	int[] AIR_VISIBLE_ID_09LACROSSE = { R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind, R.id.air_set_wind_up, R.id.air_set_wind_mode,
			R.id.air_set_wind_palle, R.id.air_set_wind_down ,R.id.air_set_mode_sub,R.id.air_set_mode_add,
			R.id.air_set_left_heat,R.id.air_set_right_heat };
	int[] AIR_INVISIBLE_ID_09LACROSSE = {
			R.id.air_set_ac_max, R.id.air_set_cycle_auto };

	int[] AIR_VISIBLE_ID_CRUZE_AT = { R.id.air_set_wind_palle,
			R.id.air_set_wind_down, R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down, };
	int[] AIR_INVISIBLE_ID_CRUZE_AT = { R.id.air_set_wind_mode,
			R.id.air_set_ac_max, R.id.air_set_dual, R.id.air_set_wind_up,
			R.id.air_set_dual, R.id.air_set_cycle_auto };

	int[] AIR_VISIBLE_ID_CRUZE_MT = {
			R.id.air_set_wind_palle, R.id.air_set_wind_down,
			R.id.air_set_wind_pall_down, R.id.air_set_wind_up_down,
			R.id.air_set_fornt_heat, R.id.air_set_back_heat };

	int[] AIR_INVISIBLE_ID_CRUZE_MT = { R.id.air_set_wind_mode,
			R.id.air_set_auto, R.id.air_set_ac_max, R.id.air_set_dual,
			R.id.air_set_air_off_on, R.id.air_set_left_chair_wind,
			R.id.air_set_left_heat, R.id.air_set_right_heat,
			R.id.air_set_right_chair_wind, R.id.air_set_wind_up,
			R.id.air_set_cycle_auto };

	int[] AIR_VISIBLE_ID_MALIBU_AT = {
			R.id.air_set_wind_palle, R.id.air_set_wind_down,
			R.id.air_set_wind_pall_down, R.id.air_set_wind_up_down,
			R.id.air_set_fornt_heat, R.id.air_set_back_heat };
	int[] AIR_INVISIBLE_ID_MALIBU_AT = { R.id.air_set_wind_mode,
			R.id.air_set_ac_max, R.id.air_set_dual, R.id.air_set_air_off_on,
			R.id.air_set_right_heat, R.id.air_set_left_heat,
			R.id.air_set_cycle_auto, R.id.air_set_wind_up };

	int[] AIR_VISIBLE_ID_MALIBU_ULTIMATE = { R.id.air_set_wind_palle,
			R.id.air_set_wind_down, R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down };
	int[] AIR_INVISIBLE_ID_MALIBU_ULTIMATE = { R.id.air_set_wind_mode,
			R.id.air_set_ac_max, R.id.air_set_air_off_on, R.id.air_set_wind_up,
			R.id.air_set_cycle_auto };

	int[] AIR_VISIBLE_ID_CADILLAC = { R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind, };
	int[] AIR_INVISIBLE_ID_CADILLAC = { R.id.air_set_ac_max,
			R.id.air_set_wind_down, R.id.air_set_wind_palle,
			R.id.air_set_wind_up, R.id.air_set_cycle_auto };

	int[] AIR_VISIBLE_ID_SINGZONE = {
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_down,
	};

	int[] AIR_INVISIBLE_ID_SINGZONE = {
			R.id.air_set_wind_up,
			R.id.air_set_ac_max,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_dual,
			R.id.air_set_ac,
			R.id.air_set_air_off_on,
	};

	public HiWorld_DecorderGM(Context mContext) {
		super(mContext);

		mCanbusData = (CanBusData_HW_GM) getCanbusData();

		air_obj = new AIR();
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_14REGAL) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_REGAL);
			air_obj.setVisibleID(AIR_VISIBLE_ID_REGAL);
		}else if( CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_09LACROSSE ) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_09LACROSSE);
			air_obj.setVisibleID(AIR_VISIBLE_ID_09LACROSSE);
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_16CRUZE_AT) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_CRUZE_AT);
			air_obj.setVisibleID(AIR_VISIBLE_ID_CRUZE_AT);
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_16CRUZE_MT
				|| CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_MT) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_CRUZE_MT);
			air_obj.setVisibleID(AIR_VISIBLE_ID_CRUZE_MT);
		} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_SRX
				|| CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_ATS
				|| CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_XTS) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_CADILLAC);
			air_obj.setVisibleID(AIR_VISIBLE_ID_CADILLAC);
		} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_AT) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_MALIBU_AT);
			air_obj.setVisibleID(AIR_VISIBLE_ID_MALIBU_AT);
		} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_ULTIMATE) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_MALIBU_ULTIMATE);
			air_obj.setVisibleID(AIR_VISIBLE_ID_MALIBU_ULTIMATE);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_MALIBU_SINGLEZONE){
			air_obj.setVisibleID(AIR_VISIBLE_ID_SINGZONE);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_SINGZONE);
		}else {
			if (Util.isPort()){
				air_obj.setVisibleID(AIR_VISIBLE_ID_Port);
			}else {
				air_obj.setVisibleID(AIR_VISIBLE_ID);
			}
				air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		}

		air_obj_rear = new AIR();
		air_obj_rear.setInvisibleID_REAR(INVISIBLE_ID_REAR);

		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
		mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);

		mRadarVedioView.SetRadarDisplay(0, true);

		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);
		mOnstarWindow = new CanOnstarWindow(R.layout.gmonstar_layout, this);
		context = CanApp.GetInstance().getApplicationContext();

		front_left_tpms = new TPMS(context);
		front_right_tpms = new TPMS(context);
		rear_left_tpms = new TPMS(context);
		rear_right_tpms = new TPMS(context);
		bk_tpms = new TPMS(context);
		onStar = new OnStar();
		InitSetting();

		CanOnstarWindow.setCloseStartLis(new IcloseOnStart() {
			@Override
			public void closeOnStart() {
				// TODO Auto-generated method stub
				//退出安吉星拨号界面
				Log.i(TAG, "close on star");
				byte[] sendData = new byte[4];
				sendData[0] = 0x02;
				sendData[1] = (byte) 0xBA;
				sendData[2] = 0x08;
				sendData[3] = 0x00;
				sendCmdToCan(sendData, 4);
				changeMode();
			}
		});
		new Thread(myRunnable).start();
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte[] panelData = new byte[4];
		panelData[0] = 0x02;
		panelData[1] = 0x2A;
		panelData[2] = 0x00;
		panelData[3] = 0x00;

		byte[]requestData = new byte[5];
		requestData[0] = 0x03;
		requestData[1] = 0x60;
		requestData[2] = 0x05;
		requestData[3] = 0x01;
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_22_present_EQUINOX) {
			panelData[2] = 0x01;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_ANGK) {
			panelData[2] = 0x05;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_17GL8) {
			panelData[2] = 0x07;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_14GL8) {
			panelData[2] = 0x08;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_JUNY_GL8) {
			panelData[2] = 0x02;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_OHTERS
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_20GL6) {
			panelData[2] = 0x00;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_MRB) {
			panelData[2] = 0x06;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_20GL8) {
			panelData[2] = 0x09;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_OPEL_10_MerivaB) {
			panelData[2] = 0x0B;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GMC_14_20_Yukon_High
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_22_present_EQUINOX_High){
			panelData[2] = 0x10;
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_14REGAL) {
			panelData[2] = 0x00;
		} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_09LACROSSE) {
			panelData[2] = 0x02;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_16CRUZE_AT
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_16CRUZE_MT) {
			panelData[2] = 0x00;
		} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_SRX) {
			panelData[2] = 0x15;
		} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_ATS) {
			panelData[2] = 0x2B;
		} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_XTS) {
			panelData[2] = 0x2C;
		} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_AT) {
			panelData[2] = 0x28;
		} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_ULTIMATE) {
			panelData[2] = 0x29;
		} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_MT) {
			panelData[2] = 0x2A;
		} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_MALIBU_SINGLEZONE){
			panelData[2] = 0x2D;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_14_18_Colorado){
			panelData[2] = 0x30;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_10_17_Terrain_Auto){
			panelData[2] = 0x31;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_10_15_Camaro_Manul){
			panelData[2] = 0x32;
		}
		sendCmdToCan(panelData, 4);

		//车身信息请求
		requestData[4] = 0x32;
		sendCmdToCan(requestData, 5);

		//空调设置信息请求
		requestData[4] = 0x35;
		sendCmdToCan(requestData, 5);

		//冲撞/检测系统设置请求
		requestData[4] = 0x45;
		sendCmdToCan(requestData, 5);

		//舒适性方便性设置信息请求
		requestData[4] = 0x55;
		sendCmdToCan(requestData, 5);

		//门锁信息请求
		requestData[4] = 0x65;
		sendCmdToCan(requestData, 5);

		//仪表设置信息请求
		requestData[4] = 0x75;
		sendCmdToCan(requestData, 5);

		//运动模式设置请求
		requestData[4] = (byte) 0x85;
		sendCmdToCan(requestData, 5);

		//版本号请求
		requestData[4] = (byte) 0xF0;
		sendCmdToCan(requestData, 5);
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_12_Copac){
			return GM_Menu_Copac;
		}
		return GM_Menu;
	}
	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanBusData_HW_GM();
		}
		return mCanbusData;
	}

// String old_data_air="";
// String old_data_door="";
// String old_car_info="";
// String old_pannel="";
// String old_knob="";
	/**
	 *
	 * @param real
	 * @param temp
	 * @return  不一致返回true。
	 *                      一致 返回false。
	 */
	public boolean checkDiff(byte[] real,byte[]temp)
	{
		if(real==null||temp==null) {
			return true;
		}

		try {
			// 第三个数据开始才是真实数据内容。
			for(int i=2;i<real[0]+2;i++)
			{
				if(real[i]!=temp[i])
				{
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
	private byte [] airArr=null;
	private byte [] carinfoArr=null;
	private byte [] pannelArr=null;
	private byte [] knobArr=null;
	private byte [] setting_air=null;
	private byte [] setting_crash=null;
	private byte [] setting_door=null;
	private byte [] setting_tele=null;
	private byte [] setting_sprot=null;
	private byte [] setting_meter=null;
	private byte [] setting_light=null;
	private byte [] radar_arr=null;
	private byte [] tpms_arr=null;
	private byte [] version_arr=null;



	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub

		switch(pData[1])
		{
			case 0x11:
				if(!checkDiff(pData,carinfoArr))
				{
					return false;
				}
				carinfoArr=pData;
				ReadCarInfo( pData,  size);
				break;
			case 0x13:
				readMileageInfo(pData, size);
				break;
			case 0x21://面板按键
				if(!checkDiff(pData,pannelArr))
				{
					return false;
				}
				pannelArr=pData;
				release_type=2;
				if((pData[3] & 0xff) == 1){
					panelClick(pData[2] & 0xFF);
					press_type=2;
				}else{
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				break;
			case 0x22:
				if(!checkDiff(pData,knobArr))
				{
					return false;
				}
				knobArr=pData;
				ReadKnob(pData, size);
				break;
			case 0x31:
				if(!checkDiff(pData,airArr))
				{
					return false;
				}
				airArr=pData;

				int tempData = (Util.getData(pData[2],5,5) <<3) | (Util.getData(pData[3],1,1) <<2) | Util.getData(pData[3],0,0);

				if(old_rear_air_data_temp!=Util.get3byteToInt(pData[10],pData[11],pData[12])
						|| tempData != old_rear_air_data_temp_other) {
					ReadAirInfo_rear(pData, size);
					old_rear_air_data_temp=Util.get3byteToInt(pData[10],pData[11], pData[12]);
					old_rear_air_data_temp_other = tempData;
				}else{
					ReadAirInfo(pData, size);
				}

				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case 0x32:
				readCarMsg(pData,size);
				break;
			case 0x34:
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_12_Copac){
					readCarMsgCopac0x34(pData,size);
				}else {
					readCarMsg0x34(pData,size);
				}
				break;
			case 0x12:
				ReadDoorInfo(pData, size);
				readVehInfo2(pData,size);
				break;
			case 0x41:
				if(!checkDiff(pData,radar_arr))
				{
					return false;
				}
				radar_arr=pData;
				ReadRadarInfo(pData, size);
				break;
			case (byte) 0xF0:
				if(!checkDiff(pData,version_arr))
				{
					return false;
				}
				version_arr=pData;
				updateVersionInfo(mCanbusData,pData, size);
				break;
			case 0x35:
				if(!checkDiff(pData,setting_air))
				{
					return false;
				}
				setting_air=pData;
				ReadAirSysSetting(pData, size);
				break;
			case 0x65:
				if(!checkDiff(pData,setting_door))
				{
					return false;
				}
				setting_door=pData;
				ReadDoorSetting(pData, size);
				break;
			case 0x66:
				if(!checkDiff(pData,setting_tele))
				{
					return false;
				}
				setting_tele=pData;
				ReadTeleCtrl(pData, size);
				break;
			case 0x67:
				if(!checkDiff(pData,setting_light))
				{
					return false;
				}
				setting_light=pData;
				ReadLightSetting(pData, size);
				break;
			case 0x45:
			case 0x46:
				ReadMonitorSetting(pData, size);
				break;
			case 0x55:
			case 0x56:
				ReadConvenienSetting(pData, size);
				break;
			case (byte) 0x85:
				if(!checkDiff(pData,setting_sprot))
				{
					return false;
				}
				setting_sprot=pData;
				ReadSportSetting(pData, size);
				break;
			case 0x68:
				//不带胎压 则不处理。
//			if(Util.getData(pData[2], 7, 7)==0)
//				return false;
//
				if(!checkDiff(pData,tpms_arr))
				{
					return false;
				}
				tpms_arr=pData;
				ReadTpmsInfo(pData, size);
				break;
			case 0x69:
				ReadCompassInfo(pData, size);
				break;
			case (byte) 0xB1:
				//安吉星状态信息
				if (ExtAudioMuxer.ExtAudioAvailable) {
					ReadOnStarStatus(pData, size);
				}
				break;
			case (byte) 0xB2:
				//安吉星电话信息
				if (ExtAudioMuxer.ExtAudioAvailable) {
					ReadOnStarPhoneInfo(pData, size);
				}
				break;
			case (byte) 0xB3:
				//安吉星警告信息
				if (ExtAudioMuxer.ExtAudioAvailable) {
					ReadOnStarWarnInfo(pData, size);
				}
				break;
			case (byte) 0xBD:
				//安吉星本机号码
				if (ExtAudioMuxer.ExtAudioAvailable) {
					ReadPrivateNum(pData, size);
				}
				break;
			case (byte) 0xC2:

				//蓝牙配对密码
				ReadBtPairNum(pData, size);
				break;
			case (byte) 0xC3:
				//蓝牙电话名称
				ReadBtPhoneName(pData, size);
				break;
			case (byte) 0xB4:
				//安吉星接收的号码
				if (ExtAudioMuxer.ExtAudioAvailable) {
					ReadOnStarRecNum(pData, size);
				}
				break;
			case 0x75:
				if (!checkDiff(pData, setting_meter)) {
					return false;
				}
				setting_meter = pData;
				ReadMerterCtrl(pData, size);
				break;
		}

		return false;
	}

	private void ReadCompassInfo(byte[] pData, int size) {
		mCanbusData.mCompassState = (short) Util.getData(pData[2], 6);
		mCanbusData.mCompassArea = (short) Util.getData(pData[2], 0, 3);
		mCanbusData.mCompassAngle = (float) ((pData[3] & 0xFF) * 1.5);
		NotifyUI(mCanbusData, (pData[0] & 0xFF));
	}

	ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<ICarInfoItem>();
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		// TODO Auto-generated method stub
		return myCarInfoList;
	}

	ICarInfoItem itemInstantOil = new CarInfoItem();
	ICarInfoItem itemLeftTrip = new CarInfoItem();
	ICarInfoItem itemTotalMile = new CarInfoItem();
	ICarInfoItem itemAverageOil1 = new CarInfoItem();
	ICarInfoItem itemSubtotalTrip1 = new CarInfoItem();
	ICarInfoItem itemAverageOil2 = new CarInfoItem();
	ICarInfoItem itemSubtotalTrip2 = new CarInfoItem();
	ICarInfoItem itemAverageOil3 = new CarInfoItem();
	ICarInfoItem itemSubtotalTrip3 = new CarInfoItem();

	private void readCarMsgCopac0x34(byte[] pData,int size){

		int unitOil = Util.getData(pData[24],0,1);
		String strOil = "";
		if(unitOil == 0){
			strOil = " mpg";
		}else if(unitOil == 1){
			strOil = " km/L";
		}else if(unitOil == 2){
			strOil = " L/100km";
		}else {
			strOil = " L/H";
		}

		int unitMile = Util.getData(pData[24],2);
		String strMile = "";
		if(unitMile == 0){
			strMile = " km";
		}else if(unitMile == 1){
			strMile = " mile";
		}

		itemLeftTrip.setTitle(getStr(R.string.lefttrip));
		if(Util.get2byteToInt(pData[4],pData[5]) == 0xffff){
			itemLeftTrip.setValue("--");
		}else {
			itemLeftTrip.setValue(Util.get2byteToInt(pData[4],pData[5]) + strMile);
		}
		if(!myCarInfoList.contains(itemLeftTrip)){
			myCarInfoList.add(itemLeftTrip);
		}

		itemAverageOil1.setTitle(getStr(R.string.avrageoil) + " 1");
		if(Util.get2byteToInt(pData[9], pData[10] ) == 0xffff){
			itemAverageOil1.setValue("--");
		}else {
			itemAverageOil1.setValue(String.format("%.1f",Util.get2byteToInt(pData[9], pData[10] ) * 0.1f) + strOil);
		}
		if(!myCarInfoList.contains(itemAverageOil1)){
			myCarInfoList.add(itemAverageOil1);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}
	private void readCarMsg0x34(byte[] pData,int size){

		int unitOil = Util.getData(pData[24],0,1);
		String strOil = "";
		if(unitOil == 0){
			strOil = " mpg";
		}else if(unitOil == 1){
			strOil = " km/L";
		}else if(unitOil == 2){
			strOil = " L/100km";
		}else {
			strOil = " L/H";
		}

		int unitMile = Util.getData(pData[24],2);
		String strMile = "";
		if(unitMile == 0){
			strMile = " km";
		}else if(unitMile == 1){
			strMile = " mile";
		}

		itemInstantOil.setTitle(getStr(R.string.InstantConsum));
		if(Util.get2byteToInt(pData[2],pData[3]) == 0xffff){
			itemInstantOil.setValue("--");
		}else {
			itemInstantOil.setValue(((float)(Util.get2byteToInt(pData[2],pData[3])*0.1)) + strOil);
		}
		if(!myCarInfoList.contains(itemInstantOil)){
			myCarInfoList.add(itemInstantOil);
		}

		itemLeftTrip.setTitle(getStr(R.string.lefttrip));
		if(Util.get2byteToInt(pData[4],pData[5]) == 0xffff){
			itemLeftTrip.setValue("--");
		}else {
			itemLeftTrip.setValue(Util.get2byteToInt(pData[4],pData[5]) + strMile);
		}
		if(!myCarInfoList.contains(itemLeftTrip)){
			myCarInfoList.add(itemLeftTrip);
		}

		itemTotalMile.setTitle(getStr(R.string.raise_total_trip));
		if(Util.get3byteToInt(pData[6], pData[7] ,pData[8]) == 0xffffff){
			itemTotalMile.setValue("--");
		}else {
			itemTotalMile.setValue(String.format("%.1f",Util.get3byteToInt(pData[6], pData[7] ,pData[8]) * 0.1f) + strMile);
		}
		if(!myCarInfoList.contains(itemTotalMile)){
			myCarInfoList.add(itemTotalMile);
		}

		itemAverageOil1.setTitle(getStr(R.string.avrageoil) + " 1");
		if(Util.get2byteToInt(pData[9], pData[10] ) == 0xffff){
			itemAverageOil1.setValue("--");
		}else {
			itemAverageOil1.setValue(String.format("%.1f",Util.get2byteToInt(pData[9], pData[10] ) * 0.1f) + strOil);
		}
		if(!myCarInfoList.contains(itemAverageOil1)){
			myCarInfoList.add(itemAverageOil1);
		}

		itemSubtotalTrip1.setTitle(getStr(R.string.subtotal_trip) + " 1");
		if(Util.get3byteToInt(pData[11], pData[12], pData[13]) == 0xffffff){
			itemSubtotalTrip1.setValue("--");
		}else {
			itemSubtotalTrip1.setValue(String.format("%.1f",Util.get3byteToInt(pData[11], pData[12], pData[13]) * 0.1f) + strMile);
		}
		if(!myCarInfoList.contains(itemSubtotalTrip1)){
			myCarInfoList.add(itemSubtotalTrip1);
		}

		itemAverageOil2.setTitle(getStr(R.string.avrageoil) + " 2");
		if(Util.get2byteToInt(pData[14], pData[15] ) == 0xffff){
			itemAverageOil2.setValue("--");
		}else {
			itemAverageOil2.setValue(String.format("%.1f",Util.get2byteToInt(pData[14], pData[15] ) * 0.1f) + strOil);
		}
		if(!myCarInfoList.contains(itemAverageOil2)){
			myCarInfoList.add(itemAverageOil2);
		}

		itemSubtotalTrip2.setTitle(getStr(R.string.subtotal_trip) + " 2");
		if(Util.get3byteToInt(pData[16], pData[17], pData[18]) == 0xffffff){
			itemSubtotalTrip2.setValue("--");
		}else {
			itemSubtotalTrip2.setValue(String.format("%.1f",Util.get3byteToInt(pData[16], pData[17], pData[18]) * 0.1f) + strMile);
		}
		if(!myCarInfoList.contains(itemSubtotalTrip2)){
			myCarInfoList.add(itemSubtotalTrip2);
		}

		itemAverageOil3.setTitle(getStr(R.string.avrageoil) + " 3");
		if(Util.get2byteToInt(pData[19], pData[20] ) == 0xffff){
			itemAverageOil3.setValue("--");
		}else {
			itemAverageOil3.setValue(String.format("%.1f",Util.get2byteToInt(pData[19], pData[20] ) * 0.1f) + strOil);
		}
		if(!myCarInfoList.contains(itemAverageOil3)){
			myCarInfoList.add(itemAverageOil3);
		}

		itemSubtotalTrip3.setTitle(getStr(R.string.subtotal_trip) + " 3");
		if(Util.get3byteToInt(pData[21], pData[22], pData[23]) == 0xffffff){
			itemSubtotalTrip3.setValue("--");
		}else {
			itemSubtotalTrip3.setValue(String.format("%.1f",Util.get3byteToInt(pData[21], pData[22], pData[23]) * 0.1f) + strMile);
		}
		if(!myCarInfoList.contains(itemSubtotalTrip3)){
			myCarInfoList.add(itemSubtotalTrip3);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	ICarInfoItem itemHandBrake = new CarInfoItem();
	ICarInfoItem itemFootBrake = new CarInfoItem();
	ICarInfoItem itemGear = new CarInfoItem();
	ICarInfoItem itemEngineSpeed = new CarInfoItem();
	ICarInfoItem itemCarSpeed = new CarInfoItem();
	ICarInfoItem itemVoltage = new CarInfoItem();
	ICarInfoItem itemThrottleDoor = new CarInfoItem();
	ICarInfoItem itemOilValue = new CarInfoItem();
	ICarInfoItem itemCoolant = new CarInfoItem();
	ICarInfoItem itemHydraulics = new CarInfoItem();
	ICarInfoItem itemPressure = new CarInfoItem();
	ICarInfoItem itemResiDualOil = new CarInfoItem();
	private void readCarMsg(byte[] pData, int size){
		itemFootBrake.setTitle(getStr(R.string.brake_status));
		if(Util.getData(pData[2],1) == 1){
			itemFootBrake.setValue(getStr(R.string.str_brake_on));
		}else {
			itemFootBrake.setValue(getStr(R.string.str_foot_brake_release));
		}
		if(!myCarInfoList.contains(itemFootBrake)){
			myCarInfoList.add(itemFootBrake);
		}

		itemHandBrake.setTitle(getStr(R.string.bnr_gs_hand_state));
		if(Util.getData(pData[2],1) == 1){
			itemHandBrake.setValue(getStr(R.string.str_handbrake_on));
		}else {
			itemHandBrake.setValue(getStr(R.string.str_handbrake_release));
		}
		if(!myCarInfoList.contains(itemHandBrake)){
			myCarInfoList.add(itemHandBrake);
		}

		itemGear.setTitle(getStr(R.string.jeep_gearinfo));
		if( (pData[3] & 0xff) == 0x00){
			itemGear.setValue("--");
		}else if( (pData[3] & 0xff) == 0x01){
			itemGear.setValue("P");
		}else if( (pData[3] & 0xff) == 0x02){
			itemGear.setValue("N");
		}else if( (pData[3] & 0xff) == 0x03){
			itemGear.setValue("R");
		}else if( (pData[3] & 0xff) == 0x04){
			itemGear.setValue("D");
		}else if( (pData[3] & 0xff) == 0x05){
			itemGear.setValue("S");
		}
		if(!myCarInfoList.contains(itemGear)){
			myCarInfoList.add(itemGear);
		}

		itemEngineSpeed.setTitle(getStr(R.string.hw_haval_rotation));
		if(Util.get2byteToInt(pData[4],pData[5]) == 0xffff){
			itemEngineSpeed.setValue("--");
		}else {
			itemEngineSpeed.setValue(Util.get2byteToInt(pData[4],pData[5]) + " r/min");
		}
		if(!myCarInfoList.contains(itemEngineSpeed)){
			myCarInfoList.add(itemEngineSpeed);
		}

		itemCarSpeed.setTitle(getStr(R.string.hw_cq_speed));
		if(Util.get2byteToInt(pData[6],pData[7]) == 0xffff){
			itemCarSpeed.setValue("--");
		}else {
			itemCarSpeed.setValue(Util.get2byteToInt(pData[6],pData[7]) + " km/h");
		}
		if(!myCarInfoList.contains(itemCarSpeed)){
			myCarInfoList.add(itemCarSpeed);
		}

		itemVoltage.setTitle(getStr(R.string.battery));
		itemVoltage.setValue( (pData[8] & 0xff) + " V");
		if(!myCarInfoList.contains(itemVoltage)){
			myCarInfoList.add(itemVoltage);
		}

		itemThrottleDoor.setTitle(getStr(R.string.str_throttle_position));
		if((pData[9] & 0xff) == 0xff){
			itemThrottleDoor.setValue("--");
		}else {
			itemThrottleDoor.setValue((pData[9] & 0xff) + " %");
		}
		if(!myCarInfoList.contains(itemThrottleDoor)){
			myCarInfoList.add(itemThrottleDoor);
		}

		itemOilValue.setTitle(getStr(R.string.residualoil));
		itemOilValue.setValue( (pData[10] & 0xff) + "L");
		if(!myCarInfoList.contains(itemOilValue)){
			myCarInfoList.add(itemOilValue);
		}

		itemCoolant.setTitle(getStr(R.string.hw_haval_liquid_temp));
		itemCoolant.setValue( (pData[11] & 0xff) - 40 + getStr(R.string.Centigrade) );
		if(!myCarInfoList.contains(itemCoolant)){
			myCarInfoList.add(itemCoolant);
		}

		itemHydraulics.setTitle(getStr(R.string.hw_chAn_oil_press));
		if(Util.get2byteToInt(pData[12],pData[13]) == 0xffff){
			itemHydraulics.setValue("--");
		}else {
			itemHydraulics.setValue(Util.get2byteToInt(pData[12],pData[13]) + " KPa");
		}
		if(!myCarInfoList.contains(itemHydraulics)){
			myCarInfoList.add(itemHydraulics);
		}

		itemPressure.setTitle(getStr(R.string.atmosphere_pressure));
		itemPressure.setValue((pData[14] & 0xff) + " Pa");
		if(!myCarInfoList.contains(itemPressure)){
			myCarInfoList.add(itemPressure);
		}

		itemResiDualOil.setTitle(getStr(R.string.left_oil_percent_tag));
		itemResiDualOil.setValue((pData[15] & 0xff) + " %");
		if(!myCarInfoList.contains(itemResiDualOil)){
			myCarInfoList.add(itemResiDualOil);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	ICarInfoItem itemAverageSpeed = new CarInfoItem();
	ICarInfoItem itemDriveTimeHour = new CarInfoItem();
	ICarInfoItem itemDriveTimeMin = new CarInfoItem();

	private void readMileageInfo(byte[] pData,int size){
		itemAverageSpeed.setTitle(getStr(R.string.raise_average_speed));
		if( (pData[6] & 0xff) == 0xff && (pData[7] & 0xff) == 0xff ){
			itemAverageSpeed.setValue("--");
		}else {
			itemAverageSpeed.setValue(String.format("%.1f", (Util.get2byteToInt(pData[6], pData[7]) * 0.1f)) + "km/h");
		}
		if(!myCarInfoList.contains(itemAverageSpeed)){
			myCarInfoList.add(itemAverageSpeed);
		}

		itemDriveTimeHour.setTitle(getStr(R.string.drivingtime)+"-"+getStr(R.string.str_H_time));
		if( (pData[13] & 0xff) == 0xff && (pData[14] & 0xff) == 0xff){
			itemDriveTimeHour.setValue("--");
		}else {
			itemDriveTimeHour.setValue( String.format("%.1f",Util.get2byteToInt(pData[13],pData[14])*0.1f) + " Hour");
		}
		if(!myCarInfoList.contains(itemDriveTimeHour)){
			myCarInfoList.add(itemDriveTimeHour);
		}

		itemDriveTimeMin.setTitle(getStr(R.string.drivingtime)+"-"+getStr(R.string.str_M_time));
		if( (pData[15] & 0xff) == 0xff){
			itemDriveTimeMin.setValue("--");
		}else {
			itemDriveTimeMin.setValue( (pData[15] & 0xff) + " Min");
		}
		if(!myCarInfoList.contains(itemDriveTimeMin)){
			myCarInfoList.add(itemDriveTimeMin);
		}


		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadKnob(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[2])
		{
			case 0x01:
				if(pData[3]<0)
				{
					// mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
					//   PerformSWCKey(CallbackConstant.OpandoraKeyIndex.KEY_VOL_DEC);

					goToOffset(256-pData[3]&0xff,OpandoraKeyIndex.KEY_VOL_DEC);
				}else if(pData[3]>0)
				{
					// mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
					// PerformSWCKey(CallbackConstant.OpandoraKeyIndex.KEY_VOL_ADD);
					goToOffset(pData[3]&0xff,OpandoraKeyIndex.KEY_VOL_ADD);
				}

				break;
			case 0x02:
			case 0x03:
				if (pData[3] < 0) {
					goToOffset(256-pData[3]&0xff,  OpandoraKeyIndex.KEY_SEEK_DOWN);
				} else if (pData[3] > 0) {
					goToOffset(pData[3]&0xff,  OpandoraKeyIndex.KEY_SEEK_UP);
				}
				break;
		}
	}

	@Override
	public void goToOffset(int counter,int keyCode) {
//		Log.i(TAG, "deal offset "+counter);
//		Log.i(TAG, "deal code  "+keyCode);
		for(int i=0;i<counter;i++)
		{
			PerformSWCKey(keyCode);
		}
	}

	/**
	 * @param pData
	 * @param size
	 */

	private int currentPanelKey=0;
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x07:
				//0 普通收音。1内置收音。
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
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
			case 0x12:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x13:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
				break;
			case 0x14:
				Util.startFileManager(mServiceContext);
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x17:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x18:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x19:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
				break;
			case 0x1A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
				break;
			case 0x1B: //up left
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x1C: //up right
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x1D: //down left
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				break;
			case 0x1E://down right
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				break;
			case 0x1f:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x20:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x21:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x22:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x23:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x24:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x25:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x26:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x27:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x28:
				//长安挂断。短按接听。
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
//            	 currentPanelKey=0x28;
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x29:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x2A: //ok 鍵映射為暂停和播放
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x2B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x2C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x2D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			//19英朗
			case 0x30://BT
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x33:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x34:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x35:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x39:
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x3B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x42:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x4B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x5F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			default:
				break;
		}
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadAirSysSetting(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(Util.getData(pData[2], 7, 7)==1)
		{
			item_auto_wind_mode.setVisible(true);
		}else
		{
			item_auto_wind_mode.setVisible(false);
		}
		if(Util.getData(pData[2], 6,6)==1)
		{
			item_air_mode.setVisible(true);
		}else
		{
			item_air_mode.setVisible(false);
		}
		if(Util.getData(pData[2], 5,5)==1)
		{
			item_air_quality_sensor.setVisible(true);
		}else
		{
			item_air_quality_sensor.setVisible(false);
		}
		if(Util.getData(pData[2], 4,4)==1)
		{
			item_auto_zone_ctrl_temp.setVisible(true);
		}else
		{
			item_auto_zone_ctrl_temp.setVisible(false);
		}
		if(Util.getData(pData[2], 3,3)==1)
		{
			hw_gm_chair_auto_wind.setVisible(true);
		}else
		{
			hw_gm_chair_auto_wind.setVisible(false);
		}
		if(Util.getData(pData[2], 2,2)==1)
		{
			hw_gm_chair_auto_heat.setVisible(true);
		}else
		{
			hw_gm_chair_auto_heat.setVisible(false);
		}
		if(Util.getData(pData[2], 1,1)==1)
		{
			hw_gm_remote_chair_auto_wind.setVisible(true);
		}else
		{
			hw_gm_remote_chair_auto_wind.setVisible(false);
		}
		if(Util.getData(pData[2], 0,0)==1)
		{
			hw_gm_remote_chair_auto_heat.setVisible(true);
		}else
		{
			hw_gm_remote_chair_auto_heat.setVisible(false);
		}
		if(Util.getData(pData[3], 7,7)==1)
		{
			hw_gm_rear_zone_temp_set.setVisible(true);
		}else
		{
			hw_gm_rear_zone_temp_set.setVisible(false);
		}
		if(Util.getData(pData[3], 6,6)==1)
		{
			hw_gm_front_win_auto_dis_fog.setVisible(true);
		}else
		{
			hw_gm_front_win_auto_dis_fog.setVisible(false);
		}
		if(Util.getData(pData[3], 5,5)==1)
		{
			hw_gm_rear_win_auto_dis_fog.setVisible(true);
		}else
		{
			hw_gm_rear_win_auto_dis_fog.setVisible(false);
		}
		if(Util.getData(pData[3], 4,4)==1)
		{
			hw_gm_remote_boot_air.setVisible(true);
		}else
		{
			hw_gm_remote_boot_air.setVisible(false);
		}
		if(Util.getData(pData[3], 3,3)==1)
		{
			hw_gm_air_quality_sensor_2.setVisible(true);
		}else
		{
			hw_gm_air_quality_sensor_2.setVisible(false);
		}
		if(Util.getData(pData[3], 2,2)==1)
		{
			hw_gm_longd_chair_auto_heat_1.setVisible(true);
		}else
		{
			hw_gm_longd_chair_auto_heat_1.setVisible(false);
		}
		if(Util.getData(pData[3],1,1) == 1){
			item_air_conditioning_anion.setVisible(true);
		}else {
			item_air_conditioning_anion.setVisible(false);
		}

		if(Util.getData(pData[4], 6, 7)!=3) {
			item_auto_wind_mode.setItemIndex(Util.getData(pData[4], 6, 7));
		}

		if(Util.getData(pData[4], 4, 5)!=3) {
			item_air_mode.setItemIndex(Util.getData(pData[4], 4, 5));
		}

		if(Util.getData(pData[4], 2, 3)!=3) {
			item_air_quality_sensor.setItemIndex(Util.getData(pData[4], 2, 3));
		}

		if(Util.getData(pData[4], 0, 1)!=3) {
			item_auto_zone_ctrl_temp.setItemIndex(Util.getData(pData[4], 0, 1));
		}

		hw_gm_chair_auto_wind.setItemIndex(Util.getData(pData[5], 7, 7));
		hw_gm_chair_auto_heat.setItemIndex(Util.getData(pData[5], 6, 6));
		hw_gm_remote_chair_auto_wind.setItemIndex(Util.getData(pData[5], 5, 5));
		hw_gm_remote_chair_auto_heat.setItemIndex(Util.getData(pData[5], 4, 4));

		if(Util.getData(pData[5], 2, 3)!=3) {
			hw_gm_rear_zone_temp_set.setItemIndex(Util.getData(pData[5], 2, 3));
		}

		hw_gm_front_win_auto_dis_fog.setItemIndex(Util.getData(pData[5], 1, 1));
		hw_gm_rear_win_auto_dis_fog.setItemIndex(Util.getData(pData[5], 0, 0));

		hw_gm_remote_boot_air.setItemIndex(Util.getData(pData[6], 7, 7));

		if(Util.getData(pData[6], 5, 6)!=3) {
			hw_gm_air_quality_sensor_2.setItemIndex(Util.getData(pData[6], 5, 6));
		}

		item_air_conditioning_anion.setItemIndex(Util.getData(pData[6],2,2));

		if(Util.getData(pData[2], 2, 2)==0){
			if (Util.getData(pData[6], 3, 3)==0){
				hw_gm_longd_chair_auto_heat_1.setItemIndex(0);
			}else {
				hw_gm_longd_chair_auto_heat_1.setItemIndex(2);
			}
		}else {
			hw_gm_longd_chair_auto_heat_1.setItemIndex(1);
		}
		initAirSysSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadMerterCtrl(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(Util.getData(pData[2], 7, 7)==1)
		{
			item_meter_eco.setVisible(true);
		}else
		{
			item_meter_eco.setVisible(false);
		}
		if(Util.getData(pData[2],6, 6)==1)
		{
			item_meter_navi.setVisible(true);
		}else
		{
			item_meter_navi.setVisible(false);
		}
		if(Util.getData(pData[2],5, 5)==1)
		{
			item_meter_speed.setVisible(true);
		}else
		{
			item_meter_speed.setVisible(false);
		}

		if(Util.getData(pData[2],4) == 1){
			item_meter_smallMile.setVisible(true);
		}else {
			item_meter_smallMile.setVisible(false);
		}
		item_meter_eco.setItemIndex(Util.getData(pData[3], 7, 7));
		item_meter_navi.setItemIndex(Util.getData(pData[3], 6, 6));
		item_meter_speed.setItemIndex(Util.getData(pData[3], 5, 5));

		initMeterSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	ISettingItem item_private_language=new SettingItem();
	ISettingItem item_private_reset=new SettingItem();
	ArrayList<ISettingItem> privateList=new ArrayList<ISettingItem>();
	IMenuItem menuPrivate=new MenuItem();
	String[][] private_reset = {{""},{"029A0201" }};
	String[][] private_language =
			{{getStr(R.string.hw_gm_private_lang_eng),getStr(R.string.hw_gm_private_lang_ch),
					getStr(R.string.hw_gm_private_lang_ger),getStr(R.string.hw_gm_private_lang_ita),
					getStr(R.string.hw_gm_private_lang_fr),getStr(R.string.hw_gm_private_lang_swe),
					getStr(R.string.hw_gm_private_lang_sp),getStr(R.string.hw_gm_private_lang_dut),
					getStr(R.string.hw_gm_private_lang_por),getStr(R.string.hw_gm_private_lang_jp),
					getStr(R.string.hw_gm_private_lang_nor),getStr(R.string.hw_gm_private_lang_fin),
					getStr(R.string.hw_gm_private_lang_dan),getStr(R.string.hw_gm_private_lang_gre),
					getStr(R.string.hw_gm_private_lang_arb),getStr(R.string.hw_gm_private_lang_tur),
					getStr(R.string.hw_gm_private_lang_kor),getStr(R.string.hw_gm_private_lang_rua),
					getStr(R.string.hw_gm_private_lang_tha),getStr(R.string.hw_gm_private_lang_rom),getStr(R.string.hw_gm_private_lang_pol)}
					,{"029A0101","029A0102","029A0103","029A0104","029A0105","029A0106","029A0107","029A0108",
					"029A0109","029A010A","029A010B","029A010C","029A010D","029A010E","029A010F","029A0110",
					"029A0111","029A0112","029A0113","029A0114","029A0115"}};

	private void initPrivateSetting()
	{

		item_private_reset.setItemTitle(getStr(R.string.hw_gm_private_reset));
		item_private_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
		item_private_reset.setItemDialogStr(private_reset);

		item_private_language.setItemTitle(getStr(R.string.hw_gm_private_language));
		item_private_language.setItemIndex(1);//默认中文
		item_private_language.setItemDialogStr(private_language);


		privateList=addToSettingItem(privateList, item_private_reset);
		privateList=addToSettingItem(privateList, item_private_language);

		menuPrivate.setMenuTitle(getStr(R.string.hw_gm_private_set));
		menuPrivate.setSettingItem(privateList);
		allMenu=addToMenu(allMenu, menuPrivate);
	}

	ISettingItem item_meter_eco=new SettingItem();
	ISettingItem item_meter_navi=new SettingItem();
	ISettingItem item_meter_speed=new SettingItem();
	ISettingItem item_meter_smallMile = new SettingItem();
	ArrayList<ISettingItem> meterList=new ArrayList<ISettingItem>();
	IMenuItem menuMeter=new MenuItem();
	String[][] meter_eco =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"027A0100","027A0101"}};
	String[][] meter_navi =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"027A0200","027A0201"}};
	String[][] meter_speed =
			{{getStr(R.string.hw_gm_meter_speed_part),getStr(R.string.hw_gm_meter_speed_all)}
					,{"027A0300","027A0301"}};

	String[][] meter_smallMile =
			{{getStr(R.string.str_to_switch),getStr(R.string.Peugeot_Clear)}
					,{"06AA55027A04007F","06AA55027A040180"}};

	private void initMeterSetting(){
		// TODO Auto-generated method stub
		item_meter_eco.setItemTitle(getStr(R.string.hw_gm_meter_eco));
		item_meter_eco.setItemDialogStr(meter_eco);

		item_meter_navi.setItemTitle(getStr(R.string.hw_gm_meter_navi));
		item_meter_navi.setItemDialogStr(meter_navi);

		item_meter_speed.setItemTitle(getStr(R.string.hw_gm_meter_speed));
		item_meter_speed.setItemDialogStr(meter_speed);

		item_meter_smallMile.setItemTitle(getStr(R.string.str_small_mileage));
		item_meter_smallMile.setItemDialogStr(meter_smallMile);

		meterList.clear();
		meterList=addToSettingItem(meterList, item_meter_eco);
		meterList=addToSettingItem(meterList, item_meter_navi);
		meterList=addToSettingItem(meterList, item_meter_speed);
		meterList=addToSettingItem(meterList, item_meter_smallMile);

		menuMeter.setMenuTitle(getStr(R.string.hw_gm_meter_disp));
		menuMeter.setSettingItem(meterList);
		allMenu=addToMenu(allMenu, menuMeter);
	}


	ISettingItem item_auto_wind_mode=new SettingItem();
	ISettingItem item_air_mode=new SettingItem();
	ISettingItem item_air_quality_sensor=new SettingItem();
	ISettingItem item_air_conditioning_anion = new SettingItem();
	ISettingItem item_auto_zone_ctrl_temp=new SettingItem();
	ISettingItem hw_gm_chair_auto_wind  =new SettingItem();
	ISettingItem hw_gm_chair_auto_heat  =new SettingItem();
	ISettingItem hw_gm_remote_chair_auto_wind  =new SettingItem();
	ISettingItem hw_gm_remote_chair_auto_heat  =new SettingItem();
	ISettingItem hw_gm_rear_zone_temp_set  =new SettingItem();
	ISettingItem hw_gm_front_win_auto_dis_fog  =new SettingItem();
	ISettingItem hw_gm_rear_win_auto_dis_fog  =new SettingItem();
	ISettingItem hw_gm_remote_boot_air  =new SettingItem();
	ISettingItem hw_gm_air_quality_sensor_2  =new SettingItem();
	ISettingItem hw_gm_longd_chair_auto_heat_1  =new SettingItem();


	ArrayList<ISettingItem> airSysList=new ArrayList<ISettingItem>();
	IMenuItem menuAirSysMenu=new MenuItem();
	String[][] auto_wind_mode =
			{{getStr(R.string.hw_gm_low),getStr(R.string.hw_gm_mid),getStr(R.string.hw_gm_high)}
					,{"023A0100","023A0101","023A0102"}};
	String[][] air_mode =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),getStr(R.string.hw_gm_last_set)}
					,{"023A0200","023A0201","023A0202"}};
	String[][] air_quality_sensor =
			{{getStr(R.string.hw_gm_low_sensibility),getStr(R.string.hw_gm_high_sensibility),getStr(R.string.hw_gm_close)}
					,{"023A0300","023A0301","023A0302"}};
	String[][] auto_zone_ctrl_temp =
			{{getStr(R.string.hw_gm_ty_set),getStr(R.string.hw_gm_fq_set),getStr(R.string.hw_gm_last_set)}
					,{"023A0400","023A0401","023A0402"}};
	String[][] air_conditioning_anion =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"023A0F00","023A0F01" }};
	String[][] chair_auto_wind =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"023A0500","023A0501" }};
	String[][] chair_auto_heat =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"023A0600","023A0601" }};
	String[][] remote_chair_auto_wind =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"023A0700","023A0701" }};
	String[][] remote_chair_auto_heat =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"023A0800","023A0801" }};
	String[][] rear_zone_temp_set =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_same_front),getStr(R.string.hw_gm_last_set)}
					,{"023A0900","023A0901","023A0902"}};
	String[][] front_win_auto_dis_fog =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"023A0A00","023A0A01"}};
	String[][] rear_win_auto_dis_fog =
			{{getStr(R.string.hw_gm_mannual),getStr(R.string.hw_gm_auto)}
					,{"023A0B00","023A0B01"}};
	String[][] remote_boot_air =
			{{getStr(R.string.hw_gm_mannual),getStr(R.string.hw_gm_auto)}
					,{"023A0C00","023A0C01"}};
	String[][] longd_chair_auto_heat_1 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_driver_passenger),getStr(R.string.hw_gm_driver)}
					,{"023A0E00","023A0E01","023A0E02"}};
	String[][] air_quality_sensor_2 =
			{{getStr(R.string.hw_gm_low_sensibility),getStr(R.string.hw_gm_high_sensibility),getStr(R.string.hw_gm_close)}
					,{"023A0D00","023A0D01","023A0D02"}};

	String[][] air_negative_ion =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"023A0F00","023A0F01"}};
	private void initAirSysSetting() {
		// TODO Auto-generated method stub
		item_auto_wind_mode.setItemTitle(getStr(R.string.hw_gm_auto_wind_mode));
		item_auto_wind_mode.setItemDialogStr(auto_wind_mode);

		item_air_mode.setItemTitle(getStr(R.string.hw_gm_air_mode));
		item_air_mode.setItemDialogStr(air_mode);

		item_air_quality_sensor.setItemTitle(getStr(R.string.hw_gm_air_quality_sensor));
		item_air_quality_sensor.setItemDialogStr(air_quality_sensor);

		item_auto_zone_ctrl_temp.setItemTitle(getStr(R.string.hw_gm_auto_zone_ctrl_temp));
		item_auto_zone_ctrl_temp.setItemDialogStr(auto_zone_ctrl_temp);

		item_air_conditioning_anion.setItemTitle(getStr(R.string.hw_gm_air_conditioning_anion));
		item_air_conditioning_anion.setItemDialogStr(air_conditioning_anion);

		hw_gm_chair_auto_wind.setItemTitle(getStr(R.string.hw_gm_chair_auto_wind));
		hw_gm_chair_auto_wind.setItemDialogStr(chair_auto_wind);

		hw_gm_chair_auto_heat.setItemTitle(getStr(R.string.hw_gm_chair_auto_heat));
		hw_gm_chair_auto_heat.setItemDialogStr(chair_auto_heat);

		hw_gm_remote_chair_auto_wind.setItemTitle(getStr(R.string.hw_gm_remote_chair_auto_wind));
		hw_gm_remote_chair_auto_wind.setItemDialogStr(remote_chair_auto_wind);

		hw_gm_remote_chair_auto_heat.setItemTitle(getStr(R.string.hw_gm_remote_chair_auto_heat));
		hw_gm_remote_chair_auto_heat.setItemDialogStr(remote_chair_auto_heat);

		hw_gm_rear_zone_temp_set.setItemTitle(getStr(R.string.hw_gm_rear_zone_temp_set));
		hw_gm_rear_zone_temp_set.setItemDialogStr(rear_zone_temp_set);

		hw_gm_front_win_auto_dis_fog.setItemTitle(getStr(R.string.hw_gm_front_win_auto_dis_fog));
		hw_gm_front_win_auto_dis_fog.setItemDialogStr(front_win_auto_dis_fog);

		hw_gm_rear_win_auto_dis_fog.setItemTitle(getStr(R.string.hw_gm_rear_win_auto_dis_fog));
		hw_gm_rear_win_auto_dis_fog.setItemDialogStr(rear_win_auto_dis_fog);

		hw_gm_remote_boot_air.setItemTitle(getStr(R.string.hw_gm_remote_boot_air));
		hw_gm_remote_boot_air.setItemDialogStr(remote_boot_air);

		hw_gm_air_quality_sensor_2.setItemTitle(getStr(R.string.hw_gm_air_quality_sensor_2));
		hw_gm_air_quality_sensor_2.setItemDialogStr(air_quality_sensor_2);

		hw_gm_longd_chair_auto_heat_1.setItemTitle(getStr(R.string.hw_gm_longd_chair_auto_heat_1 ));
		hw_gm_longd_chair_auto_heat_1.setItemDialogStr(longd_chair_auto_heat_1);

		airSysList.clear();
		airSysList=addToSettingItem(airSysList, item_auto_wind_mode);
		airSysList=addToSettingItem(airSysList, item_air_mode);
		airSysList=addToSettingItem(airSysList, item_air_quality_sensor);
		airSysList=addToSettingItem(airSysList, item_auto_zone_ctrl_temp);
		airSysList=addToSettingItem(airSysList, hw_gm_chair_auto_wind);
		airSysList=addToSettingItem(airSysList, hw_gm_chair_auto_heat);
		airSysList=addToSettingItem(airSysList, hw_gm_remote_chair_auto_wind);
		airSysList=addToSettingItem(airSysList, hw_gm_remote_chair_auto_heat);
		airSysList=addToSettingItem(airSysList, hw_gm_rear_zone_temp_set);
		airSysList=addToSettingItem(airSysList, hw_gm_front_win_auto_dis_fog);
		airSysList=addToSettingItem(airSysList, hw_gm_rear_win_auto_dis_fog);
		airSysList=addToSettingItem(airSysList, hw_gm_remote_boot_air);
		airSysList=addToSettingItem(airSysList, hw_gm_air_quality_sensor_2);
		airSysList=addToSettingItem(airSysList, hw_gm_longd_chair_auto_heat_1);
		airSysList=addToSettingItem(airSysList, item_air_conditioning_anion);

		menuAirSysMenu.setMenuTitle(getStr(R.string.hw_gm_air_sys_set));
		menuAirSysMenu.setSettingItem(airSysList);
		allMenu=addToMenu(allMenu, menuAirSysMenu);
	}

	@Override
	public void handleSWCPress(int keycode) {
		// TODO Auto-generated method stub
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
				//remain
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x04: //语音键 复用接电话
				if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}else if(BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}
				break;
			case 0x05:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE
						||BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x07:
				//remain
				mCurrentSWCKeyCode = 0;
				break;
			case 0x08://上一曲，菜单左
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09://下一曲，菜单右
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0A://短按为mode，长按为菜单
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			default:
				mCurrentSWCKeyCode = 0;
				break;
		}
	}

	@Override
	public void handleSWCRelease(int keycode) {

		if(mCurrentSWCKeyCode == 0
				||this.press_type!=release_type){
			return;
		}

		if(!mbSWCLongPress){
			if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER){
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			} else if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP
					&&CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_GM_20GL6){
				PerformSWCKey(OpandoraKeyIndex.KEY_CALL_ON);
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
			case OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP:// KEY_UICC_VOICE_WAKEUP 键
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP,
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
	 * @param pData
	 * @param size
	 */
	private int old_status_onstar = 0;
	/**
	 * 按下的方控和释放的方控类型 不一致 则return。
	 * 1:为 方控。
	 * 2:为 面板。
	 */
	private int press_type = -1;
	private int release_type = -1;

	private void ReadCarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		onStar.setOnStarFunc(Util.getData(pData[2], 7, 7));
		//	Log.i(TAG, "on star func "+onStar.getOnStarFunc());
		//帶安吉星 且非512版本
		if (onStar.getOnStarFunc() == 1 && (ExtAudioMuxer.ExtAudioAvailable)) {
			GM_Menu = GM_Menu_onstar;
		} else {
			GM_Menu = GM_Menu_no_onstar;
		}
		if(old_status_onstar!=onStar.getOnStarFunc())
		{
			//	Log.i(TAG, "on star func is diff  refresh ");
			mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
			NotifyUI(mCanbusData, pData[1]);
		}
		old_status_onstar=onStar.getOnStarFunc();
		//方控
		release_type=1;
		if((pData[5] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData[4] & 0xFF);
		}else{
			handleSWCRelease(mCurrentSWCKeyCode);
		}

		//显示亮度
		int illuminPWM = pData[7]&0xff;
		if(illuminPWM >= 0 && illuminPWM <= 100) {
			handleCanIlluminPWM(illuminPWM);
		}
		//方向盘转角
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_19YingLang){
			readAngle19Yinglang(pData);
		}else {
			readAngleInfo(pData[8], pData[9]);
		}

	}
	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 */
	private void readAngleInfo(byte high, byte low) {
		int eps = 0;
		int direction = 0;
		short tmpdata = (short) (((high& 0xFF)<<8) + (low & 0xFF));
//		short tmpdata = 100;
		//Log.e(TAG, "tmpdata:"+tmpdata);
		if (tmpdata > 0) {
			direction = -1;
			eps = (int) ((tmpdata * 54.0) / 540);
		} else {
			direction = 1;
			eps = (int) ((-tmpdata * 54.0) / 540);
		}

		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	private void readAngle19Yinglang(byte[] pData){
		int direction;
		int eps = Util.get2byteToInt(pData[8],pData[9]);
		if(Util.getData(pData[8],7) == 0){
			direction = -1;//正数 右
			eps/=10;
		}else{
			direction = 1;
			eps = (65536 - eps)/10;
		}
		if(eps > 54){
			eps = 54;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadOnStarRecNum(byte[] pData, int size) {
		// TODO Auto-generated method stub
		String isoString =Util.getStrFromASCII(pData,  size);
		onStar.setOnStarRecNum(isoString);
		//Log.i(TAG, "lhr bt OnStarRecNum  "+onStar.getOnStarRecNum());
		mOnstarWindow.RefreshUpdata();;
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadBtPhoneName(byte[] pData, int size) {

		String isoString =Util.getStrFromASCII(pData,  size);
		onStar.setBtPhoneName(isoString);
		//Log.i(TAG, "lhr bt num  "+onStar.getBtPhoneName());
		mCanbusData.setRefreshType(CanBaseData.CanOnStar);
		NotifyUI(mCanbusData, pData[1]);

	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadBtPairNum(byte[] pData, int size) {
		// TODO Auto-generated method stub
		//String isoString =Util.getStrFromASCII(pData,  size);
		//  onStar.setOnStarPairPWD(isoString);
		// Log.i(TAG, "lhr bt pair pwd  "+onStar.getOnStarPairPWD());
//				mCanbusData.setRefreshType(CanBaseData.CanOnStar);
//				NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadPrivateNum(byte[] pData, int size) {
		// TODO Auto-generated method stub
		String isoString =Util.getStrFromASCII(pData,  size);
		onStar.setOnStarPrivateNum(isoString);
		// Log.i(TAG, "lhr bt pair private  "+onStar.getOnStarPrivateNum());
		mCanbusData.setRefreshType(CanBaseData.CanOnStar);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**安吉星警告信息状态
	 * @param pData
	 * @param size
	 */
	private void ReadOnStarWarnInfo(byte[] pData, int size) {
		int warnFlag=Util.getData(pData[2], 7, 7);
		int warnType=Util.getData(pData[2], 0, 6);
		onStar.setWarnFlag(warnFlag);
		onStar.setWarnType(warnType);
		String warnMsg="";

		switch(onStar.getWarnType())
		{
			case 0x00:
				warnMsg=getStr(R.string.hw_gm_onstar_warninfo_disaster);
				break;
			case 0x01:
				warnMsg=getStr(R.string.hw_gm_onstar_warninfo_amber);
				break;
			case 0x02:
				warnMsg=getStr(R.string.hw_gm_onstar_warninfo_traffic);
				break;
			case 0x03:
				warnMsg=getStr(R.string.hw_gm_onstar_warninfo_weather);
				break;
			case 0x04:
				warnMsg=getStr(R.string.hw_gm_onstar_warninfo_generic);
				break;
			case 0x05:
				warnMsg=getStr(R.string.hw_gm_onstar_warninfo_campaign);
				break;

		}
		if(warnFlag==0)
		{
			warnMsg="";
		}
		//Log.i(TAG, "warn info "+warnMsg);
		onStar.setWarnTypeMsg(warnMsg);
		mCanbusData.setRefreshType(CanBaseData.CanOnStar);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**安吉星通话信息
	 * @param pData
	 * @param size
	 */
	private void ReadOnStarPhoneInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		int hour=Util.get1byteToShort(pData[2]);
		onStar.setHoldingTimeHour(hour);

		int min=Util.get1byteToShort(pData[3]);
		onStar.setHoldingTimeMin(min);

		int second=Util.get1byteToShort(pData[4]);
		onStar.setHoldingTimeSec(second);

		int remindTime=Util.get2byteToInt(pData[5], pData[6]);
		onStar.setRemindTime(remindTime);

		int validityYear=Util.get2byteToInt(pData[7], pData[8]);
		onStar.setValidityYear(validityYear);

		int validityMonth=Util.get1byteToShort(pData[9]);
		onStar.setValidityMonth(validityMonth);

		int validitydDay=Util.get1byteToShort(pData[10]);
		onStar.setValidityDay(validitydDay);


		//发版可屏蔽log
		//	onStar.displayLog(onStar);
		mOnstarWindow.RefreshUpdata();
	}

	/**安吉星状态信息
	 * @param pData
	 * @param size
	 */
	boolean onStarFlag=false;
	private void ReadOnStarStatus(byte[] pData, int size) {
		// TODO Auto-generated method stub
		int onStarStatus=pData[2];
		onStar.setStatus(onStarStatus);
		//Log.i(TAG, "on star status "+onStar.getStatus());

		int onStarCallType=pData[3];
		onStar.setCallType(onStarCallType);
		//Log.i(TAG, "on star onStarCallType "+onStar.getCallType());

		int onStarCallFlag=pData[4];
		onStar.setCallFlag(onStarCallFlag);
		//	Log.i(TAG, "on star onStarCallFlag "+onStar.getCallFlag());

		Log.i(TAG, "on star "+onStar.getOnStarFunc());
		if( onStar.getOnStarFunc()== 1&&
				onStar.getStatus()!=0){
			onStarFlag=true;
			showOnStar();
			mOnstarWindow.RefreshUpdata();
		}

		if(onStar.getStatus()==0
				||onStar.getOnStarFunc()== 0)
		{
			if(onStarFlag)
			{
				Log.i(TAG, "hide onStar");
				hideOnStar();
			}

			onStarFlag=false;
		}

	}

	/**
	 * @param pData
	 * @param size
	 */
	int barTemp;
	private void ReadTpmsInfo(byte[] pData, int size) {
		//左前胎压处理
		tpmsList.clear();
		String pressMsg = "";
		barTemp=Util.get2byteToInt(pData[3], pData[4]);
		front_left_tpms.setPressureStr(barTemp+" bar");

		if(Util.getData(pData[13], 2, 2)==1)
		{
			pressMsg=getStr(R.string.hw_tpms_check);
		}
		if(Util.getData(pData[13], 1, 1)==1)
		{
			pressMsg=pressMsg+'\n'+getStr(R.string.hw_tpms_low);
		}

		if(Util.getData(pData[13], 0, 0)==1)
		{
			pressMsg=pressMsg+'\n'+getStr(R.string.hw_tpms_high);
		}
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		front_left_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(front_left_tpms);
		//Log.i(TAG, "lhr front left");
		//-----------------------------------前右胎------------------------------------------------
		pressMsg = "";
		barTemp=Util.get2byteToInt(pData[5], pData[6]);
		front_right_tpms.setPressureStr(barTemp+" bar");
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		if(Util.getData(pData[14], 2, 2)==1)
		{
			pressMsg=getStr(R.string.hw_tpms_check);
		}
		if(Util.getData(pData[14], 1, 1)==1)
		{
			pressMsg=pressMsg+'\n'+getStr(R.string.hw_tpms_low);
		}

		if(Util.getData(pData[14], 0, 0)==1)
		{
			pressMsg=pressMsg+'\n'+getStr(R.string.hw_tpms_high);
		}

		front_right_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(front_right_tpms);
		//Log.i(TAG, "lhr  front_right_tpms");
		//-------------------------------后左胎----------------------------------------------------
		pressMsg = "";
		barTemp=Util.get2byteToInt(pData[7], pData[8]);
		rear_left_tpms.setPressureStr(barTemp+" bar");
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		if(Util.getData(pData[15], 2, 2)==1)
		{
			pressMsg=getStr(R.string.hw_tpms_check);
		}
		if(Util.getData(pData[15], 1, 1)==1)
		{
			pressMsg=pressMsg+'\n'+getStr(R.string.hw_tpms_low);
		}

		if(Util.getData(pData[15], 0, 0)==1)
		{
			pressMsg=pressMsg+'\n'+getStr(R.string.hw_tpms_high);
		}

		rear_left_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(rear_left_tpms);
		//Log.i(TAG, "lhr  rear_left_tpms");

		//--------------------------------后右胎---------------------------------------------------
		pressMsg = "";
		barTemp=Util.get2byteToInt(pData[9], pData[10]);
		rear_right_tpms.setPressureStr(barTemp+" bar");
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		if(Util.getData(pData[16], 2, 2)==1)
		{
			pressMsg=getStr(R.string.hw_tpms_check);
		}
		if(Util.getData(pData[16], 1, 1)==1)
		{
			pressMsg=pressMsg+'\n'+getStr(R.string.hw_tpms_low);
		}

		if(Util.getData(pData[16], 0, 0)==1)
		{
			pressMsg=pressMsg+'\n'+getStr(R.string.hw_tpms_high);
		}

		rear_right_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(rear_right_tpms);

		//------------------------------备胎----------------------------
		pressMsg = "";
		barTemp= Util.get2byteToInt(pData[11], pData[12]);
		bk_tpms.setPressureStr(barTemp+" bar");
		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
		bk_tpms.setTyrePressMsg(pressMsg);

		tpmsList.add(bk_tpms);
		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);

	}


	/**
	 * @param pData
	 * @param size
	 */
	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		//	Log.i(TAG, "radar mRadarView ");
		mRadarVedioView.mRearLeft = getRadarLevelFormDis(pData[2]);
		mRadarVedioView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
		mRadarVedioView.mRearMidRight =getRadarLevelFormDis(pData[4]);
		mRadarVedioView.mRearRight =getRadarLevelFormDis(pData[5]);
		mFrontRadarView.mRearLeft = getRadarLevelFormDis(pData[2]);
		mFrontRadarView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
		mFrontRadarView.mRearMidRight =getRadarLevelFormDis(pData[4]);
		mFrontRadarView.mRearRight =getRadarLevelFormDis(pData[5]);

		mRadarVedioView.mFrontLeft = getRadarLevelFormDis(pData[6]);
		mRadarVedioView.mFrontMidLeft = getRadarLevelFormDis(pData[7]);
		mRadarVedioView.mFrontMidRight = getRadarLevelFormDis(pData[8]);
		mRadarVedioView.mFrontRight = getRadarLevelFormDis(pData[9]);
		mFrontRadarView.mFrontLeft = getRadarLevelFormDis(pData[6]);
		mFrontRadarView.mFrontMidLeft = getRadarLevelFormDis(pData[7]);
		mFrontRadarView.mFrontMidRight =getRadarLevelFormDis(pData[8]);
		mFrontRadarView.mFrontRight = getRadarLevelFormDis(pData[9]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
		else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}
	}

	//车门数据有变化才刷新
	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size)
	{
		mDoorView.mFront=Util.getData(pData[4],2,2);
		mDoorView.mFrontLeft=Util.getData(pData[4],7,7);
		mDoorView.mFrontRight=Util.getData(pData[4],6,6);
		mDoorView.mRear=Util.getData(pData[4],3,3);
		mDoorView.mRearLeft=Util.getData(pData[4],5,5);
		mDoorView.mRearRight=Util.getData(pData[4],4,4);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0 ) {
			mDoorView.HideMsg();
		} else {
			if(old_door_data!=pData[4]) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data=pData[4];
	}
	ICarInfoItem item_instantoil=new CarInfoItem();
	ICarInfoItem item_battery_alarm=new CarInfoItem();
	ICarInfoItem item_oil_alarm=new CarInfoItem();
	ICarInfoItem item_right_rear_win=new CarInfoItem();
	ICarInfoItem item_left_rear_win=new CarInfoItem();
	ICarInfoItem item_front_left_window=new CarInfoItem();
	ICarInfoItem item_front_right_window=new CarInfoItem();
	private void readVehInfo2(byte[] pData,int size){
		item_instantoil.setTitle(getStr(R.string.instantoil));
		item_instantoil.setValue(Util.getData(pData[5],0,7)+"."+Util.getData(pData[6],0,7)+getStr(R.string.L100km));
		if (!myCarInfoList.contains(item_instantoil)){
			myCarInfoList.add(item_instantoil);
		}
		item_battery_alarm.setTitle(getStr(R.string.str_battery_alarm));
		if (Util.getData(pData[8],7)==1){
			item_battery_alarm.setValue(getStr(R.string.open));
		}else {
			item_battery_alarm.setValue(getStr(R.string.close));
		}
		if (!myCarInfoList.contains(item_battery_alarm)){
			myCarInfoList.add(item_battery_alarm);
		}
		item_oil_alarm.setTitle(getStr(R.string.str_no_oil_alarm));
		if (Util.getData(pData[8],6)==1){
			item_oil_alarm.setValue(getStr(R.string.open));
		}else {
			item_oil_alarm.setValue(getStr(R.string.close));
		}
		if (!myCarInfoList.contains(item_oil_alarm)){
			myCarInfoList.add(item_oil_alarm);
		}
		item_right_rear_win.setTitle(getStr(R.string.str_rear_right_window));
		if (Util.getData(pData[8],3)==1){
			item_right_rear_win.setValue(getStr(R.string.open));
		}else {
			item_right_rear_win.setValue(getStr(R.string.close));
		}
		if (!myCarInfoList.contains(item_right_rear_win)){
			myCarInfoList.add(item_right_rear_win);
		}
		item_left_rear_win.setTitle(getStr(R.string.str_rear_left_window));
		if (Util.getData(pData[8],2)==1){
			item_left_rear_win.setValue(getStr(R.string.open));
		}else {
			item_left_rear_win.setValue(getStr(R.string.close));
		}
		if (!myCarInfoList.contains(item_left_rear_win)){
			myCarInfoList.add(item_left_rear_win);
		}
		item_front_left_window.setTitle(getStr(R.string.str_front_left_window));
		if (Util.getData(pData[8],1)==1){
			item_front_left_window.setValue(getStr(R.string.open));
		}else {
			item_front_left_window.setValue(getStr(R.string.close));
		}
		if (!myCarInfoList.contains(item_front_left_window)){
			myCarInfoList.add(item_front_left_window);
		}
		item_front_right_window.setTitle(getStr(R.string.str_front_right_window));
		if (Util.getData(pData[8],0)==1){
			item_front_right_window.setValue(getStr(R.string.open));
		}else {
			item_front_right_window.setValue(getStr(R.string.close));
		}
		if (!myCarInfoList.contains(item_front_right_window)){
			myCarInfoList.add(item_front_right_window);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData,0);
	}

	private int  old_rear_air_data_temp=0;
	private int  old_rear_air_data_temp_other = 0; //剩余
	private void ReadAirInfo_rear(byte[] pData,int size){
		air_obj_rear.windMode(dealRearWindMode(pData[10]));
		if (pData[10]==0x01){
			air_obj_rear.autoMode(1);
		}else{
			air_obj_rear.autoMode(0);
		}

		air_obj_rear.windLevelMax(8);
		if (pData[11]==0x13)
		{

		}else {
			air_obj_rear.windLevel(pData[11]);
		}
		int tempUnit = Util.getData(pData[4],7);
		if((pData[12]&0xFF) == 0xFE){
			air_obj_rear.setLeftTemp( "LOW");
		}else if((pData[12]&0xFF) == 0xFF){
			air_obj_rear.setLeftTemp( "HI");
		}else{
			if (tempUnit == 0){
				air_obj_rear.setLeftTemp( ""+(pData[12] & 0xFF) * 0.5f+"℃");
			}else {
				air_obj_rear.setLeftTemp( ""+(pData[12] & 0xFF) * 0.5f+"℉");
			}
			if(pData[12]==0)
			{
				air_obj_rear.setLeftTemp("_._");
			}
		}
		air_obj_rear.setRightTemp("REAR");

		air_obj_rear.LockRear(Util.getData(pData[3],1,1));
		air_obj_rear.Sync(Util.getData(pData[3],0,0));
		air_obj_rear.airPower(Util.getData(pData[2],5));

		if ((air_obj_rear.getWind_level()>0 ) &&CanApp.air_show) {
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



	int  old_outdoor_data=0;
	private void ReadAirInfo(byte[] pData, int size)
	{

		air_obj.airDisplay(Util.getData(pData[2],7,7));
		air_obj.airPower(Util.getData(pData[2],6,6));//协议为6位，实际为7位
		air_obj.dual(Util.getData(pData[2],2,3));
		air_obj.AC(Util.getData(pData[2],0,0));
		air_obj.rear(Util.getData(pData[2],5,5)); //后排开关
		air_obj.autoMode(Util.getData(pData[3],3,3));
		if(Util.getData(pData[3],7,7)==0) //副驾驶右边  加热 0/通风  1   加热与通风互斥。
		{
			air_obj.rightChairHeat(Util.getData(pData[4],2,3));
			air_obj.rightChairWind(0);
		}else
		{
			air_obj.rightChairWind(Util.getData(pData[4],2,3));
			air_obj.rightChairHeat(0);
		}

		if(Util.getData(pData[3],6,6)==0) //主驾驶 车左边  加热 0/ 通风  1
		{
			air_obj.leftChairHeat(Util.getData(pData[4],0,1));
			air_obj.leftChairWind(0);
		}else
		{
			air_obj.leftChairWind(Util.getData(pData[4],0,1));
			air_obj.leftChairHeat(0);
		}

		//air_obj.ACMax(Util.getData(pData[3],6,6));
		if(Util.getData(pData[2], 4, 4)==1)
		{
			air_obj.AC(3);
		}

		if(Util.getData(pData[3],4,4)==0)
		{
			air_obj.cycleMode(2);//外
		}else {
			air_obj.cycleMode(1); //内
		}

		if(Util.getData(pData[3],3,3)==1)
		{
			air_obj.cycleMode(3);
		}
		air_obj.setAirQuality(Util.getData(pData[3],5,5));
		air_obj.rearDisFog(Util.getData(pData[4],5,5));
		air_obj.frontDisFog(Util.getData(pData[4],4));
		air_obj.autoDisFog(Util.getData(pData[4],6,6));
		if((pData[6] & 0xff) == 2 ){
			air_obj.windMode(MyContants.WM_MAX_FRONT);
		}else {
			air_obj.windMode(dealWindMode(pData[6]));
		}

		if (pData[6]==0x00){
			air_obj.autoMode(0);
		}
		if (pData[6]==0x01){
			air_obj.autoMode(1);
		}

		air_obj.windLevelMax(8);
		if (pData[7]==0x13)
		{
			air_obj.BigAuto(1);
		}else {
			air_obj.BigAuto(0);
			air_obj.windLevel(pData[7]);
		}

		int tempUnit = Util.getData(pData[4],7);

		if((pData[8]&0xFF) == 0xFE){
			air_obj.setLeftTemp( "LOW");
		}else if((pData[8]&0xFF) == 0xFF){
			air_obj.setLeftTemp( "HI");
		}else{
			if (tempUnit == 0){
				air_obj.setLeftTemp( ""+(pData[8] & 0xFF) * 0.5f+"℃");
			}else {
				air_obj.setLeftTemp( ""+(pData[8] & 0xFF) * 0.5f+"℉");
			}
			if(pData[8]==0)
			{
				air_obj.setLeftTemp("_._");
			}
		}

		if((pData[9]&0xFF) == 0xFE) {
			air_obj.setRightTemp( "LOW");
		}else if((pData[9]&0xFF) == 0xFF){
			air_obj.setRightTemp( "HI");
		}else{
			if (tempUnit == 0){
				air_obj.setRightTemp( ""+(pData[9] & 0xFF) * 0.5f+"℃");
			}else {
				air_obj.setRightTemp( ""+(pData[9] & 0xFF) * 0.5f+"℉");
			}
			if(pData[9]==0)
			{
				air_obj.setRightTemp("_._");
			}
		}

		int outdoorTemp=(int) (Util.get1byteToShort(pData[13])*0.5-40);
		int outdoorData=Util.get1byteToShort(pData[13])+Util.getData(pData[4],7);
		if(outdoorData!=old_outdoor_data)
		{
			if (tempUnit == 0){
				mCanbusData.outdoortemp = String.format("%d", outdoorTemp) + mServiceContext.getString(R.string.Centigrade);
			}else {
				mCanbusData.outdoortemp = String.format("%d", outdoorTemp*9/5+32) + mServiceContext.getString(R.string.Fahrenheit);
			}

			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			old_outdoor_data=outdoorData;
			return;
		}


		if (air_obj.getWind_level()>=0 &&CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}




	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
	                         int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		// TODO Auto-generated method stub

		byte []  title_arr=new byte[16];
		for(int index=0;index<title_arr.length;index++)
		{
			title_arr[index]=(byte) 0x00;
		}
		title_arr[0] = (byte) 0x0E;
		title_arr[1] = (byte) 0x91;
		title_arr[2]=0x0D;
		title_arr[3]=0x01;
		if (MediaInfo.MediaInfo_mTitle.length() > 0) {
			try {
				int len = MediaInfo.MediaInfo_mTitle.getBytes("ISO-8859-1").length;
				byte[] TitleArray = new byte[len];
				if (TitleArray != null) {
					TitleArray = MediaInfo.MediaInfo_mTitle.getBytes("ISO-8859-1");
					if (TitleArray.length > 12) {
						System.arraycopy(TitleArray, 0, title_arr, 4, 12);
					} else {
						System.arraycopy(TitleArray, 0, title_arr, 4, TitleArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		sendCmdToCan(title_arr,title_arr.length);
//		sendSrcCmdByCharSet(title_arr,mTitle,4,"ASCII");
	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte[] pData = new byte[16];
		String sendData = null;
		if(RadioInfoData.RadioInfo_band == 0){
			pData[2] = 0x01;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 1){
			pData[2] = 0x02;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 2){
			pData[2] = 0x03;
			if(RadioInfoData.RadioInfo_Freq >= 10000){
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
			}else{
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		}else if(RadioInfoData.RadioInfo_band == 3){
			pData[2] = 0x04;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
		}else if(RadioInfoData.RadioInfo_band == 4){
			pData[2] = 0x05;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
		}

		pData[0] = 0x0E;
		pData[1] = (byte) 0x91;

		for(int i=0; i<sendData.length(); i++){
			pData[i+3] = (byte) sendData.charAt(i);
		}

		if (mCurMode == AppMode.TUNER) {
			//Log.e(TAG, "send data success");
			sendCmdToCan(pData, pData.length);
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

	ISettingItem item_soprt_engine=new SettingItem();
	ISettingItem item_sport_light=new SettingItem();
	String[][] soprt_engine =
			{{getStr(R.string.hw_gm_nomal_mode),getStr(R.string.hw_gm_sport_mode)}
					,{"028A0100","028A0101"}};
	String[][] sport_light =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"028A0200","028A0201"}};
	ArrayList<ISettingItem> sportList=new ArrayList<ISettingItem>();
	IMenuItem menuSport=new MenuItem();
	public void InitSportSetting()
	{
		item_soprt_engine.setItemTitle(getStr(R.string.hw_gm_soprt_engine));
		item_soprt_engine.setItemDialogStr(soprt_engine);

		item_sport_light.setItemTitle(getStr(R.string.hw_gm_sport_light));
		item_sport_light.setItemDialogStr(sport_light);
		sportList.clear();
		sportList=addToSettingItem(sportList, item_soprt_engine);
		sportList=addToSettingItem(sportList, item_sport_light);

		menuSport.setMenuTitle(getStr(R.string.hw_gm_sport_mode_set));
		menuSport.setSettingItem(sportList);
		allMenu=addToMenu(allMenu, menuSport);
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSportSetting(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(Util.getData(pData[2],7,7)==1)
		{
			item_soprt_engine.setVisible(true);
		}else
		{
			item_soprt_engine.setVisible(false);
		}
		if(Util.getData(pData[2],6,6)==1)
		{
			item_sport_light.setVisible(true);
		}else
		{
			item_sport_light.setVisible(false);
		}
		item_soprt_engine.setItemIndex(Util.getData(pData[3],7,7));
		item_sport_light.setItemIndex(Util.getData(pData[3],6,6));

		InitSportSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	ISettingItem item_driver_ch_move=new SettingItem();
	ISettingItem item_pillar_move=new SettingItem();
	ISettingItem item_mirror_auto_lean=new SettingItem();
	ISettingItem item_mirror_auto_fold=new SettingItem();
	ISettingItem item_driver_personal_set=new SettingItem();
	ISettingItem item_rev_auto_wiper=new SettingItem();
	ISettingItem item_pillar_lean=new SettingItem();
	ISettingItem item_auto_wiper=new SettingItem();
	ISettingItem item_child_seat_warning = new SettingItem();
	ISettingItem item5A0A = new SettingItem();
	ISettingItem item5A0B = new SettingItem();
	ISettingItem item5A0C = new SettingItem();

	String[][] driver_ch_move =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"025A0100","025A0101"}};
	String[][] pillar_move =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_pillar_shrink),getStr(R.string.hw_gm_pillar_up),getStr(R.string.hw_gm_shrink_up)}
					,{"025A0300","025A0301","025A0302","025A0303"}};
	String[][] mirror_auto_lean =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"025A0200","025A0201"}};
	String[][] mirror_auto_fold =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"025A0400","025A0401"}};
	String[][] driver_personal_set =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"025A0500","025A0501"}};
	String[][] rev_auto_wiper =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"025A0600","025A0601"}};
	String[][] pillar_lean =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"025A0700","025A0701"}};
	String[][] auto_wiper =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"025A0800","025A0801"}};
	String[][] child_seat_warning =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"025A0900","025A0901"}};
	String[][] str5A0A =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),"Extended"}
					,{"025A0A00","025A0A01","025A0A02"}};
	String[][] str5A0B =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"025A0B00","025A0B01"}};
	String[][] str5A0C =
			{{getStr(R.string.hw_gm_close),getStr(R.string.HWN_DriverDoor)+"&"+getStr(R.string.HWN_CustomerDoor),getStr(R.string.HWN_DriverDoor),getStr(R.string.HWN_CustomerDoor)}
					,{"025A0C00","025A0C01","025A0C02","025A0C03"}};
	ArrayList<ISettingItem> ConvenienceList=new ArrayList<ISettingItem>();
	IMenuItem menuConvenience=new MenuItem();
	public void InitConvenienSetting()
	{
		item_driver_ch_move.setItemTitle(getStr(R.string.hw_gm_driver_ch_move));
		item_driver_ch_move.setItemDialogStr(driver_ch_move);

		item_pillar_move.setItemTitle(getStr(R.string.hw_gm_pillar_move));
		item_pillar_move.setItemDialogStr(pillar_move);

		item_mirror_auto_lean.setItemTitle(getStr(R.string.hw_gm_mirror_auto_lean));
		item_mirror_auto_lean.setItemDialogStr(mirror_auto_lean);

		item_mirror_auto_fold.setItemTitle(getStr(R.string.hw_gm_mirror_auto_fold));
		item_mirror_auto_fold.setItemDialogStr(mirror_auto_fold);

		item_driver_personal_set.setItemTitle(getStr(R.string.hw_gm_driver_personal_set));
		item_driver_personal_set.setItemDialogStr(driver_personal_set);

		item_rev_auto_wiper.setItemTitle(getStr(R.string.hw_gm_rev_auto_wiper));
		item_rev_auto_wiper.setItemDialogStr(rev_auto_wiper);

		item_pillar_lean.setItemTitle(getStr(R.string.hw_gm_pillar_lean));
		item_pillar_lean.setItemDialogStr(pillar_lean);

		item_auto_wiper.setItemTitle(getStr(R.string.hw_gm_auto_wiper));
		item_auto_wiper.setItemDialogStr(auto_wiper);

		item_child_seat_warning.setItemTitle(getStr(R.string.str_child_seat_tip_rear));
		item_child_seat_warning.setItemDialogStr(child_seat_warning);

		item5A0A.setItemTitle(getStr(R.string.automatic_running_boards));
		item5A0A.setItemDialogStr(str5A0A);

		item5A0B.setItemTitle(getStr(R.string.easy_exit_option));
		item5A0B.setItemDialogStr(str5A0B);

		item5A0C.setItemTitle(getStr(R.string.GMReverseTiltMirror));
		item5A0C.setItemDialogStr(str5A0C);
		ConvenienceList.clear();
		ConvenienceList=addToSettingItem(ConvenienceList, item_driver_ch_move);
		ConvenienceList=addToSettingItem(ConvenienceList, item_pillar_move);
		ConvenienceList=addToSettingItem(ConvenienceList, item_mirror_auto_lean);
		ConvenienceList=addToSettingItem(ConvenienceList, item_mirror_auto_fold);
		ConvenienceList=addToSettingItem(ConvenienceList, item_driver_personal_set);
		ConvenienceList=addToSettingItem(ConvenienceList, item_rev_auto_wiper);
		ConvenienceList=addToSettingItem(ConvenienceList, item_pillar_lean);
		ConvenienceList=addToSettingItem(ConvenienceList, item_auto_wiper);
		ConvenienceList=addToSettingItem(ConvenienceList, item_child_seat_warning);
		ConvenienceList=addToSettingItem(ConvenienceList, item5A0A);
		ConvenienceList=addToSettingItem(ConvenienceList, item5A0B);
		ConvenienceList=addToSettingItem(ConvenienceList, item5A0C);

		menuConvenience.setMenuTitle(getStr(R.string.hw_gm_conv_set));
		menuConvenience.setSettingItem(ConvenienceList);
		allMenu=addToMenu(allMenu, menuConvenience);

	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadConvenienSetting(byte[] pData, int size) {
		// TODO Auto-generated method stub

		if(pData[1]==0x55)
		{
			if(Util.getData(pData[2],7,7)==1)
			{
				item_driver_ch_move.setVisible(true);
			}else
			{
				item_driver_ch_move.setVisible(false);
			}
			if(Util.getData(pData[2],6,6)==1)
			{
				item_pillar_move.setVisible(true);
			}else
			{
				item_pillar_move.setVisible(false);
			}
			if(Util.getData(pData[2],5,5)==1)
			{
				item_mirror_auto_lean.setVisible(true);
			}else
			{
				item_mirror_auto_lean.setVisible(false);
			}
			if(Util.getData(pData[2],4,4)==1)
			{
				item_mirror_auto_fold.setVisible(true);
			}else
			{
				item_mirror_auto_fold.setVisible(false);
			}
			if(Util.getData(pData[2],3,3)==1)
			{
				item_driver_personal_set.setVisible(true);
			}else
			{
				item_driver_personal_set.setVisible(false);
			}
			if(Util.getData(pData[2],2,2)==1)
			{
				item_rev_auto_wiper.setVisible(true);
			}else
			{
				item_rev_auto_wiper.setVisible(false);
			}
			if(Util.getData(pData[2],1,1)==1)
			{
				item_pillar_lean.setVisible(true);
			}else
			{
				item_pillar_lean.setVisible(false);
			}
			item_driver_ch_move.setItemIndex(Util.getData(pData[3],7,7));
			item_pillar_move.setItemIndex(Util.getData(pData[3],5,6));
			item_mirror_auto_lean.setItemIndex(Util.getData(pData[3],4,4));
			item_mirror_auto_fold.setItemIndex(Util.getData(pData[3],3,3));
			item_driver_personal_set.setItemIndex(Util.getData(pData[3],2,2));
			item_rev_auto_wiper.setItemIndex(Util.getData(pData[3],1,1));
			item_pillar_lean.setItemIndex(Util.getData(pData[3],0,0));
		}

		if(pData[1]==0x56)
		{
			if(Util.getData(pData[2],7,7)==1)
			{
				item_auto_wiper.setVisible(true);
			}else
			{
				item_auto_wiper.setVisible(false);
			}
			item_auto_wiper.setItemIndex(Util.getData(pData[3],7,7));

			if(Util.getData(pData[2],6,6) == 1 ){
				item_child_seat_warning.setVisible(true);
			}else {
				item_child_seat_warning.setVisible(false);
			}
			item_child_seat_warning.setItemIndex(Util.getData(pData[3],6,6));

			if (Util.getData(pData[2],5) == 1){
				item5A0A.setVisible(true);
			}else {
				item5A0A.setVisible(false);
			}
			item5A0A.setItemIndex(Util.getData(pData[3],3,4));

			if (Util.getData(pData[2],4) == 1){
				item5A0B.setVisible(true);
			}else {
				item5A0B.setVisible(false);
			}
			item5A0B.setItemIndex(Util.getData(pData[3],2));

			if (Util.getData(pData[2],3) == 1){
				item5A0C.setVisible(true);
			}else {
				item5A0C.setVisible(false);
			}
			item5A0C.setItemIndex(Util.getData(pData[3],0,1));
		}
		InitConvenienSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	ISettingItem item_park_sys=new SettingItem();
	ISettingItem item_auto_cruise=new SettingItem();
	ISettingItem item_blind_warn_sys=new SettingItem();
	ISettingItem item_avoid_crash_warn=new SettingItem();
	ISettingItem item_park_sys_pull=new SettingItem();
	ISettingItem item_24_radar=new SettingItem();
	ISettingItem item_auto_avoid_crash=new SettingItem();
	ISettingItem item_car_status=new SettingItem();
	ISettingItem item_ramp_sys=new SettingItem();
	//前置行人检测
	ISettingItem item_front_pedestrian_monitor = new SettingItem();
	//运动转向
	ISettingItem item_motion_steering = new SettingItem();

	ISettingItem item4A0C = new SettingItem();
	ISettingItem item4A0D = new SettingItem();

	ArrayList<ISettingItem> monitorList=new ArrayList<ISettingItem>();
	IMenuItem menuMonitor=new MenuItem();
	String[][] park_sys =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"024A0100","024A0101"}};
	String[][] auto_cruise =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"024A0900","024A0901"}};
	String[][] blind_warn_sys =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"024A0200","024A0201"}};
	String[][] avoid_crash_warn =
			{{getStr(R.string.hw_gm_blow_warm),getStr(R.string.hw_gm_chair)}
					,{"024A0400","024A0401"}};
	String[][] park_sys_pull =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),getStr(R.string.hw_gm_pull_pay)}
					,{"024A0300","024A0301","024A0302"}};
	String[][] radar =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"024A0500","024A0501"}};
	String[][] auto_avoid_crashl =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_warn),getStr(R.string.hw_gm_warn_stop)}
					,{"024A0600","024A0601","024A0602"}};
	String[][] car_status =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"024A0700","024A0701"}};
	String[][] ramp_sys =
			{{getStr(R.string.hw_gm_standard_park),getStr(R.string.hw_gm_enhance_park)}
					,{"024A0800","024A0801"}};
	//
	String[][] str1 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.GMWarnning),getStr(R.string.GMWarnningAndBrake)}
					,{"024A0A00","024A0A01","024A0A02"}};
	String[][] str2 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"024A0B00","024A0B01"}};

	String[][] str4A0C =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"024A0C00","024A0C01"}};

	String[][] str4A0D =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"024A0D00","024A0D01"}};

	private void InitMonitorSetting()
	{
		item_park_sys.setItemTitle(getStr(R.string.hw_gm_park_sys));
		item_park_sys.setItemDialogStr(park_sys);

		item_auto_cruise.setItemTitle(getStr(R.string.hw_gm_auto_cruise));
		item_auto_cruise.setItemDialogStr(auto_cruise);

		item_blind_warn_sys.setItemTitle(getStr(R.string.hw_gm_blind_warn_sys));
		item_blind_warn_sys.setItemDialogStr(blind_warn_sys);

		item_avoid_crash_warn.setItemTitle(getStr(R.string.hw_gm_avoid_crash_warn));
		item_avoid_crash_warn.setItemDialogStr(avoid_crash_warn);

		item_park_sys_pull.setItemTitle(getStr(R.string.hw_gm_park_sys_pull));
		item_park_sys_pull.setItemDialogStr(park_sys_pull);

		item_24_radar.setItemTitle(getStr(R.string.hw_gm_24_radar));
		item_24_radar.setItemDialogStr(radar);

		item_auto_avoid_crash.setItemTitle(getStr(R.string.hw_gm_auto_defend));
		item_auto_avoid_crash.setItemDialogStr(auto_avoid_crashl);

		item_car_status.setItemTitle(getStr(R.string.hw_gm_car_status));
		item_car_status.setItemDialogStr(car_status);

		item_ramp_sys.setItemTitle(getStr(R.string.hw_gm_ramp_sys));
		item_ramp_sys.setItemDialogStr(ramp_sys);

		item_front_pedestrian_monitor.setItemTitle(getStr(R.string.hw_gm_front_person_check));
		item_front_pedestrian_monitor.setItemDialogStr(str1);

		item_motion_steering.setItemTitle(getStr(R.string.hw_gm_sport_turn));
		item_motion_steering.setItemDialogStr(str2);

		item4A0C.setItemTitle(getStr(R.string.rear_cross_traffic_alert));
		item4A0C.setItemDialogStr(str4A0C);

		item4A0D.setItemTitle(getStr(R.string.lane_changing_assist));
		item4A0D.setItemDialogStr(str4A0D);

		monitorList.clear();
		monitorList=addToSettingItem(monitorList, item_park_sys);
		monitorList=addToSettingItem(monitorList, item_auto_cruise);
		monitorList=addToSettingItem(monitorList, item_blind_warn_sys);
		monitorList=addToSettingItem(monitorList, item_avoid_crash_warn);
		monitorList=addToSettingItem(monitorList, item_park_sys_pull);
		monitorList=addToSettingItem(monitorList, item_24_radar);
		monitorList=addToSettingItem(monitorList, item_auto_avoid_crash);
		monitorList=addToSettingItem(monitorList, item_car_status);
		monitorList=addToSettingItem(monitorList, item_ramp_sys);
		monitorList=addToSettingItem(monitorList, item_front_pedestrian_monitor);
		monitorList=addToSettingItem(monitorList, item_motion_steering);
		monitorList=addToSettingItem(monitorList, item4A0C);
		monitorList=addToSettingItem(monitorList, item4A0D);

		menuMonitor.setMenuTitle(getStr(R.string.hw_gm_crash_monitor));
		menuMonitor.setSettingItem(monitorList);

		allMenu=addToMenu(allMenu, menuMonitor);
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadMonitorSetting(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(pData[1]==0x45)
		{
			if(Util.getData(pData[2],7,7)==1)
			{
				item_park_sys.setVisible(true);
			}else
			{
				item_park_sys.setVisible(false);
			}
			if(Util.getData(pData[2],6,6)==1)
			{
				item_blind_warn_sys.setVisible(true);
			}else
			{
				item_blind_warn_sys.setVisible(false);
			}
			if(Util.getData(pData[2],5,5)==1)
			{
				item_avoid_crash_warn.setVisible(true);
			}else
			{
				item_avoid_crash_warn.setVisible(false);
			}
			if(Util.getData(pData[2],4,4)==1)
			{
				item_park_sys_pull.setVisible(true);
			}else
			{
				item_park_sys_pull.setVisible(false);
			}
			if(Util.getData(pData[2],3,3)==1)
			{
				item_24_radar.setVisible(true);
			}else
			{
				item_24_radar.setVisible(false);
			}

			if(Util.getData(pData[2],2,2)==1)
			{
				item_auto_avoid_crash.setVisible(true);
			}else
			{
				item_auto_avoid_crash.setVisible(false);
			}
			item_park_sys.setItemIndex(Util.getData(pData[3],7,7));
			item_blind_warn_sys.setItemIndex(Util.getData(pData[3],6,6));
			item_avoid_crash_warn.setItemIndex(Util.getData(pData[3],5,5));

			if(Util.getData(pData[3],3,4)!=0x11)
			{
				item_park_sys_pull.setItemIndex(Util.getData(pData[3],3,4));
			}
			item_24_radar.setItemIndex(Util.getData(pData[3],2,2));
			if(Util.getData(pData[3],0,1)!=0x11)
			{
				item_auto_avoid_crash.setItemIndex(Util.getData(pData[3],0,1));
			}

		}

		if(pData[1]==0x46) {

			if (Util.getData(pData[2],1) == 1){
				item4A0D.setVisible(true);
			}else {
				item4A0D.setVisible(false);
			}
			if (Util.getData(pData[2],2) == 1){
				item4A0C.setVisible(true);
			}else {
				item4A0C.setVisible(false);
			}
			if(Util.getData(pData[2],3)==1){
				item_motion_steering.setVisible(true);
			}else {
				item_motion_steering.setVisible(false);
			}
			if(Util.getData(pData[2],4)==1){
				item_front_pedestrian_monitor.setVisible(true);
			}else {
				item_front_pedestrian_monitor.setVisible(false);
			}
			if(Util.getData(pData[2],5,5)==1)
			{
				item_auto_cruise.setVisible(true);
			}else
			{
				item_auto_cruise.setVisible(false);
			}
			if(Util.getData(pData[2],6,6)==1)
			{
				item_ramp_sys.setVisible(true);
			}else
			{
				item_ramp_sys.setVisible(false);
			}
			if(Util.getData(pData[2],7,7)==1)
			{
				item_car_status.setVisible(true);
			}else
			{
				item_car_status.setVisible(false);
			}
			item4A0D.setItemIndex(Util.getData(pData[3],0));
			item4A0C.setItemIndex(Util.getData(pData[3],1));
			item_motion_steering.setItemIndex(Util.getData(pData[3],2));
			item_front_pedestrian_monitor.setItemIndex(Util.getData(pData[3],3,4));
			item_auto_cruise.setItemIndex(Util.getData(pData[3],5,5));
			item_car_status.setItemIndex(Util.getData(pData[3],7,7));
			item_ramp_sys.setItemIndex(Util.getData(pData[3],6,6));
		}

		InitMonitorSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	//寻车灯功能设定
	ISettingItem item_find_light=new SettingItem();
	//落锁大灯延迟设定
	ISettingItem item_lock_light_delay=new SettingItem();
	//车辆定位灯
	ISettingItem item_car_locate=new SettingItem();

	ISettingItem item_left_light=new SettingItem();

	ISettingItem item_right_light=new SettingItem();
	ArrayList<ISettingItem> lightList=new ArrayList<ISettingItem>();
	IMenuItem menuLightSetting=new MenuItem();

	String[][] find_light =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026C0100","026C0101"}};
	String[][] lock_light_delay =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_30s),getStr(R.string.hw_gm_60s),getStr(R.string.hw_gm_120s)}
					,{"026C0200","026C0201","026C0202","026C0203"}};
	String[][] car_locate =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026C0300","026C0301"}};
	String[][] left_light =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"",""}};
	String[][] right_light =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"",""}};
	public void InitLightSetting()
	{

		//寻车灯功能设定
		item_find_light.setItemTitle(getStr(R.string.hw_gm_find_light));
		item_find_light.setItemDialogStr(find_light);

		//落锁大灯延迟设定
		item_lock_light_delay.setItemTitle(getStr(R.string.hw_gm_lock_light_delay));
		item_lock_light_delay.setItemDialogStr(lock_light_delay);

		//车辆定位灯
		item_car_locate.setItemTitle(getStr(R.string.hw_gm_car_locate));
		item_car_locate.setItemDialogStr(car_locate);

		item_left_light.setItemTitle(getStr(R.string.hw_gm_left_light));
		item_left_light.setItemDialogStr(left_light);
		item_left_light.setItemType(MyContants.SETTING_NO_DIALOG);

		item_right_light.setItemTitle(getStr(R.string.hw_gm_right_light));
		item_right_light.setItemDialogStr(right_light);
		item_right_light.setItemType(MyContants.SETTING_NO_DIALOG);

		lightList.clear();
		lightList=addToSettingItem(lightList, item_find_light);
		lightList=addToSettingItem(lightList, item_lock_light_delay);
		lightList=addToSettingItem(lightList, item_car_locate);
		lightList=addToSettingItem(lightList, item_left_light);
		lightList=addToSettingItem(lightList, item_right_light);

		menuLightSetting.setMenuTitle(getStr(R.string.hw_gm_light_setting));
		menuLightSetting.setSettingItem(lightList);
		allMenu=addToMenu(allMenu, menuLightSetting);

	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadLightSetting(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(Util.getData(pData[2],7,7)==1)
		{
			item_find_light.setVisible(true);
		}else
		{
			item_find_light.setVisible(false);
		}
		if(Util.getData(pData[2],6,6)==1)
		{
			item_lock_light_delay.setVisible(true);
		}else
		{
			item_lock_light_delay.setVisible(false);
		}
		if(Util.getData(pData[2],4,4)==1)
		{
			item_car_locate.setVisible(true);
		}else
		{
			item_car_locate.setVisible(false);
		}

		if(Util.getData(pData[2],5,5)==1)
		{
			item_left_light.setVisible(true);
			item_right_light.setVisible(true);
		}else
		{
			item_left_light.setVisible(false);
			item_right_light.setVisible(false);
		}

		item_find_light.setItemIndex(Util.getData(pData[3],7,7));
		item_lock_light_delay.setItemIndex(Util.getData(pData[3],5,6));
		item_car_locate.setItemIndex(Util.getData(pData[3],2,2));
		item_left_light.setItemIndex(Util.getData(pData[3],3,3));
		item_right_light.setItemIndex(Util.getData(pData[3],4,4));

		InitLightSetting();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	//遥控落锁反馈
	ISettingItem item_tele_lock_fback=new SettingItem();
	//遥控解锁反馈
	ISettingItem item_tele_unlock_fback=new SettingItem();
	//远程解锁设定
	ISettingItem item_tele_unlock=new SettingItem();
	//远程解锁车门自动重锁设定
	ISettingItem item_remote_unlock_auto=new SettingItem();
	//驾驶员钥匙自动识别设定
	ISettingItem item_driver_key_auto_check=new SettingItem();
	//重锁打开的车门设定
	ISettingItem item_relock_door=new SettingItem();
	//远程启动设定
	ISettingItem item_remote_boot=new SettingItem();
	//智能近车解锁设定
	ISettingItem item_elc_unlock=new SettingItem();
	//钥匙遗忘提醒设定
	ISettingItem item_warn_key=new SettingItem();
	//智能离车落锁设定
	ISettingItem item_elc_lev_lock=new SettingItem();
	//遥控滑移门设置
	ISettingItem item_tele_hym_set=new SettingItem();
	//遥控车窗控制
	ISettingItem item_tele_win_ctrl=new SettingItem();
	ArrayList<ISettingItem> teleCtrlList=new ArrayList<ISettingItem>();
	IMenuItem menuTeleCtrl=new MenuItem();

	String[][] arr_tele_lock_fback ={
			{getStr(R.string.hw_gm_light_only),getStr(R.string.hw_gm_light_speaker),getStr(R.string.hw_gm_speaker_only),getStr(R.string.hw_gm_close)},
			{"026B0100","026B0101","026B0102","026B0103"}};
	String[][] arr_tele_unlock_fback=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
					{"026B0200","026B0201"}};
	String[][] arr_tele_unlock=
			{{getStr(R.string.hw_gm_driver_door),getStr(R.string.hw_gm_all_door)}
					,{"026B0300","026B0301"}};
	String[][] remote_unlock_auto=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026B0400","026B0401"}};
	String[][] relock_door=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026B0500","026B0501"}};
	String[][] driver_key_auto_check=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026B0600","026B0601"}};
	String[][] remote_boot=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026B0700","026B0701"}};
	String[][] elc_unlock=
			{{getStr(R.string.hw_gm_driver_door),getStr(R.string.hw_gm_all_door)}
					,{"026B0800","026B0801"}};
	String[][] warn_key=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026B0900","026B0901"}};
	String[][] lev_lock=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),getStr(R.string.hw_gm_speaker_boot)}
					,{"026B0A00","026B0A01","026B0A02"}};
	String[][] tele_win_ctrl=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026B0C00","026B0C01"}};
	String[][] tele_hym_set=
			{{getStr(R.string.hw_gm_unlock_all_door),getStr(R.string.hw_gm_unlock_chm)}
					,{"026B0B00","026B0B01"}};
	public void InitTeleCtrl()
	{
		item_tele_lock_fback.setItemTitle(getStr(R.string.hw_gm_tele_lock_fback));
		item_tele_lock_fback.setItemDialogStr(arr_tele_lock_fback);

		item_tele_unlock_fback.setItemTitle(getStr(R.string.hw_gm_tele_unlock_fback));
		item_tele_unlock_fback.setItemDialogStr(arr_tele_unlock_fback);

		item_tele_unlock.setItemTitle(getStr(R.string.hw_gm_tele_unlock));
		item_tele_unlock.setItemDialogStr(arr_tele_unlock);

		item_remote_unlock_auto.setItemTitle(getStr(R.string.hw_gm_remote_unlock_auto));
		item_remote_unlock_auto.setItemDialogStr(remote_unlock_auto);

		item_relock_door.setItemTitle(getStr(R.string.hw_gm_relock_door));
		item_relock_door.setItemDialogStr(relock_door);

		item_driver_key_auto_check.setItemTitle(getStr(R.string.hw_gm_driver_key_auto_check));
		item_driver_key_auto_check.setItemDialogStr(driver_key_auto_check);

		item_remote_boot.setItemTitle(getStr(R.string.hw_gm_remote_boot));
		item_remote_boot.setItemDialogStr(remote_boot);

		item_elc_unlock.setItemTitle(getStr(R.string.hw_gm_elc_unlock));
		item_elc_unlock.setItemDialogStr(elc_unlock);

		item_warn_key.setItemTitle(getStr(R.string.hw_gm_warn_key));
		item_warn_key.setItemDialogStr(warn_key);

		item_elc_lev_lock.setItemTitle(getStr(R.string.hw_gm_elc_lev_lock));
		item_elc_lev_lock.setItemDialogStr(lev_lock);

		item_tele_hym_set.setItemTitle(getStr(R.string.hw_gm_tele_hym_set));
		item_tele_hym_set.setItemDialogStr(tele_hym_set);

		item_tele_win_ctrl.setItemTitle(getStr(R.string.hw_gm_tele_win_ctrl));
		item_tele_win_ctrl.setItemDialogStr(tele_win_ctrl);

		teleCtrlList.clear();
		teleCtrlList=addToSettingItem(teleCtrlList, item_tele_lock_fback);
		teleCtrlList=addToSettingItem(teleCtrlList, item_tele_unlock_fback);
		teleCtrlList=addToSettingItem(teleCtrlList, item_tele_unlock);
		teleCtrlList=addToSettingItem(teleCtrlList, item_remote_unlock_auto);
		teleCtrlList=addToSettingItem(teleCtrlList, item_driver_key_auto_check);
		teleCtrlList=addToSettingItem(teleCtrlList, item_relock_door);
		teleCtrlList=addToSettingItem(teleCtrlList, item_remote_boot);
		teleCtrlList=addToSettingItem(teleCtrlList, item_elc_unlock);
		teleCtrlList=addToSettingItem(teleCtrlList, item_warn_key);
		teleCtrlList=addToSettingItem(teleCtrlList, item_elc_lev_lock);
		teleCtrlList=addToSettingItem(teleCtrlList, item_tele_hym_set);
		teleCtrlList=addToSettingItem(teleCtrlList, item_tele_win_ctrl);

		menuTeleCtrl.setMenuTitle(getStr(R.string.hw_gm_tele_set));
		menuTeleCtrl.setSettingItem(teleCtrlList);
		allMenu=addToMenu(allMenu, menuTeleCtrl);
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadTeleCtrl(byte[] pData, int size) {
		if(Util.getData(pData[2],7,7)==1)
		{
			item_tele_lock_fback.setVisible(true);
		}else
		{
			item_tele_lock_fback.setVisible(false);
		}
		if(Util.getData(pData[2],6,6)==1)
		{
			item_tele_unlock_fback.setVisible(true);
		}else
		{
			item_tele_unlock_fback.setVisible(false);
		}
		if(Util.getData(pData[2],5,5)==1)
		{
			item_tele_unlock.setVisible(true);
		}else
		{
			item_tele_unlock.setVisible(false);
		}
		if(Util.getData(pData[2],4,4)==1)
		{
			item_remote_unlock_auto.setVisible(true);
		}else
		{
			item_remote_unlock_auto.setVisible(false);
		}
		if(Util.getData(pData[2],3,3)==1)
		{
			item_relock_door.setVisible(true);
		}else
		{
			item_relock_door.setVisible(false);
		}
		if(Util.getData(pData[2],2,2)==1)
		{
			item_driver_key_auto_check.setVisible(true);
		}else
		{
			item_driver_key_auto_check.setVisible(false);
		}
		if(Util.getData(pData[2],1,1)==1)
		{
			item_remote_boot.setVisible(true);
		}else
		{
			item_remote_boot.setVisible(false);
		}

		if(Util.getData(pData[2],0,0)==1)
		{
			item_elc_unlock.setVisible(true);
		}else
		{
			item_elc_unlock.setVisible(false);
		}
		if(Util.getData(pData[3],7,7)==1)
		{
			item_elc_lev_lock.setVisible(true);
		}else
		{
			item_elc_lev_lock.setVisible(false);
		}
		if(Util.getData(pData[3],6,6)==1)
		{
			item_warn_key.setVisible(true);
		}else
		{
			item_warn_key.setVisible(false);
		}
		if(Util.getData(pData[3],5,5)==1)
		{
			item_tele_hym_set.setVisible(true);
		}else
		{
			item_tele_hym_set.setVisible(false);
		}
		if(Util.getData(pData[3],4,4)==1)
		{
			item_tele_win_ctrl.setVisible(true);
		}else
		{
			item_tele_win_ctrl.setVisible(false);
		}
		item_tele_lock_fback.setItemIndex(Util.getData(pData[4],6,7));
		item_tele_unlock_fback.setItemIndex(Util.getData(pData[4],5,5));
		item_tele_unlock.setItemIndex(Util.getData(pData[4],4,4));
		item_remote_unlock_auto.setItemIndex(Util.getData(pData[4],3,3));
		item_relock_door.setItemIndex(Util.getData(pData[4],2,2));
		item_driver_key_auto_check.setItemIndex(Util.getData(pData[4],1,1));
		item_remote_boot.setItemIndex(Util.getData(pData[4],0,0));
		item_elc_unlock.setItemIndex(Util.getData(pData[5],7,7));
		item_warn_key.setItemIndex(Util.getData(pData[5],6,6));
		if(Util.getData(pData[5],4,5)!=0x11)
		{
			item_elc_lev_lock.setItemIndex(Util.getData(pData[5],4,5));
		}
		item_tele_hym_set.setItemIndex(Util.getData(pData[5],3,3));
		item_tele_win_ctrl.setItemIndex(Util.getData(pData[5],2,2));

		InitTeleCtrl();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
	}
	/**
	 * @param pData
	 * @param size menu one
	 */
	//防止开门自动锁定
	ISettingItem item_avoid_auto_lock=new SettingItem();
	//自动锁定设定
	ISettingItem item_auto_lock=new SettingItem();
	//自动解锁[自动挡]
	ISettingItem item_unlock_auto=new SettingItem();
	//延迟落锁设定
	ISettingItem item_delay_lock=new SettingItem();
	//防止反锁
	ISettingItem item_avoid_rev_lock=new SettingItem();
	//自动解锁设定[手动挡]
	ISettingItem item_auto_unlock_manual=new SettingItem();
	ArrayList<ISettingItem> doorSetList=new ArrayList<ISettingItem>();
	IMenuItem menuDoor=new MenuItem();

	String[][] avoid_auto_lock =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026A0100","026A0101"}};
	String[][] auto_lock =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026A0200","026A0201"}};
	String[][] unlock_auto =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_driver_door_unlock),getStr(R.string.hw_gm_all_door_set)},
					{"026A0300","026A0301","026A0302"}};
	String[][] str_delay_auto =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026A0400","026A0401"}};
	String[][] str_auto_mannual = {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_driver_door_unlock),getStr(R.string.hw_gm_all_door_set)}
			,{"026A0500","026A0501","026A0502"}};
	String[][] str_avoid_rev =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026A0600","026A0601"}};
	public void InitDoorItem()
	{ //初始化ITEM

		item_avoid_auto_lock.setItemTitle(getStr(R.string.hw_gm_avoid_auto_lock));
		item_avoid_auto_lock.setItemDialogStr(avoid_auto_lock);


		item_auto_lock.setItemTitle(getStr(R.string.hw_gm_auto_lock));
		item_auto_lock.setItemDialogStr(auto_lock);


		item_unlock_auto.setItemTitle(getStr(R.string.hw_gm_auto_unlock_auto));
		item_unlock_auto.setItemDialogStr(unlock_auto);


		item_delay_lock.setItemTitle(getStr(R.string.hw_gm_delay_lock));
		item_delay_lock.setItemDialogStr(str_delay_auto);

		item_auto_unlock_manual.setItemTitle(getStr(R.string.hw_gm_auto_unlock_manual));
		item_auto_unlock_manual.setItemDialogStr(str_auto_mannual);

		item_avoid_rev_lock.setItemTitle(getStr(R.string.hw_gm_avoid_rev_lock));
		item_avoid_rev_lock.setItemDialogStr(str_avoid_rev);

		doorSetList.clear();
		//装到二级菜单的list 中 要判断是否重复
		doorSetList=addToSettingItem(doorSetList,item_avoid_auto_lock);
		doorSetList=addToSettingItem(doorSetList,item_auto_lock);
		doorSetList=addToSettingItem(doorSetList,item_unlock_auto);
		doorSetList=addToSettingItem(doorSetList,item_delay_lock);
		doorSetList=addToSettingItem(doorSetList,item_auto_unlock_manual);
		doorSetList=addToSettingItem(doorSetList,item_avoid_rev_lock);

		//一级菜单关联二级菜单
		String doorMenuTitle=getStr(R.string.hw_gm_door_setting);
		menuDoor.setMenuTitle(doorMenuTitle);
		menuDoor.setSettingItem(doorSetList);

		//装到一级菜单的list 中
		allMenu=addToMenu(allMenu,menuDoor);
	}
	/**
	 * 重复则不添加。不存在才添加到列表。
	 *
	 */
	@Override
	public ArrayList<ISettingItem> addToSettingItem(ArrayList<ISettingItem> itemList,ISettingItem settingItem ) {
		//如果item 属性是不可见。则不添加到二级列表
		if(settingItem.getVisible()==false)
		{
			return itemList;
		}
		if(itemList.size()==0)
		{
			itemList.add(settingItem);
			return itemList;
		}

		for(int i=0;i<itemList.size();i++)
		{
			if(itemList.get(i).getItemTitle().equals(settingItem.getItemTitle()))
			{
				// Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
				return itemList;
			}
		}
		itemList.add(settingItem);
		return itemList;

	}
	@Override
	public  ArrayList<IMenuItem> addToMenu( ArrayList<IMenuItem> menuList ,IMenuItem menu) {

		//元素不为空，且一级菜单为空，则直接添加
		if(menuList.size()==0)
		{
			menuList.add(menu);
			return menuList;
		}

//菜单已经存在，则不添加。
		for(int i=0;i<menuList.size();i++)
		{
			if(menuList.get(i).getMenuTitle().equals(menu.getMenuTitle()))
			{
				//Log.i(TAG, "lhr menu is exist "+menu.getMenuTitle());
				//存在，但是元素个数为0 则移除
				// Log.i(TAG, "item num "+menu.getSettingItem().size());
				if(menu.getSettingItem().size()==0)
				{
					menuList.remove(i);
				}
				return menuList;
			}

		}
		//有元素才添加
		if(menu.getSettingItem().size()!=0) {
			menuList.add(menu);
		}

		return menuList;
	}
	private void ReadDoorSetting(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(Util.getData(pData[2],7,7)==1)
		{
			item_avoid_auto_lock.setVisible(true);
		}else
		{
			item_avoid_auto_lock.setVisible(false);
		}

		if(Util.getData(pData[2],6,6)==1)
		{
			item_auto_lock.setVisible(true);
		}else
		{
			item_auto_lock.setVisible(false);
		}

		if(Util.getData(pData[2],5,5)==1)
		{
			item_unlock_auto.setVisible(true);
		}else
		{
			item_unlock_auto.setVisible(false);
		}
		if(Util.getData(pData[2],4,4)==1)
		{
			item_delay_lock.setVisible(true);
		}else
		{
			item_delay_lock.setVisible(false);
		}
		if(Util.getData(pData[2],3,3)==1)
		{
			item_auto_unlock_manual.setVisible(true);
		}else
		{
			item_auto_unlock_manual.setVisible(false);
		}
		if(Util.getData(pData[2],2,2)==1)
		{
			item_avoid_rev_lock.setVisible(true);
		}else
		{
			item_avoid_rev_lock.setVisible(false);
		}
		item_avoid_auto_lock.setItemIndex(Util.getData(pData[3],7,7));
		item_auto_lock.setItemIndex(Util.getData(pData[3],6,6));


		if(Util.getData(pData[3],4,5)==0)
		{
			item_unlock_auto.setItemIndex(0);
		}else if(Util.getData(pData[3],4,5)==1)
		{
			item_unlock_auto.setItemIndex(1);
		}else
		{
			item_unlock_auto.setItemIndex(2);
		}

		item_delay_lock.setItemIndex(Util.getData(pData[3],3,3));
		item_avoid_rev_lock.setItemIndex(Util.getData(pData[3],2,2));

		if(Util.getData(pData[3],0,1)==0)
		{
			item_auto_unlock_manual.setItemIndex(0);
		}else if(Util.getData(pData[3],0,1)==1)
		{
			item_auto_unlock_manual.setItemIndex(1);
		}else
		{
			item_auto_unlock_manual.setItemIndex(2);
		}

		InitDoorItem();
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void NotifyUI(CanBaseData canbusdata, int otherSingnal) {
		super.NotifyUI(canbusdata, otherSingnal);
		CanActivity mActivity = (CanActivity) CanApp.GetInstance()
				.getActivity();
		if (mActivity != null && CanApp.mCurActivityStat != CanApp.stat_onDestroy) {
			mActivity.onProcessCanData(canbusdata, otherSingnal);
		}
	}

	private int dealWindMode(int data)
	{
		switch(data)
		{
			case 0x01:
				return MyContants.WM_AUTO;
			case 0x03:
				return MyContants.WM_DOWN;
			case 0x05:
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

	private int dealRearWindMode(int data)
	{
		switch(data)
		{
			case 0x02:
				return MyContants.WM_DOWN;

			case 0x03:
				return MyContants.WM_PARALLEL_DOWN;

			case 0x04:
				return MyContants.WM_PARALLEL;
		}
		return 0;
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
	public IAir getAirBean_rear() {
		if (air_obj_rear == null) {
			air_obj_rear = new AIR();
		}
		return air_obj_rear;
	}

	@Override
	public CanAirWindowDisp getAirWindow() {
		if(mAirView==null) {
			mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		}
		return  mAirView;
	}

	//1:  紅2 黃3 。藍2。
	//2:  紅2 黃3 。藍1。
	//3  :紅2 黃3 。
	//4:  紅2 黃2 。
	//5:  紅2  黃1 。
	//6:  紅2
	//7:  紅1
	//8:  無
	private int getRadarLevelFormDis(int data){

		int radarData = 0;
		radarData=data&0xff;

		int level=0;
		if( radarData >0&&radarData<=30 ){
			level = 7;
		} else if( radarData >30&&radarData<=60 ){
			level = 6;
		}else if( radarData >60&&radarData<=90 ){
			level = 5;
		}else if( radarData >90&&radarData<=120 ){
			level = 4;
		}else if( radarData >120&&radarData<=140 ){
			level = 3;
		}else if( radarData >140&&radarData<=160){
			level = 2;
		}else if( radarData >=160&&radarData<=180){
			level = 1;
		}else{
			level = 8;
		}
		return level;
	}

	@Override
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	public OnStar getOnStar()
	{
		if(onStar==null)
		{
			onStar=new OnStar();
		}
		return onStar;
	}

	public void hideOnStar() {
		int Mode = mCurMode;
		if (Mode == AppMode.FRONT_AUX) {
			changeMode();
		}
		mOnstarWindow.HideMsg();
	}

	public void showOnStar() {
		int Mode = mCurMode;
		Log.i(TAG, "current mode " + Mode);
		mOnstarWindow.RefreshWithoutTimeout();
		//只记录上一次源，但是不记录FRONT_AUX
		//告知can进入安吉星拨号界面
		byte[] sendData = new byte[4];
		sendData[0] = 0x02;
		sendData[1] = (byte) 0xBA;
		sendData[2] = 0x08;
		sendData[3] = 0x01;
		sendCmdToCan(sendData, 4);
		if (Mode != AppMode.FRONT_AUX) {
			setLastMode(Mode);
		}
		SaveFrontAvinType();
	}

	public void changeMode() {
//			if (mICBMManager != null) {  //LBW
//					Log.i(TAG, "request ----");
//					int modeNow=mCurMode;
//					Log.i(TAG, " 当前mode="+modeNow);
//					Log.i(TAG, "请求  last mode="+getLastMode());
//				  mICBMManager.request(getLastMode());
//
//			}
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
//			if (mICBMManager != null&&modeNow!=AppMode.FRONT_AUX) { //LBW
//					mICBMManager.request(AppMode.FRONT_AUX);
//			}
	}

	int mCurSource;

	@Override
	public void ModeChangCallBack(int arg0, String arg1) {

		byte[] pData = new byte[16];
		pData[0] = 0x0E;
		pData[1] = (byte) 0x91;
		Log.e(TAG, "mode "+arg0);
		mCurSource = arg0;
		switch (arg0) {
			case AppMode.TUNER:
				//	RadioInfo();
				return;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				pData[2] = 0x0d;
				break;
			case AppMode.DVD:
				pData[2] = 0x07;
				break;
			case AppMode.TV:
				pData[2] = 0x08;
				break;
			case AppMode.NAVI:
				pData[2] = 0x09;
				break;
			case AppMode.IPOD:
				pData[2] = 0x0b;
				break;
			case AppMode.AUX:
				pData[2] = 0x0c;
				break;
			case AppMode.FRONT_AUX:
				break;
			case AppMode.BTA2DP:
				break;
			case AppMode.BTHFP:
				break;
			case CanDataBaseDecorder.POWER_OFF:
				break;
			default:
				break;
		}

			for(int i=3; i<16; i++){
				pData[i] = 0;
			}

		sendCmdToCan(pData, pData.length);
	}

	/**
	 * @param iSettingItem
	 * @param which
	 */
	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_private_language))) {
			item_private_language.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		if (!Util.isPort()){
			dealAir(v);
			return super.callBackOnTouch(v, event);
		}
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
					SendAirCMD(0x15, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x15, 0x00);
				}
				break;
			case R.id.air_set_mode_sub:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x16, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x16, 0x00);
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
					SendAirCMD(0x11, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x11, 0x00);
				}
				break;
			case R.id.air_set_right_heat:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x12, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x12, 0x00);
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
			case R.id.air_set_air_off_on_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x13, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x13, 0x00);
				}
				break;
			case R.id.air_set_left_t_add_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x20, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x20, 0x00);
				}
				break;
			case R.id.air_set_left_t_dec_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x21, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x21, 0x00);
				}
				break;
			case R.id.air_set_air_lock_rear:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x22, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x22, 0x00);
				}
				break;
			case R.id.air_set_ACMax:
				if (event.getAction() == MotionEvent.ACTION_DOWN) {
					SendAirCMD(0x1E, 0x01);
				} else if (event.getAction() == MotionEvent.ACTION_UP) {
					SendAirCMD(0x1E, 0x00);
				}
				break;


		}
		return super.callBackOnTouch(v, event);
	}


	public void dealAir(View v) {
		if (air_obj == null) {
			return;
		}

		int key = v.getId();
		switch (key) {
			case R.id.air_set_left_t_add:
				Log.i(TAG, "left temp add");
				SendAirCMD(0x0c, 0x01);
				break;
			case R.id.air_set_left_t_dec:
				SendAirCMD(0x0c, 0x02);
				break;
			case R.id.air_set_fan_add:
				SendAirCMD(0x0B, 0x01);
				break;
			case R.id.air_set_fan_dec:
				SendAirCMD(0x0B, 0x02);
				break;
			case R.id.air_set_auto:
				if (air_obj.getCycleMode() != 3) {
					SendAirCMD(0x04, 0x01);
				} else {
					SendAirCMD(0x04, 0x00);
				}
				break;
			case R.id.air_set_fornt_heat:
				SendAirCMD(0x23, 0xff);
				break;
			case R.id.air_set_max_front:
				SendAirCMD(0x05, 0xff);
				break;
			case R.id.air_set_cycle_btn:
				if (air_obj.getCycleMode() == 1) {
					SendAirCMD(0x07, 0x01);
				} else if (air_obj.getCycleMode() == 2) {
					SendAirCMD(0x07, 0x00);
				} else {
					SendAirCMD(0x07, 0x01);
				}
				break;
			case R.id.air_set_right_t_add:
				SendAirCMD(0x0D, 0x01);
				break;
			case R.id.air_set_right_t_dec:
				SendAirCMD(0x0D, 0x02);
				break;
			case R.id.air_set_wind_mode:
				Log.i(TAG, "wind mode " + air_obj.getWindMode());
				//如果是吹身，则切换到吹脚
				if (air_obj.getWindMode() == MyContants.WM_PARALLEL) {
					SendAirCMD(0x0A, 0xff);
				}
				//如果吹脚，则切换到吹身吹脚
				else if (air_obj.getWindMode() == MyContants.WM_DOWN) {
					SendAirCMD(0x21, 0xff);
				}
				//如果是吹身吹脚，则切换到吹窗吹脚
				else if (air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN) {
					SendAirCMD(0x22, 0xff);
				}else if(air_obj.getWindMode() == MyContants.WM_UP_DOWN){
					SendAirCMD(0x08, 0xff);
				}
				//如果是吹窗吹脚或者其他，则切换到吹身 一直循环
				else {
					SendAirCMD(0x09, 0xff);
				}
				break;
			case R.id.air_set_dual:
				if (air_obj.getDual() == 0) {
					SendAirCMD(0x0F, 0x01);
				} else {
					SendAirCMD(0x0F, 0x00);
				}
				break;
			case R.id.air_set_ac:
				if (air_obj.getACFlag() == 0) {
					SendAirCMD(0x02, 0x01);
				} else {
					SendAirCMD(0x02, 0x00);
				}
				break;
			case R.id.air_set_air_off_on:
				if (air_obj.getPowerFlag() == 0) {
					SendAirCMD(0x01, 0x01);
				} else {
					SendAirCMD(0x01, 0x00);
				}
				break;
			case R.id.air_set_sync_rear:
				SendAirCMD(0x19, 0xff);
				break;
			case R.id.air_set_air_off_on_rear:
				SendAirCMD(0x17, 0xff);
				break;
			case R.id.air_set_air_lock_rear:
				SendAirCMD(0x18, 0xff);
				break;
			case R.id.air_set_fan_add_rear:
				SendAirCMD(0x15,0x01);
				break;
			case R.id.air_set_fan_dec_rear:
				SendAirCMD(0x15,0x02);
				break;
			case R.id.air_set_right_t_add_rear:
			case R.id.air_set_left_t_add_rear:
				SendAirCMD(0x16,0x01);
				break;
			case R.id.air_set_right_t_dec_rear:
			case R.id.air_set_left_t_dec_rear:
				SendAirCMD(0x16,0x02);
				break;
			case R.id.air_set_wind_down_rear:
				SendAirCMD(0x12,0xFF);
				break;
			case R.id.air_set_wind_pall_down_rear:
				SendAirCMD(0x13,0xFF);
				break;
			case R.id.air_set_wind_palle_rear:
				SendAirCMD(0x14,0xFF);
				break;
			case R.id.air_set_auto_rear:
				SendAirCMD(0x11,0xFF);
				break;
		}

	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		if (AccOn == 0) {
			old_door_data = 0;

		}
	}


	void SendAirCMD(int cmd, int param) {
		byte[] data = new byte[4];
		data[0] = (byte) 0x02; //长度
		if (Util.isPort()){
			data[1] = 0x3D;
		}else {
			data[1] = 0x3B;  //类型
		}
		data[2] = (byte) cmd;  //命令
		data[3] = (byte) param; //参数
		sendCmdToCan(data, data.length);
	}

	private void InitSetting() {
		// TODO Auto-generated method stub
		InitDoorItem();
		InitTeleCtrl();
		InitLightSetting();
		InitMonitorSetting();
		InitConvenienSetting();
		InitSportSetting();
		initMeterSetting();
		initPrivateSetting();
		initAirSysSetting();
	}

	byte typeData[];
	byte panelData[];
	byte requestData[];

	public Runnable myRunnable = new Runnable() {

		@Override
		public void run() {
			// TODO Auto-generated method stub
			try {
				typeData = new byte[4];
				typeData[0] = 0x02;
				typeData[1] = 0x24;
				typeData[2] = 0x00;
				typeData[3] = 0x07;

				panelData = new byte[4];
				panelData[0] = 0x02;
				panelData[1] = 0x2A;
				panelData[2] = 0x01;
				panelData[3] = 0x00;

				requestData = new byte[5];
				requestData[0] = 0x03;
				requestData[1] = 0x60;
				requestData[2] = 0x05;
				requestData[3] = 0x01;
				Thread.sleep(100);
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_14REGAL) {
					typeData[2] = 0x01;
				} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_09LACROSSE) {
					typeData[2] = 0x05;
				} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_16CRUZE_AT
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_16CRUZE_MT) {
					typeData[2] = 0x0E;
				} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_SRX) {
					typeData[2] = 0x15;
				} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_ATS) {
					typeData[2] = 0x2B;
				} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_XTS) {
					typeData[2] = 0x2C;
				} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_AT) {
					typeData[2] = 0x28;
				} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_ULTIMATE) {
					typeData[2] = 0x29;
				} else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_MT) {
					typeData[2] = 0x2A;
				} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_PORT_MALIBU_SINGLEZONE){
					typeData[2] = 0x2D;
				}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_14_18_Colorado){
					typeData[2] = 0x30;
				}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_10_17_Terrain_Auto){
					typeData[2] = 0x31;
				}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_GM_10_15_Camaro_Manul){
					typeData[2] = 0x32;
				}

				sendCmdToCan(typeData, 4);

				Thread.sleep(100);
				sendCmdToCan(panelData, 4);

				// 车身信息请求
				Thread.sleep(100);
				requestData[4] = 0x32;
				sendCmdToCan(requestData, 5);

				// 空调设置信息请求
				Thread.sleep(100);
				requestData[4] = 0x35;
				sendCmdToCan(requestData, 5);

				// 冲撞/检测系统设置请求
				Thread.sleep(100);
				requestData[4] = 0x45;
				sendCmdToCan(requestData, 5);

				// 舒适性方便性设置信息请求
				Thread.sleep(100);
				requestData[4] = 0x55;
				sendCmdToCan(requestData, 5);

				// 门锁信息请求
				Thread.sleep(100);
				requestData[4] = 0x65;
				sendCmdToCan(requestData, 5);

				// 仪表设置信息请求
				Thread.sleep(100);
				requestData[4] = 0x75;
				sendCmdToCan(requestData, 5);

				// 运动模式设置请求
				Thread.sleep(100);
				requestData[4] = (byte) 0x85;
				sendCmdToCan(requestData, 5);

				// 版本号请求
				Thread.sleep(100);
				requestData[4] = (byte) 0xF0;
				sendCmdToCan(requestData, 5);

				Thread.sleep(100);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	};

	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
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
		super.OnItemClickCanMenuFragment(canActivity, imageID);

		if (imageID == R.drawable.can_setting) {
			((CanActivity) canActivity)
					.switchFragment(HW_SettingFragmet.class
							.getName());
		}if (imageID == R.drawable.can_tpms) {
			((CanActivity) canActivity)
					.switchFragment(TpmsFragment.class
							.getName());
		}

		if (imageID == R.drawable.can_gps_n) {
			canActivity.switchFragment(HW_CompassFragment.class
					.getName());
		}

		if (imageID == R.drawable.can_air) {
			((CanActivity) canActivity)
					.switchFragment(Fragment_AirSetMondeo.class
							.getName());
		}

		if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}

		if( imageID == R.drawable.can_onstar)
		{
			//	HiWorld_DecorderGM coder=	(HiWorld_DecorderGM) mActivity.getCanService().getBaseDecorder() ;
			//	if(coder.getOnStar().getOnStarFunc()==1)
			{
//							coder.showOnStar();
				((CanActivity) canActivity)
						.switchFragment(OnStarFragment.class
								.getName());

			}

		}
	}
}
