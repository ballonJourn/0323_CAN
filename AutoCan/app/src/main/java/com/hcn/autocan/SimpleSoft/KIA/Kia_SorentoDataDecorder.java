package com.hcn.autocan.SimpleSoft.KIA;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotDataDecorder;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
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
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;

import static android.carsource.McuConstant.K_BACKLIGHT;
import static android.carsource.McuConstant.K_BAND;
import static android.carsource.McuConstant.K_BT;
import static android.carsource.McuConstant.K_ENTER;
import static android.carsource.McuConstant.K_EQ;
import static android.carsource.McuConstant.K_HANGDOWN;
import static android.carsource.McuConstant.K_MUSIC;
import static android.carsource.McuConstant.K_MUTE;
import static android.carsource.McuConstant.K_NAVI;
import static android.carsource.McuConstant.K_NEXT;
import static android.carsource.McuConstant.K_PREV;
import static android.carsource.McuConstant.K_SCROLL_L;
import static android.carsource.McuConstant.K_SCROLL_R;
import static android.carsource.McuConstant.K_SOURCE;
import static android.carsource.McuConstant.K_VOLUME_DEC;
import static android.carsource.McuConstant.K_VOLUME_INC;

public class Kia_SorentoDataDecorder extends CanDataBaseDecorder implements View.OnClickListener {
    private static final int DISMISS_ICON = 2;
    private static final int SHOW_DIALOG = 3;
    private static final int CHANG_BG = 1;
    private final String ACTION_HCN_AUTOSOURCE_APPMODE = "com.hcn.autosource.AppMode";
    private final String EXTRA_APPMODE = "APPMODE";
    private final String AutoCan_BT_MSG_KEY_Mute = "com.hcn.auto.BT_MSG_KEY_Mute";
    public SharedPreferencesUtil sp;
    //全景图标高亮相关
    public int kia_po1 = 0;
    public int kia_po2 = 0;
    public int kia_po3 = 0;
    public int kia_po4 = 0;
    public int kia_po5 = 0;
    public int kia_po6 = 0;
    public int kia_po7 = 0;
    public int kia_po8 = 0;
    public int kia_po9 = 0;
    public int kia_poA = 0;
    public int kia_set1 = 0;
    public int kia_set2 = 0;
    public int kia_3f_1 = 0;
    public int kia_3f_2 = 0;
    public int kia_3f_3 = 0;
    public int kia_3f_4 = 0;
    public int kia_3r_1 = 0;
    public int kia_3r_2 = 0;
    public int kia_3r_3 = 0;
    public int kia_3r_4 = 0;
    protected CanAirWindowDisp mAirView_rear = null;
    int[][] mSorentoMenuItemData = {
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_bluelink_n, R.string.main_bluelink},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_setting, R.string.main_canset},
    };
    KiaCanbusData mKiaData = null;
    ArrayList<ICarInfoItem> myCarInfoList = null;
    ICarInfoItem item_reverse = new CarInfoItem();
    ICarInfoItem item_light_info = new CarInfoItem();
    ICarInfoItem item_hand_park = new CarInfoItem();
    ICarInfoItem item_ERA_GLONASS = new CarInfoItem();
    IMenuItem menuSetting = new MenuItem();
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    ArrayList<ISettingItem> settingList = null;
    ISettingItem itemLanguage = new SettingItem();
    String Language[][] =
            {{getStr(R.string.HDF1_CN), getStr(R.string.HDF1_EN), getStr(R.string.korean), getStr(R.string.Russian), getStr(R.string.Turkish), getStr(R.string.French), getStr(R.string.German), getStr(R.string.Spanish)
                    , getStr(R.string.Czech), getStr(R.string.danish), getStr(R.string.Italian), getStr(R.string.magyar), getStr(R.string.Dutch), getStr(R.string.Norwegian), getStr(R.string.Polish), getStr(R.string.slovak)
                    , getStr(R.string.Swedish), getStr(R.string.Portuguese)}
                    , {"C6080201", "C6080202", "C6080203", "C6080204", "C6080205", "C6080206", "C6080207", "C6080208",
                    "C6080209", "C608020A", "C608020B", "C608020C", "C608020D", "C608020E", "C608020F", "C6080210"
                    , "C6080211", "C6080212"}};
    private FrontRadarWindow mFrontRadarView = null;
    private AudioManager mAudioManager = null;
    private int mOldMode;
    private IAir air_obj_rear;
    private ImageButton imgv = null;
    private LinearLayout layout_kia_360 = null;
    Handler myHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {

            switch (msg.what) {
                case CHANG_BG:
                    break;
                case DISMISS_ICON:
                    layout_kia_360.setVisibility(View.GONE);
                    imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                    imgv.setVisibility(View.GONE);
                    ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                    camera_close.setVisibility(View.GONE);
                    camera_close = null;
                    break;
                case SHOW_DIALOG:
                    break;
            }
        }

        ;
    };
    private LinearLayout layout_page1 = null;
    private LinearLayout layout_page2 = null;
    private LinearLayout layout_page3f = null;
    private LinearLayout layout_page3r = null;
    private Button poSetting = null;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    private int old_rear_air_data_temp = -1;

    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;

    public Kia_SorentoDataDecorder(Context mContext) {
        super(mContext);
        mKiaData = new KiaCanbusData();
        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        air_obj.windLevelMax(8);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
                this);
        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_XP_KIA_SONATA_9){
            mRadarVedioView.SetRadarDisplay(0, true);
        }else {
            mRadarVedioView.SetRadarDisplay(2, true);
        }

        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        sp = new SharedPreferencesUtil(mContext);
        mKiaData.m_bFad = (Integer) sp.get(mKiaData.KEY_FAD, 10);
        mKiaData.m_bBal = (Integer) sp.get(mKiaData.KEY_BAL, 10);
        mKiaData.m_bTre = (Integer) sp.get(mKiaData.KEY_TRE, 10);
        mKiaData.m_bMid = (Integer) sp.get(mKiaData.KEY_MID, 10);
        mKiaData.m_bBass = (Integer) sp.get(mKiaData.KEY_BASS, 10);

        air_obj_rear = new AIR();
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                air_obj_rear);
        InitSetting();
        initEQ();
        layout_kia_360 = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_kia_360);
        ScrollView scrollView=(ScrollView)layout_kia_360.getParent();
        scrollView.setVisibility(View.VISIBLE);
        layout_page1 = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page1);
        layout_page2 = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page2);
        layout_page3f = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page3_front);
        layout_page3r = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_kia_page3_rear);
        poSetting = (Button) mRadarVedioView.getLayout().findViewById(R.id.kia_po_setting);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po1).setOnClickListener(this);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po2).setOnClickListener(this);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po3).setOnClickListener(this);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po4).setOnClickListener(this);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po6).setOnClickListener(this);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po7).setOnClickListener(this);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po8).setOnClickListener(this);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po9).setOnClickListener(this);
        Button btn = mRadarVedioView.getLayout().findViewById(R.id.kia_set1);
        btn.setText(getStr(R.string.guideline_display));
        btn = mRadarVedioView.getLayout().findViewById(R.id.kia_set2);
        btn.setText(getStr(R.string.front_rear_approach_warning_display));
        btn = null;
        //set Click/Touch listener
        mRadarOnClick = new ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        camera_close = null;
                        layout_kia_360.setVisibility(View.VISIBLE);
                        myHandler.removeMessages(DISMISS_ICON);
                        myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        break;
                    case MotionEvent.ACTION_UP:
                        break;
                }
            }
        });
    }

    //EQ info
    private UIEQDataInfo mEqDataInfo = null;
    @Override
    public Object getPageDataInfo() {
        return mEqDataInfo;
    }
    private void initEQ(){
        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            //
            mEqDataInfo.m_bMaxBass = 20;
            mEqDataInfo.m_bMaxTre = 20;
            mEqDataInfo.m_bMaxMid = 20;
            mEqDataInfo.m_bMaxBalance = 21;
            mEqDataInfo.m_bBal = 10;
            mEqDataInfo.m_bFad = 10;

            mEqDataInfo.m_bMinTre = 0;
            mEqDataInfo.m_bMinBass = 0;
            mEqDataInfo.m_bMinBalance = 0;

            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_KIA_SORENTO) {
                mEqDataInfo.m_bMaxCurrVol = 45;
                mEqDataInfo.m_bMedCurrVol = 23;
            }else {
                mEqDataInfo.m_bMaxCurrVol = 35;
                mEqDataInfo.m_bMedCurrVol = 18;
            }


            mEqDataInfo.title_Mute = getStr(R.string.mute);
            mEqDataInfo.m_bHaveOnOffTemp = false;
            mEqDataInfo.m_bHaveSurroundSound = false;
            mEqDataInfo.m_bHaveReset=false;
            mEqDataInfo.m_bHaveBoom = false;//是否有重低音
            mEqDataInfo.m_bHaveMid = true;//没有中音
            mEqDataInfo.m_bHaveSpeedOfLinkage = false;
            mEqDataInfo.m_bHaveALC = false;
            mEqDataInfo.m_bHaveVol = true;
            mEqDataInfo.m_bHaveMute = true;
            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
    }

    class EqPageOnClick implements UIEQDataInfo.OnClickInterface {
        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            switch (v.getId()) {
                case R.id.btn_balance_up:
                    if (mEqDataInfo.m_bFad > 0) {
                        mEqDataInfo.m_bFad --;
                    }
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad < 20) {
                        mEqDataInfo.m_bFad ++;
                    }
                    break;
                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal < 20) {
                        mEqDataInfo.m_bBal ++;
                    }
                    break;
                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal > 0) {
                        mEqDataInfo.m_bBal --;
                    }
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass < 20) {
                        mEqDataInfo.m_bBass ++;
                    }
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass > 0) {
                        mEqDataInfo.m_bBass --;
                    }
                    break;
                case R.id.btn_treb_add:
                    if (mEqDataInfo.m_bTre < 20) {
                        mEqDataInfo.m_bTre ++;
                    }
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre > 0) {
                        mEqDataInfo.m_bTre --;
                    }
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid < 20) {
                        mEqDataInfo.m_bMid ++;
                    }
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid > 0) {
                        mEqDataInfo.m_bMid --;
                    }
                    break;
                case R.id.tv_mute:
                    if( mEqDataInfo.m_bMute > 0) {
                        mEqDataInfo.m_bMute = 0x00;
                    }else {
                        mEqDataInfo.m_bMute = 0x01;
                    }
                    break;
                case R.id.btn_vol_add:
                    if (mEqDataInfo.m_bCurrVol < mEqDataInfo.m_bMaxCurrVol) {
                        mEqDataInfo.m_bCurrVol ++;
                    }
                    break;
                case R.id.btn_vol_sub:
                    if (mEqDataInfo.m_bCurrVol > 0) {
                        mEqDataInfo.m_bCurrVol --;
                    }
                    break;
                default:
                    break;
            }
            byte[] data = new byte[8];
            data[0] = (byte) 0xC7;
            data[1] = (byte) 0x06;
            data[2] = (byte) 0x00;
            data[3] = (byte) mEqDataInfo.m_bFad;
            data[4] = (byte) mEqDataInfo.m_bBal;
            data[5] = (byte) mEqDataInfo.m_bTre;
            data[6] = (byte) mEqDataInfo.m_bMid;
            data[7] = (byte) mEqDataInfo.m_bBass;
            sendCmdToCan(data, data.length);

            byte[] cmdData = new byte[3];
            cmdData[0] = (byte) 0xC4;
            cmdData[1] = (byte) 0x01;
            cmdData[2] = (byte) ((mEqDataInfo.m_bMute << 7) | mEqDataInfo.m_bCurrVol);
            sendCmdToCan(cmdData, cmdData.length);

            mKiaData.setRefreshType(CanBaseData.CanEQType);
            NotifyUI(mKiaData, 0);
        }
    }

    @Override
    public void RequestData() {
        sendStringCmd("810101");

        byte[] requsetData = {(byte) 0x90, 0x01, 0x27};
        sendCmdToCan(requsetData, requsetData.length);
        sendStringCmd("900130");

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_KIA_SORENTO){
            sendStringCmd("CA0102");
        }
    }

    @Override
    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mKiaData == null) {
            mKiaData = new KiaCanbusData();
        }
        return mKiaData;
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
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]) {
            case 0x14:
                if (pData[2] != 0) {
                    handleCanIlluminPWM((pData[2] & 0xFF) * 80 / 0xFF);
                }
                break;
            case 0x20:
                if ((pData[2] & 0xFF) == 0x3C || (pData[2] & 0xFF) == 0x81 || (pData[2] & 0xFF) == 0x8A) {
                    PerformSWCKey(K_VOLUME_INC);
                } else if ((pData[2] & 0xFF) == 0x3D || (pData[2] & 0xFF) == 0x82 || (pData[2] & 0xFF) == 0x8B) {
                    PerformSWCKey(K_VOLUME_DEC);
                } else if ((pData[2] & 0xFF) == 0x3E) {
                    PerformSWCKey(K_SCROLL_R);
                } else if ((pData[2] & 0xFF) == 0x3F) {
                    PerformSWCKey(K_SCROLL_L);
                } else {
                    if (pData[3] == 0x01) {
                        handleSWCPress(pData[2] & 0xFF);
                    } else if (pData[3] == 0x02) {// 连续按键有效
                        handleSWCContinuePress();
                    } else {// 释放按键
                        handleSWCRelease(mCurrentSWCKeyCode);
                    }
                }
                break;
            case 0x21:
                if (old_rear_air_data_temp != Util.getData(pData[7], 7)) {
                    ReadAirInfo_rear(pData, size);
                    old_rear_air_data_temp = Util.getData(pData[7], 7);
                } else {
                    ReadAirInfo(pData, size);
                }
                mKiaData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mKiaData, pData[1]);
                break;
            case 0x22:
                ReadRearRadarInfo(pData, size);
                break;
            case 0x23:
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x24:
                ReadGeneralInfo(pData, size);
                break;
            case 0x25:
                readParkStatus(pData);
                break;
            case 0x26:
                readAngleInfo(pData,size);
                break;
            case 0x27:
                ReadOutsideTempInfo(pData, size);
                break;
            case 0x29:
                mKiaData.mHavePANode = pData[2];
                if (mKiaData.mHavePANode == 0x00) {
                    mSorentoMenuItemData[0][0] = 0x00;//NO PA
                }
                break;
            case 0x30:
                ReadVersionInfo(pData, size);
                break;
            case 0x32:
                ReadBluelinkInfo(pData, size);
                break;
            case 0x41:
                readSetting(pData,size);
                break;
            case 0x50:
                read360State(pData, size);
                readParkSetting(pData, size);
                break;
            case (byte) 0x95:
                ReadEra_GlonassInfo(pData, size);
                break;
        }
        return false;
    }

    private void readSetting(byte[] pData, int size){
        item_C603.setItemIndex(Util.getData(pData[2],7));
        if( Util.getData(pData[2],0,1) == 0 ){
            item_C604.setShowValue(getStr(R.string.hw_gm_nomal_mode));
        }else if(Util.getData(pData[2],0,1) == 1){
            item_C604.setShowValue(getStr(R.string.raise_hd_gj_mode));
        }else {
            item_C604.setShowValue(getStr(R.string.raise_hd_fs_mode));
        }
        item_C610.setItemIndex(Util.getData(pData[3],7));
        item_C611.setItemIndex(Util.getData(pData[3],6));
        mKiaData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mKiaData, 0);
    }

    private void readAngleInfo(byte[] pData, int size){
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[3], pData[2]);
        if(Util.getData(pData[3], 7) == 1){
            direction = -1;//right
            eps = (65536 - eps)/85;

        }else{
            direction = 1;//left
            eps = eps/85;
        }
        if(eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    @Override
    public void handleSWCPress(int keycode) {
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = 0;
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01:// 音量长按500MS
                mCurrentSWCKeyCode = K_VOLUME_INC;
                PerformSWCKey(mCurrentSWCKeyCode);
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x02:
                mCurrentSWCKeyCode = K_VOLUME_DEC;
                PerformSWCKey(mCurrentSWCKeyCode);
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x04:// << down
            case 0x3A:
            case 0x42://2018 Sonata9 Track1+
            case 0x85:
                mCurrentSWCKeyCode = K_NEXT;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:// >> up
            case 0x39:
            case 0x41://Sonata9 Seek1-
            case 0x86:
                mCurrentSWCKeyCode = K_PREV;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05://TEL
            case 0x38:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = K_BT;
                } else {
                    mCurrentSWCKeyCode = K_HANGDOWN;
                }
                break;
            case 0x06:
            case 0x89:
                mCurrentSWCKeyCode = K_MUTE;
                break;
            case 0x07:
            case 0x88:
                mCurrentSWCKeyCode = K_SOURCE;
                break;
            case 0x08://mic
                Intent it1 = new Intent(AutoCan_BT_MSG_KEY_Mute);
                if (null != mServiceContext) {
                    mServiceContext.sendBroadcast(it1);
                }
                break;
            case 0x09://display
                mCurrentSWCKeyCode = K_BACKLIGHT;//off screen
                break;
            case 0x0A:// K7 H
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
                break;
            case 0x0B:// K7 M
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_TIME_SET;
                break;
            case 0x0C:// K7 R
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0D:// K5 CH+
            case 0x83:
                mCurrentSWCKeyCode = K_SCROLL_R;
                break;
            case 0x0E:// K5 CH-
            case 0x84:
                mCurrentSWCKeyCode = K_SCROLL_L;
                break;
            case 0x0F:// K5 power
            case 0x3B:
            case 0x40://2018 Sonata9 power
            case 0x87:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;// K_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x10:// IX45 hangup
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x12:// yuyin
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x30:// UVO (Sonata9 H BlueLink L DISP)
                mCurrentSWCKeyCode = K_BACKLIGHT;
                break;
            case 0x31:// Map (Kx5 M Media)
                mCurrentSWCKeyCode = K_NAVI;
                break;
            case 0x32:// (KX5 H UVO M DISP) (Sonata9 H Nav)
                mCurrentSWCKeyCode = K_EQ;
                break;
            case 0x33:// setup
            case 0x34:// setup
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.setClassName("com.android.settings", "com.android.settings.Settings");
                mServiceContext.startActivity(intent);
                break;
            case 0x35:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x36://FM/AM  (KX5 M HOME)
                mCurrentSWCKeyCode = K_BAND;
                break;
            case 0x37://Media  (KX5 M FM/AM)
                mCurrentSWCKeyCode = K_MUSIC;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }

    @Override
    public void handleSWCRelease(int keycode) {
        if (mbSWCLongPress) {
            mbSWCLongPress = false;
            mHandler.removeMessages(SWC_LONG_PRESS);
            return;
        }
        mHandler.removeMessages(SWC_LONG_PRESS);

        if (keycode == OpandoraKeyIndex.KEY_POWER) {
            PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
        } else {
            if (keycode != 0x00
                    && keycode != K_VOLUME_INC// Vol只处理按下和长按
                    && keycode != K_VOLUME_DEC) {
                PerformSWCKey(keycode);
            }
        }

        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
    }

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if( Util.getData(pData[2], 5) == 1){
            air_obj.cycleMode(1);
        }else {
            air_obj.cycleMode(2);
        }
        air_obj.SmallAuto(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2], 2));
        air_obj.frontDisFog(Util.getData(pData[2], 0));
        air_obj.windMode(dealWindMode(Util.getData(pData[3],5,7)));
        int mDisplayReq = Util.getData(pData[3], 4);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));

        int mLeftTemperature = (pData[4] & 0xFF);
        int mRightTemperature = (pData[5] & 0xFF);
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_XP_KIA_SORENTO) {
            if ( mLeftTemperature == 0x00) {
                air_obj.setLeftTemp("LO");
            } else if ( mLeftTemperature == 0x22) {
                air_obj.setLeftTemp("HI");
            } else if ( mLeftTemperature >= 0x01 && mLeftTemperature <= 0x21) {
                air_obj.setLeftTemp( (15 + mLeftTemperature * 0.5f) + getStr(R.string.Centigrade) );
            } else {
                air_obj.setLeftTemp("--");
            }

            if (mRightTemperature == 0x00) {
                air_obj.setRightTemp("LO");
            } else if (mRightTemperature == 0x22) {
                air_obj.setRightTemp("HI");
            } else if (mRightTemperature >= 0x01 && mRightTemperature <= 0x21) {
                air_obj.setRightTemp( (15 + mRightTemperature * 0.5f) + getStr(R.string.Centigrade));
            } else {
                air_obj.setRightTemp("--");
            }
        } else {
            if (mLeftTemperature == 0x00) {
                air_obj.setLeftTemp("LO");
            } else if (mLeftTemperature == 0x1E) {
                air_obj.setLeftTemp("HI");
            } else if ( mLeftTemperature >= 0x01 && mLeftTemperature <= 0x1D) {
                air_obj.setLeftTemp((17 + mLeftTemperature * 0.5f) + getStr(R.string.Centigrade));
            } else {
                air_obj.setLeftTemp("--");
            }

            mRightTemperature = (pData[5] & 0xFF);
            if (mRightTemperature == 0x00) {
                air_obj.setRightTemp("LO");
            } else if (mRightTemperature == 0x1E) {
                air_obj.setRightTemp("HI");
            } else if (mRightTemperature >= 0x01 && mRightTemperature <= 0x1D) {
                air_obj.setRightTemp( (17 + mRightTemperature * 0.5f) + getStr(R.string.Centigrade) );
            } else {
                air_obj.setRightTemp("--");
            }
        }

        if (mDisplayReq != 0) {
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                    && CanApp.air_show ) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }

        if (Util.getData(pData[6], 6) == 1) {//Climate 切换空调菜单
        }
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x00:
                return 0;
            case 0x01:
                return MyContants.WM_DOWN;
            case 0x02:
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

    private void ReadFrontRadarInfo(byte[] pData, int size) {
        mRadarVedioView.mFrontLeft = GetRadarLevel(pData[2]);
        mRadarVedioView.mFrontMidLeft = GetRadarLevel(pData[3]);
        mRadarVedioView.mFrontMidRight = GetRadarLevel(pData[4]);
        mRadarVedioView.mFrontRight = GetRadarLevel(pData[5]);

        mFrontRadarView.mFrontLeft = GetRadarLevel(pData[2]);
        mFrontRadarView.mFrontMidLeft = GetRadarLevel(pData[3]);
        mFrontRadarView.mFrontMidRight = GetRadarLevel(pData[4]);
        mFrontRadarView.mFrontRight = GetRadarLevel(pData[5]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }

        if (mFrontRadarView.getShow()) {
            mFrontRadarView.RefreshUpdata();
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

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }

        if (mFrontRadarView.getShow()) {
            mFrontRadarView.RefreshUpdata();
        }

    }

    /**
     * @param data
     * @return 8不显示 7最近 1最远
     */
    private int GetRadarLevel(int data) {
        int radarLevel = 8;
        if (data == 0x01) {
            radarLevel = 0x07;
        } else if (data == 0x02) {
            radarLevel = 0x05;
        } else if (data == 0x03) {
            radarLevel = 0x03;
        }
        return radarLevel;
    }

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    private void ReadGeneralInfo(byte[] pData, int size) {
        if (mDoorView.mFrontRight != Util.getData(pData[3], 1)
                || mDoorView.mFrontLeft != Util.getData(pData[3], 0)
                || mDoorView.mRearRight != Util.getData(pData[3], 3)
                || mDoorView.mRearLeft != Util.getData(pData[3], 2)
                || mDoorView.mRear != Util.getData(pData[3], 4)) {
            mDoorView.mFrontRight = Util.getData(pData[3], 1);
            mDoorView.mFrontLeft = Util.getData(pData[3], 0);
            mDoorView.mRearRight = Util.getData(pData[3], 3);
            mDoorView.mRearLeft = Util.getData(pData[3], 2);
            mDoorView.mRear = Util.getData(pData[3], 4);
            int nIsHasOneOpen = mDoorView.mRear + mDoorView.mFrontLeft
                    + mDoorView.mFrontRight + mDoorView.mRearLeft
                    + mDoorView.mRearRight;
            if (nIsHasOneOpen > 0) {
                mDoorView.Refresh();
            } else {
                mDoorView.HideMsg();
            }
        }

        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        item_reverse.setTitle(getStr(R.string.bnr_sonata_reverse));
        item_reverse.setValue(Util.getData(pData[2], 0) == 1 ?
                getStr(R.string.bnr_sonata_reverse_1) :
                getStr(R.string.bnr_sonata_reverse_0));
        if (!myCarInfoList.contains(item_reverse)) {
            myCarInfoList.add(item_reverse);
        }

        item_light_info.setTitle(getStr(R.string.bnr_ford_light_info));
        item_light_info.setValue(Util.getData(pData[2], 2) == 1 ? "ON" : "OFF");
        if (!myCarInfoList.contains(item_light_info)) {
            myCarInfoList.add(item_light_info);
        }

        item_hand_park.setTitle(getStr(R.string.bnr_ford_hand_park));
        item_hand_park.setValue(Util.getData(pData[2], 1) == 1 ?
                getStr(R.string.bnr_sonata_hand_park_1) :
                getStr(R.string.bnr_sonata_hand_park_0));
        if (!myCarInfoList.contains(item_hand_park)) {
            myCarInfoList.add(item_hand_park);
        }

        mKiaData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mKiaData, pData[1]);
    }

    ICarInfoItem info_right_blind_spot_system_status=new CarInfoItem();
    ICarInfoItem info_left_blind_spot_system_status=new CarInfoItem();
    private void readParkStatus(byte[] pData){
        info_right_blind_spot_system_status.setTitle(getStr(R.string.right_blind_spot_system_status));
        if (Util.getData(pData[2],3)==0x01){
            info_right_blind_spot_system_status.setValue(getStr(R.string.right_rear)+getStr(R.string.obstacle_warning));
        }else {
            info_right_blind_spot_system_status.setValue(getStr(R.string.normal_no_warning));
        }
        info_left_blind_spot_system_status.setTitle(getStr(R.string.left_blind_spot_system_status));
        if (Util.getData(pData[2],2)==0x01){
            info_left_blind_spot_system_status.setValue(getStr(R.string.left_rear)+getStr(R.string.obstacle_warning));
        }else {
            info_left_blind_spot_system_status.setValue(getStr(R.string.normal_no_warning));
        }

        if (!myCarInfoList.contains(info_right_blind_spot_system_status)) {
            myCarInfoList.add(info_right_blind_spot_system_status);
        }
        if (!myCarInfoList.contains(info_left_blind_spot_system_status)) {
            myCarInfoList.add(info_left_blind_spot_system_status);
        }
        mKiaData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mKiaData, 0);
    }

    private void ReadOutsideTempInfo(byte[] pData, int size) {
        int temp = 0;
        if (pData[2] < 0) {
            temp = -(0xFF - (pData[2] & 0xFF) + 1);
        } else {
            temp = pData[2];
        }
        if (temp >= -40 && temp <= 87) {
            mKiaData.outdoortemp = String.format("%d", temp) + mServiceContext.getString(R.string.Centigrade);
        }
        mKiaData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mKiaData, pData[1]);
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
        mKiaData.CanVersion = isoString;
        mKiaData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mKiaData, pData[0]);
    }

    private void ReadBluelinkInfo(byte[] pData, int size) {
        if (pData[2] == 0x01) {
            mKiaData.mSpeakOrListen = pData[3];
        } else if (pData[2] == 0x02) {
            mKiaData.mTime = String.format("%02d:%02d:%02d", pData[3], pData[4], pData[5]);
        } else if (pData[2] == 0x03) {
            String tmpString = "";
            try {
                tmpString = new String(pData, "utf-8");
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
            mKiaData.mInfo = tmpString.substring(3, tmpString.length());
        } else if (pData[2] == 0x04) {
            String tmpString = "";
            try {
                tmpString = new String(pData, "utf-8");
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
            mKiaData.mName = tmpString.substring(3, tmpString.length());
        } else if (pData[2] == 0x05) {
            String tmpString = "";
            try {
                tmpString = new String(pData, "utf-8");
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
            mKiaData.mAddress = tmpString.substring(3, tmpString.length());
        } else if (pData[2] == 0x06) {
            String tmpString = "";
            try {
                tmpString = new String(pData, "utf-8");
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
            mKiaData.mTel = tmpString.substring(3, tmpString.length());
        } else if (pData[2] == 0x07) {
            mKiaData.mDeviceStatus = pData[3];
            if (mKiaData.mDeviceStatus == 0x01) {
                mOldMode = mCurMode;
                if (mServiceContext != null) {
                    Intent intent = new Intent(mServiceContext,
                            CanActivity.class);
                    intent.putExtra("ToFragment",
                            KiaBluelinkFragment.class.getName());
                    mServiceContext.startActivity(intent);
                }
                SwitchAuxAudio(true);
            } else if (mKiaData.mDeviceStatus == 0x04) {
                SwitchAuxAudio(false);
            }
        }
        mKiaData.setRefreshType(CanBaseData.CanDriveInfo);
        NotifyUI(mKiaData, pData[2]);
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void ModeChangCallBack(int arg0, String arg1) {
        switch (arg0) {
            case AppMode.TUNER:
                RadioInfo();
                break;
            case AppMode.MUSIC:
                SendMedioInfo();
                break;
            case AppMode.VIDEO:
                SendMedioInfo();
                break;
            case AppMode.AUX: {
                byte[] mModeData = new byte[10];
                mModeData[0] = (byte) 0xC0;
                mModeData[1] = (byte) 0x08;
                mModeData[2] = (byte) 0x07;
                mModeData[3] = (byte) 0x30;
                sendCmdToCan(mModeData, mModeData.length);
            }
            break;
            case AppMode.FRONT_AUX:
                break;
            case AppMode.BTA2DP:
                sendStringCmd("C0080B00");
                break;
            case POWER_OFF: {
                byte[] mModeData = new byte[10];
                mModeData[0] = (byte) 0xC0;
                mModeData[1] = (byte) 0x08;
                mModeData[2] = (byte) 0x0C;
                mModeData[3] = (byte) 0x00;
                sendCmdToCan(mModeData, mModeData.length);
            }
            break;
            default:
                break;
        }
    }

    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        byte[] pData = new byte[10];

        pData[0] = (byte) 0xC0;
        pData[1] = 0x08;
        pData[2] = 0x01;
        pData[3] = 0x01;
        if (RadioInfoData.RadioInfo_band < 3) {
            pData[4] = (byte) ((byte) RadioInfoData.RadioInfo_band + 1);
        } else {
            pData[4] = (byte) (RadioInfoData.RadioInfo_band - 3 + 0x10);
        }
        pData[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        pData[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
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
        pData[9] = 0;
        if (mCurMode == AppMode.TUNER) {
            sendCmdToCan(pData, pData.length);
        }

        byte[] tem = null;
        int temp = 0;
        int i = 0;
        byte[] ID3_candata = new byte[45];
        ID3_candata[0] = (byte) 0xCB;
        ID3_candata[1] = 0x42;
        ID3_candata[2] = 0x10;
        ID3_candata[3] = 0x01;
        String freq = Integer.toString(RadioInfoData.RadioInfo_Freq);
        if (RadioInfoData.RadioInfo_band < 3) // fm
        {
            if (freq.length() < 2) {
                return false;
            }

            freq = freq.substring(0, freq.length() - 2) + "."
                    + freq.substring(freq.length() - 2, freq.length()) + " MHz";
        }
        if (RadioInfoData.RadioInfo_band == 3)// am
        {
            freq = freq + " KHz";
        }

        try {
            tem = new byte[freq.getBytes("UTF-16LE").length];
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        try {
            tem = freq.getBytes("UTF-16LE");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        if (tem.length > 0x20) {
            temp = 0x20;
        } else {
            temp = tem.length;
        }
        for (i = 0; i < temp; i++) {
            ID3_candata[i + 4] = tem[i];
        }
        for (; (i + 4) < 0x23; i++) {
            ID3_candata[i + 4] = (byte) 0x0;
        }
        sendCmdToCan(ID3_candata, ID3_candata.length);


        return false;
    }

    private void SendMedioInfo() {

        byte[] MediaData = new byte[10];

        MediaData[0] = (byte) 0xC0;
        MediaData[1] = 0x08;
        MediaData[2] = 0x08;
        MediaData[3] = (byte) 0x11;
        MediaData[4] = (byte) (MediaInfo.mCurrentIndex & 0xff);
        MediaData[5] = (byte) (MediaInfo.mCurrentIndex >> 8 & 0xff);
        MediaData[6] = (byte) (MediaInfo.MediaInfo_TotalNum & 0xff);
        MediaData[7] = (byte) (MediaInfo.MediaInfo_TotalNum >> 8 & 0xff);
        MediaData[8] = (byte) (MediaInfo.MediaInfo_CurPos / 60);
        MediaData[9] = (byte) (MediaInfo.MediaInfo_CurPos % 60);
        if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
            sendCmdToCan(MediaData, MediaData.length);
        }

        if (MediaInfo.mUpdateType == 0) {
            byte[] ID3data = new byte[45];
            ID3data[0] = (byte) 0xCB;
            ID3data[1] = 0x42;
            ID3data[2] = 0x10;
            ID3data[3] = 0x01;
            if (MediaInfo.MediaInfo_mTitle.length() > 0) {
                try {
                    int len = MediaInfo.MediaInfo_mTitle.getBytes("UTF-16LE").length;
                    byte[] TitleArray = new byte[len];
                    if (TitleArray != null) {
                        TitleArray = MediaInfo.MediaInfo_mTitle
                                .getBytes("UTF-16LE");
                        if (TitleArray.length > 39) {
                            System.arraycopy(TitleArray, 0, ID3data, 4, 39);
                        } else {
                            System.arraycopy(TitleArray, 0, ID3data, 4,
                                    TitleArray.length);
                        }
                    }
                } catch (UnsupportedEncodingException e) {
                    // // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            } else {
                for (int j = 3; j < ID3data.length; j++) {
                    ID3data[j] = 0x00;
                }
            }
            if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
                sendCmdToCan(ID3data, ID3data.length);
            }
        }
    }

    @Override
    public void TimeChangCallBack() {
        byte[] pData = new byte[10];
        pData[0] = (byte) 0xC6;
        pData[1] = 0x08;
        pData[2] = 0x01;

        Calendar mCalendar = Calendar.getInstance();
        pData[3] = (byte) (mCalendar.get(Calendar.YEAR) - 2000);
        pData[4] = (byte) (mCalendar.get(Calendar.MONTH) + 1);
        pData[5] = (byte) (mCalendar.get(Calendar.DAY_OF_MONTH));

        ContentResolver cv = mServiceContext.getContentResolver();
        String strTimeFormat = Settings.System.getString(cv,
                Settings.System.TIME_12_24);

        if (strTimeFormat == null || strTimeFormat.equals("12")) {
            if (mCalendar.get(Calendar.HOUR) == 0x00) {
                pData[6] = (byte) (0x80 | 12);
            } else {
                pData[6] = (byte) (0x80 | mCalendar.get(Calendar.HOUR));
            }
        } else {
            pData[6] = (byte) mCalendar.get(Calendar.HOUR_OF_DAY);
        }
        pData[7] = (byte) mCalendar.get(Calendar.MINUTE); // // 0-23
        pData[8] = (byte) mCalendar.get(Calendar.SECOND);

        if (mCalendar.get(Calendar.AM_PM) == 0) {
            pData[9] |= 0x40;//白天
        } else {
            pData[9] |= 0xC0;//晚上
        }

        sendCmdToCan(pData, pData.length);
    }

    @Override
    public void BtInfo(int id) {
        switch (id) {
            case 0x01:// mic status
            case 0x02:// audio status
                break;
            case 0x04:// Call status
                sendCallStatus();
                break;
            case 0x03:// connect status

                break;
            case 0x05:// phone name

                break;
            case 0x06:// number and name

                break;
            default:
                break;
        }

    }

    public void sendCallStatus() {
        byte[] pData = new byte[10];

        pData[0] = (byte) 0xC0;
        pData[1] = 0x08;
        pData[2] = 0x05;
        pData[3] = 0x40;

        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
            mKiaData.isCalling = true;
            pData[4] = 2;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
            mKiaData.isCalling = true;
            pData[4] = 3;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
            if (mKiaData.isCalling) {
                mKiaData.isCalling = false;
                pData[4] = 4;
            } else {
                return;
            }
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
            mKiaData.isCalling = true;
            pData[4] = 1;
        }

        sendCmdToCan(pData, 4);
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
            ModeChangCallBack(mCurMode, "");// 通话结束刷新模式
        }
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        SendMedioInfo();
    }

    @Override
    public void eqBalanceInfoChang() {

    }

    @Override
    public int[][] getMainMenuItemData() {
        return mSorentoMenuItemData;
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        super.AccOffOnStatus(AccOn);
    }

    public void SendBluelinkData(int cmd, int param) {
        byte[] Data = {(byte) 0xC8, 0x02, (byte) cmd, (byte) param};
        sendCmdToCan(Data, Data.length);
    }

    public void SwitchAuxAudio(boolean bSwitchToAux) {
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
            if (bSwitchToAux) {
                if (null != mAudioManager) {
                    mAudioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
                }
                if (CanDataBaseDecorder.mCurMode != AppMode.AUX) {
                    //mICBManager.request(AppMode.AUX);//LBW
                }
                SendBluelinkData(0x03, 0x01);
            } else {
                if (mOldMode == AppMode.TUNER
                        || mOldMode == AppMode.BTA2DP
                        || mOldMode == AppMode.MUSIC
                        || mOldMode == AppMode.VIDEO) {
                    Intent intent = new Intent(ACTION_HCN_AUTOSOURCE_APPMODE);
                    intent.putExtra(EXTRA_APPMODE, mOldMode);
                    mServiceContext.sendBroadcast(intent);
                } else if (mOldMode == AppMode.ARM) {
                    if (null != mAudioManager) {
                        mAudioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
                    }
                    //mICBManager.request(AppMode.ARM);//LBW
                }
                SendBluelinkData(0x03, 0x00);
            }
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

    private void ReadAirInfo_rear(byte[] pData, int size) {
        air_obj_rear.airPower(Util.getData(pData[7], 7, 7));
        air_obj_rear.setRightTemp("REAR");
        air_obj_rear.setLeftTemp("REAR");

        if ((air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() > 0)
                && CanApp.air_show) {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
            mAirView_rear.Refresh();
        } else {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
        }
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_bluelink_n) {
            canActivity.switchFragment(KiaBluelinkFragment.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        } else if (imageID == R.drawable.can_eq) {
            canActivity.switchFragment(UIEQFragment.class.getName());
        }
    }

    private void ReadEra_GlonassInfo(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }
        item_ERA_GLONASS.setTitle("ERA_GLONASS state：");
        item_ERA_GLONASS.setValue((pData[2] & 0xFF) == 1 ?
                "TEST SOS" :
                "END");
        if (!myCarInfoList.contains(item_ERA_GLONASS)) {
            myCarInfoList.add(item_ERA_GLONASS);
        }

        mKiaData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mKiaData, pData[1]);
    }

    private void Read360Info(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (Util.getData(pData[2], 6, 7) == 0) {
            mKiaData.setStatus_360(0);
        } else {
            mKiaData.setStatus_360(1);
        }
        if (mKiaData.getStatus_360() == 0) {
            handle360Video(false);
        } else if (mKiaData.getStatus_360() == 1) {
            handle360Video(true);
        }
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ISettingItem item_C603 = new SettingItem();
    String[][] str_C603 = {
            {"ACC OFF","ACC Off + Door Open"},
            {"C6020300","C6020301"}
    };

    ISettingItem item_C604 = new SettingItem();
    String[][] str_C604 = {
            {getStr(R.string.camera_switch)},
            {"C6020401"}
    };

    ISettingItem item_C610 = new SettingItem();
    String[][] str_C610 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C6021000","C6021001"}
    };

    ISettingItem item_C611 = new SettingItem();
    String[][] str_C611 = {
            {getStr(R.string.OFF),getStr(R.string.ON)},
            {"C6021100","C6021101"}
    };

    private void InitSetting() {
        if (settingList == null) {
            settingList = new ArrayList<ISettingItem>();
            itemLanguage.setItemTitle(getStr(R.string.honda_language));
            itemLanguage.setItemDialogStr(Language);
        }

        item_C603.setItemTitle(getStr(R.string.str_headunit_power_mode));
        item_C603.setItemDialogStr(str_C603);
        item_C604.setItemTitle(getStr(R.string.raz_chAn_cam_rear));
        item_C604.setItemDialogStr(str_C604);
        item_C610.setItemTitle(getStr(R.string.str_recirculate_washer));
        item_C610.setItemDialogStr(str_C610);
        item_C611.setItemTitle(getStr(R.string.str_auto_dehumidify));
        item_C611.setItemDialogStr(str_C611);

        settingList.clear();
        settingList = addToSettingItem(settingList, itemLanguage);
        settingList = addToSettingItem(settingList, item_C603);
        settingList = addToSettingItem(settingList, item_C604);
        settingList = addToSettingItem(settingList, item_C610);
        settingList = addToSettingItem(settingList, item_C611);

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.honda_language))) {
            itemLanguage.setItemIndex(which);
            mKiaData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mKiaData, 0);
        }
    }

    private void resetKiaPo() {
        kia_po1 = 0;
        kia_po2 = 0;
        kia_po3 = 0;
        kia_po4 = 0;
        kia_po5 = 0;
        kia_po6 = 0;
        kia_po7 = 0;
        kia_po8 = 0;
        kia_po9 = 0;
        kia_poA = 0;
    }

    //全景信息
    private void read360State(byte[] pData, int size) {
        if (Util.getData(pData[2], 6, 7) == 0x00) {
            handle360Video(false);
            exit360HideViews();
            return;
        }
        if (Util.getData(pData[2], 6, 7) == 0x02 && mbackCarStatus == STOP) {
            handle360Video(true);
            show360FrontMode();
        }
        if (Util.getData(pData[2], 6, 7) == 0x01 && mbackCarStatus == STOP) {
            handle360Video(true);
            show360RearMode();
        }

        switch (Util.getData(pData[2], 0, 3)) {
            case 0x00:
                //前面退出全景
                break;
            case 0x05:
                resetKiaPo();
                kia_po1 = 1;
                break;
            case 0x06:
                resetKiaPo();
                kia_po2 = 1;
                break;
            case 0x07:
                resetKiaPo();
                kia_po3 = 1;
                break;
            case 0x08:
                resetKiaPo();
                kia_po4 = 1;
                break;
//            case 0x05:
//                resetKiaPo();
//                kia_po5 = 1;
//                break;
            case 0x01:
                resetKiaPo();
                kia_po6 = 1;
                break;
            case 0x02:
                resetKiaPo();
                kia_po7 = 1;
                break;
            case 0x03:
                resetKiaPo();
                kia_po8 = 1;
                break;
            case 0x04:
                resetKiaPo();
                kia_po9 = 1;
                break;
//            case 0x0A:
//                resetKiaPo();
//                kia_poA = 1;
//                break;
        }
        mRadarVedioView.RefreshWithoutTimeout();

    }

    //全景-前向模式
    private void show360FrontMode() {
        mRadarVedioView.getLayout().findViewById(R.id.kia_po1).setVisibility(View.VISIBLE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po2).setVisibility(View.VISIBLE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po3).setVisibility(View.VISIBLE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po4).setVisibility(View.VISIBLE);
        //    mRadarVedioView.getLayout().findViewById(R.id.kia_po5).setVisibility(View.VISIBLE);
    }

    private void show360RearMode() {
        mRadarVedioView.getLayout().findViewById(R.id.kia_po6).setVisibility(View.VISIBLE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po7).setVisibility(View.VISIBLE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po8).setVisibility(View.VISIBLE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po9).setVisibility(View.VISIBLE);
        //    mRadarVedioView.getLayout().findViewById(R.id.kia_poA).setVisibility(View.VISIBLE);
    }

    private void exit360HideViews() {
        mRadarVedioView.getLayout().findViewById(R.id.kia_po1).setVisibility(View.GONE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po2).setVisibility(View.GONE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po3).setVisibility(View.GONE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po4).setVisibility(View.GONE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po6).setVisibility(View.GONE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po7).setVisibility(View.GONE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po8).setVisibility(View.GONE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_po9).setVisibility(View.GONE);
        mRadarVedioView.getLayout().findViewById(R.id.kia_poA).setVisibility(View.GONE);
    }

    //泊车设置信息
    private void readParkSetting(byte[] pData, int size) {
        kia_set1 = Util.getData(pData[3], 7);
        kia_set2 = Util.getData(pData[3], 6);
        if (Util.getData(pData[3], 0, 1) == 0x00) {
            kia_3f_1 = 1;
            kia_3f_2 = 0;
            kia_3f_3 = 0;
            kia_3f_4 = 0;
        } else if (Util.getData(pData[3], 0, 1) == 0x01) {
            kia_3f_1 = 0;
            kia_3f_2 = 1;
            kia_3f_3 = 0;
            kia_3f_4 = 0;
        } else if (Util.getData(pData[3], 0, 1) == 0x02) {
            kia_3f_1 = 0;
            kia_3f_2 = 0;
            kia_3f_3 = 1;
            kia_3f_4 = 0;
        } else if (Util.getData(pData[3], 0, 1) == 0x03) {
            kia_3f_1 = 0;
            kia_3f_2 = 0;
            kia_3f_3 = 0;
            kia_3f_4 = 1;
        }

        if (Util.getData(pData[3], 3, 4) == 0x00) {
            kia_3r_1 = 1;
            kia_3r_2 = 0;
            kia_3r_3 = 0;
            kia_3r_4 = 0;
        } else if (Util.getData(pData[4], 3, 4) == 0x01) {
            kia_3r_1 = 0;
            kia_3r_2 = 1;
            kia_3r_3 = 0;
            kia_3r_4 = 0;
        } else if (Util.getData(pData[4], 3, 4) == 0x02) {
            kia_3r_1 = 0;
            kia_3r_2 = 0;
            kia_3r_3 = 1;
            kia_3r_4 = 0;
        } else if (Util.getData(pData[4], 3, 4) == 0x03) {
            kia_3r_1 = 0;
            kia_3r_2 = 0;
            kia_3r_3 = 0;
            kia_3r_4 = 1;
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshWithoutTimeout();
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            //发送全景指令
            case R.id.kia_po1:
                sendStringCmd("84020105");
                break;
            case R.id.kia_po2:
                sendStringCmd("84020106");
                break;
            case R.id.kia_po3:
                sendStringCmd("84020107");
                break;
            case R.id.kia_po4:
                sendStringCmd("84020108");
                break;
            case R.id.kia_po5:
                //GONE
                break;
            case R.id.kia_po6:
                sendStringCmd("84020101");
                break;
            case R.id.kia_po7:
                sendStringCmd("84020102");
                break;
            case R.id.kia_po8:
                sendStringCmd("84020103");
                break;
            case R.id.kia_po9:
                sendStringCmd("84020104");
                break;
            case R.id.kia_poA:
                //GONE
                break;
        }
    }

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            //0x85
            byte[] cmd = new byte[4];
            switch (v.getId()) {
                case R.id.camera_change://右视的切影像
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    break;
                //页面切换
                case R.id.kia_po_setting://切入page2，隐藏page1与自身
                    layout_page2.setVisibility(View.VISIBLE);
                    layout_page1.setVisibility(View.GONE);
                    poSetting.setVisibility(View.GONE);
                    break;
                case R.id.kia_page2_back://返回page1，显示setting
                    layout_page2.setVisibility(View.GONE);
                    layout_page1.setVisibility(View.VISIBLE);
                    poSetting.setVisibility(View.VISIBLE);
                    break;
                case R.id.kia_set3://切入page3f  前方初始视图模式
                    layout_page3f.setVisibility(View.VISIBLE);
                    layout_page2.setVisibility(View.GONE);
                    break;
                case R.id.kia_set4://切入page3r  kia_rear_view_mode
                    layout_page3r.setVisibility(View.VISIBLE);
                    layout_page2.setVisibility(View.GONE);
                    break;
                case R.id.kia_page3f_back://返回page2
                    layout_page3f.setVisibility(View.GONE);
                    layout_page2.setVisibility(View.VISIBLE);
                    break;
                case R.id.kia_page3r_back://返回page2
                    layout_page3r.setVisibility(View.GONE);
                    layout_page2.setVisibility(View.VISIBLE);
                    break;
                //发送全景指令
                case R.id.kia_po1:
                    sendStringCmd("84020105");
                    break;
                case R.id.kia_po2:
                    sendStringCmd("84020106");
                    break;
                case R.id.kia_po3:
                    sendStringCmd("84020107");
                    break;
                case R.id.kia_po4:
                    sendStringCmd("84020108");
                    break;
                case R.id.kia_po5:
                    //GONE
                    break;
                case R.id.kia_po6:
                    sendStringCmd("84020101");
                    break;
                case R.id.kia_po7:
                    sendStringCmd("84020102");
                    break;
                case R.id.kia_po8:
                    sendStringCmd("84020103");
                    break;
                case R.id.kia_po9:
                    sendStringCmd("84020104");
                    break;
                case R.id.kia_poA:
                    //GONE
                    break;
                case R.id.kia_set1:
                    cmd[0] = (byte) 0x84;
                    cmd[1] = 0x02;
                    cmd[2] = 0x02;
                    if (kia_set1 == 0) {
                        cmd[3] = (byte) (1);
                    } else {
                        cmd[3] = (byte) (0);
                    }
                    sendCmdToCan(cmd, cmd.length);
                    break;
                case R.id.kia_set2:
                    cmd[0] = (byte) 0x84;
                    cmd[1] = 0x02;
                    cmd[2] = 0x03;
                    if (kia_set2 == 0) {
                        cmd[3] = (byte) (1);
                    } else {
                        cmd[3] = (byte) (0);
                    }
                    sendCmdToCan(cmd, cmd.length);
                    break;
                case R.id.kia_3f_1:
                    sendStringCmd("84020400");
                    break;
                case R.id.kia_3f_2:
                    sendStringCmd("84020401");
                    break;
                case R.id.kia_3f_3:
                    sendStringCmd("84020402");
                    break;
                case R.id.kia_3f_4:
                    sendStringCmd("84020403");
                    break;
                case R.id.kia_3r_1:
                    sendStringCmd("84020500");
                    break;
                case R.id.kia_3r_2:
                    sendStringCmd("84020501");
                    break;
                case R.id.kia_3r_3:
                    sendStringCmd("84020502");
                    break;
                case R.id.kia_3r_4:
                    sendStringCmd("84020503");
                    break;
                default:
                    break;
            }
            myHandler.removeMessages(DISMISS_ICON);
            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
            cmd = null;
        }
    }

    @Override
    public void beforeBack() {
        // TODO Auto-generated method stub
        super.beforeBack();
        if (mFrontRadarView.getShow()) {
            mFrontRadarView.HideMsg();
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.HideMsg();
        }
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }


}
