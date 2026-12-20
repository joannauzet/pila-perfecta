# Pila Perfecta

Puzle Android original de ordenar fajos de colores: toca una bandeja y luego otra para mover la tanda superior del mismo color; deja cada bandeja con un solo color. Mecánica inspirada en el género "sort puzzle"; nombre, arte y código son propios.

## Publicar una versión
```
git tag v1.0.1 && git push origin v1.0.1
```
GitHub Actions compila el APK firmado y lo publica en Releases. El juego comprueba la última Release al arrancar y ofrece instalarla.

## Firma (importante)
Secretos necesarios en *Settings → Secrets and variables → Actions*: `KEYSTORE_BASE64` (keystore en base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS` (`pila`), `KEY_PASSWORD`.
**Guarda una copia del keystore y su contraseña fuera de GitHub** (gestor de contraseñas). Si lo pierdes no podrás publicar actualizaciones que se instalen sobre la versión anterior. Nunca lo subas al repo.

## Actualizaciones in-app
El juego consulta `api.github.com/repos/joannauzet/pila-perfecta/releases/latest` sin token, por lo que **el repositorio debe ser público**.
