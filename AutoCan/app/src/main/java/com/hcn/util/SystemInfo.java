package com.hcn.util;

import android.graphics.Point;
import android.util.Log;
import android.view.WindowManager;
import com.hcn.autocan.CanApp;

/**
 * 1:get the system produce information ,to check which platform is ?
 * 2:get other information of system ,such as mcu version ,system version ...
 * Created by lhr on 2020/3/21.
 */

public class SystemInfo {
    private String TAG="SystemInfo_";
    private boolean resolution_960x360=false;
    private boolean resolution_1280x480=false;
    private boolean resolution_1560x720=false;
    private boolean resolution_1920x860=false;
    private boolean resolution_1920x720=false;
    private boolean resolution_1600x720=false;
    private boolean resolution_1280X720=false;
    private boolean resolution_720x1280=false;
    private boolean resolution_1280X800=false;
    private boolean resolution_1360X800=false;
    private boolean resolution_800X1280=false;
    private boolean resolution_800x480=false;
    private boolean resolution_960x1280=false;
    private boolean resolution_1024x600=false;
    private boolean resolution_2000x1200=false;
    private boolean resolution_1200x2000=false;
    private boolean resolution_1920x1200=false;
    private boolean resolution_2400x896=false;
    private boolean resolution_1600x600=false;
    private boolean resolution_768x1024=false;
    private static SystemInfo instance=null;
    private boolean isPlatformAC8227L;
    private boolean isPlatformAC8257;
    private boolean isPlatformMT2712;
    private boolean isPlatformMT3516;
    private boolean isPlatformMT8163;
    private boolean isPlatformMT8321;
    private boolean isPlatformSM6225;
    private boolean isPlatformUIS8581;
    private boolean isPlatformT527;
    private boolean isPlatformRK3326;
    private boolean hasAVM;
    private boolean hasCommonDecoder;

    public boolean isHasAtmosphereLamp() {
        return hasAtmosphereLamp;
    }

    /**
     * 在不需要氛围灯的的Decoder中设置为false
     */
    public void setHasAtmosphereLamp(boolean hasAtmosphereLamp) {
        this.hasAtmosphereLamp = hasAtmosphereLamp;
    }

    private boolean hasAtmosphereLamp =true;
    private SystemInfo(){
        // init 1280x720 resolution
        if(HCNConstants.RESOLUTION_1280_720.equals(getResolution())){
            resolution_1280X720=true;
        }
        if(HCNConstants.RESOLUTION_720_1280.equals(getResolution())){
            resolution_720x1280=true;
        }
        if(HCNConstants.RESOLUTION_1600_720.equals(getResolution())){
            resolution_1600x720 = true;
        }
        if(HCNConstants.RESOLUTION_1600_600.equals(getResolution())){
            resolution_1600x600 = true;
        }
        if(HCNConstants.RESOLUTION_1560_720.equals(getResolution())){
            resolution_1560x720 = true;
        }
        if(HCNConstants.RESOLUTION_960_360.equals(getResolution())){
            resolution_960x360 = true;
        }
        if(HCNConstants.RESOLUTION_1280_480.equals(getResolution())){
            resolution_1280x480 = true;
        }
        if(HCNConstants.RESOLUTION_1920_720.equals(getResolution())){
            resolution_1920x720 = true;
        }
        if(HCNConstants.RESOLUTION_1280_800.equals(getResolution())){
            resolution_1280X800=true;
        }
        if(HCNConstants.RESOLUTION_1360_800.equals(getResolution())){
            resolution_1360X800=true;
        }
        if(HCNConstants.RESOLUTION_800_1280.equals(getResolution())){
            resolution_800X1280=true;
        }
        if(HCNConstants.RESOLUTION_800x480.equals(getResolution())){
            resolution_800x480=true;
        }
        if(HCNConstants.RESOLUTION_960x1280.equals(getResolution())){
            resolution_960x1280=true;
        }
        if(HCNConstants.RESOLUTION_1024X600.equals(getResolution())){
            resolution_1024x600=true;
        }
        if(HCNConstants.RESOLUTION_2000_1200.equals(getResolution())){
            resolution_2000x1200=true;
        }
        if(HCNConstants.RESOLUTION_1200_2000.equals(getResolution())){
            resolution_1200x2000=true;
        }
        if(HCNConstants.RESOLUTION_1920x1200.equals(getResolution())){
            resolution_1920x1200 = true;
        }
        if(HCNConstants.RESOLUTION_2400x896.equals(getResolution())){
            resolution_2400x896 = true;
        }
        if(HCNConstants.RESOLUTION_1920x860.equals(getResolution())){
            resolution_1920x860 = true;
        }
        if(HCNConstants.RESOLUTION_768x1024.equals(getResolution())){
            resolution_768x1024 = true;
        }
        String sys_product=getSystemProduct();
        if(HCNConstants.SYS_AC8227L.equals(sys_product)){
            isPlatformAC8227L=true;
        }

        if(HCNConstants.SYS_MT3561.equals(sys_product)){
            isPlatformMT3516=true;
        }
        if(sys_product.startsWith(HCNConstants.SYS_MT8163_HEAD)){
            isPlatformMT8163=true;
        }
        if(sys_product.startsWith(HCNConstants.SYS_MT8321_HEAD)){
            isPlatformMT8321=true;
        }
        if(sys_product.startsWith(HCNConstants.SYS_SM6225_HEAD)){
            isPlatformSM6225=true;
        }

        if(HCNConstants.SYS_MT2712.equals(sys_product)){
            isPlatformMT2712=true;
        }
        if(sys_product.startsWith(HCNConstants.SYS_AC8257_HEAD)){
            isPlatformAC8257=true;
        }

        if(sys_product.startsWith(HCNConstants.SYS_UIS8581_HEAD)){
            isPlatformUIS8581=true;
        }

        if(sys_product.startsWith(HCNConstants.SYS_T527_HEAD)) {
            isPlatformT527 = true;
        }

        if(sys_product.startsWith(HCNConstants.SYS_RK3326_HEAD)) {
            isPlatformRK3326 = true;
        }

        String has_avm=Utility.getSystemProperty(HCNConstants.AVM_TYPE,"0");
        Util.setProperties();
        Log.i(TAG,"avm type  "+has_avm);
        if("1".equals(has_avm)){
            hasAVM=true;
        }else{
            hasAVM=false;
        }

        if("0".equals(has_avm)){
            hasCommonDecoder = false;
        }else {
            hasCommonDecoder = true;
        }
    }
    public  static SystemInfo getInstance(){
        if(instance==null){
            instance=new SystemInfo();
        }
        return instance;
    }

    /**
     * platform is AC8227L
     * @return
     */
    public boolean isAC8227L(){
        return isPlatformAC8227L;
    }

    /**
     * platform is MT8561
     * @return
     *
     */
    public boolean isMT3561(){
        return isPlatformMT3516;
    }

    /**
     * platform is MT2712
     * @return
     */
    public boolean isMT2712(){
        return isPlatformMT2712;
    }

    /**
     * platform is AC8257
     * @return
     */
    public boolean isAC8257(){
        return isPlatformAC8257;
    }

    /**
     * platform is MT8163
     * @return
     */
    public boolean isMT8163(){
        return isPlatformMT8163;
    }
    /**
     * platform is MT8321
     * @return
     */
    public boolean isMT8321(){
        return isPlatformMT8321;
    }

    public boolean isSM6225(){
        return isPlatformSM6225;
    }

    /**
     * platform is UIS8581
     * @return
     */
    public boolean isUIS8581(){
        return isPlatformUIS8581;
    }

    public boolean isT527(){
        return isPlatformT527;
    }

    public boolean isRK3326(){
        return isPlatformRK3326;
    }
    /**
     * get the system produce to identify platform .default is AC8227L  :8227L_demo
     * 1、MT3561：  name is evb3561sv_w_65_m0
     * 2、MT2712： name is car_mt2712
     * @return
     */
    public String getSystemProduct(){
        String sys_product =Utility.getSystemProperty("ro.build.product",HCNConstants.SYS_AC8227L);
         Log.i(TAG,"system product "+sys_product);
        return sys_product;
    }

    WindowManager mWindowManager;

    /**
     * get the resolution
     * format:such as 1024x600 ,1280x720 etc...
     * @return
     */
    public String getResolution(){
        if (mWindowManager == null) {
            mWindowManager = ((WindowManager)  CanApp.GetInstance().getApplicationContext().getSystemService("window"));
        }
        Point outSize = new Point();
        mWindowManager.getDefaultDisplay().getRealSize(outSize);
        int x = outSize.x;
        int y = outSize.y;
        Log.w(TAG, "x = " + x + ",y = " + y);
        return x+"x"+y;

    }

    /**
     * 如果带360全景 则不显示雷达
     * @return
     */
    public boolean hasAVM(){
        return hasAVM;
    }

    /**
     * 如果带360全景,盲区辅助 则需要解析睿志诚公共部分协议
     * @return
     */
    public boolean hasCommonDecoder(){
        return hasCommonDecoder;
    }

    /**
     * 如果带氛围灯 返回true
     *
     * @return
     */

    public boolean hasAtmosphereLamp() {
        return hasAtmosphereLamp;
    }

    public boolean is1280X720(){
        return resolution_1280X720;
    }
    public boolean is800x480(){
        return resolution_800x480;
    }
    public boolean is1024x600(){
        return resolution_1024x600;
    }
    public boolean is1280x800(){
        return resolution_1280X800;
    }
    public boolean is1360x800(){
        return resolution_1360X800;
    }
    public boolean is2000x1200() {return resolution_2000x1200;}
    public boolean is1200x2000() {return resolution_1200x2000;}
    public boolean is1600x720() {return resolution_1600x720;}
    public boolean is1600x600() {return resolution_1600x600;}
    public boolean is1920x720() {
        return resolution_1920x720;
    }
    public boolean is1560x720(){ return resolution_1560x720; }
    public boolean is1920x1200(){ return resolution_1920x1200; }
    public boolean is1920x860(){ return resolution_1920x860; }
    public boolean is2400x896(){ return resolution_2400x896; }
    public boolean is960x360(){ return resolution_960x360; }
    public boolean is1280x480(){ return resolution_1280x480;}
    public boolean is960x1280(){ return resolution_960x1280; }
    public boolean is720x1280(){return resolution_720x1280;}
    public boolean is800x1280(){
        return resolution_800X1280;
    }
    public boolean is768x1024(){
        return resolution_768x1024;
    }
}
