/**
 *
 */
package com.hcn.autocan.hiworld.peugeot;

import static android.carsource.McuConstant.K_BAND;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.hiworld.warn.IWarnItem;
import com.hcn.autocan.hiworld.warn.WarnFragment;
import com.hcn.autocan.hiworld.warn.WarnItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CD_Item_Bar;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.virtual_button.VirtualButtonData;
import com.hcn.autocan.ui.virtual_button.VirtualButtonFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * @author lhr
 *2018-09-04
 */
public class HW_PeugeotDecoder extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "Peugeot->";
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private CanBusDataHW_Peugeot mCanbusData;
    private FrontRadarWindow mFrontRadarView = null;
    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_warn, R.string.main_canwarn},
            {R.drawable.can_car_pc, R.string.hw_bk_carpc},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_speed, R.string.hw_bk_speed_set},
            { R.drawable.can_onstar, R.string.muti_media_buttons },};

    int[][] Menu_11C008 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_warn, R.string.main_canwarn},
            {R.drawable.can_car_pc, R.string.hw_bk_carpc},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_speed, R.string.hw_bk_speed_set},
            {R.drawable.can_eq, R.string.main_caneq},
    };

    int[][] Menu_Partner = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_warn, R.string.main_canwarn},
            {R.drawable.can_car_pc, R.string.hw_bk_carpc},
            {R.drawable.can_speed, R.string.hw_bk_speed_set},
            { R.drawable.can_onstar, R.string.muti_media_buttons },
            {R.drawable.can_air, R.string.main_carAir},
    };

    int[][] Menu_DS6 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_car_pc, R.string.hw_bk_carpc},
            {R.drawable.can_speed, R.string.hw_bk_speed_set},
            { R.drawable.can_onstar, R.string.muti_media_buttons },
    };

    int[][] Menu_cd = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_warn, R.string.main_canwarn},
            {R.drawable.can_car_pc, R.string.hw_bk_carpc},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_speed, R.string.hw_bk_speed_set},
            { R.drawable.can_cd, R.string.main_carcd },
            { R.drawable.can_onstar, R.string.muti_media_buttons },
    };

    int[][] Menu_voice = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_warn, R.string.main_canwarn},
            {R.drawable.can_car_pc, R.string.hw_bk_carpc},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_speed, R.string.hw_bk_speed_set},
            {R.drawable.can_eq, R.string.main_caneq},
            { R.drawable.can_onstar, R.string.muti_media_buttons },
    };
    int[] AIR_INVISIBLE_ID = {
//			R.id.air_set_air_off_on,
//			R.id.air_set_fornt_heat,
//			R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_WindIntensity,
            R.id.air_set_wind_mode_right,
            R.id.air_set_rear_switch
    };

    /**
     * @param mContext
     */
    public HW_PeugeotDecoder(Context mContext) {
        super(mContext);
        air_obj = new AIR();

        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_206 ){
            mRadarVedioView.SetRadarDisplay(2, true);
        }else {
            mRadarVedioView.SetRadarDisplay(0, true);
        }
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanBusDataHW_Peugeot();
        }

        if(CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_PEUGEOT_11_308CC
                && CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_PEUGEOT_09C4
                && CanApp.getCanBusType() != AutoCanBusType.eCBT_HW_PEUGEOT_19_301){
            InitSettingOne();
            InitSettingTwo();
            initSportSetting();
        }

        InitLanguageSetting();
        InitUnitInfo();
        initCdData();
        initVirtualButton();
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        byte[] carTypeData = new byte[4];
        carTypeData[0] = 0x02;
        carTypeData[1] = 0x24;
        carTypeData[2] = 0x00;
        carTypeData[3] = 0x00;
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_SJ) {
            carTypeData[2] = 0x01;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_C4) {
            carTypeData[2] = 0x02;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_C4L) {
            carTypeData[2] = 0x03;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_C5) {
            carTypeData[2] = 0x04;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_2013C5) {
            carTypeData[2] = 0x05;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_307) {
            carTypeData[2] = 0x06;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_308) {
            carTypeData[2] = 0x07;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_408) {
            carTypeData[2] = 0x08;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_L) {
            carTypeData[2] = 0x09;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H) {
            carTypeData[2] = 0x0A;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_3008_DISMANTLE) {
            carTypeData[2] = 0x0B;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_L) {
            carTypeData[2] = 0x0C;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_L) {
            carTypeData[2] = 0x0D;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_2008) {
            carTypeData[2] = 0x0E;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS4_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS4_L) {
            carTypeData[2] = 0x0F;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_2014_408) {
            carTypeData[2] = 0x10;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_3008_REMAIN) {
            carTypeData[2] = 0x11;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_301) {
            carTypeData[2] = 0x12;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_C3XR) {
            carTypeData[2] = 0x13;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_174008 || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_21_5008_HeighLevel) {
            carTypeData[2] = 0x14;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
            carTypeData[2] = 0x15;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
            carTypeData[2] = 0x16;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_19_301){
            carTypeData[2] = 0x17;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_19_RIFTER_H){
            carTypeData[2] = 0x18;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_19_RIFTER_L){
            carTypeData[2] = 0x19;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_20C5) {
            carTypeData[2] = 0x20;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_11_308CC){
            carTypeData[2] = 0x21;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16407) {
            carTypeData[2] = 0x22;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_23Combo) {
            carTypeData[2] = 0x23;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_23Aircross) {
            carTypeData[2] = 0x24;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_09C4) {
            carTypeData[2] = 0x25;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_22_3008){
            carTypeData[2] = 0x26;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_09Partner
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_09Partner_P){
            carTypeData[2] = 0x27;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_17Belingo||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_07Jumpy){
            carTypeData[2] = 0x28;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_208){
            carTypeData[2] = 0x29;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16ST){
            carTypeData[2] = 0x30;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_11RCZ){
            carTypeData[2] = 0x31;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_12C3){
            carTypeData[2] = 0x2A;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_18Tepee){
            carTypeData[2] = 0x2C;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16_Traveller){
            carTypeData[2] = 0x2D;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_19Berlingo){
            carTypeData[2] = 0x2E;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16Jumpy){
            carTypeData[2] = 0x2F;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_206||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_00Jumpy
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_06Xsara){
            carTypeData[2] = 0x40;
        }
        sendCmdToCan(carTypeData, 4);
    }

    private byte[] carinfoArr = null;
    private byte[] pannelArr = null;
    private byte[] airArr = null;
    private byte[] knobArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[1]) {
            case 0x11:
                if (!Util.checkDiff(pData, carinfoArr, pData[0], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x12:
                ReadDoorInfo(pData, size);
                break;
            case 0x13:
            case 0x14:
            case 0x15:
                ReadCarPcInfo(pData, size);
                break;
            case 0x21:
                if (!Util.checkDiff(pData, pannelArr, pData[0], 2)) {
                    return false;
                }
                release_type = 2;
                if ((pData[3] & 0xff) == 1) {
                    panelClick(pData[2] & 0xFF);
                    press_type = 2;
                } else {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                pannelArr = pData;
                break;
            case 0x22:
                if (!Util.checkDiff(pData, knobArr, pData[0], 2)) {
                    return false;
                }
                ReadKnob(pData, size);
                knobArr = pData;
                break;

            case 0x31:
                if (!Util.checkDiff(pData, airArr, pData[0], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x41:
                ReadRadarInfo(pData, size);
                break;
            case 0x42:
                ReadWarnInfo(pData, size);
                break;
            case 0x71:
            case 0x76:
                ReadSettingOne(pData, size);
                break;
            case 0x72:
            case 0x79:
            case (byte) 0x93:
                ReadSettingTwo(pData, size);
                break;
            case (byte) 0x85:
                ReadSportSetting(pData, size);
                break;
            case (byte) 0x81:
            case (byte) 0x82:
                ReadSpeedInfo(pData, size);
                break;
            case (byte) 0x94:
                //ReadLanguage(pData, size);
                break;
            case (byte) 0x97:
                readCDInfo(pData);
                break;
            case (byte) 0xF0:
                updateVersionInfo(mCanbusData, pData, size);
                break;
            case (byte) 0xC1:
                ReadUnitInfo(pData, size);
                break;
        }
        return false;
    }

    //原车CD
    private CD_Data mCD_data;
    @Override
    public CD_Data getCdData() {
        return mCD_data;
    }

    private void initCdData(){
        mCD_data=new CD_Data();
        mCD_data.setItem_status(new CD_Item());
        mCD_data.getItem_status().setVisible(true);

        mCD_data.setItem_tv_current_time(new CD_Item());
        mCD_data.getItem_tv_current_time().setVisible(true);

        mCD_data.setItem_tv_total_time(new CD_Item());
        mCD_data.getItem_tv_total_time().setVisible(true);

        mCD_data.setItem_progressbar_time(new CD_Item_Bar());
        mCD_data.getItem_progressbar_time().setVisible(true);

        mCD_data.setItem_other_msg(new CD_Item());
        mCD_data.getItem_other_msg().setVisible(true);

        mCD_data.setItem_tv_id3_index_msg(new CD_Item());
        mCD_data.getItem_tv_id3_index_msg().setVisible(true);

        mCD_data.setItem_btn_play(new CD_Item());
        mCD_data.getItem_btn_play().setVisible(true);
        mCD_data.getItem_btn_play().setText("Disc1");

        mCD_data.setItem_btn_pause(new CD_Item());
        mCD_data.getItem_btn_pause().setVisible(true);
        mCD_data.getItem_btn_pause().setText("Disc2");

        mCD_data.setItem_btn_pre(new CD_Item());
        mCD_data.getItem_btn_pre().setVisible(true);
        mCD_data.getItem_btn_pre().setText("Disc3");

        mCD_data.setItem_btn_next(new CD_Item());
        mCD_data.getItem_btn_next().setVisible(true);
        mCD_data.getItem_btn_next().setText("Disc4");

        mCD_data.setItem_btn_seek_up(new CD_Item());
        mCD_data.getItem_btn_seek_up().setVisible(true);
        mCD_data.getItem_btn_seek_up().setText("Disc5");

        mCD_data.setItem_btn_seek_down(new CD_Item());
        mCD_data.getItem_btn_seek_down().setVisible(true);
        mCD_data.getItem_btn_seek_down().setText("Disc6");

    }

    private void readCDInfo(byte[] pData){
        StringBuilder sb = new StringBuilder();
        sb.append(getStr(R.string.current_1)+" CD: ");
        switch(Util.getData(pData[2],0,3)) {
            case 0x01:
                sb.append("Disk 1");
                break;
            case 0x02:
                sb.append("Disk 2");
                break;
            case 0x03:
                sb.append("Disk 3");
                break;
            case 0x04:
                sb.append("Disk 4");
                break;
            case 0x05:
                sb.append("Disk 5");
                break;
            case 0x06:
                sb.append("Disk 6");
                break;
            case 0x0F:
                sb.append("Single CD");
                break;
        }
        //Disk number
        mCD_data.getItem_status().setText(sb.toString());

        //Disc1
        if(Util.getData(pData[3],0) == 1) {
            mCD_data.getItem_btn_play().setBackground(R.drawable.radio_preset_p);
        }else if(Util.getData(pData[3],0) == 0) {
            mCD_data.getItem_btn_play().setBackground(R.drawable.radio_preset_n);
        }

        if(Util.getData(pData[4],0) == 1) {
            mCD_data.getItem_btn_play().setText("Disc1 Rom");
        }else if(Util.getData(pData[4],0) == 0) {
            mCD_data.getItem_btn_play().setText("Disc1 CD");
        }

        //Disc2
        if(Util.getData(pData[3],1) == 1) {
            mCD_data.getItem_btn_pause().setBackground(R.drawable.radio_preset_p);
        }else if(Util.getData(pData[3],1) == 0) {
            mCD_data.getItem_btn_pause().setBackground(R.drawable.radio_preset_n);
        }
        if(Util.getData(pData[4],1) == 1) {
            mCD_data.getItem_btn_pause().setText("Disc2 Rom");
        }else if(Util.getData(pData[4],1) == 0) {
            mCD_data.getItem_btn_pause().setText("Disc2 CD");
        }

        //Disc3
        if(Util.getData(pData[3],2) == 1) {
            mCD_data.getItem_btn_pre().setBackground(R.drawable.radio_preset_p);
        }else if(Util.getData(pData[3],2) == 0) {
            mCD_data.getItem_btn_pre().setBackground(R.drawable.radio_preset_n);
        }
        if(Util.getData(pData[4],2) == 1) {
            mCD_data.getItem_btn_pre().setText("Disc3 Rom");
        }else if(Util.getData(pData[4],2) == 0) {
            mCD_data.getItem_btn_pre().setText("Disc3 CD");
        }
        //Disc4
        if(Util.getData(pData[3],3) == 1) {
            mCD_data.getItem_btn_next().setBackground(R.drawable.radio_preset_p);
        }else if(Util.getData(pData[3],3) == 0) {
            mCD_data.getItem_btn_next().setBackground(R.drawable.radio_preset_n);
        }
        if(Util.getData(pData[4],3) == 1) {
            mCD_data.getItem_btn_next().setText("Disc4 Rom");
        }else if(Util.getData(pData[4],3) == 0) {
            mCD_data.getItem_btn_next().setText("Disc4 CD");
        }

        //Disc5
        if(Util.getData(pData[3],4) == 1) {
            mCD_data.getItem_btn_seek_up().setBackground(R.drawable.radio_preset_p);
        }else if(Util.getData(pData[3],4) == 0) {
            mCD_data.getItem_btn_seek_up().setBackground(R.drawable.radio_preset_n);
        }
        if(Util.getData(pData[4],4) == 1) {
            mCD_data.getItem_btn_seek_up().setText("Disc5 Rom");
        }else if(Util.getData(pData[4],4) == 0) {
            mCD_data.getItem_btn_seek_up().setText("Disc5 CD");
        }

        //Disc6
        if(Util.getData(pData[3],5) == 1) {
            mCD_data.getItem_btn_seek_down().setBackground(R.drawable.radio_preset_p);
        }else if(Util.getData(pData[3],5) == 0) {
            mCD_data.getItem_btn_seek_down().setBackground(R.drawable.radio_preset_n);
        }

        if(Util.getData(pData[4],5) == 1) {
            mCD_data.getItem_btn_seek_down().setText("Disc6 Rom");
        }else if(Util.getData(pData[4],5) == 0) {
            mCD_data.getItem_btn_seek_down().setText("Disc6 CD");
        }

        StringBuilder sb1 = new StringBuilder();
        sb1.append( getStr(R.string.bnr_mazda_current_total_song)+(Util.get1byteToShort(pData[5])+Util.get1byteToShort(pData[6]))+
                "/"+(Util.get1byteToShort(pData[11])+Util.get1byteToShort(pData[12])));
        sb1.append("\n Changer Status :");
        switch(pData[10]) {
            case 0x00:
                sb1.append("reading TOC");
                break;
            case 0x01:
                sb1.append("Pause");
                break;
            case 0x02:
                sb1.append("Play");
                break;
            case 0x03:
                sb1.append("Fast");
                break;
            case 0x04:
                sb1.append("User search");
                break;
            case 0x05:
                sb1.append("Internal search");
                break;
            case 0x06:
                sb1.append("Stop");
                break;
            case 0x07:
                sb1.append("Rom read");
                break;
            case 0x08:
                sb1.append("Rom search");
                break;
            case 0x09:
                sb1.append("Retrieving");
                break;
            case 0x0A:
                sb1.append("Disc changing(User)");
                break;
            case 0x0B:
                sb1.append("Disc changing(Internal)");
                break;
            case 0x0C:
                sb1.append("Eject");
                break;
            case 0x0D:
                sb1.append("Load");
                break;
            case 0x0E:
                sb1.append("Disc Error");
                break;
            case (byte) 0xFF:
                sb1.append(getStr(R.string.hw_toyota_sub_invalid));
                break;
        }

        mCD_data.getItem_tv_id3_index_msg().setText(sb1.toString());

        int hour = 0;
        int min = Util.get1byteToShort(pData[7]);
        int second = Util.get1byteToShort(pData[8]);
        if(min > 60){
            hour = min / 60;
            min = min % 60;
        }

         if(second > 60){
             int min_add = second / 60;
             min = min_add + min;
             second = second % 60;
         }
        mCD_data.getItem_tv_current_time().setText(hour+":"+min+":"+second);
        mCD_data.getItem_tv_total_time().setText("-/-");

        StringBuilder sb3 = new StringBuilder();
        sb3.append(getStr(R.string.play_mode));
        if(Util.getData(pData[9],7) == 1){
            sb3.append("\nScan ON");
            item_0x7B0E.setItemIndex(1);
        }else{
            sb3.append("\nScan OFF");
            item_0x7B0E.setItemIndex(0);
        }

        if(Util.getData(pData[9],6) == 1){
            sb3.append(" \nDisc Scan  ON");
        }else{
            sb3.append(" \nDisc Scan  OFF");
        }
        if(Util.getData(pData[9],5) == 1){
            sb3.append(" \nRepeat  ON");
        }else{
            sb3.append(" \nRepeat  OFF");
        }
        if(Util.getData(pData[9],4) == 1){
            sb3.append(" \nDisc Repeat  ON");
        }else{
            sb3.append(" \nDisc Repeat  OFF");
        }
        if(Util.getData(pData[9],3) == 1){
            sb3.append(" \nRandom  ON");
            item_0x7B0F.setItemIndex(1);
        }else{
            sb3.append(" \nRandom  OFF");
            item_0x7B0F.setItemIndex(0);
        }
        if(Util.getData(pData[9],2) == 1){
            sb3.append(" \nDisc Random  ON");
        }else{
            sb3.append(" \nDisc Random  OFF");
        }
        //播放模式
        mCD_data.getItem_other_msg().setText(sb3.toString());

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);

        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, 0);
    }

    /**
     * @param pData
     * @param size
     */
    int old_knob = 0;

    private void ReadKnob(byte[] pData, int size) {
        // TODO Auto-generated method stub

        switch (pData[2]) {
            case 1:
                if (pData[3] - old_knob > 0) {
                    old_knob = Math.abs(pData[3] - old_knob);
                    goToOffset(old_knob, OpandoraKeyIndex.KEY_VOL_ADD);
                } else if (pData[3] - old_knob < 0) {
                    old_knob = Math.abs(pData[3] - old_knob);
                    goToOffset(old_knob, OpandoraKeyIndex.KEY_VOL_DEC);
                }

                break;
            case 2:
            case 3:
            case 4:
            case 5:
                //正旋
                if (pData[3] - old_knob > 0) {
                    old_knob = Math.abs(pData[3] - old_knob);
                    goToOffset(old_knob, OpandoraKeyIndex.KEY_SMART_CCW);
                } else if (pData[3] - old_knob < 0) {
                    old_knob = Math.abs(pData[3] - old_knob);
                    goToOffset(old_knob, OpandoraKeyIndex.KEY_SMART_CW);
                }
                break;

        }
        old_knob = pData[3];
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadUnitInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (Util.getData(pData[2], 5, 5) == 1) {
            item_temp_unit.setVisible(true);

        } else {
            item_temp_unit.setVisible(false);
            temp_unit = 1;
        }
        if (Util.getData(pData[2], 3, 3) == 1) {
            item_oil_unit.setVisible(true);
        } else {
            item_oil_unit.setVisible(false);
        }

        if (Util.getData(pData[3], 5, 5) == 1) {
            item_temp_unit.setItemIndex(1);
            temp_unit = 1;
        } else {
            item_temp_unit.setItemIndex(0);
            temp_unit = 0;
        }

        item_oil_unit.setItemIndex(Util.getData(pData[3], 1, 2));
        mCanbusData.setOil_unit(Util.getData(pData[3], 1, 2));
        InitUnitInfo();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    ISettingItem item_temp_unit;
    ISettingItem item_oil_unit;

    ArrayList<ISettingItem> settingListUnit;
    IMenuItem menuUnit;

    private void InitUnitInfo() {
        if (allMenu == null) {
            allMenu = new ArrayList<IMenuItem>();
        }
        if (item_temp_unit == null) {
            item_temp_unit = new SettingItem();
            item_oil_unit = new SettingItem();
            settingListUnit = new ArrayList<ISettingItem>();
            menuUnit = new MenuItem();
        }


        String[][] temp_unit =
                {{getStr(R.string.hw_bk_temp_u_f), getStr(R.string.hw_bk_temp_u_c)}
                        , {"02CA0302", "02CA0301"}};
        String[][] oil_unit =
                {{getStr(R.string.hw_bk_oil_100km), getStr(R.string.hw_bk_oil_u_km), getStr(R.string.hw_bk_oil_u_mpg)}
                        , {"02CA0501", "02CA0502", "02CA0503"}};

        item_temp_unit.setItemTitle(getStr(R.string.hw_bk_temp_u));
        item_temp_unit.setItemDialogStr(temp_unit);

        item_oil_unit.setItemTitle(getStr(R.string.hw_bk_oil_u));
        item_oil_unit.setItemDialogStr(oil_unit);

        settingListUnit.clear();
        settingListUnit = addToSettingItem(settingListUnit, item_temp_unit);
        settingListUnit = addToSettingItem(settingListUnit, item_oil_unit);

        menuUnit.setMenuTitle(getStr(R.string.hw_bk_unit));
        menuUnit.setSettingItem(settingListUnit);
        allMenu = addToMenu(allMenu, menuUnit);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadLanguage(byte[] pData, int size) {

        InitLanguageSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    ISettingItem item_language;
    String[][] language =
            {{getStr(R.string.hw_gm_private_lang_eng), getStr(R.string.hw_gm_private_lang_ch),getStr(R.string.German),getStr(R.string.Italian),
                getStr(R.string.French),getStr(R.string.Swedish),getStr(R.string.Spanish),getStr(R.string.Dutch),
                getStr(R.string.Portuguese),getStr(R.string.japanese),getStr(R.string.Norwegian),getStr(R.string.finnish),
                getStr(R.string.danish),getStr(R.string.greek),getStr(R.string.str_arabic),getStr(R.string.Turkish),
                getStr(R.string.Russian),getStr(R.string.romanian),getStr(R.string.ykpaihcbka),getStr(R.string.polski),
                getStr(R.string.magyar),getStr(R.string.cesky),getStr(R.string.srpski),getStr(R.string.portugues_do_brasil),
                getStr(R.string.viet),getStr(R.string.hrvatski),getStr(R.string.bulgarian),getStr(R.string.eesti),}
                    , {"029A0101", "029A0102","029A0103","029A0104","029A0105",
                    "029A0106", "029A0107","029A0108","029A0109","029A010A",
                    "029A010B", "029A010C","029A010D","029A010E","029A010F",
                    "029A0110", "029A0112","029A0114","029A0116","029A0117",
                    "029A011A", "029A0119","029A011C","029A011D","029A011E",
                    "029A011F", "029A0120","029A0121"}};
    ArrayList<ISettingItem> settingListLan;
    IMenuItem menuLanguage;

    private void InitLanguageSetting() {
        if (allMenu == null) {
            allMenu = new ArrayList<IMenuItem>();
        }
        if (item_language == null) {
            item_language = new SettingItem();
            settingListLan = new ArrayList<ISettingItem>();
            menuLanguage = new MenuItem();
        }

        item_language.setItemTitle(getStr(R.string.hw_gm_private_language));
        item_language.setItemDialogStr(language);

        settingListLan.clear();
        settingListLan = addToSettingItem(settingListLan, item_language);

        menuLanguage.setMenuTitle(getStr(R.string.hw_gm_private_language));
        menuLanguage.setSettingItem(settingListLan);
        allMenu = addToMenu(allMenu, menuLanguage);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSportSetting(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if( item_sport != null ){
            item_sport.setVisible(Util.getData(pData[2], 7, 7) == 1 ? true : false);
        }
        if (Util.getData(pData[3], 7, 7) == 1) {
            sport[0][0] = getStr(R.string.hw_gm_open);
        } else {
            sport[0][0] = getStr(R.string.hw_gm_close);
        }

        initSportSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    ISettingItem item_sport;
    String[][] sport = {{getStr(R.string.hw_gm_close)}, {"028C01FF"}};
    ArrayList<ISettingItem> settingListSport;
    IMenuItem menuSport;

    public void initSportSetting() {
        if (allMenu == null) {
            allMenu = new ArrayList<IMenuItem>();
        }
        if (item_sport == null) {
            item_sport = new SettingItem();
            settingListSport = new ArrayList<ISettingItem>();
            menuSport = new MenuItem();
        }

        item_sport.setItemTitle(getStr(R.string.hw_bk_engi_set));
        item_sport.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
        item_sport.setItemDialogStr(sport);

        settingListSport.clear();
        settingListSport = addToSettingItem(settingListSport, item_sport);

        menuSport.setMenuTitle(getStr(R.string.hw_bk_sport));
        menuSport.setSettingItem(settingListSport);
        allMenu = addToMenu(allMenu, menuSport);

    }

    public int findIndex(ArrayList<ISpeedItem> speedList, String title) {
        if (speedList == null) {
            return -1;
        }
        if (speedList.size() == 0) {
            return -1;
        }

        for (int index = 0; index < speedList.size(); index++) {
            if (speedList.get(index).getTitle().equals(title)) {
                return index;
            }
        }
        return -1;
    }


    /**
     * @param pData
     * @param size
     */
    ArrayList<ISpeedItem> speedList = null;
    ISpeedItem speedItem = null;

    private void ReadSpeedInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (speedList == null) {
            speedList = new ArrayList<ISpeedItem>();
        }

        if (speedItem == null) {
            speedItem = new SpeedItem();
        }


        if (pData[1] == (byte) 0x81) {
            if (Util.getData(pData[11], 7, 7) == 1) {
                mCanbusData.setMem_start(Util.getData(pData[2], 7, 7) == 1 ? true : false);
            }
            addItem2(mCanbusData.getMemSpeedTitle()[0], Util.get1byteToShort(pData[3])
                    , Util.getData(pData[2], 6, 6) == 1 ? true : false
                    , Util.getData(pData[11], 6, 6));
            addItem2(mCanbusData.getMemSpeedTitle()[1], Util.get1byteToShort(pData[4])
                    , Util.getData(pData[2], 5, 5) == 1 ? true : false
                    , Util.getData(pData[11], 5, 5));
            addItem2(mCanbusData.getMemSpeedTitle()[2], Util.get1byteToShort(pData[5])
                    , Util.getData(pData[2], 4, 4) == 1 ? true : false
                    , Util.getData(pData[11], 4, 4));
            addItem2(mCanbusData.getMemSpeedTitle()[3], Util.get1byteToShort(pData[6])
                    , Util.getData(pData[2], 3, 3) == 1 ? true : false
                    , Util.getData(pData[11], 3, 3));
            addItem2(mCanbusData.getMemSpeedTitle()[4], Util.get1byteToShort(pData[7])
                    , Util.getData(pData[2], 2, 2) == 1 ? true : false
                    , Util.getData(pData[11], 2, 2));
            addItem2(mCanbusData.getMemSpeedTitle()[5], Util.get1byteToShort(pData[8])
                    , Util.getData(pData[2], 1, 1) == 1 ? true : false
                    , Util.getData(pData[11], 1, 1));
        }

        if (pData[1] == (byte) 0x82) {
            if (Util.getData(pData[11], 7, 7) == 1) {
                mCanbusData.setCru_start(Util.getData(pData[2], 7, 7) == 1 ? true : false);
            }
            addItem2(mCanbusData.getCruSpeedTitle()[0], Util.get1byteToShort(pData[3])
                    , Util.getData(pData[2], 6, 6) == 1 ? true : false
                    , Util.getData(pData[11], 6, 6));
            addItem2(mCanbusData.getCruSpeedTitle()[1], Util.get1byteToShort(pData[4])
                    , Util.getData(pData[2], 5, 5) == 1 ? true : false
                    , Util.getData(pData[11], 5, 5));
            addItem2(mCanbusData.getCruSpeedTitle()[2], Util.get1byteToShort(pData[5])
                    , Util.getData(pData[2], 4, 4) == 1 ? true : false
                    , Util.getData(pData[11], 4, 4));
            addItem2(mCanbusData.getCruSpeedTitle()[3], Util.get1byteToShort(pData[6])
                    , Util.getData(pData[2], 3, 3) == 1 ? true : false
                    , Util.getData(pData[11], 3, 3));
            addItem2(mCanbusData.getCruSpeedTitle()[4], Util.get1byteToShort(pData[7])
                    , Util.getData(pData[2], 2, 2) == 1 ? true : false
                    , Util.getData(pData[11], 2, 2));
            addItem2(mCanbusData.getCruSpeedTitle()[5], Util.get1byteToShort(pData[8])
                    , Util.getData(pData[2], 1, 1) == 1 ? true : false
                    , Util.getData(pData[11], 1, 1));
        }
        speedItem = null;
        mCanbusData.setSpeedList(speedList);
        mCanbusData.setRefreshType(CanBaseData.CanSpeedType);
        NotifyUI(mCanbusData, pData[1]);
    }

    public void addItem(String title, int value, boolean check) {
        int index = findIndex(speedList, title);
        if (index != -1) {
            speedList.get(index).setTitle(title);
            speedList.get(index).setValue(Util.get1byteToShort(value));
            speedList.get(index).setChecked(check);
        } else {
            speedItem = new SpeedItem();
            speedItem.setTitle(title);
            speedItem.setValue(Util.get1byteToShort(value));
            speedItem.setChecked(check);
            speedList = addToSpeedList(speedList, speedItem);
            speedItem = null;
        }

    }

    public void addItem2(String title, int value, boolean check, int vaild) {
        int index = findIndex(speedList, title);
        if (index != -1) {
            speedList.get(index).setTitle(title);
            if (vaild == 1) {
                speedList.get(index).setValue(Util.get1byteToShort(value));
            }
            speedList.get(index).setChecked(check);
        } else {
            speedItem = new SpeedItem();
            speedItem.setTitle(title);
            if (vaild == 1) {
                speedItem.setValue(Util.get1byteToShort(value));
            }
            speedItem.setChecked(check);
            speedList = addToSpeedList(speedList, speedItem);
            speedItem = null;
        }

    }

    /**
     * @param pData
     * @param size
     */
    private void ReadCarPcInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (pData[1] == 0x13) {
            mCanbusData.setInstant_oil_value(Util.get2byteToInt(pData[2], pData[3]) * 0.1f);
            mCanbusData.setConti_mile_value(Util.get2byteToInt(pData[4], pData[5]));
        } else if (pData[1] == 0x14) {
            mCanbusData.setAvg_oil_value_two(Util.get2byteToInt(pData[2], pData[3]) * 0.1f);
            mCanbusData.setAvg_speed_value_two(Util.get1byteToShort(pData[5]));
            mCanbusData.setSum_mile_value_two(Util.get2byteToInt(pData[6], pData[7]));
        } else if (pData[1] == 0x15) {
            mCanbusData.setAvg_oil_value_three(Util.get2byteToInt(pData[2], pData[3]) * 0.1f);
            mCanbusData.setAvg_speed_value_three(Util.get1byteToShort(pData[5]));
            mCanbusData.setSum_mile_value_three(Util.get2byteToInt(pData[6], pData[7]));
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarPC);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    ArrayList<IWarnItem> warnList = null;
    IWarnItem warnItem = null;

    private void ReadWarnInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (warnList == null) {
            warnList = new ArrayList<IWarnItem>();
        }

        if (warnItem == null) {
            warnItem = new WarnItem();
        }

        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0000) {
            warnItem.setTitle(getStr(R.string.hw_bk_diagnose_nomal));
            warnList = addToWarnList(warnList, warnItem);
        }

        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0001) {
            warnItem.setTitle(getStr(R.string.hw_bk_engi_temp_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0003) {
            warnItem.setTitle(getStr(R.string.hw_bk_cold_lequild));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0004) {
            warnItem.setTitle(getStr(R.string.hw_bk_engi_oil));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0005) {
            warnItem.setTitle(getStr(R.string.hw_bk_engi_oil_tp_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0008) {
            warnItem.setTitle(getStr(R.string.hw_bk_brake_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x000a) {
            warnItem.setTitle(getStr(R.string.hw_bk_can_not_ctrl));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x000b) {
            warnItem.setTitle(getStr(R.string.hw_bk_door_engi_win_unclose));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x000d) {
            warnItem.setTitle(getStr(R.string.hw_bk_tpms_break));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x000f) {
            warnItem.setTitle(getStr(R.string.hw_bk_atom_filter_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0011) {
            warnItem.setTitle(getStr(R.string.hw_bk_hang_err_90));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0012) {
            warnItem.setTitle(getStr(R.string.hw_bk_hang_sys_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0013) {
            warnItem.setTitle(getStr(R.string.hw_bk_assist_turn_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0014) {
            warnItem.setTitle(getStr(R.string.hw_bk_10km));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0061) {
            warnItem.setTitle(getStr(R.string.hw_bk_park_set));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0062) {
            warnItem.setTitle(getStr(R.string.hw_bk_park_release));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0064) {
            warnItem.setTitle(getStr(R.string.hw_bk_brake_ctrl_err_auto_active));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0067) {
            warnItem.setTitle(getStr(R.string.hw_bk_brake_diss));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0068) {
            warnItem.setTitle(getStr(R.string.hw_bk_brake_slice_wear));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0069) {
            warnItem.setTitle(getStr(R.string.hw_bk_tail_lost_lmt_speed));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x006a) {
            warnItem.setTitle(getStr(R.string.hw_bk_ABS_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x006b) {
            warnItem.setTitle(getStr(R.string.hw_bk_ESP_ASR_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x006c) {
            warnItem.setTitle(getStr(R.string.hw_bk_hang_sys_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0063) {
            warnItem.setTitle(getStr(R.string.hw_bk_gear_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x006d) {
            warnItem.setTitle(getStr(R.string.hw_bk_assist_turn_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x006f) {
            warnItem.setTitle(getStr(R.string.hw_bk_navi_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0081) {
            warnItem.setTitle(getStr(R.string.hw_bk_atom_filter_add_less));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0083) {
            warnItem.setTitle(getStr(R.string.hw_bk_elec_defend_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0088) {
            warnItem.setTitle(getStr(R.string.hw_bk_park_assist_sys_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0089) {
            warnItem.setTitle(getStr(R.string.hw_bk_park_lot_mesu_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x008a) {
            warnItem.setTitle(getStr(R.string.hw_bk_battery_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x008d) {
            warnItem.setTitle(getStr(R.string.hw_bk_tmps_low));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x009a) {
            warnItem.setTitle(getStr(R.string.hw_bk_near_lamp_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x009b) {
            warnItem.setTitle(getStr(R.string.hw_bk_far_lamp_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x009c) {
            warnItem.setTitle(getStr(R.string.hw_bk_brake_lamp_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x009d) {
            warnItem.setTitle(getStr(R.string.hw_bk_fog_lamp_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x009e) {
            warnItem.setTitle(getStr(R.string.hw_bk_turn_lamp_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x009f) {
            warnItem.setTitle(getStr(R.string.hw_bk_backcar_lamp_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00a0) {
            warnItem.setTitle(getStr(R.string.hw_bk_loc_lamp_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00d7) {
            warnItem.setTitle(getStr(R.string.hw_bk_p_gear));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00d8) {
            warnItem.setTitle(getStr(R.string.hw_bk_care_ice));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00d9) {
            warnItem.setTitle(getStr(R.string.hw_bk_care_hand_brake));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00de) {
            warnItem.setTitle(getStr(R.string.hw_bk_door_engi_win_unclose));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00df) {
            warnItem.setTitle(getStr(R.string.hw_bk_wind_win_lequid_low));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00e0) {
            warnItem.setTitle(getStr(R.string.hw_bk_oil_low));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00e1) {
            warnItem.setTitle(getStr(R.string.hw_bk_oil_cut));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00e3) {
            warnItem.setTitle(getStr(R.string.hw_bk_remote_low_battery));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00e5) {
            warnItem.setTitle(getStr(R.string.hw_bk_tpms_lost_monitor));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00e7) {
            warnItem.setTitle(getStr(R.string.hw_bk_high_speed_tire_suit));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00e8) {
            warnItem.setTitle(getStr(R.string.hw_bk_tire_less));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00f0) {
            warnItem.setTitle(getStr(R.string.hw_bk_checking));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00f1) {
            warnItem.setTitle(getStr(R.string.hw_bk_checked_finish));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00f7) {
            warnItem.setTitle(getStr(R.string.hw_bk_left_r_belt_not_fasten));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00f8) {
            warnItem.setTitle(getStr(R.string.hw_bk_rear_mid_belt_not_fasten));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x00f9) {
            warnItem.setTitle(getStr(R.string.hw_bk_right_r_belt_not_fasten));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x012f) {
            warnItem.setTitle(getStr(R.string.hw_bk_auto_wiper_start));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0130) {
            warnItem.setTitle(getStr(R.string.hw_bk_auto_wiper_stop));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0131) {
            warnItem.setTitle(getStr(R.string.hw_bk_big_lamp_auto_start));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0132) {
            warnItem.setTitle(getStr(R.string.hw_bk_big_lamp_auto_stop));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0133) {
            warnItem.setTitle(getStr(R.string.hw_bk_door_auto_lock_start));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0134) {
            warnItem.setTitle(getStr(R.string.hw_bk_door_auto_lock_stop));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x01fa) {
            warnItem.setTitle(getStr(R.string.hw_bk_unopen_hard));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x01fb) {
            warnItem.setTitle(getStr(R.string.hw_bk_hard_ctrl_f));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x01fc) {
            warnItem.setTitle(getStr(R.string.hw_bk_stop_hard_ctrl));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x01fd) {
            warnItem.setTitle(getStr(R.string.hw_bk_ctrl_hard_fail));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x01fe) {
            warnItem.setTitle(getStr(R.string.hw_bk_hard_fold_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x01ff) {
            warnItem.setTitle(getStr(R.string.hw_bk_rear_wind_unclosed));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0200) {
            warnItem.setTitle(getStr(R.string.hw_bk_top_ctrl_fail));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0202) {
            warnItem.setTitle(getStr(R.string.hw_bk_defend_slip_err));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0203) {
            warnItem.setTitle(getStr(R.string.hw_bk_drive_m_standard));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0204) {
            warnItem.setTitle(getStr(R.string.hw_bk_drive_m_earth));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0205) {
            warnItem.setTitle(getStr(R.string.hw_bk_drive_m_snod));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0206) {
            warnItem.setTitle(getStr(R.string.hw_bk_drive_m_sand));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x0209) {
            warnItem.setTitle(getStr(R.string.hw_bk_EPS_stop));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x020a) {
            warnItem.setTitle(getStr(R.string.hw_bk_dist_mes_err_low));
            warnList = addToWarnList(warnList, warnItem);
        }
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x020b) {
            warnItem.setTitle(getStr(R.string.hw_bk_dist_mes_err_init));
            warnList = addToWarnList(warnList, warnItem);
        }
        warnItem = null;
        if (Util.get2byteToInt(pData[2], pData[3]) == 0x7fff) {
            warnList = null;
        }
        mCanbusData.setWarnList(warnList);
        mCanbusData.setRefreshType(CanBaseData.CanWanrType);
        NotifyUI(mCanbusData, pData[1]);

    }

    public ArrayList<ISpeedItem> addToSpeedList(ArrayList<ISpeedItem> speedList, ISpeedItem menu) {
        //元素不为空，且一级菜单为空，则直接添加
        if (speedList.size() == 0) {
            speedList.add(menu);
            return speedList;
        }

//菜单已经存在，则不添加。
        for (int i = 0; i < speedList.size(); i++) {
            if (speedList.get(i).getTitle().equals(menu.getTitle())) {
                return speedList;
            }
        }
        //有元素才添加
        Log.i(TAG, "add item " + menu.getTitle());
        speedList.add(menu);
        return speedList;
    }

    public ArrayList<IWarnItem> addToWarnList(ArrayList<IWarnItem> warnList, IWarnItem menu) {

        //元素不为空，且一级菜单为空，则直接添加
        if (warnList.size() == 0) {
            warnList.add(menu);
            return warnList;
        }

//菜单已经存在，则不添加。
        for (int i = 0; i < warnList.size(); i++) {
            if (warnList.get(i).getTitle().equals(menu.getTitle())) {
                //Log.i(TAG, "lhr menu is exist "+menu.getMenuTitle());
                return warnList;
            }
        }
        //有元素才添加
        warnList.add(menu);
        return warnList;
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingTwo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (pData[1] == 0x72) {
            if (Util.getData(pData[2], 7, 7) == 1) {
                item_only_pkg_unlock.setVisible(true);
            } else {
                item_only_pkg_unlock.setVisible(false);
            }

            if (Util.getData(pData[2], 6, 6) == 1) {
                item_follow_turn_light.setVisible(true);
            } else {
                item_follow_turn_light.setVisible(false);
            }
            if (Util.getData(pData[2], 5, 5) == 1) {
                item_change_assist.setVisible(true);
            } else {
                item_change_assist.setVisible(false);
            }

            if (Util.getData(pData[2], 4, 4) == 1) {
                item_welcome.setVisible(true);
            } else {
                item_welcome.setVisible(false);
            }
            if (Util.getData(pData[2], 3, 3) == 1) {
                item_road_keep_assist.setVisible(true);
            } else {
                item_road_keep_assist.setVisible(false);
            }
            if (Util.getData(pData[2], 2, 2) == 1) {
                item_tired_check.setVisible(true);
            } else {
                item_tired_check.setVisible(false);
            }
            if (Util.getData(pData[2], 1, 1) == 1) {
                item_limit_speed.setVisible(true);
            } else {
                item_limit_speed.setVisible(false);
            }
            if (Util.getData(pData[2], 0, 0) == 1) {
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_20C5) {
                    item_theme_color_c5.setVisible(true);
                } else {
                    item_theme_color.setVisible(true);
                }
            } else {
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_20C5) {
                    item_theme_color_c5.setVisible(false);
                } else {
                    item_theme_color.setVisible(false);
                }
            }
            if (Util.getData(pData[3], 7, 7) == 1) {
                item_atmosphere.setVisible(true);
            } else {
                item_atmosphere.setVisible(false);
            }
            if (Util.getData(pData[3], 6, 6) == 1) {
                item_ion_purifier.setVisible(true);
            } else {
                item_ion_purifier.setVisible(false);
            }
            if (Util.getData(pData[3], 5, 5) == 1) {
                item_drive_mode.setVisible(true);
            } else {
                item_drive_mode.setVisible(false);
            }
            if (Util.getData(pData[3], 4, 4) == 1) {
                item_aroma_type.setVisible(true);
            } else {
                item_aroma_type.setVisible(false);
            }
            if (Util.getData(pData[3], 3, 3) == 1) {
                item_screen_light.setVisible(true);
            } else {
                item_screen_light.setVisible(false);
            }
            if (Util.getData(pData[3], 2, 2) == 1) {
                item_ele_rear_cover.setVisible(true);
            } else {
                item_ele_rear_cover.setVisible(false);
            }
            if (Util.getData(pData[3], 1, 1) == 1) {
                item_auto_open_cover.setVisible(true);
            } else {
                item_auto_open_cover.setVisible(false);
            }

            if (Util.getData(pData[3], 0, 0) == 1) {
                item_0x720100.setVisible(true);
            } else {
                item_0x720100.setVisible(false);
            }

            if (Util.getData(pData[4], 7, 7) == 1) {
                item_0x720207.setVisible(true);
            } else {
                item_0x720207.setVisible(false);
            }

            item_7D18.setVisible(Util.getData(pData[4],6) == 1);
            item_7D19.setVisible(Util.getData(pData[4],5) == 1);
            item_7D1A.setVisible(Util.getData(pData[4],4) == 1);
            item_7D1B.setVisible(Util.getData(pData[4],3) == 1);
            item_7D1C.setVisible(Util.getData(pData[4],2) == 1);
            item_7D1D.setVisible(Util.getData(pData[4],1) == 1);
            item_7D1E.setVisible(Util.getData(pData[4],0) == 1);
            item_7D1F.setVisible(Util.getData(pData[5],7) == 1);
            item_7D20.setVisible(Util.getData(pData[5],6) == 1);
            item_7D21.setVisible(Util.getData(pData[5],5) == 1);
            item_7D22.setVisible(Util.getData(pData[5],4) == 1);
            item_7D23.setVisible(Util.getData(pData[5],3) == 1);
            item_7D24.setVisible(Util.getData(pData[5],2) == 1);
            item_7D25.setVisible(Util.getData(pData[5],1) == 1);
            item_7D26.setVisible(Util.getData(pData[5],0) == 1);
            item_7D27.setVisible(Util.getData(pData[6],7) == 1);
        } else if (pData[1] == 0x79) {

            item_only_pkg_unlock.setItemIndex(Util.getData(pData[2], 7, 7));
            item_follow_turn_light.setItemIndex(Util.getData(pData[2], 6, 6));
            item_change_assist.setItemIndex(Util.getData(pData[2], 5, 5));
            item_welcome.setItemIndex(Util.getData(pData[2], 4, 4));
            item_road_keep_assist.setItemIndex(Util.getData(pData[2], 3, 3));
            item_tired_check.setItemIndex(Util.getData(pData[2], 2, 2));
            item_limit_speed.setItemIndex(Util.getData(pData[2], 1, 1));
            item_theme_color.setItemIndex(Util.getData(pData[2], 0, 0));
            item_theme_color_c5.setItemIndex(Util.getData(pData[5], 6, 7));

            item_atmosphere.setItemIndex(Util.getData(pData[3], 6, 7));
            item_drive_mode.setItemIndex(Util.getData(pData[3], 5, 5));
            item_ion_purifier.setItemIndex(Util.getData(pData[3], 3, 4));
            item_aroma_type.setItemIndex(Util.getData(pData[3], 1, 2));

            item_aroma_level.setItemIndex(Util.getData(pData[4], 6, 7));
            item_screen_light.setItemIndex(Util.getData(pData[4], 2, 5));
            item_ele_rear_cover.setItemIndex(Util.getData(pData[4], 1));
            item_auto_open_cover.setItemIndex(Util.getData(pData[4], 0));
            item_0x720100.setItemIndex(Util.getData(pData[5], 5));
            item_0x720207.setItemIndex(Util.getData(pData[5], 4));
            item_7D18.setItemIndex(Util.getData(pData[5],3));
            item_7D19.setItemIndex(Util.getData(pData[5],2));
            item_7D1A.setItemIndex(Util.getData(pData[5],1));
            item_7D1B.setItemIndex(Util.getData(pData[5],0));

            item_7D1D.setItemIndex(Util.getData(pData[6],3,5) - 1);
            item_7D1E.setItemIndex(Util.getData(pData[6],0,2) - 1);
            if (Util.getData(pData[6],7)==1) {
                Util.goToFragment(mServiceContext, HW_SettingFragmet.class.getName());
            }
            if (Util.getData(pData[6],6)==1) {
                Util.goToFragment(mServiceContext, HW_SettingFragmet.class.getName());
            }
            item_7D1F.setItemIndex(Util.getData(pData[7],6,7));
            item_7D20.setItemIndex(Util.getData(pData[7],4,5));
            item_7D21.setItemIndex(Util.getData(pData[7],2,3));
            item_7D22.setItemIndex(Util.getData(pData[7],1));
            item_7D23.setItemIndex(Util.getData(pData[7],0));

            item_7D24.setItemIndex(Util.getData(pData[8],1));
            item_7D25.setItemIndex(Util.getData(pData[8],0));
            item_7D26.setItemIndex(Util.getData(pData[8],3));
            item_7D27.setItemIndex(Util.getData(pData[8],4));
        } else if (pData[1] == (byte) 0x93) {

            Log.i("hkh", "Util.getData(pData[2], 7) :"+Util.getData(pData[2], 7));
            item_0x930007.setItemIndex(Util.getData(pData[2], 7));
            item_0x930006.setItemIndex(Util.getData(pData[2], 6));
            item_0x930005.setItemIndex(Util.getData(pData[2], 5));
            item_0x930100.setItemIndex(Util.get1byteToShort(pData[3])-1);
            if(Util.get1byteToShort(pData[4]) == 0x00){
                item_0x930200.setShowValue(getStr(R.string.str_mute));
            }else if(Util.get1byteToShort(pData[4]) == 0xff){
                item_0x930200.setShowValue(getStr(R.string.str_largest_volume));
            }else{
                item_0x930200.setShowValue(""+Util.get1byteToShort(pData[4]));
            }
        }
        InitSettingTwo();
//		 item_init_mode;
//		 item_screen_light;
//		 item_meter_left;
//	 item_meter_right;

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingOne(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (pData[1] == 0x71) {
            if (Util.getData(pData[2], 7, 7) == 1) {
                item_auto_park.setVisible(true);
            } else {
                item_auto_park.setVisible(false);
            }

            if (Util.getData(pData[2], 6, 6) == 1) {
                item_setting_radar.setVisible(true);
            } else {
                item_setting_radar.setVisible(false);
            }
            if (Util.getData(pData[2], 5, 5) == 1) {
                item_welcome_light.setVisible(true);
            } else {
                item_welcome_light.setVisible(false);
            }
            if (Util.getData(pData[2], 3, 3) == 1) {
                item_atmosphere_light.setVisible(true);
                item_atmosphere_light_on_off.setVisible(true);
            } else {
                item_atmosphere_light.setVisible(false);
                item_atmosphere_light_on_off.setVisible(false);
            }
            if (Util.getData(pData[3], 7, 7) == 1) {
                item_backcar_auto_wiper.setVisible(true);
            } else {
                item_backcar_auto_wiper.setVisible(false);
            }
            if (Util.getData(pData[3], 6, 6) == 1) {
                item_setting_park_car_assist.setVisible(true);
            } else {
                item_setting_park_car_assist.setVisible(false);
            }
            if (Util.getData(pData[3], 5, 5) == 1) {
                item_door_auto_lock.setVisible(true);
            } else {
                item_door_auto_lock.setVisible(false);
            }
            if (Util.getData(pData[3], 4, 4) == 1) {
                item_door_lock.setVisible(true);
            } else {
                item_door_lock.setVisible(false);
            }
            if (Util.getData(pData[3], 3, 3) == 1) {
                item_door_unlock.setVisible(true);
            } else {
                item_door_unlock.setVisible(false);
            }
            if (Util.getData(pData[3], 2, 2) == 1) {
                item_day_drive_light.setVisible(true);
            } else {
                item_day_drive_light.setVisible(false);
            }
            if (Util.getData(pData[3], 1, 1) == 1) {
                item_follow_home_light.setVisible(true);
            } else {
                item_follow_home_light.setVisible(false);
            }
        } else if (pData[1] == 0x76) {
            item_auto_park.setItemIndex(Util.getData(pData[2], 7, 7));
            item_setting_radar.setItemIndex(Util.getData(pData[2], 6, 6));
            item_welcome_light.setItemIndex(Util.getData(pData[2], 4, 5));

            item_atmosphere_light.setItemIndex(Util.getData(pData[2], 0, 2));
            item_atmosphere_light_on_off.setItemIndex(Util.getData(pData[2], 3, 3));
            //value

            item_backcar_auto_wiper.setItemIndex(Util.getData(pData[3], 7, 7));
            item_setting_park_car_assist.setItemIndex(Util.getData(pData[3], 6, 6));
            item_door_auto_lock.setItemIndex(Util.getData(pData[3], 5, 5));
            item_door_lock.setItemIndex(Util.getData(pData[3], 4, 4));
            item_door_unlock.setItemIndex(Util.getData(pData[3], 3, 3));
            item_day_drive_light.setItemIndex(Util.getData(pData[3], 2, 2));
            item_follow_home_light.setItemIndex(Util.getData(pData[3], 0, 1));
        }

        //ISettingItem item_backcar_voice;

        InitSettingOne();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    ISettingItem item_backcar_auto_wiper;
    ISettingItem item_setting_park_car_assist;
    ISettingItem item_backcar_voice;
    ISettingItem item_door_unlock;
    ISettingItem item_day_drive_light;
    ISettingItem item_follow_home_light;
    ISettingItem item_auto_park;
    ISettingItem item_welcome_light;
    ISettingItem item_atmosphere_light_on_off;
    ISettingItem item_atmosphere_light;
    ISettingItem item_setting_radar;
    ISettingItem item_door_auto_lock;
    ISettingItem item_door_lock;
    //原车CD浏览播放
    ISettingItem item_0x7B0E;
    //原车CD机随机播放
    ISettingItem item_0x7B0F;

    ArrayList<ISettingItem> settingListOne;
    IMenuItem menuOne;
    ArrayList<IMenuItem> allMenu = null;


    private void InitSettingOne() {
        if (allMenu == null) {
            allMenu = new ArrayList<IMenuItem>();
        }
        if (item_backcar_auto_wiper == null) {
            item_backcar_auto_wiper = new SettingItem();
            item_setting_park_car_assist = new SettingItem();
            item_backcar_voice = new SettingItem();
            item_door_unlock = new SettingItem();
            item_day_drive_light = new SettingItem();
            item_follow_home_light = new SettingItem();
            item_auto_park = new SettingItem();
            item_welcome_light = new SettingItem();
            item_setting_radar = new SettingItem();
            item_door_auto_lock = new SettingItem();
            item_door_lock = new SettingItem();
            item_0x7B0E = new SettingItem();
            item_0x7B0F = new SettingItem();
            settingListOne = new ArrayList<ISettingItem>();
            menuOne = new MenuItem();
            //-----------------------------------------------------------------------
        }

        item_backcar_auto_wiper.setItemTitle(getStr(R.string.hw_bk_backcar_auto_wiper));
        String[][] backcar_auto_wiper =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027B0100", "027B0101"}};
        item_backcar_auto_wiper.setItemDialogStr(backcar_auto_wiper);

        item_setting_park_car_assist.setItemTitle(getStr(R.string.hw_bk_park_assist));
        String[][] hw_bk_park_assist =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027B0200", "027B0201"}};
        item_setting_park_car_assist.setItemDialogStr(hw_bk_park_assist);

        item_backcar_voice.setItemTitle(getStr(R.string.hw_bk_backar_voice));
        String[][] backcar_voice =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027B0300", "027B0301"}};
        item_backcar_voice.setItemDialogStr(backcar_voice);

        item_door_unlock.setItemTitle(getStr(R.string.hw_setting_door_unlock));
        String[][] door_unlock =
                {{getStr(R.string.hw_gm_all_door), getStr(R.string.hw_gm_driver_door)}
                        , {"027B0400", "027B0401"}};
        item_door_unlock.setItemDialogStr(door_unlock);

        item_day_drive_light.setItemTitle(getStr(R.string.hw_bk_day_drive_light));
        String[][] day_drive_light =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027B0500", "027B0501"}};
        item_day_drive_light.setItemDialogStr(day_drive_light);

        item_follow_home_light.setItemTitle(getStr(R.string.hw_bk_follow_home_light));
        String[][] follow_home_light =
                {{getStr(R.string.hw_bk_cancle), "15" + getStr(R.string.hw_time_unit_sec), "30" + getStr(R.string.hw_time_unit_sec), "60" + getStr(R.string.hw_time_unit_sec)}
                        , {"027B0600", "027B0601", "027B0602", "027B0603"}};
        item_follow_home_light.setItemDialogStr(follow_home_light);

        item_auto_park.setItemTitle(getStr(R.string.hw_bk_auto_park));
        String[][] auto_park =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027B0800", "027B0801"}};
        item_auto_park.setItemDialogStr(auto_park);

        item_welcome_light.setItemTitle(getStr(R.string.hw_bk_welcome_light));
        String[][] welcome_light =
                {{getStr(R.string.hw_bk_cancle), "10" + getStr(R.string.hw_time_unit_sec), "30" + getStr(R.string.hw_time_unit_sec), "60" + getStr(R.string.hw_time_unit_sec)}
                        , {"027B0900", "027B0901", "027B0902", "027B0903"}};
        item_welcome_light.setItemDialogStr(welcome_light);

        if (item_atmosphere_light == null) {
            item_atmosphere_light = new SettingItem();
            Object[][] atmosphere_light =
                    {{R.string.golf_Minimum}
                            , {"027B0A"}};
            item_atmosphere_light.setItemDialogObject(atmosphere_light);
            item_atmosphere_light.setItemTitleRid(R.string.hw_bk_atmos_light);
            item_atmosphere_light.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_atmosphere_light.setItemIndexMax(6);
            item_atmosphere_light.setItemIndexMin(0);
            item_atmosphere_light.setItemIndexSetup(1);
            //item_atmosphere_light.setUnit("%");
        }

        if (item_atmosphere_light_on_off == null) {
            item_atmosphere_light_on_off = new SettingItem();

            String value_on = "8" + item_atmosphere_light.getItemIndex();
            String value_off = "0" + item_atmosphere_light.getItemIndex();
            item_atmosphere_light_on_off.setItemTitle(getStr(R.string.hw_bk_atmos_light_on_off));
            String[][] atmosphere_light_on_off =
                    {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                            , {"027B0A" + value_off, "027B0A" + value_on}};
            item_atmosphere_light_on_off.setItemDialogStr(atmosphere_light_on_off);
        }

        item_setting_radar.setItemTitle(getStr(R.string.hw_bk_setting_radar));
        String[][] setting_radar =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027B0B00", "027B0B01"}};
        item_setting_radar.setItemDialogStr(setting_radar);

        item_door_auto_lock.setItemTitle(getStr(R.string.hw_bk_door_auto_lock));
        String[][] door_auto_lock =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027B0C00", "027B0C01"}};
        item_door_auto_lock.setItemDialogStr(door_auto_lock);

        item_door_lock.setItemTitle(getStr(R.string.hw_bk_door_lock));
        String[][] door_lock =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027B0D00", "027B0D01"}};
        item_door_lock.setItemDialogStr(door_lock);

        item_0x7B0E.setItemTitle(getStr(R.string.str_car_cd_scan_play));
        String[][] DialogStr_0x7B0E =
				{{getStr(R.string.BYD_Stop), getStr(R.string.hw_bk_start)}
                        , {"027B0E00", "027B0E01"}};
        item_0x7B0E.setItemDialogStr(DialogStr_0x7B0E);

		item_0x7B0F.setItemTitle(getStr(R.string.str_car_cd_random_play));
        String[][] DialogStr_0x7B0F =
                {{getStr(R.string.BYD_Stop), getStr(R.string.hw_bk_start)}
                        , {"027B0F00", "027B0F01"}};
		item_0x7B0F.setItemDialogStr(DialogStr_0x7B0F);


        settingListOne.clear();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16407) {

            settingListOne = addToSettingItem(settingListOne, item_follow_home_light);
            settingListOne = addToSettingItem(settingListOne, item_0x7B0E);
            settingListOne = addToSettingItem(settingListOne, item_0x7B0F);

        }else{
            settingListOne = addToSettingItem(settingListOne, item_backcar_auto_wiper);
            settingListOne = addToSettingItem(settingListOne, item_setting_park_car_assist);
            if (AutoCanBusType.eCBT_HW_20C5 != CanApp.getCanBusType()) {
                settingListOne = addToSettingItem(settingListOne, item_backcar_voice);
                settingListOne = addToSettingItem(settingListOne, item_day_drive_light);
                settingListOne = addToSettingItem(settingListOne, item_auto_park);
                settingListOne = addToSettingItem(settingListOne, item_door_auto_lock);
                settingListOne = addToSettingItem(settingListOne, item_door_lock);
            }
            settingListOne = addToSettingItem(settingListOne, item_door_unlock);
            settingListOne = addToSettingItem(settingListOne, item_follow_home_light);
            settingListOne = addToSettingItem(settingListOne, item_welcome_light);
            //	 settingListOne=addToSettingItem(settingListOne, item_atmosphere_light_on_off);
            settingListOne = addToSettingItem(settingListOne, item_atmosphere_light);
            settingListOne = addToSettingItem(settingListOne, item_setting_radar);
        }

        menuOne.setMenuTitle(getStr(R.string.hw_bk_setting_one));
        menuOne.setSettingItem(settingListOne);
        allMenu = addToMenu(allMenu, menuOne);

        //-----------------------------------------------------------------------
    }

    ISettingItem item_only_pkg_unlock;
    ISettingItem item_follow_turn_light;
    ISettingItem item_tpms;
    ISettingItem item_change_assist;
    ISettingItem item_welcome;
    ISettingItem item_road_keep_assist;
    ISettingItem item_tired_check;
    ISettingItem item_limit_speed;
    ISettingItem item_theme_color;
    ISettingItem item_theme_color_c5;
    ISettingItem item_atmosphere;
    ISettingItem item_drive_mode;
    ISettingItem item_ion_purifier;
    ISettingItem item_aroma_type;
    ISettingItem item_aroma_level;
    ISettingItem item_init_mode;
    ISettingItem item_screen_light;
    ISettingItem item_meter_left;
    ISettingItem item_meter_right;
    ISettingItem item_ele_rear_cover;
    ISettingItem item_auto_open_cover;
    //行李箱盖锁定
    ISettingItem item_0x720100;
    //大灯自动点亮
    ISettingItem item_0x720207;

    ISettingItem item_7D18;
    ISettingItem item_7D19;
    ISettingItem item_7D1A;
    ISettingItem item_7D1B;
    ISettingItem item_7D1C;
    ISettingItem item_7D1D;
    ISettingItem item_7D1E;
    ISettingItem item_7D1F;
    ISettingItem item_7D20;
    ISettingItem item_7D21;
    ISettingItem item_7D22;
    ISettingItem item_7D23;
    ISettingItem item_7D24;
    ISettingItem item_7D25;
    ISettingItem item_7D26;
    ISettingItem item_7D27;
    //主机开关机状态
    ISettingItem item_0x930007;
    //弹菜单显示
    ISettingItem item_0x930006;
    //音量指示
    ISettingItem item_0x930005;
    //主机模式
    ISettingItem item_0x930100;
    //音量大小
    ISettingItem item_0x930200;

    ArrayList<ISettingItem> settingListTwo;
    IMenuItem menuTwo;

    //主机显示状态
    ArrayList<ISettingItem> settingList_Host;
    IMenuItem menu_Host;

    private void InitSettingTwo() {
        if (allMenu == null) {
            allMenu = new ArrayList<IMenuItem>();
        }

        if (item_only_pkg_unlock == null) {
            item_only_pkg_unlock = new SettingItem();
            item_follow_turn_light = new SettingItem();
            item_tpms = new SettingItem();
            item_change_assist = new SettingItem();
            item_road_keep_assist = new SettingItem();
            item_tired_check = new SettingItem();
            item_welcome = new SettingItem();
            item_limit_speed = new SettingItem();
            item_theme_color = new SettingItem();
            item_theme_color_c5 = new SettingItem();
            item_atmosphere = new SettingItem();
            item_drive_mode = new SettingItem();
            item_ion_purifier = new SettingItem();
            item_aroma_type = new SettingItem();
            item_aroma_level = new SettingItem();
            item_init_mode = new SettingItem();
            item_ele_rear_cover = new SettingItem();
            item_auto_open_cover = new SettingItem();
            item_meter_left = new SettingItem();
            item_meter_right = new SettingItem();
            item_0x720100 = new SettingItem();
            item_0x720207 = new SettingItem();
            item_0x930007 = new SettingItem();
            item_0x930006 = new SettingItem();
            item_0x930005 = new SettingItem();
            item_0x930100 = new SettingItem();
            item_0x930200 = new SettingItem();
            item_7D18 = new SettingItem();
            item_7D19 = new SettingItem();
            item_7D1A = new SettingItem();
            item_7D1B = new SettingItem();
            item_7D1C = new SettingItem();
            item_7D1D = new SettingItem();
            item_7D1E = new SettingItem();
            item_7D1F = new SettingItem();
            item_7D20 = new SettingItem();
            item_7D21 = new SettingItem();
            item_7D22 = new SettingItem();
            item_7D23 = new SettingItem();
            item_7D24 = new SettingItem();
            item_7D25 = new SettingItem();
            item_7D26 = new SettingItem();
            item_7D27 = new SettingItem();
            settingListTwo = new ArrayList<ISettingItem>();
            menuTwo = new MenuItem();

            settingList_Host = new ArrayList<ISettingItem>();
            menu_Host = new MenuItem();
        }

        item_only_pkg_unlock.setItemTitle(getStr(R.string.hw_bk_only_pkg_unlock));
        String[][] only_pkg_unlock =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027D0100", "027D0101"}};
        item_only_pkg_unlock.setItemDialogStr(only_pkg_unlock);

        item_follow_turn_light.setItemTitle(getStr(R.string.hw_bk_follow_turn_light));
        String[][] follow_turn_light =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027D0200", "027D0201"}};
        item_follow_turn_light.setItemDialogStr(follow_turn_light);

        item_tpms.setItemTitle(getStr(R.string.hw_bk_tpms));
        String[][] tpms =
                {{getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)}
                        , {"027D0300", "027D0301"}};
        item_tpms.setItemDialogStr(tpms);

        item_change_assist.setItemTitle(getStr(R.string.hw_bk_change_assist));
        String[][] change_assist =
                {{getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)}
                        , {"027D0400", "027D0401"}};
        item_change_assist.setItemDialogStr(change_assist);

        item_welcome.setItemTitle(getStr(R.string.hw_bk_welcome));
        String[][] welcome =
                {{getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)}
                        , {"027D0500", "027D0501"}};
        item_welcome.setItemDialogStr(welcome);

        item_road_keep_assist.setItemTitle(getStr(R.string.hw_bk_road_keep_assist));
        String[][] road_keep_assist =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027D0600", "027D0601"}};
        item_road_keep_assist.setItemDialogStr(road_keep_assist);

        item_tired_check.setItemTitle(getStr(R.string.hw_bk_tired_check));
        String[][] tired_check =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                        , {"027D0700", "027D0701"}};
        item_tired_check.setItemDialogStr(tired_check);

        item_limit_speed.setItemTitle(getStr(R.string.hw_bk_limit_speed));
        String[][] limit_speed =
                {{getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)}
                        , {"027D0800", "027D0801"}};
        item_limit_speed.setItemDialogStr(limit_speed);

        item_theme_color.setItemTitle(getStr(R.string.hw_bk_theme_color));
        String[][] theme_color =
                {{getStr(R.string.hw_bk_blue), getStr(R.string.hw_bk_brown)}
                        , {"027D0900", "027D0901"}};
        item_theme_color.setItemDialogStr(theme_color);
        item_theme_color_c5.setItemTitle(getStr(R.string.hw_bk_theme_color));
        String[][] theme_color_c5 =
                {{getStr(R.string.color_magenta), getStr(R.string.color_skyblue), getStr(R.string.color_brown)}
                        , {"027D1300", "027D1301", "027D1302"}};
        item_theme_color_c5.setItemDialogStr(theme_color_c5);

        item_atmosphere.setItemTitle(getStr(R.string.hw_bk_atmosphere));
        String[][] atmosphere =
                {{getStr(R.string.hw_bk_stop_mode), getStr(R.string.hw_bk_comfort_mode), getStr(R.string.hw_bk_active_mode)}
                        , {"027D0A00", "027D0A01", "027D0A02"}};
        item_atmosphere.setItemDialogStr(atmosphere);

        item_drive_mode.setItemTitle(getStr(R.string.hw_bk_drive_mode));
        String[][] drive_mode =
                {{getStr(R.string.hw_bk_drive_standard), getStr(R.string.hw_bk_drive_sport)}
                        , {"027D0B00", "027D0B01"}};
        item_drive_mode.setItemDialogStr(drive_mode);

        item_ion_purifier.setItemTitle(getStr(R.string.hw_bk_ion_purifier));
        String[][] ion_purifier =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_bk_clean), getStr(R.string.hw_bk_comfort)}
                        , {"027D0C00", "027D0C01", "027D0C02"}};
        item_ion_purifier.setItemDialogStr(ion_purifier);

        item_aroma_type.setItemTitle(getStr(R.string.hw_bk_aroma_type));
        String[][] aroma_type =
                {{getStr(R.string.hw_bk_forest), getStr(R.string.hw_bk_pure), getStr(R.string.hw_bk_fresh_air)}
                        , {"027D0D00", "027D0D01", "027D0D02"}};
        item_aroma_type.setItemDialogStr(aroma_type);

        item_aroma_level.setItemTitle(getStr(R.string.hw_bk_aroma_level));
        String[][]  aroma_level =
                {{getStr(R.string.hw_gm_close), getStr(R.string.hw_bk_level_low), getStr(R.string.hw_bk_level_mid), getStr(R.string.hw_bk_level_high)}
                        , {"027D0E00", "027D0E01", "027D0E02", "027D0E03"}};
        item_aroma_level.setItemDialogStr(aroma_level);

        item_init_mode.setItemTitle(getStr(R.string.hw_bk_init_mode));
        String[][] init_mode =
                {{getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes)}
                        , {"027D0F00", "027D0F01"}};
        item_init_mode.setItemDialogStr(init_mode);

        if (item_screen_light == null) {
            item_screen_light = new SettingItem();
            Object[][] screen_light =
                    {{R.string.golf_Minimum}
                            , {"027D10"}};
            item_screen_light.setItemDialogObject(screen_light);
            item_screen_light.setItemTitleRid(R.string.hw_bk_screen_light);
            item_screen_light.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_screen_light.setItemIndexMax(15);
            item_screen_light.setItemIndexMin(0);
            item_screen_light.setItemIndexSetup(1);
            //item_atmosphere_light.setUnit("%");
        }

        item_ele_rear_cover.setItemTitle(getStr(R.string.electric_trunk));
        String[][] ele_rear_cover =
                {{getStr(R.string.BYD_Stop), getStr(R.string.BYD_Start)}
                        , {"027D1400", "027D1401"}};
        item_ele_rear_cover.setItemDialogStr(ele_rear_cover);
        item_auto_open_cover.setItemTitle(getStr(R.string.trunk_auto_lock));
        String[][] auto_open_cover =
                {{getStr(R.string.BYD_Stop), getStr(R.string.BYD_Start)}
                        , {"027D1500", "027D1501"}};
        item_auto_open_cover.setItemDialogStr(auto_open_cover);

        item_0x720100.setItemTitle(getStr(R.string.Peugeot_BackBox));
        String[][] DialogStr_0x720100 =
                {{getStr(R.string.BYD_Stop), getStr(R.string.BYD_Start)}
                        , {"027D1600", "027D1601"}};
        item_0x720100.setItemDialogStr(DialogStr_0x720100);

        item_0x720207.setItemTitle(getStr(R.string.Peugeot_HeadlampAutomaticLighting));
        String[][] DialogStr_0x720207 =
                {{getStr(R.string.BYD_Stop), getStr(R.string.BYD_Start)}
                        , {"027D1700", "027D1701"}};
        item_0x720207.setItemDialogStr(DialogStr_0x720207);



        item_0x930007.setItemTitle(getStr(R.string.str_host_on_off_status));
        String[][] DialogStr_0x930007 =
                {{getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"0", "0"}};
        item_0x930007.setItemDialogStr(DialogStr_0x930007);
        item_0x930007.setItemType(MyContants.SETTING_NO_DIALOG);

        item_0x930006.setItemTitle(getStr(R.string.str_pop_menu_display));
        String[][] DialogStr_0x930006 =
                {{getStr(R.string.HDF1_Hide), getStr(R.string.HDF1_Show)}
                        , {"0", "0"}};
        item_0x930006.setItemDialogStr(DialogStr_0x930006);
        item_0x930006.setItemType(MyContants.SETTING_NO_DIALOG);

        item_0x930005.setItemTitle(getStr(R.string.str_volume_indicator));
        String[][] DialogStr_0x930005 =
                {{getStr(R.string.HDF1_Hide), getStr(R.string.HDF1_Show)}
                        , {"0", "0"}};
        item_0x930005.setItemDialogStr(DialogStr_0x930005);
        item_0x930005.setItemType(MyContants.SETTING_NO_DIALOG);

        item_0x930100.setItemTitle(getStr(R.string.str_hos_mode));
        String[][] DialogStr_0x930100 =
                {{getStr(R.string.str_host_mode_Radio), getStr(R.string.str_host_mode_cd),
                        getStr(R.string.str_host_mode_aux), getStr(R.string.str_host_mode_navi),
                        getStr(R.string.str_host_mode_cdc), getStr(R.string.str_host_mode_usb),
                        getStr(R.string.str_host_mode_tel), getStr(R.string.str_host_mode_tv),
                        getStr(R.string.str_host_mode_ipod),}
                        , {"0", "0", "0", "0", "0", "0", "0", "0", "0"}};
        item_0x930100.setItemDialogStr(DialogStr_0x930100);
        item_0x930100.setItemType(MyContants.SETTING_NO_DIALOG);

        item_0x930200.setItemTitle(getStr(R.string.str_volume_size));
        String[][] DialogStr_0x930200 =
                {{getStr(R.string.str_mute), getStr(R.string.str_largest_volume)}
                        , {"0", "0"}};
        item_0x930200.setItemDialogStr(DialogStr_0x930200);
        item_0x930200.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        item_meter_left.setItemTitle(getStr(R.string.hw_bk_meter_left));
        String[][] meter_left =
                {{getStr(R.string.hw_bk_nothing), getStr(R.string.hw_bk_drive_assist), getStr(R.string.hw_bk_engine_info)
                        , getStr(R.string.hw_bk_accelerate), getStr(R.string.hw_bk_temp), getStr(R.string.hw_bk_navi)
                        , getStr(R.string.hw_bk_rotation_speed), getStr(R.string.hw_bk_carpc), getStr(R.string.str_media)}
                        , {"027D1100", "027D1101", "027D1102", "027D1103", "027D1104", "027D1105", "027D1106", "027D1107", "027D1108"}};
        item_meter_left.setItemDialogStr(meter_left);

        item_meter_right.setItemTitle(getStr(R.string.hw_bk_meter_right));
        String[][] meter_right =
                {{getStr(R.string.hw_bk_nothing), getStr(R.string.hw_bk_drive_assist), getStr(R.string.hw_bk_engine_info)
                        , getStr(R.string.hw_bk_accelerate), getStr(R.string.hw_bk_temp), getStr(R.string.hw_bk_navi)
                        , getStr(R.string.hw_bk_rotation_speed), getStr(R.string.hw_bk_carpc), getStr(R.string.str_media)}
                        , {"027D1200", "027D1201", "027D1202", "027D1203", "027D1204", "027D1205", "027D1206", "027D1207", "027D1208"}};
        item_meter_right.setItemDialogStr(meter_right);

        item_7D18.setItemTitle(getStr(R.string.bnr_jp_eq_switch));
        String[][] strEqTip =
                {{getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"027D1800", "027D1801"}};
        item_7D18.setItemDialogStr(strEqTip);

        item_7D19.setItemTitle(getStr(R.string.hw_ford_pull_ctrl));
        String[][] strPullCrtl =
                {{getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"027D1900", "027D1901"}};
        item_7D19.setItemDialogStr(strPullCrtl);

        item_7D1A.setItemTitle(getStr(R.string.hw_jh_elec_mirror));
        String[][] strMirror=
                {{getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"027D1A00", "027D1A01"}};
        item_7D1A.setItemDialogStr(strMirror);

        item_7D1B.setItemTitle(getStr(R.string.str_headlight_adjustment));
        String[][] strAutoLight =
                {{getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"027D1B00", "027D1B01"}};
        item_7D1B.setItemDialogStr(strAutoLight);

        item_7D1C.setItemTitle(getStr(R.string.str_vehicle_inspection));
        String[][] strCarCheck =
                {{getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"027D1C00", "027D1C01"}};
        item_7D1C.setItemDialogStr(strCarCheck);

        item_7D1D.setItemTitle(getStr(R.string.seat_massage_mode));
        String[][] strLeftChair =
                {{ "1", "2", "3", "4", "5" }
                        , {"027D1D01", "027D1D02","027D1D03", "027D1D04", "027D1D05"}};
        item_7D1D.setItemDialogStr(strLeftChair);

        item_7D1E.setItemTitle(getStr(R.string.str_passenger_seat_mode));
        String[][] strRightChair =
                {{ "1", "2", "3", "4", "5" }
                        , {"027D1E01", "027D1E02","027D1E03", "027D1E04", "027D1E05"}};
        item_7D1E.setItemDialogStr(strRightChair);

        item_7D1F.setItemTitle(getStr(R.string.seat_massage_speed));
        String[][] strLeftSpeed =
                {{ getStr(R.string.hw_gm_close), getStr(R.string.Low),
                        getStr(R.string.Middle),getStr(R.string.High)}
                        , {"027D1F00", "027D1F01","027D1F02", "027D1F03"}};
        item_7D1F.setItemDialogStr(strLeftSpeed);

        item_7D20.setItemTitle(getStr(R.string.str_passenger_seat_speed));
        String[][] strRightSpeed =
                {{ getStr(R.string.hw_gm_close), getStr(R.string.Low),
                        getStr(R.string.Middle),getStr(R.string.High)}
                        , {"027D2000", "027D2001","027D2002", "027D2003"}};
        item_7D20.setItemDialogStr(strRightSpeed);

        item_7D21.setItemTitle(getStr(R.string.emergency_park));
        String[][] strPark =
                {{getStr(R.string.OFF), getStr(R.string.HDF1_near),
                        getStr(R.string.hw_gm_mid),getStr(R.string.HDF1_far)}
                        , {"027D2100", "027D2101","027D2102", "027D2103",}};
        item_7D21.setItemDialogStr(strPark);

        item_7D22.setItemTitle(getStr(R.string.traffic_sign_recognition));
        String[][] strSign =
                {{getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"027D2200", "027D2201"}};
        item_7D22.setItemDialogStr(strSign);

        item_7D23.setItemTitle(getStr(R.string.Jeep_RearViewMirrorTilt));
        String[][] strMirrorTilt =
                {{getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"027D2300", "027D2301"}};
        item_7D23.setItemDialogStr(strMirrorTilt);

        item_7D24.setItemTitle(getStr(R.string.str_air_temperature_rang));
        String[][] strTempRang =
                {{ "14~28" + getStr(R.string.Centigrade), "16~30" + getStr(R.string.Centigrade)}
                        , {"027D2400", "027D2401"}};
        item_7D24.setItemDialogStr(strTempRang);

        item_7D25.setItemTitle(getStr(R.string.str_small_screen_switch));
        String[][] strScreen =
                {{ getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"027D2500", "027D2501"}};
        item_7D25.setItemDialogStr(strScreen);
        item_7D26.setItemTitle(getStr(R.string.str_adaptive)+getStr(R.string.raise_chery_light));
        String[][] str_light =
                {{ getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"027D2600", "027D2601"}};
        item_7D26.setItemDialogStr(str_light);
        item_7D27.setItemTitle(getStr(R.string.hw_gm_meter_disp));
        String[][] str_27 =
                {{ getStr(R.string.OFF), getStr(R.string.ON)}
                        , {"027D2700", "027D2701"}};
        item_7D27.setItemDialogStr(str_27);
        settingListTwo.clear();
        settingList_Host.clear();
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16407) {

            settingListTwo = addToSettingItem(settingListTwo, item_0x720100);
            settingListTwo = addToSettingItem(settingListTwo, item_0x720207);
            settingList_Host = addToSettingItem(settingList_Host, item_0x930007);
            settingList_Host = addToSettingItem(settingList_Host, item_0x930006);
            settingList_Host = addToSettingItem(settingList_Host, item_0x930005);
            settingList_Host = addToSettingItem(settingList_Host, item_0x930100);
            settingList_Host = addToSettingItem(settingList_Host, item_0x930200);

        }else{
            settingListTwo = addToSettingItem(settingListTwo, item_only_pkg_unlock);
            settingListTwo = addToSettingItem(settingListTwo, item_follow_turn_light);
            settingListTwo = addToSettingItem(settingListTwo, item_tpms);
            if (AutoCanBusType.eCBT_HW_20C5 != CanApp.getCanBusType()) {
                settingListTwo = addToSettingItem(settingListTwo, item_change_assist);
                settingListTwo = addToSettingItem(settingListTwo, item_road_keep_assist);
                settingListTwo = addToSettingItem(settingListTwo, item_limit_speed);
                settingListTwo = addToSettingItem(settingListTwo, item_atmosphere);
                settingListTwo = addToSettingItem(settingListTwo, item_drive_mode);
                settingListTwo = addToSettingItem(settingListTwo, item_ion_purifier);
                settingListTwo = addToSettingItem(settingListTwo, item_aroma_type);
                settingListTwo = addToSettingItem(settingListTwo, item_aroma_level);
                settingListTwo = addToSettingItem(settingListTwo, item_init_mode);
                settingListTwo = addToSettingItem(settingListTwo, item_screen_light);
            }
            settingListTwo = addToSettingItem(settingListTwo, item_tired_check);
            settingListTwo = addToSettingItem(settingListTwo, item_welcome);
            if (AutoCanBusType.eCBT_HW_20C5 == CanApp.getCanBusType()) {
                settingListTwo = addToSettingItem(settingListTwo, item_theme_color_c5);
            } else {
                settingListTwo = addToSettingItem(settingListTwo, item_theme_color);
            }
            settingListTwo = addToSettingItem(settingListTwo, item_ele_rear_cover);
            settingListTwo = addToSettingItem(settingListTwo, item_auto_open_cover);
            settingListTwo = addToSettingItem(settingListTwo, item_meter_left);
            settingListTwo = addToSettingItem(settingListTwo, item_meter_right);
        }

        settingListTwo = addToSettingItem(settingListTwo, item_7D18);
        settingListTwo = addToSettingItem(settingListTwo, item_7D19);
        settingListTwo = addToSettingItem(settingListTwo, item_7D1A);
        settingListTwo = addToSettingItem(settingListTwo, item_7D1B);
        settingListTwo = addToSettingItem(settingListTwo, item_7D1C);
        settingListTwo = addToSettingItem(settingListTwo, item_7D1D);
        settingListTwo = addToSettingItem(settingListTwo, item_7D1E);
        settingListTwo = addToSettingItem(settingListTwo, item_7D1F);
        settingListTwo = addToSettingItem(settingListTwo, item_7D20);
        settingListTwo = addToSettingItem(settingListTwo, item_7D21);
        settingListTwo = addToSettingItem(settingListTwo, item_7D22);
        settingListTwo = addToSettingItem(settingListTwo, item_7D23);
        settingListTwo = addToSettingItem(settingListTwo, item_7D24);
        settingListTwo = addToSettingItem(settingListTwo, item_7D25);
        settingListTwo = addToSettingItem(settingListTwo, item_7D26);
        settingListTwo = addToSettingItem(settingListTwo, item_7D27);
        menuTwo.setMenuTitle(getStr(R.string.hw_bk_setting_two));
        menuTwo.setSettingItem(settingListTwo);

        menu_Host.setMenuTitle(getStr(R.string.str_host_Display_status));
        menu_Host.setSettingItem(settingList_Host);

        allMenu = addToMenu(allMenu, menuTwo);
        allMenu = addToMenu(allMenu, menu_Host);

    }

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub

    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        byte[] pData = new byte[15];
//        String sendData = null;
        pData[0] = 0x0D;
        pData[1] = (byte) 0xE1;
        pData[2] = 0x0A;
//        if(BTinfo2.bt_status ==BTinfo2.CALL_STATE_INCALL){
//            if(mInCallThread == null) {
//                mInCallThread = new InCallTimeThread();
//                isInCall = true;
//                mInCallThread.start();
//            }
//        }else{
        sendCmdToCan(pData, pData.length);
//        }
//        for(int i=0; i<sendData.length(); i++){
//            pData[i+3] = (byte) sendData.charAt(i);
//        }
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        sendMediaInfo();
    }

    private void sendMediaInfo() {
        byte[] ID3data = new byte[34];
        ID3data[0] = (byte) 0x20;//length
        ID3data[1] = (byte) 0xE4;//comId 歌曲名
        if (MediaInfo.MediaInfo_mTitle.length() > 0) {
            try {
                int len = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8").length;
                byte[] TitleArray = new byte[len];
                if (TitleArray != null) {
                    TitleArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-8");
                    if (TitleArray.length > 31) {
                        System.arraycopy(TitleArray, 0, ID3data, 2, 31);
                    } else {
                        System.arraycopy(TitleArray, 0, ID3data, 2, TitleArray.length);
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
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);
        Log.d(TAG, "ModeChangCallBack curMode=" + curMode);

        byte[] pData = new byte[15];
        pData[0] = (byte) 0x0D;        //length
        pData[1] = (byte) 0xE1;        //comId
        switch (curMode) {
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.MUSIC:
            case AppMode.VIDEO://usb
                sendMediaInfo();
                return;
            case AppMode.BTA2DP:    //蓝牙音频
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
        for (int i = 3; i < 15; i++) {
            pData[i] = 0;
        }
        sendCmdToCan(pData, pData.length);
    }

    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        byte[] radioArr = new byte[8];
        radioArr[0] = 0x06;
        radioArr[1] = (byte) 0xA2;

        byte[] pData = new byte[15];
        String sendData = null;
        if (RadioInfoData.RadioInfo_band == 0) {
            pData[2] = 0x01;
            radioArr[2] = (byte) 0x01;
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
            radioArr[2] = (byte) 0x02;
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
            radioArr[2] = (byte) 0x03;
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
            radioArr[2] = (byte) 0x04;
            sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " " + RadioInfoData.RadioInfo_Freq;
        } else if (RadioInfoData.RadioInfo_band == 4) {
            pData[2] = 0x05;
            radioArr[2] = (byte) 0x05;
            sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " " + RadioInfoData.RadioInfo_Freq;
        }

        pData[0] = 0x0D;
        pData[1] = (byte) 0xE1;

        for (int i = 0; i < sendData.length(); i++) {
            pData[i + 3] = (byte) sendData.charAt(i);
        }

        radioArr[3] = (byte)(RadioInfoData.RadioInfo_Freq % 256);
        radioArr[4] = (byte)(RadioInfoData.RadioInfo_Freq / 256);
        radioArr[5] = (byte)RadioInfoData.RadioInfo_FreqNum;


        if (mCurMode == AppMode.TUNER) {
            sendCmdToCan(pData, pData.length);
            sendCmdToCan(radioArr, radioArr.length);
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

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
            return Menu_voice;
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16407) {
            return Menu_cd;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_09Partner){
            return Menu_Partner;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_11_308CC){
            return Menu_11C008;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6){
            return Menu_DS6;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_206){
            return null;
        }
        return Menu;
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanBusDataHW_Peugeot();
        }
        return mCanbusData;
    }

    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mRadarVedioView.mRearLeft = GetRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight = GetRadarLevel(pData[4]);
        mRadarVedioView.mRearRight = GetRadarLevel(pData[5]);
        mFrontRadarView.mRearLeft = GetRadarLevel(pData[2]);
        mFrontRadarView.mRearMidLeft = GetRadarLevel(pData[3]);
        mFrontRadarView.mRearMidRight = GetRadarLevel(pData[4]);
        mFrontRadarView.mRearRight = GetRadarLevel(pData[5]);

        mRadarVedioView.mFrontLeft = GetRadarLevel(pData[6]);
        mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[7]);
        mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[8]);
        mRadarVedioView.mFrontRight = GetRadarLevel(pData[9]);
        mFrontRadarView.mFrontLeft = GetRadarLevel(pData[6]);
        mFrontRadarView.mFrontMidLeft = GetRadarLevel(pData[7]);
        mFrontRadarView.mFrontMidRight = GetRadarLevel(pData[8]);
        mFrontRadarView.mFrontRight = GetRadarLevel(pData[9]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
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
    private int GetRadarLevel(int data) {
        int radarData = 0;
        if (data > 0 & data < 6) {
            radarData = 8 - data;
        } else if (data == 6) {
            radarData = 1;
        } else if (data == 0) {
            radarData = 7;
        } else {
            radarData = 8;
        }
        return radarData;
    }

    /**
     * @param pData
     * @param size
     */
    int old_outdoor_data = 0;
    int temp_unit = 1;

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 6, 6));

        air_obj.rear(Util.getData(pData[2],4));

        if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }

        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.AC(Util.getData(pData[2], 0, 0));

        air_obj.frontDisFog(Util.getData(pData[4], 4, 4));
        air_obj.rearDisFog(Util.getData(pData[4], 5, 5));

        air_obj.setWindIntensity(Util.getData(pData[5], 0, 1) + 1);

        if (Util.getData(pData[3], 4, 4) == 0) {
            air_obj.cycleMode(2);//外
        } else {
            air_obj.cycleMode(1); //内
        }

        if (Util.getData(pData[3], 3, 3) == 1) {
            air_obj.cycleMode(3);
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16407) {
            air_obj.setWindModeRight(dealWindMode(Util.getData(pData[6], 4, 7)));
        } else {
            air_obj.setWindModeRight(dealWindMode(0));
        }
        air_obj.windMode(dealWindMode(Util.getData(pData[6], 0, 3)));

        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[7]);

        if ((pData[8] & 0xFF) == 0xFE) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[8] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + (pData[8] & 0xFF) * 0.5f + "℃");
            } else {
                air_obj.setLeftTemp("" + (pData[8] & 0xFF) * 0.5f + "F");
            }
            if (pData[8] == 0) {
                air_obj.setLeftTemp("_._");
            }
        }

        if ((pData[9] & 0xFF) == 0xFE) {
            air_obj.setRightTemp("LOW");
        } else if ((pData[9] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else {
            if (temp_unit == 1) {
                air_obj.setRightTemp("" + (pData[9] & 0xFF) * 0.5f + "℃");
            } else {
                air_obj.setRightTemp("" + (pData[9] & 0xFF) * 0.5f + "F");
            }
            if (pData[9] == 0) {
                air_obj.setRightTemp("_._");
            }
        }

        int outdoorTemp = (int) (Util.get1byteToShort(pData[13]) * 0.5 - 40);
        int outdoorData = Util.get1byteToShort(pData[13]);
        if (outdoorData != old_outdoor_data) {
            mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
                    + mServiceContext.getString(R.string.Centigrade);
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = outdoorData;
            return;
        }

        if (air_obj.getPowerFlag() == 1
                && CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private void panelClick(int keycode) {
        // TODO Auto-generated method stub
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
            return;
        }

        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01:  //power 短按是静音 长按是power。
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    lightAdd();
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                }
                break;
            case 0x07:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_L
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_L) {
                    mCurrentSWCKeyCode = K_BAND;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    if (getScreenBrightness() > 0) {
                        saveScreenBrightness(getScreenBrightness() - 1);
                    }
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS4_H) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16407) {
                    Util.subBrightness();
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                }
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x09:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS4_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS4_L) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_L) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                }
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
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x16:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_L) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                }
                break;
            case 0x17:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
                    zoomMap(0);
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x18:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
                    zoomMap(1);
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x19:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
                    lightSub();
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    zoomMap(1);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x1A:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
                    lightAdd();
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    zoomMap(0);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x24:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x25:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x27:
                if (mServiceContext != null) {
                    Util.goToFragment(mServiceContext, CarPCFragment.class.getName());
                }
                break;
            case 0x28:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_174008
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_21_5008_HeighLevel
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_20C5
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16407) {
                    if (mServiceContext != null) {
                        Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
                    }
                }
                break;
            case 0x29:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_174008 || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_21_5008_HeighLevel) {
//	            		 item_atmosphere.setItemTitle(getStr(R.string.hw_bk_atmosphere ));
//	            		 String atmosphere[][]=
//	            			{{getStr(R.string.hw_bk_stop_mode),getStr(R.string.hw_bk_comfort_mode ),getStr(R.string.hw_bk_active_mode  )}
//	            		 ,{"027D0A00","027D0A01","027D0A02"}};
//	            		 item_atmosphere.setItemDialogStr(atmosphere);
                    if (item_atmosphere == null) {
                        return;
                    }
                    Log.i(TAG, "atmos " + item_atmosphere.getItemIndex());
                    if (item_atmosphere.getItemIndex() == 0) {
                        sendCmdToCan(ConvertHelper.hexString2ByteArray("027D0A01"), ConvertHelper.hexString2ByteArray("027D0A01").length);
                    } else if (item_atmosphere.getItemIndex() == 1) {
                        sendCmdToCan(ConvertHelper.hexString2ByteArray("027D0A02"), ConvertHelper.hexString2ByteArray("027D0A02").length);
                    } else if (item_atmosphere.getItemIndex() == 2) {
                        sendCmdToCan(ConvertHelper.hexString2ByteArray("027D0A00"), ConvertHelper.hexString2ByteArray("027D0A00").length);
                    }
                } else {
                    Util.startFileManager(mServiceContext);
                }
                break;
            case 0x2A:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H) {
                    lightSub();
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                }
                break;
            case 0x2B:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x2C:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS4_H) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_174008
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_21_5008_HeighLevel
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_20C5
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_22_3008) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                }
                break;
            case 0x2D:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
                    ctrlVoice();
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS4_H) {
                    if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                            BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    } else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                }
                break;
            case 0x2E:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS4_H) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_21_5008_HeighLevel
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_174008
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_20C5
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16407
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_22_3008) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                } else {
                    Util.startFileManager(mServiceContext);
                }
                break;
            case 0x2F:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_15508) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_L) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    lightSub();
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_SJ && Util.isPort()) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                }

                break;
            case 0x31:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_16407) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                }
                break;
            case 0x32:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x33:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_508_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_21_5008_HeighLevel
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_174008
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_20C5
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_22_3008) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                }
                break;
            case 0x40:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_PEUGEOT_DS6) {
                    ctrlVoice();
                } else {
                    if (mServiceContext != null) {
                        Util.goToFragment(mServiceContext, CarPCFragment.class.getName());
                    }
                }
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
        release_type = 1;
        if ((pData[5] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[4] & 0xFF);
        } else {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
        //显示亮度
        int illuminPWM = pData[7] & 0xff;
        illuminPWM = (int) (100f / 15f) * illuminPWM;

        if (illuminPWM >= 0 && illuminPWM <= 100) {
            handleCanIlluminPWM(illuminPWM);
        }
        //方向盘转角
        readAngleInfo(pData[8], pData[9]);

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
                ctrlVoice();
                break;
            case 0x05:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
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
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x13:
                Util.startFileManager(mServiceContext);
                break;

            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x14:
            case 0x16:
                if (mServiceContext != null) {
                    Util.goToFragment(mServiceContext, CarPCFragment.class.getName());
                }
                break;
            case 0x40:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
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
    private int press_type = -1;
    private int release_type = -1;

    @Override
    public void handleSWCRelease(int keycode) {

        if (mCurrentSWCKeyCode == 0
                || this.press_type != release_type) {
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
        press_type = -1;
        release_type = -1;
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x00:
                return 0;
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

    @Override
    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }

    /**
     * 0到54 范围
     * -1 右
     * 1 左
     * @param high
     */
    private void readAngleInfo(byte high, byte low) {
        int eps = 0;
        int direction = 0;
        short tmpdata = (short) (((high & 0xFF) << 8) + (low & 0xFF));
//			short tmpdata = 100;
        //Log.e(TAG, "tmpdata:"+tmpdata);
        if (tmpdata > 0) {
            direction = -1;
            eps = (int) ((tmpdata * 54.0) / 0x021C);
        } else {
            direction = 1;
            eps = (int) ((-tmpdata * 54.0) / 0x021C);
        }

//			Log.i(TAG, "esp "+eps);
//			Log.i(TAG, "direction "+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0x02;
        cmdByte[1] = (byte) 0x3B;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_WindIntensity:
                //1 ->2
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (air_obj.getWindIntensity() == 1) {
                        cmdByte[2] = 0x0E;
                        cmdByte[3] = 0x01;
                    }//2->3
                    else if (air_obj.getWindIntensity() == 2) {
                        cmdByte[2] = 0x0E;
                        cmdByte[3] = 0x02;
                    }//3->1
                    else if (air_obj.getWindIntensity() == 3) {
                        cmdByte[2] = 0x0E;
                        cmdByte[3] = 0x00;

                    }
                }
                break;

            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = (byte) ((air_obj.getPowerFlag() == 1) ? 0x00 : 0x01);
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = (byte) ((air_obj.getACFlag() == 1) ? 0x00 : 0x01);
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x03;
                    cmdByte[3] = (byte) ((air_obj.getACMax() == 2) ? 0x00 : 0x01);
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = (byte) ((air_obj.getAutoMode() == 1) ? 0x00 : 0x01);
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = (byte) ((air_obj.getFrontDisFog() == 1) ? 0x00 : 0x01);
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x06;
                    cmdByte[3] = (byte) ((air_obj.getRearDisFog() == 1) ? 0x00 : 0x01);
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    //内循环切到外循环，关闭自动
                    if (air_obj.getCycleMode() == 1) {
                        cmdByte[2] = 0x07;
                        cmdByte[3] = 0x01;
                        sendCmdToCan(cmdByte, cmdByte.length);

                        cmdByte[2] = 0x10;
                        cmdByte[3] = 0x00;
                        sendCmdToCan(cmdByte, cmdByte.length);

                    }
                    //外循环切到自动
                    else if (air_obj.getCycleMode() == 2) {
                        cmdByte[2] = 0x10;
                        cmdByte[3] = 0x01;
                        sendCmdToCan(cmdByte, cmdByte.length);
                    }
                    //切到内循环，关闭auto
                    else {
                        cmdByte[2] = 0x07;
                        cmdByte[3] = 0x00;
                        sendCmdToCan(cmdByte, cmdByte.length);

                        cmdByte[2] = 0x10;
                        cmdByte[3] = 0x00;
                        sendCmdToCan(cmdByte, cmdByte.length);
                    }
                }

                cmdByte = null;
                return super.callBackOnTouch(v, event);
            case R.id.air_set_wind_down:
                if (event.getAction() != MotionEvent.ACTION_UP) {
                    return super.callBackOnTouch(v, event);
                }
                cmdByte[2] = 0x0A;
                if (air_obj.getWindMode() == MyContants.WM_DOWN
                        || air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN
                        || air_obj.getWindMode() == MyContants.WM_UP_DOWN
                        || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN) {
                    cmdByte[3] = 0x00;
                } else {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() != MotionEvent.ACTION_UP) {
                    return super.callBackOnTouch(v, event);
                }
                cmdByte[2] = 0x09;
                if (air_obj.getWindMode() == MyContants.WM_PARALLEL
                        || air_obj.getWindMode() == MyContants.WM_PARALLEL_DOWN
                        || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL
                        || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN) {
                    cmdByte[3] = 0x00;
                } else {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_up:
                if (event.getAction() != MotionEvent.ACTION_UP) {
                    return super.callBackOnTouch(v, event);
                }
                cmdByte[2] = 0x08;
                if (air_obj.getWindMode() == MyContants.WM_UP
                        || air_obj.getWindMode() == MyContants.WM_UP_DOWN
                        || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL
                        || air_obj.getWindMode() == MyContants.WM_UP_PARALLEL_DOWN) {
                    cmdByte[3] = 0x00;
                } else {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0B;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0B;
                    cmdByte[3] = 0x02;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0C;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0C;
                    cmdByte[3] = 0x02;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0D;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0D;
                    cmdByte[3] = 0x02;
                }
                break;

            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0F;
                    cmdByte[3] = (byte) ((air_obj.getDual() == 1) ? 0x00 : 0x01);
                }
                break;
            case R.id.air_set_rear_switch:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x11;
                    cmdByte[3] = (byte) ((air_obj.getRear() == 1) ? 0x00 : 0x01);
                }
                break;
            case R.id.air_set_left_heat:
                break;
            case R.id.air_set_right_heat:
                break;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

        return super.callBackOnTouch(v, event);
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
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_meter_left))) {
            item_meter_left.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_meter_right))) {
            item_meter_right.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_init_mode))) {
            item_init_mode.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_atmos_light))) {
            //show customized dialog
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_engi_set))) {
            //item_sport.setdd
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_atmos_light))) {
            item_atmosphere_light.setItemIndex(item_atmosphere_light.getItemIndex() & 0x7f);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_atmos_light_on_off))) {
            item_atmosphere_light.setItemIndex(item_atmosphere_light.getItemIndex() & 0x7f);
            Log.i(TAG, "index " + (item_atmosphere_light.getItemIndex() & 0x7f));
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_backar_voice))) {
            item_backcar_voice.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);

        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_bk_tpms))) {
            item_tpms.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_private_language))){
            item_language.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.str_vehicle_inspection))){
            item_7D1C.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 1);
        }
    }

    private final static int DIALOG_ATMOS = 1;
    Handler myHanlder = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case DIALOG_ATMOS:
                    //show customized dialog
                    break;
            }
        }

        ;
    };

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        //acc 上电时，发送时间信息。
        if (AccOn == 1) {
            sendTimeInfo();
        }
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        sendTimeInfo();
    }

    Calendar calendar = null;
    Time time = null;
    int old_minute = 0;

    private void sendTimeInfo() {
        ContentResolver cv = null;
        String strTimeFormat = null;
        time = new Time();
        time.setToNow();
        if (old_minute == time.minute) {
            calendar = null;
            time = null;
            return;
        }
        calendar = Calendar.getInstance();
        cv = CanApp.GetInstance().getContentResolver();
        strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);

        byte[] srcCmd = new byte[12];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = 0x0A;
        srcCmd[1] = (byte) 0xCB;
        if (calendar.get(Calendar.YEAR) - 2000 > 0) {
            srcCmd[2] = (byte) (calendar.get(Calendar.YEAR) - 2000);
        }
        srcCmd[3] = (byte) (calendar.get(Calendar.MONTH) + 1);
        srcCmd[4] = (byte) calendar.get(Calendar.DATE);
        srcCmd[5] = (byte) time.hour;
        srcCmd[6] = (byte) time.minute;

        if (strTimeFormat != null && strTimeFormat.equals("24")) {
            srcCmd[7] = 0x01;
        } else {
            srcCmd[7] = 0x00;
        }

        old_minute = time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        calendar = null;
        strTimeFormat = null;
        time = null;
        cv = null;
    }

    private void lightAdd() {
        if (getScreenBrightness() < 255) {
            saveScreenBrightness(getScreenBrightness() + 1);
        }
    }

    private void lightSub() {
        if (getScreenBrightness() > 0) {
            saveScreenBrightness(getScreenBrightness() - 1);
        }
    }

    private int getScreenBrightness() {
        int screenBrightness = 30;
        try {
            screenBrightness = Settings.System.getInt(CanApp.GetInstance().getApplicationContext().getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
        } catch (Exception localException) {

        }
        return screenBrightness;
    }

    private void saveScreenBrightness(int paramInt) {
        try {
            Settings.System.putInt(CanApp.GetInstance().getApplicationContext().getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, paramInt);
        } catch (Exception localException) {
            localException.printStackTrace();
        }
    }

    /**
     * 0:大
     * 1:小
     *
     * @param zoom
     */
    public void zoomMap(int zoom) {
        Intent intent = new Intent();
        intent.setAction("AUTONAVI_STANDARD_BROADCAST_RECV");
        intent.putExtra("KEY_TYPE", 10027);
        intent.putExtra("EXTRA_TYPE", 1);
        intent.putExtra("EXTRA_OPERA", zoom);
        CanApp.GetInstance().getApplicationContext().sendBroadcast(intent);
    }

    public void ctrlVoice() {
        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
    }

    @Override
    public ArrayList<ISettingItem> addToSettingItem(ArrayList<ISettingItem> itemList, ISettingItem settingItem) {

        for (int i = 0; i < itemList.size(); i++) {
            if (settingItem.getItemTitleRid() == 0) {

                if (itemList.get(i).getItemTitle().equals(settingItem.getItemTitle())) {
                    //Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
                    if (!settingItem.getVisible()) {
                        itemList.remove(i);
                        return itemList;
                    } else {
                        return itemList;
                    }

                }
            } else {
                if (itemList.get(i).getItemTitleRid() == settingItem.getItemTitleRid()) {
                    //Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
                    if (!settingItem.getVisible()) {
                        itemList.remove(i);
                        return itemList;
                    } else {
                        return itemList;
                    }

                }
            }
        }
        if (settingItem.getVisible() == false) {
            return itemList;
        } else {
            itemList.add(settingItem);
            return itemList;
        }

    }

    @Override
    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    byte[] data;
    Thread mInCallThread = null;
    long mInCallTime = 0;
    boolean isInCall = false;

    private class InCallTimeThread extends Thread {
        @Override
        public void run() {
            // TODO Auto-generated method stub
            super.run();
            while (isInCall) {
                byte[] data = new byte[7];
                data[0] = (byte) 0xC5;
                data[1] = (byte) 0x05;
                data[2] = 0x00;
                data[3] = 0x14;//通话中
                data[6] = (byte) (mInCallTime % 60);
                data[5] = (byte) ((mInCallTime / 60) % 60);
                data[4] = (byte) ((mInCallTime / 3600) % 24);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                sendCmdToCan(data, data.length);
                mInCallTime++;
            }
            //结束后要置0
            data[0] = (byte) 0xC5;
            data[1] = (byte) 0x05;
            data[2] = 0x00;
            data[3] = 0x15;//结束通话
            data[6] = (byte) (mInCallTime % 60);
            data[5] = (byte) ((mInCallTime / 60) % 60);
            data[4] = (byte) ((mInCallTime / 3600) % 24);
            sendCmdToCan(data, data.length);
            mInCallTime = 0;
            mInCallThread = null;
        }
    }

    private VirtualButtonData mVBData;
    private void initVirtualButton(){
        mVBData = new VirtualButtonData();
        mVBData.buttonText = new ArrayList<>();
        mVBData.buttonText.add("MENU");
        mVBData.buttonText.add("UP");
        mVBData.buttonText.add("DOWN");
        mVBData.buttonText.add("<<");
        mVBData.buttonText.add(">>");
        mVBData.buttonText.add("OK");
        mVBData.buttonText.add("ESC");
        mVBData.buttonText.add("MODE");
        mVBData.buttonText.add("DARK");
        mVBData.hasButton = new ArrayList<>();
        for(int i=0; i<mVBData.buttonText.size(); i++){
            mVBData.hasButton.add(true);
        }
    }

    @Override
    public VirtualButtonData getVirtualButtonData() {
        return mVBData;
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
        if (imageID == R.drawable.can_warn) {
            canActivity.switchFragment(WarnFragment.class.getName());
        }
        if (imageID == R.drawable.can_car_pc) {
            canActivity.switchFragment(CarPCFragment.class.getName());
        }
        if (imageID == R.drawable.can_speed) {
            canActivity.switchFragment(MemSpeedFragment.class.getName());
        }
        if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(AudioCtrlFragment.class.getName());
        }
        if(imageID == R.drawable.can_cd) {
            if (AutoCanBusType.eCBT_HW_PEUGEOT_16407 == CanApp.getCanBusType()) {
                canActivity.switchFragment(CanCDFragment.class.getName());
            }
        }

        if(imageID == R.drawable.can_onstar){
            canActivity.switchFragment(VirtualButtonFragment.class.getName());
        }
    }

    @Override
    public void onTouchVirtualButton(View v, MotionEvent event) {
        super.onTouchVirtualButton(v, event);
        byte[] data = new byte[4];
        data[0] = (byte) 0x02;
        data[1] = (byte) 0x21;
        switch (v.getId()){
            case R.id.button1:
                data[2] = 0x16;
                break;
            case R.id.button2:
                data[2] = 0x17;
                break;
            case R.id.button3:
                data[2] = 0x18;
                break;
            case R.id.button4:
                data[2] = 0x19;
                break;
            case R.id.button5:
                data[2] = 0x1A;
                break;
            case R.id.button6:
                data[2] = 0x24;
                break;
            case R.id.button7:
                data[2] = 0x25;
                break;
            case R.id.button8:
                data[2] = 0x26;
                break;
            case R.id.button9:
                data[2] = 0x27;
                break;
            default:
                return;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            data[3] = 0x00;
            sendCmdToCan(data, data.length);
        } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
            data[3] = 0x01;
            sendCmdToCan(data, data.length);
        }
    }


}
