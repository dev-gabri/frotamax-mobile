# Planejamento Mobile

## Diagnóstico de retomada
- Avaliação da proposta Mobile: 55/70. Feedback Web 61/70 pertence à outra disciplina.
- O commit inicial f2437ff (26/09/2026) contém README, .gitignore, modelos GitHub, app/README e docs; não contém aplicativo.
- Alinhamento necessário: Room local e Android em vez de API obrigatória; RF01–RF05 como núcleo; CA14 para RNF07; evidências de cards, ambiente e acesso docente.

## Cronograma oficial e objetivos
| Sprint | Período oficial | Resultado esperado |
|---|---|---|
| 01 | 28/09–11/10/2026 | Base Android, acesso local, sessão e seleção de veículo persistido; testes iniciais. |
| 02 | 12/10–25/10/2026 | Quilometragem e checklist, validação e consulta local. |
| 03 | 26/10–08/11/2026 | Ocorrências e integração de todos os fluxos, tratamento de falhas. |
| 04 | 09/11–22/11/2026 | Regressão, segurança, dispositivos, validação com Frotas e entrega. |

Períodos oficiais encerrados. A retomada ocorre em 28/11/2026; não retroagir commits ou capturas. Verificar possibilidade de entrega no AVA.

## Regras propostas, pendentes de validação institucional
- Quilometragem: inteiro não negativo, não inferior à última leitura do mesmo veículo. Exceção de troca de hodômetro não automatizada sem regra validada.
- Checklist: pneus, iluminação, freios, níveis e condições externas; cada item respondido; observação quando atenção/problema. Registro e itens persistidos em uma transação.
- Ocorrências: tipo, descrição, usuário, veículo, data/hora.
- Validação: Frotas consulta registros fictícios no próprio aparelho em demonstração supervisionada, sem integração remota e sem acesso ao banco bruto.
- CA14: revisar permissões do manifesto, campos coletados e ausência de solicitação de GPS, contatos, notificações, fotos e arquivos no MVP; dados restritos à finalidade.

## Pendências verificáveis
Confirmar dispositivos e versões Android, familiaridade dos usuários, computador/SDK e teste físico; verificar permissão docente no GitHub privado; recuperar captura histórica do quadro se existir; registrar capturas atuais datadas. Sem afirmação de aceite institucional.
