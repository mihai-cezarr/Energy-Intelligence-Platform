# Energy Management System

A full-stack energy dashboard with hourly consumption charts, live device alerts, and customer support. Built by Mihai Turceniuc for Distributed Systems and restyled for the portfolio with an early-2000s interface.

[Run locally](#run-locally) · [Try the demo flows](#try-the-demo-flows) · [Architecture](#architecture) · [Deployment](#deployment)

![Blue-toned electrical substation masthead from the portfolio interface](frontend/public/substation-masthead.jpg)

## Run locally

Install Docker with Compose. From the repository root, copy `.env.example` to `.env` and set your own database password, RabbitMQ credentials and JWT signing secret of at least 32 bytes. Keep `DB_USERNAME=root` for the supplied MySQL configuration. To enable Gemini fallback, set `GEMINI_API_KEY` in the same file.

```powershell
Copy-Item .env.example .env
# Edit .env before starting the services.
docker compose up -d --build
docker compose ps
```

Open [the dashboard](http://localhost/) and register a client. A fresh install starts with empty databases. Assigning devices and replying from the support inbox require an administrator account. For an existing private demo setup, use its administrator account and database volumes.

<details>
<summary>Start the Java device simulator</summary>

Open `device-simulator/pom.xml` as a Maven project in IntelliJ IDEA with JDK 21. Run `org.example.devicesimulator.DeviceSimulatorApp` with `RABBITMQ_HOST=127.0.0.1`, `RABBITMQ_PORT=5672` and the broker credentials from `.env`. Select a device ID assigned to your client. For a multi-device demo, create three Application run configurations and launch them together with a Compound configuration.

</details>

## Try the demo flows

<details>
<summary>Track energy use and trigger an alert</summary>

Publish readings for an assigned device while its owner is signed in. Refresh the consumption chart to see its hourly total. When the total first exceeds the device's configured limit in that hour, the owner's browser receives an alert over WebSocket.

</details>

<details>
<summary>Ask the support bot or message an administrator</summary>

Ask **What does kWh mean?** to test a built-in answer. With Gemini configured, ask a question outside the built-in rules. Then open **Talk to an administrator** as a client and reply from **Support inbox** in a separate administrator session. Chat messages are scoped to the relevant client and administrator views. The browser clears its displayed chat history on refresh.

</details>

## Architecture

```mermaid
flowchart LR
    Browser --> Traefik
    Traefik --> React
    Traefik --> API["Auth, Users, Devices & Monitoring APIs"]
    Traefik <-->|STOMP| WS[WebSocket Service]
    Simulator --> Broker[RabbitMQ]
    Broker --> Monitoring[Monitoring Workers]
    Monitoring -->|Overconsumption| Broker
    WS <-->|Alerts and chat| Broker
    Broker <-->|Questions and replies| Support[Customer Support]
    Support -.-> Gemini
    Monitoring --> MySQL
```

[View the deployment diagram](DeploymentDiagram.drawio.png) · [Open the editable draw.io source](DeploymentDiagram.drawio)

<details>
<summary>How readings are distributed in Swarm</summary>

Compose runs one Monitoring service for local use. The assignment's Swarm topology uses a dispatcher and three worker queues. The dispatcher reads `device-data`, assigns each new device to the worker with the fewest assigned devices, and records the assignment in MySQL. Keeping that assignment means subsequent readings from the same device reach the same worker.

</details>

## Deployment

- **Local full stack** uses `docker-compose.yml`. After editing the frontend, run `docker compose up -d --build --no-deps frontend`. To stop the local stack and retain database data, run `docker compose down`.
- **Swarm** uses `docker-stack.yml` for the original assignment topology. On a new installation, align its image references with the built or registry-published images, provision the external MySQL volumes it names, and export the required environment variables before deploying. Run only one deployment at a time on the same host ports.
- **Public hosting** requires HTTPS, private database and broker ports, and an authorization review. The development stack exposes management ports and accepts a role during account registration. Use it on a trusted local machine for demos.
