package com.hcn.autocan.raise.jeep;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static android.carsource.McuConstant.*;

import com.hcn.autocan.View.CanDoorWindow;
import com.hcn.autocan.View.CanRadarVedioWindow;
import com.hcn.autocan.View.FrontRadarWindow;
import com.hcn.autocan.View.CanRadarVedioWindow.RadarOnClick;
import com.hcn.autocan.activity.CanActivity;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.air.CanAirWindowDisp;
import com.hcn.autocan.hiworld.gm.air.IAir;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.IMenuItem;
import com.hcn.autocan.hiworld.gm.setting.ISettingItem;
import com.hcn.autocan.hiworld.gm.setting.MenuItem;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.setting.SettingItem;
import com.hcn.autocan.hiworld.jeep.JeepCDFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoItem;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.ui.carinfo.ICarInfoItem;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.eq.UIEQDataInfo;
import com.hcn.autocan.ui.eq.UIEQDataInfo.OnClickInterface;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.ConvertHelper;
import com.hcn.util.GuideInfoExtraKey;
import com.hcn.util.SharedPreferencesUtil;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.sourceservice.ExtAudioMuxer;
import android.text.format.Time;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.hcn.common.*;
/**
 * 睿志诚吉普协议
 *
 * @author lhr
 * 2018-09-30
 */
public class Decoder_Raise_JEEP extends CanDataBaseDecorder {
    private String TAG = MyContants.TAG + "raise jeep-->";
    protected CanAirWindowDisp mAirView = null;
    private IAir air_obj;
    private FrontRadarWindow mFrontRadarView = null;
    ArrayList<IMenuItem> allMenu = new ArrayList<IMenuItem>();
    private RadarOnClick mRadarOnClick = null;
    private IAir air_obj_rear;
    protected CanAirWindowDisp mAirView_rear = null;
    private CanData_Raise_JEEP mCanbusData;

	int [] AIR_INVISIBLE_ID= { 
				R.id.air_set_info,
				R.id.air_set_filter,
				R.id.air_set_ion,
				R.id.air_set_dual,
		};
	int [] VISIBLE_ID= {   
				R.id.air_set_sync,
				R.id.air_set_back_heat,
				R.id.air_set_rear,
				R.id.air_set_wind_pall_down,
				R.id.air_set_wind_up_down,
				R.id.air_set_ac_max,  
				R.id.air_set_steer,
				R.id.air_set_left_chair_wind,
				R.id.air_set_right_chair_wind,
//				R.id.air_set_rear_lock,   //此功能属于后排空调
				R.id.air_set_wind_down_rear,
				R.id.air_set_air_lock_rear,
				R.id.air_set_auto_rear,
			    R.id.air_set_sync_rear,
				R.id.air_set_wind_up,
			    R.id.air_set_max_front,
			    R.id.air_set_steer_rear,
				R.id.air_set_wind_mode
	};  
		int[] VISIBLE_ID_NoRear = {
			R.id.air_set_back_heat, 
			R.id.air_set_wind_pall_down, 
			R.id.air_set_wind_up_down,
			R.id.air_set_ac_max, 
			R.id.air_set_steer,
			R.id.air_set_left_chair_wind, 
			R.id.air_set_right_chair_wind,
			R.id.air_set_rear_lock,
			R.id.air_set_sync,
			R.id.air_set_max_front,
				R.id.air_set_wind_mode
		};

	int [] INVISIBLE_ID_REAR= {
				R.id.air_set_back_heat_rear,
				R.id.air_set_fornt_heat_rear,
			    R.id.air_set_wind_up_down_rear,
				R.id.air_set_wind_up_rear,
				R.id.air_set_cycle_btn_rear, 
				R.id.air_set_left_heat_rear,
				R.id.air_set_right_heat_rear, 
				R.id.air_set_ac_rear,
				R.id.air_set_dual_rear
	};


	int[][] Menu_SET_EQ_AIR  = {
			 	{ R.drawable.can_setting, R.string. main_canset},  
				{ R.drawable.can_eq, R.string. main_caneq},   
				{ R.drawable.can_air, R.string. main_carAir },
			{ R.drawable.can_info, R.string.main_carinfo },
				};

	int[][] Menu_SET_AIR  = {
			{ R.drawable.can_setting, R.string. main_canset},
			{ R.drawable.can_air, R.string. main_carAir },
	};

	int[][] Menu_SET_CD_EQ_AIR = {
				{ R.drawable.can_setting, R.string. main_canset},  
				{ R.drawable.can_eq, R.string. main_caneq},   
				{ R.drawable.can_air, R.string. main_carAir },    
				{ R.drawable.can_cd, R.string.main_carcd },   
				};  

    int[][] Menu_SET = {
            { R.drawable.can_setting, R.string. main_canset},
    };

	@Override
    public int[][] getMainMenuItemData() {
        if(AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1_L==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee_L==CanApp.getCanBusType()
			|| isCompatible()){
        	//①15-18款自由光;⑤14-17款大切诺基
            return Menu_SET_CD_EQ_AIR;
        }else if(AutoCanBusType.eCBT_RAISE_Jeep_Compass1==CanApp.getCanBusType()
			||AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander_L==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1_L==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_Challenger==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_Challenger_L==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2_L==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_Ram==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_Ram_L==CanApp.getCanBusType()
			|| AutoCanBusType.eCBT_RAISE_Jeep_Ram_M==CanApp.getCanBusType()
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_21_Wrangler
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Dodge_14Jcuv
		){
        	//③16-20款指南者;④18-20款大指挥官;⑥18-20款牧马人;⑦挑战者(进口);⑧19-20款自由光
			return Menu_SET_EQ_AIR;
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FAIT_12_14Freemont
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FAIT_12_14Freemont_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_HW_FAIT_12_14Freemont_M
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER_L
				){
			return Menu_SET_AIR;
        }else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_20_GrandCommander
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_20_GrandCommander_L){
	        return Menu_SET;
        } else {
        	return null;
		}
	}
		
	private UIEQDataInfo mEqDataInfo = null;
	private int lastMode=0;   //默认FM

    SharedPreferencesUtil mSharedPreferencesUtil = null;

    public Decoder_Raise_JEEP(Context mContext) {
        super(mContext);

        air_obj = new AIR();
        air_obj_rear = new AIR();

        air_obj.setInvisibleID(AIR_INVISIBLE_ID);
 	    if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander_L
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander_L
        || CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO_L){
 	    	//④18-20款大指挥官,带后座空调
 	    	air_obj.setVisibleID(VISIBLE_ID);
 	    }else{
 	    	//其他不带后座空调
 	    	air_obj.setVisibleID(VISIBLE_ID_NoRear);
 	    }
        air_obj.setInvisibleID_REAR(INVISIBLE_ID_REAR);
        mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        mRadarVedioView = new CanRadarVedioWindow(R.layout.radarview_layout, this);
        mRadarVedioView.SetRadarDisplay(0, true);
        mFrontRadarView = new FrontRadarWindow(R.layout.front_radar_layout);
        mDoorView = new CanDoorWindow(R.layout.door_layout);

        if (mCanbusData == null) {
            mCanbusData = new CanData_Raise_JEEP();
        }

        mSharedPreferencesUtil = new SharedPreferencesUtil(mServiceContext);
        initSetting();
		mRadarVedioView.setRadarOnTouch(new CanRadarVedioWindow.RadarOnTouch() {
			@Override
			public void OnTouch(View v, MotionEvent event) {
				if(event.getAction()==MotionEvent.ACTION_DOWN){

					int mX = (char) (event.getX() / Util.getResolutionX() * 1080);
					int mY = (char) (event.getY() / Util.getResolutionY() * 800);
					byte[] data = new byte[9];
					data[0]= (byte) 0xC6;
					data[1]=0x07;
					data[2]=0x02;
					data[3] = (byte) (mX / 256);
					data[4] = (byte) (mX % 256);
					data[5] = (byte) (mY / 256);
					data[6] = (byte) (mY % 256);
					sendCmdToCan(data, data.length);
				}
			}
		});

		if (mEqDataInfo == null) {
			mEqDataInfo = new UIEQDataInfo();
			mEqDataInfo.m_bMaxCurrVol = 38;
			mEqDataInfo.m_bMaxBalance = 19;//-9~+9
			mEqDataInfo.m_bMaxTre = 18;
			mEqDataInfo.m_bMaxBass = 18;
			mEqDataInfo.m_bMaxMid = 18;
			mEqDataInfo.m_bMaxBoom = 18;

			mEqDataInfo.m_bMinTre = 1;
			mEqDataInfo.m_bMinBass = 1;
			mEqDataInfo.m_bMinMid = 1;
			mEqDataInfo.m_bMinBalance = 0;
			mEqDataInfo.m_bHaveMute = true;
			if (Util.isPort() && ((AutoCanBusType.eCBT_RAISE_Jeep_Renegade == CanApp.getCanBusType())
			|| AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L == CanApp.getCanBusType()
			|| (AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee == CanApp.getCanBusType())
			|| (AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee_L == CanApp.getCanBusType()))) {
				mEqDataInfo.m_bHaveReset = false; // 竖屏重置音效，无
			} else {
				mEqDataInfo.m_bHaveReset = true;
			}
            mEqDataInfo.m_bHaveBoom = false;
            mEqDataInfo.m_bHaveSpeedOfLinkage = true;
            mEqDataInfo.m_bHaveSurroundSound = true;
            mEqDataInfo.m_bHaveOnOffTemp = true;

            mEqDataInfo.title_sourround = getStr(R.string.bnr_jp_hr_eq);
            mEqDataInfo.title_onOffTemp = getStr(R.string.bnr_jp_hr_eq_on_off);
            mEqDataInfo.setOnClickInterface(new EqPageOnClick());
        }
    }

    @Override
    public void RequestData() {
        sendStringCmd("900430000000");
        sendStringCmd("900424000000");
        sendStringCmd("900440000000");
        sendStringCmd("9004FF000000");
    }

    @Override
    public CanBaseData getCanbusData() {
        // TODO Auto-generated method stub
        if (mCanbusData == null) {
            mCanbusData = new CanData_Raise_JEEP();
        }
        return mCanbusData;
    }

    private byte[] carinfoArr = null;
    private byte[] pannelArr = null;
    private byte[] airArr = null;
    private byte[] air_rear_arr = null;
    private byte[] rightVArr = null;
    private byte[] eqArr = null;

    @Override
    public boolean ParseData(byte[] pData, int size) {
        // TODO Auto-generated method stub
        switch (pData[0]) {
            case 0x01:
                if (!Util.checkDiff(pData, carinfoArr, pData[1], 2)) {
                    return false;
                }
                ReadCarInfo(pData, size);
                carinfoArr = pData;
                break;
			case 0x02:
				//小灯信息
				break;
            case 0x04:
                if (!Util.checkDiff(pData, pannelArr, pData[1], 2)) {
                    return false;
                }
                pannelArr = pData;
                release_type = 2;
                if ((pData[3] & 0xff) == 1) {
                    panelClick(pData[2] & 0xFF);
                    press_type = 2;
                } else if ((pData[3] & 0xff) == 0) {
                    handleSWCRelease(mCurrentSWCKeyCode);
                }
                break;
            case 0x05:
                if (!Util.checkDiff(pData, airArr, pData[1], 2)) {
                    return false;
                }
                ReadAirInfo(pData, size);
                airArr = pData;
                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
                NotifyUI(mCanbusData, pData[1]);
                break;
            case 0x06:
            	if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Dodge_14Jcuv
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander
	            || isCompatible()) {
            		//④18-20款大指挥官
					ReadAirInfo_Rear(pData, size);
					mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
					NotifyUI(mCanbusData, pData[1]);
				}
                break;
			case 0x07://设置项
				ReadSettingInfo(pData, size);
				break;
			case 0x09:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2_L) {
					 readAngleInfo(pData[2], pData[3]);
				}else {
					readAngleInfo2(pData , size);
				}
				break;
			case 0x0A:
				ReadDoorInfo(pData, size);
				break;
			case 0x0B:
				//指南针信息
				break;
			case 0x10:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1_L
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee
				|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee_L
				|| isCompatible()) {
					//①15-18款自由光;⑤14-17款大切诺基
					mCanbusData.setRefreshType(CanBaseData.CanRefreshMainIcon);
					NotifyUI(mCanbusData, pData[1]);
					int Mode = mCurMode;
					if (Mode != AppMode.FRONT_AUX) {
						setLastMode(Mode);
					}
					SaveFrontAvinType();
					ReadCDInfo(pData, size);
				}
				break;
			case 0x11:
				if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1_L
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee_L
					|| isCompatible()) {
					//①15-18款自由光;⑤14-17款大切诺基
					ReadCDStr(pData, size);
				}
				break;
            case 0x15:
                if(AutoCanBusType.eCBT_RAISE_Jeep_Compass1 == CanApp.getCanBusType()
					|| AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L == CanApp.getCanBusType()
	                || AutoCanBusType.eCBT_RAISE_Jeep_Compass2 == CanApp.getCanBusType()
					|| AutoCanBusType.eCBT_RAISE_Jeep_Compass2_L == CanApp.getCanBusType()
                    || AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_L == CanApp.getCanBusType()
                    || AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_H == CanApp.getCanBusType()
                    || AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander == CanApp.getCanBusType()
					|| AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander_L == CanApp.getCanBusType()
                    || AutoCanBusType.eCBT_RAISE_Jeep_Renegade == CanApp.getCanBusType()
					|| AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L == CanApp.getCanBusType()) {
	                int outdoorData = Util.get1byteToShort(pData[2]);
					if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander
					|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander_L) {
						outdoorData = -85 + outdoorData;
					}else {
						outdoorData = -40 + outdoorData;
					}
	                if(item_jp_temp != null && item_jp_temp.getItemIndex() == 1) {
		                float show = outdoorData*1.8f +32.0f;
		                mCanbusData.outdoortemp = String.format("%.1f",show) + mServiceContext.getString(R.string.Fahrenheit);
	                }else{
		                mCanbusData.outdoortemp = String.format("%d", outdoorData)
				                + mServiceContext.getString(R.string.Centigrade);
	                }
	                mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
	                NotifyUI(mCanbusData, pData[1]);
                }else {
					int outdoorData = Util.get1byteToShort(pData[2]);
					outdoorData = -40 + outdoorData;
					if(item_jp_temp != null && item_jp_temp.getItemIndex() == 1) {
						float show = outdoorData*1.8f +32.0f;
						mCanbusData.outdoortemp = String.format("%.1f",show) + mServiceContext.getString(R.string.Fahrenheit);
					}else{
						mCanbusData.outdoortemp = String.format("%d", outdoorData)
								+ mServiceContext.getString(R.string.Centigrade);
					}
					mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
					NotifyUI(mCanbusData, pData[1]);
				}
                break;
			case 0x19://车辆面板控制,属于设置项
				readCarControlSetting(pData, size);
				break;
            case 0x22:
            case 0x23:
                ReadRadarInfo(pData, size);
                break;
            case 0x30:
                updateVersionInfo(mCanbusData,pData, size);
                break;
            case 0x31:
                if (!Util.checkDiff(pData, eqArr, pData[1], 2)) {
                    return false;
                }
                ReadEqInfo(pData, size);
                eqArr = pData;
				break;
			case 0x32://性能控制系统,属于设置项
				readPCSystem(pData, size);
				break;
			case 0x60://车窗信息
				readWindowInfo(pData,size);
			case 0x61:
				readAux(pData);
				break;
			case 0x50:
				readTripInfo(pData,size);
				break;
			case 0x7D:
				readAHDInfo(pData);
				readPenalInfo(pData);
			}


        return false;
    }

    private void readPenalInfo(byte[] pData){
		if (pData[2]==0x80){
			release_type=1;
			if (pData[4]==0x01){
				press_type=1;
				readKeyInfo(pData[3]& 0xFF);
			}else if (pData[4]==0x00){
				handleSWCRelease(mCurrentSWCKeyCode);
			}
		}
	}
	private void readKeyInfo(int keycode){
		switch (keycode){
			case 0x01:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_POWER;
				break;
			case 0x02:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_HOME;
				break;
			case 0x03:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_BAND;
				break;
			case 0x04:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MODE;
				break;
			case 0x05:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_NAV;
				break;
			case 0x06://开关屏
				break;
			case 0x07:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_SEEK_UP;
				break;
			case 0x08:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_SEEK_DOWN;
				break;
			case 0x09:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_VOL_ADD;
				break;
			case 0x0A:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_VOL_DEC;
				break;
			case 0x0B:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
				break;
			case 0x0C:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MUTE;
				break;
			case 0x0D:
				if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE
						|| BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
				} else {
					mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
				}
				break;
			case 0x0E:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_AUX;
				break;
			case 0x0F:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_CALL_ON;
				break;
			case 0x10:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_CALL_OFF;
				break;
			case 0x11:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
				break;
			case 0x12:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_AUDIO;
				break;
			case 0x13:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_RETURN;
				break;
			case 0x14:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MENU;
				break;
			case 0x15:
				Util.goToFragment(mServiceContext,Fragment_AirSetMondeo.class.getName());
				break;
			case 0x16://link
				Util.JumpToApp(mServiceContext,"net.easyconn","net.easyconn.ui.StandMainActivity"); //跳转到亿连
				break;
			case 0x17:
				Util.goToFragment(mServiceContext,HW_SettingFragmet.class.getName());
				break;
			case 0x18:
				handle360Video(true);
				break;
			case 0x19:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_UICC_SETTINGS;
				break;
			case 0xFF:
				mCurrentSWCKeyCode=OpandoraKeyIndex.KEY_MENU;
				break;
		}
	}


	private void readAHDInfo(byte[] pData) {
		if (Util.getData(pData[2],0,7) == 0xf1) {
			if (Util.getData(pData[3],0,7) == 0 && Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).equals("com.auto.hcamera.VideoInActivity")){
				PerformSWCKey(K_BACK);
			} else if (Util.getData(pData[3],0,7) == 1 && !Util.getTopActivityName(CanApp.GetInstance().getApplicationContext()).equals("com.auto.hcamera.VideoInActivity")) {
				PerformSWCKey(OpandoraKeyIndex.KEY_UICC_AUX);
			}
		}else if (Util.getData(pData[2],0,7) == 0xf0){
			item_0xC603.setItemIndex(Util.getData(pData[4],0,7));
			if (Util.getData(pData[5],0,7) == 1) {
				item_0xC605.setItemIndex(0);
			} else if (Util.getData(pData[5],0,7) == 2) {
				item_0xC605.setItemIndex(1);
			}
			if (Util.getData(pData[6],0,7) == 6) {
				item_0xC606.setItemIndex(0);
			} else if (Util.getData(pData[6],0,7) == 7) {
				item_0xC606.setItemIndex(1);
			}
			if (Util.getData(pData[7],7) == 1) {
				item_0xC607.setShowValue("-"+(256-(pData[7]&0xff)));
			}else {
				item_0xC607.setShowValue("+"+(pData[7]&0xff));
			}
			mSharedPreferencesUtil.put("raise_honda_ahd_horizontal", item_0xC607.getShowValue());
			if (Util.getData(pData[8],7) == 1) {
				item_0xC608.setShowValue("-"+(256-(pData[8]&0xff)));
			}else {
				item_0xC608.setShowValue("+"+(pData[8]&0xff));
			}
			mSharedPreferencesUtil.put("raise_honda_ahd_vertical", item_0xC608.getShowValue());
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, pData[0]);

		}
	}

	ArrayList<ICarInfoItem> myCarInfoList =null;
	public ArrayList<ICarInfoItem> getCarInfoList()
	{
		return myCarInfoList;
	}
	String oli_unit=null;
	String speed_unit=null;
	String distatnce_unit=null;

	public void setCurrentUnit(){//随单位改变
		oli_unit=null;
		speed_unit=null;
		distatnce_unit=null;
		if (item_jp_oil.getItemIndex()==1){
			oli_unit=getStr(R.string.mpgUK);
		}else if (item_jp_oil.getItemIndex()==2){
			oli_unit=getStr(R.string.L100km);
		}else if (item_jp_oil.getItemIndex()==3){
			oli_unit=getStr(R.string.kmL);
		}else {
			oli_unit=getStr(R.string.mpgUS);
		}
		if (item_jp_speed_unit.getItemIndex()==0){
			speed_unit=getStr(R.string.mph);
		}else if (item_jp_speed_unit.getItemIndex()==1){
			speed_unit=getStr(R.string.bnr_jp_unit_kmh);
		}else {
			speed_unit=getStr(R.string.mph);
		}
		if (item_jp_trip.getItemIndex()==0){
			distatnce_unit=getStr(R.string.bnr_jp_unit_mi);
		}else if (item_jp_trip.getItemIndex()==1){
			distatnce_unit=getStr(R.string.bnr_jp_unit_km);
		}else {
			distatnce_unit=getStr(R.string.bnr_jp_unit_mi);
		}
	}
	ICarInfoItem item_tripA_Avg_Fuel_Consumption=new CarInfoItem();
	ICarInfoItem item_tripB_Avg_Fuel_Consumption=new CarInfoItem();
	ICarInfoItem item_tripA_Avg_Speed=new CarInfoItem();
	ICarInfoItem item_tripA_Travel_Distance=new CarInfoItem();
	ICarInfoItem item_tripB_Avg_Speed=new CarInfoItem();
	ICarInfoItem item_tripB_Travel_Distance=new CarInfoItem();
	ICarInfoItem item_tripA_Travel_Time=new CarInfoItem();
	ICarInfoItem item_tripB_Travel_Time=new CarInfoItem();
	ICarInfoItem item_instant_info_range=new CarInfoItem();
	ICarInfoItem item_current_fual_Consumption=new CarInfoItem();

    private void readTripInfo(byte[] pData,int size){
		setCurrentUnit();
    	if (myCarInfoList==null){
			myCarInfoList=new ArrayList<>();
		}
    	if (pData[2]==0x00){
			item_instant_info_range.setTitle(getStr(R.string.str_instant_info_range));
			item_instant_info_range.setValue(pData[3]*256+pData[4]+"");
			item_current_fual_Consumption.setTitle(getStr(R.string.str_current_fuel_consumption));
			item_current_fual_Consumption.setValue((pData[5]*256+pData[6])/10+oli_unit);
			addCarInfo(item_instant_info_range);
			addCarInfo(item_current_fual_Consumption);
		}else if (pData[2]==0x01){
			item_tripA_Avg_Fuel_Consumption.setTitle(getStr(R.string.str_trip_a_avg_fuel));
			if ((pData[3]*256+pData[4])/10!=0xFFFF){
				item_tripA_Avg_Fuel_Consumption.setValue((pData[3]*256+pData[4])/10+oli_unit);
				oli_unit=null;
			}else {
				item_tripA_Avg_Fuel_Consumption.setValue("--");
			}
			item_tripA_Avg_Speed.setTitle(getStr(R.string.str_trip_a_avg_speed));
			if (pData[5]==0xFF){
				item_tripA_Avg_Speed.setValue("--");
			}else {
				item_tripA_Avg_Speed.setValue(pData[5]+speed_unit);
			}
			item_tripA_Travel_Distance.setTitle(getStr(R.string.str_trip_a_travel_distance));
			if ((pData[6]*256*256 + pData[7]*256+ pData[8])/10==0xFFFFFF){
				item_tripA_Travel_Distance.setValue("--");
			}else {
				item_tripA_Travel_Distance.setValue((pData[6]*256*256 + pData[7]*256+ pData[8])/10+distatnce_unit);
			}
			item_tripA_Travel_Time.setTitle(getStr(R.string.str_trip_a_travel_time));
			if ((pData[11]*256+pData[10]+pData[9])==0xFF){
				item_tripA_Travel_Time.setValue("--");
			}else {
				item_tripA_Travel_Time.setValue((pData[11]*256+pData[9])+getStr(R.string.str_H_time)+pData[10]+getStr(R.string.str_M_time));
			}
			addCarInfo(item_tripA_Avg_Fuel_Consumption);
			addCarInfo(item_tripA_Avg_Speed);
			addCarInfo(item_tripA_Travel_Distance);
			addCarInfo(item_tripA_Travel_Time);
		}else if (pData[2]==0x02){
			item_tripB_Avg_Fuel_Consumption.setTitle(getStr(R.string.str_trip_b_avg_fuel));
			if ((pData[3]*256+pData[4])/10!=0xFFFF){
				item_tripB_Avg_Fuel_Consumption.setValue((pData[3]*256+pData[4])/10+oli_unit);
				oli_unit=null;
			}else {
				item_tripB_Avg_Fuel_Consumption.setValue("--");
			}
			item_tripB_Avg_Speed.setTitle(getStr(R.string.str_trip_b_avg_speed));
			if (pData[5]==0xFF){
				item_tripB_Avg_Speed.setValue("--");
			}else {
				item_tripB_Avg_Speed.setValue(pData[5]+speed_unit);
			}
			item_tripB_Travel_Distance.setTitle(getStr(R.string.str_trip_b_travel_distance));
			if ((pData[6]*256*256 + pData[7]*256+ pData[8])/10==0xFFFFFF){
				item_tripB_Travel_Distance.setValue("--");
			}else {
				item_tripB_Travel_Distance.setValue((pData[6]*256*256 + pData[7]*256+ pData[8])/10+distatnce_unit);
			}

			item_tripB_Travel_Time.setTitle(getStr(R.string.str_trip_b_travel_time));
			if ((pData[11]*256+pData[10])==0xFF){
				item_tripB_Travel_Time.setValue("--");
			}else {
				item_tripB_Travel_Time.setValue((pData[11]*256+pData[9])+getStr(R.string.str_H_time)+pData[10]+getStr(R.string.str_M_time));
			}
			addCarInfo(item_tripB_Avg_Fuel_Consumption);
			addCarInfo(item_tripB_Avg_Speed);
			addCarInfo(item_tripB_Travel_Distance);
			addCarInfo(item_tripB_Travel_Time);
		}

		mCanbusData.setRefreshType(CanBaseData.CanCarInfo);
		NotifyUI(mCanbusData, pData[1]);

	}
	private void addCarInfo(ICarInfoItem iCarInfoItem){
    	if (myCarInfoList==null){
			myCarInfoList=new ArrayList<>();
		}
    	if(!myCarInfoList.contains(iCarInfoItem)) {
			myCarInfoList.add(iCarInfoItem);
		}

	}


	private void readWindowInfo(byte[] pData,int size){
		if (pData[1]==0x06){
			item_lf_car_window.setItemIndex(pData[2]);
			item_rf_car_window.setItemIndex(pData[3]);
			item_lb_car_window.setItemIndex(pData[4]);
			item_rb_car_window.setItemIndex(pData[5]);
			item_windows_mode.setItemIndex(pData[6]);
			item_rear_lock.setItemIndex(pData[7]);
		}
	}

	private void readAux(byte[] pData) {
		item_0xC4_powerSource.setItemIndex(Util.getData(pData[3],0));
		item_0xC3_powerSource.setItemIndex(Util.getData(pData[2],7));
		item_0xC2_powerSource.setItemIndex(Util.getData(pData[2],6));
		item_0xC1_powerSource.setItemIndex(Util.getData(pData[2],5));

		item_0xC4_type.setItemIndex(Util.getData(pData[2],3));
		item_0xC3_type.setItemIndex(Util.getData(pData[2],2));
		item_0xC2_type.setItemIndex(Util.getData(pData[2],1));
		item_0xC1_type.setItemIndex(Util.getData(pData[2],0));

		item_0xC4_status.setItemIndex(Util.getData(pData[3],5));
		item_0xC3_status.setItemIndex(Util.getData(pData[3],4));
		item_0xC2_status.setItemIndex(Util.getData(pData[3],3));
		item_0xC1_status.setItemIndex(Util.getData(pData[3],2));
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
    public void OnItemClickCanMenuFragment(CanActivity canActivity, int imageID) {
        super.OnItemClickCanMenuFragment(canActivity, imageID);
        if (canActivity == null){
            return;
        }
		if (imageID == R.drawable.can_setting) {
			canActivity.switchFragment(HW_SettingFragmet.class.getName());
		}
		if (imageID == R.drawable.can_air) {
			canActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
		}
		if (imageID == R.drawable.can_cd) {
			canActivity.switchFragment(CD_Raise_JeepFragment.class.getName());
		}
		if (imageID == R.drawable.can_eq) {
			canActivity.switchFragment(UIEQFragment.class.getName());
		}
		if (imageID == R.drawable.can_info) {
			canActivity.switchFragment(CarInfoUIFragment.class
					.getName());
		}
    }

    private void readPCSystem(byte[] pData, int size){
		itemLaunchControl.setItemIndex(pData[2]);
		itemActivateLC.setItemIndex(pData[3]);
		itemEngineTrans.setItemIndex(Util.getData(pData[4], 7));
		itemPaddle.setItemIndex(Util.getData(pData[4], 6));
		itemTraction.setItemIndex(Util.getData(pData[4], 5));
		itemSteering.setItemIndex(Util.getData(pData[4], 3,4));
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}
    /**
     * @param pData
     * @param size
     */
    String song_name = "";
    String song_album = "";
    String song_singer = "";

    private void ReadCDStr(byte[] pData, int size) {
        String song_msg = "";
        if (pData[2] == 1) {
            song_name = ReadStr4Charset(pData, 5, size, "UTF-16BE");
        } else if (pData[2] == 2) {
            song_album = ReadStr4Charset(pData, 5, size, "UTF-16BE");
        } else if (pData[2] == 3) {
            song_singer = ReadStr4Charset(pData, 5, size, "UTF-16BE");
        }

        song_msg = song_name + "   " + song_album + "  " + song_singer;
        Log.i(TAG, song_msg);
        mCanbusData.setSong_msg(song_msg);
        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, pData[1]);
    }

    /**
     * @param pData  总数据
     * @param offset 截取掉的偏移
     * @param size   数据总长度
     */
    private String ReadStr4Charset(byte[] pData, int offset, int size, String charset) {
        // TODO Auto-generated method stub
        byte[] data = new byte[size - offset];
        for (int i = 0; i < size - offset; i++) {
            data[i] = pData[i + offset];
        }
        String isoString = "";
        try {
            //isoString = new String(data,"ISO-8859-1");
            //	Log.i(TAG, "str is "+ConvertHelper.byte2HexString(data));
            isoString = new String(data, charset);
        } catch (UnsupportedEncodingException e) {
            //// TODO Auto-generated catch block
            e.printStackTrace();
        } 
        return isoString;
    }

	private void panelClick(int keyCode) {
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keyCode) {
		case 0x0A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_POWER;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x01:
		   mCurrentSWCKeyCode =  K_BACKLIGHT;
			break;
		case 0x02:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_RETURN;
			break;
		case 0x03:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x04:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x05:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x07:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x08:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
        case 0x09:
            mCurrentSWCKeyCode = K_BACKLIGHT;
            break;
        case 0x0B:
            mCurrentSWCKeyCode =OpandoraKeyIndex.KEY_NAV;
            break;
            default:
                break;
        }
    }

	private void ReadAirInfo_Rear(byte[] pData, int size) {
		air_obj_rear.setEcon(0);
		air_obj_rear.dual(0);
		air_obj_rear.maxFront(0);
		air_obj_rear.frontDisFog(0);
		air_obj_rear.rearDisFog(0);
		air_obj_rear.airPower(Util.getData(pData[2], 7, 7));
//		air_obj.AC(Util.getData(pData[2],6,6));
		air_obj_rear.autoMode(Util.getData(pData[2], 6, 6));
		air_obj_rear.Sync(Util.getData(pData[2], 5, 5));
		air_obj_rear.setHeatSteer(Util.getData(pData[2], 3, 3));
		air_obj_rear.windMode(DealWindModeRear(Util.getData(pData[3], 4, 7)));
		air_obj_rear.windLevelMax(8);
		air_obj_rear.windLevel(Util.getData(pData[3], 0, 3));
		air_obj_rear.LockRear(Util.getData(pData[2], 4, 4));
		if ((pData[4] & 0xFF) == 0x00) {
			air_obj_rear.setLeftTemp("LOW");
			air_obj_rear.setRightTemp("LOW");
		} else if ((pData[4] & 0xFF) == 0x7E) {
			air_obj_rear.setLeftTemp("HI");
			air_obj_rear.setRightTemp("HI");
		} else {
			float temp = 16 + (pData[4] - 16) * 0.5f;
			if(item_jp_temp != null && item_jp_temp.getItemIndex() == 1) {
				temp = temp*1.8f +32.0f;
				air_obj_rear.setLeftTemp(String.format("%.1f",temp) + "℉");
			}else {
				air_obj_rear.setLeftTemp(temp + "℃");
			}
			air_obj_rear.setRightTemp("Rear");
		}

		if ((air_obj_rear.getPowerFlag() == 1 ||air_obj_rear.getWind_level() > 0) && CanApp.air_show) {
			if (mAirView.getShow()) {
				mAirView.HideMsg();
			}
			mAirView_rear.mIsRearUpdate = true;
			mAirView_rear.Refresh();
		} else {
			if (mAirView_rear.getShow()) {
				mAirView_rear.HideMsg();
			}
		}
	}

    /**
     * @param pData
     * @param size
     */
    private void ReadCDInfo(byte[] pData, int size) {
        // TODO Auto-generated method stub
        mCanbusData.setCd_status(Util.getData(pData[2], 0, 3));
        boolean cycle = false;
        cycle = Util.getData(pData[2], 4, 7) == 2 ? true : false;
        mCanbusData.setCd_cycle(cycle);
        boolean ramdom = false;
        ramdom = Util.getData(pData[2], 4, 7) == 1 ? true : false;
        mCanbusData.setCd_ramdom(ramdom);

        mCanbusData.setCd_current_song(Util.get2byteToInt(pData[5], pData[6]));
        mCanbusData.setCd_total_song(Util.get2byteToInt(pData[3], pData[4]));

        int time_sec = Util.get2byteToInt(pData[7], pData[8]);
        int hour = time_sec / 3600;
        int min = (time_sec % 3600) / 60;
        int sec = time_sec % 60;
        mCanbusData.setCd_all_hour(hour);
        mCanbusData.setCd_all_min(min);
        mCanbusData.setCd_all_sec(sec);
        mCanbusData.setCd_cur_hour(Util.get1byteToShort(pData[9]));
        mCanbusData.setCd_cur_min(Util.get1byteToShort(pData[10]));
        mCanbusData.setCd_cur_sec(Util.get1byteToShort(pData[11]));

        mCanbusData.setRefreshType(CanBaseData.CanCDType);
        NotifyUI(mCanbusData, pData[1]);
    }

    public void changeMode() {
//		if (mICBMManager != null) {  //LBW
//				Log.i(TAG, "request ----");
//				int modeNow=interfaceM.getCurMode();
//				Log.i(TAG, " current mode="+modeNow);
//				Log.i(TAG, "request last mode="+getLastMode());
//			  mICBMManager.request(getLastMode());
//		}
    }

    public int getLastMode() {
        return lastMode;
    }

    public void setLastMode(int lastMode) {
        this.lastMode = lastMode;
    }

    private void SaveFrontAvinType() {
        //当前模式 不为FRONT_AUX 的时候才请求。如果已经是FRONT_AUX 则不请求 FRONT_AUX。避免多次请求
//		int modeNow=interfaceM.getCurMode();//LBW
//		if (mICBMManager != null&&modeNow!=AppMode.FRONT_AUX) {
//				mICBMManager.request(AppMode.FRONT_AUX);
//		}
    }


	private void ReadEqInfo(byte[] pData, int size) {
	    mEqDataInfo.m_bMute = (byte) (Util.getData(pData[2], 7, 7));
		mEqDataInfo.m_bCurrVol = (byte) (Util.getData(pData[2], 0, 6));
		//左右平衡UI更新0-18，实际协议值1-19
		mEqDataInfo.m_bBal = (byte) (pData[3] - 1);
		mEqDataInfo.m_bFad = (byte) (pData[4] - 1);

		mEqDataInfo.m_bTre = (byte) (pData[7]);
		mEqDataInfo.m_bMid = (byte) (pData[6]);
		mEqDataInfo.m_bBass = (byte) (pData[5]);
		mEqDataInfo.m_bBoom = (byte) (pData[8]);
		mEqDataInfo.m_bOnOffTemp = (byte) (Util.getData(pData[9], 6, 6));
		mEqDataInfo.m_bSpeedOfLinkage = (byte) Util.getData(pData[8], 1, 2);
		mEqDataInfo.m_bSurroundSound = (byte) Util.getData(pData[8], 0, 0);
		mEqDataInfo.m_bSpeedOfLinkageRid = getEQSting(mEqDataInfo.m_bSpeedOfLinkage);
		Log.i(TAG, "m_bBal " + mEqDataInfo.m_bBal);
		Log.i(TAG, "m_bFad " + mEqDataInfo.m_bFad);
		Log.i(TAG, "bass " + mEqDataInfo.m_bBass);
		Log.i(TAG, "m_bMid " + mEqDataInfo.m_bMid);
		Log.i(TAG, "m_bTre " + mEqDataInfo.m_bTre);
		Log.i(TAG, "m_bCurrVol " + mEqDataInfo.m_bCurrVol);
 
		mCanbusData.setRefreshType(CanBaseData.CanEQType);
		NotifyUI(mCanbusData, pData[1]);
	}

	private int getEQSting(byte index) {
		int Rid = R.string.space;
		switch (index) {
		case 0:
			Rid = R.string.close;
			break;
		case 1:
			Rid = R.string.bnr_nissan_level_1;
			break;
		case 2:
			Rid = R.string.bnr_nissan_level_2;
			break;
		case 3:
			Rid = R.string.bnr_nissan_level_3;
			break;
		case 4:
			Rid = R.string.bnr_nissan_level_4;
			break;
		case 5:
			Rid = R.string.bnr_nissan_level_5;
			break;
		default:
			break;
		}
		return Rid;
	}

	/**
	 * @param pData
	 * @param size
	 */
	private void ReadSettingInfo(byte[] pData, int size) {

		Log.i(TAG, "radar park " + Util.getData(pData[2], 6, 7));
		if (Util.getData(pData[2], 6, 7) == 1) {
			item_jp_radar_park.setItemIndex(1);
		} else if (Util.getData(pData[2], 6, 7) == 2){
			item_jp_radar_park.setItemIndex(2);
		}else {
			item_jp_radar_park.setItemIndex(0);
		}
		if (Util.getData(pData[2], 4, 5) >= 1 && Util.getData(pData[2], 4, 5) <= 3) {
			item_jp_front_parks_volumn.setItemIndex(Util.getData(pData[2], 4, 5) - 1);
		}
		if (Util.getData(pData[2], 2, 3) >= 1 && Util.getData(pData[2], 2, 3) <= 3) {
			item_jp_rear_parks_volumn.setItemIndex(Util.getData(pData[2], 2, 3) - 1);
		}

		item_jp_bk_lean_mirror.setItemIndex(Util.getData(pData[2], 1, 1));
		item_jp_park_v_park_dynamic_line.setItemIndex(Util.getData(pData[2], 0, 0));
		item_jp_wiper_rainfull.setItemIndex(Util.getData(pData[3], 7, 7));
		item_jp_lamp_boot_assist.setItemIndex(Util.getData(pData[3], 6, 6));
        item_traffic_sign.setItemIndex(Util.getData(pData[9],6,6));

		//盲点检测有效值是1~3，最后映射成0~2选项
		if(Util.getData(pData[3], 4, 5)>=1&&Util.getData(pData[3], 4, 5)<=3) {
		item_jp_blind_warn.setItemIndex(Util.getData(pData[3], 4, 5)-1);
		}

		item_jp_lane_management.setItemIndex(Util.getData(pData[3],2,3));
		item_jp_vibration_strength.setItemIndex(Util.getData(pData[3],0,1));

 
		//修改大灯关闭延迟问题
		item_jp_light_close_delay.setItemIndex(Util.getData(pData[4], 6, 7));
		item_jp_big_light_delay.setItemIndex(Util.getData(pData[4], 6, 7)); 
	 	item_jp_fast_lights.setItemIndex(Util.getData(pData[4],4,4));
		item_jp_boot_wiper_auto_light.setItemIndex(Util.getData(pData[4], 3, 3));
		item_jp_day_drive_light.setItemIndex(Util.getData(pData[4], 2, 2));
		item_jp_lock_light_twinkle.setItemIndex(Util.getData(pData[4], 1, 1));
		item_headlight_angle_adjustment.setItemIndex(Util.getData(pData[4], 5));

//		item_jp_auto_door_lock.setItemIndex(Util.getData(pData[5], 7, 7));
//		Log.d(TAG, "ReadSettingInfo item_jp_auto_door_lock=" + item_jp_auto_door_lock.getItemIndex());
		item_jp_sound_horn.setItemIndex(Util.getData(pData[5],5,5));
		item_jp_lev_car_auto_unlock.setItemIndex(Util.getData(pData[5], 6, 6));
		item_jp_sound_w_lock.setItemIndex(Util.getData(pData[5], 4, 4));
		item_jp_press_key_unlock.setItemIndex(Util.getData(pData[5], 3, 3));
		item_jp_no_keyin.setItemIndex(Util.getData(pData[5], 2, 2));
		item_jp_smart_key_priv.setItemIndex(Util.getData(pData[5], 1, 1));
		item_jp_engine_close_power_delay.setItemIndex(Util.getData(pData[6], 5, 6));
		item_jp_engine_off_door_close_delay.setItemIndex(Util.getData(pData[6], 1, 2));
		item_jp_chair_easy_out.setItemIndex(Util.getData(pData[6], 7, 7));
		item_jp_tpms_assist.setItemIndex(Util.getData(pData[11], 1, 1));
		item_jp_rear_mirror_fold.setItemIndex(Util.getData(pData[14], 0, 0));

		item_jp_on_off_auto_hang.setItemIndex(Util.getData(pData[7], 7, 7));
		item_jp_disp_hang_info.setItemIndex(Util.getData(pData[7], 6, 6));
		item_jp_tire_top_mode.setItemIndex(Util.getData(pData[7], 5, 5));
		item_jp_transport.setItemIndex(Util.getData(pData[7], 4, 4));
		item_jp_tire_correct_mode.setItemIndex(Util.getData(pData[7], 3, 3));
		if (Util.getData(pData[7], 1, 2) >= 0 && Util.getData(pData[7], 1, 2) <= 2) {
			item_jp_assist_turn.setItemIndex(Util.getData(pData[7], 1, 2));
		}
		item_jp_change_pick.setItemIndex(Util.getData(pData[7], 0, 0));
		item_jp_aero_mode.setItemIndex(Util.getData(pData[8], 6, 6));
		item_jp_rear_mirror.setItemIndex(Util.getData(pData[8], 7, 7));
		//0-1 其他设置-单位
		item_jp_unit.setItemIndex(Util.getData(pData[12], 0));
 

		item_Language.setItemIndex(Util.getData(pData[8], 5, 5));
	 
		itemSOS.setItemIndex(Util.getData(pData[12], 3));
		itemASSIST.setItemIndex(Util.getData(pData[13], 7));
		itemLanguageOversea.setItemIndex((pData[16]&0xFF)-1);

		item_jp_front_crash_warm.setItemIndex(Util.getData(pData[10], 5, 5));

		if (Util.getData(pData[8], 2, 3) >= 0 && Util.getData(pData[8], 2, 3) <= 2) {
			item_jp_front_crash_warm_2.setItemIndex(Util.getData(pData[8], 2, 3));
		}
		item_jp_park_v_park_static_line.setItemIndex(Util.getData(pData[9], 7, 7));
		item_jp_rear_radar_park.setItemIndex(Util.getData(pData[9], 6, 6));
//		item_jp_auto_brake.setItemIndex(Util.getData(pData[9], 5, 5));
		item_jp_auto_park_brake.setItemIndex(Util.getData(pData[9], 4, 4));
		if (Util.getData(pData[9], 0, 2) >= 0 && Util.getData(pData[9], 0, 2) <= 2) {
			item_jp_line_deepart_correct.setItemIndex(Util.getData(pData[9], 0, 2));
		}
		// ??前方碰撞警告？
		item_jp_traffic_sign.setItemIndex(Util.getData(pData[10],6,7));
		item_jp_boot_auto_swim_light.setItemIndex(Util.getData(pData[10], 4, 4));
		item_jp_auto_door_lock.setItemIndex(Util.getData(pData[10], 3, 3));
		item_jp_door_warn.setItemIndex(Util.getData(pData[10], 2, 2));
		item_jp_car_auto_chair_heat.setItemIndex(Util.getData(pData[10], 0, 1));

		item_jp_distance_warning.setItemIndex(Util.getData(pData[11], 7, 7));
		item_jp_near_light_on.setItemIndex(Util.getData(pData[11], 5, 6));
		item_jp_line_depart_warn.setItemIndex(Util.getData(pData[11], 3, 4));
		item_jp_radar_park_assist.setItemIndex(Util.getData(pData[11], 2, 2));

		item_jp_fuel_saving_panel.setItemIndex(Util.getData(pData[12],7));
		item_jp_unit_tpms.setItemIndex(Util.getData(pData[12], 5, 6));
		item_jp_temp.setItemIndex(Util.getData(pData[12], 4, 4));
		item_jp_welcome_light.setItemIndex(Util.getData(pData[12], 2, 2));
		item_jp_turn_light.setItemIndex(Util.getData(pData[12], 1, 1));
		item_jp_unlock_on_light.setItemIndex(Util.getData(pData[12], 0, 0));

		if (Util.getData(pData[13], 5, 6) >= 0 && Util.getData(pData[13], 5, 6) <= 2) {
			item_jp_sound_w_lock_2.setItemIndex(Util.getData(pData[13], 5, 6));
		}
		if (Util.getData(pData[13], 3, 4) == 1) {
			item_jp_front_light_sensor.setItemIndex(0);
		} else if (Util.getData(pData[13], 3, 4) == 2) {
			item_jp_front_light_sensor.setItemIndex(1);
		} else {
			item_jp_front_light_sensor.setItemIndex(2);
		}

		if (Util.getData(pData[13], 0, 2) >= 0 && Util.getData(pData[13], 0, 2) <= 6) {
			item_jp_inner_atmosphere.setItemIndex(Util.getData(pData[13], 0, 2));
		}

		item_jp_trip.setItemIndex(Util.getData(pData[14], 7, 7));
		item_jp_parkview_park_delay.setItemIndex(Util.getData(pData[14],4));
		item_jp_turn_assist_light.setItemIndex(Util.getData(pData[14], 3, 3));
		item_jp_remote_boot_sound.setItemIndex(Util.getData(pData[14], 2, 2));
		item_jp_speed_unit.setItemIndex(Util.getData(pData[14], 1, 1));
		item_jp_oil.setItemIndex(Util.getData(pData[14], 5, 6));

		item_jp_auto_park.setItemIndex(Util.getData(pData[15], 7, 7));
		item_jp_services_mode.setItemIndex(Util.getData(pData[15], 6, 6));
		if ((pData[16] & 0xFF) == 0x01) {
			item_Language.setItemIndex(0);
		} else if ((pData[16] & 0xFF) == 0x02) {
			item_Language.setItemIndex(1);
		} else if ((pData[16] & 0xFF) == 0x04) {
			item_Language.setItemIndex(2);
		} else if ((pData[16] & 0xFF) == 0x09) {
			item_Language.setItemIndex(3);
		} else if ((pData[16] & 0xFF) == 0x0C) {
			item_Language.setItemIndex(4);
		}

		if( (pData[1] & 0xff) >= 0x10){
			item_jp_speed_zone.setItemIndex(Util.getData(pData[17],6,7));
			item_jp_droswy_driver_alert.setItemIndex(Util.getData(pData[17],5));
		}

		item_jp_beep_ctrl.setItemIndex(Util.getData(pData[11], 0, 0));
		item_jp_warn_auto_brake.setItemIndex(Util.getData(pData[8], 4, 4));
		item_jp_move_turn_light.setItemIndex(Util.getData(pData[4], 0, 0));
		item_jp_remote_close_win.setItemIndex(Util.getData(pData[6], 4, 4));
		item_jp_auto_elec_rear_door.setItemIndex(Util.getData(pData[6], 3, 3));
		if (Util.getData(pData[8], 0, 1) >= 0 && Util.getData(pData[8], 0, 1) <= 2) {
			item_jp_crash_level.setItemIndex(Util.getData(pData[8], 0, 1));
		}
		item_jp_rear_parks_brake.setItemIndex(Util.getData(pData[11], 2, 2));

		item_0x3A.setItemIndex(Util.getData(pData[18],7));
		item_0x3B.setItemIndex(Util.get1byteToShort(pData[19]));
		item_0x3B.setShowValue(Util.get1byteToShort(pData[19])+"");
		item_0x3C.setItemIndex(Util.get1byteToShort(pData[20]));
		item_0x3C.setShowValue(Util.get1byteToShort(pData[20])+"");

		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}

	@Override
	public void goToOffset(int counter, int keyCode) {
		for (int i = 0; i < counter; i++) {
			PerformSWCKey(keyCode);
		}
	}

	// 车门数据有变化才刷新
	int old_door_data;
	private void ReadDoorInfo(byte[] pData, int size) {
		// mDoorView.mFront=Util.getData(pData[2],2,2);
		mDoorView.mRear = Util.getData(pData[3], 3, 3);
		mDoorView.mRearLeft = Util.getData(pData[3], 5, 5);
		mDoorView.mRearRight = Util.getData(pData[3], 4, 4);
		mDoorView.mFrontLeft = Util.getData(pData[3], 7, 7);
		mDoorView.mFrontRight = Util.getData(pData[3], 6, 6);

		int nIsHasOneOpen = mDoorView.mFront + mDoorView.mRear + mDoorView.mFrontLeft + mDoorView.mFrontRight
				+ mDoorView.mRearLeft + mDoorView.mRearRight;
		if (nIsHasOneOpen == 0) {
			mDoorView.HideMsg();
		} else {
			if (old_door_data != Util.getData(pData[3], 3, 7)){
				mDoorView.RefreshWithoutTimeout();
			}
		}
		old_door_data = Util.getData(pData[3], 3, 7);
	}

	private void ReadCarInfo(byte[] pData, int size) {
		// 方控
		release_type = 1;
		if ((pData[3] & 0xff) == 1) {
			press_type = 1;
			handleSWCPress(pData[2] & 0xFF);
		} else if ((pData[3] & 0xff) == 0) {
			handleSWCRelease(mCurrentSWCKeyCode);
		}
	}

	private void ReadRadarInfo(byte[] pData, int size) {
		if (pData[0] == 0x22) {
			mRadarVedioView.mRearLeft = getRadarLevel(pData[2], 5);
			mRadarVedioView.mRearMidLeft = getRadarLevel(pData[3], 5);
			mRadarVedioView.mRearMidRight = getRadarLevel(pData[4], 5);
			mRadarVedioView.mRearRight = getRadarLevel(pData[5], 5);
			mFrontRadarView.mRearLeft = getRadarLevel(pData[2], 5);
			mFrontRadarView.mRearMidLeft = getRadarLevel(pData[3], 5);
			mFrontRadarView.mRearMidRight = getRadarLevel(pData[4], 5);
			mFrontRadarView.mRearRight = getRadarLevel(pData[5], 5);
		}
		if (pData[0] == 0x23) {
			mRadarVedioView.mFrontLeft = getRadarLevel(pData[2], 5);
			mRadarVedioView.mFrontMidLeft = getRadarLevel(pData[3], 5);
			mRadarVedioView.mFrontMidRight = getRadarLevel(pData[4], 5);
			mRadarVedioView.mFrontRight = getRadarLevel(pData[5], 5);
			mFrontRadarView.mFrontLeft = getRadarLevel(pData[2], 5);
			mFrontRadarView.mFrontMidLeft = getRadarLevel(pData[3], 5);
			mFrontRadarView.mFrontMidRight = getRadarLevel(pData[4], 5);
			mFrontRadarView.mFrontRight = getRadarLevel(pData[5], 5);
		}
		if (mRadarVedioView.getShow()) {
			mRadarVedioView.RefreshUpdata();
		} else {
			if (mFrontRadarView.getShow()) {
				mFrontRadarView.RefreshUpdata();
			}
		}
	}

	// 1: 紅2 黃3 。藍2。
	// 2: 紅2 黃3 。藍1。
	// 3 :紅2 黃3 。
	// 4: 紅2 黃2 。
	// 5: 紅2 黃1 。
	// 6: 紅2
	// 7: 紅1
	// 8: 無

	private int getRadarLevel(int data, int level) {
		int radarData = 0;
		radarData = data & 0xff;
		int level_temp = 0;

		if (radarData == 0) {
			level_temp = 8;
		}
		switch (level) {
		case 4:
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2) {
				level_temp = 5;
			} else if (radarData == 3) {
				level_temp = 3;
			} else if (radarData == 4) {
				level_temp = 1;
			}

			break;
		case 5:
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2) {
				level_temp = 5;
			} else if (radarData == 3) {
				level_temp = 3;
			} else if (radarData == 4) {
				level_temp = 2;
			} else if (radarData == 5) {
				level_temp = 1;
			}
			break;
		case 6:
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2) {
				level_temp = 5;
			} else if (radarData == 3) {
				level_temp = 4;
			} else if (radarData == 4) {
				level_temp = 3;
			} else if (radarData == 5) {
				level_temp = 2;
			} else if (radarData == 6) {
				level_temp = 1;
			}
			break;
		case 3:
			if (radarData == 1) {
				level_temp = 7;
			} else if (radarData == 2) {
				level_temp = 4;
			} else if (radarData == 3) {
				level_temp = 1;
			}
			break;
		case 7:
			Log.i(TAG, "radar data" + radarData);
			if (radarData < 8) {
				level_temp = 8 - radarData;
			}
			Log.i(TAG, "level temp " + level_temp);
			break;
		}

		return level_temp;
	}


	/**
	 * @param pData
	 * @param size
	 */
	int old_outdoor_data = 0;
	int temp_unit = 0;
	float step = 0.5f;

	private void ReadAirInfo(byte[] pData, int size) {
		air_obj.airPower(Util.getData(pData[2], 7, 7));
		air_obj.AC(Util.getData(pData[2], 6, 6));
		if (Util.getData(pData[2], 5, 5) == 1) {
			air_obj.ACMax(2);
		} else {
			air_obj.ACMax(0);
		}

		air_obj.autoMode(Util.getData(pData[2], 4, 4));
		if (Util.getData(pData[2], 2, 3) == 0) {
			air_obj.cycleMode(2);
		} else if (Util.getData(pData[2], 2, 3) == 1) {
			air_obj.cycleMode(1);
		} else {
			air_obj.cycleMode(3);
		}

		air_obj.frontDisFog(Util.getData(pData[2], 0, 0));
		air_obj.rearDisFog(Util.getData(pData[2], 1, 1));

		if (Util.getData(pData[3], 6, 7) == 1) {
			air_obj.Sync(1);
		} else {
			air_obj.Sync(0);
		}

		air_obj.windLevelMax(7);
		if(air_obj.getAutoMode() == 1){
			air_obj.SmallAuto(1);
			air_obj.windLevel(0);
		}else {
			air_obj.SmallAuto(0);
			air_obj.windLevel(Util.getData(pData[3], 0, 3));
		}
		air_obj.maxFront(Util.getData(pData[3],5));

		air_obj.BigAuto(Util.getData(pData[4], 7, 7));
		air_obj.windMode(dealWindMode(Util.getData(pData[4], 4, 6)));

		air_obj.leftChairHeat(Util.getData(pData[7], 6, 7));
		air_obj.rightChairHeat(Util.getData(pData[7], 2, 3));
		air_obj.leftChairWind(Util.getData(pData[7], 4, 5));
		air_obj.rightChairWind(Util.getData(pData[7], 0, 1));
		air_obj.setHeatSteer(Util.getData(pData[8], 7, 7));
 

	//	temp_unit=Util.getData(pData[6], 0, 0); //0 摄氏度 1 华氏度
//		if(Util.getData(pData[7], 7, 7)==0) {
//			step=1.0f;
//		}else {
//			step=0.5f;
//		}
		int left_temp=Util.get1byteToShort(pData[5]);
		if(left_temp==0x00) {
			 air_obj.setLeftTemp( "LO");
		}else if(left_temp==0x7f) {
			air_obj.setLeftTemp( "HI");
		}else {
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Ram
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Ram_M
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Ram_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER_L
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Cherokee_L
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Cherokee_H
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Dodge_14Jcuv
			){
				//①15-18款自由光;⑤14-17款大切诺基;
				if(item_jp_temp != null && item_jp_temp.getItemIndex() == 1) {
					air_obj.setLeftTemp(String.format("%.1f",(left_temp*1.8f + 32.0f)) + "℉");
				}else {
					air_obj.setLeftTemp(left_temp + "℃");
				}
			} else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1_L
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Challenger
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Challenger_L
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Wrangler2
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Wrangler2_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Wrangler_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Wrangler_H
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_20_GrandCommander
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_20_GrandCommander_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Chrysler_21PACIFICA
			    ||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO_L) {
			 	//⑥18-20款牧马人;⑦挑战者(进口);18大切诺基没车型编号
				//⑨08-17款牧马人没有对应的，暂时跟18牧马人
				float temp=16+(left_temp-16)*0.5f;
				if(item_jp_temp != null && item_jp_temp.getItemIndex() == 1) {
					air_obj.setLeftTemp(String.format("%.1f",(temp*1.8f + 32.0f)) + "℉");
				}else {
					air_obj.setLeftTemp(temp + "℃");
				}
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Compass1
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Compass2
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Compass2_L
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Renegade
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander
				|| CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander_L
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2
				||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_L
				||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_H) {
			 	//③16-20款指南者;⑩10-15款指南者;②16-19款自由侠;④18-20款大指挥官;⑧19-20款自由光
			    float temp=15.5f+(left_temp)*0.5f;
				if(item_jp_temp != null && item_jp_temp.getItemIndex() == 1) {
					air_obj.setLeftTemp(String.format("%.1f",(temp*1.8f + 32.0f)) + "℉");
				}else {
					air_obj.setLeftTemp(temp + "℃");
				}
			}else{
				air_obj.setLeftTemp( "--");
			}
		}
	   
		int right_temp=Util.get1byteToShort(pData[6]);
		if(right_temp==0x00) {
			 air_obj.setRightTemp( "LO");
		}else if(right_temp==0x7f) {
			air_obj.setRightTemp( "HI");
		}else {
			if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Ram
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Ram_M
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Ram_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Cherokee_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER_L
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Cherokee_H){
				//①15-18款自由光;⑤14-17款大切诺基;
				if(item_jp_temp != null && item_jp_temp.getItemIndex() == 1) {
					air_obj.setRightTemp(String.format("%.1f",(right_temp*1.8f + 32.0f)) + "℉");
				}else {
					air_obj.setRightTemp(right_temp + "℃");
				}
			} else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Challenger
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Challenger_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Wrangler2
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Wrangler2_L
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Wrangler_L
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Wrangler_H
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_20_GrandCommander
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_20_GrandCommander_L
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander_L
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Chrysler_21PACIFICA
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO_L) {
				//⑥18-20款牧马人;⑦挑战者(进口);18大切诺基没车型编号
				//⑨08-17款牧马人没有对应的，暂时跟18牧马人
				float temp=16+(right_temp-16)*0.5f;
				if(item_jp_temp != null && item_jp_temp.getItemIndex() == 1) {
					air_obj.setRightTemp(String.format("%.1f",(temp*1.8f + 32.0f)) + "℉");
				}else {
					air_obj.setRightTemp(temp + "℃");
				}
			}else if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Compass1
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Compass2
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Compass2_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Renegade
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander_L
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2
					||CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2_L
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_L
					||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_H) {
				//③16-20款指南者;⑩10-15款指南者;②16-19款自由侠;④18-20款大指挥官;⑧19-20款自由光
				float temp=15.5f+(right_temp)*0.5f;
				if(item_jp_temp != null && item_jp_temp.getItemIndex() == 1) {
					air_obj.setRightTemp(String.format("%.1f",(temp*1.8f + 32.0f)) + "℉");
				}else {
					air_obj.setRightTemp(temp + "℃");
				}
			}else{
				air_obj.setRightTemp( "--");
			}
		}

        if(Util.isPort() && Util.getAirNavigationbarData() == 1){
            Util.sendAirInfo(air_obj.getFollower(),air_obj.getRest(),air_obj.getManual(), air_obj.getAutoDisFog(),
                    air_obj.getBigAutoFlag(), air_obj.getSmallAutoFlag(), air_obj.getWind_level()
                    ,air_obj.getWindLevMax(),air_obj.getWindMode(),air_obj.getWindModeRight(),air_obj.getLeftTempNum(),
                    air_obj.getRightTempNum(),air_obj.getCycleMode(),air_obj.getFrontDisFog(),air_obj.getRearDisFog()
                    ,air_obj.getLeftChairHeat(),air_obj.getRightChairHeat(),air_obj.getSteerChairHeat(),air_obj.getLeftChairWind()
                    ,air_obj.getRightChairWind(),air_obj.getLeftWaist(),air_obj.getRightWaist(),air_obj.getLeftMassage(),air_obj.getRightMassage()
                    ,air_obj.getDual(),air_obj.getFlow(),air_obj.getIon(),air_obj.getZone(),air_obj.getHeatSteer(),air_obj.getSyncFlag(),air_obj.getSoft(),air_obj.getNomal()
                    ,air_obj.getFast(),air_obj.getTemp(),air_obj.getACMax(),air_obj.getACFlag(),air_obj.getAutoMode(),air_obj.getEcon()
					,air_obj.getLOWFlag(),air_obj.getHIFlag(),air_obj.getGlassFrontFlag(),air_obj.getMirrorBackFlag(),air_obj.getAirQuality()
                    ,air_obj.getRear(),air_obj.getMaxFront(),air_obj.getAutoLevel(),air_obj.getWindIntensity(),air_obj.getLockRear(),air_obj.getNanoe()
                    ,air_obj.getAutoSwing(),air_obj.getFilter(),air_obj.getPTC(),air_obj.getHeat(),air_obj.getManualStatus(),air_obj.getRightAuto(),air_obj.getMono(),air_obj.getGCleanStatus()
                    ,air_obj.getDualZoneWindFlag(),air_obj.getRightWindSpeed(), air_obj.getForest(), air_obj.getAutoPostDefrost()
                    ,air_obj.getFreshAir(),air_obj.getWarmHands(), air_obj.getCoolFeet(), air_obj.getWarmFeet(), air_obj.getDefogWindow(), air_obj.getRapidCooling(),air_obj.getWarmMode(),air_obj.getCoolMode(),air_obj.getSmokeMode(),air_obj.getRainMode(),air_obj.getFrontSeatBlower());
        }

	        int outdoorData=Util.get1byteToShort(pData[9]) - 40;
	        //指南者  外温 为 0x15 单独数据
	        if(outdoorData!=old_outdoor_data
					&&CanApp.getCanBusType()!=AutoCanBusType.eCBT_RAISE_Jeep_Compass1
					&&CanApp.getCanBusType()!=AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L
					&&CanApp.getCanBusType()!=AutoCanBusType.eCBT_RAISE_Jeep_Compass2
					&&CanApp.getCanBusType()!=AutoCanBusType.eCBT_RAISE_Jeep_Compass2_L
	                &&CanApp.getCanBusType()!=AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_L
	                &&CanApp.getCanBusType()!=AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_H) {
	        	//把指南者排除
	        	mCanbusData.outdoortemp = String.format("%d", outdoorData) + mServiceContext.getString(R.string.Centigrade);
	       	 	mCanbusData.setRefreshType(CanBaseData.OutdoorTempType);
			  	NotifyUI(mCanbusData, pData[1]);
			  	old_outdoor_data=outdoorData;
			  	return;
	        } 
		if(Util.isPort()){
			if ((air_obj.getPowerFlag()== 1
					||air_obj.getWind_level()>=0)
					&&CanApp.air_show ) { 
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
				mAirView.Refresh();
				 
			} else { 
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		} else {
			if ((air_obj.getPowerFlag() == 1 || air_obj.getWind_level() > 0) && CanApp.air_show) {
				if (mAirView_rear.getShow()) {
					mAirView_rear.HideMsg();
				}
				mAirView.Refresh();

			} else {
				if (mAirView.getShow()) {
					mAirView.HideMsg();
				}
			}
		}
	}

	@Override
	public void handleSWCPress(int keycode) {
		if (mCurrentSWCKeyCode != 0 || mbSWCLongPress == true) {
			return;
		}
		mbSWCLongPress = false;
		mSWCKeyIntervalTime = System.currentTimeMillis();
		mHandler.removeMessages(SWC_LONG_PRESS);
		switch (keycode) {
		case 0x06:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x11:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_ADD;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x12:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_VOL_DEC;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x13:  //售后20200619 0x13 1E 14 1F 20 为仪表按键主机无需处理
		case 0x1E:  //仪表按键主机无需处理
		case 0x1D:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_UP;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x14: //仪表按键主机无需处理
		case 0x1F: //仪表按键主机无需处理
		case 0x1C:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_SEEK_DOWN;
			mHandler.sendEmptyMessageDelayed(SWC_LONG_PRESS, 1200);
			break;
		case 0x20: //仪表按键主机无需处理
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_PLAY_PAUSE;
			break;
		case 0x18:
			if (BTinfo2.bt_status == BTinfo2.CALL_STATE_FREE || BTinfo2.bt_status == BTinfo2.CALL_STATE_RINGING) {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_ON;
			} else {
				mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			}
			break;
		case 0x19:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_CALL_OFF;
			break;
		case 0x17:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_UICC_VOICE_WAKEUP;
			break;
		case 0x16:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MUTE;
			break;
		case 0x15:
		case 0x1A:
			mCurrentSWCKeyCode = OpandoraKeyIndex.KEY_MODE;
			break;
		case 0x1B:
			mCurrentSWCKeyCode = K_BAND;
			break;
		default:
			mCurrentSWCKeyCode = 0;
			break;
        }

    }

    /**
     * 按下的方控和释放的方控类型 不一致 则return。
     * 1:为 方控。
     * 2:为 面板。
     */
    private int press_type = -1;
    private int release_type = -1;

    @Override
    public void handleSWCRelease(int keycode) {

		if (mCurrentSWCKeyCode == 0 || this.press_type != release_type) {
			return;
		}

		if (!mbSWCLongPress) {
			if (mCurrentSWCKeyCode == OpandoraKeyIndex.KEY_POWER) {
				PerformSWCKey(OpandoraKeyIndex.KEY_MUTE);
			} else {
				PerformSWCKey(mCurrentSWCKeyCode);
			}
		}
        mbSWCLongPress = false;
        mHandler.removeMessages(SWC_LONG_PRESS);
        mCurrentSWCKeyCode = 0;
        mSWCKeyIntervalTime = 0;
        press_type = -1;
        release_type = -1;
    }

    @Override
    public void handleSWCLongPress() {
        super.handleSWCLongPress();
        mSWCKeyIntervalTime = System.currentTimeMillis();
    }

    private int dealWindMode(int data) {
        switch (data) {
            case 0x00:
                return 0;
            case 0x01:
                return MyContants.WM_PARALLEL;
            case 0x02:
                return MyContants.WM_DOWN;
            case 0x03:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x04:
                return MyContants.WM_UP;
            case 0x05:
                return MyContants.WM_UP_PARALLEL;
            case 0x06:
                return MyContants.WM_UP_DOWN;
            case 0x07:
                return MyContants.WM_UP_PARALLEL_DOWN;
        }
        return 0;
    }

    private int DealWindModeRear(int data) {
        switch (data) {
            case 0x00:
                return 0;
            case 0x01:
                return MyContants.WM_PARALLEL;
            case 0x02:
                return MyContants.WM_PARALLEL_DOWN;
            case 0x03:
                return MyContants.WM_DOWN;
//		case 0x04:
//			return MyContants.WM_UP;
//		case 0x05:
//			return MyContants.WM_UP_PARALLEL;
//		case 0x06:
//			return MyContants.WM_UP_DOWN;
//		case 0x07:
//			return MyContants.WM_UP_PARALLEL_DOWN;
		default:
			break;
		}
        return 0;
    }

	@Override
    public String getStr(int str_id) {
        return CanApp.GetInstance().getApplicationContext().getResources().getString(str_id);
    }

    /**
     * 0到54 范围
     * -1 右
     * 1 左
     * 右视不显示轨迹
     *
     */
    private void readAngleInfo(byte dataH, byte dataL) {
//    	if(mCanbusData.getRightVideo()==1) {
//			 CanRadarVedioWindow.getInst().UpdateBackCarView(1, (char) 0);
//			 return ;
//		}

        int eps = 0;
        int direction = 0;
        int epstemp = Util.get2byteToInt(dataH, dataL);
        if (epstemp > 0xbaf) {
            //	return;
        }
        if (epstemp == 0x700) {
            eps = 0;
            direction = 1;
        } else if (epstemp < 0x700) {
            eps = ((0x700 - epstemp) / 120) * 54;
            direction = -1;
        } else {
            eps = ((epstemp - 0x700) / 120) * 54;
            direction = 1;
        }
        eps = eps / 10;
		Log.i(TAG, "epstemp " + epstemp);
        Log.i(TAG, "esp " + eps);
        Log.i(TAG, "direction " + direction);
        CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);//
    }

	private void readAngleInfo2(byte[] pData, int size) {

		byte dataL = pData[3];
		byte dataH = pData[2];

		int eps = 0;
		int direction = 0;

		eps = Util.get2byteToInt(dataH, dataL);
		if (Util.getData(dataH, 7, 7) == 1) {
			direction = -1;
			eps = (65536 - eps) / 10;
		} else {
			direction = 1;
			eps = eps / 10;
		}
		if (eps > 54) {
			eps = 54;
		}
		Log.d(TAG, "ReadAngleInfo: direction=="+direction+"  eps=="+eps);
		CanRadarVedioWindow.getInst().UpdateBackCarView(direction, (char) eps);

	}

	@Override
    public IAir getAirBean() {
        if (air_obj == null) {
            air_obj = new AIR();
        }
        return air_obj;
    }

	@Override
    public CanAirWindowDisp getAirWindow() {
        if (mAirView == null) {
            mAirView = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj);
        }
        return mAirView;
    }



    @Override
    public void USBMusicInfo(int mUpdateType, int mUsbState, int mPlayState, int mPlayMode, int mTotleIndex,
                             int mCurrentIndex, int mProgress, String mTitle, String mAlbum, String mArtist, String mDisplayname,
                             int mHour, int mMinute, int mSecond) {
        // TODO Auto-generated method stub
        byte[] mediaArr = new byte[0x0A];
        mediaArr[0] = (byte) 0xC0;
        mediaArr[1] = (byte) 0x08;
        mediaArr[2] = (byte) 0x08;
        mediaArr[3] = (byte) 0x11;

        mediaArr[4] = Util.LoByte((char) mTotleIndex);
        mediaArr[5] = Util.HiByte((char) mTotleIndex);
        mediaArr[6] = Util.LoByte((char) mCurrentIndex);
        mediaArr[7] = Util.HiByte((char) mCurrentIndex);
        mediaArr[8] = (byte) mMinute;
        mediaArr[9] = (byte) mSecond;
        sendCmdToCan(mediaArr, mediaArr.length);
        mediaArr = null;


        byte[] musicArr=new byte[36];
        musicArr[0]= (byte) 0x90;
        musicArr[1]=0x21;
        musicArr[2]=0x04;
		if (MediaInfo.MediaInfo_mTitle.length()>0){
			try {
				int len = MediaInfo.MediaInfo_mTitle.getBytes("UTF_16BE").length;
				byte[] TitleArray = new byte[len];
				if (TitleArray != null) {
					TitleArray = MediaInfo.MediaInfo_mTitle.getBytes("UTF_16BE");
					if (TitleArray.length > 15) {
						System.arraycopy(TitleArray, 0, musicArr, 3, 15);
					} else {
						System.arraycopy(TitleArray, 0, musicArr, 3, TitleArray.length);
					}
				}
			} catch (UnsupportedEncodingException e) {
				// // TODO Auto-generated catch block
				e.printStackTrace();
			}
		}else {
			for (int j = 3; j < musicArr.length; j++) {
				musicArr[j] = 0x00;
			}
		}
        musicArr[33]=Util.HiByte((char) MediaInfo.mCurrentIndex);
		musicArr[34]=Util.LoByte((char) MediaInfo.mCurrentIndex);

		sendCmdToCan(musicArr,musicArr.length);
    }

    @Override
    public void BtInfo(int type) {
        // TODO Auto-generated method stub
        super.BtInfo(type);

        String btNum = "" + BTinfo.mBTCALLNumber;
        byte[] btinfo_arr = new byte[0x23];
        for (int index = 0; index < btinfo_arr.length; index++) {
            btinfo_arr[index] = 0x46;  //ASSIIC F
        }
        btinfo_arr[0] = (byte) 0xCB;
        btinfo_arr[1] = (byte) 0x21;
        btinfo_arr[2] = (byte) 0x01;
        Log.i(TAG, "bt number " + BTinfo.mBTCALLNumber);
        if (btNum.length() > 1) {
            sendStringCmd("C0020B40");
        }
        btNum = btNum.replace(" ", "");
        sendSrcCmd(btinfo_arr, btNum, 3);
        btinfo_arr = null;
    }

    public void sendSrcCmd(byte[] srcCmd, String cmd, int offset) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            Log.i(TAG, "cmd str " + cmd);

            try {
                tem = new byte[cmd.getBytes("ISO-8859-1").length];
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes("ISO-8859-1");
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            if (tem.length > srcCmd.length - offset) {
	            temp = srcCmd.length - offset;
            } else {
	            temp = tem.length;
            }
            for (i = 0; i < temp; i++) {
                srcCmd[i + offset] = tem[i];

            }

            sendCmdToCan(srcCmd, srcCmd.length);
        } catch (Exception e) {
            // TODO: handle exception
            Log.i(TAG, "send err " + e.getMessage());
        }

    }

    /**
     * @param srcCmd 所有数据
     * @param cmd    真实数据字符串
     * @param offset
     */
	@Override
    public synchronized void sendSrcCmdByCharSet(byte[] srcCmd, String cmd, int offset, String charSet) {
        try {
            if (cmd.length() == 0 || cmd == null || srcCmd == null) {
                return;
            }
            byte[] tem = null;
            int temp = 0;
            int i = 0;
            //Log.i(TAG, "cmd str "+cmd);
            try {
                tem = new byte[cmd.getBytes(charSet).length];
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            try {
                tem = cmd.getBytes(charSet);
            } catch (UnsupportedEncodingException e) {
                //// TODO Auto-generated catch block
                e.printStackTrace();
            }
            if (tem.length > srcCmd.length - offset) {
	            temp = srcCmd.length - offset;
            } else {
	            temp = tem.length;
            }
            for (i = 0; i < temp; i++) {
                srcCmd[i + offset] = tem[i];

            }
            sendCmdToCan(srcCmd, srcCmd.length);
        } catch (Exception e) {
            // TODO: handle exception
            Log.i(TAG, e.getMessage());
        }

    }

    @Override
    public synchronized void ModeChangCallBack(int curMode, String arg1) {
        // TODO Auto-generated method stub
        super.ModeChangCallBack(curMode, arg1);

        switch (curMode) {
            case AppMode.TUNER:
				RadioInfo();
                //sendStringCmd("820101");
                sendStringCmd("C0020101");
                break;
            case AppMode.MUSIC:
            case AppMode.VIDEO:
				sendStringCmd("90210400");
                sendStringCmd("C0020813");
                break;
            case AppMode.AUX:
                //sendStringCmd("820103");
				sendStringCmd("90210700");
                sendStringCmd("C0080730000000000000");
                break;
            case AppMode.BTA2DP:
				sendStringCmd("90210500");
                //sendStringCmd("820106");
                //sendStringCmd("C0020B40");
                break;
        }
        if (curMode != AppMode.TUNER
                && curMode != AppMode.MUSIC
                && curMode != AppMode.VIDEO
                && curMode != AppMode.AUX
                && curMode != AppMode.BTA2DP) {
            //sendStringCmd("C0080000000000000000");
        }
    }

    @Override
    public boolean RadioInfo() {

        byte[] radioArr = new byte[35];
        radioArr[0] = (byte) 0x90;
        radioArr[1] = 0x21;

        Log.i(TAG, "RadioInfoData.RadioInfo_Freq " + RadioInfoData.RadioInfo_Freq);
		int value = 0;
	    // fm
        if (RadioInfoData.RadioInfo_band < 3) {
            radioArr[2] = 0x01;
			value = RadioInfoData.RadioInfo_Freq / 10;
	        radioArr[33] = (byte) (value >> 8 & 0xff);
            radioArr[34] = (byte) (value & 0xff);
        } else { //am
            radioArr[2] = 0x02;
			value = RadioInfoData.RadioInfo_Freq;
	        radioArr[33] = (byte) (RadioInfoData.RadioInfo_Freq >> 8 & 0xff);
            radioArr[34] = (byte) (RadioInfoData.RadioInfo_Freq & 0xff);
        }
		float freqValue = 0.0f;
		String strFA = RadioInfoData.RadioInfo_band < 3 ? "FM" : "AM";
	    String unit = RadioInfoData.RadioInfo_band < 3 ? "MHz" : "KHz";
	    if( RadioInfoData.RadioInfo_band < 3){
			freqValue = value * 0.1f;
		}else {
			freqValue = value ;
		}
		String str = strFA + " " + RadioInfoData.RadioInfo_FreqNum + " " + freqValue + " " + unit;
	    try {
		    byte[] temArray;
		    int len = str.getBytes("UnicodeBigUnmarked").length;
		    if (len > 0 && len < 30) {
			    temArray = new byte[len];
			    try {
				    temArray = str.getBytes("UnicodeBigUnmarked");
			    } catch (UnsupportedEncodingException e) {
				    // // TODO Auto-generated catch block
				    e.printStackTrace();
			    }
			    System.arraycopy(temArray, 0, radioArr, 3, len);
		    }
	    } catch (Exception e) {
		    // // TODO Auto-generated catch block
		    e.printStackTrace();
	    }

        Log.i(TAG, ConvertHelper.byte2HexString(radioArr));

        sendCmdToCan(radioArr, radioArr.length);
        radioArr = null;
//
        return false;
    }

    @Override
    public void VolumeInfoChangCallBack(boolean isMute, int vol) {
        // TODO Auto-generated method stub
        int int_mute = 0;
        if (isMute) {
            int_mute = 1;
        } else {
            int_mute = 0;
        }
        byte[] volumeArr = new byte[3];
        volumeArr[0] = (byte) 0xC4;
        volumeArr[1] = 0x01;
        volumeArr[2] = (byte) (int_mute << 7 | vol);
        sendCmdToCan(volumeArr, volumeArr.length);
        volumeArr = null;
    }

    @Override
    public void eqBalanceInfoChang() {
        // TODO Auto-generated method stub

    }

	@Override
    public boolean callBackOnTouch(View v, MotionEvent event) {
        // TODO Auto-generated method stub
		if(event.getAction() == MotionEvent.ACTION_MOVE){
			return false;
		}
        byte[] cmdByte = new byte[4];
        cmdByte[0] = (byte) 0x95;
        cmdByte[1] = (byte) 0x02;
        cmdByte[2] = 0x00;
        cmdByte[3] = 0x00;
        switch (v.getId()) {
			case R.id.air_set_air_off_on:
				if (air_obj.getPowerFlag() == 1) {
					cmdByte[2] = 0x10;
				} else {
					cmdByte[2] = 0x09;
				}
				break;
			case R.id.air_set_right_heat:
				cmdByte[2] = 0x32;
				break;
			case R.id.air_set_left_heat:
				cmdByte[2] = 0x30;
				break;
			case R.id.air_set_ac:
				cmdByte[2] = 0x11;
				break;
			case R.id.air_set_auto:
				cmdByte[2] = 0x14;
				break;
			case R.id.air_set_dual:
				//			if (event.getAction() == MotionEvent.ACTION_DOWN) {
				//				cmdByte[0] = (byte) 0x95;
				//
				//				cmdByte[2] = 0x17;
				//				cmdByte[3] = 0x01;
				//			}
				break;
			case R.id.air_set_sync:
				cmdByte[2] = 0x17;
				break;
			case R.id.air_set_fornt_heat_sp:

				break;
			case R.id.air_set_fornt_heat:
				cmdByte[2] = 0x15;
				break;
			case R.id.air_set_back_heat:
				cmdByte[2] = 0x16;
				break;
			case R.id.air_set_cycle_btn:
				cmdByte[2] = 0x13;
				break;
			case R.id.air_set_wind_down:
				cmdByte[2] = 0x1A;
				break;
			case R.id.air_set_wind_palle:
				cmdByte[2] = 0x18;
				break;
			case R.id.air_set_fan_add:
				cmdByte[2] = 0x1D;
				break;
			case R.id.air_set_fan_dec:
				cmdByte[2] = 0x1C;
				break;
			case R.id.air_set_left_t_add:
				cmdByte[2] = 0x1F;
				break;
			case R.id.air_set_left_t_dec:
				cmdByte[2] = 0x1E;
				break;
			case R.id.air_set_right_t_add:
				cmdByte[2] = 0x21;
				break;
			case R.id.air_set_right_t_dec:
				cmdByte[2] = 0x20;
				break;
			case R.id.air_set_wind_pall_down:
				cmdByte[2] = 0x19;
				break;
			case R.id.air_set_rear_lock:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x04;
				break;
			case R.id.air_set_ac_max:
				cmdByte[2] = 0x12;
				break;
			case R.id.air_set_wind_up_down:
				cmdByte[2] = 0x1B;
				break;
			case R.id.air_set_left_chair_wind:
				cmdByte[2] = 0x31;
				break;
			case R.id.air_set_right_chair_wind:
				cmdByte[2] = 0x33;
				break;
			case R.id.air_set_steer:
				cmdByte[2] = 0x34;
				break;
			case R.id.air_set_wind_mode:
				cmdByte[2] = 0x35;
				break;
			case R.id.air_set_air_off_on_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x01;
				break;
			case R.id.air_set_dual_rear:
			case R.id.air_set_sync_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x03;
				break;
			case R.id.air_set_auto_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x02;
				break;
			case R.id.air_set_wind_palle_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x05;
				cmdByte[3] = 0x01;
				break;
			case R.id.air_set_wind_pall_down_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x06;
				break;
			case R.id.air_set_fan_add_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x09;
				break;
			case R.id.air_set_fan_dec_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x08;
				break;
			case R.id.air_set_left_t_add_rear:
			case R.id.air_set_right_t_add_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x0B;
				break;
			case R.id.air_set_left_t_dec_rear:
			case R.id.air_set_right_t_dec_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x0A;
				break;
			case R.id.air_set_wind_down_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x07;
				break;
			case R.id.air_set_air_lock_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x04;
				break;
			case R.id.air_set_steer_rear:
				cmdByte[0] = (byte) 0x96;
				cmdByte[2] = 0x10;
				break;
	        case R.id.air_set_max_front:
		        cmdByte[2] = 0x22;
				break;
	        case R.id.air_set_wind_up:
		        cmdByte[2] = 0x23;
				break;
		}
        if (event.getAction() == MotionEvent.ACTION_UP) {
            cmdByte[3] = 0x00;
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
			cmdByte[3] = 0x01;
            sendCmdToCan(cmdByte, cmdByte.length);
            cmdByte = null;
        }

        return super.callBackOnTouch(v, event);
    }

    @Override
    public void AccOffOnStatus(int AccOn) {
        // TODO Auto-generated method stub
        super.AccOffOnStatus(AccOn);
        //acc 上电时，发送时间信息。
        if (AccOn == 1) {
            sendTimeInfo();
        }
    }

    @Override
    public void TimeChangCallBack() {
        // TODO Auto-generated method stub
        super.TimeChangCallBack();
        sendTimeInfo();
    }

    Time time = null;
    GregorianCalendar ca = null;
    Calendar calendar = Calendar.getInstance();
    private void sendTimeInfo() {
    	/*0xC6内容与适配表不一致，全部都带
        if(AutoCanBusType.eCBT_RAISE_Jeep_Renegade == CanApp.getCanBusType()
			||AutoCanBusType.eCBT_RAISE_Jeep_Wrangler2 == CanApp.getCanBusType()
			||AutoCanBusType.eCBT_RAISE_Jeep_Compass2 == CanApp.getCanBusType()){
        	//1,3,4,5,6,7,8,其他车型没有
            return ;
        }*/
        ContentResolver cv = null;
        String strTimeFormat = null;
        cv = CanApp.GetInstance().getContentResolver();
        strTimeFormat = android.provider.Settings.System.getString(cv,
                android.provider.Settings.System.TIME_12_24);
        calendar = Calendar.getInstance();
        int timeFormat = 0;
        if (strTimeFormat!=null && strTimeFormat.equals("24")) {
            timeFormat = 0x00;
        } else {
            timeFormat = 1;
        }
        if (time == null) {
            time = new Time();
            ca = new GregorianCalendar();
        }

        time.setToNow();
        byte[] srcCmd = new byte[9];
        srcCmd[0] = (byte) 0xC6;
        srcCmd[1] = (byte) 0x07;
        srcCmd[2] = (byte) 0x50;
        srcCmd[3] = (byte) ((time.hour & 0x7F) | timeFormat << 7);
        srcCmd[4] = (byte) time.minute;
        srcCmd[5] = (byte) time.second;
        srcCmd[6] = (byte) (calendar.get(Calendar.YEAR) - 2000);
        srcCmd[7] = (byte) (calendar.get(Calendar.MONTH) + 1);
        srcCmd[8] = (byte) calendar.get(Calendar.DATE);
        sendCmdToCan(srcCmd, srcCmd.length);
        if (time.second%2==0x00){
			if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Cherokee_L
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Wrangler_L
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Challenger_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Wrangler2_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass2_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_20_GrandCommander_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_21_Wrangler
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_22_Gladiator
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23GrandCherokee
			){
				sendStringCmd("EE026000");
			}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Cherokee_H
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Wrangler_H
			|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_H
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Challenger
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Wrangler2
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass2
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_20_GrandCommander
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO){
				sendStringCmd("EE026001");
			} else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Ram) {
				sendStringCmd("EE026103");
			}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Ram_M) {
				sendStringCmd("EE026102");
			}else if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Ram_L) {
				sendStringCmd("EE026101");
			}
		}
    }

    ISettingItem item_Language = null;//#
    ISettingItem item_reset = null; //#
	ISettingItem item_COMPASS_ADJUST=new SettingItem();
	ISettingItem item_compass_deviation=new SettingItem();
    ISettingItem item_jp_unit = null;   //#
    ISettingItem item_jp_trip = null;
    ISettingItem item_jp_temp = null;  //#
    ISettingItem item_jp_oil = null;   //#
    ISettingItem item_jp_unit_tpms = null;//#
    ISettingItem item_jp_speed_unit = null;
    ISettingItem item_jp_press = null;
    ISettingItem item_jp_light_close_delay = null;
    ISettingItem item_jp_near_light_on = null;  //#
    ISettingItem item_jp_lock_light_twinkle = null;  //#
    ISettingItem item_jp_day_drive_light = null;  //#
    ISettingItem item_jp_turn_assist = null;
    ISettingItem item_jp_boot_wiper_auto_light = null;  //#
    ISettingItem item_jp_boot_auto_swim_light = null;  //#
    ISettingItem item_jp_rear_mirror = null;   //#
    ISettingItem item_jp_light_sensity = null;
    ISettingItem item_jp_lock_boot_light = null;
    ISettingItem item_jp_auto_door_lock = null;  //#
    ISettingItem item_jp_run_auto_lock = null;//#
    ISettingItem item_jp_lev_car_auto_unlock = null; //#
    ISettingItem item_jp_atmosphere_light = null;
    ISettingItem item_jp_press_key_unlock = null;  //#
    ISettingItem item_jp_no_keyin = null;   //#
    ISettingItem item_jp_smart_key_priv = null;//#
    ISettingItem item_jp_elec_rear_door_w = null;  //#
    ISettingItem item_jp_door_warn = null;
	ISettingItem item_jp_fuel_saving_panel = null;
	ISettingItem item_headrest_fold = null;
	//清除trip A,b
	ISettingItem item_clear_tripA=new SettingItem();
	ISettingItem item_clear_tripB=new SettingItem();
    ISettingItem item_jp_sound_w_lock = null;   //#
    ISettingItem item_jp_sound_w_lock_2 = null;   //#
    ISettingItem item_jp_remote_boot = null;
    ISettingItem item_jp_remote_unlock = null;
    ISettingItem item_jp_engine_light_close_delay = null; //#
    ISettingItem item_jp_engine_close_power_delay = null;  //#
	ISettingItem item_jp_engine_off_door_close_delay = null;//车门关闭时延迟熄火
    ISettingItem item_jp_chair_easy_out = null;
    ISettingItem item_jp_car_auto_chair_heat = null;   //#
    ISettingItem item_jp_remote_boot_sound = null;  //#
    ISettingItem item_jp_radar_park = null;//雷达泊车
    ISettingItem item_jp_front_parks_volumn = null;//前泊车传感器音量
    ISettingItem item_jp_rear_parks_volumn = null;//后泊车传感器音量
    ISettingItem item_jp_bk_lean_mirror = null;//#
    ISettingItem item_jp_radar_park_assist = null;
    ISettingItem item_jp_park_v_park_dynamic_line = null;//泊车动态引导线
    ISettingItem item_jp_park_v_park_static_line = null;//泊车固定引导线
    ISettingItem item_jp_rear_radar_park = null; //#
    ISettingItem item_jp_auto_brake = null;//#
	ISettingItem item_jp_parkview_park_delay = null;//parkview影像泊车延时
    ISettingItem item_jp_auto_park_brake = null;//#
    ISettingItem item_jp_lamp_boot_assist = null;//坡道起步辅助
    ISettingItem item_jp_front_crash_warm = null;
    ISettingItem item_jp_front_crash_warm_2 = null;
    ISettingItem item_jp_front_crash_w_auto_park = null;   //#
    ISettingItem item_jp_line_depart_warn = null;  //#
    ISettingItem item_jp_line_deepart_correct = null;  //#
    ISettingItem item_jp_blind_warn = null;   //#
	ISettingItem item_jp_traffic_sign = null;
	ISettingItem item_jp_lane_management = null;
	ISettingItem item_jp_vibration_strength = null;
	ISettingItem item_jp_speed_zone = null;
	ISettingItem item_jp_distance_warning = null;
	ISettingItem item_jp_droswy_driver_alert = null;
    ISettingItem item_jp_wiper_rainfull = null;  //#
	ISettingItem item_jp_fast_lights = null;
	ISettingItem item_jp_sound_horn = null;
//		ISettingItem item_jp_jp_compass_pc=null;
//		ISettingItem item_jp_compass_correct=null;
    ISettingItem item_jp_manual_brake = null;
    ISettingItem item_jp_auto_park = null;   //#
    ISettingItem item_jp_services_mode = null;

    ISettingItem item_jp_on_off_auto_hang = null;
    ISettingItem item_jp_disp_hang_info = null;
    ISettingItem item_jp_tire_top_mode = null;
    ISettingItem item_jp_transport = null;
    ISettingItem item_jp_tire_correct_mode = null;
    ISettingItem item_jp_assist_turn = null;
    ISettingItem item_jp_change_pick = null;

    ISettingItem item_jp_welcome_light = null;
    ISettingItem item_jp_turn_light = null;
    ISettingItem item_jp_inner_atmosphere = null;
    ISettingItem item_jp_front_light_sensor = null;
    ISettingItem item_jp_unlock_on_light = null;
    ISettingItem item_jp_turn_assist_light = null;
    ISettingItem item_headlight_angle_adjustment=new SettingItem();
    ISettingItem item_jp_tpms_assist = null;
    ISettingItem item_jp_rear_mirror_fold = null;
    ISettingItem item_jp_car_type = null;
    ISettingItem item_jp_beep_ctrl = null;
    ISettingItem item_jp_big_light_delay = null;
    ISettingItem item_jp_warn_auto_brake = null;
    ISettingItem item_jp_move_turn_light = null;
    ISettingItem item_jp_remote_close_win = null;
    ISettingItem item_jp_auto_elec_rear_door = null;
    ISettingItem item_jp_crash_level = null;
    ISettingItem item_jp_rear_parks_brake = null;
	ISettingItem itemSOS = new SettingItem();
	ISettingItem itemASSIST = new SettingItem();
	ISettingItem itemLanguageOversea = new SettingItem();
	//
	ISettingItem itemLaunchControl = new SettingItem();
	ISettingItem itemActivateLC = new SettingItem();
	ISettingItem itemEngineTrans = new SettingItem();
	ISettingItem itemPaddle = new SettingItem();
	ISettingItem itemTraction = new SettingItem();
	ISettingItem itemSteering = new SettingItem();
	ISettingItem itemSetMode = new SettingItem();
	//
	ISettingItem itemRadarSwitch = new SettingItem();
	ISettingItem itemAutoStartStop = new SettingItem();
	ISettingItem itemEcoControl = new SettingItem();
	ISettingItem itemSportControl = new SettingItem();
	ISettingItem itemAvoidSlide = new SettingItem();
	ISettingItem itemSteerKeep = new SettingItem();
	ISettingItem itemWayWrong = new SettingItem();
	ISettingItem itemAvoidCrash = new SettingItem();
	ISettingItem itemSteepSlowDown = new SettingItem();

	ISettingItem item_jp_aero_mode = new SettingItem();
	ISettingItem item_traffic_sign = new SettingItem();

	//充气辅助设置
	ISettingItem item_0x3A = new SettingItem();
	ISettingItem item_0x3B = new SettingItem();
	ISettingItem item_0x3C = new SettingItem();

	//AUX 电源功能
	ISettingItem item_0xC1_type = new SettingItem();
	ISettingItem item_0xC1_powerSource = new SettingItem();
	ISettingItem item_0xC1_status = new SettingItem();
	ISettingItem item_0xC2_type = new SettingItem();
	ISettingItem item_0xC2_powerSource = new SettingItem();
	ISettingItem item_0xC2_status = new SettingItem();
	ISettingItem item_0xC3_type = new SettingItem();
	ISettingItem item_0xC3_powerSource = new SettingItem();
	ISettingItem item_0xC3_status = new SettingItem();
	ISettingItem item_0xC4_type = new SettingItem();
	ISettingItem item_0xC4_powerSource = new SettingItem();
	ISettingItem item_0xC4_status = new SettingItem();

	//车窗控制
	ISettingItem item_lf_car_window=new SettingItem();
	ISettingItem item_rf_car_window=new SettingItem();
	ISettingItem item_lb_car_window=new SettingItem();
	ISettingItem item_rb_car_window=new SettingItem();
	ISettingItem item_windows_mode=new SettingItem();
	ISettingItem item_rear_lock=new SettingItem();

	//性能控制系统
	ArrayList<ISettingItem> settingList_pc=null;
	IMenuItem menuSetting_pc =null;
	//车辆面板控制
	ArrayList<ISettingItem> settingList_cc=null;
	IMenuItem menuSetting_cc =null;

	ArrayList<ISettingItem> settingList_display=null;
	IMenuItem menuSetting_display =null;

	ArrayList<ISettingItem> settingList_car_light=null;
	IMenuItem menuSetting_car_light =null;

	ArrayList<ISettingItem> List_door_lock=null;
	IMenuItem menuSetting_door_lock =null;

	ArrayList<ISettingItem> settingList_engine_close=null;
	IMenuItem menuSetting_engine_close=null;

	ArrayList<ISettingItem> settingList_save_assist=null;
	IMenuItem menuSetting_save_assist=null;

	ArrayList<ISettingItem> settingList_park=null;
	IMenuItem menuSetting_park=null;

	ArrayList<ISettingItem> settingList_hang=null;
	IMenuItem menuSetting_hang=null;

	ArrayList<ISettingItem> settingList_Type=null;
	IMenuItem menuSetting_Type=null;

	ArrayList<ISettingItem> settingList_InflatableAssist = null;
	IMenuItem menuSetting_InflatableAssist = null;

	ArrayList<ISettingItem> settingList_AUX = null;
	IMenuItem menuSetting_AUX = null;
	ArrayList<ISettingItem> settingList_windows= null;
	IMenuItem menuSetting_windows = null;

	 String[][]  str_language=
	{{getStr(R.string.hw_gm_private_lang_eng),getStr(R.string.hw_gm_private_lang_ch)  }
	 ,{"97025301","97025309" }};

	 String[][] str_reset=
			{{""  }
			 ,{"97025501" }};

	 String[][] str_compass_adj={
			 {getStr(R.string.Jeep_begin_calibration),getStr(R.string.Jeep_end_calibration)},
			 {"97025600","97025601"}
	 };

	 String[][] str_compass_deviation={
			 {"1","2","3","4","5","6","7","8","9","10","11","12","13","14","15"},
			 {"97025701","97025702","97025703","97025704","97025705","97025706","97025707","97025708","97025709","9702570A","9702570B","9702570C","9702570D","9702570E","9702570F"}
	 };


	 String[][] str_jp_unit=
			{{getStr(R.string.bnr_jp_unit_usa),getStr(R.string.bnr_jp_unit_gz)  }
			 ,{"97025200","97025201" }};
	String[][] str_jp_unit_renegade=
			{{getStr(R.string.hw_ford_kmile),getStr(R.string.hw_ford_mile)  }
					,{"97025200","97025201" }};

	 String[][] str_jp_trip=
			{{getStr(R.string.bnr_jp_unit_mi),getStr(R.string.bnr_jp_unit_km)  }
			 ,{"97027300","97027301" }};
	 String[][] str_jp_temp=
			{{getStr(R.string.bnr_jp_c),getStr(R.string.bnr_jp_f)  }
			 ,{"97027200","97027201" }};

	 //2
	 String[][] str_jp_oil=
			{{getStr(R.string.mpgUS),getStr(R.string.mpgUK),getStr(R.string.bnr_jp_oil_lkm),getStr(R.string.bnr_jp_oil_kml)}
			 ,{"97027400","97027401","97027402","97027403"  }};

	 String[][] str_jp_speed_unit=
			{{getStr(R.string.bnr_jp_unit_mph),getStr(R.string.bnr_jp_unit_kmh)}
			 ,{"97027501","97027502"  }};

	 String[][] str_jp_unit_tpms=
			{{getStr(R.string.bnr_jp_bar),getStr(R.string.bnr_jp_kpa) ,getStr(R.string.bnr_jp_psi)}
			 ,{"97027100","97027101","97027102"  }};

	 String[][] str_jp_press=
			{{getStr(R.string.bnr_jp_psi),getStr(R.string.bnr_jp_kpa) ,getStr(R.string.bnr_jp_bar)}
			 ,{"C6020700","C6020701","C6020702"}};

	 //大灯关闭延时是0x97指令
	 String[][] str_jp_light_close_delay=
			{{"0 "+getStr(R.string.bnr_jp_sec) ,"30 "+getStr(R.string.bnr_jp_sec) ,"60 "+getStr(R.string.bnr_jp_sec),"90 "+getStr(R.string.bnr_jp_sec) }
			 ,{"97021100","9702111E","9702113C","9702115A" }};

	 String[][] str_jp_near_light_on=
			{{"0 "+getStr(R.string.bnr_jp_sec) ,"30 "+getStr(R.string.bnr_jp_sec) ,"60 "+getStr(R.string.bnr_jp_sec),"90 "+getStr(R.string.bnr_jp_sec) }
			 ,{"97021200","9702121E","9702123C","9702125A" }};

	 String[][] str_jp_lock_light_twinkle=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"97021501","97021502" }};

	 String[][] str_jp_day_drive_light =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
			 ,{"97021401","97021402" }};
	 String[][] str_jp_turn_assist =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
			 ,{"C6022500","C6022501" }};
	 String[][] str_jp_boot_wiper_auto_light =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
			 ,{"97021301","97021302" }};
	 String[][] str_jp_boot_auto_swim_light =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
			 ,{"97021601","97021602" }};
	 String[][] str_jp_rear_mirror =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
			 ,{"97025101","97025102" }};

	 String[][] str_jp_light_sensity =
			{{"1","2","3"}
			 ,{"C6022901","C6022902","C6022903"  }};

	 String[][] str_jp_lock_boot_light=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
			 ,{"C6022A00","C6022A01" }};

	 String[][] str_jp_auto_door_lock=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
			 ,{"97022001","97022002" }};

	 String[][] str_jp_run_auto_lock=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
			 ,{"97022101","97022102" }};

	 String[][] str_jp_lev_car_auto_unlock=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
			 ,{"97022201","97022202" }};

	String[][] str_jp_twinkle_light_door_lock=
		{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
		 ,{"97021501","97021502" }};
		
	 String[][] str_jp_press_key_unlock=
			{{getStr(R.string.hw_gm_all_door),getStr(R.string.hw_gm_driver_door)  }
					,{"97022401","97022402" }};

	String[][] str_jp_no_keyin=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97022501","97022502" }};

	String[][] str_jp_smart_key_priv=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97022601","97022602" }};

	String[][] str_jp_elec_rear_door_w=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97022701","97022702" }};

	String[][] str_jp_door_warn=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97022801","97022802" }};

	String[][] str_jp_sound_w_lock=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"97022301","97022302" }};

	String[][]  str_jp_sound_w_lock_2=
			{{getStr(R.string.hw_gm_close),getStr(R.string.bnr_jp_first_press),getStr(R.string.bnr_jp_second_press) }
					,{"9702A002","9702A001" ,"9702A000"}};

	String[][]  str_jp_remote_boot=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"C6023B00","C6023B01" }};
	String[][]  str_jp_remote_unlock=
			{{getStr(R.string.hw_gm_all_door),getStr(R.string.hw_gm_driver_door)  }
					,{"C6023C00","C6023C01" }};

	String[][]  str_jp_engine_light_close_delay=
			{{getStr(R.string.hw_gm_close),"30 "+getStr(R.string.bnr_jp_sec) ,"60 "+getStr(R.string.bnr_jp_sec),"90 "+getStr(R.string.bnr_jp_sec) }
					,{"97021100","9702111E","9702113C","9702115A" }};

	String[][] str_jp_engine_close_power_delay=
			{{"0"+getStr(R.string.bnr_jp_sec),"45 "+getStr(R.string.bnr_jp_sec) ,"5 "+getStr(R.string.bnr_jp_min),"10 "+getStr(R.string.bnr_jp_min) }
					,{"97023200","97023203","97023214","97023228" }};

	String[][] str_jp_engine_off_door_close_delay=
			{{"0"+getStr(R.string.bnr_jp_sec),"45 "+getStr(R.string.bnr_jp_sec) ,"5 "+getStr(R.string.bnr_jp_min),"10 "+getStr(R.string.bnr_jp_min) }
					,{"9702A100","9702A103","9702A114","9702A128" }};

	String[][] str_jp_chair_easy_out=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97023101","97023102" }};

	String[][]  str_jp_car_auto_chair_heat=
			{{getStr(R.string.hw_gm_close),getStr(R.string.bnr_jp_remote),getStr(R.string.Jeep_All)  }
					,{"97025401","97025402" ,"97025403" }};

	String[][] str_jp_remote_boot_sound=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97022901","97022902" }};

	String[][] str_jp_radar_park=
			{{ getStr(R.string.hw_gm_no) ,getStr(R.string.bnr_jp_sound),getStr(R.string.bnr_jp_sound_disp)  }
					,{ "97020100","97020101","97020102" }};

	String[][]  str_jp_front_parks_volumn=
			{{getStr(R.string.bnr_jp_low),getStr(R.string.bnr_jp_mid),getStr(R.string.bnr_jp_high)  }
					,{"97020200","97020201","97020202" }};

	String[][]  str_jp_rear_parks_volumn=
			{{getStr(R.string.bnr_jp_low),getStr(R.string.bnr_jp_mid),getStr(R.string.bnr_jp_high)  }
					,{"97020300","97020301","97020302" }};

	String[][] str_jp_bk_lean_mirror=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97020401","97020402"  }};

	String[][] str_jp_radar_park_assist=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"C602A300","C602A301" }};

	String[][] str_jp_park_v_park_dynamic_line=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97020500","97020501" }};

	String[][] str_jp_park_v_park_static_line=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97020800","97020801" }};

	String[][] str_traffic_sign =
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97020900","97020901" }};

	String[][] str_jp_rear_radar_park=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97020901","97020902" }};

	String[][] str_jp_auto_brake=
			{{getStr(R.string.hw_gm_sure)  }
					,{"97020A01" }};

	String[][] str_jp_auto_park_brake=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) }
					,{"97020B01" ,"97020B02"}};

	String[][] str_jp_lamp_boot_assist=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97020701","97020702" }};

	String[][] str_jp_front_crash_warm=
			{{getStr(R.string.bnr_jp_near),getStr(R.string.bnr_jp_far)  }
					,{"97021001","97021002" }};

	String[][] str_jp_front_crash_warm_2=
			{{getStr(R.string.hw_gm_close),getStr(R.string.bnr_jp_warn),getStr(R.string.bnr_jp_warn_brake)  }
					,{"97028100","97028101" ,"97028102"}};

	String[][] str_jp_front_crash_warm_2_other=
			{{getStr(R.string.hw_gm_close),getStr(R.string.bnr_jp_warn),getStr(R.string.only_brake),getStr(R.string.bnr_jp_warn_auto_brake)}
					,{"97028100", "97028101", "97028102", "97028103"}};

	String[][] str_jp_fuel_saving_panel=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97028A00","97028A01" }};

	String[][] str_jp_headrest_fold=
			{{getStr(R.string.hw_gm_open)  }
					,{"97028B01" }};
	String[][] str_clear_tripA=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"9702C500","9702C501" }};

	String[][] str_clear_tripB=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"9702C600","9702C601" }};

	String[][] str_jp_front_crash_w_auto_park=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97020F01","97020F02" }};

	String[][] str_jp_line_depart_warn=
			{{getStr(R.string.bnr_jp_early),getStr(R.string.bnr_jp_mid),getStr(R.string.bnr_jp_late)   }
					,{"97020C00","97020C01","97020C02" }};

	String[][] str_jp_line_deepart_correct=
			{{getStr(R.string.bnr_jp_low),getStr(R.string.bnr_jp_mid),getStr(R.string.bnr_jp_high)   }
					,{"97020D00","97020D01","97020D02" }};

	String[][] str_jp_blind_warn=
			{{getStr(R.string.hw_gm_close),getStr(R.string.bnr_jp_carlight),getStr(R.string.bnr_jp_carl_warn)   }
					,{"97020E01","97020E02","97020E03" }};

	String[][] str_jp_traffic_sign_tip = {
			{ getStr(R.string.hw_gm_close),getStr(R.string.str_visual), getStr(R.string.str_visual_chime)},
			{ "97020F00", "97020F01", "97020F02"}
	};

	String[][] str_jp_lane_management = {
			{ getStr(R.string.str_vibration_only),getStr(R.string.str_steering_assist), getStr(R.string.str_vibration_steering)},
			{ "97021900", "97021901", "97021902"}
	};

	String[][] str_vibration_strength= {
			{ getStr(R.string.Low),getStr(R.string.Middle), getStr(R.string.High)},
			{ "97021A00", "97021A01", "97021A02"}
	};

	String[][] str_new_speed = {
			{ getStr(R.string.hw_gm_close),getStr(R.string.str_visual), getStr(R.string.str_visual_chime)},
			{ "97021B00", "97021B01", "97021B02"}
	};

	String[][] str_side_distance = {
			{ getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{ "97021C00", "97021C01"}
	};

	String[][] str_droswy_driver = {
			{ getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{ "97021D00", "97021D01"}
	};

	String[][] str_jp_wiper_rainfull=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97020601","97020602" }};

	String[][] str_jp_manual_brake=
			{{getStr(R.string.bnr_jp_no),getStr(R.string.bnr_jp_yes)  }
					,{"C602C000","C602C001" }};

	String[][] str0x61=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97026100","97026101" }};

	String[][] str_jp_auto_park=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97026200","97026201" }};

	String[][] str_jp_services_mode=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97026300","97026301" }};

	String[][] str_jp_on_off_auto_hang=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97024101","97024102" }};

	String[][] str_jp_disp_hang_info=
			{{getStr(R.string.bnr_jp_all),getStr(R.string.bnr_jp_warn)  }
					,{"97024201","97024202" }};

	String[][] str_jp_tire_top_mode=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
					,{"97024301","97024302" }};

	String[][] str_jp_transport=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97024401","97024402" }};

	String[][] str_jp_tire_correct_mode=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
					,{"97024501","97024502" }};

	String[][] str_jp_assist_turn=
			{{getStr(R.string.bnr_jp_nomal),getStr(R.string.bnr_jp_sport) ,getStr(R.string.bnr_jp_comfort)  }
					,{"97024600","97024601","97024602" }};

	String[][] str_jp_change_pick=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)   }
					,{"97024701","97024702" }};

	String[][] str_jp_welcome_light=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97029001","97029002" }};

	String[][] str_jp_turn_light=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97029101","97029102" }};

	String[][] str_jp_inner_atmosphere=
			{{"0","1","2","3","4","5","6"  }
					,{"97029200","97029201" ,"97029202","97029203"
					,"97029204","97029205","97029206"}};
	String[][] str_jp_front_light_sensor=
			{{ "1","2","3"  }
					,{"97029301" ,"97029302","97029303"
			}};
	String[][] str_jp_unlock_on_light=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97029401","97029402" }};
	String[][] str_jp_turn_assist_light=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97029501","97029502" }};

	String[][] str_headlight_angle_adjustment=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97029601","97029602" }};

	String[][] str_jp_tpms_assist=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97028500","97028501" }};

	String[][] str_jp_rear_mirror_fold=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97028601","97028602" }};

	String[][] str_jp_car_type=
			{{getStr(R.string.jeep_cartype1),getStr(R.string.jeep_cartype2)  }
					,{"","" }};
	String[][] str_jp_beep_ctrl=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97026001","97026002" }};

	String[][] str_jp_big_light_delay=
			{{"0 s","30 s","60 s","90 s"  }
					,{"97021100","9702111E","9702113C","9702115A" }};

	String[][] str_jp_warn_auto_brake=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97028301","97028302" }};

	String[][] str_jp_move_turn_light=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97028701","97028702" }};

	String[][] str_jp_remote_close_win=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97028901","97028902" }};
	String[][] str_jp_auto_elec_rear_door=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97028801","97028802" }};

	String[][] str_jp_jp_crash_level=
			{{getStr(R.string.bnr_jp_near),getStr(R.string.bnr_jp_mid) ,getStr(R.string.bnr_jp_far) }
					,{"97028200","97028201","97028202" }};
	String[][] str_jp_rear_parks_brake=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"97028401","97028402" }};

	//
	String[][] strSOS=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	String[][]  strASSIST=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	String[][] strLanguageOS=
			{{getStr(R.string.america),getStr(R.string.jp_French),getStr(R.string.Brazil),getStr(R.string.jp_Spanish),
					getStr(R.string.German),getStr(R.string.Italian),getStr(R.string.Dutch),getStr(R.string.Polish),getStr(R.string.hw_gm_private_lang_ch),
					getStr(R.string.Portuguese),getStr(R.string.Turkish),getStr(R.string.jp_Arab),getStr(R.string.Russian),getStr(R.string.england),getStr(R.string.canadian_french)}
					,{"97025301","97025302","97025303","97025304","97025305","97025306","97025307","97025308","97025309","9702530A","9702530B","9702530C","9702530D","9702530E","9702530F" }};
	//
	String[][] strLaunchControl={
			{ "1800","1900","2000","2100","2200","2300" },
			{ "9702B000", "9702B001","9702B002","9702B003","9702B004","9702B005",}
	};
	String[][] strActivateLC={
			{ getStr(R.string.jp_DefaultMode),getStr(R.string.jp_SportMode) },
			{ "9702B100", "9702B101"}
	};
	String[][] strEngineTrans={
			{ getStr(R.string.jp_Norm),getStr(R.string.jp_Sport) },
			{ "9702B200", "9702B201"}
	};
	String[][] strPaddle={
			{ getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open) },
			{ "9702B300", "9702B301"}
	};
	String[][] strTraction={
			{ getStr(R.string.jp_Norm),getStr(R.string.jp_Sport) },
			{ "9702B400", "9702B401"}
	};
	String[][] strSteering={
			{ getStr(R.string.jp_Norm),getStr(R.string.jp_Sport),getStr(R.string.jp_Comf) },
			{ "9702B500", "9702B501", "9702B502"}
	};
	String[][] strSetMode={
			{ "Sport Mode Set-Up","Default Mode Set-Up"},
			{ "9702B600", "9702B601"}
	};

	String[][] item_jp_Fast_Lights_Tips={
		{ getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
		{ "97021701", "97021702"}
	};

	String[][] item_jp_Sound_Horn_Tips={
		{ getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
		{ "97021801", "97021802"}
	};

	String[][] item_jp_aero_mode_tip={
			{ getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)},
			{ "97024801", "97024802"}
	};

	String[][] str_0x3A={{getStr(R.string.OFF),getStr(R.string.ON)},
			{"97023A01","97023A02"}
	};
	String[][] str_0xC1_type={
			{getStr(R.string.str_xp_latching),getStr(R.string.str_xp_momentary)}
			,{"9702C100","9702C101"}
	};
	String[][] str_0xC2_type={
			{getStr(R.string.str_xp_latching),getStr(R.string.str_xp_momentary)}
			,{"9702C200","9702C201"}
	};
	String[][] str_0xC3_type={
			{getStr(R.string.str_xp_latching),getStr(R.string.str_xp_momentary)}
			,{"9702C300","9702C301"}
	};
	String[][] str_0xC4_type={
			{getStr(R.string.str_xp_latching),getStr(R.string.str_xp_momentary)}
			,{"9702C400","9702C401"}
	};
	String[][] str_0xC1_powerSource={
			{getStr(R.string.rsw_power_status_3),getStr(R.string.battery)},
			{"9702C102","9702C103"}
	};
	String[][] str_0xC2_powerSource={
			{getStr(R.string.rsw_power_status_3),getStr(R.string.battery)},
			{"9702C202","9702C203"}
	};
	String[][] str_0xC3_powerSource={
			{getStr(R.string.rsw_power_status_3),getStr(R.string.battery)},
			{"9702C302","9702C303"}
	};
	String[][] str_0xC4_powerSource={
			{getStr(R.string.rsw_power_status_3),getStr(R.string.battery)},
			{"9702C402","9702C403"}
	};
	String[][] str_0xC1_status = {
			{getStr(R.string.not_last_status),getStr(R.string.last_status)},
			{"9702C105","9702C104"}
	};
	String[][] str_0xC2_status = {
			{getStr(R.string.not_last_status),getStr(R.string.last_status)},
			{"9702C205","9702C204"}
	};
	String[][] str_0xC3_status = {
			{getStr(R.string.not_last_status),getStr(R.string.last_status)},
			{"9702C305","9702C304"}
	};
	String[][] str_0xC4_status = {
			{getStr(R.string.not_last_status),getStr(R.string.last_status)},
			{"9702C405","9702C404"}
	};

	//
	String[][] strRadarSwitch=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	String[][] strAutoStartStop=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	String[][] strEcoControl=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	String[][] strSportControl=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	String[][] strAvoidSlide=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	String[][] strSteerKeep=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	String[][] strWayWrong=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};
	String[][] strAvoidCrash=
			{{getStr(R.string.hw_gm_close),getStr(R.string.hw_gm_open)  }
					,{"","" }};

	ISettingItem item_0xC603 = new SettingItem();
	ISettingItem item_0xC605 = new SettingItem();
	ISettingItem item_0xC606 = new SettingItem();
	ISettingItem item_0xC607 = new SettingItem();
	ISettingItem item_0xC608 = new SettingItem();


	private void initSetting() {
		if(item_Language==null) {
			//item实例化
			item_Language=new SettingItem();
			item_reset=new SettingItem();
			item_jp_unit=new SettingItem();
			item_jp_trip=new SettingItem();
			item_jp_temp=new SettingItem();
			item_jp_oil=new SettingItem();
			item_jp_speed_unit=new SettingItem();
			item_jp_unit_tpms=new SettingItem();
			item_jp_press=new SettingItem();
			item_jp_light_close_delay=new SettingItem();
			item_jp_near_light_on=new SettingItem();
			item_jp_lock_light_twinkle=new SettingItem();
			item_jp_day_drive_light=new SettingItem();
			item_jp_turn_assist=new SettingItem();
			item_jp_boot_wiper_auto_light=new SettingItem();
			item_jp_boot_auto_swim_light=new SettingItem();
			item_jp_sound_horn = new SettingItem();
			item_jp_fast_lights = new SettingItem();
			item_jp_rear_mirror=new SettingItem();
			item_jp_light_sensity=new SettingItem();
			item_jp_lock_boot_light=new SettingItem();
			item_jp_auto_door_lock=new SettingItem();
			item_jp_run_auto_lock=new SettingItem();
			item_jp_lev_car_auto_unlock=new SettingItem();
			item_jp_atmosphere_light=new SettingItem();
			item_jp_press_key_unlock=new SettingItem();
			item_jp_no_keyin=new SettingItem();
			item_jp_smart_key_priv=new SettingItem();
			item_jp_elec_rear_door_w=new SettingItem();
			item_jp_door_warn=new SettingItem();
			item_jp_sound_w_lock=new SettingItem();
			item_jp_sound_w_lock_2=new SettingItem();
			item_jp_remote_boot=new SettingItem();
			item_jp_remote_unlock=new SettingItem();
			item_jp_engine_light_close_delay=new SettingItem();
			item_jp_engine_close_power_delay=new SettingItem();
			item_jp_engine_off_door_close_delay = new SettingItem();
			item_jp_chair_easy_out=new SettingItem();
			item_jp_car_auto_chair_heat=new SettingItem();
			item_jp_remote_boot_sound=new SettingItem();
			item_jp_radar_park=new SettingItem();
			item_jp_front_parks_volumn=new SettingItem();
			item_jp_rear_parks_volumn=new SettingItem();
			item_jp_bk_lean_mirror=new SettingItem();
			item_jp_radar_park_assist=new SettingItem();
			item_jp_park_v_park_dynamic_line=new SettingItem();
			item_jp_park_v_park_static_line=new SettingItem();
			item_jp_rear_radar_park=new SettingItem();
			item_jp_auto_brake=new SettingItem();
			item_jp_auto_park_brake=new SettingItem();
			item_jp_lamp_boot_assist=new SettingItem();
			item_jp_front_crash_warm=new SettingItem();
			item_jp_front_crash_warm_2=new SettingItem();
			item_jp_front_crash_w_auto_park=new SettingItem();
			item_jp_line_depart_warn=new SettingItem();
			item_jp_line_deepart_correct=new SettingItem();
			item_jp_blind_warn=new SettingItem();
			item_jp_wiper_rainfull=new SettingItem();
//			item_jp_jp_compass_pc=new SettingItem();
//			item_jp_compass_correct=new SettingItem();
			item_jp_manual_brake=new SettingItem();
			item_jp_auto_park=new SettingItem();
			item_jp_services_mode=new SettingItem();
			item_jp_on_off_auto_hang=new SettingItem();
			item_jp_disp_hang_info=new SettingItem();
			item_jp_tire_top_mode=new SettingItem();
			item_jp_transport=new SettingItem();
			item_jp_tire_correct_mode=new SettingItem();
			item_jp_assist_turn=new SettingItem();
			item_jp_change_pick=new SettingItem();
			item_jp_welcome_light=new SettingItem();
			item_jp_turn_light=new SettingItem();
			item_jp_inner_atmosphere=new SettingItem();
			item_jp_front_light_sensor=new SettingItem();
			item_jp_unlock_on_light=new SettingItem();
			item_jp_turn_assist_light=new SettingItem();
			item_jp_tpms_assist=new SettingItem();
			item_jp_rear_mirror_fold=new SettingItem();
			item_jp_car_type=new SettingItem();
			item_jp_beep_ctrl=new SettingItem();
			item_jp_big_light_delay=new SettingItem();
			item_jp_warn_auto_brake=new SettingItem();
			item_jp_move_turn_light=new SettingItem();
			item_jp_remote_close_win=new SettingItem();
			item_jp_auto_elec_rear_door=new SettingItem();
			item_jp_crash_level=new SettingItem();
			item_jp_rear_parks_brake=new SettingItem();
			item_jp_parkview_park_delay=new SettingItem();
			item_jp_traffic_sign = new SettingItem();
			item_jp_lane_management = new SettingItem();
			item_jp_vibration_strength = new SettingItem();
			item_jp_speed_zone = new SettingItem();
			item_jp_distance_warning = new SettingItem();
			item_jp_droswy_driver_alert = new SettingItem();
			item_headrest_fold = new SettingItem();
			//menu实例化
			settingList_display=new ArrayList<ISettingItem>();
			menuSetting_display =new MenuItem();
			settingList_pc=new ArrayList<ISettingItem>();
			menuSetting_pc =new MenuItem();
			settingList_cc=new ArrayList<ISettingItem>();
			menuSetting_cc =new MenuItem();
			settingList_car_light=new ArrayList<ISettingItem>();
			menuSetting_car_light =new MenuItem();
			List_door_lock=new ArrayList<ISettingItem>();
			menuSetting_door_lock =new MenuItem();
			settingList_engine_close=new ArrayList<ISettingItem>();
			menuSetting_engine_close =new MenuItem();
			settingList_save_assist=new ArrayList<ISettingItem>();
			menuSetting_save_assist =new MenuItem();
			settingList_park=new ArrayList<ISettingItem>();
			menuSetting_park =new MenuItem();
			settingList_hang=new ArrayList<ISettingItem>();
			menuSetting_hang =new MenuItem();
			settingList_Type=new ArrayList<ISettingItem>();
			menuSetting_Type =new MenuItem();
			settingList_InflatableAssist = new ArrayList<>();
			menuSetting_InflatableAssist = new MenuItem();
			settingList_AUX = new ArrayList<>();
			menuSetting_AUX = new MenuItem();
			item_jp_fuel_saving_panel = new SettingItem();
		}
//		item_Language.setItemTitle(getStr(R.string.hw_gm_private_language));
//		item_Language.setItemDialogStr(str_language);
		item_reset.setItemTitle(getStr(R.string.raise_hd_default_all));
		item_reset.setItemDialogStr(str_reset);
		item_reset.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		item_COMPASS_ADJUST.setItemTitle(getStr(R.string.COMPASS_ADJUST));
		item_COMPASS_ADJUST.setItemDialogStr(str_compass_adj);

		item_compass_deviation.setItemTitle(getStr(R.string.str_compass_deviation));
		item_compass_deviation.setItemDialogStr(str_compass_deviation);

		item_jp_unit.setItemTitle(getStr(R.string.bnr_jp_unit));
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L){
			item_jp_unit.setItemDialogStr(str_jp_unit_renegade);
		}else {
			item_jp_unit.setItemDialogStr(str_jp_unit);
		}

		item_jp_trip.setItemTitle(getStr(R.string.bnr_jp_trip));
		item_jp_trip.setItemDialogStr(str_jp_trip);

		item_jp_temp.setItemTitle(getStr(R.string.bnr_jp_temp));
		item_jp_temp.setItemDialogStr(str_jp_temp);

		item_jp_oil.setItemTitle(getStr(R.string.bnr_jp_oil));
		item_jp_oil.setItemDialogStr(str_jp_oil);

		item_jp_speed_unit.setItemTitle(getStr(R.string.bnr_jp_speed_unit));
		item_jp_speed_unit.setItemDialogStr(str_jp_speed_unit);

		item_jp_unit_tpms.setItemTitle(getStr(R.string.bnr_jp_unit_tpms));
		item_jp_unit_tpms.setItemDialogStr(str_jp_unit_tpms);

		item_jp_press.setItemTitle(getStr(R.string.bnr_jp_press));
		item_jp_press.setItemDialogStr(str_jp_press);

		item_jp_light_close_delay.setItemTitle(getStr(R.string.bnr_jp_light_close_delay));
		item_jp_light_close_delay.setItemDialogStr(str_jp_light_close_delay);

		item_jp_near_light_on.setItemTitle(getStr(R.string.bnr_jp_near_light_on));
		item_jp_near_light_on.setItemDialogStr(str_jp_near_light_on);

		item_jp_lock_light_twinkle.setItemTitle(getStr(R.string.bnr_jp_lock_light_twinkle));
		item_jp_lock_light_twinkle.setItemDialogStr(str_jp_lock_light_twinkle);

		item_jp_day_drive_light.setItemTitle(getStr(R.string.bnr_jp_day_drive_light));
		item_jp_day_drive_light.setItemDialogStr(str_jp_day_drive_light);

		item_jp_turn_assist.setItemTitle(getStr(R.string.bnr_jp_turn_assist));
		item_jp_turn_assist.setItemDialogStr(str_jp_turn_assist);

		item_jp_boot_wiper_auto_light.setItemTitle(getStr(R.string.bnr_jp_boot_wiper_auto_light));
		item_jp_boot_wiper_auto_light.setItemDialogStr(str_jp_boot_wiper_auto_light);

		item_jp_boot_auto_swim_light.setItemTitle(getStr(R.string.bnr_jp_boot_auto_swim_light));
		item_jp_boot_auto_swim_light.setItemDialogStr(str_jp_boot_auto_swim_light);

		item_jp_fast_lights.setItemTitle(getStr(R.string.str_flash_lights_with_lower));
		item_jp_fast_lights.setItemDialogStr(item_jp_Fast_Lights_Tips);

		item_jp_sound_horn.setItemTitle(getStr(R.string.str_sound_horn_with_lower));
		item_jp_sound_horn.setItemDialogStr(item_jp_Sound_Horn_Tips);

		item_jp_rear_mirror.setItemTitle(getStr(R.string.bnr_jp_rear_mirror));
		item_jp_rear_mirror.setItemDialogStr(str_jp_rear_mirror);

		item_jp_light_sensity.setItemTitle(getStr(R.string.bnr_jp_light_sensity));
		item_jp_light_sensity.setItemDialogStr(str_jp_light_sensity);

		item_jp_lock_boot_light.setItemTitle(getStr(R.string.bnr_jp_lock_boot_light));
		item_jp_lock_boot_light.setItemDialogStr(str_jp_lock_boot_light);

		item_jp_auto_door_lock.setItemTitle(getStr(R.string.bnr_jp_auto_door_lock));
		item_jp_auto_door_lock.setItemDialogStr(str_jp_auto_door_lock);

		item_jp_run_auto_lock.setItemTitle(getStr(R.string.bnr_jp_run_auto_lock));
		item_jp_run_auto_lock.setItemDialogStr(str_jp_run_auto_lock);

		item_jp_lev_car_auto_unlock.setItemTitle(getStr(R.string.bnr_jp_lev_car_auto_unlock));
		item_jp_lev_car_auto_unlock.setItemDialogStr(str_jp_lev_car_auto_unlock);

		item_jp_fuel_saving_panel.setItemTitle(getStr(R.string.str_fuel_saving_panel));
		item_jp_fuel_saving_panel.setItemDialogStr(str_jp_fuel_saving_panel);

		item_headrest_fold.setItemTitle(getStr(R.string.headrest_control));
		item_headrest_fold.setItemDialogStr(str_jp_headrest_fold);

		item_clear_tripA.setItemTitle(getStr(R.string.str_clear_trip_a_information));
		item_clear_tripA.setItemDialogStr(str_clear_tripA);

		item_clear_tripB.setItemTitle(getStr(R.string.str_clear_trip_b_information));
		item_clear_tripB.setItemDialogStr(str_clear_tripB);

		item_jp_press_key_unlock.setItemTitle(getStr(R.string.bnr_jp_press_key_unlock));
		item_jp_press_key_unlock.setItemDialogStr(str_jp_press_key_unlock);

		item_jp_no_keyin.setItemTitle(getStr(R.string.bnr_jp_no_keyin));
		item_jp_no_keyin.setItemDialogStr(str_jp_no_keyin);

		item_jp_smart_key_priv.setItemTitle(getStr(R.string.bnr_jp_smart_key_priv));
		item_jp_smart_key_priv.setItemDialogStr(str_jp_smart_key_priv);

		item_jp_elec_rear_door_w.setItemTitle(getStr(R.string.bnr_jp_elec_rear_door_w));
		item_jp_elec_rear_door_w.setItemDialogStr(str_jp_elec_rear_door_w);

		item_jp_door_warn.setItemTitle(getStr(R.string.bnr_jp_door_warn));
		item_jp_door_warn.setItemDialogStr(str_jp_door_warn);



		//锁定时发出提示音
		item_jp_sound_w_lock.setItemTitle(getStr(R.string.bnr_jp_sound_w_lock));
		item_jp_sound_w_lock.setItemDialogStr(str_jp_sound_w_lock);
		//锁车时发出提示音
		item_jp_sound_w_lock_2.setItemTitle(getStr(R.string.bnr_jp_sound_w_lock_2));
		item_jp_sound_w_lock_2.setItemDialogStr(str_jp_sound_w_lock_2);

		item_jp_remote_boot.setItemTitle(getStr(R.string.bnr_jp_remote_boot));
		item_jp_remote_boot.setItemDialogStr(str_jp_remote_boot);

		item_jp_remote_unlock.setItemTitle(getStr(R.string.bnr_jp_remote_unlock));
		item_jp_remote_unlock.setItemDialogStr(str_jp_remote_unlock);

		item_jp_engine_light_close_delay.setItemTitle(getStr(R.string.bnr_jp_engine_light_close_delay));
		item_jp_engine_light_close_delay.setItemDialogStr(str_jp_engine_light_close_delay);

		item_jp_engine_close_power_delay.setItemTitle(getStr(R.string.bnr_jp_engine_close_power_delay));
		item_jp_engine_close_power_delay.setItemDialogStr(str_jp_engine_close_power_delay);

		item_jp_engine_off_door_close_delay.setItemTitle(getStr(R.string.engine_off_door_close_delay));
		item_jp_engine_off_door_close_delay.setItemDialogStr(str_jp_engine_off_door_close_delay);

		item_jp_chair_easy_out.setItemTitle(getStr(R.string.bnr_jp_chair_easy_out));
		item_jp_chair_easy_out.setItemDialogStr(str_jp_chair_easy_out);

		item_jp_car_auto_chair_heat.setItemTitle(getStr(R.string.bnr_jp_car_auto_chair_heat));
		item_jp_car_auto_chair_heat.setItemDialogStr(str_jp_car_auto_chair_heat);

		item_jp_remote_boot_sound.setItemTitle(getStr(R.string.bnr_jp_remote_boot_sound));
		item_jp_remote_boot_sound.setItemDialogStr(str_jp_remote_boot_sound);

		item_jp_radar_park.setItemTitle(getStr(R.string.bnr_jp_radar_park));
		item_jp_radar_park.setItemDialogStr(str_jp_radar_park);

		item_jp_front_parks_volumn.setItemTitle(getStr(R.string.bnr_jp_front_parks_volumn));
		item_jp_front_parks_volumn.setItemDialogStr(str_jp_front_parks_volumn);

		item_jp_rear_parks_volumn.setItemTitle(getStr(R.string.bnr_jp_rear_parks_volumn));
		item_jp_rear_parks_volumn.setItemDialogStr(str_jp_rear_parks_volumn);

		item_jp_bk_lean_mirror.setItemTitle(getStr(R.string.bnr_jp_bk_lean_mirror));
		item_jp_bk_lean_mirror.setItemDialogStr(str_jp_bk_lean_mirror);

		item_jp_radar_park_assist.setItemTitle(getStr(R.string.bnr_jp_radar_park_assist));
		item_jp_radar_park_assist.setItemDialogStr(str_jp_radar_park_assist);

		item_jp_park_v_park_dynamic_line.setItemTitle(getStr(R.string.bnr_jp_park_v_park_dynamic_line));
		item_jp_park_v_park_dynamic_line.setItemDialogStr(str_jp_park_v_park_dynamic_line);

		item_jp_park_v_park_static_line.setItemTitle(getStr(R.string.bnr_jp_park_v_park_static_line));
		item_jp_park_v_park_static_line.setItemDialogStr(str_jp_park_v_park_static_line);

		item_traffic_sign.setItemTitle(getStr(R.string.traffic_sign_assist));
		item_traffic_sign.setItemDialogStr(str_traffic_sign);

		item_jp_rear_radar_park.setItemTitle(getStr(R.string.bnr_jp_rear_radar_park));
		item_jp_rear_radar_park.setItemDialogStr(str_jp_rear_radar_park);

		item_jp_auto_brake.setItemTitle(getStr(R.string.bnr_jp_auto_brake));
		item_jp_auto_brake.setItemDialogStr(str_jp_auto_brake);
		item_jp_auto_brake.setItemType(MyContants.SETTING_ITEM_TYPE_SINGLE);

		item_jp_parkview_park_delay.setItemTitle(getStr(R.string.Jeep_ImageParkingDelay));
		item_jp_parkview_park_delay.setItemDialogStr(str0x61);

		item_jp_auto_park_brake.setItemTitle(getStr(R.string.bnr_jp_auto_park_brake));
		item_jp_auto_park_brake.setItemDialogStr(str_jp_auto_park_brake);

		item_jp_lamp_boot_assist.setItemTitle(getStr(R.string.bnr_jp_lamp_boot_assist));
		item_jp_lamp_boot_assist.setItemDialogStr(str_jp_lamp_boot_assist);

		item_jp_front_crash_warm.setItemTitle(getStr(R.string.bnr_jp_front_crash_warm)+getStr(R.string.carset_high));
		item_jp_front_crash_warm.setItemDialogStr(str_jp_front_crash_warm);

		item_jp_front_crash_warm_2.setItemTitle(getStr(R.string.bnr_jp_front_crash_warm));
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L
		){
			item_jp_front_crash_warm_2.setItemDialogStr(str_jp_front_crash_warm_2_other);
		}else {
			item_jp_front_crash_warm_2.setItemDialogStr(str_jp_front_crash_warm_2);
		}

		item_jp_front_crash_w_auto_park.setItemTitle(getStr(R.string.bnr_jp_front_crash_w_auto_park));
		item_jp_front_crash_w_auto_park.setItemDialogStr(str_jp_front_crash_w_auto_park);

		item_jp_line_depart_warn.setItemTitle(getStr(R.string.bnr_jp_line_depart_warn));
		item_jp_line_depart_warn.setItemDialogStr(str_jp_line_depart_warn);

		item_jp_line_deepart_correct.setItemTitle(getStr(R.string.bnr_jp_line_deepart_correct));
		item_jp_line_deepart_correct.setItemDialogStr(str_jp_line_deepart_correct);

		item_jp_blind_warn.setItemTitle(getStr(R.string.bnr_jp_blind_warn));
		item_jp_blind_warn.setItemDialogStr(str_jp_blind_warn);

		item_jp_wiper_rainfull.setItemTitle(getStr(R.string.bnr_jp_wiper_rainfull));
		item_jp_wiper_rainfull.setItemDialogStr(str_jp_wiper_rainfull);

		item_jp_aero_mode.setItemTitle(getStr(R.string.str_aero_mode));
		item_jp_aero_mode.setItemDialogStr(item_jp_aero_mode_tip);

		if (item_jp_manual_brake.getItemTitle().equals("null")) {
			item_jp_manual_brake.setItemTitle(getStr(R.string.bnr_jp_brake_title));
			item_jp_manual_brake.setItemDialogStr(str_jp_manual_brake);
			item_jp_manual_brake.setValueVisible(false);
		}

		item_jp_auto_park.setItemTitle(getStr(R.string.bnr_jp_auto_park));
		item_jp_auto_park.setItemDialogStr(str_jp_auto_park);

		item_jp_services_mode.setItemTitle(getStr(R.string.bnr_jp_services_mode));
		item_jp_services_mode.setItemDialogStr(str_jp_services_mode);

		item_jp_on_off_auto_hang.setItemTitle(getStr(R.string.bnr_jp_on_off_auto_hang));
		item_jp_on_off_auto_hang.setItemDialogStr(str_jp_on_off_auto_hang);

		item_jp_disp_hang_info.setItemTitle(getStr(R.string.bnr_jp_disp_hang_info));
		item_jp_disp_hang_info.setItemDialogStr(str_jp_disp_hang_info);

		item_jp_tire_top_mode.setItemTitle(getStr(R.string.bnr_jp_tire_top_mode));
		item_jp_tire_top_mode.setItemDialogStr(str_jp_tire_top_mode);

		item_jp_transport.setItemTitle(getStr(R.string.bnr_jp_transport));
		item_jp_transport.setItemDialogStr(str_jp_transport);

		item_jp_tire_correct_mode.setItemTitle(getStr(R.string.bnr_jp_tire_correct_mode));
		item_jp_tire_correct_mode.setItemDialogStr(str_jp_tire_correct_mode);

		item_jp_assist_turn.setItemTitle(getStr(R.string.bnr_jp_assist_turn));
		item_jp_assist_turn.setItemDialogStr(str_jp_assist_turn);

		item_jp_change_pick.setItemTitle(getStr(R.string.bnr_jp_change_pick));
		item_jp_change_pick.setItemDialogStr(str_jp_change_pick);

		item_jp_welcome_light.setItemTitle(getStr(R.string.bnr_jp_welcome_light));
		item_jp_welcome_light.setItemDialogStr(str_jp_welcome_light);

		item_jp_turn_light.setItemTitle(getStr(R.string.bnr_jp_turn_light));
		item_jp_turn_light.setItemDialogStr(str_jp_turn_light);

		item_jp_inner_atmosphere.setItemTitle(getStr(R.string.bnr_jp_inner_atmosphere));
		item_jp_inner_atmosphere.setItemDialogStr(str_jp_inner_atmosphere);

		item_jp_front_light_sensor.setItemTitle(getStr(R.string.bnr_jp_front_light_sensor));
		item_jp_front_light_sensor.setItemDialogStr(str_jp_front_light_sensor);

		item_jp_unlock_on_light.setItemTitle(getStr(R.string.bnr_jp_unlock_on_light));
		item_jp_unlock_on_light.setItemDialogStr(str_jp_unlock_on_light);

		item_jp_turn_assist_light.setItemTitle(getStr(R.string.bnr_jp_turn_assist_light));
		item_jp_turn_assist_light.setItemDialogStr(str_jp_turn_assist_light);

		item_headlight_angle_adjustment.setItemTitle(getStr(R.string.str_headlight_angle_adjustment));
		item_headlight_angle_adjustment.setItemDialogStr(str_headlight_angle_adjustment);

		item_jp_tpms_assist.setItemTitle(getStr(R.string.bnr_jp_tpms_assist));
		item_jp_tpms_assist.setItemDialogStr(str_jp_tpms_assist);

		item_jp_rear_mirror_fold.setItemTitle(getStr(R.string.bnr_jp_rear_mirror_fold));
		item_jp_rear_mirror_fold.setItemDialogStr(str_jp_rear_mirror_fold);

		item_jp_car_type.setItemTitle(getStr(R.string.bnr_jp_car_type));
		item_jp_car_type.setItemDialogStr(str_jp_car_type);
		item_jp_car_type.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

		item_jp_beep_ctrl.setItemTitle(getStr(R.string.bnr_jp_beep_ctrl));
		item_jp_beep_ctrl.setItemDialogStr(str_jp_beep_ctrl);

		item_jp_big_light_delay.setItemTitle(getStr(R.string.bnr_jp_big_light_delay));
		item_jp_big_light_delay.setItemDialogStr(str_jp_big_light_delay);
//		item_jp_big_light_delay.setItemType(MyContants.SETTING_MULTI_ONLY_CALLBACK);

		item_jp_warn_auto_brake.setItemTitle(getStr(R.string.bnr_jp_warn_auto_brake));
		item_jp_warn_auto_brake.setItemDialogStr(str_jp_warn_auto_brake);

		item_jp_move_turn_light.setItemTitle(getStr(R.string.bnr_jp_move_turn_light));
		item_jp_move_turn_light.setItemDialogStr(str_jp_move_turn_light);

		item_jp_remote_close_win.setItemTitle(getStr(R.string.bnr_jp_remote_close_win));
		item_jp_remote_close_win.setItemDialogStr(str_jp_remote_close_win);

		item_jp_auto_elec_rear_door.setItemTitle(getStr(R.string.bnr_jp_auto_elec_rear_door));
		item_jp_auto_elec_rear_door.setItemDialogStr(str_jp_auto_elec_rear_door);

		item_jp_crash_level.setItemTitle(getStr(R.string.bnr_jp_crash_level));
		item_jp_crash_level.setItemDialogStr(str_jp_jp_crash_level);

		item_jp_rear_parks_brake.setItemTitle(getStr(R.string.bnr_jp_rear_parks_brake));
		item_jp_rear_parks_brake.setItemDialogStr(str_jp_rear_parks_brake);

		//
		itemSOS.setItemTitle("SOS");
		itemSOS.setItemDialogStr(strSOS);
		itemASSIST.setItemTitle("ASSIST");
		itemASSIST.setItemDialogStr(strASSIST);
		itemLanguageOversea.setItemTitle(getStr(R.string.hw_gm_private_language));
		itemLanguageOversea.setItemDialogStr(strLanguageOS);

		itemLaunchControl.setItemTitle(getStr(R.string.jp_LauncherControl));
		itemLaunchControl.setItemDialogStr(strLaunchControl);
		itemActivateLC.setItemTitle(getStr(R.string.jp_ActivateLC));
		itemActivateLC.setItemDialogStr(strActivateLC);
		itemEngineTrans.setItemTitle(getStr(R.string.jp_EngineTrans));
		itemEngineTrans.setItemDialogStr(strEngineTrans);
		itemPaddle.setItemTitle(getStr(R.string.jp_Paddle));
		itemPaddle.setItemDialogStr(strPaddle);
		itemTraction.setItemTitle(getStr(R.string.jp_Traction));
		itemTraction.setItemDialogStr(strTraction);
		itemSteering.setItemTitle(getStr(R.string.jp_Steering));
		itemSteering.setItemDialogStr(strSteering);
		itemSetMode.setItemTitle(getStr(R.string.set_mode));
		itemSetMode.setItemDialogStr(strSetMode);

		itemRadarSwitch.setItemTitle(getStr(R.string.jp_radar_switch));
		itemRadarSwitch.setItemDialogStr(strRadarSwitch);
		itemRadarSwitch.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		itemAutoStartStop.setItemTitle(getStr(R.string.jp_auto_start_stop));
		itemAutoStartStop.setItemDialogStr(strAutoStartStop);
		itemAutoStartStop.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		itemEcoControl.setItemTitle(getStr(R.string.jp_eco_control));
		itemEcoControl.setItemDialogStr(strEcoControl);
		itemEcoControl.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		itemSportControl.setItemTitle(getStr(R.string.jp_sport_control));
		itemSportControl.setItemDialogStr(strSportControl);
		itemSportControl.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		itemAvoidSlide.setItemTitle(getStr(R.string.jp_avoid_slide));
		itemAvoidSlide.setItemDialogStr(strAvoidSlide);
		itemAvoidSlide.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		itemSteerKeep.setItemTitle(getStr(R.string.jp_steer_keep));
		itemSteerKeep.setItemDialogStr(strSteerKeep);
		itemSteerKeep.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		itemWayWrong.setItemTitle(getStr(R.string.jp_way_wrong));
		itemWayWrong.setItemDialogStr(strWayWrong);
		itemWayWrong.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		itemAvoidCrash.setItemTitle(getStr(R.string.jp_avoid_crash));
		itemAvoidCrash.setItemDialogStr(strAvoidCrash);
		itemAvoidCrash.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		itemSteepSlowDown.setItemTitle(getStr(R.string.str_steep_slope_slow_down));
		itemSteepSlowDown.setItemType(MyContants.SETTING_NO_DIALOG_CALLBACK);

		item_jp_traffic_sign.setItemTitle(getStr(R.string.str_traffic_assist_warning));
		item_jp_traffic_sign.setItemDialogStr(str_jp_traffic_sign_tip);

		item_jp_lane_management.setItemTitle(getStr(R.string.str_lane_management));
		item_jp_lane_management.setItemDialogStr(str_jp_lane_management);

		item_jp_vibration_strength.setItemTitle(getStr(R.string.str_vibration_strength));
		item_jp_vibration_strength.setItemDialogStr(str_vibration_strength);

		item_jp_speed_zone.setItemTitle(getStr(R.string.str_new_speed_zone));
		item_jp_speed_zone.setItemDialogStr(str_new_speed);

		item_jp_distance_warning.setItemTitle(getStr(R.string.str_side_distance_warn));
		item_jp_distance_warning.setItemDialogStr(str_side_distance);

		item_jp_droswy_driver_alert.setItemTitle(getStr(R.string.str_droswy_driver_alert));
		item_jp_droswy_driver_alert.setItemDialogStr(str_droswy_driver);

		int type=  (Integer) mSharedPreferencesUtil.get("type_jeep", 0);
		if(type==0) {
			item_jp_car_type.setItemIndex(0);
		}else if(type==1) {
			item_jp_car_type.setItemIndex(1);
		}

		item_0x3A.setItemTitle(getStr(R.string.inflatable_assist_settings));
		item_0x3A.setItemDialogStr(str_0x3A);

		item_0x3B.setItemIndex(0);
		item_0x3B.setShowValue("0");
		item_0x3B.setItemTitle(getStr(R.string.front_tire_inflation_assist_warning_settings));
		item_0x3B.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_0x3B.setItemIndexMin(0);
		item_0x3B.setItemIndexMax(255);
		item_0x3C.setItemIndex(0);
		item_0x3C.setShowValue("0");
		item_0x3C.setItemTitle(getStr(R.string.rear_tire_inflation_assist_warning_settings));
		item_0x3C.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		item_0x3C.setItemIndexMin(0);
		item_0x3C.setItemIndexMax(255);
		item_0xC1_type.setItemTitle(getStr(R.string.str_key_aux)+"1 "+getStr(R.string.type));
		item_0xC1_type.setItemDialogStr(str_0xC1_type);
		item_0xC1_powerSource.setItemTitle(getStr(R.string.str_key_aux)+"1 "+getStr(R.string.power_source));
		item_0xC1_powerSource.setItemDialogStr(str_0xC1_powerSource);
		item_0xC1_status.setItemTitle(getStr(R.string.str_key_aux)+"1 "+getStr(R.string.recalled_last_state));
		item_0xC1_status.setItemDialogStr(str_0xC1_status);

		item_0xC2_type.setItemTitle(getStr(R.string.str_key_aux)+"2 "+getStr(R.string.type));
		item_0xC2_type.setItemDialogStr(str_0xC2_type);
		item_0xC2_powerSource.setItemTitle(getStr(R.string.str_key_aux)+"2 "+getStr(R.string.power_source));
		item_0xC2_powerSource.setItemDialogStr(str_0xC2_powerSource);
		item_0xC2_status.setItemTitle(getStr(R.string.str_key_aux)+"2 "+getStr(R.string.recalled_last_state));
		item_0xC2_status.setItemDialogStr(str_0xC2_status);

		item_0xC3_type.setItemTitle(getStr(R.string.str_key_aux)+"3 "+getStr(R.string.type));
		item_0xC3_type.setItemDialogStr(str_0xC3_type);
		item_0xC3_powerSource.setItemTitle(getStr(R.string.str_key_aux)+"3 "+getStr(R.string.power_source));
		item_0xC3_powerSource.setItemDialogStr(str_0xC3_powerSource);
		item_0xC3_status.setItemTitle(getStr(R.string.str_key_aux)+"3 "+getStr(R.string.recalled_last_state));
		item_0xC3_status.setItemDialogStr(str_0xC3_status);

		item_0xC4_type.setItemTitle(getStr(R.string.str_key_aux)+"4 "+getStr(R.string.type));
		item_0xC4_type.setItemDialogStr(str_0xC4_type);
		item_0xC4_powerSource.setItemTitle(getStr(R.string.str_key_aux)+"4 "+getStr(R.string.power_source));
		item_0xC4_powerSource.setItemDialogStr(str_0xC4_powerSource);
		item_0xC4_status.setItemTitle(getStr(R.string.str_key_aux)+"4 "+getStr(R.string.recalled_last_state));
		item_0xC4_status.setItemDialogStr(str_0xC4_status);



		item_0xC603.setItemTitle(getStr(R.string.str_screen_size_set));
		String[][] str_0xC603 = {
				{getStr(R.string.str_set_default),"1","2","3","4","5"},
				{"", "", "", "", "", "", }
		};
		item_0xC603.setItemDialogStr(str_0xC603);

		item_0xC605.setItemTitle(getStr(R.string.str_ahd_mode_setting));
		String[][] str_0xC605 = {
				{getStr(R.string.str_center_display),getStr(R.string.str_full_screen_display)},
				{"", ""}
		};
		item_0xC605.setItemDialogStr(str_0xC605);

		item_0xC606.setItemTitle(getStr(R.string.str_ahd_resolution_setting));
		String[][] str_0xC606 = {
				{"1920x1080@30Hz", "1920x1080@25Hz","1280x720@30HZ","1280x720@25HZ"},
				{"", "","", ""}
		};
		item_0xC606.setItemDialogStr(str_0xC606);

		item_0xC607.setItemTitle(getStr(R.string.str_ahd_horizontal_value));
		item_0xC607.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		String str07 = (String) mSharedPreferencesUtil.get("raise_ahd_horizontal", "+0");
		item_0xC607.setShowValue(str07);

		item_0xC608.setItemTitle(getStr(R.string.str_ahd_vertical_value));
		item_0xC608.setItemType(MyContants.SETTING_ITEM_TYPE_DIALOG_LEFT_RIGHT);
		String str08 = (String) mSharedPreferencesUtil.get("raise_ahd_vertical", "+0");
		item_0xC608.setShowValue(str08);

		/**=====协议0x97控制命令,车型编号分类================================================*/
		if(AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1 == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1_L == CanApp.getCanBusType()) {
			//①15-18款自由光
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_lamp_boot_assist);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_static_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_auto_brake);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_auto_park_brake);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_depart_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_deepart_correct);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_blind_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_crash_warm);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			//车灯
			settingList_car_light.clear();
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_near_light_on);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_wiper_auto_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_day_drive_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_auto_swim_light);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			//车门和锁
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_door_lock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_door_warn);
			menuSetting_door_lock.setMenuTitle(getStr(R.string.car_door_and_key));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
			//发动机关闭选项
			settingList_engine_close.clear();
			settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_engine_close_power_delay);
			menuSetting_engine_close.setMenuTitle(getStr(R.string.bnr_jp_engine_close));
			menuSetting_engine_close.setSettingItem(settingList_engine_close);
			allMenu = addToMenu(allMenu, menuSetting_engine_close);
			//其他设置
			settingList_display.clear();
			settingList_display = addToSettingItem(settingList_display, itemLanguageOversea);
			settingList_display = addToSettingItem(settingList_display, item_jp_car_auto_chair_heat);
			settingList_display = addToSettingItem(settingList_display, item_reset);
			settingList_display = addToSettingItem(settingList_display, item_COMPASS_ADJUST);
			settingList_display = addToSettingItem(settingList_display, item_compass_deviation);
			settingList_display = addToSettingItem(settingList_display, item_jp_temp);
			//指南针校准和指南针偏离值没做
			settingList_display = addToSettingItem(settingList_display, item_jp_beep_ctrl);
			settingList_display = addToSettingItem(settingList_display, item_headrest_fold);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripA);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripB);
			//单位设置(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_unit);
			//雨刮和镜子(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_wiper_rainfull);
			settingList_display = addToSettingItem(settingList_display, item_jp_rear_mirror);
			menuSetting_display.setMenuTitle(getStr(R.string.str_other_setting));
			menuSetting_display.setSettingItem(settingList_display);
			allMenu = addToMenu(allMenu, menuSetting_display);
		}else if(AutoCanBusType.eCBT_RAISE_Jeep_Renegade == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L == CanApp.getCanBusType()){
			//②16-19款自由侠
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_traffic_sign);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_auto_park_brake);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_depart_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_deepart_correct);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_blind_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_traffic_sign);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_lane_management);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_vibration_strength);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_speed_zone);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_distance_warning);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_droswy_driver_alert);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_crash_warm_2);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_crash_level);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_warn_auto_brake);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			//车灯
			settingList_car_light.clear();
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_day_drive_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_welcome_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_inner_atmosphere);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_front_light_sensor);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_auto_swim_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_turn_assist_light);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			//车门和锁
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_door_lock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_boot_sound);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_elec_rear_door);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock_2);
			menuSetting_door_lock.setMenuTitle(getStr(R.string.car_door_and_key));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
			//其他设置
			settingList_display.clear();
			settingList_display = addToSettingItem(settingList_display, itemLanguageOversea);
			settingList_display = addToSettingItem(settingList_display, item_reset);
			settingList_display = addToSettingItem(settingList_display, item_jp_beep_ctrl);
			settingList_display = addToSettingItem(settingList_display, item_headrest_fold);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripA);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripB);
			settingList_display = addToSettingItem(settingList_display, item_jp_wiper_rainfull);
			settingList_display = addToSettingItem(settingList_display, item_jp_rear_mirror_fold);
			//单位设置(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_unit);
			settingList_display = addToSettingItem(settingList_display, item_jp_unit_tpms);
			settingList_display = addToSettingItem(settingList_display, item_jp_temp);
			menuSetting_display.setMenuTitle(getStr(R.string.str_other_setting));
			menuSetting_display.setSettingItem(settingList_display);
			allMenu = addToMenu(allMenu, menuSetting_display);

		}else if(AutoCanBusType.eCBT_RAISE_Jeep_Compass1 == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L == CanApp.getCanBusType()){
			//③16-20款指南者
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_traffic_sign);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_auto_park_brake);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_deepart_correct);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_parkview_park_delay);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_blind_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_vibration_strength);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_droswy_driver_alert);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_crash_warm_2);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_crash_level);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_warn_auto_brake);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			//车灯
			settingList_car_light.clear();
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_day_drive_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_welcome_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_inner_atmosphere);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_front_light_sensor);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_turn_assist_light);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			//车门和锁
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_door_lock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_boot_sound);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock_2);
			menuSetting_door_lock.setMenuTitle(getStr(R.string.car_door_and_key));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
			//其他设置,单位
			settingList_display.clear();
			settingList_display = addToSettingItem(settingList_display, itemLanguageOversea);
			settingList_display = addToSettingItem(settingList_display, item_jp_beep_ctrl);
			settingList_display = addToSettingItem(settingList_display, item_headrest_fold);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripA);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripB);
			settingList_display = addToSettingItem(settingList_display, item_jp_unit);
			settingList_display = addToSettingItem(settingList_display, item_jp_unit_tpms);
			settingList_display = addToSettingItem(settingList_display, item_jp_temp);
			settingList_display = addToSettingItem(settingList_display, item_jp_trip);
			settingList_display = addToSettingItem(settingList_display, item_jp_oil);
			settingList_display = addToSettingItem(settingList_display, item_jp_wiper_rainfull);
			menuSetting_display.setMenuTitle(getStr(R.string.str_other_setting));
			menuSetting_display.setSettingItem(settingList_display);
			allMenu = addToMenu(allMenu, menuSetting_display);
			//制动
			settingList_park.clear();
			settingList_park = addToSettingItem(settingList_park, item_jp_auto_park);
			settingList_park = addToSettingItem(settingList_park, item_jp_services_mode);
			menuSetting_park.setMenuTitle(getStr(R.string.bnr_jp_park));
			menuSetting_park.setSettingItem(settingList_park);
			allMenu = addToMenu(allMenu, menuSetting_park);
		}else if(AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander_L == CanApp.getCanBusType()){
			//④18-20款大指挥官
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_lamp_boot_assist);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_static_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_auto_brake);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_auto_park_brake);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_depart_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_deepart_correct);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_blind_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_parkview_park_delay);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_crash_warm_2);//0x81
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_crash_level);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_warn_auto_brake);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_brake);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			//车灯
			settingList_car_light.clear();
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_near_light_on);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_wiper_auto_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_day_drive_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_auto_swim_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_move_turn_light);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			//车门和锁,发动机关闭选项
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_smart_key_priv);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_boot_sound);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_elec_rear_door);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock_2);//0xA0
			List_door_lock = addToSettingItem(List_door_lock, item_jp_chair_easy_out);
			menuSetting_door_lock.setMenuTitle(getStr(R.string.car_door_and_key));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
			//其他设置
			settingList_display.clear();
			settingList_display = addToSettingItem(settingList_display, itemLanguageOversea);
			settingList_display = addToSettingItem(settingList_display, item_jp_car_auto_chair_heat);
			settingList_display = addToSettingItem(settingList_display, item_jp_beep_ctrl);
			settingList_display = addToSettingItem(settingList_display, item_headrest_fold);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripA);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripB);
			settingList_display = addToSettingItem(settingList_display, item_jp_tpms_assist);
			//单位设置(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_unit);
			settingList_display = addToSettingItem(settingList_display, item_jp_unit_tpms);
			settingList_display = addToSettingItem(settingList_display, item_jp_temp);
			settingList_display = addToSettingItem(settingList_display, item_jp_trip);
			settingList_display = addToSettingItem(settingList_display, item_jp_oil);
			settingList_display = addToSettingItem(settingList_display, item_jp_speed_unit);
			//雨刮和镜子(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_bk_lean_mirror);
			settingList_display = addToSettingItem(settingList_display, item_jp_wiper_rainfull);
			settingList_display = addToSettingItem(settingList_display, item_jp_rear_mirror_fold);
			settingList_display = addToSettingItem(settingList_display, item_jp_remote_close_win);
			menuSetting_display.setMenuTitle(getStr(R.string.str_other_setting));
			menuSetting_display.setSettingItem(settingList_display);
			allMenu = addToMenu(allMenu, menuSetting_display);
			//制动
			settingList_park.clear();
			settingList_park = addToSettingItem(settingList_park, item_jp_auto_park);
			menuSetting_park.setMenuTitle(getStr(R.string.bnr_jp_park));
			menuSetting_park.setSettingItem(settingList_park);
			allMenu = addToMenu(allMenu, menuSetting_park);
		}else if(AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee_L == CanApp.getCanBusType()){
			//⑤14-17款大切诺基
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_lamp_boot_assist);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_parkview_park_delay);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_brake);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			//车灯
			settingList_car_light.clear();
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_near_light_on);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_wiper_auto_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_auto_swim_light);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			//车门与锁
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_door_lock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock);//0x23
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_smart_key_priv);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_door_warn);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock_2);//0xA0
			menuSetting_door_lock.setMenuTitle(getStr(R.string.car_door_and_key));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
			//发动机关闭选项
			settingList_engine_close.clear();
			settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_chair_easy_out);
			settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_engine_close_power_delay);
			menuSetting_engine_close.setMenuTitle(getStr(R.string.bnr_jp_engine_close));
			menuSetting_engine_close.setSettingItem(settingList_engine_close);
			allMenu = addToMenu(allMenu, menuSetting_engine_close);
			//悬架
			settingList_hang.clear();
			settingList_hang = addToSettingItem(settingList_hang, item_jp_on_off_auto_hang);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_disp_hang_info);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_tire_top_mode);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_transport);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_tire_correct_mode);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_assist_turn);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_change_pick);
			menuSetting_hang.setMenuTitle(getStr(R.string.bnr_jp_hang));
			menuSetting_hang.setSettingItem(settingList_hang);
			allMenu = addToMenu(allMenu, menuSetting_hang);
			//其他设置
			settingList_display.clear();
			settingList_display = addToSettingItem(settingList_display, item_jp_car_auto_chair_heat);
			settingList_display = addToSettingItem(settingList_display, item_jp_beep_ctrl);
			settingList_display = addToSettingItem(settingList_display, item_headrest_fold);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripA);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripB);
			//单位设置(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_unit);
			settingList_display = addToSettingItem(settingList_display, item_jp_unit_tpms);
			settingList_display = addToSettingItem(settingList_display, item_jp_temp);
			settingList_display = addToSettingItem(settingList_display, item_jp_trip);
			settingList_display = addToSettingItem(settingList_display, item_jp_oil);
			settingList_display = addToSettingItem(settingList_display, item_jp_speed_unit);
			//雨刮和镜子(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_bk_lean_mirror);
			settingList_display = addToSettingItem(settingList_display, item_jp_wiper_rainfull);
			settingList_display = addToSettingItem(settingList_display, item_jp_rear_mirror_fold);
			menuSetting_display.setMenuTitle(getStr(R.string.str_other_setting));
			menuSetting_display.setSettingItem(settingList_display);
			allMenu = addToMenu(allMenu, menuSetting_display);
			//车辆面板控制
			settingList_cc.clear();
			settingList_cc = addToSettingItem(settingList_cc, itemRadarSwitch);
			settingList_cc = addToSettingItem(settingList_cc, itemAutoStartStop);
			settingList_cc = addToSettingItem(settingList_cc, itemEcoControl);
			settingList_cc = addToSettingItem(settingList_cc, itemSportControl);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidSlide);
			settingList_cc = addToSettingItem(settingList_cc, itemSteerKeep);
			settingList_cc = addToSettingItem(settingList_cc, itemWayWrong);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidCrash);
			settingList_cc = addToSettingItem(settingList_cc,itemSteepSlowDown);
			menuSetting_cc.setMenuTitle(getStr(R.string.jp_menu_cc));
			menuSetting_cc.setSettingItem(settingList_cc);
			allMenu = addToMenu(allMenu, menuSetting_cc);

		}else if(AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1 == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1_L == CanApp.getCanBusType()){
			//⑥18-20款牧马人
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_lamp_boot_assist);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_static_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_blind_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_parkview_park_delay);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			//车灯
			settingList_car_light.clear();
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_near_light_on);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_wiper_auto_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			//车门与锁
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_door_lock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			menuSetting_door_lock.setMenuTitle(getStr(R.string.car_door_and_key));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
			//发动机关闭选项
			settingList_engine_close.clear();
			settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_engine_close_power_delay);
			settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_engine_off_door_close_delay);
			menuSetting_engine_close.setMenuTitle(getStr(R.string.bnr_jp_engine_close));
			menuSetting_engine_close.setSettingItem(settingList_engine_close);
			allMenu = addToMenu(allMenu, menuSetting_engine_close);
			//其他设置
			settingList_display.clear();
			settingList_display = addToSettingItem(settingList_display, itemLanguageOversea);
			settingList_display = addToSettingItem(settingList_display, item_jp_beep_ctrl);
			settingList_display = addToSettingItem(settingList_display, item_headrest_fold);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripA);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripB);
			//单位设置(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_unit);
			settingList_display = addToSettingItem(settingList_display, item_jp_unit_tpms);
			settingList_display = addToSettingItem(settingList_display, item_jp_temp);
			settingList_display = addToSettingItem(settingList_display, item_jp_trip);
			settingList_display = addToSettingItem(settingList_display, item_jp_oil);
			settingList_display = addToSettingItem(settingList_display, item_jp_speed_unit);
			menuSetting_display.setMenuTitle(getStr(R.string.str_other_setting));
			menuSetting_display.setSettingItem(settingList_display);
			allMenu = addToMenu(allMenu, menuSetting_display);
			//车辆面板控制
			settingList_cc.clear();
			settingList_cc = addToSettingItem(settingList_cc, itemRadarSwitch);
			settingList_cc = addToSettingItem(settingList_cc, itemAutoStartStop);
			settingList_cc = addToSettingItem(settingList_cc, itemEcoControl);
			settingList_cc = addToSettingItem(settingList_cc, itemSportControl);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidSlide);
			settingList_cc = addToSettingItem(settingList_cc, itemSteerKeep);
			settingList_cc = addToSettingItem(settingList_cc, itemWayWrong);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidCrash);
			settingList_cc = addToSettingItem(settingList_cc,itemSteepSlowDown);
			menuSetting_cc.setMenuTitle(getStr(R.string.jp_menu_cc));
			menuSetting_cc.setSettingItem(settingList_cc);
			allMenu = addToMenu(allMenu, menuSetting_cc);

		}else if(AutoCanBusType.eCBT_RAISE_Jeep_Challenger == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_Jeep_Challenger_L == CanApp.getCanBusType()){
			//⑦挑战者(进口)
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_blind_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_lamp_boot_assist);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_parkview_park_delay);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			//车灯
			settingList_car_light.clear();
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_near_light_on);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_wiper_auto_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_day_drive_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			//车门与锁
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_boot_sound);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock_2);//0xA0
			menuSetting_door_lock.setMenuTitle(getStr(R.string.car_door_and_key));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
			//发动机关闭选项
			settingList_engine_close.clear();
			settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_engine_close_power_delay);
			menuSetting_engine_close.setMenuTitle(getStr(R.string.bnr_jp_engine_close));
			menuSetting_engine_close.setSettingItem(settingList_engine_close);
			allMenu = addToMenu(allMenu, menuSetting_engine_close);
			//其他设置
			settingList_display.clear();
			settingList_display = addToSettingItem(settingList_display, itemLanguageOversea);
			settingList_display = addToSettingItem(settingList_display, item_jp_beep_ctrl);
			settingList_display = addToSettingItem(settingList_display, item_headrest_fold);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripA);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripB);
			//单位设置(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_unit);
			settingList_display = addToSettingItem(settingList_display, item_jp_unit_tpms);
			settingList_display = addToSettingItem(settingList_display, item_jp_temp);
			settingList_display = addToSettingItem(settingList_display, item_jp_trip);
			settingList_display = addToSettingItem(settingList_display, item_jp_oil);
			settingList_display = addToSettingItem(settingList_display, item_jp_speed_unit);
			//雨刮和镜子(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_rear_mirror);
			menuSetting_display.setMenuTitle(getStr(R.string.str_other_setting));
			menuSetting_display.setSettingItem(settingList_display);
			allMenu = addToMenu(allMenu, menuSetting_display);
			//性能控制系统
			settingList_pc.clear();
			settingList_pc = addToSettingItem(settingList_pc, itemLaunchControl);
			settingList_pc = addToSettingItem(settingList_pc, itemActivateLC);
			settingList_pc = addToSettingItem(settingList_pc, itemEngineTrans);
			settingList_pc = addToSettingItem(settingList_pc, itemPaddle);
			settingList_pc = addToSettingItem(settingList_pc, itemTraction);
			settingList_pc = addToSettingItem(settingList_pc, itemSteering);
			settingList_pc = addToSettingItem(settingList_pc, itemSetMode);
			menuSetting_pc.setMenuTitle(getStr(R.string.jp_menu_ps));
			menuSetting_pc.setSettingItem(settingList_pc);
			allMenu = addToMenu(allMenu, menuSetting_pc);
			//车辆面板控制
			settingList_cc.clear();
			settingList_cc = addToSettingItem(settingList_cc, itemRadarSwitch);
			settingList_cc = addToSettingItem(settingList_cc, itemAutoStartStop);
			settingList_cc = addToSettingItem(settingList_cc, itemEcoControl);
			settingList_cc = addToSettingItem(settingList_cc, itemSportControl);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidSlide);
			settingList_cc = addToSettingItem(settingList_cc, itemSteerKeep);
			settingList_cc = addToSettingItem(settingList_cc, itemWayWrong);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidCrash);
			settingList_cc = addToSettingItem(settingList_cc,itemSteepSlowDown);
			menuSetting_cc.setMenuTitle(getStr(R.string.jp_menu_cc));
			menuSetting_cc.setSettingItem(settingList_cc);
			allMenu = addToMenu(allMenu, menuSetting_cc);

		}else if(AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2 == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2_L == CanApp.getCanBusType()){
			//⑧19-20款自由光
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_static_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_depart_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_parkview_park_delay);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_crash_warm_2);//0x81
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_crash_level);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_warn_auto_brake);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			//车灯
			settingList_car_light.clear();
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_near_light_on);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_wiper_auto_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			//车门与锁
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock);//0x23
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_boot_sound);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock_2);//0xA0
			menuSetting_door_lock.setMenuTitle(getStr(R.string.car_door_and_key));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
			//其他设置
			settingList_display.clear();
			settingList_display = addToSettingItem(settingList_display, itemLanguageOversea);
			settingList_display = addToSettingItem(settingList_display, item_jp_car_auto_chair_heat);
			settingList_display = addToSettingItem(settingList_display, item_jp_beep_ctrl);
			settingList_display = addToSettingItem(settingList_display, item_headrest_fold);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripA);
			settingList_display = addToSettingItem(settingList_save_assist, item_clear_tripB);
			//单位设置(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_unit);
			//雨刮和镜子(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_remote_close_win);
			menuSetting_display.setMenuTitle(getStr(R.string.str_other_setting));
			menuSetting_display.setSettingItem(settingList_display);
			allMenu = addToMenu(allMenu, menuSetting_display);
			//车辆面板控制
			settingList_cc.clear();
			settingList_cc = addToSettingItem(settingList_cc, itemRadarSwitch);
			settingList_cc = addToSettingItem(settingList_cc, itemAutoStartStop);
			settingList_cc = addToSettingItem(settingList_cc, itemEcoControl);
			settingList_cc = addToSettingItem(settingList_cc, itemSportControl);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidSlide);
			settingList_cc = addToSettingItem(settingList_cc, itemSteerKeep);
			settingList_cc = addToSettingItem(settingList_cc, itemWayWrong);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidCrash);
			settingList_cc = addToSettingItem(settingList_cc,itemSteepSlowDown);
			menuSetting_cc.setMenuTitle(getStr(R.string.jp_menu_cc));
			menuSetting_cc.setSettingItem(settingList_cc);
			allMenu = addToMenu(allMenu, menuSetting_cc);

		}else if(AutoCanBusType.eCBT_RAISE_Jeep_Ram == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_Jeep_Ram_L == CanApp.getCanBusType()
		||AutoCanBusType.eCBT_RAISE_Jeep_Ram_M == CanApp.getCanBusType()){
			//⑧19-20款自由光
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_static_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_parkview_park_delay);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			//车灯
			settingList_car_light.clear();
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_near_light_on);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_wiper_auto_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_auto_swim_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_fast_lights);
			settingList_car_light = addToSettingItem(settingList_car_light, item_headlight_angle_adjustment);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_sound_horn);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			//车门与锁
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_door_lock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock);//0x23
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_boot_sound);
			menuSetting_door_lock.setMenuTitle(getStr(R.string.car_door_and_key));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
			//发动机关闭选项
			settingList_engine_close.clear();
			settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_chair_easy_out);
			settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_engine_close_power_delay);
			menuSetting_engine_close.setMenuTitle(getStr(R.string.bnr_jp_engine_close));
			menuSetting_engine_close.setSettingItem(settingList_engine_close);
			allMenu = addToMenu(allMenu, menuSetting_engine_close);
			//悬挂
			settingList_hang.clear();
			settingList_hang = addToSettingItem(settingList_hang, item_jp_disp_hang_info);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_tire_top_mode);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_transport);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_assist_turn);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_change_pick);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_aero_mode);
			menuSetting_hang.setMenuTitle(getStr(R.string.bnr_jp_hang));
			menuSetting_hang.setSettingItem(settingList_hang);
			allMenu = addToMenu(allMenu, menuSetting_hang);
			//其他设置
			settingList_display.clear();
			settingList_display = addToSettingItem(settingList_display, itemLanguageOversea);
			//单位设置(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_unit);
			//雨刮和镜子(放其他设置里)
			settingList_display = addToSettingItem(settingList_display, item_jp_rear_mirror);
			settingList_display = addToSettingItem(settingList_display, item_jp_fuel_saving_panel);
			menuSetting_display.setMenuTitle(getStr(R.string.str_other_setting));
			menuSetting_display.setSettingItem(settingList_display);
			allMenu = addToMenu(allMenu, menuSetting_display);
			//车辆面板控制
			settingList_cc.clear();
			settingList_cc = addToSettingItem(settingList_cc, itemRadarSwitch);
			settingList_cc = addToSettingItem(settingList_cc, itemAutoStartStop);
			settingList_cc = addToSettingItem(settingList_cc, itemEcoControl);
			settingList_cc = addToSettingItem(settingList_cc, itemSportControl);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidSlide);
			settingList_cc = addToSettingItem(settingList_cc, itemSteerKeep);
			settingList_cc = addToSettingItem(settingList_cc, itemWayWrong);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidCrash);
			settingList_cc = addToSettingItem(settingList_cc,itemSteepSlowDown);
			menuSetting_cc.setMenuTitle(getStr(R.string.jp_menu_cc));
			menuSetting_cc.setSettingItem(settingList_cc);
			allMenu = addToMenu(allMenu, menuSetting_cc);
		}else if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander
		||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander_L){
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_traffic_sign);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_auto_park_brake);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			settingList_car_light.clear();
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_door_lock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_boot_sound);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock);
			menuSetting_door_lock.setMenuTitle(getStr(R.string.car_door_and_key));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
		} else {
			//原来的设置项
			//显示
			settingList_display.clear();
			settingList_display = addToSettingItem(settingList_display, itemLanguageOversea);
//			settingList_display=addToSettingItem(settingList_display, item_Language);
			settingList_display = addToSettingItem(settingList_display, item_jp_unit);
			settingList_display = addToSettingItem(settingList_display, item_jp_trip);
			settingList_display = addToSettingItem(settingList_display, item_jp_temp);
			settingList_display = addToSettingItem(settingList_display, item_jp_oil);
			settingList_display = addToSettingItem(settingList_display, item_jp_unit_tpms);
			settingList_display = addToSettingItem(settingList_display, item_jp_speed_unit);
			settingList_display = addToSettingItem(settingList_display, item_reset);
			settingList_display = addToSettingItem(settingList_display, itemSOS);
			settingList_display = addToSettingItem(settingList_display, itemASSIST);
//			settingList_display=addToSettingItem(settingList_display, item_jp_press);
			menuSetting_display.setMenuTitle(getStr(R.string.bnr_jp_display));
			menuSetting_display.setSettingItem(settingList_display);
			allMenu = addToMenu(allMenu, menuSetting_display);
			//性能控制系统
			settingList_pc.clear();
			settingList_pc = addToSettingItem(settingList_pc, itemLaunchControl);
			settingList_pc = addToSettingItem(settingList_pc, itemActivateLC);
			settingList_pc = addToSettingItem(settingList_pc, itemEngineTrans);
			settingList_pc = addToSettingItem(settingList_pc, itemPaddle);
			settingList_pc = addToSettingItem(settingList_pc, itemTraction);
			settingList_pc = addToSettingItem(settingList_pc, itemSteering);
			menuSetting_pc.setMenuTitle(getStr(R.string.jp_menu_ps));
			menuSetting_pc.setSettingItem(settingList_pc);
			allMenu = addToMenu(allMenu, menuSetting_pc);
			//车辆面板控制
			settingList_cc.clear();
			settingList_cc = addToSettingItem(settingList_cc, itemRadarSwitch);
			settingList_cc = addToSettingItem(settingList_cc, itemAutoStartStop);
			settingList_cc = addToSettingItem(settingList_cc, itemEcoControl);
			settingList_cc = addToSettingItem(settingList_cc, itemSportControl);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidSlide);
			settingList_cc = addToSettingItem(settingList_cc, itemSteerKeep);
			settingList_cc = addToSettingItem(settingList_cc, itemWayWrong);
			settingList_cc = addToSettingItem(settingList_cc, itemAvoidCrash);
			settingList_cc = addToSettingItem(settingList_cc,itemSteepSlowDown);
			menuSetting_cc.setMenuTitle(getStr(R.string.jp_menu_cc));
			menuSetting_cc.setSettingItem(settingList_cc);
			allMenu = addToMenu(allMenu, menuSetting_cc);
			//车灯
			settingList_car_light.clear();
//      	settingList_car_light=addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_near_light_on);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_wiper_auto_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_day_drive_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_boot_auto_swim_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_rear_mirror);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_welcome_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_turn_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_inner_atmosphere);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_front_light_sensor);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_unlock_on_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_turn_assist_light);
			settingList_car_light = addToSettingItem(settingList_car_light, item_jp_big_light_delay);
//			settingList_car_light=addToSettingItem(settingList_car_light, item_jp_turn_assist);
//			settingList_car_light=addToSettingItem(settingList_car_light, item_jp_light_sensity);
//			settingList_car_light=addToSettingItem(settingList_car_light, item_jp_lock_boot_light);
			menuSetting_car_light.setMenuTitle(getStr(R.string.bnr_jp_car_light));
			menuSetting_car_light.setSettingItem(settingList_car_light);
			allMenu = addToMenu(allMenu, menuSetting_car_light);
			//车门/锁/远程控制
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_auto_door_lock);
//			List_door_lock=addToSettingItem(List_door_lock, item_jp_run_auto_lock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_sound_w_lock_2);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_smart_key_priv);
//			List_door_lock=addToSettingItem(List_door_lock, item_jp_elec_rear_door_w);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_door_warn);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_remote_boot_sound);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_car_auto_chair_heat);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lock_light_twinkle);
//			List_door_lock=addToSettingItem(List_door_lock, item_jp_atmosphere_light);
//			List_door_lock=addToSettingItem(List_door_lock, item_jp_remote_boot);
//			List_door_lock=addToSettingItem(List_door_lock, item_jp_remote_unlock);
			menuSetting_door_lock.setMenuTitle(getStr(R.string.bnr_jp_car_door_lock));
			menuSetting_door_lock.setSettingItem(List_door_lock);
			allMenu = addToMenu(allMenu, menuSetting_door_lock);
			//发动机
			settingList_engine_close.clear();
//			settingList_engine_close=addToSettingItem(settingList_engine_close, item_jp_engine_light_close_delay);
			settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_engine_close_power_delay);
			settingList_engine_close = addToSettingItem(settingList_engine_close, item_jp_engine_off_door_close_delay);
			menuSetting_engine_close.setMenuTitle(getStr(R.string.bnr_jp_engine_close));
			menuSetting_engine_close.setSettingItem(settingList_engine_close);
			allMenu = addToMenu(allMenu, menuSetting_engine_close);
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_bk_lean_mirror);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_wiper_rainfull);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_lamp_boot_assist);
//			settingList_save_assist=addToSettingItem(settingList_save_assist, item_jp_radar_park_assist);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_dynamic_line);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_static_line);
//			settingList_save_assist=addToSettingItem(settingList_save_assist, item_jp_rear_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_auto_brake);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_auto_park_brake);
//			settingList_save_assist=addToSettingItem(settingList_save_assist, item_jp_line_depart_warn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_line_deepart_correct);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_blind_warn);
//			settingList_save_assist=addToSettingItem(settingList_save_assist, item_jp_front_crash_w_auto_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_crash_warm);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_front_crash_warm_2);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_chair_easy_out);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_tpms_assist);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_mirror_fold);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_beep_ctrl);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_headrest_fold);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_clear_tripA);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_clear_tripB);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_warn_auto_brake);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_move_turn_light);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_remote_close_win);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_auto_elec_rear_door);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_crash_level);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_brake);
			menuSetting_save_assist.setMenuTitle(getStr(R.string.bnr_jp_save_assist));
			menuSetting_save_assist.setSettingItem(settingList_save_assist);
			allMenu = addToMenu(allMenu, menuSetting_save_assist);
			//制动
			settingList_park.clear();
			//已有允许自动制动服务，制动服务删除
//			settingList_park = addToSettingItem(settingList_park, item_jp_manual_brake);
			settingList_park = addToSettingItem(settingList_park, item_jp_auto_park);
			settingList_park = addToSettingItem(settingList_park, item_jp_services_mode);
			menuSetting_park.setMenuTitle(getStr(R.string.bnr_jp_park));
			menuSetting_park.setSettingItem(settingList_park);
			allMenu = addToMenu(allMenu, menuSetting_park);
			//悬挂
			settingList_hang.clear();
			settingList_hang = addToSettingItem(settingList_hang, item_jp_on_off_auto_hang);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_disp_hang_info);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_tire_top_mode);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_transport);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_tire_correct_mode);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_assist_turn);
			settingList_hang = addToSettingItem(settingList_hang, item_jp_change_pick);
			menuSetting_hang.setMenuTitle(getStr(R.string.bnr_jp_hang));
			menuSetting_hang.setSettingItem(settingList_hang);
			allMenu = addToMenu(allMenu, menuSetting_hang);
		}
		if (AutoCanBusType.eCBT_RAISE_Dodge_14Jcuv==CanApp.getCanBusType()){
			//安全和辅助驾驶
			settingList_save_assist.clear();
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_radar_park);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_rear_parks_volumn);
			settingList_save_assist = addToSettingItem(settingList_save_assist, item_jp_park_v_park_static_line);
			settingList_car_light.clear();
      		settingList_car_light=addToSettingItem(settingList_car_light, item_jp_light_close_delay);
			settingList_car_light=addToSettingItem(settingList_car_light, item_jp_lock_light_twinkle);
			settingList_car_light=addToSettingItem(settingList_car_light, item_jp_boot_wiper_auto_light);
//车门/锁/远程控制
			List_door_lock.clear();
			List_door_lock = addToSettingItem(List_door_lock, item_jp_lev_car_auto_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_press_key_unlock);
			List_door_lock = addToSettingItem(List_door_lock, item_jp_no_keyin);
		}

		if (AutoCanBusType.eCBT_RAISE_Jeep_21_Wrangler==CanApp.getCanBusType()){
			settingList_windows=new ArrayList<>();
			menuSetting_windows=new MenuItem();
			item_lf_car_window.setItemTitle(getStr(R.string.left_front_window));
			Object[][] str_lf_win={
					{R.string.none,R.string.str_raise,R.string.str_lower},
					{"FC020100","FC020101","FC020102"}
			};
			item_lf_car_window.setItemDialogObject(str_lf_win);
			item_lf_car_window.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			item_lb_car_window.setItemTitle(getStr(R.string.left_rear_window));
			Object[][] str_lb_win={
					{R.string.none,R.string.str_raise,R.string.str_lower},
					{"FC020300","FC020301","FC020302"}
			};
			item_lb_car_window.setItemDialogObject(str_lb_win);
			item_lb_car_window.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			item_rf_car_window.setItemTitle(getStr(R.string.right_front_window));
			Object[][] str_rf_win={
					{R.string.none,R.string.str_raise,R.string.str_lower},
					{"FC020200","FC020201","FC020202"}
			};
			item_rf_car_window.setItemDialogObject(str_rf_win);
			item_rf_car_window.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			item_rb_car_window.setItemTitle(getStr(R.string.right_rear_window));
			Object[][] str_rb_win={
					{R.string.none,R.string.str_raise,R.string.str_lower},
					{"FC020400","FC020401","FC020402"}
			};
			item_rb_car_window.setItemDialogObject(str_rb_win);
			item_rb_car_window.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			item_windows_mode.setItemTitle(getStr(R.string.str_mode_adj));
			Object[][] str_mode_win={
					{R.string.normal_mode,R.string.str_auto_mode},
					{"FC020000","FC020001"}
			};
			item_windows_mode.setItemDialogObject(str_mode_win);
			item_windows_mode.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			item_rear_lock.setItemTitle(getStr(R.string.str_rear_lock));
			Object[][] str_rear_lock={
					{R.string.kmrODB_unlock,R.string.kmrODB_lock},
					{"FC020500","FC020501"}
			};
			item_rear_lock.setItemDialogObject(str_rear_lock);
			item_rear_lock.setItemType(MyContants.SETTING_ITEM_TYPE_MULTI);

			settingList_display = addToSettingItem(settingList_display, item_0xC603);
			settingList_display = addToSettingItem(settingList_display, item_0xC605);
			settingList_display = addToSettingItem(settingList_display, item_0xC606);
			settingList_display = addToSettingItem(settingList_display, item_0xC607);
			settingList_display = addToSettingItem(settingList_display, item_0xC608);


			settingList_windows= addToSettingItem(settingList_windows,item_windows_mode);
			settingList_windows= addToSettingItem(settingList_windows,item_lf_car_window);
			settingList_windows= addToSettingItem(settingList_windows,item_rf_car_window);
			settingList_windows= addToSettingItem(settingList_windows,item_lb_car_window);
			settingList_windows= addToSettingItem(settingList_windows,item_rb_car_window);
			settingList_windows= addToSettingItem(settingList_windows,item_rear_lock);
			menuSetting_windows.setMenuTitle(getStr(R.string.str_win_ctrl));
			menuSetting_windows.setSettingItem(settingList_windows);
			allMenu=addToMenu(allMenu,menuSetting_windows);
		}

		//高低配选择,所有车型都带
		settingList_Type.clear();
		if(!isCompatible()) {
			settingList_Type = addToSettingItem(settingList_Type, item_jp_car_type);
		}
		menuSetting_Type.setMenuTitle(getStr(R.string.bnr_jp_car_type));
		menuSetting_Type.setSettingItem(settingList_Type);
		allMenu = addToMenu(allMenu, menuSetting_Type);
		//充气辅助设置所有车型都带
		settingList_InflatableAssist = addToSettingItem(settingList_InflatableAssist,item_0x3A);
		settingList_InflatableAssist = addToSettingItem(settingList_InflatableAssist,item_0x3B);
		settingList_InflatableAssist = addToSettingItem(settingList_InflatableAssist,item_0x3C);
		menuSetting_InflatableAssist.setMenuTitle(getStr(R.string.inflatable_assist_settings));
		menuSetting_InflatableAssist.setSettingItem(settingList_InflatableAssist);
		allMenu = addToMenu(allMenu,menuSetting_InflatableAssist);
		//Aux
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC1_type);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC2_type);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC3_type);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC4_type);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC1_powerSource);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC2_powerSource);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC3_powerSource);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC4_powerSource);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC1_status);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC2_status);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC3_status);
		settingList_AUX = addToSettingItem(settingList_AUX,item_0xC4_status);
		menuSetting_AUX.setMenuTitle(getStr(R.string.aux_power_function));
		menuSetting_AUX.setSettingItem(settingList_AUX);
		allMenu = addToMenu(allMenu,menuSetting_AUX);
	}

	@Override
	public void callBackSetClick(ISettingItem iSettingItem, int which) {
		super.callBackSetClick(iSettingItem, which);
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_screen_size_set))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			sendAHDdata(0,0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_mode_setting))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			sendAHDdata(0,0);
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_resolution_setting))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
			sendAHDdata(0,0);
		}

		if (iSettingItem.getItemTitle().equals(getStr(R.string.COMPASS_ADJUST))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_compass_deviation))) {
			iSettingItem.setItemIndex(which);
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
		}

		try {
			if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_jp_car_type))) {
				item_jp_car_type.setItemIndex(which);
				if (item_jp_car_type.getItemIndex() == 0) {
					mSharedPreferencesUtil.put("type_jeep", 0);
				} else if (item_jp_car_type.getItemIndex() == 1) {
					mSharedPreferencesUtil.put("type_jeep", 1);
				}
				//
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
			} else if (iSettingItem.getItemTitle().equals(getStr(R.string.bnr_jp_big_light_delay))) {
				item_jp_big_light_delay.setItemIndex(which);
				mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
				NotifyUI(mCanbusData, 0);
			}
				else if(iSettingItem.getItemTitle().equals("SOS")){
					itemSOS.setItemIndex(which);
					mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
					NotifyUI(mCanbusData, 0);
				}
				else if(iSettingItem.getItemTitle().equals("ASSIST")){
					itemASSIST.setItemIndex(which);
					mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
					NotifyUI(mCanbusData, 0);
				}
				else if(iSettingItem.getItemTitle().equals(getStr(R.string.jp_ActivateLC))){
					itemActivateLC.setItemIndex(which);
					mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
					NotifyUI(mCanbusData, 0);
				}
				//车辆面板控制
				byte[] data = new byte[4];
				data[0] = (byte) 0x99;
				data[1] = (byte) 0x02;
				if(iSettingItem.getItemTitle().equals(getStr(R.string.jp_radar_switch))){
					data[2] = (byte) 0x01;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					data[3] = (byte) 0x00;
					sendCmdToCan(data, data.length);
				}
				if(iSettingItem.getItemTitle().equals(getStr(R.string.jp_auto_start_stop))){
					data[2] = (byte) 0x02;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					data[3] = (byte) 0x00;
					sendCmdToCan(data, data.length);
				}
				if(iSettingItem.getItemTitle().equals(getStr(R.string.jp_eco_control))){
					data[2] = (byte) 0x03;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					data[3] = (byte) 0x00;
					sendCmdToCan(data, data.length);
				}
				if(iSettingItem.getItemTitle().equals(getStr(R.string.jp_sport_control))){
					data[2] = (byte) 0x04;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					data[3] = (byte) 0x00;
					sendCmdToCan(data, data.length);
				}
				if(iSettingItem.getItemTitle().equals(getStr(R.string.jp_avoid_slide))){
					data[2] = (byte) 0x05;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					data[3] = (byte) 0x00;
					sendCmdToCan(data, data.length);
				}
				if(iSettingItem.getItemTitle().equals(getStr(R.string.jp_steer_keep))){
					data[2] = (byte) 0x06;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					data[3] = (byte) 0x00;
					sendCmdToCan(data, data.length);
				}
				if(iSettingItem.getItemTitle().equals(getStr(R.string.jp_way_wrong))){
					data[2] = (byte) 0x07;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					data[3] = (byte) 0x00;
					sendCmdToCan(data, data.length);
				}
				if(iSettingItem.getItemTitle().equals(getStr(R.string.jp_avoid_crash))){
					data[2] = (byte) 0x08;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					data[3] = (byte) 0x00;
					sendCmdToCan(data, data.length);
				}
				if (iSettingItem.getItemTitle().equals(getStr(R.string.str_steep_slope_slow_down))){
					data[2] = (byte) 0x09;
					data[3] = (byte) 0x01;
					sendCmdToCan(data, data.length);
					data[3] = (byte) 0x00;
					sendCmdToCan(data, data.length);
				}
				//性能控制系统
				if(iSettingItem.getItemTitle().equals(getStr(R.string.set_mode))){
					//设置模式 无反馈自己刷新
					itemSetMode.setItemIndex(which);
					mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
					NotifyUI(mCanbusData, 0);
				}
				data = null;
		} catch (Exception e) {
			// TODO: handle exception
		}

	}


	private void sendAHDdata(int data1, int data2) {
		byte[] AHDdata = new byte[10];
		AHDdata[0] = (byte) 0xef;
		AHDdata[1] = (byte) 0x08;
		AHDdata[2] = (byte) 0x7d;
		AHDdata[3] = (byte) 0xf0;
		AHDdata[4] = (byte) 0x01;
		AHDdata[5] = (byte) item_0xC603.getItemIndex();
		AHDdata[6] = (byte) (item_0xC605.getItemIndex()+1);
		AHDdata[7] = (byte) (item_0xC606.getItemIndex()+4);
		AHDdata[8] = (byte) data1;
		AHDdata[9] = (byte) data2;
		sendCmdToCan(AHDdata,AHDdata.length);
	}

    @Override
    public void callBackSetClickLeft(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickLeft(iSettingItem);
		byte[] data =new byte[4];
		data[0] = (byte) 0x97;
		data[1] = (byte) 0x02;
		if (iSettingItem.getItemTitle().equals(getStr(R.string.front_tire_inflation_assist_warning_settings))){
			if (iSettingItem.getItemIndex()>0) {
				int index = iSettingItem.getItemIndex()-1;
				iSettingItem.setItemIndex(index);
				iSettingItem.setShowValue(index+"");
				data[2] = (byte) 0x3B;
				data[3] = (byte) index;
				sendCmdToCan(data,data.length);
			}
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.rear_tire_inflation_assist_warning_settings))){
			if (iSettingItem.getItemIndex()>0) {
				int index = iSettingItem.getItemIndex()-1;
				iSettingItem.setItemIndex(index);
				iSettingItem.setShowValue(index+"");
				data[2] = (byte) 0x3C;
				data[3] = (byte) index;
				sendCmdToCan(data,data.length);
			}
		};
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_horizontal_value))) {
			sendAHDdata(1,0);
			sendAHDdata(0,0);
			int showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue > -127) {
				showValue = showValue - 1;
				if (showValue >= 0) {
					iSettingItem.setShowValue("+" + showValue);
				} else {
					iSettingItem.setShowValue("" + showValue);
				}
			}
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_vertical_value))) {
			sendAHDdata(0,1);
			sendAHDdata(0,0);
			int showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue > -127) {
				showValue = showValue - 1;
				if (showValue >= 0) {
					iSettingItem.setShowValue("+" + showValue);
				} else {
					iSettingItem.setShowValue("" + showValue);
				}
			}
		}
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, 0);
    }

    @Override
    public void callBackSetClickRight(ISettingItem iSettingItem) {
        // TODO Auto-generated method stub
        super.callBackSetClickRight(iSettingItem);
		byte[] data =new byte[4];
		data[0] = (byte) 0x97;
		data[1] = (byte) 0x02;
		if (iSettingItem.getItemTitle().equals(getStr(R.string.front_tire_inflation_assist_warning_settings))){
			if (iSettingItem.getItemIndex()<255) {
				int index = iSettingItem.getItemIndex()+1;
				iSettingItem.setItemIndex(index);
				iSettingItem.setShowValue(index+"");
				data[2] = (byte) 0x3B;
				data[3] = (byte) index;
				sendCmdToCan(data,data.length);
			}
		}else if (iSettingItem.getItemTitle().equals(getStr(R.string.rear_tire_inflation_assist_warning_settings))){
			if (iSettingItem.getItemIndex()<255) {
				int index = iSettingItem.getItemIndex()+1;
				iSettingItem.setItemIndex(index);
				iSettingItem.setShowValue(index+"");
				data[2] = (byte) 0x3C;
				data[3] = (byte) index;
				sendCmdToCan(data,data.length);
			}
		};
		if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_horizontal_value))) {
			sendAHDdata(2,0);
			sendAHDdata(0,0);
			int showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue<127){
				showValue = showValue + 1;
				if (showValue>=0){
					iSettingItem.setShowValue("+"+showValue);
				}else {
					iSettingItem.setShowValue(""+showValue);
				}
			}
		} else if (iSettingItem.getItemTitle().equals(getStr(R.string.str_ahd_vertical_value))) {
			sendAHDdata(0,2);
			sendAHDdata(0,0);
			int showValue = Integer.parseInt(iSettingItem.getShowValue());
			if (showValue<127){
				showValue = showValue + 1;
				if (showValue>=0){
					iSettingItem.setShowValue("+"+showValue);
				}else {
					iSettingItem.setShowValue(""+showValue);
				}
			}
		}
			mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
			NotifyUI(mCanbusData, 0);
    }

	@Override
    public ArrayList<IMenuItem> getMenuItemList() {

        return allMenu;
    }

	@Override
    public void sendStringCmd(String str) {
        byte[] cmdArr = null;
        cmdArr = ConvertHelper.hexString2ByteArray(str);
        sendCmdToCan(cmdArr, cmdArr.length);
        cmdArr = null;
    }

    private ImageButton imgv = null;
    private LinearLayout layout_360_ctrl = null;

    class ChangAnRadarOnClick implements RadarOnClick {
        @Override

        public void OnClick(View v, int value, boolean fromUser) {
//					byte cmdArr[]=new byte [0x05];
//					for(int i=0;i<cmdArr.length;i++) {
//						cmdArr[i]=0x00;
//					}
//					cmdArr[0]=(byte) 0xC6;
//					cmdArr[1]=0x03;
//					cmdArr[2]=0x40;
//					cmdArr[3]=0x00;
//					cmdArr[4]=0x00;
            switch (v.getId()) {
                case R.id.camera_change:

                    break;
//					case R.id.crtl_360_front:    // 标准模式
//						cmdArr[3]=0x00;
//						sendCmdToCan(cmdArr, cmdArr.length);
//						break;
//						case R.id.crtl_360_rear://广角模式
//							cmdArr[3]=0x01;
//							sendCmdToCan(cmdArr, cmdArr.length);
//						break;
//					case R.id.crtl_360_left: //俯角模式
//						cmdArr[3]=0x02;
//						sendCmdToCan(cmdArr, cmdArr.length);
//						break;
                case R.id.btn_hide_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.btn_show_right_radar:
                    mRadarVedioView.BtnShowOrHideRightRadar(v.getId());
                    break;
                case R.id.camera_close:
                    handle360Video(false);
                    break;
                default:
                    break;
            }
            mHandler.removeMessages(DISMISS_ICON);
            mHandler.sendEmptyMessageDelayed(DISMISS_ICON, 5000);
        }
    }

    private static final int DISMISS_ICON = 2;
    @Override
    public void HandleCanbusMessage(Message msg) {
        // TODO Auto-generated method stub
        switch (msg.what) {
            case DISMISS_ICON:
                Log.i(TAG, "dismiss ctrl icon");
                layout_360_ctrl = (LinearLayout) mRadarVedioView.getLayout().findViewById(R.id.layout_360_ctrl);
                layout_360_ctrl.setVisibility(View.GONE);
                layout_360_ctrl = null;

                imgv = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_change);
                imgv.setVisibility(View.GONE);
                ImageButton camera_close = (ImageButton) mRadarVedioView.getLayout().findViewById(R.id.camera_close);
                camera_close.setVisibility(View.GONE);
                camera_close = null;
                break;
        }
    }

    @Override
    public void RequestEvery200ms() {
        super.RequestEvery200ms();
        if (mbackCarStatus == START) {
            sendStringCmd("900429000000");
        }
    }

	@Override
    public Object getPageDataInfo() {
        return mEqDataInfo;
    }

    class EqPageOnClick implements OnClickInterface {

        @Override
        public void onClick(View v) {
            // TODO Auto-generated method stub
            byte[] data = new byte[0x04];
            data[0] = (byte) 0x93;
            data[1] = (byte) 0x02;

            switch (v.getId()) {
                case R.id.tv_on_off_temp:
                    data[2] = 0x0A;
                    if (mEqDataInfo.m_bOnOffTemp == 0) {
                        data[3] = 0x01;
                    } else {
                        data[3] = 0x00;
                    }
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_reset_eq:
                    data[2] = 0x08;
                    data[3] = (byte) 0xAA;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_add:
                    if (mEqDataInfo.m_bTre >= 0x13) {
                        data[3] = (byte) 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre + 1);
                    }
                    data[2] = 0x06;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_treb_sub:
                    if (mEqDataInfo.m_bTre <= 1) {
                        data[3] = mEqDataInfo.m_bMinTre;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bTre - 1);
                    }
                    data[2] = 0x06;
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_add:
                    if (mEqDataInfo.m_bMid >= 0x13) {
                        data[3] = 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid + 1);
                    }
                    data[2] = 0x05;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_mid_sub:
                    if (mEqDataInfo.m_bMid <= 1) {
                        data[3] = mEqDataInfo.m_bMinMid;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bMid - 1);
                    }
                    data[2] = 0x05;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_add:
                    if (mEqDataInfo.m_bBass >= 0x13) {
                        data[3] = (byte) 0x13;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass + 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_bass_sub:
                    if (mEqDataInfo.m_bBass <= 1) {
                        data[3] = mEqDataInfo.m_bMinBass;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bBass - 1);
                    }
                    data[2] = 0x04;

                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_boom_add:
                    break;
                case R.id.btn_boom_sub:
                    break;
			//UI刷新0-18，协议发送1-19
			case R.id.btn_balance_left:
				if (mEqDataInfo.m_bBal <= 0) {
					data[3] = (byte) 1;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bBal);
				}
				data[2] = 0x02;

				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_balance_up:
				if (mEqDataInfo.m_bFad <= 0) {
					data[3] = (byte) 1;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bFad);
				}
				data[2] = 0x03;

				sendCmdToCan(data, data.length);

				break;
			case R.id.btn_balance_right:
				if (mEqDataInfo.m_bBal >= 18) {
					data[3] = (byte) 0x13;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bBal + 2);
				}
				data[2] = 0x02;

				sendCmdToCan(data, data.length);
				break;
			case R.id.btn_balance_down:
				if (mEqDataInfo.m_bFad >= 18) {
					data[3] = (byte) 0x13;
				} else {
					data[3] = (byte) (mEqDataInfo.m_bFad + 2);
				}
				data[2] = 0x03;

                    sendCmdToCan(data, data.length);
                    break;

                case R.id.btn_vol_add:
                    data[2] = 0x01;
                    if (mEqDataInfo.m_bCurrVol >= 0x26) {
                        data[3] = 0x26;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol + 1);
//							    Log.i(TAG, "vol add "+data[3] );
                    }
//							Log.i(TAG, "vol "+mEqDataInfo.m_bCurrVol );
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_vol_sub:
                    data[2] = 0x01;
                    if (mEqDataInfo.m_bCurrVol <= 0) {
                        data[3] = 0;
                    } else {
                        data[3] = (byte) (mEqDataInfo.m_bCurrVol - 1);
//							    Log.i(TAG, "vol sub "+data[3] );
                    }
//							Log.i(TAG, "vol "+mEqDataInfo.m_bCurrVol );
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.tv_SurroundSound:
                    data[0] = (byte) 0x93;
                    data[1] = 0x02;
                    data[2] = (byte) 0x09;
                    data[3] = (byte) ((mEqDataInfo.m_bSurroundSound + 1) % 2);
                    sendCmdToCan(data, data.length);
                    break;
                case R.id.btn_speed_add:
                    data[0] = (byte) 0x93;
                    data[1] = 0x02;
                    data[2] = (byte) 0x08;
                    if (mEqDataInfo.m_bSpeedOfLinkage < 3) {
                        data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage + 1);
                        sendCmdToCan(data, data.length);
                    }

                    break;
			case R.id.btn_speed_sub:
				data[0] = (byte) 0x93;
				data[1] = 0x02;
				data[2] = (byte) 0x08;
				if (mEqDataInfo.m_bSpeedOfLinkage > 0) {
					data[3] = (byte) (mEqDataInfo.m_bSpeedOfLinkage - 1);
					sendCmdToCan(data, data.length);
				}
				break;
			case R.id.tv_mute:
	             data[0] = (byte) 0x93;
	             data[1] = 0x02;
	             data[2] = (byte) 0x07;
	             if( mEqDataInfo.m_bMute > 0) {
	                 data[3] = 0x00;
	             }else {
	                 data[3] = 0x01;
	             }
	             sendCmdToCan(data, data.length);
			    break;

                default:
                    break;
            }
        }
    }

    @Override
    public void callBackOnCDClick(View v) {
        // TODO Auto-generated method stub
        super.callBackOnCDClick(v);
        Log.i(TAG, "click cd btn");
        switch (v.getId()) {
            case R.id.btn_play:
                sendStringCmd("A003130000");
                break;
            case R.id.btn_pause:
                sendStringCmd("A003140000");
                break;
            case R.id.btn_pre:
                sendStringCmd("A003020000");
                break;
            case R.id.btn_next:
                sendStringCmd("A003010000");
                break;
            case R.id.btn_quick_pre:
                sendStringCmd("A003030000");
                break;
            case R.id.btn_quick_next:
                sendStringCmd("A003040000");
                break;
            case R.id.btn_cycle:
                sendStringCmd("A003110000");
//						if(mCanbusData.isCd_cycle()) { //open ->close
//							sendStringCmd("C8020F00");
//						}else {
//							sendStringCmd("C8020E00"); //close ->open
//						}
                break;
            case R.id.btn_ramdom:
                sendStringCmd("A003080000");
//						if(mCanbusData.isCd_ramdom()) { //open ->close
//							sendStringCmd("C8020A00");
//						}else {
//							sendStringCmd("C8020900");//close ->open
//						}
                break;
        }
    }

    private final int REFRESH_CONTEN = 0;
    Handler dialog_handler = new Handler() {
		@Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case REFRESH_CONTEN:
                    TextView tv_brake_status = (TextView) view_dialog.findViewById(R.id.tv_brake_status);
                    switch (mCanbusData.getBrake_status()) {
                        case 0:
                            tv_brake_status.setText(R.string.bnr_jp_ser_err);
                            break;
                        case 1:
                            tv_brake_status.setText(R.string.bnr_jp_ser_brake_no_ser);
                            break;
                        case 2:
                            tv_brake_status.setText(R.string.bnr_jp_brake_back);
                            break;
                        case 3:
                            tv_brake_status.setText(R.string.bnr_jp_brake_exit_ser);
                            break;
                        case 4:
                            tv_brake_status.setText(R.string.bnr_jp_brake_reset);
                            break;
                        case 5:
                            tv_brake_status.setText(R.string.bnr_jp_ser_err_null);
                            break;
                        case 6:
                            tv_brake_status.setText(R.string.bnr_jp_init_ser);
                            break;
                        case 7:
                            tv_brake_status.setText(R.string.bnr_jp_invalid_status);
                            break;
                    }

            }

        }

        ;
    };
    private View view_dialog = null;

	@Override
    public IAir getAirBean_rear() {
        if (air_obj_rear == null) {
            air_obj_rear = new AIR();
        }
        return air_obj_rear;
    }

	@Override
    public CanAirWindowDisp getAirWindow_rear() {
        if (mAirView_rear == null) {
            mAirView_rear = new CanAirWindowDisp(R.layout.ac_layout_all, air_obj_rear);
        }
        return mAirView_rear;
    }

	@Override
	public void dealAirSet() {
		if (isAppTopRunning("com.hcn.autocan") && getAirSetShow()) {
			CanApp.GetInstance().getActivity().finish();
		} else {
			Util.goToFragment(mServiceContext, Fragment_AirSetMondeo.class.getName());
		}
	}
	
		//车辆面板控制
	private void readCarControlSetting(byte[] pData, int size){
		itemAutoStartStop.setShowValue(Util.getData(pData[2], 1)==1?getStr(R.string.ON):getStr(R.string.OFF));
		itemRadarSwitch.setShowValue(Util.getData(pData[2], 0)==1?getStr(R.string.ON):getStr(R.string.OFF));
		itemEcoControl.setShowValue(Util.getData(pData[2], 2)==1?getStr(R.string.ON):getStr(R.string.OFF));
		itemSportControl.setShowValue(Util.getData(pData[2], 3)==1?getStr(R.string.ON):getStr(R.string.OFF));
		itemAvoidSlide.setShowValue(Util.getData(pData[2], 4)==1?getStr(R.string.ON):getStr(R.string.OFF));
		itemSteerKeep.setShowValue(Util.getData(pData[2], 5)==1?getStr(R.string.ON):getStr(R.string.OFF));
		itemWayWrong.setShowValue(Util.getData(pData[2], 6)==1?getStr(R.string.ON):getStr(R.string.OFF));
		itemAvoidCrash.setShowValue(Util.getData(pData[2], 7)==1?getStr(R.string.ON):getStr(R.string.OFF));
		itemSteepSlowDown.setShowValue(Util.getData(pData[3],7)==1?getStr(R.string.ON):getStr(R.string.OFF));
		mCanbusData.setRefreshType(CanBaseData.CanSetUIType1);
		NotifyUI(mCanbusData, pData[1]);
	}


	//开始导航
	private static final int BEGIN_NAVIGATION = 8;
	private static final int END_NAVIGATION = 9;
	//开始模拟导航
	public static final int BEGIN_SIMULATE_NAVIGATION = 10;
	private static final int PAUSE_SIMULATE_NAVIGATION = 11;
	private static final int END_SIMULATE_NAVIGATION = 12;
	private boolean isNavi = false;
	@Override
	public void NaviInfoChange(Intent intent) {
		super.NaviInfoChange(intent);
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Challenger
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1_L
			||CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Challenger_L
			|| isCompatible()){
			//车型①②③④⑤⑥⑦
			int type = intent.getIntExtra("KEY_TYPE", 0);
			if(type == 10019){
				int state = intent.getIntExtra("EXTRA_STATE", 0); // 获取导航状态
				if(state == BEGIN_NAVIGATION || state == BEGIN_SIMULATE_NAVIGATION){
					isNavi = true;
				}else if(state == END_NAVIGATION || state == PAUSE_SIMULATE_NAVIGATION || state == END_SIMULATE_NAVIGATION){
					isNavi = false;
				}
			}
			if(type != 10001){//引导信息
				return;
			}
			//车辆指南针方向，正北顺时针转角度数，自己算方向
			int direction = intent.getIntExtra(GuideInfoExtraKey.CAR_DIRECTION, 0);

			//当前导航路段剩余距离（到一个点的距离）
			int nextPotDistance = intent.getIntExtra(GuideInfoExtraKey.SEG_REMAIN_DIS,0);
			//转向图标编号
			int naviIcon = intent.getIntExtra(GuideInfoExtraKey.ICON, 0);
			byte[] data = new byte[6];
			data[0] = (byte) 0x94;
			data[1] = 0x04;
			data[2] = getDirection(direction);
			data[3] = parseIcon(naviIcon);
			if(nextPotDistance >= 1000){
				nextPotDistance /= 1000;
				data[4] = (byte) (nextPotDistance>>8 & 0x3F + 0x40);
				data[5] = (byte) nextPotDistance;
			}else {
				data[4] = (byte) (nextPotDistance>>8 & 0x3F);
				data[5] = (byte) nextPotDistance;
			}
			sendCmdToCan(data, data.length);
		}
	}

	private byte getDirection(int direction){
		byte result = 0x0f;
		//根据正北顺时针角度划分方位
		if( direction>=0 && direction <30 ){
			result = 0x00;//北
		}else if(direction>=30 && direction <60){
			result = 0x01;//东北
		}else if(direction>=60 && direction <120){
			result = 0x02;//东
		}else if(direction>=120 && direction <150){
			result = 0x03;// 东南
		}else if(direction>=150 && direction <210){
			result = 0x04;// 南
		}else if(direction>=210 && direction <240){
			result = 0x05;// 西南
		}else if(direction>=240 && direction <300){
			result = 0x06;// 西
		}else if(direction>=300 && direction <330){
			result = 0x07;// 西北
		}
		return result;
	}

	private byte parseIcon(int data){
		switch (data){
			case GuideInfoExtraKey.ICON_GO_STRAIGHT_LINE:
				return 0x01;
			case GuideInfoExtraKey.ICON_TURN_LEFT:
				return 0x02;
			case GuideInfoExtraKey.ICON_TURN_RIGHT:
				return 0x03;
			case GuideInfoExtraKey.ICON_LEFT_TURN_AROUNT:
			case GuideInfoExtraKey.ICON_TURN_AROUND_RIGHT:
				return 0x04;
			default:
				return 0x00;
		}
	}



	private boolean isCompatible(){
		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Cherokee_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Cherokee_H
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Wrangler_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Wrangler_H
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_L
		|| CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_H) {
			return true;
		}
		return false;
	}
}
