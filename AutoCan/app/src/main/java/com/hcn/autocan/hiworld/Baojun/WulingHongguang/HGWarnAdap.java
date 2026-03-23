package com.hcn.autocan.hiworld.Baojun.WulingHongguang;

import java.util.List;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.util.SettingItem;

public class HGWarnAdap extends BaseAdapter{
	
	private static final String TAG = "HGWarnAdapter";
	private LayoutInflater mInflater;
	private List<SettingItem> mItems;
	CanbusData_Hongguang canbusData=null;
	public HGWarnAdap(List<SettingItem> list,CanbusData_Hongguang data) {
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
	
	public static class SettingHoldEx
	{
		public TextView textView;
		SettingHoldEx(TextView txt)
		{
			textView = txt;
		}	
	}
	
	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		// TODO Auto-generated method stub
		SettingHoldEx settingHold = null;
		if (convertView == null) 
		{
			convertView = mInflater.inflate(R.layout.hgwarn_view, parent, false);	
			TextView state = (TextView) convertView.findViewById(R.id.cansettext);
			settingHold = new SettingHoldEx(state);
			convertView.setTag(settingHold);
		} 
		else 
		{
			settingHold = (SettingHoldEx)convertView.getTag();
		}
		SettingItem settingItem  = mItems.get(position);
		if(0 != settingItem.textid){
		    settingHold.textView.setText(canbusData.m_strWanr[settingItem.textid - 1]);
		}
		return convertView;
	}
}
