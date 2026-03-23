package com.hcn.autocan.oudi.byd;

import static android.carsource.McuConstant.K_BACKLIGHT;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.HCY.BYD.BYD_PM25_Fragment;
import com.hcn.autocan.HCY.BYD.BYD_PM25_Window;
import com.hcn.autocan.HCY.BYD.CanDataBYD;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanWindowBase;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.util.ArrayList;

/**
 * Created by xieyuguang
 * Date: 2019/12/3
 * Description:
 * 欧迪 比亚迪全兼容协议文档V17
 */
public class OudiBydV17Decoder extends CanDataBaseDecorder {

    CanDataBYD mCanbusData = null;

    private boolean isRightVideo = false;
    //空调
    private byte[] airArr = null;
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;

    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    //
    BYD_PM25_Window mPM25Window = null;

    private IAir air_obj;
    private IAir air_obj_rear;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_max_front,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_fornt_heat,
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_back_heat,
            R.id.air_set_mode_sub,
            R.id.air_set_mode_add,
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

    int[][] Menu = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_info, R.string.main_pm25 },
            { R.drawable.can_air, R.string.main_carAir },
    };

    public OudiBydV17Decoder(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj_rear = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        //
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mPM25Window = new BYD_PM25_Window(R.layout.byd_pm25_window);
        //
        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
        mRadarOnClick = new MyOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch(event.getAction())
                {
                    case MotionEvent.ACTION_DOWN:
                        if(isRightVideo)
                            return;
                        layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl=null;
                        ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        mRadarVedioView.getLayout().findViewById(R.id.camera_change).setVisibility(View.GONE);
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right).setVisibility(View.GONE);
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set).setVisibility(View.GONE);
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
        mCanbusData = new CanDataBYD();

        initSetting();

        //没有版本号
        mCanbusData.CanVersion = "  ";
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        return Menu;
    }

    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if(canActivity == null) {
            return;
        }
        if(imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }else if(imageID == R.drawable.can_info){
            //PM2.5设定指令需要修改为0x74
            canActivity.switchFragment(BYD_PM25_Fragment.class.getName());
        }
    }

    @Override
    public void RequestData() {

    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null){
            mCanbusData = new CanDataBYD();
        }
        return mCanbusData;
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[0]&0xFF){
            case 0x06:
                //语音播报不支持
                break;
            case 0x24:
                readDoorInfo(pData);
                break;
            case 0x28:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                readAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x1e:
                readRearRadarInfo(pData);
                break;
            case 0x1d:
                readFrontRadarInfo(pData);
                break;
            case 0x07://车窗控制，右视开关，全景开关
                readSettingInfo(pData, size);
                break;
            case 0x15://全景开关状态，视图工作状态
                clearAngle();
                read360State(pData, size);
                break;
            case 0x14:
                readPm25Info(pData, size);
                break;
            case 0x20:
                readSWCInfo(pData, size);
                break;
            case 0x29:
                readAngleInfo(pData, size);
                break;
            case 0x17:
                clearAngle();
                readCameraState(pData, size);
                break;
            case 0x19://行驶设置
                readDriveSetInfo(pData);
                break;
            case 0x26:
                //车速转速
                break;
            case 0x27://车辆设置信息
                readCarSetInfo(pData);
                break;

        }
        return false;
    }

    private void readSWCInfo(byte[] pData, int size){
        if(pData[3] != 0x00){
            handleSWCPress(pData[2]&0xFF);
        }
        else{
            handleSWCRelease(mCurrentSWCKeyCode);
            prekeycode = 0x00;
        }
    }

    private int prekeycode = 0x00;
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
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0D:
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x0F:
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x11:
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x1A:
                //长按Power0x19已处理
                break;
            case 0x1B:
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x1D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x1E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x1F:
                Util.goToFragment(mServiceContext,Fragment_AirSetMondeo.class.getName());
                break;

        }
    }

    /**
     * 如果有差异，则需子类复写实现跳转
     */
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext,
                    Fragment_AirSetMondeo.class.getName());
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
        // TODO Auto-generated method stub
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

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

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        sendTimeInfo();
    }

    Time time = null;
    int old_minute = -1;
    private void sendTimeInfo() {
        time = new Time();
        time.setToNow();
        if(old_minute==time.minute)
        {
            time=null;
            return;
        }

        byte[] srcCmd = new byte[9];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0x76;
        srcCmd[1] = (byte) 0x07;
        srcCmd[2] = (byte) (time.year - 2000);
        srcCmd[3] = (byte) (time.month + 1);
        srcCmd[4] = (byte) time.monthDay;
        srcCmd[5] = (byte) time.hour;
        srcCmd[6] = (byte) time.minute;
        srcCmd[7] = (byte) time.second;
        srcCmd[8] = (byte) time.weekDay;
        old_minute=time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    //
    private void readDoorInfo(byte[] pData){
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5);
        mDoorView.mRear = Util.getData(pData[2], 3);
//		mDoorView.mFront = Util.getData(pData[2], 2, 2);
        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            mDoorView.RefreshWithoutTimeout();
        }
    }
    //
    private void readRearRadarInfo(byte[] pData){
        mRadarVedioView.mRearLeft = getRadarLevel(Util.byteToInt(pData[2]));
        mRadarVedioView.mRearMidLeft = getRadarLevel(Util.byteToInt(pData[3]));
        mRadarVedioView.mRearMidRight = getRadarLevel(Util.byteToInt(pData[4]));
        mRadarVedioView.mRearRight = getRadarLevel(Util.byteToInt(pData[5]));

        if(mRadarVedioView.getShow()){
            mRadarVedioView.RefreshUpdata();
        }
    }

    private void readFrontRadarInfo(byte[] pData){
        mRadarVedioView.mFrontLeft = getRadarLevel(Util.byteToInt(pData[2]));
        mRadarVedioView.mFrontMidLeft = getRadarLevel(Util.byteToInt(pData[3]));
        mRadarVedioView.mFrontMidRight = getRadarLevel(Util.byteToInt(pData[4]));
        mRadarVedioView.mFrontRight = getRadarLevel(Util.byteToInt(pData[5]));

        if(mRadarVedioView.getShow()){
            mRadarVedioView.RefreshUpdata();
        }
    }

    private int getRadarLevel(int data){
        int level = 8;
        if(data == 1){
            level = 7;
        }else if(data == 2){
            level = 5;
        }else if(data == 3){
            level = 3;
        }else if(data == 4){
            level = 1;
        }
        return level;
    }

    //全景
    private  ImageButton imgv=null;
    private LinearLayout layout_360_ctrl=null;
    class MyOnClick implements CanRadarVedioWindow.RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub

            switch (v.getId()) {
                case R.id.camera_change:
                case R.id.crtl_360_front:
                case R.id.crtl_360_rear:
                case R.id.crtl_360_left:
                case R.id.crtl_360_right:
                case R.id.crtl_360_left_right:
                case R.id.crtl_360_vision_set:
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    mRadarVedioView.SetRadarDisplay(0, true);
                    mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
                    mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
                    mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
                    mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                default:
                    break;
            }
            myHandler.removeMessages(DISMISS_ICON);
            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private void dialog(int textId)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());

        builder.setPositiveButton(R.string.hw_gm_sure, new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub


                dialog.dismiss();

            }
        });
        builder.setTitle(textId);
        builder.show();
    }

    private static final  int DIALOG_SHOW=1;
    private static final int DISMISS_ICON=2;
    Handler myHandler =new Handler()
    {
        public void handleMessage(Message msg) {

            switch(msg.what)
            {
                case DIALOG_SHOW:
                    dialog(msg.arg1);
                    break;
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
        };
    };

    //空调
    private int old_outdoor_temp = 0;
    private int old_rear_air = 0;
    private void readAirInfo(byte[] pData, int size){

        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.ACMax(Util.getData(pData[2], 4)  == 0 ? 0 : 2);
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2], 2));
        air_obj.frontDisFog(Util.getData(pData[2], 1));
        air_obj.rearDisFog(Util.getData(pData[2], 0));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));

        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LO");
        } else if ((pData[4] & 0xFF) == 0x1F) {
            air_obj.setLeftTemp("HI");
        } else if( (pData[4] & 0xFF)>= 0x01 && (pData[4] & 0xFF)<=0x1D){
            float temp = (pData[4]&0xFF)*0.5f + 17.5f;
            air_obj.setLeftTemp(temp + "℃");
        } else{
            air_obj.setLeftTemp("--");
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LO");
        } else if ((pData[5] & 0xFF) == 0x1F) {
            air_obj.setRightTemp("HI");
        } else if( (pData[5] & 0xFF)>= 0x01 && (pData[5] & 0xFF)<=0x1D){
            float temp = (pData[5]&0xFF)*0.5f + 17.5f;
            air_obj.setRightTemp(temp + "℃");
        } else{
            air_obj.setRightTemp("--");
        }

        if(Util.getData(pData[6], 7) == 1)
            air_obj.setAutoLevel(3);
        else
            air_obj.setAutoLevel(0);

        if(Util.getData(pData[6], 1) == 1){
            if ((pData[8] & 0xFF) == 0x00) {
                air_obj_rear.setLeftTemp("LO");
            } else if ((pData[8] & 0xFF) == 0x1F) {
                air_obj_rear.setLeftTemp("HI");
            } else if( (pData[8] & 0xFF)>= 0x01 && (pData[8] & 0xFF)<=0x1D){
                float temp = (pData[8]&0xFF)*0.5f + 17.5f;
                air_obj_rear.setLeftTemp(temp + "℃");
            } else{
                air_obj_rear.setLeftTemp("--");
            }
            air_obj_rear.setRightTemp("Rear");
            air_obj_rear.airPower(Util.getData(pData[9], 7));
            air_obj_rear.windMode(dealWindMode(Util.getData(pData[9], 5, 6)));
            air_obj_rear.autoMode(Util.getData(pData[9], 4));
            air_obj_rear.windLevelMax(7);
            air_obj_rear.windLevel(Util.getData(pData[9], 0,3));
        }

        if(old_outdoor_temp != (pData[7]&0xFF)){
            mCanbusData.outdoortemp = ((pData[7]&0xFF)*0.5 - 40.0f) + mServiceContext.getString(R.string.Centigrade);
            old_outdoor_temp = pData[7]&0xFF;
        }

        //rear info
        int rear_info = (pData[8]&0xFF) + (pData[9]&0XFF);
        if(old_rear_air != rear_info && Util.getData(pData[6], 1) == 1){
            if ((air_obj_rear.getPowerFlag() == 1)&& CanApp.air_show) {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
                mAirView_rear.Refresh();
            } else {
                if (mAirView_rear.getShow()) {
                    mAirView_rear.HideMsg();
                }
            }
            old_rear_air = rear_info;
        }else{
            if(Util.isPort()){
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
            }else{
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

    //设置
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem item_window_up = new SettingItem();
    ISettingItem item_window_down = new SettingItem();
    ISettingItem item_window_lock = new SettingItem();
    ISettingItem item_window_unlock = new SettingItem();
    //
    ISettingItem item_drive_turn = new SettingItem();
    ISettingItem item_drive_energy = new SettingItem();
    ISettingItem item_drive_charge = new SettingItem();
    ISettingItem item_drive_SOC = new SettingItem();
    //
    ISettingItem itemHomeLight = new SettingItem();
    ISettingItem itemLeaveLight = new SettingItem();
    ISettingItem itemAutoLock = new SettingItem();
    ISettingItem itemUnlockSet = new SettingItem();
    ISettingItem itemAirAutoModeSet = new SettingItem();
    ISettingItem itemBrakeAutoCycle = new SettingItem();
    ISettingItem itemBackcarOutRearMirror = new SettingItem();
    ISettingItem itemAutoModeWind = new SettingItem();
    ISettingItem itemTunnelAutoCycle = new SettingItem();
    ISettingItem itemVoiceChannelSet = new SettingItem();
    ISettingItem itemPanelBackLight = new SettingItem();
    ISettingItem itemDriverSeatAutoReset = new SettingItem();
    ISettingItem itemSteerAutoReset = new SettingItem();
    ISettingItem itemBackcarLeftRearMirror = new SettingItem();
    ISettingItem itemBackcarRightRearMirror = new SettingItem();

    private void initSetting() {

        item_window_up.setItemTitleRid(R.string.byd_remote_window_up);
        item_window_up.setItemTitle(getStr(R.string.byd_remote_window_up));
        item_window_up.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_window_up.setShowValue(getStr(R.string.HDF1_OFF));
        //
        item_window_down.setItemTitleRid(R.string.byd_remote_window_down);
        item_window_down.setItemTitle(getStr(R.string.byd_remote_window_down));
        item_window_down.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_window_down.setShowValue(getStr(R.string.HDF1_OFF));
        //
        item_window_lock.setItemTitleRid(R.string.byd_longclick_lock_window);
        item_window_lock.setItemTitle(getStr(R.string.byd_longclick_lock_window));
        item_window_lock.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_window_lock.setShowValue(getStr(R.string.HDF1_OFF));
        //
        item_window_unlock.setItemTitleRid(R.string.byd_longclick_unlock_window);
        item_window_unlock.setItemTitle(getStr(R.string.byd_longclick_unlock_window));
        item_window_unlock.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_window_unlock.setShowValue(getStr(R.string.HDF1_OFF));
        //
        item_drive_turn.setItemTitleRid(R.string.TurnDirectionHelpingMode);
        item_drive_turn.setItemTitle(getStr(R.string.TurnDirectionHelpingMode));
        item_drive_turn.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_drive_turn.setShowValue(getStr(R.string.Sports));
        //
        item_drive_energy.setItemTitleRid(R.string.energy_feedback_strength);
        item_drive_energy.setItemTitle(getStr(R.string.energy_feedback_strength));
        item_drive_energy.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_drive_energy.setShowValue(getStr(R.string.standard_feedback));
        //
        item_drive_charge.setItemTitleRid(R.string.charging_lock_working_mode);
        item_drive_charge.setItemTitle(getStr(R.string.charging_lock_working_mode));
        item_drive_charge.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_drive_charge.setShowValue(getStr(R.string.start_guard));
        //
        item_drive_SOC.setItemTitleRid(R.string.SOC_balance_point);
        item_drive_SOC.setItemTitle(getStr(R.string.SOC_balance_point));
        item_drive_SOC.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_drive_SOC.setShowValue("15");//15~70
        //
        itemHomeLight.setItemTitle(getStr(R.string.return_home_lighting));
        String str1[][] = {
                { getStr(R.string.hw_gm_close), "10s","20s",
                        "30s","40s","50s","60s" },
                { "75020100", "75020101", "75020102", "75020103",
                        "75020104", "75020105", "75020106" } };
        itemHomeLight.setItemDialogStr(str1);
        //
        itemLeaveLight.setItemTitle(getStr(R.string.leave_home_lighting));
        String str2[][] = {
                { getStr(R.string.hw_gm_close), "10s","20s",
                        "30s","40s","50s","60s" },
                { "75020200", "75020201", "75020202", "75020203",
                        "75020204", "75020205", "75020206" } };
        itemLeaveLight.setItemDialogStr(str2);
        //
        itemAutoLock.setItemTitle(getStr(R.string.auto_lock));
        String str3[][] = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "75020300", "75020301" } };
        itemAutoLock.setItemDialogStr(str3);
        //
        itemUnlockSet.setItemTitle(getStr(R.string.unlcok_set));
        String str4[][] = {
                {getStr(R.string.all_door),getStr(R.string.only_driving_door)},
                {"75020400", "75020401"}
        };
        itemUnlockSet.setItemDialogStr(str4);
        //
        itemAirAutoModeSet.setItemTitle(getStr(R.string.AirAutoMode));
        String str5[][] = {
                {getStr(R.string.economic), getStr(R.string.Comfort),getStr(R.string.intelligen)},
                {"75020500","75020501","75020502"}
        };
        itemAirAutoModeSet.setItemDialogStr(str5);
        //
        itemBrakeAutoCycle.setItemTitle(getStr(R.string.auto_internal_circle_for_parking));
        String str6[][] = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "75020600", "75020601" } };
        itemBrakeAutoCycle.setItemDialogStr(str6);
        //
        itemBackcarOutRearMirror.setItemTitle(getStr(R.string.backcar_out_rear_mirror));
        String str7[][] = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "75020700", "75020701" } };
        itemBackcarOutRearMirror.setItemDialogStr(str7);
        //
        itemAutoModeWind.setItemTitle(getStr(R.string.GMAutoFanSpeed));
        String str8[][] = {
                {getStr(R.string.Small), getStr(R.string.Middle),getStr(R.string.Big)},
                {"75020800","75020801","75020802"}
        };
        itemAutoModeWind.setItemDialogStr(str8);
        //
        itemTunnelAutoCycle.setItemTitle(getStr(R.string.enter_tunnel_auto_cycle));
        String str9[][] = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "75020900", "75020901" } };
        itemTunnelAutoCycle.setItemDialogStr(str9);
        //
        itemVoiceChannelSet.setItemTitle(getStr(R.string.voice_channel_set));
        String strA[][] = {
                { getStr(R.string.hw_ford_surr_0), "DTS" },
                { "75020A00", "75020A01" } };
        itemVoiceChannelSet.setItemDialogStr(strA);
        //

        itemPanelBackLight.setItemTitle(getStr(R.string.voice_channel_set));
        String strB[][] = {
                { getStr(R.string.hw_gm_close), "1","2","3","4","5","6","7","8","9","10",
                        "11","12","13","14","15","16","17","18","19","20",
                        "21","22","23","24","25","26","27","28","29","30","31","32"},
                { "75020B00", "75020B01", "75020B02", "75020B03", "75020B04", "75020B05",
                   "75020B06", "75020B07", "75020B08", "75020B09", "75020B0A", "75020B0B",
                   "75020B0C", "75020B0D", "75020B0E", "75020B0F", "75020B10", "75020B11",
                   "75020B12", "75020B13", "75020B14", "75020B15", "75020B16", "75020B17",
                   "75020B18", "75020B19", "75020B1A", "75020B1B", "75020B1C", "75020B1D",
                   "75020B1E", "75020B1F", "75020B20"} };
        itemPanelBackLight.setItemDialogStr(strB);
        //
        itemDriverSeatAutoReset.setItemTitle(getStr(R.string.hw_gm_drive_chiar_auto_bk));
        String strC[][] = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "75020C00", "75020C01" }
        };
        itemDriverSeatAutoReset.setItemDialogStr(strC);
        //
        itemSteerAutoReset.setItemTitle(getStr(R.string.steer_auto_reset));
        String strD[][] = {
                { getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) },
                { "75020D00", "75020D01" }
        };
        itemSteerAutoReset.setItemDialogStr(strD);
        //
        itemBackcarLeftRearMirror.setItemTitle(getStr(R.string.backcar_left_out_rear_mirror_auto_turn));
        String strE[][] = {
                { getStr(R.string.hw_gm_close), "1","2","3","4","5","6","7","8" },
                { "75020E00", "75020E01", "75020E02", "75020E03", "75020E04"
                        , "75020E05", "75020E06", "75020E07", "75020E08"}
        };
        itemBackcarLeftRearMirror.setItemDialogStr(strE);
        //
        itemBackcarRightRearMirror.setItemTitle(getStr(R.string.backcar_right_out_rear_mirror_auto_turn));
        String strF[][] = {
                { getStr(R.string.hw_gm_close), "1","2","3","4","5","6","7","8" },
                { "75020F00", "75020F01", "75020F02", "75020F03", "75020F04"
                        , "75020F05", "75020F06", "75020F07", "75020F08"}
        };
        itemBackcarRightRearMirror.setItemDialogStr(strF);

        settingList.clear();
        //
        settingList = addToSettingItem(settingList, item_window_up);
        settingList = addToSettingItem(settingList, item_window_down);
        settingList = addToSettingItem(settingList, item_window_lock);
        settingList = addToSettingItem(settingList, item_window_unlock);
        //
        settingList = addToSettingItem(settingList, item_drive_turn);
        settingList = addToSettingItem(settingList, item_drive_energy);
        settingList = addToSettingItem(settingList, item_drive_charge);
        settingList = addToSettingItem(settingList, item_drive_SOC);
        //
        settingList = addToSettingItem(settingList, itemHomeLight);
        settingList = addToSettingItem(settingList, itemLeaveLight);
        settingList = addToSettingItem(settingList, itemAutoLock);
        settingList = addToSettingItem(settingList, itemUnlockSet);
        settingList = addToSettingItem(settingList, itemAirAutoModeSet);
        settingList = addToSettingItem(settingList, itemBrakeAutoCycle);
        settingList = addToSettingItem(settingList, itemBackcarOutRearMirror);
        settingList = addToSettingItem(settingList, itemAutoModeWind);
        settingList = addToSettingItem(settingList, itemTunnelAutoCycle);
        settingList = addToSettingItem(settingList, itemVoiceChannelSet);
        settingList = addToSettingItem(settingList, itemPanelBackLight);
        settingList = addToSettingItem(settingList, itemDriverSeatAutoReset);
        settingList = addToSettingItem(settingList, itemSteerAutoReset);
        settingList = addToSettingItem(settingList, itemBackcarLeftRearMirror);
        settingList = addToSettingItem(settingList, itemBackcarRightRearMirror);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickLeft(iSettingItem);
        //行驶设置
        if(iSettingItem.getItemTitle().equals(getStr(R.string.TurnDirectionHelpingMode))
                || iSettingItem.getItemTitle().equals(getStr(R.string.energy_feedback_strength))
                || iSettingItem.getItemTitle().equals(getStr(R.string.charging_lock_working_mode))
                || iSettingItem.getItemTitle().equals(getStr(R.string.SOC_balance_point))) {
            byte[] data = new byte[4];
            data[0] = (byte) 0x82;
            data[1] = 0x02;
            if (iSettingItem.getItemTitle().equals(getStr(R.string.TurnDirectionHelpingMode))) {

                if (driveTurn == 2) {
                    driveTurn = 1;
                    item_drive_turn.setShowValue(getStr(R.string.Comfort));
                }else if (driveTurn == 3) {
                    driveTurn = 2;
                    item_drive_turn.setShowValue(getStr(R.string.Standard));
                }else if (driveTurn == 0) {
                    driveTurn = 3;
                    item_drive_turn.setShowValue(getStr(R.string.Sports));
                }else if (driveTurn == 1) {
                    driveTurn = 0;
                    item_drive_turn.setShowValue(getStr(R.string.HDF1_INVALUE));
                }
            }
            if (iSettingItem.getItemTitle().equals(getStr(R.string.energy_feedback_strength))) {

                if (driveEnergy == 0) {
                    driveEnergy = 1;
                    item_drive_energy.setShowValue(getStr(R.string.bigger_feedback));
                } else {
                    driveEnergy = 0;
                    item_drive_energy.setShowValue(getStr(R.string.standard_feedback));
                }
            }
            if (iSettingItem.getItemTitle().equals(getStr(R.string.charging_lock_working_mode))) {

                if (driveCharge == 0) {
                    driveCharge = 1;
                    item_drive_charge.setShowValue(getStr(R.string.stop_guard));
                } else {
                    driveCharge = 0;
                    item_drive_charge.setShowValue(getStr(R.string.start_guard));
                }
            }
            if (iSettingItem.getItemTitle().equals(getStr(R.string.SOC_balance_point))) {

                if (driveSoc > 15) {
                    driveSoc -= 1;
                    item_drive_SOC.setShowValue(""+driveSoc);
                }
            }
            data[2] = (byte)(driveTurn + 4*driveEnergy + 8*driveCharge);
            data[3] = (byte)driveSoc;
            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
            return;
        }
        //车窗设定
        byte cmdArr[]=new byte[3];
        cmdArr[0]=(byte) 0x79;
        cmdArr[1]=0x01;
        if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_remote_window_up))) {
            if(item_window_up.getShowValue().equals(getStr(R.string.HDF1_OFF))){
                windowup = 1;
                item_window_up.setShowValue(getStr(R.string.HDF1_ON));
            }else{
                windowup = 0;
                item_window_up.setShowValue(getStr(R.string.HDF1_OFF));
            }
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_remote_window_down))) {
            if(item_window_down.getShowValue().equals(getStr(R.string.HDF1_OFF))){
                windowdown = 1;
                item_window_down.setShowValue(getStr(R.string.HDF1_ON));
            }else{
                windowdown = 0;
                item_window_down.setShowValue(getStr(R.string.HDF1_OFF));
            }
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_longclick_lock_window))) {
            if(item_window_lock.getShowValue().equals(getStr(R.string.HDF1_OFF))){
                windowlock = 1;
                item_window_lock.setShowValue(getStr(R.string.HDF1_ON));
            }else{
                windowlock = 0;
                item_window_lock.setShowValue(getStr(R.string.HDF1_OFF));
            }
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_longclick_unlock_window))) {
            if(item_window_unlock.getShowValue().equals(getStr(R.string.HDF1_OFF))){
                windowunlock = 1;
                item_window_unlock.setShowValue(getStr(R.string.HDF1_ON));
            }else{
                windowunlock = 0;
                item_window_unlock.setShowValue(getStr(R.string.HDF1_OFF));
            }
        }
        cmdArr[2] = (byte)(128*windowup + 64*windowdown + 8*windowlock + 4*windowunlock);
        sendCmdToCan(cmdArr, cmdArr.length);
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickRight(iSettingItem);
        //行驶设置
        if(iSettingItem.getItemTitle().equals(getStr(R.string.TurnDirectionHelpingMode))
                || iSettingItem.getItemTitle().equals(getStr(R.string.energy_feedback_strength))
                || iSettingItem.getItemTitle().equals(getStr(R.string.charging_lock_working_mode))
                || iSettingItem.getItemTitle().equals(getStr(R.string.SOC_balance_point))) {
            byte[] data = new byte[4];
            data[0] = (byte) 0x82;
            data[1] = 0x02;
            if (iSettingItem.getItemTitle().equals(getStr(R.string.TurnDirectionHelpingMode))) {

                if (driveTurn == 0) {
                    driveTurn = 1;
                    item_drive_turn.setShowValue(getStr(R.string.Comfort));
                }else if (driveTurn == 1) {
                    driveTurn = 2;
                    item_drive_turn.setShowValue(getStr(R.string.Standard));
                }else if (driveTurn == 2) {
                    driveTurn = 3;
                    item_drive_turn.setShowValue(getStr(R.string.Sports));
                }else if (driveTurn == 3) {
                    driveTurn = 0;
                    item_drive_turn.setShowValue(getStr(R.string.HDF1_INVALUE));
                }
            }
            if (iSettingItem.getItemTitle().equals(getStr(R.string.energy_feedback_strength))) {

                if (driveEnergy == 0) {
                    driveEnergy = 1;
                    item_drive_energy.setShowValue(getStr(R.string.bigger_feedback));
                } else {
                    driveEnergy = 0;
                    item_drive_energy.setShowValue(getStr(R.string.standard_feedback));
                }
            }
            if (iSettingItem.getItemTitle().equals(getStr(R.string.charging_lock_working_mode))) {

                if (driveCharge == 0) {
                    driveCharge = 1;
                    item_drive_charge.setShowValue(getStr(R.string.stop_guard));
                } else {
                    driveCharge = 0;
                    item_drive_charge.setShowValue(getStr(R.string.start_guard));
                }
            }
            if (iSettingItem.getItemTitle().equals(getStr(R.string.SOC_balance_point))) {

                if (driveSoc < 0x46) {
                    driveSoc += 1;
                    item_drive_SOC.setShowValue(""+driveSoc);
                }
            }
            data[2] = (byte)(driveTurn + 4*driveEnergy + 8*driveCharge);
            data[3] = (byte)driveSoc;
            sendCmdToCan(data, data.length);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
            return;
        }
        //车窗设定
        byte cmdArr[]=new byte[3];
        cmdArr[0]=(byte) 0x79;
        cmdArr[1]=0x01;
        if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_remote_window_up))) {
            if(item_window_up.getShowValue().equals(getStr(R.string.HDF1_OFF))){
                windowup = 1;
                item_window_up.setShowValue(getStr(R.string.HDF1_ON));
            }else{
                windowup = 0;
                item_window_up.setShowValue(getStr(R.string.HDF1_OFF));
            }
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_remote_window_down))) {
            if(item_window_down.getShowValue().equals(getStr(R.string.HDF1_OFF))){
                windowdown = 1;
                item_window_down.setShowValue(getStr(R.string.HDF1_ON));
            }else{
                windowdown = 0;
                item_window_down.setShowValue(getStr(R.string.HDF1_OFF));
            }
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_longclick_lock_window))) {
            if(item_window_lock.getShowValue().equals(getStr(R.string.HDF1_OFF))){
                windowlock = 1;
                item_window_lock.setShowValue(getStr(R.string.HDF1_ON));
            }else{
                windowlock = 0;
                item_window_lock.setShowValue(getStr(R.string.HDF1_OFF));
            }
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.byd_longclick_unlock_window))) {
            if(item_window_unlock.getShowValue().equals(getStr(R.string.HDF1_OFF))){
                windowunlock = 1;
                item_window_unlock.setShowValue(getStr(R.string.HDF1_ON));
            }else{
                windowunlock = 0;
                item_window_unlock.setShowValue(getStr(R.string.HDF1_OFF));
            }
        }

        cmdArr[2] = (byte)(128*windowup + 64*windowdown + 8*windowlock + 4*windowunlock);
        sendCmdToCan(cmdArr, cmdArr.length);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
        cmdArr=null;
    }

    int windowup = 0;
    int windowdown = 0;
    int windowlock = 0;
    int windowunlock = 0;
    private void readSettingInfo(byte[] pData, int size){
        windowup = Util.getData(pData[2], 7);
        windowdown = Util.getData(pData[2], 6);
        windowlock = Util.getData(pData[2], 3);
        windowunlock = Util.getData(pData[2], 2);
        if(windowup == 1){
            item_window_up.setShowValue(getStr(R.string.HDF1_ON));
        }else{
            item_window_up.setShowValue(getStr(R.string.HDF1_OFF));
        }
        if(windowdown == 1){
            item_window_down.setShowValue(getStr(R.string.HDF1_ON));
        }else{
            item_window_down.setShowValue(getStr(R.string.HDF1_OFF));
        }
        if(windowlock == 1){
            item_window_lock.setShowValue(getStr(R.string.HDF1_ON));
        }else{
            item_window_lock.setShowValue(getStr(R.string.HDF1_OFF));
        }
        if(windowlock == 1){
            item_window_unlock.setShowValue(getStr(R.string.HDF1_ON));
        }else{
            item_window_unlock.setShowValue(getStr(R.string.HDF1_OFF));
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);

        if (Util.getData(pData[3], 7) == 1) {
            handleRightVideo(true);
        } else if (Util.getData(pData[3], 6) == 1) {
            handle360Video(true);
        }else{
            handleRightVideo(false);
            handle360Video(false);
        }
    }

    //
    private void clearAngle(){
        CanRadarVedioWindow.getInst().UpdateBackCarView(-1, (char) 0);//
    }

    private void readCameraState(byte[] pData, int size){
        if(Util.getData(pData[2], 7) == 1){
            handleRightVideo(true);
        } else{
            handleRightVideo(false);
        }
        if(Util.getData(pData[2], 6) == 1){
            handle360Video(true);
        } else{
            handle360Video(false);
        }
    }

    private void read360State(byte[] pData, int size){
        int state = Util.getData(pData[2], 0, 3);
        if(state == 2){
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_p);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
        }else if(state == 3){
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_p);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
        }else if(state == 4){
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_p);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
        }else if(state == 5){
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_p);
        }else{
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setBackgroundResource(R.drawable.kmrsmall_n);
            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setBackgroundResource(R.drawable.kmrsmall_n);
        }
        mRadarVedioView.RefreshWithoutTimeout();

        if(Util.getData(pData[2], 7) == 1){
            handle360Video(true);
            mRadarVedioView.SetRadarDisplay(2, false);
        }else{
            handle360Video(false);
            mRadarVedioView.SetRadarDisplay(0, true);
        }
    }

    //部分为设置项
    //部分为显示内容
    //有个弹窗报警
    private int prePM25Warn = 0;
    private void readPm25Info(byte[] pData, int size){
        mCanbusData.setACCCheck = Util.getData(pData[2], 7);
        mCanbusData.setDoorCheck = Util.getData(pData[2], 5);
        mCanbusData.set30minCheck = Util.getData(pData[2], 4);

        mCanbusData.valueCarInner = Util.get2byteToInt((byte)(pData[4]&0x0F), pData[3]);
        mCanbusData.valueCarOuter = Util.getData(pData[5], 4, 7)*256 +Util.getData(pData[5], 0, 3)*16 + Util.getData(pData[4], 4,7);
        mCanbusData.rankCarInner = Util.getData(pData[6], 0, 2);
        mCanbusData.rankCarOuter = Util.getData(pData[6], 3, 5);

        mCanbusData.setCarInnerCheck = Util.getData(pData[6], 6);
        mCanbusData.setCarInnerCheck = Util.getData(pData[6], 7);
        //
        if(Util.getData(pData[7], 0, 2) == 1 && prePM25Warn != 1){
            mPM25Window.hcnSendEmptyMessage(CanWindowBase.MessageShow);
        }
        prePM25Warn = Util.getData(pData[7], 0, 2);
        //
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }

    //行驶设置
    private int driveTurn, driveEnergy, driveCharge = 0;
    private int driveSoc = 15;
    private void readDriveSetInfo(byte[] pData){
        if(pData[0] == 0x19){
            driveTurn = Util.getData(pData[2], 0,1);
            driveEnergy = Util.getData(pData[2], 2);
            driveCharge = Util.getData(pData[2], 3);
            driveSoc = pData[3]&0xFF;
            if (driveTurn == 1) {
                item_drive_turn.setShowValue(getStr(R.string.Comfort));
            }else if (driveTurn == 2) {
                item_drive_turn.setShowValue(getStr(R.string.Standard));
            }else if (driveTurn == 3) {
                item_drive_turn.setShowValue(getStr(R.string.Sports));
            }else if (driveTurn == 0) {
                item_drive_turn.setShowValue(getStr(R.string.HDF1_INVALUE));
            }
            if (driveEnergy == 0) {
                item_drive_energy.setShowValue(getStr(R.string.standard_feedback));
            } else {
                item_drive_energy.setShowValue(getStr(R.string.bigger_feedback));
            }
            if (driveCharge == 0) {
                item_drive_charge.setShowValue(getStr(R.string.start_guard));
            } else {
                item_drive_charge.setShowValue(getStr(R.string.stop_guard));
            }
            item_drive_SOC.setShowValue(""+driveSoc);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    //读取转角
    private void readAngleInfo(byte[] pData, int size){
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[3], pData[2]);
        if(Util.getData(pData[3], 7) == 1){
            direction = -1;//right
            eps = (65536 - eps)/144;

        }else{
            direction = 1;//left
            eps = eps/144;
        }
        if(eps > 54)
            eps = 54;
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    //空调界面按键
    public IAir getAirBean() {
        if (air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }

    public IAir getAirBean_rear(){
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirView;
    }

    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0xe0;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x17;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x17;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x16;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x16;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x15;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x15;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x13;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x13;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x14;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x14;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_mode_sub:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x08;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x08;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_mode_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x07;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x07;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0A;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0A;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x09;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x09;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x03;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x03;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = 0x01;
                }
                break;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }
        return super.callBackOnTouch(v, event);
    }

    private void readCarSetInfo(byte[] pData){

        itemHomeLight.setItemIndex(pData[2]&0xFF);
        itemLeaveLight.setItemIndex(pData[3]&0xFF);
        itemAutoLock.setItemIndex(pData[4]&0xFF);
        itemUnlockSet.setItemIndex(pData[5]&0xFF);
        itemAirAutoModeSet.setItemIndex(pData[6]&0xFF);
        itemBrakeAutoCycle.setItemIndex(pData[7]&0xFF);
        itemBackcarOutRearMirror.setItemIndex(pData[8]&0xFF);
        itemAutoModeWind.setItemIndex(pData[9]&0xFF);
        itemTunnelAutoCycle.setItemIndex(pData[10]&0xFF);
        itemVoiceChannelSet.setItemIndex(pData[11]&0xFF);
        itemPanelBackLight.setItemIndex(pData[12]&0xFF);
        itemDriverSeatAutoReset.setItemIndex(pData[13]&0xFF);
        itemSteerAutoReset.setItemIndex(pData[14]&0xFF);
        itemBackcarLeftRearMirror.setItemIndex(pData[15]&0xFF);
        itemBackcarRightRearMirror.setItemIndex(pData[16]&0xFF);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

}
