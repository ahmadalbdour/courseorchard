# Deploying CourseOrchard to AWS (Chapter 11.9)

One EC2 server runs the containers (Caddy, nginx + React, the API); Amazon RDS runs MySQL.

```
browser --HTTPS--> EC2 [ caddy -> web (nginx) -> api ] --3306--> RDS MySQL
```

Prices and the Free Tier change: read https://aws.amazon.com/free before you start,
and do step 1 first, so a mistake costs you an e-mail, not money.

## 1. Protect the account (once)

1. Sign in as the root user, turn on **MFA** for it, then stop using root.
2. IAM Identity Center (or IAM): create an administrator user with MFA; use only that user.
3. Billing → Budgets → create a **monthly budget of 5 USD** with an e-mail alert at 80%.
4. Pick one region close to your users (for example `eu-central-1`) and keep everything in it.

## 2. Two security groups (the firewall)

| Name      | Inbound rule                       | Why                              |
|-----------|------------------------------------|----------------------------------|
| `sp-web`  | 80, 443 from `0.0.0.0/0`           | the website, for everyone        |
|           | 22 from **My IP** only             | SSH, for you only                |
| `sp-db`   | 3306 from the group `sp-web` only  | only the server reaches MySQL    |

## 3. The database: RDS

RDS → Create database → Standard create:

- Engine **MySQL 8.4**, template **Free tier** (or Dev/Test), class `db.t4g.micro`, 20 GB gp3
- DB instance identifier `courseorchard-db`, master username `courseorchard`, a long random password
  (keep it in a password manager)
- **Public access: No**, security group `sp-db`
- Additional configuration → Initial database name `courseorchard`, automated backups 7 days

When it is *Available*, copy the **endpoint**, e.g. `courseorchard-db.abc123.eu-central-1.rds.amazonaws.com`.

## 4. The server: EC2

EC2 → Launch instance:

- Name `courseorchard-web`, image **Ubuntu Server 24.04 LTS**, type `t3.small` (2 GB: enough to build)
- Key pair: create `courseorchard` (download `courseorchard.pem` once; never commit it)
- Security group `sp-web`, storage 20 GB gp3

Then Elastic IPs → Allocate → Associate it with `courseorchard-web` (the address stays the same).
At your domain registrar (or Route 53) add an **A record** `courseorchard.example.com` → that address.

## 5. Install Docker on the server

```
ssh -i courseorchard.pem ubuntu@<elastic-ip>
sudo apt-get update
sudo apt-get install -y docker.io docker-compose-v2 git
sudo usermod -aG docker ubuntu      # then log out and in again
docker compose version
```

## 6. Get the code and the secrets

```
git clone https://github.com/<you>/courseorchard.git     # a private repo needs a deploy key or a token
cd courseorchard
git checkout v3.0
nano .env
```

`.env` on the server (`chmod 600 .env`):

```
COURSEORCHARD_DB_URL=jdbc:mysql://<rds-endpoint>:3306/courseorchard
COURSEORCHARD_DB_PASSWORD=<the RDS master password>
COURSEORCHARD_JWT_SECRET=<output of: openssl rand -base64 48>
SITE_ADDRESS=courseorchard.example.com
```

## 7. Start

```
docker compose -f docker-compose.yml -f deploy/docker-compose.prod.yml up -d --build
docker compose -f docker-compose.yml -f deploy/docker-compose.prod.yml ps
docker compose -f docker-compose.yml -f deploy/docker-compose.prod.yml logs -f api
```

Open `https://courseorchard.example.com`. Caddy gets the certificate on the first request
(ports 80 and 443 must be open and the A record must already point to the server).

## 8. The first administrator

Production has no sample passwords. Register on the site, then make yourself ADMIN once:

```
docker run --rm -it mysql:8.4 mysql -h <rds-endpoint> -u courseorchard -p courseorchard
UPDATE users SET role = 'ADMIN' WHERE email = 'you@example.com';
```

Log out and in again: the new token carries the new role.

## 9. Updates and rollback

```
git fetch --tags
git checkout v3.0.1                  # the new version, after CI is green for it
docker compose -f docker-compose.yml -f deploy/docker-compose.prod.yml up -d --build
# something wrong?  git checkout v3.0  and the same command again
```

Before a version with a new `V*.sql` migration: RDS → Snapshots → take a manual snapshot.

## 10. Stop paying

Terminate the EC2 instance, **release the Elastic IP** (an unused one is billed),
delete the RDS database (take a final snapshot if you want the data), delete the snapshots
you no longer need, and check Billing the next day.
