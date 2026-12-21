# Diseño inicial del núcleo de AETHERIUM-FORJA

## Reglas no negociables
1. Una clase nunca queda excluida de una familia de armas o accesorios.
2. La afinidad es un modificador de rendimiento, no un permiso de uso.
3. Las penalizaciones fuera de afinidad son pequeñas: el primer ajuste propuesto es -3% al daño base; no se penaliza la defensa.
4. Las armas especializadas reciben +5% al daño base como punto de partida.
5. El catálogo, las recetas, rarezas y familias deben poder crecer desde YAML sin recompilar el plugin.
6. AETHERIUM-FORJA no implementa ninguna GUI. La interfaz única es la pantalla de Forja de AETHERIUM-VISUALS.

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
- Fase 2: recetas configurables y servicio de fabricación del lado servidor. La pantalla y confirmación visual se muestran únicamente en AETHERIUM-VISUALS.
- Fase 3: contratos de API para que Visual solicite datos y operaciones; ranuras de equipamiento y estadísticas derivadas.
- Fase 4: persistencia del equipamiento lógico por UUID (archivos YAML individuales; se guardan IDs del catálogo por ranura, nunca objetos Bukkit ni estado de GUI). El servicio carga el equipamiento al entrar el jugador, lo guarda al salir y expone operaciones de consulta, equipar, retirar y guardado manual para la futura API de integración.
- Fase 5: progresión de objetos: mejoras por nivel, encantamientos propios, evolución y cálculo de estadísticas por rareza.
- Fase 6: reparación, despertar, maestría y conjuntos.
- Fase 7: habilidades activas/pasivas, efectos de armas y balance de PvE/PvP.

## Integraciones
El módulo se mantiene independiente hasta confirmar las APIs y la distribución de repositorios. La integración con AETHERIUM-CORE, clases, economía y Visual se hará mediante contratos públicos y versionados. No se copian ni modifican otros proyectos desde este repositorio.

Ver también: [Contrato de integración con AETHERIUM-VISUALS](VISUAL-INTEGRATION-CONTRACT.md).
