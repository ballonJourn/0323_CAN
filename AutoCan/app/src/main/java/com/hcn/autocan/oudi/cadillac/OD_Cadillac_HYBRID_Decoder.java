package com.hcn.autocan.oudi.cadillac;

import android.content.Context;
import android.os.Message;
import android.util.Log;
import android.view.View;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaPowerFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.HCNConstants;
import com.hcn.util.Util;


/**
 * @Author: yuhaifeng
 * @Time: 2023/10/13
 * @Describe: 凯迪拉克凯雷德车型 CAN BUS 模块与 DVD 主机通讯协议 V2
 */

public class OD_Cadillac_HYBRID_Decoder extends CanDataBaseDecorder {
    private String TAG= HCNConstants.TAG+"OD_Cadillac_Decoder";
    private CanbusData_Raise_Toyota mCanbusData;
    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    private FrontRadarWindow mFrontRadarView = null;

    int[][] Menu = {
            {R.drawable.can_power_n, R.string.main_power},
    };

    int [] AIR_INVISIBLE_ID= {
            R.id.air_set_ac_max,
            R.id.air_set_ac,
            R.id.air_set_dual,
            R.id.air_set_ion,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int [] VISIBLE_ID= {
            R.id.air_set_wind_up,
            R.id.air_set_wind_down,
            R.id.air_set_wind_palle,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_eco,
            R.id.air_set_rest
    };
    public OD_Cadillac_HYBRID_Decoder(Context mContext){
        super(mContext);
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Raise_Toyota();
            mCanbusData.muteViewVisable= View.GONE;
            mCanbusData.rightAuxVisable=View.GONE;
        }
        air_obj=new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarVedioView.SetRadarDisplay(0, true);
    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }

    /**
     * 接收解析Can数据
     */
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[0]){
            case 0x50:
                release_type=2;
                if((pData[3] & 0xff) == 1
                        ||(pData[3] & 0xff) == 2){
                    press_type=2;
                    panelClick(pData[2] & 0xFF);
                }else{
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x20:
                release_type=1;
                if((pData[3] & 0xff) == 1
                        ||(pData[3] & 0xff) == 2){
                    press_type=1;
                    handleSWCPress(pData[2] & 0xFF);
                }else{
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x21:
                ReadAirInfo(pData,size);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x22:
            case 0x23:
                ReadRadarInfo(pData,size);
                break;
            case 0x41:
                //该协议 0x01 才是车门信息
                if(pData[2]==0x01) {
                    ReadDoorInfo(pData, size);
                }
                break;
            case 0x30:
                updateVersionInfo(mCanbusData,pData,size);
                break;
            case 0x26:
                readAngleInf(pData,size);
                break;
            case 0x47:
                readPowerInfo(pData,size);
                break;
        }
        return false;
    }


    public void goToOffset(int counter,int keyCode)
    {
        for(int i=0;i<counter;i++)
        {
            PerformSWCKey(keyCode);
        }
    }
    private void readAngleInf(byte[] pData, int size){
        {

            int eps = Util.get2byteToInt(pData[3], pData[2]);

            int direction = 0;
            if (eps>540) {
                direction = -1;
                // Log.i(TAG, "eps in right "+eps);
                eps = (eps - 64996) / 10;
                eps = 54 - eps;
            } else {
                eps = Util.get2byteToInt(pData[3], pData[2]);
                // Log.i(TAG, "eps in left "+eps);
                direction = 1;
                eps = eps / 10;
            }

            if(eps>=54){
                eps=54;
            }
            // Log.i(TAG, "direction "+direction);
            // Log.i(TAG, "angle "+eps);
            CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
        }
    }

    int  old_outdoor_data=0;

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2],7));
        air_obj.AC(Util.getData(pData[2],6));
        if(Util.getData( pData[2],5 )==0){
            air_obj.cycleMode(2);
        }else {
            air_obj.cycleMode(1);
        }
        air_obj.BigAuto(Util.getData(pData[2],4));
        air_obj.SmallAuto(Util.getData(pData[2],3));
        air_obj.dual(Util.getData(pData[2],2));
        air_obj.maxFront(Util.getData(pData[2],1));
        air_obj.rearDisFog(Util.getData(pData[2],0));

        air_obj.windMode(dealWindMode(Util.getData(pData[3],5,7)));

        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3],0,3));

        if(air_obj.getWind_level()>0) {
            air_obj.airPower(1);
        }else {
            air_obj.airPower(0);
        }
        air_obj.leftChairHeat(Util.getData(pData[6],4,5));
        air_obj.rightChairHeat(Util.getData(pData[6],0,1));


        if(Util.get1byteToShort(pData[4])==0x00){
            air_obj.setLeftTemp( "LOW");
        }else if(Util.get1byteToShort(pData[4])==0x1F){
            air_obj.setLeftTemp( "HI");
        }else if(Util.get1byteToShort(pData[4])>=0x01
                &&Util.get1byteToShort(pData[4])<=0x1D){
            float temp=(float) (17.5+(pData[4])*0.5);
            air_obj.setLeftTemp( ""+temp+"℃");
        }else {
            air_obj.setLeftTemp( "_._");
        }

        if(Util.get1byteToShort(pData[5])==0x00){
            air_obj.setRightTemp( "LOW");
        }else if(Util.get1byteToShort(pData[5])==0x1F){
            air_obj.setRightTemp( "HI");
        }else if(Util.get1byteToShort(pData[5])>=0x01
                &&Util.get1byteToShort(pData[5])<=0x1D){
            float temp=(float) (17.5+(pData[5])*0.5);
            air_obj.setRightTemp( ""+temp+"℃");
        }else {
            air_obj.setRightTemp( "_._");
        }
        if ( CanApp.air_show && air_obj.getWind_level() > 0 ) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }
    /**
     * @param pData
     * @param size
     */
    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if(pData[0]==0x22) {
            mRadarVedioView.mRearLeft = getRadarLevelFormDis(pData[2]);
            mRadarVedioView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
            mRadarVedioView.mRearMidRight = getRadarLevelFormDis(pData[4]);
            mRadarVedioView.mRearRight = getRadarLevelFormDis(pData[5]);
            mFrontRadarView.mRearLeft = getRadarLevelFormDis(pData[2]);
            mFrontRadarView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
            mFrontRadarView.mRearMidRight = getRadarLevelFormDis(pData[4]);
            mFrontRadarView.mRearRight = getRadarLevelFormDis(pData[5]);
        }
        if(pData[0]==0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevelFormDis(pData[2]);
            mRadarVedioView.mFrontMidLeft = getRadarLevelFormDis(pData[3]);
            mRadarVedioView.mFrontMidRight = getRadarLevelFormDis(pData[4]);
            mRadarVedioView.mFrontRight = getRadarLevelFormDis(pData[5]);
            mFrontRadarView.mFrontLeft = getRadarLevelFormDis(pData[2]);
            mFrontRadarView.mFrontMidLeft = getRadarLevelFormDis(pData[3]);
            mFrontRadarView.mFrontMidRight =getRadarLevelFormDis(pData[4]);
            mFrontRadarView.mFrontRight = getRadarLevelFormDis(pData[5]);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
        else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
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
        if( radarData ==1 ){
            level =7;
        }  else if( radarData >=2&&radarData<=3 ){
            level =6;
        } else if( radarData ==4){
            level =5;
        } else if( radarData >=5&&radarData<=6 ){
            level =4;
        } else if( radarData >=7&&radarData<=8 ){
            level =3;
        } else if( radarData ==9 ){
            level =2;
        } else if( radarData ==0x0A ){
            level =1;
        }else{
            level = 8;
        }
        return level;
    }
    //车门数据有变化才刷新
    int old_door_data;
    private void ReadDoorInfo(byte[] pData, int size)
    {
        mDoorView.mRear=Util.getData(pData[3],4,4);
        mDoorView.mRearRight=Util.getData(pData[3],3,3);
        mDoorView.mRearLeft=Util.getData(pData[3],2,2);
        mDoorView.mFrontRight=Util.getData(pData[3],1,1);
        mDoorView.mFrontLeft=Util.getData(pData[3],0,0);
        //mDoorView.mFront=Util.getData(pData[3],2,2);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0 ) {
            mDoorView.HideMsg();
        } else {
            if(old_door_data!=pData[3])
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data=pData[3];
    }
    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        if (AccOn == 0) {
            old_door_data = 0;

        }
    }

    /**
     * @param data
     * @return
     */
    private int dealWindMode(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_DOWN;
            case 0x2:
                return MyContants.WM_PARALLEL;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x04:
                return MyContants.WM_UP;
            case 0x05:
                return MyContants.WM_UP_DOWN;
            case 0x06:
                return MyContants.WM_UP_PARALLEL;
            case 0x07:
                return MyContants.WM_UP_PARALLEL_DOWN;

        }
        return 0;
    }
    private void panelClick(int keyCode ){
        if(mCurrentSWCKeyCode != 0
                ||mbSWCLongPress==true){
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch(keyCode){
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x06:
            case 0x13:
            case 0x2C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
            case 0x12:
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x0C:

                break;
            case 0x0D:
            case 0x29:
                if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE
                    || BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
                {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
                break;
            case 0x23:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
                break;
            case 0x24:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
                break;
            case 0x25:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
                break;
            case 0x26:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
                break;
            case 0x27:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                break;
            case 0x28:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
                break;
            case 0x2A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            default:
                break;
        }
    }
    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub
        if(mCurrentSWCKeyCode != 0
                ||mbSWCLongPress==true){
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
                //复合键：普通模式 下一曲，通话中或来电状态挂断
                if( BTinfo2.bt_status==BTinfo2.CALL_STATE_INCALL
                        ||BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING
                        ||BTinfo2.bt_status==BTinfo2.CALL_STATE_DIALING){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x05:
                if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
                        BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
                {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else
                {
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
                //复合键：普通模式 语音键，来电 则接听。
                if(BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING ){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                }
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }
    /**
     * 按下的方控和释放的方控类型 不一致 则return。
     * 1:为 方控。
     * 2:为 面板。
     */
    private int press_type = -1;
    private int release_type = -1;
    @Override
    public void handleSWCRelease(int keycode) {

        if(mCurrentSWCKeyCode == 0
                ||this.press_type!=release_type){
            return;
        }

        if(!mbSWCLongPress){
            if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER){
                PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
            }else{
                PerformSWCKey(mCurrentSWCKeyCode);
            }
        }
        mbSWCLongPress = false;
        mHandler.removeMessages(SWC_LONG_PRESS);

        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
        press_type=-1;
        release_type=-1;

    }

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
            case OpandoraKeyIndex.KEY_MODE://
                PerformSWCKey(OpandoraKeyIndex.KEY_MENU,
                        CallbackConstant.KeyStatus.KeyLongPress);
                break;
            default:
                break;
        }
    }


    /**
     * 连接成功后请求当前状态数据
     */
    @Override
    public void RequestData() {
    sendStringCmd("810101");
    sendStringCmd("900130");
    }

    /**
     * 返回当前CanBaseData
     */
    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Raise_Toyota();
        }
        return mCanbusData;
    }


    /**
     * 供子类处理mHandler发送的事件
     */
    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    /**
     * 媒体信息回调接口，被动调用 信息存放在MediaInfo
     */
    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

    }

    /**
     * 收音信息回调接口，被动调用
     */
    @Override
    public boolean RadioInfo() {
        return false;
    }

    /**
     * 音量回调接口
     *
     * @param isMute 是否静音
     * @param vol    当前音量值
     */
    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    /**
     * EQ信息变化时回调
     */
    @Override
    public void eqBalanceInfoChang() {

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
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if (imageID == R.drawable.can_power_n) {
            canActivity.switchFragment(Raise_ToyotaPowerFragment.class.getName());
        }
    }

    private void readPowerInfo(byte[] pData, int size){
        mCanbusData.mMotorToWheel = Util.getData(pData[3],6);
        mCanbusData.mEngineToMotor = Util.getData(pData[3],5);
        mCanbusData.mEngineToWheel = Util.getData(pData[3],4);
        mCanbusData.mBatteryToMotor = Util.getData(pData[3],3);
        mCanbusData.mWheelToMotor = Util.getData(pData[3],2);
        NotifyUI(mCanbusData, 0x1F);
    }
}
