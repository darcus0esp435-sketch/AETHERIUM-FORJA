# AETHERIUM-FORJA

Sistema de fabricación, equipamiento y progresión para AETHERIUM.

## Plataforma objetivo
- Minecraft Paper 1.21.4
- Java 21
- Gradle 8.12.1

## Principios de diseño
- **Equipamiento universal:** ninguna clase queda bloqueada para usar un tipo de arma.
- **Afinidad, no exclusividad:** la especialidad modifica el rendimiento con bonificaciones o penalizaciones leves.
- **Datos separados del código:** catálogo, rarezas, familias y recetas se configuran en recursos.
- **Identidad persistente:** los objetos de AETHERIUM se reconocen por identificadores propios, no por su nombre visible.
- **Una sola interfaz:** la GUI de Forja pertenece a AETHERIUM-VISUALS. Este plugin no crea inventarios, menús ni pantallas.
- **Motor desacoplado:** el backend valida y ejecuta operaciones; Visual las solicita y presenta sus resultados.

## Estado de la primera base
- Catálogo inicial de objetos.
- Identidad persistente mediante PersistentDataContainer.
- Reglas de afinidad universal.
- Recetas YAML y servicio backend de fabricación.
- Contrato escrito que prohíbe interfaces duplicadas.
- CI de compilación con Java 21.

La GUI existente de AETHERIUM-VISUALS no se reemplaza ni se duplica. Las próximas integraciones se harán mediante una API pública y versionada.

## Compilar
Requiere JDK 21 y Gradle 8.12.1. Ejecutar `gradle build`. El JAR se genera en `build/libs/`.

## Documentación
- [Diseño del núcleo](docs/CORE-DESIGN.md)
- [Contrato Visual ↔ Forja](docs/VISUAL-INTEGRATION-CONTRACT.md)
