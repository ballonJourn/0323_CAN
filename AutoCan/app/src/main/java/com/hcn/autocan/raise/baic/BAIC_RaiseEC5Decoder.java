package com.hcn.autocan.raise.baic;

import android.content.Context;
import android.os.Message;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.baic.CanbusData_Baic;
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
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * Created by xieyuguang
 * Date: 2019/8/21
 * Description:
 * 睿志诚 北汽 19款EC5新能源
 * 文档：睿志诚_北汽电动车_串口通信协议V1.03.004.pdf
 */
public class BAIC_RaiseEC5Decoder extends CanDataBaseDecorder {

    CanbusData_Baic mCanbusData = null;

    private boolean isAirQuality = true;    //空气质量变化位
    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
            R.id.air_set_dual,
            R.id.air_set_rear,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
//            R.id.air_set_auto,
            R.id.air_set_fornt_heat,
//            R.id.air_set_back_heat,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_wind_mode,
            R.id.air_set_heat,
    };

    int[] VISIBLE_ID_19EC5 = {
            R.id.air_set_wind_mode,
            R.id.air_set_fornt_heat,
            R.id.air_set_auto,
            R.id.air_set_ac,
            R.id.air_set_heat,
    };

    int[] AIR_INVISIBLE_ID_19EC5 = {
            R.id.air_set_ac_max,
            R.id.air_set_back_heat,
            R.id.air_set_ion,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
            R.id.air_set_dual,
            R.id.air_set_rear,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int[] VISIBLE_ID_18EU5 = {
            R.id.air_set_wind_mode,
            R.id.air_set_fornt_heat,
            R.id.air_set_auto,
            R.id.air_set_heat,
    };

    int[] AIR_INVISIBLE_ID_18EU5 = {
            R.id.air_set_ac_max,
            R.id.air_set_back_heat,
            R.id.air_set_ion,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
            R.id.air_set_dual,
            R.id.air_set_rear,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int[] VISIBLE_ID_20EU5 = {
            R.id.air_set_wind_mode,
            R.id.air_set_ac_max,
    };

    int[] AIR_INVISIBLE_ID_20EU5 = {
            R.id.air_set_ion,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
            R.id.air_set_dual,
            R.id.air_set_rear,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };


    int[] AIR_INVISIBLE_ID_X3 = {
            R.id.air_set_ion,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up,
            R.id.air_set_dual,
            R.id.air_set_rear,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_heat,
            R.id.air_set_auto,
//            R.id.air_set_fornt_heat,
//            R.id.air_set_back_heat,
    };

    int[] VISIBLE_ID_X3 = {
            R.id.air_set_ac_max,
            R.id.air_set_wind_mode,
    };

    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            { R.drawable.can_info, R.string.main_carinfo },
            { R.drawable.can_power, R.string.energy_consumption_this_time },
    };
    int[][] Menu_EC180 = {
            { R.drawable.can_info, R.string.main_carinfo },
            { R.drawable.can_power, R.string.energy_consumption_this_time },
    };

    int[][] Menu_EU5 = {
            { R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            { R.drawable.can_info, R.string.main_carinfo },
            { R.drawable.can_power, R.string.energy_consumption_this_time },
            { R.drawable.can_panorama, R.string.raz_chAn_cam },
    };

    int[][] Menu_D50 = {
            { R.drawable.can_setting, R.string.main_canset},
            { R.drawable.can_air, R.string.main_carAir},
            { R.drawable.can_panorama, R.string.raz_chAn_cam },
    };

    public BAIC_RaiseEC5Decoder(Context mContext) {
        super(mContext);

        air_obj = new AIR();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20_BJX3){
            air_obj.setVisibleID(VISIBLE_ID_X3);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_X3);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20EU5 ){
            air_obj.setVisibleID(VISIBLE_ID_20EU5);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_20EU5);
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18EU5){
            air_obj.setVisibleID(VISIBLE_ID_18EU5);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_18EU5);
        } else {
            air_obj.setVisibleID(VISIBLE_ID);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        }
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);

        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if(mCanbusData == null) {
            mCanbusData = new CanbusData_Baic();
        }
        //初始化车辆信息和设置
        initInfoList();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18EU5
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20EU5){
            initSetting0x86();
        }else {
            initSetting();
        }
        //全景
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18EU5
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50){
            mRadarOnClick = new MyRadarOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE );
                            imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);
                            //
                            Button btn_temp;
                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                            btn_temp.setText(getStr(R.string.wide_angle_view));
                            btn_temp.setVisibility(View.VISIBLE);
                            //
                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
                            btn_temp.setVisibility(View.VISIBLE);
                            mHandler.sendEmptyMessage(CHANG);
                            //
                            mHandler.removeMessages(DISMISS_ICON);
                            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                            //
                            sendScreenXY(event.getX(), event.getY(), (byte) 0x01);
                            break;
                        case MotionEvent.ACTION_UP:
                            sendScreenXY(event.getX(), event.getY(), (byte) 0x00);
                            break;
                        case MotionEvent.ACTION_MOVE:
                            break;
                    }
                }
            });
        }

    }

    @Override
    public void RequestData() {

    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null) {
            mCanbusData = new CanbusData_Baic();
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_17EC180) {
            return Menu_EC180;
        }
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18EU5
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20EU5) {
            return Menu_EU5;
        }
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50){
            return Menu_D50;
        }
        return Menu;
    }

    /**
     *
     * @param canActivity
     * @param imageID 资源ID
     */
    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity,int imageID) {
        if (canActivity == null) {
            return;
        }
        if(imageID == R.drawable.can_info){
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }else if(imageID == R.drawable.can_setting){
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
        else if(imageID == R.drawable.can_air){
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
        else if(imageID == R.drawable.can_tpms){
            canActivity.switchFragment(TpmsFragment.class.getName());
        }
        else if(imageID == R.drawable.can_power){
            canActivity.switchFragment(BaicEC5PowerFragment.class.getName());
        }
        if(imageID == R.drawable.can_panorama) {
            handle360Video(true);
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

    private byte [] airArr = null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[0]){
            case 0x21:
                if ((pData[3] & 0xff) == 1) {
                    handleSWCPress(pData[2] & 0xFF);
                } else if((pData[3] & 0xff) == 0) {
                    handleSWCRelease(mCurrentSWCKeyCode);
                    prekeycode = 0x00;
                }
                break;
            case 0x23:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                readAirInfo(pData,size);
                airArr = pData;
                break;
            case 0x27:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18EU5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20EU5){
                    readRadarInfo(pData);
                }
                break;
            case 0x29:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_19EC5) {
                    readTimeInfo(pData);
                }
                break;
            case 0x37:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18EU5
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20EU5){
                    readSettingInfo2(pData);
                }
                break;
            case 0x38:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_19EC5) {
                    readSettingInfo(pData, size);
                }
                break;
            case 0x39:
            case 0x41:
                readCarInfo(pData, size);
                break;
            case 0x40:
                break;
            case 0x50:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18EU5
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50){
                    read360State(pData);
                }
                break;
            case (byte) 0x7F:
                updateVersionInfo(mCanbusData,pData,size);
                break;

            //附件协议
            case 0x7D:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_19EC5
                 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50) {
                    readCarInfo_0x7D(pData, size);
                }
                break;
            case 0x7E:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_19EC5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50) {
                    readFuction(pData, size);
                }
                break;

            default:
                break;
        }
        return false;
    }

    //前一次的按键
    private int prekeycode = 0x00;
    @Override
    public void handleSWCPress(int keycode) {
        if(keycode == prekeycode) {
            return;
        }
        prekeycode = keycode;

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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x06:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                }
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x15://一键拍照
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
        }
    }

    @Override
    public void handleSWCRelease(int keycode) {
        if (mbSWCLongPress) {
            mbSWCLongPress = false;
            mHandler.removeMessages(SWC_LONG_PRESS);
            mCurrentSWCKeyCode = 0;
            mSWCKeyIntervalTime = 0;
            return;
        }
        mHandler.removeMessages(SWC_LONG_PRESS);
        if(keycode == OpandoraKeyIndex.KEY_POWER) {
            keycode = OpandoraKeyIndex.KEY_MUTE;
        }
        if (keycode != 0x00 ) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }

    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    @Override
    public void ModeChangCallBack(int curMode, String packageName) {
        super.ModeChangCallBack(curMode, packageName);
        byte[] data = new byte[10];
        data[0] = (byte) 0xC0;
        data[1] = 0x08;
        switch(curMode){
            case CanDataBaseDecorder.POWER_OFF:
                data[2] = 0x00;
                break;
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.IPOD:
                data[2] = 0x06;
                break;
            case AppMode.FRONT_AUX:
            case AppMode.AUX:
                data[2] = 0x07;
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                return;
            case AppMode.BTA2DP:
                data[2] = 0x0B;
                break;
            default:
                return;
        }
        sendCmdToCan(data, data.length);
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
            String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        byte[] data = new byte[10];
        data[0] = (byte) 0xC0;
        data[1] = 0x08;
        data[2] = 0x08;
        data[3] = 0x10;
        data[4] = 0x00;//DISC NUM
        data[5] = (byte) mCurrentIndex;
        data[6] = (byte) mTotleIndex;
        data[7] = (byte) mHour;
        data[8] = (byte) mMinute;
        data[9] = (byte) mSecond;
        sendCmdToCan(data, data.length);
        //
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

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    //parse methods

    private int tempreture = 0;
    private void readAirInfo(byte[] pData, int size){
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 5) == 0) {
            air_obj.cycleMode(2);//out
        } else if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);//in
        }
        air_obj.autoMode(Util.getData(pData[2], 4));
        air_obj.rearDisFog(Util.getData(pData[2],3));
        air_obj.frontDisFog(Util.getData(pData[2],2));
        if( Util.getData(pData[2],1) == 1){
            air_obj.ACMax(2);
        }else {
            air_obj.ACMax(0);
        }
        air_obj.setHeat(Util.getData(pData[2], 0));

        air_obj.windMode(dealWindMode(pData[3]));

        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[4]&0xFF);


        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_19EC5) {
            tempreture = pData[5];
            switch (pData[5]) {
                case 0x01:
                case 0x02:
                case 0x03:
                case 0x04:
                    air_obj.setLeftTemp(getStr(R.string.besturn_cold) + (5 - pData[5]));
                    air_obj.setRightTemp(getStr(R.string.besturn_cold) + (5 - pData[5]));
                    break;
                case 0x05:
                    air_obj.setLeftTemp(getStr(R.string.natural_wind));
                    air_obj.setRightTemp(getStr(R.string.natural_wind));
                    break;
                case 0x06:
                case 0x07:
                case 0x08:
                case 0x09:
                case 0x0A:
                case 0x0B:
                case 0x0C:
                case 0x0D:
                case 0x0E:
                case 0x0F:
                    air_obj.setLeftTemp(getStr(R.string.besturn_hot) + (pData[5] - 5));
                    air_obj.setRightTemp(getStr(R.string.besturn_hot) + (pData[5] - 5));
                    break;
            }
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50){
            if(pData[5] == 0x00){
                air_obj.setLeftTemp("LO");
                air_obj.setRightTemp("LO");
            }else if(pData[5] == (byte)0xFF){
                air_obj.setLeftTemp("HI");
                air_obj.setRightTemp("HI");
            }else if(pData[5]>= 0x01 && pData[5] <= 0x0F) {
                air_obj.setLeftTemp((pData[5] & 0xFF) + 16 + "℃");
                air_obj.setRightTemp((pData[5] & 0xFF) + 16 + "℃");
            }else{
                air_obj.setLeftTemp("--");
                air_obj.setRightTemp("--");
            }
        }else {
            if(pData[5] == 0x00){
                air_obj.setLeftTemp("LO");
                air_obj.setRightTemp("LO");
            }else if(pData[5] == (byte)0xFF){
                air_obj.setLeftTemp("HI");
                air_obj.setRightTemp("HI");
            }else if(pData[5]>= 0x01 && pData[5] <= 0x0F) {
                air_obj.setLeftTemp((pData[5] & 0xFF) + 17 + "℃");
                air_obj.setRightTemp((pData[5] & 0xFF) + 17 + "℃");
            }else{
                air_obj.setLeftTemp("--");
                air_obj.setRightTemp("--");
            }
        }

        //能耗、空气质量
        if(mCanbusData.powerUse != Util.get2byteToInt(pData[6], pData[7])){
            mCanbusData.powerUse = Util.get2byteToInt(pData[6], pData[7]);
            info_power_use.setValue(mCanbusData.powerUse+"W");
            mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
            NotifyUI(mCanbusData, 0);
        }
        if((pData[1]&0xff)>=7) {
            if (mCanbusData.airQuality != (pData[8] & 0xFF)) {
                isAirQuality = true;
                mCanbusData.airQuality = (pData[8] & 0xFF);
                info_air_quality.setValue(getAirQualityStr(mCanbusData.airQuality));
                mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
                NotifyUI(mCanbusData, 0);
            } else {
                isAirQuality = false;
            }
        }

        //刷弹窗
        if (air_obj.getWind_level() > 0) {
            mAirView.Refresh();
        }else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
        //刷空调控制界面
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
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
            case 0x06:
            case 0x07:
            case 0x08:
            case 0x09:
            default:
                return 0;
        }
    }

    //info list
    ArrayList<ICarInfoItem> myCarInfoList =null;
    @Override
    public ArrayList<ICarInfoItem> getCarInfoList()
    {
        return myCarInfoList;
    }
    ICarInfoItem info_power_use = new CarInfoItem();
    ICarInfoItem info_air_quality = new CarInfoItem();
    //
    ICarInfoItem info_traveled_mileage = new CarInfoItem();//已行驶里程
    ICarInfoItem info_recycle_title = new CarInfoItem();//环保等级称号
    ICarInfoItem info_CO2 = new CarInfoItem();//减少CO2排放量
    ICarInfoItem info_tree_plant = new CarInfoItem();//相当于种植树
    ICarInfoItem info_car_state = new CarInfoItem();//汽车状态
    ICarInfoItem info_power_stream = new CarInfoItem();//能量流
    ICarInfoItem info_battery = new CarInfoItem();//电量
    ICarInfoItem info_battery_warn = new CarInfoItem();//电量提醒
    ICarInfoItem info_state_rank = new CarInfoItem();//状态等级

    ICarInfoItem info_energy_consumption = new CarInfoItem();//本次能耗
    ICarInfoItem[] listEnergy = new CarInfoItem[50];


    private void initInfoList(){
        if(myCarInfoList==null)
        {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }
        info_power_use.setTitle(getStr(R.string.power_use));
        info_power_use.setValue(mCanbusData.powerUse+"");
        if(!myCarInfoList.contains(info_power_use)) {
            myCarInfoList.add(info_power_use);
        }
        info_air_quality.setTitle(getStr(R.string.air_quality));
        info_air_quality.setValue(mCanbusData.airQuality+"");
        if(!myCarInfoList.contains(info_air_quality)) {
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_19EC5) {
                myCarInfoList.add(info_air_quality);
            }
        }

        //
        for(int i=0; i<50; i++) {
            ICarInfoItem temp = new CarInfoItem();
            temp.setTitle((2*i) + "~" + (2*i + 1) + getStr(R.string.km_energy));
            temp.setValue("--"+ getStr(R.string.KWHperKM));
            mCanbusData.power.add(temp);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte data[] = new byte[7];
        data[0] = (byte) 0xC7;
        data[1] = (byte) 0x05;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[2] = 0x00;
                    sendCmdToCan(data, data.length);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[2] = (byte)128;
                    sendCmdToCan(data, data.length);
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[2] = 0x00;
                    sendCmdToCan(data, data.length);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[2] = (byte)64;
                    sendCmdToCan(data, data.length);
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[2] = 0x00;
                    sendCmdToCan(data, data.length);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[2] = 1<<5;
                    sendCmdToCan(data, data.length);
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[2] = 0x00;
                    sendCmdToCan(data, data.length);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[2] = 1<<0;
                    sendCmdToCan(data, data.length);
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[2] = 0x00;
                    sendCmdToCan(data, data.length);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[2] = 1<<4;
                    sendCmdToCan(data, data.length);
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[2] = 0x00;
                    sendCmdToCan(data, data.length);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[2] = 1<<3;
                    sendCmdToCan(data, data.length);
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[2] = 0x00;
                    sendCmdToCan(data, data.length);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[2] = (byte)2;
                    sendCmdToCan(data, data.length);
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(air_obj.getWind_level() < 8) {
                        data[3] = (byte) ((air_obj.getWind_level() + 1)*16);
                        sendCmdToCan(data, data.length);
                    }
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(air_obj.getWind_level() > 0) {
                        data[3] = (byte) ((air_obj.getWind_level() - 1)*16);
                        sendCmdToCan(data, data.length);
                    }
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[4] = 0x00;
                    sendCmdToCan(data, data.length);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[4] = (byte)1;
                    sendCmdToCan(data, data.length);
                }
                break;
            case R.id.air_set_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    data[5] = 0x00;
                    sendCmdToCan(data, data.length);
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    data[5] = (byte)128;
                    sendCmdToCan(data, data.length);
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50){
                        data[3] = 2;
                        sendCmdToCan(data, data.length);
                    }else {
                        if (tempreture < 9) {
                            data[6] = (byte) (tempreture + 1);
                            sendCmdToCan(data, data.length);
                        }
                    }
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50){
                        data[3] = 1;
                        sendCmdToCan(data, data.length);
                    }else {
                        if (tempreture > 0) {
                            data[6] = (byte) (tempreture - 1);
                            sendCmdToCan(data, data.length);
                        }
                    }
                }
                break;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {

        }
        return super.callBackOnTouch(v, event);
    }

    private void readCarInfo(byte[] pData, int size){
        //0x39
        if(pData[0] == 0x39){
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_17EC180) {
                return;
            }
            info_traveled_mileage.setTitle(getStr(R.string.traveled_mileage));
            info_traveled_mileage.setValue(Util.get3byteToInt(pData[2], pData[3], pData[4]) + "KM");
            if(!myCarInfoList.contains(info_traveled_mileage)) {
                myCarInfoList.add(info_traveled_mileage);
            }
            info_recycle_title.setTitle(getStr(R.string.recycle_title));
            info_recycle_title.setValue(getRecycleTitle(pData[5]));
            if(!myCarInfoList.contains(info_recycle_title)) {
                myCarInfoList.add(info_recycle_title);
            }
            info_CO2.setTitle(getStr(R.string.reduce_co2));
            info_CO2.setValue((Util.get2byteToInt(pData[6], pData[7])/10)+"Kg");
            if(!myCarInfoList.contains(info_CO2)) {
                myCarInfoList.add(info_CO2);
            }
            info_tree_plant.setTitle(getStr(R.string.plant_trees));
            info_tree_plant.setValue(Util.get2byteToInt(pData[8], pData[9])+getStr(R.string.tree_unit));
            if(!myCarInfoList.contains(info_tree_plant)) {
                myCarInfoList.add(info_tree_plant);
            }
            info_car_state.setTitle(getStr(R.string.vehicle_state));
            info_car_state.setValue(getCarState(Util.getData(pData[10],4, 7)));
            if(!myCarInfoList.contains(info_car_state)) {
                myCarInfoList.add(info_car_state);
            }
            info_power_stream.setTitle(getStr(R.string.power_stream));
            info_power_stream.setValue(getPowerStream(Util.getData(pData[10],0, 3)));
            if(!myCarInfoList.contains(info_power_stream)) {
                myCarInfoList.add(info_power_stream);
            }
            info_battery.setTitle(getStr(R.string.quantity_eletric_charge));
            info_battery.setValue(Util.getData(pData[11],0,6)+getStr(R.string.battery_unit));
            if(!myCarInfoList.contains(info_battery)) {
                myCarInfoList.add(info_battery);
            }
            info_battery_warn.setTitle(getStr(R.string.battery_reminder));
            info_battery_warn.setValue(getBatteryWarnStr(Util.getData(pData[11],7)));
            if(!myCarInfoList.contains(info_battery_warn)) {
                myCarInfoList.add(info_battery_warn);
            }

            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18EU5
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20EU5){
                //状态等级
                if(Util.getData(pData[10],0, 3) == 2){//驱动
                    info_state_rank.setTitle(getStr(R.string.driver_energy_rank));
                    info_state_rank.setValue((pData[12]&0xFF) +"");
                    if(!myCarInfoList.contains(info_state_rank)) {
                        myCarInfoList.add(info_state_rank);
                    }
                }
                else if(Util.getData(pData[10],0, 3) == 3){//能量回收
                    info_state_rank.setTitle(getStr(R.string.recycle_energy_rank));
                    info_state_rank.setValue((pData[12]&0xFF) +"");
                    if(!myCarInfoList.contains(info_state_rank)) {
                        myCarInfoList.add(info_state_rank);
                    }
                }
                else{//其他模式去掉
                    if(myCarInfoList.contains(info_state_rank)) {
                        myCarInfoList.remove(info_state_rank);
                    }
                }
            }
            mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
            NotifyUI(mCanbusData, 0);
        }
        //0x41
        if(pData[0] == 0x41){
            /*
            info_energy_consumption.setTitle("0~1"+getStr(R.string.km_energy));
            info_energy_consumption.setValue(Util.get2byteToInt(pData[2], pData[3]) + getStr(R.string.KWHperKM));
            if(!myCarInfoList.contains(info_energy_consumption)) {
                myCarInfoList.add(info_energy_consumption);
            }
            */
            for(int i=0; i<50; i++) {
                mCanbusData.power.get(i).setValue(
                        Util.get2byteToInt(pData[2 + 2 * i], pData[3 + 2 * i])
                                +" "+ getStr(R.string.KWHperKM));
            }
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
            NotifyUI(mCanbusData, 0);
        }

    }

    private String getAirQualityStr(int para){
        String result = "";
        if(para <= 50){
            result=getStr(R.string.bnr_jp_you)+para;
        }else if(para <= 100){
            result=getStr(R.string.bnr_jp_liang)+para;
        }else if(para <= 150){
            result=getStr(R.string.bnr_jp_qd_worst)+para;
        }else if(para <= 200){
            result=getStr(R.string.bnr_jp_mid_worst)+para;
        }else if(para <= 300){
            result=getStr(R.string.bnr_jp_zd_worst)+para;
        }else{
            result=getStr(R.string.bnr_jp_yz_worst)+para;
        }
        return result;
    }

    private String getRecycleTitle(byte data){
        String result = getStr(R.string.recycle_title_0);
        switch(data){
            case 0x00:
                result = getStr(R.string.recycle_title_0);
                break;
            case 0x01:
                result = getStr(R.string.recycle_title_1);
                break;
            case 0x02:
                result = getStr(R.string.recycle_title_2);
                break;
            case 0x03:
                result = getStr(R.string.recycle_title_3);
                break;
            case 0x04:
                result = getStr(R.string.recycle_title_4);
                break;
            case 0x05:
                result = getStr(R.string.recycle_title_5);
                break;
            case 0x06:
                result = getStr(R.string.recycle_title_6);
                break;
            case 0x07:
                result = getStr(R.string.recycle_title_7);
                break;
            case 0x08:
                result = getStr(R.string.recycle_title_8);
                break;
            case 0x09:
                result = getStr(R.string.recycle_title_9);
                break;
            case 0x0A:
                result = getStr(R.string.recycle_title_A);
                break;
            case 0x0B:
                result = getStr(R.string.recycle_title_B);
                break;
            case 0x0C:
                result = getStr(R.string.recycle_title_C);
                break;
            case 0x0D:
                result = getStr(R.string.recycle_title_D);
                break;
            case 0x0E:
                result = getStr(R.string.recycle_title_E);
                break;
            case 0x0F:
                result = getStr(R.string.recycle_title_F);
                break;
            case 0x10:
                result = getStr(R.string.recycle_title_10);
                break;
            case 0x11:
                result = getStr(R.string.recycle_title_11);
                break;
            case 0x12:
                result = getStr(R.string.recycle_title_12);
                break;
            case 0x13:
                result = getStr(R.string.recycle_title_13);
                break;
            case 0x14:
                result = getStr(R.string.recycle_title_14);
                break;
        }
        return result;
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
            result=getStr(R.string.slow_charging_mode)+"1";
        }else if(para == 7){
            result=getStr(R.string.discharging_mode);
        }
        return result;
    }

    private String getBatteryWarnStr(int data){
        if(data == 0){
            return getStr(R.string.no_tips);
        }else{
            return  getStr(R.string.battery_low_capacity_charging_is_in_need);
        }
    }

    //
    //设置项
    private int singlePedal = 0;
    private int crawl=0;
    private int timeSync = 1;

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem item_state_pedal = new SettingItem();
    ISettingItem item_single_pedal = new SettingItem();
    ISettingItem item_crawl_mode = new SettingItem();
    //
    ISettingItem item_time_set = new SettingItem();

    String state_pedal[][] =
            {{getStr(R.string.loosen), getStr(R.string.foot_press)}
                    , {"", ""}};
    String single_pedal[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
              , {"900138", "900138"}};
    String crawl_mode[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"900138", "900138"}};

    String [][] strTime=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"", ""}};

    private void initSetting() {
        item_state_pedal.setItemTitle(getStr(R.string.state_pedal));
        item_state_pedal.setItemDialogStr(state_pedal);
        item_state_pedal.setItemType(MyContants.SETTING_NO_DIALOG);

        item_single_pedal.setItemTitle(getStr(R.string.single_pedal));
        item_single_pedal.setItemDialogStr(single_pedal);
        item_crawl_mode.setItemTitle(getStr(R.string.crawl));
        item_crawl_mode.setItemDialogStr(crawl_mode);

        item_time_set.setItemTitle(getStr(R.string.time_sync));
        item_time_set.setItemDialogStr(strTime);
        item_time_set.setItemIndex(1);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_state_pedal);
        settingList = addToSettingItem(settingList, item_single_pedal);
        settingList = addToSettingItem(settingList, item_crawl_mode);
        settingList = addToSettingItem(settingList, item_time_set);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    //0x86设置项，对应设置显示信息0x37
    private ISettingItem item1set1 = new SettingItem();
    private ISettingItem item1set2 = new SettingItem();
    private ISettingItem item1set3 = new SettingItem();
    private ISettingItem item2set1 = new SettingItem();
    private ISettingItem item2set2 = new SettingItem();
    private ISettingItem item2set3 = new SettingItem();
    private ISettingItem item2set4 = new SettingItem();
    private ISettingItem item3set1 = new SettingItem();
    private ISettingItem item3set2 = new SettingItem();
    private ISettingItem item4set1 = new SettingItem();
    private ISettingItem item4set2 = new SettingItem();
    private ISettingItem item4set3 = new SettingItem();
    private ISettingItem item4set4 = new SettingItem();
    private ISettingItem item5set1 = new SettingItem();
    private ISettingItem item5set2 = new SettingItem();
    private void initSetting0x86(){
        item1set1.setItemTitle(getStr(R.string.Doblo_DaytimeDrivingLights));
        String[][] str1set1 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"8603010100","8603010101"},
        };
        item1set1.setItemDialogStr(str1set1);
        //
        item1set2.setItemTitle(getStr(R.string.Welcome));
        String[][] str1set2 = {
                {getStr(R.string.OFF), "10s", "20s", "30s", "60s", "120s"},
                {"8603010200","8603010201","8603010202","8603010203","8603010204","8603010205"},
        };
        item1set2.setItemDialogStr(str1set2);
        item1set3.setItemTitle(getStr(R.string.flash_times_when_changing_lanes));
        String[][] str1set3 = {
                {getStr(R.string.Chery3times),getStr(R.string.Chery5times),getStr(R.string.Chery7times)},
                {"8603010300","8603010301","8603010302"},
        };
        item1set3.setItemDialogStr(str1set3);
        item2set1.setItemTitle(getStr(R.string.auto_lock));
        String[][] str2set1 = {
                {getStr(R.string.OFF), "5km/h", "10km/h", "15km/h", "20km/h"},
                {"8603020100","8603020101","8603020102","8603020103","8603020104"},
        };
        item2set1.setItemDialogStr(str2set1);
        item2set2.setItemTitle(getStr(R.string.locking_success_sound));
        String[][] str2set2 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"8603020200","8603020201"},
        };
        item2set2.setItemDialogStr(str2set2);
        item2set3.setItemTitle(getStr(R.string.locking_failure_sound));
        String[][] str2set3 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"8603020300","8603020301"},
        };
        item2set3.setItemDialogStr(str2set3);
        item2set4.setItemTitle(getStr(R.string.power_down_unlock));
        String[][] str2set4 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"8603020400","8603020401"},
        };
        item2set4.setItemDialogStr(str2set4);
        item3set1.setItemTitle(getStr(R.string.low_power_consumtion_settting));
        String[][] str3set1 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"8603030100","8603030101"},
        };
        item3set1.setItemDialogStr(str3set1);
        item3set2.setItemTitle(getStr(R.string.energy_recycle_strength));
        String[][] str3set2 = {
                {getStr(R.string.Weak), getStr(R.string.medium), getStr(R.string.strong)},
                {"8603030200","8603030201","8603030202"},
        };
        item3set2.setItemDialogStr(str3set2);
        item4set1.setItemTitle(getStr(R.string.blind_spot_monitor));
        String[][] str4set1 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"8603040100","8603040101"},
        };
        item4set1.setItemDialogStr(str4set1);

        item4set2.setItemTitle(getStr(R.string.lane_depatrue_warning));
        String[][] str4set2 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"8603040200","8603040201"},
        };
        item4set2.setItemDialogStr(str4set2);
        item4set3.setItemTitle(getStr(R.string.lane_departure_warning_alarm_type));
        String[][] str4set3 = {
                {getStr(R.string.interface_), getStr(R.string.interface_sound)},
                {"8603040300","8603040301"},
        };
        item4set3.setItemDialogStr(str4set3);
        item4set4.setItemTitle(getStr(R.string.lane_departure_warning_sensitivity));
        String[][] str4set4 = {
                {getStr(R.string.Low), getStr(R.string.High)},
                {"8603040400","8603040401"},
        };
        item4set4.setItemDialogStr(str4set4);

        item5set1.setItemTitle(getStr(R.string.single_pedal));
        String[][] str5set1 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"8603050100","8603050101"},
        };
        item5set1.setItemDialogStr(str5set1);
        item5set2.setItemTitle(getStr(R.string.crawl));
        String[][] str5set2 = {
                {getStr(R.string.OFF), getStr(R.string.ON)},
                {"8603050200","8603050201"},
        };
        item5set2.setItemDialogStr(str5set2);
        //
        settingList.clear();
        settingList = addToSettingItem(settingList, item1set1);
        settingList = addToSettingItem(settingList, item1set2);
        settingList = addToSettingItem(settingList, item1set3);
        settingList = addToSettingItem(settingList, item2set1);
        settingList = addToSettingItem(settingList, item2set2);
        settingList = addToSettingItem(settingList, item2set3);
        settingList = addToSettingItem(settingList, item2set4);
        settingList = addToSettingItem(settingList, item3set1);
        settingList = addToSettingItem(settingList, item3set2);
        settingList = addToSettingItem(settingList, item4set1);
        settingList = addToSettingItem(settingList, item5set1);
        settingList = addToSettingItem(settingList, item5set2);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20EU5){
            settingList.clear();
            settingList = addToSettingItem(settingList, item1set1);
            settingList = addToSettingItem(settingList, item1set2);
            settingList = addToSettingItem(settingList, item2set1);
            settingList = addToSettingItem(settingList, item2set4);
        }
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50){
            settingList.clear();
            settingList = addToSettingItem(settingList, item1set1);
            settingList = addToSettingItem(settingList, item1set2);
            settingList = addToSettingItem(settingList, item2set1);
            settingList = addToSettingItem(settingList, item2set2);
            settingList = addToSettingItem(settingList, item2set4);
            settingList = addToSettingItem(settingList, item4set1);
            settingList = addToSettingItem(settingList, item4set2);
            settingList = addToSettingItem(settingList, item4set3);
            settingList = addToSettingItem(settingList, item4set4);
        }
        //
        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        byte[] data = new byte[3];
        data[0] = (byte) 0x85;
        data[1] = 0x01;
        if(iSettingItem.getItemTitle().equals(getStr(R.string.state_pedal))){
            return;
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.single_pedal))){
            singlePedal = which;
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.crawl))){
            crawl = which;
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.time_sync))){
            timeSync = which;
            item_time_set.setItemIndex(which);
        }
        data[2] = (byte)(singlePedal*128 + crawl*64);
        sendCmdToCan(data,data.length);
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readSettingInfo(byte[] pData, int size){
        item_state_pedal.setItemIndex(Util.getData(pData[2], 7));
        item_single_pedal.setItemIndex(Util.getData(pData[2], 6));
        item_crawl_mode.setItemIndex(Util.getData(pData[2], 5));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void readTimeInfo(byte[] pData){
        if(timeSync == 1){
            Calendar c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, (pData[2]&0xFF)%24);
            c.set(Calendar.MINUTE, (pData[3]&0xFF)%60);
            long when = c.getTimeInMillis();
            if (when / 1000 < Integer.MAX_VALUE) {
                SystemClock.setCurrentTimeMillis(when);
            }
        }
    }//

    /**==============================================================================**/

    private void readCarInfo_0x7D(byte[] pData, int size){
        switch(pData[2]){
            case 0x00:
                readVersionInfo(pData, size);
                break;
            case 0x01:
            case 0x02:
            case 0x03:
            case 0x04:
            case 0x06:
            case 0x07:
            case 0x09:
            case 0x0A:
            case 0x0B:
            case 0x0C:
            case 0x0D:
                readInfoListItem(pData, size);
                break;
            case 0x05:
                readDoorInfo(pData, size);
                break;
            case 0x08:
                readAngleInfo(pData, size);
                break;
            case (byte)0xFF:
                break;
        }
    }

    private void readVersionInfo(byte[] pData, int size){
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
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, 0);
    }

    // 车门数据有变化才刷新
    int old_door_data;
    boolean hasDoor = false;
    private void readDoorInfo(byte[] pData, int size){
        //car door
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
        if (nIsHasOneOpen == 0 || !hasDoor) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[3], 2,7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[3], 0, 4);
    }

    boolean hasAngle = false;
    private void readAngleInfo(byte[] pData, int size){

        if(!hasAngle){
            return;
        }

        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[4], pData[3]);
        if (Util.getData(pData[4], 7) == 1) {//负数 -左
            direction = 1;
            eps = (65536 - eps);
            eps = eps / 10;
        } else {//右
            direction = -1;
            eps = eps / 10;
        }
        if(eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }


//    ArrayList<ICarInfoItem> myCarInfoList = null;
//    public ArrayList<ICarInfoItem> getCarInfoList()
//    {
//        return myCarInfoList;
//    }


    ArrayList<ICarInfoItem> item_lightbub = null;
    int[] lightbub_string = {
            R.string.raise_lightbub1,
            R.string.raise_lightbub2,
            R.string.raise_lightbub3,
            R.string.raise_lightbub4,
            R.string.raise_lightbub5,
            R.string.raise_lightbub6,
            R.string.raise_lightbub7};

    ICarInfoItem item_rain_brush = new CarInfoItem();

    ICarInfoItem item_instant_speed = new CarInfoItem();
    ICarInfoItem item_average_speed = new CarInfoItem();

    ICarInfoItem item_total_trip = new CarInfoItem();
    ICarInfoItem item_available_trip = new CarInfoItem();
    ICarInfoItem item_trip_a = new CarInfoItem();
    ICarInfoItem item_trip_b = new CarInfoItem();

    ICarInfoItem item_left_safetybelt = new CarInfoItem();
    ICarInfoItem item_right_safetybelt = new CarInfoItem();
    ICarInfoItem item_acc = new CarInfoItem();
    ICarInfoItem item_light = new CarInfoItem();
    ICarInfoItem item_reverse = new CarInfoItem();
    ICarInfoItem item_handpark = new CarInfoItem();

    ICarInfoItem item_instant_oil = new CarInfoItem();
    ICarInfoItem item_average_oil = new CarInfoItem();
    ICarInfoItem item_water_temp = new CarInfoItem();
    ICarInfoItem item_env_temp = new CarInfoItem();
    ICarInfoItem item_oil_temp = new CarInfoItem();
    ICarInfoItem item_rotation = new CarInfoItem();
    ICarInfoItem item_volt = new CarInfoItem();
    ICarInfoItem item_pulses_one = new CarInfoItem();		//轮胎一圈的脉冲数
    ICarInfoItem item_pulses_lf = new CarInfoItem();		//左前脉冲数
    ICarInfoItem item_pulses_rf = new CarInfoItem();		//右前脉冲数
    ICarInfoItem item_pulses_lr= new CarInfoItem();		//左后脉冲数
    ICarInfoItem item_pulses_rr = new CarInfoItem();		//右后脉冲数
    ICarInfoItem item_skylight = new CarInfoItem();		//天窗
    ICarInfoItem item_front_port_car_door_lock = new CarInfoItem();		//前左车门锁车状态
    ICarInfoItem item_front_right_car_door_lock = new CarInfoItem();		//前右车门锁车状态
    ICarInfoItem item_rear_port_car_door_lock = new CarInfoItem();		//后左车门锁车状态
    ICarInfoItem item_rear_right_car_door_lock = new CarInfoItem();		//后右车门锁车状态

    private void readInfoListItem(byte[] pData, int size){
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }
        if(pData[2] == 0x01){
            if(item_lightbub == null){
                item_lightbub = new ArrayList<>();
                for(int i=0; i<7; i++){
                    ICarInfoItem item_temp = new CarInfoItem();
                    item_temp.setTitle(getStr(lightbub_string[i]));
                    item_temp.setValue(Util.getData(pData[3], i+1)==1 ? "ON" : "OFF");
                    item_lightbub.add(item_temp);
                }
            }else{
                for(int i=0; i<7; i++){
                    item_lightbub.get(i).setTitle(getStr(lightbub_string[i]));
                    item_lightbub.get(i).setValue(Util.getData(pData[3], i+1)==1 ? "ON" : "OFF");
                }
            }
        }
        if(pData[2] == 0x02){
            item_rain_brush.setTitle(getStr(R.string.raise_rainbrush));
            if(Util.getData(pData[3], 0, 2) == 0) {
                item_rain_brush.setValue(getStr(R.string.raise_rainbrush_off));
            } else {
                item_rain_brush.setValue(Util.getData(pData[3], 0, 2)
                        + getStr(R.string.raise_rank));
            }
        }
        if(pData[2] == 0x03){
            item_instant_speed.setTitle(getStr(R.string.raise_instant_speed));
            item_instant_speed.setValue(Util.get2byteToInt(pData[4],pData[3])/100 + "KM/H");
            item_average_speed.setTitle(getStr(R.string.raise_average_speed));
            item_average_speed.setValue(Util.get2byteToInt(pData[6],pData[5])/100 + "KM/H");

        }
        if(pData[2] == 0x04){
            item_total_trip.setTitle(getStr(R.string.raise_total_trip));
            item_total_trip.setValue(Util.get3byteToInt(pData[5],pData[4],pData[3]) + "KM");
            item_available_trip.setTitle(getStr(R.string.raise_available_trip));
            item_available_trip.setValue(Util.get2byteToInt(pData[7],pData[6]) + "KM");
            item_trip_a.setTitle(getStr(R.string.trip_a));
            item_trip_a.setValue(Util.get3byteToInt(pData[10],pData[9],pData[8]) + "KM");
            item_trip_b.setTitle(getStr(R.string.trip_b));
            item_trip_b.setValue(Util.get3byteToInt(pData[13],pData[12],pData[11]) + "KM");
        }
        if(pData[2] == 0x06){
            item_left_safetybelt.setTitle(getStr(R.string.raise_left_belt));
            item_left_safetybelt.setValue(Util.getData(pData[3], 5) == 1?
                    getStr(R.string.belt_ok) : getStr(R.string.belt_no));
            item_right_safetybelt.setTitle(getStr(R.string.raise_right_belt));
            item_right_safetybelt.setValue(Util.getData(pData[3], 4) == 1?
                    getStr(R.string.belt_ok) : getStr(R.string.belt_no));
            item_acc.setTitle(getStr(R.string.raise_acc));
            item_acc.setValue(Util.getData(pData[3], 3)==1 ? "ON" : "OFF");
            item_light.setTitle(getStr(R.string.raise_jmc_light));
            item_light.setValue(Util.getData(pData[3], 2)==1 ? "ON" : "OFF");
            item_reverse.setTitle(getStr(R.string.raise_jmc_rev));
            item_reverse.setValue(Util.getData(pData[3], 1)==1 ?
                    getStr(R.string.raise_jmc_rev_1): getStr(R.string.raise_jmc_rev_0));
            item_handpark.setTitle(getStr(R.string.raise_handpark));
            item_handpark.setValue(Util.getData(pData[3], 0)==1 ? "ON" : "OFF");
        }
        if(pData[2] == 0x07){
            item_instant_oil.setTitle(getStr(R.string.raise_instant_oil));
            item_instant_oil.setValue((Util.get2byteToInt(pData[4],pData[3])/10) + "L/100Km");
            item_average_oil.setTitle(getStr(R.string.raise_average_oil));
            item_average_oil.setValue((Util.get2byteToInt(pData[6],pData[5])/10) + "L/100Km");
        }
        if(pData[2] == 0x09){
            item_water_temp.setTitle(getStr(R.string.raise_water_temp));
            item_water_temp.setValue((((pData[3])&0xff) - 40) + "℃");
            item_env_temp.setTitle(getStr(R.string.raise_env_temp));
            item_env_temp.setValue(((pData[4]&0xff) - 40) + "℃");
            item_oil_temp.setTitle(getStr(R.string.raise_oil_temp));
            item_oil_temp.setValue(((pData[5]&0xff) - 40) + "℃");
//			checkout(1, item_water_temp);
//			checkout(1, item_env_temp);
//			checkout(1, item_oil_temp);
        }
        if(pData[2] == 0x0A){
            item_rotation.setTitle(getStr(R.string.raise_rotaion));
            item_rotation.setValue( (Util.get2byteToInt(pData[4],pData[3])/4) + "rpm");
//			checkout(1, item_rotation);
        }
        if(pData[2] == 0x0B){
            item_volt.setTitle(getStr(R.string.raise_volt));
            item_volt.setValue( (Util.get2byteToInt(pData[4],pData[3])/1000) + "V");
//			checkout(1, item_volt);
        }
        if(pData[2] == 0x0C){
            item_pulses_one.setTitle(getStr(R.string.pulses_per_tire));
            item_pulses_one.setValue( (Util.get2byteToInt(pData[4],pData[3]))+"");
            item_pulses_lf.setTitle(getStr(R.string.pulses_left_front));
            item_pulses_lf.setValue( (Util.get2byteToInt(pData[6],pData[5]))+"");
            item_pulses_rf.setTitle(getStr(R.string.pulses_right_front));
            item_pulses_rf.setValue( (Util.get2byteToInt(pData[8],pData[7]))+"");
            item_pulses_lr.setTitle(getStr(R.string.pulses_left_rear));
            item_pulses_lr.setValue( (Util.get2byteToInt(pData[10],pData[9]))+"");
            item_pulses_rr.setTitle(getStr(R.string.pulses_right_rear));
            item_pulses_rr.setValue( (Util.get2byteToInt(pData[12],pData[11]))+"");
            if(myCarInfoList==null) {
                myCarInfoList=new ArrayList<ICarInfoItem>();
            }
            checkout(1, item_pulses_one);
            checkout(1, item_pulses_lf);
            checkout(1, item_pulses_rf);
            checkout(1, item_pulses_lr);
            checkout(1, item_pulses_rr);
        }
        if(pData[2] == 0x0D){
            item_skylight.setTitle(getStr(R.string.skylight));
            if (Util.getData(pData[3], 6,7)== 1){
                item_skylight.setValue(getStr(R.string.totally_open));
            }else if(Util.getData(pData[3], 6,7)== 2){
                item_skylight.setValue(getStr(R.string.all_of));
            } else {
                item_skylight.setValue(getStr(R.string.half));
            }
            item_front_port_car_door_lock.setTitle(getStr(R.string.front_port_car_door_lock));
            item_front_port_car_door_lock.setValue(Util.getData(pData[3], 5)==1 ? getStr(R.string.kmrODB_unlock) : getStr(R.string.locking) );
            item_front_right_car_door_lock.setTitle(getStr(R.string.front_right_car_door_lock));
            item_front_right_car_door_lock.setValue(Util.getData(pData[3], 4)==1 ? getStr(R.string.kmrODB_unlock) : getStr(R.string.locking) );
            item_rear_port_car_door_lock.setTitle(getStr(R.string.rear_port_car_door_lock));
            item_rear_port_car_door_lock.setValue(Util.getData(pData[3], 3)==1 ? getStr(R.string.kmrODB_unlock) : getStr(R.string.locking) );
            item_rear_right_car_door_lock.setTitle(getStr(R.string.rear_right_car_door_lock));
            item_rear_right_car_door_lock.setValue(Util.getData(pData[3], 2)==1 ? getStr(R.string.kmrODB_unlock) : getStr(R.string.locking) );
            checkout(1, item_skylight);
            checkout(1, item_front_port_car_door_lock);
            checkout(1, item_front_right_car_door_lock);
            checkout(1, item_rear_port_car_door_lock);
            checkout(1, item_rear_right_car_door_lock);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    private void readFuction(byte[] pData, int size){
        if(myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        for(int i=0; i<7; i++){
            if(Util.getData(pData[2], i+1) == 1 && item_lightbub.get(i)!=null) {
                if(!myCarInfoList.contains(item_lightbub.get(i))){
                    myCarInfoList.add(item_lightbub.get(i));
                }
            }
        }

        checkout(Util.getData(pData[3], 7), item_rain_brush);
        checkout(Util.getData(pData[4], 7), item_instant_speed);
        checkout(Util.getData(pData[4], 6), item_average_speed);
        checkout(Util.getData(pData[5], 7), item_total_trip);
        checkout(Util.getData(pData[5], 6), item_available_trip);

        if(Util.getData(pData[6], 7) == 1) {
            hasDoor = true;
        } else {
            hasDoor = false;
        }

        checkout(Util.getData(pData[7], 5), item_right_safetybelt);
        checkout(Util.getData(pData[7], 4), item_handpark);
        checkout(Util.getData(pData[7], 3), item_left_safetybelt);
        checkout(Util.getData(pData[7], 2), item_acc);
        checkout(Util.getData(pData[7], 1), item_reverse);
        checkout(Util.getData(pData[7], 0), item_light);
        checkout(Util.getData(pData[8], 7), item_instant_oil);
        checkout(Util.getData(pData[8], 6), item_average_oil);

        if(Util.getData(pData[9], 7) == 1) {
            hasAngle = true;
        } else {
            hasAngle = false;
        }

        checkout(Util.getData(pData[10], 7), item_water_temp);
        checkout(Util.getData(pData[10], 6), item_env_temp);
        checkout(Util.getData(pData[10], 5), item_oil_temp);
        checkout(Util.getData(pData[11], 7), item_rotation);
        checkout(Util.getData(pData[11], 6), item_volt);

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0xFF);
    }

    private void checkout(int hasFunc, final ICarInfoItem object){
        if(hasFunc == 1){
            if(!myCarInfoList.contains(object)) {
                myCarInfoList.add(object);
            }
        }
    }

    private void initInfoItem(){

        if(item_lightbub == null){
            item_lightbub = new ArrayList<>();
        }
        for(int i=0; i<7; i++){
            ICarInfoItem item_temp = new CarInfoItem();
            item_temp.setTitle(getStr(lightbub_string[i]));
            item_lightbub.add(item_temp);
        }
        item_rain_brush.setTitle(getStr(R.string.raise_rainbrush));
        item_instant_speed.setTitle(getStr(R.string.raise_instant_speed));
        item_average_speed.setTitle(getStr(R.string.raise_average_speed));
        item_total_trip.setTitle(getStr(R.string.raise_total_trip));
        item_available_trip.setTitle(getStr(R.string.raise_available_trip));
        item_left_safetybelt.setTitle(getStr(R.string.raise_left_belt));
        item_right_safetybelt.setTitle(getStr(R.string.raise_right_belt));
        item_acc.setTitle(getStr(R.string.raise_acc));
        item_light.setTitle(getStr(R.string.raise_jmc_light));
        item_reverse.setTitle(getStr(R.string.raise_jmc_rev));
        item_handpark.setTitle(getStr(R.string.raise_handpark));
        item_instant_oil.setTitle(getStr(R.string.raise_instant_oil));
        item_average_oil.setTitle(getStr(R.string.raise_average_oil));
        item_water_temp.setTitle(getStr(R.string.raise_water_temp));
        item_env_temp.setTitle(getStr(R.string.raise_env_temp));
        item_oil_temp.setTitle(getStr(R.string.raise_oil_temp));
        item_rotation.setTitle(getStr(R.string.raise_rotaion));
        item_volt.setTitle(getStr(R.string.raise_volt));
    }


    @Override
    public void dealAirSet() {
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_17EC180) {
            super.dealAirSet();
        }else {
            if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
                CanApp.GetInstance().getActivity().finish();
            } else {
                Util.goToFragment(mServiceContext,
                        Fragment_AirSetMondeo.class.getName());
            }
        }
    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18EU5
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20EU5) {
            String strTimeFormat = android.provider.Settings.System.getString(mServiceContext.getContentResolver(),android.provider.Settings.System.TIME_12_24);
            Calendar mCalendar = Calendar.getInstance();
            int year = mCalendar.get(Calendar.YEAR) - 2020;
            if(year < 0) {
                year = 0;
            }
            int month = mCalendar.get(Calendar.MONTH)+1;
            int day = mCalendar.get(Calendar.DAY_OF_MONTH);
            int hour = mCalendar.get(Calendar.HOUR_OF_DAY);
            if(strTimeFormat != null && strTimeFormat.equals("12")) {
                if (hour > 12) {
                    hour %= 12;
                }
            }
            int minute = mCalendar.get(Calendar.MINUTE);
            byte[] data = new byte[8];
            data[0] = (byte) 0x84;
            data[1] = 0x06;
            data[2] = (byte) year;
            data[3] = (byte) month;
            data[4] = (byte) day;
            data[5] = (byte) hour;
            data[6] = (byte) minute;
            if(strTimeFormat != null && strTimeFormat.equals("12")){
                data[7] = 0x01;
            }else {
                data[7] = 0x00;
            }
            if(mCalendar.get(Calendar.MINUTE) % 59 == 0) {
                sendCmdToCan(data, data.length);
            }
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50){
                if(mCalendar.get(Calendar.MINUTE) % 5 == 0){
                    sendStringCmd("EE020101");
                }
            }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20_BJX3){
                if(mCalendar.get(Calendar.MINUTE) % 5 == 0){
                    sendStringCmd("EE020102");
                }
            }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_BAIC_20EU5){
                if(mCalendar.get(Calendar.MINUTE) % 5 == 0){
                    sendStringCmd("EE020103");
                }
            }
        }

    }

    private void readRadarInfo(byte[] pData){
        mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight =getRadarLevel(pData[4]);
        mRadarVedioView.mRearRight =getRadarLevel(pData[5]);
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }
    private int getRadarLevel(int data){
        switch (data){
            case 1:
                return 7;
            case 2:
                return 5;
            case 3:
                return 3;
            case 4:
                return 1;
            default:
                return 8;
        }
    }

    private void readSettingInfo2(byte[] pData){
        if(pData[2] == 0x01){
            if(pData[3] == 0x01){
                item1set1.setItemIndex(pData[4]);
            }
            if(pData[3] == 0x02){
                item1set2.setItemIndex(pData[4]);
            }
            if(pData[3] == 0x03){
                item1set3.setItemIndex(pData[4]);
            }
        }
        if(pData[2] == 0x02){
            if(pData[3] == 0x01){
                item2set1.setItemIndex(pData[4]);
            }
            if(pData[3] == 0x02){
                item2set2.setItemIndex(pData[4]);
            }
            if(pData[3] == 0x03){
                item2set3.setItemIndex(pData[4]);
            }
            if(pData[3] == 0x04){
                item2set4.setItemIndex(pData[4]);
            }
        }
        if(pData[2] == 0x03){
            if(pData[3] == 0x01){
                item3set1.setItemIndex(pData[4]);
            }
            if(pData[3] == 0x02){
                item3set2.setItemIndex(pData[4]);
            }
        }
        if(pData[2] == 0x04){
            if(pData[3] == 0x01){
                item4set1.setItemIndex(pData[4]);
            }
            if(pData[3] == 0x02){
                item4set2.setItemIndex(pData[4]);
            }
            if(pData[3] == 0x03){
                item4set3.setItemIndex(pData[4]);
            }
            if(pData[3] == 0x04){
                item4set4.setItemIndex(pData[4]);
            }
        }
        if(pData[2] == 0x05){
            if(pData[3] == 0x01){
                item5set1.setItemIndex(pData[4]);
            }
            if(pData[3] == 0x02){
                item5set2.setItemIndex(pData[4]);
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    //360全景
    private ICarInfoItem info_360camera = new CarInfoItem();
    private int lineState = 0;
    private int modState = 0;
    private void read360State(byte[] pData){
        //
        if(pData[2] == 0x01){
            handle360Video(true);
        }else if(pData[2] == 0x00){
            handle360Video(false);
        }
        //
        lineState = Util.getData(pData[4],6);
        modState = Util.getData(pData[4],5);
        mHandler.sendEmptyMessage(CHANG);
        //
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<>();
        }
        if(pData[5] == 0x01){
            info_360camera.setTitle(getStr(R.string.camera_sate));
            info_360camera.setValue(getStr(R.string.camera_error));
            if(!myCarInfoList.contains(info_360camera)){
                myCarInfoList.add(info_360camera);
            }
        }else{
            if(myCarInfoList.contains(info_360camera)){
                myCarInfoList.remove(info_360camera);
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    private ImageButton imgv=null;
    private LinearLayout layout_360_ctrl=null;
    class MyRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub
            switch (v.getId()) {
                case R.id.crtl_360_front:
                    sendStringCmd("8A020201");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("8A020202");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("8A020203");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("8A020204");
                    break;
                case R.id.crtl_360_left_right://广角
                    sendStringCmd("8A020200");
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    sendStringCmd("8A020100");
                    break;
                case R.id.crtl_360_vision_set:
                    if(lineState == 1){
                        sendStringCmd("8A020300");
                    }else{
                        sendStringCmd("8A020301");
                    }
                    break;
                case R.id.ctrl_360_serven:
                    if(modState == 1){
                        sendStringCmd("8A020400");
                    }else{
                        sendStringCmd("8A020401");
                    }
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
        switch(msg.what) {
            case DISMISS_ICON:
                layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl=null;
                imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                break;
            case CHANG:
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
    }

    private void sendScreenXY(float x, float y, byte action){
        int positionX = (int)(x / 1024 * 1280);
        int positionY = (int)(y / 600 * 720);
        byte[] data = new byte[7];
        data[0] = (byte) 0x98;
        data[1] = 0x05;
        data[2] = action;
        data[3] = (byte)( positionX >> 8);
        data[4] = (byte) positionX;
        data[5] = (byte) (positionY>>8);
        data[6] = (byte) positionY;
        sendCmdToCan(data, data.length);
    }


}
