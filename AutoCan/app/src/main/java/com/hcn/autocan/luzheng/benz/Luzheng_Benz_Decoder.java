package com.hcn.autocan.luzheng.benz;

import android.content.Context;
import android.os.Message;
import android.util.Log;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
/**
 * @author longwenling modify
 *20200410
 * 奔驰增加空调和车门车速通信协议V5版本 20170608
 * 适用于：奔驰 B200、Viano、Vito、sprinter、02款S350、ML350（竖屏）
 *  奔驰全兼容（横屏）
 */

public class Luzheng_Benz_Decoder extends CanDataBaseDecorder {

    private static final String TAG = "Luzheng_Benz_Decoder";
    boolean isMute = false;
    boolean isBtActived = false;
    private int mSwcKeyStatus = 0;// B200
    // byte[] lastShowData = new byte[16];
    int lastBal, lastFad, lastVol;
    Luzheng_Benz_Data mCanbusData = null;
    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    private FrontRadarWindow mFrontRadarView = null;

    public Luzheng_Benz_Decoder(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        // TODO Auto-generated constructor stub
        //lastBal = CanApp.GetInstance().getISettingManager().getBalance();//LBW
        //lastFad = CanApp.GetInstance().getISettingManager().getFade();
        lastVol = mVol;
        mCanbusData = new Luzheng_Benz_Data();
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
                this);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarVedioView.SetRadarDisplay(0, true);
        mCanbusData.CanVersion = "BENZ_L01";
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        sendStringCmd("810101");
    }

    @Override
    public void ModeChangCallBack(int arg0, String arg1) {
        SendData(canBusSource, arg0, 0);
    }

    private byte [] airArr = null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        byte bType = pData[0];
        switch (bType) {
            case 0x01:
                if (pData[2] != 0) {
                    handleSWCPress(pData[2] & 0xFF);
                } else {
                    handleSWCRelease(mCurrentSWCKeyCode);
                    prekeycode = 0x00;
                }
                break;
            case 0x22:
                ReadDoorInfo(pData, size);
                break;
            case 0x24:
                readAngleInfo(pData, size);
                break;
            case 0x21:
                if(!Util.isPort()) return false;
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x04:
            case 0x05:
                ReadRadarInfo(pData, size);
                break;
            default:
                break;
        }
        return false;
    }

    private int prekeycode = 0x00;

    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub
        if (keycode == prekeycode)
            return;// SWC 没有release
        prekeycode = keycode;

        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch (keycode) {
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x50:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x51:
//                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
//                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
//                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
//                } else {
//                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
//                }
                break;
            default:
                mCurrentSWCKeyCode = 0;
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
        if (keycode != 0x00) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }

    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    //车门数据有变化才刷新
    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {
        mDoorView.mFront = Util.getData(pData[2], 5, 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 0, 0);
        mDoorView.mFrontRight = Util.getData(pData[2], 1, 1);
        mDoorView.mRear = Util.getData(pData[2], 4, 4);
        mDoorView.mRearLeft = Util.getData(pData[2], 2, 2);
        mDoorView.mRearRight = Util.getData(pData[2], 3, 3);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != pData[2])
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = pData[2];
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *
     * @param
     */
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        eps = pData[2] & 0xff;
        if (eps <= 0x32) {
            direction = 1;
        } else {
            direction = -1;
            eps = eps - 0x80;
        }
        if (eps == 0 || eps == 0x80) {
            eps = 0;
        }
        //Log.i(TAG, "esp "+eps);
        //Log.i(TAG, "direction "+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new Luzheng_Benz_Data();
        }
        return mCanbusData;
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if(pData[0]==0x04) {
            mRadarVedioView.mRearLeft = getRadarLevelFormDis(pData[2]);
            mRadarVedioView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
            mRadarVedioView.mRearMidRight = getRadarLevelFormDis(pData[4]);
            mRadarVedioView.mRearRight = getRadarLevelFormDis(pData[5]);
            mFrontRadarView.mRearLeft = getRadarLevelFormDis(pData[2]);
            mFrontRadarView.mRearMidLeft = getRadarLevelFormDis(pData[3]);
            mFrontRadarView.mRearMidRight = getRadarLevelFormDis(pData[4]);
            mFrontRadarView.mRearRight = getRadarLevelFormDis(pData[5]);
        }
        if(pData[0]==0x05) {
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
        if( radarData >=1&&radarData<=7 ){
            level = 8-radarData;
        } else{
            level = 8;
        }
        return level;
    }
    public void eqBalanceInfoChang() {

//        int mBal = 0;
//        int mFad = 0;
//        //mBal = CanApp.GetInstance().getISettingManager().getBalance();//LBW
//        //mFad = CanApp.GetInstance().getISettingManager().getFade();
//        if ((mFad < 15) && (mFad > -1) && (mFad != lastFad)) {
//            lastFad = mFad;
//
//            byte[] pData = new byte[9];
//            pData[0] = (byte) 0x84;
//            pData[1] = 0x07;
//            pData[2] = 0x05;
//            pData[3] = 0x46;
//            pData[4] = 0x41;
//            pData[5] = 0x44;
//            pData[6] = 0x3A;
//            pData[7] = (byte) (mFad > 0x09 ? 0x31 : 0x20);
//            pData[8] = (byte) (mFad > 0x09 ? (mFad - 10) + 0x30 : mFad + 0x30);
//            sendCmdToCan(pData, pData.length);
//
//            mHandler.removeMessages(0x02);
//            mHandler.sendEmptyMessageDelayed(0x02, 4000);
//        }
//
//        if ((mBal < 15) && (mBal > -1) && (mBal != lastBal)) {
//            lastBal = mBal;
//            byte[] pData = new byte[9];
//            pData[0] = (byte) 0x84;
//            pData[1] = 0x07;
//            pData[2] = 0x04;
//            pData[3] = 0x42;
//            pData[4] = 0x41;
//            pData[5] = 0x4C;
//            pData[6] = 0x3A;
//            pData[7] = (byte) (mBal > 0x09 ? 0x31 : 0x20);
//            pData[8] = (byte) (mBal > 0x09 ? (mBal - 10) + 0x30 : mBal + 0x30);
//            sendCmdToCan(pData, pData.length);
//            mHandler.removeMessages(0x02);
//            mHandler.sendEmptyMessageDelayed(0x02, 4000);
//        }
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
          this.isMute = isMute;
//        if (!isMute) {
//            byte[] pData = new byte[9];
//            pData[0] = (byte) 0x84;
//            pData[1] = 0x07;
//            pData[2] = 0x01;
//            pData[3] = 0x56;
//            pData[4] = 0x4F;
//            pData[5] = 0x4C;
//            pData[6] = 0x3A;
//            if (vol < 10) {
//                pData[7] = 0x20;
//            } else {
//                pData[7] = (byte) (vol / 10 + 0x30);
//            }
//            pData[8] = (byte) (vol % 10 + 0x30);
//            sendCmdToCan(pData, pData.length);
//            if (mHandler != null) {
//                mHandler.removeMessages(0x02);
//                mHandler.sendEmptyMessageDelayed(0x02, 4000);
//            }
//        }
    }

    @Override
    public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

        int len = 0;
        byte[] pData = new byte[16];
        if (wParam == 0x8a) {
            wParam = canBusSendSetData;
        }
        switch (wParam) {
            case canBusSource:
                if (lParamH != AppMode.MUSIC && lParamH != AppMode.VIDEO) {
                    MediaInfo.Clear();
                }
                if (lParamH == AppMode.BACKCAR) {
                    len = 0;
                    break;
                } else if (lParamH == AppMode.TUNER) {
                    RadioInfo();
                    break;
                }

                len = SendSource(pData, 30);
                break;

            case canBusMediaInfo:
                if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
                    len = SendMedioInfo(pData, 100);
                }
                break;
            case canBusBTInfo:
                len = SendSource(pData, 30);
                break;

        }

        if (len == 0) {
            return false;
        }
        sendCmdToCan(pData, len);
        return true;
    }

    private int SendSource(byte[] pData, int len) {

        int len2 = 0;
        if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
            len2 = SendMedioInfo(pData, len);
        } else {
            pData[0] = (byte) 0x82;
            pData[1] = 0x09;
            switch (mCurMode) {
                case AppMode.DVD:
                    pData[2] = 0x02;
                    pData[3] = 0;
                    break;
                case AppMode.NAVI:
                    pData[2] = 0x08;
                    pData[3] = 0;
                    break;
                case AppMode.AUX:
                    pData[2] = 0x07;
                    pData[3] = 0;
                    break;
                case AppMode.FRONT_AUX:
                    pData[2] = 0x07;
                    pData[3] = 0;
                    break;
                case AppMode.TV:
                    pData[2] = 0x0a;
                    pData[3] = 0;
                    break;
                case AppMode.BTA2DP: // //
                    pData[2] = 0x09;
                    pData[3] = 0;
                    break;
                case AppMode.BTHFP:
                    pData[2] = 0x09;
                    pData[3] = 0;
                    break;
                case AppMode.IPOD:
                    pData[2] = 0x05;
                    pData[3] = 0;
                    break;
                case CanDataBaseDecorder.POWER_OFF:
                    pData[2] = 0x00;
                    break;
                default:
                    pData[2] = 0x0C;
                    break;
            }

            pData[4] = 0;
            pData[5] = 0;
            pData[6] = 0;
            pData[7] = 0;
            pData[8] = 0;

            if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                    || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
                    || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                isBtActived = true;
            } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                if (isBtActived) {
                    isBtActived = false;
                }
            }
            if (isBtActived) {
                pData[8] = (byte) (pData[8] | 0x04);
            }
            if (isMute) {
                pData[8] = (byte) (pData[8] | 0x08);
            }
            pData[9] = 0;
            pData[10] = 0;
            len2 = 11;
        }
        return len2;
    }

    @Override
    public boolean RadioInfo() {
        // // TODO Auto-generated method stub
        byte[] pData = new byte[30];
        pData[0] = (byte) 0x82;
        pData[1] = 0x09;
        pData[2] = 0x01;
        pData[3] = (byte) 0xff;
        if (RadioInfoData.RadioInfo_band < 3) {
            pData[4] = (byte) ((byte) RadioInfoData.RadioInfo_band + 0x11);
            pData[5] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
            pData[6] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);

        } else {
            pData[4] = (byte) (RadioInfoData.RadioInfo_band - 2 + 0x20);
            pData[5] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
            pData[6] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        }
        if (((RadioInfoData.RadioInfo_FreqNum) % 6) != 0) {
            pData[7] = (byte) ((RadioInfoData.RadioInfo_FreqNum) % 6);
        } else {
            if (RadioInfoData.RadioInfo_FreqNum > 0) {
                pData[7] = (byte) 6;
            } else {
                pData[7] = (byte) 0;
            }

        }

        pData[8] = 0;
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
                || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
            isBtActived = true;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
            if (isBtActived) {
                isBtActived = false;
            }
        }
        if (isBtActived) {
            pData[8] = (byte) (pData[8] | 0x04);
        }
        if (isMute) {
            pData[8] = (byte) (pData[8] | 0x08);
        }
        pData[9] = (byte) 0xff;
        pData[10] = (byte) 0xff;
        if (mCurMode == AppMode.TUNER) {
            sendCmdToCan(pData, 11);
        }

        return false;
    }

    private int SendMedioInfo(byte[] pData, int len) {
        pData[0] = (byte) 0x82;
        pData[1] = 0x09;
        pData[2] = 0x04;
        pData[3] = (byte) 0xff;
        pData[4] = (byte) 0xff;
        pData[5] = (byte) (MediaInfo.mCurrentIndex >> 8 & 0xff);
        pData[6] = (byte) (MediaInfo.mCurrentIndex & 0xff);
        pData[7] = (byte) 0xff;
        pData[8] = (byte) 0;
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING
                || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
                || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
            isBtActived = true;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
            if (isBtActived) {
                isBtActived = false;
            }
        }
        if (isBtActived) {
            pData[8] = (byte) (pData[8] | 0x04);
        }
        if (isMute) {
            pData[8] = (byte) (pData[8] | 0x08);
        }
        pData[9] = (byte) (MediaInfo.MediaInfo_CurPos / 60);
        pData[10] = (byte) (MediaInfo.MediaInfo_CurPos % 60);
        len = 11;
        sendCmdToCan(pData, len);
        return 0;
    }

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        if (msg.what == 0x01) {
            sendCallStatus();
        } else if (msg.what == 0x02) {// 音效和声音显示4S后关闭显示
            byte[] pData = new byte[9];
            pData[0] = (byte) 0x84;
            pData[1] = 0x07;
            pData[2] = 0x00;
            pData[3] = 0x00;
            pData[4] = 0x00;
            pData[5] = 0x00;
            pData[6] = 0x00;
            pData[7] = 0x00;
            pData[8] = 0x00;
            sendCmdToCan(pData, pData.length);
            ModeChangCallBack(mCurMode, "");
        } else if (msg.what == 0x03) {// 通话后更新模式信息
            ModeChangCallBack(mCurMode, "");
        }
    }

    public void BtInfo(int id) {
        switch (id) {
            case 0x01:// mic status
            case 0x02:// audio status
            case 0x04:// Call status
                // sendCallStatus();
                //SendData(canBusBTInfo, 0, 0);
                break;
            case 0x03:// connect status
                break;
            case 0x06: {// number and name
                byte[] pData = new byte[16];

                pData[0] = (byte) 0x83;
                pData[1] = (byte) (BTinfo.mBTCALLNumber.length() + 1);
                String tempString = null;
                if (BTinfo.mBTCALLNumber.length() > 0) {
                    tempString = BTinfo.mBTCALLNumber;
                    pData[2] = (byte) ((1 << 4) | (BTinfo.mBTCALLNumber.length() & 0xff));
                } else {
                    Log.i("TAG", "BtInfo id =" + id
                            + "No name and no number return!");
                    pData[2] = 0;
                    break;
                }
                try {
                    byte temArray[];
                    int len = tempString.getBytes("US-ASCII").length;
                    if (len > 0 && len < 12) {
                        temArray = new byte[len];
                        try {
                            temArray = tempString.getBytes("US-ASCII");
                        } catch (UnsupportedEncodingException e) {
                            // // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                        System.arraycopy(temArray, 0, pData, 3, len);
                        sendCmdToCan(pData, len + 3);
                        mHandler.removeMessages(0x01);
                        mHandler.sendEmptyMessageDelayed(0x01, 1000);
                    }
                } catch (Exception e) {
                    // // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
            break;
            default:
                break;
        }
    }

    // call free must send to can
    public void sendCallStatus() {
        byte[] pData = new byte[3];
        pData[0] = (byte) 0x83;
        pData[1] = 0x01;
        pData[2] = 0;

        switch (BTinfo2.bt_status) {

            case BTinfo2.CALL_STATE_RINGING:
            case BTinfo2.CALL_STATE_DIALING:
            case BTinfo2.CALL_STATE_INCALL:
                isBtActived = true;
                break;
            case BTinfo2.CALL_STATE_FREE:
                if (isBtActived) {
                    isBtActived = false;
                    sendCmdToCan(pData, 3);
                    mHandler.removeMessages(0x03);
                    mHandler.sendEmptyMessageDelayed(0x03, 500);
                }
                break;
            default:
                break;
        }

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        SendData(canBusMediaInfo, 0, 0);
    }

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2],7,7));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 4, 4));
        air_obj.rearDisFog(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.rear(Util.getData(pData[2], 1, 1)); //后空调控制
        air_obj.maxFront(Util.getData(pData[2], 0, 0));
        air_obj.windMode(dealWindMode(Util.getData(pData[3], 7, 7)
            ,Util.getData(pData[3], 6, 6),Util.getData(pData[3], 5, 5)));
        air_obj.windLevelMax(9);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        air_obj.setLeftTemp(getTemp(pData[4] & 0xFF));
        air_obj.setRightTemp(getTemp(pData[5] & 0xFF));
        air_obj.setRest(Util.getData(pData[6],7,7));

       if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
                && CanApp.air_show && Util.getData(pData[3],4,4)==1) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private String getTemp(int data) {
        String tDataStr = "";
        if(data == 0x00) {
            tDataStr = "LO";
        }else if(data == 0xFF) {
            tDataStr = "HI";
        }else {
            tDataStr = data*0.5f +"";
        }
        return tDataStr;
    }

    private int dealWindMode(int dataUp,int dataPall,int dataDown) {
        if(dataUp==0 && dataPall==0 && dataDown==0) {
            return 0;
        }else if(dataUp==1 && dataPall==0 && dataDown==0) {
            return MyContants.WM_UP;
        }else if(dataUp==1 && dataPall==1 && dataDown==0) {
            return MyContants.WM_UP_PARALLEL;
        }else if(dataUp==1 && dataPall==0 && dataDown==1) {
            return MyContants.WM_UP_DOWN;
        }else if(dataUp==0 && dataPall==1 && dataDown==0) {
            return MyContants.WM_PARALLEL;
        }else if(dataUp==0 && dataPall==1 && dataDown==1) {
            return MyContants.WM_PARALLEL_DOWN;
        }else if(dataUp==1 && dataPall==1 && dataDown==1) {
            return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return 0;
    }

    /**=========================================================*/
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
}
