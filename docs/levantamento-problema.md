# 1ª etapa: compreensão do problema

## Situação atual

- 8 colaboradores divididos entre atendimento, produção, administração e entregas.
- Pedidos chegam por WhatsApp, Instagram e presencialmente.
- As informações ficam espalhadas: conversas nos celulares, cadernos e planilhas.
- Cada encomenda é única: produto, quantidade, personalização, materiais, prazo e forma de pagamento.

## Problemas identificados e suas causas

| # | Problema | Causa raiz | Impacto |
|---|---|---|---|
| P1 | Produto feito com informação desatualizada | A alteração fica com quem atendeu e não chega à produção | Retrabalho, desperdício de material, cliente insatisfeito |
| P2 | Datas prometidas em dias já lotados | Não existe visão dos compromissos de cada dia | Atrasos e entregas emergenciais |
| P3 | Ninguém sabe dizer a situação real da encomenda | Não há fonte única de informação | Atendimento lento e perda de confiança do cliente |
| P4 | Entrega sem conferir o pagamento restante | Pagamentos parciais não ficam vinculados à encomenda | Prejuízo financeiro direto |
| P5 | Produção interrompida por falta de material, ou compras em excesso | Não se sabe quanto cada produto consome | Atraso e capital parado em estoque |
| P6 | O proprietário não sabe o que dá lucro | Custos e retrabalho não são registrados | Decisões sem base |

## 1. Qual dificuldade é prioritária e por quê?

**A falta de uma fonte única e confiável sobre cada encomenda (P3).** Ela é a causa comum de quase
todos os outros problemas. No caso relatado, os três prejuízos da mesma semana (produto diferente do
pedido, atraso por falta de material e entrega sem conferir o pagamento) aconteceram porque cada informação
estava com uma pessoa diferente. Organizar a encomenda como registro central também é o que viabiliza
resolver P1, P2, P4 e P5.

## 2. Como a equipe pretende enfrentar o problema?

Com uma API (back-end) onde **a encomenda é o registro central** e todas as ações passam por ela.
O atendimento, a produção e o proprietário consultam e atualizam o **mesmo** registro, sem retrabalho.
O sistema também aplica **regras de negócio que impedem os erros relatados**:

- uma alteração do cliente fica **pendente** até a produção confirmar que viu, e a produção não inicia
  nem conclui enquanto houver alteração pendente;
- a encomenda só é confirmada se o dia de entrega tiver **capacidade de produção** livre;
- a produção só inicia se houver **material em estoque**; caso contrário, o sistema informa exatamente o que comprar;
- a encomenda **não pode ser entregue com saldo devedor**.

## 3. Como a solução melhora o funcionamento da empresa?

- **Menos retrabalho:** a produção sempre trabalha com a versão mais recente da personalização.
- **Prazos realistas:** o atendente consulta a agenda antes de prometer uma data.
- **Atendimento rápido:** a situação da encomenda (status, saldo, pendências) sai em uma única consulta.
- **Nenhuma entrega sem pagamento conferido.**
- **Compras na medida certa**, calculadas a partir das encomendas confirmadas.
- **Visão de lucro:** custo de material, descontos, margem e retrabalhos por encomenda.
- **Rastreabilidade:** o histórico registra quem fez cada mudança e quando.

## 4. O que entra na primeira versão e o que fica de fora?

| Primeira versão | Fora (versões futuras) |
|---|---|
| Cadastro de clientes, colaboradores, materiais e produtos com ficha técnica | Login e perfis de acesso |
| Registro de encomendas com itens e personalização | Integração automática com WhatsApp e Instagram |
| Alterações com confirmação de ciência pela produção | Interface web/app (a API já permite construí-la) |
| Agenda de capacidade diária | Notificações automáticas ao cliente |
| Estoque, baixa automática e necessidade de compra | Nota fiscal e integração com meios de pagamento |
| Pagamentos (sinal, parcial, quitação) e bloqueio de entrega | Planejamento da produção dia a dia (hoje a carga é contada no dia da entrega) |
| Consultas de situação, encomendas em risco e rentabilidade | Fornecedores e pedidos de compra |

## 5. Informações a confirmar com o proprietário

1. Qual é a capacidade real de produção por dia? Ela varia por tipo de produto ou por colaborador? (o sistema assume 1.920 min/dia, ou seja, 4 pessoas × 8 h)
2. O sinal é obrigatório para confirmar uma encomenda? Existe um percentual mínimo?
3. Quem pode conceder desconto e até qual valor?
4. Em caso de cancelamento, o sinal é devolvido? Integralmente ou em parte?
5. Até quantos dias antes da entrega o cliente pode pedir alterações? Alterações tardias geram cobrança extra?
6. Quanto tempo leva, em média, para produzir cada produto? Quanto de cada material é usado por unidade?
7. Há produtos que exigem material comprado sob encomenda (com prazo de fornecedor)?
8. Quem confirma que a produção viu a alteração: qualquer pessoa da produção ou um responsável?
9. As entregas têm custo de frete? Ele deve entrar no valor da encomenda?
10. Os funcionários usam computador no trabalho ou só celular? (define a futura interface)
