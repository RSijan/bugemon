Voici la version mise à jour de la documentation de votre protocole réseau, intégrant la nouvelle architecture "Server-Authoritative" avec les nouveaux messages de combat, les nouveaux flux et l'utilisation des DTOs pour la sécurité de la sérialisation.

Vous pouvez copier-coller ce contenu pour remplacer votre ancien fichier `.md` :

***

# Documentation du protocole réseau — Bugemon

## Vue d'ensemble

La communication réseau repose sur un échange de messages JSON sérialisés. Chaque message hérite de `NetworkMessage` et porte un champ `messageType` qui en détermine le type. La désérialisation est centralisée dans `MessageParser`, qui lit ce champ et instancie la sous-classe correspondante via Gson.

---

## Architecture générale

```text
NetworkMessage  (classe abstraite)
    |
    +-- messages_type/
            HostRequestMessage
            JoinRequestMessage
            LeaveLobbyMessage
            SyncLobbyMessage
            SendChallengeMessage
            AcceptChallengeMessage
            DeclineChallengeMessage
            SendCustomsBugemonsMessage
            CombatStartMessage          <-- NOUVEAU
            CombatActionMessage         <-- MIS À JOUR (utilise un DTO)
            TurnResultMessage           <-- NOUVEAU
            ForcedSwitchRequestMessage  <-- NOUVEAU
            CombatEndMessage            <-- NOUVEAU
            ErrorMessage
```

Tous les messages sont sérialisés en JSON avant envoi et désérialisés à la réception par `MessageParser.parse(String jsonReceived)`.

---

## Types de messages

### Lobby

#### `HOST_REQUEST`
**Classe :** `HostRequestMessage`  
**Émetteur :** Client  
**Description :** Demande au serveur de créer un nouveau lobby dont l'émetteur sera l'hôte.

#### `JOIN_REQUEST`
**Classe :** `JoinRequestMessage`  
**Émetteur :** Client  
**Description :** Demande à rejoindre le lobby d'un hôte existant.

#### `LEAVE_REQUEST`
**Classe :** `LeaveLobbyMessage`  
**Émetteur :** Client  
**Description :** Notifie que le joueur quitte le lobby.

#### `SYNC_LOBBY`
**Classe :** `SyncLobbyMessage`  
**Émetteur :** Serveur (Hôte)  
**Description :** Broadcast envoyé par le serveur en réponse à un `HOST_REQUEST` ou `JOIN_REQUEST` réussi. Contient la liste actualisée des joueurs.

---

### 2. Challenges

#### `SEND_CHALLENGE`
**Classe :** `SendChallengeMessage`  
**Émetteur :** Client  
**Description :** Lance un défi de combat vers un autre joueur. Embarque l'équipe du challenger sous forme de DTOs.

#### `ACCEPT_CHALLENGE`
**Classe :** `AcceptChallengeMessage`  
**Émetteur :** Client  
**Description :** Accepte un défi de combat reçu. Embarque l'équipe du joueur acceptant sous forme de DTOs.

#### `DECLINE_CHALLENGE`
**Classe :** `DeclineChallengeMessage`  
**Émetteur :** Client  
**Description :** Refuse un défi de combat reçu.

#### `SEND_CUSTOMS_BUGEMONS`
**Classe :** `SendCustomsBugemonsMessage`  
**Émetteur :** Client  
**Description :** Partage une liste de Bugemons personnalisés avant un combat via des DTOs.

---

### 3. Phase de Combat

#### `COMBAT_START`
**Classe :** `CombatStartMessage`  
**Émetteur :** Serveur (Hôte)  
**Description :** Notifie que le combat commence et fournit une graine (seed) pour synchroniser l'aléatoire.
| Champ | Type | Description |
|---|---|---|
| `messageType` | `String` | `"COMBAT_START"` |
| `randomSeed` | `long` | Graine aléatoire à injecter dans le `Random` des clients |

#### `COMBAT_ACTION`
**Classe :** `CombatActionMessage`  
**Émetteur :** Client  
**Description :** Communique l'action choisie par un joueur. Encapsule un objet `CombatActionDTO`.
| Champ | Type | Description |
|---|---|---|
| `messageType` | `String` | `"COMBAT_ACTION"` |
| `combatAction` | `CombatActionDTO` | Le DTO contenant le type d'action et les identifiants concernés |

#### `TURN_RESULT`
**Classe :** `TurnResultMessage`  
**Émetteur :** Serveur (Hôte)  
**Description :** Envoyé une fois que le serveur a calculé le tour. Contient la liste des événements à animer par les clients.
| Champ | Type | Description |
|---|---|---|
| `messageType` | `String` | `"TURN_RESULT"` |
| `combatSteps` | `List<CombatStepDTO>` | Liste ordonnée des étapes du combat (dégâts, effets, KO) |

#### `FORCED_SWITCH_REQUEST`
**Classe :** `ForcedSwitchRequestMessage`  
**Émetteur :** Serveur (Hôte)  
**Description :** Demande à un joueur spécifique de remplacer son Bugemon qui vient d'être mis K.O.
| Champ | Type | Description |
|---|---|---|
| `messageType` | `String` | `"FORCED_SWITCH_REQUEST"` |
| `playerId` | `String` | Identifiant du joueur qui doit agir |

#### `COMBAT_END`
**Classe :** `CombatEndMessage`  
**Émetteur :** Serveur (Hôte)  
**Description :** Clôture le combat et annonce le vainqueur.
| Champ | Type | Description |
|---|---|---|
| `messageType` | `String` | `"COMBAT_END"` |
| `winnerId` | `String` | Identifiant du joueur gagnant |
| `loserId` | `String` | Identifiant du joueur perdant |

---

### 4. Erreurs

#### `ERROR`
**Classe :** `ErrorMessage`  
**Émetteur :** Serveur  
**Description :** Indique qu'une erreur s'est produite côté serveur.

---

## Les Data Transfer Objects (DTO)

Afin d'éviter les boucles de récursion infinie lors de la sérialisation avec **Gson** (par exemple : Team -> Bugemon -> Team), le protocole utilise strictement des DTOs qui remplacent les objets complexes par des identifiants (`String`).

*   **`BugemonDTO` :** Utilisé pour transmettre la composition des équipes (`SEND_CHALLENGE`, etc.). Reconstruit via `TeamMapper`.
*   **`CombatActionDTO` :** Contenu dans `CombatActionMessage`. Remplace l'objet `CombatAction`. Contient `actionType` (`ATTACK`, `SWITCH`, `USE_ITEM`), `sourceId`, `targetId` et `specificActionId`. Reconstruit via `CombatActionRetriever`.
*   **`CombatStepDTO` :** Contenu dans `TurnResultMessage`. Remplace l'objet `CombatStep` pour indiquer aux clients ce qu'il s'est passé sans transférer la mémoire du serveur.

---

## Flux typiques

### Création et rejoindre un lobby
```text
Client A  -->  HOST_REQUEST(playerID)         -->  Serveur
Serveur   -->  SYNC_LOBBY([A])                -->  Client A

Client B  -->  JOIN_REQUEST(playerID, hostID) -->  Serveur
Serveur   -->  SYNC_LOBBY([A, B])             -->  Client A, Client B
```

### La boucle de Combat Multijoueur
```text
Serveur   -->  COMBAT_START(seed=12345)                       --> Client A, Client B

Client A  -->  COMBAT_ACTION(DTO: ATTACK, bug_1, bug_2, atk)  --> Serveur
Client B  -->  COMBAT_ACTION(DTO: SWITCH, bug_3, null, null)  --> Serveur

Serveur (calcule le tour avec la seed partagée)
Serveur   -->  TURN_RESULT([StepDTO, StepDTO...])             --> Client A, Client B
```

### K.O. au milieu du tour
```text
Serveur   -->  FORCED_SWITCH_REQUEST(playerID=B)              --> Client B
Client B  -->  COMBAT_ACTION(DTO: SWITCH, bug_4)              --> Serveur
```

---

## Guide d'utilisation pour l'implémentation réseau

### 1. Envoyer un message de combat (Client)

La sérialisation se fait avec Gson. L'architecture par DTO nécessite d'envelopper votre action.

```java
import com.google.gson.Gson;
import ulb.network.dto.CombatActionDTO;

public class NetworkSender {

    private final Gson gson = new Gson();
    private final PrintWriter socketWriter; 

    // Envoyer une attaque
    public void sendAttack(String attackerID, String targetID, String attackID) {
        CombatActionDTO dto = new CombatActionDTO(
            CombatActionDTO.ActionType.ATTACK, attackerID, targetID, attackID
        );
        NetworkMessage msg = new CombatActionMessage(dto);
        socketWriter.println(gson.toJson(msg));
    }
}
```

### 2. Recevoir et dispatcher un message

À la réception d'un JSON brut, on utilise `MessageParser` pour obtenir le bon type, puis on dispatche selon `getType()`.

```java
public class NetworkReceiver {

    private final MessageParser parser = new MessageParser();

    public void onMessageReceived(String rawJson) {
        NetworkMessage message = parser.parse(rawJson);

        if (message == null) return;

        switch (message.getType()) {
            // ... (Gestion de la phase Lobby et Défi) ...
            
            case COMBAT_START -> {
                CombatStartMessage msg = (CombatStartMessage) message;
                handleCombatStart(msg.getRandomSeed());
            }

            case COMBAT_ACTION -> {
                CombatActionMessage msg = (CombatActionMessage) message;
                handleCombatAction(msg);
            }

            case TURN_RESULT -> {
                TurnResultMessage msg = (TurnResultMessage) message;
                handleTurnResult(msg.getCombatSteps());
            }

            case FORCED_SWITCH_REQUEST -> {
                ForcedSwitchRequestMessage msg = (ForcedSwitchRequestMessage) message;
                handleForcedSwitch(msg.getPlayerId());
            }

            case COMBAT_END -> {
                CombatEndMessage msg = (CombatEndMessage) message;
                handleCombatEnd(msg.getWinnerId(), msg.getLoserId());
            }
        }
    }
}
```

### 3. Reconstruire une action de combat (Serveur/Hôte)

Après réception d'un `COMBAT_ACTION`, le serveur utilise `CombatActionRetriever` pour obtenir une `CombatAction` prête à être exécutée.

```java
// Instanciation unique (Service)
CombatActionRetriever retriever = new CombatActionRetriever(logger, effectProcessor, passiveSkillService, attackRepository, itemRepository);

private void handleCombatAction(CombatActionMessage msg) {
    try {
        CombatAction action = retriever.retrieveCombatActionFromMessage(
            msg, myTeam, opponentTeam, false // false si message de l'adversaire
        );
        combatEngine.execute(action); // Le moteur stocke l'action jusqu'à avoir celle de l'adversaire
    } catch (IllegalArgumentException e) {
        System.err.println("Action réseau invalide (triche ou désynchro) : " + e.getMessage());
    }
}