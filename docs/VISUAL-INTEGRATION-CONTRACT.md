# Contrato de integración: AETHERIUM-VISUALS y AETHERIUM-FORJA

## Regla principal
La interfaz de la Forja pertenece exclusivamente a **AETHERIUM-VISUALS**. Este plugin es el motor de reglas y datos; no es dueño de pantallas.

## Prohibiciones en AETHERIUM-FORJA
- No crear inventarios Bukkit como GUI, menús, pantallas ni interfaces de navegación.
- No registrar comandos que abran una GUI alternativa.
- No abrir inventarios al jugador desde listeners, eventos, comandos o servicios.
- No reemplazar, duplicar ni rediseñar la pantalla Forja que ya existe en AETHERIUM-VISUALS.
- No introducir una segunda experiencia visual para fabricación, mejora, reparación o equipamiento.

## Responsabilidades
### AETHERIUM-VISUALS
- Presentar la pantalla y navegación de Forja existente.
- Mostrar categorías, objetos, recetas, materiales, requisitos y resultados.
- Capturar selección y confirmaciones del jugador.
- Solicitar acciones al backend y presentar las respuestas.

### AETHERIUM-FORJA
- Mantener catálogo, recetas, materiales, atributos, afinidades y progresión.
- Validar permisos, requisitos, cantidades y estado del jugador.
- Ejecutar fabricación, mejora, reparación y evolución de forma segura.
- Devolver resultados estructurados; nunca decidir cómo se dibujan.

## Integración técnica
La comunicación futura debe hacerse mediante una API pública de servicios y eventos/contratos versionados. El adaptador del Visual invocará esos servicios; la Forja no dependerá de clases internas ni de pantallas del Visual.

Hasta que estén confirmadas las APIs y la distribución de repositorios, los módulos se mantienen desacoplados. No se modifica el código de AETHERIUM-VISUALS desde este repositorio.

## Prueba de aceptación
Una función nueva de Forja se considera correcta solo si:
1. Puede ejecutarse desde el backend sin abrir una GUI propia.
2. La pantalla existente del Visual sigue siendo la única interfaz de Forja.
3. No aparece un inventario, menú o pantalla duplicada.
4. Los fallos de validación no consumen materiales ni objetos.
