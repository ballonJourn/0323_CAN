package com.hcn.autocan.oudi.Dongfeng;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import java.io.UnsupportedEncodingException;

public class DF_17_580_370Decoder extends CanDataBaseDecorder {
    private static final String TAG = "DF";
    CanBusData_Dongfeng mCanbusData;
    private boolean mIs360 = false;
    private final int TUBplus = 0x192001;
    private final int TUBsub = 0x192002;
    int [] AIR_INVISIBLE_ID= {
            R.id.air_set_ac_max,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_dual };

    protected CanAirWindowDisp mAirView;
    private IAir air_obj;

    int[][] Menu  = {{ R.drawable.can_air, R.string. main_carAir }};

    public DF_17_580_370Decoder(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mCanbusData = new CanBusData_Dongfeng();
    }

    @Override
    public int[][] getMainMenuItemData() {
    	 if(CanApp.getCanBusType()==AutoCanBusType.eCBT_OUDI_DONGFENG_580_370){
    		 return Menu;
    	 }
    	 return null;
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
            case 0x21:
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
            case 0x24:
            	  ReadRearRadarFor3(pData);
                break;
            case 0x25:
                ReadRearRadar(pData);
                break;
            case 0x28:
                readDoorInfo(pData, size);
                break;
            case 0x23:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                readAirInfo(pData);
                airArr = pData;

                break;
            case 0x36:
                if(Util.getData(pData[2], 7) == 0x01)
                    mCanbusData.outdoortemp = "-" + Util.getData(pData[2], 0, 6) + "℃";
                else
                    mCanbusData.outdoortemp =  Util.getData(pData[2], 0, 6) + "℃";
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x7F:
                ReadVersionInfo(pData, size);
                break;
            case 0x30:
                readAngleInfo(pData, size);
                break;
        }
        return false;
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *  最左 0x35F6 中间 0x1E8A 最右 0x07F6
     * @param
     */
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        float temp = ((pData[2] & 0xFF) << 8) | (pData[3] & 0xFF);
        if (temp <= 0x35f6 && temp > 0x1E8A) {
            direction = 1;
            eps = (int) ((temp - 0x1E8A) / (0x35F6 - 0x1E8A) * 54);
        } else if (temp < 0x1E8A && temp >= 0x07F6) {
            direction = -1;
            eps = (int) ((0x1E8A - temp) / (0x1E8A - 0x07F6) * 54);
        }
        if (eps > 54 || temp > 0x35f6 || temp < 0x07F6)
            eps = 54;
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    private void ReadRearRadarFor3(byte[] pData) {
    	   mRadarVedioView.mRearLeft = getRadarLevelForDis(pData[2]);
           mRadarVedioView.mRearMidLeft = getRadarLevelForDis(pData[2]);
           mRadarVedioView.mRearMidRight =getRadarLevelForDis(pData[3]);
           mRadarVedioView.mRearRight =getRadarLevelForDis(pData[3]);
           if (mRadarVedioView.getShow()) {
               mRadarVedioView.RefreshUpdata();
           }
	}

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if(canActivity == null){
            return;
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName()); //空调反控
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
	private int getRadarLevelForDis(byte data ) {
		int radarData = data & 0xff;
		int level_temp = 8;
       if(radarData>=0 && radarData<=17) {
           level_temp=7;
        }else if(radarData>17 && radarData<=47) {
            level_temp=6;
        }else if(radarData>47&&radarData<=65) {
            level_temp=5;
        }else if(radarData>65 && radarData<=80) {
            level_temp=4;
        }else if(radarData>80 && radarData<=95) {
            level_temp=3;
        }else if(radarData>95 && radarData<=110) {
            level_temp=2;
        }else if(radarData>110 && radarData<=120) {
            level_temp=1;
        }else {
            level_temp=8;
        }
		return level_temp;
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
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_STEP_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x19:
                break;
            case 0x1B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                break;
            case 0x1C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x1D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x1E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x1F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x20:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
                break;
            case 0x24:
                if(mIs360) mIs360 = true;
                else mIs360 = false;
                handle360Video(mIs360);
                break;
            case 0x32:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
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
        case OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE:
			PerformSWCKey(OpandoraKeyIndex.KEY_POWER,
					CallbackConstant.KeyStatus.KeyLongPress);
			break;
		case OpandoraKeyIndex.KEY_CALL_ON:// 长按为挂电话
			PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
			break;
		case OpandoraKeyIndex.KEY_MODE:// 长按切源为进设置
            PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
            break;
		case Besturn16B50Decoder.SHORT_PRESS_RPT:// 长按RPT进导航
            PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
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

    private int volStateBefore = -1;
    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
    }

    @Override
    public void eqBalanceInfoChang() {
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
         byte cmdByte[] = new byte[4];
         cmdByte[0]=(byte) 0x83;
         cmdByte[1]=0x02;
         cmdByte[2]=0x00;
         cmdByte[3]=0x00;

        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0xa8;
                    cmdByte[3] = (byte)0x01;
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte)0xa3;
                    int mode = air_obj.getWindMode();
                    if(mode == 0x04){
                        cmdByte[3]=(byte)0x00;
                    }else if(mode == 0x00){
                        cmdByte[3] = (byte)0x01;
                    }else if(mode == 0x01){
                        cmdByte[3] = (byte)0x02;
                    }else if (mode == 0x02){
                        cmdByte[3] = (byte)0x03;
                    }else if(mode == 0x03){
                        cmdByte[3] = (byte)0x04;
                    }
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte)0xa9;
                    if(air_obj.getAutoMode() == 0x00){
                        cmdByte[3] = (byte)0x01;
                    }else {
                        cmdByte[3] = (byte)0x00;
                    }
                }
                break;
            case R.id.air_set_fornt_heat:
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte)0xa5;
                    if(air_obj.getCycleMode() == 0x00){
                        cmdByte[3] = 0x01;
                    }else {
                        cmdByte[3] = 0x00;
                    }
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte)0xa4;
                    if(air_obj.getACFlag() == 0x00){
                        cmdByte[3] = 0x01;
                    }else {
                        cmdByte[3] = 0x00;
                    }
                }
                break;
            case R.id.air_set_back_heat:
                if(event.getAction()==MotionEvent.ACTION_DOWN){
                    cmdByte[2]= (byte) 0xa7;
                    if(air_obj.getRearDisFog() == 0x00){
                        cmdByte[3] = 0x01;
                    }else {
                        cmdByte[3] = 0x00;
                    }
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0xa0;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0xa0;
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte)0xa1;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte)0xa1;
                    cmdByte[3] = 0x00;
                }
            break;

        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
        }
        return super.callBackOnTouch(v, event);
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
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight =getRadarLevel(pData[4]);
        mRadarVedioView.mRearRight =getRadarLevel(pData[5]);
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }
    
    private int getRadarLevel(int data){
        int level=8;
        switch (data) {
            case 0:
            case 1:
                level = 7;
                break;
            case 2:
            case 3:
                level = 6;
                break;
            case 4:
                level = 5;
                break;
            case 5:
                level = 4;
                break;
            case 6:
                level = 3;
                break;
            case 7:
            case 8:
                level = 2;
                break;
            case 9:
            case 10:
                level = 1;
                break;
            default:
                level = 8;
                break;
        }
        return level;
    }
    
    int old_door_data;
    private void readDoorInfo(byte[] pData, int size){
        mDoorView.mFront=Util.getData(pData[2],2);
        mDoorView.mRear=Util.getData(pData[2],3);
        mDoorView.mRearLeft=Util.getData(pData[2],4);
        mDoorView.mRearRight=Util.getData(pData[2],5);
        mDoorView.mFrontLeft=Util.getData(pData[2],6);
        mDoorView.mFrontRight=Util.getData(pData[2],7);
        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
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
        if(Util.getData(pData[2], 5) == 0)
            air_obj.cycleMode(2);
        else if(Util.getData(pData[2], 5) == 1)
            air_obj.cycleMode(1);
        air_obj.setPTC(Util.getData(pData[2], 4));
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.rear(Util.getData(pData[2], 2));
        air_obj.rearDisFog(Util.getData(pData[2], 1));
        air_obj.frontDisFog(Util.getData(pData[2], 0));
        air_obj.windMode(dealWindMode(pData[3]&0xFF));
        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[4]&0xFF);
        if((pData[5]&0xFF) == 0x11){
            air_obj.setLeftTemp( "LO");
        } else if((pData[5]&0xFF) == 0x20){
            air_obj.setLeftTemp( "HI");
        } else{
            air_obj.setLeftTemp( (((pData[5]&0xFF))) + "℃");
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
    /**
     * ======================================================
     */
    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;
    class ChangAnRadarOnClick implements RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.camera_change:
                    break;
                case R.id.crtl_360_front: {
                    byte[] cmdChange = new byte[3];
                    cmdChange[0] = (byte) 0x87;
                    cmdChange[1] = 0x01;
                    cmdChange[2] = 0x05;
                    sendCmdToCan(cmdChange, cmdChange.length);
                }
                break;
                case R.id.crtl_360_rear: {
                    byte[] cmdChange = new byte[3];
                    cmdChange[0] = (byte) 0x87;
                    cmdChange[1] = 0x01;
                    cmdChange[2] = 0x06;
                    sendCmdToCan(cmdChange, cmdChange.length);
                }
                break;
                case R.id.crtl_360_left: {
                    byte[] cmdChange = new byte[3];
                    cmdChange[0] = (byte) 0x87;
                    cmdChange[1] = 0x01;
                    cmdChange[2] = 0x07;
                    sendCmdToCan(cmdChange, cmdChange.length);
                }
                break;
                case R.id.crtl_360_right: {
                    byte[] cmdChange = new byte[3];
                    cmdChange[0] = (byte) 0x87;
                    cmdChange[1] = 0x01;
                    cmdChange[2] = 0x08;
                    sendCmdToCan(cmdChange, cmdChange.length);
                }
                break;
                case R.id.crtl_360_left_right:
                    break;
                case R.id.crtl_360_vision_set:
                    break;
                case R.id.camera_close:
                    byte[] cmdChange = new byte[3];
                    cmdChange[0] = (byte) 0x87;
                    cmdChange[1] = 0x01;
                    cmdChange[2] = 0x00;
                    sendCmdToCan(cmdChange, cmdChange.length);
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
        switch (msg.what) {
            case DIALOG_SHOW:
                dialog(msg.arg1);
                break;
            case DISMISS_ICON:
                layout_360_ctrl = (LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;
                imgv = (ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                break;
        }
    }

    private void dialog(int textId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
        builder.setPositiveButton(R.string.hw_gm_sure, new OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.setTitle(textId);
        builder.show();
    }

    public void sendStringCmd(String str){
        byte [] cmdArr=ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr,cmdArr.length);
    }

    @Override
    public void dealAirSet() {
        Log.d(TAG, "dealAirSet: getAirSetShow()=="+getAirSetShow()+" ==="+
                isAppTopRunning("com.hcn.autocan"));
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext,Fragment_AirSetMondeo.class.getName()); //实现反控的空调fragment
        }
    }

}
