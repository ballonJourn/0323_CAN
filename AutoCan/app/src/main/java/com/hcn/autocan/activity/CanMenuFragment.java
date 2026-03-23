package com.hcn.autocan.activity;

import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.R;
import com.hcn.autocan.SimpleSoft.FLATFiorino.FLAT_FiorinoUSBFragment;
import com.hcn.autocan.SimpleSoft.GM.GMCompassFragment;
import com.hcn.autocan.SimpleSoft.GM.GMInfoFragment;
import com.hcn.autocan.SimpleSoft.GM.GMOnstarFragment_SimpleSoft;
import com.hcn.autocan.SimpleSoft.GM.GMSettingFragment;
import com.hcn.autocan.SimpleSoft.GM.GMTpmsFragment;
import com.hcn.autocan.SimpleSoft.GM.GM_AirSetFragment;
import com.hcn.autocan.SimpleSoft.Honda12CIVIC.HONDAOUSBFragment;
import com.hcn.autocan.SimpleSoft.Honda12CIVIC.HondaCompassFragment;
import com.hcn.autocan.SimpleSoft.Honda16CIVIC.CIVIC16Info;
import com.hcn.autocan.SimpleSoft.Honda16CIVIC.CIVICI16CompassFragment;
import com.hcn.autocan.SimpleSoft.Honda16CIVIC.CIVICI16_OIL_Fragment;
import com.hcn.autocan.SimpleSoft.Honda16CIVIC.CIVI_SettingFragment;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotCruiseFragment;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotOilFragment;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotSettingFragment;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotWarnFragment;
import com.hcn.autocan.SimpleSoft.Peugeot.Peugeot_infoFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaEQFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaOdbInfoFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaOilFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaPowerFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaSettingFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaTPMSFragment;
import com.hcn.autocan.SimpleSoft.VWGolfMQB.VWGolfInfoFragment;
import com.hcn.autocan.SimpleSoft.VWGolfMQB.VWGolfSettingFragment;
import com.hcn.autocan.XBS.Honda.OilFragment_XBS_Honda;
import com.hcn.autocan.XBS.Honda.OilFragment_XBS_Honda_24;
import com.hcn.autocan.XBS.Honda.XBSHondaCarCDFragment;
import com.hcn.autocan.XBS.Honda.XBSHondaCarRadioFragment;
import com.hcn.autocan.XBS.Honda.XBSHondaYage8OilFragment;
import com.hcn.autocan.XBS.Honda.XBSHondaYage9RadioFragment;
import com.hcn.autocan.XBS.Mazda.MazdaCarInfoFragment;
import com.hcn.autocan.XBS.Mazda.MazdaOilFragment;
import com.hcn.autocan.XBS.Mazda.XBS_MazdaCDFragment;
import com.hcn.autocan.bnr.honda.Fragment_ODS;
import com.hcn.autocan.bnr.honda.OilFragment_BNR_Honda;
import com.hcn.autocan.bnr.zotye.BnrCarInfoFragment;
import com.hcn.autocan.bnr.zotye.BnrPEPSInfoFragment;
import com.hcn.autocan.bnr.zotye.BnrPM25Fragment;
import com.hcn.autocan.dogen.ford.DogenFordInfoFrag;
import com.hcn.autocan.hiworld.BYD.BYDSettingFragment;
import com.hcn.autocan.hiworld.Baojun.BaojunSettingFragment;
import com.hcn.autocan.hiworld.Baojun.WulingHongguang.HGWarnFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFFDMX6AirInfoFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFFDMX6CarInfoFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFFG580InfoFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFJYOilInfoFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFJYSettingFragment;
import com.hcn.autocan.hiworld.Honda.CRV12_UsbFragment;
import com.hcn.autocan.hiworld.Honda.CRV15SettingFragment;
import com.hcn.autocan.hiworld.Honda.HDF1_OIL_Fragment;
import com.hcn.autocan.hiworld.Honda.OdysseyInfoFragment;
import com.hcn.autocan.hiworld.Nazhijie.NazhijieSettingFragment;
import com.hcn.autocan.hiworld.Nissan.HW_NissanRuiqi6SettingFragment;
import com.hcn.autocan.hiworld.Roewe.RoeweSettingFragment;
import com.hcn.autocan.hiworld.Roewe.Roewe_AirSetFragment;
import com.hcn.autocan.hiworld.VW.VWInfoFragment_hiworld;
import com.hcn.autocan.hiworld.ford.Ford12FiestaSettingFragment;
import com.hcn.autocan.hiworld.ford.FragmentCarInfoFord;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.gm.air.Fragment_AirSetAll;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.peugeot.AudioCtrlFragment;
import com.hcn.autocan.hiworld.peugeot.CarPCFragment;
import com.hcn.autocan.hiworld.peugeot.MemSpeedFragment;
import com.hcn.autocan.hiworld.trumpchi.CarInfoFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.warn.WarnFragment;
import com.hcn.autocan.hiworld.zotye.ZotyeTPMSFragment;
import com.hcn.autocan.hiworld.zotye.ZotyeWarnFragment;
import com.hcn.autocan.oudi.changan.ChanganTPMSFragment;
import com.hcn.autocan.oudi.honda.OudiHondaInfoFrag;
import com.hcn.autocan.oudi.honda.OudiHondaMediaFrag;
import com.hcn.autocan.oudi.landwind.LandWind_SettingFragment;
import com.hcn.autocan.oudi.mitsubishi.MitsubishiEQFragment;
import com.hcn.autocan.raise.HaiMaS5.S5SettingFragment;
import com.hcn.autocan.raise.Nissan.NissanRaiseCDInfoFragment;
import com.hcn.autocan.raise.Nissan.NissanRaiseEQFragment;
import com.hcn.autocan.raise.Nissan.Nissan_OIL_Fragment;
import com.hcn.autocan.raise.Peugeot.Raise_CarPCFragment;
import com.hcn.autocan.raise.besturn.Besturn_AirFragment;
import com.hcn.autocan.raise.landwind.LandWindTPMSFragment;
import com.hcn.autocan.raise.landwind.LandwindSettingFragment;
import com.hcn.autocan.raise.lifan.LiFanSettingFragment;
import com.hcn.autocan.raise.mitsubishi.RaiseMitsubishiEQFragment;
import com.hcn.autocan.raise.peugeot_3008.RaisePeugoetControllerFragment;
import com.hcn.autocan.raise.peugeot_3008.RaisePeugoetEQFragment;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.Util;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class CanMenuFragment extends BaseFragment {

    private List<Map<String, Object>> dataList = null;
    private GridView mGridView = null;
    private GridAdapter mGridAdapter = null;
    int[][] MenuItemData = null;
    int[][] atmosphereMenuItemData = null;

    private LinearLayout mMenuLayout1 = null;
    private FrameLayout mMenuLayout2 = null;
    private View mPmlayout = null;
    private ImageView mPmImage = null;
    private Button mVersionOnlyBtn = null;
    private Button mVersionBtn = null;
    private TextView mOutdoorTemp = null;
    private TextView mOutdoorTemp1 = null;

    public CanMenuFragment() {
        super();
        // TODO Auto-generated constructor stub
    }

    @Override
    protected int setLayoutResouceId() {
        // TODO Auto-generated method stub
        return R.layout.can_menu;
    }

    @Override
    protected void initView() {
        // TODO Auto-generated method stub
        mMenuLayout1 = findViewById(R.id.menu_layout1);
        mVersionBtn = findViewById(R.id.carversion);
        mOutdoorTemp = findViewById(R.id.outdoortemp);

        mOutdoorTemp1 = findViewById(R.id.outdoortemp1);

        mGridView = findViewById(R.id.can_menu_gridview);
        mGridAdapter = new GridAdapter();
        mGridView.setAdapter(mGridAdapter);

        mMenuLayout2 = findViewById(R.id.menu_layout2);
        mVersionOnlyBtn = findViewById(R.id.carversion_only);
        mPmlayout = findViewById(R.id.pm_layout);
        if (mPmlayout != null) {
            mPmlayout.setVisibility(View.GONE);
        }
        mPmImage = findViewById(R.id.pm_view);
    }

    @Override
    protected void initData(Bundle arguments) {
        // TODO Auto-generated method stub
        RefreshAll();
    }

    @Override
    public void onDestroy() {
        // TODO Auto-generated method stub
        super.onDestroy();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        // TODO Auto-generated method stub
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {
            RefreshAll();
        }
    }

    private void changeLight(ImageView imageview, int brightness) {
        ColorMatrix matrix = new ColorMatrix();
        matrix.set(new float[]{1, 0, 0, 0, brightness, 0, 1, 0, 0,
                brightness, 0, 0, 1, 0, brightness, 0, 0, 0, 1, 0});
        imageview.setColorFilter(new ColorMatrixColorFilter(matrix));
    }

    class GridAdapter extends BaseAdapter {
        ViewHolder holder = null;

        @Override
        public int getCount() {
            if (dataList != null) {
                return dataList.size();
            } else {
                return 0;
            }
        }

        @Override
        public Object getItem(int arg0) {
            return arg0;
        }

        @Override
        public long getItemId(int arg0) {
            return arg0;
        }

        @Override
        public View getView(int pos, View view, ViewGroup arg2) {
            if (view == null) {
                holder = new ViewHolder();
                view = LayoutInflater.from(getActivity()).inflate(R.layout.can_menu_item, null);
                holder.ivImageView = (ImageView) view.findViewById(R.id.iv_can_menu);
                holder.tvTextView = (TextView) view.findViewById(R.id.tv_can_menu);
                view.setTag(holder);
            } else {
                holder = (ViewHolder) view.getTag();
            }
            holder.ivImageView.setImageResource((Integer) (dataList.get(pos).get("image")));
            holder.ivImageView.setTag((Integer) (dataList.get(pos).get("image")));
            holder.ivImageView.setOnTouchListener(onTouchListener);
            holder.tvTextView.setText((Integer) (dataList.get(pos).get("text")));
            return view;
        }

        class ViewHolder {
            ImageView ivImageView;
            TextView tvTextView;
        }

        public OnTouchListener onTouchListener = new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_UP:
                        changeLight((ImageView) view, 0);
                        // onclick
                        OnItemClick((Integer) view.getTag());
                        break;
                    case MotionEvent.ACTION_DOWN:
                        changeLight((ImageView) view, -80);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        // changeLight(view, 0);
                        break;
                    case MotionEvent.ACTION_CANCEL:
                        changeLight((ImageView) view, 0);
                        break;
                    default:
                        break;
                }
                return true;
            }
        };

        public void OnItemClick(int imageID) {
            if (mActivity != null) {

                if (mActivity.getCanService().atmosphereLampDataDecoder != null) {
                    mActivity.getCanService().atmosphereLampDataDecoder.OnItemClickCanMenuFragment(mActivity, imageID);
                }
                switch (CanApp.getCanBusType()) {
                    case AutoCanBusType.eCBT_Peugeot308S:
                    case AutoCanBusType.eCBT_Citroen_C3XR_L:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(PeugeotSettingFragment.class.getName());
                        } else if (imageID == R.drawable.can_oil) {
                            ((CanActivity) mActivity).switchFragment(PeugeotOilFragment.class.getName());
                        } else if (imageID == R.drawable.can_warn) {
                            ((CanActivity) mActivity).switchFragment(PeugeotWarnFragment.class.getName());
                        } else if (imageID == R.drawable.can_speed) {
                            ((CanActivity) mActivity).switchFragment(PeugeotCruiseFragment.class.getName());
                        } else if (imageID == R.drawable.can_air_set) {

                        } else if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(Peugeot_infoFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_12Civici:
                    case AutoCanBusType.eCBT_12CRV:
                        if (imageID == R.drawable.can_usb) {
                            ((CanActivity) mActivity).switchFragment(HONDAOUSBFragment.class.getName());
                        } else if (imageID == R.drawable.can_gps_n) {
                            ((CanActivity) mActivity).switchFragment(HondaCompassFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_16Civici:
                    case AutoCanBusType.eCBT_17CRV:
                        if (imageID == R.drawable.can_gps_n) {
                            ((CanActivity) mActivity).switchFragment(CIVICI16CompassFragment.class.getName());
                        } else if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(CIVI_SettingFragment.class.getName());
                        } else if (imageID == R.drawable.can_oil) {
                            ((CanActivity) mActivity).switchFragment(CIVICI16_OIL_Fragment.class.getName());
                        } else if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(CIVIC16Info.class.getName());
                        }
                        break;
				/*
				case AutoCanBusType.eCBT_HDF1:
				case AutoCanBusType.eCBT_HDF1_H_P:
				case AutoCanBusType.eCBT_HW_17CRV:
				case AutoCanBusType.eCBT_HW_Fengfan:
				case AutoCanBusType.eCBT_HW_15_SIBORUI:
				case AutoCanBusType.eCBT_HW_HONDA_19CRV:
				case AutoCanBusType.eCBT_HW_HONDA_Compound1:
				case AutoCanBusType.eCBT_HW_HONDA_Compound2:
				case AutoCanBusType.eCBT_HW_HONDA_15Odessey_TW:
				case AutoCanBusType.eCBT_HW_HONDA_18Odessey_TW:
				case AutoCanBusType.eCBT_HW_HONDA_VEZEL_HI:
                    if (imageID == R.drawable.can_info) {
                        ((CanActivity) mActivity).switchFragment(HDF1Info.class.getName());
                    }
                    else if (imageID == R.drawable.can_oil) {
                        ((CanActivity) mActivity).switchFragment(HDF1_OIL_Fragment.class.getName());
                    }
                    else if (imageID == R.drawable.can_setting) {
                        ((CanActivity) mActivity).switchFragment(HDF1SettingFragment.class.getName());
                    }
                    else if (imageID == R.drawable.can_eq) {
                        ((CanActivity) mActivity).switchFragment(HDF1EQFragment.class.getName());
                    }
                    else if (imageID == R.drawable.can_air_set) {
                        ((CanActivity) mActivity).switchFragment(HDF1_AirSetFragment.class.getName());
                    }
                    break;
				 */
                    /*
				case AutoCanBusType.eCBT_DJ_TOYATA_CROWN:
				case AutoCanBusType.eCBT_DJ_TOYATA_12CROWN_JAPAN:
				case AutoCanBusType.eCBT_DJ_TOYATA_12CROWN_HIGH:
				case AutoCanBusType.eCBT_DJ_TOYATA_12CROWN_LOW:
				    if (imageID == R.drawable.can_air_set) {
				        ((CanActivity) mActivity).switchFragment(DogenCrownAirsetFragment.class.getName());
                    }
                    else if (imageID == R.drawable.can_info) {
                        ((CanActivity) mActivity).switchFragment(DogenCrownInfoFragment.class.getName());
                    }
                    else if (imageID == R.drawable.can_cd) {
                        ((CanActivity) mActivity).switchFragment(DogenCrownDISCFragment.class.getName());
                    }
                    else if (imageID == R.drawable.can_eq) {
                        ((CanActivity) mActivity).switchFragment(DogenCrownEQFragment.class.getName());
                    } else if (imageID == R.drawable.can_setting) {
						((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
					}
				    break;
				    */
                    case AutoCanBusType.eCBT_DJ_BYD_F6:
                        if (imageID == R.drawable.can_air_set) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
                        }
                        break;
                    /*case AutoCanBusType.eCBT_DJ_BYD_S6_LO:
                    case AutoCanBusType.eCBT_DJ_BYD_S6_HI:
                    case AutoCanBusType.eCBT_DJ_BYD_SR:
                    case AutoCanBusType.eCBT_RSW_BYD_S6_HI:
                    case AutoCanBusType.eCBT_RSW_BYD_S6_LO:
                        if (imageID == R.drawable.can_air_set) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
                        } else if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(DogenBYDInfoFragment.class.getName());
                        }
                        break;
                    */
                    case AutoCanBusType.eCBT_XBS_HONDA_YAGE8:
                        if (imageID == R.drawable.can_oil) {
                            ((CanActivity) mActivity).switchFragment(XBSHondaYage8OilFragment.class.getName());
                        } else if (imageID == R.drawable.can_radio) {
                            ((CanActivity) mActivity).switchFragment(XBSHondaCarRadioFragment.class.getName());
                        } else if (imageID == R.drawable.can_cd) {
                            ((CanActivity) mActivity).switchFragment(XBSHondaCarCDFragment.class.getName());
                        }
                        break;

                    case AutoCanBusType.eCBT_XBS_HONDA_YAGE9:
                    case AutoCanBusType.eCBT_XBS_HONDA_YAGE9_84:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        } else if (imageID == R.drawable.can_radio) {
                            ((CanActivity) mActivity).switchFragment(XBSHondaYage9RadioFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_XBS_HONDA_YAGE9_20:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        } else if (imageID == R.drawable.can_radio) {
                            ((CanActivity) mActivity).switchFragment(XBSHondaYage9RadioFragment.class.getName());
                        }
                        if (imageID == R.drawable.can_oil) {
                            ((CanActivity) mActivity).switchFragment(OilFragment_XBS_Honda.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        } else if (imageID == R.drawable.can_radio) {
                            ((CanActivity) mActivity).switchFragment(XBSHondaYage9RadioFragment.class.getName());
                        }
                        if (imageID == R.drawable.can_oil) {
                            ((CanActivity) mActivity).switchFragment(OilFragment_XBS_Honda_24.class.getName());
                        }
                        break;

                    case AutoCanBusType.eCBT_HW_DF_JY:
                        if (imageID == R.drawable.can_oil) {
                            ((CanActivity) mActivity).switchFragment(DFJYOilInfoFragment.class.getName());
                        } else if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(DFJYSettingFragment.class.getName());
                        }
                        break;
//				case AutoCanBusType.eCBT_HW_DF_FS_AX5:
//				case AutoCanBusType.eCBT_HW_DF_FS_AX7_HIGH_360:
//				case AutoCanBusType.eCBT_HW_DF_FS_AX7_HIGH_NO360:
//				case AutoCanBusType.eCBT_HW_DF_FS_AX7_LOW:
//                    if (imageID == R.drawable.can_info) {
//                        ((CanActivity) mActivity).switchFragment(DFFSCarInfoFragment.class.getName());
//                    }
//                    break;
                    case AutoCanBusType.eCBT_HW_DF_FG_580:
                    case AutoCanBusType.eCBT_HW_DF_FG_S560:
                    case AutoCanBusType.eCBT_HW_DF_FG_S560_HI:
                        if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(DFFG580InfoFragment.class.getName());
                        }
                        break;
                    /*case AutoCanBusType.eCBT_HW_HONDA_YAGE9:
                        if (imageID == R.drawable.can_oil) {
                            ((CanActivity) mActivity).switchFragment(HDF1_OIL_Fragment.class.getName());
                        } else if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(Yage9SettingFragment.class.getName());
                        }
                        break;*/
                    case AutoCanBusType.eCBT_HW_NAZHIJIE_U6:
                        if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(CarInfoUIFragment.class.getName());
                        } else if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(NazhijieSettingFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_HW_HONDA_15CRV_HI:
                        if (imageID == R.drawable.can_oil) {
                            ((CanActivity) mActivity).switchFragment(HDF1_OIL_Fragment.class.getName());
                        } else if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(CRV15SettingFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_HW_DF_FD_MX6:
                        if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(DFFDMX6CarInfoFragment.class.getName());
                        } else if (imageID == R.drawable.can_air) {
                            ((CanActivity) mActivity).switchFragment(DFFDMX6AirInfoFragment.class.getName());
                        }
                        break;

                    case AutoCanBusType.eCBT_HW_HONDA_12CRV:
                        if (imageID == R.drawable.can_usb) {
                            ((CanActivity) mActivity).switchFragment(CRV12_UsbFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_HW_HONDA_ODYSSEY:
                        if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(OdysseyInfoFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_HW_VW:
                    case AutoCanBusType.eCBT_HW_BENZ_AB:
                    case AutoCanBusType.eCBT_HW_BENZ_R320:
                        if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(VWInfoFragment_hiworld.class.getName());
                        }else if(imageID == R.drawable.can_setting){
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_DJ_FORD_YH_FIESTA:
                        if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(DogenFordInfoFrag.class.getName());
                        }
                        break;
                    case AutoCanBusType.OD_HONDA_ODYSEEY_YAGE:
                        if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(OudiHondaInfoFrag.class.getName());
                        } else if (imageID == R.drawable.can_cd) {
                            ((CanActivity) mActivity).switchFragment(OudiHondaMediaFrag.class.getName());
                        }
                        break;
				/*
				case AutoCanBusType.eCBT_HW_FORD:
				case AutoCanBusType.eCBT_HW_FORD_13_17YB:
				case AutoCanBusType.eCBT_HW_FORD_YH:
				case AutoCanBusType.eCBT_HW_FORD_NEWJNH:
				case AutoCanBusType.eCBT_HW_FORD_HLZ:
				case AutoCanBusType.eCBT_HW_FORD_FRS:
				case AutoCanBusType.eCBT_HW_FORD_RJ:
				case AutoCanBusType.eCBT_HW_FORD_FOCUS:
				case AutoCanBusType.eCBT_HW_FORD_OLDJNH:
				case AutoCanBusType.eCBT_HW_FORD_19_FOCUS:
				case AutoCanBusType.eCBT_HW_FORD_18_RUIJIE:
				case AutoCanBusType.eCBT_HW_FORD_18_EVEREST_LO:
				case AutoCanBusType.eCBT_HW_FORD_18_EVEREST_HI:
				case AutoCanBusType.eCBT_HW_FORD_19MKZ:
				case AutoCanBusType.eCBT_HW_FORD_18MKZ:
				case AutoCanBusType.eCBT_HW_FORD_19NAVIGATOR:
					if (imageID == R.drawable.can_setting) {
						((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
					}
					if (imageID == R.drawable.can_air) {
						((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
					}
					if (imageID == R.drawable.can_eq) {
						((CanActivity) mActivity).switchFragment(FordEQFragment.class.getName());
					}
					if(imageID == R.drawable.can_cd) {
						((CanActivity) mActivity).switchFragment(HiworldFordCdFragment.class.getName());
					}
					if(imageID == R.drawable.can_radio) {
						((CanActivity) mActivity).switchFragment(HiworldFordRadioFragment.class.getName());
					}
					if(imageID == R.drawable.can_panorama){
					 
					mActivity.getCanService().getBaseDecorder().handle360Video(true);
					}
					break; 
					*/
//                    case AutoCanBusType.eCBT_HW_FORD_MDO:
//                    case AutoCanBusType.eCBT_HW_MONDEO_MANUAL:
//                        if (imageID == R.drawable.can_setting) {
//                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
//                        }
//                        if (imageID == R.drawable.can_air) {
//                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
//                        }
//                        break;
                    case AutoCanBusType.eCBT_HW_HAVAL_H6_C_16:
                    case AutoCanBusType.eCBT_HW_HAVAL_H6_C_16_RV:
                    case AutoCanBusType.eCBT_HW_HAVAL_H6_C_18:
                    case AutoCanBusType.eCBT_HW_HAVAL_H6_C_18_360:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        } else if (imageID == R.drawable.can_eq) {
                            ((CanActivity) mActivity).switchFragment(com.hcn.autocan.hiworld.jeep.EQFragment.class.getName());
                        }
                        break;
                    /*case AutoCanBusType.eCBT_RAISE_CHANGAN_18X70A:
                    case AutoCanBusType.eCBT_RAISE_CHANGAN_18LX:
                    case AutoCanBusType.eCBT_RAISE_CHANGAN_18YDDT:
                    case AutoCanBusType.eCBT_RAISE_CHANGAN_18A600:
                    case AutoCanBusType.eCBT_RAISE_CHANGAN_A800:
                    case AutoCanBusType.eCBT_RAISE_CHANGAN_CS75:
                    case AutoCanBusType.eCBT_RAISE_CHANGAN_CS55:
                    case AutoCanBusType.eCBT_RAISE_CHANGAN_CX70:
                    case AutoCanBusType.eCBT_RAISE_CHANGAN_KeSai:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        }
                        if (imageID == R.drawable.can_tpms) {
                            ((CanActivity) mActivity).switchFragment(TpmsFragment.class.getName());
                        }
                        if (imageID == R.drawable.can_air) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
                        }
                        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_RAISE_CHANGAN_CS75) {
                            if (imageID == R.drawable.can_panorama) {
                                byte[] cmdChange = new byte[4];
                                cmdChange[0] = (byte) 0x85;
                                cmdChange[1] = 0x02;
                                cmdChange[2] = 0x00;
                                cmdChange[3] = 0x00;

                                mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);

                                cmdChange[3] = 0x01 << 6;
                                ((CanActivity) mActivity).getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);
                                ((CanActivity) mActivity).getCanService().getBaseDecorder().handle360Video(true);
                            }
                        }
                        break;
                     */
                /*
                case AutoCanBusType.eCBT_RAISE_DF_18k580:
				case AutoCanBusType.eCBT_RAISE_DF_19EV3:
				case AutoCanBusType.eCBT_RAISE_DF_18E400:
				case AutoCanBusType.eCBT_RAISE_Isuzu_Mux:
                    if (imageID == R.drawable.can_air) {
                        ((CanActivity) mActivity).switchFragment(Fragment_AirSetAll.class.getName());
                    }
					if (imageID == R.drawable.can_setting) {
						((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
			        }
					if( imageID == R.drawable.can_info) {
						((CanActivity) mActivity).switchFragment(CarInfoUIFragment.class.getName());
					}
					if( imageID == R.drawable.can_warn) {
						((CanActivity) mActivity).switchFragment(DFCarFaultFragment.class.getName());
					}
                    if(CanApp.getCanBusType()==AutoCanBusType.eCBT_RAISE_DF_18k580) {
                        if (imageID == R.drawable.can_panorama) {
                            byte[] cmdChange = new byte[3];
                            cmdChange[0] = (byte) 0x87;
                            cmdChange[1] = 0x01;
                            cmdChange[2] = 0x01;
                            ((CanActivity) mActivity).getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);
                            ((CanActivity) mActivity).getCanService().getBaseDecorder().handle360Video(true);
                        }
                    }
                break;
                */
                    case AutoCanBusType.eCBT_HW_T70:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_BNR_FORD:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        }
                        if (imageID == R.drawable.can_air) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
                        }
                        if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(CarInfoUIFragment.class.getName());
                        }
                        if (imageID == R.drawable.can_eq) {
                            mActivity.switchFragment(UIEQFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_BNR_JEEP:
                    case AutoCanBusType.eCBT_BNR_JEEP_CD:
                    case AutoCanBusType.eCBT_BNR_JEEP_EQ:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        }
                        if (imageID == R.drawable.can_air) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
                        }
                        if (imageID == R.drawable.can_cd) {
                            ((CanActivity) mActivity).switchFragment(CanCDFragment.class.getName());
                        }
                        if (imageID == R.drawable.can_eq) {
                            ((CanActivity) mActivity).switchFragment(UIEQFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_BNR_JEEP_MMR:
                        if (imageID == R.drawable.can_eq) {
                            ((CanActivity) mActivity).switchFragment(UIEQFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SONATA8:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        }
                        if (imageID == R.drawable.can_air) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
                        }
                        if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(CarInfoUIFragment.class.getName());
                        }
                        if (imageID == R.drawable.can_eq) {
                            ((CanActivity) mActivity).switchFragment(UIEQFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_BNR_HONDA_17CRV:
                    case AutoCanBusType.eCBT_BNR_HONDA_GD:
                    case AutoCanBusType.eCBT_BNR_HONDA_15FF_16LP:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        }
                        if (imageID == R.drawable.can_oil) {
                            ((CanActivity) mActivity).switchFragment(OilFragment_BNR_Honda.class.getName());
                        }
                        if (imageID == R.drawable.can_air) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
                        }
                        if (imageID == R.drawable.can_eq) {
                            ((CanActivity) mActivity).switchFragment(UIEQFragment.class.getName());
                        }
                        if (imageID == R.drawable.can_panorama) {
                            mActivity.getCanService().getBaseDecorder().handle360Video(true);
                        }
                        break;
                    case AutoCanBusType.eCBT_BNR_HONDA_09_14ODS:
                        if (imageID == R.drawable.can_info) {
                            mActivity.switchFragment(Fragment_ODS.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_RAISE_DF_AX7_18_360:
                    case AutoCanBusType.eCBT_RAISE_DF_AX7_18:
                    case AutoCanBusType.eCBT_RAISE_DF_AX7:
                    case AutoCanBusType.eCBT_RAISE_DF_19AX3:
                    case AutoCanBusType.eCBT_RAISE_DF_AX5:
                    case AutoCanBusType.eCBT_RAISE_DF_A60:
                        if (imageID == R.drawable.can_setting) {
                            mActivity.switchFragment(HW_SettingFragmet.class.getName());
                        }

                        if (imageID == R.drawable.can_panorama) {
                            byte[] cmdChange = new byte[3];
                            cmdChange[0] = (byte) 0x86;
                            cmdChange[1] = 0x01;
                            cmdChange[2] = 0x01;
                            mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);
                            mActivity.getCanService().getBaseDecorder().handle360Video(true);
                        }
                        break;
                    case AutoCanBusType.eCBT_HW_M50V:
                        if (imageID == R.drawable.can_panorama) {
                            byte[] cmdChange = new byte[4];
                            cmdChange[0] = 0x02;
                            cmdChange[1] = (byte) 0xFD;
                            cmdChange[2] = 0x04;
                            cmdChange[3] = 0x01;
                            mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);
                            mActivity.getCanService().getBaseDecorder().handle360Video(true);
                        }
                        break;
                    case AutoCanBusType.eCBT_HW_LANDWIND:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(LandwindSettingFragment.class.getName());
                        } else if (imageID == R.drawable.can_tpms) {
                            ((CanActivity) mActivity).switchFragment(LandWindTPMSFragment.class.getName());
                        } else if (imageID == R.drawable.can_air_set) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_RAISE_LIFAN:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(LiFanSettingFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_RAISE_NISSAN_04_07_TEANA:
                    case AutoCanBusType.eCBT_RAISE_NISSAN_08_12_TEANA:
                        if (imageID == R.drawable.can_eq) {
                            mActivity.switchFragment(NissanRaiseEQFragment.class.getName());
                        } else if (imageID == R.drawable.can_info) {
                            mActivity.switchFragment(Nissan_OIL_Fragment.class.getName());
                        } else if (imageID == R.drawable.can_cd) {
                            mActivity.switchFragment(NissanRaiseCDInfoFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_HW_BAOJUN_14_730:
                    case AutoCanBusType.eCBT_HW_BAOJUN_16_730:
                    case AutoCanBusType.eCBT_HW_BAOJUN_15_560:
                    case AutoCanBusType.eCBT_HW_BAOJUN_17_510:
                    case AutoCanBusType.eCBT_HW_BAOJUN_17_730:
                    case AutoCanBusType.eCBT_HW_BAOJUN_18_530:
                        if (imageID == R.drawable.can_setting) {
                            mActivity.switchFragment(BaojunSettingFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_HW_WL_HG_S:
                        if (imageID == R.drawable.can_warn) {
                            mActivity.switchFragment(HGWarnFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_HW_HAIMA_17_FML:
                    case AutoCanBusType.eCBT_HW_HAIMA_16_V70:
                        if (imageID == R.drawable.can_air_set) {
                            mActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
                        } else if (imageID == R.drawable.can_info) {
                            byte[] cmdChange = new byte[4];
                            cmdChange[0] = (byte) 0x02;
                            cmdChange[1] = (byte) 0x3E;
                            cmdChange[2] = 0x01;
                            cmdChange[3] = 0x01;
                            mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);

                            try {
                                Thread.sleep(50);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                            cmdChange[3] = 0x00;
                            mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);
                        }
                        break;
                    case AutoCanBusType.eCBT_HW_ZOTYE_T600:
                    case AutoCanBusType.eCBT_HW_ZOTYE_X5:
                        if (imageID == R.drawable.can_panorama) {
                            byte[] cmdChange = new byte[4];
                            cmdChange[0] = (byte) 0x02;
                            cmdChange[1] = (byte) 0xFD;
                            cmdChange[2] = 0x03;
                            cmdChange[3] = 0x01;

                            mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);
                            mActivity.getCanService().getBaseDecorder().handle360Video(true);
                        } else if (imageID == R.drawable.can_tpms) {
                            mActivity.switchFragment(ZotyeTPMSFragment.class.getName());
                        } else if (imageID == R.drawable.can_warn) {
                            mActivity.switchFragment(ZotyeWarnFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_RAISE_HAIMA_S5:
                        if (imageID == R.drawable.can_setting) {
                            mActivity.switchFragment(S5SettingFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_OD_CHANGAN_NOMAL:
                    case AutoCanBusType.eCBT_OD_CHANGAN_18X70A:
                    case AutoCanBusType.eCBT_OD_CHANGAN_18LX:
                    case AutoCanBusType.eCBT_OD_CHANGAN_18YDDT:
                    case AutoCanBusType.eCBT_OD_CHANGAN_18A600:
                    case AutoCanBusType.eCBT_OD_CHANGAN_A800:
                    case AutoCanBusType.eCBT_OD_CHANGAN_CS75:
                    case AutoCanBusType.eCBT_OD_CHANGAN_CS55:
                    case AutoCanBusType.eCBT_OD_CHANGAN_CX70:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        }
                        if (imageID == R.drawable.can_tpms) {
                            ((CanActivity) mActivity).switchFragment(ChanganTPMSFragment.class.getName());
                        }
                        if (imageID == R.drawable.can_air) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetAll.class.getName());
                        }
                        if (CanApp.getCanBusType() == AutoCanBusType.eCBT_OD_CHANGAN_CS75) {
                            if (imageID == R.drawable.can_panorama) {
                                byte[] cmdChange = new byte[4];
                                cmdChange[0] = (byte) 0x85;
                                cmdChange[1] = 0x02;
                                cmdChange[2] = 0x00;
                                cmdChange[3] = 0x00;

                                mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);

                                cmdChange[3] = 0x01 << 6;
                                mActivity.getCanService().getBaseDecorder().sendCmdToCan(cmdChange, cmdChange.length);
                                mActivity.getCanService().getBaseDecorder().handle360Video(true);
                            }
                        }
                        break;
                    case AutoCanBusType.OD_MITSUBISHI:
                        if (imageID == R.drawable.can_eq) {
                            mActivity.switchFragment(MitsubishiEQFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.OD_LANDWIND_X7:
                    case AutoCanBusType.OD_LANDWIND_XIAOYAO:
                        if (imageID == R.drawable.can_air) {
                            mActivity.switchFragment(Fragment_AirSetMondeo.class.getName());
                        } else if (imageID == R.drawable.can_tpms) {
                            mActivity.switchFragment(com.hcn.autocan.oudi.landwind.LandWindTPMSFragment.class.getName());
                        } else if (imageID == R.drawable.can_setting) {
                            mActivity.switchFragment(LandWind_SettingFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_RAISE_BESTURN_19B50:
                    case AutoCanBusType.eCBT_RAISE_BESTURN_B50_PORT:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        }
                        if (imageID == R.drawable.can_air) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
                        }
                        if (imageID == R.drawable.can_air_set) {
                            ((CanActivity) mActivity).switchFragment(Besturn_AirFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_XBS_Mazda_M6:
                        if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(MazdaCarInfoFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_XBS_Mazda:
                    case AutoCanBusType.eCBT_XBS_Mazda_ATENZA:
                        if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        }
                        if (imageID == R.drawable.can_oil) {
                            ((CanActivity) mActivity).switchFragment(MazdaOilFragment.class.getName());
                        }
                        if (imageID == R.drawable.can_cd) {
                            ((CanActivity) mActivity).switchFragment(XBS_MazdaCDFragment.class.getName());
                        }
                        break;
                    case AutoCanBusType.eCBT_BNR_ZOTYE_SR7:
                    case AutoCanBusType.eCBT_BNR_ZOTYE_T600:
                        if (imageID == R.drawable.can_air) {
                            ((CanActivity) mActivity).switchFragment(Fragment_AirSetMondeo.class.getName());
                        } else if (imageID == R.drawable.can_setting) {
                            ((CanActivity) mActivity).switchFragment(HW_SettingFragmet.class.getName());
                        } else if (imageID == R.drawable.can_info) {
                            ((CanActivity) mActivity).switchFragment(BnrCarInfoFragment.class.getName());
                        } else if (imageID == R.drawable.can_peps) {
                            ((CanActivity) mActivity).switchFragment(BnrPEPSInfoFragment.class.getName());
                        } else if (imageID == R.drawable.can_pm25) {
                            ((CanActivity) mActivity).switchFragment(BnrPM25Fragment.class.getName());
                        }
                        break;
                    default:
                        if (mActivity.getCanService() != null) {
                            if (mActivity.getCanService().getBaseDecorder() != null) {
                                mActivity.getCanService().getBaseDecorder().OnItemClickCanMenuFragment(mActivity, imageID);
                            }
                        }
                        break;
                }
            }
        }
    }

    @Override
    public void Refresh(int index, int canID) {
        // TODO Auto-generated method stub
        if (mActivity.getCanService() == null) {
            Log.d("LBW", "Refresh getCanService=null return");
            return;
        }
        if (mActivity.getCanService().getBaseDecorder() == null) {
            return;
        }
        CanBaseData data;
        if (Util.isSupportPortSecondSerialCtrl()
                && CanApp.GetInstance().getCanService().getBaseSecondDecorder() != null) {
            data = mActivity.getCanService().getBaseSecondDecorder().getCanbusData();
        } else {
            data = mActivity.getCanService().getBaseDecorder().getCanbusData();
        }
        if (index == CanBaseData.ServiceConnected){
            RefreshAll();
        } else if (index == CanBaseData.OutdoorTempType) {
            if (data != null && mOutdoorTemp != null) {
                if (data.getoutdoortemp() != null
                        && data.getoutdoortemp().trim().length() != 0) {
                    mOutdoorTemp.setText(Util.getSystemTemp(data.getoutdoortemp()));
                    mOutdoorTemp1.setText(Util.getSystemTemp(data.getoutdoortemp()));
                } else {
                    mOutdoorTemp.setText("");
                    mOutdoorTemp1.setText("");
                }
            }
        } else if (index == CanBaseData.CanVersionType) {
            if (data != null && mVersionBtn != null) {
                if (data.getCanVersion() != null
                        && data.getCanVersion().trim().length() != 0) {
                    mVersionBtn.setText(data.getCanVersion());
                }
            }
            if (data != null && mVersionOnlyBtn != null) {
                if (data.getCanVersion() != null
                        && data.getCanVersion().trim().length() != 0) {
                    mVersionOnlyBtn.setText(data.getCanVersion());
                } else {
                    mVersionOnlyBtn.setText(R.string.carVersion);
                }
            }
        } else if (index == CanBaseData.CanRefreshMainIcon) {
            RefreshAll();
        } else if (index == CanBaseData.CanPM) {
            if (data != null && mPmImage != null && mPmlayout != null) {
                if (data.getCanPMRid() != -1) {
                    mPmlayout.setVisibility(View.VISIBLE);
                    mPmImage.setImageResource(data.getCanPMRid());
                } else {
                    mPmlayout.setVisibility(View.GONE);
                }
            }
        }
    }

    public void UpdateItemData() {
        if (mActivity.getCanService() == null || mActivity.getCanService().getBaseDecorder() == null) {
            return;
        }

        if (dataList != null && dataList.size() != 0) {
            dataList.clear();
        }

        MenuItemData = mActivity.getCanService().getBaseDecorder().getMainMenuItemData();
        if (MenuItemData != null && MenuItemData.length != 0) {
            dataList = new ArrayList<Map<String, Object>>();
            for (int i = 0; i < MenuItemData.length; i++) {
                if (MenuItemData[i][0] != 0) {
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("image", MenuItemData[i][0]);
                    map.put("text", MenuItemData[i][1]);
                    dataList.add(map);
                }
            }
        }

        if (mActivity.getCanService().atmosphereLampDataDecoder != null) {
            atmosphereMenuItemData = mActivity.getCanService().atmosphereLampDataDecoder.getMainMenuItemData();
            if (dataList == null || MenuItemData ==null) {
                dataList = new ArrayList<Map<String, Object>>();
            }

            if (atmosphereMenuItemData != null && atmosphereMenuItemData.length != 0) {
                for (int i = 0; i < atmosphereMenuItemData.length; i++) {

                    if (atmosphereMenuItemData[i][0] != 0) {
                        Map<String, Object> map = new HashMap<String, Object>();
                        map.put("image", atmosphereMenuItemData[i][0]);
                        map.put("text", atmosphereMenuItemData[i][1]);
                        dataList.add(map);
                    }
                }
            }

        }
        if (dataList == null || dataList.size() == 0) {
            mMenuLayout1.setVisibility(View.INVISIBLE);
            mMenuLayout2.setVisibility(View.VISIBLE);
        } else {
            mMenuLayout1.setVisibility(View.VISIBLE);
            mMenuLayout2.setVisibility(View.INVISIBLE);
        }
        mGridAdapter.notifyDataSetChanged();
    }

    public void RefreshAll() {
        UpdateItemData();
        Refresh(CanBaseData.OutdoorTempType, 0x00);
        Refresh(CanBaseData.CanVersionType, 0x00);
        Refresh(CanBaseData.CanPM, 0x00);
    }
}
