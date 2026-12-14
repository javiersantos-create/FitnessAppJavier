# Verificació de l’entrega

Comprovacions executades el 14 de desembre de 2026 en un emulador Pixel 7 amb Android API 37.

## Resultats

- Compilació de l’APK debug: correcta (`assembleDebug`).
- Compilació de l’APK de proves: correcta (`assembleDebugAndroidTest`).
- Proves unitàries: 10 superades, 0 errors (`testDebugUnitTest`).
- Proves instrumentades: 6 superades, 0 errors (AndroidJUnitRunner executat directament amb ADB).
- Revisió visual: el perfil inicial mostra la fotografia inclosa i les dades de Laia Soler.

## Fluxos comprovats

1. Mostrar el nom, el correu, el pes inicial i la fotografia de Laia.
2. Editar nom, pes amb coma decimal i objectiu; guardar i comprovar els nous valors al perfil.
3. Tornar a editar, modificar nom, pes i objectiu; cancel·lar i comprovar que es conserven els valors guardats. Tornar a editar i comprovar el nom anterior.
4. Eliminar la foto i cancel·lar: conservar la foto anterior.
5. Eliminar la foto i guardar: mostrar la icona sense foto, també en tornar a editar.
6. Crear una imatge temporal, seleccionar-la al selector real d’Android, confirmar amb Done, comprovar la imatge a l’editor i guardar-la al perfil. Eliminar la imatge temporal al final de la prova.
7. Guardar, recuperar i actualitzar un valor amb SharedPreferences, mitjançant les proves existents reubicades a `androidTest`.

La verificació correspon a aquest emulador; no s’ha fet una prova en un mòbil físic. Les pantalles prèvies d’entrenament i seguiment s’han conservat, però aquesta validació se centra en el perfil que demana l’activitat.

## Passos del repositori

1. Registrar el codi inicial que ja existia.
2. Completar la fotografia i la seva edició temporal.
3. Corregir la ubicació de les proves Android, afegir les proves del perfil i habilitar l’execució de `gradlew`.
4. Documentar l’activitat, la compilació, el checklist i els resultats.

Els commits registren aquests passos amb les seves dates reals; el primer conserva l’estat anterior als canvis d’aquesta entrega.
