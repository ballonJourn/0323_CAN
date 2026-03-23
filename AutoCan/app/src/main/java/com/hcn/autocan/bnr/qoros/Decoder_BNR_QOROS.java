package com.hcn.autocan.bnr.qoros;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.DialogInterface.OnClickListener;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/**
 * 比纳瑞 观致
 *
 * @author lhr
 * 2018-09-30
 */
public class Decoder_BNR_QOROS extends CanDataBaseDecorder {
    private static String TAG = MyContants.TAG + "bnr qoros-->";
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();

    private CanData_BNR_QOROS mCanbusData;
    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_tpms, R.string.str_tpms_title},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }

    public Decoder_BNR_QOROS(Context mContext) {
        super(mContext);
        air_obj = new AIR();

        front_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        front_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_left_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        rear_right_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());
        bk_tpms = new TPMS(CanApp.GetInstance().getApplicationContext());

        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanData_BNR_QOROS();
        }
		mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();
    }

    @Override
    public void RequestData() {
        sendStringCmd("90023200");
        sendStringCmd("90023000");
        sendStringCmd("9002D200");
        sendStringCmd("90022400");
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanData_BNR_QOROS();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;

    private byte[] airInfo=null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x20:
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x21:
                if(!Util.checkDiff(pData,airInfo,pData[0],2)) {
                    return false;
                }
                readAirInfo(pData, size);
                airInfo=pData;
                break;
            case 0x22:
                ReadRadarInfo(pData, size);
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
            case 0x29:
                readAngleInfo(pData[3], pData[2]);
                break;
            case (byte) 0x30:
                ReadVersionInfo(pData, size);
                break;
            case 0x32:
                ReadSettingInfo(pData, size);
                break;
            case (byte) 0xD2:
                ReadTpmsInfo(pData, size);
                break;
            case (byte) 0xD1: // 低配不带右视
                if (mHaveRightVedio  == 0) {
                    break;
                }
                ReadRightVideo(pData, size);
                break;
            case (byte) 0x41: //
                ReadCarOilInfo(pData,size);
                break;
        }
        return false;
    }

    private void readAirInfo(byte[] pData, int size) {
        air_obj.AC(Util.getData(pData[2],6));
        if(Util.getData(pData[2],5) == 1){
            air_obj.cycleMode(1);
        }else {
            air_obj.cycleMode(2);
        }
        air_obj.autoMode(Util.getData(pData[2],3));
        air_obj.dual(Util.getData(pData[2],2));
        air_obj.rearDisFog(Util.getData(pData[2],1));

        air_obj.windMode(dealWindMode(pData[3] & 0xff));
        air_obj.windLevelMax(7);
        air_obj.windLevel(pData[4] & 0xff);
        if( (pData[5] & 0xff) == 0x00){
            air_obj.setLeftTemp("LO");
        }else if( (pData[5] & 0xff) == 0xFF ){
            air_obj.setLeftTemp("HI");
        }else if( (pData[5] & 0xff) >= 0x01 && (pData[5] & 0xff) <= 0x0B ){
            air_obj.setLeftTemp( (pData[5] & 0xff) + 16 + getStr(R.string.Centigrade) );
        }

        if( (pData[6] & 0xff) == 0x00){
            air_obj.setRightTemp("LO");
        }else if( (pData[6] & 0xff) == 0xFF ){
            air_obj.setRightTemp("HI");
        }else if( (pData[6] & 0xff) >= 0x01 && (pData[6] & 0xff) <= 0x0B ){
            air_obj.setRightTemp( (pData[6] & 0xff) + 16 + getStr(R.string.Centigrade) );
        }

        air_obj.leftChairHeat(Util.getData(pData[7],4,7));
        air_obj.rightChairHeat(Util.getData(pData[7],0,3));

        if (CanApp.air_show && (air_obj.getPowerFlag() == 1
                || air_obj.getWind_level() >= 1) ) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private int dealWindMode(int data){
        switch (data){
            case 0x00:
                return MyContants.WM_NULL;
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
        return MyContants.WM_NULL;
    }

    private int old_outdoor_data = 0;

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }
    ArrayList<ICarInfoItem> myCarInfoList =null;
    ICarInfoItem itemOil = new CarInfoItem(); //油箱百分比
    ICarInfoItem itemAverageOil = new CarInfoItem(); //平均油耗
    ICarInfoItem itemRemindMile  = new CarInfoItem(); //剩余里程
    ICarInfoItem itemDistance  = new CarInfoItem(); //行驶里程

    private void ReadCarOilInfo(byte[] pData,int size){
        int data0 = (pData[2] & 0xff);
        if (data0 != old_outdoor_data) {
            int outdoorData = Util.getData(pData[2],0,6);
            String negative = Util.getData(pData[2],7) == 1 ? "-" :"";
            mCanbusData.outdoortemp = negative + String.format("%d", outdoorData)
                    + mServiceContext.getString(R.string.Centigrade);
            Log.d(TAG, "ReadOutTemp: outdoortemp=="+ mCanbusData.outdoortemp );
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = data0;
        }

        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
            myCarInfoList.clear();
        }

        itemOil.setTitle(getStr(R.string.str_fuel_tank_percentage));
        int oilValue = (pData[3] & 0xff) ;
        itemOil.setValue( oilValue + getStr(R.string.xbs_bnbn_unit_bfb));
        if(!myCarInfoList.contains(itemOil)) {
            myCarInfoList.add(itemOil);
        }

        itemAverageOil.setTitle(getStr(R.string.hw_bk_avg_oil));
        float averageOilValue = ((pData[4] & 0xff) * 256 + (pData[5] & 0xff)) * 0.1f;
        itemAverageOil.setValue( averageOilValue + getStr(R.string.L100km));
        if(!myCarInfoList.contains(itemAverageOil)) {
            myCarInfoList.add(itemAverageOil);
        }

        itemRemindMile.setTitle(getStr(R.string.hw_jh_remind_mile));
        int remindMileValue = ((pData[6] & 0xff) * 256 + (pData[7] & 0xff)) ;
        itemRemindMile.setValue( remindMileValue + getStr(R.string.km));
        if(!myCarInfoList.contains(itemRemindMile)) {
            myCarInfoList.add(itemRemindMile);
        }

        itemDistance.setTitle(getStr(R.string.mileage));
        int distanceValue = ( pData[8] & 0xff) * 65536 +  (pData[9] & 0xff) * 256 + (pData[10] & 0xff) ;
        itemDistance.setValue( distanceValue + getStr(R.string.km));
        if(!myCarInfoList.contains(itemDistance)) {
            myCarInfoList.add(itemDistance);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        item_rear_mirror.setItemIndex(Util.getData(pData[2], 7, 7));
        item_welcome_light.setItemIndex(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[3], 0, 3) >= 0 & Util.getData(pData[3], 0, 3) <= 1) {
            item_language.setItemIndex(Util.getData(pData[3], 0, 3));
        }

        if (Util.getData(pData[2], 0, 3) >= 0 && Util.getData(pData[2], 0, 3) <= 0x0C) {
            Log.i(TAG, "follow  value " + Util.getData(pData[2], 0, 3));
            mCanbusData.setFollow_value(Util.getData(pData[2], 0, 3));
            item_follow_home.setShowValue(mCanbusData.getFollow_value() * 5 + "s");
        }
        if (Util.getData(pData[3], 4, 7) >= 0 && Util.getData(pData[3], 4, 7) <= 10) {
            mCanbusData.setMeter_value(Util.getData(pData[3], 4, 7));
            item_meter_light.setShowValue("" + mCanbusData.getMeter_value());
        }
        if (Util.getData(pData[4], 6, 7) >= 0 & Util.getData(pData[4], 6, 7) <= 1) {
            item_distance_unit.setItemIndex(Util.getData(pData[4], 6, 7));
        }

        item_unit_temp.setItemIndex(Util.getData(pData[4], 4, 4));

        if (Util.getData(pData[4], 2, 3) >= 0 & Util.getData(pData[4], 2, 3) <= 2) {
            item_unit_oil.setItemIndex(Util.getData(pData[4], 2, 3));
        }

        if (Util.getData(pData[4], 1, 1) == 0) {
            mCanbusData.setTpms_set_status(0);
        } else {
            mCanbusData.setTpms_set_status(1);
        }
        mHandler.sendEmptyMessage(UPDATE_MSG);

        initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void RequestEvery200ms() {
        super.RequestEvery200ms();
        if (mbackCarStatus == START) {
            sendStringCmd("90022900");
        }
    }

    private static final int DIALOG_SHOW = 1;
    private static final int UPDATE_MSG = 2;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DIALOG_SHOW:
                dialog_demo();
                break;
            case UPDATE_MSG:
                if (view_dialog != null) {
                    TextView tv = (TextView) view_dialog.findViewById(R.id.tv_msg);
                    if (mCanbusData.getTpms_set_status() == 0) {
                        tv.setText(R.string.bnr_gz_tpms_set);
                    } else {
                        tv.setText(R.string.bnr_gz_tpms_end);
                    }
                }
                break;
        }
    }
    private View view_dialog = null;

    private void dialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
        view_dialog = View.inflate(CanApp.GetInstance().getApplicationContext(), R.layout.bnr_gz_dialog, null);
        TextView tv_msg = (TextView) view_dialog.findViewById(R.id.tv_msg);

        if (mCanbusData.getTpms_set_status() == 0) {
            tv_msg.setText(R.string.bnr_gz_tpms_set);
        } else {
            tv_msg.setText(R.string.bnr_gz_tpms_end);
        }

        builder.setView(view_dialog);
        builder.setPositiveButton(R.string.bnr_gz_tpms_reset, new OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                sendStringCmd("C6020901");
                // dialog.dismiss();
            }
        });

        builder.setNegativeButton(R.string.bnr_gz_tpms_exit, new OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub
                dialog.dismiss();
            }
        });
        builder.setTitle(R.string.bnr_gz_unit_tpms_reset);
    }


    private void dialog_demo() {

        view_dialog = View.inflate(CanApp.GetInstance().getApplicationContext(), R.layout.bnr_gz_dialog, null);
        TextView tv_msg = (TextView) view_dialog.findViewById(R.id.tv_msg);

        if (mCanbusData.getTpms_set_status() == 0) {
            tv_msg.setText(R.string.bnr_gz_tpms_set);
        } else {
            tv_msg.setText(R.string.bnr_gz_tpms_end);
        }

        final AlertDialog mDialog = new AlertDialog.Builder(CanApp.GetInstance().getActivity())
                .setPositiveButton(R.string.bnr_gz_tpms_reset, null)
                .setNegativeButton(R.string.bnr_gz_tpms_exit, null)
                .setTitle(R.string.bnr_gz_unit_tpms_reset)
                .setView(view_dialog).create();
        mDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialog) {
                Button positionButton = mDialog.getButton(AlertDialog.BUTTON_POSITIVE);
                Button negativeButton = mDialog.getButton(AlertDialog.BUTTON_NEGATIVE);
                positionButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        sendStringCmd("C6020901");
                    }
                });
                negativeButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        mDialog.dismiss();
                    }
                });
            }
        });

        mDialog.show();
    }

    @Override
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
            if (old_door_data != Util.getData(pData[2], 2, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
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
        mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 4);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 4);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 4);
        mRadarVedioView.mRearRight = getRadarLevel(pData[5], 4);
        mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 4);
        mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 4);
        mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 4);
        mFrontRadarView.mRearRight = getRadarLevel(pData[5], 4);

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
    private void ReadVersionInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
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
        Log.i(TAG, "lhr version " + isoString);
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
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
            	if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE) {
            		  mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                      mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	}else {
            		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF; 
            	}
            	break;
            case 0x04:
            	 if(BTinfo2.bt_status==BTinfo2.CALL_STATE_FREE) {
            		   mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                       mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
            	 }else {
            		 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;  
            	 } 
            	break;
            case 0x05:
           	 mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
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
    private int press_type=-1;
    private int release_type=-1;
    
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
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    @Override
    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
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
        if (mCanbusData.getRightVideo() == 1) {
            CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
            return;
        }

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
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        byte[] mediaArr = new byte[0x08];
        mediaArr[0] = (byte) 0xC3;
        mediaArr[1] = (byte) 0x06;

        if (mTotleIndex >= 99) {
            mTotleIndex = 99;
        }
        mediaArr[2] = (byte) mTotleIndex;
        mediaArr[3] = 0x00;
        mediaArr[4] = Util.LoByte((char) mCurrentIndex);
        mediaArr[5] = Util.HiByte((char) mCurrentIndex);
        mediaArr[6] = (byte) mMinute;
        mediaArr[7] = (byte) mSecond;
        sendCmdToCan(mediaArr, mediaArr.length);
        mediaArr = null;

        byte[] title_arr = new byte[0x23];
        for (int index = 0; index < title_arr.length; index++) {
            title_arr[index] = (byte) 0x00;
        }
        title_arr[0] = (byte) 0xCB;
        title_arr[1] = (byte) 0x21;
        title_arr[2] = 0x02;
        sendSrcCmdByCharSet(title_arr, mTitle, 3, "UTF-16LE");
        title_arr = null;

        byte[] mAlbumArr = new byte[0x23];
        for (int index = 0; index < mAlbumArr.length; index++) {
            mAlbumArr[index] = (byte) 0x00;
        }
        mAlbumArr[0] = (byte) 0xCB;
        mAlbumArr[1] = (byte) 0x21;
        mAlbumArr[2] = 0x03;
        sendSrcCmdByCharSet(mAlbumArr, mAlbum, 3, "UTF-16LE");
        mAlbumArr = null;

        byte[] mArtistArr = new byte[0x23];
        for (int index = 0; index < mArtistArr.length; index++) {
            mArtistArr[index] = (byte) 0x00;
        }
        mArtistArr[0] = (byte) 0xCB;
        mArtistArr[1] = (byte) 0x21;
        mArtistArr[2] = 0x04;
        sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "UTF-16LE");
        mArtistArr = null;

    }

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);

    }

    public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            Log.i(TAG, "cmd str " + cmd);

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
            if (tem.length > srcCmd.length - offset) {
                temp = srcCmd.length - offset;
            } else {
                temp = tem.length;
            }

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
    @Override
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
            if (tem.length > srcCmd.length - offset) {
                temp = srcCmd.length - offset;
            } else {
                temp = tem.length;
            }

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
                sendStringCmd("C0020730");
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
            sendStringCmd("C0020000");
        }
    }

    @Override
    public boolean RadioInfo() {
        byte radioArr[] = new byte[0x06];
        radioArr[0] = (byte) 0xC2;
        radioArr[1] = 0x04;
        radioArr[2] = 0x00;
        //RadioInfoData.RadioInfo_Freq=RadioInfoData.RadioInfo_Freq/10;
        Log.i(TAG, "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);


        if (RadioInfoData.RadioInfo_band < 3) //fm
        {
            radioArr[2] = 0x00;
            radioArr[3] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);

        } else { //am
            radioArr[2] = 0x10;
            radioArr[3] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
            radioArr[4] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);

        }

        radioArr[5] = (byte) RadioInfoData.RadioInfo_FreqNum;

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
    Calendar calendar = Calendar.getInstance();
    GregorianCalendar ca = null;

    private void sendTimeInfo() {
        ContentResolver cv = null;
        String strTimeFormat = null;
        cv = CanApp.GetInstance().getContentResolver();
        strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);
        int timeFormat = 0;
        if (strTimeFormat != null &&strTimeFormat.equals("24")) {
            timeFormat = 0x00;
        } else {
            timeFormat = 1;
        }
        if (time == null) {
            time = new Time();
            ca = new GregorianCalendar();
        }

        time.setToNow();
        byte[] srcCmd = new byte[9];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }

        srcCmd[0] = (byte) 0xC6;
        srcCmd[1] = (byte) 0x07;
        srcCmd[2] = 0x50;
        srcCmd[3] = (byte) ((time.hour & 0x7F) | timeFormat << 7);
        srcCmd[4] = (byte) time.minute;
        srcCmd[5] = (byte) time.second;
        srcCmd[6] = (byte) (calendar.get(Calendar.YEAR) - 2000);
        srcCmd[7] = (byte) (calendar.get(Calendar.MONTH) + 1);
        srcCmd[8] = (byte) calendar.get(Calendar.DATE);

        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }


    ISettingItem item_rear_mirror = null;
    ISettingItem item_welcome_light = null;
    ISettingItem item_follow_home = null;
    ISettingItem item_meter_light = null;
    ISettingItem item_language = null;
    ISettingItem item_distance_unit = null;
    ISettingItem item_unit_temp = null;
    ISettingItem item_unit_oil = null;
    ISettingItem item_tpms_reset = null;
		ISettingItem item_right_vedio=null;

    ArrayList<ISettingItem> settingList = null;

    IMenuItem menuSetting = null;

    String rear_mirror[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6020000", "C6020001"}};
    String welcome_light[][] =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"C6020200", "C6020201"}};
    Object follow_obj[][] =
            {{R.string.golf_Minimum}
                    , {"000000"}};

    Object meter_obj[][] =
            {{R.string.golf_Minimum}
                    , {"000000"}};

    String private_language[][] =
            {{getStr(R.string.hw_gm_private_lang_ch), getStr(R.string.hw_gm_private_lang_eng)}
                    , {"C6020400", "C6020401"}};

    String distance_unit[][] =
            {{getStr(R.string.bnr_gz_unit_kmile), getStr(R.string.bnr_gz_unit_mile)}
                    , {"C6020500", "C6020501"}};

    String unit_temp[][] =
            {{getStr(R.string.bnr_jp_c), getStr(R.string.bnr_jp_f)}
                    , {"C6020700", "C6020701"}};

    String unit_oil[][] =
            {{getStr(R.string.bnr_gz_unit_l_km), getStr(R.string.bnr_gz_unit_mpg), getStr(R.string.bnr_gz_unit_mile_l)}
                    , {"C6020800", "C6020801", "C6020802"}};

    String tpms_reset[][] =
            {{getStr(R.string.bnr_gz_unit_tpms_reset)}
                    , {"C6020901"}};

	String  right_vedio[][]=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	SharedPreferencesUtil mSharedPreferencesUtil = null;
	int mHaveRightVedio = 0;
		private void initSetting() { 
			if(item_rear_mirror==null) {
				item_rear_mirror=new SettingItem(); 
				 item_welcome_light=new SettingItem();  
				
				 item_language=new SettingItem();  
				 item_distance_unit=new SettingItem();  
				 item_unit_temp=new SettingItem();  
				 item_unit_oil=new SettingItem();   
				 item_tpms_reset=new SettingItem();
				 item_right_vedio = new SettingItem();
				 settingList=new ArrayList<ISettingItem>();
            menuSetting = new MenuItem();
        }

        item_rear_mirror.setItemTitle(getStr(R.string.bnr_gz_rear_mirror));
        item_rear_mirror.setItemDialogStr(rear_mirror);

        item_welcome_light.setItemTitle(getStr(R.string.bnr_gz_welcome_light));
        item_welcome_light.setItemDialogStr(welcome_light);

        if (item_follow_home == null) {

            item_follow_home = new SettingItem();
            item_follow_home.setItemDialogObject(follow_obj);
            item_follow_home.setItemTitleRid(R.string.bnr_gz_follow_home);
            item_follow_home.setItemTitle(getStr(R.string.bnr_gz_follow_home));
            item_follow_home.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_follow_home.setShowValue("0");

            item_meter_light = new SettingItem();
            item_meter_light.setItemDialogObject(meter_obj);
            item_meter_light.setItemTitleRid(R.string.bnr_gz_meter_light);
            item_meter_light.setItemTitle(getStr(R.string.bnr_gz_meter_light));
            item_meter_light.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
            item_meter_light.setShowValue("0");
        }

        item_language.setItemTitle(getStr(R.string.hw_gm_private_language));
        item_language.setItemDialogStr(private_language);

        item_distance_unit.setItemTitle(getStr(R.string.bnr_gz_distance_unit));
        item_distance_unit.setItemDialogStr(distance_unit);

        item_unit_temp.setItemTitle(getStr(R.string.bnr_gz_unit_temp));
        item_unit_temp.setItemDialogStr(unit_temp);

        item_unit_oil.setItemTitle(getStr(R.string.bnr_gz_unit_oil));
        item_unit_oil.setItemDialogStr(unit_oil);

        item_tpms_reset.setItemTitle(getStr(R.string.bnr_gz_unit_tpms_reset));
        item_tpms_reset.setItemDialogStr(tpms_reset);
        item_tpms_reset.setItemType(MyContants.SETTING_NO_DIALOG);

			int value = (Integer)mSharedPreferencesUtil.get("bnr_qoros_right_vedio", 0);
			item_right_vedio.setItemDialogStr(right_vedio);
			item_right_vedio.setItemIndex(value);
			mHaveRightVedio = value;
			item_right_vedio.setItemTitle(getStr(R.string.honda_right_video));
			item_right_vedio.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

			settingList.clear(); 
			settingList=addToSettingItem(settingList, item_rear_mirror); 
			settingList=addToSettingItem(settingList, item_welcome_light); 
			settingList=addToSettingItem(settingList, item_follow_home); 
			settingList=addToSettingItem(settingList, item_meter_light); 
			settingList=addToSettingItem(settingList, item_language); 
			settingList=addToSettingItem(settingList, item_distance_unit); 
			settingList=addToSettingItem(settingList, item_unit_temp); 
			settingList=addToSettingItem(settingList, item_unit_oil); 
			settingList=addToSettingItem(settingList, item_tpms_reset);
			settingList=addToSettingItem(settingList, item_right_vedio);

        menuSetting.setMenuTitle(getStr(R.string.raise_hd_set_one));
        menuSetting.setSettingItem(settingList);
        allMenu = addToMenu(allMenu, menuSetting);
    }


    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_gz_unit_tpms_reset))) {
            mHandler.sendEmptyMessage(DIALOG_SHOW);
			}else if (iSettingItem.getItemTitle().equals(getStr(R.string.honda_right_video))) {
				item_right_vedio.setItemIndex(which);
				mSharedPreferencesUtil.put("bnr_qoros_right_vedio", which);
				mHaveRightVedio = which;
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
			}

    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickLeft(iSettingItem);
        int showValue = 0;
        byte cmdArr[] = new byte[4];
        cmdArr[0] = (byte) 0xC6;
        cmdArr[1] = 0x02;
        cmdArr[2] = 0x01;
        cmdArr[3] = 0x00;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_gz_follow_home))) {
//				item_saturation.setShowValue(""+(showValue));
            cmdArr[2] = 0x01;
            showValue = mCanbusData.getFollow_value() - 1;
            if (showValue <= 0) {
                showValue = 0;
            }
            cmdArr[3] = (byte) showValue;
            item_follow_home.setShowValue(showValue * 5 + " s");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_gz_meter_light))) {

            showValue = mCanbusData.getMeter_value() - 1;
            cmdArr[2] = 0x03;
            if (showValue <= 0) {
                showValue = 0;
            }
            cmdArr[3] = (byte) showValue;
            item_meter_light.setShowValue("" + showValue);
        }
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
//			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//			NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickRight(iSettingItem);
        int showValue = 0;
        byte cmdArr[] = new byte[4];
        cmdArr[0] = (byte) 0xC6;
        cmdArr[1] = 0x02;
        cmdArr[2] = 0x00;
        cmdArr[3] = 0x00;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_gz_follow_home))) {
            cmdArr[2] = 0x01;

            showValue = mCanbusData.getFollow_value() + 1;
            if (showValue >= 0x0C) {
                showValue = 0x0C;
            }
            Log.i(TAG, "follow right " + showValue);
            cmdArr[3] = (byte) showValue;
            item_follow_home.setShowValue(showValue * 5 + " s");

        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_gz_meter_light))) {
            cmdArr[2] = 0x03;
            showValue = mCanbusData.getMeter_value() + 1;
            if (showValue >= 10) {
                showValue = 10;
            }
            cmdArr[3] = (byte) showValue;
            item_meter_light.setShowValue("" + showValue);
        }

        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
//			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
//			NotifyUI(mCanbusData, 0);
    }

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {

        return allMenu;
    }

    /**
     * 打开右视：不显示雷达，不显示轨迹。
     * 倒车状态下 则把信号切到AUX。
     * 非倒车状态下，先打开倒车APP，然后切AUX。
     * <p>
     * 退出右视：有雷达的则显示雷达，有轨迹的则显示轨迹。
     * 倒车状态下，将信号切到 倒车信号。
     * 非倒车情况下。如果进入过右视，则退出倒车APP。如果没进入过，则不操作。
     *
     * @param pData
     * @param size
     */
    boolean key_press = false;
    boolean key_release = false;
    int right_v = 0;

    private void ReadRightVideo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        mCanbusData.setRightVideo(Util.getData(pData[3], 7, 7));
        Log.i(TAG, "right video " + mCanbusData.getRightVideo());
        if (mCanbusData.getRightVideo() == 1) //打开右视
        {
            handleRightVideo(true);
        }

        if (mCanbusData.getRightVideo() == 0) {
            handleRightVideo(false);
        }

    }

    @Override
    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    float barTemp;
    int tempTemp;

    private void ReadTpmsInfo(byte[] pData, int size) {
        //左前胎压处理
        Log.i(TAG, "tpms");
        tpmsList.clear();
        //String pressMsg = "";
        front_left_tpms.setPressureStr(dealTheBar(pData[2]) + " KPA");
        front_left_tpms.setTempStr("");
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        if (Util.getData(pData[6], 6, 7) == 1) {
            front_left_tpms.setTyrePressMsg(getStr(R.string.bnr_gz_tpms_err));
        } else {
            front_left_tpms.setTyrePressMsg("");
        }
        //
        tpmsList.add(front_left_tpms);

        //pressMsg = "";
        front_right_tpms.setPressureStr(dealTheBar(pData[3]) + " KPA");
        front_right_tpms.setTempStr("");
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        if (Util.getData(pData[6], 4, 5) == 1) {
            front_right_tpms.setTyrePressMsg(getStr(R.string.bnr_gz_tpms_err));
        } else {
            front_right_tpms.setTyrePressMsg("");
        }
        tpmsList.add(front_right_tpms);

        //pressMsg = "";
        rear_left_tpms.setPressureStr(dealTheBar(pData[4]) + " KPA");
        rear_left_tpms.setTempStr("");
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        if (Util.getData(pData[6], 2, 3) == 1) {
            rear_left_tpms.setTyrePressMsg(getStr(R.string.bnr_gz_tpms_err));
        } else {
            rear_left_tpms.setTyrePressMsg("");
        }
        tpmsList.add(rear_left_tpms);

        //pressMsg = "";
        rear_right_tpms.setPressureStr(dealTheBar(pData[5]) + " KPA");
        rear_right_tpms.setTempStr("");
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        if (Util.getData(pData[6], 0, 1) == 1) {
            rear_right_tpms.setTyrePressMsg(getStr(R.string.bnr_gz_tpms_err));
        } else {
            rear_right_tpms.setTyrePressMsg("");
        }
        tpmsList.add(rear_right_tpms);

        //pressMsg = "";
        bk_tpms.setPressureStr("_._");
        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
        //bk_tpms.setTyrePressMsg(pressMsg);
        tpmsList.add(bk_tpms);

        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);

    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);


        if(canActivity == null ) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());//封装list 显示的fragment 用于配置简单的原车信息
        }
    }

    private float dealTheBar(byte pData) {

        return Util.floatCutOne((float) ((float) Util.get1byteToShort(pData) * 1.37));
    }
//				private float dealTheTemp(byte pData)
//				{
//					return  Util.floatCutOne(Util.get1byteToShort(pData)-40);
//				}

    @Override
    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }
}
