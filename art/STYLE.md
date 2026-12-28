# Charte graphique

Cette charte est la seule référence de style : toute texture du jeu la suit, quel que soit son
auteur. Pour faire évoluer le style, on modifie ce fichier, jamais une règle locale ailleurs.

## Inspiration et originalité

Le style s'inspire du **tower defense mobile en dessin animé peint** : décors verdoyants vus de
haut, chemins de terre sinueux, tours trapues en pierre, petites troupes de monstres, interface
en plaques de métal et carte du monde sur parchemin. Le propriétaire du projet a montré des
captures de jeux existants comme références d'ambiance. Ces jeux ne doivent pas être copiés : ce
serait du plagiat.

On reprend ce qui appartient au genre : la vue, le rendu dessin animé, la lisibilité, les codes
de couleur, l'organisation générale d'un écran de jeu. On ne reprend jamais ce qui appartient à
un jeu précis :
- un personnage, un monstre, une tour, une icône ou un décor reconnaissable, même redessiné ;
- un emblème, un blason, un logo, un nom de lieu ou de personnage ;
- la composition exacte d'un écran ou d'une carte existante.

Chaque élément part d'une idée propre au jeu, écrite avant de dessiner : sa fonction, sa
silhouette et ce qui le distingue. Si un dessin rappelle un élément précis d'un jeu connu, on le
change : silhouette, matière ou couleur dominante.

Identité propre du royaume du joueur : **emblème d'un soleil d'or à huit rayons sur fond bleu**,
pierre claire aux joints bien marqués, toits et plateformes en bois. Il se lit sur les
bannières, les boucliers et les plaques des tours.

## Univers

Fantasy médiévale lumineuse au ton léger, sans gore. Le joueur défend son royaume (prairies,
villages, forêts, montagnes enneigées) contre des hordes de gobelins, de créatures des marais,
de squelettes des cryptes et de démons des volcans. Chaque région a son ambiance : prairie
verte, neige bleutée, lande volcanique grise et rouge.

## Le style en une phrase

Dessin animé peint : contour brun très sombre, épais autour des silhouettes et fin à
l'intérieur, aplats francs et chauds, trois tons par matière, petits traits de texture (brins,
fissures, cailloux), lumière venant du haut à gauche, vue de dessus légèrement inclinée.

## Règles communes à toutes les textures

### Couleurs
- Uniquement les couleurs de `art/palette.txt`, écrites en `#rrggbb`. L'outil refuse le reste.
- Couleurs saturées et chaudes, jamais ternes : l'herbe est vert-jaune vif, le chemin beige
  sable, la pierre grise tirant sur le chaud.
- Chaque matière utilise sa rampe : base au milieu, un cran plus sombre pour l'ombre, un cran
  plus clair pour la lumière. Au plus trois crans visibles sur une même pièce, quatre pour une
  grande surface de décor.
- Pas de noir pur, sauf pour l'ombre portée. Le contour est `encre` (#2b1f1a).

### Lumière et volume
- Une seule lumière, en haut à gauche, pour tout le jeu.
- Ombre propre : un aplat net sur le côté bas-droit de chaque volume, sans flou ni dégradé.
- Lumière : un liseré ou une tache claire sur le côté haut-gauche. Le métal et les gemmes ont en
  plus un petit éclat `texte` ou `*-4`.
- Ombre portée au sol pour les tours, les monstres, les héros et les décors posés : une ellipse
  `#000000` avec `opacity="0.25"`, sous la base, un peu décalée vers le bas-droit. Les sols et
  l'interface n'en ont pas.

### Contour
- Contour de silhouette : `stroke="#2b1f1a"`, épaisseur 2 unités, avec
  `stroke-linejoin="round"` et `stroke-linecap="round"`. Il entoure la forme entière, comme un
  trait d'encre de dessin animé.
- Détails intérieurs (joints de pierre, planches, plis, yeux) : épaisseur 1, en `encre` ou dans
  le ton le plus sombre de la rampe.
- Bords des zones de sol (herbe contre chemin) : pas de trait `encre`, mais une bordure ondulée
  dans le ton sombre de l'herbe.
- Projectiles, effets lumineux, feu et magie : contour facultatif, remplacé par un halo clair.

### Formes, texture et lisibilité
- Formes rondes et trapues, aux proportions exagérées comme des figurines : grosses têtes,
  bases larges, toits débordants. Les angles sont adoucis.
- Feuillage : ne pas séparer les bosses par de petits arcs isolés, qui forment des visages à la
  taille réelle ; suivre le vrai bord des bosses avant.
- Les bords sont légèrement irréguliers (bosses du feuillage, pierres inégales) plutôt que
  géométriques : c'est ce qui donne l'aspect dessiné à la main.
- Texture par petits traits et taches, jamais par dégradé : brins d'herbe, cailloux sur le
  chemin, fissures dans la pierre, veinures du bois. Quelques-uns suffisent : 3 à 8 par surface.
- Aucun détail coloré plus petit que 2 unités (rivets et éclats compris : 2 de diamètre au
  moins) : il disparaît à l'écran. Les traits intérieurs de 1 restent permis.
- Dans un cadre de 32x32, aucune forme contourée ne fait moins de 3 unités de large : sinon le
  contour la mange et elle devient une tache d'encre. Pas de membre fin tracé au seul trait ;
  le cuir et les matières sombres montent d'un cran pour ne pas se confondre avec l'encre.
- Le symbole qui identifie un élément (arc d'une tour, emblème) peut avoir un contour
  jusqu'à 3,5 pour rester lisible ; c'est la seule exception à l'épaisseur de 2.
- La silhouette seule doit permettre de reconnaître l'élément. Pour le vérifier, imaginer le
  sprite tout noir.
- Échelle : les monstres sont petits face au décor (24 à 48 unités pour les ennemis courants).
  On exagère donc ce qui les identifie : arme, cornes, crâne, couleur de peau.

### Code de couleur des camps
C'est ce qui rend le jeu lisible d'un coup d'œil. À respecter partout :
- **Alliés** (tours, héros, projectiles alliés) : pierre et bois pour les matières, bleu
  `allie-*` pour les tissus et bannières, garnitures `or-*`, emblème du soleil d'or. Jamais de
  rouge dominant.
- **Ennemis** (monstres, projectiles ennemis) : peaux et accents `poison-*`, `rouge-*`,
  `violet-*` ou `os-*`, yeux clairs et brillants (`feu-4`, `poison-4`, `rouge-4`). Jamais de
  bleu `allie-*` ni de garniture or.
- **Décor** (cartes) : couleurs vives mais moins contrastées que les unités, pour qu'elles
  ressortent dessus. Aucune couleur de camp.
- **Interface** : plaques et cadres en `fer-*` avec rivets et liserés `or-*`, texte `texte`
  bordé d'`encre`, or et gemme pour l'argent, rouge pour les actions dangereuses, violet pour
  la mana.

## Format technique

- Un fichier SVG par image, dans `art/svg/<categorie>/<identifiant>.svg`.
- Identifiant en minuscules, sans accent, avec des `_` entre les mots : `tour_archer_n1.svg`.
- Racine : `<svg xmlns="http://www.w3.org/2000/svg" width="W" height="H" viewBox="0 0 W H">`,
  où W x H est l'une des tailles de `art/formats.txt` pour la catégorie.
- Premier enfant : un `<title>` qui décrit l'image en français, par exemple « Tour d'archer,
  niveau 1 ». Les titres servent de catalogue des textures.
- Éléments permis : `svg`, `g`, `path`, `circle`, `ellipse`, `rect`, `polygon`, `polyline`,
  `line`, `defs`, `clipPath`, `use`, `title`, `desc`. Pas de dégradé, de filtre, de flou, de
  masque, de texte ni d'image intégrée.
- Les couleurs passent uniquement par les attributs `fill` et `stroke`, jamais par un attribut
  `style` ni une balise `<style>`. Chaque forme doit avoir un `fill`, sur elle ou sur un `g`
  parent ; `none` compte comme une valeur.
- Origine en haut à gauche, axe y vers le bas (convention SVG).
- La commande `.\gradlew.bat tools:art` vérifie tout cela. Elle produit le PNG dans
  `assets/textures/<categorie>/` à 2 pixels par unité, et des planches d'aperçu dans
  `art/apercu/`.

## Animations

Une animation est une **planche** : un seul SVG découpé en cases égales, 6 images par ligne, une
ligne par action. Le jeu joue les images de gauche à droite.

- Chaque pièce du personnage (tête, torse, bras, jambe, arme) est dessinée **une fois** dans
  `<defs>`, puis posée dans chaque case par `<use>` avec sa propre position et sa rotation. On
  n'écrit pas six fois le même dessin, et le personnage reste identique d'une image à l'autre.
- **Ligne 1**, en boucle : déplacement (monstres, gardes) ou attente (archers et mages, qui ne
  quittent pas leur tour). L'image 6 doit s'enchaîner avec l'image 1.
- **Ligne 2** : attaque, tir ou soin. L'image 1 part de la pose de repos, 2 et 3 préparent le
  geste (élan bien lisible), **l'image 4 est l'instant du coup ou du tir**, 5 et 6 reviennent au
  repos. Le jeu applique les dégâts ou crée le projectile à l'image 4.
- **Ligne 3**, jouée une seule fois : mort (monstres et gardes ; archers et mages ne meurent pas).
  1 = le coup reçu, 2 à 4 = la chute, 5 = le corps touche le sol avec un petit rebond ou un nuage
  de poussière, 6 = corps immobile au sol, que le jeu fait ensuite disparaître en fondu. Ton léger :
  ni sang ni blessure. La chute est propre à chaque personnage.
- Les mouvements sont francs et exagérés : à la taille réelle, un écart de moins de 2 unités ne
  se voit pas. Le corps participe (bascule, rebond, écrasement), pas seulement le bras.
- Les pieds restent au même point d'ancrage dans toutes les cases : (24, 42) en 48x48, (32, 56)
  en 64x64, (48, 86) en 96x96. L'ombre portée ne bouge pas, sauf pour un monstre volant, dont
  le corps monte et descend au-dessus d'une ombre fixe.
- Au moins 1 unité vide sur chaque bord de case, même en pleine extension : l'outil refuse une
  case vide ou un dessin qui touche le bord.
- Le projectile n'est pas dessiné une fois parti : c'est une texture à part.
- `art/apercu/animations.html` joue toutes les planches ; l'outil la refait à chaque rendu.

## Règles par catégorie

### Tours (`tours`, 64x96)
- **Point d'ancrage** : le point (32, 90) de la tour se pose sur le point (32, 40) de
  `emplacement` ; le jeu aligne ces deux points.
- La tour se pose sur un emplacement de construction de 64 unités de large. Sa base repose
  vers y = 88 à 92, avec l'ombre portée centrée autour de (34, 90). Le haut dépasse vers le
  haut de l'écran.
- Vue de dessus inclinée : on voit le dessus (plateforme, créneaux, bouche du canon, toit) en
  ellipse et la face avant. Corps trapu, souvent cylindrique ou en tronc de pyramide, cerclé de
  bandes de fer et de rivets.
- Une tour se reconnaît à sa silhouette et à son symbole (arc, cristal, canon, chaudron), pas
  seulement à sa couleur.
- Niveaux `_n1`, `_n2`, `_n3` : même plan au sol et même symbole, mais une matière dominante qui
  change pour qu'on reconnaisse le niveau d'un coup d'œil. Le n1 est surtout en bois ; le n2 mêle
  pierre et bois cerclés de fer ; le n3 est entièrement en pierre taillée, garni d'or, avec un
  sommet plus haut.
- Les cinq tours : `tour_archer`, `mortier`, `tour_mage_noir` (dégâts), `tour_mage_blanc`
  (affaiblit les ennemis) et `poste_garde` (déploie des gardes, n'attaque pas).
- **Occupants** : les archers (1, 2 puis 3 selon le niveau) et le mage ne sont pas dessinés sur la
  tour, le jeu les pose sur sa plateforme. Le sommet reste donc ouvert et dégagé. Pour qu'ils
  soient bien *dans* la tour, `<tour>_nX_avant` (64x96, même cadrage) redessine seulement le
  parapet avant : le jeu affiche la tour, les occupants, puis ce parapet.
- Tir du mortier : `mortier_nX_tir`, planche 64x96 de 6 images sur une ligne. La tour entière y
  figure, seuls la bouche à feu, la flamme et la fumée bougent.
- Arme qui pivote : `<tour>_arme` en 32x32, vue de dessus, pointant vers la droite (angle 0),
  avec le centre de rotation au centre de l'image.

### Monstres (`monstres`)
- Tailles : petit 32x32, moyen 48x48, grand 64x64, boss 128x128. Le corps n'occupe qu'une
  partie du cadre : un gobelin de base mesure environ 24 unités dans un cadre de 32.
- Vus de trois quarts en léger surplomb, tournés vers la droite ; le jeu les retourne pour la
  gauche. Les pieds sont dans le dernier sixième de l'image, avec l'ombre portée dessous.
- Fichier : `<monstre>_anim`, une planche de trois lignes (déplacement, attaque ou soin pour un
  soigneur, mort). La première image sert de sprite fixe. La case est plus grande que le monstre, pour
  laisser de la place aux gestes : 48x48 pour les petits, 64x64 pour les moyens, 96x96 pour les
  grands.
- Hauteurs du corps, pour des tailles relatives crédibles : gobelin 24, chauve-souris 20 (ailes
  de 36 d'envergure), chaman gobelin 28, loup 26 (et 42 de long), hobgobelin 36, orc 42, troll 64.
- Plus un monstre est fort, plus il est grand, massif et chargé d'accents de camp (armure,
  cornes, crânes).

### Unités alliées (`unites`)
- Planches 48x48 tournées vers la droite : `archer_anim`, `mage_noir_anim`, `mage_blanc_anim`
  (attente, tir) et `garde_n1_anim`, `_n2_`, `_n3_` (marche, attaque, mort).
- Hauteurs : archer 24 et pas plus de 16 de large au repos (trois tiennent sur une tour), mages
  28, gardes 28.
- Mêmes proportions de figurine que les monstres, au camp allié : tissu `allie-*`, garnitures
  `or-*`. Plus simples qu'un héros : ce sont des soldats anonymes.

### Héros (`heros`)
- Sprite de jeu avec les mêmes conventions que les monstres : tourné vers la droite,
  pieds en bas, ombre portée. Un héros est plus grand qu'un monstre moyen et a une tête plus
  grosse (environ un tiers de sa hauteur).
- Fichier de jeu : `<heros>_anim`, planche de cases 96x96, pieds en (48, 86), cinq lignes de 6 images :
  marche, attaque, mort, compétence (le coup porte à l'image 4) et ultime (en boucle, l'image 6
  s'enchaîne avec la 1). La première image de l'attaque sert de pose de repos. Le corps mesure environ
  48 unités sans l'arme ni le panache.
- Icônes de ses deux pouvoirs, en 64x64 dans `interface`, sans anneau : `<heros>_competence` et
  `<heros>_ultime`. Le jeu les pose sur un bouton rond.
- Portrait pour le Hall des héros : `<heros>_portrait` en 128x128. C'est un buste de trois
  quarts tourné vers la droite, plus détaillé, sans fond et sans ombre portée.
- Chaque héros a une couleur signature tirée de la palette, en plus du bleu allié, et un
  accessoire qui le distingue en silhouette.

### Divers (`cartes`, `projectiles`, `effets`, `interface`)
- **Fonds de niveau** en 1280x720, peints d'une seule pièce comme un décor de dessin animé :
  - herbe vive avec touffes et fleurs blanches ;
  - chemin sable sinueux, large d'environ 64 à 96 unités, parsemé de cailloux ;
  - bordure ondulée vert sombre entre l'herbe et le chemin ;
  - lisières de forêt en masses de feuillage arrondies et serrées.
  Le décor laisse de la place aux emplacements de construction et ne dessine ni tours ni unités.
- **Emplacement de construction** (`emplacement`, 64x64) : plateforme légèrement surélevée
  centrée en (32, 40), point d'ancrage des tours, avec son ombre portée.
- **Emplacements de construction** et décors posés (arbres, rochers, souches, tonneaux,
  maisons) en 64x64, 128x128 ou 192x128, avec contour et ombre portée.
- **Tuiles** 64x64, seulement si le jeu en a besoin. Elles se raccordent sans couture et n'ont
  pas de contour `encre`.
- **Carte du monde** en 1280x720, sur parchemin (`parchemin-*`), presque d'une seule teinte brune.
  Le dessin imite la plume : traits d'`encre` irréguliers et semi-transparents, montagnes à
  arêtes ouvertes avec hachures côté ombre, forêts en masse festonnée, côte doublée de fins
  liserés. Le fond est peint par taches et coups de pinceau, les bords s'assombrissent. Garder
  le centre et les zones de boutons peu chargés. On peut colorer les régions débloquées.
- **Projectiles** (16x16 ou 32x32), pointant vers la droite et centrés.
- **Effets** (impact, explosion, gel) : étoiles, nuages ronds, éclats aux couleurs vives de leur
  élément. `opacity` est permis. Pas d'onomatopée écrite, puisque le texte est interdit.
- **Interface** (48x48 à 128x128) :
  - boutons ronds avec un anneau de métal (`fer-*`) et une icône pleine au centre ;
  - plaques à coins arrondis, rivets et liseré doré ;
  - icônes d'objets dessinées comme des objets du monde (sac, livre, marteau), avec contour et
    lumière.
- **Texte** : jamais dans les images. Le jeu écrit tout avec la police Lilita One
  (`assets/fonts`, licence libre SIL OFL 1.1, voir `assets/fonts/OFL.txt`), en lettres
  `texte` ou `or-3` pour les titres, avec un contour `encre` et une ombre portée vers le bas,
  comme les images. Une plaque ou un bouton prévu pour du texte garde une zone unie et sombre.

## Avant de dessiner

1. Relire cette charte et `art/palette.txt`.
2. Regarder `art/apercu/tout.png` (une rangée par catégorie, à la taille du jeu) et la planche
   de sa catégorie. Le but est de s'aligner sur ce qui existe déjà : même épaisseur de contour,
   même densité de détail, même saturation.
3. Écrire en une phrase l'idée propre de l'élément (fonction, silhouette, signe distinctif) et
   vérifier qu'elle ne décrit pas un élément d'un jeu existant.
4. Après le rendu, comparer la nouvelle image avec ses voisines dans la planche. Si elle
   détonne (plus détaillée, plus terne, contour différent), la corriger.
