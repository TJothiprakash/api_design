com.jp.apidesign
│
├── common/                  # Shared utilities
│   ├── config/              # Global configs (DB, CORS, Jackson, Observability)
│   ├── exception/           # Global exception handling
│   ├── response/            # Standard API response wrapper
│   └── util/                # Helpers (file, CSV, JSON, etc.)
│
├── core/                    # Base domain models & DTOs
│   ├── entity/              # JPA Entities
│   ├── dto/                 # Request/Response DTOs
│   └── mapper/              # Entity <-> DTO mappers
│
├── features/                # All API variations grouped
│   ├── crud/                # GET, POST, PUT, DELETE, PATCH, OPTIONS
│   │   ├── controller/
│   │   ├── service/
│   │   └── repository/
│   │
│   ├── query/               # GET/POST with query params (single, multiple, object)
│   │   ├── controller/
│   │   └── service/
│   │
│   ├── payloads/            # POST with different payloads (JSON, form-data, nested, etc.)
│   │   ├── controller/
│   │   └── service/
│   │
│   ├── pagination/          # GET with pagination/sorting/filtering
│   │   ├── controller/
│   │   └── service/
│   │
│   ├── files/               # File uploads/downloads (chunked, streaming)
│   │   ├── controller/
│   │   └── service/
│   │
│   ├── media/               # Videos, images APIs
│   │   ├── controller/
│   │   └── service/
│   │
│   ├── formats/             # CSV, XML, PDF, etc.
│   │   ├── controller/
│   │   └── service/
│   │
│   └── advanced/            # Special cases (batch requests, async APIs, webhooks)
│       ├── controller/
│       └── service/
│
└── ApidesignApplication.java # Spring Boot starter
