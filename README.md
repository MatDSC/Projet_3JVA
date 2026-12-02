# Prêt'Matos : Installation de l'application 

## Prérequis

- Docker Engine ou Desktop, 
- Java 21 ou ultérieur
- Maven Wrapper.

## Installation et lancement

```powershell
docker compose up -d --wait

.\mvnw.cmd clean package

$env:ORACLE_USER="PRETMATOS"
$env:ORACLE_PASSWORD="PretMatos"
java -jar target/pretmatos-0.0.1-SNAPSHOT.jar --spring.profiles.active=oracle
```

Pour modifier la durée maximale, ajouter `--pretmatos.emprunts.duree-max-jours=5` à la commande Java.