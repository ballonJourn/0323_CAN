package com.hcn.autocan.XBS.Mazda;

import java.io.UnsupportedEncodingException;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.hcn.autocan.R;
import com.hcn.base.BaseFragment;

public class XBS_MazdaCDFragment extends BaseFragment {

	private final boolean DEBUG = true;
	public static final String TAG = "MazdaCDFragment";

	private TextView textUsbSongName = null;
	private TextView textUsbSongAlbum = null;
	private TextView textUsbSongMusic = null;
	private ProgressBar ProgressBarUsb = null;
	private TextView textCurrTime = null;
	private TextView textFile2CurrNum = null;
	private Button btnUsbFR = null;
	private Button btnUsbFF = null;
	private Button btnUsbPlay = null;
	private Button btnUsbPause = null;
	private Button btnUsbFileUp = null;
	private Button btnUsbFileDown = null;

	private Button btnUsbRandom = null;
	private Button btnUsbCycle = null;
	private Button btnUsbCycle1 = null;

	private TextView textErrorInfo = null;
	private TextView textCurrFloder = null;
	private TextView textTolTime = null;
	private TextView textCDState = null;
	private View Layout = null;
	private View viewUsbNomal = null;
	private View viewUsbError = null;

	Mazda_CanbusData mCanbusData = null;

	@Override
	protected int setLayoutResouceId() {
		return R.layout.xbs_mazda_cd_layout;
	}

	@Override
	protected void initView() {

		textErrorInfo = findViewById(R.id.UsbErrorInfo);
		textUsbSongName = findViewById(R.id.UsbSongNameText);
		textUsbSongAlbum = findViewById(R.id.UsbSongAlbumText);
		textUsbSongMusic = findViewById(R.id.UsbSongMusicText);
		ProgressBarUsb = findViewById(R.id.UsbProgressBar);
		textCurrTime = findViewById(R.id.UsbCurrTime);
		textFile2CurrNum = findViewById(R.id.UsbFileNum);
		textCDState = findViewById(R.id.cdStateText);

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
		textCurrFloder = findViewById(R.id.UsbcurrFloder);
		textTolTime = findViewById(R.id.UsbTolTime);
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
				if (mActivity.getCanService() != null) {
					Log.d(TAG, "play");
					byte[] data = { (byte) 0x82, 0x01, 0x00 };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
			}
		});

		btnUsbPause.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					Log.d(TAG, "pause");
					byte[] data = { (byte) 0x82, 0x01, 0x01 };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
			}
		});

		btnUsbFR.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x0C };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
			}
		});
		btnUsbFR.setOnLongClickListener(new View.OnLongClickListener() {

			@Override
			public boolean onLongClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x0D };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
				return true;
			}
		});

		btnUsbFF.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x04 };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
			}
		});
		btnUsbFF.setOnLongClickListener(new View.OnLongClickListener() {

			@Override
			public boolean onLongClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x05 };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
				return true;
			}
		});

		btnUsbFileUp.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x03 };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
			}
		});

		btnUsbFileDown.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x02 };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
			}
		});

		btnUsbRandom.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x09 };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
			}
		});
		btnUsbRandom.setOnLongClickListener(new View.OnLongClickListener() {

			@Override
			public boolean onLongClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x0A };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
				return true;
			}
		});

		btnUsbCycle.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x08 };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
			}
		});
		btnUsbCycle.setOnLongClickListener(new View.OnLongClickListener() {

			@Override
			public boolean onLongClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x0B };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
				return true;
			}
		});

		btnUsbCycle1.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x06 };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
			}
		});

		btnUsbCycle1.setOnLongClickListener(new View.OnLongClickListener() {

			@Override
			public boolean onLongClick(View v) {
				// TODO Auto-generated method stub
				if (mActivity.getCanService() != null) {
					byte[] data = { (byte) 0x82, 0x01, 0x07 };
					mActivity.getCanService().getBaseDecorder()
							.sendCmdToCan(data, data.length);
				}
				return true;
			}
		});
	}

	@Override
	protected void initData(Bundle arguments) {

		if (mActivity.getCanService() != null) {
			mCanbusData = (Mazda_CanbusData) mActivity.getCanService()
					.getBaseDecorder().getCanbusData();
		}
	}

	@Override
	public void Refresh(int type, int canID) {

		if (type == Mazda_CanbusData.CanCDType) {
			UpdateCDState();
			UpdatePlayTime();
			UpdateProgressBar();
			UpdateId3Info();
		}

	}

	public void UpdateCDState() {
		if (DEBUG)
			Log.d(TAG, "m_DiskEffect=" + mCanbusData.m_DiskEffect
					+ "m_CDState=" + mCanbusData.m_CDState + "m_DiskState"
					+ mCanbusData.m_DiskState);

		switch (mCanbusData.m_DiskState) {
		case 0x01:
			viewUsbError.setVisibility(View.VISIBLE);
			viewUsbNomal.setVisibility(View.GONE);
			textErrorInfo.setText("当前CD错误");
			break;
		case 0x00:
			if (mCanbusData.m_DiskEffect == 1) {
				textErrorInfo.setText("有碟");
				viewUsbError.setVisibility(View.GONE);
				viewUsbNomal.setVisibility(View.VISIBLE);
				if (mCanbusData.m_PlayState == 0) {
					textCDState.setText("停止");
				} else if (mCanbusData.m_PlayState == 1) {
					textCDState.setText("暂停");
				} else if (mCanbusData.m_PlayState == 2) {
					textCDState.setText("播放");
				} else if (mCanbusData.m_PlayState == 3) {
					textCDState.setText("出碟");
				} else if (mCanbusData.m_PlayState == 4) {
					textCDState.setText("正在读碟");
				}
			} else {
				textErrorInfo.setText("无碟");
				viewUsbError.setVisibility(View.VISIBLE);
				viewUsbNomal.setVisibility(View.GONE);
			}
			break;
		default:
			viewUsbError.setVisibility(viewUsbError.GONE);
			viewUsbNomal.setVisibility(viewUsbNomal.VISIBLE);
			break;
		}
	}

	public void UpdateId3Info() {
		if (textUsbSongName != null && textUsbSongAlbum != null
				&& textUsbSongMusic != null) {
			textUsbSongName.setText(mCanbusData.m_strSong);
			textUsbSongAlbum.setText(mCanbusData.m_strDiscName);
			textUsbSongMusic.setText(mCanbusData.m_strArtis);
		}

	}

	public void UpdatePlayTime() {
		if (textCurrTime != null) {
			String strPlayTime = null;
			byte bData[] = new byte[8];
			byte nHour = (byte) (mCanbusData.m_nCurrTime / 3600);
			byte nMin = (byte) ((mCanbusData.m_nCurrTime % 3600) / 60);
			byte nSec = (byte) ((mCanbusData.m_nCurrTime % 3600) % 60);
			bData[0] = (byte) (nHour / 10 + '0');
			bData[1] = (byte) (nHour % 10 + '0');
			bData[2] = ':';
			bData[3] = (byte) (nMin / 10 + '0');
			bData[4] = (byte) (nMin % 10 + '0');
			bData[5] = ':';
			bData[6] = (byte) (nSec / 10 + '0');
			bData[7] = (byte) (nSec % 10 + '0');
			try {
				strPlayTime = new String(bData, "GB2312");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
			textCurrTime.setText(strPlayTime);
		}
		if (textFile2CurrNum != null) {
			String strNum = null;
			byte nData[] = new byte[9];
			int x = mCanbusData.m_nCurrNum;
			// 将当前文件夹改成总曲目
			// int y = mCanbusData.m_nCurrFile;
			int y = mCanbusData.m_nCountNum;
			nData[0] = (byte) (x / 1000 + '0');
			nData[1] = (byte) ((x % 1000) / 100 + '0');
			nData[2] = (byte) (((x % 1000) % 100) / 10 + '0');
			nData[3] = (byte) (((x % 1000) % 100) % 10 + '0');
			nData[4] = '/';
			nData[5] = (byte) (y / 1000 + '0');
			nData[6] = (byte) ((y % 1000) / 100 + '0');
			nData[7] = (byte) (((y % 1000) % 100) / 10 + '0');
			nData[8] = (byte) (((y % 1000) % 100) % 10 + '0');

			try {
				strNum = new String(nData, "GB2312");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}

			textFile2CurrNum.setText(strNum);
		}

		if (textTolTime != null) {
			String strTolTime = null;
			byte bData[] = new byte[8];
			byte nHour = (byte) (mCanbusData.m_nCountTime / 3600);
			byte nMin = (byte) ((mCanbusData.m_nCountTime % 3600) / 60);
			byte nSec = (byte) ((mCanbusData.m_nCountTime % 3600) % 60);
			bData[0] = (byte) (nHour / 10 + '0');
			bData[1] = (byte) (nHour % 10 + '0');
			bData[2] = ':';
			bData[3] = (byte) (nMin / 10 + '0');
			bData[4] = (byte) (nMin % 10 + '0');
			bData[5] = ':';
			bData[6] = (byte) (nSec / 10 + '0');
			bData[7] = (byte) (nSec % 10 + '0');
			try {
				strTolTime = new String(bData, "GB2312");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
			textTolTime.setText(strTolTime);
		}

		if (textCurrFloder != null) {
			textCurrFloder.setText(mCanbusData.m_nCurrFile + "");
		}

	}

	public void UpdateProgressBar() {
		if (ProgressBarUsb != null) {
			byte bProgressBar = 0;
			if (mCanbusData.m_nCountTime != 0) {
				bProgressBar = (byte) ((mCanbusData.m_nCurrTime * 100) / mCanbusData.m_nCountTime);
				ProgressBarUsb.setProgress(bProgressBar);
			} else {
				ProgressBarUsb.setProgress(0);
			}

		}
	}
}
