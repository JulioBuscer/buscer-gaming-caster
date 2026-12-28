# buscer-gaming-caster

Comentarista con IA para videojuegos. Un juego le cuenta qué acaba de pasar («piedra de agua venció a tijeras de fuego, golpe crítico») y el servicio responde una frase corta de narrador. Si la IA tarda, falla o se queda sin cuota, responde que no hay frase y **la partida sigue igual**.

**Estado:** publicado. Comenta los dos juegos de [Buscer Gaming](https://buscer-gaming.pages.dev): PPoTE (Piedra, Papel o Tijeras Elemental) y Gato Elemental al cuadrado.

Java 25 · Spring Boot 4 · Spring AI 2 · Resilience4j · JUnit 5

## El problema

Una IA gratuita es una dependencia lenta, limitada y que falla. En un juego, además, una respuesta que llega tarde ya no sirve. Este servicio se ocupa de eso para que el juego no tenga que hacerlo:

| Si…                                       | Entonces…                                                              |
| ----------------------------------------- | ---------------------------------------------------------------------- |
| La IA tarda más de 3.5 segundos           | Se corta la llamada y se responde `TIMEOUT`                            |
| La IA falla seguido                       | Se deja de llamar un minuto (`PAUSED`) y luego se prueba con una sola  |
| Hay demasiadas llamadas a la vez          | Se responde `BUSY` sin hacer fila: una frase tardía no sirve           |
| Se gastó el 80 % de la cuota del día      | Solo se comentan los momentos grandes; al llegar al 100 %, `QUOTA`     |
| La frase es larga, rara o inadecuada      | Se descarta (`FILTERED`)                                               |
| El juego repite una petición              | Recibe la misma respuesta, sin gastar cuota                            |
| Alguien manda texto para engañar a la IA  | Se rechaza: solo se aceptan valores de una lista cerrada               |
| La IA dice que ganó quien perdió          | Se descarta (`FILTERED`)                                               |
| La IA se repite en la partida             | Se le recuerda lo que ya dijo; si empieza igual, se descarta           |

## Cómo está hecho

```
petición → clave del proyecto → datos permitidos → ¿ya la respondí? → cuota → IA con plazo → filtro → frase
```

- **`project`**: qué puede mandar cada proyecto. Agregar un juego es agregar configuración en `application.yml`, sin tocar código. Si la configuración está mal, el servicio no arranca.
- **`narration`**: la IA (`Narrator`), su protección (`NarratorGuard`) y la revisión de la frase (`PhraseFilter`).
- **`limits`**: la cuota diaria de cada proyecto. Uno no puede gastarse la de otro.
- **`comment`**: une todo y decide si hay comentario.
- **`api`**: la capa HTTP.

Decisiones que vale la pena explicar:

- **Quedarse callado es una respuesta normal (200), no un error.** El juego pone una frase propia o nada.
- **Primero la idea y luego la frase.** La IA escribe en un renglón qué pasó y por qué da risa, y en otro la frase. Solo sale la segunda. Sin ese paso escribía frases que sonaban bien y no decían nada.
- **Sin reintentos.** El segundo intento llegaría tarde y gastaría el doble de cuota.
- **El proveedor es configuración.** `Narrator` no sabe quién responde; cambiar de proveedor es cambiar de perfil.
- **Sin base de datos.** La cuota se cuenta en memoria y se reinicia con el servicio; el proveedor tiene su propio tope.

## Probarlo

Solo hace falta un JDK 25 o posterior.

```bash
./mvnw verify                                              # pruebas, sin internet ni cuota
CASTER_KEY_BUSCER_GAMING=local ./mvnw spring-boot:run      # sin IA: responde siempre SILENT
```

```bash
curl localhost:8081/v1/comments \
  -H 'X-Project-Key: local' -H 'Content-Type: application/json' \
  -d '{"id":"sala1:3","game":"ppote","moment":"critico",
       "facts":{"winnerGesture":"piedra","winnerElement":"agua",
                "loserGesture":"tijeras","loserElement":"fuego",
                "reason":"por el gesto y el elemento"},
       "match":"sala1","voice":{"teasing":"pesada","references":["geek"]}}'
```

`match`, `voice` e `history` son opcionales. `voice` es cómo quiere la persona que hable el personaje: un nivel de carrilla y temas para hacer guiños, siempre de las listas de `application.yml`.

Respuestas posibles:

```json
{ "status": "SPOKEN", "text": "¡Piedra mojada contra tijeras en llamas!" }
{ "status": "SILENT", "reason": "TIMEOUT" }
```

Con una IA de verdad, elige un perfil y sus variables de entorno:

| Perfil       | Uso                              | Variables                                                       |
| ------------ | -------------------------------- | --------------------------------------------------------------- |
| `ollama`     | Afinar frases en tu equipo       | Ninguna; `CASTER_MODEL` si no usas `gemma3:12b`                 |
| `nvidia`     | Solo desarrollo, en tu equipo    | `NVIDIA_API_KEY`, `CASTER_MODEL`                                |
| `cloudflare` | Público                          | `CLOUDFLARE_ACCOUNT_ID`, `CLOUDFLARE_API_TOKEN`, `CASTER_MODEL` |

```bash
SPRING_PROFILES_ACTIVE=nvidia ./mvnw spring-boot:run
```

Las claves van solo en variables de entorno. El registro no guarda direcciones IP ni las frases.
