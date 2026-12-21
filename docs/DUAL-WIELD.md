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

Payload: un byte.

| Valor | Estado |
|---:|---|
| 0 | Ningún modo dual |
| 1 | Par activado desde mano principal; secundaria reservada |
| 2 | Una hoja en mano secundaria; principal ocupada |
| 3 | Par activado desde mano secundaria con mano principal vacía |

VISUALS refleja el objeto real en la mano visualmente vacía mediante un reemplazo de argumento durante el render de primera persona. No se escribe una segunda pila en el inventario del cliente ni del servidor.

## Límites actuales

La sincronización y el render de primera persona están implementados en esta etapa. La representación de doble empuñadura en tercera persona para otros jugadores requiere extender el mensaje con UUID del portador y aplicar el mismo estado al render de entidades remotas; no se debe considerar cubierta por este cambio.
