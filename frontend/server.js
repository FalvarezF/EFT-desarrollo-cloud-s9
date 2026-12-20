const http = require("http");
const fs = require("fs");
const path = require("path");

const PORT = 5500;

const mimeTypes = {
    ".html": "text/html; charset=utf-8",
    ".css": "text/css; charset=utf-8",
    ".js": "application/javascript; charset=utf-8"
};

const server = http.createServer((req, res) => {

    const requestedPath = req.url === "/" ? "/index.html" : req.url;

    const filePath = path.join(__dirname, requestedPath);

    fs.readFile(filePath, (error, content) => {

        if (error) {
            res.writeHead(404);
            res.end("Archivo no encontrado");
            return;
        }

        const ext = path.extname(filePath);

        res.writeHead(200, {
            "Content-Type": mimeTypes[ext] || "application/octet-stream"
        });

        res.end(content);
    });
});

server.listen(PORT, () => {
    console.log(`Frontend disponible en http://localhost:${PORT}`);
});