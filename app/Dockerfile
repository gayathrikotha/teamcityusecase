# ---------- Build stage ----------
    FROM node:18-alpine AS build

    WORKDIR /usr/src/app
    
    # Install dependencies
    COPY package*.json ./
    RUN npm install
    
    # Copy source
    COPY . .
    
    # Build AngularJS app (adjust if your script name differs)
    # e.g. if your package.json has "build": "ng build" or similar
    RUN npm run build
    
    # ---------- Runtime stage ----------
    FROM nginx:alpine
    
    # Remove default nginx content
    RUN rm -rf /usr/share/nginx/html/*
    
    # Copy built files (update 'dist' folder name if different)
    COPY --from=build /usr/src/app/dist/ /usr/share/nginx/html/
    
    EXPOSE 80
    
    CMD ["nginx", "-g", "daemon off;"]
    