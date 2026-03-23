package com.hcn.autocan.hiworld.zotye;

import java.util.ArrayList;
import java.util.List;

import android.os.Bundle;
import android.widget.ListView;

import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SettingItem;

public class ZotyeWarnFragment extends BaseFragment implements ZotyeWarnAdapt.OnSetTextListener {
	private CanbusData_Zotye mCanbusData=null;

	private ListView listView = null;
	private ZotyeWarnAdapt adapter = null;

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.kmrsetting;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mCanbusData = (CanbusData_Zotye)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		listView=findViewById(R.id.kmrcansetlistView);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
		List<SettingItem> list1 = new ArrayList<SettingItem>();
		for (int i = 0; i < mCanbusData.itemData.length; i++) {
			if (mCanbusData.itemData[i][mCanbusData.Display]==0x01) {
				SettingItem aItem = new SettingItem(
						mCanbusData.itemData[i][mCanbusData.StringID],
						mCanbusData.itemData[i][mCanbusData.Id]);
				list1.add(aItem);
			}
		}
		adapter=new ZotyeWarnAdapt(list1,mInflater);
		adapter.setOnSetTextListener(this);
		listView.setAdapter(adapter);
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {

		} else {
			UpdateList();
		}
	}

	public void UpdateList() {
		
		initData(null);
//		adapter.notifyDataSetChanged();
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanWanrType == type) {
			UpdateList();
		}
	}

	@Override
	public void OnSetTextListen(ZotyeWarnAdapt.AdapterViewHolder v, int indexId) {
		if (indexId >= 0 && indexId < mCanbusData.itemData.length) {
			v.mTitle.setText(mCanbusData.itemData[indexId][mCanbusData.StringID]);
		}
	}

	
}
