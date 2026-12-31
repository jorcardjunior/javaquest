"""E2E do Monaco com exercício CODIGO real — EVOLUCAO-3, passo E3-1.

Fecha a pendência da EVOLUCAO-2: exercitar o editor Monaco (offline, sem CDN —
DECISOES passo 2.4) com um exercício CODIGO de verdade, num navegador de verdade.
O teste unitário do DesafioDeCodigo mocka o editor, então só um E2E exercita o
Monaco de ponta a ponta.

Pressupõe o ambiente de teste de pé (veja ferramentas/e2e_codigo.ps1):
  - backend em URL_API sobre o banco javaquest_test, semeado para servir o CODIGO
    N1-M01-016 como próximo do N1-M01;
  - frontend em URL_WEB apontando para esse backend (VITE_API_TARGET).
Nada aqui toca no progresso real do Jorge: o banco é de teste e é descartado ao
final. A sessão é encerrada junto com o navegador.

O que é verificado:
  1. o backend (banco de teste) serve o CODIGO esperado como próximo do módulo;
  2. a página do exercício carrega e o Monaco monta;
  3. dá para escrever no editor (cola a solução de referência — colar não dispara
     o fechamento automático de chaves do Monaco);
  4. POE (E3-2): a previsão da saída do caso 1 é feita ANTES do Executar e,
     depois dele, o veredito "Sua previsão bateu com a sua saída." aparece;
  5. "Executar" roda os casos visíveis no Judge0 e mostra X de Y passando;
  6. E3-2: a confiança declarada ("Sei") portoa o "Verificar" e o feedback
     traz a linha de calibração;
  7. "Verificar" entrega o feedback de acerto e o XP sobe;
  8. nenhum erro de console (fora o ruído do HMR do Vite em headless).

Uso (com o ambiente de teste de pé):
    python ferramentas/verificar_codigo.py [http://localhost:5174/] [http://localhost:8081]

Saída: "RESULTADO: APROVADO (0 falhas)" e código de saída 0, ou a lista de falhas
e 1. Requer: pip install playwright && playwright install chromium.
"""

import json
import sys
import urllib.error
import urllib.request
from pathlib import Path
from urllib.parse import urlparse

from playwright.sync_api import sync_playwright
from playwright.sync_api import TimeoutError as TempoEsgotado

URL_WEB = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:5174/").rstrip("/")
URL_API = (sys.argv[2] if len(sys.argv) > 2 else "http://localhost:8081").rstrip("/")
RAIZ = Path(__file__).resolve().parent.parent
SAIDA = RAIZ / "docs" / "evidencias"
SAIDA.mkdir(parents=True, exist_ok=True)

# O CODIGO do N1-M01 é o último regular (N1-M01-016). O seed do harness marca
# 001..015 como respondidos, restando o 016 como único candidato do seletor.
MODULO = "N1-M01"
CODIGO_ALVO = "N1-M01-016"

# Frases de acerto do PainelDeFeedback (conjunto disjunto das de erro).
ACERTOS = ["Isso aí!", "Na mosca!", "Boa leitura do código!", "Exato.", "Mandou bem!"]

falhas = []


def log(texto):
    print(texto, flush=True)


def ok(texto):
    log(f"[OK] {texto}")


def falha(texto):
    log(f"[FALHA] {texto}")
    falhas.append(texto)


def normalizar(texto):
    return " ".join((texto or "").split())


def get_api(caminho):
    try:
        with urllib.request.urlopen(URL_API + caminho, timeout=10) as resposta:
            corpo = resposta.read().decode("utf-8")
            # 204 (sem próximo exercício) devolve corpo vazio, não JSON.
            return resposta.status, json.loads(corpo) if corpo.strip() else None
    except urllib.error.HTTPError as erro:
        return erro.code, None
    except urllib.error.URLError:
        return None, None


def carregar_exercicio(codigo):
    """O exercício do conteúdo versionado (a mesma fonte que o importador usa)."""
    for arquivo in sorted((RAIZ / "conteudo").glob("*/*.json")):
        dados = json.loads(arquivo.read_text(encoding="utf-8"))
        for exercicio in dados.get("exercicios", []):
            if exercicio.get("codigo") == codigo:
                return exercicio
    return None


def relatorio():
    log("")
    if falhas:
        log(f"RESULTADO: REPROVADO ({len(falhas)} falhas)")
        sys.exit(1)
    log("RESULTADO: APROVADO (0 falhas)")
    sys.exit(0)


exercicio = carregar_exercicio(CODIGO_ALVO)
if exercicio is None:
    falha(f"exercício {CODIGO_ALVO} não encontrado em conteudo/")
    relatorio()

solucao = exercicio.get("solucaoReferencia") or ""
casos_visiveis = [c for c in exercicio.get("casos", []) if c.get("visivel")]
total_visivel = len(casos_visiveis)
if not solucao:
    falha(f"{CODIGO_ALVO} não tem solucaoReferencia no conteúdo")
    relatorio()
if total_visivel == 0:
    falha(f"{CODIGO_ALVO} não tem casos visíveis")
    relatorio()

# 1. O backend de teste serve o CODIGO como próximo? (seed aplicado + app de pé)
status, proximo = get_api(f"/api/modulos/{MODULO}/proximo")
if status != 200 or not proximo:
    falha(
        f"GET /api/modulos/{MODULO}/proximo devolveu {status} — o backend de teste "
        f"está de pé e semeado? (rode ferramentas/e2e_codigo.ps1)"
    )
    relatorio()
if proximo.get("codigo") != CODIGO_ALVO:
    falha(
        f"o backend serve {proximo.get('codigo')} como próximo; esperado {CODIGO_ALVO} "
        f"(o seed do harness não foi aplicado?)"
    )
    relatorio()
ok(f"backend de teste serve o CODIGO {CODIGO_ALVO} como próximo do {MODULO}")

status, perfil = get_api("/api/perfil")
if status != 200 or not perfil:
    falha(f"GET /api/perfil devolveu {status}")
    relatorio()
xp_antes = perfil.get("xpTotal", 0)

origem_url = urlparse(URL_WEB)
origem = f"{origem_url.scheme}://{origem_url.netloc}"
esperado_casos = (
    f"{total_visivel} de {total_visivel} caso passou"
    if total_visivel == 1
    else f"{total_visivel} de {total_visivel} casos passaram"
)

# POE (E3-2): a previsão do caso 1 vem do conteúdo versionado — o harness
# prevê o que a solução de referência imprime e confere o veredito depois.
previsao_caso_1 = (casos_visiveis[0].get("saidaEsperada") or "").strip()
if not previsao_caso_1:
    falha(f"{CODIGO_ALVO}: caso visível 1 sem saidaEsperada no conteúdo")
    relatorio()

erros_de_console = []
with sync_playwright() as p:
    navegador = p.chromium.launch(headless=True)
    try:
        contexto = navegador.new_context(viewport={"width": 1280, "height": 900})
        # A solução é colada (não digitada) para não disparar o auto-close de
        # chaves do Monaco; colar exige permissão de área de transferência.
        contexto.grant_permissions(["clipboard-read", "clipboard-write"], origin=origem)
        pagina = contexto.new_page()
        # Ruído do HMR do Vite em headless (WebSocket) não é erro do app.
        pagina.on(
            "console",
            lambda msg: erros_de_console.append(msg.text)
            if msg.type == "error" and "WebSocket connection to" not in msg.text
            else None,
        )
        pagina.on("pageerror", lambda exc: erros_de_console.append(str(exc)))

        pagina.goto(f"{URL_WEB}/modulos/{MODULO}", wait_until="networkidle")

        # 2. Tela de exercício (sem navegação) + Monaco montado.
        pagina.wait_for_selector('button[aria-label="Sair da sessão"]', timeout=20000)
        pagina.wait_for_selector(".monaco-editor", timeout=20000)
        ok("Monaco montou na página do exercício")
        pagina.screenshot(path=str(SAIDA / "e3-1-codigo-1-exercicio.png"))

        # É o CODIGO: seção própria + botão Executar.
        pagina.wait_for_selector('section[aria-label="Escreva o seu código"]', timeout=10000)
        botao_executar = pagina.locator("button", has_text="Executar").first

        # 3. Escrever a solução: seleciona o esqueleto e cola a referência.
        #    Colar (e não diginar) evita o fechamento automático de chaves do
        #    Monaco; se o clipboard falhar no headless, cai para insertText
        #    (evento de input sem keydown — também sem auto-close).
        pagina.locator(".monaco-editor").first.click()
        pagina.keyboard.press("Control+a")
        habilitado = False
        try:
            pagina.evaluate("texto => navigator.clipboard.writeText(texto)", solucao)
            pagina.keyboard.press("Control+v")
            pagina.wait_for_selector("button:has-text('Executar'):not([disabled])", timeout=8000)
            ok("solução colada no editor (Executar habilitado)")
            habilitado = True
        except Exception:
            habilitado = False
        if not habilitado:
            log("[..] colar não pegou; tentando insertText como alternativa")
            pagina.keyboard.press("Control+a")
            pagina.keyboard.insert_text(solucao)
            try:
                pagina.wait_for_selector("button:has-text('Executar'):not([disabled])", timeout=8000)
                ok("solução inserida via insertText (Executar habilitado)")
            except TempoEsgotado:
                falha("Executar continua desabilitado após colar/insertText a solução")
                pagina.screenshot(path=str(SAIDA / "e3-1-codigo-falha-edicao.png"))
                relatorio()

        # 4. POE (E3-2): prever a saída do caso 1 antes do Executar — o campo
        #    de previsão só existe antes da primeira execução (a saída
        #    esperada fica escondida até lá; a exposição só diminui, R9).
        try:
            pagina.get_by_label(
                "Sua previsão da saída do caso 1", exact=True
            ).fill(previsao_caso_1, timeout=8000)
            ok(f"POE: previsão '{previsao_caso_1}' preenchida no caso 1 antes do Executar")
        except TempoEsgotado:
            falha("campo 'Sua previsão da saída do caso 1' não apareceu antes do Executar")
            pagina.screenshot(path=str(SAIDA / "e3-1-codigo-falha-poe.png"))
            relatorio()

        # 5. Executar roda os casos visíveis no Judge0.
        botao_executar.click()
        try:
            pagina.wait_for_selector(f"text={esperado_casos}", timeout=45000)
            ok(f"Executar: {esperado_casos} (Judge0 compilou e rodou os casos visíveis)")
        except TempoEsgotado:
            alerta = pagina.locator("div[role='alert']")
            if alerta.count() > 0:
                falha(f"Executar reportou erro de compilação: {normalizar(alerta.first.inner_text())}")
            else:
                falha(f"Executar não mostrou '{esperado_casos}' em 45s")
            pagina.screenshot(path=str(SAIDA / "e3-1-codigo-falha-execucao.png"))
            relatorio()
        # POE: com a execução na tela, o veredito da previsão do caso 1 sai.
        if "Sua previsão bateu com a sua saída." in normalizar(pagina.inner_text("body")):
            ok("POE: veredito 'Sua previsão bateu com a sua saída.' presente (previsão × saída)")
        else:
            falha("POE: veredito 'Sua previsão bateu com a sua saída.' ausente após Executar")
        pagina.screenshot(path=str(SAIDA / "e3-1-codigo-2-execucao.png"))

        # 6. E3-2: a confiança portoa o "Verificar" — declara-se ("Sei")
        #    antes; sem ela o botão fica desabilitado.
        try:
            pagina.get_by_role("button", name="Sei", exact=True).click(timeout=8000)
            ok("confiança declarada no botão 'Sei' (portão do E3-2)")
        except TempoEsgotado:
            falha("botão 'Sei' (SeletorDeConfianca) ausente — o portão de confiança mudou?")
            pagina.screenshot(path=str(SAIDA / "e3-1-codigo-falha-confianca.png"))
            relatorio()

        #    "Verificar" entrega o feedback de acerto.
        pagina.locator("button", has_text="Verificar").first.click()
        try:
            pagina.wait_for_selector("button:has-text('Continuar')", timeout=20000)
        except TempoEsgotado:
            falha("Verificar não entregou o feedback (botão Continuar ausente)")
            pagina.screenshot(path=str(SAIDA / "e3-1-codigo-falha-feedback.png"))
            relatorio()

        corpo = pagina.inner_text("body")
        if any(frase in corpo for frase in ACERTOS):
            ok("Verificar: feedback de acerto (frase de acerto presente)")
        else:
            falha("Verificar: feedback não trouxe frase de acerto (resposta correta?)")
        # E3-2: linha de calibração — confiança declarada («Sei») × resultado.
        corpo_normalizado = normalizar(corpo)
        if "Calibração:" in corpo_normalizado and "«Sei»" in corpo_normalizado:
            ok("calibração: 'você se declara «Sei»' presente no feedback")
        else:
            falha("calibração: linha de calibração ausente no feedback")
        pagina.screenshot(path=str(SAIDA / "e3-1-codigo-3-feedback.png"))

        status, perfil_depois = get_api("/api/perfil")
        xp_depois = (perfil_depois or {}).get("xpTotal", 0)
        if xp_depois > xp_antes:
            ok(f"XP subiu no banco de teste: {xp_antes} -> {xp_depois}")
        else:
            falha(f"XP não subiu após o acerto ({xp_antes} -> {xp_depois})")

    finally:
        navegador.close()

# 7. Erros de console (o ruído do HMR já foi filtrado no listener).
if erros_de_console:
    falha(f"{len(erros_de_console)} erro(s) de console: {erros_de_console[:3]}")
else:
    ok("nenhum erro de console durante o fluxo")

relatorio()