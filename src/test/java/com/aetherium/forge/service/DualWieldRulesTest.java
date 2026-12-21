package com.aetherium.forge.service;
import com.aetherium.forge.model.ForgeItemDefinition;
import com.aetherium.forge.model.EquipmentSlot;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
class DualWieldRulesTest {
 private final ForgeItemDefinition blades=new ForgeItemDefinition("hojas_gemelas_carmesi","Hojas Gemelas","IRON_SWORD","DUAL_BLADE","EPIC",8,0,Set.of(),"");
 private final ForgeItemDefinition block=new ForgeItemDefinition("bloque","Bloque","DIRT","BLOCK","COMMON",0,0,Set.of(),"");
 @Test void mainHandBladeShowsPair(){assertEquals(DualWieldMode.MAIN_HAND_PAIR,DualWieldRules.resolve(blades,null));}
 @Test void offHandBladeWithBlockShowsOne(){assertEquals(DualWieldMode.OFF_HAND_SINGLE,DualWieldRules.resolve(block,blades));}
 @Test void offHandBladeWithEmptyMainReturnsPair(){assertEquals(DualWieldMode.OFF_HAND_PAIR,DualWieldRules.resolve(null,blades));}
 @Test void normalItemDoesNotActivatePair(){assertEquals(DualWieldMode.NONE,DualWieldRules.resolve(block,null));}
 @Test void dualBladeIsAcceptedByBothHands(){
  org.junit.jupiter.api.Assertions.assertTrue(EquipmentSlot.MAIN_HAND.accepts("DUAL_BLADE"));
  org.junit.jupiter.api.Assertions.assertTrue(EquipmentSlot.OFF_HAND.accepts("DUAL_BLADE"));
 }
}