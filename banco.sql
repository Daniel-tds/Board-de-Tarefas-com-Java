CREATE DATABASE boarddb;

USE boarddb;

CREATE TABLE boards (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL
);

CREATE TABLE colunas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    board_id INT,
    nome VARCHAR(100),
    tipo VARCHAR(20),
    ordem INT,
    FOREIGN KEY (board_id) REFERENCES boards(id)
);

CREATE TABLE cards (
    id INT AUTO_INCREMENT PRIMARY KEY,
    coluna_id INT,
    titulo VARCHAR(100),
    descricao TEXT,
    data_criacao DATETIME,
    bloqueado BOOLEAN,
    motivo_bloqueio VARCHAR(255),
    FOREIGN KEY (coluna_id) REFERENCES colunas(id)
);
