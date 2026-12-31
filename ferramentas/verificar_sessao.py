"""Verificação de aceite da Fase 5 (telas de exercício) — docs/02-ROADMAP-FASES.md.

Uso (com backend + frontend de pé):
    python ferramentas/verificar_sessao.py [http://localhost:5173/] [http://localhost:8081]

Escolhe um módulo com candidatos disponíveis, joga uma sessão inteira usando APENAS o
teclado (atalhos 1-4, V/F, N/M/S para confiança, D para dica, Enter para
verificar/continuar), confere o resumo, o XP subindo no GET /api/perfil, a
ausência de navegação na tela de exercício e erros de console. Grava as
capturas em docs/evidencias/.
Saída: "RESULTADO: APROVADO (0 falhas)" e código de saída 0, ou lista de falhas e 1.
Requer: pip install playwright && playwright install chromium
"""

import json
import sys
import urllib.error
import urllib.request
from pathlib import Path

from playwright.sync_api import sync_playwright

URL_WEB = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:5173/").rstrip("/")
URL_API = (sys.argv[2] if len(sys.argv) > 2 else "http://localhost:8081").rstrip("/")
RAIZ = Path(__file__).resolve().parent.parent
SAIDA = RAIZ / "docs" / "evidencias"
SAIDA.mkdir(parents=True, exist_ok=True)

# Módulos com exercícios de resposta por teclado (sem ORDENAR_LINHAS), nessa ordem.
MODULOS = ["N1-M01", "N1-M02", "N1-M03"]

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


def carregar_gabarito(modulo):
    """Mapa codigo -> exercício do módulo escolhido (conteúdo versionado).

    Percorre todas as pastas de conteúdo (exemplos e níveis n1..n5). A chave é o código
    do exercício porque o enunciado se repete entre exercícios da mesma família (os que
    têm código-fonte não exigem enunciado único, doc 03 §5).
    """
    mapa = {}
    for arquivo in sorted((RAIZ / "conteudo").glob("*/*.json")):
        dados = json.loads(arquivo.read_text(encoding="utf-8"))
        if dados.get("modulo") != modulo:
            continue
        for exercicio in dados.get("exercicios", []):
            mapa[exercicio.get("codigo")] = exercicio
    return mapa


def codigo_atual(modulo):
    """Código do exercício que o backend serviria agora (a mesma chamada que a página faz)."""
    status, corpo = get_api(f"/api/modulos/{modulo}/proximo")
    if status == 200 and corpo:
        return corpo.get("codigo")
    return None


def escolher_modulo():
    for codigo in MODULOS:
        status, _ = get_api(f"/api/modulos/{codigo}/proximo")
        if status == 200:
            return codigo
    return None


def achar_botao_de_opcao(pagina, texto):
    """Botão de opção cujo nome acessível termina em ') <texto>' (atalho numérico)."""
    sufixo = f") {normalizar(texto)}"
    for botao in pagina.locator("button").all():
        if botao.is_disabled():
            continue
        rotulo = botao.get_attribute("aria-label") or botao.inner_text()
        rotulo = normalizar(rotulo)
        if rotulo.startswith("(") and rotulo.endswith(sufixo):
            return rotulo
    return None


modulo = escolher_modulo()

if modulo is None:
    falha("nenhum módulo com próximo exercício disponível (banco já respondido?)")
    log("")
    log("RESULTADO: REPROVADO (1 falha)")
    sys.exit(1)

gabarito = carregar_gabarito(modulo)
if not gabarito:
    falha(f"conteúdo dos exercícios do módulo {modulo} não encontrado")
    log("")
    log("RESULTADO: REPROVADO (1 falha)")
    sys.exit(1)

status, perfil_antes = get_api("/api/perfil")
if status != 200:
    falha(f"GET /api/perfil devolveu {status}")
    log("RESULTADO: REPROVADO (1 falha)")
    sys.exit(1)
xp_antes = perfil_antes["xpTotal"]
log(f"módulo da sessão: {modulo} | XP antes: {xp_antes}")

respostas = 0
xp_depois = xp_antes
erros_de_console = []

try:
    with sync_playwright() as p:
        navegador = p.chromium.launch(headless=True)
        contexto = navegador.new_context(viewport={"width": 1280, "height": 900})
        pagina = contexto.new_page()
        # Ruído do HMR do Vite em headless (WebSocket ERR_NETWORK_ACCESS_DENIED) não é
        # erro do app; ignora só essa mensagem.
        pagina.on(
            "console",
            lambda msg: erros_de_console.append(msg.text)
            if msg.type == "error" and "WebSocket connection to" not in msg.text
            else None,
        )
        pagina.on("pageerror", lambda exc: erros_de_console.append(str(exc)))

        pagina.goto(f"{URL_WEB}/modulos/{modulo}", wait_until="networkidle")

        # Tela de exercício sem barra superior e sem navegação (Layout da F5).
        pagina.wait_for_selector('button[aria-label="Sair da sessão"]', timeout=20000)
        if pagina.locator("nav").count() == 0:
            ok("tela de exercício sem navegação/barra do Layout")
        else:
            falha("tela de exercício ainda mostra navegação do Layout")

        for rodada in range(1, 11):
            pagina.wait_for_function(
                """() => {
                    const resumo = Array.from(document.querySelectorAll('h1'))
                        .some(h => h.textContent.includes('Sessão concluída'))
                    const verificar = Array.from(document.querySelectorAll('button'))
                        .some(b => b.textContent.includes('Verificar'))
                    return resumo || verificar
                }""",
                timeout=20000,
            )
            if pagina.locator('h1:has-text("Sessão concluída")').count() > 0:
                break

            codigo = codigo_atual(modulo)
            exercicio = gabarito.get(codigo) if codigo else None
            if exercicio is None:
                falha(f"exercício {codigo or '?'} sem gabarito no conteúdo")
                break

            if rodada == 1:
                pagina.keyboard.press("d")
                pagina.wait_for_selector("text=Dica 1 de", timeout=10000)
                ok("atalho D pede dica (faixa warning)")

            resposta_certa = exercicio.get("respostaCorreta")
            if exercicio["tipo"] == "VERDADEIRO_FALSO":
                pagina.keyboard.press(str(resposta_certa).lower())
            elif exercicio["tipo"] == "ORDENAR_LINHAS":
                # Sem atalho numérico: foca o botão "Subir linha N" e aperta Enter,
                # simulando a ordenção com o teclado (o clique no botão é o caminho
                # acessível; arrastar é alternativa do mouse).
                linhas = exercicio.get("linhas", [])
                alvo = exercicio.get("ordemCorreta", [])
                ordem = list(range(len(linhas)))
                for posicao in range(len(alvo)):
                    atual = ordem.index(alvo[posicao])
                    while atual > posicao:
                        botao = pagina.locator(f'button[aria-label="Subir linha {atual + 1}"]')
                        botao.focus()
                        pagina.keyboard.press("Enter")
                        item = ordem.pop(atual)
                        ordem.insert(atual - 1, item)
                        atual -= 1
            elif isinstance(resposta_certa, list):
                falha(f"{exercicio['tipo']} não previsto no roteiro do teclado")
                break
            else:
                opcao = next(
                    (o for o in exercicio.get("opcoes", []) if o["id"] == resposta_certa),
                    None,
                )
                if opcao is None:
                    falha(f"sem opção para a resposta {resposta_certa} em {exercicio['codigo']}")
                    break
                rotulo = achar_botao_de_opcao(pagina, opcao["texto"])
                if rotulo is None:
                    falha(f"botão da opção '{opcao['texto']}' não encontrado no DOM")
                    break
                pagina.keyboard.press(rotulo[1])

            # E3-2: a confiança portoa o "Verificar" (botão e atalho Enter) —
            # declara-se pelo teclado antes de esperar o botão habilitar
            # ('s' = "Sei"; n/m/s são os atalhos da página).
            pagina.keyboard.press("s")

            pagina.wait_for_function(
                """() => Array.from(document.querySelectorAll('button'))
                    .some(b => b.textContent.includes('Verificar') && !b.disabled)""",
                timeout=10000,
            )
            if rodada == 1:
                pagina.screenshot(path=str(SAIDA / "f5-exercicio-1280.png"))

            pagina.keyboard.press("Enter")
            pagina.wait_for_selector('[role="status"]', timeout=15000)
            painel = normalizar(pagina.locator('[role="status"]').inner_text())
            explicacao = normalizar(exercicio.get("explicacao", ""))[:40]
            if explicacao and explicacao in painel:
                respostas += 1
            else:
                falha(f"painel de feedback sem a explicação de {exercicio['codigo']}")
            if rodada == 1:
                pagina.screenshot(path=str(SAIDA / "f5-feedback-1280.png"))

            # Continuar recebe o foco; Enter aciona o botão focado.
            pagina.keyboard.press("Enter")

        pagina.wait_for_selector('h1:has-text("Sessão concluída")', timeout=20000)
        ok(f"sessão concluída com {respostas} exercício(s) respondido(s) só no teclado")
        pagina.screenshot(path=str(SAIDA / "f5-resumo-1280.png"))
        pagina.set_viewport_size({"width": 360, "height": 800})
        pagina.screenshot(path=str(SAIDA / "f5-resumo-360.png"))

        status, perfil_depois = get_api("/api/perfil")
        xp_depois = perfil_depois["xpTotal"] if status == 200 else xp_antes

        navegador.close()
except Exception as erro:  # noqa: BLE001 - qualquer erro vira falha reportada
    falha(f"exceção durante a verificação: {erro}")

if respostas < 1:
    falha("nenhum exercício respondido na sessão")
if xp_depois > xp_antes:
    ok(f"XP subiu no GET /api/perfil: {xp_antes} -> {xp_depois}")
else:
    falha(f"XP não subiu: {xp_antes} -> {xp_depois}")
if erros_de_console:
    falha(f"erros de console: {erros_de_console[:3]}")
else:
    ok("nenhum erro de console")

log("")
if falhas:
    log(f"RESULTADO: REPROVADO ({len(falhas)} falha(s))")
    sys.exit(1)
log("RESULTADO: APROVADO (0 falhas)")
sys.exit(0)
