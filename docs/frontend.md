# Integração do front-end Android

| Activity | Layout | Responsabilidade |
| --- | --- | --- |
| `MainActivity` | `activity_main.xml` | Início e entrada para uma nova análise. A abertura usa a apresentação do sistema. |
| `NewAnalysisActivity` | `activity_new_analysis.xml` | Busca, seleção por princípio ativo, validação e aviso de descarte. |
| `AnalysisResultsActivity` | `activity_analysis_results.xml` | Carregamento, falhas com nova tentativa e resultados com ou sem interação cadastrada. |
| `InteractionDetailsActivity` | `activity_interaction_details.xml` | Exibe a interação selecionada no resultado e retorna à lista. |

As quatro Activities usam View Binding. A confirmação de descarte usa um diálogo Material. As linhas geradas de medicamentos e os avisos reutilizam `MedicationRowView` e `InlineNoticeView`. O histórico demonstrativo foi retirado do fluxo desta revisão. O código do histórico está no commit de origem `8091cd1`.

## Dados e pontos de integração

| Etapa | Onde conectar | Entrada e saída |
| --- | --- | --- |
| Pesquisa | `NewAnalysisActivity.requestSearch(term)` | A digitação em `et_search` inicia a busca após uma pausa. Entregue a lista em `showSearchResults(term, medications)` ou sinalize falha em `showSearchError(term)`. A tela descarta retornos com termo diferente do atual. |
| Seleção | `NewAnalysisActivity.openResults()` | Cada `MedicationOption` contém os IDs de medicamento e princípio ativo e os respectivos rótulos. A seleção mantém um medicamento por princípio ativo e habilita a consulta a partir de dois princípios distintos. |
| Análise | `AnalysisResultsActivity.requestAnalysis()` | Os IDs selecionados chegam em `EXTRA_MEDICATIONS`. O botão `btn_retry` chama o mesmo método. `showLoading(demonstration)` exibe o carregamento. |
| Resultado | `AnalysisResultsActivity.showResults(items, demonstration)` | Recebe a lista de `InteractionItem`. Java monta os cartões e contabiliza as três gravidades. Uma lista vazia exibe o estado sem interação cadastrada. |
| Falha de análise | `AnalysisResultsActivity.showError(kind)` | `connection`, `service` e `invalid` são categorias locais da interface. A tela oferece nova tentativa ou retorno à seleção. |
| Detalhes | `InteractionDetailsActivity.open(activity, interaction, demonstration)` | Cada cartão envia a interação selecionada. O detalhe usa os nomes dos medicamentos, princípios ativos, gravidade, descrição, consequências, recomendações e fonte já fornecidos para exibição. |

`data/demo/DemoData.java` concentra o catálogo e a montagem da resposta fictícia. A2 compartilha o princípio ativo de A e aparece após selecionar A para testar a duplicidade. `DemoAnalysisRules` sinaliza apenas A + B. As opções, os resultados e a interação selecionada usam dados locais de apresentação. As Activities restauram seleção e resultados ao serem recriadas.

A cópia disponível do repositório contém o Android e `database/medalerta.sql`, com as tabelas `PRINCIPIO_ATIVO`, `INTERACAO` e `ALTERNATIVA`. O relatório planeja Android → Retrofit → Spring Boot → MySQL. Ainda é preciso confirmar com Samuel e Marcelly o contrato de busca e análise, os identificadores, a forma de representar gravidade e as falhas. Ao conectar a fonte real, adapte seus dados para `MedicationOption` e `InteractionItem`, trate os retornos na thread principal e descarte chamadas antigas ao trocar a busca ou encerrar a tela. Os avisos demonstrativos acompanham a fonte fictícia. A busca fictícia é refeita ao alterar a seleção para exibir A2.

Os IDs de view usam `snake_case` com prefixos pelo tipo, como `btn_`, `tv_`, `et_`, `ll_`, `sv_`, `pb_`, `view_` e `notice_`. Ações equivalentes entre telas usam o mesmo ID, como `tv_back`, `btn_retry` e `btn_new_analysis`. Os identificadores da API e do banco seguem seus próprios contratos.

## Migração dos IDs

Em Java, referências novas podem usar os campos do View Binding. Por exemplo, `btn_analyze` vira `binding.btnAnalyze`.

| ID anterior | ID novo ou destino | Função |
| --- | --- | --- |
| `main` | `sv_home` | Rolagem da tela inicial |
| `button_new_analysis` | `btn_new_analysis` | Começar uma análise |
| `home_notice` | `notice_home` | Aviso de apoio à avaliação profissional |
| `button_back`, `result_back` | `tv_back` | Voltar na tela atual |
| `selection_title`, `text_instruction` | `tv_selection_title`, `tv_instruction` | Título e instrução da seleção |
| `inputSearch` | `et_search` | Pesquisar nome ou princípio ativo |
| `search_results_section`, `search_results_container` | `ll_search_results`, `ll_search_matches` | Seção de busca e linhas encontradas |
| `search_results_label`, `text_no_results` | `tv_search_results`, `ll_no_results` | Rótulo dos resultados e aviso de busca vazia |
| `search_loading`, `search_error`, `search_error_notice`, `button_retry_search` | `ll_search_loading`, `ll_search_error`, `notice_search_error`, `btn_retry` | Carregamento, falha de busca e nova tentativa |
| `duplicate_warning`, `duplicate_notice` | `ll_duplicate_warning`, `notice_duplicate` | Aviso de princípio ativo repetido |
| `text_selected_count`, `selected_container` | `tv_selected_count`, `ll_selected_medications` | Contagem e linhas selecionadas |
| `empty_selection`, `text_select_above` | `ll_empty_selection`, `tv_select_above` | Seleção vazia e instrução durante a pesquisa |
| `demo_notice`, `action_spacing` | `notice_demo`, `view_action_spacer` | Aviso de catálogo fictício e espaçamento |
| `button_analyze`, `text_analysis_hint` | `btn_analyze`, `tv_analysis_hint` | Envio e orientação sobre a seleção mínima |
| `textMedicationName`, `textActiveIngredient`, `buttonAddMedication` | `MedicationRowView` | Nome, princípio ativo e ação por linha dinâmica |
| `textNoticeTitle`, `textNoticeMessage` | `InlineNoticeView.setNotice` | Título e conteúdo de cada aviso |
| `discard_back`, `button_continue_selection`, `button_confirm_discard` | Diálogo Material | Cancelar, continuar ou confirmar o descarte |
| `saved_result_stage` | `tv_result_stage` | Indicação da etapa atual |
| `analysis_error_title` | `tv_result_title` | Título compartilhado pelos estados da análise |
| `connection_panel`, `service_error_body`, `invalid_panel` | `ll_connection_error`, `tv_service_error`, `notice_invalid_response` | Falhas de conexão, serviço e resposta inválida |
| `button_retry_analysis`, `button_return_selection` | `btn_retry`, `btn_return_selection` | Nova tentativa e retorno à seleção |
| `result_summary` | `tv_result_summary` | Quantidade de medicamentos e resumo da consulta |
| `result_notice` | `notice_result`, `notice_invalid_response`, `notice_details` | Aviso contextual de resultado, erro ou detalhe |
| `count_grave`, `count_moderada`, `count_leve` | `tv_severe_count`, `tv_moderate_count`, `tv_mild_count` | Contadores de gravidade |
| `result_interaction`, `textSeverity`, `textInteractionPair`, `buttonInteractionDetails` | `ll_interaction_cards`, `InteractionCardView` | Lista dinâmica, gravidade, par e abertura dos detalhes |
| `button_edit_selection` | `btn_return_selection` | Voltar à seleção atual |
| `button_restart_analysis` | `btn_new_analysis` | Começar outra análise nos dois estados de resultado |
| `button_return_results` | `btn_return_results` | Voltar do detalhe ao resultado |
| `button_history`, `button_save_history` | Retirados com o histórico | Abrir ou salvar análise no histórico |
| `history_back`, `button_history_new_analysis`, `button_clear_search` | Retirados com o histórico | Navegação e limpeza de busca |
| `filter_all`, `filter_alerts`, `history_section_label`, `history_container`, `history_empty`, `history_notice` | Retirados com o histórico | Filtros, lista, estado vazio e aviso |
| `history_date`, `history_medications`, `history_severity`, `history_interactions` | Retirados com o histórico | Campos de uma análise salva |
| `previewInteractionGrave`, `previewInteractionModerada`, `previewInteractionLeve`, `previewNotice` | Prévia no Figma e no commit de origem | Amostras do sistema de design |

As seções novas `ll_analysis_loading`, `ll_analysis_error` e `ll_interactions` controlam a visibilidade dos estados que antes eram distribuídos entre layouts. O cabeçalho da consulta usa `tv_results_header`. As barras `pb_search` e `pb_analysis` acompanham o carregamento.

Os campos do detalhe usam `tv_interaction_pair`, `tv_detail_ingredients`, `tv_severity`, `tv_detail_description`, `tv_detail_consequences`, `tv_detail_recommendations` e `tv_detail_source`.

| ID da primeira revisão | ID ou destino atual |
| --- | --- |
| `btn_retry_search`, `btn_retry_analysis` | `btn_retry` na respectiva tela |
| `btn_edit_selection` | `btn_return_selection` |
| `btn_restart_analysis`, `btn_new_analysis_empty` | `btn_new_analysis` |
| `ll_interaction`, `tv_interaction_details` e os IDs do cartão fixo | `ll_interaction_cards` e `InteractionCardView` |
| `tv_detail_pair`, `tv_detail_severity` | `tv_interaction_pair`, `tv_severity` |

## Verificação no Android Studio

- Pesquise por A, por um termo inexistente e por A2 após selecionar A. Verifique o bloqueio de duplicidade, a seleção mínima, a remoção de itens e o diálogo de descarte.
- Analise A + B, abra o detalhe e volte. Analise A + C para conferir o resultado vazio e inicie uma nova análise para confirmar a limpeza da seleção.
- Na variante debug, pressione o título **Nova análise** para simular uma falha de busca, conexão, serviço ou resposta inválida. Confira a recuperação e a preservação dos itens selecionados.
- Em tela pequena, verifique a rolagem, o teclado, a navegação por leitor de tela e a restauração da seleção e dos estados após girar o dispositivo.
