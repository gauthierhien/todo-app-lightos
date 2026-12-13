# Publication sur la Tool Library (Light Phone III)

Synthèse au 2026-12-13 : dépôt `light-sdk` 0.4.4 (README « Submitting Your Tool », `TOOL_GUIDELINES.md`, `docs/repo`, `docs/tool_metadata`), et retour d'expérience de Countdowns (publié), Subscriptions et Baby Log (soumis le 13 décembre) sur ce Mac.

## Conditions d'acceptation (TOOL_GUIDELINES.md)

- **Intentionnalité** : objectif clair, usage volontaire, rien qui pousse à revenir vérifier sans cesse, pas de flux infini. To-do : une liste finie, pas de notification, pas de rappel.
- **Vie privée** : aucune analytics, aucun suivi, aucune collecte. To-do : rien ne sort de l'appareil (aucune requête réseau), à dire dans la description du tool.
- **Pas de publicité.**
- **Open source** : dépôt GitHub **public** obligatoire ; Light construit et signe depuis un commit public et archive la source.
- **SDK** : construit avec le Light SDK, dernière version au moment de la soumission (vérifier `upstream` avant de soumettre). Dépendances limitées à l'allowlist du plugin. To-do ne déclare aucune permission (l'APK peut lister `INTERNET` à cause des dépendances du SDK, comme Baby Log : le dire dans le README).
- **Design** : suivre la philosophie LightOS (composants de l'UI kit, sobriété). Critère subjectif, Light peut faire des retours.
- **Longévité** : tout est local.
- **Légal** : pas de zone grise vis-à-vis de conditions de tiers (pas de logos de marques).
- L'acceptation reste à la seule discrétion de Light.

## Contraintes techniques du build Light

- Fichiers lus par le build server : `gradle.properties` (racine, `sdkVersion`), `tool/lighttool.toml`, `tool/build.gradle.kts`, `tool/src/main/`. Le reste est ignoré, le tool est compilé contre une copie figée du SDK, hors ligne.
- `id` unique et définitif (`com.gauthierhien.todo`), hors des espaces `lightphone` / `thelightphone`.
- `label` : 1 à 50 caractères (« To-do »).
- `versionName` semver strict (`1.0.0`), `versionCode` strictement supérieur à la dernière version publiée.
- `serverPackage = "com.lightos"` dans le commit soumis (pas la valeur de l'émulateur).

## Démarche sur le dashboard

1. Rendre le dépôt `gauthierhien/todo-app-lightos` public (accord de Gauthier requis). Retirer avant tout fichier privé (`device/`, `captures/` sont exclus de git).
2. [dashboard.thelightphone.com](https://dashboard.thelightphone.com/) : Manage Custom Tools → Submit New Tool : URL du dépôt ; le nom de package est lu sur la branche par défaut et ne peut plus changer.
3. Description en texte brut (le dashboard affiche le markdown tel quel, 1000 caractères max), genres (Productivity).
4. Images : 3 au maximum, captures 1080 × 1240 px de l'écran du LP3 rangées dans `captures/submit/`. Gauthier les dépose lui-même (le navigateur intégré ne sait pas choisir de fichier).
5. Page du tool → Submit build : ref git (tag `v1.0.0`) et court changelog (« First release. »). Une seule build active à la fois.
6. Attendre la build ; en cas d'erreur, « view details » puis « retry build ». En cas de succès : une version « pending approval ».
7. Revue par l'équipe Light, retours par e-mail. Contact : tools@thelightphone.com (les rapports doivent être écrits par un humain, cf. CONTRIBUTING).
8. Publication sur [tools.thelightphone.com](https://tools.thelightphone.com/).

## Points d'expérience

- Délai observé pour Countdowns : environ 3 jours entre soumission et publication.
- Le build de dev (clé SDK) et le build signé par Light partagent l'id mais pas la signature : désinstaller la version de dev du LP3 avant d'installer depuis la Tool Library (API Tool Manager, voir notes Countdowns).
- Après installation, quitter et relancer le Tool Manager du téléphone pour qu'il voie le dossier du tool.
- Les workflows Release et Release Preview hérités de `light-sdk` échouent faute de secrets : les désactiver (avec l'accord de Gauthier), garder PR Check.

## Checklist de soumission

- [ ] SDK à jour avec `upstream`, build release propre en local
- [ ] `lighttool.toml` : `versionName = "1.0.0"`, `versionCode` correct, `serverPackage = "com.lightos"`
- [ ] Test complet sur le LP3 (GAU-599), sauvegarde et restauration Tool Manager incluses
- [ ] README public : description, données locales, aucune donnée ne sort, licence
- [ ] Captures 1080 × 1240 dans `captures/submit/`
- [ ] Dépôt public (accord Gauthier), tag `v1.0.0`
- [ ] Tool créé sur le dashboard, images ajoutées, build soumise
- [ ] Version approuvée et visible sur tools.thelightphone.com
