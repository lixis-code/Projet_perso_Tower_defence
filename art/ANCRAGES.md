# Points d'ancrage

Positions à reprendre dans les données du jeu, en unités, depuis le coin haut gauche de l'image
(axe y vers le bas). Le PNG fait le double. À corriger ici si un dessin change.

## Tours (cadre 64x96)

| Élément | Niveau 1 | Niveau 2 | Niveau 3 |
|---|---|---|---|
| Pieds des archers | (32, 46) | (20, 40) (39, 40) | (16, 33) (48, 33) (32, 35) |
| Pieds du mage noir | (32, 50) | (32, 44) | (32, 37) |
| Pieds du mage blanc | (32, 50) | (32, 44) | (32, 38) |
| Départ du boulet (image 4 du tir) | (32.5, 44) | (31.7, 36) | (31.9, 30) |
| Pas de porte du poste de garde | (32, 90) | (32, 90) | (32, 90) |

Ordre d'affichage : tour, occupants dans l'ordre du tableau, puis `_avant`.

## Unités (case 48x48, pieds en (24, 42))

| Élément | Position à l'image 4 de la ligne 2 |
|---|---|
| Départ de la flèche de l'archer | (36, 32) |
| Départ du sort du mage noir | (36, 34) |
| Départ du sort du mage blanc | (38, 25) |

Les gardes et les monstres ont une ligne 3 (mort), jouée une fois puis effacée en fondu.

Marche des gardes : avancer d'environ 3 unités par image, sinon les pieds glissent.

## Projectiles

Pivoter autour du centre de la case, (16, 16). Ne pas faire pivoter le boulet : son reflet tournerait.

## Monstres

Pieds en (24, 42), (32, 56) ou (48, 86) selon la case (48, 64 ou 96). Le « pas » est l'avance par
image pour que les pieds ne glissent pas : vitesse = pas x images par seconde.

| Monstre | Case | Pas |
|---|---|---|
| Gobelin | 48 | 5 |
| Chaman gobelin | 48 | 3,6 |
| Hobgobelin | 64 | 5,3 |
| Loup | 64 | 8 |
| Orc | 64 | 6,2 |
| Troll | 96 | 10 |
| Chauve-souris | 48 | vole, libre ; viser 20 unités au-dessus du sol |

## Décors, emplacements et bannières

Leurs points d'ancrage sont lus par le jeu dans `assets/data/ancrages.json` (y compté depuis le haut, comme dans les SVG). Tout nouveau décor posé sur une carte doit y être ajouté.
