-- MedAlerta - Banco de Dados
-- Tabelas: PRINCIPIO_ATIVO, MEDICAMENTOS, INTERACOES
--
-- Fontes das interações: Drugs.com (92 interações, consulta em 03/12/2026) e
-- Bulas de dipirona e nimesulida (6 interações, gravidade provisória).
-- Essas interações ainda não foram validadas por um estudante/profissional de saúde.
--
-- Observaação: em INTERACOES o principio_a é sempre o menor id (a < b), então a API
-- precisa buscar o par nas duas ordens.

CREATE DATABASE IF NOT EXISTS medalerta CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE medalerta;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS ALTERNATIVA;
DROP TABLE IF EXISTS INTERACAO;
DROP TABLE IF EXISTS INTERACOES;
DROP TABLE IF EXISTS MEDICAMENTOS;
DROP TABLE IF EXISTS PRINCIPIO_ATIVO;

CREATE TABLE PRINCIPIO_ATIVO (
  principioId INT NOT NULL PRIMARY KEY,
  nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE MEDICAMENTOS (
  medId INT NOT NULL PRIMARY KEY,
  nome VARCHAR(150) NOT NULL,
  principioId INT NOT NULL,
  classe VARCHAR(100),
  CONSTRAINT fk_med_principio FOREIGN KEY (principioId) REFERENCES PRINCIPIO_ATIVO(principioId)
);

CREATE TABLE INTERACOES (
  interId INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  principio_a INT NOT NULL,
  principio_b INT NOT NULL,
  gravidade VARCHAR(10) NOT NULL,
  descricao TEXT NOT NULL,
  CONSTRAINT fk_inter_a FOREIGN KEY (principio_a) REFERENCES PRINCIPIO_ATIVO(principioId),
  CONSTRAINT fk_inter_b FOREIGN KEY (principio_b) REFERENCES PRINCIPIO_ATIVO(principioId),
  CONSTRAINT uq_par UNIQUE (principio_a, principio_b),
  CONSTRAINT ck_ordem CHECK (principio_a < principio_b),
  CONSTRAINT ck_gravidade CHECK (gravidade IN ('Leve','Moderada','Grave'))
);

-- ---------------- Princípios ativos ----------------
INSERT INTO PRINCIPIO_ATIVO (principioId, nome) VALUES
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

-- ---------------- Medicamentos ----------------
-- genéricos (medId = principioId) e alguns nomes comerciais
INSERT INTO MEDICAMENTOS (medId, nome, principioId, classe) VALUES
(1, 'Ácido acetilsalicílico', 1, 'Antiagregante plaquetário e analgésico'),
(2, 'Losartana potássica', 2, 'Anti-hipertensivo (BRA)'),
(3, 'Dipirona sódica', 3, 'Analgésico e antitérmico'),
(4, 'Ibuprofeno', 4, 'Anti-inflamatório não esteroidal (AINE)'),
(5, 'Paracetamol', 5, 'Analgésico e antitérmico'),
(6, 'Omeprazol', 6, 'Inibidor da bomba de prótons'),
(7, 'Cloridrato de metformina', 7, 'Antidiabético (biguanida)'),
(8, 'Sinvastatina', 8, 'Hipolipemiante (estatina)'),
(9, 'Atenolol', 9, 'Betabloqueador'),
(10, 'Maleato de enalapril', 10, 'Anti-hipertensivo (IECA)'),
(11, 'Hidroclorotiazida', 11, 'Diurético tiazídico'),
(12, 'Furosemida', 12, 'Diurético de alça'),
(13, 'Amoxicilina', 13, 'Antibiótico (penicilina)'),
(14, 'Azitromicina', 14, 'Antibiótico (macrolídeo)'),
(15, 'Varfarina sódica', 15, 'Anticoagulante oral'),
(16, 'Nimesulida', 16, 'Anti-inflamatório não esteroidal (AINE)'),
(17, 'Simeticona', 17, 'Antiflatulento'),
(18, 'Tadalafila', 18, 'Inibidor da fosfodiesterase-5'),
(19, 'Cloreto de sódio', 19, 'Eletrólito e reposição hidroeletrolítica'),
(20, 'Espironolactona', 20, 'Diurético poupador de potássio'),
(21, 'Sertralina', 21, 'Antidepressivo (ISRS)'),
(22, 'Digoxina', 22, 'Glicosídeo cardíaco'),
(23, 'Morfina', 23, 'Analgésico opioide'),
(24, 'Lorazepam', 24, 'Benzodiazepínico'),
(25, 'Aspirina', 1, 'Antiagregante plaquetário e analgésico'),
(26, 'Cozaar', 2, 'Anti-hipertensivo (BRA)'),
(27, 'Novalgina', 3, 'Analgésico e antitérmico'),
(28, 'Advil', 4, 'Anti-inflamatório não esteroidal (AINE)'),
(29, 'Alivium', 4, 'Anti-inflamatório não esteroidal (AINE)'),
(30, 'Tylenol', 5, 'Analgésico e antitérmico'),
(31, 'Losec', 6, 'Inibidor da bomba de prótons'),
(32, 'Glifage', 7, 'Antidiabético (biguanida)'),
(33, 'Zocor', 8, 'Hipolipemiante (estatina)'),
(34, 'Atenol', 9, 'Betabloqueador'),
(35, 'Renitec', 10, 'Anti-hipertensivo (IECA)'),
(36, 'Clorana', 11, 'Diurético tiazídico'),
(37, 'Lasix', 12, 'Diurético de alça'),
(38, 'Amoxil', 13, 'Antibiótico (penicilina)'),
(39, 'Zitromax', 14, 'Antibiótico (macrolídeo)'),
(40, 'Marevan', 15, 'Anticoagulante oral'),
(41, 'Nisulid', 16, 'Anti-inflamatório não esteroidal (AINE)'),
(42, 'Luftal', 17, 'Antiflatulento'),
(43, 'Cialis', 18, 'Inibidor da fosfodiesterase-5'),
(44, 'Soro fisiológico 0,9%', 19, 'Eletrólito e reposição hidroeletrolítica'),
(45, 'Aldactone', 20, 'Diurético poupador de potássio'),
(46, 'Zoloft', 21, 'Antidepressivo (ISRS)'),
(47, 'Dimorf', 23, 'Analgésico opioide'),
(48, 'Lorax', 24, 'Benzodiazepínico');

-- ---------------- Interações ----------------
INSERT INTO INTERACOES (principio_a, principio_b, gravidade, descricao) VALUES
(1, 2, 'Moderada', 'Pode reduzir o efeito anti-hipertensivo e afetar a função renal, principalmente com uso frequente ou crônico; risco maior com diurético, em idosos ou com doença renal prévia. Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose ou monitorar mais. Procurar atendimento se houver sinais de lesão renal: náusea, vômito, perda de apetite, alteração da urina, ganho ou perda súbita de peso, retenção de líquidos, inchaço, falta de ar, cãibras, cansaço, fraqueza, tontura, confusão ou arritmia.'),
(1, 3, 'Moderada', 'A dipirona pode reduzir o efeito do ácido acetilsalicílico sobre a agregação plaquetária. Recomendação: usar a combinação com cautela em pacientes que tomam ácido acetilsalicílico em dose baixa para cardioproteção.'),
(1, 4, 'Moderada', 'O uso frequente de ibuprofeno pode reduzir o efeito do ácido acetilsalicílico na prevenção de infarto e AVC; a combinação também aumenta o risco de úlcera e sangramento gastrointestinal. Recomendação: Conversar com o médico antes de associar; pode ser necessário ajustar a dose ou monitorar. Procurar atendimento se houver dor abdominal intensa, vômito (principalmente com sangue), fezes escuras, tontura súbita ou perda de apetite.'),
(1, 6, 'Leve', 'Inibidores de bomba de prótons podem diminuir a biodisponibilidade oral da aspirina (dados conflitantes) e, em formulações com revestimento entérico, podem acelerar a liberação do salicilato; em teoria, pode aumentar efeitos adversos gástricos. Significado clínico desconhecido. Recomendação: A fonte não descreve conduta específica; a relevância clínica é incerta.'),
(1, 9, 'Leve', 'Doses altas de salicilatos podem reduzir o efeito anti-hipertensivo de betabloqueadores; aspirina em dose baixa parece não afetar a pressão. Dados conflitantes. Recomendação: Monitorar a resposta anti-hipertensiva quando o salicilato for iniciado, suspenso ou tiver a dose alterada.'),
(1, 10, 'Moderada', 'Associação que exige atenção à pressão arterial e à função renal (a fonte não detalha o mecanismo). Recomendação: Avisar o médico antes de usar juntos; podem ser necessários ajuste de dose ou exames especiais; verificar a pressão arterial e, se necessário, monitorar a função renal.'),
(1, 11, 'Moderada', 'Pode reduzir o efeito anti-hipertensivo do diurético, principalmente com uso frequente ou regular do AINE ou da aspirina (por exemplo, em artrite ou dor crônica). Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose e monitorar a pressão arterial e a função renal; evitar desidratação.'),
(1, 12, 'Moderada', 'Pode reduzir o efeito anti-hipertensivo do diurético, principalmente com uso frequente ou regular do AINE ou da aspirina (por exemplo, em artrite ou dor crônica). Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose e monitorar a pressão arterial e a função renal; evitar desidratação.'),
(1, 15, 'Moderada', 'Aumenta a facilidade de sangramento. Recomendação: Pode ser necessário ajustar a dose conforme o tempo de protrombina ou INR; procurar atendimento se houver sangramento ou hematomas incomuns, sangue na urina ou nas fezes, fezes escuras, vômito com sangue, dor de cabeça intensa, tontura ou fraqueza.'),
(1, 16, 'Moderada', 'A administração conjunta de nimesulida com ácido acetilsalicílico pode causar efeitos aditivos, inclusive no trato gastrointestinal. Recomendação: evitar usar mais de um anti-inflamatório ao mesmo tempo e acompanhar sinais de sangramento ou irritação gástrica.'),
(1, 20, 'Leve', 'Alguns salicilatos podem prejudicar a secreção tubular da canrenona (metabólito ativo da espironolactona), reduzindo o efeito natriurético. Recomendação: Se a diurese for inadequada, considerar suspender o salicilato ou aumentar a dose de espironolactona, com atenção ao potássio sérico.'),
(1, 21, 'Moderada', 'Aumenta o risco de sangramento; mais provável em idosos ou pessoas com doença renal ou hepática. Recomendação: Conversar com o médico; procurar atendimento imediato se houver sangramento ou hematomas incomuns, fezes escuras, vômito com sangue, tontura, dor de cabeça intensa ou fraqueza.'),
(1, 22, 'Moderada', 'A associação pode aumentar os níveis de digoxina. Recomendação: Avisar o médico antes de usar juntos; podem ser necessários ajuste de dose ou exames especiais. Atenção a náusea, perda de apetite, alterações visuais, pulso lento e batimentos irregulares.'),
(2, 4, 'Moderada', 'Pode reduzir o efeito anti-hipertensivo e afetar a função renal, principalmente com uso frequente ou crônico; risco maior com diurético, em idosos ou com doença renal prévia. Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose ou monitorar mais. Procurar atendimento se houver sinais de lesão renal: náusea, vômito, perda de apetite, alteração da urina, ganho ou perda súbita de peso, retenção de líquidos, inchaço, falta de ar, cãibras, cansaço, fraqueza, tontura, confusão ou arritmia.'),
(2, 10, 'Grave', 'Aumenta o risco de hipotensão, piora da função renal e hipercalemia (potássio alto), que em casos graves pode causar insuficiência renal, paralisia muscular, arritmia e parada cardíaca. Risco maior em idosos, desidratados e pessoas com doença renal, diabetes ou insuficiência cardíaca avançada; uso regular de AINEs também aumenta o risco. Recomendação: Manter boa hidratação, avaliar com o médico a necessidade de limitar alimentos ricos em potássio (tomate, banana, batata, mamão, substitutos do sal com potássio) e monitorar potássio e função renal. Procurar atendimento se houver náusea, vômito, fraqueza, confusão, formigamento ou batimentos lentos ou irregulares.'),
(2, 18, 'Leve', 'Em teoria, inibidores da PDE5 podem potencializar o efeito hipotensor de anti-hipertensivos; porém estudos com tadalafila não mostraram interação clinicamente significativa com várias classes de anti-hipertensivos, e a queda de pressão, quando ocorre, costuma ser pequena e pouco relevante. Recomendação: Orientar o paciente a procurar o médico se houver sintomas de hipotensão, como tontura, sensação de desmaio ou desmaio.'),
(2, 20, 'Moderada', 'Pode aumentar o potássio no sangue (hipercalemia), com risco de insuficiência renal, paralisia muscular, arritmia e parada cardíaca em casos graves. Mais provável em idosos, desidratados e pessoas com doença renal, diabetes ou insuficiência cardíaca avançada. Recomendação: Manter hidratação adequada, avaliar limitar alimentos ricos em potássio e substitutos do sal com potássio; pode ser necessário ajustar a dose ou monitorar mais. Procurar atendimento se houver náusea, vômito, fraqueza, confusão, formigamento ou batimentos lentos ou irregulares.'),
(2, 23, 'Moderada', 'Efeito aditivo na redução da pressão arterial. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início do tratamento, após mudança de dose ou ao reiniciar; avisar o médico e buscar ajuda urgente se houver desmaio ou tontura intensa. Evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente e levantar-se devagar.'),
(2, 24, 'Moderada', 'Efeito aditivo na redução da pressão arterial. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início do tratamento, após mudança de dose ou ao reiniciar; avisar o médico e buscar ajuda urgente se houver desmaio ou tontura intensa. Evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente e levantar-se devagar.'),
(4, 5, 'Moderada', 'A fonte indica que ambos os medicamentos podem afetar o fígado e a combinação pode aumentar o risco de lesão hepática. Recomendação: Conversar com o médico antes de usar juntos, principalmente se houver outros fatores de risco hepático; não exceder a dose recomendada de paracetamol nem usar mais de um medicamento com paracetamol ao mesmo tempo; contatar o médico se houver aumento de efeitos adversos.'),
(4, 7, 'Moderada', 'AINEs podem aumentar o risco de acidose láctica com a metformina (rara, mas grave e potencialmente fatal), mais provável em doença renal ou hepática, insuficiência cardíaca descompensada, desidratação ou excesso de álcool. Recomendação: Conversar com o médico; ele pode optar por alternativa ou ajustar a dose e o monitoramento. Procurar atendimento imediato se houver cansaço, fraqueza, dor muscular, sonolência crescente, dor abdominal, batimentos rápidos ou irregulares, dificuldade para respirar ou calafrios.'),
(4, 9, 'Moderada', 'Pode reduzir o efeito anti-hipertensivo do atenolol, principalmente com uso frequente ou regular do ibuprofeno (por exemplo, em artrite ou dor crônica). Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose e monitorar a pressão arterial.'),
(4, 10, 'Moderada', 'Pode reduzir o efeito anti-hipertensivo e afetar a função renal, principalmente com uso frequente ou crônico; risco maior com diurético, em idosos ou com doença renal prévia. Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose ou monitorar mais. Procurar atendimento se houver sinais de lesão renal: náusea, vômito, perda de apetite, alteração da urina, ganho ou perda súbita de peso, retenção de líquidos, inchaço, falta de ar, cãibras, cansaço, fraqueza, tontura, confusão ou arritmia.'),
(4, 11, 'Moderada', 'Pode reduzir o efeito anti-hipertensivo do diurético, principalmente com uso frequente ou regular do AINE ou da aspirina (por exemplo, em artrite ou dor crônica). Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose e monitorar a pressão arterial e a função renal; evitar desidratação.'),
(4, 12, 'Moderada', 'Pode reduzir o efeito anti-hipertensivo do diurético, principalmente com uso frequente ou regular do AINE ou da aspirina (por exemplo, em artrite ou dor crônica). Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose e monitorar a pressão arterial e a função renal; evitar desidratação.'),
(4, 15, 'Grave', 'Aumenta o risco de complicações hemorrágicas graves, principalmente no trato gastrointestinal. Recomendação: Considerar alternativa sem interação ou ajuste de dose com monitoramento mais frequente do INR; procurar atendimento se houver sangramento ou hematomas incomuns, sangue na urina ou nas fezes, fezes escuras, vômito com sangue, dor de cabeça intensa, tontura ou fraqueza.'),
(4, 16, 'Moderada', 'A associação de nimesulida com outros anti-inflamatórios não esteroidais pode somar efeitos, incluindo os adversos, principalmente gastrointestinais. Recomendação: evitar o uso de mais de um AINE durante o tratamento.'),
(4, 20, 'Moderada', 'Pode reduzir o efeito anti-hipertensivo do diurético, principalmente com uso frequente ou regular do AINE ou da aspirina (por exemplo, em artrite ou dor crônica). Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose e monitorar a pressão arterial e a função renal; evitar desidratação.'),
(4, 21, 'Moderada', 'Aumenta o risco de sangramento; mais provável em idosos ou pessoas com doença renal ou hepática. Recomendação: Conversar com o médico; procurar atendimento imediato se houver sangramento ou hematomas incomuns, fezes escuras, vômito com sangue, tontura, dor de cabeça intensa ou fraqueza.'),
(4, 22, 'Moderada', 'A associação pode aumentar os níveis de digoxina. Recomendação: Avisar o médico antes de usar juntos; podem ser necessários ajuste de dose ou exames especiais. Atenção a náusea, perda de apetite, alterações visuais, pulso lento e batimentos irregulares.'),
(5, 7, 'Moderada', 'A fonte indica que ambos os medicamentos podem afetar o fígado e a combinação pode aumentar o risco de lesão hepática. Recomendação: Conversar com o médico antes de usar juntos, principalmente se houver outros fatores de risco hepático; não exceder a dose recomendada de paracetamol nem usar mais de um medicamento com paracetamol ao mesmo tempo; contatar o médico se houver aumento de efeitos adversos.'),
(5, 8, 'Moderada', 'A fonte indica que ambos os medicamentos podem afetar o fígado e a combinação pode aumentar o risco de lesão hepática. Recomendação: Conversar com o médico antes de usar juntos, principalmente se houver outros fatores de risco hepático; não exceder a dose recomendada de paracetamol nem usar mais de um medicamento com paracetamol ao mesmo tempo; contatar o médico se houver aumento de efeitos adversos.'),
(5, 10, 'Moderada', 'A fonte indica que ambos os medicamentos podem afetar o fígado e a combinação pode aumentar o risco de lesão hepática. Recomendação: Conversar com o médico antes de usar juntos, principalmente se houver outros fatores de risco hepático; não exceder a dose recomendada de paracetamol nem usar mais de um medicamento com paracetamol ao mesmo tempo; contatar o médico se houver aumento de efeitos adversos.'),
(5, 14, 'Moderada', 'A fonte indica que ambos os medicamentos podem afetar o fígado e a combinação pode aumentar o risco de lesão hepática. Recomendação: Conversar com o médico antes de usar juntos, principalmente se houver outros fatores de risco hepático; não exceder a dose recomendada de paracetamol nem usar mais de um medicamento com paracetamol ao mesmo tempo; contatar o médico se houver aumento de efeitos adversos.'),
(5, 15, 'Moderada', 'Geralmente considerado seguro, mas o risco de sangramento pode aumentar com doses altas de paracetamol (segundo a fonte, acima de 1300 mg/dia) por mais de alguns dias, principalmente em idosos, em quem bebe álcool com frequência ou tem má nutrição. Recomendação: Pode ser necessário ajustar a dose ou monitorar o INR com mais frequência; conferir os ingredientes de outros medicamentos para evitar excesso de paracetamol; procurar atendimento se houver sangramento ou hematomas incomuns, sangue na urina ou nas fezes, fezes escuras, vômito com sangue, dor de cabeça intensa, tontura ou fraqueza.'),
(5, 23, 'Leve', 'Opioides podem retardar e diminuir a absorção gastrointestinal do paracetamol; o impacto clínico é mínimo. Recomendação: Em geral não exige ajuste de dose.'),
(6, 8, 'Moderada', 'O omeprazol pode aumentar os níveis e os efeitos da sinvastatina, com risco de lesão hepática e rabdomiólise (destruição do tecido muscular), que pode causar lesão renal e até morte. Recomendação: Pode ser necessário ajustar a dose, monitorar mais ou trocar por alternativa. Avisar imediatamente se houver dor, sensibilidade ou fraqueza muscular inexplicada, febre, urina escura, pele ou olhos amarelados ou outros sinais de dano hepático.'),
(6, 11, 'Moderada', 'O uso crônico de inibidores de bomba de prótons pode causar hipomagnesemia (magnésio baixo) e o risco aumenta com medicamentos que também a causam; em casos graves pode haver arritmia, palpitações, espasmos, tremores e convulsões. Recomendação: Pode ser necessário ajustar a dose ou monitorar com mais frequência; usar omeprazol sem receita conforme a bula, sem exceder frequência ou duração.'),
(6, 12, 'Moderada', 'O uso crônico de inibidores de bomba de prótons pode causar hipomagnesemia (magnésio baixo) e o risco aumenta com medicamentos que também a causam; em casos graves pode haver arritmia, palpitações, espasmos, tremores e convulsões. Recomendação: Pode ser necessário ajustar a dose ou monitorar com mais frequência; usar omeprazol sem receita conforme a bula, sem exceder frequência ou duração.'),
(6, 15, 'Moderada', 'Pode aumentar o risco de sangramento, em casos raros. Recomendação: Pode ser necessário ajustar a dose ou monitorar TP/INR com mais frequência; procurar atendimento se houver sangramento ou hematomas incomuns, sangue na urina ou nas fezes, fezes escuras, vômito com sangue, dor de cabeça intensa, tontura ou fraqueza.'),
(6, 22, 'Moderada', 'Inibidores de bomba de prótons, como o omeprazol, podem aumentar os efeitos da digoxina (no curto prazo, elevam seus níveis). O uso prolongado pode causar hipomagnesemia, que aumenta a sensibilidade do coração à digoxina e pode causar toxicidade mesmo com níveis dentro da faixa. Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose ou monitorar mais. Procurar atendimento se houver sinais de excesso de digoxina (náusea, vômito, diarreia, perda de apetite, alterações visuais, arritmia) ou de hipomagnesemia (arritmia, palpitações, espasmos, tremores, convulsões). Usar omeprazol sem receita conforme a bula.'),
(7, 10, 'Moderada', 'Pode aumentar o efeito da metformina na redução da glicemia, podendo causar hipoglicemia. Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose e checar a glicemia com mais frequência. Sinais de hipoglicemia: dor de cabeça, fome, fraqueza, tontura, sonolência, nervosismo, suor, confusão, tremor.'),
(7, 11, 'Moderada', 'O diurético pode elevar a glicemia e atrapalhar o controle do diabetes e, por seu efeito renal, aumentar o risco de acidose láctica (rara, mas grave e potencialmente fatal), mais provável em doença renal ou hepática, insuficiência cardíaca descompensada, desidratação ou excesso de álcool. Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose e monitorar a glicemia. Procurar atendimento imediato se houver cansaço, fraqueza, dor muscular, sonolência crescente, dor abdominal, batimentos rápidos ou irregulares, dificuldade para respirar ou calafrios.'),
(7, 12, 'Moderada', 'Pode aumentar os efeitos da metformina, com risco de acidose láctica, condição potencialmente fatal (fraqueza, sonolência crescente, pulso lento, dor muscular, falta de ar, dor abdominal, tontura, desmaio). Recomendação: Conversar com o médico; pode ser necessário ajustar a dose e checar a glicemia com mais frequência.'),
(7, 15, 'Moderada', 'Pode reduzir o efeito da varfarina. Recomendação: Consultar o médico antes de usar juntos; pode ser necessário ajustar a dose e testar TP/INR. Procurar atendimento se houver sinais de coágulo: dor no peito, falta de ar, perda súbita de visão, dor, vermelhidão ou inchaço em membro.'),
(7, 20, 'Moderada', 'O diurético pode elevar a glicemia e atrapalhar o controle do diabetes e, por seu efeito renal, aumentar o risco de acidose láctica (rara, mas grave e potencialmente fatal), mais provável em doença renal ou hepática, insuficiência cardíaca descompensada, desidratação ou excesso de álcool. Recomendação: Conversar com o médico antes de usar juntos; pode ser necessário ajustar a dose e monitorar a glicemia. Procurar atendimento imediato se houver cansaço, fraqueza, dor muscular, sonolência crescente, dor abdominal, batimentos rápidos ou irregulares, dificuldade para respirar ou calafrios.'),
(7, 22, 'Moderada', 'Pode aumentar os efeitos da metformina, com risco de acidose láctica, condição potencialmente fatal (fraqueza, sonolência crescente, pulso lento, dor muscular, falta de ar, dor abdominal, tontura, desmaio). Recomendação: Conversar com o médico; pode ser necessário ajustar a dose e checar a glicemia com mais frequência.'),
(7, 23, 'Moderada', 'Pode aumentar os efeitos da metformina, com risco de acidose láctica, condição potencialmente fatal (fraqueza, sonolência crescente, pulso lento, dor muscular, falta de ar, dor abdominal, tontura, desmaio). Recomendação: Conversar com o médico; pode ser necessário ajustar a dose e checar a glicemia com mais frequência.'),
(8, 14, 'Moderada', 'Aumenta o risco de efeito adverso muscular perigoso. Recomendação: Pode ser necessário ajustar a dose ou fazer exames de controle. Procurar o médico se houver dor, sensibilidade ou fraqueza muscular, principalmente com urina escura.'),
(8, 15, 'Leve', 'A sinvastatina pode aumentar levemente a resposta anticoagulante da varfarina; foi relatado um caso de rabdomiólise e insuficiência renal aguda reversíveis após iniciar varfarina em paciente estável com sinvastatina. Significado clínico não estabelecido. Recomendação: Monitorar a resposta à varfarina; orientar o paciente a relatar sinais de sangramento.'),
(8, 23, 'Moderada', 'O outro medicamento pode aumentar os níveis e os efeitos da morfina, com risco de depressão respiratória, sedação profunda, coma e até morte. Recomendação: Considerar alternativa sem interação ou ajuste de dose com monitoramento; evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente; contatar o médico se houver piora ou aumento de efeitos adversos.'),
(9, 11, 'Moderada', 'Pode reduzir a pressão arterial e a frequência cardíaca, causando tontura, fraqueza, desmaio, batimentos rápidos ou irregulares e perda do controle da glicemia. Recomendação: Informar o médico se houver esses sintomas; pode ser necessário ajustar a dose ou medir a pressão com mais frequência.'),
(9, 12, 'Moderada', 'Pode reduzir a pressão arterial e a frequência cardíaca, causando tontura, fraqueza, desmaio, batimentos rápidos ou irregulares e perda do controle da glicemia. Recomendação: Informar o médico se houver esses sintomas; pode ser necessário ajustar a dose ou medir a pressão com mais frequência.'),
(9, 18, 'Leve', 'Em teoria, inibidores da PDE5 podem potencializar o efeito hipotensor de anti-hipertensivos; porém estudos com tadalafila não mostraram interação clinicamente significativa com várias classes de anti-hipertensivos, e a queda de pressão, quando ocorre, costuma ser pequena e pouco relevante. Recomendação: Orientar o paciente a procurar o médico se houver sintomas de hipotensão, como tontura, sensação de desmaio ou desmaio.'),
(9, 20, 'Moderada', 'Pode reduzir a pressão arterial e a frequência cardíaca, causando tontura, fraqueza, desmaio, batimentos rápidos ou irregulares e perda do controle da glicemia. Recomendação: Informar o médico se houver esses sintomas; pode ser necessário ajustar a dose ou medir a pressão com mais frequência.'),
(9, 22, 'Moderada', 'Pode reduzir a frequência cardíaca e aumentar os efeitos adversos. Recomendação: Contatar o médico se houver náusea, vômito, diminuição do apetite, diarreia, confusão, convulsões, alterações visuais, fadiga ou batimentos irregulares, muito rápidos ou lentos; pode ser necessário ajustar a dose ou fazer exames.'),
(9, 23, 'Moderada', 'Efeito aditivo na redução da pressão arterial. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início do tratamento, após mudança de dose ou ao reiniciar; avisar o médico e buscar ajuda urgente se houver desmaio ou tontura intensa. Evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente e levantar-se devagar.'),
(9, 24, 'Moderada', 'Efeito aditivo na redução da pressão arterial. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início do tratamento, após mudança de dose ou ao reiniciar; avisar o médico e buscar ajuda urgente se houver desmaio ou tontura intensa. Evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente e levantar-se devagar.'),
(10, 11, 'Moderada', 'Embora frequentemente combinados, os efeitos de redução da pressão arterial são aditivos. Recomendação: Pode ser necessário ajustar a dose ou fazer exames; contatar o médico se houver redução da frequência cardíaca, tontura, desmaio ou dor de cabeça.'),
(10, 12, 'Moderada', 'Embora frequentemente combinados, os efeitos de redução da pressão arterial são aditivos. Recomendação: Pode ser necessário ajustar a dose ou fazer exames; contatar o médico se houver redução da frequência cardíaca, tontura, desmaio ou dor de cabeça.'),
(10, 18, 'Leve', 'Em teoria, inibidores da PDE5 podem potencializar o efeito hipotensor de anti-hipertensivos; porém estudos com tadalafila não mostraram interação clinicamente significativa com várias classes de anti-hipertensivos, e a queda de pressão, quando ocorre, costuma ser pequena e pouco relevante. Recomendação: Orientar o paciente a procurar o médico se houver sintomas de hipotensão, como tontura, sensação de desmaio ou desmaio.'),
(10, 20, 'Moderada', 'Pode aumentar o potássio no sangue (hipercalemia), principalmente em desidratados, idosos e pessoas com doença renal, diabetes ou insuficiência cardíaca. Recomendação: Pode ser necessário ajustar a dose ou fazer exames de controle. Atenção a fraqueza, confusão, dormência ou formigamento e batimentos irregulares.'),
(10, 22, 'Moderada', 'O outro medicamento pode aumentar os níveis e os efeitos da digoxina. Recomendação: Pode ser necessário ajustar a dose ou monitorar mais; contatar o médico se houver náusea, vômito, diarreia, perda de apetite, alterações visuais ou batimentos rápidos, lentos ou irregulares (sinais de excesso de digoxina).'),
(10, 23, 'Moderada', 'Efeito aditivo na redução da pressão arterial. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início do tratamento, após mudança de dose ou ao reiniciar; avisar o médico e buscar ajuda urgente se houver desmaio ou tontura intensa. Evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente e levantar-se devagar.'),
(10, 24, 'Moderada', 'Efeito aditivo na redução da pressão arterial. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início do tratamento, após mudança de dose ou ao reiniciar; avisar o médico e buscar ajuda urgente se houver desmaio ou tontura intensa. Evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente e levantar-se devagar.'),
(11, 12, 'Moderada', 'A combinação pode reduzir os níveis de minerais como potássio, magnésio e sódio. Recomendação: Avisar o médico antes de usar juntos; podem ser necessários ajuste de dose ou exames; monitorar pressão e função renal regularmente. Procurar o médico se houver tontura, boca seca, sede, cansaço, cãibras, taquicardia, diurese reduzida ou sensação de desmaio.'),
(11, 15, 'Leve', 'Diuréticos tiazídicos podem reduzir o volume intravascular, aumentando fatores de coagulação e diminuindo o efeito anticoagulante; os efeitos podem não ser clinicamente significativos. Recomendação: Monitorar parâmetros de coagulação na fase inicial da associação; orientar a relatar sinais de coágulo (dor no peito, falta de ar, perda súbita de visão, dor, vermelhidão ou inchaço em membro).'),
(11, 16, 'Moderada', 'A nimesulida pode diminuir o efeito diurético e anti-hipertensivo da hidroclorotiazida. Recomendação: monitorar a pressão arterial e a função renal, principalmente em pacientes renais ou cardíacos.'),
(11, 18, 'Leve', 'Em teoria, inibidores da PDE5 podem potencializar o efeito hipotensor de anti-hipertensivos; porém estudos com tadalafila não mostraram interação clinicamente significativa com várias classes de anti-hipertensivos, e a queda de pressão, quando ocorre, costuma ser pequena e pouco relevante. Recomendação: Orientar o paciente a procurar o médico se houver sintomas de hipotensão, como tontura, sensação de desmaio ou desmaio.'),
(11, 21, 'Moderada', 'A sertralina pode causar hiponatremia (sódio baixo) e o outro medicamento aumenta esse risco; casos graves podem levar a alucinação, desmaio, convulsão, coma e morte. A sertralina também pode afetar a pressão arterial e a frequência cardíaca. Recomendação: Procurar atendimento se houver náusea, vômito, dor de cabeça, letargia, irritabilidade, dificuldade de concentração, confusão, espasmos musculares ou fraqueza. Pode ser necessário ajustar a dose e monitorar pressão e pulso; levantar-se devagar; avisar o médico se houver tontura, desmaio ou taquicardia.'),
(11, 22, 'Moderada', 'Costumam ser usados juntos, mas podem exigir avaliação mais frequente dos níveis de digoxina, potássio e magnésio. Recomendação: Podem ser necessários ajuste de dose ou exames especiais. Avisar o médico se houver fraqueza, cansaço, dores ou cãibras musculares, náusea, perda de apetite, problemas visuais ou batimentos irregulares.'),
(11, 23, 'Moderada', 'Efeito aditivo na redução da pressão arterial; a morfina também pode reduzir a eficácia do diurético. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início, após aumento de dose ou ao reiniciar; avisar o médico se persistirem após alguns dias; pode ser necessário ajustar a dose. Evitar dirigir ou operar máquinas e levantar-se devagar.'),
(11, 24, 'Moderada', 'Efeito aditivo na redução da pressão arterial. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início do tratamento, após mudança de dose ou ao reiniciar; avisar o médico e buscar ajuda urgente se houver desmaio ou tontura intensa. Evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente e levantar-se devagar.'),
(12, 16, 'Moderada', 'A nimesulida pode antagonizar o efeito dos diuréticos, em especial da furosemida, reduzindo a resposta diurética. Recomendação: usar com precaução em pacientes renais ou cardíacos e monitorar a resposta ao diurético.'),
(12, 18, 'Leve', 'Em teoria, inibidores da PDE5 podem potencializar o efeito hipotensor de anti-hipertensivos; porém estudos com tadalafila não mostraram interação clinicamente significativa com várias classes de anti-hipertensivos, e a queda de pressão, quando ocorre, costuma ser pequena e pouco relevante. Recomendação: Orientar o paciente a procurar o médico se houver sintomas de hipotensão, como tontura, sensação de desmaio ou desmaio.'),
(12, 21, 'Moderada', 'A sertralina pode causar hiponatremia (sódio baixo) e o outro medicamento aumenta esse risco; casos graves podem levar a alucinação, desmaio, convulsão, coma e morte. A sertralina também pode afetar a pressão arterial e a frequência cardíaca. Recomendação: Procurar atendimento se houver náusea, vômito, dor de cabeça, letargia, irritabilidade, dificuldade de concentração, confusão, espasmos musculares ou fraqueza. Pode ser necessário ajustar a dose e monitorar pressão e pulso; levantar-se devagar; avisar o médico se houver tontura, desmaio ou taquicardia.'),
(12, 22, 'Moderada', 'Costumam ser usados juntos, mas podem exigir avaliação mais frequente dos níveis de digoxina, potássio e magnésio. Recomendação: Podem ser necessários ajuste de dose ou exames especiais. Avisar o médico se houver fraqueza, cansaço, dores ou cãibras musculares, náusea, perda de apetite, problemas visuais ou batimentos irregulares.'),
(12, 23, 'Moderada', 'Efeito aditivo na redução da pressão arterial; a morfina também pode reduzir a eficácia do diurético. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início, após aumento de dose ou ao reiniciar; avisar o médico se persistirem após alguns dias; pode ser necessário ajustar a dose. Evitar dirigir ou operar máquinas e levantar-se devagar.'),
(12, 24, 'Moderada', 'Efeito aditivo na redução da pressão arterial. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início do tratamento, após mudança de dose ou ao reiniciar; avisar o médico e buscar ajuda urgente se houver desmaio ou tontura intensa. Evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente e levantar-se devagar.'),
(13, 14, 'Leve', 'Dados in vitro conflitantes (sinergia ou antagonismo) entre macrolídeos e penicilinas; quando associados, nenhum dos dois tem eficácia terapêutica previsível. Recomendação: Além de acompanhar a eficácia do tratamento antibiótico, não parecem necessárias precauções especiais.'),
(13, 15, 'Moderada', 'Pode aumentar o risco de sangramento, principalmente em idosos ou pessoas com insuficiência renal ou hepática. Recomendação: Pode ser necessário monitorar TP/INR com mais frequência; procurar atendimento se houver sangramento ou hematomas incomuns, sangue na urina ou nas fezes, fezes escuras, vômito com sangue, dor de cabeça intensa, tontura ou fraqueza.'),
(14, 15, 'Moderada', 'Aumenta a facilidade de sangramento. Recomendação: Pode ser necessário ajustar a dose conforme o tempo de protrombina ou INR; procurar atendimento se houver sangramento ou hematomas incomuns, sangue na urina ou nas fezes, fezes escuras, vômito com sangue, dor de cabeça intensa, tontura ou fraqueza.'),
(14, 21, 'Moderada', 'Aumenta o risco de arritmia cardíaca potencialmente grave, embora rara; mais suscetíveis pessoas com síndrome do QT longo congênita, outras doenças cardíacas, alterações de condução ou distúrbios eletrolíticos. Recomendação: Conversar com o médico; procurar atendimento imediato se houver tontura súbita, desmaio, falta de ar ou palpitações durante o tratamento.'),
(14, 22, 'Moderada', 'A associação pode aumentar os níveis e os efeitos da digoxina. Recomendação: Conversar com o médico; pode haver alternativa sem interação ou necessidade de ajuste de dose e monitoramento. contatar o médico se houver náusea, vômito, diarreia, perda de apetite, alterações visuais ou batimentos rápidos, lentos ou irregulares (sinais de excesso de digoxina).'),
(14, 23, 'Moderada', 'O outro medicamento pode aumentar os níveis e os efeitos da morfina, com risco de depressão respiratória, sedação profunda, coma e até morte. Recomendação: Considerar alternativa sem interação ou ajuste de dose com monitoramento; evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente; contatar o médico se houver piora ou aumento de efeitos adversos.'),
(15, 16, 'Moderada', 'A administração de nimesulida com anticoagulantes como a varfarina pode causar efeitos aditivos e aumentar o risco de sangramento, inclusive gastrointestinal. Recomendação: se a associação for necessária, monitorar cuidadosamente a coagulação (INR) e orientar o paciente a relatar sangramentos.'),
(15, 18, 'Moderada', 'A tadalafila pode aumentar os níveis de varfarina. Recomendação: Pode ser necessário ajustar a dose e testar TP/INR com mais frequência ao iniciar a tadalafila; procurar atendimento se houver sangramento ou hematomas incomuns, sangue na urina ou nas fezes, fezes escuras, vômito com sangue, dor de cabeça intensa, tontura ou fraqueza.'),
(15, 20, 'Leve', 'A espironolactona pode causar diurese e hemoconcentração de fatores de coagulação, podendo reduzir o efeito de alguns anticoagulantes (dados para varfarina). Recomendação: Monitorar INR ou TP; a dose do anticoagulante oral pode precisar ser aumentada.'),
(15, 21, 'Moderada', 'Aumenta o risco de sangramento; mais provável em idosos ou pessoas com doença renal ou hepática. Recomendação: Conversar com o médico; procurar atendimento imediato se houver sangramento ou hematomas incomuns, fezes escuras, vômito com sangue, tontura, dor de cabeça intensa ou fraqueza.'),
(18, 20, 'Leve', 'Em teoria, inibidores da PDE5 podem potencializar o efeito hipotensor de anti-hipertensivos; porém estudos com tadalafila não mostraram interação clinicamente significativa com várias classes de anti-hipertensivos, e a queda de pressão, quando ocorre, costuma ser pequena e pouco relevante. Recomendação: Orientar o paciente a procurar o médico se houver sintomas de hipotensão, como tontura, sensação de desmaio ou desmaio.'),
(20, 21, 'Moderada', 'A sertralina pode causar hiponatremia (sódio baixo) e o outro medicamento aumenta esse risco; casos graves podem levar a alucinação, desmaio, convulsão, coma e morte. A sertralina também pode afetar a pressão arterial e a frequência cardíaca. Recomendação: Procurar atendimento se houver náusea, vômito, dor de cabeça, letargia, irritabilidade, dificuldade de concentração, confusão, espasmos musculares ou fraqueza. Pode ser necessário ajustar a dose e monitorar pressão e pulso; levantar-se devagar; avisar o médico se houver tontura, desmaio ou taquicardia.'),
(20, 22, 'Moderada', 'A espironolactona pode aumentar de forma significativa os níveis e os efeitos da digoxina, com risco de intoxicação digitálica. Recomendação: Pode ser necessário ajustar a dose ou monitorar com mais frequência. Atenção a náusea, vômito, diarreia persistente, confusão, fraqueza, alterações visuais (visão turva, halos, visão esverdeada ou amarelada) e batimentos rápidos, lentos ou irregulares.'),
(20, 23, 'Moderada', 'Efeito aditivo na redução da pressão arterial; a morfina também pode reduzir a eficácia do diurético. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início, após aumento de dose ou ao reiniciar; avisar o médico se persistirem após alguns dias; pode ser necessário ajustar a dose. Evitar dirigir ou operar máquinas e levantar-se devagar.'),
(20, 24, 'Moderada', 'Efeito aditivo na redução da pressão arterial. Recomendação: Dor de cabeça, tontura, desmaio ou alteração do pulso são mais prováveis no início do tratamento, após mudança de dose ou ao reiniciar; avisar o médico e buscar ajuda urgente se houver desmaio ou tontura intensa. Evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente e levantar-se devagar.'),
(21, 23, 'Moderada', 'Aumenta o risco de síndrome serotoninérgica (rara e grave: confusão, alucinações, convulsões, oscilações de pressão, taquicardia, febre, suor, tremores, rigidez muscular, náusea, vômito, diarreia; casos graves podem levar a coma e morte). Também pode aumentar tontura, sonolência e dificuldade de concentração. Recomendação: Contatar o médico imediatamente se surgirem esses sintomas; evitar ou limitar álcool; evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente.'),
(21, 24, 'Moderada', 'Pode aumentar efeitos como tontura, sonolência, confusão e dificuldade de concentração; idosos podem ter prejuízo de raciocínio, julgamento e coordenação motora. Recomendação: Evitar ou limitar álcool; evitar dirigir ou operar máquinas até saber como os medicamentos afetam o paciente.'),
(22, 24, 'Moderada', 'O outro medicamento pode aumentar os níveis e os efeitos da digoxina. Recomendação: Pode ser necessário ajustar a dose ou monitorar mais; contatar o médico se houver náusea, vômito, diarreia, perda de apetite, alterações visuais ou batimentos rápidos, lentos ou irregulares (sinais de excesso de digoxina).'),
(23, 24, 'Moderada', 'A associação de opioides com outros depressores do sistema nervoso central pode causar sedação profunda, depressão respiratória, coma e até morte. Recomendação: Considerar alternativa ou ajuste de dose com monitoramento; não consumir álcool nem se automedicar; não exceder dose, frequência e duração prescritas; evitar dirigir ou operar máquinas.');

-- ---------------- Conferência ----------------
-- SELECT COUNT(*) FROM PRINCIPIO_ATIVO;  -- 24
-- SELECT COUNT(*) FROM MEDICAMENTOS;     -- 48
-- SELECT COUNT(*) FROM INTERACOES;       -- 98
