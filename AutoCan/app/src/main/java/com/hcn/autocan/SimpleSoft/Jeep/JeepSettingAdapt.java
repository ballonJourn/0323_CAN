package com.hcn.autocan.SimpleSoft.Jeep;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.util.SettingItem;

import java.util.List;


public class JeepSettingAdapt extends BaseAdapter{
	
	private static final String TAG = "Doblo";
	private LayoutInflater mInflater;
	private List<SettingItem> mItems;
	public JeepSettingAdapt(List<SettingItem> list, LayoutInflater inflater) {
		mInflater = inflater;
		mItems = list;
	}

	@Override
	public int getCount() {
		// TODO Auto-generated method stub
		return mItems.size();
	}

	@Override
	public SettingItem getItem(int position) {
		// TODO Auto-generated method stub
		return mItems.get(position);
	}

	@Override
	public long getItemId(int position) {
		// TODO Auto-generated method stub
		return position;
	}

	private OnBtnClickListener mGroupCtrlClickListener = null;
	public void setBtnClickListen(OnBtnClickListener listener)
	{
		mGroupCtrlClickListener = listener;
	}
	public interface OnBtnClickListener{
		void OnBtnClickListen(int id);
	}
	class CarSettingOnClickListener implements View.OnClickListener{
		private int sethold;
		public CarSettingOnClickListener(int Hold)
		{
			sethold = Hold;
		}
		@Override
		public void onClick(View v) {
			
			mGroupCtrlClickListener.OnBtnClickListen(sethold);
			
			//// TODO Auto-generated method stub
			
		}
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		//// TODO Auto-generated method stub
		AdapterViewHolder settingHold = null;
		if (convertView == null) 
		{
			convertView = mInflater.inflate(R.layout.jeepsettingitem, parent, false);
			settingHold = new AdapterViewHolder();
			settingHold.mTitle = (TextView) convertView.findViewById(R.id.title);
			settingHold.mValue = (TextView) convertView.findViewById(R.id.value);
			convertView.setTag(settingHold);
		} 
		else 
		{
			settingHold = (AdapterViewHolder) convertView.getTag();
		}
		SettingItem settingItem  = mItems.get(position);
		mOnSetTextListener.OnSetTextListen(settingHold, settingItem.index);
		return convertView;
	}

	public static class AdapterViewHolder
	{
		public TextView mTitle;
		public TextView mValue;
	}

	private OnSetTextListener mOnSetTextListener = null;
	public interface OnSetTextListener
	{
		void OnSetTextListen(AdapterViewHolder v, int indexId);
	}
	public void setOnSetTextListener(OnSetTextListener listener){
		mOnSetTextListener = listener;
	}

}
