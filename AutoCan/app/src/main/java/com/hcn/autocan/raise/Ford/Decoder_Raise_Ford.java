package com.hcn.autocan.raise.Ford;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.radio.RadioInfo;
import android.radio.RadioPlayer;
import android.text.format.Time;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.RadarView;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder;
import com.hcn.autocan.hiworld.ford.FordChairSettingFragment;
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
import com.hcn.autocan.raise.Ford.FordEQDataInfo.OnClickInterface;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.sync.SyncData;
import com.hcn.autocan.ui.sync.SyncFragment;
import com.hcn.autocan.ui.sync.SyncItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;

import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_BAND;
import static android.carsource.McuConstant.K_MUTE;
import static android.carsource.McuConstant.K_POWER;

/**
 * 2018-09-30
 */
public class Decoder_Raise_Ford extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "raise Ford-->";
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    int mHaveParkAssist = 0;
    String KEY_PARK_ASSIST = "ford_park_flag";
    private CanData_Raise_Ford mCanbusData;

    public final int UPDATE_ACTIVE_PARK = 0x01;
    public final int HIDE_ACTIVE_PARK = 0x03;

    //售后20200720 19 领界无方向盘加热 只做 标注了 13 的功能。
    int[] AIR_INVISIBLE_ID_LJ = {
            R.id.air_set_ion,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_steer,
            R.id.air_set_wind_up,
            R.id.air_set_dual,
            R.id.air_set_rear,

    };

    int[] VISIBLE_ID_LJ = {
            R.id.air_set_ac_max,
            R.id.air_set_max_front,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_air_lock_rear,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind
    };


    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_wind_up,
            R.id.air_set_steer,
            R.id.air_set_rear,
            R.id.air_set_air_lock_rear,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_auto,
            R.id.air_set_max_front,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_ac,
            R.id.air_set_cycle_btn,
            R.id.air_set_ac_max,
            R.id.air_set_air_off_on,
    };

    int[] VISIBLE_ID_Escape = {
            R.id.air_set_aar,
            R.id.air_set_wind_up,
            R.id.air_set_steer,
            R.id.air_set_rear,
            R.id.air_set_air_lock_rear,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_auto,
            R.id.air_set_max_front,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_ac,
            R.id.air_set_cycle_btn,
            R.id.air_set_ac_max,
            R.id.air_set_air_off_on,
    };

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

    int[] VISIBLE_ID_MUSTANG = {
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_ac_max,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_mode,
    };

    int[] INVISIBLE_ID_MUSTANG = {
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_dual,
    };

    int[] VISIBLE_ID_Everest = {
            R.id.air_set_ac_max,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_max_front,
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_rear,
            R.id.air_set_air_lock_rear,
    };

    int[] INVISIBLE_ID_Everest = {
            R.id.air_set_fornt_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_mode,
    };

    int[] INVISIBLE_ID_REAR_Everest = {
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

    int[] VISIBLE_ID_Ranger = {
            R.id.air_set_ac_max,
            R.id.air_set_ac,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_dual,
            R.id.air_set_max_front,
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_left_heat,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_heat,
            R.id.air_set_right_chair_wind,
    };

    int[] INVISIBLE_ID_Ranger = {
            R.id.air_set_wind_mode,
    };


    int[][] Menu = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_car_pc, R.string.main_sync}
    };
    int[][] MenuF250 = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_tpms, R.string.TPMS},
    };

    int[][] MenuF150 = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_car_pc, R.string.main_sync},
            {R.drawable.can_cabin_n, R.string.auxiliarySeat}
    };

    int[][] Lincoln_Menu = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
//			{ R.drawable.can_tpms, R.string.TPMS },
//			{ R.drawable.can_park_n, R.string.FordActivePark },	//里面有打开/关闭功能
//			{ R.drawable.can_car_pc, R.string.main_sync}
    };
    int[][] Lincoln_Menu_CD = {{R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_cd, R.string.main_carcd},
//			{ R.drawable.can_tpms, R.string.TPMS },
//			{ R.drawable.can_park_n, R.string.FordActivePark },	//里面有打开/关闭功能
//			{ R.drawable.can_car_pc, R.string.main_sync}
    };

    int[][] Menu_YEMA_CD = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_radio, R.string.main_radio},
            {R.drawable.can_cd, R.string.main_carcd},
            {R.drawable.can_car_pc, R.string.main_sync}
    };
    int[][] Menu_ALL = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_tpms, R.string.TPMS},
            {R.drawable.can_radio, R.string.main_radio},
            {R.drawable.can_cd, R.string.main_carcd},    //点击发送指令
//			{ R.drawable.can_park_n, R.string.FordActivePark },	//里面有打开/关闭功能
            {R.drawable.can_car_pc, R.string.main_sync}
    };

    int[][] menuMondeoHybrid = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_power, R.string.main_power},
    };

    int[][] menuEscape = {
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[][] menuMUSTANG = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[][] menu_setting = {
            {R.drawable.can_setting, R.string.main_canset},
    };

    int[][] menuRanger = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[][] menu_setting_info_air = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    private FordEQDataInfo mEqDataInfo = null;

    @Override
    public int[][] getMainMenuItemData() {
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_MondeoHybrid) {
            return menuMondeoHybrid;
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_20Escape) {
            return menuEscape;
        }
        if (AutoCanBusType.eCBT_RAISE_FORD_YM_CD == CanApp.getCanBusType()) {
            return Menu_YEMA_CD;
        } else if (AutoCanBusType.eCBT_RAISE_FORD_ALL == CanApp.getCanBusType()) {
            return Menu_ALL;
        } else if (AutoCanBusType.eCBT_RAISE_FORD_F150 == CanApp.getCanBusType()) {
            MenuF150[2][0] = 0;
            MenuF150[4][0] = 0;
            return MenuF150;
        } else if (AutoCanBusType.eCBT_RAISE_FORD_TXZ == CanApp.getCanBusType()) {
            return MenuF150;
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_14MUSTANG) {
            return menuMUSTANG;
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_23Everest) {
            return menu_setting_info_air;
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_17_20Ranger) {
            return menuRanger;
        }

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_22TRANSIT
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_KUGA_PUMA) {
            return menu_setting;
        }
        if ((AutoCanBusType.eCBT_RAISE_FORD_19LJ != CanApp.getCanBusType())
                && (AutoCanBusType.eCBT_RAISE_FORD_21TR != CanApp.getCanBusType())
        ) {
            Menu[4][0] = 0;// 不带胎压0x63的隐藏图标，13除外(领界)
        }
        if (AutoCanBusType.eCBT_RAISE_LINCOLN_17PILOT == CanApp.getCanBusType()) {
            return Lincoln_Menu;
        }
        if (AutoCanBusType.eCBT_RAISE_LINCOLN_17MAINLAND == CanApp.getCanBusType()) {
            return Lincoln_Menu_CD;
        }
        if (AutoCanBusType.eCBT_RAISE_FORD_12F150 == CanApp.getCanBusType()) {
            Menu[5][0] = 0;
        }
        if (AutoCanBusType.eCBT_RAISE_FORD_2014_F250 == CanApp.getCanBusType()) {
            return MenuF250;
        }
        if (AutoCanBusType.eCBT_RAISE_FORD_2013_EXPEDITION == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_FORD_2024_MAVERICK == CanApp.getCanBusType()) {
            return menuMUSTANG;
        }
        return Menu;
    }

    public Decoder_Raise_Ford(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj_rear = new AIR();
        if (AutoCanBusType.eCBT_RAISE_FORD_19LJ == CanApp.getCanBusType()) {
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_LJ);
            air_obj.setVisibleID(VISIBLE_ID_LJ);
            air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        } else if (AutoCanBusType.eCBT_RAISE_FORD_20Escape == CanApp.getCanBusType()) {
            air_obj.setInvisibleID(AIR_INVISIBLE_ID);
            air_obj.setVisibleID(VISIBLE_ID_Escape);
            air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        } else if (AutoCanBusType.eCBT_RAISE_FORD_14MUSTANG == CanApp.getCanBusType()) {
            air_obj.setInvisibleID(INVISIBLE_ID_MUSTANG);
            air_obj.setVisibleID(VISIBLE_ID_MUSTANG);
        } else if (AutoCanBusType.eCBT_RAISE_FORD_23Everest == CanApp.getCanBusType()) {
            air_obj.setInvisibleID(INVISIBLE_ID_Everest);
            air_obj.setVisibleID(VISIBLE_ID_Everest);
            air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR_Everest);
        } else if (AutoCanBusType.eCBT_RAISE_FORD_17_20Ranger == CanApp.getCanBusType()) {
            air_obj.setInvisibleID(INVISIBLE_ID_Ranger);
            air_obj.setVisibleID(VISIBLE_ID_Ranger);
        } else {
            air_obj.setInvisibleID(AIR_INVISIBLE_ID);
            air_obj.setVisibleID(VISIBLE_ID);
            if (AutoCanBusType.eCBT_RAISE_FORD_2013_EXPEDITION == CanApp.getCanBusType()) {
                INVISIBLE_ID_REAR[11] = 0;
            }
            air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        }

        angle_0x7d_flag = false;

        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        carSet = Settings.System.getInt(mServiceContext.getContentResolver(), key_car_set, 0);
        if (carSet == 2) {
            RadarView.setIsRardar_16(true);
            mRadarVedioView.setMisRardar_16(true);
        }
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanData_Raise_Ford();
        }
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();

        if (mEqDataInfo == null) {
            mEqDataInfo = new FordEQDataInfo();
            mEqDataInfo.m_bMaxBalance = 14;
            mEqDataInfo.m_bMaxTre = 14;
            mEqDataInfo.m_bMaxBass = 14;
            mEqDataInfo.m_bMaxMid = 14;
            mEqDataInfo.m_bMaxAttenuation = 14;
            mEqDataInfo.m_bMaxCurrVol = 30;

            mEqDataInfo.m_bMinTre = 1;
            mEqDataInfo.m_bMinBass = 1;
            mEqDataInfo.m_bMinMid = 1;
            mEqDataInfo.m_bMinBalance = 1;
            mEqDataInfo.m_bMinAttenuation = 1;
            mEqDataInfo.m_bMinVol = 0;
            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.m_bHaveReset = true;
            mEqDataInfo.m_bHaveBoom = false;
            mEqDataInfo.m_bHaveOnOffTemp = false;
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;

            mEqDataInfo.hasSurroundSound = true;

            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }

        front_left_tpms = new TPMS(mContext);
        front_right_tpms = new TPMS(mContext);
        rear_left_tpms = new TPMS(mContext);
        rear_right_tpms = new TPMS(mContext);
        bk_tpms = new TPMS(mContext);
    }

    @Override
    public void RequestData() {
        sendStringCmd("90022100");
        sendStringCmd("90023000");
        sendStringCmd("830101");
        try {

            Thread.sleep(200);
            sendStringCmd("810101"); // connect cmd
            Thread.sleep(500);
            sendStringCmd("90022100");
            Thread.sleep(500);
            sendStringCmd("90023000");
            Thread.sleep(500);
            byte[] carTypeData = new byte[4];
            carTypeData[0] = (byte) 0x91;
            carTypeData[1] = 0x02;
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_NO_TYPEDATA_PORT) {
                return;
            }
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_FOCUS) {
                carTypeData[2] = 0x01;
            } else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_RAISE_FORD_17KUGA) {
                carTypeData[2] = 0x02;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19FOCUS
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_17_20Ranger
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_KUGA_PUMA
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2024_MAVERICK
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2024_Explorers
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2024_BRONCO) {
                carTypeData[2] = 0x04;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_FOCUS_PORT) {
                carTypeData[2] = 0x01;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_1718YH_PORT) {
                carTypeData[2] = 0x02;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19JNZ_PORT
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_MondeoHybrid) {
                carTypeData[2] = 0x05;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19LJ) {
                carTypeData[2] = 0x06;
            } else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_RAISE_FORD_19KUGA) {
                carTypeData[2] = 0x07;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_FIESTA) {
                carTypeData[2] = 0x08;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_21TR) {
                carTypeData[2] = 0x09;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_14MUSTANG) {
                carTypeData[2] = 0x0D;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_22TRANSIT) {
                carTypeData[2] = 0x0E;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_12F150 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_F150) {
                carTypeData[2] = 0x0F;
            }

            carTypeData[3] = 0x00;//默认低配
            sendCmdToCan(carTypeData, carTypeData.length);
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();

        }

    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanData_Raise_Ford();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] airArr = null;
    private int flag_rear = 0;
    private byte[] eqArr = null;
    private boolean angle_0x7d_flag = false;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x20:
                if (((pData[2] & 0xff) >= 0x70 && (pData[2] & 0xff) <= 0xF1)
                        || pData[2] == 0x2E || pData[2] == 0x2F) {
                    switch (pData[2] & 0xff) {
                        case 0xF0:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
                            break;
                        case 0xF1:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
                            break;
                        case 0x70:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_SMART_CCW);
                            break;
                        case 0x71:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_SMART_CW);
                            break;
                        case 0x2E:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
                            break;
                        case 0x2F:
                            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
                            break;
                    }
                    return false;
                }
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x21:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                // 有些协议数据size 为11 要判断长度进行兼容
                // 后座空调数据有变化时 显示后座空调信息 否则显示前座空调信息
                int rearData = 0;
                if (size >= 12) {
                    rearData = Util.getData(pData[11], 5) + pData[8] + pData[9] + Util.getData(pData[6], 7) + Util.getData(pData[6], 4) + Util.getData(pData[6], 0, 1);
                }else {
                    rearData = pData[8] + pData[9] + Util.getData(pData[6], 7) + Util.getData(pData[6], 4) + Util.getData(pData[6], 0, 1);
                }

                if (rearData != flag_rear) {
                    flag_rear = rearData;
                    ReadAirInfo_Rear(pData, size);
                } else {
                    ReadAirInfo(pData, size);
                }

                if (size >= 12) {
                    if (Util.getData(pData[11], 4) == 1) {//模式弹框

                    } else if (Util.getData(pData[11], 3) == 1) {//menu
                        PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
                    } else if (Util.getData(pData[11], 2) == 1) {//后排
                        if (mAirView.getShow()) {
                            mAirView.HideMsg();
                        }
                        mAirView_rear.Refresh();
                    }
                }

                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x22:
            case 0x23:
                if (carSet == 2) {
                    ReadRadarInfoHigh(pData, size);
                } else {
                    ReadRadarInfo(pData, size);
                }
                break;
            case 0x24://以前大部分设置项
                ReadDoorInfo(pData, size);
                ReadSettingInfo(pData, size);
                break;
            case 0x25:
                ReadCarMsg(pData, size);
                break;
            case 0x27://语言设置项
                ReadSettingInfo(pData, size);
                break;
            case 0x28://V1.05.010设置项
                readSettingEscape(pData);
                break;
            case 0x29:
                readAngleInfo(pData[3], pData[2]);
                break;
            case 0x2A:
                readPM25(pData);
                break;
            case (byte) 0x30:
                ReadVersionInfo(pData, size);
                break;
            case 0x31://蒙迪欧混动示意图
            case 0x32://整车能量状态
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_MondeoHybrid) {
                    readHybridPower(pData);
                }
                break;
            case 0x61:
                ReadSettingInfo(pData, size);
                break;
            case 0x64:
                readChairInfo(pData, size);
                break;
            case (byte) 0x62:
                if (!Util.checkDiff(pData, eqArr, pData[1], 2)) {
                    return false;
                }
                ReadEqInfo(pData, size);
                eqArr = pData;
                break;
            case 0x63:
                ReadCarMsg(pData, size);
                ReadTpmsInfo(pData, size);
                break;
            case 0x69:
                ReadCarMsg(pData, size);
                break;
            case 0x60:
                if (mHaveParkAssist == 0) {
                    return false;
                }
                ReadActiveParkInfo(pData, size);
                break;
            case 0x65:
                ReadSourceInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanRadioUI);
                NotifyUI(mCanbusData, 0);
                mCanbusData.setRefreshType(CanBaseData.CanCDType);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x67://CD状态
            case 0x66://CD播放时间
            case 0x68://CD播放曲目信息
                readCDInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanRadioUI);
                NotifyUI(mCanbusData, 0);
                mCanbusData.setRefreshType(CanBaseData.CanCDType);
                NotifyUI(mCanbusData, 0);
                break;
            case (byte) 0x83:
                ReadCarMsg(pData, size);
                break;
            case 0x40:
            case 0x50:
            case 0x51:
            case 0x52:
            case 0x53:
            case 0x55:
            case 0x56:
            case 0x78:
            case 0x79:
                readSyncInfo(pData);
                break;
            case 0x7D:
                if ((pData[2] & 0xff) == 0x08) {
                    readAngleInfo0x7D(pData[3], pData[4]);
                }
                break;
            case 0x7A:
                readRearMediaInfo(pData);
                break;
            case (byte) 0x80:
                readSourceInfo2(pData);
                break;
        }

        return false;
    }

    private void readRearMediaInfo(byte[] pData) {
        item0xCB01.setItemIndex(Util.getData(pData[2], 7));
        item0xCB02.setItemIndex(Util.getData(pData[2], 6));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readChairInfo(byte[] pData, int size) {
        if (Util.getData(pData[2], 7) == 0) {
            return;
        }
        mCanbusData.driverH = Util.getData(pData[3], 4, 7);
        mCanbusData.driverM = Util.getData(pData[3], 0, 3);
        mCanbusData.driverL = Util.getData(pData[4], 4, 7);
        mCanbusData.driverBackStatus = Util.getData(pData[4], 2, 3);
        mCanbusData.driverLowStatus = Util.getData(pData[4], 0, 1);

        mCanbusData.copilotH = Util.getData(pData[5], 4, 7);
        mCanbusData.copilotM = Util.getData(pData[5], 0, 3);
        mCanbusData.copilotL = Util.getData(pData[6], 4, 7);
        mCanbusData.copilotBackStatus = Util.getData(pData[6], 2, 3);
        mCanbusData.copilotLowStatus = Util.getData(pData[6], 0, 1);

        mCanbusData.setRefreshType(CanBaseData.CanSeatMassage);
        NotifyUI(mCanbusData, 0);
    }

    private void readSourceInfo2(byte[] pData) {
        switch (pData[2]) {
            case 0x01:
                PerformSWCKey(OpandoraKeyIndex.KEY_BAND);
                break;
            case 0x02:
            case 0x05:
                PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
                break;
            case 0x03:
                //进入蓝牙
                PerformSWCKey(OpandoraKeyIndex.KEY_CALL_ON);
                break;
            case 0x04:
                PerformSWCKey(OpandoraKeyIndex.KEY_UICC_A2DP);
                break;
            case 0x07:
                PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
                break;
            case 0x08:
                PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
                break;
        }
    }

    private void ReadSourceInfo(byte[] pData, int size) {
        if ((pData[2] & 0xff) == 0x01) {
            mCanbusData.mRadioFMAM = pData[3] & 0xff;
            int tFreq = Util.get2byteToInt(pData[4], pData[5]);
            if (mCanbusData.mRadioFMAM <= 3) {
                mCanbusData.mRadioFreq = String.format("%.2f", (tFreq / 100.f));
            } else {
                mCanbusData.mRadioFreq = String.format("%.2f", tFreq * 1.f);
            }
            if ((pData[6] & 0xff) != 0x1F) {
                mCanbusData.mRadioResertID = (pData[6] & 0xff) - 1;
            } else {
                mCanbusData.mRadioResertID = 6;
            }
            Util.goToFragment(mServiceContext,
                    RZCFordRadioFragment.class.getName());

        } else if ((pData[2] & 0xff) == 0x02) {
            mCanbusData.currTrack = Util.get2byteToInt(pData[3], pData[4]);
            mCanbusData.totalTrack = Util.get2byteToInt(pData[5], pData[6]);
            if (!Util.isPort()) {
                Util.goToFragment(mServiceContext,
                        RZCFordCDFragment.class.getName());
            }

        }
    }

    byte[] stringdata = new byte[46];

    private void readCDInfo(byte[] pData, int size) {
        if ((pData[0] & 0xff) == 0x66) {
            mCanbusData.currTimeHour = pData[2] & 0xFF;
            mCanbusData.currTimeMin = pData[3] & 0xFF;
            mCanbusData.currTimeSec = pData[4] & 0xFF;
            mCanbusData.totalTimeHour = pData[5] & 0xFF;
            mCanbusData.totalTimeMin = pData[6] & 0xFF;
            mCanbusData.totalTimeSec = pData[7] & 0xFF;
        } else if ((pData[0] & 0xff) == 0x67) {
            mCanbusData.cdState = pData[2] & 0xFF;
            mCanbusData.mIsPlay = pData[3] & 0xFF;
            mCanbusData.mIsRepeatMode = Util.getData(pData[4], 7, 7);
            mCanbusData.mIsRandomMode = Util.getData(pData[4], 6, 6);
        } else if ((pData[0] & 0xff) == 0x68) {
            if ((pData[2] & 0xff) == 0x01) {
                mCanbusData.mRadioResertID = pData[4] - 1;  //预置电台号
                Util.goToFragment(mServiceContext, RZCFordRadioFragment.class.getName());
            } else if ((pData[2] & 0xff) == 0x02) {
                mCanbusData.mIsDisRow = true;
                mCanbusData.mDisRow = pData[4];
                if (!Util.isPort()) {
                    Util.goToFragment(mServiceContext, RZCFordCDFragment.class.getName());
                }
            } else if ((pData[2] & 0xff) == 0x03) {
                mCanbusData.mIsDisRow = false;
                mCanbusData.mListRow = pData[4];
                if (!Util.isPort()) {
                    Util.goToFragment(mServiceContext, RZCFordCDFragment.class.getName());
                }
            }

            int num = 50;
            for (int i = 5; i < pData.length - 1; i++) {
                if (pData[i] == 0 && pData[i + 1] == 0) {
                    num = i;
                    break;
                }
            }
            zeroByte(stringdata);
            stringdata = Arrays.copyOfRange(pData, 5, pData.length);
            try {
                if (pData[3] == 0x00) {
                    mCanbusData.trackContent = new String(stringdata, "Unicode");
                } else {
                    mCanbusData.trackContent = new String(stringdata, "ASCII");
                }
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
    }

    void zeroByte(byte[] data) {
        for (int i = 0; i < data.length; i++) {
            data[i] = 0;
        }
    }

    /**
     * @param pData
     * @param size
     */

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if ((pData[0] & 0xff) == 0x24) {
            item_sport.setItemIndex(Util.getData(pData[4], 0, 0));
            item_light.setItemIndex(Util.getData(pData[4], 1, 1));
            item_msg.setItemIndex(Util.getData(pData[4], 2, 2));
            item_warn.setItemIndex(Util.getData(pData[4], 3, 3));
            item_parkingaid.setItemIndex(Util.getData(pData[4], 4, 4));
            item_video_zoom.setItemIndex(Util.getData(pData[4], 5, 5));
            item_mirror_keep.setItemIndex(Util.getData(pData[4], 6, 6));
            item_mile_unit.setItemIndex(Util.getData(pData[4], 7, 7));
            if ((pData[1] & 0xff) >= 6) {
                item_charging_light.setItemIndex(Util.getData(pData[7], 5, 6));
                item_hill_start_assist.setItemIndex(Util.getData(pData[7], 4));
                item_mirror_split_screen.setItemIndex(Util.getData(pData[7], 3, 3));
                item_env_light.setItemIndex(Util.getData(pData[7], 2, 2));
                item_beep.setItemIndex(Util.getData(pData[7], 1, 1));
                item_rain_sensor.setItemIndex(Util.getData(pData[7], 0, 0));
            }
            if ((pData[1] & 0xff) >= 7) {
                item_powerfold_mirrors.setItemIndex(Util.getData(pData[8], 5));
                item_ambient_light.setItemIndex(Util.getData(pData[8], 6));
                item_active_city.setItemIndex(Util.getData(pData[8], 7));
            }
            item_auto_beam_sensitivity.setItemIndex(Util.getData(pData[5], 6, 7));
            item_smart_unlock.setItemIndex(Util.getData(pData[5], 5));
            item_welcome_light_time.setItemIndex(Util.getData(pData[5], 3, 4));
            item_remote_window.setItemIndex(Util.getData(pData[5], 2));
            item_lineless_charge.setItemIndex(Util.getData(pData[5], 1));
            item_speed_lock.setItemIndex(Util.getData(pData[5], 0));
            item_inside_light_time.setItemIndex(Util.getData(pData[6], 6, 7));
            item_backmirror_fold_mode.setItemIndex(Util.getData(pData[6], 5));
            item_rear_fog_time.setItemIndex(Util.getData(pData[6], 4));
            item_accompany_home_time.setItemIndex(Util.getData(pData[6], 2, 3));
            item_Instrument_arrow.setItemIndex(Util.getData(pData[6], 0, 0));
        }
        if ((pData[0] & 0xff) == 0x27) {
            switch (pData[2]) {
                case 0x02:
                    item_language.setItemIndex(0);
                    break;
                case 0x03:
                    item_language.setItemIndex(1);
                    break;
                case 0x04:
                    item_language.setItemIndex(2);
                    break;
                case 0x05:
                    item_language.setItemIndex(3);
                    break;
                case 0x06:
                    item_language.setItemIndex(4);
                    break;
                case 0x07:
                    item_language.setItemIndex(5);
                    break;
                case 0x08:
                    item_language.setItemIndex(6);
                    break;
                case 0x09:
                    item_language.setItemIndex(7);
                    break;
                case 0x0A:
                    item_language.setItemIndex(8);
                    break;
                case 0x0B:
                    item_language.setItemIndex(9);
                    break;
                case 0x0C:
                    item_language.setItemIndex(10);
                    break;
                case 0x0E:
                    item_language.setItemIndex(11);
                    break;
                case 0x0F:
                    item_language.setItemIndex(12);
                    break;
                case 0x12:
                    item_language.setItemIndex(13);
                    break;
                case 0x13:
                    item_language.setItemIndex(14);
                    break;
                case 0x14:
                    item_language.setItemIndex(15);
                    break;
                case 0x15:
                    item_language.setItemIndex(16);
                    break;
                case 0x16:
                    item_language.setItemIndex(17);
                    break;
                case 0x17:
                    item_language.setItemIndex(18);
                    break;
                case 0x19:
                    item_language.setItemIndex(19);
                    break;
                case 0x1A:
                    item_language.setItemIndex(20);
                    break;
                case 0x1B:
                    item_language.setItemIndex(21);
                    break;
                case 0x1C:
                    item_language.setItemIndex(22);
                    break;
                case 0x1D:
                    item_language.setItemIndex(23);
                    break;
                case 0x1F:
                    item_language.setItemIndex(24);
                    break;
            }

        }
        if ((pData[0] & 0xff) == 0x61) {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19LJ) {
                if (Util.getData(pData[2], 0, 6) < 8) {
                    item_atmos_color.setItemIndex(Util.getData(pData[2], 0, 6));
                    mAtmosColor = Util.getData(pData[2], 0, 6);
                }
                mAtmosBrightness = pData[3];
                item_atmos_bright.setShowValue("" + mAtmosBrightness);
            } else {
                if (Util.getData(pData[2], 0, 6) == 1) {
                    item_atmos_lampt_blue1.setItemIndex(pData[3]);
                } else if (Util.getData(pData[2], 0, 6) == 2) {
                    item_atmos_lampt_orange.setItemIndex(pData[3]);
                } else if (Util.getData(pData[2], 0, 6) == 3) {
                    item_atmos_lampt_blue2.setItemIndex(pData[3]);
                } else if (Util.getData(pData[2], 0, 6) == 4) {
                    item_atmos_lampt_red.setItemIndex(pData[3]);
                } else if (Util.getData(pData[2], 0, 6) == 5) {
                    item_atmos_lampt_green.setItemIndex(pData[3]);
                } else if (Util.getData(pData[2], 0, 6) == 6) {
                    item_atmos_lampt_blue3.setItemIndex(pData[3]);
                } else if (Util.getData(pData[2], 0, 6) == 7) {
                    item_atmos_lampt_purple.setItemIndex(pData[3]);
                }
            }
        } else if ((pData[0] & 0xff) == 0x64) {
            //item_functional_status.setItemIndex(Util.getData(pData[2],7,7));
            item_mian_side_function.setItemIndex(Util.getData(pData[2], 5, 6));
            item_copilot_side_function.setItemIndex(Util.getData(pData[2], 3, 4));
            item_mian_adjust_high.setShowValue(Util.getData(pData[3], 4, 7) + "");
            item_mian_adjust_mid.setShowValue(Util.getData(pData[3], 0, 3) + "");
            item_mian_adjust_low.setShowValue(Util.getData(pData[4], 4, 7) + "");
            item_mian_massage_backrest.setItemIndex(Util.getData(pData[4], 2, 3));
            item_mian_massage_cushion.setItemIndex(Util.getData(pData[4], 0, 1));
            item_copilot_adjust_high.setShowValue(Util.getData(pData[5], 4, 7) + "");
            item_copilot_adjust_mid.setShowValue(Util.getData(pData[5], 0, 3) + "");
            item_copilot_adjust_low.setShowValue(Util.getData(pData[6], 4, 7) + "");
            item_copilot_massage_backrest.setItemIndex(Util.getData(pData[6], 2, 3));
            item_copilot_massage_cushion.setItemIndex(Util.getData(pData[6], 0, 1));
        }
//		initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void ReadEqInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mEqDataInfo.m_attenuation = (byte) Util.getData(pData[3], 0, 3);
        mEqDataInfo.m_balance = (byte) Util.getData(pData[4], 4, 7);

        mEqDataInfo.m_bTre = (byte) Util.getData(pData[2], 4, 7);
        mEqDataInfo.m_bMid = (byte) Util.getData(pData[2], 0, 3);
        mEqDataInfo.m_bBass = (byte) Util.getData(pData[3], 4, 7);
        mEqDataInfo.m_bSpeedOfLinkage = (byte) Util.getData(pData[4], 0, 3);
        mEqDataInfo.mSurroundSound = Util.getData(pData[5], 7);
        mEqDataInfo.all_round_value = Util.getData(pData[5], 5, 6);
        mEqDataInfo.m_bCurrVol = pData[6];
        if (pData[7] == 0) {
            mEqDataInfo.eq_kind = 1;
        } else {
            mEqDataInfo.eq_kind = 2;
        }
        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[1]);

    }

    /**
     * @param pData
     * @param size
     */
    private void Read360Info(byte[] pData, int size) {
    }

    @Override
    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    // 车门数据有变化才刷新
    int old_door_data;
    ICarInfoItem AirBagState = new CarInfoItem();

    private void ReadDoorInfo(byte[] pData, int size) {
        mDoorView.mFront = Util.getData(pData[2], 2, 2);
        mDoorView.mRear = Util.getData(pData[2], 3, 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[2], 2, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[2], 2, 7);

        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        AirBagState.setTitle(getStr(R.string.RenaultAirBagState));
        AirBagState.setValue(Util.getData(pData[8], 4) == 1 ? getStr(R.string.ON) : getStr(R.string.OFF));
        if (!myCarInfoList.contains(AirBagState)) {
            myCarInfoList.add(AirBagState);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void ReadCarInfo(byte[] pData, int size) {
        // 方控
        Log.e("XYG", "pData[2]=" + (pData[2] & 0xFF));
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

        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 7);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 7);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 7);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 7);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 7);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 7);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 7);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5], 7);
        }
        if (pData[0] == 0x23) {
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
        level_temp = 8;

        switch (level) {
            case 4:
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData == 2) {
                    level_temp = 5;
                } else if (radarData == 3) {
                    level_temp = 3;
                } else if (radarData == 4) {
                    level_temp = 1;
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
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData >= 2 && radarData <= 6) {
                    level_temp = 6;
                } else if (radarData >= 7 && radarData <= 11) {
                    level_temp = 5;
                } else if (radarData >= 12 && radarData <= 16) {
                    level_temp = 4;
                } else if (radarData >= 17 && radarData <= 21) {
                    level_temp = 3;
                } else if (radarData >= 22 && radarData <= 26) {
                    level_temp = 2;
                } else if (radarData >= 27 && radarData <= 0x1F) {
                    level_temp = 1;
                }
                break;
        }

        if (radarData > 0x1F || radarData <= 0) {
            level_temp = 8;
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

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 7, 7));
        // air_obj.ACMax(Util.getData(pData[2],5,5));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        // air_obj.Sync(Util.getData(pData[2], 4, 4));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.maxFront(Util.getData(pData[2], 1, 1));
        air_obj.rearDisFog(Util.getData(pData[2], 0, 0));
        air_obj.frontDisFog(Util.getData(pData[6], 5, 5));
        air_obj.setHeatSteer(Util.getData(pData[6], 3, 3));
        if (1 == Util.getData(pData[6], 2, 2)) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));

        air_obj.windLevelMax(7);
        if (Util.getData(pData[3], 0, 3) <= 7) {
            air_obj.windLevel(Util.getData(pData[3], 0, 3));
            air_obj.SmallAuto(0);
        } else {
            air_obj.SmallAuto(1);
        }
        temp_unit = Util.getData(pData[6], 6, 6); // 0 摄氏度 1 华氏度
        step = 0.5f;

        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[4] & 0xFF) == 0x7F) {
            air_obj.setLeftTemp("HI");
        } else if ((pData[4] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("--");
        } else {
            float temp = Util.get1byteToShort(pData[4]) * step;
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + temp + "℉");
            } else {
                air_obj.setLeftTemp("" + temp + "℃");
            }
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LOW");
        } else if ((pData[5] & 0xFF) == 0x7F) {
            air_obj.setRightTemp("HI");
        } else if ((pData[5] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("--");
        } else {
            float temp = Util.get1byteToShort(pData[5]) * step;
            if (temp_unit == 1) {
                air_obj.setRightTemp("" + temp + "℉");
            } else {
                air_obj.setRightTemp("" + temp + "℃");
            }
        }
        int leftChairHeat = Util.getData(pData[10], 0, 3);
        if (0 == leftChairHeat) {
            air_obj.leftChairHeat(0);
            air_obj.leftChairWind(0);
        } else if (4 <= leftChairHeat && 6 >= leftChairHeat) {
            air_obj.leftChairHeat(leftChairHeat - 3);
            air_obj.leftChairWind(0);
        }else if (1 <= leftChairHeat && 3 >= leftChairHeat) {
            air_obj.leftChairWind(leftChairHeat);
            air_obj.leftChairHeat(0);
        }

        int rightChairHeat = Util.getData(pData[10], 4, 7);
        if (0 == rightChairHeat) {
            air_obj.rightChairHeat(0);
            air_obj.rightChairWind(0);
        } else if (4 <= rightChairHeat && 6 >= rightChairHeat) {
            air_obj.rightChairHeat(rightChairHeat - 3);
            air_obj.rightChairWind(0);
        }else if (1 <= rightChairHeat && 3 >= rightChairHeat) {
            air_obj.rightChairWind(rightChairHeat);
            air_obj.rightChairHeat(0);
        }

        if (size >= 12) {
            air_obj.setWindIntensity(Util.getData(pData[11], 6, 7) + 1);
        }

        int outdoorData = pData[7];
        if (outdoorData != old_outdoor_data) {
            if (temp_unit == 0) {
                mCanbusData.outdoortemp = String.format("%d", outdoorData)
                        + mServiceContext.getString(R.string.Centigrade);
            } else if (temp_unit == 1) {
                outdoorData = (int) (((float) outdoorData) * 1.8f + 32);
                mCanbusData.outdoortemp = String.format("%d", outdoorData)
                        + mServiceContext.getString(R.string.Fahrenheit);
            }
            if (pData[7] < (byte) -40 || pData[7] > 86) {//范围外显示--
                mCanbusData.outdoortemp = "--";
            }
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = outdoorData;
            // 取消室外温度变化导致的弹窗
            return;
        }
        if (Util.isPort()) {
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
                    && CanApp.air_show) {
                if (mAirView_rear.getShow()) {
                    mAirView_rear.HideMsg();
                }
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        } else {
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                    && CanApp.air_show) {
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

        air_obj_rear.windLevelMax(7);
        air_obj_rear.windLevel(pData[8]);
        if (Util.getData(pData[9], 7) == 0x01) {
            if (Util.getData(pData[9], 0, 6) == 0x00) {
                air_obj_rear.setLeftTemp("LO");
            } else if (Util.getData(pData[9], 0, 6) == 0x7F) {
                air_obj_rear.setLeftTemp("HI");
            } else if (Util.getData(pData[9], 0, 6) == 0x7E) {
                air_obj_rear.setLeftTemp("--");
            } else {
                if (temp_unit == 0) {
                    air_obj_rear.setLeftTemp(Util.getData(pData[9], 0, 6) * step + mServiceContext.getString(R.string.Centigrade));
                } else if (temp_unit == 1) {
                    air_obj_rear.setLeftTemp(Util.getData(pData[9], 0, 6) * step + mServiceContext.getString(R.string.Fahrenheit));
                }
            }
        } else if (Util.getData(pData[9], 7) == 0x00) {
            air_obj_rear.setLeftTemp(Util.getData(pData[9], 0, 6) + "");
        }
//		air_obj_rear.setLeftTemp(pData[9]+" r");
        air_obj_rear.setRightTemp("REAR");
        air_obj_rear.BigAuto(Util.getData(pData[11], 5));

        air_obj_rear.airPower(Util.getData(pData[6], 7));
        air_obj_rear.LockRear(Util.getData(pData[6], 4));
        air_obj_rear.windMode(getRearWindMode(Util.getData(pData[6], 1), Util.getData(pData[6], 0)));

        if ((air_obj_rear.getPowerFlag() == 1)
                && CanApp.air_show) {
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

    private int getRearWindMode(int parreWind, int downWind) {
        if (parreWind == 1 && downWind == 1) {
            return MyContants.WM_PARALLEL_DOWN;
        } else if (parreWind == 1 && downWind == 0) {
            return MyContants.WM_PARALLEL;
        } else if (parreWind == 0 && downWind == 1) {
            return MyContants.WM_DOWN;
        } else {
            return MyContants.WM_NULL;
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x05:
                //福特福克斯 售后新增语音按键模式
                if (AutoCanBusType.eCBT_RAISE_FORD_19FOCUS == CanApp.getCanBusType()) {
                    int voiceType = (Integer) mSharedPreferencesUtil.get("raise_ford_voice_type", 0);
                    if (voiceType == 0) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                    } else {
                        Util.goToFragment(mServiceContext, SyncFragment.class.getName());
                    }
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                }
                break;
            case 0x06://短按语音，长按接电话
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0B:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
//			} else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
//				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0C:
//			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
//				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
//			} else {
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
//			}
                break;
            case 0x0E:// 上一曲，菜单上
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0F:// 下一曲，菜单下
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x10:// 上一曲，菜单左
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x11:// 下一曲，菜单右
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x12:// 上一曲，菜单OK
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x13://导航
            case 0x14://DEST
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
                break;
            case 0x16:
                Util.goToFragment(mServiceContext,
                        Fragment_AirSetMondeo.class.getName());
                break;
            case 0x20:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_0;
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
                break;
            case 0x24:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
                break;
            case 0x25:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
                break;
            case 0x26:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
                break;
            case 0x27:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_7;
                break;
            case 0x28:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_8;
                break;
            case 0x29:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_9;
                break;
            case 0x30:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x31:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x32:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x33: // power 短按是静音 长按是power。
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x34:
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x35:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x36:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x37:
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x38:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x39:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x3D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
                break;
            case 0x3F: // power 短按是静音 长按是power。
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x48:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x4B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x4C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x50:
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x49:
            case 0x52:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x4A:
            case 0x53:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x54:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x56:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x57:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x59:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x5A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x5B:
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x5C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x66:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x67:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x68://SETTING
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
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
            if (mCurrentSWCKeyCode == K_POWER) {
                PerformSWCKey(K_MUTE);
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
            case Besturn16B50Decoder.SHORT_PRESS_RPT:// 长按RPT进导航
                PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
                break;
            case OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP://语音长按接电话
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
                } else {
                    PerformSWCKey(OpandoraKeyIndex.KEY_CALL_ON);
                }
                break;
            default:
                break;
        }
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x00:
                return 0;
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

    @Override
    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources()
                .getString(str_id);
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *
     * @param dataH
     */
    private void readAngleInfo0x7D(byte dataH, byte dataL) {
        angle_0x7d_flag = true;
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(dataL, dataH);
        if (dataL < 0) {
            direction = 1;
            eps = (65536 - eps);
            eps = eps / 10;
        } else {
            direction = -1;
            eps = eps / 10;
        }
        // Log.i(TAG, "esp "+eps);
        // Log.i(TAG, "direction "+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }


    private void readAngleInfo(byte dataH, byte dataL) {
        if (angle_0x7d_flag) {
            return;
        }
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(dataL, dataH);
        if (dataL < 0) {
            direction = 1;
            eps = (65536 - eps);
            eps = eps / 10;
        } else {
            direction = -1;
            eps = eps / 10;
        }
        // Log.i(TAG, "esp "+eps);
        // Log.i(TAG, "direction "+direction);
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
    public IAir getAirBean_rear() {
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

    @Override
    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirView;
    }

    @Override
    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub

        byte[] title_arr = new byte[27];
        for (int index = 0; index < title_arr.length; index++) {
            title_arr[index] = (byte) 0x00;
        }
        title_arr[0] = (byte) 0xC1;
        title_arr[1] = (byte) 25;
        title_arr[2] = 0x01;
        title_arr[3] = (byte) (mCurrentIndex & 0xff);
        title_arr[4] = (byte) (mCurrentIndex >> 8 & 0xff);
        title_arr[5] = (byte) (mTotleIndex & 0xff);
        title_arr[6] = (byte) (mTotleIndex >> 8 & 0xff);
        sendSrcCmdByCharSet(title_arr, mTitle, 7, "UTF-16BE");
        title_arr = null;

        byte[] mArtistArr = new byte[27];
        for (int index = 0; index < mArtistArr.length; index++) {
            mArtistArr[index] = (byte) 0x00;
        }
        mArtistArr[0] = (byte) 0xC1;
        mArtistArr[1] = (byte) 25;
        mArtistArr[2] = 0x02;
        mArtistArr[3] = (byte) (mCurrentIndex & 0xff);
        mArtistArr[4] = (byte) (mCurrentIndex >> 8 & 0xff);
        mArtistArr[5] = (byte) (mTotleIndex & 0xff);
        mArtistArr[6] = (byte) (mTotleIndex >> 8 & 0xff);
        sendSrcCmdByCharSet(mArtistArr, mArtist, 7, "UTF-16BE");
        mArtistArr = null;
    }

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);
        byte[] btStatusArr = new byte[6];
        btStatusArr[0] = (byte) 0xC7;
        btStatusArr[1] = 0x04;
        btStatusArr[2] = (byte) (BTinfo2.bt_signal << 4 | BTinfo2.bt_battery);
        int btStatus = 0;
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
            btStatus = 2;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
            btStatus = 3;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
            btStatus = 6;
        }

        // 0 disconnect //1 connecting //2 disconnecting //3 connected
        int btConn = 0;
        if (BTinfo.state == 0) {
            btConn = 0;
        } else if (BTinfo.state == 1) {
        } else if (BTinfo.state == 3) {
            btConn = 1;
        }

        if (btStatus == 0) {
            btStatusArr[3] = (byte) btConn;
        } else {
            btStatusArr[3] = (byte) btStatus;
        }

        // btStatusArr[4]= (byte) (BTinfo.mCallSecond);
        // btStatusArr[5]= (byte) (btConn<<4|btStatus);
        btStatusArr[4] = (byte) (BTinfo.mCallSecond >> 8 & 0xFF);
        btStatusArr[5] = (byte) (BTinfo.mCallSecond & 0xFF);
        sendCmdToCan(btStatusArr, btStatusArr.length);

        String name = BTinfo.mPhoneName;
        byte[] name_arr = new byte[23];
        for (int index = 0; index < name_arr.length; index++) {
            name_arr[index] = 0x46; // ASSIIC F
        }
        name_arr[0] = (byte) 0xCA;
        name_arr[1] = (byte) 21;
        name_arr[2] = (byte) 0x01;
        Log.i(TAG, "bt number " + BTinfo.mBTCALLNumber);
        sendSrcCmdByCharSet(name_arr, name, 3, "UTF-16BE");
        name_arr = null;

        byte[] btName_arr = new byte[23];
        String btName = BTinfo.mBTCALLUser;
        for (int index = 0; index < btName_arr.length; index++) {
            btName_arr[index] = 0x00; // ASSIIC F
        }
        btName_arr[0] = (byte) 0xCA;
        btName_arr[1] = (byte) 21;
        btName_arr[2] = (byte) 0x03;
        Log.i(TAG, "bt mBTCALLUser " + BTinfo.mBTCALLUser);
        sendSrcCmdByCharSet(btName_arr, btName, 3, "UTF-16BE");
        btName_arr = null;
    }

    /**
     * @param srcCmd 所有数据
     * @param cmd    真实数据字符串
     * @param offset
     */
    @Override
    public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd,
                                                 int offset, String charSet) {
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
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes(charSet);
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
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

    public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {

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
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);
        byte[] pData = new byte[16];
        switch (curMode) {
            case AppMode.TUNER:
                // sendStringCmd("820101");
                // sendStringCmd("C0020101");
                sendStringCmd("830101");
                RadioInfo();
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                // sendStringCmd("820104");
                // sendStringCmd("C0020813");
                sendStringCmd("830101");
                break;
            case AppMode.AUX:
                // sendStringCmd("820103");
                sendStringCmd("C00107");
                sendStringCmd("830100");
                break;
            case AppMode.BTA2DP:
                sendStringCmd("830101");
                // sendStringCmd("820106");
                // sendStringCmd("C0020B40");
                break;
        }
    }

    @Override
    public boolean RadioInfo() {
        byte[] radioArr = new byte[0x07];
        radioArr[0] = (byte) 0xC0;
        radioArr[1] = 0x05;
        radioArr[2] = 0x01;
        // RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
        Log.i(TAG, "RadioInfoData.RadioInfo_Freq "
                + RadioInfoData.RadioInfo_Freq);

        if (RadioInfoData.RadioInfo_band < 3) // fm
        {
            if (RadioInfoData.RadioInfo_band == 1) {
                radioArr[3] = 0x01;
            } else if (RadioInfoData.RadioInfo_band == 2) {
                radioArr[3] = 0x02;
            } else {
                radioArr[3] = 0x00;
            }
            radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);

        } else { // am
            radioArr[3] = 0x10;
            radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);

        }

        radioArr[6] = (byte) RadioInfoData.RadioInfo_FreqNum;

        Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

        sendCmdToCan(radioArr, radioArr.length);
        radioArr = null;
        //
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        byte[] volumeArr = new byte[3];
        volumeArr[0] = (byte) 0xC2;
        volumeArr[1] = 0x01;
        volumeArr[2] = (byte) vol;
        sendCmdToCan(volumeArr, volumeArr.length);
        volumeArr = null;
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0xC6;
        cmdByte[1] = (byte) 0x03;
        cmdByte[2] = (byte) 0xAC;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }

                break;

            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x02;
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x04;
                }
                break;

            case R.id.air_set_max_front:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x19;
                }
                break;

            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x17;
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x18;
                }
                break;

            case R.id.air_set_steer:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x0B;
                }
                break;

            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x05;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x06;
                }
                break;

            case R.id.air_set_left_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x07;
                }
                break;
            case R.id.air_set_right_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x09;
                }
                break;
            case R.id.air_set_left_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x08;
                }
                break;
            case R.id.air_set_right_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x0A;
                }
                break;

            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x03;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x22;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x21;
                }
                break;

            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x1E;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x1F;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x1A;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x1B;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x1C;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x1D;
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
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x20;
                }
                break;
            case R.id.air_set_left_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x14;
                }
                break;
            case R.id.air_set_left_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x13;
                }
                break;
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x10;
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x15;
                }
                break;
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x16;
                }
                break;
            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x11;
                }
                break;
            case R.id.air_set_air_lock_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x12;
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x30;
                }
                break;
            case R.id.air_set_aar://座舱新风
                cmdByte[0] = (byte) 0xC9;
                cmdByte[1] = 0x02;
                cmdByte[2] = (byte) 0x80;
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x12;
                }
                break;

        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

        return super.callBackOnTouch(v, event);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        // acc 上电时，发送时间信息。
        if (AccOn == 1) {
            right_v = 0;
            sendTimeInfo();


        }
    }

    private int carSet = 0;//0->低配，1->中配，  2->高配
    private String key_car_set = "raise_ford_cartype";

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        Time t = new Time();
        t.setToNow();
        if (t.second % 0x03 == 0) {
            byte[] carty = new byte[4];
            carty[0] = (byte) 0x91;
            carty[1] = 0x02;
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_FOCUS
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_FOCUS_PORT) {
                carty[2] = 0x01;
            } else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_RAISE_FORD_17KUGA ||
                    CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_1718YH_PORT) {
                carty[2] = 0x02;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19FOCUS
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_17_20Ranger
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_KUGA_PUMA
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2024_MAVERICK
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2024_Explorers
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2024_BRONCO
            ) {
                carty[2] = 0x04;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19LJ) {
                carty[2] = 0x06;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19JNZ_PORT
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_MondeoHybrid) {
                carty[2] = 0x05;
            } else if (CanApp.getCanBusType() == AutoCanBusType.ECBT_RAISE_FORD_19KUGA) {
                carty[2] = 0x07;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_FIESTA) {
                carty[2] = 0x08;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_21TR || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2024_Ranger) {
                carty[2] = 0x09;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_14MUSTANG) {
                carty[2] = 0x0D;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_22TRANSIT
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2018_Transit_oversea
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2023_Transit_oversea) {
                carty[2] = 0x0E;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_12F150 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_F150) {
                carty[2] = 0x0F;
            }
            carty[3] = (byte) carSet;
            sendCmdToCan(carty, carty.length);

            //空调板类型指令
            byte[] data = new byte[4];
            data[0] = (byte) 0xCF;
            data[1] = 0x02;
            data[2] = 0x01;
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2014_F250) {
                data[3] = 0x07;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_12F150) {
                data[3] = 0x05;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_17_20Ranger) {
                data[3] = 0x06;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2010_Escape) {
                data[3] = 0x04;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2023_Transit_oversea) {
                data[3] = 0x02;
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_2018_Transit_oversea) {
                data[3] = 0x01;
            }
            sendCmdToCan(data, data.length);
        }
        sendStringCmd("90022200");
        sendStringCmd("90022300");
        sendTimeInfo();
    }

    Time time = null;
    int old_minute = -1;

    private void sendTimeInfo() {
        time = new Time();
        time.setToNow();
        if (old_minute == time.minute) {
            time = null;
            return;
        }

        byte[] srcCmd = new byte[8];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0x82;
        srcCmd[1] = (byte) 0x06;
        srcCmd[2] = (byte) time.year;
        srcCmd[3] = (byte) (time.month + 1);
        srcCmd[4] = (byte) time.monthDay;
        srcCmd[5] = (byte) time.hour;
        srcCmd[6] = (byte) time.minute;
        //	srcCmd[7] = (byte) time.second;
        old_minute = time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    private final static int SHOW_RADAR = 1;
    RelativeLayout relLayout = null;

    Handler radar_Handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            // TODO Auto-generated method stub
            super.handleMessage(msg);
            switch (msg.what) {
                case SHOW_RADAR:
                    // relLayout=(RelativeLayout)mRadarVedioView.getLayout().findViewById(R.id.radar_right_show_layout);
                    // if(mCanbusData.getShow_radar()==1)
                    // {
                    // relLayout.setVisibility(View.VISIBLE);
                    // }else
                    // {
                    // relLayout.setVisibility(View.GONE);
                    // }
                    // relLayout=null;
                    break;
            }
        }
    };

    ISettingItem item_sport = new SettingItem();//牵引力控制
    ISettingItem item_light = new SettingItem();//转向灯闪烁
    ISettingItem item_msg = new SettingItem();//信息提示音
    ISettingItem item_warn = new SettingItem();//警告提示音
    ISettingItem item_track = new SettingItem();//轨迹切换
    ISettingItem item_active_city = new SettingItem(); //活跃城市
    ISettingItem item_ambient_light = new SettingItem(); //环境灯
    ISettingItem item_powerfold_mirrors = new SettingItem(); //环境灯
    ISettingItem item_parkingaid = new SettingItem();//增强泊车辅助
    ISettingItem item_video_zoom = new SettingItem();//倒车视频放大
    ISettingItem item_mirror_keep = new SettingItem();//后视保持
    ISettingItem item_mile_unit = new SettingItem();//里程单位
    ISettingItem item_charging_light = new SettingItem();//充电指示灯
    ISettingItem item_hill_start_assist = new SettingItem();//坡道启动辅助
    ISettingItem item_mirror_split_screen = new SettingItem();    //后视分屏
    ISettingItem item_env_light = new SettingItem();    //环境灯设定
    ISettingItem item_beep = new SettingItem();//蜂鸣器报警
    ISettingItem item_rain_sensor = new SettingItem();//雨量感应

    //无反馈的设置项
    ISettingItem item_unit_temp = new SettingItem();
    ISettingItem item_set_tpms = new SettingItem();

    ISettingItem item_language = new SettingItem();
    ISettingItem item_atmos_lampt_blue1 = new SettingItem();
    ISettingItem item_atmos_lampt_orange = new SettingItem();
    ISettingItem item_atmos_lampt_blue2 = new SettingItem();
    ISettingItem item_atmos_lampt_red = new SettingItem();
    ISettingItem item_atmos_lampt_green = new SettingItem();
    ISettingItem item_atmos_lampt_blue3 = new SettingItem();
    ISettingItem item_atmos_lampt_purple = new SettingItem();
    //领界设置项
    ISettingItem item_auto_beam_sensitivity = new SettingItem();
    ISettingItem item_smart_unlock = new SettingItem();
    ISettingItem item_welcome_light_time = new SettingItem();
    ISettingItem item_remote_window = new SettingItem();
    ISettingItem item_lineless_charge = new SettingItem();
    ISettingItem item_speed_lock = new SettingItem();
    ISettingItem item_inside_light_time = new SettingItem();
    ISettingItem item_backmirror_fold_mode = new SettingItem();
    ISettingItem item_rear_fog_time = new SettingItem();
    ISettingItem item_accompany_home_time = new SettingItem();
    ISettingItem item_Instrument_arrow = new SettingItem();
    //领界氛围灯
    ISettingItem item_atmos_color = new SettingItem();
    ISettingItem item_atmos_bright = new SettingItem();
    //切换高中低配
    ISettingItem item_car_setting = new SettingItem();
    //指南针
    ISettingItem item_compass_function = new SettingItem();
    ISettingItem item_compass_direction = new SettingItem();
    //座椅按摩相关
    //ISettingItem item_functional_status = new SettingItem();
    ISettingItem item_mian_side_function = new SettingItem();
    ISettingItem item_copilot_side_function = new SettingItem();
    ISettingItem item_mian_adjust_high = new SettingItem();
    ISettingItem item_mian_adjust_mid = new SettingItem();
    ISettingItem item_mian_adjust_low = new SettingItem();
    ISettingItem item_copilot_adjust_high = new SettingItem();
    ISettingItem item_copilot_adjust_mid = new SettingItem();
    ISettingItem item_copilot_adjust_low = new SettingItem();
    ISettingItem item_mian_massage_backrest = new SettingItem();
    ISettingItem item_mian_massage_cushion = new SettingItem();
    ISettingItem item_copilot_massage_backrest = new SettingItem();
    ISettingItem item_copilot_massage_cushion = new SettingItem();
    //是否支持泊车辅助的开关
    ISettingItem item_park_assist = new SettingItem();
    //空调升级
    ISettingItem itemAirUpgrade = new SettingItem();
    // 12 款F150
    ISettingItem item_eq_adjust = new SettingItem();
    ISettingItem item_eq_add = new SettingItem();
    ISettingItem item_eq_dec = new SettingItem();

    //20款锐际 新设置项
    ISettingItem item0x00 = new SettingItem();
    ISettingItem item0x01 = new SettingItem();
    ISettingItem item0x02 = new SettingItem();
    ISettingItem item0x03 = new SettingItem();
    ISettingItem item0x04 = new SettingItem();
    ISettingItem item0x05 = new SettingItem();
    ISettingItem item0x06 = new SettingItem();
    ISettingItem item0x07 = new SettingItem();

    ISettingItem item0x11 = new SettingItem();
    ISettingItem item0x12 = new SettingItem();
    ISettingItem item0x13 = new SettingItem();
    ISettingItem item0x14 = new SettingItem();
    ISettingItem item0x15 = new SettingItem();
    ISettingItem item0x17 = new SettingItem();
    ISettingItem item0x18 = new SettingItem();

    //氛围灯
    ISettingItem item0x20 = new SettingItem();
    //前照灯延迟
    ISettingItem item0x21 = new SettingItem();
    //自动远光灯
    ISettingItem item0x22 = new SettingItem();
    //日行灯
    ISettingItem item0x23 = new SettingItem();
    //伴我回家
    ISettingItem item0x24 = new SettingItem();
    //室内灯设置
    ISettingItem item0x25 = new SettingItem();
    ISettingItem item0x30 = new SettingItem();
    ISettingItem item0x40 = new SettingItem();
    ISettingItem item0x50 = new SettingItem();
    ISettingItem item0x51 = new SettingItem();
    ISettingItem item0x52 = new SettingItem();
    ISettingItem item0x53 = new SettingItem();
    ISettingItem item0x54 = new SettingItem();
    ISettingItem item0x55 = new SettingItem();
    ISettingItem item0x56 = new SettingItem();
    ISettingItem item0x57 = new SettingItem();
    ISettingItem item0x58 = new SettingItem();
    ISettingItem item0x5A = new SettingItem();
    ISettingItem item0x5B = new SettingItem();
    ISettingItem item0x5C = new SettingItem();
    ISettingItem item0x60 = new SettingItem();
    ISettingItem item0x61 = new SettingItem();
    ISettingItem item0x62 = new SettingItem();
    ISettingItem item0x63 = new SettingItem();
    ISettingItem item0x64 = new SettingItem();
    ISettingItem item0x70 = new SettingItem();
    ISettingItem item0x71 = new SettingItem();
    ISettingItem item0x72 = new SettingItem();
    ISettingItem item0xCB01 = new SettingItem();
    ISettingItem item0xCB02 = new SettingItem();

    ISettingItem itemVoice = new SettingItem();

    //20款锐际 设置分类
    ArrayList<ISettingItem> list1 = new ArrayList<ISettingItem>();
    IMenuItem menu1 = new MenuItem();
    ArrayList<ISettingItem> list2 = new ArrayList<ISettingItem>();
    IMenuItem menu2 = new MenuItem();
    ArrayList<ISettingItem> list3 = new ArrayList<ISettingItem>();
    IMenuItem menu3 = new MenuItem();
    ArrayList<ISettingItem> list4 = new ArrayList<ISettingItem>();
    IMenuItem menu4 = new MenuItem();
    ArrayList<ISettingItem> list5 = new ArrayList<ISettingItem>();
    IMenuItem menu5 = new MenuItem();
    ArrayList<ISettingItem> list6 = new ArrayList<ISettingItem>();
    IMenuItem menu6 = new MenuItem();
    ArrayList<ISettingItem> list7 = new ArrayList<ISettingItem>();
    IMenuItem menu7 = new MenuItem();

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ArrayList<ISettingItem> rearMediaList = new ArrayList<>();
    IMenuItem menuRearMeidaSetting = new MenuItem();

    Object[][] light_obj = {{R.string.golf_Minimum}, {"000000"}};

    private void initSetting() {
//		item_functional_status.setItemTitle(getStr(R.string.raise_ford_functional_status));
//		String str_functional_status[][] = {
//				{ getStr(R.string.none), getStr(R.string.hw_gm_has) },
//				{ "", "" } };
//		item_functional_status.setItemDialogStr(str_functional_status);
//		item_functional_status.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        item_mian_side_function.setItemTitle(getStr(R.string.raise_ford_mian_side_function));
        String[][] str_mian_side_function = {
                {getStr(R.string.bnr_jp_exit), getStr(R.string.raise_ford_adjust), getStr(R.string.raise_ford_massage)},
                {"C603A70A00", "C603A70A01", "C603A70A02"}};
        item_mian_side_function.setItemDialogStr(str_mian_side_function);

        item_copilot_side_function.setItemTitle(getStr(R.string.raise_ford_copilot_side_function));
        String[][] str_copilot_side_function = {
                {getStr(R.string.bnr_jp_exit), getStr(R.string.raise_ford_adjust), getStr(R.string.raise_ford_massage)},
                {"C603A70B00", "C603A70B01", "C603A70B02"}};
        item_copilot_side_function.setItemDialogStr(str_copilot_side_function);

        Object[][] mian_adjust_high = {{"0"}
                , {"000000"}};
        item_mian_adjust_high.setItemDialogObject(mian_adjust_high);
        item_mian_adjust_high.setItemTitleRid(R.string.raise_ford_mian_adjust_high);
        item_mian_adjust_high.setItemTitle(getStr(R.string.raise_ford_mian_adjust_high));
        item_mian_adjust_high.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_mian_adjust_high.setItemIndexMax(10);
        item_mian_adjust_high.setItemIndexMin(0);
        item_mian_adjust_high.setShowValue("0");
        Object[][] mian_adjust_mid = {{"0"}
                , {"000000"}};
        item_mian_adjust_mid.setItemDialogObject(mian_adjust_mid);
        item_mian_adjust_mid.setItemTitleRid(R.string.raise_ford_mian_adjust_mid);
        item_mian_adjust_mid.setItemTitle(getStr(R.string.raise_ford_mian_adjust_mid));
        item_mian_adjust_mid.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_mian_adjust_mid.setItemIndexMax(10);
        item_mian_adjust_mid.setItemIndexMin(0);
        item_mian_adjust_mid.setShowValue("0");
        Object[][] mian_adjust_low = {{"0"}
                , {"000000"}};
        item_mian_adjust_low.setItemDialogObject(mian_adjust_mid);
        item_mian_adjust_low.setItemTitleRid(R.string.raise_ford_mian_adjust_low);
        item_mian_adjust_low.setItemTitle(getStr(R.string.raise_ford_mian_adjust_low));
        item_mian_adjust_low.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_mian_adjust_low.setItemIndexMax(10);
        item_mian_adjust_low.setItemIndexMin(0);
        item_mian_adjust_low.setShowValue("0");

        Object[][] copilot_adjust_high = {{"0"}
                , {"000000"}};
        item_copilot_adjust_high.setItemDialogObject(copilot_adjust_high);
        item_copilot_adjust_high.setItemTitleRid(R.string.raise_ford_copilot_adjust_high);
        item_copilot_adjust_high.setItemTitle(getStr(R.string.raise_ford_copilot_adjust_high));
        item_copilot_adjust_high.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_copilot_adjust_high.setItemIndexMax(10);
        item_copilot_adjust_high.setItemIndexMin(0);
        item_copilot_adjust_high.setShowValue("0");
        Object[][] copilot_adjust_mid = {{"0"}
                , {"000000"}};
        item_copilot_adjust_mid.setItemDialogObject(copilot_adjust_mid);
        item_copilot_adjust_mid.setItemTitleRid(R.string.raise_ford_copilot_adjust_mid);
        item_copilot_adjust_mid.setItemTitle(getStr(R.string.raise_ford_copilot_adjust_mid));
        item_copilot_adjust_mid.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_copilot_adjust_mid.setItemIndexMax(10);
        item_copilot_adjust_mid.setItemIndexMin(0);
        item_copilot_adjust_mid.setShowValue("0");
        Object[][] copilot_adjust_low = {{"0"}
                , {"000000"}};
        item_copilot_adjust_low.setItemDialogObject(copilot_adjust_low);
        item_copilot_adjust_low.setItemTitleRid(R.string.raise_ford_copilot_adjust_low);
        item_copilot_adjust_low.setItemTitle(getStr(R.string.raise_ford_copilot_adjust_low));
        item_copilot_adjust_low.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_copilot_adjust_low.setItemIndexMax(10);
        item_copilot_adjust_low.setItemIndexMin(0);
        item_copilot_adjust_low.setShowValue("0");

        item_mian_massage_backrest.setItemTitle(getStr(R.string.raise_ford_mian_massage_backrest));
        String[][] str_mian_massage_backrest = {
                {getStr(R.string.hw_mzd_conset_off), getStr(R.string.HDF1_low), getStr(R.string.HDF1_high)},
                {"C603A70600", "C603A70601", "C603A70602"}};
        item_mian_massage_backrest.setItemDialogStr(str_mian_massage_backrest);
        item_mian_massage_cushion.setItemTitle(getStr(R.string.raise_ford_mian_massage_cushion));
        String[][] str_mian_massage_cushion = {
                {getStr(R.string.hw_mzd_conset_off), getStr(R.string.HDF1_low), getStr(R.string.HDF1_high)},
                {"C603A70700", "C603A70701", "C603A70702"}};
        item_mian_massage_cushion.setItemDialogStr(str_mian_massage_cushion);

        item_copilot_massage_backrest.setItemTitle(getStr(R.string.raise_ford_copilot_massage_backrest));
        String[][] str_copilot_massage_backrest = {
                {getStr(R.string.hw_mzd_conset_off), getStr(R.string.HDF1_low), getStr(R.string.HDF1_high)},
                {"C603A70800", "C603A70801", "C603A70802"}};
        item_copilot_massage_backrest.setItemDialogStr(str_copilot_massage_backrest);
        item_copilot_massage_cushion.setItemTitle(getStr(R.string.raise_ford_copilot_massage_cushion));
        String[][] str_copilot_massage_cushion = {
                {getStr(R.string.hw_mzd_conset_off), getStr(R.string.HDF1_low), getStr(R.string.HDF1_high)},
                {"C603A70900", "C603A70901", "C603A70902"}};
        item_copilot_massage_cushion.setItemDialogStr(str_copilot_massage_cushion);

        item_sport.setItemTitle(getStr(R.string.hw_ford_pull_ctrl));
        String[][] str_sport = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603A302", "C603A301"}};
        item_sport.setItemDialogStr(str_sport);

        item_light.setItemTitle(getStr(R.string.hw_ford_light));
        String[][] str_light = {
                {getStr(R.string.hw_ford_twinkle_1),
                        getStr(R.string.hw_ford_twinkle_3)},
                {"C603A303", "C603A304"}};
        item_light.setItemDialogStr(str_light);

        item_msg.setItemTitle(getStr(R.string.raise_ford_msg));
        String[][] ford_msg = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603A305", "C603A306"}};
        item_msg.setItemDialogStr(ford_msg);

        item_warn.setItemTitle(getStr(R.string.hw_ford_warn));
        String[][] warn = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603A307", "C603A308"}};
        item_warn.setItemDialogStr(warn);

        item_track.setItemTitle(getStr(R.string.raise_haval_line_v));
        String[][] track = {
                {getStr(R.string.Open_control_track), getStr(R.string.Open_obd_track)},
                {"C603A31C", "C603A31D"}};
        item_track.setItemDialogStr(track);

        item_active_city.setItemTitle(getStr(R.string.str_active_city));
        String[][] strActive = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603A31F", "C603A31E"}};
        item_active_city.setItemDialogStr(strActive);

        item_ambient_light.setItemTitle(getStr(R.string.str_ambient_light));
        String[][] strAmbient = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603A321", "C603A320"}};
        item_ambient_light.setItemDialogStr(strAmbient);

        item_powerfold_mirrors.setItemTitle(getStr(R.string.str_powerfold_mirrors));
        String[][] strPowerfold = {
                {getStr(R.string.str_do_not_lock), getStr(R.string.str_fold_on_lock)},
                {"C603A323", "C603A322"}};
        item_powerfold_mirrors.setItemDialogStr(strPowerfold);

        item_parkingaid.setItemTitle(getStr(R.string.EnhancedParkingAid));
        String[][] str_parkingaid = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603AD00", "C603AD01"}};
        item_parkingaid.setItemDialogStr(str_parkingaid);

        item_video_zoom.setItemTitle(getStr(R.string.raise_ford_video_zoom));
        String[][] str_video_zoom = {
                {getStr(R.string.raise_ford_video_zoom_n),
                        getStr(R.string.raise_ford_video_zoom_y)},
                {"C603AB12", "C603AB13"}};
        item_video_zoom.setItemDialogStr(str_video_zoom);

        item_mirror_keep.setItemTitle(getStr(R.string.raise_mirror_keep));
        String[][] str_mirror_keep = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603AE00", "C603AE01"}};
        item_mirror_keep.setItemDialogStr(str_mirror_keep);

        item_mile_unit.setItemTitle(getStr(R.string.raise_ford_mile_unit));
        String[][] mile_unit = {
                {getStr(R.string.hw_ford_kmile), getStr(R.string.hw_ford_mile)},
                {"C603A30E", "C603A30F"}};
        item_mile_unit.setItemDialogStr(mile_unit);

        item_mirror_split_screen
                .setItemTitle(getStr(R.string.raise_mirror_split_screen));
        String[][] split_screen = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603AF00", "C603AF01"}};
        item_mirror_split_screen.setItemDialogStr(split_screen);

        item_env_light.setItemTitle(getStr(R.string.hw_ford_env_light));
        String[][] env_light = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603A314", "C603A313"}};
        item_env_light.setItemDialogStr(env_light);

        item_charging_light.setItemTitle(getStr(R.string.charging_light));
        String[][] strCharge = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open), getStr(R.string.limited)},
                {"C603A31900", "C603A31A00", "C603A31B00"}};
        item_charging_light.setItemDialogStr(strCharge);

        item_hill_start_assist.setItemTitle(getStr(R.string.RampAssist));
        String[][] hill_start_assist = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603A316", "C603A315"}};
        item_hill_start_assist.setItemDialogStr(hill_start_assist);
        //
        item_unit_temp.setItemTitle(getStr(R.string.ras_hanten_temp));
        String[][] unit_temp = {
                {getStr(R.string.hw_bk_temp_u_c), getStr(R.string.hw_bk_temp_u_f)},
                {"C603A00000", "C603A00100"}};
        item_unit_temp.setItemDialogStr(unit_temp);
        item_set_tpms.setItemTitle(getStr(R.string.TPMSSET));
        String[][] tpms = {
                {getStr(R.string.ok)},
                {"C603A31200"}};
        item_set_tpms.setItemDialogStr(tpms);
        //

        item_language.setItemTitle(getStr(R.string.hw_gm_private_language));
        String[][] str_language = {
                {getStr(R.string.bnr_lang_english_uk), getStr(R.string.bnr_lang_english_us),
                        getStr(R.string.German), getStr(R.string.Italian),
                        getStr(R.string.French), getStr(R.string.canadian_french),
                        getStr(R.string.raise_language_spanish), getStr(R.string.latin_spanish),
                        getStr(R.string.Turkish), getStr(R.string.Russian),
                        getStr(R.string.Dutch), getStr(R.string.Polish),
                        getStr(R.string.Czech), getStr(R.string.Swedish),
                        getStr(R.string.danish), getStr(R.string.Norwegian),
                        getStr(R.string.finnish), getStr(R.string.Portuguese),
                        getStr(R.string.portugues_do_brasil), getStr(R.string.australia_english),
                        getStr(R.string.korean), getStr(R.string.Chinese),
                        getStr(R.string.ChineseTW), getStr(R.string.raise_language_arabic),
                        getStr(R.string.tailand),},
                {"C603A40200", "C603A40300", "C603A40400", "C603A40500", "C603A40600",
                        "C603A40700", "C603A40800", "C603A40900", "C603A40A00", "C603A40B00",
                        "C603A40C00", "C603A40E00", "C603A40F00", "C603A41200", "C603A41300",
                        "C603A41400", "C603A41500", "C603A41600", "C603A41700", "C603A41900",
                        "C603A41A00", "C603A41B00", "C603A41C00", "C603A41D00", "C603A41F00",}};
        item_language.setItemDialogStr(str_language);

        item_beep.setItemTitle(getStr(R.string.raise_ford_beep));
        String[][] str_beep = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603A600", "C603A601"}};
        item_beep.setItemDialogStr(str_beep);

        item_rain_sensor.setItemTitle(getStr(R.string.RainSensor));
        String[][] rain_sensor = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603A500", "C603A501"}};
        item_rain_sensor.setItemDialogStr(rain_sensor);

        Object[][] blue1 = {{R.string.space}, {"C50201"}};
        item_atmos_lampt_blue1.setItemDialogObject(blue1);
        item_atmos_lampt_blue1.setItemTitleRid(R.string.raise_atmos_lamp_blue1);
        item_atmos_lampt_blue1
                .setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
        item_atmos_lampt_blue1.setItemIndexMax(100);
        item_atmos_lampt_blue1.setItemIndexMin(0);
        item_atmos_lampt_blue1.setItemIndexSetup(5);

        Object[][] orange = {{R.string.space}, {"C50202"}};
        item_atmos_lampt_orange.setItemDialogObject(orange);
        item_atmos_lampt_orange
                .setItemTitleRid(R.string.raise_atmos_lamp_orange);
        item_atmos_lampt_orange
                .setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
        item_atmos_lampt_orange.setItemIndexMax(100);
        item_atmos_lampt_orange.setItemIndexMin(0);
        item_atmos_lampt_orange.setItemIndexSetup(5);

        Object[][] blue2 = {{R.string.space}, {"C50203"}};
        item_atmos_lampt_blue2.setItemDialogObject(blue2);
        item_atmos_lampt_blue2.setItemTitleRid(R.string.raise_atmos_lamp_blue2);
        item_atmos_lampt_blue2
                .setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
        item_atmos_lampt_blue2.setItemIndexMax(100);
        item_atmos_lampt_blue2.setItemIndexMin(0);
        item_atmos_lampt_blue2.setItemIndexSetup(5);

        Object[][] red = {{R.string.space}, {"C50204"}};
        item_atmos_lampt_red.setItemDialogObject(red);
        item_atmos_lampt_red.setItemTitleRid(R.string.raise_atmos_lamp_red);
        item_atmos_lampt_red
                .setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
        item_atmos_lampt_red.setItemIndexMax(100);
        item_atmos_lampt_red.setItemIndexMin(0);
        item_atmos_lampt_red.setItemIndexSetup(5);

        Object[][] green = {{R.string.space}, {"C50205"}};
        item_atmos_lampt_green.setItemDialogObject(green);
        item_atmos_lampt_green.setItemTitleRid(R.string.raise_atmos_lamp_green);
        item_atmos_lampt_green
                .setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
        item_atmos_lampt_green.setItemIndexMax(100);
        item_atmos_lampt_green.setItemIndexMin(0);
        item_atmos_lampt_green.setItemIndexSetup(5);

        Object[][] blue3 = {{R.string.space}, {"C50206"}};
        item_atmos_lampt_blue3.setItemDialogObject(blue3);
        item_atmos_lampt_blue3.setItemTitleRid(R.string.raise_atmos_lamp_blue3);
        item_atmos_lampt_blue3
                .setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
        item_atmos_lampt_blue3.setItemIndexMax(100);
        item_atmos_lampt_blue3.setItemIndexMin(0);
        item_atmos_lampt_blue3.setItemIndexSetup(5);

        Object[][] purple = {{R.string.space}, {"C50207"}};
        item_atmos_lampt_purple.setItemDialogObject(purple);
        item_atmos_lampt_purple
                .setItemTitleRid(R.string.raise_atmos_lamp_purple);
        item_atmos_lampt_purple
                .setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
        item_atmos_lampt_purple.setItemIndexMax(100);
        item_atmos_lampt_purple.setItemIndexMin(0);
        item_atmos_lampt_purple.setItemIndexSetup(5);

        item_car_setting.setItemTitle(getStr(R.string.set_cartype));
        String[][] str_carset = {
                {getStr(R.string.carset_low), getStr(R.string.carset_mid), getStr(R.string.carset_high)},
                {"", "", ""}};
        item_car_setting.setItemDialogStr(str_carset);
        item_car_setting.setItemIndex(carSet);

        //领界
        //自动大灯灵敏度
        item_auto_beam_sensitivity.setItemTitle(getStr(R.string.item_auto_beam_sensitivity));
        String[][] auto_beam_sensitivity = {
                {getStr(R.string.hw_gm_low), getStr(R.string.hw_gm_mid), getStr(R.string.hw_gm_high)},
                {"C603B00000", "C603B00001", "C603B00002"}};
        item_auto_beam_sensitivity.setItemDialogStr(auto_beam_sensitivity);
        //智能解闭锁
        item_smart_unlock.setItemTitle(getStr(R.string.item_smart_unlock));
        String[][] smart_unlock = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603B00100", "C603B00101"}};
        item_smart_unlock.setItemDialogStr(smart_unlock);
        //迎宾灯时长
        item_welcome_light_time.setItemTitle(getStr(R.string.item_welcome_light_time));
        String[][] welcome_light_time = {
                {getStr(R.string.honda_0seconds), getStr(R.string.Peugeot_15seconds),
                        getStr(R.string.Peugeot_30seconds), getStr(R.string.Peugeot_60seconds)},
                {"C603B00200", "C603B00201", "C603B00202", "C603B00203"}};
        item_welcome_light_time.setItemDialogStr(welcome_light_time);
        //遥控车窗
        item_remote_window.setItemTitle(getStr(R.string.item_remote_window));
        String[][] remote_window = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603B00300", "C603B00301"}};
        item_remote_window.setItemDialogStr(remote_window);
        //无线充电
        item_lineless_charge.setItemTitle(getStr(R.string.item_lineless_charge));
        String[][] lineless_charge = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603B00400", "C603B00401"}};
        item_lineless_charge.setItemDialogStr(lineless_charge);
        //车速上锁
        item_speed_lock.setItemTitle(getStr(R.string.item_speed_lock));
        String[][] speed_lock = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603B00800", "C603B00801"}};
        item_speed_lock.setItemDialogStr(speed_lock);
        //室内灯时长
        item_inside_light_time.setItemTitle(getStr(R.string.item_inside_light_time));
        String[][] inside_light_time = {
                {getStr(R.string.ford_5m), getStr(R.string.ford_10m), getStr(R.string.ford_15m)},
                {"C603B00500", "C603B00501", "C603B00502"}};
        item_inside_light_time.setItemDialogStr(inside_light_time);
        //后视镜折叠模式
        item_backmirror_fold_mode.setItemTitle(getStr(R.string.item_backmirror_fold_mode));
        String[][] backmirror_fold_mode = {
                {getStr(R.string.hw_cq_auto), getStr(R.string.hw_cq_manual)},
                {"C603B00600", "C603B00601"}};
        item_backmirror_fold_mode.setItemDialogStr(backmirror_fold_mode);
        //后除霜时长
        item_rear_fog_time.setItemTitle(getStr(R.string.item_rear_fog_time));
        String[][] rear_fog_time = {
                {getStr(R.string.ford_5m), getStr(R.string.ford_10m)},
                {"C603B00700", "C603B00701"}};
        item_rear_fog_time.setItemDialogStr(rear_fog_time);
        //伴我回家灯时长
        item_accompany_home_time.setItemTitle(getStr(R.string.item_accompany_home_time));
        String[][] accompany_home_time = {
                {getStr(R.string.oudi_30s), getStr(R.string.oudi_1min), getStr(R.string.oudi_2min), getStr(R.string.oudi_3min)},
                {"C603B00900", "C603B00901", "C603B00902", "C603B00903"}};
        item_accompany_home_time.setItemDialogStr(accompany_home_time);
        //仪表方向
        item_Instrument_arrow.setItemTitle(getStr(R.string.instrument_direction));
        String[][] Instrument_arrow = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C603A31800", "C603A31700"}};
        item_Instrument_arrow.setItemDialogStr(Instrument_arrow);
        //氛围灯颜色
        item_atmos_color.setItemTitle(getStr(R.string.AmbientLightColor));
        String[][] atmos_color = {
                {getStr(R.string.hw_gm_close),
                        getStr(R.string.soil_yellow),
                        getStr(R.string.red),
                        getStr(R.string.pink),
                        getStr(R.string.purple),
                        getStr(R.string.blue),
                        getStr(R.string.green),
                        getStr(R.string.sky_blue),},
                {"", "", "", "", "", "", "", ""}};
        item_atmos_color.setItemDialogStr(atmos_color);
        //氛围灯亮度
        item_atmos_bright.setItemTitleRid(R.string.hw_chAn_atmos_light);
        item_atmos_bright.setItemTitle(getStr(R.string.hw_chAn_atmos_light));
        item_atmos_bright.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_atmos_bright.setShowValue("0");

        item_compass_function.setItemTitle(getStr(R.string.raise_ford_compass_function));
        String[][] compass_function = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"C40100", "C40180"}};
        item_compass_function.setItemDialogStr(compass_function);
        item_compass_direction.setItemTitle(getStr(R.string.raise_ford_compass_direction));
        String[][] compass_direction = {
                {getStr(R.string.bnr_jp_cpm_north), getStr(R.string.bnr_jp_cpm_east_north), getStr(R.string.bnr_jp_cpm_east), getStr(R.string.bnr_jp_cpm_east_south),
                        getStr(R.string.bnr_jp_cpm_south), getStr(R.string.bnr_jp_cpm_west_south), getStr(R.string.bnr_jp_cpm_west), getStr(R.string.bnr_jp_cpm_west_north)},
                {"C40100", "C40101", "C40102", "C40103", "C40104", "C40105", "C40106", "C40107"}};
        item_compass_direction.setItemDialogStr(compass_direction);

        String[][] park_assist = {
                {getStr(R.string.not_support), getStr(R.string.support)},
                {"", ""}};

        String[][] str_null = {
                {""},
                {""}};
        item_eq_adjust.setItemTitle(getStr(R.string.str_eq_adjust));
        item_eq_adjust.setItemTitleRid(R.string.str_eq_adjust);
        item_eq_adjust.setItemType(MyContants.SETTING_NO_DIALOG);
        item_eq_adjust.setItemDialogStr(str_null);

        item_eq_add.setItemTitle(getStr(R.string.str_eq_add));
        item_eq_add.setItemTitleRid(R.string.str_eq_add);
        item_eq_add.setItemType(MyContants.SETTING_NO_DIALOG);
        item_eq_add.setItemDialogStr(str_null);

        item_eq_dec.setItemTitle(getStr(R.string.str_eq_dec));
        item_eq_dec.setItemTitleRid(R.string.str_eq_dec);
        item_eq_dec.setItemType(MyContants.SETTING_NO_DIALOG);
        item_eq_dec.setItemDialogStr(str_null);

        int value = Settings.System.getInt(mServiceContext.getContentResolver(), KEY_PARK_ASSIST, 0);
        item_park_assist.setItemDialogStr(park_assist);
        item_park_assist.setItemIndex(value);
        mHaveParkAssist = value;
        item_park_assist.setItemTitle(getStr(R.string.park_asssist_support));
        item_park_assist.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        itemAirUpgrade.setItemTitle(getStr(R.string.str_air_box_upgrade));
        String[][] strUpgrade = {
                {getStr(R.string.start), getStr(R.string.end)},
                {"CF02FF00", "CF02FF01"}};
        itemAirUpgrade.setItemDialogStr(strUpgrade);

        item0xCB01.setItemTitle(getStr(R.string.headphone));
        String[][] str0xCF01 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"CB020100", "CB020101"}
        };
        item0xCB01.setItemDialogStr(str0xCF01);

        item0xCB02.setItemTitle(getStr(R.string.rear_controls));
        String[][] str0xCF02 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"CB020200", "CB020201"}
        };
        item0xCB02.setItemDialogStr(str0xCF02);


        itemVoice.setItemTitle("SYNC" + getStr(R.string.str_toyota_voice_control));
        String[][] strVoice = {
                {getStr(R.string.str_key_speech), "SYNC"},
                {"", ""}
        };
        itemVoice.setItemDialogStr(strVoice);
        int voiceType = (Integer) mSharedPreferencesUtil.get("raise_ford_voice_type", 0);
        itemVoice.setItemIndex(voiceType);
        //初始化锐际设置项
        initEscapeItems();

        settingList.clear();
        settingList = addToSettingItem(settingList, itemAirUpgrade);
        settingList = addToSettingItem(settingList, item_sport);
        settingList = addToSettingItem(settingList, item_light);
        settingList = addToSettingItem(settingList, item_msg);
        settingList = addToSettingItem(settingList, item_warn);
        settingList = addToSettingItem(settingList, item_track);
        settingList = addToSettingItem(settingList, item_parkingaid);
        settingList = addToSettingItem(settingList, item_video_zoom);
        settingList = addToSettingItem(settingList, item_mirror_keep);
        settingList = addToSettingItem(settingList, item_mile_unit);
        settingList = addToSettingItem(settingList, item_hill_start_assist);
        settingList = addToSettingItem(settingList, item_charging_light);
        settingList = addToSettingItem(settingList, item_mirror_split_screen);
        settingList = addToSettingItem(settingList, item_env_light);
        settingList = addToSettingItem(settingList, item_rain_sensor);

        settingList = addToSettingItem(settingList, item_language);//语言

        settingList = addToSettingItem(settingList, item_car_setting);//车型高中低配

        settingList = addToSettingItem(settingList, item_compass_function);//指南针功能
        settingList = addToSettingItem(settingList, item_compass_direction);

        settingList = addToSettingItem(settingList, item_Instrument_arrow);//仪表方向全部车型都做

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_FOCUS) {
            settingList = addToSettingItem(settingList, item_active_city);
            settingList = addToSettingItem(settingList, item_ambient_light);
            settingList = addToSettingItem(settingList, item_powerfold_mirrors);
            settingList = addToSettingItem(settingList, itemVoice);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_12F150) {
            settingList = addToSettingItem(settingList, item_eq_adjust);
            settingList = addToSettingItem(settingList, item_eq_add);
            settingList = addToSettingItem(settingList, item_eq_dec);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19LJ
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LINCOLN_17PILOT
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LINCOLN_17MAINLAND) {
            settingList = addToSettingItem(settingList, item_atmos_color);
            settingList = addToSettingItem(settingList, item_atmos_bright);
            settingList = addToSettingItem(settingList, item_auto_beam_sensitivity);
            settingList = addToSettingItem(settingList, item_smart_unlock);
            settingList = addToSettingItem(settingList, item_welcome_light_time);
            settingList = addToSettingItem(settingList, item_remote_window);
            settingList = addToSettingItem(settingList, item_lineless_charge);
            settingList = addToSettingItem(settingList, item_speed_lock);
            settingList = addToSettingItem(settingList, item_inside_light_time);
            settingList = addToSettingItem(settingList, item_backmirror_fold_mode);
            settingList = addToSettingItem(settingList, item_rear_fog_time);
            settingList = addToSettingItem(settingList, item_accompany_home_time);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19FOCUS
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19JNZ_PORT
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_TXZ
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_RJ
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_1718YH_PORT
                || AutoCanBusType.eCBT_RAISE_FORD_ALL == CanApp.getCanBusType()) {
            settingList = addToSettingItem(settingList, item_atmos_lampt_blue1);
            settingList = addToSettingItem(settingList, item_atmos_lampt_orange);
            settingList = addToSettingItem(settingList, item_atmos_lampt_blue2);
            settingList = addToSettingItem(settingList, item_atmos_lampt_red);
            settingList = addToSettingItem(settingList, item_atmos_lampt_green);
            settingList = addToSettingItem(settingList, item_atmos_lampt_blue3);
            settingList = addToSettingItem(settingList, item_atmos_lampt_purple);
            settingList = addToSettingItem(settingList, itemVoice);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_FOCUS_PORT) {
            settingList = addToSettingItem(settingList, item_atmos_lampt_blue1);
            settingList = addToSettingItem(settingList, item_atmos_lampt_orange);
            settingList = addToSettingItem(settingList, item_atmos_lampt_blue2);
            settingList = addToSettingItem(settingList, item_atmos_lampt_red);
            settingList = addToSettingItem(settingList, item_atmos_lampt_green);
            settingList = addToSettingItem(settingList, item_atmos_lampt_blue3);
            settingList = addToSettingItem(settingList, item_atmos_lampt_purple);
            settingList = addToSettingItem(settingList, item_powerfold_mirrors);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_TOURNEO) {
            settingList = addToSettingItem(settingList, item_set_tpms);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_20Escape
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_21TR) {
            list1 = addToSettingItem(list1, item0x00);
            list1 = addToSettingItem(list1, item0x01);
            list1 = addToSettingItem(list1, item0x02);
            list1 = addToSettingItem(list1, item0x03);
            list1 = addToSettingItem(list1, item0x04);
            list1 = addToSettingItem(list1, item0x05);
            list1 = addToSettingItem(list1, item0x06);
            list1 = addToSettingItem(list1, item0x07);
            list2 = addToSettingItem(list2, item0x11);
            list2 = addToSettingItem(list2, item0x12);
            list2 = addToSettingItem(list2, item0x13);
            list2 = addToSettingItem(list2, item0x14);
            list2 = addToSettingItem(list2, item0x15);
            list2 = addToSettingItem(list2, item0x17);
            list2 = addToSettingItem(list2, item0x18);
            list3 = addToSettingItem(list3, item0x20);
            list3 = addToSettingItem(list3, item0x21);
            list3 = addToSettingItem(list3, item0x22);
            list3 = addToSettingItem(list3, item0x23);
            list3 = addToSettingItem(list3, item0x24);
            list3 = addToSettingItem(list3, item0x25);
            list4 = addToSettingItem(list4, item0x30);
            list4 = addToSettingItem(list4, item0x40);
            list5 = addToSettingItem(list5, item0x50);
            list5 = addToSettingItem(list5, item0x51);
            list5 = addToSettingItem(list5, item0x52);
            list5 = addToSettingItem(list5, item0x53);
            list5 = addToSettingItem(list5, item0x54);
            list5 = addToSettingItem(list5, item0x55);
            list5 = addToSettingItem(list5, item0x56);
            list5 = addToSettingItem(list5, item0x57);
            list5 = addToSettingItem(list5, item0x58);
            list5 = addToSettingItem(list5, item0x5A);
            list5 = addToSettingItem(list5, item0x5B);
            list5 = addToSettingItem(list5, item0x5C);
            list6 = addToSettingItem(list6, item0x60);
            list6 = addToSettingItem(list6, item0x61);
            list6 = addToSettingItem(list6, item0x62);
            list6 = addToSettingItem(list6, item0x63);
            list6 = addToSettingItem(list6, item0x64);
            list7 = addToSettingItem(list7, item0x70);
            list7 = addToSettingItem(list7, item0x71);
            list7 = addToSettingItem(list7, item0x72);
            menu1.setMenuTitle(getStr(R.string.drivingAssistance));
            menu1.setSettingItem(list1);
            menu2.setMenuTitle(getStr(R.string.safety_early_warning));
            menu2.setSettingItem(list2);
            menu3.setMenuTitle(getStr(R.string.hw_gm_light_setting));
            menu3.setSettingItem(list3);
            menu4.setMenuTitle(getStr(R.string.eletric_rear_mirror_settings));
            menu4.setSettingItem(list4);
            menu5.setMenuTitle(getStr(R.string.key_lock));
            menu5.setSettingItem(list5);
            menu6.setMenuTitle(getStr(R.string.rain_wiper));
            menu6.setSettingItem(list6);
            menu7.setMenuTitle(getStr(R.string.raise_hd_stand_set));
            menu7.setSettingItem(list7);
            allMenu = addToMenu(allMenu, menu1);
            allMenu = addToMenu(allMenu, menu2);
            allMenu = addToMenu(allMenu, menu3);
            allMenu = addToMenu(allMenu, menu4);
            allMenu = addToMenu(allMenu, menu5);
            allMenu = addToMenu(allMenu, menu6);
            allMenu = addToMenu(allMenu, menu7);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_KUGA_PUMA
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_22TRANSIT
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_17_20Ranger) {
            settingList = addToSettingItem(settingList, item_parkingaid);
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_FIESTA) {
            settingList = addToSettingItem(settingList, item_powerfold_mirrors);
        }

        settingList = addToSettingItem(settingList, item_beep);

        settingList = addToSettingItem(settingList, item_park_assist);
        settingList = addToSettingItem(settingList, item0x72);


        menuSetting.setMenuTitle(getStr(R.string.kia_po_setting));
        menuSetting.setSettingItem(settingList);

        rearMediaList.clear();
        rearMediaList = addToSettingItem(rearMediaList, item0xCB01);
        rearMediaList = addToSettingItem(rearMediaList, item0xCB02);

        menuRearMeidaSetting.setMenuTitle(getStr(R.string.rear_multimedia_controls));
        menuRearMeidaSetting.setSettingItem(rearMediaList);

        allMenu = addToMenu(allMenu, menuSetting);
        allMenu = addToMenu(allMenu, menuRearMeidaSetting);
    }


    private void initEscapeItems() {
        item0x00.setItemTitle(getStr(R.string.lane_keep_mode));
        String[][] str0x00 = {
                {getStr(R.string.warn), getStr(R.string.assist), getStr(R.string.warn_assist)},
                {"C9020000", "C9020001", "C9020002"}
        };
        item0x00.setItemDialogStr(str0x00);
        //
        item0x01.setItemTitle(getStr(R.string.warning_strength));
        String[][] str0x01 = {
                {getStr(R.string.Low), getStr(R.string.Standard), getStr(R.string.High)},
                {"C9020100", "C9020101", "C9020102"}
        };
        item0x01.setItemDialogStr(str0x01);
        //
        item0x02.setItemTitle(getStr(R.string.back_car_early_warning));
        String[][] str0x02 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9020200", "C9020201"}
        };
        item0x02.setItemDialogStr(str0x02);
        //
        item0x03.setItemTitle(getStr(R.string.tcs_traction_control));
        String[][] str0x03 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9020300", "C9020301"}
        };
        item0x03.setItemDialogStr(str0x03);
        //
        item0x04.setItemTitle(getStr(R.string.cruise_mode));
        String[][] str0x04 = {
                {getStr(R.string.str_adaptive), getStr(R.string.Standard), getStr(R.string.intelligen)},
                {"C9020400", "C9020401", "C9020402"}
        };
        item0x04.setItemDialogStr(str0x04);
        item0x05.setItemTitle(getStr(R.string.engine_auto_off));
        String[][] str0x05 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9020500", "C9020501"}
        };
        item0x05.setItemDialogStr(str0x05);
        //
        item0x06.setItemTitle(getStr(R.string.assist_esp));
        String[][] str0x06 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9020600", "C9020601"}
        };
        item0x06.setItemDialogStr(str0x06);
        //
        item0x07.setItemTitle(getStr(R.string.assist_remote_control));
        String[][] str0x07 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9020700", "C9020701"}
        };
        item0x07.setItemDialogStr(str0x07);

        //
        item0x11.setItemTitle(getStr(R.string.active_braking));
        String[][] str0x11 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9021100", "C9021101"}
        };
        item0x11.setItemDialogStr(str0x11);
        //
        item0x12.setItemTitle(getStr(R.string.sensitivity));
        String[][] str0x12 = {
                {getStr(R.string.Low), getStr(R.string.Standard), getStr(R.string.High)},
                {"C9021200", "C9021201", "C9021202"}
        };
        item0x12.setItemDialogStr(str0x12);
        //
        item0x13.setItemTitle(getStr(R.string.raise_df_blind));
        String[][] str0x13 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9021300", "C9021301"}
        };
        item0x13.setItemDialogStr(str0x13);
        //
        item0x14.setItemTitle(getStr(R.string.drowsy_driving_eraly_warning));
        String[][] str0x14 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9021400", "C9021401"}
        };
        item0x14.setItemDialogStr(str0x14);

        item0x15.setItemTitle(getStr(R.string.bmw_speed_warning));
        String[][] str0x15 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9021500", "C9021501"}
        };
        item0x15.setItemDialogStr(str0x15);

        item0x17.setItemTitle(getStr(R.string.str_Trailer_Sway_Control));
        String[][] str0x17 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9021700", "C9021701"}
        };
        item0x17.setItemDialogStr(str0x17);

        item0x18.setItemTitle(getStr(R.string.str_park_aid));
        String[][] str0x18 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9021800", "C9021801"}
        };
        item0x18.setItemDialogStr(str0x18);

        //
        String[][] str0x20 = {{"0"}
                , {"0"}};
        item0x20.setItemDialogStr(str0x20);
        item0x20.setItemDialogObject(str0x20);
        item0x20.setItemTitleRid(R.string.hw_chAn_atmos_light_value);
        item0x20.setItemTitle(getStr(R.string.hw_chAn_atmos_light_value));
        item0x20.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item0x20.setItemIndexMax(64);
        item0x20.setItemIndexMin(0);
        item0x20.setShowValue("0");
        //
        item0x21.setItemTitle(getStr(R.string.hw_chAn_front_light_delay));
        String[][] str0x21 = {
                {getStr(R.string.hw_gm_close), "10s", "20s", "120s"},
                {"C9022100", "C902210A", "C9022114", "C9022178"}
        };
        item0x21.setItemDialogStr(str0x21);
        //
        item0x22.setItemTitle(getStr(R.string.AutomaticHighBeams));
        String[][] str0x22 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9022200", "C9022201"}
        };
        item0x22.setItemDialogStr(str0x22);
        //
        item0x23.setItemTitle(getStr(R.string.E_Auto_Daytime_Lights));
        String[][] str0x23 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9022300", "C9022301"}
        };
        item0x23.setItemDialogStr(str0x23);
        //
        item0x24.setItemTitle(getStr(R.string.rs_cherry_FollowHome));
        String[][] str0x24 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.rs_cherry_30s)
                        , getStr(R.string.djgm_1min), getStr(R.string.djgm_2min)},
                {"C9022400", "C9022401", "C9022402", "C9022403"}
        };
        item0x24.setItemDialogStr(str0x24);
        //
        item0x25.setItemTitle(getStr(R.string.indoor_light_settings));
        String[][] str0x25 = {
                {getStr(R.string.oudi_5min), getStr(R.string.ford_10m)
                        , getStr(R.string.ford_15m)},
                {"C9022500", "C9022501", "C9022502"}
        };
        item0x25.setItemDialogStr(str0x25);
        //
        item0x30.setItemTitle(getStr(R.string.electric_trunk));
        String[][] str0x30 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9023000", "C9023001"}
        };
        item0x30.setItemDialogStr(str0x30);
        //
        item0x40.setItemTitle(getStr(R.string.hw_haval_rear_miroor_auto));
        String[][] str0x40 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9024000", "C9024001"}
        };
        item0x40.setItemDialogStr(str0x40);
        //
        item0x50.setItemTitle(getStr(R.string.switch_forbidden));
        String[][] str0x50 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9025000", "C9025001"}
        };
        item0x50.setItemDialogStr(str0x50);
        //
        item0x51.setItemTitle(getStr(R.string.voice_feedback));
        String[][] str0x51 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9025100", "C9025101"}
        };
        item0x51.setItemDialogStr(str0x51);
        //
        item0x52.setItemTitle(getStr(R.string.mistake_lock_warning));
        String[][] str0x52 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9025200", "C9025201"}
        };
        item0x52.setItemDialogStr(str0x52);
        //
        item0x53.setItemTitle(getStr(R.string.hw_gm_tele_unlock));
        String[][] str0x53 = {
                {getStr(R.string.all_door), getStr(R.string.only_driving_door)},
                {"C9025300", "C9025301"}
        };
        item0x53.setItemDialogStr(str0x53);
        //
        item0x54.setItemTitle(getStr(R.string.honda_AUTO_DOOR_UNLOCK_WITH));
        String[][] str0x54 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9025400", "C9025401"}
        };
        item0x54.setItemDialogStr(str0x54);
        //
        item0x55.setItemTitle(getStr(R.string.remote_on));
        String[][] str0x55 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9025500", "C9025501"}
        };
        item0x55.setItemDialogStr(str0x55);
        //
        item0x56.setItemTitle(getStr(R.string.remote_off));
        String[][] str0x56 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9025600", "C9025601"}
        };
        item0x56.setItemDialogStr(str0x56);
        //
        item0x57.setItemTitle(getStr(R.string.activate_remote_start));
        String[][] str0x57 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9025700", "C9025701"}
        };
        item0x57.setItemDialogStr(str0x57);
        //
        item0x58.setItemTitle(getStr(R.string.hvac_control));
        String[][] str0x58 = {
                {getStr(R.string.hw_gm_auto), getStr(R.string.set_as_last_time)},
                {"C9025800", "C9025801"}
        };
        item0x58.setItemDialogStr(str0x58);
        //
        item0x5A.setItemTitle(getStr(R.string.cycle));
        String[][] str0x5A = {
                {"5Min", "10Min", "15Min"},
                {"C9025A00", "C9025A01", "C9025A02"}
        };
        item0x5A.setItemDialogStr(str0x5A);
        //
        item0x5B.setItemTitle(getStr(R.string.hw_cq_speed_lock));
        String[][] str0x5B = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9025B00", "C9025B01"}
        };
        item0x5B.setItemDialogStr(str0x5B);
        //
        item0x5C.setItemTitle(getStr(R.string.one_key_unlock));
        String[][] str0x5C = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9025C00", "C9025C01"}
        };
        item0x5C.setItemDialogStr(str0x5C);
        //
        item0x60.setItemTitle(getStr(R.string.bnr_jp_wiper_rainfull));
        String[][] str0x60 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9026000", "C9026001"}
        };
        item0x60.setItemDialogStr(str0x60);
        //
        item0x61.setItemTitle(getStr(R.string.repeat_rain_wiping));
        String[][] str0x61 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9026100", "C9026101"}
        };
        item0x61.setItemDialogStr(str0x61);
        //
        item0x62.setItemTitle(getStr(R.string.rear_rain_wiper));
        String[][] str0x62 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9026200", "C9026201"}
        };
        item0x62.setItemDialogStr(str0x62);
        //
        item0x63.setItemTitle(getStr(R.string.hw_gm_auto_wiper));
        String[][] str0x63 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9026300", "C9026301"}
        };
        item0x63.setItemDialogStr(str0x63);
        //
        item0x64.setItemTitle(getStr(R.string.auto_maintenance_front_wiper));
        String[][] str0x64 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"C9026400", "C9026401"}
        };
        item0x64.setItemDialogStr(str0x64);
        //
        item0x70.setItemTitle(getStr(R.string.bnr_jp_unit_tpms));
        String[][] str0x70 = {
                {"PSI", "KPA", "BAR"},
                {"C9027000", "C9027001", "C9027002"}
        };
        item0x70.setItemDialogStr(str0x70);
        //
        item0x71.setItemTitle(getStr(R.string.FordFesta_MeasureUnit));
        String[][] str0x71 = {
                {"mi&mpg", "km&l/100km", "km&km/l"},
                {"C9027100", "C9027102", "C9027103"}
        };
        item0x71.setItemDialogStr(str0x71);
        //
        item0x72.setItemTitle(getStr(R.string.ras_hanten_temp));
        String[][] str0x72 = {
                {"℃", "℉"},
                {"C9027200", "C9027201"}
        };
        item0x72.setItemDialogStr(str0x72);

    }

    //领界氛围灯亮度
    private int mAtmosBrightness = 0;
    //领界氛围灯颜色
    private int mAtmosColor = 0;

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        byte[] data = new byte[3];
        data[0] = (byte) 0xc4;
        data[1] = (byte) 0x01;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_compass_function))) {
            item_compass_function.setItemIndex(which);
            mCanbusData.mCompassFunction = which;
            data[2] = (byte) (which << 7 | mCanbusData.mCompassDirection);
            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_compass_direction))) {
            item_compass_direction.setItemIndex(which);
            mCanbusData.mCompassDirection = which;
            data[2] = (byte) (mCanbusData.mCompassFunction << 7 | which);
            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.charging_light))) {
            item_charging_light.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.RampAssist))) {
            item_hill_start_assist.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.hw_gm_private_language))) {
            item_language.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.ras_hanten_temp))) {
            item_unit_temp.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.TPMSSET))) {
            item_set_tpms.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.set_cartype))) {
            item_car_setting.setItemIndex(which);
            carSet = which;
            Settings.System.putInt(mServiceContext.getContentResolver(), key_car_set, which);
            mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
            if (carSet == 2) {
                RadarView.setIsRardar_16(true);
                mRadarVedioView.setMisRardar_16(true);
            } else {
                RadarView.setIsRardar_16(false);
                mRadarVedioView.setMisRardar_16(false);
            }
//			mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
            mRadarVedioView.SetRadarDisplay(0, true);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.AmbientLightColor))) {
            byte[] cmdArr = new byte[4];
            cmdArr[0] = (byte) 0xC5;
            cmdArr[1] = 0x02;
            cmdArr[2] = (byte) which;
            cmdArr[3] = (byte) mAtmosBrightness;
            sendCmdToCan(cmdArr, cmdArr.length);
            cmdArr = null;
            item_atmos_color.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
            mAtmosColor = which;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.park_asssist_support))) {
            item_park_assist.setItemIndex(which);
            Settings.System.putInt(mServiceContext.getContentResolver(), KEY_PARK_ASSIST, which);
            mHaveParkAssist = which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);

        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_haval_line_v))) {
            iSettingItem.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_active_city))) {
            iSettingItem.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ambient_light))) {
            iSettingItem.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_powerfold_mirrors))) {
            iSettingItem.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals("SYNC" + getStr(R.string.str_toyota_voice_control))) {
            iSettingItem.setItemIndex(which);
            mSharedPreferencesUtil.put("raise_ford_voice_type", which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }

        switch (iSettingItem.getItemTitleRid()) {
            case R.string.str_eq_adjust:
                sendStringCmd("C603A20801");
                mHandler.sendEmptyMessageDelayed(EQ_ADJUST, 50);
                break;
            case R.string.str_eq_add:
                sendStringCmd("C603A21001");
                mHandler.sendEmptyMessageDelayed(EQ_ADD, 50);
                break;
            case R.string.str_eq_dec:
                sendStringCmd("C603A22001");
                mHandler.sendEmptyMessageDelayed(EQ_DEC, 50);
                break;
        }
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickLeft(iSettingItem);
        int showValue = 0;
        byte[] cmdArr = new byte[4];
        cmdArr[0] = (byte) 0xC5;
        cmdArr[1] = 0x02;
        cmdArr[2] = (byte) mAtmosColor;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_atmos_light))) {
            showValue = Integer.parseInt(item_atmos_bright.getShowValue());
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LINCOLN_17PILOT ||
                    CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LINCOLN_17MAINLAND) {
                showValue = showValue - 20;
            } else {
                showValue = showValue - 5;
            }
            if (showValue <= 0) {
                showValue = 0;
            }
            cmdArr[3] = (byte) showValue;
            mAtmosBrightness = showValue;
            item_atmos_bright.setShowValue("" + showValue);
            sendCmdToCan(cmdArr, cmdArr.length);
            cmdArr = null;

        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_atmos_light_value))) {
            cmdArr[0] = (byte) 0xC9;
            cmdArr[1] = (byte) 0x02;
            cmdArr[2] = (byte) 0x20;

            showValue = Integer.parseInt(item0x20.getShowValue());
            showValue = showValue - 1;
            if (showValue <= 0) {
                showValue = 0;
            }
            cmdArr[3] = (byte) showValue;
            item0x20.setShowValue("" + showValue);
            sendCmdToCan(cmdArr, cmdArr.length);
            cmdArr = null;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_mian_adjust_high))) {
            int value = Integer.parseInt(item_mian_adjust_high.getShowValue());
            if (value > 0) {
                value--;
                item_mian_adjust_high.setShowValue(value + "");
            }
            sendStringCmd("C603A70002");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_mian_adjust_mid))) {
            int value = Integer.parseInt(item_mian_adjust_mid.getShowValue());
            if (value > 0) {
                value--;
                item_mian_adjust_mid.setShowValue(value + "");
            }
            sendStringCmd("C603A70102");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_mian_adjust_low))) {
            int value = Integer.parseInt(item_mian_adjust_low.getShowValue());
            if (value > 0) {
                value--;
                item_mian_adjust_low.setShowValue(value + "");
            }
            sendStringCmd("C603A70202");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_copilot_adjust_high))) {
            int value = Integer.parseInt(item_copilot_adjust_high.getShowValue());
            if (value > 0) {
                value--;
                item_copilot_adjust_high.setShowValue(value + "");
            }
            sendStringCmd("C603A70302");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_copilot_adjust_mid))) {
            int value = Integer.parseInt(item_copilot_adjust_mid.getShowValue());
            if (value > 0) {
                value--;
                item_copilot_adjust_mid.setShowValue(value + "");
            }
            sendStringCmd("C603A70402");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_copilot_adjust_low))) {
            int value = Integer.parseInt(item_copilot_adjust_low.getShowValue());
            if (value > 0) {
                value--;
                item_copilot_adjust_low.setShowValue(value + "");
            }
            sendStringCmd("C603A70502");
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickRight(iSettingItem);
        int showValue = 0;
        byte[] cmdArr = new byte[4];
        cmdArr[0] = (byte) 0xC5;
        cmdArr[1] = 0x02;
        cmdArr[2] = (byte) mAtmosColor;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_atmos_light))) {
            showValue = Integer.parseInt(item_atmos_bright.getShowValue());
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LINCOLN_17PILOT ||
                    CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_LINCOLN_17MAINLAND) {
                showValue = showValue + 20;
            } else {
                showValue = showValue + 5;
            }
            if (showValue > 100) {
                showValue = 100;
            }
            cmdArr[3] = (byte) showValue;
            mAtmosBrightness = showValue;
            item_atmos_bright.setShowValue("" + showValue);
            sendCmdToCan(cmdArr, cmdArr.length);
            cmdArr = null;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_chAn_atmos_light_value))) {
            cmdArr[0] = (byte) 0xC9;
            cmdArr[1] = (byte) 0x02;
            cmdArr[2] = (byte) 0x20;

            showValue = Integer.parseInt(item0x20.getShowValue());
            showValue = showValue + 1;
            if (showValue > 64) {
                showValue = 64;
            }
            cmdArr[3] = (byte) showValue;
            item0x20.setShowValue("" + showValue);
            sendCmdToCan(cmdArr, cmdArr.length);
            cmdArr = null;
        }

        if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_mian_adjust_high))) {
            int value = Integer.parseInt(item_mian_adjust_high.getShowValue());
            if (value < 10) {
                value++;
                item_mian_adjust_high.setShowValue(value + "");
                sendStringCmd("C603A70001");
            }

        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_mian_adjust_mid))) {
            int value = Integer.parseInt(item_mian_adjust_mid.getShowValue());
            if (value < 10) {
                value++;
                item_mian_adjust_mid.setShowValue(value + "");
                sendStringCmd("C603A70101");
            }

        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_mian_adjust_low))) {
            int value = Integer.parseInt(item_mian_adjust_low.getShowValue());
            if (value < 10) {
                value++;
                item_mian_adjust_low.setShowValue(value + "");
                sendStringCmd("C603A70201");
            }

        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_copilot_adjust_high))) {
            int value = Integer.parseInt(item_copilot_adjust_high.getShowValue());
            if (value < 10) {
                value++;
                item_copilot_adjust_high.setShowValue(value + "");
                sendStringCmd("C603A70301");
            }

        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_copilot_adjust_mid))) {
            int value = Integer.parseInt(item_copilot_adjust_mid.getShowValue());
            if (value < 10) {
                value++;
                item_copilot_adjust_mid.setShowValue(value + "");
                sendStringCmd("C603A70401");
            }

        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_copilot_adjust_low))) {
            int value = Integer.parseInt(item_copilot_adjust_low.getShowValue());
            if (value < 10) {
                value++;
                item_copilot_adjust_low.setShowValue(value + "");
                sendStringCmd("C603A70501");
            }

        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    /**
     * 打开右视：不显示雷达，不显示轨迹。 倒车状态下 则把信号切到AUX。 非倒车状态下，先打开倒车APP，然后切AUX。
     * <p>
     * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。 倒车状态下，将信号切到 倒车信号。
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

        if (mCanbusData.getRightVideo() == 1) // 打开右视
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
    private static final int DISMISS_ICON = 2;
    private static final int EQ_ADJUST = 3;
    private static final int EQ_ADD = 4;
    private static final int EQ_DEC = 5;

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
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
            case EQ_ADJUST:
                sendStringCmd("C603A20800");
                break;
            case EQ_ADD:
                sendStringCmd("C603A21000");
                break;
            case EQ_DEC:
                sendStringCmd("C603A22000");
                break;
        }
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ICarInfoItem info_drive_trip = new CarInfoItem();
    ICarInfoItem info_available_trip = new CarInfoItem();
    ICarInfoItem info_average_oil = new CarInfoItem();
    ICarInfoItem info_available_oil = new CarInfoItem();
    ICarInfoItem info_oil_life = new CarInfoItem();
    ICarInfoItem info_pm25 = new CarInfoItem();
    ICarInfoItem info_speed = new CarInfoItem();
    ICarInfoItem info_remain_oil = new CarInfoItem();
    ICarInfoItem info_battery_power = new CarInfoItem();
    ICarInfoItem info_battery_volt = new CarInfoItem();

    //
    ICarInfoItem info_front_radar = new CarInfoItem();
    ICarInfoItem info_rear_radar = new CarInfoItem();
    ICarInfoItem info_radar_state = new CarInfoItem();
    ICarInfoItem info_cd_state = new CarInfoItem();    //0x83保留原车-CD当前状态

    ICarInfoItem info_functional_status = new CarInfoItem();    //0x83保留原车-CD当前状态

    private void ReadCarMsg(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        if (pData[0] == 0x63) {
            info_drive_trip.setTitle(getStr(R.string.raise_drive_trip));
            info_drive_trip.setValue(Util.get3byteToInt(pData[2], pData[3], pData[4]) + "KM");
            if (!myCarInfoList.contains(info_drive_trip)) {
                myCarInfoList.add(info_drive_trip);
            }

            info_available_trip.setTitle(getStr(R.string.raise_available_trip));
            info_available_trip.setValue(Util.get2byteToInt(pData[5], pData[6]) + "KM");
            if (!myCarInfoList.contains(info_available_trip)) {
                myCarInfoList.add(info_available_trip);
            }

            info_average_oil.setTitle(getStr(R.string.raise_average_oil));
            info_average_oil.setValue((pData[7] * 2 + 1) / 10.0f + "L/100km");
            if (!myCarInfoList.contains(info_average_oil)) {
                myCarInfoList.add(info_average_oil);
            }

            info_available_oil.setTitle(getStr(R.string.hw_chAn_re_oil));
            info_available_oil.setValue(pData[8] / 2 + "%");
            if (!myCarInfoList.contains(info_available_oil)) {
                myCarInfoList.add(info_available_oil);
            }

            if (pData[1] == 0x12) {//数据长度为0x12时，新增机油寿命
                info_oil_life.setTitle(getStr(R.string.honda_LifeOfOil));
                info_oil_life.setValue((pData[19] & 0xFF) + "%");
                if (!myCarInfoList.contains(info_oil_life)) {
                    myCarInfoList.add(info_oil_life);
                }
            }
        }

        //
        if (pData[0] == 0x25) {
            info_front_radar.setTitle(getStr(R.string.front_radar_work_state));
            info_front_radar.setValue(Util.getData(pData[2], 2) == 1 ? getStr(R.string.hw_gm_open) : getStr(R.string.hw_gm_close));
            if (!myCarInfoList.contains(info_front_radar)) {
                myCarInfoList.add(info_front_radar);
            }

            info_rear_radar.setTitle(getStr(R.string.rear_radar_work_state));
            info_rear_radar.setValue(Util.getData(pData[2], 3) == 1 ? getStr(R.string.hw_gm_open) : getStr(R.string.hw_gm_close));
            if (!myCarInfoList.contains(info_rear_radar)) {
                myCarInfoList.add(info_rear_radar);
            }

            info_radar_state.setTitle(getStr(R.string.radar_state));
            if (pData[3] == 0x00) {
                info_radar_state.setValue(getStr(R.string.hw_cq_comfort_nomal));
            } else if (pData[3] == 0x01) {
                info_radar_state.setValue(getStr(R.string.out_radar_error));
            } else if (pData[3] == 0x02) {
                info_radar_state.setValue(getStr(R.string.front_radar_error));
            } else if (pData[3] == 0x03) {
                info_radar_state.setValue(getStr(R.string.rear_radar_werror));
            }
            if (!myCarInfoList.contains(info_radar_state)) {
                myCarInfoList.add(info_radar_state);
            }
        }

        if (pData[0] == 0x83) {
            info_cd_state.setTitle(getStr(R.string.mazda_cd_state));
            if (pData[2] == 0x00) {
                info_cd_state.setValue(getStr(R.string.cd_original_car));
            } else if (pData[2] == 0x01) {
                info_cd_state.setValue(getStr(R.string.cd_after_loading));
            }
            if (!myCarInfoList.contains(info_cd_state)) {
                myCarInfoList.add(info_cd_state);
            }
        }

        if (pData[0] == 0x64) {
            info_functional_status.setTitle(getStr(R.string.raise_ford_functional_status));
            if (Util.getData(pData[2], 7, 7) == 1) {
                info_functional_status.setValue(getStr(R.string.hw_gm_has));
            } else {
                info_functional_status.setValue(getStr(R.string.none));
            }
            if (!myCarInfoList.contains(info_functional_status)) {
                myCarInfoList.add(info_functional_status);
            }
        }

        if (pData[0] == 0x69) {
            info_speed.setTitle(getStr(R.string.raise_average_speed));
            if ((pData[2] & 0xFF) == 0xFF) {
                info_speed.setValue("--");
            } else {
                info_speed.setValue("" + Util.get1byteToShort(pData[2]));
            }
            if (!myCarInfoList.contains(info_speed)) {
                myCarInfoList.add(info_speed);
            }

            info_remain_oil.setTitle(getStr(R.string.maintenance_mileage));
            info_remain_oil.setValue("" + ((256 * Util.get1byteToShort(pData[3]) + Util.get1byteToShort(pData[4])) / 2));
            if (!myCarInfoList.contains(info_remain_oil)) {
                myCarInfoList.add(info_remain_oil);
            }

            info_battery_power.setTitle(getStr(R.string.battery_power));
            if (Util.get1byteToShort(pData[5]) > 100 || Util.get1byteToShort(pData[5]) < 0) {
                info_battery_power.setValue("--");
            } else {
                info_battery_power.setValue("" + Util.get1byteToShort(pData[5]));
            }
            if (!myCarInfoList.contains(info_battery_power)) {
                myCarInfoList.add(info_battery_power);
            }

            info_battery_volt.setTitle(getStr(R.string.battery_volt));
            short mvolt = Util.get1byteToShort(pData[6]);
            double volt = ((mvolt * 47) / 755d) + 3;
            double volt_2 = new BigDecimal(volt).setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
            double volt_1 = new BigDecimal(volt_2).setScale(1, BigDecimal.ROUND_UP).doubleValue();

            if (volt_1 > 17.9 || volt_1 < 0) {
                info_battery_volt.setValue("--");
            } else {
                if (volt_1 == 11.5) {
                    volt_1 = 11.4;
                }
                info_battery_volt.setValue(volt_1 + "V");
            }
            if (!myCarInfoList.contains(info_battery_volt)) {
                myCarInfoList.add(info_battery_volt);
            }
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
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
            data[0] = (byte) 0xC3;
            data[1] = (byte) 0x02;

            byte[] volume = new byte[0x03];
            volume[0] = (byte) 0xC2;
            volume[1] = (byte) 0x01;

            switch (v.getId()) {
                case R.id.btn_reset_eq:
                    data[2] = (byte) 0xFF;
                    data[3] = (byte) 0x00;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_add:
                    if (mEqDataInfo.m_bTre >= 0x13) {
                        data[3] = (byte) 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre + 1);
                    }
                    data[2] = 0x00;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre <= 1) {
                        data[3] = mEqDataInfo.m_bMinTre;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                    }
                    data[2] = 0x00;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid >= 0x13) {
                        data[3] = 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid + 1);
                    }
                    data[2] = 0x01;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid <= 1) {
                        data[3] = mEqDataInfo.m_bMinMid;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid - 1);
                    }
                    data[2] = 0x01;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass >= 0x13) {
                        data[3] = (byte) 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass + 1);
                    }
                    data[2] = 0x02;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass <= 1) {
                        data[3] = mEqDataInfo.m_bMinBass;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass - 1);
                    }
                    data[2] = 0x02;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_attenuation_add:
                    if (mEqDataInfo.m_attenuation >= 0x13) {
                        data[3] = (byte) 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_attenuation + 1);
                    }
                    data[2] = 0x03;

                    sendCmdToCan(data, data.length);
                    break;

                case R.id.btn_attenuation_sub:
                    if (mEqDataInfo.m_attenuation <= 1) {
                        data[3] = mEqDataInfo.m_attenuation;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_attenuation - 1);
                    }
                    data[2] = 0x03;

                    sendCmdToCan(data, data.length);
                    break;

                case R.id.btn_balance_add:
                    if (mEqDataInfo.m_balance >= 0x13) {
                        data[3] = (byte) 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_balance + 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_sub:
                    if (mEqDataInfo.m_balance <= 1) {
                        data[3] = mEqDataInfo.m_bMinBalance;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_balance - 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    data[2] = (byte) 0x05;
                    if (mEqDataInfo.m_bSpeedOfLinkage < 3) {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
                        sendCmdToCan(data, data.length);
                    }

                    break;
                case R.id.btn_speed_sub:
                    data[2] = (byte) 0x05;
                    if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_all_round_add:
                    data[2] = (byte) 0x07;
                    if (mEqDataInfo.all_round_value <= 2) {
                        if (mEqDataInfo.all_round_value == 2) {
                            data[3] = (byte) 0x02;
                        } else if (mEqDataInfo.all_round_value == 1) {
                            data[3] = (byte) 0x00;
                        } else if (mEqDataInfo.all_round_value == 0) {
                            data[3] = (byte) 0x01;
                        }
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_all_round_sub:
                    data[2] = (byte) 0x07;
                    if (mEqDataInfo.all_round_value >= 0) {
                        if (mEqDataInfo.all_round_value == 2) {
                            data[3] = (byte) 0x00;
                        } else if (mEqDataInfo.all_round_value == 1) {
                            data[3] = (byte) 0x01;
                        } else if (mEqDataInfo.all_round_value == 0) {
                            data[3] = (byte) 0x02;
                        }
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = 0x06;
                    data[3] = (byte) (1 - mEqDataInfo.mSurroundSound);
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_add:
                    if (mEqDataInfo.m_bCurrVol < 30) {
                        volume[2] = (byte) (mEqDataInfo.m_bCurrVol + 1);
                        sendCmdToCan(volume, volume.length);
                    }
                    break;
                case R.id.btn_vol_sub:
                    if (mEqDataInfo.m_bCurrVol > 0) {
                        volume[2] = (byte) (mEqDataInfo.m_bCurrVol - 1);
                        sendCmdToCan(volume, volume.length);
                    }
                    break;
                case R.id.btn_eq_kind:
                    data[2] = (byte) 0xFE;
                    if (mEqDataInfo.eq_kind == 1) {
                        mEqDataInfo.eq_kind = 2;
                        data[3] = 0x02;
                    } else {
                        mEqDataInfo.eq_kind = 1;
                        data[3] = 0x00;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * 如果有差异，则需子类复写实现跳转
     */
    @Override
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
        }
    }

    //胎压相关
    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();

    @Override
    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

    private void ReadTpmsInfo(byte[] pData, int size) {
        //左前胎压处理
        tpmsList.clear();
        //前左
        front_left_tpms.setTempStr((pData[13] - 60) + "℃");
        front_left_tpms.setPressureStr(String.format("%.1f", (pData[9] * 2.75f)) + " KPA");
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        front_left_tpms.setTyrePressMsg(getTpmsStr(Util.getData(pData[17], 4, 7)));
        if (Util.getData(pData[17], 4, 7) > 0) {
            front_left_tpms.setTyrePressMsgColor(R.color.c_ffffff);
        } else {
            front_left_tpms.setTyrePressMsgColor(R.color.white);
        }
        tpmsList.add(front_left_tpms);

        //前右
        front_right_tpms.setTempStr((pData[14] - 60) + "℃");
        front_right_tpms.setPressureStr(String.format("%.1f", (pData[10] * 2.75f)) + " KPA");
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        front_right_tpms.setTyrePressMsg(getTpmsStr(Util.getData(pData[17], 0, 3)));
        if (Util.getData(pData[17], 0, 3) > 0) {
            front_right_tpms.setTyrePressMsgColor(R.color.c_ffffff);
        } else {
            front_right_tpms.setTyrePressMsgColor(R.color.white);
        }
        tpmsList.add(front_right_tpms);

        //后左
        rear_left_tpms.setTempStr((pData[15] - 60) + "℃");
        rear_left_tpms.setPressureStr(String.format("%.1f", (pData[11] * 2.75f)) + " KPA");
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        rear_left_tpms.setTyrePressMsg(getTpmsStr(Util.getData(pData[18], 4, 7)));
        if (Util.getData(pData[18], 4, 7) > 0) {
            rear_left_tpms.setTyrePressMsgColor(R.color.c_ffffff);
        } else {
            rear_left_tpms.setTyrePressMsgColor(R.color.white);
        }
        tpmsList.add(rear_left_tpms);

        //后右
        rear_right_tpms.setTempStr((pData[16] - 60) + "℃");
        rear_right_tpms.setPressureStr(String.format("%.1f", (pData[12] * 2.75f)) + " KPA");
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        rear_right_tpms.setTyrePressMsg(getTpmsStr(Util.getData(pData[18], 0, 3)));
        if (Util.getData(pData[18], 0, 3) > 0) {
            rear_right_tpms.setTyrePressMsgColor(R.color.c_ffffff);
        } else {
            rear_right_tpms.setTyrePressMsgColor(R.color.white);
        }
        tpmsList.add(rear_right_tpms);
        //备胎
        bk_tpms.setPressureStr("");
        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
        bk_tpms.setTyrePressMsg("");
        tpmsList.add(bk_tpms);
        //刷新
        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
    }

    private String getTpmsStr(int data) {
        if (data == 1) {
            return getStr(R.string.HIGH_PRESSURE_WARNING);
        } else if (data == 2) {
            return getStr(R.string.LOW_PRESSURE_WARNING);
        } else if (data == 3) {
            return getStr(R.string.leak_quickly);
        } else if (data == 4) {
            return getStr(R.string.loss_signal);
        } else if (data == 5) {
            return getStr(R.string.ras_hanten_low_sensor);
        } else if (data == 6) {
            return getStr(R.string.sensor_error);
        } else if (data == 7) {
            return getStr(R.string.low_pressure_rapid_leakage);
        } else {
            return getStr(R.string.hw_cq_comfort_nomal);
        }
    }

    private void ReadRadarInfoHigh(byte[] pData, int size) {

        if (pData[0] == 0x22) {
            //后雷达
            mRadarVedioView.mRearLeft = calRadarDataHigh(pData[2]);
            mRadarVedioView.mRearMidLeft = calRadarDataHigh(pData[3]);
            mRadarVedioView.mRearMidRight = calRadarDataHigh(pData[4]);
            mRadarVedioView.mRearRight = calRadarDataHigh(pData[5]);
            mRadarVedioView.mRearLeftWide = calRadarDataHigh(pData[6]);
            mRadarVedioView.mRearLeftMidWide = calRadarDataHigh(pData[7]);
            mRadarVedioView.mRearRightMidWide = calRadarDataHigh(pData[8]);
            mRadarVedioView.mRearRightWide = calRadarDataHigh(pData[9]);
        }
        //前雷达
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = calRadarDataHigh(pData[2]);
            mRadarVedioView.mFrontMidLeft = calRadarDataHigh(pData[3]);
            mRadarVedioView.mFrontMidRight = calRadarDataHigh(pData[4]);
            mRadarVedioView.mFrontRight = calRadarDataHigh(pData[5]);
            mRadarVedioView.mFrontLeftMidWide = calRadarDataHigh(pData[8]);
            mRadarVedioView.mFrontLeftWide = calRadarDataHigh(pData[7]);
            mRadarVedioView.mFrontRightWide = calRadarDataHigh(pData[6]);
            mRadarVedioView.mFrontRightMidWide = calRadarDataHigh(pData[9]);
        }
        if (mbackCarStatus == START) {
            if (mRadarVedioView.getShow()) {// //更新
                mRadarVedioView.RefreshUpdata();
            }
        }
    }

    private int calRadarDataHigh(int data) {
        int result = 0;
        if (data == 0x01) {
            result = 1;
        } else if (data <= 0x07 && data >= 0x02) {
            result = 2;
        } else if (data <= 0x0D && data >= 0x08) {
            result = 3;
        } else if (data <= 0x13 && data >= 0x0E) {
            result = 4;
        } else if (data <= 0x19 && data >= 0x14) {
            result = 5;
        } else if (data <= 0x1F && data >= 0x1A) {
            result = 6;
        }
        return result;
    }

    ICarInfoItem info_park_type = new CarInfoItem();

    private void ReadActiveParkInfo(byte[] pData, int size) {
        if (mCanbusData.mActiveParkOpen != Util.getData(pData[2], 0)) {
            mCanbusData.mActiveParkOpen = (short) Util.getData(pData[2], 0);
            if (mCanbusData.mActiveParkOpen == 0x01 && mbackCarStatus == STOP && get360VideoStatus() == 0) {
                if (mServiceContext != null) {
                    Util.goToFragment(mServiceContext, Raise_FocusActiveParkFragment.class.getName());
                }
            }
        }

        mCanbusData.mActiveParkStatus = (short) (pData[3] & 0xFF);
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
        NotifyUI(mCanbusData, pData[0]);
        if (mbackCarStatus == START) {
            if (mCanbusData.mActiveParkOpen == 0x01) {
                mHandler.sendEmptyMessage(UPDATE_ACTIVE_PARK);
            } else {
                mHandler.sendEmptyMessage(HIDE_ACTIVE_PARK);
            }
        }

        info_park_type.setTitle(getStr(R.string.parking_mode));
        if (Util.getData(pData[4], 0, 3) == 1) {
            info_park_type.setValue(getStr(R.string.raise_ford_parallel_parking));
        } else if (Util.getData(pData[4], 0, 3) == 2) {
            info_park_type.setValue(getStr(R.string.raise_ford_vertical_parking));
        } else if (Util.getData(pData[4], 0, 3) == 3) {
            info_park_type.setValue(getStr(R.string.raise_ford_parallel_parking_paces));
        } else {
            info_park_type.setValue(getStr(R.string.OFF));
        }
        if (!myCarInfoList.contains(info_park_type)) {
            myCarInfoList.add(info_park_type);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    /**
     * 导航信息
     * 道路名称暂不添加
     *
     * @param intent 高德地图广播
     */
    @Override
    public void NaviInfoChange(Intent intent) {
        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_FORD_ALL
                && CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_FORD_YM_CD
                && CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_LINCOLN_17PILOT
        ) {
            return;
        }
        if (intent.getIntExtra("KEY_TYPE", 0) != 10001) {
            return;
        }
        byte[] data = new byte[30];
        data[0] = (byte) 0xC8;
        data[1] = 28;
        data[2] = (byte) 0x80;    //显示+M+左边
        int remainDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_REMAIN_DIS, 0) / 100;
        int totalDistance = intent.getIntExtra(GuideInfoExtraKey.ROUTE_ALL_DIS, 0) / 100;
        data[3] = (byte) ((remainDistance >> 8) & 0xff);
        data[4] = (byte) (remainDistance & 0xFF);
        int naviDirection = intent.getIntExtra(GuideInfoExtraKey.ICON, -1);
        data[5] = (byte) getNaviDirection(naviDirection);
        float seg = (totalDistance - remainDistance) / (totalDistance * 1.00f);
        int tem = (int) (seg * 100);
        data[6] = (byte) (seg * 100);

        String curnaviRoad = intent.getStringExtra(GuideInfoExtraKey.CUR_ROAD_NAME);
        if (curnaviRoad == null || curnaviRoad.isEmpty()) {

        } else {
            sendSrcCmdByCharSet(data, curnaviRoad, 7, "UTF-16BE");
        }
        sendCmdToCan(data, data.length);

    }


    private int getNaviDirection(int direction) {
        int ndirection = 0;
        switch (direction) {
            case GuideInfoExtraKey.ICON_LEFT_TURN_AROUNT:
                ndirection = 0x03;
                break;
            case GuideInfoExtraKey.ICON_TURN_AROUND_RIGHT:
                ndirection = 0x04;
                break;
            case GuideInfoExtraKey.ICON_TURN_LEFT:
                ndirection = 0x06;
                break;
            case GuideInfoExtraKey.ICON_TURN_RIGHT:
                ndirection = 0x07;
                break;
        }
        return ndirection;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class
                    .getName());
        } else if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class
                    .getName());
        } else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(FordEQFragment.class.getName());
            mEqDataInfo.eq_kind_Visible = 1;
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_park_n) {
            canActivity.switchFragment(Raise_FocusActiveParkFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_radio) {
            canActivity.switchFragment(RZCFordRadioFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_cd) {
            sendStringCmd("C603A92000");
            canActivity.switchFragment(RZCFordCDFragment.class
                    .getName());
        } else if (imageID == R.drawable.can_power) {
            canActivity.switchFragment(RaiseFordHybridPowerFrag.class
                    .getName());
        } else if (imageID == R.drawable.can_car_pc) {
            canActivity.switchFragment(SyncFragment.class.getName());
        } else if (imageID == R.drawable.can_cabin_n) {
            canActivity.switchFragment(RaiseFordChairSettingFragment.class.getName());
        }
    }

    private void readHybridPower(byte[] pData) {
        if (pData[0] == 0x31) {
            mCanbusData.driver2motor = Util.getData(pData[2], 7);
            mCanbusData.motor2engine = Util.getData(pData[2], 6);
            mCanbusData.battery2motor = Util.getData(pData[2], 5);
            mCanbusData.battery2other = Util.getData(pData[2], 4);
            mCanbusData.battery2hvac = Util.getData(pData[2], 3);
            mCanbusData.battery2charge = Util.getData(pData[2], 2);
            mCanbusData.fuel2engine = Util.getData(pData[3], 7);
            mCanbusData.driver2engine = Util.getData(pData[3], 6);
            mCanbusData.motor2enginew = Util.getData(pData[3], 5);
        }
        if (pData[0] == 0x32) {
            mCanbusData.powerState = pData[2] & 0xFF;
            mCanbusData.powerTimeH = pData[3] & 0xFF;
            mCanbusData.powerTimeL = pData[4] & 0xFF;
            mCanbusData.powerBattery = pData[5] & 0xFF;
            mCanbusData.engineReason1 = pData[6] & 0xFF;
            mCanbusData.engineReason2 = pData[7] & 0xFF;
        }
        mCanbusData.setRefreshType(CanBaseData.CanBattery);
        NotifyUI(mCanbusData, 0);
    }

    private void readSettingEscape(byte[] pData) {
        if (pData[2] == 0x00) {
            item0x00.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x01) {
            item0x01.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x02) {
            item0x02.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x03) {
            item0x03.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x04) {
            item0x04.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x05) {
            item0x05.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x06) {
            item0x06.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x07) {
            item0x07.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x11) {
            item0x11.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x12) {
            item0x12.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x13) {
            item0x13.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x14) {
            item0x14.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x15) {
            item0x15.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x17) {
            item0x17.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x18) {
            item0x18.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x20) {
            item0x20.setShowValue(pData[3] + "");
        }

        if (pData[2] == 0x21) {
            if (pData[3] == 0x00) {
                item0x21.setItemIndex(0);
            } else if (pData[3] == 0x0A) {
                item0x21.setItemIndex(1);
            } else if (pData[3] == 0x14) {
                item0x21.setItemIndex(2);
            } else if (pData[3] == 0x78) {
                item0x21.setItemIndex(3);
            }
        }
        if (pData[2] == 0x22) {
            item0x22.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x23) {
            item0x23.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x24) {
            item0x24.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x25) {
            item0x25.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x30) {
            item0x30.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x40) {
            item0x40.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x50) {
            item0x50.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x51) {
            item0x51.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x52) {
            item0x52.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x53) {
            item0x53.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x54) {
            item0x54.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x55) {
            item0x55.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x56) {
            item0x56.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x57) {
            item0x57.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x58) {
            item0x58.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x5A) {
            item0x5A.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x5B) {
            item0x5B.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x5C) {
            item0x5C.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x60) {
            item0x60.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x61) {
            item0x61.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x62) {
            item0x62.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x63) {
            item0x63.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x64) {
            item0x64.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x70) {
            item0x70.setItemIndex(pData[3]);
        }
        if (pData[2] == 0x71) {
            if (pData[3] == 0) {
                item0x71.setItemIndex(0);
            } else if (pData[3] == 2) {
                item0x71.setItemIndex(1);
            } else if (pData[3] == 3) {
                item0x71.setItemIndex(2);
            }
        }
        if (pData[2] == 0x72) {
            item0x72.setItemIndex(pData[3]);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readPM25(byte[] pData) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        info_pm25.setTitle(getStr(R.string.main_pm25));
        int value = Util.get2byteToInt(pData[3], pData[4]);
        if (value >= 0x000 && value <= 0x023) {
            info_pm25.setValue(getStr(R.string.bnr_jp_you));
        } else if (value >= 0x024 && value <= 0x04B) {
            info_pm25.setValue(getStr(R.string.bnr_jp_liang));
        } else if (value >= 0x04C && value <= 0x073) {
            info_pm25.setValue(getStr(R.string.bnr_jp_qd_worst));
        } else if (value >= 0x074 && value <= 0x096) {
            info_pm25.setValue(getStr(R.string.bnr_jp_mid_worst));
        } else if (value >= 0x097 && value <= 0x0FA) {
            info_pm25.setValue(getStr(R.string.bnr_jp_zd_worst));
        } else if (value >= 0x0FB && value <= 0x1FD) {
            info_pm25.setValue(getStr(R.string.bnr_jp_yz_worst));
        } else {
            info_pm25.setValue("--");
        }
        if (!myCarInfoList.contains(info_pm25)) {
            myCarInfoList.add(info_pm25);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    //SYNC
    private SyncData mSyncData = new SyncData();

    @Override
    public SyncData getSyncData() {
        byte[] data = new byte[5];
        data[0] = (byte) 0xC6;
        data[1] = 0x03;
        data[2] = (byte) 0xA1;
        data[3] = (byte) 0x83;
        sendCmdToCan(data, data.length);
        return mSyncData;
    }


    private void readSyncInfo(byte[] pData) {
        if (pData[0] == 0x40) {//版本信息
            switch (pData[2]) {
                case 0:
                    mSyncData.setSyncScreen("SYNC_VERSION_NONE");
                    break;
                case 1:
                    mSyncData.setSyncScreen("SYNC_VERSION_V1");
                    break;
                case 2:
                    mSyncData.setSyncScreen("SYNC_VERSION_V2");
                    break;
                case 3:
                    mSyncData.setSyncScreen("SYNC_VERSION_V3");
                    break;
            }
        }
        if (pData[0] == 0x50) {//菜单:图标与当前选中//对话框:类型与选中项
//			mSyncData.setSyncItemArray(null);//清空列表
            if (pData[2] != 0) {//菜单
                switch (pData[2]) {//菜单类型
                    case 0x02:
                        mSyncData.setSyncScreen(getStr(R.string.browser_phone_histroy));
                        break;
                    case 0x03:
                        mSyncData.setSyncScreen(getStr(R.string.media_cur_source));
                        break;
                    case 0x04:
                        mSyncData.setSyncScreen(getStr(R.string.general_setting_menu));
                        break;
                    case 0x05:
                        mSyncData.setSyncScreen(getStr(R.string.phonebook));
                        break;
                    case 0x06:
                        mSyncData.setSyncScreen(getStr(R.string.speeddial));
                        break;
                    case 0x07:
                        mSyncData.setSyncScreen(getStr(R.string.GMOnstarCall));
                        break;
                    default:
                        mSyncData.setSyncScreen("--");
                        break;
                }
                switch (pData[7]) {//当前菜单大图标
                    case 0x02:
                        mSyncData.setSyncScreenIcon(R.drawable.sync_icon_41);
                        break;
                    case 0x0A:
                        mSyncData.setSyncScreenIcon(R.drawable.sync_icon_11);
                        break;
                    case 0x08:
                        mSyncData.setSyncScreenIcon(R.drawable.sync_icon_90);
                        break;
                    case 0x05:
                        mSyncData.setSyncScreenIcon(R.drawable.sync_icon_6);
                        break;
                    case 0x0C:
                        mSyncData.setSyncScreenIcon(R.drawable.sync_icon_33);
                        break;
                    default:
                        mSyncData.setSyncScreenIcon(0);
                        break;
                }
            } else if (pData[5] != 0) {//对话框
                mSyncData.setSyncScreen(getStr(R.string.dialog));
                mSyncData.setSyncScreenIcon(R.drawable.sync_icon_130);
            } else {//无效
                mSyncData.setSyncScreen("--");
                mSyncData.setSyncScreenIcon(0);
            }
        }
        if (pData[0] == 0x51) {//行:左icon/文本内容/右icon
            if (mSyncData.getSyncItemArray() == null) {
                mSyncData.setSyncItemArray(new ArrayList<>());
            }
            ArrayList<SyncItem> list = mSyncData.getSyncItemArray();
            if (pData[2] >= 1 && pData[2] <= 5) {//普通菜单文本行
                int positon = pData[2] - 1;
                SyncItem item = new SyncItem();
                if (Util.getData(pData[3], 0, 3) == 0
                        || Util.getData(pData[3], 0, 3) == 1) {
                    //高亮文本
                    item.setSelected(true);
                }
                item.setIconFrontRid(getSyncIcon(pData[4]));
                item.setIconRearRid(getSyncIcon(pData[5]));
                item.setItemText(getSyncText(pData));
                if (list.size() == positon) {//新增下一行
                    list.add(item);
                } else if (list.size() > positon) {//已满方可替换某一行
                    list.remove(positon);
                    list.add(positon, item);
                }
            }
            if (pData[2] >= 6 && pData[2] <= 10) {//对话框文本行
                int positon = pData[2] - 6;
                SyncItem item = new SyncItem();
                if (Util.getData(pData[3], 0, 3) == 0
                        || Util.getData(pData[3], 0, 3) == 1) {
                    //高亮文本
                    item.setSelected(true);
                }
                item.setIconFrontRid(getSyncIcon(pData[4]));
                item.setIconRearRid(getSyncIcon(pData[5]));
                item.setItemText(getSyncText(pData));
                if (list.size() == positon) {
                    list.add(item);
                } else if (list.size() > positon) {
                    list.remove(positon);
                    list.add(positon, item);
                }
            }
            if (pData[2] >= 11 && pData[2] <= 18) {//4个按钮
                switch (pData[2]) {
                    case 11:
                    case 15:
                        mSyncData.setSyncBtnText1(getSyncText(pData));
                        break;
                    case 12:
                    case 16:
                        mSyncData.setSyncBtnText2(getSyncText(pData));
                        break;
                    case 13:
                    case 17:
                        mSyncData.setSyncBtnText3(getSyncText(pData));
                        break;
                    case 14:
                    case 18:
                        mSyncData.setSyncBtnText4(getSyncText(pData));
                        break;
                }
            }
            mSyncData.setSyncItemArray(list);
        }
        if (pData[0] == 0x52) {//曲目播放时间
            mSyncData.setSyncItemArray(null);//清空列表
            mSyncData.setSyncScreenIcon(R.drawable.sync_icon_33);
            mSyncData.setSyncScreen(getStr(R.string.disk_current_time));
            ArrayList<SyncItem> list = new ArrayList<>();
            SyncItem item = new SyncItem();
            int hour = pData[2];
            int min = pData[3];
            int sec = pData[4];
            item.setItemText(hour + ":" + min + ":" + sec);
            list.add(item);
            mSyncData.setSyncItemArray(list);
        }
        if (pData[0] == 0x53) {//通话时间
            mSyncData.setSyncItemArray(null);//清空列表
            mSyncData.setSyncScreenIcon(R.drawable.sync_icon_41);
            mSyncData.setSyncScreen(getStr(R.string.hw_gm_phone_time));
            ArrayList<SyncItem> list = new ArrayList<>();
            SyncItem item = new SyncItem();
            int hour = pData[2];
            int min = pData[3];
            int sec = pData[4];
            item.setItemText(hour + ":" + min + ":" + sec);
            list.add(item);
            mSyncData.setSyncItemArray(list);
        }
        if (pData[0] == 0x55) {//Sync指令 源
            if (pData[2] == 0x01) {
                Utility.runRadioApp("com.hcn.autoradio",
                        "com.hcn.autoradio.RadioMain",
                        "com.hcn.autoradio.toitem",
                        0);
                if (pData[3] == 0x01) {
                    int[] amFreq = RadioPlayer.getRadioPlayer().getPreset(RadioPlayer.BAND.AM1);
                    RadioPlayer.getRadioPlayer().setUibandIndexFreq(RadioPlayer.BAND.AM1, 0, amFreq[0]);
                } else if (pData[3] == 0x02) {
                    int[] amFreq = RadioPlayer.getRadioPlayer().getPreset(RadioPlayer.BAND.AM2);
                    RadioPlayer.getRadioPlayer().setUibandIndexFreq(RadioPlayer.BAND.AM2, 0, amFreq[0]);
                } else if (pData[3] == 0x11) {
                    int[] amFreq = RadioPlayer.getRadioPlayer().getPreset(RadioPlayer.BAND.FM1);
                    RadioPlayer.getRadioPlayer().setUibandIndexFreq(RadioPlayer.BAND.FM1, 0, amFreq[0]);
                } else if (pData[3] == 0x12) {
                    int[] amFreq = RadioPlayer.getRadioPlayer().getPreset(RadioPlayer.BAND.FM2);
                    RadioPlayer.getRadioPlayer().setUibandIndexFreq(RadioPlayer.BAND.FM2, 0, amFreq[0]);
                }
            } else if (pData[2] == 0x02) {
                Util.goToFragment(mServiceContext, RZCFordCDFragment.class.getName());
            }
            return;
        }
        if (pData[0] == 0x56) {//Sync指令 细节
            //调频 按FM
            if (pData[2] == 0x01) {
                int value = Util.get2byteToInt(pData[4], pData[3]) / 10;
                Utility.runRadioApp("com.hcn.autoradio",
                        "com.hcn.autoradio.RadioMain",
                        "com.hcn.autoradio.toitem",
                        value);
            } else if (pData[2] == 0x02) {    //0x02 打开预设电台
                int[] amFreq = RadioPlayer.getRadioPlayer().getPreset(RadioPlayer.getRadioPlayer().getUiband());
                if (pData[3] < amFreq.length && pData[3] > 0) {
                    RadioPlayer.getRadioPlayer().setUibandIndexFreq(RadioPlayer.getRadioPlayer().getUiband(), 0, amFreq[pData[3] - 1]);
                }
            }
            //0x11-0x12 CD控制
            return;
        }
        if (pData[0] == 0x78) {//SYNC状态
            //手机电池,信号
            return;
        }
        if (pData[0] == 0x79) {//AUDIO切换请求
            return;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
        NotifyUI(mCanbusData, 0);
    }

    int menu = 0;

    @Override
    public void onTouchSyncEvent(View v, MotionEvent event) {
        super.onTouchSyncEvent(v, event);
        byte[] data = new byte[5];
        data[0] = (byte) 0xC6;
        data[1] = 0x03;
        data[2] = (byte) 0xA1;
        switch (v.getId()) {
            case R.id.sync_btm_voice:
                data[3] = 0x01;
                break;
            case R.id.sync_btm_phone:
                data[3] = 0x03;
                break;
            case R.id.sync_btm_aux:
                data[3] = 0x1B;
                break;
            case R.id.sync_btm_menu:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (menu == 0) {
                        data[3] = 0x02;
                        v.setBackgroundResource(R.drawable.sync_bottom_btn_p);
                    } else {
                        data[3] = (byte) 0x84;
                        v.setBackgroundResource(R.drawable.sync_bottom_btn_n);
                    }
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (menu == 0) {
                        menu = 1;
                    } else {
                        menu = 0;
                    }
                }
                break;
            case R.id.sync_btm_prev:
                data[3] = 0x08;
                break;
            case R.id.sync_btm_next:
                data[3] = 0x09;
                break;
            case R.id.sync_btn1:
                data[3] = 0x1C;
                break;
            case R.id.sync_btn2:
                data[3] = 0x1D;
                break;
            case R.id.sync_btn3:
                data[3] = 0x1E;
                break;
            case R.id.sync_btn4:
                data[3] = 0x1F;
                break;
            //
            case R.id.btn_info:
                data[3] = 0x06;
                break;
            case R.id.btn_shuff:
                data[3] = 0x07;
                break;
            case R.id.btn_media:
                data[3] = (byte) 0x81;
                break;
            case R.id.sync_control_up:
                data[3] = 0x0A;
                break;
            case R.id.sync_control_left:
                data[3] = 0x19;
                break;
            case R.id.sync_control_ok:
                data[3] = 0x0C;
                break;
            case R.id.sync_control_down:
                data[3] = 0x0B;
                break;
            case R.id.sync_control_right:
                data[3] = 0x1A;
                break;
            //
            case R.id.sync_num1:
                data[3] = 0x0E;
                break;
            case R.id.sync_num2:
                data[3] = 0x0F;
                break;
            case R.id.sync_num3:
                data[3] = 0x10;
                break;
            case R.id.sync_num4:
                data[3] = 0x11;
                break;
            case R.id.sync_num5:
                data[3] = 0x12;
                break;
            case R.id.sync_num6:
                data[3] = 0x13;
                break;
            case R.id.sync_num7:
                data[3] = 0x14;
                break;
            case R.id.sync_num8:
                data[3] = 0x15;
                break;
            case R.id.sync_num9:
                data[3] = 0x16;
                break;
            case R.id.sync_pound:
                data[3] = 0x18;
                break;
            case R.id.sync_num0:
                data[3] = 0x0D;
                break;
            case R.id.sync_star:
                data[3] = 0x17;
                break;
            case R.id.sync_call:
                data[3] = 0x05;
                break;
            case R.id.sync_hang:
                data[3] = 0x04;
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            sendCmdToCan(data, data.length);
        }
    }


    @Override
    public void onClickSyncItem(int position) {
        super.onClickSyncItem(position);
        byte[] data = new byte[5];
        data[0] = (byte) 0xC6;
        data[1] = 0x03;
        data[2] = (byte) 0xA1;
        data[3] = (byte) (0x91 + position);
        sendCmdToCan(data, data.length);
    }

    @Override
    public void onSyncFragmentIn() {
        super.onSyncFragmentIn();
        //进入SYNC
    }

    @Override
    public void onSyncFragmentOut() {
        super.onSyncFragmentOut();
        //退出SYNC
        byte[] data = new byte[5];
        data[0] = (byte) 0xC6;
        data[1] = 0x03;
        data[2] = (byte) 0xA1;
        data[3] = (byte) 0x82;
        sendCmdToCan(data, data.length);
    }

    private int getSyncIcon(byte data) {
        int rId = 0;
        switch (data) {
            case 0x01:
                rId = R.drawable.sync_icon_40;
                break;
            case 0x02:
                rId = R.drawable.sync_icon_39;
                break;
            case 0x03:
                rId = R.drawable.sync_icon_145;
                break;
            case 0x04:
                rId = R.drawable.sync_icon_147;
                break;
            case 0x05:
                rId = R.drawable.sync_icon_214;
                break;
            case 0x06:
                rId = R.drawable.sync_icon_213;
                break;
            case 0x07:
                rId = R.drawable.sync_icon_17;
                break;
            case 0x08:
                rId = R.drawable.sync_icon_118;
                break;
            case 0x09:
                rId = R.drawable.sync_icon_93;
                break;
            case 0x0A:
                rId = R.drawable.sync_icon_76;
                break;
            case 0x0B:
                rId = R.drawable.sync_icon_36;
                break;
            case 0x0C:
                rId = R.drawable.sync_icon_33;
                break;
            case 0x0D:
                rId = R.drawable.sync_icon_78;
                break;
            case 0x0E:
                rId = R.drawable.sync_icon_79;
                break;
            case 0x0F:
                rId = R.drawable.sync_icon_71;
                break;
            case 0x10:
                rId = R.drawable.sync_icon_81;
                break;
            case 0x11:
                rId = R.drawable.sync_icon_83;
                break;
            case 0x12:
                rId = R.drawable.sync_icon_84;
                break;
            case 0x13:
                rId = R.drawable.sync_icon_23;
                break;
            case 0x14:
                rId = R.drawable.sync_icon_144;
                break;
            case 0x15:
                rId = R.drawable.sync_icon_21;
                break;
            case 0x16:
                rId = R.drawable.sync_icon_90;
                break;
            case 0x17:
                rId = R.drawable.sync_icon_92;
                break;
            case 0x18:
                rId = R.drawable.sync_icon_41;
                break;
            case 0x19:
                rId = R.drawable.sync_icon_121;
                break;
            case 0x1A:
                rId = R.drawable.sync_icon_70;
                break;
            case 0x1B:
                rId = R.drawable.sync_icon_129;
                break;
            case 0x1C:
                rId = R.drawable.sync_icon_119;
                break;
            case 0x1D:
                rId = R.drawable.sync_icon_9;
                break;
            case 0x1E:
                rId = R.drawable.sync_icon_205;
                break;
            case 0x1F:
                rId = R.drawable.sync_icon_31;
                break;
            case 0x20:
                rId = R.drawable.sync_icon_11;
                break;
            case 0x21:
                rId = R.drawable.sync_icon_28;
                break;
            case 0x22:
                rId = R.drawable.sync_icon_73;
                break;
            case 0x23:
                rId = R.drawable.sync_icon_229;
                break;
            case 0x24:
                rId = R.drawable.sync_icon_38;
                break;
            case 0x25:
                rId = R.drawable.sync_icon_37;
                break;
            case 0x26:
                rId = R.drawable.sync_icon_signal_zero;
                break;
            case 0x27:
                rId = R.drawable.sync_icon_signal_one;
                break;
            case 0x28:
                rId = R.drawable.sync_icon_signal_two;
                break;
            case 0x29:
                rId = R.drawable.sync_icon_signal_three;
                break;
            case 0x2A:
                rId = R.drawable.sync_icon_signal_four;
                break;
            case 0x2B:
                rId = R.drawable.sync_icon_247;
                break;
            case 0x2C:
                rId = R.drawable.sync_icon_battery_one;
                break;
            case 0x2D:
                rId = R.drawable.sync_icon_battery_two;
                break;
            case 0x2E:
                rId = R.drawable.sync_icon_battery_three;
                break;
            case 0x2F:
            case 0x30://电池4,5共用
                rId = R.drawable.sync_icon_battery_full;
                break;
            case 0x31:
                rId = R.drawable.sync_icon_29;
                break;
            case 0x32:
                rId = R.drawable.sync_icon_30;
                break;
            //3-0没有图
        }
        return rId;
    }

    private String getSyncText(byte[] pData) {
        String text = "";
        try {
            int length = pData.length - 6;
            byte[] temp = new byte[length];
            System.arraycopy(pData, 6, temp, 0, length);
            text = new String(temp, "UTF-16BE");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return text;
    }

    @Override
    public void RequestEvery200ms() {
        super.RequestEvery200ms();
//		sendStringCmd("90022200");
//		sendStringCmd("90022300");
    }


    @Override
    public void voiceCtrl(int voice_key) {
        super.voiceCtrl(voice_key);
        switch (voice_key) {
            case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
                sendStringCmd("C604B10501");
                break;
            case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
                sendStringCmd("C604B10502");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
                sendStringCmd("C604B10101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
                sendStringCmd("C604B10102");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
                sendStringCmd("C604B10001");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
                sendStringCmd("C604B10002");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
                sendStringCmd("C604B10301");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
                sendStringCmd("C604B10302");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
                sendStringCmd("C604B10201");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
                sendStringCmd("C604B10202");
                break;
            case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
                sendStringCmd("C604B10401");
                break;
            case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
                sendStringCmd("C604B10402");
                break;
            case VoiceCtrlContants.AIR_OPEN_AIR:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_OPEN_AC:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AC:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_OPEN_AUTO:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AUTO:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_INNER_CYCLE:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_OUT_CYCLE:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_OPEN_DUAL:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_CLOSE_DUAL:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_PALL_WIND_MODE:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR_REAR:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_OPEN_AIR_REAR:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC_REAR:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD_REAR:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_TEMP_DEC_REAR:
                sendStringCmd("");
                break;
            case VoiceCtrlContants.AIR_TEMP_ADD_REAR:
                sendStringCmd("");
                break;

        }
    }
}
