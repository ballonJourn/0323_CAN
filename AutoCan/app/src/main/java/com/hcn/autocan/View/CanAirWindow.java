package com.hcn.autocan.View;

import java.util.Locale;

import android.content.Context;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ProgressBar;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class CanAirWindow extends CanWindowBase {

	private static final String TAG = "CanAirWindow";
	public boolean mCanShowAirWindow = true;
	public boolean mIsRearAir = false;//是否是后区温度
	public boolean mHaveRearAirShow = false;
	// // Data0
	public int mOpen = 0;
	public int mAC = 0;
	public int mACMax = 0;
	public int mCycle = 0;
	public int mAutoBig = 0;
	public int mAutoSmall = 0;
	public int mDual = 0;
	public int mPTC = 0;
	public int mMaxFront = 0;
	public int mAutoMaxFront = 0;
	public int mRear = 0;
	public int mRearVideoLight = 0;//后视镜调光器
	public int mAMB = 0;
	public int mFront_RZC = 0;
	public int mRear_RZC = 0;
	// // Data1
	public int mUpWind = 0;
	public int mParallelWind = 0;
	public int mDownWind = 0;
	public int autoWind = 0;
	public int mWindMode = 0;
	
	public int mSync = 0;
	public int mAirQ=0;
	public int mWindIce;
	public int mFlowerClean=0;
	public int mSwing=0;
	public int mClean=0;
	public int mForest=0;
	public int mAutoPostDefrost=0;
	
	public int mUpWindRight = 0;
	public int mParallelWindRight = 0;
	public int mDownWindRight = 0;
	public int mNormalWind = 0;
	public int mFastWind = 0;
	public int mFollower = 0;
	public int mRest = 0;
	public int mSoftWind = 0;
	public int mDisplayReq = 0;

	public int isShowRightWind = 1;
	public int manualStatus = 0;
	public int rightAuto = 0;
	public int mono = 0;
	
	public int mWindSpeed = 0;
	public int mRearWindSpeed = 0;
	private boolean isUseSmoothWindProgress=false;//是否用可拉伸图片
	private int mWindSpeedMax = 7;//最大风量等级默认7级
	public int mLeftAeration = 0;		//左通风
	public int mRightAeration = 0;		//右通风
	
	public String mRearTemperatureStr = "";
	public int mRearTemperature = 0;
	public int mUnit = 0;// 温度单位 0：℃ 1：℉
	public float mLeftTemperature = 0;
	public  String mLeftTemperatureStr = "";
	public float mRightTemperature = 0;
	public String mRightTemperatureStr = "";
	public int mOpen_rear = 0;
	public int mAuto_rear = 0;
	public int mWindSpeed_rear = 0;
	public int mWindMode_rear = 0;//0 off
	public int mLeftSeat_rear = 0;
	public int mRightSeat_rear = 0;
	public int mLeftAeration_rear = 0;		//左通风
	public int mRightAeration_rear = 0;		//右通风
	
	public int mUpWind_Rear = 0;
	public int mParallelWind_Rear = 0;
	public int mDownWind_Rear = 0;

	// // Data4
	public int mAQS = 0;
	public int mLeftSeat = 0;
	public int mRearLock = -1;

	public int mRightSeat = 0;
	public int mECO = 0;
	public int mLOW = 0;
	public int mHI = 0;
	public int mGlassFrontFlag = 0;
	public int mMirrorBackFlag = 0;
	public int mION = 0;

	public int mWindProfile = -1; // 风量强度 Air con Profile(0 light, 1 medium, 2 strong )

	public int mMono = 0;

	public int mSteeringWheelHeating = 0;// 方向盘加热
	public int mSteeringWheelHeatingSync = 0;// 座椅方向盘加热同步
	public int mCleanAir = 0;// 净化空气全自动空调
	public int mAutoMode = 0;// 模式Auto
	public int mMaunalStatus = 0;
	public int mDualZoneFlag = 0;
	public int mRightWindSpeed = 0;

	public int freshAir = 0;
	public int warmHands = 0;
	public int coolFeet = 0;
	public int warmFeet = 0;
	public int defogWindow = 0;
	public int rapidCooling = 0;
	public int warmMode = 0;
	public int coolMode = 0;
	public int smokeMode = 0;
	public int rainMode = 0;

	private String mSendLeftTemp = "";
	private String mSendRightTemp = "";
	private int mSendWindDirection = 0;
	private int mSendCycle = 1;
	private int mGClean = 0;
    public int getWindSpeedMax() {
        return mWindSpeedMax;
    }

    public void setWindSpeedMax(int WindSpeedMax) {
        mWindSpeedMax = WindSpeedMax;
        if (isUseSmoothWindProgress) {
            mWindLevelProgressBarSmooth.setMax(mWindSpeedMax);
        } else {
            mWindLevelProgressBar.setMax(mWindSpeedMax);
            if (Util.isPort()) {
                if (mWindSpeedMax == 0x06) {
                    Util.setProgressDrawable(mWindLevelProgressBar, R.drawable.windprogress6_350);
                } else if (mWindSpeedMax == 0x07) {
                    Util.setProgressDrawable(mWindLevelProgressBar, R.drawable.windprogress_350);
                } else if (mWindSpeedMax == 0x08) {
                    Util.setProgressDrawable(mWindLevelProgressBar, R.drawable.windprogress8_350);
                } else if (mWindSpeedMax == 0x09) {
                    Util.setProgressDrawable(mWindLevelProgressBar, R.drawable.windprogress9_350);
                 }else if (mWindSpeedMax==0x04){
                    Util.setProgressDrawable(mWindLevelProgressBar,R.drawable.windprogress4_350);
                }
            } else {
                if (mWindSpeedMax == 0x06) {
                    Util.setProgressDrawable(mWindLevelProgressBar, R.drawable.windprogress6);
                } else if (mWindSpeedMax == 0x07) {
                    Util.setProgressDrawable(mWindLevelProgressBar, R.drawable.windprogress);
                } else if (mWindSpeedMax == 0x08) {
                    Util.setProgressDrawable(mWindLevelProgressBar, R.drawable.windprogress8);
                } else if (mWindSpeedMax == 0x09) {
                    Util.setProgressDrawable(mWindLevelProgressBar, R.drawable.windprogress9);
                 }else if (mWindSpeedMax==0x04){
                    Util.setProgressDrawable(mWindLevelProgressBar,R.drawable.windprogress4);
                }
            }
        }
    }

    public void setWindSpeedDark() {
        ((ImageView) mLayout.findViewById(R.id.imageView3)).setImageResource(R.drawable.raise_wind_small_dark);
        ((ImageView) mLayout.findViewById(R.id.imageView2)).setImageResource(R.drawable.raise_wind_big_dark);
        Util.setProgressDrawable(mWindLevelProgressBar, R.drawable.raise_vvv_wind0_7_dark);
    }

   

	ProgressBar mWindLevelProgressBar = null;//图片分等级
    ProgressBar mWindLevelProgressBarSmooth = null;//图片可拉伸

    //资源ID
    public int mBk_resID=0;

    /**
     * 更换空调弹窗的背景
     * @param Bk_ResID
     */
    public void setBk_ResID(int Bk_ResID) {
        this.mBk_resID = Bk_ResID;
        if (mBk_resID!=0x00){
            mLayout.setBackgroundResource(mBk_resID);
        }
    }

	public CanAirWindow(Context context,int resource) {
		super();
		if(Util.getAirReverseFlag()!=0){
			SetLayout(R.layout.ac_layout_reverse, Gravity.LEFT | Gravity.BOTTOM, 0, WindowManager.LayoutParams.TYPE_PHONE, false);
		}else {
			SetLayout(resource, Gravity.LEFT | Gravity.BOTTOM, 0, WindowManager.LayoutParams.TYPE_PHONE, false);
		}
		mWindLevelProgressBar= (ProgressBar) mLayout.findViewById(R.id.progressBar1);
        mWindLevelProgressBarSmooth= (ProgressBar) mLayout.findViewById(R.id.progressBarSmooth);
        if (mWindLevelProgressBar != null) {
        	  mWindLevelProgressBar.setVisibility(View.VISIBLE);
		}
        if (mWindLevelProgressBarSmooth != null) {
        	 mWindLevelProgressBarSmooth.setVisibility(View.GONE);
		}
      
       
	}

	public CanAirWindow(Context context,int resource,boolean useSmoothProgress) {
		super();

		SetLayout(resource, Gravity.LEFT | Gravity.BOTTOM, 0, WindowManager.LayoutParams.TYPE_PHONE, false);
        isUseSmoothWindProgress=useSmoothProgress;
		mWindLevelProgressBar= (ProgressBar) mLayout.findViewById(R.id.progressBar1);
        mWindLevelProgressBarSmooth= (ProgressBar) mLayout.findViewById(R.id.progressBarSmooth);
		if (isUseSmoothWindProgress){
            mWindLevelProgressBarSmooth.setVisibility(View.VISIBLE);
            mWindLevelProgressBar.setVisibility(View.GONE);
        }
	}

	private void UpdateSpeed(int nWind) {
	    if (isUseSmoothWindProgress){
            if (mWindLevelProgressBarSmooth != null) {
                mWindLevelProgressBarSmooth.setProgress(nWind);
            }
        }else{
            if (mWindLevelProgressBar != null) {
                mWindLevelProgressBar.setProgress(nWind);
            }
        }
	}
	
	private void UpdateAirOnProfile(int Profile) {

		ImageView imageView = (ImageView) mLayout.findViewById(R.id.profile);
		if (imageView != null) {
			if (Profile == 0) {
				imageView.setImageResource(R.drawable.autof_low);
				imageView.setVisibility(View.VISIBLE);
			} else if (Profile == 1) {
				imageView.setImageResource(R.drawable.autof_m);
				imageView.setVisibility(View.VISIBLE);
			} else if (Profile == 2) {
				imageView.setImageResource(R.drawable.autof_s);
				imageView.setVisibility(View.VISIBLE);
			} else {
				imageView.setVisibility(View.GONE);
			}
		}

	}

	private void UpdateAutoMode(int Profile) {
		ImageView imageView = (ImageView) mLayout.findViewById(R.id.auto);
		if (imageView != null) {
			if (Profile == 1) {
				imageView.setVisibility(View.VISIBLE);
			} else {
				imageView.setVisibility(View.GONE);
			}

		}
	}

	public boolean isDirectionShow = true;
	private void UpdateDirection(int nShow, int autoWind, boolean isDirectionShow) {
		int nResID = 0;
		if (autoWind == 0) {
			switch (nShow) {
			case 0:
				nResID = R.drawable.raise_wind_null;
				break;
			case 1:
				nResID = R.drawable.raise_wind_down;
				break;
			case 2:
				nResID = R.drawable.raise_wind_horizontal;
				break;
			case 3:
				nResID = R.drawable.raise_wind_horizontal_down;
				break;
			case 4:
				nResID = R.drawable.raise_wind_up;
				break;
			case 5:
				nResID = R.drawable.raise_wind_up_down;
				break;
			case 6:
				nResID = R.drawable.raise_wind_up_horizontal;
				break;
			case 7:
				nResID = R.drawable.raise_wind_up_all;
				break;
			case 8:
				nResID = R.drawable.raise_vvv_fornt1;// 前窗
				break;
			case 0xf:
				nResID = R.drawable.raise_wind_auto;
				break;
			default:
				break;
			}
		}else{
			nResID = R.drawable.raise_wind_auto;
		}
		SetViewVisible(R.id.direction, isDirectionShow);
		SetViewImageByID(R.id.direction, nResID);

	}
	
	private void UpdateDirectionRight(int nShow, int isShow) {
		int nResID = 0;
		switch (nShow) {
		case 0:
			nResID = R.drawable.raise_wind_right_null;
			break;
		case 1:
			nResID = R.drawable.raise_wind_right_down;
			break;
		case 2:
			nResID = R.drawable.raise_wind_right_horizontal;
			break;
		case 3:
			nResID = R.drawable.raise_wind_horizontal_right_down;
			break;
		case 4:
			nResID = R.drawable.raise_wind_right_up;
			break;
		case 5:
			nResID = R.drawable.raise_wind_up_right_down;
			break;
		case 6:
			nResID = R.drawable.raise_wind_up_right_horizontal;
			break;
		case 7:
			nResID = R.drawable.raise_wind_up_right_all;
			break;
		case 8:
			nResID = R.drawable.raise_vvv_fornt1;//前窗
			break;
		case 0xf:
			nResID = R.drawable.raise_wind_right_auto;
			break;
		default:
			break;
		}
		SetViewVisible(R.id.directionright, isShow);
		SetViewImageByID(R.id.directionright, nResID);

	}

	private final int cycle_Type_in = 0;
	private final int cycle_Type_out = 1;
	private final int cycle_Type_auto = 2;
	private final int cycle_Type_NULL = 3;

	private void UpdateCycle(int nCycle) {
		int nResID = 0;
		switch (nCycle) {
		case cycle_Type_in:
			nResID = R.drawable.raise_cycle_in;
			break;
		case cycle_Type_auto:
			nResID = R.drawable.raise_cycle_in_auto;
			break;
		case cycle_Type_out:
			nResID = R.drawable.raise_cycle_out;
			break;
		default:
			break;
		}
		if (cycle_Type_NULL == nCycle) {
			SetViewVisible(R.id.cycle, 0);
		} else {
			SetViewVisible(R.id.cycle, 1);
		}
		SetViewImageByID(R.id.cycle, nResID);

	}

	private void UpdateLeftTemp(String nStrTemp) {
		SetViewVisible(R.id.leftTemp, true);
		SetViewTextByID(R.id.leftTemp, nStrTemp);
	}

	private void UpdateRightTemp(String nStrTemp) {
		SetViewVisible(R.id.rightTemp, true);
		SetViewTextByID(R.id.rightTemp, nStrTemp);
	}

	private final int Auto_Type_null = 0;
	private final int Auto_Type_big = 1;
	private final int Auto_Type_small = 2;
	private final int Auto = 3;

	private void UpdateAuto(int automode) {
		int nResID = 0;
		switch (automode) {
		case Auto_Type_big:
			nResID = R.drawable.raise_vvv_autob;
			break;
		case Auto_Type_small:
			nResID = R.drawable.raise_vvv_autos;
			break;
		default:
			break;
		}
		if (nResID == 0) {
			SetViewVisible(R.id.automode, 0);
		} else {
			SetViewVisible(R.id.automode, 1);
		}

		SetViewImageByID(R.id.automode, nResID);
	}

	private void UpdateLeftSeat(int nValue) {
		int nResID = 0;
		switch (nValue) {
		case 1:
			nResID = R.drawable.raise_vvv_heat_left1;
			break;
		case 2:
			nResID = R.drawable.raise_vvv_heat_left2;
			break;
		case 3:
			nResID = R.drawable.raise_vvv_heat_left3;
			break;
		default:
			break;
		}
		if (nResID == 0) {
			SetViewVisible(R.id.leftSeat, 0);
		} else {
			SetViewVisible(R.id.leftSeat, 1);
		}
		SetViewImageByID(R.id.leftSeat, nResID);
	}

	private void UpdateRightSeat(int nValue) {
		int nResID = 0;
		switch (nValue) {
		// // case 0:
		// // nResID = R.drawable.raise_vvv_rseat0;
		// // break;
		case 1:
			nResID = R.drawable.raise_vvv_heat_right1;
			break;
		case 2:
			nResID = R.drawable.raise_vvv_heat_right2;
			break;
		case 3:
			nResID = R.drawable.raise_vvv_heat_right3;
			break;
		default:
			break;
		}
		if (nResID == 0) {
			SetViewVisible(R.id.rightSeat, 0);
		} else {
			SetViewVisible(R.id.rightSeat, 1);
		}
		SetViewImageByID(R.id.rightSeat, nResID);
	}

	public final int AC_Type_null = 0;
	public final int AC_Type_Level1 = 1;
	public final int AC_Type_Level2 = 2;
	public final int AC_Type_acauto = 3;
	public final int AC_Type_econ = 4;
	public final int AC_Type_max = 5;

	public boolean isAcShow = true;
	private void UpdateACandACMax(int nValue, boolean isAcShow) {
		int nResID = 0;
		switch (nValue) {
		case AC_Type_Level1:
			nResID = R.drawable.raise_vvv_ac_n;
			break;
		case AC_Type_Level2:
			nResID = R.drawable.raise_vvv_ac2;
			break;
		case AC_Type_max:
			nResID = R.drawable.raise_vvv_acmax;
			break;
		case AC_Type_null:
			nResID = R.drawable.raise_vvv_ac;
			break;
		case AC_Type_acauto:
			nResID = R.drawable.raise_vvv_acauto;
			break;
		case AC_Type_econ:
			nResID = R.drawable.raise_vvv_econ;
			break;
		default:
			break;
		}
		SetViewVisible(R.id.ac, isAcShow);
		SetViewImageByID(R.id.ac, nResID);
	}
	
	private void UpdateRearWindSpeed(int speed){
	    int nResID = 0;
        switch (speed) {
        case 0:
            nResID = R.drawable.ford_level_0;
            break;
        case 1:
            nResID = R.drawable.ford_level_1;
            break;
        case 2:
            nResID = R.drawable.ford_level_2;
            break;
        case 3:
            nResID = R.drawable.ford_level_3;
            break;
        case 4:
            nResID = R.drawable.ford_level_4;
            break;
        case 5:
            nResID = R.drawable.ford_level_5;
            break;
        default:
            break;
        }
        ImageView view = (ImageView) (mLayout.findViewById(R.id.rear_wind_level));
        if (view == null) {
			return;
		}
        if(speed > 0 && speed <=5){
//            SetViewVisible(R.id.rear_wind_level, true);
        	view.setVisibility(View.VISIBLE);
            SetViewImageByID(R.id.rear_wind_level, nResID);
        }
        else //SetViewVisible(R.id.rear_wind_level, false);
        	view.setVisibility(View.GONE);
        
	}

	private void UpdateECO(int nValue) {
		SetViewVisible(R.id.eco, nValue);
	}

	private void UpdateLOW(int nValue) {
		SetViewVisible(R.id.low, nValue);
	}

	private void UpdateHI(int nValue) {
		SetViewVisible(R.id.high, nValue);
	}

	private void UpdateGlassFront(int nValue) {
		SetViewVisible(R.id.front_glass, nValue);
	}
	private void UpdateMirrorBack(int nValue) {
		SetViewVisible(R.id.back_mirror, nValue);
	}
	
	private void UpdateION(int nValue){
		SetViewVisible(R.id.ion, nValue);
	}

	private void UpdateForntRZC(int nValue) {
		SetViewVisible(R.id.front_RZC, nValue);
	}

	private void UpdateRearRZC(int nValue) {
		SetViewVisible(R.id.rear_RZC, nValue);
	}

	private void UpdateDual(int nValue) {
		SetViewVisible(R.id.dual, nValue);
	}
	private void UpdatePtc(int nValue) {
		SetViewVisible(R.id.air_ptc, nValue);
	}

	private void UpdateForest(int nValue) {
		SetViewVisible(R.id.air_forest, nValue);
	}
	private void UpdateAutoPostDefrost(int nValue) {
		SetViewVisible(R.id.air_auto_post_defrost, nValue);
	}
	
	private void UpdateSync(int nValue) {
		SetViewVisible(R.id.sync, nValue);
	}
	private void UpdateAQ(int nValue) {
		SetViewVisible(R.id.air_quality, nValue);
	}
	
	private void UpdateSwing(int nValue) {
		SetViewVisible(R.id.swing, nValue);
	}
	
	private void UpdateWindIce(int nValue) {
		SetViewVisible(R.id.windice, nValue);
	}
	
	private void UpdateFlowerClear(int nValue) {
		SetViewVisible(R.id.flower, nValue);
	}
	
	private void UpdateClean(int nValue) {
		SetViewVisible(R.id.clean, nValue);
	}
	
	private void UpdateMaxFront(int nValue) {
		SetViewVisible(R.id.front, nValue);
	}

	private void UpdateRear(int nValue) {
		SetViewVisible(R.id.rear, nValue);
	}

	private void UpdateFrontRzc(int nValue) {
        SetViewVisible(R.id.front_RZC, nValue);
    }
	
	private void UpdateRearLock(int nValue) {
		if (nValue==0x00) {
			SetViewVisible(R.id.rearlock, 0x01);
		}else {
			SetViewVisible(R.id.rearlock, 0x00);
		}
		
	}
	
	private void updateAeration(int left,int right){
		//左通风
		switch (left) {
		case 0:
			SetViewVisible(R.id.AerationLeft,false);
			break;
		case 1:
			SetViewVisible(R.id.AerationLeft,true);
			SetViewImageByID(R.id.AerationLeft,R.drawable.aerationleft_1);
			break;
		case 2:
			SetViewVisible(R.id.AerationLeft,true);
			SetViewImageByID(R.id.AerationLeft,R.drawable.aerationleft_2);
			break;
		case 3:
			SetViewVisible(R.id.AerationLeft,true);
			SetViewImageByID(R.id.AerationLeft,R.drawable.aerationleft_3);
			break;
			
		 //xcj--Raise HG
		case 4:
			SetViewVisible(R.id.AerationLeft,true);
			SetViewImageByID(R.id.AerationLeft,R.drawable.aerationleft_0);
			break;
		default:
			break;
		}
	
		switch (right) {
		case 0:
			SetViewVisible(R.id.AerationRight,false);
			break;
		case 1:
			SetViewVisible(R.id.AerationRight,true);
			SetViewImageByID(R.id.AerationRight,R.drawable.aerationright_1);
			break;
		case 2:
			SetViewVisible(R.id.AerationRight,true);
			SetViewImageByID(R.id.AerationRight,R.drawable.aerationright_2);
			break;
		case 3:
			SetViewVisible(R.id.AerationRight,true);
			SetViewImageByID(R.id.AerationRight,R.drawable.aerationright_3);
			break;
			
		 //xcj--Raise HG
		case 4:
			SetViewVisible(R.id.AerationRight,true);
			SetViewImageByID(R.id.AerationRight,R.drawable.aerationright_0);
			break;
		default:
			break;
		}
	} 

	@Override
	protected void Update() {
		// // TODO Auto-generated method stub

		if (mIsRearAir) {
			update_rear();
			return;
		}
		shieldAirInfo();
		SetViewVisible(R.id.ac, 1);	 
		if (mAutoBig == 1)
			UpdateAuto(Auto_Type_big);
		else if (mAutoSmall == 1)
			UpdateAuto(Auto_Type_small);
		else
			UpdateAuto(Auto_Type_null);

		UpdateAutoMode(mAutoMode);

		UpdateSpeed(mWindSpeed);
		UpdateDirection(mUpWind << 2 | mParallelWind << 1 | mDownWind, autoWind, isDirectionShow);
		int tempDirection = mUpWind << 2 | mParallelWind << 1 | mDownWind;
		if(tempDirection == 8){
			mSendWindDirection = 0;
		}else if(tempDirection == 0xf){
			mSendWindDirection = 8;
		}else{
			mSendWindDirection = tempDirection;
		}
//		UpdateDirectionRight(mUpWindRight << 2 | mParallelWindRight << 1 | mDownWindRight);
		UpdateDirectionRight(mUpWindRight << 2 | mParallelWindRight << 1 | mDownWindRight, isShowRightWind);
	
		if (mLeftTemperatureStr.equals("")) {
			if (mLeftTemperature == 0x00) {
			    if (mUnit == 2) {
			        UpdateLeftTemp("0");
			        mSendLeftTemp = "0";
			    }else
			        UpdateLeftTemp("LO");
			    	mSendLeftTemp = "LO";
			} else if (mLeftTemperature == 0xFF) {
				UpdateLeftTemp("HI");
				mSendLeftTemp = "HI";
			} else if(mLeftTemperature>0x00 && mLeftTemperature<0xFF){
				String tempLeft = "";
				if (mUnit == 0) {
					tempLeft = String.format(Locale.ENGLISH,"%.1f", mLeftTemperature)
					+ CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
					UpdateLeftTemp(tempLeft);
				} else if(mUnit == 1){
					tempLeft = String.format("%d", (int) mLeftTemperature)
					+ CanApp.GetInstance().getApplicationContext().getString(R.string.Fahrenheit);
					UpdateLeftTemp(tempLeft);
				}else{
					tempLeft = String.format("%d", (int) mLeftTemperature);
				    UpdateLeftTemp(tempLeft);
				}
				mSendLeftTemp = tempLeft;
			}else{
				UpdateLeftTemp("");
				mSendLeftTemp = "";
			}
		}
		else{
			UpdateLeftTemp(mLeftTemperatureStr);
			mSendLeftTemp = mLeftTemperatureStr;
		}

		if (mRightTemperatureStr.equals("")) {
			if (mRightTemperature == 0x00) {
			    if (mUnit == 2) {
	                UpdateRightTemp("0");
	                mSendRightTemp = "0";
	            }else
	                UpdateRightTemp("LO");
			    	mSendRightTemp = "LO";
			} else if (mRightTemperature == 0xFF) {
				UpdateRightTemp("HI");
				mSendRightTemp = "HI";
			} else if(mRightTemperature>0x00 && mRightTemperature<0xFF){
				String tempRight = "";
				if (mUnit == 0) {
					tempRight = String.format(Locale.ENGLISH,"%.1f", mRightTemperature)
							+ CanApp.GetInstance().getApplicationContext().getString(R.string.Centigrade);
					UpdateRightTemp(tempRight);
				} else if(mUnit == 1){
					tempRight = String.format("%d", (int) mRightTemperature)
							+ CanApp.GetInstance().getApplicationContext().getString(R.string.Fahrenheit);
					UpdateRightTemp(tempRight);
				}else{
					tempRight = String.format("%d", (int) mRightTemperature);
				    UpdateRightTemp(tempRight);
				}
				mSendRightTemp = tempRight;
			}else{
				UpdateRightTemp("");
				mSendRightTemp = "";
			}
 		}
		else {
			UpdateRightTemp(mRightTemperatureStr);
			mSendRightTemp = mRightTemperatureStr;
		}

        if (mAQS == 1) {
			UpdateCycle(cycle_Type_auto);
			mSendCycle = cycle_Type_auto + 1;
		} else if (mCycle == 0) {
			UpdateCycle(cycle_Type_out);
			mSendCycle = cycle_Type_out + 1;
		} else if (mCycle == 1) {
			UpdateCycle(cycle_Type_in);
			mSendCycle = cycle_Type_in + 1;
		} else if (mCycle == 2) {
			UpdateCycle(cycle_Type_NULL);
			mSendCycle = cycle_Type_in + 1;
		}

		UpdateMaxFront(mMaxFront);
		UpdateFrontRzc(mFront_RZC);
		UpdateRear(mRear);
		UpdateLeftSeat(mLeftSeat);
		UpdateRightSeat(mRightSeat);
		UpdateRearRZC(mRear_RZC);
		UpdateDual(mDual);
		UpdatePtc(mPTC);
		UpdateSync(mSync);
		UpdateAQ(mAirQ);
		UpdateWindIce(mWindIce);
		UpdateFlowerClear(mFlowerClean);
		UpdateClean(mClean);
		UpdateSwing(mSwing);
		UpdateECO(mECO);
		UpdateLOW(mLOW);
		UpdateHI(mHI);
		UpdateGlassFront(mGlassFrontFlag);
		UpdateMirrorBack(mMirrorBackFlag);
		UpdateION(mION);
		UpdateRearLock(mRearLock);
		UpdateForest(mForest);
		UpdateAutoPostDefrost(mAutoPostDefrost);
		if (mACMax == 0) {
			UpdateACandACMax(mAC, isAcShow);
		} else {
			UpdateACandACMax(AC_Type_max, isAcShow);
		}
		if (!mHaveRearAirShow) {
			UpdateRearWindSpeed(mRearWindSpeed);
		}
		
		
		UpdateAirOnProfile(mWindProfile);
		
		updateAeration(mLeftAeration,mRightAeration);
	
		UpdateFastWind(mFastWind);
		UpdateFollower(mFollower);
		UpdateRest(mRest);
		UpdateNormalWind(mNormalWind);
		
		UpdateSoftWind(mSoftWind);
		if(Util.isPort() && Util.getAirNavigationbarData() == 1) {
			Util.sendAirInfo(0,0,0, 0,
					mAutoBig, mAutoSmall, mWindSpeed
					, mWindSpeedMax, mSendWindDirection, (mUpWindRight << 2 | mParallelWindRight << 1 | mDownWindRight), mSendLeftTemp,
					mSendRightTemp, mSendCycle, mMaxFront, mRear
					, mLeftSeat, mRightSeat, mLeftSeat, mLeftAeration
					, mRightAeration, 0, 0, 0, 0
					, mDual, 0,mION, 0, mSteeringWheelHeating, mSync, mSoftWind, mNormalWind
					, mFastWind, 0, mACMax, mAC, mAutoMode, mECO,mLOW,mHI,mGlassFrontFlag,mMirrorBackFlag, mAirQ
					, mRear_RZC, mMaxFront, mWindProfile, 0, mRearLock, 0
					, mSwing, mClean, mPTC, 0, manualStatus,rightAuto,mono,mGClean,mDualZoneFlag,mRightWindSpeed,mForest,mAutoPostDefrost
					, freshAir, warmHands, coolFeet, warmFeet, defogWindow, rapidCooling,warmMode,coolMode,smokeMode,rainMode,0);
		}
	}

	void SetViewVisible(int id, int visibily) {
		if (mLayout != null) {
			View view = (View) mLayout.findViewById(id);
			if (view != null) {
				if (visibily == 1) {
					view.setVisibility(View.VISIBLE);
				} else {
					view.setVisibility(View.GONE);
				}
			}
		}
	}
	
	private void update_rear(){
		SetViewVisible(R.id.ac, 0);	 
		SetViewVisible(R.id.eco, 0);	 
		SetViewVisible(R.id.rear_wind_level, 0);	
		SetViewVisible(R.id.front_RZC, 0);
		SetViewVisible(R.id.rear_RZC, 0);
		SetViewVisible(R.id.direction, 0);
		SetViewVisible(R.id.directionright, 0);
		SetViewVisible(R.id.cycle, 0);
		SetViewVisible(R.id.leftSeat, 0);
		SetViewVisible(R.id.rightSeat, 0);
		SetViewVisible(R.id.rear, 0);
		SetViewVisible(R.id.rearlock, 0);	
		SetViewVisible(R.id.automode, 0);
		SetViewVisible(R.id.dual, 0);
		SetViewVisible(R.id.air_ptc, 0);
		SetViewVisible(R.id.auto, 0);
		SetViewVisible(R.id.profile, 0);
		
		SetViewVisible(R.id.AerationLeft, 0);
		SetViewVisible(R.id.AerationRight, 0);
		
		UpdateAutoMode(mAuto_rear);
		UpdateSpeed(mRearWindSpeed);
		UpdateLeftSeat(mLeftSeat_rear);
		UpdateRightSeat(mRightSeat_rear);
		UpdateDirection( mParallelWind_Rear << 1 | mDownWind_Rear, 0, isDirectionShow);
		UpdateLeftTemp(mRearTemperatureStr);
		UpdateRightTemp("REAR");
	
	}

	private void UpdateNormalWind(int index){
		ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_normal);
		if (imageView != null) {
			if (index == 1) {
				imageView.setVisibility(View.VISIBLE);
			} else {
				imageView.setVisibility(View.GONE);
			}

		}
	}
	
	private void UpdateFastWind(int index){
		ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_fast);
		if (imageView != null) {
			if (index == 1) {
				imageView.setVisibility(View.VISIBLE);
			} else {
				imageView.setVisibility(View.GONE);
			}

		}
	}

	private void UpdateFollower(int index){
		ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_follower);
		if (imageView != null) {
			if (index == 1) {
				imageView.setVisibility(View.VISIBLE);
			} else {
				imageView.setVisibility(View.GONE);
			}

		}
	}

	private void UpdateRest(int nValue) {
		SetViewVisible(R.id.rest, nValue);
	}

	private void UpdateSoftWind(int index){
		ImageView imageView = (ImageView) mLayout.findViewById(R.id.air_soft);
		if (imageView != null) {
			if (index == 1) {
				imageView.setVisibility(View.VISIBLE);
			} else {
				imageView.setVisibility(View.GONE);
			}

		}
	}

	
	@Override
	public void SetViewVisible(int id, boolean bVisible) {
	    // TODO Auto-generated method stub
	    if (mLayout != null) {
            View view = (View) mLayout.findViewById(id);
            if (view != null) {
                if (bVisible) {
                    view.setVisibility(View.VISIBLE);       
                } else {
                    view.setVisibility(View.GONE);
                }
            }
        }
	}

	public void shieldAirInfo() {
		try {
			if (Util.isPort()) {
				mLayout.setVisibility(View.INVISIBLE);
			} else {
				mLayout.setVisibility(View.VISIBLE);
			}
		} catch (Exception e) {
			mLayout.setVisibility(View.INVISIBLE);
		}
	}
	
}
