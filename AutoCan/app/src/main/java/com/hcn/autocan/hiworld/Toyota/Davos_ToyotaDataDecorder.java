package com.hcn.autocan.hiworld.Toyota;

import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_MUSIC;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.Toyota.CanbusData_Toyota;
import com.hcn.autocan.hiworld.Toyota.ItemOBDData_hiworld;
import com.hcn.autocan.hiworld.Toyota.ToyotaEQFragment;
import com.hcn.autocan.hiworld.Toyota.ToyotaOilFragment;
import com.hcn.autocan.hiworld.Toyota.ToyotaPowerFragment;
import com.hcn.autocan.hiworld.Toyota.ToyotaTPMSFragment;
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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CD_Item_Bar;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * @author yuhaifeng
 * @Describe 08款达沃斯凯美瑞定制面板
 * @Time 2023/04/13
 */
public class Davos_ToyotaDataDecorder extends CanDataBaseDecorder {

    private final String TAG = "Toyota";
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private IAir air_obj;
    Context mContext = null;

    CanBaseData mCanbusData = null;

    public Davos_ToyotaDataDecorder(Context mContext) {
        super(mContext);
        this.mContext = mContext;
        mCanbusData = getCanbusData();
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
                this);
        mRadarVedioView.SetRadarDisplay(0, true);

        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
    }

    /**
     * 源信息切换
     */
    @Override
    public void ModeChangCallBack(int arg0, String arg1) {
        SendData(canBusSource, arg0, 0);
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[1]) {
            case 0x21:
                readPanelButton(pData);
                break;
            case 0x22:
                panelKnob(pData,size);
                break;
            default:
                break;
        }
        return false;
    }

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
    }

    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();

    }

    @Override
    public void handleSWCPress(int keycode) {
        if (mCurrentSWCKeyCode != 0) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch (keycode) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x03:
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x05:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x0D:// 上
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;

            case 0x0E:// 下
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x0F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }


    @Override
    public void handleSWCRelease(int keycode) {
        if (mCurrentSWCKeyCode == 0) {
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
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if(mCanbusData == null){
            mCanbusData = new CanBaseData() {
            };
        }
        return mCanbusData;
    }

    @Override
    public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
        return false;
    }

    @Override
    public boolean RadioInfo() {
        return false;
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
            int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
            String mTitle, String mAlbum, String mArtist, String mDisplayname,
            int mHour, int mMinute, int mSecond) {
        // // TODO Auto-generated method stub
        SendData(canBusMediaInfo, 0, 0);
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_oil) {
            canActivity.switchFragment(
                    ToyotaOilFragment.class.getName());
        } else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(
                    ToyotaEQFragment.class.getName());
        } else if (imageID == R.drawable.can_power_n) {
            canActivity.switchFragment(
                    ToyotaPowerFragment.class.getName());
        } else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(
                    ToyotaTPMSFragment.class.getName());
        } else if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_cd) {
            sendStringCmd("02F30104");//Source CDC
            canActivity.switchFragment(CanCDFragment.class.getName());
        }else if (imageID == R.drawable.can_kmrodb) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }

    }

    private void readPanelButton(byte[] pData) {
        if (pData[3] == 0x01) {
            if (mCurrentSWCKeyCode != 0) {
                return;
            }
            mbSWCLongPress = false;
            mSWCKeyIntervalTime = System.currentTimeMillis();
            mHandler.removeMessages(SWC_LONG_PRESS);
            switch (pData[2]) {
                case 0x01:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                    break;
                case 0x06:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                    break;
                case 0x09:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                    break;
                case 0x10:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                    break;
                case 0x20:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                    break;
                case 0x24:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                    break;
                case 0x2B:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                    break;
                case 0x30:
                    if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
                            BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING) {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    }else {
                        mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    }
                    break;
                case 0x33:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                    break;
                case 0x34:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                    break;
                case 0x35:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                    break;
                case 0x39://
                    mCurrentSWCKeyCode = K_BACKLIGHT;
                    break;
                case 0x3B:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                    break;
                case 0x42:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                    break;
                case 0x4B:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                    break;
                case 0x5F:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                    break;

            }
        } else if (pData[3] == 0x00) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private int preKnobValue = 0;

    private int mKnobVolume = 0;
    private int mKnobSelect = 0;
    private void panelKnob(byte[] pData, int size){
        int curValue = pData[3];
        int needKnob = 0;
        switch(pData[2]&0xFF){
            case 0x01:
                needKnob = curValue - mKnobVolume;
                mKnobVolume = curValue;
                if(needKnob <0) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                    needKnob = -needKnob;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                }

                break;
            case 0x02:
                needKnob = curValue - mKnobSelect;
                mKnobSelect = curValue;
                if(needKnob <0) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    needKnob = -needKnob;
                }else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                }
                break;

        }
        for (int i = 0; i < needKnob; i++) {
            PerformSWCKey(mCurrentSWCKeyCode);
        }
        mCurrentSWCKeyCode = 0;
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
        if (AccOn == 1) {
            preKnobValue = 0;
        }
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
    }
}
