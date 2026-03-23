package com.hcn.autocan.raise.GS;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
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
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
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
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import static android.carsource.McuConstant.K_BACKLIGHT;

public class GS_RaiseDataDecorder extends CanDataBaseDecorder {
    private static final String TAG = "AutoCan_TC_GS";

    int[][] GSMenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir}
    };

    int[][] QZ_EV_MenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air_set, R.string.main_carAir},
            {R.drawable.can_power, R.string.new_energy}
    };

    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;

    public static final int HANDLE_KEY_LONG_INFO = 0x8001;// handler处理CD播放信息刷新
    GS_CanbusData mCanbusData = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    int[] VISIBLE_ID_GS4 = {
            R.id.air_set_air_off_on,
            R.id.air_set_dual,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_rear,
            R.id.air_set_ion,
            R.id.air_set_wind_mode,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int[] INVISIBLE_ID_GS4 = {
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_down_rear,
            R.id.air_set_wind_pall_down_rear,
            R.id.air_set_wind_palle_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_back_heat_rear,
            R.id.air_set_dual_rear,
            R.id.air_set_air_off_on_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_auto_rear,
            R.id.air_set_fornt_heat_rear,
    };

    int[] VISIBLE_ID = {
            R.id.air_set_air_off_on,
            R.id.air_set_dual,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_rear,
            R.id.air_set_ion,
            R.id.air_set_wind_mode,
    };

    int[] INVISIBLE_ID = {
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_down_rear,
            R.id.air_set_wind_pall_down_rear,
            R.id.air_set_wind_palle_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_back_heat_rear,
            R.id.air_set_dual_rear,
            R.id.air_set_air_off_on_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_auto_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    private IAir air_obj;
    private IAir air_obj_rear;
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    public GS_RaiseDataDecorder(Context mContext) {
        super(mContext);
        air_obj = new AIR();
        if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4){
            air_obj.setVisibleID(VISIBLE_ID_GS4);
            air_obj.setInvisibleID(INVISIBLE_ID_GS4);
        }else {
            air_obj.setVisibleID(VISIBLE_ID);
            air_obj.setInvisibleID(INVISIBLE_ID);
        }
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        air_obj_rear = new AIR();
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);

        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        //传祺20款GS4混动版R16, 带全景2功能
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20_GS4_MIX) {
            //全景2与触摸坐标
            mRadarOnClick = new ChangAnRadarOnClick();
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl =  mRadarVedioView.getLayout().findViewById(R.id.layout_backcar_button);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            layout_360_ctrl = null;

                            ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE);
                            imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);

                            Button btn_temp;
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button1);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.arrow_up);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button2);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.arrow_down);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button3);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.arrow_left);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button4);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.arrow_right);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button5);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.ok_en);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button6);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.raise_ford_vertical_parking);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button7);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.raise_ford_parallel_parking);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.backcar_button8);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string._2d_return);

                            myHandler.removeMessages(DISMISS_ICON);
                            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                            break;
                        case MotionEvent.ACTION_MOVE:
                            break;
                        case MotionEvent.ACTION_UP:
                            //发送坐标，原车分辨率1280x720
                            int mX = (int) (event.getX() / 1024.0 * 1280.0);
                            int mY = (int) (event.getY() / 600.0 * 720.0);
                            byte[] data = new byte[6];
                            data[0] = (byte) 0xC9;
                            data[1] = 0x04;
                            data[2] = 0x02;
                            data[3] = (byte) (mY >> 4);
                            data[4] = (byte) ((mY & 0x0F) << 4 + mX >> 8);
                            data[5] = (byte) (mX & 0xFF);
                            sendCmdToCan(data, data.length);
                            break;
                    }
                }
            });
        } else if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_19QZ_EV) {//19祺智EV不带视频切换，屏蔽掉
            //视频切换
            mRadarOnClick = new ChangAnRadarOnClick();
            mRadarVedioView.SetRadarDisplay(1, true);
            mRadarVedioView.setRadarOnClick(mRadarOnClick);
            mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
                @Override
                public void OnTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            layout_360_ctrl =  mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                            layout_360_ctrl = null;

                            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right).setVisibility(View.GONE);
                            mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set).setVisibility(View.GONE);

                            imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                            imgv.setVisibility(View.GONE);
                            ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                            camera_close.setVisibility(View.VISIBLE);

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

        mCanbusData = new GS_CanbusData();

        mCanbusData.RefreshType = CanBaseData.CanUINoneType;
        initSetting();
        msgHandler.sendEmptyMessage(SEND_CAR_TYPE);
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        // 请求数据
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x10, 0);
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x24, 0);
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x30, 0);
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x52, 0);
    }

    private byte[] airArr = null;
    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x10:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                break;
            case 0x11:
                ReadAirRearInfo(pData, size);
                break;
            case 0x12:
                if (pData[1] == 2) {
                    if (pData[3] == 0x01 && pData[2] > 0) {
                        handleSWCPress(pData[2] & 0xFF);
                    } else if (pData[3] == 0x02 && pData[2] > 0) {// 连续按键有效
                        handleSWCContinuePress();
                    } else {// 释放按键
                        handleSWCRelease(mCurrentSWCKeyCode);
                    }
                } else if (pData[1] == 1) {
                    if (pData[2] > 0) {
                        handleSWCPress(pData[2] & 0xFF);
                    } else {
                        handleSWCRelease(mCurrentSWCKeyCode);
                    }
                }
                break;
            case 0x14:
                handleCanIlluminPWM(Util.byteToInt(pData[2]) < 9 ? (pData[2] * 100 / 9) : 100);
                break;
            case 0x32:
                ReadRearRadarInfo(pData, size);
                break;
            case 0x33:
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x24:
                ReadCarDoorInfo(pData, size);
                break;
            case 0x31:
                ReadAngleInfo(pData, size);
                break;
            case 0x50:
                ReadKnobInfo(pData, size);
                break;
            case 0x52:
                ReadSetting(pData, size);
                break;
            case 0x53:
                readNewEnergy(pData, size);
                break;
            case 0x30:
                ReadVersionInfo(pData, size);
                break;
        }

        NotifyUI(mCanbusData, pData[0]);
        return false;
    }

    String old_air_msg = "";
    String air_msg = "";

    private void ReadAirInfo(byte[] pData, int size) {
        air_msg = ConvertHelper.byte2HexString(pData);
        if (old_air_msg.equals(air_msg)) {
            return;
        }
        old_air_msg = air_msg;

        air_obj.AC(Util.getData(pData[3], 0, 0));
        air_obj.setIon(Util.getData(pData[3], 1, 1));
        air_obj.SmallAuto(Util.getData(pData[3], 2, 2));
        air_obj.frontDisFog(Util.getData(pData[3], 6, 6));
        air_obj.rearDisFog(Util.getData(pData[3], 5, 5));
        air_obj.dual(Util.getData(pData[4], 6, 6));
        if(Util.getData(pData[3], 7, 7) == 1){
            air_obj.cycleMode(2);
        }else {
            air_obj.cycleMode(1);
        }

        if(Util.getData(pData[4],7) == 1){
            air_obj.ACMax(2);
        }else {
            air_obj.ACMax(0);
        }
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[4], 0, 3));

        if((pData[5]&0xFF) == 0x01){
            air_obj.setLeftTemp( "LOW");
        }else if((pData[5]&0xFF) == 0x39){
            air_obj.setLeftTemp( "HI");
        }else{
            if( (pData[5]&0xFF) >= 0x02 && (pData[5]&0xFF) < 0x39  )
            {
                air_obj.setLeftTemp( ""+ ((pData[5]-3)/2.0f*0.5f + 18.5f) +"℃");
            }else {
                air_obj.setLeftTemp( getStr(R.string.level) + " " +(pData[2] & 0xff) );
            }
        }

        if((pData[6]&0xFF) == 0x01){
            air_obj.setRightTemp( "LOW");
        }else if((pData[6]&0xFF) == 0x39){
            air_obj.setRightTemp( "HI");
        }else{
            if( (pData[6]&0xFF) >= 0x02 && (pData[6]&0xFF) < 0x3A  )
            {
                air_obj.setRightTemp( ""+ ((pData[6]-3)/2.0f*0.5f + 18.5f) +"℃");
            }else {
                air_obj.setRightTemp(getStr(R.string.level) + " " + (pData[2] & 0xff));
            }
        }
        air_obj.windMode(dealWindMode(Util.getData(pData[3],3,4)));

        if(Util.isPort()){
            if (( air_obj.getPowerFlag()==1
                    ||air_obj.getWind_level()>=0)
                    &&CanApp.air_show) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }else{
            if (( air_obj.getPowerFlag()==1
                    ||air_obj.getWind_level()>0)
                    &&CanApp.air_show) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }

        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[1]);
    }

    private void ReadAirRearInfo(byte[] pData, int size) {

        air_obj_rear.windMode(dealWindMode(Util.getData(pData[2],6,7)));
        air_obj_rear.autoMode(Util.getData(pData[2],5));
        air_obj_rear.windLevelMax(7);
        air_obj_rear.windLevel(Util.getData(pData[2],0,3));

        if((pData[3]&0xFF) == 0x01){
            air_obj_rear.setLeftTemp( "LOW");
        }else if((pData[3]&0xFF) == 0x3A){
            air_obj_rear.setLeftTemp( "HI");
        }else{
            if( (pData[3]&0xFF) >= 0x03 && (pData[3]&0xFF) < 0x39  )
            {
                air_obj_rear.setLeftTemp( ""+ ((pData[3]-3)/2.0f*0.5f + 18.5f) +"℃");
            }else {
                air_obj_rear.setLeftTemp("_._");
            }
        }

        if (CanApp.air_show) {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
            mAirView_rear.Refresh();
        } else {
            if (mAirView_rear.getShow()) {
                mAirView_rear.HideMsg();
            }
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, 0);
    }

    /**
     * @param data
     * @return
     */
    private int dealWindMode(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_PARALLEL;
            case 0x02:
                return MyContants.WM_DOWN;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
        }
        return 0;
    }

    private String getTemp(int data) {
        String string = "";
        if (data == 1) {
            string = "LOW";
        } else if (data == 57) {
            string = "HI";
        } else {
            float ltemp = 0;
            if (data > 1 && data < 57) {
                ltemp = 18 + (data / 2) * 0.5f;
            }
            if (ltemp == 0)
                string = String.format("--", ltemp);
            else
                string = String.format("%.1f", ltemp) + "℃";
        }

        return string;
    }

    private int GetRadarLevel(int data) {
        int radarData = 0;
        if (data == 3) {
            radarData = 7;
        } else if (data == 2) {
            radarData = 5;
        } else if (data == 1) {
            radarData = 1;
        } else {
            radarData = 8;
        }
        return radarData;
    }

    //1:紅2 黃3 。藍2。
    //2:紅2 黃3 。藍1。
    //3:紅2 黃3 。
    //4:紅2 黃2 。
    //5:紅2  黃1 。
    //6:紅2
    //7:紅1
    //8:無
    private int GetRadarLevelFormDis(int data) {
        int radarData = 0;
        if (data > 0x6D && data <= 0x7F) {
            radarData = 1;
        } else if (data > 0x5F && data <= 0x6D) {
            radarData = 2;
        } else if (data > 0x51 && data <= 0x5F) {
            radarData = 3;
        } else if (data > 0x43 && data <= 0x51) {
            radarData = 4;
        } else if (data > 0x35 && data <= 0x43) {
            radarData = 5;
        } else if (data > 0x27 && data <= 0x35) {
            radarData = 6;
        } else if (data >= 0x19 && data <= 0x27) {
            radarData = 7;
        } else {
            radarData = 8;
        }
        return radarData;
    }

    private void ReadRearRadarInfo(byte[] pData, int size) {
        if (pData[2] == 0x01) {
            mRadarView.mRearLeft = GetRadarLevelFormDis(pData[4]);
            mRadarView.mRearMidLeft = GetRadarLevelFormDis(pData[5]);
            mRadarView.mRearMidRight = GetRadarLevelFormDis(pData[6]);
            mRadarView.mRearRight = GetRadarLevelFormDis(pData[7]);
            mRadarVedioView.mRearLeft = GetRadarLevelFormDis(pData[4]);
            mRadarVedioView.mRearMidLeft = GetRadarLevelFormDis(pData[5]);
            mRadarVedioView.mRearMidRight = GetRadarLevelFormDis(pData[6]);
            mRadarVedioView.mRearRight = GetRadarLevelFormDis(pData[7]);
        } else if (pData[2] == 0x00) {
            int level = Util.get1byteToShort(pData[3]);
            mRadarView.mRearLeft = getRadarLevel4Four(pData[4], level);
            mRadarView.mRearMidLeft = getRadarLevel4Four(pData[5], level);
            mRadarView.mRearMidRight = getRadarLevel4Four(pData[6], level);
            mRadarView.mRearRight = getRadarLevel4Four(pData[7], level);
            mRadarVedioView.mRearLeft = getRadarLevel4Four(pData[4], level);
            mRadarVedioView.mRearMidLeft = getRadarLevel4Four(pData[5], level);
            mRadarVedioView.mRearMidRight = getRadarLevel4Four(pData[6], level);
            mRadarVedioView.mRearRight = getRadarLevel4Four(pData[7], level);
        }

        if (mbackCarStatus == START) {
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshUpdata();
            }
        } else {
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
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

    public int getRadarLevel4Four(int data, int level) {
        if (data == level)
            return 8;

        int radarData = 0;
        radarData = data & 0xff;
        int level_temp = 0;

        switch (level) {
            case 2:
                if (radarData == 0) {
                    level_temp = 6;
                } else if (radarData == 1) {
                    level_temp = 1;
                } else {
                    level_temp = 8;
                }
                break;
            case 3:
                if (radarData == 0) {
                    level_temp = 7;
                } else if (radarData == 1) {
                    level_temp = 4;
                } else if (radarData == 2) {
                    level_temp = 1;
                } else {
                    level_temp = 8;
                }
                break;
            case 4:
                if (radarData == 0) {
                    level_temp = 7;
                } else if (radarData == 1) {
                    level_temp = 5;
                } else if (radarData == 2) {
                    level_temp = 3;
                } else if (radarData == 3) {
                    level_temp = 1;
                } else {
                    level_temp = 8;
                }
                break;
            case 5:
                if (radarData == 0) {
                    level_temp = 7;
                } else if (radarData == 1) {
                    level_temp = 6;
                } else if (radarData == 2) {
                    level_temp = 4;
                } else if (radarData == 3) {
                    level_temp = 2;
                } else if (radarData == 4) {
                    level_temp = 1;
                } else {
                    level_temp = 8;
                }
                break;
            case 6:
                if (radarData == 0) {
                    level_temp = 7;
                } else if (radarData == 1) {
                    level_temp = 6;
                } else if (radarData == 2) {
                    level_temp = 4;
                } else if (radarData == 3) {
                    level_temp = 3;
                } else if (radarData == 4) {
                    level_temp = 2;
                } else if (radarData == 5) {
                    level_temp = 1;
                } else {
                    level_temp = 8;
                }
                break;
            case 7:
                if (radarData == 0) {
                    level_temp = 7;
                } else if (radarData == 1) {
                    level_temp = 6;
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
                } else {
                    level_temp = 8;
                }
                break;
            case 8:
                if (radarData == 0) {
                    level_temp = 7;
                } else if (radarData == 1) {
                    level_temp = 6;
                } else if (radarData == 2) {
                    level_temp = 5;
                } else if (radarData == 3) {
                    level_temp = 4;
                } else if (radarData == 4) {
                    level_temp = 3;
                } else if (radarData == 5) {
                    level_temp = 2;
                } else if (radarData == 6
                        || radarData == 7) {
                    level_temp = 1;
                } else {
                    level_temp = 8;
                }
                break;
            case 9:
                if (radarData == 0) {
                    level_temp = 7;
                } else if (radarData == 1
                        || radarData == 2) {
                    level_temp = 6;
                } else if (radarData == 3) {
                    level_temp = 5;
                } else if (radarData == 4) {
                    level_temp = 4;
                } else if (radarData == 5) {
                    level_temp = 3;
                } else if (radarData == 6) {
                    level_temp = 2;
                } else if (radarData == 7
                        || radarData == 8) {
                    level_temp = 1;
                } else {
                    level_temp = 8;
                }
                break;
            case 10:
                if (radarData == 0) {
                    level_temp = 7;
                } else if (radarData == 1
                        || radarData == 2) {
                    level_temp = 6;
                } else if (radarData == 3
                        || radarData == 4) {
                    level_temp = 5;
                } else if (radarData == 5) {
                    level_temp = 4;
                } else if (radarData == 6) {
                    level_temp = 3;
                } else if (radarData == 7) {
                    level_temp = 2;
                } else if (radarData == 8
                        || radarData == 9) {
                    level_temp = 1;
                } else {
                    level_temp = 8;
                }
                break;
            case 11:
                if (radarData == 0) {
                    level_temp = 7;
                } else if (radarData == 1
                        || radarData == 2) {
                    level_temp = 6;
                } else if (radarData == 3
                        || radarData == 4) {
                    level_temp = 5;
                } else if (radarData == 5) {
                    level_temp = 4;
                } else if (radarData == 6
                        || radarData == 7) {
                    level_temp = 3;
                } else if (radarData == 8) {
                    level_temp = 2;
                } else if (radarData == 9
                        || radarData == 10) {
                    level_temp = 1;
                } else {
                    level_temp = 8;
                }
                break;
        }
        return level_temp;
    }

    private void ReadFrontRadarInfo(byte[] pData, int size) {
        if (pData[2] == 0x00) {
            int level = Util.get1byteToShort(pData[3]);
            mRadarView.mFrontLeft = getRadarLevel4Four(pData[4], level);
            mRadarView.mFrontMidLeft = getRadarLevel4Four(pData[5], level);
            mRadarView.mFrontMidRight = getRadarLevel4Four(pData[6], level);
            mRadarView.mFrontRight = getRadarLevel4Four(pData[7], level);
            mRadarVedioView.mFrontLeft = getRadarLevel4Four(pData[4], level);
            mRadarVedioView.mFrontMidLeft = getRadarLevel4Four(pData[5], level);
            mRadarVedioView.mFrontMidRight = getRadarLevel4Four(pData[6], level);
            mRadarVedioView.mFrontRight = getRadarLevel4Four(pData[7], level);
        } else if (pData[2] == 0x01) {
            Log.i(TAG, "radar data from distances");
            mRadarView.mFrontLeft = GetRadarLevelFormDis(pData[4]);
            mRadarView.mFrontMidLeft = GetRadarLevelFormDis(pData[5]);
            mRadarView.mFrontMidRight = GetRadarLevelFormDis(pData[6]);
            mRadarView.mFrontRight = GetRadarLevelFormDis(pData[7]);
            mRadarVedioView.mFrontLeft = GetRadarLevelFormDis(pData[4]);
            mRadarVedioView.mFrontMidLeft = GetRadarLevelFormDis(pData[5]);
            mRadarVedioView.mFrontMidRight = GetRadarLevelFormDis(pData[6]);
            mRadarVedioView.mFrontRight = GetRadarLevelFormDis(pData[7]);
        }
        if (mbackCarStatus == START) {
            if (mRadarVedioView.getShow()) {
                mRadarVedioView.RefreshUpdata();
            }
        } else {
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
    }

    int old_door_data;

    private void ReadCarDoorInfo(byte[] pData, int size) {
        mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
        mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
        mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
        mDoorView.mRear = Util.getData(pData[2], 3, 3);
        mDoorView.mFront = Util.getData(pData[2], 2, 2);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear + mDoorView.mFrontLeft + mDoorView.mFrontRight + mDoorView.mRearLeft + mDoorView.mRearRight;

        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            if (old_door_data != Util.getData(pData[2], 2, 7)) {
                mDoorView.RefreshWithoutTimeout();
            }
        }
        old_door_data = Util.getData(pData[2], 2, 7);
    }

    private void ReadAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        byte nEspLow = (byte) (pData[3] & 0xFF);
        byte nEspHigh = pData[2];
        //0x 0B00 （最左） -0x1e00 中间） -0x3100(最右 )
        eps = Util.get2byteToInt(nEspHigh, nEspLow);
        //Log.d(TAG, "lhr ------------00 ReadAngleInfo_RZC_DAMAI  eps="+eps);
        eps = eps - 0x1e00;
        if (eps > 0) {
            direction = -1;
        } else if (eps < 0) {
            eps = -eps;  //
            direction = 1;
        } else {
            direction = 1;
        }
        if (0x1300 < eps) {
            eps = 0x1300;
        }
        eps = eps * 54 / 0x1300;
        //Log.d(TAG, "lhr --------------- ReadAngleInfo  eps="+eps+ " direction="+direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
    }

    @Override
    public void handleSWCPress(int keycode) {
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = 0;
        mHandler.removeMessages(SWC_LONG_PRESS);
        if (mCurrentSWCKeyCode == keycode) {
            return;
        }
        switch (keycode) {
            case 0x14:// 音量长按500MS
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x30:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x17:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x18:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x31:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x32:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }
    }

    @Override
    public void handleSWCRelease(int keycode) {
        mHandler.removeMessages(SWC_LONG_PRESS);
        if (mbSWCLongPress) {
            mbSWCLongPress = false;
            mCurrentSWCKeyCode = 0;
            return;
        }

        if (keycode != 0x00 && keycode != OpandoraKeyIndex.KEY_POWER// Power只处理长按
                && keycode != OpandoraKeyIndex.KEY_VOL_ADD// Vol只处理按下和长按
                && keycode != OpandoraKeyIndex.KEY_VOL_DEC) {
            PerformSWCKey(keycode);
        }
        mCurrentSWCKeyCode = 0;
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_19QZ_EV
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4_18_MIX
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20_GS4_MIX) {
            return QZ_EV_MenuItemData;
        }
        return GSMenuItemData;
    }

    private void ReadVersionInfo(byte[] pData, int size) {
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // // TODO Auto-generated catch block
            e.printStackTrace();
        }
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
    }

    public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
        byte[] pData = new byte[255];
        int len = 0;

        switch (wParam) {
            case canBusSource:
//			if (lParamH != AppMode.MUSIC && lParamH != AppMode.VIDEO) {
//				MediaInfo.Clear();
//			}
//			if (lParamH == AppMode.BACKCAR) {
//				len = 0;
//				break;
//			} else if (lParamH == AppMode.TUNER) {
//				RadioInfo();
//				break;
//			}
//
//			len = SendSource(pData, 30);
                break;
            case canBusSomeDataRequest:
                pData[0] = (byte) 0x90;
                pData[1] = 0x02;
                pData[2] = (byte) lParamH;
                pData[3] = 0;
                len = 4;
                break;
            case canBusSetCartype:
                pData[0] = (byte) 0xEE;
                pData[1] = 0x02;
                pData[2] = (byte) lParamH;
                pData[3] = (byte) lParamL;
                len = 4;
                break;
        }

        if (len == 0) {
            return false;
        }
        sendCmdToCan(pData, len);
        return true;
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new GS_CanbusData();
        }
        return mCanbusData;
    }

    public void ModeChangCallBack(int arg0, String arg1) {
        SendData(canBusSource, arg0, 0);
    }

    @Override
    public boolean RadioInfo() {
        // // TODO Auto-generated method stub
        byte[] pData = new byte[7];
        pData[0] = (byte) 0xC0;
        pData[1] = 0x05;
//        pData[2] = 0x01;
        pData[2] = 0x01;
        if (RadioInfoData.RadioInfo_band < 3) {
            pData[3] = (byte) ((byte) RadioInfoData.RadioInfo_band + 1);
        } else {
            pData[3] = (byte) (RadioInfoData.RadioInfo_band - 3 + 0x10);
        }
        pData[4] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        pData[5] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
        if (((RadioInfoData.RadioInfo_FreqNum) % 6) != 0) {
            pData[6] = (byte) ((RadioInfoData.RadioInfo_FreqNum) % 6);
        } else {
            if (RadioInfoData.RadioInfo_FreqNum > 0) {
                pData[6] = (byte) 6;
            } else {
                pData[6] = (byte) 0;
            }
        }
        if (mCurMode == AppMode.TUNER) {
            sendCmdToCan(pData, pData.length);
        }
        return false;
    }

    public void TimeChangCallBack() {
        byte[] pData = new byte[6];
        pData[0] = (byte) 0xC8;
        pData[1] = 0x04;

        Time t = new Time();
        t.setToNow(); // //
        pData[2] = (byte) (t.minute);

        ContentResolver cv = mServiceContext.getContentResolver();
        String strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);

        if (strTimeFormat == null || strTimeFormat.equals("12")) {
            if (t.hour > 12) {
                pData[3] = (byte) ((t.hour) % 12);
            } else {
                pData[3] = (byte) t.hour;
            }
            pData[4] = 0;
        } else {
            pData[3] = (byte) t.hour;
            pData[4] = 1;
        }
        if (t.hour >= 12) {
            pData[5] = 1;
        } else {
            pData[5] = 0;
        }

        sendCmdToCan(pData, pData.length);
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        byte[] playData = new byte[12];
        playData[0] = (byte) 0xC0;
        playData[1] = 0x0A;
        playData[2] = 0x08;
//        playData[3] = 0x08;
        playData[3] = 0x00;
        playData[4] = (byte) (mTotleIndex >> 8);
        playData[5] = (byte) mTotleIndex;
        playData[6] = (byte) (mCurrentIndex >> 8);
        playData[7] = (byte) mCurrentIndex;
        int mCurrTime = mHour * 60 * 60 + mMinute * 60 + mSecond;
        playData[8] = 0;
        playData[9] = 0;
        playData[10] = (byte) (mCurrTime >> 8);
        playData[11] = (byte) mCurrTime;
        if (mCurMode == AppMode.MUSIC) {
            sendCmdToCan(playData, playData.length);
        }
        //协议是小头方式存储LE，实际是大头方式存储BE
        String className = "UTF-16BE";
        byte[] textData = new byte[37];
        textData[0] = (byte) 0xC0;
        textData[1] = (byte) 35;
        textData[2] = (byte) 0x08;
//        textData[3] = (byte) 0x08;
        textData[3] = (byte) 0xFF;
        textData[4] = (byte) 0x10;
        textData[5] = (byte) 0x01;
        textData[6] = (byte) 30;

        if (MediaInfo.MediaInfo_mTitle.length() > 0) {
            try {
                int len = MediaInfo.MediaInfo_mTitle.getBytes(className).length;
                byte[] TitleArray = new byte[len];
                if (TitleArray != null) {
                    TitleArray = MediaInfo.MediaInfo_mTitle.getBytes(className);
                    if (TitleArray.length > 30) {
                        System.arraycopy(TitleArray, 0, textData, 7, 30);
                    } else {
                        System.arraycopy(TitleArray, 0, textData, 7, TitleArray.length);
                    }
                }
            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            for (int j = 7; j < textData.length; j++) {
                textData[j] = 0x00;
            }
        }
        if (mCurMode == AppMode.MUSIC) {
            sendCmdToCan(textData, textData.length);
        }
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        byte[] data = new byte[21];
        data[0] = (byte) 0xC0;
        data[1] = 19;
        data[2] = 0x05;
        switch (BTinfo2.bt_status) {
            case BTinfo2.CALL_STATE_INCALL:
                data[3] = 0x02;
                if (mInCallThread == null) {
                    mInCallThread = new InCallTimeThread();
                    isInCall = true;
                    mInCallThread.start();
                }
                break;
            case BTinfo2.CALL_STATE_RINGING:
                data[3] = 0x01;
                break;
            case BTinfo2.CALL_STATE_DIALING:
                data[3] = 0x03;
                break;
            case BTinfo2.CALL_STATE_FREE:
            default:
                data[3] = 0x00;
                isInCall = false;
                break;
        }
        data[4] = (byte) (inCallTime >> 8);
        data[5] = (byte) inCallTime;
        data[6] = 0x01;
        data[7] = 13;
        String bt_phone_name = BTinfo.mBTCALLNumber;
        if (BTinfo.mBTCALLNumber == null) {
            bt_phone_name = "   ";
        }
        if (bt_phone_name != null) {
            if (bt_phone_name.length() > 13) {
                bt_phone_name = bt_phone_name.substring(0, 13);
            }
        }
        try {
            byte[] temp = bt_phone_name.getBytes("ISO-8859-1");
            for (int i = 0; i < temp.length; i++)
                data[8 + i] = temp[i];
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        sendCmdToCan(data, data.length);
    }

    private int inCallTime = 0;
    private Thread mInCallThread = null;
    private boolean isInCall = false;

    private class InCallTimeThread extends Thread {
        @Override
        public void run() {
            // TODO Auto-generated method stub
            super.run();
            while (isInCall) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                inCallTime++;
                BtInfo(0);
            }
            inCallTime = 0;
            mInCallThread = null;
            BtInfo(0);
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

    private final static int SEND_CAR_TYPE = 1;
    Handler msgHandler = new Handler() {
        public void handleMessage(android.os.Message msg) {
            switch (msg.what) {
                case SEND_CAR_TYPE:
                    if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4_18
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GS4_18_MIX) {
                        SendData(canBusSetCartype, 0x02, 0x04);
                    } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GA4_18) {
                        SendData(canBusSetCartype, 0x02, 0x01);
                    } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_GE3_18) {
                        SendData(canBusSetCartype, 0x02, 0x03);
                    } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_19QZ_EV) {
                        SendData(canBusSetCartype, 0x02, 0x05);
                    } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20_GS4_MIX) {
                        SendData(canBusSetCartype, 0x02, 0x0E);
                    }

                    msgHandler.removeMessages(SEND_CAR_TYPE);
                    msgHandler.sendEmptyMessageDelayed(SEND_CAR_TYPE, 2000);
                    break;
            }
        }
    };

    public ArrayList<ISettingItem> addToSettingItem(ArrayList<ISettingItem> itemList, ISettingItem settingItem) {
        for (int i = 0; i < itemList.size(); i++) {
            if (settingItem.getItemTitleRid() == 0) {
                if (itemList.get(i).getItemTitle().equals(settingItem.getItemTitle())) {
                    //Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
                    if (!settingItem.getVisible()) {
                        itemList.remove(i);
                        return itemList;
                    } else {
                        return itemList;
                    }
                }
            } else {
                if (itemList.get(i).getItemTitleRid() == settingItem.getItemTitleRid()) {
                    //Log.i(TAG, "lhr item is exist "+settingItem.getItemTitle());
                    if (!settingItem.getVisible()) {
                        itemList.remove(i);
                        return itemList;
                    } else {
                        return itemList;
                    }
                }
            }
        }
        if (settingItem.getVisible() == false) {
            return itemList;
        } else {
            itemList.add(settingItem);
            return itemList;
        }
    }

    public void ConnectCanBox(boolean connect) {
        if (connect) {
            // 请求数据
            RequestData();
        } else {
        }
    }

    //語言
    ISettingItem item_languange = null;
    //AUTO 时压缩机状态
    ISettingItem item_AutoCompress = null;
    //auto 室内外循环控制方式
    ISettingItem item_AutoCycleMode = null;
    //空调舒适曲线设置
    ISettingItem item_AirComfortSet = null;
    //驾驶座椅自动加热设置
    ISettingItem item_LeftSeatAutoHot = null;
    //副驾驶座椅自动加热设置
    ISettingItem item_RightSeatAutoHot = null;
    //超速报警
    ISettingItem item_SpeedWarn = null;
    //组合仪表报警音量
    ISettingItem item_MeterVol = null;
    //远程上电时间
    ISettingItem item_RemodePowerTime = null;
    //远程启动时间
    ISettingItem item_RemodeStarTime = null;
    //转向模式
    ISettingItem item_TurnMode = null;
    //遥控解锁
    ISettingItem item_TelecontrolUnlock = null;
    //车速上锁
    ISettingItem item_SpeedLock = null;
    //自动解锁
    ISettingItem item_AutoUnlock = null;
    //遥控左前窗和天窗
    ISettingItem item_TelecontrolWindow = null;
    //前雨刮维护功能
    ISettingItem item_FrontWiper = null;

    //后雨刮倒档自动刮刷功能
    ISettingItem item_AutoWiper = null;
    //伴我回家
    ISettingItem item_Welcome = null;
    //雾灯转向辅助
    ISettingItem item_FoglampTurn = null;
    //日间行车灯
    ISettingItem item_NightLamp = null;
    //自动灯光灵敏度
    ISettingItem item_AutoLampDensity = null;
    //驾驶位置座椅加热按键命令
    ISettingItem item_LeftSeat = null;
    //副驾驶位置座椅加热按键命令
    ISettingItem item_RightSeat = null;
    //负离子模式
    ISettingItem item_AnionMode = null;
    //座椅迎宾功能设置
    ISettingItem item_SeatWelcomeFunc = null;

    //智能钥匙自动识别座椅位置
    ISettingItem item_KeyAutoSeat = null;
    //外后视镜自动折叠
    ISettingItem item_OutMirror = null;
    //解锁闭锁提示音
    ISettingItem item_unlock_tip_voice = null;
    //智能主动闭锁
    ISettingItem item_zn_active_lock = null;
    //智能主动解锁
    ISettingItem item_zn_active_unlock = null;
    //外后视镜角度手动调节
    ISettingItem item_manual_rearview_Angle = null;
    //外后视镜角度自动调节
    ISettingItem item_auto_rearview_Angle = null;
    //外后视镜角度自动调节
    ISettingItem item_auto_rearview_Angle_2 = null;
    //智能迎宾灯
    ISettingItem item_intelligent_welcome_light = null;
    //右侧并线辅助
    ISettingItem item_right_side_assisted = null;
    //左侧并线辅助
    ISettingItem item_left_side_assisted = null;
    //氛围灯控制
    ISettingItem item_ambient_light_control = null;
    //空气质量传感器
    ISettingItem item_air_purity_sensor = null;
    //reset
    ISettingItem item_restore_factory = null;

    ArrayList<ISettingItem> languageList = null;
    IMenuItem languagemenu = null;
    //空调
    ArrayList<ISettingItem> airList = null;
    IMenuItem airmenu = null;
    //座椅辅助
    ArrayList<ISettingItem> auxiliarySeatList = null;
    IMenuItem auxiliarySeatmenu = null;
    //驾驶辅助
    ArrayList<ISettingItem> drivingAssistanceList = null;
    IMenuItem drivingAssistancemenu = null;
    //车身附件
    ArrayList<ISettingItem> bodyAccessoriesceList = null;
    IMenuItem bodyAccessoriescemenu = null;
    //灯光设置
    ArrayList<ISettingItem> lightList = null;
    IMenuItem lightmenu = null;
    //恢复出厂设置
    ArrayList<ISettingItem> restList = null;
    IMenuItem restmenu = null;

    private ArrayList<ISettingItem> InitAndaddtoList(ArrayList<ISettingItem> list, ISettingItem item) {
        if (list == null) {
            list = new ArrayList<ISettingItem>();
        }
        list = addToSettingItem(list, item);
        return list;
    }

    private IMenuItem InitAndaddmenu(IMenuItem menu, ArrayList<ISettingItem> mlist, int Rid) {
        if (menu == null) {
            menu = new MenuItem();
            menu.setMenuTitle(getStr(Rid));
            menu.setSettingItem(mlist);
        }
        allMenu = addToMenu(allMenu, menu);
        return menu;
    }

    private void initSetting() {
        if (item_languange == null) {
            item_languange = new SettingItem();
            Object object[][] =
                    {{R.string.HDF1_CN, R.string.English}
                            , {"83020101", "83020102"}};
            item_languange.setItemDialogObject(object);
            item_languange.setItemTitleRid(R.string.Jeep_Language);
            item_languange.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        languageList = InitAndaddtoList(languageList, item_languange);
        languagemenu = InitAndaddmenu(languagemenu, languageList, R.string.Jeep_Language);

        if (item_AutoCompress == null) {
            item_AutoCompress = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020201", "83020202"}};
            item_AutoCompress.setItemDialogObject(object);
            item_AutoCompress.setItemTitleRid(R.string.AutoCompress);
            item_AutoCompress.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        airList = InitAndaddtoList(airList, item_AutoCompress);
        airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);

        if (item_AutoCycleMode == null) {
            item_AutoCycleMode = new SettingItem();
            Object object[][] =
                    {{R.string.Auto, R.string.Manual}
                            , {"83020301", "83020302"}};
            item_AutoCycleMode.setItemDialogObject(object);
            item_AutoCycleMode.setItemTitleRid(R.string.AutoCycleMode);
            item_AutoCycleMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        airList = InitAndaddtoList(airList, item_AutoCycleMode);
        airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);

        if (item_AirComfortSet == null) {
            item_AirComfortSet = new SettingItem();
            Object object[][] =
                    {{R.string.Slow2, R.string.Normal, R.string.Fast2}
                            , {"83020401", "83020402", "83020403"}};
            item_AirComfortSet.setItemDialogObject(object);
            item_AirComfortSet.setItemTitleRid(R.string.AirComfortSet);
            item_AirComfortSet.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        airList = InitAndaddtoList(airList, item_AirComfortSet);
        airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);

        if (item_LeftSeatAutoHot == null) {
            item_LeftSeatAutoHot = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020501", "83020502"}};
            item_LeftSeatAutoHot.setItemDialogObject(object);
            item_LeftSeatAutoHot.setItemTitleRid(R.string.LeftSeatAutoHot);
            item_LeftSeatAutoHot.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item_LeftSeatAutoHot);
        auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);

        if (item_RightSeatAutoHot == null) {
            item_RightSeatAutoHot = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020601", "83020602"}};
            item_RightSeatAutoHot.setItemDialogObject(object);
            item_RightSeatAutoHot.setItemTitleRid(R.string.RightSeatAutoHot);
            item_RightSeatAutoHot.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item_RightSeatAutoHot);
        auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);

        if (item_SpeedWarn == null) {
            item_SpeedWarn = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"830207"}};
            item_SpeedWarn.setItemDialogObject(object);
            item_SpeedWarn.setItemTitleRid(R.string.SpeedWarn);
            item_SpeedWarn.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_SpeedWarn.setItemIndexMax(20);
            item_SpeedWarn.setItemIndexMin(0);
            item_SpeedWarn.setItemIndexSetup(1);
            item_SpeedWarn.setItemShowTextSetup(10);
            item_SpeedWarn.setUnit("km/h");
        }
        drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item_SpeedWarn);
        drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);

        if (item_MeterVol == null) {
            item_MeterVol = new SettingItem();
            Object object[][] =
                    {{R.string.Low, R.string.Middle, R.string.High}
                            , {"83020801", "83020802", "83020803"}};
            item_MeterVol.setItemDialogObject(object);
            item_MeterVol.setItemTitleRid(R.string.MeterVol);
            item_MeterVol.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item_MeterVol);
        drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);

        if (item_RemodePowerTime == null) {
            item_RemodePowerTime = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"830209"}};
            item_RemodePowerTime.setItemDialogObject(object);
            item_RemodePowerTime.setItemTitleRid(R.string.RemodePowerTime);
            item_RemodePowerTime.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_RemodePowerTime.setItemIndexMax(30);
            item_RemodePowerTime.setItemIndexMin(0);
            item_RemodePowerTime.setItemIndexSetup(1);
            item_RemodePowerTime.setUnit(getStr(R.string.minute_unit));
        }
        drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item_RemodePowerTime);
        drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);

        if (item_RemodeStarTime == null) {
            item_RemodeStarTime = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"83020A"}};
            item_RemodeStarTime.setItemDialogObject(object);
            item_RemodeStarTime.setItemTitleRid(R.string.RemodeStarTime);
            item_RemodeStarTime.setItemType(MyContants.SETTING_ITEM_TYPE_OTHERS_BIG);
            item_RemodeStarTime.setItemIndexMax(30);
            item_RemodeStarTime.setItemIndexMin(0);
            item_RemodeStarTime.setItemIndexSetup(1);
            item_RemodeStarTime.setUnit(getStr(R.string.minute_unit));
        }
        drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item_RemodeStarTime);
        drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);

        if (item_TurnMode == null) {
            item_TurnMode = new SettingItem();
            Object object[][] =
                    {{R.string.Sports, R.string.Standard, R.string.Comfort}
                            , {"83020B01", "83020B02", "83020B03"}};
            item_TurnMode.setItemDialogObject(object);
            item_TurnMode.setItemTitleRid(R.string.TurnMode);
            item_TurnMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item_TurnMode);
        drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);

        if (item_TelecontrolUnlock == null) {
            item_TelecontrolUnlock = new SettingItem();
            Object object[][] =
                    {{R.string.all_door, R.string.LeftDoor}
                            , {"83020C01", "83020C02"}};
            item_TelecontrolUnlock.setItemDialogObject(object);
            item_TelecontrolUnlock.setItemTitleRid(R.string.TelecontrolUnlock);
            item_TelecontrolUnlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_TelecontrolUnlock);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_SpeedLock == null) {
            item_SpeedLock = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020D01", "83020D02"}};
            item_SpeedLock.setItemDialogObject(object);
            item_SpeedLock.setItemTitleRid(R.string.SpeedLock);
            item_SpeedLock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_SpeedLock);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_AutoUnlock == null) {
            item_AutoUnlock = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020E01", "83020E02"}};
            item_AutoUnlock.setItemDialogObject(object);
            item_AutoUnlock.setItemTitleRid(R.string.AutoUnlock);
            item_AutoUnlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_AutoUnlock);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_TelecontrolWindow == null) {
            item_TelecontrolWindow = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83020F01", "83020F02"}};
            item_TelecontrolWindow.setItemDialogObject(object);
            item_TelecontrolWindow.setItemTitleRid(R.string.TelecontrolWindow);
            item_TelecontrolWindow.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_TelecontrolWindow);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_FrontWiper == null) {
            item_FrontWiper = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021001", "83021002"}};
            item_FrontWiper.setItemDialogObject(object);
            item_FrontWiper.setItemTitleRid(R.string.FrontWiper);
            item_FrontWiper.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_FrontWiper);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_AutoWiper == null) {
            item_AutoWiper = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021101", "83021102"}};
            item_AutoWiper.setItemDialogObject(object);
            item_AutoWiper.setItemTitleRid(R.string.AutoWiper);
            item_AutoWiper.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_AutoWiper);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_Welcome == null) {
            item_Welcome = new SettingItem();
            Object object[][] =
                    {{R.string.close, R.string.hw_cq_only_near_light, R.string.hw_cq_fog_light}
                            , {"83021201", "83021202", "83021203"}};
            item_Welcome.setItemDialogObject(object);
            item_Welcome.setItemTitleRid(R.string.Welcome);
            item_Welcome.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        lightList = InitAndaddtoList(lightList, item_Welcome);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item_FoglampTurn == null) {
            item_FoglampTurn = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021301", "83021302"}};
            item_FoglampTurn.setItemDialogObject(object);
            item_FoglampTurn.setItemTitleRid(R.string.FoglampTurn);
            item_FoglampTurn.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        lightList = InitAndaddtoList(lightList, item_FoglampTurn);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item_NightLamp == null) {
            item_NightLamp = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021401", "83021402"}};
            item_NightLamp.setItemDialogObject(object);
            item_NightLamp.setItemTitleRid(R.string.NightLamp);
            item_NightLamp.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        lightList = InitAndaddtoList(lightList, item_NightLamp);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item_AutoLampDensity == null) {
            item_AutoLampDensity = new SettingItem();
            Object object[][] =
                    {{R.string.Low, R.string.Middle, R.string.High}
                            , {"83021501", "83021502", "83021503"}};
            item_AutoLampDensity.setItemDialogObject(object);
            item_AutoLampDensity.setItemTitleRid(R.string.AutoLampDensity);
            item_AutoLampDensity.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        lightList = InitAndaddtoList(lightList, item_AutoLampDensity);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item_AnionMode == null) {
            item_AnionMode = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021801", "83021802"}};
            item_AnionMode.setItemDialogObject(object);
            item_AnionMode.setItemTitleRid(R.string.AnionMode);
            item_AnionMode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        airList = InitAndaddtoList(airList, item_AnionMode);
        airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);

        if (item_SeatWelcomeFunc == null) {
            item_SeatWelcomeFunc = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021901", "83021902"}};
            item_SeatWelcomeFunc.setItemDialogObject(object);
            item_SeatWelcomeFunc.setItemTitleRid(R.string.SeatWelcomeFunc);
            item_SeatWelcomeFunc.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item_SeatWelcomeFunc);
        auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);

        if (item_KeyAutoSeat == null) {
            item_KeyAutoSeat = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021A01", "83021A02"}};
            item_KeyAutoSeat.setItemDialogObject(object);
            item_KeyAutoSeat.setItemTitleRid(R.string.KeyAutoSeat);
            item_KeyAutoSeat.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        auxiliarySeatList = InitAndaddtoList(auxiliarySeatList, item_KeyAutoSeat);
        auxiliarySeatmenu = InitAndaddmenu(auxiliarySeatmenu, auxiliarySeatList, R.string.auxiliarySeat);

        if (item_OutMirror == null) {
            item_OutMirror = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021B01", "83021B02"}};
            item_OutMirror.setItemDialogObject(object);
            item_OutMirror.setItemTitleRid(R.string.OutMirror);
            item_OutMirror.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_OutMirror);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_unlock_tip_voice == null) {
            item_unlock_tip_voice = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021C01", "83021C02"}};
            item_unlock_tip_voice.setItemDialogObject(object);
            item_unlock_tip_voice.setItemTitleRid(R.string.Unlockthelockprompt);
            item_unlock_tip_voice.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_unlock_tip_voice);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_zn_active_lock == null) {
            item_zn_active_lock = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021D01", "83021D02"}};
            item_zn_active_lock.setItemDialogObject(object);
            item_zn_active_lock.setItemTitleRid(R.string.Intelligentactivelocking);
            item_zn_active_lock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_zn_active_lock);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_zn_active_unlock == null) {
            item_zn_active_unlock = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021E01", "83021E02"}};
            item_zn_active_unlock.setItemDialogObject(object);
            item_zn_active_unlock.setItemTitleRid(R.string.Intelligentactiveunlock);
            item_zn_active_unlock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_zn_active_unlock);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_manual_rearview_Angle == null) {
            item_manual_rearview_Angle = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83021F01", "83021F02"}};
            item_manual_rearview_Angle.setItemDialogObject(object);
            item_manual_rearview_Angle.setItemTitleRid(R.string.ManualmirrorAngle);
            item_manual_rearview_Angle.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_manual_rearview_Angle);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_auto_rearview_Angle == null) {
            item_auto_rearview_Angle = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022001", "83022002"}};
            item_auto_rearview_Angle.setItemDialogObject(object);
            item_auto_rearview_Angle.setItemTitleRid(R.string.AutomirrorAngle);
            item_auto_rearview_Angle.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_auto_rearview_Angle);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);

        if (item_auto_rearview_Angle_2 == null) {
            item_auto_rearview_Angle_2 = new SettingItem();
            Object object[][] =
                    {{R.string.time_set, R.string.OK, R.string.Cancel}
                            , {"83022003", "83022004", "83022005"}};
            item_auto_rearview_Angle_2.setItemDialogObject(object);
            item_auto_rearview_Angle_2.setItemTitleRid(R.string.AutomirrorAngle2);
            item_auto_rearview_Angle_2.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
            item_auto_rearview_Angle_2.setVisible(false);
        }
        bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_auto_rearview_Angle_2);
        bodyAccessoriescemenu = InitAndaddmenu(bodyAccessoriescemenu, bodyAccessoriesceList, R.string.bodyAccessoriesce);


        if (item_intelligent_welcome_light == null) {
            item_intelligent_welcome_light = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022101", "83022102"}};
            item_intelligent_welcome_light.setItemDialogObject(object);
            item_intelligent_welcome_light.setItemTitleRid(R.string.Intelligentwelcomelight);
            item_intelligent_welcome_light.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        lightList = InitAndaddtoList(lightList, item_intelligent_welcome_light);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item_right_side_assisted == null) {
            item_right_side_assisted = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022201", "83022202"}};
            item_right_side_assisted.setItemDialogObject(object);
            item_right_side_assisted.setItemTitleRid(R.string.rightsideassisted);
            item_right_side_assisted.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item_right_side_assisted);
        drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);

        if (item_left_side_assisted == null) {
            item_left_side_assisted = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022301", "83022302"}};
            item_left_side_assisted.setItemDialogObject(object);
            item_left_side_assisted.setItemTitleRid(R.string.leftsideassisted);
            item_left_side_assisted.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        drivingAssistanceList = InitAndaddtoList(drivingAssistanceList, item_left_side_assisted);
        drivingAssistancemenu = InitAndaddmenu(drivingAssistancemenu, drivingAssistanceList, R.string.drivingAssistance);

        if (item_ambient_light_control == null) {
            item_ambient_light_control = new SettingItem();
            Object object[][] =
                    {{R.string.open, R.string.close}
                            , {"83022401", "83022402"}};
            item_ambient_light_control.setItemDialogObject(object);
            item_ambient_light_control.setItemTitleRid(R.string.Ambientlightcontrol);
            item_ambient_light_control.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

        }
        lightList = InitAndaddtoList(lightList, item_ambient_light_control);
        lightmenu = InitAndaddmenu(lightmenu, lightList, R.string.light_control);

        if (item_air_purity_sensor == null) {
            item_air_purity_sensor = new SettingItem();
            Object object[][] =
                    {{R.string.Low, R.string.Middle, R.string.High}
                            , {"83022501", "83022502", "83022503"}};
            item_air_purity_sensor.setItemDialogObject(object);
            item_air_purity_sensor.setItemTitleRid(R.string.hw_gm_air_quality_sensor);
            item_air_purity_sensor.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        airList = InitAndaddtoList(airList, item_air_purity_sensor);
        airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);

        if (item_air_purity_sensor == null) {
            item_air_purity_sensor = new SettingItem();
            Object object[][] =
                    {{R.string.Low, R.string.Middle, R.string.High}
                            , {"83022501", "83022502", "83022503"}};
            item_air_purity_sensor.setItemDialogObject(object);
            item_air_purity_sensor.setItemTitleRid(R.string.hw_gm_air_quality_sensor);
            item_air_purity_sensor.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);
        }
        airList = InitAndaddtoList(airList, item_air_purity_sensor);
        airmenu = InitAndaddmenu(airmenu, airList, R.string.main_carAir);

        if (item_restore_factory == null) {
            item_restore_factory = new SettingItem();
            Object object[][] =
                    {{R.string.space}
                            , {"830200FF"}};
            item_restore_factory.setItemDialogObject(object);
            item_restore_factory.setItemTitleRid(R.string.Restorefactorysettings);
            item_restore_factory.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);
        }
        restList = InitAndaddtoList(restList, item_restore_factory);
        restmenu = InitAndaddmenu(restmenu, restList, R.string.Restorefactorysettings);
    }

    private void ReadSetting(byte[] data, int size) {
        switch (data[2]) {
            case 0x01:
                item_languange.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_languange.setVisible(true);
                break;
            case 0x02:
                item_AutoCompress.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_AutoCompress.setVisible(true);
                break;
            case 0x03:
                item_AutoCycleMode.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_AutoCycleMode.setVisible(true);
                break;
            case 0x04:
                item_AirComfortSet.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_AirComfortSet.setVisible(true);
                break;
            case 0x05:
                item_LeftSeatAutoHot.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_LeftSeatAutoHot.setVisible(true);
                break;
            case 0x06:
                item_RightSeatAutoHot.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_RightSeatAutoHot.setVisible(true);
                break;
            case 0x07:
                item_SpeedWarn.setItemIndex(data[3]);
                item_SpeedWarn.setVisible(true);
                break;
            case 0x08:
                item_MeterVol.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_MeterVol.setVisible(true);
                break;
            case 0x09:
                item_RemodePowerTime.setItemIndex(data[3]);
                item_RemodePowerTime.setVisible(true);
                break;
            case 0x0A:
                item_RemodeStarTime.setItemIndex(data[3]);
                item_RemodeStarTime.setVisible(true);
                break;
            case 0x0B:
                item_TurnMode.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_TurnMode.setVisible(true);
                break;
            case 0x0C:
                item_TelecontrolUnlock.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_TelecontrolUnlock.setVisible(true);
                break;
            case 0x0D:
                item_SpeedLock.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_SpeedLock.setVisible(true);
                break;
            case 0x0E:
                item_AutoUnlock.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_AutoUnlock.setVisible(true);
                break;
            case 0x0F:
                item_TelecontrolWindow.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_TelecontrolWindow.setVisible(true);
                break;
            case 0x10:
                item_FrontWiper.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_FrontWiper.setVisible(true);
                break;
            case 0x11:
                item_AutoWiper.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_AutoWiper.setVisible(true);
                break;
            case 0x12:
                item_Welcome.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_Welcome.setVisible(true);
                break;
            case 0x13:
                item_FoglampTurn.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_FoglampTurn.setVisible(true);
                break;
            case 0x14:
                item_NightLamp.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_NightLamp.setVisible(true);
                break;
            case 0x15:
                item_AutoLampDensity.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_AutoLampDensity.setVisible(true);
                break;
            case 0x16:
                air_obj.leftChairHeat(data[3]);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x17:
                air_obj.rightChairHeat(data[3]);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, 0);
                break;
            case 0x18:
                item_AnionMode.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_AnionMode.setVisible(true);
                break;
            case 0x19:
                item_SeatWelcomeFunc.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_SeatWelcomeFunc.setVisible(true);
                break;
            case 0x1A:
                item_KeyAutoSeat.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_KeyAutoSeat.setVisible(true);
                break;
            case 0x1B:
                item_OutMirror.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_OutMirror.setVisible(true);
                break;
            case 0x1C:
                item_unlock_tip_voice.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_unlock_tip_voice.setVisible(true);
                break;
            case 0x1D:
                item_zn_active_lock.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_zn_active_lock.setVisible(true);
                break;
            case 0x1E:
                item_zn_active_unlock.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_zn_active_unlock.setVisible(true);
                break;
            case 0x1F:
                item_manual_rearview_Angle.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_manual_rearview_Angle.setVisible(true);
                break;
            case 0x20:
                item_auto_rearview_Angle.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_auto_rearview_Angle.setVisible(true);
                if (data[3] == 1) {
                    item_auto_rearview_Angle_2.setVisible(true);
                } else {
                    item_auto_rearview_Angle_2.setVisible(false);
                }
                bodyAccessoriesceList = InitAndaddtoList(bodyAccessoriesceList, item_auto_rearview_Angle_2);
                break;
            case 0x21:
                item_intelligent_welcome_light.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_intelligent_welcome_light.setVisible(true);
                break;
            case 0x22:
                item_right_side_assisted.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_right_side_assisted.setVisible(true);
                break;
            case 0x23:
                item_left_side_assisted.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_left_side_assisted.setVisible(true);
                break;
            case 0x24:
                item_ambient_light_control.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_ambient_light_control.setVisible(true);
                break;
            case 0x25:
                item_air_purity_sensor.setItemIndex(data[3] > 0 ? (data[3] - 1) : 0);
                item_air_purity_sensor.setVisible(true);
                break;
            default:
                break;
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {

    }

    int mCurrentKnobKeyCode = 0;
    byte[] mdata_Knob = null;
    boolean mIsButtonVol = true;
    boolean mIsButtonCW = true;

    private void ReadKnobInfo(byte[] pData, int size) {
        if (pData[2] == 0x10 || pData[2] == 0x11) {
            if (pData[3] > 2) {
                mIsButtonVol = false;
            }
            if (mIsButtonVol) {
                ReadKnob(pData, size);
            } else {
                ReadKnob_2(pData, size);
            }
        } else if (pData[2] == 0x12 || pData[2] == 0x13) {
            if (pData[3] > 2) {
                mIsButtonCW = false;
            }
            if (mIsButtonCW) {
                ReadKnob(pData, size);
            } else {
                ReadKnob_2(pData, size);
            }
        } else {
            ReadKnob(pData, size);
        }
    }

    private void ReadKnob(byte[] pData, int size) {
	 	/*
		 boolean isChange = false;
		 if (mdata_Knob == null) {
			 mdata_Knob = new byte[4];
			 isChange = true;
		 } else {
			 isChange = !isSame(mdata_Knob, pData);
		 }
		 if (!isChange) {
			 return;
		 }
		 */
        if (pData[3] == 0 && (pData[2] != 0x12) && (pData[2] != 0x13)) {
            if (mHandler.hasMessages(HANDLE_KEY_LONG_INFO)) {
                mHandler.removeMessages(HANDLE_KEY_LONG_INFO);
                if (mCurrentKnobKeyCode == OpandoraKeyIndex.KEY_POWER) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
                }
            }

            mCurrentKnobKeyCode = 0;
            return;
        }
        switch (pData[2]) {
            case 0x01://
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(HANDLE_KEY_LONG_INFO, 1200);
                //PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x02://

                break;
            case 0x03://
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_UICC_HOME;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x04://
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_MODE;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x05://
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_BAND;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x06://
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x07://
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x08://
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x09:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_MUTE;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x0A:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_NAV;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x0B:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x0C:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_RETURN;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x0D:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                PerformSWCKey(mCurrentSWCKeyCode);
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                PerformSWCKey(mCurrentSWCKeyCode);
                break;
            case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x12:
                //mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_SMART_CCW;
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                PerformSWCKey(mCurrentKnobKeyCode);
                mCurrentKnobKeyCode = 0;
                break;
            case 0x13:
                //mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_SMART_CW;
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                PerformSWCKey(mCurrentKnobKeyCode);
                mCurrentKnobKeyCode = 0;
                break;
            case 0x21:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_1;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x22:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_2;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x23:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_3;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x24:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_4;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x25:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_5;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x26:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_6;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x27:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_AS;
                PerformSWCKey(mCurrentKnobKeyCode);

                break;
            case 0x28:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_SCAN;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x29:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                PerformSWCKey(mCurrentSWCKeyCode);
                break;
            case 0x2A:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x2B:
                mCurrentKnobKeyCode = K_BACKLIGHT;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x2C:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x2D:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_RANDOM;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x2E:
                mCurrentKnobKeyCode = OpandoraKeyIndex.KEY_REPEAT;
                PerformSWCKey(mCurrentKnobKeyCode);
                break;
            case 0x2F:
                if (CanApp.GetInstance().getActivity() != null) {
                    Util.goToFragment(mServiceContext, HW_SettingFragmet.class.getName());
                }
                break;
        }
    }

    int mVolValue = 0;
    int mSmartValue = 0;
    byte[] mdata_Knob_2 = null;

    private void ReadKnob_2(byte[] pData, int size) {
        // TODO Auto-generated method stub
        // 1 volume ctrl
        boolean isChange = false;
        if (mdata_Knob_2 == null) {
            mdata_Knob_2 = new byte[4];
            isChange = true;
        } else {
            isChange = !isSame(mdata_Knob_2, pData);
        }
        if (!isChange) {
            return;
        }
        if (pData[2] == 0x10) {
            int index = Util.get1byteToShort(pData[3]);
            goToOffset(index, OpandoraKeyIndex.KEY_VOL_ADD);
        } else if (pData[2] == 0x11) { // tune ctrl
            int index = Util.get1byteToShort(pData[3]);
            goToOffset(Math.abs(index), OpandoraKeyIndex.KEY_VOL_DEC);
        } else if (pData[2] == 0x12) { // tune ctrl
            int index = Util.get1byteToShort(pData[3]);
            goToOffset(index, OpandoraKeyIndex.KEY_SMART_CCW);
        } else if (pData[2] == 0x13) { // tune ctrl
            int index = Util.get1byteToShort(pData[3]);
            goToOffset(index, OpandoraKeyIndex.KEY_SMART_CW);
        }
    }

    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

    boolean isSame(byte[] data1, byte[] data2) {
        boolean issame = true;
        //避免数组越界
        int len = data1.length > data2.length ? data2.length : data1.length;
        for (int i = 0; i < len; i++) {
            if (data1[i] != data2[i]) {
                issame = false;
                data1[i] = data2[i];
            }
        }
        return issame;
    }

    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class
                    .getName());
        } else if (imageID == R.drawable.can_power) {
            canActivity.switchFragment(NewEnergyFragment.class.getName());
        }
    }

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        if (HANDLE_KEY_LONG_INFO == msg.what) {
            if (mCurrentKnobKeyCode == OpandoraKeyIndex.KEY_POWER) {
                PerformSWCKey(mCurrentKnobKeyCode);
                mCurrentKnobKeyCode = 0;
            }
        }
    }

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        if (iSettingItem.getItemTitleRid() == R.string.AutomirrorAngle2) {
            iSettingItem.setItemIndex(which);
        }
    }

    //360
    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;
    Handler myHandler = new Handler() {
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case DIALOG_SHOW:
                    break;
                case DISMISS_ICON:
                    layout_360_ctrl = mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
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
    };

    private ImageButton imgv = null;
    private View layout_360_ctrl = null;

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_20_GS4_MIX) {
                switch (v.getId()) {
                    case R.id.camera_change:
                        break;
                    case R.id.backcar_button1://上箭头
                        sendStringCmd("C90401010000");
                        break;
                    case R.id.backcar_button2://下箭头
                        sendStringCmd("C90401020000");
                        break;
                    case R.id.backcar_button3://左箭头
                        sendStringCmd("C90401030000");
                        break;
                    case R.id.backcar_button4://右箭头
                        sendStringCmd("C90401040000");
                        break;
                    case R.id.backcar_button5://OK
                        sendStringCmd("C90401050000");
                        break;
                    case R.id.backcar_button6://垂直泊车
                        sendStringCmd("C90401060000");
                        break;
                    case R.id.backcar_button7://水平泊车
                        sendStringCmd("C90401070000");
                        break;
                    case R.id.backcar_button8://2D/返回
                        sendStringCmd("C90401080000");
                        break;
                    case R.id.btn_hide_right_radar:
                        mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                        break;
                    case R.id.btn_show_right_radar:
                        mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                        break;
                    case R.id.camera_close:
                        handle360Video(false);
                        sendStringCmd("C90401000000");
                        break;
                    case R.id.mute_switch:
                        break;
                    default:
                        break;
                }
            }else if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_19QZ_EV) {
                byte[] data = new byte[3];
                data[0] = (byte) 0xA7;
                data[1] = 0x01;
                switch (v.getId()) {
                    case R.id.camera_change:
                        break;
                    case R.id.camera_close:
                        handle360Video(false);
                        //
                        data[2] = 0x00;
                        sendCmdToCan(data, data.length);
                        break;
                    case R.id.crtl_360_front:
                        data[2] = 0x01;
                        sendCmdToCan(data, data.length);
                        break;
                    case R.id.crtl_360_rear:
                        data[2] = 0x02;
                        sendCmdToCan(data, data.length);
                        break;
                    case R.id.crtl_360_left:
                        data[2] = 0x07;
                        sendCmdToCan(data, data.length);
                        break;
                    case R.id.crtl_360_right:
                        data[2] = 0x08;
                        sendCmdToCan(data, data.length);
                        break;
                    case R.id.btn_hide_right_radar:
                        mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                        break;
                    case R.id.btn_show_right_radar:
                        mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                        break;
                    default:
                        break;
                }
            }

            myHandler.removeMessages(DISMISS_ICON);
            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private void readNewEnergy(byte[] pData, int size) {
        mCanbusData.orderTimeFromHour = Util.getData(pData[2], 0, 3) * 4 + Util.getData(pData[3], 6, 7);
        mCanbusData.orderTimeFromMin = Util.getData(pData[3], 0, 5);
        mCanbusData.orderTimeToHour = Util.getData(pData[4], 0, 3) * 4 + Util.getData(pData[5], 6, 7);
        mCanbusData.orderTimeToMin = Util.getData(pData[5], 0, 5);
        //
//		mCanbusData.isCycle=Util.getData(pData[6],0);
//		mCanbusData.hasMonday=Util.getData(pData[6],1);
//		mCanbusData.hasTuesday=Util.getData(pData[6],2);
//		mCanbusData.hasWendsday=Util.getData(pData[6],3);
//		mCanbusData.hasThursday=Util.getData(pData[6],4);
//		mCanbusData.hasFriday=Util.getData(pData[6],5);
//		mCanbusData.hasSaturday=Util.getData(pData[6],6);
//		mCanbusData.hasSunday=Util.getData(pData[6],7);
        //
        mCanbusData.startDay = Util.getData(pData[7], 0, 2);
        mCanbusData.startHour = Util.getData(pData[7], 3, 7);
        mCanbusData.startMin = Util.getData(pData[8], 2, 7);
        //
        mCanbusData.electricRank = pData[9] & 0xFF;
        mCanbusData.powerStream = pData[10] & 0xFF;
        if (mCanbusData.electricRank > 10) {
            mCanbusData.electricRank = 10;
        }
        if (mCanbusData.powerStream > 10) {
            mCanbusData.powerStream = 10;
        }
        //
        mCanbusData.i_pedal = Util.getData(pData[11], 7);
        mCanbusData.energyRank = Util.getData(pData[11], 0, 1);
        if (mCanbusData.energyRank == 3) {
            mCanbusData.energyRank = 0;
        }
        //
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
        NotifyUI(mCanbusData, 0);
    }

    //空调相关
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
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext,
                    Fragment_AirSetMondeo.class.getName());
        }
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        byte[] data = new  byte[4];
        data[0] = (byte) 0xA8;
        data[1] = 0x02;
        switch(v.getId()) {
            case R.id.air_set_auto:
                data[2] = 0x02;
                break;
            case R.id.air_set_air_off_on:
                data[2] = 0x00;
                break;
            case R.id.air_set_ac:
                data[2] = 0x01;
                break;
            case R.id.air_set_dual:
                data[2] = 0x03;
                break;
            case R.id.air_set_fornt_heat:
                data[2] = 0x06;
                break;
            case R.id.air_set_back_heat:
                data[2] = 0x17;
                break;
            case R.id.air_set_fan_add:
                data[2] = 0x0B;
                break;
            case R.id.air_set_fan_dec:
                data[2] = 0x0C;
                break;
            case R.id.air_set_left_t_add:
                data[2] = 0x0D;
                break;
            case R.id.air_set_left_t_dec:
                data[2] = 0x0E;
                break;
            case R.id.air_set_right_t_add:
                data[2] = 0x0F;
                break;
            case R.id.air_set_right_t_dec:
                data[2] = 0x10;
                break;
            case R.id.air_set_wind_mode:
                data[2] = 0x11;
                break;
            case R.id.air_set_cycle_btn:
                data[2] = 0x15;
                break;
            case R.id.air_set_left_t_add_rear:
                data[2] = 0x1C;
                break;
            case R.id.air_set_left_t_dec_rear:
                data[2] = 0x1D;
                break;
            case R.id.air_set_ion:
                data[2] = 0x1E;
                break;
            case R.id.air_set_ac_max:
                data[2] = 0x20;
                break;
            case R.id.air_set_left_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("83021602");
                }else if(event.getAction() == MotionEvent.ACTION_UP){
                    sendStringCmd("83021601");
                }
                break;
            case R.id.air_set_right_heat:
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    sendStringCmd("83021702");
                }else if(event.getAction() == MotionEvent.ACTION_UP){
                    sendStringCmd("83021701");
                }
                break;
        }
        if( v.getId() != R.id.air_set_left_heat && v.getId() != R.id.air_set_right_heat ){
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                data[3] = 0x01;
                sendCmdToCan(data, data.length);
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                data[3] = 0x00;
                sendCmdToCan(data, data.length);
            }
        }
        return super.callBackOnTouch(v, event);
    }

    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all,
                    air_obj_rear);
        }
        return mAirView_rear;
    }

    public IAir getAirBean_rear(){
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }
}
