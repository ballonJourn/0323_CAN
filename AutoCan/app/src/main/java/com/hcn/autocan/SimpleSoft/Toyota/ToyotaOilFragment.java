package com.hcn.autocan.SimpleSoft.Toyota;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.util.Locale;

public class ToyotaOilFragment extends BaseFragment {

	ProgressBar[] progressBar = new ProgressBar[16];
	private TextView textView = null;

	private TextView textView30 = null;
	private TextView textView20 = null;
	private TextView textView10 = null;

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService() != null) {
			mActivity.getCanService().getBaseDecorder().SendData(1, 0, 0x21);
			mActivity.getCanService().getBaseDecorder().SendData(1, 0, 0x22);
			mActivity.getCanService().getBaseDecorder().SendData(1, 0, 0x27);
		}
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		Button btnButton = findViewById(R.id.btnhistory);

		btnButton.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				((CanActivity) mActivity)
						.switchFragment(ToyotaHistoryoilFragment.class
								.getName());
			}
		});

		Button btnBtn = findViewById(R.id.btnclear);

		btnBtn.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService()!=null) {
					byte[] data = {(byte)0x83,0x02,0x0A,0x00};
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data,data.length);
				}
			}
		});

		textView30 = findViewById(R.id.num30);
		textView20 = findViewById(R.id.num20);
		textView10 = findViewById(R.id.num10);
		textView = findViewById(R.id.textunit);
		progressBar[0] = findViewById(R.id.oilprogress1);
		progressBar[1] = findViewById(R.id.oilprogress2);
		progressBar[2] = findViewById(R.id.oilprogress3);
		progressBar[3] = findViewById(R.id.oilprogress4);
		progressBar[4] = findViewById(R.id.oilprogress5);
		progressBar[5] = findViewById(R.id.oilprogress6);
		progressBar[6] = findViewById(R.id.oilprogress7);
		progressBar[7] = findViewById(R.id.oilprogress8);
		progressBar[8] = findViewById(R.id.oilprogress9);
		progressBar[9] = findViewById(R.id.oilprogress10);
		progressBar[10] = findViewById(R.id.oilprogress11);
		progressBar[11] = findViewById(R.id.oilprogress12);
		progressBar[12] = findViewById(R.id.oilprogress13);
		progressBar[13] = findViewById(R.id.oilprogress14);
		progressBar[14] = findViewById(R.id.oilprogress15);
		progressBar[15] = findViewById(R.id.oilprogress16);
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {

		} else {
			UpdateOilUI();
		}
	}

	public void updateprogress(int proindex, int data) {

		if (data * 10 == 0xffff) {
			data = 0;
		}
		if (progressBar[proindex] != null) {
			progressBar[proindex].setProgress(data);
			progressBar[proindex].invalidate();
		}
	}

	public void updateprogressMaxValue(int proindex, int data) {

		if (progressBar[proindex] != null) {
			progressBar[proindex].setMax(data);
		}
	}

	public void updateunit(byte unit) {

		if (unit == 0) {
			textView.setText(R.string.mpgUS);
		} else if (unit == 1) {
			textView.setText(R.string.kmL);
		} else if (unit == 2) {
			textView.setText(R.string.L100km);
		}else if (unit == 3){
			textView.setText(R.string.mpgUK);
		}
	}

	public void updatekedu(byte unit) {

		if (unit == 0||unit==3) {
			textView30.setText("60");
			textView20.setText("40");
			textView10.setText("20");
			for (int i = 0; i < 16; i++) {
				updateprogressMaxValue(i, 60);
			}
		} else if (unit == 1 || unit == 2) {
			textView30.setText("30");
			textView20.setText("20");
			textView10.setText("10");
			for (int i = 0; i < 16; i++) {
				updateprogressMaxValue(i, 30);
			}
		}

	}

	public void Updata_oil_AveSpeed(double fDis, byte unit) {

		String string = "--.--";
		if (unit == 1) {
			string = String.format(Locale.ENGLISH,"%.1f Mile/h", fDis);
		} else if (unit == 2) {
			string = String.format(Locale.ENGLISH,"%.1f km/h", fDis);
		}
		SetViewTextByID(R.id.textView4, string);
	}

	public void Updata_oil_ElapsedTime(int Dis, Boolean bShow) {
		int nMinute = Dis % 60;
		int nHour = Dis / 60;

		String string;
		string = String.format("%02d:%02d", nHour, nMinute);

		SetViewTextByID(R.id.textView5, string);
	}

	public void Updata_oil_CruisingRange(int Dis, byte unit) {
		String string = "--.--";
		if (unit == 1) {
			string = String.format("%d Mile", Dis);
		} else if (unit == 2) {
			string = String.format("%d km", Dis);
		}
		SetViewTextByID(R.id.textView6, string);
	}

	public void UpdateOilUI() {
		if (mActivity.getCanService()==null) {
			return;
		}
		CanbusData_Toyota cToyota = (CanbusData_Toyota) mActivity.getCanService().getBaseDecorder().getCanbusData();

		Updata_oil_AveSpeed(cToyota.m_fAveSpeed,cToyota.m_unitType);
		Updata_oil_ElapsedTime(cToyota.m_ElapsedTime, true);
		Updata_oil_CruisingRange(cToyota.m_CruisingRange,cToyota.m_unitType);

		updateunit(cToyota.m_n15Unit);
		updatekedu(cToyota.m_n15Unit);

		updateprogress(0, (int) cToyota.m_fOilMinute15);
		updateprogress(1, (int) cToyota.m_fOilMinute14);
		updateprogress(2, (int) cToyota.m_fOilMinute13);
		updateprogress(3, (int) cToyota.m_fOilMinute12);
		updateprogress(4, (int) cToyota.m_fOilMinute11);
		updateprogress(5, (int) cToyota.m_fOilMinute10);
		updateprogress(6, (int) cToyota.m_fOilMinute9);
		updateprogress(7, (int) cToyota.m_fOilMinute8);
		updateprogress(8, (int) cToyota.m_fOilMinute7);
		updateprogress(9, (int) cToyota.m_fOilMinute6);
		updateprogress(10, (int) cToyota.m_fOilMinute5);
		updateprogress(11, (int) cToyota.m_fOilMinute4);
		updateprogress(12, (int) cToyota.m_fOilMinute3);
		updateprogress(13, (int) cToyota.m_fOilMinute2);
		updateprogress(14, (int) cToyota.m_fOilMinute1);

		updateprogress(15, (int) cToyota.m_CurrentCousum);

	}

	protected void SetViewImageByID(int id, int nResID) {
		ImageView view = findViewById(id);
		if (view != null) {
			view.setImageResource(nResID);
		}
	}

	protected void SetViewTextByID(int id, int nResID) {
		TextView view = findViewById(id);
		if (view != null) {
			view.setText(nResID);
		}
	}

	protected void SetViewTextByID(int id, String textsource) {
		TextView view = findViewById(id);
		if (view != null) {
			view.setText(textsource);
		}
	}

	protected void SetViewVisible(int id, boolean bVisible) {
		View view = findViewById(id);
		if (view != null) {
			if (bVisible) {
				view.setVisibility(View.VISIBLE);
			} else {
				view.setVisibility(View.INVISIBLE);
			}
		}
	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.kmroil;
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanOilType == type) {
			UpdateOilUI();
		}
	}

}
