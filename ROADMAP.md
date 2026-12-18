# Roadmap

O roadmap separa a capacidade implementada de hipóteses que ainda precisam de usuários e exemplos autorizados.

## 0.1 — Diff local de Data Dictionary

- [x] Ler CSV padrão de 18 colunas e comparar por nome de variável.
- [x] Classificar remoções, alterações de metadados e adições.
- [x] Emitir texto, JSON e SARIF; limiar configurável para CI.
- [x] Não acessar registros nem conectar ao servidor.
- [ ] Obter revisão de data managers sobre severidades e falsos positivos.
- [ ] Confirmar variantes de cabeçalho exportadas pelas versões REDCap usadas pelos primeiros adotantes.

## Depois de feedback de usuários

- [ ] Adicionar parser formal de referências de Branching Logic com suporte documentado à versão alvo.
- [ ] Comparar ordem de campos/formulários e relatório de movimentos sem confundir reordenação com remoção.
- [ ] Oferecer baselines/allowlist somente se equipe de pesquisa pedir.
- [ ] Definir compatibilidade semântica entre versões do formato de relatório.

O Nexo não pretende automatizar upload ou migração enquanto não puder avaliar estado e dados do projeto com autorização explícita e revisão humana.
