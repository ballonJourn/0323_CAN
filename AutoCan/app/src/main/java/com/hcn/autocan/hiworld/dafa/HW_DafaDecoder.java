package com.hcn.autocan.hiworld.dafa;

import static android.carsource.McuConstant.K_AUX_IN;
import static android.carsource.McuConstant.K_BAND;
import static android.carsource.McuConstant.K_MUSIC;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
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
import com.hcn.autocan.View.CanMessageWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.raise.honda.Decoder_Raise_Honda;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.Util;

import java.util.ArrayList;

public class HW_DafaDecoder extends CanDataBaseDecorder {

    CanBaseData mCanbusData = null;
    CanMessageWindow nCanMessageWindow = null;

    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private Context mContext;

    int[][] Menu = {

    };
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;
    private int mCurSource = CanDataBaseDecorder.POWER_OFF;
    private Button btn_front, btn_rear, btn_left, btn_left_right, btn_right;

    public HW_DafaDecoder(Context mContext) {
        super(mContext);
        this.mContext = mContext;
        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        //
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mCanbusData = new CanBaseData() {
        };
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
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setTextSize(18);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                R.id.crtl_360_rear);
                        btn_temp.setTextSize(18);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                R.id.crtl_360_left);
                        btn_temp.setTextSize(18);
                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(
                                R.id.crtl_360_left_right);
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

        btn_left_right = (Button) mRadarVedioView.getLayout().findViewById(
                R.id.crtl_360_left_right);

        btn_right = (Button) mRadarVedioView.getLayout().findViewById(
                R.id.crtl_360_right);

        btn_front.setText(R.string.CameraMode_side_OFF);
        btn_rear.setText(R.string.CameraMode_Entire_Perimeter_OFF);
        btn_left.setText(R.string.CameraMode_Wide_OFF);
        btn_left_right.setText(R.string.Guiding_Line_Fixed_OFF);
        btn_right.setText(R.string.Guiding_Line_Prediction_OFF);
    }

    @Override
    public void RequestData() {

    }

    class ChangAnRadarOnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            byte[] cmdArr = new byte[4];
            for (int i = 0; i < cmdArr.length; i++) {
                cmdArr[i] = 0x00;
            }
            cmdArr[0] = (byte) 0x02;
            cmdArr[1] = (byte) 0xFD;
            switch (v.getId()) {
                case R.id.camera_change:

                    break;
                case R.id.crtl_360_front:
                    if (((Button) v).getText().toString().equals(getStr(R.string.CameraMode_side_OFF))) {
                        cmdArr[2] = (byte) 0x02;
                        cmdArr[3] = 0x01;
                    } else if (((Button) v).getText().toString().equals(getStr(R.string.CameraMode_side_ON))) {
                        cmdArr[2] = (byte) 0x02;
                        cmdArr[3] = 0x00;
                    }
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_rear:
                    if (((Button) v).getText().toString().equals(getStr(R.string.CameraMode_Entire_Perimeter_OFF))) {
                        cmdArr[2] = (byte) 0x03;
                        cmdArr[3] = 0x01;
                    } else if (((Button) v).getText().toString().equals(getStr(R.string.CameraMode_Entire_Perimeter_ON))) {
                        cmdArr[2] = (byte) 0x03;
                        cmdArr[3] = 0x00;
                    }
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_left:

                    if (((Button) v).getText().toString().equals(getStr(R.string.CameraMode_Wide_OFF))) {
                        cmdArr[2] = (byte) 0x04;
                        cmdArr[3] = 0x01;
                    } else if (((Button) v).getText().toString().equals(getStr(R.string.CameraMode_Wide_ON))) {
                        cmdArr[2] = (byte) 0x04;
                        cmdArr[3] = 0x00;
                    }
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_left_right:
                    if (((Button) v).getText().toString().equals(getStr(R.string.Guiding_Line_Fixed_OFF))) {
                        cmdArr[2] = (byte) 0x05;
                        cmdArr[3] = 0x01;
                    } else if (((Button) v).getText().toString().equals(getStr(R.string.Guiding_Line_Fixed_ON))) {
                        cmdArr[2] = (byte) 0x05;
                        cmdArr[3] = 0x00;
                    }
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.crtl_360_right:
                    if (((Button) v).getText().toString().equals(getStr(R.string.Guiding_Line_Prediction_OFF))) {
                        cmdArr[2] = (byte) 0x06;
                        cmdArr[3] = 0x01;
                    } else if (((Button) v).getText().toString().equals(getStr(R.string.Guiding_Line_Prediction_ON))) {
                        cmdArr[2] = (byte) 0x06;
                        cmdArr[3] = 0x00;
                    }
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
                break;
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new CanBaseData() {
            }
            ;
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        return Menu;
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null) {
            return;
        }
        if (imageID == R.drawable.can_setting) {
            canActivity.switchFragment(HW_SettingFragmet.class.getName());
        }
        if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
        if (imageID == R.drawable.can_air_set) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        }
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[1] & 0xFF) {
            case 0x11:
                ReadAngleInfo(pData, size);
                break;
            case 0x41:
                readRearRadar(pData);
                break;
            case 0xF0:
                updateVersionInfo(mCanbusData, pData, size);
                break;
            case 0xE8: //原车屏信息
                readScreenInfo(pData);
                break;
            default:
                break;
        }
        return false;
    }

    private void readScreenInfo(byte[] pData) {
        if (Util.getData(pData[2], 1) == 1) {
            btn_right.setText(R.string.Guiding_Line_Prediction_ON);
        } else {
            btn_right.setText(R.string.Guiding_Line_Prediction_OFF);
        }
        if (Util.getData(pData[2], 0) == 1) {
            btn_left_right.setText(R.string.Guiding_Line_Fixed_ON);
        } else {
            btn_left_right.setText(R.string.Guiding_Line_Fixed_OFF);
        }

        if (Util.get1byteToShort(pData[3]) == 1) {
            btn_front.setText(R.string.CameraMode_side_ON);
            btn_rear.setText(R.string.CameraMode_Entire_Perimeter_OFF);
            btn_left.setText(R.string.CameraMode_Wide_OFF);
        } else if (Util.get1byteToShort(pData[3]) == 2) {
            btn_front.setText(R.string.CameraMode_side_OFF);
            btn_rear.setText(R.string.CameraMode_Entire_Perimeter_ON);
            btn_left.setText(R.string.CameraMode_Wide_OFF);
        } else if (Util.get1byteToShort(pData[3]) == 3) {
            btn_front.setText(R.string.CameraMode_side_OFF);
            btn_rear.setText(R.string.CameraMode_Entire_Perimeter_OFF);
            btn_left.setText(R.string.CameraMode_Wide_ON);
        } else if (Util.get1byteToShort(pData[3]) == 0) {
            btn_front.setText(R.string.CameraMode_side_OFF);
            btn_rear.setText(R.string.CameraMode_Entire_Perimeter_OFF);
            btn_left.setText(R.string.CameraMode_Wide_OFF);
        }

    }


    @Override
    public void handleSWCPress(int keycode) {

    }

    @Override
    public void handleSWCRelease(int keycode) {

    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *
     * @param pData
     */
    private void ReadAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        short tmpdata = (short) Util.get2byteToInt(pData[8], pData[9]);
        // short tmpdata = 100;
        int tag = Util.getData(pData[8], 7);
        if (tag == 1) {
            direction = -1;
            tmpdata = (short) (65536 - tmpdata);
            eps = (int) ((tmpdata * 54.0) / 540);
        } else {
            direction = 1;
            eps = (int) ((tmpdata * 54.0) / 540);
        }

        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//

    }


    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {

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

    //空调相关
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

    private byte[] radarArr = null;

    private void readRearRadar(byte[] pData) {
        if (!Util.checkDiff(pData, radarArr, pData[0], 2)) {
            return;
        }
        radarArr = pData;

        mRadarVedioView.mRearLeft = getRadarLevel(pData[2]);
        mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3]);
        mRadarVedioView.mRearMidRight = getRadarLevel(pData[4]);
        mRadarVedioView.mRearRight = getRadarLevel(pData[5]);
        mRadarVedioView.mFrontLeft = getRadarLevel(pData[6]);
        mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[7]);
        mRadarVedioView.mFrontMidRight = getRadarLevel(pData[8]);
        mRadarVedioView.mFrontRight = getRadarLevel(pData[9]);
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        }
    }

    // 1: 紅2 黃3 。藍2。
    // 2: 紅2 黃3 。藍1。
    // 3: 紅2 黃3 。
    // 4: 紅2 黃2 。
    // 5: 紅2 黃1 。
    // 6: 紅2
    // 7: 紅1
    // 8: 無
    private int getRadarLevel(int data) {
        int result = 8;
        if (data == 1) {
            result = 7;
        } else if (data == 2) {
            result = 5;
        } else if (data == 3) {
            result = 3;
        } else if (data == 4) {
            result = 1;
        } else if (data == 0xFF) {
            result = 8;
        }
        return result;
    }


    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
    }

}
