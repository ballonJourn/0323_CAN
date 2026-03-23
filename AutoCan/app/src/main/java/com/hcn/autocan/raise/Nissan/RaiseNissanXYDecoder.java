package com.hcn.autocan.raise.Nissan;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;


import com.hcn.autocan.CanApp;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.R;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;
import com.hcn.util.Utility;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.VoiceCtrlContants;

import static android.carsource.McuConstant.*;

/**
 * Created by xieyuguang
 * Date: 2019/8/15
 * Description:
 * 2020日产轩逸
 * 20款日产天籁
 */
public class RaiseNissanXYDecoder extends CanDataBaseDecorder {

    CanbusData_Nissan mCanbusData = null;


    private static final int TO_OIL_FRAGMENT = 10005;
    private static final int TO_CD_FRAGMENT  = 10006;

    int[][] menu = {
            { R.drawable.can_setting, R.string.main_canset },
//			{ R.drawable.can_eq, R.string.main_caneq },
//            { R.drawable.can_info, R.string.main_carinfo },
//            { R.drawable.can_air, R.string.main_carAir },
    };

    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    public RaiseNissanXYDecoder(Context context) {
        super(context);
        mCanbusData = new CanbusData_Nissan();
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        //
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        //
        mRadarOnClick = new ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);

        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch(event.getAction())
                {
                    case MotionEvent.ACTION_DOWN:
                        imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.VISIBLE);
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
        initSetting();
    }

    @Override
    public void RequestData() {
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_22_XTRAIL) {
            sendStringCmd("EE025910");
        }
    }

    @Override
    public int[][] getMainMenuItemData() {
        return menu;
    }

    /**
     *
     * @param canActivity
     * @param imageID 资源ID
     */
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
    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null){
            mCanbusData = new CanbusData_Nissan();
        }
        return mCanbusData;
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]&0xFF) {
            case 0x20:
                if ((pData[2] & 0xFF) != 0x2D && (pData[2] & 0xFF) != 0x2E
                        && (pData[2] & 0xFF) != 0x2F && (pData[2] & 0xFF) != 0x30) {
                    if ((pData[3] & 0xff) == 1) {
                        handleSWCPress(pData[2] & 0xFF);
                    } else if ((pData[3] & 0xff) == 2) {
                        handleSWCContinuePress();
                    } else {
                        handleSWCRelease(mCurrentSWCKeyCode);
                    }
                } else {
                    handleKnob(pData);
                }
                break;
            case 0x22:
            case 0x23:
                readRadarInfo(pData);
                break;
            case 0x30:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            case 0x40:
                readSourceInfo(pData, size);
                break;
            case 0x50:
                readPhoneInstruction(pData);
                break;
            case 0x60:
                readSettingInfo(pData);
                break;
            case 0x94:
                //自动泊车功能
                break;
            case 0x95:
                //20款天籁设置
                readCarSettiInfo(pData);
                break;
                //转角和车门，使用《睿志诚车辆信息串口通讯协议 3.8.pdf》
            case 0x7D:
                readVehicleInfo(pData);
                break;
        }
        return false;
    }

    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    @Override
    public void handleSWCPress(int keycode) {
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
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x09:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x87:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x20:// HR

                break;
            case 0x21:// min
                break;
            case 0x22:// trip
                break;
            case 0x23:// trip reset
//			mCurrentSWCKeyCode = TO_OIL_FRAGMENT;
                break;
            case 0x25:// CD

                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;

                break;
            case 0x31://^
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x32://V
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x33:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x70:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x60:  //up
            case 0x61: //right up
            case 0x67: //left up
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x62: //right
            case 0x2E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x63: //right down
            case 0x64: //down
            case 0x65://left down
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x66:
            case 0x2D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x71:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x72:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x73:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x74: //right
            case 0x30:
                goToOffset(1,  OpandoraKeyIndex.KEY_SMART_CCW);
                break;
            case 0x75: //left
            case 0x2F:
                goToOffset(1,  OpandoraKeyIndex.KEY_SMART_CW);
                break;
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x24:
            case 0x26:
                Util.goToBand(mServiceContext);
                break;
            case 0x27:
            case 0x28:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x29:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RANDOM;
                break;
            case 0x2A:
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x2C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
                break;
        }
    }

    @Override
    public void handleSWCRelease(int keycode) {
        if (mCurrentSWCKeyCode == 0) {
            return;
        }
        if (!mbSWCLongPress) {
            if(mCurrentSWCKeyCode == TO_OIL_FRAGMENT){
                Intent it = new Intent(Intent.ACTION_MAIN);
                it.addCategory(Intent.CATEGORY_LAUNCHER);
                it.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_NEW_TASK);
                ComponentName cn = new ComponentName("com.hcn.autocan",
                        "com.hcn.autocan.activity.CanActivity");
                //mToFragmentString=intent.getStringExtra("ToFragment");
                it.putExtra("ToFragment", Nissan_OIL_Fragment.class.getName());
                it.setComponent(cn);
                mServiceContext.startActivity(it);

            } else if (mCurrentSWCKeyCode == TO_CD_FRAGMENT) {
                Intent it = new Intent(Intent.ACTION_MAIN);
                it.addCategory(Intent.CATEGORY_LAUNCHER);
                it.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_NEW_TASK);
                ComponentName cn = new ComponentName("com.hcn.autocan",
                        "com.hcn.autocan.activity.CanActivity");
                //mToFragmentString=intent.getStringExtra("ToFragment");
                it.putExtra("ToFragment", NissanRaiseCDInfoFragment.class.getName());
                it.setComponent(cn);
                mServiceContext.startActivity(it);
            } if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER){
                PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
            }else{
                PerformSWCKey(mCurrentSWCKeyCode);
            }
        }
        mbSWCLongPress = false;
        mHandler.removeMessages(SWC_LONG_PRESS);

        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }

    private void handleKnob(byte[] pData){
        if((pData[2] & 0xFF) == 0x2D){
            for(int i=0; i<(pData[3] & 0xFF); i++){
                PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
            }
        }else if((pData[2] & 0xFF) == 0x2E){
            for(int i=0; i<(pData[3] & 0xFF); i++){
                PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
            }
        }else if((pData[2] & 0xFF) == 0x2F){
            for(int i=0; i<(pData[3] & 0xFF); i++){
                PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CW);
            }
        }else if((pData[2] & 0xFF) == 0x30){
            for(int i=0; i<(pData[3] & 0xFF); i++){
                PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CCW);
            }
        }
    }

    public void goToOffset(int counter,int keyCode)
    {
        for(int i=0;i<counter;i++)
        {
            PerformSWCKey(keyCode);
        }
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
            String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        //歌曲名
        byte[] title_arr = new byte[33];
        for (int index = 0; index < title_arr.length; index++) {
            title_arr[index] = (byte) 0x00;
        }
        title_arr[0] = (byte) 0x70;
        title_arr[1] = (byte) 31;
        title_arr[2] = 0x11;
        sendSrcCmdByCharSet(title_arr, mTitle, 3, "UTF-16LE");
        //歌手信息
        byte[] mArtistArr = new byte[33];
        for (int index = 0; index < mArtistArr.length; index++) {
            mArtistArr[index] = (byte) 0x00;
        }
        mArtistArr[0] = (byte) 0x71;
        mArtistArr[1] = (byte) 31;
        mArtistArr[2] = 0x11;
        sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "UTF-16LE");
    }

    /**
     *
     * @param srcCmd
     *            所有数据
     * @param cmd
     *            真实数据字符串
     * @param offset
     */
    public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd,
            int offset, String charSet) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            try {
                tem = new byte[cmd.getBytes(charSet).length];
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes(charSet);
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
            if (tem.length > srcCmd.length - offset)
                temp = srcCmd.length - offset;
            else
                temp = tem.length;

            for (i = 0; i < temp; i++) {
                srcCmd[i + offset] = tem[i];

            }
            sendCmdToCan(srcCmd, srcCmd.length);
        } catch (Exception e) {
            // TODO: handle exception
        }

    }


    @Override
    public boolean RadioInfo() {
        byte radioArr[] = new byte[10];
        radioArr[0] = (byte) 0xC0;
        radioArr[1] = 0x08;
        radioArr[2] = 0x01;
        radioArr[3] = 0x01;
        if (RadioInfoData.RadioInfo_band ==0) // fm1
            radioArr[4] = 0x01;
        else if(RadioInfoData.RadioInfo_band ==1) // fm2
            radioArr[4] = 0x02;
        else if(RadioInfoData.RadioInfo_band ==2) // fm3
            radioArr[4] = 0x03;
        else if(RadioInfoData.RadioInfo_band ==3) // am1
            radioArr[4] = 0x11;
        else if(RadioInfoData.RadioInfo_band ==4) // am2
            radioArr[4] = 0x12;
        radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
        radioArr[7] = 0x00;
        radioArr[8] = 0x00;
        radioArr[9] = 0x00;
        sendCmdToCan(radioArr, radioArr.length);

        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    //
    private void readRadarInfo(byte[] pData){
        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
        }
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    private int getRadarLevel(int data){
        int result = 8;
        if(data == 1){
            result = 1;
        }
        if(data == 2){
            result = 3;
        }
        if(data == 3){
            result = 5;
        }
        if(data == 4){
            result = 7;
        }
        return result;
    }
    private void readSourceInfo(byte[] pData, int size) {
        int sourceType = pData[2];
            switch (sourceType) {
                case 0x01:
                case 0x02:
                case 0x03:
                case 0x09:// radio
                    PerformSWCKey(OpandoraKeyIndex.KEY_BAND);
                    break;
                case 0x04:// cd
                case 0x05:
                case 0x06:
                case 0x0A:
                    PerformSWCKey(OpandoraKeyIndex.KEY_AUDIO);
                    break;
                case 0x07:
                case 0x0B:
                    break;
                case 0x08: {// aux
                    PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
//				Intent it = new Intent(Intent.ACTION_MAIN);
//				it.addCategory(Intent.CATEGORY_LAUNCHER);
//				it.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
//						| Intent.FLAG_ACTIVITY_SINGLE_TOP
//						| Intent.FLAG_ACTIVITY_NEW_TASK);
//				ComponentName cn = new ComponentName("com.auto.hcamera",
//						"com.auto.hcamera.r_avin.RAvinUI");
//				it.setComponent(cn);
//				mServiceContext.startActivity(it);
                }
                break;
            }

        mCanbusData.sourceType = sourceType;
    }

    private void readPhoneInstruction(byte[] pData){
        if(pData[2] == 0x01){
            PerformSWCKey(OpandoraKeyIndex.KEY_CALL_ON);
        }else if(pData[2] == 0x02 || pData[2] == 0x03){
            PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
        }
    }

    //
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem item_language = new SettingItem();
    String language[][] =
            {{getStr(R.string.HDF1_CN), getStr(R.string.HDF1_EN)}
                    , {"83023100", "83023101"}};
    //摄像头-移动物体探测预警
    ISettingItem item0x51 = new SettingItem();
    String[][] str0x51 = {
            {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
             , {"83025101", "83025101"}
    };
    //车道偏离检测
    ISettingItem item0x52 = new SettingItem();
    //盲点检测
    ISettingItem item0x53 = new SettingItem();

    private void initSetting(){
        item_language.setItemTitle(getStr(R.string.HDF1_Language));
        item_language.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item_language.setItemDialogStr(language);

        item0x51.setItemTitle(getStr(R.string.camera_moving_object_detection));
        item0x51.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);
        item0x51.setItemDialogStr(str0x51);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_language);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_20_TEANA){
            settingList = addToSettingItem(settingList, item0x51);
        }

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if(iSettingItem.getItemTitle().equals(getStr(R.string.camera_moving_object_detection))){
            byte[] data = new byte[4];
            data[0] = (byte) 0x83;
            data[1] = 0x02;
            data[2] = 0x51;
            data[3] = 0x01;//只有按下一个值
            sendCmdToCan(data, data.length);
            item0x51.setItemIndex(which);
        }
        if(iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))){
            byte[] data = new byte[4];
            data[0] = (byte) 0x83;
            data[1] = 0x02;
            data[2] = 0x31;
            data[3] = (byte)which;//只有按下一个值
            sendCmdToCan(data, data.length);
            item_language.setItemIndex(which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData,0);
    }

    private void readSettingInfo(byte[] pData){
        //收到时钟设置更新时间
        if(pData[2] <= 0x15){
            sendTimeInfo();
        }
        if(pData[2] == 0x31){
            item_language.setItemIndex(pData[3]==0?0:1);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, pData[1]);
        }

    }

    Time time = null;
    private int preMin = -1;
    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        time = new Time();
        time.setToNow();
        if(preMin != time.minute)
        {
            sendTimeInfo();
            preMin = time.minute;
        }
    }

    private void sendTimeInfo(){
        if(time == null){
            time = new Time();
        }
        byte[] srcCmd = new byte[6];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0xC8;
        srcCmd[1] = (byte) 0x04;
        srcCmd[2] = (byte) time.minute;
        srcCmd[3] = (byte) time.hour;
        srcCmd[4] = (byte) 0x01;
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_NISSAN_20_TEANA){
            srcCmd[5] = (byte) 0x01;
        }else{
            srcCmd[5] = (byte) 0x00;
        }
        sendCmdToCan(srcCmd, srcCmd.length);
    }

    //


    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        super.ModeChangCallBack(curMode, arg1);
        byte[] data = new byte[10];
        switch (curMode) {
            case AppMode.TUNER:
                RadioInfo();
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                data[0] = (byte) 0xC0;
                data[1] = 0x08;
                data[2] = 0x08;
                data[3] = 0x00;
                data[4] = 0x00;
                data[5] = 0x00;
                data[6] = 0x00;
                data[7] = 0x00;
                data[8] = 0x00;
                data[9] = 0x00;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.AUX:
                data[0] = (byte) 0xC0;
                data[1] = 0x08;
                data[2] = 0x07;
                data[3] = 0x00;
                data[4] = 0x00;
                data[5] = 0x00;
                data[6] = 0x00;
                data[7] = 0x00;
                data[8] = 0x00;
                data[9] = 0x00;
                sendCmdToCan(data, data.length);
                break;
            case AppMode.BTA2DP:
                data[0] = (byte) 0xC0;
                data[1] = 0x08;
                data[2] = 0x0b;
                data[3] = 0x00;
                data[4] = 0x00;
                data[5] = 0x00;
                data[6] = 0x00;
                data[7] = 0x00;
                data[8] = 0x00;
                data[9] = 0x00;
                sendCmdToCan(data, data.length);
                break;
            case CanDataBaseDecorder.POWER_OFF://OFF
                data[0] = (byte) 0xC0;
                data[1] = 0x08;
                data[2] = 0x00;
                data[3] = 0x00;
                data[4] = 0x00;
                data[5] = 0x00;
                data[6] = 0x00;
                data[7] = 0x00;
                data[8] = 0x00;
                data[9] = 0x00;
                sendCmdToCan(data, data.length);
                break;
        }
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        if(type != 4 && type != 3) return;
        byte[] data = new byte[16];
        data[0] = (byte) 0xC5;
        data[1] = 15;
        switch (BTinfo2.bt_status) {
            case BTinfo2.CALL_STATE_INCALL:
                data[2] = 0x02;//talking
                break;
            case BTinfo2.CALL_STATE_RINGING:
                data[2] = 0x01;
                break;
            case BTinfo2.CALL_STATE_DIALING:
            case BTinfo2.CALL_STATE_FREE:
                default:
                data[2] = 0x00;
                break;
        }
        data[3] = 0x11;
        sendSrcCmdByCharSet(data, BTinfo.mBTCALLNumber, 4, "ISO-8859-1");
    }

    //AVM 全景视频切换
    private  ImageButton imgv=null;
    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub


            switch (v.getId()) {
                case R.id.camera_change:
                {
                    byte [] cmdChange =new byte[3];
                    cmdChange[0]=(byte) 0xC7;
                    cmdChange[1]=0x01;
                    cmdChange[2]=0x01;
                    sendCmdToCan(cmdChange, cmdChange.length);
                }
                break;
                case R.id.crtl_360_front:
                break;
                case R.id.crtl_360_rear:
                break;
                case R.id.crtl_360_left:
                break;
                case R.id.crtl_360_right:
                break;
                case R.id.crtl_360_left_right:
                break;
                case R.id.crtl_360_vision_set:
                break;
                case R.id.camera_close:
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

    private static final  int DIALOG_SHOW=1;
    private static final int DISMISS_ICON=2;
    @SuppressLint("HandlerLeak")
    private Handler myHandler =new Handler()
    {
        public void handleMessage(Message msg) {

            switch(msg.what)
            {
                case DIALOG_SHOW:
                    break;
                case DISMISS_ICON:
                    imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                    imgv.setVisibility(View.GONE);
                    break;
            }
        };
    };

    private void readCarSettiInfo(byte[] pData){
        item0x51.setItemIndex(Util.getData(pData[2],5));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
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

    //语音控制
    @Override
    public void voiceCtrl(int voice_key) {
        super.voiceCtrl(voice_key);
        switch (voice_key){
            case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW:
                sendStringCmd("EF037D0101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
                sendStringCmd("EF037D0100");
                break;
            case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
                sendStringCmd("EF047D02100B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
                sendStringCmd("EF047D021001");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
                sendStringCmd("EF047D02000B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
                sendStringCmd("EF047D020001");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
                sendStringCmd("EF047D02020B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
                sendStringCmd("EF047D020201");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
                sendStringCmd("EF047D02010B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
                sendStringCmd("EF047D020101");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
                sendStringCmd("EF047D02030B");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
                sendStringCmd("EF047D020301");
                break;
            case VoiceCtrlContants.AIR_OPEN_AIR:
                sendStringCmd("EF037D4001");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR:
                sendStringCmd("EF037D4000");
                break;
            case VoiceCtrlContants.AIR_OPEN_AC:
                sendStringCmd("EF037D4101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AC:
                sendStringCmd("EF037D4100");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD:
                sendStringCmd("EF037D4480");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC:
                sendStringCmd("EF037D4481");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
                sendStringCmd("EF047D450080");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
                sendStringCmd("EF047D450081");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
                sendStringCmd("EF047D450180");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
                sendStringCmd("EF047D450181");
                break;
            case VoiceCtrlContants.AIR_OPEN_AUTO:
                break;
            case VoiceCtrlContants.AIR_CLOSE_AUTO:
                break;
            case VoiceCtrlContants.AIR_INNER_CYCLE:
                sendStringCmd("EF037D4200");
                break;
            case VoiceCtrlContants.AIR_OUT_CYCLE:
                sendStringCmd("EF037D4201");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
                sendStringCmd("EF037D4701");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
                sendStringCmd("EF037D4700");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
                sendStringCmd("EF037D4801");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
                sendStringCmd("EF037D4800");
                break;
            case VoiceCtrlContants.AIR_OPEN_DUAL:
                break;
            case VoiceCtrlContants.AIR_CLOSE_DUAL:
                break;
            case VoiceCtrlContants.AIR_PALL_WIND_MODE:
                sendStringCmd("EF037D4301");
                break;
            case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
                sendStringCmd("EF037D4302");
                break;
            case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
                sendStringCmd("EF037D4303");
                break;
            case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
                sendStringCmd("EF037D4304");
                break;
            //PTC
            //空气清新系统
        }
    }
}
