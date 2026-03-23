package com.hcn.autocan.hiworld.Nissan;

import java.util.List;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.hcn.autocan.R;
import com.hcn.util.SettingItem;

public class Nissan_HW_SettingAdapt extends BaseAdapter{
	private static final String TAG = "KmrSettingAdapt";
	private LayoutInflater mInflater;
	private List<SettingItem> mItems;
	public Nissan_HW_SettingAdapt(List<SettingItem> list, LayoutInflater inflater) {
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

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		//// TODO Auto-generated method stub
		AdapterViewHolder settingHold = null;
		if (convertView == null)
		{
			convertView = mInflater.inflate(R.layout.kmrsettingitem, parent, false);
			settingHold = new AdapterViewHolder();
			settingHold.mTitle = (TextView) convertView.findViewById(R.id.title);
			settingHold.mValue = (TextView) convertView.findViewById(R.id.value);
			convertView.setTag(settingHold);
		}
		else
		{
			settingHold = (AdapterViewHolder)convertView.getTag();
		}

		SettingItem settingItem  = mItems.get(position);
		if (mOnSetTextListener!=null) {
			mOnSetTextListener.OnSetTextListen(settingHold, settingItem.index);
		}
		return convertView;
	}

	public static class AdapterViewHolder
	{
		public TextView mTitle;
		public TextView mValue;
	}

	public interface OnSetTextListener
	{
		void OnSetTextListen(AdapterViewHolder v, int indexId);
	}
	private OnSetTextListener mOnSetTextListener = null;

	public void setOnSetTextListener(OnSetTextListener listener){
		mOnSetTextListener = listener;
	}

}


