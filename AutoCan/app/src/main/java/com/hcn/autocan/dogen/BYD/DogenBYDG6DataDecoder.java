package com.hcn.autocan.dogen.BYD;

import android.content.Context;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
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
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
/**
 * @author longwenling
 *20200512
 */
public class DogenBYDG6DataDecoder extends CanDataBaseDecorder{

    private String TAG = "DogenBYDG6DataDecoder";

    int[] AIR_VISIBLE_ID = {
            R.id.air_set_wind_mode,
    };

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int[][] mMenuItemData = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_air_set, R.string.main_carAir },
        };

    DogenBYDCanData mCanbusData = null;
    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    private FrontRadarWindow mFrontRadarView = null;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    public DogenBYDG6DataDecoder(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj.setVisibleID(AIR_VISIBLE_ID);
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);

        mRadarOnClick = new ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent  event) {
                switch(event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl).setVisibility(View.GONE);
                        mRadarVedioView.getLayout().findViewById(R.id.camera_close).setVisibility(View.GONE );
                }
            }
        });

        mCanbusData = new DogenBYDCanData();
        initSetting();
    }

    @Override
    public int[][] getMainMenuItemData() {
            return mMenuItemData;
    }
    
    @Override
    public void RequestData() {

    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null) mCanbusData = new DogenBYDCanData();
        return mCanbusData;
    }

    private byte [] airArr=null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[0] & 0xFF){
            case 0xB1:
                if(!Util.checkDiff(pData,airArr,pData[1],2)) {
                    return false;
                }
                readAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x32:
                ReadRadarInfo(pData, size);
                break;
            case 0xF0:
                if((pData[2]&0xff) >= 1 && (pData[2]&0xff) <= 4) {
                    readVersionInfo(pData, size);
                }
                break;
            case 0x33:
                readAngleInfo(pData[3], pData[2]);
                break;
            case 0x06:
                readMediaButton(pData, size);
                break;
            default:
                break;
        }
        
        return false;
    }

    /**
     * 0到54 范围 -1 右
     * 1 左 右视不显示轨迹
     *
     */
    private void readAngleInfo(byte dataH, byte dataL) {
        int eps = 0;
        int direction = 0;
        int epsTem = Util.get2byteToInt(dataH, dataL);
        if (epsTem < 8000) {
            direction = -1;
            eps = 54*(8000 - epsTem)/(8000-2512);
        } else {
            direction = 1;
            eps = 54*(epsTem - 8000)/(13011-8000);
        }
        if(eps > 54)
            eps = 54;
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    private int prekeycode = 0x00;
    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub
        if(keycode == prekeycode) return;//SWC 没有release
        prekeycode = keycode;
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch (keycode) {
        
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x08://GPS
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
        }
    }

    @Override
    public void handleSWCRelease(int keycode) {
        // TODO Auto-generated method stub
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
        // TODO Auto-generated method stub
        
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
            String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        
    }

    ISettingItem item_rear_mirror_light = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();
    private void initSetting(){
        if (item_rear_mirror_light == null) {
            item_rear_mirror_light = new SettingItem();
            String nobject[][] =
                    {{getStr(R.string.extinguish), getStr(R.string.lit_up)},
                    { "78080200000000000000", "78080100000000000000" } };
            item_rear_mirror_light.setItemDialogStr(nobject);
            item_rear_mirror_light.setItemTitle(getStr(R.string.mirror_front_light));
        }

        settingList.clear();
        settingList = addToSettingItem(settingList, item_rear_mirror_light);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);

        if (iSettingItem.getItemTitle().equals(getStr(R.string.mirror_front_light))) {
            item_rear_mirror_light.setItemIndex(which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public boolean RadioInfo() {
//        Log.d(TAG,"RadioInfo mVol="+mVol+"RadioInfoData.RadioInfo_Freq=="+RadioInfoData.RadioInfo_Freq);
        byte[] radioArr = new byte[10];
        radioArr[0] = (byte) 0x77;
        radioArr[1] = 0x08;
        radioArr[2] = 0x01;
        radioArr[3] = mVol;
        if (RadioInfoData.RadioInfo_band < 3) {
            radioArr[4] = 0x01;
        } else {
            radioArr[4] = 0x02;
        }
        radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
        radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        radioArr[7] = 0x00;
        radioArr[8] = 0x00;
        radioArr[9] = 0x00;

        sendCmdToCan(radioArr, radioArr.length);
//        Log.d(TAG,"RadioInfo radioArr="+ConvertHelper.byte2HexString(radioArr));
        radioArr = null;
        return false;
    }

    int mMode = -1;
    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        super.ModeChangCallBack(curMode, arg1);
//        Log.d(TAG,"ModeChangCallBack curMode="+curMode+"mMode pre="+mMode);
        mMode = curMode;
        byte[] data = new byte[10];
        for(int i=0;i<data.length;i++) {
            data[i] = 0x00;
        }
        data[0] = (byte) 0x77;
        data[1] = 0x08;
        switch (curMode) {
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                data[2] = (byte) 0x05;
                break;
            case AppMode.AUX:
            case AppMode.FRONT_AUX:
                data[2] = (byte) 0x04;
                break;
            case AppMode.TV:
                data[2] = (byte) 0x03;
                break;
            case AppMode.DVD:
                data[2] = (byte) 0x02;
                break;
            default:
                break;
        }
        data[3] = mVol;
        sendCmdToCan(data, data.length);
//        Log.d(TAG,"ModeChangCallBack data="+ConvertHelper.byte2HexString(data));
    }

    private byte mVol = 0;
    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
//        Log.d(TAG,"VolumeInfoChangCallBack vol="+vol);
        mVol = (byte) vol;
        ModeChangCallBack(mMode,"");
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub
        
    }
    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) return;
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
    }

    int oldMinute = 0;
    Time mTime = new Time();
    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        mTime.setToNow();
        if (oldMinute != mTime.minute) {// 一分钟发一次。分钟发生变化时才发。acc上电发一次。
            sendTimeInfo();
        }
        oldMinute = mTime.minute;
    }

    public void sendTimeInfo() {
        Calendar mCalendar=Calendar.getInstance();
        byte[] set_data = new byte[10];
        set_data[0] = (byte) 0x73;
        set_data[1] = (byte) 0x08;
        set_data[2] = (byte) 0x00;
        set_data[3] = (byte) 0x80;
        set_data[4] = (byte) (mCalendar.get(Calendar.DAY_OF_WEEK) -1);
        set_data[5] = (byte)(mCalendar.get(Calendar.MINUTE)|0x80);
        set_data[6] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
        set_data[7] = (byte) (mCalendar.get(Calendar.DATE)|0x80);
        set_data[8] = (byte) (mCalendar.get(Calendar.MONTH) + 1);
        set_data[9] = (byte) ((mCalendar.get(Calendar.YEAR)-2000)|0x80);
        sendCmdToCan(set_data, set_data.length);
    }

    /**==============================================================*/
    
    private void readVersionInfo(byte[] pData, int size) {
        String isoString = "";
        try {
            isoString = new String(pData, "ISO-8859-1");
            isoString = isoString.substring(2, 17);//
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        } 
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    int  old_outdoor_data=0;
    private void readAirInfo(byte[] pData, int size){
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3],0,2));
        air_obj.windMode(dealWindMode(Util.getData(pData[3],3,5)));

        if(Util.getData(pData[3],6,6) == 0) {   //0x00~0x0F
            if(Util.getData(pData[4],0,3) == 0) {   //0x00
                air_obj.setLeftTemp("_._");
            }else if(Util.getData(pData[4],0,3) == 1) { //0x01
                    air_obj.setLeftTemp( "Lo");
            }else { //0x02~0x0F
                air_obj.setLeftTemp(16+Util.getData(pData[4],0,3)*1.0f
                        + mServiceContext.getString(R.string.Centigrade));
            }
        }else { //0x10~0x11
            if(Util.getData(pData[4],0,3) == 0) {   //0x10
                air_obj.setLeftTemp(32.0 + mServiceContext.getString(R.string.Centigrade));
            }else {
                air_obj.setLeftTemp( "Hi");
            }
        }

        if(Util.getData(pData[5],6,6) == 0) {   //0x00~0x0F
            if(Util.getData(pData[4],4,7) == 0) {   //0x00
                air_obj.setRightTemp("_._");
            }else if(Util.getData(pData[4],4,7) == 1) { //0x01
                air_obj.setRightTemp( "Lo");
            }else { //0x02~0x0F
                air_obj.setRightTemp(16+Util.getData(pData[4],4,7)*1.0f
                        + mServiceContext.getString(R.string.Centigrade));
            }
        }else { //0x10~0x11
            if(Util.getData(pData[4],4,7) == 0) {   //0x10
                air_obj.setRightTemp(32.0 + mServiceContext.getString(R.string.Centigrade));
            }else {
                air_obj.setRightTemp( "Hi");
            }
        }

        if(Util.getData(pData[5],0,1) == 2) {
            air_obj.AC(1);
        }else {
            air_obj.AC(0);
        }
        if(Util.getData(pData[5],2,3) == 1) {
            air_obj.cycleMode(1);
        }else if(Util.getData(pData[5],2,3) == 2) {
            air_obj.cycleMode(2);
        }else if(Util.getData(pData[5],2,3) == 3) {
            air_obj.cycleMode(3);
        }
        air_obj.dual(Util.getData(pData[5],4,4));
        air_obj.rearDisFog(Util.getData(pData[5],5,5));
        air_obj.autoMode(Util.getData(pData[6],0,0));

//        if(pData[2] >= -40 && pData[2] <= 85) {
//            mCanbusData.outdoortemp = "OUT  " + pData[2];
//        }else {
//            mCanbusData.outdoortemp = "";
//            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
//            NotifyUI(mCanbusData, pData[1]);
//        }

        int outdoorTemp=pData[2];
        int outdoorData=pData[2];
        if(outdoorData!=old_outdoor_data) {
            mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
                    + mServiceContext.getString(R.string.Centigrade);
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data=outdoorData;
            return;
        }

        if ((air_obj.getPowerFlag()== 1 || air_obj.getWind_level()>0)
                && CanApp.air_show ) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }

    }

    private int dealWindMode(int data) {
        switch(data) {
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

        }
        return 0;
    }

    private void ReadRadarInfo(byte[] pData, int size) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[4]);
            mRadarVedioView.mRearMidLeft = getRadarLevel(Util.getData(pData[5],0,6));
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[6]);
            mRadarVedioView.mRearRight = getRadarLevel(Util.getData(pData[7],0,6));
            mFrontRadarView.mRearLeft = getRadarLevel(pData[4]);
            mFrontRadarView.mRearMidLeft = getRadarLevel(Util.getData(pData[5],0,6));
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[6]);
            mFrontRadarView.mRearRight = getRadarLevel(Util.getData(pData[7],0,6));

            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
//            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],4);
//            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4],4);
            mRadarVedioView.mFrontRight = getRadarLevel(Util.getData(pData[3],0,6));
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
//            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3],4);
//            mFrontRadarView.mFrontMidRight =getRadarLevel(pData[4],4);
            mFrontRadarView.mFrontRight = getRadarLevel(Util.getData(pData[3],0,6));

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }

    }

    private int getRadarLevel(int data){
        int result = 8;
        switch(data){
            case 0x00:
                result = 8;
                break;
            case 0x01:
                result = 6;
                break;
            case 0x02:
                result = 3;
                break;
            case 0x03:
                result = 1;
                break;
        }
        return result;
    }

    private void readMediaButton(byte[] pData, int size){
        if(pData[3] <= 0x01){
        	switch (pData[2]) {
            case 0x01:
            	PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
                break;
            case 0x02:
            	PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
                break;
            case 0x03:
            	PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_DOWN);
                break;
            case 0x04:
            	PerformSWCKey(OpandoraKeyIndex.KEY_SEEK_UP);
                break;
        	}
        }else {
            handleKnob(pData[2]&0xFF,pData[3]&0xFF);
        }

        if((pData[2]&0xff) == 0x05) {
            PerformSWCKey(OpandoraKeyIndex.KEY_POWER);
        }else if((pData[2]&0xff) == 0x06) {
            PerformSWCKey(OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE);
        }
    }

    private void handleKnob(int knobcode, int  num){
        switch(knobcode){
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                break;
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
                break;
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
                break;
            default:
                mCurrentSWCKeyCode = 0x00;
                return;
        }
        for(int i=0; i < num; i++){
            PerformSWCKey(mCurrentSWCKeyCode);
        }
        mCurrentSWCKeyCode = 0x00;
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

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[8];
        cmdByte[0] = (byte) 0x71;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = (byte) 0x00;
        cmdByte[3] = (byte) 0x00;

        switch (v.getId()) {
            case R.id.air_set_auto:
                cmdByte[2] = 0x01;
                break;
            case R.id.air_set_dual:
                cmdByte[2] = 0x02;
                break;
            case R.id.air_set_cycle_btn:
                cmdByte[2] = 0x03;
                break;
            case R.id.air_set_fornt_heat:
                cmdByte[2] = 0x04;
                break;
            case R.id.air_set_back_heat:
                cmdByte[2] = 0x05;
                break;
            case R.id.air_set_fan_add:
                cmdByte[2] = 0x06;
                break;
            case R.id.air_set_fan_dec:
                cmdByte[2] = 0x07;
                break;
            case R.id.air_set_ac:
                cmdByte[2] = 0x08;
                break;
            case R.id.air_set_air_off_on:
                cmdByte[2] = 0x09;
                break;
            case R.id.air_set_wind_mode:
                cmdByte[2] = 0x0B;
                break;
            case R.id.air_set_wind_palle:
                cmdByte[2] = 0x21;
                break;
            case R.id.air_set_wind_down:
                cmdByte[2] = 0x22;
                break;
            case R.id.air_set_wind_up:
                cmdByte[2] = 0x23;
                break;
            case R.id.air_set_left_t_add:
                cmdByte[2] = 0x0C;
                break;
            case R.id.air_set_left_t_dec:
                cmdByte[2] = 0x0D;
                break;
            case R.id.air_set_right_t_add:
                cmdByte[2] = 0x0E;
                break;
            case R.id.air_set_right_t_dec:
                cmdByte[2] = 0x0F;
                break;

            default:
                break;

        }
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            cmdByte[3] = 0x01;
        }else if (event.getAction() == MotionEvent.ACTION_UP) {
            cmdByte[3] = 0x00;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }
        return super.callBackOnTouch(v, event);
    }

    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    int mAccOnOff = 1;
    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
        mAccOnOff = AccOn;
    }

    private LinearLayout layout_360_ctrl=null;
    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            byte cmdByte[] = new byte[10];
            cmdByte[0] = (byte) 0xF5;
            cmdByte[1] = (byte) 0x08;
            cmdByte[2] = (byte) mAccOnOff;
            cmdByte[4] = (byte) 0x00;
            cmdByte[5] = (byte) 0x80;
            cmdByte[6] = (byte) 0x00;
            cmdByte[7] = (byte) 0x80;
            cmdByte[8] = (byte) 0x00;
            cmdByte[9] = (byte) 0x80;
            switch (v.getId()) {
                case R.id.btn_hide_right_radar:
                    cmdByte[3] = (byte) 0x90;
                    sendCmdToCan(cmdByte, cmdByte.length);
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    cmdByte[3] = (byte) 0x81;
                    sendCmdToCan(cmdByte, cmdByte.length);
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                default:
                    break;
            }
        }
    }

    @Override
    public void dealAirSet() {
            if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
                CanApp.GetInstance().getActivity().finish();
            } else {
                Util.goToFragment(mServiceContext,
                        Fragment_AirSetMondeo.class.getName()); //实现反控的空调fragment
            }
    }
    
}
