# Orientações para agentes e contribuidores

- Preserve o limite do produto: diff local de metadados REDCap, sem acesso a registros, servidor ou garantia de segurança da migração.
- Não registre valores CSV, rótulos, lógica, caminhos absolutos ou dicionários reais em saídas, testes, exemplos, screenshots ou logs.
- Dados sintéticos são permitidos somente em testes automatizados sob `src/test/`.
- Mantenha o parser CSV independente do comparador. Mudanças no contrato JSON exigem versão e documentação.
- Use Java 17, biblioteca padrão e APIs defensivas; não adicione dependências de runtime sem ADR.
- Antes de enviar uma mudança, execute `sh scripts/check.sh` ou `./scripts/check.ps1` no PowerShell.
- Documente mudanças de arquitetura em `docs/decisions/` e atualize README, CLI e changelog quando necessário.
