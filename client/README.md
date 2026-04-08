# Knowledge Copilot - Frontend

This is the React-based frontend for Knowledge Copilot, a premium RAG interface.

## 🎨 Design Philosophy
The UI is designed with a **Dark Premium** aesthetic, utilizing:
*   **Glassmorphism**: Translucent panels with background blur.
*   **Framer Motion**: Smooth transitions and interactive micro-animations.
*   **Lucide Icons**: Consistent, modern iconography.

## 🛠️ Tech Stack
*   **React 19**
*   **TypeScript**
*   **Vite** (Build Tool)
*   **Axios** (API Client)
*   **CSS Modules** (Vanilla styling)

## 🏗️ Structure
*   `src/components`: UI components (Chat, Dashboard, DocumentList, etc.).
*   `src/services`: API interaction layer.
*   `src/assets`: Static resources and styles.

## 🚀 Development
1. Install dependencies:
   ```bash
   npm install
   ```
2. Run development server:
   ```bash
   npm run dev
   ```
3. Build for production:
   ```bash
   npm run build
   ```

## 🔌 API Integration
The frontend communicates with the Spring Boot backend via `/api/v1`. Ensure the backend is running at `localhost:8080` (or as configured in `vite.config.ts` proxy).

---
*Part of the Knowledge Copilot Suite.*
