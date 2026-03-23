/**
 * 
 */
package com.hcn.autocan.hiworld.warn;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

import android.os.Bundle; 
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

/**
 * @author lhr
 *2018-09-12
 */
public class WarnFragment extends BaseFragment{

	private String TAG=MyContants.TAG+"warn_fragment-->";
	private ListView lv_warn=null;
	private TextView tv_warn=null;
	private WarnItemAdapter itemAdapter;
	 private CanDataBaseDecorder  myDecoder;
	 private CanBaseData mCanbusData; 
	 
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		myDecoder= mActivity.getCanService().getBaseDecorder();
		mCanbusData=  myDecoder.getCanbusData();
		return R.layout.hw_warn;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		lv_warn=(ListView)findViewById(R.id.lv_warn);
		tv_warn=(TextView)findViewById(R.id.tv_warn);
		if(mCanbusData.getWarnList()==null )
		{
			tv_warn.setVisibility(View.VISIBLE);
			return;
		}
			
		tv_warn.setVisibility(View.INVISIBLE);
		    itemAdapter=new WarnItemAdapter(CanApp.GetInstance().getApplicationContext(),mCanbusData.getWarnList()); 
		   lv_warn.setAdapter(itemAdapter); 
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if(!hidden)
		{ 
				freshUI(); 
		}
	}


	private void freshUI() {
		if (mCanbusData.getWarnList() == null || mCanbusData.getWarnList().isEmpty()) {
			tv_warn.setVisibility(View.VISIBLE);
			lv_warn.setVisibility(View.INVISIBLE);
		} else {
			tv_warn.setVisibility(View.INVISIBLE);
			lv_warn.setVisibility(View.VISIBLE);
			if (itemAdapter == null) {
				itemAdapter = new WarnItemAdapter(CanApp.GetInstance().getApplicationContext(), mCanbusData.getWarnList());
				lv_warn.setAdapter(itemAdapter);
			} else {
				itemAdapter.notifyDataSetChanged();
			}
		}
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type==CanBaseData.CanWanrType)
		{
			 freshUI();
		}
	}

}
