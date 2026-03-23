package com.hcn.autocan.hiworld.bmw;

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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.HCNConstants;
import com.hcn.util.Util;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Message;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.TimePicker;

import java.util.ArrayList;
import java.util.Calendar;

/**
 BMP001_宝马E90,E84,F35,F20拆主机_V1.4 _20210416
 */
public class HW_Bmw_MB03 extends CanDataBaseDecorder {
    private String TAG="HW_Bmw_MB03_";
    CanBaseData mCanbusData = null;

    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;

    int[][] Menu={
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_info, R.string.main_carinfo },
    };
    private Context mContext = null;
    public HW_Bmw_MB03(Context mContext) {
        super(mContext);
        this.mContext = mContext;
        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        //
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        mRadarVedioView.SetRadarDisplay(0, true);
        //
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        //
        mCanbusData = new CanBaseData() {};

        initSetting();
        sendCarType();
    }

    @Override
    public void RequestData() {

    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null) {
            mCanbusData = new CanBaseData() {
            };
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
        if(imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[1]&0xFF){
            case 0x72:
                readBasicInfo(pData);
                break;
            case 0x21:
                readPanelInfo(pData);
                break;
            case 0x22:
                readKnobInfo(pData);
                break;
            case 0x73:
                //
                ReadAirInfo(pData);

                readDoorInfo(pData);
                break;
            case 0x15:
            case 0xC3:
                readCarInfo(pData);
                break;
            case (byte)0xCC:
                readSettingInfo(pData);
                break;
            case (byte)0xD3:
                readSourceInfo(pData);
                break;
            case 0xF0:
                updateVersionInfo(mCanbusData,pData, size);
                break;
        }
        return false;
    }

    // 0x22 面板旋钮
    private byte preKnobValue = 0x00;
    private void readKnobInfo(byte[] pData) {
        int currKnobValue = pData[3] - preKnobValue;
        if (pData[2] == 0x01) {
            if (currKnobValue > 0) {
                goToOffset(currKnobValue, OpandoraKeyIndex.KEY_VOL_ADD);
            } else {
                goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_VOL_DEC);
            }
        } else if (pData[2] == 0x02) {
            if (currKnobValue > 0) {
                goToOffset(currKnobValue, OpandoraKeyIndex.KEY_SMART_CCW);
            } else {
                goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_SMART_CW);
            }
        } else if (pData[2] == 0x03) {
            if (currKnobValue > 0) {
                goToOffset(currKnobValue, OpandoraKeyIndex.KEY_SEEK_DOWN);
            } else {
                goToOffset(-currKnobValue, OpandoraKeyIndex.KEY_SEEK_UP);
            }
        }
        preKnobValue = pData[3];
    }

    private void readSourceInfo(byte[] pData){
        item_source.setItemIndex( (pData[3] & 0xff) - 1);
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    /**
     * 发送车型信息
     */
    private void sendCarType(){
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BMW_E9X){
            sendStringCmd("02240608");
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BMW_F30){
            sendStringCmd("02240708");
        } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BMW_BM03){
            sendStringCmd("02240808");
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BMW_CIC){
            sendStringCmd("02240908");
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BMW_CIC_8INCH){
            sendStringCmd("02240A08");
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BMW_CIC_10INCH){
            sendStringCmd("02240B08");
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BMW_NBT_6INCH){
            sendStringCmd("02240C08");
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BMW_NBT_8INCH){
            sendStringCmd("02240D08");
        }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_BMW_NBT_10INCH){
            sendStringCmd("02240E08");
        }
    }

    private void readBasicInfo(byte[] pData){
        if(pData[4] == 0x00){
            handleSWCRelease(mCurrentSWCKeyCode);
            prekeycode = 0x00;
        }else{
            handleSWCPress(pData[4]&0xFF);
        }
        readAngleInfo(pData);
        readRearRadar(pData);
    }

    private void readAngleInfo(byte[] pData){
        int eps = 0;
        int direction = 0;
        if((pData[6]&0xff)>0){
            direction=1;
            eps=pData[6]&0xff;
        } else  {
            direction=-1;
            eps=pData[7]&0xff;
        }
        eps = eps/2;
        if(eps > 54) {//防止错误数据过大
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);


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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x05:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                }
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x18:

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


    private int preDoorData = -1;
    private void readDoorInfo(byte[] pData){

        if(preDoorData == Util.getData(pData[9],4,7)){
            return;
        }
        preDoorData = Util.getData(pData[9],4,7);

        mDoorView.mFrontLeft = Util.getData(pData[9], 6);
        mDoorView.mFrontRight = Util.getData(pData[9], 7);
        mDoorView.mRearLeft = Util.getData(pData[9], 5);
        mDoorView.mRearRight = Util.getData(pData[9], 4);

        int nIsHasOneOpen = mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        }else{
            mDoorView.RefreshWithoutTimeout();
        }
    }//

    private void readPanelInfo(byte[] pData) {
        if (pData[3] == 0x00) {
            handleSWCRelease(mCurrentSWCKeyCode);
            prekeycode = 0x00;
        } else {
            handlePanelPress(pData[2] & 0xFF);
        }
    }

    public void handlePanelPress(int keycode) {
        if(keycode == prekeycode) {
            return;
        }
        prekeycode = keycode;

        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch (keycode) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x08:
            case 0x1F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x13:
            case 0x4F:
            case 0x50:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
                break;
            case 0x14://FAV
                Util.startFileManager(mServiceContext);
                break;
            case 0x15://AS
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                break;
            case 0x16://Enter/Menu
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
                break;
            case 0x1B:
            case 0x46:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x1C:
            case 0x45:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x1D:
            case 0x57:
            case 0x59:
            case 0x5C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x1E:
            case 0x58:
            case 0x5A:
            case 0x5B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x21://DEST
            case 0x25:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x26:
            case 0x27:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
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
            case 0x17:
            case 0x19:
            case 0x4D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x18:
            case 0x1A:
            case 0x4E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x20:
            case 0x38:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x24:
            case 0x2D:
            case 0x3D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x2E:
            case 0x49:
                Util.startFileManager(mServiceContext);
                break;
            case 0x29:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x2A: // OK
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x2C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x2F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x30:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x33:
            case 0x4B:
            case 0x47:
            case 0x48:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x34:
            case 0x4A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x35:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x36:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x39:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                break;
            case 0x4C:
            case 0x28:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 800);
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x3E:
                if(Util.checkApkExist(mContext,"net.easyconn")) {
                    Util.JumpToApp(mContext, "net.easyconn", "net.easyconn.ui.StandMainActivity"); //跳转到亿连
                }
                break;
            case 0x3F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x41:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_0;
                break;
            case 0x42:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x43:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x51:
            case 0x52:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x54:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x55:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x56:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x5D://DSP
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x5E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                break;
            case 0x61:
            case 0x62:
            case 0x63:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x31:
                Util.subBrightness();
                break;
            case 0x32:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
        }
    }

    private byte [] airArr=null;
    private void ReadAirInfo(byte[] pData) {
        if (!Util.checkDiff(pData, airArr, pData[0], 2)) {
            return;
        }
        airArr = pData;
        air_obj.airPower(Util.getData(pData[2],6));
        if(Util.getData(pData[2],4,5) == 0){
            air_obj.cycleMode(2);
        }else if(Util.getData(pData[2],4,5) == 1){
            air_obj.cycleMode(1);
        }else {
            air_obj.cycleMode(3);
        }
        air_obj.autoMode(Util.getData(pData[2],3));
        air_obj.dual(Util.getData(pData[2],2));
        air_obj.rear(Util.getData(pData[3],7));
        air_obj.AC(Util.getData(pData[3],6));
        air_obj.rearDisFog(Util.getData(pData[3],5));
        air_obj.frontDisFog(Util.getData(pData[3],4));
        air_obj.rightChairHeat(Util.getData(pData[3],2,3));
        air_obj.leftChairHeat(Util.getData(pData[3],0,1));

        if( (pData[4] & 0xff) == 0x00 ){
            air_obj.setLeftTemp("--");
        }else if( (pData[4] & 0xff) == 0x01 ){
            air_obj.setLeftTemp("LO");
        }else if( (pData[4] & 0xff) == 0xff ){
            air_obj.setLeftTemp("HI");
        }else {
            air_obj.setLeftTemp( (pData[4] & 0xff) * 0.5f + getStr(R.string.Centigrade));
        }

        if( (pData[5] & 0xff) == 0x00 ){
            air_obj.setRightTemp("--");
        }else if( (pData[5] & 0xff) == 0x01 ){
            air_obj.setRightTemp("LO");
        }else if( (pData[5] & 0xff) == 0xff ){
            air_obj.setRightTemp("HI");
        }else {
            air_obj.setRightTemp( (pData[5] & 0xff) * 0.5f + getStr(R.string.Centigrade));
        }

        air_obj.windMode(dealWindMode(Util.getData(pData[6],4,6)));

        if((pData[8]&0xFF) == 0xFF){
            mCanbusData.outdoortemp = "--";
        }else {
            float outdoorTemp = (pData[8] & 0xFF) * 0.5f - 40;
            mCanbusData.outdoortemp = String.format("%.1f", outdoorTemp) + "℃";
        }

        if (CanApp.air_show && Util.getData(pData[2],7) == 1 ) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }

        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private int dealWindMode(int pData){
        switch (pData){
            case 0:
                return MyContants.WM_NULL;
            case 1:
                return MyContants.WM_UP;
            case 2:
                return MyContants.WM_PARALLEL;
            case 3:
                return MyContants.WM_UP_PARALLEL;
            case 4:
                return MyContants.WM_DOWN;
            case 5:
                return MyContants.WM_UP_DOWN;
            case 6:
                return MyContants.WM_PARALLEL_DOWN;
            case 7:
                return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return MyContants.WM_NULL;
    }

    //车辆行驶油耗信息
    ArrayList<ICarInfoItem> myCarInfoList =null;
    @Override
    public ArrayList<ICarInfoItem> getCarInfoList()
    {
        return myCarInfoList;
    }

    ICarInfoItem item_oil = new CarInfoItem();
    ICarInfoItem item_mile = new CarInfoItem();
    ICarInfoItem item_speed = new CarInfoItem();
    ICarInfoItem item_OilQuantity=new CarInfoItem();

    private void readCarInfo(byte[] pData) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        if ((pData[1]&0xFF)==0x15) {
            item_oil.setTitle(getStr(R.string.Jeep_Oil));
            float oil = Util.get2byteToInt(pData[2], pData[3]) * 0.1f;
            if (oil >= 400) {
                item_oil.setValue("INVALID");
            } else {
                item_oil.setValue(oil + "L/100Km");
            }
            checkAndAddItem(item_oil);

            item_mile.setTitle(getStr(R.string.lefttrip));
            int mile = Util.get2byteToInt(pData[4], pData[5]);
            if (mile >= 4000) {
                item_mile.setValue("INVALID");
            } else {
                item_mile.setValue(mile + "Km");
            }
            checkAndAddItem(item_mile);

            item_speed.setTitle(getStr(R.string.HWN_AverageSpeed));
            float speed = Util.get2byteToInt(pData[10], pData[11]) * 0.1f;
            if (speed > 260) {
                item_speed.setValue("INVALID");
            } else {
                item_speed.setValue(speed + "Km/h");
            }
            checkAndAddItem(item_speed);
        }
        if ((pData[1]&0xFF)==0xC3){
            item_OilQuantity.setTitle(getStr(R.string.OilQuantity));
            if (pData[2]==0){
                item_OilQuantity.setValue(getStr(R.string.str_OilQuantity_0));
            }else {
                item_OilQuantity.setValue(pData[2]+"");
            }
            checkAndAddItem(item_OilQuantity);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void checkAndAddItem(ICarInfoItem item){
        if (!myCarInfoList.contains(item)) {
            myCarInfoList.add(item);
        }
    }

    private byte [] radarArr=null;
    private void readRearRadar(byte[] pData){
        mRadarVedioView.mRearLeft = getRadarLevelFormDis(pData[8]);
        mRadarVedioView.mRearMidLeft = getRadarLevelFormDis(pData[9]);
        mRadarVedioView.mRearMidRight = getRadarLevelFormDis(pData[10]);
        mRadarVedioView.mRearRight = getRadarLevelFormDis(pData[11]);

        mRadarVedioView.mFrontLeft = getRadarLevelFormDis(pData[12]);
        mRadarVedioView.mFrontMidLeft = getRadarLevelFormDis(pData[13]);
        mRadarVedioView.mFrontMidRight = getRadarLevelFormDis(pData[14]);
        mRadarVedioView.mFrontRight = getRadarLevelFormDis(pData[15]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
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
    private int getRadarLevelFormDis(int data){

        int radarData = 0;
        radarData=data&0xff;

        int level=0;
        if( radarData >0&&radarData<=30 ){
            level = 7;
        } else if( radarData >30&&radarData<=60 ){
            level = 6;
        }else if( radarData >60&&radarData<=90 ){
            level = 5;
        }else if( radarData >90&&radarData<=120 ){
            level = 4;
        }else if( radarData >120&&radarData<=140 ){
            level = 3;
        }else if( radarData >140&&radarData<=160){
            level = 2;
        }else if( radarData >=160&&radarData<=180){
            level = 1;
        }else{
            level = 8;
        }
        return level;
    }
    //中控设置
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem item_set_speed = new SettingItem();
    String[][] str_speed = {
            {getStr(R.string.Peugeot_Clear)},
            {"037C010000"}
    };

    ISettingItem item_set_oil = new SettingItem();
    String[][] str_oil = {
            {getStr(R.string.Peugeot_Clear)},
            {"037C020000"}
    };

    ISettingItem item_set_tpms = new SettingItem();
    String[][] str_tpms={
            {getStr(R.string.raise_re_set)},
            {"037C030000"}
    };

    ISettingItem item_set_windows = new SettingItem();
    String[][] str_windows={
            {getStr(R.string.raise_re_set)},
            {"037C040000"}
    };

    ISettingItem item_set_radar = new SettingItem();
    String[][] str_radar={
            {getStr(R.string.raise_re_set)},
            {"037C050000"}
    };

    ISettingItem item_set_leftChairHeat = new SettingItem();
    String[][] str_leftChairHeat={
            {getStr(R.string.raise_re_set)},
            {"037C060000"}
    };

    ISettingItem item_set_rightChairHeat = new SettingItem();
    String[][] str_rightChairHeat={
            {getStr(R.string.raise_re_set)},
            {"037C070000"}
    };


    ISettingItem item_blower = new SettingItem();
    ISettingItem item_time1_reset=new SettingItem();
    ISettingItem item_time1_recall=new SettingItem();
    ISettingItem item_time1_set=new SettingItem();

    ISettingItem item_time2_reset=new SettingItem();
    ISettingItem item_time2_recall=new SettingItem();
    ISettingItem item_time2_set=new SettingItem();
    ISettingItem item_source = new SettingItem();

    String[][] str_brower = {
            {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
            {"03CD010000","03CD010100"}
    };
    String[][] str_time1_reset={
            {"time-1 reset"},
            {"03CD020000"}
    };
    String[][] str_time1_recall={
            {"time-1 recall"},
            {"03CD020000"}
    };

    String[][] str_time2_reset={
            {"time-2 reset"},
            {"03CD050000"}
    };
    String[][] str_time2_recall={
            {"time-2 recall"},
            {"03CD060000"}
    };
    String[][] msg={
            {""},
            {""}
    };

    String[][] strSource = {
            {getStr(R.string.str_cut_refit_interface),getStr(R.string.str_cehara_car_interface)},
            {"02F30101", "02F30102",}
    };

    private void initSetting(){
        item_set_speed.setItemTitle(getStr(R.string.avgspeed));
        item_set_speed.setItemDialogStr(str_speed);

        item_set_oil.setItemTitle(getStr(R.string.AverConsum));
        item_set_oil.setItemDialogStr(str_oil);

        item_set_tpms.setItemTitle(getStr(R.string.hw_chAn_tire_reset));
        item_set_tpms.setItemDialogStr(str_tpms);

        item_set_windows.setItemTitle(getStr(R.string.str_sunshade_lift));
        item_set_windows.setItemDialogStr(str_windows);

        item_set_radar.setItemTitle(getStr(R.string.jp_radar_switch));
        item_set_radar.setItemDialogStr(str_radar);

        item_set_leftChairHeat.setItemTitle(getStr(R.string.GolfLeftseatheating));
        item_set_leftChairHeat.setItemDialogStr(str_leftChairHeat);

        item_set_rightChairHeat.setItemTitle(getStr(R.string.GolfRightseatheating));
        item_set_rightChairHeat.setItemDialogStr(str_rightChairHeat);

        item_blower.setItemTitle(getStr(R.string.str_park_car_wind_sys)+"-BLOWER");
        item_blower.setItemDialogStr(str_brower);

        item_time1_reset.setItemTitle(getStr(R.string.str_park_car_wind_sys)+"-TIME-1 RESET");
        item_time1_reset.setItemDialogStr(str_time1_reset);

        item_time1_recall.setItemTitle(getStr(R.string.str_park_car_wind_sys)+"-TIME-1 RECALL");
        item_time1_recall.setItemDialogStr(str_time1_recall);

        item_time1_set.setItemTitle(getStr(R.string.str_park_car_wind_sys)+"-TIME-1 SET");
        item_time1_set.setItemDialogStr(msg);
        item_time1_set.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        item_time2_reset.setItemTitle(getStr(R.string.str_park_car_wind_sys)+"-TIME-2 RESET");
        item_time2_reset.setItemDialogStr(str_time2_reset);

        item_time2_recall.setItemTitle(getStr(R.string.str_park_car_wind_sys)+"-TIME-2 RECALL");
        item_time2_recall.setItemDialogStr(str_time2_recall);

        item_time2_set.setItemTitle(getStr(R.string.str_park_car_wind_sys)+"-TIME-2 SET");
        item_time2_set.setItemDialogStr(msg);
        item_time2_set.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        item_source.setItemTitle(getStr(R.string.hw_str_src_change));
        item_source.setItemDialogStr(strSource);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_set_speed);
        settingList = addToSettingItem(settingList, item_set_oil);
        settingList = addToSettingItem(settingList, item_set_tpms);
        settingList = addToSettingItem(settingList, item_set_windows);
        settingList = addToSettingItem(settingList, item_set_radar);
        settingList = addToSettingItem(settingList, item_set_leftChairHeat);
        settingList = addToSettingItem(settingList, item_set_rightChairHeat);
        settingList = addToSettingItem(settingList, item_blower);
        settingList = addToSettingItem(settingList, item_time1_reset);
        settingList = addToSettingItem(settingList, item_time1_recall);
        settingList = addToSettingItem(settingList, item_time1_set);
        settingList = addToSettingItem(settingList, item_time2_reset);
        settingList = addToSettingItem(settingList, item_time2_recall);
        settingList = addToSettingItem(settingList, item_time2_set);
        settingList = addToSettingItem(settingList, item_source);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }

    private byte [] setArr=null;
    private void readSettingInfo(byte[] pData){
        if(!Util.checkDiff(pData,setArr,pData[0],2)) {
            return;
        }
        setArr=pData;
        item_blower.setItemIndex(Util.getData(pData[2],1));


        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    // 空调反控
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

    //时间同步
    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        Calendar mCalendar = Calendar.getInstance();
        byte[] data = new byte[12];
        for (int index = 0; index < data.length; index++) {
            data[index] = 0x00;
        }
        data[0] = (byte) 0x0A;
        data[1] = (byte) 0xCB;
        data[3] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
        data[4] = (byte) mCalendar.get(Calendar.MINUTE);
        if(mCalendar.get(Calendar.SECOND) % 10 == 0) {
            sendCmdToCan(data, data.length);
            sendCarType();
        }
    }
    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);

    }
    private final int TYPE_TIME_SET1=1;
    private final int TYPE_TIME_SET2=2;
    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);

        if(iSettingItem.getItemTitle().equals(
                getStr(R.string.str_park_car_wind_sys)+"-TIME-1 SET")){
            //弹自定义 时间对话框
            time_set_dialog(TYPE_TIME_SET1);
        }else if(iSettingItem.getItemTitle().equals(
                getStr(R.string.str_park_car_wind_sys)+"-TIME-2 SET")){
            //弹自定义 时间对话框
            time_set_dialog(TYPE_TIME_SET2);
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.hw_str_src_change))){
            iSettingItem.setItemIndex(which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private AlertDialog mAlertDialog = null;
    private View view_dialog = null;
    byte[] time_set_cmd = new byte[5];
    private void time_set_dialog(int type) {
        time_set_cmd[0]=(byte)0xCD;
        time_set_cmd[1]=0x03;

        TimePicker timepicker;

        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
        view_dialog = View.inflate(CanApp.GetInstance().getApplicationContext(), R.layout.layout_time_set, null);

        timepicker = (TimePicker) view_dialog.findViewById(R.id.time_set);
        timepicker.setIs24HourView(true);

        timepicker.setOnTimeChangedListener(new TimePicker.OnTimeChangedListener() {

            @Override
            public void onTimeChanged(TimePicker view, int hour, int minute) {
                // TODO Auto-generated method stub
                Log.i(TAG,"time h "+hour+" min "+minute+" type "+type);
                time_set_cmd[3]=(byte)hour;
                time_set_cmd[4]=(byte)minute;
                switch (type){
                    case TYPE_TIME_SET1:
                        time_set_cmd[2]=0x04;
                        break;
                    case TYPE_TIME_SET2:
                        time_set_cmd[2]=0x07;
                        break;
                }
                sendCmdToCan(time_set_cmd,time_set_cmd.length);
            }
        });
        builder.setView(view_dialog);
        builder.setNegativeButton(R.string.bnr_gz_tpms_exit, new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub
                dialog.dismiss();
            }
        });
        builder.setTitle(R.string.time_setting);
        builder.show();
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);
        byte[] pData = new byte[15];
        pData[0] = (byte) 0x0D;
        pData[1] = (byte) 0x91;
        switch (curMode) {
            case AppMode.TUNER:
                if (RadioInfoData.RadioInfo_band == 0) {
                    pData[2] = 0x01;
                } else if (RadioInfoData.RadioInfo_band == 1) {
                    pData[2] = 0x02;
                } else if (RadioInfoData.RadioInfo_band == 2) {
                    pData[2] = 0x03;
                } else if (RadioInfoData.RadioInfo_band == 3) {
                    pData[2] = 0x04;
                }
                break;
            case AppMode.DVD:
                pData[2] = (byte) 0x06;
                break;
            case AppMode.AUX:
                pData[2] = (byte) 0x0C;
                break;
            default:
                pData[2] = (byte) 0x00;
                break;
        }
        sendCmdToCan(pData,pData.length);
    }
}
