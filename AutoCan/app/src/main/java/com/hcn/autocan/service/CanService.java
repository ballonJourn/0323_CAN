package com.hcn.autocan.service;

import static com.hcn.autocan.tc.AutoCanBusType.HW;

import android.Configures.HConfig;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.provider.Settings;
import android.sourceservice.ExtAudioMuxer;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import com.auto.serialport.PacketManager;
import com.auto.serialport.SerialPort;
import com.hcn.autocan.CanApp;
import com.hcn.autocan.CheZhiHui.Hongqi.CheZhiHuiHongqiH7Decoder;
import com.hcn.autocan.DefaultDecorder;
import com.hcn.autocan.HCY.BYD.HCYBYDQuanDecoder;
import com.hcn.autocan.HCY.BYD.HCYBYD_S6_Decoder;
import com.hcn.autocan.HCY.BYD.HCYBYD_SR_LOW_Decoder;
import com.hcn.autocan.R;
import com.hcn.autocan.RSW.BYD.RSW_BYD_Fully_Compatible_Decoder;
import com.hcn.autocan.RSW.BYD.RSW_BYD_YUAN_Decoder;
import com.hcn.autocan.RSW.Honda.RSWHondaYG7Decoder;
import com.hcn.autocan.RSW.Mazda.RSW_Mazda_Decoder;
import com.hcn.autocan.RSW.audi.Decoder_RSW_Audi;
import com.hcn.autocan.SimpleSoft.Audi.SSAudiA3Decoder;
import com.hcn.autocan.SimpleSoft.Audi.SimpleSoft_Audi_Decoder;
import com.hcn.autocan.SimpleSoft.BWM.BWMDataDecorder;
import com.hcn.autocan.SimpleSoft.BaoJun.BaoJunDataDecorder;
import com.hcn.autocan.SimpleSoft.Benz_B200.Benz_B200DataDecorder;
import com.hcn.autocan.SimpleSoft.Benz_B200.Benz_B200_VitoDataDecorder;
import com.hcn.autocan.SimpleSoft.Chery.XP_Chery_Decorder;
import com.hcn.autocan.SimpleSoft.Dual.DualDataDecorder;
import com.hcn.autocan.SimpleSoft.FIAT15Doblo.FIAT_Doblo15DataDecorder;
import com.hcn.autocan.SimpleSoft.FLATFiorino.FIAT_FiorinoDataDecorder;
import com.hcn.autocan.SimpleSoft.Focus09.Ford09FocusDecorder;
import com.hcn.autocan.SimpleSoft.Focus12.FordFocusDecorder;
import com.hcn.autocan.SimpleSoft.Ford.SimpleSoftFocusEscapeDecoder;
import com.hcn.autocan.SimpleSoft.Ford.SimpleSoftFordDecoder;
import com.hcn.autocan.SimpleSoft.Ford.SimpleSoftFordF150Decoder;
import com.hcn.autocan.SimpleSoft.Ford.SimpleSoftFordRP3Decoder;
import com.hcn.autocan.SimpleSoft.GM.GM_DataDecorder;
import com.hcn.autocan.SimpleSoft.GM.GM_OP_DataDecorder;
import com.hcn.autocan.SimpleSoft.GMC.SimpleSoft_GMC_Decoder;
import com.hcn.autocan.SimpleSoft.Haima.Haima_XP_Decorder;
import com.hcn.autocan.SimpleSoft.Honda12CIVIC.Honda_12CIVICDataDecorder;
import com.hcn.autocan.SimpleSoft.Honda16CIVIC.HONDADataDecorder;
import com.hcn.autocan.SimpleSoft.Isuzu.SimpleSoft_ISUZU_Decoder;
import com.hcn.autocan.SimpleSoft.Jeep.JeepDataDecorder;
import com.hcn.autocan.SimpleSoft.Jeep.JeepFiatDataDecoder;
import com.hcn.autocan.SimpleSoft.Jeep.SS_ChryslerDecoder;
import com.hcn.autocan.SimpleSoft.KIA.Kia_SorentoDataDecorder;
import com.hcn.autocan.SimpleSoft.Mazda.SimpleSoftMazda6CX5Decoder;
import com.hcn.autocan.SimpleSoft.Mazda.SimpleSoftMazdaBT50Decoder;
import com.hcn.autocan.SimpleSoft.Mazda14.Mazda14DataDecorder;
import com.hcn.autocan.SimpleSoft.Mitsubishi.SimpleSoftMitsubishiDecoder;
import com.hcn.autocan.SimpleSoft.Nissan.Nissan_XP_XTrailDataDecorder;
import com.hcn.autocan.SimpleSoft.OpelGeneral.OpelGeneralDecorder;
import com.hcn.autocan.SimpleSoft.Peugeot.PeugeotDataDecorder;
import com.hcn.autocan.SimpleSoft.Peugeot.SimpleSoftPSA206Decoder;
import com.hcn.autocan.SimpleSoft.Peugeot.SimpleSoftPSA206NewDecoder;
import com.hcn.autocan.SimpleSoft.Ranault.Renault_RNDataDecorder;
import com.hcn.autocan.SimpleSoft.Ranault.SimpleSoftRanaultMeganeDecoder;
import com.hcn.autocan.SimpleSoft.RenaultDacia.Renault_DaciaDataDecorder;
import com.hcn.autocan.SimpleSoft.Toyota.ToyotaDataDecorder;
import com.hcn.autocan.SimpleSoft.VW.VWDataDecorder;
import com.hcn.autocan.SimpleSoft.VWGolfMQB.VW_Golf7DataDecorder;
import com.hcn.autocan.SimpleSoft.subaru.XP_SubaruDecoder;
import com.hcn.autocan.SimpleSoft.suzuki.SUZUKI_XP_Decorder;
import com.hcn.autocan.XBS.Honda.XBSHondaYage8Decoder;
import com.hcn.autocan.XBS.Honda.XBSHondaYage9Decoder;
import com.hcn.autocan.XBS.Honda.XBSHondaYage9_20Decoder;
import com.hcn.autocan.XBS.Honda.XBSHondaYage9_24Decoder;
import com.hcn.autocan.XBS.Honda.XBS_HondaCivicCrvDecoder;
import com.hcn.autocan.XBS.Mazda.MazdaM6_XBSDataDecorder;
import com.hcn.autocan.XBS.Mazda.Mazda_XBSDataDecorder;
import com.hcn.autocan.XBS.Nissan.XBSNissanTeanaDecoder;
import com.hcn.autocan.XBS.Nissan.XBS_NISSAN_TULE_Decoder;
import com.hcn.autocan.XBS.VWMQB.Decoder_XBS_VW_MQB;
import com.hcn.autocan.XBS.benz.XBS_BenzDataDecorder;
import com.hcn.autocan.XBS.changan.XBSBNBN_Decoder;
import com.hcn.autocan.XBS.ford.XBSMondeo_Decoder;
import com.hcn.autocan.XBS.haval.XBS_HAVAL_Decoder;
import com.hcn.autocan.XBS.jeep.XBSJeepDecorder;
import com.hcn.autocan.XBS.kia.XBS_KIA_K5_Decoder;
import com.hcn.autocan.XBS.kia.XBS_kia_Decoder;
import com.hcn.autocan.XBS.subaru.XBS_SubaruDecoder;
import com.hcn.autocan.XBS.toyota.XBS_ToyotaDecoder;
import com.hcn.autocan.XBS.toyota.XBS_ToyotaParadoDecoder;
import com.hcn.autocan.XZM.TMAS.XZM_TMAS_Decoder;
import com.hcn.autocan.XZM.VF3.XZM_VF3_Decoder;
import com.hcn.autocan.aidl.IAirCallBack;
import com.hcn.autocan.aidl.IAirCtrlServices;
import com.hcn.autocan.atmospherelamp.AtmosphereLampDataDecoder;
import com.hcn.autocan.atmospherelamp.RaiseAtmosphereLampDataDecoder;
import com.hcn.autocan.avm.AvmDataDecoder;
import com.hcn.autocan.avm.HWDataDecoer;
import com.hcn.autocan.avm.RaiseAvmDataDecocer_Peugeot;
import com.hcn.autocan.avm.RaiseAvmDataDecocer_kia;
import com.hcn.autocan.avm.RaiseDataDecoder;
import com.hcn.autocan.bagoo.alfa.BAGOO_RomeoDecoder;
import com.hcn.autocan.bagoo.audi.BAGOO_AudiDecoder;
import com.hcn.autocan.bagoo.fiat.BAGOO_FIATDecoder;
import com.hcn.autocan.bagoo.benz.BAGOO_BenzDecoder;
import com.hcn.autocan.bike.Bike_Decoder;
import com.hcn.autocan.bnr.Mazda.BNR_Mazda_Decoder;
import com.hcn.autocan.bnr.Peugeot.BNR_Peugeot_Decoder;
import com.hcn.autocan.bnr.Toyota.Decoder_bnr_Toyota;
import com.hcn.autocan.bnr.Toyota.Decoder_bnr_Toyota12HG;
import com.hcn.autocan.bnr.Toyota.Decoder_bnr_ToyotaHG;
import com.hcn.autocan.bnr.VM.Decoder_Bnr_VM;
import com.hcn.autocan.bnr.VM_MQB.Decoder_Bnr_MQB;
import com.hcn.autocan.bnr.baojun.BNR_BaoJun_Decoder;
import com.hcn.autocan.bnr.changan.BNR_ChangAnDecoder;
import com.hcn.autocan.bnr.chery.BNR_Chery_Decoder;
import com.hcn.autocan.bnr.dongfeng.BNR_DongFeng_Decoder;
import com.hcn.autocan.bnr.ford.Decoder_BNR_Ford;
import com.hcn.autocan.bnr.gm.Decoder_Bnr_GM;
import com.hcn.autocan.bnr.gs.GS_BNRDataDecorder;
import com.hcn.autocan.bnr.haval.BNR_HAVAL_Decoder;
import com.hcn.autocan.bnr.hawtai.Decoder_BNR_HT_SDF;
import com.hcn.autocan.bnr.honda.Decoder_BNR_12CRV;
import com.hcn.autocan.bnr.honda.Decoder_BNR_Honda;
import com.hcn.autocan.bnr.honda.Decoder_BNR_Honda_Accord;
import com.hcn.autocan.bnr.honda.Decoder_BNR_ODS;
import com.hcn.autocan.bnr.hyundai.Sonata8DataDecoder;
import com.hcn.autocan.bnr.jac.BNR_Decoder_JAC;
import com.hcn.autocan.bnr.jeep.Decoder_BNR_JEEP;
import com.hcn.autocan.bnr.jeep.Decoder_BNR_JEEP_MMR;
import com.hcn.autocan.bnr.jmc.Decoder_BNR_JMC;
import com.hcn.autocan.bnr.nissan.BNR_NISSAN_Tule_Decorder;
import com.hcn.autocan.bnr.nissan.Decoder_BNR_NISSAN;
import com.hcn.autocan.bnr.qoros.Decoder_BNR_QOROS;
import com.hcn.autocan.bnr.renault.Renault_BNR_DataDecorder;
import com.hcn.autocan.bnr.roewe.Bnr_Mg_Decorder;
import com.hcn.autocan.bnr.roewe.Roewe_Bnr_DataDecorder;
import com.hcn.autocan.bnr.venucia.Bnr_Venucia_Decorder;
import com.hcn.autocan.bnr.zotye.BnrZotyeDecoder;
import com.hcn.autocan.chengwei.CWEV23_Decoder;
import com.hcn.autocan.custommade.ZongMuDecoder;
import com.hcn.autocan.custommade.cx300.Cx300Decoder;
import com.hcn.autocan.cyt.Mitsubishi.Cyt_Mitsubishi_Decoder;
import com.hcn.autocan.cyt.byd.Cyt_Byd_Decoder;
import com.hcn.autocan.cyt.ford.Cyt_Ford_Decoder;
import com.hcn.autocan.cyt.honda.Cyt_Honda_Decoder;
import com.hcn.autocan.cyt.subaru.Cyt_Subaru_Decoder;
import com.hcn.autocan.dogen.BYD.DogenBYDF6DataDecoder;
import com.hcn.autocan.dogen.BYD.DogenBYDG6DataDecoder;
import com.hcn.autocan.dogen.BYD.DogenBYDM6DataDecoder;
import com.hcn.autocan.dogen.BYD.DogenBYDS6SRDataDecoder;
import com.hcn.autocan.dogen.VM.DJ_VM_Decoder;
import com.hcn.autocan.dogen.Xinte.DJ_XT_Decoder;
import com.hcn.autocan.dogen.besturn.DG_Besturn_H_Decoder;
import com.hcn.autocan.dogen.besturn.Dogen_Besturn_Decoder;
import com.hcn.autocan.dogen.changan.DG_ChangAn_Decoder;
import com.hcn.autocan.dogen.chery.DG_Chery_Decoder;
import com.hcn.autocan.dogen.dodge.DJ_KuweiDecoder;
import com.hcn.autocan.dogen.ford.DG_Ford_AIR_Decoder;
import com.hcn.autocan.dogen.ford.DG_Ford_XP_Decoder;
import com.hcn.autocan.dogen.ford.DG_Ford_ZS_Decoder;
import com.hcn.autocan.dogen.ford.DogenFordYihuFiesta;
import com.hcn.autocan.dogen.gm.DogenGMDataDecoder;
import com.hcn.autocan.dogen.haima.DG_Haima_Decoder;
import com.hcn.autocan.dogen.haval.DogenHavalDecoder;
import com.hcn.autocan.dogen.honda.Daojun7YageDataDecoder;
import com.hcn.autocan.dogen.honda.civic.DJ_HondaCivicDecoder;
import com.hcn.autocan.dogen.honda.spirior.DJ_HondaSpirorDecoder;
import com.hcn.autocan.dogen.jac.DG_JAC_Decoder;
import com.hcn.autocan.dogen.jac.DG_JAC_SOL_Decoder;
import com.hcn.autocan.dogen.jinbei.DJ_JB_Decoder;
import com.hcn.autocan.dogen.kia.DogenKiaHyundaiDecoder;
import com.hcn.autocan.dogen.mazda.DG_Mazda_Decoder;
import com.hcn.autocan.dogen.nissan.DogenNissanXtralDecoder;
import com.hcn.autocan.dogen.nissan.DogenTennaDecoder;
import com.hcn.autocan.dogen.porsche.Decoder_DG_Porsche;
import com.hcn.autocan.dogen.qoros.DogenQorosDecorder;
import com.hcn.autocan.dogen.roewe.DJ_RoeweDecoder;
import com.hcn.autocan.dogen.soueast.DogenSoueastDecorder;
import com.hcn.autocan.dogen.toyata.DogenToyataCrownDataDecoder;
import com.hcn.autocan.dogen.toyata.DogenToyota14CrownDecoder;
import com.hcn.autocan.dogen.toyata.DogenToyotaHighlanderDecoder;
import com.hcn.autocan.dogen.trumpchi.DogenTrumpchiDecoder;
import com.hcn.autocan.hechi.Chrysler.HC_Chrysler_Decoder;
import com.hcn.autocan.hechi.Subaru.HC_Subaru_Decoder;
import com.hcn.autocan.hechi.baic.HC_Baic_Decoder;
import com.hcn.autocan.hechi.benz.HC_BenzB200Decoder;
import com.hcn.autocan.hechi.buick.HC_BuickDecoder;
import com.hcn.autocan.hechi.buick.HC_Buick_GL8ElderDecorder;
import com.hcn.autocan.hechi.fiat.HC_Fiat_Decoder;
import com.hcn.autocan.hechi.ford.HC_FORD_DataDecoder;
import com.hcn.autocan.hechi.gm.HC_GM_DataDecoder;
import com.hcn.autocan.hechi.haima.HC_Haima3Decoder;
import com.hcn.autocan.hechi.honda.HC_Honda_Decoder;
import com.hcn.autocan.hechi.mazda.HC_MazdaDecoder;
import com.hcn.autocan.hechi.nissan.HC_03_07_Teana;
import com.hcn.autocan.hechi.renault.HC_Renault_Megane2DataDecorder;
import com.hcn.autocan.hechi.roewe.HC_Roewe950HighDecoder;
import com.hcn.autocan.hechi.roewe.HC_Roewe950LowDecoder;
import com.hcn.autocan.hechi.zhonghua.HC_ZhongHua_Decoder;
import com.hcn.autocan.hiworld.BYD.BYDDataDecoder;
import com.hcn.autocan.hiworld.Baojun.Baojun_DataDecorder;
import com.hcn.autocan.hiworld.Baojun.Wuling.Hiword_WL_Decoder;
import com.hcn.autocan.hiworld.Baojun.WulingHongguang.Hongguang_DataDecorder;
import com.hcn.autocan.hiworld.Chery.HW_Decorder_Chery;
import com.hcn.autocan.hiworld.Dongfeng.DFFDMX6DataDecoder;
import com.hcn.autocan.hiworld.Dongfeng.DFFG580DataDecoder;
import com.hcn.autocan.hiworld.Dongfeng.DFFengShenDataDecoder;
import com.hcn.autocan.hiworld.Dongfeng.DongfengJingYiDataDecoder;
import com.hcn.autocan.hiworld.Fiat.FiatDuoBaoDataDecoder;
import com.hcn.autocan.hiworld.Fiat.FiatFeiXiangDataDecoder;
import com.hcn.autocan.hiworld.Fiat.FiatQDataDecoder;
import com.hcn.autocan.hiworld.Haima.HaiMa_DataDecorder;
import com.hcn.autocan.hiworld.Haima.M3.M3_DataDecorder;
import com.hcn.autocan.hiworld.Honda.CRV12_DataDecoder;
import com.hcn.autocan.hiworld.Honda.CRV15High_DataDecoder;
import com.hcn.autocan.hiworld.Honda.ElysionDataDecoder;
import com.hcn.autocan.hiworld.Honda.HDF1DataDecorder;
import com.hcn.autocan.hiworld.Honda.OdysseyDataDecorder;
import com.hcn.autocan.hiworld.Honda.Yage9DataDecoder;
import com.hcn.autocan.hiworld.HongQi.Hiword_HongQi_Decoder;
import com.hcn.autocan.hiworld.IKCO_SAIPA_AMICO.HW_IKCO_SAIPA_AMICODecoder;
import com.hcn.autocan.hiworld.Mahindra.HW_MahindraDecoder;
import com.hcn.autocan.hiworld.Mazda.MazdaDataDecorder;
import com.hcn.autocan.hiworld.Nazhijie.NazhijieDataDecoder;
import com.hcn.autocan.hiworld.Nissan.Decoder_HW_INFINITI;
import com.hcn.autocan.hiworld.Nissan.HW_NissanRuiqi6Decoder;
import com.hcn.autocan.hiworld.Nissan.Nissan_HW_XTrailDataDecorder;
import com.hcn.autocan.hiworld.Nissan.Teana.TEANA_DataDecorder;
import com.hcn.autocan.hiworld.Porsche.HW_Porsche_Decoder;
import com.hcn.autocan.hiworld.Renault.HW_Decoder_LNP002;
import com.hcn.autocan.hiworld.Renault.HW_Decorder_Captur;
import com.hcn.autocan.hiworld.Renault.HW_Decorder_Koleos;
import com.hcn.autocan.hiworld.Roewe.HW_RoeweMG_Decoder;
import com.hcn.autocan.hiworld.Roewe.Roewe17ZSDecoder;
import com.hcn.autocan.hiworld.Roewe.Roewe_DataDecorder;
import com.hcn.autocan.hiworld.Tata.HW_TataTA01;
import com.hcn.autocan.hiworld.Toyota.Davos_ToyotaDataDecorder;
import com.hcn.autocan.hiworld.Toyota.crown.CrownDecorder;
import com.hcn.autocan.hiworld.Toyota.crown.HW_Decoder13CrownHigh;
import com.hcn.autocan.hiworld.Toyota.crown12.Crown12_XTrailDataDecorder;
import com.hcn.autocan.hiworld.VW.VWDataDecorder_hiworld;
import com.hcn.autocan.hiworld.VWGolfMQB.VW_Golf7DataDecorder_Hiwold;
import com.hcn.autocan.hiworld.VWGolfMQB.VW_Golf7_LY_DataDecorder_Hiwold;
import com.hcn.autocan.hiworld.audi.AudiDecoder;
import com.hcn.autocan.hiworld.baic.Baic_DataDecorder;
import com.hcn.autocan.hiworld.baic.hs.Baic_HS_DataDecorder;
import com.hcn.autocan.hiworld.baic.zhixing.HW_BaicZhixingDecoder;
import com.hcn.autocan.hiworld.benz.HWBenzWeitingDecoder;
import com.hcn.autocan.hiworld.benz.HW_BenzG350Decoder;
import com.hcn.autocan.hiworld.benz.HW_BenzMetrisSprinterDecoder;
import com.hcn.autocan.hiworld.benz.HW_Benz_B_C_GLK_E_Decoder;
import com.hcn.autocan.hiworld.besturn.Besturn09B70Decoder;
import com.hcn.autocan.hiworld.besturn.Besturn09_12B50Decoder;
import com.hcn.autocan.hiworld.besturn.Besturn12B90DataDecoder;
import com.hcn.autocan.hiworld.besturn.Besturn13X80Decoder;
import com.hcn.autocan.hiworld.besturn.Besturn14B70DataDecoder;
import com.hcn.autocan.hiworld.besturn.Besturn16B50Decoder;
import com.hcn.autocan.hiworld.besturn.Besturn17X40Decoder;
import com.hcn.autocan.hiworld.besturn.Besturn17X80Decoder;
import com.hcn.autocan.hiworld.bisu.BiSuDataDecoder;
import com.hcn.autocan.hiworld.bmw.Decoder_HW_BMW_MINI;
import com.hcn.autocan.hiworld.bmw.HW_Bmw_Decorder;
import com.hcn.autocan.hiworld.bmw.HW_Bmw_MB03;
import com.hcn.autocan.hiworld.cadillac.HiWorld_Decorder_Cadillac;
import com.hcn.autocan.hiworld.changan.HW_ChangAn_A800_CS55;
import com.hcn.autocan.hiworld.changan.HW_Decoder_ChangAn;
import com.hcn.autocan.hiworld.changan.HW_Decoder_ChangAnCX70;
import com.hcn.autocan.hiworld.changan.HW_Decoder_ChangAnV7;
import com.hcn.autocan.hiworld.dafa.HW_DafaDecoder;
import com.hcn.autocan.hiworld.ford.FordHW12FiestaDataDecoder;
import com.hcn.autocan.hiworld.ford.HWDecoder_Ford;
import com.hcn.autocan.hiworld.ford.HWMondeo_Decoder;
import com.hcn.autocan.hiworld.ford.HWZhiSheng_Decoder;
import com.hcn.autocan.hiworld.ford.HW_FordRangerDecoder;
import com.hcn.autocan.hiworld.ford.HW_Ford_RJ_NoAirBoard;
import com.hcn.autocan.hiworld.geely.Geely_DataDecorder;
import com.hcn.autocan.hiworld.geely.HW_GLP003_GeelyDecoder;
import com.hcn.autocan.hiworld.gm.HW_GMP002_Decoder;
import com.hcn.autocan.hiworld.gm.HW_GM_OB;
import com.hcn.autocan.hiworld.gm.HiWorld_DecorderGM;
import com.hcn.autocan.hiworld.gm.HiWorld_DecorderGM_Port;
import com.hcn.autocan.hiworld.gm.air.AIR;
import com.hcn.autocan.hiworld.gm.setting.MyContants;
import com.hcn.autocan.hiworld.haval.Decoder_Coupe;
import com.hcn.autocan.hiworld.haval.Decoder_HW_ALL;
import com.hcn.autocan.hiworld.haval.Decoder_HW_H1;
import com.hcn.autocan.hiworld.haval.Decoder_HW_H2;
import com.hcn.autocan.hiworld.haval.Decoder_HW_H9_P;
import com.hcn.autocan.hiworld.jac.HW_Decoder_JAC;
import com.hcn.autocan.hiworld.jeep.HW_JeepWranglerDecoder;
import com.hcn.autocan.hiworld.jeep.jeepDataDecorder_Hiwold;
import com.hcn.autocan.hiworld.jeep.jeep_CherokeeveDataDecorder_Hiwold;
import com.hcn.autocan.hiworld.kaiwei.KaWeiDecoder;
import com.hcn.autocan.hiworld.kia.Hyundai_Kia_DataDecorder;
import com.hcn.autocan.hiworld.leopaard.Decoder_HW_Leopaard;
import com.hcn.autocan.hiworld.lexus.HW_LexusDecoder;
import com.hcn.autocan.hiworld.lifan.LiFan13K720DataDecoder;
import com.hcn.autocan.hiworld.luhu.HW_LuhuDecoder;
import com.hcn.autocan.hiworld.mitsubishi.HW_MitsubishiOLDDecoder;
import com.hcn.autocan.hiworld.others.HW_AA55_PanelButtonDecoder;
import com.hcn.autocan.hiworld.others.HW_PanelButtonDecoder;
import com.hcn.autocan.hiworld.others.HW_PanelButtonNoAckDecoder;
import com.hcn.autocan.hiworld.perodua.HW_Decoder_Perodua;
import com.hcn.autocan.hiworld.peugeot.HW_PeugeotDecoder;
import com.hcn.autocan.hiworld.proton.HW_ProtonDecoder;
import com.hcn.autocan.hiworld.qichen.HW_Decocer_M50V;
import com.hcn.autocan.hiworld.qichen.HW_Decoder_T70;
import com.hcn.autocan.hiworld.qichen.HW_Decoder_T90;
import com.hcn.autocan.hiworld.sabo.HW_SaBo_Decoder;
import com.hcn.autocan.hiworld.subaru.HW_SubaruDecoder;
import com.hcn.autocan.hiworld.suzuki.HW_SuzukiDecoder;
import com.hcn.autocan.hiworld.trumpchi.Decoder_trumpchi;
import com.hcn.autocan.hiworld.trumpchi.Decoder_trumpchi_GA3;
import com.hcn.autocan.hiworld.uaz.Decoder_uaz;
import com.hcn.autocan.hiworld.volvo.HW_VOLVO_Decoder;
import com.hcn.autocan.hiworld.weicai.WeiCaiDecorder;
import com.hcn.autocan.hiworld.zhonghua.Zhonghua_DataDecorder;
import com.hcn.autocan.hiworld.zotye.Zotye_DataDecorder;
import com.hcn.autocan.jinsui.JinSui_Decoder;
import com.hcn.autocan.luzheng.Bentley.LZ_Bentley_Decoder;
import com.hcn.autocan.luzheng.Cadillac.LuZheng_Cadillac_Decoder;
import com.hcn.autocan.luzheng.Ford.Decoder_Luzheng_Ford;
import com.hcn.autocan.luzheng.Ford.Decoder_Luzheng_FordSMAX;
import com.hcn.autocan.luzheng.LuZhengBBA.LuZheng_BBA_Decoder;
import com.hcn.autocan.luzheng.Mazda.LZ_Mazda_AHD_Decorder;
import com.hcn.autocan.luzheng.Mazda.LZ_Mazda_Decorder;
import com.hcn.autocan.luzheng.Nissan.LZ_Nissan_05CimaDataDecorder;
import com.hcn.autocan.luzheng.Nissan.LZ_Nissan_DataDecorder;
import com.hcn.autocan.luzheng.Nissan.LZ_Nissan_QRVDataDecorder;
import com.hcn.autocan.luzheng.Nissan.LZ_Nissan_Teana08_12DataDecorder;
import com.hcn.autocan.luzheng.Nissan.LZ_Nissan_TeanaDataDecorder;
import com.hcn.autocan.luzheng.Nissan.LZ_Nissan_TuLeDataDecorder;
import com.hcn.autocan.luzheng.OpelGeneral.LZ_OpelGeneral_Decoder;
import com.hcn.autocan.luzheng.OpelGeneral.LZ_Opel_NO_CD_Customization_Decoder;
import com.hcn.autocan.luzheng.OpelGeneral.LZ_Opel_NO_CD_Decoder;
import com.hcn.autocan.luzheng.audi.LZ_AudiDecoder;
import com.hcn.autocan.luzheng.audi.LZ_Audi_A3A4TT_Decoder;
import com.hcn.autocan.luzheng.audi.LZ_Audi_A4A6Decoder;
import com.hcn.autocan.luzheng.audi.LZ_Audi_A5Decoder;
import com.hcn.autocan.luzheng.benz.Luzheng_Benz_B200Decoder;
import com.hcn.autocan.luzheng.benz.Luzheng_Benz_C200Decoder;
import com.hcn.autocan.luzheng.benz.Luzheng_Benz_Decoder;
import com.hcn.autocan.luzheng.benz.Luzheng_Smart_Decoder;
import com.hcn.autocan.luzheng.benz.Lz_Benz_Retain_Box_Decorder;
import com.hcn.autocan.luzheng.bmw.LuZhengBmw20152018MINIDecoder;
import com.hcn.autocan.luzheng.bmw.LuzhengBmwE46Decoder;
import com.hcn.autocan.luzheng.bmw.LuzhengBmwMINIDecoder;
import com.hcn.autocan.luzheng.bmw.Luzheng_Bmw_Decoder;
import com.hcn.autocan.luzheng.dodge.Dodge_LZ_Decorder;
import com.hcn.autocan.luzheng.fiat.LZ_Fiat_Decoder;
import com.hcn.autocan.luzheng.geely.LZ_Geely_Decoder;
import com.hcn.autocan.luzheng.gm.LuZheng_GMC_Sierra_Decoder;
import com.hcn.autocan.luzheng.gm.LuZheng_GM_Decoder;
import com.hcn.autocan.luzheng.honda.LZ_HondaCiviDecoder;
import com.hcn.autocan.luzheng.honda.LZ_HondaDecoder;
import com.hcn.autocan.luzheng.honda.LZ_Honda_04OdysseyDecoder;
import com.hcn.autocan.luzheng.infiniti.Decoder_Luzheng_Infiniti_FX35;
import com.hcn.autocan.luzheng.jaguar.LZ_JaguarType_Decoder;
import com.hcn.autocan.luzheng.jaguar.LZ_Jaguar_Decoder;
import com.hcn.autocan.luzheng.jeep.LuzhengJeepDecoder;
import com.hcn.autocan.luzheng.landrover.LZ_Freelander2_Decoder;
import com.hcn.autocan.luzheng.landrover.LZ_LandRover_Decoder;
import com.hcn.autocan.luzheng.lexusis.LuzhengLexusisDecoder;
import com.hcn.autocan.luzheng.lexusis.LuzhengLexusisToyotaDecoder;
import com.hcn.autocan.luzheng.lexusis.LuzhengMarkIIDecoder;
import com.hcn.autocan.luzheng.lexusis.LuzhengToyota07LandDecoder;
import com.hcn.autocan.luzheng.lexusis.LuzhengToyotaTacomaDecoder;
import com.hcn.autocan.luzheng.maserati.LZ_Maserati_300CDecoder;
import com.hcn.autocan.luzheng.maserati.LZ_Maserati_Decoder;
import com.hcn.autocan.luzheng.mini.LZ_Mini_Decoder;
import com.hcn.autocan.luzheng.porsche.Luzheng_Porsche_911_Decoder;
import com.hcn.autocan.luzheng.porsche.Luzheng_Porsche_Decoder;
import com.hcn.autocan.luzheng.psa.Luzheng_Psa_Decoder;
import com.hcn.autocan.luzheng.subaru.LZ_Subaru_Decoder;
import com.hcn.autocan.luzheng.subaru.LZ_XV_Subaru_Decoder;
import com.hcn.autocan.luzheng.swm.Decoder_Luzheng_X7;
import com.hcn.autocan.luzheng.tata.LZ_TaTa_Decoder;
import com.hcn.autocan.luzheng.toyota.LuzhengToyotaDecoder;
import com.hcn.autocan.luzheng.volvo.LZ_Volvo_Decoder;
import com.hcn.autocan.luzheng.zotye.LZ_Zotye_Decoder;
import com.hcn.autocan.mazda.MazdaNoneComDataDecoder;
import com.hcn.autocan.oudi.Benz.BenzSmartDecoder;
import com.hcn.autocan.oudi.Benz.Benz_DataDecorder;
import com.hcn.autocan.oudi.Bestune.Bestune_Nat_Decoder;
import com.hcn.autocan.oudi.Bestune.OD_Bestune_Decoder;
import com.hcn.autocan.oudi.Chery.OD_Chery_Energy_Decoder;
import com.hcn.autocan.oudi.Chery.OD_Chery_Kaiyixuanjie_Decoder;
import com.hcn.autocan.oudi.Chery.OD_Chery_QE_Decoder;
import com.hcn.autocan.oudi.Chery.OD_Chery_X3_Decoder;
import com.hcn.autocan.oudi.Chery.OD_Chery_jietu_DataDecoder;
import com.hcn.autocan.oudi.Dongfeng.DF_17_580_370Decoder;
import com.hcn.autocan.oudi.Dongfeng.DF_AX7_Decoder;
import com.hcn.autocan.oudi.Dongfeng.DF_YJ_X5_Decoder;
import com.hcn.autocan.oudi.Dongfeng.ODRuichiDecoder;
import com.hcn.autocan.oudi.Dongfeng.OudiDF_19AX7Decoder;
import com.hcn.autocan.oudi.Dongfeng.OudiDF_E70_Decoder;
import com.hcn.autocan.oudi.Dongfeng.OudiDF_H7_Decoder;
import com.hcn.autocan.oudi.Dongfeng.OudiDF_NewEnergy_Decoder;
import com.hcn.autocan.oudi.Dongfeng.OudiDF_T5_Decoder;
import com.hcn.autocan.oudi.Dongfeng.OudiDF_TianLong_Decoder;
import com.hcn.autocan.oudi.LOGISTICS.OD_LOGISTICS_Decorder;
import com.hcn.autocan.oudi.Letin.OD_LETIN_Decoder;
import com.hcn.autocan.oudi.LinColn.OD_LINCOLN_Decoder;
import com.hcn.autocan.oudi.Maserati.OD_Maserati_Decoder;
import com.hcn.autocan.oudi.Shangqihongyan.OD_ShangQiHongYan_Decoder;
import com.hcn.autocan.oudi.Weima.OD_Weima_Decoder;
import com.hcn.autocan.oudi.Wuling.OD_WuLingMINI_DataDecorder;
import com.hcn.autocan.oudi.Wuling.OD_WuLing_DataDecorder;
import com.hcn.autocan.oudi.acura.OD_Acura_Decoder;
import com.hcn.autocan.oudi.audi.OD_AudiDecoder;
import com.hcn.autocan.oudi.baic.BAIC_D50_DataDecorder;
import com.hcn.autocan.oudi.baic.BAIC_DataDecorder;
import com.hcn.autocan.oudi.baic.BAIC_EC_DataDecorder;
import com.hcn.autocan.oudi.baic.OD_BJ80_Decoder;
import com.hcn.autocan.oudi.baic.OD_Baic_EV160_Decoder;
import com.hcn.autocan.oudi.baic.OD_Q7_Decoder;
import com.hcn.autocan.oudi.bisu.Oudi_Bisu_Decoder;
import com.hcn.autocan.oudi.bmw.BmwB60B90Decoder;
import com.hcn.autocan.oudi.bmw.OD_BMW_E39Decoder;
import com.hcn.autocan.oudi.bmw.OD_BMW_MINI_Decoder;
import com.hcn.autocan.oudi.bmw.OD_BMW_NBT_Decoder;
import com.hcn.autocan.oudi.byd.Byd_DataDecorder;
import com.hcn.autocan.oudi.byd.OudiBydV17Decoder;
import com.hcn.autocan.oudi.cadillac.OD_Cadillac_Decoder;
import com.hcn.autocan.oudi.cadillac.OD_Cadillac_HYBRID_Decoder;
import com.hcn.autocan.oudi.changan.ChangAnAuchanDecoder;
import com.hcn.autocan.oudi.changan.ChangAnCSDecoder;
import com.hcn.autocan.oudi.changan.ChangAnLuminDecoder;
import com.hcn.autocan.oudi.changfeng.ChangFengLP;
import com.hcn.autocan.oudi.chuangwei.OD_ET5_Decoder;
import com.hcn.autocan.oudi.datong.OudiDatongG10Decoder;
import com.hcn.autocan.oudi.dayun.OD_Dayun_Decoder;
import com.hcn.autocan.oudi.faw.OD_Faw_Decoder;
import com.hcn.autocan.oudi.faw.OD_Faw_JIEFANG_Decoder;
import com.hcn.autocan.oudi.ferrari.OD_Ferrari_Decoder;
import com.hcn.autocan.oudi.foddy.OD_FoddyLion_Decoder;
import com.hcn.autocan.oudi.ford.OD_FordTransit_Decoder;
import com.hcn.autocan.oudi.foton.Foton_DataDecorder;
import com.hcn.autocan.oudi.foton.tunland.OD_Foton_Tunland_Decoder;
import com.hcn.autocan.oudi.geely.Decoder_Oudi_Geely;
import com.hcn.autocan.oudi.geely.Decoder_Oudi_Geely_BORUI;
import com.hcn.autocan.oudi.georgePatton.OuDi_GeorgePatton_Decoder;
import com.hcn.autocan.oudi.gm.OD_Enclave_GMCDecoder;
import com.hcn.autocan.oudi.gm.OD_GMChangeScreenDevoder;
import com.hcn.autocan.oudi.gm.OD_MenloDevoder;
import com.hcn.autocan.oudi.greatwall.OD_GreatWallC30Decoder;
import com.hcn.autocan.oudi.haima.OD_HaimaDecoder;
import com.hcn.autocan.oudi.haval.Decoder_Oudi_Haval;
import com.hcn.autocan.oudi.haval.OD_Haval_H3_Decoder;
import com.hcn.autocan.oudi.heavyduty.OD_HeavyDuty_Decoder;
import com.hcn.autocan.oudi.honda.OudiYageOdyseeyDataDecoder;
import com.hcn.autocan.oudi.hongqi.OD_HongqiH7Decoder;
import com.hcn.autocan.oudi.hummer.Hummer_H2_DataDecorder;
import com.hcn.autocan.oudi.isuzu.OD_ISUZU_Decoder;
import com.hcn.autocan.oudi.jac.IEV6.Jac_IEV6E_DataDecorder;
import com.hcn.autocan.oudi.jac.Jac_A5_DataDecorder;
import com.hcn.autocan.oudi.jac.Jac_DataDecorder;
import com.hcn.autocan.oudi.jac.Jac_Truck_DataDecorder;
import com.hcn.autocan.oudi.jac.OD_JacIev7Decoder;
import com.hcn.autocan.oudi.jeep.OD_JEEP_Decorder;
import com.hcn.autocan.oudi.jmc.OD_JMC_Energy;
import com.hcn.autocan.oudi.jmc.OD_JMC_KAIYUN;
import com.hcn.autocan.oudi.jmc.OD_JMC_MuyouxiaDecoder;
import com.hcn.autocan.oudi.kia.Decoder_Oudi_KIA;
import com.hcn.autocan.oudi.lamborghini.Decoder_OD_Lamborghini;
import com.hcn.autocan.oudi.landrover.OD_LandRover_Decoder;
import com.hcn.autocan.oudi.mitsubishi.Mitsubishi_DataDecorder;
import com.hcn.autocan.oudi.mitsubishi.OD_Mitsubishi_PajeroDecorder;
import com.hcn.autocan.oudi.nazhijie.OD_NZJ_DataDecoder;
import com.hcn.autocan.oudi.neta.OD_Neta_Decoder;
import com.hcn.autocan.oudi.nissan.OD_NissanAllDecoder;
import com.hcn.autocan.oudi.nissan.OD_NissanDecoder;
import com.hcn.autocan.oudi.nissan.OD_NissanPatrolDecoder;
import com.hcn.autocan.oudi.opel.OD_OpelAngelaDecoder;
import com.hcn.autocan.oudi.porsche.OD_Porsche_Decoder;
import com.hcn.autocan.oudi.renault.OD_Renault_Decoder;
import com.hcn.autocan.oudi.roewe.MG_DataDecorder;
import com.hcn.autocan.oudi.shacman.OD_Shacman_Decoder;
import com.hcn.autocan.oudi.soueast.OD_SOUEAST_17V5_Decoder;
import com.hcn.autocan.oudi.soueast.OD_SOUEAST_A5_Decoder;
import com.hcn.autocan.oudi.soueast.OD_SoueastDX_Decoder;
import com.hcn.autocan.oudi.subaru.OD_Subaru_Decoder;
import com.hcn.autocan.oudi.suzuki.OD_SuzukiDecoder;
import com.hcn.autocan.oudi.swm.OD_SWM_Decoder;
import com.hcn.autocan.oudi.toyota.Decoder_OUDI_Toyota;
import com.hcn.autocan.oudi.universal.OD_Universal_Decoder;
import com.hcn.autocan.oudi.venucia.OD_Venucia_18_D60_EV;
import com.hcn.autocan.oudi.venucia.OD_Venucia_Decoder;
import com.hcn.autocan.oudi.volvo.OD_VolvoXC60Decoder;
import com.hcn.autocan.oudi.volvo.OD_Volvo_Decoder;
import com.hcn.autocan.oudi.weichai.Weichai_U70_DataDecorder;
import com.hcn.autocan.oudi.yutong.OD_YuTong_Decoder;
import com.hcn.autocan.oudi.zhidou.OD_ZhidouDecoder;
import com.hcn.autocan.oudi.zhonghua.OD_ZhonghuaDecoder;
import com.hcn.autocan.oudi.zotye.OD_ZotyeDecoder;
import com.hcn.autocan.oudi.zxauto.Zxauto_DataDecorder;
import com.hcn.autocan.raise.Chery.RaiseChery5XDomesticDataDecoder;
import com.hcn.autocan.raise.Chery.RaiseCheryArrizo5Decoder;
import com.hcn.autocan.raise.Chery.RaiseCheryArrizoGXDataDecoder;
import com.hcn.autocan.raise.Dongfeng.DF_18_S560Decoder;
import com.hcn.autocan.raise.Dongfeng.DF_18k580Decoder;
import com.hcn.autocan.raise.Dongfeng.Decoder_LingZhi_Custom;
import com.hcn.autocan.raise.Dongfeng.Decoder_Raise_AX7;
import com.hcn.autocan.raise.Dongfeng.Decoder_X5_R;
import com.hcn.autocan.raise.Ford.Decoder_Raise_Ford;
import com.hcn.autocan.raise.GS.GS_RaiseDataDecorder_Port;
import com.hcn.autocan.raise.GS.RaiseTrumpchiDecoder;
import com.hcn.autocan.raise.HaiMa.RaiseHaiMa_Decoder;
import com.hcn.autocan.raise.HaiMaM8.HaiMa_Decoder_Young_R;
import com.hcn.autocan.raise.HaiMaM8.M8_DataDecorder;
import com.hcn.autocan.raise.HaiMaS5.S5_DataDecorder;
import com.hcn.autocan.raise.MaxUs.MAXUS_DataDecorder;
import com.hcn.autocan.raise.Mazda.Mazda_RaiseDataDecorder;
import com.hcn.autocan.raise.Mazda.RaiseMazdaCX5Decoder;
import com.hcn.autocan.raise.Nissan.Decoder_Raise_INFINITI;
import com.hcn.autocan.raise.Nissan.Decoder_Raise_NISSAN;
import com.hcn.autocan.raise.Nissan.Decoder_Raise_NISSAN_Customization;
import com.hcn.autocan.raise.Nissan.Nissan_Raise_DataDecorder;
import com.hcn.autocan.raise.Nissan.RaiseNissanXYDecoder;
import com.hcn.autocan.raise.Peugeot.Decoder_Raise_Peugeot;
import com.hcn.autocan.raise.Qoros.Raise_Qoros_Decoder;
import com.hcn.autocan.raise.SWM.SwmG01Decoder;
import com.hcn.autocan.raise.Toyota.Decoder_Raise_Toyota;
import com.hcn.autocan.raise.VM.Decoder_Raise_VM;
import com.hcn.autocan.raise.VW_MQB.Decoder_Raise_VW_MQB;
import com.hcn.autocan.raise.Wuling.WuLing_DataDecorder;
import com.hcn.autocan.raise.audi.Decoder_Raise_Audi;
import com.hcn.autocan.raise.baic.BAIC_Decoder_M30_R;
import com.hcn.autocan.raise.baic.BAIC_Decoder_R;
import com.hcn.autocan.raise.baic.BAIC_RaiseEC5Decoder;
import com.hcn.autocan.raise.benz.RaiseBenzDataDecoder;
import com.hcn.autocan.raise.besturn.Besturn18SYR9_CX65;
import com.hcn.autocan.raise.besturn.BesturnX80DataDecorder;
import com.hcn.autocan.raise.besturn.Besturn_14B70Decorder;
import com.hcn.autocan.raise.bisu.BISU_Decoder_R;
import com.hcn.autocan.raise.brilliance.Brilliance_Raise_DataDecorder;
import com.hcn.autocan.raise.changnan.ChangAnDecoder;
import com.hcn.autocan.raise.changnan.ChangAnV7Decoder;
import com.hcn.autocan.raise.fiat.FiatDecorder;
import com.hcn.autocan.raise.geely.DecoderRaiseGeelyEmgrand;
import com.hcn.autocan.raise.geely.Decoder_Raise_Geely;
import com.hcn.autocan.raise.gm.Decoder_Raise_GM;
import com.hcn.autocan.raise.hanten.HanTenDecorder;
import com.hcn.autocan.raise.haval.Decoder_C30_R;
import com.hcn.autocan.raise.haval.Decoder_FengJun_R;
import com.hcn.autocan.raise.haval.Decoder_Raise_M6;
import com.hcn.autocan.raise.honda.Decoder_RAISE_12CRV;
import com.hcn.autocan.raise.honda.Decoder_Raise_Honda;
import com.hcn.autocan.raise.hongqi.RaiseHongqiDecoder;
import com.hcn.autocan.raise.jac.JAC_Decoder_R;
import com.hcn.autocan.raise.jeep.Decoder_Raise_JEEP;
import com.hcn.autocan.raise.jmc.RaiseJMCDataDecoder;
import com.hcn.autocan.raise.kia.Decoder_Raise_KIA;
import com.hcn.autocan.raise.landrover.RaiseLandroverDecoder;
import com.hcn.autocan.raise.landwind.LandWind_DataDecorder;
import com.hcn.autocan.raise.lifan.LiFan_DataDecorder;
import com.hcn.autocan.raise.mahindra.RaiseMahindraDecoder;
import com.hcn.autocan.raise.mitsubishi.RaiseMitsubishiDecoder;
import com.hcn.autocan.raise.perodua.RaisePeroduaDecoder;
import com.hcn.autocan.raise.peugeot_3008.RaisePeugeot3008Decoder;
import com.hcn.autocan.raise.portair.RaisePortAirCtrlDecoder;
import com.hcn.autocan.raise.renault.Renault_Raise_DataDecorder;
import com.hcn.autocan.raise.roewe.Roewe_Raise_DataDecorder;
import com.hcn.autocan.raise.roewe.Roewe_Raise_DataDecorder_2;
import com.hcn.autocan.raise.roewe.Roewe_Raise_DataDecorder_Port;
import com.hcn.autocan.raise.ruichi.RaiseRuichiCustomDecoder;
import com.hcn.autocan.raise.ruichi.RaiseRuichiDecoder;
import com.hcn.autocan.raise.saab.Raise_Saab_Decorder;
import com.hcn.autocan.raise.shacman.RaiseShacmanDecoder;
import com.hcn.autocan.raise.skyworth.Decoder_Raise_Skyworth_Decoder;
import com.hcn.autocan.raise.soueast.SouEast_DataDecorder;
import com.hcn.autocan.raise.ssangyong.RaiseSsangyongDecoder;
import com.hcn.autocan.raise.subaru.RaiseSubaruDecoder;
import com.hcn.autocan.raise.venucia.Venucia_Raise_DataDecorder;
import com.hcn.autocan.raise.volvo.RaiseVolvoDecoder;
import com.hcn.autocan.raise.yema.RaiseYeMaDecoder;
import com.hcn.autocan.raise.zotye.RaiseZotyeDecoder;
import com.hcn.autocan.tangdu.TOYOTA.TDToyotaDecoder;
import com.hcn.autocan.tangdu.TOYOTA.TDToyotaLexusDecoder;
import com.hcn.autocan.tangdu.ford.TDFordDecoder;
import com.hcn.autocan.tangdu.gm.Decoder_TD_GM;
import com.hcn.autocan.tangdu.jeep.TDJeepDataDecoder;
import com.hcn.autocan.tangdu.mitsubishi.TDMitsubishiDataDecoder;
import com.hcn.autocan.tangdu.nissan.TDNissanDataDecoder;
import com.hcn.autocan.tc.AutoCanBusType;
import com.hcn.autocan.ui.radar.RadarBean;
import com.hcn.autocan.ui.radar.RadarDataManager;
import com.hcn.autocan.wangyong.all.WY_AllDataDecorder;
import com.hcn.autocan.xfy.Nissan.XFY_Nissan_Decoder;
import com.hcn.autocan.xfy.Toyota.XFY_Toyota_Decoder;
import com.hcn.autocan.xfy.ford.XFY_FordF150_Decoder;
import com.hcn.autocan.xfy.honda.XFY_Honda_CRV_Decoder;
import com.hcn.autocan.xfy.honda.XFY_Honda_LP_Decoder;
import com.hcn.autocan.xfy.jeep.XFY_Jeep_Decoder;
import com.hcn.autocan.xfy.peugeot.XFY_Peugeot_Decoder;
import com.hcn.autocan.xfy.renault.XFY_Renault_Decoder;
import com.hcn.autocan.xfy.subaru.XFY_SubaruXV_Decoder;
import com.hcn.autocan.xfy.zhonghua.XFY_Zhonghua_Decoder;
import com.hcn.autocan.xinchi.benz.XC_BenzSmartDecoder;
import com.hcn.autocan.xinchi.fiat.XC_FiatFreemontDecoder;
import com.hcn.autocan.xinchi.ford.XC_FordDecoder;
import com.hcn.autocan.xinchi.gm.XC_GM_DataDecoder;
import com.hcn.autocan.xinchi.honda.XC_HondaAccord7Decoder;
import com.hcn.autocan.xinchi.honda.XC_HondaDecoder;
import com.hcn.autocan.xinchi.infiniti.XC_Infiniti_FX35_Decoder;
import com.hcn.autocan.xinchi.kia.XC_Sorento_Deoder;
import com.hcn.autocan.xinchi.nissan.XC_NissanPathfinderDecoder;
import com.hcn.autocan.xinchi.nissan.XC_NissanPatrolDecoder;
import com.hcn.autocan.xinchi.nissan.XC_NissanTenna05Decoder;
import com.hcn.autocan.xinchi.nissan.XC_NissanTennaLowDecoder;
import com.hcn.autocan.xinchi.nissan.XC_NissanTennaXVDecoder;
import com.hcn.autocan.xinchi.toyota.XC_ToyotaCrownDecoder;
import com.hcn.autocan.xinchi.toyota.XC_Toyota_LandCruiser;
import com.hcn.autocan.yuanxing.Yuanxing_Electric_Vehicle_Decoder;
import com.hcn.base.CanBaseData;
import com.hcn.base.CanDataBaseDecorder;
import com.hcn.util.HCNConstants;
import com.hcn.util.HCNConstants.SettingsConstant;
import com.hcn.util.LogUtil;
import com.hcn.util.ShellUtils;
import com.hcn.util.SystemInfo;
import com.hcn.util.Util;
import com.hcn.util.Utility;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.Thread.UncaughtExceptionHandler;
import java.util.ArrayList;

public class CanService extends Service implements PacketManager.UnpackCallBack {

	private static final String TAG = "Can_Service";
	public static final String CHANNEL_ID_STRING = "Can001";
	private MyBinder myBinder = new MyBinder();
	CanDataBaseDecorder mBaseDecorder = null;
	AvmDataDecoder avmDataDecoder;
	public AtmosphereLampDataDecoder atmosphereLampDataDecoder;
	CanDataBaseDecorder mBaseSecondDecorder = null;
	CanBroadcastReceiver mCanReceiver = null;

	private TimeThread mTimeThread = null;
	private HandlerThread mWorkThread = null;
	private AnalyzeThread mAnalyzeThread = null;
	private ReadThread mReadThread = null;
	private Handler mWorkHandler = null;
	private PacketManager mPacketManager = null;

	private SerialPort mSerialPort;
	/**
	 * AC8227L ttyMT2
	 * MT3561 ttyMT1
	 */
	private String mPortPath = "/dev/ttyMT2";
	private final String REQUEST_SERIALPORT = "com.hcn.request.serialport";
	private final String RELEASE_SERIALPORT = "com.hcn.release.serialport";

	//int 0:hide 1:show
	private static final String KEY_CAR_BATTERY_SHOW = "car_battery_show";
	private static final String KEY_CAR_SPEED_SHOW = "car_speed_show";
	private static final String KEY_CAR_LAMP_SHOW = "car_lamp_show";
	private static final String KEY_CAR_SERIAL_BAUD = "car_serial_baud";

	private OutputStream mOutputStream;
	private InputStream mInputStream;
	private static final int REV_BUF_LEN = 1024 * 3;
	private byte[] m_ReceiveBuf = new byte[REV_BUF_LEN];
	private byte[] m_ReadBuf = new byte[1024 * 2];
	public int m_iWritePos = 0;// 接收数组下标
	public int m_iReadPos = 0;

	public PacketManager getPacketManager() {
		return mPacketManager;
	}

	public CanDataBaseDecorder getBaseDecorder() {
		return mBaseDecorder;
	}

	public CanDataBaseDecorder getBaseSecondDecorder() {
		return mBaseSecondDecorder;
	}

	private RadarDataManager mRadarDataManager;
	private RadarBean mRadarBean;


	@Override
	public void onCreate() {
		// TODO Auto-generated method stub
		super.onCreate();
		CanApp.GetInstance().setCanService(this);
		Util.showAirCtrlFloatWin();
		Util.showCameraCtrlFloatWin();

		if (mRadarDataManager == null) {
			mRadarDataManager = new RadarDataManager();
		}
		if (mRadarBean == null) {
			mRadarBean = new RadarBean();
		}
		mRadarDataManager.setRadarBean(mRadarBean);

		//适配8.0service
		NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
		NotificationChannel mChannel = null;
		if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
			mChannel = new NotificationChannel(CHANNEL_ID_STRING, getString(R.string.app_name), NotificationManager.IMPORTANCE_HIGH);
			notificationManager.createNotificationChannel(mChannel);
			Notification notification = new Notification.Builder(getApplicationContext(), CHANNEL_ID_STRING).build();
			if (SystemInfo.getInstance().isAC8257()) {
				//com.android.internal.messages.nano.SystemMessageProto.SystemMessage.NOTE_FOREGROUND_SERVICES 40
				startForeground(40, notification);
			} else {
				startForeground(1, notification);
			}
		}

		mPacketManager = new PacketManager();
		mPacketManager.registerUnpackCallBack(this);
		//服务重启后重置版本号
		Settings.System.putString(getContentResolver(), CanDataBaseDecorder.CAN_VERSION, "");
        Settings.System.putInt(CanApp.GetInstance().getContentResolver(), SettingsConstant.KEY_INSTANT_SPEED, 0);
        Settings.System.putInt(CanApp.GetInstance().getContentResolver(), SettingsConstant.KEY_AVERAGE_SPEED, 0);
        Settings.System.putInt(CanApp.GetInstance().getContentResolver(), SettingsConstant.KEY_INSTANT_SPEED_UNIT, 0);
        Settings.System.putInt(CanApp.GetInstance().getContentResolver(), SettingsConstant.KEY_GEAR_MODE, -1);
        int aux_audio_status=Settings.System.getInt(CanApp.GetInstance().getContentResolver(),  HConfig.aux_audio_status, ExtAudioMuxer.ExtAudioAvailable ? 1 : 0);
        /** 禅道需求号：13038*/
        if (aux_audio_status==-1){
          Settings.System.putInt(CanApp.GetInstance().getContentResolver(),  HConfig.aux_audio_status, ExtAudioMuxer.ExtAudioAvailable ? 1 : 0);
        }
		InitDataDecorder();

        openSerialPort();

        /**
		 * AC8257 带AVM 版本：persist.sys.has.avm=1 表示带AVM
		 * 1、泊车雷达默认为关 .雷达显示默认为关。
		 * 2、改装全景 默认为开。屏蔽掉倒车界面所有协议相关 按钮。
		 */

		if ( (SystemInfo.getInstance().isAC8257()
				|| SystemInfo.getInstance().isUIS8581()
				|| SystemInfo.getInstance().isSM6225()
				||SystemInfo.getInstance().isT527()) && SystemInfo.getInstance().hasCommonDecoder()) {
			CanDataBaseDecorder.default_park_radar_value = 1;
			CanDataBaseDecorder.default_radar_disp_value = 1;
			CanDataBaseDecorder.default_radar_panoram_value = 1;
			//每次重启服务 判断速度来自CAN 的属性 还原为默认值0
			Utility.setSystemProperty(HCNConstants.SPEED_FROM_CAN, "0");
			Utility.setSystemProperty(HCNConstants.DYNAMIC_LINE_ANGLE, "0");
			Util.setProperties();
		}

		mWorkThread = new HandlerThread("work thread");
		mWorkThread.start();
		mWorkHandler = new Handler(mWorkThread.getLooper()) {
			@Override
			public void handleMessage(Message msg) {
				super.handleMessage(msg);
				if (msg.what == 0x01) {
					try {
						if (mBaseDecorder != null) {
							mBaseDecorder.ParseData((byte[]) msg.obj, msg.arg1);
							//用于处理睿志诚单独的通用协议 只用于AC8257 平台带360 配置
							if (SystemInfo.getInstance().hasAtmosphereLamp() && atmosphereLampDataDecoder != null) {
								atmosphereLampDataDecoder.ParseData((byte[]) msg.obj, msg.arg1);
							}
							if (SystemInfo.getInstance().hasCommonDecoder() && avmDataDecoder != null) {
								avmDataDecoder.ParseData((byte[]) msg.obj, msg.arg1);
							}
						}
					} catch (ArrayIndexOutOfBoundsException e) {
						Log.e(TAG, "ParseData ArrayIndexOutOfBoundsException");
						e.printStackTrace();
					}
				}
			}
		};

		mAnalyzeThread = new AnalyzeThread();
		mAnalyzeThread.start();
		mReadThread = new ReadThread();
		mReadThread.start();

		mTimeThread = new TimeThread();
		mTimeThread.setUncaughtExceptionHandler(new MyModeUncaughtExceptionHandler());
		mTimeThread.start();

		if (null != mBaseDecorder) {
			mBaseDecorder.onCreate();
		}

		mCanReceiver = new CanBroadcastReceiver();
		IntentFilter filter = new IntentFilter();
		filter.addAction(RELEASE_SERIALPORT);
		filter.addAction(REQUEST_SERIALPORT);
		filter.addAction(HCNConstants.AIR_CTRL.ACTION_AIR_CTRL);
		registerReceiver(mCanReceiver, filter);

		if (SystemInfo.getInstance().isAC8257()) {
			ShellUtils.CommandResult commandResult = ShellUtils.execCommand("dumpsys battery set level 100", false);
			Log.d(TAG, String.format("------CommandResult : %s, %s, %s", commandResult.result, commandResult.successMsg, commandResult.errorMsg));
		}
		//服务重启之后要清掉外温显示
		Util.sendOutdoorTemp("");

		Intent intent_init_can = new Intent(HCNConstants.ACTION_INIT_CAN);
		CanApp.GetInstance().sendBroadcast(intent_init_can);

	}

    public void openSerialPort() {
        mSerialPort = new SerialPort();

        if (SystemInfo.getInstance().isAC8227L()) {
            mPortPath = "/dev/ttyMT2";
        } else if (SystemInfo.getInstance().isMT3561()
                ||SystemInfo.getInstance().isMT8321()) {
            mPortPath = "/dev/ttyMT1";
        } else if (SystemInfo.getInstance().isMT2712()) {
            mPortPath = "/dev/ttyS3";
        } else if (SystemInfo.getInstance().isAC8257()
                ||SystemInfo.getInstance().isMT8163()) {
            mPortPath = "/dev/ttyS2";
        } else if(SystemInfo.getInstance().isUIS8581()){
            mPortPath = "/dev/ttyS2";
        } else if(SystemInfo.getInstance().isT527()){
            mPortPath = "/dev/ttyAS5";
        } else{
            String str_port = Utility.getSystemProperty("persist.sys.can.port","");
            Log.i(TAG,"get can port is "+str_port);
            //SM6225 ttyHS3
            if(mPortPath!=null&&mPortPath.length()>0){
                mPortPath=str_port;
            }
        }

        Log.i(TAG,"set serial port "+mPortPath);
        //如果在CAN BOX 升级界面 。且 CAN 服务被杀后再起来。不让其打开串口。避免串口占用导致CAN BOX 升级失败。低概率事件 但是可以保证CAN BOX升级成功。
        if (Util.isForeground(this, "AutoCanUpgradeActivity")) {
            mPortPath = "";
        }
        mSerialPort.openSerialPort(new File(mPortPath), mPacketManager.getBaudrate());

        mInputStream = mSerialPort.getInputStream();
        mOutputStream = mSerialPort.getOutputStream();
    }

    public SerialPort getmSerialPort() {
        return mSerialPort;
    }

    @Override
	public void onDestroy() {
		// TODO Auto-generated method stub
		super.onDestroy();
		Log.i(TAG, "onDestroy");
		unregisterReceiver(mCanReceiver);
		if (null != mBaseDecorder) {
			mBaseDecorder.onDestroy();
		}
		mBaseDecorder = null;

		if (null != mBaseSecondDecorder) {
			mBaseSecondDecorder.onDestroy();
		}
		mBaseSecondDecorder = null;


		mReadThread.interrupt();
		mAnalyzeThread.interrupt();
		mWorkThread.quit();
		mTimeThread.interrupt();
		mPacketManager.unregisterUnpackCallBack(this);

		try {
			if (mOutputStream != null) {
				mOutputStream.close();
			}
			if (mInputStream != null) {
				mInputStream.close();
			}
			if (mSerialPort != null) {
				mSerialPort.close();
			}
			mSerialPort = null;
			mInputStream = null;
			mOutputStream = null;
		} catch (IOException e) {
			e.printStackTrace();
		}
		CanApp.GetInstance().setCanService(null);
	}

	@Override
	public IBinder onBind(Intent intent) {
		// TODO Auto-generated method stub
		return myBinder;
	}

	private void InitDataDecorder() {
		SystemInfo.getInstance().setHasAtmosphereLamp(true);
		if (SystemInfo.getInstance().hasCommonDecoder()) {
			switch (CanApp.GetInstance().getCarCompany()) {
				case AutoCanBusType.Raise:
				case AutoCanBusType.OUDI://欧迪转向解析和睿志诚一样
					avmDataDecoder = new RaiseDataDecoder();
					break;
				case AutoCanBusType.HW:
					avmDataDecoder = new HWDataDecoer();
					break;
			}
		}

		MyContants.SYSTEM_TEMP_F = Settings.System.getInt(getContentResolver(), CanDataBaseDecorder.CAN_TEMP_UNIT,0);
		Log.i(TAG, "InitDataDecorder Model=" + CanApp.getCanBusType());
		if (CanApp.GetInstance().getCarCompany() == HW
		|| CanApp.GetInstance().getCarCompany() == AutoCanBusType.WY ) {
			mPacketManager.setPacketType(PacketManager.HEAD_5AA5);
		}
		//如果支持竖屏第二路空调 由于协议只有一份，不根据车型初始化实例，根据是否支持该功能统一初始化
		//如需拓展或根据机型判断，可以继承 其实现
		if (Util.isSupportPortSecondSerialCtrl()) {
			mBaseSecondDecorder = new RaisePortAirCtrlDecoder(this);
		}

		switch (CanApp.getCanBusType()) {
			case AutoCanBusType.eCBT_XPDZ:
				mBaseDecorder = new VWDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XP_MZD_BT50:
				mBaseDecorder = new SimpleSoftMazdaBT50Decoder(this);
				break;
			case AutoCanBusType.eCBT_XP_GM_INSIGNIA:
				mBaseDecorder = new GM_OP_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XP_BMW_E46:
            case AutoCanBusType.eCBT_XP_BMW_E90:
				mBaseDecorder = new BWMDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_DZGOLF7:
			case AutoCanBusType.eCBT_17MOGOTAN:
				mBaseDecorder = new VW_Golf7DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_Nissan_XTrail:
            case AutoCanBusType.eCBT_XP_Nissan_20Sentra:
            case AutoCanBusType.eCBT_XP_Nissan_14_20Rogue:
            case AutoCanBusType.eCBT_XP_Nissan_15_21RogueSporta:
            case AutoCanBusType.eCBT_XP_Nissan_16_19Maxima:
            case AutoCanBusType.eCBT_XP_Nissan_17_21Kicks:
            case AutoCanBusType.eCBT_XP_Nissan_12_20Juke:
            case AutoCanBusType.eCBT_XP_Nissan_18_20Terra:
            case AutoCanBusType.eCBT_XP_Nissan_15_Third_Loula:
            case AutoCanBusType.eCBT_XP_Nissan_16sylphy:
            case AutoCanBusType.eCBT_XP_Nissan_20Versa:
            case AutoCanBusType.eCBT_XP_Nissan_16Pulsar:
            case AutoCanBusType.eCBT_XP_Nissan_17Kicks:
            case AutoCanBusType.eCBT_XP_Nissan_18_20X_Trail:
				mBaseDecorder = new Nissan_XP_XTrailDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_15KMR:
			case AutoCanBusType.eCBT_Prado:
			case AutoCanBusType.eCBT_XP_TOYOTA:
			case AutoCanBusType.eCBT_XP_TOYOTA_12CAMRY:
			case AutoCanBusType.eCBT_XP_TOYOTA_18CAMRY:
			case AutoCanBusType.eCBT_XP_TOYOTA_15HIGHLANDER_MANUAL:
			case AutoCanBusType.eCBT_XP_TOYOTA_15HIGHLANDER_AUTO:
			case AutoCanBusType.eCBT_XP_TOYOTA_14TUNDRA_MANUAL:
			case AutoCanBusType.eCBT_XP_TOYOTA_14TUNDRA_AUTO:
			case AutoCanBusType.eCBT_XP_TOYOTA_16TACOMA_AUTO:
			case AutoCanBusType.eCBT_XP_TOYOTA_16TACOMA_MANUAL:
            case AutoCanBusType.eCBT_XP_TOYOTA_12_19PriusC:
            case AutoCanBusType.eCBT_XP_TOYOTA_14_18Auris:
            case AutoCanBusType.eCBT_XP_TOYOTA_14_21Tundra:
            case AutoCanBusType.eCBT_XP_TOYOTA_14_20Land_Cruiser_Prado:
            case AutoCanBusType.eCBT_XP_TOYOTA_12_20Land_Cruiser200:
            case AutoCanBusType.eCBT_XP_TOYOTA_21_Up_LC300:
            case AutoCanBusType.eCBT_XP_TOYOTA_16_20Fortuner:
            case AutoCanBusType.eCBT_XP_TOYOTA_14_204Runner:
            case AutoCanBusType.eCBT_XP_TOYOTA_21_LC300:
            case AutoCanBusType.eCBT_XP_TOYOTA_20_Frontlander:
            case AutoCanBusType.eCBT_XP_TOYOTA_20_Wildlander:
            case AutoCanBusType.eCBT_XP_TOYOTA_23_Fortuner_Auto:
            case AutoCanBusType.eCBT_XP_TOYOTA_23_Fortuner_Manual:
				mBaseDecorder = new ToyotaDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_12Civici:
			case AutoCanBusType.eCBT_12CRV:
				mBaseDecorder = new Honda_12CIVICDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_16Civici:
			case AutoCanBusType.eCBT_17CRV:
            case AutoCanBusType.eCBT_XP_HONDA_20CVR:
            case AutoCanBusType.eCBT_XP_HONDA_20DYSSEY:
				mBaseDecorder = new HONDADataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HDF1:
			case AutoCanBusType.eCBT_HDF1_H_P:
			case AutoCanBusType.eCBT_HW_17CRV:
			case AutoCanBusType.eCBT_HW_HONDA_19CRV:
			case AutoCanBusType.eCBT_HW_Fengfan:
			case AutoCanBusType.eCBT_HW_15_SIBORUI:
			case AutoCanBusType.eCBT_HW_HONDA_Compound1:
			case AutoCanBusType.eCBT_HW_HONDA_Compound2:
			case AutoCanBusType.eCBT_HW_HONDA_15Odessey_TW:
			case AutoCanBusType.eCBT_HW_HONDA_18Odessey_TW:
			case AutoCanBusType.eCBT_HW_HONDA_VEZEL_HI:
			case AutoCanBusType.eCBT_HW_HONDA_P_12CRV:
			case AutoCanBusType.eCBT_HW_HONDA_19SPIRIOR:
			case AutoCanBusType.eCBT_HW_HONDA_20_VE1:
			case AutoCanBusType.eCBT_HW_HONDA_21CRV:
			case AutoCanBusType.eCBT_HW_HONDA_21HY:
			case AutoCanBusType.eCBT_HW_HONDA_22CIVI:
			case AutoCanBusType.eCBT_HW_HONDA_22YAGE:
			case AutoCanBusType.eCBT_HW_HONDA_22CRIDE:
			case AutoCanBusType.eCBT_HW_HONDA_21FIT:
			case AutoCanBusType.eCBT_HW_HONDA_19ELYSION:
			case AutoCanBusType.eCBT_HW_HONDA_15ODYSSEY_SubTop:
			case AutoCanBusType.eCBT_HW_HONDA_20ODYSSEY_MACAO:
			case AutoCanBusType.eCBT_HW_HONDA_22STEP_SWG:
			case AutoCanBusType.eCBT_HW_HONDA_17ACURA_MDX:
			case AutoCanBusType.eCBT_HW_HONDA_23XRV:
			case AutoCanBusType.eCBT_HW_HONDA_P_09CRV_AUTO:
			case AutoCanBusType.eCBT_HW_HONDA_P_06CRV_AUTO:
			case AutoCanBusType.eCBT_HW_HONDA_P_09CRV_MANUAL:
			case AutoCanBusType.eCBT_HW_HONDA_P_06CRV_MANUAL:
			case AutoCanBusType.eCBT_HW_HONDA_P_06CRV_AUTO2:
			case AutoCanBusType.eCBT_HW_HONDA_P_09CRV_AUTO2:
            case AutoCanBusType.eCBT_HW_HONDA_16CRV:
            case AutoCanBusType.eCBT_HW_HONDA_18_Present_Clarity:
            case AutoCanBusType.eCBT_HW_HONDA_14_present_XRV:
            case AutoCanBusType.eCBT_HW_HONDA_14_present_Vezel:
            case AutoCanBusType.eCBT_HW_HONDA_17_present_Gienia:
            case AutoCanBusType.eCBT_HW_HONDA_12_15_Civic_Low_North_American:
            case AutoCanBusType.eCBT_HW_HONDA_12_15_Civic_High_North_American:
            case AutoCanBusType.eCBT_HW_HONDA_16_21_Civic:
            case AutoCanBusType.eCBT_HW_HONDA_17_present_Avancier:
            case AutoCanBusType.eCBT_HW_HONDA_16_18_Elysion:
            case AutoCanBusType.eCBT_HW_HONDA_15_present_City:
            case AutoCanBusType.eCBT_HW_HONDA_15_present_Greiz:
            case AutoCanBusType.eCBT_HW_HONDA_12_16_CRV_LOW_North_American:
            case AutoCanBusType.eCBT_HW_HONDA_12_16_CRV_High_North_American:
            case AutoCanBusType.eCBT_HW_HONDA_15_18_Odyssey_High_360:
            case AutoCanBusType.eCBT_HW_HONDA_15_18_Odyssey_MAX_360:
            case AutoCanBusType.eCBT_HW_HONDA_15_18_Odyssey_SMALL_MAX_360:
            case AutoCanBusType.eCBT_HW_HONDA_19_present_Odyssey:
            case AutoCanBusType.eCBT_HW_HONDA_13_17_Accord:
            case AutoCanBusType.eCBT_HW_HONDA_18_21_Accord:
            case AutoCanBusType.eCBT_HW_HONDA_14_20_Freed:
            case AutoCanBusType.eCBT_HW_HONDA_23_present_Freed:
            case AutoCanBusType.eCBT_HW_HONDA_22_present_ZRV:
            case AutoCanBusType.eCBT_HW_HONDA_23_present_HRV:
            case AutoCanBusType.eCBT_HW_HONDA_17_present_URV:
            case AutoCanBusType.eCBT_HW_HONDA_21_present_LIFE:
            case AutoCanBusType.eCBT_HW_HONDA_21_present_MNV:
            case AutoCanBusType.eCBT_HW_HONDA_19_present_Envix:
            case AutoCanBusType.eCBT_HW_HONDA_22_present_Integra:
            case AutoCanBusType.eCBT_HW_HONDA_14_present_Jazz:
            case AutoCanBusType.eCBT_HW_HONDA_15_present_Pilot_North_American:
            case AutoCanBusType.eCBT_HW_HONDA_19_present_Passport_North_American:
            case AutoCanBusType.eCBT_HW_HONDA_18_present_Insight_North_American:
            case AutoCanBusType.eCBT_HW_HONDA_16_21_ACURA_CDX:
            case AutoCanBusType.eCBT_HW_HONDA_23_24_Breeze:
            case AutoCanBusType.eCBT_HW_HONDA_P_17_21_CRV_L:
            case AutoCanBusType.eCBT_HW_HONDA_P_17_21_CRV_H:
            case AutoCanBusType.eCBT_HW_HONDA_P_12_Civic:
            case AutoCanBusType.eCBT_HW_HONDA_P_14_Civic_L:
            case AutoCanBusType.eCBT_HW_HONDA_P_14_Civic_H:
            case AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_LXNA:
            case AutoCanBusType.eCBT_HW_HONDA_22_CRV:
            case AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_EXNA:
            case AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_EXLNA_S:
            case AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_EXLNA_R:
            case AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_EXLNA_N:
            case AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_EXLNA_NR:
            case AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_Tour:
            case AutoCanBusType.eCBT_HW_HONDA_11_17Odyssey_Tour_Elite:
            case AutoCanBusType.eCBT_HW_HONDA_HRV_Oceania:
            case AutoCanBusType.eCBT_HW_HONDA_17_21STEPWGN:
            case AutoCanBusType.eCBT_HW_HONDA_12_16CRV_H:
            case AutoCanBusType.eCBT_HW_HONDA_12_15Civic_H:
				mBaseDecorder = new HDF1DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_HONDA_YAGE9:
				mBaseDecorder = new Yage9DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_HONDA_ELYSION:
			case AutoCanBusType.eCBT_HW_HONDA_ODYSSEY09_14:
				mBaseDecorder = new ElysionDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_HONDA_12CRV:
				mBaseDecorder = new CRV12_DataDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				mPacketManager.setBaudrate(19200);
				break;
			case AutoCanBusType.eCBT_HW_HONDA_15CRV_HI:
				mBaseDecorder = new CRV15High_DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_HONDA_ODYSSEY:
				mBaseDecorder = new OdysseyDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_BESTURN_09_12B50:
				mBaseDecorder = new Besturn09_12B50Decoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_BESTURN_09B70:
				mBaseDecorder = new Besturn09B70Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_BESTURN_17X40:
				mBaseDecorder = new Besturn17X40Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_BESTURN_17X80_HIGH:
			case AutoCanBusType.eCBT_HW_BESTURN_17X80_LOW:
				mBaseDecorder = new Besturn17X80Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_BESTURN_13X80:
				mBaseDecorder = new Besturn13X80Decoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_BESTURN_16B50:
				mBaseDecorder = new Besturn16B50Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_DF_JY:
				mBaseDecorder = new DongfengJingYiDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_DF_FS_AX5:
			case AutoCanBusType.eCBT_HW_DF_FS_AX7_HIGH_360:
			case AutoCanBusType.eCBT_HW_DF_FS_AX7_HIGH_NO360:
			case AutoCanBusType.eCBT_HW_DF_FS_AX7_LOW:
				mBaseDecorder = new DFFengShenDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_DF_FD_MX6:
				mBaseDecorder = new DFFDMX6DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_DF_FG_580:
			case AutoCanBusType.eCBT_HW_DF_FG_S560:
			case AutoCanBusType.eCBT_HW_DF_FG_S560_HI:
				mBaseDecorder = new DFFG580DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_BISU_T3:
			case AutoCanBusType.eCBT_HW_BISU_M3:
				mBaseDecorder = new BiSuDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_LIFAN_13K720:
				mBaseDecorder = new LiFan13K720DataDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_FIAT_FX:
				mBaseDecorder = new FiatFeiXiangDataDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
//			case AutoCanBusType.eCBT_HW_FIAT_DB:
//				mBaseDecorder = new FiatDuoBaoDataDecoder(this);
//				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
//				break;
			case AutoCanBusType.eCBT_HW_BYD_F3SR:
			case AutoCanBusType.eCBT_HW_BYD_S6:
			case AutoCanBusType.eCBT_HW_BYD_YUAN:
			case AutoCanBusType.eCBT_HW_BYD_18YUAN:
				mBaseDecorder = new BYDDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_BESTURN_12B90:
			case AutoCanBusType.eCBT_HW_BESTURN_13B50:
				mBaseDecorder = new Besturn12B90DataDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_BESTURN_14B70:
				mBaseDecorder = new Besturn14B70DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_HONDA_7ACCORD_DUAL:
			case AutoCanBusType.eCBT_DJ_HONDA_7ACCORD_SINGLE:
			case AutoCanBusType.eCBT_DJ_HONDA_7ACCORD_AUTO:
				mBaseDecorder = new Daojun7YageDataDecoder(this);
				mPacketManager.setBaudrate(9600);
				break;
			case AutoCanBusType.eCBT_HW_FORD_12_FIESTA:
				mBaseDecorder = new FordHW12FiestaDataDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_DJ_TOYATA_CROWN:
			case AutoCanBusType.eCBT_DJ_TOYATA_12CROWN_JAPAN:
			case AutoCanBusType.eCBT_DJ_TOYATA_12CROWN_HIGH:
			case AutoCanBusType.eCBT_DJ_TOYATA_12CROWN_LOW:
			case AutoCanBusType.eCBT_DJ_TOYOTA_PRADO_LO:
			case AutoCanBusType.eCBT_DJ_TOYOTA_PRADO_HI:
			case AutoCanBusType.eCBT_DJ_TOYOTA_LEXUS_COROLLA:
			case AutoCanBusType.eCBT_DJ_TOYOTA_Highlander_L:
			case AutoCanBusType.eCBT_DJ_TOYOTA_Highlander_H:
			case AutoCanBusType.eCBT_DJ_TOYOTA_Reiz:
			case AutoCanBusType.eCBT_DJ_TOYOTA_Camry:
				mBaseDecorder = new DogenToyataCrownDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_BYD_F6:
				mBaseDecorder = new DogenBYDF6DataDecoder(this);
				mPacketManager.setBaudrate(9600);
				break;
			case AutoCanBusType.eCBT_DJ_BYD_S6_LO:
			case AutoCanBusType.eCBT_DJ_BYD_S6_HI:
			case AutoCanBusType.eCBT_RSW_BYD_S6_HI:
			case AutoCanBusType.eCBT_RSW_BYD_S6_LO:
			case AutoCanBusType.eCBT_DJ_BYD_SR:
				mBaseDecorder = new DogenBYDS6SRDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_CHANGAN_CX70:
			case AutoCanBusType.eCBT_HW_CHANGAN_CX70_AT:
			case AutoCanBusType.eCBT_HW_CHANGAN_CX70_XER:
			case AutoCanBusType.eCBT_HW_CHANGAN_CX70_XER_AT:
				mBaseDecorder = new HW_Decoder_ChangAnCX70(this);
				break;
//		case AutoCanBusType.eCBT_DJ_GM_PARK_AVENUE:
//		case AutoCanBusType.eCBT_DJ_GM_JunWei:
//		case AutoCanBusType.eCBT_DJ_GM_MaiRuiBao:
//		case AutoCanBusType.eCBT_DJ_GM_ATS_HIGH:
//		case AutoCanBusType.eCBT_DJ_GM_ATS_LOW:
//		case AutoCanBusType.eCBT_DJ_GM_XTS:
			case AutoCanBusType.eCBT_DJ_GM_6COM1:
			case AutoCanBusType.eCBT_DJ_GM_6COM1_XTS_SRX:
			case AutoCanBusType.eCBT_DJ_GM_6COM1_ATS:
			case AutoCanBusType.eCBT_DJ_GM_ENVISION_CD:
            case AutoCanBusType.eCBT_OD_CADILLAC_Escalade:
				mBaseDecorder = new DogenGMDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_FORD_YH_FIESTA:
				mBaseDecorder = new DogenFordYihuFiesta(this);
				break;
			case AutoCanBusType.OD_HONDA_ODYSEEY_YAGE:
				mBaseDecorder = new OudiYageOdyseeyDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_RUIQI6:
			case AutoCanBusType.eCBT_HW_NISSAN_RUIQI7:
			case AutoCanBusType.eCBT_HW_NISSAN_S15:
			case AutoCanBusType.eCBT_HW_NISSAN_RUIQI6_TRAM:
			case AutoCanBusType.eCBT_HW_NISSAN_S15_AUTO:
            case AutoCanBusType.eCBT_HW_NISSAN_19_22_FengGuangIX5:
				mBaseDecorder = new HW_NissanRuiqi6Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_NAZHIJIE_U6:
				mBaseDecorder = new NazhijieDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_Peugeot2008:
			case AutoCanBusType.eCBT_Citroen_C3XR:
			case AutoCanBusType.eCBT_Peugeot301:
			case AutoCanBusType.eCBT_16CitroenSJ:
			case AutoCanBusType.eCBT_16Peugeot308:
			case AutoCanBusType.eCBT_16Peugeot308L:
			case AutoCanBusType.eCBT_Peugeot3008:
			case AutoCanBusType.eCBT_14Peugeot408:
			case AutoCanBusType.eCBT_14Peugeot408_Mid:
			case AutoCanBusType.eCBT_CitroenSJ:
			case AutoCanBusType.eCBT_CitroenC4L:
			case AutoCanBusType.eCBT_XP_PSA_2017_4008:
			case AutoCanBusType.eCBT_XP_PSA_2005_407:
			case AutoCanBusType.eCBT_XP_PSA_BERLINGO:
			case AutoCanBusType.eCBT_XP_PSA_2016_308:
				mBaseDecorder = new PeugeotDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_DACIA:
			case AutoCanBusType.eCBT_XP_Koleos:
			case AutoCanBusType.eCBT_XP_DUSTER:
			case AutoCanBusType.eCBT_XP_Clio_M:
			case AutoCanBusType.eCBT_XP_Clio_H:
				mBaseDecorder = new Renault_DaciaDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_BENZ_B200:
				mBaseDecorder = new Benz_B200DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_BENZ_B200_VITO:
				mBaseDecorder = new Benz_B200_VitoDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XP_BAOJUN730:
			case AutoCanBusType.eCBT_XP_BAOJUN_HIGH:
				mBaseDecorder = new BaoJunDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XP_MAZDA_MAZDA3:
            case AutoCanBusType.eCBT_XP_MZD_17_19Mazda6:
            case AutoCanBusType.eCBT_XP_MZD_17_19Atenza:
            case AutoCanBusType.eCBT_XP_MZD_15_19CX3:
            case AutoCanBusType.eCBT_XP_MZD_15_19M2:
            case AutoCanBusType.eCBT_XP_MZD_14Axela:
            case AutoCanBusType.eCBT_XP_MZD_M8:
				mBaseDecorder = new Mazda14DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XP_KIA_SORENTO:
			case AutoCanBusType.eCBT_XP_KIA_IX35:
			case AutoCanBusType.eCBT_XP_KIA_SONATA_9:
            case AutoCanBusType.eCBT_XP_KIA_14_20Mistra:
            case AutoCanBusType.eCBT_XP_KIA_17_20Sportage:
            case AutoCanBusType.eCBT_XP_KIA_19_20Santa_Fe_XL:
				mBaseDecorder = new Kia_SorentoDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XP_ISUZU_20DMAX:
				mBaseDecorder = new SimpleSoft_ISUZU_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XP_Jeep_Renegade:
				mBaseDecorder = new JeepDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_Dual_CANBUS:
				mBaseDecorder = new DualDataDecorder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_0x03);
				mPacketManager.setBaudrate(115200);
				break;
			case AutoCanBusType.eCBT_FIAT_15Doblo:
				mBaseDecorder = new FIAT_Doblo15DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_FLAT:
            case AutoCanBusType.eCBT_XP_FIAT_Vehlcles:
            case AutoCanBusType.eCBT_XP_FIAT_Classlc:
            case AutoCanBusType.eCBT_XP_FIAT_Linea:
            case AutoCanBusType.eCBT_XP_FIAT_Punto:
            case AutoCanBusType.eCBT_XP_FIAT_Doblo:
            case AutoCanBusType.eCBT_XP_FIAT_Florino:
            case AutoCanBusType.eCBT_XP_FIAT_07Bravo:
            case AutoCanBusType.eCBT_XP_FIAT_10Ducato:
            case AutoCanBusType.eCBT_XP_FIAT_16Tipo:
            case AutoCanBusType.eCBT_XP_FIAT_17Mobi:
            case AutoCanBusType.eCBT_XP_FIAT_17Toro:
            case AutoCanBusType.eCBT_XP_FIAT_15Uno:
            case AutoCanBusType.eCBT_XP_FIAT_19AegeaHB:
            case AutoCanBusType.eCBT_XP_FIAT_17Argo:
            case AutoCanBusType.eCBT_XP_FIAT_18Cronos:
            case AutoCanBusType.eCBT_XP_FIAT_14Ottimo:
            case AutoCanBusType.eCBT_XP_FIAT_12Viaggio:
            case AutoCanBusType.eCBT_XP_FIAT_Bravo:
				mBaseDecorder = new FIAT_FiorinoDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_LZ_OPEL_GENERAL:
				mBaseDecorder = new LZ_OpelGeneral_Decoder(this);
				break;
            case AutoCanBusType.eCBT_LZ_OPEL_NO_CD:
                mBaseDecorder = new LZ_Opel_NO_CD_Decoder(this);
                mPacketManager.setPacketType(PacketManager.HEAD_FD_STANDARD);
                break;
            case AutoCanBusType.eCBT_LZ_OPEL_Customization:
                mBaseDecorder = new LZ_Opel_NO_CD_Customization_Decoder(this);
                mPacketManager.setPacketType(PacketManager.HEAD_FD_NONE);
                break;
			case AutoCanBusType.eCBT_OPEL_GENERAL:
			case AutoCanBusType.eCBT_XP_MAZDA_GENERAL:
            case AutoCanBusType.eCBT_XP_OPEL_04_08VectraC:
            case AutoCanBusType.eCBT_XP_OPEL_07_10MerivaA:
            case AutoCanBusType.eCBT_XP_OPEL_Combo:
            case AutoCanBusType.eCBT_XP_OPEL_Agila:
            case AutoCanBusType.eCBT_XP_OPEL_Tigra:
            case AutoCanBusType.eCBT_XP_MAZDA_09_13MAZDA3:
            case AutoCanBusType.eCBT_XP_MAZDA_05_16MAZDA5:
				mBaseDecorder = new OpelGeneralDecorder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_TWO_CHK);
				break;
			case AutoCanBusType.eCBT_FORD_FOCUS:
				mBaseDecorder = new FordFocusDecorder(this);
				break;
			case AutoCanBusType.eCBT_FORD_09FOCUS:
				mBaseDecorder = new Ford09FocusDecorder(this);
				break;
			case AutoCanBusType.eCBT_GM_GENERAL:
			case AutoCanBusType.eCBT_GM_17GL8:
			case AutoCanBusType.eCBT_GM_16MALIBU:
			case AutoCanBusType.eCBT_GM_17REGAL:
			case AutoCanBusType.eCBT_GM_EXCELLE:
			case AutoCanBusType.eCBT_GM_MALIBU:
			case AutoCanBusType.eCBT_GM_ENCORE_L:
			case AutoCanBusType.eCBT_GM_ASTRA:
            case AutoCanBusType.eCBT_GM_Meriva_B:
				mBaseDecorder = new GM_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_1:
			case AutoCanBusType.eCBT_HW_NISSAN_2:
			case AutoCanBusType.eCBT_HW_NISSAN_3:
			case AutoCanBusType.eCBT_HW_NISSAN_4:
			case AutoCanBusType.eCBT_HW_NISSAN_5:
			case AutoCanBusType.eCBT_HW_NISSAN_6:
			case AutoCanBusType.eCBT_HW_NISSAN_7:
			case AutoCanBusType.eCBT_HW_NISSAN_19TEANA:
			case AutoCanBusType.eCBT_HW_NISSAN_19QIJUN:
			case AutoCanBusType.eCBT_HW_NISSAN_20XUANYI:
			case AutoCanBusType.eCBT_HW_NISSAN_NODATA:
			case AutoCanBusType.eCBT_HW_NISSAN_TUDA:
			case AutoCanBusType.eCBT_HW_NISSAN_20NAWALA:
			case AutoCanBusType.eCBT_HW_NISSAN_21XUANYI:
			case AutoCanBusType.eCBT_HW_NISSAN_21_TEANA_QIJUN:
			case AutoCanBusType.eCBT_HW_NISSAN_21_QASHIQAI:
			case AutoCanBusType.eCBT_HW_NISSAN_05_08MRANO:
            case AutoCanBusType.eCBT_HW_NISSAN_23_QASHIQAI:
            case AutoCanBusType.eCBT_HW_NISSAN_23_Serena:
            case AutoCanBusType.eCBT_HW_SAMSUNG_SM7:
				mBaseDecorder = new Nissan_HW_XTrailDataDecorder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_INFINITI:
			case AutoCanBusType.eCBT_HW_INFINITI_10G37:
			case AutoCanBusType.eCBT_HW_INFINITI_16Q50L:
			case AutoCanBusType.eCBT_HW_INFINITI_17TULE:
			case AutoCanBusType.eCBT_HW_INFINITI_14QX50:
			case AutoCanBusType.eCBT_HW_INFINITI_14QX70:
			case AutoCanBusType.eCBT_HW_INFINITI_14Q50_LOW:
			case AutoCanBusType.eCBT_HW_INFINITI_15Q70_REMOVE:
			case AutoCanBusType.eCBT_HW_INFINITI_11FX35:
			case AutoCanBusType.eCBT_HW_INFINITI_14QX60:
			case AutoCanBusType.eCBT_HW_INFINITI_14QX60_P:
			case AutoCanBusType.eCBT_HW_INFINITI_15Q70_KEEP:
			case AutoCanBusType.eCBT_HW_INFINITI_16Q50L_P:
			case AutoCanBusType.eCBT_HW_INFINITI_21Q50L:
			case AutoCanBusType.eCBT_HW_INFINITI_QX50_P:
			case AutoCanBusType.eCBT_HW_INFINITI_08_12TEANA_KEEP:
			case AutoCanBusType.eCBT_HW_INFINITI_08_12TEANA_REMOVE:
			case AutoCanBusType.eCBT_HW_INFINITI_20QX60_CD:
            case AutoCanBusType.eCBT_HW_INFINITI_20QX60_CD_P:
            case AutoCanBusType.eCBT_HW_INFINITI_08_14Murano_P:
            case AutoCanBusType.eCBT_HW_INFINITI_08_14Murano_P_Remove:
            case AutoCanBusType.eCBT_HW_INFINITI_08_14Murano:
            case AutoCanBusType.eCBT_HW_INFINITI_08_14Murano_Remove:
            case AutoCanBusType.eCBT_HW_INFINITI_20Q70_CD:
				mBaseDecorder = new Decoder_HW_INFINITI(this);
				break;
			case AutoCanBusType.eCBT_HW_VW:
			case AutoCanBusType.eCBT_HW_VW_09_LY:
			case AutoCanBusType.eCBT_HW_BENZ_AB:
			case AutoCanBusType.eCBT_HW_BENZ_R320:
            case AutoCanBusType.eCBT_HW_BMW_E39:
            case AutoCanBusType.eCBT_HW_BENZ_BZ11:
				mBaseDecorder = new VWDataDecorder_hiworld(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_TOYOTA_HW_09RAV4_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_13RAV4_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_09HLD_AUTO_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_09HLD_MAN_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_14BD_AUTO_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_14BD_MAN_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_12_13_KMR_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_15_16KMR_12RZ_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_09_KMR_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_12LX_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_15HLD_AUTO_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_15HLD_MANUL_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_07_KLL_AUTO_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_14_KLL_AUTO_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_02_09_PRADO_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_20_BPZ_P:
			case AutoCanBusType.eCBT_TOYOTA_PRADO:
			case AutoCanBusType.eCBT_TOYOTA_PRADO_18:
			case AutoCanBusType.eCBT_TOYOTA:
			case AutoCanBusType.eCBT_TOYOTA_COROLLA_14:
			case AutoCanBusType.eCBT_TOYOTA_CAMRY_18:
			case AutoCanBusType.eCBT_TOYOTA_HW_Alpha:
			case AutoCanBusType.eCBT_TOYOTA_CAMRY_12:
			case AutoCanBusType.eCBT_TOYOTA_CAMRY_POWER:
			case AutoCanBusType.eCBT_TOYOTA_COROLLA_18:
			case AutoCanBusType.eCBT_TOYOTA_HW_AEF_P:
			case AutoCanBusType.eCBT_TOYOTA_HW_20_RAV4:
			case AutoCanBusType.eCBT_TOYOTA_HW_AVALON:
			case AutoCanBusType.eCBT_TOYOTA_HW_14CROWN_LO:
			case AutoCanBusType.eCBT_LEXUS_HW_18ES200_CD:
			case AutoCanBusType.eCBT_LEXUS_HW_09ES350_CD:
			case AutoCanBusType.eCBT_LEXUS_HW_09ES350:
			case AutoCanBusType.eCBT_TOYOTA_HW_21SIENNA:
			case AutoCanBusType.eCBT_TOYOTA_HW_22HARRIER:
			case AutoCanBusType.eCBT_TOYOTA_HW_22KLUGER:
			case AutoCanBusType.eCBT_TOYOTA_HW_22Corolla_Cross:
			case AutoCanBusType.eCBT_TOYOTA_HW_22Frontlander:
			case AutoCanBusType.eCBT_LEXUS_HW_09_18ES_H:
			case AutoCanBusType.eCBT_LEXUS_HW_09_18ES_L:
			case AutoCanBusType.eCBT_TOYOTA_06_REIZ_Keep:
			case AutoCanBusType.eCBT_TOYOTA_06_REIZ_Change:
			case AutoCanBusType.eCBT_TOYOTA_HW_22_RAV4:
			case AutoCanBusType.eCBT_TOYOTA_HW_22_NOAH:
			case AutoCanBusType.eCBT_TOYOTA_HW_22_HIWORD:
			case AutoCanBusType.eCBT_TOYOTA_HW_23_HIWORD:
			case AutoCanBusType.eCBT_TOYOTA_HW_22_CROSS:
			case AutoCanBusType.eCBT_TOYOTA_HW_23_CROSS:
			case AutoCanBusType.eCBT_TOYOTA_HW_02_09_PRADO:
			case AutoCanBusType.eCBT_TOYOTA_HW_23_GRANVRA:
			case AutoCanBusType.eCBT_TOYOTA_HW_22_VELOZ:
			case AutoCanBusType.eCBT_TOYOTA_HW_21_FORTUNER:
			case AutoCanBusType.eCBT_TOYOTA_HW_23_INNOVA:
			case AutoCanBusType.eCBT_TOYOTA_HW_17_FORTUNER:
			case AutoCanBusType.eCBT_TOYOTA_HW_13_VELLFIRE:
			case AutoCanBusType.eCBT_TOYOTA_HW_19_RAVA4:
			case AutoCanBusType.eCBT_HW_TOYOTA_19_COROllA:
			case AutoCanBusType.eCBT_HW_TOYOTA_23_YARIS:
			case AutoCanBusType.eCBT_HW_TOYOTA_23_Sienta:
            case AutoCanBusType.eCBT_HW_TOYOTA_22_Corolla_high:
            case AutoCanBusType.eCBT_HW_TOYOTA_22_Corolla_low:
            case AutoCanBusType.eCBT_HW_TOYOTA_02_Alphard:
			case AutoCanBusType.eCBT_HW_TOYOTA_23_YARIS_SOUTHEAST:
			case AutoCanBusType.eCBT_HW_TOYOTA_13_16RAV4:
            case AutoCanBusType.eCBT_HW_TOYOTA_21_Sienna:
            case AutoCanBusType.eCBT_HW_TOYOTA_13_HARRIER:
            case AutoCanBusType.eCBT_HW_TOYOTA_16_Sienna_L:
            case AutoCanBusType.eCBT_HW_TOYOTA_21_Tacoma:
            case AutoCanBusType.eCBT_HW_TOYOTA_22_Camry:
            case AutoCanBusType.CBT_HW_TOYOTA_18_Prius:
            case AutoCanBusType.CBT_HW_TOYOTA_16_Prius_V:
            case AutoCanBusType.CBT_HW_TOYOTA_21_Rav4:
            case AutoCanBusType.CBT_HW_TOYOTA_21_Present_Sienna:
            case AutoCanBusType.CBT_HW_TOYOTA_13_RAV4:
            case AutoCanBusType.CBT_HW_TOYOTA_2015_Highlander:
            case AutoCanBusType.CBT_HW_TOYOTA_2013_YARiS:
            case AutoCanBusType.CBT_HW_TOYOTA_2013_Prius:
            case AutoCanBusType.CBT_HW_TOYOTA_2013_2016_RAV4:
            case AutoCanBusType.CBT_HW_TOYOTA_10_11_Camry:
            case AutoCanBusType.CBT_HW_TOYOTA_13_Levin:
            case AutoCanBusType.CBT_HW_TOYOTA_18_Levin:
            case AutoCanBusType.CBT_HW_TOYOTA_18C_HR:
            case AutoCanBusType.CBT_HW_TOYOTA_07_15_LandCruiser:
            case AutoCanBusType.CBT_HW_TOYOTA_19_Corolla:
            case AutoCanBusType.CBT_HW_TOYOTA_15_17_Avalon:
            case AutoCanBusType.CBT_HW_TOYOTA_19_Present_Avalon:
            case AutoCanBusType.CBT_HW_TOYOTA_16_Present_C_HR:
            case AutoCanBusType.CBT_HW_TOYOTA_18_Present_IZOA:
            case AutoCanBusType.CBT_HW_TOYOTA_12_Present_Camry:
            case AutoCanBusType.CBT_HW_TOYOTA_13_20_Yaris:
            case AutoCanBusType.CBT_HW_TOYOTA_20_Present_Yaris:
            case AutoCanBusType.CBT_HW_TOYOTA_13_Present_RAV4:
            case AutoCanBusType.CBT_HW_TOYOTA_09_13_Reiz:
            case AutoCanBusType.CBT_HW_TOYOTA_13_Present_Reiz:
            case AutoCanBusType.CBT_HW_TOYOTA_10_20_Prius:
            case AutoCanBusType.CBT_HW_TOYOTA_14_17_Prado:
            case AutoCanBusType.CBT_HW_TOYOTA_10_14_Sienna:
            case AutoCanBusType.CBT_HW_TOYOTA_11_17_Sienna:
            case AutoCanBusType.CBT_HW_TOYOTA_18_20_Sienna:
            case AutoCanBusType.CBT_HW_TOYOTA_21_Present_Sienna_NorthAmerica:
            case AutoCanBusType.CBT_HW_TOYOTA_10_12_Sequoia:
            case AutoCanBusType.CBT_HW_TOYOTA_14_17_Tundra:
            case AutoCanBusType.CBT_HW_TOYOTA_18_Present_Tundra:
            case AutoCanBusType.CBT_HW_TOYOTA_16_Present_Hilux:
            case AutoCanBusType.CBT_HW_TOYOTA_16_Present_LandCruiser:
            case AutoCanBusType.CBT_HW_TOYOTA_19_Present_ProACECity:
            case AutoCanBusType.CBT_HW_TOYOTA_07_Present_Previa:
            case AutoCanBusType.CBT_HW_TOYOTA_21_Present_HIACE:
            case AutoCanBusType.CBT_HW_TOYOTA_20_Present_Willander:
            case AutoCanBusType.CBT_HW_TOYOTA_19_Present_Levin:
            case AutoCanBusType.CBT_HW_TOYOTA_Lexus_13_23Tacoma:
            case AutoCanBusType.CBT_HW_TOYOTA_Lexus_18ES200:
            case AutoCanBusType.eCBT_TOYOTA_HW_06_11Camry:
            case AutoCanBusType.eCBT_TOYOTA_HW_10_13Reiz_Auto:
            case AutoCanBusType.eCBT_TOYOTA_HW_10_13Reiz_Menul:
            case AutoCanBusType.eCBT_TOYOTA_HW_13_19Reiz:
            case AutoCanBusType.eCBT_TOYOTA_HW_16_21LandCruiser_Auto:
            case AutoCanBusType.eCBT_TOYOTA_HW_16_21LandCruiser_Menul:
            case AutoCanBusType.eCBT_TOYOTA_HW_22_Present_Venza:
            case AutoCanBusType.eCBT_TOYOTA_HW_22_Present_Highlander:
            case AutoCanBusType.eCBT_TOYOTA_HW_Lexus_LS430_L:
				mBaseDecorder = new com.hcn.autocan.hiworld.Toyota.ToyotaDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_TOYOTA_CROWN:
			case AutoCanBusType.eCBT_LEXUS_HW_04LS_H:
			case AutoCanBusType.eCBT_LEXUS_HW_06IS_H:
			case AutoCanBusType.eCBT_LEXUS_HW_06IS_L:
			case AutoCanBusType.eCBT_LEXUS_HW_06LS_H:
			case AutoCanBusType.eCBT_LEXUS_HW_06LS_L:
			case AutoCanBusType.eCBT_LEXUS_HW_06GS_H:
			case AutoCanBusType.eCBT_LEXUS_HW_06GS_L:
			case AutoCanBusType.eCBT_LEXUS_HW_02LC100:
            case AutoCanBusType.CBT_HW_TOYOTA_Lexus_NX_High:
            case AutoCanBusType.CBT_HW_TOYOTA_Lexus_NX_Low:
            case AutoCanBusType.eCBT_TOYOTA_HW_Lexus_LS430_H:
            case AutoCanBusType.CBT_HW_TOYOTA_Lexus_NX200:
				mBaseDecorder = new CrownDecorder(this);
				break;
			case AutoCanBusType.eCBT_TOYOTA_HW_13CROWN_HI:
			case AutoCanBusType.eCBT_LEXUS_HW_RX300:
			case AutoCanBusType.eCBT_LEXUS_HW_RX350:
			case AutoCanBusType.eCBT_LEXUS_HW_10_PRADO:
			case AutoCanBusType.eCBT_LEXUS_HW_LX470:
				mBaseDecorder = new HW_Decoder13CrownHigh(this);
				break;
			case AutoCanBusType.eCBT_HW_GM:
			case AutoCanBusType.eCBT_HW_GM_ANGK:
			case AutoCanBusType.eCBT_HW_GM_17GL8:
			case AutoCanBusType.eCBT_HW_GM_14GL8:
			case AutoCanBusType.eCBT_HW_GM_OHTERS:
			case AutoCanBusType.eCBT_HW_GM_20GL6:
			case AutoCanBusType.eCBT_HW_GM_20GL8:
			case AutoCanBusType.eCBT_HW_GM_JUNY_GL8:
			case AutoCanBusType.eCBT_HW_GM_MRB:
			case AutoCanBusType.eCBT_HW_GM_19YingLang:
			case AutoCanBusType.eCBT_HW_GM_12_Copac:
            case AutoCanBusType.eCBT_HW_OPEL_10_MerivaB:
            case AutoCanBusType.eCBT_HW_GMC_07_20_Yukon:
            case AutoCanBusType.eCBT_HW_GMC_14_20_Yukon_High:
            case AutoCanBusType.eCBT_HW_GM_14_18_chuangjie:
            case AutoCanBusType.eCBT_HW_GM_22_present_EQUINOX:
            case AutoCanBusType.eCBT_HW_GM_22_present_EQUINOX_High:
            case AutoCanBusType.eCBT_HW_GM_14_23_Cruze:
            case AutoCanBusType.eCBT_HW_GM_13_17_Lacrosse:
            case AutoCanBusType.eCBT_HW_GM_PORT_14REGAL:
            case AutoCanBusType.ECBT_HW_GM_PORT_09LACROSSE:
            case AutoCanBusType.eCBT_HW_GM_PORT_16CRUZE_AT:
            case AutoCanBusType.eCBT_HW_GM_PORT_16CRUZE_MT:
            case AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_SRX:
            case AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_ATS:
            case AutoCanBusType.ECBT_HW_GM_PORT_CADILLAC_XTS:
            case AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_AT:
            case AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_ULTIMATE:
            case AutoCanBusType.ECBT_HW_GM_PORT_MALIBU_MT:
            case AutoCanBusType.eCBT_HW_GM_PORT_MALIBU_SINGLEZONE:
            case AutoCanBusType.eCBT_HW_GM_14_18_Colorado:
            case AutoCanBusType.eCBT_HW_GM_10_17_Terrain_Auto:
            case AutoCanBusType.eCBT_HW_GM_10_15_Camaro_Manul:
				mBaseDecorder = new HiWorld_DecorderGM(this);
				mPacketManager.NEED_ACK = false;
				break;
			case AutoCanBusType.eCBT_HW_MAZDA3:
			case AutoCanBusType.eCBT_HW_MAZDA3_AXELA:
			case AutoCanBusType.eCBT_HW_MAZDA5:
			case AutoCanBusType.eCBT_HW_MAZDA7:
			case AutoCanBusType.eCBT_HW_MAZDA8:
			case AutoCanBusType.eCBT_HW_MAZDA_ATENZA:
			case AutoCanBusType.eCBT_HW_MAZDA_ATENZA_H:
			case AutoCanBusType.eCBT_HW_MAZDA_CX4:
			case AutoCanBusType.eCBT_HW_MAZDA_CX5:
			case AutoCanBusType.eCBT_HW_MAZDA_CX7:
			case AutoCanBusType.eCBT_HW_MAZDA_CX7_HIGH:
			case AutoCanBusType.eCBT_HW_MAZDA6_ATENZA:
			case AutoCanBusType.eCBT_HW_MAZDA_20AXELA:
			case AutoCanBusType.eCBT_HW_2020_MAZDA2:
			case AutoCanBusType.eCBT_HW_OLD_MAZDA6:
				mBaseDecorder = new MazdaDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_TOYOTA_08CAMRY:
				mBaseDecorder = new Davos_ToyotaDataDecorder(this);
				break;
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
			case AutoCanBusType.eCBT_HW_FORD_15Kuga_CD:
			case AutoCanBusType.eCBT_HW_FORD_11_14edge:
			case AutoCanBusType.eCBT_HW_FORD_11_14edge_CD:
			case AutoCanBusType.eCBT_HW_FORD_19CONTINENTAI:
			case AutoCanBusType.eCBT_HW_FORD_18F150_Manual:
			case AutoCanBusType.eCBT_HW_FORD_18F150_CD_Manaual:
			case AutoCanBusType.eCBT_HW_FORD_18F150_Auto:
			case AutoCanBusType.eCBT_HW_FORD_18F150_CD_Auto:
			case AutoCanBusType.eCBT_HW_FORD_23Shaker:
			case AutoCanBusType.eCBT_HW_FORD_16Corsair:
			case AutoCanBusType.eCBT_HW_FORD_16Corsair_CD:
			case AutoCanBusType.eCBT_HW_FORD_16_EXPLORER_P:
			case AutoCanBusType.eCBT_HW_FORD_21_TOURNEO:
			case AutoCanBusType.eCBT_HW_FORD_22_TRANSIT:
			case AutoCanBusType.eCBT_HW_FORD_F250_Manual:
			case AutoCanBusType.eCBT_HW_FORD_F250_Manual_CD:
			case AutoCanBusType.eCBT_HW_FORD_F250_AUTO:
			case AutoCanBusType.eCBT_HW_FORD_F250_AUTO_CD:
			case AutoCanBusType.eCBT_HW_FORD_18F150_L:
			case AutoCanBusType.eCBT_HW_FORD_18F150_M:
			case AutoCanBusType.eCBT_HW_FORD_18F150_H:
			case AutoCanBusType.eCBT_HW_FORD_18F250_L:
			case AutoCanBusType.eCBT_HW_FORD_18F250_M:
			case AutoCanBusType.eCBT_HW_FORD_18F250_H:
			case AutoCanBusType.eCBT_HW_FORD_18F350_L:
			case AutoCanBusType.eCBT_HW_FORD_18F350_M:
			case AutoCanBusType.eCBT_HW_FORD_18F350_H:
			case AutoCanBusType.eCBT_HW_FORD_18MusTang_L:
			case AutoCanBusType.eCBT_HW_FORD_18MusTang_M:
			case AutoCanBusType.eCBT_HW_FORD_18MusTang_H:
            case AutoCanBusType.eCBT_HW_FORD_JMC_FUSHUN:
            case AutoCanBusType.eCBT_HW_FORD_F500:
            case AutoCanBusType.eCBT_HW_FORD_14_21KA:
            case AutoCanBusType.eCBT_HW_FORD_15_Present_SMAX:
            case AutoCanBusType.eCBT_HW_FORD_18_Present_TAURUS:
            case AutoCanBusType.eCBT_HW_FORD_20_Present_Escape:
            case AutoCanBusType.eCBT_HW_FORD_12_18Focus_Europe:
            case AutoCanBusType.eCBT_HW_FORD_15_20TOURNEO:
            case AutoCanBusType.eCBT_HW_FORD_12_15_Ranger:
            case AutoCanBusType.eCBT_HW_FORD_16_19_Ranger:
            case AutoCanBusType.eCBT_HW_FORD_18_Present_Raptor:
            case AutoCanBusType.eCBT_HW_FORD_12RANGER:
            case AutoCanBusType.eCBT_HW_FORD_06_10Explorer_L:
            case AutoCanBusType.eCBT_HW_FORD_06_10Explorer_M:
            case AutoCanBusType.eCBT_HW_FORD_06_10Explorer_H:
            case AutoCanBusType.eCBT_HW_FORD_08_12Escape_L:
            case AutoCanBusType.eCBT_HW_FORD_08_12Escape_M:
            case AutoCanBusType.eCBT_HW_FORD_08_12Escape_H:
            case AutoCanBusType.eCBT_HW_FORD_06_09Fusion_L:
            case AutoCanBusType.eCBT_HW_FORD_06_09Fusion_M:
            case AutoCanBusType.eCBT_HW_FORD_06_09Fusion_H:
            case AutoCanBusType.eCBT_HW_FORD_06_10Edge_L:
            case AutoCanBusType.eCBT_HW_FORD_06_10Edge_M:
            case AutoCanBusType.eCBT_HW_FORD_06_10Edge_H:
            case AutoCanBusType.eCBT_HW_FORD_15_19Edge_DWS_Panel:
            case AutoCanBusType.eCBT_HW_FORD_04_12F150_L:
            case AutoCanBusType.eCBT_HW_FORD_04_12F150_M:
            case AutoCanBusType.eCBT_HW_FORD_04_12F150_H:
            case AutoCanBusType.eCBT_HW_FORD_04_12F250_L:
            case AutoCanBusType.eCBT_HW_FORD_04_12F250_M:
            case AutoCanBusType.eCBT_HW_FORD_04_12F250_H:
            case AutoCanBusType.eCBT_HW_FORD_05_09Mustang_L:
            case AutoCanBusType.eCBT_HW_FORD_05_09Mustang_M:
            case AutoCanBusType.eCBT_HW_FORD_05_09Mustang_H:
            case AutoCanBusType.eCBT_HW_FORD_03_14Expedition_L:
            case AutoCanBusType.eCBT_HW_FORD_03_14Expedition_M:
            case AutoCanBusType.eCBT_HW_FORD_03_14Expedition_H:
				LogUtil.setLevelVERBOSE();
				LogUtil.closeLog();  //发版时关闭log 打印
				mBaseDecorder = new HWDecoder_Ford(this);
				break;
			case AutoCanBusType.eCBT_HW_FORD_MDO:
			case AutoCanBusType.eCBT_HW_MONDEO_MANUAL:
			case AutoCanBusType.eCBT_HW_MONDEO_21:
				mBaseDecorder = new HWMondeo_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_FORD_ZS:
			case AutoCanBusType.eCBT_HW_FORD_ZS_ORIGINAL:
            case AutoCanBusType.eCBT_HW_FORD_10_FOX:
            case AutoCanBusType.eCBT_HW_FORD_05_11Focus:
				mBaseDecorder = new HWZhiSheng_Decoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_PEUGEOT_C4L:
			case AutoCanBusType.eCBT_HW_PEUGEOT_SJ:
			case AutoCanBusType.eCBT_HW_PEUGEOT_C4:
			case AutoCanBusType.eCBT_HW_PEUGEOT_C5:
			case AutoCanBusType.eCBT_HW_PEUGEOT_2013C5:
			case AutoCanBusType.eCBT_HW_PEUGEOT_307:
			case AutoCanBusType.eCBT_HW_PEUGEOT_308:
			case AutoCanBusType.eCBT_HW_PEUGEOT_408:
			case AutoCanBusType.eCBT_HW_PEUGEOT_508_H:
			case AutoCanBusType.eCBT_HW_PEUGEOT_508_L:
			case AutoCanBusType.eCBT_HW_PEUGEOT_3008_DISMANTLE:
			case AutoCanBusType.eCBT_HW_PEUGEOT_DS5_H:
			case AutoCanBusType.eCBT_HW_PEUGEOT_DS5_L:
			case AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_H:
			case AutoCanBusType.eCBT_HW_PEUGEOT_DS5LS_L:
			case AutoCanBusType.eCBT_HW_PEUGEOT_2008:
			case AutoCanBusType.eCBT_HW_PEUGEOT_DS4_H:
			case AutoCanBusType.eCBT_HW_PEUGEOT_DS4_L:
			case AutoCanBusType.eCBT_HW_PEUGEOT_2014_408:
			case AutoCanBusType.eCBT_HW_PEUGEOT_3008_REMAIN:
			case AutoCanBusType.eCBT_HW_PEUGEOT_301:
			case AutoCanBusType.eCBT_HW_PEUGEOT_C3XR:
			case AutoCanBusType.eCBT_HW_PEUGEOT_174008:
			case AutoCanBusType.eCBT_HW_PEUGEOT_15508:
			case AutoCanBusType.eCBT_HW_20C5:
			case AutoCanBusType.eCBT_HW_PEUGEOT_16407:
			case AutoCanBusType.eCBT_HW_PEUGEOT_23Combo:
			case AutoCanBusType.eCBT_HW_PEUGEOT_23Aircross:
			case AutoCanBusType.eCBT_HW_PEUGEOT_09C4:
			case AutoCanBusType.eCBT_HW_PEUGEOT_22_3008:
			case AutoCanBusType.eCBT_HW_PEUGEOT_09Partner:
			case AutoCanBusType.eCBT_HW_PEUGEOT_17Belingo:
			case AutoCanBusType.eCBT_HW_PEUGEOT_09Partner_P:
			case AutoCanBusType.eCBT_HW_PEUGEOT_11_308CC:
			case AutoCanBusType.eCBT_HW_PEUGEOT_19_RIFTER_H:
			case AutoCanBusType.eCBT_HW_PEUGEOT_19_RIFTER_L:
			case AutoCanBusType.eCBT_HW_PEUGEOT_DS6:
			case AutoCanBusType.eCBT_HW_PEUGEOT_19_301:
			case AutoCanBusType.eCBT_HW_PEUGEOT_206:
            case AutoCanBusType.eCBT_HW_PEUGEOT_208:
            case AutoCanBusType.eCBT_HW_PEUGEOT_16_Traveller:
            case AutoCanBusType.eCBT_HW_PEUGEOT_18Tepee:
            case AutoCanBusType.eCBT_HW_PEUGEOT_21_5008_HeighLevel:
            case AutoCanBusType.eCBT_HW_PEUGEOT_19Berlingo:
            case AutoCanBusType.eCBT_HW_PEUGEOT_12C3:
            case AutoCanBusType.eCBT_HW_PEUGEOT_00Jumpy:
            case AutoCanBusType.eCBT_HW_PEUGEOT_07Jumpy:
            case AutoCanBusType.eCBT_HW_PEUGEOT_16Jumpy:
            case AutoCanBusType.eCBT_HW_PEUGEOT_16ST:
            case AutoCanBusType.eCBT_HW_PEUGEOT_06Xsara:
            case AutoCanBusType.eCBT_HW_PEUGEOT_11RCZ:
				mBaseDecorder = new HW_PeugeotDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_PERODUA_ALZE:
				mBaseDecorder = new HW_Decoder_Perodua(this);
				break;
			case AutoCanBusType.eCBT_HW_SUZUKI_22SCROOS_L:
			case AutoCanBusType.eCBT_HW_SUZUKI_22SCROOS_M:
			case AutoCanBusType.eCBT_HW_SUZUKI_22SCROOS_H:
			case AutoCanBusType.eCBT_HW_SUZUKI_23BALENO:
			case AutoCanBusType.eCBT_HW_SUZUKI_23FRONT:
				mBaseDecorder = new HW_SuzukiDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_SRUBA_23FORESTER:
				mBaseDecorder = new HW_SubaruDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_TRUMPCHI_GA3:
				mBaseDecorder = new Decoder_trumpchi_GA3(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_TRUMPCHI_GA4:
			case AutoCanBusType.eCBT_HW_TRUMPCHI_GA6:
			case AutoCanBusType.eCBT_HW_TRUMPCHI_GS3:
			case AutoCanBusType.eCBT_HW_TRUMPCHI_GS4:
			case AutoCanBusType.eCBT_HW_TRUMPCHI_GS5:
			case AutoCanBusType.eCBT_HW_TRUMPCHI_GS5_360:
			case AutoCanBusType.eCBT_HW_TRUMPCHI_GE3:
			case AutoCanBusType.eCBT_HW_TRUMPCHI_20GS4:
			case AutoCanBusType.eCBT_HW_TRUMPCHI_AION:
			case AutoCanBusType.eCBT_HW_TRUMPCHI_17GS8:
				mBaseDecorder = new Decoder_trumpchi(this);
				break;
			case AutoCanBusType.eCBT_HW_HAVAL_H2:
			case AutoCanBusType.eCBT_HW_HAVAL_H2_H:
			case AutoCanBusType.eCBT_HW_HAVAL_H2_360:
			case AutoCanBusType.eCBT_HW_HAVAL_18H2:
			case AutoCanBusType.eCBT_HW_HAVAL_18H2_H:
			case AutoCanBusType.eCBT_HW_HAVAL_18H2_360:
				mBaseDecorder = new Decoder_HW_H2(this);
				break;
			case AutoCanBusType.eCBT_HW_HAVAL_H9_P:
			case AutoCanBusType.eCBT_HW_HAVAL_H9_360_P:
			case AutoCanBusType.eCBT_HW_HAVAL_H8:
				mBaseDecorder = new Decoder_HW_H9_P(this);
				break;
			case AutoCanBusType.eCBT_HW_HAVAL_H1:
				mBaseDecorder = new Decoder_HW_H1(this);
				break;
			case AutoCanBusType.eCBT_HW_HAVAL_H6_16:
			case AutoCanBusType.eCBT_HW_HAVAL_18_M6:
			case AutoCanBusType.eCBT_HW_HAVAL_H6_18_SPORT:
			case AutoCanBusType.eCBT_HW_HAVAL_H6_17:
			case AutoCanBusType.eCBT_HW_HAVAL_H6_KEEP:
			case AutoCanBusType.eCBT_HW_HAVAL_CCP002_20H6:
			case AutoCanBusType.eCBT_HW_HAVAL_19_CP:
			case AutoCanBusType.eCBT_HW_HAVAL_FENGJUN7:
			case AutoCanBusType.eCBT_HW_19_F7:
			case AutoCanBusType.eCBT_HW_GREAT_WALL_CANNON:
			case AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2:
			case AutoCanBusType.eCBT_HW_HAVAL_CCP002_15_16H6_Coupe:
			case AutoCanBusType.eCBT_HW_HAVAL_CCP002_17_18H6_Coupe:
			case AutoCanBusType.eCBT_HW_HAVAL_CCP002_H2S:
			case AutoCanBusType.eCBT_HW_HAVAL_CCP002_H4:
			case AutoCanBusType.eCBT_HW_19_F7_NO_SEAT:
			case AutoCanBusType.eCBT_HW_GREAT_WALL_KingKongCannon:
			case AutoCanBusType.eCBT_HW_HAVAL_21JOLION:
			case AutoCanBusType.eCBT_HW_HAVAL_19F7X:
            case AutoCanBusType.eCBT_HW_HAVAL_23_24Great_Wall_Cannon:
            case AutoCanBusType.eCBT_HW_HAVAL_21JOLION_VideoBox_Keep:
            case AutoCanBusType.eCBT_HW_HAVAL_21_24M6Plus:
				mBaseDecorder = new Decoder_HW_ALL(this);
				break;
			case AutoCanBusType.eCBT_HW_HAVAL_H6_C_16:
			case AutoCanBusType.eCBT_HW_HAVAL_H6_C_16_RV:
			case AutoCanBusType.eCBT_HW_HAVAL_H6_C_18:
			case AutoCanBusType.eCBT_HW_HAVAL_H6_C_18_360:
            case AutoCanBusType.eCBT_HW_HAVAL_16_18H6_Coupe:
				mBaseDecorder = new Decoder_Coupe(this);
				break;
			case AutoCanBusType.eCBT_HW_CHANG_AN_CS75_14:
			case AutoCanBusType.eCBT_HW_CHANG_AN_CS75_17:
			case AutoCanBusType.eCBT_HW_CHANG_AN_YDDT:
			case AutoCanBusType.eCBT_HW_CHANG_AN_OS:
				mBaseDecorder = new HW_Decoder_ChangAn(this);
				break;
			case AutoCanBusType.eCBT_RAISE_HAVAL_M6:
			case AutoCanBusType.eCBT_RAISE_HAVAL_HDH6:
			case AutoCanBusType.eCBT_RAISE_HAVAL_H6_RVIDEO:
			case AutoCanBusType.eCBT_RAISE_HAVAL_HDH6_H:
			case AutoCanBusType.eCBT_RAISE_HAVAL_18H6:
			case AutoCanBusType.eCBT_RAISE_HAVAL_H9:
			case AutoCanBusType.eCBT_RAISE_HAVAL_H6_COUPLE_ALL:
			case AutoCanBusType.eCBT_RAISE_HAVAL_H2:
			case AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_L:
			case AutoCanBusType.eCBT_RAISE_HAVAL_H2_B_H:
			case AutoCanBusType.eCBT_RAISE_HAVAL_H2_R:
			case AutoCanBusType.eCBT_RAISE_HAVAL_H2S:
			case AutoCanBusType.eCBT_RAISE_HAVAL_17C_R:
			case AutoCanBusType.eCBT_RAISE_HAVAL_17C_B:
			case AutoCanBusType.eCBT_RAISE_HAVAL_19H6C:
			case AutoCanBusType.eCBT_RAISE_HAVAL_19H7:
			case AutoCanBusType.eCBT_RAISE_CHANGCHEN_19:
			case AutoCanBusType.eCBT_RAISE_CHANGCHEN_HAVAL_20H4_P:
			case AutoCanBusType.eCBT_RAISE_CHANGCHENG_FENGJUN5:
			case AutoCanBusType.eCBT_RAISE_HAVAL_20H4:
			case AutoCanBusType.eCBT_RAISE_HAVAL_20F7:
			case AutoCanBusType.eCBT_RAISE_HAVAL_20H9:
			case AutoCanBusType.eCBT_RAISE_HAVAL_16H9_LO:
			case AutoCanBusType.eCBT_RAISE_CHANGCHENG_KingKongCannon:
			case AutoCanBusType.eCBT_RAISE_CHANGCHENG_05_09H3:
			case AutoCanBusType.eCBT_RAISE_HAVAL_18_H7_BLUE:
			case AutoCanBusType.eCBT_RAISE_CHANGCHEN_LOW:
			case AutoCanBusType.eCBT_RAISE_HAVAL_15_17_H8:
			case AutoCanBusType.eCBT_RAISE_HAVAL_17_H7L:
				mBaseDecorder = new Decoder_Raise_M6(this);
				break;
			case AutoCanBusType.eCBT_RAISE_HM_YOUNG:
			case AutoCanBusType.eCBT_RAISE_HM_YOUNG_H:
			case AutoCanBusType.eCBT_RAISE_HM_FML_S7:
				mBaseDecorder = new HaiMa_Decoder_Young_R(this);
				break;
			case AutoCanBusType.eCBT_HW_CHANG_AN_V7_L:
			case AutoCanBusType.eCBT_HW_CHANG_AN_V7_H:
			case AutoCanBusType.eCBT_HW_CHANG_AN_YDDT_13:
				mBaseDecorder = new HW_Decoder_ChangAnV7(this);
				break;
			case AutoCanBusType.eCBT_luzheng_PSA_407:
				mBaseDecorder = new Luzheng_Psa_Decoder(this);
				break;
			case AutoCanBusType.eCBT_luzheng_SEG:
            case AutoCanBusType.eCBT_LZ_GM_09_14Enclave:
            case AutoCanBusType.eCBT_LZ_GM_09_14Enclave_P:
				mBaseDecorder = new LuZheng_Cadillac_Decoder(this);
				break;
			case AutoCanBusType.eCBT_luzheng_MASERATI_04_12QUA:
				mBaseDecorder = new LZ_Maserati_Decoder(this);
				break;
			case AutoCanBusType.eCBT_luzheng_MASERATI_300C:
			case AutoCanBusType.eCBT_luzheng_MASERATI_LEVANTE:
				mBaseDecorder = new LZ_Maserati_300CDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_JAC:
			case AutoCanBusType.eCBT_HW_JAC_IEV6E:
			case AutoCanBusType.eCBT_HW_JAC_T8:
            case AutoCanBusType.eCBT_HW_JAC_14_17S3:
            case AutoCanBusType.eCBT_HW_JAC_13_17S5_Auto:
            case AutoCanBusType.eCBT_HW_JAC_20JIAYUE_X7:
            case AutoCanBusType.eCBT_HW_JAC_17S7:
            case AutoCanBusType.eCBT_HW_JAC_13_17S5_Manual:
				mBaseDecorder = new HW_Decoder_JAC(this);
				break;
			case AutoCanBusType.eCBT_HW_T90:
			case AutoCanBusType.eCBT_HW_D60:
			case AutoCanBusType.eCBT_HW_D50EV:
				mBaseDecorder = new HW_Decoder_T90(this);
				break;
			case AutoCanBusType.eCBT_HW_T70:
				mBaseDecorder = new HW_Decoder_T70(this);
				break;
			case AutoCanBusType.eCBT_HW_M50V:
				mBaseDecorder = new HW_Decocer_M50V(this);
				break;
			case AutoCanBusType.eCBT_RAISE_DF_AX7_18_360:
			case AutoCanBusType.eCBT_RAISE_DF_AX7_18:
			case AutoCanBusType.eCBT_RAISE_DF_19AX3:
			case AutoCanBusType.eCBT_RAISE_DF_AX7:
			case AutoCanBusType.eCBT_RAISE_DF_AX5:
			case AutoCanBusType.eCBT_RAISE_DF_A60:
			case AutoCanBusType.eCBT_RAISE_DF_AX7_19_360:
			case AutoCanBusType.eCBT_RAISE_DF_AX7_20:
			case AutoCanBusType.eCBT_RAISE_DF_20_YX:
			case AutoCanBusType.eCBT_RAISE_21_XiaoKang:
			case AutoCanBusType.eCBT_RAISE_DF_X37:
			case AutoCanBusType.eCBT_RAISE_DF_D27:
			case AutoCanBusType.eCBT_RAISE_DF_21_YX:
			case AutoCanBusType.eCBT_RAISE_DF_19_20_EX1:
			case AutoCanBusType.eCBT_RAISE_DF_15_AX7_mid:
			case AutoCanBusType.eCBT_RAISE_DF_19_AX7_Manual:
				mBaseDecorder = new Decoder_Raise_AX7(this);
				break;
			case AutoCanBusType.eCBT_RAISE_BAIC:
			case AutoCanBusType.eCBT_RAISE_BAIC_BJ20:
			case AutoCanBusType.eCBT_RAISE_BAIC_21_BJ40_T:
			case AutoCanBusType.eCBT_RAISE_BAIC_21_BJ40_D:
			case AutoCanBusType.eCBT_RAISE_BAIC_20_BJ40_T_H:
            case AutoCanBusType.eCBT_RAISE_BAIC_23_BJ40:
			case AutoCanBusType.eCBT_RAISE_BAIC_M50F:
			case AutoCanBusType.eCBT_RAISE_BAIC_D60:
			case AutoCanBusType.eCBT_RAISE_BAIC_HS_S7:
            case AutoCanBusType.eCBT_RAISE_BAIC_16_18_BJ20_LOW:
				mBaseDecorder = new BAIC_Decoder_R(this);
				break;
			case AutoCanBusType.eCBT_RAISE_BAIC_M30:
				mBaseDecorder = new BAIC_Decoder_M30_R(this);
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_CRIDER:
			case AutoCanBusType.eCBT_RAISE_HONDA_10ACCORD:
			case AutoCanBusType.eCBT_RAISE_HONDA_16CIVI:
			case AutoCanBusType.eCBT_RAISE_HONDA_14CIVI_NO_AIR_P:
			case AutoCanBusType.eCBT_RAISE_HONDA_17CRV:
			case AutoCanBusType.eCBT_RAISE_HONDA_9ACCORD:
			case AutoCanBusType.eCBT_RAISE_HONDA_15FF_16LP:
			case AutoCanBusType.eCBT_RAISE_HONDA_20HY:
			case AutoCanBusType.eCBT_RAISE_HONDA_EVERUS:
			case AutoCanBusType.eCBT_RAISE_HONDA_Odyssey:
			case AutoCanBusType.eCBT_RAISE_HONDA_AVANCIER:
			case AutoCanBusType.eCBT_RAISE_HONDA_1619CIVI_L:
			case AutoCanBusType.eCBT_RAISE_HONDA_1619CIVI_H:
			case AutoCanBusType.eCBT_RAISE_HONDA_1719CRV_L:
			case AutoCanBusType.eCBT_RAISE_HONDA_1719CRV_H:
			case AutoCanBusType.eCBT_RAISE_HONDA_21FIT_L:
			case AutoCanBusType.eCBT_RAISE_HONDA_21FIT_H:
			case AutoCanBusType.eCBT_RAISE_HONDA_CIVI_OTHER:
			case AutoCanBusType.eCBT_RAISE_HONDA_21CRV:
			case AutoCanBusType.eCBT_RAISE_HONDA_22CIVI:
			case AutoCanBusType.eCBT_RAISE_HONDA_21_Breeze:
			case AutoCanBusType.eCBT_RAISE_HONDA_15_Odyssey_H:
			case AutoCanBusType.eCBT_RAISE_HONDA_22_10Accord:
			case AutoCanBusType.eCBT_RAISE_HONDA_22Crider:
			case AutoCanBusType.eCBT_RAISE_HONDA_21CRV_Hybrid:
			case AutoCanBusType.eCBT_RAISE_HONDA_22_Breeze_Hybrid:
			case AutoCanBusType.eCBT_RAISE_HONDA_22ZRV_HIGH:
			case AutoCanBusType.eCBT_RAISE_HONDA_22ZRV_LOW:
			case AutoCanBusType.eCBT_RAISE_HONDA_22XRV:
			case AutoCanBusType.eCBT_RAISE_HONDA_22CRV:
			case AutoCanBusType.eCBT_RAISE_HONDA_23EHEV:
			case AutoCanBusType.eCBT_RAISE_HONDA_10ACCORD_OVERSEAS:
			case AutoCanBusType.eCBT_RAISE_HONDA_21CRV_TOP:
            case AutoCanBusType.eCBT_RAISE_HONDA_23Accord_11:
			case AutoCanBusType.eCBT_RAISE_HONDA_23STEPWGN:
			case AutoCanBusType.eCBT_RAISE_HONDA_22STEPWGN:
			case AutoCanBusType.eCBT_RAISE_HONDA_06_11CIVI_L:
			case AutoCanBusType.eCBT_RAISE_HONDA_06_11CIVI_H:
			case AutoCanBusType.eCBT_RAISE_HONDA_08TypeR_L:
			case AutoCanBusType.eCBT_RAISE_HONDA_08TypeR_H:
			case AutoCanBusType.eCBT_RAISE_HONDA_03_07ACCORD_L:
			case AutoCanBusType.eCBT_RAISE_HONDA_03_07ACCORD_H:
			case AutoCanBusType.eCBT_RAISE_HONDA_12_15CRV_H:
            case AutoCanBusType.eCBT_RAISE_HONDA_2022_Odyssey:
            case AutoCanBusType.eCBT_RAISE_HONDA_2024_Odyssey:
            case AutoCanBusType.eCBT_RAISE_HONDA_2022_Elysion:
            case AutoCanBusType.eCBT_RAISE_HONDA_2016_2018_Pilot_NorthAmerican:
            case AutoCanBusType.eCBT_RAISE_HONDA_2017_2020_URV:
            case AutoCanBusType.eCBT_RAISE_HONDA_2022_2025_Odyssey:
            case AutoCanBusType.eCBT_RAISE_HONDA_2017_2025_CRV:
            case AutoCanBusType.eCBT_RAISE_HONDA_CRV6_TW_L:
            case AutoCanBusType.eCBT_RAISE_HONDA_23Fit_TW:
            case AutoCanBusType.eCBT_RAISE_HONDA_19_24Freed:
            case AutoCanBusType.eCBT_RAISE_HONDA_21_22Fit:
            case AutoCanBusType.eCBT_RAISE_HONDA_13_15TypeR_US:
				mBaseDecorder = new Decoder_Raise_Honda(this);
				break;
			case AutoCanBusType.eCBT_KIA_HYUNDAI_IX35:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_IX45:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_STN8:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_STN9:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_MT:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_TS:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_LD:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_16K5:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_16KX5:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_SLT:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_17STN9:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_15IX45GP:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_17KX7:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_18STN9ZP:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_18STN9DP:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_18OXN:
			case AutoCanBusType.eCBT_KIA_HYUNDAI_18ZP:
			case AutoCanBusType.eCBT_HW_KIA_07_SantaFe:
			case AutoCanBusType.eCBT_HW_KIA_12_Sorento:
			case AutoCanBusType.eCBT_HW_KIA_SANTAFE_OVERSEA:
			case AutoCanBusType.eCBT_HW_KIA_07_VERACRUZ:
			case AutoCanBusType.eCBT_HW_KIA_22NIRO:
			case AutoCanBusType.eCBT_HW_KIA_18Sonata_H:
			case AutoCanBusType.eCBT_HW_KIA_19Santafe:
			case AutoCanBusType.eCBT_HW_KIA_KX5_OVERSEA:
			case AutoCanBusType.eCBT_HW_KIA_H1_STAREX:
			case AutoCanBusType.eCBT_HW_KIA_18OPTIMA:
			case AutoCanBusType.eCBT_HW_KIA_22STARIA:
			case AutoCanBusType.eCBT_HW_KIA_15SONATA_MID:
			case AutoCanBusType.eCBT_HW_KIA_15SONATA_HIGH:
            case AutoCanBusType.eCBT_HW_KIA_11_13_Veloster:
            case AutoCanBusType.eCBT_HW_KIA_15_20_Carnival:
            case AutoCanBusType.eCBT_HW_KIA_21_22_Elantra:
            case AutoCanBusType.eCBT_HW_KIA_20NIRO:
            case AutoCanBusType.eCBT_HW_KIA_12_15K9:
            case AutoCanBusType.eCBT_HW_KIA_18_21Lafesta:
            case AutoCanBusType.eCBT_HW_KIA_17_SONATA9:
            case AutoCanBusType.eCBT_HW_SSANGYONG_11_13Korando:
				mBaseDecorder = new Hyundai_Kia_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_LANDWIND:
				mBaseDecorder = new LandWind_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_BASE_JAC:
			case AutoCanBusType.eCBT_RAISE_BASE_JAC_MINI:
			case AutoCanBusType.eCBT_RAISE_BASE_JAC_IEV6E:
			case AutoCanBusType.eCBT_RAISE_BASE_JAC_HIGH_S2:
			case AutoCanBusType.eCBT_RAISE_JAC_R05:
			case AutoCanBusType.eCBT_RAISE_JAC_IEV7S:
			case AutoCanBusType.eCBT_RAISE_JAC_RUIS7:
            case AutoCanBusType.eCBT_RAISE_JAC_SiHaoX6:
				mBaseDecorder = new JAC_Decoder_R(this);
				break;
			case AutoCanBusType.eCBT_RAISE_CHANGAN_V7_NOMAL:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_V7_HIGH:
				mBaseDecorder = new ChangAnV7Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_CHANGAN_NOMAL:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_18X70A:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_18LX:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_18YDDT:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_18A600:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_A800:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_CS75:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_CS55:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_CX70:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_KeSai:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_19V7:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_19CS15:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_20X7:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_19YD:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_18_20_CS75:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_19CS35_PLUS:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_OSKS:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_18CS55:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_19YX_LOW:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_21CS15:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_22Lumin:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_22RAETONCC:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_HUNTER_H:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_23BENBEN:
			case AutoCanBusType.eCBT_RAISE_CHANGAN_15CX70:
            case AutoCanBusType.eCBT_RAISE_CHANGAN_22_BENBEN_High:
				mBaseDecorder = new ChangAnDecoder(this);
				break;
			case AutoCanBusType.eCBT_BNR_HONDA_12CRV:
				mBaseDecorder = new Decoder_BNR_12CRV(this);
				break;
			case AutoCanBusType.eCBT_RAISE_HONDA_12CRV:
				mBaseDecorder = new Decoder_RAISE_12CRV(this);
				break;
			case AutoCanBusType.eCBT_RAISE_LIFAN:
				mBaseDecorder = new LiFan_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_NORTHEAST:
			case AutoCanBusType.eCBT_RAISE_NORTHEAST_DX3:
			case AutoCanBusType.eCBT_RAISE_NORTHEAST_DX5:
				mBaseDecorder = new SouEast_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RA_BESTURN_X80:
				mBaseDecorder = new BesturnX80DataDecorder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_STANDARD);
				break;
			case AutoCanBusType.eCBT_RA_DFM_S560:
				mBaseDecorder = new DF_18_S560Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_BESTURN_18CX65:
			case AutoCanBusType.eCBT_RAISE_BESTURN_18SYR9:
			case AutoCanBusType.eCBT_RAISE_BESTURN_19B50:
			case AutoCanBusType.eCBT_RAISE_BESTURN_01:
			case AutoCanBusType.eCBT_RAISE_BESTURN_17X80:
			case AutoCanBusType.eCBT_RAISE_BESTURN_B50_PORT:
			case AutoCanBusType.eCBT_RAISE_BESTURN_16B30_LOW:
				mBaseDecorder = new Besturn18SYR9_CX65(this);
				break;
			case AutoCanBusType.eCBT_RAISE_BESTURN_14B70:
				mBaseDecorder = new Besturn_14B70Decorder(this);
				break;
			case AutoCanBusType.eCBT_RA_FIAT:
            case AutoCanBusType.eCBT_RA_FIAT_M:
            case AutoCanBusType.eCBT_RA_FIAT_L:
			case AutoCanBusType.eCBT_RAISE_FIAT_11Bravo:
            case AutoCanBusType.eCBT_RAISE_FIAT_11Bravo_M:
            case AutoCanBusType.eCBT_RAISE_FIAT_11Bravo_L:
			case AutoCanBusType.eCBT_RAISE_FIAT_FULLCompatibility_H:
			case AutoCanBusType.eCBT_RAISE_FIAT_FULLCompatibility_L:
			case AutoCanBusType.eCBT_RAISE_FIAT_FULLCompatibility_M:
			case AutoCanBusType.eCBT_RAISE_FIAT_500L:
            case AutoCanBusType.eCBT_RAISE_FIAT_500L_M:
            case AutoCanBusType.eCBT_RAISE_FIAT_500L_L:
			case AutoCanBusType.eCBT_RAISE_FIAT_EGEA:
            case AutoCanBusType.eCBT_RAISE_FIAT_EGEA_M:
            case AutoCanBusType.eCBT_RAISE_FIAT_EGEA_L:
			case AutoCanBusType.eCBT_RAISE_FIAT_DOBLO:
            case AutoCanBusType.eCBT_RAISE_FIAT_DOBLO_M:
            case AutoCanBusType.eCBT_RAISE_FIAT_DOBLO_L:
			case AutoCanBusType.eCBT_RAISE_FIAT_500x:
            case AutoCanBusType.eCBT_RAISE_FIAT_500x_M:
            case AutoCanBusType.eCBT_RAISE_FIAT_500x_L:
			case AutoCanBusType.eCBT_RAISE_FIAT_GIULIETTA:
			case AutoCanBusType.eCBT_RAISE_FIAT_TRONIC:
            case AutoCanBusType.eCBT_RAISE_FIAT_ALFA:
			case AutoCanBusType.eCBT_HW_FAIT_BRAVO:
            case AutoCanBusType.eCBT_HW_FAIT_BRAVO_M:
            case AutoCanBusType.eCBT_HW_FAIT_BRAVO_L:
			case AutoCanBusType.eCBT_HW_FAIT_ARGO:
            case AutoCanBusType.eCBT_HW_FAIT_ARGO_M:
            case AutoCanBusType.eCBT_HW_FAIT_ARGO_L:
			case AutoCanBusType.eCBT_HW_FAIT_TORO:
            case AutoCanBusType.eCBT_HW_FAIT_TORO_M:
            case AutoCanBusType.eCBT_HW_FAIT_TORO_L:
            case AutoCanBusType.eCBT_HW_FAIT_FASTBACK:
            case AutoCanBusType.eCBT_HW_FAIT_FASTBACK_M:
            case AutoCanBusType.eCBT_HW_FAIT_FASTBACK_L:
            case AutoCanBusType.eCBT_HW_FAIT_Panda:
            case AutoCanBusType.eCBT_HW_FAIT_Panda_Hybrid:
            case AutoCanBusType.eCBT_HW_FAIT_500c:
            case AutoCanBusType.eCBT_HW_FAIT_Ducato:
            case AutoCanBusType.eCBT_HW_FAIT_LANCIA:
            case AutoCanBusType.eCBT_HW_FAIT_Corma:
            case AutoCanBusType.eCBT_RAISE_FIAT_ALFA_159:
            case AutoCanBusType.eCBT_RAISE_FIAT_ALFA_MITO:
            case AutoCanBusType.eCBT_RAISE_FIAT_ALFA_Giulia:
				mBaseDecorder = new FiatDecorder(this);
				break;
			case AutoCanBusType.eCBT_VWGolf_Hiwold:
			case AutoCanBusType.eCBT_VWGolf_superb_Hiwold:
			case AutoCanBusType.eCBT_VWGolf_Tug_Hiwold:
				//MQB
				mBaseDecorder = new VW_Golf7DataDecorder_Hiwold(this);
				break;
			case AutoCanBusType.eCBT_VWGolf_TY_Hiwold:
				mPacketManager.setPacketType(PacketManager.HEAD_5AA5);
				//MQB LY
				mBaseDecorder = new VW_Golf7_LY_DataDecorder_Hiwold(this);
				break;
			case AutoCanBusType.eCBT_RAISE_SGMW_BJ530:
			case AutoCanBusType.eCBT_RAISE_SGMW_BJ730:
			case AutoCanBusType.eCBT_RAISE_SGMW_BJOTHER:
			case AutoCanBusType.eCBT_RAISE_SGMW_19BJ730:
			case AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3:
			case AutoCanBusType.eCBT_RAISE_SGMW_20BJ_RS3_Auto:
			case AutoCanBusType.eCBT_RAISE_SGMW_21STARS_Auto:
			case AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY_Auto:
			case AutoCanBusType.eCBT_RAISE_SGMW_20MINI_EV:
			case AutoCanBusType.eCBT_RAISE_SGMW_21STARS:
			case AutoCanBusType.eCBT_RAISE_SGMW_21VICTORY:
			case AutoCanBusType.eCBT_RAISE_SGMW_22JiaChen_Auto:
			case AutoCanBusType.eCBT_RAISE_SGMW_22JiaChen:
			case AutoCanBusType.eCBT_RAISE_SGMW_22XINGCHI:
			case AutoCanBusType.eCBT_RAISE_SGMW_22XINGCHI_AUTO:
				mBaseDecorder = new WuLing_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_HAIMA_M8:
				mBaseDecorder = new M8_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_HAIMA_ALL:
			case AutoCanBusType.eCBT_RAISE_HAIMA_16V70:
				mBaseDecorder = new RaiseHaiMa_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RA_HANTEN_X5:
			case AutoCanBusType.eCBT_RA_HANTEN_X7:
				mBaseDecorder = new HanTenDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_MAXUS_G10:
			case AutoCanBusType.eCBT_RAISE_MAXUS_T60:
			case AutoCanBusType.eCBT_RAISE_MAXUS_V80:
			case AutoCanBusType.eCBT_RAISE_MAXUS_G50:
			case AutoCanBusType.eCBT_RAISE_MAXUS_T70:
			case AutoCanBusType.eCBT_RAISE_MAXUS_V90:
			case AutoCanBusType.eCBT_RAISE_MAXUS_EV30:
			case AutoCanBusType.eCBT_RAISE_MAXUS_21V90:
			case AutoCanBusType.eCBT_RAISE_MAXUS_22V90:
				mBaseDecorder = new MAXUS_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_NISSAN_TEANA:
			case AutoCanBusType.eCBT_HW_NISSAN_TEANA_RIGHT:
			case AutoCanBusType.eCBT_HW_NISSAN_TEANA_PORT:
				mBaseDecorder = new TEANA_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_PROTON_22X50:
			case AutoCanBusType.eCBT_HW_PROTON_22Persona:
			case AutoCanBusType.eCBT_HW_PROTON_22X70:
            case AutoCanBusType.eCBT_HW_PROTON_24S70_H:
            case AutoCanBusType.eCBT_HW_PROTON_24S70_L:
            case AutoCanBusType.eCBT_HW_PROTON_24X90_H:
            case AutoCanBusType.eCBT_HW_PROTON_24X90_L:
				mBaseDecorder = new HW_ProtonDecoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_NISSAN_04_07_TEANA:
			case AutoCanBusType.eCBT_RAISE_NISSAN_08_12_TEANA:
				mBaseDecorder = new Nissan_Raise_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_NISSAN_2020_XY:
			case AutoCanBusType.eCBT_RAISE_NISSAN_20_TEANA:
			case AutoCanBusType.eCBT_RAISE_NISSAN_21_TEANA:
				mBaseDecorder = new RaiseNissanXYDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_ROEWE_360:
			case AutoCanBusType.eCBT_HW_ROEWE_6_16_18:
			case AutoCanBusType.eCBT_HW_ROEWE_RT_15:
			case AutoCanBusType.eCBT_HW_ROEWE_RT_17:
			case AutoCanBusType.eCBT_HW_ROEWE_RX5:
				//一个decoder 实现了两个协议。荣威550 时配置了 AA55 头
				//原则上不允许一个类实现两份协议。但之前已经耦合，已经出货暂不改动。
				mBaseDecorder = new Roewe_DataDecorder(this);
				//mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_ROEWE_ZS:
			case AutoCanBusType.eCBT_HW_DATONG_T60:
			case AutoCanBusType.eCBT_HW_DATONG_T60_EN:
				mBaseDecorder = new Roewe17ZSDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_ROEWE_550_6_11_13:
			case AutoCanBusType.eCBT_HW_ROEWE_550_6_13_15:
				mBaseDecorder = new Roewe_DataDecorder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
//			case AutoCanBusType.eCBT_HW_JEEP:
//				mBaseDecorder = new jeepDataDecorder_Hiwold(this);
//				break;
			case AutoCanBusType.eCBT_HW_JEEP_Herdsman://老牧马人
//	    		mBaseDecorder = new jeep_HerdsmanDataDecorder_Hiwold(this);
				mBaseDecorder = new HW_JeepWranglerDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_JEEP_Cherokeeve_L:
			case AutoCanBusType.eCBT_HW_JEEP_Cherokeeve_M:
			case AutoCanBusType.eCBT_HW_JEEP_Cherokeeve_H:
			case AutoCanBusType.eCBT_HW_JEEP_Renegade:
			case AutoCanBusType.eCBT_HW_JEEP_Renegade18:
			case AutoCanBusType.eCBT_HW_JEEP_19Overseas_Renegade:
			case AutoCanBusType.eCBT_HW_JEEP_19Overseas_Fiat_500X:
			case AutoCanBusType.eCBT_HW_DODGE_Journey_Keep:
			case AutoCanBusType.eCBT_HW_DODGE_Journey_Remove:
			case AutoCanBusType.eCBT_HW_CHRYSLER_GRAND_VOAGER:
			case AutoCanBusType.eCBT_HW_GRAND_COMMANDER_L:
			case AutoCanBusType.eCBT_HW_GRAND_COMMANDER_H:
			case AutoCanBusType.eCBT_HW_DODGE_RAM_L:
			case AutoCanBusType.eCBT_HW_DODGE_RAM_H:
			case AutoCanBusType.eCBT_HW_JEEP_2019_WRANGLER_L:
			case AutoCanBusType.eCBT_HW_JEEP_2019_WRANGLER_H:
            case AutoCanBusType.eCBT_HW_JEEP:
            case AutoCanBusType.eCBT_HW_JEEP_11_23_300C_Remove:
            case AutoCanBusType.eCBT_HW_JEEP_11_23_300C_Keep:
				mBaseDecorder = new jeep_CherokeeveDataDecorder_Hiwold(this);
				break;
			case AutoCanBusType.eCBT_HW_BAOJUN_14_730:
			case AutoCanBusType.eCBT_HW_BAOJUN_16_730:
			case AutoCanBusType.eCBT_HW_BAOJUN_15_560:
			case AutoCanBusType.eCBT_HW_BAOJUN_17_510:
			case AutoCanBusType.eCBT_HW_BAOJUN_17_730:
			case AutoCanBusType.eCBT_HW_BAOJUN_18_530:
            case AutoCanBusType.eCBT_HW_BAOJUN_20_530_MANUAL:
            case AutoCanBusType.eCBT_HW_BAOJUN_20_530_AUTOMATIC:
            case AutoCanBusType.eCBT_HW_BAOJUN_19_20RS5:
            case AutoCanBusType.eCBT_HW_BAOJUN_19_20RS5_H:
				mBaseDecorder = new Baojun_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_WL_HG_S:
				mBaseDecorder = new Hongguang_DataDecorder(this);
				break;
            case AutoCanBusType.eCBT_HW_WL_XINGGUANG70:
            case AutoCanBusType.eCBT_HW_WL_VICTORY_L:
            case AutoCanBusType.eCBT_HW_WL_VICTORY_H:
            case AutoCanBusType.eCBT_HW_WL_MINI:
                mBaseDecorder=new Hiword_WL_Decoder(this);
                mPacketManager.setPacketType(PacketManager.HEAD_5AA5);
                break;
			case AutoCanBusType.eCBT_BNR_NISSAN:
			case AutoCanBusType.eCBT_BNR_NISSAN_XIMA:
			case AutoCanBusType.eCBT_BNR_NISSAN_XTRAIL_360:
			case AutoCanBusType.eCBT_BNR_NISSAN_2014_XTRAIL_H:
			case AutoCanBusType.eCBT_BNR_NISSAN_2014_XTRAIL_L:
			case AutoCanBusType.eCBT_BNR_NISSAN_2016_QASHQAI_MANNUL:
			case AutoCanBusType.CBT_BNR_NISSAN_2016_QASHQAI_AUTO:
			case AutoCanBusType.eCBT_BNR_NISSAN_2013_TEANA_MANNUL:
			case AutoCanBusType.CBT_BNR_NISSAN_2013_TEANA_AUTO:
			case AutoCanBusType.CBT_BNR_NISSAN_08_12_TEANA_MANNUL:
			case AutoCanBusType.CBT_BNR_NISSAN_08_12_TEANA_AUTO:
			case AutoCanBusType.CBT_BNR_NISSAN_11_16_TIIDA_MANNUL:
			case AutoCanBusType.CBT_BNR_NISSAN_11_16_TIIDA_AUTO:
				mBaseDecorder = new Decoder_BNR_NISSAN(this);
				break;
			case AutoCanBusType.CBT_BNR_NISSAN_TULE:
				mBaseDecorder = new BNR_NISSAN_Tule_Decorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_KIA:
			case AutoCanBusType.eCBT_RAISE_KIA_KX5_H:
			case AutoCanBusType.eCBT_RAISE_KIA_KX4:
			case AutoCanBusType.eCBT_RAISE_KIA_KS:
			case AutoCanBusType.eCBT_RAISE_KIA_ZP:
			case AutoCanBusType.eCBT_RAISE_KIA_10_15IX35_L:
			case AutoCanBusType.eCBT_RAISE_KIA_18SNT_L:
			case AutoCanBusType.eCBT_RAISE_KIA_18SNT_M:
			case AutoCanBusType.eCBT_RAISE_KIA_18SNT_H:
			case AutoCanBusType.eCBT_RAISE_KIA_JH:
			case AutoCanBusType.eCBT_RAISE_KIA_19FESTA://
			case AutoCanBusType.eCBT_RAISE_KIA_19SANTA_IX45_A://
			case AutoCanBusType.eCBT_RAISE_KIA_19SANTA_IX45_B://
			case AutoCanBusType.eCBT_RAISE_KIA_19TUCSON_HI://
			case AutoCanBusType.eCBT_RAISE_KIA_K3:
			case AutoCanBusType.eCBT_RAISE_KIA_20KX3_AP:
			case AutoCanBusType.eCBT_RAISE_KIA_K3_NewEnergy:
			case AutoCanBusType.eCBT_RAISE_KIA_K5_NewEnergy:
			case AutoCanBusType.eCBT_RAISE_KIA_20Encino:
			case AutoCanBusType.eCBT_RAISE_KIA_18_19IX35_L:
			case AutoCanBusType.eCBT_RAISE_KIA_ELANTRA_LOW:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_CUSTOM:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_GENESIS:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_09COUPE:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_21_22Sorento:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_16SPORTAGE:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_17SANTAFE_IMPORT:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_21SONATA_IMPORT:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_21SONATA_IMPORT_L:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_21SONATA_IMPORT_M:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_19SOUL_IMPORT:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_19CARNIVAL_IMPORT:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_22AZERA_IMPORT:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_22AZERA_IMPORT_M:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_22AZERA_IMPORT_L:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_12COUPE:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_13_15MISTRA:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_15_17SONATA9:
			case AutoCanBusType.eCBT_RAISE_HYUNDAI_15I30:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_18_Tucson_IMPORT:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_15_K5_IMPORT:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_18_Sorento_IMPORT:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_16_K7_IMPORT:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2020_SELTOS:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2013_GENESIS:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2019_Palisade:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2012_GRANDEUR_HG240:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2014_GENESIS_G330:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2015_Sorento:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2020_CARNIVAL:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_10_15_IX35_REAR:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2019_Palisade_REAR:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2020_CARNIVAL_REAR:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2021_2022_Sorento_REAR:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_22AZERA_IMPORT_M_REAR:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_22AZERA_IMPORT_L_REAR:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2023_Staria:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2023_Stonic:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2023_RAY:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2023_Picanto:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2023_Morning:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2015Carnival:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2016Sorentol:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2016Santafe:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2016NIRO:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2017KONA:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2016MOHAVE:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2018Bongo3:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2022TUCSON:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2022SPORTAGE:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2023Niro_EV:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2015_GRANDEUR_HG300:
            case AutoCanBusType.eCBT_RAISE_HYUNDAI_2017_GENESIS_G80:
				mBaseDecorder = new Decoder_Raise_KIA(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_TWO_CHK);
				mPacketManager.setBaudrate(19200);
				if (SystemInfo.getInstance().hasCommonDecoder()) {
					avmDataDecoder = new RaiseAvmDataDecocer_kia();
				}
				break;
			case AutoCanBusType.eCBT_RAISE_NISSAN:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XIMA:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XTRAIL_360:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XQJH2014_AUTO:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XQJL2014_SD:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XXK2016_AUTO:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XXK2016_SD:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XTL2013_AUTO:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XTL2013_SD:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XTL812_AUTO:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XTL812_SD:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XQD1116_AUTO:
			case AutoCanBusType.eCBT_RAISE_NISSAN_XQD1116_SD:
			case AutoCanBusType.eCBT_RAISE_NISSAN_LL_TD_NWL:
			case AutoCanBusType.eCBT_RAISE_NISSAN_16_EURP_H_P:
			case AutoCanBusType.eCBT_RAISE_NISSAN_TL08_BOSE:
			case AutoCanBusType.eCBT_RAISE_NISSAN_21_XTrail:
			case AutoCanBusType.eCBT_RAISE_NISSAN_11TEANA_XV:
			case AutoCanBusType.eCBT_RAISE_NISSAN_21_Qashqai:
			case AutoCanBusType.eCBT_RAISE_NISSAN_21_TIIDA:
			case AutoCanBusType.eCBT_RAISE_NISSAN_13_TEANA_HI:
			case AutoCanBusType.eCBT_RAISE_NISSAN_21_REACH6:
			case AutoCanBusType.eCBT_RAISE_NISSAN_TL08_BOSE_HI:
			case AutoCanBusType.eCBT_RAISE_NISSAN_14_PATHFINDER:
			case AutoCanBusType.eCBT_RAISE_NISSAN_11_PATHFINDER:
			case AutoCanBusType.eCBT_RAISE_NISSAN_P_12_JUKE:
			case AutoCanBusType.eCBT_RAISE_NISSAN_13_PATROL:
			case AutoCanBusType.eCBT_RAISE_NISSAN_12_ALTIMA:
            case AutoCanBusType.eCBT_RAISE_NISSAN_1617_X_Trail:
            case AutoCanBusType.eCBT_RAISE_NISSAN_18_NAVARA:
            case AutoCanBusType.eCBT_RAISE_NISSAN_22_XTRAIL:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2018_2020_Terra:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2016_2018_Lannia:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2018_SENTRA_Import:
            case AutoCanBusType.eCBT_RAISE_NISSAN_11_16_TIIDA:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2013_2017_TEANA:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2019_TITAN:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2015_2021_Murano:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2013_SENTRA_Import:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2008_2012_TEANA:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2014_2021_X_Trail:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2018_2022_Qashqai:
            case AutoCanBusType.eCBT_RAISE_NISSAN_16_X_Trail:
            case AutoCanBusType.eCBT_RAISE_NISSAN_16_Qashqai_M:
            case AutoCanBusType.eCBT_RAISE_NISSAN_16_19Qashqai:
            case AutoCanBusType.eCBT_RAISE_NISSAN_12_ALTIMA_Dual:
            case AutoCanBusType.eCBT_RAISE_NISSAN_11_16_TIIDA_Manual_P:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2015_2021_Murano_Manul_P:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2008_2012_TEANA_Manul_P:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2016Qashqai_Manual_P:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2016Qashqai_Auto_P:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2013_TEANA_Auto_P:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2013_TEANA_Manual_P:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2014_XTrail_high:
            case AutoCanBusType.eCBT_RAISE_NISSAN_2014_XTrail_Low:
            case AutoCanBusType.eCBT_RAISE_MITSUBISHI_2024Outlander:
            case AutoCanBusType.eCBT_RAISE_NISSAN_12ARMADA:
            case AutoCanBusType.eCBT_RAISE_NISSAN_14Rogue:
            case AutoCanBusType.eCBT_RAISE_NISSAN_21Rogue:
            case AutoCanBusType.eCBT_RAISE_NISSAN_22PATHFINDER:
            case AutoCanBusType.eCBT_RAISE_NISSAN_19ALTIMA:
				mBaseDecorder = new Decoder_Raise_NISSAN(this);
				break;
            case AutoCanBusType.eCBT_RAISE_NISSAN_Customization:
                mBaseDecorder = new Decoder_Raise_NISSAN_Customization(this);
                break;
			case AutoCanBusType.eCBT_RAISE_INFINITI:
			case AutoCanBusType.eCBT_RAISE_INFINITI_13QX70_IMPORT:
			case AutoCanBusType.eCBT_RAISE_INFINITI_Q70_IMPORT:
			case AutoCanBusType.eCBT_RAISE_INFINITI_Q70_IMPORT_H:
			case AutoCanBusType.eCBT_RAISE_INFINITI_09FX50S:
			case AutoCanBusType.eCBT_RAISE_INFINITI_13FX37:
			case AutoCanBusType.eCBT_RAISE_INFINITI_11FX37:
            case AutoCanBusType.eCBT_RAISE_INFINITI_13QX60:
            case AutoCanBusType.eCBT_RAISE_INFINITI_15_16QX70:
				mBaseDecorder = new Decoder_Raise_INFINITI(this);
				break;
			case AutoCanBusType.eCBT_BNR_QOROS:
				mBaseDecorder = new Decoder_BNR_QOROS(this);
				break;
			case AutoCanBusType.eCBT_SKYWORTH_ET5:
				mBaseDecorder = new OD_ET5_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_LANDROVER_Discovery:
				mBaseDecorder = new OD_LandRover_Decoder(this);
				break;
            case AutoCanBusType.eCBT_OUDI_YUTONG_T2:
            case AutoCanBusType.eCBT_OUDI_YUTONG_T3:
            case AutoCanBusType.eCBT_OUDI_YUTONG_T5:
                mBaseDecorder = new OD_YuTong_Decoder(this);
                break;
            case AutoCanBusType.eCBT_OUDI_HONGYAN_24_GENLYON:
                mBaseDecorder = new OD_ShangQiHongYan_Decoder(this);
                break;
            case AutoCanBusType.CBT_OD_MASERATI_14_16_Ghibli:
            case AutoCanBusType.CBT_OD_MASERATI_13_15_Quattroporte:
                mBaseDecorder = new OD_Maserati_Decoder(this);
                break;
			case AutoCanBusType.eCBT_OD_DAYUN_M1:
				mBaseDecorder = new OD_Dayun_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_VW_MQB:
			case AutoCanBusType.eCBT_RAISE_VW_MQB_EQ:
			case AutoCanBusType.eCBT_RAISE_VW_MQB_HYBRID:
			case AutoCanBusType.eCBT_RAISE_VM_MQB_Turkey_SKODA_SUPERB_LM:
			case AutoCanBusType.eCBT_RAISE_VW_MQB_Electric:
			case AutoCanBusType.eCBT_RAISE_VW_MQB_Viloran:
			case AutoCanBusType.eCBT_RAISE_VW_MQB_21Anghui:
			case AutoCanBusType.eCBT_RAISE_VW_MQB_GOLF8:
			case AutoCanBusType.eCBT_RAISE_VW_TIGUAN_L_360:
			case AutoCanBusType.eCBT_RAISE_VW_17PASSAT_B8:
            case AutoCanBusType.eCBT_RAISE_VW_22Caddy:
			case AutoCanBusType.eCBT_RAISE_VW_MQB_20TAYRON:
            case AutoCanBusType.eCBT_RAISE_VW_MQB_22TCROSS:
			case AutoCanBusType.eCBT_RAISE_VW_MQB_17LEON:
			case AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_L:
			case AutoCanBusType.eCBT_RAISE_VW_JETTA_VS5_H:
				mBaseDecorder = new Decoder_Raise_VW_MQB(this);
				break;
			case AutoCanBusType.eCBT_RAISE_SKYWORTH_ET5:
				mBaseDecorder = new Decoder_Raise_Skyworth_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_VW:
			case AutoCanBusType.eCBT_RAISE_VW_PQ_14PST_H:
			case AutoCanBusType.eCBT_RAISE_VW_PQ_CC_High:
			case AutoCanBusType.eCBT_RAISE_BMW_318i:
			case AutoCanBusType.eCBT_RAISE_BMW_320i:
			case AutoCanBusType.eCBT_RIASE_BMW_ElderSeries:
			case AutoCanBusType.eCBT_RAISE_BMW_X1:
			case AutoCanBusType.eCBT_RAISE_BMW_CIC_X3:
			case AutoCanBusType.eCBT_RAISE_BMW_NBT:
			case AutoCanBusType.eCBT_RAISE_BMW_CCC:
			case AutoCanBusType.eCBT_RAISE_BMW_EVO:
			case AutoCanBusType.eCBT_RAISE_VW_PQ_04PST_07LY:
			case AutoCanBusType.eCBT_RAISE_BMW_E53_L:
			case AutoCanBusType.eCBT_RAISE_BMW_E53_H:
			case AutoCanBusType.eCBT_RAISE_BMW_E39_L:
			case AutoCanBusType.eCBT_RAISE_BMW_E39_H:
            case AutoCanBusType.eCBT_RAISE_BMW_04_07Series:
				mBaseDecorder = new Decoder_Raise_VM(this);
				break;
			case AutoCanBusType.eCBT_RAISE_Audi_TT:
			case AutoCanBusType.eCBT_RAISE_Audi_A3:
			case AutoCanBusType.eCBT_RAISE_Audi_A4:
			case AutoCanBusType.eCBT_RAISE_Audi_Q3:
			case AutoCanBusType.eCBT_RAISE_Audi_Q5:
			case AutoCanBusType.eCBT_RAISE_Audi_R8:
			case AutoCanBusType.eCBT_RAISE_Audi_13A4L:
            case AutoCanBusType.eCBT_RAISE_Audi_Q5L:
            case AutoCanBusType.eCBT_RAISE_Audi_A4L:
            case AutoCanBusType.eCBT_RAISE_Audi_RS3:
            case AutoCanBusType.eCBT_RAISE_Audi_20_A3:
            case AutoCanBusType.eCBT_RAISE_Audi_19_A4L:
            case AutoCanBusType.eCBT_RAISE_Audi_12_18_A6L:
            case AutoCanBusType.eCBT_RAISE_Audi_18_24Q2L:
            case AutoCanBusType.eCBT_RAISE_Audi_12_16A3:
				mBaseDecorder = new Decoder_Raise_Audi(this);
				break;
			case AutoCanBusType.eCBT_RAISE_GM:
			case AutoCanBusType.eCBT_RAISE_GM_GL8:
			case AutoCanBusType.eCBT_RAISE_GM_ENCORE_L:
			case AutoCanBusType.eCBT_RAISE_GM_P2:
			case AutoCanBusType.eCBT_RAISE_GM_P3:
			case AutoCanBusType.eCBT_RAISE_GM_P4:
			case AutoCanBusType.eCBT_RAISE_GM_P5:
			case AutoCanBusType.eCBT_RAISE_GM_P6:
			case AutoCanBusType.eCBT_RAISE_GM_P7:
			case AutoCanBusType.eCBT_RAISE_GM_P8:
			case AutoCanBusType.eCBT_RAISE_GM_P9:
			case AutoCanBusType.eCBT_RAISE_GM_P10:
			case AutoCanBusType.eCBT_RAISE_GM_P11:
			case AutoCanBusType.eCBT_RAISE_GM_P12:
			case AutoCanBusType.eCBT_RAISE_GM_P13:
			case AutoCanBusType.eCBT_RAISE_GM_P14:
			case AutoCanBusType.eCBT_RAISE_GM_P15:
			case AutoCanBusType.eCBT_RAISE_GM_P16:
			case AutoCanBusType.eCBT_RAISE_GM_P17:
			case AutoCanBusType.eCBT_RAISE_GM_P18:
			case AutoCanBusType.eCBT_RAISE_GM_P19:
			case AutoCanBusType.eCBT_RAISE_GM_P20:
			case AutoCanBusType.eCBT_RAISE_GM_P21:
			case AutoCanBusType.eCBT_RAISE_GM_P22:
			case AutoCanBusType.eCBT_RAISE_GM_P23:
			case AutoCanBusType.eCBT_RAISE_GM_P24:
			case AutoCanBusType.eCBT_RAISE_GM_P25:
			case AutoCanBusType.eCBT_RAISE_GM_P26:
			case AutoCanBusType.eCBT_RAISE_GM_P27:
			case AutoCanBusType.eCBT_RAISE_GM_P28:
			case AutoCanBusType.eCBT_RAISE_GM_ORLANDO_LO:
			case AutoCanBusType.eCBT_RAISE_GM_ORLANDO_HI:
			case AutoCanBusType.eCBT_Raise_Opel_AstraJ:
			case AutoCanBusType.eCBT_Raise_Opel_CorsaE:
			case AutoCanBusType.eCBT_Raise_Opel_Insignia:
			case AutoCanBusType.eCBT_Raise_Opel_AstraH_CorsaD_Combo:
			case AutoCanBusType.eCBT_RAISE_GM_ENVISION:
			case AutoCanBusType.eCBT_RAISE_GM_REDLINE:
			case AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_LO:
			case AutoCanBusType.eCBT_RAISE_GM_20GL8_652T_HI:
			case AutoCanBusType.eCBT_RAISE_GM_GL8_Avera:
			case AutoCanBusType.eCBT_RAISE_GM_19Koruze:
			case AutoCanBusType.eCBT_RAISE_GM_21Koruze:
			case AutoCanBusType.eCBT_RAISE_GM_20MENLO:
			case AutoCanBusType.eCBT_RAISE_GM_21ExcelleGT_CD:
			case AutoCanBusType.eCBT_RAISE_GM_21ExcelleGT:
			case AutoCanBusType.eCBT_RAISE_GM_20Regal_21LaCROSSE:
			case AutoCanBusType.eCBT_RAISE_Opel_Insignia:
			case AutoCanBusType.eCBT_RAISE_GM_15GL8_H:
			case AutoCanBusType.eCBT_RAISE_GM_OPEL_ANDRA_ASTRA:
			case AutoCanBusType.eCBT_RAISE_GM_21MENLO_HI:
			case AutoCanBusType.eCBT_RAISE_GM_21MENLO_LO:
			//case AutoCanBusType.eCBT_RAISE_GM_22VELITE_6EV:
			case AutoCanBusType.eCBT_RAISE_GM_HUMMER_H2:
			case AutoCanBusType.eCBT_RAISE_GM_15CAMARO:
            case AutoCanBusType.eCBT_RAISE_Opel_AstraK:
            case AutoCanBusType.eCBT_RAISE_Opel_13_16_MOKKA:
			case AutoCanBusType.eCBT_RAISE_GM_19_23TRAX:
			case AutoCanBusType.eCBT_RAISE_GM_20ENVISION:
			case AutoCanBusType.eCBT_RAISE_GM_12_17CAPTIVR:
			case AutoCanBusType.eCBT_RAISE_GM_10ENVISION:
            case AutoCanBusType.eCBT_RAISE_GM_18_23_Suburban_low:
            case AutoCanBusType.eCBT_RAISE_GM_22_Colorado_low:
            case AutoCanBusType.eCBT_RAISE_GM_18_Traverse_low:
            case AutoCanBusType.eCBT_RAISE_GM_12_19_Silverado_low:
            case AutoCanBusType.eCBT_RAISE_GM_17_Equinox_low:
            case AutoCanBusType.eCBT_RAISE_GM_13_14_Yukon_low:
            case AutoCanBusType.eCBT_RAISE_GM_18_23_Terrain_low:
            case AutoCanBusType.eCBT_RAISE_GM_15_17_Sierra_low:
            case AutoCanBusType.eCBT_RAISE_GM_18_23_Suburban_high:
            case AutoCanBusType.eCBT_RAISE_GM_22_Colorado_high:
            case AutoCanBusType.eCBT_RAISE_GM_18_Traverse_high:
            case AutoCanBusType.eCBT_RAISE_GM_12_19_Silverado_high:
            case AutoCanBusType.eCBT_RAISE_GM_17_Equinox_high:
            case AutoCanBusType.eCBT_RAISE_GM_13_14_Yukon_high:
            case AutoCanBusType.eCBT_RAISE_GM_18_23_Terrain_high:
            case AutoCanBusType.eCBT_RAISE_GM_15_17_Sierra_high:
            case AutoCanBusType.eCBT_RAISE_GM_17_Impala:
            case AutoCanBusType.eCBT_RAISE_GM_Avalanche_13:
            case AutoCanBusType.eCBT_RAISE_GM_Tahoe_13:
            case AutoCanBusType.eCBT_RAISE_GM_23_24_Onix:
            case AutoCanBusType.eCBT_RAISE_GM_2022_WEILAN6:
            case AutoCanBusType.eCBT_RAISE_GM_22_23_BOIT:
            case AutoCanBusType.eCBT_RAISE_GM_22_23_Regal:
            case AutoCanBusType.eCBT_RAISE_GM_22_Verano_Lowest:
            case AutoCanBusType.eCBT_RAISE_GM_2010_Lacrosse_noswc:
            case AutoCanBusType.eCBT_RAISE_GM_2010_Enclave:
            case AutoCanBusType.eCBT_RAISE_GM_Cadillac_2011_Escalade:
            case AutoCanBusType.eCBT_RAISE_GM_2010_2023Tahoe_ML:
            case AutoCanBusType.eCBT_RAISE_GM_2013_SPIN:
            case AutoCanBusType.eCBT_RAISE_GM_23Montana:
            case AutoCanBusType.eCBT_RAISE_GM_20Aveo:
            case AutoCanBusType.eCBT_RAISE_GM_19WEILAN6_EV:
            case AutoCanBusType.eCBT_RAISE_GM_23Tahoe_H:
				mBaseDecorder = new Decoder_Raise_GM(this);
				break;
			case AutoCanBusType.eCBT_RAISE_GEELY:
			case AutoCanBusType.eCBT_RAISE_GEELY_X1:
			case AutoCanBusType.eCBT_RAISE_GEELY_X3:
			case AutoCanBusType.eCBT_RAISE_GEELY_X6:
			case AutoCanBusType.eCBT_RAISE_GEELY_18GS_GL:
			case AutoCanBusType.eCBT_RAISE_GEELY_16GS_GL:
			case AutoCanBusType.eCBT_RAISE_GEELY_EC7:
			case AutoCanBusType.eCBT_RAISE_GEELY_18YG_SUV_HI:
			case AutoCanBusType.eCBT_RAISE_GEELY_18YG:
			case AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_HI:
				//
			case AutoCanBusType.eCBT_RAISE_GEELY_17YG:
			case AutoCanBusType.eCBT_RAISE_GEELY_18YG_S1:
			case AutoCanBusType.eCBT_RAISE_GEELY_19GS_GL:
			case AutoCanBusType.eCBT_RAISE_GEELY_20YG_X3:
			case AutoCanBusType.eCBT_RAISE_GEELY_20YS_X6:
			case AutoCanBusType.eCBT_RAISE_GEELY_15PERSONA:
				//
			case AutoCanBusType.eCBT_RAISE_GEELY_20GL:
			case AutoCanBusType.eCBT_RAISE_GEELY_20BoYue_Pro:
			case AutoCanBusType.eCBT_RAISE_GEELY_19BinYue:
			case AutoCanBusType.eCBT_RAISE_GEELY_20GSe:
			case AutoCanBusType.eCBT_RAISE_GEELY_21Jiaji:
			case AutoCanBusType.eCBT_RAISE_GEELY_20Binrui:
			case AutoCanBusType.eCBT_RAISE_GEELY_20Haoyue:
			case AutoCanBusType.eCBT_RAISE_GEELY_22EMGRAND:
			case AutoCanBusType.eCBT_RAISE_GEELY_22PREFACE:
			case AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_LO:
			case AutoCanBusType.eCBT_RAISE_GEELY_BOYUE_MILLION:
			case AutoCanBusType.eCBT_RAISE_GEELY_TX5:
			case AutoCanBusType.eCBT_RAISE_GEELY_PandaMini:
			case AutoCanBusType.eCBT_RAISE_GEELY_22_EMGRAND_M:
			case AutoCanBusType.eCBT_RAISE_GEELY_22_EMGRAND_H:
            case AutoCanBusType.eCBT_RAISE_GEELY_21_SX11:
            case AutoCanBusType.eCBT_RAISE_GEELY_2023_EMGRAND_SS11:
            case AutoCanBusType.eCBT_RAISE_GEELY_2024_SX11:
            case AutoCanBusType.eCBT_RAISE_GEELY_2022_LIVAN_X3_PRO:
            case AutoCanBusType.eCBT_RAISE_GEELY_24_EMGRAND:
            case AutoCanBusType.eCBT_RAISE_GEELY_21_X3PRO:
            case AutoCanBusType.eCBT_RAISE_GEELY_24Radar:
            case AutoCanBusType.eCBT_RAISE_GEELY_18EMGRAND:
            case AutoCanBusType.eCBT_RAISE_GEELY_19EMGRAND:
            case AutoCanBusType.eCBT_RAISE_GEELY_19EMGRAND_ELECTRIC:
            case AutoCanBusType.eCBT_RAISE_GEELY_19EMGRAND_GL_MIX:
            case AutoCanBusType.eCBT_RAISE_GEELY_15_16YG:
				mBaseDecorder = new Decoder_Raise_Geely(this);
				break;
			case AutoCanBusType.eCBT_RAISE_GEELY_15YG:
				mBaseDecorder = new Mazda_RaiseDataDecorder(this);
//            mBaseDecorder=new Decoder_RaiseGC7_SCI(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_AND_FC);
				mPacketManager.setBaudrate(19200);
				break;
//			case AutoCanBusType.eCBT_RAISE_GEELY_18EMGRAND:
//			case AutoCanBusType.eCBT_RAISE_GEELY_19EMGRAND:
//			case AutoCanBusType.eCBT_RAISE_GEELY_19EMGRAND_ELECTRIC:
//			case AutoCanBusType.eCBT_RAISE_GEELY_19EMGRAND_GL_MIX:
//				mBaseDecorder = new DecoderRaiseGeelyEmgrand(this);
//				break;
			case AutoCanBusType.eCBT_RAISE_BISU_M3:
			case AutoCanBusType.eCBT_RAISE_BISU_T3:
			case AutoCanBusType.eCBT_RAISE_BISU_T5_LO:
			case AutoCanBusType.eCBT_RAISE_BISU_T5_HI:
				mBaseDecorder = new BISU_Decoder_R(this);
				break;
			case AutoCanBusType.eCBT_RAISE_DF_X5:
			case AutoCanBusType.eCBT_RAISE_DF_X5_H:
			case AutoCanBusType.eCBT_RAISE_DF_X5_H_CUSTOMIZED:
			case AutoCanBusType.eCBT_RAISE_DF_21_S50:
			case AutoCanBusType.eCBT_RAISE_DF_21_S50EV:
			case AutoCanBusType.eCBT_RAISE_DF_21_SX6:
			case AutoCanBusType.eCBT_RAISE_DF_22_M7:
			case AutoCanBusType.eCBT_RAISE_DF_23_S60EVE:
				mBaseDecorder = new Decoder_X5_R(this);
				break;
            case AutoCanBusType.eCBT_RAISE_DF_25_Lingzhi:
                mBaseDecorder = new Decoder_LingZhi_Custom(this);
                break;
			case AutoCanBusType.eCBT_RAISE_CHANGCHEN_C30:
				mBaseDecorder = new Decoder_C30_R(this);
				break;
			case AutoCanBusType.eCBT_RAISE_CHANGCHEN_FENGJUN:
				mBaseDecorder = new Decoder_FengJun_R(this);
				break;
			case AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1:
            case AutoCanBusType.eCBT_RAISE_Jeep_Cherokee1_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Renegade:
            case AutoCanBusType.eCBT_RAISE_Jeep_Renegade_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Compass1:
            case AutoCanBusType.eCBT_RAISE_Jeep_Compass1_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander:
            case AutoCanBusType.eCBT_RAISE_Jeep_GrandCommander_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee:
            case AutoCanBusType.eCBT_RAISE_Jeep_GrandCherokee_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1:
            case AutoCanBusType.eCBT_RAISE_Jeep_Wrangler1_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Challenger:
            case AutoCanBusType.eCBT_RAISE_Jeep_Challenger_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2:
            case AutoCanBusType.eCBT_RAISE_Jeep_Cherokee2_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Wrangler2:
            case AutoCanBusType.eCBT_RAISE_Jeep_Wrangler2_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Compass2:
            case AutoCanBusType.eCBT_RAISE_Jeep_Compass2_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Ram:
            case AutoCanBusType.eCBT_RAISE_Jeep_Ram_L:
            case AutoCanBusType.eCBT_RAISE_Jeep_Ram_M:
			case AutoCanBusType.eCBT_RAISE_FERRARI_458:
			case AutoCanBusType.eCBT_RAISE_FERRARI_488:
			case AutoCanBusType.eCBT_RAISE_FERRARI_CALIFORNIA:
			case AutoCanBusType.eCBT_RAISE_Jeep_Fully_Cherokee_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Fully_Cherokee_H:
			case AutoCanBusType.eCBT_RAISE_Jeep_Fully_Wrangler_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Fully_Wrangler_H:
			case AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_Fully_Compass_H:
			case AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander:
            case AutoCanBusType.eCBT_RAISE_Jeep_23_GrandCommander_L:
			case AutoCanBusType.eCBT_RAISE_Jeep_20_GrandCommander:
            case AutoCanBusType.eCBT_RAISE_Jeep_20_GrandCommander_L:
			case AutoCanBusType.eCBT_HW_FAIT_12_14Freemont:
            case AutoCanBusType.eCBT_HW_FAIT_12_14Freemont_L:
            case AutoCanBusType.eCBT_HW_FAIT_12_14Freemont_M:
            case AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER:
            case AutoCanBusType.eCBT_RAISE_Jeep_15_CHARGER_L:
            case AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO:
            case AutoCanBusType.eCBT_RAISE_Jeep_17_DURANGO_L:
            case AutoCanBusType.eCBT_RAISE_Jeep_21_Wrangler:
            case AutoCanBusType.eCBT_RAISE_Chrysler_21PACIFICA:
            case AutoCanBusType.eCBT_RAISE_Dodge_14Jcuv:
            case AutoCanBusType.eCBT_RAISE_Jeep_22_Gladiator:
            case AutoCanBusType.eCBT_RAISE_Jeep_23GrandCherokee:
				mBaseDecorder = new Decoder_Raise_JEEP(this);
				break;
			case AutoCanBusType.eCBT_BNR_JEEP:
			case AutoCanBusType.eCBT_BNR_JEEP_CD:
			case AutoCanBusType.eCBT_BNR_JEEP_EQ:
				mBaseDecorder = new Decoder_BNR_JEEP(this);
				break;
			case AutoCanBusType.eCBT_BNR_RENAULT_17KLA_L:
			case AutoCanBusType.eCBT_BNR_RENAULT_17KLA_M:
			case AutoCanBusType.eCBT_BNR_RENAULT_17KLA_H:
			case AutoCanBusType.eCBT_BNR_RENAULT_17KLJ_L:
			case AutoCanBusType.eCBT_BNR_RENAULT_17KLJ_H:
			case AutoCanBusType.eCBT_BNR_RENAULT_18KLA_L:
			case AutoCanBusType.eCBT_BNR_RENAULT_18KLA_H:
				mBaseDecorder = new Renault_BNR_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_BNR_HT_SFD:
				mBaseDecorder = new Decoder_BNR_HT_SDF(this);
				break;
			case AutoCanBusType.eCBT_BNR_JEEP_MMR:
				mBaseDecorder = new Decoder_BNR_JEEP_MMR(this);
				break;
			case AutoCanBusType.eCBT_BNR_HONDA_ACCORD:
			case AutoCanBusType.eCBT_BNR_HONDA_ACCORD_RV:
				mBaseDecorder = new Decoder_BNR_Honda_Accord(this);
				break;
			case AutoCanBusType.eCBT_BNR_HONDA_09_14ODS:
				mBaseDecorder = new Decoder_BNR_ODS(this);
				break;
			case AutoCanBusType.eCBT_BNR_HONDA_17CRV:
			case AutoCanBusType.eCBT_BNR_HONDA_GD:
			case AutoCanBusType.eCBT_BNR_HONDA_15FF_16LP:
				mBaseDecorder = new Decoder_BNR_Honda(this);
				break;
			case AutoCanBusType.eCBT_HW_HAIMA_14_M3:
			case AutoCanBusType.eCBT_HW_HAIMA_13_S7:
				mBaseDecorder = new M3_DataDecorder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_AND_FC);
				break;
			case AutoCanBusType.eCBT_HW_HAIMA_17_FML:
			case AutoCanBusType.eCBT_HW_HAIMA_16_V70:
			case AutoCanBusType.eCBT_HW_HAIMA_S5:
				mBaseDecorder = new HaiMa_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_ZOTYE_T600:
			case AutoCanBusType.eCBT_HW_ZOTYE_X5:
				mBaseDecorder = new Zotye_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_GEELY_VISION:
			case AutoCanBusType.eCBT_HW_GEELY_GC7:
				mBaseDecorder = new Geely_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_ZHONGHUA_H3:
			case AutoCanBusType.eCBT_HW_ZHONGHUA_V5:
				mBaseDecorder = new Zhonghua_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_CHERY_TIGGO3:
			case AutoCanBusType.eCBT_HW_CHERY_TIGGO3X:
			case AutoCanBusType.eCBT_HW_CHERY_TIGGO5:
			case AutoCanBusType.eCBT_HW_CHERY_TIGGO7:
			case AutoCanBusType.eCBT_HW_CHERY_TIGGO7_LOW:
			case AutoCanBusType.eCBT_HW_CHERY_TIGGO7_360:
			case AutoCanBusType.eCBT_HW_CHERY_TIGGO_5X:
			case AutoCanBusType.eCBT_HW_CHERY_ARRIZO5:
			case AutoCanBusType.eCBT_HW_CHERY_ARRIZO7:
			case AutoCanBusType.eCBT_HW_CHERY_ARRIZO_GXEX:
			case AutoCanBusType.eCBT_HW_CHERY_JT_X70://捷途 X70
			case AutoCanBusType.eCBT_HW_CHERY_JT_22X70://捷途 X70
			case AutoCanBusType.eCBT_HW_CHERY_21_ARRIZO_GXEX:
			case AutoCanBusType.eCBT_HW_CHERY_TIGGO8:
			case AutoCanBusType.eCBT_HW_CHERY_23RUIHU_3X:
			case AutoCanBusType.eCBT_HW_CHERY_M1AEV_FL1:
			case AutoCanBusType.eCBT_HW_CHERY_23ARRIZOE:
				mBaseDecorder = new HW_Decorder_Chery(this);
				break;
			case AutoCanBusType.eCBT_TOYOTA_CROWN_12:
				mBaseDecorder = new Crown12_XTrailDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_HAIMA_S5:
				mBaseDecorder = new S5_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_RENAULT_CAPTUR:
			case AutoCanBusType.eCBT_HW_RENAULT_KADJAR:
			case AutoCanBusType.eCBT_HW_RENAULT_KADJAR_LOW:
				mBaseDecorder = new HW_Decorder_Captur(this);
				break;
			case AutoCanBusType.eCBT_HW_RENAULT_13Koleos:
			case AutoCanBusType.eCBT_HW_RENAULT_14Koleos:
			case AutoCanBusType.eCBT_HW_RENAULT_15Koleos:
				mBaseDecorder = new HW_Decorder_Koleos(this);
				break;
			case AutoCanBusType.eCBT_HW_BAIC_16_X35:
			case AutoCanBusType.eCBT_HW_BAIC_18_X35:
			case AutoCanBusType.eCBT_HW_BAIC_BJ20:
			case AutoCanBusType.eCBT_HW_BAIC_M50F:
			case AutoCanBusType.eCBT_HW_BAIC_18HS_S3L:
			case AutoCanBusType.eCBT_HW_BAIC_18Ev300:
				mBaseDecorder = new Baic_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_BAIC_HS_S6:
				mBaseDecorder = new Baic_HS_DataDecorder(this);
                //欧迪的车型兼容使用该协议默认头为2e的样式 数据与5AA5样式不同会导致协议闪退 在这里设置样式为5AA5
                mPacketManager.setPacketType(PacketManager.HEAD_5AA5);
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
			case AutoCanBusType.eCBT_OD_CHANGAN_OSEV_low:
				mBaseDecorder = new com.hcn.autocan.oudi.changan.ChangAnDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_LOW:
			case AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_HI_RIGHT_VIDEO:
			case AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_MID:
			case AutoCanBusType.eCBT_OD_CHANGAN_BEFORE_16CS75_LOW_360_VIDEO:
			case AutoCanBusType.eCBT_OD_CHANGAN_17CS75:
			case AutoCanBusType.eCBT_OD_CHANGAN_CX70s:
			case AutoCanBusType.eCBT_OD_CHANGAN_YIDONG:
			case AutoCanBusType.eCBT_OD_CHANGAN_17CS35:
			case AutoCanBusType.eCBT_OD_CHANGAN_19COS:
			case AutoCanBusType.eCBT_OD_CHANGAN_CS95:
				mBaseDecorder = new ChangAnCSDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_CHANGAN_LUMIN:
				mBaseDecorder = new ChangAnLuminDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_CHANGAN_AUCHAN_X5:
			case AutoCanBusType.eCBT_OD_CHANGAN_AUCHAN_X7:
				mBaseDecorder = new ChangAnAuchanDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_CHANGAN_V7_NOMAL:
			case AutoCanBusType.eCBT_OD_CHANGAN_V7_HIGH:
				mBaseDecorder = new com.hcn.autocan.oudi.changan.ChangAnV7Decoder(this);
				break;
			case AutoCanBusType.OD_BYD:
				mBaseDecorder = new Byd_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO_GX:
			case AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X:
			case AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X_low:
			case AutoCanBusType.eCBT_RAISE_CHERY:
			case AutoCanBusType.eCBT_RAISE_CHERY_X70:
			case AutoCanBusType.eCBT_RAISE_CHERY_18Ruihu7:
			case AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu7:
			case AutoCanBusType.eCBT_RAISE_CHERY_18Ruihu8:
			case AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu8:
			case AutoCanBusType.eCBT_RAISE_JETOUR_X70M:
			case AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu3X:
			case AutoCanBusType.eCBT_RAISE_CHERY_15Ruihu5:
			case AutoCanBusType.eCBT_RAISE_CHERY_15ARRIZO_M7:
			case AutoCanBusType.eCBT_RAISE_CHERY_20Ruihu5X:
			case AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X:
			case AutoCanBusType.eCBT_RAISE_CHERY_21Ruihu3X_customed:
			case AutoCanBusType.eCBT_RAISE_CHERY_21ANTEQ1:
			case AutoCanBusType.eCBT_RAISE_CHERY_22IceCream:
			case AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5:
			case AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Manual:
			case AutoCanBusType.eCBT_RAISE_CHERY_ARRIZO5_Overseas:
			case AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_International:
			case AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu3X_Before:
			case AutoCanBusType.eCBT_RAISE_CHERY_Ruihu3X_CenterAsia:
			case AutoCanBusType.eCBT_RAISE_CHERY_23_ARRIZO5_EV:
			case AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X_International:
			case AutoCanBusType.eCBT_RAISE_CHERY_RUIHU_5X_low_International:
			case AutoCanBusType.eCBT_RAISE_CHERY_16ARRIZO:
			case AutoCanBusType.eCBT_RAISE_CHERY_IceCream_Custom:
			case AutoCanBusType.eCBT_RAISE_CHERY_24ARRIZO5:
				mBaseDecorder = new RaiseCheryArrizoGXDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_CHERY_23ARRIZO5:
				mBaseDecorder = new RaiseCheryArrizo5Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_CHERY_23Ruihu5X_Domestic:
            case AutoCanBusType.eCBT_RAISE_CHERY_24Ruihu5X:
				mBaseDecorder = new RaiseChery5XDomesticDataDecoder(this);
				break;
			case AutoCanBusType.OD_MITSUBISHI:
				mBaseDecorder = new Mitsubishi_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_MAHINDA_21_THAR:
			case AutoCanBusType.eCBT_RAISE_MAHINDA_XUV500:
			case AutoCanBusType.eCBT_RAISE_TATA_NEXON:
				mBaseDecorder = new RaiseMahindraDecoder(this);
				break;
			case AutoCanBusType.OD_LANDWIND_X7:
			case AutoCanBusType.OD_LANDWIND_XIAOYAO:
				mBaseDecorder = new com.hcn.autocan.oudi.landwind.Landwind_DataDecorder(this);
				break;
			case AutoCanBusType.OD_JAC_NOMAL:
			case AutoCanBusType.OD_JAC_S2MINI:
			case AutoCanBusType.OD_JAC_R3:
			case AutoCanBusType.OD_JAC_S7_360:
			case AutoCanBusType.OD_JAC_S7:
				mBaseDecorder = new Jac_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_OD_JAC_A5:
			case AutoCanBusType.eCBT_OD_JAC_A5_360:
            case AutoCanBusType.eCBT_OD_JAC_X7:
				mBaseDecorder = new Jac_A5_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_LZ_SWM_X7:
				mBaseDecorder = new Decoder_Luzheng_X7(this);
				break;
			case AutoCanBusType.eCBT_LZ_INFINITI_X35:
				mBaseDecorder = new Decoder_Luzheng_Infiniti_FX35(this);
				break;
			case AutoCanBusType.eCBT_LZ_ZOTYE_T600:
				mBaseDecorder = new LZ_Zotye_Decoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_INFINITI_14_21QX60:
			case AutoCanBusType.eCBT_LZ_INFINITI_13_16QX80:
			case AutoCanBusType.eCBT_luzheng_NISSAN_12_22Patrol:
            case AutoCanBusType.eCBT_XC_NISSAN_Armada_QX56:
				mBaseDecorder = new LZ_Nissan_TuLeDataDecorder(this);
				break;
			case AutoCanBusType.OD_HANTENG_X5:
			case AutoCanBusType.OD_HANTENG_X7:
				mBaseDecorder = new Jac_IEV6E_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_OD_ZXAUTO_Highlord:
				mBaseDecorder = new Zxauto_DataDecorder(this);
				break;
			case AutoCanBusType.OD_MG_All:
				mBaseDecorder = new MG_DataDecorder(this);
				break;
			case AutoCanBusType.OD_BAIC_BJ20:
			case AutoCanBusType.OD_BAIC_BJ40:
			case AutoCanBusType.OD_BAIC_D60:
			case AutoCanBusType.OD_BAIC_M50F:
			case AutoCanBusType.OD_BAIC_NOMAL:
			case AutoCanBusType.OD_BAIC_X35_15:
			case AutoCanBusType.OD_BAIC_X35_18:
			case AutoCanBusType.OD_BAIC_X35_16:
			case AutoCanBusType.OD_BAIC_X35_17:
			case AutoCanBusType.OD_BAIC_X55:
			case AutoCanBusType.OD_BAIC_HS_S3L:
				mBaseDecorder = new BAIC_DataDecorder(this);
				break;
			case AutoCanBusType.OD_BAIC_BJ80:
			case AutoCanBusType.OD_BAIC_21_BJ30:
				mBaseDecorder = new OD_BJ80_Decoder(this);
				break;
			case AutoCanBusType.OD_BAIC_18CANGHE_Q7_P:
				mBaseDecorder = new OD_Q7_Decoder(this);
				break;
            case AutoCanBusType.OD_BAIC_17_EV160:
                mBaseDecorder = new OD_Baic_EV160_Decoder(this);
                break;
			case AutoCanBusType.OD_BAIC_EC:
				mBaseDecorder = new BAIC_EC_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_OD_FAW_SITECH_L:
			case AutoCanBusType.eCBT_OD_FAW_SITECH_H:
				mBaseDecorder = new OD_Faw_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_FAW_23J6G:
			case AutoCanBusType.eCBT_OD_FAW_23J7:
				mBaseDecorder = new OD_Faw_JIEFANG_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_MITSUBISHI_18PAJERO:
			case AutoCanBusType.eCBT_OD_MITSUBISHI_23LC200:
				mBaseDecorder = new OD_Mitsubishi_PajeroDecorder(this);
				break;
			case AutoCanBusType.OD_BAIC_EC_EC180:
			case AutoCanBusType.OD_BAIC_EC_EC5:
			case AutoCanBusType.OD_BAIC_EC_EU5:
			case AutoCanBusType.OD_BAIC_EC_D50_HI:
			case AutoCanBusType.OD_BAIC_EC_D50_LO:
			case AutoCanBusType.OD_BAIC_EC_X35:
			case AutoCanBusType.OD_BAIC_EC_X55_LO:
			case AutoCanBusType.OD_BAIC_EC_X55_HI:
			case AutoCanBusType.OD_BAIC_EC_ZX:
			case AutoCanBusType.OD_BAIC_EC_X3_X5:
				mBaseDecorder = new BAIC_D50_DataDecorder(this);
				break;
			case AutoCanBusType.OD_FOTON_MPK:
			case AutoCanBusType.OD_CHANGCHENG_FJ6:
				mBaseDecorder = new Foton_DataDecorder(this);
				break;
			case AutoCanBusType.OD_HAVAL_H9:
			case AutoCanBusType.eCBT_OD_GREATWALL_FJ5://21风骏
			case AutoCanBusType.eCBT_OD_EULER_IQ://IQ
				mBaseDecorder = new Decoder_Oudi_Haval(this);
				break;
			case AutoCanBusType.eCBT_OUDI_BENZ_200:
				mBaseDecorder = new Benz_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_OD_GEELY_80VFengye:
			case AutoCanBusType.eCBT_OD_GEELY_Geometry_EX3:
			case AutoCanBusType.eCBT_OD_GEELY_PANDA_MINI:
			case AutoCanBusType.eCBT_OD_GEELY_EMGRAND_EV:
            case AutoCanBusType.eCBT_OD_GEELY_2021_DiHaoS:
            case AutoCanBusType.eCBT_OD_GEELY_2023_Geely_Star:
            case AutoCanBusType.eCBT_OD_GEELY_Geometry_A:
            case AutoCanBusType.eCBT_OD_GEELY_2024_Geely_Star:
				mBaseDecorder = new Decoder_Oudi_Geely(this);
				break;
            case AutoCanBusType.eCBT_OD_GEELY_18_BOYUE:
            case AutoCanBusType.eCBT_OD_GEELY_14_17_BoRui:
                mBaseDecorder = new Decoder_Oudi_Geely_BORUI(this);
                break;
			case AutoCanBusType.eCBT_OD_SHACMAN_M3000:
			case AutoCanBusType.eCBT_OD_SHACMAN_L5000:
			case AutoCanBusType.eCBT_OD_SHACMAN_M6000:
			case AutoCanBusType.eCBT_OD_SHACMAN_XUANDE_YI:
			case AutoCanBusType.eCBT_OD_SHACMAN_ZHIYUN_E2:
			case AutoCanBusType.eCBT_OD_SHACMAN_X5000:
				mBaseDecorder = new OD_Shacman_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_HEAVY_TRUCK_HOWO:
            case AutoCanBusType.eCBT_OD_HEAVY_TRUCK_SITRAK:
				mBaseDecorder = new OD_HeavyDuty_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_DONGFENG_580_370:
				mBaseDecorder = new DF_17_580_370Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_DONGFENG_FENGSHEN_AX7:
				mBaseDecorder = new DF_AX7_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_DONGFENG_YIJING_X5:
				mBaseDecorder = new DF_YJ_X5_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_BESTURN_E05:
				mBaseDecorder = new Bestune_Nat_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_BESTURN_B50:
				mBaseDecorder = new OD_Bestune_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_CHERY_ICECREAM:
			case AutoCanBusType.eCBT_OD_CHERY_TAOHUANXI:
				mBaseDecorder = new OD_Chery_Energy_Decoder(this);
				break;
            case AutoCanBusType.eCBT_OD_CHERY_19_StarSeek_Turbo:
            case AutoCanBusType.eCBT_OD_CHERY_19_JETOUR_X90:
                mBaseDecorder = new OD_Chery_jietu_DataDecoder(this);
                break;
            case AutoCanBusType.eCBT_OD_CHERY_20_21_KAIWING_Xuanjie:
                mBaseDecorder = new OD_Chery_Kaiyixuanjie_Decoder(this);
                break;
			case AutoCanBusType.eCBT_Rasie_RENAULT:
			case AutoCanBusType.eCBT_Rasie_RENAULT_mid:
			case AutoCanBusType.eCBT_Raise_RENAULT_15_cb_high:
			case AutoCanBusType.eCBT_Raise_RENAULT_15_cb_mid_low:
			case AutoCanBusType.eCBT_Rasie_RENAULT_0916:
			case AutoCanBusType.eCBT_Rasie_RENAULT_low:
			case AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L:
			case AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_M:
			case AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_H:
			case AutoCanBusType.eCBT_Raise_RENAULT_TK_CAPYUR:
			case AutoCanBusType.eCBT_Raise_RENAULT_TK_KADJAR_L:
			case AutoCanBusType.eCBT_Raise_RENAULT_TK_KADJAR_M:
			case AutoCanBusType.eCBT_Raise_RENAULT_TK_KADJAR_H:
			case AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_L:
			case AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_M:
			case AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_H:
			case AutoCanBusType.eCBT_Raise_RENAULT_TK_CLIO5_L_AUTO:
			case AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L_AUTO:
			case AutoCanBusType.eCBT_Rasie_RENAULT_low_AUTO:
			case AutoCanBusType.eCBT_Rasie_RENAULT_21_EXPERSS_LOGAN:
			case AutoCanBusType.eCBT_Rasie_RENAULT_22_DUSTER:
			case AutoCanBusType.eCBT_Rasie_RENAULT_22KADJAR_M:
			case AutoCanBusType.eCBT_Rasie_RENAULT_RUSSIA_UAZ:
			case AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_L:
			case AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_M:
			case AutoCanBusType.eCBT_Raise_RENAULT_22_DACIA_DUSTER_H:
			case AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE:
			case AutoCanBusType.eCBT_Raise_RENAULT_21_23_VESTA:
			case AutoCanBusType.eCBT_Rasie_RENAULT_mid_AUTO:
            case AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE_MID:
            case AutoCanBusType.eCBT_Raise_RENAULT_22_ZOE_HIGH:
            case AutoCanBusType.eCBT_Raise_RENAULT_16_Kadjar_LOW:
            case AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Low:
            case AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Mid:
            case AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_High:
            case AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Low_manual:
            case AutoCanBusType.eCBT_Raise_RENAULT_16_22KADJAR_L_Manual:
            case AutoCanBusType.eCBT_Raise_Smart_15_18Smart:
            case AutoCanBusType.eCBT_Raise_RENAULT_15_18_Smart:
            case AutoCanBusType.eCBT_Raise_RENAULT_14_22_Twingo:
            case AutoCanBusType.eCBT_Raise_RENAULT_MEGANE_L_Auto:
            case AutoCanBusType.eCBT_Raise_RENAULT_24_DUSTER_E_TECH_Low_Auto:
            case AutoCanBusType.eCBT_Raise_RENAULT_17_18Koleos_mid3:
            case AutoCanBusType.eCBT_Raise_RENAULT_16_18SM6_L:
            case AutoCanBusType.eCBT_Raise_RENAULT_16_18SM6_M:
            case AutoCanBusType.eCBT_Raise_RENAULT_16_18SM6_H:
            case AutoCanBusType.eCBT_Raise_RENAULT_16_18QM6_L:
            case AutoCanBusType.eCBT_Raise_RENAULT_16_18QM6_M:
            case AutoCanBusType.eCBT_Raise_RENAULT_16_18QM6_H:
            case AutoCanBusType.eCBT_Raise_RENAULT_20_24XM3_L:
            case AutoCanBusType.eCBT_Raise_RENAULT_20_24XM3_M:
            case AutoCanBusType.eCBT_Raise_RENAULT_20_24XM3_H:
            case AutoCanBusType.eCBT_Raise_RENAULT_21_25ARKANA_EV_L:
            case AutoCanBusType.eCBT_Raise_RENAULT_21_25ARKANA_EV_M:
            case AutoCanBusType.eCBT_Raise_RENAULT_21_25ARKANA_EV_H:
            case AutoCanBusType.eCBT_RAISE_NISSAN_24Townstar:
				mBaseDecorder = new Renault_Raise_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_RUICHI_23_EC75:
            case AutoCanBusType.eCBT_RAISE_RUICHI_25_EC75:
				mBaseDecorder = new RaiseRuichiDecoder(this);
				break;
            case AutoCanBusType.eCBT_RAISE_RUICHI_23_EC75_CUSTOM:
                mBaseDecorder = new RaiseRuichiCustomDecoder(this);
                break;
			case AutoCanBusType.eCBT_RAISE_FORD_FOCUS:
			case AutoCanBusType.ECBT_RAISE_FORD_17KUGA:
			case AutoCanBusType.ECBT_RAISE_FORD_19KUGA:
			case AutoCanBusType.eCBT_RAISE_FORD_19FOCUS:
			case AutoCanBusType.eCBT_RAISE_FORD_NO_TYPEDATA_PORT:
			case AutoCanBusType.eCBT_RAISE_FORD_FOCUS_PORT:
			case AutoCanBusType.eCBT_RAISE_FORD_1718YH_PORT:
			case AutoCanBusType.eCBT_RAISE_FORD_19JNZ_PORT:
			case AutoCanBusType.eCBT_RAISE_FORD_19LJ:
			case AutoCanBusType.eCBT_RAISE_FORD_TOURNEO:
			case AutoCanBusType.eCBT_RAISE_FORD_TXZ:
			case AutoCanBusType.eCBT_RAISE_FORD_YM_CD:
			case AutoCanBusType.eCBT_RAISE_FORD_F150:
			case AutoCanBusType.eCBT_RAISE_FORD_ALL:
			case AutoCanBusType.eCBT_RAISE_FORD_RJ:
			case AutoCanBusType.eCBT_RAISE_FORD_MondeoHybrid:
			case AutoCanBusType.eCBT_RAISE_FORD_20Escape:
			case AutoCanBusType.eCBT_RAISE_FORD_FIESTA:
			case AutoCanBusType.eCBT_RAISE_FORD_21TR:
			case AutoCanBusType.eCBT_RAISE_LINCOLN_17PILOT:
			case AutoCanBusType.eCBT_RAISE_LINCOLN_17MAINLAND:
			case AutoCanBusType.eCBT_RAISE_FORD_12F150:
			case AutoCanBusType.eCBT_RAISE_FORD_14MUSTANG:
			case AutoCanBusType.eCBT_RAISE_FORD_23Everest:
			case AutoCanBusType.eCBT_RAISE_FORD_17_20Ranger:
			case AutoCanBusType.eCBT_RAISE_FORD_22TRANSIT:
			case AutoCanBusType.eCBT_RAISE_FORD_KUGA_PUMA:
            case AutoCanBusType.eCBT_RAISE_FORD_2014_F250:
            case AutoCanBusType.eCBT_RAISE_FORD_2013_EXPEDITION:
            case AutoCanBusType.eCBT_RAISE_FORD_2024_MAVERICK:
            case AutoCanBusType.eCBT_RAISE_FORD_2010_Escape:
            case AutoCanBusType.eCBT_RAISE_FORD_2018_Transit_oversea:
            case AutoCanBusType.eCBT_RAISE_FORD_2023_Transit_oversea:
            case AutoCanBusType.eCBT_RAISE_FORD_2024_Ranger:
            case AutoCanBusType.eCBT_RAISE_FORD_2024_Explorers:
            case AutoCanBusType.eCBT_RAISE_FORD_2024_BRONCO:
            case AutoCanBusType.eCBT_RAISE_FORD_08Mustang:
				mBaseDecorder = new Decoder_Raise_Ford(this);
				break;
			case AutoCanBusType.eCBT_RAISE_14Peugeot408:
			case AutoCanBusType.eCBT_RAISE_19Peugeot408:
			case AutoCanBusType.eCBT_RAISE_16Peugeot308:
			case AutoCanBusType.eCBT_RAISE_Peugeot4008:
			case AutoCanBusType.eCBT_RAISE_Peugeot508L:
			case AutoCanBusType.eCBT_RAISE_Peugeot3008:
			case AutoCanBusType.eCBT_RAISE_Peugeot2008:
			case AutoCanBusType.eCBT_RAISE_shijia:
			case AutoCanBusType.eCBT_RAISE_C3XR:
            case AutoCanBusType.eCBT_RAISE_PeugeotRZC_C3_NoAIR:
			case AutoCanBusType.eCBT_RAISE_DS6:
			case AutoCanBusType.eCBT_RAISE_16DS6_high:
			case AutoCanBusType.eCBT_RAISE_DS5LS:
			case AutoCanBusType.eCBT_RAISE_301:
			case AutoCanBusType.eCBT_RAISE_C4L:
			case AutoCanBusType.eCBT_RAISE_PSA_BRAZIL_C4:
			case AutoCanBusType.eCBT_RAISE_Peugeot3008_Screen:
			case AutoCanBusType.eCBT_RAISE_Peugeot_TY_Citroen:
			case AutoCanBusType.eCBT_RAISE_Peugeot_407_CD:
			case AutoCanBusType.eCBT_RAISE_Peugeot_407:
			case AutoCanBusType.eCBT_RAISE_Peugeot_FuKang_ES600:
			case AutoCanBusType.eCBT_RAISE_Opel_22_CROSSLAND:
			case AutoCanBusType.eCBT_RAISE_Opel_22_COSRA_F:
			case AutoCanBusType.eCBT_RAISE_Opel_21_COMBO:
			case AutoCanBusType.eCBT_RAISE_Opel_22_MOKKA:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2013_C4L_NO_AIR:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2014_408_NO_AIR:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2022_ES600_NO_AIR:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2021_2023_C3:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2004_2013_207:
            case AutoCanBusType.eCBT_RAISE_Peugeot_19_C4L:
            case AutoCanBusType.eCBT_RAISE_Peugeot_10_16C5:
            case AutoCanBusType.eCBT_RAISE_Peugeot_10_18C4L:
            case AutoCanBusType.eCBT_RAISE_Peugeot_AIRCROSS:
            case AutoCanBusType.eCBT_RAISE_Peugeot_15_23Jumpy:
            case AutoCanBusType.eCBT_RAISE_Peugeot_16_Boxer:
            case AutoCanBusType.eCBT_RAISE_Peugeot_14_present_408:
            case AutoCanBusType.eCBT_RAISE_Peugeot_17_present_4008:
            case AutoCanBusType.eCBT_RAISE_Peugeot_17_22_5008:
            case AutoCanBusType.eCBT_RAISE_Peugeot_16_present_Boxer:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2015_present_C4:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2014_present_C4L_NOAIR:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2010_present_C5_NoScreen:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2009_present_DS3:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2012_present_DS4:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2015_present_Jumpy:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2004_2005_Xsara:
				mBaseDecorder = new Decoder_Raise_Peugeot(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_STANDARD);
				mPacketManager.setBaudrate(19200);
				if (SystemInfo.getInstance().hasCommonDecoder()) {
					avmDataDecoder = new RaiseAvmDataDecocer_Peugeot();
				}
				break;
            //睿志诚 标雪 保留原车屏
			case AutoCanBusType.eCBT_RAISE_Peugeot3008_Keep_L:
			case AutoCanBusType.eCBT_RAISE_Peugeot3008_Keep_M:
			case AutoCanBusType.eCBT_RAISE_Peugeot3008_Keep_H:
			case AutoCanBusType.eCBT_RAISE_PeugeotRZC_Keep_L:
			case AutoCanBusType.eCBT_RAISE_PeugeotRZC_Keep_M:
			case AutoCanBusType.eCBT_RAISE_PeugeotRZC_Keep_H:
            case AutoCanBusType.eCBT_RAISE_Peugeot_Belingo_H:
            case AutoCanBusType.eCBT_RAISE_Peugeot_Belingo_M:
            case AutoCanBusType.eCBT_RAISE_Peugeot_Belingo_L:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2007_2014_307:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2013_present_3008:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2015_MPVTepee:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2016_308:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2010_present_C5_KeepScreen:
            case AutoCanBusType.eCBT_RAISE_Peugeot_2012_present_C_Qaurtre:
				mBaseDecorder = new RaisePeugeot3008Decoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_STANDARD);
				mPacketManager.setBaudrate(19200);
				break;
			case AutoCanBusType.eCBT_XBS_NISSAN_08TEANA:
			case AutoCanBusType.eCBT_XBS_NISSAN_08TEANA_Vertical:
				mBaseDecorder = new XBSNissanTeanaDecoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P00:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P01:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P02:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P03:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P05:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P06:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P08:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P09:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P0A:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P0B:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P0C:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P0D:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P0E:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P0F:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P10:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P11:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P12:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P13:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P14:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P15:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P16:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P17:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P18:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P19:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P20:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P21:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P22:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P23:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P24:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_P_VERSO:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_COROLLA:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_360:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_18CAMRY:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_20RAV4:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_CHR_EV:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_13CROWN:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_PRADO_T:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P_CORRLLA:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P_PRADO:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P_RAV4:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P_RUIZHI:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P_CAMRY:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P_CRUISE:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P_RAV4_RF:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_P_16CAMRY:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_19AVALON:
			case AutoCanBusType.eCBT_RAISE_LEXUS_17NX200:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_18_H:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_18_21_H:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_21ASIANLION_H:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_H:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_LS430:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_ML:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_21_SIENNA:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_22_LandCruiser:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_22Highlander_T:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_05_09REIZ_L:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_05_09REIZ_H:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_20SIENTA:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_09_IS300C:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_LandCruiser:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_Prius_NOHOST:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_Prius_HOST:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_23_VOXY_Low:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_Veloz:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_23_YarisCross:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_22_23_Voxy:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_24_Camry:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_P_Prous:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_P_16Prous:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_23_Granvia:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_17_Alpharo:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_22_CorollaCross:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_24_Prado:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_13_Venza:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_20_Tacoma:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_1_REIZs:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_1_LEXUS:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_2022_Corolla_cross_hybrid:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_2022_Corolla_sedan:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_2006_LEXUS_IS_LOW:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_2006_LEXUS_IS_HIGH:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_06_12_ES_LOW:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_06_12_ES_HIGH:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_02_09_Proda_LOW:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_02_09_Proda_HIGH:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_09_LEXUS_RX_LOW:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_09_LEXUS_RX_HIGH:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_05_09_REIZ_LOW:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_05_09_REIZ_HIGH:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_LC100_LOW:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_LC100_HIGH:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_LS460_LOW:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_LS460_HIGH:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_22LUFANG:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_2016_Prius_Auto_AC:
			case AutoCanBusType.eCBT_RAISE_TOYOTA_22_Alpharo:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_Alpharo35:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_2021_Tacoma_P_Manul:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_2021_Tacoma_P_Auto:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_2024_Majesty_P_Auto:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_Alpharo_30_P:
            case AutoCanBusType.eCBT_RAISE_TOYOTA_Alpharo_20_P:
				mBaseDecorder = new Decoder_Raise_Toyota(this);
				break;
			case AutoCanBusType.eCBT_RAISE_PERODUA:
				mBaseDecorder = new RaisePeroduaDecoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_ZOTYE_T300:
			case AutoCanBusType.eCBT_RAISE_ZOTYE_T500:
			case AutoCanBusType.eCBT_RAISE_ZOTYE_T600:
			case AutoCanBusType.eCBT_RAISE_ZOTYE_DM_X5:
			case AutoCanBusType.eCBT_RAISE_ZOTYE_SR9:
			case AutoCanBusType.eCBT_RAISE_ZOTYE_17SR7:
			case AutoCanBusType.eCBT_RAISE_YEMA_BOJUN:
			case AutoCanBusType.eCBT_RAISE_ZOTYE_E200:
			case AutoCanBusType.eCBT_RAISE_15LANDROVER_HI:
			case AutoCanBusType.eCBT_RAISE_12LANDROVER:
			case AutoCanBusType.eCBT_RAISE_LETIN_MG:
				mBaseDecorder = new RaiseZotyeDecoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_19_Discovery_Sport:
			case AutoCanBusType.eCBT_RAISE_04_Discovery:
				mBaseDecorder = new RaiseLandroverDecoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_SSANGYONG_15TIV:
				mBaseDecorder = new RaiseSsangyongDecoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_HONGQI_20H5:
			case AutoCanBusType.eCBT_RAISE_HONGQI_20H5_M:
			case AutoCanBusType.eCBT_RAISE_HONGQI_20H5_H:
				mBaseDecorder = new RaiseHongqiDecoder(this);
				break;
			case AutoCanBusType.eCBT_XBS_HONDA_YAGE8:
				mBaseDecorder = new XBSHondaYage8Decoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_2E_STANDARD);
				break;
			case AutoCanBusType.eCBT_XBS_HONDA_YAGE9:
            case AutoCanBusType.eCBT_XBS_HONDA_YAGE9_84:
				mBaseDecorder = new XBSHondaYage9Decoder(this);
				break;
			case AutoCanBusType.eCBT_XBS_HYUNDAI_K5:
			case AutoCanBusType.eCBT_XBS_HYUNDAI_MISTRA:
				mBaseDecorder = new XBS_KIA_K5_Decoder(this);
				break;
            case AutoCanBusType.eCBT_XBS_VW_MQB:
                mBaseDecorder = new Decoder_XBS_VW_MQB(this);
                break;
			case AutoCanBusType.eCBT_XBS_HONDA_YAGE9_20:
				mBaseDecorder = new XBSHondaYage9_20Decoder(this);
				break;
			case AutoCanBusType.eCBT_XBS_HONDA_YAGE9_24:
				mBaseDecorder = new XBSHondaYage9_24Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_DF_18k580:
			case AutoCanBusType.eCBT_RAISE_DF_ALL:
			case AutoCanBusType.eCBT_RAISE_BRILLIANCE_03:
			case AutoCanBusType.eCBT_RAISE_DF_19EV3:
			case AutoCanBusType.eCBT_RAISE_DF_18E400:
			case AutoCanBusType.eCBT_RAISE_Isuzu_Mux:
			case AutoCanBusType.eCBT_RAISE_Isuzu_QL:
			case AutoCanBusType.eCBT_RAISE_Isuzu_QL_TAGA:
			case AutoCanBusType.eCBT_RAISE_DF_S560_L:
			case AutoCanBusType.eCBT_RAISE_DF_21_580:
			case AutoCanBusType.eCBT_RAISE_DF_21_500:
			case AutoCanBusType.eCBT_RAISE_DF_22_S560:
			case AutoCanBusType.eCBT_RAISE_DF_19_E3:
			case AutoCanBusType.eCBT_RAISE_DF_20_580Pro:
			case AutoCanBusType.eCBT_RAISE_DF_22YI:
			case AutoCanBusType.eCBT_RAISE_DF_22YUHU:
			case AutoCanBusType.eCBT_RAISE_DF_18_S560_ChangeModel:
            case AutoCanBusType.eCBT_RAISE_DF_24MUX:
				mBaseDecorder = new DF_18k580Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_GS4_18_PORT:    //18款传祺GS4
			case AutoCanBusType.eCBT_RAISE_GA4_18_PORT:    //18款传祺GA4
			case AutoCanBusType.eCBT_RAISE_GE3_18_PORT:    //18款传祺GE3
			case AutoCanBusType.eCBT_RAISE_GS4_18_MIXED_PORT:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_15_17_GS4:
				mBaseDecorder = new GS_RaiseDataDecorder_Port(this);
				break;
			case AutoCanBusType.eCBT_RAISE_Mazda_XC:
			case AutoCanBusType.eCBT_RAISE_Mazda_15M6:
			case AutoCanBusType.eCBT_RAISE_BRILLIANCE_02:
			case AutoCanBusType.eCBT_RAISE_BESTURN_02:
			case AutoCanBusType.eCBT_RAISE_GEELY_GlobalHawkGC7://吉利全球鹰，用此协议空调方控
			case AutoCanBusType.eCBT_RAISE_HM_16M6://16款海马M6,（四）
			case AutoCanBusType.eCBT_RAISE_Mazda_08_RX8:
			case AutoCanBusType.eCBT_RAISE_Mazda_ABROAD3:
				mBaseDecorder = new Mazda_RaiseDataDecorder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_AND_FC);
				mPacketManager.setBaudrate(19200);
				break;
			case AutoCanBusType.eCBT_RAISE_venucia_R01:
			case AutoCanBusType.eCBT_RAISE_venucia_R02:
			case AutoCanBusType.eCBT_RAISE_venucia_R03:
			case AutoCanBusType.eCBT_RAISE_venucia_18T70:
			case AutoCanBusType.eCBT_RAISE_venucia_20T60:
			case AutoCanBusType.eCBT_RAISE_venucia_20T70:
			case AutoCanBusType.eCBT_RAISE_venucia_21T90:
			case AutoCanBusType.eCBT_RAISE_venucia_18T90:
				mBaseDecorder = new Venucia_Raise_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XBS_MDO:
				mBaseDecorder = new XBSMondeo_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_ROEWE_RX5_PORT:
			case AutoCanBusType.eCBT_RAISE_MGZS_PORT:
            case AutoCanBusType.eCBT_RAISE_MG_16_18RX5_P_Auto:
				mBaseDecorder = new Roewe_Raise_DataDecorder_Port(this);
				break;
			case AutoCanBusType.eCBT_RAISE_ROEWE01:
			case AutoCanBusType.eCBT_RAISE_ROEWE03:
			case AutoCanBusType.eCBT_RAISE_ROEWE04:
			case AutoCanBusType.eCBT_RAISE_ROEWE05:
			case AutoCanBusType.eCBT_RAISE_MG01:
			case AutoCanBusType.eCBT_RAISE_MG_15RT:
			case AutoCanBusType.eCBT_RAISE_MG_16RT:
			case AutoCanBusType.eCBT_RAISE_19ROEWE_RX8:
			case AutoCanBusType.eCBT_RAISE_20MG_ZS:
			case AutoCanBusType.eCBT_RAISE_MG_19MG6:
			case AutoCanBusType.eCBT_RAISE_MG_17MG3:
			case AutoCanBusType.eCBT_RAISE_19MG_HS:
			case AutoCanBusType.eCBT_RAISE_19MG_EZS:
			case AutoCanBusType.eCBT_RAISE_19ROEWE_i5:
			case AutoCanBusType.eCBT_RAISE_19ROEWE_i6:
			case AutoCanBusType.eCBT_RAISE_17ROEWE_Ei6:
			case AutoCanBusType.eCBT_RAISE_18ROEWE_RX8_HI:
			case AutoCanBusType.eCBT_RAISE_ROEWE_20RX5:
			case AutoCanBusType.eCBT_RAISE_MG_21MG5:
			case AutoCanBusType.eCBT_RAISE_ROEWE_21I5:
            case AutoCanBusType.eCBT_RAISE_ROEWE_23I5:
            case AutoCanBusType.eCBT_RAISE_ROEWE_23RX5:
            case AutoCanBusType.eCBT_RAISE_ROEWE_20RX5_Plus:
            case AutoCanBusType.eCBT_RAISE_MG_MG5_YouthLuxury:
            case AutoCanBusType.eCBT_RAISE_MG_MG_23HSTW:
            case AutoCanBusType.eCBT_RAISE_MG_25MG5:
            case AutoCanBusType.eCBT_RAISE_MG_17GS:
            case AutoCanBusType.eCBT_RAISE_MG_19EZS_Pure_Electric_EPro:
				mBaseDecorder = new Roewe_Raise_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_ROEWE02:
				mBaseDecorder = new Roewe_Raise_DataDecorder_2(this);
				break;
			case AutoCanBusType.eCBT_RAISE_BRILLIANCE_01:
			case AutoCanBusType.eCBT_RAISE_BRILLIANCE_04:
			case AutoCanBusType.eCBT_RAISE_BRILLIANCE_05:
			case AutoCanBusType.eCBT_RAISE_BRILLIANCE_06:
				mBaseDecorder = new Brilliance_Raise_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XBS_BNBN:
				mBaseDecorder = new XBSBNBN_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XBS_JEEP_01:
			case AutoCanBusType.eCBT_XBS_JEEP_02:
			case AutoCanBusType.eCBT_XBS_JEEP_03:
			case AutoCanBusType.eCBT_XBS_JEEP_04:
				mBaseDecorder = new XBSJeepDecorder(this);
				break;
			case AutoCanBusType.eCBT_XBS_Mazda_M6:
			case AutoCanBusType.eCBT_XBS_Mazda_M6_Vertical:
				mBaseDecorder = new MazdaM6_XBSDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XBS_Mazda:
			case AutoCanBusType.eCBT_XBS_Mazda_ATENZA:
				mBaseDecorder = new Mazda_XBSDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XBS_BENZ_B200:
				mBaseDecorder = new XBS_BenzDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_BNR_CHANGAN_CS75L_SDAIR:
			case AutoCanBusType.eCBT_BNR_CHANGAN_CS75M_AUTOAIR:
			case AutoCanBusType.eCBT_BNR_CHANGAN_CS75H_AUTOAIR_RIGHTVIDIO:
			case AutoCanBusType.eCBT_BNR_CHANGAN_CS75L_SDAIR_360:
			case AutoCanBusType.eCBT_BNR_CHANGAN_CS75_2017:
			case AutoCanBusType.eCBT_BNR_CHANGAN_CS35_2017:
			case AutoCanBusType.eCBT_BNR_CHANGAN_CX70:
				mBaseDecorder = new BNR_ChangAnDecoder(this);
				break;
			case AutoCanBusType.eCBT_MAZDA_02:
				mBaseDecorder = new MazdaNoneComDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_BNR_FORD:
				mBaseDecorder = new Decoder_BNR_Ford(this);
				break;
			case AutoCanBusType.eCBT_BNR_BAOJUN:
				mBaseDecorder = new BNR_BaoJun_Decoder(this);
				break;
			case AutoCanBusType.eCBT_BNR_CHERY_ARRIZO:
				mBaseDecorder = new BNR_Chery_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_AUDI_A4_LOW:
			case AutoCanBusType.eCBT_HW_AUDI_A4_HIGH:
			case AutoCanBusType.eCBT_HW_AUDI_Q3:
			case AutoCanBusType.eCBT_HW_AUDI_Q5_LOW:
			case AutoCanBusType.eCBT_HW_AUDI_Q5_HIGH:
            case AutoCanBusType.eCBT_HW_AUDI_A3:
            case AutoCanBusType.eCBT_HW_AUDI_A6:
            case AutoCanBusType.eCBT_HW_AUDI_TT:
				mBaseDecorder = new AudiDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_BENZ_WEITING:
				mBaseDecorder = new HWBenzWeitingDecoder(this);
				break;
			case AutoCanBusType.eCBT_RSW_BYD_HONDA_YG7:
				mBaseDecorder = new RSWHondaYG7Decoder(this);
				break;
			case AutoCanBusType.eCBT_HCY_BYD_QJR:
			case AutoCanBusType.eCBT_HCY_BYD_E6:
			case AutoCanBusType.eCBT_HCY_BYD_Song:
			case AutoCanBusType.eCBT_HCY_BYD_360:
				mBaseDecorder = new HCYBYDQuanDecoder(this);
				break;
			case AutoCanBusType.eCBT_HCY_BYD_SR_LOW:
				mBaseDecorder = new HCYBYD_SR_LOW_Decoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_AND_FC);
				mPacketManager.setBaudrate(19200);
				break;
			case AutoCanBusType.eCBT_HCY_BYD_S6_LOW:
				//售后 20200724  1、比亚迪S6  旧盒子 FD 开头的协议 比特率是19200 。校验码是单字节，校验码规则同睿志诚 标致。
				mBaseDecorder = new HCYBYD_S6_Decoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_STANDARD);
				mPacketManager.setBaudrate(19200);
				break;
			case AutoCanBusType.OD_NAZHIJIE:
				mBaseDecorder = new OD_NZJ_DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_MITSUBISHI_OLD:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2007_GALANT:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2021_OLD:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2022_OLD:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2023_TRITON:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2023_XPANDER:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2011_PAJERO:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2021_OLD_P:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2017_PAJERO:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2023_PAJERO:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2023_TRITON_H:
			case AutoCanBusType.eCBT_HW_MITSUBISHI_2022_XPANDER:
            case AutoCanBusType.eCBT_HW_MITSUBISHI_2024_Xforce:
            case AutoCanBusType.eCBT_HW_MITSUBISHI_2018_Space:
				mBaseDecorder = new HW_MitsubishiOLDDecoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_MITSUBISHI_18PJL:
			case AutoCanBusType.eCBT_RAISE_MITSUBISHI_18YG:
			case AutoCanBusType.eCBT_RAISE_MITSUBISHI_19OLD:
			case AutoCanBusType.eCBT_RAISE_MITSUBISHI_19YG_TW:
			case AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_SPORT:
			case AutoCanBusType.eCBT_RAISE_MITSUBISHI_20PJL_JC:
			case AutoCanBusType.eCBT_RAISE_MITSUBISHI_22PJL_IMPORT:
			case AutoCanBusType.eCBT_RAISE_MITSUBISHI_08Lancer:
            case AutoCanBusType.eCBT_RAISE_MITSUBISHI_2023_Eclipse_Cross_PHEV:
            case AutoCanBusType.eCBT_RAISE_MITSUBISHI_19OLD_SingleHVAC:
            case AutoCanBusType.eCBT_RAISE_MITSUBISHI_22PJL_IMPORT_SingleHVAC:
            case AutoCanBusType.eCBT_RAISE_MITSUBISHI_20Outlander_Single:
            case AutoCanBusType.eCBT_RAISE_MITSUBISHI_20Outlander_Dual:
            case AutoCanBusType.eCBT_RAISE_MITSUBISHI_2024XPander:
				mBaseDecorder = new RaiseMitsubishiDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_CHANG_AN_OS_A800:
			case AutoCanBusType.eCBT_HW_CHANG_AN_CS55_MID:
			case AutoCanBusType.eCBT_HW_CHANG_AN_COS1_H:
			case AutoCanBusType.eCBT_HW_CHANG_AN_COS1_L:
			case AutoCanBusType.eCBT_HW_CHANG_AN_OSX7_H:
			case AutoCanBusType.eCBT_HW_CHANG_AN_OSX7_M:
			case AutoCanBusType.eCBT_HW_CHANG_AN_CS35PLUS:
				mBaseDecorder = new HW_ChangAn_A800_CS55(this);
				break;
			case AutoCanBusType.eCBT_OD_DATONG_G10:
				mBaseDecorder = new OudiDatongG10Decoder(this);
				break;
			case AutoCanBusType.eCBT_RSW_MAZDA:
				mBaseDecorder = new RSW_Mazda_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RSW_BYD_YUAN:
				mBaseDecorder = new RSW_BYD_YUAN_Decoder(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_BENZ:
				mBaseDecorder = new Luzheng_Benz_Decoder(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_SMART:
				mBaseDecorder = new Luzheng_Smart_Decoder(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_VITO:
			case AutoCanBusType.eCBT_Luzheng_B200:
				mBaseDecorder = new Luzheng_Benz_B200Decoder(this);
				break;
            case AutoCanBusType.eCBT_Luzheng_C200:
                mBaseDecorder = new Luzheng_Benz_C200Decoder(this);
                break;
			case AutoCanBusType.eCBT_Luzheng_BMW:
				mBaseDecorder = new Luzheng_Bmw_Decoder(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_PORSCHE:
				mBaseDecorder = new Luzheng_Porsche_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_PORSCHE:
				mBaseDecorder = new OD_Porsche_Decoder(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_PORSCHE_911:
			case AutoCanBusType.eCBT_Luzheng_PORSCHE_Universal:
				mBaseDecorder = new Luzheng_Porsche_911_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XBS_HAVAL_H6_COUPLE:
				mBaseDecorder = new XBS_HAVAL_Decoder(this);
				break;
			case AutoCanBusType.eCBT_BNR_VM:
			case AutoCanBusType.eCBT_BNR_VM_MT:
				mBaseDecorder = new Decoder_Bnr_VM(this);
				break;
			case AutoCanBusType.eCBT_BNR_VM_GOLF7:
				mBaseDecorder = new Decoder_Bnr_MQB(this);
				break;
			case AutoCanBusType.eCBT_BNR_GS_ALL:
				mBaseDecorder = new GS_BNRDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SONATA8:
			case AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX5_M:
			case AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_KX7:
			case AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_SLTL:
			case AutoCanBusType.eCBT_BNR_HYUNDAI_KIA_MODERN_COMMON:
				mBaseDecorder = new Sonata8DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_BNR_JAC_S2_S3:
				mBaseDecorder = new BNR_Decoder_JAC(this);
				break;
			case AutoCanBusType.eCBT_BNR_JMC_NS:
			case AutoCanBusType.eCBT_BNR_JMC_NS_360:
				mBaseDecorder = new Decoder_BNR_JMC(this);
				break;
			case AutoCanBusType.eCBT_BNR_RX5_I6:
			case AutoCanBusType.eCBT_BNR_ROEWE_550_360:
				mBaseDecorder = new Roewe_Bnr_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_BNR_MG_ZS_GS:
				mBaseDecorder = new Bnr_Mg_Decorder(this);
				break;
			case AutoCanBusType.eCBT_BNR_ZOTYE_SR7:
			case AutoCanBusType.eCBT_BNR_ZOTYE_T600:
				mBaseDecorder = new BnrZotyeDecoder(this);
				break;
			case AutoCanBusType.eCBT_BNR_GM_00: // 新君威
			case AutoCanBusType.eCBT_BNR_GM_01: // 新科鲁兹
			case AutoCanBusType.eCBT_BNR_GM_02: // 老迈锐宝低配 昂科拉低配 老科鲁兹
			case AutoCanBusType.eCBT_BNR_GM_03: // 老迈锐宝高配
			case AutoCanBusType.eCBT_BNR_GM_04: // 老君威低配
			case AutoCanBusType.eCBT_BNR_GM_05: // 老君威高配
			case AutoCanBusType.eCBT_BNR_GM_06: // 凯迪拉克 SRX 低配
			case AutoCanBusType.eCBT_BNR_GM_07: // 凯迪拉克 SRX 高配
			case AutoCanBusType.eCBT_BNR_GM_08: // 新英朗低配
			case AutoCanBusType.eCBT_BNR_GM_09: // 新英朗高配
			case AutoCanBusType.eCBT_BNR_GM_0A: // 新 GL8 ES 低配
			case AutoCanBusType.eCBT_BNR_GM_0B: // 新 GL8 ES 高配
			case AutoCanBusType.eCBT_BNR_GM_0C: // 威朗低配
			case AutoCanBusType.eCBT_BNR_GM_0D: // 威朗高配
			case AutoCanBusType.eCBT_BNR_GM_0E: //老英朗低配
			case AutoCanBusType.eCBT_BNR_GM_0F: // 老英朗高配
			case AutoCanBusType.eCBT_BNR_GM_10: //凯迪拉克 CTS 低配
			case AutoCanBusType.eCBT_BNR_GM_11: // 凯迪拉克 CTS 高配
			case AutoCanBusType.eCBT_BNR_GM_12: // 迈瑞宝 XL 低配
			case AutoCanBusType.eCBT_BNR_GM_13: // 迈瑞宝 XL 高配
			case AutoCanBusType.eCBT_BNR_GM_14: // 新君越低配
			case AutoCanBusType.eCBT_BNR_GM_15: // 新君越高配
			case AutoCanBusType.eCBT_BNR_GM_16: // 老君越低配
			case AutoCanBusType.eCBT_BNR_GM_17: // 老君越高配
			case AutoCanBusType.eCBT_BNR_GM_40: // 老迈瑞宝顶配
			case AutoCanBusType.eCBT_BNR_GM_41: // 新科鲁兹顶配
			case AutoCanBusType.eCBT_BNR_GM_XX01: // 科帕奇
			case AutoCanBusType.eCBT_BNR_GM_19:
			case AutoCanBusType.eCBT_BNR_GM_18:
				mBaseDecorder = new Decoder_Bnr_GM(this);
				break;
			case AutoCanBusType.eCBT_BNR_TOYOTA_01:
			case AutoCanBusType.eCBT_BNR_TOYOTA_02:
			case AutoCanBusType.eCBT_BNR_TOYOTA_03:
			case AutoCanBusType.eCBT_BNR_TOYOTA_04:
			case AutoCanBusType.eCBT_BNR_TOYOTA_05:
			case AutoCanBusType.eCBT_BNR_TOYOTA_06:
			case AutoCanBusType.eCBT_BNR_TOYOTA_07:
			case AutoCanBusType.eCBT_BNR_TOYOTA_08:
			case AutoCanBusType.eCBT_BNR_TOYOTA_09:
			case AutoCanBusType.eCBT_BNR_TOYOTA_10:
			case AutoCanBusType.eCBT_BNR_TOYOTA_11:
			case AutoCanBusType.eCBT_BNR_TOYOTA_12:
			case AutoCanBusType.eCBT_BNR_TOYOTA_13:
			case AutoCanBusType.eCBT_BNR_TOYOTA_14:
			case AutoCanBusType.eCBT_BNR_TOYOTA_15:
			case AutoCanBusType.eCBT_BNR_TOYOTA_16:
			case AutoCanBusType.eCBT_BNR_TOYOTA_17:
			case AutoCanBusType.eCBT_BNR_TOYOTA_18:
			case AutoCanBusType.eCBT_BNR_TOYOTA_19:
			case AutoCanBusType.eCBT_BNR_TOYOTA_20:
				mBaseDecorder = new Decoder_bnr_Toyota(this);
				break;
			case AutoCanBusType.eCBT_BNR_TOYOTA_21:
			case AutoCanBusType.eCBT_BNR_TOYOTA_22:
				mBaseDecorder = new Decoder_bnr_ToyotaHG(this);
				break;
			case AutoCanBusType.eCBT_BNR_TOYOTA_23:
			case AutoCanBusType.eCBT_BNR_TOYOTA_24:
			case AutoCanBusType.eCBT_BNR_TOYOTA_25:
			case AutoCanBusType.eCBT_BNR_TOYOTA_26:
			case AutoCanBusType.eCBT_BNR_TOYOTA_27:
			case AutoCanBusType.eCBT_BNR_TOYOTA_28:
			case AutoCanBusType.eCBT_BNR_TOYOTA_29:
			case AutoCanBusType.eCBT_BNR_TOYOTA_30:
			case AutoCanBusType.eCBT_BNR_TOYOTA_31:
			case AutoCanBusType.eCBT_BNR_TOYOTA_32:
			case AutoCanBusType.eCBT_BNR_TOYOTA_33:
			case AutoCanBusType.eCBT_BNR_TOYOTA_23_NOCD:
			case AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_LOW:
			case AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_MID:
			case AutoCanBusType.eCBT_BNR_TOYOTA_12CROWN_LAND_HIGH:
				mBaseDecorder = new Decoder_bnr_Toyota12HG(this);
				break;
			case AutoCanBusType.eCBT_RAISE_BENZ_WEITING:
			case AutoCanBusType.eCBT_RAISE_BENZ_ML:
			case AutoCanBusType.eCBT_RAISE_BENZ_1:
			case AutoCanBusType.eCBT_RAISE_BENZ_2:
			case AutoCanBusType.eCBT_RAISE_BENZ_3:
			case AutoCanBusType.eCBT_RAISE_BENZ_18WEITING:
			case AutoCanBusType.eCBT_RAISE_BENZ_11_13_C:
			case AutoCanBusType.eCBT_RAISE_BENZ_2011_SLK200:
			case AutoCanBusType.eCBT_RAISE_BENZ_2010_E260:
			case AutoCanBusType.eCBT_RAISE_BENZ_2006_CLK:
			case AutoCanBusType.eCBT_RAISE_BENZ_05_07_C:
			case AutoCanBusType.eCBT_RAISE_BENZ_22_23_SPRINTER:
			case AutoCanBusType.eCBT_RAISE_BENZ_2015_C150:
            case AutoCanBusType.eCBT_RAISE_BENZ_12GLK300_09GLK350:
            case AutoCanBusType.eCBT_RAISE_BENZ_2010_S350:
            case AutoCanBusType.eCBT_RAISE_BENZ_2009_E260:
            case AutoCanBusType.eCBT_RAISE_BENZ_2017_GLA200:
            case AutoCanBusType.eCBT_RAISE_BENZ_2017_C180:
            case AutoCanBusType.eCBT_RAISE_BENZ_2017_GLE43:
            case AutoCanBusType.eCBT_RAISE_BENZ_2008_S300:
            case AutoCanBusType.eCBT_RAISE_BENZ_2007_S500:
            case AutoCanBusType.eCBT_RAISE_BENZ_24WEITING:
				mBaseDecorder = new RaiseBenzDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_NAZHIJIE_U6:
				mBaseDecorder = new RaiseJMCDataDecoder(this);
				break;
			case AutoCanBusType.OD_JMC_MUYOUXIA:
            case AutoCanBusType.eCBT_OD_JMC_Lingtuo:
				mBaseDecorder = new OD_JMC_MuyouxiaDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_JMC_JianglingYi:
				mBaseDecorder = new OD_JMC_Energy(this);
				break;
			case AutoCanBusType.eCBT_OD_JMC_KAIYUN_L:
			case AutoCanBusType.eCBT_OD_JMC_KAIYUN_H:
            case AutoCanBusType.eCBT_OD_JMC_23_dadao:
				mBaseDecorder = new OD_JMC_KAIYUN(this);
				break;
			case AutoCanBusType.eCBT_OD_NISSAN_XY:
				mBaseDecorder = new OD_NissanDecoder(this);
				break;
			case AutoCanBusType.eCBT_CYT_HONDA_YAGE7:
			case AutoCanBusType.eCBT_CYT_HONDA_YAGE8:
            case AutoCanBusType.eCBT_CYT_HONDA_YAGE7_Right_peptide:
				mBaseDecorder = new Cyt_Honda_Decoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_2E_STANDARD);
				break;
			case AutoCanBusType.eCBT_CYT_BYD_S6_L:
			case AutoCanBusType.eCBT_CYT_BYD_S6_H:
				mBaseDecorder = new Cyt_Byd_Decoder(this);
				break;
			case AutoCanBusType.eCBT_CYT_SUBARU_FORESTER_L:
			case AutoCanBusType.eCBT_CYT_SUBARU_FORESTER_H:
				mBaseDecorder = new Cyt_Subaru_Decoder(this);
				break;
			case AutoCanBusType.eCBT_CYT_FORD_MUSTANG_L:
			case AutoCanBusType.eCBT_CYT_FORD_MUSTANG_H:
			case AutoCanBusType.eCBT_CYT_FORD_MUSTANG_RIGHT_H:
			case AutoCanBusType.eCBT_CYT_FORD_MUSTANG_RIGHT_L:
			case AutoCanBusType.eCBT_CYT_FORD_F150:
				mBaseDecorder = new Cyt_Ford_Decoder(this);
				mPacketManager.setBaudrate(19200);
				mPacketManager.setPacketType(PacketManager.HEAD_NONE);
				break;
			case AutoCanBusType.eCBT_RAISE_MITSUBISHI_OUTLANDER_L:
			case AutoCanBusType.eCBT_RAISE_MITSUBISHI_OUTLANDER_H:
				mBaseDecorder = new Cyt_Mitsubishi_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_SHACMAN_DELONG_G2:
				mBaseDecorder = new RaiseShacmanDecoder(this);
				break;
			case AutoCanBusType.eCBT_BNR_HAVAL_H6:
			case AutoCanBusType.eCBT_BNR_HAVAL_H9:
			case AutoCanBusType.eCBT_BNR_HAVAL_H8:
				mBaseDecorder = new BNR_HAVAL_Decoder(this);
				break;
			case AutoCanBusType.eCBT_BNR_MAZDA:
				mBaseDecorder = new BNR_Mazda_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XFY_ZHONGHUA_V3:
			case AutoCanBusType.eCBT_XFY_ZHONGHUA_V3_H:
			case AutoCanBusType.eCBT_XFY_ZHONGHUA_V6:
				mBaseDecorder = new XFY_Zhonghua_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RSW_BYD_FULLY_COMPATIBLE:
			case AutoCanBusType.eCBT_RSW_BYD_S7:
			case AutoCanBusType.eCBT_RSW_BYD_M6_G6:
			case AutoCanBusType.eCBT_RSW_BYD_HONDA_YG7_NEW:
            case AutoCanBusType.eCBT_RSW_BYD_E1:
				mBaseDecorder = new RSW_BYD_Fully_Compatible_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XBS_NISSAN_17TULE:
				mBaseDecorder = new XBS_NISSAN_TULE_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_BAIC_19EC5:
			case AutoCanBusType.eCBT_RAISE_BAIC_17EC180:
			case AutoCanBusType.eCBT_RAISE_BAIC_18EU5:
			case AutoCanBusType.eCBT_RAISE_BAIC_18SAAB_D50:
			case AutoCanBusType.eCBT_RAISE_BAIC_20_BJX3:
			case AutoCanBusType.eCBT_RAISE_BAIC_20EU5:
				mBaseDecorder = new BAIC_RaiseEC5Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_FIAT_16F:
			case AutoCanBusType.eCBT_HW_FIAT_16D:
			case AutoCanBusType.eCBT_HW_FIAT_16A:
			case AutoCanBusType.eCBT_HW_FIAT_18A:
			case AutoCanBusType.eCBT_HW_FIAT_19A:
			case AutoCanBusType.eCBT_HW_FIAT_13_500L:
			case AutoCanBusType.eCBT_HW_FIAT_19_500L:
			case AutoCanBusType.eCBT_HW_FIAT_17_Panda:
			case AutoCanBusType.eCBT_HW_FIAT_09_Linea:
			case AutoCanBusType.eCBT_HW_FIAT_18D_LOW:
			case AutoCanBusType.eCBT_HW_FIAT_11500:
			case AutoCanBusType.eCBT_HW_Stelvio_17:
			case AutoCanBusType.eCBT_HW_FIAT_19_Toro_H:
			case AutoCanBusType.eCBT_HW_FIAT_19_Toro_L:
			case AutoCanBusType.eCBT_HW_FIAT_20_500X_H:
			case AutoCanBusType.eCBT_HW_FIAT_20_500X_L:
            case AutoCanBusType.eCBT_HW_FIAT_Brazil_Fully_Compatible:
            case AutoCanBusType.eCBT_HW_JEEP_16_21Regegade:
            case AutoCanBusType.eCBT_HW_JEEP_22_24Regegade:
            case AutoCanBusType.eCBT_HW_JEEP_16_21Compass:
            case AutoCanBusType.eCBT_HW_JEEP_22_24Compass:
            case AutoCanBusType.eCBT_HW_Alfa_Romeo_04_11_Giulietta_H:
            case AutoCanBusType.eCBT_HW_Alfa_Romeo_04_11_Giulietta_M:
            case AutoCanBusType.eCBT_HW_Alfa_Romeo_04_11_Giulietta_L:
            case AutoCanBusType.eCBT_HW_Alfa_Romeo_23_24_Stelvio_H:
            case AutoCanBusType.eCBT_HW_Alfa_Romeo_23_24_Stelvio_L:
            case AutoCanBusType.eCBT_HW_Alfa_Romeo_23_24_Stelvio_M:
            case AutoCanBusType.eCBT_HW_FIAT_DB:
				mBaseDecorder = new FiatQDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_XBS_KIA_IX35_P:
				mBaseDecorder = new XBS_kia_Decoder(this);
				break;
			case AutoCanBusType.eCBT_BNR_DENG_FENG:
				mBaseDecorder = new BNR_DongFeng_Decoder(this);
				break;
			case AutoCanBusType.eCBT_BNR_PEUGEOT:
				mBaseDecorder = new BNR_Peugeot_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_Mazda_CX5:
			case AutoCanBusType.eCBT_RAISE_20Mazda3:
			case AutoCanBusType.eCBT_RAISE_Mazda_CX4:
			case AutoCanBusType.eCBT_RAISE_Mazda_20Atenza:
			case AutoCanBusType.eCBT_RAISE_Mazda_20Atenza_HI:
			case AutoCanBusType.eCBT_RAISE_Mazda_CX30:
            case AutoCanBusType.eCBT_RAISE_Mazda_CX9:
				mBaseDecorder = new RaiseMazdaCX5Decoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_NISSAN_TENNA_LO:
			case AutoCanBusType.eCBT_DJ_NISSAN_TENNA_HI:
            case AutoCanBusType.eCBT_DJ_NISSAN_TENNA_LO_NOAIR:
				mBaseDecorder = new DogenTennaDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_UNIVERSAL:
				mBaseDecorder = new OD_Universal_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_BMW1_F20:
			case AutoCanBusType.eCBT_HW_BMW3_F35:
				mBaseDecorder = new HW_Bmw_Decorder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_NONE:
				mBaseDecorder = new DefaultDecorder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_SWM_G01:
			case AutoCanBusType.eCBT_RAISE_WEICHAI_U70:
			case AutoCanBusType.eCBT_RAISE_SWM_19G01:
			case AutoCanBusType.eCBT_RAISE_SWM_21G01:
			case AutoCanBusType.eCBT_RAISE_SWM_22G01:
			case AutoCanBusType.eCBT_RAISE_SWM_P_22G05:
            case AutoCanBusType.eCBT_RAISE_SWM_23G03:
				mBaseDecorder = new SwmG01Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_GS8:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_GM6:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_GA6:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_20GS4:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_20GM8:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS5:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_17_GS3_HI:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_21_GS3:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_20_GS8:
			case AutoCanBusType.eCBT_RAISE_20_GS4_MIX:
			case AutoCanBusType.eCBT_RAISE_22_GS4:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_21_M8:
			case AutoCanBusType.eCBT_RAISE_TRUMPCHI_AXELA_BUTTON:
			case AutoCanBusType.eCBT_OD_TRUMPCHI_20AIONS:
			case AutoCanBusType.eCBT_RAISE_19QZ_EV:
			case AutoCanBusType.eCBT_RAISE_GS4:      
			case AutoCanBusType.eCBT_RAISE_GS4_18:    
			case AutoCanBusType.eCBT_RAISE_GA4_18:    
			case AutoCanBusType.eCBT_RAISE_GE3_18:    
			case AutoCanBusType.eCBT_RAISE_GS4_18_MIX:
            case AutoCanBusType.eCBT_RAISE_TRUMPCHI_22_AIRTREK_EV:
            case AutoCanBusType.eCBT_RAISE_GS_23_25AION_ES:
				mBaseDecorder = new RaiseTrumpchiDecoder(this);
				break;
			case AutoCanBusType.eCBT_XP_AUDI_A3://
				mBaseDecorder = new SSAudiA3Decoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_NONE);
				break;
			case AutoCanBusType.eCBT_XP_AUDI_A4:
				mBaseDecorder = new SimpleSoft_Audi_Decoder(this);
				break;
			case AutoCanBusType.OD_BYD_V17:
				mBaseDecorder = new OudiBydV17Decoder(this);
				break;
			case AutoCanBusType.eCBT_XP_JEEP_16Cherokee:
			case AutoCanBusType.eCBT_XP_JEEP_16Renegade:
			case AutoCanBusType.eCBT_XP_JEEP_17Compass:
			case AutoCanBusType.eCBT_XP_JEEP_14GrandCherokee:
			case AutoCanBusType.eCBT_XP_JEEP_18Renegade:
			case AutoCanBusType.eCBT_XP_16FiatAegea:
			case AutoCanBusType.eCBT_XP_15FiatDoblo:
            case AutoCanBusType.eCBT_XP_JEEP_20_up_Gladiator_JT:
            case AutoCanBusType.eCBT_XP_JEEP_18_23_Wrangler_JL:
            case AutoCanBusType.eCBT_XP_JEEP_14_19_Durango:
            case AutoCanBusType.eCBT_XP_JEEP_14_18_RAM_1500:
            case AutoCanBusType.eCBT_XP_JEEP_14_19_Grand_Cherokee:
            case AutoCanBusType.eCBT_XP_JEEP_17_up_Compass:
            case AutoCanBusType.eCBT_XP_JEEP_16_up_Renegade:
            case AutoCanBusType.eCBT_XP_JEEP_2016_up_Cherokee:
            case AutoCanBusType.eCBT_XP_FIAT_14500L:
            case AutoCanBusType.eCBT_XP_FIAT_07Linea_Classic:
            case AutoCanBusType.eCBT_XP_FIAT_12Linea:
            case AutoCanBusType.eCBT_XP_FIAT_PANDA:
				mBaseDecorder = new JeepFiatDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_XP_FordSeries:
			case AutoCanBusType.eCBT_XP_FordSeries_Manual:
				mBaseDecorder = new SimpleSoftFordDecoder(this);
				break;
			case AutoCanBusType.eCBT_XP_FORD_RP3_AUTO1:
			case AutoCanBusType.eCBT_XP_FORD_RP3_AUTO2:
			case AutoCanBusType.eCBT_XP_FORD_RP3_MANUAL1:
			case AutoCanBusType.eCBT_XP_FORD_RP3_MANUAL2:
				mBaseDecorder = new SimpleSoftFordRP3Decoder(this);
				break;
            case AutoCanBusType.eCBT_XP_FORD_2009_2012_F150:
            case AutoCanBusType.eCBT_XP_FORD_06_10_Explorer:
            case AutoCanBusType.eCBT_XP_FORD_07_10_Edge:
            case AutoCanBusType.eCBT_XP_FORD_07_14_Expedition:
            case AutoCanBusType.eCBT_XP_FORD_07_08_F150:
            case AutoCanBusType.eCBT_XP_FORD_05_09_Mustang:
            case AutoCanBusType.eCBT_XP_FORD_07_14_Lincoln:
            case AutoCanBusType.eCBT_XP_FORD_07_15_MKX:
                mBaseDecorder = new SimpleSoftFordF150Decoder(this);
                break;
			case AutoCanBusType.eCBT_XP_Mitsubishi_Outlander:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2008_2013_Vehicles:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2006_2015_Paiero:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2009_2015_PajeroSport:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2010_2015_L200:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2006_2013_Outlander:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2007_2017_Lancer:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2008_2016_Lancer_Evolution_X:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2011_2015_ASX:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2014_up_CANbus_360:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2014_2018_Outlander:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2019_2020_Outlander:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2016_2019_Pajero:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2016_2019_PajeroSport:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2016_2019_L200:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2016_2019_ASX:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2018_2020_Eclipse_Cross:
            case AutoCanBusType.eCBT_XP_Mitsubishi_2020_up_Pajero_Sport:
				mBaseDecorder = new SimpleSoftMitsubishiDecoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_DONGFENG_19AX7_20YX:
				mBaseDecorder = new OudiDF_19AX7Decoder(this);
				break;
            case AutoCanBusType.eCBT_OUDI_DONGFENG_TIANLONG:
                mBaseDecorder = new OudiDF_TianLong_Decoder(this);
                break;
			case AutoCanBusType.eCBT_OUDI_DONGFENG_FEV_EX1PRO:
			case AutoCanBusType.eCBT_OUDI_DONGFENG_NAMMI01:
				mBaseDecorder = new OudiDF_NewEnergy_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_DONGFENG_21E70:
				mBaseDecorder = new OudiDF_E70_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_DONGFENG_RUICHI_EC75:
            case AutoCanBusType.eCBT_OUDI_DONGFENG_RUICHI_EC75_HIGH:
				mBaseDecorder = new ODRuichiDecoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_DONGFENG_23H7:
				mBaseDecorder = new OudiDF_H7_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_DONGFENG_T5:
				mBaseDecorder = new OudiDF_T5_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XP_RenaultMegane:
				mBaseDecorder = new SimpleSoftRanaultMeganeDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_TWO_CHK);
				break;
			case AutoCanBusType.eCBT_XP_RENAULT_MEGANE4_L:
			case AutoCanBusType.eCBT_XP_RENAULT_MEGANE4_MANUAL:
			case AutoCanBusType.eCBT_XP_RENAULT_MEGANE4_H:
			case AutoCanBusType.eCBT_XP_RENAULT_CLIO5:
			case AutoCanBusType.eCBT_XP_RENAULT_DUSTER:
				mBaseDecorder = new Renault_RNDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_LZ_BENTLEY_07Continental:
				mBaseDecorder = new LZ_Bentley_Decoder(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_BMW_E46:
				mBaseDecorder = new LuzhengBmwE46Decoder(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_BMW_MINI:
				mBaseDecorder = new LuzhengBmwMINIDecoder(this);
				break;
            case AutoCanBusType.eCBT_Luzheng_BMW_15_18_MINI:
                mBaseDecorder = new LuZhengBmw20152018MINIDecoder(this);
                break;
			case AutoCanBusType.eCBT_HW_Mahindra_SCORPIO11:
			case AutoCanBusType.eCBT_HW_Mahindra_SCORPIO09:
			case AutoCanBusType.eCBT_HW_Mahindra_SCORPIO06:
			case AutoCanBusType.eCBT_HW_Mahindra_TUV300:
			case AutoCanBusType.eCBT_HW_Mahindra_KUV100:
			case AutoCanBusType.eCBT_HW_Mahindra_THAR:
            case AutoCanBusType.eCBT_HW_Mahindra_SCORPIO_24:
            case AutoCanBusType.eCBT_HW_Mahindra_XUV700:
				mBaseDecorder = new HW_MahindraDecoder(this);
				break;
            case AutoCanBusType.eCBT_HW_LANDROVER_03_Discovery3:
            case AutoCanBusType.eCBT_HW_LANDROVER_Discovery_Sport:
                mBaseDecorder = new HW_LuhuDecoder(this);
                break;
            case AutoCanBusType.eCBT_HW_DAIHATSU_DH01:
                mBaseDecorder = new HW_DafaDecoder(this);
                break;
            case AutoCanBusType.eCBT_HW_ICKO_TARA:
            case AutoCanBusType.eCBT_HW_ICKO_DENA:
            case AutoCanBusType.eCBT_HW_ICKO_SOREN:
            case AutoCanBusType.eCBT_HW_ICKO_207I:
            case AutoCanBusType.eCBT_HW_Saipa_Shahin:
            case AutoCanBusType.eCBT_HW_AMICO_Asena:
                mBaseDecorder = new HW_IKCO_SAIPA_AMICODecoder(this);
                break;
			case AutoCanBusType.eCBT_HW_TA01_HEXA:
			case AutoCanBusType.eCBT_HW_TA01_NEXON:
				mBaseDecorder = new HW_TataTA01(this);
				break;
			case AutoCanBusType.eCBT_HW_RENAULT_CLIO4_LOW_OS:
			case AutoCanBusType.eCBT_HW_RENAULT_18DUSTER_OS:
			case AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS:
			case AutoCanBusType.eCBT_HW_RENAULT_Duster:
			case AutoCanBusType.eCBT_HW_RENAULT_12Fluence:
			case AutoCanBusType.eCBT_HW_RENAULT_Megane2:
			case AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_Mid:
			case AutoCanBusType.eCBT_HW_RENAULT_Latitude:
			case AutoCanBusType.eCBT_HW_RENAULT_Aacia_16_Sandero:
			case AutoCanBusType.eCBT_HW_RENAULT_19Kolebin:
			case AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_L:
			case AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_M:
			case AutoCanBusType.eCBT_HW_RENAULT_21_SANDERO_H:
			case AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_L:
			case AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_M:
			case AutoCanBusType.eCBT_P_HW_RENAULT_17_Koleos_H:
			case AutoCanBusType.eCBT_HW_BENZ_19SMART:
			case AutoCanBusType.eCBT_HW_RENAULT_BrillianceAuto:
			case AutoCanBusType.eCBT_HW_RENAULT_Megane4_OS_HIGH:
			case AutoCanBusType.eCBT_HW_NISSAN_21_MAGNITE:
			case AutoCanBusType.eCBT_HW_RENAULT_CILO5_L:
			case AutoCanBusType.eCBT_HW_RENAULT_CILO5_M:
			case AutoCanBusType.eCBT_HW_RENAULT_CILO5_H:
			case AutoCanBusType.eCBT_HW_RENAULT_CILO4_H:
			case AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_H:
			case AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_M:
			case AutoCanBusType.eCBT_HW_RENAULT_23_JOGGER_L:
			case AutoCanBusType.eCBT_HW_RENAULT_23Duster:
			case AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_L:
			case AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_M:
			case AutoCanBusType.eCBT_HW_RENAULT_P_23Megane4_H:
			case AutoCanBusType.eCBT_HW_LADA_23VESTA:
            case AutoCanBusType.eCBT_HW_LADA_14PRIORA:
            case AutoCanBusType.eCBT_HW_LADA_18VESTA:
            case AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_L:
            case AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_M:
            case AutoCanBusType.eCBT_HW_RENAULT_P_16SM6_H:
				mBaseDecorder = new HW_Decoder_LNP002(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_Lexusis_IS_LO:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_IS_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_IS_P_LO:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_IS_P_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_RX_LO:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_RX_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_RX_P_LO:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_RX_P_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_IX200_250_300:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_ES_LO:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_ES_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_ES_P_LO:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_ES_P_HI:
			case AutoCanBusType.eCBT_Luzheng_Toyota_RZ_HI:
			case AutoCanBusType.eCBT_Luzheng_Toyota_RZ_Lo:
			case AutoCanBusType.eCBT_Luzheng_Toyota_RZ_P_HI:
			case AutoCanBusType.eCBT_Luzheng_Toyota_RZ_P_Lo:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LC100_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LC100_Lo:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LC100_P_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LC100_P_Lo:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LS460_Lo:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LS460_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LS460_P_Lo:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LS460_P_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_ES300_LO:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_ES300_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_ES300_P_LO:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_ES300_P_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LS430_LO:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LS430_HI:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LS430_P_LO:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_LS430_P_HI:
			case AutoCanBusType.eCBT_Luzheng_Toyota_Prius_L:
			case AutoCanBusType.eCBT_Luzheng_Toyota_Prius_H:
			case AutoCanBusType.eCBT_Luzheng_Toyota_12CROWN:
				mBaseDecorder = new LuzhengLexusisDecoder(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_Lexusis_REIZ_H:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_REIZ_L:
				mBaseDecorder = new LuzhengToyotaDecoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_TOYOTA_MARKII_L:
			case AutoCanBusType.eCBT_LZ_TOYOTA_MARKII_H:
				mBaseDecorder = new LuzhengMarkIIDecoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_TOYOTA_07_15_LANDCRUISER_L:
			case AutoCanBusType.eCBT_LZ_TOYOTA_07_15_LANDCRUISER_H:
				mBaseDecorder = new LuzhengToyota07LandDecoder(this);
				break;
            case AutoCanBusType.eCBT_LZ_TOYOTA_05_15_TACOMA:
            case AutoCanBusType.eCBT_LZ_TOYOTA_05_10_FJ:
            case AutoCanBusType.eCBT_LZ_TOYOTA_05_15_TACOMA_L:
            case AutoCanBusType.eCBT_LZ_TOYOTA_05_10_FJ_L:
                mBaseDecorder = new LuzhengToyotaTacomaDecoder(this);
                break;
			case AutoCanBusType.eCBT_Luzheng_Lexusis_Toyota_H:
			case AutoCanBusType.eCBT_Luzheng_Lexusis_Toyota_H_P:
				mBaseDecorder = new LuzhengLexusisToyotaDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_BMW:
				mBaseDecorder = new BmwB60B90Decoder(this);
				break;
			case AutoCanBusType.eCBT_OUDI_BENZ_SMART:
				mBaseDecorder = new BenzSmartDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_PANEL_BUTTON:
				mBaseDecorder = new HW_PanelButtonDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_AA55_PANEL_BUTTON:
				mBaseDecorder = new HW_AA55_PanelButtonDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_PANEL_BUTTON_NOACK:
				mBaseDecorder = new HW_PanelButtonNoAckDecoder(this);
				mPacketManager.NEED_ACK = false;
				break;
			case AutoCanBusType.eCBT_XP_FordFocusEscapeKugaEcosportFiesta:
			case AutoCanBusType.eCBT_XP_FORD_2009_2012FIESTA:
				mBaseDecorder = new SimpleSoftFocusEscapeDecoder(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_Jeep:
				mBaseDecorder = new LuzhengJeepDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_KAWEI_K150:
				mBaseDecorder = new KaWeiDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_WC_U60V:
				mBaseDecorder = new WeiCaiDecorder(this);
				break;
			case AutoCanBusType.eCBT_OD_BMW_NBT_EVO:
				mBaseDecorder = new OD_BMW_NBT_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_BMW_MINI:
				mBaseDecorder = new OD_BMW_MINI_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_BISU_T3:
			case AutoCanBusType.eCBT_OD_BISU_M3:
			case AutoCanBusType.eCBT_OD_BISU_T5:
				mBaseDecorder = new Oudi_Bisu_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_SGMW_BJ:
			case AutoCanBusType.eCBT_OD_SGMW_18BJ_530:
			case AutoCanBusType.eCBT_OD_SGMW_19BJ_730:
			case AutoCanBusType.eCBT_OD_SGMW_WL_S3:
			case AutoCanBusType.eCBT_OD_SGMW_XBJ_RS3:
			case AutoCanBusType.eCBT_OD_SGMW_21STAR:
			case AutoCanBusType.eCBT_OD_SGMW_23STARLIGHT:
				mBaseDecorder = new OD_WuLing_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_OD_SGMW_MINI:
            case AutoCanBusType.eCBT_OD_SGMW_2025MINI:
				mBaseDecorder = new OD_WuLingMINI_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XFY_PEUGEOT_C4L:
				mBaseDecorder = new XFY_Peugeot_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XFY_SUBARU_XV:
				mBaseDecorder = new XFY_SubaruXV_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XFY_RENAULT_17COMFORT:
			case AutoCanBusType.eCBT_XFY_RENAULT_18COMFORT:
			case AutoCanBusType.eCBT_XFY_RENAULT_17LEAD:
			case AutoCanBusType.eCBT_XFY_RENAULT_18LEAD:
				mBaseDecorder = new XFY_Renault_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XFY_FORD_F150:
				mBaseDecorder = new XFY_FordF150_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XFY_JEEP:
				mBaseDecorder = new XFY_Jeep_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XFY_NISSAN:
			case AutoCanBusType.eCBT_XFY_NISSAN_XIMA_M:
				mBaseDecorder = new XFY_Nissan_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XFY_TOYOTA:
				mBaseDecorder = new XFY_Toyota_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XFY_HONDA_LP:
				mBaseDecorder = new XFY_Honda_LP_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XFY_HONDA_CRV:
				mBaseDecorder = new XFY_Honda_CRV_Decoder(this);
				break;
			case AutoCanBusType.eCBT_Luzheng_Mazda6:
				mBaseDecorder = new LZ_Mazda_Decorder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_STANDARD);
				mPacketManager.setBaudrate(38400);
				break;
            case AutoCanBusType.eCBT_Luzheng_Mazda_BOX:
                mBaseDecorder = new LZ_Mazda_AHD_Decorder(this);
                break;
			case AutoCanBusType.eCBT_CWEV23:
				mBaseDecorder = new CWEV23_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OTHER_BIKE:
				mBaseDecorder = new Bike_Decoder(this);
				mPacketManager.NEED_ACK = false;
				break;
			case AutoCanBusType.eCBT_OTHER_JINSUI:
				mBaseDecorder = new JinSui_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OTHER_CX300:
				mBaseDecorder = new Cx300Decoder(this);
				mPacketManager.setBaudrate(115200);
				mPacketManager.setPacketType(PacketManager.HEAD_NONE);
				mPacketManager.NEED_ACK = false;
				break;
            case AutoCanBusType.eCBT_OTHER_ZM360:
                mBaseDecorder = new ZongMuDecoder(this);
                mPacketManager.setBaudrate(19200);
                break;
            case AutoCanBusType.eCBT_OTHER_Yuanxing:
                mBaseDecorder = new Yuanxing_Electric_Vehicle_Decoder(this);
                mPacketManager.setPacketType(PacketManager.HEAD_2E_1A);
                break;
			case AutoCanBusType.eCBT_BNR_VENUCIA_T70:
			case AutoCanBusType.eCBT_BNR_VENUCIA_T90:
				mBaseDecorder = new Bnr_Venucia_Decorder(this);
				break;
			case AutoCanBusType.eCBT_XP_ENCLAVE:
				mBaseDecorder = new SimpleSoft_GMC_Decoder(this);
				break;
			case AutoCanBusType.OD_FOTON_TUNLAND:
			case AutoCanBusType.eCBT_OD_FOTON_TOANO:
			case AutoCanBusType.eCBT_OD_FOTON_GENERAL:
            case AutoCanBusType.eCBT_OD_FOTON_PRO:
            case AutoCanBusType.eCBT_OD_FOTON_Aumark:
            case AutoCanBusType.eCBT_OD_FOTON_Mars7:
				mBaseDecorder = new OD_Foton_Tunland_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HC_Buick:
				mBaseDecorder = new HC_BuickDecoder(this);
				mPacketManager.setBaudrate(115200);
				break;
			case AutoCanBusType.eCBT_HC_Buick_GL8_Elder:
				mBaseDecorder = new HC_Buick_GL8ElderDecorder(this);
				mPacketManager.setBaudrate(19200);
				break;
			case AutoCanBusType.eCBT_OD_KIA_ALL:
			case AutoCanBusType.eCBT_OD_KIA_ZP:
			case AutoCanBusType.eCBT_OD_KIA_TS:
			case AutoCanBusType.eCBT_OD_KIA_KX4:
			case AutoCanBusType.eCBT_OD_KIA_KS:
			case AutoCanBusType.eCBT_OD_KIA_KX5_H:
				mBaseDecorder = new Decoder_Oudi_KIA(this);
				mPacketManager.setPacketType(PacketManager.HEAD_FD_TWO_CHK);
				mPacketManager.setBaudrate(19200);
				break;
			case AutoCanBusType.eCBT_DJ_BYD_G6:
				mBaseDecorder = new DogenBYDG6DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_BYD_M6:
				mBaseDecorder = new DogenBYDM6DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_GeorgePatton:
				mBaseDecorder = new OuDi_GeorgePatton_Decoder(this);
				break;
//			case AutoCanBusType.eCBT_HW_FORD_12RANGER:
//				//Mazda BT50
//				mBaseDecorder = new HW_FordRangerDecoder(this);
//				break;
			case AutoCanBusType.eCBT_OD_Audi:
				mBaseDecorder = new OD_AudiDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_BMW_E39_E46_E53:
				mBaseDecorder = new OD_BMW_E39Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_GREATWALL_C30:
				mBaseDecorder = new OD_GreatWallC30Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_SUZUKI:
				mBaseDecorder = new OD_SuzukiDecoder(this);
				break;
			case AutoCanBusType.eCBT_XP_PSA206:
				mBaseDecorder = new SimpleSoftPSA206Decoder(this);
				break;
			case AutoCanBusType.eCBT_XP_PSA_New206:
				mBaseDecorder = new SimpleSoftPSA206NewDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_OPEL_ANGELA:
				mBaseDecorder = new OD_OpelAngelaDecoder(this);
				break;
			case AutoCanBusType.eCBT_DG_PORSCHE_KY:
				mBaseDecorder = new Decoder_DG_Porsche(this);
				break;
			case AutoCanBusType.eCBT_LZ_HONDA:
				mBaseDecorder = new LZ_HondaDecoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_HONDA_06_11CIVI_L:
			case AutoCanBusType.eCBT_LZ_HONDA_06_11CIVI_H:
				mBaseDecorder = new LZ_HondaCiviDecoder(this);
				break;
            case AutoCanBusType.eCBT_LZ_HONDA_04_Odyssey:
                mBaseDecorder = new LZ_Honda_04OdysseyDecoder(this);
                break;
			case AutoCanBusType.eCBT_HW_BAIC_19ZHIXING:
				mBaseDecorder = new HW_BaicZhixingDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_SOUTHEAST_A5:
				mBaseDecorder = new OD_SOUEAST_A5_Decoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_HONDA_SPIRIOR:
				mPacketManager.setPacketType(PacketManager.HEAD_5AA5);
				mBaseDecorder = new DJ_HondaSpirorDecoder(this);
				break;
			case AutoCanBusType.eCBT_DG_HAIMA_M8_M3:
			case AutoCanBusType.eCBT_DG_HAIMA_S5:
			case AutoCanBusType.eCBT_DG_HAIMA_S7:
				mBaseDecorder = new DG_Haima_Decoder(this);
				break;
			case AutoCanBusType.eCBT_DG_JAC_Ruifeng:
				mBaseDecorder = new DG_JAC_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XC_HONDA01:
				mBaseDecorder = new XC_HondaDecoder(this);
				break;
			case AutoCanBusType.eCBT_XC_HONDA_ACCORD7:
				mBaseDecorder = new XC_HondaAccord7Decoder(this);
				break;
			case AutoCanBusType.eCBT_HC_ROEWE_950_LOW:
				mBaseDecorder = new HC_Roewe950LowDecoder(this);
				break;
			case AutoCanBusType.eCBT_HC_ROEWE_950_HIGH:
				mBaseDecorder = new HC_Roewe950HighDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_HAVAL_H3:
				mBaseDecorder = new OD_Haval_H3_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_CHERY_KAIWING:
				mBaseDecorder = new OD_Chery_X3_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_CHERY_NewEnergy_HI:
			case AutoCanBusType.eCBT_OD_CHERY_NewEnergy_LO:
			case AutoCanBusType.eCBT_OD_CHERY_22_NewEnergy_HI:
				mBaseDecorder = new OD_Chery_QE_Decoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_HONDA_CIVIC:
            case AutoCanBusType.eCBT_DJ_HONDA_9Accord_KEEPCD:
				mBaseDecorder = new DJ_HondaCivicDecoder(this);
				break;
			case AutoCanBusType.eCBT_DG_Mazda6:
				mBaseDecorder = new DG_Mazda_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XC_TOYATA_CROWN:
				mBaseDecorder = new XC_ToyotaCrownDecoder(this);
				break;
			case AutoCanBusType.eCBT_XC_TOYOTA_LAND_CRUISER:
				mBaseDecorder = new XC_Toyota_LandCruiser(this);
				break;
			case AutoCanBusType.eCBT_XC_FORD:
				mBaseDecorder = new XC_FordDecoder(this);
				break;
			case AutoCanBusType.eCBT_DG_Chery:
				mBaseDecorder = new DG_Chery_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_CADILLAC:
            case AutoCanBusType.eCBT_OD_GM_ESCALADE:
				mBaseDecorder = new OD_Cadillac_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_CADILLAC_HYBRID:
				mBaseDecorder = new OD_Cadillac_HYBRID_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_SUBARU_XV:
			case AutoCanBusType.eCBT_OD_SUBARU_LEGACY:
				mBaseDecorder = new OD_Subaru_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_VOLVO:
				mBaseDecorder = new OD_Volvo_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_LINCOLN_Pilot:
				mBaseDecorder = new OD_LINCOLN_Decoder(this);
				break;
            case AutoCanBusType.eCBT_OD_VENUCIA_18_D60:
                mBaseDecorder = new OD_Venucia_18_D60_EV(this);
                break;
			case AutoCanBusType.eCBT_XC_NISSAN_TENNA:
				mBaseDecorder = new XC_NissanTennaLowDecoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_Jaguar_xf:
			case AutoCanBusType.eCBT_LZ_Jaguar_09_xf:
				mBaseDecorder = new LZ_Jaguar_Decoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_Jaguar_06_13XK:
			case AutoCanBusType.eCBT_LZ_Jaguar_F_TYPE:
			case AutoCanBusType.eCBT_LZ_Jaguar_16RangeRover:
			case AutoCanBusType.eCBT_LZ_Jaguar_12XJL:
			case AutoCanBusType.eCBT_LZ_Jaguar_XFL:
				mBaseDecorder = new LZ_JaguarType_Decoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_GEELY_18BOYUE:
				mBaseDecorder = new LZ_Geely_Decoder(this);
				break;
            case AutoCanBusType.eCBT_LZ_BBA_BENZ:
            case AutoCanBusType.eCBT_LZ_BBA_BWM:
            case AutoCanBusType.eCBT_LZ_BBA_AUDI:
                mBaseDecorder = new LuZheng_BBA_Decoder(this);
                break;
			case AutoCanBusType.eCBT_LZ_mini:
				mBaseDecorder = new LZ_Mini_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XC_NISSAN_TENNA_XV:
				mBaseDecorder = new XC_NissanTennaXVDecoder(this);
				break;
			case AutoCanBusType.eCBT_XC_NISSAN_12_16Pathfinder:
				mBaseDecorder = new XC_NissanPathfinderDecoder(this);
				break;
			case AutoCanBusType.eCBT_XC_NISSAN_PATROL:
				mBaseDecorder = new XC_NissanPatrolDecoder(this);
				break;
			case AutoCanBusType.eCBT_XC_NISSAN_05_TENNA:
				mBaseDecorder = new XC_NissanTenna05Decoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_Landrover:
				mBaseDecorder = new LZ_LandRover_Decoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_LandRover_Freelander2:
				mBaseDecorder = new LZ_Freelander2_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XC_Ferrari_califonia:
				mBaseDecorder = new OD_Ferrari_Decoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_AUDI:
				mBaseDecorder = new LZ_AudiDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55_55AA);
				break;
            case AutoCanBusType.eCBT_LZ_AUDI_A4_04_08:
            case AutoCanBusType.eCBT_LZ_AUDI_A3_04_13:
            case AutoCanBusType.eCBT_LZ_AUDI_TT_04_13:
            case AutoCanBusType.eCBT_LZ_AUDI_A6_97_04:
            case AutoCanBusType.eCBT_LZ_AUDI_R8_08_15:
                mBaseDecorder = new LZ_Audi_A3A4TT_Decoder(this);
                mPacketManager.setPacketType(PacketManager.HEAD_AA55_55AA);
                mPacketManager.NEED_ACK = false;
                break;
			case AutoCanBusType.eCBT_LZ_AUDI_A5_H:
			case AutoCanBusType.eCBT_LZ_AUDI_A4_Q5:
				mBaseDecorder = new LZ_Audi_A5Decoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_AUDI_A4_Q5_P:
				mBaseDecorder = new LZ_Audi_A4A6Decoder(this);
				break;
			case AutoCanBusType.eCBT_XC_INFINITI_FX35:
				mBaseDecorder = new XC_Infiniti_FX35_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_ZOTYE_T500:
			case AutoCanBusType.eCBT_OD_ZOTYE_T700:
				mBaseDecorder = new OD_ZotyeDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_LBJN:
				mBaseDecorder = new Decoder_OD_Lamborghini(this);
				break;
			case AutoCanBusType.eCBT_RSW_Audi_Q5:
				mBaseDecorder = new Decoder_RSW_Audi(this);
				break;
			case AutoCanBusType.eCBT_HW_GEELY_GLGS:
			case AutoCanBusType.eCBT_HW_GEELY_2018_BOYUE:
			case AutoCanBusType.eCBT_HW_GEELY_2020_BOYUE:
			case AutoCanBusType.eCBT_HW_GEELY_2022_Emgrand:
			case AutoCanBusType.eCBT_HW_GEELY_2022_BinYue:
			case AutoCanBusType.eCBT_HW_GEELY_ALL_TYPE:
				mBaseDecorder = new HW_GLP003_GeelyDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_DQ_Kuwei:
			case AutoCanBusType.eCBT_DJ_MASERATI_GT:
				mBaseDecorder = new DJ_KuweiDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_GS4:
			case AutoCanBusType.eCBT_DJ_GA6:
				mBaseDecorder = new DogenTrumpchiDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_JB_GRACE:
				mBaseDecorder = new DJ_JB_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_BENZ_Metris:
			case AutoCanBusType.eCBT_HW_BENZ_19Sprinter:
			case AutoCanBusType.eCBT_HW_BENZ_08_14C200_REMOVE:
			case AutoCanBusType.eCBT_HW_BENZ_08_14C200_KEEP:
            case AutoCanBusType.eCBT_HW_BENZ_24_Present_WEITING_REMOVE:
            case AutoCanBusType.eCBT_HW_BENZ_24_Present_WEITING_KEEP:
				mBaseDecorder = new HW_BenzMetrisSprinterDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_BMW_MINI:
				mBaseDecorder = new Decoder_HW_BMW_MINI(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_LP_KingBox:
            case AutoCanBusType.eCBT_HW_LP_CS9:
				mBaseDecorder = new Decoder_HW_Leopaard(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_DJ_SOUEAST_DX7:
				mBaseDecorder = new DogenSoueastDecorder(this);
				break;
			case AutoCanBusType.eCBT_HW_BENZ_B_C_GLK_E:
				mBaseDecorder = new HW_Benz_B_C_GLK_E_Decoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_Cadillac_SRX:
			case AutoCanBusType.eCBT_HW_Cadillac_ATX:
			case AutoCanBusType.eCBT_HW_Cadillac_XTS:
				mBaseDecorder = new HiWorld_Decorder_Cadillac(this);
				break;
			case AutoCanBusType.eCBT_HW_BENZ_G350:
				mBaseDecorder = new HW_BenzG350Decoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_QOROS:
				mBaseDecorder = new DogenQorosDecorder(this);
				break;
			case AutoCanBusType.eCBT_DJ_FORD_SP_XP:
				mBaseDecorder = new DG_Ford_XP_Decoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_FORD_AIR:
				mBaseDecorder = new DG_Ford_AIR_Decoder(this);
				break;
            case AutoCanBusType.eCBT_DJ_FORD_ZS_SMAX:
                mBaseDecorder = new DG_Ford_ZS_Decoder(this);
                mPacketManager.setPacketType(PacketManager.HEAD_AA55);
                break;
			case AutoCanBusType.eCBT_LZ_FORD_YM_CD:
				mBaseDecorder = new Decoder_Luzheng_Ford(this);
				break;
			case AutoCanBusType.eCBT_LZ_FORD_SMAX:
				mBaseDecorder = new Decoder_Luzheng_FordSMAX(this);
				break;
			case AutoCanBusType.eCBT_DJ_NISSAN_X_TRAIL:
            case AutoCanBusType.eCBT_DJ_NISSAN_P_X_TRAIL:
				mBaseDecorder = new DogenNissanXtralDecoder(this);
				break;
			case AutoCanBusType.eCBT_HW_GM_Enclave:
				mBaseDecorder = new HW_GMP002_Decoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_BESTURN_B70:
				mBaseDecorder = new Dogen_Besturn_Decoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_BESTURN_B70_H:
				mBaseDecorder = new DG_Besturn_H_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_LEXUS_LSP001:
				mBaseDecorder = new HW_LexusDecoder(this);
				mPacketManager.setPacketType(PacketManager.HEAD_5AA5_LENGTH);
				mPacketManager.setBaudrate(19200);
				break;
			case AutoCanBusType.eCBT_XP_JEEP_Chrysler:
				mBaseDecorder = new SS_ChryslerDecoder(this);
				break;
			case AutoCanBusType.eCBT_HC_HAIMA_3:
				mBaseDecorder = new HC_Haima3Decoder(this);
				break;
			case AutoCanBusType.eCBT_HC_BENZ_B200:
				mBaseDecorder = new HC_BenzB200Decoder(this);
				break;
			case AutoCanBusType.eCBT_HC_RENAULT_MEGANE2:
				mBaseDecorder = new HC_Renault_Megane2DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HC_FIAT_PUNTO:
				mBaseDecorder = new HC_Fiat_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_VOLVO_XC60:
				mBaseDecorder = new RaiseVolvoDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_TOYOTA_Highlander_CD:
				mBaseDecorder = new DogenToyotaHighlanderDecoder(this);
				break;
			case AutoCanBusType.eCBT_XC_Fiat_DodgeJcuv:
				mBaseDecorder = new XC_FiatFreemontDecoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_TATA:
				mBaseDecorder = new LZ_TaTa_Decoder(this);
				break;
			case AutoCanBusType.eCBT_luzheng_NISSAN_M35:
            case AutoCanBusType.eCBT_XC_NISSAN_M25L_Q70L:
				mBaseDecorder = new LZ_Nissan_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_luzheng_NISSAN_QRV:
				mBaseDecorder = new LZ_Nissan_QRVDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_luzheng_NISSAN_03_07TEANA:
			case AutoCanBusType.eCBT_luzheng_NISSAN_03_07TEANA_LOW:
			case AutoCanBusType.eCBT_luzheng_NISSAN_08_15GTR:
				mBaseDecorder = new LZ_Nissan_TeanaDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_DJ_TOYOTA_14CROWN:
				mBaseDecorder = new DogenToyota14CrownDecoder(this);
				break;
			case AutoCanBusType.eCBT_XBS_HONDA_12CIVIC_CRV:
				mBaseDecorder = new XBS_HondaCivicCrvDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_HUMMER_H2:
				mBaseDecorder = new Hummer_H2_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_OD_NISSAN_DUKE:
			case AutoCanBusType.eCBT_OD_NISSAN_TRAIL:
				mBaseDecorder = new OD_NissanAllDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_Weichai_U70:
            case AutoCanBusType.eCBT_OD_Weichai_24_EHPRO:
				mBaseDecorder = new Weichai_U70_DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_OD_GM_ChangeScreenLO:
			case AutoCanBusType.eCBT_OD_GM_ChangeScreenHI:
				mBaseDecorder = new OD_GMChangeScreenDevoder(this);
				break;
			case AutoCanBusType.eCBT_OD_GM_13_ENCLAVE:
				mBaseDecorder = new OD_Enclave_GMCDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_GM_MENLO:
				mBaseDecorder = new OD_MenloDevoder(this);
				break;
			case AutoCanBusType.eCBT_XC_Soranto:
				mBaseDecorder = new XC_Sorento_Deoder(this);
				break;
			case AutoCanBusType.eCBT_OD_CHANGFENG_LP_CS9:
			case AutoCanBusType.eCBT_OD_CHANGFENG_LP_CS9_Manual:
				mBaseDecorder = new ChangFengLP(this);
				break;
			case AutoCanBusType.eCBT_HC_03_07_TEANA:
				mBaseDecorder = new HC_03_07_Teana(this);
				break;
			case AutoCanBusType.eCBT_OD_NETA_N01:
				mBaseDecorder = new OD_Neta_Decoder(this);
				break;
			case AutoCanBusType.eCBT_XP_Subaru_EQ1:
			case AutoCanBusType.eCBT_XP_Subaru_EQ2:
				mBaseDecorder = new XP_SubaruDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_HAVAL_H6_H7:
			case AutoCanBusType.eCBT_DJ_HAVAL_H8:
			case AutoCanBusType.eCBT_DJ_HAVAL_H9:
			case AutoCanBusType.eCBT_DJ_WAY_VV6:
				mBaseDecorder = new DogenHavalDecoder(this);
				break;
			case AutoCanBusType.eCBT_HC_HONDA:
				mBaseDecorder = new HC_Honda_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_NISSAN_Patrol:
				mBaseDecorder = new OD_NissanPatrolDecoder(this);
				break;

			case AutoCanBusType.eCBT_OD_ZhonghuaV6:
				mBaseDecorder = new OD_ZhonghuaDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_Roewe_i5:
			case AutoCanBusType.eCBT_DJ_Roewe_Ei5:
				mBaseDecorder = new DJ_RoeweDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_KIA_HYUNDAI:
			case AutoCanBusType.eCBT_DJ_KIA_HYUNDAI_KX5:
			case AutoCanBusType.eCBT_DJ_KIA_HYUNDAI_IX45:
				mBaseDecorder = new DogenKiaHyundaiDecoder(this);
				break;
			case AutoCanBusType.eCBT_DJ_VM_Phaeton:
			case AutoCanBusType.eCBT_DJ_VM_BINGLEY:
				mBaseDecorder = new DJ_VM_Decoder(this);
				break;
            case AutoCanBusType.eCBT_DJ_XT:
                mBaseDecorder = new DJ_XT_Decoder(this);
                break;
			case AutoCanBusType.eCBT_OD_HAIMA_P:
				mBaseDecorder = new OD_HaimaDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_HongQi_H7:
            case AutoCanBusType.eCBT_OD_HongQi_EQM5:
				mBaseDecorder = new OD_HongqiH7Decoder(this);
				break;
            case AutoCanBusType.eCBT_CZH_HONGQI_H7:
            case AutoCanBusType.eCBT_CZH_HONGQI_EQM5:
                mBaseDecorder = new CheZhiHuiHongqiH7Decoder(this);
                break;
			case AutoCanBusType.eCBT_RAISE_SUBARU_21_Forester:
			case AutoCanBusType.eCBT_RAISE_SUBARU_21_Forester_EQ1:
				mBaseDecorder = new RaiseSubaruDecoder(this);
				break;
			case AutoCanBusType.eCBT_XC_GM_AEVO:
			case AutoCanBusType.eCBT_XC_GM_CRUZE:
			case AutoCanBusType.eCBT_XC_GM_MALIBU:
			case AutoCanBusType.eCBT_XC_GM_REGAL:
			case AutoCanBusType.eCBT_XC_GM_GL8:
			case AutoCanBusType.eCBT_XC_GM_LACROSSE:
			case AutoCanBusType.eCBT_XC_GM_ENCORE:
			case AutoCanBusType.eCBT_XC_GM_ExcelleXT:
				mBaseDecorder = new XC_GM_DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_XC_BENZ_SMART:
				mBaseDecorder = new XC_BenzSmartDecoder(this);
				break;
			case AutoCanBusType.eCBT_XC_NISSAN_08_12TEANA:
				mBaseDecorder = new LZ_Nissan_Teana08_12DataDecorder(this);
				break;
			case AutoCanBusType.eCBT_XC_NISSAN_05CIMA:
				mBaseDecorder = new LZ_Nissan_05CimaDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_HC_MAZDA:
				mBaseDecorder = new HC_MazdaDecoder(this);
				break;
			case AutoCanBusType.eCBT_OD_VOLVO_XC60:
				mBaseDecorder = new OD_VolvoXC60Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_SOUTHEAST:
			case AutoCanBusType.eCBT_OD_SOUTHEAST_DX7:
            case AutoCanBusType.eCBT_OD_SOUTHEAST_15_20DX7:
				mBaseDecorder = new OD_SoueastDX_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_SOUTHEAST_17_V5:
				mBaseDecorder = new OD_SOUEAST_17V5_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_ZHIDOU_D2:
			case AutoCanBusType.eCBT_OD_ZHIDOU_15_16D1:
				mBaseDecorder = new OD_ZhidouDecoder(this);
				break;
			case AutoCanBusType.eCBT_HC_ZhongHua:
				mBaseDecorder = new HC_ZhongHua_Decoder(this);
				break;
			case AutoCanBusType.eCBT_DG_CS75:
				mBaseDecorder = new DG_ChangAn_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_ROEWE_MG_20I5:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_20ZS:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_20RX5:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_20I6:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_20RX3:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_20MG6:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_20HS:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_19ZS:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_15_360:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_16RX5_Manual:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_15REATEN:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_17REATEN:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_17ZS:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_20RX5_Manual:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_20I6_Manual:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_22_MULAN:
			case AutoCanBusType.eCBT_HW_ROEWE_MG_20HS_H:
			case AutoCanBusType.eCBT_HW_MG_20MG3:
            case AutoCanBusType.eCBT_HW_MG_22MG4:
            case AutoCanBusType.eCBT_HW_MG_21MG5:
            case AutoCanBusType.eCBT_HW_DATONG_19T60:
				mBaseDecorder = new HW_RoeweMG_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HC_BAIC_H3:
				mBaseDecorder = new HC_Baic_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_Acura:
				mBaseDecorder = new OD_Acura_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HC_Chrysler:
				mBaseDecorder = new HC_Chrysler_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HC_Subaru_Forester:
				mBaseDecorder = new HC_Subaru_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HC_FD_Edge_Exploror_H:
			case AutoCanBusType.eCBT_HC_FD_Edge_Exploror_L:
				mBaseDecorder = new HC_FORD_DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_HC_GM_AEVO:
			case AutoCanBusType.eCBT_HC_GM_CRUZE:
			case AutoCanBusType.eCBT_HC_GM_MALIBU:
			case AutoCanBusType.eCBT_HC_GM_REGAL:
			case AutoCanBusType.eCBT_HC_GM_GL8:
			case AutoCanBusType.eCBT_HC_GM_LACROSSE:
			case AutoCanBusType.eCBT_HC_GM_ENCORE:
			case AutoCanBusType.eCBT_HC_GM_ExcelleXT:
				mBaseDecorder = new HC_GM_DataDecoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_Subaru_CP:
				mBaseDecorder = new LZ_Subaru_Decoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_Subaru_XV:
				mBaseDecorder = new LZ_XV_Subaru_Decoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_VOLVO_XC90:
            case AutoCanBusType.eCBT_LZ_VOLVO_06_12_S40:
				mBaseDecorder = new LZ_Volvo_Decoder(this);
				break;
			case AutoCanBusType.eCBT_LZ_GM_11_17CH:
				mBaseDecorder = new LuZheng_GM_Decoder(this);
				break;
            case AutoCanBusType.eCBT_LZ_GM_19_21_GMC_Sierra:
                mBaseDecorder = new LuZheng_GMC_Sierra_Decoder(this);
                break;
			case AutoCanBusType.eCBT_XBS_TOYOTA_ALL:
				mBaseDecorder = new XBS_ToyotaDecoder(this);
				break;
			case AutoCanBusType.eCBT_XBS_TOYOTA_14_18Prado:
				mBaseDecorder = new XBS_ToyotaParadoDecoder(this);
				break;
			case AutoCanBusType.eCBT_XBS_SUBARU_Forester:
				mBaseDecorder = new XBS_SubaruDecoder(this);
				break;
			case AutoCanBusType.eCBT_XP_MAZDA6_CX5:
				mBaseDecorder = new SimpleSoftMazda6CX5Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_Venucia_17D60:
				mBaseDecorder = new OD_Venucia_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_FordTransit_21PRO:
			case AutoCanBusType.eCBT_OD_FordTransit_23PRO:
				mBaseDecorder = new OD_FordTransit_Decoder(this);
				break;
			case AutoCanBusType.eCBT_RAISE_YEMA_A10E:
			case AutoCanBusType.eCBT_RAISE_YEMA_A10E_H:
				mBaseDecorder = new RaiseYeMaDecoder(this);
				break;
			case AutoCanBusType.OD_JAC_IEV7:
				mBaseDecorder = new OD_JacIev7Decoder(this);
				break;
            case AutoCanBusType.OD_JAC_SurpassQ7:
            case AutoCanBusType.OD_JAC_SUNRAY:
            case AutoCanBusType.OD_JAC_Kowloon_LeadingL3:
                mBaseDecorder = new Jac_Truck_DataDecorder(this);
                break;
			case AutoCanBusType.eCBT_OD_QingLing:
				mBaseDecorder = new OD_ISUZU_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_FORD_RJ_NoAirBoard:
				mBaseDecorder = new HW_Ford_RJ_NoAirBoard(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_HW_OPEL_04_09ASTRA_L:
			case AutoCanBusType.eCBT_HW_OPEL_04_09ASTRA_H:
			case AutoCanBusType.eCBT_HW_OPEL_05_14ZAFIRA_L:
			case AutoCanBusType.eCBT_HW_OPEL_05_14ZAFIRA_H:
			case AutoCanBusType.eCBT_HW_OPEL_06_15ANTARA_L:
			case AutoCanBusType.eCBT_HW_OPEL_06_15ANTARA_H:
			case AutoCanBusType.eCBT_HW_OPEL_08_09VECTRA_L:
			case AutoCanBusType.eCBT_HW_OPEL_08_09VECTRA_H:
			case AutoCanBusType.eCBT_HW_OPEL_06_14CORSA_L:
			case AutoCanBusType.eCBT_HW_OPEL_06_14CORSA_H:
			case AutoCanBusType.eCBT_HW_OPEL_03_20MERIVA_L:
			case AutoCanBusType.eCBT_HW_OPEL_03_20MERIVA_H:
				mBaseDecorder = new HW_GM_OB(this);
				break;
			case AutoCanBusType.eCBT_OD_SWM_X7:
            case AutoCanBusType.eCBT_OD_SWM_G05:
            case AutoCanBusType.eCBT_OD_SWM_DAHU:
				mBaseDecorder = new OD_SWM_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_LETIN_HI:
			case AutoCanBusType.eCBT_OD_LETIN_LO:
				mBaseDecorder = new OD_LETIN_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_WEIMA_E5:
				mBaseDecorder = new OD_Weima_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_LION_F77:
				mBaseDecorder = new OD_FoddyLion_Decoder(this);
				break;
			case AutoCanBusType.eCBT_OD_RENAULT_05_16KOLEOS:
				mBaseDecorder = new OD_Renault_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_BMW_BM03:
			case AutoCanBusType.eCBT_HW_BMW_CIC:
			case AutoCanBusType.eCBT_HW_BMW_CIC_8INCH:
			case AutoCanBusType.eCBT_HW_BMW_CIC_10INCH:
			case AutoCanBusType.eCBT_HW_BMW_F30:
			case AutoCanBusType.eCBT_HW_BMW_E9X:
			case AutoCanBusType.eCBT_HW_BMW_NBT_6INCH:
			case AutoCanBusType.eCBT_HW_BMW_NBT_8INCH:
			case AutoCanBusType.eCBT_HW_BMW_NBT_10INCH:
				mBaseDecorder = new HW_Bmw_MB03(this);
				mPacketManager.setPacketType(PacketManager.HEAD_AA55);
				break;
			case AutoCanBusType.eCBT_DG_JAC_SOL:
				mBaseDecorder = new DG_JAC_SOL_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_SB_SB9_3:
				mBaseDecorder = new HW_SaBo_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_VOLVO_XC90:
            case AutoCanBusType.eCBT_RAISE_VOLVO_08_13XC60:
            case AutoCanBusType.eCBT_RAISE_VOLVO_14_17XC60:
				mBaseDecorder = new HW_VOLVO_Decoder(this);
				break;
			case AutoCanBusType.eCBT_HW_UAZ_Patriot:
				mBaseDecorder = new Decoder_uaz(this);
				break;
			case AutoCanBusType.eCBT_OUDI_TOYOTA_14CROWN:
				mBaseDecorder = new Decoder_OUDI_Toyota(this);
				break;
			case AutoCanBusType.eCBT_BAFOGOO_ALFA_ROMEO:
				mBaseDecorder = new BAGOO_RomeoDecoder(this);
				break;
            case AutoCanBusType.eCBT_BAFOGOO_AUDI:
                mBaseDecorder = new BAGOO_AudiDecoder(this);
                break;
            case AutoCanBusType.eCBT_BAFOGOO_BENZ:
                mBaseDecorder = new BAGOO_BenzDecoder(this);
                break;
			case AutoCanBusType.eCBT_WY_BENZ_A4_Q5:
			case AutoCanBusType.eCBT_WY_ALL:
            case AutoCanBusType.eCBT_WY_LEXUS_ALL:
            case AutoCanBusType.eCBT_WY_LEXUS_Old:
				mBaseDecorder = new WY_AllDataDecorder(this);
				break;
			case AutoCanBusType.eCBT_TD_GM_00:
			case AutoCanBusType.eCBT_TD_GM_01:
			case AutoCanBusType.eCBT_TD_GM_02:
			case AutoCanBusType.eCBT_TD_GM_03:
			case AutoCanBusType.eCBT_TD_GM_04:
			case AutoCanBusType.eCBT_TD_GM_05:
			case AutoCanBusType.eCBT_TD_GM_06:
			case AutoCanBusType.eCBT_TD_GM_07:
			case AutoCanBusType.eCBT_TD_GM_08:
			case AutoCanBusType.eCBT_TD_GM_09:
			case AutoCanBusType.eCBT_TD_GM_0A:
			case AutoCanBusType.eCBT_TD_GM_0B:
			case AutoCanBusType.eCBT_TD_GM_0C:
			case AutoCanBusType.eCBT_TD_GM_0D:
			case AutoCanBusType.eCBT_TD_GM_0E:
			case AutoCanBusType.eCBT_TD_GM_0F:
			case AutoCanBusType.eCBT_TD_GM_10:
			case AutoCanBusType.eCBT_TD_GM_11:
			case AutoCanBusType.eCBT_TD_GM_12:
			case AutoCanBusType.eCBT_TD_GM_13:
			case AutoCanBusType.eCBT_TD_GM_14:
			case AutoCanBusType.eCBT_TD_GM_15:
			case AutoCanBusType.eCBT_TD_GM_16:
			case AutoCanBusType.eCBT_TD_GM_17:
			case AutoCanBusType.eCBT_TD_GM_18:
			case AutoCanBusType.eCBT_TD_GM_19:
			case AutoCanBusType.eCBT_TD_GM_40:
			case AutoCanBusType.eCBT_TD_GM_41:
			case AutoCanBusType.eCBT_TD_GM_61:
			case AutoCanBusType.eCBT_TD_GM_62:
			case AutoCanBusType.eCBT_TD_GM_63:
			case AutoCanBusType.eCBT_TD_GM_64:
			case AutoCanBusType.eCBT_TD_GM_65:
			case AutoCanBusType.eCBT_TD_GM_XX01:
				mBaseDecorder = new Decoder_TD_GM(this);
				break;
			case AutoCanBusType.eCBT_TD_Mitsubishi_Outlander:
				mBaseDecorder = new TDMitsubishiDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_TD_JEEP:
				mBaseDecorder = new TDJeepDataDecoder(this);
				break;
			case AutoCanBusType.eCBT_TD_NISSAN_14XTRAIL_H:
			case AutoCanBusType.eCBT_TD_NISSAN_14XTRAIL_L:
			case AutoCanBusType.eCBT_TD_NISSAN_16QASHQAI_AUTO:
			case AutoCanBusType.eCBT_TD_NISSAN_16QASHQAI_MANUAL:
			case AutoCanBusType.eCBT_TD_NISSAN_13ALTIMA_AUTO:
			case AutoCanBusType.eCBT_TD_NISSAN_13ALTIMA_MANUAL:
			case AutoCanBusType.eCBT_TD_NISSAN_08_12TEANA_AUTO:
			case AutoCanBusType.eCBT_TD_NISSAN_08_12TEANA_MANUAL:
			case AutoCanBusType.eCBT_TD_NISSAN_11_16TIIDA_AUTO:
			case AutoCanBusType.eCBT_TD_NISSAN_11_16TIIDA_MANUAL:
			case AutoCanBusType.eCBT_TD_NISSAN_18TERRA_AUTO:
			case AutoCanBusType.eCBT_TD_NISSAN_18TERRA_MANUAL:
			case AutoCanBusType.eCBT_TD_NISSAN_PATROL_L:
			case AutoCanBusType.eCBT_TD_NISSAN_PATROL_H:
			case AutoCanBusType.eCBT_TD_NISSAN_TEANA_USA:
			case AutoCanBusType.eCBT_TD_NISSAN_XTRAIL_AIR:
			case AutoCanBusType.eCBT_TD_NISSAN_19XTRAIL_H:
			case AutoCanBusType.eCBT_TD_NISSAN_19XTRAIL_L:
			case AutoCanBusType.eCBT_TD_NISSAN_19TERRA_H:
			case AutoCanBusType.eCBT_TD_NISSAN_19TERRA_L:
			case AutoCanBusType.eCBT_TD_INFINITI_ESQ_AUTO:
			case AutoCanBusType.eCBT_TD_INFINITI_G_AUTO:
			case AutoCanBusType.eCBT_TD_INFINITI_QX50_AUTO:
			case AutoCanBusType.eCBT_TD_INFINITI_06FX:
			case AutoCanBusType.eCBT_TD_INFINITI_08FX:
			case AutoCanBusType.eCBT_TD_INFINITI_14QX70:
			case AutoCanBusType.eCBT_TD_INFINITI_12FX:
				mBaseDecorder = new TDNissanDataDecoder(this);
				break;
            case AutoCanBusType.CBT_DT_TOYOTA_05_07_LANDCRUISER_High:
            case AutoCanBusType.CBT_DT_TOYOTA_05_07_LANDCRUISER_Mid:
            case AutoCanBusType.CBT_DT_TOYOTA_05_07_LANDCRUISER_Low_Manual:
            case AutoCanBusType.CBT_DT_TOYOTA_05_07_LANDCRUISER_Low_Auto:
            case AutoCanBusType.CBT_DT_TOYOTA_07_15_LANDCRUISER_High:
            case AutoCanBusType.CBT_DT_TOYOTA_16_20_LANDCRUISER_High:
            case AutoCanBusType.CBT_DT_TOYOTA_13_Lexus_GX:
            case AutoCanBusType.CBT_DT_TOYOTA_14_Lexus_GX:
                mBaseDecorder = new TDToyotaLexusDecoder(this);
                break;
            case AutoCanBusType.CBT_DT_TOYOTA_12_camry:
            case AutoCanBusType.CBT_DT_TOYOTA_15_camry:
            case AutoCanBusType.CBT_DT_TOYOTA_12_LAND_CRUISE:
            case AutoCanBusType.CBT_DT_TOYOTA_16_LAND_CRUISE:
            case AutoCanBusType.CBT_DT_TOYOTA_09_camry:
            case AutoCanBusType.CBT_DT_TOYOTA_14_LAND_CRUISE:
            case AutoCanBusType.CBT_DT_TOYOTA_15_Highlander_Auto_Air:
            case AutoCanBusType.CBT_DT_TOYOTA_15_Highlander:
            case AutoCanBusType.CBT_DT_TOYOTA_09_Highlander:
            case AutoCanBusType.CBT_DT_TOYOTA_09_Highlander_Auto_Air:
            case AutoCanBusType.CBT_DT_TOYOTA_07_Corolla:
            case AutoCanBusType.CBT_DT_TOYOTA_14_Corolla:
            case AutoCanBusType.CBT_DT_TOYOTA_05_09_REZI:
            case AutoCanBusType.CBT_DT_TOYOTA_09_12_RAV4:
            case AutoCanBusType.CBT_DT_TOYOTA_14_Tundra:
            case AutoCanBusType.CBT_DT_TOYOTA_14_Tundra_manal:
            case AutoCanBusType.CBT_DT_TOYOTA_18_Land_Cruiser:
            case AutoCanBusType.CBT_DT_TOYOTA_18_Land_Cruiser_manal:
            case AutoCanBusType.CBT_DT_TOYOTA_07_15_Land_Cruiser:
            case AutoCanBusType.CBT_DT_TOYOTA_18_camry:
            case AutoCanBusType.CBT_DT_TOYOTA_18_Alphard_Auto_Air:
            case AutoCanBusType.CBT_DT_TOYOTA_15_FORTUNER_Auto_Air:
            case AutoCanBusType.CBT_DT_TOYOTA_16_FORTUNER_Low_Level:
            case AutoCanBusType.CBT_DT_TOYOTA_10_TanTu_auto:
            case AutoCanBusType.CBT_DT_TOYOTA_10_TanTu_manal:
            case AutoCanBusType.CBT_DT_TOYOTA_16_Land_Cruiser_4auto:
            case AutoCanBusType.CBT_DT_TOYOTA_13_Lexus_GX_Toyota_Decoder:
            case AutoCanBusType.CBT_DT_TOYOTA_14_Lexus_GX_Toyota_Decoder:
            case AutoCanBusType.CBT_DT_TOYOTA_09_camry_manal:
            case AutoCanBusType.CBT_DT_TOYOTA_08_Land_Cruiser_4_auto:
            case AutoCanBusType.CBT_DT_TOYOTA_16_Land_Cruiser_4_auto:
            case AutoCanBusType.CBT_DT_TOYOTA_16_FORTUNER:
                mBaseDecorder = new TDToyotaDecoder(this);
                break;
            case AutoCanBusType.eCBT_RAISE_QOROS_3:
                mBaseDecorder = new Raise_Qoros_Decoder(this);
                break;
            case AutoCanBusType.eCBT_BAGOO_FIAT_11_14_500:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_Bravo:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_IDEA:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_PUNTO:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_Fiorino_Qubo:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_Linea:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_Panda:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_Tipo:
            case AutoCanBusType.eCBT_BAGOO_FIAT_03_12Stilo:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_500:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_Strata:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_PSA_Nemo:
            case AutoCanBusType.eCBT_BAGOO_FIAT_14_PSA_Bipper:
            case AutoCanBusType.eCBT_BAGOO_FIAT_13_BPEL_Combo:
                mBaseDecorder=new BAGOO_FIATDecoder(this);
                break;
            case AutoCanBusType.eCBT_LZ_FIAT_07_15_500:
            case AutoCanBusType.eCBT_LZ_FIAT_08_11_Bravo:
            case AutoCanBusType.eCBT_LZ_AlfaRomeo_08_13MITO:
                mBaseDecorder=new LZ_Fiat_Decoder(this);
                break;
            case AutoCanBusType.eCBT_HW_HONGQI_H7:
            case AutoCanBusType.eCBT_HW_HONGQI_21_24EQM5:
                mPacketManager.setPacketType(PacketManager.HEAD_5AA5);
                mBaseDecorder = new Hiword_HongQi_Decoder(this);
                break;
            case AutoCanBusType.eCBT_XZM_TMAS_X1:
                mBaseDecorder = new XZM_TMAS_Decoder(this);
                mPacketManager.setBaudrate(19200);
                break;
            case AutoCanBusType.eCBT_CW_VF3:
                mBaseDecorder=new XZM_VF3_Decoder(this);
                mPacketManager.setBaudrate(19200);
                break;
            case AutoCanBusType.eCBT_XP_SUZUKI_22S_Cross:
            case AutoCanBusType.eCBT_XP_SUZUKI_22Grand_Vitara:
            case AutoCanBusType.eCBT_XP_SUZUKI_22Hyryder:
                mBaseDecorder=new SUZUKI_XP_Decorder(this);
                break;
            case AutoCanBusType.eCBT_XP_Haima_S7:
                mBaseDecorder=new Haima_XP_Decorder(this);
                break;
            case AutoCanBusType.eCBT_Luzheng_Dodge_2013_2018Ram_1500:
                mBaseDecorder=new Dodge_LZ_Decorder(this);
                break;
            case AutoCanBusType.eCBT_HW_Porsche_11_18Cayenne:
                mPacketManager.setPacketType(PacketManager.HEAD_5AA5);
                mBaseDecorder=new HW_Porsche_Decoder(this);
                break;
            case AutoCanBusType.CBT_OD_JEEP_18_20GCommander:
            case AutoCanBusType.CBT_OD_JEEP_20GCommander_Hybrid:
                mBaseDecorder=new OD_JEEP_Decorder(this);
                break;
            case AutoCanBusType.eCBT_XP_CHERY_TIGGO5:
                mBaseDecorder=new XP_Chery_Decorder(this);
                break;
            case AutoCanBusType.eCBT_OD_LOGISTICS_CRRCLightTruck:
                mBaseDecorder=new OD_LOGISTICS_Decorder(this);
                break;
            case AutoCanBusType.eCBT_TD_FORD_16MONDEO:
            case AutoCanBusType.eCBT_TD_FORD_17MONDEO:
            case AutoCanBusType.eCBT_TD_FORD_18MONDEO:
            case AutoCanBusType.eCBT_TD_FORD_2016Explorer:
            case AutoCanBusType.eCBT_TD_FORD_2017Explorer:
            case AutoCanBusType.eCBT_TD_FORD_2015Explorer:
            case AutoCanBusType.eCBT_TD_FORD_2017Explorer_SYNC3:
            case AutoCanBusType.eCBT_TD_FORD_2017Explorer_manual:
            case AutoCanBusType.eCBT_TD_FORD_2016Explorer_manual:
            case AutoCanBusType.eCBT_TD_FORD_2010Taurus_High_Auto:
            case AutoCanBusType.eCBT_TD_FORD_2010Taurus_High_manual:
            case AutoCanBusType.eCBT_TD_FORD_2015Expedition_Auto:
            case AutoCanBusType.eCBT_TD_FORD_2015Expedition_Manual:
            case AutoCanBusType.eCBT_TD_FORD_2014F150:
            case AutoCanBusType.eCBT_TD_FORD_2015F150:
            case AutoCanBusType.eCBT_TD_FORD_2012F150_high:
            case AutoCanBusType.eCBT_TD_FORD_2017F150:
            case AutoCanBusType.eCBT_TD_FORD_2018F150:
            case AutoCanBusType.eCBT_TD_FORD_2014F150_Manual:
            case AutoCanBusType.eCBT_TD_FORD_2015KUGA:
            case AutoCanBusType.eCBT_TD_FORD_2018KUGA:
            case AutoCanBusType.eCBT_TD_FORD_2015Focus:
            case AutoCanBusType.eCBT_TD_FORD_2018Focus:
            case AutoCanBusType.eCBT_TD_FORD_2015Mustang_High:
            case AutoCanBusType.eCBT_TD_FORD_2018Mustang_High:
            case AutoCanBusType.eCBT_TD_FORD_2012Mustang_Low:
            case AutoCanBusType.eCBT_TD_FORD_2012Mustang_High:
            case AutoCanBusType.eCBT_TD_FORD_2015Mustang_Low:
            case AutoCanBusType.eCBT_TD_FORD_2015EDGE:
            case AutoCanBusType.eCBT_TD_FORD_2018EDGE:
            case AutoCanBusType.eCBT_TD_FORD_2010EDGE_Auto:
            case AutoCanBusType.eCBT_TD_FORD_2010EDGE_Manual:
            case AutoCanBusType.eCBT_TD_FORD_2017EDGE:
            case AutoCanBusType.eCBT_TD_FORD_2016Everest:
            case AutoCanBusType.eCBT_TD_FORD_2018Everest:
                mBaseDecorder=new TDFordDecoder(this);
                break;
            case AutoCanBusType.eCBT_Luzheng_24VITO:
                mBaseDecorder=new Lz_Benz_Retain_Box_Decorder(this);
                break;
            case AutoCanBusType.eCBT_RAISE_SAAB_08_9_3:
                mBaseDecorder=new Raise_Saab_Decorder(this);
                break;
			default:
				mBaseDecorder = null;
				break;
		}

		if(mBaseDecorder != null){
			Settings.System.putInt(CanApp.GetInstance().getApplicationContext()
					.getContentResolver(),KEY_CAR_SERIAL_BAUD,mPacketManager.getBaudrate());
		}

		if (SystemInfo.getInstance().hasAtmosphereLamp()) {
			switch (CanApp.GetInstance().getCarCompany()) {
				case AutoCanBusType.Raise:
					atmosphereLampDataDecoder = new RaiseAtmosphereLampDataDecoder(this);
					break;

			}
		}

		if(CanApp.getCanBusType() == AutoCanBusType.eCBT_OTHER_BIKE){
			Settings.System.putInt(CanApp.GetInstance().getApplicationContext()
					.getContentResolver(),KEY_CAR_BATTERY_SHOW,1);

			Settings.System.putInt(CanApp.GetInstance().getApplicationContext()
					.getContentResolver(),KEY_CAR_SPEED_SHOW,1);

			Settings.System.putInt(CanApp.GetInstance().getApplicationContext()
					.getContentResolver(),KEY_CAR_LAMP_SHOW,1);

		}else {
			Settings.System.putInt(CanApp.GetInstance().getApplicationContext()
					.getContentResolver(),KEY_CAR_BATTERY_SHOW,0);

			Settings.System.putInt(CanApp.GetInstance().getApplicationContext()
					.getContentResolver(),KEY_CAR_SPEED_SHOW,0);

			Settings.System.putInt(CanApp.GetInstance().getApplicationContext()
					.getContentResolver(),KEY_CAR_LAMP_SHOW,0);
		}
	}

	class MyModeUncaughtExceptionHandler implements UncaughtExceptionHandler {
		@Override
		public void uncaughtException(Thread thread, Throwable ex) {
			// TODO Auto-generated method stub
			Log.e(TAG, "Mode:" + ex.getMessage());
			thread = null;
			thread = new TimeThread();
			if (thread != null) {
				thread.setUncaughtExceptionHandler(new MyModeUncaughtExceptionHandler());
				thread.start();
			}
		}
	}

	class TimeThread extends Thread {
		int times = 0;

		@Override
		public void run() {
			// TODO Auto-generated method stub
			while (!isInterrupted()) {
				if (mBaseDecorder != null) {
					mBaseDecorder.RequestEvery200ms();

					if (mBaseDecorder != null && mBaseDecorder.getRadarVideoView() != null
							&& (SystemInfo.getInstance().isAC8257()
							|| SystemInfo.getInstance().isMT8163()
							|| SystemInfo.getInstance().isUIS8581()
							|| SystemInfo.getInstance().isSM6225()
							||SystemInfo.getInstance().isT527())) {
						//update radar property
						mRadarDataManager.updateRadarData();
					}
				}
				if (times == 5) {
					times = 0;
					if (mBaseDecorder != null) {
						mBaseDecorder.TimeChangCallBack();
					}
					if (mBaseSecondDecorder != null) {
						mBaseSecondDecorder.TimeChangCallBack();
					}
				}
				times++;
				try {
					Thread.sleep(200);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					Log.e(TAG, " e.InterruptedException();" + e.getMessage());
					break;
				}
			}
		}
	}

	private class ReadThread extends Thread {
		@Override
		public void run() {
			super.run();
			while (!isInterrupted()) {
				int size;
				try {
					if (mInputStream == null) {
						return;
					}
					// 开了CAN BOX 后：android.system.ErrnoException
					if (!is_updating_can_box) {
						size = mInputStream.read(m_ReadBuf);
					} else {
						size = 0;
					}
					/**
					 * AutoTest start
					 * 0xFF 0x55 0x01 0x06 0x00 0x73 0x74 0x61 0x72 0x74 0x26 0x86
					 */
					if (mPacketManager.getBaudrate() == 38400 && size == 12
							&& m_ReadBuf[0] == (byte) 0xFF && m_ReadBuf[1] == (byte) 0x55
							&& m_ReadBuf[8] == (byte) 0x72 && m_ReadBuf[9] == (byte) 0x74
							&& m_ReadBuf[10] == (byte) 0x26 && m_ReadBuf[11] == (byte) 0x86) {
						Log.e(TAG, "AutoTest beg");
						mSerialPort.close();
						Intent intent = new Intent("com.hcn.autotest.START");
						intent.setComponent(new ComponentName("com.hcn.autotest", "com.hcn.autotest.AutoTestReceiver"));
						CanService.this.sendBroadcast(intent);
					} else if (size > 0) {
						Log.i("CanService", "rev: " + Util.byte2HexString(m_ReadBuf,size));
						if (size <= m_ReceiveBuf.length - m_iWritePos) {
							System.arraycopy(m_ReadBuf, 0, m_ReceiveBuf, m_iWritePos, size);
							m_iWritePos += size;
						} else {
							System.arraycopy(m_ReadBuf, 0, m_ReceiveBuf, m_iWritePos, m_ReceiveBuf.length - m_iWritePos);
							System.arraycopy(m_ReadBuf, m_ReceiveBuf.length - m_iWritePos, m_ReceiveBuf, 0, size - (m_ReceiveBuf.length - m_iWritePos));
							m_iWritePos = size - (m_ReceiveBuf.length - m_iWritePos);
						}

						if (m_iWritePos >= m_ReceiveBuf.length) {
							m_iWritePos = 0;
						}

						if (CanApp.log_flag) {
							//can log
							if (CanApp.GetInstance().getLogHandler() != null) {
								Message logmsg = CanApp.GetInstance().getLogHandler().obtainMessage();
								logmsg.obj = m_ReadBuf; //data
								logmsg.what = HCNConstants.UPDATE_CAN_DATA_LOG; //msg
								logmsg.arg1 = size;//length
								logmsg.arg2 = HCNConstants.LOG_TYPE_REV;
								CanApp.GetInstance().getLogHandler().sendMessage(logmsg);
							}
						}
						synchronized (m_ReceiveBuf) {
							m_ReceiveBuf.notify();
						}
					}
				} catch (IOException e) {
					Log.i(TAG, "IOException " + e.getMessage());
					try {
						Thread.sleep(200);
					} catch (InterruptedException e1) {
						Log.i(TAG, "InterruptedException " + e1.getMessage());
					}
				}
			}
		}
	}

	private class AnalyzeThread extends Thread {
		@Override
		public void run() {
			super.run();
			while (!isInterrupted()) {
				synchronized (m_ReceiveBuf) {
					try {
						m_ReceiveBuf.wait();
					} catch (InterruptedException e) {
						Log.e(TAG, " e.printStackTrace();" + e.getMessage());
						break;
					}
				}

				int data = 0;

				while (m_iReadPos != m_iWritePos) {
					data = m_ReceiveBuf[m_iReadPos] & 0xFF;
					try {
						if (!is_updating_can_box) {
							mPacketManager.unpack(data);
						}
					} catch (Exception e) {
						Log.i(TAG, "unpack " + e.getMessage());
					}

					m_iReadPos = (m_iReadPos + 1) % REV_BUF_LEN;
				}
			}
		}
	}

	@Override
	public void onUnpackData(int result, byte ack, byte[] data, int len) {
		if (is_updating_can_box) {
			return;
		}
		if (result == PacketManager.ACK) {
			if (PacketManager.NEED_ACK) {
				if (mPacketManager.getPacketType() == PacketManager.HEAD_AA55
						|| mPacketManager.getPacketType() == PacketManager.HEAD_5AA5) {
					byte[] ackData = {(byte) 0x01, ack, data[1]};
					sendData(ackData, ackData.length);
				} else if (mPacketManager.getPacketType() == PacketManager.HEAD_NONE) {
					//
				} else {
					sendACK(ack);
				}
			}
			mWorkHandler.obtainMessage(0x01, len, 0x00, data).sendToTarget();
		} else if (result == PacketManager.NACK_CHKSUM) {
			if (mPacketManager.getPacketType() == PacketManager.HEAD_AA55
					|| mPacketManager.getPacketType() == PacketManager.HEAD_5AA5) {
				byte[] ackData = {(byte) 0x01, ack, 0x00};
				sendData(ackData, ackData.length);
			} else {
				sendACK(ack);
			}
		}
	}

	public synchronized boolean sendData(byte[] data, int len) {
		//add by lhr: CAN BOX 升级时 CAN APP不发任何数据。

		if (is_updating_can_box) {
			return false;
		}
		boolean result = true;
		try {
			byte[] packet = mPacketManager.pack(data, len);
			if (packet == null) {
				return false;
			}
			if (mOutputStream != null) {
				if (CanApp.log_flag) {
					//can log
					if (CanApp.GetInstance().getLogHandler() != null) {
						Message logmsg = CanApp.GetInstance().getLogHandler().obtainMessage();
						logmsg.obj = data; //data
						logmsg.what = HCNConstants.UPDATE_CAN_DATA_LOG; //msg
						logmsg.arg1 = len;//length
						logmsg.arg2 = HCNConstants.LOG_TYPE_SEND;
						CanApp.GetInstance().getLogHandler().sendMessage(logmsg);
					}
				}
				Log.i("CanService", "send: " + Util.byte2HexString(packet,packet.length));
				mOutputStream.write(packet);
			} else {
				result = false;
			}
		} catch (IOException e) {
			e.printStackTrace();
			result = false;
		} catch (ArrayIndexOutOfBoundsException e) {
			Log.e(TAG, "sendData ArrayIndexOutOfBoundsException");
			e.printStackTrace();
			result = false;
		}
		return result;
	}

	public synchronized void sendACK(byte ack) {
		if (ack == 0x00) {
			return;
		}
        //将ack 放到byte[]中
        byte[] data = new byte[1];
        data[0] = ack;
		try {
			if (mOutputStream != null) {
                if (CanApp.log_flag) {
                    //can log
                    if (CanApp.GetInstance().getLogHandler() != null) {
                        Message logmsg = CanApp.GetInstance().getLogHandler().obtainMessage();
                        logmsg.obj = data; //data
                        logmsg.what = HCNConstants.UPDATE_CAN_DATA_LOG; //msg
                        logmsg.arg1 = data.length;//length
                        logmsg.arg2 = HCNConstants.LOG_TYPE_SEND;
                        CanApp.GetInstance().getLogHandler().sendMessage(logmsg);
                    }
                }
				mOutputStream.write(ack);
                Log.i("CanService", "ack: " +Integer.toHexString(ack & 0xff));
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public class MyBinder extends IAirCtrlServices.Stub {

		public CanService getCanService() {
			return CanService.this;
		}

		@Override
		public void airCtrl(int ctrl_id, int action) throws RemoteException {
			dealAirCtrl(ctrl_id, action);
		}

		@Override
		public void registerCallBack(IAirCallBack callBack) throws RemoteException {
			Log.i(TAG, " registerCallBack -- " + callBack);
			getCanService().registerCallBack(callBack);
		}

		@Override
		public void unRegisterCallBack(IAirCallBack callBack) throws RemoteException {
			Log.i(TAG, " unRegisterCallBack -- " + callBack);
			getCanService().unRegisterCallBack(callBack);
		}
	}

	private ArrayList<IAirCallBack> list_call_back = new ArrayList<>();

	public void registerCallBack(IAirCallBack callBack) {
		if (callBack != null && !list_call_back.contains(callBack)) {
			list_call_back.add(callBack);
		}
	}

	public void unRegisterCallBack(IAirCallBack callBack) {
		if (callBack != null && list_call_back.contains(callBack)) {
			list_call_back.remove(callBack);
		}
	}

	public void updateAirMsg(AIR bean) throws RemoteException {
		Log.i(TAG, "list_call_back size" + list_call_back.size());
		for (IAirCallBack callBack : list_call_back) {
			try {
				callBack.CallBackEvent(bean);
			} catch (Exception e) {
				Log.i(TAG, "err " + e.getMessage());
			}
		}
	}

	/**
	 * 在can box 升级中 不进行数据读取操作。
	 */
	private boolean is_updating_can_box = false;

	public class CanBroadcastReceiver extends BroadcastReceiver {
		@Override
		public void onReceive(Context context, Intent intent) {
			String action = intent.getAction();
			if (REQUEST_SERIALPORT.equals(action)) {
				is_updating_can_box = true;
				mSerialPort.close();
			} else if (RELEASE_SERIALPORT.equals(action)) {
				is_updating_can_box = false;
				mSerialPort.openSerialPort(new File(mPortPath), mPacketManager.getBaudrate());
			} else if (HCNConstants.ACTION_HCN_OUTDOOR_TEMP.equals(action)) {
				String out_door_temp = intent.getStringExtra(HCNConstants.KEY_EXTRA_OUTDOOR_TEMP);
				Log.i(TAG, "out door temp is " + out_door_temp);
			} else if (HCNConstants.AIR_CTRL.ACTION_AIR_CTRL.equals(action)) {
				/**
				 * adb test
				 * am broadcast -a action.hcn.air.control --es key.air.control.event 1  --ei key.air.control.value 2
				 * am broadcast -a action.hcn.air.control --es key.air.control.event 0  --ei key.air.control.value 2
				 */
				int event = intent.getIntExtra(HCNConstants.AIR_CTRL.KEY_AIR_CTRL_EVENT, 0);
				int value = intent.getIntExtra(HCNConstants.AIR_CTRL.KEY_AIR_CTRL_VALUE, -1);

				MotionEvent event_obtain = null;
				if (event == MotionEvent.ACTION_DOWN) {
					event_obtain = MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN,
							0.0f, 0.0f, 0);
				} else if (event == MotionEvent.ACTION_UP) {
					event_obtain = MotionEvent.obtain(0, 0, MotionEvent.ACTION_UP,
							0.0f, 0.0f, 0);
				}
				dealAirCtrl(value, event);

				Log.i(TAG, "air event atcion " + event_obtain.getAction());
				Log.i(TAG, "air value " + value);
				event_obtain = null;
			}
		}
	}

	View view = null;

	private void dealAirCtrl(int value, int action) {
		MotionEvent event_obtain = null;
		if (action == MotionEvent.ACTION_DOWN) {
			event_obtain = MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN,
					0.0f, 0.0f, 0);
		} else if (action == MotionEvent.ACTION_UP) {
			event_obtain = MotionEvent.obtain(0, 0, MotionEvent.ACTION_UP,
					0.0f, 0.0f, 0);
		}

		if (view == null) {
			view = new View(CanApp.GetInstance().getApplicationContext());
		}
		switch (value) {
			case HCNConstants.AIR_CTRL.AIR_POWER:
				view.setId(R.id.air_set_air_off_on);
				break;
			case HCNConstants.AIR_CTRL.AIR_FAN_ADD:
				view.setId(R.id.air_set_fan_add);
				break;
			case HCNConstants.AIR_CTRL.AIR_FAN_DEC:
				view.setId(R.id.air_set_fan_dec);
				break;
			case HCNConstants.AIR_CTRL.AIR_LEFT_TEMP_ADD:
				view.setId(R.id.air_set_left_t_add);
				break;
			case HCNConstants.AIR_CTRL.AIR_LEFT_TEMP_DEC:
				view.setId(R.id.air_set_left_t_dec);
				break;
			case HCNConstants.AIR_CTRL.AIR_RIGHT_TEMP_ADD:
				view.setId(R.id.air_set_right_t_add);
				break;
			case HCNConstants.AIR_CTRL.AIR_RIGHT_TEMP_DEC:
				view.setId(R.id.air_set_right_t_dec);
				break;
			case HCNConstants.AIR_CTRL.AIR_LEFT_CHAIR_HEAT:
				view.setId(R.id.air_set_left_heat);
				break;
			case HCNConstants.AIR_CTRL.AIR_RIGHT_CHAIR_HEAT:
				view.setId(R.id.air_set_right_heat);
				break;
			case HCNConstants.AIR_CTRL.AIR_AUTO:
				view.setId(R.id.air_set_auto);
				break;
			case HCNConstants.AIR_CTRL.AIR_DUAL:
				view.setId(R.id.air_set_dual);
				break;
			case HCNConstants.AIR_CTRL.AIR_WIND_MODE:
				view.setId(R.id.air_set_wind_mode);
				break;
			case HCNConstants.AIR_CTRL.AIR_AC:
				view.setId(R.id.air_set_ac);
				break;
			case HCNConstants.AIR_CTRL.AIR_CYCLE:
				view.setId(R.id.air_set_cycle_btn);
				break;
			case HCNConstants.AIR_CTRL.AIR_FRONT_DIS_FOG:
				view.setId(R.id.air_set_fornt_heat);
				break;
			case HCNConstants.AIR_CTRL.AIR_REAR_DIS_FOG:
				view.setId(R.id.air_set_back_heat);
				break;
			default:
				view.setId(-1);
				break;
		}

		mBaseDecorder.callBackOnTouch(view, event_obtain);
	}

}
