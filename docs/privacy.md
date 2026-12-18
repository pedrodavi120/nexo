# Privacidade e limites de confiança

Nexo é um comparador local de metadados de esquema. Ele não é um ambiente certificado para dados clínicos nem um validador clínico/regulatório.

## Dados processados

- Lê dois Data Dictionaries CSV em UTF-8.
- Mantém definições de campo em memória para comparar as duas versões.
- Não lê CSV de registros, prontuários, valores de participantes ou o banco REDCap.
- Não faz chamadas de rede, não altera arquivos e não persiste relatórios.
- Saídas omitem rótulos, opções, cálculos e lógica. Incluem nomes de variáveis e resumos de regras.

Nomes de campos e caminhos podem revelar o domínio de uma pesquisa. Controle logs do CI e artefatos segundo a política da instituição. A omissão de rótulos não equivale a anonimização.

## Uso seguro

- Execute somente em ambiente e arquivos autorizados pelo responsável pelos dados.
- Compare a proposta com a versão aprovada e verifique as diferenças no contexto do projeto.
- Não trate `blocker` como confirmação de perda nem `0` como aprovação de segurança.
- Não publique dicionários reais, nomes de estudo ou dados de participantes em issues, pull requests ou screenshots.

## Fora do escopo

Nexo não se conecta ao REDCap, não descobre se há dados preenchidos, não valida Branching Logic por completo, não gera plano de migração e não decide permissibilidade ética ou regulatória. O data manager mantém a responsabilidade pela revisão e importação.
