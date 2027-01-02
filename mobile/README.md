# SportManager – Application Android

## Lancer le backend

Démarrer Docker Desktop puis ouvrir PowerShell à la racine du dépôt.

```powershell
Set-Location .\backend
docker compose -p sport_manager --env-file .env.local up -d database
php -S 127.0.0.1:8000 -t public
```

Laisser le terminal ouvert pendant l’utilisation de l’application.

## Lancer l’application

Ouvrir le dossier `mobile` dans Android Studio, sélectionner un émulateur et cliquer sur **Run**. Autoriser l’accès au réseau local si Android le demande.

L’émulateur accède à l’API via `http://10.0.2.2:8000/api/`. L’adresse est définie dans `RetrofitClient.kt`.

## Première installation du backend

Configurer `backend/.env.local` avec les identifiants PostgreSQL et le port `5433`. Une fois la base démarrée, exécuter ces commandes dans `backend` avant de lancer le serveur PHP.

```powershell
composer install
php bin/console doctrine:migrations:migrate
```
