# stage 1 -> build the react application using Vite
FROM node:20-alpine AS build

WORKDIR /app

# copy dependencies
COPY package*.json ./
RUN npm install

# copy source files
COPY . .
RUN npm run build

# stage 2 -> serve the static files with nginx
FROM nginx:alpine

# copy nginx configurations
COPY nginx.conf /etc/nginx/conf.d/default.conf

# copy compiled files into Nginx default serve directory
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80 

CMD ["nginx", "-g", "daemon off;"]