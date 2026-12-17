# JavaQuest

Site gamificado de lógica de programação e Java, do iniciante ao sênior.
Especificação completa em `AGENTS.md` e `docs/`.

## Pré-requisitos

| Ferramenta | Versão |
|---|---|
| JDK | 21 ou mais novo |
| Node.js | LTS (testado com 24.x) |
| Python | 3.9 ou mais novo (para o validador de conteúdo) |
| Git | qualquer versão recente |
| Banco | PostgreSQL (Supabase Session pooler, porta 5432) |
| Docker | opcional (Fase 12 e banco local de desenvolvimento) |

## Configurar o `.env`

Na **raiz** do repositório, crie o arquivo `.env` (ele está no `.gitignore` e nunca deve ser
versionado nem enviado em chat):

```
DB_URL=jdbc:postgresql://<HOST_DO_SESSION_POOLER>:5432/postgres?sslmode=require
DB_USER=postgres.<REFERENCIA_DO_PROJETO>
DB_PASSWORD=<senha>
```

Os nomes das variáveis estão em `.env.example`. O backend lê esse arquivo automaticamente
(`spring.config.import=optional:file:../.env[.properties]`).

## Rodar o backend (Windows PowerShell)

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
cd backend && ./mvnw spring-boot:run
```

Testes:

```powershell
cd backend
.\mvnw.cmd test
```

Verificar:

```powershell
curl http://localhost:8080/api/saude
```

Resposta esperada: `{"status":"ok","banco":"ok"}`.

> **Porta 8080 ocupada na sua máquina?** A porta é configurável sem mudar contrato:
> `SERVER_PORT=8081 .\mvnw.cmd spring-boot:run` (PowerShell: `$env:SERVER_PORT="8081"; .\mvnw.cmd spring-boot:run`).
> Nesse caso o proxy do Vite precisa apontar para a mesma porta:
> `$env:VITE_API_TARGET="http://localhost:8081"` antes de `npm run dev`.

## Rodar o frontend (Windows PowerShell)

```powershell
cd frontend
npm install
npm run dev
```

Linux/macOS:

```bash
cd frontend && npm install && npm run dev
```

Abra <http://localhost:5173>. O Vite faz proxy de `/api` para `http://localhost:8080`
(alterável pela variável `VITE_API_TARGET`).

Build:

```powershell
cd frontend
npm run build
```

Os testes de frontend entram na Fase 4 (`npm test`).

## Conteúdo (exercícios)

Validar os JSONs (compila e executa o Java dos exercícios):

```powershell
python ferramentas/validar_conteudo.py conteudo/
```

Linux/macOS: `python3 ferramentas/validar_conteudo.py conteudo/`.

Saída esperada: `APROVADO`.

### Importar o conteúdo para o banco

Na subida, o backend lê `conteudo/catalogo.json` e todos os JSONs de exercícios e faz upsert
por código (rodar de novo não duplica nada). Por padrão os exemplos ficam de fora
(`app.conteudo.incluir-exemplos=false`); para importá-los:

```powershell
cd backend
$env:APP_CONTEUDO_INCLUIR_EXEMPLOS="true"; .\mvnw.cmd spring-boot:run
```

Linux/macOS: `APP_CONTEUDO_INCLUIR_EXEMPLOS=true ./mvnw spring-boot:run`.

Conferir no banco (com o container `javaquest-pg` rodando):

```powershell
docker exec javaquest-pg psql -U postgres -d postgres -c "select count(*) from javaquest.exercicio;"
```

Resultado esperado: `9` (os exercícios de `conteudo/exemplos/`). Repetir o comando depois de
subir o app de novo: continua `9`.

