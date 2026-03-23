/**
 *
 */
package com.hcn.autocan.oudi.swm;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * 欧迪_华晨斯威X7串口通讯协议20210104V1.pdf
 */
public class OD_SWM_Decoder extends CanDataBaseDecorder {

    String TAG = MyContants.TAG + "OD_SWM_Decoder->";
    int[][] Menu = {
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo },
            {R.drawable.can_panorama, R.string.raz_chAn_cam },
    };

    int[][] Menu_GO5 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo },
            {R.drawable.can_panorama, R.string.raz_chAn_cam },
    };

    int[] AIR_INVISIBLE_ID = {
    		R.id.air_set_right_heat,
			R.id.air_set_left_heat,
            R.id.air_set_dual,
            R.id.air_set_auto,
            R.id.air_set_ac_max,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_up,
            R.id.air_set_wind_down,
    };
    private FrontRadarWindow mFrontRadarView = null;
    protected CanAirWindowDisp mAirView = null;
    private OD_SWM_Data mCanbusData;
    private IAir air_obj;
    private RadarOnClick mRadarOnClick = null;
    /**
     * @param mContext
     */
    public OD_SWM_Decoder(Context mContext) {
        super(mContext);
        // TODO Auto-generated constructor stub
        mCanbusData = (OD_SWM_Data) getCanbusData();

        air_obj = new AIR();
        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout,
                this);

            mRadarVedioView.SetRadarDisplay(0, true);
            mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
            mRadarOnClick = new ChangAnRadarOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);

            mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl = (LinearLayout) mRadarVedioView
                                    .getLayout().findViewById(R.id.layout_360_ctrl);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            layout_360_ctrl = null;
                            imgv = (ImageButton) mRadarVedioView.getLayout()
                                    .findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);
                            ImageButton camera_close = (ImageButton) mRadarVedioView
                                    .getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE);
                            camera_close = null;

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

        mHandler.sendEmptyMessage(UPDATE_UI);
        initSetting();
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        sendStringCmd("810101");
        sendStringCmd("90017F");
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new OD_SWM_Data();
            return mCanbusData;
        }
        return mCanbusData;
    }

    private byte[] airArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x02:
                if (pData[2] == 0x15 || pData[2] == 0x16) {
                    if (pData[2] == 0x15) {
                        goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_ADD);
                    }

                    if (pData[2] == 0x16) {
                        goToOffset(pData[3] & 0xff, OpandoraKeyIndex.KEY_VOL_DEC);
                    }

                    return false;
                }
                ReadKeyInfo(pData, size);
                break;
            case 0x03:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x22:
                ReadRearRadar(pData, size);
                break;
            case 0x23:
                ReadFrontRadar(pData, size);
                break;
            case 0x0A:
                readAngleInfo(pData);
                break;
            case 0x04:
                Read360Info(pData, size);
                readCarInfo(pData, size);
                readSettingInfo(pData,size);
                break;
            case 0x06:
                ReadDoorInfo(pData, size);
                break;
            case 0x40:
                readCarInfo(pData, size);
                break;
            case (byte) 0x7F:
                updateVersionInfo(mCanbusData, pData, size);
                break;
        }
        return false;
    }

    private void readSettingInfo(byte[] pData, int size) {
        try {
            item0x0a.setItemIndex(Util.getData(pData[11],7));
            item0x0b.setItemIndex(Util.getData(pData[11],6));
            item0x0c.setItemIndex(Util.getData(pData[11],0,3));
            item0x0d.setItemIndex(Util.getData(pData[12],2));
            item0x0e.setItemIndex(Util.getData(pData[12],1));
            item0x0f.setItemIndex(Util.getData(pData[12],0));
            item0x10.setShowValue(Util.get1byteToShort(pData[13])+"");
            item0x11.setItemIndex(Util.getData(pData[12],5));
            item0x12.setItemIndex(Util.getData(pData[12],4));
            item0x13.setShowValue(Util.get1byteToShort(pData[14])+"");
            item0x14.setShowValue(Util.get1byteToShort(pData[15])+"");
        }catch (Exception e){
            e.printStackTrace();
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    /**
     * 倒车时 不处理。非倒车时 主动进入倒车。
     *
     * @param pData
     * @param size
     */
    private void Read360Info(byte[] pData, int size) {

        mCanbusData.setFlag_360(Util.getData(pData[2],7)==1);
        if(mCanbusData.isFlag_360()){
            handle360Video(true);
        }else{
            handle360Video(false);
        }

        mCanbusData.setFlag_mid_high_3d_disp(Util.getData(pData[2],6)==1);
        mCanbusData.setFlag_line(Util.getData(pData[2],5)==1);
        mCanbusData.setFlag_single_backcar(Util.getData(pData[2],4)==1);
        mCanbusData.setPerspective(Util.getData(pData[2],0,1));

        //可能长度越界
        try {
            if (Util.getData(pData[3],1) == 1) {
                handleRightVideo(true);
            }else {
                handleRightVideo(false);
            }
            mCanbusData.setFlag_switch_360(Util.getData(pData[10],0,7) == 1);
        }catch (Exception e){
            e.printStackTrace();
        }
        mHandler.sendEmptyMessage(UPDATE_UI);
    }

    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }
    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    ISettingItem item0x0a = new SettingItem();
    ISettingItem item0x0b = new SettingItem();
    ISettingItem item0x0c = new SettingItem();
    ISettingItem item0x0d = new SettingItem();
    ISettingItem item0x0e = new SettingItem();
    ISettingItem item0x0f = new SettingItem();
    ISettingItem item0x10 = new SettingItem();
    ISettingItem item0x11 = new SettingItem();
    ISettingItem item0x12 = new SettingItem();
    ISettingItem item0x13 = new SettingItem();
    ISettingItem item0x14 = new SettingItem();

    private void initSetting() {
        item0x0a.setItemTitle("G05 "+getStr(R.string.hw_haval_mirror));
        String[][] str0x0a = {
                {getStr(R.string.OFF),getStr(R.string.ON)},
                {"C6020A00","C6020A01"}
        };
        item0x0a.setItemDialogStr(str0x0a);

        item0x0b.setItemTitle("G05 "+getStr(R.string.turning_strength));
        String[][] str0x0b = {
                {getStr(R.string.Comfort),getStr(R.string.sports)},
                {"C6020b00","C6020b01"}
        };
        item0x0b.setItemDialogStr(str0x0b);

        item0x0c.setItemTitle("G05 "+getStr(R.string.accompany_home_time_set));
        String[][] str0x0c = {
                {getStr(R.string.OFF),"15s","30s","45s","60s"},
                {"C6020c00","C6020c01","C6020c02","C6020c03","C6020c04"}
        };
        item0x0c.setItemDialogStr(str0x0c);

        item0x0d.setItemTitle(getStr(R.string.power_mode));
        String[][] str0x0d = {
                {getStr(R.string.str_electric_priority),getStr(R.string.str_Hybrid_blend)},
                {"C6020d00","C6020d01"}
        };
        item0x0d.setItemDialogStr(str0x0d);

        item0x0e.setItemTitle(getStr(R.string.str_power_saving_mode));
        String[][] str0x0e = {
                {getStr(R.string.str_smart_power_protection),getStr(R.string.str_forced_protection)},
                {"C6020e00","C6020e01"}
        };
        item0x0e.setItemDialogStr(str0x0e);

        item0x0f.setItemTitle(getStr(R.string.energy_recycle_strength));
        String[][] str0x0f = {
                {getStr(R.string.BYD_Standard),getStr(R.string.relatively_strong)},
                {"C6020f00","C6020f01"}
        };
        item0x0f.setItemDialogStr(str0x0f);

        item0x10.setItemTitle(getStr(R.string.soc_setting));
        item0x10.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item0x10.setShowValue("0");

        item0x11.setItemTitle(getStr(R.string.str_vehicle_discharging_to_appliances));
        String[][] str0x11 = {
                {getStr(R.string.OFF),getStr(R.string.ON)},
                {"C6021100","C6021101"}
        };
        item0x11.setItemDialogStr(str0x11);

        item0x12.setItemTitle(getStr(R.string.start_generator));
        String[][] str0x12 = {
                {getStr(R.string.OFF),getStr(R.string.ON)},
                {"C6021200","C6021201"}
        };
        item0x12.setItemDialogStr(str0x12);

        item0x13.setItemTitle(getStr(R.string.str_duration_of_single_discharge_h));
        item0x13.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item0x13.setShowValue("0");

        item0x14.setItemTitle(getStr(R.string.str_duration_of_single_discharge_m));
        item0x14.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item0x14.setShowValue("0");

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SWM_G05){
            settingList = addToSettingItem(settingList, item0x0a);
            settingList = addToSettingItem(settingList, item0x0b);
            settingList = addToSettingItem(settingList, item0x0c);
        }else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SWM_DAHU){
            settingList = addToSettingItem(settingList, item0x0d);
            settingList = addToSettingItem(settingList, item0x0e);
            settingList = addToSettingItem(settingList, item0x0f);
            settingList = addToSettingItem(settingList, item0x10);
            settingList = addToSettingItem(settingList, item0x11);
            settingList = addToSettingItem(settingList, item0x12);
            settingList = addToSettingItem(settingList, item0x13);
            settingList = addToSettingItem(settingList, item0x14);
        }

        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }



    ArrayList<ICarInfoItem> myCarInfoList = new ArrayList<>();
    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }
    ICarInfoItem itemSpeed = new CarInfoItem();
    ICarInfoItem itemRPM = new CarInfoItem();
    ICarInfoItem itemTotalTrip = new CarInfoItem();
    ICarInfoItem itemTotalContinueTrip = new CarInfoItem();
    ICarInfoItem itemHEVRemainingRange = new CarInfoItem();
    ICarInfoItem itemPureElectricRemainingRange = new CarInfoItem();
    ICarInfoItem itemFuelConsumption = new CarInfoItem();
    ICarInfoItem itemElectricityConsumption = new CarInfoItem();
    ICarInfoItem itemCurrentCharge = new CarInfoItem();
    CarInfoItem itemDischargePower = new CarInfoItem();
    CarInfoItem itemDischargeCapacity = new CarInfoItem();
    private void readCarInfo(byte[] pData, int size){
        if (pData[0] == 0x04){
            try {
                itemSpeed.setTitle(getStr(R.string.HWN_InstantSpeed));
                itemSpeed.setValue((pData[4]&0xff)+"km/h");
                if(!myCarInfoList.contains(itemSpeed)){
                    myCarInfoList.add(itemSpeed);
                }
                itemRPM.setTitle(getStr(R.string.ODB_Enginespeed));
                itemRPM.setValue(Util.get2byteToInt(pData[5],pData[6])+"rpm");
                if(!myCarInfoList.contains(itemRPM)){
                    myCarInfoList.add(itemRPM);
                }
                itemTotalTrip.setTitle(getStr(R.string.raise_total_trip));
                itemTotalTrip.setValue(Util.get3byteToInt(pData[7],pData[8],pData[9])+"KM");
                if(!myCarInfoList.contains(itemTotalTrip)){
                    myCarInfoList.add(itemTotalTrip);
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        } else if ((pData[0]&0xff) == 0x40) {
            itemTotalContinueTrip.setTitle(getStr(R.string.RangeTotalXuHang));
            itemTotalContinueTrip.setValue(Util.get2byteToInt(pData[3],pData[2])+"km");
            if (!myCarInfoList.contains(itemTotalContinueTrip)) {
                myCarInfoList.add(itemTotalContinueTrip);
            }

            itemHEVRemainingRange.setTitle(getStr(R.string.HEV_remaining_range));
            itemHEVRemainingRange.setValue(Util.get2byteToInt(pData[5],pData[4])+"km");
            if (!myCarInfoList.contains(itemHEVRemainingRange)) {
                myCarInfoList.add(itemHEVRemainingRange);
            }
            itemPureElectricRemainingRange.setTitle(getStr(R.string.pure_electric_remaining_range));
            itemPureElectricRemainingRange.setValue(Util.get2byteToInt(pData[7],pData[6])+"km");
            if (!myCarInfoList.contains(itemPureElectricRemainingRange)) {
                myCarInfoList.add(itemPureElectricRemainingRange);
            }
            itemFuelConsumption.setTitle(getStr(R.string.fuel_per_100km));
            itemFuelConsumption.setValue(String.format("%.1f",(pData[8]&0xff)*0.1f)+"L");
            if (!myCarInfoList.contains(itemFuelConsumption)) {
                myCarInfoList.add(itemFuelConsumption);
            }
            itemElectricityConsumption.setTitle(getStr(R.string.electric_consumption_per_100_km));
            itemElectricityConsumption.setValue(String.format("%.1f",(pData[9]&0xff)*0.1f)+"kw/h");
            if (!myCarInfoList.contains(itemElectricityConsumption)) {
                myCarInfoList.add(itemElectricityConsumption);
            }

            itemCurrentCharge.setTitle(getStr(R.string.mp_text12));
            itemCurrentCharge.setValue((pData[10]&0xff)+"%");
            if (!myCarInfoList.contains(itemCurrentCharge)) {
                myCarInfoList.add(itemCurrentCharge);
            }

            itemDischargePower.setTitle(getStr(R.string.discharge_power));
            itemDischargePower.setValue(String.format("%.1f",(pData[11]&0xff)*0.1f)+"kw");
            if (!myCarInfoList.contains(itemDischargePower)) {
                myCarInfoList.add(itemDischargePower);
            }
            itemDischargeCapacity.setTitle(getStr(R.string.discharge_capacity));
            itemDischargeCapacity.setValue(String.format("%.1f",(pData[12]&0xff)*0.1f)+"kw.h");
            if (!myCarInfoList.contains(itemDischargeCapacity)) {
                myCarInfoList.add(itemDischargeCapacity);
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, 0);

    }

    /**
     * @param pData
     * @param size
     */
    private void ReadFrontRadar(byte[] pData, int size) {

        mRadarVedioView.mFrontLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mFrontRight = getRadarLevel(pData[5]);
        mFrontRadarView.mFrontLeft = getRadarLevel(pData[2]);
        mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3]);
        mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4]);
        mFrontRadarView.mFrontRight = getRadarLevel(pData[5]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadRearRadar(byte[] pData, int size) {
        mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
        mFrontRadarView.mRearLeft = getRadarLevel(pData[2]);
        mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3]);
        mFrontRadarView.mRearMidRight = getRadarLevel(pData[4]);
        mFrontRadarView.mRearRight = getRadarLevel(pData[5]);

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }

    }

    int old_outdoor_data = 0;
    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2],7));
        air_obj.AC(Util.getData(pData[2], 6));

        if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);
        } else {
            air_obj.cycleMode(2);
        }
        air_obj.autoMode(Util.getData(pData[2], 4));

        if(Util.getData(pData[2], 2)==1) {
            air_obj.ACMax(2);
        }else{
            air_obj.ACMax(0);
        }

        air_obj.frontDisFog(Util.getData(pData[2],  1));
        air_obj.rearDisFog(Util.getData(pData[2],  0));

        air_obj.windMode(dealWindMode(Util.getData(pData[3],5,7)));

        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3],0,3));

        if (air_obj.getWind_level() > 0) {
            air_obj.airPower(1);
        } else {
            air_obj.airPower(0);
        }

        air_obj.setLeftTemp(dealTemp(pData[4]));
        air_obj.setRightTemp(dealTemp(pData[5]));

        if (CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private String dealTemp(byte data){
        String str_temp="";
        if(data==0x00){
            str_temp="LOW";
        }else if(data==0x20){
            str_temp="HI";
        }else {
            float temp=16.0f+data*0.5f;
            str_temp=temp+ "℃";
        }
        return str_temp;
    }
    /**
     * 0到54 范围 -1 右 1 左
     *
     * @param pData
     */
    private void readAngleInfo(byte[] pData) {

        int eps ;
        int tmpdata;
        int direction = 0;

        tmpdata=Util.get2byteToInt(pData[4],pData[3]);
        if(Util.getData(pData[2],0)==1){
            direction=1;
            tmpdata=tmpdata/10 ;
            eps=(char)tmpdata;
        }else {
            direction=-1;
            tmpdata=tmpdata/10;
            eps=(char)tmpdata;
        }
        // Log.i(TAG, "direction "+direction);
          Log.i(TAG, "angle "+eps);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    // 车门数据有变化才刷新
    int old_door_data;
    private void ReadDoorInfo(byte[] pData, int size) {
        //mDoorView.mFront = Util.getData(pData[2], 0, 0);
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
            if (old_door_data != Util.getData(pData[2], 3, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[2], 3, 7);
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadKeyInfo(byte[] pData, int size) {
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_DOWN;
            case 0x2:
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

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
    }

    @Override
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub

    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SWM_X7){
            return Menu;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SWM_G05 || CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_SWM_DAHU) {
            return Menu_GO5;
        }
        return Menu;
    }

    @Override
    public void TimeChangCallBack() {
        super.TimeChangCallBack();
        sendTimeInfo();
    }
    int old_min=-1;
    private void sendTimeInfo() {
        Calendar mCalendar=Calendar.getInstance();
        byte[] pData = new byte[0x09];
        pData[0] = (byte) 0x85;
        pData[1] = 0x07;
        pData[2] = (byte) (mCalendar.get(Calendar.YEAR) - 2000);
        pData[3] = (byte) (mCalendar.get(Calendar.MONTH) + 1);
        pData[4] = (byte) (mCalendar.get(Calendar.DAY_OF_MONTH));
        pData[5] = (byte) mCalendar.get(Calendar.HOUR);
        int min =mCalendar.get(Calendar.MINUTE);
        pData[6] = (byte) min;
        if(min!=old_min) {
            sendCmdToCan(pData, pData.length);
        }
        old_min= min;

    }

    public void goToOffset(int counter, int keyCode) {
        Log.i(TAG, "offset " + counter + "  keycode " + keyCode);
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    public void handleSWCPress(byte[] pData) {
        if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (pData[2]) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x02:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
            case 0x0B:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x03:
            case 0x0C:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x06:
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
            case 0x14:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x10:
            	mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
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



    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
    }

    @Override
    public void handleSWCPress(int keycode) {
        // TODO Auto-generated method stub

    }


    // 1: 紅2 黃3 。藍2。
    // 2: 紅2 黃3 。藍1。
    // 3 :紅2 黃3 。
    // 4: 紅2 黃2 。
    // 5: 紅2 黃1 。
    // 6: 紅2
    // 7: 紅1
    // 8: 無
    private int getRadarLevel(int data) {
        int radarData = 0;
        radarData = data & 0xff;
        int level = 0;
        if (radarData == 1) {
            level = 7;
        } else if (radarData == 2) {
            level = 5;
        } else if (radarData == 3) {
            level = 3;
        }else if (radarData == 4) {
            level = 1;
        } else {
            level = 8;
        }
        return level;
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
    public void callBackOnClick(View v) {
        // TODO Auto-generated method stub

        super.callBackOnClick(v);

    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);
        byte cmdArr[] = new byte[4];
        cmdArr[0] = (byte) 0xc6;
        cmdArr[1] = 0x02;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.soc_setting))) {
            int showValue = 0;
            cmdArr[2] = 0x10;
            showValue = Integer.parseInt(iSettingItem.getShowValue());
            if (showValue > 0) {
                showValue = showValue - 1;
            }
            cmdArr[3] = (byte) showValue;
            sendCmdToCan(cmdArr, cmdArr.length);
            iSettingItem.setShowValue("" + showValue);
            cmdArr = null;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_duration_of_single_discharge_h))) {
            int showValue = 0;
            cmdArr[2] = 0x13;
            showValue = Integer.parseInt(iSettingItem.getShowValue());
            if (showValue > 0) {
                showValue = showValue - 1;
            }
            cmdArr[3] = (byte) showValue;
            sendCmdToCan(cmdArr, cmdArr.length);
            iSettingItem.setShowValue("" + showValue);
            cmdArr = null;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_duration_of_single_discharge_m))) {
            int showValue = 0;
            cmdArr[2] = 0x14;
            showValue = Integer.parseInt(iSettingItem.getShowValue());
            if (showValue > 0) {
                showValue = showValue - 1;
            }
            cmdArr[3] = (byte) showValue;
            sendCmdToCan(cmdArr, cmdArr.length);
            iSettingItem.setShowValue("" + showValue);
            cmdArr = null;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        byte cmdArr[] = new byte[4];
        cmdArr[0] = (byte) 0xc6;
        cmdArr[1] = 0x02;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.soc_setting))) {
            int showValue = 0;
            cmdArr[2] = 0x10;
            showValue = Integer.parseInt(iSettingItem.getShowValue());
            if (showValue < 70) {
                showValue = showValue + 1;
            }
            cmdArr[3] = (byte) showValue;
            sendCmdToCan(cmdArr, cmdArr.length);
            iSettingItem.setShowValue("" + showValue);
            cmdArr = null;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_duration_of_single_discharge_h))) {
            int showValue = 0;
            cmdArr[2] = 0x13;
            showValue = Integer.parseInt(iSettingItem.getShowValue());
            if (showValue < 23) {
                showValue = showValue + 1;
            }
            cmdArr[3] = (byte) showValue;
            sendCmdToCan(cmdArr, cmdArr.length);
            iSettingItem.setShowValue("" + showValue);
            cmdArr = null;
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_duration_of_single_discharge_m))) {
            int showValue = 0;
            cmdArr[2] = 0x14;
            showValue = Integer.parseInt(iSettingItem.getShowValue());
            if (showValue < 59) {
                showValue = showValue + 1;
            }
            cmdArr[3] = (byte) showValue;
            sendCmdToCan(cmdArr, cmdArr.length);
            iSettingItem.setShowValue("" + showValue);
            cmdArr = null;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte cmdByte[] = new byte[4];
        cmdByte[0] = (byte) 0x8B;
        cmdByte[1] = 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                cmdByte[2] = 0x01;
                break;
            case R.id.air_set_wind_mode:
                cmdByte[2] = 0x10;
                break;
            case R.id.air_set_fornt_heat:
                cmdByte[2] = 0x08;
                break;
            case R.id.air_set_cycle_btn:
                cmdByte[2] = 0x0C;
                break;
            case R.id.air_set_ac:
                cmdByte[2] = 0x0B;
                break;
            case R.id.air_set_back_heat:
                cmdByte[2] = 0x09;
                break;
            case R.id.air_set_fan_add:
                cmdByte[2] = 0x07;
                break;
            case R.id.air_set_fan_dec:
                cmdByte[2] = 0x06;
                break;
            case R.id.air_set_left_t_add:
                cmdByte[2] = 0x03;
                break;
            case R.id.air_set_left_t_dec:
                cmdByte[2] = 0x02;
                break;
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            cmdByte[3] = 0x01;
        } else if (event.getAction() == MotionEvent.ACTION_UP) {
            cmdByte[3] = 0x00;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

        return super.callBackOnTouch(v, event);
    }

    private void dialog(int textId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp
                .GetInstance().getActivity());

        builder.setPositiveButton(R.string.hw_gm_sure, new OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                // TODO Auto-generated method stub

                dialog.dismiss();

            }
        });
        builder.setTitle(textId);
        builder.show();
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements RadarOnClick {

        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub

            switch (v.getId()) {
                case R.id.camera_change:
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("C6020200");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("C6020300");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("C6020400");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("C6020500");
                    break;
                case R.id.crtl_360_left_right:
                    if(mCanbusData.isFlag_mid_high_3d_disp()){
                        sendStringCmd("C6020600");
                    }else {
                        sendStringCmd("C6020601");
                    }
                    break;
                case R.id.crtl_360_vision_set:
                    if(mCanbusData.isFlag_line()){
                        sendStringCmd("C6020700");
                    }else {
                        sendStringCmd("C6020701");
                    }
                    break;
                case R.id.ctrl_360_serven:
                    if(mCanbusData.isFlag_single_backcar()){
                        sendStringCmd("C6020800");
                    }else {
                        sendStringCmd("C6020801");
                    }
                    break;
                case R.id.ctrl_360_eight:
                    if(mCanbusData.isFlag_switch_360()){
                        sendStringCmd("C6020900");
                    }else {
                        sendStringCmd("C6020901");
                    }
                    break;
                case R.id.camera_close:
                    sendStringCmd("C6020000");
                    handle360Video(false);
                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;
    private static final int UPDATE_UI=3;

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DIALOG_SHOW:
                dialog(msg.arg1);
                break;
            case DISMISS_ICON:
                Log.i(TAG, "dismiss ctrl icon");
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout()
                        .findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;

                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(
                        R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView
                        .getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                camera_close = null;
                break;
            case UPDATE_UI:
                Button btn_temp;
                btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                if(mCanbusData.isFlag_mid_high_3d_disp()) {
                    btn_temp.setText(getStr(R.string.landwind_3d)+
                            getStr(R.string.hw_gm_open));
                }else {
                    btn_temp.setText(getStr(R.string.landwind_3d)+
                            getStr(R.string.close));
                }

                btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                if(mCanbusData.isFlag_line()) {
                    btn_temp.setText(getStr(R.string.hw_haval_line)+
                            getStr(R.string.hw_gm_open));
                }else {
                    btn_temp.setText(getStr(R.string.hw_haval_line)+
                            getStr(R.string.close));
                }
                btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
                btn_temp.setTextSize(18);
                if(mCanbusData.isFlag_single_backcar()) {
                    btn_temp.setText(getStr(R.string.single_backcar_view)+
                            getStr(R.string.hw_gm_open));
                }else {
                    btn_temp.setText(getStr(R.string.single_backcar_view)+
                            getStr(R.string.close));
                }
                btn_temp.setVisibility(View.VISIBLE);
                btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_eight);
                btn_temp.setTextSize(18);
                if(mCanbusData.isFlag_switch_360()) {
                    btn_temp.setText(getStr(R.string.switch_360_direction)+
                            getStr(R.string.hw_gm_open));
                }else {
                    btn_temp.setText(getStr(R.string.switch_360_direction)+
                            getStr(R.string.close));
                }
                btn_temp.setVisibility(View.VISIBLE);

                break;
        }
    }
	public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
		if(canActivity == null) {
			return;
		}

		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}else  if (imageID == R.drawable.can_panorama) {
		    sendStringCmd("C6020100");
            handle360Video(true);
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
        if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
	}
}
