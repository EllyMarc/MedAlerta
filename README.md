<div align="center">
  <img src="assets/readme/logo-animated.gif" alt="MedAlerta — Análise de interações medicamentosas" width="780" />
  <h1>MedAlerta</h1>
  <p><strong>Análise de interações medicamentosas</strong></p>
  <p>Aplicativo Android · Ciência da Computação · Universidade Federal de Rondônia</p>
  <p>
    <a href="https://github.com/EllyMarc/MedAlerta/releases/download/v1.0.0/app-release.apk"><strong>Baixar APK</strong></a> &nbsp;·&nbsp;
    <a href="https://github.com/EllyMarc/MedAlerta/releases/tag/v1.0.0">Release v1.0.0</a> &nbsp;·&nbsp;
    <a href="https://www.figma.com/design/yQgs54PRyjuc5boaJOX15L/MedAlerta?node-id=2-136">Protótipo</a>
  </p>
  <p>
    <img alt="Android 7.0+" src="assets/readme/android.svg" />
    <img alt="API REST" src="assets/readme/api.svg" />
    <img alt="Projeto acadêmico" src="assets/readme/academic.svg" />
  </p>
  <p><sub><a href="assets/readme/banner.svg">Identidade visual estática</a></sub></p>
</div>

---

**[Visão geral](#visão-geral)** · [Aplicativo](#aplicativo) · [Arquitetura](#arquitetura) · [Tecnologias](#tecnologias) · [API](#api-rest) · [Execução](#instalação-e-execução) · [Equipe](#equipe)

## Visão geral

O **MedAlerta** é um aplicativo Android voltado à consulta de possíveis interações medicamentosas, especialmente no contexto da polifarmácia — o uso concomitante de múltiplos medicamentos. A solução permite pesquisar medicamentos de um catálogo, selecionar uma combinação e consultar interações registradas em uma base de dados própria.

Desenvolvido no contexto acadêmico da disciplina de Programação para Dispositivos Móveis da Universidade Federal de Rondônia (UNIR), o projeto integra uma interface móvel, uma API REST em Java e um banco de dados relacional MySQL. A versão `v1.0.0` representa a entrega do projeto em seu escopo acadêmico.

> **Atenção:** a base de interações possui limitações e não conta com validação clínica suficiente. O MedAlerta não substitui a avaliação de profissionais de saúde, nem deve orientar decisões clínicas isoladamente.

## Aplicativo

<div align="center">
  <img src="assets/readme/flow.svg" alt="Fluxo de utilização: início, seleção, análise e detalhes" width="900" />
</div>

O fluxo abaixo corresponde às quatro Activities registradas no manifesto da versão consolidada. Os links apontam para as representações originais do **protótipo Figma**, não para capturas do APK.

| Etapa | Implementação Android | Referência visual |
| --- | --- | --- |
| Início | `MainActivity` | [Tela inicial](https://www.figma.com/design/yQgs54PRyjuc5boaJOX15L/MedAlerta?node-id=2-151) |
| Nova análise | `NewAnalysisActivity` | [Seleção de medicamentos](https://www.figma.com/design/yQgs54PRyjuc5boaJOX15L/MedAlerta?node-id=2-274) |
| Resultados | `AnalysisResultsActivity` | [Resultados](https://www.figma.com/design/yQgs54PRyjuc5boaJOX15L/MedAlerta?node-id=2-324) |
| Detalhes | `InteractionDetailsActivity` | [Detalhes da interação](https://www.figma.com/design/yQgs54PRyjuc5boaJOX15L/MedAlerta?node-id=2-360) |

### Funcionalidades

- Consulta do catálogo de medicamentos por meio da API própria e pesquisa local sobre o catálogo carregado.
- Seleção e remoção de medicamentos, com validação da seleção antes da análise.
- Identificação dos princípios ativos associados aos medicamentos cadastrados.
- Análise das combinações selecionadas com base nos pares de princípios ativos registrados.
- Classificação das interações por gravidade, apresentação dos resultados e detalhamento das descrições disponíveis.
- Tratamento dos estados de carregamento, ausência de resultados, erro de conexão, falha do serviço e nova tentativa.

| Gravidade | Significado no aplicativo |
| --- | --- |
| <img src="assets/readme/severity-mild.svg" alt="Leve" /> | Interação cadastrada com classificação leve. |
| <img src="assets/readme/severity-moderate.svg" alt="Moderada" /> | Interação cadastrada com classificação moderada. |
| <img src="assets/readme/severity-severe.svg" alt="Grave" /> | Interação cadastrada com classificação grave. |

A classificação reflete os registros da base acadêmica; não constitui avaliação individualizada de risco. Uma lista vazia não garante ausência de interação.

## Arquitetura

<div align="center">
  <img src="assets/readme/architecture.svg" alt="Android com View Binding e Retrofit, API Spring Boot com controllers, services e repositories, persistência JPA e MySQL" width="920" />
</div>

O aplicativo consome a API REST por HTTPS, utilizando Retrofit e o conversor Gson. A API, configurada para hospedagem no Railway, expõe operações de consulta e análise; os serviços acessam os repositórios Spring Data JPA e o MySQL por meio de Hibernate.

Na análise, o backend recupera os medicamentos pelos IDs recebidos, identifica os respectivos princípios ativos e filtra os pares de interação cadastrados. A resposta reúne os nomes dos princípios ativos, a gravidade e a descrição de cada interação encontrada.

A base relacional contém as tabelas `PRINCIPIO_ATIVO`, `MEDICAMENTOS` e `INTERACOES`, com relacionamentos entre medicamentos e princípios ativos e restrições para os pares de interação. O fluxo principal integrado não depende dos dados demonstrativos ainda presentes na árvore Android.

## Tecnologias

| Camada | Tecnologias e versões declaradas |
| --- | --- |
| Android | Java (compatibilidade 11), Android SDK 37 (`compileSdk` e `targetSdk`), mínimo API 24, XML, View Binding |
| Interface | AndroidX AppCompat 1.8.0, ConstraintLayout 2.2.2, Activity KTX 1.13.0, Material Components 1.14.0 |
| Comunicação | Retrofit 2.11.0 e `converter-gson` 2.11.0 |
| Build Android | Android Gradle Plugin 9.5.1, Gradle Wrapper 9.6.0, toolchain do daemon JVM 25 |
| Backend | Java 21, Spring Boot 4.2.0, Spring MVC, Spring Data JPA, Hibernate, Jakarta Validation, Maven Wrapper |
| Dados e infraestrutura | MySQL, MySQL Connector/J, Docker, Railway |

As versões correspondem aos arquivos de configuração do repositório, não a uma certificação de compatibilidade com ambientes externos.

## Estrutura do repositório

```text
MedAlerta/
├── android/                  # Aplicativo Android e Gradle Wrapper
│   ├── app/src/main/
│   │   ├── java/com/example/medalerta/
│   │   │   ├── presentation/ # Activities, componentes e apresentação
│   │   │   ├── data/remote/  # Retrofit, contrato HTTP e DTOs
│   │   │   ├── data/demo/    # Código demonstrativo residual
│   │   │   ├── model/        # Modelos
│   │   │   ├── ui/           # Classes auxiliares da integração
│   │   │   └── utils/        # Constantes
│   │   └── res/              # Layouts, fontes, imagens e recursos
│   └── gradle/
├── backend-api/              # API REST
│   ├── src/main/java/com/medalerta/medalerta_api/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/
│   │   └── dto/
│   ├── src/main/resources/
│   ├── Dockerfile
│   └── pom.xml
├── database/
│   └── medalerta.sql          # Esquema e registros da base acadêmica
├── docs/                     # Documentação de desenvolvimento e licença da fonte
├── assets/readme/            # Identidade visual e diagramas da documentação
└── README.md
```

## API REST

**URL base configurada no aplicativo:** `https://medalerta-production.up.railway.app/`

| Método | Rota | Finalidade |
| --- | --- | --- |
| `GET` | `/api/medicamentos` | Lista medicamentos cadastrados. |
| `GET` | `/api/principios-ativos` | Lista princípios ativos cadastrados. |
| `GET` | `/api/interacoes` | Lista interações registradas. |
| `POST` | `/api/interacoes/analisar` | Consulta as interações de uma lista de IDs de medicamentos. |

Os endpoints de listagem não exigem parâmetros no contrato dos controllers. O Android utiliza `GET /api/medicamentos` e `POST /api/interacoes/analisar`.

<details>
<summary><strong>Consultar medicamentos e princípios ativos</strong></summary>

```bash
curl http://localhost:8080/api/medicamentos
curl http://localhost:8080/api/principios-ativos
```

Estrutura ilustrativa de um objeto retornado por `GET /api/medicamentos`:

```json
{
  "medId": 4,
  "nome": "Medicamento A",
  "principioAtivo": {
    "principioId": 1,
    "nome": "Princípio ativo A"
  },
  "classe": "Classe demonstrativa"
}
```

Os exemplos representam o formato do modelo, não registros clínicos reais.

</details>

### Analisar combinações

O corpo da requisição contém `medicamentosIds`, uma lista não vazia de IDs numéricos inteiros, sem elementos nulos. A interface Android solicita a seleção de pelo menos dois medicamentos; o DTO do backend valida lista não vazia, não um mínimo de dois elementos.

```bash
curl -X POST http://localhost:8080/api/interacoes/analisar \
  -H 'Content-Type: application/json' \
  -d '{"medicamentosIds": [4, 5]}'
```

A resposta é uma lista de objetos com a estrutura abaixo. Este exemplo é exclusivamente ilustrativo e não descreve uma interação clínica real.

```json
[
  {
    "principioA": "Princípio ativo A",
    "principioB": "Princípio ativo B",
    "gravidade": "Moderada",
    "descricao": "Descrição demonstrativa."
  }
]
```

Quando não há pares correspondentes na base, o serviço retorna uma lista vazia (`[]`). O endpoint `GET /api/interacoes` utiliza o mesmo formato de itens de resposta. A validação do corpo rejeita entradas inválidas; o Android também trata respostas inesperadas e falhas de comunicação.

## Instalação e execução

### Para usuários

1. Acesse a [release v1.0.0](https://github.com/EllyMarc/MedAlerta/releases/tag/v1.0.0) e baixe [`app-release.apk`](https://github.com/EllyMarc/MedAlerta/releases/download/v1.0.0/app-release.apk).
2. Em um dispositivo Android 7.0 (API 24) ou superior, abra o APK. Caso o sistema solicite, autorize a instalação para a fonte utilizada.
3. Abra o MedAlerta e inicie uma nova análise. É necessária conexão com a internet para consultar a API hospedada.

### Para desenvolvedores

Clone o projeto:

```bash
git clone https://github.com/EllyMarc/MedAlerta.git
cd MedAlerta
```

**Aplicativo Android**

Abra o diretório `android/` no Android Studio. Instale o SDK 37 e configure um ambiente compatível com o AGP 9.5.1, Gradle 9.6.0 e a toolchain JVM 25 indicada pelo projeto. A compilação do código Java tem compatibilidade 11.

```bash
cd android
chmod +x gradlew
./gradlew assembleDebug
```

No Windows, utilize `gradlew.bat assembleDebug`. O APK de depuração é gerado normalmente em `android/app/build/outputs/apk/debug/app-debug.apk`. Para instalar em um dispositivo ou emulador conectado, utilize a opção Run do Android Studio ou `adb install -r app/build/outputs/apk/debug/app-debug.apk` a partir de `android/`.

**Banco de dados**

Configure uma instância MySQL de desenvolvimento. O script cria o banco `medalerta`, recria suas tabelas e insere os registros acadêmicos. **Não o execute sobre uma base com dados que precisem ser preservados**, pois contém comandos `DROP TABLE`.

Na raiz do projeto, importe o script em uma instância local descartável, usando uma conta autorizada:

```bash
mysql -u SEU_USUARIO -p < database/medalerta.sql
```

Em instalações MySQL sensíveis a maiúsculas e minúsculas, confira a compatibilidade entre os nomes de tabela em maiúsculas no SQL e os nomes mapeados nas entidades JPA. O Hibernate está configurado com `ddl-auto=validate`, não para recriar o esquema automaticamente.

**Backend**

Com JDK 21 e o banco preparado, configure as variáveis de ambiente. Use credenciais da sua própria instância, nunca as de produção.

| Variável | Descrição |
| --- | --- |
| `DB_URL` | URL JDBC do MySQL; padrão local `jdbc:mysql://127.0.0.1:3306/medalerta`. |
| `DB_USERNAME` | Usuário MySQL autorizado; o padrão declarado é `medalerta`. |
| `DB_PASSWORD` | Senha da conta MySQL, obrigatória na configuração. |
| `PORT` | Porta HTTP; padrão `8080`. |

```bash
cd backend-api
export DB_URL='jdbc:mysql://127.0.0.1:3306/medalerta'
export DB_USERNAME='SEU_USUARIO'
read -rs -p 'Senha do MySQL: ' DB_PASSWORD; echo
export DB_PASSWORD
chmod +x mvnw
./mvnw spring-boot:run
```

No Windows, configure as variáveis de ambiente no terminal utilizado e execute `mvnw.cmd spring-boot:run`. Para compilar uma imagem Docker usando o Dockerfile existente, execute na raiz do repositório:

```bash
docker build -f backend-api/Dockerfile -t medalerta-api .
```

**Integração local**

A versão distribuída está configurada para a URL pública do Railway, em [`Constants.java`](android/app/src/main/java/com/example/medalerta/utils/Constants.java). Para testar contra um backend local em uma cópia de desenvolvimento, ajuste `BASE_URL` para um endereço alcançável pelo Android; por exemplo, `http://10.0.2.2:8080/` no emulador padrão, observando as restrições de tráfego HTTP sem TLS do Android. Use HTTPS ou uma configuração de rede exclusiva de debug quando necessário. Não publique credenciais nem configurações locais na branch principal.

## Equipe

<div align="center">
  <table>
    <tr>
      <td align="center" width="25%"><a href="https://github.com/EllyMarc"><img src="https://github.com/EllyMarc.png?size=100" width="76" alt="EllyMarc" /><br/><strong>EllyMarc</strong></a><br/><sub>API e integração Android</sub></td>
      <td align="center" width="25%"><a href="https://github.com/cahenq"><img src="https://github.com/cahenq.png?size=100" width="76" alt="cahenq" /><br/><strong>Cauã Henrique</strong></a><br/><sub>UI/UX e frontend Android</sub></td>
      <td align="center" width="25%"><a href="https://github.com/Samuel-Amadio"><img src="https://github.com/Samuel-Amadio.png?size=100" width="76" alt="Samuel-Amadio" /><br/><strong>Samuel Amadio</strong></a><br/><sub>Classes e lógica Android</sub></td>
      <td align="center" width="25%"><a href="https://github.com/ricardofrnds"><img src="https://github.com/ricardofrnds.png?size=100" width="76" alt="ricardofrnds" /><br/><strong>Ricardo</strong></a><br/><sub>Banco de dados</sub></td>
    </tr>
  </table>
</div>

Projeto acadêmico desenvolvido no curso de Ciência da Computação da **Universidade Federal de Rondônia (UNIR)**, no contexto da disciplina de Programação para Dispositivos Móveis.

[Histórico de contribuições](https://github.com/EllyMarc/MedAlerta/commits/main/) · [Branches de desenvolvimento](https://github.com/EllyMarc/MedAlerta/branches)

## Perspectivas de evolução

A entrega acadêmica estabelece uma base para ampliar o catálogo de medicamentos e a cobertura de interações, aprofundar as informações sobre riscos e consequências e incorporar recomendações fundamentadas em fontes confiáveis, condicionadas à validação clínica apropriada.

## Aviso de responsabilidade

O MedAlerta é uma ferramenta acadêmica de apoio à consulta. A base disponível é limitada e não representa uma fonte clínica completa ou suficientemente validada. A ausência de uma interação registrada não significa que uma combinação seja segura.

**O aplicativo não substitui médicos, farmacêuticos ou outros profissionais de saúde habilitados.** Nenhuma decisão clínica, alteração de dose, interrupção ou combinação de tratamentos deve ser realizada exclusivamente com base nos resultados exibidos.

---

<div align="center">
  <sub>MedAlerta · Projeto acadêmico de desenvolvimento mobile · UNIR</sub>
</div>
