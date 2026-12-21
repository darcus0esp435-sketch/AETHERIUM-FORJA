package com.aetherium.forge.service;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class EquipmentSetTwoTest {
 private static final List<String> IDS=List.of("alabarda_aurora","espada_cristal_azul","daga_elfica","hacha_runa_abismal","martillo_tormenta","baculo_estelar","hojas_gemelas_carmesi","guadana_jade","ballesta_boreal","katana_dragon_ignito");
 @Test void catalogRecipesModelsAndTexturesExist() throws Exception {
  String items=Files.readString(Path.of("src/main/resources/items.yml"));
  String recipes=Files.readString(Path.of("src/main/resources/recipes.yml"));
  for(String id:IDS){
   assertTrue(items.contains("  "+id+":"),id);
   assertTrue(items.contains("aetherium:"+id),id);
   assertTrue(recipes.contains("  "+id+":"),id);
   assertTrue(Files.exists(Path.of("resource-pack/assets/aetherium/items/"+id+".json")),id);
   assertTrue(Files.exists(Path.of("resource-pack/assets/aetherium/models/item/"+id+".json")),id);
   assertTrue(Files.exists(Path.of("resource-pack/assets/aetherium/textures/item/"+id+".png")),id);
  }
  assertEquals(10,IDS.stream().distinct().count());
 }
}
