package com.hcn.autocan.luzheng.swm;

import static android.carsource.McuConstant.K_MUTE;
import static android.carsource.McuConstant.K_POWER;

import android.content.Context;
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
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.bnr.VM_MQB.Bnr_VW_MQBGolf_InfoFragment;
import com.hcn.autocan.bnr.VM_MQB.Decoder_Bnr_MQB;
import com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.common.CallbackConstant;
import com.hcn.common.OpandoraKeyIndex;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * @Author: yuhaifeng
 * @Describe:路征华晨斯威X7串口通讯协议 V1.0
 * @Time: 2023/02/04
 */
public class Decoder_Luzheng_X7 extends CanDataBaseDecorder {

    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;

    private FrontRadarWindow mFrontRadarView = null;
    private CanRadarVedioWindow.RadarOnClick mRadarOnClick = null;
    private LinearLayout layout_360_ctrl = null;
    private ImageButton imgv = null;

    int[][] menu = {
            {R.drawable.can_air, R.string.main_carAir},
            {R.drawable.can_info, R.string.main_carinfo},
    };

    int[] AIR_INVISIBLE_ID = {
            R.id.air_set_ion,
            R.id.air_set_wind_up_down,
            R.id.air_set_wind_pall_down,
            R.id.air_set_fornt_heat,
            R.id.air_set_left_chair_wind,
            R.id.air_set_right_chair_wind,
            R.id.air_set_back_heat,
            R.id.air_set_dual,
            R.id.air_set_wind_up,
            R.id.air_set_wind_down,
            R.id.air_set_wind_palle,
            R.id.air_set_ac_max,
    };
    int[] VISIBLE_ID = {
            R.id.air_set_fornt_heat,
            R.id.air_set_wind_mode,
    };

    float step = 0.5f;

    int old_door_data;
    private String TAG = MyContants.TAG + "Luzheng Ford-->";
    private CanBaseData mCanbusData;
    private IAir air_obj;
    private byte[] carinfoArr = null;
    private byte[] airArr = null;
    private int flag_rear = 0;

    private int press_type = -1;
    private int release_type = -1;

    public Decoder_Luzheng_X7(Context mContext) {
        super(mContext);

        air_obj = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mRadarView = new CanRadarWindow(R.layout.radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        mCanbusData = getCanbusData();
        mRadarOnClick = new LZX7OnClick();
        mRadarVedioView.setRadarOnClick(mRadarOnClick);

        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
        air_obj.setVisibleID(VISIBLE_ID);

        mRadarVedioView.setRadarOnClick(mRadarOnClick);

        mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                Log.i(TAG, "touch");
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);

                        Button btn_temp;
                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText(R.string.hw_qic_front);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText(R.string.hw_qic_rear);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText(R.string.hw_qic_left);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText(R.string.hw_qic_right);

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText("3D SWITCH");

                        btn_temp=( Button)mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
                        btn_temp.setVisibility(View.VISIBLE );
                        btn_temp.setText(getStr(R.string.single_backcar_view));

                        layout_360_ctrl.setVisibility(View.VISIBLE);
                        layout_360_ctrl = null;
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

    //全景界面触摸显示延时
    private static final int DIALOG_SHOW = 1;
    private static final int DISMISS_ICON = 2;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DIALOG_SHOW:
                break;
            case DISMISS_ICON:
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;
                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                break;
        }
    }

    private boolean is3D = false;
    private boolean backViewFlag = false;
    class LZX7OnClick implements CanRadarVedioWindow.RadarOnClick {
        @Override
        public void OnClick(View v, int value, boolean fromUser) {
            // TODO Auto-generated method stub
            switch (v.getId()) {
                case R.id.camera_change:
                    break;
                case R.id.crtl_360_front:
                    sendStringCmd("C6021902");
                    break;
                case R.id.crtl_360_rear:  //侧边模式
                    sendStringCmd("C6021903");
                    break;
                case R.id.crtl_360_left: //俯视模式
                    sendStringCmd("C6021904");
                    break;
                case R.id.crtl_360_right:
                    sendStringCmd("C6021905");
                    break;
                case R.id.crtl_360_left_right: //3D 开关
                    if( is3D ) {
                        is3D = false;
                        sendStringCmd("C6021907");
                    }else {
                        is3D = true;
                        sendStringCmd("C6021906");
                    }
                    break;
                case R.id.crtl_360_vision_set:
                    if( backViewFlag ) {
                        backViewFlag = false;
                        sendStringCmd("C602190B");
                    }else {
                        backViewFlag = true;
                        sendStringCmd("C602190A");
                    }
                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    @Override
    public CanBaseData getCanbusData() {
        if (mCanbusData == null) {
            mCanbusData = new CanBaseData() {
            };
        }
        return mCanbusData;
    }

    @Override
    public int[][] getMainMenuItemData() {
        return menu;
    }

    @Override
    public void RequestData() {
        sendStringCmd("810101");
    }

    @Override
    public boolean ParseData(byte[] pData, int size) {
        switch (pData[0]) {
            case 0x02:
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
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
            case 0x04:
            case 0x05:
                ReadRadarInfo(pData, size);
                break;
            case 0x06:
                ReadDoorInfo(pData, size);
                break;
            case 0x0A:
                readAngleInfo(pData, size);
                break;
            case (byte) 0x7F:
                ReadVersionInfo(pData, size);
                break;
            case (byte) 0x35:
                readCarInfo(pData,size);
                break;
        }
        return false;
    }

    ArrayList<ICarInfoItem> myCarInfoList =null;
    @Override
    public ArrayList<ICarInfoItem> getCarInfoList() {
        return myCarInfoList;
    }
    ICarInfoItem itemSpeed = new CarInfoItem();
    ICarInfoItem itemRotation = new CarInfoItem();
    ICarInfoItem itemTotalMiles = new CarInfoItem();

    private void readCarInfo(byte[] pData, int size){

        if(myCarInfoList==null) {
            myCarInfoList=new ArrayList<ICarInfoItem>();
        }

        itemSpeed.setTitle(getStr(R.string.hw_cq_speed));
        itemSpeed.setValue( (pData[3] & 0xff) + getStr(R.string.bnr_jp_unit_kmh));
        if(!myCarInfoList.contains(itemSpeed)){
            myCarInfoList.add(itemSpeed);
        }

        itemRotation.setTitle(getStr(R.string.hw_cq_rotation));
        itemRotation.setValue(Util.get2byteToInt(pData[6], pData[7]) + getStr(R.string.str_rpm));
        if(!myCarInfoList.contains(itemRotation)){
            myCarInfoList.add(itemRotation);
        }

        itemTotalMiles.setTitle(getStr(R.string.hw_jac_sum_mile));
        itemTotalMiles.setValue(Util.get4byteToInt(pData[9], pData[10],pData[11],pData[12]) + getStr(R.string.km));
        if(!myCarInfoList.contains(itemTotalMiles)){
            myCarInfoList.add(itemTotalMiles);
        }

        mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void handleSWCRelease(int keycode) {
        if (mCurrentSWCKeyCode == 0 || this.press_type != release_type) {
            return;
        }

        if (!mbSWCLongPress) {
            if (mCurrentSWCKeyCode == K_POWER) {
                PerformSWCKey(K_MUTE);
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
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex, int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname, int mHour, int mMinute, int mSecond) {
        byte[] title_arr = new byte[8];
        title_arr[0] = (byte) 0xc3;
        title_arr[1] = 0x06;
        title_arr[2] = 0x10;
        title_arr[3] = 0x00;
        title_arr[4] = (byte)mCurrentIndex;
        title_arr[5] = 0;

        sendCmdToCan(title_arr, title_arr.length);
        title_arr = null;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {

    }

    @Override
    public void eqBalanceInfoChang() {

    }

    private void ReadCarInfo(byte[] pData, int size) {
        // 方控
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 2) {
            handleSWCContinuePress();
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }
    }

    @Override
    public void handleSWCPress(int keycode) {
        if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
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
            case 0x0B:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x04:
            case 0x0A:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x05:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                break;
            case 0x06:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
            case 0x08:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x09:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x0D:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
                break;
            case 0x19:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
                break;
            default:
                mCurrentSWCKeyCode = 0;
                break;
        }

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
            case OpandoraKeyIndex.KEY_MODE:// 长按切源为进设置
                PerformSWCKey(OpandoraKeyIndex.KEY_MENU);
                break;
            case Besturn16B50Decoder.SHORT_PRESS_RPT:// 长按RPT进导航
                PerformSWCKey(OpandoraKeyIndex.KEY_NAV);
                break;
            case OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP://语音长按接电话
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL) {
                    PerformSWCKey(OpandoraKeyIndex.KEY_CALL_OFF);
                } else {
                    PerformSWCKey(OpandoraKeyIndex.KEY_CALL_ON);
                }
                break;
            default:
                break;
        }
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    @Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if(canActivity == null){
            return;
        }
        if (imageID == R.drawable.can_air) {
            canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
        } else if (imageID == R.drawable.can_info) {
            canActivity.switchFragment(CarInfoUIFragment.class.getName());
        }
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

    private void ReadAirInfo(byte[] pData, int size) {

        air_obj.airPower(Util.getData(pData[2], 7, 7));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(1);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(2);
        }
        air_obj.autoMode(Util.getData(pData[2], 4));
        air_obj.frontDisFog(Util.getData(pData[2], 1));
        air_obj.rearDisFog(Util.getData(pData[2], 0));
        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));

        step = 0.5f;

        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LO");
        } else if ((pData[4] & 0xFF) == 0xFF) {
            air_obj.setLeftTemp("HI");
        } else if ((pData[4] & 0xFF) == 0x7F) {
            air_obj.setLeftTemp("--");
        } else {
            float temp = (pData[4] & 0xff) * 0.5f;
            air_obj.setLeftTemp( temp + getStr(R.string.Centigrade) );
        }

        if ((pData[5] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LO");
        } else if ((pData[5] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else if ((pData[5] & 0xFF) == 0x7F) {
            air_obj.setRightTemp("--");
        } else {
            float temp = (pData[5] & 0xff) * 0.5f;
            air_obj.setRightTemp( temp + getStr(R.string.Centigrade) );
        }

        if(Util.isPort()){
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() >= 0)
                    && CanApp.air_show ) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
        }else{
            if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0)
                    && CanApp.air_show ) {
                mAirView.Refresh();
            } else {
                if (mAirView.getShow()) {
                    mAirView.HideMsg();
                }
            }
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

    private void ReadRadarInfo(byte[] pData, int size) {

        if (pData[0] == 0x04) {
            //后雷达
            mRadarVedioView.mRearLeft = getRadarLevel(pData[2],4);
            mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3],4);
            mRadarVedioView.mRearMidRight = getRadarLevel(pData[4],4);
            mRadarVedioView.mRearRight = getRadarLevel(pData[5],4);
            mFrontRadarView.mRearLeft = getRadarLevel(pData[2],4);
            mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3],4);
            mFrontRadarView.mRearMidRight = getRadarLevel(pData[4],4);
            mFrontRadarView.mRearRight = getRadarLevel(pData[5],4);
        }
        //前雷达
        if (pData[0] == 0x05) {
            mRadarVedioView.mFrontLeft = getRadarLevel(pData[2],4);
            mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3],4);
            mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4],4);
            mRadarVedioView.mFrontRight = getRadarLevel(pData[5],4);
            mRadarVedioView.mFrontLeftWide = getRadarLevel(pData[7],4);
            mRadarVedioView.mFrontRightWide = getRadarLevel(pData[6],4);

            mFrontRadarView.mFrontLeft = getRadarLevel(pData[2],4);
            mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3],4);
            mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4],4);
            mFrontRadarView.mFrontRight = getRadarLevel(pData[5],4);
        }
        if (mRadarVedioView.getShow()) {
            mRadarVedioView.RefreshUpdata();
        } else {
            if (mFrontRadarView.getShow()) {
                mFrontRadarView.RefreshUpdata();
            }
        }
    }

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
                if (radarData < 8) {
                    level_temp = 8 - radarData;
                }
                break;
        }

        return level_temp;
    }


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
        isoString = new String(data, StandardCharsets.ISO_8859_1);
        Log.i(TAG, "version " + isoString);
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * 0到54 范围 -1 右 1 左 右视不显示轨迹
     *
     * @param
     */
    private void readAngleInfo(byte[] pData, int size) {
        int eps = 0;
        int direction = 0;
        eps = Util.get2byteToInt(pData[4], pData[3]);
        if (Util.getData(pData[2], 0) == 1) {
            direction = 1;
        } else {
            direction = -1;
        }
        eps = eps / 8;
        if (eps > 54) {
            eps = 54;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

    @Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0xC6;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = (byte) 0x18;
        switch (v.getId()) {
            case R.id.air_set_left_t_add:
            case R.id.air_set_right_t_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x01;
                }
                break;
            case R.id.air_set_left_t_dec:
            case R.id.air_set_right_t_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x02;
                }
                break;
            case R.id.air_set_fan_add:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x05;
                }
                break;
            case R.id.air_set_fan_dec:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x06;
                }
                break;
            case R.id.air_set_air_off_on:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x07;
                }
                break;
            case R.id.air_set_ac:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x0A;
                }
                break;
            case R.id.air_set_cycle_btn:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x0B;
                }
                break;

            case R.id.air_set_auto:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x0C;
                }
                break;
            case R.id.air_set_fornt_heat:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x0D;
                }
                break;
            case R.id.air_set_wind_mode:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    cmdByte[3] = 0x00;
                } else if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    cmdByte[3] = 0x19;
                }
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
    int old_minute = -1;
    private void sendTimeInfo() {
        time = new Time();
        time.setToNow();

        if(old_minute==time.minute) {
            time=null;
            return;
        }

        byte[] srcCmd = new byte[8];
        for (int index = 0; index < srcCmd.length; index++) {
            srcCmd[index] = 0x00;
        }
        srcCmd[0] = (byte) 0xC6;
        srcCmd[1] = (byte) 0x06;
        srcCmd[2] = (byte) 0x01;
        srcCmd[3] = (byte) (time.year - 2000);
        srcCmd[4] = (byte) (time.month + 1);
        srcCmd[5] = (byte) time.monthDay;
        srcCmd[6] = (byte) time.hour;
        srcCmd[7] = (byte) time.minute;

        old_minute=time.minute;
        sendCmdToCan(srcCmd, srcCmd.length);
        srcCmd = null;
        time = null;
    }

    @Override
    public void ModeChangCallBack(int arg0, String arg1) {
    }

    @Override
    public boolean RadioInfo() {
        byte[] data = new byte[6];
        data[0] = (byte) 0xC2;
        data[1] = 0x04;

        if(RadioInfoData.RadioInfo_band == 0
        || RadioInfoData.RadioInfo_band == 1
        || RadioInfoData.RadioInfo_band == 2){//FM
            data[2] = 0x00;
        }else if(RadioInfoData.RadioInfo_band == 3
        || RadioInfoData.RadioInfo_band == 4){//AM
            data[2] = 0x10;
        }

        data[3] = (byte) RadioInfoData.RadioInfo_Freq;
        data[4] = (byte) (RadioInfoData.RadioInfo_Freq>>8);
        data[5] = (byte) RadioInfoData.RadioInfo_FreqNum;
        sendCmdToCan(data, data.length);
        return false;
    }


}
