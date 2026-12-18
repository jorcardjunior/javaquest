"""Verificação de aceite da Fase 4 (trilha) — docs/02-ROADMAP-FASES.md.

Uso (com backend + frontend de pé):
    python ferramentas/verificar_trilha.py [http://localhost:5173/]

Checa: rolagem horizontal em 360 px e 1280 px, erros de console, dados reais da
API (mundos/nós), navegação por teclado até todos os nós, anel de foco e os
contrastes WCAG do doc 04. Grava as capturas em docs/evidencias/.
Saída: "RESULTADO: APROVADO (0 falhas)" e código de saída 0, ou lista de falhas e 1.
Requer: pip install playwright && playwright install chromium
"""

import sys
from pathlib import Path

from playwright.sync_api import sync_playwright

URL = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:5173/"
SAIDA = Path(__file__).resolve().parent.parent / "docs" / "evidencias"
SAIDA.mkdir(parents=True, exist_ok=True)

falhas = []


def log(texto):
    print(texto, flush=True)


with sync_playwright() as p:
    navegador = p.chromium.launch(headless=True)

    for largura, altura, arquivo in (
        (360, 800, "f4-trilha-360.png"),
        (1280, 900, "f4-trilha-1280.png"),
    ):
        contexto = navegador.new_context(viewport={"width": largura, "height": altura})
        pagina = contexto.new_page()
        erros = []
        pagina.on(
            "console",
            lambda msg: erros.append(msg.text) if msg.type == "error" else None,
        )
        pagina.on("pageerror", lambda exc: erros.append(str(exc)))

        pagina.goto(URL, wait_until="networkidle")
        pagina.wait_for_selector("ol li button", timeout=20000)

        medicoes = pagina.evaluate(
            """() => ({
                doc: document.documentElement.scrollWidth,
                janela: window.innerWidth,
                corpo: document.body.scrollWidth,
            })"""
        )
        sem_rolagem = (
            medicoes["doc"] <= medicoes["janela"] and medicoes["corpo"] <= medicoes["janela"]
        )
        transbordos = pagina.evaluate(
            """() => Array.from(document.querySelectorAll('body *'))
                .filter((el) => {
                    const r = el.getBoundingClientRect()
                    return r.width > 0 && (r.right > window.innerWidth + 1 || r.left < -1)
                })
                .slice(0, 5)
                .map((el) => el.tagName + '.' + String(el.className).slice(0, 40))"""
        )
        if transbordos:
            sem_rolagem = False
            log(f"[FALHA] {largura}px | elementos alem da viewport: {transbordos}")
        pagina.screenshot(path=str(SAIDA / arquivo))
        log(
            f"[{'OK  ' if sem_rolagem else 'FALHA'}] {largura}px | scrollWidth={medicoes['doc']} "
            f"innerWidth={medicoes['janela']} bodyScrollWidth={medicoes['corpo']} | captura {arquivo}"
        )
        if not sem_rolagem:
            falhas.append(f"rolagem horizontal em {largura}px")

        if erros:
            falhas.append(f"erros de console em {largura}px: {erros[:3]}")
            log(f"[FALHA] {largura}px | erros de console: {erros[:3]}")
        else:
            log(f"[OK  ] {largura}px | nenhum erro de console")

        if largura == 1280:
            barra = pagina.evaluate(
                """() => ({
                    xp: document.querySelector('header')?.innerText.replace(/\\n/g, ' | '),
                    titulo: document.title,
                    mundos: document.querySelectorAll('section[aria-labelledby]').length,
                    nos: document.querySelectorAll('ol li button').length,
                })"""
            )
            log(
                f"[OK  ] topbar='{barra['xp']}' titulo={barra['titulo']} "
                f"mundos={barra['mundos']} nos={barra['nos']}"
            )

        contexto.close()

    contexto = navegador.new_context(viewport={"width": 1280, "height": 900})
    pagina = contexto.new_page()
    pagina.goto(URL, wait_until="networkidle")
    pagina.wait_for_selector("ol li button", timeout=20000)

    total_nos = pagina.locator("ol li button").count()
    total_links = pagina.locator("nav a:visible").count()
    pagina.evaluate(
        """() => {
            document.querySelectorAll('ol li button').forEach((el, i) => { el.dataset.foco = 'no-' + i })
            document.querySelectorAll('nav a').forEach((el, i) => { el.dataset.foco = 'nav-' + i })
        }"""
    )

    alcancados = set()
    for _ in range(total_nos + total_links + 30):
        pagina.keyboard.press("Tab")
        foco = pagina.evaluate(
            """() => {
                const el = document.activeElement
                return el && el.dataset && el.dataset.foco ? el.dataset.foco : null
            }"""
        )
        if foco:
            alcancados.add(foco)
        if len(alcancados) == total_nos + total_links:
            break

    nos_ok = len([f for f in alcancados if f.startswith("no-")])
    links_ok = len([f for f in alcancados if f.startswith("nav-")])
    teclado_ok = nos_ok == total_nos and links_ok == total_links
    log(
        f"[{'OK  ' if teclado_ok else 'FALHA'}] teclado | nos {nos_ok}/{total_nos} "
        f"links de navegacao {links_ok}/{total_links}"
    )
    if not teclado_ok:
        falhas.append(f"teclado: {nos_ok}/{total_nos} nos e {links_ok}/{total_links} links")

    pagina.evaluate("() => document.activeElement && document.activeElement.blur()")
    for _ in range(3):
        pagina.keyboard.press("Tab")
    pagina.wait_for_timeout(400)
    foco = pagina.evaluate(
        """() => {
            const el = document.activeElement
            const cs = getComputedStyle(el)
            return {
                alvo: (el.getAttribute('aria-label') || el.innerText || el.tagName).slice(0, 40),
                largura: cs.outlineWidth,
                cor: cs.outlineColor,
                estilo: cs.outlineStyle,
                offset: cs.outlineOffset,
            }
        }"""
    )
    anel_ok = (
        foco["largura"] == "2px"
        and foco["cor"] == "rgb(56, 189, 248)"
        and foco["estilo"] == "solid"
        and foco["offset"] == "2px"
    )
    log(
        f"[{'OK  ' if anel_ok else 'FALHA'}] foco | alvo='{foco['alvo']}' outline="
        f"{foco['estilo']} {foco['largura']} {foco['cor']} offset {foco['offset']}"
    )
    if not anel_ok:
        falhas.append(f"anel de foco inesperado: {foco}")

    tokens = pagina.evaluate(
        """() => {
            const raiz = getComputedStyle(document.documentElement)
            const pegar = (n) => raiz.getPropertyValue(n).trim()
            return {
                surface: pegar('--color-surface'),
                text: pegar('--color-text'),
                muted: pegar('--color-muted'),
                primary: pegar('--color-primary'),
                onPrimary: pegar('--color-on-primary'),
                success: pegar('--color-success'),
                danger: pegar('--color-danger'),
                warning: pegar('--color-warning'),
                info: pegar('--color-info'),
                n1: pegar('--color-n1'),
                n2: pegar('--color-n2'),
                n3: pegar('--color-n3'),
                n4: pegar('--color-n4'),
                n5: pegar('--color-n5'),
            }
        }"""
    )

    def luminancia(hex_cor):
        canais = [int(hex_cor[i : i + 2], 16) / 255 for i in (1, 3, 5)]
        linear = [
            (c / 12.92) if c <= 0.04045 else (((c + 0.055) / 1.055) ** 2.4) for c in canais
        ]
        return 0.2126 * linear[0] + 0.7152 * linear[1] + 0.0722 * linear[2]

    def razao(cor_a, cor_b):
        la, lb = luminancia(cor_a), luminancia(cor_b)
        alto, baixo = max(la, lb), min(la, lb)
        return (alto + 0.05) / (baixo + 0.05)

    esperado = {
        "text": 14.95,
        "muted": 6.23,
        "primary": 7.99,
        "onPrimary": 8.70,
        "success": 7.75,
        "danger": 6.38,
        "warning": 11.53,
        "info": 8.24,
        "n1": 9.19,
        "n2": 8.24,
        "n3": 6.49,
        "n4": 8.22,
        "n5": 6.56,
    }
    superficie = tokens["surface"]
    for nome, minimo in esperado.items():
        base = tokens["primary"] if nome == "onPrimary" else superficie
        medida = razao(tokens[nome], base)
        ok = abs(medida - minimo) <= 0.05 and medida >= 4.5
        log(
            f"[{'OK  ' if ok else 'FALHA'}] contraste {nome}: {medida:.2f}:1 "
            f"(doc 04 = {minimo:.2f}:1) sobre {base}"
        )
        if not ok:
            falhas.append(f"contraste {nome}: {medida:.2f} != {minimo}")
    contexto.close()

    navegador.close()

if falhas:
    log(f"RESULTADO: {len(falhas)} FALHA(S) -> " + " ; ".join(falhas))
    sys.exit(1)
log("RESULTADO: APROVADO (0 falhas)")
