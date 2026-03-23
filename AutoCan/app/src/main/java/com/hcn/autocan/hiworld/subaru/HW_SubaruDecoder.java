package com.hcn.autocan.hiworld.subaru;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanMessageWindow;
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
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.luzheng.Bentley.LZ_Bentley_Decoder;
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaPowerFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * @Author: yuhaifeng
 * Date: 2023/06/14
 * Description:
 * LMP001 铃木全兼容
 */
public class HW_SubaruDecoder extends CanDataBaseDecorder {

    private final String TAG = "KaWeiDecoder";

    private CanBaseData mCanbusData;
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;

    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    int[][] Menu = {
			{ R.drawable.can_eq, R.string.main_caneq },
            {R.drawable.can_air, R.string.main_carAir},
    };

    int[] Air_Visible={
            R.id.air_set_sync,
            R.id.air_set_ac_max,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_mode_add,
            R.id.air_set_mode_sub,
            R.id.air_set_wind_mode_right,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down
    };

    int[] Air_InVisible={
            R.id.air_set_dual,
    };
    public HW_SubaruDecoder(Context mContext) {
        super(mContext);
        if (mCanbusData == null) {
            mCanbusData = getCanbusData();
        }

        air_obj = new AIR();
        air_obj.setVisibleID(Air_Visible);
        air_obj.setInvisibleID(Air_InVisible);

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        initEQ();
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarOnClick = new SubaruRadarOnClick();
        mRadarVedioView.SetRadarDisplay(0, true);
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent  event) {
                switch(event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        init360View();
                        int mDownX = (int) (event.getX() / Util.getResolutionX() * 1024);
                        int mDownY = (int) (event.getY() / Util.getResolutionY() * 1000);
                        byte[] dataDown = new byte[8];
                        dataDown[0] = 0x06;
                        dataDown[1] = (byte) 0x2C;
                        dataDown[2] = 0x01;
                        dataDown[3] = (byte) (mDownX >> 8);
                        dataDown[4] = (byte) (mDownX & 0xff);
                        dataDown[5] = (byte) (mDownY >> 8);
                        dataDown[6] = (byte) (mDownY & 0xff);
                        dataDown[7] = 0x00;
                        sendCmdToCan(dataDown, dataDown.length);
                        break;
                    case MotionEvent.ACTION_MOVE:

                        break;
                    case MotionEvent.ACTION_UP:
                        int mX = (int) (event.getX() / Util.getResolutionX() * 1024);
                        int mY = (int) (event.getY() / Util.getResolutionY() * 1000);
                        byte[] data = new byte[8];
                        data[0] = 0x06;
                        data[1] = (byte) 0x2C;
                        data[2] = 0x00;
                        data[3] = (byte) (mX >> 8);
                        data[4] = (byte) (mX & 0xff);
                        data[5] = (byte) (mY >> 8);
                        data[6] = (byte) (mY & 0xff);
                        sendCmdToCan(data, data.length);
                        break;
                }

            }
        });

        //发送车型 0x24
        mHandler.postDelayed(
                new Runnable() {
                    @Override
                    public void run() {
                        byte[] cmd = new byte[4];
                        cmd[0] = 0x02;
                        cmd[1] = 0x24;
                        cmd[3] = 0x51;
                        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_SRUBA_23FORESTER){
                            cmd[2] = 0x01;
                        }
                        sendCmdToCan(cmd, cmd.length);
                    }
                }
                , 2000);
    }

    private void init360View() {
        layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
        layout_360_ctrl.setVisibility(View.VISIBLE);
        layout_360_ctrl=null;
        ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
        camera_close.setVisibility(View.VISIBLE);

        Button btn_temp;
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
        btn_temp.setVisibility(View.GONE);
        btn_temp.setText(R.string.str_baic_front);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
        btn_temp.setVisibility(View.GONE);
        btn_temp.setText(R.string.str_baic_rear);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
        btn_temp.setVisibility(View.GONE);
        btn_temp.setText(R.string.str_baic_left);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
        btn_temp.setVisibility(View.GONE);
        btn_temp.setText(R.string.str_baic_right);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
        btn_temp.setVisibility(View.GONE);
        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
        btn_temp.setVisibility(View.GONE);
        btn_temp = null;

        myHandler.removeMessages(DISMISS_ICON);
        myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
    }

    private  ImageButton imgv=null;
    private LinearLayout layout_360_ctrl=null;
    class SubaruRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.camera_close:
                    handle360Video(false);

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

    private static final int DISMISS_ICON=2;
    @SuppressLint("HandlerLeak")
    private Handler myHandler =new Handler(){
        @Override
        public void handleMessage(Message msg) {

            switch(msg.what){
                case DISMISS_ICON:
                    layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                    layout_360_ctrl.setVisibility(View.GONE);
                    layout_360_ctrl=null;

                    ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                    camera_close.setVisibility(View.GONE);

                    camera_close=null;
                    break;
            }
        };
    };

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null){
            mCanbusData = new CanBaseData() {
            };
        }
        return mCanbusData;
    }
    private UIEQDataInfo mEqDataInfo=null;

    public void initEQ(){
        mEqDataInfo = new UIEQDataInfo();
        mEqDataInfo.m_bHaveSurroundSound = false;
        mEqDataInfo.m_bHaveSpeedOfLinkage=false;
        mEqDataInfo.m_bHaveBoom = true;
        mEqDataInfo.m_bMaxBoom = 10; //环绕音量
        mEqDataInfo.title_boom = getStr(R.string.bnr_nissan_hr_volume);//环绕音量
        mEqDataInfo.m_bHaveReset = false;
        mEqDataInfo.m_bMaxCurrVol = 40;
        mEqDataInfo.m_bMaxTre = 10;
        mEqDataInfo.m_bMaxMid = 10;
        mEqDataInfo.m_bMaxBass = 10;
        mEqDataInfo.m_bMaxBalance = 11;//前后，左右
        mEqDataInfo.setOnClickInterface(new EqPageOnClick());
    }
    @Override
    public Object getPageDataInfo() {
        // TODO Auto-generated method stub
        if(mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
        }
        return mEqDataInfo;
    }
    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
        @Override
        public void onClick(View v) {
            byte[] eqArr=new byte[4];
            eqArr[1]=(byte)0xAD;
            eqArr[0]=0x02;
            eqArr[2]=0x00;
            eqArr[3]=0x00;

            switch(v.getId()){
                case R.id.btn_boom_add:
                    mEqDataInfo.m_bBoom ++;
                    eqArr[2]=0x08;
                    eqArr[3]= (byte) 0x01;
                    break;
                case R.id.btn_boom_sub:
                    mEqDataInfo.m_bBoom --;
                    eqArr[2]=0x08;
                    eqArr[3]= (byte) 0xff;
                    break;
                case R.id.btn_vol_add:
                    if(mEqDataInfo.m_bCurrVol < 40) {
                        mEqDataInfo.m_bCurrVol=(byte) (mEqDataInfo.m_bCurrVol+1);
                    }
                    eqArr[2]=0x01;
                    eqArr[3]=0x01;
                    break;
                case R.id.btn_vol_sub:
                    if(mEqDataInfo.m_bCurrVol > 0) {
                        mEqDataInfo.m_bCurrVol=(byte) (mEqDataInfo.m_bCurrVol-1);
                    }
                    eqArr[2]=0x01;
                    eqArr[3]= (byte) 0xff;
                    break;
                case R.id.btn_balance_left:
                    if(mEqDataInfo.m_bBal > 0) {
                        mEqDataInfo.m_bBal--;
                    }
                    eqArr[2]=0x02;
                    eqArr[3]= (byte) 0xff;
                    break;
                case R.id.btn_balance_right:
                    if(mEqDataInfo.m_bBal < 14) {
                        mEqDataInfo.m_bBal++;
                    }
                    eqArr[2]=0x02;
                    eqArr[3]= (byte) 0x01;
                    break;
                case R.id.btn_balance_down:
                    if(mEqDataInfo.m_bFad < 14) {
                        mEqDataInfo.m_bFad++;
                    }
                    eqArr[2]=0x03;
                    eqArr[3]= (byte) 0x01;
                    break;
                case R.id.btn_balance_up:
                    if(mEqDataInfo.m_bFad > 0) {
                        mEqDataInfo.m_bFad--;
                    }
                    eqArr[2]=0x03;
                    eqArr[3]= (byte) 0xff;
                    break;
                case R.id.btn_bass_add:
                    if(mEqDataInfo.m_bBass < 14) {
                        mEqDataInfo.m_bBass++;
                    }
                    eqArr[2]=0x04;
                    eqArr[3]=0x01;
                    break;
                case R.id.btn_bass_sub:
                    if(mEqDataInfo.m_bBass > 0) {
                        mEqDataInfo.m_bBass--;
                    }
                    eqArr[2]=0x04;
                    eqArr[3]= (byte) 0xff;
                    break;
                case R.id.btn_mid_add:
                    if(mEqDataInfo.m_bMid < 14) {
                        mEqDataInfo.m_bMid++;
                    }
                    eqArr[2]=0x05;
                    eqArr[3]=0x01;
                    break;
                case R.id.btn_mid_sub:
                    if(mEqDataInfo.m_bMid > 0) {
                        mEqDataInfo.m_bMid--;
                    }
                    eqArr[2]=0x05;
                    eqArr[3]= (byte) 0xff;
                    break;
                case R.id.btn_treb_add:
                    if(mEqDataInfo.m_bTre < 14) {
                        mEqDataInfo.m_bTre++;
                    }
                    eqArr[2]=0x06;
                    eqArr[3]=0x01;
                    break;
                case R.id.btn_treb_sub:
                    if(mEqDataInfo.m_bTre > 0) {
                        mEqDataInfo.m_bTre--;
                    }
                    eqArr[2]=0x06;
                    eqArr[3]= (byte) 0xff;
                    break;
            }
            sendCmdToCan(eqArr,eqArr.length);
        }
    }
    private void reaEqInfo(byte[] pData){
        mEqDataInfo.m_bCurrVol=pData[2];
        mEqDataInfo.m_bBal= (byte) (pData[3]+5);
        mEqDataInfo.m_bFad=(byte) (pData[4]+5);
        mEqDataInfo.m_bBass=(byte) (pData[5]+5);
        mEqDataInfo.m_bMid=(byte) (pData[6]+5);
        mEqDataInfo.m_bTre=(byte) (pData[7]+5);
//        mEqDataInfo.m_bBoom=(byte) (pData[9]+5);
        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
        if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class
                    .getName());
        }
    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }

    @Override
    public void RequestData() {
        byte[] RequestData = new byte[5];
        RequestData[0] = 0x03;
        RequestData[1] = (byte) 0x6A;
        RequestData[2] = 0x05;
        sendCmdToCan(RequestData, RequestData.length);
    }

    private byte[] airArr = null;
    private byte[] radar_arr=null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[1] & 0xFF) {
            case 0x11:
                if ((pData[5] & 0xFF) == 0x01) {
                    handleSWCPress(pData[4] & 0xFF);
                } else {
                    handleSWCRelease(mCurrentSWCKeyCode);
                    prekeycode = 0x00;
                }
                readDoorInfo(pData,size);
                readAngleInfo(pData[8],pData[9]);
                break;
            case 0xF0:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            case 0xE8:
                read360Info(pData, size);
                break;
            case 0x31:
                readAirInfo(pData);
                break;
            case 0xA6:
                reaEqInfo(pData);
                break;
        }
        return false;
    }

    private void readAirInfo(byte[] pData){
        air_obj.airPower(Util.getData(pData[2],6));
        air_obj.ACMax(Util.getData(pData[2],5));
        air_obj.BigAuto(Util.getData(pData[2],3));
        air_obj.Sync(Util.getData(pData[2],2));
        air_obj.AC(Util.getData(pData[3],6));
        if (Util.getData(pData[3],4)==0){
            air_obj.cycleMode(2);
        }else if (Util.getData(pData[3],4)==1){
            air_obj.cycleMode(1);
        }
        air_obj.rearDisFog(Util.getData(pData[4],5));
        air_obj.frontDisFog(Util.getData(pData[4],4));
        air_obj.rightChairHeat(Util.getData(pData[4],2,3));
        air_obj.leftChairHeat(Util.getData(pData[4],0,1));
        air_obj.rightChairWind(Util.getData(pData[5],6,7));
        air_obj.leftChairWind(Util.getData(pData[5],4,5));
        air_obj.windMode(getWindMode(Util.getData(pData[6],0,3)));
        air_obj.setWindModeRight(getWindMode(Util.getData(pData[6],4,7)));
        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[7]);
        byte leftTemp=pData[8];
        byte rightTemp=pData[9];
        if (leftTemp==(-2)){
            air_obj.setLeftTemp("Low_Temp");
        }else if (leftTemp==(-1)){
            air_obj.setLeftTemp("High_Temp");
        }else {
            air_obj.setLeftTemp(leftTemp*0.5+mServiceContext.getString(R.string.Centigrade));
        }

        if (rightTemp==(-2)){
            air_obj.setRightTemp("Low_Temp");
        }else if (rightTemp==(-1)){
            air_obj.setRightTemp("High_Temp");
        }else {
            air_obj.setRightTemp(rightTemp*0.5+mServiceContext.getString(R.string.Centigrade));
        }

        mCanbusData.outdoortemp=(pData[13]*0.5-40)+mServiceContext.getString(R.string.Centigrade);

        if (Util.getData(pData[2],7)==1&&CanApp.air_show&&(air_obj.getPowerFlag()==1||air_obj.getWind_level()>0)){
            if (mAirView.getShow()){
                mAirView.HideMsg();
            }
            mAirView.Refresh();
        }else {
            if (mAirView.getShow()){
                mAirView.HideMsg();
            }
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData,0);
    }


    private int getWindMode(int mode){
        int windMode=0;
        switch (mode){
            case 0x01:
                windMode= MyContants.WM_AUTO;
                break;
            case 0x02:
                windMode= MyContants.WM_MAX_FRONT;
                break;
            case 0x03:
                windMode= MyContants.WM_DOWN;
                break;
            case 0x05:
                windMode= MyContants.WM_PARALLEL_DOWN;
                break;
            case 0x06:
                windMode= MyContants.WM_PARALLEL;
                break;
            case 0x0B:
                windMode= MyContants.WM_UP;
                break;
            case 0x0C:
                windMode= MyContants.WM_UP_DOWN;
                break;
            case 0x0D:
                windMode= MyContants.WM_UP_PARALLEL;
                break;
            case 0x0E:
                windMode= MyContants.WM_UP_PARALLEL_DOWN;
                break;
        }
        return windMode;
    }

    /**
     * @param pData
     * @param size
     */
    private void read360Info(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if ( (pData[5] & 0xff) == 0) {
            handle360Video(false);
        } else {
            handle360Video(true);
        }
    }

    int old_door_data;
    private void readDoorInfo(byte[] pData, int size) {
        mDoorView.mFrontLeft = Util.getData(pData[6], 6);
        mDoorView.mFrontRight = Util.getData(pData[6], 7);
        mDoorView.mRearLeft = Util.getData(pData[6], 4);
        mDoorView.mRearRight = Util.getData(pData[6], 5);
        mDoorView.mRear = Util.getData(pData[6], 3);
        mDoorView.mFront = Util.getData(pData[6], 2);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;

        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[6], 2, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[6], 2, 7);
    }

    private int prekeycode = 0x00;
    @Override
    public void handleSWCPress(int keycode) {
        if (keycode == prekeycode) {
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
                mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x08:
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x0F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
        }
    }

    @Override
    public void handleSWCLongPress() {
        // TODO Auto-generated method stub
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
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
        if (keycode == OpandoraKeyIndex.KEY_POWER) {
            keycode = OpandoraKeyIndex.KEY_MUTE;
        }
        if (keycode != 0x00) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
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
    }

    private void readAngleInfo(byte high, byte low) {
        int direction = -1;
        int eps = Util.get2byteToInt(high, low);
        if (Util.getData(high, 7) == 1) {
            direction = 1;
            eps = 65536 - eps;
        }
        eps /= 10;
        if (eps > 54) {
            eps = 54;
        }
        if (CanRadarVedioWindow.getInst() != null) {
            CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
        }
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

    @Override
    public void deal360() {
        sendStringCmd("03FAFF0601");
        sendStringCmd("03FAFF0600");
        handle360Video(true);
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte[] airCmd=new byte[4];
        airCmd[0]=0x02;
        airCmd[1]=0x3D;
        airCmd[2]=0x00;
        airCmd[3]=0x00;
        switch (v.getId()){
            case R.id.air_set_air_off_on:
                airCmd[2]=0x01;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_ac:
                airCmd[2]=0x02;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_sync:
                airCmd[2]=0x03;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_auto:
                airCmd[2]=0x04;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_fornt_heat:
                airCmd[2]=0x05;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_back_heat:
                airCmd[2]=0x06;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_cycle_btn:
                airCmd[2]=0x07;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_wind_up:
                airCmd[2]=0x08;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_wind_palle:
                airCmd[2]=0x09;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_wind_down:
                airCmd[2]=0x0A;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_fan_add:
                airCmd[2]=0x0B;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_fan_dec:
                airCmd[2]=0x0C;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_left_t_add:
                airCmd[2]=0x0D;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_left_t_dec:
                airCmd[2]=0x0E;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_right_t_add:
                airCmd[2]=0x0F;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_right_t_dec:
                airCmd[2]=0x10;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_left_heat:
                airCmd[2]=0x11;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_right_heat:
                airCmd[2]=0x12;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_mode_add:
                airCmd[2]=0x15;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_mode_sub:
                airCmd[2]=0x16;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_left_chair_wind:
                airCmd[2]=0x17;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_right_chair_wind:
                airCmd[2]=0x18;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_wind_pall_down:
                airCmd[2]=0x1B;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_wind_up_down:
                airCmd[2]=0x1C;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_ac_max:
                airCmd[2]=0x1E;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
            case R.id.air_set_wind_mode_right:
                airCmd[2]=0x24;
                if (event.getAction()==MotionEvent.ACTION_DOWN){
                    airCmd[3]=0x01;
                }else if (event.getAction()==MotionEvent.ACTION_UP){
                    airCmd[3]=0x00;
                }
                break;
        }
        if (event.getAction()!=MotionEvent.ACTION_MOVE){
            sendCmdToCan(airCmd,airCmd.length);
        }
        return super.callBackOnTouch(v, event);
    }
}
