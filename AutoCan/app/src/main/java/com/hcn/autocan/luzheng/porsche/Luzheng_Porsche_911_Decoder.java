package com.hcn.autocan.luzheng.porsche;

import static android.carsource.McuConstant.K_ENTER;
import static android.carsource.McuConstant.K_MUTE;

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
import com.hcn.autocan.raise.Toyota.Decoder_Raise_Toyota;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.LogUtil;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

/*
 * Created by huangkanghau
 * Date: 2021/11/05
 * Description:兼容 Cayenne /Panamera/911/Boxster (2011-2017) 机型
 *
 * 1、 DVD_MSG_SRC 中的disc 不做进去
 * 2、DVD_MSG_PANEL_KEY 0xA8 不做
 */
public class Luzheng_Porsche_911_Decoder extends CanDataBaseDecorder {

    private static final String TAG = "Luzheng_Bmw_Decoder";
    Luzheng_Porsche_Data mCanbusData = null;
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    int mHaveRightVedio = 0;
    int videoMode = 1;

    int[][] MenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            { R.drawable.can_info, R.string.main_carinfo },
            { R.drawable.can_panorama, R.string.raz_chAn_cam },
    };

    @Override
    public int[][] getMainMenuItemData() {

        LogUtil.i(TAG, "getMainMenuItemData cartype" + CanApp.getCanBusType());
        return MenuItemData;

    }

    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }else if(imageID == R.drawable.can_panorama) {
            handle360Video(true);
            sendStringCmd("c9010e");
        }else if(imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
    }

    public Luzheng_Porsche_911_Decoder(Context mContext) {
        super(mContext);
        // TODO Auto-generated constructor stub
        mCanbusData = new Luzheng_Porsche_Data();

        //行车雷达
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        //倒车雷达
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        initSetting();

        mRadarOnClick = new Luzheng_Porsche_911_Decoder.ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            //
            @Override
            public void OnTouch(View v, MotionEvent event) {
                byte[] data = new byte[7];
                data[0] = (byte) 0xa7;
                data[1] = 0x05;
                int mX = (int) (event.getX() / Util.getResolutionX() * 800);
                int mY = (int) (event.getY() / Util.getResolutionY() * 480);
                data[3] = (byte) (mX >> 8);
                data[4] = (byte) (mX & 0xff);
                data[5] = (byte) (mY >> 8);
                data[6] = (byte) (mY & 0xff);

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
            case 0x02:
                readPanelInfo(pData, size);
                break;
            case 0x04:
                ReadRearRadarInfo(pData, size);
                break;
            case 0x05:
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x06:
                ReadDoorInfo(pData, size);
                break;
            case 0x0A:
            	readAngleInfo(pData);
                break;
            case 0x34:
                readTripInfo(pData,size);
                break;
            case 0x35:
                readCarInfo(pData, size);
                break;
            case 0x38:
                ReadSettingInfo(pData, size);
                break;
            case (byte) 0x41:
                Read360Info(pData, size);
                break;
            case 0x7f:
                ReadVersionInfo(pData, size);
                break;
            default:
                break;
        }
        return false;
    }

    ICarInfoItem itemTripTime = new CarInfoItem();
    ICarInfoItem itemTripDistance = new CarInfoItem();
    ICarInfoItem itemTripOil = new CarInfoItem();
    ICarInfoItem itemTripSpeed = new CarInfoItem();

    ICarInfoItem itemTime = new CarInfoItem();
    ICarInfoItem itemDistance = new CarInfoItem();
    ICarInfoItem itemSpeed = new CarInfoItem();
    ICarInfoItem itemOil = new CarInfoItem();

    private void readTripInfo(byte[] pData, int size){
        if( (pData[2] & 0xff) == 0x00 ){
            itemTripTime.setTitle(getStr(R.string.str_trip_computer_info) + "-" + getStr(R.string.TravelTime));
            if( Util.get2byteToInt(pData[3],pData[4]) == 0xffff
            || (pData[5] & 0xff) == 0xff){
                itemTripTime.setValue("--");
            }else {
                itemTripTime.setValue(Util.getData(pData[3],pData[4]) + ":" + String.format("%02d", (pData[5] & 0xff)));
            }
            if (!myCarInfoList.contains(itemTripTime)) {
                myCarInfoList.add(itemTripTime);
            }

            itemTripDistance.setTitle(getStr(R.string.str_trip_computer_info) + "-" + getStr(R.string.mileage));
            if( Util.get3byteToInt(pData[6],pData[7],pData[8]) == 0xffffff){
                itemTripDistance.setValue("--");
            }else {
                itemTripDistance.setValue( Util.get3byteToInt(pData[6],pData[7],pData[8]) + " km");
            }
            if (!myCarInfoList.contains(itemTripDistance)) {
                myCarInfoList.add(itemTripDistance);
            }

            itemTripOil.setTitle(getStr(R.string.str_trip_computer_info) + "-" + getStr(R.string.mileage));
            if( Util.get2byteToInt(pData[9],pData[10]) == 0xffff){
                itemTripOil.setValue("--");
            }else {
                itemTripOil.setValue( String.format("%.1f",Util.get2byteToInt(pData[9],pData[10]) * 0.1f ));
            }
            if (!myCarInfoList.contains(itemTripOil)) {
                myCarInfoList.add(itemTripOil);
            }

            itemTripSpeed.setTitle(getStr(R.string.str_trip_computer_info) + "-" + getStr(R.string.mileage));
            if( Util.get2byteToInt(pData[11],pData[12]) == 0xffff){
                itemTripSpeed.setValue("--");
            }else {
                itemTripSpeed.setValue( String.format("%.1f",Util.get2byteToInt(pData[11],pData[12]) * 0.1f ) + " km/h");
            }
            if (!myCarInfoList.contains(itemTripSpeed)) {
                myCarInfoList.add(itemTripSpeed);
            }
        }else {
            itemTime.setTitle(getStr(R.string.str_journey) + "-" + getStr(R.string.TravelTime));
            if( Util.get2byteToInt(pData[3],pData[4]) == 0xffff
                    || (pData[5] & 0xff) == 0xff){
                itemTime.setValue("--");
            }else {
                itemTime.setValue(Util.getData(pData[3],pData[4]) + ":" + String.format("%02d", (pData[5] & 0xff)));
            }
            if (!myCarInfoList.contains(itemTime)) {
                myCarInfoList.add(itemTime);
            }

            itemDistance.setTitle(getStr(R.string.str_journey) + "-" + getStr(R.string.mileage));
            if( Util.get3byteToInt(pData[6],pData[7],pData[8]) == 0xffffff){
                itemDistance.setValue("--");
            }else {
                itemDistance.setValue( Util.get3byteToInt(pData[6],pData[7],pData[8]) + " km");
            }
            if (!myCarInfoList.contains(itemDistance)) {
                myCarInfoList.add(itemDistance);
            }

            itemSpeed.setTitle(getStr(R.string.str_journey) + "-" + getStr(R.string.mileage));
            if( Util.get2byteToInt(pData[9],pData[10]) == 0xffff){
                itemSpeed.setValue("--");
            }else {
                itemSpeed.setValue( String.format("%.1f",Util.get2byteToInt(pData[9],pData[10]) * 0.1f ));
            }
            if (!myCarInfoList.contains(itemSpeed)) {
                myCarInfoList.add(itemSpeed);
            }

            itemOil.setTitle(getStr(R.string.str_journey) + "-" + getStr(R.string.mileage));
            if( Util.get2byteToInt(pData[11],pData[12]) == 0xffff){
                itemOil.setValue("--");
            }else {
                itemOil.setValue( String.format("%.1f",Util.get2byteToInt(pData[11],pData[12]) * 0.1f ) + " km/h");
            }
            if (!myCarInfoList.contains(itemOil)) {
                myCarInfoList.add(itemOil);
            }
        }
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

        mRadarVedioView.mRearLeft = GetRadarLevel_4(Util.byteToInt(pData[2]));
        mRadarView.mRearLeft = GetRadarLevel_4(Util.byteToInt(pData[2]));
        mRadarVedioView.mRearMidLeft = GetRadarLevel_4(Util.byteToInt(pData[3]));
        mRadarView.mRearMidLeft = GetRadarLevel_4(Util.byteToInt(pData[3]));
        mRadarVedioView.mRearMidRight = GetRadarLevel_4(Util.byteToInt(pData[4]));
        mRadarView.mRearMidRight = GetRadarLevel_4(Util.byteToInt(pData[4]));

        mRadarVedioView.mRearRight = GetRadarLevel_4(Util.byteToInt(pData[5]));
        mRadarView.mRearRight = GetRadarLevel_4(Util.byteToInt(pData[5]));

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

        mRadarVedioView.mFrontLeft = GetRadarLevel_4(Util.byteToInt(pData[2]));
        mRadarView.mFrontLeft = GetRadarLevel_4(Util.byteToInt(pData[2]));
        mRadarVedioView.mFrontMidLeft = GetRadarLevel_4(Util.byteToInt(pData[3]));
        mRadarView.mFrontMidLeft = GetRadarLevel_4(Util.byteToInt(pData[3]));
        mRadarVedioView.mFrontMidRight = GetRadarLevel_4(Util.byteToInt(pData[4]));
        mRadarView.mFrontMidRight = GetRadarLevel_4(Util.byteToInt(pData[4]));

        mRadarVedioView.mFrontRight = GetRadarLevel_4(Util.byteToInt(pData[5]));
        mRadarView.mFrontRight = GetRadarLevel_4(Util.byteToInt(pData[5]));

        if (mbackCarStatus == START) {
            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
    }

    private int GetRadarLevel_4(int data) {
        int level = 0;
        if (data == 0xff) {
            return 8;
        } else if (data == 1) {
            level = 6;
        } else if (data == 2) {
            level = 4;
        }else if (data == 3) {
            level = 2;
        } else if (data == 4) {
            level = 1;
        } else {
            level = 8;
        }
        return level;
    }

    //车门数据有变化才刷新
    private int old_door_data;
    private void ReadDoorInfo(byte[] pData, int size) {

        Log.d(TAG, "ReadDoorInfo: ");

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
            if (old_door_data != Util.getData(pData[2], 2, 7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(pData[2], 2, 7);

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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07://BT
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x08://PICK_UP 接听
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x09://HANG_UP 挂断
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
                break;
            case 0x0D:
                 mCurrentSWCKeyCode = K_ENTER;;
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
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
    private void readAngleInfo(byte[] pData){
        int direction = 0;
        int value = Util.getData(pData[2],0);
        int eps = Util.get2byteToInt(pData[4], pData[3]);
        Log.i("hkh", "readAngleInfo eps："+eps);
        if(value==1) {//负数为右
            direction=1;
            eps= (eps * 54)/480;
        }else {
            direction=-1;
            eps= (eps * 54)/480;
        }
        if(eps > 54)
            eps=54;
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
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


    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    public void ConnectCanBox(boolean connect) {
        if (connect) {
            // 请求数据
            RequestData();
        } else {

        }
    }

    @Override
    public void RequestData() {
        sendStringCmd("810101");
        byte[] pData = new byte[3];
        pData[0] = (byte) 0xFF;
        pData[1] = 0x01;
        pData[2] = 0x0A;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x35;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x7F;
        sendCmdToCan(pData, pData.length);

        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Luzheng_PORSCHE_Universal){
            sendStringCmd("C6021300");
        }else {
            sendStringCmd("C6021301");
        }
    }

    public void ModeChangCallBack(int arg0, String arg1) {

        mCurSource = arg0;
        byte[] pData = new byte[15];
        switch (arg0) {
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                sendMediaInfo();
                return;
            case AppMode.AUX:
                pData[0] = (byte) 0xC0;
                pData[1] = (byte) 0x05;
                pData[2] = 0x07;
                pData[3] = 0x00;
                pData[4] = 0x00;
                pData[5] = 0x00;
                pData[6] = 0x00;
                sendCmdToCan(pData, pData.length);
                return;

            case AppMode.BTA2DP:
                //sendA2dpInfo();
                return;
            case POWER_OFF:
                pData[0] = (byte) 0xC0;
                pData[1] = (byte) 0x05;
                pData[2] = 0x00;
                pData[3] = 0x00;
                pData[4] = 0x00;
                pData[5] = 0x00;
                pData[6] = 0x00;
                sendCmdToCan(pData, pData.length);
                return;
            default:
                pData[0] = (byte) 0xC0;
                pData[1] = (byte) 0x05;
                pData[2] = 0x0c;
                pData[3] = 0x00;
                pData[4] = 0x00;
                pData[5] = 0x00;
                pData[6] = 0x00;
                sendCmdToCan(pData, pData.length);
                break;

        }
    }

    private int mCurSource = 0;

    @Override
    public boolean RadioInfo() {
        // // TODO Auto-generated method stub

        byte[] pData = new byte[7];
        if (RadioInfoData.RadioInfo_band == 0) {// FM1
            pData[3] = 0x01;

        } else if (RadioInfoData.RadioInfo_band == 1) {// FM2
            pData[3] = 0x02;

        } else if (RadioInfoData.RadioInfo_band == 2) {// FM3
            pData[3] = 0x00;

        } else if (RadioInfoData.RadioInfo_band == 3) {// AM1
            pData[3] = 0x10;

        }
        int fFreq = RadioInfoData.RadioInfo_Freq / 100;
        pData[0] = (byte) 0xC0;
        pData[1] = (byte) 0x05;
        pData[2] = 0x01;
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
        // // TODO Auto-generated method stub
        // SendData(canBusMediaInfo, 0, 0);
        mTotleIndex = mTotleIndex;
        mUSBCurrentIndex=mCurrentIndex;
        sendMediaInfo();
    }

    private void sendMediaInfo() {

        Log.i("hkh","mCurrentIndex :"+mUSBCurrentIndex);
        byte[] sendData = new byte[7];

        sendData[0] = (byte) 0xC0;
        sendData[1] = (byte) 0x05;
        sendData[2] = 0x08;
        sendData[3] = (byte) mUSBCurrentIndex;
        sendData[4] = 0;
        sendData[5] = 0;
        sendData[6] = 0;

        if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
            sendCmdToCan(sendData, sendData.length);
        }
    }

    ISettingItem item0xc600 = new SettingItem(); //exterior lights daytime light
    ISettingItem item0xc601 = new SettingItem(); //exterior lights fade out time
    ISettingItem item0xc602 = new SettingItem(); //interior lights fade out time
    ISettingItem item0xc603 = new SettingItem(); //interior lights ambient light
    ISettingItem item0xc604 = new SettingItem(); //wiper rain sensor
    ISettingItem item0xc605 = new SettingItem(); //rear wiper
    ISettingItem item0xc606 = new SettingItem(); //reversing options
    ISettingItem item0xc607 = new SettingItem(); //door unlock
    ISettingItem item0xc608 = new SettingItem(); //door lock
    ISettingItem item0xc609 = new SettingItem(); //air conditioning vent.panel
    ISettingItem item0xc60A = new SettingItem(); //comfort entry
    ISettingItem item0xc60B = new SettingItem(); //air conditioning auto air circ
    ISettingItem item0xc610 = new SettingItem(); //Campass
    ISettingItem item0xc611 = new SettingItem(); //air conditioning climate style
    ISettingItem item0xc612 = new SettingItem();
    ISettingItem item0xc60D = new SettingItem();
    ArrayList<ISettingItem> settingList_one=new ArrayList<ISettingItem>();
    IMenuItem menuSetting_one =new MenuItem();

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    private void initSetting() {

        String[][] str_0xc600 = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "c6020000", "c6020001" } };
        String[][] str_0xc601 = { { "0" },
                { "" } };
        String[][] str_0xc602 = { { "0" },
                { "" } };
        String[][] str_0xc603 = { { "0" },
                { "" } };

        String[][] str_0xc604 = { { getStr(R.string.Auto), getStr(R.string.Manual) },
                { "c6020400", "c6020401" } };
        String[][] str_0xc605 = { { getStr(R.string.Auto), getStr(R.string.Manual) },
                { "c6020500", "83020501" } };
        String[][] str_0xc606 = { { getStr(R.string.str_lowering_mirror_off), getStr(R.string.str_lowering_mirror_on) },
                { "c6020600", "c6020601" } };
        String[][] str_0xc607 = { { getStr(R.string.kmrAutoDoorE), getStr(R.string.kmrAutoDoor) },
                { "c6020700", "c6020701" } };
        String[][] str_0xc608 = { { getStr(R.string.OFF), getStr(R.string.str_after_ignition_on) , getStr(R.string.bnr_jp_run_auto_lock)},
                { "c6020800", "c6020801" , "c6020802"} };
        String[][] str_0xc609 = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "c6020900", "c6020901" } };
        String[][] str_0xc60A = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "c6020a00", "c6020a01" } };
        String[][] str_0xc60B = { { getStr(R.string.OFF), getStr(R.string.ON) },
                { "c6020b00", "c6020b01" } };
        String[][] str_0xc610 = { { getStr(R.string.HDF1_INVALUE), "N","NE","E","SE","S","SW","SW","NW"},
                { "c6021000", "c6021001", "c6021002", "c6021003",
                "c6021004", "c6021005", "c6021006" , "c6021007", "c6021008"} };
        String[][] str_0xc611 = { { getStr(R.string.oudi_soft),getStr(R.string.rs_gl_tpms_normal),getStr(R.string.strong) },
                { "c6021100", "c6021101" , "c6021102"} };

        String[][] str_0xc612 = { { getStr(R.string.str_swc_type) + "1" , getStr(R.string.str_swc_type) + "2" },
                { "c6021200","c6021201"}};
        String[][] str_0xC60D = {{ getStr(R.string.str_clear_trip_data) , getStr(R.string.str_clear_trip)} ,
                { "c6020D00","c6020D01"}};


        setISettingItem(item0xc600,getStr(R.string.str_exterior_lights_daytime_light),str_0xc600,0,0,0,"");
        setISettingItem(item0xc601,getStr(R.string.str_exterior_lights_fade_out_time),str_0xc601,10,10,120,"S");
        setISettingItem(item0xc602,getStr(R.string.str_interior_lights_fade_out_time),str_0xc602,10,0,300,"S");
        setISettingItem(item0xc603,getStr(R.string.str_interior_lights_ambient_light),str_0xc603,10,0,100,"%");
        setISettingItem(item0xc604,getStr(R.string.str_wiper_rain_sensor),str_0xc604,0,0,0,"");
        setISettingItem(item0xc605,getStr(R.string.str_rear_wiper),str_0xc605,0,0,0,"");
        setISettingItem(item0xc606,getStr(R.string.str_reversing_options),str_0xc606,0,0,0,"");
        setISettingItem(item0xc607,getStr(R.string.str_door_unlock),str_0xc607,0,0,0,"");
        setISettingItem(item0xc608,getStr(R.string.str_door_lock),str_0xc608,0,0,0,"");
        setISettingItem(item0xc609,getStr(R.string.str_air_conditioning_vent_panel),str_0xc609,0,0,0,"");
        setISettingItem(item0xc60A,getStr(R.string.str_comfort_entry),str_0xc60A,0,0,0,"");
        setISettingItem(item0xc60B,getStr(R.string.str_air_conditioning_auto_air_circ),str_0xc60B,0,0,0,"");
        setISettingItem(item0xc610,getStr(R.string.str_campass),str_0xc610,0,0,0,"");
        setISettingItem(item0xc611,getStr(R.string.str_air_conditioning_climate_style),str_0xc611,0,0,0,"");
        setISettingItem(item0xc612,getStr(R.string.str_swc_type),str_0xc612,0,0,0,"");
        setISettingItem(item0xc60D,getStr(R.string.driving_information_reset),str_0xC60D,0,0,0,"");

        settingList_one.clear();
        settingList_one = addToSettingItem(settingList_one, item0xc600);
        settingList_one = addToSettingItem(settingList_one, item0xc601);
        settingList_one = addToSettingItem(settingList_one, item0xc602);
        settingList_one = addToSettingItem(settingList_one, item0xc603);
        settingList_one = addToSettingItem(settingList_one, item0xc604);
        settingList_one = addToSettingItem(settingList_one, item0xc605);
        settingList_one = addToSettingItem(settingList_one, item0xc606);
        settingList_one = addToSettingItem(settingList_one, item0xc607);
        settingList_one = addToSettingItem(settingList_one, item0xc608);
        settingList_one = addToSettingItem(settingList_one, item0xc609);
        settingList_one = addToSettingItem(settingList_one, item0xc60A);
        settingList_one = addToSettingItem(settingList_one, item0xc60B);
        settingList_one = addToSettingItem(settingList_one, item0xc610);
        settingList_one = addToSettingItem(settingList_one, item0xc611);
        settingList_one = addToSettingItem(settingList_one, item0xc612);
        settingList_one = addToSettingItem(settingList_one, item0xc60D);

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

        item0xc602.setItemIndex(Util.get1byteToShort(pData[2]) * 10);
        item0xc602.setShowValue((Util.get1byteToShort(pData[2]) * 10)+"s");
        item0xc603.setItemIndex(Util.getData(pData[3],4,7) * 10);
        item0xc603.setShowValue((Util.getData(pData[3],4,7) * 10)+"%");
        item0xc600.setItemIndex(Util.getData(pData[3],3));
        item0xc604.setItemIndex(Util.getData(pData[3],2));
        item0xc605.setItemIndex(Util.getData(pData[3],1));
        item0xc606.setItemIndex(Util.getData(pData[3],0));
        item0xc607.setItemIndex(Util.getData(pData[4],7));
        item0xc608.setItemIndex(Util.getData(pData[4],5,6));
        item0xc60A.setItemIndex(Util.getData(pData[4],4));
        item0xc609.setItemIndex(Util.getData(pData[4],3));
        item0xc60B.setItemIndex(Util.getData(pData[4],2));
        item0xc611.setItemIndex(Util.getData(pData[4],0,1));
        item0xc601.setItemIndex(Util.get1byteToShort(pData[5]) * 10);
        item0xc601.setShowValue((Util.get1byteToShort(pData[5]) * 10)+"s");

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_swc_type))) {
            iSettingItem.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);

        int currentValue_level = 0;
        byte cmdArr_level[] = new byte[4];
        cmdArr_level[0] = (byte) 0xc6;
        cmdArr_level[1] = (byte) 0x02;
        cmdArr_level[2] = (byte) 0x01;
        cmdArr_level[3] = (byte) 0x00;

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_exterior_lights_fade_out_time))) {
            currentValue_level = item0xc601.getItemIndex();
            if (currentValue_level > 10) {
                item0xc601.setItemIndex(currentValue_level - 10);
                cmdArr_level[3] = (byte)((currentValue_level - 10)/10);
                sendCmdToCan(cmdArr_level, cmdArr_level.length);
            }
            item0xc601.setShowValue("" + item0xc601.getItemIndex()+"s");
            cmdArr_level = null;
        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_interior_lights_fade_out_time))) {
            cmdArr_level[2] = (byte) 0x02;
            currentValue_level = item0xc602.getItemIndex();
            if (currentValue_level > 0) {
                item0xc602.setItemIndex(currentValue_level - 10);
                cmdArr_level[3] = (byte)((currentValue_level - 10)/10);
                sendCmdToCan(cmdArr_level, cmdArr_level.length);
            }
            item0xc602.setShowValue("" + item0xc602.getItemIndex()+"s");
            cmdArr_level = null;
        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_interior_lights_ambient_light))) {
            cmdArr_level[2] = (byte) 0x03;
            currentValue_level = item0xc603.getItemIndex();
            if (currentValue_level > 0) {
                item0xc603.setItemIndex(currentValue_level - 10);
                cmdArr_level[3] = (byte)((currentValue_level - 10)/10);
                sendCmdToCan(cmdArr_level, cmdArr_level.length);
            }
            item0xc603.setShowValue("" + item0xc603.getItemIndex()+"%");
            cmdArr_level = null;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);

        int currentValue_level = 0;
        byte cmdArr_level[] = new byte[4];
        cmdArr_level[0] = (byte) 0xc6;
        cmdArr_level[1] = (byte) 0x02;
        cmdArr_level[2] = (byte) 0x01;
        cmdArr_level[3] = (byte) 0x00;

        if (iSettingItem.getItemTitle().equals(getStr(R.string.str_exterior_lights_fade_out_time))) {
            currentValue_level = item0xc601.getItemIndex();
            if (currentValue_level < 120) {
                item0xc601.setItemIndex(currentValue_level + 10);
                cmdArr_level[3] = (byte) ((currentValue_level + 10)/10);
                sendCmdToCan(cmdArr_level, cmdArr_level.length);
            }
            item0xc601.setShowValue("" + item0xc601.getItemIndex()+"s");
            cmdArr_level = null;

        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_interior_lights_fade_out_time))) {
            cmdArr_level[2] = (byte) 0x02;
            currentValue_level = item0xc602.getItemIndex();
            if (currentValue_level < 300) {
                item0xc602.setItemIndex(currentValue_level + 10);
                cmdArr_level[3] = (byte) ((currentValue_level + 10) / 10);
                sendCmdToCan(cmdArr_level, cmdArr_level.length);
            }
            item0xc602.setShowValue("" + item0xc602.getItemIndex() + "s");
            cmdArr_level = null;
        }else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_interior_lights_ambient_light))) {
            cmdArr_level[2] = (byte) 0x03;
            currentValue_level = item0xc603.getItemIndex();
            if (currentValue_level < 100) {
                item0xc603.setItemIndex(currentValue_level + 10);
                cmdArr_level[3] = (byte) ((currentValue_level + 10) / 10);
                sendCmdToCan(cmdArr_level, cmdArr_level.length);
            }
            item0xc603.setShowValue("" + item0xc603.getItemIndex() + "%");
            cmdArr_level = null;
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    public ArrayList<ICarInfoItem> getCarInfoList()
    {
        return myCarInfoList;
    }

    ArrayList<ICarInfoItem> myCarInfoList =null;

    ICarInfoItem item_Oil= new CarInfoItem();
    ICarInfoItem item_ParkingRadar = new CarInfoItem();
    ICarInfoItem item_Park= new CarInfoItem();
    ICarInfoItem item_Reverse= new CarInfoItem();
    ICarInfoItem item_Ill= new CarInfoItem();
    ICarInfoItem item_Acc= new CarInfoItem();
    ICarInfoItem Item_Light= new CarInfoItem();

    ICarInfoItem item_0x35Date000= new CarInfoItem(); //前雾灯
    ICarInfoItem item_0x35Date001= new CarInfoItem(); //近光灯
    ICarInfoItem item_0x35Date002= new CarInfoItem(); //远光灯
    ICarInfoItem item_0x35Date003= new CarInfoItem(); //后雾灯
    ICarInfoItem item_0x35Date004= new CarInfoItem(); //左转向灯
    ICarInfoItem item_0x35Date005= new CarInfoItem(); //右转向灯
    ICarInfoItem item_0x35Date1= new CarInfoItem(); //瞬时车速
    ICarInfoItem item_0x35Date2= new CarInfoItem(); //可行驶里程
    ICarInfoItem item_0x35Date4= new CarInfoItem(); //发送机转速
    ICarInfoItem item_0x35Date6= new CarInfoItem(); //室外温度
    ICarInfoItem item_0x35Date7= new CarInfoItem(); //总里程

    private void readCarInfo(byte[] pData, int size) {
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }

        if(pData[0] == 0x01){
            int mAcc = Util.getData(pData[2],0);
            int mIll = Util.getData(pData[2],1);
            int mReverse = Util.getData(pData[2],2);
            int mPark = Util.getData(pData[2],3);
            int mParkingRadar = Util.getData(pData[2],5);
            int mLight = Util.get1byteToShort(pData[3]);

            String sAcc = getResult(mAcc,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sIll = getResult(mIll,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sReverse = getResult(mReverse,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sPark = getResult(mPark,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sParkingRadar = getResult(mParkingRadar,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sLight = "";

            if(mLight == 0){
                sLight = getStr(R.string.the_darkest);
            }else if(mLight == 100){
                sLight = getStr(R.string.the_brightest);
            }else {
                sLight = mLight+"";
            }

            setICarInfoItem(item_ParkingRadar,getStr(R.string.str_parking_radar_mark),sParkingRadar);
            setICarInfoItem(item_Park,"PARK",sPark);
            setICarInfoItem(item_Reverse,"REVERSE",sReverse);
            setICarInfoItem(item_Ill,"ILL",sIll);
            setICarInfoItem(item_Acc,"ACC",sAcc);
            setICarInfoItem(Item_Light,getStr(R.string.str_light_brightness),sLight);

        }else if(pData[0] == 0x35){
            int mDate000 = Util.getData(pData[2],0);
            int mDate001 = Util.getData(pData[2],1);
            int mDate002 = Util.getData(pData[2],2);
            int mDate003 = Util.getData(pData[2],3);
            int mDate004 = Util.getData(pData[2],4);
            int mDate005 = Util.getData(pData[2],5);
            int mDate01 = Util.get1byteToShort(pData[3]);
            int mDate02 = Util.get2byteToInt(pData[4],pData[5]);
            int mDate04 = Util.get2byteToInt(pData[6],pData[7]);

            float mDate06 = (pData[8] / 2) - 40;

            int mDate07 = Util.get4byteToInt(pData[9],pData[10],pData[11],pData[12]);

            String sDate000 = getResult(mDate000,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sDate001 = getResult(mDate001,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sDate002 = getResult(mDate002,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sDate003 = getResult(mDate003,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sDate004 = getResult(mDate004,0,getStr(R.string.OFF),getStr(R.string.ON));
            String sDate005 = getResult(mDate005,0,getStr(R.string.OFF),getStr(R.string.ON));

            String sDate01 = mDate01+"km/h";
            String sDate02 = mDate02+"";
            String sDate04 = mDate04+"rpm";
            String sDate06 = mDate06+"°C";
            String sDate07 = mDate07+"";

            setICarInfoItem(item_0x35Date000,getStr(R.string.car_foglamp),sDate000);
            setICarInfoItem(item_0x35Date001,getStr(R.string.car_loweream),sDate001);
            setICarInfoItem(item_0x35Date002,getStr(R.string.highbeam),sDate002);
            setICarInfoItem(item_0x35Date003,getStr(R.string.foglight),sDate003);
            setICarInfoItem(item_0x35Date004,getStr(R.string.leftturnlamp),sDate004);
            setICarInfoItem(item_0x35Date005,getStr(R.string.rightturnlamp),sDate005);

            setICarInfoItem(item_0x35Date1,getStr(R.string.hw_cq_speed),sDate01);
            setICarInfoItem(item_0x35Date2,getStr(R.string.Distance_able),sDate02);
            setICarInfoItem(item_0x35Date4,getStr(R.string.hw_cq_rotation),sDate04);
            setICarInfoItem(item_0x35Date6,getStr(R.string.ODB_OutsideT),sDate06);
            setICarInfoItem(item_0x35Date7,getStr(R.string.hw_jh_sum_mile),sDate07);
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
}
