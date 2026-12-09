# Kata 3: consumo HTTP y serialización JSON

Autora: Sofía Rivero Perea

## 1. Objetivo de la entrega

En esta kata consulto un servicio HTTP con Java, convierto su respuesta en objetos `User` con Gson y guardo un resultado propio en `users-output.json`. En la versión final incluyo los usuarios, su cantidad y la edad media redondeada a dos decimales.

## 2. Cómo compilar y ejecutar

1. Abro `pom.xml` en IntelliJ IDEA como proyecto Maven.
2. Configuro el proyecto y Maven con JDK 27 y cargo las dependencias.
3. En el panel Maven ejecuto Lifecycle → compile.
4. Ejecuto `software.ulpgc.katas.Main` con el triángulo verde. Utilizo la raíz del proyecto como directorio de trabajo.

Sin argumentos, el cliente consulta el servicio público y necesita Internet. También puedo indicar otra URL en Run → Edit Configurations → Program arguments.

El resultado se muestra en consola y se guarda en `users-output.json`, que está excluido mediante `.gitignore`.

Como alternativa a IntelliJ, el comando Maven para ejecutar el cliente es:

```shell
mvn compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=software.ulpgc.katas.Main
```

## 3. Dependencias y versión de JDK

| Tecnología | Uso |
| --- | --- |
| JDK 27 | Compilar y ejecutar, de acuerdo con `pom.xml`. |
| Maven | Gestionar la compilación y las dependencias. |
| Gson 2.14.0 | Deserializar la respuesta y serializar el resultado. |

`HttpClient` y el servidor local de pruebas forman parte del JDK y no necesitan dependencias adicionales.

## 4. Estructura y clases principales

El código está bajo `src/main/java/software/ulpgc/katas`. Incluyo `users.json` como entrada de ejemplo y `users-expected.json` como resultado esperado de R3.

| Clase o interfaz | Responsabilidad |
| --- | --- |
| `Main` | Configura la URL, hace el GET, comprueba el estado HTTP y coordina la salida. |
| `model.User` y `model.Gender` | Representan los usuarios y su género. |
| `adapters.dtos.UserDto` | Modela los campos que utilizo de la respuesta. |
| `ports.UserDeserializer` | Define la conversión de texto en usuarios. |
| `adapters.JsonUserDeserializer` | Lee el JSON con Gson, valida los registros y crea los usuarios. |
| `adapters.JsonUserSerializer` | Calcula los metadatos y escribe el resultado con Gson en UTF-8. |
| `adapters.StreamTextReader` | Convierte un `InputStream` en texto; no interviene en la consulta HTTP actual. |
| `TestServer` | Servidor de pruebas situado en `src/test/java`, con respuestas controladas. |

## 5. Servicio consultado y contrato

La URL predeterminada está en `DEFAULT_URL`, en `Main`:

[Servicio de usuarios](https://gist.githubusercontent.com/THowland1/a527d341bf9d96542a7ddd7574f8fffe/raw/people.json)

Hago un GET y compruebo que la respuesta sea HTTP 200 antes de interpretar el cuerpo. Configuro 10 segundos para conectar y 20 segundos para la petición.

Espero un array JSON con los campos `name`, `gender` y `age`. El nombre debe tener contenido, el género debe ser `male` o `female` y la edad debe ser un entero no negativo. Ignoro los campos adicionales.

Por ejemplo, esta entrada:

```json
[{"name":"Prueba","gender":"female","age":20}]
```

produce:

```json
{
  "users": [
    {"name":"Prueba","gender":"female","age":20}
  ],
  "metadata": {
    "total": 1,
    "averageAge": 20.0
  }
}
```

## 6. Vídeo explicativo

[Ver vídeo explicativo](https://youtu.be/TEV8t9-RHgU)

El vídeo dura 5 minutos y 27 segundos. Corresponde a R1. Las correcciones posteriores se reflejan en la versión actual del código y en las comprobaciones del apartado 8.

## 7. Repeticiones de la kata

He reconstruido el cliente tres veces, manteniendo el servicio y el flujo de consulta, deserialización y salida JSON. He cambiado los metadatos en cada repetición.

| Repetición | Código de consulta | Variación |
| --- | --- | --- |
| R1 | [253fafa](https://github.com/SofiaRivero333/kata3/tree/253fafae000c3d3f1cc063502fa3a809e8ee23df) | Total de usuarios. |
| R2 | [6a3d79e](https://github.com/SofiaRivero333/kata3/tree/6a3d79e2b02c8711d85981a0e4b6d7b871122539) | Total y recuento por género. |
| R3 | [a54f0e1](https://github.com/SofiaRivero333/kata3/tree/a54f0e1b3254623ba1bd656b88d3d223c706c257) | Total y edad media. |

Estos enlaces apuntan a commits concretos. `master` contiene la versión final con sus correcciones y documentación.

## 8. Verificación

Para repetir las comprobaciones sin depender del servicio público, ejecuto `TestServer` desde IntelliJ y lo dejo en marcha.

Utilizo la raíz del proyecto como directorio de trabajo en las configuraciones de `TestServer` y `Main`. Para compilar también el código de pruebas, ejecuto Maven → Lifecycle → test-compile.

En la configuración de `Main`, cambio Program arguments según la prueba:

| Argumento | Resultado esperado |
| --- | --- |
| `http://localhost:8081/users` | Seis usuarios, total 6 y media 34.33. |
| `http://localhost:8081/http-error` | `Error: El servicio respondió con HTTP 503.` |
| `http://localhost:8081/invalid-json` | `Error: JSON invalido: comprueba su formato.` |
| `http://localhost:8081/empty-body` | `Error: JSON invalido: la respuesta esta vacia.` |
| `http://localhost:8081/empty-list` | Lista vacía, total 0 y media 0.0. |
| `http://localhost:8081/slow` | `Error: el servicio no respondió a tiempo.` tras unos 20 segundos. |

Con `/users`, comparo el contenido de `users-output.json` con `users-expected.json`. La sangría y el orden de las propiedades no afectan al resultado.

Para probar el fallo de conexión, detengo `TestServer` y ejecuto `Main` con `http://localhost:8081/users`. Debe mostrar:

```text
Error: no se pudo conectar con el servicio.
```

Al terminar, borro Program arguments para volver a consultar el servicio público.
Después se ejecuta de nuevo para dejar generada la salida normal de seis usuarios.
