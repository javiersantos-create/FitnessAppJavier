# Llistat d’exercicis amb LazyColumn

## Funcionament

- La pantalla d’entrenament demana 25 exercicis per pàgina a ExerciseDB.
- Quan queden aproximadament sis elements per arribar al final, `rememberLazyListState` i `derivedStateOf` activen la càrrega de la següent pàgina mitjançant `LaunchedEffect`.
- `TrainingViewModel` utilitza el cursor retornat per l’API, afegeix els resultats i evita peticions simultànies i identificadors duplicats. Quan no hi ha més pàgines, deixa de demanar-ne.
- El comptador mostra els exercicis carregats. Durant la petició apareix l’indicador de càrrega; si falla, es mantenen les dades anteriors i es pot prémer `Reintentar`.
- La cerca filtra els exercicis ja carregats i es conserva quan arriba una pàgina nova. Si no hi ha coincidències, es poden consultar més pàgines amb `Cercar en més exercicis`.
- Coil descarrega les imatges i el mòdul `coil-gif` descodifica les animacions GIF. El recurs local `exercise_placeholder.xml` s’utilitza durant la càrrega i com a imatge per defecte si la URL és absent, buida o no es pot carregar. En cas d’error també apareix `Imatge no disponible`.

## Referència del professor

S’ha consultat [FitnessAppB](https://github.com/enginedilema/FitnessAppB/tree/4a7a9af69bd3a713c7c42f086f4f92cc8f7446d4), especialment `TrainingScreen`, `TrainingViewModel`, `ExerciseDbApi` i `ExerciseItem`. Es conserva el seu plantejament de paginació amb cursor i càrrega propera al final de la llista. Els indicadors, els reintents, les comprovacions i el recurs de suport completen aquesta entrega.

El suport GIF s’ha comprovat amb la [documentació de Coil](https://coil-kt.github.io/coil/gifs/); s’ha mantingut la versió 3.6.3 que ja utilitzava el projecte.

## Verificació

- Compilació debug i APK de proves: correctes.
- Proves unitàries: 16 superades (6 noves de paginació i filtre).
- Proves instrumentades: 10 superades, incloses les proves anteriors del perfil.
- Les proves noves comproven tres pàgines, conservació dels primers exercicis, final del llistat, reintent després d’un error, GIF vàlid i imatges absents o amb error.
- Una prova optativa addicional ha comprovat la navegació i la càrrega de la API real durant la gravació del vídeo.

Ordres de compilació i proves:

```sh
./gradlew assembleDebug testDebugUnitTest assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w org.insbaixcamp.fitnessappb.test/androidx.test.runner.AndroidJUnitRunner
```

La prova `TrainingVideoTest` s’omet en una execució normal. Només s’executa amb l’argument `recordTrainingVideo=true`, requereix connexió i està pensada exclusivament per a un emulador de demostració: desactiva temporalment la xarxa per comprovar el recurs per defecte i restaura els valors de connexió anteriors en acabar.

## Vídeo de l’entrega

Durada verificada del fitxer final: **23,38 segons**, resolució **720 × 1600**.

La gravació mostra la pantalla real d’entrenament, sense dades inventades ni canvis a les respostes de l’API:

1. Llista inicial amb 25 exercicis i imatges descarregades.
2. Desplaçament i augment del comptador a 50 i després a 75 exercicis.
3. Activació temporal del mode avió i desplaçament cap a imatges encara no descarregades.
4. Visualització del recurs local i del text `Imatge no disponible` quan la càrrega falla.

El canvi de connexió és una prova controlada de l’error d’imatges. No és una incidència de l’API ni una dada alterada de cap exercici. La connexió es restaura després de la gravació.
