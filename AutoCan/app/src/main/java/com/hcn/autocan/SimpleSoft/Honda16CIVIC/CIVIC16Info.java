package com.hcn.autocan.SimpleSoft.Honda16CIVIC;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class CIVIC16Info extends BaseFragment implements OnClickListener{
	CanbusData_HONDA mCanbusData = null;
	private TextView mTvOilLifeValue=null;
	private ImageView mIvReset=null;
	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService() != null) {
			mCanbusData = (CanbusData_HONDA) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
		mTvOilLifeValue=findViewById(R.id.oillifevalue);
		mIvReset=findViewById(R.id.reset);
		mIvReset.setOnClickListener(this);
		Update();
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.civic16info;
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {
			
		}else {
			Update();
		}
	}

	public void Update(){
		if (mCanbusData!=null) {
			String unitString=null;
			if (mCanbusData.mOilLifeUnits==0x01) {
				unitString=getResources().getString(R.string.mile);
			}else{
				unitString=getResources().getString(R.string.km);
			}
			mTvOilLifeValue.setText(String.format("%d%s",mCanbusData.mOilLife,unitString));
		}
	}
	
	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanSetUIType1==type) {
			Update();
		}
	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		if (v==mIvReset) {
			AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
			builder.setTitle(R.string.honda_carinfo_reset);
			builder.setMessage(R.string.Doblo_ResetTip);
			builder.setPositiveButton(R.string.OK,
					new DialogInterface.OnClickListener() {

						@Override
						public void onClick(DialogInterface dialog, int which) {
							// // TODO Auto-generated method stub
							if (mActivity.getCanService() != null) {
								byte[] data=new byte[4];
								data[0]=(byte) 0xC6;
								data[1]=0x02;
								data[2]=0x0E;
								data[3]=0x00;
								mActivity
										.getCanService()
										.getBaseDecorder().sendCmdToCan(data, data.length);
							}
						}
					});

			builder.setNegativeButton(R.string.Cancel,
					new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {

						}
					});
			builder.show();
		}
	}

}
