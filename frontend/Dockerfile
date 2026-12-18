# CourseOrchard website image (Chapter 11). Build with Node, serve the files with nginx.

# ---- stage 1: npm run build -> dist/ ----
FROM node:24-alpine AS build
WORKDIR /src
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

# ---- stage 2: nginx serves dist/ and forwards /api to the API container ----
FROM nginx:1.30-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /src/dist /usr/share/nginx/html
EXPOSE 80
