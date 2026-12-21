# Doble empuñadura — AETHERIUM-FORJA 0.4.0

## Reglas

- Una definición `DUAL_BLADE` representa el par lógico; el servidor nunca crea una segunda copia del objeto.
- En mano principal, el par se representa en ambas manos y la mano secundaria queda reservada.
- Si se activa desde la mano principal y la mano secundaria ya contiene un objeto, FORJA lo guarda temporalmente en el primer espacio libre del inventario. Si no hay espacio, cancela la activación.
- Al abandonar la hoja doble de la mano principal, el objeto desplazado vuelve a la mano secundaria si sigue en el espacio temporal y la mano secundaria continúa libre.
- En mano secundaria, si la mano principal está vacía, se muestra el par. Si la mano principal sostiene otro objeto (por ejemplo, un bloque), se muestra una sola hoja en la mano secundaria.
- Al cambiar desde ese bloque a una casilla vacía, la presentación vuelve al par automáticamente.
- La familia `DUAL_BLADE` se acepta en las ranuras lógicas MAIN_HAND y OFF_HAND.

## Canal servidor-cliente

Canal plugin message: `aetherium:dual_wield_state`

Payload: cinco bytes en orden big-endian: entity ID (int32) + modo (byte).

| Valor | Estado |
|---:|---|
| 0 | Ningún modo dual |
| 1 | Par activado desde mano principal; secundaria reservada |
| 2 | Una hoja en mano secundaria; principal ocupada |
| 3 | Par activado desde mano secundaria con mano principal vacía |

VISUALS refleja el objeto real en la mano visualmente vacía tanto en primera persona como en los modelos de tercera persona de todos los jugadores que tengan el mod. FORJA difunde el entity ID y el modo a los clientes conectados. No se escribe una segunda pila en el inventario del cliente ni del servidor.

## Alcance visual

La sincronización incluye el ID de entidad del servidor y se difunde a los clientes conectados. El render de primera persona y los modelos de tercera persona utilizan el mismo estado; no se crean copias de inventario ni se altera la autoridad del servidor.
