package com.hcn.autocan.hiworld.Baojun.WulingHongguang;

import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

public class HGWarnFragment extends BaseFragment {

	CanbusData_Hongguang canbusData = null;

	public HGWarnAdap adapter = null;
	public ListView listView = null;
	public byte stepcount = 4;
	public int countsinit = 0;
	public byte stepcountex = 7;

	public boolean bDownLast = false;
	public boolean bUplast = false;

	public View viewgroup = null;

	public TextView dataTextView = null;
	public int removeID = 0;
	public FrameLayout mNoItemLayout = null;

	public void updataWarnInfo() {
		if (canbusData.m_bWarnCount == 0x00) {
			mNoItemLayout.setVisibility(View.VISIBLE);
		} else {
			mNoItemLayout.setVisibility(View.GONE);
			adapter.notifyDataSetChanged();
		}
		
	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.peugeotwarn;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		canbusData = (CanbusData_Hongguang) mActivity.getCanService()
				.getBaseDecorder().getCanbusData();
		viewgroup = findViewById(R.id.groupCtrlon);
		dataTextView = findViewById(R.id.setdatatext);
		mNoItemLayout = findViewById(R.id.no_item);

		if (canbusData.m_bWarnCount == 0x00) {
			mNoItemLayout.setVisibility(View.VISIBLE);
		} else {
			mNoItemLayout.setVisibility(View.GONE);
		}
		
		
		adapter = new HGWarnAdap(canbusData.mItems, canbusData);

		listView = findViewById(R.id.cansetlistView);
		if (listView != null) {
			listView.setAdapter(adapter);
		}

	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub

		updataWarnInfo();
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {

		} else {
			updataWarnInfo();
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanWanrType == type) {
			updataWarnInfo();
		}
	}
}
