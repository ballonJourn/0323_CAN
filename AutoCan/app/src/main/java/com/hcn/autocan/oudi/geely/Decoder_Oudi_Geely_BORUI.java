package com.hcn.autocan.oudi.geely;

import static android.carsource.McuConstant.K_BACK;

import android.content.Context;
import android.os.Message;
import android.text.format.Time;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.dafa.HW_DafaDecoder;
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
import com.hcn.autocan.raise.geely.CanBusData_Raise_Geely;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

public class Decoder_Oudi_Geely_BORUI extends CanDataBaseDecorder {
    String TAG = MyContants.TAG + "geely_decoder";
    CanBaseData mCanbusData = null;
    private IAir air_obj;
    protected CanAirWindowDisp mAirView = null;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    int[][] Menu = {
            {R.drawable.can_air, R.string.main_carAir},
            { R.drawable.can_panorama, R.string.zotye_360 }
    };

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_right_heat,
            R.id.air_set_left_heat,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_air_off_on,
            R.id.air_set_ac,
            R.id.air_set_ac_max,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_up,
            R.id.air_set_cycle_btn,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_dual,
            R.id.air_set_quality,
            R.id.air_set_ion,
    };

    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;
    private Button btn_front, btn_rear, btn_left, btn_left_right, btn_right;

    /**
     * @param mContext
     */
    public Decoder_Oudi_Geely_BORUI(Context mContext) {
        super(mContext);
        mCanbusData = getCanbusData();
        air_obj = new AIR();
        air_obj.setVisibleID(VISIBLE_ID);
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, false);

        initSetting();
        initRadarButtonText();

        mRadarOnClick = new ChangAnRadarOnClick();

        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(
                                R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl = null;
                        ImageButton camera_close =
                                (ImageButton) mRadarVedioView.getLayout().findViewById(
                                        R.id.camera_close);
                        camera_close.setVisibility(View.INVISIBLE);
                        camera_close = null;
                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
                                R.id.camera_change);
                        imgv.setVisibility(View.GONE);
                        Button btn_temp;
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                R.id.crtl_360_rear);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setTextSize(18);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setTextSize(18);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                R.id.crtl_360_left);
                        btn_temp.setTextSize(18);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                R.id.crtl_360_left_right);
                        btn_temp.setVisibility(View.INVISIBLE);
                        btn_temp.setTextSize(18);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                R.id.crtl_360_right);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setTextSize(18);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                R.id.crtl_360_vision_set);
                        btn_temp.setVisibility(View.GONE);
                        btn_temp = null;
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

    private void initRadarButtonText() {
        btn_front = (Button) mRadarVedioView.getLayout().findViewById(
                R.id.crtl_360_front);

        btn_rear = (Button) mRadarVedioView.getLayout().findViewById(
                R.id.crtl_360_rear);

        btn_left = (Button) mRadarVedioView.getLayout().findViewById(
                R.id.crtl_360_left);

        btn_right = (Button) mRadarVedioView.getLayout().findViewById(
                R.id.crtl_360_right);

        btn_front.setText(R.string.str_baic_front);
        btn_rear.setText(R.string.str_baic_rear);
        btn_left.setText(R.string.str_baic_left);
        btn_right.setText(R.string.str_baic_right);
    }

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            byte[] cmdArr = new byte[3];
            for (int i = 0; i < cmdArr.length; i++) {
                cmdArr[i] = 0x00;
            }
            cmdArr[0] = (byte) 0x82;
            cmdArr[1] = (byte) 0x01;
            switch (v.getId()) {
                case R.id.crtl_360_front:
                    cmdArr[2] = (byte) 0x04;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_rear:
                    cmdArr[2] = (byte) 0x05;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_left:
                    cmdArr[2] = (byte) 0x02;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_right:
                    cmdArr[2] = (byte) 0x03;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    break;
                default:
                    break;
            }

            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON = 2;

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DISMISS_ICON:
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(
                        R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;

                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(
                        R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                camera_close = null;
                sendStringCmd("820100");
                break;
        }
    }
    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }


    private void initSetting() {

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanBusData_Raise_Geely();
        }
        return mCanbusData;
    }

    @Override
    public void RequestData() {

    }

    private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();

    @Override
    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

    private byte[] airArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0] & 0xff) {
            case 0x20:
                readSwcKeyInfo(pData, size);
                break;
            case 0x21:
                readIdriveInfo(pData, size);
                break;
            case 0x23:
                if (!Util.checkDiff(pData, airArr, pData[0], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
            case 0x30:
                readAngleInfo(pData, size);
                break;
            case 0x40:
                read360Info(pData, size);
                break;
            case 0x7F:
                ReadVersionInfo(pData, size);
                break;
            default:
                break;
        }
        return false;
    }

    private void readIdriveInfo(byte[] pData, int size){
        if ((pData[2]&0xff) == 0x11) {
            goToOffset( pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_ADD);
        } else if ((pData[2]&0xff) == 0x10) {
            goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_DEC);
        }else {
            if ((pData[3] & 0xff) == 1) {
                handlePanelPress(pData[2] & 0xFF);
            } else if ((pData[3] & 0xff) == 0) {
                handleSWCRelease(mCurrentSWCKeyCode);
            }
        }
    }

    private void handlePanelPress(int keycode) {
        if (mCurrentSWCKeyCode != 0) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x03:
                if(CanDataBaseDecorder.BTinfo2.bt_status == CanDataBaseDecorder.BTinfo2.CALL_STATE_FREE
                        || CanDataBaseDecorder.BTinfo2.bt_status == CanDataBaseDecorder.BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x07:
                mCurrentSWCKeyCode = K_BACK;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x09://倒车
                break;
            case 0x0A://UP
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0B://DOWN
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0C://LEFT
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0D://RIGHT
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;

        }
    }
    ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<ICarInfoItem>();

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        // TODO Auto-generated method stub
        return myCarInfoList;
    }



    private void read360Info(byte[] pData, int size) {
        if (Util.get1byteToShort(pData[2]) == 1) {
            handle360Video(true);
        }else {
            handle360Video(false);
        }
    }



    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 1;
        int tmpdata = Util.get2byteToInt(pData[2], pData[3]);
        if (Util.getData(pData[2], 7) == 0) {
            direction = 1;
            eps = tmpdata / 100;
        } else {
            direction = -1;
            eps = (0xffff - tmpdata) / 100;
        }
        if (eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    private void ReadVersionInfo(byte[] pData, int size) {

        String isoString = "";
        try {
            isoString = new String(pData, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        isoString = isoString.substring(2, size);
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
    }

    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {
        mDoorView.mFront = Util.getData(pData[2], 2);
        mDoorView.mRear = Util.getData(pData[2], 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[2], 2, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[2], 2, 7);
    }


    //1:  紅2 黃3 。藍2。
    //2:  紅2 黃3 。藍1。
    //3  :紅2 黃3 。
    //4:  紅2 黃2 。
    //5:  紅2  黃1 。
    //6:  紅2
    //7:  紅1
    //8:  無
    private int getRadarLevel(int data) {
        int radarData = 0;
        radarData = data & 0xff;
        int level = 0;
        if (radarData == 1) {
            level = 7;
        } else if (radarData == 2) {
            level = 6;
        } else if (radarData == 3) {
            level = 5;
        } else if (radarData == 4) {
            level = 4;
        } else if (radarData == 5) {
            level = 3;
        } else if (radarData == 6) {
            level = 2;
        } else if (radarData == 7) {
            level = 1;
        } else {
            level = 8;
        }
        return level;
    }

    private void readSwcKeyInfo(byte[] pData, int size) {
        if (pData[3] == 0x01) {
            handleSWCPress(pData[2] & 0xFF);
        } else if (pData[3] == 0x00) {
            handleSWCRelease(mCurrentSWCKeyCode);
            prekeycode = 0x00;
        }
    }

    private int prekeycode = 0x00;

    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x08:
                if (CanDataBaseDecorder.BTinfo2.bt_status == CanDataBaseDecorder.BTinfo2.CALL_STATE_FREE ||
                        CanDataBaseDecorder.BTinfo2.bt_status == CanDataBaseDecorder.BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            default:
                break;
        }
    }

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);
        } else {
            air_obj.cycleMode(2);
        }

        if (Util.getData(pData[2], 4) == 1) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }

        air_obj.autoMode(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2], 2));
        air_obj.rearDisFog(Util.getData(pData[2], 1));
        air_obj.frontDisFog(Util.getData(pData[2], 0));
        air_obj.windMode(dealWindMode(pData[3]));
        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[4] & 0xff);

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_GEELY_18_BOYUE){
            if ((pData[6] & 0xFF) == 0x00) {
                air_obj.setLeftTemp("LO");
            } else if ((pData[6] & 0xFF) == 0x1E) {
                air_obj.setLeftTemp("HI");
            } else if (pData[6] >= 0x01 && pData[6] <= 0x1D) {
                float temp = (pData[6] & 0xff) * 0.5f + 17.0f;
                air_obj.setLeftTemp("" + temp + getStr(R.string.Centigrade));
            }

            if ((pData[7] & 0xFF) == 0x00) {
                air_obj.setRightTemp("LO");
            } else if ((pData[7] & 0xFF) == 0x1E) {
                air_obj.setRightTemp("HI");
            } else if (pData[7] >= 0x01 && pData[7] <= 0x1D) {
                float temp = (pData[7] & 0xff) * 0.5f + 17.0f;
                air_obj.setRightTemp("" + temp + getStr(R.string.Centigrade));
            }
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_GEELY_14_17_BoRui) {
            air_obj.setLeftTemp((pData[5]&0xff)+15+getStr(R.string.Centigrade));
            air_obj.setRightTemp((pData[5]&0xff)+15+getStr(R.string.Centigrade));
        }

        air_obj.setAirQuality(Util.getData(pData[8], 7));
        air_obj.setIon(Util.getData(pData[8], 4));
        air_obj.leftChairHeat(Util.getData(pData[8], 2, 3));
        air_obj.rightChairHeat(Util.getData(pData[8], 0, 1));
        if (CanApp.air_show &&
                ((air_obj.getPowerFlag() > 0) || (air_obj.getWind_level() > 0))) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private int dealWindMode(int data) {
        switch (data) {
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
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
    }



    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);
    }

    @Override
    public boolean RadioInfo() {
        return false;
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[8];
        cmdByte[0] = (byte) 0x8A;
        cmdByte[1] = 0x06;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x80;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x40;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x20;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x10;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x02;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x00;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getWind_level() < 8) {
                        int windLevel = air_obj.getWind_level() + 1;
                        cmdByte[3] = (byte) (windLevel << 4);
                    }
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (air_obj.getWind_level() > 0) {
                        int windLevel = air_obj.getWind_level() - 1;
                        cmdByte[3] = (byte) (windLevel << 4);
                    }
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x08;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x04;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) (0x01 << 5);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) (0x02 << 5);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) (0x03 << 5);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) (0x04 << 5);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_wind_up:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) (0x05 << 5);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[4] = (byte) 0x01;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[4] = 0x00;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[5] = (byte) 0x02;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[5] = 0x00;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[5] = (byte) 0x01;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[5] = 0x00;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[6] = (byte) 0x02;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[6] = 0x00;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[6] = (byte) 0x01;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[6] = 0x00;
                }
                break;
            case R.id.air_set_quality:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[7] = (byte) 0x80;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[7] = 0x00;
                }
                break;
            case R.id.air_set_ion:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[7] = (byte) 0x20;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[7] = 0x00;
                }
                break;
            case R.id.air_set_left_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[7] = (byte) 0x01;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[7] = 0x00;
                }
                break;
            case R.id.air_set_right_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[7] = (byte) 0x02;
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[7] = 0x00;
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
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        } else if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }else if(imageID == R.drawable.can_panorama){
           sendStringCmd("820101");
            handle360Video(true);
        }
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }
}
