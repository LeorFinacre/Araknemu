# Mémo : plusieurs serveurs de jeu avec Docker

## Principe

```
Client Dofus ──4444──> [araknemu]  authentification + serveur de jeu 1 ──5555──< Client
                           │ bus (4445, interne à Docker, jamais publié)
                           └──< [araknemu-test]  serveur de jeu 900 ──5556──< Client
```

- Le serveur d'authentification ouvre un **bus**. Les autres serveurs de jeu s'y connectent et lui déclarent leur id, leur IP et leur port.
- Quand un joueur choisit un serveur, l'authentification envoie au client l'IP et le port **déclarés par ce serveur de jeu**, puis ferme la connexion. Le client se connecte ensuite seul au serveur de jeu.
- Tous les serveurs utilisent la même base : les comptes sont partagés, et les personnages sont séparés par id de serveur.

## Les fichiers

| Fichier | Dans git ? | Rôle |
|---|---|---|
| `docker-compose.yaml` | oui | Installation par défaut : un processus + MariaDB. **Ne pas le modifier sur le serveur.** |
| `docker-compose.local.yaml` | non (ignoré) | Ta vraie installation (plusieurs serveurs, base externe…) |
| `.env` | non (ignoré) | Variables : base, IP, clé du bus, `COMPOSE_FILE` |
| `config.ini` | non (ignoré) | Configuration du processus d'authentification (facultatif) |
| `config-test.ini` (`config-*.ini`) | non (ignoré) | Configuration d'un serveur de jeu supplémentaire |
| `.env.example`, `config.ini.dist` | oui | Modèles, sans aucun secret |

Avec `COMPOSE_FILE=docker-compose.local.yaml` dans `.env`, la commande `docker compose` utilise **uniquement** le fichier local. Un `git pull` ne touche jamais aux fichiers ignorés.

## La clé du bus

- **Une seule** valeur secrète, **identique** des deux côtés :
  - côté authentification : `[realm] bus.key`
  - côté serveur de jeu : `[game] realm.key`
- Avec `config.ini.dist`, les deux options valent `$REALM_BUS_KEY` : une ligne dans `.env` suffit.
- Générer une clé : `openssl rand -hex 32`
- La clé ne passe jamais sur le réseau : le serveur de jeu signe un défi aléatoire avec elle (HMAC-SHA256).
- Si la clé change, il faut recréer tous les conteneurs.

## Les adresses (le piège principal)

| Option | Valeur avec Docker | Utilisée par |
|---|---|---|
| `[realm] bus.ip` | `0.0.0.0` (`REALM_BUS_IP`) | l'authentification, pour accepter les autres conteneurs |
| `[game] realm.host` | `araknemu` (nom du service) | le serveur de jeu, pour joindre le bus |
| `[game] server.ip` | IP publique ou locale du Debian (`GAME_HOST`) | le **client**, pour joindre le serveur de jeu |
| `[game] server.port` | le port publié par le compose (5555, 5556…) | le **client** |

- `127.0.0.1` dans un conteneur désigne **ce conteneur lui-même**.
- Une valeur écrite en dur dans un fichier `.ini` monté **passe avant** les variables du `.env` et du compose. Pour garder la variable : `server.ip = ${GAME_HOST:-127.0.0.1}`.
- Hors Docker (`java -jar` directement), `realm.host = 127.0.0.1`.

## Ajouter un serveur de jeu

1. **Id** : il doit exister dans les langs du client (le nom affiché vient des langs, pas du serveur). Chaque id ne sert qu'à un seul serveur.
2. **Configuration** `config-xxx.ini` (copie de `config.ini.dist`) :
   ```ini
   [realm]
   enabled = false

   [game]
   id = 900
   realm.remote = true
   realm.host = araknemu
   realm.port = 4445
   realm.key = $REALM_BUS_KEY
   server.port = 5556
   server.ip = ${GAME_HOST:-127.0.0.1}
   ```
3. **Service** dans `docker-compose.local.yaml` :
   ```yaml
     araknemu-test:
       image: araknemu:local
       env_file:
         - .env
       restart: on-failure
       ports:
         - "5556:5556"
       volumes:
         - ./config-test.ini:/srv/config.ini
         - ./logs/test:/srv/logs
         - ./scripts:/srv/scripts
       depends_on:
         - araknemu
   ```
   Le service `araknemu` doit avoir `image: araknemu:local` pour que l'image soit réutilisée.
4. **Authentification** : `REALM_BUS_ENABLED=true`, `REALM_BUS_IP=0.0.0.0` et `REALM_BUS_KEY` dans `.env`, ou les mêmes valeurs écrites dans son `config.ini`.
5. **Réseau**, à ne pas oublier :
   - pare-feu du Debian : ouvrir le port (`5556/tcp`) ;
   - **routeur / box : rediriger le port 5556 vers le Debian** ;
   - ne jamais publier le port du bus (4445).
6. `mkdir -p logs/test && docker compose up -d`

## Mettre à jour les sources sur le Debian

```bash
cd ~/Araknemu
git pull
docker compose build
docker compose up -d
```

Ensuite, passer les scripts SQL de la version (dossier des scripts SQL, avec leur rollback). Sur le Debian, **les noms de table sont sensibles à la casse et en majuscules** (`PLAYER`, `NPC_QUESTION`, `MONSTER_GROUP`…).

### Une seule fois : passer à `docker-compose.local.yaml`

Si `docker-compose.yaml` a été modifié sur le Debian, `git pull` le refusera. Avant le premier pull :

```bash
cp docker-compose.yaml docker-compose.local.yaml
echo "COMPOSE_FILE=docker-compose.local.yaml" >> .env
git checkout -- docker-compose.yaml
git pull
docker compose config --services   # doit lister araknemu, araknemu-test…
```

## Dépannage

| Symptôme | Cause probable |
|---|---|
| `The bus key must be configured ([game] realm.key)` | `REALM_BUS_KEY` absent du `.env`, ou `realm.key` vide dans le `.ini` monté |
| « Cannot connect to the authentication server … retry » en boucle | `realm.host` incorrect (doit être `araknemu`), `bus.ip` resté à `127.0.0.1`, ou bus désactivé |
| Serveur de jeu refusé par le bus | clés différentes, ou id déjà utilisé par un autre serveur connecté |
| Mauvais nom de serveur dans le client | mauvais id : vérifier quel fichier est vraiment monté (`docker compose config`) |
| Déconnecté après le choix du serveur, sans erreur dans les logs | le client n'atteint pas `server.ip:server.port` : port non redirigé sur la box, pare-feu, `server.ip` à `127.0.0.1`, ou IP publique utilisée depuis le réseau local sans que la box sache renvoyer la connexion vers le réseau local |
| Le client atteint-il le serveur ? | `logs/test/trace.log` doit afficher « Session opened » ; depuis Windows : `Test-NetConnection <ip> -Port 5556` |
| Warning `sun.misc.Unsafe` au démarrage | Java 24 ou plus hors Docker : ajouter `--sun-misc-unsafe-memory-access=allow` (l'image Docker est en Java 17) |

Commandes utiles :
```bash
docker compose ps
docker compose logs -f araknemu-test
docker compose exec araknemu-test env | grep -E 'GAME_|REALM_'
docker compose config            # configuration finale, après fusion des variables
```
