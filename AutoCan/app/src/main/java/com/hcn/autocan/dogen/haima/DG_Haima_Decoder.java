package com.hcn.autocan.dogen.haima;

import android.content.Context;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;

/**
 * 道骏协议：海马 v01.10
 * @author longwenling
 *20200610
 */
public class DG_Haima_Decoder extends CanDataBaseDecorder{

    private String TAG = "DG_Haima_Decoder";

    DG_Haima_CanbusData mCanbusData = null;
    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    private FrontRadarWindow mFrontRadarView = null;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    public DG_Haima_Decoder(Context mContext) {
        super(mContext);
        air_obj = new AIR();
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
                        if(CanApp.getCanBusType() != AutoCanBusType.eCBT_DG_HAIMA_S5) return;
                        mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl).setVisibility(View.VISIBLE);
                        mRadarVedioView.getLayout().findViewById(R.id.camera_close).setVisibility(View.GONE );
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setVisibility(View.GONE);
                        Button btn = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn.setText("BVS");
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setVisibility(View.GONE);
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setVisibility(View.GONE);
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right).setVisibility(View.GONE);
                        mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set).setVisibility(View.GONE);
                }
                mHandler.removeMessages(DISMISS_ICON);
                mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
            }
        });

        mCanbusData = new DG_Haima_CanbusData();
    }

    @Override
    public int[][] getMainMenuItemData() {
            return null;
    }
    
    @Override
    public void RequestData() {

    }

    @Override
    public CanBaseData getCanbusData() {
        if(mCanbusData == null) mCanbusData = new DG_Haima_CanbusData();
        return mCanbusData;
    }

    private byte [] airArr=null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[0] & 0xFF){
            case 0x01:
                if(!Util.checkDiff(pData,airArr,pData[1],2)) {
                    return false;
                }
                readAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x03:      //前后雷达
                ReadRadarInfo(pData, size);
                break;
            case 0x30:
                updateVersionInfo(mCanbusData,pData,size);
                break;
            case 0x02:
                readAngleInfo(pData, size);
                break;
            case 0x04:  //不做
            case 0x05:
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
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        if (Util.getData(pData[2],7,7) == 1) {
            direction = -1;
            eps = (54*(Util.get1byteToShort(0xFF)-Util.get1byteToShort(pData[2])))
                    /(Util.get1byteToShort(0xFF) - Util.get1byteToShort(0x9D));
        } else {
            eps = (pData[2]*54)/(0x5f);
            direction = 1;
        }
//        Log.d(TAG,"readAngleInfo eps=="+eps);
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

    private static final int DISMISS_ICON = 2;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DISMISS_ICON:
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;
                mRadarVedioView.getLayout().findViewById(R.id.camera_close).setVisibility(View.GONE );
                mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front).setVisibility(View.GONE);
                mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear).setVisibility(View.GONE);
                mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left).setVisibility(View.GONE);
                mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right).setVisibility(View.GONE);
                mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right).setVisibility(View.GONE);
                mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set).setVisibility(View.GONE);
                break;
        }
    }


    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
            String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
    }

    @Override
    public boolean RadioInfo() {
        return false;
    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        super.ModeChangCallBack(curMode, arg1);
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub
        
    }

    private void readAirInfo(byte[] pData, int size){
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[2],0,3));
        air_obj.windMode(dealWindMode(Util.getData(pData[2],4,7)));
        air_obj.setLeftTemp(getAirTemp(Util.getData(pData[3],1,6),Util.getData(pData[3],0,0)));
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_DG_HAIMA_S7) {
            air_obj.setRightTemp("_._");
        }else {
            air_obj.setRightTemp(getAirTemp(Util.getData(pData[4],1,6),Util.getData(pData[4],0,0)));
        }
        if(Util.getData(pData[5],0,1) == 1) {
            air_obj.AC(0);
        }else if(Util.getData(pData[5],0,1) == 2) {
            air_obj.AC(1);
        }
        if(Util.getData(pData[5],2,3) == 1) {
            air_obj.cycleMode(1);
        }else if(Util.getData(pData[5],2,3) == 2) {
            air_obj.cycleMode(2);
        }else if(Util.getData(pData[5],2,3) == 3) {
            air_obj.cycleMode(3);
        }
        air_obj.frontDisFog(Util.getData(pData[5],4,4));
        air_obj.dual(Util.getData(pData[5],5,5));
        air_obj.autoMode(Util.getData(pData[5],6,6));
        air_obj.rearDisFog(Util.getData(pData[5],7,7));

        if ((air_obj.getPowerFlag()== 1 || air_obj.getWind_level()>0)
                && CanApp.air_show ) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }

    }

    private String getAirTemp(int data,int hasPoint) {
        String tTemp = "_._";
        if(data == 0) {
            tTemp = "_._";
        }else if(data == 1) {
            tTemp = "LO";
        }else if(data == 63) {
            tTemp = "HI";
        }else {
            if (hasPoint == 0) {
                tTemp = data*1.0f +  "℃";
            } else {
                tTemp = data*1.0f + 0.5 + "℃";
            }
        }
        return tTemp;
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
        mRadarVedioView.mRearLeft = getRadarLevel(pData[6]);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[7]);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[8]);
        mRadarVedioView.mRearRight = getRadarLevel(pData[9]);
        mFrontRadarView.mRearLeft = getRadarLevel(pData[6]);
        mFrontRadarView.mRearMidLeft = getRadarLevel(pData[7]);
        mFrontRadarView.mRearMidRight = getRadarLevel(pData[8]);
        mFrontRadarView.mRearRight = getRadarLevel(pData[9]);

        mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
        mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
        mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3]);
        mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4]);
        mFrontRadarView.mFrontRight = getRadarLevel(pData[5]);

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
            switch (v.getId()) {
                case R.id.crtl_360_rear:
                    sendStringCmd("82021101");
                    sendStringCmd("82021100");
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
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

}
