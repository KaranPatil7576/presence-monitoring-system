# REST API

Base path: `/api/v1`. Faculty routes require HTTP Basic (`Authorization: Basic …`) using the email/password provisioned in `faculty`. Observation batches use `X-Gateway-API-Key` and do not require faculty auth.

| Method | Path | Purpose |
|---|---|---|
| POST/GET | `/students` | Create; paginated/search/filter list |
| GET/PUT/DELETE | `/students/{id}` | Read, update, deactivate |
| POST/GET | `/devices` | Register/list devices |
| GET | `/devices/{id}` | Device and assignment history |
| POST | `/devices/assign` | Assign/reassign device |
| PUT | `/devices/{id}/assign` | Reassign device |
| PATCH | `/devices/{id}/deactivate` | Deactivate and end assignment |
| POST/GET | `/gateways` | Register (returns API key once) / list status |
| GET | `/gateways/{id}` | Gateway details |
| GET | `/gateways/{id}/status` | Online/offline |
| POST | `/observations` | Gateway-authenticated JSON array, max 500 |
| GET | `/presence` | Current assigned student states |
| GET | `/dashboard/summary` | Live dashboard counts/activity |
| POST/GET | `/classes` | Create / list sessions (`from`, `to` optional) |
| GET/PUT | `/classes/{id}` | Read/update session |
| POST | `/classes/{id}/start` | Mark in progress |
| POST | `/classes/{id}/end` | Complete and calculate attendance |
| GET | `/attendance` | List, optionally `studentId` or `classId` |

Example observation:

```http
POST /api/v1/observations
X-Gateway-API-Key: <one-time-issued-key>
Content-Type: application/json

[{"deviceId":"0123456789ABCDEF","gatewayId":"RPI_CLASS_01","observedAt":"2026-10-30T04:00:00Z","rssi":-55}]
```

WebSocket endpoint `/ws`; subscribe to `/topic/presence`. The current dashboard uses SockJS/STOMP. Gateway API keys are never returned by list/detail routes.

