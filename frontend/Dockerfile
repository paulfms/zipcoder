FROM node:22-alpine
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY angular.json tsconfig*.json proxy*.json ./
COPY src ./src
COPY scripts ./scripts
EXPOSE 4200
CMD ["npm", "run", "start:docker"]
