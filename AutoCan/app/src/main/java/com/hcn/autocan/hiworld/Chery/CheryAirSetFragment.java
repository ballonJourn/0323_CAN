package com.hcn.autocan.hiworld.Chery;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.util.Locale;

public class CheryAirSetFragment extends BaseFragment implements
    View.OnTouchListener {

    private final String TAG = "Chery";
    CanAirWindow mAirData = null;

    private ImageButton mLeftAddTemp = null;
    private ImageButton mLeftDecTemp = null;
    private ImageButton mRightAddTemp = null;
    private ImageButton mRightDecTemp = null;
    private TextView mLeftTempVal = null;
    private TextView mRightTempVal = null;

    private ImageButton mAirOnOff = null;
    private ImageButton mACBtn = null;
    private ImageButton mAutoBtn = null;
    private ImageButton mCycleBtn = null;
    private ImageButton mInnerCycleBtn = null;
    private ImageButton mDualBtn = null;
    private ImageButton mAddWindLevel = null;
    private ImageButton mDecWindLevel = null;
    private ProgressBar mWindLevelProgress = null;

    private ImageButton mHorizontalBtn = null;
    private ImageButton mHorizontalDownBtn = null;
    private ImageButton mDownBtn = null;
    private ImageButton mWindowDown = null;

    private ImageButton mDemistBtn = null;
    private ImageButton mLeftSeat = null;
    private ImageButton mRightSeat = null;
    
    private ImageButton mACMax = null;

    @Override
    protected int setLayoutResouceId() {
        return R.layout.hiword_chery_air_set;
    }

    @Override
    protected void initView() {

        mAirOnOff = findViewById(R.id.air_set_onoff);
        mLeftAddTemp = findViewById(R.id.TempLeftAdd);
        mLeftDecTemp = findViewById(R.id.TempLeftDec);
        mRightAddTemp = findViewById(R.id.TempRightAdd);
        mRightDecTemp = findViewById(R.id.TempRightDec);
        mLeftTempVal = findViewById(R.id.TempLeftValue);
        mRightTempVal = findViewById(R.id.TempRightValue);
        mACBtn = findViewById(R.id.air_set_ac);
        mAutoBtn = findViewById(R.id.air_set_Auto);
        mCycleBtn = findViewById(R.id.air_set_out_cycle);
        mInnerCycleBtn = findViewById(R.id.air_set_inner_cycle);
        mDualBtn = findViewById(R.id.air_set_dual);
        mAddWindLevel = findViewById(R.id.LevelAdd);
        mDecWindLevel = findViewById(R.id.LevelDec);
        mWindLevelProgress = findViewById(R.id.progressBar);
        mHorizontalBtn = findViewById(R.id.air_set_horizontal);
        mHorizontalDownBtn = findViewById(R.id.air_set_horizontal_down);
        mDownBtn = findViewById(R.id.air_set_down_btn);
        mWindowDown = findViewById(R.id.rear_wind_mode_auto);
        mDemistBtn = findViewById(R.id.air_set_up);
        mLeftSeat = findViewById(R.id.left_seat);
        mRightSeat = findViewById(R.id.right_seat);
        mACMax = findViewById(R.id.air_set_ACMax);
    }

    @Override
    protected void setListener() {

        super.setListener();
        mAirOnOff.setOnTouchListener(this);
        mLeftAddTemp.setOnTouchListener(this);
        mLeftDecTemp.setOnTouchListener(this);
        mRightAddTemp.setOnTouchListener(this);
        mRightDecTemp.setOnTouchListener(this);
        mACBtn.setOnTouchListener(this);
        mAutoBtn.setOnTouchListener(this);
        mCycleBtn.setOnTouchListener(this);
        mInnerCycleBtn.setOnTouchListener(this);
        mDualBtn.setOnTouchListener(this);
        mAddWindLevel.setOnTouchListener(this);
        mDecWindLevel.setOnTouchListener(this);
        mHorizontalBtn.setOnTouchListener(this);
        mHorizontalDownBtn.setOnTouchListener(this);
        mDownBtn.setOnTouchListener(this);
        mWindowDown.setOnTouchListener(this);
        mDemistBtn.setOnTouchListener(this);
        mLeftSeat.setOnTouchListener(this);
        mRightSeat.setOnTouchListener(this);
        mACMax.setOnTouchListener(this);
    }

    @Override
    protected void initData(Bundle arguments) {
        mAirData = (CanApp.GetInstance().getAirWindow());
        if (mAirData != null) {
            mAirData.mCanShowAirWindow = false;
            mAirData.HideMsg();
        }
        byte[] RequestData = new byte[5];
        RequestData[0] = 0x03;
        RequestData[1] = (byte) 0x6A;
        RequestData[2] = 0x05;
        RequestData[3] = 0x01;
        RequestData[4] = 0x31;//request air
        CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(RequestData, RequestData.length);
        UpdateFront();
    }

    @Override
    public void Refresh(int type, int canID) {
        if (CanBaseData.OutdoorTempType == type) {
            UpdateFront();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        mAirData.mCanShowAirWindow = false;
        if (mAirData.getShow()) {
            mAirData.HideMsg();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        mAirData.mCanShowAirWindow = true;
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden) {
            mAirData.mCanShowAirWindow = true;
        } else {
            mAirData.mCanShowAirWindow = false;
            if (mAirData.getShow()) {
                mAirData.HideMsg();
            }
        }
    }

    public void UpdateFront() {

        if (mAirData.mOpen == 0) {
            mAirOnOff.setImageResource(R.drawable.air_off);
            mAirOnOff.setBackgroundResource(R.drawable.air_btn_bg);
        } else {
            mAirOnOff.setImageResource(R.drawable.air_on);
            mAirOnOff.setBackgroundResource(R.drawable.air_btn_bg_1);
        }

        if (mAirData.mAC == 0) {
            mACBtn.setBackgroundResource(R.drawable.air_btn_bg);
        } else {
            mACBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
        }

        if (mAirData.mACMax == 0) {
            mACMax.setBackgroundResource(R.drawable.air_btn_bg);
        } else {
            mACMax.setBackgroundResource(R.drawable.air_btn_bg_1);
        }
        
        if (mAirData.mMaxFront == 0) {
            mDemistBtn.setBackgroundResource(R.drawable.air_btn_bg);
        } else {
            mDemistBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
        }

        if (mAirData.mAutoMode == 0) {
            mAutoBtn.setBackgroundResource(R.drawable.air_btn_bg);
        } else {
            mAutoBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
        }

        if (mAirData.mCycle == 0) {
            mCycleBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
            mInnerCycleBtn.setBackgroundResource(R.drawable.air_btn_bg);
        } else {
            mInnerCycleBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
            mCycleBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }

        if (mAirData.mDual == 0) {
            mDualBtn.setBackgroundResource(R.drawable.air_btn_bg);
        } else {
            mDualBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
        }

        mWindLevelProgress.setMax(mAirData.getWindSpeedMax());
        mWindLevelProgress.setProgress(mAirData.mWindSpeed);

        if (mAirData.mLeftTemperature == 0x00) {
            mLeftTempVal.setText("LO");
        } else if (mAirData.mLeftTemperature == 0xFF) {
            mLeftTempVal.setText("HI");
        } else if (mAirData.mLeftTemperature == -1) {// 无效
            mLeftTempVal.setText("--");
        } else {
            mLeftTempVal.setText(String.format(Locale.ENGLISH, "%.1f°",
                mAirData.mLeftTemperature));
        }

        if (mAirData.mRightTemperature == 0x00) {
            mRightTempVal.setText("LO");
        } else if (mAirData.mRightTemperature == 0xFF) {
            mRightTempVal.setText("HI");
        } else if (mAirData.mRightTemperature == -1) {// 无效
            mRightTempVal.setText("--");
        } else {
            mRightTempVal.setText(String.format(Locale.ENGLISH, "%.1f°",
                mAirData.mRightTemperature));
        }

        if (mAirData.mDownWind == 1 && mAirData.mParallelWind == 0
            && mAirData.mUpWind == 0) {
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mWindowDown.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
        } else if (mAirData.mDownWind == 0 && mAirData.mParallelWind == 1
            && mAirData.mUpWind == 0) {
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mWindowDown.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
        } else if (mAirData.mDownWind == 1 && mAirData.mParallelWind == 1
            && mAirData.mUpWind == 0) {
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg_1);
            mWindowDown.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
        } else if (mAirData.mDownWind == 1 && mAirData.mParallelWind == 0
            && mAirData.mUpWind == 1) {
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mWindowDown.setBackgroundResource(R.drawable.air_btn_bg_1);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
        } else {
            mHorizontalBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mHorizontalDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
            mWindowDown.setBackgroundResource(R.drawable.air_btn_bg);
            mDownBtn.setBackgroundResource(R.drawable.air_btn_bg);
        }

    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if (v == mLeftAddTemp) {
                SendAirCMD(0x0D, 0x01);
            } else if (v == mLeftDecTemp) {
                SendAirCMD(0x0E, 0x01);
            } else if (v == mRightAddTemp) {
                SendAirCMD(0x0F, 0x01);
            } else if (v == mRightDecTemp) {
                SendAirCMD(0x10, 0x01);
            } else if (v == mACBtn) {
                SendAirCMD(0x02, 0x01);
            } else if (v == mAutoBtn) {
                SendAirCMD(0x04, 0x01);
            } else if (v == mCycleBtn) {
                if (mAirData.mCycle != 0) {
                    SendAirCMD(0x07, 0x01);
                }
            } else if (v == mInnerCycleBtn) {
                if (mAirData.mCycle != 1) {
                    SendAirCMD(0x07, 0x01);
                }
            } else if (v == mDualBtn) {
                SendAirCMD(0x03, 0x01);
            } else if (v == mAddWindLevel) {
                SendAirCMD(0x0B, 0x01);
            } else if (v == mDecWindLevel) {
                SendAirCMD(0x0C, 0x01);
            } else if (v == mHorizontalBtn) {
                SendAirCMD(0x19, 0x01);
            } else if (v == mHorizontalDownBtn) {
                SendAirCMD(0x1A, 0x01);
            } else if (v == mDownBtn) {
                SendAirCMD(0x1C, 0x01);
            } else if (v == mWindowDown) {
                SendAirCMD(0x1B, 0x01);
            } else if (v == mDemistBtn) {
                SendAirCMD(0x05, 0x01);
            } else if (v == mAirOnOff) {
                SendAirCMD(0x01, 0x01);
            } else if (v == mRightSeat) {
                SendAirCMD(0x12, 0x01);
            } else if (v == mLeftSeat) {
                SendAirCMD(0x11, 0x01);
            }else if (v == mACMax) {
                SendAirCMD(0x1E, 0x01);
            }

        } else if (event.getAction() == MotionEvent.ACTION_UP
            || event.getAction() == MotionEvent.ACTION_CANCEL) {
            if (v == mLeftAddTemp) {
                SendAirCMD(0x0D, 0x00);
            } else if (v == mLeftDecTemp) {
                SendAirCMD(0x0E, 0x00);
            } else if (v == mRightAddTemp) {
                SendAirCMD(0x0F, 0x00);
            } else if (v == mRightDecTemp) {
                SendAirCMD(0x10, 0x00);
            } else if (v == mACBtn) {
                SendAirCMD(0x02, 0x00);
            } else if (v == mAutoBtn) {
                SendAirCMD(0x04, 0x00);
            } else if (v == mCycleBtn) {
                SendAirCMD(0x07, 0x00);
            } else if (v == mInnerCycleBtn) {
                SendAirCMD(0x07, 0x00);
            } else if (v == mDualBtn) {
                SendAirCMD(0x03, 0x00);
            } else if (v == mAddWindLevel) {
                SendAirCMD(0x0B, 0x00);
            } else if (v == mDecWindLevel) {
                SendAirCMD(0x0C, 0x00);
            } else if (v == mHorizontalBtn) {
                SendAirCMD(0x19, 0x00);
            } else if (v == mHorizontalDownBtn) {
                SendAirCMD(0x1A, 0x00);
            } else if (v == mDownBtn) {
                SendAirCMD(0x1C, 0x00);
            } else if (v == mWindowDown) {
                SendAirCMD(0x1B, 0x00);
            } else if (v == mDemistBtn) {
                SendAirCMD(0x05, 0x00);
            } else if (v == mAirOnOff) {
                SendAirCMD(0x01, 0x00);
            } else if (v == mLeftSeat) {
                SendAirCMD(0x11, 0x00);
            } else if (v == mRightSeat) {
                SendAirCMD(0x12, 0x00);
            }else if (v == mACMax) {
                SendAirCMD(0x1E, 0x00);
            }
        }
        return false;
    }


    void SendAirCMD(int cmd, int para) {
        byte[] data = new byte[4];
        data[0] = (byte) 0x02;
        data[1] = (byte) 0x3D;
        data[2] = (byte) cmd;
        data[3] = (byte) para;
        if (mActivity.getCanService() != null) {
            mActivity.getCanService().getBaseDecorder()
                .sendCmdToCan(data, data.length);
        }
    }
}
