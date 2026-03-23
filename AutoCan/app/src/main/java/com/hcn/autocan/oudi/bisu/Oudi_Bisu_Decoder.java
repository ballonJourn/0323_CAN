/**
 *
 */
package com.hcn.autocan.oudi.bisu;

import java.io.UnsupportedEncodingException;

import com.hcn.common.*;
import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnTouch;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.util.Util;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

/**
 * @author lhr
 *2018-08-24
 */
public class Oudi_Bisu_Decoder extends CanDataBaseDecorder {

    /**
     * @param mContext
     */
    String TAG = MyContants.TAG + "bisu->";
    int[][] Menu = {
            //{ R.drawable.can_setting, R.string.main_canset },
            //{ R.drawable.can_tpms, R.string.TPMS },
            //{ R.drawable.can_power_n, R.string. main_power },
    };
    private FrontRadarWindow mFrontRadarView = null;
    protected CanAirWindowDisp mAirView = null;
    protected CanAirWindowDisp mAirView_rear = null;
    private Oudi_Bisu_Data mCanbusData;
    private IAir air_obj;
    private IAir air_obj_rear;
    private RadarOnClick mRadarOnClick = null;


    public Oudi_Bisu_Decoder(Context mContext) {
        super(mContext);
        // TODO Auto-generated constructor stub
        mCanbusData = (Oudi_Bisu_Data) getCanbusData();

        air_obj = new AIR();
        air_obj_rear = new AIR();
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        mDoorView = new CanDoorWindow(R.layout.door_layout);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);

        mRadarOnClick = new ChangAnRadarOnClick();

        mRadarVedioView.setRadarOnClick(mRadarOnClick);
        mRadarVedioView.setRadarOnTouch(new RadarOnTouch() {
            @Override
            public void OnTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                        if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_BISU_T5) {
                            layout_360_ctrl.setVisibility(View.VISIBLE);
                        }else {
                            layout_360_ctrl.setVisibility(View.GONE);
                        }
                        layout_360_ctrl = null;
                        ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                        camera_close.setVisibility(View.VISIBLE);
                        camera_close = null;

                        Button btn_temp;

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
                        btn_temp.setText(getStr(R.string.JAC_2D_3D));
                        btn_temp.setVisibility(View.VISIBLE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_front);
                        btn_temp.setVisibility(View.VISIBLE);
                        btn_temp.setText(R.string.str_baic_front);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_rear);
                        btn_temp.setText(R.string.str_baic_rear);
                        btn_temp.setVisibility(View.VISIBLE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left);
                        btn_temp.setText(R.string.str_baic_left);
                        btn_temp.setVisibility(View.VISIBLE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_right);
                        btn_temp.setText(R.string.str_baic_right);
                        btn_temp.setVisibility(View.VISIBLE);

                        btn_temp = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_vision_set);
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

    @Override
    public void RequestData() {
        // TODO Auto-generated method stub
        sendStringCmd("90027F00");
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new Oudi_Bisu_Data();
            return mCanbusData;
        }
        return mCanbusData;
    }

    private byte[] airArr = null;
    private int rear_air_data = -1;
    private byte[] pannelArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x20:
                ReadKeyInfo(pData, size);
                break;
            case 0x21:
                if (!Util.checkDiff(pData, pannelArr, pData[0], 2)) {
                    return false;
                }
                release_type = 2;
                if ((pData[3] & 0xff) == 1) {
                    press_type = 2;
                    panelClick(pData[2] & 0xFF);
                } else if ((pData[3] & 0xff) == 0) {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                pannelArr = pData;
                break;
            case 0x22:
                ReadRearRadar(pData, size);
                break;
            case 0x23:
                ReadFrontRadar(pData, size);
                break;
            case 0x24:
                ReadDoorInfo(pData, size);
                break;
//		case 0x25:
//			ReadRadarMute(pData, size);
//			break;
            case 0x25:
                if (!Util.checkDiff(pData, airArr, pData[0], 2)) {
                    return false;
                }
                if (rear_air_data != pData[7]) {
                    ReadAirInfoRear(pData, size);
                    rear_air_data = pData[7];
                } else {
                    ReadAirInfo(pData, size);
                }
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x29:
                readAngleInfo(pData);
                break;
            case 0x30:
                ReadVersionInfo(pData, size);
                break;
            case 0x26:
                readRadarInfo(pData, size);
                break;

        }
        return false;
    }

    private void ReadRadarMute(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mCanbusData.setRadar_mute(Util.getData(pData[2], 0, 0));
        //刷新UI
        mHandler.sendEmptyMessage(MUTE_STATE);
    }

    /**
     * 0到54 范围
     * -1 右
     * 1 左
     * @param pData
     */
    private void readAngleInfo(byte[] pData) {

        int eps = pData[2] * 256 + pData[3];

        int direction = 1;
        if (Util.getData(pData[2], 7, 7) == 1) {
            direction = -1;
            eps = -eps / 100;
        } else {
            eps = Util.get2byteToInt(pData[2], pData[3]);
            direction = 1;
            eps = eps / 100;
        }
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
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

    //1:  紅2 黃3 。藍2。
    //2:  紅2 黃3 。藍1。
    //3  :紅2 黃3 。
    //4:  紅2 黃2 。
    //5:  紅2  黃1 。
    //6:  紅2
    //7:  紅1
    //8:  無
    private int getRadarLevel(int data) {
        int radarData = 0;
        radarData = data & 0xff;
        int level = 0;
        if (radarData == 1) {
            level = 7;
        } else if (radarData == 2) {
            level = 4;
        } else if (radarData == 3) {
            level = 2;
        } else if (radarData == 4) {
            level = 1;
        } else {
            level = 8;
        }
        return level;
    }


    /**
     * @param pData
     * @param size
     */
    private void ReadKeyInfo(byte[] pData, int size) {
        release_type = 1;
        if ((pData[3] & 0xff) == 1) {
            press_type = 1;
            handleSWCPress(pData[2] & 0xFF);
        } else if ((pData[3] & 0xff) == 0) {
            handleSWCRelease(mCurrentSWCKeyCode);
        }

    }

    private void ReadAirInfo(byte[] pData, int size) {
        air_obj.airPower(Util.getData(pData[2], 7, 7));
        air_obj.AC(Util.getData(pData[2], 6, 6));
        if (Util.getData(pData[2], 5, 5) == 0) {
            air_obj.cycleMode(2);
        } else if (Util.getData(pData[2], 5, 5) == 1) {
            air_obj.cycleMode(1);
        }
        air_obj.autoMode(Util.getData(pData[2], 3, 3));

        air_obj.windMode(dealWindMode(Util.getData(pData[3], 5, 7)));
        air_obj.windLevelMax(7);
        air_obj.windLevel(Util.getData(pData[3], 0, 3));
        int tempUnit = Util.getData(pData[6], 0, 0);

        if ((pData[4] & 0xFF) == 0x00) {
            air_obj.setLeftTemp("LOW");
        } else if ((pData[4] & 0xFF) == 0x1F) {
            air_obj.setLeftTemp("HI");
        } else {
            if (tempUnit == 1) {
                air_obj.setLeftTemp("" + ((pData[4] & 0xFF) + 59) + "℉");
            } else {
                if (pData[4] >= 0x20 && pData[4] <= 0x24) {
                    air_obj.setLeftTemp("" + ((pData[4] & 0xFF) - 2) +"℃");
                } else {
                    float temp = (float) (15.5f + (pData[4] * 0.5f));
                    air_obj.setLeftTemp(temp + "℃");
                }
            }
        }

        if ((pData[6] & 0xFF) == 0x00) {
            air_obj.setRightTemp("LOW");
        } else if ((pData[6] & 0xFF) == 0xFF) {
            air_obj.setRightTemp("HI");
        } else {
            if (tempUnit == 1) {
                air_obj.setRightTemp("" + ((pData[4] & 0xFF) + 59) + "℉");
            } else {
                if (pData[4] >= 0x20 && pData[4] <= 0x24) {
                    air_obj.setRightTemp("" + ((pData[4] & 0xFF) - 2) + "℃");
                } else {
                    float temp = (float) (15.5f + (pData[4] * 0.5f));
                    air_obj.setRightTemp(temp + "℃");
                }
            }
        }
        air_obj.rearDisFog(Util.getData(pData[6], 6, 6));
        air_obj.frontDisFog(Util.getData(pData[6], 7, 7));
        if (CanApp.air_show) {
            mAirView.Refresh();
        } else {
            if (mAirView.getShow()) {
                mAirView.HideMsg();
            }
        }
    }

    private void ReadAirInfoRear(byte[] pData, int size) {
        try {
            air_obj_rear.windLevelMax(3);
            air_obj_rear.windLevel(Util.getData(pData[7], 0, 3));
            if (air_obj_rear.getWind_level() > 0) {
                air_obj_rear.airPower(1);
            } else {
                air_obj_rear.airPower(0);
            }
            if (CanApp.air_show &&
                    (air_obj_rear.getPowerFlag() == 1 || air_obj_rear.getWind_level() > 0)) {
                mAirView_rear.Refresh();
            } else {
                mAirView_rear.HideMsg();
            }
        } catch (Exception e) {
            Log.i(TAG, "air " + e.getMessage());
        }

    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x01:
                return MyContants.WM_PARALLEL;
            case 0x02:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x3:
                return MyContants.WM_DOWN;
            case 0x04:
                return MyContants.WM_UP_DOWN;
            case 0x05:
                return MyContants.WM_UP;
            case 0x06:
                return MyContants.WM_UP_PARALLEL;
            case 0x07:
                return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return 0;
    }

    /**
     * @param pData
     * @param size
     */
    private void ReadVersionInfo(byte[] pData, int size) {
        byte[] data = new byte[size];
        for (int i = 0; i < size - 2; i++) {
            data[i] = pData[i + 2];
        }
        String isoString = "";
        try {
            isoString = new String(data, "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        mCanbusData.CanVersion = isoString;
        mCanbusData.setRefreshType(CanBaseData.CanVersionType);
        NotifyUI(mCanbusData, pData[1]);
    }

    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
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
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        if (AccOn == 0) {
            old_door_data = 0;
        }
    }

    @Override
    public int[][] getMainMenuItemData() {
        // TODO Auto-generated method stub

        return Menu;
    }

    public void goToOffset(int counter, int keyCode) {
        for (int i = 0; i < counter; i++) {
            PerformSWCKey(keyCode);
        }
    }

	private void panelClick(int keycode) {
		// TODO Auto-generated method stub
		if(mCurrentSWCKeyCode != 0
				||mbSWCLongPress==true){
			return;
		}

		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);

		switch(keycode){
			case 0x01:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x02:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x03:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x04:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x05:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x06:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x07:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x08:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x09:
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x10:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
			case 0x11:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
                mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
				break;
            case 0x12:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_BAND;
                break;
            case 0x13:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                break;
            case 0x14:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                break;
            case 0x15:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_SETTINGS;
                break;
            case 0x16:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE ||
                        BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                }
                break;
			default:
				break;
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
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x04:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
                ) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x05:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
                } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x06:
                if (BTinfo2.bt_status == BTinfo2.CALL_STATE_INCALL
                        || BTinfo2.bt_status == BTinfo2.CALL_STATE_DIALING
                ) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
                } else if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE) {
                    mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
                    mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
                }
                break;
            case 0x16:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
                break;
            case 0x07:
                mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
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

    public void readRadarInfo(byte[] pData, int size) {
        Button radar_mute = (Button) mRadarVedioView.getLayout().findViewById(R.id.crtl_360_left_right);
        if (pData[2] == 1) {
            radar_mute.setText(getStr(R.string.landwind_3d));
        } else {
            radar_mute.setText(getStr(R.string.landwind_2d));
        }
    }



    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;
    private int _2d3d = 0;

    class ChangAnRadarOnClick implements RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
            byte cmdArr[] = new byte[0x03];
            for (int i = 0; i < cmdArr.length; i++) {
                cmdArr[i] = 0x00;
            }
            cmdArr[1] = 0x01;
            switch (v.getId()) {
                case R.id.crtl_360_front:
                    cmdArr[0] = (byte) 0x92;
                    cmdArr[2]=0x01;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_rear:
                    cmdArr[0] = (byte) 0x92;
                    cmdArr[2]=0x02;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_left:
                    cmdArr[0] = (byte) 0x92;
                    cmdArr[2]=0x03;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_right:
                    cmdArr[0] = (byte) 0x92;
                    cmdArr[2]=0x04;
                    sendCmdToCan(cmdArr, cmdArr.length);
                    break;
                case R.id.crtl_360_left_right:// 2D/3D
                    cmdArr[0] = (byte) 0x91;
                    if(_2d3d == 0){
                        cmdArr[2]=0x01;//切到3D
                        _2d3d=1;
                    }else{
                        cmdArr[2]=0x00;//切到2D
                        _2d3d=0;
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
    private static final int MUTE_STATE = 4;

    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case MUTE_STATE:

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


    public IAir getAirBean() {
        if (air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }

    public IAir getAirBean_rear() {
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirView;
    }

    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        }
        return mAirView_rear;
    }

    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }

}
