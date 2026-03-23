package com.hcn.autocan.oudi.Dongfeng;

import android.content.Context;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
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

/**
 * @author wanzhicheng
 * 20190805
 * modify lwl
 * 20200819
 * 格士18款风神AX7东风风神AX7串口通信协议V2.pdf
 */
public class DF_AX7_Decoder extends CanDataBaseDecorder {
    private static final String TAG = "DF_AX7";
    CanBusData_Dongfeng mCanbusData;
    private final int TUBplus = 0x192001;
    private final int TUBsub = 0x192002;
    int [] AIR_INVISIBLE_ID= {
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_dual };

    protected CanAirWindowDisp mAirView;
    private IAir air_obj;

    private int[][] Menu  = {{ R.drawable.can_setting, R.string.main_canset }};
    private ArrayList<IMenuItem> allMenu = null;
    private ArrayList<ISettingItem> settingList_one = null;
    String state_360_1 [][]=
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open) } ,{"",""}};
    private ISettingItem settingItem1,settingItem2;
    private IMenuItem menuSetting_one;
    /////车速&转速主动上报间隔////////////
    ISettingItem item_rotation_time = new SettingItem();
    ISettingItem item_speed_time = new SettingItem();
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    public DF_AX7_Decoder(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mCanbusData = new CanBusData_Dongfeng();
        mRadarOnClick = new ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent  event) {
                switch(event.getAction())  {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl=null;
                        ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE );
                        imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);

                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right).setVisibility(View.GONE);
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set).setVisibility(View.GONE);
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setVisibility(View.GONE);
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setVisibility(View.GONE);
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setVisibility(View.GONE);
                        bt_view_change = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        bt_view_change.setVisibility(View.VISIBLE);
                        bt_view_change.setText(getStr(R.string.view_change));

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
        initSettings();
    }

    @Override
    public int[][] getMainMenuItemData() {
    	 return Menu;
    }
    
    @Override
    public void RequestData() {
		sendStringCmd("90017F");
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
    public CanBaseData getCanbusData() {
        if(mCanbusData == null)
            mCanbusData = new CanBusData_Dongfeng();
        return mCanbusData;
    }

    private byte[] airArr = null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[0]&0xFF){
            case 0x20:
                if(pData[3] == 0x00){
                    handleSWCRelease(mCurrentSWCKeyCode);
                    prekeycode = 0x00;
                }else{
                    if((pData[2]&0xFF) == 0xF1){
                        mCurrentSWCKeyCode = TUBsub;
                        for(int i=0; i<(pData[3]&0xFF); i++)
                            PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
                    }else if((pData[2]&0xFF) == 0xF2){
                        mCurrentSWCKeyCode = TUBplus;
                        for(int i=0; i<(pData[3]&0xFF); i++)
                            PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
                    }
                    handleSWCPress(pData[2]&0xFF);
                }
                break;
            case 0x23:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                readAirInfo(pData);
                airArr = pData;
                break;
            case 0x24:
                ReadRearRadar(pData);
                break;
            case 0x28:
                readDoorInfo(pData);
                break;
            case 0x30:
                readAngleInfo(pData);
                break;
            case 0x36:
                if(Util.getData(pData[2], 7) == 0x01)
                    mCanbusData.outdoortemp = "-" + Util.getData(pData[2], 0, 6) + "℃";
                else
                    mCanbusData.outdoortemp =  Util.getData(pData[2], 0, 6) + "℃";
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x6B:
                Log.e(TAG,"6B6B6B6B6B6B6B6B6B6B6B6B6B6B>>>>>>>" + size);
                readSettings(pData);
                break;
            case 0x7F:
                ReadVersionInfo(pData, size);
                break;

        }
        return false;
    }

    private void readSettings(byte[] pData){
        if (pData[0] == (byte) 0x6B) {
            settingItem1.setItemIndex(pData[2]);
            settingItem2.setItemIndex(pData[3]);
        }

        initSettings();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * 0到54 范围
     * -1 右
     * 1 左
     * @param pData
     */
    private void readAngleInfo(byte[] pData) {
        int eps =Util.get2byteToInt(pData[3], pData[2]);
        int condition = Util.getData(pData[3], 7, 7);
        Log.d(TAG, "readAngleInfo start angle=="+eps + "   "  + condition);
        int direction =0;

        if(condition == 0) {	//左
            direction = 1;

            eps = (int) Math.rint((eps/100) + 1);
            Log.d(TAG, "readAngleInfo======left============="+eps);
        }else if(condition == 1){ 		//右
            direction = -1;
            eps = (65280 - eps)/100 + 1;
            Log.d(TAG, "readAngleInfo======right============="+eps);

        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if(canActivity == null){
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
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
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;

            case 0x05:
            case 0x1A:
                 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE
                         ||  BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
                     mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                 }else{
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;

            default:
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
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mbSWCLongPress = true;
        switch (mCurrentSWCKeyCode) {
            case OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE:
                byte[] data = new byte[3];
                data[0] = (byte)0x8c;
                data[1] = 0x01;
                data[2] = 0x01;
                sendCmdToCan(data,data.length);
                break;
		default:
			break;
		}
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
    public boolean callBackOnTouch(View v, MotionEvent event) {

        return super.callBackOnTouch(v, event);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickLeft(iSettingItem);
        int currentValue_rotation = 0;
        byte cmdArr_rotation[] = new byte[3];
        cmdArr_rotation[0] = (byte) 0x89;
        cmdArr_rotation[1] = 0x01;

        int currentValue_speed = 0;
        byte cmdArr_speed[] = new byte[3];
        cmdArr_speed[0] = (byte) 0x8A;
        cmdArr_speed[1] = 0x01;

        if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_rotation_time))) {
            currentValue_rotation = item_rotation_time.getItemIndex();
            if (currentValue_rotation > 0) {
                item_rotation_time.setItemIndex(currentValue_rotation - 1);
                cmdArr_rotation[2] = (byte) (currentValue_rotation - 1);
                sendCmdToCan(cmdArr_rotation, cmdArr_rotation.length);
            }
            item_rotation_time.setShowValue("" + item_rotation_time.getItemIndex() * 100 + "ms");
            cmdArr_rotation = null;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_speed_time))) {
            currentValue_speed = item_speed_time.getItemIndex();
            if (currentValue_speed > 0) {
                item_speed_time.setItemIndex(currentValue_speed - 1);
                cmdArr_speed[2] = (byte) (currentValue_speed - 1);
                sendCmdToCan(cmdArr_speed, cmdArr_speed.length);
            }
            item_speed_time.setShowValue("" + item_speed_time.getItemIndex() * 100 + "ms");
            cmdArr_speed = null;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickRight(iSettingItem);
        int currentValue_rotation = 0;
        byte cmdArr_rotation[] = new byte[3];
        cmdArr_rotation[0] = (byte) 0x89;
        cmdArr_rotation[1] = 0x01;

        int currentValue_speed = 0;
        byte cmdArr_speed[] = new byte[3];
        cmdArr_speed[0] = (byte) 0x8A;
        cmdArr_speed[1] = 0x01;

        if(iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_rotation_time))) {
            currentValue_rotation = item_rotation_time.getItemIndex();
            if(currentValue_rotation < 255) {
                item_rotation_time.setItemIndex(currentValue_rotation + 1);
                cmdArr_rotation[2] = (byte) (currentValue_rotation + 1);
                sendCmdToCan(cmdArr_rotation, cmdArr_rotation.length);
            }
            item_rotation_time.setShowValue("" + item_rotation_time.getItemIndex()*100 + "ms");
            cmdArr_rotation = null;
        }else if(iSettingItem.getItemTitle().equals(getStr(R.string.bnr_ford_speed_time))) {
            currentValue_speed = item_speed_time.getItemIndex();
            if (currentValue_speed < 255) {
                item_speed_time.setItemIndex(currentValue_speed + 1);
                cmdArr_speed[2] = (byte) (currentValue_speed + 1);
                sendCmdToCan(cmdArr_speed, cmdArr_speed.length);
            }
            item_speed_time.setShowValue("" + item_speed_time.getItemIndex() * 100 + "ms");
            cmdArr_speed = null;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private int mTurnStartWhich;
    private int mBlind;
    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        byte[] startWhich = new byte[4];
        if(iSettingItem.getItemTitle().equals(getStr(R.string.raise_df_turn))){
            mTurnStartWhich = which;
            Log.e(TAG,"which : "  + which);
            startWhich[0] = (byte)0x8b;
            startWhich[1] = (byte)0x02;
            startWhich[2] = (byte)which;
            settingItem1.setItemIndex(mTurnStartWhich);
        }else if(getStr(R.string.raise_df_blind).equals(iSettingItem.getItemTitle())){
            mBlind = which;
            startWhich[0] = (byte)0x8b;
            startWhich[1] = (byte)0x02;
            startWhich[3] = (byte)which;
            settingItem2.setItemIndex(mBlind);
        }
        sendCmdToCan(startWhich, startWhich.length);
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void TimeChangCallBack() {
    	super.TimeChangCallBack();
    	sendTimeInfo();
    }
    
    Time time = null;
	private void sendTimeInfo() {
		time = new Time();
		time.setToNow();
		byte[] srcCmd = new byte[8];
		for (int index = 0; index < srcCmd.length; index++) {
			srcCmd[index] = 0x00;
		}
		srcCmd[0] = (byte) 0xB2;
		srcCmd[1] = (byte) 0x06;
		srcCmd[2] = (byte) (time.second*4);
		srcCmd[3] = (byte) (time.minute*4);
		srcCmd[4] = (byte) (time.hour*8);
		srcCmd[5] = (byte) (time.monthDay*8);
		srcCmd[6] = (byte) ((time.month+1)*16);
		srcCmd[7] = (byte) ((time.year - 2000)*4);
		sendCmdToCan(srcCmd, srcCmd.length);
		time = null;
	}
    
    /**==================================*/
    
    private void ReadVersionInfo(byte[] pData, int size) {
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void ReadRearRadar(byte[] pData) {
        mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarMidLevel(pData[3]);
        mRadarVedioView.mRearMidRight =getRadarMidLevel(pData[3]);
        mRadarVedioView.mRearRight =getRadarLevel(pData[4]);
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }
    
    private int getRadarLevel(int data){
        int level=8;
        Log.e(TAG,"getRadarLevel:" + data);
        switch (data) {
            case 0x00:
            case 0x01:
                level = 7;
                break;
            case 0x02:
                level = 5;
                break;
            case 0x03:
                level = 3;
                break;
            case 0x04:
                level = 1;
                break;

            default:
                break;
        }
        return level;
    }

    private int getRadarMidLevel(int data){
        int level=8;
        Log.e(TAG,"getRadarLevel:" + data);
        switch (data) {
            case 0x00:
            case 0x01:
                level = 7;
                break;
            case 0x02:
            case 0x03:
                level = 5;
                break;
            case 0x04:
                level = 2;
                break;
            case 0x05:
                level = 1;
                break;
            default:
                break;
        }
        return level;
    }
    
    int old_door_data;
    private void readDoorInfo(byte[] pData){
        mDoorView.mFront=Util.getData(pData[2],0);
        mDoorView.mRear=Util.getData(pData[2],3);
        mDoorView.mRearLeft=Util.getData(pData[2],4);
        mDoorView.mRearRight=Util.getData(pData[2],5);
        mDoorView.mFrontLeft=Util.getData(pData[2],6);
        mDoorView.mFrontRight=Util.getData(pData[2],7);
        int nIsHasOneOpen = mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0 ) {
            mDoorView.HideMsg();
        } else { 
            if(old_door_data!=Util.getData(pData[2], 2,7))
            mDoorView.RefreshWithoutTimeout();
        }
        old_door_data=Util.getData(pData[2], 2,7);
    }
    
    private void readAirInfo(byte[] pData){
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2],6)); 
        if(Util.getData(pData[2], 5) == 0) air_obj.cycleMode(2);
        else if(Util.getData(pData[2], 5) == 1) air_obj.cycleMode(1);
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.rearDisFog(Util.getData(pData[2], 1));
        air_obj.ACMax(Util.getData(pData[2], 0));
        air_obj.windMode(dealWindMode(pData[3]&0xFF));
        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[4]&0xFF);
        if((pData[5]&0xFF) == 0x01){
            air_obj.setLeftTemp( "LO");
        } else if((pData[5]&0xFF) == 0x0a){
            air_obj.setLeftTemp( "HI");
        } else{
            int temp = (pData[5]&0xFF) + 17;
            air_obj.setLeftTemp(temp+ "℃");
        }
        air_obj.setRightTemp("ONE");
        if ( CanApp.air_show ) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
    }
    
    private int dealWindMode(int data) {
        switch(data){
        case 0x01:
            return MyContants.WM_PARALLEL;
        case 0x02:
            return MyContants.WM_PARALLEL_DOWN;
        case 0x3:
            return MyContants.WM_DOWN;
        case 0x05:
            return MyContants.WM_UP;
        case 0x04:
            return MyContants.WM_UP_DOWN;
        }
        return 0;
    }

    //全景
    private ImageButton imgv=null;
    private LinearLayout layout_360_ctrl=null;
    private Button bt_view_change = null;
    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    sendStringCmd("820100");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("820101");
                    sendStringCmd("820100");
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
                bt_view_change = (Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                bt_view_change.setVisibility(View.GONE);
                break;
        }
    }

    public void sendStringCmd(String str){
        byte [] cmdArr=ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr,cmdArr.length);
    }

    private void initSettings(){
        if(settingList_one == null){
            settingList_one = new ArrayList<>();
        }else {
            settingList_one.clear();
        }
        if(allMenu == null){
            allMenu =  new ArrayList<>();
        }else {
            allMenu.clear();
        }

        if(settingItem1 == null){
            settingItem1 = new SettingItem();
        }
        if(settingItem2 == null){
            settingItem2 = new SettingItem();
        }
        if(menuSetting_one == null){
            menuSetting_one = new MenuItem();
        }
        settingItem1.setItemTitle(getStr(R.string.raise_df_turn));
        settingItem1.setItemDialogStr(state_360_1);
        settingItem1.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        settingItem2.setItemTitle(getStr(R.string.raise_df_blind));
        settingItem2.setItemDialogStr(state_360_1);
        settingItem2.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        Object rotation_time[][] = {{"0"}
                , {"000000"}};
        item_rotation_time.setItemDialogObject(rotation_time);
        item_rotation_time.setItemTitleRid(R.string.bnr_ford_rotation_time);
        item_rotation_time.setItemTitle(getStr(R.string.bnr_ford_rotation_time));
        item_rotation_time.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_rotation_time.setItemIndexMax(255);
        item_rotation_time.setItemIndexMin(0);
        item_rotation_time.setUnit("ms");
        Object speed_time[][] = {{"0"}
                , {"000000"}};
        item_speed_time.setItemDialogObject(speed_time);
        item_speed_time.setItemTitleRid(R.string.bnr_ford_speed_time);
        item_speed_time.setItemTitle(getStr(R.string.bnr_ford_speed_time));
        item_speed_time.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_speed_time.setItemIndexMax(255);
        item_speed_time.setItemIndexMin(0);
        item_speed_time.setUnit("ms");

        settingList_one = addToSettingItem(settingList_one,settingItem1);
        settingList_one = addToSettingItem(settingList_one,settingItem2);
        settingList_one = addToSettingItem(settingList_one, item_rotation_time);
        settingList_one = addToSettingItem(settingList_one, item_speed_time);
        menuSetting_one.setSettingItem(settingList_one);

        allMenu = addToMenu(allMenu, menuSetting_one);
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
}
