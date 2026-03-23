/**
 * 
 */
package com.hcn.autocan.hiworld.gm.onstar;
 
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.gm.HiWorld_DecorderGM;
import com.hcn.autocan.hiworld.gm.HiWorld_DecorderGM_Port;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/**
 * @author lhr
 *2018-07-22
 */
public class OnStarPortFragment extends BaseFragment implements View.OnClickListener{

	 private HiWorld_DecorderGM_Port myDecoder;
	 private OnStar onstar;
	 private Button btn_reboot_onstar;
	 private TextView tv_warn_info;
	 private TextView tv_onstar_priv_name;
	 private TextView tv_onstar_bt_name ;
	 private TextView tv_onstar_bt_pwd;
	 private Button btn_onstar_bt_pair;
	 private Button btn_onstar_bt_del;
	@Override
	protected int setLayoutResouceId() {
		// TODO Auto-generated method stub
		 myDecoder=(HiWorld_DecorderGM_Port) mActivity.getCanService().getBaseDecorder();
		 onstar=myDecoder.getOnStar();
		return R.layout.gmonstar_info;
	}

	@Override
	protected void initView() {
		btn_reboot_onstar=(Button)findViewById(R.id.btn_reboot_onstar);
		tv_warn_info=(TextView)findViewById(R.id.tv_warn_info);
		tv_onstar_priv_name=(TextView)findViewById(R.id.tv_onstar_priv_name);
		tv_onstar_bt_name=(TextView)findViewById(R.id.tv_onstar_bt_name);
		tv_onstar_bt_pwd=(TextView)findViewById(R.id.tv_onstar_bt_pwd);
		btn_onstar_bt_pair=(Button)findViewById(R.id.btn_onstar_bt_pair);
		btn_onstar_bt_del=(Button)findViewById(R.id.btn_onstar_bt_del);
		btn_reboot_onstar.setOnClickListener(this);
		btn_onstar_bt_pair.setOnClickListener(this);
		btn_onstar_bt_del.setOnClickListener(this);
		 freshUI() ;
	}

	@Override
	protected void initData(Bundle arguments) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void Refresh(int type, int canID) {
		// TODO Auto-generated method stub
	 
		if(type==CanBaseData.CanOnStar)
		{
			
			freshUI();
		}
	}

	/**
	 * 
	 */
	private void freshUI() {
		// TODO Auto-generated method stub
		tv_warn_info.setText(onstar.getWarnTypeMsg());
		tv_onstar_priv_name.setText(onstar.getOnStarPrivateNum());
		tv_onstar_bt_name.setText(onstar.getBtPhoneName());
		tv_onstar_bt_pwd.setText(onstar.getOnStarPairPWD());
	}

	byte sendDataTemp[]= new byte[10];
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		switch(v.getId())
		{
		case R.id.btn_onstar_bt_pair:
			sendDataTemp[0]=0x01;
			sendDataTemp[1]=(byte) 0xCA;
			sendDataTemp[2]=(byte) 0x01; 
			myDecoder.sendCmdToCan(sendDataTemp, 3);
			break;
		case R.id.btn_onstar_bt_del:
			sendDataTemp[0]=0x01;
			sendDataTemp[1]=(byte) 0xCA;
			sendDataTemp[2]=(byte) 0x02; 
			myDecoder.sendCmdToCan(sendDataTemp, 3);
			break;
		case R.id.btn_reboot_onstar:
			if(myDecoder.getOnStar().getOnStarFunc()==1)
			{
				myDecoder.showOnStar();
			}
			else 
			{
				//提示不带安吉星
				//coder.noOnstar();
			}
			break;
		}
	}

}
