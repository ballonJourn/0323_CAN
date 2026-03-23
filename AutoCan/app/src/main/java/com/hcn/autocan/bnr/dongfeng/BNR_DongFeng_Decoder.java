package com.hcn.autocan.bnr.dongfeng;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;


import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import com.hcn.common.*;

import static android.carsource.McuConstant.*;

public class BNR_DongFeng_Decoder extends CanDataBaseDecorder {

    public static final String TAG = BNR_DongFeng_Decoder.class.getSimpleName();

    private BNR_DongFeng_Data mCanbusData;

    private IAir air_obj;
    private CanAirWindowDisp mAirView;
    private FrontRadarWindow mFrontRadarView;

    int[][] MenuItemData = {
            {R.drawable.can_info, R.string.main_carinfo},  //车身信息
            {R.drawable.can_setting, R.string.main_canset},
            { R.drawable.can_panorama, R.string.raz_chAn_cam },

    };

    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    public BNR_DongFeng_Decoder(Context mContext) {
        super(mContext);
        mCanbusData = new BNR_DongFeng_Data();
        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarOnClick = new RadarOnClick();
        mRadarVedioView.SetRadarDisplay(0, true);
        mRadarVedioView.setRadarOnClick(mRadarOnClick);

        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.GONE);
                        layout_360_ctrl = null;
                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.VISIBLE);
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        camera_close = null;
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
    }

    @Override
    public void RequestData() {

    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new BNR_DongFeng_Data();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr;
    private byte[] airArr;

    @Override
    public boolean ParseData(byte[] pData, int size) {

        Log.d(TAG, "ParseData: pData==" + ConvertHelper.byte2HexString(pData));

        switch (pData[0]) {

            case 0x20://方控按键
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;

                break;
            case 0x21://面板按键信息

                break;

            case 0x23://空调信息

                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x24://倒车雷达
                ReadRadarInfo(pData, size);
                break;
            case 0x28://基本信息
                ReadDoorInfo(pData, size);
                break;
            case 0x30://方向盘转角
                ReadAngleInfo(pData, size);
                break;
            case 0x36://车外温度
                ReadOutTemp(pData, size);
                break;
            case 0x67://转向灯信息
                ReadCarMsg(pData, size);
                break;
            case 0x7F://版本信息
                updateVersionInfo(mCanbusData, pData, size);
                break;

        }

        return false;
    }

    private void ReadCarInfo(byte[] pData, int size) {
        release_type = 1;
        if ((pData[3] & 0xff) == 1) { //按下
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) { //抬起
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private void ReadAirInfo(byte[] pData, int size) {

        byte data0 = pData[2];
        byte data1 = pData[3];
        byte data2 = pData[4];
        byte data3 = pData[5];

        air_obj.airPower(Util.getData(data0, 7, 7));
        air_obj.AC(Util.getData(data0, 6, 6));
        air_obj.cycleMode(2 - Util.getData(data0, 5, 5));
        air_obj.autoMode(Util.getData(data0, 3, 3));
        air_obj.rearDisFog(Util.getData(data0, 1, 1));
        air_obj.windMode(DealWindModeRear(data1 & 0xFF));
        air_obj.windLevelMax(8);
        air_obj.windLevel(data2 & 0xFF);

        if ((data3 & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LO");
            air_obj.setRightTemp("LO");
        } else if ((data3 & 0xFF) == 0x10) {
            air_obj.setLeftTemp("HI");
            air_obj.setRightTemp("HI");
        } else if (0x01 <= data3 && data3 <= 0x0F) {
            float temp = data3 & 0xFF + 16;
            air_obj.setLeftTemp(temp + "℃");
            air_obj.setRightTemp(temp + "℃");
        } else {
            air_obj.setLeftTemp("--.-");
            air_obj.setRightTemp("--.-");
        }
        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                && CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private int DealWindModeRear(int data) {
        Log.d(TAG, "DealWindModeRear: data==" + data);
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
                return MyContants.WM_UP;
        }
        return 0;
    }

    private void ReadRadarInfo(byte[] pData, int size) {

        Log.d(TAG, "ReadRadarInfo: ");

        byte data0 = pData[2];
        byte data1 = pData[3];
        byte data2 = pData[4];


        mFrontRadarView.mRearLeft = getRadarLevel(data0);
        mFrontRadarView.mRearMidLeft = getMiddleRadarLevel(data1);
        mFrontRadarView.mRearMidRight = getMiddleRadarLevel(data1);
        mFrontRadarView.mRearRight = getRadarLevel(data2);

        mRadarVedioView.mRearLeft = getRadarLevel(data0);
        mRadarVedioView.mRearMidLeft = getMiddleRadarLevel(data1);
        mRadarVedioView.mRearMidRight = getMiddleRadarLevel(data1);
        mRadarVedioView.mRearRight = getRadarLevel(data2);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

    private int getRadarLevel(int data) {

        int radarData = data & 0xff;
        int level_temp;

        if (radarData == 0) {
            level_temp = 8;
        } else if (radarData == 1) {
            level_temp = 7;
        } else if (radarData == 2) {
            level_temp = 5;
        } else if (radarData == 3) {
            level_temp = 3;
        } else if (radarData == 4) {
            level_temp = 1;
        } else {
            level_temp = 8;
        }
        return level_temp;
    }

    private int getMiddleRadarLevel(int data) {

        int radarData = data & 0xff;
        int level_temp;

        if (radarData == 0) {
            level_temp = 8;
        } else if (radarData == 1) {
            level_temp = 7;
        } else if (radarData == 2) {
            level_temp = 5;
        } else if (radarData == 3) {
            level_temp = 3;
        } else if (radarData == 4) {
            level_temp = 2;
        } else if (radarData == 5) {
            level_temp = 1;
        } else {
            level_temp = 8;
        }
        return level_temp;
    }


    //车门数据有变化才刷新
    private int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {

        Log.d(TAG, "ReadDoorInfo: ");

        byte data0 = pData[2];
        mDoorView.mFrontRight = Util.getData(data0, 7, 7);
        mDoorView.mFrontLeft = Util.getData(data0, 6, 6);
        mDoorView.mRearRight = Util.getData(data0, 5, 5);
        mDoorView.mRearLeft = Util.getData(data0, 4, 4);
        mDoorView.mRear = Util.getData(data0, 3, 3);
//        mDoorView.mFront = Util.getData(data0, 2, 2);

        int nIsHasOneOpen = /*mDoorView.mFront + */mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;

        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(data0, 3, 7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(data0, 3, 7);

    }

    private void ReadAngleInfo(byte[] pData, int size) {

        byte dataL = pData[2];//低八位
        byte dataH = pData[3];//高八位

        int eps = 0;
        int direction = 0;

        eps = Util.get2byteToInt(dataH, dataL);
        if (Util.getData(dataH, 7, 7) == 1) {
            direction = -1;
            eps = (int) ((65535 - eps) / 5599f * 54);
        } else {
            direction = 1;
            eps = (int) (eps / 5600f * 54);
        }
        if (eps > 54) eps = 54;
        Log.d(TAG, "ReadAngleInfo: eps==" + eps + "   direction==" + direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);

    }

    private int old_outdoor_data = 0;

    private void ReadOutTemp(byte[] pData, int size) {

        Log.d(TAG, "ReadOutTemp: ");

        byte data0 = pData[2];
        if (data0 != old_outdoor_data) {
            int outdoorData = Util.getData(data0, 0, 6);
            int sign = Util.getData(data0, 7, 7);
            outdoorData = sign == 1 ? -outdoorData : outdoorData;
            mCanbusData.outdoortemp = String.format("%d", outdoorData)
                    + mServiceContext.getString(R.string.Centigrade);
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = data0;
        }
    }

    ArrayList<ICarInfoItem> myCarInfoList = null;
    ICarInfoItem itemTurnSignalInfo = new CarInfoItem();

    private void ReadCarMsg(byte[] pData, int size) {

        Log.d(TAG, "ReadCarMsg: ");

        byte data0 = pData[2];

        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        myCarInfoList.clear();

        if (Util.getData(data0, 0, 1) == 0) {
            itemTurnSignalInfo.setValue(getStr(R.string.turn_signal_off));
        } else if (Util.getData(data0, 0, 1) == 1) {
            itemTurnSignalInfo.setValue(getStr(R.string.left_turn_signal));
        } else if (Util.getData(data0, 0, 1) == 2) {
            itemTurnSignalInfo.setValue(getStr(R.string.right_turn_signal));
        } else if (Util.getData(data0, 0, 1) == 3) {
            itemTurnSignalInfo.setValue(getStr(R.string.double_flash));
        }
        itemTurnSignalInfo.setTitle(getStr(R.string.turn_signal_information));
        if (!myCarInfoList.contains(itemTurnSignalInfo)) {
            myCarInfoList.add(itemTurnSignalInfo);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void handleSWCPress(int keycode) {
        Log.d(TAG, "handleSWCPress: keycode==" + keycode);
        if (mCurrentSWCKeyCode != 0 || mbSWCLongPress) {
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
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08://CANCEL
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;

            case 0x0B:
                if( BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING ){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                }
                break;
            case 0x0C:
                if( BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                }
                break;
        }

    }
    ///////////////////////长按处理///////////////
    public void handleSWCLongPress() {
        mSWCKeyIntervalTime = System.currentTimeMillis();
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
            case OpandoraKeyIndex.KEY_MODE:// call off mode long click to change 360 video
                byte[] cmdData = new byte[3];
                cmdData[0]=(byte)0x8C;
                cmdData[1]=(byte)0x01;
                cmdData[2]=(byte)0x01;
                sendCmdToCan(cmdData, cmdData.length);

                cmdData[2]=(byte)0x00;
                sendCmdToCan(cmdData, cmdData.length);
                break;
            default:
                break;
        }
    }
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



    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

    }


    @Override
    public int[][] getMainMenuItemData() {
        return MenuItemData;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {

        if (canActivity == null) return;
        if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());//封装list 显示的fragment 用于配置简单的原车信息
        } else if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(BNR_DongFeng_Car_Set_Fragment.class.getName());//公用设置fragment
        }else if (imageID == R.drawable.can_panorama) {
//            byte [] cmdChange =new byte[3];
//            cmdChange[0]=(byte) 0x8c;
//            cmdChange[1]=0x01;
//            cmdChange[2]=0x01;
//            sendCmdToCan(cmdChange, cmdChange.length);
//            cmdChange[2]=0x00;
//            sendCmdToCan(cmdChange, cmdChange.length);
            handle360Video(true);
        }
    }

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        if (myCarInfoList == null)
            myCarInfoList = new ArrayList<ICarInfoItem>();
        return myCarInfoList;
    }

    @Override
    public IAir getAirBean() {
        if (air_obj == null)
            air_obj = new AIR();
        return air_obj;
    }


    @Override
    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null)
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        return mAirView;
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

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;
    class RadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.camera_change:
                    byte[] cmdData = new byte[3];
                    cmdData[0]=(byte)0x8C;
                    cmdData[1]=(byte)0x01;
                    cmdData[2]=(byte)0x01;
                    sendCmdToCan(cmdData, cmdData.length);

                    cmdData[2]=(byte)0x00;
                    sendCmdToCan(cmdData, cmdData.length);
                    break;
                case R.id.camera_close:
                    Log.d(TAG, "RadarOnClick camera_close");
                    handle360Video(false);
                    break;
                case R.id.btn_hide_right_radar:
                    Log.d(TAG, "RadarOnClick btn_hide_right_radar");
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    Log.d(TAG, "RadarOnClick btn_show_right_radar");
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                default:
                    break;
            }
            myHandler.removeMessages(DISMISS_ICON);
            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON = 2;
    Handler myHandler = new Handler() {
        public void handleMessage(Message msg) {

            switch (msg.what) {
                case DISMISS_ICON:
                    Log.i(TAG, "dismiss ctrl icon");
                    layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                    layout_360_ctrl.setVisibility(View.GONE);
                    layout_360_ctrl = null;

                    imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                    imgv.setVisibility(View.GONE);
                    ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                    camera_close.setVisibility(View.GONE);
                    camera_close = null;
                    break;
            }
        }

    };


}
