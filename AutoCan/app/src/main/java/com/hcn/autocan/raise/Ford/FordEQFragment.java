package com.hcn.autocan.raise.Ford;

import java.util.TreeMap;
import android.graphics.drawable.Drawable; 
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hcn.autocan.View.EqBalanceView;
import com.hcn.autocan.View.VerticalSeekBar;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class FordEQFragment extends BaseFragment implements
		View.OnClickListener {
	private VerticalSeekBar mTreSeekBar = null;
	private VerticalSeekBar mMidSeekBar = null;
	private VerticalSeekBar mBassSeekBar = null;
	private VerticalSeekBar mAttenuationSeekBar = null;
	private VerticalSeekBar mBalanceSeekBar = null;
	private FordEQDataInfo mDataInfo = null;

	private static final String TAG = FordEQFragment.class.getSimpleName();
	private TextView TextTRE;
	private TextView TextMid;
	private TextView TextBass;
	private TextView TextAttenuation;
	private TextView TextBalance;

	private Button btn_treb_add, btn_treb_sub, btn_mid_add, btn_mid_sub,
			btn_bass_add, btn_bass_sub;
	private Button btn_Attenuation_add;
	private Button btn_Attenuation_sub;
	private Button btn_Balance_add;
	private Button btn_Balance_sub;
	private Button btn_reset;
	private Button btn_reset_balance;
	private Button btn_eq_kind;

	//扩展全方位
	private Button btn_allround_add,btn_allround_sub;
	private TextView value_allround;
	//扩展EQ模式
	private Button btn_eq_mode_add,btn_eq_mode_sub;
	private TextView value_eq_mode;

	private TextView tv_SpeedOfLinkageVlue;
	private Button btn_SpeedOfLinkageAdd, btn_SpeedOfLinkageSub;

	//ADD for hiworld
	private TextView tv_SurroundSound;
	private LinearLayout ll_vol_bar, ll_vol_tag;
	private VerticalSeekBar mVolBar = null;
	private Button btn_vol_add;
	private Button btn_vol_sub;
	
	@Override
	protected int setLayoutResouceId() {
		return R.layout.ford_eq_fragment;
	}

	@Override
	protected void initView() {
		if (CanApp.GetInstance().getCanService() != null) {
			mDataInfo = (FordEQDataInfo) CanApp.GetInstance().getCanService()
					.getBaseDecorder().getPageDataInfo();
		}

		TextTRE = findViewById(R.id.TextTRE);
		TextMid = findViewById(R.id.TextMid);
		TextBass = findViewById(R.id.TextBass);
		TextAttenuation = findViewById(R.id.TextAttenuation);
		TextBalance = findViewById(R.id.TextBalance);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_18_RUIJIE){
			TextAttenuation.setText(getString(R.string.raise_backforward));
			TextBalance.setText(getString(R.string.raise_leftright));
		}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_FORD_19JNZ_PORT){
			TextAttenuation.setText(getString(R.string.raise_attenuation));
			TextBalance.setText(getString(R.string.raise_balance));
			TextView SpeedOfLinkage = (TextView)findViewById(R.id.SpeedOfLinkage);
			SpeedOfLinkage.setText(getString(R.string.speedLinkageVol));
		}

		btn_SpeedOfLinkageAdd = (Button) findViewById(R.id.btn_speed_add);
		btn_SpeedOfLinkageSub = (Button) findViewById(R.id.btn_speed_sub);
		tv_SpeedOfLinkageVlue = (TextView)findViewById(R.id.SpeedOfLinkageVlue);

		if (mDataInfo.m_bHaveSpeedOfLinkage) {
			btn_SpeedOfLinkageAdd.setOnClickListener(this);
			btn_SpeedOfLinkageAdd.setVisibility(View.VISIBLE);
			tv_SpeedOfLinkageVlue.setVisibility(View.VISIBLE);
			btn_SpeedOfLinkageSub.setOnClickListener(this);
			btn_SpeedOfLinkageSub.setVisibility(View.VISIBLE);
		} else {
			btn_SpeedOfLinkageAdd.setVisibility(View.GONE);
			tv_SpeedOfLinkageVlue.setVisibility(View.GONE);
			btn_SpeedOfLinkageSub.setVisibility(View.GONE);
		}
		
		((TextView)findViewById(R.id.eq_scaleMax)).setText(mDataInfo.m_bMaxBass/2+"");
        ((TextView)findViewById(R.id.eq_scaleMid)).setText("0");
        ((TextView)findViewById(R.id.eq_scaleMin)).setText(-1*mDataInfo.m_bMaxBass/2+"");


		mTreSeekBar = findViewById(R.id.TreSeekBar);
		mTreSeekBar.setMax(mDataInfo.m_bMaxTre);
		mTreSeekBar.setEnabled(false);

		mMidSeekBar = findViewById(R.id.MidSeekBar);
		mMidSeekBar.setMax(mDataInfo.m_bMaxMid);
		mMidSeekBar.setEnabled(false);
		mBassSeekBar = findViewById(R.id.BassSeekBar);
		mBassSeekBar.setMax(mDataInfo.m_bMaxBass);
		mBassSeekBar.setEnabled(false);
		
		mAttenuationSeekBar = findViewById(R.id.AttenuationSeekBar);
		mAttenuationSeekBar.setMax(mDataInfo.m_bMaxAttenuation);
		mAttenuationSeekBar.setEnabled(false);
		
		mBalanceSeekBar = findViewById(R.id.balanceSeekBar);
		mBalanceSeekBar.setMax(mDataInfo.m_bMaxBalance);
		mBalanceSeekBar.setEnabled(false);

		btn_treb_add = findViewById(R.id.btn_treb_add);
		btn_treb_add.setOnClickListener(this);
		btn_treb_sub = findViewById(R.id.btn_treb_sub);
		btn_treb_sub.setOnClickListener(this);
		btn_Attenuation_add = findViewById(R.id.btn_attenuation_add);
		btn_Attenuation_add.setOnClickListener(this);
		btn_Attenuation_sub = findViewById(R.id.btn_attenuation_sub);
		btn_Attenuation_sub.setOnClickListener(this);
		btn_Balance_add = findViewById(R.id.btn_balance_add);
		btn_Balance_add.setOnClickListener(this);
		btn_Balance_sub = findViewById(R.id.btn_balance_sub);
		btn_Balance_sub.setOnClickListener(this);
		btn_reset = findViewById(R.id.btn_reset_eq);
		btn_reset.setOnClickListener(this);
		btn_reset_balance = findViewById(R.id.btn_reset_balance);
		btn_reset_balance.setOnClickListener(this);
		btn_eq_kind=findViewById(R.id.btn_eq_kind);
		btn_eq_kind.setOnClickListener(this);
		if (mDataInfo.eq_kind_Visible==0){
			btn_eq_kind.setVisibility(View.GONE);
		}
		if (mDataInfo.m_bHaveReset) {
			btn_reset.setVisibility(View.VISIBLE);
		} else {
			btn_reset.setVisibility(View.GONE);
		}
		btn_mid_add = findViewById(R.id.btn_mid_add);
		btn_mid_add.setOnClickListener(this);
		btn_mid_sub = findViewById(R.id.btn_mid_sub);
		btn_mid_sub.setOnClickListener(this);
		btn_bass_add = findViewById(R.id.btn_bass_add);
		btn_bass_add.setOnClickListener(this);
		btn_bass_sub = findViewById(R.id.btn_bass_sub);
		btn_bass_sub.setOnClickListener(this);

		tv_SurroundSound = findViewById(R.id.tv_SurroundSound);
		tv_SurroundSound.setOnClickListener(this);
		ll_vol_bar = findViewById(R.id.layout_vol_bar);
		ll_vol_tag = findViewById(R.id.layout_vol_tag);
		mVolBar = findViewById(R.id.volSeekBar);
		mVolBar.setMax(mDataInfo.m_bMaxCurrVol);
		mVolBar.setEnabled(false);
		btn_vol_add = findViewById(R.id.btn_vol_add);
		btn_vol_add.setOnClickListener(this);
		btn_vol_sub = findViewById(R.id.btn_vol_sub);
		btn_vol_sub.setOnClickListener(this);
		
		if(mDataInfo.hasSurroundSound == true){
			tv_SurroundSound.setVisibility(View.VISIBLE);
			ll_vol_bar.setVisibility(View.VISIBLE);
			ll_vol_tag.setVisibility(View.VISIBLE);
			btn_reset_balance.setVisibility(View.VISIBLE);
		}

		btn_allround_add = findViewById(R.id.btn_all_round_add);
		btn_allround_add.setOnClickListener(this);
		btn_allround_sub = findViewById(R.id.btn_all_round_sub);
		btn_allround_sub.setOnClickListener(this);
		value_allround = findViewById(R.id.all_round_value);
		//
		if(mDataInfo.hasEqMode) {
			//当有EQ模式时显示第二行布局
			findViewById(R.id.row_2).setVisibility(View.VISIBLE);
			btn_eq_mode_add = findViewById(R.id.btn_eq_mode_add);
			btn_eq_mode_add.setOnClickListener(this);
			btn_eq_mode_sub = findViewById(R.id.btn_eq_mode_sub);
			btn_eq_mode_sub.setOnClickListener(this);
			value_eq_mode = findViewById(R.id.eq_mode_value);
		}

		updateEQ();
	}

	@Override
	protected void initData(Bundle arguments) {

	}

	public void updateEQ() {
		if (CanApp.GetInstance().getCanService() != null) {
			if (mDataInfo.m_bTre == mDataInfo.m_bMinTre) {
				mTreSeekBar.setProgress(0);
			} else {
				mTreSeekBar.setProgress(mDataInfo.m_bTre);
			}
			if (mDataInfo.m_bMid == mDataInfo.m_bMinMid) {
				mMidSeekBar.setProgress(0);
			} else {
				mMidSeekBar.setProgress(mDataInfo.m_bMid);
			}
			if (mDataInfo.m_bBass == mDataInfo.m_bMinBass) {
				mBassSeekBar.setProgress(0);
			} else {
				mBassSeekBar.setProgress(mDataInfo.m_bBass);
			}
			
			if (mDataInfo.m_bCurrVol == mDataInfo.m_bMinVol) {
				mVolBar.setProgress(0);
			} else {
				mVolBar.setProgress(mDataInfo.m_bCurrVol);
			}
			
			if (mDataInfo.m_attenuation == mDataInfo.m_bMinAttenuation) {
				mAttenuationSeekBar.setProgress(0);
			} else {
				mAttenuationSeekBar.setProgress(mDataInfo.m_attenuation);
			}
			if (mDataInfo.m_balance == mDataInfo.m_bMinBalance) {
				mBalanceSeekBar.setProgress(0);
			} else {
				mBalanceSeekBar.setProgress(mDataInfo.m_balance);
			}

			if (mDataInfo.title_tre.length() > 0) {
				TextTRE.setText(mDataInfo.title_tre);
			}

			if (mDataInfo.title_mid.length() > 0) {
				TextMid.setText(mDataInfo.title_mid);
			}

			if (mDataInfo.title_bass.length() > 0) {
				TextBass.setText(mDataInfo.title_bass);
			}


			if (mDataInfo.m_bHaveSpeedOfLinkage) {
				btn_SpeedOfLinkageAdd.setOnClickListener(this);
				btn_SpeedOfLinkageAdd.setVisibility(View.VISIBLE);
				tv_SpeedOfLinkageVlue.setVisibility(View.VISIBLE);
				btn_SpeedOfLinkageSub.setOnClickListener(this);
				btn_SpeedOfLinkageSub.setVisibility(View.VISIBLE);
				((TextView) findViewById(R.id.SpeedOfLinkage))
						.setVisibility(View.VISIBLE);
			} else {
				btn_SpeedOfLinkageAdd.setVisibility(View.GONE);
				tv_SpeedOfLinkageVlue.setVisibility(View.GONE);
				btn_SpeedOfLinkageSub.setVisibility(View.GONE);
				((TextView) findViewById(R.id.SpeedOfLinkage))
						.setVisibility(View.GONE);
			}
			if (tv_SpeedOfLinkageVlue != null) {
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FORD_15Kuga_CD){
					tv_SpeedOfLinkageVlue.setText(mDataInfo.m_bSpeedOfLinkage+"");
				}else {
					if (mDataInfo.m_bSpeedOfLinkage == 0) {
						tv_SpeedOfLinkageVlue.setText(getString(R.string.hw_gm_close));
					} else if (mDataInfo.m_bSpeedOfLinkage == 1) {
						tv_SpeedOfLinkageVlue.setText(getString(R.string.Low));
					} else if (mDataInfo.m_bSpeedOfLinkage == 2) {
						tv_SpeedOfLinkageVlue.setText(getString(R.string.Middle));
					} else if (mDataInfo.m_bSpeedOfLinkage == 3) {
						tv_SpeedOfLinkageVlue.setText(getString(R.string.High));
					}
				}
			}
			if(tv_SurroundSound != null){
				if(mDataInfo.mSurroundSound == 0){
					tv_SurroundSound.setText(getString(R.string.hw_ford_surr_0));
					@SuppressWarnings("deprecation")
					Drawable dra=getResources().getDrawable(R.drawable.toggle_button_off);
					dra.setBounds(0, 0, dra.getMinimumWidth(), dra.getMinimumHeight());
					tv_SurroundSound.setCompoundDrawables(null, null, dra, null);
				}
				else{
					tv_SurroundSound.setText(getString(R.string.hw_ford_surr_1));
					@SuppressWarnings("deprecation")
					Drawable dra=getResources().getDrawable(R.drawable.toggle_button_on);
					dra.setBounds(0, 0, dra.getMinimumWidth(), dra.getMinimumHeight());
					tv_SurroundSound.setCompoundDrawables(null, null, dra, null);
				}
			}
			if(value_allround != null){
				if(mDataInfo.all_round_value == 0) {
					value_allround.setText(getString(R.string.whole_car0));
				}else if(mDataInfo.all_round_value == 1) {
					value_allround.setText(getString(R.string.back_seat));
				}else if(mDataInfo.all_round_value == 2) {
					value_allround.setText(getString(R.string.driver_side));
				}
			}
			if(value_eq_mode != null){
				if(mDataInfo.eq_mode_value == 0) {
					value_eq_mode.setText(getString(R.string.hw_gm_close));
				}else if(mDataInfo.eq_mode_value == 1) {
					value_eq_mode.setText(getString(R.string.eq_pop_rock));
				}else if(mDataInfo.eq_mode_value == 2) {
					value_eq_mode.setText(getString(R.string.popular));
				}else if(mDataInfo.eq_mode_value == 3) {
					value_eq_mode.setText(getString(R.string.classical1));
				}else if(mDataInfo.eq_mode_value == 4) {
					value_eq_mode.setText(getString(R.string.str_key_speech));
				}
			}
			btn_eq_kind.setText("EQ"+mDataInfo.eq_kind);
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		if (CanBaseData.CanEQType == type) {
			updateEQ();
		}
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		super.onHiddenChanged(hidden);
		if (hidden) {
			// mBalanceView.monitorThreadStop();
		} else {
			// mBalanceView.monitorThreadStart();
			updateEQ();
		}
	}

	@Override
	public void onClick(View v) {
		Log.e(TAG, "v.id:" + v);
		if (mDataInfo != null) {
			mDataInfo.onClick(v);
		}
	}
}
