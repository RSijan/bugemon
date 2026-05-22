
---

# Documentation du Protocole Réseau

## Vue d'ensemble
La communication réseau utilise des messages JSON sérialisés héritant de `NetworkMessage`. Chaque message est identifié par un champ `messageType` et désérialisé via `MessageParser` à l'aide de Gson.

## Architecture
```text
NetworkMessage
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
            CombatStartMessage          
            CombatActionMessage         
            TurnResultMessage           
            ForcedSwitchRequestMessage  
            CombatEndMessage           
            ErrorMessage
```

## Dictionnaire des Messages

### 1. Phase de Lobby
*   **`HOST_REQUEST`** (Client) : Demande la création d'un lobby dont l'émetteur se
*   **`JOIN_REQUEST`** (Client) : Demande à rejoindre un lobby existant.
*   **`LEAVE_REQUEST`** (Client) : Notifie que le joueur quitte le lobby.
*   **`SYNC_LOBBY`** (Serveur) : Broadcast contenant la liste actualisée des joueurs.

### 2. Phase de Défi
*   **`SEND_CHALLENGE`** (Client) : Lance un défi contenant l'équipe du challenger sous forme de DTOs.
*   **`ACCEPT_CHALLENGE`** (Client) : Accepte le défi et transmet l'équipe du joueur.
*   **`DECLINE_CHALLENGE`** (Client) : Refuse un défi reçu.
*   **`SEND_CUSTOMS_BUGEMONS`** (Client) : Partage les Bugemons personnalisés avant le combat.

### 3. Phase de Combat (Server-Authoritative)
*   **`COMBAT_START`** (Serveur) : Démarre le combat et fournit une `randomSeed` (`long`) pour synchroniser l'aléatoire.
*   **`COMBAT_ACTION`** (Client) : Communique l'action du joueur via un `CombatActionDTO` encapsulé.
*   **`TURN_RESULT`** (Serveur) : Renvoie la résolution du tour via une liste de `CombatStepDTO` à animer par les clients.
*   **`FORCED_SWITCH_REQUEST`** (Serveur) : Demande à un joueur (`playerId`) de remplacer son Bugemon K.O..
*   **`COMBAT_END`** (Serveur) : Clôture le combat et annonce les `winnerId` et `loserId`.

### 4. Erreurs
*   **`ERROR`** (Serveur) : Indique une erreur système ou une action invalide.

---

## Data Transfer Objects (DTO)
Pour éviter les boucles de récursion infinie avec Gson, les objets complexes sont remplacés par des DTOs utilisant des identifiants simples (`String`).
*   **`BugemonDTO`** : Transmet la composition des équipes (reconstruit via `TeamMapper`).
*   **`CombatActionDTO`** : Remplace l'objet `CombatAction` avec les champs `actionType`, `sourceId`, `targetId` et `specificActionId` (reconstruit via `CombatActionRetriever`).
*   **`CombatStepDTO`** : Transmet les événements du tour aux clients sans transférer la mémoire complète du serveur.

---

## Flux de Communication Typiques

**Gestion du Lobby**
```text
Client A  -->  HOST_REQUEST(playerID)         -->  Serveur
Serveur   -->  SYNC_LOBBY([A])                -->  Client A
Client B  -->  JOIN_REQUEST(playerID, hostID) -->  Serveur
Serveur   -->  SYNC_LOBBY([A, B])             -->  Client A, Client B
```

**Boucle de Combat Multijoueur**
```text
Serveur   -->  COMBAT_START(seed=12345)                       --> Client A, Client B
Client A  -->  COMBAT_ACTION(DTO: ATTACK, bug_1, bug_2, atk)  --> Serveur
Client B  -->  COMBAT_ACTION(DTO: SWITCH, bug_3, null, null)  --> Serveur
Serveur   -->  TURN_RESULT([StepDTO, StepDTO...])             --> Client A, Client B
```

**K.O. en cours de tour**
```text
Serveur   -->  FORCED_SWITCH_REQUEST(playerID=B)              --> Client B
Client B  -->  COMBAT_ACTION(DTO: SWITCH, bug_4)              --> Serveur
```

---

## Guide d'Implémentation

**1. Envoyer un message (Client)**
```java
import com.google.gson.Gson;
import ulb.network.dto.CombatActionDTO;

public void sendAttack(String attackerID, String targetID, String attackID) {
    CombatActionDTO dto = new CombatActionDTO(CombatActionDTO.ActionType.ATTACK, attackerID, targetID, attackID);
    NetworkMessage msg = new CombatActionMessage(dto);
    socketWriter.println(new Gson().toJson(msg));
}
```

**2. Recevoir et dispatcher (Client/Serveur)**
```java
public void onMessageReceived(String rawJson) {
    NetworkMessage message = parser.parse(rawJson);
    if (message == null) return;

    switch (message.getType()) {
        case COMBAT_START -> handleCombatStart(((CombatStartMessage) message).getRandomSeed());
        case COMBAT_ACTION -> handleCombatAction((CombatActionMessage) message);
        case TURN_RESULT -> handleTurnResult(((TurnResultMessage) message).getCombatSteps());
        // ... gestion des autres cas ...
    }
}
```

**3. Exécuter une action réseau (Serveur)**
```java
CombatActionRetriever retriever = new CombatActionRetriever(logger, effectProcessor, passiveSkillService, attackRepository, itemRepository);

private void handleCombatAction(CombatActionMessage msg) {
    try {
        CombatAction action = retriever.retrieveCombatActionFromMessage(msg, myTeam, opponentTeam, false);
        combatEngine.execute(action);
    } catch (IllegalArgumentException e) {
        System.err.println("Action réseau invalide : " + e.getMessage());
    }
}
```