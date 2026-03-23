package com.hcn.autocan.SimpleSoft.Peugeot;

import java.util.ArrayList;
import java.util.List;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;

import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotInfoSimpleAdapter.SettingView;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotInfoSimpleAdapter.onSetTextInterface;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.SettingItem;

public class Peugeot_infoFragment extends BaseFragment implements
		onSetTextInterface {
	private View mLayout = null;
	private ListView mListView = null;
	CanbusData_Peugeot mCanbusData = null;
	public final static int Peugeot_ID = 0;
	public final static int Peugeot_NameId = 1;
	public final static int Peugeot_Have = 2;
	public final static int Peugeot_curValue = 3;

	
	private PeugeotInfoSimpleAdapter mSimpleInfoAdapter = null;
	
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.peugeot_info;
	}
	
	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		if (mActivity.getCanService()!=null) {
			mCanbusData= (CanbusData_Peugeot)mActivity.getCanService().getBaseDecorder().getCanbusData();
		}
		
		mListView = findViewById(R.id.list);
		if (mListView == null) {
			return;
		}

		List<SettingItem> mList = new ArrayList<SettingItem>();
		for (int i = 0; i < mCanbusData.mItem.length; i++) {
			if (mCanbusData.mItem[i][Peugeot_Have] == 1) {
				SettingItem nSettingItem = new SettingItem(
						mCanbusData.mItem[i][Peugeot_NameId], mCanbusData.mItem[i][Peugeot_ID]);
				mList.add(nSettingItem);
			}

		}
		mSimpleInfoAdapter = new PeugeotInfoSimpleAdapter(mList);
		mSimpleInfoAdapter.setSetTextInterface(this);
		mListView.setAdapter(mSimpleInfoAdapter);
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if (hidden) {

		} else {
			Refresh(CanBaseData.CanCarInfo,0x00);
		}
	}

	@Override
	public void onSetTextListen(SettingView views, int id) {
		// TODO Auto-generated method stub
		if (id<0 || id >= mCanbusData.mItem.length) {
			return;
		}
		views.textname.setText(mCanbusData.mItem[id][Peugeot_NameId]);
		views.textname.setTextColor(getResources().getColorStateList(
				R.color.button_text_color_n));
		try {
			views.textValue.setText(mCanbusData.mItem[id][Peugeot_curValue + 1
					+ mCanbusData.mItem[id][Peugeot_curValue]]);
			// }
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if (CanBaseData.CanCarInfo == type) {
			mSimpleInfoAdapter.notifyDataSetChanged();
		}
	}
}
