# ADR-002: Versionar o primeiro contrato de entrada como perfil CSV próprio

- **Status:** Aceita
- **Data:** 2026-12-18

## Contexto

Um parser genérico pode ler CSV, mas não define quais colunas ou invariantes cada pipeline de pesquisa espera. Afirmar compatibilidade com um padrão de saúde sem implementar suas regras induziria confiança indevida.

## Decisão

Publicar um perfil explícito e versionado `nexo-research-csv/1`, separado do parser. O perfil fixa cabeçalho obrigatório, validações estruturais e códigos de regra; não representa FHIR, OMOP, um modelo clínico ou certificação de dados.

## Alternativas consideradas

- **CSV genérico:** insuficiente para validar um contrato útil e reproduzível.
- **FHIR ou OMOP desde o início:** requer escolha de versão, modelo de recursos, terminologias e biblioteca de conformidade; ainda não há escopo para alegar suporte parcial com rigor.
- **Inferir o schema a partir do arquivo:** torna o resultado dependente de heurísticas e reduz a reprodutibilidade.

## Consequências

- Parser e regras de domínio podem evoluir em módulos distintos.
- Mudanças incompatíveis exigem novo identificador de perfil ou versão.
- O perfil inicial é estreito e não verifica significado ou consistência clínica.
- Um adaptador futuro precisa fixar versão oficial, documentar o subconjunto e usar ferramenta de conformidade mantida.
