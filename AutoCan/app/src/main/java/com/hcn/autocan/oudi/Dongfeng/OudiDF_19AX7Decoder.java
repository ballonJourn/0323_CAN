package com.hcn.autocan.oudi.Dongfeng;

import static android.carsource.McuConstant.K_BACKLIGHT;

import android.content.Context;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

/**
 * Created by xieyuguang
 * Date: 2020/1/9
 * Description:
 * 欧迪东风19款风神AX7_20款奕炫串口通信协议V1.pdf
 */
public class OudiDF_19AX7Decoder extends CanDataBaseDecorder {

    CanBusData_Dongfeng mCanbusData;

    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_wind_up,
            R.id.air_set_max_front,
            R.id.air_set_dual,
            R.id.air_set_ac_max,
//            R.id.air_set_right_t_dec,
//            R.id.air_set_right_t_add,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_down,
            R.id.air_set_wind_palle,
    };

    int[][] Menu = {
            { R.drawable.can_setting, R.string.main_canset },
//            { R.drawable.can_info, R.string.main_carinfo },
            { R.drawable.can_air, R.string.main_carAir },
            { R.drawable.can_panorama, R.string.raz_chAn_cam },
    };

    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    public OudiDF_19AX7Decoder(Context mContext) {
        super(mContext);

        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        //
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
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
                        camera_close.setVisibility(View.VISIBLE );
                        imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);

                        Button btn_temp;
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setText(R.string.front_camera);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setText(R.string.rear_camera);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setText(R.string.left_camera);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setText(R.string.right_camera);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setText(R.string.enter_fullscreen);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setText(R.string.exit_fullscreen);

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
        //
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null){
            mCanbusData = new CanBusData_Dongfeng();
        }

        initSettings();
    }

    @Override
    public void RequestData() {
        //请求版本号
        sendStringCmd("90017F");
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null){
            mCanbusData = new CanBusData_Dongfeng();
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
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
        if(imageID == R.drawable.can_panorama) {
            sendStringCmd("880101");
            handle360Video(true);
        }
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[0]&0xFF){
            case 0x20:
                readSwcButton(pData);
                break;
            case 0x21:
                readPanelButton(pData);
                break;
            case 0x23:
                readHVAC(pData);
                break;
            case 0x25:
            case 0x26:
                readRadarInfo(pData);
                break;
            case 0x28:
                readDoorInfo(pData);
                break;
            case 0x29:
                readSettingInfo(pData);
                break;
            case 0x30://带全景屏蔽转角
//                readAngleInfo(pData);
                break;
            case 0x36:
                mCanbusData.outdoortemp = (Util.getData(pData[2],7)==1?"-":"")+Util.getData(pData[2],0,6)+"℃";
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x37:
                break;
            case 0x7F:
                readVersionInfo(pData, size);
                break;


        }
        return false;
    }

    private void readSwcButton(byte[] pData){
            if(pData[3] == 0x00){
                handleSWCRelease(mCurrentSWCKeyCode);
                prekeycode = 0x00;
            }else{
                handleSWCPress(pData[2]&0xFF);
            }
    }

    private int prekeycode = 0;
    @Override
    public void handleSWCPress(int keycode) {
        if(keycode == prekeycode) return;//SWC 没有release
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
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0B:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
        }
    }

    private void readPanelButton(byte[] pData){
        if(pData[2] == 0x2B){
            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_ADD);
        }else if(pData[2] == 0x2C){
            goToOffset(pData[3], OpandoraKeyIndex.KEY_VOL_DEC);
        }else{
            if(pData[3] == 0x00){
                handleSWCRelease(mCurrentSWCKeyCode);
                prekeycode = 0x00;
            }else{
                handlePanelButton(pData[2]&0xFF);
            }
        }
    }

    private void handlePanelButton(int keycode){
        if(keycode == prekeycode) return;//没有release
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
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;

            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x09:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x20:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x24:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x2D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x2F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x30:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x32:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x33:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x34:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x35:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x36:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x37:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x38:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x39:
                mCurrentSWCKeyCode = K_BACKLIGHT;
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
        if(keycode == OpandoraKeyIndex.KEY_POWER)
            keycode = OpandoraKeyIndex.KEY_MUTE;
        if (keycode != 0x00 ) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }

    @Override
    public void handleSWCLongPress() {
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
            String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

    }

    @Override
    public boolean RadioInfo() {
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    public void sendStringCmd(String str){
        byte [] cmdArr= ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr,cmdArr.length);
    }

    //空调相关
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

    private void readHVAC(byte[] pData){
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2],6));
        if (Util.getData(pData[2], 5) == 0) {
            air_obj.cycleMode(2);//out
        } else if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);//in
        }
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.rearDisFog(Util.getData(pData[2],1));

        //前除霜=上吹风
        if(pData[3] == 0x01){
            air_obj.windMode(MyContants.WM_PARALLEL);
            air_obj.frontDisFog(0);
        }else if(pData[3] == 0x02){
            air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
            air_obj.frontDisFog(0);
        }else if(pData[3] == 0x03){
            air_obj.windMode(MyContants.WM_DOWN);
            air_obj.frontDisFog(0);
        }else if(pData[3] == 0x04){
            air_obj.windMode(MyContants.WM_UP_DOWN);
            air_obj.frontDisFog(1);
        }else if(pData[3] == 0x05){
            air_obj.windMode(MyContants.WM_UP);
            air_obj.frontDisFog(1);
        }else{
            air_obj.windMode(0);
            air_obj.frontDisFog(0);
        }

        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[4]&0xFF);

        if(pData[5] == 0x40){
            air_obj.setLeftTemp("LO");
//            air_obj.setRightTemp("LO");
        }else if(pData[5] == 0x60){
            air_obj.setLeftTemp("HI");
//            air_obj.setRightTemp("HI");
        }else if(pData[5]>0x40 && pData[5]<0x60){
            String temp = String.format("%.1f",((pData[5]-0x40)*0.5f + 16)) + "℃";
            air_obj.setLeftTemp(temp);
//            air_obj.setRightTemp(temp);
        }

        air_obj.setRightTemp("PM\n"+(pData[6]&0xFF));

        if (CanApp.air_show) {
            mAirView.Refresh();
        }

        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte cmdByte[] = new byte[8];
        cmdByte[0]=(byte) 0xC7;
        cmdByte[1]=(byte) 0x06;
        switch(v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x80;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x20;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x10;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if(air_obj.getCycleMode() == 1) {
                        cmdByte[2] = (byte) 0x08;
                    }else{
                        cmdByte[2] = (byte) 0x04;
                    }
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x02;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) 0x04;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) 0x02;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = (byte) 0x01;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) 0x10;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) 0x08;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) 0x04;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) 0x02;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[5] = (byte) 0x02;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[5] = (byte) 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[6] = (byte) 0x02;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[6] = (byte) 0x01;
                }
                break;
        }
        if(event.getAction()!=MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte,cmdByte.length);
        }
        return super.callBackOnTouch(v, event);
    }


    private void readRadarInfo(byte[] pData){
        if(pData[0] == 0x25) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], true);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],false);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4],false);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5],true);
        }
        if(pData[0] == 0x26) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2],true);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],false);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4],false);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5],true);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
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
    private int getRadarLevel(byte data, boolean isSide){
        int result = 8;
        if(isSide){
            if(data == 1){
                result = 7;
            }else if(data == 2){
                result = 5;
            }else if(data == 3){
                result = 3;
            }else if(data == 4){
                result = 1;
            }
        }else{
            if(data == 1){
                result = 7;
            }else if(data == 2){
                result = 5;
            }else if(data == 3){
                result = 3;
            }else if(data == 4){
                result = 2;
            } else if(data == 5){
                result = 1;
            }
        }
        return result;
    }

    //中控设置相关
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingList_two=new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingList_three=new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingList_four=new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingList_five=new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingList_six=new ArrayList<ISettingItem>();

    IMenuItem menuSetting_one =new MenuItem();
    IMenuItem menuSetting_two =new MenuItem();
    IMenuItem menuSetting_three =new MenuItem();
    IMenuItem menuSetting_four =new MenuItem();
    IMenuItem menuSetting_five =new MenuItem();
    IMenuItem menuSetting_six =new MenuItem();

    //剩余油量，仅显示
    ISettingItem itemAvailableFuel = new SettingItem();

    ISettingItem itemAccompanyHome = new SettingItem();
    String strAccompanyHome[][]={
            {"15s", "30s", "45s", "60s"},
            {"89020100", "89020101","89020102","89020103",}
    };

    ISettingItem itemRunningAutoLock = new SettingItem();
    String strRunningAutoLock[][]={
            {"OFF", "ON"},
            {"89020200", "89020201"}
    };

    ISettingItem itemAutoEmergentBrake = new SettingItem();
    String strAutoEmergentBrake[][]={
            {"OFF", "ON"},
            {"89020300", "89020301"}
    };

    ISettingItem itemFrontCollision = new SettingItem();
    String strFrontCollision[][]={
            {"OFF", "ON"},
            {"89020400", "89020401"}
    };

    ISettingItem itemHillDescentStart = new SettingItem();
    String strHillDescentStart[][]={
            {"OFF", "ON"},
            {"89020500", "89020501"}
    };

    ISettingItem itemBlindDetect = new SettingItem();
    String strBlindDetect[][]={
            {"OFF", "ON"},
            {"89020600", "89020601"}
    };

    ISettingItem itemRainSenseWindow = new SettingItem();
    String strRainSenseWindow[][]={
            {"OFF", "ON"},
            {"89020700", "89020701"}
    };

    ISettingItem itemExitAutoLock = new SettingItem();
    String strExitAutoLock[][]={
            {"OFF", "ON"},
            {"89020800", "89020801"}
    };

    ISettingItem itemPm25 = new SettingItem();
    String strPm25[][]={
            {"OFF", "ON"},
            {"89020900", "89020901"}
    };

    ISettingItem itemVoiceControlScuttle = new SettingItem();
    String strVoiceControlScuttle[][]={
            {"OFF", "ON"},
            {"89020A00", "89020A01"}
    };

    ISettingItem itemSideViewSupport = new SettingItem();
    String strSideViewSupport[][]={
            {"OFF", "ON"},
            {"89020B00", "89020B01"}
    };

    ISettingItem itemResetTPMS = new SettingItem();
    String strResetTPMS[][]={
            {""},
            {"89020C00"}
    };

    ISettingItem itemLanguage = new SettingItem();
    String strLanguage[][]={
            {getStr(R.string.HDF1_CN), getStr(R.string.HDF1_EN)},
            {"89020D00", "89020D01"}
    };

    ISettingItem itemPersonalPanelLeft = new SettingItem();
    String strPersonalPanelLeft[][]={
            {getStr(R.string.ODB_Enginespeed), getStr(R.string.str_key_navi), getStr(R.string.outside_tempreture)},
            {"89020E00", "89020E01","89020E02"}
    };

    ISettingItem itemPersonalPanelRight = new SettingItem();
    String strPersonalPanelRight[][]={
            {getStr(R.string.ODB_Enginespeed), getStr(R.string.str_key_navi), getStr(R.string.outside_tempreture)},
            {"89020F00", "89020F01","89020F02"}
    };

    ISettingItem itemCoolDown = new SettingItem();
    String strCoolDown[][]={
            {"OFF", "ON"},
            {"89021000", "89021001"}
    };
    ISettingItem itemOneClickWarm = new SettingItem();
    String strOneClickWarm[][]={
            {"OFF", "ON"},
            {"89021100", "89021101"}
    };
    ISettingItem itemSmogMode = new SettingItem();
    String strSmogMode[][]={
            {"OFF", "ON"},
            {"89021200", "89021201"}
    };
    ISettingItem itemParkMode = new SettingItem();
    String strParkMode[][]={
            {"OFF", "ON"},
            {"89021300", "89021301"}
    };
    ISettingItem itemBabysit = new SettingItem();
    String strBabysit [][]={
            {"OFF", "ON"},
            {"89021400", "89021401"}
    };
    ISettingItem itemSmokeMode = new SettingItem();
    String strSmokeMode [][]={
            {"OFF", "ON"},
            {"89021500", "89021501"}
    };
    ISettingItem itemRainSnow = new SettingItem();
    String strRainSnow [][]={
            {"OFF", "ON"},
            {"89021600", "89021601"}
    };

    ISettingItem itemPanelBrightness = new SettingItem();
    String strPanelBrightness [][]={
            {"1", "2", "3", "4", "5", "6"},
            {"89021701", "89021702", "89021703",
             "89021704", "89021705", "89021706"}
    };

    ISettingItem itemAtmosLamp = new SettingItem();
    String strAtmosLamp [][]={
            {"OFF", "ON"},
            {"89021800", "89021801"}
    };

    ISettingItem itemAtmosColor = new SettingItem();
    String strAtmosColor [][]={
            {getStr(R.string.red),getStr(R.string.pink),getStr(R.string.golden),getStr(R.string.orange),
                    getStr(R.string.blue),getStr(R.string.golf_white),getStr(R.string.green)},
            {"89021901", "89021902", "89021903", "89021904",
                    "89021905", "89021906", "89021907"}
    };

    ISettingItem itemAtmosBrightness = new SettingItem();
    String strAtmosBrightness [][]={
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"},
            {"89021A01", "89021A02", "89021A03",
              "89021A04", "89021A05", "89021A06",
              "89021A07", "89021A08", "89021A09",
              "89021A0A",}
    };

    ISettingItem itemEletricSwitch = new SettingItem();
    String strElectricSwitch [][]={
            {"OFF", "ON"},
            {"89021B00", "89021B01"}
    };

    ISettingItem itemEletricAutoLock = new SettingItem();
    String strElectricAutoLock [][]={
            {"OFF", "ON"},
            {"89021C00", "89021C01"}
    };

    ISettingItem itemEletricFoot = new SettingItem();
    String strElectricFoot [][]={
            {"OFF", "ON"},
            {"89021D00", "89021D01"}
    };

    ISettingItem itemEletricDelay = new SettingItem();
    String strElectricDelay [][]={
            {"10s", "15s", "20s", "30s"},
            {"89021E01", "89021E02", "89021E03", "89021E04"}
    };

    private void initSettings() {
        //初始化所有设置项
        itemAvailableFuel.setItemTitle(getStr(R.string.ODB_Residualoil));
        itemAvailableFuel.setItemDialogStr(new String[][]{{"--"},{""}});
        itemAvailableFuel.setItemType(MyContants.SETTING_NO_DIALOG);

        itemAccompanyHome.setItemTitle(getStr(R.string.Welcome));
        itemAccompanyHome.setItemDialogStr(strAccompanyHome);
        itemRunningAutoLock.setItemTitle(getStr(R.string.auto_trip_lock));
        itemRunningAutoLock.setItemDialogStr(strRunningAutoLock);

        itemResetTPMS.setItemTitle(getStr(R.string.hw_chAn_tire_reset));
        itemResetTPMS.setItemDialogStr(strResetTPMS);
        itemResetTPMS.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

        itemAutoEmergentBrake.setItemTitle(getStr(R.string.RH_AutoParkingSystem));
        itemAutoEmergentBrake.setItemDialogStr(strAutoEmergentBrake);
        itemFrontCollision.setItemTitle(getStr(R.string.RH_FrontCrashWarningSystem));
        itemFrontCollision.setItemDialogStr(strFrontCollision);
        itemHillDescentStart.setItemTitle(getStr(R.string.steep_slow_start));
        itemHillDescentStart.setItemDialogStr(strHillDescentStart);
        itemBlindDetect.setItemTitle(getStr(R.string.raise_kia_blind));
        itemBlindDetect.setItemDialogStr(strBlindDetect);
        itemRainSenseWindow.setItemTitle(getStr(R.string.rain_auto_close_window));
        itemRainSenseWindow.setItemDialogStr(strRainSenseWindow);
        itemExitAutoLock.setItemTitle(getStr(R.string.leave_auto_lock));
        itemExitAutoLock.setItemDialogStr(strExitAutoLock);
        itemPm25.setItemTitle(getStr(R.string.pm25_clear));
        itemPm25.setItemDialogStr(strPm25);
        itemSideViewSupport.setItemTitle(getStr(R.string.side_view_image));
        itemSideViewSupport.setItemDialogStr(strSideViewSupport);
        itemVoiceControlScuttle.setItemTitle(getStr(R.string.voice_control_skylight));
        itemVoiceControlScuttle.setItemDialogStr(strVoiceControlScuttle);
        itemLanguage.setItemTitle(getStr(R.string.honda_language));
        itemLanguage.setItemDialogStr(strLanguage);

        itemCoolDown.setItemTitle(getStr(R.string.fast_lower_tempreture));
        itemCoolDown.setItemDialogStr(strCoolDown);
        itemOneClickWarm.setItemTitle(getStr(R.string.one_click_warm));
        itemOneClickWarm.setItemDialogStr(strOneClickWarm);
        itemSmogMode.setItemTitle(getStr(R.string.smog_mode));
        itemSmogMode.setItemDialogStr(strSmogMode);
        itemParkMode.setItemTitle(getStr(R.string.park_mode));
        itemParkMode.setItemDialogStr(strParkMode);
        itemBabysit.setItemTitle(getStr(R.string.care_baby));
        itemBabysit.setItemDialogStr(strBabysit);
        itemSmokeMode.setItemTitle(getStr(R.string.smoke_mode));
        itemSmokeMode.setItemDialogStr(strSmokeMode);
        itemRainSnow.setItemTitle(getStr(R.string.rain_snow_mode));
        itemRainSnow.setItemDialogStr(strRainSnow);

        itemPersonalPanelLeft.setItemTitle(getStr(R.string.left_instrument_display));
        itemPersonalPanelLeft.setItemDialogStr(strPersonalPanelLeft);
        itemPersonalPanelRight.setItemTitle(getStr(R.string.right_instrument_dispaly));
        itemPersonalPanelRight.setItemDialogStr(strPersonalPanelRight);
        itemPanelBrightness.setItemTitle(getStr(R.string.MGGS_Instrument_brightness));
        itemPanelBrightness.setItemDialogStr(strPanelBrightness);

        itemAtmosLamp.setItemTitle(getStr(R.string.MGGS_Instrument_brightness));
        itemAtmosLamp.setItemDialogStr(strAtmosLamp);
        itemAtmosColor.setItemTitle(getStr(R.string.AmbientLightColor));
        itemAtmosColor.setItemDialogStr(strAtmosColor);
        itemAtmosBrightness.setItemTitle(getStr(R.string.bnr_ford_atoms_brightness));
        itemAtmosBrightness.setItemDialogStr(strAtmosBrightness);

        itemEletricSwitch.setItemTitle(getStr(R.string.electric_rear_door_switch));
        itemEletricSwitch.setItemDialogStr(strElectricSwitch);
        itemEletricAutoLock.setItemTitle(getStr(R.string.rear_door_close_auto_lock));
        itemEletricAutoLock.setItemDialogStr(strElectricAutoLock);
        itemEletricFoot.setItemTitle(getStr(R.string.rear_door_kick_sensor));
        itemEletricFoot.setItemDialogStr(strElectricFoot);
        itemEletricDelay.setItemTitle(getStr(R.string.electric_rear_door_delay_close));
        itemEletricDelay.setItemDialogStr(strElectricDelay);
        //列表清空
        settingList_one.clear();
        settingList_two.clear();
        settingList_three.clear();
        settingList_four.clear();
        settingList_five.clear();
        settingList_six.clear();
        //设置项导入列表
        settingList_one=addToSettingItem(settingList_one, itemAvailableFuel);
        settingList_one=addToSettingItem(settingList_one, itemAccompanyHome);
        settingList_one=addToSettingItem(settingList_one, itemRunningAutoLock);
        settingList_one=addToSettingItem(settingList_one, itemResetTPMS);
        settingList_one=addToSettingItem(settingList_one, itemAutoEmergentBrake);
        settingList_one=addToSettingItem(settingList_one, itemFrontCollision);
        settingList_one=addToSettingItem(settingList_one, itemHillDescentStart);
        settingList_one=addToSettingItem(settingList_one, itemBlindDetect);
        settingList_one=addToSettingItem(settingList_one, itemRainSenseWindow);
        settingList_one=addToSettingItem(settingList_one, itemExitAutoLock);
        settingList_one=addToSettingItem(settingList_one, itemPm25);
        settingList_one=addToSettingItem(settingList_one, itemSideViewSupport);
        settingList_one=addToSettingItem(settingList_one, itemVoiceControlScuttle);
        settingList_one=addToSettingItem(settingList_one, itemLanguage);

        settingList_two=addToSettingItem(settingList_two, itemCoolDown);
        settingList_two=addToSettingItem(settingList_two, itemOneClickWarm);
        settingList_two=addToSettingItem(settingList_two, itemSmogMode);
        settingList_two=addToSettingItem(settingList_two, itemParkMode);
        settingList_two=addToSettingItem(settingList_two, itemBabysit);
        settingList_two=addToSettingItem(settingList_two, itemSmokeMode);
        settingList_two=addToSettingItem(settingList_two, itemRainSnow);

        settingList_three=addToSettingItem(settingList_three, itemPersonalPanelLeft);
        settingList_three=addToSettingItem(settingList_three, itemPersonalPanelRight);

        settingList_four=addToSettingItem(settingList_four, itemPanelBrightness);
        settingList_four=addToSettingItem(settingList_four, itemAtmosLamp);
        settingList_four=addToSettingItem(settingList_four, itemAtmosColor);


        settingList_five=addToSettingItem(settingList_five, itemAtmosBrightness);

        settingList_six=addToSettingItem(settingList_six, itemEletricSwitch);
        settingList_six=addToSettingItem(settingList_six, itemEletricAutoLock);
        settingList_six=addToSettingItem(settingList_six, itemEletricFoot);
        settingList_six=addToSettingItem(settingList_six, itemEletricDelay);
        //
        //列表命名,把列表加入menu
        menuSetting_one.setMenuTitle(getStr(R.string.original_vehicle_setting));
        menuSetting_one.setSettingItem(settingList_one);
        menuSetting_two.setMenuTitle(getStr(R.string.scene_mode));
        menuSetting_two.setSettingItem(settingList_two);
        menuSetting_three.setMenuTitle(getStr(R.string.personal_panel_setting));
        menuSetting_three.setSettingItem(settingList_three);
        menuSetting_four.setMenuTitle(getStr(R.string.panel_brightness_envlight));
        menuSetting_four.setSettingItem(settingList_four);
        menuSetting_five.setMenuTitle(getStr(R.string.atmosphere_lamp));
        menuSetting_five.setSettingItem(settingList_five);
        menuSetting_six.setMenuTitle(getStr(R.string.eletric_rear_door));
        menuSetting_six.setSettingItem(settingList_six);
        //所有menu汇总
        allMenu=addToMenu(allMenu, menuSetting_one);
        allMenu=addToMenu(allMenu, menuSetting_two);
        allMenu=addToMenu(allMenu, menuSetting_three);
        allMenu=addToMenu(allMenu, menuSetting_four);
        allMenu=addToMenu(allMenu, menuSetting_five);
        allMenu=addToMenu(allMenu, menuSetting_six);
    }

    private void readDoorInfo(byte[] pData){
        mDoorView.mFront = Util.getData(pData[2], 2);
        mDoorView.mRear = Util.getData(pData[2], 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                        + mDoorView.mFrontLeft + mDoorView.mFrontRight
                        + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        }else{
            mDoorView.RefreshWithoutTimeout();
        }
        //剩余油量
        if(pData[3] == (byte)0xFF){
            itemAvailableFuel.setItemDialogStr(new String[][]{{"--"},{""}});
        }else {
            itemAvailableFuel.setItemDialogStr(new String[][]{{(pData[3]&0xFF) + "%"},{""}});
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void readAngleInfo(byte[] pData){
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[3], pData[2]);
        if (Util.getData(pData[3], 7) == 0) {//正数左转
            direction = 1;
            eps/=103;//0-1350
        } else {//负数右转
            direction = -1;
            eps = (65536 - eps);
            eps/=103;
        }
        if(eps > 54) {//防止错误数据过大
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    private void readSettingInfo(byte[] pData){
        itemAccompanyHome.setItemIndex(Util.getData(pData[2],6, 7));
        itemRunningAutoLock.setItemIndex(Util.getData(pData[2],5));
        itemAutoEmergentBrake.setItemIndex(Util.getData(pData[2],4));
        itemFrontCollision.setItemIndex(Util.getData(pData[2],3));
        itemHillDescentStart.setItemIndex(Util.getData(pData[2],2));
        itemBlindDetect.setItemIndex(Util.getData(pData[2],1));
        itemRainSenseWindow.setItemIndex(Util.getData(pData[2],0));

        itemExitAutoLock.setItemIndex(Util.getData(pData[3],7));
        itemPm25.setItemIndex(Util.getData(pData[3],6));
        itemSideViewSupport.setItemIndex(Util.getData(pData[3],5));
        itemVoiceControlScuttle.setItemIndex(Util.getData(pData[3],4));
        itemLanguage.setItemIndex(Util.getData(pData[3],3));

        itemCoolDown.setItemIndex(Util.getData(pData[4],7));
        itemOneClickWarm.setItemIndex(Util.getData(pData[4],6));
        itemSmogMode.setItemIndex(Util.getData(pData[4],5));
        itemParkMode.setItemIndex(Util.getData(pData[4],4));
        itemBabysit.setItemIndex(Util.getData(pData[4],3));
        itemSmokeMode.setItemIndex(Util.getData(pData[4],2));
        itemRainSnow.setItemIndex(Util.getData(pData[4],1));
        if(Util.getData(pData[5],4,7) != 0) {
            itemPersonalPanelLeft.setItemIndex(Util.getData(pData[5], 4, 7) - 1);
        }
        if(Util.getData(pData[5],0,3) != 0) {
            itemPersonalPanelRight.setItemIndex(Util.getData(pData[5], 0, 3) - 1);
        }

        itemPanelBrightness.setItemIndex(Util.getData(pData[6],5,7)-1);
        itemAtmosLamp.setItemIndex(Util.getData(pData[6],4));
        itemAtmosColor.setItemIndex(Util.getData(pData[6],0,3)-1);

        itemAtmosBrightness.setItemIndex(Util.getData(pData[7],4,7)-1);

        itemEletricSwitch.setItemIndex(Util.getData(pData[8],7));
        itemEletricAutoLock.setItemIndex(Util.getData(pData[8],6));
        itemEletricFoot.setItemIndex(Util.getData(pData[8],5));
        itemEletricDelay.setItemIndex(Util.getData(pData[8],2,4)-1);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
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


    //全景
    private ImageButton imgv=null;
    private LinearLayout layout_360_ctrl=null;
    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.crtl_360_front:
                    sendStringCmd("880102");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("880103");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("880104");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("880105");
                    break;
                case R.id.crtl_360_left_right://进入全屏
                    sendStringCmd("880106");
                    break;
                case R.id.crtl_360_vision_set://退出全屏
                    sendStringCmd("880107");
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    sendStringCmd("880100");
                    break;
                default:
                    break;
            }

            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON=2;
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
        }
    }


}
