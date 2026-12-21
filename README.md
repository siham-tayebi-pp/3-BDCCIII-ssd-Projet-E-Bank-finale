<div align="center">

# 🏦 E-Bank — Parcours sécurisé de demande de crédit

### Projet de groupe · Angular · Spring Boot · Kafka · Keycloak · Telegram (MCP)

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=springboot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-21-DD0031?logo=angular&logoColor=white)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-events-231F20?logo=apachekafka&logoColor=white)
![Keycloak](https://img.shields.io/badge/Keycloak-OIDC-4D4D4D?logo=keycloak&logoColor=white)
![Telegram](https://img.shields.io/badge/Telegram-MCP%20bot-26A5E4?logo=telegram&logoColor=white)

</div>

> [!IMPORTANT]
> **Travail complémentaire en groupe, encadré par le Pr. Mohamed YOUSSFI.**
> **Groupe :** B · BDCC3 &nbsp;|&nbsp; **Membre :** SIHAM TAYEBI

---

## 🎯 En bref

| 🧩 Socle commun | 📡 Kafka | 🔐 Sécurité | 🤖 Canaux | 📸 Preuves |
|:---:|:---:|:---:|:---:|:---:|
| **3 microservices** créés et reliés via la gateway | **2 topics**, clé = référence | **OIDC** Keycloak, rôles CLIENT / ADVISOR / BOT | **Angular** et **Telegram via MCP** | **63 captures**, **13 tests HTTP** |

> [!TIP]
> Le dépôt de crédit fonctionne de bout en bout : un client dépose une demande, reçoit une **référence**, le conseiller la **traite avec un motif**, le **tableau de bord** se met à jour et le client est **notifié**.

---

## 🗺️ Sommaire

1. [✅ Socle commun](#-1-socle-commun)
2. [🏗️ Architecture](#️-2-architecture)
3. [🔄 Parcours de dépôt](#-3-parcours-de-dépôt)
4. [📸 Démonstration pas à pas](#-4-démonstration-pas-à-pas)
5. [📨 Événements Kafka](#-5-événements-kafka)
6. [🔐 Sécurité et droits](#-6-sécurité-et-droits)
7. [🧩 Extension](#-7-extension--suivi-telegram)
8. [🧪 Scénarios validés](#-8-scénarios-validés)
9. [🚀 Lancement](#-9-lancement)
10. [👤 Comptes de démonstration](#-10-comptes-de-démonstration)
11. [🛠️ Améliorations prévues](#️-11-améliorations-prévues)

---

## ✅ 1. Socle commun

| Exigence du sujet | Réalisation | Preuves |
|---|---|---|
| Microservice Spring Boot de crédit, base propre, API via la gateway | ✅ `credit-service` (port 8058), routes par Eureka sur la gateway (9999) | 1, 3, 13 |
| Référence et statut **En attente** à l'enregistrement | ✅ Référence `CR-XXXXXXXX`, statut `PENDING` | 22, 23 |
| Le conseiller **accepte ou refuse avec un motif** | ✅ Motif obligatoire, décision conservée | 30, 31, 32, 34, 42 |
| Dépôt **depuis Angular** (montant, durée, confirmation, référence) | ✅ Récapitulatif puis confirmation | 39, 40, 41, 22 |
| Dépôt **depuis Telegram via MCP** | ✅ Liaison, récapitulatif, confirmation explicite, outil MCP | 24, 25 |
| Liaison Telegram depuis une **session Angular authentifiée** | ✅ Code à 6 chiffres, valable 10 minutes, à usage unique | 24 |
| Tableau de bord : en attente, acceptées, refusées, délai moyen, filtre de période | ✅ | 36, 37 |
| Événements Kafka à la création et à la décision, clé = référence | ✅ | kafka-01, kafka-02 |
| Notifications consommées, consultables dans Angular, sans doublon | ✅ Déduplication par `eventId` | 35, 43 |
| Connexion Keycloak OIDC, API protégées, droits côté serveur | ✅ | 16, 19, 26, http-01 à 13 |

> [!NOTE]
> Les demandes déposées depuis Telegram sont enregistrées avec le canal `TELEGRAM` : elles apparaissent dans la liste du chatbot conseiller (capture 29). Les captures de traitement détaillées montrent surtout les demandes du canal Angular (voir section 8).

---

## 🏗️ 2. Architecture

### 2.1 Architecture cible fournie

<div align="center">
<img src="rapports-images/Architecture%20cible%20d%E2%80%99une%20E-Bank%20connect%C3%A9e.png" width="92%"/>
</div>

### 2.2 Architecture réalisée

<div align="center">
<img src="rapports-images/archi2.png" width="92%"/>
</div>

| Service | Port | Rôle |
|---|---|---|
| 🧭 discovery-service (Eureka) | 8761 | Registre des services |
| 🚪 gateway-service | 9999 | Point d'entrée unique |
| 👥 customer-service | 8056 | Clients (existant) |
| 🏦 ebank-service | 8057 | Comptes bancaires (existant) |
| 💳 **credit-service** | 8058 | Demandes, décisions, statistiques, lien Telegram, serveur MCP |
| 🔔 **notification-service** | 8059 | Consomme les décisions, crée les notifications |
| 🧾 audit-service | 8060 | Consommateur Kafka indépendant |
| 🤖 **ebank-bot** | 8088 | Bot Telegram, client MCP vers credit-service |
| 🔑 Keycloak | 8180 | OpenID Connect, realm `enset-bdcc-realme` |
| 📨 Kafka | 9092 | Topics `credit.request.created` et `credit.request.decided` |
| 🖥️ Angular | 4200 | Interface client et conseiller |

---

## 🔄 3. Parcours de dépôt

Les deux parcours partagent le même microservice, la même validation et les mêmes événements Kafka.

![archi5.png](rapports-images/archi5.png)
> [!TIP]
> **Sans « oui » explicite**, le bot n'appelle jamais l'outil MCP. Une conversation interrompue ne crée donc aucune demande.

---

## 📸 4. Démonstration pas à pas

Les captures gardent leur nom d'origine dans `rapports-images/`.

### 4.1 🏗️ Infrastructure et passerelle

<table>
<tr><td align="center" width="50%"><img src="rapports-images/1.png" width="100%"/><br/><sub><b>1</b> · Eureka : services enregistrés</sub></td><td align="center" width="50%"><img src="rapports-images/2.png" width="100%"/><br/><sub><b>2</b> · Docker : broker Kafka actif</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/3.png" width="100%"/><br/><sub><b>3</b> · Comptes via la gateway</sub></td><td align="center" width="50%"><img src="rapports-images/4.png" width="100%"/><br/><sub><b>4</b> · Clients via la gateway</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/5.png" width="100%"/><br/><sub><b>5</b> · Bot appelé directement (8088)</sub></td><td align="center" width="50%"><img src="rapports-images/6.png" width="100%"/><br/><sub><b>6</b> · Bot appelé via la gateway (9999)</sub></td></tr>
</table>

### 4.2 🔑 Keycloak

<table>
<tr><td align="center" width="50%"><img src="rapports-images/7.png" width="100%"/><br/><sub><b>7</b> · Démarrage de Keycloak 26.8.2 (port 8180)</sub></td><td align="center" width="50%"><img src="rapports-images/8.png" width="100%"/><br/><sub><b>8</b> · Console d'administration</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/9.png" width="100%"/><br/><sub><b>9</b> · Realms, dont `enset-bdcc-realme`</sub></td><td align="center" width="50%"><img src="rapports-images/10.png" width="100%"/><br/><sub><b>10</b> · Rôles du realm</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/11.png" width="100%"/><br/><sub><b>11</b> · Client `ebank-bot` : rôle **BOT** attribué</sub></td><td align="center" width="50%"><img src="rapports-images/12.png" width="100%"/><br/><sub><b>12</b> · Utilisateurs de démonstration</sub></td></tr>
</table>

### 4.3 🧱 Création des microservices

<table>
<tr><td align="center" width="50%"><img src="rapports-images/13.png" width="100%"/><br/><sub><b>13</b> · `credit-service` (Spring Boot, Java 21)</sub></td><td align="center" width="50%"><img src="rapports-images/14.png" width="100%"/><br/><sub><b>14</b> · `notification-service`</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/15.png" width="100%"/><br/><sub><b>15</b> · `audit-service`</sub></td><td width="50%"></td></tr>
</table>

### 4.4 🖥️ Parcours client Angular

<table>
<tr><td align="center" width="50%"><img src="rapports-images/18.png" width="100%"/><br/><sub><b>18</b> · Navbar avant connexion</sub></td><td align="center" width="50%"><img src="rapports-images/19.png" width="100%"/><br/><sub><b>19</b> · Connexion de `client1` (OIDC)</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/20.png" width="100%"/><br/><sub><b>20</b> · Comptes de `client1`</sub></td><td align="center" width="50%"><img src="rapports-images/21.png" width="100%"/><br/><sub><b>21</b> · Chatbot : liste des comptes</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/22.png" width="100%"/><br/><sub><b>22</b> · Dépôt Angular · référence **CR-2F293D3C**</sub></td><td align="center" width="50%"><img src="rapports-images/23.png" width="100%"/><br/><sub><b>23</b> · Mes demandes : statut **PENDING**</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/39.png" width="100%"/><br/><sub><b>39</b> · Formulaire « Nouvelle demande »</sub></td><td align="center" width="50%"><img src="rapports-images/40.png" width="100%"/><br/><sub><b>40</b> · Récapitulatif avant confirmation</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/41.png" width="100%"/><br/><sub><b>41</b> · Demande enregistrée · **CR-7C021D6C**</sub></td><td width="50%"></td></tr>
</table>

### 4.5 📱 Dépôt depuis Telegram via MCP

<table>
<tr><td align="center" width="50%"><img src="rapports-images/24.png" width="100%"/><br/><sub><b>24</b> · Code de liaison généré depuis Angular</sub></td><td align="center" width="50%"><img src="rapports-images/25.png" width="100%"/><br/><sub><b>25</b> · Liaison, saisie, récapitulatif et demande de confirmation</sub></td></tr>
</table>

### 4.6 🧑‍💼 Traitement par le conseiller

<table>
<tr><td align="center" width="50%"><img src="rapports-images/26.png" width="100%"/><br/><sub><b>26</b> · Connexion de `advisor1`</sub></td><td align="center" width="50%"><img src="rapports-images/27.png" width="100%"/><br/><sub><b>27</b> · Navbar conseiller</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/28.png" width="100%"/><br/><sub><b>28</b> · Comptes vus par le conseiller</sub></td><td align="center" width="50%"><img src="rapports-images/29.png" width="100%"/><br/><sub><b>29</b> · Liste des demandes via le chatbot conseiller : origines ANGULAR et **TELEGRAM** (statuts TIMEOUT d'une version antérieure)</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/30.png" width="100%"/><br/><sub><b>30</b> · Demandes en attente, boutons Accepter et Refuser</sub></td><td align="center" width="50%"><img src="rapports-images/31.png" width="100%"/><br/><sub><b>31</b> · Motif « Dossier complet » saisi</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/32.png" width="100%"/><br/><sub><b>32</b> · Après acceptation · statut **ACCEPTED**</sub></td><td align="center" width="50%"><img src="rapports-images/34.png" width="100%"/><br/><sub><b>34</b> · Demande refusée · motif « Revenus insuffisants »</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/37.png" width="100%"/><br/><sub><b>37</b> · Liste des demandes (interface stylée)</sub></td><td align="center" width="50%"><img src="rapports-images/42.png" width="100%"/><br/><sub><b>42</b> · Décision avec le motif « Profil conforme »</sub></td></tr>
</table>

### 4.7 📊 Tableau de bord et suivi client

<table>
<tr><td align="center" width="50%"><img src="rapports-images/36.png" width="100%"/><br/><sub><b>36</b> · Tableau de bord : 6 demandes, 5 acceptées, 1 refusée, délai moyen 4 min</sub></td><td align="center" width="50%"><img src="rapports-images/33.png" width="100%"/><br/><sub><b>33</b> · Mes demandes : statuts **ACCEPTED** et motifs</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/38.png" width="100%"/><br/><sub><b>38</b> · Mes demandes (interface stylée)</sub></td><td align="center" width="50%"><img src="rapports-images/35.png" width="100%"/><br/><sub><b>35</b> · Notifications : décisions acceptées et refusée</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/43.png" width="100%"/><br/><sub><b>43</b> · Notifications (interface stylée)</sub></td><td align="center" width="50%"><img src="rapports-images/47.png" width="100%"/><br/><sub><b>47</b> · Mes comptes : solde total et 15 comptes</sub></td></tr>
</table>

### 4.8 🤖 Chatbot

<table>
<tr><td align="center" width="50%"><img src="rapports-images/44.png" width="100%"/><br/><sub><b>44</b> · Liste des comptes en tableau</sub></td><td align="center" width="50%"><img src="rapports-images/45.png" width="100%"/><br/><sub><b>45</b> · Écran d'accueil</sub></td></tr>
<tr><td align="center" width="50%"><img src="rapports-images/46.png" width="100%"/><br/><sub><b>46</b> · Question sur le solde des comptes</sub></td><td width="50%"></td></tr>
</table>

---

## 📨 5. Événements Kafka

<table>
<tr><td align="center" width="50%"><img src="rapports-images/kafka-test/1.png" width="100%"/><br/><sub><b>kafka-01</b> · Topic `credit.request.created` : `CREDIT_REQUEST_CREATED`, clé = référence, statut PENDING</sub></td><td align="center" width="50%"><img src="rapports-images/kafka-test/2.png" width="100%"/><br/><sub><b>kafka-02</b> · Topic `credit.request.decided` : `CREDIT_REQUEST_DECIDED`, ACCEPTED, motif « Revenus suffisants »</sub></td></tr>
</table>

> [!NOTE]
> Chaque événement porte un `eventId` UUID. Le notification-service crée une seule notification par `eventId` (contrôle applicatif et contrainte unique en base).

---

## 🔐 6. Sécurité et droits

### 6.1 Obtention des jetons

<table>
<tr><td align="center" width="50%"><img src="rapports-images/16.png" width="100%"/><br/><sub><b>16</b> · Jeton de `client1` obtenu par le client HTTP (OIDC)</sub></td><td align="center" width="50%"><img src="rapports-images/17.png" width="100%"/><br/><sub><b>17</b> · Extraction automatique du `access_token` pour les requêtes suivantes</sub></td></tr>
</table>

### 6.2 Tests HTTP sur les règles d'accès

| Test | Scénario | Résultat |
|:---:|---|:---:|
| <img src="rapports-images/http-client-test/1.png" width="220"/> | Jeton `client1` | 🟢 Jeton obtenu |
| <img src="rapports-images/http-client-test/2.png" width="220"/> | Jeton `client2` (second client) | 🟢 Jeton obtenu |
| <img src="rapports-images/http-client-test/3.png" width="220"/> | Jeton `advisor1` | 🟢 Jeton obtenu |
| <img src="rapports-images/http-client-test/4.png" width="220"/> | **S1** · Accès sans jeton | 🔴 **401** |
| <img src="rapports-images/http-client-test/5.png" width="220"/> | **S2** · `client1` dépose une demande | 🟢 **200** |
| <img src="rapports-images/http-client-test/6.png" width="220"/> | **S3** · `client1` liste ses demandes | 🟢 **200** |
| <img src="rapports-images/http-client-test/7.png" width="220"/> | **S4** · `client2` lit la demande de `client1` | 🔴 **403** |
| <img src="rapports-images/http-client-test/8.png" width="220"/> | **S5** · `client1` demande le tableau de bord | 🔴 **403** |
| <img src="rapports-images/http-client-test/9.png" width="220"/> | **S6** · `client1` tente de décider | 🔴 **403** |
| <img src="rapports-images/http-client-test/10.png" width="220"/> | **S7** · Décision sans motif | 🟠 **400** |
| <img src="rapports-images/http-client-test/11.png" width="220"/> | **S8** · Acceptation par le conseiller | 🟢 **200** · ACCEPTED |
| <img src="rapports-images/http-client-test/12.png" width="220"/> | **S9** · Nouvelle décision sur une demande traitée | 🟠 **409** |
| <img src="rapports-images/http-client-test/13.png" width="220"/> | **S10** · Statistiques du conseiller | 🟢 **200** |

> [!IMPORTANT]
> Ces tests confirment les règles du sujet : le client ne voit que ses demandes, ne décide pas, n'accède pas au tableau de bord ; le conseiller décide avec un motif, une seule fois.

---

## 🧩 7. Extension : suivi Telegram

**Retenue :** le client consulte ses demandes depuis le bot avec la commande `/mes_demandes`.

- 🔎 Le bot appelle l'outil MCP `getMyCreditRequests` avec l'identifiant vérifié du client.
- 🔒 L'identifiant vient de la table de liaison, jamais du texte saisi : chaque client ne voit que ses propres demandes.
- 📋 La réponse liste la référence, le montant, la durée et le statut de chaque demande.

> [!WARNING]
> Capture de démonstration de `/mes_demandes` à ajouter (scénario 21 de la section 8).

> [!NOTE]
> Le journal d'audit est également implémenté côté backend (consommateur Kafka indépendant, `GET /audit/{reference}` réservé au conseiller). Il n'est pas revendiqué comme extension.

---

## 🧪 8. Scénarios validés

| # | Scénario | Résultat attendu | Statut | Preuve |
|:---:|---|---|:---:|---|
| 1 | Accès sans jeton | 401 | ✅ | http-04 |
| 2 | Dépôt d'une demande (client) | 200, référence | ✅ | http-05, 22 |
| 3 | Liste de ses propres demandes | 200 | ✅ | http-06, 23 |
| 4 | Lecture de la demande d'un autre client | 403 | ✅ | http-07 |
| 5 | Tableau de bord réservé au conseiller | 403 pour le client | ✅ | http-08 |
| 6 | Décision réservée au conseiller | 403 pour le client | ✅ | http-09 |
| 7 | Décision avec motif obligatoire | 400 sans motif | ✅ | http-10 |
| 8 | Acceptation avec motif | 200, ACCEPTED | ✅ | http-11, 32, 42 |
| 9 | Décision conservée | 409 | ✅ | http-12 |
| 10 | Statistiques du conseiller | 200 | ✅ | http-13, 36 |
| 11 | Événement `created` publié | Consommé | ✅ | kafka-01 |
| 12 | Événement `decided` publié | Consommé | ✅ | kafka-02 |
| 13 | Liaison Telegram depuis Angular | Code 6 chiffres | ✅ | 24 |
| 14 | Récapitulatif avant confirmation | Confirmation demandée | ✅ | 25 |
| 15 | Notification client après décision | Notification avec motif | ✅ | 35, 43 |
| 16 | Demande Telegram traitée, statut visible côté client | Statut mis à jour | ⏳ | capture à ajouter |
| 17 | Conversation Telegram interrompue avant « oui » | Aucune demande créée | ⏳ | capture à ajouter |
| 18 | Arrêt du notification-service, décision, redémarrage | Notification reçue | ⏳ | capture à ajouter |
| 19 | Rejeu du même événement | Aucun doublon | ⏳ | capture à ajouter |
| 20 | Kafka arrêté pendant un dépôt | 503, rien en base | ⏳ | capture à ajouter |
| 21 | Commande `/mes_demandes` (extension) | Liste des demandes | ⏳ | capture à ajouter |

> [!WARNING]
> Les lignes **⏳** sont implémentées dans le code, mais leur capture de démonstration n'est pas encore dans le dossier. Elles correspondent aux démonstrations demandées par le sujet : dépôt Telegram traité jusqu'au client, interruption avant confirmation, arrêt et redémarrage du consommateur, rejeu d'événement, résilience de Kafka, et commande `/mes_demandes`.

---

## 🚀 9. Lancement

**Prérequis :** Java 21, Maven (wrapper inclus), Node.js et npm, Angular CLI, Docker, Keycloak 26.x, un bot Telegram (BotFather).

1. **Kafka** : à la racine du projet, `docker compose up -d`. Broker sur `localhost:9092`.
2. **Keycloak** : démarrer sur le port 8180, puis configurer le realm (section 10).
3. **Backend** (dans cet ordre) : `discovery-service` → `gateway-service` → `customer-service` → `ebank-service` → `credit-service` → `Notification-service` → `audit-service` → `ebank-bot`.
   Chacun avec `./mvnw clean spring-boot:run` (Windows : `mvnw.cmd`).
4. **Angular** : `cd angular-front && npm install && ng serve`, puis `http://localhost:4200`.

| Paramètre Kafka | Valeur |
|---|---|
| Bootstrap | `localhost:9092` |
| Topics | `credit.request.created`, `credit.request.decided` (clé = référence) |
| Groupes | `notification-service`, `audit-service` (`auto-offset-reset=earliest`) |

> [!NOTE]
> Si Kafka est arrêté pendant un dépôt, le service répond **503** avec le message « Service de messagerie indisponible » et la demande n'est pas enregistrée (transaction annulée).

---

## 👤 10. Comptes de démonstration

| Utilisateur | Rôle | Usage |
|---|---|---|
| `client1` | CLIENT | Dépôts Angular et Telegram, suivi, notifications |
| `client2` | CLIENT | Test d'isolation des données |
| `advisor1` | ADVISOR | Traitement des demandes, tableau de bord |
| `ebank-bot` | BOT | Appels MCP du bot (service account) |

Realm : `enset-bdcc-realme` · Client Angular : `ecom-client-ang` · Client bot : `ebank-bot`.
Les mots de passe sont définis dans Keycloak et ne figurent pas dans ce document.

---

## 🛠️ 11. Améliorations prévues

| # | Amélioration | Intérêt |
|---|---|---|
| 1 | Externaliser le token Telegram et le secret Keycloak en variables d'environnement | Sécurité des secrets |
| 2 | Exporter le realm Keycloak dans le dépôt | Lancement reproductible |
| 3 | Base persistante pour credit-service (H2 fichier) | Demandes conservées au redémarrage |
| 4 | Publier `created` après le commit (`@TransactionalEventListener`) | Conformité stricte à la règle « après enregistrement » |
| 5 | Retirer l'outil MCP sur `decide` | La décision reste réservée au conseiller |
| 6 | Supprimer la règle `/credits/**` inutilisée | Surface d'attaque réduite |
| 7 | Interface conseiller pour l'audit | Historique consultable par référence |

---

<div align="center">

**Merci au Pr. Mohamed YOUSSFI pour l'encadrement de ce projet.** 🎓

![Thanks](https://img.shields.io/badge/Encadr%C3%A9%20par-Pr.%20Mohamed%20YOUSSFI-4f46e5?style=for-the-badge)

</div>