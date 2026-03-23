package com.hcn.autocan.raise.renault;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

public class AirSetFragment_raise_Renault extends BaseFragment implements OnTouchListener {

	ImageButton mLeftTempAdd = null;
	TextView mTvShowLetfTemp = null;
	ImageButton mLeftTempDec = null;

	ImageButton mWindLevelDec_8 = null;
	ImageView mShowWindLevelBar_8 = null;
	ImageButton mWindLevelAdd_8 = null;

	ImageButton mAir_set_cycle_btn = null;
	
	ImageButton mAir_set_Autocycle_btn = null;

	ImageButton mRightTempAdd = null;
	TextView mTvShowRightTemp = null;
	ImageButton mRightTempDec = null;

	ImageButton mAir_set_air_off= null;
	ImageButton mAir_set_dual = null;
	ImageButton mAir_set_ac = null;
	ImageButton mAir_set_FrontHeat = null;
	ImageButton mAir_set_Auto = null;
	ImageButton mAir_set_RearHeat = null;
	ImageButton mAir_set_Soft = null;
	ImageButton mAir_set_FAST = null;
	ImageButton mAir_set_NORMAL = null;
	ImageButton mAir_set_up_btn = null;
	ImageButton mAir_set_horizontal_btn = null;
	ImageButton mAir_set_down_btn = null;
	//
	ImageButton mAir_set_mode = null;

	CanDataBaseDecorder mDecorder = null;
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
		if (proData != null) {
			proData.mCanShowAirWindow = false;
			proData.HideMsg();
		}
		Refresh(CanBaseData.CanAirType, 0x00);
		mDecorder = CanApp.GetInstance().getCanService().getBaseDecorder();
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mLeftTempAdd = findViewById(R.id.air_set_left_t_add);
		mTvShowLetfTemp = findViewById(R.id.air_set_left_t_show);
		mLeftTempDec = findViewById(R.id.air_set_left_t_dec);

		mRightTempAdd = findViewById(R.id.air_set_right_t_add);
		mTvShowRightTemp = findViewById(R.id.air_set_right_t_show);
		mRightTempDec = findViewById(R.id.air_set_right_t_dec);


		if (mLeftTempAdd != null) {
			mLeftTempAdd.setOnTouchListener(this);
		}

		if (mLeftTempDec != null) {
			mLeftTempDec.setOnTouchListener(this);
		}
	
		mWindLevelAdd_8 = findViewById(R.id.air_set_fan_add);
		if (mWindLevelAdd_8 != null) {
			mWindLevelAdd_8.setOnTouchListener(this);
		}
		mWindLevelDec_8 = findViewById(R.id.air_set_fan_dec);
		if (mWindLevelDec_8 != null) {
			mWindLevelDec_8.setOnTouchListener(this);
		}
		mShowWindLevelBar_8 = findViewById(R.id.air_set_fan_view);

		if (mRightTempAdd != null) {
			mRightTempAdd.setOnTouchListener(this);
		}

		if (mRightTempDec != null) {
			mRightTempDec.setOnTouchListener(this);
		}

		mAir_set_up_btn = findViewById(R.id.air_set_up_btn);
		if (mAir_set_up_btn != null) {
			mAir_set_up_btn.setOnTouchListener(this);
		}

		mAir_set_horizontal_btn = findViewById(R.id.air_set_horizontal_btn);
		if (mAir_set_horizontal_btn != null) {
			mAir_set_horizontal_btn.setOnTouchListener(this);
		}

		mAir_set_down_btn = findViewById(R.id.air_set_down_btn);
		if (mAir_set_down_btn != null) {
			mAir_set_down_btn.setOnTouchListener(this);
		}

		mAir_set_mode = findViewById(R.id.air_set_air_mode);
		if (mAir_set_mode != null) {
			mAir_set_mode.setOnTouchListener(this);
		}
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_Raise_RENAULT_TK_KADJAR_L){
			mAir_set_mode.setVisibility(View.VISIBLE);
		}

		mAir_set_dual = findViewById(R.id.air_set_dual);
		if (mAir_set_dual != null) {
			mAir_set_dual.setOnTouchListener(this);
		}

		mAir_set_ac = findViewById(R.id.air_set_ac);
		if (mAir_set_ac != null) {
			mAir_set_ac.setOnTouchListener(this);
		}

		
		mAir_set_cycle_btn= findViewById(R.id.air_set_cycle);
		if (mAir_set_cycle_btn != null) {
			mAir_set_cycle_btn.setOnTouchListener(this);
		}


		mAir_set_Autocycle_btn =  findViewById(R.id.air_set_cycle_auto);
		if (mAir_set_Autocycle_btn != null) {
			mAir_set_Autocycle_btn.setOnTouchListener(this);
		}

		mAir_set_air_off =  findViewById(R.id.air_set_air_off_on);
		if (mAir_set_air_off != null) {
			mAir_set_air_off.setOnTouchListener(this);
		}
		
		mAir_set_FrontHeat =  findViewById(R.id.air_set_fornt_heat);
		if (mAir_set_FrontHeat != null) {
			mAir_set_FrontHeat.setOnTouchListener(this);
		}
		
		mAir_set_Auto =  findViewById(R.id.air_set_auto);
		if (mAir_set_Auto != null) {
			mAir_set_Auto.setOnTouchListener(this);
		}
		mAir_set_RearHeat =  findViewById(R.id.air_set_back_heat);
		if (mAir_set_RearHeat != null) {
			mAir_set_RearHeat.setOnTouchListener(this);
		}
		mAir_set_Soft =  findViewById(R.id.air_set_air_soft);
		if (mAir_set_Soft != null) {
			mAir_set_Soft.setOnTouchListener(this);
		}
		mAir_set_FAST =  findViewById(R.id.air_set_air_fast);
		if (mAir_set_FAST != null) {
			mAir_set_FAST.setOnTouchListener(this);
		}
		mAir_set_NORMAL =  findViewById(R.id.air_set_air_normal);
		if (mAir_set_NORMAL != null) {
			if (CanApp.getCanBusType() == AutoCanBusType.eCBT_Rasie_RENAULT_mid
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_Raise_RENAULT_15_cb_high) {
				mAir_set_NORMAL.setVisibility(View.GONE);
			}
			mAir_set_NORMAL.setOnTouchListener(this);
		}
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
		if (!hidden) {
			if (proData != null) {
				proData.mCanShowAirWindow = false;
				proData.HideMsg();
				Refresh(CanBaseData.CanAirType, 0x00);
			}
		} else {
			if (proData != null) {
				proData.mCanShowAirWindow = true;
			}
		}
	}

	public void onPause() {
		super.onPause();

	}

	void setImageBtViewSrc(View v, int id) {
		if (v != null) {
			((ImageButton) v).setImageResource(id);
		}
		
	}

	void setImageBtViewBg(View v, int id) {
		if (v != null) {
			((ImageButton) v).setBackgroundResource(id);
		}
		
	}

	@Override
	public boolean onTouch(View v, MotionEvent event) {
		// TODO Auto-generated method stub
		CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
		if (proData == null)
			return false;
		int key = v.getId();
		switch (key) {
		case R.id.air_set_left_t_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewSrc(v, R.drawable.air_t_add_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewSrc(v, R.drawable.air_t_add_n);
			}
			break;
		case R.id.air_set_left_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewSrc(v, R.drawable.air_t_dec_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewSrc(v, R.drawable.air_t_dec_n);
			}
			break;
		case R.id.air_set_fan_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewSrc(v, R.drawable.air_fan_dec_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewSrc(v, R.drawable.air_fan_dec_n);
			}
			break;
		case R.id.air_set_fan_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewSrc(v, R.drawable.air_fan_add_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewSrc(v, R.drawable.air_fan_add_n);
			}
			break;
		case R.id.air_set_air_fast:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.ait_btn_small_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewBg(v, R.drawable.ait_btn_small_n);
			}
			break;
		case R.id.air_set_air_normal:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.ait_btn_small_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewBg(v, R.drawable.ait_btn_small_n);
			}
			break;
		case R.id.air_set_air_soft:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.ait_btn_small_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewBg(v, R.drawable.ait_btn_small_n);
			}
			break;
		case R.id.air_set_right_t_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
			
				setImageBtViewSrc(v, R.drawable.air_t_add_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewSrc(v, R.drawable.air_t_add_n);
			}
			break;
		case R.id.air_set_right_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewSrc(v, R.drawable.air_t_dec_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewSrc(v, R.drawable.air_t_dec_n);
			}
			break;
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				if (proData.mOpen != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_p);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_p);
				}
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x01, 0);
				if (proData.mOpen != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_dual:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				if (proData.mDual != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_p);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_p);
				}
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mDual != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				if (proData.mAutoSmall != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_p);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_p);
				}
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x04, 0);
				if (proData.mAutoSmall != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_ac:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x02, 1);
				if (proData.mAC != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_p);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_p);
				}
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x02, 0);
				if (proData.mAC != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_up_btn:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mUpWind != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_horizontal_btn:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mParallelWind != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_down_btn:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mDownWind != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_fornt_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_1_p);
			}else if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewBg(v, R.drawable.air_btn_n);
			}
			break;	
		case R.id.air_set_back_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_1_p);
			}else if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewBg(v, R.drawable.air_btn_n);
			}
			break;	
		case R.id.air_set_cycle:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_1_p);
			}else if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewBg(v, R.drawable.air_btn_n);
			}
			break;	
		case R.id.air_set_cycle_auto:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_1_p);
			}else if (event.getAction() == MotionEvent.ACTION_UP) {
				setImageBtViewBg(v, R.drawable.air_btn_n);
			}
			break;
		case R.id.air_set_air_mode:
			break;
		default:
			break;
		}
		mDecorder.callBackOnTouch(v, event);
		Refresh(CanBaseData.CanAirType, 0x00);
		return false;
	}
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.renault_air_set_all;
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanAirType != type) {
			return;
		}
		CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
		if (proData == null)
			return;
		if (proData.mOpen != 1) {
			setImageBtViewBg(mAir_set_air_off, R.drawable.air_btn_n);
			setImageBtViewSrc(mAir_set_air_off, R.drawable.air_off);
		} else {
			setImageBtViewBg(mAir_set_air_off, R.drawable.air_btn_1_n);
			setImageBtViewSrc(mAir_set_air_off, R.drawable.air_off);
		}

		if (proData.mDual != 1) {
			setImageBtViewBg(mAir_set_dual, R.drawable.air_btn_n);
		} else {
			setImageBtViewBg(mAir_set_dual, R.drawable.air_btn_1_n);
		}

		if (proData.mAC != 1) {
			setImageBtViewBg(mAir_set_ac, R.drawable.air_btn_n);
		} else {
			setImageBtViewBg(mAir_set_ac, R.drawable.air_btn_1_n);
		}

		if (proData.mCycle != 1) {
			setImageBtViewBg(mAir_set_cycle_btn, R.drawable.air_btn_1_n);
			setImageBtViewSrc(mAir_set_cycle_btn, R.drawable.raise_cycle_out);
		} else {
			setImageBtViewBg(mAir_set_cycle_btn, R.drawable.air_btn_1_n);
			setImageBtViewSrc(mAir_set_cycle_btn, R.drawable.raise_cycle_in);
		}
		
		if (proData.mAQS != 1) {
			setImageBtViewBg(mAir_set_Autocycle_btn, R.drawable.air_btn_n);
		} else {
			setImageBtViewBg(mAir_set_cycle_btn, R.drawable.air_btn_n);
			setImageBtViewBg(mAir_set_Autocycle_btn, R.drawable.air_btn_1_n);
		}

		// 温度
		mTvShowLetfTemp.setText(proData.mLeftTemperatureStr);
		mTvShowRightTemp.setText(proData.mRightTemperatureStr);

		// 风速
		if (mShowWindLevelBar_8 != null) {
			switch (proData.mWindSpeed) {
			case 0:
				mShowWindLevelBar_8.setImageResource(R.drawable.air_fan_0);
				break;
			case 1:
				mShowWindLevelBar_8.setImageResource(R.drawable.air_fan_1);
				break;
			case 2:
				mShowWindLevelBar_8.setImageResource(R.drawable.air_fan_2);
				break;
			case 3:
				mShowWindLevelBar_8.setImageResource(R.drawable.air_fan_3);
				break;
			case 4:
				mShowWindLevelBar_8.setImageResource(R.drawable.air_fan_4);
				break;
			case 5:
				mShowWindLevelBar_8.setImageResource(R.drawable.air_fan_5);
				break;
			case 6:
				mShowWindLevelBar_8.setImageResource(R.drawable.air_fan_6);
				break;
			case 7:
				mShowWindLevelBar_8.setImageResource(R.drawable.air_fan_7);
				break;
			case 8:
				mShowWindLevelBar_8.setImageResource(R.drawable.air_fan_8);
				break;
			default:
				break;
			}
		}
		
		// 吹风模式
		if (proData.mUpWind == 0x01) {
			setImageBtViewBg(mAir_set_up_btn, R.drawable.air_btn_1_n);
		} else {
			setImageBtViewBg(mAir_set_up_btn, R.drawable.air_btn_n);
		}
		if (proData.mParallelWind == 0x01) {
			setImageBtViewBg(mAir_set_horizontal_btn, R.drawable.air_btn_1_n);
		} else {
			setImageBtViewBg(mAir_set_horizontal_btn, R.drawable.air_btn_n);
		}
		if (proData.mDownWind == 0x01) {
			setImageBtViewBg(mAir_set_down_btn, R.drawable.air_btn_1_n);
		} else {
			setImageBtViewBg(mAir_set_down_btn, R.drawable.air_btn_n);
		}

		switch(100*proData.mUpWind + 10*proData.mParallelWind + proData.mDownWind){
			case 1:
				setImageBtViewBg(mAir_set_mode, R.drawable.raise_wind_down);
				break;
			case 10:
				setImageBtViewBg(mAir_set_mode, R.drawable.raise_wind_horizontal);
				break;
			case 11:
				setImageBtViewBg(mAir_set_mode, R.drawable.raise_wind_horizontal_down);
				break;
			case 100:
				setImageBtViewBg(mAir_set_mode, R.drawable.raise_wind_up);
				break;
			case 101:
				setImageBtViewBg(mAir_set_mode, R.drawable.raise_wind_up_down);
				break;
			case 110:
				setImageBtViewBg(mAir_set_mode, R.drawable.raise_wind_up_horizontal);
				break;
			case 111:
				setImageBtViewBg(mAir_set_mode, R.drawable.raise_wind_up_all);
				break;
			default:
				setImageBtViewBg(mAir_set_mode, R.drawable.raise_wind_null);
				break;
		}
		
		if (proData.mAutoMode != 1) {
			setImageBtViewBg(mAir_set_Auto, R.drawable.air_btn_n);
		}
		else {
			setImageBtViewBg(mAir_set_Auto, R.drawable.air_btn_1_n);
		}

		if (proData.mMaxFront != 1) {
			setImageBtViewBg(mAir_set_FrontHeat, R.drawable.air_btn_n);
		}
		else {
			setImageBtViewBg(mAir_set_FrontHeat, R.drawable.air_btn_1_n);
		}
		if (proData.mRear != 1) {
			setImageBtViewBg(mAir_set_RearHeat, R.drawable.air_btn_n);
		}
		else {
			setImageBtViewBg(mAir_set_RearHeat, R.drawable.air_btn_1_n);
		}
		
		if (proData.mSoftWind != 1) {
			setImageBtViewBg(mAir_set_Soft, R.drawable.air_btn_n);
		}
		else {
			setImageBtViewBg(mAir_set_Soft, R.drawable.air_btn_1_n);
		}
		
		if (proData.mFastWind != 1) {
			setImageBtViewBg(mAir_set_FAST, R.drawable.air_btn_n);
		}
		else {
			setImageBtViewBg(mAir_set_FAST, R.drawable.air_btn_1_n);
		}
		
		if (proData.mNormalWind != 1) {
			setImageBtViewBg(mAir_set_NORMAL, R.drawable.air_btn_n);
		}
		else {
			setImageBtViewBg(mAir_set_NORMAL, R.drawable.air_btn_1_n);
		}

	}
}
