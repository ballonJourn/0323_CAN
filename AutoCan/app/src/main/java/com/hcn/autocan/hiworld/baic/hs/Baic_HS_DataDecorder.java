package com.hcn.autocan.hiworld.baic.hs;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;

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
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.common.*;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.hiworld.baic.CanbusData_Baic;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class Baic_HS_DataDecorder extends CanDataBaseDecorder {
    private String TAG = "Baic";

    int[][] MenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_dvr, R.string.main_dvr}
    };
    private int mCurMinute = -1;

    CanbusData_Baic mCanbusData = null;
    private int mCurSource = CanDataBaseDecorder.POWER_OFF;

    private byte[] curAirData = new byte[14];
    private float lastOuterTemp = 0.0f;

    private Context mContext;


    private boolean isHandleSwcPress = true;

    //空调
    protected CanAirWindowDisp mAirView;
    private IAir air_obj;

    public Baic_HS_DataDecorder(Context context) {
        // // TODO Auto-generated constructor stub
        super(context);
        this.mContext = context;
        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        initSetting();
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        return MenuItemData;
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // // TODO Auto-generated method stub
        switch (pData[1]) {

            case 0x11:
                if ((pData[5] & 0xff) == 1) {
                    handleSWCPress(pData[4] & 0xFF);
                } else {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                ReadAngleInfo(pData, size);
                break;
            case 0x12:
                ReadDoorInfo(pData, size);
                break;
            case 0x21:
                if ((pData[3] & 0xFF) == 1) {
                    handlePanelPress(pData[2] & 0xFF);
                } else {
                    handlePanelRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x66:
                ReadAirSettingInfo(pData);
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x67:
                ReadSettingInfo(pData);
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x68:
                ReadOtherSettingInfo(pData);
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCanbusData, 0);
                break;
            case (byte) 0xE8:
                ReadPanoramaData(pData);
                break;
            case 0x22:
                handleKnobKey(pData);
                break;
            case 0x31:
                ReadAirInfo(pData);
                break;
            case 0x41:
                ReadRadarInfo(pData, size);
                break;
            case (byte) 0xF0:
                updateVersionInfo(mCanbusData, pData, size);
                break;

        }
        NotifyUI(mCanbusData, 0);

        return false;
    }

    private void ReadPanoramaData(byte[] pData) {
        mCanbusData.panoramaData = Util.getData(pData[2], 0, 1);
        if (mbackCarStatus == START) {
            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadOtherSettingInfo(byte[] pData) {

        otherSettingList.clear();
        item_6D05.setVisible(Util.getData(pData[2], 4) == 1);
        item_6D04.setVisible(Util.getData(pData[2], 3) == 1);
        item_6D03.setVisible(Util.getData(pData[2], 2) == 1);
        item_6D02.setVisible(Util.getData(pData[2], 1) == 1);
        item_6D01.setVisible(Util.getData(pData[2], 0) == 1);

        item_6D05.setItemIndex(Util.getData(pData[3], 5));
        item_6D04.setItemIndex(Util.getData(pData[3], 4));
        item_6D03.setItemIndex(Util.getData(pData[3], 3));
        item_6D02.setItemIndex(Util.getData(pData[3], 2));
        item_6D01.setItemIndex(Util.getData(pData[3], 0, 1));

        otherSettingList = addToSettingItem(otherSettingList, item_6D05);
        otherSettingList = addToSettingItem(otherSettingList, item_6D04);
        otherSettingList = addToSettingItem(otherSettingList, item_6D03);
        otherSettingList = addToSettingItem(otherSettingList, item_6D02);
        otherSettingList = addToSettingItem(otherSettingList, item_6D01);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void ReadAirSettingInfo(byte[] pData) {

        airSettingList.clear();
        item_6B06.setVisible(Util.getData(pData[2], 5) == 1);
        item_6B05.setVisible(Util.getData(pData[2], 4) == 1);
        item_6B04.setVisible(Util.getData(pData[2], 3) == 1);
        item_6B03.setVisible(Util.getData(pData[2], 2) == 1);
        item_6B02.setVisible(Util.getData(pData[2], 1) == 1);
        item_6B01.setVisible(Util.getData(pData[2], 0) == 1);

        item_6B06.setItemIndex(Util.getData(pData[3], 7));
        item_6B05.setItemIndex(Util.getData(pData[3], 4, 6));
        item_6B04.setItemIndex(Util.getData(pData[3], 3));
        item_6B03.setItemIndex(Util.getData(pData[3], 2));
        item_6B02.setItemIndex(Util.getData(pData[3], 1));
        item_6B01.setItemIndex(Util.getData(pData[3], 0));

        airSettingList = addToSettingItem(airSettingList, item_6B06);
        airSettingList = addToSettingItem(airSettingList, item_6B05);
        airSettingList = addToSettingItem(airSettingList, item_6B04);
        airSettingList = addToSettingItem(airSettingList, item_6B03);
        airSettingList = addToSettingItem(airSettingList, item_6B02);
        airSettingList = addToSettingItem(airSettingList, item_6B01);
    }

    private void ReadSettingInfo(byte[] pData) {

        settingList.clear();
        item_6C07.setVisible(Util.getData(pData[2], 6) == 1);
        item_6C06.setVisible(Util.getData(pData[2], 5) == 1);
        item_6C05.setVisible(Util.getData(pData[2], 4) == 1);
        item_6C04.setVisible(Util.getData(pData[2], 3) == 1);
        item_6C03.setVisible(Util.getData(pData[2], 2) == 1);
        item_6C02.setVisible(Util.getData(pData[2], 1) == 1);
        item_6C01.setVisible(Util.getData(pData[2], 0) == 1);
        item_6C0E.setVisible(Util.getData(pData[3], 6) == 1);
        item_6C0D.setVisible(Util.getData(pData[3], 5) == 1);
        item_6C0C.setVisible(Util.getData(pData[3], 4) == 1);
        item_6C0B.setVisible(Util.getData(pData[3], 3) == 1);
        item_6C0A.setVisible(Util.getData(pData[3], 2) == 1);
        item_6C09.setVisible(Util.getData(pData[3], 1) == 1);
        item_6C08.setVisible(Util.getData(pData[3], 0) == 1);

        item_6C07.setItemIndex(Util.getData(pData[5], 2, 3));
        item_6C06.setItemIndex(Util.getData(pData[5], 1));
        item_6C05.setItemIndex(Util.getData(pData[4], 5, 7));
        item_6C04.setItemIndex(Util.getData(pData[4], 2, 4));
        item_6C03.setItemIndex(Util.getData(pData[5], 0));
        item_6C02.setItemIndex(Util.getData(pData[4], 1));
        item_6C01.setItemIndex(Util.getData(pData[4], 0));

        item_6C0E.setItemIndex(Util.getData(pData[6], 2));
        item_6C0D.setItemIndex(Util.getData(pData[6], 1));
        item_6C0C.setItemIndex(Util.getData(pData[6], 0));
        item_6C0B.setItemIndex(Util.getData(pData[5], 7));
        item_6C0A.setItemIndex(Util.getData(pData[5], 6));
        item_6C09.setItemIndex(Util.getData(pData[5], 5));
        item_6C08.setItemIndex(Util.getData(pData[5], 4));

        settingList = addToSettingItem(settingList, item_6C07);
        settingList = addToSettingItem(settingList, item_6C06);
        settingList = addToSettingItem(settingList, item_6C05);
        settingList = addToSettingItem(settingList, item_6C04);
        settingList = addToSettingItem(settingList, item_6C03);
        settingList = addToSettingItem(settingList, item_6C02);
        settingList = addToSettingItem(settingList, item_6C01);
        settingList = addToSettingItem(settingList, item_6C0E);
        settingList = addToSettingItem(settingList, item_6C0D);
        settingList = addToSettingItem(settingList, item_6C0C);
        settingList = addToSettingItem(settingList, item_6C0B);
        settingList = addToSettingItem(settingList, item_6C0A);
        settingList = addToSettingItem(settingList, item_6C09);
        settingList = addToSettingItem(settingList, item_6C08);
    }

    private void ReadAirInfo(byte[] pData) {

        air_obj.airPower(Util.getData(pData[2], 6));
        air_obj.ACMax(Util.getData(pData[2], 5) == 0 ? 0 : 2);
        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.AC(Util.getData(pData[3], 6));
        if (Util.getData(pData[3], 4) == 1) {
            air_obj.cycleMode(1);
        } else {
            air_obj.cycleMode(2);
        }
        air_obj.rearDisFog(Util.getData(pData[4], 5));
        air_obj.frontDisFog(Util.getData(pData[4], 4));
        air_obj.leftChairHeat(Util.getData(pData[4], 0, 1));
        air_obj.rightChairHeat(Util.getData(pData[4], 2, 3));

        switch (pData[6] & 0xFF) {
            case 0x00:
            default:
                air_obj.windMode(MyContants.WM_NULL);
                break;
            case 0x01:
                air_obj.windMode(MyContants.WM_AUTO);
                break;
            case 0x03:// 吹脚
                air_obj.windMode(MyContants.WM_DOWN);
                break;
            case 0x05:// 吹身吹脚
                air_obj.windMode(MyContants.WM_PARALLEL_DOWN);
                break;
            case 0x06:// 吹身
                air_obj.windMode(MyContants.WM_PARALLEL);
                break;
            case 0x0B:// 吹前窗
                air_obj.windMode(MyContants.WM_UP);
                break;
            case 0x0C:// 吹前窗吹脚
                air_obj.windMode(MyContants.WM_UP_DOWN);
                break;
            case 0x0D://吹前窗吹身
                air_obj.windMode(MyContants.WM_UP_PARALLEL);
                break;
            case 0x0E://吹前窗吹身吹脚
                air_obj.windMode(MyContants.WM_UP_PARALLEL_DOWN);
                break;
        }
        air_obj.windLevelMax(7);
        air_obj.windLevel(pData[7] & 0xff);
        if ((pData[8] & 0xff) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else if ((pData[8] & 0xff) == 0xFE) {
            air_obj.setLeftTemp("LO");
        } else {
            air_obj.setLeftTemp(((pData[8] & 0xff) * 0.5f) + getStr(R.string.Centigrade));
        }

        if ((pData[9] & 0xff) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else if ((pData[9] & 0xff) == 0xFE) {
            air_obj.setRightTemp("LO");
        } else {
            air_obj.setRightTemp(((pData[9] & 0xff) * 0.5f) + getStr(R.string.Centigrade));
        }

        mCanbusData.m_bOuterTemp = (pData[13] & 0xff) * 0.5f - 40;
        if (mCanbusData.m_bOuterTemp != lastOuterTemp) {
            mCanbusData.outdoortemp = mCanbusData.m_bOuterTemp + " ℃";
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            lastOuterTemp = mCanbusData.m_bOuterTemp;
        }

        if (CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, 0);

    }

    private int lastVolKnobValue = 0x00;
    private int lastSelKnobValue = 0x00;

    private void handleKnobKey(byte[] pData) {
        if ((pData[2] & 0xff) == 1) {
            int key = (pData[3] & 0xFF);
            if (key == lastVolKnobValue)
                return;
            if (key > lastVolKnobValue) {
                for (int i = 0; i < key - lastVolKnobValue; i++) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
                }
            } else if (key < lastVolKnobValue) {
                for (int i = 0; i < lastVolKnobValue - key; i++) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
                }
            }
            lastVolKnobValue = key;
        } else if ((pData[2] & 0xff) == 2) {
            int key = (pData[3] & 0xFF);
            if (key == lastSelKnobValue)
                return;
            if (key > lastSelKnobValue) {
                for (int i = 0; i < key - lastSelKnobValue; i++) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CCW);
                }
            } else if (key < lastSelKnobValue) {
                for (int i = 0; i < lastSelKnobValue - key; i++) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_SMART_CW);
                }
            }
            lastSelKnobValue = key;
        }

    }

    public void handlePanelPress(int keycode) {
        if (mCurrentSWCKeyCode != 0) {
            return;
        }
        isHandleSwcPress = false;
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
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x12://info
                mCurrentSWCKeyCode = 10001;
                break;
            case 0x24:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x2B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x2E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x2C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x45:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x46:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x57:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
                break;
            case 0x58:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
                break;
            case 0x59:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x5A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;

        }

    }

    private int[] doorInfos = null;

    private void ReadDoorInfo(byte[] pData, int size) {

        int[] doorValues = new int[6];
        mDoorView.mFrontLeft = doorValues[0] = Util.getData(pData[4], 7, 7);
        mDoorView.mFrontRight = doorValues[1] = Util.getData(pData[4], 6, 6);
        mDoorView.mRearLeft = doorValues[2] = Util.getData(pData[4], 5, 5);
        mDoorView.mRearRight = doorValues[3] = Util.getData(pData[4], 4, 4);
        mDoorView.mRear = doorValues[4] = Util.getData(pData[4], 3, 3);
        mDoorView.mFront = doorValues[5] = Util.getData(pData[4], 2);


        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        Log.e(TAG, "nIsHasOneOpen:" + nIsHasOneOpen);
        if (!Arrays.equals(doorValues, doorInfos)) {
            if (nIsHasOneOpen == 0) {
                mDoorView.HideMsg();
            } else {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        doorInfos = doorValues;

    }

    private void ReadRadarInfo(byte[] pData, int size) {

        if ((pData[2] & 0xFF) == 0xFF) {
            mRadarVedioView.mRearLeft = 8;
            mRadarView.mRearLeft = 8;
        } else {
            mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 3);
            mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 3);
        }

        if ((pData[3] & 0xFF) == 0xFF) {
            mRadarVedioView.mRearMidLeft = 8;
            mRadarView.mRearMidLeft = 8;
        } else {
            mRadarVedioView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 3);
            mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 3);
        }

        if ((pData[4] & 0xFF) == 0xFF) {
            mRadarVedioView.mRearMidRight = 8;
            mRadarView.mRearMidRight = 8;
        } else {
            mRadarVedioView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 3);
            mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 3);
        }

        if ((pData[5] & 0xFF) == 0xFF) {
            mRadarVedioView.mRearRight = 8;
            mRadarView.mRearRight = 8;
        } else {
            mRadarVedioView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 3);
            mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 3);
        }
        if ((pData[6] & 0xFF) == 0xFF) {
            mRadarVedioView.mFrontLeft = 8;
            mRadarView.mFrontLeft = 8;
        } else {
            mRadarVedioView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[6]), 3);
            mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[6]), 3);
        }
        if ((pData[7] & 0xFF) == 0xFF) {
            mRadarVedioView.mFrontMidLeft = 8;
            mRadarView.mFrontMidLeft = 8;
        } else {
            mRadarVedioView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[6]), 3);
            mRadarView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[6]), 3);
        }
        if ((pData[8] & 0xFF) == 0xFF) {
            mRadarVedioView.mFrontMidRight = 8;
            mRadarView.mFrontMidRight = 8;
        } else {
            mRadarVedioView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[6]), 3);
            mRadarView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[6]), 3);
        }

        if ((pData[9] & 0xFF) == 0xFF) {
            mRadarVedioView.mFrontRight = 8;
            mRadarView.mFrontRight = 8;
        } else {
            mRadarVedioView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[9]), 3);
            mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[9]), 3);
        }

        Message msg = new Message();
        msg.arg1 = (pData[12] & 0xFF);
        mRadarSwitchHandler.sendMessage(msg);

        if (mbackCarStatus == START) {
            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
    }

    private Handler mRadarSwitchHandler = new Handler() {
        public void handleMessage(Message msg) {
            RelativeLayout relLayout = (RelativeLayout) mRadarVedioView.getLayout().findViewById(R.id.radar_right_show_layout);
            if (msg.arg1 == 1) {
                relLayout.setVisibility(View.VISIBLE);
            } else {
                relLayout.setVisibility(View.GONE);
            }
            relLayout = null;
        }

        ;
    };

    private int GetRadarLevel(int data, int length) {

        int level = 0;

        if (length == 3) {
            if (data == 1) {
                level = 7;
            } else if (data == 2) {
                level = 4;
            } else if (data == 3) {
                level = 1;
            }
        } else if (length == 4) {
            if (data == 1) {
                level = 7;
            } else if (data == 2) {
                level = 5;
            } else if (data == 3) {
                level = 3;
            } else if (data == 4) {
                level = 1;
            }
        }

        return level;
    }

    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        switch (mCurrentSWCKeyCode) {
            case OpandoraKeyIndex.KEY_MUTE:
                PerformSWCKey(OpandoraKeyIndex.KEY_MODE);
                break;

            default:
                break;
        }
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    public void handleSWCPress(int keycode) {
        if (mCurrentSWCKeyCode != 0) {
            return;
        }
        isHandleSwcPress = true;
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;

                break;

            case 0x05:// wc接电话
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x06:// wc
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;

                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x0B:
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x0D://菜单向上方向键
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0E://菜单方向键向下键
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0F://ok
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x10://back
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x65://全景按键
                byte[] data = new byte[4];
                data[0] = 0x02;
                data[1] = (byte) 0xF2;
                data[2] = 0x0B;
                data[3] = 0x02;
                sendCmdToCan(data, data.length);
                break;

        }

    }

    public void handlePanelRelease(int keycode) {


        if (mCurrentSWCKeyCode == 0) {
            return;
        }

        if (isHandleSwcPress) {
            return;
        }

        Intent it = null;
        ComponentName cn = null;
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

    public void handleSWCRelease(int keycode) {


        if (mCurrentSWCKeyCode == 0) {
            return;
        }

        if (!isHandleSwcPress) {
            return;
        }

        Intent it = null;
        ComponentName cn = null;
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


    private void ReadAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        short tmpdata = (short) (((pData[8] & 0xFF) << 8) + (pData[9] & 0xFF));
        // short tmpdata = 100;
        if (tmpdata > 0) {
            direction = -1;
            eps = (int) ((tmpdata * 54.0) / 0x021C);
        } else {
            direction = 1;
            eps = (int) ((-tmpdata * 54.0) / 0x021C);
        }

        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new CanbusData_Baic();
        }
        return mCanbusData;
    }

    @Override
    public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {

        byte[] pData = new byte[100];
        int len = 0;

        switch (wParam) {

            case canBusMediaInfo:
                if (mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO) {
                    sendMediaInfo();
                }

                return false;
            case canBusSendTimeSetData:
                pData[0] = 0x0A;
                pData[1] = (byte) 0xCB;
                Time t = new Time();
                t.setToNow();
                pData[3] = (byte) t.hour; // // 0-23
                pData[4] = (byte) t.minute;
                ContentResolver cv = mServiceContext.getContentResolver();
                String strTimeFormat = android.provider.Settings.System.getString(
                        cv, android.provider.Settings.System.TIME_12_24);
                if (strTimeFormat != null && strTimeFormat.equals("24")) {
                    pData[7] = 0x01;
                } else {
                    pData[7] = 0x00;
                }
                pData[8] = (byte) ((byte) t.year - 2000);
                pData[9] = (byte) ((byte) t.month + 1);
                pData[10] = (byte) t.monthDay;
                pData[11] = 0x02;
                len = 12;
                break;
        }
        if (len == 0) {
            return false;
        }
        sendCmdToCan(pData, len);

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

    public void TimeChangCallBack() {
        Time t = new Time();
        t.setToNow();
        if (mCurMinute != t.minute) {
            mCurMinute = t.minute;
            SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
        }
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
    }

    public void ModeChangCallBack(int arg0, String arg1) {

	/*	byte[] pData1 = new byte[50];
		byte[] pDataSinger = new byte[50];
		pData1[0] = (byte) 0x20;
		pData1[1] = (byte) 0x92;
		pDataSinger[0] = (byte) 0x20;
		pDataSinger[1] = (byte) 0x94;
		sendCmdToCan(pData1, pData1.length);
		sendCmdToCan(pDataSinger, pDataSinger.length);*/
        byte[] pData = new byte[15];
        mCurSource = arg0;
        switch (arg0) {
            case AppMode.TUNER:
                RadioInfo();
                return;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
//			pData[2] = 0x0d;
                sendMediaInfo();
                return;
            case AppMode.DVD:
                pData[2] = 0x07;
                break;
            case AppMode.TV:
                pData[2] = 0x08;
                break;
            case AppMode.NAVI:
                pData[2] = 0x09;
                break;
            case AppMode.IPOD:
                pData[2] = 0x0b;
                break;
            case AppMode.AUX:
                pData[2] = 0x0c;
                break;

            case AppMode.BTA2DP:
                pData[2] = (byte) 0x85;
                break;

        }

        pData[0] = 0x0d;

        pData[1] = (byte) 0x91;

        try {
            sendCmdToCan(pData, pData.length);
        } catch (Exception e) {
            Log.i(TAG, "e " + e.getMessage());
        }


    }

    @Override
    public boolean RadioInfo() {
        // // TODO Auto-generated method stub
        byte[] pData = new byte[15];
        String sendData = null;
        if (RadioInfoData.RadioInfo_band == 0) {
            pData[2] = 0x01;
            if (RadioInfoData.RadioInfo_Freq >= 10000) {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
            } else {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        } else if (RadioInfoData.RadioInfo_band == 1) {
            pData[2] = 0x02;
            if (RadioInfoData.RadioInfo_Freq >= 10000) {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
            } else {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        } else if (RadioInfoData.RadioInfo_band == 2) {
            pData[2] = 0x03;
            if (RadioInfoData.RadioInfo_Freq >= 10000) {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " ";
            } else {
                sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + "  ";
            }
            BigDecimal bd = new BigDecimal(100);
            BigDecimal bdFreq = new BigDecimal(RadioInfoData.RadioInfo_Freq);
            float freq = bdFreq.divide(bd).floatValue();
            sendData = sendData + freq;
        } else if (RadioInfoData.RadioInfo_band == 3) {
            pData[2] = 0x04;
            sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " " + RadioInfoData.RadioInfo_Freq;
        } else if (RadioInfoData.RadioInfo_band == 4) {
            pData[2] = 0x05;
            sendData = String.format("%02d", RadioInfoData.RadioInfo_FreqNum) + " " + RadioInfoData.RadioInfo_Freq;
        }
        pData[0] = 0x0d;
        pData[1] = (byte) 0x91;

        for (int i = 0; i < sendData.length(); i++) {
            pData[i + 3] = (byte) sendData.charAt(i);
        }

        if (mCurSource == AppMode.TUNER) {
            Log.e(TAG, "send data success");
            sendCmdToCan(pData, pData.length);
        }

        return false;
    }

    private void sendMediaInfo() {

        byte[] sendData = new byte[15];

        sendData[0] = 0x0d;
        sendData[1] = (byte) 0x91;
        sendData[2] = 0x0d;

        String index = String.format("%03d", MediaInfo.mCurrentIndex);
        String minute = String.format("%02d", MediaInfo.MediaInfo_CurPos / 60);
        String second = String.format("%02d", MediaInfo.MediaInfo_CurPos % 60);
//		String totle = String.format("%3d", MediaInfo.mTotleIndex);
        String sendStr = index + " " + minute + second;

        for (int k = 0; k < sendStr.length(); k++) {
            sendData[k + 3] = (byte) sendStr.charAt(k);
        }

        if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
            sendCmdToCan(sendData, sendData.length);
        }


//		byte[] pData =new byte[100];
        byte[] pData1 = new byte[100];
        byte[] temArray = null;
        byte[] singerArray = null;
        byte[] pDataSinger = new byte[100];
        int temp1 = 32;
        if (MediaInfo.mUpdateType == 0) {

            try {
                if (MediaInfo.MediaInfo_mTitle.getBytes("UTF-16BE").length != 0) {
                    temArray = new byte[MediaInfo.MediaInfo_mTitle
                            .getBytes("UTF-16BE").length];
                    if (temArray != null) {
                        temArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF-16BE");
                    }

                } else {
                    temArray = new byte[1];
                }

                if (MediaInfo.MediaInfo_mArts.getBytes("UTF-16BE").length != 0) {
                    singerArray = new byte[MediaInfo.MediaInfo_mArts.getBytes("UTF-16BE").length];
                    singerArray = MediaInfo.MediaInfo_mArts.getBytes("UTF-16BE");
                }
                if (temArray.length > temp1) {
                    int length = 0;
                    int len = 0;
                    for (int y = 0; y < MediaInfo.MediaInfo_mTitle.length(); y++) {
                        String c = MediaInfo.MediaInfo_mTitle.substring(y, y + 1);
                        byte[] aa = c.getBytes("UTF-16BE");
                        length += aa.length;
                        if (length <= temp1) {
                            for (int s = 0; s < aa.length; s++) {
                                pData1[s + 2 + len] = aa[s];
                            }
                        }
                        len += aa.length;
                    }
                } else {
                    for (int j = 0; j < temArray.length; j++) {
                        pData1[j + 2] = temArray[j];
                    }
                }

                if (singerArray.length > temp1) {
                    int length = 0;
                    int len = 0;
                    for (int y = 0; y < MediaInfo.MediaInfo_mArts.length(); y++) {
                        String c = MediaInfo.MediaInfo_mArts.substring(y, y + 1);
                        byte[] aa = c.getBytes("UTF-16BE");
                        length += aa.length;
                        if (length <= temp1) {
                            for (int s = 0; s < aa.length; s++) {
                                pDataSinger[s + 2 + len] = aa[s];
                            }
                        }
                        len += aa.length;
                    }
                } else {
                    for (int j = 0; j < singerArray.length; j++) {
                        pDataSinger[j + 2] = singerArray[j];
                    }
                }

            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }

            pData1[0] = (byte) temp1;
            pData1[1] = (byte) 0x92;
            pDataSinger[0] = (byte) temp1;
            pDataSinger[1] = (byte) 0x94;
            if ((mCurSource == AppMode.MUSIC || mCurSource == AppMode.VIDEO)) {
                sendCmdToCan(pData1, temp1 + 2);
                sendCmdToCan(pDataSinger, temp1 + 2);
            }

        }
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        byte[] pData = new byte[4];
        pData[0] = 0x02;
        pData[1] = 0x24;
        pData[2] = 0x0C;
        switch (CanApp.getCanBusType()) {
            case AutoCanBusType.eCBT_HW_BAIC_HS_S6:
                pData[3] = 0x04;
                break;
            case AutoCanBusType.eCBT_HW_BAIC_16_X35:
                pData[3] = 0x05;
                break;
            case AutoCanBusType.eCBT_HW_BAIC_M50F:
                pData[3] = 0x06;
                break;
            case AutoCanBusType.eCBT_HW_BAIC_18_X35:
                pData[3] = 0x07;
                break;

        }
        sendCmdToCan(pData, pData.length);

        //请求数据
        byte[] requestCmd = new byte[5];
        requestCmd[0] = 0x03;
        requestCmd[1] = 0x6A;
        requestCmd[2] = 0x05;
        requestCmd[3] = 0x01;
        requestCmd[4] = 0x41;
        sendCmdToCan(requestCmd, requestCmd.length);
        requestCmd[4] = (byte) 0xF0;
        sendCmdToCan(requestCmd, requestCmd.length);
        requestCmd[4] = (byte) 0x67;
        sendCmdToCan(requestCmd, requestCmd.length);
        requestCmd[4] = (byte) 0x68;
        sendCmdToCan(requestCmd, requestCmd.length);

    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub

    }

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();
    ArrayList<ISettingItem> otherSettingList = new ArrayList<ISettingItem>();
    IMenuItem otherMenuSetting = new MenuItem();
    ArrayList<ISettingItem> airSettingList = new ArrayList<ISettingItem>();
    IMenuItem airMenuSetting = new MenuItem();

    ISettingItem item_6B01 = new SettingItem();
    String str_6B01[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026B0100", "026B0101"}};

    ISettingItem item_6B02 = new SettingItem();
    String str_6B02[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026B0200", "026B0201"}};

    ISettingItem item_6B03 = new SettingItem();
    String str_6B03[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026B0300", "026B0301"}};

    ISettingItem item_6B04 = new SettingItem();
    String str_6B04[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026B0400", "026B0401"}};

    ISettingItem item_6B05 = new SettingItem();
    String str_6B05[][] =
            {{getStr(R.string.Close), getStr(R.string.baic_1l), getStr(R.string.baic_2l), getStr(R.string.baic_3l), getStr(R.string.baic_4l), getStr(R.string.baic_5l), getStr(R.string.baic_6l), getStr(R.string.baic_7l)}
                    , {"026B0500", "026B0501", "026B0502", "026B0503", "026B0504", "026B0505", "026B0506", "026B0507"}};

    ISettingItem item_6B06 = new SettingItem();
    String str_6B06[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026B0600", "026B0601"}};

    ISettingItem item_6C01 = new SettingItem();
    String str_6C01[][] =
            {{getStr(R.string.PeugeotAllDoor), getStr(R.string.PeugeotDriverDoor)}
                    , {"026C0100", "026C0101"}};

    ISettingItem item_6C02 = new SettingItem();
    String str_6C02[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026C0200", "026C0201"}};

    ISettingItem item_6C03 = new SettingItem();
    String str_6C03[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026C0300", "026C0301"}};

    ISettingItem item_6C04 = new SettingItem();
    String str_6C04[][] =
            {{getStr(R.string.Close), getStr(R.string.hm_10s), getStr(R.string.hm_20s), getStr(R.string.hm_30s), getStr(R.string.hm_40s), getStr(R.string.hm_50s), getStr(R.string.hm_60s)}
                    , {"026C0400", "026C0401", "026C0402", "026C0403", "026C0404", "026C0405", "026C0406"}};

    ISettingItem item_6C05 = new SettingItem();
    String str_6C05[][] =
            {{getStr(R.string.Close), getStr(R.string.hm_10s), getStr(R.string.hm_20s), getStr(R.string.hm_30s), getStr(R.string.hm_40s), getStr(R.string.hm_50s), getStr(R.string.hm_60s)}
                    , {"026C0500", "026C0501", "026C0502", "026C0503", "026C0504", "026C0505", "026C0506"}};

    ISettingItem item_6C06 = new SettingItem();
    String str_6C06[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026C0600", "026C0601"}};

    ISettingItem item_6C07 = new SettingItem();
    String str_6C07[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.baic_8s), getStr(R.string.baic_15s), getStr(R.string.baic_30s)}
                    , {"026C0700", "026C0701", "026C0702", "026C0703"}};

    ISettingItem item_6C08 = new SettingItem();
    String str_6C08[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026C0800", "026C0801"}};

    ISettingItem item_6C09 = new SettingItem();
    String str_6C09[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026C0900", "026C0901"}};

    ISettingItem item_6C0A = new SettingItem();
    String str_6C0A[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026C0A00", "026C0A01"}};

    ISettingItem item_6C0B = new SettingItem();
    String str_6C0B[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026C0B00", "026C0B01"}};

    ISettingItem item_6C0C = new SettingItem();
    String str_6C0C[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026C0C00", "026C0C01"}};

    ISettingItem item_6C0D = new SettingItem();
    String str_6C0D[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026C0D00", "026C0D01"}};

    ISettingItem item_6C0E = new SettingItem();
    String str_6C0E[][] =
            {{getStr(R.string.factory_model), getStr(R.string.user_model)}
                    , {"026C0E00", "026C0E01"}};

    ISettingItem item_6D01 = new SettingItem();
    String str_6D01[][] =
            {{getStr(R.string.kPa), getStr(R.string.bar), getStr(R.string.psi)}
                    , {"026D0100", "026D0101", "026D0102"}};

    ISettingItem item_6D02 = new SettingItem();
    String str_6D02[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026D0200", "026D0201"}};

    ISettingItem item_6D03 = new SettingItem();
    String str_6D03[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026D0300", "026D0301"}};

    ISettingItem item_6D04 = new SettingItem();
    String str_6D04[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026D0400", "026D0401"}};

    ISettingItem item_6D05 = new SettingItem();
    String str_6D05[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"026D0500", "026D0501"}};

    private void initSetting() {
        item_6B01.setItemTitle(getStr(R.string.auto_internal_circle_for_parking));
        item_6B01.setItemDialogStr(str_6B01);
        item_6B02.setItemTitle(getStr(R.string.ac_auto_mode));
        item_6B02.setItemDialogStr(str_6B02);
        item_6B03.setItemTitle(getStr(R.string.auto_wind_volume));
        item_6B03.setItemDialogStr(str_6B03);
        item_6B04.setItemTitle(getStr(R.string.high_temp_internal_circle_air_condition));
        item_6B04.setItemDialogStr(str_6B04);
        item_6B05.setItemTitle(getStr(R.string.auto_lower_wind_speed_on_bt_communication));
        item_6B05.setItemDialogStr(str_6B05);
        item_6B06.setItemTitle(getStr(R.string.remote_open_air_condition));
        item_6B06.setItemDialogStr(str_6B06);

        item_6C01.setItemTitle(getStr(R.string.baic_twice_unlock));
        item_6C01.setItemDialogStr(str_6C01);
        item_6C02.setItemTitle(getStr(R.string.baic_auto_lock_door));
        item_6C02.setItemDialogStr(str_6C02);
        item_6C03.setItemTitle(getStr(R.string.rearview_mirror_auto_fold));
        item_6C03.setItemDialogStr(str_6C03);
        item_6C04.setItemTitle(getStr(R.string.return_home_lighting));
        item_6C04.setItemDialogStr(str_6C04);
        item_6C05.setItemTitle(getStr(R.string.leave_home_lighting));
        item_6C05.setItemDialogStr(str_6C05);
        item_6C06.setItemTitle(getStr(R.string.rearview_mirror_logo_light));
        item_6C06.setItemDialogStr(str_6C06);
        item_6C07.setItemTitle(getStr(R.string.auto_ceiling_lamp_delay_light_time));
        item_6C07.setItemDialogStr(str_6C07);
        item_6C08.setItemTitle(getStr(R.string.remote_control_up_window));
        item_6C08.setItemDialogStr(str_6C08);
        item_6C09.setItemTitle(getStr(R.string.remote_control_down_window));
        item_6C09.setItemDialogStr(str_6C09);
        item_6C0A.setItemTitle(getStr(R.string.relieve_burglarproof_high_beam_light));
        item_6C0A.setItemDialogStr(str_6C0A);
        item_6C0B.setItemTitle(getStr(R.string.open_door_stop_wiper));
        item_6C0B.setItemDialogStr(str_6C0B);
        item_6C0C.setItemTitle(getStr(R.string.turn_auto_open_front_fog_lamp));
        item_6C0C.setItemDialogStr(str_6C0C);
        item_6C0D.setItemTitle(getStr(R.string.driver_seat_auto_back_position));
        item_6C0D.setItemDialogStr(str_6C0D);
        item_6C0E.setItemTitle(getStr(R.string.magnetic_relay));
        item_6C0E.setItemDialogStr(str_6C0E);

        item_6D01.setItemTitle(getStr(R.string.tpms_unit));
        item_6D01.setItemDialogStr(str_6D01);
        item_6D02.setItemTitle(getStr(R.string.expy_speed_warning));
        item_6D02.setItemDialogStr(str_6D02);
        item_6D03.setItemTitle(getStr(R.string.winter_limit_speed_warning));
        item_6D03.setItemDialogStr(str_6D03);
        item_6D04.setItemTitle(getStr(R.string.BSD_warning_sound));
        item_6D04.setItemDialogStr(str_6D04);
        item_6D05.setItemTitle(getStr(R.string.LDW_warning_sound));
        item_6D05.setItemDialogStr(str_6D05);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_6C07);
        settingList = addToSettingItem(settingList, item_6C06);
        settingList = addToSettingItem(settingList, item_6C05);
        settingList = addToSettingItem(settingList, item_6C04);
        settingList = addToSettingItem(settingList, item_6C03);
        settingList = addToSettingItem(settingList, item_6C02);
        settingList = addToSettingItem(settingList, item_6C01);
        settingList = addToSettingItem(settingList, item_6C0E);
        settingList = addToSettingItem(settingList, item_6C0D);
        settingList = addToSettingItem(settingList, item_6C0C);
        settingList = addToSettingItem(settingList, item_6C0B);
        settingList = addToSettingItem(settingList, item_6C0A);
        settingList = addToSettingItem(settingList, item_6C09);
        settingList = addToSettingItem(settingList, item_6C08);

        otherSettingList.clear();
        otherSettingList = addToSettingItem(otherSettingList, item_6D05);
        otherSettingList = addToSettingItem(otherSettingList, item_6D04);
        otherSettingList = addToSettingItem(otherSettingList, item_6D03);
        otherSettingList = addToSettingItem(otherSettingList, item_6D02);
        otherSettingList = addToSettingItem(otherSettingList, item_6D01);

        airSettingList.clear();
        airSettingList = addToSettingItem(airSettingList, item_6B06);
        airSettingList = addToSettingItem(airSettingList, item_6B05);
        airSettingList = addToSettingItem(airSettingList, item_6B04);
        airSettingList = addToSettingItem(airSettingList, item_6B03);
        airSettingList = addToSettingItem(airSettingList, item_6B02);
        airSettingList = addToSettingItem(airSettingList, item_6B01);

        menuSetting.setMenuTitle(getStr(R.string.bmw_car_set_info));
        menuSetting.setSettingItem(settingList);

        otherMenuSetting.setMenuTitle(getStr(R.string.str_other_setting));
        otherMenuSetting.setSettingItem(otherSettingList);

        airMenuSetting.setMenuTitle(getStr(R.string.main_carAir));
        airMenuSetting.setSettingItem(airSettingList);

        allMenu = addToMenu(allMenu, menuSetting);
        allMenu = addToMenu(allMenu, otherMenuSetting);
        allMenu = addToMenu(allMenu, airMenuSetting);
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_dvr) {
            if (CanApp.GetInstance().getCanService() != null) {
                CanApp.GetInstance().getCanService().getBaseDecorder().handleRightVideo(true);
            }
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
    }
}
