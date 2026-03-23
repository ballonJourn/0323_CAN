package com.hcn.autocan.XBS.toyota;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.raise.Toyota.CanbusData_Raise_Toyota;
import com.hcn.autocan.ui.fuel.FuelPanel;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import java.util.ArrayList;

public class XBS_FuelFragment extends BaseFragment implements View.OnClickListener {

	CanbusData_Raise_Toyota mCanbusData;

	FuelPanel mFuelPanel;

	Button btnUpdateFuel, btnClearFuel, btnClear15Min;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.xbs_fuel_fragment;
	}

	@Override
	protected void initView() {
		mFuelPanel = findViewById(R.id.fuePanel);
		mCanbusData = (CanbusData_Raise_Toyota)
				CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
		if(mCanbusData.listFuel == null){
			mCanbusData.listFuel = new ArrayList<Integer>();
			for(int i=0; i< 30; i++){
				mCanbusData.listFuel.add(0);
			}
		}
		mFuelPanel.initData(mCanbusData.listFuel);
		mFuelPanel.setDiagramTitle(getString(R.string.minute_oil)+" (MPG)");
		//
		btnUpdateFuel = findViewById(R.id.updateHistoryFuel);
		btnUpdateFuel.setOnClickListener(this);
		btnClearFuel = findViewById(R.id.clearHistoryFuel);
		btnClearFuel.setOnClickListener(this);
		btnClear15Min = findViewById(R.id.clear15MinFuel);
		btnClear15Min.setOnClickListener(this);
	}

	@Override
	protected void initData(Bundle arguments) {

	}

	@Override
	public void Refresh(int type, int canID) {
		if(type == CanBaseData.CanOilType){
			int max = 1;
			if(mCanbusData.unitFuelBefore == 0) {
				max = 6;//实际最大范围60mpg,UI最大范围100,协议数据是实际值10倍
				mFuelPanel.setDiagramTitle(getString(R.string.minute_oil)+" (MPG)");
			}else if(mCanbusData.unitFuelBefore == 1){
				max = 3;
				mFuelPanel.setDiagramTitle(getString(R.string.minute_oil)+" (KM/L)");
			}else if(mCanbusData.unitFuelBefore == 2){
				max = 3;
				mFuelPanel.setDiagramTitle(getString(R.string.minute_oil)+" (L/100KM)");
			}
			for(int i=0; i<mCanbusData.listFuel.size(); i++){
				mFuelPanel.updateData(i,(mCanbusData.listFuel.get(i)/10.0f)+"",
						mCanbusData.listFuel.get(i)/max);
			}
		}
	}

	@Override
	public void onClick(View view) {
		switch (view.getId()){
			case R.id.updateHistoryFuel:
				CanApp.GetInstance().getCanService().getBaseDecorder().sendStringCmd("D3020800");
				break;
			case R.id.clearHistoryFuel:
				CanApp.GetInstance().getCanService().getBaseDecorder().sendStringCmd("D3020900");
				break;
			case R.id.clear15MinFuel:
				CanApp.GetInstance().getCanService().getBaseDecorder().sendStringCmd("D3020A00");
				break;
			default:
				break;
		}
	}
}
