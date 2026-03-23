package com.hcn.autocan.oudi.zotye;

import android.content.Context;
import android.os.Message;
import android.provider.Settings;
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
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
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
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem; 
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;

public class OD_ZotyeDecoder extends CanDataBaseDecorder{

    private CanBaseData mCanbusData;

    protected CanAirWindowDisp mAirView;
    private IAir air_obj;
    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            };

    int[] VISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_wind_up,
            R.id.air_set_wind_mode,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_rear_switch,
            R.id.air_set_ion,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            };


    private boolean hasDrivingRadar = false;

    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList=new ArrayList<ITpms>();

    int[][] menuAll = {
            { R.drawable.can_setting, R.string.main_canset},
            { R.drawable.can_tpms, R.string.TPMS},
            { R.drawable.can_air, R.string.main_carAir },
            { R.drawable.can_panorama, R.string.raz_chAn_cam },
    };

    int[][] menuT700Port = {
            { R.drawable.can_setting, R.string.main_canset },
            { R.drawable.can_tpms, R.string.TPMS },
            { R.drawable.can_air, R.string.main_carAir },
            { R.drawable.can_info, R.string.main_pm25 },
            { R.drawable.can_panorama, R.string.raz_chAn_cam },
    };
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    public OD_ZotyeDecoder(Context mContext) {
        super(mContext); 
        // TODO Auto-generated constructor stub
        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,this);
        mRadarVedioView.SetRadarDisplay(0, true);

        mDoorView = new CanDoorWindow(R.layout.door_layout);
        
        initTpmsView(mContext);
        
        mCanbusData = getCanbusData();

        mRadarOnClick = new  ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent  event) {
                switch(event.getAction())
                {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl=null;
                        ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE );
                        imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);

                        Button btn_temp;
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setText(R.string.front_camera);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setText(R.string.rear_camera);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setText(R.string.left_camera);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setText(R.string.right_camera);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setText(R.string.enter_fullscreen);
                        btn_temp.setVisibility(View.GONE);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setText(R.string.exit_fullscreen);
                        btn_temp.setVisibility(View.GONE);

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
        initSetting();
    }


    //原车设定
    ArrayList<IMenuItem> allMenu=new ArrayList<IMenuItem>();

    IMenuItem menuSetting_0x41 = new MenuItem();
    ArrayList<ISettingItem> settingList_0x41 = new ArrayList<ISettingItem>();

    ISettingItem item_0x92 = new SettingItem();
    ISettingItem item_0x93 = new SettingItem();
    ISettingItem item_0x94 = new SettingItem();
    ISettingItem item_0x95 = new SettingItem();
    ISettingItem item_0x96 = new SettingItem();
    ISettingItem item_0x97 = new SettingItem();
    ISettingItem item_0x98 = new SettingItem();
    ISettingItem item_0x99 = new SettingItem();
    ISettingItem item_0x9A = new SettingItem();
    ISettingItem item_0x9B = new SettingItem();

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
    private void initSetting() {
        //温度单位设置
        String str_0x92[][] = { { getStr(R.string.hw_ford_temp_c), getStr(R.string.hw_ford_temp_f) },
                { "C6029200", "C6029201" }
        };
        item_0x92.setItemTitle(getStr(R.string.zotyeTempretureUnit));
        item_0x92.setItemDialogStr(str_0x92);

        //座椅礼让开关
        String str_0x93[][] = {  { getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON) },
                { "C6029300", "C6029301" }
        };
        item_0x93.setItemTitle(getStr(R.string.zotyeSeatSwitch));
        item_0x93.setItemDialogStr(str_0x93);

        //氛围灯开关
        String str_0x94[][] = { { getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON) },
                { "C6029400", "C6029401" }
        };
        item_0x94.setItemTitle(getStr(R.string.zotyeEnvLightSwitch));
        item_0x94.setItemDialogStr(str_0x94);

        //氛围灯亮度等级
        String str_0x95[][] = {  {"1","2","3","4","5","6","7"}
            , {"C6029501","C6029502", "C6029503","C6029504", "C6029505","C6029506", "C6029507"}
        };
        item_0x95.setItemTitle(getStr(R.string.zotyeEnvLightBrightness));
        item_0x95.setItemDialogStr(str_0x95);

        //伴我回家灯
        String[][] strAccomHome = { { "OFF","20s","30s","40s","50s","60s","70s","80s","90s",
                "100s","110s","120s","130s","140s","150s","240s"},
                { "C6029600","C6029601", "C6029602","C6029603", "C6029604","C6029605", "C6029606",
                   "C6029607", "C6029608","C6029609", "C602960A","C602960B", "C602960C","C602960D",
                   "C602960E","C602960F"}
        };
        item_0x96.setItemDialogStr(strAccomHome);
        item_0x96.setItemTitle(getStr(R.string.rs_hm_follow_home_time));

        //氛围灯控制方式
        String str_0x97[][] = {  { getStr(R.string.HDF1_OFF),
                getStr(R.string.jac_backlight_control),
                getStr(R.string.jac_force) },
                { "C6029700", "C6029701" , "C6029702" }
        };
        item_0x97.setItemTitle(getStr(R.string.jac_atmos_lamp_control));
        item_0x97.setItemDialogStr(str_0x97);

        //氛围灯静态设置
        String str_0x98[][] = {  { getStr(R.string.jac_static_sigle_color),
                getStr(R.string.jac_breath_sigle_color),
                getStr(R.string.jac_breath_discolor),
                getStr(R.string.breath_all_color) },
                { "C6029800", "C6029801","C6029802", "C6029803" }
        };
        item_0x98.setItemTitle(getStr(R.string.jac_atmos_lamp_static_setting));
        item_0x98.setItemDialogStr(str_0x98);

        //氛围灯静态采样色
        Object obj0x99[][] = { { R.string.space }, { "C60299" } };
        item_0x99.setItemDialogObject(obj0x99);
        item_0x99.setItemTitle(getStr(R.string.atmos_lamp_static_sample_color));
        item_0x99.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
        item_0x99.setItemIndexMax(255);
        item_0x99.setItemIndexMin(0);
        item_0x99.setItemIndexSetup(1);

        //氛围灯动态设设置
        String str_0x9A[][] = {  { getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON) },
                { "C6029A00", "C6029A01" }
        };
        item_0x9A.setItemTitle(getStr(R.string.jac_atmos_lamp_trend_setting));
        item_0x9A.setItemDialogStr(str_0x9A);

        //氛围灯动态速度
        String str_0x9B[][] = {  {"0", "1", "2", "3", "4", "5", "6", "7", },
                { "C6029B00", "C6029B01", "C6029B02","C6029B03", "C6029B04",
                        "C6029B05", "C6029B06", "C6029B07" }
        };
        item_0x9B.setItemTitle(getStr(R.string.jac_atmos_lamp_trend_speed));
        item_0x9B.setItemDialogStr(str_0x9B);

        settingList_0x41.clear();
        settingList_0x41 = addToSettingItem(settingList_0x41, item_0x92);
        settingList_0x41 = addToSettingItem(settingList_0x41, item_0x93);
        settingList_0x41 = addToSettingItem(settingList_0x41, item_0x94);
        settingList_0x41 = addToSettingItem(settingList_0x41, item_0x95);
        settingList_0x41 = addToSettingItem(settingList_0x41, item_0x96);

        settingList_0x41 = addToSettingItem(settingList_0x41, item_0x97);
        settingList_0x41 = addToSettingItem(settingList_0x41, item_0x98);
        settingList_0x41 = addToSettingItem(settingList_0x41, item_0x99);
        settingList_0x41 = addToSettingItem(settingList_0x41, item_0x9A);
        settingList_0x41 = addToSettingItem(settingList_0x41, item_0x9B);

        menuSetting_0x41.setMenuTitle(getStr(R.string.original_vehicle_setting));
        menuSetting_0x41.setSettingItem(settingList_0x41);

        allMenu = addToMenu(allMenu, menuSetting_0x41);
    }


    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);

        if (iSettingItem.getItemTitle().equals(getStr(R.string.zotyeTempretureUnit))) {
            item_0x92.setItemIndex(which);
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        }
    }
    
    public void sendStringCmd(String str){
        byte [] cmdArr=null;
        cmdArr=ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr,cmdArr.length);
        cmdArr=null;
    }
    
    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
    }


    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null){
            return;
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_info){
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        } else if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if(imageID == R.drawable.can_tpms){
            canActivity.switchFragment(TpmsFragment.class.getName());
        }  else if(imageID == R.drawable.can_panorama) {
            sendStringCmd("830105");
            handle360Video(true);
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if(mCanbusData == null) {
            mCanbusData = new CanBaseData() {};
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_ZOTYE_T700){
            return menuT700Port;
        }
        return menuAll;
    }
    
    public ArrayList<ITpms> getTpms() {
             return tpmsList;
    }
    
    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch(pData[0]&0xFF){
            case 0x20:
                if(pData[3] == 0x00){
                    handleSWCRelease(mCurrentSWCKeyCode);
                    prekeycode = 0x00;
                }else{
                    handleSWCPress(pData[2]&0xFF);
                }
                break;
            case 0x21:
                readAirInfo(pData, size);
                break;
            case 0x22:
                readRearRadar(pData, size);
                break;
            case 0x23:
                readFrontRadar(pData, size);
                break;
            case 0x24:
                readBasicInfo(pData, size);
                break;
            case 0x27:
                readEnvTemp(pData, size);
                break;
            case 0x29:
                readAngleInfo(pData[3], pData[2]);
                break;
            case 0x30:
                updateVersionInfo(mCanbusData,pData,size);
                break;
            case 0x38:
                readTpmsInfo0x38(pData, size);
                break;
            case 0x39:
                readTpmsWarn(pData, size);
                break;
            case 0x40:
                readTPMSInfo0x40(pData, size);
                break;
            case 0x41:
                readCarSetting(pData, size);
                break;
            case 0x42:
                readPM25(pData);
                break;
        }
        return false;
    }

    private int prekeycode = 0x00;
    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub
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
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
                    || BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                    || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                else{
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                }
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x0C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x0E://MENU(HOME)
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x0F:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x10:
                if(BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                    || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING){
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                }else{
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x12:
                Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
                break;
            case 0x13:
                Util.goToFragment(mServiceContext, CarInfoUIFragment.class.getName());
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            default:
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
        // TODO Auto-generated method stub
        mSWCKeyIntervalTime = System.currentTimeMillis();
        super.handleSWCLongPress();
    }

    public synchronized void  sendSrcCmdByCharSet(byte [] srcCmd,String cmd,int offset,String charSet) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            try {
                tem = new byte[cmd.getBytes(charSet).length];
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes(charSet);
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            if (tem.length > srcCmd.length - offset)
                temp = srcCmd.length - offset;
            else
                temp = tem.length;

            for (i = 0; i < temp; i++) {
                srcCmd[i + offset] = tem[i];

            }
            sendCmdToCan(srcCmd, srcCmd.length);
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
            int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum,
            String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        String textCode = "GB2312";
        if(mTitle!=null) {
            if(mTitle.length()>10) {
                mTitle=mTitle.substring(0, 9);
            }
        }
        int length_title=0;
        try {
            length_title= mTitle.getBytes(textCode).length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        byte []  title_arr=new byte[length_title+3];
        for(int index=0;index<title_arr.length;index++)
        {
            title_arr[index]=(byte) 0x00;
        }
        title_arr[0] = (byte) 0x70;
        title_arr[1] =(byte) (length_title+1);
        title_arr[2]=0x02;
        sendSrcCmdByCharSet(title_arr,mTitle,3,textCode);
        //
        int len_alblum=0;
        if(mAlbum!=null) {
            if(mAlbum.length()>10) {
                mAlbum=mAlbum.substring(0, 9);
            }
        }
        try {
            len_alblum= mAlbum.getBytes(textCode).length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        byte []  mAlbumArr=new byte[len_alblum+3];
        for(int index=0;index<mAlbumArr.length;index++)
        {
            mAlbumArr[index]=(byte) 0x00;
        }
        mAlbumArr[0] = (byte) 0x71;
        mAlbumArr[1] = (byte) (len_alblum+1);
        mAlbumArr[2]=0x02;
        sendSrcCmdByCharSet(mAlbumArr,mAlbum,3,textCode);
        //
        int len_atist=0;
        if(mArtist!=null) {
            if(mArtist.length()>10) {
                mArtist=mArtist.substring(0, 9);
            }
        }
        try {
            len_atist= mArtist.getBytes(textCode).length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        byte []  mArtistArr=new byte[len_atist+3];
        for(int index=0;index<mArtistArr.length;index++)
        {
            mArtistArr[index]=(byte) 0x00;
        }
        mArtistArr[0] = (byte) 0x72;
        mArtistArr[1] = (byte) ( len_atist+1);
        mArtistArr[2]=0x02;
//        sendSrcCmdByCharSet(mArtistArr,mArtist,3,textCode);

    }

    @Override
    public boolean RadioInfo() {
        byte[] radioArr = new byte[10];
        radioArr[0] = (byte) 0xC0;
        radioArr[1] = 0x08;
        radioArr[2] = 0x01;
        radioArr[3] = 0x01;
        if(RadioInfoData.RadioInfo_band < 3) {
            radioArr[4] = (byte) (RadioInfoData.RadioInfo_band+1);
            radioArr[6] = (byte) (((RadioInfoData.RadioInfo_Freq/100) >> 8) & 0xFF);
            radioArr[5] = (byte) ((RadioInfoData.RadioInfo_Freq/100) & 0xFF);
        }else if(RadioInfoData.RadioInfo_band == 3) {
            radioArr[4] = 0x11;
            radioArr[6] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8) & 0xFF);
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xFF);
        }else if(RadioInfoData.RadioInfo_band == 4) {
            radioArr[4] = 0x12;
            radioArr[6] = (byte) ((RadioInfoData.RadioInfo_Freq >> 8) & 0xFF);
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xFF);
        }
        if (RadioInfoData.RadioInfo_FreqNum == 0) {
            radioArr[7] = (byte) 0;
        } else if (RadioInfoData.RadioInfo_FreqNum % 12 == 0) {
            radioArr[7] = (byte) 12;
        }else {
            radioArr[7] = (byte) (RadioInfoData.RadioInfo_FreqNum % 12) ;
        }
        radioArr[7] = 0x00;
        radioArr[8] = 0x00;
        sendCmdToCan(radioArr,radioArr.length);
        return false;
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        int btStatus = 0;
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
            btStatus = 0x03;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
            btStatus = 0x02;

            if(mInCallThread == null) {
                isInCall = true;
                mInCallThread = new InCallTimeThread();
                mInCallThread.start();
            }

        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
            btStatus = 0x01;
        }
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
            isInCall = false;
            sendStringCmd("C50100");
        }
        String btNum = "" + BTinfo.mBTCALLNumber;
        if (btNum.length() == 0)
            return;

        btNum = btNum.replace(" ", "");

        int len_atist = 0;
        if (BTinfo.mBTCALLNumber != null) {
            if (BTinfo.mBTCALLNumber.length() > 20) {
                BTinfo.mBTCALLNumber = BTinfo.mBTCALLNumber.substring(0, 19) + "...";
            }
        }
        try {
            len_atist = BTinfo.mBTCALLNumber.getBytes("ISO-8859-1").length;

        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        byte[] mPhoneNumArr = new byte[len_atist + 4];
        for (int index = 0; index < mPhoneNumArr.length; index++) {
            mPhoneNumArr[index] = (byte) 0x00;
        }
        mPhoneNumArr[0] = (byte) 0xC5;
        mPhoneNumArr[1] = (byte) (len_atist + 2);
        mPhoneNumArr[2] = (byte)btStatus;  //bt Status
        mPhoneNumArr[3] = 0x01;
        sendSrcCmdByCharSet(mPhoneNumArr, BTinfo.mBTCALLNumber, 4, "ISO-8859-1");
        mPhoneNumArr = null;
    }

    byte[] data = new byte[6];
    Thread mInCallThread = null;
    long mInCallTime = 0;
    boolean isInCall = false;
    private class InCallTimeThread extends Thread{
        @Override
        public void run() {
            // TODO Auto-generated method stub
            super.run();
            while(isInCall){
//                byte[] data = new byte[6];        //在此处初始化，isInCall=false时下面会报错
                data[0] = (byte) 0xC3;
                data[1] = (byte) 0x04;
                data[2] = (byte) (mInCallTime% 60);
                data[3] = (byte) ((mInCallTime/60) %60);
                data[4] = (byte) ((mInCallTime/3600) % 24);
                data[5] = (byte) ((mInCallTime/(3600*24)) % 24);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                sendCmdToCan(data, data.length);
                mInCallTime ++;
            }
            //结束后要置0
            data[0] = (byte) 0xC3;
            data[1] = (byte) 0x04;
            data[2] = (byte) (mInCallTime% 60);
            data[3] = (byte) ((mInCallTime/60) %60);
            data[4] = (byte) ((mInCallTime/3600) % 24);
            data[5] = (byte) ((mInCallTime/(3600*24)) % 24);
            sendCmdToCan(data, data.length);
            mInCallTime = 0;
            mInCallThread = null;
        }
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub

    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    public IAir getAirBean() {
        if(air_obj==null) {
             air_obj=new AIR();
        }
        return air_obj;
    }

    public CanAirWindowDisp getAirWindow() {
        if(mAirView==null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all,air_obj);
        }
        return  mAirView;
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[8];
        cmdByte[0] = (byte) 0xC7;
        cmdByte[1] = (byte) 0x06;
        cmdByte[2] = (byte) 0x00;
        cmdByte[3] = (byte) 0x00;
        cmdByte[4] = (byte) 0x00;
        cmdByte[5] = (byte) 0x00;
        cmdByte[6] = (byte) 0x00;
        cmdByte[7] = (byte) 0x00;

        switch (v.getId()) {
        case R.id.air_set_air_off_on:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[2] = (byte)128;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
                cmdByte[2] = 0x00;
            }
            break;
        case R.id.air_set_wind_mode:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[2] = (byte)64;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
                cmdByte[2] = 0x00;
            }
            break;
        case R.id.air_set_auto:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[2] = (byte)32;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
                cmdByte[2] = 0x00;
            }
            break;
        case R.id.air_set_fornt_heat:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[2] = (byte)16;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
                cmdByte[2] = 0x00;
            }
            break;
        case R.id.air_set_cycle_btn:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                if(air_obj.getCycleMode() == 1){//current in
                    cmdByte[2] = (byte)8;
                }else{
                    cmdByte[2] = (byte)4;
                }
            } else if (event.getAction() == MotionEvent.ACTION_UP) {

            }
            break;
        case R.id.air_set_ac:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[2] = (byte)2;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_ac_max:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[2] = (byte)1;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_dual:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[3] = (byte)8;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_back_heat:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[3] = (byte)4;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_fan_add:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[3] = (byte)2;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_fan_dec:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[3] = (byte)1;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_wind_palle:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[4] = (byte)32;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_wind_pall_down:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[4] = (byte)64;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_wind_down:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[4] = (byte)96;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_wind_up_down:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[4] = (byte)128;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_wind_up:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[4] = (byte)160;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_left_t_add:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[5] = (byte)2;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_left_t_dec:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[5] = (byte)1;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_right_t_add:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[6] = (byte)2;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_right_t_dec:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[6] = (byte)1;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_left_heat:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[7] = (byte)1;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_right_heat:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[7] = (byte)2;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_rear_switch:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[7] = (byte)4;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_ion:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[7] = (byte)8;//Bit4
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_left_chair_wind:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[7] = (byte)64;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        case R.id.air_set_right_chair_wind:
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                cmdByte[7] = (byte)32;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
            }
            break;
        default:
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
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        sendTimeInfo();
    }

    Time time = null;
    private void sendTimeInfo() {
        time = new Time();
        time.setToNow();
        byte[] srcCmd = new byte[8];
        srcCmd[0] = (byte) 0x82;
        srcCmd[1] = (byte) 0x06;
        srcCmd[2] = (byte) (time.year - 2000);
        srcCmd[3] = (byte) (time.month + 1);
        srcCmd[4] = (byte) time.monthDay;
        srcCmd[5] = (byte) time.hour;
        srcCmd[6] = (byte) time.minute;
//        srcCmd[7] = (byte) time.second;
        if(time.second % 59 == 0) {
            sendCmdToCan(srcCmd, srcCmd.length);
        }
        time = null;
    }

  /**====================================================**/

    private void readAirInfo(byte[] pData, int size){
        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 5) == 0) {
            air_obj.cycleMode(2);//out
        } else if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);//in
        }
        air_obj.autoMode(Util.getData(pData[2],4));
//        air_obj.BigAuto(Util.getData(pData[2], 4));
//        air_obj.SmallAuto(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2], 2));

        air_obj.maxFront(Util.getData(pData[2], 1));
        air_obj.rearDisFog(Util.getData(pData[2], 0));
        air_obj.frontDisFog(Util.getData(pData[6], 7));
        air_obj.rear(Util.getData(pData[6], 6));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 7), Util.getData(pData[3], 6), Util.getData(pData[3], 5) ));
        air_obj.setHeat(Util.getData(pData[3], 4, 4));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        air_obj.setHeat(Util.getData(pData[3], 4));
        //欧迪协议没有用bit7标识等级还是数值
//        if(Util.getData(pData[4], 7) == 0 && !Util.isPort()) {
//            air_obj.setLeftTemp(Util.getData(pData[4], 0, 6) + "");
//        }else
        {
            if(Util.getData(pData[4], 0, 6) == 0)
                air_obj.setLeftTemp("LO");
            else if(Util.getData(pData[4], 0, 6) == 0x1F)
                air_obj.setLeftTemp("HI");
            else
                air_obj.setLeftTemp( (17.5f +(Util.getData(pData[4], 0, 6)*0.5f ) )+ "℃"  );
        }
//        if(Util.getData(pData[5], 7) == 0 && !Util.isPort()) {
//            air_obj.setRightTemp(Util.getData(pData[5], 0, 6) + "");
//        }else
        {
            if(Util.getData(pData[5], 0, 6) == 0)
                air_obj.setRightTemp("LO");
            else if(Util.getData(pData[5], 0, 6) == 0x1F)
                air_obj.setRightTemp("HI");
            else
                air_obj.setRightTemp( (17.5f +(Util.getData(pData[5], 0, 6)*0.5f ) )+ "℃"  );
        }

        if(Util.getData(pData[6], 5) == 1)
            air_obj.cycleMode(3);
        // 按欧迪协议两处都有Ion指示和后视镜加热
//        air_obj.setIon(Util.getData(pData[2], 4));
//        air_obj.rear(Util.getData(pData[2], 3));
        air_obj.setIon(Util.getData(pData[6], 4));
        air_obj.rear(Util.getData(pData[6], 2));

        if (1 == Util.getData(pData[6], 3)) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }

        if(pData[1] >= 6) {//length  欧迪众泰T500为5
            air_obj.leftChairHeat(Util.getData(pData[7], 4, 7));
            air_obj.rightChairHeat(Util.getData(pData[7], 0, 3));
        }

        if(pData[1] >= 7){
            air_obj.leftChairWind(Util.getData(pData[8],4,7));
            air_obj.rightChairWind(Util.getData(pData[8],0,3));
        }

        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show ) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private int dealWindMode(int upwind, int parwind, int downwind) {
        
        switch (upwind*100 + parwind*10 + downwind) {
        case 0:
            return 0;
        case 1:
            return MyContants.WM_DOWN;
        case 10:
            return MyContants.WM_PARALLEL;
        case 11:
            return MyContants.WM_PARALLEL_DOWN;
        case 100:
            return MyContants.WM_UP;
        case 101:
            return MyContants.WM_UP_DOWN;
        case 110:
            return MyContants.WM_UP_PARALLEL;
        case 111:
            return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return 0;
    }
    
    private void readRearRadar(byte[] pData, int size){
        mRadarVedioView.mRearLeft = getRadarData(pData[2]&0xFF);
        mRadarVedioView.mRearMidLeft = getRadarData(pData[3]&0xFF);
        mRadarVedioView.mRearMidRight = getRadarData(pData[4]&0xFF);
        mRadarVedioView.mRearRight = getRadarData(pData[5]&0xFF);
        if (mbackCarStatus == START) {
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshWithoutTimeout();
              }
        }
    }
    
    private void readFrontRadar(byte[] pData, int size){
        mRadarVedioView.mFrontLeft = getRadarData(pData[2]&0xFF);
        mRadarVedioView.mFrontMidLeft = getRadarData(pData[3]&0xFF);
        mRadarVedioView.mFrontMidRight = getRadarData(pData[4]&0xFF);
        mRadarVedioView.mFrontRight = getRadarData(pData[5]&0xFF);
        if (mbackCarStatus == START) {
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshWithoutTimeout();
              }
        }
    }
    
    private int getRadarData( int data){
        int result = 8;
        switch(data){
            case 1:
                result = 7;
                break;
            case 2:
                result = 5;
                break;
            case 3:
                result = 3;
                break;
            case 4:
                result = 1;
                break;
            default:
                    break;
        }
        return result;
    }
    
    private int[] doorInfos = null;
    private void readBasicInfo(byte[] pData, int size){
        int[] doorValues = new int[6];
        mDoorView.mFrontLeft = doorValues[0] = Util.getData(pData[2], 6);
        mDoorView.mFrontRight = doorValues[1] = Util.getData(pData[2], 7);
        mDoorView.mRearLeft = doorValues[2] =  Util.getData(pData[2], 4);
        mDoorView.mRearRight = doorValues[3] = Util.getData(pData[2], 5);
        mDoorView.mRear = doorValues[4] =Util.getData(pData[2], 3);
        mDoorView.mFront = doorValues[5] =Util.getData(pData[2], 2);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (!Arrays.equals(doorValues, doorInfos)) {
            if (nIsHasOneOpen == 0){ //|| Util.getData(pData[2], 0) == 0) {
                mDoorView.HideMsg();
            } else {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        doorInfos = doorValues;
    }

    private void readEnvTemp(byte[] pData, int size){
        if(pData[2] == 0x00)
            mCanbusData.outdoortemp = (-35 +(pData[3]*0.5f) )+"℃";
        else
            mCanbusData.outdoortemp = (-35 +(pData[3]*0.5f) ) +"℉";
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, 0);
    }
    
    /**
     * 0到54 范围 -1 右    
     * 1 左 右视不显示轨迹
     *
     */
    private void readAngleInfo(byte dataH, byte dataL) {
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(dataH, dataL);
        if (dataH < 0) {
            direction = 1;
            eps = (eps - 32768)/162;
        } else {
            direction = -1;
            eps = (32768 - eps) / 162;
        }
        if(eps > 54)
            eps = 54;
        // Log.i(TAG, "esp "+eps);
        // Log.i(TAG, "direction "+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }
    
    private void initTpmsView(Context mContext){
        front_left_tpms=new TPMS(mContext);
        front_right_tpms=new TPMS(mContext);
        rear_left_tpms=new TPMS(mContext);
        rear_right_tpms=new TPMS(mContext);
        bk_tpms=new TPMS(mContext);
        
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
        
        tpmsList.add(front_left_tpms);
        tpmsList.add(front_right_tpms);
        tpmsList.add(rear_left_tpms);
        tpmsList.add(rear_right_tpms);
        tpmsList.add(bk_tpms);
    }
    
    private void readTpmsInfo0x38(byte[] pData, int size){
        if((pData[6]&0xFF) == 0xFF)
            front_left_tpms.setPressureStr( "--" );
        else
            front_left_tpms.setPressureStr( String.format("%.1f", (1.373f * (pData[6]&0xFF))) + "KPa");
        front_left_tpms.setTempStr( ((pData[2]&0xFF) -40) + "℃");
//        front_left_tpms.setTyrePressMsg("");
//        front_left_tpms.setTyreTempMsg("");
        //
        if((pData[7]&0xFF) == 0xFF)
            front_right_tpms.setPressureStr( "--" );
        else
            front_right_tpms.setPressureStr( String.format("%.1f", (1.373f * (pData[7]&0xFF))) + "KPa");
        front_right_tpms.setTempStr( ((pData[3]&0xFF) -40) + "℃");
        //
        if((pData[8]&0xFF) == 0xFF)
            rear_left_tpms.setPressureStr( "--" );
        else
            rear_left_tpms.setPressureStr( String.format("%.1f", (1.373f * (pData[8]&0xFF))) + "KPa");
        rear_left_tpms.setTempStr( ((pData[4]&0xFF) -40) + "℃");
        //
        if((pData[9]&0xFF) == 0xFF)
            rear_right_tpms.setPressureStr( "--" );
        else
            rear_right_tpms.setPressureStr( String.format("%.1f", (1.373f * (pData[9]&0xFF))) + "KPa");
        rear_right_tpms.setTempStr( ((pData[5]&0xFF) -40) + "℃");
        
        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
    }
    
    String msg = "";
    private void readTpmsWarn(byte[] pData, int size) {
        msg = "";
        if(Util.getData(pData[2], 7) == 1)
            msg = msg + getStr(R.string.zotyesensor) + "\n";
        if(Util.getData(pData[2], 6) == 1)
            msg = msg + getStr(R.string.zotyepressurelow) + "\n";
        if(Util.getData(pData[2], 5) == 1)
            msg = msg + getStr(R.string.zotyepressurehigh) + "\n";
        front_left_tpms.setTyrePressMsg(msg);
        
        msg = "";
        if(Util.getData(pData[2], 4) == 1)
            msg = msg + getStr(R.string.zotyesensor) + "\n";
        if(Util.getData(pData[2], 3) == 1)
            msg = msg + getStr(R.string.zotyepressurelow) + "\n";
        if(Util.getData(pData[2], 2) == 1)
            msg = msg + getStr(R.string.zotyepressurehigh) + "\n";
        front_right_tpms.setTyrePressMsg(msg);
        
        
        msg = "";
        if(Util.getData(pData[3], 7) == 1)
            msg = msg + getStr(R.string.zotyesensor) + "\n";
        if(Util.getData(pData[3], 6) == 1)
            msg = msg + getStr(R.string.zotyepressurelow) + "\n";
        if(Util.getData(pData[3], 5) == 1)
            msg = msg + getStr(R.string.zotyepressurehigh) + "\n";
        rear_right_tpms.setTyrePressMsg(msg);
        
        msg = "";
        if(Util.getData(pData[3], 4) == 1)
            msg = msg + getStr(R.string.zotyesensor) + "\n";
        if(Util.getData(pData[3], 3) == 1)
            msg = msg + getStr(R.string.zotyepressurelow) + "\n";
        if(Util.getData(pData[3], 2) == 1)
            msg = msg + getStr(R.string.zotyepressurehigh) + "\n";
        if(Util.getData(pData[3], 1) == 1)
            msg = msg + getStr(R.string.zotyetemphigh) + "\n";
        rear_left_tpms.setTyrePressMsg(msg);
        
        if(Util.getData(pData[3], 0) == 1)
            bk_tpms.setPressureStr(getStr(R.string.zotyeSystemInvalid));
        else
            bk_tpms.setPressureStr("");
        
        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
    }
    
    private void readTPMSInfo0x40(byte[] pData, int size){
        
        if(pData[2] == 0x00){
            if((pData[3]&0xFF) == 0xFF)
                front_left_tpms.setPressureStr( "--"+" kpa" );
            else
                front_left_tpms.setPressureStr( (pData[3]&0xFF) + " kpa" );
            if((pData[4]&0xFF) == 0xFF)
                front_left_tpms.setTempStr( "--"+ " ℃");
            else
                front_left_tpms.setTempStr( ((pData[4]&0xFF) -40) + " ℃");
        }
        if(pData[2] == 0x01){
            if((pData[3]&0xFF) == 0xFF)
                front_right_tpms.setPressureStr( "--"+" kpa" );
            else
                front_right_tpms.setPressureStr( (pData[3]&0xFF) + " kpa" );
            if((pData[4]&0xFF) == 0xFF)
                front_right_tpms.setTempStr( "--"+ " ℃");
            else
                front_right_tpms.setTempStr( ((pData[4]&0xFF) -40) + " ℃");
        }
        if(pData[2] == 0x02){
            if((pData[3]&0xFF) == 0xFF)
                rear_left_tpms.setPressureStr( "--"+" kpa" );
            else
                rear_left_tpms.setPressureStr( (pData[3]&0xFF) + " kpa" );
            if((pData[4]&0xFF) == 0xFF)
                rear_left_tpms.setTempStr( "--"+ " ℃");
            else
                rear_left_tpms.setTempStr( ((pData[4]&0xFF) -40) + " ℃");
        }
        if(pData[2] == 0x03){
            if((pData[3]&0xFF) == 0xFF)
                rear_right_tpms.setPressureStr( "--"+" kpa" );
            else
                rear_right_tpms.setPressureStr( (pData[3]&0xFF) + " kpa" );
            if((pData[4]&0xFF) == 0xFF)
                rear_right_tpms.setTempStr( "--"+ " ℃");
            else
                rear_right_tpms.setTempStr( ((pData[4]&0xFF) -40) + " ℃");
        }

        String text = "";
        if(Util.getData(pData[5], 7) == 1)
            text = text + getStr(R.string.zotyeSystemError) +"\n";
        if(Util.getData(pData[5], 6) == 1)
            text = text + getStr(R.string.zotyeSinalMiss) +"\n";
        if(Util.getData(pData[5], 5) == 1)
            text = text + getStr(R.string.zotyeSystemCheckSelf) +"\n";
        front_left_tpms.setTyrePressMsg(text);
        text = "";
        if(Util.getData(pData[5], 4) == 1)
            text = text + getStr(R.string.zotyeTyreLight) +"\n";
        if(Util.getData(pData[6], 7) == 1)
            text = text + getStr(R.string.zotyeBatteryLow) +"\n";
        if(Util.getData(pData[6], 6) == 1)
            text = text + getStr(R.string.zotyeHighTemp) +"\n";
        front_right_tpms.setTyrePressMsg(text);
        text = "";
        if(Util.getData(pData[6], 5) == 1)
            text = text + getStr(R.string.zotyeSuperHighTemp) +"\n";
        if(Util.getData(pData[6], 4) == 1)
            text = text + getStr(R.string.zotyeKpaLow) +"\n";
        if(Util.getData(pData[6], 3) == 1)
            text = text + getStr(R.string.zotyeKpaHigh) +"\n";
        rear_left_tpms.setTyrePressMsg(text);
        text = "";
        if(Util.getData(pData[6], 2) == 1)
            text = text + getStr(R.string.zotyeSlowLeak) +"\n";
        if(Util.getData(pData[6], 1) == 1)
            text = text + getStr(R.string.zotyeQuickLeak) +"\n";
        rear_right_tpms.setTyrePressMsg(text);
        
        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
    }


    private void readCarSetting(byte[] pData, int size){
        if(Util.getData(pData[2],4,7)>=1 && Util.getData(pData[2],4,7)<=7) {
            item_0x95.setItemIndex(Util.getData(pData[2], 4, 7)-1);
        }
        item_0x94.setItemIndex(Util.getData(pData[2],3));
        item_0x93.setItemIndex(Util.getData(pData[2],2));
        item_0x96.setItemIndex(pData[3]&0xFF);
        item_0x97.setItemIndex(pData[4]&0xFF);
        item_0x98.setItemIndex(pData[5]&0xFF);
        item_0x99.setItemIndex(pData[6]&0xFF);
        item_0x9A.setItemIndex(pData[7]&0xFF);
        item_0x9B.setItemIndex(pData[8]&0xFF);

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);

    }

    @Override
    public void dealAirSet() {
    	// TODO Auto-generated method stub
    	if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_ZOTYE_DM_X5 ){
            return;
    	}
    	if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext,
					Fragment_AirSetMondeo.class.getName());
		}
    }

    @Override
    public void ModeChangCallBack(int curMode, String packageName) {
        super.ModeChangCallBack(curMode, packageName);

    }

    /**
     * 车辆信息Fragment用于显示pm2.5信息
     * @param pData
     */
    ArrayList<ICarInfoItem> myCarInfoList =null;
    public ArrayList<ICarInfoItem> getCarInfoList()
    {
        return myCarInfoList;
    }
    private ICarInfoItem itemPM25_In = new CarInfoItem();
    private ICarInfoItem itemPM25_Out = new CarInfoItem();

    private void readPM25(byte[] pData){
        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }
        //显示位pData[2]
        //
        itemPM25_In.setTitle(getStr(R.string.air_index_in_car));
        int pm25_in = Util.get2byteToInt(pData[4], pData[3]);
        if(pm25_in >=0 && pm25_in <=0xbb8) {
            itemPM25_In.setValue(pm25_in+"ug/m³\n"+getPm25Level(Util.getData(pData[7],0,2)));
        }else{
            itemPM25_In.setValue(getStr(R.string.HDF1_INVALUE));
        }
        if (!myCarInfoList.contains(itemPM25_In)) {
            myCarInfoList.add(itemPM25_In);
        }
        //
        itemPM25_Out.setTitle(getStr(R.string.air_index_outside));
        int pm25_out = Util.get2byteToInt(pData[6], pData[5]);
        if(pm25_out >=0 && pm25_out <=0xbb8) {
            itemPM25_Out.setValue(pm25_out+"ug/m³\n"+getPm25Level(Util.getData(pData[7],3,5)));
        }else{
            itemPM25_Out.setValue(getStr(R.string.HDF1_INVALUE));
        }
        if (!myCarInfoList.contains(itemPM25_Out)) {
            myCarInfoList.add(itemPM25_Out);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    private String getPm25Level(int data){
        switch(data){
            case 0x01:
                return getStr(R.string.bnr_jp_you);
            case 0x02:
                return getStr(R.string.bnr_jp_liang);
            case 0x03:
                return getStr(R.string.bnr_jp_qd_worst);
            case 0x04:
                return getStr(R.string.bnr_jp_mid_worst);
            case 0x05:
                return getStr(R.string.bnr_jp_zd_worst);
            case 0x06:
                return getStr(R.string.bnr_jp_yz_worst);
            default:
                return "";
        }
    }

    //全景
    private ImageButton imgv=null;
    private LinearLayout layout_360_ctrl=null;
    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.crtl_360_front:
                    sendStringCmd("830101");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("830102");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("830103");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("830104");
                    break;
                case R.id.crtl_360_left_right://进入全屏
                    break;
                case R.id.crtl_360_vision_set://退出全屏
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false) ;
                    break;
                default:
                    break;
            }

            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON=2;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch(msg.what) {
            case DISMISS_ICON:
                layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl=null;
                imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                break;
        }
    }

}
