# To-do pour LightOS : spec v1

Tool Light Phone III : une liste de tâches unique et ultra minimale. En haut les tâches à faire, en bas les tâches terminées, cochées et barrées. Interface en anglais (US), seule langue de LightOS. Id `com.gauthierhien.todo`, libellé « To-do » (« todo » partout en interne : dossier, dépôt, code, dossier de données).

Linear : projet « Todo App LightOS » (P-GAU-29), stories GAU-593 (S1 socle) à GAU-600 (S8 soumission).

## 1. Périmètre

Dans la v1 :

- Une seule liste : tâches à faire en haut, tâches terminées en dessous.
- Ajouter, modifier, cocher, décocher, supprimer une tâche.
- Vider d'un coup toutes les tâches terminées (avec confirmation).
- Stockage local, sauvegardé et restauré par le Tool Manager.

Hors v1 : dates et heures d'échéance, rappels et notifications, listes multiples, sous-tâches, arborescence, tags, priorités, réordonnancement manuel, recherche, synchronisation, réseau. Aucune permission Android.

## 2. Modèle de données

Une tâche (`Todo`) :

| Champ | Type | Règle |
|---|---|---|
| `id` | UUID (texte) | Généré à la création. |
| `text` | texte | Obligatoire, espaces de bord retirés, jamais vide. Plusieurs lignes non autorisées (saisie sur une ligne). |
| `done` | booléen | `false` à la création. |
| `createdAt` | instant | Date de création. |
| `completedAt` | instant ou null | Renseigné quand la tâche est cochée, remis à null quand elle est décochée. |

Ordre : l'ordre des tâches est celui du tableau enregistré (ordre explicite), à faire d'abord, puis terminées.

Stockage : `files/shared/todo/todos.json` via `LightFileShare.writeBytes` (écriture atomique), visible et sauvegardé par le Tool Manager (dossier `todo`). Le format porte un champ `version: 1`. Un fichier illisible est renommé `todos.json.bad` et la liste repart vide, comme Babylog et Subscriptions. Après une restauration par le Tool Manager, `onToolManagerDataUpdate` recharge la liste.

## 3. Règles de la liste

- **Ajout** : la nouvelle tâche va à la fin des tâches à faire. Texte vide ou uniquement blanc refusé (rien n'est créé).
- **Cocher** : la tâche passe en tête des tâches terminées (la dernière terminée est la première de la section).
- **Décocher** : la tâche revient à la fin des tâches à faire.
- **Modifier** : le texte est remplacé (espaces de bord retirés) ; un texte vide est refusé et l'ancien texte est gardé. La position et l'état ne changent pas.
- **Supprimer** : la tâche disparaît, après confirmation.
- **Vider les terminées** : toutes les tâches terminées disparaissent, après confirmation. Les tâches à faire ne bougent pas.

Choix inspiré des apps de référence (Things, Rappels) : une tâche cochée quitte les tâches à faire ; LightOS n'ayant pas d'animation, le déplacement est immédiat.

## 4. Écrans

Composants natifs du SDK en priorité (`LightTopBar`, `LightBottomBar`, `LightText`, `LightIcon`, `LightScrollView`), libellés de barre en CAPITALES, pas d'appui long, pas d'animation, molette laissée au système. LightOS n'a pas de boîte de dialogue : les confirmations sont des écrans à part (`DeleteScreen` de Subscriptions).

### 4.1 Liste (écran initial)

- `LightTopBar` : titre « To-do ».
- Lignes : à gauche l'icône `LightIcons.SELECT_OFF` (à faire) ou `SELECT_ON` (terminée), toucher l'icône coche ou décoche. À droite le texte en `LightText` ; une tâche terminée est en `strikethrough = true, lighten = true`. Toucher le texte ouvre l'écran d'édition.
- Tâches à faire puis terminées, dans une liste défilante (`ScrollColumn` de Subscriptions, ou `LightLazyScrollView` si la longueur l'exige).
- `LightBottomBar` : `CLEAR` (seulement s'il existe au moins une tâche terminée) et le crayon-plus (icône `COMPOSE_MESSAGE`, comme Notes et Timer).
- Vide : « No to-dos yet. »

### 4.2 Ajout et modification

- Le crayon-plus ouvre directement l'éditeur de texte LightOS (`editText`, titre « New To-do », bouton `SAVE`, une ligne). Valider ajoute la tâche, revenir n'ajoute rien.
- Toucher le texte d'une tâche ouvre directement l'éditeur de texte LightOS (titre « Edit To-do », texte de la tâche, `SAVE` au centre, icône `TRASH` à droite). `SAVE` enregistre (texte vide ignoré), `TRASH` mène à la confirmation de suppression, le retour ne change rien. Demandé par Gauthier le 14 décembre 2026 : plus d'écran d'édition intermédiaire.

### 4.3 Confirmations

- Supprimer (TRASH) : « Delete this to-do? », barre `CANCEL` / `DELETE`.
- Vider (CLEAR) : « Clear n completed? » (« Clear 1 completed? » au singulier), barre `CANCEL` / `CLEAR`.
- Après l'action, retour à la liste.

## 5. Critères d'acceptation

- Une tâche ajoutée apparaît à la fin des tâches à faire ; un texte blanc n'ajoute rien.
- Cocher une tâche la place en tête des terminées, cochée et barrée ; la décocher la remet à la fin des tâches à faire.
- `CLEAR` n'apparaît que s'il y a des terminées et ne supprime qu'elles, après confirmation.
- Les modifications survivent à la fermeture du tool et à une sauvegarde puis restauration par le Tool Manager.
- Un `todos.json` illisible est renommé `.bad` et le tool démarre avec une liste vide.
- Le tool fonctionne en mode avion (aucun accès réseau) et ne demande aucune permission.
- Aucun tiret cadratin dans l'interface, la doc ou le code.
