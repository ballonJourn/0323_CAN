package com.hcn.autocan.bnr.venucia;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;

public class Bnr_CanRadarVedioWindow_360 implements OnClickListener{
	View mLayout = null;
	Context mContext = null;
	//启辰T70
	RelativeLayout PanoramaLayout = null;
	ImageButton btmPanorama1 = null;
	ImageButton btmPanorama2 = null;
	ImageButton btmPanorama3 = null;
	ImageButton btmPanorama4 = null;
	ImageButton btmPanorama5 = null;
	
	//xcj--Raise
	ImageButton PanoramaMenu = null;
	RelativeLayout  rl_avm_set_conent= null;
	boolean mMenuShow=false;
	RelativeLayout rl_avm_set_1= null;
	RelativeLayout rl_avm_set_2= null;
	RelativeLayout rl_avm_set_3= null;
	RelativeLayout rl_avm_set_4= null;
	RelativeLayout rl_avm_set_5= null;
	RelativeLayout rl_avm_set_6= null;
	RelativeLayout rl_avm_set_7= null;
	RelativeLayout rl_avm_set_8= null;
    AVMItemOnclickListener mAVMItemOnclickListener=null;
    ImageButton videoexit = null;
    CanDataBaseDecorder mCanDataBaseDecorder = null;
	Bnr_Venucia_CanbusData mCanData = null;

	private class AVMItemOnclickListener implements  OnClickListener{

	    @Override
	    public void onClick(View v) { 
		int id=v.getId();
		if(mCanData == null) {
			mCanData = (Bnr_Venucia_CanbusData) mCanDataBaseDecorder.getCanbusData();
		}
		switch (id) {
		case R.id.rl_avm_set_1:
		    if (mCanData.t70_avm_autoin==0) {
		    	mCanDataBaseDecorder.SendData( CanDataBaseDecorder.canBusSendSetData, 0x01, 0x01);
		    }else{
		    	mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendSetData, 0x01, 0x00);
		    }
		    break;
		case R.id.rl_avm_set_2:
			if (mCanData.t70_avm_firstrunin==0) {
				mCanDataBaseDecorder.SendData( CanDataBaseDecorder.canBusSendSetData, 0x02, 0x01);
			    }else{
			    	mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendSetData, 0x02, 0x00);
			    }
		    break;
		case R.id.rl_avm_set_3:
		    if (mCanData.t70_avm_logo==0) {
		    	mCanDataBaseDecorder.SendData( CanDataBaseDecorder.canBusSendSetData, 0x03, 0x01);
		    }else{
		    	mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendSetData, 0x03, 0x00);
		    }
		    break;
		case R.id.rl_avm_set_4:
		    if (mCanData.t70_avm_defaultset==0) {
		    	mCanDataBaseDecorder.SendData( CanDataBaseDecorder.canBusSendSetData, 0x04, 0x01);
		    }else{
		    	mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendSetData, 0x04, 0x01);
		    }
		    break;
		case R.id.rl_avm_set_5:
		    if (mCanData.t70_avm_leftturnin==0) {
		    	mCanDataBaseDecorder.SendData( CanDataBaseDecorder.canBusSendSetData, 0x05, 0x01);
		    }else{
		    	mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendSetData, 0x05, 0x00);
		    }		    
		    break;
		case R.id.rl_avm_set_6:
		    if (mCanData.t70_avm_rightturnin ==0) {
		    	mCanDataBaseDecorder.SendData( CanDataBaseDecorder.canBusSendSetData, 0x06, 0x01);
		    }else{
		    	mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendSetData, 0x06, 0x00);
		    }		    
		    break;
		case R.id.rl_avm_set_7:
		    if (mCanData.t70_avm_epin ==0) {
		    	mCanDataBaseDecorder.SendData( CanDataBaseDecorder.canBusSendSetData, 0x07, 0x01);
		    }else{
		    	mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendSetData, 0x07, 0x00);
		    }	 
		    break;
		case R.id.rl_avm_set_8:
		    if (mCanData.t70_avm_runin ==0) {
		    	mCanDataBaseDecorder.SendData( CanDataBaseDecorder.canBusSendSetData, 0x08, 0x01);
		    }else{
		    	mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSendSetData, 0x08, 0x00);
		    }	
		    break;
		default:
		    break;
		}
	    } 
     }

	 public void initView_venucia(View layout, Context context, CanDataBaseDecorder canDecorde, CanBaseData canData){
		 mLayout = layout;
		 mContext = context;
		 mCanDataBaseDecorder = canDecorde;
		 mCanData = (Bnr_Venucia_CanbusData)canData;
		 
		 videoexit = (ImageButton) mLayout.findViewById(R.id.PanoramaExit);
		 if (videoexit != null) {
			 videoexit.setOnClickListener(this); 
		 }
		 View layView = mLayout.findViewById(R.id.videoPanoramaExit);
		 if (layView != null) {
			 layView.setVisibility(View.VISIBLE);
		 }
		 if (videoexit != null) {
			 videoexit.setVisibility(View.VISIBLE);
		 }
		 
		 PanoramaMenu = (ImageButton) mLayout.findViewById(R.id.PanoramaMenu);
		 rl_avm_set_conent= (RelativeLayout) mLayout.findViewById(R.id.rl_avm_set_conent);
		 mAVMItemOnclickListener=new AVMItemOnclickListener();
		   	
		 if (PanoramaMenu != null) {
			 PanoramaMenu.setVisibility(View.VISIBLE);
			 PanoramaMenu.setOnClickListener(this); 
		 }
		 
		 PanoramaLayout = (RelativeLayout) mLayout.findViewById(R.id.videoPanorama);
		 if( PanoramaLayout != null ){
			 PanoramaLayout.setVisibility(View.VISIBLE);
		 }
		 
		 btmPanorama1 = (ImageButton) mLayout.findViewById(R.id.panorama1);
		 btmPanorama1.setOnClickListener(this);
		   	
		 btmPanorama2 = (ImageButton) mLayout.findViewById(R.id.panorama2);
		 btmPanorama2.setOnClickListener(this);
		 
		 btmPanorama3 = (ImageButton) mLayout.findViewById(R.id.panorama3);
		 btmPanorama3.setOnClickListener(this);
		 
		 btmPanorama4 = (ImageButton) mLayout.findViewById(R.id.panorama4);
		 btmPanorama4.setOnClickListener(this);
		 
		 btmPanorama5 = (ImageButton) mLayout.findViewById(R.id.panorama5);
		 btmPanorama5.setOnClickListener(this);
		 
		 if( btmPanorama5 != null ){
			 btmPanorama5.setVisibility(View.INVISIBLE);
		 }
				
		 if (rl_avm_set_conent!=null) {
			 rl_avm_set_1=  (RelativeLayout)rl_avm_set_conent.findViewById(R.id.rl_avm_set_1);
			 rl_avm_set_2=  (RelativeLayout)rl_avm_set_conent.findViewById(R.id.rl_avm_set_2);
			 rl_avm_set_3=  (RelativeLayout)rl_avm_set_conent.findViewById(R.id.rl_avm_set_3);
			 rl_avm_set_4=  (RelativeLayout)rl_avm_set_conent.findViewById(R.id.rl_avm_set_4);
			 rl_avm_set_5=  (RelativeLayout)rl_avm_set_conent.findViewById(R.id.rl_avm_set_5);
			 rl_avm_set_6=  (RelativeLayout)rl_avm_set_conent.findViewById(R.id.rl_avm_set_6);
			 rl_avm_set_7=  (RelativeLayout)rl_avm_set_conent.findViewById(R.id.rl_avm_set_7);
			 rl_avm_set_8=  (RelativeLayout)rl_avm_set_conent.findViewById(R.id.rl_avm_set_8); 
		               
			 if(rl_avm_set_1!=null){
				 rl_avm_set_1.setOnClickListener(mAVMItemOnclickListener);
			 }
			 if(rl_avm_set_2!=null){
				 rl_avm_set_2.setOnClickListener(mAVMItemOnclickListener);
			 }
			 if(rl_avm_set_3!=null){
				 rl_avm_set_3.setOnClickListener(mAVMItemOnclickListener);
			 }
			 if(rl_avm_set_4!=null){
				 rl_avm_set_4.setOnClickListener(mAVMItemOnclickListener);
				 rl_avm_set_4.setVisibility(View.GONE);
			 }
			 if(rl_avm_set_5!=null){
				 rl_avm_set_5.setOnClickListener(mAVMItemOnclickListener);
			 }
			 if(rl_avm_set_6!=null){
				 rl_avm_set_6.setOnClickListener(mAVMItemOnclickListener);
			 }
			 if(rl_avm_set_7!=null){
				 rl_avm_set_7.setOnClickListener(mAVMItemOnclickListener);
			 }
			 if(rl_avm_set_8!=null){
				 rl_avm_set_8.setOnClickListener(mAVMItemOnclickListener);
			 }
		 }
	 }



	 public void update_venucia() {
		 mCanData = (Bnr_Venucia_CanbusData) mCanDataBaseDecorder.getCanbusData();
		 if (mCanData == null) {
			 return;
		 }
		 if(mCanData.m_bPanoramaInfo != 0 ){

			 if( btmPanorama1!=null && btmPanorama2!=null && btmPanorama3!=null && btmPanorama4!=null && btmPanorama5!=null ){
				 switch( mCanData.m_bPanoramaInfo ){
				 	case 3:{
				 		btmPanorama1.setImageResource(R.drawable.panorama1_p);
						btmPanorama2.setImageResource(R.drawable.panorama2_n);
						btmPanorama3.setImageResource(R.drawable.panorama3_n);
						btmPanorama4.setImageResource(R.drawable.panorama4_n);
						//btmPanorama5.setImageResource(R.drawable.panorama7_n);
					}
					break;
					case 4:{
						btmPanorama1.setImageResource(R.drawable.panorama1_n);
						btmPanorama2.setImageResource(R.drawable.panorama2_p);
						btmPanorama3.setImageResource(R.drawable.panorama3_n);
						btmPanorama4.setImageResource(R.drawable.panorama4_n);
						//btmPanorama5.setImageResource(R.drawable.panorama7_n);
					}
					break;
					case 5:{
						btmPanorama1.setImageResource(R.drawable.panorama1_n);
						btmPanorama2.setImageResource(R.drawable.panorama2_n);
						btmPanorama3.setImageResource(R.drawable.panorama3_p);
						btmPanorama4.setImageResource(R.drawable.panorama4_n);
						//btmPanorama5.setImageResource(R.drawable.panorama7_n);
					}
					break;
					case 6:{
						btmPanorama1.setImageResource(R.drawable.panorama1_n);
						btmPanorama2.setImageResource(R.drawable.panorama2_n);
						btmPanorama3.setImageResource(R.drawable.panorama3_n);
						btmPanorama4.setImageResource(R.drawable.panorama4_p);
						//btmPanorama5.setImageResource(R.drawable.panorama7p);
					}
					break;
					case 7:{
						btmPanorama1.setImageResource(R.drawable.panorama1_p);
						btmPanorama2.setImageResource(R.drawable.panorama2_n);
						btmPanorama3.setImageResource(R.drawable.panorama3_n);
						btmPanorama4.setImageResource(R.drawable.panorama5_n);
						//btmPanorama5.setImageResource(R.drawable.panorama6_n);
					}
					break;
					case 8:{
						btmPanorama1.setImageResource(R.drawable.panorama1_n);
						btmPanorama2.setImageResource(R.drawable.panorama2_p);
						btmPanorama3.setImageResource(R.drawable.panorama3_n);
						btmPanorama4.setImageResource(R.drawable.panorama5_n);
						//btmPanorama5.setImageResource(R.drawable.panorama6_n);
					}
					break;
					case 9:{
						btmPanorama1.setImageResource(R.drawable.panorama1_n);
						btmPanorama2.setImageResource(R.drawable.panorama2_n);
						btmPanorama3.setImageResource(R.drawable.panorama3_p);
						btmPanorama4.setImageResource(R.drawable.panorama5_n);
						//btmPanorama5.setImageResource(R.drawable.panorama6_n);
					}
					break;
					case 10:{
						btmPanorama1.setImageResource(R.drawable.panorama1_n);
						btmPanorama2.setImageResource(R.drawable.panorama2_n);
						btmPanorama3.setImageResource(R.drawable.panorama3_n);
						btmPanorama4.setImageResource(R.drawable.panorama5_p);
						//btmPanorama5.setImageResource(R.drawable.panorama6_p);
					}
					break;
				}
			}
		 }
		 
//		 if (rl_avm_set_conent!=null) {     //由左上角开关控制显示&隐藏
//			 if (mCanData.menuShow) {
//				 rl_avm_set_conent.setVisibility(View.VISIBLE);
//			 }else{
//				 rl_avm_set_conent.setVisibility(View.GONE);
//			 }
//		 }
		 SetViewImageByID(R.id.iv_avm_set_1,(mCanData.t70_avm_autoin==0) ? R.drawable.checkbox_n: R.drawable.checkbox_p);
		 SetViewImageByID(R.id.iv_avm_set_2,(mCanData.t70_avm_firstrunin==0) ? R.drawable.checkbox_n: R.drawable.checkbox_p);
		 SetViewImageByID(R.id.iv_avm_set_3,(mCanData.t70_avm_logo==0) ? R.drawable.checkbox_n: R.drawable.checkbox_p);
		 SetViewImageByID(R.id.iv_avm_set_4,(mCanData.t70_avm_defaultset==0) ? R.drawable.checkbox_n: R.drawable.checkbox_p);
		 SetViewImageByID(R.id.iv_avm_set_5,(mCanData.t70_avm_leftturnin==0) ? R.drawable.checkbox_n: R.drawable.checkbox_p);
		 SetViewImageByID(R.id.iv_avm_set_6,(mCanData.t70_avm_rightturnin==0) ? R.drawable.checkbox_n: R.drawable.checkbox_p);
		 SetViewImageByID(R.id.iv_avm_set_7,(mCanData.t70_avm_epin==0) ? R.drawable.checkbox_n: R.drawable.checkbox_p);
		 SetViewImageByID(R.id.iv_avm_set_8,(mCanData.t70_avm_runin==0) ? R.drawable.checkbox_n: R.drawable.checkbox_p);
	        
	}
	 
	 private void SetViewImageByID(int id,int imageid){
		 if (mLayout != null) {
			 ImageView imageView = (ImageView) mLayout.findViewById(id);
			 if (imageView != null) {
				 imageView.setImageResource(imageid);
			 }
		 }
	
	 }

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		switch (v.getId()) {
		case R.id.panorama1:
			mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSet360Camera,2,0);
			break;
		case R.id.panorama2:
			mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSet360Camera,3,0);
			break;
		case R.id.panorama3:
			mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSet360Camera,4,0);
			break;
		case R.id.panorama4:
			mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSet360Camera,5,0);
			break;
		case R.id.panorama5:
			
			break;
		case R.id.PanoramaExit:
			mCanDataBaseDecorder.SendData(CanDataBaseDecorder.canBusSet360Camera,0x00, 0x00);
			mCanDataBaseDecorder. handle360Video(false);
			break;
		case R.id.PanoramaMenu:
			 if (rl_avm_set_conent != null) { 
				 if (mMenuShow) {
					 rl_avm_set_conent.setVisibility(View.GONE);
					 mMenuShow=false;
				 }else{
					 rl_avm_set_conent.setVisibility(View.VISIBLE);
					 mMenuShow=true;
					 update_venucia();
				 }
			 } 
			break;
		default:
			break;
		}
	}
}
