package com.hcn.autocan.bnr.gm;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.hcn.autocan.raise.gm.Data_Raise_GM;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class Bnr_GMTPMSFragment extends BaseFragment {

	Data_Raise_GM ToyotaData = null;
	
	private TextView flpaTextView = null;
	private TextView fltempTextView = null;

	private TextView frpaTextView = null;
	private TextView frtempTextView = null;

	private TextView rlpaTextView = null;
	private TextView rltempTextView = null;

	private TextView rrpaTextView = null;
	private TextView rrtempTextView = null;

	private TextView sppaTextView = null;
	private TextView warnFlagTextView = null;
	
	private TextView[] mTireArray=new TextView[5];
	
	private LinearLayout mSpareTire = null;// 备胎布局
	private LinearLayout mTpmsStatus = null;
	private RelativeLayout mTpmsNoDevice;
	private RelativeLayout mTpmsCarLayout;// 车形显示
	private RelativeLayout mTpmsListLayout;// 一字排开
	
	private TextView mSpInfo;
	
	private TextView mTire5;

	private String unit_pa = "KPA";
	private String unit_pa_BAR = "BAR";
	private String unit_pa_PSI = "PSI";
	private String unit_pa_KPA = "KPA";

	String[] tpmswarn = { "OK", "High Pressure Warning",
			"Low Pressure Warning", "Quik Leakage", "Lost Sensor",
			"Sensor Battery Low", "Sensor Failure"

	};

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.toyota_tpms;
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub

		Refresh(CanBaseData.CanTPMSType, 0x00);
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		ToyotaData =(Data_Raise_GM) mActivity.getCanService().getBaseDecorder().getCanbusData();
		mTpmsNoDevice = findViewById(R.id.tmps_no_device);
		mTpmsCarLayout = findViewById(R.id.tpms_car_display);
		mTpmsListLayout = findViewById(R.id.tpms_list_display);
		mSpInfo = (TextView)findViewById(R.id.sp_info);
		mTire5 = (TextView)findViewById(R.id.tire5);

		flpaTextView = findViewById(R.id.flpa);
		fltempTextView = findViewById(R.id.fltemp);

		frpaTextView = findViewById(R.id.frpa);
		frtempTextView = findViewById(R.id.frtemp);

		rlpaTextView = findViewById(R.id.rlpa);
		rltempTextView = findViewById(R.id.rltemp);

		rrpaTextView = findViewById(R.id.rrpa);
		rrtempTextView = findViewById(R.id.rrtemp);

		sppaTextView = findViewById(R.id.sppa);
		warnFlagTextView = findViewById(R.id.tv_tpms_warn_flag);
		mSpareTire = findViewById(R.id.spare_tire_info);
		mTpmsStatus = (LinearLayout)findViewById(R.id.tpms_status);
		
		mTireArray[0]=findViewById(R.id.tire1);
		mTireArray[1]=findViewById(R.id.tire2);
		mTireArray[2]=findViewById(R.id.tire3);
		mTireArray[3]=findViewById(R.id.tire4);
		mTireArray[4]=findViewById(R.id.tire5);
		
		if (fltempTextView != null) {
			fltempTextView.setVisibility(View.GONE);
		}

		if (frtempTextView != null) {
			frtempTextView.setVisibility(View.GONE);
		}

		if (rltempTextView != null) {
			rltempTextView.setVisibility(View.GONE);
		}
		if (rrtempTextView != null) {
			rrtempTextView.setVisibility(View.GONE);
		}

		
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
			
			if (ToyotaData.m_tpms_have == 1) {
				mTpmsNoDevice.setVisibility(View.INVISIBLE);
				mTpmsStatus.setVisibility(View.VISIBLE);
				if (ToyotaData.m_display_mode == 0x01) {
					mTpmsCarLayout.setVisibility(View.VISIBLE);
					mTpmsListLayout.setVisibility(View.INVISIBLE);
				} else {
					mTpmsCarLayout.setVisibility(View.INVISIBLE);
					mTpmsListLayout.setVisibility(View.VISIBLE);
				}
			} else {
				mTpmsListLayout.setVisibility(View.INVISIBLE);
				mTpmsCarLayout.setVisibility(View.INVISIBLE);
				mTpmsStatus.setVisibility(View.INVISIBLE);
				mTpmsNoDevice.setVisibility(View.VISIBLE);
			}
			
			if (ToyotaData.m_sp_show == 1) {
				mSpareTire.setVisibility(View.VISIBLE);
				mTire5.setVisibility(View.VISIBLE);
				mSpInfo.setText(mActivity.getResources()
						.getString(R.string.str_tpms_tip));
			} else {
				mSpareTire.setVisibility(View.INVISIBLE);
				mTire5.setVisibility(View.INVISIBLE);
				mSpInfo.setText(mActivity.getResources()
						.getString(R.string.except_tpms_tip));
			}

			/*
			 * 00b：0.1 BAR 01b: PSI 10b: 2.5 KPA
			 */
			switch (ToyotaData.m_unit_ppa) {
			case 0:
				unit_pa = unit_pa_BAR;
				if (0xFF == ToyotaData.m_fl_ppa) {
					flpaTextView.setTextColor(android.graphics.Color.RED);//
					flpaTextView.setText("----");
					mTireArray[0].setText("----");
				} else{
					String string=String.format("%.1f ",ToyotaData.m_fl_ppa*0.1f);
					flpaTextView.setText(string+ unit_pa);
					mTireArray[0].setText(string + unit_pa);
				}

				if (0xFF == ToyotaData.m_fr_ppa) {
					frpaTextView.setTextColor(android.graphics.Color.RED);//
					frpaTextView.setText("----");
					mTireArray[1].setText("----");
				} else{
					String string=String.format("%.1f ", ToyotaData.m_fr_ppa*0.1f);
					frpaTextView.setText(string+ unit_pa);
					mTireArray[1].setText(string+ unit_pa);
				}

				if (0xFF == ToyotaData.m_rl_ppa) {
					rlpaTextView.setTextColor(android.graphics.Color.RED);//
					rlpaTextView.setText("----");
					mTireArray[2].setText("----");
				} else{
					String string=String.format("%.1f ",ToyotaData.m_rl_ppa*0.1f);
					rlpaTextView.setText(string+ unit_pa);
					mTireArray[2].setText(string+ unit_pa);
				}

				if (0xFF == ToyotaData.m_rr_ppa) {
					rrpaTextView.setTextColor(android.graphics.Color.RED);//
					rrpaTextView.setText("----");
					mTireArray[3].setText("----");
				} else{
					String string=String.format("%.1f ", ToyotaData.m_rr_ppa*0.1f);
					rrpaTextView.setText(string+ unit_pa);
					mTireArray[3].setText(string+ unit_pa);
				}

				if (0xFF == ToyotaData.m_sp_ppa) {
					sppaTextView.setTextColor(android.graphics.Color.RED);//
					sppaTextView.setText("----");
					mTireArray[4].setText("----");
				} else{
					String string=String.format("%.1f ", ToyotaData.m_sp_ppa*0.1f);
					sppaTextView.setText(string+ unit_pa);
					mTireArray[4].setText(string+ unit_pa);
				}
				break;
			case 1:
				unit_pa = unit_pa_PSI;
				if (0xFF == ToyotaData.m_fl_ppa) {
					flpaTextView.setTextColor(android.graphics.Color.RED);//
					flpaTextView.setText("----");
					mTireArray[0].setText("----");
				} else{
					String string=String.format("%.1f ",ToyotaData.m_fl_ppa*1f);
					flpaTextView.setText(string+ unit_pa);
					mTireArray[0].setText(string + unit_pa);
				}

				if (0xFF == ToyotaData.m_fr_ppa) {
					frpaTextView.setTextColor(android.graphics.Color.RED);//
					frpaTextView.setText("----");
					mTireArray[1].setText("----");
				} else{
					String string=String.format("%.1f ", ToyotaData.m_fr_ppa*1f);
					frpaTextView.setText(string+ unit_pa);
					mTireArray[1].setText(string+ unit_pa);
				}

				if (0xFF == ToyotaData.m_rl_ppa) {
					rlpaTextView.setTextColor(android.graphics.Color.RED);//
					rlpaTextView.setText("----");
					mTireArray[2].setText("----");
				} else{
					String string=String.format("%.1f ",ToyotaData.m_rl_ppa*1f);
					rlpaTextView.setText(string+ unit_pa);
					mTireArray[2].setText(string+ unit_pa);
				}

				if (0xFF == ToyotaData.m_rr_ppa) {
					rrpaTextView.setTextColor(android.graphics.Color.RED);//
					rrpaTextView.setText("----");
					mTireArray[3].setText("----");
				} else{
					String string=String.format("%.1f ", ToyotaData.m_rr_ppa*1f);
					rrpaTextView.setText(string+ unit_pa);
					mTireArray[3].setText(string+ unit_pa);
				}

				if (0xFF == ToyotaData.m_sp_ppa) {
					sppaTextView.setTextColor(android.graphics.Color.RED);//
					sppaTextView.setText("----");
					mTireArray[4].setText("----");
				} else{
					String string=String.format("%.1f ", ToyotaData.m_sp_ppa*1f);
					sppaTextView.setText(string+ unit_pa);
					mTireArray[4].setText(string+ unit_pa);
				}
				break;
			case 2:
				unit_pa = unit_pa_KPA;
				if (0xFF == ToyotaData.m_fl_ppa) {
					flpaTextView.setTextColor(android.graphics.Color.RED);//
					flpaTextView.setText("----");
					mTireArray[0].setText("----");
				} else{
					String string=String.format("%.1f ",ToyotaData.m_fl_ppa*4.0f);
					flpaTextView.setText(string+ unit_pa);
					mTireArray[0].setText(string + unit_pa);
				}

				if (0xFF == ToyotaData.m_fr_ppa) {
					frpaTextView.setTextColor(android.graphics.Color.RED);//
					frpaTextView.setText("----");
					mTireArray[1].setText("----");
				} else{
					String string=String.format("%.1f ", ToyotaData.m_fr_ppa*4.0f);
					frpaTextView.setText(string+ unit_pa);
					mTireArray[1].setText(string+ unit_pa);
				}

				if (0xFF == ToyotaData.m_rl_ppa) {
					rlpaTextView.setTextColor(android.graphics.Color.RED);//
					rlpaTextView.setText("----");
					mTireArray[2].setText("----");
				} else{
					String string=String.format("%.1f ",ToyotaData.m_rl_ppa*4.0f);
					rlpaTextView.setText(string+ unit_pa);
					mTireArray[2].setText(string+ unit_pa);
				}

				if (0xFF == ToyotaData.m_rr_ppa) {
					rrpaTextView.setTextColor(android.graphics.Color.RED);//
					rrpaTextView.setText("----");
					mTireArray[3].setText("----");
				} else{
					String string=String.format("%.1f ", ToyotaData.m_rr_ppa*4.0f);
					rrpaTextView.setText(string+ unit_pa);
					mTireArray[3].setText(string+ unit_pa);
				}

				if (0xFF == ToyotaData.m_sp_ppa) {
					sppaTextView.setTextColor(android.graphics.Color.RED);//
					sppaTextView.setText("----");
					mTireArray[4].setText("----");
				} else{
					String string=String.format("%.1f ", ToyotaData.m_sp_ppa*4.0f);
					sppaTextView.setText(string+ unit_pa);
					mTireArray[4].setText(string+ unit_pa);
				}
				break;
			default:
				break;
			}

			flpaTextView.setTextColor(android.graphics.Color.WHITE);//
			if (fltempTextView != null) {
				fltempTextView.setVisibility(View.GONE);
			}

			frpaTextView.setTextColor(android.graphics.Color.WHITE);//
			if (frtempTextView != null) {
				frtempTextView.setVisibility(View.GONE);
			}

			rlpaTextView.setTextColor(android.graphics.Color.WHITE);//
			if (rltempTextView != null) {
				rltempTextView.setVisibility(View.GONE);
			}

			rrpaTextView.setTextColor(android.graphics.Color.WHITE);//
			if (rrtempTextView != null) {
				rrtempTextView.setVisibility(View.GONE);
			}

			if (ToyotaData.m_warn_flag == 1) {
				warnFlagTextView.setText(mActivity.getResources()
						.getString(R.string.str_tpms_warn_flag_warn));
			} else {
				warnFlagTextView.setText(mActivity.getResources()
						.getString(R.string.str_tpms_warn_flag_nomal));
			}

			
		}

	}

}
