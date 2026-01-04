import express from 'express';
import cors from 'cors';
import morgan from 'morgan';
import path from 'path';
import { fileURLToPath } from 'url';

const app = express();
const PORT = process.env.PORT || 3000;
const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

app.use(cors());
app.use(express.json());
app.use(morgan('dev'));
app.use(express.static(path.join(__dirname, 'public')));

// In-memory ticket storage (reset on server restart)
const tickets = [];

app.get('/api/hello', (req, res) => {
  res.json({ message: 'Hello from backend via ngrok!', time: new Date().toISOString() });
});

// Serve the frontend at root
app.get('/', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// Tickets API
// GET list of tickets
app.get('/api/tickets', (req, res) => {
  res.json({ data: tickets });
});

// GET single ticket by id
app.get('/api/tickets/:id', (req, res) => {
  const ticket = tickets.find((t) => t.id === req.params.id);
  if (!ticket) {
    return res.status(404).json({ error: 'Ticket not found' });
  }
  res.json(ticket);
});

// POST create a ticket: { id, namaPenumpang, tujuan, tanggal, jam, harga }
app.post('/api/tickets', (req, res) => {
  const { id, namaPenumpang, tujuan, tanggal, jam, harga } = req.body || {};
  if (!id || !namaPenumpang || !tujuan || !tanggal || !jam || !harga) {
    return res.status(400).json({ error: 'id, namaPenumpang, tujuan, tanggal, jam, and harga are required' });
  }
  const exists = tickets.find((t) => t.id === id);
  if (exists) {
    return res.status(409).json({ error: 'Ticket with this id already exists' });
  }
  const ticket = { 
    id: String(id), 
    namaPenumpang: String(namaPenumpang), 
    tujuan: String(tujuan),
    tanggal: String(tanggal),
    jam: String(jam),
    harga: String(harga)
  };
  tickets.push(ticket);
  res.status(201).json(ticket);
});

// PUT update a ticket
app.put('/api/tickets/:id', (req, res) => {
  const { namaPenumpang, tujuan, tanggal, jam, harga } = req.body || {};
  const ticketIndex = tickets.findIndex((t) => t.id === req.params.id);
  if (ticketIndex === -1) {
    return res.status(404).json({ error: 'Ticket not found' });
  }
  if (!namaPenumpang || !tujuan || !tanggal || !jam || !harga) {
    return res.status(400).json({ error: 'namaPenumpang, tujuan, tanggal, jam, and harga are required' });
  }
  tickets[ticketIndex] = {
    ...tickets[ticketIndex],
    namaPenumpang: String(namaPenumpang),
    tujuan: String(tujuan),
    tanggal: String(tanggal),
    jam: String(jam),
    harga: String(harga)
  };
  res.json(tickets[ticketIndex]);
});

// DELETE a ticket
app.delete('/api/tickets/:id', (req, res) => {
  const ticketIndex = tickets.findIndex((t) => t.id === req.params.id);
  if (ticketIndex === -1) {
    return res.status(404).json({ error: 'Ticket not found' });
  }
  tickets.splice(ticketIndex, 1);
  res.status(204).send();
});

// DELETE all tickets (clear table)
app.delete('/api/tickets', (req, res) => {
  tickets.length = 0;
  res.status(204).send();
});

app.listen(PORT, () => {
  console.log(`Backend running on http://localhost:${PORT}`);
});


