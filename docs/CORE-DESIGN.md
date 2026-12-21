# Diseño inicial del núcleo de AETHERIUM-FORJA

## Reglas no negociables
1. Una clase nunca queda excluida de una familia de armas o accesorios.
2. La afinidad es un modificador de rendimiento, no un permiso de uso.
3. Las penalizaciones fuera de afinidad son pequeñas: el primer ajuste propuesto es -3% al daño base; no se penaliza la defensa.
4. Las armas especializadas reciben +5% al daño base como punto de partida.
5. El catálogo debe poder crecer desde YAML sin recompilar el plugin.

## Familias previstas
- Armas físicas: espada, daga, hacha, lanza, guadaña, martillo y mandoble.
- Armas mágicas: bastón, varita, grimorio, cetro, báculo y orbe.
- Ninja: katana, kunai, shuriken, tanto, kusarigama y bombas de humo.
- Distancia: arco, ballesta y armas arrojadizas.
- Defensa: escudos.
- Accesorios: talismanes, amuletos, sellos, pergaminos, reliquias, anillos, collares, brazaletes y artefactos.
- Especiales: abanicos de combate.

## Fases de implementación
- Fase 1: catálogo tipado, objetos con identidad persistente, afinidad y comandos de inspección/prueba.
- Fase 2: GUI de Forja, recetas, materiales, fabricación y confirmación antes de consumir recursos.
- Fase 3: equipamiento por ranuras, estadísticas derivadas y sincronización segura con el personaje.
- Fase 4: reparación, mejora, encantamientos, evolución, despertar, maestría y conjuntos.
- Fase 5: habilidades activas/pasivas, efectos de armas y balance de PvE/PvP.

## Integraciones
El módulo se mantiene independiente en esta primera fase. La conexión con AETHERIUM-CORE, clases, economía y Visual se implementará mediante contratos explícitos una vez confirmada la distribución de repositorios y las APIs disponibles. No se copian ni modifican otros proyectos desde este repositorio.
