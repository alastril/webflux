### **Before run:**
1) run docker compose file: 
   - `docker compose -f docker-compose-webflux-local.yml up`
2) run flyway migration if needed,
   all scripts should automatically migrate(for Windows: run better on CMD, on PS can be errors):
         - `mvn clean flyway:migrate -Dflyway.configFiles=/flyway/flyway.conf`

### **Run server side:**
  - With VM option -Dspring.profiles.active=mysql,mongo <br/>

### **Run web client side:**
  - With VM option -Dspring.profiles.active=mysql,mongo

**For testing use requests in "postman" folder**

### **_COMMANDS for working with Docker or jar-file_**
1) clean docker cache
   - `docker buildx prune -f` or - `docker buildx prune -a`

2) get fat jar and run
   - `mvn clean package`
   - `java -p dependency -jar target/WebFlux-1.0-SNAPSHOT.jar --spring.profiles.active=mysql,mongo`
3) Check code quality in sonar(sonar service must be already started on http://localhost:9000/):
      1) Create manually project with brunch you want
      2) generate login token(http://localhost:9000/admin/users , 'Tokens' field) and use in -Dsonar.login(next point): example token - squ_1946c52f7d5b101fc9240063b578364ae3ce5290
      3) Examples : `mvn clean verify sonar:sonar -Pcoverage -Dsonar.projectKey=web_flux -Dsonar.host.url=http://localhost:9000 -Dsonar.login=squ_1946c52f7d5b101fc9240063b578364ae3ce5290`
                     'mvn clean verify sonar:sonar -Pcoverage -Dsonar.projectKey=web_flux_2rdbc -Dsonar.host.url=http://localhost:9000 -Dsonar.login=sqp_eeb8a85889a85e53537a93a3aab82b4f61993f0c'   