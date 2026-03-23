package com.hcn.autocan.hiworld.changan;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class HW_Changan_CX70_TPMSFragment extends BaseFragment {

	HW_CanData_ChangAn ChanganData = null;

	private TextView flpaTextView = null;
	private TextView fltempTextView = null;
	private TextView flcalibrationTextView = null;
	private TextView flstateTextView = null;

	private TextView frpaTextView = null;
	private TextView frtempTextView = null;
	private TextView frcalibrationTextView = null;
	private TextView frstateTextView = null;

	private TextView rlpaTextView = null;
	private TextView rltempTextView = null;
	private TextView rlcalibrationTextView = null;
	private TextView rlstateTextView = null;

	private TextView rrpaTextView = null;
	private TextView rrtempTextView = null;
	private TextView rrcalibrationTextView = null;
	private TextView rrstateTextView = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.hiword_changan_tpms_fragment;
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub

		Refresh(CanBaseData.CanTPMSType, 0x00);
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		ChanganData = (HW_CanData_ChangAn) mActivity.getCanService()
				.getBaseDecorder().getCanbusData();

		flpaTextView = (TextView) findViewById(R.id.flpa);
		fltempTextView = (TextView) findViewById(R.id.fltemp);
		flcalibrationTextView = (TextView) findViewById(R.id.flcalibration);
		flstateTextView = (TextView) findViewById(R.id.flstate);
		frpaTextView = findViewById(R.id.frpa);
		frtempTextView = (TextView) findViewById(R.id.frtemp);
		frcalibrationTextView = (TextView) findViewById(R.id.frcalibration);
		frstateTextView = (TextView) findViewById(R.id.frstate);
		rlpaTextView = findViewById(R.id.rlpa);
		rltempTextView = (TextView) findViewById(R.id.rltemp);
		rlcalibrationTextView = (TextView) findViewById(R.id.rlcalibration);
		rlstateTextView = (TextView) findViewById(R.id.rlstate);
		rrpaTextView = findViewById(R.id.rrpa);
		rrtempTextView = (TextView) findViewById(R.id.rrtemp);
		rrcalibrationTextView = (TextView) findViewById(R.id.rrcalibration);
		rrstateTextView = (TextView) findViewById(R.id.rrstate);
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		Refresh(CanBaseData.CanTPMSType, 0x00);
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub

		if (CanBaseData.CanTPMSType == type) {
			flpaTextView
					.setText(ChanganData.m_fl_ppa + getString(R.string.bar));
			frpaTextView
					.setText(ChanganData.m_fr_ppa + getString(R.string.bar));
			rlpaTextView
					.setText(ChanganData.m_rl_ppa + getString(R.string.bar));
			rrpaTextView
					.setText(ChanganData.m_rr_ppa + getString(R.string.bar));

			fltempTextView.setText(ChanganData.m_fl_temp
					+ getString(R.string.kmrtempunit));
			frtempTextView.setText(ChanganData.m_fr_temp
					+ getString(R.string.kmrtempunit));
			rltempTextView.setText(ChanganData.m_rl_temp
					+ getString(R.string.kmrtempunit));
			rrtempTextView.setText(ChanganData.m_rr_temp
					+ getString(R.string.kmrtempunit));

			flcalibrationTextView
					.setText(getString(R.string.hw_tire_bar_calibration)
							+ ChanganData.m_fl_calibration_value
							+ getString(R.string.bar));
			frcalibrationTextView
					.setText(getString(R.string.hw_tire_bar_calibration)
							+ ChanganData.m_fr_calibration_value
							+ getString(R.string.bar));
			rlcalibrationTextView
					.setText(getString(R.string.hw_tire_bar_calibration)
							+ ChanganData.m_rl_calibration_value
							+ getString(R.string.bar));
			rrcalibrationTextView
					.setText(getString(R.string.hw_tire_bar_calibration)
							+ ChanganData.m_rr_calibration_value
							+ getString(R.string.bar));
			if (ChanganData.m_fl_state == 1) {
				flstateTextView.setTextColor(Color.WHITE);
				flstateTextView.setText(getString(R.string.hw_tire_bar_normal));
			} else if (ChanganData.m_fl_state == 0) {
				flstateTextView.setTextColor(Color.RED);
				flstateTextView.setText(getString(R.string.hw_tire_bar_err));
			}

			if (ChanganData.m_fr_state == 1) {
				frstateTextView.setTextColor(Color.WHITE);
				frstateTextView.setText(getString(R.string.hw_tire_bar_normal));
			} else if (ChanganData.m_fr_state == 0) {
				frstateTextView.setTextColor(Color.RED);
				frstateTextView.setText(getString(R.string.hw_tire_bar_err));
			}

			if (ChanganData.m_rl_state == 1) {
				rlstateTextView.setTextColor(Color.WHITE);
				rlstateTextView.setText(getString(R.string.hw_tire_bar_normal));
			} else if (ChanganData.m_rl_state == 0) {
				rlstateTextView.setTextColor(Color.RED);
				rlstateTextView.setText(getString(R.string.hw_tire_bar_err));
			}

			if (ChanganData.m_rr_state == 1) {
				rrstateTextView.setTextColor(Color.WHITE);
				rrstateTextView.setText(getString(R.string.hw_tire_bar_normal));
			} else if (ChanganData.m_rr_state == 0) {
				rrstateTextView.setTextColor(Color.RED);
				rrstateTextView.setText(getString(R.string.hw_tire_bar_err));
			}
		}
	}

}
