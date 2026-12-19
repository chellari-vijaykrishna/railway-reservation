# External Tomcat + Jenkins deployment guide

## 1. Build locally

Requirements:
- JDK 21
- Maven 3.9+
- External Apache Tomcat 10.1.x (Servlet 6.0 / Jakarta namespace)

From the project root:

```bash
mvn clean package
```

Expected artifact:

```text
target/railway-reservation.war
```

## 2. Deploy manually first

Copy the WAR to the external Tomcat `webapps` directory:

```bash
cp target/railway-reservation.war /opt/tomcat/webapps/
```

Tomcat should auto-deploy it when Host auto-deployment is enabled. Check Tomcat logs.

Open:

```text
http://localhost:8080/railway-reservation/
```

If Tomcat runs on another machine, replace localhost with that server's hostname/IP.

## 3. Jenkins setup

Install/configure:
- JDK tool named `JDK21`
- Maven tool named `Maven3`
- Pipeline plugin
- SSH Agent plugin

Create a Jenkins credential:
- Kind: SSH Username with private key
- ID: `tomcat-ssh-key`
- Username: deployment account on the Tomcat host
- Private key: matching key installed in that account's `authorized_keys`

Edit the Jenkinsfile:
- `TOMCAT_HOST`: external Tomcat server IP or DNS name
- `TOMCAT_USER`: remote deployment account
- `TOMCAT_WEBAPPS`: actual Tomcat `webapps` directory

The remote deployment account must be able to write to the webapps directory. Set ownership/permissions deliberately with your server administrator; do not make the directory world-writable.

Create a Pipeline job in Jenkins, point it to the Git repository containing this project, select "Pipeline script from SCM", and use `Jenkinsfile` as the script path. Run Build Now.

## 4. Verify

On the Tomcat host:

```bash
ls -l /opt/tomcat/webapps/railway-reservation.war
```

Check Tomcat logs:

```bash
tail -f /opt/tomcat/logs/catalina.out
```

Then open:

```text
http://TOMCAT_HOST:8080/railway-reservation/
```

## Important notes

- This is a demo application, not an official IRCTC integration.
- It has no database. Users, bookings and other in-memory data disappear when the application is restarted or redeployed.
- A Tomcat redeployment may terminate active sessions and clear the in-memory store.
- The Jenkinsfile uses SSH deployment and requires the SSH Agent plugin and configured credentials.
- The Jenkinsfile assumes a Linux Tomcat host and a writable webapps directory.
- The application uses Spring Boot 3.4.5 / Java 21 and should be deployed to Tomcat 10.1.x, not Tomcat 9.
- The default demo user is `demo` / `demo123`. This starter is for local learning only and is not production-secure.
