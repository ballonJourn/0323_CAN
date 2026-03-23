/**
 * 
 */
package com.hcn.autocan.hiworld.ui.carinfo;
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
public class CarInfoUIFragment extends BaseFragment{

	private String TAG=MyContants.TAG+"warn_fragment-->";
	private ListView lv_carinfo=null;
	private TextView tv_carinfo=null;
	private CarInfoItemAdapter itemAdapter;
	 private CanDataBaseDecorder myDecoder; 
	 
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		myDecoder= CanApp.GetInstance().getCanService().getBaseDecorder(); 
		return R.layout.hw_carinfo;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		lv_carinfo=(ListView)findViewById(R.id.lv_carinfo);
		tv_carinfo=(TextView)findViewById(R.id.tv_carinfo);
		if(myDecoder.getCarInfoList() ==null)
		{
			tv_carinfo.setVisibility(View.VISIBLE);
			return;
		}
			
		tv_carinfo.setVisibility(View.INVISIBLE);
		    itemAdapter=new CarInfoItemAdapter(CanApp.GetInstance().getApplicationContext(),myDecoder.getCarInfoList()); 
		   lv_carinfo.setAdapter(itemAdapter); 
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
				freshUI(0); 
		}
	}
	 
	
	private void freshUI(int canID) {
		if(myDecoder.getCarInfoList()==null )
		{
			tv_carinfo.setVisibility(View.VISIBLE);
			lv_carinfo.setVisibility(View.INVISIBLE);
			return;
		}else
		{ 
			tv_carinfo.setVisibility(View.INVISIBLE);
			lv_carinfo.setVisibility(View.VISIBLE);
		} 
	 
		if(itemAdapter==null || canID == 0xFF) {
		    itemAdapter=new CarInfoItemAdapter(CanApp.GetInstance().getApplicationContext(),myDecoder.getCarInfoList()); 
		    lv_carinfo.setAdapter(itemAdapter); 
		}
		   
	 
		if(myDecoder.getCarInfoList()!=null)
		{
			if(myDecoder.getCarInfoList().size()>=0)
			{
				  itemAdapter.notifyDataSetChanged();
			}
		} 
	
	}
	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type==CanBaseData.CanCarInfo)
		{
			getActivity().runOnUiThread(new Runnable() {
				@Override
				public void run() {
					freshUI(canID);
				}
			});
		}
	}

}
