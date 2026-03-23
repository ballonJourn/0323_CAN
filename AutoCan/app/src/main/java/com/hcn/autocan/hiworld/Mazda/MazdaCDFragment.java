package com.hcn.autocan.hiworld.Mazda;

import java.io.UnsupportedEncodingException;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.TextView;

import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class MazdaCDFragment extends BaseFragment {
	
	private final boolean DEBUG=true;
	public static final String TAG = "MazdaCDFragment";
	
	private TextView textUsbSongName = null;
	private TextView textUsbSongAlbum = null;
	private TextView textUsbSongMusic = null;
	private ProgressBar ProgressBarUsb = null; 
	private TextView textCurrTime = null;
	private TextView textFile2CurrNum = null;
	private Button btnUsbFR = null;
	private Button btnUsbFF = null;
	private Button btnUsbPlay= null;
	private Button btnUsbPause= null;
	private Button btnUsbFileUp = null;
	private Button btnUsbFileDown = null;
	
	private Button btnUsbRandom= null;
	private Button btnUsbCycle = null;
	private Button btnUsbCycle1 = null;
	
	private TextView textErrorInfo = null;
	private TextView textCurrFloder =null;
	private TextView  textTolTime = null;
	private TextView textCDState =null;
	private View Layout = null;
	private View viewUsbNomal = null;
	private View viewUsbError = null;
	
	CanbusData_Mazda mCanbusData = null;

	//////////////
    private RadioButton rbRptOff = null;
    private RadioButton rbRptFold = null;
    private RadioButton rbRptTrack = null;
    private RadioButton rbRdmOff = null;
    private RadioButton rbRdmFold = null;
    private RadioButton rbRdmDisc = null;
    private Button btnCDOff = null;
    private Button btnCDON = null;
    private Button btnMenu = null;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.hiworld_mazda_cd_layout;
	}

	@Override
	protected void initView() {
		
		textErrorInfo = findViewById(R.id.UsbErrorInfo);
		textUsbSongName = findViewById(R.id.UsbSongNameText);
		textUsbSongAlbum = findViewById(R.id.UsbSongAlbumText);
		textUsbSongMusic = findViewById(R.id.UsbSongMusicText);
		ProgressBarUsb = findViewById(R.id.UsbProgressBar);
		textCurrTime =findViewById(R.id.UsbCurrTime);
		textFile2CurrNum = findViewById(R.id.UsbFileNum);
		textCDState= findViewById(R.id.cdStateText);
		
		btnUsbFR = findViewById(R.id.UsbFRBtn);
		btnUsbFF = findViewById(R.id.UsbFFBtn);
		btnUsbFileUp = findViewById(R.id.UsbFileUpBtn);
		btnUsbFileDown = findViewById(R.id.UsbFileDownBtn);
		btnUsbPlay = findViewById(R.id.UsbPlayBtn);
		btnUsbPause = findViewById(R.id.UsbPauseBtn);
		btnUsbRandom = findViewById(R.id.UsbRandom);
		btnUsbCycle = findViewById(R.id.UsbCycle);
		btnUsbCycle1 = findViewById(R.id.UsbCycle1);
		viewUsbNomal = findViewById(R.id.CanUsbNomalPage);
		viewUsbError = findViewById(R.id.CanUsbErrorPage);
		textCurrFloder=findViewById(R.id.UsbcurrFloder);
		textTolTime =findViewById(R.id.UsbTolTime);

        rbRptOff = (RadioButton) findViewById(R.id.rb_rpt_off);
        rbRptFold = (RadioButton) findViewById(R.id.rb_rpt_fold);
        rbRptTrack = (RadioButton) findViewById(R.id.rb_rpt_track);
        rbRdmOff = (RadioButton) findViewById(R.id.rb_rdm_off);
        rbRdmFold = (RadioButton) findViewById(R.id.rb_rdm_fold);
        rbRdmDisc = (RadioButton) findViewById(R.id.rb_rdm_disc);
        btnCDOff = (Button) findViewById(R.id.btn_close_cd);
        btnCDON = (Button) findViewById(R.id.btn_open_cd);
        btnMenu = (Button) findViewById(R.id.btn_menu);
	}
	
	@Override
	public void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		//mICBMManager.request(AppMode.AUX);//LBW
	}
	
	@Override
	protected void setListener() {
		// TODO Auto-generated method stub
		super.setListener();
		
		btnUsbPlay.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 Log.d(TAG, "play");
					 	byte[] data = {0x02,(byte)0xf2,0x01,0x00};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		         }
			}
		});
		
		btnUsbPause.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 Log.d(TAG, "pause");
					 	byte[] data = {0x02,(byte)0xf2,0x02,0x00};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data,data.length);
		         }
			}
		});
		
		btnUsbFR.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 	byte[] data = {0x02,(byte)0xf2,0x07,0x01};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
			}
		});
		btnUsbFR.setOnLongClickListener(new View.OnLongClickListener() {
			
			@Override
			public boolean onLongClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					    byte[] data = {0x02,(byte)0xf2,0x08,0x01};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
				return true;
			}
		});
		
		btnUsbFF.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 byte[] data = {0x02,(byte)0xf2,0x07,0x00};
					 CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
			}
		});
		btnUsbFF.setOnLongClickListener(new View.OnLongClickListener() {
			
			@Override
			public boolean onLongClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					    byte[] data = {0x02,(byte)0xf2,0x08,0x00};
					 CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
				return true;
			}
		});
		
		btnUsbFileUp.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					    byte[] data = {0x02,(byte)0xf2,0x06,0x01};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
			}
		});
		
		btnUsbFileDown.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 byte[] data = {0x02,(byte)0xf2,0x06,0x00};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
			}
		});
		
		btnUsbRandom.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 	byte[] data = {0x02,(byte)0xf2,0x01,0x01};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
			}
		});
		btnUsbRandom.setOnLongClickListener(new View.OnLongClickListener() {
			
			@Override
			public boolean onLongClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 byte[] data = {0x02,(byte)0xf2,0x05,0x02};
		             CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
				return true;
			}
		});
		
	
		
		btnUsbCycle.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 	byte[] data = {0x02,(byte)0xf2,0x03,0x00};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
			}
		});
		btnUsbCycle.setOnLongClickListener(new View.OnLongClickListener() {
			
			@Override
			public boolean onLongClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 byte[] data = {0x02,(byte)0xf2,0x05,0x00};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
				return true;
			}
		});
		
		btnUsbCycle1.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 	byte[] data = {0x02,(byte)0xf2,0x03,0x02};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
			}
		});
		
		btnUsbCycle1.setOnLongClickListener(new View.OnLongClickListener() {
			
			@Override
			public boolean onLongClick(View v) {
				// TODO Auto-generated method stub
				 if (CanApp.GetInstance().getCanService()!=null) {
					 byte[] data = {0x02,(byte)0xf2,0x03,0x01};
		                CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
		            }
				return true;
			}
		});

///////////////////////
		rbRptOff.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				if (CanApp.GetInstance().getCanService()!=null && isChecked) {
					byte[] data = {0x02,(byte)0xf2,0x03,0x00};
					CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
				}
			}
		});
		rbRptFold.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (CanApp.GetInstance().getCanService()!=null && isChecked) {
                    byte[] data = {0x02,(byte)0xf2,0x03,0x01};
                    CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }
        });
		rbRptTrack.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (CanApp.GetInstance().getCanService()!=null && isChecked) {
                    byte[] data = {0x02,(byte)0xf2,0x03,0x02};
                    CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }
        });
        rbRdmOff.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (CanApp.GetInstance().getCanService()!=null && isChecked) {
                    byte[] data = {0x02,(byte)0xf2,0x05,0x00};
                    CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }
        });
        rbRdmFold.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (CanApp.GetInstance().getCanService()!=null && isChecked) {
                    byte[] data = {0x02,(byte)0xf2,0x05,0x01};
                    CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }
        });
        rbRdmDisc.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (CanApp.GetInstance().getCanService()!=null && isChecked) {
                    byte[] data = {0x02,(byte)0xf2,0x05,0x02};
                    CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }
        });
        btnCDOff.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                if (CanApp.GetInstance().getCanService()!=null) {
                    byte[] data = {0x02,(byte)0xf2,0x09,0x00};
                    CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }
        });
        btnCDON.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                if (CanApp.GetInstance().getCanService()!=null) {
                    byte[] data = {0x02,(byte)0xf2,0x09,0x01};
                    CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
                }
            }
        });
		btnMenu.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (CanApp.GetInstance().getCanService()!=null) {
					byte[] data = {0x02,(byte)0xf2,(byte)0x0C,0x01};
					CanApp.GetInstance().getCanService().getBaseDecorder().sendCmdToCan(data, data.length);
				}
			}
		});
	}

	@Override
	protected void initData(Bundle arguments) {

        if (CanApp.GetInstance().getCanService()!=null) {
            mCanbusData = (CanbusData_Mazda) CanApp.GetInstance().getCanService().getBaseDecorder().getCanbusData();
        }
	}

	@Override
	public void Refresh(int type, int canID) {
		
		if(type==CanbusData_Mazda.CanCDType){
			UpdateCDState();
			UpdatePlayTime();
			UpdateProgressBar();
			UpdateId3Info();
		}
		
	}
	
	public void UpdateCDState(){
		if(DEBUG)
			Log.d(TAG, "m_DiskEffect="+mCanbusData.m_DiskEffect +
					   "m_CDState="+mCanbusData.m_CDState +
					   "m_DiskState"+ mCanbusData.m_DiskState);
		
			if( mCanbusData.m_DiskEffect == 1 ){
				
				switch (mCanbusData.m_DiskState) {
					case 0x09:
						viewUsbError.setVisibility(View.VISIBLE);
						viewUsbNomal.setVisibility(View.GONE);
						textErrorInfo.setText("当前CD错误");
						break;
					case 0x00:
						viewUsbError.setVisibility(View.VISIBLE);
						viewUsbNomal.setVisibility(View.GONE);
						textErrorInfo.setText("无碟");
						break;
					case 0x01:
						viewUsbError.setVisibility(viewUsbError.GONE);
						viewUsbNomal.setVisibility(viewUsbNomal.VISIBLE);
						textCDState.setText("播放");
						break;
	
					case 0x02:
						viewUsbError.setVisibility(viewUsbError.GONE);
						viewUsbNomal.setVisibility(viewUsbNomal.VISIBLE);
						textCDState.setText("入碟");
						break;
	
					case 0x03:
						viewUsbError.setVisibility(viewUsbError.GONE);
						viewUsbNomal.setVisibility(viewUsbNomal.VISIBLE);
						textCDState.setText("正在读碟");
						break;
	
					case 0x04:
						viewUsbError.setVisibility(viewUsbError.GONE);
						viewUsbNomal.setVisibility(viewUsbNomal.VISIBLE);
						textCDState.setText("出碟");
						break;
					case 0x05:
						viewUsbError.setVisibility(viewUsbError.GONE);
						viewUsbNomal.setVisibility(viewUsbNomal.VISIBLE);
						textCDState.setText("暂停");
						break;
					case 0x06:
						viewUsbError.setVisibility(viewUsbError.GONE);
						viewUsbNomal.setVisibility(viewUsbNomal.VISIBLE);
						textCDState.setText("停止");
						break;
					case 0x07:
						viewUsbError.setVisibility(viewUsbError.GONE);
						viewUsbNomal.setVisibility(viewUsbNomal.VISIBLE);
						textCDState.setText("无效");
						break;
					case 0x08:
						viewUsbError.setVisibility(viewUsbError.GONE);
						viewUsbNomal.setVisibility(viewUsbNomal.VISIBLE);
						textCDState.setText("换曲");
						break;
				default:
					viewUsbError.setVisibility(viewUsbError.GONE);
					viewUsbNomal.setVisibility(viewUsbNomal.VISIBLE);
					break;
				}
			}

			//////////////////////////
		if(mCanbusData.m_RPTState == 0) {
			rbRptOff.setChecked(true);
		}else if(mCanbusData.m_RPTState == 1) {
            rbRptFold.setChecked(true);
		}else if(mCanbusData.m_RPTState == 2) {
            rbRptTrack.setChecked(true);
		}
		if(mCanbusData.m_RDMState == 0) {
            rbRdmOff.setChecked(true);
		}else if(mCanbusData.m_RDMState == 1) {
            rbRdmFold.setChecked(true);
		}else if(mCanbusData.m_RDMState == 2) {
            rbRdmDisc.setChecked(true);
		}
		if(mCanbusData.m_DVDUI == 1) {
			btnMenu.setText(R.string.video);
		}else {
			btnMenu.setText(R.string.menu);
		}

		if( mCanbusData.m_CDState == 0 ){
			viewUsbError.setVisibility(viewUsbError.VISIBLE);
			viewUsbNomal.setVisibility(viewUsbNomal.GONE);
			textErrorInfo.setText("当前无CD");
		}

		if(viewUsbError.getVisibility() == View.VISIBLE
				&& (!"当前CD错误".equals(textErrorInfo.getText()))
				&& (!"无碟".equals(textErrorInfo.getText()))) {
			btnCDON.setVisibility(View.VISIBLE);
			btnCDON.setText(R.string.open_cd);
		}else {
			btnCDON.setVisibility(View.GONE);
		}
	}
	
	public void UpdateId3Info(){
		if( textUsbSongName != null && textUsbSongAlbum != null && textUsbSongMusic != null ){
			textUsbSongName.setText(mCanbusData.m_strSong);
			textUsbSongAlbum.setText(mCanbusData.m_strDiscName);
			textUsbSongMusic.setText(mCanbusData.m_strArtis);
		}
		
	}
	
	public void UpdatePlayTime(){
		if( textCurrTime != null ){
			String strPlayTime = null;
			byte bData[] = new byte[8];
			byte nHour = (byte) (mCanbusData.m_nCurrTime / 3600);
			byte nMin = (byte) (( mCanbusData.m_nCurrTime % 3600 ) / 60);
			byte nSec = (byte) (( mCanbusData.m_nCurrTime % 3600 ) % 60 );
			bData[0] = (byte) (nHour/10 + '0');
			bData[1] = (byte) (nHour%10 + '0');
			bData[2] = ':';
			bData[3] = (byte) (nMin/10 + '0');
			bData[4] = (byte) (nMin%10 + '0');
			bData[5] = ':';
			bData[6] = (byte) (nSec/10 + '0');
			bData[7] = (byte) (nSec%10 + '0');
			try {
				strPlayTime = new String(bData,"GB2312");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
			textCurrTime.setText(strPlayTime);
		}
		if( textFile2CurrNum != null ){
			String strNum = null;
			byte nData[] = new byte[9];
			int x = mCanbusData.m_nCurrNum;
			//将当前文件夹改成总曲目
			//int y = mCanbusData.m_nCurrFile;
			int y = mCanbusData.m_nCountNum;
			nData[0] = (byte) (x/1000 + '0');
			nData[1] = (byte) ((x%1000)/100 + '0');
			nData[2] = (byte) (((x%1000)%100)/10 + '0');
			nData[3] = (byte) (((x%1000)%100)%10 + '0');
			nData[4] = '/';
			nData[5] = (byte) (y/1000 + '0');
			nData[6] = (byte) ((y%1000)/100 + '0');
			nData[7] = (byte) (((y%1000)%100)/10 + '0');
			nData[8] = (byte) (((y%1000)%100)%10 + '0');
			
			try {
				strNum = new String(nData,"GB2312");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
			
			textFile2CurrNum.setText(strNum);
		}
		
		if(textTolTime!=null){
			String strTolTime = null;
			byte bData[] = new byte[8];
			byte nHour = (byte) (mCanbusData.m_nCountTime / 3600);
			byte nMin = (byte) (( mCanbusData.m_nCountTime % 3600 ) / 60);
			byte nSec = (byte) (( mCanbusData.m_nCountTime % 3600 ) % 60 );
			bData[0] = (byte) (nHour/10 + '0');
			bData[1] = (byte) (nHour%10 + '0');
			bData[2] = ':';
			bData[3] = (byte) (nMin/10 + '0');
			bData[4] = (byte) (nMin%10 + '0');
			bData[5] = ':';
			bData[6] = (byte) (nSec/10 + '0');
			bData[7] = (byte) (nSec%10 + '0');
			try {
				strTolTime = new String(bData,"GB2312");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
			textTolTime.setText(strTolTime);
		}
		
		if(textCurrFloder!=null){
			textCurrFloder.setText(mCanbusData.m_nCurrFile+"");
		}
		
	}
	
	public void UpdateProgressBar(){
		if( ProgressBarUsb != null ){
			byte bProgressBar = 0;
			if( mCanbusData.m_nCountTime != 0 ){
				bProgressBar = (byte) ((mCanbusData.m_nCurrTime*100)/mCanbusData.m_nCountTime);
				ProgressBarUsb.setProgress(bProgressBar);
			}else{
				ProgressBarUsb.setProgress(0);
			}
			
		}
	}
}
