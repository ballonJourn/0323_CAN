/**
 * 
 */
package com.hcn.autocan.bnr.honda;

import com.hcn.autocan.View.MyTextView;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanDataBaseDecorder;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.TextView;

/**
 * @author lhr
 * 09-14 比纳瑞协议 奥德赛 原车内容显示
 *2018-11-15
 */
public class Fragment_ODS extends BaseFragment implements OnClickListener{

	private String TAG=MyContants.TAG;
	private MyTextView tv_value_title=null;
	private MyTextView tv_menu_one=null;
	private MyTextView tv_menu_two=null;
	private MyTextView tv_menu_three=null;
	
	private TextView tv_status_value_auto_select=null;
	private TextView bnr_hd_value_st_status=null;
	private TextView bnr_hd_value_scan=null;
	private TextView bnr_hd_cd_value_status=null;
	private TextView usb_value_status_play=null;
	private TextView usb_value_devices=null;
	
	private TextView bnr_hd_volume_value=null;
	
	  private CanDataBaseDecorder myDecoder;
	    private CanData_BNR_Honda mCanData;
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		return R.layout.layout_ods;
	}

	@Override
	protected void initView() {
		// TODO Auto-generated method stub
		 tv_value_title=(MyTextView)findViewById(R.id.tv_value_title);
		 tv_menu_one=(MyTextView)findViewById(R.id.tv_menu_one);
		 tv_menu_two=(MyTextView)findViewById(R.id.tv_menu_two);
		 tv_menu_three=(MyTextView)findViewById(R.id.tv_menu_three);
		
		 tv_status_value_auto_select=findViewById(R.id.tv_status_value_auto_select);
		 bnr_hd_value_st_status=findViewById(R.id.bnr_hd_value_st_status);
		 bnr_hd_value_scan=findViewById(R.id.bnr_hd_value_scan);
		 bnr_hd_cd_value_status=findViewById(R.id.bnr_hd_cd_value_status);
		 usb_value_status_play=findViewById(R.id.usb_value_status_play);
		 usb_value_devices=findViewById(R.id.usb_value_devices);
		 bnr_hd_volume_value=findViewById(R.id.bnr_hd_volume_value);
		 
		 myDecoder=  CanApp.GetInstance().getCanService().getBaseDecorder();
		 mCanData=( CanData_BNR_Honda )myDecoder.getCanbusData();
		 
		 updateUI();
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onHiddenChanged(boolean hidden) {
		// TODO Auto-generated method stub
		super.onHiddenChanged(hidden);
		if(!hidden) {
			updateUI();
		}
	}
	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
		updateUI();
	}

	private int   COLOR_HIGH_LINE=0xffa64d79; 
	private void updateUI()
	{
		dealHighLight(mCanData.getMenu_title(),tv_value_title);
		dealHighLight(mCanData.getMenu_one(),tv_menu_one);
		dealHighLight(mCanData.getMenu_two(),tv_menu_two);
		dealHighLight(mCanData.getMenu_three(),tv_menu_three); 
		
		 tv_value_title.setText(""+mCanData.getMenu_title().getContent());
		 tv_menu_one.setText(""+mCanData.getMenu_one().getContent());
		 tv_menu_two.setText(""+mCanData.getMenu_two().getContent());
		 tv_menu_three.setText(""+mCanData.getMenu_three().getContent());
		 
		 if(mCanData.isRadio_auto_select()) {
			 tv_status_value_auto_select.setText(R.string.bnr_hd_radio_yes);
		 }else {
			 tv_status_value_auto_select.setText(R.string.bnr_hd_radio_no);
		 }
		 
		 if(mCanData.isRadio_st()) {
			 bnr_hd_value_st_status.setText(R.string.bnr_hd_radio_yes);
		 }else {
			 bnr_hd_value_st_status.setText(R.string.bnr_hd_radio_no);
		 }
		 if(mCanData.isRadio_scan()) {
			 bnr_hd_value_scan.setText(R.string.bnr_hd_radio_yes);
		 }else {
			 bnr_hd_value_scan.setText(R.string.bnr_hd_radio_no);
		 }
		 
		if(mCanData.getCd_satus()==1) {
			bnr_hd_cd_value_status.setText(R.string.bnr_hd_cd_sigal);
		 }else if(mCanData.getCd_satus()==2) {
				bnr_hd_cd_value_status.setText(R.string.bnr_hd_cd_random);
		 }else if(mCanData.getCd_satus()==3) {
				bnr_hd_cd_value_status.setText(R.string.bnr_hd_cd_scan);
		 } else{
				bnr_hd_cd_value_status.setText(R.string.bnr_hd_cd_nomal);
		 } 
		 
		 if(mCanData.isUsb_devices()) {
			 usb_value_devices.setText(R.string.bnr_hd_usb_status_have);
		 }else {
			 usb_value_devices.setText(R.string.bnr_hd_usb_status_no);
		 }
		 
		 if(mCanData.getUsb_status()==1) {
			 usb_value_status_play.setText(R.string.bnr_hd_usb_sigal);
		 }else  if(mCanData.getUsb_status()==2) {
			 usb_value_status_play.setText(R.string.bnr_hd_usb_folder_cycle);
		 }else  if(mCanData.getUsb_status()==3) {
			 usb_value_status_play.setText(R.string.bnr_hd_usb_folder_random);
		 }else  if(mCanData.getUsb_status()==4) {
			 usb_value_status_play.setText(R.string.bnr_hd_usb_disk_random);
		 }else  if(mCanData.getUsb_status()==5) {
			 usb_value_status_play.setText(R.string.bnr_hd_usb_disk_scan);
		 }else  if(mCanData.getUsb_status()==6) {
			 usb_value_status_play.setText(R.string.bnr_hd_usb_folder_scan);
		 }else    {
			 usb_value_status_play.setText(R.string.bnr_hd_usb_nomal);
		 }
		  
		 bnr_hd_volume_value.setText(""+mCanData.getVolume());
	}
	
	private void dealHighLight(Bean_ODS_I item ,TextView tv) {
		Log.i(TAG, "high light "+item.isHighL_flag());
		if(item.isHighL_flag()) {
			tv.setBackgroundColor(COLOR_HIGH_LINE); 
		}else {
			tv.setBackgroundColor(0x00);
		}
	}
}
