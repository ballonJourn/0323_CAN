package com.hcn.util;

/**
 * Created by lhr on 2020/3/26.
 */

public class HCNConstants {
    public static String TAG="AutoCan_";
    /**
     * 3651 platform
     */
    public final static String SYS_MT3561="evb3561sv_w_65_m0";
    /**
     *AC8227L  platform
     */
    public final static String SYS_AC8227L="8227L_demo";
    /**
     * MT2712 platform
     */
    public final static String SYS_MT2712="car_mt2712";
    /**
     * AC8257 platform
     */
    public final static String SYS_AC8257_HEAD="ac8257_demo";

	/**
	 * tb8163p3_bsp platform
	 */
	public final static String SYS_MT8163_HEAD="tb8163p3";
	/**
	 * 8321 platform
	 */
	public final static String SYS_MT8321_HEAD="tb8321p2";
	/**
	 * SM6225 platform
	 */
	public final static String SYS_SM6225_HEAD = "bengal_515";
	/**
	 * uis8581 platform
	 */
	public final static String SYS_UIS8581_HEAD="uis8581";
    /**
     * T527 platform
     */
    public final static String SYS_T527_HEAD = "t527";

    /**
     * rk3326 platform
     */
    public final static String SYS_RK3326_HEAD = "rk3326_pie";

    /**
     * name of 1280x720 resolution
     */
    public final static String RESOLUTION_1280_720="1280x720";
    /**
     * name of 720x1280 resolution
     */
    public final static String RESOLUTION_720_1280 ="720x1280";
    /**
     * name of 800x1280 resolution
     */
    public final static String RESOLUTION_800_1280 ="800x1280";
    /**
     * name of 1600x720 resolution
     */
    public final static String RESOLUTION_1600_720="1600x720";
    /**
     * name of 1600x600 resolution
     */
    public final static String RESOLUTION_1600_600="1600x600";
    /**
     * name of 1560x720 resolution
     */
    public final static String RESOLUTION_1560_720="1560x720";
    /**
     * name of 960x480 resolution
     */
    public final static String RESOLUTION_960_360="960x360";
    /**
     * name of 1280x480 resolution
     */
    public final static String RESOLUTION_1280_480="1280x480";
    /**
     * name of 2000x1200 resolution
     */
    public final static String RESOLUTION_2000_1200="2000x1200";
    /**
     * name of 1200x2000 resolution
     */
    public final static String RESOLUTION_1200_2000="1200x2000";
    /**
     * name of 1600x720 resolution
     */
    public final static String RESOLUTION_1920_720="1920x720";
    /**
     * name of 1280x800 resolution
     */
    public final static String RESOLUTION_1280_800="1280x800";
    /**
     * name of 1360x800 resolution
     */
    public final static String RESOLUTION_1360_800="1360x800";
    /**
     * name of 800x400 resolution
     */
    public final static String RESOLUTION_800x480="800x480";
    /**
     * name of 960x1280 resolution
     */
    public final static String RESOLUTION_960x1280="960x1280";
    /**
     * name of 1920x1200 resolution
     */
    public final static String RESOLUTION_1920x1200="1920x1200";
    /**
     * name of 2400x896 resolution
     */
    public final static String RESOLUTION_2400x896="2400x896";
    /**
     * name of 1920x860 resolution
     */
    public final static String RESOLUTION_1920x860="1920x860";
    /**
     * name of 1024x600 resolution
     */
    public final static String RESOLUTION_1024X600="1024x600";
    /**
     * name of 768x1024 resolution
     */
    public final static String RESOLUTION_768x1024="768x1024";


    public final static String ACTION_LOCKED_BOOT_COMPLETED_AC8227L="android.intent.action.LOCKED_BOOT_COMPLETED";
    public final static String ACTION_BOOT_COMPLETED="android.intent.action.BOOT_COMPLETED";
    public final static String CAN_UPDATE_URL_HEAD="http://www.hcn2000.com/uploadsoft/cheji/";
    public static class VERSION_CODES {
        public static final int BASE = 1;
        public static final int BASE_1_1 = 2;
        public static final int CUPCAKE = 3;
        public static final int CUR_DEVELOPMENT = 10000;
        public static final int DONUT = 4;
        public static final int ECLAIR = 5;
        public static final int ECLAIR_0_1 = 6;
        public static final int ECLAIR_MR1 = 7;
        public static final int FROYO = 8;
        public static final int GINGERBREAD = 9;
        public static final int GINGERBREAD_MR1 = 10;
        public static final int HONEYCOMB = 11;
        public static final int HONEYCOMB_MR1 = 12;
        public static final int HONEYCOMB_MR2 = 13;
        public static final int ICE_CREAM_SANDWICH = 14;
        public static final int ICE_CREAM_SANDWICH_MR1 = 15;
        public static final int JELLY_BEAN = 16;
        public static final int JELLY_BEAN_MR1 = 17;
        public static final int JELLY_BEAN_MR2 = 18;
        public static final int KITKAT = 19;
        public static final int KITKAT_WATCH = 20;
        public static final int LOLLIPOP = 21;
        public static final int LOLLIPOP_MR1 = 22;
        public static final int M = 23;
        public static final int N = 24;
        public static final int N_MR1 = 25;
        public static final int O = 26;
        public static final int O_MR1 = 27;
        public static final int P = 28;
    }

    /**
     * 接收 数据的log
     */
    public static final int LOG_TYPE_REV=1;
    /**
     * 发送数据的log
     */
    public static final int LOG_TYPE_SEND=2;
    /**
     * 刷新协议数据 log
     */
    public static final int UPDATE_CAN_DATA_LOG=0;
    /**
     * 显示抓协议log的最大行数，达到最大行数后自动回滚
     */
    public static final int MAX_LOG_DATA_LINE = 300;

    public static String SETTINGS_CAN_MSG="hcnhw/can_type_msg";


    /**
     * 360 车速系统属性名
     */
    public static String AVM_SPEED="persist.vendor.cem.speed";
    /**
    左转 2 转 。1正常。0 转向不走协议
     */
    public static String AVM_TURN_LEFT="persist.vendor.cem.light0";
    /**
     * 右转 2 转 。1正常。
     */
    public static String AVM_TURN_RIGHT="persist.vendor.cem.light1";
    /**
     * 双闪 2 转 。1正常。
     */
    public static String AVM_TURN_WARN="persist.vendor.cem.light2";
    /**
     * 左前雷达LF
     */
    public static String AVM_LF_RADAR="persist.vendor.cem.radar0";
    /**
     * 雷达
     * 左前中LMF
     */
    public static String AVM_LMF_RADAR="persist.vendor.cem.radar1";
    /**
     * 雷达
     * 右前中RMF
     */
    public static String AVM_RMF_RADAR="persist.vendor.cem.radar2";
    /**
     * 右前RF
     */
    public static String AVM_RF_RADAR="persist.vendor.cem.radar3";
    /**
     * 雷达
     * 左后LB
     */
    public static String AVM_LB_RADAR="persist.vendor.cem.radar4";
    /**
     * 雷达
     * 左中后LMB
     */
    public static String AVM_LMB_RADAR="persist.vendor.cem.radar5";
    /**
     * 雷达
     * 右中后RMB
     */
    public static String AVM_RMB_RADAR="persist.vendor.cem.radar6";
    /**
     * 雷达
     * 右后RB
     */
    public static String AVM_RB_RADAR="persist.vendor.cem.radar7";

    /**
     * 车门 2：开。1：关
     * 左前门
     */
    public static String DOOR_LEFT_FRONT="persist.vendor.cem.cardoor1";
    /**
     * 车门
     * 右前门
     */
    public static String DOOR_RIGHT_FRONT="persist.vendor.cem.cardoor2";
    /**
     * 车门
     * 左后门
     */
    public static String DOOR_LEFT_REAR="persist.vendor.cem.cardoor3";
    /**
     * 车门
     * 右后门
     */
    public static String DOOR_RIGHT_REAR="persist.vendor.cem.cardoor4";
    /**
     * 车门
     * 后尾箱
     */
    public static String DOOR_REAR="persist.vendor.cem.cardoor5";
    /**
     * 轨迹 persist.vendor.cem.angle
     */
    public static String DYNAMIC_LINE_ANGLE="persist.vendor.cem.angle";
    /**
     * has avm
     * 0:需要带雷达显示
     * 1:鑫源泉 不能显示雷达轨迹等等，只用360 自带的。
     * 2:杰发 不能显示雷达轨迹等等，只用360 自带的。
     * 其他：
     */
    public static String AVM_TYPE="ro.vendor.sys.avm.type";
    /**
     * property of speed value from can or gps
     * 1:from can
     * others :GPS or ...
     */
    public static String SPEED_FROM_CAN="persist.sys.cem.speed.from.can";

    /**
     * time of dismiss air ctrl
     */
    public static int DISSMISS_AIR_CTRL_TIME=10*1000;

    public static String ACTION_HCN_OUTDOOR_TEMP="hcn.air.outdoor_temp";
    public static String KEY_EXTRA_OUTDOOR_TEMP="hcn.air.extra.outdoor_temp";
    public static String ACTION_INIT_CAN="action.hcn.initcan";
    public static String ACTION_UNBIND_CAN="action.hcn.ubindcan";

    public interface AIR_CTRL{
        public static final String ACTION_AIR_CTRL="action.hcn.air.control";
        public static final String KEY_AIR_CTRL_EVENT="key.air.control.event";
        public static final String KEY_AIR_CTRL_VALUE="key.air.control.value";
        /**
         * power
         */
        public static final int AIR_POWER=1;
        /**
         * 风量+
         */
        public static final int AIR_FAN_ADD=2;
        /**
         * 风量-
         */
        public static final int AIR_FAN_DEC=3;
        /**
         * 左温度+
         */
        public static final int AIR_LEFT_TEMP_ADD=4;
        /**
         * 左温度-
         */
        public static final int AIR_LEFT_TEMP_DEC=5;
        /**
         * 右温度+
         */
        public static final int AIR_RIGHT_TEMP_ADD=6;
        /**
         * 右温度-
         */
        public static final int AIR_RIGHT_TEMP_DEC=7;
        /**
         * 内外循环
         */
        public static final int AIR_CYCLE=8;
        /**
         *前窗除雾
         */
        public static final int AIR_FRONT_DIS_FOG=9;
        /**
         *后窗除雾
         */
        public static final int AIR_REAR_DIS_FOG=10;
        /**
         *左座椅加热
         */
        public static final int AIR_LEFT_CHAIR_HEAT=11;
        /**
         *右座椅加热
         */
        public static final int AIR_RIGHT_CHAIR_HEAT=12;
        /**
         *左座椅吹风
         */
        public static final int AIR_LEFT_CHAIR_WIND=11;
        /**
         *右座椅吹风
         */
        public static final int AIR_RIGHT_CHAIR_WIND=12;
        /**
         *AUTO
         */
        public static final int AIR_AUTO=13;
        /**
         *DUAL
         */
        public static final int AIR_DUAL=14;
        /**
         * 风模式
         */
        public static final int AIR_WIND_MODE=15;
        /**
         *AC
         */
        public static final int AIR_AC=16;
    }

    public static final String ACTION_START_CAMERA = "hcn.start.car.camera";

    public class SettingsConstant{

        /**
         * 瞬时速度。由于之前使用的是该KEY，KEY名保持一致：car_speed_value ,CP&& AA认证用的是瞬时速度
         */
        public static final String KEY_INSTANT_SPEED="car_speed_value";
        /**
         * 平均速度
         */
        public static final String KEY_AVERAGE_SPEED="key_can_average_speed";
        /**
         * 0:km/h 默认
         * 1:MPH
         */
        public static final String KEY_INSTANT_SPEED_UNIT="key_can_speed_unit";
        /**
         * 档位
         */
        public static final String KEY_GEAR_MODE="key_can_gear";

        //档位说明：
        /**
         * 无效档位
         */
        public static final int GEAR_ERR=-1;
        /**
         * N档
         */
        public static final int GEAR_NEUTRAL = 0;
        public static final int GEAR_1 = 1;
        public static final int GEAR_2 = 2;
        public static final int GEAR_3 = 3;
        public static final int GEAR_4 = 4;
        public static final int GEAR_5 = 5;
        public static final int GEAR_6 = 6;
        public static final int GEAR_7 = 7;
        public static final int GEAR_8 = 8;
        public static final int GEAR_9 = 9;
        public static final int GEAR_10 = 10;
        /**
         * D 挡
         */
        public static final int GEAR_DRIVE = 100;
        /**
         * P 档
         */
        public static final int GEAR_PARK = 101;
        /**
         * R 档
         */
        public static final int GEAR_REVERSE = 102;
        /**
         * S 档
         */
        public static final int GEAR_S = 103;
        /**
         * L 档
         */
        public static final int GEAR_L = 104;

    }
}
