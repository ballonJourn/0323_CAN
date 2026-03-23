package com.hcn.autocan.hiworld.gm.air;
/**
 * 
 * @author linhuorong
 *20180423
 *
 */
public interface IAir {

	/**
	 * 
	 * @param powerFlag 0 or 1 
	 * 0:close 
	 * 1:open
	 */
	public void airPower(int powerFlag); 
	/**
	 * 
	 * @param wind_level value
	 * the level of air . adapter the level auto.
	 */
	public void windLevel(int wind_level);
	
	/**
	 * 
	 * @param max   the max level of wind
	 */
	public void windLevelMax(int max);
 
	/**
	 * 
	 * @param wind_mode
	 * wind mode 
	 */
	public void windMode(int wind_mode);
	/**
	 * 
	 * @param bigAutoFlag 0 or 1
	 * 0:close
	 * 1:open
	 */
	public void BigAuto(int bigAutoFlag); 
	/**
	 * 
	 * @param smallAutoFlag 0 or 1 
	 * 0:close
	 * 1:open
	 */
	public void SmallAuto(int smallAutoFlag); 
	/**
	 * 
	 * @param accFlag 0 or 1 
	 * 0:close
	 * 1:open
	 */
	public void AC(int accFlag);

	/**
	 * LOW
	 * @param lowFlag 0 or 1
	 * 0:close
	 * 1:open
	 */
	public void LOW(int lowFlag);

	/**
	 * HI
	 * @param hiFlag 0 or 1
	 * 0:close
	 * 1:open
	 */
	public void HI(int hiFlag);

	/**
	 * 前玻璃加热
	 * @param glassFrontFlag 0 or 1
	 * 0:close
	 * 1:open
	 */
	public void GlassFrontGlass(int glassFrontFlag);

	/**
	 * 后视镜加热
	 * @param mirrorBackFlag 0 or 1
	 * 0:close
	 * 1:open
	 */
	public void MirrorBackGlass(int mirrorBackFlag);

	public void LockRear(int mLock);
	
	/**
	 * 
	 * @param cycle_mode
	/**
	 * 1:in
	 * 2:out 
	 * 3:auto 
	 * @param nCycle
	 */ 
	public void cycleMode(int cycle_mode);
	 
  /**
   * 
   * @param leftTempNum 
   * @param unit
   * 0: C  default
   * 1:F 
   */
	public void setLeftTemp(String leftTempNum);
	/**
	 * 
	 * @param rightTempNum
	 * @param unit
	 * 0: C  default.
	 * 1: F
	 */
	public void setRightTempValue(float rightTempValue);
	/**
	 *
	 * @param leftTempNum
	 * @param unit
	 * 0: C  default
	 * 1:F
	 */
	public void setLeftTempValue(float leftTempValue);
	/**
	 *
	 * @param rightTempNum
	 * @param unit
	 * 0: C  default.
	 * 1: F
	 */
	public void setRightTemp(String rightTempNum);
	/**
	 * refresh UI
	 */
	public void refreshAirUI();
	
	/**
	 * 
	 * @param dual and sync
	 * 0:close default.
	 * 1:open 
	 */
	public void dual(int dual);
	public int getDual();

	/**
	 *
	 * @param flow and sync
	 * 00b: 不显示
	 * 01b：DIFFUSE
	 * 10b：MEDIUM
	 * 11b：FOCUS
	 */
	public void flow(int flow);
	public int getFlow();

	/**
	 * manual
	 * @param manual
	 */
	public void setManual(int manual);
	public int getManual();
	/**
	 * 
	 * @param rear
	 * 0:rear
	 * 1:
	 */
	public void rear(int rear); 
	public int getRear();
	public void airDisplay(int mDisplay);
	public int getAirDisplay();
	/**
	 * 前窗除雾 前除霜
	 * 0:close 
	 * 1:open
	 */
	public void frontDisFog(int frontDisFog);
	public int getFrontDisFog();

	/**
	 *   超级后除霜
	 * @param frontWinHeatSp
	 */
	public void frontWinHeatSp(int frontWinHeatSp);
	public int getFrontWindHeatSp();
	/**
	 * 后窗除雾 后除霜
	 * @param rearDisFog
	 */
	public void rearDisFog(int rearDisFog);
	public int getRearDisFog();

	/**
	 * 自动除雾
	 * @param autoDisFog
	 */
	public void autoDisFog(int autoDisFog);
	public int getAutoDisFog();

	/**
	 * AUTO UPPER VENT
	 * @param autoDisFog
	 */
	public void autoUpperVent(int autoDisFog);
	public int getAutoUpperVent();

	/**
	 * 方向盘座椅加热
	 * @param steerChairHeat
	 */
	public void steerChairHeat(int steerChairHeat);
	public int getSteerChairHeat();

	/**
	 * 左座椅加热
	 * @param leftChairHeat
	 */
	public void leftChairHeat(int leftChairHeat);
	public int getLeftChairHeat();

	/**
	 * 左座椅吹风
	 * @param leftChairWind
	 */
	public void leftChairWind(int leftChairWind);
	public int getLeftChairWind();

	/**
	 * 右座椅加热
	 * @param rightChairHeat
	 */
	public void rightChairHeat(int rightChairHeat);
	public int getRightChairHeat();

	/**
	 * 右座椅吹风
	 * @param rightChairWind
	 */
	public void rightChairWind(int rightChairWind);
	public int getRightChairWind();
	
	//左右托腰
	public void leftWaist(int leftWaist);
	public int getLeftWaist();
	    
	public void rightWaist(int rightWaist);
	public int getRightWaist();
	
	//左右按摩
	public void leftMassage(int leftMassage);
	public int getLeftMassage();
	        
	public void rightMassage(int rightMassage);
	public int getRightMassage();
	
	public void autoMode(int autoMannul);
	public int getAutoMode();
	public int getPowerFlag() ;
	public int getLockRear();
	public int getWind_level() ;
	public int getWindMode() ;
	public int getWindModeRight();
	public void setWindModeRight(int windModeRight);
	public int getBigAutoFlag();
	public int getSmallAutoFlag();
	public int getACFlag();
	public int getLOWFlag();
	public int getHIFlag();
	public int getGlassFrontFlag();
	public int getMirrorBackFlag();
	/**
	 * 1:in
	 * 2:out 
	 * 3:auto 
	 * @param nCycle
	 */
	public int getCycleMode() ;
	public String getLeftTempNum();
	public String getRightTempNum() ;
	public float getLeftTempValue();
	public float getRightTempValue() ;
	public void setUnit(int unit);
	public int getUnit() ;
	public int getWindLevMax();
	
	public void Sync(int sync);
	public int getSyncFlag();
	
	public void ACMax(int ACMax);
	public int getACMax();
	
	public int[] getInvisibleID() ;
	public void setInvisibleID(int[] invisibleID);
	
	public int [] getVisibleID();
	public void setVisibleID(int[] visibleID);
	
	public int [] getInvisibleID_REAR();
	public void setInvisibleID_REAR(int []invisibleID_REAR);
	
	public int [] getVisibleID_REAR();
	public void setVisibleID_REAR(int []invisibleID_REAR);
	
	public void maxFront(int maxFront);
	public int getMaxFront();

	/**
	 * 范围1-3级，0不显示
	 * @param autoLevel
	 */
	public void setAutoLevel(int autoLevel);
	public int getAutoLevel();
	
	/**
	 * 设置风强度，注意：不是风速。
	 * @param windIntensity
	 */
	public void setWindIntensity(int windIntensity);
	public int getWindIntensity();
	
	public void setEcon(int econ);
	public int getEcon();
	public void setRest(int rest);
	public int getRest();
	public void setFollower(int follower);
	public int getFollower();
	public void setWindIce(int windIce);
	public int getWindIce();
	public void setIon(int ion);
	public int getIon();
	public void setInnerCycle(int innerCycle);
	public int getInnerCycle();
	public void setOuterCycle(int outerCycle);
	public int getOuterCycle();
	public void setZone(int zone);
	public int getZone();
	public void setAirBag(int airBag);
	public int getAirBag();

	
	public void setHeatSteer(int heat_steer);
	public int getHeatSteer();
	
	public void setRearLock(int rear_lock);
	public int getRearLock();
	
	/**
	 * 
	 * @param info
	 * 0:close default.
	 * 1:open 
	 */
	public void setInfo(int info);
	public int getInfo();
	/**
	 * 
	 * 
	 * @param grep
	 * 0:close default.
	 * 1:open 
	 */
	public void setFilter(int filter);
	public int getFilter();
	
	public void setNanoe(int nanoe);
	public int getNanoe();
	
	public void setPTC(int ptc);
	public int getPTC();

	public void setUVC(int uvc);
	public int getUVC();

	public void setCool(int uvc);
	public int getCool();


	public void setBeep(int beep);
	public int getBeep();

	/**
	 * 舒适
	 * @param comfort
	 */
	public void setComfort(int comfort);
	public int getComfort();

	public void setHeat(int heat);
	public int getHeat();
	
	/**
	 * 自动摆动 丰田
	 * @param grep
	 * 0:close default.
	 * 1:open 
	 */
	public void setAutoSwing(int swing);
	public int getAutoSwing();
	
	public void setSoft(int soft);
	public void setNomal(int nomal);
	public void setFast(int fast);
	public void setTemp(int temp);
	
	public int getSoft();
	public int getNomal();
	public int getFast();
	public int getTemp();
	/**
	 * air quality 
	 * @param aq
	 */
	public void setAirQuality(int aq);
	public int getAirQuality();
	/**
	 * air AOS
	 * @param aos
	 */
	public void setAirAOS(int aos);
	public int getAirAOS();
	/**
	 * 能耗
	 * @param 能耗； 单位：W
	 */
	public void setEnergyConsume(int energyConsume);
	public int getEnergyConsume();
	/**
	 * 充能等级
	 */
	public void setChargeLevel(int chargeLevel);
	public int getChargeLevel();
	public void setLeftTempLevel(int leftTempLevel);
	public void setRightTempLevel(int rightTempLevel);
	public int getLeftTempLevel();
	public int getRightTempLevel();

	public void setRefrigeration(int refrigeration);
	public int getRefrigeration();

	/**
	 * 前排座椅吹风
	 * yuhaifeng
	 * @param frontSeatBlower
	 */
	public void setFrontSeatBlower(int frontSeatBlower);
	public int getFrontSeatBlower();

	/**
	 * 获取ManualStatus状态，与Manual按键有区分
	 * @param manualStatus
	 */
	public void setManualStatus(int manualStatus);
	public int getManualStatus();

	/**
	 * 获取空调Gclean状态
	 * @param gCleanStatus
	 */
	public void setGCleanStatus(int gCleanStatus);
	public int getGCleanStatus();

	/**
	 * 设置空调右边Auto
	 * @param rightAuto
	 */
	public void setRightAuto(int rightAuto);
	public int getRightAuto();

	/**
	 * 设置空调mono属性
	 * @param mono
	 */
	public void setMono(int mono);
	public int getMono();

	/**
	 * airWindModeType 为1时 风模式为上下吹风时只能显示上下吹风，上吹风以及下吹风都不显示
	 * 为1时，每个风模式都时独立的
	 * @return
	 */
	public int getAirWindModeType();
	public void setAirWindModeType(int airWindModeType);

	/**
	 * 设置标志是否显示左右两种风速
	 * @param airDualWind
	 * @return
	 */
	public void setDualZoneWindFlag(int airDualWind);
	public int getDualZoneWindFlag();

	/**
	 * 设置右边风速
	 * @param airDualWind
	 */
	public void rightWindSpeed(int airDualWind);
	public int getRightWindSpeed();

	/**
	 * airForest 指示灯
	 * @param airForest
	 */
	public void setForest(int airForest);
	public int getForest();

	/**
	 * 自动后除霜灯 指示灯
	 * @param autoPostDefrost
	 */
	public void setAutoPostDefrost(int autoPostDefrost);
	public int getAutoPostDefrost();

	/**
	 * 新鲜空气
	 */
	public void setFreshAir(int freshAir);
	public int getFreshAir();

	/**
	 * 手部加热
	 */
	public void setWarmHands(int warmHands);
	public int getWarmHands();

	/**
	 * 冷脚
	 */
	public void setCoolFeet(int coolFeet);
	public int getCoolFeet();

	/**
	 * 暖脚
	 */
	public void setWarmFeet(int warmFeet);
	public int getWarmFeet();

	/**
	 * 除霜
	 */
	public void setDefogWindow(int defogWindow);
	public int getDefogWindow();

	/**
	 * 冷却
	 */
	public void setRapidCooling(int rapidCooling);
	public int getRapidCooling();

	/**
	 * 设置温暖模式
	 */
	public void setWarmMode(int warmMode);

	/**
	 *
	 * @return 获取温暖模式
	 */
	public int getWarmMode();

	/**
	 * 设置清凉模式
	 */
	public void setCoolMode(int coolMode);

	/**
	 *
	 * @return 获取清凉模式
	 */
	public int getCoolMode();

	/**
	 * 设置抽烟模式
	 */
	public void setSmokeMode(int smokeMode);

	/**
	 *
	 * @return 获取抽烟模式
	 */
	public int getSmokeMode();

	/**
	 * 设置雨雪模式
	 */
	public void setRainMode(int rainMode);

	/**
	 *
	 * @return 获取雨雪模式
	 */
	public int getRainMode();

}
