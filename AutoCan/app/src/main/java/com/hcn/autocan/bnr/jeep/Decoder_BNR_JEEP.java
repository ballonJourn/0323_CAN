package com.hcn.autocan.bnr.jeep;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import static android.carsource.McuConstant.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.cd.CD_Data;
import com.hcn.autocan.ui.cd.CD_Item;
import com.hcn.autocan.ui.cd.CD_Item_Bar;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.hcn.common.*;
/**
 * 比纳瑞 吉普协议
 *
 * @author lhr
 * 2018-09-30
 */
public class Decoder_BNR_JEEP extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "bnr jeep-->";
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;

    private CanData_BNR_JEEP mCanbusData;
    int[] AIR_INVISIBLE_ID = {

            R.id.air_set_ion,
            R.id.air_set_wind_up,
//				R.id.air_set_left_heat,
//				R.id.air_set_right_heat,
//				R.id.air_set_wind_palle,
//				R.id.air_set_wind_down,

            R.id.air_set_dual,
            R.id.air_set_air_off_on,
    };
    int[] VISIBLE_ID = {
            //R.id.air_set_wind_mode,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_ac_max,
    };

    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            //{ R.drawable.can_eq, R.string. main_caneq},
            //{ R.drawable.can_air, R.string. main_carAir },
    };
    int[][] Menu_CD_EQ = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_cd, R.string.main_carcd},
    };

    int[][] Menu_EQ = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_eq, R.string.main_caneq},
            {R.drawable.can_air, R.string.main_carAir},
    };


    public int[][] getMainMenuItemData() {
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_JEEP_CD) {
            return Menu_EQ;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_BNR_JEEP_EQ) {
            return Menu_EQ;
        }

        return Menu;
    }

    private UIEQDataInfo mEqDataInfo = null;

    private int lastMode = 0;   //默认FM


    public Decoder_BNR_JEEP(Context mContext) {
        super(mContext);
        air_obj = new AIR();

        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanData_BNR_JEEP();
        }
        initSetting();

        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 38;
            mEqDataInfo.m_bMaxBalance = 18;
            mEqDataInfo.m_bMaxTre = 18;
            mEqDataInfo.m_bMaxBass = 18;
            mEqDataInfo.m_bMaxMid = 18;
            mEqDataInfo.m_bMaxBoom = 18;

            mEqDataInfo.m_bMinTre = 1;
            mEqDataInfo.m_bMinBass = 1;
            mEqDataInfo.m_bMinMid = 1;
            mEqDataInfo.m_bMinBalance = 1;
            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.m_bHaveReset = true;
            mEqDataInfo.m_bHaveBoom = false;
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveSurroundSound = true;
            mEqDataInfo.m_bHaveOnOffTemp = true;

            mEqDataInfo.title_sourround = getStr(R.string.bnr_jp_hr_eq);
            mEqDataInfo.title_onOffTemp = getStr(R.string.bnr_jp_hr_eq_on_off);
            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }

        initCdData();

    }



    @Override
    public void RequestData() {
        sendStringCmd("810101"); //connect cmd
        sendStringCmd("900430000000");
        sendStringCmd("900424000000");
        sendStringCmd("900440000000");
        sendStringCmd("9004FF000000");
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanData_BNR_JEEP();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] pannelArr = null;
    private byte[] airArr = null;
    private byte[] air_rear_arr = null;
    private byte[] rightVArr = null;
    private int flag_rear = 0;

    private byte[] eqArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x20:
                //旋钮处理
                if (pData[2] >= 0x17 && pData[2] <= 0x20) {
                    Log.i(TAG, "cw ccw " + pData[3]);
                    switch (pData[2]) {
                        case 0x17:
					 goToOffset(pData[3],  OpandoraKeyIndex.KEY_VOL_ADD);
					break;
				case 0x18:
					goToOffset(pData[3],  OpandoraKeyIndex.KEY_VOL_DEC);
					break;
				case 0x19:
					 goToOffset(pData[3],  OpandoraKeyIndex.KEY_SMART_CCW);
					break;
				case 0x20:
					 
				 		 goToOffset(pData[3],  OpandoraKeyIndex.KEY_SMART_CW);
				  
					break;
				}
				return false;
			}
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x21:
                if (AutoCanBusType.eCBT_BNR_JEEP_CD == CanApp.getCanBusType()
                        || AutoCanBusType.eCBT_BNR_JEEP_EQ == CanApp.getCanBusType()) {
                    if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                        return false;
                    }
                    ReadAirInfo(pData, size);
                    airArr = pData;
                    mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                    NotifyUI(mCanbusData, pData[1]);
                }
                break;
            case 0x22:
            case 0x23:
                ReadRadarInfo(pData, size);
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
            case 0x27:
                if (AutoCanBusType.eCBT_BNR_JEEP_CD == CanApp.getCanBusType()
                        || AutoCanBusType.eCBT_BNR_JEEP_EQ == CanApp.getCanBusType()) {
                    ReadOutDoorTemp(pData, size);
                }
                break;
            case 0x29:
                readAngleInfo(pData[3], pData[2]);
                break;
            case (byte) 0x30:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            case 0x40:
                ReadSettingInfo(pData, size);
                break;
            case 0x42:
            case 0x43:
                if (AutoCanBusType.eCBT_BNR_JEEP_CD == CanApp.getCanBusType()) {
                    Menu_EQ = Menu_CD_EQ;
                    mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
                    NotifyUI(mCanbusData, pData[1]);

                    int Mode = mCurMode;

                    if (Mode != AppMode.FRONT_AUX) {
                        setLastMode(Mode);
                    }
                    SaveFrontAvinType();
                }

                ReadCDInfo(pData, size);
                break;
            case (byte) 0x17:
                if (AutoCanBusType.eCBT_BNR_JEEP_CD == CanApp.getCanBusType()
                        || AutoCanBusType.eCBT_BNR_JEEP_EQ == CanApp.getCanBusType()) {
                    if (!Util.checkDiff(pData, eqArr, pData[1], 2)) {
                        return false;
                    }
                    ReadEqInfo(pData, size);
                    eqArr = pData;
                }
                break;
        }
        return false;
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadCDInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (pData[0] == (byte) 0x42) {
            dealCDStatus(pData[2]);
            boolean cycle;
            cycle = Util.getData(pData[3], 0, 0) == 1 ? true : false;
			 mCanbusData.setCd_cycle(cycle);
            if(cycle) { //open
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
            }else {//close
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
            }
            boolean ramdom ;
            ramdom = Util.getData(pData[3], 1, 1) == 1 ? true : false;
 			mCanbusData.setCd_ramdom(ramdom);
            if(ramdom) { //open
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
            }else {//close
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
            }
        }

        if (pData[0] == (byte) 0x43) {
            int current_index=Util.get2byteToInt(pData[2], pData[3]);
            int total_index=Util.get2byteToInt(pData[10], pData[11]);
            mCD_data.getItem_tv_id3_index_msg().setText(current_index+"/"+total_index);

            int total_hour=Util.get1byteToShort(pData[4]);
            int total_min=Util.get1byteToShort(pData[5]);
            int total_sec=Util.get1byteToShort(pData[6]);

            int current_hour=Util.get1byteToShort(pData[7]);
            int current_min=Util.get1byteToShort(pData[8]);
            int current_sec=Util.get1byteToShort(pData[9]);

            double all_time=total_hour*60*60+total_min*60+total_sec;
            double cur_time=current_hour*60*60+current_min*60+current_sec;
            mCD_data.getItem_tv_current_time().setText(secToTime((int)cur_time));
            mCD_data.getItem_tv_total_time().setText(secToTime((int)all_time));

            int progress=(int)( ((float)cur_time/(float)all_time)*100);
            if(all_time<1) {
               // bar_time.setProgress(50);
            }else {
                mCD_data.getItem_progressbar_time().setProgress(progress);
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, pData[1]);
    }


    private void dealCDStatus(int status){
        int text_id=R.string.bnr_jp_nodisk;
        switch(status){
            case 0x00:
                text_id=R.string.bnr_jp_nodisk;
                break;
            case 0x01:
                text_id=R.string.bnr_jp_loading;
                break;
            case 0x02:
                text_id=R.string.bnr_jp_reading;
                break;
            case 0x03:
                text_id=R.string.bnr_jp_play_now;
                mCD_data.getItem_btn_play().setBackground(R.drawable.radio_preset_p);
                mCD_data.getItem_btn_pause().setBackground(R.drawable.radio_preset_n);
                break;
            case 0x04:
                text_id=R.string.bnr_jp_cd_pause;
                mCD_data.getItem_btn_play().setBackground(R.drawable.radio_preset_n);
                mCD_data.getItem_btn_pause().setBackground(R.drawable.radio_preset_p);
                break;
            case 0x05:
                text_id=R.string.bnr_jp_outdisk;
                break;
            case 0x06:
                text_id=R.string.bnr_jp_disk_err;
                break;
        }
        mCD_data.getItem_status().setText(getStr(text_id));
    }

    //cd
    private CD_Data mCD_data;
    private void initCdData(){
        mCD_data=new CD_Data();
        mCD_data.setItem_status(new CD_Item());
        mCD_data.getItem_status().setVisible(true);

        mCD_data.setItem_tv_current_time(new CD_Item());
        mCD_data.getItem_tv_current_time().setVisible(true);

        mCD_data.setItem_tv_total_time(new CD_Item());
        mCD_data.getItem_tv_total_time().setVisible(true);

        mCD_data.setItem_progressbar_time(new CD_Item_Bar());
        mCD_data.getItem_progressbar_time().setVisible(true);

        mCD_data.setItem_tv_id3_index_msg(new CD_Item());
        mCD_data.getItem_tv_id3_index_msg().setVisible(true);

        mCD_data.setItem_btn_play(new CD_Item());
        mCD_data.getItem_btn_play().setVisible(true);

        mCD_data.setItem_btn_pause(new CD_Item());
        mCD_data.getItem_btn_pause().setVisible(true);

        mCD_data.setItem_btn_pre(new CD_Item());
        mCD_data.getItem_btn_pre().setVisible(true);

        mCD_data.setItem_btn_next(new CD_Item());
        mCD_data.getItem_btn_next().setVisible(true);

        mCD_data.setItem_btn_seek_up(new CD_Item());
        mCD_data.getItem_btn_seek_up().setVisible(true);

        mCD_data.setItem_btn_seek_down(new CD_Item());
        mCD_data.getItem_btn_seek_down().setVisible(true); 

        mCD_data.setItem_btn_repeat(new CD_Item());
        mCD_data.getItem_btn_repeat().setVisible(true);

        mCD_data.setItem_btn_random(new CD_Item());
        mCD_data.getItem_btn_random().setVisible(true);
    }

    @Override
    public CD_Data getCdData() {
        return mCD_data;
    }

    public static String secToTime(int time) {
        String timeStr = null;
        int hour = 0;
        int minute = 0;
        int second = 0;
        if (time <= 0)
            return "00:00";
        else {
            minute = time / 60;
            if (minute < 60) {
                second = time % 60;
                timeStr = unitFormat(minute) + ":" + unitFormat(second);
            } else {
                hour = minute / 60;
                if (hour > 99)
                    return "99:59:59";
                minute = minute % 60;
                second = time - hour * 3600 - minute * 60;
                timeStr = unitFormat(hour) + ":" + unitFormat(minute) + ":" + unitFormat(second);
            }
        }
        return timeStr;
    }

    public static String unitFormat(int i) {
        String retStr = null;
        if (i >= 0 && i < 10)
            retStr = "0" + Integer.toString(i);
        else
            retStr = "" + i;
        return retStr;
    }

    //cd end
    /**
     * @param pData
     * @param size
     */
    private void ReadOutDoorTemp(byte[] pData, int size) {
        // TODO Auto-generated method stub
        int outdoorTemp = (int) ((float) Util.get1byteToShort(pData[2]) / 2f - 40);
        int outdoorData = Util.get1byteToShort(pData[2]);
        if (outdoorData != old_outdoor_data) {
            if (pData[3] == 1) { //F
                outdoorTemp = (int) ((9f / 5f) * outdoorTemp + 32);
                mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
                        + mServiceContext.getString(R.string.Fahrenheit);

            } else {//摄氏度
                mCanbusData.outdoortemp = String.format("%d", outdoorTemp)
                        + mServiceContext.getString(R.string.Centigrade);
            }

            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = outdoorData;

        }
    }

    public void changeMode() {
//		if (mICBMManager != null) {  //LBW
//				Log.i(TAG, "request ----");
//				int modeNow=mCurMode;
//				Log.i(TAG, " current mode="+modeNow);
//				Log.i(TAG, "request last mode="+getLastMode());
//			  mICBMManager.request(getLastMode());
//
//		}
    }

    public int getLastMode() {
        return lastMode;
    }

    public void setLastMode(int lastMode) {
        this.lastMode = lastMode;
    }

    private void SaveFrontAvinType() {
        //当前模式 不为FRONT_AUX 的时候才请求。如果已经是FRONT_AUX 则不请求 FRONT_AUX。避免多次请求
        int modeNow = mCurMode;
//		if (mICBMManager != null&&modeNow!=AppMode.FRONT_AUX) {//LBW
//				mICBMManager.request(AppMode.FRONT_AUX);
//		}
    }


    private void ReadEqInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mEqDataInfo.m_bCurrVol = (byte) (pData[3]);
        mEqDataInfo.m_bFad = (byte) (pData[4]);
        mEqDataInfo.m_bBal = (byte) (pData[5]);

        mEqDataInfo.m_bTre = (byte) (pData[7]);
        mEqDataInfo.m_bMid = (byte) (pData[8]);
        mEqDataInfo.m_bBass = (byte) (pData[6]);
        mEqDataInfo.m_bBoom = (byte) (pData[8]);
        mEqDataInfo.m_bOnOffTemp = (byte) pData[2];

        Log.i(TAG, "m_bBal " + mEqDataInfo.m_bBal);
        Log.i(TAG, "m_bFad " + mEqDataInfo.m_bFad);
        Log.i(TAG, "bass " + mEqDataInfo.m_bBass);
        Log.i(TAG, "m_bMid " + mEqDataInfo.m_bMid);
        Log.i(TAG, "m_bTre " + mEqDataInfo.m_bTre);
        Log.i(TAG, "m_bCurrVol " + mEqDataInfo.m_bCurrVol);
        mCanbusData.setRefreshType(CanBaseData.CanEQType);
        NotifyUI(mCanbusData, pData[1]);

    }

    private int getEQSting(byte index) {
        int Rid = R.string.space;
        switch (index) {
            case 0:
                Rid = R.string.close;
                break;
            case 1:
                Rid = R.string.bnr_nissan_level_1;
                break;
            case 2:
                Rid = R.string.bnr_nissan_level_2;
                break;
            case 3:
                Rid = R.string.bnr_nissan_level_3;
                break;
            case 4:
                Rid = R.string.bnr_nissan_level_4;
                break;
            case 5:
                Rid = R.string.bnr_nissan_level_5;
                break;
            default:
                break;
        }
        return Rid;
    }


    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        if (pData[2] == 0x00) {
            if (pData[3] == 0x01) {
                item_Language.setItemIndex(0);
            } else {
                item_Language.setItemIndex(1);
            }
        }
        if (pData[2] == 0x01) {
            item_jp_unit.setItemIndex(Util.getData(pData[3], 0, 0));
            item_jp_oil.setItemIndex(Util.getData(pData[3], 1, 2));
            item_jp_trip.setItemIndex(Util.getData(pData[3], 3, 3));
            item_jp_temp.setItemIndex(Util.getData(pData[3], 4, 4));
            if (Util.getData(pData[3], 5, 6) >= 0 && Util.getData(pData[3], 5, 6) <= 2) {
                item_jp_press.setItemIndex(Util.getData(pData[3], 5, 6));
            }
        }
        if (pData[2] == 0x20) {
            if (pData[3] == (byte) 0x00) {
                item_jp_light_close_delay.setItemIndex(0);
            } else if (pData[3] == (byte) 30) {
                item_jp_light_close_delay.setItemIndex(1);
            } else if (pData[3] == (byte) 60) {
                item_jp_light_close_delay.setItemIndex(2);
            } else if (pData[3] == (byte) 90) {
                item_jp_light_close_delay.setItemIndex(3);
            }

            if (Util.getData(pData[4], 0, 6) == (byte) 0x00) {
                item_jp_near_light_on.setItemIndex(0);
            } else if (Util.getData(pData[4], 0, 6) == (byte) 30) {
                item_jp_near_light_on.setItemIndex(1);
            } else if (Util.getData(pData[4], 0, 6) == (byte) 60) {
                item_jp_near_light_on.setItemIndex(2);
            } else if (Util.getData(pData[4], 0, 6) == (byte) 90) {
                item_jp_near_light_on.setItemIndex(3);
            }
            item_jp_lock_light_twinkle.setItemIndex(Util.getData(pData[4], 7, 7));
            item_jp_day_drive_light.setItemIndex(Util.getData(pData[5], 0, 0));
            item_jp_turn_assist.setItemIndex(Util.getData(pData[5], 1, 1));
            item_jp_boot_wiper_auto_light.setItemIndex(Util.getData(pData[5], 2, 2));
            item_jp_boot_auto_swim_light.setItemIndex(Util.getData(pData[5], 3, 3));
            item_jp_rear_mirror.setItemIndex(Util.getData(pData[5], 4, 4));

            if (Util.getData(pData[5], 5, 6) >= 0 && Util.getData(pData[5], 5, 6) <= 2) {
                item_jp_light_sensity.setItemIndex(Util.getData(pData[5], 5, 6));
            }
            item_jp_lock_boot_light.setItemIndex(Util.getData(pData[5], 7, 7));
        }

        if (pData[2] == 0x21) {
            if (Util.getData(pData[3], 0, 2) >= 0 && Util.getData(pData[3], 0, 2) <= 6)
                item_jp_atmosphere_light.setItemIndex(Util.getData(pData[3], 0, 2));
        }

        if (pData[2] == (byte) 0x30) {
            item_jp_auto_door_lock.setItemIndex(Util.getData(pData[3], 0, 0));
            item_jp_lev_car_auto_unlock.setItemIndex(Util.getData(pData[3], 1, 1));
            item_jp_twinkle_light_door_lock.setItemIndex(Util.getData(pData[3], 2, 2));
            if (Util.getData(pData[3], 3, 4) >= 0 && Util.getData(pData[3], 3, 4) <= 2) {
                item_jp_sound_w_lock.setItemIndex(Util.getData(pData[3], 3, 4));
            }

            item_jp_press_key_unlock.setItemIndex(Util.getData(pData[4], 0, 0));
            item_jp_no_keyin.setItemIndex(Util.getData(pData[4], 2, 2));
            item_jp_elec_rear_door_w.setItemIndex(Util.getData(pData[4], 3, 3));

            item_jp_remote_boot.setItemIndex(Util.getData(pData[5], 0, 0));
            item_jp_remote_unlock.setItemIndex(Util.getData(pData[5], 1, 1));
        }

        if (pData[2] == (byte) 0x40) {
            if (pData[3] == (byte) 0x00) {
                item_jp_engine_light_close_delay.setItemIndex(0);
            } else if (pData[3] == (byte) 30) {
                item_jp_engine_light_close_delay.setItemIndex(1);
            } else if (pData[3] == (byte) 60) {
                item_jp_engine_light_close_delay.setItemIndex(2);
            } else if (pData[3] == (byte) 90) {
                item_jp_engine_light_close_delay.setItemIndex(3);
            }
            if (pData[4] == (byte) 0x00) {
                item_jp_engine_close_power_delay.setItemIndex(0);
            } else if (pData[4] == (byte) 3) {
                item_jp_engine_close_power_delay.setItemIndex(1);
            } else if (pData[4] == (byte) 20) {
                item_jp_engine_close_power_delay.setItemIndex(2);
            } else if (pData[4] == (byte) 40) {
                item_jp_engine_close_power_delay.setItemIndex(3);
            }

        }

        if (pData[2] == (byte) 0x90) {
            if (Util.getData(pData[3], 0, 1) >= 0 && Util.getData(pData[3], 0, 1) <= 2) {
                item_jp_car_auto_chair_heat.setItemIndex(Util.getData(pData[3], 0, 1));
            }
            item_jp_remote_boot_sound.setItemIndex(Util.getData(pData[3], 2, 2));
        }
        //
        if (pData[2] == (byte) 0xA0) {
            item_jp_radar_park.setItemIndex(Util.getData(pData[3], 0, 0));
            item_jp_radar_park_assist.setItemIndex(Util.getData(pData[3], 1, 1));
            item_jp_park_v_park_dynamic_line.setItemIndex(Util.getData(pData[3], 2, 2));
            item_jp_park_v_park_static_line.setItemIndex(Util.getData(pData[3], 3, 3));
            item_jp_lamp_boot_assist.setItemIndex(Util.getData(pData[3], 4, 4));
            item_jp_front_crash_warm.setItemIndex(Util.getData(pData[3], 5, 5));
            item_jp_front_crash_w_auto_park.setItemIndex(Util.getData(pData[3], 6, 6));

            if (Util.getData(pData[4], 0, 1) >= 0 && Util.getData(pData[4], 0, 1) <= 2) {
                item_jp_front_parks_volumn.setItemIndex(Util.getData(pData[4], 0, 1));
            }

            if (Util.getData(pData[4], 2, 3) >= 0 && Util.getData(pData[4], 2, 3) <= 2) {
                item_jp_rear_parks_volumn.setItemIndex(Util.getData(pData[4], 2, 3));
            }
            if (Util.getData(pData[4], 4, 5) >= 0 && Util.getData(pData[4], 4, 5) <= 2) {
                item_jp_line_depart_warn.setItemIndex(Util.getData(pData[4], 4, 5));
            }
            if (Util.getData(pData[4], 6, 7) >= 0 && Util.getData(pData[4], 6, 7) <= 2) {
                item_jp_line_deepart_correct.setItemIndex(Util.getData(pData[4], 6, 7));
            }
            if (Util.getData(pData[5], 0, 1) >= 0 && Util.getData(pData[5], 0, 1) <= 2) {
                item_jp_blind_warn.setItemIndex(Util.getData(pData[5], 0, 1));
            }
            item_jp_wiper_rainfull.setItemIndex(Util.getData(pData[5], 2, 2));

        }

        if (pData[2] == (byte) 0xC0) {
            item_jp_auto_park.setItemIndex(Util.getData(pData[3], 1, 1));
        }


        if (pData[2] == (byte) 0xD0) {
            Log.i(TAG, "eq speed ");
            mEqDataInfo.m_bSpeedOfLinkage = (byte) Util.getData(pData[3], 0, 1);
            mEqDataInfo.m_bSurroundSound = (byte) Util.getData(pData[3], 2, 2);
            mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);
            mCanbusData.setRefreshType(CanBaseData.CanEQType);
            NotifyUI(mCanbusData, pData[1]);
            return;
        }

        if (pData[2] == (byte) 0xC0) {
            //setBrake_status
            mCanbusData.setBrake_status(Util.getData(pData[3], 2, 4));
            switch (mCanbusData.getBrake_status()) {
                case 0:
                    item_jp_manual_brake.setItemTitle(getStr(R.string.bnr_jp_ser_err));
                    break;
                case 1:
                    item_jp_manual_brake.setItemTitle(getStr(R.string.bnr_jp_ser_brake_no_ser));
                    break;
                case 2:
                    item_jp_manual_brake.setItemTitle(getStr(R.string.bnr_jp_brake_back));
                    break;
                case 3:
                    item_jp_manual_brake.setItemTitle(getStr(R.string.bnr_jp_brake_exit_ser));
                    break;
                case 4:
                    item_jp_manual_brake.setItemTitle(getStr(R.string.bnr_jp_brake_reset));
                    break;
                case 5:
                    item_jp_manual_brake.setItemTitle(getStr(R.string.bnr_jp_ser_err_null));
                    break;
                case 6:
                    item_jp_manual_brake.setItemTitle(getStr(R.string.bnr_jp_init_ser));
                    break;
                case 7:
                    item_jp_manual_brake.setItemTitle(getStr(R.string.bnr_jp_invalid_status));
                    break;
            }
        }
        initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    //车门数据有变化才刷新
    int old_door_data;

    private void ReadDoorInfo(byte[] pData, int size) {
        mDoorView.mFront = Util.getData(pData[2], 2, 2);
        mDoorView.mRear = Util.getData(pData[2], 3, 3);
        mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[2], 2, 7))
                mDoorView.RefreshWithoutTimeout();
        }
        old_door_data = Util.getData(pData[2], 2, 7);
    }

    private void ReadCarInfo(byte[] pData, int size) {

        //方控
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private void ReadRadarInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (pData[0] == 0x22) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 7);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 7);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 7);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 7);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 7);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 7);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 7);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5], 7);
        }
        if (pData[0] == 0x23) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 7);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 7);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 7);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 7);
            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 7);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 7);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 7);
            mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 7);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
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

    private int getRadarLevel(int data, int level) {
        int radarData = 0;
        radarData = data & 0xff;
        int level_temp = 0;

        if (radarData == 0) {
            level_temp = 8;
        }
        switch (level) {
            case 4:
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData == 2) {
                    level_temp = 5;
                } else if (radarData == 3) {
                    level_temp = 3;
                } else if (radarData == 4) {
                    level_temp = 1;
                }

                break;
            case 5:
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData == 2) {
                    level_temp = 5;
                } else if (radarData == 3) {
                    level_temp = 3;
                } else if (radarData == 4) {
                    level_temp = 2;
                } else if (radarData == 5) {
                    level_temp = 1;
                }
                break;
            case 6:
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData == 2) {
                    level_temp = 5;
                } else if (radarData == 3) {
                    level_temp = 4;
                } else if (radarData == 4) {
                    level_temp = 3;
                } else if (radarData == 5) {
                    level_temp = 2;
                } else if (radarData == 6) {
                    level_temp = 1;
                }
                break;
            case 3:
                if (radarData == 1) {
                    level_temp = 7;
                } else if (radarData == 2) {
                    level_temp = 4;
                } else if (radarData == 3) {
                    level_temp = 1;
                }
                break;
            case 7:
                Log.i(TAG, "radar data" + radarData);
                if (radarData < 8) {
                    level_temp = 8 - radarData;
                }
                Log.i(TAG, "level temp " + level_temp);
                break;
        }

        return level_temp;
    }

    /**
     * @param pData
     * @param size
     */
    int old_outdoor_data = 0;
    int temp_unit = 0;
    float step = 0.5f;

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        air_obj.rearDisFog(Util.getData(pData[2], 4, 4));
        //air_obj.Sync(Util.getData(pData[2], 4, 4));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }

        if (Util.getData(pData[6], 5, 5) == 1) {
            air_obj.cycleMode(3);
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.Sync(Util.getData(pData[2], 2, 2));

        air_obj.frontDisFog(Util.getData(pData[6], 7, 7));
        air_obj.rearDisFog(Util.getData(pData[6], 6, 6));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));

        if (Util.getData(pData[6], 3, 3) == 1) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }
        air_obj.setEcon(Util.getData(pData[6], 4, 4));

        air_obj.leftChairHeat(Util.getData(pData[7], 4, 6));
        air_obj.rightChairHeat(Util.getData(pData[7], 0, 2));
        temp_unit = Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
        if (Util.getData(pData[7], 7, 7) == 0) {
            step = 1.0f;
        } else {
            step = 0.5f;
        }

        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[4] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else {
            float temp = Util.get1byteToShort(pData[4]) * step;
            if (temp_unit == 1) {
                air_obj.setLeftTemp("" + temp + "℉");
            } else {
                air_obj.setLeftTemp("" + temp + "℃");
            }
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LOW");
        } else if ((pData[5] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else {
            float temp = Util.get1byteToShort(pData[5]) * step;
            if (temp_unit == 1) {
                air_obj.setRightTemp("" + temp + "℉");
            } else {
                air_obj.setRightTemp("" + temp + "℃");
            }
        }

		if(Util.isPort()){
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show&&Util.getData(pData[3], 4, 4)==1) { 
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}else{
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>0)
					&&CanApp.air_show&&Util.getData(pData[3], 4, 4)==1) { 
				mAirView.Refresh();
			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}
	} 
    @Override
    public void handleSWCPress(int keycode) {
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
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
            	   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                   mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	break;
            case 0x05:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
            	break;
            case 0x07:
            	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break; 
            case 0x08:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
            	break;
            case 0x09:
            	 
                 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE||
                 BTinfo2.bt_status==BTinfo2.CALL_STATE_RINGING)
                 {
                     mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                 }else
                 {
                     mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                 }
                break; 
            case 0x0A: 
            		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;   
            	break; 
            case 0x12:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
            	break;
            case 0x13:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
            	break;
            case 0x14:
            	mCurrentSWCKeyCode = K_BACKLIGHT;
            	break;
            case 0x15:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
            	break;
            case 0x16: 
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
            	break;
            case 0x21:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
            	mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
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

        if (mCurrentSWCKeyCode == 0
                || this.press_type != release_type) {
            return;
        }

        if (!mbSWCLongPress) {
    	 if(mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER){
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

    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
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

    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }
	/**
	 * 如果有差异，则需子类复写实现跳转
	 */
	public void dealAirSet() {
	    if(AutoCanBusType.eCBT_BNR_JEEP== CanApp.getCanBusType()){
	        super.dealAirSet();
	        return;
        }
		if(isAppTopRunning("com.hcn.autocan")&&getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		}else {
		Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
		}
	}
	/**
     * 0到54 范围
     * -1 右
     * 1 左
     * 右视不显示轨迹
     *
     * @param dataH
     */
    private void readAngleInfo(byte dataH, byte dataL) {
//    	if(mCanbusData.getRightVideo()==1) {
//			 CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
//			 return ;
//		}
        int eps = 0;
        int direction = 0;
        eps = (int) (((dataH & 0xff) * 256 + Util.get1byteToShort(dataL)));

        if (Util.getData(dataH, 7, 7) == 1) {
            direction = 1;
            eps = (65535 - eps);
            eps = eps / 100;
        } else {
            direction = -1;
            eps = eps / 100;
        }
        eps = (int) ((eps / 46f) * 54);
//		Log.i(TAG, "esp "+eps);
//		Log.i(TAG, "direction "+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        byte mediaArr[] = new byte[0x0A];
        mediaArr[0] = (byte) 0xC0;
        mediaArr[1] = (byte) 0x08;
        mediaArr[2] = (byte) 0x08;
        mediaArr[3] = (byte) 0x11;

        mediaArr[4] = Util.LoByte((char) mTotleIndex);
        mediaArr[5] = Util.HiByte((char) mTotleIndex);
        mediaArr[6] = Util.LoByte((char) mCurrentIndex);
        mediaArr[7] = Util.HiByte((char) mCurrentIndex);
        mediaArr[8] = (byte) mMinute;
        mediaArr[9] = (byte) mSecond;
        sendCmdToCan(mediaArr, mediaArr.length);
        mediaArr = null;

    }

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);

        String btNum = "" + BTinfo.mBTCALLNumber;
        byte[] btinfo_arr = new byte[0x23];
        for (int index = 0; index < btinfo_arr.length; index++) {
            btinfo_arr[index] = 0x46;  //ASSIIC F
        }
        btinfo_arr[0] = (byte) 0xCB;
        btinfo_arr[1] = (byte) 0x21;
        btinfo_arr[2] = (byte) 0x01;
        Log.i(TAG, "bt number " + BTinfo.mBTCALLNumber);
        if (btNum.length() > 1) {
            sendStringCmd("C0020B40");
        }
        btNum = btNum.replace(" ", "");
        sendSrcCmd(btinfo_arr, btNum, 3);
        btinfo_arr = null;
    }

    public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;

            try {
                tem = new byte[cmd.getBytes("ISO-8859-1").length];
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes("ISO-8859-1");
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
            Log.i(TAG, "send err " + e.getMessage());
        }

    }

    /**
     * @param srcCmd 所有数据
     * @param cmd    真实数据字符串
     * @param offset
     */
    public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd, int offset, String charSet) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            //Log.i(TAG, "cmd str "+cmd);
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
            Log.i(TAG, e.getMessage());
        }

    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);

        switch (curMode) {
            case AppMode.TUNER:
                //sendStringCmd("820101");
                sendStringCmd("C0020101");
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
                //	sendStringCmd("820104");
                sendStringCmd("C0020813");
                break;
            case AppMode.AUX:
                //sendStringCmd("820103");
                sendStringCmd("C0080730000000000000");
                break;
            case AppMode.BTA2DP:
                //sendStringCmd("820106");
                //sendStringCmd("C0020B40");
                break;
        }
        if (curMode != AppMode.TUNER
                && curMode != AppMode.MUSIC
                && curMode != AppMode.VIDEO
                && curMode != AppMode.AUX
                && curMode != AppMode.BTA2DP) {
            //sendStringCmd("C0080000000000000000");
        }
    }

    @Override
    public boolean RadioInfo() {

        byte radioArr[] = new byte[0x0A];
        radioArr[0] = (byte) 0xC0;
        radioArr[1] = 0x08;
        radioArr[2] = 0x01;
        radioArr[3] = 0x01;
        radioArr[4] = 0x00;
        //RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
        Log.i(TAG, "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);


        if (RadioInfoData.RadioInfo_band < 3) //fm
        {
            radioArr[4] = 0x00;
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);

        } else { //am
            radioArr[4] = 0x10;
            radioArr[5] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[6] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
        }

        radioArr[7] = (byte) RadioInfoData.RadioInfo_FreqNum;
        radioArr[8] = 0x00;
        radioArr[9] = 0x00;
        Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

        sendCmdToCan(radioArr, radioArr.length);
        radioArr = null;
//
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        int int_mute = 0;
        if (isMute) {
            int_mute = 1;
        } else {
            int_mute = 0;
        }
        byte volumeArr[] = new byte[3];
        volumeArr[0] = (byte) 0xC4;
        volumeArr[1] = 0x01;
        volumeArr[2] = (byte) (int_mute << 7 | vol);
        sendCmdToCan(volumeArr, volumeArr.length);
        volumeArr = null;
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0x82;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:

                break;
            case R.id.air_set_right_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x12;
                }
                break;
            case R.id.air_set_left_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x11;
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x02;
                }
                break;
            case R.id.air_set_dual:

                break;
            case R.id.air_set_fornt_heat_sp:

                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x0C;
                }
                break;
            case R.id.air_set_back_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0E;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x03;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x0A;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x08;
                }
                break;

            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x06;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x07;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x04;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x05;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x14;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x15;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x09;
                }
                break;
            case R.id.air_set_ac_max:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x0F;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x0B;
                }
                break;
            case R.id.air_set_wind_mode:
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

        return super.callBackOnTouch(v, event);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        //acc 上电时，发送时间信息。
        if (AccOn == 1) {
            sendTimeInfo();
        }
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        sendTimeInfo();
    }

    Time time = null;
    int old_minute = -1;
    GregorianCalendar ca = null;
    Calendar calendar = Calendar.getInstance();

    private void sendTimeInfo() {
        ContentResolver cv = null;
        String strTimeFormat = null;
        cv = CanApp.GetInstance().getContentResolver();
        strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);
        int timeFormat = 0;
        if (strTimeFormat != null && strTimeFormat.equals("24")) {
            timeFormat = 0x00;
        } else {
            timeFormat = 1;
        }
        if (time == null) {
            time = new Time();
            ca = new GregorianCalendar();
        }

        time.setToNow();
        byte[] srcCmd = new byte[8];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }

        srcCmd[0] = (byte) 0xC7;
        srcCmd[1] = (byte) 0x06;
        srcCmd[2] = (byte) (calendar.get(Calendar.YEAR) - 2000);
        srcCmd[3] = (byte) (calendar.get(Calendar.MONTH) + 1);
        srcCmd[4] = (byte) calendar.get(Calendar.DATE);
        srcCmd[5] = (byte) ((time.hour & 0x7F) | timeFormat << 7);
        srcCmd[6] = (byte) time.minute;
        srcCmd[7] = (byte) time.second;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }


    ISettingItem item_Language = null;
    ISettingItem item_jp_unit = null;
    ISettingItem item_jp_trip = null;
    ISettingItem item_jp_temp = null;
    ISettingItem item_jp_oil = null;
    ISettingItem item_jp_press = null;
    ISettingItem item_jp_light_close_delay = null;
    ISettingItem item_jp_near_light_on = null;
    ISettingItem item_jp_lock_light_twinkle = null;
    ISettingItem item_jp_day_drive_light = null;
    ISettingItem item_jp_turn_assist = null;
    ISettingItem item_jp_boot_wiper_auto_light = null;
    ISettingItem item_jp_boot_auto_swim_light = null;
    ISettingItem item_jp_rear_mirror = null;
    ISettingItem item_jp_light_sensity = null;
    ISettingItem item_jp_lock_boot_light = null;
    ISettingItem item_jp_auto_door_lock = null;
    ISettingItem item_jp_lev_car_auto_unlock = null;
    ISettingItem item_jp_twinkle_light_door_lock = null;
    ISettingItem item_jp_atmosphere_light = null;
    ISettingItem item_jp_press_key_unlock = null;
    ISettingItem item_jp_no_keyin = null;
    ISettingItem item_jp_elec_rear_door_w = null;
    ISettingItem item_jp_sound_w_lock = null;
    ISettingItem item_jp_remote_boot = null;
    ISettingItem item_jp_remote_unlock = null;
    ISettingItem item_jp_engine_light_close_delay = null;
    ISettingItem item_jp_engine_close_power_delay = null;
    ISettingItem item_jp_car_auto_chair_heat = null;
    ISettingItem item_jp_remote_boot_sound = null;
    ISettingItem item_jp_radar_park = null;
    ISettingItem item_jp_front_parks_volumn = null;
    ISettingItem item_jp_rear_parks_volumn = null;
    ISettingItem item_jp_radar_park_assist = null;
    ISettingItem item_jp_park_v_park_dynamic_line = null;
    ISettingItem item_jp_park_v_park_static_line = null;
    ISettingItem item_jp_lamp_boot_assist = null;
    ISettingItem item_jp_front_crash_warm = null;
    ISettingItem item_jp_front_crash_w_auto_park = null;
    ISettingItem item_jp_line_depart_warn = null;
    ISettingItem item_jp_line_deepart_correct = null;
    ISettingItem item_jp_blind_warn = null;
    ISettingItem item_jp_wiper_rainfull = null;
    //		ISettingItem item_jp_jp_compass_pc=null;
//		ISettingItem item_jp_compass_correct=null;
    ISettingItem item_jp_manual_brake = null;
    ISettingItem item_jp_auto_park = null;

    ArrayList<ISettingItem> settingList_display = null;
    IMenuItem menuSetting_display = null;

    ArrayList<ISettingItem> settingList_car_light = null;
    IMenuItem menuSetting_car_light = null;

    ArrayList<ISettingItem> List_door_lock = null;
    IMenuItem menuSetting_door_lock = null;

    ArrayList<ISettingItem> settingList_engine_close = null;
    IMenuItem menuSetting_engine_close = null;

    ArrayList<ISettingItem> settingList_save_assist = null;
    IMenuItem menuSetting_save_assist = null;

    ArrayList<ISettingItem> settingList_park = null;
    IMenuItem menuSetting_park = null;

    String str_language[][] =
            {{getStr(R.string.hw_gm_private_lang_eng), getStr(R.string.hw_gm_private_lang_ch)}
                    , {"C6020001", "C602000A"}};

    String str_jp_unit[][] =
            {{getStr(R.string.bnr_jp_unit_usa), getStr(R.string.bnr_jp_unit_gz)}
                    , {"C6020100", "C6020101"}};

    String str_jp_trip[][] =
            {{getStr(R.string.bnr_jp_unit_km), getStr(R.string.bnr_jp_unit_mi)}
                    , {"C6020300", "C6020301"}};
    String str_jp_temp[][] =
            {{getStr(R.string.bnr_jp_c), getStr(R.string.bnr_jp_f)}
                    , {"C6020400", "C6020401"}};

    String str_jp_oil[][] =
            {{getStr(R.string.bnr_jp_oil_lkm), getStr(R.string.bnr_jp_oil_kml), getStr(R.string.bnr_jp_mpg), getStr(R.string.bnr_jp_mpguk)}
                    , {"C6020500", "C6020501", "C6020502", "C6020503"}};

    String str_jp_press[][] =
            {{getStr(R.string.bnr_jp_psi), getStr(R.string.bnr_jp_kpa), getStr(R.string.bnr_jp_bar)}
                    , {"C6020700", "C6020701", "C6020702"}};

    String str_jp_light_close_delay[][] =
            {{getStr(R.string.hw_gm_close), "30 " + getStr(R.string.bnr_jp_sec), "60 " + getStr(R.string.bnr_jp_sec), "90 " + getStr(R.string.bnr_jp_sec)}
                    , {"C6022000", "C602201E", "C602203C", "C602205A"}};

    String str_jp_near_light_on[][] =
            {{getStr(R.string.hw_gm_close), "30 " + getStr(R.string.bnr_jp_sec), "60 " + getStr(R.string.bnr_jp_sec), "90 " + getStr(R.string.bnr_jp_sec)}
                    , {"C6022100", "C602211E", "C602213C", "C602215A"}};

    String str_jp_lock_light_twinkle[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022300", "C6022301"}};

    String str_jp_day_drive_light[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022400", "C6022401"}};
    String str_jp_turn_assist[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022500", "C6022501"}};
    String str_jp_boot_wiper_auto_light[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022600", "C6022601"}};
    String str_jp_boot_auto_swim_light[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022700", "C6022701"}};
    String str_jp_rear_mirror[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022800", "C6022801"}};

    String str_jp_light_sensity[][] =
            {{"1", "2", "3"}
                    , {"C6022901", "C6022902", "C6022903"}};

    String str_jp_lock_boot_light[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6022A00", "C6022A01"}};

    String str_jp_atmosphere_light[][] =
            {{"0", "1", "2", "3", "4", "5", "6"}
                    , {"C6022B00", "C6022B01", "C6022B02", "C6022B03", "C6022B04", "C6022B05", "C6022B06"}};

    String str_jp_auto_door_lock[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6023000", "C6023001"}};

    String str_jp_lev_car_auto_unlock[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6023100", "C6023101"}};

    String str_jp_twinkle_light_door_lock[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6023200", "C6023201"}};

    String str_jp_press_key_unlock[][] =
            {{getStr(R.string.hw_gm_all_door), getStr(R.string.hw_gm_driver_door)}
                    , {"C6023400", "C6023401"}};

    String str_jp_no_keyin[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6023600", "C6023601"}};
    String str_jp_elec_rear_door_w[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6023700", "C6023701"}};
    String str_jp_sound_w_lock[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.bnr_jp_1st), getStr(R.string.bnr_jp_2st)}
                    , {"C6023800", "C6023801", "C6023802"}};
    String str_jp_remote_boot[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6023B00", "C6023B01"}};
    String str_jp_remote_unlock[][] =
            {{getStr(R.string.hw_gm_all_door), getStr(R.string.hw_gm_driver_door)}
                    , {"C6023C00", "C6023C01"}};

    String str_jp_engine_light_close_delay[][] =
            {{getStr(R.string.hw_gm_close), "30 " + getStr(R.string.bnr_jp_sec), "60 " + getStr(R.string.bnr_jp_sec), "90 " + getStr(R.string.bnr_jp_sec)}
                    , {"C6024000", "C602401E", "C602403C", "C602405A"}};

    String str_jp_engine_close_power_delay[][] =
            {{getStr(R.string.hw_gm_close), "45 " + getStr(R.string.bnr_jp_sec), "5 " + getStr(R.string.bnr_jp_min), "10 " + getStr(R.string.bnr_jp_min)}
                    , {"C6024100", "C6024103", "C6024114", "C6024128"}};

    String str_jp_car_auto_chair_heat[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open), getStr(R.string.bnr_jp_remote)}
                    , {"C6029000", "C6029001", "C6029002"}};

    String str_jp_remote_boot_sound[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6029100", "C6029101"}};

    String str_jp_radar_park[][] =
            {{getStr(R.string.bnr_jp_sound), getStr(R.string.bnr_jp_sound_disp)}
                    , {"C602A000", "C602A001"}};

    String str_jp_front_parks_volumn[][] =
            {{getStr(R.string.bnr_jp_low), getStr(R.string.bnr_jp_mid), getStr(R.string.bnr_jp_high)}
                    , {"C602A100", "C602A101", "C602A102"}};

    String str_jp_rear_parks_volumn[][] =
            {{getStr(R.string.bnr_jp_low), getStr(R.string.bnr_jp_mid), getStr(R.string.bnr_jp_high)}
                    , {"C602A200", "C602A201", "C602A202"}};

    String str_jp_radar_park_assist[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C602A300", "C602A301"}};

    String str_jp_park_v_park_dynamic_line[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C602A400", "C602A401"}};
    String str_jp_park_v_park_static_line[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C602A500", "C602A501"}};

    String str_jp_lamp_boot_assist[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C602A600", "C602A601"}};
    String str_jp_front_crash_warm[][] =
            {{getStr(R.string.bnr_jp_near), getStr(R.string.bnr_jp_far)}
                    , {"C602A700", "C602A701"}};
    String str_jp_front_crash_w_auto_park[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C602A800", "C602A801"}};
    String str_jp_line_depart_warn[][] =
            {{getStr(R.string.bnr_jp_early), getStr(R.string.bnr_jp_mid), getStr(R.string.bnr_jp_late)}
                    , {"C602A900", "C602A901", "C602A902"}};
    String str_jp_line_deepart_correct[][] =
            {{getStr(R.string.bnr_jp_low), getStr(R.string.bnr_jp_mid), getStr(R.string.bnr_jp_high)}
                    , {"C602AA00", "C602AA01", "C602AA02"}};

    String str_jp_blind_warn[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.bnr_jp_carlight), getStr(R.string.bnr_jp_carl_warn)}
                    , {"C602AB00", "C602AB01", "C602AB02"}};

    String str_jp_wiper_rainfull[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C602AC00", "C602AC01"}};

    String str_jp_manual_brake[][] =
            {{getStr(R.string.bnr_jp_no), getStr(R.string.bnr_jp_yes)}
                    , {"C602C000", "C602C001"}};

    String str_jp_auto_park[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C602C100", "C602C101"}};

    private void initSetting() {
        if (item_Language == null) {
            item_Language = new SettingItem();
            item_jp_unit = new SettingItem();
            item_jp_trip = new SettingItem();
            item_jp_temp = new SettingItem();
            item_jp_oil = new SettingItem();
            item_jp_press = new SettingItem();
            item_jp_light_close_delay = new SettingItem();
            item_jp_near_light_on = new SettingItem();
            item_jp_lock_light_twinkle = new SettingItem();
            item_jp_day_drive_light = new SettingItem();
            item_jp_turn_assist = new SettingItem();
            item_jp_boot_wiper_auto_light = new SettingItem();
            item_jp_boot_auto_swim_light = new SettingItem();
            item_jp_rear_mirror = new SettingItem();
            item_jp_light_sensity = new SettingItem();
            item_jp_lock_boot_light = new SettingItem();
            item_jp_auto_door_lock = new SettingItem();
            item_jp_lev_car_auto_unlock = new SettingItem();
            item_jp_twinkle_light_door_lock = new SettingItem();
            item_jp_atmosphere_light = new SettingItem();
            item_jp_press_key_unlock = new SettingItem();
            item_jp_no_keyin = new SettingItem();
            item_jp_elec_rear_door_w = new SettingItem();
            item_jp_sound_w_lock = new SettingItem();
            item_jp_remote_boot = new SettingItem();
            item_jp_remote_unlock = new SettingItem();
            item_jp_engine_light_close_delay = new SettingItem();
            item_jp_engine_close_power_delay = new SettingItem();
            item_jp_car_auto_chair_heat = new SettingItem();
            item_jp_remote_boot_sound = new SettingItem();
            item_jp_radar_park = new SettingItem();
            item_jp_front_parks_volumn = new SettingItem();
            item_jp_rear_parks_volumn = new SettingItem();
            item_jp_radar_park_assist = new SettingItem();
            item_jp_park_v_park_dynamic_line = new SettingItem();
            item_jp_park_v_park_static_line = new SettingItem();
            item_jp_lamp_boot_assist = new SettingItem();
            item_jp_front_crash_warm = new SettingItem();
            item_jp_front_crash_w_auto_park = new SettingItem();
            item_jp_line_depart_warn = new SettingItem();
            item_jp_line_deepart_correct = new SettingItem();
            item_jp_blind_warn = new SettingItem();
            item_jp_wiper_rainfull = new SettingItem();
//					 item_jp_jp_compass_pc=new SettingItem();
//					 item_jp_compass_correct=new SettingItem();
            item_jp_manual_brake = new SettingItem();
            item_jp_auto_park = new SettingItem();

            settingList_display = new ArrayList<ISettingItem>();
            menuSetting_display = new MenuItem();

            settingList_car_light = new ArrayList<ISettingItem>();
            menuSetting_car_light = new MenuItem();

            List_door_lock = new ArrayList<ISettingItem>();
            menuSetting_door_lock = new MenuItem();

            settingList_engine_close = new ArrayList<ISettingItem>();
            menuSetting_engine_close = new MenuItem();

            settingList_save_assist = new ArrayList<ISettingItem>();
            menuSetting_save_assist = new MenuItem();

            settingList_park = new ArrayList<ISettingItem>();
            menuSetting_park = new MenuItem();
        }
        item_Language.setItemTitle(getStr(R.string.hw_gm_private_language));
        item_Language.setItemDialogStr(str_language);

        item_jp_unit.setItemTitle(getStr(R.string.bnr_jp_unit));
        item_jp_unit.setItemDialogStr(str_jp_unit);

        item_jp_trip.setItemTitle(getStr(R.string.bnr_jp_trip));
        item_jp_trip.setItemDialogStr(str_jp_trip);

        item_jp_temp.setItemTitle(getStr(R.string.bnr_jp_temp));
        item_jp_temp.setItemDialogStr(str_jp_temp);

        item_jp_oil.setItemTitle(getStr(R.string.bnr_jp_oil));
        item_jp_oil.setItemDialogStr(str_jp_oil);

        item_jp_press.setItemTitle(getStr(R.string.bnr_jp_press));
        item_jp_press.setItemDialogStr(str_jp_press);

        item_jp_light_close_delay.setItemTitle(getStr(R.string.bnr_jp_light_close_delay));
        item_jp_light_close_delay.setItemDialogStr(str_jp_light_close_delay);

        item_jp_near_light_on.setItemTitle(getStr(R.string.bnr_jp_near_light_on));
        item_jp_near_light_on.setItemDialogStr(str_jp_near_light_on);

        item_jp_lock_light_twinkle.setItemTitle(getStr(R.string.bnr_jp_lock_light_twinkle));
        item_jp_lock_light_twinkle.setItemDialogStr(str_jp_lock_light_twinkle);

        item_jp_day_drive_light.setItemTitle(getStr(R.string.bnr_jp_day_drive_light));
        item_jp_day_drive_light.setItemDialogStr(str_jp_day_drive_light);

        item_jp_turn_assist.setItemTitle(getStr(R.string.bnr_jp_turn_assist));
        item_jp_turn_assist.setItemDialogStr(str_jp_turn_assist);

        item_jp_boot_wiper_auto_light.setItemTitle(getStr(R.string.bnr_jp_boot_wiper_auto_light));
        item_jp_boot_wiper_auto_light.setItemDialogStr(str_jp_boot_wiper_auto_light);

        item_jp_boot_auto_swim_light.setItemTitle(getStr(R.string.bnr_jp_boot_auto_swim_light));
        item_jp_boot_auto_swim_light.setItemDialogStr(str_jp_boot_auto_swim_light);

        item_jp_rear_mirror.setItemTitle(getStr(R.string.bnr_jp_rear_mirror));
        item_jp_rear_mirror.setItemDialogStr(str_jp_rear_mirror);

        item_jp_light_sensity.setItemTitle(getStr(R.string.bnr_jp_light_sensity));
        item_jp_light_sensity.setItemDialogStr(str_jp_light_sensity);

        item_jp_lock_boot_light.setItemTitle(getStr(R.string.bnr_jp_lock_boot_light));
        item_jp_lock_boot_light.setItemDialogStr(str_jp_lock_boot_light);

        item_jp_auto_door_lock.setItemTitle(getStr(R.string.bnr_jp_auto_door_lock));
        item_jp_auto_door_lock.setItemDialogStr(str_jp_auto_door_lock);

        item_jp_lev_car_auto_unlock.setItemTitle(getStr(R.string.bnr_jp_lev_car_auto_unlock));
        item_jp_lev_car_auto_unlock.setItemDialogStr(str_jp_lev_car_auto_unlock);

        item_jp_twinkle_light_door_lock.setItemTitle(getStr(R.string.bnr_jp_lock_light_twinkle));
        item_jp_twinkle_light_door_lock.setItemDialogStr(str_jp_twinkle_light_door_lock);


        item_jp_atmosphere_light.setItemTitle(getStr(R.string.bnr_jp_atmosphere_light));
        item_jp_atmosphere_light.setItemDialogStr(str_jp_atmosphere_light);

        item_jp_press_key_unlock.setItemTitle(getStr(R.string.bnr_jp_press_key_unlock));
        item_jp_press_key_unlock.setItemDialogStr(str_jp_press_key_unlock);

        item_jp_no_keyin.setItemTitle(getStr(R.string.bnr_jp_no_keyin));
        item_jp_no_keyin.setItemDialogStr(str_jp_no_keyin);

        item_jp_elec_rear_door_w.setItemTitle(getStr(R.string.bnr_jp_elec_rear_door_w));
        item_jp_elec_rear_door_w.setItemDialogStr(str_jp_elec_rear_door_w);

        item_jp_sound_w_lock.setItemTitle(getStr(R.string.bnr_jp_sound_w_lock));
        item_jp_sound_w_lock.setItemDialogStr(str_jp_sound_w_lock);

        item_jp_remote_boot.setItemTitle(getStr(R.string.bnr_jp_remote_boot));
        item_jp_remote_boot.setItemDialogStr(str_jp_remote_boot);

        item_jp_remote_unlock.setItemTitle(getStr(R.string.bnr_jp_remote_unlock));
        item_jp_remote_unlock.setItemDialogStr(str_jp_remote_unlock);

        item_jp_engine_light_close_delay.setItemTitle(getStr(R.string.bnr_jp_engine_light_close_delay));
        item_jp_engine_light_close_delay.setItemDialogStr(str_jp_engine_light_close_delay);

        item_jp_engine_close_power_delay.setItemTitle(getStr(R.string.bnr_jp_engine_close_power_delay));
        item_jp_engine_close_power_delay.setItemDialogStr(str_jp_engine_close_power_delay);

        item_jp_car_auto_chair_heat.setItemTitle(getStr(R.string.bnr_jp_car_auto_chair_heat));
        item_jp_car_auto_chair_heat.setItemDialogStr(str_jp_car_auto_chair_heat);

        item_jp_remote_boot_sound.setItemTitle(getStr(R.string.bnr_jp_remote_boot_sound));
        item_jp_remote_boot_sound.setItemDialogStr(str_jp_remote_boot_sound);

        item_jp_radar_park.setItemTitle(getStr(R.string.bnr_jp_radar_park));
        item_jp_radar_park.setItemDialogStr(str_jp_radar_park);

        item_jp_front_parks_volumn.setItemTitle(getStr(R.string.bnr_jp_front_parks_volumn));
        item_jp_front_parks_volumn.setItemDialogStr(str_jp_front_parks_volumn);

        item_jp_rear_parks_volumn.setItemTitle(getStr(R.string.bnr_jp_rear_parks_volumn));
        item_jp_rear_parks_volumn.setItemDialogStr(str_jp_rear_parks_volumn);

        item_jp_radar_park_assist.setItemTitle(getStr(R.string.bnr_jp_radar_park_assist));
        item_jp_radar_park_assist.setItemDialogStr(str_jp_radar_park_assist);

        item_jp_park_v_park_dynamic_line.setItemTitle(getStr(R.string.bnr_jp_park_v_park_dynamic_line));
        item_jp_park_v_park_dynamic_line.setItemDialogStr(str_jp_park_v_park_dynamic_line);

        item_jp_park_v_park_static_line.setItemTitle(getStr(R.string.bnr_jp_park_v_park_static_line));
        item_jp_park_v_park_static_line.setItemDialogStr(str_jp_park_v_park_static_line);

        item_jp_lamp_boot_assist.setItemTitle(getStr(R.string.bnr_jp_lamp_boot_assist));
        item_jp_lamp_boot_assist.setItemDialogStr(str_jp_lamp_boot_assist);

        item_jp_front_crash_warm.setItemTitle(getStr(R.string.bnr_jp_front_crash_warm));
        item_jp_front_crash_warm.setItemDialogStr(str_jp_front_crash_warm);

        item_jp_front_crash_w_auto_park.setItemTitle(getStr(R.string.bnr_jp_front_crash_w_auto_park));
        item_jp_front_crash_w_auto_park.setItemDialogStr(str_jp_front_crash_w_auto_park);

        item_jp_line_depart_warn.setItemTitle(getStr(R.string.bnr_jp_line_depart_warn));
        item_jp_line_depart_warn.setItemDialogStr(str_jp_line_depart_warn);

        item_jp_line_deepart_correct.setItemTitle(getStr(R.string.bnr_jp_line_deepart_correct));
        item_jp_line_deepart_correct.setItemDialogStr(str_jp_line_deepart_correct);

        item_jp_blind_warn.setItemTitle(getStr(R.string.bnr_jp_blind_warn));
        item_jp_blind_warn.setItemDialogStr(str_jp_blind_warn);

        item_jp_wiper_rainfull.setItemTitle(getStr(R.string.bnr_jp_wiper_rainfull));
        item_jp_wiper_rainfull.setItemDialogStr(str_jp_wiper_rainfull);

        if (item_jp_manual_brake.getItemTitle().equals("null")) {
            item_jp_manual_brake.setItemTitle(getStr(R.string.bnr_jp_brake_title));
            item_jp_manual_brake.setItemDialogStr(str_jp_manual_brake);
            item_jp_manual_brake.setValueVisible(false);
        }

        item_jp_auto_park.setItemTitle(getStr(R.string.bnr_jp_auto_park));
        item_jp_auto_park.setItemDialogStr(str_jp_auto_park);

        settingList_display.clear();
        settingList_display = addToSettingItem(settingList_display, item_Language);
        settingList_display = addToSettingItem(settingList_display, item_jp_unit);
        settingList_display = addToSettingItem(settingList_display, item_jp_trip);
        settingList_display = addToSettingItem(settingList_display, item_jp_temp);
        settingList_display = addToSettingItem(settingList_display, item_jp_oil);
        settingList_display = addToSettingItem(settingList_display, item_jp_press);
        menuSetting_display.setMenuTitle(getStr(R.string.bnr_jp_display));
        menuSetting_display.setSettingItem(settingList_display);
        allMenu = addToMenu(allMenu, menuSetting_display);
        //=============================================
        settingList_car_light.clear();
        settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
        settingList_car_light = addToSettingItem(settingList_car_light, item_jp_near_light_on);
        settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
        settingList_car_light = addToSettingItem(settingList_car_light, item_jp_day_drive_light);
        settingList_car_light = addToSettingItem(settingList_car_light, item_jp_turn_assist);
        settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_wiper_auto_light);
        settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_auto_swim_light);
        settingList_car_light = addToSettingItem(settingList_car_light, item_jp_rear_mirror);
        settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_sensity);
        settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_boot_light);
        menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
        menuSetting_car_light.setSettingItem(settingList_car_light);
        allMenu = addToMenu(allMenu, menuSetting_car_light);
        //=============================================
        List_door_lock.clear();
        List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_door_lock);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_twinkle_light_door_lock);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_atmosphere_light);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_elec_rear_door_w);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_boot);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_unlock);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_car_auto_chair_heat);
        List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_boot_sound);

        menuSetting_door_lock.setMenuTitle(getStr(R.string.bnr_jp_car_door_lock));
        menuSetting_door_lock.setSettingItem(List_door_lock);
        allMenu = addToMenu(allMenu, menuSetting_door_lock);
        //============================================================
        settingList_engine_close.clear();
        settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_engine_light_close_delay);
        settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_engine_close_power_delay);

        menuSetting_engine_close.setMenuTitle(getStr(R.string.bnr_jp_engine_close));
        menuSetting_engine_close.setSettingItem(settingList_engine_close);
        allMenu = addToMenu(allMenu, menuSetting_engine_close);
        //=========================================================
        settingList_save_assist.clear();
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park_assist);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_static_line);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_lamp_boot_assist);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_crash_warm);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_crash_w_auto_park);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_depart_warn);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_deepart_correct);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_blind_warn);
        settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_wiper_rainfull);

        menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
        menuSetting_save_assist.setSettingItem(settingList_save_assist);
        allMenu = addToMenu(allMenu, menuSetting_save_assist);
        //===================================================
        settingList_park.clear();
        settingList_park = addToSettingItem(settingList_park, item_jp_manual_brake);
        settingList_park = addToSettingItem(settingList_park, item_jp_auto_park);

        menuSetting_park.setMenuTitle(getStr(R.string.bnr_jp_park));
        menuSetting_park.setSettingItem(settingList_park);
        allMenu = addToMenu(allMenu, menuSetting_park);

//				 item_jp_jp_compass_pc=new SettingItem();
//				 item_jp_compass_correct=new SettingItem();

    }


    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        try {
            if (iSettingItem.getItemTitle().equals(getStr(R.string.raise_hd_launguage_mode))) {
                //	item_launguage_mode.setItemIndex(which);
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCanbusData, 0);
            } else if (iSettingItem.getItemTitle().subSequence(0, 4).equals(getStr(R.string.bnr_jp_brake_title))) {
                item_jp_manual_brake.setItemIndex(which);
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
                NotifyUI(mCanbusData, 0);
            }
        } catch (Exception e) {
            // TODO: handle exception
        }


    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickLeft(iSettingItem);

//			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//			NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickRight(iSettingItem);

//			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//			NotifyUI(mCanbusData, 0);
    }

    public ArrayList<IMenuItem> getMenuItemList() {

        return allMenu;
    }

    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
//					byte cmdArr[]=new byte [0x05];
//					for(int i=0;i<cmdArr.length;i++) {
//						cmdArr[i]=0x00;
//					}
//					cmdArr[0]=(byte) 0xC6;
//					cmdArr[1]=0x03;
//					cmdArr[2]=0x40;
//					cmdArr[3]=0x00;
//					cmdArr[4]=0x00;
            switch (v.getId()) {
                case R.id.camera_change:

                    break;
//					case R.id.crtl_360_front:    // 标准模式
//						cmdArr[3]=0x00;
//						sendCmdToCan(cmdArr, cmdArr.length);
//						break;
//						case R.id.crtl_360_rear://广角模式
//							cmdArr[3]=0x01;
//							sendCmdToCan(cmdArr, cmdArr.length);
//						break;
//					case R.id.crtl_360_left: //俯角模式
//						cmdArr[3]=0x02;
//						sendCmdToCan(cmdArr, cmdArr.length);
//						break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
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
                Log.i(TAG, "dismiss ctrl icon");
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;

                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                camera_close = null;
                break;
        }
    }

    @Override
    public void RequestEvery200ms() {
        super.RequestEvery200ms();
        if (mbackCarStatus == START) {
            sendStringCmd("900429000000");
        }
    }


    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    class EqPageOnClick implements OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[0x04];
            data[0] = (byte) 0x84;
            data[1] = (byte) 0x02;

            switch (v.getId()) {
                case R.id.tv_on_off_temp:
                    data[2] = 0x01;
                    if (mEqDataInfo.m_bOnOffTemp == 0) {
                        data[3] = 0x01;
                    } else {
                        data[3] = 0x00;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_reset_eq:
                    data[2] = 0x08;
                    data[3] = (byte) 0xAA;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_add:
                    if (mEqDataInfo.m_bTre >= 0x13) {
                        data[3] = (byte) 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre + 1);
                    }
                    data[2] = 0x06;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre <= 1) {
                        data[3] = mEqDataInfo.m_bMinTre;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                    }
                    data[2] = 0x06;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid >= 0x13) {
                        data[3] = 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid + 1);
                    }
                    data[2] = 0x07;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid <= 1) {
                        data[3] = mEqDataInfo.m_bMinMid;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid - 1);
                    }
                    data[2] = 0x07;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass >= 0x13) {
                        data[3] = (byte) 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass + 1);
                    }
                    data[2] = 0x05;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass <= 1) {
                        data[3] = mEqDataInfo.m_bMinBass;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass - 1);
                    }
                    data[2] = 0x05;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_boom_add:
                    break;
                case R.id.btn_boom_sub:
                    break;
                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal <= 1) {
                        data[3] = (byte) mEqDataInfo.m_bMinBalance;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal - 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_up:
                    if (mEqDataInfo.m_bFad <= 1) {
                        data[3] = (byte) mEqDataInfo.m_bMinBalance;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad - 1);
                    }
                    data[2] = 0x03;

                    sendCmdToCan(data, data.length);

                    break;
                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal >= 0x13) {
                        data[3] = (byte) 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal + 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad >= 0x13) {
                        data[3] = (byte) 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad + 1);
                    }
                    data[2] = 0x03;

                    sendCmdToCan(data, data.length);
                    break;

                case R.id.btn_vol_add:
                    data[2] = 0x02;
                    if (mEqDataInfo.m_bCurrVol >= 0x26) {
                        data[3] = 0x26;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol + 1);
//							    Log.i(TAG, "vol add "+data[3] );
                    }
//							Log.i(TAG, "vol "+mEqDataInfo.m_bCurrVol );
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_sub:
                    data[2] = 0x02;
                    if (mEqDataInfo.m_bCurrVol <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol - 1);
//							    Log.i(TAG, "vol sub "+data[3] );
                    }
//							Log.i(TAG, "vol "+mEqDataInfo.m_bCurrVol );
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_SurroundSound:
                    data[0] = (byte) 0xC6;
                    data[1] = 0x02;
                    data[2] = (byte) 0xD1;
                    data[3] = (byte) ((mEqDataInfo.m_bSurroundSound + 1) % 2);
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    data[0] = (byte) 0xC6;
                    data[1] = 0x02;
                    data[2] = (byte) 0xD0;
                    if (mEqDataInfo.m_bSpeedOfLinkage < 3) {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
                        sendCmdToCan(data, data.length);
                    }
                    break;
                case R.id.btn_speed_sub:
                    data[0] = (byte) 0xC6;
                    data[1] = 0x02;
                    data[2] = (byte) 0xD0;
                    if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
                        sendCmdToCan(data, data.length);
                    }
                    break;

                default:
                    break;
            }
        }
    }

    @Override
    public void callBackOnCDClick(View v) {
        // TODO Auto-generated method stub
        super.callBackOnCDClick(v);
        Log.i(TAG, "click cd btn");
        switch (v.getId()) {
            case R.id.btn_play:
                sendStringCmd("C8020200");
                break;
            case R.id.btn_pause:
                sendStringCmd("C8020100");
                break;
            case R.id.btn_pre:
                sendStringCmd("C8020300");
                break;
            case R.id.btn_next:
                sendStringCmd("C8020400");
                break;
            case R.id.btn_seek_up:
                sendStringCmd("C8020600");
                break;
            case R.id.btn_seek_down:
                sendStringCmd("C8020500");
                break;
            case R.id.btn_repeat:
                if (mCanbusData.isCd_cycle()) { //open ->close
                    sendStringCmd("C8020F00");
                } else {
                    sendStringCmd("C8020E00"); //close ->open
                }
                break;
            case R.id.btn_random:
                if (mCanbusData.isCd_ramdom()) { //open ->close
                    sendStringCmd("C8020A00");
                } else {
                    sendStringCmd("C8020900");//close ->open
                }
                break;
        }
    }

    private final int REFRESH_CONTEN = 0;
    Handler dialog_handler = new Handler() {
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case REFRESH_CONTEN:
                    TextView tv_brake_status = (TextView) view_dialog.findViewById(R.id.tv_brake_status);
                    switch (mCanbusData.getBrake_status()) {
                        case 0:
                            tv_brake_status.setText(R.string.bnr_jp_ser_err);
                            break;
                        case 1:
                            tv_brake_status.setText(R.string.bnr_jp_ser_brake_no_ser);
                            break;
                        case 2:
                            tv_brake_status.setText(R.string.bnr_jp_brake_back);
                            break;
                        case 3:
                            tv_brake_status.setText(R.string.bnr_jp_brake_exit_ser);
                            break;
                        case 4:
                            tv_brake_status.setText(R.string.bnr_jp_brake_reset);
                            break;
                        case 5:
                            tv_brake_status.setText(R.string.bnr_jp_ser_err_null);
                            break;
                        case 6:
                            tv_brake_status.setText(R.string.bnr_jp_init_ser);
                            break;
                        case 7:
                            tv_brake_status.setText(R.string.bnr_jp_invalid_status);
                            break;
                    }

            }

        }

        ;
    };
    private AlertDialog mAlertDialog = null;
    private View view_dialog = null;

    private void BrakeDialog() {
        dialog_handler.sendEmptyMessage(REFRESH_CONTEN);
        view_dialog = View.inflate(CanApp.GetInstance().getApplicationContext(), R.layout.bnr_jeep_brake, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
        builder.setTitle(getStr(R.string.bnr_jp_brake_title));
        builder.setView(view_dialog);
        builder.setPositiveButton(R.string.bnr_jp_yes, new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub

            }
        });
        builder.setNeutralButton(R.string.bnr_jp_no, new OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub

            }
        });
        builder.setNegativeButton(R.string.bnr_jp_exit, new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub

            }
        });

        builder.show();
    }
}
