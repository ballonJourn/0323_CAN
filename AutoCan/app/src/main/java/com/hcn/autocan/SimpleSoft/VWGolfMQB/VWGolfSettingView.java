package com.hcn.autocan.SimpleSoft.VWGolfMQB;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.hcn.autocan.R;

public class VWGolfSettingView extends LinearLayout{

	private Context mContext;
	private ImageView mImage_id;
	private RelativeLayout mRelativeLayout;
	private TextView mText_value;
	private TextView mText_name;
	private View mLayout;
	private int mListType = 0;
	public static int Unit = 0;
	public static void setUnit(int index){
		Unit = index;
	}
	public static class InitGolfListItemData{
		int iconId = 0;
		int nameId = 0;
		int valueTatal = 0;
		int curValueIndex = 0;
		int viewType = 0;
		
		int dialogType = 0;
		
		int carCommandHead = 0;
		int carCommand = 0;
		int valueArray[] = new int[6];
		int listIndex = 0;
	}
	public VWGolfSettingView(Context context) {
		super(context);
		//// TODO Auto-generated constructor stub
		
		this.mContext = context;
		////mListType = listType;
		
		
		
	}
	 /**
	  * 
	  * @param c
	  */
	 public void initilize(){
		InitGolfListItemData ai = (InitGolfListItemData) getTag();
		mListType = ai.viewType;
		switch (mListType) {
		case 0:
			mLayout = LayoutInflater.from(this.mContext).inflate(R.layout.volkswagengolflist, null);
			mImage_id = (ImageView) mLayout.findViewById(R.id.imageIcon);
			mText_value = (TextView) mLayout.findViewById(R.id.textValue);
			mText_name = (TextView) mLayout.findViewById(R.id.textName);
			addView(mLayout);
			break;
		case 1:
			mLayout = LayoutInflater.from(this.mContext).inflate(R.layout.volkswagengolfbtnlist, null);
			mRelativeLayout = (RelativeLayout) mLayout.findViewById(R.id.btnIcon);
			mImage_id = (ImageView) mLayout.findViewById(R.id.imageIcon);
			mText_name = (TextView) mLayout.findViewById(R.id.textName);
			addView(mLayout);
			break;
		default:
			break;
		}
		
	 }
	 
	 /**
	  * 
	  * @param ai
	  */
	 public void updateView(boolean selector){
		 InitGolfListItemData ai = (InitGolfListItemData) getTag();
		 switch (mListType) {
			case 0:
				if (mText_value != null) {
					if (ai.dialogType == 0) {
						if (ai.valueTatal > ai.curValueIndex) {
							mText_value.setText(ai.valueArray[ai.curValueIndex]);
						}
						else {
							mText_value.setText("");
						}
						
					}
					else {
						setTextName(mText_value,ai);
					}
					
				}
				if (mText_name != null) {
					mText_name.setText(ai.nameId);
				}
				break;
			case 1:
				if (selector) {
					mRelativeLayout.setBackgroundResource(R.drawable.volkswagengolf_list_s);
				}
				else {
					mRelativeLayout.setBackgroundResource(R.drawable.volkswagengolf_list_n);
				}
				if (mImage_id != null) {
					mImage_id.setImageResource(ai.iconId);
				}
				if (mText_name != null) {
					mText_name.setText(ai.nameId);
				}
				break;
			default:
				break;
			}
		
	 }
	 
	 private void setTextName(TextView view,InitGolfListItemData ai)
	 {
		 switch (ai.valueArray[0]) {
			case VWGolfSettingFragment.DialogTypeProLanguage:
				setTextLanguage(view,ai.curValueIndex);
				break;
			case VWGolfSettingFragment.DialogTypeProCarSpeedWarn:
				setTextCarSpeedWarn(view,ai.curValueIndex);
				break;
			case VWGolfSettingFragment.DialogTypeFrontVol:
				setTextVolAnd(view,ai.curValueIndex);
				
				break;
			case VWGolfSettingFragment.DialogTypeFrontToneSet:
				setTextVolAnd(view,ai.curValueIndex);
			
				break;
			case VWGolfSettingFragment.DialogTypeRearVol:
				setTextVolAnd(view,ai.curValueIndex);
				
				break;
			case VWGolfSettingFragment.DialogTypeRearToneSet:
				setTextVolAnd(view,ai.curValueIndex);
		
				break;
			case VWGolfSettingFragment.DialogTypeInstrumentLight:
				

				setTextLight(view,ai.curValueIndex);
				break;
			case VWGolfSettingFragment.DialogTypeComeHomeFun:
				setTextLight_s(view,ai.curValueIndex);
				break;
			case VWGolfSettingFragment.DialogTypeLeaveHomeFun:
				setTextLight_s(view,ai.curValueIndex);
				break;
			case VWGolfSettingFragment.DialogTypeDoorEnvLight:
				setTextLight(view,ai.curValueIndex);
				break;
			case VWGolfSettingFragment.DialogTypeFootEnvLight:
				setTextLight(view,ai.curValueIndex);
				break;
			case VWGolfSettingFragment.DialogTypeDomeLightControlLighting:
				setTextLight(view,ai.curValueIndex);
				break;
			case VWGolfSettingFragment.DialogTypeProDriveMode:
				setTextDriveMode(view,ai.curValueIndex);
				break;
			default:
				break;
			}
	 }
	 
	 void setTextLight(TextView view,int indexId){

		if (view != null) {
			view.setText(indexId + "%");
		}
		
	}
		void setTextLight_s(TextView view,int indexId)
		{
			if (view != null) {
				view.setText(indexId + "s");
			}
			
		}
		void setTextVolAnd(TextView view,int indexId)
		{
			if (view != null) {
				view.setText(String.valueOf(indexId));
			}
		}
	    void setTextCarSpeedWarn(TextView view,int indexId)
	    {
	    	String ste = new String();
	    	if (Unit == 0) {
				

				ste = indexId + mContext.getString(R.string.KmH);
				view.setText(ste);
			}
			else if(Unit == 1){
				
				
				ste = indexId + mContext.getString(R.string.mph);
				view.setText(ste);
			}
	    }
	    void setTextLanguage(TextView view,int indexId)
	    {
	    	int index = 0;
	    	 switch(indexId)
			 {
			 case 0x00:
				 index = R.string.German;
				 break;
			 case 0x01:
				 index = R.string.English;
				 break;
			 case 0x02:
				 index = R.string.EnglishCh;
				 break;
			 case 0x03:
				 index = R.string.French;
				 break;
			 case 0x04:
				 index = R.string.Italian;
				 break;
			 case 0x05:
				 index = R.string.Spanish;
				 break;
			 case 0x06:
				 index = R.string.Portuguese;
				 break;
			 case 0x07:
				 index = R.string.Polish;
				 break;
			 case 0x08:
				 index = R.string.Czech;
				 break;
			 case 0x0b:
				 index = R.string.Swedish;
				 break;
			 case 0x0d:
				 index = R.string.Dutch;
				 break;
			 case 0x10:
				 index = R.string.Russian;
				 break;
			 case 0x16:
				 index = R.string.Turkish;
				 break;
			 case 0x17:
				 index = R.string.Chinese;
				 break;
			 case 0x1D:
				 index = R.string.Norwegian;
				 break;
			 }
	    	 view.setText(index);
	    }
	    
	    void setTextDriveMode(TextView view , int indexId)
	    {
	    	int index = 0;
	    	 switch(indexId)
			 {
			 case 0x01:
				 index = R.string.ComfortMode;
				 break;
			 case 0x02:
				 index = R.string.NormalMode;
				 break;
			 case 0x03:
				 index = R.string.SportMode;
				 break;
			 case 0x04:
				 index = R.string.ECOMode;
				 break;
			 case 0x05:
				 index = R.string.IndivdualMode;
				 break;
			 case 0x06:
				 index = R.string.SnowMode;
				 break;
			 //case 0x07:
			//	 index = R.string.CrossCountryMode;
			//	 break;
			 //case 0x08:
				// index = R.string.CrossCountryIndivdual;
				 //break;
			default:
				index = R.string.ComfortMode;
				break;
			 }
	    	 view.setText(index);
	    }
	    
}
