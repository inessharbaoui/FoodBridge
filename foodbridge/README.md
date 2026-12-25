# FoodBridge

SOAP provider (port 8090) and REST consumer with web pages (port 8081). Java 17, Maven, MySQL.

## Run
1. Start MySQL (WAMP: user root, empty password).
2. Import in Eclipse: Existing Maven Projects.
3. For each project: Maven build "clean compile", then Maven > Update Project.
4. Run ProviderApplication, then ConsumerApplication.
5. Open http://localhost:8081

WSDL: http://localhost:8090/ws/foodbridge.wsdl
Direct SOAP calls need the header X-API-KEY: foodbridge-dev-key

## Included
Registration, login, roles, publish, list and reserve donations, provider API key.

## Not yet included
Matching, QR codes, collection and delivery, notifications, analytics, admin area, automated tests.
