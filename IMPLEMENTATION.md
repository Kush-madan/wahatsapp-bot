# WhatsApp Bot Implementation Notes

## Scope
This document recaps the features implemented in the WhatsApp bot service and how the pieces work together. It is meant to serve as a quick hand-off/reference for future contributors.

## Application Overview
- Spring Boot entry point defined in [src/main/java/com/whatsapp/whatsapp_bot/ChatbotApplication.java](src/main/java/com/whatsapp/whatsapp_bot/ChatbotApplication.java) to bootstrap the HTTP stack.
- Cross-origin support enabled globally through [src/main/java/com/whatsapp/whatsapp_bot/config/CorsConfig.java](src/main/java/com/whatsapp/whatsapp_bot/config/CorsConfig.java) so the dashboard (or any external client) can call the APIs without browser issues.
- Logging defaults live in [src/main/resources/application.yml](src/main/resources/application.yml) to emit timestamped, structured logs for both app-level and package-level loggers.

## HTTP Endpoints
| Path | Method(s) | Description | Implementation |
| --- | --- | --- | --- |
| `/health` | GET | Lightweight readiness endpoint returning status + timestamp. | [src/main/java/com/whatsapp/whatsapp_bot/controller/HealthController.java](src/main/java/com/whatsapp/whatsapp_bot/controller/HealthController.java) |
| `/webhook` | POST | Primary WhatsApp-style webhook for inbound messages, performs payload validation, and responds with bot reply. | [src/main/java/com/whatsapp/whatsapp_bot/controller/WebhookController.java](src/main/java/com/whatsapp/whatsapp_bot/controller/WebhookController.java) |
| `/webhook` | GET | Simple diagnostic hook confirming the webhook endpoint is active. | Same as above |
| `/` | GET | Server-rendered dashboard showing the 10 most recent interactions. | [src/main/java/com/whatsapp/whatsapp_bot/controller/DashboardController.java](src/main/java/com/whatsapp/whatsapp_bot/controller/DashboardController.java) + [src/main/resources/templates/dashboard.html](src/main/resources/templates/dashboard.html) |

## Message Lifecycle
1. Incoming payloads are deserialized into [src/main/java/com/whatsapp/whatsapp_bot/dto/WhatsappMessageRequest.java](src/main/java/com/whatsapp/whatsapp_bot/dto/WhatsappMessageRequest.java) which enforces mandatory `from`, `message`, and `timestamp` fields via Jakarta Bean Validation annotations.
2. `WebhookController` delegates to [src/main/java/com/whatsapp/whatsapp_bot/service/ChatbotService.java](src/main/java/com/whatsapp/whatsapp_bot/service/ChatbotService.java) to:
   - Log inbound details using `Slf4j`.
   - Generate canned replies (`hi`, `bye`, or a default acknowledgement) while storing the original user text.
   - Stamp responses with the bot identity (`WhatsAppBot`) and current timestamp.
   - Maintain a bounded, thread-safe `Deque` of the last 10 [src/main/java/com/whatsapp/whatsapp_bot/dto/ChatbotResponse.java](src/main/java/com/whatsapp/whatsapp_bot/dto/ChatbotResponse.java) entries so the dashboard reflects real-time context.
3. Responses echo back to the caller immediately, mirroring the structure expected by downstream WhatsApp integrations.

## Dashboard Experience
- The Thymeleaf template in [src/main/resources/templates/dashboard.html](src/main/resources/templates/dashboard.html) renders the interaction history with a responsive layout, neon-accented palette, and mobile-friendly stacked view.
- `DashboardController` adds `interactions` to the model, plugging directly into the template to iterate and display timestamps, sender IDs, and generated replies.

## Resilience & Safety Nets
- Centralized error handling lives in [src/main/java/com/whatsapp/whatsapp_bot/exception/GlobalExceptionHandler.java](src/main/java/com/whatsapp/whatsapp_bot/exception/GlobalExceptionHandler.java) to produce structured JSON for validation errors, constraint violations, and unexpected exceptions.
- Input validation is declarative (annotation-based) ensuring malformed payloads never reach the service layer.
- GET diagnostics (`/health`, `/webhook`) provide quick verification hooks during deployments or external uptime checks.

## Ops & Deployment Notes
- Maven wrapper scripts (`mvnw`, `mvnw.cmd`) keep builds reproducible; use `./mvnw clean package` followed by `./mvnw spring-boot:run` for local smoke tests.
- Port/config settings can be overridden via Spring profiles; defaults are defined in `application.yml` (port 8080, structured console logging).
- `render.yaml` contains the platform-specific blueprint for hosting (Render.com friendly), so deploying requires wiring the webhook URL provided by the hosting platform into the WhatsApp Business console.

## Suggested Next Steps
- Replace canned replies with an LLM-backed or rules-based engine.
- Persist interaction history (e.g., Redis, Postgres) so the dashboard covers more than the last process runtime.
- Add authentication on the dashboard and webhook to prevent unauthorized access.
