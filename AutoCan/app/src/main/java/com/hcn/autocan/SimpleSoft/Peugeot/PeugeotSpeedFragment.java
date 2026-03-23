package com.hcn.autocan.SimpleSoft.Peugeot;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;

import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotDataDecorder.SendType;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class PeugeotSpeedFragment extends BaseFragment{
	
	CanbusData_Peugeot canBusData =null;

	private CheckBox checkBoxM0 = null;
	private CheckBox checkBoxM1 = null;
	private CheckBox checkBoxM2 = null;
	private CheckBox checkBoxM3 = null;
	private CheckBox checkBoxM4 = null;
	private CheckBox checkBoxM5 = null;
	
	private Button btnShowDataM1 = null;
	private Button btnShowDataM2 = null;
	private Button btnShowDataM3 = null;
	private Button btnShowDataM4 = null;
	private Button btnShowDataM5 = null;
	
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
	
	private Button btnOK =null;
	private Button btnReset = null;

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
	}
	
	public void InitSpeedData(){
		if( canBusData.m_bSpeedM1 < 40 ){
			canBusData.m_bSendSpeedM1 = 40;
		}else{
			canBusData.m_bSendSpeedM1 = canBusData.m_bSpeedM1;
		}
		
		if( canBusData.m_bSpeedM2 < 40 ){
			canBusData.m_bSendSpeedM2 = 60;
		}else{
			canBusData.m_bSendSpeedM2 = canBusData.m_bSpeedM2;
		}
		
		if( canBusData.m_bSpeedM3 < 40 ){
			canBusData.m_bSendSpeedM3 = 80;
		}else{
			canBusData.m_bSendSpeedM3 = canBusData.m_bSpeedM3;
		}
		
		if( canBusData.m_bSpeedM4 < 40 ){
			canBusData.m_bSendSpeedM4 = 100;
		}else{
			canBusData.m_bSendSpeedM4 = canBusData.m_bSpeedM4;
		}
		
		if( canBusData.m_bSpeedM5 < 40 ){
			canBusData.m_bSendSpeedM5 = 120;
		}else{
			canBusData.m_bSendSpeedM5 = canBusData.m_bSpeedM5;
		}
	}
	
	public void UpdateSpeedData(){
		if( canBusData.m_bContSwitch == 1 ){
			checkBoxM0.setChecked(true);
			
			if( canBusData.m_bSwitchM1 == 1 ){
				checkBoxM1.setChecked(true);
			}else{
				checkBoxM1.setChecked(false);
			}
			
			if( canBusData.m_bSwitchM2 == 1 ){
				checkBoxM2.setChecked(true);
			}else{
				checkBoxM2.setChecked(false);
			}
			
			if( canBusData.m_bSwitchM3 == 1 ){
				checkBoxM3.setChecked(true);
			}else{
				checkBoxM3.setChecked(false);
			}
			
			if( canBusData.m_bSwitchM4 == 1 ){
				checkBoxM4.setChecked(true);
			}else{
				checkBoxM4.setChecked(false);
			}
			
			if( canBusData.m_bSwitchM5 == 1 ){
				checkBoxM5.setChecked(true);
			}else{
				checkBoxM5.setChecked(false);
			}
		}else{
			checkBoxM0.setChecked(false);
			checkBoxM1.setChecked(false);
			checkBoxM2.setChecked(false);
			checkBoxM3.setChecked(false);
			checkBoxM4.setChecked(false);
		}
		
		if( canBusData.m_bSpeedM1 < 40 ){
			btnShowDataM1.setText("40");
		}else{
			canBusData.m_bSendSpeedM1 = canBusData.m_bSpeedM1;
			String str = "0";
			str = str.format("%d", canBusData.m_bSpeedM1);
			btnShowDataM1.setText(str);
		}
		
		if( canBusData.m_bSpeedM2 < 40 ){
			btnShowDataM2.setText("60");
		}else{
			canBusData.m_bSendSpeedM2 = canBusData.m_bSpeedM2;
			String str = "0";
			str = str.format("%d", canBusData.m_bSpeedM2);
			btnShowDataM2.setText(str);
		}
		
		if( canBusData.m_bSpeedM3 < 40 ){
			btnShowDataM3.setText("80");
		}else{
			canBusData.m_bSendSpeedM3 = canBusData.m_bSpeedM3;
			String str = "0";
			str = str.format("%d", canBusData.m_bSpeedM3);
			btnShowDataM3.setText(str);
		}
		
		if( canBusData.m_bSpeedM4 < 40 ){
			btnShowDataM4.setText("100");
		}else{
			canBusData.m_bSendSpeedM4 = canBusData.m_bSpeedM4;
			String str = "0";
			str = str.format("%d", canBusData.m_bSpeedM4);
			btnShowDataM4.setText(str);
		}
		
		if( canBusData.m_bSpeedM5 < 40 ){
			btnShowDataM5.setText("120");
		}else{
			canBusData.m_bSendSpeedM5 = canBusData.m_bSpeedM5;
			String str = "0";
			str = str.format("%d", canBusData.m_bSpeedM5);
			btnShowDataM5.setText(str);
		}
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		canBusData=(CanbusData_Peugeot)mActivity.getCanService().getBaseDecorder().getCanbusData();
		checkBoxM0 = findViewById(R.id.allCheckbox);
		checkBoxM1 = findViewById(R.id.M1Checkbox);
		checkBoxM2 = findViewById(R.id.M2Checkbox);
		checkBoxM3 = findViewById(R.id.M3Checkbox);
		checkBoxM4 = findViewById(R.id.M4Checkbox);
		checkBoxM5 = findViewById(R.id.M5Checkbox);
		
		btnShowDataM1 = findViewById(R.id.btnShowM1);
		btnShowDataM2 = findViewById(R.id.btnShowM2);
		btnShowDataM3 = findViewById(R.id.btnShowM3);
		btnShowDataM4 = findViewById(R.id.btnShowM4);
		btnShowDataM5 = findViewById(R.id.btnShowM5);
		
		btnOK = findViewById(R.id.BtnOK);
		btnReset = findViewById(R.id.BtnReset);
		
		btnAdd1 = findViewById(R.id.btnPlus1);
		btnAdd2 = findViewById(R.id.btnPlus2);
		btnAdd3 = findViewById(R.id.btnPlus3);
		btnAdd4 = findViewById(R.id.btnPlus4);
		btnAdd5 = findViewById(R.id.btnPlus5);
		
		btnSub1 = findViewById(R.id.btnMinus1);
		btnSub2 = findViewById(R.id.btnMinus2);
		btnSub3 = findViewById(R.id.btnMinus3);
		btnSub4 = findViewById(R.id.btnMinus4);
		btnSub5 = findViewById(R.id.btnMinus5);
		
		HidePlusMinus();
		
		checkBoxM0.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				if( isChecked ){
					canBusData.m_bSendContSwitch = 1;
				}else{
					canBusData.m_bSendContSwitch = 0;
				}
				
			}
		});
		
		checkBoxM1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				if( isChecked ){
					canBusData.m_bSendSwitchM1 = 1;
				}else{
					canBusData.m_bSendSwitchM1 = 0;
				}
				
			}
		});
		
		checkBoxM2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				if( isChecked ){
					canBusData.m_bSendSwitchM2 = 1;
				}else{
					canBusData.m_bSendSwitchM2 = 0;
				}
				
			}
		});
		
		checkBoxM3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				if( isChecked ){
					canBusData.m_bSendSwitchM3 = 1;
				}else{
					canBusData.m_bSendSwitchM3 = 0;
				}
			}
		});
		
		checkBoxM4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				if( isChecked ){
					canBusData.m_bSendSwitchM4 = 1;
				}else{
					canBusData.m_bSendSwitchM4 = 0;
				}
			}
		});
		
		checkBoxM5.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				if( isChecked ){
					canBusData.m_bSendSwitchM5 = 1;
				}else{
					canBusData.m_bSendSwitchM5 = 0;
				}
			}
		});
		
		btnAdd1.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bSendSwitchM1 == 1 ){
					if( canBusData.m_bSendSpeedM1 >= 0 ){
						canBusData.m_bSendSpeedM1 += 1;
						if( canBusData.m_bSendSpeedM1 > 180 ){
							canBusData.m_bSendSpeedM1 = 180;
						}
						
						String str = "0";
						str = str.format("%d", canBusData.m_bSendSpeedM1);
						btnShowDataM1.setText(str);
					}
				}
			}
		});
		btnSub1.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bSendSwitchM1 == 1 ){
					if( canBusData.m_bSendSpeedM1 >= 0 ){
						canBusData.m_bSendSpeedM1 -= 1;
						if( canBusData.m_bSendSpeedM1 < 40 ){
							canBusData.m_bSendSpeedM1 = 40;
						}
						
						String str = "0";
						str = str.format("%d", canBusData.m_bSendSpeedM1);
						btnShowDataM1.setText(str);
						
					}
				}
			}
		});
		
		btnAdd2.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bSendSwitchM2 == 1 ){
					if( canBusData.m_bSendSpeedM2 >= 0 ){
						canBusData.m_bSendSpeedM2 += 1;
						if( canBusData.m_bSendSpeedM2 > 180 ){
							canBusData.m_bSendSpeedM2 = 180;
						}
						
						String str = "0";
						str = str.format("%d", canBusData.m_bSendSpeedM2);
						btnShowDataM2.setText(str);
					}
				}
				
			}
		});
		btnSub2.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bSendSwitchM2 == 1 ){
					if( canBusData.m_bSendSpeedM2 >= 0 ){
						canBusData.m_bSendSpeedM2 -= 1;
						if( canBusData.m_bSendSpeedM2 < 40 ){
							canBusData.m_bSendSpeedM2 = 40;
						}
						
						String str = "0";
						str = str.format("%d", canBusData.m_bSendSpeedM2);
						btnShowDataM2.setText(str);
						
					}
				}
				
			}
		});
		
		btnAdd3.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bSendSwitchM3 == 1 ){
					if( canBusData.m_bSendSpeedM3 >= 0 ){
						canBusData.m_bSendSpeedM3 += 1;
						if( canBusData.m_bSendSpeedM3 > 180 ){
							canBusData.m_bSendSpeedM3 = 180;
						}
						
						String str = "0";
						str = str.format("%d", canBusData.m_bSendSpeedM3);
						btnShowDataM3.setText(str);
					}
				}
				
			}
		});
		btnSub3.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bSendSwitchM3 == 1 ){
					if( canBusData.m_bSendSpeedM3 >= 0 ){
						canBusData.m_bSendSpeedM3 -= 1;
						if( canBusData.m_bSendSpeedM3 < 40 ){
							canBusData.m_bSendSpeedM3 = 40;
						}
						
						String str = "0";
						str = str.format("%d", canBusData.m_bSendSpeedM3);
						btnShowDataM3.setText(str);
						
					}
				}
				
			}
		});
		
		btnAdd4.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bSendSwitchM4 == 1 ){
					if( canBusData.m_bSendSpeedM4 >= 0 ){
						canBusData.m_bSendSpeedM4 += 1;
						if( canBusData.m_bSendSpeedM4 > 180 ){
							canBusData.m_bSendSpeedM4 = 180;
						}
						
						String str = "0";
						str = str.format("%d", canBusData.m_bSendSpeedM4);
						btnShowDataM4.setText(str);
					}
				}
				
			}
		});
		btnSub4.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bSendSwitchM4 == 1 ){
					if( canBusData.m_bSendSpeedM4 >= 0 ){
						canBusData.m_bSendSpeedM4 -= 1;
						if( canBusData.m_bSendSpeedM4 < 40 ){
							canBusData.m_bSendSpeedM4 = 40;
						}
						
						String str = "0";
						str = str.format("%d", canBusData.m_bSendSpeedM4);
						btnShowDataM4.setText(str);
						
					}
				}
				
			}
		});
		
		btnAdd5.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bSendSwitchM5 == 1 ){
					if( canBusData.m_bSendSpeedM5 >= 0 ){
						canBusData.m_bSendSpeedM5 += 1;
						if( canBusData.m_bSendSpeedM5 > 180 ){
							canBusData.m_bSendSpeedM5 = 180;
						}
						
						String str = "0";
						str = str.format("%d", canBusData.m_bSendSpeedM5);
						btnShowDataM5.setText(str);
					}
				}
				
			}
		});
		btnSub5.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( canBusData.m_bSendSwitchM5 == 1 ){
					if( canBusData.m_bSendSpeedM5 >= 0 ){
						canBusData.m_bSendSpeedM5 -= 1;
						if( canBusData.m_bSendSpeedM5 < 40 ){
							canBusData.m_bSendSpeedM5 = 40;
						}
						
						String str = "0";
						str = str.format("%d", canBusData.m_bSendSpeedM5);
						btnShowDataM5.setText(str);
						
					}
				}
				
			}
		});
		
		btnOK.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				HidePlusMinus();
				canBusData.m_bSendSwitchData = (byte) (
						(canBusData.m_bSendContSwitch<<7)|
						(canBusData.m_bSendSwitchM1<<4) |
						(canBusData.m_bSendSwitchM2<<3) |
						(canBusData.m_bSendSwitchM3<<2) |
						(canBusData.m_bSendSwitchM4<<1) |
						(canBusData.m_bSendSwitchM5));
				if (mActivity.getCanService()!=null) {
					mActivity.getCanService().getBaseDecorder().SendData(SendType.CAR_SEND_SPEED_INFO, 0, 0);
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
	}



	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().SendData(SendType.CAR_REQ_CMD, 0x0D, 0x08);
		}
		InitSpeedData();
	}



	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.peugeot_speed;
	}



	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanSpeedType==type) {
			UpdateSpeedData();
		}
	}

	
}
