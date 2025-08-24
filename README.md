# Protocol‑Agnostic Gateway (Core Java)

Pure JDK gateway that accepts HTTP requests from any client and forwards to backend services speaking **HTTP**, **TCP** or **UDP**.
The gateway **formats** the client payload (client-specific convention) and **routes** based on a simple properties file.

## Build & Run
```bash
mvn -q -DskipTests package

# terminal 1: start demo backends (HTTP:9001, TCP:9002, UDP:9003)
java -cp target/core-java-gateway-1.0.0.jar com.gateway.core.demo.DemoBackends

# terminal 2: start the gateway (HTTP on :8080)
java -jar target/core-java-gateway-1.0.0.jar
```

## Try requests
```bash
# HTTP backend
curl -X POST "http://localhost:8080/gateway?target=inventory&client=web" --data "payload=check_sku=ABC123"

# TCP backend
curl -X POST "http://localhost:8080/gateway?target=billing&client=mobile" --data "payload=charge=499"

# UDP backend
curl -X POST "http://localhost:8080/gateway?target=search&client=partner" --data "payload=query=laptop"
```

## Configure routes
`src/main/resources/routes.properties`
```
inventory = http:http://localhost:9001/inventory
billing   = tcp:localhost:9002
search    = udp:localhost:9003
```
