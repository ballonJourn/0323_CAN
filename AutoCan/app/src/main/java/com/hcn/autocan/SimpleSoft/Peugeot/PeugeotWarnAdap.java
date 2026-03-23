package com.hcn.autocan.SimpleSoft.Peugeot;

import java.util.List;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotSettingAdap.SettingHoldEx;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.util.SettingItem;

public class PeugeotWarnAdap extends BaseAdapter{
	
	private static final String TAG = "PeugeotWarnAdap";
	private LayoutInflater mInflater;
	private List<SettingItem> mItems;
	CanbusData_Peugeot canbusData=null;
	public PeugeotWarnAdap(List<SettingItem> list,CanbusData_Peugeot data) {
		mInflater = (LayoutInflater)CanApp.GetInstance().getApplicationContext().getSystemService(CanApp.GetInstance().getApplicationContext().LAYOUT_INFLATER_SERVICE);
		mItems = list;
		canbusData=data;
	}

	@Override
	public int getCount() {
		// TODO Auto-generated method stub
		return mItems.size();
	}

	@Override
	public Object getItem(int position) {
		// TODO Auto-generated method stub
		return mItems.get(position);
	}

	@Override
	public long getItemId(int position) {
		// TODO Auto-generated method stub
		return position;
	}

	public void initView(SettingHoldEx settingHold, SettingItem settingItem, int pos){
		settingHold.button.setOnClickListener(new CarSettingOnClickListener(settingItem.index));
		
	}
	
	class CarSettingOnClickListener implements View.OnClickListener{
		private int sethold;
		public CarSettingOnClickListener(int Hold)
		{
			sethold = Hold;
		}
		@Override
		public void onClick(View v) {
			
			//PeugeotWarnFragment.PeugeotWarnItem.onGroupCtrlListen(sethold);
			
			//// TODO Auto-generated method stub
			
		}
	}
	
	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO Auto-generated method stub
		SettingHoldEx settingHold = null;
		if (convertView == null) 
		{
			convertView = mInflater.inflate(R.layout.peugeotwarn_view, parent, false);	
			Button info = (Button) convertView.findViewById(R.id.rightbtn);
			TextView state = (TextView) convertView.findViewById(R.id.cansettext);
            
			settingHold = new SettingHoldEx(state, info);
			convertView.setTag(settingHold);
		} 
		else 
		{
			settingHold = (SettingHoldEx)convertView.getTag();
		}
		SettingItem settingItem  = mItems.get(position);
		
		settingHold.button.setText(canbusData.m_strWanr[position]);
		
		return convertView;
	}
}
