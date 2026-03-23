package com.hcn.autocan.SimpleSoft.GM;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import android.content.Context;
import android.content.Intent;
import android.os.Message;
import android.sourceservice.ExtAudioMuxer;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanOnstarWindow_Raise;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.onstar.OnStarPortFragment;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import static android.carsource.McuConstant.*;
import static com.hcn.common.OpandoraKeyIndex.KEY_SEEK_DOWN;
import static com.hcn.common.OpandoraKeyIndex.KEY_SEEK_UP;
import static com.hcn.common.OpandoraKeyIndex.KEY_VOL_ADD;
import static com.hcn.common.OpandoraKeyIndex.KEY_VOL_DEC;

public class GM_DataDecorder extends CanDataBaseDecorder{
    int[][] mGMMenuItemData = {
            { R.drawable.can_setting, R.string.main_canset},
            { R.drawable.can_tpms, R.string.TPMS },
            { R.drawable.can_air_set, R.string.main_carAir },
            { R.drawable.can_info, R.string.main_carinfo },
            { R.drawable.can_gps_n, R.string.compass_calibrate },
            {R.drawable.can_onstar, R.string.main_onstar},
    };
    public CanbusData_GM mData=null;

    protected long mBoardKeyIntervalTime = 0;// 按键间隔时间
    protected boolean mbBoardLongPress = false;
    public static final int BOARD_LONG_PRESS = 0x01;// handler使用处理长按

    public int mLeftTemp=-1;
    public int mRightTemp=-1;
    public int mTempWindMode=0;

    private FrontRadarWindow mFrontRadarView = null;
    protected CanOnstarWindow_SimpleSoft mOnstarWindow_SimpleSoft = null;
    private IAir air_obj_rear;
    private IAir air_obj;

    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();

    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;

    private SharedPreferencesUtil mSharedPreferencesUtil = null;

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_wind_up,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_air_off_on,
            R.id.air_set_back_heat,
            R.id.air_set_fornt_heat,
            R.id.air_set_dual,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_ac,
            R.id.air_set_auto,
            R.id.air_set_cycle_btn,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_up,
            R.id.air_set_rear,
    };

    int[] INVISIBLE_REAR_IN = {
            R.id.air_set_dual_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_back_heat_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_air_off_on_rear,
    };



    public GM_DataDecorder(Context mContext) {
        super(mContext);
        mSharedPreferencesUtil = new SharedPreferencesUtil(mContext);
        air_obj = new AIR();
        air_obj_rear = new AIR();
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        air_obj.setInvisibleID_REAR(INVISIBLE_REAR_IN);
        mData=new CanbusData_GM();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
                this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);

        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mOnstarWindow_SimpleSoft = new CanOnstarWindow_SimpleSoft(R.layout.gmonstar_layout_r, this);
        mOnstarWindow_SimpleSoft.setCloseStartLis(new CanOnstarWindow_SimpleSoft.IcloseOnStart() {
            @Override
            public void closeOnStart() {
                // TODO Auto-generated method stub
            }
        });
        mOnstarWindow_XP=new CanOnstarWindow_SimpleSoft(R.layout.gmonstar_layout_r, this);
        initTpms(mContext);
        initSetting();
    }



    private void initTpms(Context mContext) {
        front_left_tpms = new TPMS(mContext);
        front_right_tpms = new TPMS(mContext);
        rear_left_tpms = new TPMS(mContext);
        rear_right_tpms = new TPMS(mContext);
        bk_tpms = new TPMS(mContext);
    }

    @Override
    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

    float barTemp;
    int tempTemp;
    private void ReadTpmsInfo(byte[] pData, int size) {
        //左前胎压处理
        tpmsList.clear();

        front_left_tpms.setPressureStr( Util.get2byteToInt(pData[2], pData[3]) +" kPa");
        if( (pData[12] & 0xff) == 0 ){
            front_left_tpms.setTyrePressMsgColor(R.color.white);
            front_left_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
        }else {
            front_left_tpms.setTyrePressMsgColor(R.color.red);
            front_left_tpms.setTyrePressMsg(getTpmsMsg( pData[12] & 0xff ));
        }
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        tpmsList.add(front_left_tpms);

        front_right_tpms.setPressureStr( Util.get2byteToInt(pData[4], pData[5]) + " kPa");
        if( (pData[13] & 0xff) == 0 ){
            front_right_tpms.setTyrePressMsgColor(R.color.white);
            front_right_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
        }else {
            front_right_tpms.setTyrePressMsgColor(R.color.red);
            front_right_tpms.setTyrePressMsg(getTpmsMsg( pData[13] & 0xff ));
        }
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        tpmsList.add(front_right_tpms);

        rear_left_tpms.setPressureStr( Util.get2byteToInt(pData[6], pData[7]) +" kPa");
        if( (pData[14] & 0xff) == 0 ){
            rear_left_tpms.setTyrePressMsgColor(R.color.white);
            rear_left_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
        }else {
            rear_left_tpms.setTyrePressMsgColor(R.color.red);
            rear_left_tpms.setTyrePressMsg(getTpmsMsg( pData[14] & 0xff ));
        }
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        tpmsList.add(rear_left_tpms);

        rear_right_tpms.setPressureStr(Util.get2byteToInt(pData[8], pData[9]) + " kPa");
        if( (pData[15] & 0xff) == 0 ){
            rear_right_tpms.setTyrePressMsgColor(R.color.white);
            rear_right_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
        }else {
            rear_right_tpms.setTyrePressMsgColor(R.color.red);
            rear_right_tpms.setTyrePressMsg(getTpmsMsg( pData[15] & 0xff ));
        }
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        tpmsList.add(rear_right_tpms);

        bk_tpms.setPressureStr("_._");
        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
        //tpmsList.add(bk_tpms);

        mData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mData, 0);
    }

    private String getTpmsMsg(int data){
        switch (data){
            case 1:
                return getStr(R.string.str_tpms_warn_pressure_high);
            case 2:
                return getStr(R.string.str_tpms_warn_pressure_low);
            case 4:
                return getStr(R.string.djgm_warn_check);
        }
        return "";
    }
    /**
     * 连接成功后请求当前状态数据
     */
    @Override
    public void RequestData() {
        byte[] candata = new byte[3];
        candata[0] = (byte) 0x90;
        candata[1] = (byte) 0x01;
        candata[2] = (byte) 0x31;
        sendCmdToCan(candata, candata.length);
        candata[2] = (byte) 0x32;
        sendCmdToCan(candata, candata.length);
        candata[2] = (byte) 0x33;
        sendCmdToCan(candata, candata.length);
        candata[2] = (byte) 0x1A;
        sendCmdToCan(candata, candata.length);
        candata[2] = (byte) 0xD2;
        sendCmdToCan(candata, candata.length);
    }

    /**
     * 返回当前CanBaseData
     *
     * @return
     */
    @Override
    public CanBaseData getCanbusData() {
        if (mData == null) {
            mData = new CanbusData_GM();
        }
        return mData;
    }

    /**
     * 接收解析Can数据
     *
     * @param pData
     * @param size
     * @return
     */
    private byte[] airArr = null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
            switch (pData[0]) {
                case 0x01://方控
                    if (pData[3] == 0x01) {
                        press_type = 1;
                        if (AutoCanBusType.eCBT_GM_Meriva_B == CanApp.getCanBusType()){
                            handleSWCPressMerivaB(pData[2] & 0xFF);
                        }else {
                            handleSWCPress(pData[2] & 0xFF);
                        }
                    } else if (pData[3] == 0x02) {// 连续按键有效
                        handleSWCContinuePress();
                    } else {// 释放按键
                        release_type = 1;
                        handleSWCRelease(mCurrentSWCKeyCode);
                    }
                    break;
                case 0x02://面板按键
                    release_type = 2;
                    if (pData[3] == 0x01) {
                        if (CanApp.getCanBusType()==AutoCanBusType.eCBT_GM_ENCORE_L){
                            if ((pData[2] & 0xFF) == 0x17){
                                goToOffset(pData[3]&0xff,KEY_VOL_ADD);
                            } else if ((pData[2] & 0xff) == 0x18) {
                                goToOffset(pData[3]&0xff,KEY_VOL_DEC);
                            } else if ((pData[2] & 0xff) == 0x19) {
                                goToOffset(pData[3]&0xff,KEY_SEEK_DOWN);
                            } else if ((pData[2] & 0xff) == 0x1A) {
                                goToOffset(pData[3]&0xff,KEY_SEEK_UP);
                            } else {
                                handleEncore_LBoardPress(pData[2] & 0xFF);
                            }
                        }else {
                            if ((pData[2] & 0xFF) == 0x17){
                                goToOffset(pData[3]&0xff,KEY_VOL_ADD);
                            } else if ((pData[2] & 0xff) == 0x18) {
                                goToOffset(pData[3]&0xff,KEY_VOL_DEC);
                            } else if ((pData[2] & 0xff) == 0x19 || (pData[2] & 0xff) == 0x34) {
                                goToOffset(pData[3]&0xff,KEY_SEEK_DOWN);
                            } else if ((pData[2] & 0xff) == 0x1A || (pData[2] & 0xff) == 0x35) {
                                goToOffset(pData[3]&0xff,KEY_SEEK_UP);
                            } else {
                                handleBoardPress(pData[2] & 0xFF);
                            }
                        }
                        press_type = 2;
                    } else if (pData[3] == 0x02) {// 连续按键有效
                        handleSWCContinuePress();
                    } else {// 释放按键
                        handleSWCRelease(mCurrentSWCKeyCode);
                    }
                    break;
                case 0x03:
                    if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                        return false;
                    }
                    ReadAirInfo(pData, size);
                    airArr = pData;
                    break;
                case 0x04:
                    int mPwmData=Util.getData(pData[2], 0, 6);
                    if (mPwmData>=0x00 && mPwmData<=0x11) {
                        handleCanIlluminPWM(mPwmData * 100 / 0x11);
                    }
                    break;
                case 0x05:
                    ReadAirSetting(pData, size);
                    break;
                case 0x06:
                    ReadCarSetting1(pData, size);
                    break;
                case 0x07:
                    ReadRadarSwitch(pData, size);
                    break;
                case 0x0A:
                    ReadCarSetting2(pData, size);
                    break;
                case 0x1A://中控自适应
                    ReadAdapterInfo(pData, size);
                    break;
                case 0x21: //
                    break;
                case 0x22:
                    ReadRearRadarInfo(pData, size);
                    break;
                case 0x23:
                    ReadFrontRadarInfo(pData, size);
                    break;
                case 0x24:
                    ReadDoorInfo(pData, size);
                    break;
                case 0x26:
                    ReadAngleInfo(pData, size);
                    break;
                case 0x27://
                    break;
                case 0x29:
                    break;
                case 0x30:
                    ReadVersionInfo(pData, size);
                    break;
                case 0x31:
                    ReadCarInfo1(pData, size);
                    break;
                case 0x32:
                    ReadCarInfo2(pData, size);
                    break;
                case 0x33:
                    ReadTpmsInfo(pData, size);
                    break;
                case 0x45://后区空调
                    ReadRearAirInfo(pData, size);
                    break;
                case 0x46://显示后区空调控制界面
                    ReadShowRearAirCtrl(pData, size);
                    break;
                case (byte) 0xD2:
                    ReadCompassInfo(pData, size);
                    break;
                case 0x08://安吉星呼入号码信息
                    if (ExtAudioMuxer.ExtAudioAvailable) {
                        ReadOnstarCallNumInfo(pData,size);
                    }
                    break;
                case 0x09:
                    if (ExtAudioMuxer.ExtAudioAvailable) {
                        //安吉星状态
                        ReadOnstarStatusInfo(pData, size);
                    }
                    break;
                case 0x0C:
                    readLanguageSetting(pData, size);
                    break;
                case 0x0D:
                    readWarmVoiceSetting(pData,size);
                    break;
                case 0x1F:
                case 0x41:
                case 0x42:
                    ReadOnstarInfo(pData, size);
                    break;
                default:
                    break;
            }

        return false;
    }

    /**
     * Meriva B 车型按键丝印与协议文档不同 单独处理
     * @param keycode
     */
    public void handleSWCPressMerivaB(int keycode) {
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = 0;
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01:
                if (BTinfo2.bt_status != BTinfo2.CALL_STATE_FREE ) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                }
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:// 音量长按500MS
                mCurrentSWCKeyCode = KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode =OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }


    /**
     * 对SWC按键按下的处理
     *
     * @param keycode
     */
    @Override
    public void handleSWCPress(int keycode) {
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = 0;
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01:// 音量长按500MS
                mCurrentSWCKeyCode = KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05:
                mCurrentSWCKeyCode =OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x06://speech/pick up
            case 0x08://16迈锐宝XL低配专用
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x07://mute/hangup
            case 0x09://16迈锐宝XL低配专用
                if (BTinfo2.bt_status != BTinfo2.CALL_STATE_FREE ) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                }
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }
    /**
     * 按下的方控和释放的方控类型 不一致 则return。 1:为 方控。 2:为 面板。
     */
    private int press_type = -1;
    private int release_type = -1;

    /**
     * 对SWC按键释放的处理
     *
     * @param keycode
     */
    @Override
    public void handleSWCRelease(int keycode) {
        if (mCurrentSWCKeyCode == 0 || this.press_type != release_type) {
            return;
        }

        if (!mbSWCLongPress) {
            if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
                PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
            } else {
                PerformSWCKey(mCurrentSWCKeyCode);
            }
        }
        mbSWCLongPress = false;
        mHandler.removeMessages(SWC_LONG_PRESS);
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
        press_type = -1;
        release_type = -1;
    }

    /**
     * 对Board按键按下的处理
     *
     * @param keycode
     */
    public void handleBoardPress(int keycode) {
        if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01://Power
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
//            case 0x1A://<
            case 0x1C:
//            case 0x35:
                mCurrentSWCKeyCode = K_PREV;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
//            case 0x19://>
            case 0x1D:
//            case 0x34:
                mCurrentSWCKeyCode = K_NEXT;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04://CONFIG
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x05://TONE
                mCurrentSWCKeyCode = K_EQ;
                break;
            case 0x06://Back
                mCurrentSWCKeyCode = K_BACK;
                break;
            case 0x07://Radio
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x08://CDC
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x09://mute
                mCurrentSWCKeyCode = K_MUTE;
                break;
            case 0x0A://1
                mCurrentSWCKeyCode = K_1;
                break;
            case 0x0B://2
                mCurrentSWCKeyCode = K_2;
                break;
            case 0x0C://3
                mCurrentSWCKeyCode = K_3;
                break;
            case 0x0D://4
                mCurrentSWCKeyCode = K_4;
                break;
            case 0x0E://5
                mCurrentSWCKeyCode = K_5;
                break;
            case 0x0F://6
                mCurrentSWCKeyCode = K_6;
                break;
            case 0x10://Load
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x11://Eject
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x12://Info
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x13://Time
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
                break;
            case 0x14://Fav
                Util.startFileManager(mServiceContext);
                break;
            case 0x15://AS
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                break;
            case 0x16://Enter/Menu
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x50:
            case 0x53://2015 英朗
                mCurrentSWCKeyCode = K_HOME;
                break;
            case 0x17://Vol+
                mCurrentSWCKeyCode = K_VOLUME_INC;
                PerformSWCKey(K_VOLUME_INC);
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x18://Vol-
                mCurrentSWCKeyCode = K_VOLUME_DEC;
                PerformSWCKey(K_VOLUME_DEC);
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x1B:
                if (CanApp.getCanBusType()==AutoCanBusType.eCBT_GM_MALIBU){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                }
                break;
            case 0x52:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x40://AUX
                mCurrentSWCKeyCode = K_AUX_IN;
                break;
            case 0x51:
                mCurrentSWCKeyCode = K_SOURCE;
                break;
            case 0x54:
                mCurrentSWCKeyCode = K_MUSIC;
                break;
            case 0x55://NAV
                mCurrentSWCKeyCode = K_NAVI;
                break;
            case 0x56://DEST NAV
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
            case 0x57://RPT NAV
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x58://Left
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x59://Right
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5a://
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5b://
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }

    /**
     * 对Board按键按下的处理
     *
     * @param keycode
     */
    public void handleEncore_LBoardPress(int keycode) {
        if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_2;
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x04:
                Util.startFileManager(mServiceContext);
                break;
            case 0x05:
//			Util.goToBand(mServiceContext);
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_3;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_4;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_5;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_6;
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AS;
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_1;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
//            case 0x17://VOL+
//                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
//                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
//                break;
//            case 0x18://VOL-
//                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
//                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
//                break;
//            case 0x19:		//SEL+
//                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
//                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
//                break;
//            case 0x1A:		//SEL-
//                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
//                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
//                break;
            case 0x1B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x40:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
                break;
            case 0x36:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }


    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    /**
     * 供子类处理mHandler发送的事件
     *
     * @param msg
     */
    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if(Util.getData(pData[2],3) == 1) {
            air_obj.cycleMode(3);
        }else {
            if(Util.getData(pData[2],5) == 1){
                air_obj.cycleMode(1);
            }else {
                air_obj.cycleMode(2);
            }
        }
        air_obj.rearDisFog(Util.getData(pData[2],4));
        if (CanApp.getCanBusType()==AutoCanBusType.eCBT_GM_16MALIBU){
            air_obj.windLevelMax(8);//迈锐宝8级风量
            int windLevel =  (Util.getData(pData[3],4) << 4 ) | (Util.getData(pData[2],0,2));
            air_obj.windLevel(windLevel);
        }else {
            air_obj.windLevelMax(6);
            air_obj.windLevel(Util.getData(pData[2],0,2));
        }
        air_obj.setEcon(Util.getData(pData[3],6));
        if(Util.getData(pData[3],0,3) == 2){
            air_obj.frontDisFog(1);
            air_obj.windMode(MyContants.WM_NULL);
        }else {
            air_obj.frontDisFog(0);
            air_obj.windMode(dealWindMode(Util.getData(pData[3],0,3)));
        }

        int leftValue = pData[4] & 0xff;
        if(leftValue == 0){
            air_obj.setLeftTemp("LO");
        }else if(leftValue == 0x1E){
            air_obj.setLeftTemp("HI");
        }else if(leftValue == 0x1D){
            air_obj.setLeftTemp("16"+getStr(R.string.Centigrade));
        }else if(leftValue == 0x1F){
            air_obj.setLeftTemp("16.5"+getStr(R.string.Centigrade));
        }else if(leftValue == 0x20){
            air_obj.setLeftTemp("15"+getStr(R.string.Centigrade));
        }else if(leftValue == 0x21){
            air_obj.setLeftTemp("15.5"+getStr(R.string.Centigrade));
        }else if(leftValue == 0x22){
            air_obj.setLeftTemp("31"+getStr(R.string.Centigrade));
        }else if(leftValue >= 0x01 && leftValue <= 0x1C){
            float tempValue = leftValue * 0.5f + 16.5f;
            air_obj.setLeftTemp(tempValue + getStr(R.string.Centigrade));
        }

        int rightValue = pData[5] & 0xff;
        if(rightValue == 0){
            air_obj.setRightTemp("LO");
        }else if(rightValue == 0x1E){
            air_obj.setRightTemp("HI");
        }else if(rightValue == 0x1D){
            air_obj.setRightTemp("16"+getStr(R.string.Centigrade));
        }else if(rightValue == 0x1F){
            air_obj.setRightTemp("16.5"+getStr(R.string.Centigrade));
        }else if(rightValue == 0x20){
            air_obj.setRightTemp("15"+getStr(R.string.Centigrade));
        }else if(rightValue == 0x21){
            air_obj.setRightTemp("15.5"+getStr(R.string.Centigrade));
        }else if(rightValue == 0x22){
            air_obj.setRightTemp("31"+getStr(R.string.Centigrade));
        }else if(rightValue >= 0x01 && rightValue <= 0x1C){
            float tempValue = rightValue * 0.5f + 16.5f;
            air_obj.setRightTemp(tempValue + getStr(R.string.Centigrade));
        }
        air_obj.leftChairHeat(Util.getData(pData[6],4,7));
        air_obj.rightChairHeat(Util.getData(pData[6],0,3));

        int temp = 0;
        if (pData[7] < 0) {
            temp = -(0xFF - (pData[7] & 0xFF) + 1);
        } else {
            temp = pData[7];
        }
        if (temp>=-40 && temp<=87) {
            mData.outdoortemp = String.format("%d", temp)
                    + mServiceContext.getString(R.string.Centigrade);
        }

        air_obj.SmallAuto(Util.getData(pData[8],0));
        if (CanApp.getCanBusType()==AutoCanBusType.eCBT_GM_16MALIBU){
            if(Util.getData(pData[8], 2,3) > 0){
                air_obj.AC(1);
            }else {
                air_obj.AC(0);
            }
        }else{
            if(Util.getData(pData[8],1) == 1){
                air_obj.ACMax(2);
            }else {
                air_obj.ACMax(0);
            }
        }

        if(Util.isPort()){
            if ((air_obj.getPowerFlag()== 1
                    ||air_obj.getWind_level()>=0)
                    &&CanApp.air_show ) {
                if (mAirView_rear.getShow()) {
                    mAirView_rear.HideMsg();
                }
                mAirView.Refresh();

            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        } else {
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
                if (mAirView_rear.getShow()) {
                    mAirView_rear.HideMsg();
                }
                mAirView.Refresh();

            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }

        mData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mData, pData[0]);
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_AUTO;
            case 0x2:
                return MyContants.WM_UP;
            case 0x03:
                return MyContants.WM_DOWN;
            case 0x04:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x05:
                return MyContants.WM_PARALLEL;
            case 0x06:
                return MyContants.WM_UP_PARALLEL;
            case 0x07:
                return MyContants.WM_UP;
            case 0x08:
                return MyContants.WM_UP_DOWN;
            case 0x09:
                return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return 0;
    }

    private int dealRearWindMode(int data) {
        switch (data) {
            case 0x02:
                return MyContants.WM_PARALLEL;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x04:
                return MyContants.WM_DOWN;
        }
        return MyContants.WM_NULL;
    }

    private void ReadAirSetting(byte[] pData, int size){
        mData.mAirSetData[mData.Auto_fan_speed][mData.CurSel]=Util.getData(pData[2],6,7);
        mData.mAirSetData[mData.Auto_quality_sensor][mData.CurSel]=Util.getData(pData[2],4,5);
        mData.mAirSetData[mData.Ajust_temp][mData.CurSel]=Util.getData(pData[2],2,3);
        mData.mAirSetData[mData.Auto_rear_demist][mData.CurSel]=Util.getData(pData[2],1);
        mData.mAirSetData[mData.Auto_front_demist][mData.CurSel]=Util.getData(pData[2],0);
        mData.mOldCarType=Util.getData(pData[3],6);
        if (mData.mOldCarType==0x01) {//新车型
            mData.mAirSetData[mData.Auto_seat_heating][mData.Total]=0x03;//新车型3个选项
            mData.mAirSetData[mData.Auto_seat_heating][mData.CurSel]=Util.getData(pData[3],4,5);
        }else{
            mData.mAirSetData[mData.Auto_seat_heating][mData.Total]=0x02;//旧车型2个选项;
            mData.mAirSetData[mData.Auto_seat_heating][mData.CurSel]=Util.getData(pData[3],3);
        }
        mData.mAirSetData[mData.Air_start_mode][mData.CurSel]=Util.getData(pData[3],0,1);

        mData.mAirSetData[mData.Auto_seat_heat][mData.CurSel]=Util.getData(pData[3],7);

        mData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mData, pData[0]);
    }

    private void ReadCarSetting1(byte[] pData, int size){
        item0x8300.setItemIndex(Util.getData(pData[2],7));
        item0x8301.setItemIndex(Util.getData(pData[2],5,6));
        item0x8302.setItemIndex(Util.getData(pData[2],4));
        item0x8303.setItemIndex(Util.getData(pData[2],3));
        item0x8304.setItemIndex(Util.getData(pData[2],1,2));
        item0x8305.setItemIndex(Util.getData(pData[2],0));

        item0x8306.setItemIndex(Util.getData(pData[3],7));
        item0x8307.setItemIndex(Util.getData(pData[3],5,6));
        item0x8308.setItemIndex(Util.getData(pData[3],4));
        item0x8309.setItemIndex(Util.getData(pData[3],3));

        mData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mData, pData[0]);
    }

    private void ReadRadarSwitch(byte[] pData, int size){

        itemRadarInfo.setItemIndex(pData[2] & 0xff);

        mData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mData, pData[0]);
    }

    private void ReadCarSetting2(byte[] pData, int size){

        item0x830C.setItemIndex(Util.getData(pData[2],7));
        item0x830D.setItemIndex(Util.getData(pData[2],6));
        item0x830E.setItemIndex(Util.getData(pData[2],5));
        item0x830F.setItemIndex(Util.getData(pData[2],4));
        item0x8318.setItemIndex(Util.getData(pData[2],3));
        item0x8316.setItemIndex(Util.getData(pData[2],2));
        item0x8317.setItemIndex(Util.getData(pData[2],0,1));

        item0x8310.setItemIndex(Util.getData(pData[3],7));
        item0x8311.setItemIndex(Util.getData(pData[3],6));
        item0x8312.setItemIndex(Util.getData(pData[3],5));
        item0x8313.setItemIndex(Util.getData(pData[3],4));
        item0x8314.setItemIndex(Util.getData(pData[3],3));
        item0x8315.setItemIndex(Util.getData(pData[3],2));

        item0x8324.setItemIndex(Util.getData(pData[4],7));
        item0x831D.setItemIndex(Util.getData(pData[4],6));
        if( CanApp.getCanBusType() == AutoCanBusType.eCBT_GM_16MALIBU ) {
            item0x8313.setItemIndex(Util.getData(pData[4], 4, 5));
        }
        item0x831C.setItemIndex(Util.getData(pData[4],3));
        item0x831B.setItemIndex(Util.getData(pData[4],2));
        item0x8325.setItemIndex(Util.getData(pData[4],0,1));

        item0x831E.setItemIndex(Util.getData(pData[5],6,7));
        item0x831F.setItemIndex(Util.getData(pData[5],5));
        item0x8320.setItemIndex(Util.getData(pData[5],4));
        item0x8321.setItemIndex(Util.getData(pData[5],3));
        item0x8322.setItemIndex(Util.getData(pData[5],2));
        item0x8323.setItemIndex(Util.getData(pData[5],0,1));

        mData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mData, pData[0]);
    }

    private void readLanguageSetting(byte[] pData, int size){
        //语言
        itemLanguage.setItemIndex(pData[2] & 0xff);

        mData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mData, 0);
    }

    private void readWarmVoiceSetting(byte[] pData, int size){
        //语言
        itemWarmVoice.setItemIndex(pData[2] & 0xff);

        mData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mData, 0);
    }

    ISettingItem item0x8300 = new SettingItem();
    ISettingItem item0x8301 = new SettingItem();
    ISettingItem item0x8302 = new SettingItem();
    ISettingItem item0x8303 = new SettingItem();
    ISettingItem item0x8304 = new SettingItem();
    ISettingItem item0x8305 = new SettingItem();
    ISettingItem item0x8306 = new SettingItem();
    ISettingItem item0x8307 = new SettingItem();
    ISettingItem item0x8308 = new SettingItem();
    ISettingItem item0x8309 = new SettingItem();
    ISettingItem item0x830C = new SettingItem();
    ISettingItem item0x830D = new SettingItem();
    ISettingItem item0x830E = new SettingItem();
    ISettingItem item0x830F = new SettingItem();
    ISettingItem item0x8310 = new SettingItem();
    ISettingItem item0x8311 = new SettingItem();
    ISettingItem item0x8312 = new SettingItem();
    ISettingItem item0x8313 = new SettingItem();
    ISettingItem item0x8314 = new SettingItem();
    ISettingItem item0x8315 = new SettingItem();
    ISettingItem item0x8316 = new SettingItem();
    ISettingItem item0x8317 = new SettingItem();
    ISettingItem item0x8318 = new SettingItem();
    ISettingItem item0x831B = new SettingItem();
    ISettingItem item0x831C = new SettingItem();
    ISettingItem item0x831D = new SettingItem();
    ISettingItem item0x831E = new SettingItem();
    ISettingItem item0x831F = new SettingItem();
    ISettingItem item0x8320 = new SettingItem();
    ISettingItem item0x8321 = new SettingItem();
    ISettingItem item0x8322 = new SettingItem();
    ISettingItem item0x8323 = new SettingItem();
    ISettingItem item0x8324 = new SettingItem();
    ISettingItem item0x8325 = new SettingItem();
    ISettingItem item0x8380 = new SettingItem();

    ISettingItem item0x8200 = new SettingItem();
    ISettingItem item0x8201 = new SettingItem();
    ISettingItem item0x8202 = new SettingItem();
    ISettingItem item0x8203 = new SettingItem();
    ISettingItem item0x8204 = new SettingItem();
    ISettingItem item0x8205 = new SettingItem();
    ISettingItem item0x8206 = new SettingItem();
    ISettingItem item0x8208 = new SettingItem();
    ISettingItem item0x8209 = new SettingItem();
    ISettingItem item0x820A = new SettingItem();
    ISettingItem item0x8241 = new SettingItem();
    ISettingItem item0x8242 = new SettingItem();
    ISettingItem item0x8243 = new SettingItem();
    ISettingItem item0x8244 = new SettingItem();

    ISettingItem itemLanguage = new SettingItem();
    ISettingItem itemWarmVoice = new SettingItem();
    ISettingItem itemRadarInfo = new SettingItem();
    ISettingItem itemAirType = new SettingItem();
    ArrayList<ISettingItem> settingList = null;
    IMenuItem menuSetting = new MenuItem();

    ArrayList<ISettingItem> settingList_air = null;
    IMenuItem menuSetting_air = new MenuItem();

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    private void initSetting(){

        if(settingList == null){
            settingList = new ArrayList<ISettingItem>();
            settingList_air = new ArrayList<ISettingItem>();
        }

        item0x8300.setItemTitle(getStr(R.string.GMUnLockLight));
        String[][] str00 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
                        ,{"83020000","83020001" }};
        item0x8300.setItemDialogStr(str00);

        item0x8301.setItemTitle(getStr(R.string.GMLockLightDelay));
        String[][] str01 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.Peugeot_30seconds),
                getStr(R.string.GM1Min), getStr(R.string.GM2Min)}
                        ,{"83020100","83020101","83020102","83020103" }};
        item0x8301.setItemDialogStr(str01);

        item0x8302.setItemTitle(getStr(R.string.GMOpenDoorUnlock));
        String[][] str02 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83020200","83020201",}};
        item0x8302.setItemDialogStr(str02);

        item0x8303.setItemTitle(getStr(R.string.GMAutoLock));
        String[][] str03 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83020300","83020301",}};
        item0x8303.setItemDialogStr(str03);

        item0x8304.setItemTitle(getStr(R.string.GMAutoUnlock));
        String[][] str04 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.PeugeotDriverDoor),getStr(R.string.PeugeotAllDoor)}
                        ,{"83020400","83020401","83020402",}};
        item0x8304.setItemDialogStr(str04);

        item0x8305.setItemTitle(getStr(R.string.GMDelayLock));
        String[][] str05 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83020500","83020501",}};
        item0x8305.setItemDialogStr(str05);

        item0x8306.setItemTitle(getStr(R.string.GMRemoteUnlockFeedback));
        String[][] str06 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83020600","83020601",}};
        item0x8306.setItemDialogStr(str06);

        item0x8307.setItemTitle(getStr(R.string.GMRemoteLockFeedback));
        String[][] str07 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83020700","83020701",}};
        item0x8307.setItemDialogStr(str07);

        item0x8308.setItemTitle(getStr(R.string.GMRemoteUnlock));
        String[][] str08 =
                {{getStr(R.string.PeugeotDriverDoor),getStr(R.string.PeugeotAllDoor),}
                        ,{"83020800","83020801",}};
        item0x8308.setItemDialogStr(str08);

        item0x8309.setItemTitle(getStr(R.string.GMRearAutoWipe));
        String[][] str09 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83020900","83020901",}};
        item0x8309.setItemDialogStr(str09);

        item0x830C.setItemTitle(getStr(R.string.GMPassiveEntryUnlock));
        String[][] str0C =
                {{getStr(R.string.PeugeotDriverDoor),getStr(R.string.PeugeotAllDoor),}
                        ,{"83020C00","83020C01",}};
        item0x830C.setItemDialogStr(str0C);

        item0x830D.setItemTitle(getStr(R.string.GMRemoteReminder));
        String[][] str0D =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83020D00","83020D01",}};
        item0x830D.setItemDialogStr(str0D);

        item0x830E.setItemTitle(getStr(R.string.GMPersonalization));
        String[][] str0E =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83020E00","83020E01",}};
        item0x830E.setItemDialogStr(str0E);

        item0x830F.setItemTitle(getStr(R.string.GMRemoteReLock));
        String[][] str0F =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83020F00","83020F01",}};
        item0x830F.setItemDialogStr(str0F);

        item0x8310.setItemTitle(getStr(R.string.GMLeftRightHand));
        String[][] str10 =
                {{getStr(R.string.GMLeftHand),getStr(R.string.GMRightHand),}
                        ,{"83021000","83021001",}};
        item0x8310.setItemDialogStr(str10);

        item0x8311.setItemTitle(getStr(R.string.GMAdaptiveLighting));
        String[][] str11 =
                {{getStr(R.string.GMAdaptiveParam1),getStr(R.string.GMAdaptiveParam2),}
                        ,{"83021100","83021101",}};
        item0x8311.setItemDialogStr(str11);

        item0x8312.setItemTitle(getStr(R.string.GMAutoMirrorFolding));
        String[][] str12 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83021200","83021201",}};
        item0x8312.setItemDialogStr(str12);

        item0x8313.setItemTitle(getStr(R.string.GMAutoMirrorFolding));
        String[][] str13 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83021300","83021301",}};

        String[][] str13_XL =
                {{getStr(R.string.hw_gm_close),getStr(R.string.GMBothSide),
                getStr(R.string.GMDriverSide), getStr(R.string.GMPassengerSide)}
                        ,{"83021300","83021301","83021302","83021303"}};
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_GM_16MALIBU) {
            item0x8313.setItemDialogStr(str13_XL);
        }else {
            item0x8313.setItemDialogStr(str13);
        }

        item0x8314.setItemTitle(getStr(R.string.GMEasyExit));
        String[][] str14 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83021400","83021401",}};
        item0x8314.setItemDialogStr(str14);

        item0x8315.setItemTitle(getStr(R.string.GMAutoMemRecall));
        String[][] str15 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83021500","83021501",}};
        item0x8315.setItemDialogStr(str15);

        item0x8316.setItemTitle(getStr(R.string.GMSideblindZoneAlarm));
        String[][] str16 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83021600","83021601",}};
        item0x8316.setItemDialogStr(str16);

        item0x8317.setItemTitle(getStr(R.string.GMLeaveAutoLock));
        String[][] str17 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),
                getStr(R.string.GMOnAndHorn)}
                        ,{"83021700","83021701","83021702",}};
        item0x8317.setItemDialogStr(str17);

        item0x8318.setItemTitle(getStr(R.string.GMAutoWipe));
        String[][] str18 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83021800","83021801",}};
        item0x8318.setItemDialogStr(str18);

        item0x831B.setItemTitle(getStr(R.string.hw_gm_tele_win_ctrl));
        String[][] str1B =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83021B00","83021B01",}};
        item0x831B.setItemDialogStr(str1B);

        item0x831C.setItemTitle(getStr(R.string.advanced_ramp_starting_aid));
        String[][] str1C =
                {{getStr(R.string.hw_gm_high_park),getStr(R.string.hw_gm_standard_stop),}
                        ,{"83021C00","83021C01",}};
        item0x831C.setItemDialogStr(str1C);

        item0x831D.setItemTitle(getStr(R.string.GMAdaptiveCruise));
        String[][] str1D =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83021D00","83021D01",}};
        item0x831D.setItemDialogStr(str1D);

        item0x831E.setItemTitle(getStr(R.string.hw_gm_adapt_front_light));
        String[][] str1E =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_cornor_cur_light),getStr(R.string.hw_gm_smart_light),}
                        ,{"83021E00","83021E01","83021E02"}};
        item0x831E.setItemDialogStr(str1E);

        item0x831F.setItemTitle(getStr(R.string.hw_gm_adapt_front_light));
        String[][] str1F =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83021F00","83021F01",}};
        item0x831F.setItemDialogStr(str1F);

        item0x8320.setItemTitle(getStr(R.string.hw_gm_adapt_front_light));
        String[][] str20 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83022000","83022001",}};
        item0x8320.setItemDialogStr(str20);

        item0x8321.setItemTitle(getStr(R.string.hw_gm_rear_car_pass_warn));
        String[][] str21 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"83022100","83022101",}};
        item0x8321.setItemDialogStr(str21);

        item0x8322.setItemTitle(getStr(R.string.str_collision_alert));
        String[][] str22 =
                {{getStr(R.string.beep),getStr(R.string.str_safety_alert_seat),}
                        ,{"83022200","83022201",}};
        item0x8322.setItemDialogStr(str22);

        item0x8323.setItemTitle(getStr(R.string.str_collision_forward));
        String[][] str23 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.str_alert) ,getStr(R.string.str_alert_brake),}
                        ,{"83022300","83022301","83022302"}};
        item0x8323.setItemDialogStr(str23);

        item0x8324.setItemTitle(getStr(R.string.str_collision_forward));
        String[][] str24 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
                        ,{"83022400","83022401",}};
        item0x8324.setItemDialogStr(str24);

        item0x8325.setItemTitle(getStr(R.string.str_collision_forward));
        String[][] str25 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.str_on_open_close), getStr(R.string.str_on_open_only)}
                        ,{"83022500","83022501","83022502",}};
        item0x8325.setItemDialogStr(str25);

        item0x8380.setItemTitle(getStr(R.string.HDF1_FractoryReset));
        String[][] str80 =
                {{getStr(R.string.ok),}
                        ,{"83028001",}};
        item0x8380.setItemDialogStr(str80);

        item0x8200.setItemTitle(getStr(R.string.GMAutoFanSpeed));
        String[][] str8200 =
                {{getStr(R.string.Low),getStr(R.string.Middle),getStr(R.string.High),}
                        ,{"83028200","83028201","83028202"}};
        item0x8200.setItemDialogStr(str8200);

        item0x8201.setItemTitle(getStr(R.string.GMAutoQualitySensor));
        String[][] str8201 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.GMLowSensitivity),getStr(R.string.GMHighSensitivity),}
                        ,{"82020100","82020101","82020102"}};
        item0x8201.setItemDialogStr(str8201);

        item0x8202.setItemTitle(getStr(R.string.GMAjustTemp));
        String[][] str8202 =
                {{getStr(R.string.GMSync),getStr(R.string.GMAsync),getStr(R.string.GMLasttime),}
                        ,{"82020200","82020201","82020202"}};
        item0x8202.setItemDialogStr(str8202);

        item0x8203.setItemTitle(getStr(R.string.GMAutoRear));
        String[][] str8203 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
                        ,{"82020300","82020301",}};
        item0x8203.setItemDialogStr(str8203);

        item0x8204.setItemTitle(getStr(R.string.GMAutoFront));
        String[][] str8204 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)}
                        ,{"82020400","82020401",}};
        item0x8204.setItemDialogStr(str8204);

        item0x8205.setItemTitle(getStr(R.string.GMAutoSeatHeat));
        String[][] str8205 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),getStr(R.string.GMDriverSide)}
                        ,{"82020500","82020501","82020502"}};
        item0x8205.setItemDialogStr(str8205);

        item0x8206.setItemTitle(getStr(R.string.GMAirStartMode));
        String[][] str8206 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),
                        getStr(R.string.djgm_SetAsLastTime)}
                        ,{"82020600","82020601","82020602"}};
        item0x8206.setItemDialogStr(str8206);

        item0x8208.setItemTitle(getStr(R.string.hw_gm_auto_seat_heat));
        String[][] str8208 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"82020800","82020801"}};
        item0x8208.setItemDialogStr(str8208);

        item0x8209.setItemTitle(getStr(R.string.hw_bk_temp_u));
        String[][] str8209 =
                {{getStr(R.string.Centigrade),getStr(R.string.Fahrenheit),}
                        ,{"82020900","82020901"}};
        item0x8209.setItemDialogStr(str8209);

        item0x820A.setItemTitle("Elevated Idle");
        String[][] str820A =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"82020A00","82020A01"}};
        item0x820A.setItemDialogStr(str820A);

        item0x8241.setItemTitle(getStr(R.string.GMAutoSeatHeat));
        String[][] str8241 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"82024100","82024101"}};
        item0x8241.setItemDialogStr(str8241);

        item0x8242.setItemTitle(getStr(R.string.GMAutoSeatHeat));
        String[][] str8242 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"82024200","82024201"}};
        item0x8242.setItemDialogStr(str8242);

        item0x8243.setItemTitle(getStr(R.string.GMAutoSeatWind));
        String[][] str8243 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),}
                        ,{"82024300","82024301"}};
        item0x8243.setItemDialogStr(str8243);

        item0x8244.setItemTitle(getStr(R.string.GMRearAirStartMode));
        String[][] str8244 =
                {{getStr(R.string.hw_gm_close),getStr(R.string.GMRearAirParam),
                getStr(R.string.GMLasttime)}
                        ,{"82024400","82024401","82024402"}};
        item0x8244.setItemDialogStr(str8244);

        itemLanguage.setItemTitle(getStr(R.string.CarLanguage));
        String[][] strLanguage =
                {{getStr(R.string.HDF1_CN),getStr(R.string.HDF1_EN),
                        getStr(R.string.German),getStr(R.string.Italian), getStr(R.string.French),
                        getStr(R.string.Swedish),getStr(R.string.Spanish),getStr(R.string.Dutch),
                        getStr(R.string.Portuguese),getStr(R.string.Norwegian),getStr(R.string.finnish),
                        getStr(R.string.danish),getStr(R.string.Polish), getStr(R.string.Turkish),
                        getStr(R.string.raise_language_arabic)}
                        ,{"870100","870101","870102","870103","870104","870105",
                        "870106","870107","870108","870109","87010A","87010B",
                        "87010C","87010D","87010E","87010F"}};
        itemLanguage.setItemDialogStr(strLanguage);

        itemWarmVoice.setItemTitle(getStr(R.string.GMChimelVolume));
        String[][] strWarmVoice =
                {{"0","1","2","3","4","5",
                "6","7","8","9","10","11","12","13","14","15"},
                        {"880100","880101","880102","880103","880104","880105",
                                "880106","880107","880108","880109","88010A","88010B",
                                "88010C","88010D","88010E","88010F"}
        };
        itemWarmVoice.setItemDialogStr(strWarmVoice);

        itemRadarInfo.setItemTitle(getStr(R.string.Peugeot_RearRadar));
        String[][] strRadarSwitch =
                {{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open),
                getStr(R.string.str_follows_radar_on)},
                        {"840100","840101","840102",}
                };
        itemRadarInfo.setItemDialogStr(strRadarSwitch);

        itemAirType.setItemTitle(getStr(R.string.air_type));
        String[][] strAirType =
                {{getStr(R.string.raise_besturn_air_auto),getStr(R.string.raise_besturn_air_manual)}
                        ,{"CA0100","CA0101",}};
        itemAirType.setItemDialogStr(strAirType);
        int airTypeValue = (int) mSharedPreferencesUtil.get("xp_gm_air",0);
        itemAirType.setItemIndex(airTypeValue);

        settingList.clear();
        settingList = addToSettingItem(settingList, item0x8300);
        settingList = addToSettingItem(settingList, item0x8301);
        settingList = addToSettingItem(settingList, item0x8302);
        settingList = addToSettingItem(settingList, item0x8303);
        settingList = addToSettingItem(settingList, item0x8304);
        settingList = addToSettingItem(settingList, item0x8305);
        settingList = addToSettingItem(settingList, item0x8306);
        settingList = addToSettingItem(settingList, item0x8307);
        settingList = addToSettingItem(settingList, item0x8308);
        settingList = addToSettingItem(settingList, item0x8309);
        settingList = addToSettingItem(settingList, item0x830C);
        settingList = addToSettingItem(settingList, item0x830D);
        settingList = addToSettingItem(settingList, item0x830E);
        settingList = addToSettingItem(settingList, item0x830F);
        settingList = addToSettingItem(settingList, item0x8310);
        settingList = addToSettingItem(settingList, item0x8311);
        settingList = addToSettingItem(settingList, item0x8312);
        settingList = addToSettingItem(settingList, item0x8313);
        settingList = addToSettingItem(settingList, item0x8314);
        settingList = addToSettingItem(settingList, item0x8315);
        settingList = addToSettingItem(settingList, item0x8316);
        settingList = addToSettingItem(settingList, item0x8317);
        settingList = addToSettingItem(settingList, item0x8318);
        settingList = addToSettingItem(settingList, item0x831B);
        settingList = addToSettingItem(settingList, item0x831C);
        settingList = addToSettingItem(settingList, item0x831D);
        settingList = addToSettingItem(settingList, item0x831E);
        settingList = addToSettingItem(settingList, item0x831F);
        settingList = addToSettingItem(settingList, item0x8320);
        settingList = addToSettingItem(settingList, item0x8321);
        settingList = addToSettingItem(settingList, item0x8322);
        settingList = addToSettingItem(settingList, item0x8323);
        settingList = addToSettingItem(settingList, item0x8324);
        settingList = addToSettingItem(settingList, item0x8325);
        settingList = addToSettingItem(settingList, itemLanguage);
        settingList = addToSettingItem(settingList, itemWarmVoice);
        settingList = addToSettingItem(settingList, item0x8380);

        settingList_air.clear();
        if(CanApp.getCanBusType() != AutoCanBusType.eCBT_XP_GM_10COMARO){
            settingList_air = addToSettingItem(settingList_air, itemAirType);
        }
        settingList_air = addToSettingItem(settingList_air, item0x8200);
        settingList_air = addToSettingItem(settingList_air, item0x8201);
        settingList_air = addToSettingItem(settingList_air, item0x8202);
        settingList_air = addToSettingItem(settingList_air, item0x8203);
        settingList_air = addToSettingItem(settingList_air, item0x8204);
        settingList_air = addToSettingItem(settingList_air, item0x8205);
        settingList_air = addToSettingItem(settingList_air, item0x8206);
        settingList_air = addToSettingItem(settingList_air, item0x8208);
        settingList_air = addToSettingItem(settingList_air, item0x8209);
        settingList_air = addToSettingItem(settingList_air, item0x820A);
        settingList_air = addToSettingItem(settingList_air, item0x8241);
        settingList_air = addToSettingItem(settingList_air, item0x8242);
        settingList_air = addToSettingItem(settingList_air, item0x8243);
        settingList_air = addToSettingItem(settingList_air, item0x8244);

        menuSetting.setMenuTitle(getStr(R.string.bmw_car_set_info));
        menuSetting.setSettingItem(settingList);

        menuSetting_air.setMenuTitle(getStr(R.string.airset));
        menuSetting_air.setSettingItem(settingList_air);
        allMenu = addToMenu(allMenu, menuSetting);
        allMenu = addToMenu(allMenu, menuSetting_air);
    }

    private void ReadAdapterInfo(byte[] pData, int size){

        if( (pData[2] & 0xff) == 0x00 ) {
            item0x8200.setVisible(Util.getData(pData[3], 0) == 1);
            item0x8201.setVisible(Util.getData(pData[3], 1) == 1);
            item0x8206.setVisible(Util.getData(pData[3], 2) == 1);
            item0x8204.setVisible(Util.getData(pData[3], 3) == 1);
            item0x8203.setVisible(Util.getData(pData[3], 4) == 1);
            item0x8202.setVisible(Util.getData(pData[3], 5) == 1);
            item0x8205.setVisible(Util.getData(pData[3], 6) == 1);
            item0x8242.setVisible(Util.getData(pData[3], 7) == 1);
        }else if( (pData[2] & 0xff) == 0x01 ) {
            item0x8316.setVisible(Util.getData(pData[3], 1) == 1);
        }else if ( (pData[2] & 0xff) ==0x02){
            item0x8309.setVisible(Util.getData(pData[3], 0) == 0);
            item0x830E.setVisible(Util.getData(pData[3], 1) == 0);
            item0x8315.setVisible(Util.getData(pData[3], 2) == 0);
            item0x8314.setVisible(Util.getData(pData[3], 3) == 0);
            item0x8313.setVisible(Util.getData(pData[3], 4) == 0);
            item0x8312.setVisible(Util.getData(pData[3], 5) == 0);
            item0x8318.setVisible(Util.getData(pData[3], 6) == 0);
        }else if ( (pData[2] & 0xff) ==0x03){
            item0x8300.setVisible(Util.getData(pData[3], 0) == 0);
            item0x8301.setVisible(Util.getData(pData[3], 1) == 0);
        }else if ( (pData[2] & 0xff) ==0x04){
            item0x8302.setVisible(Util.getData(pData[3], 0) == 0);
            item0x8304.setVisible(Util.getData(pData[3], 1) == 0);
            item0x8303.setVisible(Util.getData(pData[3], 2) == 0);
            item0x8305.setVisible(Util.getData(pData[3], 3) == 0);
        }else if ( (pData[2] & 0xff) ==0x05){
            item0x8306.setVisible(Util.getData(pData[3], 0) == 0);
            item0x8307.setVisible(Util.getData(pData[3], 1) == 0);
            item0x8308.setVisible(Util.getData(pData[3], 2) == 0);
            item0x830F.setVisible(Util.getData(pData[3], 3) == 0);
            item0x830C.setVisible(Util.getData(pData[3], 4) == 0);
            item0x830D.setVisible(Util.getData(pData[3], 5) == 0);
            item0x8317.setVisible(Util.getData(pData[3], 6) == 0);
        }

        initSetting();

        mData.setRefreshType(CanBaseData.CanDriveInfo);
        NotifyUI(mData, pData[0]);
    }

    private void ReadFrontRadarInfo(byte[] pData, int size) {
        mRadarVedioView.mFrontLeft = GetRadarLevel(pData[2]);
        mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[3]);
        mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[4]);
        mRadarVedioView.mFrontRight = GetRadarLevel(pData[5]);

        mFrontRadarView.mFrontLeft = GetRadarLevel(pData[2]);
        mFrontRadarView.mFrontMidLeft = GetRadarLevel(pData[3]);
        mFrontRadarView.mFrontMidRight = GetRadarLevel(pData[4]);
        mFrontRadarView.mFrontRight = GetRadarLevel(pData[5]);
        if (mbackCarStatus == START) {
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshUpdata();
            }
        } else {
            if ((pData[2] + pData[3] + pData[4] + pData[5] > 0)
                    || mFrontRadarView.mRearLeft != 8
                    || mFrontRadarView.mRearMidLeft != 8
                    || mFrontRadarView.mRearMidRight != 8
                    || mFrontRadarView.mRearRight != 8) {
                mFrontRadarView.Refresh();
            } else {
                mFrontRadarView.HideMsg();
            }
        }
    }

    private void ReadRearRadarInfo(byte[] pData, int size) {
        mRadarVedioView.mRearLeft = GetRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = GetRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight = GetRadarLevel(pData[4]);
        mRadarVedioView.mRearRight = GetRadarLevel(pData[5]);

        mFrontRadarView.mRearLeft = GetRadarLevel(pData[2]);
        mFrontRadarView.mRearMidLeft = GetRadarLevel(pData[3]);
        mFrontRadarView.mRearMidRight = GetRadarLevel(pData[4]);
        mFrontRadarView.mRearRight = GetRadarLevel(pData[5]);

        if (mbackCarStatus == START) {
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshUpdata();
            }
        } else {
            if ((pData[2] + pData[3] + pData[4] + pData[5] > 0)
                    || mFrontRadarView.mFrontLeft != 8
                    || mFrontRadarView.mFrontMidLeft != 8
                    || mFrontRadarView.mFrontMidRight != 8
                    || mFrontRadarView.mFrontRight != 8
                    || mFrontRadarView.mFrontLeftWide != 8
                    || mFrontRadarView.mFrontRightWide != 8) {
                mFrontRadarView.Refresh();
            } else {
                mFrontRadarView.HideMsg();
            }
        }
    }

    /**
     *
     * @param data
     * @return 8不显示 7最近 1最远
     */
    private int GetRadarLevel(int data) {
        int radarLevel = 8;
        if (data>=1 && data<=7){
            radarLevel=8-data;
        }
        return radarLevel;
    }

    @Override
    public void beforeBack() {
        // TODO Auto-generated method stub
        super.beforeBack();
        if (mFrontRadarView.getShow()) {
            mFrontRadarView.HideMsg();
        }
    }

    private void ReadVersionInfo(byte[] pData, int size) {

        String isoString = "";
        try {
            isoString = new String(pData, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        isoString = isoString.substring(2, 17);
        mData.CanVersion = isoString;
        mData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mData, pData[0]);
    }

    public void ReadCarInfo1(byte[] pData, int size){
        mData.mBattery=(pData[3] & 0xFF)*0.1f;
        mData.mLeftTurnLamp=Util.getData(pData[5],7);
        mData.mRightTurnLamp=Util.getData(pData[5],6);
        mData.mDistance=Util.get4byteToInt(pData[6],pData[7],pData[8],pData[9]);
        mData.window_rf = Util.getData(pData[2],7);
        mData.window_lf = Util.getData(pData[2],6);
        mData.window_rr = Util.getData(pData[2],5);
        mData.window_lr = Util.getData(pData[2],4);

        if(Util.getData(pData[4], 7) == 1){
            mData.outdoortemp =
                    (Util.getData(pData[4], 0, 7) - 256)
                            + mServiceContext.getString(R.string.Centigrade);
        }else{
            mData.outdoortemp = (Util.getData(pData[4], 0, 6))
                    + mServiceContext.getString(R.string.Centigrade);
        }

        mData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mData, 0);

        mData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mData, pData[0]);
    }

    public void ReadCarInfo2(byte[] pData, int size){
        mData.mTransmitter=Util.get2byteToInt(pData[2],pData[3]);
        mData.mFuelConsumption=Util.get2byteToInt(pData[4],pData[5])*0.1f;
        mData.park_info= pData[6]&0xFF;
        mData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mData, pData[0]);
    }

    public void ReadDoorInfo(byte[] pData, int size){
        if(mDoorView.mFrontRight!=Util.getData(pData[2], 7)
                ||mDoorView.mFrontLeft!=Util.getData(pData[2], 6)
                ||mDoorView.mRearRight!=Util.getData(pData[2], 5)
                ||mDoorView.mRearLeft!=Util.getData(pData[2], 4)
                ||mDoorView.mRear!=Util.getData(pData[2], 3)
                ||mDoorView.mFront!=Util.getData(pData[3], 7)){
            mDoorView.mFrontRight = Util.getData(pData[2], 7);
            mDoorView.mFrontLeft = Util.getData(pData[2], 6);
            mDoorView.mRearRight = Util.getData(pData[2], 5);
            mDoorView.mRearLeft = Util.getData(pData[2], 4);
            mDoorView.mRear = Util.getData(pData[2], 3);
            mDoorView.mFront = Util.getData(pData[3], 7);
            int nIsHasOneOpen = mDoorView.mFront+mDoorView.mRear + mDoorView.mFrontLeft
                    + mDoorView.mFrontRight + mDoorView.mRearLeft
                    + mDoorView.mRearRight;
            if (nIsHasOneOpen > 0) {
                mDoorView.Refresh();
            } else {
                mDoorView.HideMsg();
            }
        }
    }

    private void ReadAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 1;
        short tmpdata = (short) ((pData[2] & 0xFF) + ((pData[3] & 0xFF) << 8));
        if (tmpdata > 0) {//左转
            direction = 1;
            eps = tmpdata / 144;
        } else {
            direction = -1;
            eps = -(tmpdata / 144);
        }
        if (eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    private void ReadCompassInfo(byte[] pData, int size) {
        mData.mCompassState = (short) Util.getData(pData[2], 7);
        mData.mCompassArea = (short) Util.getData(pData[2], 0, 3);
        mData.mCompassAngle = (float) ((pData[3] & 0xFF) * 1.5);
        NotifyUI(mData, (pData[0] & 0xFF));
    }

    float step = 0.5f;
    private void ReadRearAirInfo(byte[] pData, int size){

        air_obj_rear.windLevelMax(6);
        if(Util.getData(pData[3], 0, 3) == 1){
            air_obj_rear.autoMode(1);
            air_obj_rear.windMode(MyContants.WM_AUTO);
        }else {
            air_obj_rear.autoMode(0);
            air_obj_rear.windMode(dealRearWindMode(Util.getData(pData[3], 0, 3)));
        }
        air_obj_rear.windLevel(Util.getData(pData[3], 4, 7));
        if ((pData[2] & 0xFF) == 0x00) {
            air_obj_rear.setLeftTemp("LO");
            air_obj_rear.setRightTemp("LO");
        } else if ((pData[2] & 0xFF) == 0x81) {
            air_obj_rear.setLeftTemp("HI");
            air_obj_rear.setRightTemp("HI");
        } else if ((pData[2] & 0xFF) == 0xFF) {
            air_obj_rear.setLeftTemp("--");
            air_obj_rear.setRightTemp("--");
        } else {
            float temp =Util.get1byteToShort(pData[2]) * step;
            air_obj_rear.setLeftTemp(temp + getStr(R.string.Centigrade));
            air_obj_rear.setRightTemp(temp + getStr(R.string.Centigrade));
        }

        if (CanApp.air_show && air_obj_rear.getWind_level() > 0) {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
            mAirView_rear.Refresh();
        } else {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
        }

        mData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mData, 0);
    }

    private void ReadShowRearAirCtrl(byte[] pData, int size){
        if (pData[2]==0x01) {
            if (mServiceContext != null) {
                Intent intent = new Intent(mServiceContext,
                        CanActivity.class);
                intent.putExtra("ToFragment",
                        GM_AirSetFragment.class.getName());
                mServiceContext.startActivity(intent);
            }
        }
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

    }

    /**
     * 收音信息回调接口，被动调用
     *
     * @return
     */
    @Override
    public boolean RadioInfo() {
        return false;
    }

    /**
     * 音量回调接口
     *
     * @param isMute 是否静音
     * @param vol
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
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        return mGMMenuItemData;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null){
            return;
        }
        if (imageID == R.drawable.can_setting) {
            ((CanActivity) canActivity).switchFragment(HW_SettingFragmet.class.getName());
        }else if (imageID == R.drawable.can_info) {
            ((CanActivity) canActivity)
                    .switchFragment(GMInfoFragment.class
                            .getName());
        }else if (imageID == R.drawable.can_gps_n) {
            ((CanActivity) canActivity)
                    .switchFragment(GMCompassFragment.class
                            .getName());
        }else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        }else if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }else if( imageID == R.drawable.can_onstar){
                ((CanActivity) canActivity)
                        .switchFragment(GMOnstarFragment_SimpleSoft.class
                                .getName());
        }
    }

    @Override
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext,
                    Fragment_AirSetMondeo.class.getName());
        }
    }

    private void ReadOnstarCallNumInfo(byte[] pData, int size){
        byte bCallNum[] = new byte[20];
        int nCount = 0;

        for( int i = 0; i < 10; i++){
            byte bDataL = (byte) ((byte) (pData[i+2] >> 4)&0x0F);
            byte bDataH = (byte) (pData[i+2]&0x0F);

            mData.m_strOnstarCallNum[2*i] = bDataL;
            mData.m_strOnstarCallNum[2*i+1] = bDataH;
        }

        if( mData.m_bIsOnstarFunc == 1 ){
            if( mData.m_bAudioStatus == 1 ){

                mOnstarWindow_XP.RefreshWithoutTimeout();
                //}
            }
            if( mData.m_bAudioStatus == 0 ){
                mOnstarWindow_XP.HideMsg();
                for( int i = 0 ; i < 20 ; i++ ){
                    mData.m_strOnstarCallNum[i] = 0;
                }
            }
        }
    }

    private void ReadOnstarStatusInfo(byte[] pData, int size){
        mData.m_bOnstarCallStatus = (byte)Util.getData(pData[2], 0, 7);

        //mCanbusData.nIsOnstarFunction = 1;
        if (mData.m_bOnstarCallStatus!=0) {
            mData.m_bAudioStatus=1;

        }else{
            mData.m_bAudioStatus=0;
        }

        Log.d("gmajx", "---------------mCanbusData.m_bAudioStatus="+mData.m_bAudioStatus
                +"  mCanbusData.m_bOnstarCallStatus="+mData.m_bOnstarCallStatus
        );


        if( mData.m_bIsOnstarFunc == 1 ){
            //通过 音频通道判断 安吉星开启状态。bit7：1 开启。0关闭。
            //实车收到的开启命令：08 01 80 ** 。**校验码。   备注：0x80  (B)1000 0000
            //实车收到的关闭命令：08 01 00 ** 。**校验码。   备注：0x00  (B)0000 0000

            int Mode = mCurMode;
            if (mData.m_bAudioStatus == 1) {
                //Log.d("gmajx", "-------------------ReadOnstarStatusInfo RefreshWithoutTimeout Raise on" );
                mOnstarWindow_XP.RefreshWithoutTimeout();
                //add by lhr  set the last mode
                //只记录上一次源，但是不记录FRONT_AUX
                if (Mode != AppMode.FRONT_AUX) {
                   // setLastMode(Mode);
                }
              //  SaveFrontAvinType();
                //}
            }
            if (mData.m_bAudioStatus == 0) {
                for (int i = 0; i < 20; i++) {
                    mData.m_strOnstarCallNum[i] = 0;
                }

                if (Mode == AppMode.FRONT_AUX) {
                   // changeMode();
                }

                mOnstarWindow_XP.HideMsg();
            }
        } else {
            if (mOnstarWindow_XP.getShow()) {
                int Mode = mCurMode;
                for( int i = 0 ; i < 20 ; i++ ){
                    mData.m_strOnstarCallNum[i] = 0;
                }

                // Log.d("gmajx", "-------------------ReadOnstarStatusInfo RefreshWithoutTimeout Raise off 000" );
                mOnstarWindow_XP.RefreshWithoutTimeout();

                if( Mode==AppMode.FRONT_AUX ){
                 //   changeMode();
                }

                mOnstarWindow_XP.HideMsg();
            }
        }
    }

    private void ReadOnstarInfo(byte[] pData, int size){
        if (pData[0] == 0x1F){
            mData.onstart_wireless_network_info = getGB2312Str(pData, size);
        }else if (pData[0] == 0x41){
            mData.onstart_link_point = getASCIIStr(pData, size);
        }else if (pData[0] == 0x42){
            mData.onstart_link_pwd = getASCIIStr(pData, size);
        }

        mData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mData, pData[0]);
    }

    private String getASCIIStr(byte[] pData, int size) {
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            //// TODO Auto-generated catch block
            e.printStackTrace();
        }
        data = null;
        return isoString;
    }

    private String getGB2312Str(byte[] pData, int size) {
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "GB2312");
        } catch (UnsupportedEncodingException e) {
            //// TODO Auto-generated catch block
            e.printStackTrace();
        }
        data = null;
        return isoString;
    }

    @Override
    public IAir getAirBean_rear() {
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

    @Override
    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        }
        return mAirView_rear;
    }

    @Override
    public IAir getAirBean() {
        if(air_obj==null) {
            air_obj=new AIR();
        }
        return air_obj;
    }

    @Override
    public CanAirWindowDisp getAirWindow() {
        if(mAirView==null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        }
        return  mAirView;
    }

    @Override
    public void NaviInfoChange(Intent intent) {
        super.NaviInfoChange(intent);
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0x82;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x07;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x02;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x03;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x04;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x05;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x06;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x07;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x08;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x09;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x0A;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x0B;
                }
                break;
            case R.id.air_set_wind_up:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x0C;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x14;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x15;
                }
                break;
            case R.id.air_set_left_t_add_rear:
            case R.id.air_set_right_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x61;
                }
                break;
            case R.id.air_set_left_t_dec_rear:
            case R.id.air_set_right_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x62;
                }
                break;
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x63;
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x64;
                }
                break;
            case R.id.air_set_wind_palle_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x65;
                }
                break;
            case R.id.air_set_wind_pall_down_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x66;
                }
                break;
            case R.id.air_set_wind_down_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x67;
                }
                break;
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x68;
                }
                break;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }
        return super.callBackOnTouch(v, event);
    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();

        Time t = new Time();
        t.setToNow();
        if(t.second % 10 == 0) {
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_GM_10COMARO){
                sendStringCmd("CA0102");
            }else {
                if(itemAirType != null){
                    if(itemAirType.getItemIndex() == 0 ) {
                        sendStringCmd("CA0100");
                    }else {
                        sendStringCmd("CA0101");
                    }
                }
            }
        }
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if(iSettingItem.getItemTitle().equals(getStr(R.string.air_type))){
            itemAirType.setItemIndex(which);
            mSharedPreferencesUtil.put("xp_gm_air",which);
            mData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mData, 0);
        }
    }

    //倒车请求转角数据
    @Override
    public void RequestEvery200ms() {
        if(CanDataBaseDecorder.START==mbackCarStatus){
            byte[] pData = new byte[3];
            pData[0] = (byte) 0x90;
            pData[1] = 0x01;
            pData[2] = 0x26;
            sendCmdToCan(pData, pData.length);
        }
    }
}
