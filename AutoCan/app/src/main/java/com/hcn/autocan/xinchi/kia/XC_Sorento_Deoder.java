package com.hcn.autocan.xinchi.kia;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.dogen.chery.CanData_DG_Chery;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;
import android.carsource.McuConstant;
import android.content.Context;
import android.os.Message;
import android.view.View;

/**
 * @author lhr
 * @time 2020/10/7
 * @description XC--索兰托(13款)串口协议（拆主机）--V100.pdf
 */


public class XC_Sorento_Deoder extends CanDataBaseDecorder {
    private String TAG= "XC_Sorento_Deoder_";
    private CanBaseData mCanbusData;
    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    int[][] Menu = {
            { R.drawable.can_eq, R.string.main_careq },  };

    public XC_Sorento_Deoder(Context mContext){
        super(mContext);

        mCanbusData=new CanBaseData() {
        };
        
        air_obj=new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);

        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 38;
            //协议有效范围取值1-19,UI设置0-18
            mEqDataInfo.m_bMaxBalance = 19;
            mEqDataInfo.m_bMaxTre = 18;
            mEqDataInfo.m_bMinTre = 0;
            mEqDataInfo.m_bMaxBass = 18;
            mEqDataInfo.m_bMinBass = 0;
            mEqDataInfo.m_bMaxMid = 18;
            mEqDataInfo.m_bMinMid = 0;

            mEqDataInfo.m_bHaveMute = true;
            mEqDataInfo.m_bHaveReset=false;
            mEqDataInfo.m_bHaveResetAll=false;
            mEqDataInfo.m_bHaveSpeedOfLinkage = false;
            mEqDataInfo.m_bHaveSurroundSound = false;
            mEqDataInfo.m_bHaveBoom=false;
            mEqDataInfo.m_bHaveOnOffTemp= false;

            mEqDataInfo.title_Mute = getStr(R.string.mute);
            mEqDataInfo.title_SpeedOfLinkgae = R.string.auto_adjust_by_speed;
            mEqDataInfo.setOnClickInterface(new  EqPageOnClick());
        }

    }
    @Override
    public int[][] getMainMenuItemData() {
        return  Menu;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_eq) {
            ((CanActivity) canActivity).switchFragment(UIEQFragment.class.getName());
        }
    }
    /**
     * 接收解析Can数据
     */
    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch(pData[0]){
            case 0x04:
                if((pData[2] & 0xff)==0x06){
                    goToOffset(pData[3] & 0xff,OpandoraKeyIndex.KEY_VOL_ADD);
                    return false;
                }
                if((pData[2] & 0xff)==0x05){
                    goToOffset(pData[3] & 0xff,OpandoraKeyIndex.KEY_VOL_DEC);
                    return false;
                }
                release_type=1;
                if((pData[3] & 0xff) == 1||(pData[3] & 0xff) == 2){
                    press_type=1;
                    handleSWCPress(pData[2] & 0xFF);
                }else{
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x05:
                ReadAirInfo(pData,size);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x70:
                readEqInfo(pData);
                break;
            case 0x71:
                versionInfo(pData, size);
                break;

        }
        return false;
    }

    private void versionInfo(byte[] pData, int size) {
        String  str_version="";
        String car_brand="1C10_";
        String str_year_month_day=
                ""+(Util.get1byteToShort(pData[4]) +2000)+
                "_"+Util.get1byteToShort(pData[5]) +
                        "_"+Util.get1byteToShort(pData[6]) ;
        String str_sub_version=""+Util.get1byteToShort(pData[7])
                +"_"+Util.get1byteToShort(pData[8]) +"_"
                +Util.get1byteToShort(pData[9]) ;
        str_version=car_brand+str_year_month_day+"_V_"+str_sub_version;
        mCanbusData.CanVersion = str_version;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }


    private void readEqInfo(byte[] pData){
        mEqDataInfo.m_bCurrVol = (byte) (pData[2]&0x7F);
        mEqDataInfo.m_bBal = (byte) (pData[3] -1);
        mEqDataInfo.m_bFad = (byte) (pData[4] -1);
        mEqDataInfo.m_bBass = (byte) (pData[5] -1);
        mEqDataInfo.m_bMid = (byte) (pData[6] -1);
        mEqDataInfo.m_bTre = (byte) (pData[7] -1);
//        mEqDataInfo.m_bSpeedOfLinkage = (byte) Util.getData(pData[8],1,2);
//        if(mEqDataInfo.m_bSpeedOfLinkage == 0){
//            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_gm_close;
//        }else if(mEqDataInfo.m_bSpeedOfLinkage == 1){
//            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Jeep1;
//        }else if(mEqDataInfo.m_bSpeedOfLinkage == 2){
//            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Jeep2;
//        }else if(mEqDataInfo.m_bSpeedOfLinkage == 3){
//            mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Jeep3;
//        }
        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, 1);
    }
    float old_outdoor_data = 0;
    private void ReadAirInfo(byte[] pData, int size)
    {
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        air_obj.autoMode(Util.getData(pData[2], 4));
        if (Util.getData(pData[2], 2, 3) == 1) {
            air_obj.cycleMode(1);
        } else {
            air_obj.cycleMode(2);
        }
      //  air_obj.rearDisFog(Util.getData(pData[2], 1));
        air_obj.frontDisFog(Util.getData(pData[2], 0));

        air_obj.dual(Util.getData(pData[3], 6,7));
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        air_obj.windLevelMax(8);
        air_obj.windMode(dealWindMode(Util.getData(pData[4], 4,6)));

        air_obj.setLeftTemp(dealTemp(pData[5]));
        air_obj.setRightTemp(dealTemp(pData[6]));

        air_obj.leftChairHeat(Util.getData(pData[7],6,7));
        air_obj.rightChairHeat(Util.getData(pData[7],2,3));



        float outdoorData = ((pData[9]&0xFF) - 40);

        if (outdoorData != old_outdoor_data) {
            mCanbusData.outdoortemp =outdoorData+"℃";
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[0]);
            old_outdoor_data = outdoorData;
            return;
        }

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    public String dealTemp(byte pData){
        if(pData == 0x00){
            return "LO";
        }else if(pData == 0x7F){
            return "HI";
        }else if(pData>=0x1C && pData<=0x40){
            return pData/2f+"℃";
        } else{
           return "--";
        }
    }
    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        if (AccOn == 0) {

        }
    }

    /**
     * @param data
     * @return
     */
    private int dealWindMode(int data) {
        switch (data) {
            case 1:
                return MyContants.WM_PARALLEL;
            case 2:
                return MyContants.WM_DOWN;
            case 3:
                return MyContants.WM_PARALLEL_DOWN;
            case 4:
                return MyContants.WM_UP;
            case 5:
                return MyContants.WM_UP_PARALLEL;
            case 6:
                return MyContants.WM_UP_DOWN;
            case 7:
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
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                break;
            case 0x10:
                if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
                        BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
                {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else
                {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SCAN;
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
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
                mCurrentSWCKeyCode = McuConstant.K_BACKLIGHT;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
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
        sendStringCmd("F10170");
        sendStringCmd("F10171");
    }

    /**
     * 返回当前CanBaseData
     */
    @Override
    public CanBaseData getCanbusData() {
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


    //功放设置
    private UIEQDataInfo mEqDataInfo = null;
    @Override
    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[9];
            data[0] = (byte) 0x93;
            data[1] = (byte) 0x07;
            switch (v.getId()) {
                case R.id.tv_mute:
                    if (mEqDataInfo.m_bMute == 0) {
                        mEqDataInfo.m_bMute = 1;
                    } else {
                        mEqDataInfo.m_bMute = 0;
                    }
                    break;
                case R.id.btn_vol_add:
                    if (mEqDataInfo.m_bCurrVol < 38) {
                        mEqDataInfo.m_bCurrVol = (byte) (mEqDataInfo.m_bCurrVol + 1);
                    }
                    break;
                case R.id.btn_vol_sub:
                    if (mEqDataInfo.m_bCurrVol > 0) {
                        mEqDataInfo.m_bCurrVol = (byte) (mEqDataInfo.m_bCurrVol - 1);
                    }
                    break;
                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal > 0x00) {
                        mEqDataInfo.m_bBal--;
                    }
                    break;
                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal < 18) {
                        mEqDataInfo.m_bBal++;
                    }
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad < 18) {
                        mEqDataInfo.m_bFad++;
                    }
                    break;
                case R.id.btn_balance_up:
                    if (mEqDataInfo.m_bFad > 0) {
                        mEqDataInfo.m_bFad--;
                    }
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass < 18) {
                        mEqDataInfo.m_bBass++;
                    }
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass > 0) {
                        mEqDataInfo.m_bBass--;
                    }
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid < 18) {
                        mEqDataInfo.m_bMid++;
                    }
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid > 0) {
                        mEqDataInfo.m_bMid--;
                    }
                    break;
                case R.id.btn_treb_add:
                    if (mEqDataInfo.m_bTre < 18) {
                        mEqDataInfo.m_bTre++;
                    }
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre > 0) {
                        mEqDataInfo.m_bTre--;
                    }
                    break;
                case R.id.btn_speed_add:
                    if (mEqDataInfo.m_bSpeedOfLinkage < 3) {
                        mEqDataInfo.m_bSpeedOfLinkage++;
                    }
                    break;
                case R.id.btn_speed_sub:
                    if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
                        mEqDataInfo.m_bSpeedOfLinkage--;
                    }
                    break;
                default:
                    break;
            }
            data[2] = (byte) (0x80*mEqDataInfo.m_bMute + mEqDataInfo.m_bCurrVol);
            data[3] = (byte) (mEqDataInfo.m_bBal+1);
            data[4] = (byte) (mEqDataInfo.m_bFad+1);
            data[5] = (byte) (mEqDataInfo.m_bBass+1);
            data[6] = (byte) (mEqDataInfo.m_bMid+1);
            data[7] = (byte) (mEqDataInfo.m_bTre+1);
          //  data[8] = (byte) (2*mEqDataInfo.m_bSpeedOfLinkage);
            sendCmdToCan(data, data.length);
//            if(mEqDataInfo.m_bSpeedOfLinkage == 0){
//                mEqDataInfo.m_bSpeedOfLinkageRid = R.string.hw_gm_close;
//            }else if(mEqDataInfo.m_bSpeedOfLinkage == 1){
//                mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Jeep1;
//            }else if(mEqDataInfo.m_bSpeedOfLinkage == 2){
//                mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Jeep2;
//            }else if(mEqDataInfo.m_bSpeedOfLinkage == 3){
//                mEqDataInfo.m_bSpeedOfLinkageRid = R.string.Jeep3;
//            }
            mCanbusData.setRefreshType(CanBaseData.CanEQType);
            NotifyUI(mCanbusData, 1);
        }
    }
}

