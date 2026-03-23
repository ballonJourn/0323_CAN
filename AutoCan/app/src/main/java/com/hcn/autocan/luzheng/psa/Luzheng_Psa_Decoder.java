package com.hcn.autocan.luzheng.psa;

import static android.carsource.McuConstant.K_DOWN;
import static android.carsource.McuConstant.K_ENTER;
import static android.carsource.McuConstant.K_UP;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.jeep.EQDataInfo;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.luzheng.Ford.Decoder_Luzheng_Ford;
import com.hcn.autocan.luzheng.porsche.Luzheng_Porsche_Data;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CD_Item_Bar;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.radio.I_Radio_Item;
import com.hcn.autocan.ui.radio.RadioData;
import com.hcn.autocan.ui.radio.RadioItem;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.LogUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

/**
 * Created by yuhaifeng
 * Date: 2023/03/15
 * Description:路征_标志 407 串口通讯协议 V1.00.003
 * 1、请求诊断信息【0x87】 暂时不做
 */
public class Luzheng_Psa_Decoder extends CanDataBaseDecorder {

    private static final String TAG = "Luzheng_Bmw_Decoder";
    Luzheng_Porsche_Data mCanbusData = null;
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    int mHaveRightVedio = 0;
    int videoMode = 1;
    //原车收音
    RadioData mRadioData;
    int selectIndex = -1;
    I_Radio_Item item_temp = null;

    int[][] MenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_radio, R.string.main_radio},
            {R.drawable.can_cd, R.string.main_carcd},
            {R.drawable.can_eq, R.string.main_caneq},
    };

    @Override
    public int[][] getMainMenuItemData() {

        LogUtil.i(TAG, "getMainMenuItemData cartype" + CanApp.getCanBusType());
        return MenuItemData;

    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }else if(imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_radio) {
            canActivity.switchFragment(CanRadioFragment.class.getName());
        } else if (imageID == R.drawable.can_cd) {
            canActivity.switchFragment(CanCDFragment.class.getName());
        } else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        }
    }

    public Luzheng_Psa_Decoder(Context mContext) {
        super(mContext);
        // TODO Auto-generated constructor stub
        mCanbusData = new Luzheng_Porsche_Data();

        //行车雷达
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        //倒车雷达
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);

        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        initSetting();
        initRadio();
        initCdData();
        initEqData();

        mRadarOnClick = new Luzheng_Psa_Decoder.ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            //
            @Override
            public void OnTouch(View v, MotionEvent event) {
                byte[] data = new byte[7];
                data[0] = (byte) 0xa7;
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
                        data[2] = 0x01;

                        init360View();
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

    private void init360View() {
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
        btn_temp.setText(R.string.str_baic_front);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
        btn_temp.setVisibility(View.VISIBLE);
        btn_temp.setText(R.string.str_baic_rear);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
        btn_temp.setVisibility(View.VISIBLE);
        btn_temp.setText(R.string.str_baic_left);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
        btn_temp.setVisibility(View.VISIBLE );
        btn_temp.setText(R.string.str_baic_right);

        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_state);
        btn_temp.setVisibility(View.VISIBLE );
        btn_temp.setText(R.string.panorama);

        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.quanjing_standard);
        btn_temp.setVisibility(View.VISIBLE );
        btn_temp.setText(R.string.str_fullscreen_front);

        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.quanjing_180view);
        btn_temp.setVisibility(View.VISIBLE );
        btn_temp.setText(R.string.str_fullscreen_rear);

        //video mode
        imgvedio=( Button)mRadarVedioView.getLayout().findViewById(R.id.quanjing_largerview);
        imgvedio.setVisibility(View.VISIBLE );
        if(videoMode == 1){
            imgvedio.setText(R.string.str_video_mode1);
        }else if(videoMode == 2){
            imgvedio.setText(R.string.str_video_mode2);
        }else if(videoMode == 3){
            imgvedio.setText(R.string.str_video_mode3);
        }else if(videoMode == 4){
            imgvedio.setText(R.string.str_video_mode4);
        }else if(videoMode == 5){
            imgvedio.setText(R.string.str_video_mode5);
        }else if(videoMode == 6){
            imgvedio.setText(R.string.str_video_mode6);
        }

        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
        btn_temp.setVisibility(View.GONE);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
        btn_temp.setVisibility(View.GONE);
        btn_temp = null;

        myHandler.removeMessages(DISMISS_ICON);
        myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
    }

    private void refresh360View() {
        //video mode
        imgvedio=( Button)mRadarVedioView.getLayout().findViewById(R.id.quanjing_largerview);
        imgvedio.setVisibility(View.VISIBLE );
        if(videoMode == 1){
            imgvedio.setText(R.string.str_video_mode1);
        }else if(videoMode == 2){
            imgvedio.setText(R.string.str_video_mode2);
        }else if(videoMode == 3){
            imgvedio.setText(R.string.str_video_mode3);
        }else if(videoMode == 4){
            imgvedio.setText(R.string.str_video_mode4);
        }else if(videoMode == 5){
            imgvedio.setText(R.string.str_video_mode5);
        }else if(videoMode == 6){
            imgvedio.setText(R.string.str_video_mode6);
        }
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        byte bType = pData[0];
        switch (bType) {
            case 0x01:
                readCarInfo(pData, size);
                break;
            case 0x20:
                readPanelInfo(pData, size);
                break;
            case 0x21:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                readAirInfo(pData);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x29:
                readAngleInfo(pData,size);
                break;
            case 0x32:
                ReadRearRadarInfo(pData, size);
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x39://汽车功能状态信息
                break;
            case 0x3C:
                ReadSettingStatu(pData, size);
                break;
            case 0x33:
            case 0x34:
            case 0x35:
            case 0x3e:
                readCarInfo(pData, size);
                break;
            case 0x36:
                ReadOutsideTempInfo(pData, size);
                break;
            case 0x38:
                ReadDoorInfo(pData, size);
                ReadSettingInfo(pData, size);
                break;
            case (byte) 0x41:
                Read360Info(pData, size);
                break;
            case (byte) 0x51:
                switch (pData[2] ) {
                    case 0x01:
                        readRadioInfo(pData);
                        break;
                    case 0x02:
                        readCdInfo(pData);
                        break;
                    case 0x03:
                        readCdInfo(pData);
                        break;
                }

                break;
            case (byte) 0x52:
                readTextInfo(pData);
                break;
            case (byte) 0x53:
                ReadEqInfo(pData, size);
                break;
            case 0x7f:
                ReadVersionInfo(pData, size);
                break;
            default:
                break;
        }
        return false;
    }


    private void ReadSettingStatu(byte[] pData, int size) {
        int mSetStatue = Util.getData(pData[2],7);
        int mStatue0x8008 = Util.getData(pData[2],6);
        int mStatue0x8004 = Util.getData(pData[2],5);
        int mStatue0x8007 = Util.getData(pData[2],4);
        int mStatue0x8006 = Util.getData(pData[2],3);
        int mSetStatueClear = Util.getData(pData[2],2);
        int mSetStatueSeed = Util.getData(pData[2],1);
        int mStatue0x800E = Util.getData(pData[2],0);

        int mStatue0x800F = Util.getData(pData[3],7);
        int mSetStatueSeedlimit = Util.getData(pData[3],6);

        if(mSetStatue == 0){
            setISettingItemStatu(item0x8008,1,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
            setISettingItemStatu(item0x8004,1,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
            setISettingItemStatu(item0x8007,1,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
            setISettingItemStatu(item0x8006,1,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
            setISettingItemStatu(item0x800E,1,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
            setISettingItemStatu(item0x800F,1,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
        }else{
            setISettingItemStatu(item0x8008,mStatue0x8008,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
            setISettingItemStatu(item0x8004,mStatue0x8004,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
            setISettingItemStatu(item0x8007,mStatue0x8007,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
            setISettingItemStatu(item0x8006,mStatue0x8006,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
            setISettingItemStatu(item0x800E,mStatue0x800E,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
            setISettingItemStatu(item0x800F,mStatue0x800F,MyContants.SETTING_NO_DIALOG,MyContants.SETTING_ITEM_TYPE_MULTI);
        }
    }

    private void setISettingItemStatu(ISettingItem iSettingItem, int value, int type1,int type2) {
        if(value ==0){
            iSettingItem.setItemType(type1);
        }else{
            iSettingItem.setItemType(type2);
        }
    }


    private byte[] carinfoArr;
    private byte[] airArr;
    private void readAirInfo(byte[] pData){
        air_obj.airPower(Util.getData(pData[2],7));
        air_obj.AC(Util.getData(pData[2], 6));
        if(Util.getData(pData[2], 4,5) == 0){
            air_obj.cycleMode(2);//out
        }else if(Util.getData(pData[2], 4,5) == 1){
            air_obj.cycleMode(1);//in
        }else {
            air_obj.cycleMode(3);//Auto
        }

        air_obj.autoMode(Util.getData(pData[2],3));
        air_obj.dual(Util.getData(pData[2],2));
        air_obj.rearDisFog(Util.getData(pData[2],0));
        //
        air_obj.windLevelMax(8);
        air_obj.windLevel(Util.getData(pData[3],0,3) - 1);
        air_obj.windMode(getWindMode(Util.getData(pData[3],5,7)));

        air_obj.setWindModeRight(getWindMode(Util.getData(pData[4],5,7)));
        //
        if(pData[4] == 0x00){
            air_obj.setLeftTemp("LO");
        }else if( (pData[4] & 0xff) == 0xFF){
            air_obj.setLeftTemp("HI");
        }else if( (pData[4] & 0xff) >=0x20 && (pData[4] & 0xff) <= 0x3C){
            air_obj.setLeftTemp((0.5f * (pData[4] & 0xff - 0x20) + 14.0f)+"℃");
        }
        //
        if( (pData[5] & 0xff) == 0x00){
            air_obj.setRightTemp("LO");
        }else if( (pData[5] & 0xff) == 0xFF){
            air_obj.setRightTemp("HI");
        }else if( (pData[5] & 0xff) >=0x20 && (pData[5] & 0xff) <=0x3C ){
            air_obj.setRightTemp((0.5f * (pData[5] & 0xff - 0x20) + 14.0f)+"℃");
        }
        air_obj.frontDisFog(Util.getData(pData[6],7));
        if(Util.getData(pData[6],3) == 1){
            air_obj.ACMax(2);
        }else {
            air_obj.ACMax(0);
        }

        air_obj.setWindModeRight(getWindMode(Util.getData(pData[10],5,7)));

        if (CanApp.air_show && air_obj.getPowerFlag() == 1) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private int getWindMode(int data){
        int result = 0;
        switch (data){
            case 1:
                result = MyContants.WM_DOWN;
                break;
            case 2:
                result = MyContants.WM_PARALLEL;
                break;
            case 3:
                result = MyContants.WM_PARALLEL_DOWN;
                break;
            case 4:
                result = MyContants.WM_UP;
                break;
            case 5:
                result = MyContants.WM_UP_DOWN;
                break;
            case 6:
                result = MyContants.WM_UP_PARALLEL;
                break;
            case 7:
                result = MyContants.WM_UP_PARALLEL_DOWN;
                break;
        }
        return result;
    }


    private void Read360Info(byte[] pData, int size) {
        videoMode = Util.getData(pData[2],4,7);
        int iSOpen360 = Util.getData(pData[3],7);
        refresh360View();

        if(iSOpen360==1) {
            handle360Video(true);
        }else {
            handle360Video(false);
        }
    }

    private void ReadRearRadarInfo(byte[] pData, int size) {

        mRadarVedioView.mRearLeft = GetRadarLevel_6(Util.byteToInt(pData[3]));
        mRadarView.mRearLeft = GetRadarLevel_6(Util.byteToInt(pData[3]));
        mRadarVedioView.mRearMidLeft = GetRadarLevel_6(Util.byteToInt(pData[4]));
        mRadarView.mRearMidLeft = GetRadarLevel_6(Util.byteToInt(pData[4]));
        mRadarVedioView.mRearMidRight = GetRadarLevel_6(Util.byteToInt(pData[4]));
        mRadarView.mRearMidRight = GetRadarLevel_6(Util.byteToInt(pData[4]));

        mRadarVedioView.mRearRight = GetRadarLevel_6(Util.byteToInt(pData[5]));
        mRadarView.mRearRight = GetRadarLevel_6(Util.byteToInt(pData[5]));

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

        mRadarVedioView.mFrontLeft = GetRadarLevel_6(Util.byteToInt(pData[6]));
        mRadarView.mFrontLeft = GetRadarLevel_6(Util.byteToInt(pData[6]));
        mRadarVedioView.mFrontMidLeft = GetRadarLevel_6(Util.byteToInt(pData[7]));
        mRadarView.mFrontMidLeft = GetRadarLevel_6(Util.byteToInt(pData[7]));
        mRadarVedioView.mFrontMidRight = GetRadarLevel_6(Util.byteToInt(pData[7]));
        mRadarView.mFrontMidRight = GetRadarLevel_6(Util.byteToInt(pData[7]));

        mRadarVedioView.mFrontRight = GetRadarLevel_6(Util.byteToInt(pData[8]));
        mRadarView.mFrontRight = GetRadarLevel_6(Util.byteToInt(pData[8]));

        if (mbackCarStatus == START) {
            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
    }

    private int GetRadarLevel_6(int data) {
        int level = 0;
        if (data == 0xff) {
            return 8;
        } else if (data == 1) {
            level = 6;
        } else if (data == 2) {
            level = 5;
        }else if (data == 3) {
            level = 4;
        } else if (data == 4) {
            level = 3;
        } else if (data == 5) {
            level = 2;
        } else if (data == 6) {
            level = 1;
        } else {
            level = 8;
        }
        return level;
    }

    //车门数据有变化才刷新
    private int old_door_data;
    private void ReadDoorInfo(byte[] pData, int size) {

        mDoorView.mRear = Util.getData(pData[2], 3, 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 5, 5);
        mDoorView.mRearRight = Util.getData(pData[2], 4, 4);
        mDoorView.mFrontLeft = Util.getData(pData[2], 7, 7);
        mDoorView.mFrontRight = Util.getData(pData[2], 6, 6);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;

        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[2], 3, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[2], 3, 7);

    }


    private void readPanelInfo(byte[] pData, int size) {
        //方控
        release_type = 1;
        if ((pData[3] & 0xff) == 1) { //按下
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) { //抬起
            handleSWCRelease(mCurrentSWCKeyCode);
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
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x12:
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x13:
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
        }
    }


    /* 按下的方控和释放的方控类型 不一致 则return。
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
            if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) { //power 按键 短按静音 长按才power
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

    //子协议类需重写该方法 刷新方控监听时间
    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *
     * @param
     */
    private void readAngleInfo(byte[] pData, int size){
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[3], pData[2]);
        if(Util.getData(pData[3], 7) == 1){
            direction = -1;//right
            eps = (65536 - eps) * 54/5450;

        }else{
            direction = 1;//left
            eps = eps * 54 / 5450;
        }
        if(eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    private void ReadVersionInfo(byte[] pData, int size) {

        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {

            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);

    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new Luzheng_Porsche_Data();
        }
        return mCanbusData;
    }

    @Override
    public void eqBalanceInfoChang() {

    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();

    }



    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
    }

    @Override
    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    @Override
    public void ConnectCanBox(boolean connect) {
        if (connect) {
            // 请求数据
            sendStringCmd("810101");
            RequestData();
        } else {

        }
    }

    @Override
    public void RequestData() {
        sendStringCmd("810101");
        byte[] pData = new byte[3];
        pData[0] = (byte) 0x90;
        pData[1] = 0x04;
        pData[2] = 0x71;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x38;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x01;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x32;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x33;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x34;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x35;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x36;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x3B;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x30;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x3C;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x21;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x3D;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x3E;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x29;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x39;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x37;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x44;
        sendCmdToCan(pData, pData.length);
        pData[2] = (byte)0xFF;
        sendCmdToCan(pData, pData.length);
    }

    @Override
    public void ModeChangCallBack(int arg0, String arg1) {

        mCurSource = arg0;
        byte[] pData = new byte[15];
        switch (arg0) {
            case AppMode.TUNER:
                RadioInfo();
                return;
        }
    }

    private int mCurSource = 0;

    @Override
    public boolean RadioInfo() {
        // // TODO Auto-generated method stub

        byte[] pData = new byte[7];
        pData[0] = (byte)0x51;
        pData[1] = (byte)0x07;
        pData[2] = (byte)0x01;
        if (RadioInfoData.RadioInfo_band == 0) {// FM1
            pData[3] = 0x01;
        } else if (RadioInfoData.RadioInfo_band == 1) {// FM2
            pData[3] = 0x02;
        }else if (RadioInfoData.RadioInfo_band == 3) {// AM1
            pData[3] = 0x04;
        }

        int fFreq = RadioInfoData.RadioInfo_Freq / 100;
        pData[4] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8) & 0xff);
        pData[5] = (byte) (fFreq & 0xff);
        pData[6] = (byte) RadioInfoData.RadioInfo_FreqNum;

        if (mCurSource == AppMode.TUNER) {
            Log.e(TAG, "send data success");
            sendCmdToCan(pData, pData.length);
        }
        return false;
    }

    int mTotleIndex;
    int mUSBCurrentIndex;
    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
    }

    ISettingItem item0x8001 = new SettingItem(); //驻车辅助
    ISettingItem item0x8002 = new SettingItem(); //设置后雨刷器
    ISettingItem item0x8003 = new SettingItem(); //设置行李箱盖
    ISettingItem item0x8004 = new SettingItem(); //设置氛围照明
    ISettingItem item0x8005 = new SettingItem(); //设置倒车雷达停
    ISettingItem item0x8006 = new SettingItem(); //设置伴我回家照明
    ISettingItem item0x8007 = new SettingItem(); //设置迎宾照明
    ISettingItem item0x8008 = new SettingItem(); //设置日间行车开关
    ISettingItem item0x800A = new SettingItem(); //设置油耗单位
    ISettingItem item0x800B = new SettingItem(); //设置语言
    ISettingItem item0x800C = new SettingItem(); //设置盲区探测
    ISettingItem item0x800D = new SettingItem(); //设置发动机启停功能停用
    ISettingItem item0x800E = new SettingItem(); //迎宾功能
    ISettingItem item0x800F = new SettingItem(); //车门开启选项
    ISettingItem item0x8010 = new SettingItem(); //胎压标定

    ISettingItem item0x82Date07 = new SettingItem(); //设置预定里程
    ISettingItem item0x82Date06 = new SettingItem(); //清零 PAGE1 参数
    ISettingItem item0x82Date05 = new SettingItem(); //清零 PAGE2 参数
    ISettingItem item0x82Date03 = new SettingItem(); //行车电脑当前显示页

    ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
    IMenuItem menuSetting_one =new MenuItem();

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    private void initSetting() {

        String[][] str_0x8001 = { { getStr(R.string.raise_driver_assistance_stop_2), getStr(R.string.raise_driver_assistance_start_2) },
                { "80020100", "80020101" } };
        String[][] str_0x8002 = { { getStr(R.string.raise_peugeot_rear_wiper_start), getStr(R.string.raise_peugeot_rear_wiper_stop) },
                { "80020200", "80020201" } };
        String[][] str_0x8003 = { { getStr(R.string.Peugeot_BackBox)+getStr(R.string.BYD_Stop), getStr(R.string.Peugeot_BackBox)+getStr(R.string.BYD_Start) },
                { "80020200", "80020201" } };
        String[][] str_0x8004 = { { getStr(R.string.close),
                getStr(R.string.Peugeot_data_0), getStr(R.string.Peugeot_data_1),
                getStr(R.string.Peugeot_data_2), getStr(R.string.Peugeot_data_3),
                getStr(R.string.Peugeot_data_4), getStr(R.string.Peugeot_data_5),
                getStr(R.string.Peugeot_data_6)},
                { "80020400", "80020401", "80020402", "80020403", "80020404", "80020405", "80020406", "80020407"  } };

        String[][] str_0x8005 = { { getStr(R.string.raise_radar_switch)+getStr(R.string.BYD_Stop), getStr(R.string.raise_radar_switch)+getStr(R.string.BYD_Start)},
                { "80020500", "80020501" } };
        String[][] str_0x8006 = { { getStr(R.string.close), getStr(R.string.raise_HomeLight_15s),
                getStr(R.string.raise_HomeLight_30s), getStr(R.string.raise_HomeLight_60s),},
                { "80020600", "80020601" , "80020602", "80020603"} };
        String[][]  str_0x8007 = { { getStr(R.string.close), getStr(R.string.raise_HomeLight_15s),
                getStr(R.string.raise_HomeLight_30s), getStr(R.string.raise_HomeLight_60s),},
                { "80020700", "80020701" , "80020702", "80020703"} };
        String[][] str_0x8008 = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "80020800", "80020801" } };
        String[][] str_0x8009 = { { getStr(R.string.Peugeot_ClassicSound), getStr(R.string.Peugeot_CrystalMelody),
                getStr(R.string.Peugeot_UrbanRhythm), getStr(R.string.Peugeot_JungleFantasy)},
                { "80020901", "80020902", "80020903", "80020904"} };
        String[][]  str_0x800A = { { getStr(R.string.raise_oil_unit_km), getStr(R.string.raise_oil_unit_l) , getStr(R.string.raise_oil_unit_mgp)},
                { "80020A00", "80020A01" , "80020A02"} };
        String[][] str_0x800B = { { getStr(R.string.djgm_EN), getStr(R.string.djgm_CNA),
                getStr(R.string.Russian), getStr(R.string.raise_language_french),
                getStr(R.string.German), getStr(R.string.Spanish),
                getStr(R.string.Italian), getStr(R.string.Dutch),
                getStr(R.string.Polish), getStr(R.string.Turkish),},
                {"80020B00", "80020B01", "80020B02",
                        "80020B03", "80020B04", "80020B05", "80020B06",
                        "80020B07", "80020B08", "80020B09"}};
        String[][] str_0x800C = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "80020C00", "80020C01" } };
        String[][] str_0x800D = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "80020D00", "80020D01" } };
        String[][] str_0x800E = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "80020E00", "80020E01" } };
        String[][] str_0x800F = { { getStr(R.string.raise_only_driver_door), getStr(R.string.raise_all_doors) },
                { "80020F00", "80020F01" } };
        String[][] str_0x8010 = { { getStr(R.string.hw_bk_no), getStr(R.string.hw_bk_yes) },
                { "80021000", "80021001" } };

        String[][] str_0x8207 = { { getStr(R.string.hw_cq_comfort_nomal), getStr(R.string.str_write_scheduled_mileage) },
                { "0", "0" } };
        String[][] str_0x8206 = { { getStr(R.string.hw_cq_comfort_nomal), getStr(R.string.str_clear_PAGE1) },
                { "0", "0" } };
        String[][] str_0x8205 = { { getStr(R.string.hw_cq_comfort_nomal), getStr(R.string.str_clear_PAGE2) },
                { "0", "0" } };
        String[][] str_0x8203 = { { "Page0", "Page1" , "Page2"},
                { "0", "0" } };

        setISettingItem(item0x8001,getStr(R.string.djgm_ParkSupport),str_0x8001,0,0,0,"");
        setISettingItem(item0x8002,getStr(R.string.raise_rear_wiper),str_0x8002,0,0,0,"");
        setISettingItem(item0x8003,getStr(R.string.Peugeot_BackBox),str_0x8003,10,0,100,"%");
        setISettingItem(item0x8004,getStr(R.string.Peugeot_AtmosphereLight),str_0x8004,0,0,0,"");
        setISettingItem(item0x8005,getStr(R.string.raise_radar_switch),str_0x8005,0,0,0,"");
        setISettingItem(item0x8006,getStr(R.string.raise_HomeLight),str_0x8006,0,0,0,"");
        setISettingItem(item0x8007,getStr(R.string.Peugeot_WelcomeLight),str_0x8007,0,0,0,"");
        setISettingItem(item0x8008,getStr(R.string.Doblo_DaytimeDrivingLights),str_0x8008,0,0,0,"");
        setISettingItem(item0x800A,getStr(R.string.bnr_gz_unit_oil),str_0x800A,0,0,0,"");
        setISettingItem(item0x800B,getStr(R.string.Jeep_Language),str_0x800B,0,0,0,"");
        setISettingItem(item0x800C,getStr(R.string.Peugeot_BlindAreaOff),str_0x800C,0,0,0,"");
        setISettingItem(item0x800D,getStr(R.string.Peugeot_Transmitter),str_0x800D,0,0,0,"");
        setISettingItem(item0x800E,getStr(R.string.hw_bk_welcome),str_0x800E,0,0,0,"");
        setISettingItem(item0x800F,getStr(R.string.Peugeot_CarDoorSelect),str_0x800F,0,0,0,"");
        setISettingItem(item0x8010,getStr(R.string.Peugeot_TpmCalibration),str_0x8010,0,0,0,"");

        setISettingItem(item0x82Date07,getStr(R.string.str_set_scheduled_mileage),str_0x8207,0,0,0,"");
        setISettingItem(item0x82Date06,getStr(R.string.str_clear_PAGE1),str_0x8207,0,0,0,"");
        setISettingItem(item0x82Date05,getStr(R.string.str_clear_PAGE2),str_0x8207,0,0,0,"");
        setISettingItem(item0x82Date03,getStr(R.string.str_current_display_page),str_0x8203,0,0,0,"");

        settingList_one.clear();
        settingList_one = addToSettingItem(settingList_one, item0x8001);
        settingList_one = addToSettingItem(settingList_one, item0x8002);
        settingList_one = addToSettingItem(settingList_one, item0x8004);
        settingList_one = addToSettingItem(settingList_one, item0x8005);
        settingList_one = addToSettingItem(settingList_one, item0x8006);
        settingList_one = addToSettingItem(settingList_one, item0x8007);
        settingList_one = addToSettingItem(settingList_one, item0x8008);
        settingList_one = addToSettingItem(settingList_one, item0x800A);
        settingList_one = addToSettingItem(settingList_one, item0x800B);
        settingList_one = addToSettingItem(settingList_one, item0x800C);
        settingList_one = addToSettingItem(settingList_one, item0x800D);
        settingList_one = addToSettingItem(settingList_one, item0x800E);
        settingList_one = addToSettingItem(settingList_one, item0x800F);
        settingList_one = addToSettingItem(settingList_one, item0x8010);

        menuSetting_one.setMenuTitle("setting");
        menuSetting_one.setSettingItem(settingList_one);

        allMenu = addToMenu(allMenu, menuSetting_one);
    }

    private void setISettingItem(ISettingItem item, String title, String[][] sDialogStr, int type,int min,int max,String sUnit) {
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
            item.setShowValue(min+sUnit);
        }else if(type != 0 && type != MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT){
            item.setItemType(type);
            item.setItemDialogStr(sDialogStr);
        }else {
            item.setItemDialogStr(sDialogStr);

        }
    }

    private void ReadSettingInfo(byte[] pData, int size) {

        item0x8002.setItemIndex(Util.getData(pData[3],7));
        item0x8004.setItemIndex(Util.getData(pData[4],5,7));
        item0x8001.setItemIndex(Util.getData(pData[4],4,4));
        item0x8005.setItemIndex(Util.getData(pData[4],3));
        item0x8006.setItemIndex(Util.getData(pData[5],6,7));
        item0x8007.setItemIndex(Util.getData(pData[5],4,5));
        item0x8008.setItemIndex(Util.getData(pData[5],3));
        item0x800C.setItemIndex(Util.getData(pData[6],7));
        item0x800D.setItemIndex(Util.getData(pData[6],6));
        item0x800E.setItemIndex(Util.getData(pData[6],5));
        item0x800F.setItemIndex(Util.getData(pData[6],4));
        item0x800B.setItemIndex(Util.getData(pData[6],0,3));
        item0x8001.setShowValue((Util.get1byteToShort(pData[5]) * 10)+"s");
        item0x800A.setItemIndex(Util.getData(pData[7],6,7));

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    int m0x82Date07 = 0;
    int m0x82Date06 = 0;
    int m0x82Date05 = 0;
    int m0x82Date03 = 0;
    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);

        byte[] data = new byte[8];
        data[0] = (byte) 0x82;
        data[1] = (byte) 0x06;
        data[2] = (byte) 0x00;
        data[3] = (byte) 0x00;
        data[4] = (byte) 0x00;

        data[5] = (byte) 0x00;
        data[6] = (byte) 0x00;
        data[7] = (byte) 0x00;

        //发指令后无状态返回
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_set_scheduled_mileage))) {
            m0x82Date06=item0x82Date06.getItemIndex();
            m0x82Date05=item0x82Date05.getItemIndex();
            m0x82Date03=item0x82Date03.getItemIndex();

            byte[] dataTemp = new byte[4];
            dataTemp[0] = (byte) (which << 7);
            dataTemp[1] = (byte) (m0x82Date06 << 6);
            dataTemp[2] = (byte) (m0x82Date05 << 5);
            dataTemp[3] = (byte) (m0x82Date03 << 0);

            data[5] = (byte) (dataTemp[0] | dataTemp[1] | dataTemp[2] | dataTemp[3]);
            sendCmdToCan(data,data.length);

        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_clear_PAGE1))) {
            m0x82Date07=item0x82Date07.getItemIndex();
            m0x82Date05=item0x82Date05.getItemIndex();
            m0x82Date03=item0x82Date03.getItemIndex();

            byte[] dataTemp = new byte[4];
            dataTemp[0] = (byte) (m0x82Date07 << 7);
            dataTemp[1] = (byte) (which << 6);
            dataTemp[2] = (byte) (m0x82Date05 << 5);
            dataTemp[3] = (byte) (m0x82Date03 << 0);

            data[5] = (byte) (dataTemp[0] | dataTemp[1] | dataTemp[2] | dataTemp[3]);
            sendCmdToCan(data,data.length);

        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_clear_PAGE2))) {
            m0x82Date07=item0x82Date07.getItemIndex();
            m0x82Date06=item0x82Date06.getItemIndex();
            m0x82Date03=item0x82Date03.getItemIndex();

            byte[] dataTemp = new byte[4];
            dataTemp[0] = (byte) (m0x82Date07 << 7);
            dataTemp[1] = (byte) (m0x82Date06 << 6);
            dataTemp[2] = (byte) (which << 5);
            dataTemp[3] = (byte) (m0x82Date03 << 0);

            data[5] = (byte) (dataTemp[0] | dataTemp[1] | dataTemp[2] | dataTemp[3]);
            sendCmdToCan(data,data.length);
        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_current_display_page))) {
            m0x82Date07=item0x82Date07.getItemIndex();
            m0x82Date06=item0x82Date06.getItemIndex();
            m0x82Date05=item0x82Date05.getItemIndex();

            byte[] dataTemp = new byte[4];
            dataTemp[0] = (byte) (m0x82Date07 << 7);
            dataTemp[1] = (byte) (m0x82Date06 << 6);
            dataTemp[2] = (byte) (m0x82Date05 << 5);
            dataTemp[3] = (byte) (which << 0);

            data[5] = (byte) (dataTemp[0] | dataTemp[1] | dataTemp[2] | dataTemp[3]);
            sendCmdToCan(data,data.length);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);

    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);

    }

    private void ReadOutsideTempInfo(byte[] pData, int size) {
        int isFlag0 = (short) Util.getData(pData[2],0,6);

        int mEnvirmentTempeture = (short) Util.getData(pData[2],0,6);
        if (mEnvirmentTempeture==0x00) {
            mCanbusData.outdoortemp="--";
        }else{
            float ftemp = 0;
            if(isFlag0 ==0){
                ftemp = mEnvirmentTempeture;
            }else{
                ftemp = 0-mEnvirmentTempeture;
            }
            mCanbusData.outdoortemp = String.valueOf(ftemp) + mServiceContext.getString(R.string.Centigrade);
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[0]);
    }

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ArrayList<ICarInfoItem> myCarInfoList =null;

    ICarInfoItem item_0x38Date002= new CarInfoItem(); //驾驶座安全带
    ICarInfoItem item_0x38Date000= new CarInfoItem(); //副驾驶安全带
    ICarInfoItem item_0x38Date105= new CarInfoItem(); //燃油低告警

    ICarInfoItem item_0x33Date0= new CarInfoItem(); //百公里油耗
    ICarInfoItem item_0x33Date2= new CarInfoItem(); //可行使里程
    ICarInfoItem item_0x33Date4= new CarInfoItem(); //目的地里程
    ICarInfoItem item_0x33Date6= new CarInfoItem(); //启停功能计时

    ICarInfoItem item_0x3eDate0 = new CarInfoItem(); //雷达声音切换

    ICarInfoItem item_0x44Date0 = new CarInfoItem(); //经济模式

    ICarInfoItem item_0xeaDate047 = new CarInfoItem(); //ACC 模式
    ICarInfoItem item_0xeaDate003 = new CarInfoItem(); //ACC 状态
    ICarInfoItem item_0xeaDate100 = new CarInfoItem(); //延迟时间

    private void readCarInfo(byte[] pData, int size) {
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }
        myCarInfoList.clear();
        if(pData[0] == 0x33){
            int m0x33Date0 = Util.get2byteToInt(pData[2],pData[3]) / 10;
            int m0x33Date2 = Util.get2byteToInt(pData[4],pData[5]);
            int m0x33Date4 = Util.get2byteToInt(pData[6],pData[7]);

            int mhour = Util.get1byteToShort(pData[8]);
            int mMinutes = Util.get1byteToShort(pData[9]);
            int mSeconds = Util.get1byteToShort(pData[10]);

            String S0x33Date0 = m0x33Date0+"L/100";
            String S0x33Date2 = m0x33Date2+"KM";
            String S0x33Date4 = m0x33Date4+"KM";
            String S0x33Date6 = "";
            if(mhour<1){
                S0x33Date6 = mMinutes+getStr(R.string.hw_time_unit_min)+mSeconds+getStr(R.string.hw_time_unit_sec);
            }else{
                S0x33Date6 = mhour+getStr(R.string.hw_time_unit_hour)+mMinutes+getStr(R.string.hw_time_unit_min)+mSeconds+getStr(R.string.hw_time_unit_sec);
            }

            setICarInfoItem(item_0x33Date0,getStr(R.string.fuel_per_100km),S0x33Date0);
            setICarInfoItem(item_0x33Date2,getStr(R.string.endurance_mileage),S0x33Date2);
            setICarInfoItem(item_0x33Date4,getStr(R.string.str_destination_mileage),S0x33Date4);
            setICarInfoItem(item_0x33Date6,getStr(R.string.Peugeot_StarStopFun),S0x33Date6);
        }else if(pData[0] == 0x34){
            int m0x33Date0 = Util.get2byteToInt(pData[2],pData[3]) / 10;
            int m0x33Date2 = Util.get2byteToInt(pData[4],pData[5]);
            int m0x33Date4 = Util.get2byteToInt(pData[6],pData[7]);

            String S0x33Date0 = m0x33Date0+"L/100";
            String S0x33Date2 = m0x33Date2+"KM/H";
            String S0x33Date4 = m0x33Date4+"KM";

            setICarInfoItem(item_0x33Date0,getStr(R.string.fuel_per_100km),S0x33Date0);
            setICarInfoItem(item_0x33Date2,getStr(R.string.velocity),S0x33Date2);
            setICarInfoItem(item_0x33Date4,getStr(R.string.hw_bk_sum_mile),S0x33Date4);

        }else if(pData[0] == 0x35){
            int m0x33Date0 = Util.get2byteToInt(pData[2],pData[3]) / 10;
            int m0x33Date2 = Util.get2byteToInt(pData[4],pData[5]);
            int m0x33Date4 = Util.get2byteToInt(pData[6],pData[7]);

            String S0x33Date0 = m0x33Date0+"L/100";
            String S0x33Date2 = m0x33Date2+"KM/H";
            String S0x33Date4 = m0x33Date4+"KM";

            setICarInfoItem(item_0x33Date0,getStr(R.string.fuel_per_100km),S0x33Date0);
            setICarInfoItem(item_0x33Date2,getStr(R.string.velocity),S0x33Date2);
            setICarInfoItem(item_0x33Date4,getStr(R.string.hw_bk_sum_mile),S0x33Date4);

        }else if(pData[0] == 0x38){
            int mDate002 = Util.getData(pData[2],2);
            int mDate000 = Util.getData(pData[2],0);
            int mDate105 = Util.getData(pData[3],5);


            String sDate000 = getResult(mDate000,0,getStr(R.string.belt_no),getStr(R.string.belt_ok));
            String sDate002 = getResult(mDate002,0,getStr(R.string.belt_no),getStr(R.string.belt_ok));
            String sDate005 = getResult(mDate105,0,getStr(R.string.hwt_low),getStr(R.string.byd_nomal));

            setICarInfoItem(item_0x38Date002,getStr(R.string.raise_left_belt),sDate002);
            setICarInfoItem(item_0x38Date000,getStr(R.string.raise_right_belt),sDate000);
            setICarInfoItem(item_0x38Date105,getStr(R.string.bnr_low_fuel_warning),sDate005);
        }else if(pData[0] == 0x3e){
            int mDate00 = Util.getData(pData[2],7);
            String sDate000 = getResult(mDate00,0,getStr(R.string.bnr_radar_mute),getStr(R.string.bnr_radar_volume));
            setICarInfoItem(item_0x3eDate0,getStr(R.string.bnr_radar_volume_change),sDate000);
        }else if(pData[0] == 0x44){
            int mDate0x4400 = Util.get1byteToShort(pData[2]);
            String sDate0x4400 = getResult(mDate0x4400,0,getStr(R.string.HDF1_Cancel),getStr(R.string.mode_1));
            setICarInfoItem(item_0x44Date0,getStr(R.string.str_economic_model_tips),sDate0x4400);
        }else if(pData[0] == (byte)0xea){

            int mDate0047 = Util.getData(pData[2],4,7);
            int mDate0003 = Util.getData(pData[2],0,3);
            int mDate0100 = Util.get1byteToShort(pData[3]);
            String sDate0047 = getResult(mDate0047,0,getStr(R.string.bnr_work_mode_acc),getStr(R.string.bnr_work_mode_can));
            String sDate0003 = getResult(mDate0003,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sDate0100 =mDate0100+getStr(R.string.hw_time_unit_sec);
            setICarInfoItem(item_0xeaDate047,getStr(R.string.bnr_work_mode),sDate0047);
            setICarInfoItem(item_0xeaDate003,getStr(R.string.GolfstartStop1D),sDate0003);
            setICarInfoItem(item_0xeaDate100,getStr(R.string.str_delay_time),sDate0100);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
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

    private ImageButton imgv = null;
    private Button imgvedio = null;
    private LinearLayout layout_360_ctrl = null;
    private RelativeLayout rav4_prado_avm = null;
    private Button btn_left_bottom = null;
    private Button btn_mid_bottom = null;
    private Button btn_right_bottom = null;
    private Button btn_left_top = null;
    private Button btn_mid_top = null;
    private Button btn_right_top = null;

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.crtl_360_left:
                    sendStringCmd("c90109");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("c9010a");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("c90108");
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("c90107");
                    break;
                    //全景
                case R.id.crtl_360_state:
                    sendStringCmd("c9010b");
                    break;
                    //全屏前视
                case R.id.quanjing_standard:
                    sendStringCmd("c9010c");
                    break;
                    //全屏后视
                case R.id.quanjing_180view:
                    sendStringCmd("c9010d");
                    break;
                case R.id.quanjing_largerview:
                    if(videoMode == 1){
                        sendStringCmd("c90101");
                    }else if(videoMode == 2){
                        sendStringCmd("c90102");
                    }else if(videoMode == 3){
                        sendStringCmd("c90103");
                    }else if(videoMode == 4){
                        sendStringCmd("c90104");
                    }else if(videoMode == 5){
                        sendStringCmd("c90105");
                    }else if(videoMode == 6){
                        sendStringCmd("c90106");
                    }
                    videoMode = videoMode+1;
                    if(videoMode >6){
                        videoMode = 1;
                    }
                    refresh360View();
                    break;

                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    sendStringCmd("c9010f");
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
    public RadioData getRadioData() {
        return mRadioData;

    }

    private void initRadio() {
        mRadioData = new RadioData();
        //频点显示
        mRadioData.setItem_tv_freq(new RadioItem());
        mRadioData.getItem_tv_freq().setVisible(true);
        //波段显示
        mRadioData.setItem_tv_type(new RadioItem());
        mRadioData.getItem_tv_type().setVisible(true);
        //单位显示
        mRadioData.setItem_tv_unit(new RadioItem());
        mRadioData.getItem_tv_unit().setVisible(true);
        //预存台 设置6个并显示
        mRadioData.setNum_preset(6);
        ArrayList<I_Radio_Item> list_pre_item = new ArrayList<I_Radio_Item>();
        for (int index = 0; index < mRadioData.getNum_preset(); index++) {
            I_Radio_Item item = new RadioItem();
            item.setVisible(true);
            list_pre_item.add(item);
        }
        mRadioData.setList_preset_item(list_pre_item);
        //临时文本显示
        mRadioData.setItem_tv_temp(new RadioItem());
        mRadioData.getItem_tv_temp().setVisible(true);
        //搜台图标
        mRadioData.setItem_status_scan(new RadioItem());
        mRadioData.getItem_status_scan().setVisible(false);
        //立体声图标
        mRadioData.setItem_status_stereo(new RadioItem());
        mRadioData.getItem_status_stereo().setVisible(false);
        //PS图标
        mRadioData.setItem_status_ps(new RadioItem());
        mRadioData.getItem_status_ps().setVisible(false);

        mRadioData.setItem_scan(new RadioItem());
        mRadioData.getItem_scan().setVisible(false);

        mRadioData.setItem_save(new RadioItem());
        mRadioData.getItem_save().setVisible(false);

        mRadioData.setItem_loc(new RadioItem());
        mRadioData.getItem_loc().setVisible(false);

        mRadioData.setItem_type(new RadioItem());
        mRadioData.getItem_type().setVisible(false);

        mRadioData.setItem_radio_seek_up(new RadioItem());
        mRadioData.getItem_radio_seek_up().setVisible(false);

        mRadioData.setItem_radio_seek_down(new RadioItem());
        mRadioData.getItem_radio_seek_down().setVisible(false);
    }

    private void readRadioInfo(byte[] pData) {
        switch (pData[3] ) {
            case 0x01:
                mRadioData.getItem_tv_type().setText("FM1");
                break;
            case 0x02:
                mRadioData.getItem_tv_type().setText("FM2");
                break;
            case 0x03:
                mRadioData.getItem_tv_type().setText("FM3 ATS");
                break;
            case 0x04:
                mRadioData.getItem_tv_type().setText("AM");
                break;
        }
        int value = Util.get2byteToInt(pData[4], pData[5]);
        if ((pData[3] & 0xFF) <= 3) {//FM
            mRadioData.getItem_tv_freq().setText("" + value);
            mRadioData.getItem_tv_unit().setText("MHz");
        } else {//AM
            mRadioData.getItem_tv_freq().setText("" + value);
            mRadioData.getItem_tv_unit().setText("KHz");
        }

        int mLock = Util.getData(pData[6],2);
        int mZone = Util.getData(pData[6],1);
        int mText = Util.getData(pData[6],0);
        String strText = "";
        if(mLock ==1){
            strText = strText+getStr(R.string.str_radio_lock)+": "+strText+getStr(R.string.Peugeot_Enable)+"\n";
        }else{
            strText = strText+getStr(R.string.str_radio_lock)+": "+strText+getStr(R.string.Peugeot_Disable)+"\n";
        }

        if(mZone ==1){
            strText = strText+getStr(R.string.str_regional_patterns)+": "+strText+getStr(R.string.Peugeot_Enable)+"\n";
        }else{
            strText = strText+getStr(R.string.str_regional_patterns)+": "+strText+getStr(R.string.Peugeot_Disable)+"\n";
        }

        if(mText ==1){
            strText = strText+getStr(R.string.str_text_display)+": "+strText+getStr(R.string.Peugeot_Enable)+"\n";
        }else{
            strText = strText+getStr(R.string.str_text_display)+": "+strText+getStr(R.string.Peugeot_Disable)+"\n";
        }

        mRadioData.getItem_tv_temp().setText(strText);

        mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
        NotifyUI(mCanbusData, 0);
    }

    private void readTextInfo(byte[] pData) {
        String textInfo = getStringASCII(pData, 2,8);
        mRadioData.getItem_tv_temp().setText(textInfo);

        mCanbusData.setRefreshType(CanBaseData.CanRefreshRadio);
        NotifyUI(mCanbusData, 0);
    }

    private String getStringASCII(byte[] pData, int indexBegin, int length){
        String s = "";
        byte[] data = new byte[length];
        for(int i=0; i< length; i++){
            data[i] = pData[indexBegin+i];
        }
        try{
            s = new String(data,"ISO-8859-1");
        }catch (Exception e){
            e.printStackTrace();
        }
        return s;
    }

    private void writePresetValue(int position, int value) {
        item_temp = mRadioData.getList_preset_item().get(position - 1);
        item_temp.setText(value + "");
        item_temp.setChecked(false);
        item_temp.setBackground(R.drawable.radio_preset_n);
    }

    //原车CD相关
    private CD_Data mCD_data;
    private int mUsbOffOn = 0;
    private int mPlayMode = 0;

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
        mCD_data.getItem_btn_play().setVisible(false);
        mCD_data.getItem_btn_play().setText("PLAY/PAUSE");
        mCD_data.setItem_btn_pause(new CD_Item());
        mCD_data.getItem_btn_pause().setVisible(false);
        mCD_data.getItem_btn_pause().setText("SCAN");
        mCD_data.setItem_btn_next(new CD_Item());
        mCD_data.getItem_btn_next().setVisible(false);
        mCD_data.getItem_btn_next().setText(">");
        mCD_data.setItem_btn_pre(new CD_Item());
        mCD_data.getItem_btn_pre().setVisible(false);
        mCD_data.getItem_btn_pre().setText("<");
        mCD_data.setItem_btn_seek_down(new CD_Item());
        mCD_data.getItem_btn_seek_down().setVisible(false);
        mCD_data.getItem_btn_seek_down().setText("/>");
        mCD_data.setItem_btn_seek_up(new CD_Item());
        mCD_data.getItem_btn_seek_up().setVisible(false);
        mCD_data.getItem_btn_seek_up().setText("/<");

        mCD_data.setItem_btn_repeat(new CD_Item());
        mCD_data.getItem_btn_repeat().setVisible(true);
        mCD_data.getItem_btn_repeat().setText(getStr(R.string.repeat_play));
        mCD_data.setItem_btn_random(new CD_Item());
        mCD_data.getItem_btn_random().setVisible(true);
        mCD_data.getItem_btn_random().setText(getStr(R.string.str_car_cd_random_play));
        mCD_data.setItem_btn_temp_one(new CD_Item());
        mCD_data.getItem_btn_temp_one().setVisible(true);
        mCD_data.getItem_btn_temp_one().setText(getStr(R.string.str_car_cd_scan_play));
        mCD_data.setItem_btn_temp_two(new CD_Item());
        mCD_data.getItem_btn_temp_two().setVisible(false);
        mCD_data.getItem_btn_temp_two().setText(getStr(R.string.off_repeat_function));

        mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
        mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
        mCD_data.getItem_btn_temp_one().setBackground(R.drawable.radio_preset_n);
    }

    private void readCdInfo(byte[] pData){
        String discState = "";
        int number = 0;
        switch(pData[2]&0xff) {
            case 0x02:
                discState = getStr(R.string.str_single_disc);
                break;
            case 0x03:
                discState = getStr(R.string.str_more_dish);
                number = Util.get1byteToShort(pData[3]);
                break;
        }
        int currentTrack = Util.get1byteToShort(pData[4]);
        int allTrack = Util.get1byteToShort(pData[5]);

        int mMinutes = Util.get1byteToShort(pData[6]);
        int mSecond = Util.get1byteToShort(pData[7]);

        mCD_data.getItem_status().setText(discState);
        mCD_data.getItem_tv_id3_index_msg().setText(getStr(R.string.current_total_track)
                + currentTrack+"/allTrack");

        String curHour = "0";
        String curMin = mMinutes+"";
        String curSec = mSecond+"";

        mCD_data.getItem_tv_current_time().setText(curHour+":"+curMin+":"+curSec);

        if((pData[2]&0xff) == 0x03){
            //播放指示
            int playRepeat = Util.getData(pData[8],2);
            int playFloder = Util.getData(pData[8],1);
            int playRandom = Util.getData(pData[8],0);

            if (playRepeat == 1) {
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
            } else {
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
            }
            if (playFloder == 1) {
                mCD_data.getItem_btn_temp_one().setBackground(R.drawable.radio_preset_p);
            } else {
                mCD_data.getItem_btn_temp_one().setBackground(R.drawable.radio_preset_n);
            }
            if (playRandom == 1) {
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
            } else {
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
            }
        }

        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData,0);
    }

    private String getBCD(int data){
        if(data>=0 && data<=9){
            return ""+data;
        }else{
            return " ";
        }
    }


    private void ReadEqInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mEqDataInfo.m_bBass = (byte) Util.get1byteToShort(pData[2]);
        mEqDataInfo.m_bTre = (byte) Util.get1byteToShort(pData[3]);
        mEqDataInfo.m_bCurrVol = (byte) Util.getData(pData[7],0,3);
        mEqDataInfo.m_bBal = (byte) Util.get1byteToShort(pData[4]);
        mEqDataInfo.m_bFad = (byte) Util.get1byteToShort(pData[5]);
        mEqDataInfo.m_bMute = (byte) Util.getData(pData[7],4);
        int sound = mEqDataInfo.m_bSpeedOfLinkage = pData[6];
        if(sound == 0){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_gm_no;
        }else if(sound == 1){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.eq_jazz_blue;
        }else if(sound == 2){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.eq_pop_rock;
        }else if(sound == 3){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.str_key_speech;
        }else if(sound == 4){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.str_electronic_music;
        }else if(sound == 5){
            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.classical1;
        }

        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[1]);

    }

    private int getEQSting(byte index) {
        int Rid = R.string.space;
        switch (index) {
            case 0:
                Rid = R.string.close;
                break;
            case 1:
                Rid = R.string.eq_pop_rock;
                break;
            case 2:
                Rid = R.string.popular;
                break;
            case 3:
                Rid = R.string.classical1;
                break;
            case 4:
                Rid = R.string.dialogue;
                break;
            default:
                break;
        }
        return Rid;
    }

    private UIEQDataInfo mEqDataInfo = null;
    @Override
    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    private void initEqData(){
        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 7;
            mEqDataInfo.m_bMedCurrVol = 4;
            mEqDataInfo.m_bMaxTre = 18;
            mEqDataInfo.m_bMaxBass = 18;
            mEqDataInfo.m_bMinBass = 0;
            mEqDataInfo.m_bMinTre = 0;
            mEqDataInfo.m_bMaxBalance = 19;
            mEqDataInfo.m_bBass = 9;
            mEqDataInfo.m_bTre = 9;
            mEqDataInfo.m_bBal = 9;
            mEqDataInfo.m_bFad = 9;

            mEqDataInfo.m_bHaveMid = false;
            mEqDataInfo.m_bHaveMute = true;
            mEqDataInfo.m_bSubwooferInsteadVol = false;
            mEqDataInfo.m_bHaveReset = false;
            mEqDataInfo.m_bHaveResetAll = false;
            mEqDataInfo.m_bHaveSurroundSound = false;

            mEqDataInfo.title_Mute = getStr(R.string.loudness);
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.title_SpeedOfLinkgae =R.string.str_key_eq;//音效
            mEqDataInfo.m_bSpeedOfLinkage = 0;
        }
    }
}
