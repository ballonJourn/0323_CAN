package com.hcn.autocan.SimpleSoft.VWGolfMQB;

import java.util.ArrayList;

import com.hcn.autocan.SimpleSoft.VWGolfMQB.VWGolfSettingView.InitGolfListItemData;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

public class VWGolfSettingAdapter extends BaseAdapter{

	private Context mContext;
	private int  mAppInfos[][];
	private int mSeletorIndex = 0;
	private int mSizeTotal = 0;
	ArrayList<View> viewArrayList = new ArrayList<View>();
	public VWGolfSettingAdapter(Context context){
		 mContext = context;
	}
	
	public VWGolfSettingAdapter(Context context,int appData[][],int total){
		 mContext = context;
		 mAppInfos = appData;
		 mSizeTotal = total;
	}
	 
	@Override
	public int getCount() {
		//// TODO Auto-generated method stub
		
		return mAppInfos.length;
	}

	@Override
	public Object getItem(int position) {
		//// TODO Auto-generated method stub
		for (int i = 0; i < viewArrayList.size(); i++) {
			if (viewArrayList.get(i) != null) {
				 InitGolfListItemData tag = (InitGolfListItemData) viewArrayList.get(i).getTag();
				 if (tag.listIndex == position) {
					return viewArrayList.get(i);
				}
				
			}
			
		}
		return null;
	}

	@Override
	public long getItemId(int position) {
		//// TODO Auto-generated method stub
		return position;
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		//// TODO Auto-generated method stub
		if(mAppInfos == null){
			   return null;
		}
		if(convertView == null){
		   InitGolfListItemData tag = new InitGolfListItemData();
		   tag.viewType = mAppInfos[position][0];
		   tag.listIndex = position;
		   tag.iconId = mAppInfos[position][1];
		   tag.nameId = mAppInfos[position][2];
		   if (tag.viewType == 0) {
			   tag.dialogType = mAppInfos[position][3];
			   tag.carCommandHead = mAppInfos[position][4];
			   tag.carCommand = mAppInfos[position][5];
			   tag.curValueIndex = mAppInfos[position][6];
			   tag.valueTatal = mAppInfos[position][7];
			   
			  
			   int i = 0;
			   for (i = 8;  i < tag.valueTatal + 8;i++) {
				   tag.valueArray[i-8] = mAppInfos[position][i];
			   }
		
		   }
		 
		   VWGolfSettingView appView = new VWGolfSettingView(mContext);
		   appView.setTag(tag);
		   appView.initilize();
		   if (mSeletorIndex == position) {
			   appView.updateView(true);
		   }
		   else {
			   appView.updateView(false);
		   }
		   convertView = appView;
		   viewArrayList.add(appView);
		}else{
		  InitGolfListItemData tag = (InitGolfListItemData) convertView.getTag();
		  tag.viewType = mAppInfos[position][0];
		  
		   tag.iconId = mAppInfos[position][1];
		   tag.nameId = mAppInfos[position][2];
		   tag.listIndex = position;
		   if (tag.viewType == 0) {
			   tag.dialogType = mAppInfos[position][3];
			   tag.carCommandHead = mAppInfos[position][4];
			   tag.carCommand = mAppInfos[position][5];
			   tag.curValueIndex = mAppInfos[position][6];
			   tag.valueTatal = mAppInfos[position][7];
			   
			  
			   int i = 0;
			   for (i = 8;  i < tag.valueTatal + 8;i++) {
				   tag.valueArray[i-8] = mAppInfos[position][i];
			   }
		   }
		   convertView.setTag(tag);
		  if (mSeletorIndex == position) {
			  ((VWGolfSettingView)convertView).updateView(true);
		   }
		   else {
			   ((VWGolfSettingView)convertView).updateView(false);
		   }
		}
		return convertView;
	}
	void setSelector(int position)
	{
		mSeletorIndex = position;
	}
	////
	void updateSingleView(int id,boolean isSelector){
		for (int i = 0; i < viewArrayList.size(); i++) {
			if (viewArrayList.get(i) != null) {
				 InitGolfListItemData tag = (InitGolfListItemData) viewArrayList.get(i).getTag();
				 if (tag.listIndex == id) {
					((VWGolfSettingView)viewArrayList.get(i)).updateView(isSelector);
					((VWGolfSettingView)viewArrayList.get(i)).postInvalidate();
					break;
				}
				
			}
			
		} 
	}
}
