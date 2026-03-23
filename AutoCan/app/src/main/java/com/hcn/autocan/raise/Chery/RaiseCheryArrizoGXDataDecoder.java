package com.hcn.autocan.raise.Chery;

import static android.carsource.McuConstant.K_BACKLIGHT;

import android.Configures.HConfig;
import android.app.Application;
import android.app.TimePickerDialog;
import android.carsource.McuManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Handler;
import android.os.LocaleList;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.format.Time;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TimePicker;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanMessageWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.CanRadarWindow;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.selftest.SelfTestData;
import com.hcn.autocan.ui.selftest.SelfTestFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;

public class RaiseCheryArrizoGXDataDecoder extends CanDataBaseDecorder{

    private String TAG="RaiseCheryArrizoGXDataDecoder_";
    RaiseCheryCanData mCandata = null;
    private RadarOnClick mRadarOnClick = null;
    private String strDeviceId;
    private String strVersion;

    int[][] CheryMenuItemData_AIR = {
            {R.drawable.can_setting, R.string.main_canset},
            { R.drawable.can_panorama, R.string.raz_chAn_cam },
            {R.drawable.can_air_set, R.string.main_carAir},
    };
    int[][] CheryMenuItemData_NO_PAR = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir}
    };

    int[][] CheryMenuItemData_FA = { //波斯文翻译
            {R.drawable.can_setting, R.string.raise_chery_main_canset},
            {R.drawable.can_air_set, R.string.raise_chery_main_carAir}
    };

    int[][] CheryMenu_Air_Info = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
    };

    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    private FrontRadarWindow mFrontRadarView = null;
    private AudioManager audioManager;
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    McuManager mcuManager = null;

    CanMessageWindow nCanMessageWindow = null;
    private int mDriveMode = 0x01;

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_wind_up,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_ac_max,
            R.id.air_set_max_front,
            R.id.air_set_ptc,
            R.id.air_set_back_heat,
    };

    int[] VISIBLE_ID_19_5X = {
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_ac_max,
            R.id.air_set_max_front,
            R.id.air_set_ptc,
            R.id.air_set_back_heat,
            R.id.air_set_front_glass,
    };

    int[] AIR_INVISIBLE_ID_Other = {
            R.id.air_set_wind_up,
            R.id.air_set_ac_max,
            R.id.air_set_dual,
            R.id.air_set_ac_max,
            R.id.air_set_max_front,
            R.id.air_set_ptc,
            R.id.air_set_back_heat,
            R.id.air_set_auto,
            R.id.air_set_fornt_heat,
    };
    int[] VISIBLE_ID_Other = {
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_chery_front_heat,
            R.id.air_set_chery_wind_up,
    };

    int[] AIR_INVISIBLE_ID_ARRIZO5_NEW= {
            R.id.air_set_wind_up,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_max_front,
            R.id.air_set_back_heat,
    };
    int[] VISIBLE_ID_ARRIZO5_NEW = {
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int[] AIR_INVISIBLE_ID_24ARRIZO5_NEW= {
            R.id.air_set_wind_up,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_max_front,
            R.id.air_set_ac_max,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };
    int[] VISIBLE_ID_24ARRIZO5_NEW = {
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_max_front,
    };

    //22瑞虎前装定制
    int[] AIR_INVISIBLE_ID_22_cus_3x = {
            R.id.air_set_wind_up,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_ac_max,
            R.id.air_set_max_front,
            R.id.air_set_ptc,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_air_off_on,
            R.id.air_set_back_heat,
    };
    int[] VISIBLE_ID_22_cus_3x = {
            R.id.air_set_ac,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
    };

    int[] AIR_INVISIBLE_ID_cus_3x = {
            R.id.air_set_wind_up,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_ac_max,
            R.id.air_set_max_front,
            R.id.air_set_ptc,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_air_off_on,
            R.id.air_set_back_heat,
    };
    int[] VISIBLE_ID_cus_3x = {
            R.id.air_set_ac,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_fornt_heat,
    };

    int[] VISIBLE_ID_ARRIZO5 = {
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_ac_max,
            R.id.air_set_fornt_heat,
    };

    int[] INVISIBLE_ID_ARRIZO5 = {
            R.id.air_set_wind_up,
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_back_heat,
    };

    int[] VISIBLE_ID_ARRIZO5_Auto = {
            R.id.air_set_air_off_on,
            R.id.air_set_max_front,
            R.id.air_set_fornt_heat,
            R.id.air_set_wind_down,
            R.id.air_set_wind_palle,
            R.id.air_set_ac,
            R.id.air_set_cycle_btn,
    };

    int[] INVISIBLE_ID_ARRIZO5_Auto = {
            R.id.air_set_wind_up,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_ac_max,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_dual,
            R.id.air_set_auto,
    };

    int[] VISIBLE_ID_RUIHU5X = {
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_air_off_on,
            R.id.air_set_max_front,
            R.id.air_set_ac,
            R.id.air_set_cycle_btn,
            R.id.air_set_chery_front_heat,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
    };

    int[] INVISIBLE_ID_RUIHU5X = {
            R.id.air_set_wind_up,
            R.id.air_set_ac_max,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_dual,
            R.id.air_set_auto,
    };

    private boolean isOpenLightDelay = false;
    private boolean isAirBlowerDelay = false;
    private boolean isAirBlowerAheadOn = false;
    private boolean isWelcomeLight = false;
    private boolean isSmartKey = false;
    private Context mContext = null;
    String strSettingLang = "";
    String CurrentSettingLang = "";
    public RaiseCheryArrizoGXDataDecoder(Context mContext) {
        super(mContext);
        this.mContext = mContext;
        air_obj = new AIR();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5){
            air_obj.setVisibleID(VISIBLE_ID_ARRIZO5_Auto);
            air_obj.setInvisibleID(INVISIBLE_ID_ARRIZO5_Auto);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual){
            air_obj.setVisibleID(VISIBLE_ID_ARRIZO5);
            air_obj.setInvisibleID(INVISIBLE_ID_ARRIZO5);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23ARRIZO5){
            air_obj.setVisibleID(VISIBLE_ID_ARRIZO5_NEW);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_ARRIZO5_NEW);
            air_obj.setAirWindModeType(1);
            CanDataBaseDecorder.default_air_float_btn = 1;
            Util.showAirCtrlFloatWin();
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24ARRIZO5 ){
            air_obj.setVisibleID(VISIBLE_ID_24ARRIZO5_NEW);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_24ARRIZO5_NEW);
            air_obj.setAirWindModeType(1);
            CanDataBaseDecorder.default_air_float_btn = 1;
            Util.showAirCtrlFloatWin();
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed) {
            air_obj.setVisibleID(VISIBLE_ID_22_cus_3x);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_22_cus_3x);
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia ){
            air_obj.setVisibleID(VISIBLE_ID_cus_3x);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_cus_3x);
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
            air_obj.setVisibleID(VISIBLE_ID_Other);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_Other);
            air_obj.setAirWindModeType(1);
            CanDataBaseDecorder.default_air_float_btn = 1;
            Util.showAirCtrlFloatWin();
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){
            air_obj.setVisibleID(VISIBLE_ID_RUIHU5X);
            air_obj.setInvisibleID(INVISIBLE_ID_RUIHU5X);
            air_obj.setAirWindModeType(1);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X_International
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X_low_International){
            air_obj.setVisibleID(VISIBLE_ID_19_5X);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        } else {
            air_obj.setVisibleID(VISIBLE_ID);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        }
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){
            nCanMessageWindow = new CanMessageWindow(R.layout.can_tip_layout);
        }else {
            nCanMessageWindow = new CanMessageWindow(R.layout.can_warning_layout);
        }
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu7
                ||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu8
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu5X
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom) {
            mRadarVedioView.SetRadarDisplay(0, true);
        }else {
            mRadarVedioView.SetRadarDisplay(2, true);
        }
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mCandata = new RaiseCheryCanData();

        strSettingLang = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "system_locales");
        if(strSettingLang == null || strSettingLang.length() == 0){
            CurrentSettingLang = "";
        }else {
            CurrentSettingLang = strSettingLang;
        }
        //取消通过车型判断是否存在全景，改为设置项选择 0开 1关
        if(Settings.System.getInt(mServiceContext.getContentResolver(),key_360_turn,0) == 1){
            //没有全景 什么都不处理
        }else{
            mRadarOnClick = new Ruihu5XOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
                @Override
                public void OnTouch(View v, MotionEvent  event) {
                    switch(event.getAction())
                    {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            layout_360_ctrl=null;
                            ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE );
                            camera_close=null;
                            Button crtl_360_left_right=(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                            crtl_360_left_right.setVisibility(View.GONE );
                            crtl_360_left_right=null;
                            Button crtl_360_vision_set =(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                            crtl_360_vision_set.setVisibility(View.GONE );

                            mHandler.removeMessages(UPDATE_UI);
                            mHandler.sendEmptyMessage(UPDATE_UI);

                            crtl_360_vision_set=null;
                            imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);
                            if(is_dvr){
                                float x_real=event.getX();
                                float y_real=event.getY();

                                int x_temp=(int)(x_real*1.25f);
                                int y_temp=(int)(y_real*1.2f);

                                byte[] dvr_arr =new byte [7];
                                dvr_arr[0]=(byte)0xA9;
                                dvr_arr[1]=0x05;
                                dvr_arr[2]=0x00;
                                dvr_arr[3]=(byte)((x_temp>>8)&0xff);
                                dvr_arr[4]=(byte)(x_temp&0xff);
                                dvr_arr[5]=(byte)((y_temp>>8)&0xff); //高八位
                                dvr_arr[6]=(byte)(y_temp&0xff); //低八位
                                sendCmdToCan(dvr_arr,dvr_arr.length);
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

        }
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();
        //售后20220214 奇瑞瑞虎不带氛围灯，准前装项目去掉不相干的氛围灯设置项。
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23_ARRIZO5_EV
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_16ARRIZO
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24ARRIZO5){
            SystemInfo.getInstance().setHasAtmosphereLamp(false);
        }

        final TelephonyManager tm = (TelephonyManager) mServiceContext.getSystemService(Context.TELEPHONY_SERVICE);
        strDeviceId = tm.getDeviceId();

        audioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mcuManager = McuManager.getsInstance();
        initSeltTest();
    }

    public void sendCarType() {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X_low
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X_low_International
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X_International) {
            sendStringCmd("EE020402");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_X70) {
            sendStringCmd("EE020403");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO_GX
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual ) {
            sendStringCmd("EE020401");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_18Ruihu7) {
            sendStringCmd("EE020404");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_18Ruihu8) {
            sendStringCmd("EE020405");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_JETOUR_X70M) {
            sendStringCmd("EE020406");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu7) {
            sendStringCmd("EE020407");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu8
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5 ) {
            sendStringCmd("EE020408");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_15Ruihu5) {
            sendStringCmd("EE020409");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu5X) {
            sendStringCmd("EE02040A");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia) {
            sendStringCmd("EE02040B");
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1) {
            sendStringCmd("EE02040C");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Overseas){
            sendStringCmd("EE02040F");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_International){
            sendStringCmd("EE020410");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){
            sendStringCmd("EE020412");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
            sendStringCmd("EE020411");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23ARRIZO5){
            sendStringCmd("EE020413");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23_ARRIZO5_EV){
            sendStringCmd("EE020414");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom){
            sendStringCmd("EE020415");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24ARRIZO5){
            sendStringCmd("EE020416");
        }

    }
    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        byte[] data = new byte[3];
        data[0] = (byte) 0x81;
        data[1] = (byte) 0x01;
        data[2] = (byte) 0x01;
        sendCmdToCan(data, data.length);

        sendStringCmd("90023000");
        sendStringCmd("90024000");

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia){
            for(int i=0;i<3;i++) {
                sendStringCmd("C6020501");
            }
        }

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom){
            sendECUSystemCode();
            sendECUSoftCode();
            sendECUCode();
            sendSupplierCode();
            sendPartNumber();
            sendBrightNess();
            sendDeviceId();
            sendRadioStatus();
            sendErrorCode();
        }
    }


    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if(mCandata == null) {
            mCandata = new RaiseCheryCanData();
        }
        return mCandata;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if(canActivity == null){
            return ;
        }
        if(imageID == R.drawable.can_setting){
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if(imageID == R.drawable.can_air_set){
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia){
                //睿志诚奇瑞瑞虎前装定制机型 用专用UI
                canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
            }else {
                canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
            }
        }else if(imageID == R.drawable.can_panorama) {
            is_dvr=false;
            byte[] cmdChange = new byte[3];
            cmdChange[0] = (byte) 0xA7;
            cmdChange[1] = (byte) 0x01;
            cmdChange[2] = 0x11;
            canActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);
            canActivity.getCanService().getBaseDecorder().handle360Video(true);
        }else if(imageID == R.drawable.can_info){
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_JETOUR_X70M
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_15ARRIZO_M7) {
            return null;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu7
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu8
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu5X
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Overseas
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23ARRIZO5
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_International
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){
            return CheryMenuItemData_NO_PAR;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia){
            return CheryMenuItemData_FA;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu3X
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_15Ruihu5){
            return menu_set;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_22IceCream
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23_ARRIZO5_EV
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_16ARRIZO
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom){
            return null;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24ARRIZO5) {
            return CheryMenu_Air_Info;
        } else {
            return CheryMenuItemData_AIR;
        }
    }

    private byte [] airArr=null;
    private boolean is_left_turn;
    private boolean is_right_turn;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch(pData[0] & 0xff){
            case 0x10:
                ReadTempInfo(pData, size);
                break;
            case 0x20:
                if(pData[2]==0x20||pData[2]==0x21){
                    if(pData[2]==0x20){
                        //售后20220121 旋钮旋多，会多上报多组数据，但pdata[3] 都是1
                        //2E 20 02 21 01 BB
                        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){
                            goToOffset(1, OpandoraKeyIndex.KEY_VOL_DEC);
                        }else {
                            goToOffset(1, OpandoraKeyIndex.KEY_VOL_ADD);
                        }
                    }

                    if(pData[2]==0x21){
                        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){
                            goToOffset(1, OpandoraKeyIndex.KEY_VOL_ADD);
                        }else {
                            goToOffset(1,OpandoraKeyIndex.KEY_VOL_DEC);
                        }
                    }
                    return false;
                }
                readSwcKeyInfo(pData, size);
                break;
            case 0x21:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23_ARRIZO5_EV){
                    return false;
                }
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCandata.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCandata, pData[1]);
                break;
            case 0x22:
                readRearRadarInfo(pData, size);
                break;
            case 0x23:
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x24:
                readBasicInfo(pData, size);
                break;
            case 0x29:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO_GX
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23_ARRIZO5_EV) {
                    return false;
                }
                readAngleInfo(pData, size);
                break;
            case 0x30:
                readVersionInfo(pData, size);
                break;
            case 0x40:
            case 0x41:
                ReadSettingInfo(pData, size);
                break;
            case 0x50:
                readDriveMode(pData,size);
                break;
            case 0x60:
                if( (pData[7] & 0xff) % 3 == 0) {
                    readTimeInfo(pData, size);
                }
                break;
            case (byte)0x4A: //uds检测
                readUdsCmd(pData,size);
                break;
            case 0xA6:
                readTimeInfo_0xA6(pData,size);
                break;
            case 0x7D:
                //售后20200727
                //睿志诚_车辆信息_串口通讯协议V3.4.pdf 实现左右转向检测
                //有些车不支持360左右视图 但是又有转向信息，需要增加开关判断
                readCarInfo(pData,size);
                if(mLeftRightCheck!=1){
                    return false;
                }
                //处理 灯光信息里面的左右转向
                if(pData[2]==0x01){
                    //左 转向
                    if(Util.getData(pData[3],4,4)==1){
                        is_left_turn=true;
                        sendStringCmd("A70111");
                        sendStringCmd("A70103");
                        handle360Video(true);
                        handler360.removeMessages(CLOSE_360);

                    }else {
                        is_left_turn=false;
                        if(!is_right_turn){
                            handler360.sendEmptyMessageDelayed(CLOSE_360,5000);
                        }
                    }
                    //右转向
                    if(Util.getData(pData[3],3,3)==1){
                        is_right_turn=true;
                        sendStringCmd("A70111");
                        sendStringCmd("A70104");
                        handle360Video(true);
                        handler360.removeMessages(CLOSE_360);
                    }else {
                        is_right_turn=false;
                        if(!is_left_turn){
                            handler360.sendEmptyMessageDelayed(CLOSE_360,5000);
                        }
                    }

                }
                break;
            case 0x4B:
                readAirCheck(pData,size);
                break;
            default:
                break;
        }
        return false;
    }
    private SelfTestData mSelfTestData;
    private void initSeltTest() {
        mSelfTestData = new SelfTestData();
        mSelfTestData.buttonText = new ArrayList<>();
        mSelfTestData.hasButton = new ArrayList<>();
    }
    private void readAirCheck(byte[] pData, int size){
        if( Util.getData(pData[2],0) == 1 && Util.getData(pData[3],0) == 1) {
            mSelfTestData.isSelfTest = true;
            Util.goToFragment(mServiceContext, SelfTestFragment.class.getName());

            if(mSelfTestData.buttonText.size() != 0){
                mSelfTestData.buttonText.clear();
                mSelfTestData.hasButton.clear();
            }
        }else if(Util.getData(pData[2],0) == 0 && Util.getData(pData[3],0) == 1){
            mSelfTestData.isSelfTest = false;
            Util.goToFragment(mServiceContext, SelfTestFragment.class.getName());
            if(mSelfTestData.buttonText.size() != 0){
                mSelfTestData.buttonText.clear();
                mSelfTestData.hasButton.clear();
            }
            int mError = (pData[1] & 0xff) - 2;
            if(  mError != 0 ) {
                for(int i=0; i< mError; i ++){
                    int data = pData[4 + i] & 0xff;
                    mSelfTestData.buttonText.add(String.format("%02d",data));
                    mSelfTestData.hasButton.add(true);
                }
            }
            mCandata.setRefreshType(CanBaseData.CanSelfTest);
            NotifyUI(mCandata, 0);
        } else {
            if (isAppTopRunning("com.hcn.autocan")) {
                CanApp.GetInstance().getActivity().finish();
            }
        }
    }

    @Override
    public SelfTestData getAirSelfTest() {
        return mSelfTestData;
    }

    @Override
    public void RequestEvery200ms() {
        // TODO Auto-generated method stub
        if (!isSameSpeed) {
            isSameSpeed = true;
            Settings.System.putInt(mServiceContext.getContentResolver(), KEY_CAR_SPEED_VALUE, carSpeed);
        }
    }

    private static final String KEY_CAR_SPEED_VALUE = "car_speed_value";
    private int carSpeed = 0;
    private boolean isSameSpeed = true;
    private void readCarInfo(byte[] pData, int size){
        if(pData[2]==0x03){
            int speed = Util.get2byteToInt(pData[4],pData[3]) / 100;
            if(speed != carSpeed){
                carSpeed = speed;
                isSameSpeed = false;
            }
        }
    }

    private void readTimeInfo(byte[] pData,int size){
        int hour = (pData[5] & 0xff);
        int minute = (pData[6] & 0xff);
        setSystemTime(hour,minute);
    }

    private void readTimeInfo_0xA6(byte[] pData,int size){
        int hour = Util.getData(pData[5],0,6);
        int minute = (pData[6] & 0xff);
        setSystemTime(hour,minute);
    }

    private void setSystemTime(int hour, int minute){
        Calendar mCalendar = Calendar.getInstance();
        mCalendar.set(Calendar.HOUR_OF_DAY,hour);
        mCalendar.set(Calendar.MINUTE, minute);
        long timeMills = mCalendar.getTimeInMillis();
        SystemClock.setCurrentTimeMillis(timeMills);
    }

    private void readDriveMode(byte[] pData,int size){
        if( (pData[2] & 0xff) != 0x01 && (pData[2] & 0xff) != 0x02){
            return;
        }
        if( (pData[2] & 0xff) != mDriveMode ){
            mDriveMode = (pData[2] & 0xff);
            if(mDriveMode == 1) {
                nCanMessageWindow.strWarning = getStr(R.string.hw_jh_drive_mode) + getStr(R.string.mode_2);
            }else if(mDriveMode == 2){
                nCanMessageWindow.strWarning = getStr(R.string.hw_jh_drive_mode) + getStr(R.string.mode_1);
            }
            nCanMessageWindow.RefreshWithoutTimeout();
        }
    }

    @Override
    public void handleSWCPress(int keycode) {

    }

    private boolean isGetRepose = false;
    private final String ACTION_VOLUMD_CHANGE_AUTO = "android.intent.action.VolumdChangeAuto";
    private final String AUTO_KEY_VOLUMD_CHANGE_INDEX = "autokey.VolumdChangeIndex";
    private boolean isHasAutoLock = true;
    private boolean isHasMorror = true;
    private boolean isHasWelcomeLight = true;
    private boolean isHaskeyLock = true;
    private void readUdsCmd(byte[] pData, int size){
        if( (pData[2] & 0xff) == 0x01
                || (pData[2] & 0xff) == 0x18 && (pData[3] & 0xff) == 0x03 ){ //重启
            reBoot();
        }else if( (pData[2] & 0xff) == 0x15 && (pData[3] & 0xff) == 0x03){
            PerformSWCKey(OpandoraKeyIndex.KEY_POWER);
        }else if( (pData[2] & 0xff) == 0x16 && (pData[3] & 0xff) == 0x03){
            int index = pData[4] & 0xFF;
            AudioManager mAudioManager = (AudioManager) mServiceContext.getSystemService(Context.AUDIO_SERVICE);
            mAudioManager.setStreamVolume(AudioManager.STREAM_MUSIC, index, 0);
            mServiceContext.sendBroadcast(new Intent(ACTION_VOLUMD_CHANGE_AUTO).putExtra(AUTO_KEY_VOLUMD_CHANGE_INDEX, index));
        }else if( (pData[2] & 0xff) == 0x11 && (pData[3] & 0xff) == 0x03){
            if( (pData[4] & 0xff) == 0x02){
                Util.setAudioBalance(0,0,0,0);
            }else if( (pData[4] & 0xff) == 0x01){
                Util.setAudioBalance(10,0,0,0);
            }
        } else if( (pData[2] & 0xff) == 0x12 && (pData[3] & 0xff) == 0x03){
            if( (pData[4] & 0xff) == 0x02){
                Util.setAudioBalance(0,0,0,0);
            }else if( (pData[4] & 0xff) == 0x01){
                Util.setAudioBalance(0,10,0,0);
            }
        } else if( (pData[2] & 0xff) == 0x13 && (pData[3] & 0xff) == 0x03){
            if( (pData[4] & 0xff) == 0x02){
                Util.setAudioBalance(0,0,0,0);
            }else if( (pData[4] & 0xff) == 0x01){
                Util.setAudioBalance(0,0,10,0);
            }
        } else if( (pData[2] & 0xff) == 0x14 && (pData[3] & 0xff) == 0x03){
            if( (pData[4] & 0xff) == 0x02){
                Util.setAudioBalance(0,0,0,0);
            }else if( (pData[4] & 0xff) == 0x01){
                Util.setAudioBalance(0,0,0,10);
            }
        } else if((pData[2] & 0xff) == 0x17 && (pData[3] & 0xff) == 0x03){
            PerformSWCKey(OpandoraKeyIndex.KEY_BAND);
            PerformSWCKey(OpandoraKeyIndex.KEY_SCAN);
        } else if((pData[2] & 0xff) == 0xff){
            if( (pData[3] & 0xff) == 0x01){
                sendPartNumber();
            }else if(((pData[3] & 0xff) == 0x02)){
                sendSupplierCode();
            }else if((pData[3] & 0xff) == 0x03){
                sendECUCode();
            }else if((pData[3] & 0xff) == 0x04){
                sendECUSoftCode();
            }else if((pData[3] & 0xff) == 0x05){
                sendECUSystemCode();
            }else if((pData[3] & 0xff) == 0x09){
                sendDeviceId();
            }else if((pData[3] & 0xff) == 0x0A){
                sendRadioStatus();
            }else if((pData[3] & 0xff) == 0xAA){
                sendErrorCode();
            }else if((pData[3] & 0xff) == 0xFF){
                sendECUSystemCode();
                sendECUSoftCode();
                sendECUCode();
                sendSupplierCode();
                sendPartNumber();
                sendBrightNess();
                sendDeviceId();
                sendRadioStatus();
                sendErrorCode();
            }
        }else if((pData[2] & 0xff) == 0x16){
            if( (pData[3] & 0xff) == 0x03){
                if((pData[4] & 0xff) <= 40 ) {
                    setSystemVolume((pData[4] & 0xff));
                }
            }
        }else if((pData[2] & 0xff) == 0xEA){
            isGetRepose = true;
            switchLanguage(Util.getData(pData[5],0,4));

            if(item_auto_lock != null){
                isHasAutoLock = Util.getData(pData[7],1) == 1;
                item_auto_lock.setVisible(Util.getData(pData[7],1) == 1);
            }
            if( item_rearview_morror_fold != null){
                isHasMorror = Util.getData(pData[7],2) == 1;
                item_rearview_morror_fold.setVisible(Util.getData(pData[7],2) == 1);
            }

            initSetting();
            mCandata.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCandata, 0);
        }else if((pData[2] & 0xff) == 0xF0){
            isGetRepose = true;
            if( (pData[3] & 0xff) == 0x02 ){

                //initSetting();
                if(item_welcome_light != null){
                    isHasWelcomeLight = Util.getData(pData[5],3) == 1;
                    item_welcome_light.setVisible(Util.getData(pData[5],3) == 1);
                }

                if( item_keyLock != null ){
                    isHaskeyLock = Util.getData(pData[5],4) == 1;
                    item_keyLock.setVisible(Util.getData(pData[5],4) == 1);
                }

                initSetting();
                mCandata.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCandata, 0);
            }
        }
    }

    private void switchLanguage(int data){
        String strLocaleL;
        String curCurrent = CurrentSettingLang;
        switch (data){
            case 0x00:
                strLocaleL = "zh-Hans-CN";
                break;
            case 0x01:
                strLocaleL = "en-US";
                break;
            case 0x02:
                strLocaleL = "ru-RU";
                break;
            case 0x03:
                strLocaleL = "ar-AE";
                break;
            case 0x04:
                strLocaleL = "pt-PT";
                break;
            case 0x05:
                strLocaleL = "fa";
                break;
            case 0x06:
                strLocaleL = "es";
                break;
            case 0x07:
                strLocaleL = "it";
                break;
            case 0x08:
                strLocaleL = "tur";
                break;
            case 0x09:
                strLocaleL = "UA";
                break;
            default:
                strLocaleL = "zh-Hans-CN";
                break;
        }
        String strLang = getSystemLanguageStr(strLocaleL);
        if(!curCurrent.equals(strLang)) {
            LocaleList local_lists = LocaleList.forLanguageTags(strLang);
            Util.setLanguage(local_lists);
            Settings.System.putString(mServiceContext.getContentResolver(),
                    "system_locales", CurrentSettingLang);
        }
    }

    private String getSystemLanguageStr(String language){

        //如果获取的默认设置为空的，由于配置人员失误忘记配置的情况
        if(CurrentSettingLang == null || CurrentSettingLang.length() == 0){
            CurrentSettingLang += language + ",";
            return CurrentSettingLang;
        }

        //如果写入的跟第一个语言是一样的就直接返回，无需修改
        if( language.equals(CurrentSettingLang.split(",")[0])){
            return CurrentSettingLang;
        }
        //如果当前列表包含这个语言，直接把字符串删除，放到第一位
        if(CurrentSettingLang.contains(language)){
            CurrentSettingLang = CurrentSettingLang.replace("," + language,"");
            CurrentSettingLang = language + "," + CurrentSettingLang;
            return CurrentSettingLang;
        }else {
            //如果没有包含先把语言加到第一位
            //其次语言种类超过四种，就把不是设置里面的语言删除
            CurrentSettingLang = language + "," + CurrentSettingLang;
            if(CurrentSettingLang.split(",").length > 4){
                String[] strArr = CurrentSettingLang.split(",");
                //如果配置列表为空的情况下，超过四个语言直接去掉最后的
                //一般不是配置失误不会为空，防止配置为空导致的闪退问题
                if(strSettingLang == null || strSettingLang.length() == 0){
                    CurrentSettingLang = CurrentSettingLang.replace("," + strArr[4], "");
                }else {
                    for(int i = 1;i < strArr.length;i++){
                        if(!strSettingLang.contains(strArr[i])) {
                            CurrentSettingLang = CurrentSettingLang.replace("," + strArr[i], "");
                        }
                    }
                }
            }
            return CurrentSettingLang;
        }
    }

    private void reBoot() {
        try {
            Intent i = new Intent(Intent.ACTION_REBOOT);
            i.putExtra("nowait", 1);
            i.putExtra("interval", 1);
            i.putExtra("window", 0);
            mServiceContext.sendBroadcast(i);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 捷途 通过转向判断切全景逻辑：转向灯是 开关 开关 状态持续发送给主机。主机接收到关不能马上退出，而是延时五秒才退出。
     *
     */
    private final int CLOSE_360=1;
    Handler handler360=new Handler(){
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch(msg.what){
                case CLOSE_360:
                    sendStringCmd("A70110");
                    handle360Video(false);
                    break;
            }
        }
    };

    public void handleSWCPress(byte[] pData) {
        if(mCurrentSWCKeyCode != 0
                ||mbSWCLongPress==true){
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (pData[2]) {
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
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1){
                    if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    }else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                    }
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }

                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x10:
                if(Util.isPort()) {
                    Util.goToBand(mServiceContext);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                }
                break;
            case 0x11:
                if(Util.isPort()) {
                    Util.goToBand(mServiceContext);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                }
                break;
            case 0x12:
                //前装定制项目，power 键不复合静音功能。短按适配为 power 功能
                if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed
                        || CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_CHERY_23ARRIZO5
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24ARRIZO5){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                break;
            case 0x19://set
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x20:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x24:
//            	if(Util.isPort()) {
//            		 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE
//            				 || BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
//    	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
//    	        	 }else {
//    	        		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
//    	        	 }
//            	}else {
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
//            	}
                break;
            case 0x25:
                if(Util.isPort()) {
                    Util.goToBand(mServiceContext);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                }
                break;
            case 0x26:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x27://Link
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){
                    Util.JumpToApp(mContext,"net.easyconn","net.easyconn.ui.StandMainActivity"); //跳转到亿连
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }
                break;
            case 0x28:
                if(Util.isPort()) {
                    if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X_low
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X_low_International) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    }else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                    }
                }else {
                    if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){
                        if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
                                BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
                            mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                        }
                    }else {
                        if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE) {
                            mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                        }else if( BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
                            mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                        }else if(BTinfo2.bt_status==BTinfo2.CALL_STATE_INCALL){
                            mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                        }
                    }
                }
                break;
            case 0x29:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x2A:  //DISP
                mCurrentSWCKeyCode =  K_BACKLIGHT;
//                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
//                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x2E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x2F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
    private int press_type = -1;
    private int release_type = -1;

    @Override
    public void handleSWCRelease(int keycode) {
        if (mCurrentSWCKeyCode == 0
                || this.press_type != release_type) {
            return;
        }

        if (!mbSWCLongPress) {
            if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23ARRIZO5
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24ARRIZO5){
                PerformSWCKey(mCurrentSWCKeyCode);
            }else {
                if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
                } else {
                    PerformSWCKey(mCurrentSWCKeyCode);
                }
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


    String old_title="";
    String old_artist="";
    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
                             int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
                             String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_15Ruihu5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1
            /*||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed*/ ) {
            //售后20220214 屏蔽掉 22款瑞虎的USB信息。
            //不支持媒体字符串信息0x70,0x71
            return;
        }
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if (mTitle != null) {
            if (mTitle.length() > 23) {
                mTitle = mTitle.substring(0, 22) + "...";
            }
        }
        int length_title = 0;
        try {
            length_title = mTitle.getBytes("UTF-8").length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        byte[] title_arr = new byte[length_title + 3];
        for (int index = 0; index < title_arr.length; index++) {
            title_arr[index] = (byte) 0x00;
        }
        title_arr[0] = (byte) 0x70;
        title_arr[1] = (byte) (length_title + 1);
        title_arr[2] = 0x12;
        if(!old_title.equals(mTitle)&&mTitle!=null) {
            Log.i(TAG,"length_title arr "+length_title);
            Log.i(TAG,"title length  "+mTitle.length());
            sendSrcCmdByCharSet(title_arr, mTitle, 3, "UTF-8");
        }
        old_title=mTitle;
        title_arr = null;

        int len_atist = 0;
        if (mArtist != null) {
            if (mArtist.length() > 23) {
                mArtist = mArtist.substring(0, 22) + "...";
            }
        }
        try {
            len_atist = mArtist.getBytes("UTF-8").length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        byte[] mArtistArr = new byte[len_atist + 3];
        for (int index = 0; index < mArtistArr.length; index++) {
            mArtistArr[index] = (byte) 0x00;
        }
        mArtistArr[0] = (byte) 0x71;
        mArtistArr[1] = (byte) (len_atist + 1);
        mArtistArr[2] = 0x12;

        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if(!old_artist.equals(mArtist)&&mArtist!=null) {
            Log.i(TAG,"mArtist   "+mArtist);
            sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "UTF-8");
        }
        old_artist=mArtist;
        mArtistArr = null;
    }

    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        byte[] pData = new byte[10];
        String sendData = null;
        if(RadioInfoData.RadioInfo_band == 0){//FM1
            pData[4] = 0x01;
            if(RadioInfoData.RadioInfo_Freq >= 10000){
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
            }else{
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        }else if(RadioInfoData.RadioInfo_band == 1){//FM2
            pData[4] = 0x02;
            if(RadioInfoData.RadioInfo_Freq >= 10000){
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
            }else{
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        }else if(RadioInfoData.RadioInfo_band == 2){//FM3
            pData[4] = 0x03;
            if(RadioInfoData.RadioInfo_Freq >= 10000){
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" ";
            }else{
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+"  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        }else if(RadioInfoData.RadioInfo_band == 3){//AM1
            pData[4] = 0x11;
            sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
        }else if(RadioInfoData.RadioInfo_band == 4){//AM2
            pData[4] = 0x12;
            sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum)+" " + RadioInfoData.RadioInfo_Freq;
        }
        pData[0] = (byte) 0xC0;
        pData[1] = (byte) 0x08;
        pData[2] = (byte) 0x01;
        pData[3] = (byte) 0x01;

        pData[5] = (byte) (RadioInfoData.RadioInfo_Freq &0xFF);
        pData[6] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8)&0xFF);
        pData[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
        pData[8] = 0x00;
        pData[9] = 0x00;

        if (mCurMode == AppMode.TUNER) {
            sendCmdToCan(pData, pData.length);
        }
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1){
            //仪表音量显示信息
            return;
        }
        if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual){
            if(vol >= 0 && vol <= 28){
                byte[] volData = new byte[3];
                volData[0] = (byte) 0xC4;
                volData[1] = (byte) 0x01;
                volData[2] = (byte) vol;
                sendCmdToCan(volData, 3);
            }
        }else {
            if(vol >= 0 && vol <= 31){
                byte[] volData = new byte[3];
                volData[0] = (byte) 0xC4;
                volData[1] = (byte) 0x01;
                volData[2] = (byte) vol;
                sendCmdToCan(volData, 3);
            }
        }
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    private int preMinute = -1;
    Time time = null;
    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        time=new Time();
        time.setToNow();
        if( time.second%5==0){
            sendCarType();

            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23ARRIZO5
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia){

                if(!isGetRepose) {
                    sendStringCmd("90014A"); //一直发送直到回复 0xEA
                }
            }

        }

        if(time.second % 30 == 0){
            if(item_air_mode != null ){
                if(item_air_mode.getItemIndex() == 0 ){
                    sendStringCmd("C602FE00");
                }else {
                    sendStringCmd("C602FE01");
                }
            }
        }

        if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed) {
            return;
        }

        Calendar mCalendar=Calendar.getInstance();
        if(time.second % 5 == 0){
            ContentResolver cv = null;
            String strTimeFormat = null;
            cv = CanApp.GetInstance().getContentResolver();
            strTimeFormat = android.provider.Settings.System.getString(cv,
                    android.provider.Settings.System.TIME_12_24);
            int timeFormat = 0;
            if (strTimeFormat != null && strTimeFormat.equals("24")) {
                timeFormat = 0x00;
            } else {
                timeFormat = 1;
            }
            preMinute = mCalendar.get(Calendar.MINUTE);
            byte[] data = new byte[9];
            data[0] = (byte) 0xA6;
            data[1] = (byte) 0x07;
            data[2] = (byte) (time.year - 2000);
            data[3] = (byte) (time.month + 1);
            data[4] = (byte) time.monthDay;
            if (timeFormat==1) { //12
                data[5] = (byte) ((mCalendar.get(Calendar.HOUR_OF_DAY)) | 0x80);
            } else { //24
                data[5] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
            }
            data[6] = (byte) mCalendar.get(Calendar.MINUTE);
            data[7] = (byte) 0x00;
            data[8] = (byte) 0x00;
            sendCmdToCan(data, data.length);
        }
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1){
            //媒体源信息
            return;
        }
        byte[] pData = new byte[10];
        pData[0] = (byte) 0xC0;
        pData[1] = (byte)0x08;
        switch (mCurMode) {
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.MUSIC:
            case AppMode.VIDEO://usb
                pData[2] = 0x08;
                break;
            case AppMode.DVD:
                break;
            case AppMode.NAVI:
                break;
            case AppMode.AUX:
                pData[2] = 0x07;
                break;
            case AppMode.FRONT_AUX:
                break;
            case AppMode.TV:
                break;
            case AppMode.BTA2DP:
                pData[2] = 0x0B;
                break;
            case AppMode.BTHFP:
                break;
            case AppMode.IPOD:
                pData[2] = 0x06;
                break;
            case CanDataBaseDecorder.POWER_OFF:
                pData[2] = 0x00;
                break;
            default:
                return;
        }
        for(int i=3; i<10; i++){
            pData[i] = 0;
        }
        sendCmdToCan(pData, pData.length);
    }



    private int old_state;
    @SuppressWarnings("deprecation")
    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_15Ruihu5
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1){
            //不支持电话状态
            return;
        }
        Log.i(TAG,"BtInfo "+BTinfo2.bt_status);
//        if(type == 4){
        String text = BTinfo.mBTCALLNumber;
        int len = 0;
        if(text != null) {
            len = text.getBytes().length;
        }
        byte[] phoneState = new byte[5+len];
        phoneState[0] = (byte)0xC5;
        phoneState[1] = (byte) (len+2);//checksum remove

        switch(BTinfo2.bt_status){
            case BTinfo2.CALL_STATE_FREE:
                phoneState[2] = (byte)0x00;
                if(mInCallThread != null){
                    isInCall = false;
                    mInCallTime = 0;
                    mInCallThread = null;
                }
                break;
            case BTinfo2.CALL_STATE_RINGING:
                phoneState[2] = (byte)0x01;
                break;
            case BTinfo2.CALL_STATE_DIALING:
                phoneState[2] = (byte)0x03;
                break;
            case BTinfo2.CALL_STATE_INCALL:
                if(mInCallThread == null) {
                    phoneState[2] = (byte) 0x02;
                    mInCallThread = new InCallTimeThread();
                    isInCall = true;
                    mInCallThread.start();
                }
                break;
            default:
                phoneState[2] = (byte)0x00;
                break;
        }
        phoneState[3] = 0x01;

        if(len != 0){
            for(int i =0; i< len; i++){
                phoneState[4+i] = text.getBytes()[i];
            }
        }
            /*
            for(int j=0; j<phoneState.length-1; j++){// checksum
                phoneState[phoneState.length -1] += phoneState[j];
            }
                phoneState[phoneState.length -1] = (byte)(phoneState[phoneState.length -1]^0xFF);
                */
        //        }
        if(old_state != BTinfo2.bt_status) {
            sendCmdToCan(phoneState, phoneState.length);
        }
        old_state = BTinfo2.bt_status;


    }
    private byte [] phoneArr=null;

    Thread mInCallThread = null;
    long mInCallTime = 0;
    boolean isInCall = false;
    private class InCallTimeThread extends Thread{
        @Override
        public void run() {
            // TODO Auto-generated method stub
            super.run();
            while(isInCall){
                byte[] data = new byte[6];
                data[0] = (byte) 0xC3;
                data[1] = (byte) 0x04;
                data[2] = (byte) (mInCallTime % 60);
                data[3] = (byte) ((mInCallTime/60) % 60);
                data[4] = (byte) ((mInCallTime/3600) % 24);
                data[5] = (byte) ((mInCallTime/3600) / 24);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();

                }
                sendCmdToCan(data, data.length);
                mInCallTime ++;
            }
        }
    }

    /**========private method =================*/

    private void readSwcKeyInfo(byte[] pData, int size){
        if((pData[2]&0xff) == 0x2C) {   //TUNE+旋钮
            goToOffset(1, OpandoraKeyIndex.KEY_SEEK_DOWN);
        }else if((pData[2]&0xff) == 0x2D) {
            goToOffset(1, OpandoraKeyIndex.KEY_SEEK_UP);
        }else {

            release_type = 1;
            if ((pData[3] & 0xff) == 1) {
                press_type = 1;
                handleSWCPress(pData);
            } else if ((pData[3] & 0xff) == 0) {
                handleSWCRelease(mCurrentSWCKeyCode);
            }

        }
    }

    private void ReadAirInfo(byte[] pData, int size) {
        if (1 == Util.getData(pData[2], 7, 7)) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }

        air_obj.AC(Util.getData(pData[2],6,6));

        if (Util.getData(pData[2], 4, 5) == 0) {
            air_obj.cycleMode(2);
        } else {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2],3,3));
        air_obj.dual(Util.getData(pData[2],2,2));
        air_obj.rearDisFog(Util.getData(pData[2], 1, 1));
        air_obj.setPTC(Util.getData(pData[3], 7));
        air_obj.frontDisFog(Util.getData(pData[2], 0, 0));
        air_obj.windMode(dealWindMode(pData[3]));
        if( (pData[3] & 0xff) == 6) {
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
                air_obj.frontDisFog(1);
            }else {
                air_obj.maxFront(1);
            }
        }else {
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
                air_obj.frontDisFog(0);
            }else {
                air_obj.maxFront(0);
            }
        }
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom){
            air_obj.windLevelMax(4);
        }else {
            air_obj.windLevelMax(7);
        }
        air_obj.GlassFrontGlass(Util.getData(pData[4],6));
        air_obj.windLevel(Util.getData(pData[4],0,3));

        if( air_obj.getWind_level() > 0){
            air_obj.airPower(1);
        }else {
            air_obj.airPower(0);
        }
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_X70) {
            air_obj.setLeftTemp((pData[5] & 0xFF) +getStr(R.string.hw_haval_air_level));
            air_obj.setRightTemp((pData[6] & 0xFF) +getStr(R.string.hw_haval_air_level));
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
            air_obj.setLeftTemp(getLevelTemp(pData[5] & 0xff));
            air_obj.setRightTemp(getLevelTemp(pData[6] & 0xff));
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia){
            air_obj.setLeftTemp(getFaLevelTemp(pData[5] & 0xff));
            air_obj.setRightTemp(getFaLevelTemp(pData[6] & 0xff));
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom) {
            air_obj.setLeftTemp((pData[5] & 0xFF) +getStr(R.string.HWN_GearUnit));
            air_obj.setRightTemp((pData[6] & 0xFF) +getStr(R.string.HWN_GearUnit));
        } else {
            air_obj.setLeftTemp(getTemp(pData[5] & 0xFF));
            air_obj.setRightTemp(getTemp(pData[6] & 0xFF));
        }

        if(pData[1] >= 6){
            air_obj.leftChairHeat(Util.getData(pData[7],6,7));
            air_obj.rightChairHeat(Util.getData(pData[7],4,5));
            if(CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom) {
                air_obj.leftChairWind(Util.getData(pData[7], 2, 3));
                air_obj.rightChairWind(Util.getData(pData[7], 0, 1));
            }
        }

        if (CanApp.air_show &&
                ((air_obj.getPowerFlag() > 0) || (air_obj.getWind_level() > 0))) {

            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private String getTemp(int data) {
        String tDataStr = "";
        if(data == 0) {
            tDataStr = "LO";
        }else if(data == 30) {
            tDataStr = "HI";
        }else if(data < 30) {
            tDataStr = data*0.5f + 17.5 + "℃";
        }else {
            tDataStr = "_._";
        }
        return tDataStr;
    }

    private String getLevelTemp(int data) {

        switch (data){
            case 0:
                return "1" + getStr(R.string.raise_rank);
            case 1:
            case 2:
                return "2" + getStr(R.string.raise_rank);
            case 3:
            case 4:
                return "3" + getStr(R.string.raise_rank);
            case 5:
            case 6:
                return "4" + getStr(R.string.raise_rank);
            case 7:
            case 8:
                return "5" + getStr(R.string.raise_rank);
            case 9:
            case 10:
                return "6" + getStr(R.string.raise_rank);
            case 11:
            case 12:
                return "7" + getStr(R.string.raise_rank);
            case 13:
            case 14:
                return "8" + getStr(R.string.raise_rank);
            case 15:
            case 16:
                return "9" + getStr(R.string.raise_rank);
            case 17:
            case 18:
                return "10" + getStr(R.string.raise_rank);
            case 19:
            case 20:
                return "11" + getStr(R.string.raise_rank);
            case 21:
            case 22:
                return "12" + getStr(R.string.raise_rank);
            case 23:
            case 24:
                return "13" + getStr(R.string.raise_rank);
            case 25:
            case 26:
                return "14" + getStr(R.string.raise_rank);
            case 27:
            case 28:
            case 29:
                return "15" + getStr(R.string.raise_rank);
            default:
                return "16" + getStr(R.string.raise_rank);
        }
    }

    private String getFaLevelTemp(int data) {

        switch (data){
            case 0:
                return getStr(R.string.raise_chery_level_1);
            case 1:
            case 2:
                return getStr(R.string.raise_chery_level_2);
            case 3:
            case 4:
                return getStr(R.string.raise_chery_level_3);
            case 5:
            case 6:
                return getStr(R.string.raise_chery_level_4);
            case 7:
            case 8:
                return getStr(R.string.raise_chery_level_5);
            case 9:
            case 10:
                return getStr(R.string.raise_chery_level_6);
            case 11:
            case 12:
                return getStr(R.string.raise_chery_level_7);
            case 13:
            case 14:
                return getStr(R.string.raise_chery_level_8);
            case 15:
            case 16:
                return getStr(R.string.raise_chery_level_9);
            case 17:
            case 18:
                return getStr(R.string.raise_chery_level_10);
            case 19:
            case 20:
                return getStr(R.string.raise_chery_level_11);
            case 21:
            case 22:
                return getStr(R.string.raise_chery_level_12);
            case 23:
            case 24:
                return getStr(R.string.raise_chery_level_13);
            case 25:
            case 26:
                return getStr(R.string.raise_chery_level_14);
            case 27:
            case 28:
            case 29:
                return getStr(R.string.raise_chery_level_15);
            default:
                return getStr(R.string.raise_chery_level_16);
        }
    }

    private int dealWindMode(int data) {
        switch (data) {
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

    private int mPreCarDetail = -1;
    private void readBasicInfo(byte[] pData, int size){//door
        mCandata.mREV = Util.getData(pData[3], 0);
        if(mPreCarDetail == -1){
            mPreCarDetail = Util.getData(pData[2], 2,7);
        }else{
            if(mPreCarDetail == Util.getData(pData[2], 2,7)){
                return;
            }else{
                mPreCarDetail = Util.getData(pData[2], 2,7);
            }
        }

        //门状态
        mDoorView.mFront = Util.getData(pData[2], 2);
        mDoorView.mRear = Util.getData(pData[2], 3);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5);

        int nIsHasOneOpen = mDoorView.mRear + mDoorView.mFront
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            mDoorView.RefreshWithoutTimeout();
        }
    }

    private void readAngleInfo(byte[] pData, int size){
        int eps = 0;
        int direction;
        int data = Util.get2byteToInt(pData[3], pData[2]);

        if (data < 0x8000) {
            direction = -1;
            eps = (int) (0x8000 - data)/161;
        } else {
            direction = 1;
            eps = (int) (data - 0x8000)/161;
        }
        if(eps > 54){
            eps = 54;
        }
        Log.e("XYG", "esp = "+eps);
        if(mbackCarStatus == START) {
            CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
        }

    }

    public void readVersionInfo(byte[] pData, int size){

        if((pData[1]+2) > size) {
            return;
        }

        String isoString = "";
        try {
            isoString = new String(pData, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        isoString = isoString.substring(2, 1+pData[1]);//pData[2}~pData[2+length-1]
        mCandata.CanVersion = isoString;
        mCandata.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCandata, pData[1]);
    }

    private  ImageButton imgv=null;
    private LinearLayout layout_360_ctrl=null;
    private boolean is_dvr=false;
    class Ruihu5XOnClick implements RadarOnClick{
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.camera_change:
                {
                }
                break;

                case R.id.crtl_360_left:
                    sendStringCmd("A70103");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("A70104");
                    break;
                case R.id.crtl_360_vision_set:  //进入 退出 DVR 功能
                    if(is_dvr){
                        is_dvr=false;
                        sendStringCmd("A9020100");
                    }else {
                        is_dvr=true;
                        sendStringCmd("A9020101");
                    }

                    mHandler.removeMessages(UPDATE_UI);
                    mHandler.sendEmptyMessage(UPDATE_UI);
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("A70102");
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("A70101");
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    if(is_dvr){ //exit dvr
                        sendStringCmd("A9020100");
                    }
                    handle360Video(false);
                    sendStringCmd("A70110");
                    is_dvr=false;
                    mHandler.removeMessages(UPDATE_UI);
                    mHandler.sendEmptyMessage(UPDATE_UI);
                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON=2;
    private static final int UPDATE_UI=1;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch(msg.what)
        {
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
            case UPDATE_UI:
                Button crtl_360_vision_set =(Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                crtl_360_vision_set.setVisibility(View.GONE );
                if(AutoCanBusType.eCBT_RAISE_CHERY_X70==CanApp.getCanBusType()){
                    crtl_360_vision_set.setVisibility(View.VISIBLE);
                    if(is_dvr){
                        crtl_360_vision_set.setText(R.string.exit_dvr);
                    }else{
                        crtl_360_vision_set.setText(R.string.start_dvr);
                    }
                }
                break;
        }
    }

    @Override
    public void sendStringCmd(String str) {
        byte [] cmdArr=null;
        cmdArr=ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr,cmdArr.length);
        cmdArr=null;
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
    public boolean callBackOnTouch(View v, MotionEvent event) {
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020001");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020000");
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020101");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020100");
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020201");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020200");
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020301");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020300");
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(air_obj.getCycleMode() == 1) {   //内循环
                        sendStringCmd("A8020501");  //外循环
                    }else {
                        sendStringCmd("A8020401");
                    }
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    if(air_obj.getCycleMode() == 1) {
                        sendStringCmd("A8020500");
                    }else {
                        sendStringCmd("A8020400");
                    }
                }
                break;
            case R.id.air_set_chery_wind_up:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021201");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021200");
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020701");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020700");
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020801");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020800");
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020901");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020900");
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020A01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020A00");
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020B01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020B00");
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020C01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020C00");
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020D01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020D00");
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020E01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020E00");
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020F01");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020F00");
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021001");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021000");
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021101");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021100");
                }
                break;
            case R.id.air_set_max_front:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021201");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021200");
                }
                break;
            case R.id.air_set_ptc:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021301");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021300");
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021401");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021400");
                }
                break;
            case R.id.air_set_fornt_heat:
            case R.id.air_set_chery_front_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8020601");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8020600");
                }
                break;
            case R.id.air_set_left_heat:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        if(air_obj.getLeftChairHeat() == 0){
                            sendStringCmd("A8021704");
                        }else if(air_obj.getLeftChairHeat() == 1){
                            sendStringCmd("A8021701");
                        }else if(air_obj.getLeftChairHeat() == 2){
                            sendStringCmd("A8021702");
                        }else {
                            sendStringCmd("A8021703");
                        }
                    }
                }else {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        sendStringCmd("A8021501");
                    }else if (event.getAction() == MotionEvent.ACTION_UP) {
                        sendStringCmd("A8021500");
                    }
                }
                break;
            case R.id.air_set_right_heat:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        if(air_obj.getRightChairHeat() == 0){
                            sendStringCmd("A8021804");
                        }else if(air_obj.getRightChairHeat() == 1){
                            sendStringCmd("A8021801");
                        }else if(air_obj.getRightChairHeat() == 2){
                            sendStringCmd("A8021802");
                        }else {
                            sendStringCmd("A8021803");
                        }
                    }
                }else {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        sendStringCmd("A8021601");
                    }else if (event.getAction() == MotionEvent.ACTION_UP) {
                        sendStringCmd("A8021600");
                    }
                }
                break;
            case R.id.air_set_left_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(air_obj.getLeftChairWind() == 3) {
                        sendStringCmd("A8021901");
                    }else if(air_obj.getLeftChairWind() == 0) {
                        sendStringCmd("A8021902");
                    }else if(air_obj.getLeftChairWind() == 1) {
                        sendStringCmd("A8021903");
                    }else if(air_obj.getLeftChairWind() == 2) {
                        sendStringCmd("A8021904");
                    }
                }
                break;
            case R.id.air_set_right_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(air_obj.getRightChairWind() == 3) {
                        sendStringCmd("A8021A01");
                    }else if(air_obj.getRightChairWind() == 0) {
                        sendStringCmd("A8021A02");
                    }else if(air_obj.getRightChairWind() == 1) {
                        sendStringCmd("A8021A03");
                    }else if(air_obj.getRightChairWind() == 2) {
                        sendStringCmd("A8021A04");
                    }
                }
                break;
            case R.id.air_set_front_glass:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("A8021901");
                }else if (event.getAction() == MotionEvent.ACTION_UP) {
                    sendStringCmd("A8021900");
                }
                break;
            default:
                break;
        }
        return super.callBackOnTouch(v, event);
    }

    private void readRearRadarInfo(byte[] pData, int size) {
        mRadarView.mRearLeft = getRadarLevel(pData[2]);
        mRadarView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarView.mRearMidRight = getRadarLevel(pData[4]);
        mRadarView.mRearRight = getRadarLevel(pData[5]);
        mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mRearRight = getRadarLevel(pData[5]);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual){
            mRadarView.mRearMidRight = getRadarLevel(pData[3]);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[3]);
        }

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadFrontRadarInfo(byte[] pData, int size) {

        mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
        mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
        mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3]);
        mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4]);
        mFrontRadarView.mFrontRight = getRadarLevel(pData[5]);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual){
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[3]);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[3]);
        }

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }

    }

    private int getRadarLevel(int data) {
        int radarData = 8;
        switch (data) {
            case 0:
                radarData=8;
                break;
            case 1:
                radarData=7;
                break;
            case 2:
                radarData=5;
                break;
            case 3:
                radarData=3;
                break;
            case 4:
                radarData=1;
                break;
            default:
                break;
        }
        return radarData;
    }

    private void ReadTempInfo(byte[] pData, int size){
        String unitStr = "";
        if (Util.getData(pData[2], 0) == 0) {
            unitStr = mServiceContext.getString(R.string.Centigrade);
        }else {
            unitStr = mServiceContext.getString(R.string.Fahrenheit);
        }
        if((pData[3]&0xff)==0xff){
            mCandata.outdoortemp="";
        }else {
            mCandata.outdoortemp = String.format("%.1f", (Util.get1byteToShort(pData[3]) * 0.5 - 55)) + unitStr;
        }
        mCandata.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCandata,0);
    }


    ISettingItem item_language = new SettingItem();
    ISettingItem item_setupdefence_hint = new SettingItem();
    ISettingItem item_emg_warn = new SettingItem();
    ISettingItem item_auto_lock = new SettingItem();
    ISettingItem item_front_light_delay = new SettingItem();
    ISettingItem item_daytime_light = new SettingItem();
    ISettingItem item_turnAVM = new SettingItem();
    ISettingItem item_AVM_animation = new SettingItem();
    ISettingItem item_vehicle_support_line = new SettingItem();
    ISettingItem item_overspeed_warning = new SettingItem();
    ISettingItem item_dashboard_backLight = new SettingItem();
    ISettingItem item_turn_assist_light = new SettingItem();
    ISettingItem item_auto_unlock = new SettingItem();
    ISettingItem item_elec_open_rear_d = new SettingItem();
    ISettingItem item_disp_power = new SettingItem();
    ISettingItem item_vlind_area_detect = new SettingItem();
    ISettingItem item_vehicle_road_deviate = new SettingItem();
    ISettingItem item_rearview_morror_fold = new SettingItem();
    ISettingItem item_gesture_detect = new SettingItem();
    ISettingItem item_gesture_sunroof = new SettingItem();
    ISettingItem item_follow_home = new SettingItem();
    ISettingItem item_turn_light = new SettingItem();
    ISettingItem item_welcome_function = new SettingItem();
    ISettingItem item_EPS_turn = new SettingItem();
    ISettingItem item_atmos_function = new SettingItem();
    ISettingItem item_airBlower_aheadOn = new SettingItem();
    ISettingItem item_airBlower_delayOff = new SettingItem();
    ISettingItem item_trunk_openLevel = new SettingItem();
    ISettingItem item_welcome_light = new SettingItem();
    ISettingItem item_keyLock = new SettingItem();
    ISettingItem item_atmosLight_modes = new SettingItem();
    ISettingItem item_musicalRhythm = new SettingItem();
    ISettingItem item_atmosLight_level = new SettingItem();
    ISettingItem item_atmosColor = new SettingItem();
    ISettingItem item_link_turnModes = new SettingItem();
    ISettingItem item_turnModes = new SettingItem();
    ISettingItem item_air_mode = new SettingItem();

    ISettingItem item_highLight_height = new SettingItem();
    ISettingItem item_wireless_charging = new SettingItem();
    ISettingItem item_fotget_phone = new SettingItem();
    ISettingItem item_lamp_assist = new SettingItem();
    ISettingItem item_esc = new SettingItem();
    ISettingItem item_auto_hold = new SettingItem();

    ISettingItem item_factory_reset = new SettingItem();
    //20 瑞虎8 新增设置项
    ISettingItem item_distance_warn_sys = new SettingItem();
    ISettingItem item_AutoParkingSystem=new SettingItem();
    ISettingItem item_FrontCrashWarningSystem = new SettingItem();
    ISettingItem item_auto_cruise_sys= new SettingItem();
    ISettingItem item_auto_cruise_sys_last_distance= new SettingItem();
    ISettingItem item_i_key_rear_door_open=new SettingItem();
    ISettingItem item_air_clean=new SettingItem();

    //21款小蚂蚁EQ1 新增设置项
    ISettingItem item_0xC701=new SettingItem();// 安全气囊
    ISettingItem item_0xC41087=new SettingItem();// 驾驶模式
    ISettingItem item_0xC41083=new SettingItem();// 续航里程
    ISettingItem item_0xC41085=new SettingItem();// 瞬时电耗
    ISettingItem item_0xC702=new SettingItem();// 长程续航
    //能量回收调节
    ISettingItem item_0xC703=new SettingItem();
    //疲劳驾驶设置
    ISettingItem item_0xC704=new SettingItem();
    //空调自动清洁
    ISettingItem item_0xC705=new SettingItem();
    //车内自动通风
    ISettingItem item_0xC706=new SettingItem();
    //cESC（驱动防滑）
    ISettingItem item_0xC707=new SettingItem();
    //eHAC（上坡辅助）
    ISettingItem item_0xC708=new SettingItem();
    //同步时间
    ISettingItem item_set_time = new SettingItem();
    //仪表设置时间
    ISettingItem item_car_set_time = new SettingItem();

    String[][] str_language = {
            {getStr(R.string.hw_gm_private_lang_ch), getStr(R.string.hw_gm_private_lang_eng)}
            , {"C6020000", "C6020001"}};


    String[][] str_setupdefence_hint = {
            {getStr(R.string.Chery_Trumpet), getStr(R.string.Chery_Light), getStr(R.string.Chery_Light_Trumpet)}
            , {"C6020100", "C6020101", "C6020102"}};

    String[][] str_setupdefence_hint_3X = {
            { getStr(R.string.Chery_Light), getStr(R.string.Chery_Light_Trumpet)}
            , { "C6020101", "C6020102"}};

    String[][] str_emg_warn = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020200", "C6020201"}};
    String[][] str_auto_lock = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020300", "C6020301"}};

    String[][] str_front_light_delay = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020400", "C6020401"}};

    String[][] str_daytime_light = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020500", "C6020501"}};
    String[][] str_turnAVM = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020600", "C6020601"}};
    String[][] str_AVM_animation = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020700", "C6020701"}};
    String[][] str_vehicle_support_line = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.RCheryStatic), getStr(R.string.RCheryStatic_Dynamic)}
            , {"C6020800", "C6020801", "C6020802"}};
    String[][] str_overspeed_warning = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.RChery30kmh), getStr(R.string.RChery35kmh), getStr(R.string.RChery40kmh),
                    getStr(R.string.RChery45kmh), getStr(R.string.RChery50kmh), getStr(R.string.RChery55kmh), getStr(R.string.RChery60kmh),
                    getStr(R.string.RChery65kmh), getStr(R.string.RChery70kmh), getStr(R.string.RChery75kmh), getStr(R.string.RChery80kmh),
                    getStr(R.string.RChery85kmh), getStr(R.string.RChery90kmh), getStr(R.string.RChery95kmh), getStr(R.string.RChery100kmh),
                    getStr(R.string.RChery105kmh), getStr(R.string.RChery110kmh), getStr(R.string.RChery115kmh), getStr(R.string.RChery120kmh),
                    getStr(R.string.RChery125kmh), getStr(R.string.RChery130kmh),}
            , {"C6020900", "C6020901", "C6020902","C6020903", "C6020904", "C6020905","C6020906", "C6020907", "C6020908", "C6020909","C602090A", "C602090B",
            "C602090C","C602090D", "C602090E", "C602090F","C6020910", "C6020911", "C6020912", "C6020913", "C6020914", "C6020915"} };

    String[][] str_turn_assist_light = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020B00", "C6020B01"}};
    String[][] str_auto_unlock = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020C00", "C6020C01"}};
    String[][] str_elec_open_rear_d = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020D00", "C6020D01"}};
    String[][] str_disp_power = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020E00", "C6020E01"}};
    String[][] str_vlind_area_detect = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6020F00", "C6020F01"}};
    String[][] str_vehicle_road_deviate = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021000", "C6021001"}};
    String[][] str_rearview_morror_fold = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021100", "C6021101"}};

    String[][] str_gesture_detect = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021200", "C6021201"}};
    String[][] str_gesture_sunroof = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021300", "C6021301"}};
    String[][] str_follow_home = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.rs_cherry_30s), getStr(R.string.rs_cherry_60s)}
            , {"C6021400", "C6021401", "C6021402"}};
    String[][] str_turn_light = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.rs_cherry_3c),getStr(R.string.rs_cherry_5c), getStr(R.string.rs_cherry_7c)}
            , {"C6021500", "C6021501","C6021502", "C6021503"}};
    String[][] str_welcome_function = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021600", "C6021601"}};
    String[][] str_EPS_turn = {
            {getStr(R.string.Sports), getStr(R.string.Comfort)}
            , {"C6021700", "C6021701"}};
    String[][] str_atmos_function = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021800", "C6021801"}};
    String[][] str_airBlower_aheadOn = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021900", "C6021901"}};

    String[][] str_airBlower_delayOff = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021A00", "C6021A01"}};

    String[][] str_trunk_openLevel = {
            {"50%", "51%","52%","53%","54%", "55%","56%","57%","58%", "59%",
                    "60%","61%","62%", "63%","64%","65%","66%","67%","68%", "69%",
                    "70%","71%","72%", "73%","74%","75%","76%","77%","78%", "79%",
                    "80%","81%","82%", "83%","84%","85%","86%","87%","88%", "89%",
                    "90%","91%","92%", "93%","94%","95%","96%","97%","98%", "99%","100%"
            }
            , {"C6021B32", "C6021B33","C6021B34", "C6021B35","C6021B36", "C6021B37","C6021B38", "C6021B39","C6021B3A", "C6021B3B"
            ,"C6021B3C", "C6021B3D","C6021B3E", "C6021B3F","C6021B40", "C6021B41","C6021B42", "C6021B43","C6021B44", "C6021B45"
            ,"C6021B46", "C6021B47","C6021B48", "C6021B49","C6021B4A", "C6021B4B","C6021B4C", "C6021B4D","C6021B4E", "C6021B4F"
            ,"C6021B50", "C6021B51","C6021B52", "C6021B53","C6021B54", "C6021B55","C6021B56", "C6021B67","C6021B58", "C6021B59"
            ,"C6021B5A", "C6021B5B","C6021B5C", "C6021B5D","C6021B5E", "C6021B5F","C6021B60", "C6021B61","C6021B62", "C6021B63", "C6021B64"
    }
    };

    String[][] str_welcome_light = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021C00", "C6021C01"}};

    String[][] str_keyLock = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021D00", "C6021D01"}};

    String[][] str_atmosLight_modes = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021E00", "C6021E01"}};
    String[][]  str_musicalRhythm = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6021F00", "C6021F01"}};
    String[][] str_atmosLight_level = {
            {getStr(R.string.raise_nis_level_1), getStr(R.string.raise_nis_level_2), getStr(R.string.raise_nis_level_3)
                    , getStr(R.string.raise_nis_level_4), getStr(R.string.raise_nis_level_5)}
            , {"C6022001", "C6022002", "C6022003", "C6022004", "C6022005"}};
    String[][] str_atmosColor = {
            {getStr(R.string.Red), getStr(R.string.Orange), getStr(R.string.Yellow)
                    , getStr(R.string.Green), getStr(R.string.Blue_green), getStr(R.string.Blue), getStr(R.string.Purple)}
            , {"C6022101", "C6022102", "C6022103", "C6022104", "C6022105", "C6022106", "C6022107"}};
    String[][] str_link_turnModes = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
            , {"C6022200", "C6022201"}};
    String[][] str_turnModes = {
            {getStr(R.string.hw_bk_drive_sport), getStr(R.string.hw_bk_comfort)}
            , {"C6022300", "C6022301"}};
    String[][] str_air_mode = {
            {getStr(R.string.Manual), getStr(R.string.Auto)}
            , {"C602FE00", "C602FE01"}};
    String[][] str_factory_reset = {
            {getStr(R.string.HDF1_Cancel), getStr(R.string.hw_gm_sure)}
            , {"C602FF00", "C602FF01"}};

    String[][] distance_warn_sys = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
            , {"C6022400", "C6022401"}};
    String[][] AutoParkingSystem = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
            , {"C6022500", "C6022501"}};
    String[][] FrontCrashWarningSystem = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_bk_drive_standard)
                    ,getStr(R.string.HDF1_near), getStr(R.string.HDF1_far)}
            , {"C6022601", "C6022602","C6022603", "C6022604"}};
    String[][] auto_cruise_sys = {
            {getStr(R.string.str_max_distance), getStr(R.string.str_standard_distance)
                    , getStr(R.string.str_min_distance)}
            , {"C6022701", "C6022702", "C6022703"}};
    String[][] auto_cruise_sys_last_distance = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
            , {"C6022800", "C6022801"}};
    String[][] i_key_rear_door_open = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
            , {"C6022900", "C6022901"}};
    String[][] air_clean = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
            , {"C6022A00", "C6022A01"}};

    String[][] strC62B = {
            {getStr(R.string.level) + "0",getStr(R.string.raise_nis_level_1), getStr(R.string.raise_nis_level_2),
                    getStr(R.string.raise_nis_level_3), }
            , {"C6022B00", "C6022B01", "C6022B02", "C6022B03"}};

    String[][] strC62C = {
            {getStr(R.string.close), getStr(R.string.open),}
            , {"C6022C00", "C6022C01", }};

    String[][] strC62D = {
            {getStr(R.string.close), getStr(R.string.open),}
            , {"C6022D00", "C6022D01", }};

    String[][] strC62E = {
            {getStr(R.string.close), getStr(R.string.open),}
            , {"C6022E00", "C6022E01", }};

    String[][] strC62F = {
            {getStr(R.string.close), getStr(R.string.open),}
            , {"C6022F00", "C6022F01", }};

    String[][] strC630 = {
            {getStr(R.string.close), getStr(R.string.open),}
            , {"C6023000", "C6023001", }};

    String[][] str_set_time = {
            {getStr(R.string.ok)}
            , {""}};

    String[][] str_dashboard_backLight = {
            {getStr(R.string.RChery01), getStr(R.string.RChery02), getStr(R.string.RChery03), getStr(R.string.RChery04),
                    getStr(R.string.RChery05), getStr(R.string.RChery06), getStr(R.string.RChery07), getStr(R.string.RChery08), getStr(R.string.RChery09), getStr(R.string.RChery10),},
            {"C6020A01","C6020A02", "C6020A03", "C6020A04","C6020A05", "C6020A06", "C6020A07", "C6020A08", "C6020A09", "C6020A0A"} };

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    IMenuItem menuSetting = new MenuItem();
    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();

    //车况显示
    IMenuItem menuStatusDisplay = new MenuItem();
    //行车续航
    IMenuItem menuDrivingLife = new MenuItem();
    //能量回收
    IMenuItem menuEnergyRecovery = new MenuItem();
    //仪表
    IMenuItem menuMeter = new MenuItem();
    //仪表
    IMenuItem menuIntelligent = new MenuItem();
    //其他设置
    IMenuItem mOherMenu = new MenuItem();

    ArrayList<ISettingItem> status_displayList = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> driving_lifeList = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> energy_recoveryList = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> fatigue_drivingList = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> intelligent_driving = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> other_setting = new ArrayList<ISettingItem>();

    //左右转向开关
    private ISettingItem item_left_right_turn = new SettingItem();
    private String key_left_right_turn="chery_left_right_turn";
    private String[][]  left_right_turn =
            {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
                    ,{"","" }};
    private int mLeftRightCheck = 0;

    //360全景开关 0开 1关 默认0开
    private ISettingItem item_360_turn = new SettingItem();
    private String key_360_turn = "chery_360_turn";
    private String[][] str_360_turn = {
            {getStr(R.string.hw_gm_open),getStr(R.string.hw_gm_close)},{"",""}
    };

    private void initSetting() {

        item_setupdefence_hint.setItemTitle(getStr(R.string.RCherySetupDefenceHint));
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
            item_setupdefence_hint.setItemDialogStr(str_setupdefence_hint_3X);
        }else {
            if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia ){
                item_setupdefence_hint.setItemTitle(getStr(R.string.raise_chery_fortification_reminder));
                String[][] str_setupdefence_hint_multilingual = {
                        {getStr(R.string.raise_chery_trumpet), getStr(R.string.raise_chery_light), getStr(R.string.raise_chery_light_trumpet)}
                        , {"C6020100", "C6020101", "C6020102"}};
                item_setupdefence_hint.setItemDialogStr(str_setupdefence_hint_multilingual);
            }else {
                item_setupdefence_hint.setItemDialogStr(str_setupdefence_hint);
            }
        }
        item_emg_warn.setItemTitle(getStr(R.string.RChery_emg_warn));
        item_emg_warn.setItemDialogStr(str_emg_warn);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia){
            item_language.setItemTitle(getStr(R.string.raise_chery_language));
            String[][] str_language_multilingual = {
                    {getStr(R.string.raise_chery_lang_ch), getStr(R.string.raise_chery_lang_eng)}
                    , {"C6020000", "C6020001"}};
            item_language.setItemDialogStr(str_language_multilingual);

            item_auto_lock.setItemTitle(getStr(R.string.raise_chery_autoLock));
            String[][] str_auto_lock_multilingual = {
                    {getStr(R.string.raise_chery_off), getStr(R.string.raise_chery_on)}
                    , {"C6020300", "C6020301"}};
            item_auto_lock.setItemDialogStr(str_auto_lock_multilingual);

            item_front_light_delay.setItemTitle(getStr(R.string.raise_chery_headlight_delay));
            String[][] str_front_light_delay_multilingual = {
                    {getStr(R.string.raise_chery_off), getStr(R.string.raise_chery_on)}
                    , {"C6020400", "C6020401"}};
            item_front_light_delay.setItemDialogStr(str_front_light_delay_multilingual);

            item_overspeed_warning.setItemTitle(getStr(R.string.raise_chery_overspeed_alarm));
            String[][] str_overspeed_warning_multilingual = {
                    {getStr(R.string.raise_chery_off), getStr(R.string.raise_chery_30kmh), getStr(R.string.raise_chery_35kmh), getStr(R.string.raise_chery_40kmh),
                            getStr(R.string.raise_chery_45kmh), getStr(R.string.raise_chery_50kmh), getStr(R.string.raise_chery_55kmh), getStr(R.string.raise_chery_60kmh),
                            getStr(R.string.raise_chery_65kmh), getStr(R.string.raise_chery_70kmh), getStr(R.string.raise_chery_75kmh), getStr(R.string.raise_chery_80kmh),
                            getStr(R.string.raise_chery_85kmh), getStr(R.string.raise_chery_90kmh), getStr(R.string.raise_chery_95kmh), getStr(R.string.raise_chery_100kmh),
                            getStr(R.string.raise_chery_105kmh), getStr(R.string.raise_chery_110kmh), getStr(R.string.raise_chery_115kmh), getStr(R.string.raise_chery_120kmh),
                            getStr(R.string.raise_chery_125kmh), getStr(R.string.raise_chery_130kmh),}
                    , {"C6020900", "C6020901", "C6020902","C6020903", "C6020904", "C6020905","C6020906", "C6020907", "C6020908", "C6020909","C602090A", "C602090B",
                    "C602090C","C602090D", "C602090E", "C602090F","C6020910", "C6020911", "C6020912", "C6020913", "C6020914", "C6020915"} };
            item_overspeed_warning.setItemDialogStr(str_overspeed_warning_multilingual);

            item_dashboard_backLight.setItemTitle(getStr(R.string.raise_chery_dashboardBackLight));
            item_dashboard_backLight.setItemDialogStr(str_dashboard_backLight);

            item_airBlower_aheadOn.setItemTitle(getStr(R.string.raise_chery_blowerAheadOn));
            String[][] str_airBlower_aheadOn_multilingual = {
                    {getStr(R.string.raise_chery_off), getStr(R.string.raise_chery_on)}
                    , {"C6021900", "C6021901"}};
            item_airBlower_aheadOn.setItemDialogStr(str_airBlower_aheadOn_multilingual);

            item_airBlower_delayOff.setItemTitle(getStr(R.string.raise_chery_blowerDelayOff));
            String[][] str_airBlower_delayOff_multilingual = {
                    {getStr(R.string.raise_chery_off), getStr(R.string.raise_chery_on)}
                    , {"C6021A00", "C6021A01"}};
            item_airBlower_delayOff.setItemDialogStr(str_airBlower_delayOff_multilingual);

            item_welcome_light.setItemTitle(getStr(R.string.raise_chery_greeting_light));
            String[][] str_welcome_light_multilingual = {
                    {getStr(R.string.raise_chery_off), getStr(R.string.raise_chery_on)}
                    , {"C6021C00", "C6021C01"}};
            item_welcome_light.setItemDialogStr(str_welcome_light_multilingual);

            item_keyLock.setItemTitle(getStr(R.string.raise_chery_smartKey));
            String[][] str_keyLock_multilingual = {
                    {getStr(R.string.raise_chery_off), getStr(R.string.raise_chery_on)}
                    , {"C6021D00", "C6021D01"}};
            item_keyLock.setItemDialogStr(str_keyLock_multilingual);

            item_rearview_morror_fold.setItemTitle(getStr(R.string.raise_chery_folding_exterior_mirror));
            String[][] str_rearview_morror_fold_multilingual = {
                    {getStr(R.string.raise_chery_off), getStr(R.string.raise_chery_on)}
                    , {"C6021100", "C6021101"}};
            item_rearview_morror_fold.setItemDialogStr(str_rearview_morror_fold_multilingual);

            item_factory_reset.setItemTitle(getStr(R.string.raise_chery_factory_reset));
            String[][] str_factory_reset_multilingual = {
                    {getStr(R.string.raise_chery_cancel), getStr(R.string.raise_chery_ok)}
                    , {"C602FF00", "C602FF01"}};
            item_factory_reset.setItemDialogStr(str_factory_reset_multilingual);
        }else {

            item_language.setItemTitle(getStr(R.string.hw_gm_private_language));
            item_language.setItemDialogStr(str_language);

            item_auto_lock.setItemTitle(getStr(R.string.RCheryAutoLock));
            item_auto_lock.setItemDialogStr(str_auto_lock);

            item_front_light_delay.setItemTitle(getStr(R.string.RCheryFrontLightDelay));
            item_front_light_delay.setItemDialogStr(str_front_light_delay);

            item_overspeed_warning.setItemTitle(getStr(R.string.RCheryOverSpeedWarning));
            item_overspeed_warning.setItemDialogStr(str_overspeed_warning);

            item_dashboard_backLight.setItemTitle(getStr(R.string.RCheryDashboardBackLight));
            item_dashboard_backLight.setItemDialogStr(str_dashboard_backLight);
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic) {
                item_dashboard_backLight.setItemIndex(9);
            }

            item_airBlower_aheadOn.setItemTitle(getStr(R.string.RCheryAirBlowerAheadOn));
            item_airBlower_aheadOn.setItemDialogStr(str_airBlower_aheadOn);

            item_airBlower_delayOff.setItemTitle(getStr(R.string.RCheryAirBlowerDelayOff));
            item_airBlower_delayOff.setItemDialogStr(str_airBlower_delayOff);

            item_welcome_light.setItemTitle(getStr(R.string.greeting_light));
            item_welcome_light.setItemDialogStr(str_welcome_light);

            item_keyLock.setItemTitle(getStr(R.string.key_sensor_unlock_lock));
            item_keyLock.setItemDialogStr(str_keyLock);

            item_rearview_morror_fold.setItemTitle(getStr(R.string.RCheryRearviewMorrorFold));
            item_rearview_morror_fold.setItemDialogStr(str_rearview_morror_fold);

            item_factory_reset.setItemTitle(getStr(R.string.RCheryFactoryReset));
            item_factory_reset.setItemDialogStr(str_factory_reset);
        }

        item_daytime_light.setItemTitle(getStr(R.string.RCheryDaytimeLight));
        item_daytime_light.setItemDialogStr(str_daytime_light);
        item_turnAVM.setItemTitle(getStr(R.string.RCheryTurnAVM));
        item_turnAVM.setItemDialogStr(str_turnAVM);
        item_AVM_animation.setItemTitle(getStr(R.string.RCheryAVMAnimation));
        item_AVM_animation.setItemDialogStr(str_AVM_animation);
        item_vehicle_support_line.setItemTitle(getStr(R.string.RCheryVehicleSupportLine));
        item_vehicle_support_line.setItemDialogStr(str_vehicle_support_line);
        item_turn_assist_light.setItemTitle(getStr(R.string.RChery_turn_assist_light));
        item_turn_assist_light.setItemDialogStr(str_turn_assist_light);
        item_auto_unlock.setItemTitle(getStr(R.string.RChery_auto_unlock));
        item_auto_unlock.setItemDialogStr(str_auto_unlock);
        item_elec_open_rear_d.setItemTitle(getStr(R.string.RChery_elec_open_rear_d));
        item_elec_open_rear_d.setItemDialogStr(str_elec_open_rear_d);
        item_disp_power.setItemTitle(getStr(R.string.RChery_disp_power));
        item_disp_power.setItemDialogStr(str_disp_power);
        item_vlind_area_detect.setItemTitle(getStr(R.string.RCheryVlindAreaDetect));
        item_vlind_area_detect.setItemDialogStr(str_vlind_area_detect);
        item_vehicle_road_deviate.setItemTitle(getStr(R.string.RCheryVehicleRoadDeviate));
        item_vehicle_road_deviate.setItemDialogStr(str_vehicle_road_deviate);
        item_gesture_detect.setItemTitle(getStr(R.string.RCheryGestureDectect));
        item_gesture_detect.setItemDialogStr(str_gesture_detect);
        item_gesture_sunroof.setItemTitle(getStr(R.string.RCheryGestureSunroof));
        item_gesture_sunroof.setItemDialogStr(str_gesture_sunroof);
        item_follow_home.setItemTitle(getStr(R.string.rs_cherry_FollowHome));
        item_follow_home.setItemDialogStr(str_follow_home);
        item_turn_light.setItemTitle(getStr(R.string.rs_cherry_TurnLight));
        item_turn_light.setItemDialogStr(str_turn_light);
        item_welcome_function.setItemTitle(getStr(R.string.CheryWelcomeFunction));
        item_welcome_function.setItemDialogStr(str_welcome_function);
        item_EPS_turn.setItemTitle(getStr(R.string.rs_cherry_EPSTurn));
        item_EPS_turn.setItemDialogStr(str_EPS_turn);
        item_atmos_function.setItemTitle(getStr(R.string.atmosphere_lamp));
        item_atmos_function.setItemDialogStr(str_atmos_function);
        item_trunk_openLevel.setItemTitle(getStr(R.string.RCheryTrunkOpenLevel));
        item_trunk_openLevel.setItemDialogStr(str_trunk_openLevel);

//        Object speed_time[][] = {{"0"}
//                , {"000000"}};
//        item_trunk_openLevel.setItemDialogObject(speed_time);
//        item_trunk_openLevel.setItemTitleRid(R.string.RCheryTrunkOpenLevel);
//        item_trunk_openLevel.setItemTitle(getStr(R.string.RCheryTrunkOpenLevel));
//        item_trunk_openLevel.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
////        item_trunk_openLevel.setItemIndexMax(50);
////        item_trunk_openLevel.setItemIndexMin(0);
////        item_trunk_openLevel.setItemIndex(0);
//        item_trunk_openLevel.setUnit("%");

        item_atmosLight_modes.setItemTitle(getStr(R.string.light_related_driving_modes));
        item_atmosLight_modes.setItemDialogStr(str_atmosLight_modes);
        item_musicalRhythm.setItemTitle(getStr(R.string.musical_rhythm));
        item_musicalRhythm.setItemDialogStr(str_musicalRhythm);
        item_atmosLight_level.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
        item_atmosLight_level.setItemDialogStr(str_atmosLight_level);
        item_atmosColor.setItemTitle(getStr(R.string.AmbientLightColor));
        item_atmosColor.setItemDialogStr(str_atmosColor);
        item_link_turnModes.setItemTitle(getStr(R.string.trun_related_driving_modes));
        item_link_turnModes.setItemDialogStr(str_link_turnModes);
        item_turnModes.setItemTitle(getStr(R.string.trun_modes));
        item_turnModes.setItemDialogStr(str_turnModes);
        item_air_mode.setItemTitle(getStr(R.string.RCheryAirconditionMode));
        item_air_mode.setItemDialogStr(str_air_mode);
        int airModeValue = (Integer) mSharedPreferencesUtil.get("raise_chery_air_mode", 0);
        item_air_mode.setItemIndex(airModeValue);

        item_highLight_height.setItemTitle(getStr(R.string.str_high_beam_height));
        item_highLight_height.setItemDialogStr(strC62B);

        item_wireless_charging.setItemTitle(getStr(R.string.wireless_charging));
        item_wireless_charging.setItemDialogStr(strC62C);

        item_fotget_phone.setItemTitle(getStr(R.string.str_forget_phone_reminder));
        item_fotget_phone.setItemDialogStr(strC62D);

        item_lamp_assist.setItemTitle(getStr(R.string.str_steep_slope_slow_down));
        item_lamp_assist.setItemDialogStr(strC62E);

        item_esc.setItemTitle(getStr(R.string.cesc));
        item_esc.setItemDialogStr(strC62F);

        item_auto_hold.setItemTitle(getStr(R.string.hw_bk_auto_park));
        item_auto_hold.setItemDialogStr(strC630);

        item_distance_warn_sys.setItemTitle(getStr(R.string.str_distance_warn_sys));
        item_distance_warn_sys.setItemDialogStr(distance_warn_sys);

        item_AutoParkingSystem.setItemTitle(getStr(R.string.RH_AutoParkingSystem));
        item_AutoParkingSystem.setItemDialogStr(AutoParkingSystem);

        item_FrontCrashWarningSystem.setItemTitle(getStr(R.string.RH_FrontCrashWarningSystem));
        item_FrontCrashWarningSystem.setItemDialogStr(FrontCrashWarningSystem);

        item_auto_cruise_sys.setItemTitle(getStr(R.string.str_auto_cruise_sys));
        item_auto_cruise_sys.setItemDialogStr(auto_cruise_sys);

        item_auto_cruise_sys_last_distance.setItemTitle(getStr(R.string.str_auto_cruise_sys_last_distance));
        item_auto_cruise_sys_last_distance.setItemDialogStr(auto_cruise_sys_last_distance);

        item_i_key_rear_door_open.setItemTitle(getStr(R.string.str_i_key_rear_door_open));
        item_i_key_rear_door_open.setItemDialogStr(i_key_rear_door_open);

        item_air_clean.setItemTitle(getStr(R.string.str_air_clean));
        item_air_clean.setItemDialogStr(air_clean);

        item_set_time.setItemTitle(getStr(R.string.adjust_time));
        item_set_time.setItemDialogStr(str_set_time);


        item_0xC701.setItemTitle(getStr(R.string.airbag));
        String[][]  str_0xC701 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                , {"C7020100", "C7020101"}};
        item_0xC701.setItemDialogStr(str_0xC701);

        item_0xC41087.setItemTitle(getStr(R.string.GolfDriveMode));
        String[][] str_0xC41087 = {
                {getStr(R.string.ECOMode), getStr(R.string.SportMode)}
                , {"0", "0"}};
        item_0xC41087.setItemType(MyContants.SETTING_NO_DIALOG);
        item_0xC41087.setItemDialogStr(str_0xC41087);

        item_0xC41083.setItemTitle(getStr(R.string.hw_bk_conti_mile));
        String[][] str_0xC41083 = {
                {getStr(R.string.hw_jh_str_null)}
                , {"0"}};
        item_0xC41083.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);
        item_0xC41083.setItemDialogStr(str_0xC41083);

        item_0xC41085.setItemTitle(getStr(R.string.power_cons));
        String[][] str_0xC41085 = {
                {getStr(R.string.hw_jh_str_null)}
                , {"0"}};
        item_0xC41085.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);
        item_0xC41085.setItemDialogStr(str_0xC41085);

        item_0xC702.setItemTitle(getStr(R.string.long_range));
        String[][] str_0xC702 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                , {"C7020200", "C7020201"}};
        item_0xC702.setItemDialogStr(str_0xC702);

        item_0xC703.setItemTitle(getStr(R.string.energy_recovery_regulation));
        String[][] str_0xC703 = {
                {getStr(R.string.raise_nis_level_1), getStr(R.string.raise_nis_level_2),
                        getStr(R.string.raise_nis_level_3),getStr(R.string.raise_nis_level_4),
                        getStr(R.string.raise_nis_level_5),getStr(R.string.raise_nis_level_6),
                        getStr(R.string.raise_nis_level_7)}
                , {"C7020301", "C7020302", "C7020303", "C7020304",
                "C7020305", "C7020306", "C7020307"}};
        item_0xC703.setItemDialogStr(str_0xC703);

        item_0xC704.setItemTitle(getStr(R.string.fatigue_driving_settings));
        String[][] str_0xC704 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.fatigue_driving_1),
                        getStr(R.string.fatigue_driving_1_5),getStr(R.string.fatigue_driving_2),
                        getStr(R.string.fatigue_driving_2_5),getStr(R.string.fatigue_driving_3),
                        getStr(R.string.fatigue_driving_3_5),getStr(R.string.fatigue_driving_4)}
                , {"C7020400", "C7020401", "C7020402", "C7020403"
                , "C7020404", "C7020405", "C7020406", "C7020407"}};
        item_0xC704.setItemDialogStr(str_0xC704);

        item_0xC705.setItemTitle(getStr(R.string.automatic_cleaning_air));
        String[][] str_0xC705 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                , {"C7020500", "C7020501"}};
        item_0xC705.setItemDialogStr(str_0xC705);

        item_0xC706.setItemTitle(getStr(R.string.automatic_ventilation_car));
        String[][] str_0xC706 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                , {"C7020600", "C7020601"}};
        item_0xC706.setItemDialogStr(str_0xC706);

        item_0xC707.setItemTitle(getStr(R.string.cesc));
        String[][] str_0xC707 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                , {"C7020700", "C7020701"}};
        item_0xC707.setItemDialogStr(str_0xC707);

        item_0xC708.setItemTitle(getStr(R.string.ehac));
        String[][] str_0xC708 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                , {"C7020800", "C7020801"}};
        item_0xC708.setItemDialogStr(str_0xC708);

        int value = Settings.System.getInt(mServiceContext.getContentResolver(),key_left_right_turn,0);
        item_left_right_turn.setItemDialogStr(left_right_turn);
        item_left_right_turn.setItemIndex(value);
        mLeftRightCheck = value;
        item_left_right_turn.setItemTitle(getStr(R.string.str_left_right_video_check));
        item_left_right_turn.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);


        item_360_turn.setItemTitle(getStr(R.string.raz_chAn_cam)+"("+getStr(R.string.Restart_to_take_effect)+")");
        item_360_turn.setItemDialogStr(str_360_turn);
        int value360 = Settings.System.getInt(mServiceContext.getContentResolver(),key_360_turn,0);
        item_360_turn.setItemIndex(value360);



        //时间设置方式
        item_car_set_time.setItemTitle(getStr(R.string.raise_chery_instrument_time));
        item_car_set_time.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        settingList.clear();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu7) {
            settingList = addToSettingItem(settingList, item_setupdefence_hint);
            settingList = addToSettingItem(settingList, item_auto_lock);
            settingList = addToSettingItem(settingList, item_daytime_light);
            settingList = addToSettingItem(settingList, item_overspeed_warning);
            settingList = addToSettingItem(settingList, item_dashboard_backLight);
            settingList = addToSettingItem(settingList, item_atmos_function);
            settingList = addToSettingItem(settingList, item_welcome_light);
            settingList = addToSettingItem(settingList, item_keyLock);
            settingList = addToSettingItem(settingList, item_atmosLight_modes);
            settingList = addToSettingItem(settingList, item_musicalRhythm);
            settingList = addToSettingItem(settingList, item_atmosLight_level);
            settingList = addToSettingItem(settingList, item_atmosColor);
            settingList = addToSettingItem(settingList, item_link_turnModes);
            settingList = addToSettingItem(settingList, item_turnModes);
            settingList = addToSettingItem(settingList, item_air_mode);
            settingList = addToSettingItem(settingList, item_factory_reset);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_International
                || CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_CHERY_23ARRIZO5){
            settingList = addToSettingItem(settingList, item_language);
            settingList = addToSettingItem(settingList, item_setupdefence_hint);
            settingList = addToSettingItem(settingList, item_auto_lock);
            settingList = addToSettingItem(settingList, item_front_light_delay);
            settingList = addToSettingItem(settingList, item_overspeed_warning);
            settingList = addToSettingItem(settingList, item_dashboard_backLight);
            settingList = addToSettingItem(settingList, item_rearview_morror_fold);
            settingList = addToSettingItem(settingList, item_airBlower_aheadOn);
            settingList = addToSettingItem(settingList, item_airBlower_delayOff);
            settingList = addToSettingItem(settingList, item_welcome_light);
            settingList = addToSettingItem(settingList, item_keyLock);
            settingList = addToSettingItem(settingList, item_highLight_height);
            settingList = addToSettingItem(settingList, item_wireless_charging);
            settingList = addToSettingItem(settingList, item_fotget_phone);
            settingList = addToSettingItem(settingList, item_esc);
            settingList = addToSettingItem(settingList, item_auto_hold);
            settingList = addToSettingItem(settingList, item_air_mode);
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_International){
                settingList = addToSettingItem(settingList, item_car_set_time);
            }
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before ){

            status_displayList.clear();
            driving_lifeList.clear();
            energy_recoveryList.clear();
            fatigue_drivingList.clear();

            status_displayList = addToSettingItem(status_displayList, item_front_light_delay);
            status_displayList = addToSettingItem(status_displayList, item_highLight_height);
            status_displayList = addToSettingItem(status_displayList, item_dashboard_backLight);

            driving_lifeList = addToSettingItem(driving_lifeList, item_keyLock);
            driving_lifeList = addToSettingItem(driving_lifeList, item_welcome_light);
            driving_lifeList = addToSettingItem(driving_lifeList, item_auto_lock);
            driving_lifeList = addToSettingItem(driving_lifeList, item_setupdefence_hint);

            intelligent_driving = addToSettingItem(intelligent_driving, item_overspeed_warning);
            intelligent_driving = addToSettingItem(intelligent_driving, item_lamp_assist);
            intelligent_driving = addToSettingItem(intelligent_driving, item_esc);
            intelligent_driving = addToSettingItem(intelligent_driving, item_auto_hold);

            energy_recoveryList = addToSettingItem(energy_recoveryList, item_language);
            energy_recoveryList = addToSettingItem(energy_recoveryList, item_rearview_morror_fold);
            energy_recoveryList = addToSettingItem(energy_recoveryList, item_car_set_time);

            fatigue_drivingList = addToSettingItem(fatigue_drivingList, item_airBlower_aheadOn);
            fatigue_drivingList = addToSettingItem(fatigue_drivingList, item_airBlower_delayOff);


            menuStatusDisplay.setMenuTitle(getStr(R.string.str_lamp_setting));
            menuDrivingLife.setMenuTitle(getStr(R.string.hw_chAn_menu_setting));
            menuEnergyRecovery.setMenuTitle(getStr(R.string.str_other_setting));
            menuMeter.setMenuTitle(getStr(R.string.airset));
            menuIntelligent.setMenuTitle(getStr(R.string.str_intelligent_driving));

            menuStatusDisplay.setSettingItem(status_displayList);
            menuDrivingLife.setSettingItem(driving_lifeList);
            menuEnergyRecovery.setSettingItem(energy_recoveryList);
            menuMeter.setSettingItem(fatigue_drivingList);
            menuIntelligent.setSettingItem(intelligent_driving);

            allMenu = addToMenu(allMenu, menuStatusDisplay);
            allMenu = addToMenu(allMenu, menuMeter);
            allMenu = addToMenu(allMenu, menuDrivingLife);
            allMenu = addToMenu(allMenu, menuIntelligent);
            allMenu = addToMenu(allMenu, menuEnergyRecovery);
        } else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu8){
            //编号13
            settingList = addToSettingItem(settingList, item_setupdefence_hint);
            settingList = addToSettingItem(settingList, item_auto_lock);
            settingList = addToSettingItem(settingList, item_front_light_delay);
            settingList = addToSettingItem(settingList, item_daytime_light);
            settingList = addToSettingItem(settingList, item_overspeed_warning);
            settingList = addToSettingItem(settingList, item_dashboard_backLight);
            settingList = addToSettingItem(settingList, item_rearview_morror_fold);
            settingList = addToSettingItem(settingList, item_atmos_function);
            settingList = addToSettingItem(settingList, item_airBlower_aheadOn);
            settingList = addToSettingItem(settingList, item_airBlower_delayOff);
            settingList = addToSettingItem(settingList, item_trunk_openLevel);
            settingList = addToSettingItem(settingList, item_welcome_light);
            settingList = addToSettingItem(settingList, item_keyLock);
            settingList = addToSettingItem(settingList, item_atmosLight_modes);
            settingList = addToSettingItem(settingList, item_musicalRhythm);
            settingList = addToSettingItem(settingList, item_atmosLight_level);
            settingList = addToSettingItem(settingList, item_atmosColor);
            settingList = addToSettingItem(settingList, item_link_turnModes);
            settingList = addToSettingItem(settingList, item_turnModes);

            settingList = addToSettingItem(settingList, item_distance_warn_sys);
            settingList = addToSettingItem(settingList, item_AutoParkingSystem);
            settingList = addToSettingItem(settingList, item_FrontCrashWarningSystem);
            settingList = addToSettingItem(settingList, item_auto_cruise_sys);
            settingList = addToSettingItem(settingList, item_auto_cruise_sys_last_distance);
            settingList = addToSettingItem(settingList, item_i_key_rear_door_open);
            settingList = addToSettingItem(settingList, item_air_clean);

            settingList = addToSettingItem(settingList, item_air_mode);
            settingList = addToSettingItem(settingList, item_factory_reset);


        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu3X){
            settingList = addToSettingItem(settingList, item_setupdefence_hint);
            settingList = addToSettingItem(settingList, item_auto_lock);
            settingList = addToSettingItem(settingList, item_daytime_light);
            settingList = addToSettingItem(settingList, item_overspeed_warning);
        }else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_CHERY_15Ruihu5){
            //车型14
            settingList = addToSettingItem(settingList, item_language);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu5X){
            //编号16,17
            settingList = addToSettingItem(settingList, item_language);
            settingList = addToSettingItem(settingList, item_setupdefence_hint);
            settingList = addToSettingItem(settingList, item_auto_lock);
            settingList = addToSettingItem(settingList, item_daytime_light);
            settingList = addToSettingItem(settingList, item_overspeed_warning);
            settingList = addToSettingItem(settingList, item_dashboard_backLight);
            settingList = addToSettingItem(settingList, item_airBlower_aheadOn);
            settingList = addToSettingItem(settingList, item_airBlower_delayOff);
            settingList = addToSettingItem(settingList, item_welcome_light);
            settingList = addToSettingItem(settingList, item_keyLock);
            settingList = addToSettingItem(settingList, item_air_mode);
            settingList = addToSettingItem(settingList, item_factory_reset);
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X){
            settingList = addToSettingItem(settingList, item_setupdefence_hint);
            settingList = addToSettingItem(settingList, item_auto_lock);
            settingList = addToSettingItem(settingList, item_front_light_delay);
            settingList = addToSettingItem(settingList, item_daytime_light);
            settingList = addToSettingItem(settingList, item_overspeed_warning);
            settingList = addToSettingItem(settingList, item_dashboard_backLight);
            settingList = addToSettingItem(settingList, item_rearview_morror_fold);
            settingList = addToSettingItem(settingList, item_airBlower_aheadOn);
            settingList = addToSettingItem(settingList, item_airBlower_delayOff);
            settingList = addToSettingItem(settingList, item_welcome_light);
            settingList = addToSettingItem(settingList, item_keyLock);
            settingList = addToSettingItem(settingList, item_air_mode);
            settingList = addToSettingItem(settingList, item_lamp_assist);
            settingList = addToSettingItem(settingList, item_factory_reset);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia){
            settingList = addToSettingItem(settingList, item_setupdefence_hint);
            if(isHasAutoLock) {
                settingList = addToSettingItem(settingList, item_auto_lock);
            }
            //settingList = addToSettingItem(settingList, item_daytime_light);
            settingList = addToSettingItem(settingList, item_front_light_delay);
            //settingList = addToSettingItem(settingList, item_follow_home);
            settingList = addToSettingItem(settingList, item_overspeed_warning);
            settingList = addToSettingItem(settingList, item_dashboard_backLight);
            settingList = addToSettingItem(settingList, item_airBlower_aheadOn);
            settingList = addToSettingItem(settingList, item_airBlower_delayOff);
            if(isHasWelcomeLight) {
                settingList = addToSettingItem(settingList, item_welcome_light);
            }
            if(isHaskeyLock) {
                settingList = addToSettingItem(settingList, item_keyLock);
            }
            if(isHasMorror) {
                settingList = addToSettingItem(settingList, item_rearview_morror_fold);
            }
            settingList = addToSettingItem(settingList, item_factory_reset);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1){
            //编号18
            status_displayList.clear();
            driving_lifeList.clear();
            energy_recoveryList.clear();
            fatigue_drivingList.clear();

            status_displayList = addToSettingItem(status_displayList, item_0xC41087);
            status_displayList = addToSettingItem(status_displayList, item_0xC708);
            status_displayList = addToSettingItem(status_displayList, item_0xC707);
            status_displayList = addToSettingItem(status_displayList, item_0xC706);
            status_displayList = addToSettingItem(status_displayList, item_0xC705 );
            status_displayList = addToSettingItem(status_displayList, item_0xC702);
            status_displayList = addToSettingItem(status_displayList, item_0xC701);
            energy_recoveryList = addToSettingItem(energy_recoveryList, item_0xC703);
            fatigue_drivingList = addToSettingItem(fatigue_drivingList, item_0xC704);
            driving_lifeList = addToSettingItem(driving_lifeList, item_0xC41083);
            driving_lifeList = addToSettingItem(driving_lifeList, item_0xC41085);

            menuStatusDisplay.setMenuTitle(getStr(R.string.status_display));
            menuDrivingLife.setMenuTitle(getStr(R.string.driving_life));
            menuEnergyRecovery.setMenuTitle(getStr(R.string.hw_jac_power_cyc));
            menuMeter.setMenuTitle(getStr(R.string.meter));

            menuStatusDisplay.setSettingItem(status_displayList);
            menuDrivingLife.setSettingItem(driving_lifeList);
            menuEnergyRecovery.setSettingItem(energy_recoveryList);
            menuMeter.setSettingItem(fatigue_drivingList);

            allMenu = addToMenu(allMenu, menuStatusDisplay);
            allMenu = addToMenu(allMenu, menuEnergyRecovery);
            allMenu = addToMenu(allMenu, menuMeter);
            allMenu = addToMenu(allMenu, menuDrivingLife);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){

            status_displayList.clear();
            driving_lifeList.clear();
            energy_recoveryList.clear();
            fatigue_drivingList.clear();
            settingList.clear();

            status_displayList = addToSettingItem(status_displayList, item_auto_lock);
            status_displayList = addToSettingItem(status_displayList, item_setupdefence_hint);
            status_displayList = addToSettingItem(status_displayList, item_language);
            item_factory_reset.setItemTitle(getStr(R.string.raise_chery_restore_defaults));
            status_displayList = addToSettingItem(status_displayList, item_factory_reset);

            driving_lifeList = addToSettingItem(driving_lifeList, item_welcome_light);
            driving_lifeList = addToSettingItem(driving_lifeList, item_keyLock);

            energy_recoveryList = addToSettingItem(energy_recoveryList, item_overspeed_warning);
            item_dashboard_backLight.setItemTitle(getStr(R.string.raise_chery_meter_backlight));
            energy_recoveryList = addToSettingItem(energy_recoveryList, item_dashboard_backLight);
            item_car_set_time.setItemTitle(getStr(R.string.raise_chery_5x_cluster_time));
            energy_recoveryList = addToSettingItem(energy_recoveryList, item_car_set_time);

            item_airBlower_delayOff.setItemTitle(getStr(R.string.raise_chery_automatic_cleaning));
            fatigue_drivingList = addToSettingItem(fatigue_drivingList, item_airBlower_delayOff);
            item_airBlower_aheadOn.setItemTitle(getStr(R.string.raise_chery_automatic_ventilation));
            fatigue_drivingList = addToSettingItem(fatigue_drivingList, item_airBlower_aheadOn);

            other_setting = addToSettingItem(other_setting, item_daytime_light);
            other_setting = addToSettingItem(other_setting, item_front_light_delay);

            menuStatusDisplay.setMenuTitle(getStr(R.string.raise_chery_smart_key));
            menuStatusDisplay.setSettingItem(driving_lifeList);
            menuDrivingLife.setMenuTitle(getStr(R.string.raise_chery_instrument_settings));
            menuDrivingLife.setSettingItem(energy_recoveryList);
            mOherMenu.setMenuTitle(getStr(R.string.str_lamp_setting));
            mOherMenu.setSettingItem(other_setting);
            menuEnergyRecovery.setMenuTitle(getStr(R.string.main_carAir));
            menuEnergyRecovery.setSettingItem(fatigue_drivingList);
            menuIntelligent.setMenuTitle(getStr(R.string.main_carinfo));
            menuIntelligent.setSettingItem(status_displayList);

            allMenu = addToMenu(allMenu, menuStatusDisplay);
            allMenu = addToMenu(allMenu, menuDrivingLife);
            allMenu = addToMenu(allMenu, mOherMenu);
            allMenu = addToMenu(allMenu, menuEnergyRecovery);
            allMenu = addToMenu(allMenu, menuIntelligent);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_24ARRIZO5){
            settingList = addToSettingItem(settingList, item_auto_lock);
            settingList = addToSettingItem(settingList, item_airBlower_aheadOn);
            settingList = addToSettingItem(settingList, item_airBlower_delayOff);
        } else{
            settingList = addToSettingItem(settingList, item_language);
            settingList = addToSettingItem(settingList, item_setupdefence_hint);
            settingList = addToSettingItem(settingList, item_emg_warn);
            settingList = addToSettingItem(settingList, item_auto_lock);
            settingList = addToSettingItem(settingList, item_front_light_delay);
            settingList = addToSettingItem(settingList, item_daytime_light);
            settingList = addToSettingItem(settingList, item_turnAVM);
            settingList = addToSettingItem(settingList, item_AVM_animation);
            settingList = addToSettingItem(settingList, item_vehicle_support_line);
            settingList = addToSettingItem(settingList, item_overspeed_warning);
            settingList = addToSettingItem(settingList, item_dashboard_backLight);
            settingList = addToSettingItem(settingList, item_turn_assist_light);
            settingList = addToSettingItem(settingList, item_auto_unlock);
            settingList = addToSettingItem(settingList, item_elec_open_rear_d);
            settingList = addToSettingItem(settingList, item_disp_power);
            settingList = addToSettingItem(settingList, item_vlind_area_detect);
            settingList = addToSettingItem(settingList, item_vehicle_road_deviate);
            settingList = addToSettingItem(settingList, item_rearview_morror_fold);
            settingList = addToSettingItem(settingList, item_gesture_detect);
            settingList = addToSettingItem(settingList, item_gesture_sunroof);
            settingList = addToSettingItem(settingList, item_follow_home);
            settingList = addToSettingItem(settingList, item_turn_light);
            settingList = addToSettingItem(settingList, item_welcome_function);
            settingList = addToSettingItem(settingList, item_EPS_turn);
            settingList = addToSettingItem(settingList, item_atmos_function);
            settingList = addToSettingItem(settingList, item_airBlower_aheadOn);
            settingList = addToSettingItem(settingList, item_airBlower_delayOff);
            settingList = addToSettingItem(settingList, item_trunk_openLevel);
            settingList = addToSettingItem(settingList, item_welcome_light);
            settingList = addToSettingItem(settingList, item_keyLock);
            settingList = addToSettingItem(settingList, item_atmosLight_modes);
            settingList = addToSettingItem(settingList, item_musicalRhythm);
            settingList = addToSettingItem(settingList, item_atmosLight_level);
            settingList = addToSettingItem(settingList, item_atmosColor);
            settingList = addToSettingItem(settingList, item_link_turnModes);
            settingList = addToSettingItem(settingList, item_turnModes);
            settingList = addToSettingItem(settingList, item_air_mode);
            settingList = addToSettingItem(settingList, item_factory_reset);
        }


        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_CHERY_X70) {
            settingList = addToSettingItem(settingList, item_left_right_turn);
        }

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual){
            settingList.clear();
            settingList = addToSettingItem(settingList, item_language);
            settingList = addToSettingItem(settingList, item_setupdefence_hint);
            //settingList = addToSettingItem(settingList, item_auto_lock);
            settingList = addToSettingItem(settingList, item_daytime_light);
            settingList = addToSettingItem(settingList, item_overspeed_warning);
            settingList = addToSettingItem(settingList, item_dashboard_backLight);
            settingList = addToSettingItem(settingList, item_air_mode);
            settingList = addToSettingItem(settingList, item_factory_reset);
            settingList = addToSettingItem(settingList, item_set_time);
            //YHF 原车测试要先发送设置
            if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_International ){
                if(item_air_mode.getItemIndex() == 0 ){
                    sendStringCmd("C602FE00");
                }else {
                    sendStringCmd("C602FE01");
                }
            }
        }

        if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Overseas){
            settingList.clear();
            settingList = addToSettingItem(settingList , item_setupdefence_hint);
            settingList = addToSettingItem(settingList , item_auto_lock);
            settingList = addToSettingItem(settingList , item_front_light_delay);
            settingList = addToSettingItem(settingList , item_daytime_light);
            settingList = addToSettingItem(settingList , item_overspeed_warning);
            settingList = addToSettingItem(settingList , item_dashboard_backLight);
            settingList = addToSettingItem(settingList , item_rearview_morror_fold);
            settingList = addToSettingItem(settingList, item_air_mode);
        }

        //360全景开关 所有车型都加
        settingList = addToSettingItem(settingList, item_360_turn);

        menuSetting.setMenuTitle(getStr(R.string.main_canset));
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    private void ReadSettingInfo(byte[] pData, int size) {
        Log.i("hkh","ReadSettingInfo (pData[0] & 0xff) :"+(pData[0] & 0xff));
        Log.i("hkh","ReadSettingInfo pData[0] :"+Util.get1byteToShort(pData[0]));
        if((pData[0] & 0xff) == 0x41){

            Log.i("hkh","ReadSettingInfo Util.getData(pData[2],0) :"+Util.getData(pData[2],0));
            Log.i("hkh","Util.get1byteToShort(pData[3]) :"+Util.get1byteToShort(pData[3]));

            item_0xC41087.setItemIndex(Util.getData(pData[2],7));
            item_0xC708.setItemIndex(Util.getData(pData[2],5));
            item_0xC707.setItemIndex(Util.getData(pData[2],4));
            item_0xC706.setItemIndex(Util.getData(pData[2],3));
            item_0xC705.setItemIndex(Util.getData(pData[2],2));
            item_0xC702.setItemIndex(Util.getData(pData[2],1));
            item_0xC701.setItemIndex(Util.getData(pData[2],0));

            item_0xC703.setItemIndex(Util.get1byteToShort(pData[3]) - 1);
            item_0xC704.setItemIndex(Util.get1byteToShort(pData[4]));

            if (size>=6){
                item_0xC41083.setShowValue(((Util.get1byteToShort(pData[5]) *256) + Util.get1byteToShort(pData[6])) *0.1 + "KM");
                item_0xC41085.setShowValue(((Util.get1byteToShort(pData[7]) *2)) *0.1 + "KMH/100KM");
            }
        }else{
            switch (pData[2]&0xff) {
                case 0x00:
                    item_language.setItemIndex(pData[3]);
                    break;
                case 0x01:
                    if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before){
                        item_setupdefence_hint.setItemIndex(pData[3] - 1);
                    }else {
                        item_setupdefence_hint.setItemIndex(pData[3]);
                    }
                    break;
                case 0x02:
                    item_emg_warn.setItemIndex(pData[3]);
                    break;
                case 0x03:
                    item_auto_lock.setItemIndex(pData[3]);
                    break;
                case 0x04:
                    item_front_light_delay.setItemIndex(pData[3]);
                    break;
                case 0x05:
                    item_daytime_light.setItemIndex(pData[3]);
                    break;
                case 0x06:
                    item_turnAVM.setItemIndex(pData[3]);
                    break;
                case 0x07:
                    item_AVM_animation.setItemIndex(pData[3]);
                    break;
                case 0x08:
                    item_vehicle_support_line.setItemIndex(pData[3]);
                    break;
                case 0x09:
                    item_overspeed_warning.setItemIndex(pData[3]);
                    break;
                case 0x0A:
                    item_dashboard_backLight.setItemIndex(pData[3]-1);
                    break;
                case 0x0B:
                    item_turn_assist_light.setItemIndex(pData[3]);
                    break;
                case 0x0C:
                    item_auto_unlock.setItemIndex(pData[3]);
                    break;
                case 0x0D:
                    item_elec_open_rear_d.setItemIndex(pData[3]);
                    break;
                case 0x0E:
                    item_disp_power.setItemIndex(pData[3]);
                    break;
                case 0x0F:
                    item_vlind_area_detect.setItemIndex(pData[3]);
                    break;
                case 0x10:
                    item_vehicle_road_deviate.setItemIndex(pData[3]);
                    break;
                case 0x11:
                    item_rearview_morror_fold.setItemIndex(pData[3]);
                    break;
                case 0x12:
                    item_gesture_detect.setItemIndex(pData[3]);
                    break;
                case 0x13:
                    item_gesture_sunroof.setItemIndex(pData[3]);
                    break;
                case 0x14:
                    item_follow_home.setItemIndex(pData[3]);
                    break;
                case 0x15:
                    item_turn_light.setItemIndex(pData[3]);
                    break;
                case 0x16:
                    item_welcome_function.setItemIndex(pData[3]);
                    break;
                case 0x17:
                    item_EPS_turn.setItemIndex(pData[3]);
                    break;
                case 0x18:
                    item_atmos_function.setItemIndex(pData[3]);
                    break;
                case 0x19:
                    item_airBlower_aheadOn.setItemIndex(pData[3]);
                    break;
                case 0x1A:
                    item_airBlower_delayOff.setItemIndex(pData[3]);
                    break;
                case 0x1B:
                    if((pData[3]&0xff) == 0) {
                        return;
                    }
                    item_trunk_openLevel.setItemIndex((pData[3]&0xff) - 50);
//                item_trunk_openLevel.setItemIndex((pData[3]&0xff)-50);
//                item_trunk_openLevel.setShowValue("" + (pData[3]&0xff)+ "%");
                    break;
                case 0x1C:
                    item_welcome_light.setItemIndex(pData[3]);
                    break;
                case 0x1D:
                    item_keyLock.setItemIndex(pData[3]);
                    break;
                case 0x1E:
                    item_atmosLight_modes.setItemIndex(pData[3]);
                    break;
                case 0x1F:
                    item_musicalRhythm.setItemIndex(pData[3]);
                    break;
                case 0x20:
                    item_atmosLight_level.setItemIndex(pData[3]-1);
                    break;
                case 0x21:
                    item_atmosColor.setItemIndex(pData[3]-1);
                    break;
                case 0x22:
                    item_link_turnModes.setItemIndex(pData[3]);
                    break;
                case 0x23:
                    item_turnModes.setItemIndex(pData[3]);
                    break;
                case 0xFE:
                    item_air_mode.setItemIndex(pData[3]);
                    mSharedPreferencesUtil.put("raise_chery_air_mode", item_air_mode.getItemIndex());
                    break;
                case 0xFF:
                    item_factory_reset.setItemIndex(pData[3]);
                    break;
                case 0x24:
                    if(pData[3]>=0&&pData[3]<=1) {
                        item_distance_warn_sys.setItemIndex(pData[3]);
                    }
                    break;
                case 0x25:
                    if(pData[3]>=0&&pData[3]<=1) {
                        item_AutoParkingSystem.setItemIndex(pData[3]);
                    }
                    break;
                case 0x26:
                    if(pData[3]>=1&&pData[3]<=4) {
                        item_FrontCrashWarningSystem.setItemIndex(pData[3]-1);
                    }
                    break;
                case 0x27:
                    if(pData[3]>=1&&pData[3]<=3) {
                        item_auto_cruise_sys.setItemIndex(pData[3]-1);
                    }
                    break;
                case 0x28:
                    if(pData[3]>=0&&pData[3]<=1) {
                        item_auto_cruise_sys_last_distance.setItemIndex(pData[3]);
                    }
                    break;
                case 0x29:
                    if(pData[3]>=0&&pData[3]<=1) {
                        item_i_key_rear_door_open.setItemIndex(pData[3]);
                    }
                    break;
                case 0x2A:
                    if(pData[3]>=0&&pData[3]<=1) {
                        item_air_clean.setItemIndex(pData[3]);
                    }
                    break;
                case 0x2B:
                    if( pData[3] >= 0 && pData[3] <= 3 ){
                        item_highLight_height.setItemIndex(pData[3]);
                    }
                    break;
                case 0x2C:
                    if( pData[3] >= 0 && pData[3] <= 1 ){
                        item_wireless_charging.setItemIndex(pData[3]);
                    }
                    break;
                case 0x2D:
                    if( pData[3] >= 0 && pData[3] <= 1 ){
                        item_fotget_phone.setItemIndex(pData[3]);
                    }
                    break;
                case 0x2E:
                    if( pData[3] >= 0 && pData[3] <= 1 ){
                        item_lamp_assist.setItemIndex(pData[3]);
                    }
                    break;
                case 0x2F:
                    if( pData[3] >= 0 && pData[3] <= 1 ){
                        item_esc.setItemIndex(pData[3]);
                    }
                    break;
                case 0x30:
                    if( pData[3] >= 0 && pData[3] <= 1 ){
                        item_auto_hold.setItemIndex(pData[3]);
                    }
                    break;
                default:
                    break;
            }

            if(item_musicalRhythm.getItemIndex() == 0) {
                item_atmosLight_level.setVisible(true);
            }else {
                item_atmosLight_level.setVisible(false);
            }
            if(item_atmosLight_modes.getItemIndex() == 0) {
                item_atmosColor.setVisible(true);
            }else {
                item_atmosColor.setVisible(false);
            }
            if(item_link_turnModes.getItemIndex() == 0) {
                item_turnModes.setVisible(true);
            }else {
                item_turnModes.setVisible(false);
            }
        }

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic){
            if( !isOpenLightDelay && item_front_light_delay.getItemIndex() == 1){
                isOpenLightDelay = true;
                nCanMessageWindow.strWarning = getStr(R.string.raise_chery_delayed_headlight_tip);
                nCanMessageWindow.RefreshWithoutTimeout();
            }else if(item_front_light_delay.getItemIndex() == 0){
                isOpenLightDelay = false;
            }

            if(!isAirBlowerDelay && item_airBlower_delayOff.getItemIndex() == 1){
                isAirBlowerDelay = true;
                nCanMessageWindow.strWarning = getStr(R.string.raise_chery_air_blower_aheadOn_tip);
                nCanMessageWindow.RefreshWithoutTimeout();
            }else if(item_airBlower_delayOff.getItemIndex() == 0){
                isAirBlowerDelay = false;
            }

            if(!isAirBlowerAheadOn && item_airBlower_aheadOn.getItemIndex() == 1){
                isAirBlowerAheadOn = true;
                nCanMessageWindow.strWarning = getStr(R.string.raise_chery_air_blower_delay_tip);
                nCanMessageWindow.RefreshWithoutTimeout();
            }else if(item_airBlower_aheadOn.getItemIndex() == 0){
                isAirBlowerAheadOn = false;
            }

            if(!isWelcomeLight && item_welcome_light.getItemIndex() == 1){
                isWelcomeLight = true;
                nCanMessageWindow.strWarning = getStr(R.string.raise_chery_welcome_light_tip);
                nCanMessageWindow.RefreshWithoutTimeout();
            }else if(item_welcome_light.getItemIndex() == 0){
                isWelcomeLight = false;
            }

            if(!isSmartKey && item_keyLock.getItemIndex() == 1){
                isSmartKey = true;
                nCanMessageWindow.strWarning = getStr(R.string.raise_chery_smart_key_tip);
                nCanMessageWindow.RefreshWithoutTimeout();
            }else if(item_keyLock.getItemIndex() == 0){
                isSmartKey = false;
            }
        }

        mCandata.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCandata, pData[1]);
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_left_right_video_check))) {
            item_left_right_turn.setItemIndex(which);
            Settings.System.putInt(mServiceContext.getContentResolver(), key_left_right_turn, which);
            mLeftRightCheck = which;
            mCandata.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCandata, 0);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_chery_5x_cluster_time))) {
            Calendar mCalendar = Calendar.getInstance();
            TimePickerDialog dialog = new TimePickerDialog(CanApp.GetInstance().getActivity(), new TimePickerDialog.OnTimeSetListener() {
                @Override
                public void onTimeSet(TimePicker timePicker, int hour, int min) {
                    setCarTime(hour, min);
                }
            }, mCalendar.get(Calendar.HOUR_OF_DAY), mCalendar.get(Calendar.MINUTE), true);

            if (dialog.getWindow() != null) {
                WindowManager.LayoutParams lp = dialog.getWindow().getAttributes();
                lp.width = 300; // 宽度，可根据屏幕宽度进行计算
                lp.gravity = Gravity.CENTER;
                dialog.getWindow().setAttributes(lp);
            }
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raz_chAn_cam)+"("+getStr(R.string.Restart_to_take_effect)+")")) {
            item_360_turn.setItemIndex(which);
            Settings.System.putInt(mServiceContext.getContentResolver(), key_360_turn, which);
            mCandata.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCandata, 0);
        }

    }

    private void setCarTime(int hour, int min){
        time=new Time();
        time.setToNow();
        Calendar mCalendar=Calendar.getInstance();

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
        preMinute = mCalendar.get(Calendar.MINUTE);
        byte[] data = new byte[9];
        data[0] = (byte) 0xA6;
        data[1] = (byte) 0x07;
        data[2] = (byte) (time.year - 2000);
        data[3] = (byte) (time.month + 1);
        data[4] = (byte) time.monthDay;
        if (timeFormat==1) { //12
            data[5] = (byte) ( hour | 0x80);
        } else { //24
            data[5] = (byte) hour;
        }
        data[6] = (byte) min;
        data[7] = (byte) 0x00;
        data[8] = (byte) 0x00;
        sendCmdToCan(data, data.length);
    }

    private void setTime(){

        time=new Time();
        time.setToNow();
        Calendar mCalendar=Calendar.getInstance();

        ContentResolver cv = null;
        String strTimeFormat = null;
        cv = CanApp.GetInstance().getContentResolver();
        strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);
        int timeFormat = 0;
        if (strTimeFormat != null && strTimeFormat.equals("24")) {
            timeFormat = 0x00;
        } else {
            timeFormat = 1;
        }
        preMinute = mCalendar.get(Calendar.MINUTE);
        byte[] data = new byte[9];
        data[0] = (byte) 0xA6;
        data[1] = (byte) 0x07;
        data[2] = (byte) (time.year - 2000);
        data[3] = (byte) (time.month + 1);
        data[4] = (byte) time.monthDay;
        if (timeFormat==1) { //12
            data[5] = (byte) (mCalendar.get(Calendar.HOUR_OF_DAY) | 0x80);
        } else { //24
            data[5] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
        }
        data[6] = (byte) mCalendar.get(Calendar.MINUTE);
        data[7] = (byte) 0x00;
        data[8] = (byte) 0x00;
        sendCmdToCan(data, data.length);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
        if (AccOn == 1) {
            ModeChangCallBack(mCurMode, "");
        }
        sendACCStatus(AccOn);
    }

    /**
     * 发送背光
     */
    public void sendBrightNess(){
        int screenBrightness = 30;
        try {
            screenBrightness = Settings.System.getInt(CanApp.GetInstance()
                            .getApplicationContext().getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS);
            byte[] cmd = new byte[5];
            cmd[0] = 0x5A;
            cmd[1] = 0x03;
            cmd[2] = 0x0B;
            cmd[3] = 0x01;
            cmd[4] = (byte) (screenBrightness / 255 * 10);
            sendCmdToCan(cmd,cmd.length);
        } catch (Exception localException) {

        }
    }

    /**
     * 发送ACC状态
     */
    private void sendACCStatus(int data){
        if(data == 1){
            sendStringCmd("5A030C0101");
        }else {
            sendStringCmd("5A030C0100");
        }
    }

    /**
     * 零件号发送
     */
    private void sendPartNumber(){
        byte[] cmdData = new byte[17];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = 0x0F;
        cmdData[2] = 0x01;
        String strValue = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcn_part_number");
        if(strValue != null && strValue.length() != 0) {
            System.arraycopy(strValue.getBytes(), 0, cmdData, 3, strValue.length());
            sendCmdToCan(cmdData, cmdData.length);
        }
    }

    /**
     * 供应商代码发送
     */
    private void sendSupplierCode(){
        byte[] cmdData = new byte[6];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = 0x04;
        cmdData[2] = 0x02;
        String strValue = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcn_vendor_code");
        if(strValue != null && strValue.length() != 0) {
            System.arraycopy(strValue.getBytes(), 0, cmdData, 3, strValue.length());
            sendCmdToCan(cmdData, cmdData.length);
        }
    }

    /**
     * 主机厂ECU硬件版本号
     */
    private void sendECUCode(){
        byte[] cmdData = new byte[8];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = 0x06;
        cmdData[2] = 0x03;
        String strValue = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcn_ecu_hardware");
        if( strValue != null && strValue.length() != 0) {
            System.arraycopy(strValue.getBytes(), 0, cmdData, 3, strValue.length());
            sendCmdToCan(cmdData,cmdData.length);
        }
    }

    /**
     * 主机厂ECU软件版本号
     */
    private void sendECUSoftCode(){
        byte[] cmdData = new byte[11];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = 0x09;
        cmdData[2] = 0x04;

        String strValue = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcn_ecu_software");
        if(strValue != null && strValue.length() != 0) {
            System.arraycopy(strValue.getBytes(), 0, cmdData, 3, strValue.length());
            sendCmdToCan(cmdData, cmdData.length);
        }
    }

    /**
     * 主机厂ECU系统供应商
     */
    private void sendECUSystemCode(){
        byte[] cmdData = new byte[13];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = 0x0B;
        cmdData[2] = 0x05;

        String strValue = Settings.System.getString(CanApp.GetInstance().getContentResolver(), "hcn_ecu_system_code");
        if(strValue != null && strValue.length() != 0) {
            System.arraycopy(strValue.getBytes(), 0, cmdData, 3, strValue.length());
            sendCmdToCan(cmdData, cmdData.length);
        }
    }

    /**
     * 主机信息
     */
    public void sendDeviceId(){
        byte[] cmdData = new byte[strDeviceId.length() + 3];

        int len = strDeviceId.getBytes().length;

        cmdData[0] = (byte) 0x5A;
        if( len > 24){
            cmdData[1] = (byte) 0x19;
        }else {
            cmdData[1] = (byte) (len + 1);
        }
        cmdData[2] = 0x09;
        System.arraycopy(strDeviceId.getBytes(), 0, cmdData, 3, len);
        sendCmdToCan(cmdData,cmdData.length);
    }

    /**
     * 设置系统音量
     * @param data
     */
    private void setSystemVolume(int data){
        if(audioManager != null ) {
            audioManager.setStreamVolume(AudioManager.STREAM_SYSTEM, data, 0);
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, data, 0);
        }
    }

    private void sendErrorCode(){
        byte[] cmdData = new byte[6];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = (byte) 0x04;
        cmdData[2] = (byte) 0xAA;


        float voltage = Util.getVoltage();
        if(voltage < 8.5f){
            cmdData[3] = (byte) 0x80;
        }else if(voltage > 16.5f){
            cmdData[3] = (byte) 0x40;
        }else {
            cmdData[3] = (byte) 0x00;
        }
        cmdData[4] = (byte) 0x00;
        cmdData[5] = (byte) 0x00;
        sendCmdToCan(cmdData,cmdData.length);
    }

    private void sendRadioStatus(){
        byte[] cmdData = new byte[5];
        cmdData[0] = (byte) 0x5A;
        cmdData[1] = (byte) 0x03;
        cmdData[2] = 0x0A;
        cmdData[3] = 0x01;
        cmdData[4] = 0x01;
        sendCmdToCan(cmdData,cmdData.length);
    }

    @Override
    public void languageChang(int language) {
        super.languageChang(language);
        initSetting();
        mCandata.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCandata, 0);
    }

    @Override
    public void NaviInfoChange(Intent intent) {

        if (AutoCanBusType.eCBT_OD_CHERY_19_JETOUR_X90 == CanApp.getCanBusType()){
            //路径剩余距离
            int remainDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0);
            //车身方向
            int cardirection = intent.getIntExtra(GuideInfoExtraKey.CAR_DIRECTION, 0);
            //导航信息
            //转向图标编号
            int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
            byte[] data = new byte[8];
            data[0] = (byte) 0xC9;
            data[1] = 0x06;
            data[2] =
                    data[3] = getDirection(cardirection);
            data[4] = (byte) (remainDistance & 0xff);
            data[5] = (byte) (remainDistance >> 8);
            data[6] = (byte) (remainDistance >> 16);
            data[7] = (byte) getNaviDirection(naviIcon);
            sendCmdToCan(data,data.length);

            //道路信息
            String roadName = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);
            int length_title = 0;
            try {
                if (roadName == null){
                    length_title = 0;
                }else {
                    length_title = roadName.getBytes("UTF-16LE").length;
                }

            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            byte[] title_arr = new byte[length_title + 4];
            for (int index = 0; index < title_arr.length; index++) {
                title_arr[index] = (byte) 0x00;
            }

            title_arr[0] = (byte) 0xca;
            title_arr[1] = (byte) (length_title+3);
            title_arr[2] = (byte) 0x11;
            sendSrcCmdByCharSet(title_arr, roadName, 3, "UTF-16LE");
            title_arr = null;
        }
    }

    private byte getDirection(int direction){
        byte result = 0x00;
        //根据正北顺时针角度划分方位
        if((direction>=0 && direction <30) || direction>=300 ){
            result = 0x00;//北
        }else if(direction>=30 && direction <60){
            result = 0x02;//东北
        }else if(direction>=60 && direction <120){
            result = 0x03;//东
        }else if(direction>=120 && direction <150){
            result = 0x04;// 东南
        }else if(direction>=150 && direction <210){
            result = 0x05;// 南
        }else if(direction>=210 && direction <240){
            result = 0x06;// 西南
        }else if(direction>=240 && direction <300){
            result = 0x07;// 西
        }else if(direction>=300 && direction <330){
            result = 0x08;// 西北
        }
        return result;
    }

    private int getNaviDirection(int direction){
        int ndirection = 0;
        if (direction == 1) {
            ndirection = 0;
        }
        else if (direction == 9) {//直行图标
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
        else if (direction == 8) {//左转掉头图标？？
            ndirection = 6;
        }
        else if (direction == 19) {//右转掉头图标
            ndirection = 7;
        }
        else if (direction == 6) {//左后方图标
            ndirection = 8;
        }
        else if (direction == 7) {//右后方图标
            ndirection = 9;
        }
        return ndirection;
    }

    @Override
    public void timeSet(Time time) {
        super.timeSet(time);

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

        byte[] data = new byte[9];
        data[0] = (byte) 0xA6;
        data[1] = (byte) 0x07;
        data[2] = (byte) (time.year - 2000);
        data[3] = (byte) (time.month + 1);
        data[4] = (byte) time.monthDay;
        if (timeFormat==1) { //12
            data[5] = (byte) ( time.hour | 0x80);
        } else { //24
            data[5] = (byte) time.hour;
        }
        data[6] = (byte) time.minute;
        data[7] = (byte) 0x00;
        data[8] = (byte) 0x00;
        sendCmdToCan(data, data.length);
    }

}
