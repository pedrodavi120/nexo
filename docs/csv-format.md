# Formato CSV aceito

Nexo lê UTF-8 e usa vírgula como separador. Campos podem ser delimitados por aspas duplas; uma aspa dentro do campo entre aspas é representada por duas aspas. Vírgulas e quebras de linha embutidas são preservadas como parte do campo. O leitor tolera CRLF, LF e CR como separadores de registro; CRLF dentro de um campo entre aspas é normalizado para `\n`.

Aspas só podem iniciar um campo vazio. Após a aspa de fechamento, só são aceitos separador, fim de registro ou EOF. A presença de caracteres adicionais é erro de sintaxe. Todos os registros precisam ter a mesma quantidade de campos do cabeçalho.

A implementação segue o modelo de quoting descrito pelo [RFC 4180](https://www.rfc-editor.org/rfc/rfc4180/), que é informativo e documenta um formato comum, não um padrão de intercâmbio clínico. O perfil Nexo aplica ainda seu próprio contrato de cabeçalho e regras. Não são aceitos delimitadores locais alternativos, arquivos TSV nem inferência de encoding.
