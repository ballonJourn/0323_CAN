package com.hcn.autocan.SimpleSoft.Ford;

import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_DOWN;
import static android.carsource.McuConstant.K_LEFT;
import static android.carsource.McuConstant.K_RIGHT;
import static android.carsource.McuConstant.K_UP;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.format.DateFormat;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.RadarView;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * @Author: yuhaifeng
 * @Time: 2023/06/29
 * @Description: 欣朴软件_福特系列 RP3-FD-001_串口通信协议
 * V2.00.002
 */
public class SimpleSoftFordRP3Decoder extends CanDataBaseDecorder {

    CanBaseData mCanbusData;

    //空调
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_max_front,
            R.id.air_set_auto,
            R.id.air_set_dual,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_up,
            R.id.air_set_steer,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_air_lock_rear,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_my_temp,
            R.id.air_set_rear,
    };

    int[] VISIBLE_ID_AUTO = {
            R.id.air_set_ac_max,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_up,
            R.id.air_set_steer,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_air_lock_rear,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_rear,
    };

    int[] AIR_INVISIBLE_ID_AUTO = {
            R.id.air_set_ion,
            R.id.air_set_max_front,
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

    int[][] menu = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_eq, R.string.main_caneq },
            { R.drawable.can_air, R.string.main_carAir },
    };

    private UIEQDataInfo mEqDataInfo = null;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    private  ImageButton imgv=null;
    private LinearLayout layout_360_ctrl=null;
    public SimpleSoftFordRP3Decoder(Context mContext) {
        super(mContext);

        air_obj = new AIR();
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_FORD_RP3_MANUAL1
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_FORD_RP3_MANUAL2) {
            air_obj.setInvisibleID(AIR_INVISIBLE_ID);
            air_obj.setVisibleID(VISIBLE_ID);
            air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        }else {
            air_obj.setVisibleID(VISIBLE_ID_AUTO);
            air_obj.setInvisibleID(AIR_INVISIBLE_ID_AUTO);
            air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        }
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        air_obj_rear = new AIR();
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        //
        RadarView.setIsRardar_16(true);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        mRadarVedioView.setMisRardar_16(true);
        mRadarVedioView.SetRadarDisplay(0, true);

        mRadarOnClick = new ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent  event) {
                switch(event.getAction())
                {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl=null;
                        ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);

                        Button btn_temp;
                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_screen_size);
                        btn_temp.setTextSize(18.0f);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_video_toggle);
                        btn_temp.setTextSize(18.0f);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.park_assist);
                        btn_temp.setTextSize(18.0f);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setVisibility(View.GONE);
                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setVisibility(View.GONE);
                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setVisibility(View.GONE);
                        btn_temp = null;
                        myHandler.removeMessages(DISMISS_ICON);
                        myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        break;
                    case MotionEvent.ACTION_UP:
                        break;
                }
            }
        });
        //
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        if(mCanbusData == null){
            mCanbusData = new CanBaseData() {};
        }

        initSetting();

        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxBalance = 15;
            mEqDataInfo.m_bMaxTre = 0x0e;
            mEqDataInfo.m_bMinTre = 0;
            mEqDataInfo.m_bMaxBass = 0x0e;
            mEqDataInfo.m_bMinBass = 0;
            mEqDataInfo.m_bMaxMid = 0x0e;
            mEqDataInfo.m_bMinMid = 0;

            mEqDataInfo.m_bHaveVol = false;
            mEqDataInfo.m_bHaveBoom=false;
            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.m_bHaveOnOffTemp= false;
            mEqDataInfo.m_bHaveReset=false;
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveSurroundSound = true;

            mEqDataInfo.title_sourround=getStr(R.string.bnr_nissan_hr);

            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
    }

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.camera_change:
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("C602A312");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("C602A314");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("C602A315");
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    break;
                default:
                    break;
            }
            myHandler.removeMessages(DISMISS_ICON);
            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON=2;
    private static final int SHOW_DIALOG=3;
    private static final int CHANG_BG=1;
    private static final int MUTE_STATE=4;
    @SuppressLint("HandlerLeak")
    private Handler myHandler =new Handler(){
        @Override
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

                    imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                    imgv.setVisibility(View.GONE);
                    ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                    camera_close.setVisibility(View.GONE);
                    camera_close=null;
                    break;
                case SHOW_DIALOG:

                    break;
            }
        };
    };

    @Override
    public void RequestData() {
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_FORD_RP3_AUTO1 ){
            sendStringCmd("4B020000");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_FORD_RP3_MANUAL1 ){
            sendStringCmd("4B020100");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_FORD_RP3_AUTO2 ){
            sendStringCmd("4B020200");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_FORD_RP3_MANUAL2 ){
            sendStringCmd("4B020300");
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null){
            mCanbusData = new CanBaseData() {};
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        return menu;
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
        if(imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        }
    }

    private byte[] airArr = null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]&0xFF){
            case 0x20:
                //旋钮
                if(pData[2] == (byte)0x61){
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SMART_CW);

                }else if(pData[2] == (byte)0x60) {
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SMART_CCW);

                }else if(pData[2] == (byte)0xF0){//音量+
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_VOL_ADD);

                }else if(pData[2] == (byte)0xF1){//音量-
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_VOL_DEC);

                }else if(pData[2] == (byte)0x71){
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SEEK_STEP_DOWN);

                }else if(pData[2] == (byte)0x72){
                    goToOffset(pData[3]&0xFF, OpandoraKeyIndex.KEY_SEEK_STEP_UP);

                }else {
                    //按键
                    if (pData[3] == 0x01) {
                        handleSWCPress(pData[2] & 0xFF);
                    } else if (pData[3] == 0x00) {
                        handleSWCRelease(mCurrentSWCKeyCode);
                        prekeycode = 0x00;
                    }
                }
                break;
            case 0x2F:
                readPanelInfo(pData);
                break;
            case 0x29:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                readAirInfo(pData);
                airArr = pData;
                break;
            case 0x22:
            case 0x23:
                readRadarInfo(pData);
                break;
            case 0x24:
                readBasicInfo(pData);
                break;
            case 0x25://泊车辅助,不做
                break;
            case 0x26://转角，协议灰掉
                readAngleInfo(pData,size);
                break;
            case 0x27://语言设定
                readLanguage(pData);
                break;
            case 0x30:
                readVersionInfo(pData, size);
                break;
            case 0x70:
            case 0x71:
            case 0x72:
            case 0x78:
            case 0x79:
            case 0x40:
            case 0x50:
            case 0x51:
            case 0x52:
            case 0x53:
            case 0x56:
                //SYNC
                break;
            case 0xD0://时钟反馈，主机发送
                break;
            case 0x41://主机查询
                break;
            case 0x48://设置项与功放反馈
                readSettingInfo(pData);
                readEQInfo(pData);
                break;
            case 0x4A:
                readVideoInfo(pData);
                break;
            default:
                break;
        }
        return false;
    }

    private void readAngleInfo(byte[] pData, int size){
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[3], pData[2]);
        if(Util.getData(pData[3], 7) == 1){
            direction = -1;//right
            eps = (65536 - eps)/98;

        }else{
            direction = 1;//left
            eps = eps/98;
        }
        if(eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    private void readVideoInfo(byte[] pData){
        int value = Util.getData(pData[2],4);
        handle360Video(value == 1 && item_0xBE.getItemIndex() == 1);
    }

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
        switch(keycode) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
            case 0x0F:
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
            case 0x0E:
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
            case 0x33:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x09:
            case 0x39:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x12:
            case 0x48:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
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
            case 0x2A://*
                break;
            case 0x2B://#
                break;
            case 0x34://RADIO
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x35://CD
            case 0x38:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x36://AUX
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x37:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x3D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
                break;
            case 0x3F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x49:
                mCurrentSWCKeyCode = K_LEFT;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x4A:
                mCurrentSWCKeyCode = K_RIGHT;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x4B:
                mCurrentSWCKeyCode = K_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x4C:
                mCurrentSWCKeyCode = K_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x52:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x53:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x54:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x56:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x57://INFO
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x59://DSP
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x5A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x5B://
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x5C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x62:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x68:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x6A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x6F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x70:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x73:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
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
        // TODO Auto-generated method stub
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void ModeChangCallBack(int curMode, String packageName) {
        super.ModeChangCallBack(curMode, packageName);
        byte[] data = new byte[10];
        data[0] = (byte)0xC0;
        data[1] = (byte)0x08;
        switch (curMode) {
            case AppMode.TUNER:
                RadioInfo();
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                break;
            case AppMode.AUX:
                data[2] = (byte) 0x07;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.BTA2DP:
                data[2] = (byte) 0x0B;
                sendCmdToCan(data, data.length);
                break;
            case CanDataBaseDecorder.POWER_OFF:
                data[2] = 0x00;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.DVD:
                data[2] = 0x02;
                sendCmdToCan(data, data.length);
                break;
            default:
                return;
        }
    }

    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        byte[] pData = new byte[10];

        pData[0] = (byte) 0xc0;
        pData[1] = 0x08;
        pData[2] = 0x01;
        pData[3] = 0x01;
        if (RadioInfoData.RadioInfo_band < 3) {
            pData[4] = (byte) ((byte) RadioInfoData.RadioInfo_band + 1);
        } else {
            pData[4] = (byte) (RadioInfoData.RadioInfo_band - 3 + 0x11);
        }
        pData[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        pData[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
        pData[7] = (byte) (RadioInfoData.RadioInfo_FreqNum);
        pData[8] = 0x00;
        pData[9] = 0x00;

        if (mCurMode == AppMode.TUNER) {
            sendCmdToCan(pData, pData.length);
        }

        return false;
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
                             int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
                             String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        byte[] data = new byte[10];
        data[0] = (byte) 0xC0;
        data[1] = 0x08;
        data[2] = 0x10;
        data[3] = (byte) (mCurrentIndex&0xFF);
        data[4] = (byte) ((mCurrentIndex>>8)&0xFF);
        data[5] = (byte) (mTotleIndex&0xFF);
        data[6] = (byte) ((mTotleIndex>>8)&0xFF);
        data[7] = (byte) mMinute;
        data[8] = (byte) mSecond;
        sendCmdToCan(data, data.length);
        //歌曲名
        sendUsbID3(MediaInfo.MediaInfo_mTitle);
        //歌手
        sendUsbID3(MediaInfo.MediaInfo_mArts);
    }

    private void sendUsbID3(String string){
        String className = "UTF-16BE";
        byte[] ID3data = new byte[36];
        ID3data[0] = (byte) 0xCB;
        ID3data[1] = (byte) 34;
        ID3data[2] = 0x11;//Unicode高
        ID3data[3] = 0x03;
        if (string.length() > 0) {
            try {
                int len = string.getBytes(className).length;
                byte[] TitleArray = new byte[len];
                if (TitleArray != null) {
                    TitleArray = string.getBytes(className);
                    if (TitleArray.length > 31) {
                        System.arraycopy(TitleArray, 0, ID3data, 4, 31);
                    } else {
                        System.arraycopy(TitleArray, 0, ID3data, 4,TitleArray.length);
                    }
                }
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            for (int j = 4; j < ID3data.length; j++) {
                ID3data[j] = 0x00;
            }
        }
        if (mCurMode == AppMode.MUSIC|| mCurMode==AppMode.VIDEO) {
            sendCmdToCan(ID3data, ID3data.length);
        }
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        //
        byte[] data = new byte[6];
        data[0] = (byte) 0xC5;
        data[1] = 0x04;
        data[2] = 0;//信号,电池无法获取
        switch (BTinfo2.bt_status) {
            case BTinfo2.CALL_STATE_INCALL:
//                data[3] = 0x02;
                if(mInCallThread == null && isInCall ==false) {
                    mInCallThread = new InCallTimeThread();
                    isInCall = true;
                    mInCallThread.start();
                }
                return;
            case BTinfo2.CALL_STATE_RINGING:
                data[3] = 0x01;
                sendPhoneNumToCan();
                break;
            case BTinfo2.CALL_STATE_DIALING:
                data[3] = 0x03;
                sendPhoneNumToCan();
                break;
            case BTinfo2.CALL_STATE_FREE:
                data[3] = 0x04;
                isInCall = false;
                break;
        }
        sendCmdToCan(data, data.length);
    }

    private void sendPhoneNumToCan(){
        //
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                String bt_phone_name = BTinfo.mPhoneName;
                if (BTinfo.mPhoneName == null) {
                    bt_phone_name = " ";//一个空格
                }
                if (bt_phone_name != null) {
                    if (bt_phone_name.length() > 14) {
                        bt_phone_name = bt_phone_name.substring(0, 13);
                    }
                }
                try {
                    byte[] text = new byte[17];
                    text[0] = (byte) 0xCB;
                    text[1] = 15;
                    text[2] = 0x01;//ASCII
                    text[3] = 0x01;
                    byte[] phone = bt_phone_name.getBytes("ISO-8859-1");
                    for(int i=0; i < phone.length; i++){
                        text[i+4] = phone[i];
                    }
                    sendCmdToCan(text, text.length);
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
            }
        },1000);
    }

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
                data[0] = (byte) 0xC5;
                data[1] = (byte) 0x04;
                data[2] = 0;
                data[3] = 0x02;
                data[4] = (byte) (mInCallTime / 60);
                data[5] = (byte) (mInCallTime % 60);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                sendCmdToCan(data, data.length);
                mInCallTime ++;
            }
            //通话结束
            byte[] data = new byte[6];
            data[0] = (byte) 0xC5;
            data[1] = (byte) 0x04;
            data[2] = 0;
            data[3] = 0x04;
            data[4] = 0;
            data[5] = 0;
            mInCallTime = 0;
            mInCallThread = null;
            sendCmdToCan(data,data.length);
        }
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    //空调相关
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
    public IAir getAirBean_rear(){
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

    @Override
    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }
    //
    private int preRearAir = -1;
    private void readAirInfo(byte[] pData){
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2],6));
        if (Util.getData(pData[2], 5) == 0) {
            air_obj.cycleMode(2);//out
        } else if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);//in
        }
        air_obj.setTemp(Util.getData(pData[2], 4));//My temp

        air_obj.autoMode(Util.getData(pData[2], 3));

        air_obj.dual(Util.getData(pData[2], 2));
        air_obj.maxFront(Util.getData(pData[2], 1));
        air_obj.rearDisFog(Util.getData(pData[2], 0));
        //
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 2));
        //bit4 空调数据变化位
        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        //自动空调数值。手动空调等级
        air_obj.setLeftTemp(getTempValue(pData[4]&0xFF));
        air_obj.setRightTemp(getTempValue(pData[8]&0xFF));

        //后座空调
        int mRearAir = pData[5]&0xFF;
        air_obj_rear.airPower(Util.getData(pData[5],7));
        air_obj_rear.windLevelMax(7);
        air_obj_rear.windLevel(Util.getData(pData[5], 4, 6));
        air_obj_rear.setLeftTemp(Util.getData(pData[5],0,3)+getStr(R.string.raise_rank));
        air_obj_rear.setRightTemp(Util.getData(pData[5],0,3)+getStr(R.string.raise_rank));
        air_obj.setRearLock(Util.getData(pData[6], 0));//前空调处显示
        //
        air_obj.frontDisFog(Util.getData(pData[6], 1));
        if(Util.getData(pData[6], 2) == 1) {
            air_obj.ACMax(2);
        }else{
            air_obj.ACMax(0);
        }
        //bit3 手动自动空调
        air_obj.BigAuto(Util.getData(pData[6], 4));
        air_obj.setHeatSteer(Util.getData(pData[6], 7));
        if(Util.getData(pData[6], 6) == 0) {
            mCanbusData.outdoortemp = pData[7] + "℃";
            itemTempUnit.setItemIndex(0);
        }else{
            int tempValue = (int) ( (pData[7] & 0xff) * 1.8f + 32);
            mCanbusData.outdoortemp = tempValue + "℉";
            itemTempUnit.setItemIndex(1);
        }

        air_obj.leftChairHeat(Util.getData(pData[9],0,1));
        air_obj.rightChairHeat(Util.getData(pData[9],2,3));
        air_obj.leftChairWind(Util.getData(pData[9],4,5));
        air_obj.rightChairWind(Util.getData(pData[9],6,7));

        if(mRearAir != preRearAir && preRearAir != -1
                && (air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() > 0)
                && CanApp.air_show){
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
            mAirView_rear.Refresh();
        }else {
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                    && CanApp.air_show) {
                if (mAirView_rear.getShow()) {
                    mAirView_rear.HideMsg();
                }
                mAirView.Refresh();
            }
        }
        preRearAir = mRearAir;

        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private String getTempValue(int data){
        String result = "--";
        if(data >= 0x1e && data <= 0x3c){
            if(data == 0x1e){
                result = "LO";
            }else if(data == 0x3c){
                result = "HI";
            }else{
                result = String.format("%.1f",data/2.0f)+"℃";
            }
        }
        if(data >= 0x77 && data <= 0xab){
            if(data == 0x77){
                result = "LO";
            }else if(data == 0xab){
                result = "HI";
            }else{
                result = (data/2)+"℉";
            }
        }
        return result;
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

    private long timeDown;
    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte[] data = new byte[4];
        data[0] = (byte) 0xC6;
        data[1] = 0x02;
        data[2] = (byte) 0xAC;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                data[3] = 0x01;
                break;
            case R.id.air_set_ac:
                data[3] = 0x02;
                break;
            case R.id.air_set_cycle_btn:
                data[3] = 0x03;
                break;
            case R.id.air_set_ac_max:
                data[3] = 0x04;
                break;
//            case R.id.air_set_max_front:
//                data[3] = 0x05;
//                break;
            case R.id.air_set_back_heat:
                data[3] = 0x06;
                break;
            case R.id.air_set_wind_mode:
                data[3] = 0x07;
                break;
            case R.id.air_set_air_off_on_rear:
                data[3] = 0x11;
                break;
            case R.id.air_set_air_lock_rear:
                data[3] = 0x12;
                break;
            case R.id.air_set_left_t_dec_rear:
                data[3] = 0x13;
                break;
            case R.id.air_set_left_t_add_rear:
                data[3] = 0x14;
                break;
            case R.id.air_set_fan_dec_rear:
                data[3] = 0x15;
                break;
            case R.id.air_set_fan_add_rear:
                data[3] = 0x16;
                break;
            case R.id.air_set_auto:
                data[3] = 0x17;
                break;
            case R.id.air_set_dual:
                data[3] = 0x18;
                break;
            //My Temp 长短按
            case R.id.air_set_my_temp:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    long offset = System.currentTimeMillis() - timeDown;
                    if(offset >2000){
                        data[3] = 0x1A;
                    }else{
                        data[3] = 0x19;
                    }
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    timeDown = System.currentTimeMillis();
                }
                break;
            case R.id.air_set_wind_up:
                data[3] = 0x20;
                break;
            case R.id.air_set_wind_palle:
                data[3] = 0x21;
                break;
            case R.id.air_set_wind_down:
                data[3] = 0x22;
                break;
            case R.id.air_set_left_t_add:
                data[3] = 0x24;
                break;
            case R.id.air_set_left_t_dec:
                data[3] = 0x23;
                break;
            case R.id.air_set_right_t_add:
                data[3] = 0x26;
                break;
            case R.id.air_set_right_t_dec:
                data[3] = 0x25;
                break;
            case R.id.air_set_fan_add:
                data[3] = 0x28;
                break;
            case R.id.air_set_fan_dec:
                data[3] = 0x27;
                break;
            case R.id.air_set_fornt_heat:
                data[3] = 0x05;
                break;
            case R.id.air_set_steer:
                data[3] = 0x2A;
                break;
            case R.id.air_set_left_heat:
                data[3] = 0x2B;
                break;
            case R.id.air_set_right_heat:
                data[3] = 0x2D;
                break;
            case R.id.air_set_left_chair_wind:
                data[3] = 0x2C;
                break;
            case R.id.air_set_right_chair_wind:
                data[3] = 0x2E;
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            sendCmdToCan(data, data.length);
        }
        return super.callBackOnTouch(v, event);
    }

    private void readRadarInfo(byte[] pData) {
        // TODO Auto-generated method stub
        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2]&0xFF, true);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]&0xFF, false);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]&0xFF, false);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5]&0xFF, true);
        }
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]&0xFF, true);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]&0xFF, false);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]&0xFF, false);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5]&0xFF, true);
            mRadarVedioView.mFrontRightWide = getRadarLevel(pData[6]&0xFF, true);
            mRadarVedioView.mFrontLeftWide = getRadarLevel(pData[7]&0xFF, true);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    private int getRadarLevel(int data, boolean isSide ){
        int result = 0;
        if(isSide){
            result = (data+5)/5;
            if(result > 6 || result < 0){
                result = 0;
            }
        }else{
            result = (data+4)/4;
            if(result > 8 || result < 0){
                result = 0;
            }
        }
        return result;
    }

    private int old_door_data;
    private void readBasicInfo(byte[] pData){
        mDoorView.mFront = Util.getData(pData[2], 2);
        mDoorView.mRear = Util.getData(pData[2], 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7);

        int nIsHasOneOpen =
                mDoorView.mFront + mDoorView.mRear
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
        //
        //乘客安全气囊，里程单位信息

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
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        Calendar mCalendar = Calendar.getInstance();
        byte[] data = new byte[5];
        data[0] = (byte) 0xC8;
        data[1] = 0x03;
        if(DateFormat.is24HourFormat(mServiceContext)) {
            data[2] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
            data[4] = 0x00;//
        }else{
            data[2] = (byte) mCalendar.get(Calendar.HOUR);
            if(mCalendar.get(Calendar.AM_PM) == Calendar.PM){
                data[4] = (byte) 0xC0;
            }else{
                data[4] = 0x40;
            }
        }
        data[3] = (byte) mCalendar.get(Calendar.MINUTE);
        if(mCalendar.get(Calendar.SECOND) % 59 == 0) {
            sendCmdToCan(data, data.length);
        }
    }

    //setting begin
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem itemEnvlightColor = new SettingItem();
    ISettingItem itemSeat1 = new SettingItem();
    ISettingItem itemSeat2 = new SettingItem();
    ISettingItem itemSeat3 = new SettingItem();
    ISettingItem itemSeat4 = new SettingItem();
    ISettingItem itemSeat5 = new SettingItem();
    ISettingItem itemSeat6 = new SettingItem();
    ISettingItem itemSeat7 = new SettingItem();
    ISettingItem itemSeat8 = new SettingItem();
    ISettingItem itemSeat9 = new SettingItem();
    ISettingItem itemSeat10 = new SettingItem();
    ISettingItem itemSeat11 = new SettingItem();
    ISettingItem itemLanguage = new SettingItem();
    ISettingItem itemTempUnit = new SettingItem();
    ISettingItem itemKmUnit = new SettingItem();

    ISettingItem item_0xBE = new SettingItem();
    private void initSetting(){
        itemEnvlightColor.setItemTitle(getStr(R.string.changan_envlight_color));
        String[][] strEnvlightColor = {
                { getStr(R.string.raise_atmos_lamp_blue1), getStr(R.string.raise_atmos_lamp_orange),
                        getStr(R.string.raise_atmos_lamp_blue2), getStr(R.string.raise_atmos_lamp_red),
                        getStr(R.string.raise_atmos_lamp_green),getStr(R.string.raise_atmos_lamp_blue3),
                        getStr(R.string.raise_atmos_lamp_purple),},
                { "C602B100", "C602B101",
                        "C602B102","C602B103",
                        "C602B104","C602B105",
                        "C602B106",} };
        itemEnvlightColor.setItemDialogStr(strEnvlightColor);
        //
        itemSeat1.setItemTitle(getStr(R.string.xp_ford_seat1));
        String[][] strSeat1 = {
                {getStr(R.string.hw_gm_close),getStr(R.string.Low),getStr(R.string.High),},
                {"C602B200","C602B201","C602B202"}
        };
        itemSeat1.setItemDialogStr(strSeat1);
        //
        itemSeat2.setItemTitle(getStr(R.string.xp_ford_seat2));
        String[][] strSeat2 = {
                {getStr(R.string.hw_gm_close),getStr(R.string.Low),getStr(R.string.High),},
                {"C602B300","C602B301","C602B302"}
        };
        itemSeat2.setItemDialogStr(strSeat2);
        //
        itemSeat3.setItemTitleRid(R.string.xp_ford_seat3);
        itemSeat3.setItemTitle(getStr(R.string.xp_ford_seat3));
        itemSeat3.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        itemSeat3.setShowValue(driverUp+"");
        //
        itemSeat4.setItemTitleRid(R.string.xp_ford_seat4);
        itemSeat4.setItemTitle(getStr(R.string.xp_ford_seat4));
        itemSeat4.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        itemSeat4.setShowValue(driverMid+"");
        //
        itemSeat5.setItemTitleRid(R.string.xp_ford_seat5);
        itemSeat5.setItemTitle(getStr(R.string.xp_ford_seat5));
        itemSeat5.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        itemSeat5.setShowValue(driverDown+"");
        //
        itemSeat6.setItemTitle(getStr(R.string.xp_ford_seat6));
        String[][] strSeat6 = {
                {getStr(R.string.hw_gm_close),getStr(R.string.Low),getStr(R.string.High),},
                {"C602B700","C602B207","C602B702"}
        };
        itemSeat6.setItemDialogStr(strSeat6);
        //
        itemSeat7.setItemTitle(getStr(R.string.xp_ford_seat7));
        String[][] strSeat7 = {
                {getStr(R.string.hw_gm_close),getStr(R.string.Low),getStr(R.string.High),},
                {"C602B800","C602B801","C602B802"}
        };
        itemSeat7.setItemDialogStr(strSeat7);
        //
        itemSeat8.setItemTitleRid(R.string.xp_ford_seat8);
        itemSeat8.setItemTitle(getStr(R.string.xp_ford_seat8));
        itemSeat8.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        itemSeat8.setShowValue(passengerUp+"");
        //
        itemSeat9.setItemTitleRid(R.string.xp_ford_seat9);
        itemSeat9.setItemTitle(getStr(R.string.xp_ford_seat9));
        itemSeat9.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        itemSeat9.setShowValue(passengerMid+"");
        //
        itemSeat10.setItemTitleRid(R.string.xp_ford_seat10);
        itemSeat10.setItemTitle(getStr(R.string.xp_ford_seat10));
        itemSeat10.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        itemSeat10.setShowValue(passengerDown+"");
        //
        itemSeat11.setItemTitle(getStr(R.string.xp_ford_seat11));
        String[][] strSeat11 = {
                {getStr(R.string.xp_ford_seat11_item1),getStr(R.string.xp_ford_seat11_item2),
                        getStr(R.string.xp_ford_seat11_item3),getStr(R.string.xp_ford_seat11_item4),},
                {"C602BC01","C602BC02","C602BC03","C602BC04"}
        };
        itemSeat11.setItemDialogStr(strSeat11);

        itemLanguage.setItemTitle(getStr(R.string.honda_language));
        String[][] strLanguage = {
                {getStr(R.string.bnr_lang_english_uk),getStr(R.string.bnr_lang_english_us),
                        getStr(R.string.German),getStr(R.string.Italian),
                        getStr(R.string.French),getStr(R.string.French)+"(US)",
                        getStr(R.string.Spanish),getStr(R.string.Spanish)+"(US)",
                        getStr(R.string.Turkish),getStr(R.string.Russian),
                        getStr(R.string.Dutch),getStr(R.string.Polish),
                        getStr(R.string.Swedish),getStr(R.string.Portuguese),
                        getStr(R.string.Chinese)},
                {"C602A402","C602A403","C602A404","C602A405","C602A406",
                        "C602A407","C602A408","C602A409","C602A40A","C602A40B",
                        "C602A40C","C602A40E","C602A412","C602A416","C602A41B",
                },
        };
        itemLanguage.setItemDialogStr(strLanguage);

        itemTempUnit.setItemTitle(getStr(R.string.Peugeot_TempUnit));
        String[][] strTempUnit = {
                {getStr(R.string.ras_hanten_temp_c),getStr(R.string.ras_hanten_temp_f)},
                {"C602A000","C602A001"}
        };
        itemTempUnit.setItemDialogStr(strTempUnit);

        itemKmUnit.setItemTitle(getStr(R.string.raise_ford_mile_unit));
        String[][] strKmUnit = {
                { getStr(R.string.km),getStr(R.string.mile)},
                {"C602A30E","C602A30F"}
        };
        itemKmUnit.setItemDialogStr(strKmUnit);

        int value = (Integer) mSharedPreferencesUtil.get("xp_video_flag", 0);
        item_0xBE.setItemTitle(getStr(R.string.str_baic_front));
        String[][] str0xBE = {
                {getStr(R.string.OFF),getStr(R.string.ON)},
                {"C602BE00","C602BE01"}
        };
        item_0xBE.setItemDialogStr(str0xBE);
        item_0xBE.setItemIndex(value);


        settingList.clear();
        settingList = addToSettingItem(settingList, item_0xBE);
        settingList = addToSettingItem(settingList, itemEnvlightColor);
        settingList = addToSettingItem(settingList, itemSeat1);
        settingList = addToSettingItem(settingList, itemSeat2);
        settingList = addToSettingItem(settingList, itemSeat3);
        settingList = addToSettingItem(settingList, itemSeat4);
        settingList = addToSettingItem(settingList, itemSeat5);
        settingList = addToSettingItem(settingList, itemSeat6);
        settingList = addToSettingItem(settingList, itemSeat7);
        settingList = addToSettingItem(settingList, itemSeat8);
        settingList = addToSettingItem(settingList, itemSeat9);
        settingList = addToSettingItem(settingList, itemSeat10);
        settingList = addToSettingItem(settingList, itemSeat11);
        settingList = addToSettingItem(settingList, itemLanguage);
        settingList = addToSettingItem(settingList, itemTempUnit);
        settingList = addToSettingItem(settingList, itemKmUnit);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    int driverUp=1;
    int driverMid=1;
    int driverDown=1;
    int passengerUp=1;
    int passengerMid=1;
    int passengerDown = 1;
    private void readSettingInfo(byte[] pData){
        itemEnvlightColor.setItemIndex(Util.getData(pData[2],0,3));
        itemSeat1.setItemIndex(Util.getData(pData[3],6,7));
        itemSeat2.setItemIndex(Util.getData(pData[3],4,5));
        driverUp = Util.getData(pData[3],0,3);
        if(driverUp>=1&&driverUp<=10){
            itemSeat3.setShowValue(""+driverUp);
        }
        driverMid = Util.getData(pData[4],4,7);
        if(driverMid>=1&&driverMid<=10){
            itemSeat4.setShowValue(""+driverMid);
        }
        driverDown = Util.getData(pData[4],0,3);
        if(driverDown>=1&&driverDown<=10){
            itemSeat5.setShowValue(""+driverDown);
        }
        itemSeat6.setItemIndex(Util.getData(pData[5],6,7));
        itemSeat7.setItemIndex(Util.getData(pData[5],4,5));
        passengerUp = Util.getData(pData[5],0,3);
        if(passengerUp>=1&&passengerUp<=10){
            itemSeat8.setShowValue(""+passengerUp);
        }
        passengerMid = Util.getData(pData[6],4,7);
        if(passengerMid>=1&&passengerMid<=10){
            itemSeat9.setShowValue(""+passengerMid);
        }
        passengerDown = Util.getData(pData[6],0,3);
        if(passengerDown>=1&&passengerDown<=10){
            itemSeat10.setShowValue(""+passengerDown);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void readLanguage(byte[] pData){
        if(pData[2]>=0x02 && pData[2] <=0x0C) {
            itemLanguage.setItemIndex(pData[2]-2);
        }else if(pData[2] == 0x0E){
            itemLanguage.setItemIndex(11);
        }else if(pData[2] == 0x12){
            itemLanguage.setItemIndex(12);
        }else if(pData[2] == 0x16){
            itemLanguage.setItemIndex(13);
        }else if(pData[2] == 0x1b){
            itemLanguage.setItemIndex(14);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        byte[] data = new byte[4];
        data[0] = (byte) 0xC6;
        data[1] = 0x02;
        data[3]=0x01;//减
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat3))) {
            driverUp--;
            if(driverUp < 1){
                driverUp = 1;
            }
            data[2]=(byte) 0xB4;
            itemSeat3.setShowValue(""+driverUp);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat4))) {
            driverMid--;
            if(driverMid < 1){
                driverMid = 1;
            }
            data[2]=(byte) 0xB5;
            itemSeat4.setShowValue(""+driverMid);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat5))) {
            driverDown--;
            if(driverDown < 1){
                driverDown= 1;
            }
            data[2]=(byte) 0xB6;
            itemSeat5.setShowValue(""+driverDown);
        }
        //
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat8))) {
            passengerUp--;
            if(passengerUp < 1){
                passengerUp = 1;
            }
            data[2]=(byte) 0xB9;
            itemSeat8.setShowValue(""+passengerUp);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat9))) {
            passengerMid--;
            if(passengerMid < 1){
                passengerMid = 1;
            }
            data[2]=(byte) 0xBA;
            itemSeat9.setShowValue(""+passengerMid);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat10))) {
            passengerDown--;
            if(passengerDown < 1){
                passengerDown= 1;
            }
            data[2]=(byte) 0xBB;
            itemSeat10.setShowValue(""+passengerDown);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);

        sendCmdToCan(data, data.length);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat11))) {
            //没有反馈
            itemSeat11.setItemIndex(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.changan_envlight_color))){
            itemEnvlightColor.setItemIndex(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat1))) {
            itemSeat1.setItemIndex(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat2))) {
            itemSeat2.setItemIndex(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat6))) {
            itemSeat6.setItemIndex(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat7))) {
            itemSeat7.setItemIndex(which);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.raise_ford_mile_unit))){
            itemKmUnit.setItemIndex(which);
        }

        if(iSettingItem.getItemTitle().equals(getStr(R.string.str_baic_front))){
            item_0xBE.setItemIndex(which);
            mSharedPreferencesUtil.put("xp_video_flag",which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        byte[] data = new byte[4];
        data[0] = (byte) 0xC6;
        data[1] = 0x02;
        data[3]=0x02;//加
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat3))) {
            driverUp++;
            if(driverUp >10){
                driverUp = 10;
            }
            data[2]=(byte) 0xB4;
            itemSeat3.setShowValue(""+driverUp);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat4))) {
            driverMid++;
            if(driverMid >10){
                driverMid = 10;
            }
            data[2]=(byte) 0xB5;
            itemSeat4.setShowValue(""+driverMid);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat5))) {
            driverDown++;
            if(driverDown > 10){
                driverDown= 10;
            }
            data[2]=(byte) 0xB6;
            itemSeat5.setShowValue(""+driverDown);
        }
        //
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat8))) {
            passengerUp++;
            if(passengerUp >10){
                passengerUp = 10;
            }
            data[2]=(byte) 0xB9;
            itemSeat8.setShowValue(""+passengerUp);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat9))) {
            passengerMid++;
            if(passengerMid >10){
                passengerMid = 10;
            }
            data[2]=(byte) 0xBA;
            itemSeat9.setShowValue(""+passengerMid);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.xp_ford_seat10))) {
            passengerDown++;
            if(passengerDown > 10){
                passengerDown= 10;
            }
            data[2]=(byte) 0xBB;
            itemSeat10.setShowValue(""+passengerDown);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);

        sendCmdToCan(data, data.length);
    }

    // 功放控制
    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[4];
            data[0] = (byte) 0xc6;
            data[1] = (byte) 0x02;
            switch (v.getId()) {
                case R.id.btn_treb_add:
                    if(mEqDataInfo.m_bTre < 0x0e) {
                        mEqDataInfo.m_bTre++;
                    }
                    data[2] = (byte) 0xC0;
                    data[3] = mEqDataInfo.m_bTre;
                    break;
                case R.id.btn_treb_sub:
                    if(mEqDataInfo.m_bTre > 0x00) {
                        mEqDataInfo.m_bTre--;
                    }
                    data[2] = (byte) 0xC0;
                    data[3] = mEqDataInfo.m_bTre;
                    break;
                case R.id.btn_mid_add:
                    if(mEqDataInfo.m_bMid < 0x0e) {
                        mEqDataInfo.m_bMid++;
                    }
                    data[2] = (byte) 0xC1;
                    data[3] = mEqDataInfo.m_bMid;
                    break;
                case R.id.btn_mid_sub:
                    if(mEqDataInfo.m_bMid > 0x00) {
                        mEqDataInfo.m_bMid--;
                    }
                    data[2] = (byte) 0xC1;
                    data[3] = mEqDataInfo.m_bMid;
                    break;
                case R.id.btn_bass_add:
                    if(mEqDataInfo.m_bBass < 0x0e) {
                        mEqDataInfo.m_bBass++;
                    }
                    data[2] = (byte) 0xC2;
                    data[3] = mEqDataInfo.m_bBass;
                    break;
                case R.id.btn_bass_sub:
                    if(mEqDataInfo.m_bBass > 0x00) {
                        mEqDataInfo.m_bBass--;
                    }
                    data[2] = (byte) 0xC2;
                    data[3] = mEqDataInfo.m_bBass;
                    break;
                case R.id.btn_balance_left:
                    if(mEqDataInfo.m_bBal > 0x00) {
                        mEqDataInfo.m_bBal--;
                    }
                    data[2] = (byte) 0xC4;
                    data[3] = mEqDataInfo.m_bBal;
                    break;
                case R.id.btn_balance_right:
                    if(mEqDataInfo.m_bBal < 0x0e) {
                        mEqDataInfo.m_bBal++;
                    }
                    data[2] = (byte) 0xC4;
                    data[3] = mEqDataInfo.m_bBal;
                    break;
                case R.id.btn_balance_down:
                    if(mEqDataInfo.m_bFad < 0x0e) {
                        mEqDataInfo.m_bFad++;
                    }
                    data[2] = (byte) 0xC3;
                    data[3] = mEqDataInfo.m_bFad;
                    break;
                case R.id.btn_balance_up:
                    if(mEqDataInfo.m_bFad > 0) {
                        mEqDataInfo.m_bFad--;
                    }
                    data[2] = (byte) 0xC3;
                    data[3] = mEqDataInfo.m_bFad;
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = (byte) 0xC6;
                    if(mEqDataInfo.m_bSurroundSound==1) {
                        data[3] = 0x01;
                        mEqDataInfo.m_bSurroundSound=0;//自己刷新UI
                    }else {
                        data[3] = 0x02;
                        mEqDataInfo.m_bSurroundSound=1;//自己刷新UI
                    }
                    break;
                case R.id.btn_speed_add:
                    data[2] = (byte) 0xC5;
                    if(mEqDataInfo.m_bSpeedOfLinkage==1) {
                        data[3] = 0x02;
                        mEqDataInfo.m_bSpeedOfLinkage=2;//自己刷新UI
                    }else if(mEqDataInfo.m_bSpeedOfLinkage==2) {
                        data[3] = 0x03;
                        mEqDataInfo.m_bSpeedOfLinkage=3;//自己刷新UI
                    }else if(mEqDataInfo.m_bSpeedOfLinkage==3) {
                        data[3] = 0x04;
                        mEqDataInfo.m_bSpeedOfLinkage=4;//自己刷新UI
                    }else if(mEqDataInfo.m_bSpeedOfLinkage==4) {
                        data[3] = 0x01;
                        mEqDataInfo.m_bSpeedOfLinkage=1;//自己刷新UI
                    }else {
                        data[3] = 0x01;
                        mEqDataInfo.m_bSpeedOfLinkage=1;//自己刷新UI
                    }
                    break;
                case R.id.btn_speed_sub:
                    data[2] = (byte) 0xC5;
                    if(mEqDataInfo.m_bSpeedOfLinkage==1) {
                        data[3] = 0x04;
                        mEqDataInfo.m_bSpeedOfLinkage=4;//自己刷新UI
                    }else if(mEqDataInfo.m_bSpeedOfLinkage==2) {
                        data[3] = 0x01;
                        mEqDataInfo.m_bSpeedOfLinkage=1;//自己刷新UI
                    }else if(mEqDataInfo.m_bSpeedOfLinkage==3) {
                        data[3] = 0x02;
                        mEqDataInfo.m_bSpeedOfLinkage=2;//自己刷新UI
                    }else if(mEqDataInfo.m_bSpeedOfLinkage==4) {
                        data[3] = 0x03;
                        mEqDataInfo.m_bSpeedOfLinkage=3;//自己刷新UI
                    }else {
                        data[3] = 0x01;
                        mEqDataInfo.m_bSpeedOfLinkage=1;//自己刷新UI
                    }
                    break;
                default:
                    break;
            }

            int speedOfLinkage = mEqDataInfo.m_bSpeedOfLinkage;
            if(speedOfLinkage == 1){
                mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_gm_close;
            }else if(speedOfLinkage == 2){
                mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Low;
            }else if(speedOfLinkage == 3){
                mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Middle;
            }else if(speedOfLinkage == 4){
                mEqDataInfo.m_bSpeedOfLinkageRid = R.string.High;
            }

            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanEQType);
            NotifyUI(mCanbusData, 1);
        }
    }

    @Override
    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    private void readEQInfo(byte[] pData){

        mEqDataInfo.m_bFad = (byte) Util.getData(pData[9], 4, 7);
        mEqDataInfo.m_bBal = (byte) Util.getData(pData[9], 0, 3);
        mEqDataInfo.m_bBass = (byte) Util.getData(pData[8], 0, 3);
        mEqDataInfo.m_bTre = (byte) Util.getData(pData[7], 4, 7);
        mEqDataInfo.m_bMid = (byte) Util.getData(pData[7], 0, 3);
        mEqDataInfo.m_bSurroundSound = (byte) Util.getData(pData[10], 0);
        int speedOfLinkage = (byte) Util.getData(pData[10], 6, 7)+1;
        if(speedOfLinkage == 1){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_gm_close;
        }else if(speedOfLinkage == 2){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Low;
        }else if(speedOfLinkage == 3){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Middle;
        }else if(speedOfLinkage == 4){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.High;
        }
        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[1]);
    }

    // 面板按键信息
    private void readPanelInfo(byte[] pData) {

        switch (pData[2] & 0xff){
            case 0x01:
            case 0x02:
            case 0x03:
            case 0x04:
            case 0x05:
                PerformSWCKey(OpandoraKeyIndex.KEY_BAND);
                break;
            case 0x06:
            case 0x08:
                PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
                break;
            case 0x11:
                PerformSWCKey(OpandoraKeyIndex.KEY_CALL_ON);
                break;
            case 0x12:
                PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
                break;
            case 0x13:
                PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP);
                break;
            case 0x14:
                PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN);
                break;
            case 0x15:
            case 0x16:
                PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
                break;
            default:
                break;
        }
    }

    //开始导航
    private static final int BEGIN_NAVIGATION = 8;
    private static final int END_NAVIGATION = 9;
    //开始模拟导航
    public static final int BEGIN_SIMULATE_NAVIGATION = 10;
    private static final int PAUSE_SIMULATE_NAVIGATION = 11;
    private static final int END_SIMULATE_NAVIGATION = 12;
    private boolean isNavi = false;
    @Override
    public void NaviInfoChange(Intent intent) {
        super.NaviInfoChange(intent);
        int type = intent.getIntExtra("KEY_TYPE", 0);
        if(type == 10019){
            int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
            if(state == BEGIN_NAVIGATION || state == BEGIN_SIMULATE_NAVIGATION){
                isNavi = true;
            }else if(state == END_NAVIGATION || state == PAUSE_SIMULATE_NAVIGATION || state == END_SIMULATE_NAVIGATION){
                isNavi = false;
            }
        }
        if(type != 10001){//引导信息
            return;
        }

        //转向图标编号
        int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);

        //导航信息
        byte[] data = new byte[7];
        data[0] = (byte) 0xC9;
        data[1] = 0x02;
        data[2] = getDirection(naviIcon);
        data[3] = 0x00;
        sendCmdToCan(data,data.length);
    }

    private byte getDirection(int direction){
        byte result = 0x00;
        //根据正北顺时针角度划分方位
        if((direction>=0 && direction <30) || direction>=300 ){
            result = 0x00;//北
        }else if(direction>=30 && direction <60){
            result = 0x08;//东北
        }else if(direction>=60 && direction <120){
            result = 0x01;//东
        }else if(direction>=120 && direction <150){
            result = 0x18;// 东南
        }else if(direction>=150 && direction <210){
            result = 0x20;// 南
        }else if(direction>=210 && direction <240){
            result = 0x28;// 西南
        }else if(direction>=240 && direction <300){
            result = 0x30;// 西
        }else if(direction>=300 && direction <330){
            result = 0x38;// 西北
        }
        return result;
    }
}
