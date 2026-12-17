# ShopMate Frontend

React + Vite storefront for the ShopMate Spring Boot backend, with an optional ShopMate AI chat panel.

## Requirements
- Node.js 20+
- Spring Boot backend running (default `http://localhost:8080`)
- Optional FastAPI/LangChain service running (default `http://localhost:8000`)

## Run
```bash
npm install
```
Copy `.env.example` to `.env` and adjust URLs if needed:
```env
VITE_API_BASE_URL=http://localhost:8080
VITE_AI_BASE_URL=http://localhost:8000
```
Then:
```bash
npm run dev
```
Open `http://localhost:5173`.

## Backend API contract used
- `GET /api/products` (supports `keyword`, `category`, `minPrice`, `maxPrice`, `sortBy`, `page`, `size`)
- `GET /api/products/{id}`
- `GET /api/categories`
- `POST /api/cart/items` body `{ "productId": 101, "quantity": 1 }`
- `GET /api/cart`
- `PUT /api/cart/items/{cartItemId}` body `{ "quantity": 2 }`
- `DELETE /api/cart/items/{cartItemId}`
- `POST /api/orders`
- `GET /api/orders/my`
- `GET /api/orders/{id}/track`

Authentication assumes:
- `POST /api/auth/register`
- `POST /api/auth/login`
with login response containing a token in `token`, `accessToken`, or `jwt`. If your backend uses different paths or response names, update `src/api/auth.js`.

AI endpoint:
- `POST /api/chat` on the FastAPI service, body `{ "session_id": "...", "message": "..." }`.
The frontend forwards the logged-in user's bearer token when present. Align this path with your FastAPI route if it differs.

## Important integration notes
This frontend is wired to the API contract documented above, but the backend must expose matching routes and JSON fields. Check the browser Network tab if a request fails. Configure CORS on Spring Boot for `http://localhost:5173` and on FastAPI if the browser calls it directly.
Do not put Gemini API keys in this frontend. The Gemini key belongs only in the FastAPI server environment.
