const express = require('express');
const { Pool } = require('pg');
const cors = require('cors');
require('dotenv').config();

const app = express();
app.use(cors());
app.use(express.json());

const PORT = process.env.PORT || 3000;

if (!process.env.DATABASE_URL) {
    console.error('❌ DATABASE_URL manquante. Copiez .env.example en .env et définissez DATABASE_URL.');
    process.exit(1);
}

const db = new Pool({
    connectionString: process.env.DATABASE_URL,
    ssl: process.env.NODE_ENV === 'production' ? { rejectUnauthorized: false } : false,
});

db.query('SELECT 1', (err) => {
    if (err) {
        console.error('Erreur de connexion à PostgreSQL :', err.message);
        process.exit(1);
    }
    console.log('Connecté avec succès à PostgreSQL !');
});

app.get('/api/etudiants', async (req, res) => {
    try {
        const result = await db.query('SELECT numero, nom, moyenne FROM etudiants ORDER BY id');
        res.json(result.rows);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.post('/api/etudiants', async (req, res) => {
    const { numero, nom, moyenne } = req.body;
    if (!numero || !nom || !moyenne) {
        return res.status(400).json({ error: 'Tous les champs sont obligatoires.' });
    }

    try {
        const result = await db.query(
            'INSERT INTO etudiants (numero, nom, moyenne) VALUES ($1, $2, $3) RETURNING numero, nom, moyenne',
            [numero, nom, moyenne]
        );
        res.status(201).json(result.rows[0]);
    } catch (err) {
        if (err.code === '23505') {
            return res.status(400).json({ error: "Ce numéro d'étudiant existe déjà." });
        }
        res.status(500).json({ error: err.message });
    }
});

app.put('/api/etudiants/:numero', async (req, res) => {
    const { numero } = req.params;
    const { nom, moyenne } = req.body;

    try {
        const result = await db.query(
            'UPDATE etudiants SET nom = $1, moyenne = $2 WHERE numero = $3',
            [nom, moyenne, numero]
        );
        if (result.rowCount === 0) {
            return res.status(404).json({ error: 'Étudiant non trouvé.' });
        }
        res.json({ message: 'Étudiant mis à jour avec succès !' });
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.delete('/api/etudiants/:numero', async (req, res) => {
    const { numero } = req.params;

    try {
        const result = await db.query('DELETE FROM etudiants WHERE numero = $1', [numero]);
        if (result.rowCount === 0) {
            return res.status(404).json({ error: 'Étudiant non trouvé.' });
        }
        res.json({ message: 'Étudiant supprimé avec succès !' });
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.listen(PORT, () => {
    console.log(`Serveur Backend démarré sur http://localhost:${PORT}`);
});
