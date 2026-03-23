package com.hcn.autocan.dogen.soueast;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Message;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.CanRadarWindow;
import com.hcn.autocan.XBS.Nissan.XBS_NISSAN_TULE_Decoder;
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
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class DogenSoueastDecorder extends CanDataBaseDecorder {

    private IAir air_obj;
    protected CanAirWindowDisp mAirView;
    DogenSoueastCanbusData mCanbusData;

    int[][] Menu = {
            {R.drawable.can_setting, R.string.main_canset},
            {R.drawable.can_oil, R.string.main_canoil},
            {R.drawable.can_tpms, R.string.TPMS}
    };

    private ITpms front_left_tpms;
    private ITpms front_right_tpms;
    private ITpms rear_left_tpms;
    private ITpms rear_right_tpms;
    private ITpms bk_tpms;
    private ArrayList<ITpms> tpmsList = new ArrayList<>();

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    private RadarOnClick mRadarOnClick = null;

    public DogenSoueastDecorder(Context mContext) {
        super(mContext);

        mCanbusData = new DogenSoueastCanbusData();

        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);

        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);

        mDoorView = new CanDoorWindow(R.layout.door_layout);

        initSettings();

        front_left_tpms = new TPMS(mContext);
        front_right_tpms = new TPMS(mContext);
        rear_left_tpms = new TPMS(mContext);
        rear_right_tpms = new TPMS(mContext);
        bk_tpms = new TPMS(mContext);

        mRadarOnClick = new RadarOnClick();

        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl=(LinearLayout)mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl=null;
                        imgv=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                        imgv.setVisibility(View.GONE);
                        ImageButton camera_close=(ImageButton)mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        camera_close=null;

                        Button btn_temp;
                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText(R.string.panorama);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText(R.string.str_baic_front);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText(R.string.str_baic_rear);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText(R.string.str_baic_left);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText(R.string.str_baic_right);


                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setVisibility(View.INVISIBLE );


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

    private static final int DISMISS_ICON = 2;
    private static final int SHOW_DIALOG = 3;
    private static final int CHANG_BG = 1;
    Handler myHandler = new Handler() {
        public void handleMessage(Message msg) {

            switch (msg.what) {
                case CHANG_BG:

                    break;
                case DISMISS_ICON:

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
                case SHOW_DIALOG:

                    break;
            }
        };
    };

    class RadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {

            switch (v.getId()) {
                case R.id.camera_change:
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("8a0101");
                    break;
                case R.id.crtl_360_rear:
                    sendStringCmd("8a0102");
                    break;
                case R.id.crtl_360_left:
                    sendStringCmd("8a0103");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("8a0104");
                    break;
                case R.id.crtl_360_left_right:
                    sendStringCmd("8a0105");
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

    @Override
    public void RequestData() {
        byte[] pData = new byte[3];
        pData[0] = (byte) 0x90;
        pData[1] = 0x01;
        pData[2] = 0x10;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x20;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x22;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x22;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x23;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x24;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x25;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x29;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x30;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x32;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x33;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x40;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x41;
        sendCmdToCan(pData, pData.length);
        pData[2] = 0x65;
        sendCmdToCan(pData, pData.length);
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new DogenSoueastCanbusData();
        }
        return mCanbusData;
    }

    ArrayList<IMenuItem> allMenu = new ArrayList<>();

    public ArrayList<IMenuItem> getMenuItemList() {
        return allMenu;
    }

    ISettingItem itemLanguage = new SettingItem();

    ISettingItem itemAssistTurnToCapture = new SettingItem();
    String[][] strAssistTurnToCapture = {
            {getStr(R.string.close), getStr(R.string.open)},
            {"83020100", "83020101"}
    };

    ISettingItem itemAssistTurnToLight = new SettingItem();
    String[][] strAssistTurnToLight = {
            {getStr(R.string.close), getStr(R.string.open)},
            {"83020200", "83020201"}
    };

    ISettingItem itemBlindSpotWarning = new SettingItem();
    String[][] strBlindSpotWarning = {
            {getStr(R.string.close), getStr(R.string.open)},
            {"83020300", "83020301"}
    };

    ISettingItem itemDisplayWhenReversing = new SettingItem();
    String[][] strDisplayWhenReversing = {
            {getStr(R.string.reversing), getStr(R.string.panorama)},
            {"83020400", "83020401"}
    };

    ISettingItem itemLeftAndRightVideo = new SettingItem();

    ArrayList<ISettingItem> settingList_one = new ArrayList<>();
    IMenuItem menuSetting_one = new MenuItem();

    private void initSettings() {
        itemLanguage.setItemTitle(getStr(R.string.HDF1_Language));
        itemLanguage.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);
        itemLanguage.setShowValue(getStr(R.string.Chinese));

        itemAssistTurnToCapture.setItemTitle(getStr(R.string.assist_turn_capture));
        itemAssistTurnToCapture.setItemDialogStr(strAssistTurnToCapture);

        itemAssistTurnToLight.setItemTitle(getStr(R.string.assist_turn_light));
        itemAssistTurnToLight.setItemDialogStr(strAssistTurnToLight);

        itemBlindSpotWarning.setItemTitle(getStr(R.string.blind_spot_warning));
        itemBlindSpotWarning.setItemDialogStr(strBlindSpotWarning);

        itemDisplayWhenReversing.setItemTitle(getStr(R.string.display_when_reversing));
        itemDisplayWhenReversing.setItemDialogStr(strDisplayWhenReversing);

        itemLeftAndRightVideo.setItemTitle(getStr(R.string.left_and_right_video_status));
        itemLeftAndRightVideo.setShowValue(getStr(R.string.close));
        itemLeftAndRightVideo.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

        settingList_one.clear();
        settingList_one = addToSettingItem(settingList_one, itemLanguage);
        settingList_one = addToSettingItem(settingList_one, itemAssistTurnToCapture);
        settingList_one = addToSettingItem(settingList_one, itemAssistTurnToLight);
        settingList_one = addToSettingItem(settingList_one, itemBlindSpotWarning);
        settingList_one = addToSettingItem(settingList_one, itemDisplayWhenReversing);
        settingList_one = addToSettingItem(settingList_one, itemLeftAndRightVideo);

        menuSetting_one.setMenuTitle(getStr(R.string.setting_one));
        menuSetting_one.setSettingItem(settingList_one);
        allMenu = addToMenu(allMenu, menuSetting_one);
    }

    @Override
    public void callBackSetClick(ISettingItem iSettingItem, int which) {
        super.callBackSetClick(iSettingItem, which);
        if (iSettingItem.getItemTitle().equals(getStr(R.string.HDF1_Language))) {
            lauguageDialogSet();
        }
    }

    private void lauguageDialogSet() {
        AlertDialog.Builder builder =
                new AlertDialog.Builder(CanApp.GetInstance().getActivity());
        builder.setTitle(R.string.HDF1_Language);
        final String[] strings = {getStr(R.string.Chinese), getStr(R.string.ChineseTW),
                getStr(R.string.English)};

        builder.setSingleChoiceItems(strings, itemLanguage.getItemIndex(),
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        byte[] data = null;
                        data = new byte[5];
                        data[0] = (byte) 0x82;
                        data[1] = (byte) 0x03;
                        Time t = new Time();
                        t.setToNow();
                        data[2] = (byte) t.hour;
                        data[3] = (byte) t.minute;
                        data[4] = (byte) which;
                        sendCmdToCan(data, data.length);
                        dialog.cancel();
                    }
                });
        final AlertDialog dialog = builder.create();
        dialog.show();
    }

    private byte[] airArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]) {
            case 0x10:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData);
                airArr = pData;
                break;
            case 0x20:
                if ((pData[3] & 0xff) == 1) {
                    handleSWCPress(pData[2] & 0xFF);
                } else if ((pData[3] & 0xff) == 2) {
                    handleSWCContinuePress();
                } else {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x21:
                if ((pData[2] & 0xFF) != 0x08 && (pData[2] & 0xFF) != 0x09) {
                    if ((pData[3] & 0xff) == 1) {
                        handlePanelPress(pData[2] & 0xFF);
                    } else if ((pData[3] & 0xff) == 2) {
                        handleSWCContinuePress();
                    } else {
                        handleSWCRelease(mCurrentSWCKeyCode);
                    }
                } else {
                    handleKnob(pData);
                }
                break;
            case 0x22:
                ReadRearRadarInfo(pData);
                break;
            case 0x23:
                ReadFrontRadarInfo(pData, size);
                break;
            case 0x24:
                ReadDoorInfo(pData);
                break;
            case 0x25:
                ReadTpmsInfo(pData);
                break;
            case 0x29:
                ReadAngleInfo(pData);
                break;
            case 0x30:
                ReadVersionInfo(pData, size);
                break;
            case 0x32:
                ReadLanguageInfo(pData);
                break;
            case 0x33:
                ReadOilInfo(pData);
                break;
            case 0x40:
                ReadSettingInfo(pData);
                break;
            case 0x41:
                break;
            case 0x65:
                break;
        }

        NotifyUI(mCanbusData, pData[0]);
        return false;
    }

    private void ReadSettingInfo(byte[] pData) {
        itemAssistTurnToCapture.setItemIndex(Util.getData(pData[2], 7) == 0 ? 0 : 1);
        itemAssistTurnToLight.setItemIndex(Util.getData(pData[2], 6) == 0 ? 0 : 1);
        itemBlindSpotWarning.setItemIndex(Util.getData(pData[2], 5) == 0 ? 0 : 1);
        itemDisplayWhenReversing.setItemIndex(Util.getData(pData[2], 4) == 0 ? 0 : 1);

        if (pData[3] == 0x00) {
            itemLeftAndRightVideo.setShowValue(getStr(R.string.close));
        } else if (pData[3] == 0x01) {
            itemLeftAndRightVideo.setShowValue(getStr(R.string.left_video));
        } else if (pData[3] == 0x02) {
            itemLeftAndRightVideo.setShowValue(getStr(R.string.right_video));
        }

        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
    }

    private void ReadOilInfo(byte[] pData) {
        mCanbusData.m_bAvgOil = (float) (((pData[2] & 0xff) * 256 + (pData[3] & 0xff)) * 0.1);
        mCanbusData.m_bInnAge = (pData[4] & 0xff) * 256 + (pData[5] & 0xff);
        mCanbusData.m_bCandriveDistance = (pData[6] & 0xff) * 256 + (pData[7] & 0xff);
        mCanbusData.m_bMileAge =
                (pData[8] & 0xff) * 256 * 256 + (pData[9] & 0xff) * 256 + (pData[10] & 0xff);

        mCanbusData.setRefreshType(CanBaseData.CanOilType);
    }

    private void ReadLanguageInfo(byte[] pData) {
        if (pData[4] == 0x00) {
            itemLanguage.setShowValue(getStr(R.string.Chinese));
        } else if (pData[4] == 0x01) {
            itemLanguage.setShowValue(getStr(R.string.ChineseTW));
        } else if (pData[4] == 0x02) {
            itemLanguage.setShowValue(getStr(R.string.English));
        }
        mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
    }

    private void ReadVersionInfo(byte[] pData, int size) {

        String isoString = "";
        isoString = new String(pData, StandardCharsets.US_ASCII);
        isoString = isoString.substring(2, size-1);
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
    }

    private int oldeps = -1;

    private void ReadAngleInfo(byte[] pData) {

        int eps;
        int direction;
        int tmpdata = ((pData[2] & 0xFF) << 8) + (pData[3] & 0xFF);

        if (tmpdata > 0x8000) {
            direction = -1;
            eps = (int) (((tmpdata - 0x8000) * 54.0) / (0x9454 - 0x8000));
        } else {
            direction = 1;
            eps = (int) (((0x8000 - tmpdata) * 54.0) / (0x8000 - 0x6BCA));
        }
        if (eps != oldeps) {
            oldeps = eps;
            CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
        }
    }


    public ArrayList<ITpms> getTpms() {
        return tpmsList;
    }

    private void ReadTpmsInfo(byte[] pData) {
        front_left_tpms.setPressureStr((pData[2] & 0xFF) * 256 + (pData[3] & 0xFF) + " KPA");
        front_left_tpms.setTpmsIndex(MyContants.TYRE_FRONT_LEFT);
        tpmsList.add(front_left_tpms);

        front_right_tpms.setPressureStr((pData[4] & 0xFF) * 256 + (pData[5] & 0xFF) + " KPA");
        front_right_tpms.setTpmsIndex(MyContants.TYRE_FRONT_RIGHT);
        tpmsList.add(front_right_tpms);

        rear_left_tpms.setPressureStr((pData[6] & 0xFF) * 256 + (pData[7] & 0xFF) + " KPA");
        rear_left_tpms.setTpmsIndex(MyContants.TYRE_REAR_LEFT);
        tpmsList.add(rear_left_tpms);

        rear_right_tpms.setPressureStr((pData[8] & 0xFF) * 256 + (pData[9] & 0xFF) + " KPA");
        rear_right_tpms.setTpmsIndex(MyContants.TYRE_REAR_RIGHT);
        tpmsList.add(rear_right_tpms);

        bk_tpms.setPressureStr("");
        bk_tpms.setTpmsIndex(MyContants.TYRE_BK);
        tpmsList.add(bk_tpms);

        mCanbusData.setRefreshType(CanBaseData.CanTPMSType);
        NotifyUI(mCanbusData, pData[0]);
    }

    private int preCarDoor = 0;

    private void ReadDoorInfo(byte[] pData) {
        if (Util.getData(pData[2], 2, 7) != preCarDoor) {
            mDoorView.mFrontLeft = Util.getData(pData[2], 6, 6);
            mDoorView.mFrontRight = Util.getData(pData[2], 7, 7);
            mDoorView.mRearLeft = Util.getData(pData[2], 4, 4);
            mDoorView.mRearRight = Util.getData(pData[2], 5, 5);
            mDoorView.mRear = Util.getData(pData[2], 3, 3);
            mDoorView.mFront = Util.getData(pData[2], 2, 2);
            preCarDoor = Util.getData(pData[2], 2, 7);

            int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear
                    + mDoorView.mFrontLeft + mDoorView.mFrontRight
                    + mDoorView.mRearLeft + mDoorView.mRearRight;
            if (nIsHasOneOpen == 0) {
                mDoorView.HideMsg();
            } else {
                mDoorView.RefreshWithoutTimeout();
            }
        }

        mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
        NotifyUI(mCanbusData, pData[0]);
    }

    private void ReadFrontRadarInfo(byte[] pData, int size) {

        if (pData[2] == 0xff) {
            mRadarVedioView.mFrontLeft = 8;
            mRadarView.mFrontLeft = 8;
        } else {
            mRadarVedioView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
            mRadarView.mFrontLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
        }

        if (pData[3] == 0xff) {
            mRadarVedioView.mFrontMidLeft = 8;
            mRadarView.mFrontMidLeft = 8;
        } else {
            mRadarVedioView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
            mRadarView.mFrontMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
        }
        if (pData[4] == 0xff) {
            mRadarVedioView.mFrontMidRight = 8;
            mRadarView.mFrontMidRight = 8;
        } else {
            mRadarVedioView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
            mRadarView.mFrontMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
        }
        if (pData[5] == 0xff) {
            mRadarVedioView.mFrontRight = 8;
            mRadarView.mFrontRight = 8;
        } else {
            mRadarVedioView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
            mRadarView.mFrontRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
        }

        mRadarVedioView.RefreshUpdata();
        if (mRadarView.getShow() && mbackCarStatus == STOP) {
            mRadarView.RefreshUpdata();
        }

    }

    private void ReadRearRadarInfo(byte[] pData) {

        if (pData[2] == 0xff) {
            mRadarVedioView.mRearLeft = 8;
            mRadarView.mRearLeft = 8;
        } else {
            mRadarVedioView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
            mRadarView.mRearLeft = GetRadarLevel(Util.byteToInt(pData[2]), 4);
        }

        if (pData[3] == 0xff) {
            mRadarVedioView.mRearMidLeft = 8;
            mRadarView.mRearMidLeft = 8;
        } else {
            mRadarVedioView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
            mRadarView.mRearMidLeft = GetRadarLevel(Util.byteToInt(pData[3]), 4);
        }
        if (pData[4] == 0xff) {
            mRadarVedioView.mRearMidRight = 8;
            mRadarView.mRearMidRight = 8;
        } else {
            mRadarVedioView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
            mRadarView.mRearMidRight = GetRadarLevel(Util.byteToInt(pData[4]), 4);
        }
        if (pData[5] == 0xff) {
            mRadarVedioView.mRearRight = 8;
            mRadarView.mRearRight = 8;
        } else {
            mRadarVedioView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
            mRadarView.mRearRight = GetRadarLevel(Util.byteToInt(pData[5]), 4);
        }

        mRadarVedioView.RefreshUpdata();
        if (mRadarView.getShow() && mbackCarStatus == STOP) {
            mRadarView.RefreshUpdata();
        }
    }

    private int GetRadarLevel(int data, int max) {
        int level = 0;
        if (max == 3) {
            if (data == 0) {
                level = 8;
            } else if (data == 1) {
                level = 7;
            } else if (data == 2) {
                level = 4;
            }
        } else {
            if (data == 1) {
                level = 7;
            } else if (data == 2) {
                level = 5;
            } else if (data == 3) {
                level = 3;
            } else if (data == 4) {
                level = 1;
            } else {
                level = 8;
            }
        }
        return level;
    }

    private void handleKnob(byte[] pData) {
        if ((pData[2] & 0xFF) == 0x09) {
            for (int i = 0; i < (pData[3] & 0xFF); i++) {
                PerformSWCKey(OpandoraKeyIndex.KEY_VOL_ADD);
            }
        } else if ((pData[2] & 0xFF) == 0x08) {
            for (int i = 0; i < (pData[3] & 0xFF); i++) {
                PerformSWCKey(OpandoraKeyIndex.KEY_VOL_DEC);
            }
        }
    }

    private void ReadAirInfo(byte[] pData) {
        if (Util.getData(pData[3], 7, 7) == 0) {
            air_obj.cycleMode(1);
        } else {
            air_obj.cycleMode(2);
        }
        air_obj.frontDisFog(Util.getData(pData[3], 6, 6));
        air_obj.rearDisFog(Util.getData(pData[3], 5, 5));
        air_obj.windMode(dealWindMode(Util.getData(pData[3], 4, 4),
                Util.getData(pData[3], 3, 3)));
        air_obj.autoMode(Util.getData(pData[3], 2, 2));
        air_obj.AC(Util.getData(pData[3], 0, 0));

        air_obj.dual(Util.getData(pData[4], 6, 6));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[4], 0, 3));
        if (air_obj.getWind_level() > 0) {
            air_obj.airPower(1);
        } else {
            air_obj.airPower(0);
        }

        if (pData[2] == 0) {
            air_obj.setLeftTemp(getTemp(pData[5]));
            air_obj.setRightTemp(getTemp(pData[6]));
        } else {
            air_obj.setLeftTemp((pData[2] & 0xFF)
                    + getStr(R.string.hw_haval_air_level));
            air_obj.setRightTemp((pData[2] & 0xFF)
                    + getStr(R.string.hw_haval_air_level));
        }

        if (Util.isPort()) {
            mAirView.Refresh();
        } else {
            if (CanApp.air_show && air_obj.getWind_level() > 0) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }
    }

    private String getTemp(byte data) {
        String string = "";
        if (data == 1) {
            string = "Low";
        } else if (data == 57) {
            string = "HI";
        } else {
            float ltemp = 0;
            if (data > 1 && data < 57) {
                ltemp = 18 + (data / 2) * 0.5f;
            }
            if (ltemp == 0) {
                string = String.format("--", ltemp);
            } else {
                string = String.format("%.1f", ltemp);
            }
        }

        return string;
    }

    private int dealWindMode(int downData, int upData) {
        if (downData == 1 & upData == 0) {
            return MyContants.WM_DOWN;
        } else if (downData == 1 & upData == 1) {
            return MyContants.WM_PARALLEL_DOWN;
        } else if (downData == 0 & upData == 1) {
            return MyContants.WM_PARALLEL;
        }
        return 0;
    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }

    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        } else if (imageID == R.drawable.can_oil) {
            canActivity.switchFragment(DogenSoueastOilFragment.class.getName());
        } else if (imageID == R.drawable.can_tpms) {
            canActivity.switchFragment(TpmsFragment.class.getName());
        }
    }


    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    public void handlePanelPress(int keycode) {
        mbSWCLongPress = false;
        mSWCKeyIntervalTime = System.currentTimeMillis();
        mHandler.removeMessages(SWC_LONG_PRESS);
        switch (keycode) {
            case 0x01:
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x02:
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
                break;
            case 0x03:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_AUDIO;
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
        }

    }

    @Override
    public void handleSWCPress(int keycode) {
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
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            case 0x09:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x21:// F1
                break;
            case 0x22:// F2
                break;
            case 0x23:// F3
                break;
            case 0x24:// F4
                break;
            case 0x25:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x26:// help
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
                break;
            case 0x31:
                if (mbackCarStatus == STOP) {
                    handle360Video(true);
                }else if (mbackCarStatus == START) {
                    handle360Video(false);
                }
                mCurrentSWCKeyCode = 0;
                break;

        }

    }

    @Override
    public void handleSWCRelease(int keycode) {
        if (mCurrentSWCKeyCode == 0) {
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
    }

    @Override
    public void HandleCanbusMessage(Message msg) {

    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode,
                             int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle,
                             String mAlbum, String mArtist, String mDisplayname, int mHour,
                             int mMinute, int mSecond) {

    }

    @Override
    public boolean RadioInfo() {
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    private int mCurMinute = -1;

    public void TimeChangCallBack() {
        Time t = new Time();
        t.setToNow();
        if (mCurMinute != t.minute) {
            mCurMinute = t.minute;
            SendData(CanDataBaseDecorder.canBusSendTimeSetData, 0, 0);
        }
    }

    @Override
    public synchronized boolean SendData(int wParam, int lParamH, int lParamL) {
        switch (wParam) {
            case canBusSendTimeSetData:
                byte[] pData = new byte[5];
                pData[0] = (byte) 0x82;
                pData[1] = (byte) 0x03;
                Time t = new Time();
                t.setToNow();
                pData[2] = (byte) t.hour;
                pData[3] = (byte) t.minute;
                pData[4] = (byte) mCanbusData.m_bLanguage;
                sendCmdToCan(pData, pData.length);
                break;
        }
        return super.SendData(wParam, lParamH, lParamL);
    }
}
