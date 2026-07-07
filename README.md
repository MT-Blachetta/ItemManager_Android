# Item Register App

Full-stack app to register things, items, and stuff you own.

## Architecture

```
ITEM REGISTER APP/
├── backend/          ← Spring Boot REST API (Java 17)
│   ├── docker-compose.yml   ← PostgreSQL container
│   └── src/
└── android/          ← Android app (minSdk 26)
```

## 1. Start the Database

```bash
cd backend
docker-compose up -d
```

PostgreSQL runs on port **5432**. Wait for the health check to pass before starting the backend.

## 2. Start the Backend

```bash
cd backend
./mvnw spring-boot:run
# or on Windows:
mvnw.cmd spring-boot:run
```

The API will be available at `http://localhost:8080`.

### API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | /api/items | List all items (supports ?name=, ?categoryId=, ?tag= filters) |
| GET | /api/items/{id} | Get item by ID |
| GET | /api/items/tags | Get all distinct tags |
| POST | /api/items | Create item |
| PUT | /api/items/{id} | Update item |
| DELETE | /api/items/{id} | Delete item |
| GET | /api/categories | List all categories |
| GET | /api/categories/tree | Full category tree from root |
| GET | /api/categories/{id} | Get category by ID |
| POST | /api/categories | Create category |
| PUT | /api/categories/{id} | Update category |
| DELETE | /api/categories/{id} | Delete category (items reassigned to None) |

## 3. Run the Android App

1. Open the `android/` folder in **Android Studio**.
2. If running on an **emulator**, the backend URL is pre-set to `10.0.2.2:8080` (host machine localhost).
3. If running on a **physical device**, edit `ApiClient.java` and change `BASE_URL` to your machine's local IP (e.g., `http://192.168.1.x:8080/`).
4. Build and run on API 26+.

### Required Permissions

- `INTERNET` – to reach the backend
- `CAMERA` – to take photos of items
- `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` – to pick images from gallery

## Data Model

### Item
- **name** (required, max 200 chars)
- **description** (text)
- **tags** (list of single-word strings)
- **image** (stored as base64 in the DB)
- **category** (defaults to root "None" category)

### Category (tree structure)
- **name** (required, unique, max 100 chars)
- **description**
- **image** (small image)
- **icon** (optional small icon)
- **parent** (null = child of root "None")

The root category **"None"** is created automatically at startup. It cannot be renamed, edited, or deleted.

## Features

- **Start Page**: Item list with golden-ratio cards (38.2% image / 61.8% text), FAB menu for Add Item / Add Category, filter buttons.
- **Double-tap** an item card to open the Edit page.
- **Add Item / Edit Item**: Name, description, tags (with chip preview), category picker, image from camera or gallery.
- **Add Category**: Name, description, image, icon, parent category picker.
- **Filter Page**: Filter by item name, category, or tag (with chips showing all available tags).
