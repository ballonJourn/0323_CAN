package com.hcn.autocan.activity;

import android.Manifest;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.hcn.autocan.SimpleSoft.GM.GMOnstarFragment_SimpleSoft;
import com.hcn.autocan.XBS.toyota.XBS_FuelFragment;
import com.hcn.autocan.atmospherelamp.AtmosphereLampFragmet;
import com.hcn.autocan.dogen.VM.DJ_VM_InfoFragment;
import com.hcn.autocan.dogen.honda.spirior.DJ_HondaSpiriorRadioFrag;
import com.hcn.autocan.dogen.kia.DogenKiaBluelinkFragment;
import com.hcn.autocan.dogen.mazda.DG_Mazda_DVD_Fragment;
import com.hcn.autocan.dogen.soueast.DogenSoueastOilFragment;
import com.hcn.autocan.hechi.buick.HC_LCD_Fragment;
import com.hcn.autocan.hiworld.Honda.HDF1PowerFragment;
import com.hcn.autocan.hiworld.Nissan.HWInfinitiCarRadioFragment;
import com.hcn.autocan.hiworld.Nissan.HW_INFINITI_CD_Fragment;
import com.hcn.autocan.hiworld.ford.FordChairSettingFragment;
import com.hcn.autocan.hiworld.ford.HiworldFordRadioFragment;
import com.hcn.autocan.hiworld.gm.HW_CompassFragment;
import com.hcn.autocan.hiworld.jeep.JeepChargeFragment;
import com.hcn.autocan.hiworld.kia.HyundaiPowerFragment;
import com.hcn.autocan.luzheng.Ford.LuzhengFordChairSettingFragment;
import com.hcn.autocan.luzheng.bmw.LuzhengBmwCDFragment;
import com.hcn.autocan.luzheng.gm.LuZheng_GMOnstarFragment;
import com.hcn.autocan.luzheng.gm.LuZheng_GMOnstarFragment_GMC;
import com.hcn.autocan.luzheng.jeep.Fragment_AirSet_Chair;
import com.hcn.autocan.luzheng.lexusis.FragmentCDLexusisToyota;
import com.hcn.autocan.luzheng.lexusis.LuZhengLexusisHistoryOilFragment;
import com.hcn.autocan.luzheng.lexusis.LuZhengLexusisOilFragment;
import com.hcn.autocan.oudi.Wuling.ChargeFragment;
import com.hcn.autocan.raise.Chery.FragmentAirSetRaiseChery;
import com.hcn.autocan.raise.Ford.RZCFordCDFragment;
import com.hcn.autocan.raise.Ford.RZCFordRadioFragment;
import com.hcn.autocan.raise.Ford.RaiseFordChairSettingFragment;
import com.hcn.autocan.raise.Ford.RaiseFordHybridPowerFrag;
import com.hcn.autocan.raise.Ford.Raise_FocusActiveParkFragment;
import com.hcn.autocan.raise.Mazda.RZC_Mazda_CarPCFragment;
import com.hcn.autocan.raise.VW_MQB.ElectricManagementFragment;
import com.hcn.autocan.raise.geely.Raise_GeelyPowerFragment;
import com.hcn.autocan.raise.gm.OpelCarPcFragment;
import com.hcn.autocan.raise.honda.RaiseCabinFragment;
import com.hcn.autocan.raise.honda.RaiseHondaScreenInfoFragment;
import com.hcn.autocan.raise.kia.RaiseKiaNewEnergyFragment;
import com.hcn.autocan.raise.yema.RaiseYemaAirSettingFragment;
import com.hcn.autocan.raise.yema.RaiseYemaSettingFragment;
import com.hcn.autocan.tc.AutoCanBusType;

import com.hcn.autocan.RSW.BYD.RSW_BYD_Fully_PM25_Fragment;
import com.hcn.autocan.RSW.Mazda.RSW_Mazda_DVD_Fragment;
import com.hcn.autocan.bnr.Peugeot.BNR_CarPCFragment;
import com.hcn.autocan.bnr.Peugeot.BNR_MemSpeedFragment;
import com.hcn.autocan.SimpleSoft.Jeep.SimpleSoftJeepCDFragment;
import com.hcn.autocan.bnr.Mazda.BNR_Mazda_CD_Fragment;
import com.hcn.autocan.bnr.Mazda.BNR_Mazda_Oil_Fragment;
import com.hcn.autocan.bnr.Toyota.Fragment_AirSetToyota;
import com.hcn.autocan.bnr.Toyota.FragmentCD_BNR_12CROWN;
import com.hcn.autocan.bnr.VM.Bnr_ODBInfoFragment;
import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_15Doblo_Oil_Fragment;
import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_Doblo15SettingFragment;
import com.hcn.autocan.SimpleSoft.FLATFiorino.FLAT_FiorinoUSBFragment;
import com.hcn.autocan.SimpleSoft.Focus12.FocusActiveParkFragment;
import com.hcn.autocan.SimpleSoft.Focus12.FocusInfoFragment;
import com.hcn.autocan.SimpleSoft.Focus12.FocusSettingFragment;
import com.hcn.autocan.SimpleSoft.GM.GMCompassFragment;
import com.hcn.autocan.SimpleSoft.GM.GMInfoFragment;
import com.hcn.autocan.SimpleSoft.GM.GMSettingFragment;
import com.hcn.autocan.SimpleSoft.GM.GMTpmsFragment;
import com.hcn.autocan.SimpleSoft.GM.GM_AirSetFragment;
import com.hcn.autocan.HCY.BYD.BYD_ClockFragment;
import com.hcn.autocan.HCY.BYD.BYD_PM25_Fragment;
import com.hcn.autocan.SimpleSoft.Honda12CIVIC.HONDAOUSBFragment;
import com.hcn.autocan.SimpleSoft.Honda12CIVIC.HondaCompassFragment;
import com.hcn.autocan.SimpleSoft.Honda16CIVIC.CIVIC16Info;
import com.hcn.autocan.SimpleSoft.Honda16CIVIC.CIVICI16CompassFragment;
import com.hcn.autocan.SimpleSoft.Honda16CIVIC.CIVICI16_OIL_Fragment;
import com.hcn.autocan.SimpleSoft.Honda16CIVIC.CIVI_SettingFragment;
import com.hcn.autocan.SimpleSoft.Jeep.JeepSettingFragment;
import com.hcn.autocan.SimpleSoft.KIA.KiaBluelinkFragment;
import com.hcn.autocan.SimpleSoft.KIA.KiaEQFragment;
import com.hcn.autocan.SimpleSoft.Mazda14.Mazda14CDFragment;
import com.hcn.autocan.SimpleSoft.VW.VWEQFragment;
import com.hcn.autocan.bnr.VM_MQB.Bnr_VW_MQBGolf_InfoFragment;
import com.hcn.autocan.bnr.gm.Bnr_GMTPMSFragment;
import com.hcn.autocan.bnr.gm.GMOnstarFragment_Bnr;
import com.hcn.autocan.bnr.zotye.BnrCarInfoFragment;
import com.hcn.autocan.bnr.zotye.BnrPEPSInfoFragment;
import com.hcn.autocan.bnr.zotye.BnrPM25Fragment;
import com.hcn.autocan.hiworld.Nissan.Nissan_HW_EQFragment;
import com.hcn.autocan.hiworld.Nissan.Nissan_HW_SettingFragment;
import com.hcn.autocan.hiworld.Nissan.Nissan_HW_AirSetFragment;
import com.hcn.autocan.SimpleSoft.OpelGeneral.OpelGeneralSetting;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotCruiseFragment;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotLimitFragment;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotOilFragment;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotSettingFragment;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotWarnFragment;
import com.hcn.autocan.SimpleSoft.Peugeot.Peugeot_infoFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaEQFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaHistoryoilFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaOdbInfoFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaOilFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaPowerFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaSettingFragment;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaTPMSFragment;
import com.hcn.autocan.SimpleSoft.VW.VWInfoFragment;
import com.hcn.autocan.SimpleSoft.VWGolfMQB.MixPowerFragment;
import com.hcn.autocan.SimpleSoft.VWGolfMQB.VWGolfInfoFragment;
import com.hcn.autocan.SimpleSoft.VWGolfMQB.VWGolfSettingFragment;
import com.hcn.autocan.XBS.Honda.OilFragment_History_XBS_Honda_24;
import com.hcn.autocan.XBS.Honda.OilFragment_History_XBS_Hondar;
import com.hcn.autocan.XBS.Honda.OilFragment_XBS_Honda;
import com.hcn.autocan.XBS.Honda.OilFragment_XBS_Honda_24;
import com.hcn.autocan.XBS.Honda.XBSHondaCarCDFragment;
import com.hcn.autocan.XBS.Honda.XBSHondaCarRadioFragment;
import com.hcn.autocan.XBS.Honda.XBSHondaYage8OilFragment;
import com.hcn.autocan.XBS.Honda.XBSHondaYage9RadioFragment;
import com.hcn.autocan.XBS.Mazda.MazdaCarInfoFragment;
import com.hcn.autocan.XBS.Mazda.MazdaOilFragment;
import com.hcn.autocan.XBS.Mazda.XBS_MazdaCDFragment;
import com.hcn.autocan.XBS.Nissan.XBSNissanCarRadioFragment;
import com.hcn.autocan.XBS.changan.BNBN_BatteryFragment;
import com.hcn.autocan.bnr.dongfeng.BNR_DongFeng_Car_Set_Fragment;
import com.hcn.autocan.dogen.BYD.DogenBYDAirFragment;
import com.hcn.autocan.dogen.BYD.DogenBYDInfoFragment;
import com.hcn.autocan.dogen.ford.DogenFordInfoFrag;
import com.hcn.autocan.dogen.gm.DogenGMInfoFrag;
import com.hcn.autocan.dogen.gm.DogenGMOnStarFrag;
import com.hcn.autocan.dogen.gm.DogenGMSettingFrag;
import com.hcn.autocan.dogen.honda.Daojun7YageAirFragment;
import com.hcn.autocan.dogen.honda.Daojun7YageInfoFragment;
import com.hcn.autocan.dogen.toyata.DogenCrownAirsetFragment;
import com.hcn.autocan.dogen.toyata.DogenCrownDISCFragment;
import com.hcn.autocan.dogen.toyata.DogenCrownEQFragment;
import com.hcn.autocan.dogen.toyata.DogenCrownInfoFragment;
import com.hcn.autocan.hiworld.Chery.CheryAirSetFragment;
import com.hcn.autocan.hiworld.Chery.CheryCarInfoFragment;
import com.hcn.autocan.hiworld.Chery.CherySettingFragment;
import com.hcn.autocan.hiworld.Nazhijie.NazhijieSettingFragment;
import com.hcn.autocan.hiworld.Nissan.HW_NissanRuiqi6SettingFragment;
import com.hcn.autocan.hiworld.Renault.RenaultCarInfoFragment;
import com.hcn.autocan.hiworld.ford.HiworldFordCdFragment;
import com.hcn.autocan.hiworld.jeep.HerdsmanCarInfoFragment;
import com.hcn.autocan.View.layout.CustomizedFragment;
import com.hcn.autocan.oudi.Dongfeng.UIEQFragment_OUDI;
import com.hcn.autocan.oudi.universal.ODUniveralTPMSFragment;
import com.hcn.autocan.raise.Dongfeng.DFCarFaultFragment;
import com.hcn.autocan.raise.Dongfeng.DFM18S560SettingFrag;
import com.hcn.autocan.raise.Ford.FordEQFragment;
import com.hcn.autocan.raise.GS.AirSeathotSetFragment_GS4;
import com.hcn.autocan.raise.GS.AirSetFragmentGS4_18;
import com.hcn.autocan.raise.GS.NewEnergyFragment;
import com.hcn.autocan.raise.HaiMaS5.S5SettingFragment;
import com.hcn.autocan.bnr.honda.Fragment_ODS;
import com.hcn.autocan.bnr.honda.OilFragment_BNR_Honda;
import com.hcn.autocan.bnr.honda.OilFragment_History_BNR_Hondar;
import com.hcn.autocan.raise.Mazda.RaiseMazdaCDFragment;
import com.hcn.autocan.raise.Mazda.RaiseMazdaOilFragment;
import com.hcn.autocan.raise.VW_MQB.RaiseVW_MQB_PowerFragment;
import com.hcn.autocan.raise.hanten.HanTenTPMSFragment;
import com.hcn.autocan.raise.honda.RAISE_12CRV_USBFragment;
import com.hcn.autocan.raise.honda.RAISE_Honda_CompassFragment;
import com.hcn.autocan.raise.baic.BaicEC5PowerFragment;
import com.hcn.autocan.raise.jac.EnergyInfoFragment;
import com.hcn.autocan.raise.jac.JACChargeFragment;
import com.hcn.autocan.raise.jeep.CD_Raise_JeepFragment;
import com.hcn.autocan.raise.landwind.LandWindTPMSFragment;
import com.hcn.autocan.raise.landwind.LandwindSettingFragment;
import com.hcn.autocan.raise.landwind.Landwind_AirSetFragment;
import com.hcn.autocan.raise.lifan.LiFanSettingFragment;
import com.hcn.autocan.raise.mitsubishi.RaiseMitsubishiEQFragment;
import com.hcn.autocan.raise.peugeot_3008.RaisePeugoetControllerFragment;
import com.hcn.autocan.raise.peugeot_3008.RaisePeugoetEQFragment;
import com.hcn.autocan.raise.renault.AirSetFragment_raise_Renault;
import com.hcn.autocan.raise.soueast.SouEastSettingFragment;
import com.hcn.autocan.raise.soueast.SouEastTPMSFragment;
import com.hcn.autocan.raise.soueast.SouEast_OIL_Fragment;
import com.hcn.autocan.raise.soueast.SouEast_Speed_Fragment;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.service.CanService;
import com.hcn.autocan.R;
import com.hcn.autocan.ui.cd.CanCDFragment;
import com.hcn.autocan.ui.display.CanDisplayFragment;
import com.hcn.autocan.ui.eq.UIEQFragment;
import com.hcn.autocan.hiworld.Honda.CRV12_UsbFragment;
import com.hcn.autocan.hiworld.Honda.CRV15SettingFragment;
import com.hcn.autocan.hiworld.Honda.HDF1DataDecorder;
import com.hcn.autocan.hiworld.Honda.HDF1EQFragment;
import com.hcn.autocan.hiworld.Honda.HDF1Info;
import com.hcn.autocan.hiworld.Honda.HDF1SettingFragment;
import com.hcn.autocan.hiworld.Honda.HDF1_AirSetFragment;
import com.hcn.autocan.hiworld.Honda.HDF1_OIL_Fragment;
import com.hcn.autocan.hiworld.Honda.OdysseyInfoFragment;
import com.hcn.autocan.hiworld.Toyota.crown.AirFragment;
import com.hcn.autocan.hiworld.Toyota.crown.CDFragment;
import com.hcn.autocan.hiworld.Toyota.crown.EQFragment;
import com.hcn.autocan.hiworld.Toyota.crown.RadioFragment;
import com.hcn.autocan.hiworld.Toyota.crown12.Crown12AirsetFragment;
import com.hcn.autocan.hiworld.Toyota.crown12.Crown12EQFragment;
import com.hcn.autocan.hiworld.Honda.Yage9SettingFragment;
import com.hcn.autocan.hiworld.VW.VWInfoFragment_hiworld;
import com.hcn.autocan.hiworld.VWGolfMQB.AirSetFragment_Golf_Hiwold;
import com.hcn.autocan.hiworld.VWGolfMQB.VWGolfInfoFragment_Hiwold;
import com.hcn.autocan.hiworld.VWGolfMQB.VW_GolfTPMSFragment;
import com.hcn.autocan.hiworld.baic.Baic_AirSetFragment;
import com.hcn.autocan.hiworld.baic.Baic_CarInfoFragment;
import com.hcn.autocan.hiworld.baic.hs.Baic_HS_AirSettingFragment;
import com.hcn.autocan.hiworld.baic.hs.Baic_HS_SettingFragment;
import com.hcn.autocan.hiworld.besturn.Besturn12B90_AirFragment;
import com.hcn.autocan.hiworld.besturn.Besturn14B70TimeSetFrag;
import com.hcn.autocan.hiworld.changan.HW_ChangAnCX70_InfoFrag;
import com.hcn.autocan.hiworld.changan.HW_ChangAn_CX70_AirFrag;
import com.hcn.autocan.hiworld.changan.HW_Changan_CX70_TPMSFragment;
import com.hcn.autocan.hiworld.ford.Ford12FiestaSettingFragment;
import com.hcn.autocan.hiworld.ford.FragmentCarInfoFord;
import com.hcn.autocan.hiworld.ford.Fragment_AirSetMondeo;
import com.hcn.autocan.hiworld.kia.HyundaiKia_AirSetFragment;
import com.hcn.autocan.hiworld.kia.Hyundai_KIAEQFragment;
import com.hcn.autocan.hiworld.peugeot.AudioCtrlFragment;
import com.hcn.autocan.hiworld.peugeot.CarPCFragment;
import com.hcn.autocan.hiworld.peugeot.MemSpeedFragment;
import com.hcn.autocan.hiworld.trumpchi.CarInfoFragment;
import com.hcn.autocan.hiworld.ui.carinfo.CarInfoUIFragment;
import com.hcn.autocan.hiworld.warn.WarnFragment;
import com.hcn.autocan.raise.besturn.Besturn_AirFragment;
import com.hcn.autocan.raise.gm.GMOnstarFragment_Raise;
import com.hcn.autocan.raise.honda.OilFragment_History_R_Hondar;
import com.hcn.autocan.raise.honda.OilFragment_R_Honda;
import com.hcn.autocan.ui.oil.CanOILFragment;
import com.hcn.autocan.ui.radio.CanRadioFragment;
import com.hcn.autocan.ui.selftest.SelfTestFragment;
import com.hcn.autocan.ui.sync.SyncFragment;
import com.hcn.autocan.ui.usb.CanUSBFragment;
import com.hcn.autocan.ui.virtual_button.VirtualButtonFragment;
import com.hcn.autocan.xfy.Toyota.XFY_ToyotaHistoryoilFragment;
import com.hcn.autocan.xfy.Toyota.XFY_ToyotaOilFragment;
import com.hcn.autocan.xfy.Toyota.XFY_ToyotaPowerFragment;
import com.hcn.autocan.xfy.honda.XFY_Honda_OilFragment;
import com.hcn.autocan.xfy.honda.XFY_Hondar_OilFragment_History;
import com.hcn.autocan.xinchi.honda.XC_HondaCdFragment;
import com.hcn.autocan.xinchi.honda.XC_HondaDisplayFragment;
import com.hcn.autocan.xinchi.honda.XC_HondaRadioFragment;
import com.hcn.autocan.xinchi.toyota.XC_ToyotaRadioFragment;
import com.hcn.base.BaseFragment;
import com.hcn.base.CanBaseData;
import com.hcn.util.HCNConstants;
import com.hcn.util.Util;
import com.hcn.autocan.hiworld.gm.air.Fragment_AirSetAll;
import com.hcn.autocan.hiworld.gm.onstar.OnStarFragment;
import com.hcn.autocan.hiworld.gm.onstar.OnStarPortFragment;
import com.hcn.autocan.hiworld.gm.setting.HW_SettingFragmet;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment;
import com.hcn.autocan.hiworld.gm.tpms.TpmsFragment_HT;
import com.hcn.autocan.hiworld.haval.CarInfoFragment_haval;
import com.hcn.autocan.raise.MaxUs.MAXUSSettingFragment;
import com.hcn.autocan.raise.Mazda.MazdaTimeSetFragment;
import com.hcn.autocan.hiworld.Nissan.Teana.CDInfoFragment;
import com.hcn.autocan.hiworld.Nissan.Teana.NissanTeanaEQFragment;
import com.hcn.autocan.raise.Nissan.NissanRaiseCDInfoFragment;
import com.hcn.autocan.raise.Nissan.NissanRaiseEQFragment;
import com.hcn.autocan.raise.Nissan.Nissan_OIL_Fragment;
import com.hcn.autocan.raise.Peugeot.Raise_CarPCFragment;
import com.hcn.autocan.raise.Peugeot.Raise_MemSpeedFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaCDFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaEQFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaHistoryoilFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaOilFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaPowerFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaScreenFragment;
import com.hcn.autocan.raise.Toyota.Raise_ToyotaTPMSFragment;
import com.hcn.autocan.raise.VM.ODBInfoFragment;
import com.hcn.autocan.raise.VW_MQB.VWGolfInfoFragmentRaise;
import com.hcn.autocan.hiworld.Roewe.RoeweSettingFragment;
import com.hcn.autocan.hiworld.Roewe.Roewe_AirSetFragment;
import com.hcn.autocan.hiworld.BYD.BYDSettingFragment;
import com.hcn.autocan.hiworld.Baojun.BaojunSettingFragment;
import com.hcn.autocan.hiworld.Baojun.WulingHongguang.HGWarnFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFFDMX6AirInfoFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFFDMX6CarInfoFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFFDMX6DataDecoder;
import com.hcn.autocan.hiworld.Dongfeng.DFFG580InfoFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFFSCarInfoFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFJYOilInfoFragment;
import com.hcn.autocan.hiworld.Dongfeng.DFJYSettingFragment;
import com.hcn.autocan.hiworld.Haima.HaiMa_AirSetFragment;
import com.hcn.autocan.hiworld.zotye.ZotyeTPMSFragment;
import com.hcn.autocan.hiworld.zotye.ZotyeWarnFragment;
import com.hcn.autocan.hiworld.zhonghua.ZhonghuaSettingFragment;
import com.hcn.autocan.oudi.byd.Byd_AirSetFragment;
import com.hcn.autocan.oudi.byd.Byd_PmFragment;
import com.hcn.autocan.oudi.byd.Byd_SettingFragment;
import com.hcn.autocan.oudi.mitsubishi.MitsubishiEQFragment;
import com.hcn.autocan.oudi.changan.ChanganTPMSFragment;
import com.hcn.autocan.oudi.landwind.LandWind_SettingFragment;
import com.hcn.autocan.oudi.honda.OudiHondaInfoFrag;
import com.hcn.autocan.oudi.honda.OudiHondaMediaFrag;
import com.hcn.autocan.oudi.jac.JacTPMSFragment;
import com.hcn.autocan.oudi.roewe.MG_AirSetFragment;
import com.hcn.autocan.oudi.roewe.MG_SettingFragment;
import com.hcn.autocan.oudi.baic.BAIC_AirSetFragment;
import com.hcn.autocan.oudi.jac.IEV6.JacIEV6TPMSFragment;
import com.hcn.autocan.oudi.jac.IEV6.Jac_IEV6_SettingFragment;
import com.hcn.util.Utility;

public class CanActivity extends FragmentActivity {
    private static final String TAG = "Can_MainActivity";
    private int READ_WRITE_GRANT = 0x10;
    private boolean isBound = false;
    private CanService mCanService = null;

    private FragmentManager fragmentManager;
    private BaseFragment mRootFragment = null;
    private BaseFragment mCurrentFragment = null;
    private String mToFragmentString = null;
    private final int add = 0x01;
    private final int dec = 0x02;
    //1280x800 九寸的底边高度
    private final String xt540Height190_800p = "190";
    private final String xt540Height195_800p = "195";
    //1280x720 mcc400 mnc034
    private final String xt540Height125_720p = "125";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");
        Intent intent = new Intent(this, CanService.class);
        bindService(intent, conn, BIND_AUTO_CREATE);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        CanApp.GetInstance().setActivity(this);

        setContentView(R.layout.main);

        if (Build.VERSION.SDK_INT >= HCNConstants.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            String height = Utility.getSystemProperty("ro.sys.customer.naviheight","0");
//            if (height.equals(xt540Height190_800p)&&Util.getProp("persist.sys.etheme_god","").equals("400") && Util.getProp("persist.sys.etheme_sub","").equals("34")){
//                updataRlytitle(dec,20);
//            }else if (height.equals(xt540Height195_800p)&&Util.getProp("persist.sys.etheme_god","").equals("400") && Util.getProp("persist.sys.etheme_sub","").equals("34")){
//                updataRlytitle(dec,25);
//            }else if (height.equals(xt540Height125_720p)&&Util.getProp("persist.sys.etheme_god","").equals("400") && Util.getProp("persist.sys.etheme_sub","").equals("34")){
//                updataRlytitle(add,45);
//            }

        }
        fragmentManager = getSupportFragmentManager();

        ProcessExtraData(getIntent());

        CanApp.mCurActivityStat = CanApp.stat_oncreat;

        if (Build.VERSION.SDK_INT >= HCNConstants.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                Log.e(TAG, "读或写文件权限未获取");
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE}, READ_WRITE_GRANT);
            }
        }
    }

    /**
     *
     * @param method 加法或者减法
     * @param height 调整的高度
     */
    private void updataRlytitle(int method ,int height) {
        RelativeLayout rlyTitle = findViewById(R.id.title);
        ViewGroup.LayoutParams params = rlyTitle.getLayoutParams();
        if (method == add){
            params.height = params.height + height;
        }else if (method == dec){
            params.height = params.height - height;
        }
        Log.v(  "YHF_TEST","height="+ height +""+ params.height + "" + params.width);
        rlyTitle.setLayoutParams(params);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
        CanApp.mCurActivityStat = CanApp.stat_onstart;
        if (mCurrentFragment == null && mRootFragment == null) {
            switchFragment(CanMenuFragment.class.getName());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        if (mToFragmentString != null) {
            switchFragment(mToFragmentString);
            mToFragmentString = null;
        }

        CanApp.mCurActivityStat = CanApp.stat_onResume;
        if (Util.isPort() && isMoreMenu()) {
            CanApp.air_show = true;
        } else {
            CanApp.air_show = false;
        }

        if (mCurrentFragment instanceof SyncFragment) {
            ((SyncFragment) mCurrentFragment).enterSyncFragment();
        }
    }

    public boolean isMoreMenu() {
        if (AutoCanBusType.eCBT_RAISE_VW == CanApp.getCanBusType()
                ||AutoCanBusType.eCBT_RAISE_VW_PQ_14PST_H == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_HW_NISSAN_NODATA == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_HW_NISSAN_2 == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_TOYOTA_HW_09RAV4_P == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_TOYOTA_HW_13RAV4_P == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_TOYOTA_HW_09HLD_AUTO_P == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_TOYOTA_HW_09HLD_MAN_P == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_TOYOTA_HW_14BD_AUTO_P == CanApp.getCanBusType()
                || AutoCanBusType.eCBT_TOYOTA_HW_14BD_MAN_P == CanApp.getCanBusType()
        ) {
            return false;
        }
        return true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
        CanApp.mCurActivityStat = CanApp.stat_onPause;
        CanApp.air_show = true;
        if (mCurrentFragment instanceof SyncFragment) {
            ((SyncFragment) mCurrentFragment).exitSyncFragment();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
        CanApp.mCurActivityStat = CanApp.stat_onStop;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        CanApp.mCurActivityStat = CanApp.stat_onDestroy;
        unbindService(conn);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        // TODO Auto-generated method stub
        super.onNewIntent(intent);
        Log.d(TAG, "onNewIntent");
        ProcessExtraData(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        boolean readGranted = true, writeGranted = true;
        for (int i = 0, j = permissions.length; i < j; i++) {
            if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                if (Manifest.permission.WRITE_EXTERNAL_STORAGE.equals(permissions[i])) {
                    writeGranted = false;
                } else if (Manifest.permission.READ_EXTERNAL_STORAGE.equals(permissions[i])) {
                    readGranted = false;
                }
            }
        }
        //权限回调
        if (requestCode == READ_WRITE_GRANT) {
            if (writeGranted == false || readGranted == false) {
                Toast.makeText(this, "Refuse to grant permission, some functions are not working properly", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void ProcessExtraData(Intent intent) {
        if (intent != null) {
            mToFragmentString = intent.getStringExtra("ToFragment");
        }
    }

    public CanService getCanService() {
        if (isBound) {
            return mCanService;
        } else {
            return null;
        }
    }

    public Fragment getCurrentFragment() {
        return mCurrentFragment;
    }

    public void switchFragment(String fragmentTag) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        Fragment targetFragment = fragmentManager.findFragmentByTag(fragmentTag);
        Log.d(TAG, "switchFragment fragmentTag = " + fragmentTag);

        if (targetFragment == null) {
            if (fragmentTag.equals(CanMenuFragment.class.getName())) {
                targetFragment = new CanMenuFragment();
            } else if (fragmentTag.equals(VWGolfSettingFragment.class.getName())) {// 大众MQB
                targetFragment = new VWGolfSettingFragment();
            } else if (fragmentTag.equals(VWGolfInfoFragment.class.getName())) {
                targetFragment = new VWGolfInfoFragment();
            } else if (fragmentTag.equals(AirSetFragment.class.getName())) {
                targetFragment = new AirSetFragment();
            } else if (fragmentTag.equals(VWInfoFragment.class.getName())) {// 大众
                targetFragment = new VWInfoFragment();
            } else if (fragmentTag.equals(VWEQFragment.class.getName())) {// 大众
                targetFragment = new VWEQFragment();
            } else if (fragmentTag.equals(ToyotaSettingFragment.class.getName())) {// 丰田
                targetFragment = new ToyotaSettingFragment();
            } else if (fragmentTag.equals(ToyotaOilFragment.class.getName())) {// 丰田
                targetFragment = new ToyotaOilFragment();
            } else if (fragmentTag.equals(ToyotaHistoryoilFragment.class.getName())) {// 丰田
                targetFragment = new ToyotaHistoryoilFragment();
            } else if (fragmentTag.equals(ToyotaOdbInfoFragment.class.getName())) {// 丰田
                targetFragment = new ToyotaOdbInfoFragment();
            } else if (fragmentTag.equals(ToyotaTPMSFragment.class.getName())) {// 丰田
                targetFragment = new ToyotaTPMSFragment();
            } else if (fragmentTag.equals(ToyotaEQFragment.class.getName())) {// 丰田
                targetFragment = new ToyotaEQFragment();
            } else if (fragmentTag.equals(ToyotaPowerFragment.class.getName())) {// 丰田
                targetFragment = new ToyotaPowerFragment();
            } else if (fragmentTag.equals(PeugeotOilFragment.class.getName())) {// 标志
                targetFragment = new PeugeotOilFragment();
            } else if (fragmentTag.equals(Peugeot_infoFragment.class.getName())) {
                targetFragment = new Peugeot_infoFragment();
            } else if (fragmentTag.equals(PeugeotCruiseFragment.class.getName())) {
                targetFragment = new PeugeotCruiseFragment();
            } else if (fragmentTag.equals(PeugeotLimitFragment.class.getName())) {
                targetFragment = new PeugeotLimitFragment();
            } else if (fragmentTag.equals(PeugeotSettingFragment.class.getName())) {
                targetFragment = new PeugeotSettingFragment();
            } else if (fragmentTag.equals(PeugeotWarnFragment.class.getName())) {
                targetFragment = new PeugeotWarnFragment();
            } else if (fragmentTag.equals(FIAT_Doblo15SettingFragment.class.getName())) {// 15Doblo
                targetFragment = new FIAT_Doblo15SettingFragment();
            } else if (fragmentTag.equals(FIAT_15Doblo_Oil_Fragment.class.getName())) {
                targetFragment = new FIAT_15Doblo_Oil_Fragment();
            } else if (fragmentTag.equals(FLAT_FiorinoUSBFragment.class.getName())) {// FIAT Fiorino
                targetFragment = new FLAT_FiorinoUSBFragment();
            } else if (fragmentTag.equals(HONDAOUSBFragment.class.getName())) {// 12CIVIC
                targetFragment = new HONDAOUSBFragment();
            } else if (fragmentTag.equals(HondaCompassFragment.class.getName())) {// 12CIVIC
                targetFragment = new HondaCompassFragment();
            } else if (fragmentTag.equals(CIVICI16CompassFragment.class.getName())) {// 16CIVIC
                targetFragment = new CIVICI16CompassFragment();
            } else if (fragmentTag.equals(CIVI_SettingFragment.class.getName())) {// 16CIVIC
                targetFragment = new CIVI_SettingFragment();
            } else if (fragmentTag.equals(CIVICI16_OIL_Fragment.class.getName())) {// 16CIVIC
                targetFragment = new CIVICI16_OIL_Fragment();
            } else if (fragmentTag.equals(CIVIC16Info.class.getName())) {// 16CIVIC
                targetFragment = new CIVIC16Info();
            } else if (fragmentTag.equals(HDF1_OIL_Fragment.class.getName())) {//HDF1
                targetFragment = new HDF1_OIL_Fragment();
            } else if (fragmentTag.equals(HDF1Info.class.getName())) {
                targetFragment = new HDF1Info();
            } else if (fragmentTag.equals(HDF1SettingFragment.class.getName())) {
                targetFragment = new HDF1SettingFragment();
            } else if (fragmentTag.equals(Yage9SettingFragment.class.getName())) {
                targetFragment = new Yage9SettingFragment();
            } else if (fragmentTag.equals(HW_NissanRuiqi6SettingFragment.class.getName())) {
                targetFragment = new HW_NissanRuiqi6SettingFragment();
            } else if (fragmentTag.equals(NazhijieSettingFragment.class.getName())) {
                targetFragment = new NazhijieSettingFragment();
            } else if (fragmentTag.equals(DogenGMSettingFrag.class.getName())) {
                targetFragment = new DogenGMSettingFrag();
            } else if (fragmentTag.equals(DogenGMOnStarFrag.class.getName())) {
                targetFragment = new DogenGMOnStarFrag();
            } else if (fragmentTag.equals(DogenGMInfoFrag.class.getName())) {
                targetFragment = new DogenGMInfoFrag();
            } else if (fragmentTag.equals(FragmentCarInfoFord.class.getName())) {
                targetFragment = new FragmentCarInfoFord();
            } else if (fragmentTag.equals(DogenFordInfoFrag.class.getName())) {
                targetFragment = new DogenFordInfoFrag();
            } else if (fragmentTag.equals(OudiHondaInfoFrag.class.getName())) {
                targetFragment = new OudiHondaInfoFrag();
            } else if (fragmentTag.equals(OudiHondaMediaFrag.class.getName())) {
                targetFragment = new OudiHondaMediaFrag();
            } else if (fragmentTag.equals(Ford12FiestaSettingFragment.class.getName())) {
                targetFragment = new Ford12FiestaSettingFragment();
            } else if (fragmentTag.equals(BYDSettingFragment.class.getName())) {
                targetFragment = new BYDSettingFragment();
            } else if (fragmentTag.equals(DFJYSettingFragment.class.getName())) {
                targetFragment = new DFJYSettingFragment();
            } else if (fragmentTag.equals(DFFSCarInfoFragment.class.getName())) {
                targetFragment = new DFFSCarInfoFragment();
            } else if (fragmentTag.equals(DFFG580InfoFragment.class.getName())) {
                targetFragment = new DFFG580InfoFragment();
            } else if (fragmentTag.equals(DFFDMX6CarInfoFragment.class.getName())) {
                targetFragment = new DFFDMX6CarInfoFragment();
            } else if (fragmentTag.equals(DFFDMX6AirInfoFragment.class.getName())) {
                targetFragment = new DFFDMX6AirInfoFragment();
            } else if (fragmentTag.equals(DFJYOilInfoFragment.class.getName())) {
                targetFragment = new DFJYOilInfoFragment();
            } else if (fragmentTag.equals(CRV15SettingFragment.class.getName())) {
                targetFragment = new CRV15SettingFragment();
            } else if (fragmentTag.equals(CRV12_UsbFragment.class.getName())) {
                targetFragment = new CRV12_UsbFragment();
            } else if (fragmentTag.equals(HDF1EQFragment.class.getName())) {
                targetFragment = new HDF1EQFragment();
            } else if (fragmentTag.equals(HDF1_AirSetFragment.class.getName())) {
                targetFragment = new HDF1_AirSetFragment();
            } else if (fragmentTag.equals(OdysseyInfoFragment.class.getName())) {
                targetFragment = new OdysseyInfoFragment();
            } else if (fragmentTag.equals(Besturn12B90_AirFragment.class.getName())) {
                targetFragment = new Besturn12B90_AirFragment();
            } else if (fragmentTag.equals(Besturn14B70TimeSetFrag.class.getName())) {
                targetFragment = new Besturn14B70TimeSetFrag();
            } else if (fragmentTag.equals(Daojun7YageInfoFragment.class.getName())) {
                targetFragment = new Daojun7YageInfoFragment();
            } else if (fragmentTag.equals(Daojun7YageAirFragment.class.getName())) {
                targetFragment = new Daojun7YageAirFragment();
            } else if (fragmentTag.equals(DogenCrownInfoFragment.class.getName())) {
                targetFragment = new DogenCrownInfoFragment();
            } else if (fragmentTag.equals(DogenCrownEQFragment.class.getName())) {
                targetFragment = new DogenCrownEQFragment();
            } else if (fragmentTag.equals(DogenCrownDISCFragment.class.getName())) {
                targetFragment = new DogenCrownDISCFragment();
            } else if (fragmentTag.equals(DogenCrownAirsetFragment.class.getName())) {
                targetFragment = new DogenCrownAirsetFragment();
            } else if (fragmentTag.equals(DogenBYDInfoFragment.class.getName())) {
                targetFragment = new DogenBYDInfoFragment();
            } else if (fragmentTag.equals(DogenBYDAirFragment.class.getName())) {
                targetFragment = new DogenBYDAirFragment();
            } else if (fragmentTag.equals(XBSHondaYage8OilFragment.class.getName())) {
                targetFragment = new XBSHondaYage8OilFragment();
            } else if (fragmentTag.equals(XBSHondaCarRadioFragment.class.getName())) {
                targetFragment = new XBSHondaCarRadioFragment();
            } else if (fragmentTag.equals(XBSHondaYage9RadioFragment.class.getName())) {
                targetFragment = new XBSHondaYage9RadioFragment();
            } else if (fragmentTag.equals(XBSHondaCarCDFragment.class.getName())) {
                targetFragment = new XBSHondaCarCDFragment();
            } else if (fragmentTag.equals(XBSNissanCarRadioFragment.class.getName())) {
                targetFragment = new XBSNissanCarRadioFragment();
            } else if (fragmentTag.equals(HW_ChangAn_CX70_AirFrag.class.getName())) {
                targetFragment = new HW_ChangAn_CX70_AirFrag();
            } else if (fragmentTag.equals(HW_ChangAnCX70_InfoFrag.class.getName())) {
                targetFragment = new HW_ChangAnCX70_InfoFrag();
            } else if (fragmentTag.equals(HW_Changan_CX70_TPMSFragment.class.getName())) {
                targetFragment = new HW_Changan_CX70_TPMSFragment();
            } else if (fragmentTag.equals(OpelGeneralSetting.class.getName())) {// Opel General
                targetFragment = new OpelGeneralSetting();
            } else if (fragmentTag.equals(FocusSettingFragment.class.getName())) {// 12Focus
                targetFragment = new FocusSettingFragment();
            } else if (fragmentTag.equals(FocusInfoFragment.class.getName())) {// 12Focus
                targetFragment = new FocusInfoFragment();
            } else if (fragmentTag.equals(FocusActiveParkFragment.class.getName())) {// 12Focus
                targetFragment = new FocusActiveParkFragment();
            } else if (fragmentTag.equals(GMSettingFragment.class.getName())) {// GM
                targetFragment = new GMSettingFragment();
            } else if (fragmentTag.equals(GMCompassFragment.class.getName())) {// GM
                targetFragment = new GMCompassFragment();
            } else if (fragmentTag.equals(GMInfoFragment.class.getName())) {// GM
                targetFragment = new GMInfoFragment();
            } else if (fragmentTag.equals(GMTpmsFragment.class.getName())) {// GM
                targetFragment = new GMTpmsFragment();
            } else if (fragmentTag.equals(GM_AirSetFragment.class.getName())) {// GM
                targetFragment = new GM_AirSetFragment();
            } else if (fragmentTag.equals(KiaEQFragment.class.getName())) {// KIA
                targetFragment = new KiaEQFragment();
            } else if (fragmentTag.equals(KiaBluelinkFragment.class.getName())) {// KIA
                targetFragment = new KiaBluelinkFragment();
            } else if (fragmentTag.equals(Mazda14CDFragment.class.getName())) {// 14Mazda
                targetFragment = new Mazda14CDFragment();
            } else if (fragmentTag.equals(JeepSettingFragment.class.getName())) {// 14Mazda
                targetFragment = new JeepSettingFragment();
            } else if (fragmentTag.equals(GMOnstarFragment_Raise.class.getName())) {// GM
                targetFragment = new GMOnstarFragment_Raise();
            }  else if (fragmentTag.equals(LuZheng_GMOnstarFragment.class.getName())) {// GM
                targetFragment = new LuZheng_GMOnstarFragment();
            }  else if (fragmentTag.equals(LuZheng_GMOnstarFragment_GMC.class.getName())) {// GM
                targetFragment = new LuZheng_GMOnstarFragment_GMC();
            } else if (fragmentTag.equals(TpmsFragment_HT.class.getName())) {
                targetFragment = new TpmsFragment_HT();
            } else if (fragmentTag.equals(UIEQFragment.class.getName())) {// GM
                targetFragment = new UIEQFragment();
            } else if (fragmentTag.equals(VWGolfInfoFragmentRaise.class.getName())) {
                targetFragment = new VWGolfInfoFragmentRaise();
            } else if (fragmentTag.equals(RaiseVW_MQB_PowerFragment.class.getName())) {
                targetFragment = new RaiseVW_MQB_PowerFragment();
            } else if (fragmentTag.equals(ElectricManagementFragment.class.getName())) {
                targetFragment = new ElectricManagementFragment();
            } else if (fragmentTag.equals(SimpleSoftJeepCDFragment.class.getName())) {
                targetFragment = new SimpleSoftJeepCDFragment();
            } else if (fragmentTag.equals(HiworldFordCdFragment.class.getName())) {
                targetFragment = new HiworldFordCdFragment();
            } else if (fragmentTag.equals(HiworldFordRadioFragment.class.getName())) {
                targetFragment = new HiworldFordRadioFragment();
            } else if (fragmentTag.equals(LuzhengBmwCDFragment.class.getName())) {
                targetFragment = new LuzhengBmwCDFragment();
            } else if (fragmentTag.equals(Fragment_ODS.class.getName())) {
                targetFragment = new Fragment_ODS();
            } else if (fragmentTag.equals(CanCDFragment.class.getName())) {
                targetFragment = new CanCDFragment();
            } else if (fragmentTag.equals(CD_Raise_JeepFragment.class.getName())) {
                targetFragment = new CD_Raise_JeepFragment();
            } else if (fragmentTag.equals(CarInfoFragment.class.getName())) {
                targetFragment = new CarInfoFragment();
            } else if (fragmentTag.equals(CarInfoUIFragment.class.getName())) {
                targetFragment = new CarInfoUIFragment();
            } else if (fragmentTag.equals(OpelCarPcFragment.class.getName())) {
                targetFragment = new OpelCarPcFragment();
            } else if (fragmentTag.equals(BaicEC5PowerFragment.class.getName())) {
                targetFragment = new BaicEC5PowerFragment();
            } else if (fragmentTag.equals(DFCarFaultFragment.class.getName())) {
                targetFragment = new DFCarFaultFragment();
            } else if (fragmentTag.equals(OilFragment_R_Honda.class.getName())) {
                targetFragment = new OilFragment_R_Honda();
            } else if (fragmentTag.equals(OilFragment_BNR_Honda.class.getName())) {
                targetFragment = new OilFragment_BNR_Honda();
            } else if (fragmentTag.equals(OilFragment_History_BNR_Hondar.class.getName())) {
                targetFragment = new OilFragment_History_BNR_Hondar();
            } else if (fragmentTag.equals(OilFragment_History_R_Hondar.class.getName())) {
                targetFragment = new OilFragment_History_R_Hondar();
            } else if (fragmentTag.equals(LuZhengLexusisOilFragment.class.getName())) {
                targetFragment = new LuZhengLexusisOilFragment();
            } else if (fragmentTag.equals(LuZhengLexusisHistoryOilFragment.class.getName())) {
                targetFragment = new LuZhengLexusisHistoryOilFragment();
            } else if (fragmentTag.equals(CarPCFragment.class.getName())) {
                targetFragment = new CarPCFragment();
            } else if (fragmentTag.equals(MemSpeedFragment.class.getName())) {
                targetFragment = new MemSpeedFragment();
            } else if (fragmentTag.equals(AudioCtrlFragment.class.getName())) {
                targetFragment = new AudioCtrlFragment();
            } else if (fragmentTag.equals(WarnFragment.class.getName())) {
                targetFragment = new WarnFragment();
            } else if (fragmentTag.equals(Nissan_HW_EQFragment.class.getName())) {
                targetFragment = new Nissan_HW_EQFragment();
            } else if (fragmentTag.equals(Nissan_HW_SettingFragment.class.getName())) {
                targetFragment = new Nissan_HW_SettingFragment();
            } else if (fragmentTag.equals(Nissan_HW_AirSetFragment.class.getName())) {
                targetFragment = new Nissan_HW_AirSetFragment();
            } else if (fragmentTag.equals(VWInfoFragment_hiworld.class.getName())) {
                targetFragment = new VWInfoFragment_hiworld();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.Toyota.ToyotaOilFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.Toyota.ToyotaOilFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.Toyota.ToyotaHistoryoilFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.Toyota.ToyotaHistoryoilFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.Toyota.ToyotaEQFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.Toyota.ToyotaEQFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.Toyota.ToyotaAirSetFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.Toyota.ToyotaAirSetFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.Toyota.ToyotaPowerFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.Toyota.ToyotaPowerFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.Toyota.ToyotaTPMSFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.Toyota.ToyotaTPMSFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.Mazda.MazdaEQFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.Mazda.MazdaEQFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.Mazda.MazdaClockFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.Mazda.MazdaClockFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.Mazda.MazdaCDFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.Mazda.MazdaCDFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.Mazda.MazdaAxelaOilFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.Mazda.MazdaAxelaOilFragment();
            } else if (fragmentTag.equals(RadioFragment.class.getName())) {
                targetFragment = new RadioFragment();
            } else if (fragmentTag.equals(CDFragment.class.getName())) {
                targetFragment = new CDFragment();
            } else if (fragmentTag.equals(AirFragment.class.getName())) {
                targetFragment = new AirFragment();
            } else if (fragmentTag.equals(EQFragment.class.getName())) {
                targetFragment = new EQFragment();
            } else if (fragmentTag.equals(HW_SettingFragmet.class.getName())) {
                targetFragment = new HW_SettingFragmet();
            } else if (fragmentTag.equals(MixPowerFragment.class.getName())) {
                targetFragment = new MixPowerFragment();
            } else if (fragmentTag.equals(BYD_PM25_Fragment.class.getName())) {
                targetFragment = new BYD_PM25_Fragment();
            } else if (fragmentTag.equals(BYD_ClockFragment.class.getName())) {
                targetFragment = new BYD_ClockFragment();
            } else if (fragmentTag.equals(Fragment_AirSetMondeo.class.getName())) {
                targetFragment = new Fragment_AirSetMondeo();
            } else if (fragmentTag.equals(CarInfoFragment_haval.class.getName())) {
                targetFragment = new CarInfoFragment_haval();
            } else if (fragmentTag.equals(TpmsFragment.class.getName())) {// GM
                targetFragment = new TpmsFragment();
            } else if (fragmentTag.equals(OnStarFragment.class.getName())) {
                targetFragment = new OnStarFragment();
            } else if (fragmentTag.equals(OnStarPortFragment.class.getName())) {
                targetFragment = new OnStarPortFragment();
            } else if (fragmentTag.equals(EnergyInfoFragment.class.getName())) {
                targetFragment = new EnergyInfoFragment();
            } else if (fragmentTag.equals(JACChargeFragment.class.getName())) {
                targetFragment = new JACChargeFragment();
            } else if (fragmentTag.equals(Hyundai_KIAEQFragment.class.getName())) {
                targetFragment = new Hyundai_KIAEQFragment();
            } else if (fragmentTag.equals(Fragment_AirSetAll.class.getName())) {
                targetFragment = new Fragment_AirSetAll();
            } else if (fragmentTag.equals(HyundaiKia_AirSetFragment.class.getName())) {
                targetFragment = new HyundaiKia_AirSetFragment();
            } else if (fragmentTag.equals(LandwindSettingFragment.class.getName())) {
                targetFragment = new LandwindSettingFragment();
            } else if (fragmentTag.equals(LandWindTPMSFragment.class.getName())) {
                targetFragment = new LandWindTPMSFragment();
            } else if (fragmentTag.equals(Landwind_AirSetFragment.class.getName())) {
                targetFragment = new Landwind_AirSetFragment();
            } else if (fragmentTag.equals(LiFanSettingFragment.class.getName())) {
                targetFragment = new LiFanSettingFragment();
            } else if (fragmentTag.equals(SouEastSettingFragment.class.getName())) {
                targetFragment = new SouEastSettingFragment();
            } else if (fragmentTag.equals(SouEast_OIL_Fragment.class.getName())) {
                targetFragment = new SouEast_OIL_Fragment();
            } else if (fragmentTag.equals(SouEastTPMSFragment.class.getName())) {
                targetFragment = new SouEastTPMSFragment();
            } else if (fragmentTag.equals(SouEast_Speed_Fragment.class.getName())) {
                targetFragment = new SouEast_Speed_Fragment();
            } else if (fragmentTag.equals(DFM18S560SettingFrag.class.getName())) {
                targetFragment = new DFM18S560SettingFrag();
            } else if (fragmentTag.equals(VWGolfInfoFragment_Hiwold.class.getName())) {
                targetFragment = new VWGolfInfoFragment_Hiwold();
            } else if (fragmentTag.equals(AirSetFragment_Golf_Hiwold.class.getName())) {
                targetFragment = new AirSetFragment_Golf_Hiwold();
            } else if (fragmentTag.equals(VW_GolfTPMSFragment.class.getName())) {
                targetFragment = new VW_GolfTPMSFragment();
            } else if (fragmentTag.equals(HanTenTPMSFragment.class.getName())) {
                targetFragment = new HanTenTPMSFragment();
            } else if (fragmentTag.equals(MAXUSSettingFragment.class.getName())) {
                targetFragment = new MAXUSSettingFragment();
            } else if (fragmentTag.equals(CDInfoFragment.class.getName())) {
                targetFragment = new CDInfoFragment();
            } else if (fragmentTag.equals(CanRadioFragment.class.getName())) {
                targetFragment = new CanRadioFragment();
            } else if (fragmentTag.equals(NissanTeanaEQFragment.class.getName())) {
                targetFragment = new NissanTeanaEQFragment();
            } else if (fragmentTag.equals(Nissan_OIL_Fragment.class.getName())) {
                targetFragment = new Nissan_OIL_Fragment();
            } else if (fragmentTag.equals(NissanRaiseEQFragment.class.getName())) {
                targetFragment = new NissanRaiseEQFragment();
            } else if (fragmentTag.equals(NissanRaiseCDInfoFragment.class.getName())) {
                targetFragment = new NissanRaiseCDInfoFragment();
            } else if (fragmentTag.equals(Roewe_AirSetFragment.class.getName())) {
                targetFragment = new Roewe_AirSetFragment();
            } else if (fragmentTag.equals(RoeweSettingFragment.class.getName())) {
                targetFragment = new RoeweSettingFragment();
            } else if (fragmentTag.equals(BaojunSettingFragment.class.getName())) {
                targetFragment = new BaojunSettingFragment();
            } else if (fragmentTag.equals(HGWarnFragment.class.getName())) {
                targetFragment = new HGWarnFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.jeep.EQFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.jeep.EQFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.hiworld.jeep.JeepCDFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.hiworld.jeep.JeepCDFragment();
            } else if (fragmentTag.equals(HerdsmanCarInfoFragment.class.getName())) {
                targetFragment = new HerdsmanCarInfoFragment();
            } else if (fragmentTag.equals(HaiMa_AirSetFragment.class.getName())) {
                targetFragment = new HaiMa_AirSetFragment();
            } else if (fragmentTag.equals(ZotyeTPMSFragment.class.getName())) {
                targetFragment = new ZotyeTPMSFragment();
            } else if (fragmentTag.equals(ZotyeWarnFragment.class.getName())) {
                targetFragment = new ZotyeWarnFragment();
            } else if (fragmentTag.equals(ZhonghuaSettingFragment.class.getName())) {
                targetFragment = new ZhonghuaSettingFragment();
            } else if (fragmentTag.equals(CherySettingFragment.class.getName())) {
                targetFragment = new CherySettingFragment();
            } else if (fragmentTag.equals(CheryAirSetFragment.class.getName())) {
                targetFragment = new CheryAirSetFragment();
            } else if (fragmentTag.equals(CheryCarInfoFragment.class.getName())) {
                targetFragment = new CheryCarInfoFragment();
            } else if (fragmentTag.equals(Crown12AirsetFragment.class.getName())) {
                targetFragment = new Crown12AirsetFragment();
            } else if (fragmentTag.equals(Crown12EQFragment.class.getName())) {
                targetFragment = new Crown12EQFragment();
            } else if (fragmentTag.equals(S5SettingFragment.class.getName())) {
                targetFragment = new S5SettingFragment();
            } else if (fragmentTag.equals(RenaultCarInfoFragment.class.getName())) {
                targetFragment = new RenaultCarInfoFragment();
            } else if (fragmentTag.equals(Baic_AirSetFragment.class.getName())) {
                targetFragment = new Baic_AirSetFragment();
            } else if (fragmentTag.equals(Baic_HS_AirSettingFragment.class.getName())) {
                targetFragment = new Baic_HS_AirSettingFragment();
            } else if (fragmentTag.equals(Baic_HS_SettingFragment.class.getName())) {
                targetFragment = new Baic_HS_SettingFragment();
            } else if (fragmentTag.equals(Baic_CarInfoFragment.class.getName())) {
                targetFragment = new Baic_CarInfoFragment();
            } else if (fragmentTag.equals(Byd_AirSetFragment.class.getName())) {
                targetFragment = new Byd_AirSetFragment();
            } else if (fragmentTag.equals(Byd_SettingFragment.class.getName())) {
                targetFragment = new Byd_SettingFragment();
            } else if (fragmentTag.equals(Byd_PmFragment.class.getName())) {
                targetFragment = new Byd_PmFragment();
            } else if (fragmentTag.equals(MitsubishiEQFragment.class.getName())) {
                targetFragment = new MitsubishiEQFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.oudi.landwind.Landwind_AirSetFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.oudi.landwind.Landwind_AirSetFragment();
            } else if (fragmentTag.equals(LandWind_SettingFragment.class.getName())) {
                targetFragment = new LandWind_SettingFragment();
            } else if (fragmentTag.equals(com.hcn.autocan.oudi.landwind.LandWindTPMSFragment.class.getName())) {
                targetFragment = new com.hcn.autocan.oudi.landwind.LandWindTPMSFragment();
            } else if (fragmentTag.equals(ChanganTPMSFragment.class.getName())) {
                targetFragment = new ChanganTPMSFragment();
            } else if (fragmentTag.equals(JacTPMSFragment.class.getName())) {
                targetFragment = new JacTPMSFragment();
            } else if (fragmentTag.equals(MG_SettingFragment.class.getName())) {
                targetFragment = new MG_SettingFragment();
            } else if (fragmentTag.equals(MG_AirSetFragment.class.getName())) {
                targetFragment = new MG_AirSetFragment();
            } else if (fragmentTag.equals(BAIC_AirSetFragment.class.getName())) {
                targetFragment = new BAIC_AirSetFragment();
            } else if (fragmentTag.equals(Jac_IEV6_SettingFragment.class.getName())) {
                targetFragment = new Jac_IEV6_SettingFragment();
            } else if (fragmentTag.equals(JacIEV6TPMSFragment.class.getName())) {
                targetFragment = new JacIEV6TPMSFragment();
            } else if (fragmentTag.equals(AirSetFragment_raise_Renault.class.getName())) {
                targetFragment = new AirSetFragment_raise_Renault();
            } else if (fragmentTag.equals(FordEQFragment.class.getName())) {
                targetFragment = new FordEQFragment();
            } else if (fragmentTag.equals(Raise_CarPCFragment.class.getName())) {
                targetFragment = new Raise_CarPCFragment();
            } else if (fragmentTag.equals(RaisePeugoetControllerFragment.class.getName())) {
                targetFragment = new RaisePeugoetControllerFragment();
            } else if (fragmentTag.equals(RaisePeugoetEQFragment.class.getName())) {
                targetFragment = new RaisePeugoetEQFragment();
            } else if (fragmentTag.equals(Raise_MemSpeedFragment.class.getName())) {
                targetFragment = new Raise_MemSpeedFragment();
            } else if (fragmentTag.equals(Raise_ToyotaOilFragment.class.getName())) {
                targetFragment = new Raise_ToyotaOilFragment();
            } else if (fragmentTag.equals(Raise_ToyotaHistoryoilFragment.class.getName())) {
                targetFragment = new Raise_ToyotaHistoryoilFragment();
            } else if (fragmentTag.equals(Raise_ToyotaPowerFragment.class.getName())) {
                targetFragment = new Raise_ToyotaPowerFragment();
            } else if (fragmentTag.equals(Raise_ToyotaTPMSFragment.class.getName())) {
                targetFragment = new Raise_ToyotaTPMSFragment();
            } else if (fragmentTag.equals(Raise_ToyotaEQFragment.class.getName())) {
                targetFragment = new Raise_ToyotaEQFragment();
            } else if (fragmentTag.equals(Raise_ToyotaCDFragment.class.getName())) {
                targetFragment = new Raise_ToyotaCDFragment();
            } else if (fragmentTag.equals(Raise_ToyotaScreenFragment.class.getName())) {
                targetFragment = new Raise_ToyotaScreenFragment();
            } else if (fragmentTag.equals(Besturn_AirFragment.class.getName())) {
                targetFragment = new Besturn_AirFragment();
            } else if (fragmentTag.equals(ODBInfoFragment.class.getName())) {
                targetFragment = new ODBInfoFragment();
            } else if (fragmentTag.equals(AirSetFragmentGS4_18.class.getName())) {
                targetFragment = new AirSetFragmentGS4_18();
            } else if (fragmentTag.equals(AirSeathotSetFragment_GS4.class.getName())) {
                targetFragment = new AirSeathotSetFragment_GS4();
            } else if (fragmentTag.equals(MazdaTimeSetFragment.class.getName())) {
                targetFragment = new MazdaTimeSetFragment();
            } else if (fragmentTag.equals(OilFragment_XBS_Honda.class.getName())) {
                targetFragment = new OilFragment_XBS_Honda();
            } else if (fragmentTag.equals(OilFragment_History_XBS_Hondar.class.getName())) {
                targetFragment = new OilFragment_History_XBS_Hondar();
            } else if (fragmentTag.equals(OilFragment_XBS_Honda_24.class.getName())) {
                targetFragment = new OilFragment_XBS_Honda_24();
            } else if (fragmentTag.equals(OilFragment_History_XBS_Honda_24.class.getName())) {
                targetFragment = new OilFragment_History_XBS_Honda_24();
            } else if (fragmentTag.equals(BNBN_BatteryFragment.class.getName())) {
                targetFragment = new BNBN_BatteryFragment();
            } else if (fragmentTag.equals(MazdaCarInfoFragment.class.getName())) {
                targetFragment = new MazdaCarInfoFragment();
            } else if (fragmentTag.equals(MazdaOilFragment.class.getName())) {
                targetFragment = new MazdaOilFragment();
            } else if (fragmentTag.equals(XBS_MazdaCDFragment.class.getName())) {
                targetFragment = new XBS_MazdaCDFragment();
            } else if (fragmentTag.equals(Bnr_ODBInfoFragment.class.getName())) {
                targetFragment = new Bnr_ODBInfoFragment();
            } else if (fragmentTag.equals(BnrCarInfoFragment.class.getName())) {
                targetFragment = new BnrCarInfoFragment();
            } else if (fragmentTag.equals(BnrPEPSInfoFragment.class.getName())) {
                targetFragment = new BnrPEPSInfoFragment();
            } else if (fragmentTag.equals(BNR_Mazda_CD_Fragment.class.getName())) {
                targetFragment = new BNR_Mazda_CD_Fragment();
            } else if (fragmentTag.equals(BNR_Mazda_Oil_Fragment.class.getName())) {
                targetFragment = new BNR_Mazda_Oil_Fragment();
            } else if (fragmentTag.equals(BnrPM25Fragment.class.getName())) {
                targetFragment = new BnrPM25Fragment();
            } else if (fragmentTag.equals(GMOnstarFragment_Bnr.class.getName())) {
                targetFragment = new GMOnstarFragment_Bnr();
            } else if (fragmentTag.equals(Bnr_GMTPMSFragment.class.getName())) {
                targetFragment = new Bnr_GMTPMSFragment();
            } else if (fragmentTag.equals(FragmentCD_BNR_12CROWN.class.getName())) {
                targetFragment = new FragmentCD_BNR_12CROWN();
            }else if (fragmentTag.equals(FragmentCDLexusisToyota.class.getName())) {
                targetFragment = new FragmentCDLexusisToyota();
            } else if (fragmentTag.equals(Fragment_AirSetToyota.class.getName())) {
                targetFragment = new Fragment_AirSetToyota();
            } else if (fragmentTag.equals(RaiseMitsubishiEQFragment.class.getName())) {
                targetFragment = new RaiseMitsubishiEQFragment();
            } else if (fragmentTag.equals(UIEQFragment_OUDI.class.getName())) {
                targetFragment = new UIEQFragment_OUDI();
            } else if (fragmentTag.equals(RSW_BYD_Fully_PM25_Fragment.class.getName())) {
                targetFragment = new RSW_BYD_Fully_PM25_Fragment();
            } else if (fragmentTag.equals(BNR_CarPCFragment.class.getName())) {
                targetFragment = new BNR_CarPCFragment();
            } else if (fragmentTag.equals(BNR_MemSpeedFragment.class.getName())) {
                targetFragment = new BNR_MemSpeedFragment();
            } else if (fragmentTag.equals(Bnr_VW_MQBGolf_InfoFragment.class.getName())) {
                targetFragment = new Bnr_VW_MQBGolf_InfoFragment();
            } else if (fragmentTag.equals(RAISE_12CRV_USBFragment.class.getName())) {
                targetFragment = new RAISE_12CRV_USBFragment();
            } else if (fragmentTag.equals(RAISE_Honda_CompassFragment.class.getName())) {
                targetFragment = new RAISE_Honda_CompassFragment();
            } else if (fragmentTag.equals(RaiseMazdaOilFragment.class.getName())) {
                targetFragment = new RaiseMazdaOilFragment();
            } else if (fragmentTag.equals(RaiseMazdaCDFragment.class.getName())) {
                targetFragment = new RaiseMazdaCDFragment();
            } else if (fragmentTag.equals(RSW_Mazda_DVD_Fragment.class.getName())) {
                targetFragment = new RSW_Mazda_DVD_Fragment();
            } else if (fragmentTag.equals(BNR_DongFeng_Car_Set_Fragment.class.getName())) {
                targetFragment = new BNR_DongFeng_Car_Set_Fragment();
            } else if (fragmentTag.equals(ODUniveralTPMSFragment.class.getName())) {
                targetFragment = new ODUniveralTPMSFragment();
            } else if (fragmentTag.equals(NewEnergyFragment.class.getName())) {
                targetFragment = new NewEnergyFragment();
            } else if (fragmentTag.equals(CustomizedFragment.class.getName())) {
                targetFragment = new CustomizedFragment();
            } else if (fragmentTag.equals(GMOnstarFragment_SimpleSoft.class.getName())) {
                targetFragment = new GMOnstarFragment_SimpleSoft();
            } else if (fragmentTag.equals(XFY_ToyotaOilFragment.class.getName())) {
                targetFragment = new XFY_ToyotaOilFragment();
            } else if (fragmentTag.equals(XFY_ToyotaHistoryoilFragment.class.getName())) {
                targetFragment = new XFY_ToyotaHistoryoilFragment();
            } else if (fragmentTag.equals(XFY_ToyotaPowerFragment.class.getName())) {
                targetFragment = new XFY_ToyotaPowerFragment();
            } else if (fragmentTag.equals(XFY_Honda_OilFragment.class.getName())) {
                targetFragment = new XFY_Honda_OilFragment();
            } else if (fragmentTag.equals(XFY_Hondar_OilFragment_History.class.getName())) {
                targetFragment = new XFY_Hondar_OilFragment_History();
            } else if (fragmentTag.equals(HWInfinitiCarRadioFragment.class.getName())) {
                targetFragment = new HWInfinitiCarRadioFragment();
            } else if (fragmentTag.equals(Raise_FocusActiveParkFragment.class.getName())) {
                targetFragment = new Raise_FocusActiveParkFragment();
            } else if (fragmentTag.equals(HW_INFINITI_CD_Fragment.class.getName())) {
                targetFragment = new HW_INFINITI_CD_Fragment();
            } else if (fragmentTag.equals(HC_LCD_Fragment.class.getName())) {
                targetFragment = new HC_LCD_Fragment();
            } else if (fragmentTag.equals(RaiseKiaNewEnergyFragment.class.getName())) {
                targetFragment = new RaiseKiaNewEnergyFragment();
            } else if (fragmentTag.equals(RZCFordRadioFragment.class.getName())) {
                targetFragment = new RZCFordRadioFragment();
            } else if (fragmentTag.equals(RZCFordCDFragment.class.getName())) {
                targetFragment = new RZCFordCDFragment();
            } else if (fragmentTag.equals(RZC_Mazda_CarPCFragment.class.getName())) {
                targetFragment = new RZC_Mazda_CarPCFragment();
            } else if (fragmentTag.equals(DJ_HondaSpiriorRadioFrag.class.getName())) {
                targetFragment = new DJ_HondaSpiriorRadioFrag();
            } else if (fragmentTag.equals(XC_HondaRadioFragment.class.getName())) {
                targetFragment = new XC_HondaRadioFragment();
            } else if (fragmentTag.equals(XC_HondaDisplayFragment.class.getName())) {
                targetFragment = new XC_HondaDisplayFragment();
            } else if (fragmentTag.equals(XC_HondaCdFragment.class.getName())) {
                targetFragment = new XC_HondaCdFragment();
            } else if (fragmentTag.equals(DG_Mazda_DVD_Fragment.class.getName())) {
                targetFragment = new DG_Mazda_DVD_Fragment();
            } else if (fragmentTag.equals(XC_ToyotaRadioFragment.class.getName())) {
                targetFragment = new XC_ToyotaRadioFragment();
            }else if (fragmentTag.equals(VirtualButtonFragment.class.getName())) {
                targetFragment = new VirtualButtonFragment();
            } else if (fragmentTag.equals(RaiseFordHybridPowerFrag.class.getName())) {
                targetFragment = new RaiseFordHybridPowerFrag();
            } else if (fragmentTag.equals(DogenSoueastOilFragment.class.getName())) {
                targetFragment = new DogenSoueastOilFragment();
            } else if (fragmentTag.equals(RaiseHondaScreenInfoFragment.class.getName())) {
                targetFragment = new RaiseHondaScreenInfoFragment();
            } else if (fragmentTag.equals(DogenKiaBluelinkFragment.class.getName())) {
                targetFragment = new DogenKiaBluelinkFragment();
            } else if (fragmentTag.equals(DJ_VM_InfoFragment.class.getName())) {
                targetFragment = new DJ_VM_InfoFragment();
            } else if (fragmentTag.equals(XBS_FuelFragment.class.getName())) {
                targetFragment = new XBS_FuelFragment();
            } else if (fragmentTag.equals(SyncFragment.class.getName())) {
                targetFragment = new SyncFragment();
            }else if(fragmentTag.equals(RaiseYemaSettingFragment.class.getName())){
                targetFragment = new RaiseYemaSettingFragment();
            }else if(fragmentTag.equals(RaiseYemaAirSettingFragment.class.getName())){
                targetFragment = new RaiseYemaAirSettingFragment();
            }else if(fragmentTag.equals(AtmosphereLampFragmet.class.getName())){
                targetFragment = new AtmosphereLampFragmet();
            }else if(fragmentTag.equals(CanUSBFragment.class.getName())){
                targetFragment = new CanUSBFragment();
            }else if(fragmentTag.equals(CanOILFragment.class.getName())){
                targetFragment = new CanOILFragment();
            }else if(fragmentTag.equals(CanDisplayFragment.class.getName())){
                targetFragment = new CanDisplayFragment();
            }else if(fragmentTag.equals(FragmentAirSetRaiseChery.class.getName())){
                targetFragment = new FragmentAirSetRaiseChery();
            }else if(fragmentTag.equals(RaiseCabinFragment.class.getName())){
                targetFragment = new RaiseCabinFragment();
            }else if(fragmentTag.equals(FilterInfoUIFragment.class.getName())) {
                targetFragment = new FilterInfoUIFragment();
            }else if(fragmentTag.equals(FordChairSettingFragment.class.getName())){
                targetFragment = new FordChairSettingFragment();
            }else if(fragmentTag.equals(Raise_GeelyPowerFragment.class.getName())){
                targetFragment = new Raise_GeelyPowerFragment();
            }else if(fragmentTag.equals(RaiseFordChairSettingFragment.class.getName())){
                targetFragment = new RaiseFordChairSettingFragment();
            }else if(fragmentTag.equals(LuzhengFordChairSettingFragment.class.getName())){
                targetFragment = new LuzhengFordChairSettingFragment();
            }else if(fragmentTag.equals(JeepChargeFragment.class.getName())){
                targetFragment = new JeepChargeFragment();
            }else if (fragmentTag.equals(SelfTestFragment.class.getName())) {
                targetFragment = new SelfTestFragment();
            }else if (fragmentTag.equals(HDF1PowerFragment.class.getName())){
                targetFragment = new  HDF1PowerFragment();
            } else if (fragmentTag.equals(HW_CompassFragment.class.getName())) {
                targetFragment = new HW_CompassFragment();
            }else if (fragmentTag.equals(HyundaiPowerFragment.class.getName())) {
                targetFragment = new HyundaiPowerFragment();
            } else if (fragmentTag.equals(ChargeFragment.class.getName())) {
                targetFragment = new ChargeFragment();
            } else if (fragmentTag.equals(Fragment_AirSet_Chair.class.getName())) {
                targetFragment = new Fragment_AirSet_Chair();
            }
        }

        if (targetFragment != null) {
            if (targetFragment instanceof SyncFragment) {
                //回调进入sync事件
                ((SyncFragment) targetFragment).enterSyncFragment();
            }
            if (mRootFragment == null) {
                mRootFragment = (BaseFragment) targetFragment;
            }
            if (!targetFragment.isAdded()) {
                // 第一次使用switchFragment()时currentFragment为null，所以要判断一下
                if (mCurrentFragment != null) {
                    transaction.hide(mCurrentFragment);
                }
                transaction.add(R.id.title, targetFragment,
                        targetFragment.getClass().getName())
                        .commitAllowingStateLoss();
            } else {
                if (mCurrentFragment != null) {
                    transaction.hide(mCurrentFragment);
                }
                transaction.show(targetFragment).commitAllowingStateLoss();
            }
            mCurrentFragment = (BaseFragment) targetFragment;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        // TODO Auto-generated method stub
        //super.onSaveInstanceState(outState);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (mCurrentFragment.OnSystemKeyDown(keyCode, event)) {
                return true;
            }
            if (mCurrentFragment != mRootFragment) {
                switchFragment(mRootFragment.getTag());
                return true;
            } else {
                return super.onKeyDown(keyCode, event);
            }
        } else {
            return super.onKeyDown(keyCode, event);
        }
    }

    //此函数运行在 CanService HandleThread子线程中
    public void onProcessCanData(CanBaseData canbusData, final int otherSingnal) {
        // 此时已在主线程中，可以更新UI了
        if (otherSingnal == HDF1DataDecorder.SWITCH_TO_AIR_FRAG) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    // 此时已在主线程中，可以更新UI了
                    if (mCurrentFragment != null) {
                        if (mCurrentFragment.getTag().equals(HDF1_AirSetFragment.class.getName())) {
                            return;
                        } else {
                            switchFragment(HDF1_AirSetFragment.class.getName());
                        }
                    }
                }
            });
        } else if (otherSingnal == DFFDMX6DataDecoder.SWITCH_TO_AIR_FRAG) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    // 此时已在主线程中，可以更新UI了
                    if (mCurrentFragment != null) {
                        if (mCurrentFragment.getTag().equals(DFFDMX6AirInfoFragment.class.getName()))
                            return;
                        else switchFragment(DFFDMX6AirInfoFragment.class.getName());
                    }
                }
            });
        } else if (mCurrentFragment != null) {
            if (isBound && mCanService != null) {
                if (mCanService.getBaseDecorder() != null) {
                    mCurrentFragment.RefreshUI(mCanService.getBaseDecorder().getCanbusData().getRefreshType(), otherSingnal);
                }

                if (Util.isSupportPortSecondSerialCtrl()
                        && CanApp.GetInstance().getCanService().getBaseSecondDecorder() != null) {
                    mCurrentFragment.RefreshUI(mCanService.getBaseSecondDecorder().getCanbusData().getRefreshType(), otherSingnal);
                }
            }
        }

//		runOnUiThread(new Runnable() {
//			@Override
//			public void run() {
//				// 此时已在主线程中，可以更新UI了
//				if (mCurrentFragment != null) {
//					if (isBound = true && mCanService!= null) {
//						if (mCanService.getBaseDecorder() != null) {
//							mCurrentFragment.Refresh(mCanService.getBaseDecorder().getCanbusData().getRefreshType(),otherSingnal);
//						}
//					}
//				}
//			}
//		});
    }

    public void reBoot() {
        try {
            Intent i = new Intent(Intent.ACTION_REBOOT);
            i.putExtra("nowait", 1);
            i.putExtra("interval", 1);
            i.putExtra("window", 0);
            sendBroadcast(i);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private ServiceConnection conn = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            // TODO Auto-generated method stub
            Log.d(TAG, "onServiceConnected");
            mCanService = ((CanService.MyBinder) binder).getCanService();
            isBound = true;
            if (mCurrentFragment != null) {
                mCurrentFragment.Refresh(CanBaseData.ServiceConnected, 0x00);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            // TODO Auto-generated method stub
            Log.d(TAG, "onServiceDisconnected");
            isBound = false;
            mCanService = null;
        }
    };
}
