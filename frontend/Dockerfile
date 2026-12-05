# develop stage
FROM node:20.9.0 AS develop-stage
WORKDIR /app

# Copy the package.json and install dependencies
COPY package*.json ./
RUN npm install --from-lockfile

# Copy rest of the files
COPY . .

RUN chmod +x node_modules/.bin/vite

# Build the project
RUN npm run build

FROM nginx:alpine AS production-build

# Copy from the stahg 1
COPY --from=develop-stage /app/dist /usr/share/nginx/html

COPY nginx.conf /etc/nginx/nginx.conf

ENTRYPOINT ["nginx", "-g", "daemon off;"]