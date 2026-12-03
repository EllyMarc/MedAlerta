USE medalerta;

DROP TABLE IF EXISTS ALTERNATIVA;
DROP TABLE IF EXISTS INTERACAO;
DROP TABLE IF EXISTS PRINCIPIO_ATIVO;

CREATE TABLE PRINCIPIO_ATIVO (
  id INT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE INTERACAO (
  id INT AUTO_INCREMENT PRIMARY KEY,
  principio_a INT NOT NULL,
  principio_b INT NOT NULL,
  gravidade ENUM('LEVE','MODERADA','GRAVE') NOT NULL,
  risco TEXT NOT NULL,
  recomendacao TEXT NOT NULL,
  fonte VARCHAR(255) NOT NULL,
  FOREIGN KEY (principio_a) REFERENCES PRINCIPIO_ATIVO(id),
  FOREIGN KEY (principio_b) REFERENCES PRINCIPIO_ATIVO(id),
  CONSTRAINT par_unico UNIQUE (principio_a, principio_b),
  CONSTRAINT ordem_par CHECK (principio_a < principio_b)
);

CREATE TABLE ALTERNATIVA (
  id INT AUTO_INCREMENT PRIMARY KEY,
  interacao_id INT NOT NULL,
  descricao TEXT NOT NULL,
  fonte VARCHAR(255) NOT NULL,
  FOREIGN KEY (interacao_id) REFERENCES INTERACAO(id)
);

INSERT INTO PRINCIPIO_ATIVO VALUES
(1, 'Ácido acetilsalicílico'),
(2, 'Losartana potássica'),
(3, 'Dipirona sódica'),
(4, 'Ibuprofeno'),
(5, 'Paracetamol'),
(6, 'Omeprazol'),
(7, 'Cloridrato de metformina'),
(8, 'Sinvastatina'),
(9, 'Atenolol'),
(10, 'Maleato de enalapril'),
(11, 'Hidroclorotiazida'),
(12, 'Furosemida'),
(13, 'Amoxicilina'),
(14, 'Azitromicina'),
(15, 'Varfarina sódica'),
(16, 'Nimesulida'),
(17, 'Simeticona'),
(18, 'Tadalafila'),
(19, 'Cloreto de sódio'),
(20, 'Espironolactona'),
(21, 'Sertralina'),
(22, 'Digoxina'),
(23, 'Morfina'),
(24, 'Lorazepam');

SELECT * FROM PRINCIPIO_ATIVO