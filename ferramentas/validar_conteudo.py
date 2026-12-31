#!/usr/bin/env python3
"""
Validador de conteúdo do JavaQuest.

Uso:
    python3 ferramentas/validar_conteudo.py conteudo/            # valida tudo (compila e roda o Java)
    python3 ferramentas/validar_conteudo.py conteudo/n1/arquivo.json
    python3 ferramentas/validar_conteudo.py conteudo/ --so-esquema   # só estrutura, sem rodar Java

Requisitos: Python 3.9+ e JDK 17+ (javac e java no PATH).
Saída: lista de erros por exercício. Código de saída 0 = tudo certo, 1 = há erros.

Arquivos de módulo podem trazer "cartoes" (flashcards de teoria, doc 03 seção 9):
o validador confere estrutura e campos (código, pergunta, resposta, conceitos).
Cartão não tem código Java, então nada é compilado por ele.

Arquivos de projeto (conteudo/projetos/PRJ-N1-01.json) são mini-projetos guiados
(doc 03, seção 11 — EVOLUCAO-3 E3-9): orientação pura de um artefato construído
na máquina do aluno, sem código Java e sem gabarito. O validador confere só o
esquema (doc 05, seção 4.5): limites de texto e ordem consecutiva dos passos.

IMPORTANTE: este script compila e executa código Java que vem dos arquivos JSON.
Ele recusa trechos perigosos (lista em PROIBIDOS) e usa limite de tempo e memória,
mas rode apenas conteúdo que você mesmo gerou ou revisou.
"""
import argparse
import concurrent.futures
import hashlib
import json
import re
import subprocess
import sys
import tempfile
import threading
from pathlib import Path

# Campos de conteúdo/resposta que distinguem dois exercícios com o mesmo
# codigoFonte (ex.: esqueleto genérico de ORDENAR_LINHAS com //__LINHAS__).
# Entram no hash de duplicidade: só é duplicado de verdade quem repete o
# código E o conteúdo. Nomes conferidos em SeparadorDeGabarito.CAMPOS_PROIBIDOS_NO_PUBLICO.
CAMPOS_CONTEUDO_DUP = (
    "linhas",
    "ordemCorreta",
    "saidaEsperada",
    "respostaCorreta",
    "linhaDoBug",
    "codigoCorrigido",
    "opcoes",
)

TIPOS = {
    "MULTIPLA_ESCOLHA", "VERDADEIRO_FALSO", "SAIDA_DO_CODIGO",
    "LACUNA", "ACHE_O_BUG", "ORDENAR_LINHAS", "CODIGO",
    "DIAGNOSTICO", "CORRIJA",  # EVOLUCAO-3 E3-5 (doc 03, seção 5)
}
TIPOS_COM_CODIGO_OBRIGATORIO = {"SAIDA_DO_CODIGO", "LACUNA", "ACHE_O_BUG", "ORDENAR_LINHAS",
                                "DIAGNOSTICO", "CORRIJA"}
LINGUAGENS = {"java", "sql", "yaml", "properties", "json", "bash", "dockerfile", "http", "xml"}
REGEX_CODIGO = re.compile(r"^N[1-5]-(M\d{2}|BOSS)-\d{3}$")
REGEX_CODIGO_CARTAO = re.compile(r"^N[1-5]-M\d{2}-C(0[1-9]|[1-9]\d)$")  # doc 03, seção 9.2
REGEX_MODULO = re.compile(r"^N[1-5]-(M\d{2}|BOSS)$")
REGEX_CODIGO_PROJETO = re.compile(r"^PRJ-N\d-\d{2}$")  # doc 03, seção 11.2
REGEX_ARQ_PROJETO = re.compile(r"^PRJ-N\d-\d{2}\.json$")
PROIBIDOS = re.compile(
    r"System\.exit|Runtime\b|ProcessBuilder|java\.io\.File|java\.nio\.file|java\.net|"
    r"Thread\.sleep|ClassLoader|java\.lang\.reflect|Unsafe|System\.in|System\.getenv|"
    r"System\.getProperty|System\.setSecurityManager|Files\.|HttpClient"
)
# CODIGO (doc 03, seção 5): a mesma lista do PROIBIDOS, MENOS System.in — no
# CODIGO a entrada do usuário (stdin) é o coração do exercício. A compatibilidade
# com Java 13 não entra aqui: quem garante é o `javac --release 13` da execução
# (record/text block/switch expression não compilam sob release 13 — conferido
# empiricamente no JDK 21 local em 2026-12-27).
PROIBIDOS_CODIGO = re.compile(
    r"System\.exit|Runtime\b|ProcessBuilder|java\.io\.File|java\.nio\.file|java\.net|"
    r"Thread\.sleep|ClassLoader|java\.lang\.reflect|Unsafe|System\.getenv|"
    r"System\.getProperty|System\.setSecurityManager|Files\.|HttpClient"
)
CITA_LETRA = re.compile(r"\b(op[cç][aã]o|alternativa|letra)\s+[A-D]\b", re.IGNORECASE)
TIMEOUT_COMPILAR = 40
TIMEOUT_EXECUTAR = 10

_cache = {}
_cache_lock = threading.Lock()


def normalizar(texto):
    linhas = texto.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    return "\n".join(l.rstrip() for l in linhas).strip()


def rodar_java(codigo):
    """Compila e executa. Retorna (status, stdout, detalhe). status: OK | ERRO_COMPILACAO | ERRO_EXECUCAO | TIMEOUT | PROIBIDO"""
    chave = hashlib.sha1(codigo.encode("utf-8")).hexdigest()
    with _cache_lock:
        if chave in _cache:
            return _cache[chave]
    if PROIBIDOS.search(codigo):
        resultado = ("PROIBIDO", "", "código usa recurso proibido (veja PROIBIDOS no validador)")
    else:
        with tempfile.TemporaryDirectory(prefix="jq_") as pasta:
            origem = Path(pasta) / "Main.java"
            origem.write_text(codigo, encoding="utf-8")
            saida = Path(pasta) / "out"
            try:
                c = subprocess.run(
                    ["javac", "-encoding", "UTF-8", "-proc:none", "-d", str(saida), str(origem)],
                    capture_output=True, text=True, timeout=TIMEOUT_COMPILAR, cwd=pasta)
            except subprocess.TimeoutExpired:
                resultado = ("TIMEOUT", "", "javac demorou demais")
            else:
                if c.returncode != 0:
                    detalhe = "\n".join(l for l in c.stderr.splitlines() if "Picked up" not in l)[:500]
                    resultado = ("ERRO_COMPILACAO", "", detalhe)
                else:
                    try:
                        e = subprocess.run(
                            ["java", "-Xmx128m", "-Xss1m", "-cp", str(saida), "Main"],
                            capture_output=True, text=True, timeout=TIMEOUT_EXECUTAR, cwd=pasta,
                            stdin=subprocess.DEVNULL)
                    except subprocess.TimeoutExpired:
                        resultado = ("TIMEOUT", "", f"execução passou de {TIMEOUT_EXECUTAR}s")
                    else:
                        if e.returncode != 0:
                            detalhe = "\n".join(l for l in e.stderr.splitlines() if "Picked up" not in l)[:500]
                            resultado = ("ERRO_EXECUCAO", e.stdout, detalhe)
                        else:
                            resultado = ("OK", e.stdout, "")
    with _cache_lock:
        _cache[chave] = resultado
    return resultado


def rodar_excecao(codigo):
    """Compila e executa capturando o stderr INTEIRO (DIAGNOSTICO — E3-5).

    Igual ao rodar_java, mas sem truncar o detalhe: a pilha conferida pelo
    validador precisa das linhas reais do stack trace. Retorna
    (status, stdout, stderr), com status: OK | ERRO_COMPILACAO |
    ERRO_EXECUCAO | TIMEOUT | PROIBIDO.
    """
    if PROIBIDOS.search(codigo):
        return ("PROIBIDO", "", "código usa recurso proibido (veja PROIBIDOS no validador)")
    with tempfile.TemporaryDirectory(prefix="jq_") as pasta:
        origem = Path(pasta) / "Main.java"
        origem.write_text(codigo, encoding="utf-8")
        saida = Path(pasta) / "out"
        try:
            c = subprocess.run(
                ["javac", "-encoding", "UTF-8", "-proc:none", "-d", str(saida), str(origem)],
                capture_output=True, text=True, timeout=TIMEOUT_COMPILAR, cwd=pasta)
        except subprocess.TimeoutExpired:
            return ("TIMEOUT", "", "javac demorou demais")
        if c.returncode != 0:
            detalhe = "\n".join(l for l in c.stderr.splitlines() if "Picked up" not in l)
            return ("ERRO_COMPILACAO", "", detalhe)
        try:
            e = subprocess.run(
                ["java", "-Xmx128m", "-Xss1m", "-cp", str(saida), "Main"],
                capture_output=True, text=True, timeout=TIMEOUT_EXECUTAR, cwd=pasta,
                stdin=subprocess.DEVNULL)
        except subprocess.TimeoutExpired:
            return ("TIMEOUT", "", f"execução passou de {TIMEOUT_EXECUTAR}s")
        if e.returncode != 0:
            stderr = "\n".join(l for l in e.stderr.splitlines() if "Picked up" not in l)
            return ("ERRO_EXECUCAO", e.stdout, stderr)
        return ("OK", e.stdout, "")


def acertou_saida(codigo, esperado):
    """True se compila, roda e imprime exatamente o esperado."""
    status, saida, _ = rodar_java(codigo)
    return status == "OK" and normalizar(saida) == normalizar(esperado)


def normalizar_saida(texto):
    """Normalização do contrato de execução (doc 05, seção 4.1; espelho de
    ExecutorDeCodigo.normalizar): CRLF→LF e espaços em branco do fim fora.
    Diferente do normalizar() dos outros tipos, que também remove o branco do
    começo de cada linha — aqui a semântica é a do backend/Judge0."""
    return texto.replace("\r\n", "\n").rstrip()


def rodar_casos_codigo(codigo, casos):
    """Roda a solução de referência contra os casos (R15; doc 03, seção 5).

    Compila com `javac --release 13` (o Judge0 CE só oferece OpenJDK 13.0.1) e
    executa Main uma vez por caso, com a `entrada` do caso no stdin — bruta,
    sem newline extra, igual ao backend (ExecutorDeCodigo manda o stdin direto
    ao Judge0). Retorna (status, resultados, detalhe), em que resultados é uma
    lista por caso: (passou, texto_para_o_relatorio).
    """
    with tempfile.TemporaryDirectory(prefix="jq_") as pasta:
        origem = Path(pasta) / "Main.java"
        origem.write_text(codigo, encoding="utf-8")
        destino = Path(pasta) / "out"
        try:
            c = subprocess.run(
                ["javac", "-encoding", "UTF-8", "-proc:none", "--release", "13",
                 "-d", str(destino), str(origem)],
                capture_output=True, text=True, timeout=TIMEOUT_COMPILAR, cwd=pasta)
        except subprocess.TimeoutExpired:
            return ("TIMEOUT", [], "javac demorou demais")
        if c.returncode != 0:
            detalhe = "\n".join(l for l in c.stderr.splitlines() if "Picked up" not in l)[:500]
            return ("ERRO_COMPILACAO", [], detalhe)
        resultados = []
        for caso in casos:
            entrada = caso.get("entrada") or ""
            esperado = normalizar_saida(caso.get("saidaEsperada") or "")
            try:
                e = subprocess.run(
                    ["java", "-Xmx128m", "-Xss1m", "-cp", str(destino), "Main"],
                    capture_output=True, text=True, timeout=TIMEOUT_EXECUTAR, cwd=pasta,
                    input=entrada, encoding="utf-8")
            except subprocess.TimeoutExpired:
                return ("TIMEOUT", [], f"a execução passou de {TIMEOUT_EXECUTAR}s")
            if e.returncode != 0:
                detalhe = "\n".join(l for l in e.stderr.splitlines() if "Picked up" not in l)[:300]
                resultados.append((False, f"a execução falhou: {detalhe}"))
            else:
                real = normalizar_saida(e.stdout)
                resultados.append((real == esperado, f"real: {real!r}" if real != esperado else real))
        return ("OK", resultados, "")


def montar_ordenado(ex):
    linhas = ex["linhas"]
    ordem = ex["ordemCorreta"]
    return montar_com_ordem(ex["codigoFonte"], linhas, ordem)


def montar_com_ordem(moldura, linhas, ordem):
    saida = []
    for l in moldura.split("\n"):
        if "//__LINHAS__" in l:
            saida.extend(linhas[i] for i in ordem)
        else:
            saida.append(l)
    return "\n".join(saida)


def checar_casos(ex, erros, rotulo):
    """Valida a lista 'casos' (contrato do CODIGO, reusado pelo CORRIJA — E3-5)."""
    def erro(msg):
        erros.append(msg)

    casos = ex.get("casos")
    if not isinstance(casos, list) or not casos:
        erro(f"{rotulo}: casos deve ser lista com ao menos 1 item")
        return
    tem_visivel = False
    for i, caso in enumerate(casos, 1):
        if not isinstance(caso, dict):
            erro(f"{rotulo} caso {i} deve ser um objeto")
            continue
        if not isinstance(caso.get("entrada"), str):
            erro(f"{rotulo} caso {i}: 'entrada' deve ser texto (vazio vale)")
        if not isinstance(caso.get("saidaEsperada"), str):
            erro(f"{rotulo} caso {i}: 'saidaEsperada' deve ser texto (vazio vale)")
        if isinstance(caso.get("visivel"), bool):
            tem_visivel = tem_visivel or caso["visivel"]
        else:
            erro(f"{rotulo} caso {i}: 'visivel' deve ser true/false")
    if not tem_visivel:
        erro(f"{rotulo}: ao menos 1 caso precisa ser visível (o botão Executar precisa de alvo)")


# ---------------------------------------------------------------- esquema
def checar_esquema(ex, modulo_cod, erros):
    def erro(msg):
        erros.append(msg)

    cod = ex.get("codigo", "?")
    if not isinstance(ex.get("codigo"), str) or not REGEX_CODIGO.match(ex["codigo"]):
        erro(f"codigo inválido (esperado N1-M03-001 ou N1-BOSS-001): {cod}")
    elif not ex["codigo"].startswith(modulo_cod + "-"):
        erro(f"codigo {cod} não pertence ao módulo {modulo_cod}")
    tipo = ex.get("tipo")
    if tipo not in TIPOS:
        erro(f"tipo inválido: {tipo}")
        return
    if not isinstance(ex.get("dificuldade"), int) or not 1 <= ex["dificuldade"] <= 5:
        erro("dificuldade deve ser inteiro de 1 a 5")
    if not isinstance(ex.get("enunciado"), str) or len(ex["enunciado"].strip()) < 10:
        erro("enunciado ausente ou curto demais")
    if "trecho" in ex:  # código só para exibir (frameworks, SQL, YAML...): NÃO é compilado
        if not isinstance(ex["trecho"], str) or not ex["trecho"].strip():
            erro("trecho deve ser texto não vazio")
        if ex.get("linguagem") not in LINGUAGENS:
            erro(f"quando há trecho, 'linguagem' deve ser uma de {sorted(LINGUAGENS)}")
    if not isinstance(ex.get("explicacao"), str) or len(ex["explicacao"].strip()) < 30:
        erro("explicacao ausente ou curta demais (mín. 30 caracteres)")
    elif CITA_LETRA.search(ex["explicacao"]):
        erro("explicacao cita letra da opção (as opções podem ser embaralhadas): cite o texto, não a letra")
    if not isinstance(ex.get("conceitos"), list) or not ex["conceitos"]:
        erro("conceitos deve ser lista com ao menos 1 item")
    dicas = ex.get("dicas")
    if ex.get("boss") is True:
        if dicas not in ([], None):
            erro("exercício boss não deve ter dicas (use lista vazia)")
    else:
        if not isinstance(dicas, list) or len(dicas) != 3 or not all(isinstance(d, str) and d.strip() for d in dicas):
            erro("dicas deve ter exatamente 3 textos não vazios (do mais sutil ao mais direto)")

    if tipo in TIPOS_COM_CODIGO_OBRIGATORIO and not isinstance(ex.get("codigoFonte"), str):
        erro("codigoFonte obrigatório para este tipo")
    if tipo in {"SAIDA_DO_CODIGO", "LACUNA", "ACHE_O_BUG", "ORDENAR_LINHAS"} and not isinstance(ex.get("saidaEsperada"), str):
        erro("saidaEsperada obrigatória para este tipo")

    # opções
    if tipo == "ORDENAR_LINHAS":
        if "opcoes" in ex:
            erro("ORDENAR_LINHAS não usa opcoes")
        linhas, ordem = ex.get("linhas"), ex.get("ordemCorreta")
        if not isinstance(linhas, list) or len(linhas) < 3 or not all(isinstance(l, str) for l in linhas):
            erro("linhas deve ser lista com ao menos 3 textos")
        elif not isinstance(ordem, list) or sorted(ordem) != list(range(len(linhas))):
            erro("ordemCorreta deve ser permutação de 0..n-1 sobre 'linhas'")
        elif ordem == list(range(len(linhas))):
            erro("linhas já está na ordem correta (embaralhe)")
        if isinstance(ex.get("codigoFonte"), str) and ex["codigoFonte"].count("//__LINHAS__") != 1:
            erro("codigoFonte deve ter exatamente um marcador //__LINHAS__")
        return

    if tipo != "CODIGO" and "etapas" in ex:
        erro("etapas só existe no CODIGO (doc 03, seção 5)")

    if tipo != "SAIDA_DO_CODIGO" and "rastreio" in ex:
        erro("rastreio só existe no SAIDA_DO_CODIGO (doc 03, seção 5)")

    if tipo == "SAIDA_DO_CODIGO" and "rastreio" in ex:
        # Estrutura do traço passo a passo (EVOLUCAO-3 E3-6): 2 a 40 passos de
        # {linha, explicacao, estado, saidaAcumulada}. A semântica (linha dentro
        # do arquivo, variáveis existem no código, saidaAcumulada cresce e a
        # última bate com a execução real) é conferida em checar_execucao.
        rastreio = ex["rastreio"]
        if not isinstance(rastreio, list) or not 2 <= len(rastreio) <= 40:
            erro("rastreio deve ser lista de 2 a 40 passos (doc 03, seção 5)")
        else:
            for i, passo in enumerate(rastreio, 1):
                if not isinstance(passo, dict):
                    erro(f"rastreio[{i}] deve ser um objeto")
                    continue
                extras = set(passo) - {"linha", "explicacao", "estado", "saidaAcumulada"}
                if extras:
                    erro(f"rastreio[{i}] tem campos inesperados: {sorted(extras)}")
                linha = passo.get("linha")
                if not isinstance(linha, int) or isinstance(linha, bool) or linha < 1:
                    erro(f"rastreio[{i}].linha deve ser inteiro >= 1")
                explicacao = passo.get("explicacao")
                if not isinstance(explicacao, str) or not explicacao.strip():
                    erro(f"rastreio[{i}].explicacao deve ser texto não vazio")
                elif CITA_LETRA.search(explicacao):
                    erro(f"rastreio[{i}].explicacao cita letra de opção")
                estado = passo.get("estado")
                if not isinstance(estado, list):
                    erro(f"rastreio[{i}].estado deve ser lista de variavel/valor")
                else:
                    for j, item in enumerate(estado, 1):
                        if not isinstance(item, dict):
                            erro(f"rastreio[{i}].estado[{j}] deve ser "
                                 f"{{variavel não vazia, valor texto}}")
                            continue
                        extras_item = set(item) - {"variavel", "valor"}
                        if extras_item:
                            erro(f"rastreio[{i}].estado[{j}] tem campos inesperados: "
                                 f"{sorted(extras_item)}")
                        if (not isinstance(item.get("variavel"), str)
                                or not item["variavel"].strip()
                                or not isinstance(item.get("valor"), str)):
                            erro(f"rastreio[{i}].estado[{j}] deve ser "
                                 f"{{variavel não vazia, valor texto}}")
                if not isinstance(passo.get("saidaAcumulada"), str):
                    erro(f"rastreio[{i}].saidaAcumulada deve ser texto (vazio vale)")

    if tipo == "CODIGO":
        # Doc 03, seção 5 (regras do CODIGO) + contrato do doc 05, seções 3/4:
        # mesma estrutura que o SeparadorDeGabarito valida na importação.
        # `solucaoReferencia` é obrigatória; `esqueleto` é OPCIONAL (fading —
        # EVOLUCAO-3 E3-4): ausente, o editor abre vazio; presente, mesmas regras.
        for campo, limite, obrigatorio in (("esqueleto", 40, False),
                                           ("solucaoReferencia", 60, True)):
            if campo not in ex:
                if obrigatorio:
                    erro(f"{campo} obrigatório (texto não vazio)")
                continue
            valor = ex[campo]
            if not isinstance(valor, str) or not valor.strip():
                erro(f"{campo} deve ser texto não vazio")
            elif valor.count("\n") + 1 > limite:
                erro(f"{campo} tem mais de {limite} linhas (doc 03, seção 5)")
            elif not re.search(r"\bclass\s+Main\b", valor):
                erro(f"{campo} precisa declarar 'class Main' (o Judge0 salva o arquivo como Main.java)")
            elif PROIBIDOS_CODIGO.search(valor):
                erro(f"{campo} usa recurso proibido (no CODIGO, System.in é permitido)")
        if "etapas" in ex:
            etapas = ex["etapas"]
            if (not isinstance(etapas, list) or not 2 <= len(etapas) <= 8
                    or not all(isinstance(e, str) and e.strip() for e in etapas)):
                erro("etapas deve ser lista de 2 a 8 textos não vazios (doc 03, seção 5)")
        checar_casos(ex, erros, "CODIGO")
        for campo in ("opcoes", "codigoFonte", "respostaCorreta", "saidaEsperada",
                      "linhas", "ordemCorreta", "codigoCorrigido", "linhaDoBug",
                      "trecho", "deveCompilar"):
            if campo in ex:
                erro(f"CODIGO não usa o campo '{campo}' (campos de outros tipos)")
        return

    if tipo == "CORRIJA":
        # Doc 03, seção 5 (regras do CORRIJA — EVOLUCAO-3 E3-5): mesma estrutura
        # de CODIGO para casos/solução de referência, mas o ponto de partida do
        # editor é o codigoFonte COM BUG (público) e não há esqueleto/etapas.
        for campo, limite in (("codigoFonte", 40), ("solucaoReferencia", 60)):
            if campo not in ex:
                erro(f"{campo} obrigatório (texto não vazio)")
                continue
            valor = ex[campo]
            if not isinstance(valor, str) or not valor.strip():
                erro(f"{campo} deve ser texto não vazio")
            elif valor.count("\n") + 1 > limite:
                erro(f"{campo} tem mais de {limite} linhas (doc 03, seção 5)")
            elif not re.search(r"\bclass\s+Main\b", valor):
                erro(f"{campo} precisa declarar 'class Main' (o Judge0 salva o arquivo como Main.java)")
            elif PROIBIDOS_CODIGO.search(valor):
                erro(f"{campo} usa recurso proibido (no CORRIJA, System.in é permitido)")
        checar_casos(ex, erros, "CORRIJA")
        for campo in ("esqueleto", "opcoes", "respostaCorreta", "saidaEsperada",
                      "linhas", "ordemCorreta", "codigoCorrigido", "linhaDoBug",
                      "trecho", "deveCompilar", "pilha"):
            if campo in ex:
                erro(f"CORRIJA não usa o campo '{campo}' (campos de outros tipos)")
        return

    if tipo == "DIAGNOSTICO":
        # Doc 03, seção 5 (regras do DIAGNOSTICO — EVOLUCAO-3 E3-5): a pilha é
        # conferida na execução (checar_execucao roda o código com bug e compara
        # a linha da exceção + os frames "at Main..."); o codigoFonte segue as
        # regras dos outros tipos que o têm (sem System.in).
        pilha = ex.get("pilha")
        if not isinstance(pilha, str) or not pilha.strip():
            erro("DIAGNOSTICO: 'pilha' obrigatória (texto não vazio — stack trace real)")
        for campo in ("esqueleto", "casos", "solucaoReferencia", "saidaEsperada",
                      "linhas", "ordemCorreta", "codigoCorrigido", "linhaDoBug",
                      "trecho", "deveCompilar"):
            if campo in ex:
                erro(f"DIAGNOSTICO não usa o campo '{campo}' (campos de outros tipos)")
        # Sem return de propósito: as opções A–D são as causas e a correção é
        # a da múltipla escolha (doc 05, seção 6) — a validação genérica de
        # `opcoes`/`respostaCorreta` abaixo também vale para o DIAGNOSTICO.

    opcoes = ex.get("opcoes")
    ids_esperados = ["V", "F"] if tipo == "VERDADEIRO_FALSO" else ["A", "B", "C", "D"]
    if not isinstance(opcoes, list) or [o.get("id") for o in opcoes if isinstance(o, dict)] != ids_esperados:
        erro(f"opcoes deve ter ids exatamente {ids_esperados}, nessa ordem")
        return
    textos = [str(o.get("texto", "")).strip() for o in opcoes]
    if any(not t for t in textos):
        erro("opcao com texto vazio")
    if len(set(normalizar(t) for t in textos)) != len(textos):
        erro("opcoes com textos repetidos")
    if ex.get("respostaCorreta") not in ids_esperados:
        erro(f"respostaCorreta deve ser um de {ids_esperados}")
    if tipo == "VERDADEIRO_FALSO" and [t for t in textos] != ["Verdadeiro", "Falso"]:
        erro('VERDADEIRO_FALSO: textos devem ser "Verdadeiro" e "Falso"')
    if tipo == "LACUNA" and isinstance(ex.get("codigoFonte"), str) and ex["codigoFonte"].count("___") != 1:
        erro("LACUNA: codigoFonte deve ter exatamente uma lacuna ___")
    if tipo == "ACHE_O_BUG":
        if not isinstance(ex.get("codigoCorrigido"), str):
            erro("ACHE_O_BUG: codigoCorrigido obrigatório")
        if not isinstance(ex.get("linhaDoBug"), int):
            erro("ACHE_O_BUG: linhaDoBug (inteiro, base 1) obrigatório")
        for o, t in zip(opcoes, textos):
            if not re.fullmatch(r"Linha \d+", t):
                erro(f'ACHE_O_BUG: opcao deve ser do tipo "Linha N", achei "{t}"')


def checar_cartao(ct, modulo_cod, erros):
    """Estrutura do cartão de teoria (doc 03, seção 9.2). Sem código Java: não executa."""
    def erro(msg):
        erros.append(msg)

    cod = ct.get("codigo", "?")
    if not isinstance(cod, str) or not REGEX_CODIGO_CARTAO.match(cod):
        erro(f"código de cartão inválido (esperado N1-M03-C01): {cod}")
    elif not cod.startswith(modulo_cod + "-"):
        erro(f"código {cod} não pertence ao módulo {modulo_cod}")
    pergunta = ct.get("pergunta")
    if not isinstance(pergunta, str) or len(pergunta.strip()) < 10:
        erro("pergunta ausente ou curta demais (mín. 10 caracteres)")
    elif not pergunta.strip().endswith("?"):
        erro("pergunta deve terminar com interrogação")
    resposta = ct.get("resposta")
    if not isinstance(resposta, str) or len(resposta.strip()) < 10:
        erro("resposta ausente ou curta demais (mín. 10 caracteres)")
    conceitos = ct.get("conceitos")
    if (not isinstance(conceitos, list) or not 1 <= len(conceitos) <= 4
            or not all(isinstance(c, str) and c.strip() for c in conceitos)):
        erro("conceitos deve ser lista com 1 a 4 textos não vazios")


def checar_projeto(caminho, niveis):
    """Esquema do mini-projeto guiado (doc 03, seção 11.2 — EVOLUCAO-3 E3-9).

    Arquivo de projeto (conteudo/projetos/) não tem 'modulo' nem código
    Java: é orientação pura de um artefato construído na máquina do aluno
    (sem gabarito — R9 não se aplica). Confere o formato chapado do doc
    05, seção 4.5: `codigo` PRJ-N{nivel}-NN coerente com o `nivel` (que
    existe no catálogo), limites de `titulo`/`resumo` e `passos` de 3 a 12
    com `ordem` consecutiva a partir de 1. Retorna (erros, n_passos)."""
    def erro(msg):
        erros.append(msg)

    erros = []
    try:
        dados = json.loads(Path(caminho).read_text(encoding="utf-8"))
    except Exception as e:  # noqa: BLE001
        return [f"JSON inválido: {e}"], 0

    if not isinstance(dados, dict):
        return ["a raiz do arquivo deve ser um objeto"], 0

    cod = dados.get("codigo")
    codigo_ok = isinstance(cod, str) and REGEX_CODIGO_PROJETO.match(cod)
    if not codigo_ok:
        erro(f"código inválido (esperado PRJ-N1-01): {cod}")

    nivel = dados.get("nivel")
    nivel_ok = isinstance(nivel, str) and re.fullmatch(r"N[1-5]", nivel)
    if not nivel_ok:
        erro(f"nivel inválido (esperado N1): {nivel}")
    elif niveis is not None and nivel not in niveis:
        erro(f"nível {nivel} não existe em catalogo.json")
    if codigo_ok and nivel_ok and cod.split("-")[1] != nivel:
        erro(f"código {cod} não corresponde ao nivel {nivel}")

    for campo, limite in (("titulo", 120), ("resumo", 400)):
        valor = dados.get(campo)
        if not isinstance(valor, str) or not valor.strip():
            erro(f"campo '{campo}' ausente ou vazio")
        elif len(valor) > limite:
            erro(f"{campo} deve ter no máximo {limite} caracteres (doc 03, seção 11.2)")

    passos = dados.get("passos")
    if not isinstance(passos, list) or not 3 <= len(passos) <= 12:
        erro("passos deve ser lista de 3 a 12 itens (doc 03, seção 11.2)")
        return erros, len(passos) if isinstance(passos, list) else 0
    for i, passo in enumerate(passos, 1):
        rotulo = f"passos[{i}]"
        if not isinstance(passo, dict):
            erro(f"{rotulo} deve ser um objeto")
            continue
        extras = set(passo) - {"ordem", "titulo", "instrucao", "criterio"}
        if extras:
            erro(f"{rotulo} tem campos inesperados: {sorted(extras)}")
        ordem = passo.get("ordem")
        if not isinstance(ordem, int) or isinstance(ordem, bool) or ordem != i:
            erro(f"{rotulo}: 'ordem' deve ser {i} (consecutiva a partir de 1)")
        for subcampo, limite in (("titulo", 120), ("instrucao", 1200), ("criterio", 400)):
            valor = passo.get(subcampo)
            if not isinstance(valor, str) or not valor.strip():
                erro(f"{rotulo}: '{subcampo}' ausente ou vazio")
            elif len(valor) > limite:
                erro(f"{rotulo}.{subcampo} deve ter no máximo {limite} caracteres")
    return erros, len(passos)


# ---------------------------------------------------------------- execução
def checar_execucao(ex, erros):
    def erro(msg):
        erros.append(msg)

    tipo = ex["tipo"]
    codigo = ex.get("codigoFonte")

    if tipo in {"MULTIPLA_ESCOLHA", "VERDADEIRO_FALSO"}:
        if isinstance(codigo, str):
            status, saida, det = rodar_java(codigo)
            deve = ex.get("deveCompilar", True)
            if deve is False:
                if status != "ERRO_COMPILACAO":
                    erro(f"deveCompilar=false mas o código resultou em {status}")
            else:
                if status != "OK":
                    erro(f"código não executa ({status}): {det[:200]}")
                elif isinstance(ex.get("saidaEsperada"), str) and normalizar(saida) != normalizar(ex["saidaEsperada"]):
                    erro(f"saidaEsperada diverge da execução real. Real: {normalizar(saida)!r}")
        return

    if tipo == "SAIDA_DO_CODIGO":
        status, saida, det = rodar_java(codigo)
        if status != "OK":
            erro(f"código não executa ({status}): {det[:200]}")
            return
        real = normalizar(saida)
        if real != normalizar(ex["saidaEsperada"]):
            erro(f"saidaEsperada diverge da execução real. Real: {real!r}")
        iguais = [o["id"] for o in ex["opcoes"] if normalizar(o["texto"]) == real]
        if iguais != [ex["respostaCorreta"]]:
            erro(f"a opção correta deve ser exatamente uma e igual à saída real (achei {iguais}, gabarito {ex['respostaCorreta']})")
        # Semântica do rastreio (EVOLUCAO-3 E3-6): linha dentro do arquivo,
        # variáveis de estado existem no código e a saidaAcumulada cresce
        # monotonicamente — a última tem de bater com a execução real.
        rastreio = ex.get("rastreio")
        if isinstance(rastreio, list) and isinstance(codigo, str):
            total_linhas = codigo.count("\n") + 1
            anterior = ""
            for i, passo in enumerate(rastreio, 1):
                if not isinstance(passo, dict):
                    continue  # a estrutura é conferida em checar_esquema
                linha = passo.get("linha")
                if (isinstance(linha, int) and not isinstance(linha, bool)
                        and not 1 <= linha <= total_linhas):
                    erro(f"rastreio[{i}].linha {linha} fora do arquivo ({total_linhas} linhas)")
                estado = passo.get("estado")
                if isinstance(estado, list):
                    for item in estado:
                        if isinstance(item, dict) and isinstance(item.get("variavel"), str):
                            var = item["variavel"]
                            if not re.search(rf"\b{re.escape(var)}\b", codigo):
                                erro(f"rastreio[{i}]: variável '{var}' não existe no código")
                acumulada = passo.get("saidaAcumulada")
                if isinstance(acumulada, str):
                    atual = normalizar(acumulada)
                    if anterior and not atual.startswith(anterior):
                        erro(f"rastreio[{i}].saidaAcumulada decresceu: "
                             f"{atual!r} não começa com {anterior!r}")
                    anterior = atual
            if anterior != real:
                erro(f"rastreio: última saidaAcumulada {anterior!r} diverge "
                     f"da execução real {real!r}")
        return

    if tipo == "CODIGO":
        # R15: a solução de referência compila com --release 13 (Java do Judge0)
        # e passa em todos os casos (entrada no stdin → stdout conferido com a
        # semântica do contrato). Nunca se escreve saidaEsperada de cabeça.
        status, resultados, det = rodar_casos_codigo(ex["solucaoReferencia"], ex["casos"])
        if status == "ERRO_COMPILACAO":
            erro(f"solucaoReferencia não compila com --release 13: {det[:200]}")
            return
        if status == "TIMEOUT":
            erro(f"solucaoReferencia excedeu o tempo: {det}")
            return
        for i, (caso, (passou, relatorio)) in enumerate(zip(ex["casos"], resultados), 1):
            if not passou:
                erro(f"caso {i} (entrada {caso.get('entrada')!r}, visível={caso.get('visivel')}): "
                     f"esperado {caso.get('saidaEsperada')!r} — {relatorio}")
        return

    if tipo == "DIAGNOSTICO":
        # R15 (E3-5): a pilha é conferida de verdade — roda o código com bug e
        # exige exceção real; a pilha do arquivo deve conter a linha real da
        # exceção e TODOS os frames "at Main..." (nos dois sentidos: frames de
        # java.base são opcionais do autor, frames do Main são obrigatórios).
        status, _, detalhe = rodar_excecao(codigo)
        if status == "PROIBIDO":
            erro("codigoFonte usa recurso proibido (DIAGNOSTICO segue as regras dos outros tipos)")
            return
        if status == "ERRO_COMPILACAO":
            erro(f"codigoFonte não compila: {detalhe[:200]}")
            return
        if status == "TIMEOUT":
            erro("codigoFonte (com bug) travou — o bug precisa arremessar exceção, não loop")
            return
        if status != "ERRO_EXECUCAO":
            erro(f"DIAGNOSTICO exige exceção real: o código terminou sem lançar (status {status})")
            return
        pilha = [l.strip() for l in ex.get("pilha", "").splitlines() if l.strip()]
        reais = [l.strip() for l in detalhe.splitlines() if l.strip()]
        cabecalho = reais[0] if reais else ""
        if cabecalho and cabecalho not in pilha:
            erro(f"pilha não contém a linha real da exceção: {cabecalho!r}")
        frames = [l for l in reais if l.startswith("at Main.")]
        if not frames:
            erro("a execução real não gerou frame 'at Main...' — a pilha colada não é deste código")
        for frame in frames:
            if frame not in pilha:
                erro(f"pilha não contém o frame real {frame!r}")
        for linha in pilha:
            if linha.startswith("at Main.") and linha not in frames:
                erro(f"pilha contém frame que a execução real não gera: {linha!r}")
        return

    if tipo == "CORRIJA":
        # R15 (E3-5): o código com bug compila (--release 13), termina e falha
        # em ao menos 1 caso visível (testes falhando de verdade); a solução de
        # referência passa em todos os casos. Nunca se escreve saidaEsperada
        # de cabeça.
        status_bug, resultados_bug, det = rodar_casos_codigo(codigo, ex["casos"])
        if status_bug == "ERRO_COMPILACAO":
            erro(f"codigoFonte (com bug) não compila com --release 13: {det[:200]}")
            return
        if status_bug == "TIMEOUT":
            erro("codigoFonte (com bug) travou — o defeito precisa terminar nos casos")
            return
        if status_bug != "OK":
            erro(f"codigoFonte (com bug): {det[:200]}")
            return
        falhas_visiveis = sum(
            1 for caso, (passou, _rel) in zip(ex["casos"], resultados_bug)
            if caso.get("visivel") and not passou
        )
        if falhas_visiveis == 0:
            erro("codigoFonte (com bug) passa em todos os casos visíveis: não há teste falhando")
            return
        status_ref, resultados_ref, det = rodar_casos_codigo(ex["solucaoReferencia"], ex["casos"])
        if status_ref == "ERRO_COMPILACAO":
            erro(f"solucaoReferencia não compila com --release 13: {det[:200]}")
            return
        if status_ref == "TIMEOUT":
            erro(f"solucaoReferencia excedeu o tempo: {det}")
            return
        for i, (caso, (passou, relatorio)) in enumerate(zip(ex["casos"], resultados_ref), 1):
            if not passou:
                erro(f"caso {i} (entrada {caso.get('entrada')!r}, visível={caso.get('visivel')}): "
                     f"esperado {caso.get('saidaEsperada')!r} — {relatorio}")
        return

    if tipo == "LACUNA":
        for o in ex["opcoes"]:
            ok = acertou_saida(codigo.replace("___", o["texto"].strip()), ex["saidaEsperada"])
            if o["id"] == ex["respostaCorreta"] and not ok:
                erro(f"opção correta {o['id']} NÃO produz a saída esperada")
            if o["id"] != ex["respostaCorreta"] and ok:
                erro(f"distrator {o['id']} também produz a saída esperada (a lacuna fica ambígua)")
        return

    if tipo == "ACHE_O_BUG":
        corrigido = ex["codigoCorrigido"]
        if not acertou_saida(corrigido, ex["saidaEsperada"]):
            erro("codigoCorrigido não produz a saidaEsperada")
        if acertou_saida(codigo, ex["saidaEsperada"]):
            erro("codigoFonte (com bug) produz a saída esperada: não há bug observável")
        a, b = codigo.split("\n"), corrigido.split("\n")
        if len(a) != len(b):
            erro("codigoFonte e codigoCorrigido devem ter o mesmo número de linhas")
        else:
            difs = [i + 1 for i, (x, y) in enumerate(zip(a, b)) if x != y]
            if difs != [ex["linhaDoBug"]]:
                erro(f"as versões devem diferir somente na linhaDoBug={ex['linhaDoBug']} (diferem em {difs})")
        correta = [o for o in ex["opcoes"] if o["id"] == ex["respostaCorreta"]][0]["texto"]
        if correta != f"Linha {ex['linhaDoBug']}":
            erro(f"opção correta deveria ser 'Linha {ex['linhaDoBug']}'")
        n = len(a)
        for o in ex["opcoes"]:
            num = int(o["texto"].split()[1])
            if not 1 <= num <= n:
                erro(f"opção '{o['texto']}' fora do intervalo 1..{n}")
        return

    if tipo == "ORDENAR_LINHAS":
        certo = montar_ordenado(ex)
        if not acertou_saida(certo, ex["saidaEsperada"]):
            erro("na ordemCorreta o código não produz a saidaEsperada")
            return
        # cada troca de vizinhos na ordem correta precisa quebrar (compilação ou saída),
        # senão há mais de uma ordem válida e a correção automática seria injusta
        ordem = ex["ordemCorreta"]
        for i in range(len(ordem) - 1):
            trocada = ordem[:]
            trocada[i], trocada[i + 1] = trocada[i + 1], trocada[i]
            if acertou_saida(montar_com_ordem(ex["codigoFonte"], ex["linhas"], trocada), ex["saidaEsperada"]):
                erro(f"ambíguo: trocar as posições {i + 1} e {i + 2} da ordem correta também funciona")
        return


# ---------------------------------------------------------------- arquivos
def _dados_do_catalogo(alvo):
    """Lê o conteudo/catalogo.json (no alvo ou acima), ou None."""
    base = alvo if alvo.is_dir() else alvo.parent
    for pasta in [base, *base.resolve().parents[:3]]:
        c = Path(pasta) / "catalogo.json"
        if c.exists():
            return json.loads(c.read_text(encoding="utf-8"))
    return None


def carregar_catalogo(alvo):
    """Procura conteudo/catalogo.json (no alvo ou acima). Retorna conjunto de códigos de módulos, ou None."""
    dados = _dados_do_catalogo(alvo)
    if dados is None:
        return None
    return {m["codigo"] for n in dados["niveis"] for m in n["modulos"]}


def carregar_niveis(alvo):
    """Mesma procura do catálogo; retorna o conjunto de códigos de níveis
    (para os projetos — doc 03, seção 11.2), ou None."""
    dados = _dados_do_catalogo(alvo)
    if dados is None:
        return None
    return {n["codigo"] for n in dados["niveis"]}


def validar_arquivo(caminho, so_esquema, pool, catalogo=None):
    erros_arquivo = []
    avisos = []
    try:
        dados = json.loads(Path(caminho).read_text(encoding="utf-8"))
    except Exception as e:  # noqa: BLE001
        return [f"JSON inválido: {e}"], [], [], 0, 0
    modulo = dados.get("modulo")
    if not isinstance(modulo, str) or not REGEX_MODULO.match(modulo):
        return [f"campo 'modulo' inválido (ex.: N1-M03 ou N1-BOSS): {modulo}"], [], [], 0, 0
    if catalogo is not None and modulo not in catalogo:
        erros_arquivo.append(f"módulo {modulo} não existe em catalogo.json")
    if dados.get("nivel") != int(modulo[1]):
        erros_arquivo.append(f"campo 'nivel' deve ser {int(modulo[1])}")
    if not isinstance(dados.get("titulo"), str) or not dados["titulo"].strip():
        erros_arquivo.append("campo 'titulo' ausente")
    exercicios = dados.get("exercicios")
    if not isinstance(exercicios, list) or not exercicios:
        return erros_arquivo + ["campo 'exercicios' deve ser lista não vazia"], [], [], 0, 0

    resultados = []  # (codigo, [erros])
    codigos = set()
    futuros = {}
    for ex in exercicios:
        erros = []
        if not isinstance(ex, dict):
            resultados.append(("?", ["item de exercicios não é objeto"]))
            continue
        cod = ex.get("codigo", "?")
        if cod in codigos:
            erros.append("codigo duplicado no arquivo")
        codigos.add(cod)
        checar_esquema(ex, modulo, erros)
        resultados.append((cod, erros))
        if not so_esquema and not erros:
            futuros[pool.submit(checar_execucao, ex, erros)] = cod
    for f in concurrent.futures.as_completed(futuros):
        f.result()

    # cartões de teoria (doc 03, seção 9.2): estrutura conferida; sem execução Java
    cartoes = dados.get("cartoes")
    n_cartoes = 0
    if cartoes is not None:
        if not isinstance(cartoes, list):
            erros_arquivo.append("campo 'cartoes' deve ser lista")
        elif "BOSS" in modulo:
            erros_arquivo.append("módulo BOSS não tem cartões (doc 03, seção 9.2)")
        else:
            codigos_cartao = set()
            for ct in cartoes:
                if not isinstance(ct, dict):
                    erros_arquivo.append("item de 'cartoes' não é objeto")
                    continue
                cod = ct.get("codigo", "?")
                if cod in codigos_cartao:
                    resultados.append((cod, ["código de cartão duplicado no arquivo"]))
                codigos_cartao.add(cod)
                n_cartoes += 1
                erros_cartao = []
                checar_cartao(ct, modulo, erros_cartao)
                resultados.append((cod, erros_cartao))

    # avisos de equilíbrio
    letras = [e.get("respostaCorreta") for e in exercicios
              if isinstance(e, dict) and e.get("respostaCorreta") in ("A", "B", "C", "D")]
    if len(letras) >= 8:
        mais = max(set(letras), key=letras.count)
        if letras.count(mais) / len(letras) > 0.45:
            avisos.append(f"resposta correta concentrada na letra {mais} ({letras.count(mais)}/{len(letras)}): distribua melhor")
    return erros_arquivo, resultados, avisos, len(exercicios), n_cartoes, exercicios


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("alvo", help="pasta com .json ou um arquivo .json")
    ap.add_argument("--so-esquema", action="store_true", help="não compila nem executa Java")
    ap.add_argument("--jobs", type=int, default=6)
    args = ap.parse_args()

    alvo = Path(args.alvo)
    arquivos = sorted(alvo.rglob("*.json")) if alvo.is_dir() else [alvo]
    arquivos = [a for a in arquivos if a.name != "catalogo.json"]
    catalogo = carregar_catalogo(alvo)
    niveis = carregar_niveis(alvo)
    if not arquivos:
        print("Nenhum .json encontrado.")
        return 1
    if not args.so_esquema:
        for ferramenta in ("javac", "java"):
            try:
                subprocess.run([ferramenta, "-version"], capture_output=True, timeout=20)
            except Exception:  # noqa: BLE001
                print(f"ERRO: '{ferramenta}' não encontrado no PATH. Instale o JDK 17+ ou use --so-esquema.")
                return 1

    total_ex, total_cartoes, total_projetos, total_erros, total_avisos = 0, 0, 0, 0, 0
    por_tipo = {}
    enunciados, fontes = {}, {}
    with concurrent.futures.ThreadPoolExecutor(max_workers=args.jobs) as pool:
        for arq in arquivos:
            if REGEX_ARQ_PROJETO.match(arq.name):
                # Mini-projetos guiados (doc 03, seção 11): esquema puro,
                # sem Java para compilar ou executar.
                total_projetos += 1
                erros_proj, n_passos = checar_projeto(arq, niveis)
                if erros_proj:
                    print(f"[ERRO] {arq}")
                    for e in erros_proj:
                        print(f"   - {e}")
                    total_erros += len(erros_proj)
                else:
                    print(f"[ok]   {arq}  ({n_passos} passos)")
                continue
            ret = validar_arquivo(arq, args.so_esquema, pool, catalogo)
            if len(ret) == 5:  # falha cedo
                erros_arq, _, _, _, _ = ret
                print(f"[ERRO] {arq}")
                for e in erros_arq:
                    print(f"   - {e}")
                total_erros += len(erros_arq)
                continue
            erros_arq, resultados, avisos, n, n_cart, exercicios = ret
            problemas = list(erros_arq)
            for ex in exercicios:
                if isinstance(ex, dict):
                    por_tipo[ex.get("tipo")] = por_tipo.get(ex.get("tipo"), 0) + 1
                    if not isinstance(ex.get("codigoFonte"), str):
                        # sem código, o enunciado É o exercício: não pode se repetir
                        # (com código, enunciados como "O que o programa imprime?" são normais)
                        enun = normalizar(str(ex.get("enunciado", ""))).lower()
                        if enun in enunciados:
                            problemas.append(f"{ex.get('codigo')}: enunciado repetido de {enunciados[enun]}")
                        enunciados[enun] = ex.get("codigo")
                    src = ex.get("codigoFonte")
                    if isinstance(src, str):
                        # Hash de duplicidade inclui o conteúdo do exercício:
                        # esqueletos genéricos (ex.: //__LINHAS__ vazio dos
                        # ORDENAR_LINHAS) deixam de colidir entre si, e só é
                        # reportado quem repete código E conteúdo. Decisão em
                        # docs/DECISOES.md e docs/PLANO-EVOLUCAO.md (fase 0).
                        miolo = json.dumps(
                            {chave: ex[chave] for chave in CAMPOS_CONTEUDO_DUP if chave in ex},
                            sort_keys=True, ensure_ascii=False)
                        h = hashlib.sha1((normalizar(src) + "\n" + miolo).encode()).hexdigest()
                        if h in fontes and fontes[h] != ex.get("codigo"):
                            problemas.append(f"{ex.get('codigo')}: codigoFonte e conteúdo idênticos ao de {fontes[h]}")
                        fontes.setdefault(h, ex.get("codigo"))
            for cod, erros in resultados:
                for e in erros:
                    problemas.append(f"{cod}: {e}")
            total_ex += n
            total_cartoes += n_cart
            if problemas:
                print(f"[ERRO] {arq}")
                for p in problemas:
                    print(f"   - {p}")
                total_erros += len(problemas)
            else:
                detalhe = f"{n} exercícios" + (f" + {n_cart} cartões" if n_cart else "")
                print(f"[ok]   {arq}  ({detalhe})")
            for a in avisos:
                print(f"   ! AVISO: {a}")
                total_avisos += 1

    print("-" * 60)
    print(f"Arquivos: {len(arquivos)} | Exercícios: {total_ex} | Cartões: {total_cartoes} | Projetos: {total_projetos} | Erros: {total_erros} | Avisos: {total_avisos}")
    print("Por tipo:", ", ".join(f"{k}={v}" for k, v in sorted(por_tipo.items())))
    if total_erros:
        print("RESULTADO: REPROVADO. Corrija os erros acima e rode de novo.")
        return 1
    print("RESULTADO: APROVADO.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
