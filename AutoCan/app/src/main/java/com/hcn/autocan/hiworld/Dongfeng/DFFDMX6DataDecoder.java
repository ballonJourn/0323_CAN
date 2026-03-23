package com.hcn.autocan.hiworld.Dongfeng;

import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.List;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.raise.changnan.ChangAnDecoder;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class DFFDMX6DataDecoder extends CanDataBaseDecorder{

    public final static int SWITCH_TO_AIR_FRAG = 20181018;
    
    CanbusDataDFFDMX6 mCanbusData = null;
    Context mContext = null;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    int[][] mMenuItemData = {
            { R.drawable.can_info, R.string.main_carinfo },
//            { R.drawable.can_air, R.string.main_carAir },
    };
    
    public DFFDMX6DataDecoder(Context mContext) {
        super(mContext);
        // TODO Auto-generated constructor stub
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        mRadarVedioView.SetRadarDisplay(2, false);
        mCanbusData = new CanbusDataDFFDMX6();
        this.mContext = mContext;

        mRadarOnClick = new  ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {

            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        layout_360_ctrl.setVisibility(View.INVISIBLE);
                        layout_360_ctrl = null;
                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.VISIBLE);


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
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        byte[] setCarType = new byte[4];
        setCarType[0] = (byte) 0x02;
        setCarType[1] = (byte) 0x26;
        setCarType[2] = (byte) 0x26;
        setCarType[3] = (byte) 0x01;//MX6
        sendCmdToCan(setCarType, setCarType.length);
    }
    
    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        return mMenuItemData;
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if(mCanbusData == null) mCanbusData = new CanbusDataDFFDMX6();
        return mCanbusData;
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch(pData[1]& 0xFF){
            case 0x32:
                readCarInfo(pData, size);
                break;
            case 0x31:
//                readAirInfo(pData, size);
                break;
            case 0x26://车型信息
                break;
            case 0xF0:
                updateVersionInfo(mCanbusData,pData, size);
                break;
        }
        
        return false;
    }

    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void handleSWCRelease(int keycode) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
            String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub
        
    }
    /**============================================*/

    
    private void readCarInfo(byte[] pData, int size){
        mCanbusData.mRotationalSpeed = Util.get2byteToInt(pData[4], pData[5]);
        mCanbusData.mInstantSpeed = Util.get2byteToInt(pData[6], pData[7]);
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);
    }
    
    
    //不做竖屏空调内容
    private byte[] previousData = null;
    private int  preBackWindMode = 0;
    private int  preBackWindSpeed = 0;
    private int  preBackTempreture = 0x22;
    private int preClimate = 0;
    private void readAirInfo(byte[] pData, int size){
        if(previousData == null){
            previousData = pData;
        }else{
            if(Arrays.equals(previousData, pData)){
                return;
            }else{
                previousData = pData;
            }
        }
        /**=============================================**/
        if(Util.getData(pData[2], 7) ==1 && preClimate ==0){
            if(!isForeground(mContext, "CanActivity")){
                Intent i = new Intent(mContext.getApplicationContext(), CanActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                mContext.startActivity(i);
            }
            mHandler.postDelayed(new Runnable() {
                
                @Override
                public void run() {
                    NotifyUI(mCanbusData, SWITCH_TO_AIR_FRAG);
                }
            }, 500);
        }
        preClimate = Util.getData(pData[2], 7);
        /**=============================================**/
        if(Util.getData(pData[2], 6) == 1){//前座空调开关打开
            mAirView.mAutoMode = Util.getData(pData[2], 3);
            
            
        }
        /**=============================================**/
        if(Util.getData(pData[2], 4) == 1){//后座空调开关打开
            if(preBackWindMode != (pData[10]&0xFF) 
                    || preBackWindSpeed != (pData[11]&0xFF) 
                    || preBackTempreture != (pData [12]&0xFF)){//后座空调信息有变更
                //刷掉前作座空调内容
                
                //显示后座内容
                
            }
        }
        preBackWindMode = pData[10]&0xFF;
        preBackWindSpeed = pData[11]&0xFF;
        preBackTempreture = pData [12]&0xFF;
        /**=============================================**/
                
        
        /**=============================================**/
        if(CanApp.air_show){
            mAirView.Refresh();
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, 1);
    }

    @SuppressWarnings("deprecation")
    public static boolean isForeground(Context context, String className) {
        if (context == null || TextUtils.isEmpty(className))
            return false;
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> list = am.getRunningTasks(1);
//        boolean flag=false;
        for (ActivityManager.RunningTaskInfo taskInfo : list) {
            if (taskInfo.topActivity.getShortClassName().contains(className)) { // 说明它已经启动了
//                flag = true;
                return true;
            }
        }
        return false;
    }
    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub


            switch (v.getId()) {
                case R.id.camera_change: {
                    byte[] data = new byte[4];
                    data[0] = (byte) 0x02;
                    data[1] = (byte) 0xFD;
                    data[2] = (byte) 0x02;
                    data[3] = (byte) 0x02;
                     sendCmdToCan(data, data.length);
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
                    byte[] data = new byte[4];
                    data[0] = (byte) 0x02;
                    data[1] = (byte) 0xFD;
                    data[2] = (byte) 0x02;
                    data[3] = (byte) 0x03;
                    sendCmdToCan(data, data.length);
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
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DIALOG_SHOW:

                break;
            case DISMISS_ICON:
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
}
