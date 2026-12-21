# AETHERIUM-FORJA

Sistema de fabricación, equipamiento y progresión para AETHERIUM.

## Plataforma objetivo
- Minecraft Paper 1.21.4
- Java 21
- Gradle
- Plugin independiente; la integración con AETHERIUM-CORE y otros módulos queda desacoplada hasta que se confirme la distribución de repositorios.

## Principios de diseño
- **Equipamiento universal:** ninguna clase queda bloqueada para usar un tipo de arma.
- **Afinidad, no exclusividad:** la especialidad modifica el rendimiento con bonificaciones o penalizaciones leves.
- **Datos separados del código:** catálogo, rarezas, familias y recetas se configuran en recursos.
- **Identidad persistente:** los objetos de AETHERIUM se reconocen por identificadores propios, no por su nombre visible.
- **Forja única:** fabricación, reparación, mejora y evolución pertenecen al mismo sistema.

## Estado
Proyecto recién inicializado. La primera entrega construirá el núcleo de catálogo, atributos, afinidades y comandos de inspección. Las operaciones de fabricación y equipamiento se incorporarán sobre esa base sin crear otro sistema paralelo.

## Compilar
Requiere JDK 21. Ejecutar `./gradlew build`. El JAR se genera en `build/libs/`.
