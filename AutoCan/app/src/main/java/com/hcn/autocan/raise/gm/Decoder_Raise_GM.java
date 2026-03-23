package com.hcn.autocan.raise.gm;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Map;

import static android.carsource.McuConstant.*;
import static android.content.Context.LAYOUT_INFLATER_SERVICE;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanOnstarWindow_Raise.IcloseOnStart;
import com.hcn.autocan.View.CanOnstarWindow_Raise;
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
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.HCNConstants;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.sourceservice.ExtAudioMuxer;
import android.text.format.Time;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * @author lhr
 * 2018-09-30
 *
 * 1、多媒体 AUX 通道信息【0x4C】 先不导入
 * GM 车型方向盘按键异常，可在中控设置中选择方向盘按键类型尝试
 */
public class Decoder_Raise_GM extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "rais Decoder_Raise_GM-->";
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    protected CanAirWindowDisp mAirView_rear = null;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;
    private int lastMode = 0;   //默认FM
    private Data_Raise_GM mCanbusData;

	private Button btnLeftWarn, btnRightWarn;

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
    };

	int [] VISIBLE_ID= {
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_mode_add,
			R.id.air_set_mode_sub,
			R.id.air_set_wind_mode,
			R.id.air_set_wind_up,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_front_glass,
			R.id.air_set_dual,
			R.id.air_set_ac_max,
	};

	int [] VISIBLE_ID_JY_P = {
			R.id.air_set_mode_add,
			R.id.air_set_mode_sub,
			R.id.air_set_wind_mode,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
	};

	int [] AIR_INVISIBLE_ID_JY_P = {
			R.id.air_set_ac_max,
			R.id.air_set_ion,
			R.id.air_set_wind_up,
			R.id.air_set_dual,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_wind_palle,
			R.id.air_set_wind_down,
	};
    int[] VISIBLE_ID_GL8 = {
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_rear,
			R.id.air_set_rear_switch,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
    };
	int[] VISIBLE_ID_MENLO = {
			R.id.air_set_wind_up,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_sync,
			R.id.air_set_auto_rear,
			R.id.air_set_air_lock_rear,
			R.id.air_set_sync_rear,
			//
			R.id.air_set_comfort,
			R.id.air_set_auto_swing,
			R.id.air_set_eco,
	};
    int[] INVISIBLE_ID_REAR = {
            R.id.air_set_air_off_on_rear,
            //R.id.air_set_front,
            R.id.air_set_back_heat_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_wind_up_down_rear,
            // R.id.air_set_wind_pall_down_rear,
            // R.id.air_set_wind_down_rear,
            R.id.air_set_wind_up_rear,
            // R.id.air_set_wind_palle_rear,
            R.id.air_set_cycle_btn_rear,
            R.id.air_set_left_heat_rear,
            R.id.air_set_right_heat_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_auto_rear,
            R.id.air_set_dual_rear
    };
///////////以下横屏专用///////////
	int[] AIR_INVISIBLE_ID_H = {
			R.id.air_set_ac_max,
			R.id.air_set_dual
	};
	int [] VISIBLE_ID_H= {
			R.id.air_set_wind_up,
			R.id.air_set_rear,
			R.id.air_set_rear_switch,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_sync,
			R.id.air_set_auto_rear,
			R.id.air_set_air_lock_rear,
			R.id.air_set_sync_rear,
	};
	int[] INVISIBLE_ID_REAR_H = {
			R.id.air_set_wind_up_rear,
			R.id.air_set_wind_up_down_rear,
			R.id.air_set_back_heat_rear,
			R.id.air_set_fornt_heat_rear,
			R.id.air_set_cycle_btn_rear,
			R.id.air_set_left_heat_rear,
			R.id.air_set_right_heat_rear,
			R.id.air_set_ac_rear,
			R.id.air_set_dual_rear
	};

	int [] VISIBLE_ID_H_FRONT= {
			R.id.air_set_wind_up,
			R.id.air_set_wind_pall_down,
			R.id.air_set_wind_up_down,
			R.id.air_set_left_chair_wind,
			R.id.air_set_right_chair_wind,
			R.id.air_set_sync,
			R.id.air_set_auto_rear,
			R.id.air_set_air_lock_rear,
			R.id.air_set_sync_rear,
	};

    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
		    { R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_eq, R.string.main_caneq },
    };

	int[][] Menu_Hummer = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air, R.string.main_carAir},
			{ R.drawable.can_eq, R.string.main_caneq },
			{R.drawable.can_info, R.string.main_carinfo},
	};

    int[][] OPEL_ANDRA_ASTRA_Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
			{R.drawable.can_cd, R.string.main_carcd },
		    { R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_eq, R.string.main_caneq },
    };

	int[][] Menu_TPMS = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_eq, R.string.main_caneq },
	};

    int[][] Menu_onStar = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_onstar, R.string.main_onstar},
			{ R.drawable.can_eq, R.string.main_caneq },
    };

	int[][] Menu360 = {
			{R.drawable.can_setting, R.string.main_canset},
			{R.drawable.can_air, R.string.main_carAir},
			{R.drawable.can_panorama, R.string.raz_chAn_cam},
			{ R.drawable.can_tpms, R.string.TPMS },
			{ R.drawable.can_eq, R.string.main_caneq },
	};

    int [][] MenuOpelSet = {
		{R.drawable.can_setting, R.string.main_canset},
			{ R.drawable.can_eq, R.string.main_caneq },
	};
	int [][] MenuOpelCarPC = {
		{R.drawable.can_car_pc, R.string.hw_bk_carpc},
			{R.drawable.can_info, R.string.main_carinfo},
			{ R.drawable.can_eq, R.string.main_caneq },
	};

	@Override
    public int[][] getMainMenuItemData() {
    	if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_AstraJ
			    || CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_Insignia
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_AstraK
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_13_16_MOKKA){
    		return MenuOpelSet;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_AstraH_CorsaD_Combo){
			return MenuOpelCarPC;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_CorsaE){
			return null;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_ENVISION||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20ENVISION){
			return Menu360;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_OPEL_ANDRA_ASTRA){
			return OPEL_ANDRA_ASTRA_Menu;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_LO
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_HI
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_GL8_Avera){
    		return Menu_TPMS;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_HUMMER_H2){
    		return Menu_Hummer;
		}
        return Menu;
    }
	SharedPreferencesUtil mSharedPreferencesUtil = null;
    public Decoder_Raise_GM(Context mContext) {
        super(mContext);

		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        air_obj = new AIR();
        air_obj_rear = new AIR();
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);

 	    if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_GL8
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_19WEILAN6_EV
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_LO
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_HI
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_GL8_Avera
 	    		||CanApp.getCanBusType()== AutoCanBusType.eCBT_RAISE_GM_ORLANDO_LO
 	   		    ||CanApp.getCanBusType()== AutoCanBusType.eCBT_RAISE_GM_ORLANDO_HI) {
            air_obj.setVisibleID(VISIBLE_ID_GL8);
            air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        }else{
            air_obj.setVisibleID(VISIBLE_ID);
        }

 	    if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_P23
			|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_P24) {
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_JY_P);
			air_obj.setVisibleID(VISIBLE_ID_JY_P);
		}

 	    if(!Util.isPort()) {	//横竖屏反控不同
			air_obj.setInvisibleID(AIR_INVISIBLE_ID_H);
			air_obj.setVisibleID(VISIBLE_ID_H);
			air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR_H);
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20MENLO
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_21MENLO_HI
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_21MENLO_LO){//20款畅巡
			air_obj.setVisibleID(VISIBLE_ID_MENLO);//原来基础上增加通风/经济/舒适,不带后座
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_Insignia){
			air_obj.setVisibleID(VISIBLE_ID_H_FRONT);//不带后座
		}

		//胎压变量初始化
		front_left_tpms = new TPMS(mContext);
		front_right_tpms = new TPMS(mContext);
		rear_left_tpms = new TPMS(mContext);
		rear_right_tpms = new TPMS(mContext);
		bk_tpms = new TPMS(mContext);

        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mOnstarWindow_R = new CanOnstarWindow_Raise(R.layout.gmonstar_layout_r, this);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new Data_Raise_GM();
        }
        initSetting();
		initCdData();
		initEQ();

		//初始化 倒车时后方车辆通行警告
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20Regal_21LaCROSSE){
			mHandler.sendEmptyMessage(INIT_BACKCAR_WARN);
		}else {
			mRadarOnClick = new ChangAnRadarOnClick();
			mRadarVedioView.setRadarOnClick(mRadarOnClick);
			mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
				@Override
				public void OnTouch(View v, MotionEvent event) {
					switch (event.getAction()) {
						case MotionEvent.ACTION_DOWN:
							sendXYtoCan(event.getX(), event.getY(), 1);
//                        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H)
							if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_ENVISION||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20ENVISION) {
								layout_360_ctrl =
										(LinearLayout) mRadarVedioView.getLayout().findViewById(
												R.id.layout_360_ctrl);
								layout_360_ctrl.setVisibility(View.VISIBLE);
								layout_360_ctrl = null;
								ImageButton camera_close =
										(ImageButton) mRadarVedioView.getLayout().findViewById(
												R.id.camera_close);
								camera_close.setVisibility(View.VISIBLE);
								imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
										R.id.camera_change);
								imgv.setVisibility(View.GONE);
								mRadarVedioView.getLayout().findViewById(
										R.id.crtl_360_front).setVisibility(View.GONE);
								mRadarVedioView.getLayout().findViewById(
										R.id.crtl_360_rear).setVisibility(View.GONE);
								mRadarVedioView.getLayout().findViewById(
										R.id.crtl_360_left).setVisibility(View.GONE);
								mRadarVedioView.getLayout().findViewById(
										R.id.crtl_360_right).setVisibility(View.GONE);
								mRadarVedioView.getLayout().findViewById(
										R.id.crtl_360_left_right).setVisibility(View.GONE);
								mRadarVedioView.getLayout().findViewById(
										R.id.crtl_360_vision_set).setVisibility(View.GONE);
								mHandler.removeMessages(DISMISS_ICON);
								mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
							}

							break;
						case MotionEvent.ACTION_MOVE:
							break;
						case MotionEvent.ACTION_UP://抬起也要屏蔽坐标发送
							sendXYtoCan(event.getX(), event.getY(), 0);
							if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_GM_ENVISION) {
								return;
							}
							break;
					}
				}
			});
		}
        //add by lhr  change mode when th onStar close
        mOnstarWindow_R.setCloseStartLis(new IcloseOnStart() {
            @Override
            public void closeOnStart() {
                // TODO Auto-generated method stub
                Log.i(TAG, "close on star");
                changeMode();
            }
        });
        //end
	//	radar_Handler.sendEmptyMessageDelayed(SHOW_RADAR,2000);
    }

    private void sendXYtoCan(float x, float y, int type){
    	int pX= (int) x;
		int pY = (int) (y*1000/600);
		byte[] data = new byte[8];
		data[0] = (byte) 0x98;
		data[1] = 0x06;
		data[2] = (byte) type;
		data[3] = (byte) (pX>>8);
		data[4] = (byte) pX;
		data[5] = (byte) (pY>>8);
		data[6] = (byte) pY;
		sendCmdToCan(data, data.length);
	}

    @Override
    public void RequestData() {
		if(Util.isPort()){
			if(AutoCanBusType.eCBT_RAISE_GM == CanApp.getCanBusType()){
				sendStringCmd("E20100");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P2 == CanApp.getCanBusType()){
				sendStringCmd("E20101");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P3 == CanApp.getCanBusType()){
				sendStringCmd("E20102");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P4 == CanApp.getCanBusType()){
				sendStringCmd("E20103");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P5 == CanApp.getCanBusType()){
				sendStringCmd("E20104");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P6 == CanApp.getCanBusType()){
				sendStringCmd("E20105");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P7 == CanApp.getCanBusType()){
				sendStringCmd("E20106");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P8 == CanApp.getCanBusType()){
				sendStringCmd("E20107");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P9 == CanApp.getCanBusType()){
				sendStringCmd("E20108");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P10 == CanApp.getCanBusType()){
				sendStringCmd("E20109");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P11 == CanApp.getCanBusType()){
				sendStringCmd("E2010A");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P12 == CanApp.getCanBusType()){
				sendStringCmd("E2010B");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P13 == CanApp.getCanBusType()){
				sendStringCmd("E2010C");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P14 == CanApp.getCanBusType()){
				sendStringCmd("E2010D");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P15 == CanApp.getCanBusType()){
				sendStringCmd("E2010E");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P16 == CanApp.getCanBusType()){
				sendStringCmd("E2010F");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P17 == CanApp.getCanBusType()){
				sendStringCmd("E20110");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P18 == CanApp.getCanBusType()){
				sendStringCmd("E20111");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P19 == CanApp.getCanBusType()){
				sendStringCmd("E20112");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P20 == CanApp.getCanBusType()){
				sendStringCmd("E20113");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P21 == CanApp.getCanBusType()){
				sendStringCmd("E20114");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P22 == CanApp.getCanBusType()){
				sendStringCmd("E20115");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P23 == CanApp.getCanBusType()){
				sendStringCmd("E20116");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P24 == CanApp.getCanBusType()){
				sendStringCmd("E20117");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P25 == CanApp.getCanBusType()){
				sendStringCmd("E20118");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P26 == CanApp.getCanBusType()){
				sendStringCmd("E20119");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P27 == CanApp.getCanBusType()){
				sendStringCmd("E20140");
			}else if(AutoCanBusType.eCBT_RAISE_GM_P28 == CanApp.getCanBusType()){
				sendStringCmd("E20141");
			}

		}else{
			//仅横屏
			if(AutoCanBusType.eCBT_RAISE_GM_ORLANDO_LO==CanApp.getCanBusType()){
				sendStringCmd("E20142");
			}else if(AutoCanBusType.eCBT_RAISE_GM_ORLANDO_HI==CanApp.getCanBusType()){
				sendStringCmd("E20143");
			}else if(AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_LO==CanApp.getCanBusType()){
				sendStringCmd("E20146");
			}else if(AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_HI==CanApp.getCanBusType()){
				sendStringCmd("E20147");
			}else if(AutoCanBusType.eCBT_RAISE_GM_21ExcelleGT_CD==CanApp.getCanBusType()){
				sendStringCmd("E20148");
			}else if(AutoCanBusType.eCBT_RAISE_GM_21ExcelleGT==CanApp.getCanBusType()){
				sendStringCmd("E20149");
			}else if(AutoCanBusType.eCBT_RAISE_GM_12_17CAPTIVR == CanApp.getCanBusType()){
				sendStringCmd("E20162");
			}else if(AutoCanBusType.eCBT_RAISE_GM_10ENVISION == CanApp.getCanBusType()){
				sendStringCmd("E20163");
			}else if(AutoCanBusType.eCBT_RAISE_GM_19_23TRAX == CanApp.getCanBusType()){
				sendStringCmd("E20164");
			}else if(AutoCanBusType.eCBT_RAISE_GM_20ENVISION == CanApp.getCanBusType()){
				sendStringCmd("E20165");
			}
		}

		// 横屏车型及竖屏车型
		if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_18_23_Suburban_low){
			sendStringCmd("E2011A");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_18_23_Suburban_high) {
			sendStringCmd("E2011B");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_18_Traverse_low) {
			sendStringCmd("E2011C");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_18_Traverse_high) {
			sendStringCmd("E2011D");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_15_17_Sierra_low) {
			sendStringCmd("E2011E");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_15_17_Sierra_high) {
			sendStringCmd("E2011F");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_12_19_Silverado_low) {
			sendStringCmd("E20120");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_12_19_Silverado_high) {
			sendStringCmd("E20121");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_18_23_Terrain_low) {
			sendStringCmd("E20122");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_18_23_Terrain_high) {
			sendStringCmd("E20123");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_17_Equinox_low) {
			sendStringCmd("E20124");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_17_Equinox_high) {
			sendStringCmd("E20125");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_22_Colorado_low) {
			sendStringCmd("E20126");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_22_Colorado_high) {
			sendStringCmd("E20127");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_15CAMARO) {
			sendStringCmd("E20128");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_2010_2023Tahoe_ML) {
			sendStringCmd("E20129");
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_23Tahoe_H) {
			sendStringCmd("E2012A");
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_23_24_Onix) {
			sendStringCmd("E2014D");
		} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_22_Verano_Lowest) {
			sendStringCmd("E2014C");
		} else if (AutoCanBusType.eCBT_RAISE_GM_22_23_Regal==CanApp.getCanBusType()){
			sendStringCmd("E2014F");
		} else if (AutoCanBusType.eCBT_RAISE_GM_22_23_BOIT==CanApp.getCanBusType()){
			sendStringCmd("E2014E");
		} else if (AutoCanBusType.eCBT_RAISE_GM_P27 == CanApp.getCanBusType()){
			sendStringCmd("E20140");
		} else if (AutoCanBusType.eCBT_RAISE_GM_P28 == CanApp.getCanBusType()){
			sendStringCmd("E20141");
		} else if (AutoCanBusType.eCBT_RAISE_GM_HUMMER_H2 == CanApp.getCanBusType()){
			sendStringCmd("E20161");
		} else if (AutoCanBusType.eCBT_RAISE_GM_2010_Lacrosse_noswc == CanApp.getCanBusType()){
			sendStringCmd("E20160");
		} else if (AutoCanBusType.eCBT_RAISE_GM_2010_Enclave == CanApp.getCanBusType()){
			sendStringCmd("E20163");
		}

		sendStringCmd("90024300");
		sendStringCmd("900143");
		sendStringCmd("900106");
		sendStringCmd("90010C");
		sendStringCmd("90010D");
		sendStringCmd("900124");
		sendStringCmd("900130"); //版本
		sendStringCmd("900147");
		sendStringCmd("900141");
		sendStringCmd("900142");
		sendStringCmd("900103"); //空调
		sendStringCmd("900143"); //设置
		sendStringCmd("900126"); //方向盘转角

		changeSWButton();
	}

	@Override
	public CanBaseData getCanbusData() {
		// TODO Auto-generated method stub
		if (mCanbusData == null) {
			mCanbusData = new Data_Raise_GM();
		}
		return mCanbusData;
	}

	 private byte [] carinfoArr=null;
	 private byte [] pannelArr=null;
	 private byte [] airArr=null;
	 private byte [] airArr0x45=null;
	@Override
	public boolean ParseData(byte[] pData, int size) {
		// TODO Auto-generated method stub
		switch(pData[0])
		{
		case 0x01:
			if(!Util.checkDiff(pData,carinfoArr,pData[1],2))
			{
				return false;
			}
			ReadCarInfo(pData,size);
			carinfoArr=pData;
			break;
		case 0x02:
			if(!Util.checkDiff(pData,pannelArr,pData[1],2))
			{
				return false;
			}
			if(pData[2]>=0x17&&pData[2]<=0x1A) {

				switch(pData[2]) {
				case 0x17:
					goToOffset(pData[3]&0xff,OpandoraKeyIndex.KEY_VOL_ADD);
					break;
				case 0x18:
					goToOffset(pData[3]&0xff,OpandoraKeyIndex.KEY_VOL_DEC);
					break;
				case 0x19:
					goToOffset( pData[3]&0xff,  OpandoraKeyIndex.KEY_SMART_CCW);
					break;
				case 0x1A:
					goToOffset( pData[3]&0xff,  OpandoraKeyIndex.KEY_SMART_CW);
					break;
				}

				return false;
			}
			pannelArr=pData;
			release_type=2;
			if((pData[3] & 0xff) == 1){
				 if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_GL8
						 ||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM
						 ||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_19WEILAN6_EV
						 //||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_LO  //YHF 客户测试不属于GL8面板
						 ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_HI
						 ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_GL8_Avera
						 ||AutoCanBusType.eCBT_RAISE_GM_15GL8_H==CanApp.getCanBusType()
						 ||AutoCanBusType.eCBT_RAISE_GM_ORLANDO_LO==CanApp.getCanBusType()
						 ||AutoCanBusType.eCBT_RAISE_GM_ORLANDO_HI==CanApp.getCanBusType()){
					 panelClick_gl8(pData[2] & 0xFF);
				 }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_ENCORE_L) {
					 panelClick_Encore(pData[2] & 0xFF);
				 }else {
					 panelClick(pData[2] & 0xFF);
				 }
				press_type=2;
				 //增加竖屏适配
//				 dealPortKey(mCurrentSWCKeyCode);

			}else if((pData[3] & 0xff) == 0){
				handleSWCRelease(mCurrentSWCKeyCode);
			}
			break;
		case 0x03:
		case 0x13:
			if(!Util.checkDiff(pData,airArr,pData[1],2)) {
				return false;
			}
			ReadAirInfo(pData, size);
			airArr=pData;
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x07:
			isRadarAvailable = Util.getData(pData[2],0)==1;
			itemRadarSwitch.setItemIndex(Util.getData(pData[2],0));
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
			break;
		case 0x22:
		case 0x23:
			if( itemRadarSwitch == null ){
				break;
			}
			if(itemRadarSwitch.getItemIndex() == 1) {
				ReadRadarInfo(pData, size);
			}
			break;
		case 0x24:
			ReadDoorInfo(pData, size);
			break;
		case 0x26:
			readAngleInfo(pData, size);
			break;
		case 0x28:
			readEQInfo(pData,size);
			break;
		case 0x45:
			if(!Util.checkDiff(pData,airArr0x45,pData[1],2)) {
				return false;
			}
			if(AutoCanBusType.eCBT_RAISE_GM_GL8==CanApp.getCanBusType()
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_19WEILAN6_EV
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_LO
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_HI
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_GL8_Avera
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_2010_2023Tahoe_ML
					||AutoCanBusType.eCBT_RAISE_GM_REDLINE==CanApp.getCanBusType()
					||AutoCanBusType.eCBT_RAISE_GM_ORLANDO_LO==CanApp.getCanBusType()
					||AutoCanBusType.eCBT_RAISE_GM_ORLANDO_HI==CanApp.getCanBusType()) {
				ReadAirInfo_Rear(pData, size);
				airArr0x45=pData;
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			  	NotifyUI(mCanbusData, pData[1]);
			}
			break;
		case 0x46:
			if(Util.getData(pData[2], 0, 7)==1
				&&(AutoCanBusType.eCBT_RAISE_GM_GL8==CanApp.getCanBusType()
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_19WEILAN6_EV
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_LO
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_HI
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_GL8_Avera
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_2010_2023Tahoe_ML
				||AutoCanBusType.eCBT_RAISE_GM_ORLANDO_LO==CanApp.getCanBusType()
				||AutoCanBusType.eCBT_RAISE_GM_ORLANDO_HI==CanApp.getCanBusType())) {
					Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
			}
			break;
		case 0x41:
		case 0x42:
		case 0x47:
		case 0x50:
			ReadCarMsg(pData, size);
			break;
		case 0x09:
			if (ExtAudioMuxer.ExtAudioAvailable) {
				//安吉星状态
				ReadOnstarStatusInfoRaise(pData, size);
			}
			break;
		case 0x08://安吉星呼入号码信息
			if (ExtAudioMuxer.ExtAudioAvailable) {
					ReadOnstarCallNumInfo(pData,size);
			}
			break;
		case (byte) 0x30:
			updateVersionInfo(mCanbusData,pData, size);
			break;
		case 0x06:
		case 0x0A:
		case 0x0C:
		case 0x43:
		case 0x44:
		case 0x0D:
		case 0x05:
			ReadSettingInfo(pData,size);
			break;
		case 0x49:
			//20250312 售后问题8257装360全景一体机 在360AVM下会拉起AUX界面 屏蔽
			read360state(pData);
			break;
		case 0x4A:
			readVehicleInfo(pData);
			break;
		case 0x4B:
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_OPEL_ANDRA_ASTRA) {
				readCdInfo(pData);
			}
			break;
	 	case 0x51:
			readChargeInfo(pData);
			break;
		}


		return false;

	}

	private void readChargeInfo(byte[] pData){
		if (pData[2]==0x01){//充电设置
			item_8A01.setItemIndex(Util.getData(pData[3],6,7));
			item_8A02.setItemIndex(Util.getData(pData[3],0,3)-4);
			item_8A03.setItemIndex(Util.getData(pData[4],7));
			item_8A06.setItemIndex(Util.getData(pData[4],6));
			start_hour=pData[7];
			start_min=pData[8];
			end_hour=pData[9];
			end_min=pData[10];
			item_8A04_hour.setShowValue(start_hour+"");
			item_8A04_min.setShowValue(start_min+"");
			item_8A05_hour.setShowValue(end_hour+"");
			item_8A05_min.setShowValue(end_min+"");
		}else if (pData[2]==0x02){
			item_8A11.setItemIndex(Util.getData(pData[3],7));
			item_8A12.setItemIndex(Util.getData(pData[3],5,6));


		}else if (pData[2]==0x03){//延时充电
			item_8A13.setItemIndex(Util.getData(pData[4],7));
			item_8A14.setItemIndex(Util.getData(pData[4],5,6));
			item_8A16.setItemIndex(Util.getData(pData[5],7));
			item_8A15.setItemIndex(pData[6]-1);
			item_8A17.setItemIndex(Util.getData(pData[5],4,5));
			item_8A18.setItemIndex(Util.getData(pData[5],2,3));
			item_8A19.setItemIndex(Util.getData(pData[5],0,1));
		}else if (pData[2]==0x04){//省钱充电
			item_8A1A.setItemIndex(Util.getData(pData[4],7));
			item_8A1B.setItemIndex(Util.getData(pData[4],5,6));
			item_8A1C.setItemIndex(pData[6]-1);
			item_8A1E.setItemIndex(Util.getData(pData[5],7));
			item_8A1F.setItemIndex(Util.getData(pData[5],4,5));
			item_8A20.setItemIndex(Util.getData(pData[5],2,3));
			item_8A21.setItemIndex(Util.getData(pData[5],0,1));

		}else if (pData[2]==0x05){
			item_8A22.setItemIndex(Util.getData(pData[4],6,7));
			item_8A23.setItemIndex(pData[6]-1);
		}

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData,0);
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

			mEqDataInfo.m_bMaxCurrVol = 48;
			mEqDataInfo.m_bMedCurrVol = 24;

			mEqDataInfo.m_bHaveMute = false;
			mEqDataInfo.m_bHaveOnOffTemp = false;
			mEqDataInfo.m_bHaveSurroundSound = false;
			mEqDataInfo.m_bHaveReset=false;
			mEqDataInfo.m_bHaveBoom=false;//是否有重低音
			mEqDataInfo.m_bHaveMid = true;//没有中音
			mEqDataInfo.m_bHaveSpeedOfLinkage = false;
			mEqDataInfo.m_bHaveALC = false;
			mEqDataInfo.setOnClickInterface(new EqPageOnClick());
		}
	}

	private void readEQInfo(byte[] pData,int size){
		mEqDataInfo.m_bCurrVol = pData[2];
		mEqDataInfo.m_bTre = (byte)(pData[3] - 9);
		mEqDataInfo.m_bMid = (byte)(pData[4] - 9);
		mEqDataInfo.m_bBass = (byte)(pData[5] - 9);
		mEqDataInfo.m_bBal = (byte)(pData[6] - 9);
		mEqDataInfo.m_bFad = (byte)(pData[7] - 9);

		item_eq.setItemIndex(pData[8] & 0xff);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);

		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, 0);
	}

	class EqPageOnClick implements UIEQDataInfo.OnClickInterface {

		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			byte[] data = new byte[0x04];
			data[0] = (byte) 0x8B;
			data[1] = (byte) 0x02;
			data[2] = 0x00;
			data[3] = 0x00;
			switch (v.getId()) {
				case R.id.btn_treb_add:
					data[2] = 0x02;
					if (mEqDataInfo.m_bTre < 0x17){
						int value = mEqDataInfo.m_bTre + 10;
						data[3] = (byte)value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_treb_sub:
					data[2] = 0x02;
					if (mEqDataInfo.m_bTre > 0) {
						int value = mEqDataInfo.m_bTre - 1 + 9;
						data[3] = (byte) value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_mid_add:
					data[2] = 0x03;
					if (mEqDataInfo.m_bMid < 0x17){
						int value = mEqDataInfo.m_bMid + 10;
						data[3] = (byte)value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_mid_sub:
					data[2] = 0x03;
					if (mEqDataInfo.m_bMid > 0){
						int value = mEqDataInfo.m_bMid - 1 + 9;
						data[3] = (byte)value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_bass_add:
					data[2] = 0x04;
					if (mEqDataInfo.m_bBass < 0x17) {
						int value = mEqDataInfo.m_bBass + 10;
						data[3] = (byte) value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_bass_sub:
					data[2] = 0x04;
					if (mEqDataInfo.m_bBass >0) {
						int value = mEqDataInfo.m_bBass - 1 + 9;
						data[3] = (byte) value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_balance_left:
					data[2] = 0x05;
					if (mEqDataInfo.m_bBal > 0) {
						int value = mEqDataInfo.m_bBal - 1 + 9;
						data[3] = (byte) value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_balance_up:
					data[2] = 0x06;
					if (mEqDataInfo.m_bFad > 0) {
						int value = mEqDataInfo.m_bFad - 1 + 9;
						data[3] = (byte) value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_balance_right:
					data[2] = 0x05;
					if (mEqDataInfo.m_bBal < 0x17) {
						int value = mEqDataInfo.m_bBal + 10;
						data[3] = (byte) value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_balance_down:
					data[2] = 0x06;
					if (mEqDataInfo.m_bFad < 0x17) {
						int value = mEqDataInfo.m_bFad + 10;
						data[3] = (byte) value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_vol_add:
					data[2] = 0x01;
					if (mEqDataInfo.m_bCurrVol < 48) {
						int value = mEqDataInfo.m_bCurrVol + 1;
						data[3] = (byte) value;
						sendCmdToCan(data, data.length);
					}
					break;
				case R.id.btn_vol_sub:
					data[2] = 0x01;
					if (mEqDataInfo.m_bCurrVol > 0) {
						int value = mEqDataInfo.m_bCurrVol - 1;
						data[3] = (byte)value;
						sendCmdToCan(data, data.length);
					}
					break;
				default:
					break;
			}
			//sendCmdToCan(data, data.length);
		}
	}

	private void ReadOnstarStatusInfoRaise(byte[] pData, int size){
		mCanbusData.m_bOnstarCallStatus = (byte)Util.getData(pData[2], 0, 7);
		mCanbusData.m_bIsOnstarFunc = 1 ;
		if(mCanbusData.m_bIsOnstarFunc==1) {
			Menu=Menu_onStar;
			mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
			NotifyUI(mCanbusData, pData[1]);
		}
		//mCanbusData.nIsOnstarFunction = 1;
		if (mCanbusData.m_bOnstarCallStatus!=0) {
		    mCanbusData.m_bAudioStatus=1;

		}else{
		    mCanbusData.m_bAudioStatus=0;
		}

		Log.d("gmajx", "---------------mCanbusData.m_bAudioStatus="+mCanbusData.m_bAudioStatus
			+"  mCanbusData.m_bOnstarCallStatus="+mCanbusData.m_bOnstarCallStatus
			);


		if( mCanbusData.m_bIsOnstarFunc == 1 ){
			//通过 音频通道判断 安吉星开启状态。bit7：1 开启。0关闭。
			//实车收到的开启命令：08 01 80 ** 。**校验码。   备注：0x80  (B)1000 0000
			//实车收到的关闭命令：08 01 00 ** 。**校验码。   备注：0x00  (B)0000 0000

            int Mode = mCurMode;
            if (mCanbusData.m_bAudioStatus == 1) {
                //Log.d("gmajx", "-------------------ReadOnstarStatusInfoRaise RefreshWithoutTimeout Raise on" );
                mOnstarWindow_R.RefreshWithoutTimeout();
                //add by lhr  set the last mode
                //只记录上一次源，但是不记录FRONT_AUX
                if (Mode != AppMode.FRONT_AUX) {
                    setLastMode(Mode);
                }
                SaveFrontAvinType();
                //}
            }
            if (mCanbusData.m_bAudioStatus == 0) {
                for (int i = 0; i < 20; i++) {
                    mCanbusData.m_strOnstarCallNum[i] = 0;
                }

                if (Mode == AppMode.FRONT_AUX) {
                    changeMode();
                }

                mOnstarWindow_R.HideMsg();
            }
        } else {
            if (mOnstarWindow_R.getShow()) {
                int Mode = mCurMode;
			for( int i = 0 ; i < 20 ; i++ ){
				mCanbusData.m_strOnstarCallNum[i] = 0;
			}

			// Log.d("gmajx", "-------------------ReadOnstarStatusInfoRaise RefreshWithoutTimeout Raise off 000" );
			mOnstarWindow_R.RefreshWithoutTimeout();

			if( Mode==AppMode.FRONT_AUX ){
				changeMode();
			}

			mOnstarWindow_R.HideMsg();
		    }
		}
	}

    //add by lhr
    public void changeMode() {
//			if (mICBMManager != null) { //LBW
//					Log.i(TAG, "request ----");
//					int modeNow=mCurMode;
//					Log.i(TAG, " 当前mode="+modeNow);
//					Log.i(TAG, "请求  last mode="+getLastMode());
//				  mICBMManager.request(getLastMode());
//			}
    }

    public int getLastMode() {
        return lastMode;
    }

    public void setLastMode(int lastMode) {
        this.lastMode = lastMode;
    }

    public void SaveFrontAvinType() {
        //当前模式 不为FRONT_AUX 的时候才请求。如果已经是FRONT_AUX 则不请求 FRONT_AUX。避免多次请求
        int modeNow = mCurMode;
//			if (mICBMManager != null&&modeNow!=AppMode.FRONT_AUX) { //LBW
//					mICBMManager.request(AppMode.FRONT_AUX);
//			}
    }

	private void ReadOnstarCallNumInfo(byte[] pData, int size){
		byte[] bCallNum = new byte[20];
		int nCount = 0;

		for( int i = 0; i < 10; i++){
			byte bDataL = (byte) ((byte) (pData[i+2] >> 4)&0x0F);
			byte bDataH = (byte) (pData[i+2]&0x0F);

			mCanbusData.m_strOnstarCallNum[2*i] = bDataL;
			mCanbusData.m_strOnstarCallNum[2*i+1] = bDataH;
		}

		if( mCanbusData.m_bIsOnstarFunc == 1 ){
			if( mCanbusData.m_bAudioStatus == 1 ){

					mOnstarWindow_R.RefreshWithoutTimeout();
				//}
			}
			if( mCanbusData.m_bAudioStatus == 0 ){
				mOnstarWindow_R.HideMsg();
				for( int i = 0 ; i < 20 ; i++ ){
					mCanbusData.m_strOnstarCallNum[i] = 0;
				}
			}
		}
	}
	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub
		if(pData[0]==(byte)0x44) {
			item_820A.setItemIndex(Util.getData(pData[3],4));
			item_820B.setItemIndex(Util.getData(pData[3],3));
			item_820C.setItemIndex(Util.getData(pData[3],2));
			item_8241.setItemIndex(Util.getData(pData[2],7));
			item_8242.setItemIndex(Util.getData(pData[2],6));
			item_8245.setItemIndex(Util.getData(pData[2],0,2));
			item_8246.setItemIndex(Util.getData(pData[3],5,7));
			item_remote_start_chair_wind.setItemIndex(Util.getData(pData[2], 6,6));
			item_remote_air_start.setItemIndex(Util.getData(pData[2], 5, 5));
			if(Util.getData(pData[2], 3, 4)>=0&&Util.getData(pData[2], 3, 4)<=2) {
			item_rear_air_start.setItemIndex(Util.getData(pData[2], 3, 4));
			}
		}
		if(pData[0]==(byte)0x05) {
			if(Util.getData(pData[2], 6, 7)>=0&&Util.getData(pData[2], 6, 7)<=2) {
				item_auto_wind_level.setItemIndex(Util.getData(pData[2], 6, 7));
			}
			if(Util.getData(pData[2], 4, 5)>=0&&Util.getData(pData[2], 4, 5)<=2) {
			item_air_sensor.setItemIndex(Util.getData(pData[2], 4, 5));
			}
			if(Util.getData(pData[2], 2, 3)>=0&&Util.getData(pData[2], 2, 3)<=2) {
			item_air_zone_ctrl.setItemIndex(Util.getData(pData[2], 2, 3));
			}
			item_tele_boot_chair.setItemIndex(Util.getData(pData[3], 3, 3));
			if(Util.getData(pData[3], 0, 1)>=0&&Util.getData(pData[3], 0, 1)<=2) {
			item_air_boot_mode.setItemIndex(Util.getData(pData[3], 0, 1));
			}
			item_8209.setItemIndex(Util.getData(pData[3],5));
			 item_rear_dis_fog.setItemIndex(Util.getData(pData[2], 1, 1));
			 item_front_dis_fog.setItemIndex(Util.getData(pData[2], 0, 0));
			 item_auto_seat_heat.setItemIndex(Util.getData(pData[3], 4));
		}
		 if(pData[0]==(byte)0x06) {
			 item_find_light.setItemIndex(Util.getData(pData[2], 7, 7));
			 item_lock_light_delay.setItemIndex(Util.getData(pData[2], 5, 6));
			 item_avoid_auto_lock.setItemIndex(Util.getData(pData[2], 4, 4));
			 item_start_auto_lock.setItemIndex(Util.getData(pData[2], 3, 3));
			 item_park_auto_unlock.setItemIndex(Util.getData(pData[2], 1, 2));
			 if(item_avoid_auto_lock.getItemIndex()==0x00) {
				settingList_one=addToSettingItem(settingList_one, item_delay_lock);
				item_delay_lock.setItemIndex(Util.getData(pData[2], 0, 0));
			 }else {
				 settingList_one.remove(item_delay_lock);
			 }

			 item_tele_unlock_fback.setItemIndex(Util.getData(pData[3], 7, 7));
			 item_tele_lock_fback.setItemIndex(Util.getData(pData[3], 5, 6));
			 item_tele_unlock.setItemIndex(Util.getData(pData[3], 4, 4));
			 item_bc_auto_wiper.setItemIndex(Util.getData(pData[3], 3, 3));
			 item_elec_relock_door.setItemIndex(Util.getData(pData[3], 2, 2));
			 item_elec_boot_car.setItemIndex(Util.getData(pData[3], 1, 1));
			 item_0x0601.setItemIndex(Util.getData(pData[3], 0, 0));
		 }
		  if(pData[0]==(byte)0x0A) {
		  	  item_8310.setItemIndex(Util.getData(pData[5],7));
			  item_8311.setItemIndex(Util.getData(pData[5],6));
			  item_elc_unlock.setItemIndex(Util.getData(pData[2], 7, 7));
			  item_warn_key.setItemIndex(Util.getData(pData[2], 6, 6));
			  item_driver_personal_set.setItemIndex(Util.getData(pData[2], 5, 5));
			  item_auto_unlock_door.setItemIndex(Util.getData(pData[2], 4, 4));
			  item_blind_warn_sys.setItemIndex(Util.getData(pData[2], 2, 2));
			  if(Util.getData(pData[2], 0, 1)>=0&&Util.getData(pData[2], 0, 1)<=2) {
			  item_elc_lev_lock.setItemIndex(Util.getData(pData[2], 0, 1));
			  }
			  if(Util.getData(pData[3], 6, 7)>=0&&Util.getData(pData[3], 6, 7)<=2) {
			  item_auto_avoid_crash.setItemIndex(Util.getData(pData[3], 6, 7));
			  }
			  item_car_status.setItemIndex(Util.getData(pData[3], 5, 5));
			  item_auto_wiper.setItemIndex(Util.getData(pData[3], 4, 4));
			  item_tele_win_ctrl.setItemIndex(Util.getData(pData[3], 3, 3));
			  item_rash_check_tips.setItemIndex(Util.getData(pData[3], 2, 2));
			  if(Util.getData(pData[3], 0, 1)>=1&&Util.getData(pData[3], 0, 1)<=2) {
			  item_front_person_check.setItemIndex(Util.getData(pData[3], 0, 1));
			  }
			  item_rear_car_pass_warn.setItemIndex(Util.getData(pData[4], 7, 7));
			  item_car_line_change.setItemIndex(Util.getData(pData[4], 6, 6));
			  item_common_rem_pos.setItemIndex(Util.getData(pData[4], 5, 5));
			  item_conv_off_car.setItemIndex(Util.getData(pData[4], 4, 4));
			  item_bk_mirror_auto_lean.setItemIndex(Util.getData(pData[4], 2, 3));
			  item_mirror_auto_fold.setItemIndex(Util.getData(pData[4], 1, 1));
			  item_car_auto_keep.setItemIndex(Util.getData(pData[4], 0, 0));

			  item_hw_bc_mirror_auto_assist.setItemIndex(Util.getData(pData[5], 5, 5));
			  item_drive_chiar_auto_bk.setItemIndex(Util.getData(pData[5], 4, 4));
			  item_driver_key_auto_check.setItemIndex(Util.getData(pData[5], 3, 3));
			  item_sport_turn.setItemIndex(Util.getData(pData[5], 2, 2));
			  if(Util.getData(pData[5], 0, 1)>=0&&Util.getData(pData[5], 0, 1)<=2) {
			  item_adapt_front_light.setItemIndex(Util.getData(pData[5], 0, 1));
			  }

			  itemChargingLimit.setItemIndex(Util.getData(pData[6],7));
			  itemPowerSystem.setItemIndex(Util.getData(pData[6],2));
			  itemFourTyreDrive.setItemIndex(Util.getData(pData[6],1));
			  itemSportBackLight.setItemIndex(Util.getData(pData[6],0));
			  item_remote_skylight_operation.setItemIndex(Util.getData(pData[6],3));
			  item_remote_leave_vehicle_warning.setItemIndex(Util.getData(pData[6],4));
		  }

		  if(pData[0]==(byte)0x0C) {
			  if(pData[2]>=0 && (pData[2] & 0xff) <= 0x1A){
			  	item_language.setItemIndex(pData[2]);
			  }
		  }
		  if(pData[0]==(byte)0x43) {
			  if( Util.getData(pData[4],6,7) > 0){
				  item_8328.setItemIndex(1);
			  }else {
				  item_8328.setItemIndex(0);
			  }


			  if( Util.getData(pData[4],4,5) > 0){
				  item_8329.setItemIndex(1);
			  }else {
				  item_8329.setItemIndex(0);
			  }

			  if( Util.getData(pData[5],7) > 0){
				  item_8330.setItemIndex(1);
			  }else {
				  item_8330.setItemIndex(0);
			  }

			  if( Util.getData(pData[5],6) > 0){
				  item_8331.setItemIndex(1);
			  }else {
				  item_8331.setItemIndex(0);
			  }

			  if( Util.getData(pData[5],5) > 0){
				  item_8332.setItemIndex(1);
			  }else {
				  item_8332.setItemIndex(0);
			  }

			  if( Util.getData(pData[5],4) > 0){
				  item_8333.setItemIndex(1);
			  }else {
				  item_8333.setItemIndex(0);
			  }

			  if( Util.getData(pData[5],3) > 0){
				  item_8334.setItemIndex(1);
			  }else {
				  item_8334.setItemIndex(0);
			  }

			  item_ramp_sys.setItemIndex(Util.getData(pData[2], 7, 7));
			  item_adapt_cru_boot.setItemIndex(Util.getData(pData[2], 6, 6));
			  item_rear_tips.setItemIndex(Util.getData(pData[2],5, 5));
			  if(pData[3]>=0 && pData[3]<=0x12) {
				  itemAtmosLamp.setItemIndex(pData[3]);
			  }
				switch(Util.getData(pData[2],0, 1)){
					case 0:
						mHandler.sendEmptyMessage(NO_WARN);
						break;
					case 1:
						mHandler.sendEmptyMessage(LEFT_WARN);
						break;
					case 2:
						mHandler.sendEmptyMessage(RIGHT_WARN);
						break;
					case 3:
						mHandler.sendEmptyMessage(BOTH_WARN);
						break;
				}

			  item_0x8335.setItemIndex(Util.getData(pData[6],7));
			  item_0x8336.setItemIndex(Util.getData(pData[6],6));
			  item_0x8337.setItemIndex(Util.getData(pData[6],5));
			  item_0x8338.setItemIndex(Util.getData(pData[6],4));

			  itemSWButtonsType.setItemIndex(Util.getData(pData[7],0,7));

		  }
		 if(pData[0]==(byte)0x0D) {
			 item_warn_sound.setShowValue(Util.get1byteToShort(pData[2])+"");
		 }
//			initSetting() ;接收协议初始化疑似导致崩溃 注释掉
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[1]);
	}



	int old_knob=0;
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
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
	            	 break;
	             case 0x06:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
	            	 break;
	             case 0x07:
					 mCurrentSWCKeyCode = K_BAND;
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
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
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
	            	 if(src_mode==AppMode.TUNER) {
	            	      mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
	            	 }else {
	            		 mCurrentSWCKeyCode=-1;
	            	 }
	            	 break;
	             case 0x16:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
	            	 break;
	             case 0x1B:
	             mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
	            	 break;
	             case 0x1C:
	            	  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
	                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x1D:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
	                 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
				 case 0x1E:
					 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
					 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
					 break;
				 case 0x1F:
					 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
					 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
					 break;
	             case 0x40:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
	            	 break;
				 case 0x41:
					 if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
					 || BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
						 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					 }else{
						 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					 }
					 break;
				 case 0x42:
				 	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
					break;
				 case 0x43:
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				 	break;
				 case 0x44:
				 case 0x63:
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
					break;
	             case 0x34:
                if (mCurMode == AppMode.TUNER) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
                }
                break;
            case 0x35:
                if (mCurMode == AppMode.TUNER) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
                }
	            	 break;
	             case 0x36:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
	            	 break;
	             case 0x50:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
	            	 break;
	             case 0x51:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
	            	 break;
	             case 0x53:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
	            	 break;
	             case 0x54:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
	            	 break;
				 case 0x55:
					 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
					 break;
				 case 0x56:
					 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
					 break;
				 case 0x60://安吉星
				 case 0x61://SOS -->蓝牙
					 if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
							 || BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
						 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
					 }else{
						 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
					 }
					 break;
				 case 0x62://行车电脑
					((CanActivity)CanApp.GetInstance().getActivity()).switchFragment(OpelCarPcFragment.class
							 .getName());
					 break;
	              default:
	              break;
	             }
	     }
	  private void panelClick_Encore(int keyCode ) {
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
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
	            	 break;
	             case 0x02:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
	            	 break;
	             case 0x03:
	                 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
	            	 break;
	             case 0x04:
                Util.startFileManager(mServiceContext);
                break;
            case 0x05:
                mCurrentSWCKeyCode = K_BAND;
	            	 break;
	             case 0x06:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
	                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x07:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
	                  mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x08:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
	            	 break;
	             case 0x09:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
	            	 break;
	             case 0x0A:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
	            	 break;
	             case 0x0B:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
	            	 break;
	             case 0x0C:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
	            	 break;
	             case 0x0D:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
	            	 break;
	             case 0x10:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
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
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
 	            	 break;
	             case 0x15:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
	            	 break;
	             case 0x16:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
	                 mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
	            	 break;
	             case 0x1B:
	             mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
	            	 break;
	             case 0x40:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
	            	 break;
	             case 0x36:
	            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
	            	 break;
	              default:
	              break;
	             }
	     }

	private void panelClick_gl8(int keyCode) {
		// TODO Auto-generated method stu
		if (mCurrentSWCKeyCode != 0
				|| mbSWCLongPress == true) {
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keyCode) {
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x07:
				Util.startFileManager(mServiceContext);
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
				break;
			case 0x0A:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
				mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x0B:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x0C:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x0D:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
				break;
			case 0x0E:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x11:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x12:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x13:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x14:
				mCurrentSWCKeyCode = K_BAND;
				break;
			case 0x15:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x16:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
				break;
			case 0x34:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
				break;
			case 0x35:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
				break;
			case 0x43:
			case 0x45:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x44:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x50:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x51:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x53:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x54:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x60:
			case 0x46:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
						BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			default:
				break;
		}
	}

	@Override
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
			// mDoorView.mFront=Util.getData(pData[2],2,2);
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
				if(old_door_data!=Util.getData(pData[2], 3, 7)) {
					mDoorView.RefreshWithoutTimeout();
				}
			}
			old_door_data=Util.getData(pData[2], 3, 7);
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

	private boolean isRadarAvailable = false;
	private void ReadRadarInfo(byte[] pData, int size) {
		// TODO Auto-generated method stub

		   if(pData[0]==0x22) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2],8);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],8);
			mRadarVedioView.mRearMidRight =getRadarLevel(pData[4],8);
			mRadarVedioView.mRearRight =getRadarLevel(pData[5],8);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2],8);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3],8);
			mFrontRadarView.mRearMidRight =getRadarLevel(pData[4],8);
			mFrontRadarView.mRearRight =getRadarLevel(pData[5],8);
		   }
		   if(pData[0]==0x23) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2],8);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],8);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4],8);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5],8);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[2],8);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3],8);
			mFrontRadarView.mFrontMidRight =getRadarLevel(pData[4],8);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[5],8);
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
				    	level_temp=7;
				    }else if(radarData==2)
				    {
				    	level_temp=5;
				    }else if(radarData==3)
				    {
				    	level_temp=3;
				    }else if(radarData==4)
				    {
				    	level_temp=1;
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
				case 8:
					Log.i(TAG, "new radar data"+radarData);
					if(radarData>0 && radarData<9)
					{
						if(radarData == 1) {
							level_temp = 7;
						} else {
							level_temp = 9 - radarData;
						}
					}
					Log.i(TAG, "new level temp "+level_temp);
					break;
				}
				return level_temp;
			}



	/**
	 * @param pData
	 * @param size
	 */
	int  old_outdoor_data=0;
	int temp_unit=1;
	float step =0.5f;
	int old_fog_flag;
	int old_auto_level;
	private void ReadAirInfo(byte[] pData, int size) {

		if(pData[0]==(byte)0x13) {
			air_obj.leftChairWind(Util.getData(pData[2], 4, 7));
			air_obj.rightChairWind(Util.getData(pData[2], 0, 3));
			mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			NotifyUI(mCanbusData, pData[1]);
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>0)
					&&CanApp.air_show) {
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
			return;
		}


		//0x03
		air_obj.airPower(Util.getData(pData[2],7,7));
		air_obj.BigAuto(Util.getData(pData[8], 0, 0));
		air_obj.autoMode(Util.getData(pData[8], 4, 4));
 //		air_obj.ACMax(Util.getData(pData[2],5,5));
		if(Util.getData(pData[8], 1, 1)==0) {
			air_obj.AC(Util.getData(pData[2],6,6));
		}else {
			air_obj.AC(3);
		}
		if(Util.getData(pData[2],5,5)==0){
			  air_obj.cycleMode(2);
		}else if(Util.getData(pData[2],5,5)==1){
			  air_obj.cycleMode(1);
		}
		if(Util.getData(pData[2], 3, 3)==1) {
			  air_obj.cycleMode(3);
		}
//		air_obj.autoMode(Util.getData(pData[2], 3, 3));
//		air_obj.dual(Util.getData(pData[2], 2, 2));
		air_obj.rearDisFog(Util.getData(pData[2],4,4));
		if(Util.getData(pData[3],0,3)==2) {
			air_obj.frontDisFog(1);
		}else {
			air_obj.frontDisFog(0);
		}

		air_obj.windMode(dealWindMode(Util.getData(pData[3], 0,3) ));
		air_obj.Sync(Util.getData(pData[3], 5, 5));
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_15CAMARO
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_17_Equinox_low
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_17_Equinox_high){
			air_obj.windLevelMax(12);
			if( (pData[1] & 0xff) >= 8) {
				if (Util.getData(pData[9], 0, 3) == 0) {
					air_obj.windLevel(Util.getData(pData[2], 0, 2));
				} else if (Util.getData(pData[9], 0, 3) == 1) {
					air_obj.windLevel(Util.getData(pData[2], 0, 2) + 9);
				} else if (Util.getData(pData[9], 0, 3) == 2) {
					air_obj.windLevel(Util.getData(pData[2], 0, 2) + 10);
				} else if (Util.getData(pData[9], 0, 3) == 3) {
					air_obj.windLevel(Util.getData(pData[2], 0, 2) + 11);
				} else if (Util.getData(pData[9], 0, 3) == 4) {
					air_obj.windLevel(Util.getData(pData[2], 0, 2) + 12);
				}
			}
		}else {
			air_obj.windLevelMax(8);
			if (Util.getData(pData[3],4) == 0){
				air_obj.windLevel( Util.getData(pData[2], 0, 2));
			}else {
				air_obj.windLevel( Util.getData(pData[2], 0, 2)+8);
			}

		}

		air_obj.leftChairHeat(Util.getData(pData[6], 4, 7));
		air_obj.rightChairHeat(Util.getData(pData[6], 0, 3));
		if(Util.getData(pData[8], 7, 7)==1) {
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_AstraJ
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_AstraH_CorsaD_Combo
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_Insignia
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_CorsaE){
				//在服务里弹Toast
				Handler handler = new Handler(Looper.getMainLooper());
				handler.post(new Runnable() {
					@Override
					public void run() {
						Toast.makeText(mServiceContext, getStr(R.string.air_conditioning_not_support), Toast.LENGTH_SHORT)
								.show();
					}
				});
			}else {
				Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
				CanApp.air_show = false;
			}
		}

		boolean isF = false;
		if( (pData[1] & 0xff) >= 8 ) {
			isF = Util.getData(pData[9], 4) == 1;
		}

		if (!isF){
			if((pData[4]&0xFF) == 0x00){
				air_obj.setLeftTemp( "LOW");
			}else if((pData[4]&0xFF) == 0x1E){
				air_obj.setLeftTemp( "HI");
			}else if((pData[4]&0xFF)==0x1D) {
				air_obj.setLeftTemp( "16"+"℃");
			}else if((pData[4]&0xFF)==0x1F) {
				air_obj.setLeftTemp( "16.5"+"℃");
			}else if((pData[4]&0xFF)==0x20) {
				air_obj.setLeftTemp( "15"+"℃");
			}else if((pData[4]&0xFF)==0x21) {
				air_obj.setLeftTemp( "15.5"+"℃");
			}else if((pData[4]&0xFF)==0x22) {
				air_obj.setLeftTemp( "31"+"℃");
			}else if((pData[4]&0xFF)==0x23) {
				air_obj.setLeftTemp( "31.5"+"℃");
			}else if((pData[4]&0xFF)==0x24) {
				air_obj.setLeftTemp( "32.0"+"℃");
			}else if((pData[4]&0xFF)>=0x01&&(pData[4]&0xFF)<=0x1C){
				float temp=  ((float) (Util.get1byteToShort(pData[4]))*0.5f)+16.5f;
				air_obj.setLeftTemp( ""+temp+"℃");
			}

			if((pData[5]&0xFF) == 0x00) {
				air_obj.setRightTemp( "LOW");
			}else if((pData[5]&0xFF) == 0x1E){
				air_obj.setRightTemp( "HI");
			}else if((pData[5]&0xFF)==0x1D) {
				air_obj.setRightTemp( "16"+"℃");
			}else if((pData[5]&0xFF)==0x1F) {
				air_obj.setRightTemp( "16.5"+"℃");
			}else if((pData[5]&0xFF)==0x20) {
				air_obj.setRightTemp( "15"+"℃");
			}else if((pData[5]&0xFF)==0x21) {
				air_obj.setRightTemp( "15.5"+"℃");
			}else if((pData[5]&0xFF)==0x22) {
				air_obj.setRightTemp( "31"+"℃");
			}else if((pData[5]&0xFF)==0x23) {
				air_obj.setRightTemp( "31.5"+"℃");
			}else if((pData[5]&0xFF)==0x24) {
				air_obj.setRightTemp( "32.0"+"℃");
			}else if((pData[5]&0xFF)>=0x01&&(pData[5]&0xFF)<=0x1C){
				float   temp=   ((float) (Util.get1byteToShort(pData[5])*0.5f) )+16.5f;
				air_obj.setRightTemp( ""+temp+"℃");
			}
		}else  {
			if((pData[4]&0xFF)==0x1D) {
				air_obj.setLeftTemp( "60"+"℉");
			}else if((pData[4]&0xFF)==0x1F) {
				air_obj.setLeftTemp( "61"+"℉");
			}else if((pData[4]&0xFF)>=0x01&&(pData[4]&0xFF)<=0x1C){
				int temp = ((Util.get1byteToShort(pData[4])))+61;
				air_obj.setLeftTemp( ""+temp+"℉");
			}

			if((pData[5]&0xFF)==0x1D) {
				air_obj.setRightTemp( "60"+"℉");
			}else if((pData[5]&0xFF)==0x1F) {
				air_obj.setRightTemp( "61"+"℉");
			}else if((pData[5]&0xFF)>=0x01&&(pData[5]&0xFF)<=0x1C){
				int temp = ((Util.get1byteToShort(pData[5])))+61;
				air_obj.setRightTemp( ""+temp+"℉");
			}
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20MENLO
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_21MENLO_HI
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_21MENLO_LO){
			//仅畅巡 通风/经济/舒适
			switch(Util.getData(pData[8],2,3)){
				case 0x00:
					air_obj.setAutoSwing(1);
					air_obj.setEcon(0);
					air_obj.setComfort(0);
					break;
				case 0x01:
					air_obj.setAutoSwing(0);
					air_obj.setEcon(1);
					air_obj.setComfort(0);
					break;
				case 0x02:
					air_obj.setAutoSwing(0);
					air_obj.setEcon(0);
					air_obj.setComfort(1);
					break;
				default:
					air_obj.setAutoSwing(0);
					air_obj.setEcon(0);
					air_obj.setComfort(0);
					break;
			}
		}


		//售后问题 室外温度导致空调弹窗 return掉
		if (!isF){
			int outdoorTemp= pData[7] ;
			int outdoorData=Util.get1byteToShort(pData[7]);
			if(outdoorData!=old_outdoor_data) {
				mCanbusData.outdoortemp = String.format("%d", outdoorTemp) + mServiceContext.getString(R.string.Centigrade);
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				old_outdoor_data=outdoorData;
				return;
			}
		}else {
			int outdoorTemp= pData[7] ;
			int outdoorData=Util.get1byteToShort(pData[7]);
			if(outdoorData!=old_outdoor_data) {
				mCanbusData.outdoortemp = String.format("%.0f", 32+outdoorTemp*1.8f) + mServiceContext.getString(R.string.Fahrenheit);
				mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
				NotifyUI(mCanbusData, pData[1]);
				old_outdoor_data=outdoorData;
				return;
			}
		}

	    if(Util.isPort()){
	    	if (( air_obj.getPowerFlag()==1
					||air_obj.getWind_level()>=0)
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
	    }else{
	    	if (( air_obj.getPowerFlag()==1
					||air_obj.getWind_level()>0)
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
	}

    private void ReadAirInfo_Rear(byte[] pData, int size) {
        air_obj_rear.setEcon(0);
        air_obj_rear.dual(0);
        air_obj_rear.maxFront(0);
        air_obj_rear.frontDisFog(0);
        air_obj_rear.rearDisFog(0);

//		air_obj_rear.airPower(Util.getData(pData[2],7,7));
        //air_obj.AC(Util.getData(pData[2],6,6));
//		air_obj_rear.autoMode(Util.getData(pData[2], 3, 3));
        if (Util.getData(pData[3], 0, 3) == 1) {	//吹风模式-自动，反控
            air_obj_rear.autoMode(1);
        } else {
            air_obj_rear.autoMode(0);
        }
        air_obj_rear.windMode(dealWindMode_rear(Util.getData(pData[3], 0, 3)));
        air_obj_rear.windLevelMax(6);
		air_obj_rear.windLevel(Util.getData(pData[3], 4, 7));
		if((Util.getData(pData[3], 4, 7) <7)) {
			air_obj_rear.SmallAuto(0);
		}else {	//风速-自动
			air_obj_rear.SmallAuto(1);
		}

        air_obj_rear.setRearLock(Util.getData(pData[4], 7, 7));
        air_obj_rear.LockRear(Util.getData(pData[4], 7, 7));	//后空调锁定
        air_obj_rear.Sync(Util.getData(pData[4], 6, 6));	//前后空调同步
//		air_obj_rear.leftChairHeat(Util.getData(pData[4], 4, 6));
//		air_obj_rear.rightChairHeat(Util.getData(pData[4], 0, 2));

        if ((pData[2] & 0xFF) == 0x00) {
            air_obj_rear.setLeftTemp("LOW");
        } else if ((pData[2] & 0xFF) == 0x1F) {
            air_obj_rear.setLeftTemp("HI");
		} else if ((pData[2] & 0xFF) == 0xFF) {
			air_obj_rear.setLeftTemp("_._");
        } else {
            float temp = ((float) (Util.get1byteToShort(pData[2]) * 0.5f));
            air_obj_rear.setLeftTemp("" + temp + "℃");
        }

        air_obj_rear.setRightTemp("REAR");
        if (((air_obj_rear.getPowerFlag() == 1
                || air_obj_rear.getWind_level() > 0)
                && CanApp.air_show)) {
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
            	   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
            	   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x06:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
     	 		 	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                } else {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
		   	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
		   	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                }
                break;
            case 0x07:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
            	 		 	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                } else {
            	 		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
			case 0x0A:
				mCurrentSWCKeyCode = K_ENTER;
				break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

    }
    private static final int CARINFO =1973;
    Handler carInfoHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            // TODO Auto-generated method stub
            super.handleMessage(msg);
            switch (msg.what) {
                case CARINFO:
                    ((CanActivity) CanApp.GetInstance().getActivity()).switchFragment(CarInfoUIFragment.class
                            .getName());
                    break;
            }
        }
    };
    public static String getTopActivity(Context context){
        ActivityManager am = (ActivityManager) context.getSystemService(context.ACTIVITY_SERVICE);
        ComponentName cn = am.getRunningTasks(1).get(0).topActivity;
        Log.d("测试", "pkg:"+cn.getPackageName());//包名
        Log.d("测试", "cls:"+cn.getClassName());//包名加类名
        return cn.getClassName();
    }
    /**
     * 按下的方控和释放的方控类型 不一致 则return。
     * 1:为 方控。
     * 2:为 面板。
     */
    private int press_type = -1;
    private int release_type = -1;

    @Override
    public void handleSWCRelease(int keycode) {

        if (mCurrentSWCKeyCode == 0
                || this.press_type != release_type) {
            return;
        }

        if (!mbSWCLongPress) {
    	 if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER){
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

    private int dealWindMode_rear(int data) {

        switch (data) {
            case 0x00:
                return 0;
			case 0x01:
				return MyContants.WM_AUTO;
            case 0x02:
                return MyContants.WM_PARALLEL;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x04:
                return MyContants.WM_DOWN;

        }
        return 0;
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x00:
                return 0;
            case 0x01:
                return MyContants.WM_AUTO;
            case 0x02:
                return MyContants.WM_UP;
            case 0x03:
                return MyContants.WM_DOWN;
            case 0x04:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x05:
                return MyContants.WM_PARALLEL;
            case 0x06:
                return MyContants.WM_UP_PARALLEL;
            case 0x07:
                return MyContants.WM_UP;
            case 0x08:
                return MyContants.WM_UP_DOWN;
            case 0x09:
                return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return 0;
    }

	@Override
    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }

    /**
     * 0到54 范围
     * -1 右
     * 1 左
     * 右视不显示轨迹
     *
     * @param pData
     */

    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 1;
        short tmpdata = (short) ((pData[2] & 0xFF) + ((pData[3] & 0xFF) << 8));
        if (tmpdata > 0) {//左转
            direction = 1;
            eps = tmpdata / 144;
        } else {
            direction = -1;
            eps = -(tmpdata / 144);
        }
        if (eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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

	@Override
    public IAir getAirBean_rear() {
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

	@Override
    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        }
        return mAirView_rear;
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub

    }

    private int preFreq = -1;
    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
		//过滤，频点变化时才发送
		if(preFreq == RadioInfoData.RadioInfo_Freq){
			return false;
		}
		preFreq = RadioInfoData.RadioInfo_Freq;

		int fmAm = 1;
		String freq = "";
		if (RadioInfoData.RadioInfo_band < 3) {
			// FM
			freq = String.format("%.2f",(RadioInfoData.RadioInfo_Freq/100.0f))+"MHz";
		} else {
			//AM
			fmAm = 2;
			freq = ""+RadioInfoData.RadioInfo_Freq+"kHz";
		}
		try{
			byte[] content = freq.getBytes("ISO-8859-1");
			int length = content.length;
			byte[] data = new byte[length+3];
			data[0] = (byte) 0xC0;
			data[1] = (byte) (length+1);
			data[2] = (byte) fmAm;
			for(int i=0;i<length;i++){
				data[i+3] = content[i];
			}
			sendCmdToCan(data, data.length);
		}catch (Exception e){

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

	public boolean dealPortAir(View v, MotionEvent event) {

		 byte[] cmdByte = new byte[4];
		 cmdByte[0]=(byte) 0xE0;
		 cmdByte[1]=(byte) 0x02;
		switch(v.getId()) {
			case R.id.air_set_mode_add:
				cmdByte[2]=0x26;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_mode_sub:
				Log.d(TAG,"air_set_mode_sub");
				cmdByte[2]=0x25;
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_air_off_on:
				cmdByte[2]=0x01;
				  if(event.getAction()==MotionEvent.ACTION_UP)
					{
						cmdByte[3]=0x00;
					} else if(event.getAction()==MotionEvent.ACTION_DOWN)
					{
						cmdByte[3]=0x01;
					}
					break;
			case R.id.air_set_rear_switch:
				cmdByte[2]=0x38;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_ac:
				cmdByte[2]=0x17;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_auto:
				cmdByte[2]=0x15;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
						cmdByte[3]=0x01;
					}
				break;
				case R.id.air_set_left_chair_wind:
					cmdByte[2]=0x0C;
					if(event.getAction()==MotionEvent.ACTION_UP) {
						cmdByte[3]=0x00;
					} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
						cmdByte[3]=0x01;
					}
					break;
				case R.id.air_set_right_chair_wind:
					cmdByte[2]=0x0E;
					if(event.getAction()==MotionEvent.ACTION_UP) {
						cmdByte[3]=0x00;
					} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
						cmdByte[3]=0x01;
					}
					break;
			case R.id.air_set_dual:
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
				  cmdByte[2]=0x10;
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					  cmdByte[2]=0x10;
						cmdByte[3]=0x01;
					}
				break;
			case R.id.air_set_wind_down_rear:
				cmdByte[2]=0x37;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
					}
				break;
			case R.id.air_set_wind_palle_rear:
				cmdByte[2]=0x35;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_pall_down_rear:
				cmdByte[2]=0x36;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
			break;
			case R.id.air_set_left_t_add_rear:
				cmdByte[2]=0x33;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_t_dec_rear:
				cmdByte[2]=0x32;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_fan_add_rear:
				cmdByte[2]=0x31;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
					break;
			case R.id.air_set_fan_dec_rear:
				cmdByte[2]=0x30;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_heat:
				cmdByte[2]=0x0B;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_right_heat:
				cmdByte[2]=0x0D;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_fornt_heat:
				cmdByte[2]=0x12;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_back_heat:
				cmdByte[2]=0x14;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_cycle_btn:
				cmdByte[2]=0x19;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_up:
				cmdByte[2]=0x06;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_down:
				cmdByte[2]=0x08;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_palle:
				cmdByte[2]=0x07;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_pall_down:
				cmdByte[2]=0x21;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_wind_up_down:
				cmdByte[2]=0x20;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_fan_add:
				cmdByte[2]=0x0A;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_fan_dec:
				cmdByte[2]=0x09;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_t_add:
				cmdByte[2]=0x03;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_left_t_dec:
				cmdByte[2]=0x02;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_right_t_add:
				cmdByte[2]=0x05;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_right_t_dec:
				cmdByte[2]=0x04;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_front_glass:
				cmdByte[2]=0x13;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;
			case R.id.air_set_ac_max:
				cmdByte[2]=0x18;
				if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
					cmdByte[3]=0x01;
				}
				break;

		}
		if(event.getAction()!=MotionEvent.ACTION_MOVE)
		{
		sendCmdToCan(cmdByte,cmdByte.length);
		cmdByte=null;
		}

		return super.callBackOnTouch(v, event);
	}

	@Override
	public boolean callBackOnTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		if(Util.isPort()){
			return dealPortAir( v,  event);
		}

		 byte[] cmdByte = new byte[4];
		 cmdByte[0]=(byte) 0x82;
		 cmdByte[1]=(byte) 0x02;
		 cmdByte[2]=0x07;
		 cmdByte[3]=0x00;
		switch(v.getId())
		{
		case R.id.air_set_air_off_on:
			  if(event.getAction()==MotionEvent.ACTION_UP)
				{
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN)
				{
						cmdByte[3]=0x1A;
					}
				break;
		case R.id.air_set_ac:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x01;
				}
			break;
		case R.id.air_set_auto:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x02;
				}
			break;
		case R.id.air_set_dual:
//			if(event.getAction()==MotionEvent.ACTION_UP)
//			{
//			  cmdByte[2]=0x23;
//				cmdByte[3]=0x00;
//			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
//			{
//				  cmdByte[2]=0x23;
//					cmdByte[3]=0x01;
//				}
			break;
		case R.id.air_set_wind_down_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x67;
				}
			break;
		case R.id.air_set_auto_rear:
				if(event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]=0x68;
				}
				break;
		case R.id.air_set_air_lock_rear:
				if(event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]=0x69;
				}
				break;
		case R.id.air_set_sync_rear:
				if(event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]=0x6A;
				}
				break;
		case R.id.air_set_air_off_on_rear:
				if(event.getAction()==MotionEvent.ACTION_UP){
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN){
					cmdByte[3]=0x6B;
				}
				break;
		case R.id.air_set_wind_palle_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x65;
				}
			break;
		case R.id.air_set_wind_pall_down_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x66;
				}
		break;
		case R.id.air_set_left_t_add_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x61;
				}
			break;
		case R.id.air_set_left_t_dec_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x62;
				}
			break;
		case R.id.air_set_fan_add_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x63;
				}
				break;
		case R.id.air_set_fan_dec_rear:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x64;
				}
			break;
		case R.id.air_set_left_heat:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x16;
				}
			break;
		case R.id.air_set_left_chair_wind:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x17;
				}
				break;
		case R.id.air_set_right_chair_wind:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x19;
				}
				break;
		case R.id.air_set_wind_up:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x1C;
				}
			break;
		case R.id.air_set_right_heat:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x18;
				}
			break;
		case R.id.air_set_fornt_heat:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x0C;
				}
			break;
		case R.id.air_set_back_heat:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x1B;
				}
			break;
		case R.id.air_set_cycle_btn:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x03;
				}
			break;
		case R.id.air_set_wind_down:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x0B;
				}
			break;
		case R.id.air_set_wind_palle:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x08;
				}
			break;
		case R.id.air_set_wind_pall_down:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x09;
				}
			break;
		case R.id.air_set_wind_up_down:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x0A;
				}
			break;
		case R.id.air_set_fan_add:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x06;
				}
			break;
		case R.id.air_set_fan_dec:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x07;
				}
			break;
		case R.id.air_set_left_t_add:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x04;
				}
			break;
		case R.id.air_set_left_t_dec:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x05;
				}
			break;
		case R.id.air_set_right_t_add:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x14;
				}
			break;
		case R.id.air_set_right_t_dec:
			if(event.getAction()==MotionEvent.ACTION_UP)
			{
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN)
			{
					cmdByte[3]=0x15;
				}
			break;
		case R.id.air_set_sync:
				if(event.getAction()==MotionEvent.ACTION_UP) {
					cmdByte[3]=0x00;
				} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
					cmdByte[3]=0x0D;
				}
				break;
		case R.id.air_set_auto_swing://通风
			if(event.getAction()==MotionEvent.ACTION_UP) {
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
				cmdByte[3]=0x20;
			}
			break;
		case R.id.air_set_eco://经济
			if(event.getAction()==MotionEvent.ACTION_UP) {
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
				cmdByte[3]=0x21;
			}
			break;
		case R.id.air_set_comfort://舒适
			if(event.getAction()==MotionEvent.ACTION_UP) {
				cmdByte[3]=0x00;
			} else if(event.getAction()==MotionEvent.ACTION_DOWN) {
				cmdByte[3]=0x22;
			}
			break;
		}
		if(event.getAction()!=MotionEvent.ACTION_MOVE)
		{
		sendCmdToCan(cmdByte,cmdByte.length);
		cmdByte=null;
		}

		return super.callBackOnTouch(v, event);
	}
			@Override
			public void TimeChangCallBack() {
				// TODO Auto-generated method stub
				super.TimeChangCallBack();
				sendTimeInfo();
				sendCarType();
			}

			 Time time = null;
			 int old_minute=-1;
				private void sendTimeInfo()
				{
					time = new Time();
					time.setToNow();
					//发送车型
					if(time.second % 3 == 0){
						if(AutoCanBusType.eCBT_RAISE_GM_ORLANDO_LO==CanApp.getCanBusType()){
							sendStringCmd("E20142");
						}else if(AutoCanBusType.eCBT_RAISE_GM_ORLANDO_HI==CanApp.getCanBusType()){
							sendStringCmd("E20143");
						}else if(AutoCanBusType.eCBT_RAISE_GM_21MENLO_HI==CanApp.getCanBusType()){
							sendStringCmd("E2014A");
						}else if(AutoCanBusType.eCBT_RAISE_GM_21MENLO_LO==CanApp.getCanBusType()){
							sendStringCmd("E2014B");
						}
					}
					//更新时间
					if(old_minute==time.minute)
					{
						time=null;
						return;
					}

					byte []srcCmd=new byte[9];
					for(int index=0;index<srcCmd.length;index++)
					{
						srcCmd[index]=0x00;
					}
					srcCmd[0] = (byte) 0x89;
					srcCmd[1] = (byte) 0x09;
					ContentResolver cv = mServiceContext.getContentResolver();
					String strTimeFormat = android.provider.Settings.System.getString(cv,android.provider.Settings.System.TIME_12_24);
					if("12".equals(strTimeFormat)) {
						srcCmd[4] = (byte) 0x01;
						if(time.hour>12) {
							srcCmd[2] = (byte) (time.hour % 12);
						}else{
							srcCmd[2]=(byte) time.hour;
						}
					}else{
						srcCmd[4] = (byte) 0x00;
						srcCmd[2]=(byte) time.hour;
					}
				   	srcCmd[3] = (byte) time.minute;
					srcCmd[5] = (byte) (time.year - 2000 + 1);
					srcCmd[6] = (byte) (time.month + 1);
					srcCmd[7] = (byte) time.monthDay;
					srcCmd[8] = (byte) time.weekDay;

					old_minute=time.minute;
					int time_sync_flag=Settings.System.getInt(CanApp.GetInstance().getContentResolver(),key_raise_gm_time_flag,0);
					if(time_sync_flag==1) {
						sendCmdToCan(srcCmd, srcCmd.length);
					}
					srcCmd=null;
					time=null;
				}

				private final static int SHOW_RADAR=1;
				RelativeLayout relLayout=null;

				Handler radar_Handler=new Handler()
				{
					@Override
					public void handleMessage(Message msg) {
						// TODO Auto-generated method stub
						super.handleMessage(msg);
						switch(msg.what)
						{
						case SHOW_RADAR:
						   /*
							String radar_value_lf= "lf "+Utility.getSystemProperty(HCNConstants.AVM_LF_RADAR,"0")+":";
							String radar_value_lmf= "lmf "+Utility.getSystemProperty(HCNConstants.AVM_LMF_RADAR,"0")+":";
							String radar_value_rmf= "rmf "+Utility.getSystemProperty(HCNConstants.AVM_RMF_RADAR,"0")+":";
							String radar_value_rf= "rf "+Utility.getSystemProperty(HCNConstants.AVM_RF_RADAR,"0")+":";
							String radar_value_lb= "lb "+Utility.getSystemProperty(HCNConstants.AVM_LB_RADAR,"0")+":";
							String radar_value_lmb="lmb"+ Utility.getSystemProperty(HCNConstants.AVM_LMB_RADAR,"0")+":";
							String radar_value_rmb= "rmb "+Utility.getSystemProperty(HCNConstants.AVM_RMB_RADAR,"0")+":";
							String radar_value_rb= "rb "+Utility.getSystemProperty(HCNConstants.AVM_RB_RADAR,"0")+":";
							String radar=radar_value_lf+radar_value_lmf+radar_value_rmf+radar_value_rf+radar_value_lb+
									radar_value_lmb+radar_value_rmb+radar_value_rb;
							Log.i(TAG,"show radar data  "+radar);
							radar_Handler.removeMessages(SHOW_RADAR);
							radar_Handler.sendEmptyMessageDelayed(SHOW_RADAR,2000);
							*/
//							relLayout=(RelativeLayout)mRadarVedioView.getLayout().findViewById(R.id.radar_right_show_layout);
//							if(mCanbusData.getShow_radar()==1)
//							{
//								relLayout.setVisibility(View.VISIBLE);
//							}else
//							{
//								relLayout.setVisibility(View.GONE);
//							}
//							relLayout=null;
							break;
						}
				}
		};
		 //车身中控设定信息 0x06
		// 寻车灯
		ISettingItem item_find_light=new SettingItem();
		//落锁大灯延时
		ISettingItem item_lock_light_delay=new SettingItem();
		//防止开门时自动落锁
		ISettingItem item_avoid_auto_lock=new SettingItem();
		//起步 自动落锁
		ISettingItem item_start_auto_lock=new SettingItem();
		//驻车自动解锁
		ISettingItem item_park_auto_unlock = new SettingItem();
		//延迟落锁
		ISettingItem item_delay_lock=new SettingItem();

		//遥控解锁反馈
		ISettingItem item_tele_unlock_fback=new SettingItem();
		//遥控落锁灯光反馈
		ISettingItem item_tele_lock_fback=new SettingItem();

		//遥控解锁设定
		ISettingItem item_tele_unlock=new SettingItem();
		//倒车后雨刷自动启动
		 ISettingItem item_bc_auto_wiper=new SettingItem();
		//遥控再锁门
		 ISettingItem item_elec_relock_door=new SettingItem();
		//遥控启动车辆
		 ISettingItem item_elec_boot_car=new SettingItem();
	//车身中控操作标识位
	ISettingItem item_0x0601=new SettingItem();

		//set 2
		//智能近车解锁设定
		ISettingItem item_elc_unlock=new SettingItem();
		//钥匙遗忘提醒设定
		ISettingItem item_warn_key=new SettingItem();
		//驾驶员个性设定
		ISettingItem item_driver_personal_set=new SettingItem();
		//自动解锁车门
		ISettingItem item_auto_unlock_door =new SettingItem();

		//侧翼盲区警告
		ISettingItem item_blind_warn_sys=new SettingItem();
		//智能离车落锁设定
		ISettingItem item_elc_lev_lock=new SettingItem();
		//自动防撞准备
		ISettingItem item_auto_avoid_crash=new SettingItem();
		//汽车状态通知
		ISettingItem item_car_status=new SettingItem();
		//碰撞检测系统
		ISettingItem item_rash_check_sys=new SettingItem();
		//自动雨刮
		ISettingItem item_auto_wiper=new SettingItem();
		//遥控车窗控制
		ISettingItem item_tele_win_ctrl=new SettingItem();
		//远程天窗操作
		ISettingItem item_remote_skylight_operation=new SettingItem();
		//遥控器离开车内警告
		ISettingItem item_remote_leave_vehicle_warning=new SettingItem();

		//碰撞检测提示类型
		ISettingItem item_rash_check_tips=new SettingItem();
		//前置行人检测
		ISettingItem item_front_person_check=new SettingItem();
		//后方车辆通过警示
		ISettingItem item_rear_car_pass_warn=new SettingItem();
		//车道变化提示
		ISettingItem item_car_line_change=new SettingItem();
		//调用记忆位置
		ISettingItem item_common_rem_pos=new SettingItem();
		//便利下车选项
		ISettingItem item_conv_off_car=new SettingItem();
		//倒挡后视镜自动倾斜
		ISettingItem item_bk_mirror_auto_lean=new SettingItem();
		//自动后视镜折叠
		ISettingItem item_mirror_auto_fold=new SettingItem();
		//车辆自动保持
		 ISettingItem item_car_auto_keep=new SettingItem();
		//倒车后视镜自动辅助
		ISettingItem item_hw_bc_mirror_auto_assist=new SettingItem();
		//驾驶员座椅自动回位
		ISettingItem item_drive_chiar_auto_bk=new SettingItem();
		//驾驶员钥匙自动识别
		ISettingItem item_driver_key_auto_check=new SettingItem();
		//运动转向
		ISettingItem item_sport_turn=new SettingItem();
		//自适应前照灯
		ISettingItem item_adapt_front_light=new SettingItem();

		//自动泊车
		ISettingItem item_0x835F=new SettingItem();

		//坡道起步辅助
		ISettingItem item_ramp_sys =new SettingItem();
		//自适应巡航启动提醒
		ISettingItem item_adapt_cru_boot=new SettingItem();
		//后座提醒
		 ISettingItem item_rear_tips = new SettingItem();
		//语言切换？？？？
			ISettingItem item_language=new SettingItem();
		 //回复出厂设置
		 ISettingItem item_reset = new SettingItem();

		 ISettingItem item_warn_sound  ;

		 ISettingItem item_auto_wind_level=new SettingItem();
		 //空气质量传感器
		 ISettingItem item_air_sensor=new SettingItem();
		 //后除霜自动除雾
		 ISettingItem item_rear_dis_fog=new SettingItem();
		 //前除霜自动除雾
		 ISettingItem item_front_dis_fog=new SettingItem();

		 ISettingItem item_air_zone_ctrl = new SettingItem();
		 //遥控启动座椅自动加热
		 ISettingItem item_tele_boot_chair=new SettingItem();
		//空调启动模式
		ISettingItem item_air_boot_mode=new SettingItem();
		//
		ISettingItem item_auto_seat_heat = new SettingItem();
		//gl8
		ISettingItem item_remote_start_chair_wind=new SettingItem();
		ISettingItem item_remote_air_start=new SettingItem();
		ISettingItem item_rear_air_start=new SettingItem();

		//GL8-艾维亚版本
		ISettingItem itemAtmosLamp = new SettingItem();
		String[][] strAtmosLamp = {
				{getStr(R.string.hw_gm_close),
						getStr(R.string.cozy_blue)+"1",getStr(R.string.cozy_blue)+"2",
						getStr(R.string.cozy_blue)+"3",getStr(R.string.cozy_blue)+"4",
						getStr(R.string.cozy_blue)+"5",getStr(R.string.cozy_blue)+"6",
						getStr(R.string.twilight_purple)+"1",getStr(R.string.twilight_purple)+"2",
						getStr(R.string.twilight_purple)+"3",getStr(R.string.twilight_purple)+"4",
						getStr(R.string.twilight_purple)+"5",getStr(R.string.twilight_purple)+"6",
						getStr(R.string.dawn_golden)+"1",getStr(R.string.dawn_golden)+"2",
						getStr(R.string.dawn_golden)+"3",getStr(R.string.dawn_golden)+"4",
						getStr(R.string.dawn_golden)+"5",getStr(R.string.dawn_golden)+"6",},
				{"83022000",
						"83022001","83022002",
						"83022003","83022004",
						"83022005","83022006",
						"83022007","83022008",
						"83022009","8302200A",
						"8302200B","8302200C",
						"8302200D","8302200E",
						"8302200F","83022010",
						"83022011","83022012",}
		};

	ISettingItem item_8310 = new SettingItem();
	String[][] str_8310 = {
			{getStr(R.string.str_left_hand_traffic), getStr(R.string.str_right_hand_traffic)},
			{"83021001","83021002"},
	};

	ISettingItem item_8311 = new SettingItem();
	String[][] str_8311 = {
			{getStr(R.string.str_adaptive_headlight_system), getStr(R.string.str_IntelliBeam)},
			{"83021101","83021102"},
	};

	ISettingItem item_8328 = new SettingItem();
	String[][] str_8328 = {
			{getStr(R.string.close), getStr(R.string.open)},
			{"83022800","83022801"},
	};

	ISettingItem item_8329 = new SettingItem();
	String[][] str_8329 = {
			{getStr(R.string.close), getStr(R.string.open)},
			{"83022900","83022901"},
	};

	ISettingItem item_835E = new SettingItem();
	String[][] str_835E = {
			{getStr(R.string.close), getStr(R.string.hw_gm_cornor_cur_light),getStr(R.string.hw_gm_smart_light)},
			{"83025E00","83025E01","83025E01"},
	};

	//20款畅巡
	ISettingItem itemChargingLimit = new SettingItem();
	String[][] strChargingLimit = {
			{getStr(R.string.raise_hd_max), "6"+getStr(R.string.ampere)},
			{"83022200","83022201"},
	};

	//欧宝更新
	ISettingItem itemPowerSystem = new SettingItem();
	String[][] strPowerSystem = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"83022500","83022501"},
	};
	ISettingItem itemFourTyreDrive = new SettingItem();
	String[][] strFourTyreDrive = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"83022600","83022601"},
	};
	ISettingItem itemSportBackLight = new SettingItem();
	String[][] strSportBackLight = {
			{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
			{"83022700","83022701"},
	};

	//方向盘按键类型
	ISettingItem itemSWButtonsType = new SettingItem();
	String[][] strSWC = {
			{getStr(R.string.type0_default), getStr(R.string.type1_gl8),
					getStr(R.string.type1_20regal), getStr(R.string.type1_20Equinox), getStr(R.string.type1_Lacrosse),
					getStr(R.string.type5_Meriva)},
			{"83028100", "83028101", "83028102", "83028103", "83028104", "83028105"},
	};
	//原车面板状态
	ISettingItem item_original_panel_status=new SettingItem();
	String[][] strPanelStatus={
			{getStr(R.string.Normal), getStr(R.string.str_unavailable)},
			{"83028200","83028201"},
	};
	ISettingItem itemRadarSwitch = new SettingItem();
	String[][] strRadarSwitch = {
			{getStr(R.string.close), getStr(R.string.open)},
			{"840100", "840101"},
	};

		ISettingItem item_time_sync = new SettingItem();

		String[][] str_time_sync = {
				{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
				{"",""},
		};
	ISettingItem item_cd_src = new SettingItem();

		String[][] str_cd_src = {
				{getStr(R.string.main_carcd), getStr(R.string.post_installed_host)},
				{"C50101","C50102"},
		};
	ISettingItem item_trip_clear = new SettingItem();

		String[][] str_trip_clear = {
				{getStr(R.string.HDF1_CleanTripAHistory), getStr(R.string.HDF1_CleanTripBHistory)},
				{"83026001","83026002"},
		};

		ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
		ArrayList<ISettingItem> settingList_two=new ArrayList<ISettingItem>();
		ArrayList<ISettingItem> settingList_air=new ArrayList<ISettingItem>();
		ArrayList<ISettingItem> settingList_time=new ArrayList<ISettingItem>();
		ArrayList<ISettingItem> settingList_three =new ArrayList<ISettingItem>();
		ArrayList<ISettingItem> settingList_trailer =new ArrayList<ISettingItem>();

		IMenuItem menuSetting_one =new MenuItem();
		IMenuItem menuSetting_two =new MenuItem();
		IMenuItem menuSetting_air =new MenuItem();
		IMenuItem menuSetting_time =new MenuItem();
		IMenuItem menuSetting_three =new MenuItem();
		IMenuItem menuSetting_trailer=new MenuItem();

		String[][] lock_light_delay=
			{{ getStr(R.string.hw_gm_close),"30 "+getStr(R.string.hw_time_unit_sec)
			,"1 "+getStr(R.string.hw_time_unit_min),"2 "+getStr(R.string.hw_time_unit_min) }
		 ,{"83020100","83020101" ,"83020102","83020103"  }};

		String[][] find_light=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"83020000","83020001" }};

		String[][] avoid_auto_lock=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"83020200","83020201" }};

		String[][] start_auto_lock=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"83020300","83020301" }};

		String[][] park_auto_unlock=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_driver_door),getStr(R.string.hw_gm_all_door)   }
		 ,{"83020400","83020401","83020402"   }};

		String[][] delay_lock=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83020500","83020501" }};

		String[][] tele_unlock_fback=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83020600","83020601" }};

		String[][] tele_lock_fback=
			{{getStr(R.string.hw_gm_light_only),getStr(R.string.hw_gm_light_speaker)
				,getStr(R.string.hw_gm_speaker_only),getStr(R.string.hw_gm_close)}
		 ,{"83020700","83020701","83020702","83020703" }};

		String[][] tele_unlock=
			{{ getStr(R.string.hw_gm_driver_door),getStr(R.string.hw_gm_all_door)   }
		 ,{"83020800","83020801"   }};

		String[][] bc_auto_wiper=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83020900","83020901" }};

		String[][] elec_relock_door=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83020A00","83020A01" }};

		String[][] elec_boot_car=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83020B00","83020B01" }};

		String[][] itemDialogStr_0x6001=
			{{getStr(R.string.hw_bk_can_not_ctrl),getStr(R.string.byd_can_operational)   }
					,{"","" }};

	String[][] elc_unlock=
			{{getStr(R.string.hw_gm_all_door),getStr(R.string.hw_gm_driver_door)   }
		 ,{"83020C00","83020C01" }};

		String[][] warn_key=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83020D00","83020D01" }};

		String[][] driver_personal_set=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83020E00","83020E01" }};

		String[][] auto_unlock_door=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83020F00","83020F01" }};

		String[][] bc_mirror_auto_assist=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83021300","83021301" }};

		String[][] drive_chiar_auto_bk=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83021400","83021401" }};

		String[][] driver_key_auto_check=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83021500","83021501" }};

		String[][] blind_warn_sys=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83021600","83021601" }};

		String[][] elc_lev_lock=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) ,getStr(R.string.hw_gm_speaker_boot)   }
		 ,{"83021700","83021701","83021702" }};

		String[][] auto_avoid_crash=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_warn) ,getStr(R.string.hw_gm_warn_stop)   }
		 ,{"83021800","83021801","83021802" }};

		String[][] car_status=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83021900","83021901" }};

		String[][] rash_check_sys=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
						,{"83021C00","83021C01" }};


		String[][] auto_wiper=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
			 ,{"83021A00","83021A01" }};

		String[][] tele_win_ctrl=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83021B00","83021B01" }};

		String[][] remote_skylight_operation=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
						,{"83022300","83022301" }};

		String[][] remote_leave_vehicle_warning=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
						,{"83022400","83022401" }};

		String[][] ramp_sys=
			{{getStr(R.string.hw_gm_standard_stop),getStr(R.string.hw_gm_high_park)   }
		 ,{"83025100","83025101" }};

		String[][] adapt_cru_boot=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83025200","83025201" }};

		String[][] rear_tips=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83025300","83025301" }};

		String[][] rash_check_tips=
			{{getStr(R.string.hw_gm_warn_sound),getStr(R.string.hw_gm_save_chair)   }
		 ,{"83025400","83025401" }};

		String[][] front_person_check=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_warn),getStr(R.string.hw_gm_warn_stop)   }
		 ,{"83025500","83025501","83025502"  }};

		String[][] rear_car_pass_warn=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83025600","83025601" }};

		String[][] car_line_change=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83025700","83025701" }};

		String[][] common_rem_pos=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83025800","83025801" }};

		String[][] conv_off_car=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83025900","83025901" }};

		String[][] bk_mirror_auto_lean=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_driver_passenger)
				,getStr(R.string.hw_gm_driver),getStr(R.string.hw_gm_passanger)}
		 ,{"83025A00","83025A01","83025A02" ,"83025A03"  }};

		String[][] mirror_auto_fold=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83025B00","83025B01" }};

		String[][] car_auto_keep=
			{{getStr(R.string.hw_gm_long_auto_park),getStr(R.string.hw_gm_short_auto_park)   }
		 ,{"83025C00","83025C01" }};

		String[][] sport_turn=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"83025D00","83025D01" }};

		String[][] adapt_front_light=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_cornor_cur_light),getStr(R.string.hw_gm_smart_light)   }
		 ,{"83025E00","83025E01","83025E02"  }};

		String[][] ItemDialogStr_0x835F=
			{{getStr(R.string.str_type_parking_space)+getStr(R.string.str_horizontal)
					,getStr(R.string.str_type_parking_space)+getStr(R.string.str_vertical)
					,getStr(R.string.str_type_parking_space)+getStr(R.string.str_left)
					,getStr(R.string.str_type_parking_space)+getStr(R.string.str_right)}
					,{"83025F01","83025F02","83025F03" ,"83025F04" }};

		String[][] reset=
			{{""  }
		 ,{"83028001" }};

		String[][] language=
			{{getStr(R.string.hw_gm_private_lang_ch),getStr(R.string.hw_gm_private_lang_eng),
			getStr(R.string.German),getStr(R.string.Italian),
			getStr(R.string.French),getStr(R.string.Swedish),
			getStr(R.string.Spanish),getStr(R.string.Dutch),
			getStr(R.string.Portuguese),getStr(R.string.Norwegian),
			getStr(R.string.finnish),getStr(R.string.danish),
			getStr(R.string.Polish),getStr(R.string.Turkish),
			getStr(R.string.raise_language_arabic),getStr(R.string.Russian),
			getStr(R.string.korean),getStr(R.string.greek),
			getStr(R.string.magyar),getStr(R.string.Czech),
			getStr(R.string.slovak),getStr(R.string.bulgarian),
			getStr(R.string.romanian),getStr(R.string.Slovenscina),
			getStr(R.string.hrvatski),getStr(R.string.ykpaihcbka),
			getStr(R.string.Serbian)}
		 ,{"870100","870101","870102","870103"
			,"870104","870105","870106","870107"
			,"870108","870109","87010A","87010B"
			,"87010C","87010D","87010E","87010F"
			,"870110","870111","870112","870113"
			,"870114","870115","870116","870117"
			,"870118","870119","87011A"}};

		Object[][] sound_obj=
			 {{R.string.golf_Minimum}
			 , {"000000"  }};

		String[][] air_sensor=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_low_sen) ,getStr(R.string.hw_gm_high_sen)   }
		 ,{"82020100","82020101" ,"82020102"}};

		String[][] air_zone_ctrl =
			{{getStr(R.string.hw_gm_unite_set),getStr(R.string.hw_gm_zone_set) ,getStr(R.string.hw_gm_last_time_set)   }
                    , {"82020200", "82020201", "82020202"}};

    String[][] rear_dis_fog =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"82020300", "82020301"}};

    String[][] front_dis_fog =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"82020400", "82020401"}};

    String[][] auto_wind_level =
            {{getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_mid), getStr(R.string.hw_gm_high)}
                    , {"82020000", "82020001", "82020002"}};

    String[][] tele_boot_chair =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"82020500", "82020501"}};

    String[][] air_boot_mode =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),getStr(R.string.hw_gm_last_time_set)   }
		 ,{"82020600","82020601","82020602" }};

		/*String remote_start_chair_heat[][]=
			{{getStr(R.string.hw_gm_close),
					getStr(R.string.hw_gm_open)+getStr(R.string.GMBothSide),
					getStr(R.string.hw_gm_open)+getStr(R.string.GMDriverSide)   }
		 ,{"82024100","82024101","82024102" }};*/

		String[][] auto_seat_heat=
            {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
         ,{"82020800","82020801" }};

		ISettingItem item_820A = new SettingItem();
		String[][] str_820A=
				{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
						,{"82020A00","82020A01" }};

		ISettingItem item_820B = new SettingItem();
		String[][] str_820B =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
					,{"82020B00","82020B01" }};

	ISettingItem item_820C = new SettingItem();
	String[][] str_820C =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
					,{"82020C00","82020C01" }};
	ISettingItem item_8241 = new SettingItem();
	String[][] str_8241=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
					,{"82024100","82024101" }};

	ISettingItem item_8242 = new SettingItem();
	String[][] str_8242=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
					,{"82024200","82024201" }};

	ISettingItem item_8245 = new SettingItem();
	String[][] str_8245=
			{{getStr(R.string.hw_gm_close),getStr(R.string.str_open_side),getStr(R.string.str_open_driver_side)}
					,{"82024500","82024501","82024502" }};

	ISettingItem item_8246 = new SettingItem();
	String[][] str_8246=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),getStr(R.string.str_open_driver_side)}
					,{"82024600","82024601","82024602"}};

	ISettingItem item_8209= new SettingItem();
	String[][] str_8209=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
					,{"82020900","82020901"}};

		String[][] remote_start_chair_wind =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
		 ,{"82024200","82024201" }};

		String[][] remote_air_start=
			{{getStr(R.string.hw_gm_auto),getStr(R.string.hw_gm_last_set)   }
		 ,{"82024300","82024301" }};

		String[][] rear_air_start =
			{{getStr(R.string.hw_gm_rear_close),getStr(R.string.hw_gm_rear_front_same),getStr(R.string.hw_gm_rear_front_set)   }
		 ,{"82024400","82024401","82024402" }};

		ISettingItem item_8330 = new SettingItem();
		String[][] str_8330 = {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
				,{"83023000","83023000"}};

		ISettingItem item_8331 = new SettingItem();
		String[][] str_8331 = {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
			,{"83023100","83023100"}};

		ISettingItem item_8332 = new SettingItem();
		String[][] str_8332 = {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
			,{"83023200","83023200"}};

		ISettingItem item_8333 = new SettingItem();
		String[][] str_8333  = {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
			,{"83023300","83023300"}};

		ISettingItem item_8334 = new SettingItem();
		String[][] str_8334 = {{getStr(R.string.str_low_temp_start),getStr(R.string.str_start_when_cold)}
				,{"83023400","83023400"}};

		ISettingItem item_eq = new SettingItem();
		String[][] str_eq  = {{ getStr(R.string.hw_gm_no),getStr(R.string.ODB_Normal),getStr(R.string.Surround),getStr(R.string.str_rear),getStr(R.string.hw_bk_audio_driver)}
			,{"8B020A00","8B020A01","8B020A02","8B020A03","8B020A04"}};


		IMenuItem menu_charge=new MenuItem();
		ArrayList<ISettingItem> set_charge=new ArrayList<>();

		ISettingItem item_8A01 = new SettingItem();
		String[][] str_8A01 = {{ "6" + getStr(R.string.ampere), "8" + getStr(R.string.ampere)}
			,{"8A0401010000","8A0401020000"}};

		ISettingItem item_8A02 = new SettingItem();
		String[][] str_8A02 = {{ "40" + getStr(R.string.xbs_bnbn_unit_bfb) +" 192" + getStr(R.string.km),
				"50" + getStr(R.string.xbs_bnbn_unit_bfb) +" 243" + getStr(R.string.km),
				"60" + getStr(R.string.xbs_bnbn_unit_bfb) +" 295" + getStr(R.string.km),
				"70" + getStr(R.string.xbs_bnbn_unit_bfb) +" 347" + getStr(R.string.km),
				"80" + getStr(R.string.xbs_bnbn_unit_bfb) +" 401" + getStr(R.string.km),
				"90" + getStr(R.string.xbs_bnbn_unit_bfb) +" 458" + getStr(R.string.km),
				"100" + getStr(R.string.xbs_bnbn_unit_bfb) +" 518" + getStr(R.string.km)}
			,{"8A0402040000","8A0402050000","8A0402060000",
				"8A0402070000","8A0402080000","8A0402090000","8A04020A0000"}};

		ISettingItem item_8A03 = new SettingItem();
		String[][] str_8A03 = {{ getStr(R.string.close), getStr(R.string.open)}
				,{"8A0403000000","8A0403010000"}};

		ISettingItem item_8A04_hour = new SettingItem();
		ISettingItem item_8A04_min = new SettingItem();

		ISettingItem item_8A05_hour = new SettingItem();
		ISettingItem item_8A05_min = new SettingItem();

		ISettingItem item_8A06 = new SettingItem();
		String[][] str_8A06 = {{ getStr(R.string.close), getStr(R.string.open)}
				,{"8A0406000000","8A0406010000"}};


		ISettingItem item_8A11 = new SettingItem();
		String[][] str_8A11 = {{ getStr(R.string.open)}
				,{"8A0411010000"}};

		ISettingItem item_8A12 = new SettingItem();
		String[][] str_8A12 = {{ "6" + getStr(R.string.ampere), "8" + getStr(R.string.ampere)}
				,{"8A0412010000","8A0412020000"}};


		IMenuItem menu_delay_charge=new MenuItem();
		ArrayList<ISettingItem> set_delay_charge=new ArrayList<>();

		ISettingItem item_8A13 = new SettingItem();
		String[][] str_8A13 = {{ getStr(R.string.open)}
				,{"8A0413010000"}};

		ISettingItem item_8A14 = new SettingItem();
		String[][] str_8A14 = {{ "6" + getStr(R.string.ampere), "8" + getStr(R.string.ampere)}
				,{"8A0414010000","8A0414020000"}};

	ISettingItem item_8A15=new SettingItem();
	String[][] str_8A15={
			{getStr(R.string.hwt_cycle_monday),getStr(R.string.hwt_cycle_tuesday),getStr(R.string.hwt_cycle_wedsday),getStr(R.string.hwt_cycle_thursday),getStr(R.string.hwt_cycle_friday)
					,getStr(R.string.hwt_cycle_saturday),getStr(R.string.hwt_cycle_sunday)},
			{"8A0415010000","8A0415020000","8A0415030000","8A0415040000","8A0415050000","8A0415060000","8A0415070000"}
	};

		ISettingItem item_8A16 = new SettingItem();
		String[][] str_8A16 = {{ getStr(R.string.close), getStr(R.string.open)}
			,{"8A0416000000","8A0416010000"}};

		ISettingItem item_8A17 = new SettingItem();
		String[][] str_8A17 = {{ getStr(R.string.close), getStr(R.string.open)}
			,{"8A0417000000","8A0417010000"}};

		ISettingItem item_8A18=new SettingItem();
		String[][] str_8A18={
				{getStr(R.string.OFF),getStr(R.string.open)}
				,{"8A0418000000","8A0418010000"}
		};

		ISettingItem item_8A19=new SettingItem();
		String[][] str_8A19={
				{getStr(R.string.OFF),getStr(R.string.open)},
				{"8A0419000000","8A0419010000"}
		};

		IMenuItem menu_save_charge=new MenuItem();
		ArrayList<ISettingItem> set_save_charge=new ArrayList<>();

		ISettingItem item_8A1A=new SettingItem();
		String[][] str_8A1A={
				{getStr(R.string.OFF),getStr(R.string.open)},
				{"8A041A000000","8A041A010000"}
		};

		ISettingItem item_8A1B=new SettingItem();
		String[][] str_8A1B={
				{"6" + getStr(R.string.ampere), "8" + getStr(R.string.ampere)},
				{"8A041B010000","8A041B020000"}
		};
	ISettingItem item_8A1C=new SettingItem();
	String[][] str_8A1C={
			{getStr(R.string.hwt_cycle_monday),getStr(R.string.hwt_cycle_tuesday),getStr(R.string.hwt_cycle_wedsday),getStr(R.string.hwt_cycle_thursday),getStr(R.string.hwt_cycle_friday)
					,getStr(R.string.hwt_cycle_saturday),getStr(R.string.hwt_cycle_sunday)},
			{"8A041C010000","8A041C020000","8A041C030000","8A041C040000","8A041C050000","8A041C060000","8A041C070000"}
	};

	ISettingItem item_8A1E=new SettingItem();
	String[][] str_8A1E={
			{getStr(R.string.OFF),getStr(R.string.open)},
			{"8A041E000000","8A041E010000"}
	};

	ISettingItem item_8A1F=new SettingItem();
	String[][] str_8A1F={
			{getStr(R.string.OFF),getStr(R.string.open)},
			{"8A041F000000","8A041F010000"}
	};

	ISettingItem item_8A20=new SettingItem();
	String[][] str_8A20={
			{getStr(R.string.OFF),getStr(R.string.open)},
			{"8A0420000000","8A0420010000"}
	};

	ISettingItem item_8A21=new SettingItem();
	String[][] str_8A21={
			{getStr(R.string.OFF),getStr(R.string.open)},
			{"8A0421000000","8A0421010000"}
	};


	ISettingItem item_8A22=new SettingItem();
	String[][] str_8A22={
			{getStr(R.string.OFF),getStr(R.string.str_plug_play),getStr(R.string.str_departure_time)},
			{"8A0422000000","8A0422010000","8A0422020000"}
	};

	ISettingItem item_8A23=new SettingItem();
	String[][] str_8A23={
			{getStr(R.string.hwt_cycle_monday),getStr(R.string.hwt_cycle_tuesday),getStr(R.string.hwt_cycle_wedsday),getStr(R.string.hwt_cycle_thursday),getStr(R.string.hwt_cycle_friday)
					,getStr(R.string.hwt_cycle_saturday),getStr(R.string.hwt_cycle_sunday)},
			{"8A0423010000","8A0423020000","8A0423030000","8A0423040000","8A0423050000","8A0423060000","8A0423070000"}
	};

		//拖车设置
	ISettingItem item_0x8335=new SettingItem();//拖车侧边摄像机
	String[][] str_8335 = {{ getStr(R.string.close), getStr(R.string.open)}
			,{"83023500","83023501"}};

	ISettingItem item_0x8336=new SettingItem();//拖车长度指示器
	String[][] str_8336 = {{ getStr(R.string.close), getStr(R.string.open)}
			,{"83023600","83023601"}};
	ISettingItem item_0x8337=new SettingItem();//折刀警报
	String[][] str_8337 = {{ getStr(R.string.close), getStr(R.string.open)}
			,{"83023700","83023701"}};
	ISettingItem item_0x8338=new SettingItem();//后尾箱视图摄像头照明
	String[][] str_8338 = {{ getStr(R.string.close), getStr(R.string.open)}
			,{"83023800","83023801"}};

		private void initSetting() {
			int value = (Integer) mSharedPreferencesUtil.get("gm_src_flag", 0);
			changeSrc(value);
			item_find_light.setItemTitle(getStr(R.string.hw_gm_find_light));
			item_find_light.setItemDialogStr( find_light);

			item_lock_light_delay.setItemTitle(getStr(R.string.hw_gm_lock_light_delay));
			item_lock_light_delay.setItemDialogStr( lock_light_delay);

			item_avoid_auto_lock.setItemTitle(getStr(R.string.hw_gm_avoid_auto_lock));
			item_avoid_auto_lock.setItemDialogStr( avoid_auto_lock);
			item_avoid_auto_lock.setItemIndex(0);
			item_start_auto_lock.setItemTitle(getStr(R.string.hw_gm_start_auto_lock));
			item_start_auto_lock.setItemDialogStr( start_auto_lock);

			item_park_auto_unlock.setItemTitle(getStr(R.string.hw_gm_park_auto_unlock));
			item_park_auto_unlock.setItemDialogStr( park_auto_unlock);

			item_delay_lock.setItemTitle(getStr(R.string.hw_gm_delay_lock));
			item_delay_lock.setItemDialogStr(  delay_lock);

			item_tele_unlock_fback.setItemTitle(getStr(R.string.hw_gm_tele_unlock_fback_lamp));
			item_tele_unlock_fback.setItemDialogStr( tele_unlock_fback);

			item_tele_lock_fback.setItemTitle(getStr(R.string.hw_gm_tele_lock_fback_lamp));
			item_tele_lock_fback.setItemDialogStr( tele_lock_fback);

			item_tele_unlock.setItemTitle(getStr(R.string.hw_gm_tele_unlock));
			item_tele_unlock.setItemDialogStr( tele_unlock);

			item_bc_auto_wiper.setItemTitle(getStr(R.string.hw_gm_bc_auto_wiper));
			item_bc_auto_wiper.setItemDialogStr( bc_auto_wiper);

			item_elec_relock_door.setItemTitle(getStr(R.string.hw_gm_elec_relock_door));
			item_elec_relock_door.setItemDialogStr( elec_relock_door);

			item_elec_boot_car.setItemTitle(getStr(R.string.hw_gm_elec_boot_car));
			item_elec_boot_car.setItemDialogStr( elec_boot_car);

			item_0x0601.setItemTitle(getStr(R.string.str_car_body_control_identification));
			item_0x0601.setItemDialogStr( itemDialogStr_0x6001);
			item_0x0601.setItemType(MyContants.SETTING_NO_DIALOG);

			item_elc_unlock.setItemTitle(getStr(R.string.hw_gm_elc_unlock));
			item_elc_unlock.setItemDialogStr( elc_unlock);

			item_warn_key.setItemTitle(getStr(R.string.hw_gm_warn_key));
			item_warn_key.setItemDialogStr( warn_key);

			item_driver_personal_set.setItemTitle(getStr(R.string.hw_gm_driver_personal_set));
			item_driver_personal_set.setItemDialogStr(  driver_personal_set);

			item_auto_unlock_door.setItemTitle(getStr(R.string.hw_gm_auto_lock_loockdoor));
			item_auto_unlock_door.setItemDialogStr(  auto_unlock_door);

			item_hw_bc_mirror_auto_assist.setItemTitle(getStr(R.string.hw_gm_bc_mirror_auto_assist));
			item_hw_bc_mirror_auto_assist.setItemDialogStr(  bc_mirror_auto_assist);

			item_drive_chiar_auto_bk.setItemTitle(getStr(R.string.hw_gm_drive_chiar_auto_bk));
			item_drive_chiar_auto_bk.setItemDialogStr(  drive_chiar_auto_bk);

			item_driver_key_auto_check.setItemTitle(getStr(R.string.hw_gm_driver_key_auto_check));
			item_driver_key_auto_check.setItemDialogStr(  driver_key_auto_check);

			item_blind_warn_sys.setItemTitle(getStr(R.string.hw_gm_blind_warn_sys));
			item_blind_warn_sys.setItemDialogStr(  blind_warn_sys);

			item_elc_lev_lock.setItemTitle(getStr(R.string.hw_gm_elc_lev_lock));
			item_elc_lev_lock.setItemDialogStr(  elc_lev_lock);

			item_auto_avoid_crash.setItemTitle(getStr(R.string.hw_gm_auto_avoid_crash));
			item_auto_avoid_crash.setItemDialogStr(  auto_avoid_crash);

			item_car_status.setItemTitle(getStr(R.string.hw_gm_car_status));
			item_car_status.setItemDialogStr(  car_status);

			item_rash_check_sys.setItemTitle(getStr(R.string.str_collision_detection_system));
			item_rash_check_sys.setItemDialogStr(rash_check_sys);

			item_auto_wiper.setItemTitle(getStr(R.string.hw_gm_auto_wiper));
			item_auto_wiper.setItemDialogStr(  auto_wiper);

			item_tele_win_ctrl.setItemTitle(getStr(R.string.hw_gm_tele_win_ctrl));
			item_tele_win_ctrl.setItemDialogStr(  tele_win_ctrl);

			item_remote_skylight_operation.setItemTitle(getStr(R.string.str_remote_skylight_operation));
			item_remote_skylight_operation.setItemDialogStr(remote_skylight_operation);

			item_remote_leave_vehicle_warning.setItemTitle(getStr(R.string.str_remote_leave_vehicle_warning));
			item_remote_leave_vehicle_warning.setItemDialogStr(remote_leave_vehicle_warning);

			item_ramp_sys.setItemTitle(getStr(R.string.hw_gm_ramp_sys));
			item_ramp_sys.setItemDialogStr(  ramp_sys);

			item_adapt_cru_boot.setItemTitle(getStr(R.string.hw_gm_adapt_cru_boot));
			item_adapt_cru_boot.setItemDialogStr(   adapt_cru_boot);

			item_rear_tips.setItemTitle(getStr(R.string.hw_gm_rear_tips));
			item_rear_tips.setItemDialogStr(   rear_tips);

			item_rash_check_tips.setItemTitle(getStr(R.string.hw_gm_crash_check_tips));
			item_rash_check_tips.setItemDialogStr(   rash_check_tips);

			item_front_person_check.setItemTitle(getStr(R.string.hw_gm_front_person_check));
			item_front_person_check.setItemDialogStr(   front_person_check);

			item_rear_car_pass_warn.setItemTitle(getStr(R.string.hw_gm_rear_car_pass_warn));
			item_rear_car_pass_warn.setItemDialogStr(   rear_car_pass_warn);

			item_car_line_change.setItemTitle(getStr(R.string.hw_gm_car_line_change));
			item_car_line_change.setItemDialogStr(   car_line_change);

			item_common_rem_pos.setItemTitle(getStr(R.string.hw_gm_common_rem_pos));
			item_common_rem_pos.setItemDialogStr(common_rem_pos);

			item_conv_off_car.setItemTitle(getStr(R.string.hw_gm_conv_off_car));
			item_conv_off_car.setItemDialogStr(conv_off_car);

			item_bk_mirror_auto_lean.setItemTitle(getStr(R.string.hw_gm_bk_mirror_auto_lean));
			item_bk_mirror_auto_lean.setItemDialogStr(bk_mirror_auto_lean);

			item_mirror_auto_fold.setItemTitle(getStr(R.string.hw_gm_mirror_auto_fold));
			item_mirror_auto_fold.setItemDialogStr(mirror_auto_fold);

			item_car_auto_keep.setItemTitle(getStr(R.string.hw_gm_car_auto_keep));
			item_car_auto_keep.setItemDialogStr(car_auto_keep);

			item_sport_turn.setItemTitle(getStr(R.string.hw_gm_sport_turn));
			item_sport_turn.setItemDialogStr(sport_turn);

			item_adapt_front_light.setItemTitle(getStr(R.string.hw_gm_adapt_front_light));
			item_adapt_front_light.setItemDialogStr(adapt_front_light);

			item_0x835F.setItemTitle(getStr(R.string.RH_AutoParkSetting));
			item_0x835F.setItemDialogStr(ItemDialogStr_0x835F);

			item_language.setItemTitle(getStr(R.string.hw_gm_private_language));
			item_language.setItemDialogStr(language);

			item_reset.setItemTitle(getStr(R.string.hw_gm_private_reset));
			item_reset.setItemDialogStr(reset);
			item_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

			itemSWButtonsType.setItemTitle(getStr(R.string.steering_wheel_buttons_type));
			itemSWButtonsType.setItemDialogStr(strSWC);
			int mSWButtonValue = (Integer) mSharedPreferencesUtil.get("gm_swbutton_flag",0);
			itemSWButtonsType.setItemIndex(mSWButtonValue);

			item_original_panel_status.setItemTitle(getStr(R.string.str_original_panel_status));
			item_original_panel_status.setItemDialogStr(strPanelStatus);

			itemRadarSwitch.setItemTitle(getStr(R.string.radar_switch));
			itemRadarSwitch.setItemDialogStr(strRadarSwitch);

			item_auto_wind_level.setItemTitle(getStr(R.string.hw_gm_auto_wind_level));
			item_auto_wind_level.setItemDialogStr(auto_wind_level);

			item_air_sensor.setItemTitle(getStr(R.string.hw_gm_air_sensor));
			item_air_sensor.setItemDialogStr(air_sensor);

			item_air_zone_ctrl.setItemTitle(getStr(R.string.hw_gm_air_zone_ctrl));
			item_air_zone_ctrl.setItemDialogStr(air_zone_ctrl);

			item_rear_dis_fog.setItemTitle(getStr(R.string.hw_gm_rear_dis_fog));
			item_rear_dis_fog.setItemDialogStr(rear_dis_fog);

			item_front_dis_fog.setItemTitle(getStr(R.string.hw_gm_front_dis_fog));
			item_front_dis_fog.setItemDialogStr(front_dis_fog);

			item_tele_boot_chair.setItemTitle(getStr(R.string.hw_gm_tele_boot_chair));
			item_tele_boot_chair.setItemDialogStr(tele_boot_chair);

			item_air_boot_mode.setItemTitle(getStr(R.string.hw_gm_air_boot_mode));
			item_air_boot_mode.setItemDialogStr(air_boot_mode);

			item_auto_seat_heat.setItemTitle(getStr(R.string.hw_gm_auto_seat_heat));
			item_auto_seat_heat.setItemDialogStr(auto_seat_heat);

			item_8241.setItemTitle(getStr(R.string.hw_gm_remote_start_chair_heat));
			item_8241.setItemDialogStr(str_8241);

			item_8209.setItemTitle(getStr(R.string.str_pollution_control));
			item_8209.setItemDialogStr(str_8209);

			item_820A.setItemTitle(getStr(R.string.str_automatic_seat_blower));
			item_820A.setItemDialogStr(str_820A);

			item_820B.setItemTitle(getStr(R.string.str_air_purifier));
			item_820B.setItemDialogStr(str_820B);

			item_820C.setItemTitle(getStr(R.string.str_elevated_idle));
			item_820C.setItemDialogStr(str_820C);

			item_8241.setItemTitle(getStr(R.string.hw_gm_remote_start_chair_heat));
			item_8241.setItemDialogStr(str_8241);

			item_8242.setItemTitle(getStr(R.string.hw_gm_remote_start_chair_wind));
			item_8242.setItemDialogStr(str_8242);

			item_8245.setItemTitle(getStr(R.string.str_automatic_seat_heating));
			item_8245.setItemDialogStr(str_8245);

			item_8246.setItemTitle(getStr(R.string.str_remote_automatic_seat_blower));
			item_8246.setItemDialogStr(str_8246);

			item_remote_start_chair_wind.setItemTitle(getStr(R.string.hw_gm_remote_start_chair_wind));
			item_remote_start_chair_wind.setItemDialogStr(remote_start_chair_wind);

			item_remote_air_start.setItemTitle(getStr(R.string.hw_gm_remote_air_start));
			item_remote_air_start.setItemDialogStr(remote_air_start);

			item_rear_air_start.setItemTitle(getStr(R.string.hw_gm_rear_air_start));
			item_rear_air_start.setItemDialogStr(rear_air_start);

			if(item_warn_sound==null) {
				item_warn_sound=new SettingItem();
				item_warn_sound.setItemDialogObject(sound_obj);
				item_warn_sound.setItemTitleRid(R.string.hw_gm_warn_sound_level);
				item_warn_sound.setItemTitle(getStr(R.string.hw_gm_warn_sound_level));
				item_warn_sound.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
				item_warn_sound.setShowValue("0");
			}

			itemAtmosLamp.setItemTitle(getStr(R.string.AmbientLightColor));
			itemAtmosLamp.setItemDialogStr(strAtmosLamp);

			item_8310.setItemTitle(getStr(R.string.str_left_right_hand_traffic));
			item_8310.setItemDialogStr(str_8310);

			item_8311.setItemTitle(getStr(R.string.str_auto_high_beam_assist));
			item_8311.setItemDialogStr(str_8311);

			item_8328.setItemTitle(getStr(R.string.str_car_seat_memory));
			item_8328.setItemDialogStr(str_8328);

			item_8329.setItemTitle(getStr(R.string.str_get_off_seat_memory));
			item_8329.setItemDialogStr(str_8329);

			item_8330.setItemTitle(getStr(R.string.str_positioning_charging));
			item_8330.setItemDialogStr(str_8330);

			item_8331.setItemTitle(getStr(R.string.str_gun_pull_alarm));
			item_8331.setItemDialogStr(str_8331);

			item_8332.setItemTitle(getStr(R.string.str_power_loss_alert));
			item_8332.setItemDialogStr(str_8332);

			item_8333.setItemTitle(getStr(R.string.str_audible_charging_system));
			item_8333.setItemDialogStr(str_8333);

			item_8334.setItemTitle(getStr(R.string.str_auxiliary_engine_heating));
			item_8334.setItemDialogStr(str_8334);

			item_835E.setItemTitle(getStr(R.string.str_get_off_seat_memory));
			item_835E.setItemDialogStr(str_835E);

			itemChargingLimit.setItemTitle(getStr(R.string.charging_limit));
			itemChargingLimit.setItemDialogStr(strChargingLimit);

			itemPowerSystem.setItemTitle(getStr(R.string.power_system_set));
			itemPowerSystem.setItemDialogStr(strPowerSystem);

			itemFourTyreDrive.setItemTitle(getStr(R.string.four_tyre_drive));
			itemFourTyreDrive.setItemDialogStr(strFourTyreDrive);

			itemSportBackLight.setItemTitle(getStr(R.string.sport_mode_backlight));
			itemSportBackLight.setItemDialogStr(strSportBackLight);

			int time_sync_flag=Settings.System.getInt(CanApp.GetInstance().getContentResolver(),key_raise_gm_time_flag,0);
			item_time_sync.setItemTitle(getStr(R.string.time_sync));
			item_time_sync.setItemDialogStr(str_time_sync);
			item_time_sync.setItemIndex(time_sync_flag);

			item_cd_src.setItemTitle(getStr(R.string.car_audio_source));
			item_cd_src.setItemDialogStr(str_cd_src);

			item_trip_clear.setItemTitle(getStr(R.string.clear));
			item_trip_clear.setItemDialogStr(str_trip_clear);

			item_eq.setItemTitle(getStr(R.string.Peugeot_EQSetting));
			item_eq.setItemDialogStr(str_eq);

			settingList_one.clear();
			settingList_two.clear();
			settingList_air.clear();
			settingList_time.clear();

			settingList_one=addToSettingItem(settingList_one, item_find_light);
			settingList_one=addToSettingItem(settingList_one, item_lock_light_delay);
			settingList_one=addToSettingItem(settingList_one, item_avoid_auto_lock);
			settingList_one=addToSettingItem(settingList_one, item_start_auto_lock);
			settingList_one=addToSettingItem(settingList_one, item_park_auto_unlock);
			if(item_avoid_auto_lock.getItemIndex()==0x00) {
				settingList_one=addToSettingItem(settingList_one, item_delay_lock);
			}
			settingList_one=addToSettingItem(settingList_one, item_tele_unlock_fback);
			settingList_one=addToSettingItem(settingList_one, item_tele_lock_fback);
			settingList_one=addToSettingItem(settingList_one, item_tele_unlock);
			settingList_one=addToSettingItem(settingList_one, item_bc_auto_wiper);
			settingList_one=addToSettingItem(settingList_one, item_elec_relock_door);
			settingList_one=addToSettingItem(settingList_one, item_elec_boot_car);
			settingList_one=addToSettingItem(settingList_one, item_0x0601);
			settingList_one=addToSettingItem(settingList_one, item_elc_unlock);
			settingList_one=addToSettingItem(settingList_one, item_warn_key);
			settingList_one=addToSettingItem(settingList_one, item_driver_personal_set);
			settingList_one=addToSettingItem(settingList_one, item_auto_unlock_door);
			settingList_one=addToSettingItem(settingList_one, item_hw_bc_mirror_auto_assist);
			settingList_one=addToSettingItem(settingList_one, item_drive_chiar_auto_bk);
			settingList_one=addToSettingItem(settingList_one, item_driver_key_auto_check);

			settingList_two=addToSettingItem(settingList_two, item_blind_warn_sys);
			settingList_two=addToSettingItem(settingList_two, item_elc_lev_lock);
			settingList_two=addToSettingItem(settingList_two, item_auto_avoid_crash);
			settingList_two=addToSettingItem(settingList_two, item_car_status);
			settingList_two=addToSettingItem(settingList_two, item_rash_check_sys);
			settingList_two=addToSettingItem(settingList_two, item_auto_wiper);
			settingList_two=addToSettingItem(settingList_two, item_tele_win_ctrl);
			settingList_two=addToSettingItem(settingList_two, item_ramp_sys);
			settingList_two=addToSettingItem(settingList_two, item_adapt_cru_boot);
			settingList_two=addToSettingItem(settingList_two, item_rear_tips);

			settingList_two=addToSettingItem(settingList_two, item_rash_check_tips);
			settingList_two=addToSettingItem(settingList_two, item_front_person_check);

			settingList_two=addToSettingItem(settingList_two, item_rear_car_pass_warn);
			settingList_two=addToSettingItem(settingList_two, item_car_line_change);
			settingList_two=addToSettingItem(settingList_two, item_common_rem_pos);
			settingList_two=addToSettingItem(settingList_two, item_conv_off_car);
			settingList_two=addToSettingItem(settingList_two, item_bk_mirror_auto_lean);
			settingList_two=addToSettingItem(settingList_two, item_mirror_auto_fold);
			settingList_two=addToSettingItem(settingList_two, item_car_auto_keep);
			settingList_two=addToSettingItem(settingList_two, item_sport_turn);
			settingList_two=addToSettingItem(settingList_two, item_adapt_front_light);
			settingList_two=addToSettingItem(settingList_two, item_0x835F);
			settingList_two=addToSettingItem(settingList_two, item_warn_sound);
			settingList_two=addToSettingItem(settingList_two, item_language);
			settingList_two=addToSettingItem(settingList_two, item_reset);
			settingList_two=addToSettingItem(settingList_two, itemSWButtonsType);
			settingList_two=addToSettingItem(settingList_two, item_original_panel_status);
			settingList_two=addToSettingItem(settingList_two, itemRadarSwitch);

			//仅GL8-艾维亚
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_GL8_Avera){
				settingList_two=addToSettingItem(settingList_two, itemAtmosLamp);
			}

			//仅20款畅巡
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20MENLO
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_21MENLO_HI
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_21MENLO_LO){
				settingList_two=addToSettingItem(settingList_two, itemChargingLimit);
			}



			//欧宝
			settingList_two=addToSettingItem(settingList_two, itemPowerSystem);
			settingList_two=addToSettingItem(settingList_two, itemFourTyreDrive);
			settingList_two=addToSettingItem(settingList_two, itemSportBackLight);

			settingList_two=addToSettingItem(settingList_two, item_8310);
			settingList_two=addToSettingItem(settingList_two, item_8311);
			settingList_two=addToSettingItem(settingList_two, item_8328);
			settingList_two=addToSettingItem(settingList_two, item_8329);

			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_19WEILAN6_EV){
				settingList_two=addToSettingItem(settingList_two, item_8330);
				settingList_two=addToSettingItem(settingList_two, item_8331);
				settingList_two=addToSettingItem(settingList_two, item_8332);
				settingList_two=addToSettingItem(settingList_two, item_8333);
				settingList_two=addToSettingItem(settingList_two, item_8334);
			}

			settingList_two=addToSettingItem(settingList_two, item_835E);

			settingList_air=addToSettingItem(settingList_air, item_auto_wind_level);
			settingList_air=addToSettingItem(settingList_air, item_air_sensor);
			settingList_air=addToSettingItem(settingList_air, item_air_zone_ctrl);
			settingList_air=addToSettingItem(settingList_air, item_rear_dis_fog);
			settingList_air=addToSettingItem(settingList_air, item_front_dis_fog);
			settingList_air=addToSettingItem(settingList_air, item_tele_boot_chair);
			settingList_air=addToSettingItem(settingList_air, item_air_boot_mode);
			settingList_air = addToSettingItem(settingList_air, item_auto_seat_heat);

			settingList_air = addToSettingItem(settingList_air, item_820A);
			settingList_air = addToSettingItem(settingList_air, item_8241);
			settingList_air = addToSettingItem(settingList_air, item_8242);
			settingList_air = addToSettingItem(settingList_air, item_8245);
			settingList_air = addToSettingItem(settingList_air, item_8246);
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_ENVISION||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20ENVISION){
				settingList_two=addToSettingItem(settingList_two, item_remote_skylight_operation);
				settingList_two=addToSettingItem(settingList_two, item_remote_leave_vehicle_warning);
				settingList_air=addToSettingItem(settingList_air, item_8209);
				settingList_air=addToSettingItem(settingList_air, item_820B);
			}
			settingList_air=addToSettingItem(settingList_air, item_820C);
			settingList_time = addToSettingItem(settingList_time,item_time_sync);

			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_OPEL_ANDRA_ASTRA) {
				settingList_three = addToSettingItem(settingList_three, item_cd_src);
				settingList_three = addToSettingItem(settingList_three, item_trip_clear);
			}
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_GL8
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_LO
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_HI
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_GL8_Avera
					|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_ORLANDO_LO
					|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_ORLANDO_HI
					|| CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_Opel_AstraJ
					|| CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_Opel_Insignia
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_P24
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_AstraK
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_19WEILAN6_EV
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_13_16_MOKKA) {
			}
			if (CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_GM_19WEILAN6_EV){
				settingList_two=addToSettingItem(settingList_two, itemChargingLimit);


			}
			settingList_air=addToSettingItem(settingList_air, item_remote_start_chair_wind);
			settingList_air=addToSettingItem(settingList_air, item_remote_air_start);
			settingList_air=addToSettingItem(settingList_air, item_rear_air_start);

			menuSetting_one.setMenuTitle(getStr(R.string.hw_bk_setting_one));
			menuSetting_one.setSettingItem(settingList_one);

			menuSetting_two.setMenuTitle(getStr(R.string.hw_bk_setting_two));
			menuSetting_two.setSettingItem(settingList_two);

			menuSetting_air.setMenuTitle(getStr(R.string.hw_gm_air_set));
			menuSetting_air.setSettingItem(settingList_air);

			menuSetting_air.setMenuTitle(getStr(R.string.hw_gm_air_set));
			menuSetting_air.setSettingItem(settingList_air);

			menuSetting_time.setMenuTitle(getStr(R.string.time_sync));
			menuSetting_time.setSettingItem(settingList_time);

			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_OPEL_ANDRA_ASTRA){
				menuSetting_three.setMenuTitle(getStr(R.string.raise_hd_set_three));
				menuSetting_three.setSettingItem(settingList_three);
			}

			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_HUMMER_H2){
				settingList_two=addToSettingItem(settingList_two, item_eq);
			}

			item_0x8335.setItemTitle(getStr(R.string.str_trailer_side_camera));
			item_0x8335.setItemDialogStr(str_8335);

			item_0x8336.setItemTitle(getStr(R.string.str_trailer_length_indicator));
			item_0x8336.setItemDialogStr(str_8336);

			item_0x8337.setItemTitle(getStr(R.string.str_fold_knife_alarm));
			item_0x8337.setItemDialogStr(str_8337);

			item_0x8338.setItemTitle(getStr(R.string.str_rear_trunk_camera_ill));
			item_0x8338.setItemDialogStr(str_8338);

			settingList_trailer=addToSettingItem(settingList_trailer,item_0x8335);
			settingList_trailer=addToSettingItem(settingList_trailer,item_0x8336);
			settingList_trailer=addToSettingItem(settingList_trailer,item_0x8337);
			settingList_trailer=addToSettingItem(settingList_trailer,item_0x8338);

			menuSetting_trailer.setSettingItem(settingList_trailer);
			menuSetting_trailer.setMenuTitle(getStr(R.string.hw_haval_pull_car));
			allMenu=addToMenu(allMenu, menuSetting_trailer);
			allMenu=addToMenu(allMenu, menuSetting_one);
			allMenu=addToMenu(allMenu, menuSetting_two);
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_OPEL_ANDRA_ASTRA) {
				allMenu = addToMenu(allMenu, menuSetting_three);
			}
			allMenu=addToMenu(allMenu, menuSetting_air);
			allMenu=addToMenu(allMenu, menuSetting_time);

			item_8A01.setItemTitle(getStr(R.string.charging_limit));
			item_8A01.setItemDialogStr(str_8A01);

			set_charge=addToSettingItem(set_charge,item_8A01);

			item_8A02.setItemTitle(getStr(R.string.str_charging_target_quantity));
			item_8A02.setItemDialogStr(str_8A02);

			set_charge=addToSettingItem(set_charge,item_8A02);

			item_8A03.setItemTitle(getStr(R.string.reservation_charging));
			item_8A03.setItemDialogStr(str_8A03);
			set_charge=addToSettingItem(set_charge,item_8A03);

			item_8A04_hour.setItemTitle(getStr(R.string.hwt_begin_hour));
			item_8A04_hour.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
			item_8A04_hour.setShowValue(""+start_hour);

			set_charge=addToSettingItem(set_charge,item_8A04_hour);

			item_8A04_min.setItemTitle(getStr(R.string.hwt_begin_min));
			item_8A04_min.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
			item_8A04_min.setShowValue(""+start_min);

			set_charge=addToSettingItem(set_charge,item_8A04_min);

			item_8A05_hour.setItemTitle(getStr(R.string.hwt_end_hour));
			item_8A05_hour.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
			item_8A05_hour.setShowValue(""+end_hour);
			set_charge=addToSettingItem(set_charge,item_8A05_hour);

			item_8A05_min.setItemTitle(getStr(R.string.hwt_end_min));
			item_8A05_min.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
			item_8A05_min.setShowValue(""+end_min);
			set_charge=addToSettingItem(set_charge,item_8A05_min);

			item_8A06.setItemTitle(getStr(R.string.str_charge_target_power));
			item_8A06.setItemDialogStr(str_8A06);
			set_charge=addToSettingItem(set_charge,item_8A06);

			item_8A11.setItemTitle(getStr(R.string.str_plug_play));
			item_8A11.setItemDialogStr(str_8A11);
			set_charge=addToSettingItem(set_charge,item_8A11);

			item_8A12.setItemTitle(getStr(R.string.str_plug_play)+"-"+getStr(R.string.charging_limit));
			item_8A12.setItemDialogStr(str_8A12);
			set_charge=addToSettingItem(set_charge,item_8A12);

			menu_charge.setMenuTitle(getStr(R.string.hw_jh_str_charge_set));
			menu_charge.setSettingItem(set_charge);
			allMenu=addToMenu(allMenu,menu_charge);

			item_8A13.setItemTitle(getStr(R.string.str_delay_charge));
			item_8A13.setItemDialogStr(str_8A13);
			set_delay_charge=addToSettingItem(set_delay_charge,item_8A13);

			item_8A14.setItemTitle(getStr(R.string.charging_limit));
			item_8A14.setItemDialogStr(str_8A14);
			set_delay_charge=addToSettingItem(set_delay_charge,item_8A14);

			item_8A15.setItemTitle(getStr(R.string.str_departure_time));
			item_8A15.setItemDialogStr(str_8A15);
			set_delay_charge=addToSettingItem(set_delay_charge,item_8A15);


			item_8A16.setItemTitle(getStr(R.string.str_effective_home));
			item_8A16.setItemDialogStr(str_8A16);
			set_delay_charge=addToSettingItem(set_delay_charge,item_8A16);

			item_8A17.setItemTitle(getStr(R.string.kia_po_setting)+getStr(R.string.str_set_location));
			item_8A17.setItemDialogStr(str_8A17);
			set_delay_charge=addToSettingItem(set_delay_charge,item_8A17);

			item_8A18.setItemTitle(getStr(R.string.update)+getStr(R.string.str_set_location));
			item_8A18.setItemDialogStr(str_8A18);
			set_delay_charge=addToSettingItem(set_delay_charge,item_8A18);

			item_8A19.setItemTitle(getStr(R.string.str_remove)+getStr(R.string.str_set_location));
			item_8A19.setItemDialogStr(str_8A19);
			set_delay_charge=addToSettingItem(set_delay_charge,item_8A19);



			menu_delay_charge.setMenuTitle(getStr(R.string.str_delay_charge));
			menu_delay_charge.setSettingItem(set_delay_charge);
			allMenu=addToMenu(allMenu,menu_delay_charge);

			item_8A1A.setItemTitle(getStr(R.string.str_save_meney_charge));
			item_8A1A.setItemDialogStr(str_8A1A);
			set_save_charge=addToSettingItem(set_save_charge,item_8A1A);

			item_8A1B.setItemTitle(getStr(R.string.charging_limit));
			item_8A1B.setItemDialogStr(str_8A1B);
			set_save_charge=addToSettingItem(set_save_charge,item_8A1B);

			item_8A1C.setItemTitle(getStr(R.string.str_departure_time));
			item_8A1C.setItemDialogStr(str_8A1C);
			set_save_charge=addToSettingItem(set_save_charge,item_8A1C);

//			item_8A1C.setItemTitle(getStr(R.string.str_departure_time));
//			item_8A1C.setItemDialogStr(str_8A1C);
//			set_save_charge=addToSettingItem(set_save_charge,item_8A1C);

			item_8A1E.setItemTitle(getStr(R.string.str_effective_home));
			item_8A1E.setItemDialogStr(str_8A1E);
			set_save_charge=addToSettingItem(set_save_charge,item_8A1E);

			item_8A1F.setItemTitle(getStr(R.string.kia_po_setting)+getStr(R.string.str_set_location));
			item_8A1F.setItemDialogStr(str_8A1F);
			set_save_charge=addToSettingItem(set_save_charge,item_8A1F);

			item_8A20.setItemTitle(getStr(R.string.update)+getStr(R.string.str_set_location));
			item_8A20.setItemDialogStr(str_8A20);
			set_save_charge=addToSettingItem(set_save_charge,item_8A20);

			item_8A21.setItemTitle(getStr(R.string.str_remove)+getStr(R.string.str_set_location));
			item_8A21.setItemDialogStr(str_8A21);
			set_save_charge=addToSettingItem(set_save_charge,item_8A21);

			item_8A22.setItemTitle(getStr(R.string.str_temp_it));
			item_8A22.setItemDialogStr(str_8A22);
			set_save_charge=addToSettingItem(set_save_charge,item_8A22);


			item_8A23.setItemTitle(getStr(R.string.str_temp_it)+"-"+getStr(R.string.str_departure_time));
			item_8A23.setItemDialogStr(str_8A23);
			set_save_charge=addToSettingItem(set_save_charge,item_8A23);


			menu_save_charge.setMenuTitle(getStr(R.string.str_save_meney_charge));
			menu_save_charge.setSettingItem(set_save_charge);
			allMenu=addToMenu(allMenu,menu_save_charge);

		}

	private int start_hour=0;
	private int start_min=0;
	private int end_hour=0;
	private int end_min=0;
	private String key_raise_gm_time_flag="key_raise_gm_time_flag";


	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if(iSettingItem.getItemTitle().equals(getStr(R.string.steering_wheel_buttons_type))){
			itemSWButtonsType.setItemIndex(which);
			mSharedPreferencesUtil.put("gm_swbutton_flag", which);
		}else if(iSettingItem.getItemTitle().equals(getStr(R.string.time_sync))){
			item_time_sync.setItemIndex(which);
			Settings.System.putInt(CanApp.GetInstance().getContentResolver(),key_raise_gm_time_flag,which);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.car_audio_source))){
			item_cd_src.setItemIndex(which);
			mSharedPreferencesUtil.put("gm_src_flag", which+1);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.clear))){
			item_trip_clear.setItemIndex(which);
		}
		if(iSettingItem.getItemTitle().equals(getStr(R.string.radar_switch))){
			itemRadarSwitch.setItemIndex(which);
		}
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_collision_detection_system))){
			iSettingItem.setItemIndex(which);
		}
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_original_panel_status))){
			iSettingItem.setItemIndex(which);
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
	}
	@Override
	public void AccOffOnStatus(int AccOn) {
		super.AccOffOnStatus(AccOn);
		if (AccOn == 1) {
			int value = (Integer) mSharedPreferencesUtil.get("gm_src_flag", 0);
			changeSrc(value);

			changeSWButton();
		}
	}

	private void changeSWButton(){
		int mSWButtonValue = (Integer) mSharedPreferencesUtil.get("gm_swbutton_flag",0);
		switch (mSWButtonValue) {
			case 0:
				sendStringCmd("83028100");
				break;
			case 1:
				sendStringCmd("83028101");
				break;
			case 2:
				sendStringCmd("83028102");
				break;
			case 3:
				sendStringCmd("83028103");
				break;
			case 4:
				sendStringCmd("83028104");
				break;
			case 5:
				sendStringCmd("83028105");
				break;
		}
	}

	/**
	 * 0 :关闭原车源。 1：播放原车源。
	 *
	 * @param index
	 */
	private void changeSrc(int index) {
		// TODO Auto-generated method stub
		byte[] pData = new byte[3];
		pData[0] = (byte) 0xC5;
		pData[1] = (byte) 0x01;
		pData[2] = (byte) index;
		sendCmdToCan(pData, pData.length);
	}
	@Override
		public void callBackSetClickLeft(ISettingItem iSettingItem) {
			// TODO Auto-generated method stub
			super.callBackSetClickLeft(iSettingItem);
			int showValue=0;
			byte[] cmdArr=new byte[3];
			cmdArr[0]=(byte) 0x88;
			cmdArr[1]=0x01;
			cmdArr[2]=0x00;
			if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_warn_sound_level))) {

				 showValue=Integer.parseInt(item_warn_sound.getShowValue());
				 showValue=showValue-1;
				 if(showValue<=0) {
					 showValue=0;
				 }
				 cmdArr[2]=(byte) showValue;
				  item_warn_sound.setShowValue(""+showValue);
			}
			sendCmdToCan(cmdArr, cmdArr.length);
			cmdArr=null;


		if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_begin_hour))){
			if (start_hour>0){
				start_hour--;
				iSettingItem.setShowValue((start_hour)+"");
				sendStartTime(start_hour,start_min);
			}
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_begin_min))){
			if (start_min>0){
				start_min--;
				iSettingItem.setShowValue((start_min)+"");
				sendStartTime(start_hour,start_min);
			}

		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_min))){
			if (end_hour>0){
				end_hour--;
				iSettingItem.setShowValue((end_hour)+"");
				sendEndTime(end_hour,end_min);
			}

		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_hour))){
			if (end_min>0){
				end_min--;
				iSettingItem.setShowValue((end_min)+"");
				sendEndTime(end_hour,end_min);
			}

		}

			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}

		@Override
		public void callBackSetClickRight(ISettingItem iSettingItem) {
			// TODO Auto-generated method stub
			super.callBackSetClickRight(iSettingItem);
			int showValue=0;
			byte[] cmdArr=new byte[3];
			cmdArr[0]=(byte) 0x88;
			cmdArr[1]=0x01;
			cmdArr[2]=0x00;
			if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_warn_sound_level))) {
				 showValue=Integer.parseInt(item_warn_sound.getShowValue());
				 showValue=showValue+1;
				 if(showValue>=0x0F) {
					 showValue=0x0F;
				 }
							cmdArr[2]=(byte) (showValue );
							 item_warn_sound.setShowValue(""+(showValue));
			}

			sendCmdToCan(cmdArr, cmdArr.length);
			cmdArr=null;

			if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_begin_hour))){
				start_hour++;
				iSettingItem.setShowValue((start_hour)+"");
				sendStartTime(start_hour,start_min);
			}else if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_begin_min))){
				if (start_min<59){
					start_min++;
					iSettingItem.setShowValue((start_min)+"");
					sendStartTime(start_hour,start_min);
				}

			}else if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_min))){
				end_hour++;
				iSettingItem.setShowValue((end_hour)+"");
				sendEndTime(end_hour,end_min);
			}else if (iSettingItem.getItemTitle().equals(getStr(R.string.hwt_end_hour))){
				if (end_min<59){
					end_min++;
					iSettingItem.setShowValue((end_min)+"");
					sendEndTime(end_hour,end_min);
				}
			}

			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}

		private void sendStartTime(int hour,int min){
			byte[] timeArr=new byte[6];
			timeArr[0]=(byte) 0x8A;
			timeArr[1]=0x04;
			timeArr[2]=0x04;
			timeArr[3]=(byte)hour;
			timeArr[4]=(byte)min;
		}

	private void sendEndTime(int hour,int min){
		byte[] timeArr=new byte[6];
		timeArr[0]=(byte) 0x8A;
		timeArr[1]=0x04;
		timeArr[2]=0x05;
		timeArr[3]=(byte)hour;
		timeArr[4]=(byte)min;
	}

	@Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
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
                case R.id.camera_change: {
                }
                break;
            	/*
                case R.id.crtl_360_left:
                    sendStringCmd("83020A03");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("83020A04");
                    break;
                case R.id.crtl_360_vision_set:
                    sendStringCmd("83020A05");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("83020A02");
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("83020A01");
                    break;
                    */
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false);
					byte[] cmdChange = new byte[8];
					cmdChange[0] = (byte) 0x99;
					cmdChange[1] = 0x06;
					cmdChange[2] = 0x00;
					sendCmdToCan(cmdChange,cmdChange.length);
                    break;
                default:
                    break;
            }

            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON = 2;
    private final int INIT_BACKCAR_WARN = 3;
    private final int NO_WARN = 4;
	private final int LEFT_WARN = 5;
	private final int RIGHT_WARN = 6;
	private final int BOTH_WARN = 7;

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
			case INIT_BACKCAR_WARN:
				initBackcarWarn();
				break;
			case NO_WARN:
				btnLeftWarn.setVisibility(View.INVISIBLE);
				btnRightWarn.setVisibility(View.INVISIBLE);
//				mRadarVedioView.RefreshWithoutTimeout();
				break;
			case LEFT_WARN:
				btnLeftWarn.setVisibility(View.VISIBLE);
				btnRightWarn.setVisibility(View.INVISIBLE);
				if (mbackCarStatus == START) {
					mRadarVedioView.RefreshWithoutTimeout();
				}
				break;
			case RIGHT_WARN:
				btnLeftWarn.setVisibility(View.INVISIBLE);
				btnRightWarn.setVisibility(View.VISIBLE);
				if (mbackCarStatus == START) {
					mRadarVedioView.RefreshWithoutTimeout();
				}
				break;
			case BOTH_WARN:
				btnLeftWarn.setVisibility(View.VISIBLE);
				btnRightWarn.setVisibility(View.VISIBLE);
				if (mbackCarStatus == START) {
					mRadarVedioView.RefreshWithoutTimeout();
				}
				break;
        }
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;

	@Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ICarInfoItem item_temp = null;
    ICarInfoItem item_link_point = null;
    ICarInfoItem item_pwd = null;
    ICarInfoItem item_elec_oil_car;
    ICarInfoItem item_elec_car;
    ICarInfoItem item_battery_power_level;
    ICarInfoItem item_mada_dr_battery;
    ICarInfoItem item_mada_dr_wheel;
    ICarInfoItem item_engi_dr_wheel;
    ICarInfoItem item_battery_dr_mada;
    ICarInfoItem item_wheel_dr_mada;
    ICarInfoItem item_power_close;
    ICarInfoItem item_battery_power;
    ICarInfoItem item_engi_power;
    ICarInfoItem item_cycle_power;
    ICarInfoItem item_engi_dr_mada;
	ICarInfoItem item_battery_volume;

	ICarInfoItem itemTotalMile = new CarInfoItem();
	ICarInfoItem itemFuelConsumption100km = new CarInfoItem();
	ICarInfoItem itemCycleFuelConsumption = new CarInfoItem();
	ICarInfoItem itemPercentageMile = new CarInfoItem();
	ICarInfoItem itemPowerConsumption = new CarInfoItem();
	ICarInfoItem itemMileage = new CarInfoItem();
	ICarInfoItem itemPercentageMileTraveled = new CarInfoItem();
	ICarInfoItem itemFuelConsumption = new CarInfoItem();
	ICarInfoItem itemFuelMileage = new CarInfoItem();

	ICarInfoItem itemPercentageDriving = new CarInfoItem();
	ICarInfoItem itemPercentageAir = new CarInfoItem();
	ICarInfoItem itemPercentageOther = new CarInfoItem();
	ICarInfoItem itemPercentageElectricity = new CarInfoItem();

    private void ReadCarMsg(byte[] pData, int size) {

        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
            item_temp = new CarInfoItem();
            item_link_point = new CarInfoItem();
            item_pwd = new CarInfoItem();
            item_elec_oil_car = new CarInfoItem();
            item_battery_power_level = new CarInfoItem();
            item_mada_dr_battery = new CarInfoItem();
            item_mada_dr_wheel = new CarInfoItem();
            item_engi_dr_wheel = new CarInfoItem();
            item_battery_dr_mada = new CarInfoItem();
            item_wheel_dr_mada = new CarInfoItem();
            item_power_close = new CarInfoItem();
            item_battery_power = new CarInfoItem();
            item_engi_power = new CarInfoItem();
            item_cycle_power = new CarInfoItem();
            item_engi_dr_mada = new CarInfoItem();
			item_battery_volume = new CarInfoItem();
			item_elec_car = new CarInfoItem();
        }
        if (pData[0] == (byte) 0x41 && ExtAudioMuxer.ExtAudioAvailable) {
            mCanbusData.setLink_point(getASCIIStr(pData, size));
            Log.i(TAG, "link point " + mCanbusData.getLink_point());

            if (mCanbusData.getLink_point().length() > 0) {
                item_link_point.setTitle(getStr(R.string.hw_gm_link_point));
                item_link_point.setValue(mCanbusData.getLink_point());
                if (!myCarInfoList.contains(item_link_point)) {
                    myCarInfoList.add(item_link_point);
                }
            }
        } else if (pData[0] == (byte) 0x42 && ExtAudioMuxer.ExtAudioAvailable)
		{
            mCanbusData.setWireless_pwd(getASCIIStr(pData, size));
            Log.i(TAG, "link pwd " + mCanbusData.getWireless_pwd());

            if (mCanbusData.getWireless_pwd().length() > 0) {
                item_pwd.setTitle(getStr(R.string.hw_gm_link_pwd));
                item_pwd.setValue(mCanbusData.getWireless_pwd());
                if (!myCarInfoList.contains(item_pwd)) {
                    myCarInfoList.add(item_pwd);
                }
            }
        }

        if (pData[0] == (byte) 0x47) {
            item_elec_oil_car.setTitle(getStr(R.string.hw_gm_elec_oil_car));
            if (Util.getData(pData[2], 7, 7) == 0) {
                item_elec_oil_car.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_elec_oil_car.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_elec_oil_car)) {
                myCarInfoList.add(item_elec_oil_car);
            }

			item_elec_car.setTitle(getStr(R.string.str_pure_electric_vehicle));
			if (Util.getData(pData[2], 6, 6) == 0) {
				item_elec_car.setValue(getStr(R.string.hw_gm_no));
			} else {
				item_elec_car.setValue(getStr(R.string.hw_gm_has));
			}
			if (!myCarInfoList.contains(item_elec_car)) {
				myCarInfoList.add(item_elec_car);
			}

            item_battery_power_level.setTitle(getStr(R.string.hw_gm_battery_power_level));
            item_battery_power_level.setValue("" + Util.getData(pData[2], 0, 6) + getStr(R.string.hw_gm_ge));
            if (!myCarInfoList.contains(item_battery_power_level)) {
                myCarInfoList.add(item_battery_power_level);
            }

            item_mada_dr_battery.setTitle(getStr(R.string.hw_gm_mada_dr_battery));
            if (Util.getData(pData[3], 7, 7) == 0) {
                item_mada_dr_battery.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_mada_dr_battery.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_mada_dr_battery)) {
                myCarInfoList.add(item_mada_dr_battery);
            }

            item_mada_dr_wheel.setTitle(getStr(R.string.hw_gm_mada_dr_wheel));
            if (Util.getData(pData[3], 6, 6) == 0) {
                item_mada_dr_wheel.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_mada_dr_wheel.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_mada_dr_wheel)) {
                myCarInfoList.add(item_mada_dr_wheel);
            }

            item_engi_dr_mada.setTitle(getStr(R.string.hw_gm_engi_dr_mada));
            if (Util.getData(pData[3], 5, 5) == 0) {
                item_engi_dr_mada.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_engi_dr_mada.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_engi_dr_mada)) {
                myCarInfoList.add(item_engi_dr_mada);
            }

            item_engi_dr_wheel.setTitle(getStr(R.string.hw_gm_engi_dr_wheel));
            if (Util.getData(pData[3], 4, 4) == 0) {
                item_engi_dr_wheel.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_engi_dr_wheel.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_engi_dr_wheel)) {
                myCarInfoList.add(item_engi_dr_wheel);
            }

            item_battery_dr_mada.setTitle(getStr(R.string.hw_gm_battery_dr_mada));
            if (Util.getData(pData[3], 3, 3) == 0) {
                item_battery_dr_mada.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_battery_dr_mada.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_battery_dr_mada)) {
                myCarInfoList.add(item_battery_dr_mada);
            }

            item_wheel_dr_mada.setTitle(getStr(R.string.hw_gm_wheel_dr_mada));
            if (Util.getData(pData[3], 2, 2) == 0) {
                item_wheel_dr_mada.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_wheel_dr_mada.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_wheel_dr_mada)) {
                myCarInfoList.add(item_wheel_dr_mada);
            }
            item_power_close.setTitle(getStr(R.string.hw_gm_power_close));
            if (Util.getData(pData[4], 7, 7) == 0) {
                item_power_close.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_power_close.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_power_close)) {
                myCarInfoList.add(item_power_close);
            }
            item_battery_power.setTitle(getStr(R.string.hw_gm_battery_power));
            if (Util.getData(pData[4], 6, 6) == 0) {
                item_battery_power.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_battery_power.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_battery_power)) {
                myCarInfoList.add(item_battery_power);
            }

            item_engi_power.setTitle(getStr(R.string.hw_gm_engi_power));
            if (Util.getData(pData[4], 5, 5) == 0) {
                item_engi_power.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_engi_power.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_engi_power)) {
                myCarInfoList.add(item_engi_power);
            }

            item_cycle_power.setTitle(getStr(R.string.hw_gm_cycle_power));
            if (Util.getData(pData[4], 4, 4) == 0) {
                item_cycle_power.setValue(getStr(R.string.hw_gm_no));
            } else {
                item_cycle_power.setValue(getStr(R.string.hw_gm_has));
            }
            if (!myCarInfoList.contains(item_cycle_power)) {
                myCarInfoList.add(item_cycle_power);
            }

			item_battery_volume.setTitle(getStr(R.string.battery_volume));
			item_battery_volume.setValue(pData[5]+"%");
			if (!myCarInfoList.contains(item_battery_volume)
				&& (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20MENLO
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_21MENLO_HI
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_21MENLO_LO)) {
				//仅20款畅巡
				myCarInfoList.add(item_battery_volume);
			}

        }

		if( pData[0] == (byte) 0x50 ){
			if( pData[2] == (byte) 0x01 ){
				float totalMileValue = ((pData[3] & 0xff) * 256 + (pData[4] & 0xff)) * 0.1f;
				itemTotalMile.setTitle( getStr(R.string.raise_total_trip) );
				if ( totalMileValue == 0) {
					itemTotalMile.setValue(getStr(R.string.preservaton));
				} else {
					itemTotalMile.setValue(totalMileValue + getStr(R.string.km));
				}
				if (!myCarInfoList.contains(itemTotalMile)) {
					myCarInfoList.add(itemTotalMile);
				}

				float fuelConsumption100kmValue = ((pData[5] & 0xff) * 256 + (pData[6] & 0xff)) * 0.1f;
				itemFuelConsumption100km.setTitle( getStr(R.string.fuel_per_100km) );
				if ( fuelConsumption100kmValue == 0) {
					itemFuelConsumption100km.setValue(getStr(R.string.preservaton));
				} else {
					itemFuelConsumption100km.setValue( fuelConsumption100kmValue + getStr(R.string.km) );
				}
				if (!myCarInfoList.contains(itemFuelConsumption100km)) {
					myCarInfoList.add(itemFuelConsumption100km);
				}

				float cycle100kmValue = ((pData[7] & 0xff) * 256 + (pData[8] & 0xff)) * 0.1f;
				itemCycleFuelConsumption.setTitle( getStr(R.string.str_cycle_100_fuel));
				if ( cycle100kmValue == 0) {
					itemCycleFuelConsumption.setValue(getStr(R.string.preservaton));
				} else {
					itemCycleFuelConsumption.setValue( cycle100kmValue + getStr(R.string.km));
				}
				if (!myCarInfoList.contains(itemCycleFuelConsumption)) {
					myCarInfoList.add(itemCycleFuelConsumption);
				}

				int percentageMileValue = ( pData[9] & 0xff);
				itemPercentageMile.setTitle( getStr(R.string.str_battery_miles_driven) );
				if ( percentageMileValue == 0) {
					itemPercentageMile.setValue(getStr(R.string.preservaton));
				} else {
					itemPercentageMile.setValue( percentageMileValue + getStr(R.string.xbs_bnbn_unit_bfb));
				}
				if (!myCarInfoList.contains(itemPercentageMile)) {
					myCarInfoList.add(itemPercentageMile);
				}

				float powerConsumptionValue = ((pData[10] & 0xff) * 256 + (pData[11] & 0xff)) * 0.1f;
				itemPowerConsumption.setTitle( getStr(R.string.str_battery_power_consumption));
				if ( powerConsumptionValue == 0) {
					itemPowerConsumption.setValue(getStr(R.string.preservaton));
				} else {
					itemPowerConsumption.setValue( powerConsumptionValue + "");
				}
				if (!myCarInfoList.contains(itemPowerConsumption)) {
					myCarInfoList.add(itemPowerConsumption);
				}

				float mileageValue = ((pData[12] & 0xff) * 256 + (pData[13] & 0xff)) * 0.1f;
				itemMileage.setTitle( getStr(R.string.str_battery_mileage));
				if ( mileageValue == 0) {
					itemMileage.setValue(getStr(R.string.preservaton));
				} else {
					itemMileage.setValue( mileageValue + getStr(R.string.km));
				}
				if (!myCarInfoList.contains(itemMileage)) {
					myCarInfoList.add(itemMileage);
				}

				int mileTraveled = ( pData[14] & 0xff);
				itemPercentageMileTraveled.setTitle( getStr(R.string.str_fuel_percentage_driven));
				if ( mileTraveled == 0) {
					itemPercentageMileTraveled.setValue(getStr(R.string.preservaton));
				} else {
					itemPercentageMileTraveled.setValue( mileTraveled + getStr(R.string.xbs_bnbn_unit_bfb));
				}
				if (!myCarInfoList.contains(itemPercentageMileTraveled)) {
					myCarInfoList.add(itemPercentageMileTraveled);
				}

				float fuelConsumptionValue = ((pData[15] & 0xff) * 256 + (pData[16] & 0xff)) * 0.01f;
				itemFuelConsumption.setTitle( getStr(R.string.str_fuel_driven_consumption));
				if ( fuelConsumptionValue == 0) {
					itemFuelConsumption.setValue(getStr(R.string.preservaton));
				} else {
					itemFuelConsumption.setValue( fuelConsumptionValue + getStr(R.string.L));
				}
				if (!myCarInfoList.contains(itemFuelConsumption)) {
					myCarInfoList.add(itemFuelConsumption);
				}

				float fuelMileageValue = ((pData[17] & 0xff) * 256 + (pData[18] & 0xff)) * 0.1f;
				itemFuelMileage.setTitle(getStr( R.string.str_fuel_driven_mileage));
				if ( fuelMileageValue == 0) {
					itemFuelMileage.setValue(getStr(R.string.preservaton));
				} else {
					itemFuelMileage.setValue(fuelMileageValue + getStr(R.string.km));
				}
				if (!myCarInfoList.contains(itemFuelMileage)) {
					myCarInfoList.add(itemFuelMileage);
				}
			}else if(pData[2] == (byte) 0x02 ){

				int drivingValue = (pData[3] & 0xff);
				itemPercentageDriving.setTitle(getStr(R.string.driver_relate));
				if ( drivingValue == 0) {
					itemPercentageDriving.setValue(getStr(R.string.preservaton));
				} else {
					itemPercentageDriving.setValue(drivingValue + getStr(R.string.xbs_bnbn_unit_bfb));
				}
				if (!myCarInfoList.contains(itemPercentageDriving)) {
					myCarInfoList.add(itemPercentageDriving);
				}

				int airValue = (pData[4] & 0xff);
				itemPercentageAir.setTitle(getStr(R.string.air));
				if ( airValue == 0) {
					itemPercentageAir.setValue(getStr(R.string.preservaton));
				} else {
					itemPercentageAir.setValue(airValue + getStr(R.string.xbs_bnbn_unit_bfb));
				}
				if (!myCarInfoList.contains(itemPercentageAir)) {
					myCarInfoList.add(itemPercentageAir);
				}

				int otherValue = (pData[5] & 0xff);
				itemPercentageOther.setTitle(getStr(R.string.other));
				if ( airValue == 0) {
					itemPercentageOther.setValue(getStr(R.string.preservaton));
				} else {
					itemPercentageOther.setValue(otherValue + getStr(R.string.xbs_bnbn_unit_bfb));
				}
				if (!myCarInfoList.contains(itemPercentageOther)) {
					myCarInfoList.add(itemPercentageOther);
				}

				int electricityValue = (pData[6] & 0xff);
				itemPercentageElectricity.setTitle(getStr(R.string.item2_available_battery));
				if ( airValue == 0) {
					itemPercentageElectricity.setValue(getStr(R.string.preservaton));
				} else {
					itemPercentageElectricity.setValue(electricityValue + getStr(R.string.xbs_bnbn_unit_bfb));
				}
				if (!myCarInfoList.contains(itemPercentageElectricity)) {
					myCarInfoList.add(itemPercentageElectricity);
				}
			}
		}

        Log.i(TAG, "size " + myCarInfoList.size());

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    private String getASCIIStr(byte[] pData, int size) {
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            //// TODO Auto-generated catch block
            e.printStackTrace();
        }
        data = null;
        return isoString;
    }

	@Override
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		super.OnItemClickCanMenuFragment(canActivity, imageID);
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class
							.getName());
		}else if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class
							.getName());
		}else if( imageID == R.drawable.can_onstar){
				canActivity.switchFragment(GMOnstarFragment_Raise.class
								.getName());
		}else if( imageID == R.drawable.can_info) {
				canActivity.switchFragment(CarInfoUIFragment.class
								.getName());
		}else if( imageID == R.drawable.can_car_pc) {
				canActivity.switchFragment(OpelCarPcFragment.class
								.getName());
		}else if(imageID == R.drawable.can_panorama){
			byte[] cmdChange = new byte[8];
			cmdChange[0] = (byte) 0x99;
			cmdChange[1] = 0x06;
			cmdChange[2] = 0x01;
			sendCmdToCan(cmdChange, cmdChange.length);
			handle360Video(true);
		}else if( imageID == R.drawable.can_eq){
			canActivity.switchFragment(UIEQFragment.class.getName());
		}
		if (imageID == R.drawable.can_tpms) {
			TpmsFragment.hasBK = false;
			canActivity.switchFragment(TpmsFragment.class.getName());
		}
		if(imageID == R.drawable.can_cd) {
//			sendStringCmd("C0020C21");//后装主机进原车CD源发指令给协议盒
			canActivity.switchFragment(CanCDFragment.class.getName());
		}
	}

	/**
     * 如果有差异，则需子类复写实现跳转
     */
	@Override
    public void dealAirSet() {
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_AstraJ
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_Insignia
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_AstraH_CorsaD_Combo
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_AstraK
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Opel_13_16_MOKKA){
			super.dealAirSet();
		}else {
			if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
				CanApp.GetInstance().getActivity().finish();
			} else {
				Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
			}
		}
    }

    private int src_mode = 0;

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);
        src_mode = curMode;
        //if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_Opel_AstraH_CorsaD_Combo) {
			switch (curMode) {
				case AppMode.TUNER:
					RadioInfo();
					break;
				case AppMode.MUSIC:
				case AppMode.VIDEO:
					sendStringCmd("C00104");
					break;
				case AppMode.AUX:
					sendStringCmd("C00107");
					sendStringCmd("C50102");
					break;
				case AppMode.DVD:
					sendStringCmd("C50102");
					break;
				case AppMode.BTA2DP:
					sendStringCmd("C00105");
					break;
				case AppMode.NAVI:
					sendStringCmd("C00108");
					break;
			}
		//}
    }

    private void read360state(byte[] pData){

		//20250312 售后问题8257装360全景一体机 在360AVM下会拉起AUX界面 屏蔽
		if (!SystemInfo.getInstance().hasAVM()) {
			if(pData[2] == 0x01){
				handle360Video(true);
			}else{
				handle360Video(false);
			}
		}
	}

	/**
	 * 胎压和里程油耗
	 * @param pData
	 */
	private ITpms front_left_tpms;
	private ITpms front_right_tpms;
	private ITpms rear_left_tpms;
	private ITpms rear_right_tpms;
	private ITpms bk_tpms;
	private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();

	@Override
	public ArrayList<ITpms> getTpms(){
		return tpmsList;
	}

	private ICarInfoItem itemAvailableTrip = new CarInfoItem();
	private ICarInfoItem itemAvgFuelConsumption = new CarInfoItem();
	private ICarInfoItem itemInsFuelConsumption = new CarInfoItem();

	private ICarInfoItem itemTrip_A = new CarInfoItem();
	private ICarInfoItem itemAvgSpeed_A = new CarInfoItem();
	private ICarInfoItem itemFuelConsumption_A = new CarInfoItem();
	private ICarInfoItem itemAvgFuelConsumption_A = new CarInfoItem();

	private ICarInfoItem itemTrip_B = new CarInfoItem();
	private ICarInfoItem itemAvgSpeed_B = new CarInfoItem();
	private ICarInfoItem itemFuelConsumption_B = new CarInfoItem();
	private ICarInfoItem itemAvgFuelConsumption_B = new CarInfoItem();

	private ICarInfoItem itemWaterTemp = new CarInfoItem();
	private ICarInfoItem itemOilLife = new CarInfoItem();
	private ICarInfoItem itemRemaining = new CarInfoItem();
	private ICarInfoItem itemBattery = new CarInfoItem();

	String trapUnit = "km";
	String speedUnit = "km/h";
	String oilUnit = "L";
	String avgOilUnit = "L/100km";
	String insOilUnit = "L/H";
	private void readVehicleInfo(byte[] pData){
		//胎压
		if(pData[2] == 0x01) {
			tpmsList.clear();
			if (Util.get1byteToShort(pData[3]) == 0) {
				front_left_tpms.setPressureStr(4*(pData[4]&0xFF) + " kPa");
				if( Util.getData(pData[9],0,1) == 0x00){
					front_left_tpms.setTyrePressMsgColor(R.color.white);
					front_left_tpms.setTyrePressMsg(getStr(R.string.hw_tire_bar_normal));
				}else {
					front_left_tpms.setTyrePressMsgColor(R.color.red);
					front_left_tpms.setTyrePressMsg(getTpmsWarm(Util.getData(pData[9],0,1)));
				}
				tpmsList.add(front_left_tpms);
				front_right_tpms.setPressureStr(4*(pData[5]&0xFF) + " kPa");
				if( Util.getData(pData[10],0,1) == 0x00){
					front_right_tpms.setTyrePressMsgColor(R.color.white);
					front_right_tpms.setTyrePressMsg(getStr(R.string.hw_tire_bar_normal));
				}else {
					front_right_tpms.setTyrePressMsgColor(R.color.red);
					front_right_tpms.setTyrePressMsg(getTpmsWarm(Util.getData(pData[10],0,1)));
				}
				tpmsList.add(front_right_tpms);
				rear_left_tpms.setPressureStr(4*(pData[6]&0xFF) + " kPa");
				if( Util.getData(pData[11],0,1) == 0x00){
					rear_left_tpms.setTyrePressMsgColor(R.color.white);
					rear_left_tpms.setTyrePressMsg(getStr(R.string.hw_tire_bar_normal));
				}else {
					rear_left_tpms.setTyrePressMsgColor(R.color.red);
					rear_left_tpms.setTyrePressMsg(getTpmsWarm(Util.getData(pData[11],0,1)));
				}
				tpmsList.add(rear_left_tpms);
				rear_right_tpms.setPressureStr(4*(pData[7]&0xFF) + " kPa");
				if( Util.getData(pData[12],0,1) == 0x00){
					rear_right_tpms.setTyrePressMsgColor(R.color.white);
					rear_right_tpms.setTyrePressMsg(getStr(R.string.hw_tire_bar_normal));
				}else {
					rear_right_tpms.setTyrePressMsgColor(R.color.red);
					rear_right_tpms.setTyrePressMsg(getTpmsWarm(Util.getData(pData[12],0,1)));
				}
			} else if (Util.get1byteToShort(pData[3]) == 1) {
				front_left_tpms.setPressureStr( (int)((4 * (pData[4] & 0xFF)) / 6.895) + " PSI");
				if( Util.getData(pData[9],0,1) == 0x00){
					front_left_tpms.setTyrePressMsgColor(R.color.white);
					front_left_tpms.setTyrePressMsg(getStr(R.string.hw_tire_bar_normal));
				}else {
					front_left_tpms.setTyrePressMsgColor(R.color.red);
					front_left_tpms.setTyrePressMsg(getTpmsWarm(Util.getData(pData[9],0,1)));
				}
				tpmsList.add(front_left_tpms);
				front_right_tpms.setPressureStr( (int)((4 * (pData[5] & 0xFF)) / 6.895) + " PSI");
				if( Util.getData(pData[10],0,1) == 0x00){
					front_right_tpms.setTyrePressMsgColor(R.color.white);
					front_right_tpms.setTyrePressMsg(getStr(R.string.hw_tire_bar_normal));
				}else {
					front_right_tpms.setTyrePressMsgColor(R.color.red);
					front_right_tpms.setTyrePressMsg(getTpmsWarm(Util.getData(pData[10],0,1)));
				}
				tpmsList.add(front_right_tpms);
				rear_left_tpms.setPressureStr( (int)((4 * (pData[6] & 0xFF)) / 6.895) + " PSI");
				if( Util.getData(pData[11],0,1) == 0x00){
					rear_left_tpms.setTyrePressMsgColor(R.color.white);
					rear_left_tpms.setTyrePressMsg(getStr(R.string.hw_tire_bar_normal));
				}else {
					rear_left_tpms.setTyrePressMsgColor(R.color.red);
					rear_left_tpms.setTyrePressMsg(getTpmsWarm(Util.getData(pData[11],0,1)));
				}
				tpmsList.add(rear_left_tpms);
				rear_right_tpms.setPressureStr( (int)((4 * (pData[7] & 0xFF)) / 6.895) + " PSI");
				if( Util.getData(pData[12],0,1) == 0x00){
					rear_right_tpms.setTyrePressMsgColor(R.color.white);
					rear_right_tpms.setTyrePressMsg(getStr(R.string.hw_tire_bar_normal));
				}else {
					rear_right_tpms.setTyrePressMsgColor(R.color.red);
					rear_right_tpms.setTyrePressMsg(getTpmsWarm(Util.getData(pData[12],0,1)));
				}
			}

			tpmsList.add(rear_right_tpms);
			mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
			NotifyUI(mCanbusData, MyContants.TYRE_BK);
		}
		//里程油耗
		if(pData[2] == 0x02){
			if (myCarInfoList == null) {
				myCarInfoList = new ArrayList<ICarInfoItem>();
			}
			itemAvailableTrip.setTitle(getStr(R.string.RangeXuHang));
			itemAvailableTrip.setValue(Util.get2byteToInt(pData[3],pData[4])+"km");
			if(!myCarInfoList.contains(itemAvailableTrip)){
				myCarInfoList.add(itemAvailableTrip);
			}
			itemAvgFuelConsumption.setTitle(getStr(R.string.raise_average_oil));
			itemAvgFuelConsumption.setValue(Util.get2byteToInt(pData[5],pData[6])/10.0f +"L/100km");
			if(!myCarInfoList.contains(itemAvgFuelConsumption)){
				myCarInfoList.add(itemAvgFuelConsumption);
			}
			itemInsFuelConsumption.setTitle(getStr(R.string.raise_instant_oil));
			itemInsFuelConsumption.setValue(Util.get2byteToInt(pData[7],pData[8])/10.0f +insOilUnit);
			if(!myCarInfoList.contains(itemInsFuelConsumption)){
				myCarInfoList.add(itemInsFuelConsumption);
			}
			mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			NotifyUI(mCanbusData, 0);
		}
		//里程油耗
		if(pData[2] == 0x03){
			if (myCarInfoList == null) {
				myCarInfoList = new ArrayList<ICarInfoItem>();
			}

			if (Util.getData(pData[3], 7) == 0) {
				trapUnit = "km";
			} else {
				trapUnit = "miles";
			}
			if (Util.getData(pData[3], 6) == 0) {
				speedUnit = "km/h";
			} else {
				speedUnit = "mph";
			}
			if (Util.getData(pData[3], 5) == 0) {
				oilUnit = "L";
			} else {
				oilUnit = "gal";
			}
			if (Util.getData(pData[3], 4) == 0) {
				avgOilUnit = "L/100km";
			} else {
				avgOilUnit = "miles/gal";
			}
			if (Util.getData(pData[3], 2, 3) == 0) {
				insOilUnit = "L/H";
			} else if(Util.getData(pData[3], 2, 3) == 1) {
				insOilUnit = "L/100km";
			} else if(Util.getData(pData[3], 2, 3) == 2) {
				insOilUnit = "gal/h";
			} else if(Util.getData(pData[3], 2, 3) == 3) {
				insOilUnit = "gal/miles";
			}
			itemTrip_A.setTitle(getStr(R.string.trip_a));
			itemTrip_A.setValue((Util.get3byteToInt(pData[4],pData[5],pData[6])*0.1f)+trapUnit);
			if(!myCarInfoList.contains(itemTrip_A)){
				myCarInfoList.add(itemTrip_A);
			}
			itemAvgSpeed_A.setTitle(getStr(R.string.str_trip_a_avg_speed));
			itemAvgSpeed_A.setValue(pData[7]+speedUnit);
			if(!myCarInfoList.contains(itemAvgSpeed_A)){
				myCarInfoList.add(itemAvgSpeed_A);
			}
			itemFuelConsumption_A.setTitle(getStr(R.string.trip_a)+getStr(R.string.main_canoil));
			itemFuelConsumption_A.setValue((Util.get2byteToInt(pData[8],pData[9])*0.1f)+oilUnit);
			if(!myCarInfoList.contains(itemFuelConsumption_A)){
				myCarInfoList.add(itemFuelConsumption_A);
			}
			itemAvgFuelConsumption_A.setTitle(getStr(R.string.str_trip_a_avg_fuel));
			itemAvgFuelConsumption_A.setValue((Util.get2byteToInt(pData[10],pData[11])*0.1f)+avgOilUnit);
			if (!myCarInfoList.contains(itemAvgFuelConsumption_A)) {
				myCarInfoList.add(itemAvgFuelConsumption_A);
			}


			itemTrip_B.setTitle(getStr(R.string.trip_b));
			itemTrip_B.setValue((Util.get3byteToInt(pData[12],pData[13],pData[14])*0.1f)+trapUnit);
			if(!myCarInfoList.contains(itemTrip_B)){
				myCarInfoList.add(itemTrip_B);
			}
			itemAvgSpeed_B.setTitle(getStr(R.string.str_trip_b_avg_speed));
			itemAvgSpeed_B.setValue(pData[15]+speedUnit);
			if(!myCarInfoList.contains(itemAvgSpeed_B)){
				myCarInfoList.add(itemAvgSpeed_B);
			}
			itemFuelConsumption_B.setTitle(getStr(R.string.trip_b)+getStr(R.string.main_canoil));
			itemFuelConsumption_B.setValue((Util.get2byteToInt(pData[16],pData[17])*0.1f)+oilUnit);
			if(!myCarInfoList.contains(itemFuelConsumption_B)){
				myCarInfoList.add(itemFuelConsumption_B);
			}
			itemAvgFuelConsumption_B.setTitle(getStr(R.string.str_trip_b_avg_fuel));
			itemAvgFuelConsumption_B.setValue((Util.get2byteToInt(pData[18],pData[19])*0.1f)+avgOilUnit);
			if (!myCarInfoList.contains(itemAvgFuelConsumption_B)) {
				myCarInfoList.add(itemAvgFuelConsumption_B);
			}
			mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			NotifyUI(mCanbusData, 0);
		}

		if( pData[2] == 0x04 ){
			if (myCarInfoList == null) {
				myCarInfoList = new ArrayList<ICarInfoItem>();
			}
			itemWaterTemp.setTitle(getStr(R.string.BNR_HAVEL_CAR_WATER));
			int waterValue = (pData[3] & 0xff)  - 40;
			itemWaterTemp.setValue(waterValue + getStr(R.string.Centigrade));
			if(!myCarInfoList.contains(itemWaterTemp)){
				myCarInfoList.add(itemWaterTemp);
			}

			int oilValue = (pData[4] & 0xff);
			itemOilLife.setTitle(getStr(R.string.honda_LifeOfOil));
			itemOilLife.setValue( oilValue + getStr(R.string.xbs_bnbn_unit_bfb));
			if (!myCarInfoList.contains(itemOilLife)) {
				myCarInfoList.add(itemOilLife);
			}

			int remainingValue = (pData[5] & 0xff);
			itemRemaining.setTitle(getStr(R.string.ODB_Residualoil));
			itemRemaining.setValue( remainingValue + getStr(R.string.L));
			if(!myCarInfoList.contains(itemRemaining)){
				myCarInfoList.add(itemRemaining);
			}

			float batteryValue = (( pData[6] & 0xff ) * 256 + (pData[7] & 0xff)) * 0.1f;
			itemBattery.setTitle(getStr(R.string.battery));
			itemBattery.setValue(batteryValue + getStr(R.string.str_v));
			if(!myCarInfoList.contains(itemBattery)){
				myCarInfoList.add(itemBattery);
			}

			mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
			NotifyUI(mCanbusData, 0);
		}
	}

	private String getTpmsWarm(int data){
		switch (data){
			case 0:
				return getStr(R.string.hw_tire_bar_normal);
			case 1:
				return getStr(R.string.hw_tpms_high);
			case 2:
				return getStr(R.string.raise_vw_tpms_low);
		}
		return getStr(R.string.hw_tire_bar_normal);
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
		mAirView = null;
		air_obj = null;
		air_obj_rear = null;
		mAirView_rear = null;
		mFrontRadarView = null;
		allMenu = null;
		mRadarOnClick = null;

		mCanbusData = null;
		AIR_INVISIBLE_ID = null;

		VISIBLE_ID = null;

		VISIBLE_ID_JY_P = null;

		AIR_INVISIBLE_ID_JY_P = null;
		VISIBLE_ID_GL8 = null;
		INVISIBLE_ID_REAR = null;

		AIR_INVISIBLE_ID_H = null;
		VISIBLE_ID_H = null;
		INVISIBLE_ID_REAR_H = null;

		Menu = null;

		Menu_TPMS = null;

		Menu_onStar = null;

		Menu360 = null;

		MenuOpelSet = null;
		MenuOpelCarPC = null;

	}

	/**
	 * 部分需要发送车型命令
	 */
	private void sendCarType(){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_19Koruze){
			sendStringCmd("E20144");
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_21Koruze){
			sendStringCmd("E20145");
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_LO){
			sendStringCmd("E20146");
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_HI){
			sendStringCmd("E20147");
		}
	}

	//初始化倒车时后方车辆通行警告
	private void initBackcarWarn(){
		FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(1024,400);
		layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
		layout_360_ctrl.setLayoutParams(flp);
		layout_360_ctrl.setOrientation(LinearLayout.HORIZONTAL);
		layout_360_ctrl.setVisibility(View.VISIBLE);

		LinearLayout.LayoutParams lpl = new LinearLayout.LayoutParams(120,80);
		lpl.topMargin = 20;
		lpl.leftMargin = 40;
		LinearLayout.LayoutParams lpr = new LinearLayout.LayoutParams(120,80);
		lpr.topMargin = 20;
		lpr.leftMargin = 700;
		btnLeftWarn = layout_360_ctrl.findViewById(R.id.crtl_360_front);
		btnLeftWarn.setBackgroundResource(R.drawable.backcar_left_warn);
		btnLeftWarn.setText("");
		btnLeftWarn.setLayoutParams(lpl);
		btnLeftWarn.setVisibility(View.INVISIBLE);
		btnRightWarn = layout_360_ctrl.findViewById(R.id.crtl_360_rear);
		btnRightWarn.setBackgroundResource(R.drawable.backcar_right_warn);
		btnRightWarn.setText("");
		btnRightWarn.setLayoutParams(lpr);
		btnRightWarn.setVisibility(View.INVISIBLE);

		layout_360_ctrl.findViewById(R.id.crtl_360_left).setVisibility(View.GONE);
		layout_360_ctrl.findViewById(R.id.crtl_360_right).setVisibility(View.GONE);
		layout_360_ctrl.findViewById(R.id.crtl_360_left_right).setVisibility(View.GONE);
		layout_360_ctrl.findViewById(R.id.crtl_360_vision_set).setVisibility(View.GONE);
	}

	@Override
	public void afterBack() {
		super.afterBack();
		Log.i(TAG,"after back car clean gm radar data");
		String radar_default_distance = "151"; //隐藏雷达显示
		Utility.setSystemProperty(HCNConstants.AVM_LF_RADAR, radar_default_distance);
		Utility.setSystemProperty(HCNConstants.AVM_RF_RADAR, radar_default_distance);
		Utility.setSystemProperty(HCNConstants.AVM_LMF_RADAR, radar_default_distance);
		Utility.setSystemProperty(HCNConstants.AVM_RMF_RADAR, radar_default_distance);
		Utility.setSystemProperty(HCNConstants.AVM_LB_RADAR, radar_default_distance);
		Utility.setSystemProperty(HCNConstants.AVM_RB_RADAR, radar_default_distance);
		Utility.setSystemProperty(HCNConstants.AVM_LMB_RADAR, radar_default_distance);
		Utility.setSystemProperty(HCNConstants.AVM_RMB_RADAR, radar_default_distance);

		Util.setProperties();
	}

	//原车CD相关
	private CD_Data mCD_data;

	@Override
	public CD_Data getCdData() {
		return mCD_data;
	}

	private void initCdData(){
		mCD_data=new CD_Data();
		mCD_data.setItem_status(new CD_Item());
		mCD_data.getItem_status().setVisible(false);
		mCD_data.setItem_other_msg(new CD_Item());
		mCD_data.getItem_other_msg().setVisible(true);
	}

	private int curTrack = 0;//当前播放曲目缓存
	private void readCdInfo(byte[] pData){
		String status = "";
		if (Util.getData(pData[2], 7) == 0) {
			status = "Power: OFF \n";
		} else if (Util.getData(pData[2], 7) == 1) {
			status = "Power:ON \n";
		}
		if (Util.getData(pData[2], 3) == 1) {
			status += getStr(R.string.hw_mzd_conset_diskless);
		} else if (Util.getData(pData[2], 3) == 0) {
			status += getStr(R.string.have_disc);
		}
		String menuStatus ="";
		switch (Util.getData(pData[2], 4, 6)) {
			case 0x00:
				menuStatus = " ";
				break;
			case 0x01:
				menuStatus = "BC";
				break;
			case 0x02:
				menuStatus = "Setting";
				break;
			case 0x03:
				menuStatus = "Sound";
				break;
			case 0x04:
				menuStatus = "Stations";
				break;
			case 0x05:
				menuStatus = "Store";
				break;
			case 0x06:
				menuStatus = "Track";
				break;
			case 0x07:
				menuStatus = "Extras";
				break;
		}
		int lenth = pData[1] - 1;
		byte[] data = new byte[lenth];
		System.arraycopy(pData, 1, data, 0, lenth);
		String isoString = "";

		try {
			isoString = new String(data, "UTF_16LE");
		} catch (UnsupportedEncodingException e) {
			Log.i(TAG, "CD song name error. " + e.getMessage());
			e.printStackTrace();
		}
		mCD_data.getItem_other_msg().setText(status+"\n"+menuStatus+"\n"+isoString);
//		mCD_data.getItem_status().setText(status+"\n"+menuStatus+"\n"+isoString);
		mCanbusData.setRefreshType(CanBaseData.CanCDType);
		NotifyUI(mCanbusData, MyContants.TYRE_BK);
	}

	private void readCdMessage(byte[] pData, int size){
		//曲目没用到
		String msg = "";
		try{
			byte[] data = new byte[size-5];
			for(int i = 0;i < size - 5;i++){
				data[i] = pData[i+5];
			}
			msg = new String(data, "UTF-8");
		}catch (Exception e){
			Log.i("AutoCanLog","exception:"+msg);
			e.printStackTrace();
		}
		if(pData[2] == 0x01){
			mCD_data.getItem_tv_song_name().setText(msg);
		}else if(pData[2] == 0x02){
			mCD_data.getItem_tv_song_album().setText(msg);
		}if(pData[2] == 0x03){
			mCD_data.getItem_tv_song_artist().setText(msg);
		}if(pData[2] == (byte)0x80){
			mCD_data.getItem_other_msg().setText(msg);
		}
		mCanbusData.setRefreshType(CanBaseData.CanCDType);
		NotifyUI(mCanbusData,0);
	}

	@Override
	public void callBackOnCDClick(View v) {
		super.callBackOnCDClick(v);
		byte[] data = new byte[5];
		data[0] = (byte) 0x88;
		data[1] = 0x03;
		switch (v.getId()){
			case R.id.btn_pre:
				data[2] = 0x02;
				break;
			case R.id.btn_next:
				data[2] = 0x01;
				break;
			case R.id.btn_play:
				data[2] = 0x13;
				break;
			case R.id.btn_pause:
				data[2] = 0x14;
				break;
			case R.id.btn_repeat:
				data[2] = 0x11;
				break;
			case R.id.btn_random:
				data[2] = 0x08;
				break;
			case R.id.btn_seek_down:
				data[2] = 0x04;
				break;
			case R.id.btn_seek_up:
				data[2] = 0x03;
				break;
			case R.id.btn_temp_one://停止
				data[2] = 0x00;
				break;
			case R.id.btn_temp_two://播放指定曲目
				popDialogCd();
				return;
			case R.id.btn_temp_three://获取音轨列表信息
				data[2] = (byte) 0x82;
				data[3] = (byte) (curTrack>>8);
				data[4] = (byte) curTrack;
				break;
		}
		sendCmdToCan(data, data.length);
	}

	private void popDialogCd(){
		AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
		LayoutInflater inflater =
				(LayoutInflater) CanApp.GetInstance().getActivity().getSystemService(LAYOUT_INFLATER_SERVICE);
		final View view = inflater.inflate(R.layout.layout_hw_ford_dialog, null);
		TextView tvHint = view.findViewById(R.id.tv_hint);
		tvHint.setText(getStr(R.string.input_play_tract));
		builder.setView(view ).setPositiveButton(
				R.string.ok, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						EditText et = (EditText) view.findViewById(R.id.edit_text);
						String userMsg = et.getText().toString();
						if(userMsg.equals("")){
							showToat(getStr(R.string.input_error));
							return;
						}
						try{
							int cdNum = Integer.valueOf(userMsg);
							byte[] data = new byte[5];
							data[0] = (byte) 0x88;
							data[1] = 0x03;
							data[2] = 0x0F;
							data[3] = (byte) (cdNum>>8);
							data[4] = (byte) cdNum;
							sendCmdToCan(data, data.length);
						}catch (Exception e){
							showToat(getStr(R.string.input_error));
							e.printStackTrace();
						}
					}
				});
		builder.show();
	}

	private void showToat(final String msg){
		Handler handlerThree=new Handler(Looper.getMainLooper());
		handlerThree.post(new Runnable(){
			@Override
			public void run(){
				Toast.makeText(mServiceContext.getApplicationContext(),msg,Toast.LENGTH_SHORT).show();
			}
		});
	}

}
