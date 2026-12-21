# Progresión de objetos

La progresión se gestiona en el backend. AETHERIUM-VISUALS será la única interfaz para mostrar y solicitar estas operaciones; este módulo no crea menús ni inventarios gráficos.

## Rarezas y límites

| Rareza | Nivel máximo | Ranuras de encantamiento | Multiplicador base |
|---|---:|---:|---:|
| Común | 3 | 0 | 1.00 |
| Poco común | 5 | 1 | 1.03 |
| Raro | 7 | 2 | 1.06 |
| Épico | 10 | 2 | 1.10 |
| Legendario | 12 | 3 | 1.15 |
| Mítico | 15 | 3 | 1.20 |
| Divino | 20 | 4 | 1.27 |
| Ancestral | 25 | 5 | 1.35 |

Los valores son el balance inicial y podrán ajustarse luego. La afinidad de clase continúa aplicándose después de la progresión: especialista +5% al daño y fuera de afinidad -3%; no se penaliza la defensa.

## Mejoras

- Cada mejora aumenta un nivel, hasta el máximo de la rareza.
- Coste inicial: fragmentos de amatista igual al nivel nuevo (1, 2, 3...).
- Cada nivel añade +2% de daño y +1% de defensa antes de los demás multiplicadores.

## Encantamientos propios

- RAZOR: +4% daño.
- DESTRUCTION: +8% daño.
- WARDING: +5% defensa.
- FORTITUDE: +10% defensa.
- ARCANE: +3% daño y +3% defensa.
- Coste: 3 lapislázulis por encantamiento.
- No se permite duplicar un encantamiento ni superar las ranuras de la rareza.

## Evolución

- Requiere rareza RARO o superior y nivel máximo actual.
- Coste: 1 estrella del Nether y 8 diamantes.
- Hay hasta 3 etapas.
- Cada evolución reinicia el nivel a 0, conserva encantamientos y añade +10% de daño y +8% de defensa por etapa.

## Persistencia

La progresión se guarda por UUID del jugador en `item-progression/<UUID>.yml`, usando IDs del catálogo. En esta primera versión el progreso se asocia al ID del tipo de objeto para cada jugador; no diferencia dos copias físicas del mismo ID. La identificación individual de cada ejemplar se incorporará cuando se implemente el contrato de instancias de objetos con Visual.
