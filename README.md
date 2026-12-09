# TernakKU — Backend RESTful API (UCP 2 PAM, NIM 0180)

Node.js + Express + Sequelize (MySQL) + JWT. Diambil dari repo `PascalPPshaa/ternak-be`, ditambah:
- Search: `GET /api/v1/hewan?q=kata` (nama / jenis / status)
- Validasi body pada `POST` dan `PUT /hewan` (express-validator)
- Status 404 untuk data yang tidak ditemukan, 400 untuk login tanpa email/password

## Menjalankan
1. Buat database kosong di MySQL: `CREATE DATABASE ternak;`
2. Salin `.env.example` menjadi `.env`, isi password MySQL dan `JWT_SECRET`
3. `npm install`
4. `npm run dev` (atau `npm start`). Tabel `Accounts` dan `Hewans` dibuat otomatis oleh `sequelize.sync()`
5. Cek: `GET http://localhost:3000/health`

## Endpoint (base `/api/v1`)
| Method | Path | Auth | Keterangan |
|---|---|---|---|
| POST | /auth/register | - | username, email, password (min 8) |
| POST | /auth/login | - | email, password → token JWT (1 hari) |
| GET | /hewan?q= | Bearer | list + search |
| GET | /hewan/:id | Bearer | detail |
| POST | /hewan | Bearer | nama, jenis, harga, tanggal_lahir?, status? |
| PUT | /hewan/:id | Bearer | update sebagian field |
| DELETE | /hewan/:id | Bearer | hapus |
