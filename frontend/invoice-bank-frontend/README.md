# Invoice & Bank Sync Frontend

React frontend application for electronic invoice management and bank synchronization.

## Prerequisites

- Node.js 18+
- npm or yarn

## Installation

```bash
npm install
```

## Development

```bash
npm run dev
```

The application will start on http://localhost:3000

## Building for Production

```bash
npm run build
```

The production build will be in the `dist/` directory.

## Project Structure

- `src/api/` - API client configuration
- `src/contexts/` - React contexts (Auth)
- `src/layouts/` - Layout components
- `src/pages/` - Page components
- `src/components/` - Reusable components (if any)

## API Configuration

The API base URL is configured in `vite.config.js` with a proxy to `http://localhost:8080/api`

