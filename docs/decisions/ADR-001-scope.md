# ADR-001: Pré-voo local de mudanças no REDCap Data Dictionary

- **Status:** Aceita
- **Data:** 2026-12-18

## Contexto

Atualizações de Data Dictionary podem remover campos ou mudar tipo, opções e significado. Guias de administração do REDCap alertam que a remoção pode excluir valores existentes. Ferramentas de diff e lint já existem, então Nexo precisa ser preciso sobre seu papel e não afirmar que o problema não tem solução.

## Decisão

Fazer um comparador Java 17 local para dois CSVs padrão de Data Dictionary. Sinalizar mudanças por severidade e emitir texto, JSON versionado e SARIF. Não conectar ao servidor e não analisar registros.

## Alternativas

- **Validador genérico de CSV clínico:** rejeitado por impor um esquema próprio sem alinhamento a um fluxo profissional específico.
- **Aplicação web ligada ao REDCap:** rejeitada para o primeiro corte por exigir autenticação, credenciais e tratamento de dados do projeto.
- **Aplicar ou migrar a proposta automaticamente:** rejeitada porque a ferramenta não vê valores nem configuração suficiente para provar segurança.

## Consequências

- Um `blocker` exige revisão; não demonstra que há dados impactados.
- A oportunidade é uma hipótese de workflow Java/CI e precisa ser validada com data managers.
- O produto documenta concorrentes e limitações em vez de alegar inexistência de soluções.
- Mudanças no esquema SARIF/JSON precisam atualizar a versão e o changelog.
