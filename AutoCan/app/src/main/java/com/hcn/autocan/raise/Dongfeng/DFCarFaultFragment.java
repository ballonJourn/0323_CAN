package com.hcn.autocan.raise.Dongfeng;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItemAdapter;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

public class DFCarFaultFragment extends BaseFragment{


	private String TAG= "FaultFrag";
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
		if(myDecoder.getCarFaultList() ==null)
		{
			tv_carinfo.setVisibility(View.VISIBLE);
			return;
		}
			
		tv_carinfo.setVisibility(View.INVISIBLE);
		    itemAdapter=new CarInfoItemAdapter(CanApp.GetInstance().getApplicationContext(),myDecoder.getCarFaultList()); 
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
		if(myDecoder.getCarFaultList()==null )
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
		    itemAdapter=new CarInfoItemAdapter(CanApp.GetInstance().getApplicationContext(),myDecoder.getCarFaultList()); 
		    lv_carinfo.setAdapter(itemAdapter); 
		}
		   
	 
		if(myDecoder.getCarFaultList()!=null)
		{
			if(myDecoder.getCarFaultList().size()>0)
			{
				  itemAdapter.notifyDataSetChanged();
			}
		} 
	
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		if(type==CanBaseData.CanSetUIType2)
		{
			 freshUI(canID);
		}
	}

}
