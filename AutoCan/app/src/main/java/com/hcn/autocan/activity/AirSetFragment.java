package com.hcn.autocan.activity;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.View.CanAirWindow;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R; 
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.Util;

public class AirSetFragment extends BaseFragment implements OnTouchListener,
		OnClickListener {

	ImageButton mLeftTempAdd = null;
	TextView mTvShowLetfTemp = null;
	ImageButton mLeftTempDec = null;

	ImageButton mWindLevelDec = null;
	ImageView mShowWindLevel = null;
	ImageButton mWindLevelAdd = null;

	ImageButton mWindLevelDec_7 = null;
	ProgressBar mShowWindLevelBar_7 = null;
	ImageButton mWindLevelAdd_7 = null;

	ImageButton mAir_set_cycle_btn = null;

	ImageButton mRightTempAdd = null;
	TextView mTvShowRightTemp = null;
	ImageButton mRightTempDec = null;

	ImageButton mAir_set_air_off_on = null;
	ImageButton mAir_set_dual = null;
	ImageButton mAir_set_ac = null;

	ImageButton mAir_set_up_btn = null;
	ImageButton mAir_set_horizontal_btn = null;
	ImageButton mAir_set_down_btn = null;

	ImageButton mAir_set_add_rear_t = null;

	ImageButton mAir_set_Rear = null;
	ImageButton mAir_set_ac_cycle = null;
	ImageButton mAir_set_fen_level = null;

	ImageButton mAir_set_Auto2 = null;

	ImageButton mAir_set_left_heat_show = null;

	ImageButton mAir_set_right_heat_show = null;

	ImageButton mAir_set_clean_air = null;

	ImageButton mAirSWCHeating = null;

	int mCurBtnIndexType = 0;
	View mFan_7 = null;
	View mFan_8 = null;

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
		if (proData != null) {
			proData.mCanShowAirWindow = false;
			proData.HideMsg();
		}
		Refresh(CanBaseData.CanAirType, 0x00);
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		mLeftTempAdd = findViewById(R.id.air_set_left_t_add_1);
		mTvShowLetfTemp = findViewById(R.id.air_set_left_t_show_1);
		mLeftTempDec = findViewById(R.id.air_set_left_t_dec_1);

		mRightTempAdd = findViewById(R.id.air_set_right_t_add_1);
		mTvShowRightTemp = findViewById(R.id.air_set_right_t_show_1);
		mRightTempDec = findViewById(R.id.air_set_right_t_dec_1);

		mAir_set_clean_air = findViewById(R.id.air_set_clean_air);

		if (mAir_set_clean_air != null) {
			mAir_set_clean_air.setOnClickListener(this);
			mAir_set_clean_air.setOnTouchListener(this);
		}
		mAirSWCHeating = findViewById(R.id.air_swc_heating);
		if (mAirSWCHeating != null) {
			mAirSWCHeating.setOnClickListener(this);
			mAirSWCHeating.setOnTouchListener(this);
		}

		if (mLeftTempAdd != null) {
			mLeftTempAdd.setOnClickListener(this);
		}

		if (mLeftTempDec != null) {
			mLeftTempDec.setOnClickListener(this);
		}
		mWindLevelDec = findViewById(R.id.air_set_fan_dec);
		if (mWindLevelDec != null) {
			mWindLevelDec.setOnClickListener(this);
		}
		mShowWindLevel = findViewById(R.id.air_set_fan_view);

		mWindLevelAdd = findViewById(R.id.air_set_fan_add);
		if (mWindLevelAdd != null) {
			mWindLevelAdd.setOnClickListener(this);
		}

		mWindLevelAdd_7 = findViewById(R.id.air_set_fan_add_7);
		if (mWindLevelAdd_7 != null) {
			mWindLevelAdd_7.setOnClickListener(this);
		}
		mWindLevelDec_7 = findViewById(R.id.air_set_fan_dec_7);
		if (mWindLevelDec_7 != null) {
			mWindLevelDec_7.setOnClickListener(this);
		}
		mShowWindLevelBar_7 = findViewById(R.id.air_set_progressBar_7);

		mFan_7 = findViewById(R.id.air_set_fun_layout_7);
		mFan_8 = findViewById(R.id.air_set_fun_layout_8);

		mFan_7.setVisibility(View.VISIBLE);
		mFan_8.setVisibility(View.GONE);

		if (mRightTempAdd != null) {
			mRightTempAdd.setOnClickListener(this);
		}

		if (mRightTempDec != null) {
			mRightTempDec.setOnClickListener(this);
		}

		mAir_set_up_btn = findViewById(R.id.air_set_up_btn);
		if (mAir_set_up_btn != null) {
			mAir_set_up_btn.setOnClickListener(this);
			mAir_set_up_btn.setOnTouchListener(this);
		}

		mAir_set_horizontal_btn = findViewById(R.id.air_set_horizontal_btn);
		if (mAir_set_horizontal_btn != null) {
			mAir_set_horizontal_btn.setOnClickListener(this);
			mAir_set_horizontal_btn.setOnTouchListener(this);
		}

		mAir_set_down_btn = findViewById(R.id.air_set_down_btn);
		if (mAir_set_down_btn != null) {
			mAir_set_down_btn.setOnClickListener(this);
			mAir_set_down_btn.setOnTouchListener(this);
		}

		mAir_set_air_off_on = findViewById(R.id.air_set_air_off_on2);
		if (mAir_set_air_off_on != null) {
			mAir_set_air_off_on.setOnClickListener(this);
			mAir_set_air_off_on.setOnTouchListener(this);
		}
		mAir_set_dual = findViewById(R.id.air_set_dual2);
		if (mAir_set_dual != null) {
			mAir_set_dual.setOnClickListener(this);
			mAir_set_dual.setOnTouchListener(this);
		}
		mAir_set_Rear = findViewById(R.id.air_set_Rear2);
		if (mAir_set_Rear != null) {
			mAir_set_Rear.setOnClickListener(this);
			mAir_set_Rear.setOnTouchListener(this);
		}
		mAir_set_ac = findViewById(R.id.air_set_ac2);
		if (mAir_set_ac != null) {
			mAir_set_ac.setOnClickListener(this);
			mAir_set_ac.setOnTouchListener(this);
		}
		mAir_set_ac_cycle = findViewById(R.id.air_set_ac_cycle2);
		if (mAir_set_ac_cycle != null) {
			mAir_set_ac_cycle.setOnClickListener(this);
			mAir_set_ac_cycle.setOnTouchListener(this);
		}
		
		mAir_set_cycle_btn= findViewById(R.id.air_set_cycle_btn);
		if (mAir_set_cycle_btn != null) {
			mAir_set_cycle_btn.setOnTouchListener(this);
		}
		
		mAir_set_fen_level = findViewById(R.id.air_set_fen_level2);
		if (mAir_set_fen_level != null) {
			mAir_set_fen_level.setOnClickListener(this);
			mAir_set_fen_level.setOnTouchListener(this);
		}
		mAir_set_Auto2 = findViewById(R.id.air_set_Auto2);
		if (mAir_set_Auto2 != null) {
			mAir_set_Auto2.setOnClickListener(this);
			mAir_set_Auto2.setOnTouchListener(this);
			setImageBtViewBg(mAir_set_Auto2, R.drawable.air_btn_bg_2);
			setImageBtViewSrc(mAir_set_Auto2, R.drawable.air_auto);
		}

		mAir_set_left_heat_show = findViewById(R.id.air_set_left_heat);
		if (mAir_set_left_heat_show != null) {
			mAir_set_left_heat_show.setOnTouchListener(this);
		}

		mAir_set_right_heat_show = findViewById(R.id.air_set_right_heat);
		if (mAir_set_right_heat_show != null) {
			mAir_set_right_heat_show.setOnTouchListener(this);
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

	// 获取左座椅加热
	private int getheatleftSrcId(int index) {
		int id = R.drawable.raise_vvv_heat_left0;
		switch (index) {
		case 0:
			id = R.drawable.raise_vvv_heat_left0;
			break;
		case 1:
			id = R.drawable.raise_vvv_heat_left1;
			break;
		case 2:
			id = R.drawable.raise_vvv_heat_left2;
			break;
		case 3:
			id = R.drawable.raise_vvv_heat_left3;
			break;
		default:
			break;
		}
		return id;
	}

	// 获取右座椅加热
	private int getheatRightSrcId(int index) {
		int id = R.drawable.raise_vvv_heat_right0;
		switch (index) {
		case 0:
			id = R.drawable.raise_vvv_heat_right0;
			break;
		case 1:
			id = R.drawable.raise_vvv_heat_right1;
			break;
		case 2:
			id = R.drawable.raise_vvv_heat_right2;
			break;
		case 3:
			id = R.drawable.raise_vvv_heat_right3;
			break;
		default:
			break;
		}
		return id;
	}

	void setImageBtViewSrc(View v, int id) {

		((ImageButton) v).setImageResource(id);
	}

	void setImageBtViewBg(View v, int id) {
		((ImageButton) v).setBackgroundResource(id);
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
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x0E, 1);
				setImageBtViewSrc(v, R.drawable.air_t_add_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x0E, 0);
				setImageBtViewSrc(v, R.drawable.air_t_add_n);
			}
			break;
		case R.id.air_set_left_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x0f, 1);
				setImageBtViewSrc(v, R.drawable.air_t_dec_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x0f, 0);
				setImageBtViewSrc(v, R.drawable.air_t_dec_n);
			}
			break;
		case R.id.air_set_fan_dec:
		case R.id.air_set_fan_dec_7:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x0d, 1);
				setImageBtViewSrc(v, R.drawable.air_fan_dec_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x0d, 0);
				setImageBtViewSrc(v, R.drawable.air_fan_dec_n);
			}
			break;
		case R.id.air_set_fan_add:
		case R.id.air_set_fan_add_7:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x0c, 1);
				setImageBtViewSrc(v, R.drawable.air_fan_add_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x0c, 0);
				setImageBtViewSrc(v, R.drawable.air_fan_add_n);
			}
			break;
		case R.id.air_set_left_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.ait_btn_small_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//.SendData(CanDataBaseDecorder.canBusAir_Set, 0xad, (proData.mLeftSeat+1)%3);
				setImageBtViewBg(v, R.drawable.ait_btn_small_n);
			}
			break;
		case R.id.air_set_cycle_btn:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.ait_btn_small_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mCycle == 1) {
					//CanbusProcessProxy.getInstance().getProtocol()
							//.SendData(CanDataBaseDecorder.canBusAir_Set, 0xBF, 0);
				} else {
					//CanbusProcessProxy.getInstance().getProtocol()
							//.SendData(CanDataBaseDecorder.canBusAir_Set, 0xBF, 1);
				}
				setImageBtViewBg(v, R.drawable.ait_btn_small_n);
			}
			break;
		case R.id.air_set_right_heat:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.ait_btn_small_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//.SendData(CanDataBaseDecorder.canBusAir_Set, 0xae, (proData.mRightSeat+1)%3);
				setImageBtViewBg(v, R.drawable.ait_btn_small_n);
			}
			break;
		case R.id.air_set_right_t_add:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x10, 1);
				setImageBtViewSrc(v, R.drawable.air_t_add_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x10, 0);
				setImageBtViewSrc(v, R.drawable.air_t_add_n);
			}
			break;
		case R.id.air_set_right_t_dec:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x11, 1);
				setImageBtViewSrc(v, R.drawable.air_t_dec_p);
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x11, 0);
				setImageBtViewSrc(v, R.drawable.air_t_dec_n);
			}
			break;
		case R.id.air_set_air_off_on:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x01, 1);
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
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x03, 1);
				if (proData.mDual != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_p);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_p);
				}
			}
			if (event.getAction() == MotionEvent.ACTION_UP) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x03, 0);
				if (proData.mDual != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_auto:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0x04, 1);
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
		case R.id.air_set_air_off_on2:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mOpen != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);

				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_dual2:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mDual != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_Rear2:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mRearLock != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_ac2:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mAC != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_ac_cycle2:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mCycle != 0x01) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}
			}
			break;
		case R.id.air_set_fen_level2:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mOpen != 1) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}

			}
			break;
		case R.id.air_set_clean_air:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mCleanAir != 1) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}

			}
			break;
		case R.id.air_swc_heating:
			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				setImageBtViewBg(v, R.drawable.air_btn_p);
			} else if (event.getAction() == MotionEvent.ACTION_UP) {
				if (proData.mSteeringWheelHeating != 1) {
					setImageBtViewBg(v, R.drawable.air_btn_n);
				} else {
					setImageBtViewBg(v, R.drawable.air_btn_1_n);
				}

			}
			break;
		default:
			break;
		}
		return false;
	}

	@Override
	public void onClick(View arg0) {
		// TODO Auto-generated method stub
		CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
		if (proData == null)
			return;
		int key = arg0.getId();
		switch (key) {
		case R.id.air_set_left_t_add:
		case R.id.air_set_left_t_add_1:
			//CanbusProcessProxy.getInstance().getProtocol()
			//.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB8, 0x01);
			break;
		case R.id.air_set_left_t_dec:
		case R.id.air_set_left_t_dec_1:
			//CanbusProcessProxy.getInstance().getProtocol()
			//.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB8, 0x00);
			break;
		case R.id.air_set_fan_add_7:
			if (proData.mWindSpeed < 7) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB7, proData.mWindSpeed + 1);
			} 
			break;
		case R.id.air_set_fan_dec_7:

			if (proData.mWindSpeed > 0) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB7, proData.mWindSpeed - 1);
			}
			break;

		case R.id.air_set_up_btn:
			if (proData.mUpWind == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB6, 0);
			} else {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB6, 1);
			}
			break;
		case R.id.air_set_horizontal_btn:
			if (proData.mParallelWind == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB4, 0);
			} else {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB4, 1);
			}
			break;
		case R.id.air_set_down_btn:
			if (proData.mDownWind == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB5, 0);
			} else {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB5, 1);
			}
			break;
		case R.id.air_set_right_t_add:
		case R.id.air_set_right_t_add_1:
			//CanbusProcessProxy.getInstance().getProtocol()
			//.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB9, 0x01);
			break;
		case R.id.air_set_right_t_dec:
		case R.id.air_set_right_t_dec_1:
			//CanbusProcessProxy.getInstance().getProtocol()
			//.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB9, 0x00);
			break;
		case R.id.air_set_air_off_on2:
			if (proData.mOpen == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB2, 0);
			} else {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB2, 1);
			}
			break;
		case R.id.air_set_dual2:
			if (proData.mDual == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB3, 0);
			} else {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB3, 1);
			}
			break;
		case R.id.air_set_Rear2:
			if (proData.mRearLock == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xBC, 1);
			} else {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xBC, 0);
			}
			break;
		case R.id.air_set_ac_cycle2:
			if (proData.mCycle == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xBF, 0);
			} else {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xBF, 1);
			}
			break;
		case R.id.air_set_fen_level2:
			if (proData.mWindProfile <= 0) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB1, 1);
			} else if (proData.mWindProfile == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB1, 2);
			} else if (proData.mWindProfile >= 2) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xB1, 0);
			}
			break;
		case R.id.air_set_ac2:
			if (proData.mAC == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xBE, 0);
			} else {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xBE, 1);
			}
			break;
		case R.id.air_set_Auto2:
			onCreateDialog();
			break;
		case R.id.air_set_clean_air:
			if (proData.mCleanAir == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xAF, 0);
			} else {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xAF, 1);
			}
			break;
		case R.id.air_swc_heating:
			if (proData.mSteeringWheelHeating == 1) {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xAC, 0);
			} else {
				//CanbusProcessProxy.getInstance().getProtocol()
				//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xAC, 1);
			}
			break;
		}
	}

	protected Dialog onCreateDialog() {
		Dialog dialog = null;
		AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
		builder.setTitle(R.string.Preset);
		int[] valueArrayId = {R.string.Manual, R.string.Auto, R.string.acmax, R.string.maxfront };
		final String[] strings = new String[valueArrayId.length];
		for (int i = 0; i < strings.length; i++) {
			strings[i] = getResources().getString(valueArrayId[i]);
		}

		builder.setSingleChoiceItems(strings, mCurBtnIndexType,
				new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						//CanbusProcessProxy
						//		.getInstance()
						//		.getProtocol()
						//		.SendData(CanDataBaseDecorder.canBusAir_Set, 0xBB,
						//				which);
						dialog.cancel();
					}
				});
		builder.setNegativeButton(R.string.Cancel,
				new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {

					}
				});
		builder.show();

		return dialog;

	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		if(Util.getAirReverseFlag()!=0){
			return R.layout.air_set_reverse;
		}

		return R.layout.air_set;
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		CanAirWindow proData = (CanApp.GetInstance().getAirWindow());
		if (proData == null)
			return;
		if (proData.mOpen != 1) {
			setImageBtViewBg(mAir_set_air_off_on, R.drawable.air_btn_n);
			setImageBtViewBg(mAir_set_fen_level, R.drawable.air_btn_n);
			setImageBtViewSrc(mAir_set_air_off_on, R.drawable.air_off);
		} else {
			setImageBtViewBg(mAir_set_air_off_on, R.drawable.air_btn_1_n);
			setImageBtViewBg(mAir_set_fen_level, R.drawable.air_btn_1_n);
			setImageBtViewSrc(mAir_set_air_off_on, R.drawable.air_on);
		}

		if (proData.mDual != 1) {
			setImageBtViewBg(mAir_set_dual, R.drawable.air_btn_n);
		} else {
			setImageBtViewBg(mAir_set_dual, R.drawable.air_btn_1_n);
		}

		if (proData.mRearLock != 1) {
			setImageBtViewBg(mAir_set_Rear, R.drawable.air_btn_n);
		} else {
			setImageBtViewBg(mAir_set_Rear, R.drawable.air_btn_1_n);
		}

		if (proData.mAC != 1) {
			setImageBtViewBg(mAir_set_ac, R.drawable.air_btn_n);
		} else {
			setImageBtViewBg(mAir_set_ac, R.drawable.air_btn_1_n);
		}

		if (proData.mCycle != 1) {
			setImageBtViewBg(mAir_set_ac_cycle, R.drawable.air_btn_n);
			setImageBtViewSrc(mAir_set_ac_cycle, R.drawable.raise_cycle_out);
			setImageBtViewSrc(mAir_set_cycle_btn, R.drawable.raise_cycle_out);
		} else {
			setImageBtViewBg(mAir_set_ac_cycle, R.drawable.air_btn_1_n);
			setImageBtViewSrc(mAir_set_ac_cycle, R.drawable.raise_cycle_in);
			setImageBtViewSrc(mAir_set_cycle_btn, R.drawable.raise_cycle_in);
		}

		if (proData.mWindProfile == 0) {
			// setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_1_n);
			setImageBtViewSrc(mAir_set_fen_level, R.drawable.autof_low_1);
		} else if (proData.mWindProfile == 1) {
			// setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_1_n);
			setImageBtViewSrc(mAir_set_fen_level, R.drawable.autof_m_1);
		} else if (proData.mWindProfile == 2) {
			// setImageBtViewBg(mAir_set_fen_level,R.drawable.air_btn_1_n);
			setImageBtViewSrc(mAir_set_fen_level, R.drawable.autof_s_1);
		}
		// 温度
		if (proData.mLeftTemperature == 0) {
			mTvShowLetfTemp.setText("LOW");
		} else if (proData.mLeftTemperature == 0x1f) {
			mTvShowLetfTemp.setText("HI");
		} else if (proData.mLeftTemperature > 0
				&& 0x1c >= proData.mLeftTemperature) {

			if (proData.mUnit == 1) {
				int ltempInt = (int) (proData.mLeftTemperature + 59);
				mTvShowLetfTemp.setText(String.format("%d", ltempInt));
			} else {
				float ltemp = (proData.mLeftTemperature) * 0.5f + 15.5f;
				mTvShowLetfTemp.setText(String.format("%.1f", ltemp));
			}

		}

		if (proData.mRightTemperature == 0) {
			mTvShowRightTemp.setText("LOW");
		} else if (proData.mRightTemperature == 0x1f) {
			mTvShowRightTemp.setText("HI");
		} else if (proData.mRightTemperature > 0
				&& 0x1C >= proData.mRightTemperature) {
			if (proData.mUnit == 1) {
				int rtempInt = (int) (proData.mRightTemperature + 59);
				mTvShowRightTemp.setText(String.format("%d", rtempInt));
			} else {
				float rtemp = (proData.mRightTemperature) * 0.5f + 15.5f;
				mTvShowRightTemp.setText(String.format("%.1f", rtemp));
			}
		}

		// 风速
		if (mShowWindLevelBar_7 != null) {
			mShowWindLevelBar_7.setMax(7);
			if (proData.mAutoSmall == 1) {
				mShowWindLevelBar_7.setProgress(0);
			} else {
				mShowWindLevelBar_7.setProgress(proData.mWindSpeed);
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
		if (proData.mAutoSmall == 1) {
			mCurBtnIndexType = 1;
		} else if (proData.mACMax == 1) {
			mCurBtnIndexType = 2;
		} else if (proData.mMaxFront == 1) {
			mCurBtnIndexType = 3;
		} else {
			mCurBtnIndexType = 0;
		}

		if (mCurBtnIndexType == 1) {
			setImageBtViewSrc(mAir_set_Auto2, R.drawable.air_auto);
			setImageBtViewBg(mAir_set_Auto2, R.drawable.air_btn_1_n);
		} else if (mCurBtnIndexType == 2) {
			setImageBtViewSrc(mAir_set_Auto2, R.drawable.raise_vvv_acmax);
			setImageBtViewBg(mAir_set_Auto2, R.drawable.air_btn_1_n);
		} else if (mCurBtnIndexType == 3) {
			setImageBtViewSrc(mAir_set_Auto2, R.drawable.raise_vvv_fornt1);
			setImageBtViewBg(mAir_set_Auto2, R.drawable.air_btn_1_n);
		} else {
			//添加手动图片
			setImageBtViewBg(mAir_set_Auto2, R.drawable.air_btn_n);
		}

		mAir_set_left_heat_show
				.setImageResource(getheatleftSrcId(proData.mLeftSeat));
		mAir_set_right_heat_show
				.setImageResource(getheatRightSrcId(proData.mRightSeat));
		if (mAirSWCHeating != null
				&& mAir_set_clean_air != null) {
			if (proData.mSteeringWheelHeating == 0x01) {
				setImageBtViewBg(mAirSWCHeating,
						R.drawable.air_btn_1_n);
			} else {
				setImageBtViewBg(mAirSWCHeating,
						R.drawable.air_btn_n);
			}

			if (proData.mCleanAir == 0x01) {
				setImageBtViewBg(mAir_set_clean_air, R.drawable.air_btn_1_n);
			} else {
				setImageBtViewBg(mAir_set_clean_air, R.drawable.air_btn_n);
			}
		}
	}
}
