/**
 *
 */
package com.hcn.autocan.hiworld.ford;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.RadarView;
import com.hcn.autocan.activity.CanActivity;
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
import com.hcn.autocan.hiworld.warn.IWarnItem;
import com.hcn.autocan.hiworld.warn.WarnFragment;
import com.hcn.autocan.hiworld.warn.WarnItem;
import com.hcn.autocan.raise.Ford.FordEQDataInfo;
import com.hcn.autocan.raise.Ford.FordEQDataInfo.OnClickInterface;
import com.hcn.autocan.raise.Ford.FordEQFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.sync.SyncData;
import com.hcn.autocan.ui.sync.SyncFragment;
import com.hcn.autocan.ui.sync.SyncItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.LogUtil;
import com.hcn.util.Util;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.util.Log;
import android.view.Menu;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.common.*;
import com.hcn.util.Utility;

/**
 * @author lhr
 *2018-07-27
 * 1、0x61 中自动泊车信息不做
 * 2、0x6F 密码设置与显示不做
 * 3、导航信息 中 下一个点距离和目的地距离 在模拟器上不能显示，是模拟器问题
 */
public class HWDecoder_Ford extends CanDataBaseDecorder{

	private String TAG=MyContants.TAG+"ford->";
	private Context context;
	protected CanAirWindowDisp mAirView = null;
	protected CanAirWindowDisp mAirView_rear = null;
	private IAir air_obj;
	private IAir air_obj_rear;

	private HWCanBusData_ford mCanbusData;
	private FrontRadarWindow mFrontRadarView = null;
	private RadarOnClick mRadarOnClick = null;
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
	int[][] GM_Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
	};
	int[][] FORD_Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_warn, R.string.main_canwarn },
			{ R.drawable.can_eq,R.string.main_caneq},
			{ R.drawable.can_cabin_n, R.string.auxiliarySeat},
	};

	int[][] GM_Menu_air_eq = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_eq,R.string.main_caneq},
	};

	int[][] Ruijie_menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_eq,R.string.main_caneq},
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	int[][] Everest_menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	int[][] Lincoin_menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_eq,R.string.main_caneq},
			{ R.drawable.can_cd, R.string.main_carcd },
			{ R.drawable.can_radio, R.string.main_radio },
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_cabin_n, R.string.auxiliarySeat}
	};

	int[][] Lincoin_menu_noCd = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_eq,R.string.main_caneq},
			{ R.drawable.can_radio, R.string.main_radio },
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	int[][] menu_F150 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_eq,R.string.main_caneq},
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_cabin_n, R.string.auxiliarySeat},
	};

	int[][] menu_Corsair = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_eq,R.string.main_caneq},
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_cabin_n, R.string.auxiliarySeat},
			{ R.drawable.can_cd, R.string.main_carcd },
			{ R.drawable.can_radio, R.string.main_radio },
			{ R.drawable.can_tpms, R.string.TPMS },
	};

	int[][] menu_set_sync = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_car_pc, R.string.main_sync},
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_eq,R.string.main_caneq},
			{ R.drawable.can_cabin_n, R.string.auxiliarySeat}
	};

	int[][] menu_15kuga = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_panorama, R.string.raz_chAn_cam },
			{ R.drawable.can_eq,R.string.main_caneq},
			{ R.drawable.can_cd, R.string.main_carcd },
			{ R.drawable.can_radio, R.string.main_radio },
			{ R.drawable.can_car_pc, R.string.main_sync},
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_cabin_n, R.string.auxiliarySeat}
	};

	int[][] menu_EXPLORER_P = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_eq,R.string.main_caneq},
			{ R.drawable.can_info, R.string.main_carinfo },
			{ R.drawable.can_cabin_n, R.string.auxiliarySeat}
	};

	//
	int [] AIR_INVISIBLE_ID= {
// 			R.id.air_set_right_heat,
// 			R.id.air_set_left_heat,
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_ac_max,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_auto,
//			R.id.air_set_wind_palle,
//			R.id.air_set_wind_up,
//			R.id.air_set_wind_down

	};

	int [] AIR_INVISIBLE_ID_EDGE= {
// 			R.id.air_set_right_heat,
// 			R.id.air_set_left_heat,
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_ac_max,
			R.id.air_set_auto,
			R.id.air_set_wind_up,

	};

	int [] VISIBLE_ID_EDGE= {
			R.id.air_set_rear,
//			R.id.air_set_auto_level, //19福克斯
			R.id.air_set_steer,
			R.id.air_set_auto,
			R.id.air_set_ac_max,
			R.id.air_set_max_front,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_air_lock_rear,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_front_glass,
	};

	int [] VISIBLE_ID= {
			R.id.air_set_rear,
//			R.id.air_set_auto_level, //19福克斯
			R.id.air_set_steer,
			R.id.air_set_auto,
			R.id.air_set_ac_max,
			R.id.air_set_max_front,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_air_lock_rear,
//			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_front_glass,
	};
	//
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

	int [] VISIBLE_ID_LINCORN = {
			R.id.air_set_auto,
			R.id.air_set_ac_max,
			R.id.air_set_max_front,
			R.id.air_set_air_lock_rear,
			R.id.air_set_fornt_heat,
			R.id.air_set_back_heat,
			R.id.air_set_front_glass,
			R.id.air_set_rear,
			R.id.air_set_steer,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_dual,
	};

	int [] AIR_INVISIBLE_ID_LINCORN= {
			R.id.air_set_back_heat,
			R.id.air_set_fornt_heat,
			R.id.air_set_ac_max,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_auto,
	};

	int[] VISIBLE_ID_REAR = {
			R.id.air_set_front,
			R.id.air_set_air_off_on_rear,

	};

	private FordEQDataInfo mEqDataInfo = null;

	/**
	 * @param mContext
	 */
	public HWDecoder_Ford(Context mContext) {
		super(mContext);
		context=mContext;
		mCanbusData = new HWCanBusData_ford();

		air_obj=new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		air_obj_rear=new AIR();
		mAirView_rear= new CanAirWindowDisp(R.layout.ac_layout_all,air_obj_rear);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MKZ
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_19MKZ
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_19NAVIGATOR
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15Kuga_CD) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_LINCORN);
			air_obj.setVisibleID(VISIBLE_ID_LINCORN);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_11_14edge
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_11_14edge_CD){
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_EDGE);
			air_obj.setVisibleID(VISIBLE_ID_EDGE);
		}else {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
			air_obj.setVisibleID(VISIBLE_ID);
			air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
		}

		if (mEqDataInfo == null) {
			mEqDataInfo = new FordEQDataInfo();
			mEqDataInfo.m_bMaxBalance = 14;
			mEqDataInfo.m_bMaxTre = 14;
			mEqDataInfo.m_bMaxBass = 14;
			mEqDataInfo.m_bMaxMid = 14;
			mEqDataInfo.m_bMaxAttenuation = 14;
			mEqDataInfo.m_bMaxCurrVol = 30;
			mEqDataInfo.hasSurroundSound = true;

//				mEqDataInfo.m_bMinTre = 1;
//				mEqDataInfo.m_bMinBass = 1;
//				mEqDataInfo.m_bMinMid = 1;
//				mEqDataInfo.m_bMinBalance = 1;
//				mEqDataInfo.m_bMinAttenuation = 1;
			mEqDataInfo.m_bHaveMute = false;
			mEqDataInfo.m_bHaveReset = true;
			mEqDataInfo.m_bHaveBoom = false;
			mEqDataInfo.m_bHaveSpeedOfLinkage = true;
			mEqDataInfo.m_bHaveSurroundSound = false;
			mEqDataInfo.m_bHaveOnOffTemp = false;
			mEqDataInfo.hasEqMode = true;
			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		}

		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);

		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_LO
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_HI){
			RadarView.setIsRardar_16(true);
			mRadarVedioView.setMisRardar_16(true);
		}

		mDoorView = new CanDoorWindow(R.layout.door_layout);
		context=CanApp.GetInstance().getApplicationContext();
		InitSetting();


		mRadarOnClick = new ChangAnRadarOnClick();
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19_FOCUS
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_RUIJIE
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_LO
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_HI
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19MKZ
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18MKZ
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19NAVIGATOR
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15Kuga_CD
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_11_14edge
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_11_14edge_CD
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Manaual
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Manual
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Auto
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair_CD
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_NEWJNH
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_21_TOURNEO
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_M
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_H
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_M
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_H
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_M
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_H
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_M
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_H
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_Present_Raptor
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_20_Present_Escape
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_Present_TAURUS
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_Present_SMAX
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_14_21KA
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_22_TRANSIT
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_20TOURNEO
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16_19_Ranger
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_FOCUS
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_FRS
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_23Shaker
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_HLZ
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_13_17YB
		        || CanApp.getCanBusType()== AutoCanBusType.eCBT_HW_FORD_16_EXPLORER_P
				|| CanApp.getCanBusType()== AutoCanBusType.eCBT_HW_FORD_YH
				|| CanApp.getCanBusType()== AutoCanBusType.eCBT_HW_FORD_12_18Focus_Europe
		) {
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
		}

		mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent  event) {
				switch(event.getAction())
				{
					case MotionEvent.ACTION_DOWN:
						if(CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_19_FOCUS
								&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_18_RUIJIE
								&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_18_EVEREST_LO
								&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_18_EVEREST_HI
								&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_19MKZ
								&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_18MKZ
								&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_19NAVIGATOR
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_15Kuga_CD
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_11_14edge
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_11_14edge_CD
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_16Corsair_CD
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_16Corsair
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F150_Auto
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F150_CD_Manaual
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F150_Manual
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_NEWJNH
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_21_TOURNEO
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F150_L
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F150_M
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F150_H
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F250_L
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F250_M
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F250_H
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F350_L
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F350_M
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F350_H
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18MusTang_L
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18MusTang_M
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18MusTang_H
								&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_16_EXPLORER_P
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_Present_Raptor
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_20_Present_Escape
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_Present_TAURUS
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_Present_SMAX
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_14_21KA
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_22_TRANSIT
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_20TOURNEO
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16_19_Ranger
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_FOCUS
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_FRS
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_23Shaker
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_HLZ
								&&CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_13_17YB
						) {
							return;
						}

						layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
						layout_360_ctrl.setVisibility(View.VISIBLE);
						layout_360_ctrl=null;
						ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
						if(CanApp.getCanBusType()== AutoCanBusType.eCBT_HW_FORD_18_RUIJIE
								|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_LO
								|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_HI
								|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19MKZ
								|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18MKZ
								|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19NAVIGATOR
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15Kuga_CD
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_11_14edge
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_11_14edge_CD
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair_CD
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Manaual
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Auto
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Manual
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_NEWJNH
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_21_TOURNEO
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_L
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_M
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_H
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_L
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_M
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_H
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_L
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_M
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_H
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_L
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_M
								|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_H){
							camera_close.setVisibility(View.VISIBLE);
						}else{
							camera_close.setVisibility(View.GONE );
						}
						camera_close=null;
						imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
						imgv.setVisibility(View.GONE);
						Button btn_temp;
						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);

						if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair_CD
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair){
							btn_temp.setVisibility(View.GONE);
						}else {
							btn_temp.setVisibility(View.VISIBLE);
						}

						if(mCanbusData.getStatus_fj()==1) {
							btn_temp.setText(R.string.hw_ford_fj_open);
						}else {
							btn_temp.setText(R.string.hw_ford_fj_close);
						}

						btn_temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
						btn_temp.setVisibility(View.VISIBLE );

						if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Manaual
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Auto
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Manual
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_L
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_M
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_H
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_L
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_M
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_H
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_L
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_M
							|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_H ){
							btn_temp.setVisibility(View.GONE);
						}else {
							btn_temp.setVisibility(View.VISIBLE);
						}

						if(mCanbusData.getStatus_gj()==1) {
							btn_temp.setText(R.string.hw_ford_gj_open);
						}else {
							btn_temp.setText(R.string.hw_ford_gj_close);
						}


						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
						btn_temp.setText(getStr(R.string.str_baic_front));
						btn_temp.setVisibility(View.GONE);

						if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_L
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_M
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_H
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_L
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_M
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_H) {
							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
							btn_temp.setText(getStr(R.string.kia_po_back));
							if( mBackFlag == 1 ) {
								btn_temp.setVisibility(View.VISIBLE);
							}else {
								btn_temp.setVisibility(View.GONE);
							}

							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
							btn_temp.setText("<-");
							if( mLeftFlag == 1 ) {
								btn_temp.setVisibility(View.VISIBLE);
							}else {
								btn_temp.setVisibility(View.GONE);
							}

							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
							btn_temp.setText("->");
							if( mRightFlag == 1 ) {
								btn_temp.setVisibility(View.VISIBLE);
							}else {
								btn_temp.setVisibility(View.GONE);
							}

							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
							btn_temp.setText(getStr(R.string.raz_chAn_cam_vision) + mVideoType);
							if( mVideoFlag == 1 ) {
								btn_temp.setVisibility(View.VISIBLE);
							}else {
								btn_temp.setVisibility(View.GONE);
							}
						}else {
							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
							btn_temp.setVisibility(View.GONE );

							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
							btn_temp.setVisibility(View.GONE );

							btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
							btn_temp.setVisibility(View.GONE );
						}

						btn_temp=null;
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

		front_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		front_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		bk_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
	}

	byte[]  carTypeData;
	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		byte[] carTypeData = new byte[4];
		carTypeData[0] = 0x02;
		carTypeData[1] = 0x24;
		carTypeData[2] = 0x00;
		carTypeData[3] = 0x03;

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD) {
			carTypeData[2] = 0x20;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_13_17YB) {
			carTypeData[2] = 0x1E;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_YH) {
			carTypeData[2] = 0x1D;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_NEWJNH) {
			carTypeData[2] = 0x1C;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_HLZ) {
			carTypeData[2] = 0x16;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_FRS) {
			carTypeData[2] = 0x15;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_RJ) {
			carTypeData[2] = 0x14;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_FOCUS) {
			carTypeData[2] = 0x09;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_OLDJNH) {
			carTypeData[2] = 0x05;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_21_TOURNEO) {
			carTypeData[2] = 0x0A;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_22_TRANSIT) {
			carTypeData[2] = 0x0B;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_12_18Focus_Europe) {
			carTypeData[2] = 0x0C;
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_Present_Raptor) {
			carTypeData[2] = 0x21;
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_19_FOCUS) {
			carTypeData[2] = 0x22;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_RUIJIE){
			carTypeData[2] = 0x14;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_LO){
			carTypeData[2] = 0x23;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_HI){
			carTypeData[2] = 0x24;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19MKZ){
			carTypeData[2] = 0x25;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18MKZ){
			carTypeData[2] = 0x26;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19NAVIGATOR){
			carTypeData[2] = 0x27;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_15Kuga_CD){
			carTypeData[2] = 0x28;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_11_14edge){
			carTypeData[2] = 0x29;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_11_14edge_CD){
			carTypeData[2] = 0x2A;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_19CONTINENTAI){
			carTypeData[2] = 0x2B;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_23Shaker){
			carTypeData[2] = 0x2C;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair){
			carTypeData[2] = 0x2D;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair_CD){
			carTypeData[2] = 0x2E;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Manual
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_L){
			carTypeData[2] = 0x2F;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Manaual
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto){
			carTypeData[2] = 0x30;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16_EXPLORER_P){
			carTypeData[2] = 0x31;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_M){
			carTypeData[2] = 0x32;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_H){
			carTypeData[2] = 0x33;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_L){
			carTypeData[2] = 0x34;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_M){
			carTypeData[2] = 0x35;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_H){
			carTypeData[2] = 0x36;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_L){
			carTypeData[2] = 0x37;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_M){
			carTypeData[2] = 0x38;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_H){
			carTypeData[2] = 0x39;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_14_21KA){
			carTypeData[2] = 0x40;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_Present_SMAX){
			carTypeData[2] = 0x41;
		} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_Present_TAURUS){
			carTypeData[2] = 0x42;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_20_Present_Escape){
			carTypeData[2] = 0x43;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_20TOURNEO){
			carTypeData[2] = 0x44;
		} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_L){
			carTypeData[2] = 0x3A;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_M){
			carTypeData[2] = 0x3B;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_H){
			carTypeData[2] = 0x3C;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_12_15_Ranger||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_12RANGER){
			carTypeData[2] = 0x3D;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16_19_Ranger){
			carTypeData[2] = 0x3E;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_JMC_FUSHUN){
			carTypeData[2] = 0x50;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_06_10Explorer_L||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_08_12Escape_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_06_09Fusion_L||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_06_10Edge_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_04_12F150_L||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_04_12F250_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_05_09Mustang_L||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_03_14Expedition_L){
			carTypeData[2] = 0x45;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_06_10Explorer_M||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_08_12Escape_M
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_06_09Fusion_M||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_06_10Edge_M
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_04_12F150_M||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_04_12F250_M
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_05_09Mustang_M||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_03_14Expedition_M){
			carTypeData[2] = 0x46;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_06_10Explorer_H||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_08_12Escape_H
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_06_09Fusion_H||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_06_10Edge_H
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_04_12F150_H||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_04_12F250_H
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_05_09Mustang_H||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_03_14Expedition_H){
			carTypeData[2] = 0x47;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_19Edge_DWS_Panel){
			carTypeData[2] = 0x48;
		}
		sendCmdToCan(carTypeData, 4);

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Manaual
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Manual) {
			sendStringCmd("022A0500");
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Auto){
			sendStringCmd("022A0600");
		}
	}
	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_RUIJIE) {
			return Ruijie_menu;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_LO
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_HI){
			return Everest_menu;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18MKZ//MKC
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19NAVIGATOR
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19CONTINENTAI
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Manaual
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto){
			return Lincoin_menu;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19MKZ){
			return Lincoin_menu_noCd;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18F150_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Manual
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_M
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_H
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_M
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_H
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_M
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_H
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_L
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_M
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_H
		){
			return menu_F150;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair_CD){
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair){
				menu_Corsair[5][0]=0;
				menu_Corsair[6][0]=0;
			}
			return menu_Corsair;
		} else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_FOCUS||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_12RANGER){
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_12RANGER){
				menu_set_sync[4][0]=0;
				menu_set_sync[5][0]=0;
			}
			return menu_set_sync;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_15Kuga_CD||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_YH){
			return menu_15kuga;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_11_14edge_CD){
			menu_15kuga[6][0] = 0;
			return menu_15kuga;
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_11_14edge){
			menu_15kuga[4][0] = 0;
			menu_15kuga[6][0] = 0;
			return menu_15kuga;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_NEWJNH
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_21_TOURNEO){
			return GM_Menu_air_eq;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16_EXPLORER_P) {
			return menu_EXPLORER_P;
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_13_17YB||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_23Shaker||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_FRS||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_RJ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16_19_Ranger||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_12_18Focus_Europe||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_12_15_Ranger||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_20TOURNEO||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_14_21KA||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_22_TRANSIT||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_Present_SMAX||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_Present_TAURUS||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_20_Present_Escape||
				CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_Present_Raptor||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_19_FOCUS
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_HLZ){
				if (CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_FORD_13_17YB){
					FORD_Menu[3][0]=0;
				}
				if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_HLZ){
					FORD_Menu[4][0]=0;
				}
				return FORD_Menu;
		} else {
			return GM_Menu;
		}
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null){
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class
					.getName());
		}
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class
					.getName());
		}
		if (imageID == R.drawable.can_eq) {
			canActivity.switchFragment(FordEQFragment.class
					.getName());
		}
		if(imageID == R.drawable.can_cd) {
			canActivity.switchFragment(HiworldFordCdFragment.class.getName());
		}
		if(imageID == R.drawable.can_radio) {
			canActivity.switchFragment(HiworldFordRadioFragment.class.getName());
		}
		if(imageID == R.drawable.can_panorama){
			handle360Video(true);
		}
		if (imageID == R.drawable.can_car_pc) {
			canActivity.switchFragment(SyncFragment.class.getName());
		}
		if(imageID == R.drawable.can_info){
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		if(imageID == R.drawable.can_cabin_n){
			canActivity.switchFragment(FordChairSettingFragment.class.getName());
		}else if(imageID == R.drawable.can_tpms) {
			((CanActivity) canActivity).switchFragment(TpmsFragment.class.getName());
		}
		if (imageID == R.drawable.can_warn) {
			canActivity.switchFragment(WarnFragment.class.getName());
		}
		if (imageID == R.drawable.can_tpms) {
			((CanActivity) canActivity)
					.switchFragment(TpmsFragment.class
							.getName());
		}
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new HWCanBusData_ford();
		}
		return mCanbusData;
	}

	String old_data_door="";
	String old_carinfo="";
	private byte [] pannelArr=null;
	private byte [] airArr=null;
	private byte [] knobArr=null;
	private byte [] carinfo_arr=null;

	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[1])
		{
			case 0x11:
				if(!Util.checkDiff(pData,carinfo_arr,pData[0],2))
				{
					return false;
				}
				ReadCarInfo( pData,  size);
				readCarInfo( pData,  size);
				carinfo_arr=pData;
				break;
			case 0x12:
				if(old_data_door.equals(ConvertHelper.byte2HexString(pData)))
				{
					return false;
				}
				ReadDoorInfo(pData, size);
				readCarInfo( pData,  size);
				old_data_door=ConvertHelper.byte2HexString(pData);
				break;
			case 0x21:
				if(!Util.checkDiff(pData,pannelArr,pData[0],2))
				{
					return false;
				}
				release_type=2;
				if((pData[3] & 0xff) == 1){
					press_type=2;
					panelClick(pData[2] & 0xFF);
				}else{
					handleSWCRelease(mCurrentSWCKeyCode);
				}
				pannelArr=pData;
				break;
			case 0x22:
				if(!Util.checkDiff(pData,knobArr,pData[0],2))
				{
					return false;
				}
				knobArr=pData;
				ReadKnob(pData, size);
				break;
			case 0x23:
				readAirSetting(pData,size);
				break;
			case 0x31:
				if(!Util.checkDiff(pData,airArr,pData[0],2)) {
					return false;
				}
				ReadAirInfo(pData, size);
				airArr=pData;

				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);

				break;
			case 0x32:
				readCarInfo( pData,  size);
				break;
			case 0x41:
				if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_LO
						||CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_18_EVEREST_HI){
					ReadRadarSideInfo(pData);
				}else {
					ReadRadarInfo(pData, size);
				}
				break;
			case (byte) 0xF0:
				updateVersionInfo(mCanbusData,pData, size);
				break;
			case (byte) 0x94:
			case 0x67:
			case (byte) 0x85:
			case (byte) 0xE8:
			case (byte) 0x62:
			case (byte) 0x61:
				ReadSettingInfo(pData, size);
				break;
			case 0x68:
				ReadTempUnit(pData, size);
				break;
			case 0x13:
				ReadTimeAndMile(pData, size);
				break;
			case (byte)0xA6:
				readEQInfo(pData, size);
				break;
			case (byte) 0xA5:
			case (byte) 0xAE:
				readCDInfo(pData);
				break;
			case (byte) 0x84:
			case (byte) 0x88:
				readRadioInfo(pData);
				break;
			case (byte) 0xD0:
			case (byte) 0xD2:
			case (byte) 0xD3:
				readSyncInfo(pData);
				break;
			case (byte) 0xE0://智能语音
				readSyncSpeech(pData);
				break;
			case 0x48:
				ReadTpmsInfo(pData,size);
				break;
			case 0x74:
				ReadWarnInfo(pData,size);
				break;
		}
		return false;
	}

	ArrayList<IWarnItem> warnList = null;
	IWarnItem warnItem = null;

	private void ReadWarnInfo(byte[] pData, int size){
		if (warnList == null) {
			warnList = new ArrayList<IWarnItem>();
		}
		warnList.clear();
		if (Util.getData(pData[2],0)==0x01){
			addWarnItem(getStr(R.string.dj_ford_warn19));

		}
		if (Util.getData(pData[2],1)==0x01) {
			addWarnItem(getStr(R.string.dj_ford_warn26));

		}
		if (Util.getData(pData[3],0)==0x01) {
			addWarnItem(getStr(R.string.FordWarning7_0));

		}
		if (Util.getData(pData[3],1)==0x01) {
			addWarnItem(getStr(R.string.FordWarning4_4));

		}
		if (Util.getData(pData[3],2)==0x01) {
			addWarnItem(getStr(R.string.FordWarning7_0));

		}
		if (Util.getData(pData[4],0)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_left_f_door_unlock_ok));

		}
		if (Util.getData(pData[4],1)==0x01) {
			addWarnItem(getStr(R.string.hw_front_left_r_door_unlock_ok));

		}
		if (Util.getData(pData[4],2)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_right_f_door_unlock_ok));

		}
		if (Util.getData(pData[4],3)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_right_r_door_unlock_ok));

		}
		if (Util.getData(pData[4],4)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_rear_door_unlock_ok));

		}
		if (Util.getData(pData[4],5)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_front_door_unlock_ok));

		}
		if (Util.getData(pData[4],6)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_left_f_door_unlock));

		}
		if (Util.getData(pData[4],7)==0x01) {
			addWarnItem(getStr(R.string.hw_front_left_r_door_unlock));

		}
		if (Util.getData(pData[5],0)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_right_f_door_unlock));

		}
		if (Util.getData(pData[5],1)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_right_r_door_unlock));

		}
		if (Util.getData(pData[5],2)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_rear_door_unlock));

		}
		if (Util.getData(pData[5],3)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_front_door_unlock));

		}
		if (Util.getData(pData[5],4)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_clo_r_door_bk_key));

		}
		if (Util.getData(pData[6],0)==0x01) {
			addWarnItem(getStr(R.string.FordWarning6_7));
		}
		if (Util.getData(pData[6],1)==0x01) {
			addWarnItem(getStr(R.string.FordWarning4_5));
		}
		if (Util.getData(pData[6],2)==0x01) {
			addWarnItem(getStr(R.string.FordWarning5_7));
		}
		if (Util.getData(pData[6],3)==0x01) {
			addWarnItem(getStr(R.string.FordWarning4_1));
		}
		if (Util.getData(pData[6],4)==0x01) {
			addWarnItem(getStr(R.string.FordWarning4_0));
		}
		if (Util.getData(pData[6],5)==0x01) {
			addWarnItem(getStr(R.string.FordWarning5_5));
		}
		if (Util.getData(pData[6],6)==0x01) {
			addWarnItem(getStr(R.string.FordWarning5_6));
		}
		if (Util.getData(pData[7],0)==0x01) {
			addWarnItem(getStr(R.string.FordWarning3_0));

		}
		if (Util.getData(pData[7],1)==0x01) {
			addWarnItem(getStr(R.string.FordWarning3_1));

		}
		if (Util.getData(pData[7],2)==0x01) {
			addWarnItem(getStr(R.string.FordWarning1_2));
		}
		if (Util.getData(pData[7],3)==0x01) {
			addWarnItem(getStr(R.string.FordWarning1_1));
		}
		if (Util.getData(pData[7],4)==0x01) {
			addWarnItem(getStr(R.string.FordWarning0_6));
		}
		if (Util.getData(pData[7],5)==0x01) {
			addWarnItem(getStr(R.string.FordWarning0_3));
		}
		if (Util.getData(pData[7],6)==0x01) {
			addWarnItem(getStr(R.string.FordWarning0_5));
		}
		if (Util.getData(pData[7],7)==0x01) {
			addWarnItem(getStr(R.string.FordWarning0_4));
		}
		if (Util.getData(pData[8],0)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_auto_wiper_light_err));
		}
		if (Util.getData(pData[8],1)==0x01) {
			addWarnItem(getStr(R.string.FordWarning5_3));
		}
		if (Util.getData(pData[8],2)==0x01) {
			addWarnItem(getStr(R.string.FordWarning5_4));
		}
		if (Util.getData(pData[8],3)==0x01) {
			addWarnItem(getStr(R.string.FordWarning1_6));
		}
		if (Util.getData(pData[8],4)==0x01) {
			addWarnItem(getStr(R.string.FordWarning5_2));
		}
		if (Util.getData(pData[9],0)==0x01) {
			addWarnItem(getStr(R.string.FordWarning0_2));
		}
		if (Util.getData(pData[9],1)==0x01) {
			addWarnItem(getStr(R.string.FordWarning0_1));
		}
		if (Util.getData(pData[9],2)==0x01) {
			addWarnItem(getStr(R.string.FordWarning6_5));
		}
		if (Util.getData(pData[9],3)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_null_p_boot));
		}
		if (Util.getData(pData[9],4)==0x01) {
			addWarnItem(getStr(R.string.hw_ford_step_brake_boot_ok));
		}
		if (Util.getData(pData[9],5)==0x01) {

		}
		if (Util.getData(pData[9],6)==0x01) {
			addWarnItem(getStr(R.string.FordWarning6_0));
		}
		if (Util.getData(pData[9],7)==0x01) {
			addWarnItem(getStr(R.string.FordWarning0_7));
		}
		if (Util.getData(pData[10],2)==0x01) {
			addWarnItem(getStr(R.string.FordWarning7_4));
		}
		if (Util.getData(pData[10],3)==0x01) {
			addWarnItem(getStr(R.string.FordWarning7_4));
		}
		if (Util.getData(pData[10],4)==0x01) {
			addWarnItem(getStr(R.string.FordWarning7_6));
		}
		if (Util.getData(pData[10],5)==0x01) {
			addWarnItem(getStr(R.string.FordWarning7_7));

		}
		if (Util.getData(pData[10],6)==0x01) {
			addWarnItem(getStr(R.string.FordWarning4_6));
		}
		if (Util.getData(pData[11],0)==0x01) {
			addWarnItem(getStr(R.string.FordWarning1_3));
		}
		if (Util.getData(pData[11],3)==0x01) {
			addWarnItem(getStr(R.string.FordWarning6_6));
		}
		if (Util.getData(pData[11],4)==0x01) {
			addWarnItem(getStr(R.string.FordWarning6_3));
		}
		if (Util.getData(pData[11],5)==0x01) {
			addWarnItem(getStr(R.string.FordWarning5_0));
		}
		if (Util.getData(pData[11],6)==0x01) {
			addWarnItem(getStr(R.string.FordWarning4_3));
		}
		if (Util.getData(pData[11],7)==0x01) {
			addWarnItem(getStr(R.string.FordWarning2_7));
		}
		mCanbusData.setWarnList(warnList);
		mCanbusData.setRefreshType(CanBaseData.CanWanrType);
		NotifyUI(mCanbusData,0);
	}

	public void addWarnItem(String warn){
		if (warnList==null){
			warnList=new ArrayList<>();
		}
		warnItem=new WarnItem();
		warnItem.setTitle(warn);
		warnList.add(warnItem);
		warnItem = null;
	}


	@Override
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	float barTemp;
	int tempTemp;
	private void ReadTpmsInfo(byte[] pData, int size) {
		//左前胎压处理
		tpmsList.clear();

		//String pressMsg = "";
		if (Util.get2byteToInt(pData[4],pData[5]) == 0xffff){
			front_left_tpms.setPressureStr("--");
		}else {
			front_left_tpms.setPressureStr(String.format("%.2f",Util.get2byteToInt(pData[4],pData[5])*0.1f)+" kpa");
		}
//		front_left_tpms.setTempStr(dealTheTemp(pData[2])+"℃");
		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		//front_left_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(front_left_tpms);

		//pressMsg = "";
		if (Util.get2byteToInt(pData[6],pData[7]) == 0xffff){
			front_right_tpms.setPressureStr("--");
		}else {
			front_right_tpms.setPressureStr(String.format("%.2f",Util.get2byteToInt(pData[6],pData[7])*0.1f)+" kpa");
		}
//		front_right_tpms.setTempStr(dealTheTemp(pData[3])+"℃");
		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		//front_right_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(front_right_tpms);

		//pressMsg = "";
		if (Util.get2byteToInt(pData[8],pData[9]) == 0xffff){
			rear_left_tpms.setPressureStr("--");
		}else {
			rear_left_tpms.setPressureStr(String.format("%.2f",Util.get2byteToInt(pData[8],pData[9])*0.1f)+" kpa");
		}
//		rear_left_tpms.setTempStr(dealTheTemp(pData[4])+"℃");
		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		//rear_left_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(rear_left_tpms);

		//pressMsg = "";
		if (Util.get2byteToInt(pData[10],pData[11]) == 0xffff){
			rear_right_tpms.setPressureStr("--");
		}else {
			rear_right_tpms.setPressureStr(String.format("%.2f",Util.get2byteToInt(pData[10],pData[11])*0.1f)+" kpa");
		}
//		rear_right_tpms.setTempStr(dealTheTemp(pData[5])+"℃");
		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		//rear_right_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(rear_right_tpms);


		//pressMsg = "";
//		bk_tpms.setPressureStr("_._");
//		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
		//bk_tpms.setTyrePressMsg(pressMsg);
//		tpmsList.add(bk_tpms);

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}


	private void readAirSetting(byte[] pData, int size){
		itemAirSetting.setItemIndex( 2* ((pData[2] & 0xff) - 1) + ((pData[3] & 0xff) - 1) );

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadCamStatus(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(Util.getData(pData[2], 0, 0)==1)
		{
			mCanbusData.setStatus_fj(1);
		}else {
			mCanbusData.setStatus_fj(0);
		}

		if(Util.getData(pData[2], 1, 1)==1) {
			mCanbusData.setStatus_gj(1);
		}else {
			mCanbusData.setStatus_gj(0);
		}

		mHandler.sendEmptyMessage(CHANG_BG);
	}

	int old_knob=0;
	private void ReadKnob(byte[] pData, int size) {
		// TODO Auto-generated method stub

		switch(pData[2])
		{
			case 1:
				if(pData[3]-old_knob>0)
				{
					old_knob=Math.abs(pData[3]-old_knob);
					goToOffset(old_knob,  OpandoraKeyIndex.KEY_VOL_ADD);
				} else if(pData[3]-old_knob<0)
				{
					old_knob=Math.abs(pData[3]-old_knob);
					goToOffset(old_knob ,  OpandoraKeyIndex.KEY_VOL_DEC);
				}

				break;
			case 2:
			case 3:
			case 4:
			case 5:
				if (pData[3] - old_knob > 0) {
					old_knob = Math.abs(pData[3] - old_knob);
					goToOffset(old_knob, OpandoraKeyIndex.KEY_SEEK_DOWN);

				} else if (pData[3] - old_knob < 0) {
					old_knob = Math.abs(pData[3] - old_knob);
					goToOffset(old_knob, OpandoraKeyIndex.KEY_SEEK_UP);
				}
				break;
		}
		old_knob = pData[3];
	}

	@Override
	public void goToOffset(int counter,int keyCode) {
		for(int i=0;i<counter;i++)
		{
			PerformSWCKey(keyCode);
		}
	}
	/**
	 * @param pData
	 * @param size
	 */
	String year=null;
	String month=null;
	String day=null;
	String hour=null;
	String min=null;
	String sec=null;
	String time=null;
	String mile=null;
	private void ReadTimeAndMile(byte[] pData, int size) {
		// TODO Auto-generated method stub
		year="20"+String.format("%02d", Util.get1byteToShort(pData[2]));
		LogUtil.i(TAG, "year "+year);
		month=""+Util.get1byteToShort(pData[3]);
		LogUtil.i(TAG, "month "+month);
		day=""+Util.get1byteToShort(pData[4]);
		LogUtil.i(TAG, "day "+day);
		hour=""+Util.get1byteToShort(pData[5]);
		LogUtil.i(TAG, "hour "+hour);
		min=""+String.format("%02d", Util.get1byteToShort(pData[6]));
		LogUtil.i(TAG, "min "+min);
		sec=""+String.format("%02d", Util.get1byteToShort(pData[7]));
		LogUtil.i(TAG, "sec "+sec);
		time=year+"Y"+month+"M"+day+"D"+hour+":"+min+":"+sec;
		mile=""+Util.get3byteToInt(pData[8], pData[9], pData[10]);
		LogUtil.i(TAG, "time  "+time);
		LogUtil.i(TAG, "mile  "+mile);

		mCanbusData.getCarInfoBean().setStr_time(time);
		mCanbusData.getCarInfoBean().setStr_mile(mile);

	}

	/**
	 * @param pData
	 * @param size
	 */
	int tempUnit=1;//默认 1：摄氏度。0：华摄氏度
	private void ReadTempUnit(byte[] pData, int size) {
		// TODO Auto-generated method stub
		tempUnit=Util.getData(pData[3], 4, 4);
		item_temp.setItemIndex(tempUnit);

		itemBeepCtrl.setItemIndex(Util.getData(pData[3],0));

		item_rear_media_headphone.setItemIndex(Util.getData(pData[3],1));
		item_rear_media_ctrl.setItemIndex(Util.getData(pData[3],2));

		InitSetting();

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	private int mVideoFlag = 1;
	private int mVideoType = 0;
	private int mBackFlag = 1;
	private int mLeftFlag = 1;
	private int mRightFlag = 1;
	private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if((pData[1]&0xff)==0x94)
		{
			if(pData[2]>0&&pData[2]<=2)
			{
				item_language.setItemIndex(pData[2]-1);
			}else if(pData[2] == 0x05){
				item_language.setItemIndex(2);
			}else if(pData[2] == 0x07){
				item_language.setItemIndex(3);
			}else if(pData[2] == (byte)0x1B){
				item_language.setItemIndex(4);
			}
		}

		if(pData[1]==0x67)
		{
			item_light.setItemIndex(Util.getData(pData[3], 0, 0));
			item_env_light.setItemIndex(Util.getData(pData[3], 1, 1));
			item_mile_unit.setItemIndex(Util.getData(pData[3], 2, 2));
			item_msg.setItemIndex(Util.getData(pData[3], 3, 3));
			item_warn.setItemIndex(Util.getData(pData[3], 4, 4));
		}

		if(pData[1]==0x61 && (pData[4] != (byte)0xFF) ){
			item_envlight_color.setItemIndex(pData[4]&0xFF);
			item_6F16.setItemIndex(Util.getData(pData[2],4));
			item_6F17.setItemIndex(Util.getData(pData[2],5));
			item_upgradeMode.setItemIndex(Util.getData(pData[2],0));
			item_volumeChange.setItemIndex(Util.getData(pData[2],1));
			item_0x6F02.setItemIndex(Util.get1byteToShort(pData[11]));
			item_0x6F02.setShowValue(Util.get1byteToShort(pData[11])+"");

			mCanbusData.driverL = Util.getData(pData[7],4,7) + 1;
			mCanbusData.driverM = Util.getData(pData[7],0,3) + 1;
			mCanbusData.driverH = Util.getData(pData[8],4,7) + 1;
			mCanbusData.driverBackStatus = Util.getData(pData[8],2,3);
			mCanbusData.driverLowStatus = Util.getData(pData[8],0,1);

			mCanbusData.copilotL = Util.getData(pData[9],4,7) + 1;
			mCanbusData.copilotM = Util.getData(pData[9],0,3) + 1;
			mCanbusData.copilotH = Util.getData(pData[10],4,7) + 1;
			mCanbusData.copilotBackStatus = Util.getData(pData[10],2,3);
			mCanbusData.copilotLowStatus = Util.getData(pData[10],0,1);

			mCanbusData.setRefreshType(CanBaseData.CanSeatMassage);
			NotifyUI(mCanbusData, 0);
		}


		if((pData[1]&0xff)==0x85) {
			item_sport.setItemIndex(Util.getData(pData[3], 0, 0));
			itemElectronicCtrl.setItemIndex(Util.getData(pData[3], 1,2));
			itemResetPressure.setItemIndex(Util.getData(pData[3], 3));
			itemHillStartAssist.setItemIndex(Util.getData(pData[3], 4));
			itemRainSensor.setItemIndex(Util.getData(pData[3], 5));
		}

		if((pData[1]&0xff)==0xE8) {

			mVideoFlag = Util.getData(pData[2],6,7);
			mBackFlag = Util.getData(pData[2],5);
			mLeftFlag = Util.getData(pData[3],4,5);
			mRightFlag = Util.getData(pData[3],6,7);
			mVideoType = Util.getData(pData[3],0,3);

			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_L
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_M
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_H
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_L
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_M
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_H) {
				mHandler.sendEmptyMessage(videoFlag);
			}

			item_camera.setItemIndex(Util.getData(pData[4], 0, 0));
			item_0xF20A.setItemIndex(Util.getData(pData[2], 2, 2));
			item_0xF20B.setItemIndex(Util.getData(pData[2], 3, 3));
			item_0xF20D.setItemIndex(Util.getData(pData[2],4));
			ReadCamStatus(pData, size);
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_RUIJIE
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_19CONTINENTAI
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Auto
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Manaual
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Manual
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_L
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_M
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_H
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_L
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_M
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_H
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_L
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_M
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_H) {
				Read360Info(pData, size);
			}
		}
		InitSetting();

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	ISettingItem item_language ;
	ISettingItem item_light;
	ISettingItem item_sport;

	ISettingItem itemElectronicCtrl;
	ISettingItem itemResetPressure;
	ISettingItem itemHillStartAssist;
	ISettingItem itemRainSensor;

	ISettingItem item_temp;
	ISettingItem itemBeepCtrl;
	ISettingItem item_camera;

	ISettingItem item_rear_media_headphone=new SettingItem();
	ISettingItem item_rear_media_ctrl=new SettingItem();
	//可视泊车辅助预警
	ISettingItem item_0xF20A;
	//车辅线
	ISettingItem item_0xF20B;

	ISettingItem item_0xF20C;
	//原车雷达开关
	ISettingItem item_0xF20D;

	ISettingItem item_env_light;
	ISettingItem item_mile_unit;
	ISettingItem item_msg;
	ISettingItem item_warn;
	//氛围灯亮度
	ISettingItem item_0x6F02;
	ISettingItem item_envlight_color;

	ISettingItem item_upgradeMode;
	ISettingItem item_volumeChange;
	ISettingItem item_6F16;
	ISettingItem item_6F17;
	ArrayList<ISettingItem> privateList;

	ISettingItem itemAirSetting;

	IMenuItem menuPrivate ;
	ArrayList<IMenuItem> allMenu;

	private void InitSetting()
	{
		//init setting data
		if(allMenu==null)
		{
			allMenu=new ArrayList<IMenuItem>();
			item_language=new SettingItem();
			item_light=new SettingItem();
			item_sport=new SettingItem();
			itemElectronicCtrl=new SettingItem();
			itemResetPressure=new SettingItem();
			itemHillStartAssist=new SettingItem();
			itemRainSensor=new SettingItem();
			item_temp=new SettingItem();
			itemBeepCtrl = new SettingItem();
			item_camera=new SettingItem();
			item_0xF20A=new SettingItem();
			item_0xF20B=new SettingItem();
			item_0xF20C = new SettingItem();
			item_0xF20D=new SettingItem();
			item_env_light=new SettingItem();
			item_mile_unit=new SettingItem();
			item_msg=new SettingItem();
			item_warn=new SettingItem();
			item_0x6F02=new SettingItem();
			item_envlight_color=new SettingItem();
			item_upgradeMode = new SettingItem();
			item_volumeChange = new SettingItem();
			itemAirSetting = new SettingItem();
			item_6F16 = new SettingItem();
			item_6F17 = new SettingItem();
			privateList=new ArrayList<ISettingItem>();
			menuPrivate=new MenuItem();

			item_language.setItemIndex(1);
			item_sport.setItemIndex(1);
			item_temp.setItemIndex(1);
		}

		item_language.setItemTitle(getStr(R.string.hw_gm_private_language));
		String[][] str_language=
				{{getStr(R.string.English),getStr(R.string.Chinese),getStr(R.string.French),getStr(R.string.Spanish),getStr(R.string.ChineseTW)}
						,{"029A0101","029A0102","029A0105","029A0107","029A011B"}};
		item_language.setItemDialogStr(str_language);

		item_light.setItemTitle(getStr(R.string.hw_ford_light));
		String[][] str_light=
				{{getStr(R.string.hw_ford_twinkle_1),getStr(R.string.hw_ford_twinkle_3)}
						,{"026C0300","026C0301"}};
		item_light.setItemDialogStr(str_light);

		item_sport.setItemTitle(getStr(R.string.hw_ford_pull_ctrl));
		String[][] str_sport=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"028A0300","028A0301"}};
		item_sport.setItemDialogStr(str_sport);

		itemElectronicCtrl.setItemTitle(getStr(R.string.str_electronic_stability_ctrl));
		String[][] strElectronicCtrl =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open), getStr(R.string.letin_sport_mode)}
						,{"028A0400","028A0401","028A0402"}};
		itemElectronicCtrl.setItemDialogStr(strElectronicCtrl);

		itemResetPressure.setItemTitle(getStr(R.string.tpms_reset_status));
		String[][] strResetPressure =
				{{getStr(R.string.hw_bk_no),getStr(R.string.hw_bk_yes)}
						,{"028A0500","028A0501"}};
		itemResetPressure.setItemDialogStr(strResetPressure);

		itemHillStartAssist.setItemTitle(getStr(R.string.str_hill_assist));
		String[][] strHillStartAssist =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"028A0600","028A0601"}};
		itemHillStartAssist.setItemDialogStr(strHillStartAssist);

		itemRainSensor.setItemTitle(getStr(R.string.str_rain_sensor));
		String[][] strRainSensor =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"028A0700","028A0701"}};
		itemRainSensor.setItemDialogStr(strRainSensor);

		item_temp.setItemTitle(getStr(R.string.ras_hanten_temp));
		String[][] str_temp=
				{{getStr(R.string.hw_ford_temp_f),getStr(R.string.hw_ford_temp_c)}
						,{"026D0400","026D0401"}};
		item_temp.setItemDialogStr(str_temp);

		itemBeepCtrl.setItemTitle(getStr(R.string.bnr_jp_beep_ctrl));
		String[][] strBeepCtrl =
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"026D0600","026D0601"}};
		itemBeepCtrl.setItemDialogStr(strBeepCtrl);

		item_rear_media_headphone.setItemTitle(getStr(R.string.str_rear_media_headphone));
		String[][] str_rear_media_headphone={
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"026D1100","026D1101"}
		};
		item_rear_media_headphone.setItemDialogStr(str_rear_media_headphone);

		item_rear_media_ctrl.setItemTitle(getStr(R.string.str_rear_media_ctrl));
		String[][] str_rear_media_ctrl={
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
				,{"026D1000","026D1001"}
		};
		item_rear_media_ctrl.setItemDialogStr(str_rear_media_ctrl);

		item_camera.setItemTitle(getStr(R.string.hw_ford_cam));
		String[][] str_cam=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"02F20600","02F20601"}};
		item_camera.setItemDialogStr(str_cam);

		item_0xF20A.setItemTitle(getStr(R.string.str_parking_assist_warning));
		String[][] str_0xF20A=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"02F20A00","02F20A01"}};
		item_0xF20A.setItemDialogStr(str_0xF20A);

		item_0xF20B.setItemTitle(getStr(R.string.RCheryVehicleSupportLine));
		String[][] str_0xF20B=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"02F20B00","02F20B01"}};
		item_0xF20B.setItemDialogStr(str_0xF20B);

		item_0xF20C.setItemTitle(getStr(R.string.str_baic_front)+getStr(R.string.str_to_switch));
		item_0xF20C.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		item_0xF20D.setItemTitle(getStr(R.string.jp_radar_switch));
		String[][] str_0xF20D=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"02F20D00","02F20D01"}};
		item_0xF20D.setItemDialogStr(str_0xF20D);

		item_env_light.setItemTitle(getStr(R.string.hw_ford_env_light));
		String[][] env_light=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"026C0400","026C0401"}};
		item_env_light.setItemDialogStr(env_light);

		item_mile_unit.setItemTitle(getStr(R.string.hw_ford_mile_unit));
		String[][] mile_unit=
				{{getStr(R.string.hw_ford_mile),getStr(R.string.hw_ford_kmile)}
						,{"026C0500","026C0501"}};
		item_mile_unit.setItemDialogStr(mile_unit);

		item_msg.setItemTitle(getStr(R.string.hw_ford_msg));
		String[][] ford_msg=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"026C0600","026C0601"}};
		item_msg.setItemDialogStr(ford_msg);

		item_warn.setItemTitle(getStr(R.string.hw_ford_warn));
		String[][] warn=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
						,{"026C0700","026C0701"}};
		item_warn.setItemDialogStr(warn);

		itemAirSetting.setItemTitle(getStr(R.string.airset));
		String[][] airSet = {
				{ getStr(R.string.str_mondeo_manual) + " " + getStr(R.string.str_left_air_conditioner),
				  getStr(R.string.str_mondeo_manual) + " " + getStr(R.string.str_right_air_conditioner),
				  getStr(R.string.str_mondeo_automatic) + " " + getStr(R.string.str_left_air_conditioner),
				  getStr(R.string.str_mondeo_automatic) + " " + getStr(R.string.str_right_air_conditioner),
				  getStr(R.string.str_transit_manual)+ " " + getStr(R.string.str_left_air_conditioner),
				  getStr(R.string.str_transit_manual)+ " " + getStr(R.string.str_right_air_conditioner),
				  getStr(R.string.str_transit_automatic)+ " " + getStr(R.string.str_left_air_conditioner),
				  getStr(R.string.str_transit_automatic)+ " " + getStr(R.string.str_right_air_conditioner),
						getStr(R.string.str_f150_manual)+ " " + getStr(R.string.str_left_air_conditioner),
						getStr(R.string.str_f150_manual)+ " " + getStr(R.string.str_right_air_conditioner),
				        getStr(R.string.str_f150_automatic)+ " " + getStr(R.string.str_left_air_conditioner),
						getStr(R.string.str_f150_automatic)+ " " + getStr(R.string.str_right_air_conditioner)},
				{ "022A0101","022A0102","022A0201","022A0202",
						"022A0301","022A0302","022A0401","022A0402",
						"022A0501","022A0502","022A0601","022A0602",}};
		itemAirSetting.setItemDialogStr(airSet);

		item_0x6F02.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
		String[][] str_0x0x6F02 = {
				{"0"},
				{""}};
		item_0x6F02.setItemDialogObject(str_0x0x6F02);
		item_0x6F02.setItemTitleRid(R.string.hw_chAn_atmos_light);
		item_0x6F02.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
//		item_0x6F02.setItemIndex(0);
		item_0x6F02.setItemIndexMax(100);
		item_0x6F02.setItemIndexMin(0);

		item_envlight_color.setItemTitle(getStr(R.string.hw_ford_envcolor));
		String[][] envcolor=
				{{getStr(R.string.HDF1_OFF),getStr(R.string.raise_atmos_lamp_blue1),getStr(R.string.raise_atmos_lamp_orange),
						getStr(R.string.raise_atmos_lamp_blue2), getStr(R.string.raise_atmos_lamp_red),
						getStr(R.string.raise_atmos_lamp_green), getStr(R.string.raise_atmos_lamp_blue3),
						getStr(R.string.raise_atmos_lamp_purple),},
						{"046F03000000","046F03010000","046F03020000","046F03030000","046F03040000",
								"046F03050000","046F03060000","046F03070000"}};
		String[][] envlight_color_19mkz=
				{
						{getStr(R.string.HDF1_OFF),getStr(R.string.golf_white),
								getStr(R.string.amber),getStr(R.string.ClearTurquoise),
								getStr(R.string.red),getStr(R.string.blue),
								getStr(R.string.green),getStr(R.string.orchid)},
						{"046F03000000","046F03010000","046F03020000","046F03030000","046F03040000",
								"046F03050000","046F03060000","046F03070000"}
				};

		item_upgradeMode.setItemTitle(getStr(R.string.str_iap_upgrade_mode));
		String[][] strUpgradeMode = {
				{getStr(R.string.str_protocol_box_upgrade),getStr(R.string.str_air_box_upgrade),},
				{"046F13000000","046F13010000",}
		};
		item_upgradeMode.setItemDialogStr(strUpgradeMode);

		item_volumeChange.setItemTitle(getStr(R.string.str_volume_up_down));
		String[][] strVolume = {
				{getStr(R.string.ODB_Normal),getStr(R.string.str_opposite),},
				{"046F14000000","046F14010000",}
		};
		item_volumeChange.setItemDialogStr(strVolume);

		item_6F16.setItemTitle(getStr(R.string.str_amplifier_enable));
		String[][] str16 = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),},
				{"046F16000000","046F16010000",}
		};
		item_6F16.setItemDialogStr(str16);

		item_6F17.setItemTitle(getStr(R.string.str_arrow_keys_enable));
		String[][] str17 = {
				{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),},
				{"046F17000000","046F17010000",}
		};
		item_6F17.setItemDialogStr(str17);

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_19MKZ){
			item_envlight_color.setItemDialogStr(envlight_color_19mkz);
		}else {
			item_envlight_color.setItemDialogStr(envcolor);
		}

		privateList.clear();

		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_19_FOCUS) {
			privateList=addToSettingItem(privateList, item_language);
			privateList=addToSettingItem(privateList, item_temp);
			privateList=addToSettingItem(privateList, item_camera);
			privateList=addToSettingItem(privateList, itemBeepCtrl);
			privateList=addToSettingItem(privateList, item_rear_media_headphone);
			privateList=addToSettingItem(privateList, item_rear_media_ctrl);
			privateList=addToSettingItem(privateList, item_volumeChange);
			privateList=addToSettingItem(privateList, item_0x6F02);
			privateList=addToSettingItem(privateList, item_envlight_color);
		}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_11_14edge
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_HW_FORD_11_14edge_CD){
			privateList=addToSettingItem(privateList, item_language);
			privateList=addToSettingItem(privateList, item_temp);
			privateList=addToSettingItem(privateList, item_mile_unit);
			privateList=addToSettingItem(privateList, item_volumeChange);
			privateList=addToSettingItem(privateList, item_camera);
			privateList=addToSettingItem(privateList, item_0xF20A);
			privateList=addToSettingItem(privateList, item_0xF20B);
			privateList=addToSettingItem(privateList, item_0x6F02);
			privateList=addToSettingItem(privateList, item_envlight_color);
			privateList=addToSettingItem(privateList, item_0xF20D);
		}else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_19CONTINENTAI){
			privateList=addToSettingItem(privateList, item_0x6F02);
			privateList=addToSettingItem(privateList, item_envlight_color);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Manual
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Manaual
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16Corsair_CD
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_M
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F250_H
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_M
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18F350_H
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_M
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18MusTang_H){
			privateList=addToSettingItem(privateList, item_language);
			privateList=addToSettingItem(privateList, item_temp);
			privateList=addToSettingItem(privateList, item_mile_unit);
			privateList=addToSettingItem(privateList, item_camera);
			privateList=addToSettingItem(privateList, item_0x6F02);
			privateList=addToSettingItem(privateList, item_envlight_color);
			privateList=addToSettingItem(privateList, item_0xF20A);
			privateList=addToSettingItem(privateList, item_0xF20B);
			privateList=addToSettingItem(privateList, item_volumeChange);
		} else {
			privateList=addToSettingItem(privateList, item_language);
			privateList=addToSettingItem(privateList, item_light);
			privateList=addToSettingItem(privateList, item_env_light);
			privateList=addToSettingItem(privateList, item_mile_unit);
			privateList=addToSettingItem(privateList, item_msg);
			privateList=addToSettingItem(privateList, item_warn);
			privateList=addToSettingItem(privateList, item_0x6F02);
			privateList=addToSettingItem(privateList, item_envlight_color);
			privateList=addToSettingItem(privateList, item_sport);
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_21_TOURNEO|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16_19_Ranger
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_NEWJNH|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_FRS
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_20TOURNEO|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_14_21KA
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15_Present_SMAX|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_Present_TAURUS
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_20_Present_Escape	|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_YH
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15Kuga_CD
			){
				privateList=addToSettingItem(privateList, itemElectronicCtrl);
				privateList=addToSettingItem(privateList, itemResetPressure);
				privateList=addToSettingItem(privateList, itemHillStartAssist);
				privateList=addToSettingItem(privateList, itemRainSensor);
				privateList=addToSettingItem(privateList, itemBeepCtrl);
				privateList=addToSettingItem(privateList, item_rear_media_headphone);
				privateList=addToSettingItem(privateList, item_rear_media_ctrl);
				privateList=addToSettingItem(privateList, item_volumeChange);
			}else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_22_TRANSIT ){
				privateList=addToSettingItem(privateList, itemElectronicCtrl);
				privateList=addToSettingItem(privateList, itemResetPressure);
				privateList=addToSettingItem(privateList, itemHillStartAssist);
				privateList=addToSettingItem(privateList, itemRainSensor);
			}

			privateList=addToSettingItem(privateList, item_temp);
			privateList=addToSettingItem(privateList, item_camera);
			privateList=addToSettingItem(privateList, item_0xF20A);
			privateList=addToSettingItem(privateList, item_0xF20B);
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_16_EXPLORER_P) {
				privateList = addToSettingItem(privateList, item_0xF20C);
				privateList = addToSettingItem(privateList, item_0xF20D);
			}
			privateList = addToSettingItem(privateList, item_volumeChange);
		}
		privateList = addToSettingItem(privateList, item_upgradeMode);
		privateList = addToSettingItem(privateList, itemAirSetting);
		privateList=addToSettingItem(privateList, item_6F16);
		privateList=addToSettingItem(privateList, item_6F17);
		privateList=addToSettingItem(privateList, itemBeepCtrl);
		menuPrivate.setMenuTitle(getStr(R.string.hw_gm_private_set));
		menuPrivate.setSettingItem(privateList);
		allMenu=addToMenu(allMenu, menuPrivate);
	}

	private void Read360Info(byte[] pData,int size){
		if( (pData[5] & 0xff) == 0x01){
			handle360Video(true);
		}else {
			handle360Video(false);
		}
	}

	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		mRadarVedioView.mRearLeft = GetRadarLevel(pData[2]);
		mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3]);
		mRadarVedioView.mRearMidRight =GetRadarLevel(pData[4]);
		mRadarVedioView.mRearRight =GetRadarLevel(pData[5]);
		mFrontRadarView.mRearLeft = GetRadarLevel(pData[2]);
		mFrontRadarView.mRearMidLeft = GetRadarLevel(pData[3]);
		mFrontRadarView.mRearMidRight =GetRadarLevel(pData[4]);
		mFrontRadarView.mRearRight =GetRadarLevel(pData[5]);

		mRadarVedioView.mFrontLeft = GetRadarLevel(pData[6]);
		mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[7]);
		mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[8]);
		mRadarVedioView.mFrontRight = GetRadarLevel(pData[9]);
		mFrontRadarView.mFrontLeft = GetRadarLevel(pData[6]);
		mFrontRadarView.mFrontMidLeft = GetRadarLevel(pData[7]);
		mFrontRadarView.mFrontMidRight =GetRadarLevel(pData[8]);
		mFrontRadarView.mFrontRight = GetRadarLevel(pData[9]);

		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		}
		else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}
	}

	private void ReadRadarSideInfo(byte[] pData){
		//后雷达
		mRadarVedioView.mRearLeft = calRadarDataHigh(pData[2]&0xFF, 6);
		mRadarVedioView.mRearMidLeft = calRadarDataHigh(pData[3]&0xFF, 8);
		mRadarVedioView.mRearMidRight = calRadarDataHigh(pData[4]&0xFF, 8);
		mRadarVedioView.mRearRight = calRadarDataHigh(pData[5]&0xFF, 6);
//		mRadarVedioView.mRearLeftWide = calRadarDataHigh(pData[6]);
//		mRadarVedioView.mRearLeftMidWide = calRadarDataHigh(pData[7]);
//		mRadarVedioView.mRearRightMidWide = calRadarDataHigh(pData[8]);
//		mRadarVedioView.mRearRightWide = calRadarDataHigh(pData[9]);
		//前雷达
		mRadarVedioView.mFrontLeft = calRadarDataHigh(pData[6]&0xFF, 6);
		mRadarVedioView.mFrontMidLeft = calRadarDataHigh(pData[7]&0xFF, 8);
		mRadarVedioView.mFrontMidRight = calRadarDataHigh(pData[8]&0xFF, 8);
		mRadarVedioView.mFrontRight = calRadarDataHigh(pData[9]&0xFF, 6);
		mRadarVedioView.mFrontLeftMidWide = calRadarDataHigh(pData[10]&0xFF, 6);
//		mRadarVedioView.mFrontLeftWide = calRadarDataHigh(pData[7]);
		mRadarVedioView.mFrontRightMidWide = calRadarDataHigh(pData[11]&0xFF, 6);
//		mRadarVedioView.mFrontRightMidWide = calRadarDataHigh(pData[9]);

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
	private int GetRadarLevel(int data){
		int radarData = 0;
		if(data>0&data<=7)
		{
			radarData=8-data;
		} else if(data==0)
		{
			radarData=7;
		}
		else
		{
			radarData = 8;
		}
		return radarData;
	}

	private int calRadarDataHigh(int data, int type){
		int result = 0;
		if(type == 8) {
			if (data != 0xFF) {
				result = data + 1;
			}
		}

		if(type == 6){
			if (data != 0xFF) {
				if(data < 2){
					result = 1;
				}else{
					result = data - 1;
				}
			}
		}
		return result;
	}

	/**
	 * @param pData
	 * @param size
	 */
	int outdoorData = 0;
	private int savePreRearAirInfo = -1;
	private void ReadAirInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		air_obj.airPower(Util.getData(pData[2],6,6));

		air_obj.dual(Util.getData(pData[2],2));
		air_obj.setHeatSteer(Util.getData(pData[3],5));
		air_obj.leftChairWind(Util.getData(pData[5],0, 1));
		air_obj.rightChairWind(Util.getData(pData[5],2, 3));

		air_obj.AC(Util.getData(pData[3],0,0));
		air_obj.BigAuto(Util.getData(pData[3],3,3));
		air_obj.leftChairHeat(Util.getData(pData[4],0,1));
		air_obj.rightChairHeat(Util.getData(pData[4],2,3));
		air_obj.setAutoLevel(Util.getData(pData[4], 6, 7));
		if(Util.getData(pData[3],6,6)==1) {
			air_obj.ACMax(2);
		} else {
			air_obj.ACMax(0);
		}
		air_obj.maxFront(Util.getData(pData[3],7,7));

		if(Util.getData(pData[3],4,4)==0) {
			air_obj.cycleMode(1);
		}else {
			air_obj.cycleMode(2);
		}

		air_obj.GlassFrontGlass(Util.getData(pData[3],1));
		air_obj.frontDisFog(Util.getData(pData[4],4));
		air_obj.rearDisFog(Util.getData(pData[4],5,5));
		air_obj.autoDisFog(Util.getData(pData[4],6,6));
		air_obj.windMode(dealWindMode(pData[6]));
		air_obj.windLevelMax(7);
		if(pData[7]==0x13)
		{
			//  air_obj.BigAuto(1);
		}else
		{
			// air_obj.BigAuto(0);
			air_obj.windLevel(pData[7]);
		}

		if((pData[8]&0xFF) == 0xFE){
			air_obj.setLeftTemp( "LOW");
		}else if((pData[8]&0xFF) == 0xFF){
			air_obj.setLeftTemp( "HI");
		}else{
			if(tempUnit==1)
			{
				air_obj.setLeftTemp( ""+(pData[8] & 0xFF) * 0.5f+"℃");
			}else if(tempUnit==0)
			{
				air_obj.setLeftTemp( ""+(pData[8] & 0xFF) * 0.5f+"F");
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
			if(tempUnit==1)
			{
				air_obj.setRightTemp( ""+(pData[9] & 0xFF) * 0.5f+"℃");
			}else if(tempUnit==0)
			{
				air_obj.setRightTemp( ""+(pData[9] & 0xFF) * 0.5f+"F");
			}

			if(pData[9]==0)
			{
				air_obj.setRightTemp("_._");
			}
		}

		if (outdoorData != (pData[13]&0xFF)) {
			outdoorData = pData[13] & 0xff;
			String outTemp = String.format("%.1f", ((pData[13]&0xFF)*0.5f - 40));
			if(tempUnit==1) {
				mCanbusData.outdoortemp = outTemp + getStr(R.string.Centigrade);
			}
			else if(tempUnit==0) {
				mCanbusData.outdoortemp = (((pData[13]&0xFF)*0.5f - 40)*9/5)+32 + getStr(R.string.Fahrenheit);
			}
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			return;
		}

		if(savePreRearAirInfo == -1) {
			savePreRearAirInfo = (pData[10] & 0xFF) + (pData[11] & 0xFF) + (pData[12] & 0xFF);
		}
		//readRearAirInfo
		if( savePreRearAirInfo != ((pData[10]&0xFF) + (pData[11]&0xFF) + (pData[12]&0xFF))){
			savePreRearAirInfo = (pData[10]&0xFF) + (pData[11]&0xFF) + (pData[12]&0xFF);
			air_obj_rear.setEcon(0);
			air_obj_rear.dual(0);
			air_obj_rear.maxFront(0);
			air_obj_rear.frontDisFog(0);
			air_obj_rear.rearDisFog(0);
			//后排空调锁  Util.getData(pData[10], 7)
			air_obj_rear.LockRear(Util.getData(pData[10], 7));
			air_obj_rear.airPower(Util.getData(pData[10], 6));
			air_obj_rear.windLevelMax(7);
			air_obj_rear.windLevel(pData[11]&0xFF);
			if((pData[12]&0xFF) == 0) {
				air_obj_rear.setLeftTemp("OFF");
			} else {
				air_obj_rear.setLeftTemp(pData[12] + "");
			}
			air_obj_rear.setRightTemp( "REAR");

			if (((air_obj_rear.getPowerFlag()==1)
					&&CanApp.air_show) ) {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
				mAirView_rear.Refresh();
			} else {
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
			}
			return;
		}

		//update front air
		if (( air_obj.getPowerFlag()==1)
				&&CanApp.air_show) {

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
	private int currentPanelKey=0;
	private void panelClick(int keycode) {
		// TODO Auto-generated method stub
		if(mCurrentSWCKeyCode != 0
				||mbSWCLongPress==true){
			return;
		}

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch(keycode){
			case 0x01:  //power 短按是静音 长按是power。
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
//             case 0x04:
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
//            	 break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;

//             case 0x08:
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
//            	 break;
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
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
				break;
			case 0x16:
				//	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SMART_ENTER;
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x1A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
//             case 0x1B: //up left
//             mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
//            	 break;
//             case 0x1C: //up right
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
//            	 break;
//             case 0x1D: //down left
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
//            	 break;
//             case 0x1E://down right
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
//            	 break;
			case 0x1F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x20:
			case 0x21:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x24:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x28:
				//长安挂断。短按接听。
//            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				// currentPanelKey=0x28;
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
				//mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_ENTER;
				break;
			case 0x2A: //ok 映射为 play pause
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x2B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x2C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x2D:
				mCurrentSWCKeyCode = K_BAND;
				break;
			case 0x2E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x30:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_7;
				break;
			case 0x31:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_8;
				break;
			case 0x32:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_9;
				break;
			case 0x33:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_0;
				break;
			case 0x3A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x3B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x3C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
				// mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x3D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
				//mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x3E:
				mCurrentSWCKeyCode = K_SCAN;
				break;
			case 0x3F:
				mCurrentSWCKeyCode = K_SETUP;
				break;
			case 0x40:
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x34://*键
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x35://#键
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_SETTINGS;
				break;
			case 0x36://fun1
				mCurrentSWCKeyCode = K_1;
				break;
			case 0x37:
				mCurrentSWCKeyCode = K_2;
				break;
			case 0x38:
				mCurrentSWCKeyCode = K_3;
				break;
			case 0x39:
				mCurrentSWCKeyCode = K_4;
				break;
			default:
				break;
		}
	}

	@Override
	public void handleSWCLongPress() {
		super.handleSWCLongPress();
		mSWCKeyIntervalTime = System.currentTimeMillis();
	}

	//车门数据有变化才刷新
	int old_door_data;

	private void ReadDoorInfo(byte[] pData, int size) {
		//门状态有效才显示
		if (Util.getData(pData[4], 0, 0) == 0) {
			return;
		}
		//mDoorView.mFront=Util.getData(pData[4],2,2);
		mDoorView.mFrontLeft = Util.getData(pData[4], 7, 7);
		mDoorView.mFrontRight = Util.getData(pData[4], 6, 6);
		mDoorView.mRear = Util.getData(pData[4], 3, 3);
		mDoorView.mRearLeft = Util.getData(pData[4], 5, 5);
		mDoorView.mRearRight = Util.getData(pData[4], 4, 4);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
				+ mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != pData[4]) {
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data = pData[4];
	}

	private void ReadCarInfo(byte[] pData, int size) {
		//方控
		release_type=1;
		if((pData[5] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData[4] & 0xFF);
		}else{
			handleSWCRelease(mCurrentSWCKeyCode);
		}
		if(CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_18_EVEREST_LO
				&&CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_18_EVEREST_HI
				&&CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_19MKZ
				&&CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_18MKZ
				&&CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_19NAVIGATOR
				&&CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_15Kuga_CD){
			//带全景屏蔽转角
			readAngleInfo(pData[8], pData[9]);
		}
	}
	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * 右视不显示轨迹
	 */
	private void readAngleInfo(byte dataH, byte dataL) {

//     	if(mCanbusData.getRightVideo()==1)
//    		{
//    			 CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
//    			 return ;
//    		}

		int eps = 0;
		int direction = 0;
		eps = (int) (((dataH & 0xff) * 256 + Util.get1byteToShort(dataL)));

		if (Util.getData(dataH, 7, 7) == 1) {
			direction = 1;
			eps = (65535 - eps);
			eps = eps / 10;
		} else {
			direction = -1;
			eps = eps / 10;
		}
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}

	@Override
	public void handleSWCPress(int keycode) {
		if (mCurrentSWCKeyCode != 0
				|| mbSWCLongPress == true) {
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
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x04:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				}
				break;
			case 0x28:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x05:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x06:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
					mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x08://上一曲，菜单左
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09://下一曲，菜单右
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0A://Menu,信息，静音
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x0C:
				mCurrentSWCKeyCode = K_BACKLIGHT;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x17:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x1B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x2D://MUSIC
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x30:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
				break;
			case 0x31:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x37://SET
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x62:
				mCurrentSWCKeyCode= OpandoraKeyIndex.KEY_PAUSE;
				break;
			case 0x65:
				mCurrentSWCKeyCode= OpandoraKeyIndex.KEY_RETURN;
				break;
			default:
				mCurrentSWCKeyCode = 0;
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
	public void NotifyUI(CanBaseData canbusdata, int otherSingnal) {

		CanActivity mActivity = (CanActivity) CanApp.GetInstance()
				.getActivity();
		if (mActivity != null && CanApp.mCurActivityStat != CanApp.stat_onDestroy) {
			mActivity.onProcessCanData(canbusdata, otherSingnal);
		}
	}

	private int old_play_index;

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
	                         int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {

		if (old_play_index == mCurrentIndex) {
			return;
		}

		String str_index = "";
		if (mCurrentIndex < 10) {
			str_index = "00" + mCurrentIndex;
		} else if (mCurrentIndex < 100) {
			str_index = "0" + mCurrentIndex;
		} else if (mCurrentIndex < 1000) {
			str_index = "" + mCurrentIndex;
		} else {
			str_index = "999";
		}

		if (mTotleIndex < 10) {
			str_index = str_index + "      " + "00" + mTotleIndex;
		} else if (mTotleIndex < 100) {
			str_index = str_index + "      " + "0" + mTotleIndex;
		} else if (mTotleIndex < 1000) {
			str_index = str_index + "      " + "" + mTotleIndex;
		} else {
			str_index = str_index + "      " + "999";
		}

		byte[] srcCmd = new byte[0x10];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x20;
		}
		srcCmd[0] = 0x0E;
		srcCmd[1] = (byte) 0x91;
		srcCmd[2] = 0x0D;
		srcCmd[3] = 0x02;
		sendSrcCmd(srcCmd, str_index, 4);
		srcCmd = null;
		old_play_index = mCurrentIndex;

		byte[] title_arr = new byte[0x22];
		for (int index = 0; index < title_arr.length; index++) {
			title_arr[index] = 0x00;
		}
		title_arr[0] = 0x20;
		title_arr[1] = (byte) 0x92;
		sendSrcCmdBE(title_arr, mTitle, 2);
		title_arr = null;

		byte[] mAlbum_arr = new byte[0x22];
		for (int index = 0; index < mAlbum_arr.length; index++) {
			mAlbum_arr[index] = 0x00;
		}
		mAlbum_arr[0] = 0x20;
		mAlbum_arr[1] = (byte) 0x93;
		sendSrcCmdBE(mAlbum_arr, mAlbum, 2);
		mAlbum_arr = null;

		byte[] mArtist_arr = new byte[0x22];
		for (int index = 0; index < mArtist_arr.length; index++) {
			mArtist_arr[index] = 0x00;
		}
		mArtist_arr[0] = 0x20;
		mArtist_arr[1] = (byte) 0x96;
		sendSrcCmdBE(mArtist_arr, mArtist, 2);
		mArtist_arr = null;
	}


	@Override
	public boolean RadioInfo() {
		byte[] pData = new byte[0x10];
		String sendData = null;
		if (RadioInfoData.RadioInfo_band == 0) {
			pData[2] = 0x01;
			if (RadioInfoData.RadioInfo_Freq >= 10000) {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
			} else {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		} else if (RadioInfoData.RadioInfo_band == 1) {
			pData[2] = 0x02;
			if (RadioInfoData.RadioInfo_Freq >= 10000) {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
			} else {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		} else if (RadioInfoData.RadioInfo_band == 2) {
			pData[2] = 0x03;
			if (RadioInfoData.RadioInfo_Freq >= 10000) {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
			} else {
				sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
			}
			BigDecimal bd = new BigDecimal(100);
			BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
			float freq = bdFreq.divide(bd).floatValue();
			sendData = sendData + freq;
		} else if (RadioInfoData.RadioInfo_band == 3) {
			pData[2] = 0x04;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " "
					+ RadioInfoData.RadioInfo_Freq;
		} else if (RadioInfoData.RadioInfo_band == 4) {
			pData[2] = 0x05;
			sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " "
					+ RadioInfoData.RadioInfo_Freq;
		}
		pData[0] = 0x0E;
		pData[1] = (byte) 0x91;
		pData[3] = (byte) 0x01;
		for (int i = 0; i < sendData.length(); i++) {
			pData[i + 4] = (byte) sendData.charAt(i);
		}

		if (mCurMode == AppMode.TUNER) {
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

	/*
	 *            0:null 1:down 2:horizontal 3:horizontal down 4:up 5:up down 6:up
	 *            horizontal 7:down up horizontal
	 */
	private int dealWindMode(int data) {
		switch (data) {
			case 0x01:
				return MyContants.WM_AUTO;
			case 0x02:
				return 4;

			case 0x03:
				return 1;

			case 0x5:
				return 3;

			case 0x06:
				return 2;

			case 0x0B:
				return 4;

			case 0x0C:
				return 5;

			case 0x0D:
				return 6;

			case 0x0E:
				return 7;
		}
		return 0;
	}

	@Override
	public void ModeChangCallBack(int arg0, String arg1) {
		byte[] pData = new byte[16];
		switch (arg0) {
			case AppMode.TUNER:
				RadioInfo();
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

		pData[0] = 0x0E;

		pData[1] = (byte) 0x91;

		for (int i = 3; i < 16; i++) {
			pData[i] = 0;
		}

		pData[3] = 0x02;
		sendCmdToCan(pData, pData.length);
	}

	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		old_door_data = 0;
		byte[] pData = new byte[16];
		pData[0] = 0x0E;
		pData[1] = (byte) 0x91;

		for (int i = 3; i < 16; i++) {
			pData[i] = 0;
		}

		if (AccOn == 1) {
			//pData[3]=0x02;
		} else if (AccOn == 0) //acc off
		{
			pData[2] = 0x00;
			pData[3] = 0x00;
			sendCmdToCan(pData, pData.length);
		}

	}

	@Override
	public String getStr(int str_id) {
		return context.getResources().getString(str_id);
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {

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
	}

	/**
	 * @param srcCmd 所有数据
	 * @param cmd    真实数据字符串
	 * @param offset
	 */
	public void sendSrcCmdBE(byte[] srcCmd, String cmd, int offset) {

		byte[] tem = null;
		int temp = 0;
		int i = 0;
		try {
			tem = new byte[cmd.getBytes("UTF-16BE").length];
		} catch (UnsupportedEncodingException e) {
			//// TODO Auto-generated catch block
			e.printStackTrace();
		}
		try {
			tem = cmd.getBytes("UTF-16BE");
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
	}

	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type);

		String btNum = "" + BTinfo.mBTCALLNumber;
		byte[] btinfo_arr = new byte[0x1D];
		for (int index = 0; index < btinfo_arr.length; index++) {
			btinfo_arr[index] = 0x00;
		}
		btinfo_arr[0] = 0x1B;
		btinfo_arr[1] = (byte) 0xCD;

		// 0 disconnect //1 connecting //2 disconnecting //3 connected

		if (BTinfo.state == 0) {
			btinfo_arr[2] = 6;
		} else if (BTinfo.state == 1) {
		} else if (BTinfo.state == 3) {
			btinfo_arr[2] = 0;
		}
		// 10 free //11 outgoing //12 talking //13 incoming
		if (BTinfo2.bt_status == 10) {
			btinfo_arr[2] = 0;
		} else if (BTinfo2.bt_status == 11) {
			btinfo_arr[2] = 2;
		} else if (BTinfo2.bt_status == 12) {
			btinfo_arr[2] = 4;
		} else if (BTinfo2.bt_status == 13) {
			btinfo_arr[2] = 1;
		}

//        Log.i(TAG, "BTinfo2.bt_battery " + BTinfo2.bt_battery);
//        Log.i(TAG, "BTinfo2.bt_signal " + BTinfo2.bt_signal);
		btinfo_arr[4] = (byte) (BTinfo2.bt_battery << 4 | BTinfo2.bt_signal);

		//Toast.makeText(mServiceContext, "bt "+btNum+" length "+btNum.length(), Toast.LENGTH_LONG).show();
		btNum = btNum.replace(" ", "");
		sendSrcCmdBE(btinfo_arr, btNum, 5);
		btinfo_arr = null;
	}

	private ImageButton imgv = null;
	private LinearLayout layout_360_ctrl = null;

	class ChangAnRadarOnClick implements RadarOnClick {
		@Override

		public void OnClick(View v, int value, boolean fromUser) {
			switch (v.getId()) {
				case R.id.camera_change: {
				}
				break;
				case R.id.camera_close:
					handle360Video(false);
					break;
				case R.id.crtl_360_rear:
					if (mCanbusData.getStatus_fj() == 1) {
						sendStringCmd("02F20900");
					} else {
						sendStringCmd("02F20901");
					}
					break;
				case R.id.crtl_360_front:
					if (mCanbusData.getStatus_gj() == 1) {
						sendStringCmd("02F20800");
					} else {
						sendStringCmd("02F20801");
					}
					break;
				case R.id.crtl_360_left_right:
					sendStringCmd("02F20C00");
					break;
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.crtl_360_vision_set:
					sendStringCmd("02F20D01");
					break;
				case R.id.crtl_360_left:
					sendStringCmd("02F20D02");
					break;
				case R.id.crtl_360_right:
					sendStringCmd("02F20F02");
					break;
				case R.id.ctrl_360_serven:
					byte[] cmd = new byte[4];
					cmd[0] = (byte) 0x02;
					cmd[1] = (byte) 0xF2;
					cmd[2] = (byte) 0x11;
					if(mVideoType < 9){
						cmd[3] = (byte) (mVideoType + 1);
					}else {
						cmd[3] = (byte) 0x00;
					}
					sendCmdToCan(cmd, cmd.length);
					break;
				default:
					break;
			}

			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final int DISMISS_ICON = 2;
	private static final int CHANG_BG = 1;

	private static final int videoFlag = 3;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch (msg.what) {
			case CHANG_BG:
				Button btn_temp;
				btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);

				if (mCanbusData.getStatus_fj() == 1) {
					btn_temp.setText(R.string.hw_ford_fj_open);
				} else {
					btn_temp.setText(R.string.hw_ford_fj_close);
				}

				btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
				if (mCanbusData.getStatus_gj() == 1) {
					btn_temp.setText(R.string.hw_ford_gj_open);
				} else {
					btn_temp.setText(R.string.hw_ford_gj_close);
				}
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
			case videoFlag:
				btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
				if(mBackFlag == 1){
					btn_temp.setVisibility(View.VISIBLE);
				}else {
					btn_temp.setVisibility(View.GONE);
				}

				btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
				if(mLeftFlag == 1){
					btn_temp.setVisibility(View.VISIBLE);
				}else {
					btn_temp.setVisibility(View.GONE);
				}

				btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
				if(mRightFlag == 1){
					btn_temp.setVisibility(View.VISIBLE);
				}else {
					btn_temp.setVisibility(View.GONE);
				}

				btn_temp=(Button) mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
				if(mVideoFlag != 0){
					btn_temp.setVisibility(View.VISIBLE);
				}else {
					btn_temp.setVisibility(View.GONE);
				}
				btn_temp.setText(getStr(R.string.raz_chAn_cam_vision) + mVideoType);
				break;
		}
	}

	@Override
	public void sendStringCmd(String str) {
		byte[] cmdArr = null;
		cmdArr = ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr, cmdArr.length);
		cmdArr = null;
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
	public IAir getAirBean_rear() {
		if(air_obj_rear==null)
		{
			air_obj_rear=new AIR();
		}
		return air_obj_rear;
	}

	@Override
	public CanAirWindowDisp getAirWindow_rear() {
		if(mAirView_rear==null)
		{
			mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj_rear);
		}
		return  mAirView_rear;
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte[] cmdByte = new byte[4];
		cmdByte[0] = (byte) 0x02;
		cmdByte[1] = (byte) 0x3D;
		switch (v.getId()) {
			case R.id.air_set_air_off_on:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x01;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x01;
					cmdByte[3] = 0x01;
				}

				break;

			case R.id.air_set_ac:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x02;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x02;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_ac_max:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x1A;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x1A;
					cmdByte[3] = 0x01;
				}
				break;

			case R.id.air_set_max_front:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x05;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x05;
					cmdByte[3] = 0x01;
				}
				break;

			case R.id.air_set_auto:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x04;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x04;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_dual:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x03;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x03;
					cmdByte[3] = 0x01;
				}
				break;

			case R.id.air_set_steer:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x2D;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x2D;
					cmdByte[3] = 0x01;
				}
				break;

			case R.id.air_set_front_glass:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x2C;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x2C;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_back_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x06;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x06;
					cmdByte[3] = 0x01;
				}
				break;

			case R.id.air_set_left_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x11;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x11;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_heat:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x12;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x12;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_chair_wind:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x17;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x17;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_chair_wind:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x18;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x18;
					cmdByte[3] = 0x01;
				}
				break;

			case R.id.air_set_cycle_btn:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x07;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x07;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_pall_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x1B;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x1B;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_up_down:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x1C;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x1C;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_down:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_11_14edge
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_11_14edge_CD){
					cmdByte[2] = (byte) 0x1D;
				}else{
					cmdByte[2] = (byte) 0x0A;
				}

				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_wind_palle:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_11_14edge
						|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_11_14edge_CD){
					cmdByte[2] = (byte) 0x1F;
				}else{
					cmdByte[2] = (byte) 0x09;
				}
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[3] = 0x01;
				}
				break;

			case R.id.air_set_fan_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x0B;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x0B;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_fan_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x0C;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x0C;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_t_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x0D;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x0D;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_t_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x0E;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x0E;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_t_add:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x0F;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x0F;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_right_t_dec:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x10;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x10;
					cmdByte[3] = 0x01;
				}
				break;
			// case R.id.air_set_wind_pall_down:
			// if (event.getAction() == MotionEvent.ACTION_UP) {
			// cmdByte[3] = 0x21;
			// } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
			// cmdByte[3] = 0x00;
			// }
			// break;
			case R.id.air_set_wind_up:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x08;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x08;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_t_add_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x20;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x20;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_left_t_dec_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x21;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x21;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_fan_dec_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x2B;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x2B;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_fan_add_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x2A;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x2A;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_air_off_on_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x2E;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x2E;
					cmdByte[3] = 0x01;
				}
				break;
			case R.id.air_set_air_lock_rear:
				if (event.getAction() == MotionEvent.ACTION_UP) {
					cmdByte[2] = (byte) 0x22;
					cmdByte[3] = 0x00;
				} else if (event.getAction() == MotionEvent.ACTION_DOWN) {
					cmdByte[2] = (byte) 0x22;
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

	//EQ
	@Override
	public Object getPageDataInfo() {
		return mEqDataInfo;
	}

	class EqPageOnClick implements OnClickInterface {

		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[0x04];
			data[0] = (byte) 0x02;
			data[1] = (byte) 0xAD;

			switch (v.getId()) {
				case R.id.btn_reset_eq:
					data[2] = (byte) 0x0B;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_reset_balance:
					data[2] = (byte) 0x0A;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_treb_add:
					if (mEqDataInfo.m_bTre >= 14) {
						data[3] = (byte) 14;
					} else {
						data[3] = (byte) (mEqDataInfo.m_bTre + 1);
					}
					data[2] = (byte) 0x06;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_treb_sub:
					if (mEqDataInfo.m_bTre <= 0) {
						data[3] = (byte) 0x00;
					} else {
						data[3] = (byte) (mEqDataInfo.m_bTre - 1);
					}
					data[2] = 0x06;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_mid_add:
					if (mEqDataInfo.m_bMid >= 14) {
						data[3] = (byte) 14;
					} else {
						data[3] = (byte) (mEqDataInfo.m_bMid + 1);
					}
					data[2] = 0x05;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_mid_sub:
					if (mEqDataInfo.m_bMid <= 0) {
						data[3] = 0x00;
					} else {
						data[3] = (byte) (mEqDataInfo.m_bMid - 1);
					}
					data[2] = 0x05;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_bass_add:
					if (mEqDataInfo.m_bBass >= 14) {
						data[3] = (byte) 14;
					} else {
						data[3] = (byte) (mEqDataInfo.m_bBass + 1);
					}
					data[2] = 0x04;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_bass_sub:
					if (mEqDataInfo.m_bBass <= 0) {
						data[3] = 0x00;
					} else {
						data[3] = (byte) (mEqDataInfo.m_bBass - 1);
					}
					data[2] = 0x04;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_attenuation_add://
					if (mEqDataInfo.m_attenuation >= 14) {
						data[3] = (byte) 14;
					} else {
						data[3] = (byte) (mEqDataInfo.m_attenuation + 1);
					}
					data[2] = 0x03;
					sendCmdToCan(data, data.length);
					break;

				case R.id.btn_attenuation_sub://
					if (mEqDataInfo.m_attenuation <= 0) {
						data[3] = 0x00;
					} else {
						data[3] = (byte) (mEqDataInfo.m_attenuation - 1);
					}
					data[2] = 0x03;
					sendCmdToCan(data, data.length);
					break;

				case R.id.btn_balance_add:
					if (mEqDataInfo.m_balance >= 14) {
						data[3] = (byte) 14;
					} else {
						data[3] = (byte) (mEqDataInfo.m_balance + 1);
					}
					data[2] = 0x02;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_balance_sub:
					if (mEqDataInfo.m_balance <= 0) {
						data[3] = mEqDataInfo.m_bMinBalance;
					} else {
						data[3] = (byte) (mEqDataInfo.m_balance - 1);
					}
					data[2] = 0x02;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_speed_add:
					data[2] = (byte) 0x07;
					if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15Kuga_CD){
						if (mEqDataInfo.m_bSpeedOfLinkage < 7) {
							data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
							sendCmdToCan(data, data.length);
						}
					}else {
						if (mEqDataInfo.m_bSpeedOfLinkage < 3) {
							data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
							sendCmdToCan(data, data.length);
						}
					}
					break;
				case R.id.btn_speed_sub:
					data[2] = (byte) 0x07;
					if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
						data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.tv_SurroundSound:
					data[2] = (byte) 0x08;
					if (mEqDataInfo.mSurroundSound == 0) {
						data[3] = (byte) 1;
						sendCmdToCan(data, data.length);
					}
					else{
						data[3] = (byte) 0;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_vol_add:
					if (mEqDataInfo.m_bCurrVol >= 30) {
						data[3] = (byte) 30;
					} else {
						data[3] = (byte) (mEqDataInfo.m_bCurrVol + 1);
					}
					data[2] = 0x01;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_vol_sub:
					if (mEqDataInfo.m_bCurrVol <=0) {
						data[3] = (byte) 0;
					} else {
						data[3] = (byte) (mEqDataInfo.m_bCurrVol - 1);
					}
					data[2] = 0x01;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_all_round_sub:
					if(mEqDataInfo.all_round_value > 0 ){
						mEqDataInfo.all_round_value--;
					}
					data[2] = 0x0C;
					data[3] = (byte) mEqDataInfo.all_round_value;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_all_round_add:
					if(mEqDataInfo.all_round_value < 2 ){
						mEqDataInfo.all_round_value++;
					}
					data[2] = 0x0C;
					data[3] = (byte) mEqDataInfo.all_round_value;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_eq_mode_add:
					if(mEqDataInfo.eq_mode_value < 4 ){
						mEqDataInfo.eq_mode_value++;
					}
					data[2] = 0x0D;
					data[3] = (byte) mEqDataInfo.eq_mode_value;
					sendCmdToCan(data, data.length);
					break;
				case R.id.btn_eq_mode_sub:
					if(mEqDataInfo.eq_mode_value > 0 ){
						mEqDataInfo.eq_mode_value--;
					}
					data[2] = 0x0D;
					data[3] = (byte) mEqDataInfo.eq_mode_value;
					sendCmdToCan(data, data.length);
					break;
				default:
					break;
			}
		}
	}

	private void readEQInfo(byte[] pData, int size){
		mEqDataInfo.all_round_value = Util.getData(pData[2],6,7);
		mEqDataInfo.m_bCurrVol = (byte) Util.getData(pData[2],0,5);
		mEqDataInfo.m_balance = pData[3];
		mEqDataInfo.m_attenuation = pData[4];
		mEqDataInfo.m_bBass = pData[5];
		mEqDataInfo.m_bMid = pData[6];
		mEqDataInfo.m_bTre = pData[7];
		mEqDataInfo.eq_mode_value = Util.getData(pData[8],4,7);
		mEqDataInfo.m_bSpeedOfLinkage = (byte)Util.getData(pData[8], 1,3);
		mEqDataInfo.mSurroundSound = Util.getData(pData[8], 0);

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, 0);
	}

	int preMin = -1;
	@Override
	public void TimeChangCallBack() {
		super.TimeChangCallBack();
		ContentResolver cv = mServiceContext.getContentResolver();
		String strTimeFormat = android.provider.Settings.System.getString(cv,android.provider.Settings.System.TIME_12_24);
		Calendar calendar = Calendar.getInstance();
		//
		if(preMin != calendar.get(Calendar.MINUTE)){
			preMin = calendar.get(Calendar.MINUTE);
			byte[] data = new byte[12];
			data[0] = (byte) 0x0A;
			data[1] = (byte) 0xCB;
			data[2] = 0x00;
			data[3] = (byte)calendar.get(Calendar.HOUR_OF_DAY);
			data[4] = (byte)calendar.get(Calendar.MINUTE);
			data[5] = 0x00;
			data[6] = 0x00;
			if(strTimeFormat != null && strTimeFormat.equals("12")){
				data[7] = 0x00;
			}else{
				data[7] = 0x01;
			}
			data[8] = (byte)(calendar.get(Calendar.YEAR) - 2000);
			data[9] = (byte)(calendar.get(Calendar.MONTH) +1);
			data[10]= (byte)calendar.get(Calendar.DATE);
			data[11] =0x00;
			sendCmdToCan(data, data.length);
		}

	}

	private void readCDInfo(byte[] pData){
		if(pData[1] == (byte)0xAE) {
			mCanbusData.cdState = pData[5] & 0xFF;
			mCanbusData.scanMode = Util.getData(pData[6],2);
			mCanbusData.repeatMode = Util.getData(pData[6], 1);
			mCanbusData.randomMode = Util.getData(pData[6], 0);
			mCanbusData.totalTrack = Util.get2byteToInt(pData[7], pData[8]);
			mCanbusData.currTrack = Util.get2byteToInt(pData[9], pData[10]);
			int totalTime = Util.get2byteToInt(pData[11], pData[12]);
			int currTime = Util.get2byteToInt(pData[13], pData[14]);
			mCanbusData.totalTimeHour = totalTime/60/60;
			mCanbusData.totalTimeMin = (totalTime/60)%60;
			mCanbusData.totalTimeSec = totalTime%60;
			mCanbusData.currTimeHour = currTime/60/60;
			mCanbusData.currTimeMin = (currTime/60)%60;
			mCanbusData.currTimeSec = currTime%60;
		}
		if(pData[1] == (byte)0xA5){
			mCanbusData.textType = pData[2]&0xFF;
			int length = 48;
			byte[] data = new byte[length];
			for(int i=0; i<length; i++){
				data[i] = pData[i+3];
			}
			String text = "";
			try {
				text = new String(data, "UTF-16BE");
//				text = new String(data, "ISO-8859-1");
//				text = new String(data, "GB2312");
//				text = new String(data, "UTF-16LE");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
			if(text.trim().length() > 0){
				mCanbusData.textContent = text;
			}
		}

		mCanbusData.setRefreshType(CanBaseData.CanCDType);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void readRadioInfo(byte[] pData){
		if(pData[1] == (byte)0x84) {
			mCanbusData.band = pData[2];
			mCanbusData.frequency = Util.get2byteToInt(pData[4],pData[3]);
			mCanbusData.presetIndex = pData[5];
			mCanbusData.radioState = pData[6];
		}
		if(pData[1] == (byte)0x88) {
			if(pData[2] == 0x01) {
				mCanbusData.band = 1;//AM
			}else{
				mCanbusData.band = 0;//FM
			}
			mCanbusData.preset1 = Util.get2byteToInt(pData[4], pData[3]);
			mCanbusData.preset2 = Util.get2byteToInt(pData[6], pData[5]);
			mCanbusData.preset3 = Util.get2byteToInt(pData[8], pData[7]);
			mCanbusData.preset4 = Util.get2byteToInt(pData[10], pData[9]);
			mCanbusData.preset5 = Util.get2byteToInt(pData[12], pData[11]);
			mCanbusData.preset6 = Util.get2byteToInt(pData[14], pData[13]);
			mCanbusData.preset7 = Util.get2byteToInt(pData[16], pData[15]);
			mCanbusData.preset8 = Util.get2byteToInt(pData[18], pData[17]);
			mCanbusData.preset9 = Util.get2byteToInt(pData[20], pData[19]);
			mCanbusData.preset10 = Util.get2byteToInt(pData[22], pData[21]);
			mCanbusData.preset11 = Util.get2byteToInt(pData[24], pData[23]);
			mCanbusData.preset12 = Util.get2byteToInt(pData[26], pData[25]);
			mCanbusData.preset13 = Util.get2byteToInt(pData[28], pData[27]);
			mCanbusData.preset14 = Util.get2byteToInt(pData[30], pData[29]);
			mCanbusData.preset15 = Util.get2byteToInt(pData[32], pData[31]);
			mCanbusData.preset16 = Util.get2byteToInt(pData[34], pData[33]);
			mCanbusData.preset17 = Util.get2byteToInt(pData[36], pData[35]);
			mCanbusData.preset18 = Util.get2byteToInt(pData[38], pData[37]);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
		NotifyUI(mCanbusData, pData[1]);
	}

	//SYNC
	private SyncData mSyncData = new SyncData();
	@Override
	public SyncData getSyncData() {
		mSyncData.setHasSyncThreeBtn(false);
		return mSyncData;
	}

	@Override
	public void onSyncFragmentIn() {
		super.onSyncFragmentIn();
		byte[] data = new byte[16];
		data[0] = 0x0E;
		data[1] = (byte) 0x91;
		data[2] = (byte) 0xFE;//SYNC蓝牙模式
//		data[2] = (byte) 0xFF;//SYNC USB/iPod
		data[3] = 0x02;
		sendCmdToCan(data, data.length);
	}

	@Override
	public void onSyncFragmentOut() {
		super.onSyncFragmentOut();
		byte[] data = new byte[16];
		data[0] = 0x0E;
		data[1] = (byte) 0x91;
		data[2] = 0x00;//OFF
		data[3] = 0x02;
		sendCmdToCan(data, data.length);
	}

	//缓存内容
	private int screenId = -1;//屏号0-0xFF
	private int screenIndex = 0;//当前屏对应的图标序号
	private int[] screenIcon = new int[6];//屏图标Rid
	private int[][] lineIcon = new int[5][2];//行图标(5行,每行2个)
	private byte[] data1,data2,data3; //一行的3组数据,合并后再解析成String
	private void readSyncInfo(byte[] pData){
		if(pData[1] == (byte)0xD3){//SYNC状态
			if(pData[3] != 0x00) {
				Util.goToFragment(mServiceContext, SyncFragment.class.getName());
			}
		}
		if(pData[1] == (byte)0xD0){//SYNC显示信息
			int curScreen = pData[2]&0xff;
			if(curScreen != screenId || mSyncData.getSyncItemArray()==null){
				mSyncData.setSyncItemArray(new ArrayList<>());
				screenId = curScreen;
			}
			ArrayList<SyncItem> list = mSyncData.getSyncItemArray();
			int lineIndex = Util.getData(pData[3],4,7);
			switch (lineIndex){
				case 0x1:
				case 0x2:
				case 0x3:
				case 0x4:
				case 0x5:
					setLineData(pData);
					if(list.size()==lineIndex-1) {
						SyncItem item = new SyncItem();
						item.setItemText(getLineText());
						list.add(item);
					}else if(lineIndex-1 < list.size()){
						list.get(lineIndex-1).setItemText(getLineText());
					}
					break;
				case 0xA:
					setLineData(pData);
					mSyncData.setSyncBtnText1(getLineText());
					break;
				case 0xB:
					setLineData(pData);
					mSyncData.setSyncBtnText2(getLineText());
					break;
				case 0xC:
					setLineData(pData);
					mSyncData.setSyncBtnText3(getLineText());
					break;
				case 0xD:
					setLineData(pData);
					mSyncData.setSyncBtnText4(getLineText());
					break;
				case 0xF:
					setIconData(pData);
					break;
			}

			mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
			NotifyUI(mCanbusData, 0);
		}
		if(pData[1] == (byte)0xD2){//SYNC播放信息
			int curScreen = pData[2]&0xff;
			if(curScreen != screenId || mSyncData.getSyncItemArray()==null){
				mSyncData.setSyncItemArray(new ArrayList<>());
				screenId = curScreen;
			}
			mSyncData.setSyncScreenIcon(R.drawable.sync_icon_13);
			ArrayList<SyncItem> list = mSyncData.getSyncItemArray();
			if(list.size() == 0) {
				SyncItem item = new SyncItem();
				list.add(item);
			}
			int second = Util.get2byteToInt(pData[5], pData[4]);
			list.get(0).setItemText(getStr(R.string.xbs_playtime)+
					(second/60) +":" + (second%60));
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
			NotifyUI(mCanbusData, 0);
		}
	}

	private void setIconData(byte[] pData){
		//缓存SYNC图标
		for(int a=0; a<6; a++) {
			screenIcon[a] = getIconRid(pData[a+4]);
		}
		for(int b=0; b<5; b++){
			lineIcon[b][0] = getIconRid(pData[2*b+10]);
			lineIcon[b][1] = getIconRid(pData[2*b+11]);
		}
		//更新界面
		if(screenId != (pData[2]&0xff)){
			screenIndex = (++screenIndex)%5;
		}
		mSyncData.setSyncScreenIcon(screenIcon[screenIndex]);
		if(mSyncData.getSyncItemArray() != null) {
			for(int i=0; i< mSyncData.getSyncItemArray().size(); i++){
				mSyncData.getSyncItemArray().get(i).setIconFrontRid(lineIcon[i][0]);
				mSyncData.getSyncItemArray().get(i).setIconRearRid(lineIcon[i][1]);
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
		NotifyUI(mCanbusData, 0);
	}

	private int getIconRid(byte para){
		int rId = 0;
		switch(para){
			default:
				break;
			case 0x01:
				rId = R.drawable.sync_icon_39;
				break;
			case 0x02:
				rId = R.drawable.sync_icon_40;
				break;
			case 0x03:
				rId = R.drawable.sync_icon_118;
				break;
			case 0x04:
				rId = R.drawable.sync_icon_bt;
				break;
			case 0x05:
				rId = R.drawable.sync_icon_13;
				break;
			case 0x06:
				rId = R.drawable.sync_icon_145;
				break;
			case 0x07:
				rId = R.drawable.sync_icon_17;
				break;
			case 0x08:
				rId = R.drawable.sync_icon_40;
				break;
			case 0x09:
				rId = R.drawable.sync_icon_39;
				break;
			case 0x10:
				rId = R.drawable.sync_icon_247;
				break;
			case 0x11:
				rId = R.drawable.sync_icon_248;
				break;
			case 0x12:
				rId = R.drawable.sync_icon_249;
				break;
			case 0x13:
				rId = R.drawable.sync_icon_250;
				break;
			case 0x14:
				rId = R.drawable.sync_icon_251;
				break;
			case 0x15:
				rId = R.drawable.sync_icon_battery_full;
				break;
			case 0x20:
				rId = R.drawable.sync_icon_signal_zero;
				break;
			case 0x21:
				rId = R.drawable.sync_icon_signal_one;
				break;
			case 0x22:
				rId = R.drawable.sync_icon_signal_two;
				break;
			case 0x23:
				rId = R.drawable.sync_icon_signal_three;
				break;
			case 0x24:
			case 0x25:
				rId = R.drawable.sync_icon_signal_four;
				break;
		}
		return rId;
	}


	//缓存数据,当第一组数据更新,清空3组重新缓存
	private void setLineData(byte[] pData){
		switch (pData[3]&0x0F){
			case 0x0:
				data1=null;
				data2=null;
				data3=null;
				data1 = new byte[16];
				System.arraycopy(pData, 4, data1, 0, 16);
				purifyArray(data1);
				break;
			case 0x1:
				data2 = new byte[16];
				System.arraycopy(pData, 4, data2, 0, 16);
				purifyArray(data2);
				break;
			case 0x2:
				data3 = new byte[16];
				System.arraycopy(pData, 4, data3, 0, 16);
				purifyArray(data3);
				break;
		}
	}

	//清除数组中首个终止标志(\u0000)往后的冗余信息
	private void purifyArray(byte[] data){
		int index = 16;
		for(int i = 0; i< data.length; i+=2){
			if(data[i] == 0 && data[i+1] == 0){
				index = i+2;
				break;
			}
		}
		for(int j=index; j<data.length; j++){
			data[j] = 0;
		}
	}

	//把缓存的三个数组整合成String
	private String getLineText(){
		String result = "";
		byte[] temp = new byte[48];
		if(data1 == null){
			return result;
		}
		System.arraycopy(data1, 0, temp, 0, data1.length);
		if(data2 != null ){
			System.arraycopy(data2, 0, temp, 16, data2.length);
		}
		if(data3 != null ){
			System.arraycopy(data3, 0, temp, 32, data3.length);
		}
		try {
			result = new String(temp, "UTF-16BE");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
//		Log.i("XYG","result="+result);
		return result;
	}

	@Override
	public void onTouchSyncEvent(View v, MotionEvent event) {
		super.onTouchSyncEvent(v, event);
		byte[] data = new byte[5];
		data[0] = 0x03;
		data[1] = (byte) 0xDA;
		data[2] = (byte) screenId;
		data[3] = 0x02;
		switch (v.getId()){
			case R.id.sync_btm_voice:
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP);
				return;
			case R.id.sync_btm_phone:
				data[4] = 18;
				break;
			case R.id.sync_btm_aux:
				data[4] = 17;
				break;
			case R.id.sync_btm_menu:
				data[4] = 19;
				break;
			case R.id.sync_btm_prev:
				data[4] = 10;
				break;
			case R.id.sync_btm_next:
				data[4] = 11;
				break;
			case R.id.sync_btn1:
				data[3] = 1;
				data[4] = 1;
				break;
			case R.id.sync_btn2:
				data[3] = 1;
				data[4] = 2;
				break;
			case R.id.sync_btn3:
				data[3] = 1;
				data[4] = 3;
				break;
			case R.id.sync_btn4:
				data[3] = 1;
				data[4] = 4;
				break;
			case R.id.btn_info:
			case R.id.btn_shuff:
			case R.id.btn_media:
				return;
			case R.id.sync_control_up:
				data[4] = 12;
				break;
			case R.id.sync_control_left:
				data[4] = 14;
				break;
			case R.id.sync_control_ok:
				data[4] = 16;
				break;
			case R.id.sync_control_down:
				data[4] = 13;
				break;
			case R.id.sync_control_right:
				data[4] = 15;
				break;
			case R.id.sync_num1:
				data[4] = 21;
				break;
			case R.id.sync_num2:
				data[4] = 22;
				break;
			case R.id.sync_num3:
				data[4] = 23;
				break;
			case R.id.sync_num4:
				data[4] = 24;
				break;
			case R.id.sync_num5:
				data[4] = 25;
				break;
			case R.id.sync_num6:
				data[4] = 26;
				break;
			case R.id.sync_num7:
				data[4] = 27;
				break;
			case R.id.sync_num8:
				data[4] = 28;
				break;
			case R.id.sync_num9:
				data[4] = 29;
				break;
			case R.id.sync_pound:
				data[4] = 33;
				break;
			case R.id.sync_num0:
				data[4] = 20;
				break;
			case R.id.sync_star:
				data[4] = 32;
				break;
			case R.id.sync_call:
			case R.id.sync_hang:
				//使用OK
				data[4] = 16;
				break;
		}
		if(event.getAction() == MotionEvent.ACTION_DOWN){
			sendCmdToCan(data, data.length);
		}
	}

	@Override
	public void onClickSyncItem(int position) {
		super.onClickSyncItem(position);
		//需要确定当前选中哪一行
	}

	private void readSyncSpeech(byte[] pData){
		//控制主机的收音机
		if(pData[2] == 0x01){
			PerformSWCKey(OpandoraKeyIndex.KEY_BAND);
		}
		if(pData[2] == 0x02){
			//调频到AM
		}
		if(pData[2] == 0x03){
			//调频到FM
			int value = (pData[3]&0xff)*10+((pData[4]&0xff)%10);
			Utility.runRadioApp("com.hcn.autoradio",
					"com.hcn.autoradio.RadioMain",
					"com.hcn.autoradio.toitem",
					value);
		}
		if(pData[2] == 0x04){
			switch (pData[3]){
				case 1:
					PerformSWCKey(OpandoraKeyIndex.KEY_1);
					break;
				case 2:
					PerformSWCKey(OpandoraKeyIndex.KEY_2);
					break;
				case 3:
					PerformSWCKey(OpandoraKeyIndex.KEY_3);
					break;
				case 4:
					PerformSWCKey(OpandoraKeyIndex.KEY_4);
					break;
				case 5:
					PerformSWCKey(OpandoraKeyIndex.KEY_5);
					break;
				case 6:
					PerformSWCKey(OpandoraKeyIndex.KEY_6);
					break;
			}
		}
		//cd
		if(pData[2] == 0x05){
			if (pData[3]==0x01){
				sendStringCmd("02AF0700");
			}else if (pData[3]==0x02){
				sendStringCmd("02AF0701");
			}
		}

		if(pData[2] == 0x07){
			if (pData[3]==0x01){
				sendStringCmd("02AF01");
			}else if (pData[3]==0x02){
				sendStringCmd("02AF02");
			}
		}
		if(pData[2] == 0x08){
			sendStringCmd("02AF0501");
		}
		if(pData[2] == 0x0A){
			sendStringCmd("02AF0500");
		}
		if(pData[2] == 0x0C){
			sendStringCmd("02AF0301");
		}
		if(pData[2] == 0x0D){
			sendStringCmd("02AF0300");
		}
		//bt
		if(pData[2] == 0x16){
			PerformSWCKey(OpandoraKeyIndex.KEY_PLAY);
		}
		if(pData[2] == 0x17){
			PerformSWCKey(OpandoraKeyIndex.KEY_RANDOM);
		}
		if(pData[2] == 0x19){
			PerformSWCKey(OpandoraKeyIndex.KEY_REPEAT);
		}

		//0x05-0x0D CD
		//0x0E-0x15 iPod
		//0x16-0x1A 蓝牙音乐
	}

	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		super.callBackSetClickLeft(iSettingItem);

		int currentValue_level = 0;
		byte[] cmdArr_level = new byte[6];
		cmdArr_level[0] = (byte) 0x04;
		cmdArr_level[1] = (byte) 0x6F;
		cmdArr_level[2] = (byte) 0x02;
		cmdArr_level[3] = (byte) 0x00;
		cmdArr_level[4] = (byte) 0x00;
		cmdArr_level[5] = (byte) 0x00;

		if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_atmos_light))) {
			currentValue_level = item_0x6F02.getItemIndex();
			if (currentValue_level > 0) {
				item_0x6F02.setItemIndex(currentValue_level - 1);
				cmdArr_level[3] = (byte) (currentValue_level - 1);
				sendCmdToCan(cmdArr_level, cmdArr_level.length);
			}
			item_0x6F02.setShowValue("" + item_0x6F02.getItemIndex());
			cmdArr_level = null;
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.str_baic_front)+getStr(R.string.str_to_switch))){
			sendStringCmd("02F20C00");
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}

	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		super.callBackSetClickRight(iSettingItem);

		int currentValue_level = 0;
		byte[] cmdArr_level = new byte[6];
		cmdArr_level[0] = (byte) 0x04;
		cmdArr_level[1] = (byte) 0x6F;
		cmdArr_level[2] = (byte) 0x02;
		cmdArr_level[3] = (byte) 0x00;
		cmdArr_level[4] = (byte) 0x00;
		cmdArr_level[5] = (byte) 0x00;

		if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_atmos_light))) {
			currentValue_level = item_0x6F02.getItemIndex();
			if (currentValue_level < 100) {
				item_0x6F02.setItemIndex(currentValue_level + 1);
				cmdArr_level[3] = (byte) (currentValue_level + 1);
				sendCmdToCan(cmdArr_level, cmdArr_level.length);
			}
			item_0x6F02.setShowValue("" + item_0x6F02.getItemIndex());
			cmdArr_level = null;
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
	}

	/**
	 * 导航信息变化
	 * */
	//初始化完成
	private static final int BEGIN_InitializationCompleted = 1;

	private static final int End_NAVI = 2;
	//开始导航
	private static final int BEGIN_NAVIGATION = 8;
	private static final int END_NAVIGATION = 9;

	//开始模拟导航
	public static final int BEGIN_SIMULATE_NAVIGATION = 10;
	private static final int PAUSE_SIMULATE_NAVIGATION = 11;
	private static final int END_SIMULATE_NAVIGATION = 12;
	private byte[] mSendNaviInfo = null;
	private byte[] mSendNaviRaodInfo = null;
	private int mNextdistance = 0;
	private int mCurNextdistance = 0;
	@Override
	public void NaviInfoChange(Intent intent){
		if(CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_19_FOCUS
				&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_18_EVEREST_HI
				&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_18_EVEREST_LO
				&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_19MKZ
				&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_18MKZ
				&& CanApp.getCanBusType()!=AutoCanBusType.eCBT_HW_FORD_19NAVIGATOR
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_15Kuga_CD
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_11_14edge
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_11_14edge_CD
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F250_L
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F250_M
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F250_H
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F350_L
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F350_M
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F350_H
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F150_L
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F150_M
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18F150_H
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18MusTang_L
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18MusTang_M
				&& CanApp.getCanBusType()!= AutoCanBusType.eCBT_HW_FORD_18MusTang_H){
			return ;
		}

		if (mSendNaviInfo == null) {
			mSendNaviInfo = new byte[0x15];
		}
		int type = intent.getIntExtra("KEY_TYPE", 0);
		mSendNaviInfo[0] = 0x13;
		mSendNaviInfo[1] = (byte) 0xE4;
		if(type == 10019){
			int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
			if (BEGIN_InitializationCompleted == state){    //导航模拟时能标致
				mSendNaviInfo[2] = (byte) 0x80;
				mNextdistance = 0;
			}  else if (End_NAVI == state){
				mSendNaviInfo[2] = (byte) 0x00;
				mNextdistance = 0;
			}
			if (mSendNaviInfo[2] == 0) {
				for (int i = 4; i < mSendNaviInfo.length; i++) {
					mSendNaviInfo[i] = 0;
				}
				sendCmdToCan(mSendNaviInfo, mSendNaviInfo.length);
			}
		}  else if (type == 10001) {
			//下一个地点距离
			int nextdistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS, 0);
			//目的地距离
			int nextdistanceTager = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);
			//汽车行驶方向
			int cardirection = intent.getIntExtra(GuideInfoExtraKey.CAR_DIRECTION, 0);
			//剩余时间 秒
			int remainSecond = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_TIME, 0);
			//导航转向图标
			int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
			//限速速度
			int mCAMERA_SPEED = intent.getIntExtra(GuideInfoExtraKey.CAMERA_SPEED, 0);

			if (mCurNextdistance < nextdistance) {
				mNextdistance = nextdistance;
			}
			mCurNextdistance = nextdistance;     //下一个点距离
			mSendNaviInfo[3] = (byte)0x80;
			mSendNaviInfo[4] = 0x00;
			mSendNaviInfo[5] = 0x00;
			mSendNaviInfo[6] = (byte) (nextdistance>>8);
			mSendNaviInfo[7] = (byte) (nextdistance&0xFF);
			if (mNextdistance == 0) {
				mSendNaviInfo[8] = 0 ;   //到下一个点的百分比
			} else {
				mSendNaviInfo[8] =  (byte) (nextdistance * 100 / mNextdistance ) ;
			}

			mSendNaviInfo[11] = (byte) (nextdistanceTager>>8);
			mSendNaviInfo[12] = (byte) (nextdistanceTager&0xFF);
			mSendNaviInfo[13] = (byte) getCarDirection(cardirection);
			mSendNaviInfo[14] = 0x00;
			mSendNaviInfo[15] = 0x00;
			int remainMin = (remainSecond/60)%60;
			int remainHour = remainSecond/60/60;
			mSendNaviInfo[16] = (byte) remainHour;
			mSendNaviInfo[17] = (byte) remainMin;
			mSendNaviInfo[18] = (byte) getNaviDirection(naviDirection);
			mSendNaviInfo[19] = (byte) 0x00;    //精度1米
//            mSendNaviInfo[19] = (byte) 0x01;  //精度0.1千米
//            mSendNaviInfo[20] = (byte) getNaviDirection(naviDirection);
			mSendNaviInfo[20] = (byte) mCAMERA_SPEED;
			sendCmdToCan(mSendNaviInfo, mSendNaviInfo.length);

			//当前路段名称
			String curnaviRoad = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);
			if (mSendNaviRaodInfo == null) {
				mSendNaviRaodInfo = new byte[0x21];
			}
			else {
				zeroByte(mSendNaviRaodInfo);
			}
			mSendNaviRaodInfo[0] = 0x1f;
			mSendNaviRaodInfo[1] = (byte) 0xE5;
			mSendNaviRaodInfo[2] = 0;
			if (curnaviRoad == null || curnaviRoad.isEmpty()) {

			} else {
				getString(mSendNaviRaodInfo,3,curnaviRoad);
			}
			sendCmdToCan(mSendNaviRaodInfo, mSendNaviRaodInfo.length);
		}
	}

	private int getNaviDirection(int direction){
		int ndirection = 0;
		if (direction == 1) {
			ndirection = 0;
		}
		else if (direction == 9) {//直行图标
			ndirection = 1;
		}
		else if (direction == 5) {//右前方图标
			ndirection = 2;
		}
		else if (direction == 3) {//右转图标
			ndirection = 3;
		}
		else if (direction == 7) {//右后方图标
			ndirection = 4;
		}
		else if (direction == 8) {//左转掉头图标？？
			ndirection = 5;
		}
		else if (direction == 6) {//左后方图标
			ndirection = 6;
		}
		else if (direction == 2) {//左转图标
			ndirection = 7;
		}
		else if (direction == 4) {//左前方图标
			ndirection = 8;
		}
//        else if (direction == 11) {//进入环岛图标，右侧通行地区的逆时针环岛
//            ndirection = 10;
//        }
//        else if (direction == 17) {//+进入环岛图标，左侧通行地区的顺时针环岛
//            ndirection = 11;
//        }
//        else if (direction == 12) {//+驶出环岛图标，右侧通行地区的逆时针环岛
//            ndirection = 12;
//        }
//        else if (direction == 18) {//驶出环岛图标，左侧通行地区的顺时针环岛
//            ndirection = 13;
//        }
		else if (direction == 15) {//到达目的地图标
			ndirection = 14;
			mNextdistance = 0;
		}
		else {
			ndirection = 9;//其他
		}
		return ndirection;
	}

	private int getCarDirection(int cardirection){
		if (cardirection >= 23 && cardirection <= 68) {
			return 8;
		}
		else if (cardirection >= 69 && cardirection <= 113) {
			return 1;
		}
		else if (cardirection >= 114 && cardirection <= 158) {
			return 2;
		}
		else if (cardirection >= 159 && cardirection <= 203) {
			return 3;
		}
		else if (cardirection >= 204 && cardirection <= 248) {
			return 4;
		}
		else if (cardirection >= 249 && cardirection <= 303) {
			return 5;
		}
		else if (cardirection >= 304 && cardirection <= 348) {
			return 6;
		}
		else  {
			return 7;
		}
	}


	void zeroByte(byte[] data){
		for (int i = 0; i < data.length; i++) {
			data[i] = 0;
		}
	}

	void getString(byte[]data,int begin, String string){
		if (string == null || string.isEmpty()) {
			string = "   ";
		}
		byte[] stringByte = getStringByte(string);
		int indexLen = 0;
		if (stringByte.length >= data.length - begin) {
			indexLen = data.length - begin;
		}
		else {
			indexLen = stringByte.length;
		}
		for (int i = 0; i < indexLen; i++) {
			data[begin+i]  = stringByte[i];
		}
	}

	byte[] getStringByte(String string){
		byte[] b = null;
		try {
			b = string.getBytes("UTF-16BE");
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return b;
	}

	ArrayList<ICarInfoItem> myCarInfoList =null;
	ICarInfoItem item_Sync= new CarInfoItem();
	ICarInfoItem item_Key_in= new CarInfoItem();
	ICarInfoItem item_Park= new CarInfoItem();
	ICarInfoItem item_Rev= new CarInfoItem();
	ICarInfoItem item_Ill= new CarInfoItem();
	ICarInfoItem item_Acc= new CarInfoItem();
	ICarInfoItem item_Speed= new CarInfoItem();
	ICarInfoItem item_Display= new CarInfoItem();
	//点火状态
	ICarInfoItem item_Ignition_State= new CarInfoItem();
	//档位
	ICarInfoItem item_Gear= new CarInfoItem();
	ICarInfoItem item_EngineSpeed= new CarInfoItem();
	ICarInfoItem item_InstenSpeed= new CarInfoItem();

	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}

	private void readCarInfo(byte[] pData, int size) {
		if(myCarInfoList==null) {
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}

		if(pData[1] ==(byte) 0x11){
			int mSync = Util.getData(pData[2], 7, 7);
			int mKeyIn = Util.getData(pData[2], 4, 4);
			int mPARK = Util.getData(pData[2], 3, 3);
			int mREV = Util.getData(pData[2], 2, 2);
			int mILL = Util.getData(pData[2], 1, 1);
			int mACC = Util.getData(pData[2], 0, 0);
			int mSpeed = Util.get1byteToShort(pData[3]);
			int mDisplay = Util.get1byteToShort(pData[7]);


			item_Sync.setTitle("Sync");
			item_Sync.setValue(getResult(mSync,getStr(R.string.hw_gm_no),getStr(R.string.hw_gm_has)));
			if (!myCarInfoList.contains(item_Sync)) {
				myCarInfoList.add(item_Sync);
			}

			item_Key_in.setTitle("Key-in");
			item_Key_in.setValue(getResult(mKeyIn,getStr(R.string.hw_gm_no),getStr(R.string.hw_gm_has)));
			if (!myCarInfoList.contains(item_Key_in)) {
				myCarInfoList.add(item_Key_in);
			}

			item_Park.setTitle("PARK");
			item_Park.setValue(getResult(mPARK,getStr(R.string.hw_gm_no),getStr(R.string.hw_gm_has)));
			if (!myCarInfoList.contains(item_Park)) {
				myCarInfoList.add(item_Park);
			}

			item_Rev.setTitle("REV");
			item_Rev.setValue(getResult(mREV,getStr(R.string.hw_gm_no),getStr(R.string.hw_gm_has)));
			if (!myCarInfoList.contains(item_Rev)) {
				myCarInfoList.add(item_Rev);
			}

			item_Ill.setTitle("ILL");
			item_Ill.setValue(getResult(mILL,getStr(R.string.hw_gm_no),getStr(R.string.hw_gm_has)));
			if (!myCarInfoList.contains(item_Ill)) {
				myCarInfoList.add(item_Ill);
			}

			item_Acc.setTitle("ACC");
			item_Acc.setValue(getResult(mACC,getStr(R.string.hw_gm_no),getStr(R.string.hw_gm_has)));
			if (!myCarInfoList.contains(item_Acc)) {
				myCarInfoList.add(item_Acc);
			}

			item_Speed.setTitle(getStr(R.string.bnr_ford_speed));
			item_Speed.setValue(mSpeed+" Km/h");
			if (!myCarInfoList.contains(item_Speed)) {
				myCarInfoList.add(item_Speed);
			}

			item_Display.setTitle("Display dimming");
			if(mDisplay == 0){
				item_Display.setValue(getStr(R.string.OFF));
			}else if(mDisplay == 100){
				item_Display.setValue(getStr(R.string.ON));
			}else{
				item_Display.setValue(mDisplay+"");
			}
			if (!myCarInfoList.contains(item_Display)) {
				myCarInfoList.add(item_Display);
			}

		} else if(pData[1] == (byte) 0x12){
			int mIgnitionState = Util.get1byteToShort(pData[2]);
			int mGear = Util.get1byteToShort(pData[3]);

			item_Ignition_State.setTitle(getStr(R.string.str_ignition_state));
			if(mIgnitionState == 0){
				item_Ignition_State.setValue(getStr(R.string.str_off_fire));
			}else if(mIgnitionState == 1){
				item_Ignition_State.setValue(getStr(R.string.str_acc_open_mode));
			}else if(mIgnitionState == 2){
				item_Ignition_State.setValue(getStr(R.string.str_operation_mode));
			}else if(mIgnitionState == 3){
				item_Ignition_State.setValue(getStr(R.string.str_lighter_mode));
			}else{
				item_Ignition_State.setValue(getStr(R.string.str_Invalid_mode));
			}
			if (!myCarInfoList.contains(item_Ignition_State)) {
				myCarInfoList.add(item_Ignition_State);
			}

			item_Gear.setTitle(getStr(R.string.jeep_gearinfo));
			if(mGear == 4){
				item_Gear.setValue(getStr(R.string.od_carinfo_d));
			}else if(mGear == 1){
				item_Gear.setValue(getStr(R.string.od_carinfo_p));
			}else if(mGear == 2){
				item_Gear.setValue(getStr(R.string.od_carinfo_n));
			}else if(mGear == 3){
				item_Gear.setValue(getStr(R.string.od_carinfo_r));
			}else{
				item_Gear.setValue(getStr(R.string.HDF1_INVALUE));
			}
			if (!myCarInfoList.contains(item_Gear)) {
				myCarInfoList.add(item_Gear);
			}
		} else if(pData[1] == (byte) 0x32){
			int mEngineSpeed = Util.get2byteToInt(pData[4],pData[5]);
			int mInstenSpeed = Util.get2byteToInt(pData[6],pData[7]);

			item_EngineSpeed.setTitle(getStr(R.string.HWN_Rotation));
			if((pData[4] & 0xff) == 0xff && (pData[5] & 0xff) == 0xff){
				item_EngineSpeed.setValue("--");
			}else {
				item_EngineSpeed.setValue(mEngineSpeed + " r/min");
			}
			if (!myCarInfoList.contains(item_EngineSpeed)) {
				myCarInfoList.add(item_EngineSpeed);
			}

			item_InstenSpeed.setTitle(getStr(R.string.raise_instant_speed));
			if((pData[6] & 0xff) == 0xff && (pData[7] & 0xff) == 0xff){
				item_InstenSpeed.setValue("--");
			}else {
				item_InstenSpeed.setValue(mInstenSpeed + " km/h");
			}
			if (!myCarInfoList.contains(item_InstenSpeed)) {
				myCarInfoList.add(item_InstenSpeed);
			}

		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, 0);
	}
	public String getResult(int value,String aResult,String bResult){
		String mResult = aResult;
		if(value == 0){
			mResult = aResult;
		}else if(value == 1){
			mResult = bResult;
		}else {
			mResult = "_._";
		}
		return mResult;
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
}
