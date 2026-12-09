# 💊 MedAlerta – Análise de Interações Medicamentosas

O **MedAlerta** é um aplicativo Android que tem como objetivo auxiliar na identificação de possíveis interações medicamentosas, especialmente em pacientes que utilizam múltiplos medicamentos. Integrado a uma API própria e a um banco de dados MySQL, o projeto busca facilitar o acesso a informações sobre medicamentos e seus possíveis riscos, contribuindo para o uso mais consciente e seguro.

## Funcionalidades desenvolvidas

- [x] Consulta e listagem de medicamentos cadastrados na API.
- [x] Pesquisa e seleção de medicamentos para análise.
- [x] Integração do aplicativo Android com a API própria.
- [x] Análise de combinações de medicamentos selecionados.
- [x] Identificação dos princípios ativos envolvidos nas interações.
- [x] Classificação das interações por gravidade:
  - 🟢 Leve;
  - 🟡 Moderada;
  - 🔴 Grave.
- [x] Apresentação da descrição das possíveis interações identificadas.
- [x] Exibição dos resultados da análise no aplicativo.

### Possibilidades futuras

- [ ] Ampliação e validação clínica da base de interações medicamentosas.
- [ ] Apresentação de recomendações clínicas fundamentadas em fontes confiáveis.
- [ ] Ampliação do banco de dados.
- [ ] Ampliação das informações sobre riscos e consequências das interações.

## Tecnologias utilizadas

### Aplicativo Android
- Java
- Android SDK
- XML para construção das interfaces
- Retrofit para comunicação com a API
- Gson para conversão de dados JSON

### Backend
- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- Maven

### Banco de dados e hospedagem
- MySQL
- Railway

## Estrutura do projeto

O repositório está organizado em três diretórios principais:

```text
MedAlerta/
├── android/       # Aplicativo Android
├── backend-api/   # API REST desenvolvida com Spring Boot
└── database/      # Scripts e arquivos relacionados ao banco de dados
```

## 🔗 API do MedAlerta

O aplicativo utiliza uma API REST própria, responsável por disponibilizar os medicamentos cadastrados e realizar a análise das interações, desenvolvido sem validação clínica da base de interações medicamentosas.

**URL base:**

```text
https://medalerta-production.up.railway.app/
```

### Endpoints disponíveis

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/medicamentos` | Lista os medicamentos cadastrados. |
| POST | `/api/interacoes/analisar` | Analisa possíveis interações entre os medicamentos selecionados. |

### Exemplo de requisição

Para analisar uma combinação de medicamentos:

```http
POST /api/interacoes/analisar
Content-Type: application/json
```

Corpo da requisição:

```json
{
  "medicamentosIds": [4, 5]
}
```

A resposta apresenta os princípios ativos envolvidos, a gravidade e a descrição da interação identificada.

## Como executar o projeto

### Aplicativo Android
Como baixar
O aplicativo está disponível para download na seção [Releases](../../releases) deste repositório.
1. Acesse a versão mais recente.
2. Baixe o arquivo APK disponibilizado.
3. Instale o aplicativo em seu dispositivo Android.


## ⚠️ Aviso importante ⚠️

O MedAlerta é um projeto acadêmico e uma ferramenta de apoio à consulta de possíveis interações medicamentosas. As informações apresentadas dependem dos dados cadastrados em sua base, que possui limitações e não deve ser considerada uma fonte clínica completa ou necessariamente validada.

O aplicativo **não substitui a avaliação de médicos, farmacêuticos ou outros profissionais habilitados**. Nenhuma decisão clínica deve ser tomada exclusivamente com base nos resultados apresentados.
