<p align="center">
  <img src="art/hero.svg" alt="NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS" width="100%">
</p>

<h3 align="center">Un toque. Luz. Y ya está.</h3>

<p align="center">
  Una linterna debería encender una luz. No ponerte un anuncio, ni seguirte,<br>
  ni hacerte ver un vídeo antes. Así que hemos hecho una que no lo hace.
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=io.github.pacifaist.noadsflashlight&hl=es"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/es_badge_web_generic.png" alt="Disponible en Google Play" height="86"></a>
  &nbsp;&nbsp;
  <a href="https://github.com/PacifAIst/noadsflashlight/releases/latest"><img src="art/descargar.svg" alt="Descargar el APK" height="66"></a>
  &nbsp;&nbsp;
  <a href="https://whydonate.com/fundraising/support-100-free-open-source-github-repositories"><img src="art/button.png" alt="Donar" height="60"></a>
</p>

<p align="center">
  <a href="README.md">English</a> · <b>Español</b>
  <br><br>
  <a href="https://github.com/PacifAIst/noadsflashlight/actions/workflows/build.yml"><img src="https://github.com/PacifAIst/noadsflashlight/actions/workflows/build.yml/badge.svg" alt="Compilación"></a>
  <img src="https://img.shields.io/badge/Android-2.3_o_posterior-F3CD6B" alt="Android 2.3 o posterior">
  <img src="https://img.shields.io/badge/tamaño-91_KB-F3CD6B" alt="91 KB">
  <a href="LICENSE"><img src="https://img.shields.io/badge/licencia-AGPL--3.0-F2A7BF" alt="AGPL-3.0"></a>
</p>

<br>

<table>
<tr>
<td width="37%" valign="top"><img src="art/demo-es.gif" alt="Un dedo enciende la luz, el SOS, el estrobo, la luz de pantalla y el tema blanco" width="100%"></td>
<td valign="top">

### Ingredientes

**Contiene:** luz.

**No contiene:** anuncios, rastreadores, cuentas, compras, permiso de internet ni bibliotecas.

**Peso neto:** 91 KB, menos que una foto.

### Qué te llevas

- **Un botón enorme.** La luz sigue encendida con la pantalla apagada.
- **SOS** en código Morse de verdad.
- **Estrobo**, de 1 a 15 destellos por segundo.
- **Luz de pantalla** blanca, cálida, rosa y roja. La roja no te estropea la visión nocturna.
- **Brillo**, si tu LED es regulable (Android 13 y posteriores).
- **Temporizador** de 5, 15, 30 o 60 minutos.
- **Widgets**: un botón, o estíralo y tendrás un panel completo.
- **SOS en los ajustes rápidos**, y accesos directos al mantener pulsado el icono.
- **Oscuro y blanco**, a un toque. No hay pantalla de ajustes porque no hay nada que ajustar.
- **¿Sin flash?** Alumbra con la pantalla.

</td>
</tr>
</table>

<p align="center"><img src="art/screens-es.png" alt="La luz encendida, la luz de pantalla, el tema blanco, los widgets y la protesta" width="100%"></p>

## Un solo archivo, de Android 4.1 a 16

Cada cambio se instala, se toca, se gira y se agita en emuladores con nueve versiones de Android. Estas imágenes salen directamente de la última ronda:

<table>
<tr>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/19/1-off.png" alt="Android 4.4"><br><sub>4.4 · 2013</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/21/5-screen.png" alt="Android 5"><br><sub>5 · 2014</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/23/6-white.png" alt="Android 6"><br><sub>6 · 2015</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/26/7-protest.png" alt="Android 8"><br><sub>8 · 2017</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/29/1-off.png" alt="Android 10"><br><sub>10 · 2019</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/31/4-strobe.png" alt="Android 12"><br><sub>12 · 2021</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/34/6-white.png" alt="Android 14"><br><sub>14 · 2023</sub></td>
<td align="center"><img src="https://raw.githubusercontent.com/PacifAIst/noadsflashlight/screens/36/2-on.png" alt="Android 16"><br><sub>16 · 2025</sub></td>
</tr>
</table>

Está hecha para Android 2.3 (2010) y todo lo que vino después. En 2.3 a 4.0 el código se comprueba con los SDK originales, pero nadie la ha probado aún en un móvil. ¿Tienes uno en un cajón? [Cuéntanos qué tal](https://github.com/PacifAIst/noadsflashlight/issues).

## No podría ponerte un anuncio ni aunque quisiera

La app no tiene permiso de internet, así que es el propio Android quien le impide conectarse. No podría cargar ningún anuncio ni enviar ningún dato, dijera lo que dijera el código. Y nunca te pide nada:

| Permiso | Para qué está |
| --- | --- |
| Ejecutarse en primer plano | Mantiene la luz encendida al salir de la app |
| Mantener el móvil despierto | Para que el SOS y el temporizador no se duerman |
| Notificaciones (Android 13+) | Desactivadas, y no te lo va a pedir. Actívalas tú si quieres un botón de «Apagar» ahí arriba |
| Cámara y linterna | Solo en Android 5.1 y anteriores, donde el flash era parte de la cámara |

No hace falta que nos creas: el [manifiesto](app/src/main/AndroidManifest.xml) ocupa una página.

## Dos ediciones

La app lleva un botón de donar arriba a la derecha. Es voluntario y no desbloquea nada, porque no hay nada bloqueado. Para las tiendas que no aceptan enlaces a páginas de donación hay una edición llamada `share`, que en esa esquina lleva un botón de «¡Pásalo!». Lo demás es igual.

El APK de esta página y la app de Google Play van firmados con claves distintas: desinstala uno antes de instalar el otro.

## Compílala en segundos

```sh
export ANDROID_HOME=~/Android/Sdk
./build.sh                     # con las herramientas del SDK y nada más
./gradlew assembleRelease      # o como siempre
```

Java a secas, una fuente y unas tijeras virtuales: en la interfaz no hay ni una imagen, porque [`Ink.java`](app/src/main/java/io/github/pacifaist/noadsflashlight/Ink.java) recorta cada botón en papel delante de ti. El resto es igual de corto, y merece un vistazo si nunca has leído una app entera.

## Únete a la protesta

- **[Dona](https://whydonate.com/fundraising/support-100-free-open-source-github-repositories)** y haz que proyectos como este sigan siendo gratis.
- **Pásala** a alguien que esté viendo un vídeo para encender una luz.
- **[Avisa de un fallo](https://github.com/PacifAIst/noadsflashlight/issues)** con el modelo de tu móvil y su versión de Android.

## Licencia

[AGPL-3.0](LICENSE). Úsala, estúdiala, cámbiala, compártela y déjala tan libre como la encontraste. Las letras son [Protest Strike](https://github.com/octaviopardo/Protest), de Octavio Pardo, con [licencia abierta SIL](art/strike-OFL.txt). También hay una [política de privacidad](PRIVACY.md), y es cortísima.

<p align="center">
  Hecho con ❤️ por PacifAIst<br><br>
  <a href="https://whydonate.com/fundraising/support-100-free-open-source-github-repositories"><img src="art/button.png" alt="Donate" height="84"></a>
</p>

<sub>Google Play y el logotipo de Google Play son marcas comerciales de Google LLC.</sub>
