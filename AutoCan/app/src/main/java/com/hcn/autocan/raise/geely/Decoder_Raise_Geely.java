/**
 *
 */
package com.hcn.autocan.raise.geely;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

import com.hcn.autocan.SimpleSoft.Toyota.ToyotaPowerFragment;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanMessageWindow;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.Util;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.hcn.common.*;
import com.hcn.util.VoiceCtrlContants;

/**
 * @author lhr
 *2018-08-18
 */
public class Decoder_Raise_Geely extends CanDataBaseDecorder{

	String TAG=MyContants.TAG+"geely_decoder";
	private boolean m3DMode = false;//关闭
	private boolean mTrail = false;
	private boolean mSteer = false;

	private boolean isRightVideo = false;//默认右视状态关闭
	private CanMessageWindow messageWindow=null;
	int[][] Menu = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_power_n, R.string.main_power },
	};
	int[][] Menu_RD = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_power_n, R.string.main_power },
			{ R.drawable.can_info, R.string.main_carinfo },
	};

	int[][] Menu_20X3 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power_n, R.string.main_power },
	};

	int[][] MenuNoSetti = {
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_power_n, R.string.main_power },
	};

	int[][] Menu_360 = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_panorama, R.string.panoram },
			{ R.drawable.can_power_n, R.string.main_power },
	};

	int[][] Menu_Setting = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_power_n, R.string.main_power },
	};

	int[][] Menu_TPMS = {
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power_n, R.string.main_power },
	};

	int[][] Menu_YG_SUV = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_panorama, R.string.panoram },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power_n, R.string.main_power },
	};

	int[][] Menu_17_20YG={
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_info, R.string.golf_Maintenance_info },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_power_n, R.string.main_power },
	};

	int[][] Menu_18_BoRui = {
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_panorama, R.string.panoram },
	};

	int[][] Menu_ALL = {
			{ R.drawable.can_setting, R.string.main_canset },
			{ R.drawable.can_air, R.string.main_carAir },
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_panorama, R.string.panoram },
			{ R.drawable.can_power_n, R.string.main_power },
	};

	private CanBusData_Raise_Geely  mCanbusData;
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();
	private FrontRadarWindow mFrontRadarView = null;
	protected CanAirWindowDisp mAirView = null;
	private RadarOnClick mRadarOnClick = null;
	private IAir air_obj;
	ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();

	int [] AIR_INVISIBLE_ID= {
//			R.id.air_set_ion,
			R.id.air_set_wind_up,
//			R.id.air_set_left_heat,
//			R.id.air_set_right_heat,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_dual,
	};
	int [] VISIBLE_ID= {
			R.id.air_set_wind_mode,
			R.id.air_set_ion,
			R.id.air_set_dual,
			R.id.air_aqs,
			R.id.air_set_eco,
			R.id.air_set_g_clean,
	};

	int [] V80_AIR_INVISIBLE_ID= {
//			R.id.air_set_ion,
			R.id.air_set_wind_up,
//			R.id.air_set_left_heat,
//			R.id.air_set_right_heat,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_dual,
	};
	int [] V80_VISIBLE_ID= {
			R.id.air_set_wind_mode,
			//	R.id.air_set_rear,
			R.id.air_set_ion,
//			R.id.air_set_wind_pall_down,
//			R.id.air_set_wind_up_down,
			R.id.air_set_dual,
			R.id.air_aqs,
//			R.id.air_set_ac_max,
			//R.id.air_set_eco,
	};

	int [] VISIBLE_ID_Panda= {
			R.id.air_set_wind_mode,
			R.id.air_set_dual,
	};

	int [] AIR_INVISIBLE_ID_Panda= {
			R.id.air_set_wind_up,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
			R.id.air_set_auto,
			R.id.air_set_left_heat,
			R.id.air_set_right_heat,
			R.id.air_set_back_heat,
	};

	/**
	 * @param mContext
	 */
	public Decoder_Raise_Geely(Context mContext) {
		super(mContext);
		mCanbusData=(CanBusData_Raise_Geely) getCanbusData();
		messageWindow= new CanMessageWindow(R.layout.can_warning_layout);
		air_obj=new AIR();
		mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
		mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
		mRadarVedioView.SetRadarDisplay(0, true);
		mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
		mDoorView = new CanDoorWindow(R.layout.door_layout);

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_GEELY_80VFengye){
			air_obj.setVisibleID(V80_VISIBLE_ID);
			air_obj.setInvisibleID(V80_AIR_INVISIBLE_ID);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_PandaMini){
			air_obj.setVisibleID(VISIBLE_ID_Panda);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_Panda);
		} else {
			air_obj.setVisibleID(VISIBLE_ID);
			air_obj.setInvisibleID(AIR_INVISIBLE_ID);
		}

		front_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		front_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_left_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		rear_right_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());
		bk_tpms=new TPMS(CanApp.GetInstance().getApplicationContext());

		mRadarOnClick = new ChangAnRadarOnClick();
//		if(
//				CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_18YG_SUV_HI
//						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_HI
//						||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_MILLION
//						|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_20YS_X6) {
			//
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po1)).setTextSize(20);
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po2)).setTextSize(20);
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po3)).setTextSize(20);

			mRadarVedioView.setRadarOnClick(mRadarOnClick);

			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {

				@Override
				public void OnTouch(View v, MotionEvent  event) {
					Log.i(TAG, "touch");
					switch(event.getAction())
					{
						case MotionEvent.ACTION_DOWN:
							layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_360);
							ScrollView scrollView=(ScrollView)layout_360_ctrl.getParent();
							scrollView.setVisibility(View.VISIBLE);
							layout_360_ctrl.setVisibility(View.VISIBLE);
							layout_360_ctrl=null;
							ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
							camera_close.setVisibility(View.VISIBLE );
							camera_close=null;
							imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
							imgv.setVisibility(View.GONE);

							if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_18YG_SUV_HI){
								update360Button();
								//3D模式
								Button btn_temp;
								btn_temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po1);
								btn_temp.setVisibility(View.VISIBLE);
								//轨迹
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po2);
								btn_temp.setVisibility(View.VISIBLE);
								//方向盘
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po3);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=null;
							}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_20YS_X6||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_19BinYue){
								update360Button();
								Button btn_temp;
								//轨迹
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po2);
								btn_temp.setVisibility(View.VISIBLE);
								//方向盘
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po3);
								btn_temp.setVisibility(View.VISIBLE);
								//前视放大
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po4);
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								//后视放大
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po5);
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								//两侧前方放大
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po6);
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								//两侧后方放大
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po7);
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								//协议23车型不支持2D模式
								//3D模式
								btn_temp=(Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po1);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po8);
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po9);
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poA);
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poB);
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poC);//3D环绕
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poD);//低速转向
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poE);//高速转向
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poF);//3D前视
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_p10);//3D前左视
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_p80);//3D前右视
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								LinearLayout linearLayout=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page2);
								linearLayout.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set1);//3D后视
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set2);//3D后左视
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set3);//3D后右视
								btn_temp.getLayoutParams().height = 48;
								btn_temp.setTextSize(18);
								btn_temp.setVisibility(View.VISIBLE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set4);
								btn_temp.setVisibility(View.GONE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set5);
								btn_temp.setVisibility(View.GONE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set6);
								btn_temp.setVisibility(View.GONE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set7);
								btn_temp.setVisibility(View.GONE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set8);
								btn_temp.setVisibility(View.GONE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_page2_back);
								btn_temp.setVisibility(View.GONE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po_setting);
								btn_temp.setVisibility(View.GONE);
							} else{
								Button btn_temp;
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po1);
								btn_temp.setVisibility(View.GONE);
								btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po2);
								btn_temp.setVisibility(View.GONE);
								btn_temp=null;
							}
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

//		}
		initSetting();
	}

	@Override
	public void RequestData() {
		// TODO Auto-generated method stub
		sendStringCmd("90022400");
		sendStringCmd("90027F00");
	}

	@Override
	public int[][] getMainMenuItemData() {
		// TODO Auto-generated method stub
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_X3) {
			return Menu_TPMS;
		}
		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_20GSe) {
			return menu_set;//仅设置
		}
		 /*
		 else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_X6) {
			 return Menu_360;
		 }
		 */
		else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_18YG_SUV_HI
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_HI
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_MILLION
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_20YS_X6){
			return Menu_YG_SUV;
		}
		else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_18YG){
			return Menu_17_20YG;
		}
		else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_17YG
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_EC7
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_GEELY_80VFengye//欧迪 枫叶80V
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_15PERSONA
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_22_EMGRAND_M
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_22_EMGRAND_H){
			//没有设置项的
			return MenuNoSetti;
		}
		else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_20YG_X3){
			return Menu_20X3;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_TX5 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_21_SX11 ){
			return Menu_Setting;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_GEELY_18_BOYUE){
			return Menu_18_BoRui;
		}
		else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_24Radar||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_19EMGRAND_GL_MIX){
			return Menu_RD;
		}
		return Menu;
	}
	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new CanBusData_Raise_Geely();
		}
		return mCanbusData;
	}

	private byte [] airArr=null;
	private byte [] airArr_2=null;
	private byte [] tpmsArr=null;
	private byte [] pannelArr=null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0]) {
			case 0x22:
				//空调信息2
				if(Util.isSupportPortSecondSerialCtrl()){
					return false;
				}
				if(!Util.checkDiff(pData,airArr_2,pData[1],2))
				{
					return false;
				}
				airArr_2=pData;
				readAirInfo2(pData);
				break;
			case 0x23:
				if(Util.isSupportPortSecondSerialCtrl()){
					return false;
				}
				if( (pData[1] & 0xff) >= 11) {
					readPM(pData, size);
				}
				byte[] airData = Arrays.copyOfRange(pData, 0,9);
				if(!Util.checkDiff(airData,airArr,pData[1],2))
				{
					return false;
				}
				airArr=airData;
				ReadAirInfo(pData, size);
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				break;
			case 0x7f:
				ReadVersionInfo(pData, size);
				break;
			case 0x52:
				if(!Util.checkDiff(pData,tpmsArr,pData[1],2))
				{
					return false;
				}
				tpmsArr=pData;
				ReadTpmsInfo(pData, size);
				break;
			case 0x53:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_18YG){
					readMaintenmance(pData);
				}
				break;
			case 0x25:
			case 0x26:
				ReadRadarInfo(pData, size);
				break;
			case 0x20:
				ReadKeyInfo(pData, size);
				break;
			case 0x24:
				ReadDoorInfo(pData, size);
				break;
			case 0x27:
				readLanguage(pData);
				break;
			case 0x28:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_HI
						||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_MILLION
						|| CanApp.getCanBusType() ==  AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_LO){
					mCanbusData.outdoortemp =(Util.getData(pData[2], 7)==1?"-":"")+Util.getData(pData[2], 0,6)+"℃";
					mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
					NotifyUI(mCanbusData,0);
				}
				break;
			case 0x30:

				readAngleInfo(pData[2],pData[3]);
				break;
			case 0x4E://设置状态2

				read0x4eSetting(pData);
//			}
				break;
			case 0x4F://设置状态1
				//19款帝豪GL混动车型在DecoderRaiseGeelyEmgrand
				break;
			case 0x50://设置状态
				ReadSettingInfo(pData, size);
				break;
			case 0x40:
				Read360Info(pData, size);
				break;
			case 0x3F:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_19BinYue){
					if(Util.getData(pData[2],6) == 1){
						handleRightVideo(true);
						isRightVideo = true;
					} else {
						handleRightVideo(false);
						isRightVideo = false;
					}
				}
				break;
			case 0x54:
				readDrivingMode(pData);
				break;
			case 0x61:
				readPowerInfo(pData, size);
				break;
			case 0x7D://车门和转角用附件协议
				//售后20211222 兼容7D协议。不加车型判断。
				readVehicleInfo(pData);
				break;
			case 0x64://电量状态
			case 0x60:
				readElectricInfo(pData);
				break;
		}
		return false;
	}
	ISettingItem info_ele_type=new SettingItem();
	ISettingItem info_phone_Charge=new SettingItem();
	ISettingItem info_lock_discharge=new SettingItem();
	ICarInfoItem info_trip=new CarInfoItem();
	ISettingItem info_discharge_power=new SettingItem();
	ICarInfoItem info_current_power=new CarInfoItem();
	ICarInfoItem info_charge_power=new CarInfoItem();
	ICarInfoItem info_charging_station = new CarInfoItem();
	int discharge_power=0;
	private void readElectricInfo(byte[] pData){
		if (pData[0]==0x64){
			info_ele_type.setItemIndex(Util.getData(pData[2],7));
			info_phone_Charge.setItemIndex(Util.getData(pData[2],6));
			info_lock_discharge.setItemIndex(Util.getData(pData[2],5));
			discharge_power=pData[5];
			info_discharge_power.setShowValue(discharge_power+"%");
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData,0);
			info_trip.setTitle(getStr(R.string.lefttrip)+":");
			info_trip.setValue(pData[3]*256+pData[4]+"km");
			addCarInfo(info_trip);

			info_current_power.setTitle(getStr(R.string.item2_available_battery)+":");
			info_current_power.setValue(pData[6]+"%");
			addCarInfo(info_current_power);
			info_charge_power.setTitle(getStr(R.string.hw_jh_battery_percent));
			info_charge_power.setValue(pData[7]+"%");
			addCarInfo(info_charge_power);
		}else 	if (pData[0]==0x60){
			if(myCarInfoList==null) {
				myCarInfoList=new ArrayList<ICarInfoItem>();
			}
			info_charging_station.setTitle(getStr(R.string.charging_station_state));
			if(pData[2] == 0x00){
				info_charging_station.setValue(getStr(R.string.charging_station_not_working));
			}else if(pData[2] == 0x01){
				info_charging_station.setValue(getStr(R.string.charging_station_working));
			}else{
				info_charging_station.setValue("--");
			}
			addCarInfo(info_charging_station);
		}


		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData,0);
	}
	private void addCarInfo(ICarInfoItem iCarInfoItem){
		if (myCarInfoList==null){
			myCarInfoList=new ArrayList<>();
		}
		if(!myCarInfoList.contains(iCarInfoItem)) {
			myCarInfoList.add(iCarInfoItem);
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

	private void readPowerInfo(byte[] pData, int size){
		if(Util.getData(pData[2],7) == 0){
			mCanbusData.mCarStatus = 0;
		}else if(Util.getData(pData[2],7) == 1) {
			mCanbusData.mCarStatus = 1;
		}

		if(Util.getData(pData[2],6) == 1){
			mCanbusData.mIsShowBattery = 1;
		}else {
			mCanbusData.mIsShowBattery = 0;
		}

		if((pData[3] & 0xff) == 0x20){
			mCanbusData.mIsCharge = 0;
			mCanbusData.mMotorToBattery = 1;
			mCanbusData.mMotorToWheel = 1;
			mCanbusData.mEngineToMotor = 0;
			mCanbusData.mEngineToWheel = 0;
		}else if((pData[3] & 0xff) == 0x40){
			mCanbusData.mIsCharge = 1;
			mCanbusData.mMotorToBattery = 0;
			mCanbusData.mMotorToWheel = 0;
			mCanbusData.mEngineToMotor = 0;
			mCanbusData.mEngineToWheel = 0;
		}else if((pData[3] & 0xff) == 0x60){
			mCanbusData.mMotorToBattery = 1;
			mCanbusData.mMotorToWheel = 1;
			mCanbusData.mEngineToMotor = 1;
			mCanbusData.mEngineToWheel = 1;
		}

		NotifyUI(mCanbusData, pData[0]);
	}

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if(canActivity == null) {
			return;
		}
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if (imageID == R.drawable.can_tpms) {
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
		if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class.getName());
		}
		if (imageID == R.drawable.can_panorama) {
			byte[] cmdChange = new byte[3];
			cmdChange[0] = (byte) 0x82;
			cmdChange[1] = 0x01;
			cmdChange[2] = 0x01;
			sendCmdToCan(cmdChange, cmdChange.length);
			handle360Video(true);
		}
		if (imageID == R.drawable.can_power_n) {
			canActivity.switchFragment(Raise_GeelyPowerFragment.class.getName());
		}
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void Read360Info(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(Util.get1byteToShort(pData[2])==1) {
			handle360Video(true);
		}
		if(Util.get1byteToShort(pData[2])==0){
//			sendStringCmd("820100");
			handle360Video(false);
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_18YG_SUV_HI){
			if(pData[3] != 0x05){
				m3DMode = false;
			}else{
				m3DMode = true;
			}

			if(Util.getData(pData[4], 7) == 0){
				mTrail = false;
			}
			else{
				mTrail = true;
			}

			if(Util.getData(pData[4], 6) == 0){
				mSteer = false;
			}
			else{
				mSteer = true;
			}
			mHandler.sendEmptyMessage(CHANG);
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_HI
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_MILLION){
			item_static_line.setItemIndex(Util.getData(pData[5], 7));
			item_dynamic_line.setItemIndex(Util.getData(pData[5], 6));
			item_fisheye_accurate.setItemIndex(Util.getData(pData[5], 5));
			item_R5second_delay.setItemIndex(Util.getData(pData[5], 4));
			item_single_backcar.setItemIndex(Util.getData(pData[5], 3));
			item_support_direction.setItemIndex(Util.getData(pData[5], 2));
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}



	}
	@Override
	public void sendStringCmd(String str)
	{
		byte [] cmdArr=null;
		cmdArr=ConvertHelper.hexString2ByteArray(str);
		sendCmdToCan(cmdArr,cmdArr.length);
		cmdArr=null;
	}
	@Override
	public void goToOffset(int counter,int keyCode)
	{
		for(int i=0;i<counter;i++)
		{
			PerformSWCKey(keyCode);
		}
	}

	//中控设置
	ArrayList<ISettingItem> settingList=new ArrayList<ISettingItem>();
	IMenuItem menuSetting =new MenuItem();

	//车速锁止功能
	ISettingItem item0x00 = new SettingItem();
	//停车解锁,熄火解锁(16博越),下电自动解锁(18-20远景)
	ISettingItem item0x01 = new SettingItem();
	//开门转向灯双闪提示
	ISettingItem item0x02 = new SettingItem();
	//遥控落锁反馈
	ISettingItem item0x03 =new SettingItem();
	//闭锁后自动熄灭位置灯
	ISettingItem item0x04 =new SettingItem();
	//智能弯道灯
	ISettingItem item0x05 =new SettingItem();
	//电子助力模式选择
	ISettingItem item0x06 =new SettingItem();
	//遥控落锁反馈
	ISettingItem item0x07 =new SettingItem();
	//闭锁车门自动关窗
	ISettingItem item0x08 =new SettingItem();
	//闭锁关闭天窗遮阳帘
	ISettingItem item0x09 =new SettingItem();
	//日间行车灯
	ISettingItem item0x0A =new SettingItem();
	//设防提示类型
	ISettingItem item0x11 =new SettingItem();
	//透气模式
	ISettingItem item0x12 =new SettingItem();
	//ESC
	ISettingItem item0x13 =new SettingItem();
	//后视镜自动折叠
	ISettingItem item0x14 =new SettingItem();
	//自动紧急制动
	ISettingItem item0x15 = new SettingItem();
	//前碰撞预警
	ISettingItem item0x16 =new SettingItem();
	//智能远光灯跟车会车调节系统
	ISettingItem item0x17 =new SettingItem();
	//主动偏航警示系统
	ISettingItem item0x18 =new SettingItem();
	//报警距离
	ISettingItem item0x19 =new SettingItem();
	//语言
	ISettingItem item0x1A =new SettingItem();
	//低速提示音
	ISettingItem item0x1B = new SettingItem();
	//主题颜色
	ISettingItem item0x1C = new SettingItem();
	//不常充电模式
	ISettingItem item0x1D = new SettingItem();
	//任意门开启锁车报警配置
	ISettingItem item0x1E = new SettingItem();
	//靠近解锁配置
	ISettingItem item0x1F = new SettingItem();
	//离开上锁配置
	ISettingItem item0x20 = new SettingItem();
	//车窗防夹报警
	ISettingItem item0x21 = new SettingItem();
	//后备箱自动开启
	ISettingItem item0x22 = new SettingItem();
	//后备箱自动解锁距离
	ISettingItem item0x23 = new SettingItem();
	//后备箱无钥匙解锁
	ISettingItem item0x24 = new SettingItem();
	//SOC平衡点
	ISettingItem item0x25 = new SettingItem();
	//PM2.5实时监测
	ISettingItem item0x26 = new SettingItem();
	//伴我回家大灯开启时间
	ISettingItem item0x27 = new SettingItem();
	//胎压监控系统校准
	ISettingItem item0x28 = new SettingItem();
	//整车背光联动
	ISettingItem item0x29 = new SettingItem();
	//空调自动等级
	ISettingItem item0x2A = new SettingItem();
	//倒车后刮联动
	ISettingItem item0x2B = new SettingItem();
	//
	ISettingItem item0x2C = new SettingItem();
	ISettingItem item0x2D = new SettingItem();
	ISettingItem item0x2E = new SettingItem();
	ISettingItem item0x2F = new SettingItem();
	ISettingItem item0x30 = new SettingItem();

	ISettingItem item0x31 = new SettingItem();
	ISettingItem item0x32 = new SettingItem();
	ISettingItem item0x33 = new SettingItem();
	ISettingItem item0x34 = new SettingItem();
	ISettingItem item0x35 = new SettingItem();
	ISettingItem item0x36 = new SettingItem();
	ISettingItem item0x37 = new SettingItem();
	ISettingItem item0x38 = new SettingItem();

	ISettingItem item0x39 = new SettingItem();
//	ISettingItem item0x3A = new SettingItem();
	ISettingItem item0x3B = new SettingItem();
	ISettingItem item0x3C = new SettingItem();
	ISettingItem item0x3D = new SettingItem();
	ISettingItem item0x3E = new SettingItem();
	ISettingItem item0x3F = new SettingItem();
	ISettingItem item0x40 = new SettingItem();
	ISettingItem item0x41 = new SettingItem();

	ISettingItem item0x42 = new SettingItem();
	ISettingItem item0x43 = new SettingItem();
	ISettingItem item0x44 = new SettingItem();
	ISettingItem item0x45 = new SettingItem();
	ISettingItem item0x46 = new SettingItem();
	ISettingItem item0x47 = new SettingItem();
	ISettingItem item0x48 = new SettingItem();
	ISettingItem item0x49 = new SettingItem();
	ISettingItem item0x4A = new SettingItem();

	ISettingItem item0x55=new SettingItem();//车外照明
	ISettingItem item0x56=new SettingItem();//陡坡缓降
	//蜂鸣器
	ISettingItem item0x80 = new SettingItem();

	//16-20博越顶配的全景设置
	ISettingItem item_static_line = new SettingItem();
	ISettingItem item_dynamic_line = new SettingItem();
	ISettingItem item_fisheye_accurate = new SettingItem();
	ISettingItem item_R5second_delay = new SettingItem();
	ISettingItem item_single_backcar = new SettingItem();
	ISettingItem item_support_direction =new SettingItem();

	String[][] str00=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80020000","80020001" }};
	String[][] str01 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80020100","80020101" }};
	String[][] str02 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80020200","80020201" }};
	String[][] str03 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80020300","80020301" }};
	String[][] str04 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80020400","80020401" }};
	String[][] str05 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80020500","80020501" }};
	String[][] str06 =
			{{getStr(R.string.rs_gl_comfort),getStr(R.string.rs_gl_sport) }
					,{"80020600","80020601" }};
	String[][] str07 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80020700","80020701" }};
	String[][] str08 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80020800","80020801" }};
	String[][] str08_20YG_X6 =
			{{getStr(R.string.lock_car_auto_close_window),getStr(R.string.long_press_key_close_window) }
					,{"80020800","80020801" }};
	String[][] str09 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80020900","80020901" }};
	String[][] str0A =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80020A00","80020A01" }};
	String[][] str11 =
			{{getStr(R.string.rs_gl_light_speaker),getStr(R.string.rs_gl_light),getStr(R.string.GMOnlyHorn) }
					,{"80021100","80021101","80021102" }};
	String[][] str12 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80021200","80021201" }};
	String[][] str13 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80021300","80021301" }};
	String[][] str14 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80021400","80021401" }};
	String[][] str15 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80021500","80021501" }};
	String[][] str16 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80021600","80021601" }};
	String[][] str17 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80021700","80021701" }};
	String[][] str18 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80021800","80021801" }};
	String[][] str19 =
			{{getStr(R.string.raise_hd_near),getStr(R.string.bnr_jp_mid),getStr(R.string.bnr_jp_far),}
					,{"80021900","80021901","80021902" }};
	String[][] str1A =
			{{getStr(R.string.hw_gm_private_lang_ch),getStr(R.string.hw_gm_private_lang_eng) }
					,{"80021A00","80021A01" }};
	String[][] str1B =
			{{getStr(R.string.Low),getStr(R.string.Middle),getStr(R.string.High) }
					,{"80021B00","80021B01","80021B02" }};
	String[][] str1B_GSe =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"80021B00","80021B01"}};

	String[][] str_mini_1B =
			{{getStr(R.string.hw_gm_close),getStr(R.string.Low),getStr(R.string.Middle),getStr(R.string.High)}
					,{"80021B00","80021B80","80021B81","80021B82"}};

	String[][] str1C =
			{{getStr(R.string.blue),getStr(R.string.red),
					getStr(R.string.change_by_spped),getStr(R.string.yellow),},
					{"80021C00","80021C01","80021C02","80021C03"}};
	String[][] str1D =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80021D00","80021D01" }};
	String[][] str1E =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80021E00","80021E01" }};
	String[][] str1F =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80021F00","80021F01" }};
	String[][] str20 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80022000","80022001" }};
	String[][] str21 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80022100","80022101" }};
	String[][] str22 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80022200","80022201" }};
	String[][] str23 =
			{{getStr(R.string.short_distance),getStr(R.string.long_distance) },
					{"80022300","80022301"}};
	String[][] str24 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80022400","80022401" }};
	//0x25 SOC平衡点是范围值
	String[][] str26 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80022600","80022601" }};
	String[][] str27 =
			{{"30s","60s","90s",getStr(R.string.OFF) },
					{"80022700","80022701","80022702","800227FF"}};
	String[][] str28 =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80022800","80022801" }};
	String[][] str29 =
			{{"0","1","2","3","4","5","6","7","8","9","10" },
					{"80022900","80022901","80022902","80022903","80022904","80022905",
							"80022906","80022907","80022908","80022909","8002290A"}};
	String[][] str2A =
			{{getStr(R.string.gentle),getStr(R.string.hw_bk_comfort),getStr(R.string.tonic) }
					,{"80022A00","80022A01","80022A02" }};
	String[][] str2B =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80022B00","80022B01" }};
	String[][] str2C =
			{{"COMFORT", "ECO", "SPORT" }
					,{"80022C00","80022C01","80022C02" }};
	String[][] str2D =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80022D00","80022D01" }};
	String[][] str2E =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80022E00","80022E01" }};
	String[][] str2F =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),getStr(R.string.str_dark_night_streamer),getStr(R.string.str_starlight),getStr(R.string.str_rhythmic_fantasy)}
					,{"80022F00","80022F01","80022F02","80022F03","80022F04" }};
	String[][] str30 =
			{{getStr(R.string.all_door),getStr(R.string.raise_only_driver_door) }
					,{"80023000","80023001" }};

	String[][] str31 =
			{{getStr(R.string.Close),"10"+getStr(R.string.bnr_jp_unit_kmh) , "20" + getStr(R.string.bnr_jp_unit_kmh) }
					,{"80023100","80023101","80023102" }};
	String[][] str32 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80023200","80023201" }};
	String[][] str33 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80023300","80023301" }};
	String[][] str34 =
			{{getStr(R.string.bnr_jp_cd_stop),getStr(R.string.Close),getStr(R.string.Open),getStr(R.string.ventilate) }
					,{"80023400","80023401","80023402","80023403" }};
	String[][] str35 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80023500","80023501" }};
	String[][] str36 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80023600","80023601" }};
	String[][] str37 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80023700","80023701" }};
	String[][] str38 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80023800","80023801" }};

	String[][] str39 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80023900","80023901" }};

	String[][] str3A =
			{{getStr(R.string.Close),"30s","60s","90s" }
					,{"80023A00","80023A01","80023A02","80023A03" }};

	String[][] str3B =
			{{getStr(R.string.hw_gm_light_only),getStr(R.string.hw_gm_light_speaker) }
					,{"80023A00","80023A01" }};

	String[][] str3C =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80023C00","80023C01" }};

	String[][] str3D =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80023D00","80023D01" }};

	String[][] str3E =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80023E00","80023E01" }};

	String[][] str3F =
			{{getStr(R.string.smart_mode), "REV " + getStr(R.string.mode),
					"EV " + getStr(R.string.mode), "Save " + getStr(R.string.mode)}
					,{"80023F00","80023F01","80023F02","80023F03" }};

	String[][] str40 =
			{{getStr(R.string.str_set_default), "ECO+",
					getStr(R.string.ECOMode), getStr(R.string.Comfort),getStr(R.string.Sport),
					getStr(R.string.str_offroad),getStr(R.string.SnowMode),"MUD " + getStr(R.string.mode),
					"ROCK " +getStr(R.string.mode), getStr(R.string.Normal)}
					,{"80024000","80024001","80024002","80024003","80024004","80024005",
					"80024006","80024007","80024008","80024009"}};

	String[][] str40_Panda =
			{{getStr(R.string.Sport), getStr(R.string.Normal)}
					,{"80024004","80024009"}};

	String[][] str41=
			{{ "L1","L2","L3" }
					,{"80024101","80024102","80024103" }};

	String[][] str42 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80024200","80024201" }};

	String[][] str43 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80024300","80024301" }};

	String[][] str44 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80024400","80024401" }};

	String[][] str45 =
			{{getStr(R.string.Close),getStr(R.string.Open) }
					,{"80024500","80024501" }};

	String[][] str46 =
			{{"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"}
					,{"80024601","80024602","80024603","80024604","80024605",
					"80024606","80024607","80024608","80024609","8002460A", }};

	String[][] str47 =
			{{getStr(R.string.blue),getStr(R.string.red), getStr(R.string.yellow) }
					,{"80024700","80024701","80024702", }};


	String[][] str48={
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"80024800","80024801"}
	};

	String[][] str49={
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"80024900","80024901"}
	};

	String[][] str4A={
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"80024A00","80024A01"}
	};
	String[][] str55={
			{getStr(R.string.all_of),getStr(R.string.str_rear)+getStr(R.string.hw_gm_open),getStr(R.string.str_forward)+getStr(R.string.hw_gm_open),getStr(R.string.totally_open)},
			{"80025500","80025501","80025502","80025503"}
	};
	String[][] str56={
			{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{"80025600","80025601"}
	};

	String[][] str80=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"80028000","80028001" }};

	//0x82 16-20博越的全景
	String[][] str_static_line =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"82010D","82010C" }};
	String[][] str_dynamic_line =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"82010F","82010E" }};
	String[][] str_fish_eye =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"820111","820110" }};
	String[][] str_R5s =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"820113","820112" }};
	String[][] str_single_backcar =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"820115","820114" }};
	String[][] str_support_distance =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"820117","820116" }};


	private void initSetting() {

		//配置标题和选项
		item0x00.setItemTitle(getStr(R.string.rs_gl_speed_lock));
		item0x00.setItemDialogStr(str00);
		item0x01.setItemTitle(getStr(R.string.rs_gl_stop_unlock ));
		item0x01.setItemDialogStr(str01);
		item0x02.setItemTitle(getStr(R.string.rs_gl_open_door_light_tips ));
		item0x02.setItemDialogStr(str02);
		item0x03.setItemTitle(getStr(R.string.rs_gl_remote_lock ));
		item0x03.setItemDialogStr(str03);
		item0x04.setItemTitle(getStr(R.string.rs_gl_close_pos_light ));
		item0x04.setItemDialogStr(str04);
		item0x05.setItemTitle(getStr(R.string.rs_gl_smart_light ));
		item0x05.setItemDialogStr(str05);
		item0x06.setItemTitle(getStr(R.string.rs_gl_elec_assist_mode ));
		item0x06.setItemDialogStr(str06);
		item0x07.setItemTitle(getStr(R.string.rs_gl_remote_lock_by ));
		item0x07.setItemDialogStr(str07);
		item0x08.setItemTitle(getStr(R.string.rs_gl_lock_door_win ));
		item0x08.setItemDialogStr(str08);
		item0x09.setItemTitle(getStr(R.string.rs_gl_close_win_shiled ));
		item0x09.setItemDialogStr(str09);
		item0x0A.setItemTitle(getStr(R.string.rs_gl_day_light ));
		item0x0A.setItemDialogStr(str0A);
		item0x11.setItemTitle(getStr(R.string.rs_gl_defend_warn_mode ));
		item0x11.setItemDialogStr(str11);
		item0x12.setItemTitle(getStr(R.string.rs_gl_fresh_air));
		item0x12.setItemDialogStr(str12);
		item0x13.setItemTitle("ESC");
		item0x13.setItemDialogStr(str13);
		item0x14.setItemTitle(getStr(R.string.rs_gl_back_mirror));
		item0x14.setItemDialogStr(str14);
		item0x15.setItemTitle(getStr(R.string.geely_emergency_park));
		item0x15.setItemDialogStr(str15);
		item0x16.setItemTitle(getStr(R.string.geely_front_prewarn));
		item0x16.setItemDialogStr(str16);
		item0x17.setItemTitle(getStr(R.string.geely_smart_light));
		item0x17.setItemDialogStr(str17);
		item0x18.setItemTitle(getStr(R.string.geely_navi_system));
		item0x18.setItemDialogStr(str18);
		item0x19.setItemTitle(getStr(R.string.geely_alarm_system));
		item0x19.setItemDialogStr(str19);
		item0x1A.setItemTitle(getStr(R.string.raise_hd_launguage_mode));
		item0x1A.setItemDialogStr(str1A);
		item0x1B.setItemTitle(getStr(R.string.low_speed_warn_voice));
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_20GSe){
			item0x1B.setItemDialogStr(str1B_GSe);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_PandaMini){
			item0x1B.setItemDialogStr(str_mini_1B);
		} else {
			item0x1B.setItemDialogStr(str1B);
		}
		item0x1C.setItemTitle(getStr(R.string.hw_bk_theme_color));
		item0x1C.setItemDialogStr(str1C);
		item0x1D.setItemTitle(getStr(R.string.unusual_charging_mode));
		item0x1D.setItemDialogStr(str1D);
		item0x1E.setItemTitle(getStr(R.string.any_door_open_warn));
		item0x1E.setItemDialogStr(str1E);
		item0x1F.setItemTitle(getStr(R.string.get_close_unlock));
		item0x1F.setItemDialogStr(str1F);
		item0x20.setItemTitle(getStr(R.string.leave_lock));
		item0x20.setItemDialogStr(str20);
		item0x21.setItemTitle(getStr(R.string.window_avoid_warning));
		item0x21.setItemDialogStr(str21);
		item0x22.setItemTitle(getStr(R.string.trunk_auto_lock));
		item0x22.setItemDialogStr(str22);
		item0x23.setItemTitle(getStr(R.string.trunk_auto_lock_distance));
		item0x23.setItemDialogStr(str23);
		item0x24.setItemTitle(getStr(R.string.trunk_no_key_unlock));
		item0x24.setItemDialogStr(str24);
		item0x25.setItemTitle(getStr(R.string.soc_balance_point));
//        item0x25.setItemDialogStr(str25);
		item0x26.setItemTitle(getStr(R.string.PM25));
		item0x26.setItemDialogStr(str26);
		item0x27.setItemTitle(getStr(R.string.home_lamp_duration));
		item0x27.setItemDialogStr(str27);
		item0x28.setItemTitle(getStr(R.string.tpms_check));
		item0x28.setItemDialogStr(str28);
		item0x29.setItemTitle(getStr(R.string.car_backlight));
		item0x29.setItemDialogStr(str29);
		item0x2A.setItemTitle(getStr(R.string.hvac_auto_rank));
		item0x2A.setItemDialogStr(str2A);
		item0x2B.setItemTitle(getStr(R.string.backcar_rainbrush_linkage));
		item0x2B.setItemDialogStr(str2B);
		item0x2C.setItemTitle(getStr(R.string.mp_page3));
		item0x2C.setItemDialogStr(str2C);
		item0x2D.setItemTitle(getStr(R.string.rain_auto_close_window));
		item0x2D.setItemDialogStr(str2D);
		item0x2E.setItemTitle(getStr(R.string.power_on_lock_warning));
		item0x2E.setItemDialogStr(str2E);
		item0x2F.setItemTitle(getStr(R.string.greeting_light));
		item0x2F.setItemDialogStr(str2F);
		item0x30.setItemTitle(getStr(R.string.remote_key_unlock));
		item0x30.setItemDialogStr(str30);

		item0x31.setItemTitle(getStr(R.string.auto_trip_lock));
		item0x31.setItemDialogStr(str31);
		item0x32.setItemTitle(getStr(R.string.str_slow_down_parking));
		item0x32.setItemDialogStr(str32);
		item0x33.setItemTitle(getStr(R.string.str_reading_light_switch));
		item0x33.setItemDialogStr(str33);
		item0x34.setItemTitle( getStr(R.string.str_toyota_skylight));
		item0x34.setItemDialogStr(str34);
		item0x35.setItemTitle(getStr(R.string.str_active_cabin_cleaning));
		item0x35.setItemDialogStr(str35);
		item0x36.setItemTitle(getStr(R.string.air_self_drying));
		item0x36.setItemDialogStr(str36);
		item0x37.setItemTitle(getStr(R.string.str_parking_timed_ventilation));
		item0x37.setItemDialogStr(str37);
		item0x38.setItemTitle(getStr(R.string.park_assist));
		item0x38.setItemDialogStr(str38);
		item0x39.setItemTitle(getStr(R.string.FrontWiper));
		item0x39.setItemDialogStr(str39);
//		item0x3A.setItemTitle(getStr(R.string.hw_chAn_front_light_delay));
//		item0x3A.setItemDialogStr(str3A);
		item0x3B.setItemTitle(getStr(R.string.str_car_search_alarm));
		item0x3B.setItemDialogStr(str3B);
		item0x3C.setItemTitle(getStr(R.string.str_avas_disabled));
		item0x3C.setItemDialogStr(str3C);
		item0x3D.setItemTitle(getStr(R.string.str_avm_road_calibration));
		item0x3D.setItemDialogStr(str3D);
		item0x3E.setItemTitle(getStr(R.string.str_super_lock_setting));
		item0x3E.setItemDialogStr(str3E);
		item0x3F.setItemTitle(getStr(R.string.hw_jh_drive_mode) + "1");
		item0x3F.setItemDialogStr(str3F);
		item0x40.setItemTitle(getStr(R.string.hw_jh_drive_mode) + "2");
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_PandaMini ){
			item0x40.setItemDialogStr(str40_Panda);
		}else {
			item0x40.setItemDialogStr(str40);
		}

		item0x41.setItemTitle(getStr(R.string.hw_jac_power_cyc));
		item0x41.setItemDialogStr(str41);
		item0x42.setItemTitle(getStr(R.string.raise_kia_blind));
		item0x42.setItemDialogStr(str42);
		item0x43.setItemTitle(getStr(R.string.hw_gm_warn_sound));
		item0x43.setItemDialogStr(str43);
		item0x44.setItemTitle(getStr(R.string.light_related_driving_modes));
		item0x44.setItemDialogStr(str44);
		item0x45.setItemTitle(getStr(R.string.jac_atmos_lamp_switch));
		item0x45.setItemDialogStr(str45);
		item0x46.setItemTitle(getStr(R.string.bnr_ford_atoms_brightness));
		item0x46.setItemDialogStr(str46);
		item0x47.setItemTitle(getStr(R.string.changan_envlight_color));
		item0x47.setItemDialogStr(str47);
		item0x48.setItemTitle(getStr(R.string.GolfSteerwheelheating));
		item0x48.setItemDialogStr(str48);
		item0x49.setItemTitle(getStr(R.string.front_window_wash));
		item0x49.setItemDialogStr(str49);
		item0x4A.setItemTitle(getStr(R.string.front_window_heating));
		item0x4A.setItemDialogStr(str4A);
		item0x55.setItemTitle(getStr(R.string.str_exter_light));
		item0x55.setItemDialogStr(str55);
		item0x56.setItemTitle(getStr(R.string.str_steep_slope_slow_down));
		item0x56.setItemDialogStr(str56);

		item0x80.setItemTitle(getStr(R.string.beep));
		item0x80.setItemDialogStr(str80);

		//16-20博越（0x82全景）
		item_static_line.setItemTitle(getStr(R.string.geely_static_line));
		item_static_line.setItemDialogStr(str_static_line);
		item_dynamic_line.setItemTitle(getStr(R.string.geely_dynamic_line));
		item_dynamic_line.setItemDialogStr(str_dynamic_line);
		item_fisheye_accurate.setItemTitle(getStr(R.string.geely_finsh_eye));
		item_fisheye_accurate.setItemDialogStr(str_fish_eye);
		item_R5second_delay.setItemTitle(getStr(R.string.geely_R5s));
		item_R5second_delay.setItemDialogStr(str_R5s);
		item_single_backcar.setItemTitle(getStr(R.string.geely_single_backcar));
		item_single_backcar.setItemDialogStr(str_single_backcar);
		item_support_direction.setItemTitle(getStr(R.string.geely_support_direction));
		item_support_direction.setItemDialogStr(str_support_distance);

		//全景设置
		settingList=addToSettingItem(settingList, item_static_line);
		settingList=addToSettingItem(settingList, item_dynamic_line);
		settingList=addToSettingItem(settingList, item_fisheye_accurate);
		settingList=addToSettingItem(settingList, item_R5second_delay);
		settingList=addToSettingItem(settingList, item_single_backcar);
		settingList=addToSettingItem(settingList, item_support_direction);


		item0x01.setItemTitle(getStr(R.string.rs_gl_18yg1));
		item0x02.setItemTitle(getStr(R.string.rs_gl_18yg3));
		item0x03.setItemTitle(getStr(R.string.rs_gl_18yg2));
		item0x04.setItemTitle(getStr(R.string.rs_gl_18yg4));

		item0x08.setItemDialogStr(str08_20YG_X6);

		settingList=addToSettingItem(settingList, item0x00);
		settingList=addToSettingItem(settingList, item0x01);
		settingList=addToSettingItem(settingList, item0x02);
		settingList=addToSettingItem(settingList, item0x03);
		settingList=addToSettingItem(settingList, item0x04);
		settingList=addToSettingItem(settingList, item0x05);
		settingList=addToSettingItem(settingList, item0x06);
		settingList=addToSettingItem(settingList, item0x07);
		settingList=addToSettingItem(settingList, item0x09);
		settingList=addToSettingItem(settingList, item0x08);
		settingList=addToSettingItem(settingList, item0x0A);
		settingList=addToSettingItem(settingList, item0x11);
		settingList=addToSettingItem(settingList, item0x12);
		settingList=addToSettingItem(settingList, item0x13);
		settingList=addToSettingItem(settingList, item0x14);
		settingList=addToSettingItem(settingList, item0x15);
		settingList=addToSettingItem(settingList, item0x16);
		settingList=addToSettingItem(settingList, item0x17);
		settingList=addToSettingItem(settingList, item0x18);
		settingList=addToSettingItem(settingList, item0x19);
		settingList=addToSettingItem(settingList, item0x2A);
		settingList=addToSettingItem(settingList, item0x2B);
		settingList=addToSettingItem(settingList, item0x2C);
		settingList=addToSettingItem(settingList, item0x2E);
		settingList=addToSettingItem(settingList, item0x2F);
		settingList=addToSettingItem(settingList, item0x20);
		settingList=addToSettingItem(settingList, item0x21);
		settingList=addToSettingItem(settingList, item0x22);
		settingList=addToSettingItem(settingList, item0x23);
		settingList=addToSettingItem(settingList, item0x24);
		settingList=addToSettingItem(settingList, item0x25);
		settingList=addToSettingItem(settingList, item0x26);
		settingList=addToSettingItem(settingList, item0x29);
		settingList=addToSettingItem(settingList, item0x27);
		settingList=addToSettingItem(settingList, item0x28);
		settingList=addToSettingItem(settingList, item0x2D);
		settingList=addToSettingItem(settingList, item0x3B);
		settingList=addToSettingItem(settingList, item0x3C);
		settingList=addToSettingItem(settingList, item0x3D);
		settingList=addToSettingItem(settingList, item0x3E);
		settingList=addToSettingItem(settingList, item0x3F);
		settingList=addToSettingItem(settingList, item0x30);
		settingList=addToSettingItem(settingList, item0x31);
		settingList=addToSettingItem(settingList, item0x32);
		settingList=addToSettingItem(settingList, item0x33);
		settingList=addToSettingItem(settingList, item0x34);
		settingList=addToSettingItem(settingList, item0x35);
		settingList=addToSettingItem(settingList, item0x36);
		settingList=addToSettingItem(settingList, item0x37);
		settingList=addToSettingItem(settingList, item0x38);
		settingList=addToSettingItem(settingList, item0x39);
		settingList=addToSettingItem(settingList, item0x40);
		settingList=addToSettingItem(settingList, item0x41);
		settingList=addToSettingItem(settingList, item0x42);
		settingList=addToSettingItem(settingList, item0x43);
		settingList=addToSettingItem(settingList, item0x44);
		settingList=addToSettingItem(settingList, item0x45);
		settingList=addToSettingItem(settingList, item0x46);
		settingList=addToSettingItem(settingList, item0x47);
		settingList=addToSettingItem(settingList, item0x48);
		settingList=addToSettingItem(settingList, item0x49);
		settingList=addToSettingItem(settingList, item0x4A);
		settingList=addToSettingItem(settingList, item0x55);
		settingList=addToSettingItem(settingList, item0x56);
		settingList=addToSettingItem(settingList, item0x80);

		info_ele_type.setItemTitle(getStr(R.string.lefttrip)+getStr(R.string.HDF1_standard));
		String[][] str_ele_type={
				{"CLTC","WLTP"},
				{"83020200","83020201"}
		};
		info_ele_type.setItemDialogStr(str_ele_type);
		settingList=addToSettingItem(settingList,info_ele_type);

		info_phone_Charge.setItemTitle(getStr(R.string.str_wireless_charge_phone));
		String[][] str_phone_charge={
				{getStr(R.string.OFF),getStr(R.string.ON)},
				{"83020100","83020101"}
		};
		info_phone_Charge.setItemDialogStr(str_phone_charge);
		settingList=addToSettingItem(settingList,info_phone_Charge);

		info_lock_discharge.setItemTitle(getStr(R.string.str_lock_discharge));
		String[][] str_lock_discharge={
				{getStr(R.string.OFF),getStr(R.string.ON)},
				{"83020300","83020301"}
		};
		info_lock_discharge.setItemDialogStr(str_lock_discharge);
		settingList=addToSettingItem(settingList,info_lock_discharge);

		info_discharge_power.setItemTitle(getStr(R.string.str_discharge_target_power));
		info_discharge_power.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		info_discharge_power.setShowValue(discharge_power+"%");
		settingList=addToSettingItem(settingList,info_discharge_power);

		settingList=addToSettingItem(settingList, item0x28);

		menuSetting.setMenuTitle("setting");
		menuSetting.setSettingItem(settingList);

		allMenu=addToMenu(allMenu, menuSetting);
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_18YG
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_18YG_SUV_HI){//SUV
			//18-20款远景
			item0x00.setItemIndex(Util.getData(pData[6],3));
			item0x01.setItemIndex(Util.getData(pData[6],7));
			item0x02.setItemIndex(Util.getData(pData[6],5));
			item0x03.setItemIndex(Util.getData(pData[6],6));
			item0x04.setItemIndex(Util.getData(pData[6],4));
			item0x08.setItemIndex(Util.getData(pData[6],1));
			item0x05.setItemIndex(Util.getData(pData[3],7));
			item0x06.setItemIndex(Util.getData(pData[4],7));
			item0x07.setItemIndex(Util.getData(pData[4],6));
			item0x09.setItemIndex(Util.getData(pData[4],4));
			item0x0A.setItemIndex(Util.getData(pData[4],3));//20Binrui
			item0x11.setItemIndex(Util.getData(pData[5],7));
			item0x12.setItemIndex(Util.getData(pData[4],2));
			item0x13.setItemIndex(Util.getData(pData[6],2));
			item0x14.setItemIndex(Util.getData(pData[3],6));
			item0x15.setItemIndex(Util.getData(pData[7],7));
			//前碰撞预警
			item0x16.setItemIndex(Util.getData(pData[7],6));
			//智能远光灯跟车会车调节系统
			item0x17.setItemIndex(Util.getData(pData[7],5));
			//主动偏航警示系统
			item0x18.setItemIndex(Util.getData(pData[7],4));
			//报警距离
			item0x19.setItemIndex(Util.getData(pData[7],2,3));
			item0x1E.setItemIndex(Util.getData(pData[5],2));
			item0x1F.setItemIndex(Util.getData(pData[5],1));
			item0x20.setItemIndex(Util.getData(pData[5],0));
			item0x22.setItemIndex(Util.getData(pData[5],4));
			item0x23.setItemIndex(Util.getData(pData[5],5));
			item0x24.setItemIndex(Util.getData(pData[5],3));
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_HI
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_LO
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_21Jiaji
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_20Binrui
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_20Haoyue
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_MILLION){

			//熄火解锁
			item0x01.setItemIndex(Util.getData(pData[7],1));
			//闭锁后自动熄灭位置灯
			item0x04.setItemIndex(Util.getData(pData[7],0));

			item0x00.setItemIndex(Util.getData(pData[2],7));

			item0x02.setItemIndex(Util.getData(pData[2],5));
			item0x03.setItemIndex(Util.getData(pData[2],4));

			item0x05.setItemIndex(Util.getData(pData[3],7));
			item0x06.setItemIndex(Util.getData(pData[4],7));
			item0x07.setItemIndex(Util.getData(pData[4],6));
			item0x08.setItemIndex(Util.getData(pData[4],5));//21Jiaji/20Haoyue
			item0x09.setItemIndex(Util.getData(pData[4],4));
			item0x0A.setItemIndex(Util.getData(pData[4],3));//20Binrui
			item0x11.setItemIndex(Util.getData(pData[5],7));
			item0x12.setItemIndex(Util.getData(pData[4],2));
			item0x13.setItemIndex(Util.getData(pData[6],2));
			item0x14.setItemIndex(Util.getData(pData[3],6));
			item0x15.setItemIndex(Util.getData(pData[7],7));
			//前碰撞预警
			item0x16.setItemIndex(Util.getData(pData[7],6));
			//智能远光灯跟车会车调节系统
			item0x17.setItemIndex(Util.getData(pData[7],5));
			//主动偏航警示系统
			item0x18.setItemIndex(Util.getData(pData[7],4));
			//报警距离
			item0x19.setItemIndex(Util.getData(pData[7],2,3));
			item0x1E.setItemIndex(Util.getData(pData[5],2));
			item0x1F.setItemIndex(Util.getData(pData[5],1));
			item0x20.setItemIndex(Util.getData(pData[5],0));
			item0x22.setItemIndex(Util.getData(pData[5],4));
			item0x23.setItemIndex(Util.getData(pData[5],5));
			item0x24.setItemIndex(Util.getData(pData[5],3));
		}else {
			item0x00.setItemIndex(Util.getData(pData[2],7));
			item0x01.setItemIndex(Util.getData(pData[2],6));
			item0x02.setItemIndex(Util.getData(pData[2],5));
			item0x03.setItemIndex(Util.getData(pData[2],4));
			item0x04.setItemIndex(Util.getData(pData[2],3));

			item0x05.setItemIndex(Util.getData(pData[3],7));
			item0x06.setItemIndex(Util.getData(pData[4],7));
			item0x07.setItemIndex(Util.getData(pData[4],6));
			item0x08.setItemIndex(Util.getData(pData[4],5));//21Jiaji/20Haoyue
			item0x09.setItemIndex(Util.getData(pData[4],4));
			item0x0A.setItemIndex(Util.getData(pData[4],3));//20Binrui
			item0x11.setItemIndex(Util.getData(pData[5],7));
			item0x12.setItemIndex(Util.getData(pData[4],2));
			item0x13.setItemIndex(Util.getData(pData[6],2));
			item0x14.setItemIndex(Util.getData(pData[3],6));
			item0x15.setItemIndex(Util.getData(pData[7],7));
			//前碰撞预警
			item0x16.setItemIndex(Util.getData(pData[7],6));
			//智能远光灯跟车会车调节系统
			item0x17.setItemIndex(Util.getData(pData[7],5));
			//主动偏航警示系统
			item0x18.setItemIndex(Util.getData(pData[7],4));
			//报警距离
			item0x19.setItemIndex(Util.getData(pData[7],2,3));
			item0x1E.setItemIndex(Util.getData(pData[5],2));
			item0x1F.setItemIndex(Util.getData(pData[5],1));
			item0x20.setItemIndex(Util.getData(pData[5],0));
			item0x22.setItemIndex(Util.getData(pData[5],4));
			item0x23.setItemIndex(Util.getData(pData[5],5));
			item0x24.setItemIndex(Util.getData(pData[5],3));
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	private void readLanguage(byte[] pData){
		item0x1A.setItemIndex(pData[2]);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * 0到54 范围
	 * -1 右
	 * 1 左
	 * 右视不显示轨迹
	 */
	private void readAngleInfo(byte dataH,byte dataL) {
//    	if(mCanbusData.getRightVideo()==1) {
//			 CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
//			 return ;
//		}
		int eps=0;
		int direction = 0;
		int epstemp = Util.get2byteToInt(dataH,dataL );
		if(Util.getData(dataH, 7, 7)==1) {
			direction=-1;
			eps=54-(epstemp/100)%100;
		}else {
			direction=1;
			eps=epstemp/100;
		}


		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadKeyInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		release_type=1;
		if((pData[3] & 0xff) == 1){
			press_type=1;
			handleSWCPress(pData[2] & 0xFF);
		}else if((pData[3] & 0xff) == 0){
			handleSWCRelease(mCurrentSWCKeyCode);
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
			case 0x08://phone
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x09:
				if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
						BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
				{
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				}else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x0F:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x10:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x40:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_19BinYue) {
					handleRightVideo(!isRightVideo);
					isRightVideo = !isRightVideo;
				}
				break;
			case 0x80:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0xAF://方控切换仪表
				messageWindow.strWarning="方控切换仪表";
				messageWindow.RefreshWithoutTimeout();
				break;
			case 0xAE://方控切换主机
				messageWindow.strWarning="方控切换主机";
				messageWindow.RefreshWithoutTimeout();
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
		// TODO Auto-generated method stub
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
	 * @param pData
	 * @param size
	 */
	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		//	Log.i(TAG, "radar mRadarView ");
		if(pData[0]==0x25)
		{
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mRearMidRight =getRadarLevel(pData[4]);
			mRadarVedioView.mRearRight =getRadarLevel(pData[5]);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2]);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3]);
			mFrontRadarView.mRearMidRight =getRadarLevel(pData[4]);
			mFrontRadarView.mRearRight =getRadarLevel(pData[5]);
		}
		if(pData[0]==0x26)
		{
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3]);
			mFrontRadarView.mFrontMidRight =getRadarLevel(pData[4]);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[5]);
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

	/**
	 * @param pData
	 * @param size
	 */
	String version="";
	private void ReadVersionInfo(byte[] pData, int size) {
		byte[] data  = new byte[size];
		for(int i = 0;i < size - 2;i++)
		{
			data[i] = pData[i+2];
		}
		version = "";
		try {
			version = new String(data,"ISO-8859-1");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		if(hasPM25) {
			mCanbusData.CanVersion =version+"  "+"PM2.5"+
					getStr(R.string.byd_inside)+pm_value_inner+pm_level_inner
					+"/"+getStr(R.string.byd_outside)+pm_value_outter+pm_level_outter;
		}else{
			mCanbusData.CanVersion =version+"";

		}
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mCanbusData, pData[1]);
	}

	/**
	 * @param pData
	 * @param size
	 */
	float barTemp;
	int tempTemp;
	private void ReadTpmsInfo(byte[] pData, int size) {
		//左前胎压处理
		tpmsList.clear();
		String pressMsg = "";
		barTemp=(float) ((float)Util.get1byteToShort(pData[4])*1.366);
		if (Util.getData(pData[2],6,7)==1){
			front_left_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA"+"  "+getStr(R.string.rs_gl_tpms_press_low));
		}else if (Util.getData(pData[2],6,7)==2){
			front_left_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA"+"  "+getStr(R.string.rs_gl_tpms_press_high));
		}else {
			front_left_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA");
		}
		tempTemp=Util.get1byteToShort(pData[8])-50;
		if (Util.getData(pData[2],5)==1){
			front_left_tpms.setTempStr(tempTemp+"℃"+"  "+getStr(R.string.rs_gl_tpms_temp_high));
		}else {
			front_left_tpms.setTempStr(tempTemp+"℃");
		}

		front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
		tpmsList.add(front_left_tpms);

		//pressMsg = "";
		barTemp=(float) ((float)Util.get1byteToShort(pData[5])*1.366);
		if (Util.getData(pData[2],2,3)==1){
			front_right_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA"+"  "+getStr(R.string.rs_gl_tpms_press_low));
		}else if (Util.getData(pData[2],2,3)==2){
			front_right_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA"+"  "+getStr(R.string.rs_gl_tpms_press_high));
		}else {
			front_right_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA");
		}
		tempTemp=Util.get1byteToShort(pData[9])-50;
		if (Util.getData(pData[2],1)==1){
			front_right_tpms.setTempStr(tempTemp+"℃"+"  "+getStr(R.string.rs_gl_tpms_temp_high));
		}else {
			front_right_tpms.setTempStr(tempTemp+"℃");
		}

		front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
		tpmsList.add(front_right_tpms);

		//pressMsg = "";
		barTemp=(float) ((float)Util.get1byteToShort(pData[6])*1.366);
		if (Util.getData(pData[3],6,7)==1){
			rear_left_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA"+"  "+getStr(R.string.rs_gl_tpms_press_low));
		}else if (Util.getData(pData[3],6,7)==2){
			rear_left_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA"+"  "+getStr(R.string.rs_gl_tpms_press_high));
		}else {
			rear_left_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA");
		}
		tempTemp=Util.get1byteToShort(pData[10])-50;
		if (Util.getData(pData[3],5)==1){
			rear_left_tpms.setTempStr(tempTemp+"℃"+"  "+getStr(R.string.rs_gl_tpms_temp_high));
		}else {
			rear_left_tpms.setTempStr(tempTemp+"℃");
		}
		rear_left_tpms.setTempStr(tempTemp+"℃");

		rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
		tpmsList.add(rear_left_tpms);

		//pressMsg = "";
		barTemp=(float) ((float)Util.get1byteToShort(pData[7])*1.366);
		if (Util.getData(pData[2],2,3)==1){
			rear_right_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA"+"  "+getStr(R.string.rs_gl_tpms_press_low));
		}else if (Util.getData(pData[2],2,3)==2){
			rear_right_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA"+"  "+getStr(R.string.rs_gl_tpms_press_high));
		}else {
			rear_right_tpms.setPressureStr(Util.floatCutOne(barTemp)+" KPA");
		}
		tempTemp=Util.get1byteToShort(pData[11])-50;
		if (Util.getData(pData[2],1)==1){
			rear_right_tpms.setTempStr(tempTemp+"℃"+"  "+getStr(R.string.rs_gl_tpms_temp_high));
		}else {
			rear_right_tpms.setTempStr(tempTemp+"℃");
		}
		rear_right_tpms.setTempStr(tempTemp+"℃");

		rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
		tpmsList.add(rear_right_tpms);
		//pressMsg = "";
		//	barTemp=(float) ((float)Util.get1byteToShort(pData[6])*0.02745);
		bk_tpms.setPressureStr("_._");
		//tempTemp=Util.get1byteToShort(pData[2])-40;
		//bk_tpms.setTempStr(tempTemp+"℃");

		bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
		//bk_tpms.setTyrePressMsg(pressMsg);
		tpmsList.add(bk_tpms);
		if (Util.getData(pData[3],0)==1){
			rear_right_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_senor_err));
		}else if (Util.getData(pData[12],4)==1){
			rear_right_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_blow));
		}else {
			rear_right_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_normal));
		}

		if (Util.getData(pData[3],4)==1){
			rear_left_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_senor_err));
		}else if (Util.getData(pData[12],5)==1){
			rear_left_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_blow));
		}else {
			rear_left_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_normal));
		}

		if (Util.getData(pData[2],0)==1){
			rear_left_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_senor_err));
		}else if (Util.getData(pData[12],6)==1){
			front_right_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_blow));
		}else {
			front_right_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_normal));
		}

		if (Util.getData(pData[2],4)==1){
			front_left_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_senor_err));
		}else if (Util.getData(pData[12],7)==1){
			front_left_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_blow));
		}else {
			front_left_tpms.setTyrePressMsg(getStr(R.string.rs_gl_tpms_normal));
		}

		mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);

	}

	private String dealTpmsWarn( int warn)
	{
		String str="";
		switch(warn) {
			case 0:
				str=getStr(R.string.rs_gl_tpms_normal);
				break;
			case 4:
				str=getStr(R.string.rs_gl_tpms_press_low);
				break;
			case 8:
				str=getStr(R.string.rs_gl_tpms_press_high);
				break;
			case 2:
				str=getStr(R.string.rs_gl_tpms_temp_high);
				break;
//			case 4:
//				str=getStr(R.string.rs_gl_tpms_blow);
//				break;
			case 1:
				str=getStr(R.string.rs_gl_tpms_senor_err);
				break;

		}
		return str;
	}

	int  old_outdoor_data=0;

	private int pm_value_inner=-1;
	private int pm_value_outter = -1;
	private String pm_level_inner="";
	private String pm_level_outter="";
	private boolean hasPM25 = false;

	private void ReadAirInfo(byte[] pData, int size)
	{
		air_obj.airPower(Util.getData(pData[2], 7, 7));

		air_obj.AC(Util.getData(pData[2],6,6));
		if(Util.getData(pData[2], 5,5)==0)
		{
			air_obj.cycleMode(2);
		}else if(Util.getData(pData[2], 5,5)==1)
		{
			air_obj.cycleMode(1);
		}

		if(Util.getData(pData[2], 4, 4)==1) {
			air_obj.ACMax(2);
		}else {
			air_obj.ACMax(0);
		}

		air_obj.autoMode(Util.getData(pData[2], 3, 3));
		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
		air_obj.frontDisFog(Util.getData(pData[2],0,0));

		air_obj.windMode(dealWindMode(pData[3]));
		air_obj.windLevelMax(8);
		air_obj.windLevel(pData[4]);

		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_GEELY_80VFengye){
			if(Util.getData(pData[8], 4, 5)>0) {
				air_obj.setIon(1);
			}else {
				air_obj.setIon(0);
			}
		}else {
			if(Util.getData(pData[8], 4, 5)>1) {
				air_obj.setIon(1);
			}else {
				air_obj.setIon(0);
			}
		}

		air_obj.leftChairHeat(Util.getData(pData[8], 2, 3));
		air_obj.rightChairHeat(Util.getData(pData[8], 0, 1));

		if(Util.getData(pData[8], 7, 7)==1) {
			air_obj.cycleMode(3);
		}

		if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_X1
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_PandaMini
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_17YG
		) {
			air_obj.setLeftTemp(( Util.get1byteToShort(pData[5]))  + 15 + getStr(R.string.Centigrade));
			air_obj.setRightTemp(( Util.get1byteToShort(pData[5])) + 15 + getStr(R.string.Centigrade));
		}else {
			air_obj.setLeftTemp( dealTemp(pData[6]));
			air_obj.setRightTemp(dealTemp(pData[7]));
		}

		if ( (air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) &&  CanApp.air_show) {
			mAirView.Refresh();
		} else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
	}

	private void readPM(byte[] pData, int size){
		//GS GL PM2.5实时监测
		pm_value_inner=Util.get2byteToInt(pData[9], pData[10]);
		pm_value_outter=Util.get2byteToInt(pData[11], pData[12]);
		pm_level_inner = getPM25Level(pm_value_inner);
		pm_level_outter = getPM25Level(pm_value_outter);
		hasPM25 = Util.getData(pData[8],6)==1;
		if(hasPM25) {
			mCanbusData.CanVersion =version+" "+ "PM2.5:"+
					getStr(R.string.byd_inside)+pm_value_inner+pm_level_inner
					+"/"+getStr(R.string.byd_outside)+pm_value_outter+pm_level_outter;
		}else{
			mCanbusData.CanVersion =version+"";
		}
		mCanbusData.setRefreshType(CanBaseData.CanVersionType);
		NotifyUI(mCanbusData, pData[1]);
	}

	private String getPM25Level(int pm_level){
		String str_pm_level="";
		if(pm_level>0&&pm_level<=0x31) {
			str_pm_level=getStr(R.string.bnr_jp_you);
		}else if(pm_level>=0x32&&pm_level<=0x63) {
			str_pm_level=getStr(R.string.bnr_jp_liang);
		}else if(pm_level>=0x64&&pm_level<=0x95) {
			str_pm_level=getStr(R.string.bnr_jp_qd_worst);
		}else if(pm_level>=0x96&&pm_level<=0xC7) {
			str_pm_level=getStr(R.string.bnr_jp_mid_worst);
		}else if(pm_level>=0xC8&&pm_level<=0x12B) {
			str_pm_level=getStr(R.string.bnr_jp_zd_worst);
		}else if(pm_level>=0x12C&&pm_level<=0x03E7) {
			str_pm_level=getStr(R.string.bnr_jp_yz_worst);
		}
		return str_pm_level;
	}

	@Override
	public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
	                         int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
	                         int mHour, int mMinute, int mSecond) {
		if(mTitle!=null) {
			if(mTitle.length()>10) {
				mTitle=mTitle.substring(0, 9);
			}
		}
		int length_title=0;
		try {
			length_title= mTitle.getBytes("UTF-16LE").length;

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
		title_arr[2]=0x11;
		sendSrcCmdByCharSet(title_arr,mTitle,3,"UTF-16LE");
		//
		int len_alblum=0;
		if(mAlbum!=null) {
			if(mAlbum.length()>10) {
				mAlbum=mAlbum.substring(0, 9);
			}
		}
		try {
			len_alblum= mAlbum.getBytes("UTF-16LE").length;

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
		mAlbumArr[2]=0x11;
		sendSrcCmdByCharSet(mAlbumArr,mAlbum,3,"UTF-16LE");
		//
		int len_atist=0;
		if(mArtist!=null) {
			if(mArtist.length()>10) {
				mArtist=mArtist.substring(0, 9);
			}
		}
		try {
			len_atist= mArtist.getBytes("UTF-16LE").length;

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
		mArtistArr[2]=0x11;
		sendSrcCmdByCharSet(mArtistArr,mArtist,3,"UTF-16LE");
	}

	@Override
	public synchronized void sendSrcCmdByCharSet(byte [] srcCmd,String cmd,int offset,String charSet) {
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
		}
	}

	@Override
	public synchronized void ModeChangCallBack(int curMode, String arg1) {
		// TODO Auto-generated method stub
		super.ModeChangCallBack(curMode, arg1);
		byte[] data = new byte[4];
		data[0] = (byte) 0xC0;
		data[1] = 0x02;
		data[3] = 0x00;
		switch(curMode){
			case POWER_OFF:
				data[2] = 0x00;
				sendCmdToCan(data, data.length);
				break;
			case AppMode.MUSIC:
			case AppMode.VIDEO:
				data[2] = 0x08;
				sendCmdToCan(data, data.length);
				break;
			case AppMode.BTA2DP:
				data[2] = 0x0B;
				sendCmdToCan(data, data.length);
				break;
			case AppMode.AUX:
			case AppMode.NAVI:
				data[2] = 0x0C;
				sendCmdToCan(data, data.length);
				break;
		}
	}
	@Override
	public void BtInfo(int type) {
		// TODO Auto-generated method stub
		super.BtInfo(type);
		boolean hasText = true;
		if(BTinfo2.bt_status ==BTinfo2.BT_CONNECT_DISCONNECT){
			sendStringCmd("C5020000");
			hasText = false;
		}else{
			if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_DIALING) {
				sendStringCmd("C5020012");
			}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_INCALL) {
				sendStringCmd("C5020014");
			}else if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_RINGING) {
				sendStringCmd("C5020011");
			}else{
				sendStringCmd("C5020110");
				hasText = false;
			}
		}
		//
		if(hasText){
			String name = BTinfo.mBTCALLUser;
			if(name==null) {
				name = BTinfo.mBTCALLNumber;
			}
			if(name == null){
				name = "    ";
			}
			if(name.length()>0) {
				if(name!=null) {
					if(name.length()>14) {
						name=name.substring(0, 13)+"...";
					}
				}
				int length_user=0;
				try {
					length_user= name.getBytes("UTF-16LE").length;
					byte []  user_arr=new byte[length_user+4];
					for(int index=0;index<user_arr.length;index++)
					{
						user_arr[index]=(byte) 0x00;
					}
					user_arr[0] = (byte) 0xCA;
					user_arr[1] =(byte) (length_user+2);
					user_arr[2]=0x03;
					user_arr[3]=0x11;
					sendSrcCmdByCharSet(user_arr,name,4,"UTF-16LE");
				} catch (UnsupportedEncodingException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}

	}

	@Override
	public boolean RadioInfo() {
		// TODO Auto-generated method stub
		byte[] radioArr=new byte[7];
		radioArr[0]=(byte) 0xC0;
		radioArr[1]=0x05;
		radioArr[2]=0x01;
		radioArr[3]=0x01;
		Log.i(TAG, "RadioInfoData.RadioInfo_Freq "+RadioInfoData.RadioInfo_Freq);

		if(RadioInfoData.RadioInfo_band<3) //fm
		{
			radioArr[4]=0x00;
			radioArr[6]=(byte) (RadioInfoData.RadioInfo_Freq>>8&0xff);
			radioArr[5]=(byte) ( RadioInfoData.RadioInfo_Freq&0xff);
		}else { //am
			radioArr[4]=0x10;
			radioArr[6]=(byte) (RadioInfoData.RadioInfo_Freq>>8&0xff);
			radioArr[5]=(byte) (RadioInfoData.RadioInfo_Freq&0xff);
		}

		sendCmdToCan(radioArr, radioArr.length);
		radioArr=null;
		return false;
	}

	private int mute_flag=2;
	@Override
	public void VolumeInfoChangCallBack(boolean isMute, int vol) {
		// TODO Auto-generated method stub
		if(isMute)
		{
			mute_flag=2;
		}else {
			mute_flag=1;
		}
	}

	@Override
	public void eqBalanceInfoChang() {
		// TODO Auto-generated method stub

	}
	//1:  紅2 黃3 。藍2。
	//2:  紅2 黃3 。藍1。
	//3  :紅2 黃3 。
	//4:  紅2 黃2 。
	//5:  紅2  黃1 。
	//6:  紅2
	//7:  紅1
	//8:  無
	private int getRadarLevel(int data){
		int radarData = 0;
		radarData=data&0xff;
		int level=0;
		if( radarData==1 ){
			level = 7;
		} else if(radarData==2 ){
			level = 6;
		}else if( radarData==3 ){
			level = 5;
		}else if( radarData==4){
			level = 4;
		} else if( radarData==5){
			level = 3;
		}else if( radarData==6){
			level = 2;
		}else if( radarData==7){
			level = 1;
		}else{
			level = 8;
		}
		return level;
	}
	private int dealWindMode(int data)
	{
		switch(data)
		{
			case 0x01:
				return MyContants.WM_PARALLEL;
			case 0x02:
				return MyContants.WM_PARALLEL_DOWN;
			case 0x3:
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

	@Override
	public ArrayList<ITpms> getTpms() {
		return tpmsList;
	}

	@Override
	public ArrayList<IMenuItem> getMenuItemList() {
		return allMenu;
	}

	@Override
	public String getStr(int str_id) {
		return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
	}

	public String dealTemp(byte temp)
	{

		float tempf=0.0f;
		if((temp&0xFF) == 0x00){
			return "LOW";
		}else if((temp&0xFF) == 0x7F){
			return "HI";
		}else if((temp&0xFF)>0 && (temp&0xFF)<=0x1E){
			tempf=(float) (17+(float)temp*0.5);
			return tempf+"℃";
		}else if ((temp&0xFF)>=0x20 && (temp&0xFF)<=0x22){
			tempf= (float) ((temp&0xFF)*0.5);
			return tempf+"℃";
		} else{
			return "_._";
		}
	}
	@Override
	public void AccOffOnStatus(int AccOn) {
		// TODO Auto-generated method stub
		super.AccOffOnStatus(AccOn);
		//acc 上电时，发送时间信息。
		if(AccOn==1)
		{
			sendTimeInfo();

		}
	}
	@Override
	public void TimeChangCallBack() {
		// TODO Auto-generated method stub
		super.TimeChangCallBack();
		if(time==null) {
			time = new Time();
		}
		time.setToNow();

		if (time.second%3==0x00) {
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_18GS_GL) {
				sendStringCmd("EE027000");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_16GS_GL) {
				sendStringCmd("EE027001");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_EC7) {
				sendStringCmd("EE027002");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_X3) {
				sendStringCmd("EE027003");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY && Util.isPort()) {
				sendStringCmd("EE027004");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_X6){
				sendStringCmd("EE027004");//横屏16款远景SUV(X6)
			}else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_18YG_SUV_HI){
				sendStringCmd("EE027005");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_17YG||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_15_16YG){
				sendStringCmd("EE027006");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_18YG){
				sendStringCmd("EE027007");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_18YG_S1){
				sendStringCmd("EE02700C");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_19GS_GL){
				sendStringCmd("EE02700D");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_21_X3PRO||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_21_X3PRO){
				sendStringCmd("EE02700E");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_20YS_X6){
				sendStringCmd("EE02700F");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_20GL
					|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_20Binrui){
				sendStringCmd("EE027010");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_20BoYue_Pro){
				sendStringCmd("EE027011");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_HI){
				sendStringCmd("EE03701201");
			}else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_MILLION ){
				sendStringCmd("EE03701801");
			} else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_LO){
				sendStringCmd("EE03701200");
			} else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_19BinYue
					|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_21Jiaji){
				sendStringCmd("EE027013");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_20GSe){
				sendStringCmd("EE027014");
			} else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_20Haoyue){
				sendStringCmd("EE027015");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_22EMGRAND){
				sendStringCmd("EE027016");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_22PREFACE){
				sendStringCmd("EE027017");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_PandaMini){
				sendStringCmd("EE03701900");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_22_EMGRAND_M){
				sendStringCmd("EE03702000");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_22_EMGRAND_H){
				sendStringCmd("EE03702001");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_2023_EMGRAND_SS11){
				sendStringCmd("EE03702100");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_2024_SX11){
				sendStringCmd("EE03702200");
			}else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_2022_LIVAN_X3_PRO){
				sendStringCmd("EE03702300");
			}else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_24_EMGRAND){
				sendStringCmd("EE03702400");
			}else if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_24Radar){
				sendStringCmd("EE03702500");
			}else  if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_19EMGRAND) {
				sendStringCmd("EE027008");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_19EMGRAND_ELECTRIC) {
				sendStringCmd("EE027009");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_19EMGRAND_GL_MIX){
				sendStringCmd("EE02700A");
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_18EMGRAND) {
				sendStringCmd("EE02700B");
			}
		}

		sendTimeInfo();
	}

	Time time = null;
	int old_minute=-1;
	GregorianCalendar ca = null;
	Calendar calendar;
	private void sendTimeInfo()
	{
		if(time==null) {
			time = new Time();
			ca = new GregorianCalendar();
		}
		calendar = Calendar.getInstance();
		time.setToNow();
		byte []srcCmd=new byte[8];

		srcCmd[0] = (byte) 0xA6;
		srcCmd[1] = (byte) 0x06;
		srcCmd[2] = (byte) (calendar.get(Calendar.YEAR)-2000);
		srcCmd[3]=(byte) ( calendar.get(Calendar.MONTH)+1);
		srcCmd[4]=(byte)calendar.get(Calendar.DATE);
		srcCmd[5]=(byte) time.hour;
		srcCmd[6]=(byte) time.minute;
		srcCmd[7]=(byte) time.second;
		if(time.minute!=old_minute) {
			sendCmdToCan(srcCmd, srcCmd.length);
			old_minute=time.minute;
		}
		srcCmd=null;
		time=null;
	}


	private  ImageButton imgv=null;
	private LinearLayout layout_360_ctrl=null;
	private boolean m3DSurround=false;
	private boolean mlowSpeed=false;
	private boolean mhighSpeed=false;
	class ChangAnRadarOnClick implements RadarOnClick{

		@Override
		public void OnClick(View v, int value, boolean fromUser) {
			// TODO Auto-generated method stub
			switch (v.getId()) {
				case R.id.camera_change:
					break;
				case R.id.kia_po8:
					sendStringCmd("820104");
					m3DMode = false;
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_po9:
					sendStringCmd("820105");
					m3DMode = false;
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_poA:
					sendStringCmd("820102");
					m3DMode = false;
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_poB:
					sendStringCmd("820103");
					m3DMode = false;
					mHandler.sendEmptyMessage(CHANG);
					break;
				//
				case R.id.kia_poC:
					if(m3DSurround){
						m3DSurround = false;
						sendStringCmd("82011D");
					}else{
						m3DSurround = true;
						sendStringCmd("82011C");
					}
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_poD:
					if(mlowSpeed){
						mlowSpeed = false;
						sendStringCmd("82011F");
					}else{
						mlowSpeed = true;
						sendStringCmd("82011E");
					}
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_poE:
					if(mhighSpeed){
						mhighSpeed = false;
						sendStringCmd("820121");
					}else{
						mhighSpeed = true;
						sendStringCmd("820120");
					}
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_poF:
					sendStringCmd("820122");
					m3DMode = false;
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_p10:
					sendStringCmd("820123");
					m3DMode = false;
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_p80:
					sendStringCmd("820124");
					m3DMode = false;
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_set1:
					sendStringCmd("820125");
					m3DMode = false;
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_set2:
					sendStringCmd("820126");
					m3DMode = false;
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_set3:
					sendStringCmd("820127");
					m3DMode = false;
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_po1://3dMode
					if(m3DMode){
						m3DMode = false;
						sendStringCmd("820109");
					}else{
						m3DMode = true;
						sendStringCmd("820108");
					}
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_po2: //trail
					if(mTrail){
						mTrail = false;
						sendStringCmd("820107");
					}else{
						mTrail = true;
						sendStringCmd("820106");
					}
					mHandler.sendEmptyMessage(CHANG);
					break;
				case R.id.kia_po3://steer
					if(mSteer){
						mSteer = false;
						sendStringCmd("82010B");
					}else{
						mSteer = true;
						sendStringCmd("82010A");
					}
					mHandler.sendEmptyMessage(CHANG);
					break;
				//
				case R.id.btn_hide_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.btn_show_right_radar:
					mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
					break;
				case R.id.camera_close:
					sendStringCmd("820100");
					handle360Video(false);
					break;
				case R.id.mute_switch:
					break;
				case R.id.kia_po4:
					//前视放大
					sendStringCmd("820118");
					break;
				case R.id.kia_po5:
					//后视放大
					sendStringCmd("820119");
					break;
				case R.id.kia_po6:
					//两侧前方放大
					sendStringCmd("82011A");
					break;
				case R.id.kia_po7:
					//两侧后方放大
					sendStringCmd("82011B");
					break;
				default:
					break;
			}
			mHandler.removeMessages(DISMISS_ICON);
			mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
		}
	}

	private static final int DISMISS_ICON=2;
	private static final int CHANG=3;
	@Override
	public void HandleCanbusMessage(Message msg) {
		// TODO Auto-generated method stub
		switch(msg.what)
		{
			case DISMISS_ICON:
				Log.i(TAG, "dismiss ctrl icon");
				layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_kia_360);
				layout_360_ctrl.setVisibility(View.GONE);
				layout_360_ctrl=null;

				imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
				imgv.setVisibility(View.GONE);
				ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
				camera_close.setVisibility(View.GONE);
				camera_close=null;
				break;
			case CHANG:
				update360Button();
				break;
		}
	}
	private void update360Button(){
		if(m3DMode){
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po1))
					.setText(getStr(R.string.geely_3d_mode)+":"+getStr(R.string.ON));
		}else{
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po1))
					.setText(getStr(R.string.geely_3d_mode)+":"+getStr(R.string.OFF));
		}
		if(mTrail){
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po2))
					.setText(getStr(R.string.geely_trail)+":"+getStr(R.string.ON));
		}else{
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po2))
					.setText(getStr(R.string.geely_trail)+":"+getStr(R.string.OFF));
		}
		if(mSteer){
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po3))
					.setText(getStr(R.string.geely_steering_wheel)+":"+getStr(R.string.ON));
		}else{
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po3))
					.setText(getStr(R.string.geely_steering_wheel)+":"+getStr(R.string.OFF));
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_20YS_X6||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GEELY_19BinYue){
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po4))
					.setText(getStr(R.string.front_video_zoom_out));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po5))
					.setText(getStr(R.string.rear_video_zoom_out));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po6))
					.setText(getStr(R.string.front_2sides_zoom_out));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po7))
					.setText(getStr(R.string.rear_2sides_zoom_out));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po8))
					.setText(getStr(R.string.raz_chAn_cam_front));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_po9))
					.setText(getStr(R.string.raz_chAn_cam_rear));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poA))
					.setText(getStr(R.string.raz_chAn_cam_left));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poB))
					.setText(getStr(R.string.raz_chAn_cam_right));
			if (m3DSurround){
				((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poC))
						.setText(getStr(R.string.landwind_3d)+getStr(R.string.Surround)+getStr(R.string.ON));
			}else {
				((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poC))
						.setText(getStr(R.string.landwind_3d)+getStr(R.string.Surround)+getStr(R.string.OFF));
			}
			if (mlowSpeed){
				((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poD))
						.setText(getStr(R.string.str_low_speed_steer_linkage)+getStr(R.string.ON));
			}else {
				((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poD))
						.setText(getStr(R.string.str_low_speed_steer_linkage)+getStr(R.string.OFF));
			}
			if (mhighSpeed){
				((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poE))
						.setText(getStr(R.string.str_high_speed_steer_linkage)+getStr(R.string.ON));
			}else {
				((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poE))
						.setText(getStr(R.string.str_high_speed_steer_linkage)+getStr(R.string.OFF));
			}
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_poF))
					.setText(getStr(R.string.landwind_3d)+getStr(R.string.raz_chAn_cam_front));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_p10))
					.setText(getStr(R.string.landwind_3d)+getStr(R.string.str_baic_front_left));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_p80))
					.setText(getStr(R.string.landwind_3d)+getStr(R.string.str_baic_front_right));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set1))
					.setText(getStr(R.string.landwind_3d)+getStr(R.string.raz_chAn_cam_rear));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set2))
					.setText(getStr(R.string.landwind_3d)+getStr(R.string.str_baic_rear_left));
			((Button)mRadarVedioView.getLayout().findViewById(R.id.kia_set3))
					.setText(getStr(R.string.landwind_3d)+getStr(R.string.str_baic_rear_right));
		}
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		byte[] cmdByte = new byte[8];
		cmdByte[0]=(byte) 0x8A;
		cmdByte[1]=(byte) 0x06;
		cmdByte[2]=0x00;
		cmdByte[4]=0x00;
		cmdByte[5]=0x00;
		cmdByte[6]=0x00;
		cmdByte[7]=0x00;
		switch(v.getId())
		{
			case R.id.air_set_air_off_on:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=(byte) (0x01<<7);
				}

				break;
			case  R.id.air_set_right_heat:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[7]=(byte) (0x01<<1);
				}
				break;
			case R.id.air_set_left_heat:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[7]=(byte) (0x01);
				}
				break;

			case R.id.air_set_ac:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=(byte) (0x01<<1);
				}
				break;
			case R.id.air_set_auto:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=(byte) (0x01<<5);
				}
				break;
			case R.id.air_set_dual:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=(byte) (0x01<<3);
				}
				break;
			case R.id.air_set_g_clean:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[7]=(byte) (0x01<<2);
				}
				break;
			case R.id.air_set_fornt_heat_sp:

				break;
			case R.id.air_set_fornt_heat:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=(byte) (0x01<<4);
				}
				break;
			case R.id.air_set_back_heat:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=(byte) (0x01<<2);
				}
				break;
			case R.id.air_set_cycle_btn:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[4]=(byte) (0x01 );
				}
				break;
			case R.id.air_set_wind_down:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
				}
				break;
			case R.id.air_set_wind_palle:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
				}
				break;

			case R.id.air_set_fan_add:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					if(air_obj.getWind_level()<8) {
						cmdByte[3]=(byte) ((air_obj.getWind_level()+1)<<4) ;
					}else {
						cmdByte[3]=(byte)(0x01<<7);
					}
				}
				break;
			case R.id.air_set_fan_dec:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					Log.d("LWL", "air_obj.getWind_level()=="+air_obj.getWind_level());
					if(air_obj.getWind_level()>0) {
						cmdByte[3]=(byte) ((air_obj.getWind_level()-1)<<4) ;
					}else {
//					   cmdByte[3]=(byte) (((air_obj.getDual()<<3)|(air_obj.getRearDisFog()<<2)) & 0x0F);
					}

				}
				break;
			case R.id.air_set_left_t_add:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[5]=(byte) (0x01<<1);
				}
				break;
			case R.id.air_set_left_t_dec:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[5]=(byte) (0x01);
				}
				break;
			case R.id.air_set_right_t_add:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[6]=(byte) (0x01<<1);
				}
				break;
			case R.id.air_set_right_t_dec:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[6]=(byte) (0x01);
				}
				break;
			case R.id.air_set_wind_pall_down:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
				}
				break;
			case R.id.air_set_ac_max:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=(byte) (0x01);
				}
				break;
			case R.id.air_set_wind_up_down:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
				}
				break;
			case R.id.air_set_left_chair_wind:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
				}
				break;
			case R.id.air_set_right_chair_wind:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
				}
				break;
			case R.id.air_set_steer:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{

				}
				break;
			case R.id.air_set_ion:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[7]=(byte) (0x01<<5);
				}
				break;
			case R.id.air_set_eco:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[7]=(byte) (0x01<<6);
				}
				break;
			case R.id.air_aqs:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[7]=(byte) (0x01<<7);
				}
				break;
			case R.id.air_set_wind_mode:
				if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[2]=(byte) (0x01<<6);
				}
				break;

		}
		if(event.getAction()==MotionEvent.ACTION_UP) {
			cmdByte[2]=0x00;
			cmdByte[4]=0x00;
			cmdByte[5]=0x00;
			cmdByte[6]=0x00;
			cmdByte[7]=0x00;
			sendCmdToCan(cmdByte,cmdByte.length);
			cmdByte=null;
		}
		if(event.getAction()==MotionEvent.ACTION_DOWN)
		{
			sendCmdToCan(cmdByte,cmdByte.length);
			cmdByte=null;
		}

		return super.callBackOnTouch(v, event);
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
	public void dealAirSet() {
		if(isAppTopRunning("com.hcn.autocan")&&getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		}else {
			Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
		}
	}

	//保养信息
	ArrayList<ICarInfoItem> myCarInfoList =null;
	@Override
	public ArrayList<ICarInfoItem> getCarInfoList() {
		return myCarInfoList;
	}
	ICarInfoItem itemMaintenmance = new CarInfoItem();
	private void readMaintenmance(byte[] pData){
		if(myCarInfoList==null) {
			myCarInfoList=new ArrayList<ICarInfoItem>();
		}
		itemMaintenmance.setTitle(getStr(R.string.golf_Maintenance_info));
		itemMaintenmance.setValue(Util.get2byteToInt(pData[2],pData[3])+getStr(R.string.km_later_need_maintenmance));
		if(!myCarInfoList.contains(itemMaintenmance)){
			myCarInfoList.add(itemMaintenmance);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);
	}

	//设置信息2
	private void read0x4eSetting(byte[] pData){
		if(pData[2] == 0x00) {
			item0x00.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x01) {
			item0x01.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x02) {
			item0x02.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x03) {
			item0x03.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x04) {
			item0x04.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x05) {
			item0x05.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x06) {
			item0x06.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x07) {
			item0x07.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x08) {
			item0x08.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x09) {
			item0x09.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x0A) {
			item0x0A.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x11) {
			item0x11.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x12) {
			item0x12.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x13) {
			item0x13.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x14) {
			item0x14.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x15) {
			item0x15.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x16) {
			item0x16.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x17) {
			item0x17.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x18) {
			item0x18.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x19) {
			item0x19.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x1B) {
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_PandaMini){
				if(Util.getData(pData[3],7) == 0){
					item0x1B.setItemIndex(0);
				}else {
					int value = Util.getData(pData[3],0,1);
					item0x1B.setItemIndex(value + 1);
				}
			}else {
				item0x1B.setItemIndex(pData[3]);
			}
		}
		if(pData[2] == 0x1C) {
			item0x1C.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x1D) {
			item0x1D.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x1E) {
			item0x1E.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x1F) {
			item0x1F.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x20) {
			item0x20.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x21) {
			item0x21.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x22) {
			item0x22.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x23) {
			item0x23.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x24) {
			item0x24.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x26) {
			item0x26.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x27) {
			item0x27.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x28) {
			item0x28.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x29) {
			item0x29.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x2A) {
			item0x2A.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x2B) {
			item0x2B.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x2D) {
			item0x2D.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x2E) {
			item0x2E.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x2F) {
			item0x2F.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x30) {
			item0x30.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x31) {
			item0x31.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x32) {
			item0x32.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x33) {
			item0x33.setItemIndex(pData[3]);
		}
		/*if(pData[2] == 0x34) {
			item0x34.setItemIndex(pData[3]);
		}*/
		if(pData[2] == 0x35) {
			item0x35.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x36) {
			item0x36.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x37) {
			item0x37.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x38) {
			item0x38.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x39) {
			item0x39.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x3A) {
			item0x3B.setItemIndex(pData[3]);
		}
//		if(pData[2] == 0x3B) {
//			item0x3B.setItemIndex(pData[3]);
//		}
		if(pData[2] == 0x3C) {
			item0x3C.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x3D) {
			item0x3D.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x3E) {
			item0x3E.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x3F) {
			item0x3F.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x41) {
			item0x41.setItemIndex( (pData[3] & 0xff) - 1);
		}
		if(pData[2] == 0x40) {
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GEELY_PandaMini ){
				if( (pData[3] & 0xff) == 0x04 ) {
					item0x40.setItemIndex(0);
				}else {
					item0x40.setItemIndex(1);
				}
			}else {
				item0x40.setItemIndex((pData[3] & 0xff) - 1);
			}
		}
		if(pData[2] == 0x42) {
			item0x42.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x43){
			item0x43.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x44){
			item0x44.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x45){
			item0x45.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x46){
			item0x46.setItemIndex((pData[3] & 0xff) - 1);
		}
		if(pData[2] == 0x47){
			item0x47.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x48){
			item0x48.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x49){
			item0x49.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x4A){
			item0x4A.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x55){
			item0x55.setItemIndex(pData[3]);
		}
		if(pData[2] == 0x56){
			item0x56.setItemIndex(pData[3]);
		}
		if(pData[2] == (byte)0x80) {
			item0x80.setItemIndex(pData[3]);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	//
	private void readAirInfo2(byte[] pData){
		air_obj.setEcon(Util.getData(pData[2],7));
		air_obj.setGCleanStatus(Util.getData(pData[2],6));
		if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
			mAirView.Refresh();
		}else {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
		}
		mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
		NotifyUI(mCanbusData, pData[1]);
	}

	//
	private void readDrivingMode(byte[] pData){
//		AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
		AlertDialog.Builder builder = new AlertDialog.Builder(mServiceContext);
		builder.setNegativeButton("OK", new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.dismiss();
			}
		});
		builder.setTitle(getStr(R.string.yocto_snow_type));
		String msg = "";
		if(pData[3] == 0x01){
			msg = "COMFORT";
			item0x2C.setItemIndex(0);
		}else if(pData[3] == 0x02){
			msg = "ECO";
			item0x2C.setItemIndex(1);
		}else if(pData[3] == 0x03){
			msg = "SPORT";
			item0x2C.setItemIndex(2);
		}
		builder.setMessage(msg);
		AlertDialog alert = builder.create();
		//使用系统弹窗，不依附原车信息Activity
		alert.getWindow().setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
		if(pData[3] != 0) {
			alert.show();
			//顺带对应刷新设置项
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData,0);
		}
	}

	/**
	 * 导航信息
	 * 道路名称暂不添加
	 * @param intent 高德地图广播
	 */
	@Override
	public void NaviInfoChange(Intent intent) {
		if(CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_GEELY_18YG_SUV_HI
				&& CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_GEELY_20YS_X6
				&& CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_GEELY_20BoYue_Pro
				&& CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_GEELY_19BinYue
				&& CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_GEELY_21Jiaji
				&& CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_GEELY_20Binrui
				&& CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_GEELY_20Haoyue){
			//仅这些车型支持导航信息
			return;
		}
		if(intent.getIntExtra("KEY_TYPE",0) != 10001){
			return;
		}
		byte[] data = new byte[12];
		data[0] = (byte) 0xB0;
		data[1] = 0x0A;
		data[2] = (byte) 0xE0;
		// X = (Data1+Data2*256)/10;X单位m，转换为km
		int totalDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_ALL_DIS, 0)/100;
//		Log.i("XYG", "totalDistance"+totalDistance);
		data[3] = (byte) (totalDistance & 0xFF);
		data[4] = (byte) (totalDistance >> 8);
		int remainDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0)/100;
//		Log.i("XYG", "remainDistance"+remainDistance);
		data[5] = (byte) (remainDistance&0xFF);
		data[6] = (byte) (remainDistance>>8);
		int second = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_TIME, 0);
		int minute = (second/60)%60;
		int hour = second/3600;
		data[7] = (byte) (hour&0xFF);
		data[8] = (byte) (hour>>8);
		data[9] = (byte) minute;
		int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
		data[10] = (byte) getNaviDirection(naviDirection);
		if (naviDirection == 11) {//进入环岛图标，右侧通行地区的逆时针环岛
			data[11] = 0x01;
		}
		else if (naviDirection == 17) {//+进入环岛图标，左侧通行地区的顺时针环岛
			data[11] = 0x01;
		}
		else if (naviDirection == 12) {//+驶出环岛图标，右侧通行地区的逆时针环岛
			data[11] = 0x01;
		}
		else if (naviDirection == 18) {//驶出环岛图标，左侧通行地区的顺时针环岛
			data[11] = 0x01;
		}
		else if (naviDirection == 15) {//到达目的地图标
			data[11] = 0x02;
		}else{
			data[11] = 0x00;
		}
		sendCmdToCan(data, data.length);
	}

	private int getNaviDirection(int direction){
		int ndirection = 0;
		if (direction == 9) {//直行图标
			ndirection = 0;
		}
		else if (direction == 5) {//右前方图标
			ndirection = 1;
		}
		else if (direction == 3) {//右转图标
			ndirection = 2;
		}
		else if (direction == 7) {//右后方图标
			ndirection = 3;
		}
		else if (direction == 8) {//左转掉头图标
			ndirection = 4;
		}
		else if (direction == 6) {//左后方图标
			ndirection = 5;
		}
		else if (direction == 2) {//左转图标
			ndirection = 6;
		}
		else if (direction == 7) {//左前方图标
			ndirection = 8;
		}
		return ndirection;
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		// TODO Auto-generated method stub
		super.callBackSetClick(iSettingItem, which);

		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_toyota_skylight))) {
			iSettingItem.setItemIndex(which);
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}

	@Override
	public void voiceCtrl(int voice_key) {
		super.voiceCtrl(voice_key);
		switch (voice_key){
			case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
				sendStringCmd("80020B01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
				sendStringCmd("80020B00");
				break;
			case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
				sendStringCmd("80021001");
				break;
			case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
				sendStringCmd("80021000");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
				sendStringCmd("80020D01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
				sendStringCmd("80020D00");
				break;
			case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
				sendStringCmd("80020C01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
				sendStringCmd("80020C00");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
				sendStringCmd("80020F01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
				sendStringCmd("80020F00");
				break;
			case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
				sendStringCmd("80020E01");
				break;
			case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
				sendStringCmd("80020E00");
				break;
		}
	}
	@Override
	public void callBackSetClickLeft(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickLeft(iSettingItem);
		byte[] cmdArr=new byte[4];
		cmdArr[0]= (byte) 0x83;
		cmdArr[1]=0x02;
		cmdArr[2]=0x04;
		cmdArr[3]=0x00;
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_discharge_target_power))){
			if (discharge_power>0){
				discharge_power--;
			}
			cmdArr[3]= (byte) discharge_power;
			iSettingItem.setShowValue(discharge_power+"%");
			sendCmdToCan(cmdArr,cmdArr.length);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData,0);
		}

	}

	@Override
	public void callBackSetClickRight(ISettingItem iSettingItem) {
		// TODO Auto-generated method stub
		super.callBackSetClickRight(iSettingItem);
		byte[] cmdArr=new byte[4];
		cmdArr[0]= (byte) 0x83;
		cmdArr[1]=0x02;
		cmdArr[2]=0x04;
		cmdArr[3]=0x00;
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_discharge_target_power))){
			if (discharge_power<100){
				discharge_power++;
			}
			cmdArr[3]= (byte) discharge_power;
			iSettingItem.setShowValue(discharge_power+"%");
			sendCmdToCan(cmdArr,cmdArr.length);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData,0);
		}

	}

	@Override
	public void deal360() {
		sendStringCmd("820101");
		handle360Video(true);
	}
}
