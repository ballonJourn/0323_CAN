package com.hcn.autocan.SimpleSoft.VWGolfMQB;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

import android.annotation.SuppressLint;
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

import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.activity.AirSetFragment;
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
import com.hcn.autocan.hiworld.gm.tpms.ITpms;
import com.hcn.autocan.hiworld.gm.tpms.TPMS;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.raise.GS.RaiseTrumpchiDecoder;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class VW_Golf7DataDecorder extends CanDataBaseDecorder {

    private static final String TAG = "Golf";

    CanbusData_VWGolfMQB mCanbusData = null;
    CanDrivingModeSelect mCanDrivingModeSelect = null;
    int[][] GolfMenuItemData = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_kmrodb, R.string.main_carinfo},
            {R.drawable.can_tpms, R.string.TPMS},
    };
    private boolean isCalling = false;
    public int mRightTemp = 0;
    public int mLeftTemp = 0;

    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private IAir air_obj;
    private IAir air_obj_rear;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    public VW_Golf7DataDecorder(Context mContext) {
        super(mContext);
        // //
        air_obj = new AIR();
        air_obj_rear = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mCanbusData = new CanbusData_VWGolfMQB();

        mCanDrivingModeSelect = new CanDrivingModeSelect(R.layout.drive_mode_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mCanbusData.RefreshType = CanBaseData.CanUINoneType;

        mRadarOnClick = new RadarOnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);

                        imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        camera_close = null;

                        Button btn_temp;
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_baic_front);
                        btn_temp.setTextSize(20.0f);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_baic_left);
                        btn_temp.setTextSize(20.0f);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_baic_rear);
                        btn_temp.setTextSize(20.0f);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_baic_right);
                        btn_temp.setTextSize(20.0f);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.quanjing_autoview);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.Radar_Car_Model_Open);
                        btn_temp.setTextSize(20.0f);

						btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
						btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.Radar_Car_Model_Close);
                        btn_temp.setTextSize(20.0f);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_all_car_show);
                        btn_temp.setTextSize(20.0f);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_serven);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.Exit);
                        btn_temp.setTextSize(20.0f);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.ctrl_360_eight);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.geely_3d_mode);
                        btn_temp.setTextSize(20.0f);

                        myHandler.removeMessages(DISMISS_ICON);
                        myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
                        break;
                    case MotionEvent.ACTION_MOVE:
                    case MotionEvent.ACTION_UP:
                        break;
                }
            }
        });

        initTpms(mContext);
        initSetting();
    }


    class RadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {

            switch (v.getId()) {
                case R.id.camera_change:
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("c6024f00");//前视
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("c6024f01"); //左视
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("c6024f02"); //后视
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("c6024f03"); //右视
                    break;
                case R.id.quanjing_autoview:
                    sendStringCmd("c6024f04"); //
                    break;
                case R.id.crtl_360_left_right:
                    sendStringCmd("c6024f05"); //
                    break;
                case R.id.crtl_360_vision_set:
                    sendStringCmd("c6024f06"); //
                    break;
                case R.id.ctrl_360_serven:
                    sendStringCmd("c6024f07"); //
                    break;
                case R.id.ctrl_360_eight:
                    sendStringCmd("c6024f08"); //
                    break;
                case R.id.btn_hide_right_radar:
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    break;
                default:
                    break;
            }

            myHandler.removeMessages(DISMISS_ICON);
            myHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON = 2;
    private static final int SHOW_DIALOG = 3;
    private static final int CHANG_BG = 1;
    private static final int MUTE_STATE = 4;
    @SuppressLint("HandlerLeak")
    private final Handler myHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {

            switch (msg.what) {
                case MUTE_STATE:
                case CHANG_BG:
                case SHOW_DIALOG:
                    break;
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
    };

    private void initTpms(Context mContext) {
        front_left_tpms = new TPMS(mContext);
        front_right_tpms = new TPMS(mContext);
        rear_left_tpms = new TPMS(mContext);
        rear_right_tpms = new TPMS(mContext);
        bk_tpms = new TPMS(mContext);
    }

    //胎压相关
    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList = new ArrayList<ITpms>();

    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

    private void readTmpsInfo(byte[] pData, int size) {

        if ((pData[0] & 0xff) == 0x65) {

            if (Util.getData(pData[2], 0) == 0) {
                front_left_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
            } else {
                front_left_tpms.setTyrePressMsg(getStr(R.string.hw_jh_tpms_red));
            }

            if (Util.getData(pData[2], 1) == 0) {
                front_left_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
            } else {
                front_left_tpms.setTyrePressMsg(getStr(R.string.hw_jh_tpms_red));
            }

            if (Util.getData(pData[2], 2) == 0) {
                rear_left_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
            } else {
                rear_left_tpms.setTyrePressMsg(getStr(R.string.hw_jh_tpms_red));
            }

            if (Util.getData(pData[2], 3) == 0) {
                rear_right_tpms.setTyrePressMsg(getStr(R.string.ODB_Normal));
            } else {
                rear_right_tpms.setTyrePressMsg(getStr(R.string.hw_jh_tpms_red));
            }

            if (!tpmsList.contains(front_left_tpms)) {
                tpmsList.add(front_left_tpms);
            }
            if (!tpmsList.contains(front_right_tpms)) {
                tpmsList.add(front_right_tpms);
            }
            if (!tpmsList.contains(rear_left_tpms)) {
                tpmsList.add(rear_left_tpms);
            }
            if (!tpmsList.contains(rear_right_tpms)) {
                tpmsList.add(rear_right_tpms);
            }
        } else {
            int type = item_C695.getItemIndex();
            if (type == 0) {
                front_left_tpms.setPressureStr(((pData[3] & 0xff) / 10.0f) + " bar");
                front_right_tpms.setPressureStr(((pData[4] & 0xff) / 10.0f) + " bar");
                rear_left_tpms.setPressureStr(((pData[5] & 0xff) / 10.0f) + " bar");
                rear_right_tpms.setPressureStr(((pData[6] & 0xff) / 10.0f) + " bar");
            } else if (type == 1) {
                front_left_tpms.setPressureStr(((pData[3] & 0xff) / 2.0f) + " psi");
                front_right_tpms.setPressureStr(((pData[4] & 0xff) / 2.0f) + " psi");
                rear_left_tpms.setPressureStr(((pData[5] & 0xff) / 2.0f) + " psi");
                rear_right_tpms.setPressureStr(((pData[6] & 0xff) / 2.0f) + " psi");
            } else if (type == 2) {
                front_left_tpms.setPressureStr(((pData[3] & 0xff) * 10) + " kPa");
                front_right_tpms.setPressureStr(((pData[4] & 0xff) * 10) + " kPa");
                rear_left_tpms.setPressureStr(((pData[5] & 0xff) * 10) + " kPa");
                rear_right_tpms.setPressureStr(((pData[6] & 0xff) * 10) + " kPa");
            }

            if (!tpmsList.contains(front_left_tpms)) {
                tpmsList.add(front_left_tpms);
            }
            if (!tpmsList.contains(front_right_tpms)) {
                tpmsList.add(front_right_tpms);
            }
            if (!tpmsList.contains(rear_left_tpms)) {
                tpmsList.add(rear_left_tpms);
            }
            if (!tpmsList.contains(rear_right_tpms)) {
                tpmsList.add(rear_right_tpms);
            }
        }
        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, MyContants.TYRE_BK);
    }

    ISettingItem item_C600 = new SettingItem();
    String[][] str_C600 = {
            {getStr(R.string.German), getStr(R.string.bnr_lang_english_uk),
                    getStr(R.string.bnr_lang_english_us), getStr(R.string.French),
                    getStr(R.string.Italian), getStr(R.string.Spanish),
                    getStr(R.string.Portuguese), getStr(R.string.Polish),
                    getStr(R.string.Czech), getStr(R.string.magyar),
                    getStr(R.string.danish), getStr(R.string.Swedish),
                    getStr(R.string.Dutch), getStr(R.string.Russian),
                    getStr(R.string.greek), getStr(R.string.korean),
                    getStr(R.string.Turkish), getStr(R.string.Chinese),
                    getStr(R.string.Norwegian), getStr(R.string.hrvatski),},
            {"C6020000", "C6020001", "C6020002", "C6020003",
                    "C6020004", "C6020005", "C6020006", "C6020007",
                    "C6020008", "C6020009", "C602000A", "C602000B",
                    "C602000D", "C6020010", "C6020011", "C6020012",
                    "C6020016", "C6020017", "C602001D", "C602001E",}
    };

    ISettingItem item_C610 = new SettingItem();
    String[][] str_C610 = {
            {getStr(R.string.Close), getStr(R.string.Activation), getStr(R.string.SportMode)},
            {"C6021000", "C6021001", "C6021002"}
    };

    ISettingItem item_C611 = new SettingItem();
    String[][] str_C611 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6021100", "C6021101"}
    };

    ISettingItem item_C620 = new SettingItem();
    String[][] str_C620 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6022000", "C6022001"}
    };

    ISettingItem item_C621 = new SettingItem();

    ISettingItem item_C622 = new SettingItem();
    String[][] str_C622 = {
            {getStr(R.string.TPMSSET)},
            {"C6022201"}
    };

    ISettingItem item_C623 = new SettingItem();
    String[][] str_C623 = {
            {getStr(R.string.hw_cq_comfort), getStr(R.string.hw_cq_standard), getStr(R.string.str_fully_loaded)},
            {"C6022300", "C6022301", "C6022302"}
    };

    ISettingItem item_C630 = new SettingItem();
    String[][] str_C630 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6023000", "C6023001"}
    };

    ISettingItem item_C631 = new SettingItem();
    String[][] str_C631 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6023100", "C6023101"}
    };

    ISettingItem item_C632 = new SettingItem();
    String[][] str_C632 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6023200", "C6023201"}
    };

    ISettingItem item_C633 = new SettingItem();
    String[][] str_C633 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6023300", "C6023301"}
    };

    ISettingItem item_C634 = new SettingItem();
    String[][] str_C634 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6023400", "C6023401"}
    };

    ISettingItem item_C635 = new SettingItem();
    String[][] str_C635 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6023500", "C6023501"}
    };

    ISettingItem item_C636 = new SettingItem();
    String[][] str_C636 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6023600", "C6023601"}
    };

    ISettingItem item_C637 = new SettingItem();
    String[][] str_C637 = {
            {getStr(R.string.Normal), getStr(R.string.Sport), getStr(R.string.Eco)},
            {"C6023700", "C6023701", "C6023702"}
    };

    ISettingItem item_C638 = new SettingItem();
    String[][] str_C638 = {
            {getStr(R.string.nearer), getStr(R.string.bnr_jp_near), getStr(R.string.Medium), getStr(R.string.far), getStr(R.string.JeepRemote)},
            {"C6023800", "C6023801", "C6023802", "C6023803", "C6023804"}
    };

    ISettingItem item_C639 = new SettingItem();
    String[][] str_C639 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6023900", "C6023901"}
    };

    ISettingItem item_C63A = new SettingItem();
    String[][] str_C63A = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6023A00", "C6023A01"}
    };

    ISettingItem item_C63B = new SettingItem();
    String[][] str_C63B = {
            {"1", "2", "3", "4", "5"},
            {"C6023B00", "C6023B01", "C6023B02", "C6023B03", "C6023B04"}
    };

    ISettingItem item_C640 = new SettingItem();
    String[][] str_C640 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6024000", "C6024001"}
    };

    ISettingItem item_C641 = new SettingItem();
    String[][] str_C641 = {
            {"1", "2", "3", "4", "5",
                    "6", "7", "8", "9"},
            {"C6024101", "C6024102", "C6024103", "C6024104", "C6024105", "C6024106", "C6024107", "C6024108", "C6024109"}
    };

    ISettingItem item_C642 = new SettingItem();
    String[][] str_C642 = {
            {"1", "2", "3", "4", "5",
                    "6", "7", "8", "9"},
            {"C6024201", "C6024202", "C6024203", "C6024204", "C6024205", "C6024206", "C6024207", "C6024208", "C6024209"}
    };

    ISettingItem item_C643 = new SettingItem();
    String[][] str_C643 = {
            {"1", "2", "3", "4", "5",
                    "6", "7", "8", "9"},
            {"C6024301", "C6024302", "C6024303", "C6024304", "C6024305", "C6024306", "C6024307", "C6024308", "C6024309"}
    };

    ISettingItem item_C644 = new SettingItem();
    String[][] str_C644 = {
            {"1", "2", "3", "4", "5",
                    "6", "7", "8", "9"},
            {"C6024401", "C6024402", "C6024403", "C6024404", "C6024405", "C6024406", "C6024407", "C6024408", "C6024409"}
    };

    ISettingItem item_C645 = new SettingItem();
    String[][] str_C645 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6024500", "C6024501"}
    };

    ISettingItem item_C646 = new SettingItem();
    String[][] str_C646 = {
            {getStr(R.string.raise_vw_bc_vertical), getStr(R.string.raise_vw_bc_side),
                    getStr(R.string.raise_vw_bc_ov_look), getStr(R.string.raise_vw_bc_narrow),
                    getStr(R.string.right_video_mode), getStr(R.string.left_video_mode),
                    getStr(R.string.both_sides_mode), getStr(R.string.str_vertical_3d),
                    getStr(R.string.str_45degree_3d), getStr(R.string.str_horizontal_3d)},
            {"C6024600", "C6024601", "C6024602", "C6024603"
                    , "C6024604", "C6024605", "C6024606", "C6024607"
                    , "C6024608", "C6024609"}
    };

    ISettingItem item_C64A = new SettingItem();
    String[][] str_C64A = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6024A00", "C6024A01"}
    };

    ISettingItem item_C64B = new SettingItem();
    String[][] str_C64B = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6024B00", "C6024B01"}
    };

    ISettingItem item_C64C = new SettingItem();
    String[][] str_C64C = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6024C00", "C6024C01"}
    };

    ISettingItem item_C650 = new SettingItem();
    String[][] str_C650 = {
            {getStr(R.string.Advance), getStr(R.string.Timely), getStr(R.string.Delayed)},
            {"C6025000", "C6025001", "C6025002"}
    };

    ISettingItem item_C651 = new SettingItem();
    String[][] str_C651 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6025100", "C6025101"}
    };

    ISettingItem item_C652 = new SettingItem();
    String[][] str_C652 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6025200", "C6025201"}
    };

    ISettingItem item_C653 = new SettingItem();
    ISettingItem item_C654 = new SettingItem();
    ISettingItem item_C655 = new SettingItem();
    ISettingItem item_C657 = new SettingItem();
    ISettingItem item_C658 = new SettingItem();

    ISettingItem item_C656 = new SettingItem();
    String[][] str_C656 = {
            {getStr(R.string.DrivingOnTheRight), getStr(R.string.DrivingOnTheLeft)},
            {"C6025600", "C6025601"}
    };

    ISettingItem item_C659 = new SettingItem();
    String[][] str_C659 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6025900", "C6025901"}
    };

    ISettingItem item_C65A = new SettingItem();
    String[][] str_C65A = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6025A00", "C6025A01"}
    };

    ISettingItem item_C65B = new SettingItem();
    ISettingItem item_C65C = new SettingItem();
    ISettingItem item_C65D = new SettingItem();

    ISettingItem item_C6D0 = new SettingItem();
    String[][] str_C6D0 = {
            {getStr(R.string.Normal), getStr(R.string.Sport), getStr(R.string.Eco),
                    getStr(R.string.str_individual), getStr(R.string.SnowMode), getStr(R.string.str_offroad),
                    getStr(R.string.str_individual_offroad), getStr(R.string.hw_bk_comfort)},
            {"C602D000", "C602D001", "C602D002", "C602D003", "C602D004", "C602D005", "C602D006", "C602D007"}
    };

    ISettingItem item_C6D1 = new SettingItem();
    String[][] str_C6D1 = {
            {getStr(R.string.Normal), getStr(R.string.Sport)},
            {"C602D200", "C602D201"}
    };

    ISettingItem item_C6D2 = new SettingItem();
    String[][] str_C6D2 = {
            {getStr(R.string.Normal), getStr(R.string.Sport), getStr(R.string.Eco)},
            {"C602D200", "C602D201", "C602D202"}
    };

    ISettingItem item_C6D3 = new SettingItem();
    String[][] str_C6D3 = {
            {getStr(R.string.Normal), getStr(R.string.Eco)},
            {"C602D300", "C602D301"}
    };

    ISettingItem item_C6D6 = new SettingItem();
    String[][] str_C6D6 = {
            {getStr(R.string.Normal), getStr(R.string.str_offroad)},
            {"C602D600", "C602D603"}
    };

    ISettingItem item_C6D7 = new SettingItem();
    String[][] str_C6D7 = {
            {getStr(R.string.Normal), getStr(R.string.Sport)},
            {"C602D700", "C602D701"}
    };

    ISettingItem item_C6D8 = new SettingItem();
    String[][] str_C6D8 = {
            {getStr(R.string.Normal), getStr(R.string.Sport), getStr(R.string.Eco), getStr(R.string.str_offroad)},
            {"C602D800", "C602D801", "C602D802", "C602D803"}
    };

    ISettingItem item_C6D9 = new SettingItem();
    String[][] str_C6D9 = {
            {getStr(R.string.Normal), getStr(R.string.Eco)},
            {"C602D800", "C602D801",}
    };

    ISettingItem item_C6DA = new SettingItem();
    String[][] str_C6DA = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602DA00", "C602DA01",}
    };

    ISettingItem item_C6DB = new SettingItem();
    String[][] str_C6DB = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602DB00", "C602DB01",}
    };

    ISettingItem item_C6DC = new SettingItem();
    String[][] str_C6DC = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602DC00", "C602DC01",}
    };

    ISettingItem item_C6DD = new SettingItem();
    String[][] str_C6DD = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602DD00", "C602DD01",}
    };

    ISettingItem item_C6DE = new SettingItem();
    String[][] str_C6DE = {
            {getStr(R.string.hw_mzd_conset_set)},
            {"C602DE00",}
    };


    ISettingItem item_C65E = new SettingItem();
    String[][] str_C65E = {
            {getStr(R.string.OFF), getStr(R.string.LightColorSelection1),
                    getStr(R.string.LightColorSelection2), getStr(R.string.LightColorSelection3),
                    getStr(R.string.LightColorSelection4), getStr(R.string.LightColorSelection4),
                    getStr(R.string.yellow), getStr(R.string.orange), getStr(R.string.red),
                    getStr(R.string.pink_red), getStr(R.string.pink), getStr(R.string.blue),
                    getStr(R.string.ClearBlue), getStr(R.string.green), getStr(R.string.golf_c_ju_yellow)},
            {"C6025E00", "C6025E01", "C6025E02", "C6025E03", "C6025E04",
                    "C6025E05", "C6025E06", "C6025E07", "C6025E08", "C6025E09",
                    "C6025E0A", "C6025E0B", "C6025E0C", "C6025E0D", "C6025E0E",}
    };

    ISettingItem item_C65F = new SettingItem();
    String[][] str_C65F = {
            {"0", "1", "2", "3", "4", "5", "6"},
            {"C6025F00", "C6025F01", "C6025F02", "C6025F03", "C6025F04", "C6025F05", "C6025F06",}
    };

    ISettingItem item_C660 = new SettingItem();
    String[][] str_C660 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6026000", "C6026001"}
    };

    ISettingItem item_C661 = new SettingItem();
    String[][] str_C661 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6026100", "C6026101"}
    };

    ISettingItem item_C662 = new SettingItem();
    String[][] str_C662 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6026200", "C6026201"}
    };

    ISettingItem item_C663 = new SettingItem();
    String[][] str_C663 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6026300", "C6026301"}
    };

    ISettingItem item_C664 = new SettingItem();
    String[][] str_C664 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6026400", "C6026401"}
    };

    ISettingItem item_C665 = new SettingItem();
    String[][] str_C665 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6026500", "C6026501"}
    };

    ISettingItem item_C670 = new SettingItem();
    String[][] str_C670 = {
            {getStr(R.string.Close), getStr(R.string.DriverSideWindow), getStr(R.string.AllWindows)},
            {"C6027000", "C6027001", "C6027002"}
    };

    ISettingItem item_C671 = new SettingItem();
    String[][] str_C671 = {
            {getStr(R.string.OneDoor), getStr(R.string.VehicleSide), getStr(R.string.AllDoor)},
            {"C6027100", "C6027101", "C6027102"}
    };

    ISettingItem item_C672 = new SettingItem();
    String[][] str_C672 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6027200", "C6027201"}
    };

    ISettingItem item_C673 = new SettingItem();
    String[][] str_C673 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6027300", "C6027301"}
    };

    ISettingItem item_C674 = new SettingItem();
    String[][] str_C674 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6027400", "C6027401"}
    };

    ISettingItem item_C675 = new SettingItem();
    String[][] str_C675 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6027500", "C6027501"}
    };

    ISettingItem item_C676 = new SettingItem();
    String[][] str_C676 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6027600", "C6027601"}
    };

    ISettingItem item_C677 = new SettingItem();
    String[][] str_C677 = {
            {getStr(R.string.Open)},
            {"C6027701"}
    };

    ISettingItem item_C678 = new SettingItem();
    String[][] str_C678 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6027800", "C6027801"}
    };

    ISettingItem item_C680 = new SettingItem();
    String[][] str_C680 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028000", "C6028001"}
    };

    ISettingItem item_C681 = new SettingItem();
    String[][] str_C681 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028100", "C6028101"}
    };

    ISettingItem item_C682 = new SettingItem();
    String[][] str_C682 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028200", "C6028201"}
    };

    ISettingItem item_C683 = new SettingItem();
    String[][] str_C683 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028300", "C6028301"}
    };

    ISettingItem item_C684 = new SettingItem();
    String[][] str_C684 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028400", "C6028401"}
    };

    ISettingItem item_C685 = new SettingItem();
    String[][] str_C685 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028500", "C6028501"}
    };

    ISettingItem item_C686 = new SettingItem();
    String[][] str_C686 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028600", "C6028601"}
    };

    ISettingItem item_C687 = new SettingItem();
    String[][] str_C687 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028700", "C6028701"}
    };

    ISettingItem item_C688 = new SettingItem();
    String[][] str_C688 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028800", "C6028801"}
    };

    ISettingItem item_C689 = new SettingItem();
    String[][] str_C689 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028900", "C6028901"}
    };

    ISettingItem item_C68A = new SettingItem();
    String[][] str_C68A = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028A00", "C6028A01"}
    };

    ISettingItem item_C68B = new SettingItem();
    String[][] str_C68B = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6028B00", "C6028B01"}
    };

    ISettingItem item_C690 = new SettingItem();
    String[][] str_C690 = {
            {getStr(R.string.km), getStr(R.string.mile)},
            {"C6029000", "C6029001"}
    };

    ISettingItem item_C691 = new SettingItem();
    String[][] str_C691 = {
            {getStr(R.string.KmH), getStr(R.string.mph)},
            {"C6029100", "C6029101"}
    };

    ISettingItem item_C692 = new SettingItem();
    String[][] str_C692 = {
            {getStr(R.string.Centigrade), getStr(R.string.Fahrenheit)},
            {"C6029200", "C6029201"}
    };

    ISettingItem item_C693 = new SettingItem();
    String[][] str_C693 = {
            {getStr(R.string.L), getStr(R.string.galUK), getStr(R.string.galUS)},
            {"C6029300", "C6029301", "C6029302"}
    };

    ISettingItem item_C694 = new SettingItem();
    String[][] str_C694 = {
            {getStr(R.string.mpgUK), getStr(R.string.L100km), getStr(R.string.mpgUS), getStr(R.string.kmL)},
            {"C6029400", "C6029401", "C6029402", "C6029403"}
    };

    ISettingItem item_C695 = new SettingItem();
    String[][] str_C695 = {
            {getStr(R.string.bar), getStr(R.string.psi), getStr(R.string.kPa)},
            {"C6029500", "C6029501", "C6029502"}
    };

    ISettingItem item_C69B = new SettingItem();
    String[][] str_C69B = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6029B00", "C6029B01"}
    };

    ISettingItem item_C69C = new SettingItem();
    String[][] str_C69C = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6029C00", "C6029C01"}
    };

    ISettingItem item_C69D = new SettingItem();
    String[][] str_C69D = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6029D00", "C6029D01"}
    };

    ISettingItem item_C69E = new SettingItem();
    String[][] str_C69E = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6029E00", "C6029E01"}
    };

    ISettingItem item_C69F = new SettingItem();
    String[][] str_C69F = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C6029F00", "C6029F01"}
    };


    ISettingItem item_C6C0 = new SettingItem();
    String[][] str_C6C0 = {
            {getStr(R.string.Restorefactorysettings)},
            {"C602C000"}
    };

    ISettingItem item_C6C1 = new SettingItem();
    String[][] str_C6C1 = {
            {getStr(R.string.Restorefactorysettings)},
            {"C602C100"}
    };

    ISettingItem item_C6C2 = new SettingItem();
    String[][] str_C6C2 = {
            {getStr(R.string.Restorefactorysettings)},
            {"C602C200"}
    };

    ISettingItem item_C6C3 = new SettingItem();
    String[][] str_C6C3 = {
            {getStr(R.string.Restorefactorysettings)},
            {"C602C300"}
    };

    ISettingItem item_C6C4 = new SettingItem();
    String[][] str_C6C4 = {
            {getStr(R.string.Restorefactorysettings)},
            {"C602C400"}
    };

    ISettingItem item_C6C5 = new SettingItem();
    String[][] str_C6C5 = {
            {getStr(R.string.Restorefactorysettings)},
            {"C602C500"}
    };

    ISettingItem item_C6C6 = new SettingItem();
    String[][] str_C6C6 = {
            {getStr(R.string.Restorefactorysettings)},
            {"C602C600"}
    };

    ISettingItem item_C6C7 = new SettingItem();
    String[][] str_C6C7 = {
            {getStr(R.string.Restorefactorysettings)},
            {"C602C700"}
    };

    ISettingItem item_C6C8 = new SettingItem();
    String[][] str_C6C8 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C602C800", "C602C801"}
    };

    ISettingItem item_C6C9 = new SettingItem();
    String[][] str_C6C9 = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C602C900", "C602C901"}
    };

    ISettingItem item_C6CA = new SettingItem();
    String[][] str_C6CA = {
            {getStr(R.string.Close), getStr(R.string.Open)},
            {"C602CA00", "C602CA01"}
    };

    ISettingItem item_C6A0 = new SettingItem();
    String[][] str_C6A0 = {
            {getStr(R.string.OFF), getStr(R.string.HDF1_1), getStr(R.string.HDF1_2), getStr(R.string.HDF1_3)},
            {"C602A000", "C602A001", "C602A002", "C602A003"}
    };

    ISettingItem item_C6A1 = new SettingItem();
    String[][] str_C6A1 = {
            {getStr(R.string.OFF), getStr(R.string.HDF1_1), getStr(R.string.HDF1_2), getStr(R.string.HDF1_3)},
            {"C602A100", "C602A101", "C602A102", "C602A103"}
    };

    ISettingItem item_C6A2 = new SettingItem();
    String[][] str_C6A2 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602A200", "C602A201",}
    };

    ISettingItem item_C6A3 = new SettingItem();
    String[][] str_C6A3 = {
            {getStr(R.string.Auto), getStr(R.string.Manual)},
            {"C602A300", "C602A301",}
    };

    ISettingItem item_C6A4 = new SettingItem();
    String[][] str_C6A4 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602A400", "C602A401",}
    };

    ISettingItem item_C6A5 = new SettingItem();
    String[][] str_C6A5 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602A500", "C602A501",}
    };

    ISettingItem item_C6A6 = new SettingItem();
    String[][] str_C6A6 = {
            {getStr(R.string.HDF1_0), getStr(R.string.HDF1_1), getStr(R.string.HDF1_2), getStr(R.string.HDF1_3),
                    getStr(R.string.HDF1_4), getStr(R.string.HDF1_5), "6", "7",},
            {"C602A600", "C602A601", "C602A602", "C602A603",
                    "C602A604", "C602A605", "C602A606", "C602A607",}
    };

    ISettingItem item_C6A7 = new SettingItem();
    String[][] str_C6A7 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602A700", "C602A701",}
    };

    ISettingItem item_C6A8 = new SettingItem();
    String[][] str_C6A8 = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602A800", "C602A801",}
    };

    ISettingItem item_C6A9 = new SettingItem();
    String[][] str_C6A9 = {
            {getStr(R.string.Low), getStr(R.string.Medium), getStr(R.string.High)},
            {"C602A900", "C602A901", "C602A902",}
    };

    ISettingItem item_C6AA = new SettingItem();
    String[][] str_C6AA = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602AA00", "C602AA02"}
    };

    ISettingItem item_C6AB = new SettingItem();
    String[][] str_C6AB = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602AB00", "C602AB01"}
    };

    ISettingItem item_C6AC = new SettingItem();
    String[][] str_C6AC = {
            {getStr(R.string.OFF), getStr(R.string.ON)},
            {"C602AC00", "C602AC01"}
    };

    ISettingItem item_C6AD = new SettingItem();
    String[][] str_C6AD = {
            {getStr(R.string.OFF), getStr(R.string.HDF1_1), getStr(R.string.HDF1_2), getStr(R.string.HDF1_3)},
            {"C602AD00", "C602AD01", "C602AD02", "C602AD03"}
    };

    ISettingItem item_C6AE = new SettingItem();
    String[][] str_C6AE = {
            {getStr(R.string.OFF), getStr(R.string.HDF1_1), getStr(R.string.HDF1_2), getStr(R.string.HDF1_3)},
            {"C602AE00", "C602AE01", "C602AE02", "C602AE03"}
    };

    ISettingItem item_C6AF = new SettingItem();
    String[][] str_C6AF = {
            {getStr(R.string.OFF), getStr(R.string.ON),},
            {"C602AF00", "C602AF01",}
    };

    ISettingItem item_C6B0 = new SettingItem();
    String[][] str_C6B0 = {
            {getStr(R.string.OFF), getStr(R.string.ON),},
            {"C602B000", "C602B001",}
    };

    ISettingItem item_C6B1 = new SettingItem();
    String[][] str_C6B1 = {
            {getStr(R.string.light), getStr(R.string.Medium), getStr(R.string.strong),},
            {"C602B100", "C602B101", "C602B102"}
    };

    ISettingItem item_C6B2 = new SettingItem();
    String[][] str_C6B2 = {
            {getStr(R.string.OFF), getStr(R.string.ON),},
            {"C602B200", "C602B201",}
    };

    ISettingItem item_C6B3 = new SettingItem();
    String[][] str_C6B3 = {
            {getStr(R.string.OFF), getStr(R.string.ON),},
            {"C602B300", "C602B301",}
    };

    ISettingItem item_C6B4 = new SettingItem();
    String[][] str_C6B4 = {
            {getStr(R.string.OFF), getStr(R.string.ON),},
            {"C602B400", "C602B401",}
    };

    ISettingItem item_C6B5 = new SettingItem();
    String[][] str_C6B5 = {
            {getStr(R.string.OFF), getStr(R.string.ON),},
            {"C602B500", "C602B501",}
    };

    ISettingItem item_C6B6 = new SettingItem();
    String[][] str_C6B6 = {
            {getStr(R.string.OFF), getStr(R.string.ON),},
            {"C602B600", "C602B601",}
    };

    ISettingItem item_C6B7 = new SettingItem();
    String[][] str_C6B7 = {
            {"0", "1", "2", "3", "4", "5", "6", "7"},
            {"C602B700", "C602B701", "C602B702", "C602B703",
                    "C602B704", "C602B705", "C602B706", "C602B707",}
    };

    ISettingItem item_C6B8 = new SettingItem();
    String[][] str_C6B8 = {
            {getStr(R.string.str_temperature_addition), getStr(R.string.str_temperature_subtraction)},
            {"C602B800", "C602B801"}
    };

    ISettingItem item_C6B9 = new SettingItem();
    String[][] str_C6B9 = {
            {getStr(R.string.str_temperature_addition), getStr(R.string.str_temperature_subtraction)},
            {"C602B900", "C602B901"}
    };

    ISettingItem item_C6BA = new SettingItem();
    String[][] str_C6BA = {
            {getStr(R.string.str_temperature_addition), getStr(R.string.str_temperature_subtraction)},
            {"C602BA00", "C602BA01"}
    };

    ISettingItem item_C6BB = new SettingItem();
    String[][] str_C6BB = {
            {getStr(R.string.Manual), getStr(R.string.Auto), "MAX AC", "MAX FRONT"},
            {"C602BB00", "C602BB01", "C602BB02", "C602BB03"}
    };

    ISettingItem item_C6BC = new SettingItem();
    String[][] str_C6BC = {
            {getStr(R.string.kmrODB_unlock), getStr(R.string.kmrODB_lock)},
            {"C602BC00", "C602BC01",}
    };

    ISettingItem item_C6BD = new SettingItem();
    String[][] str_C6BD = {
            {getStr(R.string.OFF), getStr(R.string.ON),},
            {"C602BD00", "C602BD01",}
    };

    ISettingItem item_C6BE = new SettingItem();
    String[][] str_C6BE = {
            {getStr(R.string.OFF), getStr(R.string.ON),},
            {"C602BE00", "C602BE01",}
    };

    ISettingItem item_C6BF = new SettingItem();
    String[][] str_C6BF = {
            {getStr(R.string.OFF), getStr(R.string.ON),},
            {"C602BF00", "C602BF01",}
    };

    //设置
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();

    @Override
    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ArrayList<ISettingItem> settingList = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingListLight = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingListTmps = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingListShunt = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingListMirror = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingListDoor = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingListDisplay = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingListUnit = new ArrayList<ISettingItem>();
    ArrayList<ISettingItem> settingListAir = new ArrayList<ISettingItem>();
    IMenuItem menuSetting = new MenuItem();
    IMenuItem menuSettingLight = new MenuItem();
    IMenuItem menuSettingTmps = new MenuItem();
    IMenuItem menuSettingShunt = new MenuItem();
    IMenuItem menuSettingMirror = new MenuItem();
    IMenuItem menuSettingDoor = new MenuItem();
    IMenuItem menuSettingDisplay = new MenuItem();
    IMenuItem menuSettingUnit = new MenuItem();
    IMenuItem menuSettingAir = new MenuItem();

    private void initSetting() {
        item_C600.setItemTitle(getStr(R.string.CarLanguage));
        item_C600.setItemDialogStr(str_C600);

        item_C610.setItemTitle(getStr(R.string.ESCSystem));
        item_C610.setItemDialogStr(str_C610);

        item_C611.setItemTitle(getStr(R.string.str_automatic_parking));
        item_C611.setItemDialogStr(str_C611);

        item_C620.setItemTitle(getStr(R.string.SpeedWarning));
        item_C620.setItemDialogStr(str_C620);

        item_C622.setItemTitle(getStr(R.string.TPMS));
        item_C622.setItemDialogStr(str_C622);

        item_C623.setItemTitle(getStr(R.string.str_direct_pressure_monitoring));
        item_C623.setItemDialogStr(str_C623);

        item_C630.setItemTitle(getStr(R.string.LaneAssist));
        item_C630.setItemDialogStr(str_C630);

        item_C631.setItemTitle(getStr(R.string.SafeWarnSys));
        item_C631.setItemDialogStr(str_C631);

        item_C632.setItemTitle(getStr(R.string.AcConSysPro));
        item_C632.setItemDialogStr(str_C632);

        item_C633.setItemTitle(getStr(R.string.AcConSysSelDis));
        item_C633.setItemDialogStr(str_C633);

        item_C634.setItemTitle(getStr(R.string.AcConSysDis));
        item_C634.setItemDialogStr(str_C634);

        item_C635.setItemTitle(getStr(R.string.FontAssSys));
        item_C635.setItemDialogStr(str_C635);

        item_C636.setItemTitle(getStr(R.string.FrontAssWarn));
        item_C636.setItemDialogStr(str_C636);

        item_C637.setItemTitle(getStr(R.string.AcConSysPro));
        item_C637.setItemDialogStr(str_C637);

        item_C638.setItemTitle(getStr(R.string.DriveAlertSys));
        item_C638.setItemDialogStr(str_C638);

        item_C639.setItemTitle(getStr(R.string.BlindAreaMonitoring));
        item_C639.setItemDialogStr(str_C639);

        item_C63A.setItemTitle(getStr(R.string.jp_auto_start_stop));
        item_C63A.setItemDialogStr(str_C63A);

        item_C63B.setItemTitle(getStr(R.string.golf_LaneAssistSystemBrightness));
        item_C63B.setItemDialogStr(str_C63B);

        item_C640.setItemTitle(getStr(R.string.ActiveAuto));
        item_C640.setItemDialogStr(str_C640);

        item_C641.setItemTitle(getStr(R.string.FrontVol));
        item_C641.setItemDialogStr(str_C641);

        item_C642.setItemTitle(getStr(R.string.FrontToneSet));
        item_C642.setItemDialogStr(str_C642);

        item_C643.setItemTitle(getStr(R.string.RearVol));
        item_C643.setItemDialogStr(str_C643);

        item_C644.setItemTitle(getStr(R.string.RearToneSet));
        item_C644.setItemDialogStr(str_C644);

        item_C645.setItemTitle(getStr(R.string.parkandmanoeuvring));
        item_C645.setItemDialogStr(str_C645);

        item_C646.setItemTitle(getStr(R.string.bnr_reverse_set));
        item_C646.setItemDialogStr(str_C646);

        item_C64A.setItemTitle(getStr(R.string.bnr_jp_radar_park_assist));
        item_C64A.setItemDialogStr(str_C64A);

        item_C64B.setItemTitle(getStr(R.string.golf_c_drive_assist));
        item_C64B.setItemDialogStr(str_C64B);

        item_C64C.setItemTitle(getStr(R.string.hw_gm_park_sys));
        item_C64C.setItemDialogStr(str_C64C);

        item_C650.setItemTitle(getStr(R.string.LightFuZu));
        item_C650.setItemDialogStr(str_C650);

        item_C651.setItemTitle(getStr(R.string.AutoHeadLight));
        item_C651.setItemDialogStr(str_C651);

        item_C652.setItemTitle(getStr(R.string.LaneChangeLight));
        item_C652.setItemDialogStr(str_C652);

        item_C653.setItemTitle(getStr(R.string.InstrumentLight));
        item_C653.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C653.setShowValue("0");

        item_C654.setItemTitle(getStr(R.string.ComeHomeFun));
        item_C654.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C654.setShowValue("0");

        item_C655.setItemTitle(getStr(R.string.LeaveHomeFun));
        item_C655.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C655.setShowValue("0");

        item_C656.setItemTitle(getStr(R.string.TravelMode));
        item_C656.setItemDialogStr(str_C656);

        item_C657.setItemTitle(getStr(R.string.DoorEnvLight));
        item_C657.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C657.setShowValue("0");

        item_C658.setItemTitle(getStr(R.string.str_footwell_light));
        item_C658.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C658.setShowValue("0");

        item_C659.setItemTitle(getStr(R.string.Dynamicheadlightfollowup));
        item_C659.setItemDialogStr(str_C659);

        item_C65A.setItemTitle(getStr(R.string.Dynamiclightauxiliary));
        item_C65A.setItemDialogStr(str_C65A);

        item_C65B.setItemTitle(getStr(R.string.DomeLightControlLighting));
        item_C65B.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C65B.setShowValue("0");

        item_C65C.setItemTitle(getStr(R.string.bnr_front_light));
        item_C65C.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C65C.setShowValue("0");

        item_C65D.setItemTitle(getStr(R.string.bnr_total_light));
        item_C65D.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C65D.setShowValue("0");

        item_C65E.setItemTitle(getStr(R.string.LightingColorSelection));
        item_C65E.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        item_C65E.setShowValue("0");

        item_C65F.setItemTitle(getStr(R.string.str_headlight_range_control));
        item_C65F.setItemDialogStr(str_C65F);

        item_C660.setItemTitle(getStr(R.string.SynAdjust));
        item_C660.setItemDialogStr(str_C660);

        item_C661.setItemTitle(getStr(R.string.Lowerrever));
        item_C661.setItemDialogStr(str_C661);

        item_C662.setItemTitle(getStr(R.string.AutoWiping));
        item_C662.setItemDialogStr(str_C662);

        item_C663.setItemTitle(getStr(R.string.RearWindowWip));
        item_C663.setItemDialogStr(str_C663);

        item_C664.setItemTitle(getStr(R.string.Incarrearviewmirrorinsidethefold));
        item_C664.setItemDialogStr(str_C664);

        item_C665.setItemTitle(getStr(R.string.raise_vw_wiper_in_fix));
        item_C665.setItemDialogStr(str_C665);

        item_C670.setItemTitle(getStr(R.string.ConvOpen));
        item_C670.setItemDialogStr(str_C670);

        item_C671.setItemTitle(getStr(R.string.DoorUnlock));
        item_C671.setItemDialogStr(str_C671);

        item_C672.setItemTitle(getStr(R.string.AutoLock));
        item_C672.setItemDialogStr(str_C672);

        item_C673.setItemTitle(getStr(R.string.InductiveTrunk));
        item_C673.setItemDialogStr(str_C673);

        item_C674.setItemTitle(getStr(R.string.str_interior_monitoring));
        item_C674.setItemDialogStr(str_C674);

        item_C675.setItemTitle(getStr(R.string.str_automatic_close_rain));
        item_C675.setItemDialogStr(str_C675);

        item_C676.setItemTitle(getStr(R.string.str_automatic_locking));
        item_C676.setItemDialogStr(str_C676);

        item_C677.setItemTitle(getStr(R.string.electric_tailgate_function));
        item_C677.setItemDialogStr(str_C677);

        item_C678.setItemTitle(getStr(R.string.bnr_jp_no_keyin));
        item_C678.setItemDialogStr(str_C678);

        item_C680.setItemTitle(getStr(R.string.CurConsum));
        item_C680.setItemDialogStr(str_C680);

        item_C681.setItemTitle(getStr(R.string.AverConsum));
        item_C681.setItemDialogStr(str_C681);

        item_C682.setItemTitle(getStr(R.string.CovenienceConsum));
        item_C682.setItemDialogStr(str_C682);

        item_C683.setItemTitle(getStr(R.string.EcoTips));
        item_C683.setItemDialogStr(str_C683);

        item_C684.setItemTitle(getStr(R.string.TravelTime));
        item_C684.setItemDialogStr(str_C684);

        item_C685.setItemTitle(getStr(R.string.Distance));
        item_C685.setItemDialogStr(str_C685);

        item_C686.setItemTitle(getStr(R.string.AverSpeed));
        item_C686.setItemDialogStr(str_C686);

        item_C687.setItemTitle(getStr(R.string.DigSpeedDisPlay));
        item_C687.setItemDialogStr(str_C687);

        item_C688.setItemTitle(getStr(R.string.SpeedWarningDisplay));
        item_C688.setItemDialogStr(str_C688);

        item_C689.setItemTitle(getStr(R.string.OilTempeture));
        item_C689.setItemDialogStr(str_C689);

        item_C68A.setItemTitle(getStr(R.string.ResetSincetartdrivingData));
        item_C68A.setItemDialogStr(str_C68A);

        item_C68B.setItemTitle(getStr(R.string.ResetSinceLongtermdrivingdata));
        item_C68B.setItemDialogStr(str_C68B);

        item_C690.setItemTitle(getStr(R.string.UnitDistance));
        item_C690.setItemDialogStr(str_C690);

        item_C691.setItemTitle(getStr(R.string.UnitSpeed));
        item_C691.setItemDialogStr(str_C691);

        item_C692.setItemTitle(getStr(R.string.UnitTemp));
        item_C692.setItemDialogStr(str_C692);

        item_C693.setItemTitle(getStr(R.string.UnitVolm));
        item_C693.setItemDialogStr(str_C693);

        item_C694.setItemTitle(getStr(R.string.UnitConsum));
        item_C694.setItemDialogStr(str_C694);

        item_C695.setItemTitle(getStr(R.string.UnitPress));
        item_C695.setItemDialogStr(str_C695);

        item_C69B.setItemTitle(getStr(R.string.str_defog_windows));
        item_C69B.setItemDialogStr(str_C69B);

        item_C69C.setItemTitle(getStr(R.string.str_warm_my_feet));
        item_C69C.setItemDialogStr(str_C69C);

        item_C69D.setItemTitle(getStr(R.string.str_warm_my_hands));
        item_C69D.setItemDialogStr(str_C69D);

        item_C69E.setItemTitle(getStr(R.string.str_cool_my_feet));
        item_C69E.setItemDialogStr(str_C69E);

        item_C69F.setItemTitle(getStr(R.string.str_fresh_air));
        item_C69F.setItemDialogStr(str_C69F);

        item_C6AB.setItemTitle(getStr(R.string.CarReadarVol));
        item_C6AB.setItemDialogStr(str_C6AB);

        item_C6C0.setItemTitle(getStr(R.string.bnr_roof_light));
        item_C6C0.setItemDialogStr(str_C6C0);

        item_C6C1.setItemTitle(getStr(R.string.DriverAssistance));
        item_C6C1.setItemDialogStr(str_C6C1);

        item_C6C2.setItemTitle(getStr(R.string.InTheCarAndShunting));
        item_C6C2.setItemDialogStr(str_C6C2);

        item_C6C3.setItemTitle(getStr(R.string.AutomativeLighting));
        item_C6C3.setItemDialogStr(str_C6C3);

        item_C6C4.setItemTitle(getStr(R.string.MirrWipReversed));
        item_C6C4.setItemDialogStr(str_C6C4);

        item_C6C5.setItemTitle(getStr(R.string.DoorAndWindowSwitch));
        item_C6C5.setItemDialogStr(str_C6C5);

        item_C6C6.setItemTitle(getStr(R.string.MultifunctionalDisplay));
        item_C6C6.setItemDialogStr(str_C6C6);

        item_C6C7.setItemTitle(getStr(R.string.AllSetting));
        item_C6C7.setItemDialogStr(str_C6C7);

        item_C6C8.setItemTitle(getStr(R.string.daytime_driving_light));
        item_C6C8.setItemDialogStr(str_C6C8);

        item_C6C9.setItemTitle(getStr(R.string.str_acoustic_confirmation));
        item_C6C9.setItemDialogStr(str_C6C9);

        item_C6CA.setItemTitle(getStr(R.string.raise_vw_chiar_active));
        item_C6CA.setItemDialogStr(str_C6CA);

        item_C6B2.setItemTitle(getStr(R.string.AirSwitch));
        item_C6B2.setItemDialogStr(str_C6B2);

        item_C6B3.setItemTitle(getStr(R.string.air) + "SYNC");
        item_C6B3.setItemDialogStr(str_C6B3);

        item_C6B4.setItemTitle(getStr(R.string.str_air_mode_parallel));
        item_C6B4.setItemDialogStr(str_C6B4);

        item_C6B5.setItemTitle(getStr(R.string.str_air_mode_down));
        item_C6B5.setItemDialogStr(str_C6B5);

        item_C6B6.setItemTitle(getStr(R.string.str_air_mode_upward));
        item_C6B6.setItemDialogStr(str_C6B6);

        item_C6BC.setItemTitle(getStr(R.string.str_rear_seat_lock));
        item_C6BC.setItemDialogStr(str_C6BC);

        item_C6A0.setItemTitle(getStr(R.string.GolfLeftseatventilation));
        item_C6A0.setItemDialogStr(str_C6A0);

        item_C6A1.setItemTitle(getStr(R.string.GolfRightseatventilation));
        item_C6A1.setItemDialogStr(str_C6A1);

        item_C6A2.setItemTitle(getStr(R.string.str_rear_seat_switch));
        item_C6A2.setItemDialogStr(str_C6A2);

        item_C6A3.setItemTitle(getStr(R.string.str_rear_air_preset));
        item_C6A3.setItemDialogStr(str_C6A3);

        item_C6A4.setItemTitle(getStr(R.string.str_rear_air_horizontal_blowing));
        item_C6A4.setItemDialogStr(str_C6A4);

        item_C6A5.setItemTitle(getStr(R.string.str_rear_wind_down));
        item_C6A5.setItemDialogStr(str_C6A5);

        item_C6A6.setItemTitle(getStr(R.string.str_backseat_air_volume));
        item_C6A6.setItemDialogStr(str_C6A6);

        item_C6A7.setItemTitle(getStr(R.string.str_automatic_windscreen_heating));
        item_C6A7.setItemDialogStr(str_C6A7);

        item_C6A8.setItemTitle(getStr(R.string.str_seat_steering_heating));
        item_C6A8.setItemDialogStr(str_C6A8);

        item_C6A9.setItemTitle(getStr(R.string.Heatingsetting));
        item_C6A9.setItemDialogStr(str_C6A9);

        item_C6AA.setItemTitle(getStr(R.string.str_glass_heating));
        item_C6AA.setItemDialogStr(str_C6AA);

        item_C6AC.setItemTitle(getStr(R.string.GolfSteerwheelheating));
        item_C6AC.setItemDialogStr(str_C6AC);

        item_C6AD.setItemTitle(getStr(R.string.GolfLeftseatheating));
        item_C6AD.setItemDialogStr(str_C6AD);

        item_C6AE.setItemTitle(getStr(R.string.GolfRightseatheating));
        item_C6AE.setItemDialogStr(str_C6AE);

        item_C6AF.setItemTitle(getStr(R.string.str_purified_air_automatic));
        item_C6AF.setItemDialogStr(str_C6AF);

        item_C6B0.setItemTitle(getStr(R.string.str_air_recirculation));
        item_C6B0.setItemDialogStr(str_C6B0);

        item_C6B1.setItemTitle(getStr(R.string.AirAcProfile));
        item_C6B1.setItemDialogStr(str_C6B1);

        item_C6B7.setItemTitle(getStr(R.string.str_air_volume));
        item_C6B7.setItemDialogStr(str_C6B7);

        item_C6BB.setItemTitle(getStr(R.string.air_preset_setting));
        item_C6BB.setItemDialogStr(str_C6BB);

        item_C6BD.setItemTitle(getStr(R.string.str_automatic_supplementary));
        item_C6BD.setItemDialogStr(str_C6BD);

        item_C6BE.setItemTitle(getStr(R.string.air) + " AC");
        item_C6BE.setItemDialogStr(str_C6BE);

        item_C6BF.setItemTitle(getStr(R.string.str_air_circulation));
        item_C6BF.setItemDialogStr(str_C6BF);

        item_C6D0.setItemTitle("LeonFR" + getStr(R.string.GolfDriveMode));
        item_C6D0.setItemDialogStr(str_C6D0);

        item_C621.setItemTitle(getStr(R.string.SpeedWarningData));
        item_C621.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
        if (item_C691.getItemIndex() == 0) {
            item_C621.setShowValue("30");
        } else {
            item_C621.setShowValue("20");
        }

        item_C6B8.setItemTitle(getStr(R.string.str_driver_seat));
        item_C6B8.setItemDialogStr(str_C6B8);
        item_C6B9.setItemTitle(getStr(R.string.copilot));
        item_C6B9.setItemDialogStr(str_C6B9);
        item_C6BA.setItemTitle(getStr(R.string.back_seat));
        item_C6BA.setItemDialogStr(str_C6BA);

        settingList.clear();
        settingList = addToSettingItem(settingList, item_C600);
        settingList = addToSettingItem(settingList, item_C610);
        settingList = addToSettingItem(settingList, item_C6AB);
        settingList = addToSettingItem(settingList, item_C6C0);
        settingList = addToSettingItem(settingList, item_C6C1);
        settingList = addToSettingItem(settingList, item_C6C2);
        settingList = addToSettingItem(settingList, item_C6C3);
        settingList = addToSettingItem(settingList, item_C6C4);
        settingList = addToSettingItem(settingList, item_C6C5);
        settingList = addToSettingItem(settingList, item_C6C6);
        settingList = addToSettingItem(settingList, item_C6C7);
        settingList = addToSettingItem(settingList, item_C64A);
        settingList = addToSettingItem(settingList, item_C64B);
        settingList = addToSettingItem(settingList, item_C6D0);

        settingListTmps.clear();
        settingListTmps = addToSettingItem(settingListTmps, item_C620);
        settingListTmps = addToSettingItem(settingListTmps, item_C621);
        settingListTmps = addToSettingItem(settingListTmps, item_C622);
        settingListTmps = addToSettingItem(settingListTmps, item_C623);
        settingListTmps = addToSettingItem(settingListTmps, item_C630);
        settingListTmps = addToSettingItem(settingListTmps, item_C631);
        settingListTmps = addToSettingItem(settingListTmps, item_C632);
        settingListTmps = addToSettingItem(settingListTmps, item_C633);
        settingListTmps = addToSettingItem(settingListTmps, item_C634);
        settingListTmps = addToSettingItem(settingListTmps, item_C635);
        settingListTmps = addToSettingItem(settingListTmps, item_C636);
        settingListTmps = addToSettingItem(settingListTmps, item_C637);
        settingListTmps = addToSettingItem(settingListTmps, item_C638);
        settingListTmps = addToSettingItem(settingListTmps, item_C639);
        settingListTmps = addToSettingItem(settingListTmps, item_C63A);
        settingListTmps = addToSettingItem(settingListTmps, item_C63B);

        settingListShunt.clear();
        settingListShunt = addToSettingItem(settingListShunt, item_C640);
        settingListShunt = addToSettingItem(settingListShunt, item_C641);
        settingListShunt = addToSettingItem(settingListShunt, item_C642);
        settingListShunt = addToSettingItem(settingListShunt, item_C643);
        settingListShunt = addToSettingItem(settingListShunt, item_C644);
        settingListShunt = addToSettingItem(settingListShunt, item_C645);
        settingListShunt = addToSettingItem(settingListShunt, item_C646);
        settingListShunt = addToSettingItem(settingListShunt, item_C64A);
        settingListShunt = addToSettingItem(settingListShunt, item_C64B);

        settingListLight.clear();
        settingListLight = addToSettingItem(settingListLight, item_C650);
        settingListLight = addToSettingItem(settingListLight, item_C651);
        settingListLight = addToSettingItem(settingListLight, item_C652);
        settingListLight = addToSettingItem(settingListLight, item_C653);
        settingListLight = addToSettingItem(settingListLight, item_C654);
        settingListLight = addToSettingItem(settingListLight, item_C655);
        settingListLight = addToSettingItem(settingListLight, item_C656);
        settingListLight = addToSettingItem(settingListLight, item_C657);
        settingListLight = addToSettingItem(settingListLight, item_C658);
        settingListLight = addToSettingItem(settingListLight, item_C659);
        settingListLight = addToSettingItem(settingListLight, item_C65A);
        settingListLight = addToSettingItem(settingListLight, item_C65B);
        settingListLight = addToSettingItem(settingListLight, item_C65C);
        settingListLight = addToSettingItem(settingListLight, item_C65D);
        settingListLight = addToSettingItem(settingListLight, item_C65E);
        settingListLight = addToSettingItem(settingListLight, item_C65F);
        settingListLight = addToSettingItem(settingListLight, item_C6C8);

        settingListMirror.clear();
        settingListMirror = addToSettingItem(settingListMirror, item_C660);
        settingListMirror = addToSettingItem(settingListMirror, item_C661);
        settingListMirror = addToSettingItem(settingListMirror, item_C662);
        settingListMirror = addToSettingItem(settingListMirror, item_C663);
        settingListMirror = addToSettingItem(settingListMirror, item_C664);

        settingListDoor.clear();
        settingListDoor = addToSettingItem(settingListDoor, item_C670);
        settingListDoor = addToSettingItem(settingListDoor, item_C671);
        settingListDoor = addToSettingItem(settingListDoor, item_C672);
        settingListDoor = addToSettingItem(settingListDoor, item_C673);
        settingListDoor = addToSettingItem(settingListDoor, item_C674);
        settingListDoor = addToSettingItem(settingListDoor, item_C675);
        settingListDoor = addToSettingItem(settingListDoor, item_C676);
        settingListDoor = addToSettingItem(settingListDoor, item_C677);
        settingListDoor = addToSettingItem(settingListDoor, item_C6C9);

        settingListDisplay.clear();
        settingListDisplay = addToSettingItem(settingListDisplay, item_C680);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C681);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C682);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C683);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C684);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C685);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C686);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C687);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C688);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C689);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C68A);
        settingListDisplay = addToSettingItem(settingListDisplay, item_C68B);

        settingListUnit.clear();
        settingListUnit = addToSettingItem(settingListUnit, item_C690);
        settingListUnit = addToSettingItem(settingListUnit, item_C691);
        settingListUnit = addToSettingItem(settingListUnit, item_C692);
        settingListUnit = addToSettingItem(settingListUnit, item_C693);
        settingListUnit = addToSettingItem(settingListUnit, item_C694);
        settingListUnit = addToSettingItem(settingListUnit, item_C695);

        settingListAir.clear();
        settingListAir = addToSettingItem(settingListAir, item_C6A0);
        settingListAir = addToSettingItem(settingListAir, item_C6A1);
        settingListAir = addToSettingItem(settingListAir, item_C6A2);
        settingListAir = addToSettingItem(settingListAir, item_C6A3);
        settingListAir = addToSettingItem(settingListAir, item_C6A4);
        settingListAir = addToSettingItem(settingListAir, item_C6A5);
        settingListAir = addToSettingItem(settingListAir, item_C6A6);
        settingListAir = addToSettingItem(settingListAir, item_C6A7);
        settingListAir = addToSettingItem(settingListAir, item_C6A8);
        settingListAir = addToSettingItem(settingListAir, item_C6A9);
        settingListAir = addToSettingItem(settingListAir, item_C6AA);
        settingListAir = addToSettingItem(settingListAir, item_C6AC);
        settingListAir = addToSettingItem(settingListAir, item_C6AD);
        settingListAir = addToSettingItem(settingListAir, item_C6AE);
        settingListAir = addToSettingItem(settingListAir, item_C6AF);
        settingListAir = addToSettingItem(settingListAir, item_C6B0);
        settingListAir = addToSettingItem(settingListAir, item_C6B1);
        settingListAir = addToSettingItem(settingListAir, item_C6B2);
        settingListAir = addToSettingItem(settingListAir, item_C6B3);
        settingListAir = addToSettingItem(settingListAir, item_C6B4);
        settingListAir = addToSettingItem(settingListAir, item_C6B5);
        settingListAir = addToSettingItem(settingListAir, item_C6B6);
        settingListAir = addToSettingItem(settingListAir, item_C6B7);
        settingListAir = addToSettingItem(settingListAir, item_C6B8);
        settingListAir = addToSettingItem(settingListAir, item_C6B9);
        settingListAir = addToSettingItem(settingListAir, item_C6BA);
        settingListAir = addToSettingItem(settingListAir, item_C6BB);
        settingListAir = addToSettingItem(settingListAir, item_C6BC);
        settingListAir = addToSettingItem(settingListAir, item_C6BD);
        settingListAir = addToSettingItem(settingListAir, item_C6BE);
        settingListAir = addToSettingItem(settingListAir, item_C6BF);

        menuSetting.setMenuTitle(getStr(R.string.VehicleStatusSndSettings));
        menuSetting.setSettingItem(settingList);
        menuSettingTmps.setMenuTitle(getStr(R.string.TiresAndAuxiliaryDriving));
        menuSettingTmps.setSettingItem(settingListTmps);
        menuSettingShunt.setMenuTitle(getStr(R.string.parkandmanoeuvring));
        menuSettingShunt.setSettingItem(settingListShunt);
        menuSettingLight.setMenuTitle(getStr(R.string.AutomativeLighting));
        menuSettingLight.setSettingItem(settingListLight);
        menuSettingMirror.setMenuTitle(getStr(R.string.str_mirrors_wipers));
        menuSettingMirror.setSettingItem(settingListMirror);
        menuSettingDoor.setMenuTitle(getStr(R.string.str_opening_closing));
        menuSettingDoor.setSettingItem(settingListDoor);
        menuSettingDisplay.setMenuTitle(getStr(R.string.str_multifunction_display));
        menuSettingDisplay.setSettingItem(settingListDisplay);
        menuSettingUnit.setMenuTitle(getStr(R.string.str_unit_settings));
        menuSettingUnit.setSettingItem(settingListUnit);
        menuSettingAir.setMenuTitle(getStr(R.string.air));
        menuSettingAir.setSettingItem(settingListAir);

        allMenu = addToMenu(allMenu, menuSetting);
        allMenu = addToMenu(allMenu, menuSettingTmps);
        allMenu = addToMenu(allMenu, menuSettingShunt);
        allMenu = addToMenu(allMenu, menuSettingLight);
        allMenu = addToMenu(allMenu, menuSettingMirror);
        allMenu = addToMenu(allMenu, menuSettingDoor);
        allMenu = addToMenu(allMenu, menuSettingDisplay);
        allMenu = addToMenu(allMenu, menuSettingUnit);
        allMenu = addToMenu(allMenu, menuSettingAir);
    }

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        // 请求数据
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x30, 0xFF);
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x40, 0xFF);
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x41, 0xFF);
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x50, 0xFF);
        SendData(CanDataBaseDecorder.canBusSomeDataRequest, 0x63, 0xFF);
    }

    private byte[] airArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {

        // // TODO Auto-generated method stub
        Log.i(TAG, pData[0] + " " + pData[1] + " " + pData[2] + " " + pData[3]);

        switch (pData[0]) {
            case 0x14:
                if (pData[3] != 0) {
                    handleCanIlluminPWM((pData[3] & 0xFF) * 100 / 255);
                }
                break;
            case 0x20:
                if (pData[3] == 0x01) {
                    handleSWCPress(pData[2] & 0xFF);
                } else if (pData[3] == 0x02) {// 连续按键有效
                    handleSWCContinuePress();
                } else {// 释放按键
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x41:
                readSettingEnable(pData, size);
                break;
            case 0x2F:
                switch (pData[2] & 0xFF) {
                    case 0x01:
                        PerformSWCKey(K_PREV);
                        break;
                    case 0x02:
                        PerformSWCKey(K_NEXT);
                        break;
                    case 0x03:

                        break;
                    case 0x04:

                        break;
                    case 0x11:
                        PerformSWCKey(K_BT);
                        break;
                    case 0x12:
                        PerformSWCKey(K_HANGDOWN);
                        break;
                    default:
                        break;
                }
                break;
            case 0x21: // //
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                break;
            case 0x22: // //
                ReadRearRadarInfo(pData, size);
                break;
            case 0x23: // //
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
            case 0x25: // //
                ReadRadarDataInfo(pData, size);
                break;
            case 0x27:// //
                ReadTempInfo(pData, size);
                NotifyUI(mCanbusData, 0x09);
                break;
            case 0x29:
                ReadAngleInfo(pData, size);
                break;
            case 0x30:// //
                ReadVersionInfo(pData, size);
                NotifyUI(mCanbusData, CanBaseData.CanVersionType);
                break;
            case 0x32:
                ReadRadarLeftSideInfo(pData, size);
                break;
            case 0x33:
                ReadRadarRightSideInfo(pData, size);
                break;
            case 0x40:
                ReadCarBodyInfo(pData, size);
                break;
            case 0x50:
                ReadCarDrivingInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
                NotifyUI(mCanbusData, 0x0c);
                break;
            case 0x60: // //
                mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
                ReadTipInfo(pData, size);
                NotifyUI(mCanbusData, 0x0d);
                break;
            case 0x61:
                ReadReportInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
                NotifyUI(mCanbusData, 0x0e);
                break;
            case 0x62: // //
                ReadConunmInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
                NotifyUI(mCanbusData, 0x0f);
                break;
            case 0x63:// //
                ReadCarServiceInfo(pData, size);
                mCanbusData.setRefreshType(CanBaseData.CanSetUIType2);
                NotifyUI(mCanbusData, pData[2]);
                break;
            case 0x65:
            case 0x66:
                readTmpsInfo(pData, size);
                break;
            default:
                break;
        }

        return false;
    }

    private void ReadCarServiceInfo(byte[] pData, int size) {
        switch (pData[2]) {
            case 0x00: {

                String isoString = null;
                try {
                    isoString = new String(pData, "ISO-8859-1");
                } catch (UnsupportedEncodingException e) {
                    // // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                mCanbusData.m_CarNoInfo = isoString;

            }
            break;
            case 0x10: {

                if (mCanbusData.m_VolInspecTionDaysUnit != (byte) Util.getData(
                        pData[3], 0, 3)
                        || mCanbusData.m_VolInspecTionDays != CalConvConsumer(
                        pData[4], pData[5])) {
                    mCanbusData.m_VolInspecTionDaysUnit = (byte) Util.getData(
                            pData[3], 0, 3);
                    mCanbusData.m_VolInspecTionDays = CalConvConsumer(pData[4],
                            pData[5]);
                }

            }
            break;
            case 0x11: {

                if (mCanbusData.m_VolInspecTionDisUnit != (byte) Util.getData(
                        pData[3], 0, 3)
                        || mCanbusData.m_VolDisUnit != (byte) Util.getData(
                        pData[3], 4, 7)
                        || mCanbusData.m_VolInspecDistance != CalConvService(
                        pData[4], pData[5])) {

                    mCanbusData.m_VolInspecTionDisUnit = (byte) Util.getData(
                            pData[3], 0, 3);
                    mCanbusData.m_VolDisUnit = (byte) Util.getData(pData[3], 4, 7);
                    mCanbusData.m_VolInspecDistance = CalConvService(pData[4],
                            pData[5]);
                }

            }
            break;
            case 0x20: {

                if (mCanbusData.m_ChangeSerDayUnit != (byte) Util.getData(pData[3],
                        0, 3)
                        || mCanbusData.m_ChangeSerDay != CalConvConsumer(pData[4],
                        pData[5])) {
                    mCanbusData.m_ChangeSerDayUnit = (byte) Util.getData(pData[3],
                            0, 3);
                    mCanbusData.m_ChangeSerDay = CalConvConsumer(pData[4], pData[5]);
                }

            }
            break;
            case 0x21: {

                if (mCanbusData.m_ChangeSerDisUnit != (byte) Util.getData(pData[3],
                        0, 3)
                        || mCanbusData.m_ChangeDisUnit != (byte) Util.getData(
                        pData[3], 4, 7)
                        || mCanbusData.m_ChangeSerDis != CalConvService(pData[4],
                        pData[5])) {

                    mCanbusData.m_ChangeSerDisUnit = (byte) Util.getData(pData[3],
                            0, 3);
                    mCanbusData.m_ChangeDisUnit = (byte) Util.getData(pData[3], 4,
                            7);
                    mCanbusData.m_ChangeSerDis = CalConvService(pData[4], pData[5]);
                }

            }
            break;
            default:
                break;
        }

    }


    private void readSettingEnable(byte[] pData, int size) {
        switch (pData[2] & 0xff) {
            case 0x10:
                item_C610.setVisible(Util.getData(pData[3], 0) == 1);
                break;
            case 0x20:
                item_C622.setVisible(Util.getData(pData[3], 0) == 1);
                item_C620.setVisible(Util.getData(pData[3], 1) == 1);
                break;
            case 0x30:
                item_C630.setVisible(Util.getData(pData[3], 0) == 1);
                item_C631.setVisible(Util.getData(pData[3], 1) == 1);
                item_C636.setVisible(Util.getData(pData[3], 2) == 1);
                break;
            case 0x31:
                item_C632.setVisible(Util.getData(pData[3], 0) == 1);
                item_C633.setVisible(Util.getData(pData[3], 1) == 1);
                item_C634.setVisible(Util.getData(pData[3], 2) == 1);
                item_C635.setVisible(Util.getData(pData[3], 3) == 1);
                item_C637.setVisible(Util.getData(pData[3], 4) == 1);
                item_C638.setVisible(Util.getData(pData[3], 5) == 1);
                break;
            case 0x40:
                item_C640.setVisible(Util.getData(pData[3], 0) == 1);
                item_C641.setVisible(Util.getData(pData[3], 1) == 1);
                item_C642.setVisible(Util.getData(pData[3], 2) == 1);
                item_C643.setVisible(Util.getData(pData[3], 3) == 1);
                item_C644.setVisible(Util.getData(pData[3], 4) == 1);
                break;
            case 0x50:
                item_C650.setVisible(Util.getData(pData[3], 0) == 1);
                item_C651.setVisible(Util.getData(pData[3], 1) == 1);
                item_C652.setVisible(Util.getData(pData[3], 2) == 1);
                item_C653.setVisible(Util.getData(pData[3], 3) == 1);
                item_C654.setVisible(Util.getData(pData[3], 4) == 1);
                item_C655.setVisible(Util.getData(pData[3], 5) == 1);
                item_C65A.setVisible(Util.getData(pData[3], 6) == 1);
                break;
            case 0x51:
                item_C656.setVisible(Util.getData(pData[3], 0) == 1);
                item_C657.setVisible(Util.getData(pData[3], 1) == 1);
                item_C658.setVisible(Util.getData(pData[3], 2) == 1);
                break;
            case 0x60:
                item_C660.setVisible(Util.getData(pData[3], 0) == 1);
                item_C661.setVisible(Util.getData(pData[3], 1) == 1);
                item_C662.setVisible(Util.getData(pData[3], 2) == 1);
                item_C663.setVisible(Util.getData(pData[3], 3) == 1);
                item_C664.setVisible(Util.getData(pData[3], 4) == 1);
                break;
            case 0x70:
                item_C670.setVisible(Util.getData(pData[3], 0) == 1);
                item_C671.setVisible(Util.getData(pData[3], 1) == 1);
                item_C672.setVisible(Util.getData(pData[3], 2) == 1);
                break;
            case 0x80:
                item_C680.setVisible(Util.getData(pData[3], 0) == 1);
                item_C681.setVisible(Util.getData(pData[3], 1) == 1);
                item_C682.setVisible(Util.getData(pData[3], 2) == 1);
                item_C683.setVisible(Util.getData(pData[3], 3) == 1);
                item_C684.setVisible(Util.getData(pData[3], 4) == 1);
                item_C685.setVisible(Util.getData(pData[3], 5) == 1);
                item_C686.setVisible(Util.getData(pData[3], 6) == 1);
                item_C687.setVisible(Util.getData(pData[3], 7) == 1);
                break;
            case 0x90:
                item_C690.setVisible(Util.getData(pData[3], 0) == 1);
                item_C691.setVisible(Util.getData(pData[3], 1) == 1);
                item_C692.setVisible(Util.getData(pData[3], 2) == 1);
                item_C693.setVisible(Util.getData(pData[3], 3) == 1);
                item_C694.setVisible(Util.getData(pData[3], 4) == 1);
                item_C695.setVisible(Util.getData(pData[3], 5) == 1);
                break;
            case 0xB0:
                item_C6CA.setVisible(Util.getData(pData[3], 0) == 1);
                break;
        }
        initSetting();
    }

    private void ReadCarDrivingInfo(byte[] pData, int size) {

        switch (pData[2]) {
            case 0x10: {

                if (mCanbusData.m_RangeUint != (byte) Util.getData(pData[3], 0, 0)
                        || mCanbusData.m_RangeXuHang != Util.MakeWord(pData[4],
                        pData[5])) {
                    mCanbusData.m_RangeUint = (byte) Util.getData(pData[3], 0, 0);
                    mCanbusData.m_RangeXuHang = Util.MakeWord(pData[4], pData[5]);

                }
            }
            break;
            case 0x20: {

                if (mCanbusData.m_DistanceStartUint != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_DistanceStart != CALDRIVINGDistance(
                        pData[4], pData[5], pData[6], pData[7])) {
                    mCanbusData.m_DistanceStartUint = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_DistanceStart = CALDRIVINGDistance(pData[4],
                            pData[5], pData[6], pData[7]);
                    if (AdjustNums(mCanbusData.m_DistanceStart) == 7) {
                        mCanbusData.m_DistanceStart /= 10;
                    } else if (AdjustNums(mCanbusData.m_DistanceStart) == 8) {
                        mCanbusData.m_DistanceStart /= 100;
                    } else if (AdjustNums(mCanbusData.m_DistanceStart) == 9) {
                        mCanbusData.m_DistanceStart /= 1000;
                    } else if (AdjustNums(mCanbusData.m_DistanceStart) == 10) {
                        mCanbusData.m_DistanceStart /= 10000;
                    }

                }

            }
            break;
            case 0x21: {

                if (mCanbusData.m_DistanceRefuelUnit != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_DistanceRefuel != CALDRIVINGDistance(
                        pData[4], pData[5], pData[6], pData[7])) {
                    mCanbusData.m_DistanceRefuelUnit = (byte) Util.getData(
                            pData[3], 0, 0);
                    mCanbusData.m_DistanceRefuel = CALDRIVINGDistance(pData[4],
                            pData[5], pData[6], pData[7]);
                    if (AdjustNums(mCanbusData.m_DistanceRefuel) == 7) {
                        mCanbusData.m_DistanceRefuel /= 10;
                    } else if (AdjustNums(mCanbusData.m_DistanceRefuel) == 8) {
                        mCanbusData.m_DistanceRefuel /= 100;
                    } else if (AdjustNums(mCanbusData.m_DistanceRefuel) == 9) {
                        mCanbusData.m_DistanceRefuel /= 1000;
                    } else if (AdjustNums(mCanbusData.m_DistanceRefuel) == 10) {
                        mCanbusData.m_DistanceRefuel /= 10000;
                    }

                }

            }
            break;
            case 0x22: {

                if (mCanbusData.m_DistanceLongTermUnit != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_DistanceLongTerm != CALDRIVINGDistance(
                        pData[4], pData[5], pData[6], pData[7])) {
                    mCanbusData.m_DistanceLongTermUnit = (byte) Util.getData(
                            pData[3], 0, 0);
                    mCanbusData.m_DistanceLongTerm = CALDRIVINGDistance(pData[4],
                            pData[5], pData[6], pData[7]);
                    if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 7) {
                        mCanbusData.m_DistanceLongTerm /= 10;
                    } else if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 8) {
                        mCanbusData.m_DistanceLongTerm /= 100;
                    } else if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 9) {
                        mCanbusData.m_DistanceLongTerm /= 1000;
                    } else if (AdjustNums(mCanbusData.m_DistanceLongTerm) == 10) {
                        mCanbusData.m_DistanceLongTerm /= 10000;
                    }

                }

            }
            break;
            case 0x30: {

                if (mCanbusData.m_AvgConsumStartUnit != (byte) Util.getData(
                        pData[3], 0, 1)
                        || mCanbusData.m_AvgConsumStart != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgConsumStartUnit = (byte) Util.getData(
                            pData[3], 0, 1);
                    mCanbusData.m_AvgConsumStart = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);

                }

            }
            break;
            case 0x31: {

                if (mCanbusData.m_AvgConsumRefulUnit != (byte) Util.getData(
                        pData[3], 0, 1)
                        || mCanbusData.m_AvgConsumReful != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgConsumRefulUnit = (byte) Util.getData(
                            pData[3], 0, 1);
                    mCanbusData.m_AvgConsumReful = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);

                }

            }
            break;
            case 0x32: {

                if (mCanbusData.m_AvgConsumLongUnit != (byte) Util.getData(
                        pData[3], 0, 1)
                        || mCanbusData.m_AvgConsumLong != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgConsumLongUnit = (byte) Util.getData(pData[3],
                            0, 1);
                    mCanbusData.m_AvgConsumLong = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);

                }

            }
            break;
            case 0x40: {

                if (mCanbusData.m_AvgSpeedStartUnit != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_AvgSpeedStart != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgSpeedStartUnit = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_AvgSpeedStart = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);

                }
            }
            break;
            case 0x41: {

                if (mCanbusData.m_AvgSpeedRefulUnit != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_AvgSpeedReful != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgSpeedRefulUnit = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_AvgSpeedReful = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);
                }

            }
            break;
            case 0x42: {

                if (mCanbusData.m_AvgSpeedLongUnit != (byte) Util.getData(pData[3],
                        0, 0)
                        || mCanbusData.m_AvgSpeedLong != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_AvgSpeedLongUnit = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_AvgSpeedLong = CalDrivingSpeedAndConsum(pData[4],
                            pData[5]);
                }

            }
            break;
            case 0x50: {

                if (mCanbusData.m_TravelTimeStart != CalDrivingTimes(pData[3],
                        pData[4], pData[5])) {
                    mCanbusData.m_TravelTimeStart = CalDrivingTimes(pData[3],
                            pData[4], pData[5]);

                }
            }
            break;
            case 0x51: {

                if (mCanbusData.m_TravelTimeReful != CalDrivingTimes(pData[3],
                        pData[4], pData[5])) {
                    mCanbusData.m_TravelTimeReful = CalDrivingTimes(pData[3],
                            pData[4], pData[5]);

                }
            }
            break;
            case 0x52: {

                if (mCanbusData.m_TravelTimeLong != CalDrivingTimes(pData[3],
                        pData[4], pData[5])) {
                    mCanbusData.m_TravelTimeLong = CalDrivingTimes(pData[3],
                            pData[4], pData[5]);

                }
            }
            break;
            case 0x60: {

                if (mCanbusData.m_ConvConsumerUnit != (byte) Util.getData(pData[3],
                        0, 0)
                        || mCanbusData.m_ConvConsumer != CalConvConsumer(pData[4],
                        pData[5])) {
                    mCanbusData.m_ConvConsumerUnit = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_ConvConsumer = CalConvConsumer(pData[4], pData[5]);

                }
            }
            break;
            case 0x61: {

                if (mCanbusData.m_InstantConsumUnit != (byte) Util.getData(
                        pData[3], 0, 0)
                        || mCanbusData.m_InstantConsum != CalDrivingSpeedAndConsum(
                        pData[4], pData[5])) {
                    mCanbusData.m_InstantConsumUnit = (byte) Util.getData(pData[3],
                            0, 0);
                    mCanbusData.m_InstantConsum = CalDrivingSpeedAndConsum(
                            pData[4], pData[5]);
                }
            }
            break;
            default:
                break;
        }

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
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        if (msg.what == 0x01) {
            mHandler.removeMessages(0x01);
            sendCallStatus();
        }
    }

    @Override
    public void handleSWCPress(int keycode) {
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = 0;
        mHandler.removeMessages(SWC_LONG_PRESS);

        switch (keycode) {
            case 0x01:// 音量长按500MS
                mCurrentSWCKeyCode = K_VOLUME_INC;
                PerformSWCKey(K_VOLUME_INC);
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x02:
                mCurrentSWCKeyCode = K_VOLUME_DEC;
                PerformSWCKey(K_VOLUME_DEC);
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 500);
                break;
            case 0x03:
                mCurrentSWCKeyCode = K_NEXT;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
                mCurrentSWCKeyCode = K_PREV;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05:
                mCurrentSWCKeyCode = K_BT;
                break;
            case 0x06:
                mCurrentSWCKeyCode = K_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = K_SOURCE;
                break;
            case 0x08:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = K_BT;
                } else {
                    mCurrentSWCKeyCode = K_HANGDOWN;
                }
                break;
            case 0x09:
                mCurrentSWCKeyCode = K_HANGDOWN;
                break;
            case 0x15:
                mCurrentSWCKeyCode = K_BACK;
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
            return;
        }

        if (keycode != 0x00 && keycode != K_POWER// Power只处理长按
                && keycode != K_VOLUME_INC// Vol只处理按下和长按
                && keycode != K_VOLUME_DEC) {
            PerformSWCKey(keycode);
        }
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub
        return GolfMenuItemData;
    }

    private void ReadDriveMode(byte[] pData, int size) {
        mCanbusData.m_bComfortMode = (byte) Util.getData(pData[2], 7, 7);
        mCanbusData.m_bNormalMode = (byte) Util.getData(pData[2], 6, 6);
        mCanbusData.m_bSportMode = (byte) Util.getData(pData[2], 5, 5);
        mCanbusData.m_bEcoMode = (byte) Util.getData(pData[2], 4, 4);
        mCanbusData.m_bIndivdualMode = (byte) Util.getData(pData[2], 3, 3);
        mCanbusData.m_bSnowfieldMode = (byte) Util.getData(pData[2], 2, 2);
        mCanbusData.m_bCrossCountryMode = (byte) Util.getData(pData[2], 1, 1);
        mCanbusData.m_bCrossCountryPersonalization = (byte) Util.getData(
                pData[2], 0, 0);
        mCanbusData.m_bDriveMode = pData[2];

        mCanbusData.m_bDCCSet = (byte) Util.getData(pData[3], 6, 7);
        mCanbusData.m_bDynamicHeadlightSet = (byte) Util
                .getData(pData[3], 4, 5);
        mCanbusData.m_bDrivingDeviceSet = (byte) Util.getData(pData[3], 2, 3);
        mCanbusData.m_bACCAdaptiveCruiseSet = (byte) Util.getData(pData[3], 0,
                1);

        mCanbusData.m_bAirSet = (byte) Util.getData(pData[4], 7, 7);
        mCanbusData.m_bSteeringSet = (byte) Util.getData(pData[4], 6, 6);
        mCanbusData.m_bFourWheelDriveSet = (byte) Util.getData(pData[4], 5, 5);
        mCanbusData.m_bDownhillAssistSysSet = (byte) Util.getData(pData[4], 4,
                4);
        mCanbusData.m_bRampAssistSet = (byte) Util.getData(pData[4], 3, 3);
        mCanbusData.m_bParkingAssistSet = (byte) Util.getData(pData[4], 2, 2);
    }

    private void ReadSportInfo(byte[] pData, int size) {

        mCanbusData.m_bOFFROADKey = (byte) Util.getData(pData[4], 7, 7);
        mCanbusData.m_bOFFROADIcon = (byte) Util.getData(pData[4], 6, 6);
        mCanbusData.m_nAltitude = (int) (Util.get1byteToShort(pData[5]) * 256 + Util
                .get1byteToShort(pData[6]));
    }

    private void ReadRearCameraInfo(byte[] pData, int size) {
        mRadarVedioView.mHaveOrginalCarCamera = Util.getData(pData[2], 7, 7);//
        mCanbusData.mViewMode = Util.getData(pData[2], 0, 3);
        mCanbusData.mBrightness = pData[3];//
        mRadarVedioView.mBrightness = pData[3];
        mCanbusData.mChroma = pData[4];//
        mRadarVedioView.mChroma = pData[4];//
        mCanbusData.mContrastRatio = pData[5];//
        mRadarVedioView.mContrastRatio = pData[5];//

    }

    private void ReadRadarLeftSideInfo(byte[] pData, int size) {
        if (Util.getData(pData[6], 4, 7) == 0) {
            mRadarVedioView.mFrontLeftWide = 8;
            mRadarView.mFrontLeftWide = 8;
        } else {
            mRadarVedioView.mFrontLeftWide = GetRadarLevel(Util
                    .byteToInt(pData[2]));
            mRadarView.mFrontLeftWide = GetRadarLevel(Util.byteToInt(pData[2]));
        }

        if (Util.getData(pData[7], 0, 3) == 0) {
            mRadarVedioView.mRearLeftWide = 8;
            mRadarView.mRearLeftWide = 8;
        } else {
            mRadarVedioView.mRearLeftWide = GetRadarLevel(Util
                    .byteToInt(pData[5]));
            mRadarView.mRearLeftWide = GetRadarLevel(Util.byteToInt(pData[5]));
        }
        if (mbackCarStatus == START) {

            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadRadarRightSideInfo(byte[] pData, int size) {
        if (Util.getData(pData[6], 4, 7) == 0) {
            mRadarVedioView.mFrontRightWide = 8;
            mRadarView.mFrontRightWide = 8;
        } else {
            mRadarVedioView.mFrontRightWide = GetRadarLevel(Util
                    .byteToInt(pData[2]));
            mRadarView.mFrontRightWide = GetRadarLevel(Util.byteToInt(pData[2]));
        }

        if (Util.getData(pData[7], 0, 3) == 0) {
            mRadarVedioView.mRearRightWide = 8;
            mRadarView.mRearRightWide = 8;
        } else {
            mRadarVedioView.mRearRightWide = GetRadarLevel(Util
                    .byteToInt(pData[5]));
            mRadarView.mRearRightWide = GetRadarLevel(Util.byteToInt(pData[5]));
        }
        if (mbackCarStatus == START) {

            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
    }

    private void ReadRadarDataInfo(byte[] pData, int size) {
        if (mCanbusData.m_CarReadarVol != Util.getData(pData[2], 0, 0)) {
            mCanbusData.m_CarReadarVol = (byte) Util.getData(pData[2], 0, 0);
            mRadarVedioView.mRadarMute = (byte) Util.getData(pData[2], 0, 0);
            mRadarVedioView.RefreshUpdata();
            mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
            NotifyUI(mCanbusData, Util.get1byteToShort(0xff));
        }
        boolean ischang = false;
        if (mRadarView.mRadarPark != Util.getData(pData[2], 1)) {
            mRadarView.mRadarPark = Util.getData(pData[2], 1);
            mRadarView.isManualClosed = false;
            ischang = true;

        }

        if (ischang && mRadarView.mRadarPark == 1) {

        }

        if (mbackCarStatus == STOP) {
            if (mRadarView.mRadarPark == 1
                    && mRadarView.isManualClosed == false) {
                if (mRadarView.getShow() == false) {
                    mRadarView.RefreshWithoutTimeoutEx();
                }

            } else {
                // mRadarView.isExitCloseBtn = false;
                if (mRadarView.getShow() == true) {
                    mRadarView.HideMsg();
                }

            }
        } else {
            mRadarView.isManualClosed = false;
            if (mRadarView.mRadarPark == 0) {
                if (mRadarView.getShow() == true) {
                    mRadarView.HideMsg();
                }
            } else {
                mRadarView.RefreshWithoutTimeoutEx();
            }

        }

    }

    private void ReadAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 1;
        {
            short tmpdata = (short) ((pData[2] & 0xFF) + ((pData[3] & 0xFF) << 8));
            if (tmpdata > 0) {
                direction = -1;
                eps = tmpdata / 360;
            } else {
                direction = 1;
                eps = -(tmpdata / 360);
            }
            if (eps > 54) {
                eps = 54;
            }
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    private void ReadCarBodyInfo(byte[] pData, int size) {

        switch (pData[2]) {
            case 0x00:
                if ((pData[3] & 0xff) >= 0 && (pData[3] & 0xff) <= 0x0B) {
                    item_C600.setItemIndex(pData[3] & 0xff);
                } else if ((pData[3] & 0xff) == 0x0D) {
                    item_C600.setItemIndex(12);
                } else if ((pData[3] & 0xff) >= 0x10 && (pData[3] & 0xff) <= 0x12) {
                    item_C600.setItemIndex((pData[3] & 0xff) - 3);
                } else if ((pData[3] & 0xff) >= 0x16 && (pData[3] & 0xff) <= 0x17) {
                    item_C600.setItemIndex((pData[3] & 0xff) - 6);
                } else {
                    item_C600.setItemIndex((pData[3] & 0xff) - 11);
                }
                break;
            case 0x10:
                item_C610.setItemIndex(Util.getData(pData[3], 0, 1));
                item_C611.setItemIndex(Util.getData(pData[3], 2));
                break;
            case 0x20:
                item_C620.setItemIndex(Util.getData(pData[3], 0));
                item_C691.setItemIndex(Util.getData(pData[3], 1));

                item_C623.setItemIndex(pData[5] & 0xff);
                break;
            case 0x30:
                item_C630.setItemIndex(Util.getData(pData[3], 0));
                item_C631.setItemIndex(Util.getData(pData[3], 1));
                item_C639.setItemIndex(Util.getData(pData[3], 2));
                item_C63A.setItemIndex(Util.getData(pData[3], 3));
                item_C63B.setItemIndex(Util.getData(pData[3], 4, 7));
                item_C636.setItemIndex(Util.getData(pData[4], 0));
                break;
            case 0x31:
                item_C632.setItemIndex(Util.getData(pData[3], 0));
                item_C633.setItemIndex(Util.getData(pData[3], 1));
                item_C634.setItemIndex(Util.getData(pData[3], 2));
                item_C635.setItemIndex(Util.getData(pData[3], 3));
                item_C637.setItemIndex(Util.getData(pData[4], 0, 3));
                item_C638.setItemIndex(Util.getData(pData[4], 4, 7));
                break;
            case 0x40:
                item_C640.setItemIndex(Util.getData(pData[3], 0));
                item_C645.setItemIndex(Util.getData(pData[3], 1));
                item_C64A.setItemIndex(Util.getData(pData[3], 2));
                item_C64B.setItemIndex(Util.getData(pData[3], 3));
                item_C641.setItemIndex(Util.getData(pData[4], 0, 3) - 1);
                item_C642.setItemIndex(Util.getData(pData[4], 4, 7) - 1);
                item_C643.setItemIndex(Util.getData(pData[5], 0, 3) - 1);
                item_C644.setItemIndex(Util.getData(pData[5], 4, 7) - 1);
                break;
            case 0x50:
                item_C650.setItemIndex(Util.getData(pData[3], 0, 3));
                item_C651.setItemIndex(Util.getData(pData[3], 4));
                item_C652.setItemIndex(Util.getData(pData[3], 5));
                item_C6C8.setItemIndex(Util.getData(pData[3], 6));
                break;
            case 0x51:
                item_C656.setItemIndex(Util.getData(pData[3], 0));
                item_C657.setShowValue((pData[4] & 0xff) + "");
                item_C658.setShowValue((pData[5] & 0xff) + "");
                item_C65F.setItemIndex(Util.getData(pData[6], 5, 7));
                item_C65A.setItemIndex(Util.getData(pData[6], 1));
                item_C659.setItemIndex(Util.getData(pData[6], 0));
                break;
            case 0x52:
                item_C65B.setShowValue((pData[3] & 0xff) + "");
                item_C65C.setShowValue((pData[4] & 0xff) + "");
                item_C65D.setShowValue((pData[6] & 0xff) + "");
                item_C65E.setShowValue(Util.getData(pData[5], 0, 3) + "");
                break;
            case 0x60:
                item_C660.setItemIndex(Util.getData(pData[3], 0));
                item_C661.setItemIndex(Util.getData(pData[3], 1));
                item_C662.setItemIndex(Util.getData(pData[3], 2));
                item_C663.setItemIndex(Util.getData(pData[3], 3));
                item_C664.setItemIndex(Util.getData(pData[4], 0));
                item_C665.setItemIndex(Util.getData(pData[4], 1));
                break;
            case 0x70:
                item_C670.setItemIndex(Util.getData(pData[3], 0, 3));
                item_C671.setItemIndex(Util.getData(pData[3], 4, 7));
                item_C672.setItemIndex(Util.getData(pData[4], 0));
                item_C673.setItemIndex(Util.getData(pData[4], 1));
                item_C674.setItemIndex(Util.getData(pData[4], 2));
                item_C675.setItemIndex(Util.getData(pData[4], 3));
                item_C676.setItemIndex(Util.getData(pData[4], 4));
                item_C6C9.setItemIndex(Util.getData(pData[5], 0));
                item_C678.setItemIndex(Util.getData(pData[5], 1));
                break;
            case (byte) 0x80:
                item_C680.setItemIndex(Util.getData(pData[3], 0));
                item_C681.setItemIndex(Util.getData(pData[3], 1));
                item_C682.setItemIndex(Util.getData(pData[3], 2));
                item_C683.setItemIndex(Util.getData(pData[3], 3));
                item_C684.setItemIndex(Util.getData(pData[3], 4));
                item_C685.setItemIndex(Util.getData(pData[3], 5));
                item_C686.setItemIndex(Util.getData(pData[3], 6));
                item_C687.setItemIndex(Util.getData(pData[3], 7));
                item_C688.setItemIndex(Util.getData(pData[4], 0));
                item_C689.setItemIndex(Util.getData(pData[4], 1));
                break;
            case (byte) 0x90:
                item_C690.setItemIndex(Util.getData(pData[3], 0));
                item_C691.setItemIndex(Util.getData(pData[3], 1));
                item_C692.setItemIndex(Util.getData(pData[3], 2));
                item_C693.setItemIndex(Util.getData(pData[3], 4, 7));
                item_C694.setItemIndex(Util.getData(pData[4], 0, 3));
                item_C695.setItemIndex(Util.getData(pData[4], 4, 7));
                break;
            case (byte) 0xA0:
                item_C65D.setItemIndex(Util.getData(pData[5], 4, 7));
                if (Util.getData(pData[5], 0, 3) == 0) {
                    item_C6D3.setItemIndex(0);
                } else {
                    item_C6D3.setItemIndex(1);
                }
                item_C6D2.setItemIndex(Util.getData(pData[4], 4, 7));
                item_C6D1.setItemIndex(Util.getData(pData[4], 0, 3));
                item_C6D0.setItemIndex(Util.getData(pData[3], 0, 3));
                break;
            case (byte) 0xA1:
                if (Util.getData(pData[3], 4, 7) == 3) {
                    item_C6D6.setItemIndex(1);
                } else {
                    item_C6D6.setItemIndex(0);
                }
                item_C6D7.setItemIndex(Util.getData(pData[3], 0));
                item_C6D8.setItemIndex(Util.getData(pData[4], 4, 7));
                if (Util.getData(pData[4], 0, 3) == 2) {
                    item_C6D9.setItemIndex(1);
                } else {
                    item_C6D9.setItemIndex(0);
                }
                break;
            case (byte) 0xB0:
                item_C6CA.setItemIndex(Util.getData(pData[3], 0));
                break;
            case (byte) 0xC0:
                item_C6A9.setItemIndex(Util.getData(pData[3], 3, 4));
                item_C6A8.setItemIndex(Util.getData(pData[3], 2));
                item_C6A7.setItemIndex(Util.getData(pData[3], 1));
                item_C6BD.setItemIndex(Util.getData(pData[3], 0));
                item_C69B.setItemIndex(Util.getData(pData[4], 7));
                item_C69C.setItemIndex(Util.getData(pData[4], 6));
                item_C69D.setItemIndex(Util.getData(pData[4], 5));
                item_C69E.setItemIndex(Util.getData(pData[4], 4));
                item_C69F.setItemIndex(Util.getData(pData[4], 3));
                break;
            case (byte) 0xD0:
                item_C646.setItemIndex(pData[3] & 0xff);
                break;
            default:
                break;
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    private void ReadTempInfo(byte[] pData, int size) {

        mCanbusData.m_UnitTemp = (byte) Util.getData(pData[2], 0, 0);
        mCanbusData.m_EnvirmentTempeture = (short) Util.MakeWord(pData[3],
                pData[4]);
        if (mCanbusData.m_EnvirmentTempeture >= -580
                && mCanbusData.m_EnvirmentTempeture <= 1710) {
            if (mCanbusData.m_UnitTemp == 0) {
                float ftemp = (float) (mCanbusData.m_EnvirmentTempeture / 10.0);
                mCanbusData.outdoortemp = String.valueOf(ftemp)
                        + mServiceContext.getString(R.string.Centigrade);
            } else {
                mCanbusData.outdoortemp = String
                        .valueOf((int) (mCanbusData.m_EnvirmentTempeture / 10))
                        + mServiceContext.getString(R.string.Fahrenheit);
            }
        }
        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, 0);
    }

    private void ReadTipInfo(byte[] pData, int size) {
        mCanbusData.m_TotalTips = pData[2];
        mCanbusData.m_Tip1 = Util.get1byteToShort(pData[3]);
        mCanbusData.m_Tip2 = Util.get1byteToShort(pData[4]);
        mCanbusData.m_Tip3 = Util.get1byteToShort(pData[5]);
        mCanbusData.m_Tip4 = Util.get1byteToShort(pData[6]);
        mCanbusData.m_Tip5 = Util.get1byteToShort(pData[7]);
        mCanbusData.m_Tip6 = Util.get1byteToShort(pData[8]);
        mCanbusData.m_Start_Stop = (short) (0x30 + Util
                .get1byteToShort(pData[9]));// by bli
    }

    private void ReadReportInfo(byte[] pData, int size) {
        {
            mCanbusData.m_TotalReports = Util.get1byteToShort(pData[2]);
            switch (mCanbusData.m_TotalReports) {
                case 1:
                    mCanbusData.m_Report1 = Util.get1byteToShort(pData[4]);
                    break;
                case 2:
                    mCanbusData.m_Report1 = Util.get1byteToShort(pData[4]);
                    mCanbusData.m_Report2 = Util.get1byteToShort(pData[6]);
                    break;
                case 3:
                    mCanbusData.m_Report1 = Util.get1byteToShort(pData[4]);
                    mCanbusData.m_Report2 = Util.get1byteToShort(pData[6]);
                    mCanbusData.m_Report3 = Util.get1byteToShort(pData[8]);
                    break;
                case 4:
                    mCanbusData.m_Report1 = Util.get1byteToShort(pData[4]);
                    mCanbusData.m_Report2 = Util.get1byteToShort(pData[6]);
                    mCanbusData.m_Report3 = Util.get1byteToShort(pData[8]);
                    mCanbusData.m_Report4 = Util.get1byteToShort(pData[10]);
                    break;
                case 5:
                    mCanbusData.m_Report1 = Util.get1byteToShort(pData[4]);
                    mCanbusData.m_Report2 = Util.get1byteToShort(pData[6]);
                    mCanbusData.m_Report3 = Util.get1byteToShort(pData[8]);
                    mCanbusData.m_Report4 = Util.get1byteToShort(pData[10]);
                    mCanbusData.m_Report5 = Util.get1byteToShort(pData[12]);
                    break;
                case 6:
                    mCanbusData.m_Report1 = Util.get1byteToShort(pData[4]);
                    mCanbusData.m_Report2 = Util.get1byteToShort(pData[6]);
                    mCanbusData.m_Report3 = Util.get1byteToShort(pData[8]);
                    mCanbusData.m_Report4 = Util.get1byteToShort(pData[10]);
                    mCanbusData.m_Report5 = Util.get1byteToShort(pData[12]);
                    mCanbusData.m_Report6 = Util.get1byteToShort(pData[14]);
                    break;
                default:
                    break;
            }
        }
    }

    private void ReadConunmInfo(byte[] pData, int size) {
        mCanbusData.m_TotalInfo = pData[2];
        mCanbusData.m_ConvInfo1 = Util.get1byteToShort(pData[3]);
        mCanbusData.m_ConvInfo2 = Util.get1byteToShort(pData[4]);
        mCanbusData.m_ConvInfo3 = Util.get1byteToShort(pData[5]);

    }

    private long CALDRIVINGDistance(byte x, byte y, byte z, byte m) {

        return Util.get4byteToInt(m, z, y, x);
    }

    private int CalDrivingSpeedAndConsum(byte x, byte y) {

        return ((Util.byteToInt(x) + (Util.byteToInt(y) * 256)));
    }

    private long CalDrivingTimes(byte x, byte y, byte z) {

        return Util.get3byteToInt(z, y, x);
    }

    private int CalConvConsumer(byte x, byte y) {

        return (Util.byteToInt(x) + (Util.byteToInt(y) * 256));
    }

    private int CalConvService(byte x, byte y) {

        return ((Util.byteToInt(x) + (Util.byteToInt(y) * 256)) * 100);
    }

    private byte AdjustNums(double bt) {
        byte len = 1;
        if (bt / 1000000000 >= 1) {
            len = 10;
        } else if (bt / 100000000 >= 1) {
            len = 9;
        } else if (bt / 10000000 >= 1) {
            len = 8;
        } else if (bt / 1000000 >= 1) {
            len = 7;
        } else if (bt / 100000 >= 1) {
            len = 6;
        } else if (bt / 10000 >= 1) {
            len = 5;
        } else if (bt / 1000 >= 1) {
            len = 4;
        } else if (bt / 100 >= 1) {
            len = 3;
        } else if (bt / 10 >= 1) {
            len = 2;
        } else if (bt / 1 >= 1) {
            len = 1;
        }
        return len;
    }

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7));
        air_obj.AC(Util.getData(pData[2], 6));
        if (Util.getData(pData[2], 5) == 1) {
            air_obj.cycleMode(1);
        } else {
            air_obj.cycleMode(2);
        }
        air_obj.SmallAuto(Util.getData(pData[2], 3));
        air_obj.dual(Util.getData(pData[2], 2));
        air_obj.frontDisFog(Util.getData(pData[2], 1));
        air_obj.rearDisFog(Util.getData(pData[6], 6));
        air_obj.setRearLock(Util.getData(pData[2], 0));
        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.windLevel(Util.getData(pData[3], 0, 3));

        int mUnit = Util.getData(pData[6], 0);

        if (mLeftTemp != (pData[4] & 0xFF)) {
            int mLeftTemperature = mLeftTemp = (pData[4] & 0xFF);
            if (mLeftTemperature == 0x00) {
                air_obj.setLeftTemp("LO");
            } else if (mLeftTemperature == 0x1F) {
                air_obj.setLeftTemp("HI");
            } else {
                if (mUnit == 0x00) {
                    air_obj.setLeftTemp((15.5f + mLeftTemperature * 0.5f) + getStr(R.string.Centigrade));
                } else {
                    air_obj.setLeftTemp((59 + mLeftTemperature) + getStr(R.string.Fahrenheit));
                }
            }
        }
        if (mRightTemp != (pData[5] & 0xFF)) {
            int mRightTemperature = mRightTemp = (pData[5] & 0xFF);
            if (mRightTemperature == 0x00) {
                air_obj.setRightTemp("LO");
            } else if (mRightTemperature == 0x1F) {
                air_obj.setRightTemp("HI");
            } else {
                if (mUnit == 0x00) {
                    air_obj.setRightTemp((15.5f + mRightTemperature * 0.5f) + getStr(R.string.Centigrade));
                } else {
                    air_obj.setRightTemp((59 + mRightTemperature) + getStr(R.string.Fahrenheit));
                }
            }
        }

        if (Util.getData(pData[6], 5) == 1) {
            air_obj.cycleMode(3);
        }

        air_obj.leftChairHeat(Util.getData(pData[7], 4, 5));
        if (Util.getData(pData[6], 3) == 1) {
            air_obj.ACMax(2);
        } else {
            air_obj.ACMax(0);
        }
        air_obj.rightChairHeat(Util.getData(pData[7], 0, 1));
        air_obj.setAutoLevel(Util.getData(pData[8], 0, 1));
        air_obj.leftChairWind(Util.getData(pData[8], 6, 7));
        air_obj.rightChairWind(Util.getData(pData[8], 4, 5));

        if ((pData[1] & 0xff) >= 0x0A) {
            if ((pData[9] & 0xff) == 0x00) {
                air_obj_rear.setLeftTemp("LO");
                air_obj_rear.setRightTemp("LO");
            } else if ((pData[9] & 0xff) == 0x1F) {
                air_obj_rear.setLeftTemp("HI");
                air_obj_rear.setRightTemp("HI");
            } else {
                int mRearTemp = (pData[4] & 0xFF);
                if (mUnit == 0x00) {
                    air_obj.setLeftTemp((15.5f + mRearTemp * 0.5f) + getStr(R.string.Centigrade));
                } else {
                    air_obj.setLeftTemp((59 + mRearTemp) + getStr(R.string.Fahrenheit));
                }
            }

            air_obj_rear.windMode(dealWindMode(Util.getData(pData[11], 5, 7)));
            air_obj_rear.autoMode(Util.getData(pData[11], 4));
            air_obj_rear.windLevel(Util.getData(pData[11], 0, 3));
        }

        if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }

        item_C6A0.setItemIndex(Util.getData(pData[8], 6, 7));
        item_C6A1.setItemIndex(Util.getData(pData[8], 4, 5));
        item_C6A2.setItemIndex(Util.getData(pData[10], 7));
        item_C6A4.setItemIndex(Util.getData(pData[11], 6));
        item_C6A5.setItemIndex(Util.getData(pData[11], 5));
        item_C6A6.setItemIndex(Util.getData(pData[11], 0, 3));
        item_C6AA.setItemIndex(Util.getData(pData[7], 3));
        item_C6AC.setItemIndex(Util.getData(pData[7], 7));
        item_C6AD.setItemIndex(Util.getData(pData[7], 4, 6));
        item_C6AE.setItemIndex(Util.getData(pData[7], 0, 2));
        item_C6AF.setItemIndex(Util.getData(pData[6], 2));
        item_C6B0.setItemIndex(Util.getData(pData[6], 5));
        item_C6B1.setItemIndex(Util.getData(pData[8], 0, 1));
        item_C6B2.setItemIndex(Util.getData(pData[2], 7));
        item_C6B4.setItemIndex(Util.getData(pData[3], 6));
        item_C6B5.setItemIndex(Util.getData(pData[3], 5));
        item_C6B6.setItemIndex(Util.getData(pData[3], 7));
        item_C6B7.setItemIndex(Util.getData(pData[3], 0, 3));
        item_C6BC.setItemIndex(Util.getData(pData[2], 0));
        item_C6BE.setItemIndex(Util.getData(pData[2], 6));
        item_C6BF.setItemIndex(Util.getData(pData[2], 5));
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public IAir getAirBean() {
        if (air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0:
                return MyContants.WM_NULL;
            case 1:
                return MyContants.WM_DOWN;
            case 2:
                return MyContants.WM_PARALLEL;
            case 3:
                return MyContants.WM_PARALLEL_DOWN;
            case 4:
                return MyContants.WM_UP;
            case 5:
                return MyContants.WM_UP_DOWN;
            case 6:
                return MyContants.WM_UP_PARALLEL;
            case 7:
                return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return MyContants.WM_NULL;
    }

    private void ReadDoorInfo(byte[] pData, int size) {
        if (mDoorView.mFront != Util.getData(pData[2], 2, 2)
                || mDoorView.mRear != Util.getData(pData[2], 3, 3)
                || mDoorView.mFrontLeft != Util.getData(pData[2], 6, 6)
                || mDoorView.mFrontRight != Util.getData(pData[2], 7, 7)
                || mDoorView.mRearLeft != Util.getData(pData[2], 4, 4)
                || mDoorView.mRearRight != Util.getData(pData[2], 5, 5)) {

        }

        mDoorView.mFront = Util.getData(pData[2], 2, 2);
        mDoorView.mRear = Util.getData(pData[2], 3, 3);
        mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
        mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);
        mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
        mDoorView.mRearRight = Util.getData(pData[2], 5, 5);

        int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                + mDoorView.mFrontLeft + mDoorView.mFrontRight
                + mDoorView.mRearLeft + mDoorView.mRearRight;

        // if (nIsHasOneOpen == 0 && isDoorChang == true) {
        if (nIsHasOneOpen == 0) {
            mDoorView.HideMsg();
        } else {
            mDoorView.RefreshWithoutTimeout();
        }

    }

    private void ReadVersionInfo(byte[] pData, int size) {

        String isoString = "";
        try {
            isoString = new String(pData, 2, size - 2, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);

    }

    private void ReadFrontRadarInfo(byte[] pData, int size) {
        // //mRadarView.mFrontLeft = GetRadarLevel(pData[2]);
        // //mRadarView.mFrontMidLeft = GetRadarLevel(pData[3]);
        // //mRadarView.mFrontMidRight = GetRadarLevel(pData[4]);
        // //mRadarView.mFrontRight = GetRadarLevel(pData[5]);
        if (size < 8) {
            return;
        }
        if (Util.getData(pData[6], 4, 7) == 0) {
            mRadarVedioView.mFrontLeft = 8;
            mRadarView.mFrontLeft = 8;
        } else {
            mRadarVedioView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[2]));
            mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[2]));
        }
        if (Util.getData(pData[6], 0, 3) == 0) {
            mRadarVedioView.mFrontMidLeft = 8;
            mRadarView.mFrontMidLeft = 8;
        } else {
            mRadarVedioView.mFrontMidLeft = GetRadarLevel(Util
                    .byteToInt(pData[3]));
            mRadarView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[3]));
        }

        if (Util.getData(pData[7], 4, 7) == 0) {
            mRadarVedioView.mFrontMidRight = 8;
            mRadarView.mFrontMidRight = 8;
        } else {
            mRadarVedioView.mFrontMidRight = GetRadarLevel(Util
                    .byteToInt(pData[4]));
            mRadarView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[4]));
        }
        if (Util.getData(pData[7], 0, 3) == 0) {
            mRadarVedioView.mFrontRight = 8;
            mRadarView.mFrontRight = 8;
        } else {
            mRadarVedioView.mFrontRight = GetRadarLevel(Util
                    .byteToInt(pData[5]));
            mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[5]));
        }
        if (mbackCarStatus == START) {

            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
        // // else {
        // // mRadarView.Refresh();
        // // }

        // //mRadarVedioView.RefreshWithoutTimeout();
        // //mRadarVedioView.Refresh();
    }

    private void ReadRearRadarInfo(byte[] pData, int size) {
        // // mRadarView.mRearLeft = GetRadarLevel(pData[2]);
        // // mRadarView.mRearMidLeft = GetRadarLevel(pData[3]);
        // // mRadarView.mRearMidRight = GetRadarLevel(pData[4]);
        // // mRadarView.mRearRight = GetRadarLevel(pData[5]);
        if (size < 8) {
            return;
        }
        if (Util.getData(pData[6], 4, 7) == 0) {
            mRadarVedioView.mRearLeft = 8;
            mRadarView.mRearLeft = 8;
        } else {
            mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]));
            mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]));
        }
        if (Util.getData(pData[6], 0, 3) == 0) {
            mRadarVedioView.mRearMidLeft = 8;
            mRadarView.mRearMidLeft = 8;
        } else {
            mRadarVedioView.mRearMidLeft = GetRadarLevel(Util
                    .byteToInt(pData[3]));
            mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]));
        }

        if (Util.getData(pData[7], 4, 7) == 0) {
            mRadarVedioView.mRearMidRight = 8;
            mRadarView.mRearMidRight = 8;
        } else {
            mRadarVedioView.mRearMidRight = GetRadarLevel(Util
                    .byteToInt(pData[4]));
            mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]));
        }
        if (Util.getData(pData[7], 0, 3) == 0) {
            mRadarVedioView.mRearRight = 8;
            mRadarView.mRearRight = 8;
        } else {
            mRadarVedioView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]));
            mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]));
        }

        if (mbackCarStatus == START) {

            mRadarVedioView.RefreshUpdata();
        } else {
            // mRadarView.Refresh();
            if (mRadarView.getShow()) {
                mRadarView.RefreshUpdata();
            }
        }
        // // else {
        // // mRadarView.Refresh();
        // // }

        // //mRadarVedioView.RefreshWithoutTimeout();
        // //mRadarVedioView.Refresh();
    }

    private int GetRadarLevel(int data) {

        int level = 0;
        if (0xa6 == data) {
            return 8;
        }
        if (data >= 0x00 && data <= 0x09) {
            level = 1;
        } else if (data > 0x09 && data <= 0x1F) {
            level = 2;
        } else if (data > 0x1F && data <= 0x2D) {
            level = 3;
        } else if (data > 0x2D && data <= 0x4B) {
            level = 4;
        } else if (data > 0x4B && data <= 0x69) {
            level = 5;
        } else if (data > 0x69 && data <= 0x78) {
            level = 6;
        } else if (data > 0x78 && data <= 0x90) {
            level = 7;
        } else if (data > 0x90 && data <= 0xa5) {
            level = 8;
        }
        int temp = 0x08 - level;
        if (temp < 0) {
            return 0;
        }
        return temp;
    }

    @Override
    public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
        byte[] pData = new byte[255];
        int len = 0;
        if (wParam == 0x8a) {
            wParam = canBusSendSetData;
        }
        switch (wParam) {
            case canBusSource:
                if (lParamH != AppMode.MUSIC && lParamH != AppMode.VIDEO) {
                    MediaInfo.Clear();
                }
                if (lParamH == AppMode.BACKCAR) {
                    len = 0;
                    break;
                } else if (lParamH == AppMode.TUNER) {
                    RadioInfo();
                    break;
                }

                len = SendSource(pData, 30);
                break;

            case canBusMediaInfo:
                if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
                    len = SendMedioInfo(pData, 100);
                }
                break;
            case canBusSendSetData: {
                pData[0] = (byte) 0xC6;
                pData[1] = 2;
                pData[2] = (byte) lParamH;
                if (lParamH == 0x30) {
                    pData[2] = 0x36;
                } else if (lParamH == 0x32) {
                    pData[2] = 0x37;
                } else if (lParamH == 0x33) {
                    pData[2] = 0x32;
                } else if (lParamH == 0x34) {
                    pData[2] = 0x38;
                } else if (lParamH == 0x35) {
                    pData[2] = 0x33;
                } else if (lParamH == 0x36) {
                    pData[2] = 0x34;
                } else if (lParamH == 0x37) {
                    pData[2] = 0x35;
                } else if (lParamH == 0x38) {
                    pData[2] = 0x31;
                } else if (lParamH == 0x39) {
                    pData[2] = 0x33;
                } else if (lParamH == 0x56) {
                    pData[2] = 0x57;
                } else if (lParamH == 0x57) {
                    pData[2] = 0x58;
                } else if (lParamH == 0x58) {
                    pData[2] = 0x56;
                } else if (lParamH == 0x59) {
                    pData[2] = 0x5A;
                } else if (lParamH == 0x5A) {
                    pData[2] = 0x59;
                } else if (lParamH == 0x5C) {
                    pData[2] = (byte) 0xC8;
                } else if (lParamH == 0xB3) {
                    pData[2] = (byte) 0xA8;
                }

                if (lParamH == 0x32) {
                    pData[3] = (byte) (lParamL + 1);
                } else if (lParamH == 0x22 || lParamH == 0x8a
                        || lParamH == 0x8b || lParamH == 0xc1
                        || lParamH == 0xc2 || lParamH == 0xc3
                        || lParamH == 0xc4 || lParamH == 0xc5
                        || lParamH == 0xc6 || lParamH == 0xc7) {
                    pData[3] = (byte) 1;
                } else {
                    pData[3] = (byte) lParamL;
                }

                len = 4;
            }
            break;
            case canBusSomeDataRequest: {
                {
                    pData[0] = (byte) 0x90;
                    pData[1] = 2;
                    pData[2] = (byte) lParamH;
                    pData[3] = (byte) lParamL;
                    len = 4;
                }
            }

            break;
            case canBusSwitchView: {
                if (lParamH == 0x00) {
                    pData[0] = (byte) 0xC6;
                    pData[1] = (byte) 0x02;
                    pData[2] = (byte) 0x46;
                    if (lParamL == 0x01) {
                        pData[3] = 0x00;
                    } else if (lParamL == 0x02) {
                        pData[3] = 0x01;
                    } else if (lParamL == 0x07) {
                        pData[3] = 0x02;
                    } else if (lParamL == 0x08) {
                        pData[3] = 0x03;
                    }
                    len = 4;
                } else if (lParamH == 0x01) {
                    pData[0] = (byte) 0xC6;
                    pData[1] = (byte) 0x02;
                    pData[2] = (byte) 0x47;
                    pData[3] = (byte) lParamL;
                    len = 4;
                } else if (lParamH == 0x02) {
                    pData[0] = (byte) 0xC6;
                    pData[1] = (byte) 0x02;
                    pData[2] = (byte) 0x49;
                    pData[3] = (byte) lParamL;
                    len = 4;
                } else if (lParamH == 0x03) {
                    pData[0] = (byte) 0xC6;
                    pData[1] = (byte) 0x02;
                    pData[2] = (byte) 0x48;
                    pData[3] = (byte) lParamL;
                    len = 4;
                }
            }
            break;
            case canBusAir_Set: {
                pData[0] = (byte) 0xC6;
                pData[1] = 2;
                pData[2] = (byte) lParamH;
                pData[3] = (byte) lParamL;
                len = 4;
            }
            break;
            case 0x90: {
                {
                    pData[0] = (byte) 0xC6;
                    pData[1] = 2;
                    if (lParamH == 0x01) {
                        pData[2] = (byte) 0xD0;
                        pData[3] = (byte) (lParamL - 2);
                    } else if (lParamH == 0x03) {// Dynamic turn light
                        pData[2] = (byte) 0xD5;
                        pData[3] = (byte) lParamL;
                    } else if (lParamH == 0x04) {// Driving device
                        pData[2] = (byte) 0xD2;
                        pData[3] = (byte) lParamL;
                    } else if (lParamH == 0x08) {// Air
                        pData[2] = (byte) 0xD3;
                        pData[3] = (byte) lParamL;
                    } else if (lParamH == 0x06) {// Steering system
                        pData[2] = (byte) 0xD1;
                        pData[3] = (byte) lParamL;
                    } else if (lParamH == 0x0C) {// reset
                        pData[2] = (byte) 0xD4;
                        pData[3] = 1;
                    }
                    len = 4;
                }
            }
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
            mCanbusData = new CanbusData_VWGolfMQB();
        }
        return mCanbusData;
    }

    @Override
    public void ModeChangCallBack(int arg0, String arg1) {
        Log.i("whj", "ClientMcuCBMCallback " + arg0);
        switch (arg0) {
            case AppMode.TUNER:

                break;
            case AppMode.MUSIC:

                break;
            case AppMode.VIDEO:

                break;
            case AppMode.DVD:

                break;
            case AppMode.NAVI:

                break;
            case AppMode.AUX:

                break;
            case AppMode.FRONT_AUX:

                break;
            case AppMode.TV:

                break;
            case AppMode.BACKCAR:

                break;
            case AppMode.BTHFP:

                break;
            case AppMode.BTA2DP:

                break;
            case AppMode.IPOD:

                break;
            case POWER_OFF:

            default:
                break;
        }
        SendData(canBusSource, arg0, 0);
    }

    // //
    @Override
    public boolean RadioInfo() {
        // // TODO Auto-generated method stub
        byte[] pData = new byte[30];
        {
            pData[0] = (byte) 0xC0;
        }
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
            sendCmdToCan(pData, 10);
        }

        return false;
    }

    private int SendSource(byte[] pData, int len) {

        int len2 = 0;
        if (mCurMode == AppMode.MUSIC || mCurMode == AppMode.VIDEO) {
            len2 = SendMedioInfo(pData, len);
        } else {
            pData[0] = (byte) 0xC0;
            pData[1] = 0x08;
            switch (mCurMode) {
                case AppMode.DVD:
                    pData[2] = 0x02;
                    pData[3] = 0;
                    break;
                case AppMode.NAVI:
                    pData[2] = 0x04;
                    pData[3] = 0;
                    break;
                case AppMode.AUX:
                    pData[2] = 0x07;
                    pData[3] = 0;
                    break;
                case AppMode.FRONT_AUX:
                    pData[2] = 0x07;
                    pData[3] = 0;
                    break;
                case AppMode.TV:
                    pData[2] = 0x03;
                    pData[3] = 0;
                    break;
                case AppMode.BTA2DP: // //
                    pData[2] = 0x0b;
                    pData[3] = 0;
                    break;
                case AppMode.BTHFP:

                    pData[2] = 0x05;
                    pData[3] = 0;
                    break;
                case AppMode.IPOD:
                    pData[2] = 0x06;
                    pData[3] = 0;
                    break;
                case POWER_OFF:
                    pData[2] = 0x00;
                    break;
                default:
                    pData[2] = 0x0C;
                    break;
            }

            pData[4] = 0;
            pData[5] = 0;
            pData[6] = 0;
            pData[7] = 0;
            pData[8] = 0;
            pData[9] = 0;
            len2 = 10;
        }
        return len2;
    }

    private int SendMedioInfo(byte[] pData, int len) {

        byte[] temArray = null;
        int temp = 0;
        int i = 0, j = 0;

        // //if(MediaInfo.mUpdateType == 1)
        // //{
        // // if (mVolTimeShow > 0) {
        // //
        // // }
        pData[0] = (byte) 0xC0;
        pData[1] = 0x08;
        pData[2] = 0x08;
        pData[3] = (byte) 0x11;
        pData[4] = (byte) (MediaInfo.mCurrentIndex & 0xff);
        pData[5] = (byte) (MediaInfo.mCurrentIndex >> 8 & 0xff);
        pData[6] = (byte) (MediaInfo.MediaInfo_TotalNum & 0xff);
        pData[7] = (byte) (MediaInfo.MediaInfo_TotalNum >> 8 & 0xff);
        pData[8] = (byte) (MediaInfo.MediaInfo_CurPos / 60);
        pData[9] = (byte) (MediaInfo.MediaInfo_CurPos % 60);
        len = 10;
        sendCmdToCan(pData, len);

        if (MediaInfo.mUpdateType == 0) {
            pData[0] = (byte) 0xC1;
            pData[1] = 0x02;
            if (MediaInfo.MediaInfo_CurPlayMode == 3) {
                pData[2] = 0;
            } else if (MediaInfo.MediaInfo_CurPlayMode == 2) {
                pData[2] = 4;
            } else if (MediaInfo.MediaInfo_CurPlayMode == 1) {
                pData[2] = 6;
            }
            pData[3] = 0;
            sendCmdToCan(pData, 4);

            for (int j3 = 0; j3 < temp + 1; j3++) {
                pData[j3] = 0;
            }
            // //
            pData[0] = (byte) 0x70;
            pData[2] = (byte) 0x10;
            try {
                if (MediaInfo.MediaInfo_mTitle.getBytes("UTF-16LE").length != 0) {
                    temp = MediaInfo.MediaInfo_mTitle.getBytes("UTF-16LE").length;
                    temArray = new byte[temp];
                    try {
                        if (temArray != null) {
                            temArray = MediaInfo.MediaInfo_mTitle
                                    .getBytes("UTF-16LE");
                        }
                    } catch (UnsupportedEncodingException e) {
                        // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                } else {
                    temArray = new byte[1];
                    // //temArray[0] = ' ';
                    temp = 1;
                }

            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                temArray = new byte[1];
                temArray[0] = ' ';
                e.printStackTrace();
            }

            if (temp > 90) {
                temp = 90;
            }
            for (i = 0; i < temp; i++) {
                pData[i + 3] = temArray[i];
            }
            pData[1] = (byte) (temp + 1);
            sendCmdToCan(pData, temp + 3);
            // //
            for (int j2 = 0; j2 < temp + 1; j2++) {
                pData[j2] = 0;
            }
            pData[0] = (byte) 0x71;
            pData[2] = 0x10;
            try {
                if (MediaInfo.MediaInfo_mArts.getBytes("UTF-16LE").length != 0) {
                    temp = MediaInfo.MediaInfo_mArts.getBytes("UTF-16LE").length;
                    temArray = new byte[MediaInfo.MediaInfo_mArts
                            .getBytes("UTF-16LE").length];
                    try {
                        temArray = MediaInfo.MediaInfo_mArts
                                .getBytes("UTF-16LE");
                    } catch (UnsupportedEncodingException e) {
                        // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                } else {
                    temArray = new byte[1];
                    // //temArray[0] = ' ';
                    temp = 1;
                }

            } catch (UnsupportedEncodingException e) {
                // // TODO Auto-generated catch block
                e.printStackTrace();
                temArray = new byte[1];
                temArray[0] = ' ';
            }

            if (temp > 90) {
                temp = 90;
            }

            for (i = 0; i < temp; i++) {
                pData[i + 3] = temArray[i];
            }
            pData[1] = (byte) (temp + 1);
            sendCmdToCan(pData, temp + 3);

        }
        return 0;
    }

    @Override
    public void TimeChangCallBack() {
        byte[] pData = new byte[9];
        pData[0] = (byte) 0xA6;
        pData[1] = 0x07;

        Time t = new Time();
        t.setToNow(); // //
        pData[2] = (byte) (t.year - 2000);
        pData[3] = (byte) (t.month + 1);
        pData[4] = (byte) (t.monthDay);

        ContentResolver cv = mServiceContext.getContentResolver();
        String strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);

        if (strTimeFormat == null || strTimeFormat.equals("12")) {
            pData[5] = (byte) ((byte) 0x80 | (byte) t.hour);
        } else {
            pData[5] = (byte) t.hour;
        }
        pData[6] = (byte) t.minute; // // 0-23
        pData[7] = (byte) t.second;
        pData[8] = 0;
		sendCmdToCan(pData, pData.length);
    }

    @Override
    public void BtInfo(int id) {
        Log.i("TAG", "BtInfo id =" + id);
        switch (id) {
            case 0x01:// mic status
            case 0x02:// audio status
                break;
            case 0x04:// Call status
                sendCallStatus();
                break;
            case 0x03:// connect status
                break;
            case 0x05: {// phone name
                byte[] pData = new byte[30];
                {
                    pData[0] = (byte) 0xCA;
                    pData[2] = 0x01;
                    pData[3] = 0x03;
                    try {
                        byte[] temArray;
                        if (BTinfo.mPhoneName != null
                                && BTinfo.mPhoneName.length() > 0) {
                            int len = BTinfo.mPhoneName.getBytes("UTF-8").length;
                            if (len > 0 && len < 12) {
                                temArray = new byte[len];
                                try {
                                    temArray = BTinfo.mPhoneName.getBytes("UTF-8");
                                } catch (UnsupportedEncodingException e) {
                                    // // TODO Auto-generated catch block
                                    e.printStackTrace();
                                }
                                System.arraycopy(temArray, 0, pData, 4, len);
                                pData[1] = (byte) (len + 2);
                                if (mCurMode != POWER_OFF) {
                                    sendCmdToCan(pData, pData[1] + 2);
                                    mHandler.removeMessages(0x01);
                                    mHandler.sendEmptyMessageDelayed(0x01, 1000);
                                }
                            }
                        }
                    } catch (Exception e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }
            break;
            case 0x06: {// number and name
                byte[] pData = new byte[55];
                {
                    pData[0] = (byte) 0xCA;
                    pData[2] = 0x03;
                    pData[3] = 0x03;
                    String tempString = null;
                    if (BTinfo.mBTCALLUser != null
                            && BTinfo.mBTCALLUser.length() > 0) {
                        tempString = BTinfo.mBTCALLUser;
                    } else if (BTinfo.mBTCALLNumber != null
                            && BTinfo.mBTCALLNumber.length() > 0) {
                        tempString = BTinfo.mBTCALLNumber;
                    } else {
                        Log.i("TAG", "BtInfo id =" + id
                                + "No name and no number return!");
                        break;
                    }
                    try {
                        byte[] temArray;
                        int len = tempString.getBytes("UTF-8").length;
                        if (len > 0 && len < 50) {
                            temArray = new byte[len];
                            try {
                                temArray = tempString.getBytes("UTF-8");
                            } catch (UnsupportedEncodingException e) {
                                // TODO Auto-generated catch block
                                e.printStackTrace();
                            }
                            System.arraycopy(temArray, 0, pData, 4, len);
                            pData[1] = (byte) (len + 2);
                            if (mCurMode != POWER_OFF) {
                                sendCmdToCan(pData, pData[1] + 2);
                                mHandler.removeMessages(0x01);
                                mHandler.sendEmptyMessageDelayed(0x01, 1000);
                            }
                        }
                    } catch (Exception e) { // // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            }
            break;
            default:

                break;
        }

    }

    public void sendCallStatus() {
        byte[] pData = new byte[10];
        pData[0] = (byte) 0xC5;
        pData[1] = 0x02;
        pData[2] = 0x44;

        pData[3] = (byte) (BTinfo2.bt_audio << 6);
        if (BTinfo2.bt_mic == 0) {
            pData[3] |= (1 << 5);
        }

        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
            isCalling = true;
            pData[3] |= (1 << 4);
            pData[3] |= 0x04;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING) {
            isCalling = true;
            pData[3] |= (1 << 4);
            pData[3] |= 2;
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
            if (isCalling == true) {
                isCalling = false;
                pData[3] |= (1 << 4);
                pData[3] |= 5;
                mHandler.removeMessages(0x01);
                mHandler.sendEmptyMessageDelayed(0x01, 1000);
            } else {
                pData[3] |= (1 << 4);
                pData[3] |= 0;
            }
        } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
            isCalling = true;
            pData[3] |= (1 << 4);
            pData[3] |= 1;
        }

        sendCmdToCan(pData, 4);
        if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
            ModeChangCallBack(mCurMode, "");// 通话结束刷新模式
        }
    }

    @Override
    public void beforeBack() {
        mRadarVedioView.firstpark = true;
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState,
                             int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress,
                             String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        SendData(canBusMediaInfo, 0, 0);
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        byte[] pData = new byte[30];
        pData[0] = (byte) 0xC4;
        pData[1] = 0x01;
        if (vol == 0) {
            pData[2] = (byte) (0x80 + vol);
        } else {
            pData[2] = (byte) vol;
        }

        sendCmdToCan(pData, 3);
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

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
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_kmrodb) {
            canActivity.switchFragment(VWGolfInfoFragment.class.getName());
        } else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        }
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        super.callBackSetClickRight(iSettingItem);
        int value = 0;
        byte[] data = new byte[4];
        data[0] = (byte) 0xC6;
        data[1] = (byte) 0x02;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.InstrumentLight))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 100) {
                value += 10;
            }
            data[2] = (byte) 0x53;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.ComeHomeFun))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 30) {
                value += 5;
            }
            data[2] = (byte) 0x54;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.LeaveHomeFun))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 30) {
                value += 5;
            }
            data[2] = (byte) 0x55;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.DoorEnvLight))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 100) {
                value += 10;
            }
            data[2] = (byte) 0x57;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_footwell_light))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 100) {
                value += 10;
            }
            data[2] = (byte) 0x58;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.DomeLightControlLighting))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 100) {
                value += 10;
            }
            data[2] = (byte) 0x5B;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_front_light))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 100) {
                value += 10;
            }
            data[2] = (byte) 0x5C;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_total_light))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 100) {
                value += 10;
            }
            data[2] = (byte) 0x5D;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.LightingColorSelection))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value < 0x2c) {
                value += 1;
            }
            data[2] = (byte) 0x5E;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.SpeedWarningData))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (item_C691.getItemIndex() == 0) {
                if (value < 240) {
                    value += 10;
                }
            } else {
                if (value < 150) {
                    value += 5;
                }
            }
            data[2] = (byte) 0x21;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        }

        sendCmdToCan(data, data.length);
        mCanbusData.setRefreshType(CanBaseData.CanDrivingData);
        NotifyUI(mCanbusData, 0x0c);
    }

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        super.callBackSetClickLeft(iSettingItem);

        int value = 0;
        byte[] data = new byte[4];
        data[0] = (byte) 0xC6;
        data[1] = (byte) 0x02;
        if (iSettingItem.getItemTitle().equals(getStr(R.string.InstrumentLight))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value -= 10;
            }
            data[2] = (byte) 0x53;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.ComeHomeFun))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value -= 5;
            }
            data[2] = (byte) 0x54;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.LeaveHomeFun))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value -= 5;
            }
            data[2] = (byte) 0x55;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.InstrumentLight))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value -= 10;
            }
            data[2] = (byte) 0x57;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_footwell_light))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value -= 10;
            }
            data[2] = (byte) 0x58;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.DomeLightControlLighting))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value -= 10;
            }
            data[2] = (byte) 0x5B;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_front_light))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value -= 10;
            }
            data[2] = (byte) 0x5C;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_total_light))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value -= 10;
            }
            data[2] = (byte) 0x5D;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.LightingColorSelection))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (value > 0) {
                value -= 1;
            }
            data[2] = (byte) 0x5E;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.SpeedWarningData))) {
            value = Integer.parseInt(iSettingItem.getShowValue());
            if (item_C691.getItemIndex() == 0) {
                if (value > 30) {
                    value -= 10;
                }
            } else {
                if (value > 20) {
                    value -= 5;
                }
            }
            data[2] = (byte) 0x21;
            data[3] = (byte) value;
            iSettingItem.setShowValue(value + "");
        }

        sendCmdToCan(data, data.length);
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        // TODO Auto-generated method stub
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(
                getStr(R.string.UnitSpeed))) {
            if (which == 0) {
                item_C621.setShowValue("30");
                sendStringCmd("C6022130");
            } else {
                item_C621.setShowValue("20");
                sendStringCmd("C6022120");
            }
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.ResetSincetartdrivingData))) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.ResetSinceLongtermdrivingdata))) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(getStr(R.string.CarReadarVol))) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(item_C6B3.getItemTitle())) {
            iSettingItem.setItemIndex(which);
        } else if (iSettingItem.getItemTitle().equals(item_C6BB.getItemTitle())) {
            iSettingItem.setItemIndex(which);
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
        NotifyUI(mCanbusData, 0);
    }
}
