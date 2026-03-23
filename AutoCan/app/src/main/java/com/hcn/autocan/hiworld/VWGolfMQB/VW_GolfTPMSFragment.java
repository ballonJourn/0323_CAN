package com.hcn.autocan.hiworld.VWGolfMQB;

import java.util.ArrayList;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;

public class VW_GolfTPMSFragment extends BaseFragment implements OnClickListener {

	CanbusData_VWGolfMQB_Hiwold vwGolfMQB_Hiwold = null;
	private CanDataBaseDecorder myDecoder;
	private Button  button = null;
	private TextView flpaTextView = null;

	private TextView frpaTextView = null;

	private TextView rlpaTextView = null;

	private TextView rrpaTextView = null;
	
	
	private TextView flpaRealTextView = null;

	private TextView frpaRealTextView = null;

	private TextView rlpaRealTextView = null;

	private TextView rrpaRealTextView = null;
	

	
	private ImageView flpaReal = null;
	private ImageView frpaReal= null;

	private ImageView rlpaReal= null;

	private ImageView rrpaReal = null;

	ArrayList<IMenuItem> menuList = null;
    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.hiword_vwgolf_tpms_fragment;
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub

        Refresh(CanBaseData.CanTPMSType, 0x00);
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
	    vwGolfMQB_Hiwold =(CanbusData_VWGolfMQB_Hiwold) mActivity.getCanService().getBaseDecorder().getCanbusData();
	    if(mActivity.getCanService()==null)
        {
        	return;
        }
	myDecoder= mActivity.getCanService().getBaseDecorder();
    	flpaTextView = findViewById(R.id.flpa);
	frpaTextView =  findViewById(R.id.frpa);
	rlpaTextView =  findViewById(R.id.rlpa);
	rrpaTextView =  findViewById(R.id.rrpa);
	flpaRealTextView =  findViewById(R.id.flpareal);
	frpaRealTextView =  findViewById(R.id.frpareal);
	rlpaRealTextView =  findViewById(R.id.rlpareal);
	rrpaRealTextView =  findViewById(R.id.rrpareal);
	flpaReal = findViewById(R.id.fl);
	frpaReal= findViewById(R.id.fr);
	rlpaReal= findViewById(R.id.rl);
	rrpaReal = findViewById(R.id.rr);
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        Refresh(CanBaseData.CanTPMSType, 0x00);
    }

    Handler mHandler = new Handler(){
    	public void handleMessage(android.os.Message msg) {
    		update();
    	};
    };
    
    private void update(){

        flpaTextView.setText(vwGolfMQB_Hiwold.mTPMS_LeftFront_ReferencesValue);
        frpaTextView.setText(vwGolfMQB_Hiwold.mTPMS_rightFront_ReferencesValue);
        rlpaTextView.setText(vwGolfMQB_Hiwold.mTPMS_LeftRear_ReferencesValue);
        rrpaTextView.setText(vwGolfMQB_Hiwold.mTPMS_rightRear_ReferencesValue);
        flpaRealTextView.setText(vwGolfMQB_Hiwold.mTPMS_LeftFront_RealValue);
        frpaRealTextView.setText(vwGolfMQB_Hiwold.mTPMS_rightFront_RealValue);
        rlpaRealTextView.setText(vwGolfMQB_Hiwold.mTPMS_LeftRear_RealValue);
        rrpaRealTextView.setText(vwGolfMQB_Hiwold.mTPMS_rightRear_RealValue);
      	
      	button = findViewById(R.id.buttonSet);
      	if (button != null) {
      		 menuList = myDecoder.getMenuItemList();
      		 if (menuList != null) {
      			 for (int i = 0; i < menuList.size(); i++) {
                    for (int j = 0; j < menuList.get(i).getSettingItem().size(); j++) {
                		ISettingItem  settingItem = menuList.get(i).getSettingItem().get(j);
                		if ((settingItem.getItemTitleRid() == 0 && settingItem.getItemTitle().equals(getString(R.string.directTirePressureTest)))
                      		|| (settingItem.getItemTitleRid() != 0 && settingItem.getItemTitleRid() == R.string.directTirePressureTest)) {
                      	
                            if (settingItem.getVisible()) {
                            	
                            	if (settingItem.getItemDialogObject() == null) {
                            		button.setText(settingItem.getItemDialogStr()[0][settingItem.getItemIndex()]);
                                    }
                            	else {
                            		String string = getString((Integer) settingItem.getItemDialogObject()[0][settingItem.getItemIndex()]);
                            		button.setText((Integer) settingItem.getItemDialogObject()[0][settingItem.getItemIndex()]);
                            		
                            	}
                            	button.setVisibility(View.INVISIBLE);
                            	button.setOnClickListener(this);
                              }
                            else {
                            	button.setVisibility(View.GONE);
                            }
                            break;
                        }
                  	}
      			 }
              }
        }
	      	
		if (vwGolfMQB_Hiwold.mTPMS_rightRear_Warn) {
      		rrpaReal.setBackgroundResource(R.drawable.wheel);
      		rrpaReal.setImageResource(R.drawable.warnicon);
      		rrpaRealTextView.setTextColor(Color.RED);
            }
      	else {
      		rrpaReal.setBackgroundResource(R.drawable.wheel);
      		rrpaReal.setImageResource(R.drawable.wheel);
      		rrpaRealTextView.setTextColor(Color.WHITE);
		}
		
		if (vwGolfMQB_Hiwold.mTPMS_LeftRear_Warn) {
      		rlpaReal.setBackgroundResource(R.drawable.wheel);
      		rlpaReal.setImageResource(R.drawable.warnicon);
      		rlpaRealTextView.setTextColor(Color.RED);
            }
      	else {
      		rlpaReal.setBackgroundResource(R.drawable.wheel);
      		rlpaReal.setImageResource(R.drawable.wheel);
      		rlpaRealTextView.setTextColor(Color.WHITE);
		}
		
		if (vwGolfMQB_Hiwold.mTPMS_rightFront_Warn) {
      		frpaReal.setBackgroundResource(R.drawable.wheel);
      		frpaReal.setImageResource(R.drawable.warnicon);
      		frpaRealTextView.setTextColor(Color.RED);
            }
      	else {
      		frpaReal.setBackgroundResource(R.drawable.wheel);
      		frpaReal.setImageResource(R.drawable.wheel);
      		frpaRealTextView.setTextColor(Color.WHITE);
		}
		
      	if (vwGolfMQB_Hiwold.mTPMS_LeftFront_Warn) {
      		flpaReal.setBackgroundResource(R.drawable.wheel);
      		flpaReal.setImageResource(R.drawable.warnicon);
      		flpaRealTextView.setTextColor(Color.RED);
            }
      	else {
      		flpaReal.setBackgroundResource(R.drawable.wheel);
      		flpaReal.setImageResource(R.drawable.wheel);
      		flpaRealTextView.setTextColor(Color.WHITE);
		}
    }
    
    @Override
    public void Refresh(int type, int canID) {
        // TODO Auto-generated method stub

        if (CanBaseData.CanTPMSType == type) {
        	mHandler.sendEmptyMessage(1);
        }
    }

@Override
public void onClick(View v) {
	// TODO Auto-generated method stub
	 menuList = myDecoder.getMenuItemList();
	 if (menuList != null) {
		 for (int i = 0; i < menuList.size(); i++) {
                  for (int j = 0; j < menuList.get(i).getSettingItem().size(); j++) {
                  	ISettingItem  settingItem = menuList.get(i).getSettingItem().get(j);
                  	  if ((settingItem.getItemTitleRid() == 0 && settingItem.getItemTitle().equals(getString(R.string.directTirePressureTest)))
                          		|| (settingItem.getItemTitleRid() != 0 && settingItem.getItemTitleRid() == R.string.directTirePressureTest)) {
                              if (settingItem.getVisible()) {
                              	String cmd = "";
                              	if ( settingItem.getItemDialogObject() == null) {
                              		 cmd = settingItem.getItemDialogStr()[1][(settingItem.getItemIndex() + 1) % 3];
                                    }
                              	else {
                              		 cmd = (String) settingItem.getItemDialogObject()[1][(settingItem.getItemIndex() + 1) % 3];
                              	}
                              	
                        	  	byte[]  cmdByte=ConvertHelper.hexString2ByteArray(cmd);
                        	  	 myDecoder.sendCmdToCan(cmdByte, cmdByte.length);
                        	  	 myDecoder.callBackSetClick(settingItem,settingItem.getItemIndex() + 1 % 3);
                              }
                              break;
                        }
                  }
            }
      }
	 
}

}
