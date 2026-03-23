package com.hcn.autocan.oudi.baic;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.icu.util.Calendar;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.luzheng.porsche.Luzheng_Porsche_911_Decoder;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
/*
* 欧迪_北汽电动车_串口通信协议20211006V1
* Created by huangkanghua
*
* 1、车辆信息【0x40】已经重复， 不做
* 2、方控，一键拍照改为设置
* 3、本次能耗信息【0x41】 不做
* 4、360 摄像头故障提示，做在车辆信心中
* */

public class BAIC_D50_DataDecorder extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "oudi BAIC_EC_DataDecorder-->";

    private byte[] airArr = null;
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    int[] AIR_INVISIBLE_ID = {R.id.air_set_ion, R.id.air_set_wind_up_down,
            R.id.air_set_dual,R.id.air_set_ac_max,
            R.id.air_set_wind_pall_down,R.id.air_set_wind_palle,
            R.id.air_set_wind_up, R.id.air_set_wind_down,
            R.id.air_set_left_heat, R.id.air_set_right_heat};

    int[] VISIBLE_ID = {R.id.air_set_ac,R.id.air_set_wind_mode,
            R.id.air_set_fornt_heat, R.id.air_set_back_heat,
            R.id.air_set_air_off_on,
            R.id.air_set_heat,R.id.air_set_cycle_btn
    };

    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_air, R.string.main_carAir},
            { R.drawable.can_panorama, R.string.raz_chAn_cam },
    };

    private CanbusData_BAIC mCanbusData;

    public BAIC_D50_DataDecorder(Context mContext) {
        super(mContext);
        // TODO Auto-generated constructor stub
        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        //
        //行车雷达
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        //
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_BAIC();
        }
        initSetting();
        init360();
    }

    private void init360() {
        mRadarOnClick = new BAIC_D50_DataDecorder.ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            //
            @Override
            public void OnTouch(View v, MotionEvent event) {
                byte[] data = new byte[7];
                data[0] = (byte) 0x98;
                data[1] = 0x05;
                if(SystemInfo.getInstance().is1280X720()){
                    data[3] = Util.HiByte((char) (event.getX()*(0.625)));
                    data[4] = Util.LoByte((char) (event.getX()*(0.625)));
                    data[5] = Util.HiByte((char) (event.getY()*(0.666)));
                    data[6] = Util.LoByte((char) (event.getY()*(0.666)));
                }else if(SystemInfo.getInstance().is800x480()){
                    data[3] = Util.HiByte((char) event.getX());
                    data[4] = Util.LoByte((char) event.getX());
                    data[5] = Util.HiByte((char) (event.getY()));
                    data[6] = Util.LoByte((char) (event.getY()));
                }else{
                    //1024x600
                    data[3] = Util.HiByte((char) (event.getX()*(0.78125)));
                    data[4] = Util.LoByte((char) (event.getX()*(0.78125)));
                    data[5] = Util.HiByte((char) (event.getY()*(0.8)));
                    data[6] = Util.LoByte((char) (event.getY()*(0.8)));
                }

                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        init360View();
                        data[2] = 0x01;
                        sendCmdToCan(data, data.length);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        break;
                    case MotionEvent.ACTION_UP:
                        data[2] = 0x00;
                        sendCmdToCan(data, data.length);
                        break;
                }
            }
        });
    }

    Button btn_warning;
    private LinearLayout layout_360_ctrl = null;

    private void init360View() {
        layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
        layout_360_ctrl.setVisibility(View.VISIBLE);
        layout_360_ctrl=null;
        ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
        camera_close.setVisibility(View.VISIBLE);

        Button btn_temp;
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
        btn_temp.setVisibility(View.GONE);
        btn_temp.setText(R.string.camera_error);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
        btn_temp.setVisibility(View.GONE);
        btn_temp.setText(R.string.str_baic_rear);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
        btn_temp.setVisibility(View.GONE);
        btn_temp.setText(R.string.str_baic_left);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
        btn_temp.setVisibility(View.GONE );
        btn_temp.setText(R.string.str_baic_right);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
        btn_temp.setVisibility(View.GONE );
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_state);
        btn_temp.setVisibility(View.GONE );
        btn_temp.setText(R.string.panorama);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.quanjing_standard);
        btn_temp.setVisibility(View.GONE );
        btn_temp.setText(R.string.str_fullscreen_front);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.quanjing_180view);
        btn_temp.setVisibility(View.GONE );
        btn_temp.setText(R.string.str_fullscreen_rear);
        //
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
        btn_temp.setVisibility(View.VISIBLE);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
        btn_temp.setVisibility(View.VISIBLE);
        myHandler.sendEmptyMessage(SHOW_DIALOG);

        myHandler.removeMessages(DISMISS_ICON);
        myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
    }


    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        byte[] pData = new byte[3];
        pData[0] = (byte) 0x90;
        pData[1] = 0x01;
        pData[2] = 0x23;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x40;
        sendCmdToCan(pData, pData.length);
    }

    private String getCarState(int para){
        String result = "";
        if(para == 0){
            result=getStr(R.string.super_high_alarm_0);
        }else if(para == 1){
            result=getStr(R.string.vehicle_exception);
        }else if(para == 2){
            result=getStr(R.string.vehicle_error);
        }
        return result;
    }

    private String getPowerStream(int para){
        String result = "";
        if(para == 0){
            result=getStr(R.string.machine_stop);
        }else if(para == 1){
            result=getStr(R.string.istop_ready_1);
        }else if(para == 2){
            result=getStr(R.string.hw_jh_engy_drive);
        }else if(para == 3){
            result=getStr(R.string.hw_jac_power_cyc);
        }else if(para == 4){
            result=getStr(R.string.fast_charging_mode);
        }else if(para == 5){
            result=getStr(R.string.slow_charging_mode);
        }else if(para == 6){
            result=getStr(R.string.slow_charging_mode);
        }else if(para == 7){
            result=getStr(R.string.discharging_mode);
        }
        return result;
    }

    @Override
    public CanbusData_BAIC getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_BAIC();
        }
        return mCanbusData;
    }

    public int[][] getMainMenuItemData() {
        if (CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_EC_EC180
                || CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_EC_EC5) {
            Menu[2][0]=0;
            Menu[3][0]=0;
        }
        return Menu;
    }

    //车门数据有变化才刷新
    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {
        mDoorView.mFront = Util.getData(pData[2], 2);
        mDoorView.mRear = Util.getData(pData[2], 3);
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
            if (old_door_data != Util.getData(pData[2], 2, 7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(pData[2], 2, 7);
    }

    private void ReadRearRadarInfo(byte[] pData, int size) {

        mRadarVedioView.mRearLeft = getRadarLevel(Util.byteToInt(pData[2]),4);
        mRadarView.mRearLeft = getRadarLevel(Util.byteToInt(pData[2]),4);
        mRadarVedioView.mRearMidLeft = getRadarLevel(Util.byteToInt(pData[3]),4);
        mRadarView.mRearMidLeft = getRadarLevel(Util.byteToInt(pData[3]),4);
        mRadarVedioView.mRearMidRight = getRadarLevel(Util.byteToInt(pData[4]),4);
        mRadarView.mRearMidRight = getRadarLevel(Util.byteToInt(pData[4]),4);

        mRadarVedioView.mRearRight = getRadarLevel(Util.byteToInt(pData[5]),4);
        mRadarView.mRearRight = getRadarLevel(Util.byteToInt(pData[5]),4);

        if (mbackCarStatus == START) {
            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadFrontRadarInfo(byte[] pData, int size) {

        mRadarVedioView.mFrontLeft = getRadarLevel(Util.byteToInt(pData[2]),4);
        mRadarView.mFrontLeft = getRadarLevel(Util.byteToInt(pData[2]),4);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(Util.byteToInt(pData[3]),4);
        mRadarView.mFrontMidLeft = getRadarLevel(Util.byteToInt(pData[3]),4);
        mRadarVedioView.mFrontMidRight = getRadarLevel(Util.byteToInt(pData[4]),4);
        mRadarView.mFrontMidRight = getRadarLevel(Util.byteToInt(pData[4]),4);

        mRadarVedioView.mFrontRight = getRadarLevel(Util.byteToInt(pData[5]),4);
        mRadarView.mFrontRight = getRadarLevel(Util.byteToInt(pData[5]),4);

        if (mbackCarStatus == START) {
            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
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
    private int getRadarLevel(int data, int level) {
        int radarData = 0;
        radarData = data & 0xff;
        int level_temp = 0;

        if (radarData == 0) {
            level_temp = 8;
        }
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
                if (radarData < 8) {
                    level_temp = 8 - radarData;
                }
                Log.i(TAG, "level temp " + level_temp);
                break;
        }

        return level_temp;
    }

    /**
     * @param pData
     * @param size
     */
    int old_outdoor_data = 0;
    int temp_unit = 1;
    float step = 0.5f;
    int old_fog_flag;
    int old_auto_level;

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));

        if (Util.getData(pData[2], 5) == 0) { //外循环
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5) == 1) { //内循环
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 4));
        air_obj.rearDisFog(Util.getData(pData[2], 3));
        air_obj.setHeat(Util.getData(pData[2], 0));

        air_obj.windMode(dealWindMode(Util.get1byteToShort(pData[3])));
        if(Util.get1byteToShort(pData[3]) == 5){
            air_obj.frontDisFog(1);
        }else{
            air_obj.frontDisFog(0);
        }
        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[4]);

        int temp = Util.get1byteToShort(pData[5]) + 17;
        if(temp < 18){
            air_obj.setLeftTemp("LO");
            air_obj.setRightTemp("LO");
        }else if(temp >32){
            air_obj.setLeftTemp("HI");
            air_obj.setRightTemp("HI");
        }else{
            air_obj.setLeftTemp("" + temp + "℃");
            air_obj.setRightTemp("" + temp + "℃");
        }
        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        //super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        } else if(imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if(imageID == R.drawable.can_panorama) {
            handle360Video(true);
        }
    }


    private void readPanelInfo(byte[] pData, int size){
        if(pData[3] == 0x01){
            handleSWCPress(pData[2]&0xFF);
        } else if(pData[3] == 0x00){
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05: //(接电话和切蓝牙模式)
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06://(挂电话/静音)(有电话时为挂断,无电话时静音)
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07: //  SRC
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x11:
                dealAirSet();
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x17://J_LINK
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

    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_PARALLEL;
            case 0x02:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x03:
                return MyContants.WM_DOWN;
            case 0x04:
                return MyContants.WM_UP_DOWN;
            case 0x05:
                return MyContants.WM_UP_PARALLEL;
            default:
                return MyContants.WM_UNKNOWN;
        }
    }

    /**
     * 0到54 范围
     * -x : 左
     * x : 右
     *
     * @param pData
     */
    private void readAngleInfo(byte pData[], int size) {
        int eps = 0;
        int direction = 1;
        short tmpdata = (short) ((pData[2] & 0xFF) + ((pData[3] & 0xFF) << 8));

        if (tmpdata > 0) {
            direction = -1;
            eps = tmpdata / 100;
        } else {
            direction = 1;
            eps = -(tmpdata / 100);
        }

        if (eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    public IAir getAirBean() {
        if (air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }

    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirView;
    }

    int mUSBTotleIndex;
    int mUSBCurrentIndex;
    int mUSBHour;
    int mUSBMinute;
    int mUSBSecond;
    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        mUSBTotleIndex = mTotleIndex;
        mUSBCurrentIndex=mCurrentIndex;
        mUSBHour = mHour;
        mUSBMinute = mMinute;
        mUSBSecond = mSecond;
        sendMediaInfo();
    }
    private void sendMediaInfo() {

        Log.i("hkh","mCurrentIndex :"+mUSBCurrentIndex);
        byte[] pData = new byte[10];
        for (int index = 0; index < pData.length; index++) {
            pData[index] = 0x00;
        }
        pData[0] = (byte) 0xC0;
        pData[1] = 0x08;
        pData[2] = 0x08;
        pData[3] = 0x10;

        pData[4] = (byte) mUSBTotleIndex;
        pData[5] = (byte) mUSBCurrentIndex;
        pData[6] = (byte) mUSBTotleIndex;
        pData[7] = (byte) mUSBHour;
        pData[8] = (byte) mUSBMinute;
        pData[9] = (byte) mUSBSecond;

        if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
            sendCmdToCan(pData, pData.length);
        }

        String className = "UTF-16LE";
        byte[] ID3data = new byte[34];
        ID3data[0] = 0x70;
        ID3data[1] = 32;
        ID3data[2] = 0x10;
        if (MediaInfo.MediaInfo_mTitle.length() > 0) {
            try {
                byte[] TitleArray = MediaInfo.MediaInfo_mTitle.getBytes(className);
                if (TitleArray.length > 30) {
                    System.arraycopy(TitleArray, 0, ID3data, 3, 30);
                } else {
                    System.arraycopy(TitleArray, 0, ID3data, 3,TitleArray.length);
                }
                sendCmdToCan(ID3data, ID3data.length);
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
    }

    @Override
    public boolean RadioInfo() {
        byte[] data = new byte[10];
        data[0] = (byte) 0xC0;
        data[1] = 0x08;
        data[2] = 0x01;
        data[3] = 0x01;
        if(RadioInfoData.RadioInfo_band == 0){//FM1
            data[4] = 0x01;
        }else if(RadioInfoData.RadioInfo_band == 1){//FM2
            data[4] = 0x02;
        }else if(RadioInfoData.RadioInfo_band == 2){//FM3
            data[4] = 0x03;
        }else if(RadioInfoData.RadioInfo_band == 3){//AM1
            data[4] = 0x11;
        }else if(RadioInfoData.RadioInfo_band == 4){//AM2
            data[4] = 0x12;
        }
        data[5] = (byte) RadioInfoData.RadioInfo_Freq;
        data[6] = (byte) (RadioInfoData.RadioInfo_Freq>>8);
        data[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
        sendCmdToCan(data, data.length);
        return false;
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        byte[] data = new byte[15];
        data[0] = (byte) 0xC6;
        data[1] = 13;
        switch(BTinfo2.bt_status){
            case BTinfo2.CALL_STATE_FREE:
                data[2] = 0x00;
                break;
            case BTinfo2.CALL_STATE_RINGING:
                data[2] = 0x01;
                break;
            case BTinfo2.CALL_STATE_DIALING:
                data[2] = 0x02;
                break;
            case BTinfo2.CALL_STATE_INCALL:
                data[2] = 0x03;
                break;
        }
        data[3] = 0x01;
        String text = BTinfo.mBTCALLNumber;
        try {
            byte[] array = text.getBytes("ISO-8859-1");
            if(array.length>0 && array.length <12) {
                System.arraycopy(array, 0, data, 4, array.length);
            }
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        sendCmdToCan(data, data.length);
    }

    //语音控制
    @Override
    public void voiceCtrl(int voice_key) {
        super.voiceCtrl(voice_key);
        switch (voice_key){
            case VoiceCtrlContants.AIR_OPEN_AIR: //打开空调
                sendStringCmd("8F020101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR: //关闭空调
                sendStringCmd("8F020100");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD: //风量加
                sendStringCmd("8F0202AA");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC: //风量减
                sendStringCmd("8F0202BB");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC_REAR:
                sendStringCmd("8F0202BB");
                break;
            case VoiceCtrlContants.AIR_PALL_WIND_MODE:
                sendStringCmd("8F020400");
                break;
            case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
                sendStringCmd("8F020401");
                break;
            case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
                sendStringCmd("8F020403");
                break;
            case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
                sendStringCmd("8F020404");
                break;

            case VoiceCtrlContants.AIR_OPEN_AC:
                sendStringCmd("8F020500");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AC:
                sendStringCmd("8F020501");
                break;
            case VoiceCtrlContants.AIR_HEAT_MODE:
                sendStringCmd("8F020601");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AUTO:
                sendStringCmd("8F020800");
                break;
            case VoiceCtrlContants.AIR_OPEN_AUTO:
                sendStringCmd("8F020801");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
                sendStringCmd("8F020901");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
                sendStringCmd("8F020900");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
                sendStringCmd("8F020A01");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
                sendStringCmd("8F020A00");
                break;
        }
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub

    }

    @Override
    public void eqBalanceInfoChang() {

    }


    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub

        byte cmdByte[] = new byte[7];
        cmdByte[0] = (byte) 0xC7;
        cmdByte[1] = (byte) 0x05;
        cmdByte[2] = (byte) 0x00;
        cmdByte[3] = (byte) 0x00;
        cmdByte[4] = (byte) 0x00;
        cmdByte[5] = (byte) 0x00;
        cmdByte[6] = (byte) 0x00;

        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) (0x01 << 7);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) (0x01 << 6);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) (0x01 << 5);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) (0x01 << 4);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) (0x01 << 3);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) (0x01 << 1);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) (0x01 << 3);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) (0x01 << 2);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) (0x01 << 1);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) (0x01 << 0);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) (0x01 << 0);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[5] = (byte) (0x01 << 7);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[5] = 0x00;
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
        //acc 上电时，发送时间信息。
        if (AccOn == 1) {

        }
    }

    int preMin = -1;
    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();

        ContentResolver cv = mServiceContext.getContentResolver();
        String strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);
        Calendar mCalendar = Calendar.getInstance();

        if (preMin != mCalendar.get(Calendar.MINUTE)) {

            preMin = mCalendar.get(Calendar.MINUTE);
            byte[] set_data = new byte[8];
            set_data[0] = (byte) 0x84;
            set_data[1] = (byte) 0x06;
            set_data[2] = (byte) (mCalendar.get(Calendar.YEAR) - 2000);
            set_data[3] = (byte) (mCalendar.get(Calendar.MONTH) + 1);
            set_data[4] = (byte) mCalendar.get(Calendar.DATE);
            set_data[5] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
            set_data[6] = (byte) mCalendar.get(Calendar.MINUTE);
            if(strTimeFormat != null && strTimeFormat.equals("12")){
                set_data[7] = 0x01;
            }else{
                set_data[7] = 0x00;
            }
            sendCmdToCan(set_data, set_data.length);
        }

        Time t = new Time();
        t.setToNow();
        if (t.second%3==0x00) {//car type
            byte[] data = new byte[4];
            data[0] = (byte) 0xee;
            data[1] = (byte) 0x02;
            data[2] = (byte) 0x01;
            if (CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_EC_D50_LO) {
                data[3] = (byte) 0x01;
            } else if (CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_EC_D50_HI) {
                data[3] = (byte) 0x02;
            } else if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_EC_X55_LO){
                data[3] = 0x03;
            }else if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_EC_X55_HI){
                data[3] = 0x04;
            }else if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_EC_X35){
                data[3] = 0x05;
            }else{
                data[3] = 0x06;
            }
            sendCmdToCan(data, 4);
        }
    }
    public void ConnectCanBox(boolean connect) {
        if (connect) {
            // 请求数据
            RequestData();
        } else {

        }
    }

    ISettingItem item0x860101 = new SettingItem(); //日间行车灯
    ISettingItem item0x860102 = new SettingItem(); //伴我回家
    ISettingItem item0x860103 = new SettingItem(); //变道闪烁次数
    ISettingItem item0x860201 = new SettingItem(); //自动落锁
    ISettingItem item0x860202 = new SettingItem(); //上锁成功提示音
    ISettingItem item0x860203 = new SettingItem(); //上锁失败提示音
    ISettingItem item0x860204 = new SettingItem(); //下电解锁
    ISettingItem item0x860301 = new SettingItem(); //低功耗设置
    ISettingItem item0x860302 = new SettingItem(); //能量回收强度
    ISettingItem item0x860401 = new SettingItem(); //盲点检测
    ISettingItem item0x860402 = new SettingItem(); //车道偏离预警
    ISettingItem item0x860403 = new SettingItem(); //报警方式
    ISettingItem item0x860404 = new SettingItem(); //灵敏度
    ISettingItem item0x860501 = new SettingItem(); //单踏板
    ISettingItem item0x860502 = new SettingItem(); //蠕行

    ISettingItem item0x380007 = new SettingItem(); //刹车踏板状态

    ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
    IMenuItem menuSetting_one =new MenuItem();

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    private void initSetting() {

        String str_0x860101[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "8603010100", "8603010101" } };
        String str_0x860102[][] = { { getStr(R.string.OFF),getStr(R.string.golr_10s), getStr(R.string.golr_20s),
                getStr(R.string.lighting_time_30s) , getStr(R.string.lighting_time_60s), getStr(R.string.zotye6)},
                { "8603010200", "8603010201" , "8603010202"
                        , "8603010203", "8603010204", "8603010205"} };
        String str_0x860103[][] = { { getStr(R.string.ThreeTimes), getStr(R.string.FiveTimes) , getStr(R.string.SevenTimes)},
                { "8603010300", "8603010301", "8603010302" } };
        String str_0x860201[][] = { { getStr(R.string.OFF), "5"+getStr(R.string.KmH), "10"+getStr(R.string.KmH)
                , "15"+getStr(R.string.KmH), "20"+getStr(R.string.KmH)},
                { "8603020100", "8603020101" , "8603020102" , "8603020103", "8603020104"} };
        String str_0x860202[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "8603020200", "8603020201" } };
        String str_0x860203[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "8603020300", "8603020301" } };
        String str_0x860204[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "8603020400", "8603020401" } };
        String str_0x860301[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "8603030100", "8603030101" } };
        String str_0x860302[][] = { { getStr(R.string.Weak), getStr(R.string.medium), getStr(R.string.strong) },
                { "8603030200", "8603030201" , "8603030202"} };
        String str_0x860401[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "8603040100", "8603040101" } };
        String str_0x860402[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "8603040200", "8603040201" } };
        String str_0x860403[][] = { { getStr(R.string.interface_), getStr(R.string.interface_sound) },
                { "8603040300", "8603040301" } };
        String str_0x860404[][] = { { getStr(R.string.Low), getStr(R.string.High) },
                { "8603040400", "8603040401" } };
        String str_0x860501[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "", "" } };
        String str_0x860502[][] = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "", "" } };

        String str_0x380007[][] = { { getStr(R.string.loosen), getStr(R.string.foot_press) },
                { "", "" } };

        setISettingItem(item0x860101,getStr(R.string.Doblo_DaytimeDrivingLights),str_0x860101,0,0,0);
        setISettingItem(item0x860102,getStr(R.string.company_home),str_0x860102,0,0,0);
        setISettingItem(item0x860103,getStr(R.string.flash_times_when_changing_lanes),str_0x860103,0,0,0);
        setISettingItem(item0x860201,getStr(R.string.auto_lock),str_0x860201,0,0,0);
        setISettingItem(item0x860202,getStr(R.string.locking_success_sound),str_0x860202,0,0,0);
        setISettingItem(item0x860203,getStr(R.string.locking_failure_sound),str_0x860203,0,0,0);
        setISettingItem(item0x860204,getStr(R.string.power_down_unlock),str_0x860204,0,0,0);
        setISettingItem(item0x860301,getStr(R.string.low_power_consumtion_settting),str_0x860301,0,0,0);
        setISettingItem(item0x860302,getStr(R.string.energy_recycle_strength),str_0x860302,0,0,0);
        setISettingItem(item0x860401,getStr(R.string.blind_spot_monitor),str_0x860401,0,0,0);
        setISettingItem(item0x860402,getStr(R.string.lane_depatrue_warning),str_0x860402,0,0,0);
        setISettingItem(item0x860403,getStr(R.string.BNR_HAVEL_CAR_ALERT),str_0x860403,0,0,0);
        setISettingItem(item0x860404,getStr(R.string.sensitivity),str_0x860404,0,0,0);
        setISettingItem(item0x860501,getStr(R.string.single_pedal),str_0x860501,0,0,0);
        setISettingItem(item0x860502,getStr(R.string.crawl),str_0x860502,0,0,0);

        setISettingItem(item0x380007,getStr(R.string.state_pedal),str_0x380007,MyContants.SETTING_NO_DIALOG,0,0);

        if(item0x860402.getItemIndex()==0){
            item0x860403.setItemType(MyContants.SETTING_NO_DIALOG);
            item0x860404.setItemType(MyContants.SETTING_NO_DIALOG);
        }else {
            item0x860403.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item0x860404.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if(item0x380007.getItemIndex()==0){
            item0x860501.setItemType(MyContants.SETTING_NO_DIALOG);
            item0x860502.setItemType(MyContants.SETTING_NO_DIALOG);
        }else {
            item0x860501.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item0x860502.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }


        settingList_one.clear();

        settingList_one = addToSettingItem(settingList_one, item0x860101);
        settingList_one = addToSettingItem(settingList_one, item0x860102);
        settingList_one = addToSettingItem(settingList_one, item0x860103);
        settingList_one = addToSettingItem(settingList_one, item0x860201);
        settingList_one = addToSettingItem(settingList_one, item0x860202);
        settingList_one = addToSettingItem(settingList_one, item0x860203);
        settingList_one = addToSettingItem(settingList_one, item0x860204);
        settingList_one = addToSettingItem(settingList_one, item0x860301);
        settingList_one = addToSettingItem(settingList_one, item0x860302);
        settingList_one = addToSettingItem(settingList_one, item0x860401);
        settingList_one = addToSettingItem(settingList_one, item0x860402);
        settingList_one = addToSettingItem(settingList_one, item0x860403);
        settingList_one = addToSettingItem(settingList_one, item0x860404);
        settingList_one = addToSettingItem(settingList_one, item0x860501);
        settingList_one = addToSettingItem(settingList_one, item0x860502);
        settingList_one = addToSettingItem(settingList_one, item0x380007);

        menuSetting_one.setMenuTitle("setting");
        menuSetting_one.setSettingItem(settingList_one);

        allMenu = addToMenu(allMenu, menuSetting_one);

    }

    private void setISettingItem(ISettingItem item, String title, String[][] sDialogStr, int type,int min,int max) {
        if(item == null){
            item = new SettingItem();
        }
        item.setItemTitle(title);
        if(type == MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT){

            item.setItemDialogObject(sDialogStr);
            item.setItemType(type);
            item.setItemIndexMax(max);
            item.setItemIndexMin(min);
            item.setItemIndex(min);
            item.setShowValue(min+"km/h");
        }else if(type != 0 && type != MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT){
            item.setItemType(type);
            item.setItemDialogStr(sDialogStr);
        }else {
            item.setItemDialogStr(sDialogStr);

        }
    }

    private void ReadSettingInfo(byte[] pData, int size) {
        if((pData[0] & 0xFF) == (byte)0x38){
            item0x380007.setItemIndex(Util.getData(pData[2] ,7));
            item0x860501.setItemIndex(Util.getData(pData[2] ,6));
            item0x860502.setItemIndex(Util.getData(pData[2] ,5));

        }else if((pData[0] & 0xFF) == (byte)0x37){
            if((pData[2] & 0xFF) == 0x01){
                if((pData[3] & 0xFF) == 0x01){
                    item0x860101.setItemIndex(Util.get1byteToShort(pData[4]));
                }else if((pData[3] & 0xFF) == 0x02) {
                    item0x860102.setItemIndex(Util.get1byteToShort(pData[4]));
                }else if((pData[3] & 0xFF) == 0x03) {
                    item0x860103.setItemIndex(Util.get1byteToShort(pData[4]));
                }
            }else if((pData[2] & 0xFF) == 0x02) {
                if((pData[3] & 0xFF) == 0x01){
                    item0x860201.setItemIndex(Util.get1byteToShort(pData[4]));
                }else if((pData[3] & 0xFF) == 0x02) {
                    item0x860202.setItemIndex(Util.get1byteToShort(pData[4]));
                }else if((pData[3] & 0xFF) == 0x03) {
                    item0x860203.setItemIndex(Util.get1byteToShort(pData[4]));
                }else if((pData[3] & 0xFF) == 0x04) {
                    item0x860204.setItemIndex(Util.get1byteToShort(pData[4]));
                }
            }else if((pData[2] & 0xFF) == 0x03) {
                if((pData[3] & 0xFF) == 0x01){
                    item0x860301.setItemIndex(Util.get1byteToShort(pData[4]));
                }else if((pData[3] & 0xFF) == 0x02) {
                    item0x860302.setItemIndex(Util.get1byteToShort(pData[4]));
                }
            }else if((pData[2] & 0xFF) == 0x04) {
                if((pData[3] & 0xFF) == 0x01){
                    item0x860401.setItemIndex(Util.get1byteToShort(pData[4]));
                }else if((pData[3] & 0xFF) == 0x02) {
                    item0x860402.setItemIndex(Util.get1byteToShort(pData[4]));
                }else if((pData[3] & 0xFF) == 0x03) {
                    item0x860403.setItemIndex(Util.get1byteToShort(pData[4]));
                }else if((pData[3] & 0xFF) == 0x04) {
                    item0x860404.setItemIndex(Util.get1byteToShort(pData[4]));
                }
            }
//            else if((pData[2] & 0xFF) == 0x05) {
//                if((pData[3] & 0xFF) == 0x01){
//                    item0x860501.setItemIndex(Util.get1byteToShort(pData[4]));
//                }else if((pData[3] & 0xFF) == 0x02) {
//                    item0x860502.setItemIndex(Util.get1byteToShort(pData[4]));
//                }
//            }
        }
        if(item0x860402.getItemIndex()==0){
            item0x860403.setItemType(MyContants.SETTING_NO_DIALOG);
            item0x860404.setItemType(MyContants.SETTING_NO_DIALOG);
        }else {
            item0x860403.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item0x860404.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        if(item0x380007.getItemIndex()==0){
            item0x860501.setItemType(MyContants.SETTING_NO_DIALOG);
            item0x860502.setItemType(MyContants.SETTING_NO_DIALOG);
        }else {
            item0x860501.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item0x860502.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    int mStatePedal = 0;
    int mStateCrawl = 0;
    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        byte[] data = new byte[4];
        data[0] = (byte) 0x85;
        data[1] = 0x01;
        data[2] = 0x00;

        if(iSettingItem.getItemTitle().equals(getStr(R.string.single_pedal))){
            mStateCrawl=item0x860502.getItemIndex();
            byte[] dataTemp = new byte[2];
            dataTemp[0] = (byte) (which << 7);
            dataTemp[1] = (byte) (mStateCrawl << 6);
            data[2] = (byte) (dataTemp[0] | dataTemp[1]);
            sendCmdToCan(data,data.length);

        } else if(iSettingItem.getItemTitle().equals(getStr(R.string.crawl))){
            mStatePedal=item0x860501.getItemIndex();
            byte[] dataTemp = new byte[2];
            dataTemp[0] = (byte) (mStatePedal << 7);
            dataTemp[1] = (byte) (which << 6);
            data[2] = (byte) (dataTemp[0] | dataTemp[1]);
            sendCmdToCan(data,data.length);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }


    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    // map mileage traveled to environment protect title
    private String getProtect(int value) {
        if (value == 0x0) {
            return getStr(R.string.recycle_title_0);
        } else if (value == 0x01) {
            return getStr(R.string.recycle_title_1);
        } else if (value == 0x02) {
            return getStr(R.string.recycle_title_2);
        } else if (value == 0x03) {
            return getStr(R.string.recycle_title_3);
        } else if (value == 0x04) {
            return getStr(R.string.recycle_title_4);
        } else if (value == 0x05) {
            return getStr(R.string.recycle_title_5);
        } else if (value == 0x06) {
            return getStr(R.string.recycle_title_6);
        } else if (value == 0x07) {
            return getStr(R.string.recycle_title_7);
        } else if (value == 0x08) {
            return getStr(R.string.recycle_title_8);
        } else if (value == 0x09) {
            return getStr(R.string.recycle_title_9);
        } else if (value == 0x0A) {
            return getStr(R.string.recycle_title_A);
        } else if (value == 0x0B) {
            return getStr(R.string.recycle_title_B);
        } else if (value == 0x0C) {
            return getStr(R.string.recycle_title_C);
        } else if (value == 0x0D) {
            return getStr(R.string.recycle_title_D);
        } else if (value == 0x0E) {
            return getStr(R.string.recycle_title_E);
        } else if (value == 0x0F) {
            return getStr(R.string.recycle_title_F);
        } else if (value == 0x10) {
            return getStr(R.string.recycle_title_10);
        } else if (value == 0x11) {
            return getStr(R.string.recycle_title_11);
        } else if (value == 0x12) {
            return getStr(R.string.recycle_title_12);
        } else if (value == 0x13) {
            return getStr(R.string.recycle_title_13);
        } else {
            return getStr(R.string.recycle_title_14);
        }
    }

    // map mileage traveled to tree plant
    private int mapToTreePlant(int totalMileageTraveled) {
        if (totalMileageTraveled < 51) {
            return 0;
        } else if (totalMileageTraveled < 153) {
            return 1;
        } else if (totalMileageTraveled < 255) {
            return 2;
        } else if (totalMileageTraveled < 357) {
            return 3;
        } else {
            return 4;
        }
    }

    // map battery to Battery Frame
    private int mapToBatteryFrame(int battery) {
        if (battery == 0x00) {
            return 0;
        } else if (battery == 0x01) {
            return 1;
        } else if (battery == 0x02) {
            return 2;
        } else if (battery == 0x03) {
            return 3;
        } else if (battery == 0x04) {
            return 4;
        } else if (battery == 0x05) {
            return 5;
        } else if (battery == 0x06) {
            return 6;
        } else if (battery == 0x07) {
            return 7;
        } else if (battery == 0x08) {
            return 8;
        } else if (battery == 0x09) {
            return 9;
        } else {
            return 10;
        }
    }

    ICarInfoItem total_mileage_traveled = new CarInfoItem();        //已行驶里程
    ICarInfoItem reduce_CO2_emissions = new CarInfoItem();          //减少CO2 排放量
    ICarInfoItem environment_protect_title = new CarInfoItem();     //环保等级称号
    ICarInfoItem info_tree_plant = new CarInfoItem();               //相当于种植树
    ICarInfoItem info_car_state = new CarInfoItem();                //汽车状态
    ICarInfoItem info_power_stream = new CarInfoItem();             //能量流
    ICarInfoItem info_battery = new CarInfoItem();                  //电量
    ICarInfoItem info_energy_consumption = new CarInfoItem();       //本次能耗
    ICarInfoItem info_state_level = new CarInfoItem();              //状态等级

    ICarInfoItem info_time_charge = new CarInfoItem();              //剩余充电时间
    ICarInfoItem info_endurance = new CarInfoItem();              //续航

    //info list
    ArrayList<ICarInfoItem> myCarInfoList = null;

    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }


    int mTotalMileage = 0;
    int mEnvironmentProtect = 0;
    int mReduceCO2 = 0;
    int mInfoTreePlant = 0;
    int mInfoCarState = 0;
    int mInfoPowerStream = 0;
    int mInfoBattery = 0;
    int mInfoStateLevel = 0;
    int mInfoTimeCharge = 0;
    int mInfoEndurance = 0;

    private void ReadCarMsg(byte[] pData, int size) {
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }
        myCarInfoList.clear();

        if (pData[0] == 0x39) {

            mTotalMileage = Util.get3byteToInt(pData[2],pData[3],pData[4]);
            mEnvironmentProtect = Util.get1byteToShort(pData[5]);

            if(CanApp.getCanBusType() == AutoCanBusType.OD_BAIC_EC_EU5){
                mReduceCO2 = Util.get2byteToInt(pData[6],pData[7]);
            }else{
                mReduceCO2 = (Util.get2byteToInt(pData[6],pData[7])) / 10;
            }
            mInfoTreePlant = Util.get2byteToInt(pData[8],pData[9]);
            mInfoCarState = Util.getData(pData[10],4, 7);
            mInfoPowerStream = Util.getData(pData[10],0, 3);
            mInfoBattery = Util.get1byteToShort(pData[11]);
            mInfoStateLevel = Util.get1byteToShort(pData[12]);

            String sTotalMileage = mTotalMileage+"KM";
            String sEnvironmentProtect = getProtect(mEnvironmentProtect);
            String sReduceCO2 = mReduceCO2 + " Kg";
            String sInfoTreePlant = mInfoTreePlant+getStr(R.string.tree_unit);
            String sInfoCarState = getCarState(mInfoCarState);
            String sInfoPowerStream = getPowerStream(mInfoPowerStream);
            String sInfoBattery = mapToBatteryFrame(mInfoBattery) + getStr(R.string.battery_unit);
//            String sInfoStateLevel = getPowerStream(mInfoStateLevel);
            String sInfoStateLevel = mInfoStateLevel+"";

            setICarInfoItem(total_mileage_traveled,getStr(R.string.djgm_total_trip),sTotalMileage);
            setICarInfoItem(reduce_CO2_emissions,getStr(R.string.reduce_co2),sEnvironmentProtect);
            setICarInfoItem(environment_protect_title,getStr(R.string.recycle_title),sReduceCO2);
            setICarInfoItem(info_tree_plant,getStr(R.string.plant_trees),sInfoTreePlant);
            setICarInfoItem(info_car_state,getStr(R.string.vehicle_state),sInfoCarState);
            setICarInfoItem(info_power_stream,getStr(R.string.power_stream),sInfoPowerStream);
            setICarInfoItem(info_battery,getStr(R.string.quantity_eletric_charge),sInfoBattery);
            setICarInfoItem(info_state_level,getStr(R.string.str_state_level),sInfoStateLevel);

        }else if (pData[0] == 0x42) {

            mInfoTimeCharge = Util.get2byteToInt(pData[2],pData[3]);
            String sInfoTimeCharge = mInfoTimeCharge+getStr(R.string.str_M_time);
            if(pData[2] == 0x00 && pData[3] == 0x00){
                sInfoTimeCharge = "--";
            }
            setICarInfoItem(info_time_charge,getStr(R.string.str_time_Charge),sInfoTimeCharge);

        }else if (pData[0] == 0x43) {
            mInfoEndurance = Util.get2byteToInt(pData[2],pData[3]);
            String sInfoEndurance = mInfoEndurance+getStr(R.string.xbs_bnbn_unitkm);
            setICarInfoItem(info_endurance,getStr(R.string.raise_available_trip),sInfoEndurance);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void setICarInfoItem(ICarInfoItem item, String mTitle, String sValue) {
        if(item == null){
            item= new CarInfoItem();
        }
        item.setTitle(mTitle);
        item.setValue(sValue);
        if (!myCarInfoList.contains(item)) {
            myCarInfoList.add(item);
        }
    }

    private String getResult(float value, int mParam ,String str0, String str1) {
        String mResult = null;
        if(value == mParam){
            mResult = str0;
        }else{
            mResult = str1;
        }
        return mResult;
    }


    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0] & 0xFF) {
            case 0x21: // 方控信息
                readPanelInfo(pData, size);
                break;
            case 0x23: // 空调信息
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x24: // 车门信息
                ReadDoorInfo(pData, size);
                break;
            case 0x27: // 后方雷达
                ReadRearRadarInfo(pData, size);
                break;
            case 0x28: // 前方雷达
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x29: //ESP 方向盘转角
                readAngleInfo(pData, size);
                break;
            case 0x37: // 车辆信息
            case 0x38: // 车辆信息
                ReadSettingInfo(pData, size);
                break;
            case 0x39: // 车辆信息 1
            case 0x42:
            case 0x43:
                ReadCarMsg(pData, size);
                break;
            case 0x50:
                Read360Info(pData, size);
                break;
            case 0x7F: // 版本信息
                updateVersionInfo(mCanbusData,pData,size);
                break;
            case 0x7D:
                readVehicleInfo(pData);
                break;
        }
        return false;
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
            if (old_door_data_0x7d != Util.getData(pData[3], 2,7))
                mDoorView.RefreshWithoutTimeout();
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

    //360全景
    private ICarInfoItem info_360camera = new CarInfoItem();
    private int lineState = 0;
    private int modState = 0;

    private void Read360Info(byte[] pData, int size) {
        int iSOpen360 = Util.get1byteToShort(pData[2]);
        int iSWarning = Util.get1byteToShort(pData[5]);
        
        if(iSOpen360==1) {
            handle360Video(true);
        }else {
            handle360Video(false);
        }

        lineState = Util.getData(pData[4],6);
        modState = Util.getData(pData[4],5);
        myHandler.sendEmptyMessage(SHOW_DIALOG);

        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<>();
        }
        myCarInfoList.clear();
        Log.i("hkh","iSWarning :"+iSWarning);
        if(iSWarning == 1){
            info_360camera.setTitle(getStr(R.string.camera_sate));
            info_360camera.setValue(getStr(R.string.camera_error));
            if(!myCarInfoList.contains(info_360camera)){
                myCarInfoList.add(info_360camera);
            }
        }else{
            myCarInfoList.clear();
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
            Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
        }
    }

    private int mCurSource = 0;

    @Override
    public void ModeChangCallBack(int curMode, String packageName) {
        super.ModeChangCallBack(curMode, packageName);
        mCurSource = curMode;

        byte[] data = new byte[10];
        for (int index = 0; index < data.length; index++) {
            data[index] = 0x00;
        }
        data[0] = (byte) 0xC0;
        data[1] = 0x08;
        switch(curMode){
            case CanDataBaseDecorder.POWER_OFF:
                data[2] = 0x00;
                data[3] = 0x00;
                break;
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.TV:
                data[2] = 0x03;
                break;
            case AppMode.NAVI:
                data[2] = 0x04;
                break;
            case AppMode.BTHFP:
                data[2] = 0x05;
                data[3] = 0x40;
                break;
            case AppMode.IPOD:
                data[2] = 0x06;
                data[3] = 0x12;
                break;
            case AppMode.AUX:
                data[2] = 0x07;
                data[3] = 0x30;
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                sendMediaInfo();
                //USBInfo处理
                return;
            case AppMode.BTA2DP:
                data[2] = 0x0B;
                break;
            case AppMode.DVD:
                data[2] = 0x11;
                break;
            default:
                data[2] = 0x0C;
                data[2] = 0x30;
                break;
        }
        sendCmdToCan(data, data.length);
    }

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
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
        }
    }

    private static final int DISMISS_ICON=2;
    private static final int SHOW_DIALOG=3;
    private static final int CHANG_BG=1;
    private static final int MUTE_STATE=4;
    @SuppressLint("HandlerLeak")
    private Handler myHandler =new Handler(){

        public void handleMessage(Message msg) {

            switch(msg.what){
                case MUTE_STATE:
                    break;
                case CHANG_BG:
                    break;
                case DISMISS_ICON:
                    layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                    layout_360_ctrl.setVisibility(View.GONE);
                    layout_360_ctrl=null;

                    ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                    camera_close.setVisibility(View.GONE);

                    camera_close=null;
                    break;
                case SHOW_DIALOG:
                    Button btn_temp = null;
                    btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                    btn_temp.setTextSize(18);
                    if(lineState == 1){
                        btn_temp.setText(getStr(R.string.hw_haval_line)+"ON");
                    }else{
                        btn_temp.setText(getStr(R.string.hw_haval_line)+"OFF");
                    }
                    btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
                    btn_temp.setTextSize(18);
                    if(modState == 1){
                        btn_temp.setText("MOD"+getStr(R.string.off_on_function)+"ON");
                    }else{
                        btn_temp.setText("MOD"+getStr(R.string.off_on_function)+"OFF");
                    }
                    break;
            }
        };
    };
}
