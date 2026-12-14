# FitnessApp B

Aquesta aplicació mòbil de Fitness s'ha desenvolupat com a projecte conjunt per a les següents assignatures:

- **Programació multimèdia i dispositius mòbils**
- **Desenvolupament d'interfícies**

---


## Activitat: perfil d’usuari amb Kotlin i Jetpack Compose

- `ProfileScreen`: fotografia, nom, correu, naixement, gènere, alçada, pes i objectius.
- `EditProfileScreen`: edició amb camps de text, calendari i menús desplegables.
- `Guardar canvis` confirma els valors i torna al perfil.
- `Cancel·lar` descarta l’esborrany i conserva els últims valors guardats.
- `Canviar foto` obre el selector d’imatges d’Android; `Eliminar foto` mostra una icona de persona. La foto també es confirma o es descarta amb els mateixos botons.

Les dades del perfil es gestionen amb `remember` i `mutableStateOf`, només en memòria. En tornar a iniciar l’activitat es recuperen les dades de demostració de Laia Soler. No s’utilitza Firebase.

Els components `DadaPerfil`, `MenuDesplegable`, `CalendariPicker` i `FotoPerfil` es reutilitzen entre pantalles. Es mantenen també les pantalles prèvies d’entrenament i seguiment del pes.

## Executar i compilar

1. Obrir aquesta carpeta a Android Studio.
2. Sincronitzar Gradle i instal·lar el SDK que demani el projecte (API 37).
3. Executar `app` en un emulador o dispositiu Android (mínim API 24).

Des del terminal, amb el JDK i l’SDK Android configurats:

```sh
./gradlew assembleDebug testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

La primera execució pot descarregar les dependències de compilació i proves. Per a les proves instrumentades cal un emulador o dispositiu connectat.

## Checklist de l’activitat

- Obrir l’aplicació i comprovar que apareixen les dades de Laia Soler.
- Prémer `Editar`, canviar el nom, el pes i l’objectiu.
- Prémer `Guardar canvis` i comprovar els nous valors al perfil.
- Tornar a editar, modificar camps i prémer `Cancel·lar`: es conserven els valors guardats.
- Comprovar també la selecció i eliminació de la fotografia.

La fotografia de demostració i la seva procedència s’indiquen a [CREDITS.md](CREDITS.md).

Si el llançador de proves de Gradle encara necessita dependències que no estan disponibles sense connexió, també es pot executar l’APK de proves directament amb ADB:

```sh
./gradlew assembleDebug assembleDebugAndroidTest testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w org.insbaixcamp.fitnessappb.test/androidx.test.runner.AndroidJUnitRunner
```

La prova del selector de fotos crea una imatge temporal de prova i l’elimina al final. Aquesta prova requereix API 29 o superior i reconeix les etiquetes del selector en anglès, castellà o català.

Resultats de les proves executades: [docs/VERIFICACIO.md](docs/VERIFICACIO.md).

## Llistat infinit d’exercicis

La pantalla d’entrenament incorpora paginació automàtica, imatges GIF i un recurs local per a imatges no disponibles. Vegeu [docs/SCROLL_INFINIT.md](docs/SCROLL_INFINIT.md) per al funcionament, les proves i la demostració en vídeo.
