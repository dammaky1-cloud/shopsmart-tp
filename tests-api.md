# ShopSmart — Vérifications de l’API REST

Lancez le backend et ouvrez **Git Bash** à la racine du projet. Les commandes supposent une base de démonstration initialisée. `-i` affiche le statut HTTP et les en-têtes. Pour chaque variable d’identifiant, reportez la valeur du champ `id` renvoyé par la création. Les identifiants ci-dessous sont ceux d’une base neuve.

```bash
BASE=http://localhost:8080/api
JSON='Content-Type: application/json'
```

## Clients

```bash
curl -i "$BASE/clients"
curl -i "$BASE/clients/1"

curl -i -X POST "$BASE/clients" -H "$JSON" \
  -d '{"nom":"Khelifi","prenom":"Rania","email":"rania.khelifi@example.com","telephone":"26111222"}'
CLIENT_ID=7

curl -i -X PUT "$BASE/clients/$CLIENT_ID" -H "$JSON" \
  -d '{"nom":"Khelifi","prenom":"Rania","email":"rania.k@example.com","telephone":"26111222"}'
curl -i -X DELETE "$BASE/clients/$CLIENT_ID"
```

Attendu dans l’ordre, `200`, `200`, `201` avec `Location`, `200`, `204`.

## Produits

```bash
curl -i "$BASE/produits"
curl -i "$BASE/produits?categorie=sport"
curl -i "$BASE/produits/3"

curl -i -X POST "$BASE/produits" -H "$JSON" \
  -d '{"reference":"SPO-003","nom":"Corde à sauter","description":"Câble acier","prix":12.50,"stock":20,"categorie":"Sport"}'
PRODUIT_ID=9

curl -i -X PUT "$BASE/produits/$PRODUIT_ID" -H "$JSON" \
  -d '{"reference":"SPO-003","nom":"Corde à sauter","description":"Câble acier","prix":14.50,"stock":20,"categorie":"Sport"}'
curl -i -X DELETE "$BASE/produits/$PRODUIT_ID"
```

Le filtre renvoie « Ballon de football » et « Tapis de yoga » sur la base initiale. Les statuts attendus sont `200`, `200`, `200`, `201`, `200`, `204`.

## Commandes et stock

```bash
curl -i "$BASE/commandes"
curl -i "$BASE/produits/3"

curl -i -X POST "$BASE/commandes" -H "$JSON" \
  -d '{"clientId":1,"lignes":[{"produitId":3,"quantite":2}]}'
COMMANDE_ID=3

curl -i "$BASE/commandes/$COMMANDE_ID"
curl -i "$BASE/produits/3"

curl -i -X PATCH "$BASE/commandes/$COMMANDE_ID/statut" -H "$JSON" -d '{"statut":"VALIDEE"}'
curl -i -X PATCH "$BASE/commandes/$COMMANDE_ID/statut" -H "$JSON" -d '{"statut":"ANNULEE"}'
curl -i "$BASE/produits/3"
curl -i -X PATCH "$BASE/commandes/$COMMANDE_ID/statut" -H "$JSON" -d '{"statut":"ANNULEE"}'
```

La commande contient un total de `59.80`. Sur la base initiale, le stock passe de `40` à `38` puis revient à `40` lors de l’annulation. La deuxième annulation donne `409` et le stock reste à `40`. Pour vérifier la copie du prix, modifiez le prix du produit après création et relisez la commande. Son prix unitaire reste `29.90`.

## Réponses d’erreur et annulation de la transaction

```bash
# 400 et détail des champs
curl -i -X POST "$BASE/clients" -H "$JSON" -d '{"nom":"","prenom":"X","email":"x"}'

# 400 pour un statut inconnu
curl -i -X PATCH "$BASE/commandes/$COMMANDE_ID/statut" -H "$JSON" -d '{"statut":"INVALIDE"}'

# 404
curl -i "$BASE/clients/999"

# 409 pour doublon et suppressions impossibles
curl -i -X POST "$BASE/clients" -H "$JSON" \
  -d '{"nom":"Test","prenom":"X","email":"amine.bensalah@mail.com"}'
curl -i -X DELETE "$BASE/clients/1"
curl -i -X DELETE "$BASE/produits/1"

# 422 sur la seconde ligne
curl -i "$BASE/produits/3"
curl -i -X POST "$BASE/commandes" -H "$JSON" \
  -d '{"clientId":1,"lignes":[{"produitId":3,"quantite":1},{"produitId":4,"quantite":5000}]}'
curl -i "$BASE/produits/3"
```

Après le `422`, le stock du produit 3 reste à la valeur lue avant l’appel et aucune commande supplémentaire n’apparaît dans `GET /api/commandes`.

## Swagger et CORS

```bash
curl -i http://localhost:8080/v3/api-docs
curl -i -X OPTIONS "$BASE/commandes/$COMMANDE_ID/statut" \
  -H 'Origin: http://localhost:5173' \
  -H 'Access-Control-Request-Method: PATCH' \
  -H 'Access-Control-Request-Headers: Content-Type'
```

Le JSON OpenAPI contient les routes ShopSmart. La requête CORS renvoie `Access-Control-Allow-Origin: http://localhost:5173`.
