# ─────────────────────────────────────────────
# Stage 1: Build the React / Vite frontend
# ─────────────────────────────────────────────
FROM node:20-alpine AS frontend-builder

WORKDIR /build/frontend

# Copy package files first to leverage layer caching
COPY frontend/package.json frontend/package-lock.json* ./
RUN npm install

# Copy frontend source and build
COPY frontend/ ./
RUN npm run build

# ─────────────────────────────────────────────
# Stage 2: Build the Express / TypeScript backend
# ─────────────────────────────────────────────
FROM node:20-alpine AS backend-builder

WORKDIR /build/backend

COPY backend/package.json backend/package-lock.json* ./
RUN npm install

COPY backend/ ./
RUN npm run build

# ─────────────────────────────────────────────
# Stage 3: Lean production image
# ─────────────────────────────────────────────
FROM node:20-alpine AS runner

# Build tools needed to compile better-sqlite3 native addon at install time
RUN apk add --no-cache python3 make g++

WORKDIR /app

# Copy compiled backend JS
COPY --from=backend-builder /build/backend/dist ./backend/dist

# Copy backend package files and install production deps only
# (better-sqlite3 will be recompiled from source here against the exact node ABI)
COPY --from=backend-builder /build/backend/package.json ./backend/package.json
COPY --from=backend-builder /build/backend/package-lock.json* ./backend/
WORKDIR /app/backend
RUN npm install --omit=dev

# Copy the built frontend static files
WORKDIR /app
COPY --from=frontend-builder /build/frontend/dist ./frontend/dist

# Create data directory (volume mount point)
RUN mkdir -p /app/data

ENV NODE_ENV=production
ENV DATA_DIR=/app/data
ENV PORT=3000

EXPOSE 3000

CMD ["node", "/app/backend/dist/index.js"]
