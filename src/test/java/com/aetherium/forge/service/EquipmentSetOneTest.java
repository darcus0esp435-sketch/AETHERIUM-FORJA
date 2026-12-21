package com.aetherium.forge.service;
import com.aetherium.forge.model.ForgeRarity;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class EquipmentSetOneTest {
 private static final List<String> IDS=List.of("escudo_guardian","katana_amanecer","estrella_ninja_carmesi","abanico_luna","talisman_dragon","lanza_dragon_celestial","espada_rey_caido","hoz_sombria","arco_bosque_elfico","martillo_titan");
 @Test void catalogContainsAllTenItems() throws Exception {
  String y=Files.readString(Path.of("src/main/resources/items.yml"));
  for(String id:IDS){assertTrue(y.contains("  "+id+":"),id);assertTrue(y.contains("aetherium:"+id),id);}
  assertEquals(10,IDS.stream().distinct().count());
  assertEquals(ForgeRarity.MYTHIC,ForgeRarity.from("MYTHIC"));
 }
 @Test void modelsAndTexturesExist() {
  for(String id:IDS){assertTrue(Files.exists(Path.of("resource-pack/assets/aetherium/items/"+id+".json")),id);assertTrue(Files.exists(Path.of("resource-pack/assets/aetherium/models/item/"+id+".json")),id);assertTrue(Files.exists(Path.of("resource-pack/assets/aetherium/textures/item/"+id+".png")),id);}
 }
}