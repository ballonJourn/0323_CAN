package com.hcn.autocan.SimpleSoft.Toyota;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class ToyotaHistoryoilFragment extends BaseFragment {

	ProgressBar[] progressBar = new ProgressBar[6];

	private TextView vTextView = null;
	private TextView textView30 = null;
	private TextView textView20 = null;
	private TextView textView10 = null;
	private CanbusData_Toyota cToyota=null;
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.kmrhistoryoil;
	}
	
	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().SendData(1, 0, 0x23);
		}
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			cToyota=(CanbusData_Toyota)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		progressBar[0] = findViewById(R.id.oilprogressex1);
		progressBar[1] = findViewById(R.id.oilprogressex2);
		progressBar[2] = findViewById(R.id.oilprogressex3);
		progressBar[3] = findViewById(R.id.oilprogressex4);
		progressBar[4] = findViewById(R.id.oilprogressex5);
		progressBar[5] = findViewById(R.id.oilprogressex6);
		vTextView = findViewById(R.id.agouint);
		textView30 = findViewById(R.id.agonumthree);
		textView20 = findViewById(R.id.agonumtwo);
		textView10 = findViewById(R.id.agonumone);

		Button btnButton = findViewById(R.id.minuteoil);

		btnButton.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				((CanActivity) mActivity)
				.switchFragment(ToyotaOilFragment.class.getName());
			}
		});

		Button btnBtn = findViewById(R.id.agoupdate);

		btnBtn.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService()!=null) {
					byte[] data = {(byte)0x83,0x02,0x08,0x00};
					mActivity.getCanService().getBaseDecorder()
					.sendCmdToCan(data,data.length);
				}
			}
		});

		Button btnBtnex = findViewById(R.id.agoclear);

		btnBtnex.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService()!=null) {
					byte[] data = {(byte)0x83,0x02,0x09,0x00};
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data,data.length);
				}
			}
		});
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {
			
		}else{
			UpdateOilUI();
		}
	}

	@Override
	public boolean OnSystemKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			((CanActivity) mActivity)
			.switchFragment(ToyotaOilFragment.class.getName());
			return true;
		}
		return false;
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
			vTextView.setText(R.string.mpgUS);
		} else if (unit == 1) {
			vTextView.setText(R.string.kmL);
		} else if (unit == 2) {
			vTextView.setText(R.string.L100km);
		}else if (unit == 3){
			vTextView.setText(R.string.mpgUK);
		}
	}

	public void updatekedu(byte unit) {

		if (unit == 0||unit == 3) {
			textView30.setText("60");
			textView20.setText("40");
			textView10.setText("20");
			for (int i = 0; i < 6; i++) {
				updateprogressMaxValue(i, 60);
			}
		} else if (unit == 1 || unit == 2) {
			textView30.setText("30");
			textView20.setText("20");
			textView10.setText("10");
			for (int i = 0; i < 6; i++) {
				updateprogressMaxValue(i, 30);
			}
		}

	}

	public void UpdateOilUI() {

		updateunit(cToyota.m_unit);
		updatekedu(cToyota.m_unit);

		updateprogress(0, (int) cToyota.m_fTrip1Oil);
		updateprogress(1, (int) cToyota.m_fTrip2Oil);
		updateprogress(2, (int) cToyota.m_fTrip3Oil);
		updateprogress(3, (int) cToyota.m_fTrip4Oil);
		updateprogress(4, (int) cToyota.m_fTrip5Oil);
		updateprogress(5, (int) cToyota.m_fCurOil);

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
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (type == CanBaseData.CanOilType) {
			UpdateOilUI();
		}
	}

}
