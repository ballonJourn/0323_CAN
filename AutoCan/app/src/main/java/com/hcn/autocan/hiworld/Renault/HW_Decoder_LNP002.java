package com.hcn.autocan.hiworld.Renault;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ScrollView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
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
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * @author xieyuguang
 * @Date: 2020/2/25
 * @Description:
 * 威驰海外
 * 协议文档:LNP002_卡缤&科雷嘉&达斯特&CLIO4&DUSTER&Megane2&Megane3&Megane4&Fluence V1.6.2_2019.07.31
 * 卡缤，科雷嘉车型用以前调的，此协议不增加支持
 */
public class HW_Decoder_LNP002 extends CanDataBaseDecorder {

    private byte[] airArr = null;
    private byte[] radarArr = null;
    SharedPreferencesUtil mSharedPreferencesUtil = null;

    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_wind_up,
            R.id.air_set_max_front,
            R.id.air_set_ac_max,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_dual,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_mode,
            R.id.air_set_auto,
            R.id.air_set_sync,
            R.id.air_set_cycle_auto,
            R.id.air_set_soft,
            R.id.air_set_fast,
            R.id.air_set_rear_switch,
    };

    int[] AIR_INVISIBLE_ID_Megane4_OS_Mid = {
            R.id.air_set_ion,
            R.id.air_set_max_front,
            R.id.air_set_ac_max,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_dual,
    };

    int[] VISIBLE_ID_Megane4_OS_Mid = {
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_auto,
            R.id.air_set_sync,
            R.id.air_set_cycle_auto,
            R.id.air_set_soft,
            R.id.air_set_fast,
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_rear_switch,
    };

    int[] VISIBLE_ID_BrillianceAuto = {
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_rear_switch,
            R.id.air_set_cycle_auto,
            R.id.air_set_soft,
            R.id.air_set_fast,
            R.id.air_set_wind_mode,
            R.id.air_set_auto,
            R.id.air_set_sync,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
    };

    int[] INVISIBLE_ID_BrillianceAuto = {
            R.id.air_set_dual,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
    };

    int[][] MenuCarPC = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_info, R.string.hw_bk_carpc },
    };

    int[][] MenuHVAC = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_air, R.string.main_carAir },
    };

    int[][] Menu_Air_Info = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_air, R.string.main_carAir },
            { R.drawable.can_info, R.string.hw_bk_carpc },
    };

    int[][] Menu_TPMS_INFO = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_air, R.string.main_carAir },
            { R.drawable.can_tpms, R.string.TPMS },
            { R.drawable.can_info, R.string.hw_bk_carpc },
    };

    int[][] MenuBenz = {
            { R.drawable.can_air, R.string.main_carAir },
    };

    //胎压相关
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

    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    HW_CanData_Renault mCanbusData;

    public HW_Decoder_LNP002(Context mContext) {
        super(mContext);
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        air_obj = new AIR();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_M
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_H
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_M
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_H
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_HIGH
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_M
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_H) {
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_Megane4_OS_Mid);
            air_obj.setVisibleID(VISIBLE_ID_Megane4_OS_Mid);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto){
            air_obj.setVisibleID(VISIBLE_ID_BrillianceAuto);
            air_obj.setInvisibleID(INVISIBLE_ID_BrillianceAuto);
        } else {
            air_obj.setInvisibleID(AIR_INVISIBLE_ID);
            air_obj.setVisibleID(VISIBLE_ID);
        }
        initTpms(mContext);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        //
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS ||
                CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid ||
                CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Latitude ||
                CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_19Kolebin
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_21_MAGNITE
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_CILO4_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_M
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23Duster
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_HIGH
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_23VESTA
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_18VESTA
                || is21Sandero()
                || is17Koleos()
                || isClio5()) {
            mRadarVedioView.SetRadarDisplay(0, true);
        }else {
            mRadarVedioView.SetRadarDisplay(2, false);
        }

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_18DUSTER_OS
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Duster
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_M
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_23VESTA
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_18VESTA
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23Duster) {
            mRadarOnClick = new ChangAnRadarOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);

            mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {

                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl = (ScrollView) mRadarVedioView.getLayout().findViewById(
                                    R.id.layout_backcar_button);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            layout_360_ctrl = null;
                            ImageButton camera_close =
                                    (ImageButton) mRadarVedioView.getLayout().findViewById(
                                            R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE);
                            imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
                                    R.id.camera_change);
                            imgv.setVisibility(View.GONE);
                            Button btn_temp;
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button1);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText("Right View");
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button2);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText("Left View");
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button3);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText("Front View");
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                    R.id.backcar_button4);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText("Rear View");
                            break;
                    }
                }
            });
        }
        //
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mCanbusData = (HW_CanData_Renault) getCanbusData();
        initSetting();

        //发送车型 0x24
        mHandler.postDelayed(
                new Runnable() {
                    @Override
                    public void run() {
                        byte[] cmd = new byte[4];
                        cmd[0] = 0x02;
                        cmd[1] = 0x24;
                        cmd[3] = 0x31;
                        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_CILO5_L){
                            cmd[2] = 0x14;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_CILO5_M){
                            cmd[2] = 0x15;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_CILO5_H){
                            cmd[2] = 0x16;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS){
                            cmd[2] = 0x11;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid){
                            cmd[2] = 0x12;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_HIGH){
                            cmd[2] = 0x13;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_L){
                            cmd[2] = 0x17;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_M){
                            cmd[2] = 0x18;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_H){
                            cmd[2] = 0x19;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_L
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_L){
                            cmd[2] = 0x1A;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_M
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_M){
                            cmd[2] = 0x1B;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_H
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_H){
                            cmd[2] = 0x1C;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto){
                            cmd[2] = 0x1D;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_L||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_L){
                            cmd[2] = 0x0E;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_M||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_M){
                            cmd[2] = 0x0F;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_H||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_H){
                            cmd[2] = 0x10;
                        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_23VESTA){
                            cmd[2] = 0x1E;
                        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_18VESTA){
                            cmd[2] = 0x1F;
                        }else{
                            cmd[2] = 0x00;
                        }
                        sendCmdToCan(cmd, cmd.length);
                    }
                }
                , 2000);
    }

    private void initTpms(Context mContext) {
        front_left_tpms = new TPMS(mContext);
        front_right_tpms = new TPMS(mContext);
        rear_left_tpms = new TPMS(mContext);
        rear_right_tpms = new TPMS(mContext);
        bk_tpms = new TPMS(mContext);
    }

    @Override
    public void RequestData() {

    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null) {
            mCanbusData = new HW_CanData_Renault();
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_18DUSTER_OS
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_19Kolebin
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Duster
            || isClio5()
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_H
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_M
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_L
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23Duster
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_23VESTA
            ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_18VESTA){
            return MenuCarPC;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto){
            return MenuHVAC;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BENZ_19SMART
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_CILO4_H
        ){
            return MenuBenz;
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_21_MAGNITE || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_14PRIORA){
            return null;
        } else if(
                CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_HIGH
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_M
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_H){
            return Menu_TPMS_INFO;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_M
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_H){
            return Menu_Air_Info;
        }
        return super.getMainMenuItemData();
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if(canActivity == null){
            return ;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
        if(imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
        if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        }
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[1]&0xFF){
            case 0x11:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_23VESTA||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_18VESTA
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_14PRIORA) {
                    readVolume(pData, size);
                }
                release_type=1;
                if (pData[5] == 0x01) {
                    press_type=1;
                    handleSWCPress(pData[4] & 0xFF);
                } else {// 释放按键
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                readAngleInfo(pData,size);
                break;
            case 0x12:
//                仅科雷嘉
                readDoorInfo(pData);
                break;
            case 0x13:
            case 0x14:
                //行车电脑信息显示，行车电脑指令0x1B放在设置项里
                readCarPcInfo(pData);
                break;
            case 0x21:
                ReadPanelnfo(pData, size);
                break;
            case 0x31:
                if (!Util.checkDiff(pData, airArr, pData[0], 2)) {
                    return false;
                }
                readAirInfo(pData);
                airArr = pData;
                if(Util.getData(pData[5],2) == 1){
                    Util.goToFragment(mServiceContext,
                            Fragment_AirSetMondeo.class.getName());
                }
                break;
            case 0x41:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Latitude
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_19Kolebin
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_NISSAN_21_MAGNITE
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_CILO4_H
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_H
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23Duster
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_HIGH
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_23VESTA
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_18VESTA
                    || is21Sandero()
                    || is17Koleos()) {
                    if (!Util.checkDiff(pData, radarArr, pData[0], 2)) {
                        return false;
                    }
                    readRadarInfo(pData);
                    radarArr = pData;
                }
                break;
            case 0x48:
                readTmpsInfo(pData,size);
                break;
            case 0x61:
                ReadSettingInfo(pData,size);
                break;
            case 0x62:
                ReadSettingBrillianceInfo(pData,size);
                break;
            case 0xF0:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            case 0xE8:
                Read360Info(pData,size);
                break;
            case 0x23:
                ParseAirPanel(pData,size);
                break;
            case 0x22:
                if(CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto){
                    return false;
                }
                readknobInfo(pData,size);
                break;
        }
        return false;
    }

    private void readTmpsInfo(byte[] pData,int size){

        if(pData[4] == (byte)0xFF && pData[5] == (byte)0xFF){
            front_left_tpms.setPressureStr("--bar");
        }else {
            int value = (pData[4] & 0xff) * 256 + (pData[5] & 0xff);
            front_left_tpms.setPressureStr((value/10.0f) + "bar");
        }
        if(pData[6] == (byte)0xFF && pData[7] == (byte) 0xFF){
            front_right_tpms.setPressureStr("--bar");
        }else {
            int value = (pData[6] & 0xff) * 256 + (pData[7] & 0xff);
            front_right_tpms.setPressureStr((value/10.0f) + "bar");
        }
        if(pData[8] == (byte)0xFF && pData[9] == (byte)0xFF  ){
            rear_left_tpms.setPressureStr("--bar");
        }else {
            int value = (pData[8] & 0xff) * 256 + (pData[9] & 0xff);
            rear_left_tpms.setPressureStr((value/10.0f) + "bar");
        }
        if(pData[10] == (byte)0xFF && pData[11] == (byte)0xFF){
            rear_right_tpms.setPressureStr("--bar");
        }else {
            int value = (pData[10] & 0xff) * 256 + (pData[11] & 0xff);
            rear_right_tpms.setPressureStr((value / 10.0f) + "bar");
        }

        if(!tpmsList.contains(front_left_tpms)) {
            tpmsList.add(front_left_tpms);
        }
        if(!tpmsList.contains(front_right_tpms)) {
            tpmsList.add(front_right_tpms);
        }
        if(!tpmsList.contains(rear_left_tpms)) {
            tpmsList.add(rear_left_tpms);
        }
        if(!tpmsList.contains(rear_right_tpms)) {
            tpmsList.add(rear_right_tpms);
        }
        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
    }

    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    private int old_vol_step = 0;
    private void readknobInfo(byte[] pData, int size) {
        int currentVolStep = Util.get1byteToShort(pData[3]);
        if (currentVolStep != old_vol_step) {

            if(currentVolStep > old_vol_step) {
                goToOffset(currentVolStep - old_vol_step,OpandoraKeyIndex.KEY_VOL_ADD);	//右旋SMART_ccw可以控制
            }else {
                goToOffset(old_vol_step - currentVolStep,OpandoraKeyIndex.KEY_VOL_DEC);	//左旋
            }
            old_vol_step = currentVolStep;
        }
    }

    @Override
    public void handleSWCPress(int keycode) {
        if (mCurrentSWCKeyCode != 0) {//没有释放
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch (keycode) {
            case 0x01:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_23VESTA ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_18VESTA) {
                    if (!isSOS) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                    }
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                }
                break;
            case 0x02:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_23VESTA||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_18VESTA ) {
                    if (!isSOS) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                    }
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                }
                break;
            case 0x03:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_23VESTA || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_14PRIORA||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_18VESTA){
                        if(!isSOS) {
                            mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                        }
                    }else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                    }
                } else {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                }
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x07:
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x08://right
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
                break;
            case 0x09://left
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                break;
            case 0x0F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x10:
//                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_12Fluence){
//                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
//                }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane2
//                || isClio5()
//                || is21Sandero()){
//                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
//                }else if( is17Koleos() ){
//                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
//                } else{
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                            || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
//                }
                break;
            case 0x11:
                /*if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_12Fluence
                || is17Koleos() ){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO; //CD
                }else{*/
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                //}
                break;
            case 0x12:
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MUTE;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }


    @Override
    public void handleSWCRelease(int keycode) {
        if (mCurrentSWCKeyCode == 0) {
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
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
            String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        sendMediaInfo(mCurrentIndex, mProgress);
    }

    private void sendMediaInfo(int currentIndex,int progress) {
        byte[] ID3data = new byte[34];
        ID3data[0] = (byte) 0x20;//length
        ID3data[1] = (byte) 0xE4;//comId 歌曲名

        if (MediaInfo.MediaInfo_mTitle.length() > 0) {
            try {
                int len = MediaInfo.MediaInfo_mTitle.getBytes("UTF-16BE").length;
                byte[] TitleArray = new byte[len];
                if (TitleArray != null) {
                    TitleArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-16BE");
                    if (TitleArray.length > 31) {
                        System.arraycopy(TitleArray, 0, ID3data, 2, 31);
                    } else {
                        System.arraycopy(TitleArray, 0, ID3data, 2,TitleArray.length);
                    }
                }
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            for (int j = 2; j < ID3data.length; j++) {
                ID3data[j] = 0x00;
            }
        }
        if (mCurMode == AppMode.MUSIC) {
            sendCmdToCan(ID3data, ID3data.length);
        }

        String sendData = null;
        String index = String.format("%03d", MediaInfo.mCurrentIndex);
        String minute = String.format("%02d", MediaInfo.MediaInfo_CurPos / 60);
        String second = String.format("%02d", MediaInfo.MediaInfo_CurPos % 60);
        sendData=index + " " + minute + second;
        byte[] pData = new byte[15];
        pData[0] = 0x0D;
        pData[1] = (byte) 0xE1;
        pData[2] = 0x0D;

        for(int i=0; i<sendData.length(); i++){
            pData[i+3] = (byte) sendData.charAt(i);
        }
        if (mCurMode == AppMode.MUSIC) {
            sendCmdToCan(pData, pData.length);
        }
    }



    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BENZ_19SMART
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane2
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_19Kolebin
                || is21Sandero()
                || is17Koleos()
                || isClio5()){
            byte[] pData = new byte[15];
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

            pData[0] = 0x0D;
            pData[1] = (byte) 0xE1;

            for(int i=0; i<sendData.length(); i++){
                pData[i+3] = (byte) sendData.charAt(i);
            }

            if (mCurMode == AppMode.TUNER) {
                sendCmdToCan(pData, pData.length);
            }
        }
        return false;
    }

    private boolean isMute = false;
    private int vol = 0;
    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        int decade = vol/10;
        int unit = vol%10;

        byte[] volData = new byte[15];
        volData[0] = (byte) 0x0D;
        volData[1] = (byte) 0xE1;
        volData[2] = (byte) 0x20;
        volData[3] = (byte) 86;
        volData[4] = (byte) 79;
        volData[5] = (byte) 76;
        volData[6] = (byte) 32;
        volData[7] = (byte) (48+decade);
        volData[8] = (byte) (48+unit);
        volData[9] = (byte) 32;
        volData[10] = (byte) 32;
        volData[11] = (byte) 32;
        volData[12] = (byte) 32;
        volData[13] = (byte) 32;
        volData[14] = (byte) 32;
        sendCmdToCan(volData, 15);

        this.isMute = isMute;
        this.vol = vol;
    }

    @Override
    public void eqBalanceInfoChang() {

    }


    //
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction;
        short data = (short) (((pData[8] & 0x7F) << 8) + (pData[9] & 0xFF));
        //0x1518=5400
        if (Util.getData(pData[8],7)==0x00) {
            direction = 1;//左
            eps = (int) (data/100);
        } else {
            direction = -1;//右
            eps = (int) (data/100);
        }
        if(eps > 54){
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    private byte preDoorInfo = 0;
    private void readDoorInfo(byte[] pData){
        if(preDoorInfo == pData[4]){
            return;
        }
        preDoorInfo = pData[4];

        mDoorView.mFrontLeft = Util.getData(pData[4], 7);
        mDoorView.mFrontRight = Util.getData(pData[4], 6);
        mDoorView.mRearLeft = Util.getData(pData[4], 5);
        mDoorView.mRearRight = Util.getData(pData[4], 4);
        mDoorView.mRear = Util.getData(pData[4], 3);

        int nIsHasOneOpen =
                mDoorView.mFront + mDoorView.mRear
                        + mDoorView.mFrontLeft + mDoorView.mFrontRight
                        + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        }else{
                mDoorView.RefreshWithoutTimeout();
        }
    }

    //
    ArrayList<ICarInfoItem> myCarInfoList =null;
    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }
    ICarInfoItem itemLeftRight = new CarInfoItem();
    ICarInfoItem itemFrontRear = new CarInfoItem();
    ICarInfoItem itemAvgFuel = new CarInfoItem();
    ICarInfoItem itemAvgSpeed = new CarInfoItem();
    ICarInfoItem itemTotalTrip = new CarInfoItem();
    ICarInfoItem itemDriveTime = new CarInfoItem();
    ICarInfoItem itemTotalFuel = new CarInfoItem();
    ICarInfoItem itemFreeDistance = new CarInfoItem();

    private void readCarPcInfo(byte[] pData) {

        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        if (pData[1] == 0x13) {
            itemLeftRight.setTitle("Left & Right Tilt Angle");
            if(pData[10] == (byte)0xFF){
                itemLeftRight.setValue( "--");
            }else if(Util.getData(pData[10], 7) == 1) {
                itemLeftRight.setValue("Left:"+(pData[10]&0x7F)+"°");
            }else{
                itemLeftRight.setValue("Right:"+(pData[10]&0x7F)+"°");
            }
            if (!myCarInfoList.contains(itemLeftRight)) {
                myCarInfoList.add(itemLeftRight);
            }
            //
            itemFrontRear.setTitle("Front & Rear Tilt Angle");
            if(pData[11] == (byte)0xFF){
                itemFrontRear.setValue( "--");
            }else if(Util.getData(pData[11], 7) == 1) {
                itemFrontRear.setValue("Front:"+(pData[11]&0x7F)+"°");
            }else{
                itemFrontRear.setValue("Rear:"+(pData[11]&0x7F)+"°");
            }
            if (!myCarInfoList.contains(itemFrontRear)) {
                myCarInfoList.add(itemFrontRear);
            }
        }

        if (pData[1] == 0x14) {
            itemAvgFuel.setTitle("Average Fuel Economy");
            if(Util.get2byteToInt(pData[2],pData[3]) == 0xFFFF){
                itemAvgFuel.setValue( "--");
            }else{
                itemAvgFuel.setValue(String.format("%.1f",(Util.get2byteToInt(pData[2],pData[3])*0.1f))+"L/100km");
            }
            if (!myCarInfoList.contains(itemAvgFuel)) {
                myCarInfoList.add(itemAvgFuel);
            }
            //
            itemAvgSpeed.setTitle("Average Speed");
            if(Util.get2byteToInt(pData[4],pData[5]) == 0xFFFF){
                itemAvgSpeed.setValue( "--");
            }else{
                itemAvgSpeed.setValue(String.format("%.1f",(Util.get2byteToInt(pData[4],pData[5])*0.1f))+"km/h");
            }
            if (!myCarInfoList.contains(itemAvgSpeed)) {
                myCarInfoList.add(itemAvgSpeed);
            }
            //
            itemTotalTrip.setTitle("Total Trip");
            if(Util.get3byteToInt(pData[6],pData[7],pData[8]) == 0xFFFFFF){
                itemTotalTrip.setValue( "--");
            }else{
                itemTotalTrip.setValue(String.format("%.1f",(Util.get3byteToInt(pData[6],pData[7],pData[8])*0.1f))+"km");
            }
            if (!myCarInfoList.contains(itemTotalTrip)) {
                myCarInfoList.add(itemTotalTrip);
            }
            //
            itemDriveTime.setTitle("Driving Time");
            String hour;
            String minute;
            if(Util.get2byteToInt(pData[10],pData[11]) == 0xFFFF){
                hour = "--";
            }else{
                hour = Util.get2byteToInt(pData[10],pData[11])+"";
            }
            if(pData[9] == (byte)0xFF){
                minute = "--";
            }else{
                minute = (pData[9]&0xFF)+"";
            }
            itemDriveTime.setValue( hour +" : " + minute);
            if (!myCarInfoList.contains(itemDriveTime)) {
                myCarInfoList.add(itemDriveTime);
            }
            //
            itemTotalFuel.setTitle("Total Fuel Economy");
            if(Util.get2byteToInt(pData[12],pData[13]) == 0xFFFF){
                itemTotalFuel.setValue( "--");
            }else{
                itemTotalFuel.setValue(String.format("%.1f",(Util.get2byteToInt(pData[12],pData[13])*0.1f))+"L");
            }
            if (!myCarInfoList.contains(itemTotalFuel)) {
                myCarInfoList.add(itemTotalFuel);
            }
            //
            itemFreeDistance.setTitle("No Consumption Mileage");
            if(Util.get2byteToInt(pData[14],pData[15]) == 0xFFFF){
                itemFreeDistance.setValue( "--");
            }else{
                itemFreeDistance.setValue(String.format("%.1f",(Util.get2byteToInt(pData[14],pData[15])*0.1f))+"km");
            }
            if (!myCarInfoList.contains(itemFreeDistance)) {
                myCarInfoList.add(itemFreeDistance);
            }

        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();
    ISettingItem itemClear = new SettingItem();

    //氛围灯颜色
    ISettingItem item_atoms_lamp_color = new SettingItem();
    // 氛围灯强度
    ISettingItem item_user_AmbientLightIntensity = null;
    // 氛围灯仪表开关
    ISettingItem item_atmos_lamp_instrument_switch = null;
    // 氛围灯前部开关
    ISettingItem item_atmos_lamp_front_switch = null;
    // 氛围灯后部开关
    ISettingItem item_atmos_lamp_back_switch = null;
    // 氛围灯开关
    ISettingItem item_atmos_lamp_switch = null;
    // Multi-Sense
    ISettingItem item_Multi_Sense = null;
    // Multi-Sense:Display Style
    ISettingItem item_Multi_Sense_Display_Style = null;
    // Multi-Sense :Steering
    ISettingItem item_Multi_Sense_Steering = null;
    //Multi-Sense :Powertrain
    ISettingItem item_Multi_Sense_Powertrain = null;
    //Multi-Sense :Climate
    ISettingItem item_Multi_Sense_Climate = null;
    //座椅按摩开关
    ISettingItem itemSeatMassage = null;
    //模式
    ISettingItem itemSeatMassageMode = null;
    //强度
    ISettingItem itemSeatMassageStrength = null;
    //速度
    ISettingItem itemSeatMassageSpeed = null;
    //驾驶辅助-疲劳检测
    ISettingItem item_tired_check = null;
    //内部欢迎声音
    ISettingItem item_internal_welcome_voice = null;
    //行驶自动车门锁定
    ISettingItem item_driving_automatic_door_lock = null;
    //免提按键功能
    ISettingItem item_hands_free_key_function = null;
    //提示音量
    ISettingItem item_cue_volume = null;
    //外部欢迎
    ISettingItem item_external_welcome = null;
    //自动内部灯
    ISettingItem item_automatic_interior_light = null;
    //驾驶样式提示
    ISettingItem item_driving_style_tips = null;
    //仪表盘亮度
    ISettingItem item_dashboard_brightness = null;
    //胎压复位
    ISettingItem item_tire_reset = null;
    //泊车声音开关
    ISettingItem item_parking_sound_switch = null;
    //泊车声音类型
    ISettingItem item_parking_sound_type = null;
    //泊车音量
    ISettingItem item_parking_volume = null;
    //后泊车传感器
    ISettingItem item_rear_parking_sensor = null;
    //后视影像开关
    ISettingItem item_rear_view_image_switch = null;
    //语言
    ISettingItem item_Language = null;
    //空调面板
    ISettingItem item_air_panel = null;

    //恢复出厂设置
    ISettingItem item_factory_restore = new SettingItem();//仅命令
    //补充设置项0x20->
    ISettingItem item_lane_keep_shaking = new SettingItem();
    ISettingItem item_lane_keep_warning = new SettingItem();
    ISettingItem item_drive_assist_active_brake = new SettingItem();
    ISettingItem item_drive_assist_front_distance = new SettingItem();
    ISettingItem item_turning_lamp_volume = new SettingItem();
    ISettingItem item_keyless_unlock = new SettingItem();
    ISettingItem item_enter_unlcok_exit_lock = new SettingItem();
    ISettingItem item_mute_mode = new SettingItem();
    ISettingItem item_leave_auto_lock = new SettingItem();
    ISettingItem item_reverse_gear_rear_rainbrsh_on = new SettingItem();
    ISettingItem item_front_auto_rainbrush = new SettingItem();
    ISettingItem item_rainbrush_delay_stop = new SettingItem();
    ISettingItem item_auto_fold_rear_mirror = new SettingItem();
    ISettingItem item_auto_air_cycle = new SettingItem();
    ISettingItem item_clear_cycle = new SettingItem();
    //重置XX
    ISettingItem item_reset_drive = new SettingItem();//仅命令
    ISettingItem item_reset_access = new SettingItem();
    ISettingItem item_reset_rainbrush_lamp = new SettingItem();
    ISettingItem item_reset_welcome = new SettingItem();
    ISettingItem item_reset_multi_sense = new SettingItem();

    //自动落锁
    ISettingItem item_6F35 = new SettingItem();
    ISettingItem item_6F36 = new SettingItem();
    ISettingItem item_6F37 = new SettingItem();
    ISettingItem item_6F38 = new SettingItem();
    ISettingItem item_6F39 = new SettingItem();
    ISettingItem item_6F3A = new SettingItem();
    ISettingItem item_6F3B = new SettingItem();
    ISettingItem item_6F3C = new SettingItem();
    ISettingItem item_6F3D = new SettingItem();
    ISettingItem item_6F3E = new SettingItem();
    ISettingItem item_6F3F = new SettingItem();
    ISettingItem item_6F40 = new SettingItem();
    ISettingItem item_6F41 = new SettingItem();
    ISettingItem item_6F42 = new SettingItem();
    ISettingItem item_6F43 = new SettingItem();
    ISettingItem item_6F44 = new SettingItem();
    ISettingItem item_6F45 = new SettingItem();
    ISettingItem item_6F46 = new SettingItem();
    ISettingItem item_6F47 = new SettingItem();
    ISettingItem item_6F48 = new SettingItem();
    ISettingItem item_6F4A = new SettingItem();
    ISettingItem item_6F4B = new SettingItem();
    ISettingItem item_6F4C = new SettingItem();
    ISettingItem item_6F4D = new SettingItem();
    ISettingItem item_6F4E = new SettingItem();
    ISettingItem item_6F4F = new SettingItem();
    ISettingItem item_6F50 = new SettingItem();
    ISettingItem item_6F51 = new SettingItem();
    ISettingItem item_6F52 = new SettingItem();
    ISettingItem item_6F53 = new SettingItem();
    ISettingItem item_6F54 = new SettingItem();
    ISettingItem item_6F55 = new SettingItem();
    ISettingItem item_6F56 = new SettingItem();
    ISettingItem item_6F57 = new SettingItem();
    ISettingItem item_6F58 = new SettingItem();
    ISettingItem item_6F59 = new SettingItem();
    ISettingItem item_6F5A = new SettingItem();
    ISettingItem item_6F5B = new SettingItem();

    private void initSettingItems(){
        itemClear.setItemTitle("Clear CarPC Page1");
        String[][] str1 = {
                {"Clear"},
                {"041B020201FF"}};
        itemClear.setItemDialogStr(str1);

        item_atoms_lamp_color.setItemTitle(getStr(R.string.bnr_ford_atoms_color));
        String[][] str_atoms_color = {
                {getStr(R.string.bnr_atmos_lamp_blue1),getStr(R.string.bnr_atmos_lamp_red),getStr(R.string.bnr_atmos_lamp_blue3),
                        getStr(R.string.bnr_atmos_lamp_purple),getStr(R.string.atmos_lamp_brown),
                        getStr(R.string.bnr_atmos_lamp_blue2),getStr(R.string.yellow),
                        getStr(R.string.orange)},
                {"046F0100FFFF","046F0101FFFF","046F0102FFFF","046F0103FFFF","046F0104FFFF"
                        ,"046F0105FFFF","046F0106FFFF","046F0107FFFF"}
        };
        item_atoms_lamp_color.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        item_atoms_lamp_color.setItemDialogStr(str_atoms_color);

        // 氛围灯强度
        if (item_user_AmbientLightIntensity == null) {
            item_user_AmbientLightIntensity = new SettingItem();
            Object[][] nobject = { { R.string.space},
                    { "00000" } };
            item_user_AmbientLightIntensity.setItemDialogObject(nobject);
            item_user_AmbientLightIntensity.setItemTitleRid(R.string.AmbientLightIntensity);
            item_user_AmbientLightIntensity.setItemTitle(getStr(R.string.AmbientLightIntensity));
            item_user_AmbientLightIntensity.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_user_AmbientLightIntensity.setShowValue("0");
        }

        if (item_atmos_lamp_instrument_switch == null) {
            item_atmos_lamp_instrument_switch = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F0300FFFF", "046F0301FFFF" } };
            item_atmos_lamp_instrument_switch.setItemDialogObject(nobject);
            item_atmos_lamp_instrument_switch.setItemTitleRid(R.string.atmos_lamp_instrument_switch);
            item_atmos_lamp_instrument_switch.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_atmos_lamp_front_switch == null) {
            item_atmos_lamp_front_switch = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F0400FFFF", "046F0401FFFF" } };
            item_atmos_lamp_front_switch.setItemDialogObject(nobject);
            item_atmos_lamp_front_switch.setItemTitleRid(R.string.atmos_lamp_front_switch);
            item_atmos_lamp_front_switch.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_atmos_lamp_back_switch == null) {
            item_atmos_lamp_back_switch = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F0500FFFF", "046F0501FFFF" } };
            item_atmos_lamp_back_switch.setItemDialogObject(nobject);
            item_atmos_lamp_back_switch.setItemTitleRid(R.string.atmos_lamp_back_switch);
            item_atmos_lamp_back_switch.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_atmos_lamp_switch == null) {
            item_atmos_lamp_switch = new SettingItem();
            Object[][] nobject= { { R.string.close, R.string.open },
                    { "046F0600FFFF", "046F0601FFFF" } };
            item_atmos_lamp_switch.setItemDialogObject(nobject);
            item_atmos_lamp_switch.setItemTitleRid(R.string.jac_atmos_lamp_switch);
            item_atmos_lamp_switch.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_Multi_Sense == null) {
            item_Multi_Sense = new SettingItem();
            String[][]  nobject = { { "Sport", "Comfort","Neutral", "Eco", "Perso"  },
                    { "046F0700FFFF", "046F0701FFFF","046F0702FFFF", "046F0703FFFF","046F0704FFFF" }
            };
            item_Multi_Sense.setItemDialogStr(nobject);
            item_Multi_Sense.setItemTitle("Multi Sense");
            item_Multi_Sense.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_Multi_Sense_Display_Style == null) {
            item_Multi_Sense_Display_Style = new SettingItem();
            String[][] nobject = { { "Style1", "Style2","Style3", "Style4"  },
                    { "046F0800FFFF", "046F0801FFFF","046F0802FFFF", "046F0803FFFF" } };
            item_Multi_Sense_Display_Style.setItemDialogStr(nobject);
            item_Multi_Sense_Display_Style.setItemTitle("Multi-Sense:Display Style");
            item_Multi_Sense_Display_Style.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_Multi_Sense_Steering == null) {
            item_Multi_Sense_Steering = new SettingItem();
            String[][] nobject = { { "Sport", "Comfort","Neutral", },
                    { "046F0900FFFF", "046F0901FFFF","046F0902FFFF" } };
            item_Multi_Sense_Steering.setItemDialogStr(nobject);
            item_Multi_Sense_Steering.setItemTitle("Multi-Sense :Steering");
            item_Multi_Sense_Steering.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_Multi_Sense_Powertrain == null) {
            item_Multi_Sense_Powertrain = new SettingItem();
            String[][] nobject = { { "Sport", "Neutral","Eco", },
                    { "046F0A00FFFF", "046F0A02FFFF","046F0A03FFFF" } };
            item_Multi_Sense_Powertrain.setItemDialogStr(nobject);
            item_Multi_Sense_Powertrain.setItemTitle("Multi-Sense :Powertrain");
            item_Multi_Sense_Powertrain.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_Multi_Sense_Climate == null) {
            item_Multi_Sense_Climate = new SettingItem();
            String[][] nobject = { { "Neutral", "Eco" },
                    { "046F0B02FFFF", "046F0B03FFFF" } };
            item_Multi_Sense_Climate.setItemDialogStr(nobject);
            item_Multi_Sense_Climate.setItemTitle("Multi-Sense :Climate");
            item_Multi_Sense_Climate.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        //座椅按摩
        if (itemSeatMassage == null) {
            itemSeatMassage = new SettingItem();
            Object[][] nobject = { { R.string.hw_gm_close, R.string.hw_gm_open},
                    { "046F0C00FFFF", "046F0C01FFFF"}
            };
            itemSeatMassage.setItemDialogObject(nobject);
            itemSeatMassage.setItemTitleRid(R.string.seat_massaget);
            itemSeatMassage.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        //模式
        if (itemSeatMassageMode == null) {
            itemSeatMassageMode = new SettingItem();
            Object[][] nobject = { { R.string.relaxing, R.string.lumbar, R.string.tonic},
                    { "046F0D00FFFF", "046F0D01FFFF","046F0D02FFFF"}
            };
            itemSeatMassageMode.setItemDialogObject(nobject);
            itemSeatMassageMode.setItemTitleRid(R.string.seat_massage_mode);
            itemSeatMassageMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        //强度
        if (itemSeatMassageStrength == null) {
            itemSeatMassageStrength = new SettingItem();
            String[][] nobject = {
                    { getStr(R.string.strength)+"1", getStr(R.string.strength)+"2",
                            getStr(R.string.strength)+"3",getStr(R.string.strength)+"4",
                            getStr(R.string.strength)+"5"},
                    { "046F0E01FFFF", "046F0E02FFFF","046F0E03FFFF","046F0E04FFFF","046F0E05FFFF"}
            };
            itemSeatMassageStrength.setItemDialogStr(nobject);
            itemSeatMassageStrength.setItemTitleRid(R.string.seat_massage_strength);
            itemSeatMassageStrength.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        //速度
        if (itemSeatMassageSpeed == null) {
            itemSeatMassageSpeed = new SettingItem();
            Object[][] nobject = {
                    { R.string.hw_bk_speed1, R.string.hw_bk_speed2,
                            R.string.hw_bk_speed3,R.string.hw_bk_speed4,
                            R.string.hw_bk_speed5},
                    { "046F0F01FFFF", "046F0F02FFFF","046F0F03FFFF","046F0F04FFFF","046F0F05FFFF"}
            };
            itemSeatMassageSpeed.setItemDialogObject(nobject);
            itemSeatMassageSpeed.setItemTitleRid(R.string.seat_massage_speed);
            itemSeatMassageSpeed.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_tired_check == null) {
            item_tired_check = new SettingItem();
            Object[][] nobject =
                    {{R.string.hw_gm_close,R.string.hw_gm_open}
                            ,{"046F1000FFFF","046F1001FFFF"}
                    };
            item_tired_check.setItemDialogObject(nobject);
            item_tired_check.setItemTitleRid(R.string.hw_bk_tired_check);
            item_tired_check.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_internal_welcome_voice == null) {
            item_internal_welcome_voice = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F1100FFFF", "046F1101FFFF" }
            };
            item_internal_welcome_voice.setItemDialogObject(nobject);
            item_internal_welcome_voice.setItemTitleRid(R.string.internal_welcome_voice);
            item_internal_welcome_voice.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_driving_automatic_door_lock == null) {
            item_driving_automatic_door_lock = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F1200FFFF", "046F1201FFFF" }
            };
            item_driving_automatic_door_lock.setItemDialogObject(nobject);
            item_driving_automatic_door_lock.setItemTitleRid(R.string.driving_automatic_door_lock);
            item_driving_automatic_door_lock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_hands_free_key_function == null) {
            item_hands_free_key_function = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F1300FFFF", "046F1301FFFF" }
            };
            item_hands_free_key_function.setItemDialogObject(nobject);
            item_hands_free_key_function.setItemTitleRid(R.string.hands_free_key_function);
            item_hands_free_key_function.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_cue_volume == null) {
            item_cue_volume = new SettingItem();
            String[][] nobject= { {getStr(R.string.VOL)+"1",getStr(R.string.VOL)+"2",getStr(R.string.VOL)+"3" },
                    { "046F1400FFFF", "046F1401FFFF", "046F1402FFFF"  }
            };
            item_cue_volume.setItemDialogStr(nobject);
            item_cue_volume.setItemTitleRid(R.string.cue_volume);
            item_cue_volume.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_external_welcome == null) {
            item_external_welcome = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F1500FFFF", "046F1501FFFF" }
            };
            item_external_welcome.setItemDialogObject(nobject);
            item_external_welcome.setItemTitleRid(R.string.external_welcome);
            item_external_welcome.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_automatic_interior_light == null) {
            item_automatic_interior_light = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F1600FFFF", "046F1601FFFF" }
            };
            item_automatic_interior_light.setItemDialogObject(nobject);
            item_automatic_interior_light.setItemTitleRid(R.string.automatic_interior_light);
            item_automatic_interior_light.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_driving_style_tips == null) {
            item_driving_style_tips = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F1700FFFF", "046F1701FFFF" }
            };
            item_driving_style_tips.setItemDialogObject(nobject);
            item_driving_style_tips.setItemTitleRid(R.string.driving_style_tips);
            item_driving_style_tips.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_dashboard_brightness == null) {
            item_dashboard_brightness = new SettingItem();
            Object[][] nobject = { { "000000" },
                    { "000000" } };
            item_dashboard_brightness.setItemDialogObject(nobject);
            item_dashboard_brightness.setItemTitleRid(R.string.dashboard_brightness);
            item_dashboard_brightness.setItemTitle(getStr(R.string.dashboard_brightness));
            item_dashboard_brightness.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_dashboard_brightness.setShowValue("0");
        }

        if (item_tire_reset == null) {
            item_tire_reset = new SettingItem();
            Object[][] nobject = { { R.string.bnr_roewe_tire_reset},
                    { "046F1901FFFF" }
            };
            item_tire_reset.setItemDialogObject(nobject);
            item_tire_reset.setItemTitleRid(R.string.bnr_roewe_tire_reset);
            item_tire_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
        }

        if (item_parking_sound_switch == null) {
            item_parking_sound_switch = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F1A00FFFF", "046F1A01FFFF" }
            };
            item_parking_sound_switch.setItemDialogObject(nobject);
            item_parking_sound_switch.setItemTitleRid(R.string.parking_sound_switch);
            item_parking_sound_switch.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_parking_sound_type == null) {
            item_parking_sound_type = new SettingItem();
            String[][] nobject = { { "Type1", "Type2", "Type3"  },
                    { "046F1B00FFFF", "046F1B01FFFF", "046F1B02FFFF" }
            };
            item_parking_sound_type.setItemDialogStr(nobject);
            item_parking_sound_type.setItemTitleRid(R.string.parking_sound_type);
            item_parking_sound_type.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_parking_volume == null) {
            item_parking_volume = new SettingItem();
            Object[][] nobject = { { "000000" },
                    { "000000" } };
            item_parking_volume.setItemDialogObject(nobject);
            item_parking_volume.setItemTitleRid(R.string.parking_volume);
            item_parking_volume.setItemTitle(getStr(R.string.parking_volume));
            item_parking_volume.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_parking_volume.setShowValue("0");
        }

        if (item_rear_parking_sensor == null) {
            item_rear_parking_sensor = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F1D00FFFF", "046F1D01FFFF" } };
            item_rear_parking_sensor.setItemDialogObject(nobject);
            item_rear_parking_sensor.setItemTitleRid(R.string.rear_parking_sensor);
            item_rear_parking_sensor.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_rear_view_image_switch == null) {
            item_rear_view_image_switch = new SettingItem();
            Object[][] nobject = { { R.string.close, R.string.open },
                    { "046F1E00FFFF", "046F1E01FFFF" } };
            item_rear_view_image_switch.setItemDialogObject(nobject);
            item_rear_view_image_switch.setItemTitleRid(R.string.rear_view_image_switch);
            item_rear_view_image_switch.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if (item_Language == null){
            item_Language = new SettingItem();
        }
        item_Language.setItemTitle(getStr(R.string.CarLanguage));
        String[][] language = {
                {getStr(R.string.English),getStr(R.string.Chinese),getStr(R.string.German),getStr(R.string.Italian),getStr(R.string.French),getStr(R.string.Swedish),getStr(R.string.Spanish),getStr(R.string.Dutch)
                        ,getStr(R.string.Portuguese),getStr(R.string.Norwegian),getStr(R.string.finnish),getStr(R.string.danish),getStr(R.string.greek),getStr(R.string.raise_language_arabic),getStr(R.string.Turkish),getStr(R.string.korean),getStr(R.string.Russian)
                        ,getStr(R.string.rome),getStr(R.string.ykpaihcbka),getStr(R.string.Polish),getStr(R.string.slovak),getStr(R.string.Czech),getStr(R.string.magyar),getStr(R.string.srpski),getStr(R.string.portugues_do_brasil)
                        ,getStr(R.string.hrvatski),getStr(R.string.bulgarian),getStr(R.string.eesti),getStr(R.string.flemish),getStr(R.string.str_lan_hebrew),getStr(R.string.India),getStr(R.string.str_lan_persia),getStr(R.string.Latvian)
                        ,getStr(R.string.Lithuanian),getStr(R.string.Slovenia),getStr(R.string.latin_spanish)
                },
                {"029A0101", "029A0102","029A0103", "029A0104","029A0105", "029A0106","029A0107", "029A0108","029A0109", "029A010B","029A010C", "029A010D","029A010E", "029A010F","029A0110", "029A0111","029A0112"
                        ,"029A0114", "029A0116","029A0117", "029A0118","029A0119", "029A011A","029A011C", "029A011D","029A011F", "029A0120","029A0121", "029A0122","029A0123", "029A0124","029A0125", "029A0126", "029A0127","029A0128", "029A0129"}
        };
        item_Language.setItemDialogStr(language);

        //V1.8.0
         item_factory_restore.setItemTitle(getStr(R.string.RCheryFactoryReset));
         String[][] str0x1F = {
                 {getStr(R.string.Cancel), getStr(R.string.reset_f)},
                 {"046F1F00FFFF","046F1F01FFFF"},
         };
        item_factory_restore.setItemDialogStr(str0x1F);
        item_factory_restore.setItemIndex(1);

        item_lane_keep_shaking.setItemTitle(getStr(R.string.lane_keep_shaking_strength));
        String [][] str0x20 = {
                {getStr(R.string.Low),getStr(R.string.Middle),getStr(R.string.High)},
                {"046F2000FFFF","046F2001FFFF","046F2002FFFF"},
        };
        item_lane_keep_shaking.setItemDialogStr(str0x20);

        item_lane_keep_warning.setItemTitle(getStr(R.string.lane_keep_warning));
        String [][] str0x21 = {
                {getStr(R.string.bnr_jp_early),getStr(R.string.Standard),getStr(R.string.bnr_jp_late)},
                {"046F2100FFFF","046F2101FFFF","046F2102FFFF"},
        };
        item_lane_keep_warning.setItemDialogStr(str0x21);

        item_drive_assist_active_brake.setItemTitle(getStr(R.string.drive_assist_active_brake));
        String [][] str0x22 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2200FFFF", "046F2201FFFF"},
        };
        item_drive_assist_active_brake.setItemDialogStr(str0x22);

        item_drive_assist_front_distance.setItemTitle(getStr(R.string.drive_assist_front_distance));
        String [][] str0x23 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2300FFFF", "046F2301FFFF"},
        };
        item_drive_assist_front_distance.setItemDialogStr(str0x23);

        item_turning_lamp_volume.setItemTitle(getStr(R.string.turning_lamp_volume));
        String [][] str0x24 = {
                {getStr(R.string.Low),getStr(R.string.Middle),getStr(R.string.High)},
                {"046F2400FFFF","046F2401FFFF","046F2402FFFF"},
        };
        item_turning_lamp_volume.setItemDialogStr(str0x24);

        item_keyless_unlock.setItemTitle(getStr(R.string.keyless_lock_and_unlock));
        String [][] str0x25 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2500FFFF", "046F2501FFFF"},
        };
        item_keyless_unlock.setItemDialogStr(str0x25);

        item_enter_unlcok_exit_lock.setItemTitle(getStr(R.string.enter_unlock_exit_lock));
        String [][] str0x26 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2600FFFF", "046F2601FFFF"},
        };
        item_enter_unlcok_exit_lock.setItemDialogStr(str0x26);

        item_mute_mode.setItemTitle(getStr(R.string.mute_mode));
        String [][] str0x27 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2700FFFF", "046F2701FFFF"},
        };
        item_mute_mode.setItemDialogStr(str0x27);

        item_leave_auto_lock.setItemTitle(getStr(R.string.leaving_auto_lock));
        String [][] str0x28 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2800FFFF", "046F2801FFFF"},
        };
        item_leave_auto_lock.setItemDialogStr(str0x28);

        item_reverse_gear_rear_rainbrsh_on.setItemTitle(getStr(R.string.reverse_gear_rain_brush_on));
        String [][] str0x29 = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2900FFFF", "046F2901FFFF"},
        };
        item_reverse_gear_rear_rainbrsh_on.setItemDialogStr(str0x29);

        item_front_auto_rainbrush.setItemTitle(getStr(R.string.front_rain_brush_auto));
        String [][] str0x2A = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2A00FFFF", "046F2A01FFFF"},
        };
        item_front_auto_rainbrush.setItemDialogStr(str0x2A);

        item_rainbrush_delay_stop.setItemTitle(getStr(R.string.front_rear_rain_brush_delay_off));
        String [][] str0x2B = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2B00FFFF", "046F2B01FFFF"},
        };
        item_rainbrush_delay_stop.setItemDialogStr(str0x2B);

        item_auto_fold_rear_mirror.setItemTitle(getStr(R.string.bnr_jp_rear_mirror_fold));
        String [][] str0x2C = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2C00FFFF", "046F2C01FFFF"},
        };
        item_auto_fold_rear_mirror.setItemDialogStr(str0x2C);

        item_auto_air_cycle.setItemTitle(getStr(R.string.AutoAQS));
        String [][] str0x2D = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2D00FFFF", "046F2D01FFFF"},
        };
        item_auto_air_cycle.setItemDialogStr(str0x2D);

        item_clear_cycle.setItemTitle(getStr(R.string.Air_quality_refreshing_cycle));
        String [][] str0x2E = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F2E00FFFF", "046F2E01FFFF"},
        };
        item_clear_cycle.setItemDialogStr(str0x2E);

        //
        item_reset_drive.setItemTitle(getStr(R.string.reset_drive));
        String[][] str0x30 = {
                {getStr(R.string.Cancel), getStr(R.string.hw_bk_set_reset)},
                {"046F3000FFFF","046F3001FFFF"},
        };
        item_reset_drive.setItemDialogStr(str0x30);
        item_reset_drive.setItemIndex(1);

        item_reset_access.setItemTitle(getStr(R.string.reset_access));
        String[][] str0x31 = {
                {getStr(R.string.Cancel), getStr(R.string.hw_bk_set_reset)},
                {"046F3100FFFF","046F3101FFFF"},
        };
        item_reset_access.setItemDialogStr(str0x31);
        item_reset_access.setItemIndex(1);

        item_reset_rainbrush_lamp.setItemTitle(getStr(R.string.reset_rainbrush_lamp));
        String[][] str0x32 = {
                {getStr(R.string.Cancel), getStr(R.string.hw_bk_set_reset)},
                {"046F3200FFFF","046F3201FFFF"},
        };
        item_reset_rainbrush_lamp.setItemDialogStr(str0x32);
        item_reset_rainbrush_lamp.setItemIndex(1);

        item_reset_welcome.setItemTitle(getStr(R.string.reset_welcome));
        String[][] str0x33 = {
                {getStr(R.string.Cancel), getStr(R.string.hw_bk_set_reset)},
                {"046F3300FFFF","046F3301FFFF"},
        };
        item_reset_welcome.setItemDialogStr(str0x33);
        item_reset_welcome.setItemIndex(1);

        item_reset_multi_sense.setItemTitle(getStr(R.string.reset_multi_sense));
        String[][] str0x34 = {
                {getStr(R.string.Cancel), getStr(R.string.hw_bk_set_reset)},
                {"046F3400FFFF","046F3401FFFF"},
        };
        item_reset_multi_sense.setItemDialogStr(str0x34);
        item_reset_multi_sense.setItemIndex(1);

        if(item_air_panel == null){
            item_air_panel = new SettingItem();
            String[][] nobject = {{"Style1","Style2","Style3"},
                    { "022A0100", "022A0200", "022A0300"}};
            item_air_panel.setItemDialogStr(nobject);
            item_air_panel.setItemTitle(getStr(R.string.hw_bk_set_airpanel));
            item_air_panel.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        item_6F35.setItemTitle(getStr(R.string.auto_lock));
        String[][] item_6F35_tip = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F3500FFFF", "046F3501FFFF"},
        };
        item_6F35.setItemDialogStr(item_6F35_tip);

        item_6F36.setItemTitle(getStr(R.string.auto_unlock));
        String[][] item_6F36_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F3600FFFF", "046F3601FFFF"},
        };
        item_6F36.setItemDialogStr(item_6F36_tip);

        item_6F37.setItemTitle(getStr(R.string.auto_relock));
        String[][] item_6F37_tip = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F3700FFFF", "046F3701FFFF"},
        };
        item_6F37.setItemDialogStr(item_6F37_tip);

        item_6F38.setItemTitle(getStr(R.string.single_door_unlock));
        String[][] item_6F38_tip = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F3800FFFF", "046F3801FFFF"},
        };
        item_6F38.setItemDialogStr(item_6F38_tip);

        item_6F39.setItemTitle(getStr(R.string.lock_lighting));
        String[][]item_6F39_tip = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F3900FFFF", "046F3901FFFF"},
        };
        item_6F39.setItemDialogStr(item_6F39_tip);

        item_6F3A.setItemTitle(getStr(R.string.unlock_lighting));
        String[][] item_6F3A_tip = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F3A00FFFF", "046F3A01FFFF"},
        };
        item_6F3A.setItemDialogStr(item_6F3A_tip);

        item_6F3C.setItemTitle(getStr(R.string.str_reset_maintenance_distance));
        String[][] item_6F3C_tip = {
                {getStr(R.string.Cancel), getStr(R.string.hw_bk_set_reset)},
                {"046F3C00FFFF","046F3C01FFFF"},
        };
        item_6F3C.setItemDialogStr(item_6F3C_tip);
        item_6F3C.setShowValue("0 " + getStr(R.string.mileHour));

        item_6F3D.setItemTitle(getStr(R.string.daytime_driving_light));
        String[][] item_6F3D_tip = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F3D00FFFF", "046F3D01FFFF"},
        };
        item_6F3D.setItemDialogStr(item_6F3D_tip);

        item_6F3E.setItemTitle(getStr(R.string.company_home));
        String[][] item_6F3E_tip = {
                {getStr(R.string.HDF1_0s),getStr(R.string.HDF1_30s), getStr(R.string.HDF1_60s), getStr(R.string.HDF1_90s), getStr(R.string.HDF1_120s)},
                {"046F3E00FFFF", "046F3E01FFFF","046F3E02FFFF", "046F3E03FFFF","046F3E04FFFF"},
        };
        item_6F3E.setItemDialogStr(item_6F3E_tip);

        item_6F3F.setItemTitle(getStr(R.string.SpeedWarn));
        String[][] item_6F3F_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F3F00FFFF", "046F3F01FFFF"},
        };
        item_6F3F.setItemDialogStr(item_6F3F_tip);

        item_6F40.setItemTitle(getStr(R.string.Jeep_LaneDepartureWarning));
        String[][] item_6F40_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F4000FFFF", "046F4001FFFF"},
        };
        item_6F40.setItemDialogStr(item_6F40_tip);

        item_6F41.setItemTitle(getStr(R.string.LaneDepartureSensitivity));
        String[][] item_6F41_tip= {
                {getStr(R.string.Low), getStr(R.string.Middle), getStr(R.string.High)},
                {"046F4100FFFF", "046F4101FFFF", "046F4102FFFF"},
        };
        item_6F41.setItemDialogStr(item_6F41_tip);

        item_6F42.setItemTitle(getStr(R.string.LaneDepartureWarningVolume));
        String[][] item_6F42_tip= {
                {"1","2","3","4","5"},
                {"046F4201FFFF","046F4202FFFF","046F4203FFFF","046F4204FFFF","046F4205FFFF"},
        };
        item_6F42.setItemDialogStr(item_6F42_tip);

        item_6F43.setItemTitle(getStr(R.string.str_following_distance_warning));
        String[][] item_6F43_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F4300FFFF", "046F4301FFFF"},
        };
        item_6F43.setItemDialogStr(item_6F43_tip);

        item_6F44.setItemTitle(getStr(R.string.Active_braking));
        String[][] item_6F44_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F4400FFFF", "046F4401FFFF"},
        };
        item_6F44.setItemDialogStr(item_6F44_tip);

        item_6F45.setItemTitle(getStr(R.string.hw_gm_blind_warn_sys));
        String[][] item_6F45_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F4500FFFF", "046F4501FFFF"},
        };
        item_6F45.setItemDialogStr(item_6F45_tip);

        item_6F46.setItemTitle(getStr(R.string.AutomaticHighBeams));
        String[][] item_6F46_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F4600FFFF", "046F4601FFFF"},
        };
        item_6F46.setItemDialogStr(item_6F46_tip);

        item_6F47.setItemTitle(getStr(R.string.GMPersonalization));
        String[][] item_6F47_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F4700FFFF", "046F4701FFFF"},
        };
        item_6F47.setItemDialogStr(item_6F47_tip);

        item_6F48.setItemTitle(getStr(R.string.TractionControl));
        String[][] item_6F48_tip= {
                {getStr(R.string.Auto), getStr(R.string.str_experts)},
                {"046F4800FFFF", "046F4801FFFF"},
        };
        item_6F48.setItemDialogStr(item_6F48_tip);

        item_6F4A.setItemTitle("Multi-Sense:4Control");
        String[][] item_6F4A_tip= {
                {getStr(R.string.Sport), getStr(R.string.Comfort),getStr(R.string.Neutral)},
                {"046F4A00FFFF", "046F4A01FFFF", "046F4A02FFFF"},
        };
        item_6F4A.setItemDialogStr(item_6F4A_tip);

        item_6F4B.setItemTitle("Multi-Sense:Damping");
        String[][] item_6F4B_tip= {
                {getStr(R.string.Sport), getStr(R.string.Comfort),getStr(R.string.Neutral)},
                {"046F4B00FFFF", "046F4B01FFFF", "046F4B02FFFF"},
        };
        item_6F4B.setItemDialogStr(item_6F4B_tip);

        item_6F4C.setItemTitle(getStr(R.string.str_passenger_seat_massage));
        String[][] item_6F4C_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F4C00FFFF", "046F4C01FFFF"},
        };
        item_6F4C.setItemDialogStr(item_6F4C_tip);

        item_6F4D.setItemTitle(getStr(R.string.str_passenger_seat_mode));
        String[][] item_6F4D_tip= {
                {getStr(R.string.relaxing), getStr(R.string.lumbar),getStr(R.string.tonic)},
                {"046F4D00FFFF", "046F4D01FFFF", "046F4D02FFFF"},
        };
        item_6F4D.setItemDialogStr(item_6F4D_tip);

        item_6F4E.setItemTitle(getStr(R.string.str_passenger_seat_intensity));
        String[][] item_6F4E_tip= {
                {getStr(R.string.strength) + "1",getStr(R.string.strength) + "2",
                        getStr(R.string.strength) + "3", getStr(R.string.strength) + "4",
                        getStr(R.string.strength) + "5"},
                {"046F4E01FFFF", "046F4E02FFFF", "046F4E03FFFF","046F4E04FFFF","046F4E05FFFF"},
        };
        item_6F4E.setItemDialogStr(item_6F4E_tip);

        item_6F4F.setItemTitle(getStr(R.string.str_passenger_seat_speed));
        String[][] item_6F4F_tip= {
                {getStr(R.string.Speed) + "1",getStr(R.string.Speed) + "2",
                        getStr(R.string.Speed) + "3", getStr(R.string.Speed) + "4",
                        getStr(R.string.Speed) + "5"},
                {"046F4F01FFFF", "046F4F02FFFF", "046F4F03FFFF","046F4F04FFFF","046F4F05FFFF"},
        };
        item_6F4F.setItemDialogStr(item_6F4F_tip);

        item_6F50.setItemTitle(getStr(R.string.str_save_seat_position));
        String[][] item_6F50_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F5000FFFF", "046F5001FFFF"},
        };
        item_6F50.setItemDialogStr(item_6F50_tip);
        int saveValue = (Integer)mSharedPreferencesUtil.get("str_save_seat_position",0);
        item_6F50.setItemIndex(saveValue);


        item_6F51.setItemTitle(getStr(R.string.str_load_seat_position));
        String[][] item_6F51_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F5100FFFF", "046F5101FFFF"},
        };
        item_6F51.setItemDialogStr(item_6F51_tip);
        int loadValue = (Integer)mSharedPreferencesUtil.get("str_load_seat_position",0);
        item_6F50.setItemIndex(loadValue);

        item_6F52.setItemTitle(getStr(R.string.headup_system));
        String[][] item_6F52_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F5200FFFF", "046F5201FFFF"},
        };
        item_6F52.setItemDialogStr(item_6F52_tip);

        item_6F53.setItemTitle(getStr(R.string.str_head_up_auto_brightness));
        String[][] item_6F53_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F5300FFFF", "046F5301FFFF"},
        };
        item_6F53.setItemDialogStr(item_6F53_tip);

        item_6F54.setItemTitle(getStr(R.string.str_head_up_daytime_brightness));
        item_6F54.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_6F54.setShowValue("0");

        item_6F55.setItemTitle(getStr(R.string.str_head_up_night_brightness));
        item_6F55.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_6F55.setShowValue("0");

        item_6F56.setItemTitle(getStr(R.string.str_head_up_display_height));
        item_6F56.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_6F56.setShowValue("0");

        item_6F57.setItemTitle(getStr(R.string.str_front_parking_sensor));
        String[][] item_6F57_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F5700FFFF", "046F5701FFFF"},
        };
        item_6F57.setItemDialogStr(item_6F57_tip);

        item_6F58.setItemTitle(getStr(R.string.str_side_parking_sensor));
        String[][] item_6F58_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"046F5800FFFF", "046F5801FFFF"},
        };
        item_6F58.setItemDialogStr(item_6F58_tip);

        item_6F59.setItemTitle(getStr(R.string.Ion_generator));
        String[][] item_6F59_tip= {
                {getStr(R.string.hw_gm_close), getStr(R.string.Positive_ions),getStr(R.string.Anion)},
                {"046F5900FFFF", "046F5901FFFF", "046F5902FFFF"},
        };
        item_6F59.setItemDialogStr(item_6F59_tip);

        item_6F5A.setItemTitle(getStr(R.string.park_assist));
        String[][] item_6F5A_tip= {
                {getStr(R.string.Side_parking), getStr(R.string.Right_angle_parking), getStr(R.string.Oblique_parking)},
                {"046F5A00FFFF", "046F5A01FFFF", "046F5A02FFFF"},
        };
        item_6F5A.setItemDialogStr(item_6F5A_tip);

        item_6F5B.setItemTitle(getStr(R.string.str_original_control_type));
        String[][] item_6F5B_tip= {
                {getStr(R.string.carset_low), getStr(R.string.carset_mid), getStr(R.string.carset_high)},
                {"046F5B00FFFF", "046F5B01FFFF", "046F5B02FFFF"},
        };
        item_6F5B.setItemDialogStr(item_6F5B_tip);

        String[][] item_6F3B_tip = {
                {""},
                {"046F3B"}};
        item_6F3B.setShowValue("30");
        item_6F3B.setItemIndex(0);
        item_6F3B.setItemDialogObject(item_6F3B_tip);
        item_6F3B.setItemTitleRid(R.string.over_speed_setting);
        item_6F3B.setItemTitle(getStr(R.string.over_speed_setting));
        item_6F3B.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_6F3B.setItemIndexMax(220);
        item_6F3B.setItemIndexMin(30);
    }

    private void initSetting() {
        //初始化设置项的title和dialog
        initSettingItems();
        //根据车型add设置项
        settingList.clear();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_18DUSTER_OS ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Duster
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_LADA_23VESTA){
            settingList = addToSettingItem(settingList, itemClear);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_HIGH
            || is17Koleos()
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_L
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_M
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_H
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_L
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_M
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_H) {
            settingList = addToSettingItem(settingList, itemClear);
            settingList = addToSettingItem(settingList, item_atoms_lamp_color);
            settingList = addToSettingItem(settingList, item_user_AmbientLightIntensity);
            settingList = addToSettingItem(settingList, item_atmos_lamp_instrument_switch);
            settingList = addToSettingItem(settingList, item_atmos_lamp_front_switch);
            settingList = addToSettingItem(settingList, item_atmos_lamp_back_switch);
            settingList = addToSettingItem(settingList, item_atmos_lamp_switch);
            settingList = addToSettingItem(settingList, item_Multi_Sense);
            settingList = addToSettingItem(settingList, item_Multi_Sense_Display_Style);
            settingList = addToSettingItem(settingList, item_Multi_Sense_Steering);
            settingList = addToSettingItem(settingList, item_Multi_Sense_Powertrain);
            settingList = addToSettingItem(settingList, item_Multi_Sense_Climate);
            settingList = addToSettingItem(settingList, itemSeatMassage);
            settingList = addToSettingItem(settingList, itemSeatMassageMode);
            settingList = addToSettingItem(settingList, itemSeatMassageStrength);
            settingList = addToSettingItem(settingList, itemSeatMassageSpeed);
            settingList = addToSettingItem(settingList, item_tired_check);
            settingList = addToSettingItem(settingList, item_internal_welcome_voice);
            settingList = addToSettingItem(settingList, item_driving_automatic_door_lock);
            settingList = addToSettingItem(settingList, item_hands_free_key_function);
            settingList = addToSettingItem(settingList, item_cue_volume);
            settingList = addToSettingItem(settingList, item_external_welcome);
            settingList = addToSettingItem(settingList, item_automatic_interior_light);
            settingList = addToSettingItem(settingList, item_driving_style_tips);
            settingList = addToSettingItem(settingList, item_dashboard_brightness);
            settingList = addToSettingItem(settingList, item_tire_reset);
            settingList = addToSettingItem(settingList, item_parking_sound_type);
            settingList = addToSettingItem(settingList, item_parking_volume);
            settingList = addToSettingItem(settingList, item_rear_parking_sensor);
            settingList = addToSettingItem(settingList, item_rear_view_image_switch);
            settingList = addToSettingItem(settingList, item_factory_restore);
            settingList = addToSettingItem(settingList, item_Language);

            settingList = addToSettingItem(settingList, item_lane_keep_shaking);
            settingList = addToSettingItem(settingList, item_lane_keep_warning);
            settingList = addToSettingItem(settingList, item_drive_assist_active_brake);
            settingList = addToSettingItem(settingList, item_drive_assist_front_distance);
            settingList = addToSettingItem(settingList, item_turning_lamp_volume);
            settingList = addToSettingItem(settingList, item_keyless_unlock);
            settingList = addToSettingItem(settingList, item_enter_unlcok_exit_lock);
            settingList = addToSettingItem(settingList, item_mute_mode);
            settingList = addToSettingItem(settingList, item_leave_auto_lock);
            settingList = addToSettingItem(settingList, item_reverse_gear_rear_rainbrsh_on);
            settingList = addToSettingItem(settingList, item_front_auto_rainbrush);
            settingList = addToSettingItem(settingList, item_rainbrush_delay_stop);
            settingList = addToSettingItem(settingList, item_auto_fold_rear_mirror);
            settingList = addToSettingItem(settingList, item_auto_air_cycle);
            settingList = addToSettingItem(settingList, item_clear_cycle);

            settingList = addToSettingItem(settingList, item_6F40);
            settingList = addToSettingItem(settingList, item_6F41);
            settingList = addToSettingItem(settingList, item_6F42);
            settingList = addToSettingItem(settingList, item_6F43);
            settingList = addToSettingItem(settingList, item_6F44);
            settingList = addToSettingItem(settingList, item_6F45);
            settingList = addToSettingItem(settingList, item_6F46);
            settingList = addToSettingItem(settingList, item_6F47);
            settingList = addToSettingItem(settingList, item_6F48);
            settingList = addToSettingItem(settingList, item_6F4A);
            settingList = addToSettingItem(settingList, item_6F4B);
            settingList = addToSettingItem(settingList, item_6F4C);
            settingList = addToSettingItem(settingList, item_6F4D);
            settingList = addToSettingItem(settingList, item_6F4E);
            settingList = addToSettingItem(settingList, item_6F4F);
            settingList = addToSettingItem(settingList, item_6F50);
            settingList = addToSettingItem(settingList, item_6F51);
            settingList = addToSettingItem(settingList, item_6F52);
            settingList = addToSettingItem(settingList, item_6F53);
            settingList = addToSettingItem(settingList, item_6F54);
            settingList = addToSettingItem(settingList, item_6F55);
            settingList = addToSettingItem(settingList, item_6F56);
            settingList = addToSettingItem(settingList, item_6F57);
            settingList = addToSettingItem(settingList, item_6F58);
            settingList = addToSettingItem(settingList, item_6F59);
            settingList = addToSettingItem(settingList, item_6F5A);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_19Kolebin
        || isClio5()
        || is21Sandero()){
            settingList = addToSettingItem(settingList, itemClear);
            settingList = addToSettingItem(settingList, item_atoms_lamp_color);
            settingList = addToSettingItem(settingList, item_user_AmbientLightIntensity);
            settingList = addToSettingItem(settingList, item_atmos_lamp_instrument_switch);
            settingList = addToSettingItem(settingList, item_atmos_lamp_front_switch);
            settingList = addToSettingItem(settingList, item_atmos_lamp_back_switch);
            settingList = addToSettingItem(settingList, item_atmos_lamp_switch);
            settingList = addToSettingItem(settingList, item_Multi_Sense);
            settingList = addToSettingItem(settingList, item_Multi_Sense_Display_Style);
            settingList = addToSettingItem(settingList, item_Multi_Sense_Steering);
            settingList = addToSettingItem(settingList, item_Multi_Sense_Powertrain);
            settingList = addToSettingItem(settingList, item_Multi_Sense_Climate);
            settingList = addToSettingItem(settingList, item_internal_welcome_voice);
            settingList = addToSettingItem(settingList, item_driving_automatic_door_lock);
            settingList = addToSettingItem(settingList, item_cue_volume);
            settingList = addToSettingItem(settingList, item_external_welcome);
            settingList = addToSettingItem(settingList, item_automatic_interior_light);
            settingList = addToSettingItem(settingList, item_tire_reset);
            settingList = addToSettingItem(settingList, item_parking_sound_type);
            settingList = addToSettingItem(settingList, item_parking_volume);
            settingList = addToSettingItem(settingList, item_rear_parking_sensor);
            settingList = addToSettingItem(settingList, item_rear_view_image_switch);
            settingList = addToSettingItem(settingList, item_factory_restore);
            settingList = addToSettingItem(settingList, item_Language);
            //
            settingList = addToSettingItem(settingList, item_lane_keep_shaking);
            settingList = addToSettingItem(settingList, item_lane_keep_warning);
            settingList = addToSettingItem(settingList, item_drive_assist_active_brake);
            settingList = addToSettingItem(settingList, item_drive_assist_front_distance);
            settingList = addToSettingItem(settingList, item_turning_lamp_volume);
            settingList = addToSettingItem(settingList, item_keyless_unlock);
            settingList = addToSettingItem(settingList, item_enter_unlcok_exit_lock);
            settingList = addToSettingItem(settingList, item_mute_mode);
            settingList = addToSettingItem(settingList, item_leave_auto_lock);
            settingList = addToSettingItem(settingList, item_reverse_gear_rear_rainbrsh_on);
            settingList = addToSettingItem(settingList, item_front_auto_rainbrush);
            settingList = addToSettingItem(settingList, item_rainbrush_delay_stop);
            settingList = addToSettingItem(settingList, item_auto_fold_rear_mirror);
            settingList = addToSettingItem(settingList, item_auto_air_cycle);
            settingList = addToSettingItem(settingList, item_clear_cycle);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto){
            settingList = addToSettingItem(settingList, item_dashboard_brightness);
            settingList = addToSettingItem(settingList, item_factory_restore);
            settingList = addToSettingItem(settingList, item_auto_fold_rear_mirror);
            settingList = addToSettingItem(settingList, item_6F35);
            settingList = addToSettingItem(settingList, item_6F36);
            settingList = addToSettingItem(settingList, item_6F37);
            settingList = addToSettingItem(settingList, item_6F38);
            settingList = addToSettingItem(settingList, item_6F39);
            settingList = addToSettingItem(settingList, item_6F3A);
            settingList = addToSettingItem(settingList, item_6F3B);
            settingList = addToSettingItem(settingList, item_6F3C);
            settingList = addToSettingItem(settingList, item_6F3D);
            settingList = addToSettingItem(settingList, item_6F3E);
            settingList = addToSettingItem(settingList, item_6F3F);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23Duster
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_H
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_M
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_L){
            settingList = addToSettingItem(settingList, itemClear);
            settingList = addToSettingItem(settingList, item_Language);
            settingList = addToSettingItem(settingList, item_internal_welcome_voice);
            settingList = addToSettingItem(settingList, item_driving_automatic_door_lock);
            settingList = addToSettingItem(settingList, item_hands_free_key_function);
            settingList = addToSettingItem(settingList, item_rear_view_image_switch);
            settingList = addToSettingItem(settingList, item_enter_unlcok_exit_lock);
            settingList = addToSettingItem(settingList, item_mute_mode);
            settingList = addToSettingItem(settingList, item_leave_auto_lock);
        }

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_HIGH
        || is17Koleos()){
            settingList = addToSettingItem(settingList, item_air_panel);
        }
        if (!settingList.contains(itemClear)){
            settingList = addToSettingItem(settingList, itemClear);
        }
        settingList = addToSettingItem(settingList, item_parking_sound_switch);
        settingList = addToSettingItem(settingList, item_6F5B);

        settingList = addToSettingItem(settingList, item_reset_drive);
        settingList = addToSettingItem(settingList, item_reset_access);
        settingList = addToSettingItem(settingList, item_reset_rainbrush_lamp);
        settingList = addToSettingItem(settingList, item_reset_welcome);
        settingList = addToSettingItem(settingList, item_reset_multi_sense);

        //设置menu
        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    //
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

    private void readAirInfo(byte[] pData){
        air_obj.airPower(Util.getData(pData[2], 6));
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.rear(Util.getData(pData[2],4));//yhf

        air_obj.Sync(Util.getData(pData[2], 2));
        air_obj.AC(Util.getData(pData[2],0,1));

        if (Util.getData(pData[3], 4) == 0) {
            air_obj.cycleMode(2);//out
        } else if (Util.getData(pData[3], 4) == 1) {
            air_obj.cycleMode(1);//in
        }
        if (Util.getData(pData[3], 3) == 1) {
            air_obj.cycleMode(3);
        }

        air_obj.rearDisFog(Util.getData(pData[4], 5));
        air_obj.frontDisFog(Util.getData(pData[4],4));
        air_obj.setFast(Util.getData(pData[5],1));
        air_obj.setSoft(Util.getData(pData[5],0));
        air_obj.windMode(getWindMode(pData[6]));
        air_obj.setEcon(Util.getData(pData[5],3));

        if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto ){
            air_obj.windLevelMax(7);
        }else {
            air_obj.windLevelMax(8);
        }
        air_obj.windLevel(pData[7]);

        if(pData[8] == (byte)0xFE){
            air_obj.setLeftTemp("LOW");
        }else if(pData[8]== (byte)0xFF){
            air_obj.setLeftTemp("HIGH");
        }else{
            air_obj.setLeftTemp(String.format("%.1f",(0.5f*(pData[8]&0xFF))) + "℃");
        }

        if(pData[9] == (byte)0xFE){
            air_obj.setRightTemp("LOW");
        }else if(pData[9] == (byte)0xFF){
            air_obj.setRightTemp("HIGH");
        }else{
            air_obj.setRightTemp(String.format("%.1f",(0.5f*(pData[9]&0xFF))) + "℃");
        }

        if (CanApp.air_show) {
            mAirView.Refresh();
        }

        mCanbusData.outdoortemp = String.format("%.1f",(0.5f*(pData[13]&0xFF) - 40)) + "℃";
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private int getWindMode(int data){
        int result = 0;
        switch (data){
            case 0x01:
                result = MyContants.WM_AUTO;
                break;
            case 0x02:
                result = MyContants.WM_MAX_FRONT;
                break;
            case 0x03:
                result = MyContants.WM_DOWN;
                break;
            case 0x05:
                result = MyContants.WM_PARALLEL_DOWN;
                break;
            case 0x06:
                result = MyContants.WM_PARALLEL;
                break;
            case 0x0B:
                result = MyContants.WM_UP;
                break;
            case 0x0C:
                result = MyContants.WM_UP_DOWN;
                break;
            case 0x0D:
                result = MyContants.WM_UP_PARALLEL;
                break;
            case 0x0E:
                result = MyContants.WM_UP_PARALLEL_DOWN;
                break;
        }
        return result;
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte[] data = new byte[4];
        data[0] = 0x02;
        data[1] = (byte)0x3D;
        data[2] = 0x00;
        data[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2]=0x01;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2]=0x01;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_ac:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2]=0x02;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2]=0x02;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_fornt_heat:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2]=0x05;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2]=0x05;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_back_heat:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2]=0x06;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2]=0x06;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2]=0x07;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2]=0x07;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_fan_add:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2]=0x0B;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2]=0x0B;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x0C;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x0C;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_left_t_add:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x0D;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x0D;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x0E;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x0E;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_wind_mode:
            case R.id.air_set_mode_add:  //吹风模式正序
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x15;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x15;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_auto:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x04;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x04;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_sync:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x03;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x03;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x0F;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x0F;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x10;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x10;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_cycle_auto:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x3B;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x3B;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_soft:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x3C;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x3C;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_fast:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x3D;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x3D;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_wind_up:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x08;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x08;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_wind_palle:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x09;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x09;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_wind_down:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2] = 0x0A;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2] = 0x0A;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_mode_sub:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2]=0x16;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2]=0x16;
                    data[3]=0x01;
                }
                break;
            case R.id.air_set_rear_switch:
                if(event.getAction()==MotionEvent.ACTION_UP)
                {
                    data[2]=0x2E;
                    data[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN)
                {
                    data[2]=0x2E;
                    data[3]=0x01;
                }
                break;
        }

        if (event.getAction() == MotionEvent.ACTION_DOWN){
            data[3] = 0x01;
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN
            || event.getAction() == MotionEvent.ACTION_UP) {
            sendCmdToCan(data, data.length);
        }
        return super.callBackOnTouch(v, event);
    }

    private void readRadarInfo(byte[] pData){
        mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mRearRight = getRadarLevel(pData[5]);

        mRadarVedioView.mFrontLeft = getRadarLevel(pData[6]);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[7]);
        mRadarVedioView.mFrontMidRight = getRadarLevel(pData[8]);
        mRadarVedioView.mFrontRight = getRadarLevel(pData[9]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    private int getRadarLevel(int data){
        int result = 8;
        if (data == 4) {
            result = 7;
        } else if (data == 3) {
            result = 5;
        } else if (data == 2) {
            result = 3;
        } else if (data == 1) {
            result = 1;
        }
        return result;
    }


        //全景响应
        private  ImageButton imgv=null;
        private ScrollView layout_360_ctrl=null;
        class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

            @Override
            public void OnClick(View v, int value, boolean fromUser) {
                // TODO Auto-generated method stub
                switch (v.getId()) {
                    case R.id.camera_change:
                        break;
                    case R.id.backcar_button1:
                        sendStringCmd("02F21005");
                        break;
                    case R.id.backcar_button2:
                        sendStringCmd("02F21006");
                        break;
                    case R.id.backcar_button3:
                        sendStringCmd("02F21007");
                        break;
                    case R.id.backcar_button4:
                        sendStringCmd("02F21008");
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
                    case R.id.mute_switch:
                        break;
                    default:
                        break;
                }
                myHandler.removeMessages(DISMISS_ICON);
                myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
            }
        }

    private static final  int DIALOG_SHOW=1;
    private static final int DISMISS_ICON=2;
    @SuppressLint("HandlerLeak")
    Handler myHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch(msg.what) {
                case DIALOG_SHOW:
                    break;
                case DISMISS_ICON:
                    layout_360_ctrl = (ScrollView) mRadarVedioView.getLayout().findViewById(
                            R.id.layout_backcar_button);
                    layout_360_ctrl.setVisibility(View.GONE);
                    layout_360_ctrl = null;
                    imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
                            R.id.camera_change);
                    imgv.setVisibility(View.GONE);
                    ImageButton camera_close =
                            (ImageButton) mRadarVedioView.getLayout().findViewById(
                                    R.id.camera_close);
                    camera_close.setVisibility(View.GONE);
                    break;
            }
        }
    };

    @Override
    public void sendStringCmd(String str){
        byte [] cmdArr=null;
        cmdArr= ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr,cmdArr.length);
    }

    private int press_type=-1;
    private int release_type=-1;
    /**
     * @param pData
     * @param size
     */
    private void ReadPanelnfo(byte[] pData, int size) {
        release_type=1;
        if((pData[3] & 0xff) == 1){
            press_type=1;
            handlePannelPress(pData );
        }else if((pData[3] & 0xff) == 0){
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    public void handlePannelPress(byte[] pData) {
        if(mCurrentSWCKeyCode != 0
                ||mbSWCLongPress==true){
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (pData[2]&0xff) {
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x16://Select
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x17:
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x18:
            case 0x1A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x20:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x21://DEST
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x25: //REPEAT
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
                break;
            case 0x2B:
                mCurrentSWCKeyCode= OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x31://DARK
                Util.subBrightness();
                break;
            case 0x37:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x39://LIGHT
                Util.addBrightness();
                break;
            case 0x54://ROUTE 路线
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x45:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x46:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x5C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                break;
            case 0x62:
            case 0x63:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

    }

    private void ParseAirPanel(byte[] pData, int size){
        item_air_panel.setItemIndex(Util.getData(pData[2],0,7) - 1);
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[0]);
    }

    private void ReadSettingBrillianceInfo(byte[] pData, int size) {
        item_6F35.setItemIndex(Util.getData(pData[2],7));
        item_6F36.setItemIndex(Util.getData(pData[2],6));
        item_6F37.setItemIndex(Util.getData(pData[2],5));
        item_6F38.setItemIndex(Util.getData(pData[2],4));
        item_6F39.setItemIndex(Util.getData(pData[2],3));
        item_6F3A.setItemIndex(Util.getData(pData[2],2));
        item_6F3F.setItemIndex(Util.getData(pData[2],0));

        if(Util.getData(pData[2],1) == 0){
            int distance = (pData[4] * 256 + pData[5]);
            item_6F3C.setShowValue( distance + getStr(R.string.mileHour));
        }else {
            item_6F3C.setShowValue("0 " + getStr(R.string.mileHour) );
        }

        item_6F3B.setShowValue(Util.getData(pData[3],0,7)*5 + 30 + " " + getStr(R.string.mileHour));
        item_6F3D.setItemIndex(Util.getData(pData[6],7));
        item_6F3E.setItemIndex(Util.getData(pData[6],4,6));

        item_6F52.setItemIndex(Util.getData(pData[7],7));
        item_6F53.setItemIndex(Util.getData(pData[7],6));
        item_6F54.setShowValue(Util.getData(pData[7],0,4)*5 + "");
        item_6F55.setShowValue(Util.getData(pData[8],0,4)*5 + "");
        item_6F56.setShowValue(Util.getData(pData[9],0,7) + "");
        item_6F40.setItemIndex(Util.getData(pData[10],5));
        item_6F41.setItemIndex(Util.getData(pData[10],3,4));
        item_6F42.setItemIndex(Util.getData(pData[10],0,2) - 1);
        item_6F43.setItemIndex(Util.getData(pData[11],7));
        item_6F44.setItemIndex(Util.getData(pData[11],6));
        item_6F45.setItemIndex(Util.getData(pData[11],5));
        item_6F46.setItemIndex(Util.getData(pData[11],4));
        item_6F47.setItemIndex(Util.getData(pData[11],3));
        item_6F48.setItemIndex(Util.getData(pData[11],2));
        item_6F5A.setItemIndex(Util.getData(pData[11],0,1));
        item_6F5B.setItemIndex(Util.getData(pData[12],6,7));

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[0]);
    }

    private void ReadSettingInfo(byte[] pData, int size) {
        item_atoms_lamp_color.setItemIndex(Util.getData(pData[2],5,7));
        item_user_AmbientLightIntensity.setShowValue(Util.getData(pData[2],0,4)*5 +"");
        item_atmos_lamp_instrument_switch.setItemIndex(Util.getData(pData[3],7));
        item_atmos_lamp_front_switch.setItemIndex(Util.getData(pData[3],6));
        item_atmos_lamp_back_switch.setItemIndex(Util.getData(pData[3],5));
        item_atmos_lamp_switch.setItemIndex(Util.getData(pData[3],4));
        item_Multi_Sense.setItemIndex(Util.getData(pData[4],5,7));
        item_Multi_Sense_Display_Style.setItemIndex(Util.getData(pData[4],3,4));
        item_Multi_Sense_Steering.setItemIndex(Util.getData(pData[4],0,2));

        if (Util.getData(pData[5],5,7) == 2){
            item_Multi_Sense_Powertrain.setItemIndex(1);
        }else if (Util.getData(pData[5],5,7) == 3){
            item_Multi_Sense_Powertrain.setItemIndex(2);
        }else {
            item_Multi_Sense_Powertrain.setItemIndex(0);
        }

        if (Util.getData(pData[5],2,4) == 3){
            item_Multi_Sense_Climate.setItemIndex(1);
        }else {
            item_Multi_Sense_Climate.setItemIndex(0);
        }

        itemSeatMassage.setItemIndex(Util.getData(pData[7],7));
        itemSeatMassageMode.setItemIndex(Util.getData(pData[6],6,7));
        itemSeatMassageStrength.setItemIndex(Util.getData(pData[6],3,5)-1);
        itemSeatMassageSpeed.setItemIndex(Util.getData(pData[6],0,2)-1);
        item_tired_check.setItemIndex(Util.getData(pData[8],7));
        item_internal_welcome_voice.setItemIndex(Util.getData(pData[8],6));
        item_driving_automatic_door_lock.setItemIndex(Util.getData(pData[8],5));
        item_hands_free_key_function.setItemIndex(Util.getData(pData[8],4));
        item_cue_volume.setItemIndex(Util.getData(pData[8],2,3));
        item_external_welcome.setItemIndex(Util.getData(pData[8],1));
        item_automatic_interior_light.setItemIndex(Util.getData(pData[8],0));
        item_driving_style_tips.setItemIndex(Util.getData(pData[9],7));

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto){
            item_dashboard_brightness.setShowValue(Util.getData(pData[9],0,4)*1+"");
        }else {
            item_dashboard_brightness.setShowValue(Util.getData(pData[9],0,4)*5+"");
        }
        item_parking_sound_switch.setItemIndex(Util.getData(pData[10],7));
        item_parking_sound_type.setItemIndex(Util.getData(pData[10],5,6));
        item_parking_volume.setShowValue(Util.getData(pData[10],0,4)+"");
        item_rear_parking_sensor.setItemIndex(Util.getData(pData[11],7));
        item_rear_view_image_switch.setItemIndex(Util.getData(pData[11],6));

        item_lane_keep_shaking.setItemIndex(Util.getData(pData[11],4,5));
        item_lane_keep_warning.setItemIndex(Util.getData(pData[11],2,3));
        item_drive_assist_active_brake.setItemIndex(Util.getData(pData[11],1));
        item_drive_assist_front_distance.setItemIndex(Util.getData(pData[11],0));

        item_turning_lamp_volume.setItemIndex(Util.getData(pData[12],6,7));
        item_keyless_unlock.setItemIndex(Util.getData(pData[12],5));
        item_enter_unlcok_exit_lock.setItemIndex(Util.getData(pData[12],4));
        item_mute_mode.setItemIndex(Util.getData(pData[12],3));
        item_leave_auto_lock.setItemIndex(Util.getData(pData[12],2));
        item_reverse_gear_rear_rainbrsh_on.setItemIndex(Util.getData(pData[12],1));
        item_front_auto_rainbrush.setItemIndex(Util.getData(pData[12],0));

        item_rainbrush_delay_stop.setItemIndex(Util.getData(pData[13],7));
        item_auto_fold_rear_mirror.setItemIndex(Util.getData(pData[13],6));
        item_auto_air_cycle.setItemIndex(Util.getData(pData[13],5));
        item_clear_cycle.setItemIndex(Util.getData(pData[13],4));

        item_6F4A.setItemIndex(Util.getData(pData[3],0,2));
        item_6F4B.setItemIndex(Util.getData(pData[5],0,2));
        item_6F4C.setItemIndex(Util.getData(pData[7],6));
        item_6F4E.setItemIndex(Util.getData(pData[7],3,5)-1);
        item_6F4F.setItemIndex(Util.getData(pData[7],0,2)-1);
        item_6F4D.setItemIndex(Util.getData(pData[9],5,6));
        item_6F57.setItemIndex(Util.getData(pData[13],3));
        item_6F58.setItemIndex(Util.getData(pData[13],2));
        item_6F59.setItemIndex(Util.getData(pData[13],0,1));

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[0]);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        int showValue = 0;
        byte[] cmdArr = new byte[6];
        cmdArr[0] = 0x04;
        cmdArr[1] = 0x6F;
        cmdArr[4] = 0x00;
        cmdArr[5] = 0x00;
        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.AmbientLightIntensity))) {
            showValue = Integer.parseInt(item_user_AmbientLightIntensity.getShowValue());
            showValue = showValue - 5;
            if (showValue <= 0) {
                showValue = 0;
            }
            cmdArr[2] = 0x02;
            cmdArr[3] = (byte) (showValue / 5);
            item_user_AmbientLightIntensity.setShowValue(showValue+"");
        }else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.dashboard_brightness))) {
            showValue = Integer.parseInt(item_dashboard_brightness.getShowValue());

            if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto ){
                showValue = showValue - 1;
                if (showValue <= 0) {
                    showValue = 0;
                }
                cmdArr[2] = 0x18;
                cmdArr[3] = (byte) (showValue / 1);
            }else {
                showValue = showValue - 5;
                if (showValue <= 0) {
                    showValue = 0;
                }
                cmdArr[2] = 0x18;
                cmdArr[3] = (byte) (showValue / 5);
            }
            item_dashboard_brightness.setShowValue(showValue+"");
        }else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.parking_volume))) {
            showValue = Integer.parseInt(item_parking_volume.getShowValue());
            showValue = showValue - 1;
            if (showValue <= 0) {
                showValue = 0;
            }
            cmdArr[2] = 0x1C;
            cmdArr[3] = (byte) showValue ;
            item_parking_volume.setShowValue(showValue+"");
        }else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.over_speed_setting))) {
            showValue = Integer.parseInt(item_6F3B.getShowValue());
            showValue = showValue - 5;
            if (showValue <= 30) {
                showValue = 30;
            }
            cmdArr[2] = 0x3B;
            cmdArr[3] = (byte) showValue ;
            item_6F3B.setShowValue(showValue+"");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_head_up_daytime_brightness))){
            showValue = Integer.parseInt(item_6F54.getShowValue());
            showValue = showValue - 5;
            if (showValue <= 0 ) {
                showValue = 0;
            }
            cmdArr[2] = 0x54;
            cmdArr[3] = (byte)((byte) showValue/5) ;
            item_6F54.setShowValue(showValue+"");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_head_up_night_brightness))){
            showValue = Integer.parseInt(item_6F55.getShowValue());
            showValue = showValue - 5;
            if (showValue <= 0 ) {
                showValue = 0;
            }
            cmdArr[2] = 0x55;
            cmdArr[3] = (byte) ((byte) showValue/5);
            item_6F55.setShowValue(showValue+"");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_head_up_display_height))){
            showValue = Integer.parseInt(item_6F56.getShowValue());
            showValue = showValue - 1;
            if (showValue < 0 ) {
                showValue = 0;
            }
            cmdArr[2] = 0x56;
            cmdArr[3] = (byte) showValue ;
            item_6F55.setShowValue(showValue+"");
        }
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        int showValue = 0;
        byte[] cmdArr = new byte[6];
        cmdArr[0] = 0x04;
        cmdArr[1] = 0x6F;
        cmdArr[4] = 0x00;
        cmdArr[5] = 0x00;
        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.AmbientLightIntensity))) {
            showValue = Integer.parseInt(item_user_AmbientLightIntensity.getShowValue());
            showValue = showValue + 5;
            if (showValue >= 100) {
                showValue = 100;
            }
            cmdArr[2] = 0x02;
            cmdArr[3] = (byte) (showValue / 5);
            item_user_AmbientLightIntensity.setShowValue(showValue+"");
        }else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.dashboard_brightness))) {
            showValue = Integer.parseInt(item_dashboard_brightness.getShowValue());
            if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto ){
                showValue = showValue + 1;
                if (showValue >= 15) {
                    showValue = 15;
                }
                cmdArr[2] = 0x18;
                cmdArr[3] = (byte) (showValue / 1);
            }else {
                showValue = showValue + 5;
                if (showValue >= 100) {
                    showValue = 100;
                }
                cmdArr[2] = 0x18;
                cmdArr[3] = (byte) (showValue / 5);
            }
            item_dashboard_brightness.setShowValue(showValue+"");
        }else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.parking_volume))) {
            showValue = Integer.parseInt(item_parking_volume.getShowValue());
            showValue = showValue + 1;
            if (showValue >= 31) {
                showValue = 31;
            }
            cmdArr[2] = 0x1C;
            cmdArr[3] = (byte) showValue ;
            item_parking_volume.setShowValue(showValue+"");
        }else if (iSettingItem.getItemTitle().equals(
                getStr(R.string.over_speed_setting))) {
            showValue = Integer.parseInt(item_6F3B.getShowValue());
            showValue = showValue + 5;
            if (showValue >= 220 ) {
                showValue = 220;
            }
            cmdArr[2] = 0x3B;
            cmdArr[3] = (byte) showValue ;
            item_6F3B.setShowValue(showValue+"");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_head_up_daytime_brightness))){
            showValue = Integer.parseInt(item_6F54.getShowValue());
            showValue = showValue + 5;
            if (showValue >= 100 ) {
                showValue = 100;
            }
            cmdArr[2] = 0x54;
            cmdArr[3] = (byte) ((byte) showValue/5) ;
            item_6F54.setShowValue(showValue+"");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_head_up_night_brightness))){
            showValue = Integer.parseInt(item_6F55.getShowValue());
            showValue = showValue + 5;
            if (showValue >= 100 ) {
                showValue = 100;
            }
            cmdArr[2] = 0x55;
            cmdArr[3] = (byte)((byte) showValue/5) ;
            item_6F55.setShowValue(showValue+"");
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_head_up_display_height))){
            showValue = Integer.parseInt(item_6F56.getShowValue());
            showValue = showValue + 1;
            if (showValue >= 50 ) {
                showValue = 50;
            }
            cmdArr[2] = 0x56;
            cmdArr[3] = (byte) showValue ;
            item_6F55.setShowValue(showValue+"");
        }

        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if(iSettingItem.getItemTitle().equals(getStr(R.string.CarLanguage))) {
            item_Language.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_save_seat_position))){
            iSettingItem.setItemIndex(which);
            mSharedPreferencesUtil.put("str_save_seat_position", which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_load_seat_position))){
            iSettingItem.setItemIndex(which);
            mSharedPreferencesUtil.put("str_load_seat_position", which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        }
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BENZ_19SMART
                || isClio5()
                || is21Sandero()
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_M
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_M
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_HIGH){
            byte[] pData = new byte[15];
            pData[0] = (byte) 0x0D;		//length
            pData[1] = (byte)0xE1;		//comId
            switch (curMode) {
                case AppMode.TUNER:
                    RadioInfo();
                    return;
                case AppMode.MUSIC:
                case AppMode.VIDEO://usb
                    pData[2] = 0x0D;
                    break;
                case AppMode.BTA2DP:	//蓝牙音频
                    pData[2] = (byte) 0x85;
                    break;
                case AppMode.BTHFP:
                    break;
                case CanDataBaseDecorder.POWER_OFF:
                    pData[2] = 0x00;
                    break;
                default:
                    return;
            }
            for(int i=3; i<15; i++){
                pData[i] = 0;
            }
            sendCmdToCan(pData, pData.length);
        }
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BENZ_19SMART
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane2
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_19Kolebin
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_HIGH
                || isClio5()
                || is21Sandero()){
            byte[] pData = new byte[29];
            pData[0] = (byte) 0x1B;
            pData[1] = (byte) 0xCD;
            if (type == 3) {
                if (BTinfo.state == 0) {
                    pData[2] = (byte) 0x06;
                } else {
                    pData[2] = (byte) 0x00;
                }
            }
            if (type == 4 || type == 6) {
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                    pData[2] = 0x02;
                } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    pData[2] = 0x01;
                } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                    pData[2] = 0x04;
                } else {
                    pData[2] = 0x00;
                }
            }
            pData[3] = 0x00;
            pData[4] = 0x00;
            String tempString = null;
            if (BTinfo.mBTCALLNumber != null && BTinfo.mBTCALLNumber.length() > 0) {
                tempString = BTinfo.mBTCALLNumber;
            }
            try {
                byte[] temArray;
                int len = tempString.getBytes("UTF-16BE").length;
                if (len > 0 && len < 24) {
                    temArray = new byte[len];
                    try {
                        temArray = tempString.getBytes("UTF-16BE");
                    } catch (UnsupportedEncodingException e) {
                        // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                    System.arraycopy(temArray, 0, pData, 5, len);
                }
            } catch (Exception e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
            sendCmdToCan(pData, pData.length);
        }
    }

    /**
     * @param pData
     * @param size
     */
    private void Read360Info(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mCanbusData.setStatus_360(pData[5]);
        if (mCanbusData.getStatus_360() == 0) {
            handle360Video(false);
        } else if (mCanbusData.getStatus_360() == 1) {
            handle360Video(true);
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
            Util.goToFragment(mServiceContext,
                    Fragment_AirSetMondeo.class.getName());
        }
    }

    /**
     * 判断是否是Clio5
     */
    private boolean isClio5(){
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_CILO5_L
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_CILO5_M
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_CILO5_H){
            return true;
        }
        return false;
    }

    /**
     * 判断是否是21Sandero
     */
    public boolean is21Sandero(){
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_L
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_M
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_H){
            return true;
        }
        return false;
    }

    /**
     * 判断是否是17科雷傲
     */
    public boolean is17Koleos(){
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_L
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_M
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_H){
            return true;
        }
        return false;
    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BENZ_19SMART){
            sendTimeInfo();
        }
    }

    private void sendTimeInfo(){
        String strTimeFormat = android.provider.Settings.System.getString(mServiceContext.getContentResolver(),android.provider.Settings.System.TIME_12_24);
        Calendar mCalendar = Calendar.getInstance();
        int year = mCalendar.get(Calendar.YEAR) - 2000;
        int month = mCalendar.get(Calendar.MONTH)+1;
        int day = mCalendar.get(Calendar.DAY_OF_MONTH);
        int hour = mCalendar.get(Calendar.HOUR_OF_DAY);
        if(strTimeFormat != null && strTimeFormat.equals("12")) {
            if (hour > 12) {
                hour %= 12;
            }
        }
        int minute = mCalendar.get(Calendar.MINUTE);
        byte[] data = new byte[12];
        data[0] = (byte) 0x0A;
        data[1] = (byte) 0xCB;
        data[2] = (byte) 0x00;
        data[3] = (byte) hour;
        data[4] = (byte) minute;
        data[5] = (byte) 0x00;
        data[6] = (byte) 0x00;
        if(strTimeFormat != null && strTimeFormat.equals("12")) {
            data[7] = 0;
        }else{
            data[7] = 1;
        }
        data[8] = (byte) year;
        data[9] = (byte) month;
        data[10] = (byte) day;
        data[11] = 0x01;//YYYY-MM-DD
        if(mCalendar.get(Calendar.SECOND)%30 == 0){
            sendCmdToCan(data,data.length);
        }
    }

    private boolean isSOS = false; //判断是不是SOS状态
    private final String ACTION_VOLUMD_CHANGE_AUTO = "android.intent.action.VolumdChangeAuto";
    private final String AUTO_KEY_VOLUMD_CHANGE_INDEX = "autokey.VolumdChangeIndex";
    private void readVolume(byte[] pData, int size) {


        if (Util.getData(pData[2],7) == 1) {
            isSOS = true;
            if(!isMute) {
                PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
            }
        } else {
            isSOS = false;
            if(isMute){
                int index = size;
                AudioManager mAudioManager = (AudioManager) mServiceContext.getSystemService(Context.AUDIO_SERVICE);
                mAudioManager.setStreamVolume(AudioManager.STREAM_MUSIC, index, 0);
                mServiceContext.sendBroadcast(new Intent(ACTION_VOLUMD_CHANGE_AUTO).putExtra(AUTO_KEY_VOLUMD_CHANGE_INDEX, index));
            }
        }
    }
}
