package com.aetherium.forge.service;
import com.aetherium.forge.model.ForgeItemDefinition;
/** Resolves presentation without creating a second inventory item. */
public final class DualWieldRules {
 private DualWieldRules(){}
 public static DualWieldMode resolve(ForgeItemDefinition main,ForgeItemDefinition off){
  if(isDualBlade(main))return DualWieldMode.MAIN_HAND_PAIR;
  if(!isDualBlade(off))return DualWieldMode.NONE;
  return main==null?DualWieldMode.OFF_HAND_PAIR:DualWieldMode.OFF_HAND_SINGLE;
 }
 public static boolean isDualBlade(ForgeItemDefinition item){return item!=null&&"DUAL_BLADE".equalsIgnoreCase(item.family());}
}