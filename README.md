# 💊 MedAlerta – Análise de Interações Medicamentosas

O **MedAlerta** é um aplicativo desenvolvido para auxiliar profissionais de saúde na identificação de possíveis interações medicamentosas, especialmente em pacientes idosos que fazem uso simultâneo de vários medicamentos (polifarmácia).

A proposta é oferecer uma ferramenta simples, intuitiva e funcional que contribua para a segurança na prescrição e no acompanhamento farmacológico dos pacientes.

## Objetivo do Projeto

Desenvolver uma aplicação capaz de analisar combinações de medicamentos, identificar possíveis interações e apresentar alertas classificados conforme o nível de gravidade, fornecendo informações que auxiliem na tomada de decisão dos profissionais de saúde.

## Funcionalidades

- [ ] Pesquisa e seleção de medicamentos utilizados pelo paciente.
- [ ] Consulta a uma API para identificação de interações medicamentosas.
- [ ] Identificação dos medicamentos envolvidos em cada interação.
- [ ] Classificação das interações conforme a gravidade:
  - 🟢 Leve;
  - 🟡 Moderada;
  - 🔴 Grave.
- [ ] Apresentação dos possíveis riscos e consequências das interações.
- [ ] Exibição de recomendações gerais relacionadas às interações identificadas.
- [ ] Sugestão de possíveis alternativas terapêuticas, fundamentadas em informações clínicas validadas.

## APIs Utilizadas (Sugestão)

O projeto prevê a utilização das seguintes APIs para obtenção e análise de informações medicamentosas:

**[Interage API](https://api.interage.intmed.com.br/docs/)**
- Identificação de possíveis interações medicamentosas.
- Classificação dos níveis de gravidade das interações.

**[openFDA API](https://open.fda.gov/apis/)**
- Consulta de informações complementares sobre medicamentos.
- Acesso a dados de bulas, contraindicações e eventos adversos.


## Documentação e Materiais do Projeto

Os documentos, materiais complementares e arquivos relacionados ao desenvolvimento do projeto podem ser acessados pelo link abaixo:

**Google Drive:** [Link da pasta aqui](https://drive.google.com/drive/folders/1lnikUh3LJ4QkwXEYKN6ad0BC0oVFbHdF?usp=sharing)
**Relatório:** [Link do Relatório](https://docs.google.com/document/d/1LA19-CB6BBTFXMNU-8BW6WRIMQeXcObP_hAbSFHDzIs/edit?usp=sharing)

## Front-end Android

Abra a pasta `android/` no Android Studio. O projeto usa Java, XML, View Binding e Material Components, com JDK 25 para o Gradle, Android SDK 37 e suporte a partir do Android 7.0 (API 24).

O fluxo usa quatro Activities, quatro layouts e estados controlados em Java. O catálogo demonstrativo permite pesquisar e selecionar medicamentos, consultar interações e abrir o detalhe do cartão selecionado. A demonstração usa o par fictício A + B e identifica os limites desses dados. A integração Android → Retrofit → API Spring Boot → MySQL depende da validação do contrato com a equipe.

```bash
cd android
./gradlew assembleDebug lintDebug testDebugUnitTest
```

Consulte o [guia de integração](docs/frontend.md) para os quatro layouts, o fluxo e a migração dos IDs.
