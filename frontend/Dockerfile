FROM node:22-alpine
WORKDIR /app

COPY server.js app.js index.html styles.css ./

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

EXPOSE 5500

CMD ["node", "server.js"]
