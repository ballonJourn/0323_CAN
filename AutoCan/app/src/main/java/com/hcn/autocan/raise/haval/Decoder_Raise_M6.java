package com.hcn.autocan.raise.haval;

import static android.content.Context.LAYOUT_INFLATER_SERVICE;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.Location;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder;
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
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GPS;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.util.VoiceCtrlContants;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * @author lhr
 * 2018-09-30
 */
public class Decoder_Raise_M6 extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "rasise_haval_";
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirViewRear = null;
    private IAir air_obj;
    private IAir air_rear;
    //private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;
    Context mContext = null;
    SharedPreferencesUtil mSharedPreferencesUtil = null;
    private CanData_Raise_Haval mCanbusData;

    int[] AIR_INVISIBLE_ID_H4_P = {
            R.id.air_set_ac_max,
            R.id.air_set_wind_mode,
            R.id.air_set_wind_up,
    };
    int[] VISIBLE_ID_H4_P = {
            R.id.air_set_onoff,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_auto,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
    };

    int[] AIR_INVISIBLE_ID_REAR_H9_P = {
            R.id.air_set_dual_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_back_heat_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_wind_up_down_rear,
    };
    int[] AIR_INVISIBLE_ID_H9_P = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_mode,
    };
    int[] VISIBLE_ID_H9_P = {
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_auto,
            R.id.air_set_dual,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_rear,
            R.id.air_set_front,
            R.id.air_set_air_off_on_rear,
            R.id.air_set_auto_rear,
            R.id.air_set_wind_palle_rear,
            R.id.air_set_wind_pall_down_rear,
            R.id.air_set_wind_down_rear,
            R.id.air_set_left_waist,
            R.id.air_set_right_waist,
            R.id.air_set_left_massage,
            R.id.air_set_right_massage,
            R.id.air_Set_Rear_view,
//            R.id.air_set_wind_mode,
//            R.id.air_set_WindIntensity,
//            R.id.air_set_auto_level,
    };
    int[] AIR_INVISIBLE_ID_NORMAL_P = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_fornt_heat,
            R.id.air_set_back_heat,
            R.id.air_set_wind_mode,
    };
    int[] VISIBLE_ID_NORMAL_P = {
            R.id.air_set_wind_up,
            R.id.air_set_wind_palle,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_down,
            R.id.air_set_wind_up_down,
    };

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_up,
            R.id.air_set_back_heat,
            R.id.air_set_fornt_heat,
            R.id.air_set_air_off_on_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_dual_rear,
//            R.id.air_set_wind_palle_rear,
            R.id.air_set_wind_up_rear,
//            R.id.air_set_wind_down_rear,
//            R.id.air_set_wind_pall_down_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_back_heat_rear,
    };

    int[] VISIBLE_ID = {
//            R.id.air_set_rear,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down
    };

    int[] AIR_INVISIBLE_ID_H7L = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_wind_up,
            R.id.air_set_back_heat,
            R.id.air_set_fornt_heat,
            R.id.air_set_air_off_on_rear,
            R.id.air_set_ac_rear,
            R.id.air_set_dual_rear,
            R.id.air_set_wind_up_rear,
            R.id.air_set_wind_up_down_rear,
            R.id.air_set_fornt_heat_rear,
            R.id.air_set_back_heat_rear,
    };

    int[] VISIBLE_ID_H7L = {
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down
    };

    int[] AIR_INVISIBLE_ID_H6Couple = {
            R.id.air_set_ac_max,
            R.id.air_set_ion,
            R.id.air_set_wind_up,
            R.id.air_set_back_heat,
            R.id.air_set_fornt_heat
    };

    int[] VISIBLE_ID_H6Couple = {
            R.id.air_set_wind_pall_down,
            R.id.air_set_wind_up_down,
            R.id.air_set_right_chair_wind,
            R.id.air_set_left_chair_wind,
            R.id.air_set_left_heat,
            R.id.air_set_right_heat,
    };

    int[][] Menu_AIR = {
       {R.drawable.can_air, R.string.main_carAir},
    };

    int[][] Menu_AIR_PORT = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
    };
    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
    };

    int[][] Menu_HDH6 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[][] Menu_HDH7 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_eq, R.string.main_careq},
            { R.drawable.can_cd, R.string.main_carcd },
            {R.drawable.can_panorama, R.string.raz_chAn_cam },
    };

    int[][] Menu_HDH9 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_eq, R.string.main_careq},
    };

    int[][] Menu_20H9 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_eq, R.string.main_careq},
            {R.drawable.can_panorama, R.string.raz_chAn_cam },
    };

    int[][] Menu_16H6Couple = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_eq, R.string.main_careq},
    };
    int[][] Menu_H2 = {
            {R.drawable.can_setting, R.string.main_canset},
    };
    int[][] Menu_H2S = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };
    int[][] Menu_H4 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
            {R.drawable.can_panorama, R.string.raz_chAn_cam },
    };
    int[][] Menu_H7 = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_air, R.string.main_carAir},
    };

    @Override
    public int[][] getMainMenuItemData() {
        if (Util.isPort()) {
            if (AutoCanBusType.eCBT_RAISE_HAVAL_H9 == CanApp.getCanBusType()
                    ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO) {
                return Menu_HDH9;
            }else if (AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P == CanApp.getCanBusType()
                  ) {
                return Menu_H4;
            }
            return Menu_AIR_PORT;
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_HDH6
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18H6
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H6_RVIDEO
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H6C
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17C_R
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17C_B
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_19
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_LOW
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHENG_FENGJUN5
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHENG_KingKongCannon
                ) {
            //空调、设置、车辆信息
            return Menu_HDH6;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H9
            ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO
            ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8) {
            return Menu_HDH9;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9) {
            return Menu_20H9;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H6_COUPLE_ALL) {
            return Menu_16H6Couple;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2) {
            return Menu_H2;
        } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2S) {
            return Menu_H2S;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H7
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L) {
            //17-19款H7 设置，空调，信息（EQ,CD根据标记位判断，默认无）
            if(!hasEq){
                Menu_HDH7[3][0] = 0;
            }else{
                Menu_HDH7[3][0] = R.drawable.can_eq;
            }
            if(!hasCd) {
                Menu_HDH7[4][0] = 0;
            }else{
                Menu_HDH7[4][0] = R.drawable.can_cd;
            }
            return Menu_HDH7;
        }else if(  AutoCanBusType.eCBT_RAISE_HAVAL_20H4==CanApp.getCanBusType()){
            return Menu_H4;
        }else if( AutoCanBusType.eCBT_RAISE_HAVAL_20F7==CanApp.getCanBusType()){
            //19-20款F7 设置，空调，全景，车辆信息
            return Menu_H4;
        }
        return Menu;
    }

    public Decoder_Raise_M6(Context mContext) {
        super(mContext);
        this.mContext = mContext;
        //
        if(!Util.isSupportPortSecondSerialCtrl()) {
            air_obj = new AIR();
            if (Util.isPort()) {
                if (AutoCanBusType.eCBT_RAISE_HAVAL_H9 == CanApp.getCanBusType()
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8 ) {
                    air_obj.setVisibleID(VISIBLE_ID_H9_P);
                    air_obj.setInvisibleID(AIR_INVISIBLE_ID_H9_P);
                    air_obj.setInvisibleID_REAR(AIR_INVISIBLE_ID_REAR_H9_P);
                } else if (AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P == CanApp.getCanBusType()) {
                    air_obj.setVisibleID(VISIBLE_ID_H4_P);
                    air_obj.setInvisibleID(AIR_INVISIBLE_ID_H4_P);
                } else {
                    air_obj.setVisibleID(VISIBLE_ID_NORMAL_P);
                    air_obj.setInvisibleID(AIR_INVISIBLE_ID_NORMAL_P);
                }
            } else {

                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H6_COUPLE_ALL
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H6C) {
                    air_obj.setVisibleID(VISIBLE_ID_H6Couple);
                    air_obj.setInvisibleID(AIR_INVISIBLE_ID_H6Couple);
                }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L){
                    air_obj.setVisibleID(VISIBLE_ID_H7L);
                    air_obj.setInvisibleID(AIR_INVISIBLE_ID_H7L);
                } else {
                    air_obj.setVisibleID(VISIBLE_ID);
                    air_obj.setInvisibleID(AIR_INVISIBLE_ID);
                }
            }
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

            air_rear = new AIR();
            mAirViewRear = new CanAirWindowDisp(R.layout.ac_layout_all, air_rear);
        }
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        //mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanData_Raise_Haval();
        }
        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();

        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H) {
            mRadarVedioView.SetRadarDisplay(1, true);
        }

        mRadarOnClick = new ChangAnRadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P) {
                    return;
                }
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (mCanbusData.getRightVideo() == 1) {//右视时 不显示360相关内容。
                            return;
                        }
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl = null;
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);

                        Button btn_temp;
                        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2
                                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_R
                                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L
                                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H
                                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2S) {
                            //H2不支持全景切换，后视可切换泊车辅助
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                            btn_temp.setText(R.string.ordinary_mode);
                            btn_temp.setTextSize(16);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                            btn_temp.setText(R.string.side_mode);
                            btn_temp.setTextSize(16);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                            btn_temp.setText(R.string.verticle_mode);
                            btn_temp.setTextSize(16);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                            btn_temp.setVisibility(View.GONE);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                            btn_temp.setVisibility(View.GONE);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                            btn_temp.setVisibility(View.GONE);
                        } else {
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.raise_haval_rear_v);
                            btn_temp.setTextSize(16);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                            btn_temp.setVisibility(View.VISIBLE);
                            btn_temp.setText(R.string.raise_haval_front_v);
                            btn_temp.setTextSize(16);
                            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(150, 60);
                            lp.topMargin = 100;
                            btn_temp.setLayoutParams(lp);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                            btn_temp.setVisibility(View.GONE);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                            btn_temp.setText(R.string.raise_haval_line_v);
                            btn_temp.setTextSize(16);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                            btn_temp.setText(R.string.raise_haval_left_v);
                            btn_temp.setTextSize(16);
                            btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                            btn_temp.setText(R.string.raise_haval_right_v);
                            btn_temp.setTextSize(16);
                        }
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

        if (mEqDataInfo == null) {
            mEqDataInfo = new UIEQDataInfo();
            mEqDataInfo.m_bMaxCurrVol = 40;
            mEqDataInfo.m_bMaxBalance = 21;
            mEqDataInfo.m_bMaxTre = 20;
            mEqDataInfo.m_bMaxBass = 20;
            mEqDataInfo.m_bMaxMid = 20;
//                mEqDataInfo.m_bMaxBoom = 12;
            mEqDataInfo.m_bHaveMute = false;
            mEqDataInfo.m_bHaveReset = false;
            mEqDataInfo.m_bHaveBoom = false;

            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveSurroundSound = true;
            mEqDataInfo.title_sourround = getStr(R.string.RH_surround_sound);
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9){
                mEqDataInfo.m_bHaveOtherSettting = true;
                mEqDataInfo.title_otherSetting = getStr(R.string.Peugeot_EQSetting);
                mEqDataInfo.m_bHaveOnOffTemp = true;
                mEqDataInfo.title_onOffTemp = getStr(R.string.compressed_sound_restore);
            }
            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H9
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO
            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8) {
            checkGpsAvailuable();
        }
        initCdData();
    }

    @Override
    public void RequestData() {
        sendStringCmd("810101");
        sendStringCmd("90027F00");
        sendStringCmd("90023100");
        sendStringCmd("90022900");
        if(AutoCanBusType.eCBT_RAISE_CHANGCHENG_FENGJUN5== CanApp.getCanBusType()){
            sendStringCmd("850111");
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanData_Raise_Haval();
        }
        return mCanbusData;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_air) {
            ((CanActivity) canActivity)
                    .switchFragment(Fragment_AirSetMondeo.class
                            .getName());
        }
        if (imageID == R.drawable.can_setting) {
            ((CanActivity) canActivity)
                    .switchFragment(HW_SettingFragmet.class
                            .getName());
        }

        if (imageID == R.drawable.can_info) {
            ((CanActivity) canActivity)
                    .switchFragment(CarInfoUIFragment.class
                            .getName());
        }
        if (imageID == R.drawable.can_eq) {
            ((CanActivity) canActivity)
                    .switchFragment( UIEQFragment.class
                            .getName());
        }
        if (imageID == R.drawable.can_panorama) {
            handle360Video(true);
        }
        if(imageID == R.drawable.can_cd) {
            if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE){
                sendStringCmd("C0020730");
            }else {
                sendStringCmd("C0020C21");//后装主机进原车CD源发指令给协议盒
            }
            canActivity.switchFragment(CanCDFragment.class.getName());
        }

  }

    private byte[] carinfoArr = null;
    private byte[] pannelArr = null;
    private byte[] airArr = null;
    private byte[] knobArr = null;
    private byte[] rightVArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub

        switch (pData[0]) {
            case 0x21:
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
            case 0x22:
                if (pData[2] == 0x37 || pData[2] == 0x38) {
                    if (pData[3] == 0x01) //按下
                    {
                        if (pData[2] == 0x37) {
                            sendStringCmd("84021C01");
                        } else if (pData[2] == 0x38) {
                            sendStringCmd("84021D01");
                        }

                    } else if (pData[3] == 0x00) //抬起
                    {
                        if (pData[2] == 0x37) {
                            sendStringCmd("84021C00");
                        } else if (pData[2] == 0x38) {
                            sendStringCmd("84021D00");
                        }
                    }
                    return false;
                }
                if (!Util.checkDiff(pData, pannelArr, pData[1], 2)) {
                    return false;
                }
                pannelArr = pData;
                release_type = 2;
                if ((pData[3] & 0xff) == 1) {
                    panelClick(pData[2] & 0xFF);
                    press_type = 2;
                } else if ((pData[3] & 0xff) == 0) {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x23:
                if(Util.isSupportPortSecondSerialCtrl()){
                    return false;
                }
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x29:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_HDH6
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H6_RVIDEO
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18H6
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H9
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2S
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H6C
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P
                        ||  CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HAVAL_20H4
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17C_R
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17C_B
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H7
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20F7
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L) {
                    ReadCarMsg(pData, size);
                }
                break;
            case 0x26:
            case 0x27:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_R
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L
                        ) {
                    ReadRadarInfo_H2R(pData, size);
                } else {
                    ReadRadarInfo(pData, size);
                }
                break;
            case 0x28:
                ReadDoorInfo(pData, size);
                break;
            case 0x30:
                //右视不显示轨迹。
                if (mCanbusData.getRightVideo() == 1) {
                    return false;
                }
                //带全景车型 不显示轨迹
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H7
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L) {
                    return false;
                }

                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_M6
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H9
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H6C
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17C_R
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17C_B
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H6_COUPLE_ALL
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_R
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P
                        || CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HAVAL_20H4
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_19
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_LOW
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHENG_FENGJUN5) {
                    //H6Couple、H6运动版、H2、H9全系、M6、长城炮、H4、F7、17-19款H7、19-20款F7、18款H7蓝标：
                    readAngleInfoM6(pData[2], pData[3]);
                } else {
                    //哈弗H2s、18-19款H6运动版、换代H6：  (详细见协议文档)
                    readAngleInfoHDH6(pData[2], pData[3]);
                }
                break;
            case 0x33:  //只有换代H6 才有旋钮
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_HDH6
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H6_RVIDEO
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18H6
                        || CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HAVAL_20F7
                        || CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HAVAL_19H7
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE) {
                    if (!Util.checkDiff(pData, knobArr, pData[1], 2)) {
                        return false;
                    }
                    knobArr = pData;
                    ReadKnob(pData, size);
                }
                break;
            case 0x40:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P
                        ||AutoCanBusType.eCBT_RAISE_HAVAL_20H4==CanApp.getCanBusType()
                        ||AutoCanBusType.eCBT_RAISE_HAVAL_19H7==CanApp.getCanBusType()
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L
                        || AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE == CanApp.getCanBusType()) {
                    return false;
                }
//                if (mHaveRightVedio == 0) {
//                    break;
//                }
                if (!Util.checkDiff(pData, rightVArr, pData[1], 2)) {
                    return false;
                }
                rightVArr = pData;
                ReadRightVideo(pData, size);
                break;
            case 0x41:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_19
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_LOW
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHENG_FENGJUN5
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P
                        ||AutoCanBusType.eCBT_RAISE_HAVAL_20H4==CanApp.getCanBusType()) {
                    return false;
                }
                if (mHave360 == 0) {
                    break;
                }
                Read360Info(pData, size);
                break;
            case (byte) 0x7F:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            case (byte) 0x31:
                ReadSettingInfo(pData, size);
                break;
            case (byte) 0x37://功放
                ReadEqInfo(pData, size);
                break;
            case (byte) 0x36:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H9
                 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9
                 ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO
                 || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8 ) {
                    readCarInfo2(pData, size);
                }
                break;
            case (byte) 0x34:
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H9
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO) {
                    readRearAirInfo0x34(pData, size);
                    mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                    NotifyUI(mCanbusData, pData[1]);
                }
                break;
            case (byte) 0x35://seat heat
                if(Util.isSupportPortSecondSerialCtrl()){
                    return false;
                }
                if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H7 ||
                        CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_19
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_LOW
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHENG_FENGJUN5
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE) {
                    return false;
                }
                readAirSeat(pData, size);
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x3F://原车配置信息，是否带EQ，CD
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H7
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L) {
                    readH7CarSet(pData);
                }
                break;
            case 0x38://CD信息
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H7
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L ) {
                    readCdInfo(pData);
                }
                break;
            case 0x39:
                if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H7
                        ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L) {
                    readCdMessage(pData, size);
                }
                break;
            case 0x7D:
                ReadCarMsg7D(pData,size);
                break;
        }
        return false;
    }


    /**
     * 售后20220104 左右转向切左右视闪问题：
     * 延时两秒，再关闭右视。
     */
    public static final int MSG_CHECK_RIGHT_VIDEO = 1;
    Handler myRightVideHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case MSG_CHECK_RIGHT_VIDEO:
                    handleRightVideo(false);
                    break;
            }
        }
    };
    /**
     * 1、左舵车，为右视。右舵车，为左视
     *
     * @param pData
     * @param size
     */
    private void ReadCarMsg7D(byte[] pData, int size) {
        {
            switch (pData[2]) {
                case 0x01://灯光
                    int value = (Integer) mSharedPreferencesUtil.get("haval_right_vedio", 0);
                    if (value == 0) {
                        return;
                    }
                    int light_left = Util.getData(pData[3], 4, 4);
                    int light_right = Util.getData(pData[3], 3, 3);
                    Log.i(TAG, "light_left " + light_left);
                    Log.i(TAG, "light_right " + light_right);
                    //右舵车 左转向灯触发左视
                    if (light_left == 1 && value == 1) {
                        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_HAVAL_H2){
                            handleRightVideo(true);
                            myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
                            return;
                        }
                    }
                    //左舵车 右转向灯触发右视
                    if (light_right == 1 && value == 1) {
                        if (CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_HAVAL_H2){
                            handleRightVideo(true);
                            myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
                            return;
                        }
                    }
                    myRightVideHandler.removeMessages(MSG_CHECK_RIGHT_VIDEO);
                    myRightVideHandler.sendEmptyMessageDelayed(MSG_CHECK_RIGHT_VIDEO, 2000);
                    break;
            }
        }
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadSettingInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (Util.getData(pData[2], 0, 3) < 5 & Util.getData(pData[2], 0, 3) > 0) {
            item_follow_home.setItemIndex(Util.getData(pData[2], 0, 3) - 1);
        } else {
            Log.e("ERROR", "ReadSettingInfo followHome");
        }

        if (Util.getData(pData[2], 4, 7) < 5 & Util.getData(pData[2], 4, 7) > 0) {
            item_top_light_time.setItemIndex(Util.getData(pData[2], 4, 7) - 1);
        } else {
            Log.e("ERROR", "ReadSettingInfo topLight");
        }

        if (Util.getData(pData[3], 4, 7) < 7 & Util.getData(pData[3], 4, 7) > 0) {
            item_save_time.setItemIndex(Util.getData(pData[3], 4, 7) - 1);
        } else {
            Log.e("ERROR", "ReadSettingInfo saveTime");
        }

        if (Util.getData(pData[3], 1, 1) < item_mirror.getItemDialogStr()[0].length && Util.getData(pData[3], 1, 1) >= 0) {
            item_mirror.setItemIndex(Util.getData(pData[3], 1, 1));
        } else {
            Log.e("ERROR", "ReadSettingInfo mirror");
        }

        if (Util.getData(pData[5], 5, 5) < item_smart_start.getItemDialogStr()[0].length && Util.getData(pData[5], 5, 5) >= 0) {
            item_smart_start.setItemIndex(Util.getData(pData[5], 5, 5));
        } else {
            Log.e("ERROR", "ReadSettingInfo smart");
        }

        if (Util.getData(pData[3], 3, 3) < item_rain_light.getItemDialogStr()[0].length && Util.getData(pData[3], 3, 3) >= 0) {
            item_rain_light.setItemIndex(Util.getData(pData[3], 3, 3));
        } else {
            Log.e("ERROR", "ReadSettingInfo rainLight");
        }

        if (Util.getData(pData[3], 2, 2) < item_als.getItemDialogStr()[0].length && Util.getData(pData[3], 2, 2) >= 0) {
            item_als.setItemIndex(Util.getData(pData[3], 2, 2));
        } else {
            Log.e("ERROR", "ReadSettingInfo ALS");
        }


        if (Util.getData(pData[3], 0) < itemFrontLightMode.getItemDialogStr()[0].length && Util.getData(pData[3], 0) >= 0) {
            itemFrontLightMode.setItemIndex(Util.getData(pData[3], 0));
        } else {
            Log.e("ERROR", "ReadSettingInfo FrontLight");
        }

        if (Util.getData(pData[4], 7) < itemSeatMemory.getItemDialogStr()[0].length && Util.getData(pData[4], 7) >= 0) {
            itemSeatMemory.setItemIndex(Util.getData(pData[4], 7));
        } else {
            Log.e("ERROR", "ReadSettingInfo SeatMemory");
        }

        if (Util.getData(pData[4], 6) < itemParkSetting.getItemDialogStr()[0].length && Util.getData(pData[4], 6) >= 0) {
            itemParkSetting.setItemIndex(Util.getData(pData[4], 6));
        } else {
            Log.e("ERROR", "ReadSettingInfo ParkSet");
        }

        if (Util.getData(pData[4], 4, 5) < itemAviodThef.getItemDialogStr()[0].length && Util.getData(pData[4], 4, 5) >= 0) {
            itemAviodThef.setItemIndex(Util.getData(pData[4], 4, 5));
        } else {
            Log.e("ERROR", "ReadSettingInfo AvoidThef");
        }

        if (Util.getData(pData[4], 3) < itemDoorControl.getItemDialogStr()[0].length && Util.getData(pData[4], 3) >= 0) {
            itemDoorControl.setItemIndex(Util.getData(pData[4], 3));
        } else {
            Log.e("ERROR", "ReadSettingInfo DoorControl");
        }

        if (Util.getData(pData[4], 2) < itemEletricSidestepSystem.getItemDialogStr()[0].length && Util.getData(pData[4], 2) >= 0) {
            itemEletricSidestepSystem.setItemIndex(Util.getData(pData[4], 2));
        } else {
            Log.e("ERROR", "ReadSettingInfo ElectricSideStep");
        }

        if (Util.getData(pData[4], 1) < itemCarTopMode.getItemDialogStr()[0].length && Util.getData(pData[4], 1) >= 0) {
            itemCarTopMode.setItemIndex(Util.getData(pData[4], 1));
        } else {
            Log.e("ERROR", "ReadSettingInfo TopMode");
        }

        if (Util.getData(pData[4], 0) < itemAllTerrain.getItemDialogStr()[0].length && Util.getData(pData[4], 0) >= 0) {
            itemAllTerrain.setItemIndex(Util.getData(pData[4], 0));
        } else {
            Log.e("ERROR", "ReadSettingInfo AllTerrain");
        }

        if (Util.getData(pData[5], 7) < itemFrontCrashWarningSystem.getItemDialogStr()[0].length && Util.getData(pData[5], 7) >= 0) {
            itemFrontCrashWarningSystem.setItemIndex(Util.getData(pData[5], 7));
        } else {
            Log.e("ERROR", "ReadSettingInfo FrontCrash");
        }

        if (Util.getData(pData[5], 6) < itemAutoParkingSystem.getItemDialogStr()[0].length && Util.getData(pData[5], 6) >= 0) {
            itemAutoParkingSystem.setItemIndex(Util.getData(pData[5], 6));
        } else {
            Log.e("ERROR", "ReadSettingInfo AutoPark");
        }

        if (Util.getData(pData[5], 4) < itemDragCarSetting.getItemDialogStr()[0].length && Util.getData(pData[5], 4) >= 0) {
            itemDragCarSetting.setItemIndex(Util.getData(pData[5], 4));
        } else {
            Log.e("ERROR", "ReadSettingInfo DragCar");
        }

        if (Util.getData(pData[5], 3) < itemLanguage.getItemDialogStr()[0].length && Util.getData(pData[5], 3) >= 0) {
            itemLanguage.setItemIndex(Util.getData(pData[5], 3));
        } else {
            Log.e("ERROR", "ReadSettingInfo language");
        }

        item_front_radar_auto_active.setItemIndex(Util.getData(pData[5],2,2));

        item_save_collition_assist.setItemIndex(Util.getData(pData[6],7,7));
        item_padestrian_assist.setItemIndex(Util.getData(pData[6],6,6));
        if(Util.getData(pData[6],4,5)>=0&&Util.getData(pData[6],4,5)<=2) {
            item_warn_sensity.setItemIndex(Util.getData(pData[6], 4, 5));
        }
        item_lane_offset_warn.setItemIndex(Util.getData(pData[6],3,3));
        item_lane_keeping_assist.setItemIndex(Util.getData(pData[6],2,2));
        item_lane_mid_keeping.setItemIndex(Util.getData(pData[6],1,1));
        item_traffic_msg.setItemIndex(Util.getData(pData[6],0,0));

        item_merge_line_assist.setItemIndex(Util.getData(pData[7],7,7));
        item_open_door_warn.setItemIndex(Util.getData(pData[7],6,6));
        item_backcar_side_assist.setItemIndex(Util.getData(pData[7],5,5));
        item_fatigue_drive_tips.setItemIndex(Util.getData(pData[7],4,4));
        item_side_protect.setItemIndex(Util.getData(pData[7],3,3));
        if(Util.getData(pData[7],0,2)>=0&&Util.getData(pData[7],0,2)<=2) {
            item_front_support_sensity.setItemIndex(Util.getData(pData[7],0,2));
        }

        itemCruiseMode.setItemIndex(Util.getData(pData[8],7));
        itemEmergencyBrakeFlash.setItemIndex(Util.getData(pData[8],6));
        item_OverSpeedAlarm.setItemIndex(Util.getData(pData[8],5));
        itemOverSpeedSensitivity.setItemIndex(Util.getData(pData[8],0,4));
        itemOffUnlock.setItemIndex(Util.getData(pData[9],7));
        itemLowSpeedBrake.setItemIndex(Util.getData(pData[9],6));
        itemDynamicDirectionStill.setItemIndex(Util.getData(pData[9],5));
        itemAngleAlarm.setItemIndex(Util.getData(pData[9],4));
        itemSpeedLock.setItemIndex(Util.getData(pData[9],2,3));
        itemTurnMode.setItemIndex(Util.getData(pData[9],0,1));
        itemSeatWelcome.setItemIndex(Util.getData(pData[10],7));
        itemElectricSidePedal.setItemIndex(Util.getData(pData[10],6));
        itemFrontBrush.setItemIndex(Util.getData(pData[10],2,3));
        itemSeekCarMode.setItemIndex(Util.getData(pData[10],0,1));
        itemPanelColorSet.setItemIndex(Util.getData(pData[11],0,3));
        item_drive_mode_switch.setItemIndex(Util.getData(pData[11],7));
        item_dynamic_turn_aisst.setItemIndex(Util.getData(pData[11],6));
        item_steer_out.setItemIndex(Util.getData(pData[11],5));
        item_wireless_charge.setItemIndex(Util.getData(pData[11],4));

//			initSetting();
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData
     * @param size
     */
    private void Read360Info(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mCanbusData.setStatus_360(pData[2]);
        if (mCanbusData.getStatus_360() == 0) {
            handle360Video(false);
        } else if (mCanbusData.getStatus_360() == 1) {
            handle360Video(true);
        }
    }

    int old_knob = 0;

    private void ReadKnob(byte[] pData, int size) {
        // TODO Auto-generated method stub
        PerformSWCKey(OpandoraKeyIndex.KEY_MODE);
        old_knob = pData[2];
    }

    private void panelClick(int keyCode) {
        // TODO Auto-generated method stu
        if (mCurrentSWCKeyCode != 0
                || mbSWCLongPress == true) {
            return;
        }
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keyCode) {
            case 0x01:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x21:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x22:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x29://下一曲，菜单右
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x30:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x31:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x32:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x33:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x34:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x35:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x36:
                // yhf 睿志诚反馈红标车型开小灯会跟进入NAV有冲突，所以屏蔽处理
                if(CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_HAVAL_H2_R) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                }
                break;
            case 0x39:
                if (mServiceContext != null) {
                    Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
                }
                break;
            case 0x3A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_RETURN;
                break;
            case 0x3B:
                //repeat
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_REPEAT;
                break;
            case 0x3C:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_EQ;
                break;
            case 0x40:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x41:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x42:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x43:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x44:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            default:
                break;
        }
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

        if (pData[0] == 0x26) {
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 7);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 7);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 7);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5], 7);
            mRadarView.mRearLeft = getRadarLevel(pData[2], 7);
            mRadarView.mRearMidLeft = getRadarLevel(pData[3], 7);
            mRadarView.mRearMidRight = getRadarLevel(pData[4], 7);
            mRadarView.mRearRight = getRadarLevel(pData[5], 7);
        }
        if (pData[0] == 0x27) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 7);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 7);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 7);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 7);
            mRadarView.mFrontLeft = getRadarLevel(pData[2], 7);
            mRadarView.mFrontMidLeft = getRadarLevel(pData[3], 7);
            mRadarView.mFrontMidRight = getRadarLevel(pData[4], 7);
            mRadarView.mFrontRight = getRadarLevel(pData[5], 7);
        }

        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            int radarWindow = (Integer) mSharedPreferencesUtil.get("RZC_GW_RADARWINDOW",0);
            if (radarWindow == 1){
                mRadarView.Refresh();
            }
        }
    }

    private int getRadarLevel_H2R(int data) {
        int radarData = 0;
        radarData = data & 0xff;
        int level_temp = 0;
        switch (radarData) {
            case 0:
                level_temp = 8;
                break;
            case 1:
                level_temp = 1;
                break;
            case 2:
                level_temp = 3;
                break;
            case 3:
                level_temp = 5;
                break;
            case 4:
                level_temp = 7;
                break;

            default:
                level_temp = 8;
                break;
        }
        return level_temp;
    }

    private void ReadRadarInfo_H2R(byte[] pData, int size) {
        // TODO Auto-generated method stub

        if (pData[0] == 0x26) {
            mRadarVedioView.mRearLeft = getRadarLevel_H2R(pData[2]);
            mRadarVedioView.mRearMidLeft = getRadarLevel_H2R(pData[3]);
            mRadarVedioView.mRearMidRight = getRadarLevel_H2R(pData[4]);
            mRadarVedioView.mRearRight = getRadarLevel_H2R(pData[5]);
            mRadarView.mRearLeft = getRadarLevel_H2R(pData[2]);
            mRadarView.mRearMidLeft = getRadarLevel_H2R(pData[3]);
            mRadarView.mRearMidRight = getRadarLevel_H2R(pData[4]);
            mRadarView.mRearRight = getRadarLevel_H2R(pData[5]);
        }
//		   if(pData[0]==0x27) {
//			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2],4);
//			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],4);
//			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4],4);
//			mRadarVedioView.mFrontRight = getRadarLevel(pData[5],4);
//			mFrontRadarView.mFrontLeft = getRadarLevel(pData[2],4);
//			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3],4);
//			mFrontRadarView.mFrontMidRight =getRadarLevel(pData[4],4);
//			mFrontRadarView.mFrontRight = getRadarLevel(pData[5],4);
//		   }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            int radarWindow = (Integer) mSharedPreferencesUtil.get("RZC_GW_RADARWINDOW",0);
            if (radarWindow == 1){
                mRadarView.Refresh();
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
                    level_temp = 1;
                } else if (radarData == 2) {
                    level_temp = 3;
                } else if (radarData == 3) {
                    level_temp = 5;
                } else if (radarData == 4) {
                    level_temp = 7;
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
    int old_left_t_data = 0;
    int old_right_t_data = 0;
    int old_outdoor_data = 0;
    int temp_unit = 1;

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        //		air_obj.ACMax(Util.getData(pData[2],5,5));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));
        air_obj.dual(Util.getData(pData[2], 2, 2));
        air_obj.frontDisFog(Util.getData(pData[2], 0, 0));
        air_obj.rearDisFog(Util.getData(pData[2], 1, 1));

        air_obj.windMode(dealWindMode(pData[3]));

        air_obj.windLevelMax(8);
        air_obj.windLevel(pData[4]);

        //温度根绝数值范围区分
        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[5] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else if ((pData[5] & 0xFF) <= 0x11) {
            air_obj.setLeftTemp((pData[5] & 0xFF) + getStr(R.string.hw_haval_air_level));
        } else {
            float temp = ((float) (Util.get1byteToShort(pData[5]) - 0x74) / 2) + 18;
            air_obj.setLeftTemp("" + temp + "℃");
        }

        if ((pData[6] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LOW");
        } else if ((pData[6] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else if ((pData[6] & 0xFF) <= 0x11) {
            air_obj.setRightTemp((pData[6] & 0xFF) + getStr(R.string.hw_haval_air_level));
        } else {
            float temp = ((float) (Util.get1byteToShort(pData[6]) - 0x74) / 2) + 18;
            air_obj.setRightTemp("" + temp + "℃");
        }
        //所有车型都显示环境温度
        float outdoorTemp = (Util.get1byteToShort(pData[7]) * 0.5f - 40);
        int outdoorData = Util.get1byteToShort(pData[7]);
        if (outdoorData != old_outdoor_data) {
            mCanbusData.outdoortemp = String.format("%.1f", outdoorTemp)
                    + mServiceContext.getString(R.string.Centigrade);
            mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
            NotifyUI(mCanbusData, pData[1]);
            old_outdoor_data = outdoorData;
            return;
        }

        if (Util.isPort()) {
            if ((air_obj.getPowerFlag() == 1
                    || air_obj.getWind_level() >= 0)
                    && CanApp.air_show) {
                if (mAirViewRear.getShow()) {
                    mAirViewRear.HideMsg();
                }
                mAirView.mIsRearUpdate = false;
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        } else {
            if ((air_obj.getPowerFlag() == 1
                    || air_obj.getWind_level() > 0)
                    && CanApp.air_show) {
                if (mAirViewRear.getShow()) {
                    mAirViewRear.HideMsg();
                }
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }
    }

    private String getTempC(int data) {
        String result = "";
        if ((data & 0xFF) == 0x00) {
            result = "LOW";
        } else if ((data & 0xFF) == 0xFF) {
            result = "HI";
        } else {
            float temp = ((float) (Util.get1byteToShort(data) - 0x74) / 2) + 18;
            result = "" + temp + "℃";
        }
        return result;
    }
    private void readRearAirInfo0x34(byte[] pData, int size) {

        air_rear.airPower(Util.getData(pData[2], 7, 7));
        air_rear.autoMode(Util.getData(pData[2], 6));
        air_rear.dual(Util.getData(pData[2], 5));
        air_rear.windMode(dealWindMode(pData[3]));
        air_rear.windLevelMax(8);
        air_rear.windLevel(pData[4]);
        air_rear.setLeftTemp(getTempC(pData[5]));
        air_rear.setRightTemp(getTempC(pData[5]));
        // air_rear.setRightTemp("Rear");

        if (air_rear.getPowerFlag() == 1 && CanApp.air_show) {
            if (mAirView.getShow() == true) {
                mAirView.HideMsg();
            }
            mAirViewRear.mIsRearUpdate = true;
            mAirViewRear.Refresh();
        } else {
            if (mAirViewRear.getShow()) {
                mAirViewRear.HideMsg();
            }
        }

    }

    int old_rear_heat_data = 0;

    private void readAirSeat(byte[] pData, int size) {

        air_obj.leftChairHeat(Util.getData(pData[2], 4, 7));
        air_obj.rightChairHeat(Util.getData(pData[2], 0, 3));
        air_rear.leftChairHeat(Util.getData(pData[3], 0, 3));
        air_obj.leftChairWind(Util.getData(pData[4], 4, 7));
        air_obj.rightChairWind(Util.getData(pData[4], 0, 3));
        air_obj.leftMassage(Util.getData(pData[5], 4, 7));
        air_obj.rightMassage(Util.getData(pData[5], 0, 3));
        air_obj.leftWaist(Util.getData(pData[6], 4, 7));
        air_obj.rightWaist(Util.getData(pData[6], 0, 3));
        // air_rear.setRightTemp("Rear");

        int oldRearHeatData = Util.getData(pData[3], 0, 3);
        if (oldRearHeatData != old_rear_heat_data) {
            if (mAirView.getShow() == true) {
                mAirView.HideMsg();
            }
            mAirViewRear.mIsRearUpdate = true;
            mAirViewRear.Refresh();
            old_rear_heat_data = oldRearHeatData;
            return;
        }

        if (CanApp.air_show) {
            if (mAirViewRear.getShow() == true) {
                mAirViewRear.HideMsg();
            }
            mAirView.mIsRearUpdate = false;
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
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
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x09:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0B://上一曲，菜单左
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0C://下一曲，菜单右
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x0E:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x10:
                if( !Util.isAppInstalled(mContext,Util.WECHAT_PACKAGE_NAME)){
                    showToast(getStr(R.string.str_app_not_installed));
                }else {
                    Util.JumpToApp(mContext, Util.WECHAT_PACKAGE_NAME, Util.WECHAT_CLASS_NAME);
                }
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

    }

    private void showToast(String toastStr){
        Toast.makeText(CanApp.GetInstance().getActivity(), toastStr ,Toast.LENGTH_SHORT).show();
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
            if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
                PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
            } else {
                PerformSWCKey(mCurrentSWCKeyCode);
            }
        }
        if (mbSWCLongPress && mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_CALL_OFF) {
            mHandler.postAtTime(new Runnable() {
                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_R
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2S) {
                        //H2 发送指令给Can，由Can输出高电平控制主机进后视
                        byte[] data = new byte[3];
                        data[0] = (byte) 0x83;
                        data[1] = (byte) 0x01;
                        data[2] = (byte) 0x01;
                        sendCmdToCan(data, data.length);
                    } else {//进入和退出右视
                        byte[] data = new byte[4];
                        data[0] = (byte) 0x83;
                        data[1] = (byte) 0x02;
                        data[2] = (byte) 0x1A;
                        data[3] = (byte) 0x00;
                        sendCmdToCan(data, data.length);
                        if (mCanbusData.getRightVideo() == 1) {
                            data[2] = 0x00;
                        } else {
                            data[2] = 0x01;
                        }
                        ReadRightVideo(data, data.length);
                    }

                }
            }, 100);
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
            case OpandoraKeyIndex.KEY_CALL_OFF:
                if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_CALL_OFF) {
                    Log.e("TEST", "mCurrentSWCKeyCode == CALL_OFF");
                    mHandler.postAtTime(new Runnable() {

                        @Override
                        public void run() {
                            // TODO Auto-generated method stub
                            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2
                                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_R
                                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L
                                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H
                                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2S) {
                                //H2 发送指令给Can，由Can输出高电平控制主机进后视
                                byte[] data = new byte[3];
                                data[0] = (byte) 0x83;
                                data[1] = (byte) 0x01;
                                data[2] = (byte) 0x01;
                                sendCmdToCan(data, data.length);
                            } else {
                                byte[] data = new byte[4];
                                data[0] = (byte) 0x83;
                                data[1] = (byte) 0x02;
                                data[2] = (byte) 0x1A;
                                data[3] = (byte) 0x01;
                                sendCmdToCan(data, data.length);
                            }
                        }
                    }, 100);
                }
                break;
            case OpandoraKeyIndex.KEY_MODE:// 长按切源为进设置
                PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
                break;
            case Besturn16B50Decoder.SHORT_PRESS_RPT:// 长按RPT进导航
                PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
                break;
            default:
                break;
        }

        mSWCKeyIntervalTime = System.currentTimeMillis();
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
            case 0x06:
                return MyContants.WM_UP_PARALLEL;
            case 0x07:
                return MyContants.WM_UP_PARALLEL_DOWN;
            default:
                break;
        }
        return 0;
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
     */

    private void readAngleInfoM6(byte dataH, byte dataL) {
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

        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    private void readAngleInfoHDH6(byte dataH, byte dataL) {
        int eps = 0;
        int direction = 0;
        int flag = dataL & 0x01;
        if (flag == 0) {
            direction = 1;
        } else {
            direction = -1;
        }
        int msb = ((dataH & 0xff) << 8);
        int lsb = (dataL & 0xff);
        eps = (lsb + msb) / 200;

        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);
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
    public IAir getAirBean_rear() {
        if (air_rear == null) {
            air_rear = new AIR();
        }
        return air_rear;
    }

    @Override
    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirViewRear == null) {
            mAirViewRear = new CanAirWindowDisp(R.layout.ac_layout_all, air_rear);
        }
        return mAirViewRear;
    }


    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        if (AutoCanBusType.eCBT_RAISE_HAVAL_19H7 == CanApp.getCanBusType()
                ||AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H == CanApp.getCanBusType()
                ||AutoCanBusType.eCBT_RAISE_HAVAL_20F7 == CanApp.getCanBusType()
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L) {
            byte[] mediaArr = new byte[8];
            mediaArr[0] = (byte) 0xC3;
            mediaArr[1] = (byte) 0x06;

            mediaArr[2] = Util.LoByte((char) mCurrentIndex);
            mediaArr[3] = Util.HiByte((char) mCurrentIndex);
            mediaArr[4] = Util.LoByte((char) mTotleIndex);
            mediaArr[5] = Util.HiByte((char) mTotleIndex);
            mediaArr[6] = (byte) mMinute;
            mediaArr[7] = (byte) mSecond;
            sendCmdToCan(mediaArr, mediaArr.length);
            mediaArr = null;

            if (mTitle != null) {
                if (mTitle.length() > 20) {
                    mTitle = mTitle.substring(0, 19) + "...";
                }
            }
            int length_title = 0;
            try {
                length_title = mTitle.getBytes("UTF-8").length;

            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            byte[] title_arr = new byte[length_title + 3];
            for (int index = 0; index < title_arr.length; index++) {
                title_arr[index] = (byte) 0x00;
            }
            title_arr[0] = (byte) 0xC4;
            title_arr[1] = (byte) 0x22;
            title_arr[2] = 0x09;
            sendSrcCmdByCharSet(title_arr, mTitle, 3, "UTF-8");
            title_arr = null;

            int len_atist = 0;
            if (mArtist != null) {
                if (mArtist.length() > 20) {
                    mArtist = mArtist.substring(0, 19) + "...";
                }
            }
            try {
                len_atist = mArtist.getBytes("UTF-8").length;

            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            byte[] mArtistArr = new byte[len_atist + 3];
            for (int index = 0; index < mArtistArr.length; index++) {
                mArtistArr[index] = (byte) 0x00;
            }
            mArtistArr[0] = (byte) 0xC6;
            mArtistArr[1] = (byte) 0x22;
            mArtistArr[2] = 0x03;
            sendSrcCmdByCharSet(mArtistArr, mArtist, 3, "UTF-8");
            mArtistArr = null;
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
    public boolean RadioInfo() {
        // TODO Auto-generated method stub
        if (AutoCanBusType.eCBT_RAISE_HAVAL_19H7 == CanApp.getCanBusType()
                ||AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H == CanApp.getCanBusType()
                ||AutoCanBusType.eCBT_RAISE_HAVAL_20F7 == CanApp.getCanBusType()
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L) {
            byte[] radioArr = new byte[6];
            radioArr[0] = (byte) 0xC2;
            radioArr[1] = 0x04;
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
            sendCmdToCan(radioArr, radioArr.length);
            radioArr = null;

            byte[] title_arr = new byte[36];
            for (int index = 0; index < title_arr.length; index++) {
                title_arr[index] = (byte) 0x00;
            }
            title_arr[0] = (byte) 0xC4;
            title_arr[1] = (byte) 0x22;
            String mBand = "";
            if (RadioInfoData.RadioInfo_band < 3) //fm
            {
                title_arr[2] = (byte)(RadioInfoData.RadioInfo_band + 1);
                mBand =(RadioInfoData.RadioInfo_Freq / 100) + "." + (RadioInfoData.RadioInfo_Freq % 100)+ "MHz";
            } else { //am
                title_arr[2] = (byte)(RadioInfoData.RadioInfo_band + 1);
                mBand = RadioInfoData.RadioInfo_Freq + "KHz";
            }
            sendSrcCmdByCharSet(title_arr, mBand, 3, "UTF-8");
            title_arr = null;
        }
        return false;
    }

    @Override
    public void BtInfo(int type) {
        super.BtInfo(type);
        if (AutoCanBusType.eCBT_RAISE_HAVAL_19H7 == CanApp.getCanBusType()
                ||AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H == CanApp.getCanBusType()
                ||AutoCanBusType.eCBT_RAISE_HAVAL_20F7 == CanApp.getCanBusType()
                ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L) {
            int btStatus=0;
            if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
                btStatus = 0x02;
            } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                btStatus = 0x04;
            } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                btStatus = 0x01;
            }
            if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                sendStringCmd("C50100");
            }
            String btNum = "" + BTinfo.mBTCALLNumber;
            if (btNum.length() == 0) {
                return;
            }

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

    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub

    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

    public boolean callBackOnTouch_H4_P(View v, MotionEvent event) {
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0xE0;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x01;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x03;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x03;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x02;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x05;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x04;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x08;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x08;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x07;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x07;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0A;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0A;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x09;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x09;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0B;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0B;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0C;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0C;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0D;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0D;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_chair_wind:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x0E;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x0E;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fornt_heat:
                if(event.getAction()==MotionEvent.ACTION_UP) {
                    cmdByte[2]=0x13;
                    cmdByte[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    cmdByte[2]=0x13;
                    cmdByte[3]=0x01;
                }
                break;
            case R.id.air_set_back_heat:
                if(event.getAction()==MotionEvent.ACTION_UP) {
                    cmdByte[2]=0x14;
                    cmdByte[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    cmdByte[2]=0x14;
                    cmdByte[3]=0x01;
                }
                break;
            case R.id.air_set_auto:
                if(event.getAction()==MotionEvent.ACTION_UP) {
                    cmdByte[2]=0x15;
                    cmdByte[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    cmdByte[2]=0x15;
                    cmdByte[3]=0x01;
                }
                break;
            case R.id.air_set_ac:
                if(event.getAction()==MotionEvent.ACTION_UP) {
                    cmdByte[2]=0x17;
                    cmdByte[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    cmdByte[2]=0x17;
                    cmdByte[3]=0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_up_down:
                if(event.getAction()==MotionEvent.ACTION_UP) {
                    cmdByte[2]=0x20;
                    cmdByte[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    cmdByte[2]=0x20;
                    cmdByte[3]=0x01;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if(event.getAction()==MotionEvent.ACTION_UP) {
                    cmdByte[2]=0x21;
                    cmdByte[3]=0x00;
                } else if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    cmdByte[2]=0x21;
                    cmdByte[3]=0x01;
                }
                break;
            default:
                break;
        }
        if (event.getAction() != MotionEvent.ACTION_MOVE) {
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }
        return true;
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P) {
            callBackOnTouch_H4_P(v,event);
            return super.callBackOnTouch(v, event);
        }
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0x84;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x10;
                    cmdByte[3] = 0x01;
                }

                break;

            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x11;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x11;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x22;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x22;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_dual:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x23;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x23;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x13;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x13;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_up:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x15;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x15;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1A;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1A;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_palle:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x18;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x18;
                    cmdByte[3] = 0x01;
                }
                break;

            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1C;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1C;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1D;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1D;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1E;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1E;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1F;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1F;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x20;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x21;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x21;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_pall_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x19;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_up_down:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x1B;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x1B;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_heat:
                if (AutoCanBusType.eCBT_RAISE_HAVAL_H9 == CanApp.getCanBusType()
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8 ) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x24;
                        cmdByte[3] = 0x00;
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        cmdByte[2] = 0x24;
                        cmdByte[3] = 0x01;
                    }
                } else {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x2C;
                        if (air_obj.getLeftChairHeat() == 3) {
                            cmdByte[3] = 0x00;
                        } else {
                            cmdByte[3] = (byte) (air_obj.getLeftChairHeat() + 1);
                        }
                    }
                }
                break;
            case R.id.air_set_right_heat:
                if (AutoCanBusType.eCBT_RAISE_HAVAL_H9 == CanApp.getCanBusType()
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x25;
                        cmdByte[3] = 0x00;
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        cmdByte[2] = 0x25;
                        cmdByte[3] = 0x01;
                    }
                } else {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x2D;
                        if (air_obj.getRightChairHeat() == 3) {
                            cmdByte[3] = 0x00;
                        } else {
                            cmdByte[3] = (byte) (air_obj.getRightChairHeat() + 1);
                        }
                    }
                }
                break;
            case R.id.air_set_left_chair_wind:
                if (AutoCanBusType.eCBT_RAISE_HAVAL_H9 == CanApp.getCanBusType()
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x26;
                        cmdByte[3] = 0x00;
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        cmdByte[2] = 0x26;
                        cmdByte[3] = 0x01;
                    }
                } else {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x2E;
                        if (air_obj.getLeftChairWind() == 3) {
                            cmdByte[3] = 0x00;
                        } else {
                            cmdByte[3] = (byte) (air_obj.getLeftChairWind() + 1);
                        }
                    }
                }
                break;
            case R.id.air_set_right_chair_wind:
                if (AutoCanBusType.eCBT_RAISE_HAVAL_H9 == CanApp.getCanBusType()
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO
                        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x27;
                        cmdByte[3] = 0x00;
                    } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        cmdByte[2] = 0x27;
                        cmdByte[3] = 0x01;
                    }
                } else {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        cmdByte[2] = 0x2F;
                        if (air_obj.getRightChairWind() == 3) {
                            cmdByte[3] = 0x00;
                        } else {
                            cmdByte[3] = (byte) (air_obj.getRightChairWind() + 1);
                        }
                    }
                }
                break;
            case R.id.air_set_air_off_on_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = (byte) 0x81;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x81;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_auto_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = (byte) 0x82;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x82;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = (byte) 0x83;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x83;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_fan_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = (byte) 0x84;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x84;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_add_rear:
            case R.id.air_set_right_t_add_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = (byte) 0x85;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x85;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec_rear:
            case R.id.air_set_right_t_dec_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = (byte) 0x86;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x86;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_palle_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = (byte) 0x87;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x87;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_pall_down_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = (byte) 0x88;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x88;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_wind_down_rear:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = (byte) 0x89;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = (byte) 0x89;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_massage:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x28;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x28;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_massage:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x29;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x29;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_waist:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x2A;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x2A;
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_right_waist:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[2] = 0x2B;
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[2] = 0x2B;
                    cmdByte[3] = 0x01;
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
        sendCarType();
    }

    private void sendCarType() {
        if (time == null) {
            time = new Time();
        }
        time.setToNow();
        if (time.second % 3 == 0) {
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_M6
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H6_RVIDEO) {
                sendStringCmd("850105");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2S) {
                sendStringCmd("850104");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17C_R) {
                sendStringCmd("850106");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17C_B) {
                sendStringCmd("850107");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18H6) {
                if (Util.isPort()) {
                    sendStringCmd("850105");
                } else {
                    sendStringCmd("850108");
                }
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H9
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9) {
                sendStringCmd("850109");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H6_COUPLE_ALL) {
                sendStringCmd("85010A");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H6C) {
                sendStringCmd("85010B");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2) {
                sendStringCmd("850101");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H) {
                sendStringCmd("850102");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_R) {
                sendStringCmd("850103");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_HDH6
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H) {
                sendStringCmd("85010C");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H7
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L) {
                sendStringCmd("85010D");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_19) {
                sendStringCmd("850120");
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P
                    ||AutoCanBusType.eCBT_RAISE_HAVAL_20H4==CanApp.getCanBusType()) {
                sendStringCmd("85010E");
            }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20F7){
                sendStringCmd("85010F");
            }
            else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO){
                sendStringCmd("850110");
            } else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHENG_FENGJUN5){
                sendStringCmd("850111");
            }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHENG_KingKongCannon){
                sendStringCmd("850121");
            }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHENG_05_09H3){
                sendStringCmd("850112");
            }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE){
                sendStringCmd("850122");
            }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_LOW){
                sendStringCmd("850123");
            }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8){
                sendStringCmd("850125");
            }
        }
    }


    Time time = null;
    int old_minute = -1;

    private void sendTimeInfo() {
        time = new Time();
        time.setToNow();
        if (old_minute == time.minute) {
            time = null;
            return;
        }

        byte[] srcCmd = new byte[5];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0x83;
        srcCmd[1] = (byte) 0x03;
        srcCmd[2] = (byte) 0x03;
        srcCmd[3] = (byte) time.hour;
        srcCmd[4] = (byte) time.minute;
        old_minute = time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }


    ISettingItem item_follow_home ;
    ISettingItem item_top_light_time;
    ISettingItem item_save_time;
    //后视镜折叠
    ISettingItem item_mirror ;
    //智能启停
    ISettingItem item_smart_start;
    //雨量光线传感器
    ISettingItem item_rain_light;
    ISettingItem item_als;
    //H9 前灯模式设置
    ISettingItem itemFrontLightMode;
    //座椅记忆设置
    ISettingItem itemSeatMemory;
    //泊车设置
    ISettingItem itemParkSetting;
    //防盗预防设置
    ISettingItem itemAviodThef;
    //门控设置
    ISettingItem itemDoorControl;
    //电动侧踏系统
    ISettingItem itemEletricSidestepSystem;
    //车顶模式
    ISettingItem itemCarTopMode;
    //全地形
    ISettingItem itemAllTerrain;
    //前碰撞预警系统
    ISettingItem itemFrontCrashWarningSystem;
    //自动紧急制动系统
    ISettingItem itemAutoParkingSystem;
    //拖车设置
    ISettingItem itemDragCarSetting;
    //自动泊车设置
    ISettingItem itemAutoParkSetting ;
    //指南针信息
    ISettingItem itemCompassInfo ;
    //语言
    ISettingItem itemLanguage;
    //转向模式
    ISettingItem itemTrunMode ;
    //前雷达自动激活
    ISettingItem item_front_radar_auto_active;

    //////////////// 20F7 start
     // 碰撞安全辅助
    ISettingItem item_save_collition_assist;
   //行人安全辅助
    ISettingItem item_padestrian_assist;
    //前向辅助系统 预警灵敏度 0x32
    ISettingItem item_front_support_sensity;
    // 预警灵敏度0x33 车道偏离系统
    ISettingItem item_warn_sensity;
    // 车道偏移预警
    ISettingItem item_lane_offset_warn;
    // 车道保持辅助
    ISettingItem item_lane_keeping_assist;
    // 车道居中保持
    ISettingItem item_lane_mid_keeping;
    // 交通标志信息
    ISettingItem item_traffic_msg;
    // 并线辅助
    ISettingItem item_merge_line_assist;
    // 开门预警
    ISettingItem item_open_door_warn;
    //倒车侧向辅助
    ISettingItem item_backcar_side_assist;
    // 疲劳驾驶提醒
    ISettingItem item_fatigue_drive_tips;
    // 侧翼保护
    ISettingItem item_side_protect;
    //////////////// 20F7 end
    //------->20H9
    // 交通标志信息
    ISettingItem item_OverSpeedAlarm = new SettingItem();
    //长城炮新增设置项 start
    //驾驶模式开关记忆
    ISettingItem item_drive_mode_switch;
    //动态方向稳定辅助
    ISettingItem item_dynamic_turn_aisst;
    //方向盘未回正提醒
    ISettingItem item_steer_out;
    //无线充电
    ISettingItem item_wireless_charge;

    ISettingItem item_Right_Light_Video = new SettingItem();

    //长城炮设置项 end
    String[][] str0x38 = {
            {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)} ,
            {"83023800","83023801"}
    };
    //巡航模式
    ISettingItem itemCruiseMode = new SettingItem();
    String[][] str0x3E ={
            {getStr(R.string.intelligent_cruise_support),getStr(R.string.auto_adaptive_cruise)} ,
            {"83023E00","83023E01"}
    };
    //低速紧急制动
    ISettingItem itemLowSpeedBrake = new SettingItem();
    String[][] str0x3F = {
            {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)} ,
            {"83023F00","83023F01"}
    };
    //超速报警灵敏度
    ISettingItem itemOverSpeedSensitivity = new SettingItem();
    String[][] str0x40 = {
            {"-10km","-9km","-8km","-7km","-6km","-5km","-4km","-3km","-2km","-1km","0km"
                    ,"+1km","+2km","+3km","+4km","+5km","+6km","+7km","+8km","+9km","+10km"} ,
            {"83024000","83024001","83024002","83024003","83024004"
                    ,"83024005","83024006","83024007","83024008","83024009"
                    ,"8302400A","8302400B","8302400C","8302400D","8302400E"
                    ,"8302400F","83024010","83024011","83024012","83024013","83024014"}
    };
    //熄火解锁
    ISettingItem itemOffUnlock = new SettingItem();
    String[][] str0x41 = {
            {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)} ,
            {"83024100","83024101"}
    };
    //车速闭锁
    ISettingItem itemSpeedLock = new SettingItem();
    String[][] str0x42 = {
            {getStr(R.string.hw_gm_close),"8km/h","15km/h"} ,
            {"83024200","83024201","83024202"}
    };
    //转向模式
    ISettingItem itemTurnMode = new SettingItem();
    String[][] str0x43 = {
            {getStr(R.string.portable),getStr(R.string.hw_cq_comfort),getStr(R.string.hw_cq_sport),} ,
            {"83024300","83024301","83024302"}
    };
    //紧急制动时双闪
    ISettingItem itemEmergencyBrakeFlash = new SettingItem();
    String[][] str0x44 = {
            {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)} ,
            {"83024400","83024401"}
    };
    //动态方向稳定辅助
    ISettingItem itemDynamicDirectionStill = new SettingItem();
    String[][] str0x45 = {
            {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)} ,
            {"83024500","83024501"}
    };
    //倾角报警开关
    ISettingItem itemAngleAlarm = new SettingItem();
    String[][] str0x46 = {
            {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)} ,
            {"83024600","83024601"}
    };
    //电动侧踏-特殊模式时禁用
    ISettingItem itemElectricSidePedal = new SettingItem();
    String[][] str0x47 = {
            {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)} ,
            {"83024700","83024701"}
    };
    //座椅迎宾
    ISettingItem itemSeatWelcome = new SettingItem();
    String[][] str0x48 = {
            {getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)} ,
            {"83024800","83024801"}
    };
    //前洗涤刮刷间隔
    ISettingItem itemFrontBrush = new SettingItem();
    String[][] str0x49 = {
            {getStr(R.string.short0),getStr(R.string.Middle),getStr(R.string.long0)} ,
            {"83024900","83024901","83024902"}
    };
    //寻车模式
    ISettingItem itemSeekCarMode = new SettingItem();
    String[][] str0x4A = {
            {getStr(R.string.car_blow_and_lighting),getStr(R.string.car_blow),getStr(R.string.flash_light)} ,
            {"83024A00","83024A01","83024A02"}
    };
    //仪表颜色设置
    ISettingItem itemPanelColorSet = new SettingItem();
    String[][] str0x4B = {
            {getStr(R.string.blue),getStr(R.string.golden),getStr(R.string.red)} ,
            {"83024B00","83024B01","83024B02"}
    };

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();

    String[][] top_light_time =
            {{"3 " + getStr(R.string.hw_time_unit_sec), "10 " + getStr(R.string.hw_time_unit_sec)
                    , "20 " + getStr(R.string.hw_time_unit_sec), "30 " + getStr(R.string.hw_time_unit_sec)}
                    , {"83020401", "83020402", "83020403", "83020404"}};

    String[][] follow_home =
            {{"30 " + getStr(R.string.hw_time_unit_sec), "1 " + getStr(R.string.hw_time_unit_min)
                    , "2 " + getStr(R.string.hw_time_unit_min), "3 " + getStr(R.string.hw_time_unit_min)}
                    , {"83020501", "83020502", "83020503", "83020504"}};
    String[][] save_time =
            {{"10" + getStr(R.string.hw_time_unit_min), "20" + getStr(R.string.hw_time_unit_min)
                    , "30" + getStr(R.string.hw_time_unit_min), "2" + getStr(R.string.hw_time_unit_min), "5" + getStr(R.string.hw_time_unit_min)
                    , "8" + getStr(R.string.hw_time_unit_min)}
                    , {"83020601", "83020602", "83020603", "83020604", "83020605", "83020606"}};

    String[][] mirror =
            {{getStr(R.string.Manual), getStr(R.string.Auto)}
                    , {"83020900", "83020901"}};

    String[][] smart_start =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83020B00", "83020B01"}};

    String[][] rain_light =
            {{getStr(R.string.hw_haval_rain_asia), getStr(R.string.hw_haval_rain_europ)}
                    , {"83020701", "83020702"}};

    String[][] als =
            {{getStr(R.string.hw_haval_als_left), getStr(R.string.hw_haval_als_right)}
                    , {"83020801", "83020802"}};

    //H9
    String[][] mFrontLightMode =
            {{getStr(R.string.RH_Temperary), getStr(R.string.RH_Nomarl)}
                    , {"83020C00", "83020C01"}};
    String[][] mSeatMemory =
            {{getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)}
                    , {"83020D00", "83020D01"}};

    String[][] mParkSetting = {
            {getStr(R.string.hw_gm_mannual), getStr(R.string.hw_gm_auto)},
            {"83020F00", "83020F01"}
    };
    String[][] mAviodThef = {
            {getStr(R.string.HDF1_OFF), "10min", "20min", "30min"},
            {"83020E00", "83020E01", "83020E02", "83020E03"}
    };

    String[][] mDoorControl = {
            {getStr(R.string.RH_Unlock4Door), getStr(R.string.RH_UnlockDriverDoor)},
            {"83021000", "83021001"}
    };
    String[][] mEletricSidestepSystem = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"83021100", "83021101"}
    };
    String[][] mCarTopMode = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"83021200", "83021201"}
    };
    String[][] mAllTerrain = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"83021300", "83021301"}
    };
    String[][] mFrontCrashWarningSystem = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"83021700", "83021701"}
    };
    String[][] mAutoParkingSystem = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"83021800", "83021801"}
    };
    String[][] mDragCarSetting = {
            {getStr(R.string.HDF1_OFF), getStr(R.string.HDF1_ON)},
            {"83021900", "83021901"}
    };
    String[][] mAutoParkSetting = {
            {getStr(R.string.RH_AutoPark01),
                    getStr(R.string.RH_AutoPark02),
                    getStr(R.string.RH_AutoPark03),
                    getStr(R.string.RH_AutoPark04),
                    getStr(R.string.RH_AutoPark05),
                    getStr(R.string.RH_AutoPark06),
                    getStr(R.string.RH_AutoPark07),
                    getStr(R.string.RH_AutoPark08),
                    getStr(R.string.RH_AutoPark09)
            },
            {"83021401", "83021402",
                    "83021403", "83021404",
                    "83021405", "83021406",
                    "83021407", "83021408",
                    "83021409"}
    };
    String[][] mCompassInfo = {
            {getStr(R.string.bnr_jp_cpm_east),
                    getStr(R.string.bnr_jp_cpm_south),
                    getStr(R.string.bnr_jp_cpm_west),
                    getStr(R.string.bnr_jp_cpm_north),
                    getStr(R.string.bnr_jp_cpm_east_south),
                    getStr(R.string.bnr_jp_cpm_west_south),
                    getStr(R.string.bnr_jp_cpm_east_north),
                    getStr(R.string.bnr_jp_cpm_west_north),
            },
            {"83021500", "83021501", "83021502", "83021503",
                    "83021504", "83021505", "83021506", "83021507"}
    };
    String[][] mLanguage = {
            {getStr(R.string.hw_gm_private_lang_ch), getStr(R.string.hw_gm_private_lang_eng)},
            {"83021B00", "83021B01"}
    };
    String[][] mMode = {
            {getStr(R.string.bnr_release), getStr(R.string.bnr_press)},
            {"83028000", "83028001"}
    };

    String[][] front_radar_auto_active =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83021C00", "83021C01"}};
    String[][] save_collition_assist =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023000", "83023001"}};
    String[][] padestrian_assist =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023100", "83023101"}};
    String[][] warn_sensity_front =
            {{getStr(R.string.hw_gm_low), getStr(R.string.HDF1_standard), getStr(R.string.hw_gm_high)}
                    , {"83023200", "83023201", "83023202"}};
    String[][] warn_sensity =
            {{getStr(R.string.hw_gm_low), getStr(R.string.HDF1_standard), getStr(R.string.hw_gm_high)}
                    , {"83023300", "83023301", "83023302"}};
    String[][] lane_offset_warn =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023400", "83023401"}};
    String[][] lane_keeping_assist =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023500", "83023501"}};
    String[][] lane_mid_keeping =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023600", "83023601"}};
    String[][] traffic_msg =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023700", "83023701"}};
    String[][] merge_line_assist =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023900", "83023901"}};
    String[][] open_door_warn =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023A00", "83023A01"}};
    String[][] backcar_side_assist =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023B00", "83023B01"}};
    String[][] fatigue_drive_tips =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023C00", "83023C01"}};
    String[][] side_protect =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83023D00", "83023D01"}};

    String[][] right_vedio =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"", ""}};

    String[][] all_video =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"", ""}};

    String[][] drive_mode_switch =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83024C00", "83024C01"}};
    String[][] dynamic_turn_aisst =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83024D00", "83024D01"}};
    String[][] steer_out =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83024E00", "83024E01"}};
    String[][] wireless_charge =
            {{getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)}
                    , {"83024F00", "83024F01"}};
    //右视开关
    ISettingItem item_right_vedio = new SettingItem();
    ISettingItem item_360_video = new SettingItem();

    ISettingItem itemRadarWindow = new SettingItem();
    int mHaveRightVedio = 0;
    int mHave360 = 1;

    private void initSetting() {
        if(item_follow_home==null){
             item_follow_home = new SettingItem();
             item_top_light_time = new SettingItem();
             item_save_time = new SettingItem();
             item_mirror = new SettingItem();
             item_smart_start = new SettingItem();
             item_rain_light = new SettingItem();
             item_als = new SettingItem();
            //H9
             itemFrontLightMode = new SettingItem();
             itemSeatMemory = new SettingItem();
             itemParkSetting = new SettingItem();
             itemAviodThef = new SettingItem();
             itemDoorControl = new SettingItem();
             itemEletricSidestepSystem = new SettingItem();
             itemCarTopMode = new SettingItem();
             itemAllTerrain = new SettingItem();
             itemFrontCrashWarningSystem = new SettingItem();
             itemAutoParkingSystem = new SettingItem();
             itemDragCarSetting = new SettingItem();
             itemAutoParkSetting = new SettingItem();
             itemCompassInfo = new SettingItem();    //指南针信息
             itemLanguage = new SettingItem();
             itemTrunMode = new SettingItem();
             item_front_radar_auto_active=new SettingItem();
             item_save_collition_assist=new SettingItem();
             item_padestrian_assist=new SettingItem();
             item_front_support_sensity = new SettingItem();
             item_warn_sensity=new SettingItem();
             item_lane_offset_warn=new SettingItem();
             item_lane_keeping_assist=new SettingItem();
             item_lane_mid_keeping=new SettingItem();
             item_traffic_msg=new SettingItem();
             item_merge_line_assist=new SettingItem();
             item_open_door_warn=new SettingItem();
             item_backcar_side_assist=new SettingItem();
             item_fatigue_drive_tips=new SettingItem();
             item_side_protect=new SettingItem();
             item_drive_mode_switch=new SettingItem();
             item_dynamic_turn_aisst=new SettingItem();
             item_steer_out=new SettingItem();
             item_wireless_charge=new SettingItem();
        }
        item_follow_home.setItemTitle(getStr(R.string.hw_haval_follow_home));
        item_follow_home.setItemDialogStr(follow_home);

        item_top_light_time.setItemTitle(getStr(R.string.hw_haval_top_light_time));
        item_top_light_time.setItemDialogStr(top_light_time);

        item_save_time.setItemTitle(getStr(R.string.hw_haval_save_time));
        item_save_time.setItemDialogStr(save_time);

        item_mirror.setItemTitle(getStr(R.string.hw_haval_mirror));
        item_mirror.setItemDialogStr(mirror);

        item_smart_start.setItemTitle(getStr(R.string.hw_haval_smart_start));
        item_smart_start.setItemDialogStr(smart_start);

        item_rain_light.setItemTitle(getStr(R.string.hw_haval_rain_light));
        item_rain_light.setItemDialogStr(rain_light);

        item_als.setItemTitle(getStr(R.string.hw_haval_als));
        item_als.setItemDialogStr(als);

        itemFrontLightMode.setItemTitle(getStr(R.string.RH_FrontLightMode));
        itemFrontLightMode.setItemDialogStr(mFrontLightMode);

        itemSeatMemory.setItemTitle(getStr(R.string.RH_SeatMemory));
        itemSeatMemory.setItemDialogStr(mSeatMemory);

        itemParkSetting.setItemTitle(getStr(R.string.RH_ParkSetting));
        itemParkSetting.setItemDialogStr(mParkSetting);

        itemAviodThef.setItemTitle(getStr(R.string.RH_AviodThef));
        itemAviodThef.setItemDialogStr(mAviodThef);

        itemDoorControl.setItemTitle(getStr(R.string.RH_DoorControl));
        itemDoorControl.setItemDialogStr(mDoorControl);

        itemEletricSidestepSystem.setItemTitle(getStr(R.string.RH_EletricSidestepSystem));
        itemEletricSidestepSystem.setItemDialogStr(mEletricSidestepSystem);

        itemCarTopMode.setItemTitle(getStr(R.string.RH_CarTopMode));
        itemCarTopMode.setItemDialogStr(mCarTopMode);

        itemAllTerrain.setItemTitle(getStr(R.string.RH_AllTerrain));
        itemAllTerrain.setItemDialogStr(mAllTerrain);

        itemFrontCrashWarningSystem.setItemTitle(getStr(R.string.RH_FrontCrashWarningSystem));
        itemFrontCrashWarningSystem.setItemDialogStr(mFrontCrashWarningSystem);

        itemAutoParkingSystem.setItemTitle(getStr(R.string.RH_AutoParkingSystem));
        itemAutoParkingSystem.setItemDialogStr(mAutoParkingSystem);

        itemDragCarSetting.setItemTitle(getStr(R.string.RH_DragCarSetting));
        itemDragCarSetting.setItemDialogStr(mDragCarSetting);

        itemAutoParkSetting.setItemTitle(getStr(R.string.RH_AutoParkSetting));
        itemAutoParkSetting.setItemDialogStr(mAutoParkSetting);
        itemCompassInfo.setItemTitle(getStr(R.string.bnr_jp_cmp_status));
        itemCompassInfo.setItemDialogStr(mCompassInfo);

        itemLanguage.setItemTitle(getStr(R.string.hw_gm_private_language));
        itemLanguage.setItemDialogStr(mLanguage);
        itemTrunMode.setItemTitle(getStr(R.string.hw_cq_turn_mode));
        itemTrunMode.setItemDialogStr(mMode);

        item_front_radar_auto_active.setItemTitle(getStr(R.string.str_active_front_radar));
        item_front_radar_auto_active.setItemDialogStr(front_radar_auto_active);

        item_save_collition_assist.setItemTitle(getStr(R.string.str_save_collition_assist));
        item_save_collition_assist.setItemDialogStr(save_collition_assist);

        item_padestrian_assist.setItemTitle(getStr(R.string.str_padestrian_assist));
        item_padestrian_assist.setItemDialogStr(padestrian_assist);

        item_front_support_sensity.setItemTitle(getStr(R.string.front_support_sensitivity));
        item_front_support_sensity.setItemDialogStr(warn_sensity_front);

        item_warn_sensity.setItemTitle(getStr(R.string.lane_support_sensitivity));
        item_warn_sensity.setItemDialogStr(warn_sensity);

        item_lane_offset_warn.setItemTitle(getStr(R.string.str_lane_offset_warn));
        item_lane_offset_warn.setItemDialogStr(lane_offset_warn);

        item_lane_keeping_assist.setItemTitle(getStr(R.string.str_lane_keeping_assist));
        item_lane_keeping_assist.setItemDialogStr(lane_keeping_assist);

        item_lane_mid_keeping.setItemTitle(getStr(R.string.str_lane_mid_keeping));
        item_lane_mid_keeping.setItemDialogStr(lane_mid_keeping);

        item_traffic_msg.setItemTitle(getStr(R.string.str_traffic_msg));
        item_traffic_msg.setItemDialogStr(traffic_msg);

        item_merge_line_assist.setItemTitle(getStr(R.string.str_merge_line_assist));
        item_merge_line_assist.setItemDialogStr(merge_line_assist);

        item_open_door_warn.setItemTitle(getStr(R.string.str_open_door_warn));
        item_open_door_warn.setItemDialogStr(open_door_warn);

        item_backcar_side_assist.setItemTitle(getStr(R.string.str_backcar_side_assist));
        item_backcar_side_assist.setItemDialogStr(backcar_side_assist);

        item_fatigue_drive_tips.setItemTitle(getStr(R.string.str_fatigue_drive_tips));
        item_fatigue_drive_tips.setItemDialogStr(fatigue_drive_tips);

        item_side_protect.setItemTitle(getStr(R.string.str_side_protect));
        item_side_protect.setItemDialogStr(side_protect);

        item_OverSpeedAlarm.setItemTitle(getStr(R.string.CherySpeedAlarm));
        item_OverSpeedAlarm.setItemDialogStr(str0x38);
        itemCruiseMode.setItemTitle(getStr(R.string.cruise_mode));
        itemCruiseMode.setItemDialogStr(str0x3E);
        itemLowSpeedBrake.setItemTitle(getStr(R.string.low_speed_emergecy_brake));
        itemLowSpeedBrake.setItemDialogStr(str0x3F);
        itemOverSpeedSensitivity.setItemTitle(getStr(R.string.over_speed_sensitivity));
        itemOverSpeedSensitivity.setItemDialogStr(str0x40);
        itemOffUnlock.setItemTitle(getStr(R.string.off_unlock));
        itemOffUnlock.setItemDialogStr(str0x41);
        itemSpeedLock.setItemTitle(getStr(R.string.speed_lock));
        itemSpeedLock.setItemDialogStr(str0x42);
        itemTurnMode.setItemTitle(getStr(R.string.TurnMode));
        itemTurnMode.setItemDialogStr(str0x43);
        itemEmergencyBrakeFlash.setItemTitle(getStr(R.string.emergency_brake_flash));
        itemEmergencyBrakeFlash.setItemDialogStr(str0x44);
        itemDynamicDirectionStill.setItemTitle(getStr(R.string.dynamic_direction_support));
        itemDynamicDirectionStill.setItemDialogStr(str0x45);
        itemAngleAlarm.setItemTitle(getStr(R.string.angle_alarm));
        itemAngleAlarm.setItemDialogStr(str0x46);
        itemElectricSidePedal.setItemTitle(getStr(R.string.electric_side_padel));
        itemElectricSidePedal.setItemDialogStr(str0x47);
        itemSeatWelcome.setItemTitle(getStr(R.string.SeatWelcomeFunc));
        itemSeatWelcome.setItemDialogStr(str0x48);
        itemFrontBrush.setItemTitle(getStr(R.string.dront_brush_period));
        itemFrontBrush.setItemDialogStr(str0x49);
        itemSeekCarMode.setItemTitle(getStr(R.string.seek_mode));
        itemSeekCarMode.setItemDialogStr(str0x4A);
        itemPanelColorSet.setItemTitle(getStr(R.string.SystemInstrumentDisplayColor));
        itemPanelColorSet.setItemDialogStr(str0x4B);

        item_drive_mode_switch.setItemTitle(getStr(R.string.str_drive_mode_switch));
        item_drive_mode_switch.setItemDialogStr(drive_mode_switch);

        item_dynamic_turn_aisst.setItemTitle(getStr(R.string.dynamic_direction_support));
        item_dynamic_turn_aisst.setItemDialogStr(dynamic_turn_aisst);

        item_steer_out.setItemTitle(getStr(R.string.str_steer_out));
        item_steer_out.setItemDialogStr(steer_out);

        item_wireless_charge.setItemTitle(getStr(R.string.wireless_charging));
        item_wireless_charge.setItemDialogStr(wireless_charge);


        int value = (Integer) mSharedPreferencesUtil.get("haval_right_vedio", 0);
        item_right_vedio.setItemDialogStr(right_vedio);
        item_right_vedio.setItemIndex(value);
        mHaveRightVedio = value;
        item_right_vedio.setItemTitle(getStr(R.string.hw_gm_turn_light)+getStr(R.string.honda_right_video));
        item_right_vedio.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        int n360Switch = (Integer) mSharedPreferencesUtil.get("haval_360_vedio", 1);
        item_360_video.setItemDialogStr(all_video);
        item_360_video.setItemIndex(n360Switch);
        mHave360 = n360Switch;
        item_360_video.setItemTitle(getStr(R.string.panoram));
        item_360_video.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

        itemRadarWindow.setItemTitle(getStr(R.string.ParkAssistSwitch));
        String[][] strRadarWindow = {
                {getStr(R.string.hw_gm_close), getStr(R.string.hw_gm_open)},
                {"", ""}};
        itemRadarWindow.setItemDialogStr(strRadarWindow);
        int radarWindow = (Integer) mSharedPreferencesUtil.get("RZC_GW_RADARWINDOW",0);
        itemRadarWindow.setItemIndex(radarWindow);


        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHENG_KingKongCannon){
            settingList.clear();
            settingList = addToSettingItem(settingList, item_top_light_time);//顶灯延时
            settingList = addToSettingItem(settingList, item_follow_home);//跟随回家延时
            settingList = addToSettingItem(settingList, item_save_time);//节电设置
            settingList = addToSettingItem(settingList, itemOffUnlock);//熄火解锁
            settingList = addToSettingItem(settingList, itemSpeedLock);//前洗涤刮刷间隔
            settingList = addToSettingItem(settingList, itemFrontBrush);//车速闭锁
            settingList = addToSettingItem(settingList, itemSeekCarMode);//寻车模式
            settingList = addToSettingItem(settingList, itemPanelColorSet);//仪表盘颜色
        }else {
            settingList.clear();
            settingList = addToSettingItem(settingList, item_top_light_time);//顶灯延时
            settingList = addToSettingItem(settingList, item_follow_home);//跟随回家延时
            settingList = addToSettingItem(settingList, item_save_time);//节点设置
            settingList = addToSettingItem(settingList, item_rain_light);//雨量光线传感器
            settingList = addToSettingItem(settingList, item_als);//ALS（前灯自动调节）
            settingList = addToSettingItem(settingList, item_mirror);//后视镜自动折叠
            settingList = addToSettingItem(settingList, item_smart_start);//智能启停
            //H9独有的设置项仅该车型显示，其他车型的设置项常显
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H9
                    ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO) {
                settingList = addToSettingItem(settingList, itemFrontLightMode);//前灯模式
                settingList = addToSettingItem(settingList, itemSeatMemory);//座椅记忆
                settingList = addToSettingItem(settingList, itemAviodThef);//防盗预防
                settingList = addToSettingItem(settingList, itemParkSetting);//泊车设置
                settingList = addToSettingItem(settingList, itemDoorControl);//门控设置
                settingList = addToSettingItem(settingList, itemEletricSidestepSystem);//电动侧踏系统
                settingList = addToSettingItem(settingList, itemCarTopMode);//车顶模式
                settingList = addToSettingItem(settingList, itemAllTerrain);//全地形
                settingList = addToSettingItem(settingList, itemAutoParkSetting);//自动泊车设置
                settingList = addToSettingItem(settingList, itemCompassInfo);//指南针信息
                //海拔高度信息
                settingList = addToSettingItem(settingList, itemFrontCrashWarningSystem);//前碰撞预警系统
                settingList = addToSettingItem(settingList, itemAutoParkingSystem);//自动紧急制动系统
                settingList = addToSettingItem(settingList, itemLanguage);//语言设置
            }
            settingList = addToSettingItem(settingList, itemDragCarSetting);//拖车设置
            settingList = addToSettingItem(settingList, item_right_vedio);//右视

            ///////
            if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_19H7
             || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE
             || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L) {
                settingList.clear();
                settingList = addToSettingItem(settingList, item_top_light_time);//顶灯延时
                settingList = addToSettingItem(settingList, item_follow_home);//跟随回家延时
                settingList = addToSettingItem(settingList, item_save_time);//节点设置
                settingList = addToSettingItem(settingList, item_mirror);//后视镜自动折叠
                settingList = addToSettingItem(settingList, itemCompassInfo);//指南针信息
                settingList = addToSettingItem(settingList, itemFrontCrashWarningSystem);//前碰撞预警系统
                settingList = addToSettingItem(settingList, itemAutoParkingSystem);//自动紧急制动系统
                settingList = addToSettingItem(settingList, item_smart_start);//智能启停
                settingList = addToSettingItem(settingList, itemDragCarSetting);//拖车设置
                settingList = addToSettingItem(settingList, itemLanguage);//语言设置
                settingList = addToSettingItem(settingList, item_right_vedio);//右视
            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_19
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_LOW
                    || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHENG_FENGJUN5) {
                settingList.clear();
                settingList = addToSettingItem(settingList, item_top_light_time);//顶灯延时
                settingList = addToSettingItem(settingList, item_follow_home);//跟随回家延时
                settingList = addToSettingItem(settingList, item_save_time);//节点设置
                settingList = addToSettingItem(settingList, item_smart_start);//智能启停
                settingList = addToSettingItem(settingList, itemDragCarSetting);//拖车设置
                settingList = addToSettingItem(settingList, item_drive_mode_switch);
                settingList = addToSettingItem(settingList, item_dynamic_turn_aisst);
                settingList = addToSettingItem(settingList, item_steer_out);
                settingList = addToSettingItem(settingList, item_wireless_charge);

            } else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P ) {
                settingList.clear();
                settingList = addToSettingItem(settingList, item_top_light_time);//顶灯延时
                settingList = addToSettingItem(settingList, item_follow_home);//跟随回家延时
                settingList = addToSettingItem(settingList, item_save_time);//节点设置
                settingList = addToSettingItem(settingList, item_mirror);//后视镜自动折叠
                settingList = addToSettingItem(settingList, item_smart_start);//智能启停
                settingList = addToSettingItem(settingList, itemTrunMode);//转向模式按键 //仅有竖屏才有
            }else if( AutoCanBusType.eCBT_RAISE_HAVAL_20H4==CanApp.getCanBusType()){
                settingList.clear();
                settingList = addToSettingItem(settingList, item_top_light_time);//顶灯延时
                settingList = addToSettingItem(settingList, item_follow_home);//跟随回家延时
                settingList = addToSettingItem(settingList, item_save_time);//节点设置
                settingList = addToSettingItem(settingList, item_mirror);//后视镜自动折叠
                settingList = addToSettingItem(settingList, item_smart_start);//智能启停
            }else if(AutoCanBusType.eCBT_RAISE_HAVAL_20F7==CanApp.getCanBusType()){//19-20款F7
                settingList.clear();
                settingList = addToSettingItem(settingList, item_top_light_time);//顶灯延时
                settingList = addToSettingItem(settingList, item_follow_home);//跟随回家延时
                settingList = addToSettingItem(settingList, item_save_time);//节点设置
                settingList = addToSettingItem(settingList, item_mirror);//后视镜自动折叠
                settingList = addToSettingItem(settingList, item_smart_start);//智能启停
                settingList = addToSettingItem(settingList, itemCompassInfo);//指南针信息
                settingList = addToSettingItem(settingList, item_front_radar_auto_active);//前雷达自动开启
                //360全景控制有，原车全景UI的360设置缺省
                settingList = addToSettingItem(settingList, item_save_collition_assist);
                settingList = addToSettingItem(settingList, item_padestrian_assist);
                settingList = addToSettingItem(settingList, item_front_support_sensity);
                settingList = addToSettingItem(settingList, item_warn_sensity);
                settingList = addToSettingItem(settingList, item_lane_offset_warn);
                settingList = addToSettingItem(settingList, item_lane_keeping_assist);
                settingList = addToSettingItem(settingList, item_lane_mid_keeping);
                settingList = addToSettingItem(settingList, item_traffic_msg);
                settingList = addToSettingItem(settingList, item_merge_line_assist);
                settingList = addToSettingItem(settingList, item_open_door_warn);
                settingList = addToSettingItem(settingList, item_backcar_side_assist);
                settingList = addToSettingItem(settingList, item_fatigue_drive_tips);
                settingList = addToSettingItem(settingList, item_side_protect);
                settingList = addToSettingItem(settingList, itemPanelColorSet);

            }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9){
                settingList.clear();
                settingList = addToSettingItem(settingList, item_top_light_time);//顶灯延时
                settingList = addToSettingItem(settingList, item_follow_home);//跟随回家延时
                settingList = addToSettingItem(settingList, item_save_time);//节电设置
                settingList = addToSettingItem(settingList, item_rain_light);//雨量光线传感器
                settingList = addToSettingItem(settingList, item_mirror);//后视镜自动折叠
                settingList = addToSettingItem(settingList, itemFrontLightMode);//前灯模式
                settingList = addToSettingItem(settingList, itemSeatMemory);//座椅记忆
                settingList = addToSettingItem(settingList, itemAviodThef);//防盗预防
                settingList = addToSettingItem(settingList, itemParkSetting);//泊车设置
                settingList = addToSettingItem(settingList, itemDoorControl);//门控设置
                settingList = addToSettingItem(settingList, itemEletricSidestepSystem);//电动侧踏系统
                settingList = addToSettingItem(settingList, itemCarTopMode);//车顶模式
                settingList = addToSettingItem(settingList, itemAllTerrain);//全地形
                settingList = addToSettingItem(settingList, itemAutoParkSetting);//自动泊车设置
                settingList = addToSettingItem(settingList, itemCompassInfo);//指南针信息
                //海拔高度信息
                settingList = addToSettingItem(settingList, itemFrontCrashWarningSystem);//前碰撞预警系统
                settingList = addToSettingItem(settingList, itemAutoParkingSystem);//自动紧急制动系统
                settingList = addToSettingItem(settingList, itemDragCarSetting);//拖车设置
                settingList = addToSettingItem(settingList, itemLanguage);//语言设置
                settingList = addToSettingItem(settingList, item_front_radar_auto_active);//前雷达自动开启
                settingList = addToSettingItem(settingList, item_save_collition_assist);
                settingList = addToSettingItem(settingList, item_padestrian_assist);
                settingList = addToSettingItem(settingList, item_front_support_sensity);//前向辅助-灵敏度
                settingList = addToSettingItem(settingList, item_warn_sensity);//车道辅助-灵敏度
                settingList = addToSettingItem(settingList, item_lane_offset_warn);
                settingList = addToSettingItem(settingList, item_lane_keeping_assist);
                settingList = addToSettingItem(settingList, item_lane_mid_keeping);
                settingList = addToSettingItem(settingList, item_traffic_msg);
                settingList = addToSettingItem(settingList, item_OverSpeedAlarm);//
                settingList = addToSettingItem(settingList, item_merge_line_assist);
                settingList = addToSettingItem(settingList, item_open_door_warn);
                settingList = addToSettingItem(settingList, item_backcar_side_assist);
                settingList = addToSettingItem(settingList, item_fatigue_drive_tips);
//            settingList = addToSettingItem(settingList, item_side_protect);
                //
                settingList = addToSettingItem(settingList, itemCruiseMode);
                settingList = addToSettingItem(settingList, itemLowSpeedBrake);
                settingList = addToSettingItem(settingList, itemOverSpeedSensitivity);
                settingList = addToSettingItem(settingList, itemOffUnlock);
                settingList = addToSettingItem(settingList, itemSpeedLock);
                settingList = addToSettingItem(settingList, itemTurnMode);
                settingList = addToSettingItem(settingList, itemEmergencyBrakeFlash);
                settingList = addToSettingItem(settingList, itemDynamicDirectionStill);
                settingList = addToSettingItem(settingList, itemAngleAlarm);
                settingList = addToSettingItem(settingList, itemEletricSidestepSystem);
                settingList = addToSettingItem(settingList, itemSeatWelcome);
                settingList = addToSettingItem(settingList, itemFrontBrush);
                settingList = addToSettingItem(settingList, itemSeekCarMode);
                settingList = addToSettingItem(settingList, itemPanelColorSet);
            }else if( CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8 ){
                settingList.clear();
                settingList = addToSettingItem(settingList, item_top_light_time);
                settingList = addToSettingItem(settingList, item_follow_home);
                settingList = addToSettingItem(settingList, item_save_time);//节电设置
                settingList = addToSettingItem(settingList, item_rain_light);//雨量光线传感器
                settingList = addToSettingItem(settingList, item_mirror);//后视镜自动折叠
                settingList = addToSettingItem(settingList, itemFrontLightMode);
                settingList = addToSettingItem(settingList, itemSeatMemory);
                settingList = addToSettingItem(settingList, itemAviodThef);
                settingList = addToSettingItem(settingList, itemParkSetting);
                settingList = addToSettingItem(settingList, itemDoorControl);
                settingList = addToSettingItem(settingList, itemAutoParkSetting);
                settingList = addToSettingItem(settingList, itemCompassInfo);

            }
        }
        settingList = addToSettingItem(settingList, item_360_video);
        settingList = addToSettingItem(settingList, itemRadarWindow);
        if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H ){
            settingList = addToSettingItem(settingList, item_front_radar_auto_active);
        }
        menuSetting.setMenuTitle("setting");
        menuSetting.setSettingItem(settingList);

        allMenu = addToMenu(allMenu, menuSetting);
    }


    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        //发指令后无状态返回
        if (iSettingItem.getItemTitle().equals(getStr(R.string.RH_AutoParkSetting))) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_private_language))) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_jp_cmp_status))) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_cq_turn_mode))) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.hw_gm_turn_light)+getStr(R.string.honda_right_video))) {
            item_right_vedio.setItemIndex(which);
            mSharedPreferencesUtil.put("haval_right_vedio", which);
            mHaveRightVedio = which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.panoram))) {
            item_360_video.setItemIndex(which);
            mSharedPreferencesUtil.put("haval_360_vedio", which);
            mHave360 = which;
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, 0);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.ParkAssistSwitch))) {
            iSettingItem.setItemIndex(which);
            mSharedPreferencesUtil.put("RZC_GW_RADARWINDOW", which);
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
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

    private void ReadRightVideo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mCanbusData.setRightVideo(pData[2]);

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

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            switch (v.getId()) {
                case R.id.camera_change: {
                }
                break;
                case R.id.crtl_360_left:
                    if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_R
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2S) {
                        //垂直模式
                        sendStringCmd("83020203");
                    } else {
                        sendStringCmd("83020A03");
                    }
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("83020A04");
                    break;
                case R.id.crtl_360_vision_set:
                    sendStringCmd("83020A05");
                    break;
                case R.id.crtl_360_rear:
                    if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_R
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2S) {
                        //侧方模式
                        sendStringCmd("83020202");
                    } else {
                        sendStringCmd("83020A02");
                    }
                    break;
                case R.id.crtl_360_front:
                    if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_R
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2S) {
                        //普通模式
                        sendStringCmd("83020201");
                    } else {
                        sendStringCmd("83020A01");
                    }
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_R
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H
                            || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_H2S) {
                        sendStringCmd("83020100");
                    }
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

    ArrayList<ICarInfoItem> myCarInfoList = null;

    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }

    ICarInfoItem item1 = new CarInfoItem();
    ICarInfoItem item2 = new CarInfoItem();
    ICarInfoItem item3 = new CarInfoItem();
    ICarInfoItem item4 = new CarInfoItem();
    ICarInfoItem item5 = new CarInfoItem();
    ICarInfoItem item6 = new CarInfoItem();
    ICarInfoItem item7 = new CarInfoItem();
    ICarInfoItem item8 = new CarInfoItem();
    ICarInfoItem item9 = new CarInfoItem();
    ICarInfoItem itemA = new CarInfoItem();


    private void ReadCarMsg(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        float lq_temp = (pData[2] & 0xFF) * 0.75f - 48.0f;
        item1.setTitle(getStr(R.string.hw_haval_liquid_temp));
        item1.setValue(calHalfUp(lq_temp) + "  ℃ ");
        if (!myCarInfoList.contains(item1)) {
            myCarInfoList.add(item1);
        }

        float gear_temp = (pData[3] & 0xFF) - 40.0f;
        item2.setTitle(getStr(R.string.hw_haval_gear_temp));
        item2.setValue(calHalfUp(gear_temp) + " ℃ ");
        if (!myCarInfoList.contains(item2) && CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P) {
            myCarInfoList.add(item2);
        }

        float volt = (pData[4] & 0xFF) * 0.25f;
        item3.setTitle(getStr(R.string.hw_haval_volt));
        item3.setValue(calHalfUp(volt) + " V");
        if (!myCarInfoList.contains(item3)) {
            myCarInfoList.add(item3);
        }

        float press = (pData[5] & 0xFF) * 0.59f;
        item4.setTitle(getStr(R.string.raise_haval_pressure));
        item4.setValue(calHalfUp(press) + " Kpa");
        if (!myCarInfoList.contains(item4) && CanApp.getCanBusType() != AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P) {
            myCarInfoList.add(item4);
        }

        itemA.setTitle(getStr(R.string.hw_jac_remain_power));
        itemA.setValue((pData[6]&0xFF)+ " %");
        if (!myCarInfoList.contains(itemA) && CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9) {
            myCarInfoList.add(itemA);
        }

        if(AutoCanBusType.eCBT_RAISE_HAVAL_20H4==CanApp.getCanBusType()){
            myCarInfoList.clear();
            myCarInfoList.add(item1);
            myCarInfoList.add(item3);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    private float calHalfUp(float origin) {
        BigDecimal b = new BigDecimal(origin);
        float result = 0.0f;
        result = b.setScale(1, BigDecimal.ROUND_HALF_UP).floatValue();
        return result;
    }

    private void readCarInfo2(byte[] pData, int size) {
        if (myCarInfoList == null) {
            myCarInfoList = new ArrayList<ICarInfoItem>();
        }

        item5.setTitle(getStr(R.string.RH_PoDu));
        if (Util.getData(pData[2], 7) == 0) {
            item5.setValue(getStr(R.string.RH_Up) + Util.getData(pData[2], 0, 6));
        } else {
            item5.setValue(getStr(R.string.RH_Down) + Util.getData(pData[2], 0, 6));
        }
        if (!myCarInfoList.contains(item5)) {
            myCarInfoList.add(item5);
        }

        item6.setTitle(getStr(R.string.RH_FrontWheel));
        if (pData[3] == 0xFF) {
            item6.setValue(" -- ");
        } else {
            item6.setValue((pData[3] & 0xFF) + "%");
        }
        if (!myCarInfoList.contains(item6)) {
            myCarInfoList.add(item6);
        }

        item7.setTitle(getStr(R.string.RH_SlideAngle));
        if (Util.getData(pData[4], 7) == 0) {
            item7.setValue(getStr(R.string.RH_Left) + Util.getData(pData[4], 0, 6));
        } else {
            item7.setValue(getStr(R.string.RH_Right) + Util.getData(pData[4], 0, 6));
        }
        if (!myCarInfoList.contains(item7)) {
            myCarInfoList.add(item7);
        }

        item8.setTitle(getStr(R.string.RH_DragCar));
        if (Util.getData(pData[5], 7) == 0) {
            item8.setValue(getStr(R.string.RH_UnHang));
        } else {
            item8.setValue(getStr(R.string.RH_Hanging));
        }
        if (!myCarInfoList.contains(item8)) {
            myCarInfoList.add(item8);
        }

        item9.setTitle(getStr(R.string.RH_Altitude));
        item9.setValue(pData[6] * 256 + pData[7] + "m");
        if (!myCarInfoList.contains(item9)) {
            myCarInfoList.add(item9);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);

    }


    //每次打开设置项更新一次海拔
    public void checkGpsAvailuable() {
        if (!isGpsEnabled((LocationManager) mContext.getSystemService(Context.LOCATION_SERVICE))) {
            Intent callGPSSettingIntent = new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            mContext.startActivity(callGPSSettingIntent);
            return;
        }
        startGetGpsLocation();
    }

    public static boolean isGpsEnabled(LocationManager locationManager) {
        boolean isOpenGPS = locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER);
        boolean isOpenNetwork = locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER);
        if (isOpenGPS || isOpenNetwork) {
            Log.v("XYG", "isGpsEnabled true");
            return true;
        }
        Log.v("XYG", "isGpsEnabled false");
        return false;
    }

    private GPS gps = null;

    public void startGetGpsLocation() {

        gps = new GPS(mContext);
        if (gps != null) { //当结束服务时gps不为空
            //获取经纬度
            Location location = gps.getLocation();
            //gps无法获取经纬度
            if (location == null) {
                Log.v("XYG", "gps location null");
                return;
            }
            long altitude = (long) location.getAltitude();
            byte[] data = new byte[5];
            data[0] = (byte) 0x83;
            data[1] = (byte) 0x03;
            data[2] = (byte) 0x16;
            if (altitude > 0) {
                data[3] = (byte) (altitude / 256);
                data[4] = (byte) (altitude % 256);
            } else {
                altitude = -altitude;
                data[3] = (byte) ((altitude / 256) + 0x80);
                data[4] = (byte) (altitude % 256);
            }
            sendCmdToCan(data, data.length);
        }
    }


    private UIEQDataInfo mEqDataInfo = null;

    @Override
    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    private void ReadEqInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mEqDataInfo.m_bCurrVol = (byte) (pData[2]);

        mEqDataInfo.m_bFad = (byte) (pData[7]);
        mEqDataInfo.m_bBal = (byte) (pData[6]);

        mEqDataInfo.m_bTre = (byte) (pData[3]);
        mEqDataInfo.m_bMid = (byte) (pData[4]);
        mEqDataInfo.m_bBass = (byte) (pData[5]);

        mEqDataInfo.m_bSurroundSound = (byte) (Util.getData(pData[8],0,1) - 1);
        mEqDataInfo.m_bSpeedOfLinkage = (byte) pData[9];
        mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);
        String strVolt;
        if(pData[10] == (byte)0xFF){
            strVolt = "--";
        }else{
            strVolt = String.format("%.1f",(pData[10]&0xFF)/4.0f) + "V";
        }
        String strTemp;
        if(pData[11] == (byte)0xFF){
            strTemp = "--";
        }else{
            strTemp = ((pData[11]&0xFF)-40) + "℃";
        }
        mEqDataInfo.m_bOtherMessage = getStr(R.string.hw_jac_volt)+":"+strVolt
                +getStr(R.string.Doblo_Temperature)+":"+strTemp;
//			        Log.i(TAG, "m_bBal "+mEqDataInfo.m_bBal);
        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_20H9){
            mEqDataInfo.m_bOnOffTemp = (byte) Util.getData(pData[8],2);
            if(Util.getData(pData[8],4,7)>=1 && Util.getData(pData[8],4,7)<=5) {
                mEqDataInfo.title_otherSetting = itemEq[Util.getData(pData[8], 4, 7) - 1];
            }else if(Util.getData(pData[8],4,7) == 0){
                mEqDataInfo.title_otherSetting = itemEq[5];
            }
        }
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
                Rid = R.string.open;
                break;
            case 2:
                Rid = R.string.hw_gm_low;
                break;
            case 3:
                Rid = R.string.hw_gm_mid;
                break;
            case 4:
                Rid = R.string.hw_gm_high;
                break;
            default:
                break;
        }
        return Rid;
    }

    class EqPageOnClick implements OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[0x04];
            data[0] = (byte) 0x86;
            data[1] = (byte) 0x02;

            switch (v.getId()) {
                case R.id.btn_reset_eq:
                    break;
                case R.id.btn_treb_add:
                    data[2] = 0x02;
                    if (mEqDataInfo.m_bTre >= 20) {
                        data[3] = (byte) 20;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    data[2] = 0x02;
                    if (mEqDataInfo.m_bTre <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid >= 20) {
                        data[3] = (byte) 20;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid + 1);
                    }
                    data[2] = 0x03;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid <= 0) {
                        data[3] = (byte) 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid - 1);
                    }
                    data[2] = 0x03;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass >= 20) {
                        data[3] = (byte) 20;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass + 1);
                    }
                    data[2] = 0x04;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass <= 0) {
                        data[3] = (byte) 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass - 1);
                    }
                    data[2] = 0x04;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_boom_add:
                    break;
                case R.id.btn_boom_sub:
                    break;
                case R.id.btn_balance_left:
                    if (mEqDataInfo.m_bBal <= 0) {
                        data[3] = (byte) 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal - 1);
                    }
                    data[2] = 0x05;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_up:
                    if (mEqDataInfo.m_bFad <= 0) {
                        data[3] = (byte) 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad - 1);
                    }
                    data[2] = 0x06;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_right:
                    if (mEqDataInfo.m_bBal >= 20) {
                        data[3] = (byte) 20;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBal + 1);
                    }
                    data[2] = 0x05;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_balance_down:
                    if (mEqDataInfo.m_bFad >= 20) {
                        data[3] = (byte) 20;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bFad + 1);
                    }
                    data[2] = 0x06;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_add:
                    data[2] = 0x01;
                    if (mEqDataInfo.m_bCurrVol >= 40) {
                        data[3] = 40;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_sub:
                    data[2] = 0x01;
                    if (mEqDataInfo.m_bCurrVol <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_SurroundSound:
                    data[2] = 0x07;
                    if (mEqDataInfo.m_bSurroundSound == 0) {
                        data[3] = (byte) 2;
                    } else {
                        data[3] = (byte) 1;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    data[2] = 0x08;
                    if (mEqDataInfo.m_bSpeedOfLinkage >= 4) {
                        data[3] = 4;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_sub:
                    data[2] = 0x08;
                    if (mEqDataInfo.m_bSpeedOfLinkage <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_on_off_temp://压缩音源修复
                    data[2] = 0x0A;
                    if (mEqDataInfo.m_bOnOffTemp == 0) {
                        data[3] = (byte) 1;
                    } else {
                        data[3] = (byte) 0;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.other_button://音效设置
                    popDialogEq();
                    break;
                default:
                    break;
            }
        }
    }

    String[] itemEq = {getStr(R.string.driver_seat),getStr(R.string.boss_seat),
            getStr(R.string.children_sleep),getStr(R.string.front_row),
            getStr(R.string.rear_row),getStr(R.string.whole_car),};
    private void popDialogEq(){
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
        builder.setTitle(R.string.Peugeot_EQSetting);
        builder.setItems(itemEq, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                byte[] data = new byte[4];
                data[0] = (byte) 0x86;
                data[1] = 0x02;
                data[2] = 0x09;
                data[3] = (byte) which;
                sendCmdToCan(data, data.length);
            }
        });
        builder.show();
    }

    @Override
    public void dealAirSet() {
        if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
            CanApp.GetInstance().getActivity().finish();
        } else {
            Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
        }
    }

    @Override
    public void ModeChangCallBack(int curMode, String packageName) {
        super.ModeChangCallBack(curMode, packageName);
        if (AutoCanBusType.eCBT_RAISE_HAVAL_19H7 == CanApp.getCanBusType()
                ||AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H == CanApp.getCanBusType()
                ||AutoCanBusType.eCBT_RAISE_HAVAL_20F7 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE == CanApp.getCanBusType()
                || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L ) {
            switch (curMode) {
                case AppMode.TUNER:
                    sendStringCmd("C0020101");
                    break;
                case AppMode.DVD:
                    sendStringCmd("C0020221");
                    break;
                case AppMode.TV:
                    sendStringCmd("C0020322");
                    break;
                case AppMode.NAVI:
                    sendStringCmd("C0020322");
                    break;
                case AppMode.MUSIC:
                    sendStringCmd("C0020812");
                    break;
                case AppMode.VIDEO:
                    sendStringCmd("C0020812");
                    break;
                case AppMode.AUX:
                    sendStringCmd("C0020730");
                    break;
                case AppMode.BTA2DP:
                    sendStringCmd("C0020B40");
                    break;
                default:
                    break;
            }
        }
    }

    private boolean hasEq, hasCd = false;
    private void readH7CarSet(byte[] pData){
        hasEq = Util.getData(pData[2],0) == 1;
        hasCd = Util.getData(pData[2],1) == 1;
        mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
        NotifyUI(mCanbusData, 0);
    }

    //原车CD相关
    private CD_Data mCD_data;

    @Override
    public CD_Data getCdData() {
        return mCD_data;
    }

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

        mCD_data.setItem_other_msg(new CD_Item());
        mCD_data.getItem_other_msg().setVisible(true);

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
        mCD_data.setItem_btn_seek_down(new CD_Item());
        mCD_data.getItem_btn_seek_down().setVisible(true);
        mCD_data.setItem_btn_seek_up(new CD_Item());
        mCD_data.getItem_btn_seek_up().setVisible(true);
        mCD_data.setItem_btn_repeat(new CD_Item());
        mCD_data.getItem_btn_repeat().setVisible(true);
        mCD_data.setItem_btn_random(new CD_Item());
        mCD_data.getItem_btn_random().setVisible(true);
        //
        mCD_data.setItem_btn_temp_one(new CD_Item());
        mCD_data.getItem_btn_temp_one().setVisible(true);
        mCD_data.getItem_btn_temp_one().setText(getStr(R.string.bnr_jp_cd_stop));
        //
        mCD_data.setItem_btn_temp_two(new CD_Item());
        mCD_data.getItem_btn_temp_two().setVisible(true);
        mCD_data.getItem_btn_temp_two().setText(getStr(R.string.input_play_tract));
        //
        mCD_data.setItem_btn_temp_three(new CD_Item());
        mCD_data.getItem_btn_temp_three().setVisible(true);
        mCD_data.getItem_btn_temp_three().setText(getStr(R.string.get_track_list_info));
        //
        mCD_data.setItem_tv_song_name(new CD_Item());
        mCD_data.getItem_tv_song_name().setVisible(true);
        mCD_data.setItem_tv_song_album(new CD_Item());
        mCD_data.getItem_tv_song_album().setVisible(true);
        mCD_data.setItem_tv_song_artist(new CD_Item());
        mCD_data.getItem_tv_song_artist().setVisible(true);
    }

    private int curTrack = 0;//当前播放曲目缓存
    private void readCdInfo(byte[] pData){
        String status = "";
        if(Util.getData(pData[2],6,7) == 0){
            status ="OFF ";
        }else if(Util.getData(pData[2],6,7) == 1){
            status ="CD DISC ";
        }else if(Util.getData(pData[2],6,7) == 2){
            status ="AUX ";
        }else if(Util.getData(pData[2],6,7) == 3){
            status ="Misc ";
        }
        switch(Util.getData(pData[2],0,3)){
            case 0:
                status+=getStr(R.string.hw_mzd_conset_diskless);
                break;
            case 1:
                status+=getStr(R.string.bnr_jp_play);
                break;
            case 2:
                status+=getStr(R.string.media_mdi_loading);
                break;
            case 3:
                status+=getStr(R.string.hw_mzd_conset_readdisk);
                break;
            case 4:
                status+=getStr(R.string.hw_mzd_conset_diskout);
                break;
            case 5:
                status+=getStr(R.string.pause);
                break;
            case 6:
                status+=getStr(R.string.stop);
                break;
            case 8:
                status+=getStr(R.string.change_track);
                break;
            case 9:
                status+=getStr(R.string.error);
                break;
        }
        mCD_data.getItem_status().setText(status);
        int curNum = Util.get2byteToInt(pData[5],pData[6]);
        int toutalNum = Util.get2byteToInt(pData[3], pData[4]);
        mCD_data.getItem_tv_id3_index_msg().setText(curNum+"/"+toutalNum);
        int curTime = Util.get2byteToInt(pData[9],pData[10]);
        int totalTime = Util.get2byteToInt(pData[7],pData[8]);
        int progress = (int) ((curTime*1.00f)/(totalTime*1.00f) *100);
        mCD_data.getItem_tv_current_time().setText((curTime/60) +":"+ (curTime%60));
        mCD_data.getItem_tv_total_time().setText((totalTime/60) +":"+ (totalTime%60));
        mCD_data.getItem_progressbar_time().setProgress(progress);

        switch(Util.getData(pData[2],4,5)){
            case 0:
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
                break;
            case 1:
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_n);
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_p);
                break;
            case 2:
                mCD_data.getItem_btn_repeat().setBackground(R.drawable.radio_preset_p);
                mCD_data.getItem_btn_random().setBackground(R.drawable.radio_preset_n);
                break;
        }
        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData,0);
    }

    private void readCdMessage(byte[] pData, int size){
        //曲目没用到
        String msg = "";
        try{
            byte[] data = new byte[size-5];
            for(int i = 0;i < size - 5;i++){
                data[i] = pData[i+5];
            }
            msg = new String(data, "UTF-8");
        }catch (Exception e){
            Log.i("AutoCanLog","exception:"+msg);
            e.printStackTrace();
        }
        if(pData[2] == 0x01){
            mCD_data.getItem_tv_song_name().setText(msg);
        }else if(pData[2] == 0x02){
            mCD_data.getItem_tv_song_album().setText(msg);
        }if(pData[2] == 0x03){
            mCD_data.getItem_tv_song_artist().setText(msg);
        }if(pData[2] == (byte)0x80){
            mCD_data.getItem_other_msg().setText(msg);
        }
        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData,0);
    }

    @Override
    public void callBackOnCDClick(View v) {
        super.callBackOnCDClick(v);
        byte[] data = new byte[5];
        data[0] = (byte) 0x88;
        data[1] = 0x03;
        switch (v.getId()){
            case R.id.btn_pre:
                data[2] = 0x02;
                break;
            case R.id.btn_next:
                data[2] = 0x01;
                break;
            case R.id.btn_play:
                data[2] = 0x13;
                break;
            case R.id.btn_pause:
                data[2] = 0x14;
                break;
            case R.id.btn_repeat:
                data[2] = 0x11;
                break;
            case R.id.btn_random:
                data[2] = 0x08;
                break;
            case R.id.btn_seek_down:
                data[2] = 0x04;
                break;
            case R.id.btn_seek_up:
                data[2] = 0x03;
                break;
            case R.id.btn_temp_one://停止
                data[2] = 0x00;
                break;
            case R.id.btn_temp_two://播放指定曲目
                popDialogCd();
                return;
            case R.id.btn_temp_three://获取音轨列表信息
                data[2] = (byte) 0x82;
                data[3] = (byte) (curTrack>>8);
                data[4] = (byte) curTrack;
                break;
        }
        sendCmdToCan(data, data.length);
    }

    private void popDialogCd(){
        AlertDialog.Builder builder = new AlertDialog.Builder(CanApp.GetInstance().getActivity());
        LayoutInflater inflater =
                (LayoutInflater) CanApp.GetInstance().getActivity().getSystemService(LAYOUT_INFLATER_SERVICE);
        final View view = inflater.inflate(R.layout.layout_hw_ford_dialog, null);
        TextView tvHint = view.findViewById(R.id.tv_hint);
        tvHint.setText(getStr(R.string.input_play_tract));
        builder.setView(view ).setPositiveButton(
                R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        EditText et = (EditText) view.findViewById(R.id.edit_text);
                        String userMsg = et.getText().toString();
                        if(userMsg.equals("")){
                            showToat(getStr(R.string.input_error));
                            return;
                        }
                        try{
                            int cdNum = Integer.valueOf(userMsg);
                            byte[] data = new byte[5];
                            data[0] = (byte) 0x88;
                            data[1] = 0x03;
                            data[2] = 0x0F;
                            data[3] = (byte) (cdNum>>8);
                            data[4] = (byte) cdNum;
                            sendCmdToCan(data, data.length);
                        }catch (Exception e){
                            showToat(getStr(R.string.input_error));
                            e.printStackTrace();
                        }
                    }
                });
        builder.show();
    }

    private void showToat(final String msg){
        Handler handlerThree=new Handler(Looper.getMainLooper());
        handlerThree.post(new Runnable(){
            @Override
            public void run(){
                Toast.makeText(mServiceContext.getApplicationContext(),msg,Toast.LENGTH_SHORT).show();
            }
        });
    }

    //语音控制
    @Override
    public void voiceCtrl(int voice_key) {
        super.voiceCtrl(voice_key);
        switch (voice_key){
            case VoiceCtrlContants.AIR_OPEN_SKY_WINDOW: 
                sendStringCmd("87023001");
                break;
            case VoiceCtrlContants.AIR_CLOSE_SKY_WINDOW:
                sendStringCmd("87023000");
                break;
            case VoiceCtrlContants.AIR_OPEN_ALL_WINDOWS:
                sendStringCmd("87020101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_ALL_WINDOWS:
                sendStringCmd("87020100");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_RIGHT_WINDOW:
                sendStringCmd("87020301");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_RIGHT_WINDOW:
                sendStringCmd("87020300");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_LEFT_WINDOW:
                sendStringCmd("87020201");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_LEFT_WINDOW:
                sendStringCmd("87020200");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_RIGHT_WINDOW:
                sendStringCmd("87020501");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_RIGHT_WINDOW:
                sendStringCmd("87020500");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_LEFT_WINDOW:
                sendStringCmd("87020401");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_LEFT_WINDOW:
                sendStringCmd("87020400");
                break;
            case VoiceCtrlContants.AIR_OPEN_AIR:
                sendStringCmd("87020601");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AIR:
                sendStringCmd("87020600");
                break;
            case VoiceCtrlContants.AIR_OPEN_AC:
                sendStringCmd("87020701");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AC:
                sendStringCmd("87020700");
                break;
            case VoiceCtrlContants.AIR_FAN_ADD:
                sendStringCmd("87020801");
                break;
            case VoiceCtrlContants.AIR_FAN_DEC:
                sendStringCmd("87020800");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_ADD:
                sendStringCmd("87020A01");
                break;
            case VoiceCtrlContants.AIR_LEFT_TEMP_DEC:
                sendStringCmd("87020A00");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_ADD:
                sendStringCmd("87020C01");
                break;
            case VoiceCtrlContants.AIR_RIGHT_TEMP_DEC:
                sendStringCmd("87020C00");
                break;
            case VoiceCtrlContants.AIR_OPEN_AUTO:
                sendStringCmd("87020E01");
                break;
            case VoiceCtrlContants.AIR_CLOSE_AUTO:
                sendStringCmd("87020E00");
                break;
            case VoiceCtrlContants.AIR_INNER_CYCLE:
                sendStringCmd("87020F00");
                break;
            case VoiceCtrlContants.AIR_OUT_CYCLE:
                sendStringCmd("87020F01");
                break;
            case VoiceCtrlContants.AIR_OPEN_FRONT_DEFOGER:
                sendStringCmd("87021001");
                break;
            case VoiceCtrlContants.AIR_CLOSE_FRONT_DEFOGER:
                sendStringCmd("87021000");
                break;
            case VoiceCtrlContants.AIR_OPEN_REAR_DEFOGER:
                sendStringCmd("87021101");
                break;
            case VoiceCtrlContants.AIR_CLOSE_REAR_DEFOGER:
                sendStringCmd("87021100");
                break;
            case VoiceCtrlContants.AIR_OPEN_DUAL:
                sendStringCmd("87021201");
                break;
            case VoiceCtrlContants.AIR_CLOSE_DUAL:
                sendStringCmd("87021200");
                break;
            case VoiceCtrlContants.AIR_PALL_WIND_MODE:
                sendStringCmd("87021300");
                break;
            case VoiceCtrlContants.AIR_PALL_DOWN_WIND_MODE:
                sendStringCmd("87021301");
                break;
            case VoiceCtrlContants.AIR_DOWN_WIND_MODE:
                sendStringCmd("87021302");
                break;
            case VoiceCtrlContants.AIR_UP_DOWN_WIND_MODE:
                sendStringCmd("87021303");
                break;
            
        }
    }
}

