package com.hcn.autocan.SimpleSoft.Peugeot;

import java.util.ArrayList;
import java.util.List;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SettingItem;

public class PeugeotWarnFragment extends BaseFragment{

	CanbusData_Peugeot canbusData = null;
	
	public PeugeotWarnAdap adapter= null;
	public ListView listView = null;
	public byte stepcount = 4;
	public int countsinit = 0;
	public byte stepcountex = 7;
	
	public boolean bDownLast = false;
	public boolean bUplast = false;
	
	public View viewgroup = null;
	
	public Button seButton = null;
	public Button btnClear = null;
	public TextView dataTextView = null;
	public int removeID=0;
	public FrameLayout mNoItemLayout=null;
	
	public void updataWarnInfo(){
		if (canbusData.m_bWarnCount==0x00) {
			mNoItemLayout.setVisibility(View.VISIBLE);
		}else{
			mNoItemLayout.setVisibility(View.GONE);
		}
		adapter.notifyDataSetChanged();
	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.peugeotwarn;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		canbusData =(CanbusData_Peugeot)mActivity.getCanService().getBaseDecorder().getCanbusData();
		viewgroup = findViewById(R.id.groupCtrlon);
		seButton =findViewById(R.id.kmrsecond);
		dataTextView = findViewById(R.id.setdatatext);
		mNoItemLayout=findViewById(R.id.no_item);
		
		int nValueLen = canbusData.m_bWarnCount;
		if (canbusData.m_bWarnCount==0x00) {
			mNoItemLayout.setVisibility(View.VISIBLE);
		}else{
			mNoItemLayout.setVisibility(View.GONE);
		}
		int value[] = new int[nValueLen];
		for( int i = 0 ; i < nValueLen ; i++ ){
			value[i] = i+1;
		}

		List<SettingItem> list1 = new ArrayList<SettingItem>();
		for (int i = 0; i < value.length; i++) {
			SettingItem aItem = new SettingItem(value[i], value[i]);
			list1.add(aItem);
		}
		adapter = new PeugeotWarnAdap(list1,canbusData);

		listView = findViewById(R.id.cansetlistView);
		if (listView != null) {
			listView.setAdapter(adapter);
		}
		
		btnClear = findViewById(R.id.BtnClear1);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mActivity.getCanService().getBaseDecorder().SendData(PeugeotDataDecorder.SendType.CAE_MSG_WARN_INFO, 0,0);
		}
		
		updataWarnInfo();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {
			
		}else {
			updataWarnInfo();
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanWanrType==type) {
			updataWarnInfo();
		}
	}
}
