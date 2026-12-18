# Privacidade e limites de confiança

Nexo é uma ferramenta local de qualidade de dados de pesquisa, não um ambiente de processamento clínico certificado.

## Dados lidos e mantidos em memória

- O arquivo completo é consumido em streaming, uma linha lógica por vez.
- `record_key` é mantido em memória para detectar duplicatas.
- Valores de células existem em memória durante a validação, mas não são copiados para `ValidationReport` nem impressos.
- As issues mantêm somente linha física e código de regra.
- Nenhum dado é gravado, enviado ou persistido pela aplicação.

O consumo de memória cresce com a quantidade de chaves únicas e issues. Não execute arquivos grandes ou sensíveis fora do ambiente aprovado pelo controlador de dados. Dumps de processo, swap ou ferramentas de diagnóstico do host ficam fora do controle do Nexo.

## Heurística de cabeçalho

Uma lista de nomes normalizados detecta alguns campos suspeitos, como e-mail, telefone, endereço, CPF/SSN, MRN e data de nascimento. A heurística pode ter falsos positivos e falsos negativos; não olha valores e não reconhece todos os identificadores diretos ou indiretos.

`record_key` e `subject_key` são pseudônimos apenas por convenção de nome. Eles podem permitir reidentificação quando combinados com outra fonte. A aprovação do cabeçalho não é prova de anonimização ou de conformidade com LGPD, HIPAA ou protocolo ético.

## Uso seguro

- Use somente dados e ambiente autorizados para a pesquisa.
- Não envie CSV real, chaves, participantes ou resultados clínicos em issues, pull requests, logs ou screenshots.
- Issues públicas e testes usam valores artificiais criados dentro do código de teste.
- Revise o relatório e a política institucional antes de distribuir um conjunto.

## Fora de escopo

Nexo não classifica risco, decide elegibilidade, recomenda tratamento, remove identificadores ou aplica política legal/regulatória. É uma camada de validação estrutural limitada.
