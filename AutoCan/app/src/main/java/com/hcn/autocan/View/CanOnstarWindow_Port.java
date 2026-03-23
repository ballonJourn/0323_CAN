package com.hcn.autocan.View;
 
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import java.io.UnsupportedEncodingException;
 
import com.hcn.autocan.hiworld.gm.HiWorld_DecorderGM; 
import com.hcn.autocan.hiworld.gm.HiWorld_DecorderGM_Port;
import com.hcn.autocan.hiworld.gm.onstar.OnStar;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.R;
import com.hcn.base.CanDataBaseDecorder; 

public class CanOnstarWindow_Port extends CanWindowBase {
	
	private static final String TAG = MyContants.TAG+"CanOnstarWindow->";
	private Button btnKey0 = null;
	private Button btnKey1 = null;
	private Button btnKey2 = null;
	private Button btnKey3 = null;
	private Button btnKey4 = null;
	private Button btnKey5 = null;
	private Button btnKey6 = null;
	private Button btnKey7 = null;
	private Button btnKey8 = null;
	private Button btnKey9 = null;
	private Button btnKeya = null;
	private Button btnKeyb = null;
	private Button btnDial = null;
	private Button btnDelete = null;
	private TextView textCallNum = null;
	private TextView textOnstarState = null;
	private static byte bCallNum[] = new byte[20];
	private static byte bCallNumShow[] = new byte[20];
	private static byte bSendCallNum[] = new byte[20];
	private static byte sendKeyData [];
	private static int nCount = 0;
	private String strCallNum;
    private HiWorld_DecorderGM_Port myDecoder; 
     
    private String strCallNumber=new String();
	//add by lhr
	public static interface IcloseOnStart
	{
		public void closeOnStart();
	}
	public static void setCloseStartLis(IcloseOnStart Ic)
	{
		 Iclose=Ic;
	}
	static IcloseOnStart  Iclose;
	//end
	public CanOnstarWindow_Port(int resource,CanDataBaseDecorder dataDecorder) {
		
		super();
		SetLayout(resource,Gravity.CENTER);
		  myDecoder=(HiWorld_DecorderGM_Port) dataDecorder;
		  sendKeyData=new byte[4];

		for( int i = 0 ; i < 20 ; i++ ){
			bCallNum[i] = 'F';
			bSendCallNum[i] = 0x0F;
		}
		
		textCallNum = (TextView)mLayout.findViewById(R.id.text_CallNum);
		textOnstarState = (TextView)mLayout.findViewById(R.id.text_OnstarState);
		
		ImageButton closedBtn = (ImageButton) mLayout.findViewById(R.id.closedOnstar);
		if (closedBtn != null) {
			closedBtn.setOnClickListener(new OnClickListener() {
				
				@Override
				public void onClick(View v) {
					//// TODO Auto-generated method stub
					//add by lhr
					Iclose.closeOnStart();
					//end
			//		CanbusProcessProxy.getInstance().getProtocol().SendData(0x84, 1,0);
					HideMsg();
				}
			});
		}
		
		btnKey0 = (Button)mLayout.findViewById(R.id.btn_key0);
		btnKey0.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 
				if( myDecoder.getOnStar().getStatus()==3 ){
					//发送按键
					sendOnStarCtrl(0x04,0x30);
				}else{
				 
					if(strCallNumber.length()>28)
					{
						return;
					}
				}
				strCallNumber=strCallNumber+"0";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKey1 = (Button)mLayout.findViewById(R.id.btn_key1);
		btnKey1.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( myDecoder.getOnStar().getStatus()==3 ){
					sendOnStarCtrl(0x04,0x31);
					myDecoder.sendCmdToCan(sendKeyData ,4);
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
				}
				strCallNumber=strCallNumber+"1";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKey2 = (Button)mLayout.findViewById(R.id.btn_key2);
		btnKey2.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( myDecoder.getOnStar().getStatus()==3 ){
					sendOnStarCtrl(0x04,0x32);
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
				}
				strCallNumber=strCallNumber+"2";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKey3 = (Button)mLayout.findViewById(R.id.btn_key3);
		btnKey3.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( myDecoder.getOnStar().getStatus()==3  ){
					sendOnStarCtrl(0x04,0x33);
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
					
				}
				strCallNumber=strCallNumber+"3";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKey4 = (Button)mLayout.findViewById(R.id.btn_key4);
		btnKey4.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				if( myDecoder.getOnStar().getStatus()==3 ){
					sendOnStarCtrl(0x04,0x34);
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
					
				}
				strCallNumber=strCallNumber+"4";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKey5 = (Button)mLayout.findViewById(R.id.btn_key5);
		btnKey5.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( myDecoder.getOnStar().getStatus()==3 ){
					sendOnStarCtrl(0x04,0x35);
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
				}
				strCallNumber=strCallNumber+"5";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKey6 = (Button)mLayout.findViewById(R.id.btn_key6);
		btnKey6.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( myDecoder.getOnStar().getStatus()==3 ){
					sendOnStarCtrl(0x04,0x36);
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
				}
				strCallNumber=strCallNumber+"6";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKey7 = (Button)mLayout.findViewById(R.id.btn_key7);
		btnKey7.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( myDecoder.getOnStar().getStatus()==3 ){
					sendOnStarCtrl(0x04,0x37);
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
				}
				strCallNumber=strCallNumber+"7";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKey8 = (Button)mLayout.findViewById(R.id.btn_key8);
		btnKey8.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( myDecoder.getOnStar().getStatus()==3 ){
					sendOnStarCtrl(0x04,0x38);
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
					
				}
				strCallNumber=strCallNumber+"8";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKey9 = (Button)mLayout.findViewById(R.id.btn_key9);
		btnKey9.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( myDecoder.getOnStar().getStatus()==3 ){
					sendOnStarCtrl(0x04,0x39);
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
				}
				strCallNumber=strCallNumber+"9";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKeya = (Button)mLayout.findViewById(R.id.btn_keya);
		btnKeya.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				if( myDecoder.getOnStar().getStatus()==3 ){
					sendOnStarCtrl(0x04,charToByteAscii('#'));
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
				}
				strCallNumber=strCallNumber+"#";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		
		btnKeyb = (Button)mLayout.findViewById(R.id.btn_keyb);
		btnKeyb.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if( myDecoder.getOnStar().getStatus()==3 ){
					sendOnStarCtrl(0x04,0x2A);
				}else{
					if(strCallNumber.length()>28)
					{
						return;
					}
					
				}
				strCallNumber=strCallNumber+"*";
				changSize(strCallNumber);
				textCallNum.setText(strCallNumber);
			}
		});
		final byte[]  sendDataTemp=new byte[0x22];
		btnDial = (Button)mLayout.findViewById(R.id.btn_keyDial);
		btnDial.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				Log.i(TAG, "status in dail "+ myDecoder.getOnStar().getStatus() );
				//安吉星来电时作为接听键作用 
				if( myDecoder.getOnStar().getStatus() == 1 ){
					sendOnStarCtrl(0x01,0x00); 
					myDecoder.sendCmdToCan(sendDataTemp ,4);
				}
				//安吉星关闭或者空闲时可以拨号
				else if( myDecoder.getOnStar().getStatus() <1
						||myDecoder.getOnStar().getStatus()==4){
					//抽取。
					Log.i(TAG, "dial "+strCallNumber);
					sendDataTemp[0]=0x20;
					sendDataTemp[1]=(byte) 0xBB;
					byte[] tem=null;
					try {
						tem=new byte[strCallNumber.getBytes("ISO-8859-1").length];
						tem=strCallNumber.getBytes("ISO-8859-1");
					} catch (UnsupportedEncodingException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					int temp=0,i=0;
					if(tem.length>0x20)
						temp=0x20;
					else
						temp=tem.length;
					for(i=0;i<temp;i++)
						sendDataTemp[i+2]= tem[i];	
					for(;(i+2)<0x22;i++)
						sendDataTemp[i+2]=(byte)0x0;
					myDecoder.sendCmdToCan(sendDataTemp ,sendDataTemp.length);
				}
			}
		});
		
		btnDelete = (Button)mLayout.findViewById(R.id.btn_keyDel);
		btnDelete.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				//安吉星开启 关闭时或者空闲时才能删除输入的数字
				Log.i(TAG, "status when delete "+myDecoder.getOnStar().getStatus());
				if( myDecoder.getOnStar().getStatus()<1||
						myDecoder.getOnStar().getStatus()==4){ 
					if(strCallNumber.length()!=0)
					strCallNumber=strCallNumber.substring(0, strCallNumber.length()-1);
					changSize(strCallNumber);
					textCallNum.setText(strCallNumber);
				}
				//安吉星 来去电 通话时 作为挂断作用
				else if(myDecoder.getOnStar().getStatus()==3
						||myDecoder.getOnStar().getStatus()==2){ //已经通话则挂断。去电中则挂断。
					textCallNum.setText(" ");
					strCallNumber="";
					//挂断。
					sendOnStarCtrl(0x03,0x00); 
					myDecoder.sendCmdToCan(sendDataTemp ,4);
				 
				}else {
					sendOnStarCtrl(0x02,0x00); 
					myDecoder.sendCmdToCan(sendDataTemp ,4);
				}
			}
		});
		
	
	}
	
	@Override
	protected void Update() {
		UpdateOnstarState();
		UpdateCallInNum();
	}
	
	public void UpdateCallInNum(){
		
		if(myDecoder.getOnStar().getStatus()==1)
		{
			changSize(myDecoder.getOnStar().getOnStarRecNum());
			textCallNum.setText(myDecoder.getOnStar().getOnStarRecNum());
		}
	}
	
	public void UpdateOnstarState(){ 
		switch(myDecoder.getOnStar().getStatus())
		{
		case 0x01:
			textOnstarState.setTextSize(40);
			textOnstarState.setText(R.string.hw_gm_onsar_status_calling);
			break;
		case 0x02:
			textOnstarState.setTextSize(40);
			textOnstarState.setText(R.string.hw_gm_onsar_status_dailing);
			break;
		case 0x03:
			textOnstarState.setTextSize(40);
			textOnstarState.setText(R.string.hw_gm_onsar_status_conn);
			//连接中 显示 有效期。
			if(myDecoder.getOnStar().getHoldingTimeMin()==-1)
				return;  //add init 
			textOnstarState.setTextSize(20);
			textOnstarState.setText(
					myDecoder.getStr(R.string.hw_gm_phone_time)+
					myDecoder.getOnStar().getHoldingTimeHour()+":"+myDecoder.getOnStar().getHoldingTimeMin()+'\n'
					+myDecoder.getStr(R.string.hw_gm_remind_time)+myDecoder.getOnStar().getRemindTime()+"  "
					+myDecoder.getStr(R.string.hw_gm_value_year)+myDecoder.getOnStar().getValidityYear()+'\n'
					+myDecoder.getStr(R.string.hw_gm_value_month)+myDecoder.getOnStar().getValidityMonth()+ "  "
					+myDecoder.getStr(R.string.hw_gm_value_day)+myDecoder.getOnStar().getValidityDay()+'\n'
					+"");
			break;
		case 0x04:
			textOnstarState.setText("");
			break;
		}
	
		
	}
 
	public void sendOnStarCtrl(int cmdType,int param)
	{
		sendKeyData[0]=0x02;
		sendKeyData[1]=(byte) 0xBA;
		sendKeyData[2]=(byte) cmdType;
		sendKeyData[3]= (byte) param;;
		myDecoder.sendCmdToCan(sendKeyData ,4);
	}
	
	   /** 
     * 方法一：将char 强制转换为byte 
     * @param ch 
     * @return 
     */  
    public static byte charToByteAscii(char ch){  
        byte byteAscii = (byte)ch;  
          
        return byteAscii;  
    } 
    
    public void changSize(String str)
    { 
    	 if(str==null)
    	 {
    		 return;
    	 }
    	if(str.length()>=15)
    	{
    		textCallNum.setTextSize(25);
    	}else
    	{
    		textCallNum.setTextSize(40);
    	}
    }
    
}
