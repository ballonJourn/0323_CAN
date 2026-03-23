package com.hcn.autocan.SimpleSoft.Peugeot;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotDataDecorder.SendType;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class PeugeotLimitFragment extends BaseFragment{

	CanbusData_Peugeot canBusData =null;

	private Button btnShowDataM1 = null;
	private Button btnShowDataM2 = null;
	private Button btnShowDataM3 = null;
	private Button btnShowDataM4 = null;
	private Button btnShowDataM5 = null;
	private Button btnShowDataM6 = null;
	
	private Button btnAdd1 = null;
	private Button btnSub1 = null;
	private Button btnAdd2 = null;
	private Button btnSub2 = null;
	private Button btnAdd3 = null;
	private Button btnSub3 = null;
	private Button btnAdd4 = null;
	private Button btnSub4 = null;
	private Button btnAdd5 = null;
	private Button btnSub5 = null;
	private Button btnAdd6 = null;
	private Button btnSub6 = null;
	
	private Button btnOK =null;
	private Button btnReset = null;
	private Button btnLeft = null;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.peugeot_limtspeed;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		canBusData=(CanbusData_Peugeot)mActivity.getCanService().getBaseDecorder().getCanbusData();
		btnShowDataM1 = findViewById(R.id.btnShowM1);
		btnShowDataM2 = findViewById(R.id.btnShowM2);
		btnShowDataM3 = findViewById(R.id.btnShowM3);
		btnShowDataM4 = findViewById(R.id.btnShowM4);
		btnShowDataM5 = findViewById(R.id.btnShowM5);
		btnShowDataM6 = findViewById(R.id.btnShowM6);
		
		btnOK = findViewById(R.id.BtnOK);
		btnReset = findViewById(R.id.BtnReset);
		btnLeft = findViewById(R.id.BtnLeft);
		
		btnAdd1 = findViewById(R.id.btnPlus1);
		btnAdd2 = findViewById(R.id.btnPlus2);
		btnAdd3 = findViewById(R.id.btnPlus3);
		btnAdd4 = findViewById(R.id.btnPlus4);
		btnAdd5 = findViewById(R.id.btnPlus5);
		btnAdd6 = findViewById(R.id.btnPlus6);
		
		btnSub1 = findViewById(R.id.btnMinus1);
		btnSub2 = findViewById(R.id.btnMinus2);
		btnSub3 = findViewById(R.id.btnMinus3);
		btnSub4 = findViewById(R.id.btnMinus4);
		btnSub5 = findViewById(R.id.btnMinus5);
		btnSub6 = findViewById(R.id.btnMinus6);
		
		HidePlusMinus();
		
		btnAdd1.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM1 >= 0 ){
					canBusData.m_bLimitSpeedM1 += 1;
					if( canBusData.m_bLimitSpeedM1 > 180 ){
						canBusData.m_bLimitSpeedM1 = 180;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM1);
					btnShowDataM1.setText(str);
				}
			}
		});
		btnSub1.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM1 >= 0 ){
					canBusData.m_bLimitSpeedM1 -= 1;
					if( canBusData.m_bLimitSpeedM1 < 30 ){
						canBusData.m_bLimitSpeedM1 = 30;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM1);
					btnShowDataM1.setText(str);
					
				}
			}
		});
		
		btnAdd2.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM2 >= 0 ){
					canBusData.m_bLimitSpeedM2 += 1;
					if( canBusData.m_bLimitSpeedM2 > 180 ){
						canBusData.m_bLimitSpeedM2 = 180;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM2);
					btnShowDataM2.setText(str);
				}
			}
		});
		btnSub2.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM2 >= 0 ){
					canBusData.m_bLimitSpeedM2 -= 1;
					if( canBusData.m_bLimitSpeedM2 < 30 ){
						canBusData.m_bLimitSpeedM2 = 30;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM2);
					btnShowDataM2.setText(str);
					
				}
			}
		});
		
		btnAdd3.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM3 >= 0 ){
					canBusData.m_bLimitSpeedM3 += 1;
					if( canBusData.m_bLimitSpeedM3 > 180 ){
						canBusData.m_bLimitSpeedM3 = 180;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM3);
					btnShowDataM3.setText(str);
				}
				
			}
		});
		btnSub3.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM3 >= 0 ){
					canBusData.m_bLimitSpeedM3 -= 1;
					if( canBusData.m_bLimitSpeedM3 < 30 ){
						canBusData.m_bLimitSpeedM3 = 30;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM3);
					btnShowDataM3.setText(str);
					
				}
			}
		});
		
		btnAdd4.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM4 >= 0 ){
					canBusData.m_bLimitSpeedM4 += 1;
					if( canBusData.m_bLimitSpeedM4 > 180 ){
						canBusData.m_bLimitSpeedM4 = 180;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM4);
					btnShowDataM4.setText(str);
				}
			}
		});
		btnSub4.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM4 >= 0 ){
					canBusData.m_bLimitSpeedM4 -= 1;
					if( canBusData.m_bLimitSpeedM4 < 30 ){
						canBusData.m_bLimitSpeedM4 = 30;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM4);
					btnShowDataM4.setText(str);
					
				}
			}
		});
		
		btnAdd5.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM5 >= 0 ){
					canBusData.m_bLimitSpeedM5 += 1;
					if( canBusData.m_bLimitSpeedM5 > 180 ){
						canBusData.m_bLimitSpeedM5 = 180;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM5);
					btnShowDataM5.setText(str);
				}
			}
		});
		btnSub5.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM5 >= 0 ){
					canBusData.m_bLimitSpeedM5 -= 1;
					if( canBusData.m_bLimitSpeedM5 < 30 ){
						canBusData.m_bLimitSpeedM5 = 30;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM5);
					btnShowDataM5.setText(str);
					
				}
			}
		});
		
		btnAdd6.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM6 >= 0 ){
					canBusData.m_bLimitSpeedM6 += 1;
					if( canBusData.m_bLimitSpeedM6 > 180 ){
						canBusData.m_bLimitSpeedM6 = 180;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM6);
					btnShowDataM6.setText(str);
				}
			}
		});
		btnSub6.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bLimitSpeedM6 >= 0 ){
					canBusData.m_bLimitSpeedM6 -= 1;
					if( canBusData.m_bLimitSpeedM6 < 30 ){
						canBusData.m_bLimitSpeedM6 = 30;
					}
					
					String str = "0";
					str = str.format("%d", canBusData.m_bLimitSpeedM6);
					btnShowDataM6.setText(str);
					
				}
			}
		});
		
		btnOK.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				HidePlusMinus();
				if (mActivity.getCanService()!=null) {
					mActivity.getCanService().getBaseDecorder().SendData(SendType.CAR_SEND_SPEED_Limit, 0, 0);
				}
			}
		});
		
		btnReset.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				ShowPlusMinus();
			}
		});
		
		btnLeft.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				((CanActivity) mActivity)
				.switchFragment(PeugeotCruiseFragment.class.getName());
			}
		});
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().SendData(SendType.CAR_REQ_CMD, 0x13, 0x08);
		}
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {
			
		}else {
			UpdateSpeedData();
			InitSpeedData();
		}
	}

	public void HidePlusMinus(){
		btnAdd1.setVisibility(View.INVISIBLE);
		btnSub1.setVisibility(View.INVISIBLE);
		btnAdd2.setVisibility(View.INVISIBLE);
		btnSub2.setVisibility(View.INVISIBLE);
		btnAdd3.setVisibility(View.INVISIBLE);
		btnSub3.setVisibility(View.INVISIBLE);
		btnAdd4.setVisibility(View.INVISIBLE);
		btnSub4.setVisibility(View.INVISIBLE);
		btnAdd5.setVisibility(View.INVISIBLE);
		btnSub5.setVisibility(View.INVISIBLE);
		btnAdd6.setVisibility(View.INVISIBLE);
		btnSub6.setVisibility(View.INVISIBLE);
	}
	
	public void ShowPlusMinus(){
		btnAdd1.setVisibility(View.VISIBLE);
		btnSub1.setVisibility(View.VISIBLE);
		btnAdd2.setVisibility(View.VISIBLE);
		btnSub2.setVisibility(View.VISIBLE);
		btnAdd3.setVisibility(View.VISIBLE);
		btnSub3.setVisibility(View.VISIBLE);
		btnAdd4.setVisibility(View.VISIBLE);
		btnSub4.setVisibility(View.VISIBLE);
		btnAdd5.setVisibility(View.VISIBLE);
		btnSub5.setVisibility(View.VISIBLE);
		btnAdd6.setVisibility(View.VISIBLE);
		btnSub6.setVisibility(View.VISIBLE);
	}
	
	public void InitSpeedData(){
		
		if( canBusData.m_bLimitSpeedM1 < 30 ){
			canBusData.m_bLimitSpeedM1 = 30;
		}else{
			canBusData.m_bLimitSpeedM1 = canBusData.m_bLimitM1;
		}
		
		if( canBusData.m_bLimitSpeedM2 < 30 ){
			canBusData.m_bLimitSpeedM2 = 50;
		}else{
			canBusData.m_bLimitSpeedM2 = canBusData.m_bLimitM2;
		}
		
		if( canBusData.m_bLimitSpeedM3 < 30 ){
			canBusData.m_bLimitSpeedM3 = 70;
		}else{
			canBusData.m_bLimitSpeedM3 = canBusData.m_bLimitM3;
		}
		
		if( canBusData.m_bLimitSpeedM4 < 30 ){
			canBusData.m_bLimitSpeedM4 = 90;
		}else{
			canBusData.m_bLimitSpeedM4 = canBusData.m_bLimitM4;
		}
		
		if( canBusData.m_bLimitSpeedM5 < 30 ){
			canBusData.m_bLimitSpeedM5 = 110;
		}else{
			canBusData.m_bLimitSpeedM5 = canBusData.m_bLimitM5;
		}
		
		if( canBusData.m_bLimitSpeedM6 < 30 ){
			canBusData.m_bLimitSpeedM6 = 130;
		}else{
			canBusData.m_bLimitSpeedM6 = canBusData.m_bLimitM6;
		}
	}
	
	public void UpdateSpeedData(){
		
		if( canBusData.m_bLimitM1 < 30 ){
			btnShowDataM1.setText("30");
		}else{
			canBusData.m_bLimitSpeedM1 = canBusData.m_bLimitM1;
			String str = "0";
			str = str.format("%d", canBusData.m_bLimitM1);
			btnShowDataM1.setText(str);
		}
		
		if( canBusData.m_bLimitM2 < 30 ){
			btnShowDataM2.setText("50");
		}else{
			canBusData.m_bLimitSpeedM2 = canBusData.m_bLimitM2;
			String str = "0";
			str = str.format("%d", canBusData.m_bLimitM2);
			btnShowDataM2.setText(str);
		}
		
		if( canBusData.m_bLimitM3 < 30 ){
			btnShowDataM3.setText("70");
		}else{
			canBusData.m_bLimitSpeedM3 = canBusData.m_bLimitM3;
			String str = "0";
			str = str.format("%d", canBusData.m_bLimitM3);
			btnShowDataM3.setText(str);
		}
		
		if( canBusData.m_bLimitM4 < 30 ){
			btnShowDataM4.setText("90");
		}else{
			canBusData.m_bLimitSpeedM4 = canBusData.m_bLimitM4;
			String str = "0";
			str = str.format("%d", canBusData.m_bLimitM4);
			btnShowDataM4.setText(str);
		}
		
		if( canBusData.m_bLimitM5 < 30 ){
			btnShowDataM5.setText("110");
		}else{
			canBusData.m_bLimitSpeedM5 = canBusData.m_bLimitM5;
			String str = "0";
			str = str.format("%d", canBusData.m_bLimitM5);
			btnShowDataM5.setText(str);
		}
		
		if( canBusData.m_bLimitM6 < 30 ){
			btnShowDataM6.setText("130");
		}else{
			canBusData.m_bLimitSpeedM6 = canBusData.m_bLimitM6;
			String str = "0";
			str = str.format("%d", canBusData.m_bLimitM6);
			btnShowDataM6.setText(str);
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(CanBaseData.CanSpeedType==type){
			UpdateSpeedData();
		}
	}
	
}
